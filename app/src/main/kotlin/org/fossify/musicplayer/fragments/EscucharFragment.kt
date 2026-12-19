package org.fossify.musicplayer.fragments

import android.content.Context
import android.util.AttributeSet
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.widget.NestedScrollView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestOptions
import org.fossify.commons.activities.BaseSimpleActivity
import org.fossify.commons.extensions.beVisibleIf
import org.fossify.commons.extensions.getFormattedDuration
import org.fossify.commons.helpers.ensureBackgroundThread
import org.fossify.musicplayer.R
import org.fossify.musicplayer.activities.SimpleActivity
import org.fossify.musicplayer.databinding.FragmentEscucharBinding
import org.fossify.musicplayer.databinding.ItemEscucharBinding
import org.fossify.musicplayer.extensions.audioHelper
import org.fossify.musicplayer.extensions.getTrackCoverArt
import org.fossify.musicplayer.extensions.viewBinding
import org.fossify.musicplayer.helpers.HistorialReproduccion
import org.fossify.musicplayer.models.Track

class EscucharFragment(context: Context, attributeSet: AttributeSet) : MyViewPagerFragment(context, attributeSet) {
    private val binding by viewBinding(FragmentEscucharBinding::bind)
    private var actividad: BaseSimpleActivity? = null
    private var todas = ArrayList<Track>()
    private var scrollListenerAttached = false

    override fun setupFragment(activity: BaseSimpleActivity) {
        actividad = activity
        configurarEncabezadoColapsable()
        cargar(activity)
    }

    private fun configurarEncabezadoColapsable() {
        if (scrollListenerAttached) return
        scrollListenerAttached = true

        val rango = dpToPx(44f).coerceAtLeast(1f)
        binding.escucharScroll.setOnScrollChangeListener(
            NestedScrollView.OnScrollChangeListener { _, _, scrollY, _, _ ->
                val progreso = (scrollY / rango).coerceIn(0f, 1f)
                val escala = 1f - (0.22f * progreso)
                binding.escucharTitle.scaleX = escala
                binding.escucharTitle.scaleY = escala
                binding.escucharTitle.alpha = 1f - (0.85f * progreso)
                binding.escucharCollapsedHeader.alpha = progreso
            }
        )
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

    private fun pintarSeccion(etiqueta: View, contenedor: LinearLayout, pistas: List<Track>) {
        contenedor.removeAllViews()
        etiqueta.beVisibleIf(pistas.isNotEmpty())
        contenedor.beVisibleIf(pistas.isNotEmpty())
        if (pistas.isEmpty()) return

        val inflador = LayoutInflater.from(context)
        val colorTitulo = ContextCompat.getColor(context, R.color.apple_text_1)
        val colorSubtitulo = ContextCompat.getColor(context, R.color.apple_text_2)
        val colorDuracion = ContextCompat.getColor(context, R.color.apple_text_3)

        pistas.forEachIndexed { indice, pista ->
            val fila = ItemEscucharBinding.inflate(inflador, contenedor, false)
            fila.escucharFilaTitulo.setTextColor(colorTitulo)
            fila.escucharFilaInfo.setTextColor(colorSubtitulo)
            fila.escucharFilaDuracion.setTextColor(colorDuracion)

            fila.escucharFilaTitulo.text = pista.title
            fila.escucharFilaInfo.text = nombreArtista(pista.artist)
            fila.escucharFilaDuracion.text = pista.duration.getFormattedDuration()
            fila.escucharFilaDivisor.visibility = if (indice == pistas.lastIndex) View.GONE else View.VISIBLE

            context.getTrackCoverArt(pista) { portada ->
                try {
                    loadCover(fila, portada)
                } catch (_: Throwable) {
                }
            }
            fila.root.setOnClickListener {
                prepareAndPlay(pistas.toList(), indice)
            }
            contenedor.addView(fila.root)
        }
    }

    /** El almacenamiento del telefono devuelve "<unknown>" cuando no hay etiqueta de artista. */
    private fun nombreArtista(artista: String): String {
        val limpio = artista.trim()
        return if (limpio.isEmpty() || limpio == android.provider.MediaStore.UNKNOWN_STRING || limpio == "<unknown>") "" else limpio
    }

    private fun loadCover(fila: ItemEscucharBinding, portada: Any?) {
        val activity = actividad ?: return
        val radioPx = dpToPx(4f).toInt().coerceAtLeast(1)
        val opciones = RequestOptions().transform(CenterCrop(), RoundedCorners(radioPx))
        Glide.with(activity)
            .load(portada)
            .apply(opciones)
            .into(fila.escucharFilaImagen)
    }

    private fun dpToPx(dp: Float): Float =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, resources.displayMetrics)

    override fun finishActMode() {}

    override fun onSearchQueryChanged(text: String) {}

    override fun onSearchClosed() {}

    override fun onSortOpen(activity: SimpleActivity) {}

    override fun setupColors(textColor: Int, adjustedPrimaryColor: Int) {
        val colorTitulo = ContextCompat.getColor(context, R.color.apple_text_1)
        val colorSubtitulo = ContextCompat.getColor(context, R.color.apple_text_2)
        val colorDuracion = ContextCompat.getColor(context, R.color.apple_text_3)

        binding.escucharTitle.setTextColor(colorTitulo)
        binding.escucharCollapsedTitle.setTextColor(colorTitulo)
        binding.escucharUltimoLabel.setTextColor(colorTitulo)
        binding.escucharMasLabel.setTextColor(colorTitulo)
        binding.escucharAgregadoLabel.setTextColor(colorTitulo)
        binding.escucharVacio.setTextColor(colorSubtitulo)

        for (contenedor in listOf(binding.escucharUltimoLista, binding.escucharMasLista, binding.escucharAgregadoLista)) {
            for (i in 0 until contenedor.childCount) {
                val fila = contenedor.getChildAt(i)
                fila.findViewById<TextView>(R.id.escuchar_fila_titulo)?.setTextColor(colorTitulo)
                fila.findViewById<TextView>(R.id.escuchar_fila_info)?.setTextColor(colorSubtitulo)
                fila.findViewById<TextView>(R.id.escuchar_fila_duracion)?.setTextColor(colorDuracion)
            }
        }
    }

    companion object {
        private const val MAXIMO_POR_SECCION = 10
    }
}
