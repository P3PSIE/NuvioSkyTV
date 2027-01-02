package com.nuvio.tv.ui.sky

import android.view.KeyEvent
import androidx.activity.compose.BackHandler
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.tv.material3.Text
import com.nuvio.tv.LocalRootContentInset
import com.nuvio.tv.domain.model.Stream
import com.nuvio.tv.ui.navigation.NuvioNavHost
import com.nuvio.tv.ui.navigation.Screen
import com.nuvio.tv.ui.screens.stream.StreamScreenUiState

/**
 * Root scaffold used when HomeLayout.SKY_DIGITAL is active.
 * Replaces the stock left Nuvio sidebar with the authentic Sky Digital top navigation bar
 * and drives the ambient Sky EPG music synthesizer safely with app/playback lifecycle.
 */
@Composable
fun SkyDigitalRootScaffold(
    navController: NavHostController,
    startDestination: String,
    currentRoute: String?,
    skyEpgMusicEnabled: Boolean,
    scartArtifactsEnabled: Boolean = true,
    isTrailerPlaying: Boolean,
    onNavigate: (String) -> Unit,
    onExitApp: () -> Unit
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    var isAppResumed by remember { mutableStateOf(true) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> isAppResumed = true
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> {
                    isAppResumed = false
                    SkyEpgMusicPlayer.stop()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            SkyEpgMusicPlayer.stop()
        }
    }

    val isVideoPlayerRoute = currentRoute?.startsWith("player/") == true
    val isPlaybackRoute = isVideoPlayerRoute ||
        currentRoute?.startsWith("stream/") == true
    val showMenuScartOverlay = scartArtifactsEnabled && !isVideoPlayerRoute && !isTrailerPlaying

    LaunchedEffect(skyEpgMusicEnabled, isAppResumed, isPlaybackRoute, isTrailerPlaying) {
        SkyEpgMusicPlayer.setPlaying(
            skyEpgMusicEnabled && isAppResumed && !isPlaybackRoute && !isTrailerPlaying
        )
    }

    fun navigateRoot(route: String) {
        if (currentRoute == route) return
        onNavigate(route)
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val skyNav = remember(navController, currentRoute) {
        SkyNavigationCallbacks(
            onOpenWatch = { navigateRoot(Screen.Home.route) },
            onOpenTvGuide = { navigateRoot(Screen.Calendar.route) },
            onOpenLibrary = { navigateRoot(Screen.Library.route) },
            onOpenSearch = { navigateRoot(Screen.Search.route) },
            onOpenSettings = { navigateRoot(Screen.Settings.route) }
        )
    }

    val activeExternalTab = when (currentRoute) {
        Screen.Calendar.route -> SkyTab.TV_GUIDE
        Screen.Search.route, Screen.Discover.route -> SkyTab.SEARCH
        Screen.Settings.route -> SkyTab.SETTINGS
        else -> null
    }
    val skySubScreenTitle = when {
        currentRoute == Screen.Library.route -> "SAVED LIBRARY"
        currentRoute == Screen.AddonManager.route -> "SETTINGS · ADDONS"
        currentRoute == Screen.CatalogOrder.route -> "SETTINGS · CATALOG ORDER"
        currentRoute == Screen.LayoutSettings.route -> "SETTINGS · LAYOUT"
        currentRoute == Screen.ThemeSettings.route -> "SETTINGS · APPEARANCE"
        currentRoute == Screen.PlaybackSettings.route -> "SETTINGS · PLAYBACK"
        currentRoute == Screen.Tracking.route -> "SETTINGS · TRACKING"
        currentRoute == Screen.TmdbSettings.route -> "SETTINGS · TMDB"
        currentRoute == Screen.Account.route -> "SETTINGS · ACCOUNT"
        currentRoute == Screen.ManageProfiles.route -> "SETTINGS · PROFILES"
        currentRoute == Screen.Collections.route -> "SETTINGS · COLLECTIONS"
        currentRoute == Screen.About.route -> "SETTINGS · ABOUT & UPDATES"
        currentRoute == Screen.Plugins.route -> "SETTINGS · PLUGINS"
        currentRoute?.startsWith("collection_editor") == true -> "SETTINGS · COLLECTION EDITOR"
        currentRoute?.startsWith("auth_") == true || currentRoute?.startsWith("sync_code_") == true -> "NUVIO ACCOUNT SIGN IN"
        else -> null
    }
    val showExternalSkyChrome = activeExternalTab != null || skySubScreenTitle != null
    val isRootExternalTab = activeExternalTab != null || currentRoute == Screen.Library.route

    BackHandler(enabled = currentRoute == Screen.Home.route) {
        onExitApp()
    }
    BackHandler(enabled = isRootExternalTab) {
        navigateRoot(Screen.Home.route)
    }

    val activeBoxSkin = LocalRetruvioSkin.current.skin
    CompositionLocalProvider(
        LocalSkyNavigation provides skyNav,
        LocalRootContentInset provides 0.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onPreviewKeyEvent { keyEvent ->
                    if (!isVideoPlayerRoute && keyEvent.type == KeyEventType.KeyDown) {
                        when (keyEvent.nativeKeyEvent.keyCode) {
                            KeyEvent.KEYCODE_DPAD_UP,
                            KeyEvent.KEYCODE_DPAD_DOWN,
                            KeyEvent.KEYCODE_DPAD_LEFT,
                            KeyEvent.KEYCODE_DPAD_RIGHT -> SkyBoxSfxPlayer.playMoveIfVirgin(activeBoxSkin)
                            KeyEvent.KEYCODE_DPAD_CENTER,
                            KeyEvent.KEYCODE_ENTER,
                            KeyEvent.KEYCODE_NUMPAD_ENTER -> SkyBoxSfxPlayer.playSelectIfVirgin(activeBoxSkin)
                            KeyEvent.KEYCODE_BACK,
                            KeyEvent.KEYCODE_ESCAPE -> SkyBoxSfxPlayer.playBackIfVirgin(activeBoxSkin)
                        }
                    }
                    false
                }
        ) {
            if (showExternalSkyChrome) {
                SkyGradientBackground {
                    Column(modifier = Modifier.fillMaxSize()) {
                        if (skySubScreenTitle != null) {
                            SkyTopHeaderBar(sectionTitle = skySubScreenTitle, showClock = true)
                        } else {
                            SkyTopHeaderBar(activeTab = activeExternalTab)
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            NuvioNavHost(
                                navController = navController,
                                startDestination = startDestination,
                                hideBuiltInHeaders = true,
                                discoverIsRoot = false
                            )
                        }
                        SkyFooterBar(leftLabel = "TV Guide")
                    }
                }
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
                    NuvioNavHost(
                        navController = navController,
                        startDestination = startDestination,
                        hideBuiltInHeaders = true,
                        discoverIsRoot = false
                    )
                }
            }

            if (showMenuScartOverlay) {
                SkyScartAnalogOverlay(modifier = Modifier.fillMaxSize())
            }
        }
    }
}

/**
 * Full-screen Sky Digital manual stream picker for StreamScreen when autoplay isn't active.
 */
@Composable
fun SkyStreamPickerScreen(
    uiState: StreamScreenUiState,
    onSelectStream: (Stream) -> Unit,
    onRetry: () -> Unit
) {
    val streams = uiState.filteredStreams
    var focusedIndex by remember(streams.size) { mutableIntStateOf(0) }
    val safeIdx = focusedIndex.coerceIn(0, (streams.size - 1).coerceAtLeast(0))
    val focusedStream = streams.getOrNull(safeIdx)
    val firstFocus = remember { FocusRequester() }

    LaunchedEffect(streams.isNotEmpty()) {
        if (streams.isNotEmpty()) {
            runCatching { firstFocus.requestFocus() }
        }
    }

    val episodeSubtitle = if (uiState.isEpisode) {
        buildString {
            append("S${uiState.season}E${uiState.episode}")
            uiState.episodeName?.takeIf { it.isNotBlank() }?.let { append(" · $it") }
        }
    } else {
        uiState.year.orEmpty()
    }

    SkyGradientBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            SkyTopHeaderBar(
                sectionTitle = "SELECT SOURCE — ${uiState.title}",
                showClock = true
            )

            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 36.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(0.62f)
                        .fillMaxHeight()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 4.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            text = if (streams.isEmpty()) {
                                if (uiState.isLoading) "Searching addons..." else "0 of 0"
                            } else {
                                "${safeIdx + 1} of ${streams.size}"
                            },
                            color = SkyColors.FocusTextNavy,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (streams.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(SkyColors.PanelBlue)
                                .border(1.5.dp, SkyColors.PanelBlueBorder),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = if (uiState.isLoading) {
                                        "SEARCHING AVAILABLE STREAMS..."
                                    } else {
                                        uiState.error ?: "NO STREAMS FOUND"
                                    },
                                    color = SkyColors.TextWhite,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                if (!uiState.isLoading) {
                                    SkyActionPill(label = "RETRY", onClick = onRetry)
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            itemsIndexed(
                                items = streams,
                                key = { idx, s -> "${s.addonName}_${s.url ?: s.infoHash}_$idx" }
                            ) { index, stream ->
                                val title = (stream.title ?: stream.description ?: stream.name ?: "Stream ${index + 1}")
                                    .replace("\n", " · ")
                                    .trim()
                                val quality = stream.quality?.takeIf { it.isNotBlank() }
                                    ?: stream.name?.take(8).orEmpty()
                                SkyMenuRow(
                                    leadingLabel = "${index + 1}",
                                    title = title,
                                    trailingCols = listOf(quality.take(8), stream.addonName.take(10)),
                                    onClick = { onSelectStream(stream) },
                                    onFocused = { focusedIndex = index },
                                    focusRequester = if (index == 0) firstFocus else null,
                                    rowHeight = 34.dp
                                )
                            }
                        }
                    }
                }

                SkyPreviewInfoPanel(
                    title = uiState.title,
                    year = episodeSubtitle,
                    rating = null,
                    typeLabel = focusedStream?.addonName ?: formatSkyMediaTag(uiState.contentType, titleCase = true),
                    genres = uiState.genres?.split("•", ",")?.map { it.trim() }?.filter { it.isNotBlank() }.orEmpty(),
                    description = focusedStream?.let { s ->
                        listOfNotNull(
                            s.name?.takeIf { it.isNotBlank() },
                            s.title?.takeIf { it.isNotBlank() },
                            s.description?.takeIf { it.isNotBlank() }
                        ).distinct().joinToString("\n\n")
                    } ?: "Select a stream to begin playback.",
                    posterUrl = uiState.poster,
                    modifier = Modifier
                        .weight(0.38f)
                        .fillMaxHeight()
                        .padding(top = 20.dp)
                )
            }

            SkyFooterBar(leftLabel = "Select Source")
        }
    }
}
