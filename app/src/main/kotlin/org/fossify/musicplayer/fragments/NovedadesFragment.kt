package org.fossify.musicplayer.fragments

import android.content.Context
import android.content.Intent
import android.util.AttributeSet
import com.google.gson.Gson
import org.fossify.commons.activities.BaseSimpleActivity
import org.fossify.commons.extensions.beVisibleIf
import org.fossify.commons.extensions.hideKeyboard
import org.fossify.commons.extensions.normalizeString
import org.fossify.commons.helpers.ensureBackgroundThread
import org.fossify.musicplayer.R
import org.fossify.musicplayer.activities.SimpleActivity
import org.fossify.musicplayer.activities.TracksActivity
import org.fossify.musicplayer.adapters.NovedadesAdapter
import org.fossify.musicplayer.databinding.FragmentNovedadesBinding
import org.fossify.musicplayer.extensions.audioHelper
import org.fossify.musicplayer.extensions.viewBinding
import org.fossify.musicplayer.helpers.ALBUM
import org.fossify.musicplayer.models.Album
import org.fossify.musicplayer.models.ListItem
import org.fossify.musicplayer.models.NovedadesAlbum
import org.fossify.musicplayer.models.NovedadesHeader
import java.util.Calendar

/**
 * Novedades: los discos que llegaron al telefono, agrupados por antiguedad.
 * Solo mira la fecha en que el sistema vio cada archivo, no descarga nada.
 */
class NovedadesFragment(context: Context, attributeSet: AttributeSet) : MyViewPagerFragment(context, attributeSet) {
    private val binding by viewBinding(FragmentNovedadesBinding::bind)
    private var albums: ArrayList<Album> = ArrayList()
    private var filas: ArrayList<ListItem> = ArrayList()

    override fun setupFragment(activity: BaseSimpleActivity) {
        cargar(activity)
    }

    fun cargar(activity: BaseSimpleActivity) {
        ensureBackgroundThread {
            albums = activity.audioHelper.getAllAlbums()
            val agrupadas = agrupar(albums)
            activity.runOnUiThread {
                filas = agrupadas
                binding.novedadesPlaceholder.beVisibleIf(filas.isEmpty())
                val adapter = binding.novedadesList.adapter
                if (adapter == null) {
                    NovedadesAdapter(activity as SimpleActivity, filas, binding.novedadesList) { pulsado ->
                        if (pulsado is NovedadesAlbum) {
                            abrirAlbum(activity, pulsado.album)
                        }
                    }.apply {
                        binding.novedadesList.adapter = this
                    }
                } else {
                    (adapter as NovedadesAdapter).updateItems(filas)
                }
            }
        }
    }

    private fun abrirAlbum(activity: BaseSimpleActivity, album: Album) {
        activity.hideKeyboard()
        Intent(activity, TracksActivity::class.java).apply {
            putExtra(ALBUM, Gson().toJson(album))
            activity.startActivity(this)
        }
    }

    private fun agrupar(albums: ArrayList<Album>): ArrayList<ListItem> {
        val ahora = System.currentTimeMillis() / 1000
        val calendario = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val inicioDeHoy = calendario.timeInMillis / 1000

        val hoy = ArrayList<ListItem>()
        val semana = ArrayList<ListItem>()
        val mes = ArrayList<ListItem>()

        albums.sortedByDescending { it.dateAdded }.forEach { album ->
            if (album.dateAdded <= 0) {
                return@forEach
            }

            val edad = ahora - album.dateAdded
            if (edad > 31L * 24 * 60 * 60) {
                return@forEach
            }

            val fila = NovedadesAlbum(album, cuandoLlego(album.dateAdded, edad, inicioDeHoy))
            when {
                album.dateAdded >= inicioDeHoy -> hoy.add(fila)
                edad < 7L * 24 * 60 * 60 -> semana.add(fila)
                else -> mes.add(fila)
            }
        }

        val resultado = ArrayList<ListItem>()
        if (hoy.isNotEmpty()) {
            resultado.add(NovedadesHeader(context.getString(R.string.novedades_hoy)))
            resultado.addAll(hoy)
        }
        if (semana.isNotEmpty()) {
            resultado.add(NovedadesHeader(context.getString(R.string.novedades_semana)))
            resultado.addAll(semana)
        }
        if (mes.isNotEmpty()) {
            resultado.add(NovedadesHeader(context.getString(R.string.novedades_mes)))
            resultado.addAll(mes)
        }
        return resultado
    }

    private fun cuandoLlego(dateAdded: Int, edad: Long, inicioDeHoy: Long): String {
        return when {
            dateAdded >= inicioDeHoy -> {
                val horas = (edad / (60 * 60)).coerceAtLeast(1)
                resources.getQuantityString(R.plurals.novedades_horas, horas.toInt(), horas.toInt())
            }

            edad < 7L * 24 * 60 * 60 -> {
                val dias = (edad / (24 * 60 * 60)).coerceAtLeast(1)
                resources.getQuantityString(R.plurals.novedades_dias, dias.toInt(), dias.toInt())
            }

            else -> {
                val semanas = (edad / (7L * 24 * 60 * 60)).coerceAtLeast(1)
                resources.getQuantityString(R.plurals.novedades_semanas, semanas.toInt(), semanas.toInt())
            }
        }
    }

    override fun finishActMode() {
        (binding.novedadesList.adapter as? NovedadesAdapter)?.finishActMode()
    }

    override fun onSearchQueryChanged(text: String) {
        val buscado = text.normalizeString()
        val filtradas = ArrayList<ListItem>()
        if (buscado.isEmpty()) {
            filtradas.addAll(filas)
        } else {
            filas.forEach { fila ->
                if (fila is NovedadesAlbum) {
                    val album = fila.album
                    if (album.title.normalizeString().contains(buscado, true) || album.artist.normalizeString().contains(buscado, true)) {
                        filtradas.add(fila)
                    }
                }
            }
        }
        (binding.novedadesList.adapter as? NovedadesAdapter)?.updateItems(filtradas)
        binding.novedadesPlaceholder.beVisibleIf(filtradas.isEmpty())
    }

    override fun onSearchClosed() {
        (binding.novedadesList.adapter as? NovedadesAdapter)?.updateItems(filas)
        binding.novedadesPlaceholder.beVisibleIf(filas.isEmpty())
    }

    override fun onSortOpen(activity: SimpleActivity) {
        cargar(activity)
    }

    override fun setupColors(textColor: Int, adjustedPrimaryColor: Int) {
        binding.novedadesTitle.setTextColor(textColor)
        binding.novedadesSubtitle.setTextColor(textColor)
        binding.novedadesPlaceholder.setTextColor(textColor)
        (binding.novedadesList.adapter as? NovedadesAdapter)?.updateColors(textColor)
    }
}
