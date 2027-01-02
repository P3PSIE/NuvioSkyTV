package com.nuvio.tv.ui.sky

import android.view.KeyEvent
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.nuvio.tv.domain.model.CatalogRow
import com.nuvio.tv.domain.model.Collection
import com.nuvio.tv.domain.model.CollectionFolder
import com.nuvio.tv.domain.model.MetaPreview
import com.nuvio.tv.domain.model.isSeriesLikeType
import com.nuvio.tv.ui.screens.home.ContinueWatchingItem
import com.nuvio.tv.ui.screens.home.HomeEvent
import com.nuvio.tv.ui.screens.home.HomeRow
import com.nuvio.tv.ui.screens.home.HomeUiState
import com.nuvio.tv.ui.screens.home.HomeViewModel
import java.util.Locale

internal sealed class SkyMenuEntry(val key: String, val label: String) {
    data object ContinueWatching : SkyMenuEntry("cw", "CONTINUE WATCHING")
    data object Library : SkyMenuEntry("library", "LIBRARY")
    data class CatalogEntry(
        val catalogKey: String,
        val title: String,
        val catalogRow: CatalogRow?,
        val lazyLoadKey: String? = null
    ) : SkyMenuEntry("cat_$catalogKey", title.uppercase())

    data class CollectionEntry(
        val collection: Collection
    ) : SkyMenuEntry("col_${collection.id}", collection.title.uppercase())
}

@Composable
fun SkyHomeScreen(
    viewModel: HomeViewModel,
    uiState: HomeUiState,
    onNavigateToDetail: (String, String, String) -> Unit,
    onContinueWatchingClick: (ContinueWatchingItem) -> Unit,
    onContinueWatchingDetails: (ContinueWatchingItem) -> Unit,
    onNavigateToFolderDetail: (String, String) -> Unit,
    isCatalogItemWatched: (MetaPreview) -> Boolean
) {
    val navCallbacks = LocalSkyNavigation.current

    // Ensure all lazy catalogs populate smoothly in the background for Sky Digital menu
    LaunchedEffect(uiState.installedAddonsCount) {
        viewModel.loadAllPendingLazyCatalogs()
    }

    val menuEntries = remember(uiState.homeRows, uiState.catalogRows, uiState.continueWatchingItems, uiState.continueWatchingEnabled) {
        val loadedByStable = uiState.catalogRows.associateBy { "${it.addonId}_${it.apiType}_${it.catalogId}" }
        buildList {
            if (uiState.continueWatchingEnabled) {
                add(SkyMenuEntry.ContinueWatching)
            }
            add(SkyMenuEntry.Library)

            val seenKeys = HashSet<String>()
            uiState.homeRows.forEach { row ->
                when (row) {
                    is HomeRow.Catalog -> {
                        val key = "${row.row.addonId}_${row.row.apiType}_${row.row.catalogId}"
                        if (seenKeys.add(key)) {
                            val title = formatSkyCatalogTitle(row.row, uiState.catalogTypeSuffixEnabled)
                            add(SkyMenuEntry.CatalogEntry(key, title, row.row))
                        }
                    }
                    is HomeRow.CollectionRow -> {
                        if (seenKeys.add("col_${row.collection.id}")) {
                            add(SkyMenuEntry.CollectionEntry(row.collection))
                        }
                    }
                    is HomeRow.PlaceholderCatalog -> {
                        val key = "${row.addonId}_${row.apiType}_${row.catalogId}"
                        if (seenKeys.add(key)) {
                            val loaded = loadedByStable[key]
                            val title = loaded?.let { formatSkyCatalogTitle(it, uiState.catalogTypeSuffixEnabled) }
                                ?: row.displayTitle.ifBlank { row.catalogName }
                            add(
                                SkyMenuEntry.CatalogEntry(
                                    catalogKey = key,
                                    title = title,
                                    catalogRow = loaded,
                                    lazyLoadKey = row.catalogKey
                                )
                            )
                        }
                    }
                }
            }

            if (seenKeys.isEmpty()) {
                uiState.catalogRows.forEach { row ->
                    val key = "${row.addonId}_${row.apiType}_${row.catalogId}"
                    if (seenKeys.add(key)) {
                        val title = formatSkyCatalogTitle(row, uiState.catalogTypeSuffixEnabled)
                        add(SkyMenuEntry.CatalogEntry(key, title, row))
                    }
                }
            }
        }
    }

    var activeSectionKey by rememberSaveable { mutableStateOf<String?>(null) }
    var currentPage by rememberSaveable { mutableIntStateOf(0) }
    var lastMenuFocusIndex by rememberSaveable { mutableIntStateOf(0) }

    val activeEntry = remember(activeSectionKey, menuEntries) {
        activeSectionKey?.let { key -> menuEntries.firstOrNull { it.key == key } }
    }

    BackHandler(enabled = activeEntry != null) {
        activeSectionKey = null
    }

    SkyGradientBackground(
        modifier = Modifier.onPreviewKeyEvent { event ->
            if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
            when (event.nativeKeyEvent.keyCode) {
                KeyEvent.KEYCODE_CHANNEL_UP,
                KeyEvent.KEYCODE_PAGE_UP -> {
                    navCallbacks.onOpenLibrary()
                    true
                }
                KeyEvent.KEYCODE_CHANNEL_DOWN,
                KeyEvent.KEYCODE_PAGE_DOWN -> {
                    navCallbacks.onOpenSearch()
                    true
                }
                else -> false
            }
        }
    ) {
        if (activeEntry == null) {
            val onPickEntry: (SkyMenuEntry) -> Unit = { entry ->
                when (entry) {
                    is SkyMenuEntry.Library -> navCallbacks.onOpenLibrary()
                    else -> activeSectionKey = entry.key
                }
            }
            when (LocalRetruvioSkin.current.skin) {
                RetruvioBoxSkin.SKY_DIGITAL_90S -> SkyHomeNumberedMenu(
                    entries = menuEntries,
                    currentPage = currentPage,
                    lastFocusIndex = lastMenuFocusIndex,
                    onPageChange = { newPage ->
                        currentPage = newPage
                        lastMenuFocusIndex = 0
                    },
                    onFocusIndexChange = { lastMenuFocusIndex = it },
                    onSelectEntry = onPickEntry
                )
                RetruvioBoxSkin.SKY_PLUS_HD_2010S -> SkyPlusHdDarwinHome(
                    entries = menuEntries,
                    continueWatchingItems = uiState.continueWatchingItems,
                    onSelectEntry = onPickEntry
                )
                RetruvioBoxSkin.SKY_GLASS -> SkyGlassHome(
                    entries = menuEntries,
                    continueWatchingItems = uiState.continueWatchingItems,
                    onSelectEntry = onPickEntry,
                    onNavigateToDetail = onNavigateToDetail
                )
                RetruvioBoxSkin.VIRGIN_MEDIA -> VirginTivoHome(
                    entries = menuEntries,
                    continueWatchingItems = uiState.continueWatchingItems,
                    onSelectEntry = onPickEntry,
                    onNavigateToDetail = onNavigateToDetail
                )
                RetruvioBoxSkin.FREEVIEW_PLAY -> FreeviewPlayHome(
                    entries = menuEntries,
                    continueWatchingItems = uiState.continueWatchingItems,
                    onSelectEntry = onPickEntry
                )
                RetruvioBoxSkin.FREESAT -> FreesatSatelliteHome(
                    entries = menuEntries,
                    continueWatchingItems = uiState.continueWatchingItems,
                    onSelectEntry = onPickEntry,
                    onNavigateToDetail = onNavigateToDetail
                )
            }
        } else {
            when (activeEntry) {
                is SkyMenuEntry.ContinueWatching -> SkyContinueWatchingGuide(
                    items = uiState.continueWatchingItems,
                    onOpenItem = onContinueWatchingClick,
                    onOpenDetails = onContinueWatchingDetails
                )
                is SkyMenuEntry.CatalogEntry -> {
                    LaunchedEffect(activeEntry.catalogKey, activeEntry.lazyLoadKey, activeEntry.catalogRow == null) {
                        if (activeEntry.catalogRow == null) {
                            activeEntry.lazyLoadKey?.let { viewModel.requestLazyCatalogLoad(it) }
                            viewModel.loadAllPendingLazyCatalogs()
                        }
                    }
                    SkyCatalogListGuide(
                        title = activeEntry.title,
                        catalogRow = activeEntry.catalogRow,
                        isCatalogItemWatched = isCatalogItemWatched,
                        onLoadMore = {
                            activeEntry.catalogRow?.let { row ->
                                viewModel.onEvent(
                                    HomeEvent.OnLoadMoreCatalog(
                                        catalogId = row.catalogId,
                                        addonId = row.addonId,
                                        type = row.apiType
                                    )
                                )
                            }
                        },
                        onSelectItem = { item ->
                            val baseUrl = activeEntry.catalogRow?.addonBaseUrl ?: item.sourceAddonBaseUrl.orEmpty()
                            onNavigateToDetail(item.id, item.apiType, baseUrl)
                        }
                    )
                }
                is SkyMenuEntry.CollectionEntry -> SkyCollectionFoldersGuide(
                    collection = activeEntry.collection,
                    onOpenFolder = { folder ->
                        onNavigateToFolderDetail(activeEntry.collection.id, folder.id)
                    }
                )
                is SkyMenuEntry.Library -> Unit
            }
        }
    }
}

private fun formatSkyCatalogTitle(row: CatalogRow, includeTypeSuffix: Boolean): String {
    val name = row.catalogName.trim().ifBlank { row.catalogId }
    if (!includeTypeSuffix) return name
    val typeLabel = when {
        row.apiType.equals("movie", ignoreCase = true) -> "MOVIE"
        isSeriesLikeType(row.apiType) -> "SERIES"
        else -> row.apiType.uppercase()
    }
    return if (name.contains(typeLabel, ignoreCase = true)) {
        name
    } else {
        "$name - $typeLabel"
    }
}

@Composable
private fun SkyHomeNumberedMenu(
    entries: List<SkyMenuEntry>,
    currentPage: Int,
    lastFocusIndex: Int,
    onPageChange: (Int) -> Unit,
    onFocusIndexChange: (Int) -> Unit,
    onSelectEntry: (SkyMenuEntry) -> Unit
) {
    val pageSize = 9
    val totalPages = ((entries.size - 1).coerceAtLeast(0) / pageSize) + 1
    val safePage = currentPage.coerceIn(0, (totalPages - 1).coerceAtLeast(0))
    val pageStart = safePage * pageSize
    val pageItems = entries.drop(pageStart).take(pageSize)
    val hasMorePages = totalPages > 1

    val rowFocusRequesters = remember(safePage, pageItems.size, hasMorePages) {
        List(pageItems.size + if (hasMorePages) 1 else 0) { FocusRequester() }
    }

    LaunchedEffect(safePage, pageItems.size) {
        val targetIdx = lastFocusIndex.coerceIn(0, (rowFocusRequesters.size - 1).coerceAtLeast(0))
        rowFocusRequesters.getOrNull(targetIdx)?.let { req ->
            runCatching { req.requestFocus() }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                val digit = when (event.nativeKeyEvent.keyCode) {
                    KeyEvent.KEYCODE_1, KeyEvent.KEYCODE_NUMPAD_1 -> 1
                    KeyEvent.KEYCODE_2, KeyEvent.KEYCODE_NUMPAD_2 -> 2
                    KeyEvent.KEYCODE_3, KeyEvent.KEYCODE_NUMPAD_3 -> 3
                    KeyEvent.KEYCODE_4, KeyEvent.KEYCODE_NUMPAD_4 -> 4
                    KeyEvent.KEYCODE_5, KeyEvent.KEYCODE_NUMPAD_5 -> 5
                    KeyEvent.KEYCODE_6, KeyEvent.KEYCODE_NUMPAD_6 -> 6
                    KeyEvent.KEYCODE_7, KeyEvent.KEYCODE_NUMPAD_7 -> 7
                    KeyEvent.KEYCODE_8, KeyEvent.KEYCODE_NUMPAD_8 -> 8
                    KeyEvent.KEYCODE_9, KeyEvent.KEYCODE_NUMPAD_9 -> 9
                    KeyEvent.KEYCODE_0, KeyEvent.KEYCODE_NUMPAD_0 -> 0
                    else -> null
                } ?: return@onPreviewKeyEvent false

                if (digit == 0 && hasMorePages) {
                    onPageChange((safePage + 1) % totalPages)
                    true
                } else if (digit in 1..pageItems.size) {
                    onSelectEntry(pageItems[digit - 1])
                    true
                } else {
                    false
                }
            }
    ) {
        SkyTopHeaderBar(activeTab = SkyTab.WATCH)

        val retroAdsEnabled = LocalRetruvioRetroAdsEnabled.current
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            if (retroAdsEnabled) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 44.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(26.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(0.58f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 2.dp),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Text(
                                text = "${safePage + 1} of $totalPages",
                                color = LocalRetruvioSkin.current.pageCounterColor,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        pageItems.forEachIndexed { idx, entry ->
                            SkyMenuRow(
                                leadingLabel = "${idx + 1}",
                                title = entry.label,
                                onClick = { onSelectEntry(entry) },
                                onFocused = { onFocusIndexChange(idx) },
                                focusRequester = rowFocusRequesters.getOrNull(idx),
                                rowHeight = 35.dp
                            )
                        }

                        if (hasMorePages) {
                            val moreLabel = if (safePage + 1 < totalPages) "MORE..." else "BACK TO PAGE 1..."
                            SkyMenuRow(
                                leadingLabel = "0",
                                title = moreLabel,
                                onClick = { onPageChange((safePage + 1) % totalPages) },
                                onFocused = { onFocusIndexChange(pageItems.size) },
                                focusRequester = rowFocusRequesters.lastOrNull(),
                                rowHeight = 35.dp
                            )
                        }
                    }

                    SkyRetroAdMonitorCard(
                        modifier = Modifier.weight(0.42f)
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth(0.56f)
                        .padding(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 2.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            text = "${safePage + 1} of $totalPages",
                            color = LocalRetruvioSkin.current.pageCounterColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    pageItems.forEachIndexed { idx, entry ->
                        SkyMenuRow(
                            leadingLabel = "${idx + 1}",
                            title = entry.label,
                            onClick = { onSelectEntry(entry) },
                            onFocused = { onFocusIndexChange(idx) },
                            focusRequester = rowFocusRequesters.getOrNull(idx),
                            rowHeight = 35.dp
                        )
                    }

                    if (hasMorePages) {
                        val moreLabel = if (safePage + 1 < totalPages) "MORE..." else "BACK TO PAGE 1..."
                        SkyMenuRow(
                            leadingLabel = "0",
                            title = moreLabel,
                            onClick = { onPageChange((safePage + 1) % totalPages) },
                            onFocused = { onFocusIndexChange(pageItems.size) },
                            focusRequester = rowFocusRequesters.lastOrNull(),
                            rowHeight = 35.dp
                        )
                    }
                }
            }
        }

        SkyFooterBar(
            leftLabel = "TV Guide",
            showDirectNumberHint = true
        )
    }
}

@Composable
private fun SkyCatalogListGuide(
    title: String,
    catalogRow: CatalogRow?,
    isCatalogItemWatched: (MetaPreview) -> Boolean,
    onLoadMore: () -> Unit,
    onSelectItem: (MetaPreview) -> Unit
) {
    val items = catalogRow?.items.orEmpty()
    val rowKey = catalogRow?.catalogId ?: title
    var focusedIndex by remember(rowKey) { mutableIntStateOf(0) }
    val safeIndex = focusedIndex.coerceIn(0, (items.size - 1).coerceAtLeast(0))
    val focusedItem = items.getOrNull(safeIndex)
    val listState = rememberLazyListState()
    val firstFocusRequester = remember(rowKey) { FocusRequester() }

    LaunchedEffect(rowKey, items.isNotEmpty()) {
        if (items.isNotEmpty()) {
            runCatching { firstFocusRequester.requestFocus() }
        }
    }

    LaunchedEffect(safeIndex, items.size) {
        if (catalogRow != null && items.isNotEmpty() && safeIndex >= items.size - 6 && catalogRow.hasMore && !catalogRow.isLoading) {
            onLoadMore()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SkyTopHeaderBar(sectionTitle = title, showClock = true)

        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 36.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Left column: Sky tabular list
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
                        text = if (items.isEmpty()) "0 of 0" else "${safeIndex + 1} of ${items.size}",
                        color = LocalRetruvioSkin.current.pageCounterColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (items.isEmpty()) {
                    val skin = LocalRetruvioSkin.current
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(skin.panelFill)
                            .border(1.dp, skin.panelBorder),
                        contentAlignment = Alignment.Center
                    ) {
                        if (catalogRow == null || catalogRow.isLoading) {
                            SkyLoadingBox(label = "SEARCHING FOR LISTINGS...")
                        } else {
                            Text(
                                text = "NO TITLES AVAILABLE",
                                color = skin.textPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        itemsIndexed(
                            items = items,
                            key = { idx, item -> "${item.apiType}_${item.id}_$idx" }
                        ) { index, item ->
                            val year = extractSkyYear(item.releaseInfo ?: item.released)
                            val typeTag = formatSkyMediaTag(item.apiType)
                            SkyMenuRow(
                                title = item.name,
                                trailingCols = listOf(year, typeTag),
                                isActiveMark = isCatalogItemWatched(item),
                                onClick = { onSelectItem(item) },
                                onFocused = { focusedIndex = index },
                                focusRequester = if (index == 0) firstFocusRequester else null,
                                rowHeight = 33.dp
                            )
                        }
                    }
                }
            }

            // Right column: Deep royal-blue preview info card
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

        SkyFooterBar(leftLabel = "TV Guide")
    }
}

@Composable
private fun SkyContinueWatchingGuide(
    items: List<ContinueWatchingItem>,
    onOpenItem: (ContinueWatchingItem) -> Unit,
    onOpenDetails: (ContinueWatchingItem) -> Unit
) {
    var focusedIndex by remember { mutableIntStateOf(0) }
    val safeIndex = focusedIndex.coerceIn(0, (items.size - 1).coerceAtLeast(0))
    val focusedItem = items.getOrNull(safeIndex)
    val firstFocusRequester = remember { FocusRequester() }

    LaunchedEffect(items.isNotEmpty()) {
        if (items.isNotEmpty()) {
            runCatching { firstFocusRequester.requestFocus() }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SkyTopHeaderBar(sectionTitle = "CONTINUE WATCHING", showClock = true)

        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 36.dp, vertical = 14.dp),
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
                        text = if (items.isEmpty()) "0 of 0" else "${safeIndex + 1} of ${items.size}",
                        color = SkyColors.FocusTextNavy,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (items.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(SkyColors.PanelBlue)
                            .border(1.dp, SkyColors.PanelBlueBorder),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "NOTHING IN CONTINUE WATCHING",
                            color = SkyColors.TextWhite,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        itemsIndexed(items) { index, item ->
                            val (rowTitle, epBadge, typeTag) = when (item) {
                                is ContinueWatchingItem.InProgress -> {
                                    val ep = if (item.progress.season != null && item.progress.episode != null) {
                                        "S${item.progress.season}E${item.progress.episode}"
                                    } else {
                                        "${(item.progress.progressPercentage * 100).toInt()}%"
                                    }
                                    Triple(item.progress.name, ep, formatSkyMediaTag(item.progress.contentType))
                                }
                                is ContinueWatchingItem.NextUp -> {
                                    Triple(
                                        item.info.name,
                                        "S${item.info.season}E${item.info.episode}",
                                        formatSkyMediaTag(item.info.contentType)
                                    )
                                }
                            }
                            SkyMenuRow(
                                title = rowTitle,
                                trailingCols = listOf(epBadge, typeTag),
                                onClick = { onOpenItem(item) },
                                onFocused = { focusedIndex = index },
                                focusRequester = if (index == 0) firstFocusRequester else null,
                                rowHeight = 33.dp
                            )
                        }
                    }
                }
            }

            val previewTitle = when (focusedItem) {
                is ContinueWatchingItem.InProgress -> focusedItem.progress.name
                is ContinueWatchingItem.NextUp -> focusedItem.info.name
                null -> ""
            }
            val previewSubtitle = when (focusedItem) {
                is ContinueWatchingItem.InProgress -> focusedItem.progress.episodeTitle ?: focusedItem.releaseInfo.orEmpty()
                is ContinueWatchingItem.NextUp -> focusedItem.info.episodeTitle ?: focusedItem.info.releaseInfo.orEmpty()
                null -> ""
            }
            val previewDesc = when (focusedItem) {
                is ContinueWatchingItem.InProgress -> focusedItem.episodeDescription.orEmpty()
                is ContinueWatchingItem.NextUp -> focusedItem.info.episodeDescription.orEmpty()
                null -> ""
            }
            val previewPoster = when (focusedItem) {
                is ContinueWatchingItem.InProgress -> focusedItem.progress.poster
                is ContinueWatchingItem.NextUp -> focusedItem.info.poster
                null -> null
            }
            val previewGenres = when (focusedItem) {
                is ContinueWatchingItem.InProgress -> focusedItem.genres
                is ContinueWatchingItem.NextUp -> focusedItem.info.genres
                null -> emptyList()
            }
            val previewType = when (focusedItem) {
                is ContinueWatchingItem.InProgress -> formatSkyMediaTag(focusedItem.progress.contentType, titleCase = true)
                is ContinueWatchingItem.NextUp -> formatSkyMediaTag(focusedItem.info.contentType, titleCase = true)
                null -> ""
            }

            SkyPreviewInfoPanel(
                title = previewTitle,
                year = previewSubtitle,
                rating = (focusedItem as? ContinueWatchingItem.NextUp)?.info?.imdbRating
                    ?: (focusedItem as? ContinueWatchingItem.InProgress)?.episodeImdbRating,
                typeLabel = previewType,
                genres = previewGenres,
                description = previewDesc.ifBlank { "Press OK to resume playback." },
                posterUrl = previewPoster,
                modifier = Modifier
                    .weight(0.40f)
                    .fillMaxHeight()
                    .padding(top = 20.dp)
            )
        }

        SkyFooterBar(
            leftLabel = "TV Guide",
            colorActions = listOf(
                SkyFooterAction(SkyColors.RemoteBlue, "Details") {
                    focusedItem?.let(onOpenDetails)
                }
            )
        )
    }
}

@Composable
private fun SkyCollectionFoldersGuide(
    collection: Collection,
    onOpenFolder: (CollectionFolder) -> Unit
) {
    val folders = collection.folders
    var focusedIndex by remember(collection.id) { mutableIntStateOf(0) }
    val safeIndex = focusedIndex.coerceIn(0, (folders.size - 1).coerceAtLeast(0))
    val focusedFolder = folders.getOrNull(safeIndex)
    val firstFocusRequester = remember(collection.id) { FocusRequester() }

    LaunchedEffect(collection.id, folders.isNotEmpty()) {
        if (folders.isNotEmpty()) {
            runCatching { firstFocusRequester.requestFocus() }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SkyTopHeaderBar(sectionTitle = collection.title, showClock = true)

        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 36.dp, vertical = 14.dp),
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
                        text = if (folders.isEmpty()) "0 of 0" else "${safeIndex + 1} of ${folders.size}",
                        color = SkyColors.FocusTextNavy,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(folders, key = { idx, f -> "${f.id}_$idx" }) { index, folder ->
                        SkyMenuRow(
                            leadingLabel = "${index + 1}",
                            title = folder.title,
                            trailingCols = listOf("${folder.sources.size}", "FOLDER"),
                            onClick = { onOpenFolder(folder) },
                            onFocused = { focusedIndex = index },
                            focusRequester = if (index == 0) firstFocusRequester else null,
                            rowHeight = 35.dp
                        )
                    }
                }
            }

            SkyPreviewInfoPanel(
                title = focusedFolder?.title ?: collection.title,
                year = focusedFolder?.let { "${it.sources.size} catalog sources" }.orEmpty(),
                rating = null,
                typeLabel = "Collection",
                genres = emptyList(),
                description = "Select to browse titles in ${focusedFolder?.title ?: collection.title}.",
                posterUrl = focusedFolder?.coverImageUrl,
                modifier = Modifier
                    .weight(0.40f)
                    .fillMaxHeight()
                    .padding(top = 20.dp)
            )
        }

        SkyFooterBar(leftLabel = "TV Guide")
    }
}

@Composable
fun SkyPreviewInfoPanel(
    title: String,
    year: String,
    rating: Float?,
    typeLabel: String,
    genres: List<String>,
    description: String,
    posterUrl: String?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val skin = LocalRetruvioSkin.current
    val shape = androidx.compose.foundation.shape.RoundedCornerShape(skin.panelRadius)

    Column(
        modifier = modifier
            .background(skin.panelFill, shape)
            .border(1.5.dp, skin.panelBorder.copy(alpha = 0.85f), shape)
            .padding(14.dp)
    ) {
        if (!posterUrl.isNullOrBlank()) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(posterUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(114.dp)
                    .height(166.dp)
                    .background(skin.headerTop)
                    .border(1.dp, skin.panelBorder)
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        Text(
            text = title.ifBlank { "Select a title" },
            color = skin.textPrimary,
            fontSize = 17.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        val metaLine = buildList {
            if (year.isNotBlank()) add(year)
            if (rating != null && rating > 0f) add(String.format(Locale.UK, "IMDb %.1f", rating))
        }.joinToString(" · ")

        if (metaLine.isNotBlank()) {
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = metaLine,
                color = skin.accentHighlight,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        val genreLine = buildList {
            if (typeLabel.isNotBlank()) add(typeLabel)
            addAll(genres.take(3))
        }.joinToString(" · ")

        if (genreLine.isNotBlank()) {
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = genreLine,
                color = skin.textSoft,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (description.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = description,
                color = skin.textPrimary.copy(alpha = 0.94f),
                fontSize = 12.5.sp,
                lineHeight = 17.sp,
                maxLines = 7,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

fun extractSkyYear(raw: String?): String {
    if (raw.isNullOrBlank()) return ""
    val match = Regex("(19|20)\\d{2}").find(raw)
    return match?.value ?: raw.take(4)
}

fun formatSkyMediaTag(apiType: String, titleCase: Boolean = false): String {
    return when {
        isSeriesLikeType(apiType) -> if (titleCase) "TV Show" else "TV SHOW"
        apiType.equals("movie", ignoreCase = true) -> if (titleCase) "Movie" else "MOVIE"
        else -> if (titleCase) apiType.replaceFirstChar { it.uppercase() } else apiType.uppercase()
    }
}
