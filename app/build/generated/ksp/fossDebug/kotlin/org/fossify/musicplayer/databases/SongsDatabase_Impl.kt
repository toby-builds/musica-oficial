package org.fossify.musicplayer.databases

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Companion.read
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import javax.`annotation`.processing.Generated
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass
import org.fossify.musicplayer.interfaces.AlbumsDao
import org.fossify.musicplayer.interfaces.AlbumsDao_Impl
import org.fossify.musicplayer.interfaces.ArtistsDao
import org.fossify.musicplayer.interfaces.ArtistsDao_Impl
import org.fossify.musicplayer.interfaces.GenresDao
import org.fossify.musicplayer.interfaces.GenresDao_Impl
import org.fossify.musicplayer.interfaces.LyricsDao
import org.fossify.musicplayer.interfaces.LyricsDao_Impl
import org.fossify.musicplayer.interfaces.PlaylistsDao
import org.fossify.musicplayer.interfaces.PlaylistsDao_Impl
import org.fossify.musicplayer.interfaces.QueueItemsDao
import org.fossify.musicplayer.interfaces.QueueItemsDao_Impl
import org.fossify.musicplayer.interfaces.SongsDao
import org.fossify.musicplayer.interfaces.SongsDao_Impl

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class SongsDatabase_Impl : SongsDatabase() {
  private val _songsDao: Lazy<SongsDao> = lazy {
    SongsDao_Impl(this)
  }

  private val _playlistsDao: Lazy<PlaylistsDao> = lazy {
    PlaylistsDao_Impl(this)
  }

  private val _queueItemsDao: Lazy<QueueItemsDao> = lazy {
    QueueItemsDao_Impl(this)
  }

  private val _artistsDao: Lazy<ArtistsDao> = lazy {
    ArtistsDao_Impl(this)
  }

  private val _albumsDao: Lazy<AlbumsDao> = lazy {
    AlbumsDao_Impl(this)
  }

  private val _genresDao: Lazy<GenresDao> = lazy {
    GenresDao_Impl(this)
  }

  private val _lyricsDao: Lazy<LyricsDao> = lazy {
    LyricsDao_Impl(this)
  }

  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(16, "88869c025755b9659f5a8a81a8e6cc89", "6169e094af423dd4bb655c5df5d5fb34") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `tracks` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `media_store_id` INTEGER NOT NULL, `title` TEXT NOT NULL, `artist` TEXT NOT NULL, `path` TEXT NOT NULL, `duration` INTEGER NOT NULL, `album` TEXT NOT NULL, `genre` TEXT NOT NULL, `cover_art` TEXT NOT NULL, `playlist_id` INTEGER NOT NULL, `track_id` INTEGER, `disc_number` INTEGER, `folder_name` TEXT NOT NULL, `album_id` INTEGER NOT NULL, `artist_id` INTEGER NOT NULL, `genre_id` INTEGER NOT NULL, `year` INTEGER NOT NULL, `date_added` INTEGER NOT NULL, `order_in_playlist` INTEGER NOT NULL, `flags` INTEGER NOT NULL)")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_tracks_media_store_id_playlist_id` ON `tracks` (`media_store_id`, `playlist_id`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `playlists` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `title` TEXT NOT NULL)")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_playlists_id` ON `playlists` (`id`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `queue_items` (`track_id` INTEGER NOT NULL, `track_order` INTEGER NOT NULL, `is_current` INTEGER NOT NULL, `last_position` INTEGER NOT NULL, PRIMARY KEY(`track_id`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `artists` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `title` TEXT NOT NULL, `album_cnt` INTEGER NOT NULL, `track_cnt` INTEGER NOT NULL, `album_art` TEXT NOT NULL)")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_artists_id` ON `artists` (`id`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `albums` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `artist` TEXT NOT NULL, `title` TEXT NOT NULL, `cover_art` TEXT NOT NULL, `year` INTEGER NOT NULL, `track_cnt` INTEGER NOT NULL, `artist_id` INTEGER NOT NULL, `date_added` INTEGER NOT NULL)")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_albums_id` ON `albums` (`id`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `genres` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `title` TEXT NOT NULL, `track_cnt` INTEGER NOT NULL, `album_art` TEXT NOT NULL)")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_genres_id` ON `genres` (`id`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `lyrics` (`media_store_id` INTEGER NOT NULL, `synced_lrc` TEXT, `plain_text` TEXT, `not_found` INTEGER NOT NULL, `source` TEXT NOT NULL, `updated_at` INTEGER NOT NULL, PRIMARY KEY(`media_store_id`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '88869c025755b9659f5a8a81a8e6cc89')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `tracks`")
        connection.execSQL("DROP TABLE IF EXISTS `playlists`")
        connection.execSQL("DROP TABLE IF EXISTS `queue_items`")
        connection.execSQL("DROP TABLE IF EXISTS `artists`")
        connection.execSQL("DROP TABLE IF EXISTS `albums`")
        connection.execSQL("DROP TABLE IF EXISTS `genres`")
        connection.execSQL("DROP TABLE IF EXISTS `lyrics`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override fun onValidateSchema(connection: SQLiteConnection): RoomOpenDelegate.ValidationResult {
        val _columnsTracks: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsTracks.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTracks.put("media_store_id", TableInfo.Column("media_store_id", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTracks.put("title", TableInfo.Column("title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTracks.put("artist", TableInfo.Column("artist", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTracks.put("path", TableInfo.Column("path", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTracks.put("duration", TableInfo.Column("duration", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTracks.put("album", TableInfo.Column("album", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTracks.put("genre", TableInfo.Column("genre", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTracks.put("cover_art", TableInfo.Column("cover_art", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTracks.put("playlist_id", TableInfo.Column("playlist_id", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTracks.put("track_id", TableInfo.Column("track_id", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTracks.put("disc_number", TableInfo.Column("disc_number", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTracks.put("folder_name", TableInfo.Column("folder_name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTracks.put("album_id", TableInfo.Column("album_id", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTracks.put("artist_id", TableInfo.Column("artist_id", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTracks.put("genre_id", TableInfo.Column("genre_id", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTracks.put("year", TableInfo.Column("year", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTracks.put("date_added", TableInfo.Column("date_added", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTracks.put("order_in_playlist", TableInfo.Column("order_in_playlist", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTracks.put("flags", TableInfo.Column("flags", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysTracks: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesTracks: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesTracks.add(TableInfo.Index("index_tracks_media_store_id_playlist_id", true, listOf("media_store_id", "playlist_id"), listOf("ASC", "ASC")))
        val _infoTracks: TableInfo = TableInfo("tracks", _columnsTracks, _foreignKeysTracks, _indicesTracks)
        val _existingTracks: TableInfo = read(connection, "tracks")
        if (!_infoTracks.equals(_existingTracks)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |tracks(org.fossify.musicplayer.models.Track).
              | Expected:
              |""".trimMargin() + _infoTracks + """
              |
              | Found:
              |""".trimMargin() + _existingTracks)
        }
        val _columnsPlaylists: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsPlaylists.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPlaylists.put("title", TableInfo.Column("title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysPlaylists: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesPlaylists: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesPlaylists.add(TableInfo.Index("index_playlists_id", true, listOf("id"), listOf("ASC")))
        val _infoPlaylists: TableInfo = TableInfo("playlists", _columnsPlaylists, _foreignKeysPlaylists, _indicesPlaylists)
        val _existingPlaylists: TableInfo = read(connection, "playlists")
        if (!_infoPlaylists.equals(_existingPlaylists)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |playlists(org.fossify.musicplayer.models.Playlist).
              | Expected:
              |""".trimMargin() + _infoPlaylists + """
              |
              | Found:
              |""".trimMargin() + _existingPlaylists)
        }
        val _columnsQueueItems: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsQueueItems.put("track_id", TableInfo.Column("track_id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsQueueItems.put("track_order", TableInfo.Column("track_order", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsQueueItems.put("is_current", TableInfo.Column("is_current", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsQueueItems.put("last_position", TableInfo.Column("last_position", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysQueueItems: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesQueueItems: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoQueueItems: TableInfo = TableInfo("queue_items", _columnsQueueItems, _foreignKeysQueueItems, _indicesQueueItems)
        val _existingQueueItems: TableInfo = read(connection, "queue_items")
        if (!_infoQueueItems.equals(_existingQueueItems)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |queue_items(org.fossify.musicplayer.models.QueueItem).
              | Expected:
              |""".trimMargin() + _infoQueueItems + """
              |
              | Found:
              |""".trimMargin() + _existingQueueItems)
        }
        val _columnsArtists: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsArtists.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsArtists.put("title", TableInfo.Column("title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsArtists.put("album_cnt", TableInfo.Column("album_cnt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsArtists.put("track_cnt", TableInfo.Column("track_cnt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsArtists.put("album_art", TableInfo.Column("album_art", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysArtists: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesArtists: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesArtists.add(TableInfo.Index("index_artists_id", true, listOf("id"), listOf("ASC")))
        val _infoArtists: TableInfo = TableInfo("artists", _columnsArtists, _foreignKeysArtists, _indicesArtists)
        val _existingArtists: TableInfo = read(connection, "artists")
        if (!_infoArtists.equals(_existingArtists)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |artists(org.fossify.musicplayer.models.Artist).
              | Expected:
              |""".trimMargin() + _infoArtists + """
              |
              | Found:
              |""".trimMargin() + _existingArtists)
        }
        val _columnsAlbums: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsAlbums.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAlbums.put("artist", TableInfo.Column("artist", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAlbums.put("title", TableInfo.Column("title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAlbums.put("cover_art", TableInfo.Column("cover_art", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAlbums.put("year", TableInfo.Column("year", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAlbums.put("track_cnt", TableInfo.Column("track_cnt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAlbums.put("artist_id", TableInfo.Column("artist_id", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAlbums.put("date_added", TableInfo.Column("date_added", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysAlbums: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesAlbums: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesAlbums.add(TableInfo.Index("index_albums_id", true, listOf("id"), listOf("ASC")))
        val _infoAlbums: TableInfo = TableInfo("albums", _columnsAlbums, _foreignKeysAlbums, _indicesAlbums)
        val _existingAlbums: TableInfo = read(connection, "albums")
        if (!_infoAlbums.equals(_existingAlbums)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |albums(org.fossify.musicplayer.models.Album).
              | Expected:
              |""".trimMargin() + _infoAlbums + """
              |
              | Found:
              |""".trimMargin() + _existingAlbums)
        }
        val _columnsGenres: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsGenres.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsGenres.put("title", TableInfo.Column("title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsGenres.put("track_cnt", TableInfo.Column("track_cnt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsGenres.put("album_art", TableInfo.Column("album_art", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysGenres: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesGenres: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesGenres.add(TableInfo.Index("index_genres_id", true, listOf("id"), listOf("ASC")))
        val _infoGenres: TableInfo = TableInfo("genres", _columnsGenres, _foreignKeysGenres, _indicesGenres)
        val _existingGenres: TableInfo = read(connection, "genres")
        if (!_infoGenres.equals(_existingGenres)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |genres(org.fossify.musicplayer.models.Genre).
              | Expected:
              |""".trimMargin() + _infoGenres + """
              |
              | Found:
              |""".trimMargin() + _existingGenres)
        }
        val _columnsLyrics: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsLyrics.put("media_store_id", TableInfo.Column("media_store_id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsLyrics.put("synced_lrc", TableInfo.Column("synced_lrc", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsLyrics.put("plain_text", TableInfo.Column("plain_text", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsLyrics.put("not_found", TableInfo.Column("not_found", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsLyrics.put("source", TableInfo.Column("source", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsLyrics.put("updated_at", TableInfo.Column("updated_at", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysLyrics: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesLyrics: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoLyrics: TableInfo = TableInfo("lyrics", _columnsLyrics, _foreignKeysLyrics, _indicesLyrics)
        val _existingLyrics: TableInfo = read(connection, "lyrics")
        if (!_infoLyrics.equals(_existingLyrics)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |lyrics(org.fossify.musicplayer.models.LyricsEntity).
              | Expected:
              |""".trimMargin() + _infoLyrics + """
              |
              | Found:
              |""".trimMargin() + _existingLyrics)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "tracks", "playlists", "queue_items", "artists", "albums", "genres", "lyrics")
  }

  public override fun clearAllTables() {
    super.performClear(false, "tracks", "playlists", "queue_items", "artists", "albums", "genres", "lyrics")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(SongsDao::class, SongsDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(PlaylistsDao::class, PlaylistsDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(QueueItemsDao::class, QueueItemsDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(ArtistsDao::class, ArtistsDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(AlbumsDao::class, AlbumsDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(GenresDao::class, GenresDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(LyricsDao::class, LyricsDao_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>): List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun SongsDao(): SongsDao = _songsDao.value

  public override fun PlaylistsDao(): PlaylistsDao = _playlistsDao.value

  public override fun QueueItemsDao(): QueueItemsDao = _queueItemsDao.value

  public override fun ArtistsDao(): ArtistsDao = _artistsDao.value

  public override fun AlbumsDao(): AlbumsDao = _albumsDao.value

  public override fun GenresDao(): GenresDao = _genresDao.value

  public override fun LyricsDao(): LyricsDao = _lyricsDao.value
}
