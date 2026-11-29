
package com.vibeey.music

import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.clip
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebChromeClient
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberCoroutineScope
import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.LaunchedEffect
import androidx.core.content.ContextCompat
import kotlinx.coroutines.launch
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Background = Color(0xFF09090B)
private val Panel = Color(0xFF17171D)
private val White = Color(0xFFF5F5F7)
private val Muted = Color(0xFF85858D)
private val Accent = Color(0xFFB5A4FF)

data class Track(
    val title: String,
    val artist: String,
    val color: Color,
    val mediaUri: Uri? = null,
    val albumArtUri: Uri? = null,
    val durationMs: Long = 0L
)

private val demoTracks = listOf(
    Track("Kanavazhage", "Rithish", Color(0xFF51447E)),
    Track("Afterglow", "Unknown Artist", Color(0xFF8B526A)),
    Track("Lost In Space", "Unknown Artist", Color(0xFF345B78)),
    Track("Golden Hour", "Unknown Artist", Color(0xFF987044)),
    Track("Silent Waves", "Unknown Artist", Color(0xFF426F70))
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = android.graphics.Color.rgb(9, 9, 11)
        window.navigationBarColor = android.graphics.Color.rgb(9, 9, 11)

        setContent {
            VibeeyApp()
        }
    }
}


@Composable
fun VibeeyApp() {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

val audioPlayer = remember {
    VibeeyAudioPlayer(context)
}

DisposableEffect(audioPlayer) {
    onDispose {
        audioPlayer.release()
    }
}

    var musicTracks by remember {
        mutableStateOf<List<Track>>(emptyList())
    }
    var musicQueue by remember {
    mutableStateOf<List<Track>>(emptyList())
}

    var scanStatus by remember {
        mutableStateOf("Discovering music...")
    }

    var searchQuery by remember {
        mutableStateOf("tamil")
    }

    var isSearching by remember {
        mutableStateOf(false)
    }

    var currentTab by remember { mutableStateOf("Home") }
    var selectedTrack by remember { mutableStateOf(demoTracks[0]) }
    var isPlaying by remember { mutableStateOf(false) }
    var currentPosition by remember { mutableStateOf(0L) }
    var duration by remember { mutableStateOf(0L) }
    LaunchedEffect(isPlaying, selectedTrack) {
    while (isPlaying) {
        currentPosition = audioPlayer.getCurrentPosition()
        duration = audioPlayer.getDuration()
        kotlinx.coroutines.delay(500)
    }
}
    var showPlayer by remember { mutableStateOf(false) }
    var showYoutubeTest by remember { mutableStateOf(false) }
    var libraryFilter by remember { mutableStateOf("Songs") }

    fun searchOnline(query: String) {
        if (query.isBlank()) {
            scanStatus = "Enter a song, artist or genre."
            return
        }

        scope.launch {
            isSearching = true
            scanStatus = "Searching Jamendo..."

            try {
                val results = JamendoRepository.searchTracks(query)

musicTracks = results.map { it.track }
musicQueue = musicTracks

                scanStatus = if (musicTracks.isEmpty()) {
                    "No tracks found. Try another search."
                } else {
                    "${musicTracks.size} tracks discovered."
                }
            } catch (error: Exception) {
                scanStatus = "Search error: ${error.message}"
            }

            isSearching = false
        }
    }

    LaunchedEffect(Unit) {
        searchOnline("tamil")
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Background,
            surface = Panel,
            primary = Accent,
            onPrimary = Background,
            onBackground = White,
            onSurface = White
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Background
        ) {
            Scaffold(
                containerColor = Background,
                bottomBar = {
                    Column {

                        MiniPlayer(
    track = selectedTrack,
    playing = isPlaying,
    onPlay = {
        if (isPlaying) {
            audioPlayer.pause()
            isPlaying = false
        } else {
            val url = selectedTrack.mediaUri
            if (url != null) {
                audioPlayer.play(url.toString())
                isPlaying = true
            }
        }
    },
    onOpen = { showPlayer = true }
)

                        NavigationBar(
                            containerColor = Background,
                            contentColor = White
                        ) {
                            val tabs = listOf(
                                "Home" to "⌂",
                                "Library" to "▤",
                                "Playlists" to "♫",
                                "Settings" to "⚙"
                            )

                            tabs.forEach { (name, symbol) ->
                                NavigationBarItem(
                                    selected = currentTab == name,
                                    onClick = { currentTab = name },
                                    icon = {
                                        Text(symbol, fontSize = 22.sp)
                                    },
                                    label = {
                                        Text(name, fontSize = 10.sp)
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Accent,
                                        selectedTextColor = Accent,
                                        indicatorColor = Panel,
                                        unselectedIconColor = Muted,
                                        unselectedTextColor = Muted
                                    )
                                )
                            }
                        }
                    }
                }
            ) { padding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {
                    if (showYoutubeTest) {
    YouTubeTestScreen(
        onBack = { showYoutubeTest = false }
    )
} else if (showPlayer) {
                        NowPlayingScreen(
    track = selectedTrack,
    queue = musicQueue,                       
    playing = isPlaying,
    currentPosition = currentPosition,
    duration = duration,
    onSeek = { position ->
    audioPlayer.seekTo(position)
    currentPosition = position
},                      
    onBack = { showPlayer = false },
    onPlay = {
        if (isPlaying) {
            audioPlayer.pause()
            isPlaying = false
        } else {
            val url = selectedTrack.mediaUri
            if (url != null) {
                if (audioPlayer.isPlaying()) {
                    audioPlayer.resume()
                } else {
                    audioPlayer.play(url.toString())
                }
                isPlaying = true
            }
        }
    },
    onNext = {
        val index = musicTracks.indexOf(selectedTrack)
        if (musicTracks.isNotEmpty()) {
            val nextIndex = (index + 1) % musicTracks.size
            selectedTrack = musicTracks[nextIndex]
            selectedTrack.mediaUri?.let {
                audioPlayer.play(it.toString())
                isPlaying = true
            }
        }
    }
)
                    } else {
                        when (currentTab) {
                            "Home" -> HomeScreen(
                                tracks = musicTracks,
                                status = scanStatus,
                                query = searchQuery,
                                searching = isSearching,
                                onQueryChange = { searchQuery = it },
                                onSearch = { searchOnline(searchQuery) },
                                onSelect = {
    selectedTrack = it
    showPlayer = true

    it.mediaUri?.let { url ->
        audioPlayer.play(url.toString())
        isPlaying = true
    }
                                }
                            )

                            "Library" -> LibraryScreen(
                                filter = libraryFilter,
                                tracks = musicTracks,
                                status = scanStatus,
                                onFilter = { libraryFilter = it },
                                onSelect = {
    selectedTrack = it
    showPlayer = true

    it.mediaUri?.let { url ->
        audioPlayer.play(url.toString())
        isPlaying = true
    }
                                }
                            )

                            "Playlists" -> PlaylistsScreen()
                            "Settings" -> SettingsScreen(
    onYouTubeTest = { showYoutubeTest = true }
)
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun Header() {
    Column(
        modifier = Modifier.padding(
            start = 24.dp,
            end = 24.dp,
            top = 24.dp,
            bottom = 20.dp
        )
    ) {
        Text(
            "VIBEEY",
            color = White,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 4.sp
        )

        Text(
            "FEEL THE SONG. SEE THE COLOURS.",
            color = Muted,
            fontSize = 9.sp,
            letterSpacing = 1.5.sp
        )
    }
}

@Composable
fun HomeScreen(
    tracks: List<Track>,
    status: String,
    query: String,
    searching: Boolean,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onSelect: (Track) -> Unit
)  {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Header()

            Column(
                modifier = Modifier.padding(horizontal = 24.dp)
            ) {
                Text(
                    "YOUR SOUND.",
                    color = Muted,
                    fontSize = 11.sp,
                    letterSpacing = 2.sp
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    "Your music,\nyour atmosphere.",
                    color = White,
                    fontSize = 34.sp,
                    lineHeight = 41.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(Modifier.height(24.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .background(
                            BrushColor(),
                            RoundedCornerShape(22.dp)
                        )
                        .padding(20.dp),
                    contentAlignment = Alignment.BottomStart
                ) {
                    Column {
                        Text(
                            "ADAPTIVE MOODSYNC",
                            color = Accent,
                            fontSize = 10.sp,
                            letterSpacing = 2.sp
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            "Every song.\nA different atmosphere.",
                            color = White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(Modifier.height(30.dp))

                SectionTitle("Discover music")

OutlinedTextField(
    value = query,
    onValueChange = onQueryChange,
    modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 24.dp),
    placeholder = {
        Text("Search songs, artists or genres")
    },
    singleLine = true,
    shape = RoundedCornerShape(14.dp)
)

Spacer(Modifier.height(10.dp))

Button(
    onClick = onSearch,
    enabled = !searching,
    modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 24.dp),
    colors = ButtonDefaults.buttonColors(
        containerColor = Accent,
        contentColor = Background
    )
) {
    Text(if (searching) "Searching..." else "Search music")
}

Spacer(Modifier.height(20.dp))

SectionTitle("Online tracks")
            }
        }

        if (tracks.isEmpty()) {
    item {
        EmptyMessage(status)
    }
} else {
    items(tracks.take(3)) { track ->
        TrackRow(track = track, onClick = { onSelect(track) })
    }
        }

        item {
            Spacer(Modifier.height(24.dp))

            SectionTitle("Made for your mood")

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MoodCard("Chill", Color(0xFF344D69), Modifier.weight(1f))
                MoodCard("Focus", Color(0xFF4D456F), Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun BrushColor(): Color = Color(0xFF222033)

@Composable
fun SectionTitle(title: String) {
    Text(
        title,
        modifier = Modifier.padding(
            start = 24.dp,
            end = 24.dp,
            bottom = 12.dp
        ),
        color = White,
        fontSize = 19.sp,
        fontWeight = FontWeight.SemiBold
    )
}

@Composable
fun TrackRow(track: Track, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 24.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(49.dp)
                .background(track.color, RoundedCornerShape(11.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text("♫", color = White, fontSize = 23.sp)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 14.dp)
        ) {
            Text(
                track.title,
                color = White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                track.artist,
                color = Muted,
                fontSize = 11.sp
            )
        }

        Text("•••", color = Muted, fontSize = 18.sp)
    }
}

@Composable
fun MoodCard(title: String, color: Color, modifier: Modifier) {
    Column(
        modifier = modifier
            .height(105.dp)
            .background(color, RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.Bottom
    ) {
        Text(title, color = White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun LibraryScreen(
    filter: String,
    tracks: List<Track>,
    status: String,
    onFilter: (String) -> Unit,
    onSelect: (Track) -> Unit
)
 {
    Column(Modifier.fillMaxSize()) {
        Header()

        Text(
            "Your Library",
            modifier = Modifier.padding(horizontal = 24.dp),
            color = White,
            fontSize = 29.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(Modifier.height(20.dp))

        Row(
            modifier = Modifier.padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            listOf("Songs", "Albums", "Artists").forEach {
                FilterChip(
                    selected = filter == it,
                    onClick = { onFilter(it) },
                    label = { Text(it) }
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        when (filter) {
            "Songs" -> LazyColumn {
    if (tracks.isEmpty()) {
        item {
            EmptyMessage(status)
        }
    } else {
        items(tracks) { track ->
            TrackRow(track) {
                onSelect(track)
            }
        }
    }
            }

            "Albums" -> EmptyMessage("Your albums will appear here.")

            else -> EmptyMessage("Your artists will appear here.")
        }
    }
}

@Composable
fun PlaylistsScreen() {
    Column(Modifier.fillMaxSize()) {
        Header()

        Text(
            "Playlists",
            modifier = Modifier.padding(horizontal = 24.dp),
            color = White,
            fontSize = 29.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(Modifier.height(24.dp))

        MoodCard(
            "＋   Create your first playlist",
            Panel,
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        )

        Spacer(Modifier.height(20.dp))

        EmptyMessage("Your music collections will live here.")
    }
}

@Composable
fun SettingsScreen(
    onYouTubeTest: () -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        Header()

        Text(
            "Settings",
            modifier = Modifier.padding(horizontal = 24.dp),
            color = White,
            fontSize = 29.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(Modifier.height(20.dp))

        SettingRow("Appearance", "Pure Minimal")
        SettingRow("MoodSync", "Adaptive accent")
        SettingRow("Music preferences", "Language, genre and mood")
        SettingRow("Playback", "Audio settings")
        SettingRow("About VIBEEY", "Version 1.0")
        SettingRow(
    "YouTube Playback Test",
    "Test official YouTube player"
)

Button(
    onClick = onYouTubeTest,
    modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 24.dp),
    colors = ButtonDefaults.buttonColors(
        containerColor = Accent,
        contentColor = Background
    )
) {
    Text("Open YouTube Test")
}
    }
}

@Composable
fun SettingRow(title: String, subtitle: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { }
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        Text(title, color = White, fontSize = 15.sp)
        Spacer(Modifier.height(4.dp))
        Text(subtitle, color = Muted, fontSize = 11.sp)
    }
}

@Composable
fun EmptyMessage(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(28.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(message, color = Muted, fontSize = 13.sp)
    }
}

@Composable
fun MiniPlayer(
    track: Track,
    playing: Boolean,
    onPlay: () -> Unit,
    onOpen: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .background(Panel, RoundedCornerShape(14.dp))
            .clickable { onOpen() }
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(39.dp)
                .background(track.color, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text("♫", color = White, fontSize = 19.sp)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp)
        ) {
            Text(track.title, color = White, fontSize = 12.sp)
            Text("VIBEEY DEMO", color = Muted, fontSize = 9.sp)
        }

        Text(
            if (playing) "Ⅱ" else "▶",
            modifier = Modifier
                .clickable { onPlay() }
                .padding(10.dp),
            color = White,
            fontSize = 19.sp
        )
    }
}

@Composable
fun NowPlayingScreen(
    track: Track,
    queue: List<Track>,
    playing: Boolean,
    currentPosition: Long,
    duration: Long,
    onSeek: (Long) -> Unit,
    onBack: () -> Unit,
    onPlay: () -> Unit,
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "‹",
                color = White,
                fontSize = 32.sp,
                modifier = Modifier.clickable { onBack() }
            )
            Spacer(Modifier.weight(1f))
            Text("NOW PLAYING", color = Muted, fontSize = 10.sp, letterSpacing = 2.sp)
            Spacer(Modifier.weight(1f))
            Text("•••", color = White, fontSize = 20.sp)
        }

        Spacer(Modifier.weight(1f))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .background(track.color, RoundedCornerShape(25.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (track.albumArtUri != null) {
    AsyncImage(
        model = track.albumArtUri,
        contentDescription = "Album artwork",
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(25.dp))
    )
} else {
    Text("♫", color = White, fontSize = 100.sp)
            }
        }

        Spacer(Modifier.height(35.dp))

        Text(track.title, color = White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text(track.artist, color = Muted, fontSize = 14.sp)

        Spacer(Modifier.height(35.dp))

        Column {
    Slider(
        value = currentPosition.toFloat()
            .coerceIn(0f, duration.coerceAtLeast(1L).toFloat()),
        onValueChange = {
            onSeek(it.toLong())
        },
        valueRange = 0f..duration.coerceAtLeast(1L).toFloat(),
        enabled = duration > 0L,
        colors = SliderDefaults.colors(
            thumbColor = Accent,
            activeTrackColor = Accent,
            inactiveTrackColor = Panel
        )
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            "%02d:%02d".format(
                currentPosition / 60000,
                (currentPosition / 1000) % 60
            ),
            color = Muted,
            fontSize = 11.sp
        )

        Text(
            "%02d:%02d".format(
                duration / 60000,
                (duration / 1000) % 60
            ),
            color = Muted,
            fontSize = 11.sp
        )
    }
        }

        Spacer(Modifier.height(28.dp))
Row(
    modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 80.dp),
    horizontalArrangement = Arrangement.SpaceEvenly,
    verticalAlignment = Alignment.CenterVertically
) {
    Text("↻", color = Muted, fontSize = 26.sp)

    Text("◀", color = White, fontSize = 27.sp)

    Box(
        modifier = Modifier
            .requiredSize(68.dp)
            .background(White, CircleShape)
            .clickable { onPlay() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            if (playing) "Ⅱ" else "▶",
            color = Background,
            fontSize = 29.sp
        )
    }

    Text(
        "▶",
        color = White,
        fontSize = 27.sp,
        modifier = Modifier.clickable { onNext() }
    )

    Text("♡", color = Muted, fontSize = 28.sp)
}

        Spacer(Modifier.weight(1f))
        Column(
    modifier = Modifier
        .fillMaxWidth()
        .padding(top = 20.dp)
) {
    Text(
        "UP NEXT",
        color = White,
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 2.sp
    )

    Spacer(Modifier.height(10.dp))

    if (queue.isEmpty()) {
        Text(
            "No more songs in queue",
            color = Muted,
            fontSize = 12.sp
        )
    } else {
        queue.take(3).forEach { queuedTrack ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("♫", color = Accent, fontSize = 20.sp)

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp)
                ) {
                    Text(
                        queuedTrack.title,
                        color = White,
                        fontSize = 13.sp
                    )
                    Text(
                        queuedTrack.artist,
                        color = Muted,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}
    }
}

@Composable
fun YouTubeTestScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "‹",
                color = White,
                fontSize = 32.sp,
                modifier = Modifier.clickable { onBack() }
            )

            Spacer(modifier = Modifier.width(16.dp))

            Text(
                text = "YOUTUBE PLAYBACK TEST",
                color = White,
                fontWeight = FontWeight.Bold
            )
        }

        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            factory = { context ->
                WebView(context).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    webViewClient = WebViewClient()
                    webChromeClient = WebChromeClient()

                    val html = context.assets
    .open("youtube_test.html")
    .bufferedReader()
    .use { it.readText() }

loadDataWithBaseURL(
    "https://com.vibeey.music/",
    html,
    "text/html",
    "UTF-8",
    null
)
                }
            }
        )
    }
}
