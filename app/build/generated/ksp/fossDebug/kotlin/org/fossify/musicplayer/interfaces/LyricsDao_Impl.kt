package org.fossify.musicplayer.interfaces

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performBlocking
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Boolean
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.reflect.KClass
import org.fossify.musicplayer.models.LyricsEntity

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class LyricsDao_Impl(
  __db: RoomDatabase,
) : LyricsDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfLyricsEntity: EntityInsertAdapter<LyricsEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfLyricsEntity = object : EntityInsertAdapter<LyricsEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `lyrics` (`media_store_id`,`synced_lrc`,`plain_text`,`not_found`,`source`,`updated_at`) VALUES (?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: LyricsEntity) {
        statement.bindLong(1, entity.mediaStoreId)
        val _tmpSyncedLrc: String? = entity.syncedLrc
        if (_tmpSyncedLrc == null) {
          statement.bindNull(2)
        } else {
          statement.bindText(2, _tmpSyncedLrc)
        }
        val _tmpPlainText: String? = entity.plainText
        if (_tmpPlainText == null) {
          statement.bindNull(3)
        } else {
          statement.bindText(3, _tmpPlainText)
        }
        val _tmp: Int = if (entity.notFound) 1 else 0
        statement.bindLong(4, _tmp.toLong())
        statement.bindText(5, entity.source)
        statement.bindLong(6, entity.updatedAt)
      }
    }
  }

  public override fun insert(lyrics: LyricsEntity): Unit = performBlocking(__db, false, true) { _connection ->
    __insertAdapterOfLyricsEntity.insert(_connection, lyrics)
  }

  public override fun getLyrics(mediaStoreId: Long): LyricsEntity? {
    val _sql: String = "SELECT * FROM lyrics WHERE media_store_id = ?"
    return performBlocking(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, mediaStoreId)
        val _columnIndexOfMediaStoreId: Int = getColumnIndexOrThrow(_stmt, "media_store_id")
        val _columnIndexOfSyncedLrc: Int = getColumnIndexOrThrow(_stmt, "synced_lrc")
        val _columnIndexOfPlainText: Int = getColumnIndexOrThrow(_stmt, "plain_text")
        val _columnIndexOfNotFound: Int = getColumnIndexOrThrow(_stmt, "not_found")
        val _columnIndexOfSource: Int = getColumnIndexOrThrow(_stmt, "source")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updated_at")
        val _result: LyricsEntity?
        if (_stmt.step()) {
          val _tmpMediaStoreId: Long
          _tmpMediaStoreId = _stmt.getLong(_columnIndexOfMediaStoreId)
          val _tmpSyncedLrc: String?
          if (_stmt.isNull(_columnIndexOfSyncedLrc)) {
            _tmpSyncedLrc = null
          } else {
            _tmpSyncedLrc = _stmt.getText(_columnIndexOfSyncedLrc)
          }
          val _tmpPlainText: String?
          if (_stmt.isNull(_columnIndexOfPlainText)) {
            _tmpPlainText = null
          } else {
            _tmpPlainText = _stmt.getText(_columnIndexOfPlainText)
          }
          val _tmpNotFound: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfNotFound).toInt()
          _tmpNotFound = _tmp != 0
          val _tmpSource: String
          _tmpSource = _stmt.getText(_columnIndexOfSource)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _result = LyricsEntity(_tmpMediaStoreId,_tmpSyncedLrc,_tmpPlainText,_tmpNotFound,_tmpSource,_tmpUpdatedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun removeLyrics(mediaStoreId: Long) {
    val _sql: String = "DELETE FROM lyrics WHERE media_store_id = ?"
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

  public override fun clearAll() {
    val _sql: String = "DELETE FROM lyrics"
    return performBlocking(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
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
