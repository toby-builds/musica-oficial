package org.fossify.musicplayer.models

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A single lyric line with the moment it starts.
 * [timeMs] is -1 for lines that come from unsynced (plain) lyrics.
 * [traduccion] only carries text when the file itself brings a translation for that line.
 */
data class LrcLine(val timeMs: Long, val text: String, val traduccion: String? = null)

@Entity(tableName = "lyrics")
data class LyricsEntity(
    @PrimaryKey
    @ColumnInfo(name = "media_store_id") val mediaStoreId: Long,
    @ColumnInfo(name = "synced_lrc") val syncedLrc: String? = null,
    @ColumnInfo(name = "plain_text") val plainText: String? = null,
    @ColumnInfo(name = "not_found") val notFound: Boolean = false,
    @ColumnInfo(name = "source") val source: String = SOURCE_LRCLIB,
    @ColumnInfo(name = "updated_at") val updatedAt: Long = System.currentTimeMillis()
) {
    companion object {
        const val SOURCE_LRCLIB = "lrclib"
        const val SOURCE_EMBEDDED = "embedded"

        fun notFound(mediaStoreId: Long) = LyricsEntity(mediaStoreId = mediaStoreId, notFound = true)

        fun hasContent(entity: LyricsEntity?): Boolean {
            if (entity == null) return false
            return !entity.syncedLrc.isNullOrBlank() || !entity.plainText.isNullOrBlank()
        }
    }
}
