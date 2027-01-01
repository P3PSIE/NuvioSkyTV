package com.nuvio.tv.ui.sky

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * Authentic late-90s / early-2000s UK Sky Digital (Open... / Sky+) EPG palette.
 */
object SkyColors {
    val HeaderBlue = Color(0xFF000C8C)
    val HeaderBlueDark = Color(0xFF000868)
    val MenuRowBlue = Color(0xFF0014A8)
    val MenuRowBlueAlt = Color(0xFF001090)
    val PanelBlue = Color(0xFF0013A6)
    val PanelBlueBorder = Color(0xFF66CCFF)
    val DividerCyan = Color(0xFF5EC4FF)

    val FocusYellow = Color(0xFFFFF04D)
    val FocusYellowTop = Color(0xFFFFF899)
    val FocusTextNavy = Color(0xFF00105C)

    val BgCyanTop = Color(0xFFA8EDFF)
    val BgSkyMid = Color(0xFF55C4FF)
    val BgSkyBottom = Color(0xFF0076F0)

    val OsdBannerTop = Color(0xFF2CB5FF)
    val OsdBannerMid = Color(0xFF0084EB)
    val OsdBannerBottom = Color(0xFF0064CC)
    val OsdBarDark = Color(0xFF00129E)
    val OsdProgressTrack = Color(0xFF0048A8)
    val OsdProgressFill = Color(0xFF8EEAFF)

    val TextWhite = Color(0xFFFFFFFF)
    val TextSoft = Color(0xFFD6EEFF)
    val TextMuted = Color(0xFFAAD4FF)
    val TextBadgeDark = Color(0xFF001266)

    // Classic Sky remote 4-colour buttons
    val RemoteRed = Color(0xFFE62222)
    val RemoteGreen = Color(0xFF1BB83B)
    val RemoteYellow = Color(0xFFF5D400)
    val RemoteBlue = Color(0xFF1C84FF)

    val BackgroundBrush = Brush.verticalGradient(
        colorStops = arrayOf(
            0.0f to BgCyanTop,
            0.42f to BgSkyMid,
            1.0f to BgSkyBottom
        )
    )

    val OsdBannerBrush = Brush.verticalGradient(
        colorStops = arrayOf(
            0.0f to OsdBannerTop,
            0.55f to OsdBannerMid,
            1.0f to OsdBannerBottom
        )
    )
}

enum class SkyTab(val label: String) {
    WATCH("WATCH"),
    TV_GUIDE("TV GUIDE"),
    SEARCH("SEARCH"),
    SETTINGS("SETTINGS")
}

data class SkyNavigationCallbacks(
    val onOpenWatch: () -> Unit = {},
    val onOpenTvGuide: () -> Unit = {},
    val onOpenLibrary: () -> Unit = {},
    val onOpenSearch: () -> Unit = {},
    val onOpenSettings: () -> Unit = {}
)

val LocalSkyDigitalMode = compositionLocalOf { false }
val LocalSkyEpgMusicEnabled = compositionLocalOf { true }
val LocalSkyNavigation = compositionLocalOf { SkyNavigationCallbacks() }
