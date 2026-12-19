package org.fossify.musicplayer.helpers

import android.content.Context
import androidx.media3.common.MediaItem
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import org.fossify.musicplayer.extensions.toTrack

/**
 * Cuenta cuantas veces suena cada cancion y cuando fue la ultima vez.
 * Se guarda aparte, en las preferencias de la app: no toca la biblioteca ni borra nada.
 */
object HistorialReproduccion {
    private const val PREFS = "musica_historial"
    private const val CLAVE = "entradas"
    private const val MAXIMO = 300

    data class Entrada(val veces: Int = 0, val ultima: Long = 0L)

    private fun leer(context: Context): MutableMap<String, Entrada> {
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val texto = prefs.getString(CLAVE, null) ?: return mutableMapOf()
        return try {
            val tipo = object : TypeToken<MutableMap<String, Entrada>>() {}.type
            Gson().fromJson<MutableMap<String, Entrada>>(texto, tipo) ?: mutableMapOf()
        } catch (ignored: Exception) {
            mutableMapOf()
        }
    }

    private fun guardar(context: Context, entradas: Map<String, Entrada>) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs.edit().putString(CLAVE, Gson().toJson(entradas)).apply()
    }

    /** Anota que una cancion empezo a sonar. */
    fun registrar(context: Context, item: MediaItem?) {
        val clave = item?.toTrack()?.path ?: return
        if (clave.isEmpty()) return
        val entradas = leer(context)
        val anterior = entradas[clave] ?: Entrada()
        entradas[clave] = Entrada(anterior.veces + 1, System.currentTimeMillis())
        if (entradas.size > MAXIMO) {
            entradas.entries.sortedBy { it.value.ultima }
                .take(entradas.size - MAXIMO)
                .forEach { entradas.remove(it.key) }
        }
        guardar(context, entradas)
    }

    fun entradas(context: Context): Map<String, Entrada> = leer(context)
}
