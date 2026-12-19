package org.fossify.musicplayer.adapters

import android.view.View
import android.view.ViewGroup
import com.qtalk.recyclerviewfastscroller.RecyclerViewFastScroller
import org.fossify.commons.extensions.setupViewBackground
import org.fossify.commons.views.MyRecyclerView
import org.fossify.musicplayer.R
import org.fossify.musicplayer.activities.SimpleActivity
import org.fossify.musicplayer.databinding.ItemNovedadesAlbumBinding
import org.fossify.musicplayer.databinding.ItemNovedadesHeaderBinding
import org.fossify.musicplayer.extensions.getAlbumCoverArt
import org.fossify.musicplayer.models.ListItem
import org.fossify.musicplayer.models.NovedadesAlbum
import org.fossify.musicplayer.models.NovedadesHeader

class NovedadesAdapter(
    activity: SimpleActivity,
    items: ArrayList<ListItem>,
    recyclerView: MyRecyclerView,
    itemClick: (Any) -> Unit
) : BaseMusicAdapter<ListItem>(items, activity, recyclerView, itemClick), RecyclerViewFastScroller.OnPopupTextUpdate {

    private val ITEM_HEADER = 0
    private val ITEM_ALBUM = 1

    override fun getActionMenuId() = R.menu.cab_albums

    override fun getItemViewType(position: Int): Int {
        return when (items.getOrNull(position)) {
            is NovedadesHeader -> ITEM_HEADER
            else -> ITEM_ALBUM
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = when (viewType) {
            ITEM_HEADER -> ItemNovedadesHeaderBinding.inflate(layoutInflater, parent, false)
            else -> ItemNovedadesAlbumBinding.inflate(layoutInflater, parent, false)
        }

        return createViewHolder(binding.root)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items.getOrNull(position) ?: return
        val esAlbum = item is NovedadesAlbum
        holder.bindView(item, allowSingleClick = esAlbum, allowLongClick = false) { itemView, _ ->
            when (item) {
                is NovedadesHeader -> setupHeader(itemView, item)
                is NovedadesAlbum -> setupAlbum(itemView, item)
            }
        }
        bindViewHolder(holder)
    }

    override fun actionItemPressed(id: Int) {}

    override fun onChange(position: Int) = ""

    private fun setupHeader(view: View, item: NovedadesHeader) {
        ItemNovedadesHeaderBinding.bind(view).apply {
            novedadesSeccion.text = item.titulo
            novedadesSeccion.setTextColor(textColor)
        }
    }

    private fun setupAlbum(view: View, item: NovedadesAlbum) {
        ItemNovedadesAlbumBinding.bind(view).apply {
            root.setupViewBackground(context)
            novedadesAlbumTitle.text = item.album.title
            novedadesAlbumArtist.text = item.album.artist
            val canciones = resources.getQuantityString(R.plurals.tracks_plural, item.album.trackCnt, item.album.trackCnt)
            novedadesAlbumCanciones.text = canciones
            novedadesAlbumCuando.text = item.cuando

            arrayOf(novedadesAlbumTitle, novedadesAlbumArtist, novedadesAlbumCanciones, novedadesAlbumCuando).forEach {
                it.setTextColor(textColor)
            }

            context.getAlbumCoverArt(item.album) { coverArt ->
                try {
                    loadImage(novedadesAlbumImage, coverArt, placeholderBig)
                } catch (error: Throwable) {
                    // si la portada falla, la fila se queda con el marcador
                }
            }
        }
    }
}
