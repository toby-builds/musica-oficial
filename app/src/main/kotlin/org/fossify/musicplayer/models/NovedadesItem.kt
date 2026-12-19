package org.fossify.musicplayer.models

/** Filas de la pantalla Novedades: una cabecera de seccion o un album con su antiguedad. */
sealed class NovedadesItem : ListItem()

class NovedadesHeader(val titulo: String) : NovedadesItem()

class NovedadesAlbum(val album: Album, val cuando: String) : NovedadesItem()
