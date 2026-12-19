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
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import org.fossify.musicplayer.models.Genre

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class GenresDao_Impl(
  __db: RoomDatabase,
) : GenresDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfGenre: EntityInsertAdapter<Genre>
  init {
    this.__db = __db
    this.__insertAdapterOfGenre = object : EntityInsertAdapter<Genre>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `genres` (`id`,`title`,`track_cnt`,`album_art`) VALUES (nullif(?, 0),?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: Genre) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.title)
        statement.bindLong(3, entity.trackCnt.toLong())
        statement.bindText(4, entity.albumArt)
      }
    }
  }

  public override fun insert(genre: Genre): Long = performBlocking(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfGenre.insertAndReturnId(_connection, genre)
    _result
  }

  public override fun getAll(): List<Genre> {
    val _sql: String = "SELECT * FROM genres"
    return performBlocking(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfTrackCnt: Int = getColumnIndexOrThrow(_stmt, "track_cnt")
        val _columnIndexOfAlbumArt: Int = getColumnIndexOrThrow(_stmt, "album_art")
        val _result: MutableList<Genre> = mutableListOf()
        while (_stmt.step()) {
          val _item: Genre
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpTrackCnt: Int
          _tmpTrackCnt = _stmt.getLong(_columnIndexOfTrackCnt).toInt()
          val _tmpAlbumArt: String
          _tmpAlbumArt = _stmt.getText(_columnIndexOfAlbumArt)
          _item = Genre(_tmpId,_tmpTitle,_tmpTrackCnt,_tmpAlbumArt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun deleteGenre(id: Long) {
    val _sql: String = "DELETE FROM genres WHERE id = ?"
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
