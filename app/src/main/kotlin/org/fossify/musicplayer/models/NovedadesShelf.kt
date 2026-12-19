package org.fossify.musicplayer.models

data class NovedadesShelf(
    val grupo: String,
    val albums: ArrayList<NovedadesAlbum>
) : ListItem()
