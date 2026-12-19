package org.fossify.musicplayer.interfaces

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import org.fossify.musicplayer.models.LyricsEntity

@Dao
interface LyricsDao {
    @Query("SELECT * FROM lyrics WHERE media_store_id = :mediaStoreId")
    fun getLyrics(mediaStoreId: Long): LyricsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(lyrics: LyricsEntity)

    @Query("DELETE FROM lyrics WHERE media_store_id = :mediaStoreId")
    fun removeLyrics(mediaStoreId: Long)

    @Query("DELETE FROM lyrics")
    fun clearAll()
}
