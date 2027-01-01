package com.nuvio.tv.ui.sky

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class SkyFooterAction(
    val color: Color,
    val label: String,
    val onClick: (() -> Unit)? = null
)

@Composable
fun SkyGradientBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SkyColors.BackgroundBrush),
        content = content
    )
}

/**
 * Iconic Sky-style lowercase `nuy` wordmark with the 3 little accent dots beneath.
 */
@Composable
fun NuyLogo(
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 30.sp
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "nuy",
            color = SkyColors.TextWhite,
            fontSize = fontSize,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-1.2).sp,
            lineHeight = fontSize
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 1.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF7FD4FF))
            )
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(SkyColors.FocusYellow)
            )
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(SkyColors.TextWhite)
            )
        }
    }
}

@Composable
fun rememberSkyClockString(): String {
    var clock by remember { mutableStateOf(formatSkyNow()) }
    LaunchedEffect(Unit) {
        while (true) {
            clock = formatSkyNow()
            delay(5_000L)
        }
    }
    return clock
}

fun formatSkyNow(nowMs: Long = System.currentTimeMillis()): String {
    val fmt = SimpleDateFormat("HH:mm EEE d MMM", Locale.UK)
    return fmt.format(Date(nowMs))
}

fun formatSkyFinishTime(remainingMs: Long, nowMs: Long = System.currentTimeMillis()): String {
    val fmt = SimpleDateFormat("HH:mm", Locale.UK)
    return fmt.format(Date(nowMs + remainingMs.coerceAtLeast(0L)))
}

/**
 * Top dark royal-blue Sky Digital header bar.
 * When [sectionTitle] is null, displays the root navigation tabs (WATCH / TV GUIDE / SEARCH / SETTINGS).
 * When [sectionTitle] is non-null, displays live clock + bold section title beside `nuy`.
 */
@Composable
fun SkyTopHeaderBar(
    activeTab: SkyTab? = SkyTab.WATCH,
    sectionTitle: String? = null,
    showClock: Boolean = sectionTitle != null,
    onSelectTab: ((SkyTab) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val clockText = if (showClock) rememberSkyClockString() else ""
    val navCallbacks = LocalSkyNavigation.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(SkyColors.HeaderBlueDark, SkyColors.HeaderBlue)
                )
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 40.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NuyLogo(fontSize = 31.sp)

            if (sectionTitle != null) {
                Spacer(modifier = Modifier.width(26.dp))
                Column(verticalArrangement = Arrangement.Center) {
                    if (showClock) {
                        Text(
                            text = clockText,
                            color = SkyColors.TextSoft,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.4.sp
                        )
                    }
                    Text(
                        text = sectionTitle.uppercase(),
                        color = SkyColors.TextWhite,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.9.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
            } else {
                Spacer(modifier = Modifier.weight(1f))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SkyTab.entries.forEach { tab ->
                        SkyTopNavTab(
                            label = tab.label,
                            selected = activeTab == tab,
                            onClick = {
                                if (onSelectTab != null) {
                                    onSelectTab(tab)
                                } else {
                                    when (tab) {
                                        SkyTab.WATCH -> navCallbacks.onOpenWatch()
                                        SkyTab.TV_GUIDE -> navCallbacks.onOpenTvGuide()
                                        SkyTab.SEARCH -> navCallbacks.onOpenSearch()
                                        SkyTab.SETTINGS -> navCallbacks.onOpenSettings()
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(SkyColors.PanelBlueBorder.copy(alpha = 0.65f))
        )
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun SkyTopNavTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }

    Surface(
        onClick = onClick,
        shape = ClickableSurfaceDefaults.shape(shape = RoundedCornerShape(2.dp)),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = Color.Transparent,
            focusedContainerColor = SkyColors.FocusYellow,
            pressedContainerColor = SkyColors.FocusYellow,
            contentColor = if (selected) SkyColors.TextWhite else SkyColors.TextSoft,
            focusedContentColor = SkyColors.FocusTextNavy,
            pressedContentColor = SkyColors.FocusTextNavy
        ),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.0f, pressedScale = 1.0f),
        modifier = Modifier.onFocusChanged { focused = it.isFocused }
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                color = if (focused) SkyColors.FocusTextNavy else if (selected) SkyColors.TextWhite else SkyColors.TextSoft,
                fontSize = 14.sp,
                fontWeight = if (selected || focused) FontWeight.ExtraBold else FontWeight.SemiBold,
                letterSpacing = 0.8.sp
            )
            Spacer(modifier = Modifier.height(3.dp))
            Box(
                modifier = Modifier
                    .width(52.dp)
                    .height(2.5.dp)
                    .background(
                        when {
                            focused -> SkyColors.FocusTextNavy
                            selected -> SkyColors.TextWhite
                            else -> Color.Transparent
                        }
                    )
            )
        }
    }
}

/**
 * Bottom dark royal-blue Sky Digital footer legend bar.
 */
@Composable
fun SkyFooterBar(
    leftLabel: String = "TV Guide",
    colorActions: List<SkyFooterAction> = emptyList(),
    showDirectNumberHint: Boolean = false,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(SkyColors.HeaderBlue)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.5.dp)
                .background(SkyColors.PanelBlueBorder.copy(alpha = 0.55f))
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp)
                .padding(horizontal = 36.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (colorActions.isNotEmpty()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    colorActions.forEach { action ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(action.color)
                                    .border(0.5.dp, Color.White.copy(alpha = 0.6f), RoundedCornerShape(2.dp))
                            )
                            Text(
                                text = action.label,
                                color = SkyColors.TextWhite,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(SkyColors.RemoteBlue)
                    )
                    Text(
                        text = leftLabel,
                        color = SkyColors.TextWhite,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SkyKeyBadge(keyLabel = "CH+", description = "Saved")
                SkyKeyBadge(keyLabel = "CH-", description = "Search")
                if (showDirectNumberHint) {
                    Text(
                        text = "· Press",
                        color = SkyColors.TextSoft,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                    SkyKeyBadge(keyLabel = "0-9", description = "to go direct")
                }
            }
        }
    }
}

@Composable
fun SkyKeyBadge(
    keyLabel: String,
    description: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .background(SkyColors.FocusYellow, RoundedCornerShape(2.dp))
                .padding(horizontal = 5.dp, vertical = 1.dp)
        ) {
            Text(
                text = keyLabel,
                color = SkyColors.TextBadgeDark,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
        Text(
            text = description,
            color = SkyColors.TextWhite,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

/**
 * Focusable Sky Digital row item (classic deep blue bar, bright yellow focus bar).
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun SkyMenuRow(
    leadingLabel: String? = null,
    title: String,
    trailingCols: List<String> = emptyList(),
    isActiveMark: Boolean = false,
    onClick: () -> Unit,
    onFocused: () -> Unit = {},
    focusRequester: FocusRequester? = null,
    rowHeight: Dp = 36.dp,
    modifier: Modifier = Modifier
) {
    var isFocused by remember { mutableStateOf(false) }

    Surface(
        onClick = onClick,
        shape = ClickableSurfaceDefaults.shape(shape = RectangleShape),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = SkyColors.MenuRowBlue,
            focusedContainerColor = SkyColors.FocusYellow,
            pressedContainerColor = SkyColors.FocusYellow,
            contentColor = SkyColors.TextWhite,
            focusedContentColor = SkyColors.FocusTextNavy,
            pressedContentColor = SkyColors.FocusTextNavy
        ),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.0f, pressedScale = 1.0f),
        modifier = modifier
            .fillMaxWidth()
            .height(rowHeight)
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .onFocusChanged { state ->
                isFocused = state.isFocused
                if (state.isFocused) onFocused()
            }
            .border(
                width = if (isFocused) 1.5.dp else 0.75.dp,
                color = if (isFocused) Color.White else SkyColors.DividerCyan.copy(alpha = 0.5f)
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (isFocused) {
                        Brush.verticalGradient(listOf(SkyColors.FocusYellowTop, SkyColors.FocusYellow))
                    } else {
                        Brush.verticalGradient(listOf(SkyColors.MenuRowBlue, SkyColors.MenuRowBlueAlt))
                    }
                )
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val textColor = if (isFocused) SkyColors.FocusTextNavy else SkyColors.TextWhite
            val subTextColor = if (isFocused) SkyColors.FocusTextNavy.copy(alpha = 0.85f) else SkyColors.TextSoft

            if (leadingLabel != null) {
                Text(
                    text = leadingLabel,
                    color = textColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.width(34.dp)
                )
            }

            Text(
                text = title,
                color = textColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            if (isActiveMark) {
                Text(
                    text = "✓",
                    color = if (isFocused) SkyColors.FocusTextNavy else SkyColors.FocusYellow,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )
            }

            trailingCols.forEachIndexed { index, col ->
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(1.dp)
                        .background(
                            if (isFocused) SkyColors.FocusTextNavy.copy(alpha = 0.25f)
                            else SkyColors.DividerCyan.copy(alpha = 0.45f)
                        )
                )
                Text(
                    text = col,
                    color = subTextColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .width(if (index == 0) 54.dp else 82.dp)
                        .padding(horizontal = 8.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun SkyActionPill(
    label: String,
    selected: Boolean = false,
    onClick: () -> Unit,
    focusRequester: FocusRequester? = null,
    modifier: Modifier = Modifier
) {
    var focused by remember { mutableStateOf(false) }

    Surface(
        onClick = onClick,
        shape = ClickableSurfaceDefaults.shape(shape = RectangleShape),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = if (selected) SkyColors.PanelBlue else SkyColors.HeaderBlue,
            focusedContainerColor = SkyColors.FocusYellow,
            pressedContainerColor = SkyColors.FocusYellow,
            contentColor = SkyColors.TextWhite,
            focusedContentColor = SkyColors.FocusTextNavy,
            pressedContentColor = SkyColors.FocusTextNavy
        ),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.0f, pressedScale = 1.0f),
        modifier = modifier
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .onFocusChanged { focused = it.isFocused }
            .border(
                width = if (focused) 1.5.dp else 1.dp,
                color = if (focused) Color.White else SkyColors.PanelBlueBorder.copy(alpha = 0.7f)
            )
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label.uppercase(),
                color = if (focused) SkyColors.FocusTextNavy else SkyColors.TextWhite,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.7.sp,
                maxLines = 1
            )
        }
    }
}

/**
 * Miniature preview card for Sky Digital in Layout Settings & Layout Selection.
 */
@Composable
fun SkyDigitalLayoutPreview(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(SkyColors.BackgroundBrush)
            .border(1.dp, SkyColors.PanelBlueBorder, RoundedCornerShape(8.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(18.dp)
                .background(SkyColors.HeaderBlue)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "nuy",
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "WATCH  TV GUIDE  SEARCH",
                color = SkyColors.TextSoft,
                fontSize = 6.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            repeat(5) { idx ->
                val isFirst = idx == 0
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(if (isFirst) SkyColors.FocusYellow else SkyColors.MenuRowBlue)
                        .padding(horizontal = 6.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = when (idx) {
                            0 -> "1  CONTINUE WATCHING"
                            1 -> "2  LIBRARY"
                            2 -> "3  TRENDING MOVIES"
                            3 -> "4  TRENDING SERIES"
                            else -> "5  COLLECTIONS"
                        },
                        color = if (isFirst) SkyColors.FocusTextNavy else Color.White,
                        fontSize = 6.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .background(SkyColors.HeaderBlue)
        )
    }
}

/**
 * Classic 90s-00s Sky Digital loading box replacing Nuvio's red spinner everywhere.
 */
@Composable
fun SkyLoadingBox(
    label: String = "PLEASE WAIT...",
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "skyLoader")
    val sweep by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1200,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "skyLoaderSweep"
    )

    Column(
        modifier = modifier
            .width(340.dp)
            .background(SkyColors.PanelBlue)
            .border(1.5.dp, Color.White)
            .padding(horizontal = 22.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = label.uppercase(),
            color = SkyColors.TextWhite,
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.9.sp
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .background(SkyColors.HeaderBlueDark)
                .border(1.dp, SkyColors.PanelBlueBorder)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(0.22f + 0.78f * sweep)
                    .background(SkyColors.FocusYellow)
            )
        }
    }
}
