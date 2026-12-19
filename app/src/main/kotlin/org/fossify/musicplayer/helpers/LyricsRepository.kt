package org.fossify.musicplayer.helpers

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import org.fossify.commons.helpers.ensureBackgroundThread
import org.fossify.musicplayer.extensions.config
import org.fossify.musicplayer.extensions.getTracksDB
import org.fossify.musicplayer.models.LyricsEntity
import org.fossify.musicplayer.models.Track
import org.json.JSONArray
import org.json.JSONObject
import org.jaudiotagger.audio.AudioFileIO
import org.jaudiotagger.tag.FieldKey
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * Fetches synced lyrics from LRCLIB (https://lrclib.net) and keeps them in the local database.
 * Nothing is written next to the audio file, so no extra storage permission is needed.
 */
object LyricsRepository {
    private const val BASE_URL = "https://lrclib.net/api"
    private const val USER_AGENT = "Musica 0.1 (fork personal de Fossify Music Player, uso privado)"
    private const val TIMEOUT_MS = 15000

    fun getLyrics(context: Context, track: Track, forceRefresh: Boolean = false, callback: (LyricsEntity?) -> Unit) {
        ensureBackgroundThread {
            val id = track.mediaStoreId
            if (id == 0L) {
                callback(null)
                return@ensureBackgroundThread
            }

            val dao = context.getTracksDB().LyricsDao()
            val cached = dao.getLyrics(id)
            if (!forceRefresh && cached != null && (LyricsEntity.hasContent(cached) || cached.notFound)) {
                callback(cached)
                return@ensureBackgroundThread
            }

            if (!forceRefresh) {
                val fromFile = embeddedLyrics(track)
                if (fromFile != null) {
                    dao.insert(fromFile)
                    callback(fromFile)
                    return@ensureBackgroundThread
                }
            }

            if (!canDownload(context)) {
                callback(cached)
                return@ensureBackgroundThread
            }

            val fetched = request(track) ?: LyricsEntity.notFound(id)
            dao.insert(fetched)
            callback(fetched)
        }
    }

    private fun canDownload(context: Context): Boolean {
        val config = context.config
        if (!config.downloadLyrics) return false
        if (!config.lyricsWifiOnly) return true
        return isOnWifi(context)
    }

    private fun isOnWifi(context: Context): Boolean {
        val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return true
        return try {
            val network = manager.activeNetwork
            val capabilities = network?.let { manager.getNetworkCapabilities(it) }
            if (network == null || capabilities == null) {
                false
            } else {
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
            }
        } catch (e: Exception) {
            // Si la consulta de red falla (por ejemplo, si falta la permiso
            // ACCESS_NETWORK_STATE), la app no se cae: se pide la letra igual.
            true
        }
    }

    private fun request(track: Track): LyricsEntity? {
        // Primero la coincidencia exacta, que es la que da la letra sincronizada buena.
        exacta(track)?.let { return it }
        // Si no hay, se busca y se elige el mejor candidato. Muchos archivos traen otro titulo
        // (el del estribillo), otro artista (un cover) o la duracion cambiada.
        return porBusqueda(track)
    }

    private fun exacta(track: Track): LyricsEntity? {
        val url = buildString {
            append(BASE_URL).append("/get")
            append("?track_name=").append(encode(track.title))
            append("&artist_name=").append(encode(track.artist))
            if (track.album.isNotBlank()) append("&album_name=").append(encode(track.album))
            if (track.duration > 0) append("&duration=").append(track.duration)
        }
        return aEntidad(track, pedirObjeto(url))
    }

    private fun porBusqueda(track: Track): LyricsEntity? {
        val candidatos = ArrayList<JSONObject>()
        candidatos.addAll(buscar("track_name=" + encode(track.title) + "&artist_name=" + encode(track.artist)))
        if (candidatos.isEmpty()) {
            candidatos.addAll(buscar("q=" + encode(track.title + " " + track.artist)))
        }
        if (candidatos.isEmpty()) {
            candidatos.addAll(buscar("q=" + encode(track.title)))
        }
        if (candidatos.isEmpty()) return null

        val tituloBuscado = normalizar(track.title)
        val artistaBuscado = normalizar(track.artist)
        var elegido: JSONObject? = null
        var mejoresPuntos = 0

        candidatos.forEach { candidato ->
            val nombre = normalizar(candidato.optString("trackName"))
            val artista = normalizar(candidato.optString("artistName"))
            var puntos = 0
            if (nombre.isNotEmpty() && nombre == tituloBuscado) {
                puntos += 6
            } else if (nombre.isNotEmpty() && (nombre.contains(tituloBuscado) || tituloBuscado.contains(nombre))) {
                puntos += 3
            }
            if (artistaBuscado.isNotEmpty() && artista.isNotEmpty()) {
                if (artista == artistaBuscado) {
                    puntos += 4
                } else if (artista.contains(artistaBuscado) || artistaBuscado.contains(artista)) {
                    puntos += 2
                }
            }
            val duracion = candidato.optDouble("duration", 0.0)
            if (track.duration > 0 && duracion > 0 && kotlin.math.abs(duracion - track.duration) <= 10.0) {
                puntos += 3
            }
            if (candidato.optString("syncedLyrics").isNotBlank()) {
                puntos += 1
            }
            if (puntos > mejoresPuntos) {
                mejoresPuntos = puntos
                elegido = candidato
            }
        }

        // Sin un titulo que coincida de verdad no se acepta nada: mejor no poner letra que poner otra.
        if (elegido == null || mejoresPuntos < 6) return null
        return aEntidad(track, elegido)
    }

    private fun aEntidad(track: Track, json: JSONObject?): LyricsEntity? {
        if (json == null) return null
        if (json.optBoolean("instrumental", false)) {
            return LyricsEntity.notFound(track.mediaStoreId)
        }
        val synced = json.optString("syncedLyrics", "").takeIf { it.isNotBlank() }
        val plain = json.optString("plainLyrics", "").takeIf { it.isNotBlank() }
        if (synced == null && plain == null) return null
        return LyricsEntity(
            mediaStoreId = track.mediaStoreId,
            syncedLrc = synced,
            plainText = plain,
            source = LyricsEntity.SOURCE_LRCLIB
        )
    }

    private fun pedirObjeto(url: String): JSONObject? {
        return try {
            val cuerpo = pedir(url) ?: return null
            JSONObject(cuerpo)
        } catch (ignored: Exception) {
            null
        }
    }

    private fun buscar(consulta: String): List<JSONObject> {
        return try {
            val cuerpo = pedir(BASE_URL + "/search?" + consulta) ?: return emptyList()
            val array = JSONArray(cuerpo)
            (0 until array.length()).map { array.getJSONObject(it) }
        } catch (ignored: Exception) {
            emptyList()
        }
    }

    private fun pedir(url: String): String? {
        var connection: HttpURLConnection? = null
        return try {
            connection = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("User-Agent", USER_AGENT)
                setRequestProperty("Accept", "application/json")
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
            }
            if (connection.responseCode != HttpURLConnection.HTTP_OK) return null
            connection.inputStream.bufferedReader().use { it.readText() }
        } catch (ignored: Exception) {
            null
        } finally {
            connection?.disconnect()
        }
    }

    // Minusculas, sin acentos, sin parentesis y sin las palabras que ensucian los titulos.
    private fun normalizar(texto: String): String {
        val sinAcentos = java.text.Normalizer.normalize(texto, java.text.Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
        return sinAcentos.lowercase()
            .replace(Regex("\\([^)]*\\)|\\[[^]]*]"), " ")
            .replace(Regex("\\b(video|oficial|official|audio|lyric|lyrics|letra|feat|ft|remaster|remastered)\\b"), " ")
            .replace(Regex("[^a-z0-9 ]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun encode(value: String) = URLEncoder.encode(value, "UTF-8")

    /**
     * Reads the lyrics that are already inside the audio file (USLT in MP3, (c)lyr in MP4,
     * LYRICS in FLAC/OGG). Works without internet, which is what the player shows first.
     */
    private fun embeddedLyrics(track: Track): LyricsEntity? {
        val path = track.path
        if (path.isBlank()) return null
        val file = File(path)
        if (!file.exists() || !file.canRead()) return null
        return try {
            val text = AudioFileIO.read(file).tag?.getFirst(FieldKey.LYRICS)
            if (text.isNullOrBlank()) {
                null
            } else {
                val clean = text.trim()
                val synced = if (LrcParser.parse(clean).isNotEmpty()) clean else null
                LyricsEntity(
                    mediaStoreId = track.mediaStoreId,
                    syncedLrc = synced,
                    plainText = if (synced == null) clean else null,
                    source = LyricsEntity.SOURCE_EMBEDDED
                )
            }
        } catch (e: Exception) {
            null
        }
    }
}
