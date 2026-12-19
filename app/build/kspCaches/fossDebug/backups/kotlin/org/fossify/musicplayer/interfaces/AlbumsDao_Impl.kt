package org.fossify.musicplayer.interfaces

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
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
import org.fossify.musicplayer.models.Album

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class AlbumsDao_Impl(
  __db: RoomDatabase,
) : AlbumsDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfAlbum: EntityInsertAdapter<Album>
  init {
    this.__db = __db
    this.__insertAdapterOfAlbum = object : EntityInsertAdapter<Album>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `albums` (`id`,`artist`,`title`,`cover_art`,`year`,`track_cnt`,`artist_id`,`date_added`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: Album) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.artist)
        statement.bindText(3, entity.title)
        statement.bindText(4, entity.coverArt)
        statement.bindLong(5, entity.year.toLong())
        statement.bindLong(6, entity.trackCnt.toLong())
        statement.bindLong(7, entity.artistId)
        statement.bindLong(8, entity.dateAdded.toLong())
      }
    }
  }

  public override fun insert(album: Album): Long = performBlocking(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfAlbum.insertAndReturnId(_connection, album)
    _result
  }

  public override fun insertAll(albums: List<Album>): Unit = performBlocking(__db, false, true) { _connection ->
    __insertAdapterOfAlbum.insert(_connection, albums)
  }

  public override fun getAll(): List<Album> {
    val _sql: String = "SELECT * FROM albums"
    return performBlocking(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfArtist: Int = getColumnIndexOrThrow(_stmt, "artist")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfCoverArt: Int = getColumnIndexOrThrow(_stmt, "cover_art")
        val _columnIndexOfYear: Int = getColumnIndexOrThrow(_stmt, "year")
        val _columnIndexOfTrackCnt: Int = getColumnIndexOrThrow(_stmt, "track_cnt")
        val _columnIndexOfArtistId: Int = getColumnIndexOrThrow(_stmt, "artist_id")
        val _columnIndexOfDateAdded: Int = getColumnIndexOrThrow(_stmt, "date_added")
        val _result: MutableList<Album> = mutableListOf()
        while (_stmt.step()) {
          val _item: Album
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpArtist: String
          _tmpArtist = _stmt.getText(_columnIndexOfArtist)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpCoverArt: String
          _tmpCoverArt = _stmt.getText(_columnIndexOfCoverArt)
          val _tmpYear: Int
          _tmpYear = _stmt.getLong(_columnIndexOfYear).toInt()
          val _tmpTrackCnt: Int
          _tmpTrackCnt = _stmt.getLong(_columnIndexOfTrackCnt).toInt()
          val _tmpArtistId: Long
          _tmpArtistId = _stmt.getLong(_columnIndexOfArtistId)
          val _tmpDateAdded: Int
          _tmpDateAdded = _stmt.getLong(_columnIndexOfDateAdded).toInt()
          _item = Album(_tmpId,_tmpArtist,_tmpTitle,_tmpCoverArt,_tmpYear,_tmpTrackCnt,_tmpArtistId,_tmpDateAdded)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getAlbumWithId(id: Long): Album? {
    val _sql: String = "SELECT * FROM albums WHERE id = ?"
    return performBlocking(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfArtist: Int = getColumnIndexOrThrow(_stmt, "artist")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfCoverArt: Int = getColumnIndexOrThrow(_stmt, "cover_art")
        val _columnIndexOfYear: Int = getColumnIndexOrThrow(_stmt, "year")
        val _columnIndexOfTrackCnt: Int = getColumnIndexOrThrow(_stmt, "track_cnt")
        val _columnIndexOfArtistId: Int = getColumnIndexOrThrow(_stmt, "artist_id")
        val _columnIndexOfDateAdded: Int = getColumnIndexOrThrow(_stmt, "date_added")
        val _result: Album?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpArtist: String
          _tmpArtist = _stmt.getText(_columnIndexOfArtist)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpCoverArt: String
          _tmpCoverArt = _stmt.getText(_columnIndexOfCoverArt)
          val _tmpYear: Int
          _tmpYear = _stmt.getLong(_columnIndexOfYear).toInt()
          val _tmpTrackCnt: Int
          _tmpTrackCnt = _stmt.getLong(_columnIndexOfTrackCnt).toInt()
          val _tmpArtistId: Long
          _tmpArtistId = _stmt.getLong(_columnIndexOfArtistId)
          val _tmpDateAdded: Int
          _tmpDateAdded = _stmt.getLong(_columnIndexOfDateAdded).toInt()
          _result = Album(_tmpId,_tmpArtist,_tmpTitle,_tmpCoverArt,_tmpYear,_tmpTrackCnt,_tmpArtistId,_tmpDateAdded)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getArtistAlbums(artistId: Long): List<Album> {
    val _sql: String = "SELECT * FROM albums WHERE artist_id = ?"
    return performBlocking(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, artistId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfArtist: Int = getColumnIndexOrThrow(_stmt, "artist")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfCoverArt: Int = getColumnIndexOrThrow(_stmt, "cover_art")
        val _columnIndexOfYear: Int = getColumnIndexOrThrow(_stmt, "year")
        val _columnIndexOfTrackCnt: Int = getColumnIndexOrThrow(_stmt, "track_cnt")
        val _columnIndexOfArtistId: Int = getColumnIndexOrThrow(_stmt, "artist_id")
        val _columnIndexOfDateAdded: Int = getColumnIndexOrThrow(_stmt, "date_added")
        val _result: MutableList<Album> = mutableListOf()
        while (_stmt.step()) {
          val _item: Album
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpArtist: String
          _tmpArtist = _stmt.getText(_columnIndexOfArtist)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpCoverArt: String
          _tmpCoverArt = _stmt.getText(_columnIndexOfCoverArt)
          val _tmpYear: Int
          _tmpYear = _stmt.getLong(_columnIndexOfYear).toInt()
          val _tmpTrackCnt: Int
          _tmpTrackCnt = _stmt.getLong(_columnIndexOfTrackCnt).toInt()
          val _tmpArtistId: Long
          _tmpArtistId = _stmt.getLong(_columnIndexOfArtistId)
          val _tmpDateAdded: Int
          _tmpDateAdded = _stmt.getLong(_columnIndexOfDateAdded).toInt()
          _item = Album(_tmpId,_tmpArtist,_tmpTitle,_tmpCoverArt,_tmpYear,_tmpTrackCnt,_tmpArtistId,_tmpDateAdded)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun deleteAlbum(id: Long) {
    val _sql: String = "DELETE FROM albums WHERE id = ?"
    return performBlocking(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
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
