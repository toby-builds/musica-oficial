package org.fossify.musicplayer.interfaces

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.util.appendPlaceholders
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performBlocking
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlin.text.StringBuilder
import org.fossify.musicplayer.models.Track

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class SongsDao_Impl(
  __db: RoomDatabase,
) : SongsDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfTrack: EntityInsertAdapter<Track>
  init {
    this.__db = __db
    this.__insertAdapterOfTrack = object : EntityInsertAdapter<Track>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `tracks` (`id`,`media_store_id`,`title`,`artist`,`path`,`duration`,`album`,`genre`,`cover_art`,`playlist_id`,`track_id`,`disc_number`,`folder_name`,`album_id`,`artist_id`,`genre_id`,`year`,`date_added`,`order_in_playlist`,`flags`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: Track) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.mediaStoreId)
        statement.bindText(3, entity.title)
        statement.bindText(4, entity.artist)
        statement.bindText(5, entity.path)
        statement.bindLong(6, entity.duration.toLong())
        statement.bindText(7, entity.album)
        statement.bindText(8, entity.genre)
        statement.bindText(9, entity.coverArt)
        statement.bindLong(10, entity.playListId.toLong())
        val _tmpTrackId: Int? = entity.trackId
        if (_tmpTrackId == null) {
          statement.bindNull(11)
        } else {
          statement.bindLong(11, _tmpTrackId.toLong())
        }
        val _tmpDiscNumber: Int? = entity.discNumber
        if (_tmpDiscNumber == null) {
          statement.bindNull(12)
        } else {
          statement.bindLong(12, _tmpDiscNumber.toLong())
        }
        statement.bindText(13, entity.folderName)
        statement.bindLong(14, entity.albumId)
        statement.bindLong(15, entity.artistId)
        statement.bindLong(16, entity.genreId)
        statement.bindLong(17, entity.year.toLong())
        statement.bindLong(18, entity.dateAdded.toLong())
        statement.bindLong(19, entity.orderInPlaylist.toLong())
        statement.bindLong(20, entity.flags.toLong())
      }
    }
  }

  public override fun insert(track: Track): Unit = performBlocking(__db, false, true) { _connection ->
    __insertAdapterOfTrack.insert(_connection, track)
  }

  public override fun insertAll(tracks: List<Track>): Unit = performBlocking(__db, false, true) { _connection ->
    __insertAdapterOfTrack.insert(_connection, tracks)
  }

  public override fun getAll(): List<Track> {
    val _sql: String = "SELECT * FROM tracks"
    return performBlocking(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfMediaStoreId: Int = getColumnIndexOrThrow(_stmt, "media_store_id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfArtist: Int = getColumnIndexOrThrow(_stmt, "artist")
        val _columnIndexOfPath: Int = getColumnIndexOrThrow(_stmt, "path")
        val _columnIndexOfDuration: Int = getColumnIndexOrThrow(_stmt, "duration")
        val _columnIndexOfAlbum: Int = getColumnIndexOrThrow(_stmt, "album")
        val _columnIndexOfGenre: Int = getColumnIndexOrThrow(_stmt, "genre")
        val _columnIndexOfCoverArt: Int = getColumnIndexOrThrow(_stmt, "cover_art")
        val _columnIndexOfPlayListId: Int = getColumnIndexOrThrow(_stmt, "playlist_id")
        val _columnIndexOfTrackId: Int = getColumnIndexOrThrow(_stmt, "track_id")
        val _columnIndexOfDiscNumber: Int = getColumnIndexOrThrow(_stmt, "disc_number")
        val _columnIndexOfFolderName: Int = getColumnIndexOrThrow(_stmt, "folder_name")
        val _columnIndexOfAlbumId: Int = getColumnIndexOrThrow(_stmt, "album_id")
        val _columnIndexOfArtistId: Int = getColumnIndexOrThrow(_stmt, "artist_id")
        val _columnIndexOfGenreId: Int = getColumnIndexOrThrow(_stmt, "genre_id")
        val _columnIndexOfYear: Int = getColumnIndexOrThrow(_stmt, "year")
        val _columnIndexOfDateAdded: Int = getColumnIndexOrThrow(_stmt, "date_added")
        val _columnIndexOfOrderInPlaylist: Int = getColumnIndexOrThrow(_stmt, "order_in_playlist")
        val _columnIndexOfFlags: Int = getColumnIndexOrThrow(_stmt, "flags")
        val _result: MutableList<Track> = mutableListOf()
        while (_stmt.step()) {
          val _item: Track
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpMediaStoreId: Long
          _tmpMediaStoreId = _stmt.getLong(_columnIndexOfMediaStoreId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpArtist: String
          _tmpArtist = _stmt.getText(_columnIndexOfArtist)
          val _tmpPath: String
          _tmpPath = _stmt.getText(_columnIndexOfPath)
          val _tmpDuration: Int
          _tmpDuration = _stmt.getLong(_columnIndexOfDuration).toInt()
          val _tmpAlbum: String
          _tmpAlbum = _stmt.getText(_columnIndexOfAlbum)
          val _tmpGenre: String
          _tmpGenre = _stmt.getText(_columnIndexOfGenre)
          val _tmpCoverArt: String
          _tmpCoverArt = _stmt.getText(_columnIndexOfCoverArt)
          val _tmpPlayListId: Int
          _tmpPlayListId = _stmt.getLong(_columnIndexOfPlayListId).toInt()
          val _tmpTrackId: Int?
          if (_stmt.isNull(_columnIndexOfTrackId)) {
            _tmpTrackId = null
          } else {
            _tmpTrackId = _stmt.getLong(_columnIndexOfTrackId).toInt()
          }
          val _tmpDiscNumber: Int?
          if (_stmt.isNull(_columnIndexOfDiscNumber)) {
            _tmpDiscNumber = null
          } else {
            _tmpDiscNumber = _stmt.getLong(_columnIndexOfDiscNumber).toInt()
          }
          val _tmpFolderName: String
          _tmpFolderName = _stmt.getText(_columnIndexOfFolderName)
          val _tmpAlbumId: Long
          _tmpAlbumId = _stmt.getLong(_columnIndexOfAlbumId)
          val _tmpArtistId: Long
          _tmpArtistId = _stmt.getLong(_columnIndexOfArtistId)
          val _tmpGenreId: Long
          _tmpGenreId = _stmt.getLong(_columnIndexOfGenreId)
          val _tmpYear: Int
          _tmpYear = _stmt.getLong(_columnIndexOfYear).toInt()
          val _tmpDateAdded: Int
          _tmpDateAdded = _stmt.getLong(_columnIndexOfDateAdded).toInt()
          val _tmpOrderInPlaylist: Int
          _tmpOrderInPlaylist = _stmt.getLong(_columnIndexOfOrderInPlaylist).toInt()
          val _tmpFlags: Int
          _tmpFlags = _stmt.getLong(_columnIndexOfFlags).toInt()
          _item = Track(_tmpId,_tmpMediaStoreId,_tmpTitle,_tmpArtist,_tmpPath,_tmpDuration,_tmpAlbum,_tmpGenre,_tmpCoverArt,_tmpPlayListId,_tmpTrackId,_tmpDiscNumber,_tmpFolderName,_tmpAlbumId,_tmpArtistId,_tmpGenreId,_tmpYear,_tmpDateAdded,_tmpOrderInPlaylist,_tmpFlags)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getTracksFromPlaylist(playlistId: Int): List<Track> {
    val _sql: String = "SELECT * FROM tracks WHERE playlist_id = ?"
    return performBlocking(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, playlistId.toLong())
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfMediaStoreId: Int = getColumnIndexOrThrow(_stmt, "media_store_id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfArtist: Int = getColumnIndexOrThrow(_stmt, "artist")
        val _columnIndexOfPath: Int = getColumnIndexOrThrow(_stmt, "path")
        val _columnIndexOfDuration: Int = getColumnIndexOrThrow(_stmt, "duration")
        val _columnIndexOfAlbum: Int = getColumnIndexOrThrow(_stmt, "album")
        val _columnIndexOfGenre: Int = getColumnIndexOrThrow(_stmt, "genre")
        val _columnIndexOfCoverArt: Int = getColumnIndexOrThrow(_stmt, "cover_art")
        val _columnIndexOfPlayListId: Int = getColumnIndexOrThrow(_stmt, "playlist_id")
        val _columnIndexOfTrackId: Int = getColumnIndexOrThrow(_stmt, "track_id")
        val _columnIndexOfDiscNumber: Int = getColumnIndexOrThrow(_stmt, "disc_number")
        val _columnIndexOfFolderName: Int = getColumnIndexOrThrow(_stmt, "folder_name")
        val _columnIndexOfAlbumId: Int = getColumnIndexOrThrow(_stmt, "album_id")
        val _columnIndexOfArtistId: Int = getColumnIndexOrThrow(_stmt, "artist_id")
        val _columnIndexOfGenreId: Int = getColumnIndexOrThrow(_stmt, "genre_id")
        val _columnIndexOfYear: Int = getColumnIndexOrThrow(_stmt, "year")
        val _columnIndexOfDateAdded: Int = getColumnIndexOrThrow(_stmt, "date_added")
        val _columnIndexOfOrderInPlaylist: Int = getColumnIndexOrThrow(_stmt, "order_in_playlist")
        val _columnIndexOfFlags: Int = getColumnIndexOrThrow(_stmt, "flags")
        val _result: MutableList<Track> = mutableListOf()
        while (_stmt.step()) {
          val _item: Track
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpMediaStoreId: Long
          _tmpMediaStoreId = _stmt.getLong(_columnIndexOfMediaStoreId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpArtist: String
          _tmpArtist = _stmt.getText(_columnIndexOfArtist)
          val _tmpPath: String
          _tmpPath = _stmt.getText(_columnIndexOfPath)
          val _tmpDuration: Int
          _tmpDuration = _stmt.getLong(_columnIndexOfDuration).toInt()
          val _tmpAlbum: String
          _tmpAlbum = _stmt.getText(_columnIndexOfAlbum)
          val _tmpGenre: String
          _tmpGenre = _stmt.getText(_columnIndexOfGenre)
          val _tmpCoverArt: String
          _tmpCoverArt = _stmt.getText(_columnIndexOfCoverArt)
          val _tmpPlayListId: Int
          _tmpPlayListId = _stmt.getLong(_columnIndexOfPlayListId).toInt()
          val _tmpTrackId: Int?
          if (_stmt.isNull(_columnIndexOfTrackId)) {
            _tmpTrackId = null
          } else {
            _tmpTrackId = _stmt.getLong(_columnIndexOfTrackId).toInt()
          }
          val _tmpDiscNumber: Int?
          if (_stmt.isNull(_columnIndexOfDiscNumber)) {
            _tmpDiscNumber = null
          } else {
            _tmpDiscNumber = _stmt.getLong(_columnIndexOfDiscNumber).toInt()
          }
          val _tmpFolderName: String
          _tmpFolderName = _stmt.getText(_columnIndexOfFolderName)
          val _tmpAlbumId: Long
          _tmpAlbumId = _stmt.getLong(_columnIndexOfAlbumId)
          val _tmpArtistId: Long
          _tmpArtistId = _stmt.getLong(_columnIndexOfArtistId)
          val _tmpGenreId: Long
          _tmpGenreId = _stmt.getLong(_columnIndexOfGenreId)
          val _tmpYear: Int
          _tmpYear = _stmt.getLong(_columnIndexOfYear).toInt()
          val _tmpDateAdded: Int
          _tmpDateAdded = _stmt.getLong(_columnIndexOfDateAdded).toInt()
          val _tmpOrderInPlaylist: Int
          _tmpOrderInPlaylist = _stmt.getLong(_columnIndexOfOrderInPlaylist).toInt()
          val _tmpFlags: Int
          _tmpFlags = _stmt.getLong(_columnIndexOfFlags).toInt()
          _item = Track(_tmpId,_tmpMediaStoreId,_tmpTitle,_tmpArtist,_tmpPath,_tmpDuration,_tmpAlbum,_tmpGenre,_tmpCoverArt,_tmpPlayListId,_tmpTrackId,_tmpDiscNumber,_tmpFolderName,_tmpAlbumId,_tmpArtistId,_tmpGenreId,_tmpYear,_tmpDateAdded,_tmpOrderInPlaylist,_tmpFlags)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getTracksFromArtist(artistId: Long): List<Track> {
    val _sql: String = "SELECT * FROM tracks WHERE artist_id = ?"
    return performBlocking(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, artistId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfMediaStoreId: Int = getColumnIndexOrThrow(_stmt, "media_store_id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfArtist: Int = getColumnIndexOrThrow(_stmt, "artist")
        val _columnIndexOfPath: Int = getColumnIndexOrThrow(_stmt, "path")
        val _columnIndexOfDuration: Int = getColumnIndexOrThrow(_stmt, "duration")
        val _columnIndexOfAlbum: Int = getColumnIndexOrThrow(_stmt, "album")
        val _columnIndexOfGenre: Int = getColumnIndexOrThrow(_stmt, "genre")
        val _columnIndexOfCoverArt: Int = getColumnIndexOrThrow(_stmt, "cover_art")
        val _columnIndexOfPlayListId: Int = getColumnIndexOrThrow(_stmt, "playlist_id")
        val _columnIndexOfTrackId: Int = getColumnIndexOrThrow(_stmt, "track_id")
        val _columnIndexOfDiscNumber: Int = getColumnIndexOrThrow(_stmt, "disc_number")
        val _columnIndexOfFolderName: Int = getColumnIndexOrThrow(_stmt, "folder_name")
        val _columnIndexOfAlbumId: Int = getColumnIndexOrThrow(_stmt, "album_id")
        val _columnIndexOfArtistId: Int = getColumnIndexOrThrow(_stmt, "artist_id")
        val _columnIndexOfGenreId: Int = getColumnIndexOrThrow(_stmt, "genre_id")
        val _columnIndexOfYear: Int = getColumnIndexOrThrow(_stmt, "year")
        val _columnIndexOfDateAdded: Int = getColumnIndexOrThrow(_stmt, "date_added")
        val _columnIndexOfOrderInPlaylist: Int = getColumnIndexOrThrow(_stmt, "order_in_playlist")
        val _columnIndexOfFlags: Int = getColumnIndexOrThrow(_stmt, "flags")
        val _result: MutableList<Track> = mutableListOf()
        while (_stmt.step()) {
          val _item: Track
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpMediaStoreId: Long
          _tmpMediaStoreId = _stmt.getLong(_columnIndexOfMediaStoreId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpArtist: String
          _tmpArtist = _stmt.getText(_columnIndexOfArtist)
          val _tmpPath: String
          _tmpPath = _stmt.getText(_columnIndexOfPath)
          val _tmpDuration: Int
          _tmpDuration = _stmt.getLong(_columnIndexOfDuration).toInt()
          val _tmpAlbum: String
          _tmpAlbum = _stmt.getText(_columnIndexOfAlbum)
          val _tmpGenre: String
          _tmpGenre = _stmt.getText(_columnIndexOfGenre)
          val _tmpCoverArt: String
          _tmpCoverArt = _stmt.getText(_columnIndexOfCoverArt)
          val _tmpPlayListId: Int
          _tmpPlayListId = _stmt.getLong(_columnIndexOfPlayListId).toInt()
          val _tmpTrackId: Int?
          if (_stmt.isNull(_columnIndexOfTrackId)) {
            _tmpTrackId = null
          } else {
            _tmpTrackId = _stmt.getLong(_columnIndexOfTrackId).toInt()
          }
          val _tmpDiscNumber: Int?
          if (_stmt.isNull(_columnIndexOfDiscNumber)) {
            _tmpDiscNumber = null
          } else {
            _tmpDiscNumber = _stmt.getLong(_columnIndexOfDiscNumber).toInt()
          }
          val _tmpFolderName: String
          _tmpFolderName = _stmt.getText(_columnIndexOfFolderName)
          val _tmpAlbumId: Long
          _tmpAlbumId = _stmt.getLong(_columnIndexOfAlbumId)
          val _tmpArtistId: Long
          _tmpArtistId = _stmt.getLong(_columnIndexOfArtistId)
          val _tmpGenreId: Long
          _tmpGenreId = _stmt.getLong(_columnIndexOfGenreId)
          val _tmpYear: Int
          _tmpYear = _stmt.getLong(_columnIndexOfYear).toInt()
          val _tmpDateAdded: Int
          _tmpDateAdded = _stmt.getLong(_columnIndexOfDateAdded).toInt()
          val _tmpOrderInPlaylist: Int
          _tmpOrderInPlaylist = _stmt.getLong(_columnIndexOfOrderInPlaylist).toInt()
          val _tmpFlags: Int
          _tmpFlags = _stmt.getLong(_columnIndexOfFlags).toInt()
          _item = Track(_tmpId,_tmpMediaStoreId,_tmpTitle,_tmpArtist,_tmpPath,_tmpDuration,_tmpAlbum,_tmpGenre,_tmpCoverArt,_tmpPlayListId,_tmpTrackId,_tmpDiscNumber,_tmpFolderName,_tmpAlbumId,_tmpArtistId,_tmpGenreId,_tmpYear,_tmpDateAdded,_tmpOrderInPlaylist,_tmpFlags)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getTracksFromAlbum(albumId: Long): List<Track> {
    val _sql: String = "SELECT * FROM tracks WHERE album_id = ?"
    return performBlocking(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, albumId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfMediaStoreId: Int = getColumnIndexOrThrow(_stmt, "media_store_id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfArtist: Int = getColumnIndexOrThrow(_stmt, "artist")
        val _columnIndexOfPath: Int = getColumnIndexOrThrow(_stmt, "path")
        val _columnIndexOfDuration: Int = getColumnIndexOrThrow(_stmt, "duration")
        val _columnIndexOfAlbum: Int = getColumnIndexOrThrow(_stmt, "album")
        val _columnIndexOfGenre: Int = getColumnIndexOrThrow(_stmt, "genre")
        val _columnIndexOfCoverArt: Int = getColumnIndexOrThrow(_stmt, "cover_art")
        val _columnIndexOfPlayListId: Int = getColumnIndexOrThrow(_stmt, "playlist_id")
        val _columnIndexOfTrackId: Int = getColumnIndexOrThrow(_stmt, "track_id")
        val _columnIndexOfDiscNumber: Int = getColumnIndexOrThrow(_stmt, "disc_number")
        val _columnIndexOfFolderName: Int = getColumnIndexOrThrow(_stmt, "folder_name")
        val _columnIndexOfAlbumId: Int = getColumnIndexOrThrow(_stmt, "album_id")
        val _columnIndexOfArtistId: Int = getColumnIndexOrThrow(_stmt, "artist_id")
        val _columnIndexOfGenreId: Int = getColumnIndexOrThrow(_stmt, "genre_id")
        val _columnIndexOfYear: Int = getColumnIndexOrThrow(_stmt, "year")
        val _columnIndexOfDateAdded: Int = getColumnIndexOrThrow(_stmt, "date_added")
        val _columnIndexOfOrderInPlaylist: Int = getColumnIndexOrThrow(_stmt, "order_in_playlist")
        val _columnIndexOfFlags: Int = getColumnIndexOrThrow(_stmt, "flags")
        val _result: MutableList<Track> = mutableListOf()
        while (_stmt.step()) {
          val _item: Track
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpMediaStoreId: Long
          _tmpMediaStoreId = _stmt.getLong(_columnIndexOfMediaStoreId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpArtist: String
          _tmpArtist = _stmt.getText(_columnIndexOfArtist)
          val _tmpPath: String
          _tmpPath = _stmt.getText(_columnIndexOfPath)
          val _tmpDuration: Int
          _tmpDuration = _stmt.getLong(_columnIndexOfDuration).toInt()
          val _tmpAlbum: String
          _tmpAlbum = _stmt.getText(_columnIndexOfAlbum)
          val _tmpGenre: String
          _tmpGenre = _stmt.getText(_columnIndexOfGenre)
          val _tmpCoverArt: String
          _tmpCoverArt = _stmt.getText(_columnIndexOfCoverArt)
          val _tmpPlayListId: Int
          _tmpPlayListId = _stmt.getLong(_columnIndexOfPlayListId).toInt()
          val _tmpTrackId: Int?
          if (_stmt.isNull(_columnIndexOfTrackId)) {
            _tmpTrackId = null
          } else {
            _tmpTrackId = _stmt.getLong(_columnIndexOfTrackId).toInt()
          }
          val _tmpDiscNumber: Int?
          if (_stmt.isNull(_columnIndexOfDiscNumber)) {
            _tmpDiscNumber = null
          } else {
            _tmpDiscNumber = _stmt.getLong(_columnIndexOfDiscNumber).toInt()
          }
          val _tmpFolderName: String
          _tmpFolderName = _stmt.getText(_columnIndexOfFolderName)
          val _tmpAlbumId: Long
          _tmpAlbumId = _stmt.getLong(_columnIndexOfAlbumId)
          val _tmpArtistId: Long
          _tmpArtistId = _stmt.getLong(_columnIndexOfArtistId)
          val _tmpGenreId: Long
          _tmpGenreId = _stmt.getLong(_columnIndexOfGenreId)
          val _tmpYear: Int
          _tmpYear = _stmt.getLong(_columnIndexOfYear).toInt()
          val _tmpDateAdded: Int
          _tmpDateAdded = _stmt.getLong(_columnIndexOfDateAdded).toInt()
          val _tmpOrderInPlaylist: Int
          _tmpOrderInPlaylist = _stmt.getLong(_columnIndexOfOrderInPlaylist).toInt()
          val _tmpFlags: Int
          _tmpFlags = _stmt.getLong(_columnIndexOfFlags).toInt()
          _item = Track(_tmpId,_tmpMediaStoreId,_tmpTitle,_tmpArtist,_tmpPath,_tmpDuration,_tmpAlbum,_tmpGenre,_tmpCoverArt,_tmpPlayListId,_tmpTrackId,_tmpDiscNumber,_tmpFolderName,_tmpAlbumId,_tmpArtistId,_tmpGenreId,_tmpYear,_tmpDateAdded,_tmpOrderInPlaylist,_tmpFlags)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getTracksCountFromPlaylist(playlistId: Int): Int {
    val _sql: String = "SELECT COUNT(*) FROM tracks WHERE playlist_id = ?"
    return performBlocking(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, playlistId.toLong())
        val _result: Int
        if (_stmt.step()) {
          _result = _stmt.getLong(0).toInt()
        } else {
          _result = 0
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getTracksFromFolder(folderName: String): List<Track> {
    val _sql: String = "SELECT * FROM tracks WHERE folder_name = ? COLLATE NOCASE GROUP BY media_store_id"
    return performBlocking(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, folderName)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfMediaStoreId: Int = getColumnIndexOrThrow(_stmt, "media_store_id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfArtist: Int = getColumnIndexOrThrow(_stmt, "artist")
        val _columnIndexOfPath: Int = getColumnIndexOrThrow(_stmt, "path")
        val _columnIndexOfDuration: Int = getColumnIndexOrThrow(_stmt, "duration")
        val _columnIndexOfAlbum: Int = getColumnIndexOrThrow(_stmt, "album")
        val _columnIndexOfGenre: Int = getColumnIndexOrThrow(_stmt, "genre")
        val _columnIndexOfCoverArt: Int = getColumnIndexOrThrow(_stmt, "cover_art")
        val _columnIndexOfPlayListId: Int = getColumnIndexOrThrow(_stmt, "playlist_id")
        val _columnIndexOfTrackId: Int = getColumnIndexOrThrow(_stmt, "track_id")
        val _columnIndexOfDiscNumber: Int = getColumnIndexOrThrow(_stmt, "disc_number")
        val _columnIndexOfFolderName: Int = getColumnIndexOrThrow(_stmt, "folder_name")
        val _columnIndexOfAlbumId: Int = getColumnIndexOrThrow(_stmt, "album_id")
        val _columnIndexOfArtistId: Int = getColumnIndexOrThrow(_stmt, "artist_id")
        val _columnIndexOfGenreId: Int = getColumnIndexOrThrow(_stmt, "genre_id")
        val _columnIndexOfYear: Int = getColumnIndexOrThrow(_stmt, "year")
        val _columnIndexOfDateAdded: Int = getColumnIndexOrThrow(_stmt, "date_added")
        val _columnIndexOfOrderInPlaylist: Int = getColumnIndexOrThrow(_stmt, "order_in_playlist")
        val _columnIndexOfFlags: Int = getColumnIndexOrThrow(_stmt, "flags")
        val _result: MutableList<Track> = mutableListOf()
        while (_stmt.step()) {
          val _item: Track
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpMediaStoreId: Long
          _tmpMediaStoreId = _stmt.getLong(_columnIndexOfMediaStoreId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpArtist: String
          _tmpArtist = _stmt.getText(_columnIndexOfArtist)
          val _tmpPath: String
          _tmpPath = _stmt.getText(_columnIndexOfPath)
          val _tmpDuration: Int
          _tmpDuration = _stmt.getLong(_columnIndexOfDuration).toInt()
          val _tmpAlbum: String
          _tmpAlbum = _stmt.getText(_columnIndexOfAlbum)
          val _tmpGenre: String
          _tmpGenre = _stmt.getText(_columnIndexOfGenre)
          val _tmpCoverArt: String
          _tmpCoverArt = _stmt.getText(_columnIndexOfCoverArt)
          val _tmpPlayListId: Int
          _tmpPlayListId = _stmt.getLong(_columnIndexOfPlayListId).toInt()
          val _tmpTrackId: Int?
          if (_stmt.isNull(_columnIndexOfTrackId)) {
            _tmpTrackId = null
          } else {
            _tmpTrackId = _stmt.getLong(_columnIndexOfTrackId).toInt()
          }
          val _tmpDiscNumber: Int?
          if (_stmt.isNull(_columnIndexOfDiscNumber)) {
            _tmpDiscNumber = null
          } else {
            _tmpDiscNumber = _stmt.getLong(_columnIndexOfDiscNumber).toInt()
          }
          val _tmpFolderName: String
          _tmpFolderName = _stmt.getText(_columnIndexOfFolderName)
          val _tmpAlbumId: Long
          _tmpAlbumId = _stmt.getLong(_columnIndexOfAlbumId)
          val _tmpArtistId: Long
          _tmpArtistId = _stmt.getLong(_columnIndexOfArtistId)
          val _tmpGenreId: Long
          _tmpGenreId = _stmt.getLong(_columnIndexOfGenreId)
          val _tmpYear: Int
          _tmpYear = _stmt.getLong(_columnIndexOfYear).toInt()
          val _tmpDateAdded: Int
          _tmpDateAdded = _stmt.getLong(_columnIndexOfDateAdded).toInt()
          val _tmpOrderInPlaylist: Int
          _tmpOrderInPlaylist = _stmt.getLong(_columnIndexOfOrderInPlaylist).toInt()
          val _tmpFlags: Int
          _tmpFlags = _stmt.getLong(_columnIndexOfFlags).toInt()
          _item = Track(_tmpId,_tmpMediaStoreId,_tmpTitle,_tmpArtist,_tmpPath,_tmpDuration,_tmpAlbum,_tmpGenre,_tmpCoverArt,_tmpPlayListId,_tmpTrackId,_tmpDiscNumber,_tmpFolderName,_tmpAlbumId,_tmpArtistId,_tmpGenreId,_tmpYear,_tmpDateAdded,_tmpOrderInPlaylist,_tmpFlags)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getTrackWithMediaStoreId(mediaStoreId: Long): Track? {
    val _sql: String = "SELECT * FROM tracks WHERE media_store_id = ?"
    return performBlocking(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, mediaStoreId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfMediaStoreId: Int = getColumnIndexOrThrow(_stmt, "media_store_id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfArtist: Int = getColumnIndexOrThrow(_stmt, "artist")
        val _columnIndexOfPath: Int = getColumnIndexOrThrow(_stmt, "path")
        val _columnIndexOfDuration: Int = getColumnIndexOrThrow(_stmt, "duration")
        val _columnIndexOfAlbum: Int = getColumnIndexOrThrow(_stmt, "album")
        val _columnIndexOfGenre: Int = getColumnIndexOrThrow(_stmt, "genre")
        val _columnIndexOfCoverArt: Int = getColumnIndexOrThrow(_stmt, "cover_art")
        val _columnIndexOfPlayListId: Int = getColumnIndexOrThrow(_stmt, "playlist_id")
        val _columnIndexOfTrackId: Int = getColumnIndexOrThrow(_stmt, "track_id")
        val _columnIndexOfDiscNumber: Int = getColumnIndexOrThrow(_stmt, "disc_number")
        val _columnIndexOfFolderName: Int = getColumnIndexOrThrow(_stmt, "folder_name")
        val _columnIndexOfAlbumId: Int = getColumnIndexOrThrow(_stmt, "album_id")
        val _columnIndexOfArtistId: Int = getColumnIndexOrThrow(_stmt, "artist_id")
        val _columnIndexOfGenreId: Int = getColumnIndexOrThrow(_stmt, "genre_id")
        val _columnIndexOfYear: Int = getColumnIndexOrThrow(_stmt, "year")
        val _columnIndexOfDateAdded: Int = getColumnIndexOrThrow(_stmt, "date_added")
        val _columnIndexOfOrderInPlaylist: Int = getColumnIndexOrThrow(_stmt, "order_in_playlist")
        val _columnIndexOfFlags: Int = getColumnIndexOrThrow(_stmt, "flags")
        val _result: Track?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpMediaStoreId: Long
          _tmpMediaStoreId = _stmt.getLong(_columnIndexOfMediaStoreId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpArtist: String
          _tmpArtist = _stmt.getText(_columnIndexOfArtist)
          val _tmpPath: String
          _tmpPath = _stmt.getText(_columnIndexOfPath)
          val _tmpDuration: Int
          _tmpDuration = _stmt.getLong(_columnIndexOfDuration).toInt()
          val _tmpAlbum: String
          _tmpAlbum = _stmt.getText(_columnIndexOfAlbum)
          val _tmpGenre: String
          _tmpGenre = _stmt.getText(_columnIndexOfGenre)
          val _tmpCoverArt: String
          _tmpCoverArt = _stmt.getText(_columnIndexOfCoverArt)
          val _tmpPlayListId: Int
          _tmpPlayListId = _stmt.getLong(_columnIndexOfPlayListId).toInt()
          val _tmpTrackId: Int?
          if (_stmt.isNull(_columnIndexOfTrackId)) {
            _tmpTrackId = null
          } else {
            _tmpTrackId = _stmt.getLong(_columnIndexOfTrackId).toInt()
          }
          val _tmpDiscNumber: Int?
          if (_stmt.isNull(_columnIndexOfDiscNumber)) {
            _tmpDiscNumber = null
          } else {
            _tmpDiscNumber = _stmt.getLong(_columnIndexOfDiscNumber).toInt()
          }
          val _tmpFolderName: String
          _tmpFolderName = _stmt.getText(_columnIndexOfFolderName)
          val _tmpAlbumId: Long
          _tmpAlbumId = _stmt.getLong(_columnIndexOfAlbumId)
          val _tmpArtistId: Long
          _tmpArtistId = _stmt.getLong(_columnIndexOfArtistId)
          val _tmpGenreId: Long
          _tmpGenreId = _stmt.getLong(_columnIndexOfGenreId)
          val _tmpYear: Int
          _tmpYear = _stmt.getLong(_columnIndexOfYear).toInt()
          val _tmpDateAdded: Int
          _tmpDateAdded = _stmt.getLong(_columnIndexOfDateAdded).toInt()
          val _tmpOrderInPlaylist: Int
          _tmpOrderInPlaylist = _stmt.getLong(_columnIndexOfOrderInPlaylist).toInt()
          val _tmpFlags: Int
          _tmpFlags = _stmt.getLong(_columnIndexOfFlags).toInt()
          _result = Track(_tmpId,_tmpMediaStoreId,_tmpTitle,_tmpArtist,_tmpPath,_tmpDuration,_tmpAlbum,_tmpGenre,_tmpCoverArt,_tmpPlayListId,_tmpTrackId,_tmpDiscNumber,_tmpFolderName,_tmpAlbumId,_tmpArtistId,_tmpGenreId,_tmpYear,_tmpDateAdded,_tmpOrderInPlaylist,_tmpFlags)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getGenreTracks(genreId: Long): List<Track> {
    val _sql: String = "SELECT * FROM tracks WHERE genre_id = ?"
    return performBlocking(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, genreId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfMediaStoreId: Int = getColumnIndexOrThrow(_stmt, "media_store_id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfArtist: Int = getColumnIndexOrThrow(_stmt, "artist")
        val _columnIndexOfPath: Int = getColumnIndexOrThrow(_stmt, "path")
        val _columnIndexOfDuration: Int = getColumnIndexOrThrow(_stmt, "duration")
        val _columnIndexOfAlbum: Int = getColumnIndexOrThrow(_stmt, "album")
        val _columnIndexOfGenre: Int = getColumnIndexOrThrow(_stmt, "genre")
        val _columnIndexOfCoverArt: Int = getColumnIndexOrThrow(_stmt, "cover_art")
        val _columnIndexOfPlayListId: Int = getColumnIndexOrThrow(_stmt, "playlist_id")
        val _columnIndexOfTrackId: Int = getColumnIndexOrThrow(_stmt, "track_id")
        val _columnIndexOfDiscNumber: Int = getColumnIndexOrThrow(_stmt, "disc_number")
        val _columnIndexOfFolderName: Int = getColumnIndexOrThrow(_stmt, "folder_name")
        val _columnIndexOfAlbumId: Int = getColumnIndexOrThrow(_stmt, "album_id")
        val _columnIndexOfArtistId: Int = getColumnIndexOrThrow(_stmt, "artist_id")
        val _columnIndexOfGenreId: Int = getColumnIndexOrThrow(_stmt, "genre_id")
        val _columnIndexOfYear: Int = getColumnIndexOrThrow(_stmt, "year")
        val _columnIndexOfDateAdded: Int = getColumnIndexOrThrow(_stmt, "date_added")
        val _columnIndexOfOrderInPlaylist: Int = getColumnIndexOrThrow(_stmt, "order_in_playlist")
        val _columnIndexOfFlags: Int = getColumnIndexOrThrow(_stmt, "flags")
        val _result: MutableList<Track> = mutableListOf()
        while (_stmt.step()) {
          val _item: Track
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpMediaStoreId: Long
          _tmpMediaStoreId = _stmt.getLong(_columnIndexOfMediaStoreId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpArtist: String
          _tmpArtist = _stmt.getText(_columnIndexOfArtist)
          val _tmpPath: String
          _tmpPath = _stmt.getText(_columnIndexOfPath)
          val _tmpDuration: Int
          _tmpDuration = _stmt.getLong(_columnIndexOfDuration).toInt()
          val _tmpAlbum: String
          _tmpAlbum = _stmt.getText(_columnIndexOfAlbum)
          val _tmpGenre: String
          _tmpGenre = _stmt.getText(_columnIndexOfGenre)
          val _tmpCoverArt: String
          _tmpCoverArt = _stmt.getText(_columnIndexOfCoverArt)
          val _tmpPlayListId: Int
          _tmpPlayListId = _stmt.getLong(_columnIndexOfPlayListId).toInt()
          val _tmpTrackId: Int?
          if (_stmt.isNull(_columnIndexOfTrackId)) {
            _tmpTrackId = null
          } else {
            _tmpTrackId = _stmt.getLong(_columnIndexOfTrackId).toInt()
          }
          val _tmpDiscNumber: Int?
          if (_stmt.isNull(_columnIndexOfDiscNumber)) {
            _tmpDiscNumber = null
          } else {
            _tmpDiscNumber = _stmt.getLong(_columnIndexOfDiscNumber).toInt()
          }
          val _tmpFolderName: String
          _tmpFolderName = _stmt.getText(_columnIndexOfFolderName)
          val _tmpAlbumId: Long
          _tmpAlbumId = _stmt.getLong(_columnIndexOfAlbumId)
          val _tmpArtistId: Long
          _tmpArtistId = _stmt.getLong(_columnIndexOfArtistId)
          val _tmpGenreId: Long
          _tmpGenreId = _stmt.getLong(_columnIndexOfGenreId)
          val _tmpYear: Int
          _tmpYear = _stmt.getLong(_columnIndexOfYear).toInt()
          val _tmpDateAdded: Int
          _tmpDateAdded = _stmt.getLong(_columnIndexOfDateAdded).toInt()
          val _tmpOrderInPlaylist: Int
          _tmpOrderInPlaylist = _stmt.getLong(_columnIndexOfOrderInPlaylist).toInt()
          val _tmpFlags: Int
          _tmpFlags = _stmt.getLong(_columnIndexOfFlags).toInt()
          _item = Track(_tmpId,_tmpMediaStoreId,_tmpTitle,_tmpArtist,_tmpPath,_tmpDuration,_tmpAlbum,_tmpGenre,_tmpCoverArt,_tmpPlayListId,_tmpTrackId,_tmpDiscNumber,_tmpFolderName,_tmpAlbumId,_tmpArtistId,_tmpGenreId,_tmpYear,_tmpDateAdded,_tmpOrderInPlaylist,_tmpFlags)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun removeTrack(mediaStoreId: Long) {
    val _sql: String = "DELETE FROM tracks WHERE media_store_id = ?"
    return performBlocking(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, mediaStoreId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun removePlaylistSongs(playlistId: Int) {
    val _sql: String = "DELETE FROM tracks WHERE playlist_id = ?"
    return performBlocking(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, playlistId.toLong())
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun removeTracksFromPlaylist(playlistId: Int, mediaStoreIds: List<Long>) {
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("DELETE FROM tracks WHERE playlist_id = ")
    _stringBuilder.append("?")
    _stringBuilder.append(" AND media_store_id IN (")
    val _inputSize: Int = mediaStoreIds.size
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(")")
    val _sql: String = _stringBuilder.toString()
    return performBlocking(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, playlistId.toLong())
        _argIndex = 2
        for (_item: Long in mediaStoreIds) {
          _stmt.bindLong(_argIndex, _item)
          _argIndex++
        }
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun updateSongInfo(
    newPath: String,
    artist: String,
    title: String,
    oldPath: String,
  ) {
    val _sql: String = "UPDATE tracks SET path = ?, artist = ?, title = ? WHERE path = ?"
    return performBlocking(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, newPath)
        _argIndex = 2
        _stmt.bindText(_argIndex, artist)
        _argIndex = 3
        _stmt.bindText(_argIndex, title)
        _argIndex = 4
        _stmt.bindText(_argIndex, oldPath)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun updateCoverArt(coverArt: String, id: Long) {
    val _sql: String = "UPDATE tracks SET cover_art = ? WHERE media_store_id = ?"
    return performBlocking(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, coverArt)
        _argIndex = 2
        _stmt.bindLong(_argIndex, id)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun updateOrderInPlaylist(index: Int, id: Long) {
    val _sql: String = "UPDATE tracks SET order_in_playlist = ? WHERE id = ?"
    return performBlocking(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, index.toLong())
        _argIndex = 2
        _stmt.bindLong(_argIndex, id)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
