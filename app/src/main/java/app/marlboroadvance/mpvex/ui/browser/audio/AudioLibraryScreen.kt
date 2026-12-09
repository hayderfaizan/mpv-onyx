package app.marlboroadvance.mpvex.ui.browser.audio

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Title
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import app.marlboroadvance.mpvex.presentation.Screen
import app.marlboroadvance.mpvex.ui.browser.LocalNavigationBarHeight
import app.marlboroadvance.mpvex.ui.browser.components.BrowserTopBar
import app.marlboroadvance.mpvex.ui.browser.dialogs.GridColumnSelector
import app.marlboroadvance.mpvex.ui.browser.dialogs.SortDialog
import app.marlboroadvance.mpvex.ui.browser.dialogs.ViewModeSelector
import app.marlboroadvance.mpvex.ui.browser.dialogs.VisibilityToggle
import app.marlboroadvance.mpvex.ui.browser.states.EmptyState
import app.marlboroadvance.mpvex.utils.media.MediaFormatUtils
import app.marlboroadvance.mpvex.utils.media.MediaUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.serialization.Serializable

private data class AudioDetail(
  val kind: String,
  val key: String,
  val title: String,
  val playlistId: String? = null,
)

/**
 * Audio tab on the main screen (like mpvRx): a simple audio/MP3 player.
 * Lists only the audio files on the phone, from MediaStore, grouped as
 * Songs / Albums / Artists / Playlists / Folders, with search, sort and
 * view options. Tapping a track plays it audio-only in the player —
 * video off, simple audio screen, and pressing Home keeps it playing.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Serializable
object AudioLibraryScreen : Screen {
  @Composable
  override fun Content() {
    val context = LocalContext.current
    val application = context.applicationContext as android.app.Application
    val viewModel: AudioLibraryViewModel =
      viewModel(factory = AudioLibraryViewModel.factory(application))

    val tracks by viewModel.tracks.collectAsState()
    val playlists by viewModel.playlists.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val sortBy by viewModel.sortBy.collectAsState()
    val sortAscending by viewModel.sortAscending.collectAsState()
    val isGrid by viewModel.isGrid.collectAsState()
    val gridColumns by viewModel.gridColumns.collectAsState()
    val fields by viewModel.fields.collectAsState()
    val navigationBarHeight = LocalNavigationBarHeight.current

    var selectedTab by remember { mutableIntStateOf(0) }
    var detail by remember { mutableStateOf<AudioDetail?>(null) }
    var searching by remember { mutableStateOf(false) }
    var showSortDialog by remember { mutableStateOf(false) }
    var addTrack by remember { mutableStateOf<AudioTrack?>(null) }
    var pendingAddTrack by remember { mutableStateOf<AudioTrack?>(null) }
    var showCreatePlaylist by remember { mutableStateOf(false) }
    var newPlaylistName by remember { mutableStateOf("") }
    var deletePlaylist by remember { mutableStateOf<AudioPlaylist?>(null) }
    var removeTrack by remember { mutableStateOf<Pair<String, AudioTrack>?>(null) }

    // Android 13+ needs its own audio permission (READ_MEDIA_AUDIO), separate
    // from the video permission. Older Android is covered by the storage
    // permission the video library already asks for.
    var audioPermissionGranted by remember {
      mutableStateOf(
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
          ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_MEDIA_AUDIO,
          ) == PackageManager.PERMISSION_GRANTED
        } else {
          true
        },
      )
    }
    val permissionLauncher =
      rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        audioPermissionGranted = granted
        if (granted) viewModel.refresh()
      }

    fun playTrack(track: AudioTrack, list: List<AudioTrack>) {
      val index = list.indexOfFirst { it.id == track.id }.coerceAtLeast(0)
      MediaUtils.playFile(
        source = track.uri,
        context = context,
        launchSource = "audio_library",
        audioOnly = true,
        playlistUris = list.map { it.uri },
        playlistIndex = index,
      )
    }

    fun playFirst(list: List<AudioTrack>) {
      if (list.isNotEmpty()) playTrack(list.first(), list)
    }

    val visibleSongs = remember(tracks, searchQuery, sortBy, sortAscending) {
      viewModel.filterTracks(tracks)
    }
    val albums = remember(tracks, sortBy, sortAscending) { viewModel.albums() }
    val artists = remember(tracks, sortBy, sortAscending) { viewModel.artists() }
    val folders = remember(tracks, sortBy, sortAscending) { viewModel.folders() }

    val detailTracks: List<AudioTrack> =
      remember(detail, tracks, playlists, searchQuery, sortBy, sortAscending) {
        val d = detail ?: return@remember emptyList<AudioTrack>()
        when (d.kind) {
          "album" -> viewModel.filterTracks(albums.firstOrNull { it.key == d.key }?.tracks.orEmpty())
          "artist" -> viewModel.filterTracks(artists.firstOrNull { it.key == d.key }?.tracks.orEmpty())
          "folder" -> viewModel.filterTracks(folders.firstOrNull { it.key == d.key }?.tracks.orEmpty())
          "playlist" -> {
            val playlist = playlists.firstOrNull { it.id == d.playlistId } ?: return@remember emptyList<AudioTrack>()
            viewModel.filterTracks(viewModel.playlistTracks(playlist))
          }
          else -> emptyList()
        }
      }

    val tabTitles = listOf("Songs", "Albums", "Artists", "Playlists", "Folders")

    Box(modifier = Modifier.fillMaxSize()) {
      Column(modifier = Modifier.fillMaxSize()) {
        BrowserTopBar(
          title = detail?.title ?: "Audio",
          isInSelectionMode = false,
          selectedCount = 0,
          totalCount = if (detail != null) detailTracks.size else tracks.size,
          onCancelSelection = {},
          onBackClick = if (detail != null) { { detail = null } } else null,
          onSearchClick = { searching = !searching },
          onSortClick = { showSortDialog = true },
        )

        if (searching) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            OutlinedTextField(
              value = searchQuery,
              onValueChange = { viewModel.setSearchQuery(it) },
              placeholder = { Text("Search audio...") },
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
            IconButton(onClick = { viewModel.setSearchQuery(""); searching = false }) {
              Icon(Icons.Filled.Close, contentDescription = "Close search")
            }
          }
        }

        if (detail == null) {
          ScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 0.dp) {
            tabTitles.forEachIndexed { index, title ->
              Tab(
                selected = selectedTab == index,
                onClick = { selectedTab = index },
                text = { Text(title) },
              )
            }
          }
        }

        when {
          !audioPermissionGranted -> {
            Box(
              modifier = Modifier.fillMaxSize().padding(24.dp),
              contentAlignment = Alignment.Center,
            ) {
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                  text = "Allow access to audio files to see your music here.",
                  style = MaterialTheme.typography.bodyMedium,
                )
                Button(
                  onClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                      permissionLauncher.launch(Manifest.permission.READ_MEDIA_AUDIO)
                    }
                  },
                  modifier = Modifier.padding(top = 16.dp),
                ) {
                  Text("Allow audio access")
                }
              }
            }
          }

          isLoading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
              CircularProgressIndicator()
            }
          }

          tracks.isEmpty() -> {
            EmptyState(
              icon = Icons.Filled.MusicNote,
              title = "No audio found",
              message = "No audio files were found on this phone.",
            )
          }

          detail != null -> {
            TrackList(
              tracks = detailTracks,
              fields = fields,
              viewModel = viewModel,
              navigationBarHeight = navigationBarHeight,
              onPlay = { track -> playTrack(track, detailTracks) },
              onLongClick = { track ->
                val d = detail
                if (d?.kind == "playlist" && d.playlistId != null) {
                  removeTrack = d.playlistId to track
                } else {
                  addTrack = track
                }
              },
            )
          }

          selectedTab == 0 -> {
            TrackList(
              tracks = visibleSongs,
              fields = fields,
              viewModel = viewModel,
              navigationBarHeight = navigationBarHeight,
              onPlay = { track -> playTrack(track, visibleSongs) },
              onLongClick = { track -> addTrack = track },
            )
          }

          selectedTab == 1 -> {
            GroupList(
              groups = albums,
              isGrid = isGrid,
              gridColumns = gridColumns,
              fields = fields,
              icon = Icons.Filled.Album,
              navigationBarHeight = navigationBarHeight,
              onClick = { group -> detail = AudioDetail("album", group.key, group.title) },
            )
          }

          selectedTab == 2 -> {
            GroupList(
              groups = artists,
              isGrid = isGrid,
              gridColumns = gridColumns,
              fields = fields,
              icon = Icons.Filled.Person,
              navigationBarHeight = navigationBarHeight,
              onClick = { group -> detail = AudioDetail("artist", group.key, group.title) },
            )
          }

          selectedTab == 3 -> {
            Column(modifier = Modifier.fillMaxSize()) {
              Text(
                text = "${playlists.size} playlists",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 4.dp),
              )
              LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = navigationBarHeight + 96.dp),
              ) {
                items(playlists, key = { it.id }) { playlist ->
                  val count = viewModel.playlistTracks(playlist).size
                  ListItem(
                    modifier =
                      Modifier.fillMaxWidth()
                        .combinedClickable(
                          onClick = { detail = AudioDetail("playlist", playlist.id, playlist.name, playlistId = playlist.id) },
                          onLongClick = {
                            if (!playlist.isFavorites) deletePlaylist = playlist
                          },
                        ),
                    leadingContent = {
                      Surface(
                        modifier = Modifier.size(44.dp).clip(CircleShape),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                      ) {
                        Box(contentAlignment = Alignment.Center) {
                          Icon(
                            imageVector = if (playlist.isFavorites) Icons.Filled.Favorite else Icons.Filled.MusicNote,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp),
                          )
                        }
                      }
                    },
                    headlineContent = { Text(playlist.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    supportingContent = { Text("$count songs") },
                  )
                }
              }
            }
          }

          selectedTab == 4 -> {
            GroupList(
              groups = folders,
              isGrid = isGrid,
              gridColumns = gridColumns,
              fields = fields,
              icon = Icons.Filled.Folder,
              navigationBarHeight = navigationBarHeight,
              onClick = { group -> detail = AudioDetail("folder", group.key, group.title) },
            )
          }
        }
      }

      // Floating button: Play on Songs/Albums/Artists/Folders, + to create
      // a playlist on the Playlists tab.
      if (audioPermissionGranted && !isLoading && tracks.isNotEmpty()) {
        FloatingActionButton(
          onClick = {
            if (detail == null && selectedTab == 3) {
              showCreatePlaylist = true
            } else if (detail != null) {
              playFirst(detailTracks)
            } else {
              when (selectedTab) {
                0 -> playFirst(visibleSongs)
                1 -> playFirst(albums.firstOrNull()?.tracks.orEmpty())
                2 -> playFirst(artists.firstOrNull()?.tracks.orEmpty())
                4 -> playFirst(folders.firstOrNull()?.tracks.orEmpty())
                else -> playFirst(visibleSongs)
              }
            }
          },
          modifier = Modifier.align(Alignment.BottomEnd).padding(end = 16.dp, bottom = navigationBarHeight + 16.dp),
        ) {
          Icon(
            imageVector = if (detail == null && selectedTab == 3) Icons.Filled.Add else Icons.Filled.PlayArrow,
            contentDescription = if (detail == null && selectedTab == 3) "Create playlist" else "Play",
          )
        }
      }
    }

    // Add to playlist dialog (long-press a song).
    val trackToAdd = addTrack
    if (trackToAdd != null) {
      AlertDialog(
        onDismissRequest = { addTrack = null },
        title = { Text("Add to playlist") },
        text = {
          Column {
            Text(trackToAdd.title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(bottom = 8.dp))
            playlists.forEach { playlist ->
              Row(
                modifier = Modifier.fillMaxWidth().clickable {
                  viewModel.addToPlaylist(playlist.id, trackToAdd)
                  addTrack = null
                }.padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = if (playlist.isFavorites) Icons.Filled.Favorite else Icons.Filled.MusicNote,
                  contentDescription = null,
                  modifier = Modifier.padding(end = 12.dp),
                )
                Text(playlist.name)
              }
            }
            Row(
              modifier = Modifier.fillMaxWidth().clickable {
                pendingAddTrack = trackToAdd
                addTrack = null
                showCreatePlaylist = true
              }.padding(vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.padding(end = 12.dp))
              Text("Create new playlist")
            }
          }
        },
        confirmButton = {},
        dismissButton = {
          TextButton(onClick = { addTrack = null }) { Text("Cancel") }
        },
      )
    }

    // Create playlist dialog.
    if (showCreatePlaylist) {
      AlertDialog(
        onDismissRequest = { showCreatePlaylist = false; pendingAddTrack = null },
        title = { Text("New playlist") },
        text = {
          OutlinedTextField(
            value = newPlaylistName,
            onValueChange = { newPlaylistName = it },
            placeholder = { Text("Playlist name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
        },
        confirmButton = {
          TextButton(
            enabled = newPlaylistName.isNotBlank(),
            onClick = {
              val created = viewModel.createPlaylist(newPlaylistName)
              val pending = pendingAddTrack
              if (created != null && pending != null) viewModel.addToPlaylist(created.id, pending)
              newPlaylistName = ""
              pendingAddTrack = null
              showCreatePlaylist = false
            },
          ) { Text("Create") }
        },
        dismissButton = {
          TextButton(onClick = { showCreatePlaylist = false; pendingAddTrack = null; newPlaylistName = "" }) { Text("Cancel") }
        },
      )
    }

    // Delete playlist dialog (long-press a playlist, Favorites cannot be deleted).
    val playlistToDelete = deletePlaylist
    if (playlistToDelete != null) {
      AlertDialog(
        onDismissRequest = { deletePlaylist = null },
        title = { Text("Delete playlist?") },
        text = { Text("Delete \"${playlistToDelete.name}\"? The audio files stay on your phone.") },
        confirmButton = {
          TextButton(onClick = { viewModel.deletePlaylist(playlistToDelete.id); deletePlaylist = null }) { Text("Delete") }
        },
        dismissButton = {
          TextButton(onClick = { deletePlaylist = null }) { Text("Cancel") }
        },
      )
    }

    // Remove from playlist dialog (long-press a song inside a playlist).
    val trackToRemove = removeTrack
    if (trackToRemove != null) {
      AlertDialog(
        onDismissRequest = { removeTrack = null },
        title = { Text("Remove from playlist?") },
        text = { Text("Remove \"${trackToRemove.second.title}\" from this playlist? The file stays on your phone.") },
        confirmButton = {
          TextButton(onClick = { viewModel.removeFromPlaylist(trackToRemove.first, trackToRemove.second); removeTrack = null }) { Text("Remove") }
        },
        dismissButton = {
          TextButton(onClick = { removeTrack = null }) { Text("Cancel") }
        },
      )
    }

    // Sort & View Options, like the main window: the shared SortDialog,
    // with audio options instead of video options.
    SortDialog(
      isOpen = showSortDialog,
      onDismiss = { showSortDialog = false },
      title = "Sort & View Options",
      // Count only makes sense on the group tabs (Albums/Artists/Folders).
      // On Songs/Playlists it used to silently behave like Title.
      sortType = when (sortBy) {
        AudioSortBy.TITLE -> "Title"
        AudioSortBy.DATE -> "Date"
        AudioSortBy.SIZE -> "Size"
        AudioSortBy.COUNT ->
          if (detail == null && selectedTab in listOf(1, 2, 4)) "Count" else "Title"
      },
      onSortTypeChange = { typeName ->
        viewModel.setSortBy(
          when (typeName) {
            "Title" -> AudioSortBy.TITLE
            "Date" -> AudioSortBy.DATE
            "Size" -> AudioSortBy.SIZE
            "Count" -> AudioSortBy.COUNT
            else -> AudioSortBy.TITLE
          },
        )
      },
      sortOrderAsc = sortAscending,
      onSortOrderChange = { isAsc -> viewModel.setSortAscending(isAsc) },
      types = if (detail == null && selectedTab in listOf(1, 2, 4)) {
        listOf("Title", "Date", "Size", "Count")
      } else {
        listOf("Title", "Date", "Size")
      },
      icons = if (detail == null && selectedTab in listOf(1, 2, 4)) {
        listOf(
          Icons.Filled.Title,
          Icons.Filled.CalendarToday,
          Icons.Filled.SwapVert,
          Icons.Filled.FormatListNumbered,
        )
      } else {
        listOf(
          Icons.Filled.Title,
          Icons.Filled.CalendarToday,
          Icons.Filled.SwapVert,
        )
      },
      getLabelForType = { type, _ ->
        when (type) {
          "Title" -> Pair("A-Z", "Z-A")
          "Date" -> Pair("Oldest", "Newest")
          "Size" -> Pair("Smallest", "Largest")
          "Count" -> Pair("Fewest", "Most")
          else -> Pair("Asc", "Desc")
        }
      },
      layoutModeSelector = ViewModeSelector(
        label = "Layout",
        firstOptionLabel = "List",
        secondOptionLabel = "Grid",
        firstOptionIcon = Icons.AutoMirrored.Filled.ViewList,
        secondOptionIcon = Icons.Filled.GridView,
        isFirstOptionSelected = !isGrid,
        onViewModeChange = { isFirstOption -> viewModel.setGrid(!isFirstOption) },
      ),
      folderGridColumnSelector = if (isGrid) {
        GridColumnSelector(
          label = "Grid Columns",
          currentValue = gridColumns,
          onValueChange = { viewModel.setGridColumns(it) },
          valueRange = 2f..4f,
          steps = 1,
          caption = "Audio Grid",
        )
      } else {
        null
      },
      visibilityToggles = listOf(
        VisibilityToggle("Full Name", fields.showFullName) { viewModel.setFields(fields.copy(showFullName = it)) },
        VisibilityToggle("Path", fields.showPath) { viewModel.setFields(fields.copy(showPath = it)) },
        VisibilityToggle("Total songs", fields.showCount) { viewModel.setFields(fields.copy(showCount = it)) },
        VisibilityToggle("Total duration", fields.showDuration) { viewModel.setFields(fields.copy(showDuration = it)) },
        VisibilityToggle("Folder size", fields.showSize) { viewModel.setFields(fields.copy(showSize = it)) },
        VisibilityToggle("Date", fields.showDate) { viewModel.setFields(fields.copy(showDate = it)) },
      ),
    )
  }

  @OptIn(ExperimentalFoundationApi::class)
  @Composable
  private fun TrackList(
    tracks: List<AudioTrack>,
    fields: AudioViewFields,
    viewModel: AudioLibraryViewModel,
    navigationBarHeight: androidx.compose.ui.unit.Dp,
    onPlay: (AudioTrack) -> Unit,
    onLongClick: (AudioTrack) -> Unit,
  ) {
    if (tracks.isEmpty()) {
      EmptyState(
        icon = Icons.Filled.MusicNote,
        title = "No audio found",
        message = "No audio files match here.",
      )
      return
    }
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(bottom = navigationBarHeight + 96.dp),
    ) {
      items(tracks, key = { it.id }) { track ->
        ListItem(
          modifier =
            Modifier.fillMaxWidth()
              .combinedClickable(onClick = { onPlay(track) }, onLongClick = { onLongClick(track) }),
          leadingContent = {
            Surface(
              modifier = Modifier.size(44.dp).clip(CircleShape),
              color = MaterialTheme.colorScheme.secondaryContainer,
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = if (viewModel.isFavorite(track.id)) Icons.Filled.Favorite else Icons.Filled.MusicNote,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(24.dp),
                )
              }
            }
          },
          headlineContent = {
            Text(
              text = if (fields.showFullName) track.displayName else track.title,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          },
          supportingContent = {
            Text(
              text = trackDetails(track, fields),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          },
        )
      }
    }
  }

  @Composable
  private fun GroupList(
    groups: List<AudioGroup>,
    isGrid: Boolean,
    gridColumns: Int,
    fields: AudioViewFields,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    navigationBarHeight: androidx.compose.ui.unit.Dp,
    onClick: (AudioGroup) -> Unit,
  ) {
    if (groups.isEmpty()) {
      EmptyState(
        icon = Icons.Filled.MusicNote,
        title = "Nothing here yet",
        message = "No groups were found.",
      )
      return
    }
    if (isGrid) {
      LazyVerticalGrid(
        columns = GridCells.Fixed(gridColumns),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp, 12.dp, 12.dp, navigationBarHeight + 96.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        items(groups, key = { it.key }) { group ->
          Surface(
            modifier = Modifier.fillMaxWidth().clickable { onClick(group) },
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.secondaryContainer,
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
              Text(group.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 8.dp))
              Text(groupDetails(group, fields), style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
          }
        }
      }
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = navigationBarHeight + 96.dp),
      ) {
        items(groups, key = { it.key }) { group ->
          ListItem(
            modifier = Modifier.fillMaxWidth().clickable { onClick(group) },
            leadingContent = {
              Surface(
                modifier = Modifier.size(44.dp).clip(CircleShape),
                color = MaterialTheme.colorScheme.secondaryContainer,
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                }
              }
            },
            headlineContent = { Text(group.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            supportingContent = { Text(groupDetails(group, fields), maxLines = 1, overflow = TextOverflow.Ellipsis) },
          )
        }
      }
    }
  }

  private fun trackDetails(track: AudioTrack, fields: AudioViewFields): String {
    val parts = mutableListOf<String>()
    if (fields.showPath) {
      parts += track.path
    } else {
      val artistAlbum =
        listOf(track.artist, track.album).filter { it.isNotBlank() }.joinToString("  •  ")
      if (artistAlbum.isNotBlank()) parts += artistAlbum
    }
    if (fields.showDuration) parts += MediaFormatUtils.formatDuration(track.durationMs)
    if (fields.showSize) parts += MediaFormatUtils.formatFileSize(track.size)
    if (fields.showDate && track.dateAddedSec > 0) {
      parts += SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(track.dateAddedSec * 1000))
    }
    return parts.joinToString("  •  ")
  }

  private fun groupDetails(group: AudioGroup, fields: AudioViewFields): String {
    val parts = mutableListOf<String>()
    if (group.subtitle.isNotBlank()) parts += group.subtitle
    if (fields.showCount) parts += "${group.count} songs"
    if (fields.showDuration) parts += MediaFormatUtils.formatDuration(group.totalDurationMs)
    if (fields.showSize) parts += MediaFormatUtils.formatFileSize(group.totalSize)
    return parts.joinToString("  •  ")
  }
}
