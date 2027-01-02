package com.nuvio.tv.ui.sky

import android.view.KeyEvent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.nuvio.tv.domain.model.Stream
import com.nuvio.tv.domain.model.Subtitle
import com.nuvio.tv.domain.model.Video
import com.nuvio.tv.ui.screens.player.PlayerUiState
import com.nuvio.tv.ui.screens.player.PlayerViewModel
import com.nuvio.tv.ui.screens.player.TrackInfo
import java.util.Locale

/**
 * Classic Sky Digital Connecting / Loading Search & Scan Banner (Frame 7).
 */
@Composable
fun SkyLoadingBannerOverlay(
    visible: Boolean,
    backdropUrl: String?,
    title: String?,
    subtitle: String? = null,
    message: String? = null,
    progress: Float? = null,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(180)),
        exit = fadeOut(animationSpec = tween(180)),
        modifier = modifier
    ) {
        val context = LocalContext.current
        val infiniteTransition = rememberInfiniteTransition(label = "skyConnectBar")
        val sweep by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1500, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "skyConnectSweep"
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            if (!backdropUrl.isNullOrBlank()) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(backdropUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.35f))
                )
            }

            // Bottom Set-Top Box Connecting Banner
            val skin = LocalRetruvioSkin.current
            val bannerShape = RoundedCornerShape(skin.panelRadius)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 36.dp, vertical = 24.dp)
                    .clip(bannerShape)
                    .border(2.dp, skin.focusBorder, bannerShape)
            ) {
                // Header bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(skin.headerBrush)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = (title?.takeIf { it.isNotBlank() } ?: "RETRUVIO").uppercase(),
                        color = skin.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Body
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(skin.osdBannerBrush)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = message?.takeIf { it.isNotBlank() } ?: "Connecting...",
                        color = skin.textPrimary,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold
                    )

                    // Horizontal progress bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .background(skin.osdProgressTrack)
                            .border(1.dp, Color.White.copy(alpha = 0.8f))
                    ) {
                        val fillFraction = progress?.coerceIn(0.05f, 1f) ?: (0.2f + 0.65f * sweep)
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(fillFraction)
                                .background(skin.osdProgressFill)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = subtitle.orEmpty(),
                            color = skin.textPrimary,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        SkyKeyBadge(keyLabel = "BACK", description = "Cancel")
                    }
                }
            }
        }
    }
}

/**
 * Classic Sky Digital / Sky+ Search & Scan Player OSD Banner (exact match to screen_5_osd.jpg).
 */
@Composable
fun SkyPlayerOsdBanner(
    uiState: PlayerUiState,
    viewModel: PlayerViewModel,
    playPauseFocusRequester: FocusRequester,
    onPlayPause: () -> Unit,
    onSeekForward: () -> Unit,
    onSeekBackward: () -> Unit,
    onShowSubtitles: () -> Unit,
    onShowAudio: () -> Unit,
    onShowSources: () -> Unit,
    onShowEpisodes: () -> Unit,
    onShowStreamInfo: () -> Unit,
    onResetHideTimer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val timeline by viewModel.playbackTimeline.collectAsState()
    val positionMs = uiState.pendingPreviewSeekPosition ?: timeline.currentPosition
    val durationMs = timeline.duration.coerceAtLeast(1L)
    val progressFraction = (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
    val remainingMs = (durationMs - positionMs).coerceAtLeast(0L)
    val finishTimeStr = remember(remainingMs / 15_000L) {
        formatSkyFinishTime(remainingMs)
    }

    val bannerTitle = remember(uiState.contentName, uiState.title, uiState.currentSeason, uiState.currentEpisode) {
        val base = uiState.contentName?.takeIf { it.isNotBlank() } ?: uiState.title
        if (uiState.currentSeason != null && uiState.currentEpisode != null) {
            "$base · S${uiState.currentSeason}E${uiState.currentEpisode}"
        } else {
            base
        }
    }

    val statusText = when {
        uiState.isBuffering -> "BUFFERING"
        !uiState.isPlaying -> "PAUSED"
        else -> "PLAYING"
    }

    val hasEpisodes = uiState.currentSeason != null || uiState.episodes.isNotEmpty() || uiState.episodesAll.isNotEmpty()
    val firstOsdActionFocusRequester = remember { FocusRequester() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when (event.nativeKeyEvent.keyCode) {
                    KeyEvent.KEYCODE_PROG_RED -> {
                        onShowSubtitles()
                        true
                    }
                    KeyEvent.KEYCODE_PROG_GREEN -> {
                        onShowAudio()
                        true
                    }
                    KeyEvent.KEYCODE_PROG_YELLOW -> {
                        onShowSources()
                        true
                    }
                    KeyEvent.KEYCODE_PROG_BLUE -> {
                        if (hasEpisodes) onShowEpisodes() else onShowStreamInfo()
                        true
                    }
                    else -> false
                }
            }
    ) {
        val skin = LocalRetruvioSkin.current
        val osdShape = RoundedCornerShape(skin.panelRadius)
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 36.dp, vertical = 22.dp)
                .clip(osdShape)
                .border(2.dp, skin.focusBorder, osdShape)
                .background(skin.osdBarDark)
        ) {
            // Left Play/Pause icon square
            var playBtnFocused by remember { mutableStateOf(false) }
            Box(
                modifier = Modifier
                    .width(72.dp)
                    .height(90.dp)
                    .focusRequester(playPauseFocusRequester)
                    .focusProperties {
                        down = firstOsdActionFocusRequester
                    }
                    .onFocusChanged {
                        playBtnFocused = it.isFocused
                        if (it.isFocused) onResetHideTimer()
                    }
                    .clickable(onClick = {
                        onResetHideTimer()
                        onPlayPause()
                    })
                    .onPreviewKeyEvent { event ->
                        if (event.type == KeyEventType.KeyDown) {
                            when (event.nativeKeyEvent.keyCode) {
                                KeyEvent.KEYCODE_DPAD_RIGHT -> {
                                    onResetHideTimer()
                                    onSeekForward()
                                    true
                                }
                                KeyEvent.KEYCODE_DPAD_LEFT -> {
                                    onResetHideTimer()
                                    onSeekBackward()
                                    true
                                }
                                else -> false
                            }
                        } else {
                            false
                        }
                    }
                    .background(if (playBtnFocused) skin.focusBottom else Color.White),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (uiState.isPlaying) "▶" else "❚❚",
                    color = if (playBtnFocused) skin.focusText else skin.headerBottom,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black
                )
            }

            // Right main Search & Scan banner body + bottom 4-colour action bar
            Column(modifier = Modifier.weight(1f)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .background(skin.osdBannerBrush)
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = bannerTitle,
                            color = skin.textPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        val timeLine = if (timeline.isLive) {
                            "LIVE"
                        } else {
                            "${formatSkyDuration(positionMs)} / ${formatSkyDuration(durationMs)} · FINISHES $finishTimeStr"
                        }
                        Text(
                            text = timeLine,
                            color = skin.textSoft,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Text(
                            text = statusText,
                            color = if (!uiState.isPlaying) skin.accentHighlight else skin.textPrimary,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.8.sp
                        )
                    }

                    // Progress track
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .background(skin.osdProgressTrack)
                            .border(1.dp, Color.White.copy(alpha = 0.85f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(if (timeline.isLive) 1f else progressFraction)
                                .background(skin.osdProgressFill)
                        )
                    }
                }

                // Bottom 4-colour action strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(32.dp)
                        .background(skin.osdBarDark)
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SkyOsdColorActionButton(
                        dotColor = SkyColors.RemoteRed,
                        label = "Subtitles",
                        onFocused = onResetHideTimer,
                        onClick = onShowSubtitles,
                        modifier = Modifier
                            .focusRequester(firstOsdActionFocusRequester)
                            .focusProperties { up = playPauseFocusRequester }
                    )
                    SkyOsdColorActionButton(
                        dotColor = SkyColors.RemoteGreen,
                        label = "Audio",
                        onFocused = onResetHideTimer,
                        onClick = onShowAudio,
                        modifier = Modifier.focusProperties { up = playPauseFocusRequester }
                    )
                    SkyOsdColorActionButton(
                        dotColor = SkyColors.RemoteYellow,
                        label = "Sources",
                        onFocused = onResetHideTimer,
                        onClick = onShowSources,
                        modifier = Modifier.focusProperties { up = playPauseFocusRequester }
                    )
                    SkyOsdColorActionButton(
                        dotColor = SkyColors.RemoteBlue,
                        label = if (hasEpisodes) "Episodes" else "Info",
                        onFocused = onResetHideTimer,
                        onClick = if (hasEpisodes) onShowEpisodes else onShowStreamInfo,
                        modifier = Modifier.focusProperties { up = playPauseFocusRequester }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun SkyOsdColorActionButton(
    dotColor: Color,
    label: String,
    onFocused: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val skin = LocalRetruvioSkin.current
    var focused by remember { mutableStateOf(false) }

    Surface(
        onClick = onClick,
        shape = ClickableSurfaceDefaults.shape(shape = RoundedCornerShape(3.dp)),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = Color.Transparent,
            focusedContainerColor = skin.focusBottom,
            pressedContainerColor = skin.focusBottom,
            contentColor = skin.textPrimary,
            focusedContentColor = skin.focusText,
            pressedContentColor = skin.focusText
        ),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.0f, pressedScale = 1.0f),
        modifier = modifier.onFocusChanged {
            focused = it.isFocused
            if (it.isFocused) onFocused()
        }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(dotColor)
                    .border(0.5.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(2.dp))
            )
            Text(
                text = label,
                color = if (focused) skin.focusText else skin.textPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * Classic Sky Digital floating Subtitles modal (exact match to Frame 13).
 */
@Composable
fun SkySubtitleSelectionModal(
    visible: Boolean,
    internalTracks: List<TrackInfo>,
    selectedInternalIndex: Int,
    addonSubtitles: List<Subtitle>,
    selectedAddonSubtitle: Subtitle?,
    isLoadingAddons: Boolean,
    onDisableSubtitles: () -> Unit,
    onSelectInternal: (Int) -> Unit,
    onSelectAddon: (Subtitle) -> Unit,
    onOpenStyle: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(150)),
        exit = fadeOut(tween(150)),
        modifier = modifier
    ) {
        val totalCount = 1 + internalTracks.size + addonSubtitles.size
        var focusedIdx by remember { mutableIntStateOf(0) }
        val firstFocus = remember { FocusRequester() }

        LaunchedEffect(visible) {
            if (visible) {
                runCatching { firstFocus.requestFocus() }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.35f))
                .onPreviewKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown) {
                        when (event.nativeKeyEvent.keyCode) {
                            KeyEvent.KEYCODE_BACK, KeyEvent.KEYCODE_ESCAPE -> {
                                onDismiss()
                                true
                            }
                            KeyEvent.KEYCODE_PROG_BLUE -> {
                                onOpenStyle()
                                true
                            }
                            else -> false
                        }
                    } else {
                        false
                    }
                },
            contentAlignment = Alignment.CenterEnd
        ) {
            Column(
                modifier = Modifier
                    .padding(end = 56.dp)
                    .width(470.dp)
                    .background(LocalRetruvioSkin.current.osdMid)
                    .border(2.dp, LocalRetruvioSkin.current.focusBorder)
            ) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(LocalRetruvioSkin.current.headerBottom)
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SUBTITLES",
                        color = SkyColors.TextWhite,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = "${(focusedIdx + 1).coerceAtMost(totalCount)} of $totalCount",
                        color = SkyColors.TextSoft,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    item(key = "sub_off") {
                        val isOff = selectedInternalIndex < 0 && selectedAddonSubtitle == null
                        SkyMenuRow(
                            leadingLabel = "0",
                            title = "Off",
                            isActiveMark = isOff,
                            onClick = {
                                onDisableSubtitles()
                                onDismiss()
                            },
                            onFocused = { focusedIdx = 0 },
                            focusRequester = firstFocus,
                            rowHeight = 32.dp
                        )
                    }

                    itemsIndexed(internalTracks, key = { idx, t -> "int_${t.index}_$idx" }) { idx, track ->
                        val label = buildString {
                            append(track.name.ifBlank { track.language ?: "Track ${track.index + 1}" })
                            if (track.isForced) append(" (Forced)")
                        }
                        SkyMenuRow(
                            leadingLabel = "${idx + 1}",
                            title = label,
                            trailingCols = listOf("Embedded"),
                            isActiveMark = selectedAddonSubtitle == null && track.index == selectedInternalIndex,
                            onClick = {
                                onSelectInternal(track.index)
                                onDismiss()
                            },
                            onFocused = { focusedIdx = 1 + idx },
                            rowHeight = 32.dp
                        )
                    }

                    itemsIndexed(addonSubtitles, key = { idx, s -> "addon_${s.id}_$idx" }) { idx, sub ->
                        val label = sub.label?.takeIf { it.isNotBlank() } ?: sub.getDisplayLanguage()
                        SkyMenuRow(
                            leadingLabel = "${internalTracks.size + idx + 1}",
                            title = label,
                            trailingCols = listOf(sub.addonName.take(10)),
                            isActiveMark = selectedAddonSubtitle?.id == sub.id,
                            onClick = {
                                onSelectAddon(sub)
                                onDismiss()
                            },
                            onFocused = { focusedIdx = 1 + internalTracks.size + idx },
                            rowHeight = 32.dp
                        )
                    }

                    if (isLoadingAddons) {
                        item(key = "sub_loading") {
                            Text(
                                text = "Searching online subtitles...",
                                color = SkyColors.TextWhite,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                }

                // Footer
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(LocalRetruvioSkin.current.headerBottom)
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    SkyOsdColorActionButton(
                        dotColor = SkyColors.RemoteBlue,
                        label = "Style",
                        onFocused = {},
                        onClick = onOpenStyle
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    SkyKeyBadge(keyLabel = "BACK", description = "Close")
                }
            }
        }
    }
}

/**
 * Classic Sky Digital floating Audio track selection modal.
 */
@Composable
fun SkyAudioSelectionModal(
    visible: Boolean,
    tracks: List<TrackInfo>,
    selectedIndex: Int,
    onSelectTrack: (Int) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(150)),
        exit = fadeOut(tween(150)),
        modifier = modifier
    ) {
        var focusedIdx by remember { mutableIntStateOf(0) }
        val firstFocus = remember { FocusRequester() }

        LaunchedEffect(visible, tracks.isNotEmpty()) {
            if (visible && tracks.isNotEmpty()) {
                runCatching { firstFocus.requestFocus() }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.35f))
                .onPreviewKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown &&
                        (event.nativeKeyEvent.keyCode == KeyEvent.KEYCODE_BACK ||
                            event.nativeKeyEvent.keyCode == KeyEvent.KEYCODE_ESCAPE)
                    ) {
                        onDismiss()
                        true
                    } else {
                        false
                    }
                },
            contentAlignment = Alignment.CenterEnd
        ) {
            Column(
                modifier = Modifier
                    .padding(end = 56.dp)
                    .width(460.dp)
                    .background(LocalRetruvioSkin.current.osdMid)
                    .border(2.dp, LocalRetruvioSkin.current.focusBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(LocalRetruvioSkin.current.headerBottom)
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "AUDIO",
                        color = SkyColors.TextWhite,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = if (tracks.isEmpty()) "0 of 0" else "${focusedIdx + 1} of ${tracks.size}",
                        color = SkyColors.TextSoft,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(230.dp)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    itemsIndexed(tracks, key = { idx, t -> "aud_${t.index}_$idx" }) { idx, track ->
                        val ch = track.channelCount?.let { "${it}ch" }.orEmpty()
                        val codec = track.codec.orEmpty().take(10)
                        SkyMenuRow(
                            leadingLabel = "${idx + 1}",
                            title = track.name.ifBlank { track.language ?: "Audio ${idx + 1}" },
                            trailingCols = listOfNotNull(
                                ch.takeIf { it.isNotBlank() },
                                codec.takeIf { it.isNotBlank() }
                            ),
                            isActiveMark = track.index == selectedIndex,
                            onClick = {
                                onSelectTrack(track.index)
                                onDismiss()
                            },
                            onFocused = { focusedIdx = idx },
                            focusRequester = if (idx == 0) firstFocus else null,
                            rowHeight = 32.dp
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(LocalRetruvioSkin.current.headerBottom)
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    SkyKeyBadge(keyLabel = "BACK", description = "Close")
                }
            }
        }
    }
}

/**
 * Classic Sky Digital floating Stream Sources picker (for in-player Sources button).
 */
@Composable
fun SkyStreamSourcesModal(
    visible: Boolean,
    streams: List<Stream>,
    isLoading: Boolean,
    onSelectStream: (Stream) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(150)),
        exit = fadeOut(tween(150)),
        modifier = modifier
    ) {
        var focusedIdx by remember { mutableIntStateOf(0) }
        val firstFocus = remember { FocusRequester() }

        LaunchedEffect(visible, streams.isNotEmpty()) {
            if (visible && streams.isNotEmpty()) {
                runCatching { firstFocus.requestFocus() }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.4f))
                .onPreviewKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown &&
                        (event.nativeKeyEvent.keyCode == KeyEvent.KEYCODE_BACK ||
                            event.nativeKeyEvent.keyCode == KeyEvent.KEYCODE_ESCAPE)
                    ) {
                        onDismiss()
                        true
                    } else {
                        false
                    }
                },
            contentAlignment = Alignment.CenterEnd
        ) {
            Column(
                modifier = Modifier
                    .padding(end = 44.dp)
                    .width(560.dp)
                    .background(LocalRetruvioSkin.current.osdMid)
                    .border(2.dp, LocalRetruvioSkin.current.focusBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(LocalRetruvioSkin.current.headerBottom)
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SOURCES",
                        color = SkyColors.TextWhite,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = if (streams.isEmpty()) (if (isLoading) "Searching..." else "0 of 0")
                        else "${focusedIdx + 1} of ${streams.size}",
                        color = SkyColors.TextSoft,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(310.dp)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    itemsIndexed(streams, key = { idx, s -> "${s.addonName}_${s.url ?: s.infoHash}_$idx" }) { idx, stream ->
                        val label = (stream.title ?: stream.description ?: stream.name ?: "Stream ${idx + 1}")
                            .replace("\n", " · ")
                            .trim()
                        val quality = stream.quality?.takeIf { it.isNotBlank() } ?: stream.name?.take(8).orEmpty()
                        SkyMenuRow(
                            leadingLabel = "${idx + 1}",
                            title = label,
                            trailingCols = listOf(quality.take(8), stream.addonName.take(10)),
                            onClick = { onSelectStream(stream) },
                            onFocused = { focusedIdx = idx },
                            focusRequester = if (idx == 0) firstFocus else null,
                            rowHeight = 34.dp
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(LocalRetruvioSkin.current.headerBottom)
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    SkyKeyBadge(keyLabel = "BACK", description = "Close")
                }
            }
        }
    }
}

/**
 * Classic Sky Digital floating Episodes picker for in-player Episodes button.
 */
@Composable
fun SkyEpisodesModal(
    visible: Boolean,
    seasons: List<Int>,
    selectedSeason: Int?,
    episodes: List<Video>,
    currentVideoId: String?,
    onSelectSeason: (Int) -> Unit,
    onSelectEpisode: (Video) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(150)),
        exit = fadeOut(tween(150)),
        modifier = modifier
    ) {
        var focusedIdx by remember { mutableIntStateOf(0) }
        val firstFocus = remember { FocusRequester() }

        LaunchedEffect(visible, episodes.isNotEmpty()) {
            if (visible && episodes.isNotEmpty()) {
                runCatching { firstFocus.requestFocus() }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.4f))
                .onPreviewKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown &&
                        (event.nativeKeyEvent.keyCode == KeyEvent.KEYCODE_BACK ||
                            event.nativeKeyEvent.keyCode == KeyEvent.KEYCODE_ESCAPE)
                    ) {
                        onDismiss()
                        true
                    } else {
                        false
                    }
                },
            contentAlignment = Alignment.CenterEnd
        ) {
            Column(
                modifier = Modifier
                    .padding(end = 44.dp)
                    .width(520.dp)
                    .background(LocalRetruvioSkin.current.osdMid)
                    .border(2.dp, LocalRetruvioSkin.current.focusBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(LocalRetruvioSkin.current.headerBottom)
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "EPISODES",
                        color = SkyColors.TextWhite,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = if (episodes.isEmpty()) "0 of 0" else "${focusedIdx + 1} of ${episodes.size}",
                        color = SkyColors.TextSoft,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (seasons.size > 1) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        items(seasons, key = { it }) { season ->
                            SkyActionPill(
                                label = if (season == 0) "SPECIALS" else "S$season",
                                selected = season == selectedSeason,
                                onClick = { onSelectSeason(season) }
                            )
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    itemsIndexed(episodes, key = { idx, ep -> "${ep.id}_$idx" }) { idx, ep ->
                        val num = ep.episode ?: (idx + 1)
                        SkyMenuRow(
                            leadingLabel = "$num",
                            title = ep.title.ifBlank { "Episode $num" },
                            isActiveMark = ep.id == currentVideoId,
                            onClick = { onSelectEpisode(ep) },
                            onFocused = { focusedIdx = idx },
                            focusRequester = if (idx == 0) firstFocus else null,
                            rowHeight = 32.dp
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(LocalRetruvioSkin.current.headerBottom)
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    SkyKeyBadge(keyLabel = "BACK", description = "Close")
                }
            }
        }
    }
}

fun formatSkyDuration(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val h = totalSec / 3600L
    val m = (totalSec % 3600L) / 60L
    val s = totalSec % 60L
    return if (h > 0L) {
        String.format(Locale.UK, "%d:%02d:%02d", h, m, s)
    } else {
        String.format(Locale.UK, "%d:%02d", m, s)
    }
}
