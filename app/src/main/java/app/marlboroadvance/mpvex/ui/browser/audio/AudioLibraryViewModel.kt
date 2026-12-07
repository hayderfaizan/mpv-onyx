package app.marlboroadvance.mpvex.ui.browser.audio

import android.app.Application
import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * One audio file on the phone, listed on the main screen's Audio tab.
 * Tapping it plays it audio-only in the player (video off, simple audio
 * screen, Home keeps it playing).
 */
data class AudioTrack(
  val id: Long,
  val title: String,
  val displayName: String,
  val path: String,
  val uri: Uri,
  val durationMs: Long,
  val size: Long,
  val artist: String,
  val album: String,
  val albumId: Long,
  val dateAddedSec: Long,
  val folderPath: String,
  val folderName: String,
)

data class AudioGroup(
  val key: String,
  val title: String,
  val subtitle: String,
  val count: Int,
  val totalDurationMs: Long,
  val totalSize: Long,
  val latestDateSec: Long,
  val tracks: List<AudioTrack>,
)

data class AudioPlaylist(
  val id: String,
  val name: String,
  val trackIds: List<Long>,
) {
  val isFavorites: Boolean get() = id == FAVORITES_ID

  companion object {
    const val FAVORITES_ID = "favorites"
  }
}

enum class AudioSortBy {
  TITLE,
  DATE,
  SIZE,
  COUNT,
}

data class AudioViewFields(
  val showFullName: Boolean = false,
  val showPath: Boolean = false,
  val showCount: Boolean = true,
  val showDuration: Boolean = true,
  val showSize: Boolean = false,
  val showDate: Boolean = false,
)

class AudioLibraryViewModel(application: Application) : AndroidViewModel(application) {

  private val prefs =
    application.getSharedPreferences("mpv_onyx_audio_library", Context.MODE_PRIVATE)

  private val _tracks = MutableStateFlow<List<AudioTrack>>(emptyList())
  val tracks: StateFlow<List<AudioTrack>> = _tracks.asStateFlow()

  private val _isLoading = MutableStateFlow(true)
  val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

  private val _playlists = MutableStateFlow<List<AudioPlaylist>>(listOf(AudioPlaylist(AudioPlaylist.FAVORITES_ID, "Favorites", emptyList())))
  val playlists: StateFlow<List<AudioPlaylist>> = _playlists.asStateFlow()

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val _sortBy = MutableStateFlow(
    runCatching { AudioSortBy.valueOf(prefs.getString("sort_by", "TITLE") ?: "TITLE") }.getOrDefault(AudioSortBy.TITLE),
  )
  val sortBy: StateFlow<AudioSortBy> = _sortBy.asStateFlow()

  private val _sortAscending = MutableStateFlow(prefs.getBoolean("sort_ascending", true))
  val sortAscending: StateFlow<Boolean> = _sortAscending.asStateFlow()

  private val _isGrid = MutableStateFlow(prefs.getBoolean("layout_grid", false))
  val isGrid: StateFlow<Boolean> = _isGrid.asStateFlow()

  private val _gridColumns = MutableStateFlow(prefs.getInt("grid_columns", 2).coerceIn(2, 4))
  val gridColumns: StateFlow<Int> = _gridColumns.asStateFlow()

  private val _fields = MutableStateFlow(
    AudioViewFields(
      showFullName = prefs.getBoolean("field_full_name", false),
      showPath = prefs.getBoolean("field_path", false),
      showCount = prefs.getBoolean("field_count", true),
      showDuration = prefs.getBoolean("field_duration", true),
      showSize = prefs.getBoolean("field_size", false),
      showDate = prefs.getBoolean("field_date", false),
    ),
  )
  val fields: StateFlow<AudioViewFields> = _fields.asStateFlow()

  init {
    loadPlaylists()
    refresh()
  }

  fun refresh() {
    viewModelScope.launch {
      _isLoading.value = true
      _tracks.value = withContext(Dispatchers.IO) { queryAudio() }
      _isLoading.value = false
    }
  }

  fun setSearchQuery(query: String) {
    _searchQuery.value = query
  }

  fun setSortBy(sortBy: AudioSortBy) {
    _sortBy.value = sortBy
    prefs.edit().putString("sort_by", sortBy.name).apply()
  }

  fun setSortAscending(ascending: Boolean) {
    _sortAscending.value = ascending
    prefs.edit().putBoolean("sort_ascending", ascending).apply()
  }

  fun setGrid(grid: Boolean) {
    _isGrid.value = grid
    prefs.edit().putBoolean("layout_grid", grid).apply()
  }

  fun setGridColumns(columns: Int) {
    _gridColumns.value = columns.coerceIn(2, 4)
    prefs.edit().putInt("grid_columns", _gridColumns.value).apply()
  }

  fun setFields(fields: AudioViewFields) {
    _fields.value = fields
    prefs.edit()
      .putBoolean("field_full_name", fields.showFullName)
      .putBoolean("field_path", fields.showPath)
      .putBoolean("field_count", fields.showCount)
      .putBoolean("field_duration", fields.showDuration)
      .putBoolean("field_size", fields.showSize)
      .putBoolean("field_date", fields.showDate)
      .apply()
  }

  fun filterTracks(list: List<AudioTrack>): List<AudioTrack> {
    val q = _searchQuery.value.trim()
    val filtered =
      if (q.isBlank()) {
        list
      } else {
        list.filter {
          it.title.contains(q, ignoreCase = true) ||
            it.artist.contains(q, ignoreCase = true) ||
            it.album.contains(q, ignoreCase = true) ||
            it.folderName.contains(q, ignoreCase = true) ||
            it.displayName.contains(q, ignoreCase = true)
        }
      }
    return sortTracks(filtered)
  }

  fun sortTracks(list: List<AudioTrack>): List<AudioTrack> {
    val sorted =
      when (_sortBy.value) {
        AudioSortBy.TITLE -> list.sortedBy { it.title.lowercase() }
        AudioSortBy.DATE -> list.sortedBy { it.dateAddedSec }
        AudioSortBy.SIZE -> list.sortedBy { it.size }
        AudioSortBy.COUNT -> list.sortedBy { it.title.lowercase() }
      }
    return if (_sortAscending.value) sorted else sorted.reversed()
  }

  fun sortGroups(list: List<AudioGroup>): List<AudioGroup> {
    val sorted =
      when (_sortBy.value) {
        AudioSortBy.TITLE -> list.sortedBy { it.title.lowercase() }
        AudioSortBy.DATE -> list.sortedBy { it.latestDateSec }
        AudioSortBy.SIZE -> list.sortedBy { it.totalSize }
        AudioSortBy.COUNT -> list.sortedBy { it.count }
      }
    return if (_sortAscending.value) sorted else sorted.reversed()
  }

  fun albums(): List<AudioGroup> {
    val grouped = _tracks.value.groupBy { it.album.ifBlank { "Unknown Album" } }
    return sortGroups(
      grouped.map { (album, tracks) ->
        AudioGroup(
          key = album,
          title = album,
          subtitle = tracks.firstOrNull()?.artist?.takeIf { it.isNotBlank() && it != "Unknown Artist" } ?: "",
          count = tracks.size,
          totalDurationMs = tracks.sumOf { it.durationMs },
          totalSize = tracks.sumOf { it.size },
          latestDateSec = tracks.maxOfOrNull { it.dateAddedSec } ?: 0L,
          tracks = sortTracks(tracks),
        )
      },
    )
  }

  fun artists(): List<AudioGroup> {
    val grouped = _tracks.value.groupBy { it.artist.ifBlank { "Unknown Artist" } }
    return sortGroups(
      grouped.map { (artist, tracks) ->
        val albumCount = tracks.map { it.album }.distinct().size
        AudioGroup(
          key = artist,
          title = artist,
          subtitle = "$albumCount albums",
          count = tracks.size,
          totalDurationMs = tracks.sumOf { it.durationMs },
          totalSize = tracks.sumOf { it.size },
          latestDateSec = tracks.maxOfOrNull { it.dateAddedSec } ?: 0L,
          tracks = sortTracks(tracks),
        )
      },
    )
  }

  fun folders(): List<AudioGroup> {
    val grouped = _tracks.value.groupBy { it.folderPath }
    return sortGroups(
      grouped.map { (folderPath, tracks) ->
        val name = tracks.firstOrNull()?.folderName ?: "Unknown folder"
        AudioGroup(
          key = folderPath,
          title = name,
          subtitle = folderPath,
          count = tracks.size,
          totalDurationMs = tracks.sumOf { it.durationMs },
          totalSize = tracks.sumOf { it.size },
          latestDateSec = tracks.maxOfOrNull { it.dateAddedSec } ?: 0L,
          tracks = sortTracks(tracks),
        )
      },
    )
  }

  fun playlistTracks(playlist: AudioPlaylist): List<AudioTrack> {
    val byId = _tracks.value.associateBy { it.id }
    return sortTracks(playlist.trackIds.mapNotNull { byId[it] })
  }

  fun isFavorite(trackId: Long): Boolean {
    return _playlists.value.firstOrNull { it.isFavorites }?.trackIds?.contains(trackId) == true
  }

  fun createPlaylist(name: String): AudioPlaylist? {
    val trimmed = name.trim()
    if (trimmed.isEmpty()) return null
    if (_playlists.value.any { it.name.equals(trimmed, ignoreCase = true) }) return null
    val playlist = AudioPlaylist(id = System.currentTimeMillis().toString(), name = trimmed, trackIds = emptyList())
    _playlists.value = _playlists.value + playlist
    savePlaylists()
    return playlist
  }

  fun deletePlaylist(playlistId: String) {
    if (playlistId == AudioPlaylist.FAVORITES_ID) return
    _playlists.value = _playlists.value.filter { it.id != playlistId }
    savePlaylists()
  }

  fun addToPlaylist(playlistId: String, track: AudioTrack) {
    _playlists.value =
      _playlists.value.map { playlist ->
        if (playlist.id == playlistId && !playlist.trackIds.contains(track.id)) {
          playlist.copy(trackIds = playlist.trackIds + track.id)
        } else {
          playlist
        }
      }
    savePlaylists()
  }

  fun removeFromPlaylist(playlistId: String, track: AudioTrack) {
    _playlists.value =
      _playlists.value.map { playlist ->
        if (playlist.id == playlistId) {
          playlist.copy(trackIds = playlist.trackIds - track.id)
        } else {
          playlist
        }
      }
    savePlaylists()
  }

  fun toggleFavorite(track: AudioTrack) {
    val favorites = _playlists.value.firstOrNull { it.isFavorites } ?: return
    if (favorites.trackIds.contains(track.id)) {
      removeFromPlaylist(favorites.id, track)
    } else {
      addToPlaylist(favorites.id, track)
    }
  }

  private fun loadPlaylists() {
    runCatching {
      val raw = prefs.getString("playlists_json", null) ?: return
      val array = JSONArray(raw)
      val loaded = mutableListOf<AudioPlaylist>()
      for (i in 0 until array.length()) {
        val obj = array.getJSONObject(i)
        val ids = mutableListOf<Long>()
        val idsArray = obj.optJSONArray("track_ids") ?: JSONArray()
        for (j in 0 until idsArray.length()) {
          ids += idsArray.optLong(j)
        }
        loaded += AudioPlaylist(id = obj.optString("id"), name = obj.optString("name"), trackIds = ids)
      }
      val favorites = loaded.firstOrNull { it.isFavorites }
      val others = loaded.filter { !it.isFavorites }
      _playlists.value = listOf(favorites ?: AudioPlaylist(AudioPlaylist.FAVORITES_ID, "Favorites", emptyList())) + others
    }
  }

  private fun savePlaylists() {
    runCatching {
      val array = JSONArray()
      for (playlist in _playlists.value) {
        val obj = JSONObject()
        obj.put("id", playlist.id)
        obj.put("name", playlist.name)
        val ids = JSONArray()
        for (id in playlist.trackIds) ids.put(id)
        obj.put("track_ids", ids)
        array.put(obj)
      }
      prefs.edit().putString("playlists_json", array.toString()).apply()
    }
  }

  /**
   * All audio files on the phone, from MediaStore — the same store the
   * video library reads. Sorted by title. No streaming, no network.
   */
  private fun queryAudio(): List<AudioTrack> {
    val context = getApplication<Application>()
    val projection =
      arrayOf(
        MediaStore.Audio.Media._ID,
        MediaStore.Audio.Media.TITLE,
        MediaStore.Audio.Media.DISPLAY_NAME,
        MediaStore.Audio.Media.DATA,
        MediaStore.Audio.Media.DURATION,
        MediaStore.Audio.Media.SIZE,
        MediaStore.Audio.Media.ARTIST,
        MediaStore.Audio.Media.ALBUM,
        MediaStore.Audio.Media.ALBUM_ID,
        MediaStore.Audio.Media.DATE_ADDED,
      )
    val result = mutableListOf<AudioTrack>()
    runCatching {
      context.contentResolver.query(
        MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
        projection,
        null,
        null,
        "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC",
      )?.use { cursor ->
        val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
        val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
        val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME)
        val dataCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
        val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
        val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE)
        val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
        val albumCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
        val albumIdCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
        val dateCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)
        while (cursor.moveToNext()) {
          val id = cursor.getLong(idCol)
          val displayName = cursor.getString(nameCol).orEmpty()
          val title = cursor.getString(titleCol).orEmpty().ifBlank { displayName }
          val artistRaw = cursor.getString(artistCol).orEmpty()
          val artist = if (artistRaw.isBlank() || artistRaw == "<unknown>") "Unknown Artist" else artistRaw
          val albumRaw = cursor.getString(albumCol).orEmpty()
          val album = if (albumRaw.isBlank() || albumRaw == "<unknown>") "Unknown Album" else albumRaw
          val path = cursor.getString(dataCol).orEmpty()
          val parent = runCatching { File(path).parentFile }.getOrNull()
          result +=
            AudioTrack(
              id = id,
              title = title,
              displayName = displayName,
              path = path,
              uri = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id),
              durationMs = cursor.getLong(durationCol),
              size = cursor.getLong(sizeCol),
              artist = artist,
              album = album,
              albumId = cursor.getLong(albumIdCol),
              dateAddedSec = cursor.getLong(dateCol),
              folderPath = parent?.absolutePath.orEmpty(),
              folderName = parent?.name?.takeIf { it.isNotBlank() } ?: "Unknown folder",
            )
        }
      }
    }
    return result
  }

  companion object {
    fun factory(application: Application): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
          AudioLibraryViewModel(application) as T
      }
  }
}
