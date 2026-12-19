package org.fossify.musicplayer.interfaces

import androidx.room.EntityDeleteOrUpdateAdapter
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
import org.fossify.musicplayer.models.Playlist

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class PlaylistsDao_Impl(
  __db: RoomDatabase,
) : PlaylistsDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfPlaylist: EntityInsertAdapter<Playlist>

  private val __deleteAdapterOfPlaylist: EntityDeleteOrUpdateAdapter<Playlist>

  private val __updateAdapterOfPlaylist: EntityDeleteOrUpdateAdapter<Playlist>
  init {
    this.__db = __db
    this.__insertAdapterOfPlaylist = object : EntityInsertAdapter<Playlist>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `playlists` (`id`,`title`) VALUES (nullif(?, 0),?)"

      protected override fun bind(statement: SQLiteStatement, entity: Playlist) {
        statement.bindLong(1, entity.id.toLong())
        statement.bindText(2, entity.title)
      }
    }
    this.__deleteAdapterOfPlaylist = object : EntityDeleteOrUpdateAdapter<Playlist>() {
      protected override fun createQuery(): String = "DELETE FROM `playlists` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: Playlist) {
        statement.bindLong(1, entity.id.toLong())
      }
    }
    this.__updateAdapterOfPlaylist = object : EntityDeleteOrUpdateAdapter<Playlist>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `playlists` SET `id` = ?,`title` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: Playlist) {
        statement.bindLong(1, entity.id.toLong())
        statement.bindText(2, entity.title)
        statement.bindLong(3, entity.id.toLong())
      }
    }
  }

  public override fun insert(playlist: Playlist): Long = performBlocking(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfPlaylist.insertAndReturnId(_connection, playlist)
    _result
  }

  public override fun deletePlaylists(playlists: List<Playlist>): Unit = performBlocking(__db, false, true) { _connection ->
    __deleteAdapterOfPlaylist.handleMultiple(_connection, playlists)
  }

  public override fun update(playlist: Playlist): Unit = performBlocking(__db, false, true) { _connection ->
    __updateAdapterOfPlaylist.handle(_connection, playlist)
  }

  public override fun getAll(): List<Playlist> {
    val _sql: String = "SELECT * FROM playlists"
    return performBlocking(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _result: MutableList<Playlist> = mutableListOf()
        while (_stmt.step()) {
          val _item: Playlist
          _item = Playlist()
          _item.id = _stmt.getLong(_columnIndexOfId).toInt()
          _item.title = _stmt.getText(_columnIndexOfTitle)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getPlaylistWithTitle(title: String): Playlist? {
    val _sql: String = "SELECT * FROM playlists WHERE title = ? COLLATE NOCASE"
    return performBlocking(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, title)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _result: Playlist?
        if (_stmt.step()) {
          _result = Playlist()
          _result.id = _stmt.getLong(_columnIndexOfId).toInt()
          _result.title = _stmt.getText(_columnIndexOfTitle)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getPlaylistWithId(id: Int): Playlist? {
    val _sql: String = "SELECT * FROM playlists WHERE id = ?"
    return performBlocking(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id.toLong())
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _result: Playlist?
        if (_stmt.step()) {
          _result = Playlist()
          _result.id = _stmt.getLong(_columnIndexOfId).toInt()
          _result.title = _stmt.getText(_columnIndexOfTitle)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
