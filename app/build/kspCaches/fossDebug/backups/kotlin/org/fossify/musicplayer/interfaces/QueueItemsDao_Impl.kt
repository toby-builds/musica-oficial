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
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import org.fossify.musicplayer.models.QueueItem

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class QueueItemsDao_Impl(
  __db: RoomDatabase,
) : QueueItemsDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfQueueItem: EntityInsertAdapter<QueueItem>
  init {
    this.__db = __db
    this.__insertAdapterOfQueueItem = object : EntityInsertAdapter<QueueItem>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `queue_items` (`track_id`,`track_order`,`is_current`,`last_position`) VALUES (?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: QueueItem) {
        statement.bindLong(1, entity.trackId)
        statement.bindLong(2, entity.trackOrder.toLong())
        val _tmp: Int = if (entity.isCurrent) 1 else 0
        statement.bindLong(3, _tmp.toLong())
        statement.bindLong(4, entity.lastPosition.toLong())
      }
    }
  }

  public override fun insertAll(queueItems: List<QueueItem>): Unit = performBlocking(__db, false, true) { _connection ->
    __insertAdapterOfQueueItem.insert(_connection, queueItems)
  }

  public override fun getAll(): List<QueueItem> {
    val _sql: String = "SELECT * FROM queue_items ORDER BY track_order"
    return performBlocking(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfTrackId: Int = getColumnIndexOrThrow(_stmt, "track_id")
        val _columnIndexOfTrackOrder: Int = getColumnIndexOrThrow(_stmt, "track_order")
        val _columnIndexOfIsCurrent: Int = getColumnIndexOrThrow(_stmt, "is_current")
        val _columnIndexOfLastPosition: Int = getColumnIndexOrThrow(_stmt, "last_position")
        val _result: MutableList<QueueItem> = mutableListOf()
        while (_stmt.step()) {
          val _item: QueueItem
          val _tmpTrackId: Long
          _tmpTrackId = _stmt.getLong(_columnIndexOfTrackId)
          val _tmpTrackOrder: Int
          _tmpTrackOrder = _stmt.getLong(_columnIndexOfTrackOrder).toInt()
          val _tmpIsCurrent: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsCurrent).toInt()
          _tmpIsCurrent = _tmp != 0
          val _tmpLastPosition: Int
          _tmpLastPosition = _stmt.getLong(_columnIndexOfLastPosition).toInt()
          _item = QueueItem(_tmpTrackId,_tmpTrackOrder,_tmpIsCurrent,_tmpLastPosition)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getCurrent(): QueueItem? {
    val _sql: String = "SELECT * FROM queue_items WHERE is_current = 1"
    return performBlocking(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfTrackId: Int = getColumnIndexOrThrow(_stmt, "track_id")
        val _columnIndexOfTrackOrder: Int = getColumnIndexOrThrow(_stmt, "track_order")
        val _columnIndexOfIsCurrent: Int = getColumnIndexOrThrow(_stmt, "is_current")
        val _columnIndexOfLastPosition: Int = getColumnIndexOrThrow(_stmt, "last_position")
        val _result: QueueItem?
        if (_stmt.step()) {
          val _tmpTrackId: Long
          _tmpTrackId = _stmt.getLong(_columnIndexOfTrackId)
          val _tmpTrackOrder: Int
          _tmpTrackOrder = _stmt.getLong(_columnIndexOfTrackOrder).toInt()
          val _tmpIsCurrent: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsCurrent).toInt()
          _tmpIsCurrent = _tmp != 0
          val _tmpLastPosition: Int
          _tmpLastPosition = _stmt.getLong(_columnIndexOfLastPosition).toInt()
          _result = QueueItem(_tmpTrackId,_tmpTrackOrder,_tmpIsCurrent,_tmpLastPosition)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun resetCurrent() {
    val _sql: String = "UPDATE queue_items SET is_current = 0"
    return performBlocking(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun saveCurrentTrack(trackId: Long) {
    val _sql: String = "UPDATE queue_items SET is_current = 1 WHERE track_id = ?"
    return performBlocking(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, trackId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun saveCurrentTrackProgress(trackId: Long, lastPosition: Int) {
    val _sql: String = "UPDATE queue_items SET is_current = 1, last_position = ? WHERE track_id = ?"
    return performBlocking(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, lastPosition.toLong())
        _argIndex = 2
        _stmt.bindLong(_argIndex, trackId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun setOrder(trackId: Long, order: Int) {
    val _sql: String = "UPDATE queue_items SET track_order = ? WHERE track_id = ?"
    return performBlocking(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, order.toLong())
        _argIndex = 2
        _stmt.bindLong(_argIndex, trackId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun removeQueueItem(trackId: Long) {
    val _sql: String = "DELETE FROM queue_items WHERE track_id = ?"
    return performBlocking(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, trackId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun deleteAllItems() {
    val _sql: String = "DELETE FROM queue_items"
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
