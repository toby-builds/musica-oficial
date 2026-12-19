package org.fossify.musicplayer.fragments

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.util.AttributeSet
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.google.android.material.tabs.TabLayout
import org.fossify.commons.activities.BaseSimpleActivity
import org.fossify.commons.extensions.getProperPrimaryColor
import org.fossify.commons.extensions.getProperTextColor
import org.fossify.commons.extensions.onTabSelectionChanged
import org.fossify.musicplayer.R
import org.fossify.musicplayer.activities.SimpleActivity
import org.fossify.musicplayer.adapters.ViewPagerAdapter
import org.fossify.musicplayer.databinding.FragmentBibliotecaBinding
import org.fossify.musicplayer.extensions.getVisibleTabs
import org.fossify.musicplayer.extensions.viewBinding
import org.fossify.musicplayer.helpers.TAB_ALBUMS
import org.fossify.musicplayer.helpers.TAB_ARTISTS
import org.fossify.musicplayer.helpers.TAB_FOLDERS
import org.fossify.musicplayer.helpers.TAB_PLAYLISTS
import org.fossify.musicplayer.helpers.TAB_TRACKS

/**
 * Biblioteca: las pildoras de siempre (Canciones, Albumes, Artistas, Listas, Carpetas)
 * dentro de una sola pestana de abajo.
 */
class BibliotecaFragment(context: Context, attributeSet: AttributeSet) : MyViewPagerFragment(context, attributeSet) {
    private val binding by viewBinding(FragmentBibliotecaBinding::bind)
    private var actividad: BaseSimpleActivity? = null

    override fun setupFragment(activity: BaseSimpleActivity) {
        actividad = activity
        val adapter = binding.bibliotecaPager.adapter
        if (adapter == null) {
            val pestanas = activity.getVisibleTabs()
            binding.bibliotecaPager.adapter = ViewPagerAdapter(activity as SimpleActivity, pestanas)
            binding.bibliotecaPager.offscreenPageLimit = pestanas.size - 1

            binding.bibliotecaTabs.removeAllTabs()
            pestanas.forEach { valor ->
                binding.bibliotecaTabs.newTab().setText(getTabLabel(valor)).apply {
                    binding.bibliotecaTabs.addTab(this)
                }
            }

            // La biblioteca abre en Canciones, como la pantalla aprobada.
            val indiceCanciones = pestanas.indexOf(TAB_TRACKS)
            if (indiceCanciones >= 0) {
                binding.bibliotecaPager.currentItem = indiceCanciones
            }

            binding.bibliotecaTabs.onTabSelectionChanged(
                tabUnselectedAction = { pintarPestanas(activity) },
                tabSelectedAction = {
                    binding.bibliotecaPager.currentItem = it.position
                    pintarPestanas(activity)
                    binding.bibliotecaPager.post {
                        (binding.bibliotecaPager.adapter as? ViewPagerAdapter)?.getFragmentAt(it.position)
                            ?.onSearchQueryChanged("")
                    }
                }
            )
        } else {
            (adapter as ViewPagerAdapter).getAllFragments().forEach {
                it.setupFragment(activity)
            }
        }

        binding.bibliotecaTabs.getTabAt(binding.bibliotecaPager.currentItem)?.select()
        // La tira arranca en la primera pestana, sin desplazamiento inicial.
        binding.bibliotecaTabs.post { binding.bibliotecaTabs.setScrollPosition(0, 0f, true) }
        pintarPestanas(activity)
    }

    private fun getTabLabel(tab: Int): String {
        val id = when (tab) {
            TAB_PLAYLISTS -> R.string.playlists
            TAB_FOLDERS -> R.string.folders
            TAB_ARTISTS -> R.string.artists
            TAB_ALBUMS -> R.string.albums
            else -> R.string.tracks
        }

        return context.getString(id)
    }

    private fun pintarPestanas(activity: BaseSimpleActivity) {
        val primario = activity.getProperPrimaryColor()
        val texto = activity.getProperTextColor()
        for (i in 0 until binding.bibliotecaTabs.tabCount) {
            val pestana = binding.bibliotecaTabs.getTabAt(i) ?: continue
            val elegida = i == binding.bibliotecaPager.currentItem
            pestana.view.background = if (elegida) {
                GradientDrawable().apply {
                    cornerRadius = 100f
                    setColor(primario)
                }
            } else {
                null
            }

            (pestana.view as? ViewGroup)?.let { grupo ->
                for (j in 0 until grupo.childCount) {
                    (grupo.getChildAt(j) as? TextView)?.setTextColor(if (elegida) Color.WHITE else texto)
                }
            }
        }
    }

    fun adaptadorInterno() = binding.bibliotecaPager.adapter as? ViewPagerAdapter

    private fun fragmentoActual(): MyViewPagerFragment? = (binding.bibliotecaPager.adapter as? ViewPagerAdapter)?.getCurrentFragment()

    override fun finishActMode() {
        (binding.bibliotecaPager.adapter as? ViewPagerAdapter)?.getAllFragments()?.forEach {
            it.finishActMode()
        }
    }

    override fun onSearchQueryChanged(text: String) {
        fragmentoActual()?.onSearchQueryChanged(text)
    }

    override fun onSearchClosed() {
        (binding.bibliotecaPager.adapter as? ViewPagerAdapter)?.getAllFragments()?.forEach {
            it.onSearchClosed()
        }
    }

    override fun onSortOpen(activity: SimpleActivity) {
        fragmentoActual()?.onSortOpen(activity)
    }

    override fun setupColors(textColor: Int, adjustedPrimaryColor: Int) {
        actividad?.let { pintarPestanas(it) }
        (binding.bibliotecaPager.adapter as? ViewPagerAdapter)?.getAllFragments()?.forEach {
            it.setupColors(textColor, adjustedPrimaryColor)
        }
    }
}
