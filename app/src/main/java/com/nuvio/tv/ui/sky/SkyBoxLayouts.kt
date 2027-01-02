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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.nuvio.tv.domain.model.MetaPreview
import com.nuvio.tv.ui.screens.home.ContinueWatchingItem
import java.util.Locale

internal data class BoxShowcaseItem(
    val id: String,
    val type: String,
    val name: String,
    val year: String,
    val rating: Float?,
    val description: String,
    val posterUrl: String?,
    val backdropUrl: String?,
    val addonBaseUrl: String
)

internal fun extractBoxItems(
    entry: SkyMenuEntry,
    continueWatchingItems: List<ContinueWatchingItem>
): List<BoxShowcaseItem> = when (entry) {
    is SkyMenuEntry.ContinueWatching -> continueWatchingItems.map { item ->
        when (item) {
            is ContinueWatchingItem.InProgress -> BoxShowcaseItem(
                id = item.progress.contentId,
                type = item.progress.contentType,
                name = item.progress.name,
                year = if (item.progress.season != null && item.progress.episode != null) {
                    "S${item.progress.season}E${item.progress.episode}"
                } else {
                    "${(item.progress.progressPercentage * 100).toInt()}%"
                },
                rating = item.episodeImdbRating,
                description = item.episodeDescription.orEmpty().ifBlank { "Press OK to resume playback." },
                posterUrl = item.progress.poster,
                backdropUrl = item.progress.backdrop ?: item.progress.poster,
                addonBaseUrl = ""
            )
            is ContinueWatchingItem.NextUp -> BoxShowcaseItem(
                id = item.info.contentId,
                type = item.info.contentType,
                name = item.info.name,
                year = "S${item.info.season}E${item.info.episode}",
                rating = item.info.imdbRating,
                description = item.info.episodeDescription.orEmpty().ifBlank { "Up next to watch." },
                posterUrl = item.info.poster,
                backdropUrl = item.info.backdrop ?: item.info.poster,
                addonBaseUrl = ""
            )
        }
    }
    is SkyMenuEntry.CatalogEntry -> entry.catalogRow?.items.orEmpty().map { item: MetaPreview ->
        BoxShowcaseItem(
            id = item.id,
            type = item.apiType,
            name = item.name,
            year = extractSkyYear(item.releaseInfo ?: item.released),
            rating = item.imdbRating,
            description = item.description.orEmpty(),
            posterUrl = item.poster,
            backdropUrl = item.background ?: item.poster,
            addonBaseUrl = entry.catalogRow?.addonBaseUrl ?: item.sourceAddonBaseUrl.orEmpty()
        )
    }
    is SkyMenuEntry.CollectionEntry -> entry.collection.folders.map { folder ->
        BoxShowcaseItem(
            id = folder.id,
            type = "collection",
            name = folder.title,
            year = "${folder.sources.size} sources",
            rating = null,
            description = "Collection folder in ${entry.collection.title}.",
            posterUrl = folder.coverImageUrl,
            backdropUrl = folder.coverImageUrl,
            addonBaseUrl = ""
        )
    }
    is SkyMenuEntry.Library -> emptyList()
}

/**
 * 2. SKY+ HD (2009-2015 "Darwin" EPG):
 * Top split Synopsis + 16:9 Mini-TV window + bottom 2-Column glossy steel-blue category grid.
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
internal fun SkyPlusHdDarwinHome(
    entries: List<SkyMenuEntry>,
    continueWatchingItems: List<ContinueWatchingItem>,
    onSelectEntry: (SkyMenuEntry) -> Unit
) {
    val visible = remember(entries) { entries.take(10) }
    var focusedIdx by remember { mutableIntStateOf(0) }
    val safeIdx = focusedIdx.coerceIn(0, (visible.size - 1).coerceAtLeast(0))
    val focusedEntry = visible.getOrNull(safeIdx)
    val spotlight = remember(focusedEntry, continueWatchingItems) {
        focusedEntry?.let { extractBoxItems(it, continueWatchingItems).firstOrNull() }
    }
    val firstFocus = remember { FocusRequester() }
    val context = LocalContext.current

    LaunchedEffect(visible.isNotEmpty()) {
        if (visible.isNotEmpty()) runCatching { firstFocus.requestFocus() }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SkyTopHeaderBar(activeTab = SkyTab.WATCH)

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 36.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Split: Glossy Darwin Synopsis + 16:9 Mini-TV Window
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(174.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(
                            Brush.verticalGradient(listOf(Color(0xFF0D2559), Color(0xFF071638))),
                            RoundedCornerShape(6.dp)
                        )
                        .border(1.5.dp, Color(0xFF42A5F5), RoundedCornerShape(6.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "CH ${101 + safeIdx} · ${focusedEntry?.label ?: "SKY+ HD"}",
                            color = Color(0xFF38C6FF),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf("HD", "DD", "W", "S").forEach { tag ->
                                Box(
                                    modifier = Modifier
                                        .background(Color(0x3338C6FF), RoundedCornerShape(3.dp))
                                        .border(0.75.dp, Color(0xFF38C6FF), RoundedCornerShape(3.dp))
                                        .padding(horizontal = 5.dp, vertical = 1.dp)
                                ) {
                                    Text(tag, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                    }

                    Text(
                        text = spotlight?.name ?: focusedEntry?.label ?: "Sky+ HD Planner",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = spotlight?.description?.ifBlank { "Press OK to explore HD listings, series links and box sets." }
                            ?: "Press OK to explore HD listings, series links and box sets.",
                        color = Color(0xFFC7E0FF),
                        fontSize = 12.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Sky+ Disk Space: 74% Free",
                            color = Color(0xFFFFD426),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .background(Color(0xFF04132E), RoundedCornerShape(3.dp))
                                .border(0.5.dp, Color(0xFF2B67B3), RoundedCornerShape(3.dp))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.26f)
                                    .fillMaxHeight()
                                    .background(
                                        Brush.horizontalGradient(listOf(Color(0xFF38C6FF), Color(0xFFFFD426))),
                                        RoundedCornerShape(3.dp)
                                    )
                            )
                        }
                    }
                }

                // 16:9 Mini-TV Preview Window
                Box(
                    modifier = Modifier
                        .width(296.dp)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.Black)
                        .border(2.dp, Color(0xFF6EC1FF), RoundedCornerShape(6.dp))
                ) {
                    val img = spotlight?.backdropUrl ?: spotlight?.posterUrl
                    if (!img.isNullOrBlank()) {
                        AsyncImage(
                            model = ImageRequest.Builder(context).data(img).crossfade(true).build(),
                            contentDescription = spotlight?.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else if (LocalRetruvioRetroAdsEnabled.current) {
                        SkyRetroAdMonitorCard(modifier = Modifier.fillMaxSize())
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(8.dp)
                            .background(Color(0xDD05102C), RoundedCornerShape(3.dp))
                            .border(0.75.dp, Color(0xFF38C6FF), RoundedCornerShape(3.dp))
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "MINI TV · 1080i HD",
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            // Bottom 2-Column Glossy Steel-Blue Category Grid
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                visible.chunked(2).forEachIndexed { rIdx, pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEachIndexed { cIdx, entry ->
                            val idx = rIdx * 2 + cIdx
                            var isFoc by remember { mutableStateOf(false) }
                            val cnt = remember(entry, continueWatchingItems) {
                                extractBoxItems(entry, continueWatchingItems).size
                            }
                            Surface(
                                onClick = { onSelectEntry(entry) },
                                shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(5.dp)),
                                colors = ClickableSurfaceDefaults.colors(
                                    containerColor = Color(0xFF12306E),
                                    focusedContainerColor = Color(0xFFFFC107),
                                    contentColor = Color.White,
                                    focusedContentColor = Color(0xFF06122E)
                                ),
                                scale = ClickableSurfaceDefaults.scale(focusedScale = 1.0f),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .then(if (idx == 0) Modifier.focusRequester(firstFocus) else Modifier)
                                    .onFocusChanged {
                                        isFoc = it.isFocused
                                        if (it.isFocused) focusedIdx = idx
                                    }
                                    .border(
                                        width = if (isFoc) 2.dp else 1.dp,
                                        color = if (isFoc) Color(0xFFFFF8CC) else Color(0xFF3068B8),
                                        shape = RoundedCornerShape(5.dp)
                                    )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "${101 + idx}",
                                        color = if (isFoc) Color(0xFF06122E) else Color(0xFF88B4E8),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = entry.label,
                                        color = if (isFoc) Color(0xFF06122E) else Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = if (cnt > 0) "$cnt HD" else "OPEN",
                                        color = if (isFoc) Color(0xFF06122E) else Color(0xFF38C6FF),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        SkyFooterBar(leftLabel = "Sky+ HD Planner")
    }
}

/**
 * 3. SKY GLASS (2020s):
 * Full-bleed cinematic spotlight hero + sleek frosted glass category pills & horizontal poster rail.
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
internal fun SkyGlassHome(
    entries: List<SkyMenuEntry>,
    continueWatchingItems: List<ContinueWatchingItem>,
    onSelectEntry: (SkyMenuEntry) -> Unit,
    onNavigateToDetail: (String, String, String) -> Unit
) {
    val railEntries = remember(entries) { entries.filter { it !is SkyMenuEntry.Library } }
    var activeCatIdx by remember { mutableIntStateOf(0) }
    val safeCat = activeCatIdx.coerceIn(0, (railEntries.size - 1).coerceAtLeast(0))
    val activeEntry = railEntries.getOrNull(safeCat)
    val items = remember(activeEntry, continueWatchingItems) {
        activeEntry?.let { extractBoxItems(it, continueWatchingItems) }.orEmpty()
    }
    var focusedItemIdx by remember(safeCat) { mutableIntStateOf(0) }
    val hero = items.getOrNull(focusedItemIdx.coerceIn(0, (items.size - 1).coerceAtLeast(0))) ?: items.firstOrNull()
    val firstCardFocus = remember(safeCat) { FocusRequester() }
    val context = LocalContext.current

    LaunchedEffect(safeCat, items.isNotEmpty()) {
        if (items.isNotEmpty()) runCatching { firstCardFocus.requestFocus() }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SkyTopHeaderBar(activeTab = SkyTab.WATCH)

        // Top Full-Bleed Cinematic Spotlight Hero
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(226.dp)
                .background(Color(0xFF0A0F1F))
        ) {
            val backdrop = hero?.backdropUrl ?: hero?.posterUrl
            if (!backdrop.isNullOrBlank()) {
                AsyncImage(
                    model = ImageRequest.Builder(context).data(backdrop).crossfade(true).build(),
                    contentDescription = hero?.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colorStops = arrayOf(
                                0.0f to Color(0xF0080C17),
                                0.58f to Color(0xA8080C17),
                                1.0f to Color(0x44080C17)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 38.dp, vertical = 18.dp)
                    .fillMaxWidth(0.66f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .background(Color(0x3300D4FF), RoundedCornerShape(12.dp))
                            .border(1.dp, Color(0xFF00D4FF), RoundedCornerShape(12.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text("ULTRA HD · HDR", color = Color(0xFF00D4FF), fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    if (!hero?.year.isNullOrBlank()) {
                        Text(hero!!.year, color = Color(0xFFD2DDF5), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    if (hero?.rating != null && hero.rating > 0f) {
                        Text(
                            String.format(Locale.UK, "IMDb %.1f", hero.rating),
                            color = Color(0xFF00D4FF),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Text(
                    text = hero?.name ?: activeEntry?.label ?: "Retruvio Glass",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = hero?.description?.ifBlank { "Browse Ultra HD titles across your channels." }
                        ?: "Browse Ultra HD titles across your channels.",
                    color = Color(0xFFC5D3EE),
                    fontSize = 13.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Bottom Category Pills + Horizontal Frosted Glass Poster Rail
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color(0xFF090D1A))
                .padding(horizontal = 36.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(railEntries) { idx, entry ->
                    SkyActionPill(
                        label = entry.label,
                        selected = idx == safeCat,
                        onClick = { activeCatIdx = idx }
                    )
                }
            }

            if (items.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    if (activeEntry != null) {
                        SkyActionPill(label = "OPEN ${activeEntry.label}", onClick = { onSelectEntry(activeEntry) })
                    }
                }
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(items.take(24)) { idx, item ->
                        var isFoc by remember { mutableStateOf(false) }
                        Surface(
                            onClick = {
                                if (item.type == "collection" && activeEntry != null) {
                                    onSelectEntry(activeEntry)
                                } else {
                                    onNavigateToDetail(item.id, item.type, item.addonBaseUrl)
                                }
                            },
                            shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(10.dp)),
                            colors = ClickableSurfaceDefaults.colors(
                                containerColor = Color(0xFF151E36),
                                focusedContainerColor = Color(0xFF1E2B4D)
                            ),
                            scale = ClickableSurfaceDefaults.scale(focusedScale = 1.05f),
                            modifier = Modifier
                                .width(122.dp)
                                .fillMaxHeight()
                                .then(if (idx == 0) Modifier.focusRequester(firstCardFocus) else Modifier)
                                .onFocusChanged {
                                    isFoc = it.isFocused
                                    if (it.isFocused) focusedItemIdx = idx
                                }
                                .border(
                                    width = if (isFoc) 2.5.dp else 1.dp,
                                    color = if (isFoc) Color.White else Color(0xFF2D3F68),
                                    shape = RoundedCornerShape(10.dp)
                                )
                        ) {
                            Column(modifier = Modifier.fillMaxSize()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                        .background(Color(0xFF0E1529))
                                ) {
                                    if (!item.posterUrl.isNullOrBlank()) {
                                        AsyncImage(
                                            model = ImageRequest.Builder(context).data(item.posterUrl).crossfade(true).build(),
                                            contentDescription = item.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }
                                Text(
                                    text = item.name,
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        SkyFooterBar(leftLabel = "Retruvio Glass")
    }
}

/**
 * 4. VIRGIN MEDIA (TiVo / V6):
 * Iconic velvet-burgundy left TiVo vertical ribbon menu + right 2x2 "What to Watch" Showcase Grid
 * with authentic synthesized TiVo button sounds!
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
internal fun VirginTivoHome(
    entries: List<SkyMenuEntry>,
    continueWatchingItems: List<ContinueWatchingItem>,
    onSelectEntry: (SkyMenuEntry) -> Unit,
    onNavigateToDetail: (String, String, String) -> Unit
) {
    val visible = remember(entries) { entries.take(9) }
    var focusedIdx by remember { mutableIntStateOf(0) }
    val safeIdx = focusedIdx.coerceIn(0, (visible.size - 1).coerceAtLeast(0))
    val focusedEntry = visible.getOrNull(safeIdx)
    val showcase = remember(focusedEntry, continueWatchingItems) {
        focusedEntry?.let { extractBoxItems(it, continueWatchingItems).take(4) }.orEmpty()
    }
    val firstFocus = remember { FocusRequester() }
    val context = LocalContext.current

    LaunchedEffect(visible.isNotEmpty()) {
        if (visible.isNotEmpty()) runCatching { firstFocus.requestFocus() }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SkyTopHeaderBar(activeTab = SkyTab.WATCH)

        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 36.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            // Left TiVo Ribbon Menu
            Column(
                modifier = Modifier
                    .weight(0.42f)
                    .fillMaxHeight()
                    .background(Color(0xFF210911), RoundedCornerShape(10.dp))
                    .border(1.5.dp, Color(0xFFB50C24), RoundedCornerShape(10.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("TiVo® HOME", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Black)
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFD9001B), RoundedCornerShape(4.dp))
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text("V6 1TB · 81% FREE", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }

                Column(
                    modifier = Modifier.weight(1f).padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterVertically)
                ) {
                    visible.forEachIndexed { idx, entry ->
                        var isFoc by remember { mutableStateOf(false) }
                        Surface(
                            onClick = {
                                SkyBoxSfxPlayer.playSelectIfVirgin(RetruvioBoxSkin.VIRGIN_MEDIA)
                                onSelectEntry(entry)
                            },
                            shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(6.dp)),
                            colors = ClickableSurfaceDefaults.colors(
                                containerColor = Color(0x14FFFFFF),
                                focusedContainerColor = Color(0xFFE10A24),
                                contentColor = Color(0xFFFAD7DE),
                                focusedContentColor = Color.White
                            ),
                            scale = ClickableSurfaceDefaults.scale(focusedScale = 1.02f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(36.dp)
                                .then(if (idx == 0) Modifier.focusRequester(firstFocus) else Modifier)
                                .onFocusChanged {
                                    val nowFoc = it.isFocused
                                    if (nowFoc && !isFoc) {
                                        if (focusedIdx != idx) {
                                            SkyBoxSfxPlayer.playMoveIfVirgin(RetruvioBoxSkin.VIRGIN_MEDIA)
                                        }
                                        focusedIdx = idx
                                    }
                                    isFoc = nowFoc
                                }
                                .border(
                                    width = if (isFoc) 1.5.dp else 0.75.dp,
                                    color = if (isFoc) Color.White else Color(0x44FF4D62),
                                    shape = RoundedCornerShape(6.dp)
                                )
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = entry.label,
                                    color = if (isFoc) Color.White else Color(0xFFFAD7DE),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "▸",
                                    color = if (isFoc) Color.White else Color(0x88FF4D62),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "🔊 TiVo Button Sounds Active",
                    color = Color(0xFFFF99A8),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Right: 2x2 Virgin TV "What to Watch" Discovery Showcase
            Column(
                modifier = Modifier
                    .weight(0.58f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "WHAT TO WATCH · ${focusedEntry?.label ?: "MY SHOWS"}",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "VIRGIN TV ON DEMAND",
                        color = Color(0xFFFF4D62),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                if (showcase.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .background(Color(0xFF240B13), RoundedCornerShape(8.dp))
                            .border(1.dp, Color(0xFFE10A24), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Press OK to explore ${focusedEntry?.label ?: "My Shows"}",
                            color = Color(0xFFFAD7DE),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        showcase.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                pair.forEach { item ->
                                    var isFoc by remember { mutableStateOf(false) }
                                    Surface(
                                        onClick = {
                                            SkyBoxSfxPlayer.playSelectIfVirgin(RetruvioBoxSkin.VIRGIN_MEDIA)
                                            if (item.type == "collection" && focusedEntry != null) {
                                                onSelectEntry(focusedEntry)
                                            } else {
                                                onNavigateToDetail(item.id, item.type, item.addonBaseUrl)
                                            }
                                        },
                                        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(8.dp)),
                                        colors = ClickableSurfaceDefaults.colors(containerColor = Color(0xFF1A070D)),
                                        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.03f),
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                            .onFocusChanged {
                                                if (it.isFocused && !isFoc) {
                                                    SkyBoxSfxPlayer.playMoveIfVirgin(RetruvioBoxSkin.VIRGIN_MEDIA)
                                                }
                                                isFoc = it.isFocused
                                            }
                                            .border(
                                                width = if (isFoc) 2.5.dp else 1.5.dp,
                                                color = if (isFoc) Color.White else Color(0xFF8A162B),
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                    ) {
                                        Box(modifier = Modifier.fillMaxSize()) {
                                            val img = item.backdropUrl ?: item.posterUrl
                                            if (!img.isNullOrBlank()) {
                                                AsyncImage(
                                                    model = ImageRequest.Builder(context).data(img).crossfade(true).build(),
                                                    contentDescription = item.name,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.BottomCenter)
                                                    .fillMaxWidth()
                                                    .background(
                                                        Brush.verticalGradient(listOf(Color.Transparent, Color(0xEE100308)))
                                                    )
                                                    .padding(horizontal = 10.dp, vertical = 7.dp)
                                            ) {
                                                Text(
                                                    text = item.name,
                                                    color = Color.White,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        SkyFooterBar(leftLabel = "Virgin TV V6")
    }
}

/**
 * 5. FREEVIEW PLAY (UK TV):
 * Top Catch-Up channel strip + crisp 3-Column visual artwork broadcast cards with magenta accent bar.
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
internal fun FreeviewPlayHome(
    entries: List<SkyMenuEntry>,
    continueWatchingItems: List<ContinueWatchingItem>,
    onSelectEntry: (SkyMenuEntry) -> Unit
) {
    val visible = remember(entries) { entries.take(9) }
    val firstFocus = remember { FocusRequester() }
    val context = LocalContext.current
    val nav = LocalSkyNavigation.current

    LaunchedEffect(visible.isNotEmpty()) {
        if (visible.isNotEmpty()) runCatching { firstFocus.requestFocus() }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SkyTopHeaderBar(activeTab = SkyTab.WATCH)

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 36.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Freeview Play UK Catch-Up Ribbon
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF171A29), RoundedCornerShape(8.dp))
                    .border(1.dp, Color(0xFF2F3554), RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(Color(0xFFE6007E), RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("FREEVIEW ▶ PLAY", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black)
                }
                SkyActionPill(label = "7-DAY GUIDE", onClick = { nav.onOpenTvGuide() })
                SkyActionPill(label = "MY LIST", onClick = { nav.onOpenLibrary() })
                SkyActionPill(label = "SEARCH", onClick = { nav.onOpenSearch() })
                Spacer(modifier = Modifier.weight(1f))
                Text("FREE UK TV & ON DEMAND", color = Color(0xFF00C8FF), fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
            }

            // 3x3 Visual Broadcast Artwork Grid
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                visible.chunked(3).forEachIndexed { rIdx, rowEntries ->
                    Row(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowEntries.forEachIndexed { cIdx, entry ->
                            val idx = rIdx * 3 + cIdx
                            var isFoc by remember { mutableStateOf(false) }
                            val items = remember(entry, continueWatchingItems) {
                                extractBoxItems(entry, continueWatchingItems)
                            }
                            val art = items.firstOrNull()?.backdropUrl ?: items.firstOrNull()?.posterUrl
                            Surface(
                                onClick = { onSelectEntry(entry) },
                                shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(8.dp)),
                                colors = ClickableSurfaceDefaults.colors(containerColor = Color(0xFF1D2236)),
                                scale = ClickableSurfaceDefaults.scale(focusedScale = 1.03f),
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .then(if (idx == 0) Modifier.focusRequester(firstFocus) else Modifier)
                                    .onFocusChanged { isFoc = it.isFocused }
                                    .border(
                                        width = if (isFoc) 2.5.dp else 1.5.dp,
                                        color = if (isFoc) Color.White else Color(0xFF333B5C),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    if (!art.isNullOrBlank()) {
                                        AsyncImage(
                                            model = ImageRequest.Builder(context).data(art).crossfade(true).build(),
                                            contentDescription = entry.label,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(listOf(Color(0x44121420), Color(0xF00E101C)))
                                            )
                                    )
                                    // Electric Freeview magenta left stripe
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .width(if (isFoc) 7.dp else 5.dp)
                                            .background(if (isFoc) Color(0xFFFF1A94) else Color(0xFFE6007E))
                                    )
                                    Column(
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(start = 14.dp, end = 12.dp, bottom = 10.dp),
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .background(Color(0xFFE6007E), RoundedCornerShape(3.dp))
                                                .padding(horizontal = 6.dp, vertical = 1.dp)
                                        ) {
                                            Text(
                                                text = if (items.isNotEmpty()) "${items.size} TITLES" else "CATCH UP",
                                                color = Color.White,
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.Black
                                            )
                                        }
                                        Text(
                                            text = entry.label,
                                            color = Color.White,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = items.firstOrNull()?.name ?: "Explore UK TV",
                                            color = Color(0xFFC5D0EE),
                                            fontSize = 10.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                        repeat(3 - rowEntries.size) { Spacer(modifier = Modifier.weight(1f)) }
                    }
                }
            }
        }

        SkyFooterBar(leftLabel = "Freeview Play")
    }
}

/**
 * 6. FREESAT (4K Satellite):
 * Royal-plum left vertical satellite rail + ASTRA 28.2°E signal bar + Horizontal CH 101-106 EPG programme timeline grid.
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
internal fun FreesatSatelliteHome(
    entries: List<SkyMenuEntry>,
    continueWatchingItems: List<ContinueWatchingItem>,
    onSelectEntry: (SkyMenuEntry) -> Unit,
    onNavigateToDetail: (String, String, String) -> Unit
) {
    val channels = remember(entries) { entries.filter { it !is SkyMenuEntry.Library }.take(6) }
    var focusedRow by remember { mutableIntStateOf(0) }
    var focusedCol by remember { mutableIntStateOf(0) }
    val safeRow = focusedRow.coerceIn(0, (channels.size - 1).coerceAtLeast(0))
    val focusedCh = channels.getOrNull(safeRow)
    val focusedProg = remember(focusedCh, focusedCol, continueWatchingItems) {
        focusedCh?.let { extractBoxItems(it, continueWatchingItems).getOrNull(focusedCol) }
    }
    val firstFocus = remember { FocusRequester() }
    val nav = LocalSkyNavigation.current

    LaunchedEffect(channels.isNotEmpty()) {
        if (channels.isNotEmpty()) runCatching { firstFocus.requestFocus() }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SkyTopHeaderBar(activeTab = SkyTab.WATCH)

        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 28.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Left Royal-Plum Satellite Rail
            Column(
                modifier = Modifier
                    .width(184.dp)
                    .fillMaxHeight()
                    .background(Color(0xFF230C47), RoundedCornerShape(10.dp))
                    .border(1.5.dp, Color(0xFF5F36A6), RoundedCornerShape(10.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF16072E), RoundedCornerShape(6.dp))
                        .border(1.dp, Color(0xFF00E0B8), RoundedCornerShape(6.dp))
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("ASTRA 28.2°E", color = Color(0xFF00E0B8), fontSize = 11.sp, fontWeight = FontWeight.Black)
                    Text("SIGNAL 96% · LOCK OK", color = Color(0xFFE4D6FF), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .background(Color(0xFF381A6B), RoundedCornerShape(3.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.96f)
                                .fillMaxHeight()
                                .background(Color(0xFF00E0B8), RoundedCornerShape(3.dp))
                        )
                    }
                }
                SkyActionPill(label = "RECORDINGS", onClick = { nav.onOpenLibrary() }, modifier = Modifier.fillMaxWidth())
                SkyActionPill(label = "SCHEDULE", onClick = { nav.onOpenTvGuide() }, modifier = Modifier.fillMaxWidth())
                SkyActionPill(label = "SEARCH", onClick = { nav.onOpenSearch() }, modifier = Modifier.fillMaxWidth())
                SkyActionPill(label = "SETTINGS", onClick = { nav.onOpenSettings() }, modifier = Modifier.fillMaxWidth())
            }

            // Right Horizontal Satellite EPG Grid
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                // Time Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1B0A38), RoundedCornerShape(6.dp))
                        .border(1.dp, Color(0xFF563096), RoundedCornerShape(6.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("CHANNEL", color = Color(0xFF00E0B8), fontSize = 10.sp, fontWeight = FontWeight.Black, modifier = Modifier.width(150.dp))
                    Text("NOW SHOWING", color = Color(0xFF00E0B8), fontSize = 10.sp, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f))
                    Text("UP NEXT", color = Color(0xFF00E0B8), fontSize = 10.sp, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f))
                    Text("LATER TONIGHT", color = Color(0xFF00E0B8), fontSize = 10.sp, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f))
                }

                // Channel Rows x 3 Programme Time Blocks
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    channels.forEachIndexed { rIdx, ch ->
                        val items = remember(ch, continueWatchingItems) {
                            extractBoxItems(ch, continueWatchingItems)
                        }
                        Row(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            // Channel Number & Name Cell
                            Surface(
                                onClick = { onSelectEntry(ch) },
                                shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(6.dp)),
                                colors = ClickableSurfaceDefaults.colors(
                                    containerColor = if (rIdx == safeRow) Color(0xFF3A1975) else Color(0xFF2B1157),
                                    focusedContainerColor = Color(0xFF00D6AE),
                                    contentColor = Color.White,
                                    focusedContentColor = Color(0xFF140729)
                                ),
                                scale = ClickableSurfaceDefaults.scale(focusedScale = 1.0f),
                                modifier = Modifier
                                    .width(156.dp)
                                    .fillMaxHeight()
                                    .border(
                                        1.dp,
                                        if (rIdx == safeRow) Color(0xFF00E0B8) else Color(0xFF563096),
                                        RoundedCornerShape(6.dp)
                                    )
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text("${101 + rIdx}", color = Color(0xFF00E0B8), fontSize = 12.sp, fontWeight = FontWeight.Black)
                                    Text(
                                        text = ch.label,
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            // NOW / NEXT / LATER programme blocks
                            (0..2).forEach { cIdx ->
                                val prog = items.getOrNull(cIdx)
                                var isFoc by remember { mutableStateOf(false) }
                                Surface(
                                    onClick = {
                                        if (prog != null && prog.type != "collection") {
                                            onNavigateToDetail(prog.id, prog.type, prog.addonBaseUrl)
                                        } else {
                                            onSelectEntry(ch)
                                        }
                                    },
                                    shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(6.dp)),
                                    colors = ClickableSurfaceDefaults.colors(
                                        containerColor = Color(0xFF331666),
                                        focusedContainerColor = Color(0xFF00E0B8),
                                        contentColor = Color.White,
                                        focusedContentColor = Color(0xFF140729)
                                    ),
                                    scale = ClickableSurfaceDefaults.scale(focusedScale = 1.0f),
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .then(if (rIdx == 0 && cIdx == 0) Modifier.focusRequester(firstFocus) else Modifier)
                                        .onFocusChanged {
                                            isFoc = it.isFocused
                                            if (it.isFocused) {
                                                focusedRow = rIdx
                                                focusedCol = cIdx
                                            }
                                        }
                                        .border(
                                            width = if (isFoc) 2.dp else 1.dp,
                                            color = if (isFoc) Color.White else Color(0xFF563096),
                                            shape = RoundedCornerShape(6.dp)
                                        )
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = prog?.name ?: if (cIdx == 0) "Browse ${ch.label}" else "Upcoming",
                                            color = if (isFoc) Color(0xFF140729) else Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = prog?.year?.ifBlank { "HD" } ?: "SAT HD",
                                            color = if (isFoc) Color(0xCC140729) else Color(0xFFB59AE0),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom Synopsis Strip
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1B0A38), RoundedCornerShape(8.dp))
                        .border(1.5.dp, Color(0xFF00E0B8), RoundedCornerShape(8.dp))
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "CH ${101 + safeRow} · ${focusedProg?.name ?: focusedCh?.label ?: "Freesat 4K Guide"}",
                        color = Color(0xFF00E0B8),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = focusedProg?.description?.ifBlank { "Use D-pad Left/Right to browse Now, Next & Later satellite programmes." }
                            ?: "Use D-pad Left/Right to browse Now, Next & Later satellite programmes.",
                        color = Color(0xFFE4D6FF),
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        SkyFooterBar(leftLabel = "Freesat 4K")
    }
}
