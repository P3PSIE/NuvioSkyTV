package com.nuvio.tv.ui.sky

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
    val skin = LocalRetruvioSkin.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(skin.backgroundBrush),
        content = content
    )
}

/**
 * Era-authentic set-top box wordmark for Retruvio that adapts to whichever UK TV box skin is active.
 */
@Composable
fun NuyLogo(
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 30.sp,
    overrideSkin: RetruvioBoxSkin? = null
) {
    val activeSkin = overrideSkin ?: LocalRetruvioSkin.current.skin
    when (activeSkin) {
        RetruvioBoxSkin.SKY_DIGITAL_90S -> {
            Column(
                modifier = modifier,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "ret",
                    color = Color.White,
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
                    Box(Modifier.size(4.dp).clip(CircleShape).background(Color(0xFF7FD4FF)))
                    Box(Modifier.size(4.dp).clip(CircleShape).background(Color(0xFFFFF04D)))
                    Box(Modifier.size(4.dp).clip(CircleShape).background(Color.White))
                }
            }
        }

        RetruvioBoxSkin.SKY_PLUS_HD_2010S -> {
            Row(
                modifier = modifier,
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = "ret",
                    color = Color.White,
                    fontSize = fontSize,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-1.0).sp
                )
                Text(
                    text = "+",
                    color = Color(0xFFFFD426),
                    fontSize = (fontSize.value * 0.92f).sp,
                    fontWeight = FontWeight.Black
                )
                Box(
                    modifier = Modifier
                        .background(
                            Brush.verticalGradient(listOf(Color(0xFF39B4FF), Color(0xFF0E68C8))),
                            RoundedCornerShape(3.dp)
                        )
                        .border(0.75.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(3.dp))
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = "HD",
                        color = Color.White,
                        fontSize = (fontSize.value * 0.36f).sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.6.sp
                    )
                }
            }
        }

        RetruvioBoxSkin.SKY_GLASS -> {
            Column(modifier = modifier) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Retruvio",
                        color = Color.White,
                        fontSize = (fontSize.value * 0.80f).sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.4).sp
                    )
                    Text(
                        text = "GLASS",
                        color = Color(0xFF00D4FF),
                        fontSize = (fontSize.value * 0.38f).sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.6.sp
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .width(88.dp)
                        .height(2.5.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xFF00D4FF),
                                    Color(0xFF6B5BFF),
                                    Color(0xFFFF2E93),
                                    Color(0xFFFF8A00)
                                )
                            ),
                            RoundedCornerShape(2.dp)
                        )
                )
            }
        }

        RetruvioBoxSkin.VIRGIN_MEDIA -> {
            Row(
                modifier = modifier,
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Box(
                    modifier = Modifier
                        .background(Color(0xFFE10A0A), RoundedCornerShape(6.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.8f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "retruvio",
                        color = Color.White,
                        fontSize = (fontSize.value * 0.66f).sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.4).sp
                    )
                }
                Text(
                    text = "V6",
                    color = Color(0xFFFFD6DC),
                    fontSize = (fontSize.value * 0.44f).sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.8.sp
                )
            }
        }

        RetruvioBoxSkin.FREEVIEW_PLAY -> {
            Row(
                modifier = modifier,
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "retruvio",
                    color = Color.White,
                    fontSize = (fontSize.value * 0.74f).sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.5).sp
                )
                Box(
                    modifier = Modifier
                        .background(Color(0xFFE6007E), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "▶ PLAY",
                        color = Color.White,
                        fontSize = (fontSize.value * 0.34f).sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.6.sp
                    )
                }
            }
        }

        RetruvioBoxSkin.FREESAT -> {
            Row(
                modifier = modifier,
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "retruvio",
                    color = Color.White,
                    fontSize = (fontSize.value * 0.74f).sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.4).sp
                )
                Box(
                    modifier = Modifier
                        .background(Color(0xFF00E0B8), RoundedCornerShape(10.dp))
                        .padding(horizontal = 6.dp, vertical = 1.5.dp)
                ) {
                    Text(
                        text = "SAT 4K",
                        color = Color(0xFF140729),
                        fontSize = (fontSize.value * 0.32f).sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.6.sp
                    )
                }
            }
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
 * Top set-top box header bar that adapts dynamically to the selected Retruvio Box Skin.
 */
@Composable
fun SkyTopHeaderBar(
    activeTab: SkyTab? = SkyTab.WATCH,
    sectionTitle: String? = null,
    showClock: Boolean = sectionTitle != null,
    onSelectTab: ((SkyTab) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val skin = LocalRetruvioSkin.current
    val clockText = if (showClock) rememberSkyClockString() else ""
    val navCallbacks = LocalSkyNavigation.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(skin.headerBrush)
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
                            color = skin.textSoft,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.4.sp
                        )
                    }
                    Text(
                        text = sectionTitle.uppercase(),
                        color = skin.textPrimary,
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
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SkyTab.entries.forEach { tab ->
                        val tabLabel = when (tab) {
                            SkyTab.WATCH -> skin.watchTabLabel
                            SkyTab.TV_GUIDE -> skin.guideTabLabel
                            SkyTab.SEARCH -> skin.searchTabLabel
                            SkyTab.SETTINGS -> skin.settingsTabLabel
                        }
                        SkyTopNavTab(
                            label = tabLabel,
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

        val spectrum = skin.headerSpectrumColors
        if (spectrum != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(Brush.horizontalGradient(spectrum))
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(skin.headerRule.copy(alpha = 0.78f))
            )
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun SkyTopNavTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val skin = LocalRetruvioSkin.current
    var focused by remember { mutableStateOf(false) }

    Surface(
        onClick = onClick,
        shape = ClickableSurfaceDefaults.shape(shape = RoundedCornerShape(skin.tabRadius.coerceAtLeast(2.dp))),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = Color.Transparent,
            focusedContainerColor = skin.focusBottom,
            pressedContainerColor = skin.focusBottom,
            contentColor = if (selected) skin.textPrimary else skin.textSoft,
            focusedContentColor = skin.focusText,
            pressedContentColor = skin.focusText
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
                color = if (focused) skin.focusText else if (selected) skin.textPrimary else skin.textSoft,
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
                            focused -> skin.focusText
                            selected -> skin.accentHighlight
                            else -> Color.Transparent
                        }
                    )
            )
        }
    }
}

/**
 * Bottom set-top box footer legend bar.
 */
@Composable
fun SkyFooterBar(
    leftLabel: String = "TV Guide",
    colorActions: List<SkyFooterAction> = emptyList(),
    showDirectNumberHint: Boolean = false,
    modifier: Modifier = Modifier
) {
    val skin = LocalRetruvioSkin.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(skin.headerBottom)
    ) {
        val spectrum = skin.headerSpectrumColors
        if (spectrum != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(Brush.horizontalGradient(spectrum))
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.5.dp)
                    .background(skin.headerRule.copy(alpha = 0.6f))
            )
        }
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
                                color = skin.textPrimary,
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
                            .background(skin.accentHighlight)
                    )
                    Text(
                        text = "$leftLabel · ${skin.skin.displayName}",
                        color = skin.textPrimary,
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
                        color = skin.textSoft,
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
    val skin = LocalRetruvioSkin.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .background(skin.badgeBg, RoundedCornerShape(3.dp))
                .padding(horizontal = 5.dp, vertical = 1.dp)
        ) {
            Text(
                text = keyLabel,
                color = skin.badgeText,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
        Text(
            text = description,
            color = skin.textPrimary,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

/**
 * Focusable Set-Top Box menu/EPG row item powered by native TV Surface.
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
    val skin = LocalRetruvioSkin.current
    val shape = RoundedCornerShape(skin.cornerRadius)
    var isFocused by remember { mutableStateOf(false) }

    Surface(
        onClick = onClick,
        shape = ClickableSurfaceDefaults.shape(shape = shape),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = skin.rowTop,
            focusedContainerColor = skin.focusBottom,
            pressedContainerColor = skin.focusBottom,
            contentColor = skin.textPrimary,
            focusedContentColor = skin.focusText,
            pressedContentColor = skin.focusText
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
                color = if (isFocused) skin.focusBorder else skin.rowDivider.copy(alpha = 0.55f),
                shape = shape
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(if (isFocused) skin.focusBrush else skin.rowBrush)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val textColor = if (isFocused) skin.focusText else skin.textPrimary
            val subTextColor = if (isFocused) skin.focusText.copy(alpha = 0.85f) else skin.textSoft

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
                    color = if (isFocused) skin.focusText else skin.accentHighlight,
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
                            if (isFocused) skin.focusText.copy(alpha = 0.25f)
                            else skin.rowDivider.copy(alpha = 0.45f)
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
    val skin = LocalRetruvioSkin.current
    val shape = RoundedCornerShape(skin.pillRadius)
    var focused by remember { mutableStateOf(false) }

    Surface(
        onClick = onClick,
        shape = ClickableSurfaceDefaults.shape(shape = shape),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = if (selected) skin.panelFill else skin.headerBottom,
            focusedContainerColor = skin.focusBottom,
            pressedContainerColor = skin.focusBottom,
            contentColor = skin.textPrimary,
            focusedContentColor = skin.focusText,
            pressedContentColor = skin.focusText
        ),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.0f, pressedScale = 1.0f),
        modifier = modifier
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .onFocusChanged { focused = it.isFocused }
            .border(
                width = if (focused || selected) 1.5.dp else 1.dp,
                color = when {
                    focused -> skin.focusBorder
                    selected -> skin.accentHighlight
                    else -> skin.panelBorder.copy(alpha = 0.7f)
                },
                shape = shape
            )
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label.uppercase(),
                color = if (focused) skin.focusText else if (selected) skin.accentHighlight else skin.textPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.7.sp,
                maxLines = 1
            )
        }
    }
}

/**
 * Miniature preview card for any Retruvio TV Box Skin (used in Layout Settings & Skin Picker).
 */
@Composable
fun SkyDigitalLayoutPreview(
    modifier: Modifier = Modifier,
    boxSkin: RetruvioBoxSkin = RetruvioBoxSkin.SKY_DIGITAL_90S
) {
    val spec = remember(boxSkin) { RetruvioSkins.specFor(boxSkin) }
    val previewShape = RoundedCornerShape(8.dp)

    Column(
        modifier = modifier
            .clip(previewShape)
            .background(spec.backgroundBrush)
            .border(1.dp, spec.panelBorder, previewShape)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(19.dp)
                .background(spec.headerBrush)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = when (boxSkin) {
                    RetruvioBoxSkin.SKY_DIGITAL_90S -> "ret"
                    RetruvioBoxSkin.SKY_PLUS_HD_2010S -> "ret+ HD"
                    RetruvioBoxSkin.SKY_GLASS -> "Retruvio GLASS"
                    RetruvioBoxSkin.VIRGIN_MEDIA -> "retruvio V6"
                    RetruvioBoxSkin.FREEVIEW_PLAY -> "retruvio ▶"
                    RetruvioBoxSkin.FREESAT -> "retruvio SAT"
                },
                color = Color.White,
                fontSize = 8.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "${spec.watchTabLabel} · ${spec.guideTabLabel}",
                color = spec.textSoft,
                fontSize = 5.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
        if (spec.headerSpectrumColors != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(Brush.horizontalGradient(spec.headerSpectrumColors))
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            repeat(5) { idx ->
                val isFirst = idx == 0
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(spec.cornerRadius.coerceAtMost(4.dp)))
                        .background(if (isFirst) spec.focusBrush else spec.rowBrush)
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
                        color = if (isFirst) spec.focusText else spec.textPrimary,
                        fontSize = 5.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(9.dp)
                .background(spec.headerBottom)
        )
    }
}

/**
 * Classic set-top box loading bar replacing Nuvio's red spinner everywhere.
 */
@Composable
fun SkyLoadingBox(
    label: String = "PLEASE WAIT...",
    modifier: Modifier = Modifier
) {
    val skin = LocalRetruvioSkin.current
    val shape = RoundedCornerShape(skin.panelRadius)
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
            .clip(shape)
            .background(skin.panelFill)
            .border(1.5.dp, skin.focusBorder, shape)
            .padding(horizontal = 22.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = label.uppercase(),
            color = skin.textPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.9.sp
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(skin.cornerRadius.coerceAtMost(4.dp)))
                .background(skin.osdProgressTrack)
                .border(1.dp, skin.panelBorder, RoundedCornerShape(skin.cornerRadius.coerceAtMost(4.dp)))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(0.22f + 0.78f * sweep)
                    .background(
                        if (skin.headerSpectrumColors != null) {
                            Brush.horizontalGradient(skin.headerSpectrumColors)
                        } else {
                            Brush.horizontalGradient(listOf(skin.osdProgressFill, skin.accentHighlight))
                        }
                    )
            )
        }
    }
}
