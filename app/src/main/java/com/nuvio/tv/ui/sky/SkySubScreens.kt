package com.nuvio.tv.ui.sky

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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.nuvio.tv.domain.model.LibraryEntry
import com.nuvio.tv.domain.model.MetaPreview
import com.nuvio.tv.domain.model.isSeriesLikeType
import com.nuvio.tv.ui.screens.calendar.CalendarUiState
import com.nuvio.tv.ui.screens.collection.FolderDetailUiState
import com.nuvio.tv.ui.screens.home.NextUpInfo
import com.nuvio.tv.ui.screens.library.LibraryUiState
import com.nuvio.tv.ui.screens.search.SearchEvent
import com.nuvio.tv.ui.screens.search.SearchUiState
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * 100% Sky Digital Saved Library screen (2-column EPG guide + filter tabs).
 */
@Composable
fun SkyLibraryScreen(
    uiState: LibraryUiState,
    onNavigateToDetail: (String, String, String?) -> Unit
) {
    var selectedFilter by remember { mutableStateOf("ALL") }
    val allEntries: List<LibraryEntry> = remember(uiState.visibleItems, uiState.allItems) {
        uiState.visibleItems.ifEmpty { uiState.allItems }
    }
    val filteredEntries = remember(allEntries, selectedFilter) {
        when (selectedFilter) {
            "MOVIES" -> allEntries.filter { it.type.equals("movie", ignoreCase = true) }
            "SERIES" -> allEntries.filter { isSeriesLikeType(it.type) }
            else -> allEntries
        }
    }

    var focusedIndex by remember(selectedFilter, filteredEntries.size) { mutableIntStateOf(0) }
    val safeIdx = focusedIndex.coerceIn(0, (filteredEntries.size - 1).coerceAtLeast(0))
    val focusedItem = filteredEntries.getOrNull(safeIdx)
    val firstFocus = remember(selectedFilter) { FocusRequester() }

    LaunchedEffect(selectedFilter, filteredEntries.isNotEmpty()) {
        if (filteredEntries.isNotEmpty()) {
            runCatching { firstFocus.requestFocus() }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 36.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf("ALL", "MOVIES", "SERIES").forEach { filter ->
                SkyActionPill(
                    label = filter,
                    selected = selectedFilter == filter,
                    onClick = { selectedFilter = filter }
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = if (filteredEntries.isEmpty()) "0 of 0" else "${safeIdx + 1} of ${filteredEntries.size}",
                color = LocalRetruvioSkin.current.pageCounterColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(0.60f)
                    .fillMaxHeight()
            ) {
                if (uiState.isLoading && filteredEntries.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(LocalRetruvioSkin.current.panelFill)
                            .border(1.5.dp, LocalRetruvioSkin.current.panelBorder),
                        contentAlignment = Alignment.Center
                    ) {
                        SkyLoadingBox(label = "LOADING SAVED LIBRARY...")
                    }
                } else if (filteredEntries.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(LocalRetruvioSkin.current.panelFill)
                            .border(1.5.dp, LocalRetruvioSkin.current.panelBorder),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "NO SAVED TITLES YET",
                            color = SkyColors.TextWhite,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        itemsIndexed(
                            items = filteredEntries,
                            key = { idx, item -> "${item.type}_${item.id}_$idx" }
                        ) { index, item ->
                            SkyMenuRow(
                                title = item.name,
                                trailingCols = listOf(
                                    extractSkyYear(item.releaseInfo),
                                    formatSkyMediaTag(item.type)
                                ),
                                onClick = {
                                    onNavigateToDetail(item.id, item.type, item.addonBaseUrl)
                                },
                                onFocused = { focusedIndex = index },
                                focusRequester = if (index == 0) firstFocus else null,
                                rowHeight = 33.dp
                            )
                        }
                    }
                }
            }

            SkyPreviewInfoPanel(
                title = focusedItem?.name.orEmpty(),
                year = extractSkyYear(focusedItem?.releaseInfo),
                rating = focusedItem?.imdbRating,
                typeLabel = focusedItem?.let { formatSkyMediaTag(it.type, titleCase = true) }.orEmpty(),
                genres = focusedItem?.genres.orEmpty(),
                description = focusedItem?.description.orEmpty(),
                posterUrl = focusedItem?.poster,
                modifier = Modifier
                    .weight(0.40f)
                    .fillMaxHeight()
            )
        }
    }
}

/**
 * 100% Sky Digital Search screen (Sky blue search box + 2-column Sky results guide).
 */
@Composable
fun SkySearchScreen(
    uiState: SearchUiState,
    onEvent: (SearchEvent) -> Unit,
    onNavigateToDetail: (String, String, String) -> Unit
) {
    val flatResults: List<Pair<MetaPreview, String>> = remember(uiState.catalogRows, uiState.discoverResults, uiState.submittedQuery) {
        val searchItems = uiState.catalogRows.flatMap { row ->
            row.items.map { item -> item to row.addonBaseUrl }
        }.distinctBy { "${it.first.apiType}:${it.first.id}" }
        if (searchItems.isNotEmpty() || uiState.submittedQuery.isNotBlank()) {
            searchItems
        } else {
            uiState.discoverResults.map { item -> item to (item.sourceAddonBaseUrl.orEmpty()) }
        }
    }

    var focusedIndex by remember(flatResults.size, uiState.submittedQuery) { mutableIntStateOf(0) }
    val safeIdx = focusedIndex.coerceIn(0, (flatResults.size - 1).coerceAtLeast(0))
    val focusedPair = flatResults.getOrNull(safeIdx)
    var inputFocused by remember { mutableStateOf(false) }
    val inputFocusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        runCatching { inputFocusRequester.requestFocus() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 36.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Search bar row
        val skin = LocalRetruvioSkin.current
        val searchShape = androidx.compose.foundation.shape.RoundedCornerShape(skin.cornerRadius.coerceAtLeast(2.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .background(if (inputFocused) skin.focusBottom else skin.panelFill, searchShape)
                    .border(
                        width = if (inputFocused) 2.dp else 1.5.dp,
                        color = if (inputFocused) skin.focusBorder else skin.panelBorder,
                        shape = searchShape
                    )
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                BasicTextField(
                    value = uiState.query,
                    onValueChange = { onEvent(SearchEvent.QueryChanged(it)) },
                    singleLine = true,
                    textStyle = TextStyle(
                        color = if (inputFocused) skin.focusText else skin.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    cursorBrush = SolidColor(if (inputFocused) skin.focusText else skin.accentHighlight),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onEvent(SearchEvent.SubmitSearch) }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(inputFocusRequester)
                        .onFocusChanged { inputFocused = it.isFocused },
                    decorationBox = { inner ->
                        if (uiState.query.isEmpty()) {
                            Text(
                                text = "Type title to search Retruvio...",
                                color = if (inputFocused) skin.focusText.copy(alpha = 0.7f) else skin.textMuted,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        inner()
                    }
                )
            }

            SkyActionPill(
                label = "SEARCH",
                selected = true,
                onClick = { onEvent(SearchEvent.SubmitSearch) }
            )

            if (uiState.query.isNotBlank()) {
                SkyActionPill(
                    label = "CLEAR",
                    onClick = { onEvent(SearchEvent.ClearQuery) }
                )
            }
        }

        // Recent searches quick chips
        if (uiState.recentSearches.isNotEmpty() && uiState.submittedQuery.isBlank()) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(uiState.recentSearches.take(8)) { recent ->
                    SkyActionPill(
                        label = recent,
                        onClick = {
                            onEvent(SearchEvent.QueryChanged(recent))
                            onEvent(SearchEvent.SubmitSearch)
                        }
                    )
                }
            }
        }

        // 2-column Sky results guide
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(0.60f)
                    .fillMaxHeight()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = if (flatResults.isEmpty()) "0 of 0" else "${safeIdx + 1} of ${flatResults.size}",
                        color = LocalRetruvioSkin.current.pageCounterColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (uiState.isSearching && flatResults.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(LocalRetruvioSkin.current.panelFill)
                            .border(1.5.dp, LocalRetruvioSkin.current.panelBorder),
                        contentAlignment = Alignment.Center
                    ) {
                        SkyLoadingBox(label = "SEARCHING SKY GUIDE...")
                    }
                } else if (flatResults.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(LocalRetruvioSkin.current.panelFill)
                            .border(1.5.dp, LocalRetruvioSkin.current.panelBorder),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (uiState.submittedQuery.isBlank()) {
                                "ENTER A TITLE ABOVE TO SEARCH"
                            } else {
                                "NO PROGRAMMES FOUND FOR \"${uiState.submittedQuery.uppercase()}\""
                            },
                            color = SkyColors.TextWhite,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        itemsIndexed(
                            items = flatResults,
                            key = { idx, pair -> "${pair.first.apiType}_${pair.first.id}_$idx" }
                        ) { index, (item, addonUrl) ->
                            SkyMenuRow(
                                title = item.name,
                                trailingCols = listOf(
                                    extractSkyYear(item.releaseInfo ?: item.released),
                                    formatSkyMediaTag(item.apiType)
                                ),
                                onClick = { onNavigateToDetail(item.id, item.apiType, addonUrl) },
                                onFocused = { focusedIndex = index },
                                rowHeight = 33.dp
                            )
                        }
                    }
                }
            }

            SkyPreviewInfoPanel(
                title = focusedPair?.first?.name.orEmpty(),
                year = extractSkyYear(focusedPair?.first?.releaseInfo ?: focusedPair?.first?.released),
                rating = focusedPair?.first?.imdbRating,
                typeLabel = focusedPair?.first?.let { formatSkyMediaTag(it.apiType, titleCase = true) }.orEmpty(),
                genres = focusedPair?.first?.genres.orEmpty(),
                description = focusedPair?.first?.description.orEmpty(),
                posterUrl = focusedPair?.first?.poster,
                modifier = Modifier
                    .weight(0.40f)
                    .fillMaxHeight()
                    .padding(top = 20.dp)
            )
        }
    }
}

/**
 * 100% Sky Digital TV Guide (Calendar / Upcoming Episodes schedule).
 */
@Composable
fun SkyTvGuideScreen(
    uiState: CalendarUiState,
    onEpisodeClick: (NextUpInfo) -> Unit
) {
    val dayFmt = remember { DateTimeFormatter.ofPattern("EEE d MMM", Locale.UK) }
    var selectedDayIndex by remember { mutableIntStateOf(0) } // 0 = All Upcoming, 1..N = specific days

    val visibleItems = remember(uiState.days, selectedDayIndex) {
        if (selectedDayIndex == 0) {
            uiState.days.flatMap { day ->
                day.items.map { ep -> day.date to ep.info }
            }
        } else {
            val day = uiState.days.getOrNull(selectedDayIndex - 1)
            day?.items?.map { ep -> day.date to ep.info }.orEmpty()
        }
    }

    var focusedIdx by remember(selectedDayIndex, visibleItems.size) { mutableIntStateOf(0) }
    val safeIdx = focusedIdx.coerceIn(0, (visibleItems.size - 1).coerceAtLeast(0))
    val focusedPair = visibleItems.getOrNull(safeIdx)
    val firstFocus = remember(selectedDayIndex) { FocusRequester() }

    LaunchedEffect(selectedDayIndex, visibleItems.isNotEmpty()) {
        if (visibleItems.isNotEmpty()) {
            runCatching { firstFocus.requestFocus() }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 36.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Day filter strip
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            item(key = "all_days") {
                SkyActionPill(
                    label = "ALL LISTINGS",
                    selected = selectedDayIndex == 0,
                    onClick = { selectedDayIndex = 0 }
                )
            }
            itemsIndexed(uiState.days.take(14), key = { _, d -> d.date.toString() }) { idx, day ->
                val label = when (day.date) {
                    uiState.today -> "TODAY"
                    uiState.today.plusDays(1) -> "TOMORROW"
                    else -> day.date.format(dayFmt).uppercase()
                }
                SkyActionPill(
                    label = label,
                    selected = selectedDayIndex == idx + 1,
                    onClick = { selectedDayIndex = idx + 1 }
                )
            }
        }

        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(0.60f)
                    .fillMaxHeight()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = if (visibleItems.isEmpty()) "0 of 0" else "${safeIdx + 1} of ${visibleItems.size}",
                        color = LocalRetruvioSkin.current.pageCounterColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (!uiState.isLoaded && visibleItems.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(LocalRetruvioSkin.current.panelFill)
                            .border(1.5.dp, LocalRetruvioSkin.current.panelBorder),
                        contentAlignment = Alignment.Center
                    ) {
                        SkyLoadingBox(label = "LOADING TV GUIDE...")
                    }
                } else if (visibleItems.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(LocalRetruvioSkin.current.panelFill)
                            .border(1.5.dp, LocalRetruvioSkin.current.panelBorder),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "NO SCHEDULED EPISODES IN TV GUIDE",
                            color = SkyColors.TextWhite,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        itemsIndexed(
                            items = visibleItems,
                            key = { idx, (d, info) -> "${d}_${info.videoId}_$idx" }
                        ) { idx, (date, info) ->
                            val epCode = "S${info.season}E${info.episode}"
                            val dateStr = if (date == uiState.today) "TODAY" else date.format(dayFmt).uppercase()
                            SkyMenuRow(
                                title = info.name,
                                trailingCols = listOf(epCode, dateStr),
                                onClick = { onEpisodeClick(info) },
                                onFocused = { focusedIdx = idx },
                                focusRequester = if (idx == 0) firstFocus else null,
                                rowHeight = 33.dp
                            )
                        }
                    }
                }
            }

            val epInfo = focusedPair?.second
            SkyPreviewInfoPanel(
                title = epInfo?.name.orEmpty(),
                year = epInfo?.let { "S${it.season}E${it.episode} · ${it.episodeTitle.orEmpty()}" }.orEmpty(),
                rating = epInfo?.imdbRating,
                typeLabel = focusedPair?.first?.format(dayFmt).orEmpty(),
                genres = epInfo?.genres.orEmpty(),
                description = epInfo?.episodeDescription?.takeIf { it.isNotBlank() }
                    ?: "Select to open programme details.",
                posterUrl = epInfo?.poster ?: epInfo?.thumbnail,
                modifier = Modifier
                    .weight(0.40f)
                    .fillMaxHeight()
                    .padding(top = 20.dp)
            )
        }
    }
}

/**
 * 100% Sky Digital Collection Folder screen (2-column EPG guide + source tabs).
 */
@Composable
fun SkyFolderDetailScreen(
    uiState: FolderDetailUiState,
    onSelectTab: (Int) -> Unit,
    onNavigateToDetail: (String, String, String) -> Unit
) {
    val activeTab = uiState.tabs.getOrNull(uiState.selectedTabIndex) ?: uiState.tabs.firstOrNull()
    val items = activeTab?.catalogRow?.items.orEmpty()
    val addonBaseUrl = activeTab?.catalogRow?.addonBaseUrl.orEmpty()
    var focusedIndex by remember(uiState.selectedTabIndex, items.size) { mutableIntStateOf(0) }
    val safeIdx = focusedIndex.coerceIn(0, (items.size - 1).coerceAtLeast(0))
    val focusedItem = items.getOrNull(safeIdx)
    val firstFocus = remember(uiState.selectedTabIndex) { FocusRequester() }

    LaunchedEffect(uiState.selectedTabIndex, items.isNotEmpty()) {
        if (items.isNotEmpty()) {
            runCatching { firstFocus.requestFocus() }
        }
    }

    SkyGradientBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            SkyTopHeaderBar(
                sectionTitle = uiState.folder?.title ?: uiState.collectionTitle.ifBlank { "COLLECTION" },
                showClock = true
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 36.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (uiState.tabs.size > 1) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        itemsIndexed(uiState.tabs, key = { idx, t -> "${t.label}_$idx" }) { idx, tab ->
                            SkyActionPill(
                                label = tab.label,
                                selected = idx == uiState.selectedTabIndex,
                                onClick = { onSelectTab(idx) }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(0.60f)
                            .fillMaxHeight()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 4.dp),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Text(
                                text = if (items.isEmpty()) "0 of 0" else "${safeIdx + 1} of ${items.size}",
                                color = LocalRetruvioSkin.current.pageCounterColor,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (activeTab?.isLoading == true && items.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(SkyColors.PanelBlue)
                                    .border(1.5.dp, SkyColors.PanelBlueBorder),
                                contentAlignment = Alignment.Center
                            ) {
                                SkyLoadingBox(label = "LOADING COLLECTION...")
                            }
                        } else if (items.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(SkyColors.PanelBlue)
                                    .border(1.5.dp, SkyColors.PanelBlueBorder),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "NO TITLES IN THIS COLLECTION",
                                    color = SkyColors.TextWhite,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                itemsIndexed(
                                    items = items,
                                    key = { idx, item -> "${item.apiType}_${item.id}_$idx" }
                                ) { idx, item ->
                                    SkyMenuRow(
                                        title = item.name,
                                        trailingCols = listOf(
                                            extractSkyYear(item.releaseInfo ?: item.released),
                                            formatSkyMediaTag(item.apiType)
                                        ),
                                        onClick = {
                                            onNavigateToDetail(
                                                item.id,
                                                item.apiType,
                                                item.sourceAddonBaseUrl ?: addonBaseUrl
                                            )
                                        },
                                        onFocused = { focusedIndex = idx },
                                        focusRequester = if (idx == 0) firstFocus else null,
                                        rowHeight = 33.dp
                                    )
                                }
                            }
                        }
                    }

                    SkyPreviewInfoPanel(
                        title = focusedItem?.name.orEmpty(),
                        year = extractSkyYear(focusedItem?.releaseInfo ?: focusedItem?.released),
                        rating = focusedItem?.imdbRating,
                        typeLabel = focusedItem?.let { formatSkyMediaTag(it.apiType, titleCase = true) }.orEmpty(),
                        genres = focusedItem?.genres.orEmpty(),
                        description = focusedItem?.description.orEmpty(),
                        posterUrl = focusedItem?.poster,
                        modifier = Modifier
                            .weight(0.40f)
                            .fillMaxHeight()
                            .padding(top = 20.dp)
                    )
                }
            }

            SkyFooterBar(leftLabel = "TV Guide")
        }
    }
}
