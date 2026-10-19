package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.AppBottomBar
import com.example.ui.components.AppTopBar
import com.example.ui.components.ImportPlaylistDialog
import com.example.ui.components.NetworkStreamDialog
import com.example.ui.components.StreamSelectionDialog
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HighlightsScreen
import com.example.ui.screens.LiveEventsScreen
import com.example.ui.screens.MenuScreen
import com.example.ui.screens.PlaylistsScreen
import com.example.ui.screens.ScoreboardScreen
import com.example.ui.screens.SportsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.VideoPlayerScreen
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.FootballLiveTvTheme
import com.example.ui.theme.NavyBackground
import com.example.ui.theme.NavySurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.SportsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FootballLiveTvTheme {
                MainApp()
            }
        }
    }
}

@Composable
fun MainApp(viewModel: SportsViewModel = viewModel()) {
    val context = LocalContext.current
    val currentScreen by viewModel.currentScreen.collectAsState()
    val matchForStreamSelection by viewModel.matchForStreamSelection.collectAsState()
    val showNetworkStreamDialog by viewModel.showNetworkStreamDialog.collectAsState()
    val showImportPlaylistDialog by viewModel.showImportPlaylistDialog.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    var showTelegramDialog by remember { mutableStateOf(false) }

    // Intercept back navigation
    BackHandler(enabled = currentScreen != AppScreen.LIVE_EVENTS && currentScreen != AppScreen.SPLASH) {
        if (!viewModel.navigateBack()) {
            viewModel.navigateTo(AppScreen.LIVE_EVENTS)
        }
    }

    if (currentScreen == AppScreen.SPLASH) {
        SplashScreen(
            onSplashFinished = {
                viewModel.navigateTo(AppScreen.LIVE_EVENTS)
            }
        )
    } else {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .testTag("main_scaffold"),
            containerColor = NavyBackground,
            topBar = {
                if (currentScreen != AppScreen.VIDEO_PLAYER &&
                    currentScreen != AppScreen.CRICKET_SCORE &&
                    currentScreen != AppScreen.FOOTBALL_SCORE
                ) {
                    val title = when (currentScreen) {
                        AppScreen.MENU -> "Menu"
                        AppScreen.FAVORITES -> "Favorites"
                        AppScreen.SPORTS -> "Sports"
                        AppScreen.CATEGORIES -> "Categories"
                        AppScreen.PLAYLISTS -> "Playlists"
                        AppScreen.HIGHLIGHTS -> "Highlights"
                        else -> "Football Live Tv"
                    }
                    AppTopBar(
                        title = title,
                        searchQuery = searchQuery,
                        onSearchQueryChange = { viewModel.setSearchQuery(it) },
                        onRefresh = { viewModel.refreshMatches() },
                        onOpenTelegram = { showTelegramDialog = true }
                    )
                }
            },
            bottomBar = {
                if (currentScreen != AppScreen.VIDEO_PLAYER) {
                    AppBottomBar(
                        currentScreen = currentScreen,
                        onNavigate = { viewModel.navigateTo(it) }
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(NavyBackground)
            ) {
                when (currentScreen) {
                    AppScreen.SPLASH -> {}
                    AppScreen.LIVE_EVENTS -> LiveEventsScreen(viewModel = viewModel)
                    AppScreen.VIDEO_PLAYER -> VideoPlayerScreen(
                        viewModel = viewModel,
                        onBack = {
                            if (!viewModel.navigateBack()) {
                                viewModel.navigateTo(AppScreen.LIVE_EVENTS)
                            }
                        }
                    )
                    AppScreen.FAVORITES -> FavoritesScreen(viewModel = viewModel)
                    AppScreen.SPORTS -> SportsScreen(viewModel = viewModel)
                    AppScreen.CATEGORIES -> CategoriesScreen(viewModel = viewModel)
                    AppScreen.MENU -> MenuScreen(viewModel = viewModel)
                    AppScreen.PLAYLISTS -> PlaylistsScreen(viewModel = viewModel)
                    AppScreen.HIGHLIGHTS -> HighlightsScreen(viewModel = viewModel)
                    AppScreen.CRICKET_SCORE -> ScoreboardScreen(
                        initialTab = 0,
                        onBack = { viewModel.navigateBack() }
                    )
                    AppScreen.FOOTBALL_SCORE -> ScoreboardScreen(
                        initialTab = 1,
                        onBack = { viewModel.navigateBack() }
                    )
                }
            }
        }
    }

    // Multiple Stream Selection Dialog Popup
    matchForStreamSelection?.let { match ->
        StreamSelectionDialog(
            match = match,
            onSelectStream = { stream ->
                viewModel.playMatchStream(match, stream)
            },
            onDismiss = { viewModel.closeStreamSelection() }
        )
    }

    // Direct Network Stream URL Input Dialog
    if (showNetworkStreamDialog) {
        NetworkStreamDialog(
            onPlayUrl = { title, url ->
                viewModel.setShowNetworkStreamDialog(false)
                viewModel.playCustomStream(title, url)
            },
            onDismiss = { viewModel.setShowNetworkStreamDialog(false) }
        )
    }

    // Import M3U Playlist Dialog
    if (showImportPlaylistDialog) {
        ImportPlaylistDialog(
            onImport = { name, sourceUrl, content ->
                viewModel.importPlaylist(name, sourceUrl, content)
            },
            onDismiss = { viewModel.setShowImportPlaylistDialog(false) }
        )
    }

    // Telegram Community Dialog
    if (showTelegramDialog) {
        AlertDialog(
            onDismissRequest = { showTelegramDialog = false },
            title = {
                Text(
                    "Telegram Channel",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Text(
                    "Join our official Telegram channel @FootballLiveTV for instant match notifications, schedule updates, and live server announcements.",
                    color = TextSecondary,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showTelegramDialog = false
                        try {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/FootballLiveTV"))
                            context.startActivity(intent)
                        } catch (_: Exception) {}
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyanAccent)
                ) {
                    Text("Join Channel", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTelegramDialog = false }) {
                    Text("Close", color = TextSecondary)
                }
            },
            containerColor = NavySurface
        )
    }
}
