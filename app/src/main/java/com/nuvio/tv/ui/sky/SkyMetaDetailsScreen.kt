package com.nuvio.tv.ui.sky

import android.view.KeyEvent
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.nuvio.tv.domain.model.Meta
import com.nuvio.tv.domain.model.Video
import com.nuvio.tv.domain.model.isSeriesLikeType
import com.nuvio.tv.ui.screens.detail.MetaDetailsEvent
import com.nuvio.tv.ui.screens.detail.MetaDetailsUiState
import java.util.Locale

@Composable
fun SkyMetaDetailsScreen(
    uiState: MetaDetailsUiState,
    onEvent: (MetaDetailsEvent) -> Unit,
    onPlayPrimary: () -> Unit,
    onPlayPrimaryManually: () -> Unit,
    onPlayEpisode: (Video) -> Unit,
    onPlayEpisodeManually: (Video) -> Unit,
    onPlayRandomEpisode: () -> Unit,
    onNavigateToDetail: (String, String, String?) -> Unit
) {
    val navCallbacks = LocalSkyNavigation.current
    val meta = uiState.meta
    var showOptionsDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = showOptionsDialog) {
        showOptionsDialog = false
    }

    if (uiState.isLoading && meta == null) {
        SkyGradientBackground {
            Column(modifier = Modifier.fillMaxSize()) {
                SkyTopHeaderBar(sectionTitle = "LOADING", showClock = true)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .background(SkyColors.PanelBlue)
                            .border(1.5.dp, SkyColors.PanelBlueBorder)
                            .padding(horizontal = 36.dp, vertical = 20.dp)
                    ) {
                        Text(
                            text = "RETRIEVING PROGRAMME INFORMATION...",
                            color = SkyColors.TextWhite,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.8.sp
                        )
                    }
                }
                SkyFooterBar(leftLabel = "TV Guide")
            }
        }
        return
    }

    if (meta == null) {
        SkyGradientBackground {
            Column(modifier = Modifier.fillMaxSize()) {
                SkyTopHeaderBar(sectionTitle = "PROGRAMME INFO", showClock = true)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .background(SkyColors.PanelBlue)
                            .border(1.5.dp, SkyColors.PanelBlueBorder)
                            .padding(horizontal = 36.dp, vertical = 22.dp)
                    ) {
                        Text(
                            text = uiState.error ?: "PROGRAMME INFORMATION UNAVAILABLE",
                            color = SkyColors.TextWhite,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        SkyActionPill(
                            label = "RETRY",
                            onClick = { onEvent(MetaDetailsEvent.OnRetry) }
                        )
                    }
                }
                SkyFooterBar(leftLabel = "TV Guide")
            }
        }
        return
    }

    val isSeries = isSeriesLikeType(meta.apiType) || uiState.seasons.isNotEmpty()
    val sectionLabel = if (isSeries) "SERIES" else "MOVIE"
    val playButtonLabel = remember(uiState.nextToWatch, isSeries) {
        val next = uiState.nextToWatch
        when {
            next?.nextSeason != null && next.nextEpisode != null ->
                if (next.isResume) "RESUME S${next.nextSeason}E${next.nextEpisode}"
                else "NEXT S${next.nextSeason}E${next.nextEpisode}"
            next?.isResume == true -> "RESUME"
            isSeries -> "NEXT S1E1"
            else -> "PLAY"
        }
    }

    var focusedEpisodeIndex by remember(uiState.selectedSeason, uiState.episodesForSeason.size) {
        mutableIntStateOf(0)
    }
    val focusedEpisode = uiState.episodesForSeason.getOrNull(
        focusedEpisodeIndex.coerceIn(0, (uiState.episodesForSeason.size - 1).coerceAtLeast(0))
    )

    val orderedSeasons = remember(uiState.seasons) {
        val regular = uiState.seasons.filter { it > 0 }.sorted()
        val specials = uiState.seasons.filter { it == 0 }
        regular + specials
    }

    fun stepSeason(delta: Int) {
        if (orderedSeasons.size <= 1) return
        val currentIdx = orderedSeasons.indexOf(uiState.selectedSeason).coerceAtLeast(0)
        val nextIdx = (currentIdx + delta + orderedSeasons.size) % orderedSeasons.size
        val nextSeason = orderedSeasons[nextIdx]
        if (nextSeason != uiState.selectedSeason) {
            focusedEpisodeIndex = 0
            onEvent(MetaDetailsEvent.OnSeasonSelected(nextSeason))
        }
    }

    val playFocusRequester = remember(meta.id) { FocusRequester() }
    val activeSeasonTabFocusRequester = remember(meta.id) { FocusRequester() }
    val firstEpisodeFocusRequester = remember(meta.id, uiState.selectedSeason) { FocusRequester() }
    LaunchedEffect(meta.id) {
        runCatching { playFocusRequester.requestFocus() }
    }

    fun triggerMarkWatched() {
        if (isSeries) {
            focusedEpisode?.let { onEvent(MetaDetailsEvent.OnToggleEpisodeWatched(it)) }
        } else {
            onEvent(MetaDetailsEvent.OnToggleMovieWatched)
        }
    }

    SkyGradientBackground(
        modifier = Modifier.onPreviewKeyEvent { event ->
            if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
            when (event.nativeKeyEvent.keyCode) {
                KeyEvent.KEYCODE_PROG_RED -> {
                    onEvent(MetaDetailsEvent.OnTrailerButtonClick)
                    true
                }
                KeyEvent.KEYCODE_PROG_GREEN -> {
                    onEvent(MetaDetailsEvent.OnToggleLibrary)
                    true
                }
                KeyEvent.KEYCODE_PROG_YELLOW -> {
                    triggerMarkWatched()
                    true
                }
                KeyEvent.KEYCODE_PROG_BLUE -> {
                    if (isSeries) onPlayRandomEpisode() else showOptionsDialog = true
                    true
                }
                KeyEvent.KEYCODE_CHANNEL_UP,
                KeyEvent.KEYCODE_PAGE_UP -> {
                    if (isSeries && orderedSeasons.size > 1) {
                        stepSeason(+1)
                    } else {
                        navCallbacks.onOpenLibrary()
                    }
                    true
                }
                KeyEvent.KEYCODE_CHANNEL_DOWN,
                KeyEvent.KEYCODE_PAGE_DOWN -> {
                    if (isSeries && orderedSeasons.size > 1) {
                        stepSeason(-1)
                    } else {
                        navCallbacks.onOpenSearch()
                    }
                    true
                }
                else -> false
            }
        }
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            SkyTopHeaderBar(sectionTitle = sectionLabel, showClock = true)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 36.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Upper synopsis box + 16:9 backdrop thumbnail (exact Sky Detail header)
                SkyDetailTopSynopsisRow(meta = meta)

                // Action pills row: NEXT S1E1 + OPTIONS
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SkyActionPill(
                        label = playButtonLabel,
                        selected = true,
                        onClick = onPlayPrimary,
                        focusRequester = playFocusRequester,
                        modifier = if (isSeries && orderedSeasons.isNotEmpty()) {
                            Modifier.focusProperties { down = activeSeasonTabFocusRequester }
                        } else {
                            Modifier
                        }
                    )
                    SkyActionPill(
                        label = "OPTIONS",
                        onClick = { showOptionsDialog = true },
                        modifier = if (isSeries && orderedSeasons.isNotEmpty()) {
                            Modifier.focusProperties { down = activeSeasonTabFocusRequester }
                        } else {
                            Modifier
                        }
                    )
                    if (isSeries && orderedSeasons.size > 1) {
                        Text(
                            text = "▼ SEASONS  ·  CH+/CH- TO SWITCH",
                            color = LocalRetruvioSkin.current.pageCounterColor.copy(alpha = 0.88f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                    if (uiState.isInLibrary) {
                        Text(
                            text = "★ IN MY LIST",
                            color = LocalRetruvioSkin.current.pageCounterColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(start = 6.dp)
                        )
                    }
                }

                // Lower split Sky blue box (Series seasons+episodes OR Movie details/related)
                if (isSeries && orderedSeasons.isNotEmpty()) {
                    SkySeriesSeasonsAndEpisodesPanel(
                        orderedSeasons = orderedSeasons,
                        selectedSeason = uiState.selectedSeason,
                        episodes = uiState.episodesForSeason,
                        watchedEpisodes = uiState.watchedEpisodes,
                        focusedEpisode = focusedEpisode,
                        playFocusRequester = playFocusRequester,
                        activeSeasonTabFocusRequester = activeSeasonTabFocusRequester,
                        firstEpisodeFocusRequester = firstEpisodeFocusRequester,
                        onSelectSeason = { season ->
                            if (season != uiState.selectedSeason) {
                                focusedEpisodeIndex = 0
                                onEvent(MetaDetailsEvent.OnSeasonSelected(season))
                            }
                        },
                        onFocusEpisode = { idx -> focusedEpisodeIndex = idx },
                        onClickEpisode = onPlayEpisode,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )
                } else {
                    SkyMovieInfoAndRelatedPanel(
                        meta = meta,
                        related = uiState.moreLikeThis,
                        onSelectRelated = { item ->
                            onNavigateToDetail(item.id, item.apiType, item.sourceAddonBaseUrl)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )
                }
            }

            val footerActions = buildList {
                add(SkyFooterAction(SkyColors.RemoteRed, "Trailer"))
                add(
                    SkyFooterAction(
                        SkyColors.RemoteGreen,
                        if (uiState.isInLibrary) "In My List" else "+ My List"
                    )
                )
                add(SkyFooterAction(SkyColors.RemoteYellow, "Mark Watched"))
                if (isSeries) {
                    add(SkyFooterAction(SkyColors.RemoteBlue, "Random Episode"))
                }
            }

            SkyFooterBar(colorActions = footerActions)
        }

        if (showOptionsDialog) {
            SkyDetailOptionsModal(
                isSeries = isSeries,
                isInLibrary = uiState.isInLibrary,
                isWatched = if (isSeries) {
                    focusedEpisode?.let { ep ->
                        ep.season != null && ep.episode != null &&
                            uiState.watchedEpisodes.contains(ep.season to ep.episode)
                    } == true
                } else {
                    uiState.isMovieWatched
                },
                onManualSources = {
                    showOptionsDialog = false
                    if (isSeries && focusedEpisode != null) {
                        onPlayEpisodeManually(focusedEpisode)
                    } else {
                        onPlayPrimaryManually()
                    }
                },
                onTrailer = {
                    showOptionsDialog = false
                    onEvent(MetaDetailsEvent.OnTrailerButtonClick)
                },
                onToggleLibrary = {
                    showOptionsDialog = false
                    onEvent(MetaDetailsEvent.OnToggleLibrary)
                },
                onToggleWatched = {
                    showOptionsDialog = false
                    triggerMarkWatched()
                },
                onRandomEpisode = {
                    showOptionsDialog = false
                    onPlayRandomEpisode()
                },
                onDismiss = { showOptionsDialog = false }
            )
        }
    }
}

@Composable
private fun SkyDetailTopSynopsisRow(meta: Meta) {
    val context = LocalContext.current
    val year = extractSkyYear(meta.releaseInfo ?: meta.released)
    val metaLine = buildList {
        if (year.isNotBlank()) add(year)
        if (meta.imdbRating != null && meta.imdbRating > 0f) {
            add(String.format(Locale.UK, "IMDb %.1f", meta.imdbRating))
        }
        if (!meta.runtime.isNullOrBlank()) add(meta.runtime)
        if (!meta.ageRating.isNullOrBlank()) add(meta.ageRating)
    }.joinToString(" · ")

    val genreLine = buildList {
        add(formatSkyMediaTag(meta.apiType, titleCase = true))
        addAll(meta.genres.take(4))
    }.joinToString(" · ")

    val skin = LocalRetruvioSkin.current
    val panelShape = androidx.compose.foundation.shape.RoundedCornerShape(skin.panelRadius)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(118.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(0.75f)
                .fillMaxHeight()
                .background(skin.panelFill, panelShape)
                .border(1.dp, skin.panelBorder.copy(alpha = 0.8f), panelShape)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = meta.name,
                    color = skin.textPrimary,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (metaLine.isNotBlank()) {
                    Text(
                        text = metaLine,
                        color = skin.accentHighlight,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
                if (genreLine.isNotBlank()) {
                    Text(
                        text = genreLine,
                        color = skin.textMuted,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (!meta.description.isNullOrBlank()) {
                Text(
                    text = meta.description,
                    color = skin.textPrimary.copy(alpha = 0.95f),
                    fontSize = 12.sp,
                    lineHeight = 15.5.sp,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        val thumbUrl = meta.backdropUrl ?: meta.poster
        Box(
            modifier = Modifier
                .weight(0.25f)
                .fillMaxHeight()
                .background(skin.headerTop, panelShape)
                .border(1.dp, skin.panelBorder.copy(alpha = 0.85f), panelShape)
        ) {
            if (!thumbUrl.isNullOrBlank()) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(thumbUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = meta.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
private fun SkySeriesSeasonsAndEpisodesPanel(
    orderedSeasons: List<Int>,
    selectedSeason: Int,
    episodes: List<Video>,
    watchedEpisodes: Set<Pair<Int, Int>>,
    focusedEpisode: Video?,
    playFocusRequester: FocusRequester,
    activeSeasonTabFocusRequester: FocusRequester,
    firstEpisodeFocusRequester: FocusRequester,
    onSelectSeason: (Int) -> Unit,
    onFocusEpisode: (Int) -> Unit,
    onClickEpisode: (Video) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        // Attached classic Sky tab strip: SERIES 1 | SERIES 2 | SPECIALS
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 2.dp)
        ) {
            items(orderedSeasons, key = { it }) { season ->
                val tabLabel = if (season == 0) "SPECIALS" else "SERIES $season"
                val isSelected = season == selectedSeason
                SkySeasonTab(
                    label = tabLabel,
                    selected = isSelected,
                    onFocused = {
                        // Moving Left/Right across season tabs immediately switches seasons!
                        if (!isSelected) onSelectSeason(season)
                    },
                    onClick = {
                        onSelectSeason(season)
                        if (episodes.isNotEmpty()) {
                            runCatching { firstEpisodeFocusRequester.requestFocus() }
                        }
                    },
                    modifier = Modifier
                        .then(
                            if (isSelected) Modifier.focusRequester(activeSeasonTabFocusRequester) else Modifier
                        )
                        .focusProperties {
                            up = playFocusRequester
                            if (episodes.isNotEmpty()) {
                                down = firstEpisodeFocusRequester
                            }
                        }
                )
            }
        }

        // Main split panel
        val panelSkin = LocalRetruvioSkin.current
        val splitShape = androidx.compose.foundation.shape.RoundedCornerShape(panelSkin.panelRadius)
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(panelSkin.panelFill, splitShape)
                .border(1.5.dp, panelSkin.panelBorder.copy(alpha = 0.85f), splitShape)
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Left: scrollable episode rows
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier
                    .weight(0.43f)
                    .fillMaxHeight()
            ) {
                itemsIndexed(
                    items = episodes,
                    key = { idx, ep -> "${ep.id}_$idx" }
                ) { index, episode ->
                    val epNum = episode.episode ?: (index + 1)
                    val isWatched = episode.season != null && episode.episode != null &&
                        watchedEpisodes.contains(episode.season to episode.episode)
                    val epTitle = episode.title.takeIf { it.isNotBlank() } ?: "Episode $epNum"
                    SkyMenuRow(
                        leadingLabel = "$epNum",
                        title = epTitle,
                        isActiveMark = isWatched,
                        onClick = { onClickEpisode(episode) },
                        onFocused = { onFocusEpisode(index) },
                        focusRequester = if (index == 0) firstEpisodeFocusRequester else null,
                        rowHeight = 30.dp,
                        modifier = if (index == 0) {
                            Modifier.focusProperties { up = activeSeasonTabFocusRequester }
                        } else {
                            Modifier
                        }
                    )
                }
            }

            // Right: Selected episode synopsis pane
            Column(
                modifier = Modifier
                    .weight(0.57f)
                    .fillMaxHeight()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (focusedEpisode != null) {
                    val epNum = focusedEpisode.episode ?: 1
                    val epTitle = focusedEpisode.title.takeIf { it.isNotBlank() } ?: "Episode $epNum"
                    Text(
                        text = "$epNum · $epTitle",
                        color = SkyColors.TextWhite,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    val epMeta = buildList {
                        focusedEpisode.runtime?.takeIf { it > 0 }?.let { add("$it min") }
                        focusedEpisode.released?.takeIf { it.isNotBlank() }?.let { add(it.take(10)) }
                        focusedEpisode.rating?.takeIf { it > 0.0 }?.let {
                            add(String.format(Locale.UK, "IMDb %.1f", it))
                        }
                    }.joinToString(" · ")
                    if (epMeta.isNotBlank()) {
                        Text(
                            text = epMeta,
                            color = SkyColors.FocusYellow,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = focusedEpisode.overview?.takeIf { it.isNotBlank() }
                            ?: "Press OK to watch Episode $epNum.",
                        color = SkyColors.TextWhite.copy(alpha = 0.95f),
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        maxLines = 8,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    Text(
                        text = "No episodes available for this series.",
                        color = SkyColors.TextSoft,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun SkySeasonTab(
    label: String,
    selected: Boolean,
    onFocused: () -> Unit = {},
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val skin = LocalRetruvioSkin.current
    val tabShape = androidx.compose.foundation.shape.RoundedCornerShape(skin.tabRadius)
    var focused by remember { mutableStateOf(false) }

    Surface(
        onClick = onClick,
        shape = ClickableSurfaceDefaults.shape(shape = tabShape),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = if (selected) skin.panelFill else skin.headerBottom,
            focusedContainerColor = skin.focusBottom,
            pressedContainerColor = skin.focusBottom,
            contentColor = if (selected) skin.accentHighlight else skin.textPrimary,
            focusedContentColor = skin.focusText,
            pressedContentColor = skin.focusText
        ),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.0f, pressedScale = 1.0f),
        modifier = modifier
            .onFocusChanged { state ->
                focused = state.isFocused
                if (state.isFocused) onFocused()
            }
            .border(
                width = if (focused || selected) 1.5.dp else 1.dp,
                color = when {
                    focused -> skin.focusBorder
                    selected -> skin.accentHighlight
                    else -> skin.panelBorder.copy(alpha = 0.8f)
                },
                shape = tabShape
            )
    ) {
        Text(
            text = label,
            color = when {
                focused -> skin.focusText
                selected -> skin.accentHighlight
                else -> skin.textPrimary
            },
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.6.sp,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun SkyMovieInfoAndRelatedPanel(
    meta: Meta,
    related: List<com.nuvio.tv.domain.model.MetaPreview>,
    onSelectRelated: (com.nuvio.tv.domain.model.MetaPreview) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember(meta.id) { mutableIntStateOf(0) }

    Column(modifier = modifier) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            SkySeasonTab(
                label = "PROGRAMME INFO",
                selected = activeTab == 0,
                onClick = { activeTab = 0 }
            )
            if (related.isNotEmpty()) {
                SkySeasonTab(
                    label = "MORE LIKE THIS",
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 }
                )
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(SkyColors.PanelBlue)
                .border(1.5.dp, SkyColors.PanelBlueBorder.copy(alpha = 0.85f))
                .padding(14.dp)
        ) {
            if (activeTab == 0 || related.isEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (meta.director.isNotEmpty()) {
                        Text(
                            text = "DIRECTOR: ${meta.director.joinToString(", ")}",
                            color = SkyColors.FocusYellow,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (meta.cast.isNotEmpty()) {
                        Text(
                            text = "STARRING: ${meta.cast.take(8).joinToString(", ")}",
                            color = SkyColors.TextSoft,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (!meta.awards.isNullOrBlank()) {
                        Text(
                            text = "AWARDS: ${meta.awards}",
                            color = SkyColors.TextMuted,
                            fontSize = 12.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (!meta.description.isNullOrBlank()) {
                        Text(
                            text = meta.description,
                            color = SkyColors.TextWhite,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            maxLines = 6,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    itemsIndexed(related, key = { idx, item -> "${item.id}_$idx" }) { idx, item ->
                        SkyMenuRow(
                            leadingLabel = "${idx + 1}",
                            title = item.name,
                            trailingCols = listOf(
                                extractSkyYear(item.releaseInfo ?: item.released),
                                formatSkyMediaTag(item.apiType)
                            ),
                            onClick = { onSelectRelated(item) },
                            rowHeight = 32.dp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SkyDetailOptionsModal(
    isSeries: Boolean,
    isInLibrary: Boolean,
    isWatched: Boolean,
    onManualSources: () -> Unit,
    onTrailer: () -> Unit,
    onToggleLibrary: () -> Unit,
    onToggleWatched: () -> Unit,
    onRandomEpisode: () -> Unit,
    onDismiss: () -> Unit
) {
    val firstFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        runCatching { firstFocus.requestFocus() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f)),
        contentAlignment = Alignment.Center
    ) {
        val modalSkin = LocalRetruvioSkin.current
        val modalShape = androidx.compose.foundation.shape.RoundedCornerShape(modalSkin.panelRadius)
        Column(
            modifier = Modifier
                .width(420.dp)
                .background(modalSkin.osdMid, modalShape)
                .border(2.dp, modalSkin.focusBorder, modalShape)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(modalSkin.headerBottom)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "OPTIONS",
                    color = modalSkin.textPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "BACK to close",
                    color = modalSkin.textSoft,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                SkyMenuRow(
                    leadingLabel = "1",
                    title = "CHOOSE STREAM SOURCE",
                    onClick = onManualSources,
                    focusRequester = firstFocus,
                    rowHeight = 34.dp
                )
                SkyMenuRow(
                    leadingLabel = "2",
                    title = "PLAY TRAILER",
                    onClick = onTrailer,
                    rowHeight = 34.dp
                )
                SkyMenuRow(
                    leadingLabel = "3",
                    title = if (isInLibrary) "REMOVE FROM MY LIST" else "ADD TO MY LIST",
                    onClick = onToggleLibrary,
                    rowHeight = 34.dp
                )
                SkyMenuRow(
                    leadingLabel = "4",
                    title = if (isWatched) "MARK AS UNWATCHED" else "MARK AS WATCHED",
                    onClick = onToggleWatched,
                    rowHeight = 34.dp
                )
                if (isSeries) {
                    SkyMenuRow(
                        leadingLabel = "5",
                        title = "PLAY RANDOM EPISODE",
                        onClick = onRandomEpisode,
                        rowHeight = 34.dp
                    )
                }
                SkyMenuRow(
                    leadingLabel = "0",
                    title = "CANCEL",
                    onClick = onDismiss,
                    rowHeight = 34.dp
                )
            }
        }
    }
}
