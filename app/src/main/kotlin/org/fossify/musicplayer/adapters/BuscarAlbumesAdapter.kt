package org.fossify.musicplayer.adapters

import android.view.View
import android.view.ViewGroup
import com.qtalk.recyclerviewfastscroller.RecyclerViewFastScroller
import org.fossify.commons.extensions.setupViewBackground
import org.fossify.commons.views.MyRecyclerView
import org.fossify.musicplayer.R
import org.fossify.musicplayer.activities.SimpleActivity
import org.fossify.musicplayer.databinding.ItemBuscarAlbumBinding
import org.fossify.musicplayer.extensions.getAlbumCoverArt
import org.fossify.musicplayer.models.Album

/** Cuadricula de albumes en la pantalla de buscar. */
class BuscarAlbumesAdapter(
    activity: SimpleActivity,
    items: ArrayList<Album>,
    recyclerView: MyRecyclerView,
    itemClick: (Any) -> Unit
) : BaseMusicAdapter<Album>(items, activity, recyclerView, itemClick), RecyclerViewFastScroller.OnPopupTextUpdate {

    override fun getActionMenuId() = R.menu.cab_albums

    override fun actionItemPressed(id: Int) {}

    override fun onChange(position: Int) = items.getOrNull(position)?.title ?: ""

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemBuscarAlbumBinding.inflate(layoutInflater, parent, false)
        return createViewHolder(binding.root)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val album = items.getOrNull(position) ?: return
        holder.bindView(album, allowSingleClick = true, allowLongClick = false) { itemView, _ ->
            setupView(itemView, album)
        }
        bindViewHolder(holder)
    }

    private fun setupView(view: View, album: Album) {
        ItemBuscarAlbumBinding.bind(view).apply {
            root.setupViewBackground(context)
            buscarAlbumTitle.text = album.title
            buscarAlbumArtist.text = album.artist
            buscarAlbumTitle.setTextColor(textColor)
            buscarAlbumArtist.setTextColor(textColor)

            context.getAlbumCoverArt(album) { coverArt ->
                try {
                    loadImage(buscarAlbumImage, coverArt, placeholderBig)
                } catch (error: Throwable) {
                    // si la portada falla, la celda se queda con el marcador
                }
            }
        }
    }
}
