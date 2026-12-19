package org.fossify.musicplayer.fragments

import android.content.Context
import android.content.Intent
import android.text.Editable
import android.text.TextWatcher
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.inputmethod.EditorInfo
import com.google.gson.Gson
import org.fossify.commons.activities.BaseSimpleActivity
import org.fossify.commons.extensions.adjustAlpha
import org.fossify.commons.extensions.beGoneIf
import org.fossify.commons.extensions.beVisibleIf
import org.fossify.commons.extensions.hideKeyboard
import org.fossify.commons.extensions.normalizeString
import org.fossify.commons.helpers.ensureBackgroundThread
import org.fossify.musicplayer.R
import org.fossify.musicplayer.activities.SimpleActivity
import org.fossify.musicplayer.activities.TracksActivity
import org.fossify.musicplayer.adapters.BuscarAlbumesAdapter
import org.fossify.musicplayer.adapters.TracksAdapter
import org.fossify.musicplayer.databinding.FragmentBuscarBinding
import org.fossify.musicplayer.databinding.ItemBusquedaRecienteBinding
import org.fossify.musicplayer.extensions.audioHelper
import org.fossify.musicplayer.extensions.viewBinding
import org.fossify.musicplayer.helpers.ALBUM
import org.fossify.musicplayer.models.Album
import org.fossify.musicplayer.models.Track
import androidx.recyclerview.widget.GridLayoutManager

/**
 * Buscar: se escribe y aparecen los discos y las canciones que coinciden.
 * Las ultimas busquedas se guardan y se ofrecen para repetirlas con un toque.
 */
class BuscarFragment(context: Context, attributeSet: AttributeSet) : MyViewPagerFragment(context, attributeSet) {
    private val binding by viewBinding(FragmentBuscarBinding::bind)
    private var tracks = ArrayList<Track>()
    private var albums = ArrayList<Album>()
    private var listo = false
    private var actividad: BaseSimpleActivity? = null

    private val prefs by lazy { context.getSharedPreferences("musica_busquedas", Context.MODE_PRIVATE) }

    override fun setupFragment(activity: BaseSimpleActivity) {
        actividad = activity
        if (!listo) {
            binding.buscarCampo.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    filtrar(s?.toString() ?: "")
                }

                override fun afterTextChanged(s: Editable?) {}
            })

            binding.buscarCampo.setOnEditorActionListener { _, actionId, _ ->
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    guardarReciente(binding.buscarCampo.text.toString())
                    activity.hideKeyboard()
                    true
                } else {
                    false
                }
            }

            binding.buscarAlbumesLista.layoutManager = GridLayoutManager(context, 3)
            binding.buscarCancionesLista.layoutManager = GridLayoutManager(context, 3)
            val lado = resources.getDimensionPixelSize(org.fossify.commons.R.dimen.normal_margin)
            binding.buscarAlbumesLista.setPadding(lado, 0, lado, 0)
            binding.buscarCancionesLista.setPadding(lado, 0, lado, 0)
            listo = true
        }

        cargar(activity)
        pintarRecientes()
    }

    private fun cargar(activity: BaseSimpleActivity) {
        ensureBackgroundThread {
            val pistas = activity.audioHelper.getAllTracks()
            val discos = activity.audioHelper.getAllAlbums()
            activity.runOnUiThread {
                tracks = pistas
                albums = discos
                filtrar(binding.buscarCampo.text.toString())
            }
        }
    }

    private fun filtrar(texto: String) {
        val buscado = texto.normalizeString()
        if (buscado.isEmpty()) {
            binding.buscarAlbumesLabel.beGoneIf(true)
            binding.buscarAlbumesLista.beGoneIf(true)
            binding.buscarCancionesLabel.beGoneIf(true)
            binding.buscarCancionesLista.beGoneIf(true)
            binding.buscarVacio.beGoneIf(true)
            (binding.buscarAlbumesLista.adapter as? BuscarAlbumesAdapter)?.updateItems(ArrayList())
            (binding.buscarCancionesLista.adapter as? TracksAdapter)?.updateItems(ArrayList())
            return
        }

        val discosEncontrados = ArrayList(albums.filter {
            it.title.normalizeString().contains(buscado, true) || it.artist.normalizeString().contains(buscado, true)
        })

        val pistasEncontradas = ArrayList(tracks.filter {
            it.title.normalizeString().contains(buscado, true) ||
                it.artist.normalizeString().contains(buscado, true) ||
                it.album.normalizeString().contains(buscado, true)
        })

        binding.buscarAlbumesLabel.beVisibleIf(discosEncontrados.isNotEmpty())
        binding.buscarAlbumesLista.beVisibleIf(discosEncontrados.isNotEmpty())
        binding.buscarCancionesLabel.beVisibleIf(pistasEncontradas.isNotEmpty())
        binding.buscarCancionesLista.beVisibleIf(pistasEncontradas.isNotEmpty())
        binding.buscarVacio.beVisibleIf(discosEncontrados.isEmpty() && pistasEncontradas.isEmpty())

        val adapterDiscos = binding.buscarAlbumesLista.adapter as? BuscarAlbumesAdapter
        if (adapterDiscos == null) {
            val activity = actividad ?: return
            BuscarAlbumesAdapter(activity as SimpleActivity, discosEncontrados, binding.buscarAlbumesLista) { pulsado ->
                if (pulsado is Album) {
                    activity.hideKeyboard()
                    Intent(activity, TracksActivity::class.java).apply {
                        putExtra(ALBUM, Gson().toJson(pulsado))
                        activity.startActivity(this)
                    }
                }
            }.apply {
                binding.buscarAlbumesLista.adapter = this
            }
        } else {
            adapterDiscos.updateItems(discosEncontrados)
        }

        val adapterPistas = binding.buscarCancionesLista.adapter as? TracksAdapter
        if (adapterPistas == null) {
            val activity = actividad ?: return
            TracksAdapter(
                activity = activity,
                recyclerView = binding.buscarCancionesLista,
                sourceType = TracksAdapter.TYPE_TRACKS,
                items = pistasEncontradas,
                useGrid = true
            ) { pulsado ->
                if (pulsado is Track) {
                    activity.hideKeyboard()
                    prepareAndPlay(pistasEncontradas, pistasEncontradas.indexOf(pulsado))
                }
            }.apply {
                binding.buscarCancionesLista.adapter = this
            }
        } else {
            adapterPistas.updateItems(pistasEncontradas)
        }
    }

    private fun guardarReciente(texto: String) {
        val limpio = texto.trim()
        if (limpio.isEmpty()) {
            return
        }

        val previas = prefs.getString("lista", "")?.split("\n")?.filter { it.isNotBlank() }?.toMutableList() ?: mutableListOf()
        previas.removeAll { it.equals(limpio, true) }
        previas.add(0, limpio)
        val recortadas = previas.take(5)
        prefs.edit().putString("lista", recortadas.joinToString("\n")).apply()
        pintarRecientes()
    }

    private fun pintarRecientes() {
        val recientes = prefs.getString("lista", "")?.split("\n")?.filter { it.isNotBlank() } ?: emptyList()
        binding.buscarRecientes.removeAllViews()
        binding.buscarRecientesLabel.beVisibleIf(recientes.isNotEmpty())
        val inflador = LayoutInflater.from(context)
        recientes.forEach { texto ->
            val fila = ItemBusquedaRecienteBinding.inflate(inflador, binding.buscarRecientes, false)
            fila.recienteTexto.text = texto
            fila.recienteHolder.setOnClickListener {
                binding.buscarCampo.setText(texto)
                binding.buscarCampo.setSelection(texto.length)
                guardarReciente(texto)
            }
            binding.buscarRecientes.addView(fila.root)
        }
    }

    override fun finishActMode() {}

    override fun onSearchQueryChanged(text: String) {
        binding.buscarCampo.setText(text)
    }

    override fun onSearchClosed() {}

    override fun onSortOpen(activity: SimpleActivity) {}

    override fun setupColors(textColor: Int, adjustedPrimaryColor: Int) {
        binding.buscarTitle.setTextColor(textColor)
        binding.buscarCampo.setTextColor(textColor)
        binding.buscarCampo.setHintTextColor(textColor.adjustAlpha(0.5f))
        binding.buscarRecientesLabel.setTextColor(textColor)
        binding.buscarAlbumesLabel.setTextColor(textColor)
        binding.buscarCancionesLabel.setTextColor(textColor)
        binding.buscarVacio.setTextColor(textColor)
        (binding.buscarAlbumesLista.adapter as? BuscarAlbumesAdapter)?.updateColors(textColor)
        (binding.buscarCancionesLista.adapter as? TracksAdapter)?.updateColors(textColor)
    }
}
