package org.fossify.musicplayer.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.qtalk.recyclerviewfastscroller.RecyclerViewFastScroller
import org.fossify.commons.views.MyRecyclerView
import org.fossify.musicplayer.R
import org.fossify.musicplayer.activities.SimpleActivity
import org.fossify.musicplayer.databinding.ItemNovedadesAlbumBinding
import org.fossify.musicplayer.databinding.ItemNovedadesHeaderBinding
import org.fossify.musicplayer.databinding.ItemNovedadesShelfBinding
import org.fossify.musicplayer.extensions.getAlbumCoverArt
import org.fossify.musicplayer.models.ListItem
import org.fossify.musicplayer.models.NovedadesAlbum
import org.fossify.musicplayer.models.NovedadesHeader
import org.fossify.musicplayer.models.NovedadesShelf

/**
 * Novedades al estilo del Inicio de Apple Music: una cabecera por grupo y, debajo, una
 * estanteria horizontal con los discos de ese grupo.
 */
class NovedadesAdapter(
    activity: SimpleActivity,
    items: ArrayList<ListItem>,
    recyclerView: MyRecyclerView,
    itemClick: (Any) -> Unit
) : BaseMusicAdapter<ListItem>(items, activity, recyclerView, itemClick), RecyclerViewFastScroller.OnPopupTextUpdate {

    private val ITEM_HEADER = 0
    private val ITEM_SHELF = 1
    private val ITEM_ALBUM = 2

    private val shelfPool = RecyclerView.RecycledViewPool()

    override fun getActionMenuId() = R.menu.cab_albums

    override fun getItemViewType(position: Int): Int {
        return when (items.getOrNull(position)) {
            is NovedadesHeader -> ITEM_HEADER
            is NovedadesShelf -> ITEM_SHELF
            else -> ITEM_ALBUM
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = when (viewType) {
            ITEM_HEADER -> ItemNovedadesHeaderBinding.inflate(layoutInflater, parent, false)
            ITEM_SHELF -> ItemNovedadesShelfBinding.inflate(layoutInflater, parent, false)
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
                is NovedadesShelf -> setupShelf(itemView, item)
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

    private fun setupShelf(view: View, item: NovedadesShelf) {
        ItemNovedadesShelfBinding.bind(view).apply {
            novedadesShelfRecycler.apply {
                setRecycledViewPool(shelfPool)
                layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
                adapter = ShelfAlbumAdapter(item.albums) { albumItem -> itemClick(albumItem) }
            }
        }
    }

    private fun setupAlbum(view: View, item: NovedadesAlbum) {
        ItemNovedadesAlbumBinding.bind(view).apply {
            novedadesAlbumTitle.text = item.album.title
            novedadesAlbumArtist.text = item.album.artist
            novedadesAlbumCanciones.text = resources.getQuantityString(
                R.plurals.tracks_plural,
                item.album.trackCnt,
                item.album.trackCnt
            )
            novedadesAlbumCuando.text = item.cuando

            arrayOf(novedadesAlbumTitle, novedadesAlbumArtist).forEach {
                it.setTextColor(textColor)
            }

            context.getAlbumCoverArt(item.album) { coverArt ->
                try {
                    loadImage(novedadesAlbumImage, coverArt, placeholderBig)
                } catch (error: Throwable) {
                    // si la portada falla, la tarjeta se queda con el marcador
                }
            }
        }
    }

    private inner class ShelfAlbumAdapter(
        private val albums: List<NovedadesAlbum>,
        private val onClick: (NovedadesAlbum) -> Unit
    ) : RecyclerView.Adapter<ShelfAlbumAdapter.ShelfViewHolder>() {

        inner class ShelfViewHolder(val binding: ItemNovedadesAlbumBinding) :
            RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ShelfViewHolder {
            val binding = ItemNovedadesAlbumBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ShelfViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ShelfViewHolder, position: Int) {
            val item = albums[position]
            with(holder.binding) {
                novedadesAlbumTitle.text = item.album.title
                novedadesAlbumArtist.text = item.album.artist
                novedadesAlbumCanciones.text = ""
                novedadesAlbumCuando.text = item.cuando

                arrayOf(novedadesAlbumTitle, novedadesAlbumArtist).forEach {
                    it.setTextColor(textColor)
                }

                activity.getAlbumCoverArt(item.album) { coverArt ->
                    try {
                        loadImage(novedadesAlbumImage, coverArt, placeholderBig)
                    } catch (error: Throwable) {
                        // si la portada falla, la tarjeta se queda con el marcador
                    }
                }

                root.setOnClickListener { onClick(item) }
            }
        }

        override fun getItemCount(): Int = albums.size
    }
}
