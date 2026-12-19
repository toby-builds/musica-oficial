package org.fossify.musicplayer.fragments

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import org.fossify.commons.activities.BaseSimpleActivity
import org.fossify.commons.extensions.beVisibleIf
import org.fossify.commons.extensions.getFormattedDuration
import org.fossify.commons.extensions.getProperTextColor
import org.fossify.commons.helpers.ensureBackgroundThread
import org.fossify.musicplayer.activities.SimpleActivity
import org.fossify.musicplayer.databinding.FragmentEscucharBinding
import org.fossify.musicplayer.databinding.ItemEscucharBinding
import org.fossify.musicplayer.extensions.audioHelper
import org.fossify.musicplayer.extensions.getTrackCoverArt
import org.fossify.musicplayer.extensions.viewBinding
import org.fossify.musicplayer.helpers.HistorialReproduccion
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestOptions
import org.fossify.musicplayer.models.Track

/**
 * Escuchar: lo ultimo que sono, lo que mas suena y lo ultimo que llego al telefono.
 * Si todavia no hay historial, igual muestra lo ultimo agregado: nunca queda en blanco.
 */
class EscucharFragment(context: Context, attributeSet: AttributeSet) : MyViewPagerFragment(context, attributeSet) {
    private val binding by viewBinding(FragmentEscucharBinding::bind)
    private var actividad: BaseSimpleActivity? = null
    private var todas = ArrayList<Track>()

    override fun setupFragment(activity: BaseSimpleActivity) {
        actividad = activity
        cargar(activity)
    }

    private fun cargar(activity: BaseSimpleActivity) {
        ensureBackgroundThread {
            val pistas = activity.audioHelper.getAllTracks()
            val historial = HistorialReproduccion.entradas(activity)
            activity.runOnUiThread {
                todas = pistas
                pintar(pistas, historial)
            }
        }
    }

    private fun pintar(pistas: List<Track>, historial: Map<String, HistorialReproduccion.Entrada>) {
        val conHistorial = pistas.filter { historial.containsKey(it.path) }

        val ultimas = conHistorial
            .sortedByDescending { historial[it.path]?.ultima ?: 0L }
            .take(MAXIMO_POR_SECCION)

        val masEscuchadas = conHistorial
            .sortedByDescending { historial[it.path]?.veces ?: 0 }
            .take(MAXIMO_POR_SECCION)

        val recienAgregadas = pistas
            .sortedByDescending { it.dateAdded }
            .take(MAXIMO_POR_SECCION)

        pintarSeccion(binding.escucharUltimoLabel, binding.escucharUltimoLista, ultimas)
        pintarSeccion(binding.escucharMasLabel, binding.escucharMasLista, masEscuchadas)
        pintarSeccion(binding.escucharAgregadoLabel, binding.escucharAgregadoLista, recienAgregadas)

        val hayAlgo = ultimas.isNotEmpty() || masEscuchadas.isNotEmpty() || recienAgregadas.isNotEmpty()
        binding.escucharVacio.beVisibleIf(!hayAlgo)
    }

    private fun pintarSeccion(etiqueta: android.view.View, contenedor: android.widget.LinearLayout, pistas: List<Track>) {
        contenedor.removeAllViews()
        etiqueta.beVisibleIf(pistas.isNotEmpty())
        contenedor.beVisibleIf(pistas.isNotEmpty())
        if (pistas.isEmpty()) {
            return
        }

        val inflador = LayoutInflater.from(context)
        pistas.forEachIndexed { indice, pista ->
            val fila = ItemEscucharBinding.inflate(inflador, contenedor, false)
            // El color de la letra se fija aqui, al crear la fila: las que llegan despues
            // de setupColors se quedaban con el color heredado del tema y en modo claro
            // salian blancas sobre el fondo blanco.
            val colorTexto = context.getProperTextColor()
            fila.escucharFilaTitulo.setTextColor(colorTexto)
            fila.escucharFilaInfo.setTextColor(colorTexto)
            fila.escucharFilaTitulo.text = pista.title
            fila.escucharFilaInfo.text = "${pista.artist} \u00b7 ${pista.duration.getFormattedDuration()}"
            context.getTrackCoverArt(pista) { portada ->
                try {
                    loadCover(fila, portada)
                } catch (ignored: Throwable) {
                }
            }
            fila.root.setOnClickListener {
                prepareAndPlay(pistas.toList(), indice)
            }
            contenedor.addView(fila.root)
        }
    }

    private fun loadCover(fila: ItemEscucharBinding, portada: Any?) {
        val activity = actividad ?: return
        val opciones = RequestOptions().transform(CenterCrop(), RoundedCorners(12))
        Glide.with(activity)
            .load(portada)
            .apply(opciones)
            .into(fila.escucharFilaImagen)
    }

    override fun finishActMode() {}

    override fun onSearchQueryChanged(text: String) {}

    override fun onSearchClosed() {}

    override fun onSortOpen(activity: SimpleActivity) {}

    override fun setupColors(textColor: Int, adjustedPrimaryColor: Int) {
        binding.escucharTitle.setTextColor(textColor)
        binding.escucharUltimoLabel.setTextColor(textColor)
        binding.escucharMasLabel.setTextColor(textColor)
        binding.escucharAgregadoLabel.setTextColor(textColor)
        binding.escucharVacio.setTextColor(textColor)
        for (contenedor in listOf(binding.escucharUltimoLista, binding.escucharMasLista, binding.escucharAgregadoLista)) {
            for (i in 0 until contenedor.childCount) {
                val fila = contenedor.getChildAt(i)
                (fila.findViewById<android.widget.TextView>(org.fossify.musicplayer.R.id.escuchar_fila_titulo))?.setTextColor(textColor)
                (fila.findViewById<android.widget.TextView>(org.fossify.musicplayer.R.id.escuchar_fila_info))?.setTextColor(textColor)
            }
        }
    }

    companion object {
        private const val MAXIMO_POR_SECCION = 10
    }
}
