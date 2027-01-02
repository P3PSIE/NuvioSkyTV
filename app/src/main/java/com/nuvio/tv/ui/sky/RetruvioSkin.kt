package com.nuvio.tv.ui.sky

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nuvio.tv.ui.theme.ThemeColorPalette

/**
 * Selectable UK Set-Top Box UI Skins for Retruvio.
 */
enum class RetruvioBoxSkin(
    val displayName: String,
    val eraLabel: String,
    val description: String
) {
    SKY_DIGITAL_90S(
        displayName = "Sky Digital",
        eraLabel = "90s–00s",
        description = "Classic royal-blue & cyan numbered EPG with bright yellow focus bar"
    ),
    SKY_PLUS_HD_2010S(
        displayName = "Sky+ HD",
        eraLabel = "2000s–2010s",
        description = "Deep midnight-navy Darwin EPG with brushed steel chrome & golden highlight"
    ),
    SKY_GLASS(
        displayName = "Sky Glass",
        eraLabel = "2020s",
        description = "Sleek obsidian glass UI with prismatic spectrum bar & crisp white focus cards"
    ),
    VIRGIN_MEDIA(
        displayName = "Virgin Media",
        eraLabel = "TiVo / V6",
        description = "Velvet crimson-black TiVo interface with signature Virgin Red highlight bars"
    ),
    FREEVIEW_PLAY(
        displayName = "Freeview Play",
        eraLabel = "UK TV",
        description = "Crisp charcoal broadcast guide with electric Freeview magenta-pink highlights"
    ),
    FREESAT(
        displayName = "Freesat",
        eraLabel = "Satellite",
        description = "Deep royal plum-purple satellite guide with vivid Freesat turquoise accents"
    )
}

@Immutable
data class RetruvioSkinSpec(
    val skin: RetruvioBoxSkin,
    val headerTop: Color,
    val headerBottom: Color,
    val headerRule: Color,
    val headerSpectrumColors: List<Color>? = null, // Sky Glass rainbow strip
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,
    val panelFill: Color,
    val panelBorder: Color,
    val rowTop: Color,
    val rowBottom: Color,
    val rowDivider: Color,
    val focusTop: Color,
    val focusBottom: Color,
    val focusText: Color,
    val focusBorder: Color,
    val osdTop: Color,
    val osdMid: Color,
    val osdBottom: Color,
    val osdBarDark: Color,
    val osdProgressTrack: Color,
    val osdProgressFill: Color,
    val textPrimary: Color,
    val textSoft: Color,
    val textMuted: Color,
    val pageCounterColor: Color,
    val badgeBg: Color,
    val badgeText: Color,
    val accentHighlight: Color,
    val cornerRadius: Dp,
    val panelRadius: Dp,
    val tabRadius: Dp,
    val pillRadius: Dp,
    val watchTabLabel: String = "WATCH",
    val guideTabLabel: String = "TV GUIDE",
    val searchTabLabel: String = "SEARCH",
    val settingsTabLabel: String = "SETTINGS"
) {
    val backgroundBrush: Brush
        get() = Brush.verticalGradient(
            colorStops = arrayOf(
                0.0f to bgTop,
                0.42f to bgMid,
                1.0f to bgBottom
            )
        )

    val headerBrush: Brush
        get() = Brush.verticalGradient(listOf(headerTop, headerBottom))

    val osdBannerBrush: Brush
        get() = Brush.verticalGradient(
            colorStops = arrayOf(
                0.0f to osdTop,
                0.55f to osdMid,
                1.0f to osdBottom
            )
        )

    val rowBrush: Brush
        get() = Brush.verticalGradient(listOf(rowTop, rowBottom))

    val focusBrush: Brush
        get() = Brush.verticalGradient(listOf(focusTop, focusBottom))

    fun toNuvioThemePalette(): ThemeColorPalette = ThemeColorPalette(
        secondary = focusBottom,
        secondaryVariant = accentHighlight,
        onSecondary = focusText,
        onSecondaryVariant = focusText,
        accentGradient = headerSpectrumColors ?: listOf(focusBottom, accentHighlight),
        focusRing = focusBottom,
        focusRingGradient = headerSpectrumColors ?: listOf(focusBottom, Color.White),
        focusBackground = rowTop,
        background = bgBottom,
        backgroundElevated = panelFill,
        backgroundCard = rowTop,
        surface = panelFill,
        surfaceVariant = rowBottom,
        panel = headerBottom,
        field = headerTop,
        menu = headerBottom,
        modal = osdMid
    )
}

object RetruvioSkins {
    val SkyDigital90s = RetruvioSkinSpec(
        skin = RetruvioBoxSkin.SKY_DIGITAL_90S,
        headerTop = Color(0xFF000868),
        headerBottom = Color(0xFF000C8C),
        headerRule = Color(0xFF66CCFF),
        bgTop = Color(0xFFA8EDFF),
        bgMid = Color(0xFF55C4FF),
        bgBottom = Color(0xFF0076F0),
        panelFill = Color(0xFF0013A6),
        panelBorder = Color(0xFF66CCFF),
        rowTop = Color(0xFF0014A8),
        rowBottom = Color(0xFF001090),
        rowDivider = Color(0xFF5EC4FF),
        focusTop = Color(0xFFFFF899),
        focusBottom = Color(0xFFFFF04D),
        focusText = Color(0xFF00105C),
        focusBorder = Color.White,
        osdTop = Color(0xFF2CB5FF),
        osdMid = Color(0xFF0084EB),
        osdBottom = Color(0xFF0064CC),
        osdBarDark = Color(0xFF00129E),
        osdProgressTrack = Color(0xFF0048A8),
        osdProgressFill = Color(0xFF8EEAFF),
        textPrimary = Color.White,
        textSoft = Color(0xFFD6EEFF),
        textMuted = Color(0xFFAAD4FF),
        pageCounterColor = Color(0xFF00105C),
        badgeBg = Color(0xFFFFF04D),
        badgeText = Color(0xFF001266),
        accentHighlight = Color(0xFFFFF04D),
        cornerRadius = 0.dp,
        panelRadius = 0.dp,
        tabRadius = 0.dp,
        pillRadius = 0.dp
    )

    val SkyPlusHd2010s = RetruvioSkinSpec(
        skin = RetruvioBoxSkin.SKY_PLUS_HD_2010S,
        headerTop = Color(0xFF06112B),
        headerBottom = Color(0xFF0D2352),
        headerRule = Color(0xFF39B4FF),
        bgTop = Color(0xFF0A1D45),
        bgMid = Color(0xFF10306E),
        bgBottom = Color(0xFF081838),
        panelFill = Color(0xFF0B1F4A),
        panelBorder = Color(0xFF42A5F5),
        rowTop = Color(0xFF102A61),
        rowBottom = Color(0xFF0A1E47),
        rowDivider = Color(0xFF2B67B3),
        focusTop = Color(0xFFFFE45E),
        focusBottom = Color(0xFFFFC107),
        focusText = Color(0xFF06122E),
        focusBorder = Color(0xFFFFF8CC),
        osdTop = Color(0xFF15458E),
        osdMid = Color(0xFF0D316B),
        osdBottom = Color(0xFF08214D),
        osdBarDark = Color(0xFF051330),
        osdProgressTrack = Color(0xFF041A3D),
        osdProgressFill = Color(0xFF38C6FF),
        textPrimary = Color.White,
        textSoft = Color(0xFFC7E0FF),
        textMuted = Color(0xFF88B4E8),
        pageCounterColor = Color(0xFFC7E0FF),
        badgeBg = Color(0xFFFFC819),
        badgeText = Color(0xFF06122E),
        accentHighlight = Color(0xFF38C6FF),
        cornerRadius = 4.dp,
        panelRadius = 6.dp,
        tabRadius = 4.dp,
        pillRadius = 4.dp,
        watchTabLabel = "PLANNER",
        guideTabLabel = "TV GUIDE"
    )

    val SkyGlass = RetruvioSkinSpec(
        skin = RetruvioBoxSkin.SKY_GLASS,
        headerTop = Color(0xFF080B14),
        headerBottom = Color(0xFF111729),
        headerRule = Color(0xFF00D4FF),
        headerSpectrumColors = listOf(
            Color(0xFF00D4FF),
            Color(0xFF6B5BFF),
            Color(0xFFFF2E93),
            Color(0xFFFF8A00)
        ),
        bgTop = Color(0xFF0B1020),
        bgMid = Color(0xFF141C33),
        bgBottom = Color(0xFF090C16),
        panelFill = Color(0xFF151E36),
        panelBorder = Color(0xFF3B4F7A),
        rowTop = Color(0xFF1A2542),
        rowBottom = Color(0xFF131C33),
        rowDivider = Color(0xFF2B3B61),
        focusTop = Color(0xFFFFFFFF),
        focusBottom = Color(0xFFEAF6FF),
        focusText = Color(0xFF0A0F1F),
        focusBorder = Color(0xFF00D4FF),
        osdTop = Color(0xFF1B2746),
        osdMid = Color(0xFF121A30),
        osdBottom = Color(0xFF0C1222),
        osdBarDark = Color(0xFF080C17),
        osdProgressTrack = Color(0xFF253252),
        osdProgressFill = Color(0xFF00D4FF),
        textPrimary = Color.White,
        textSoft = Color(0xFFD2DDF5),
        textMuted = Color(0xFF8C9EC2),
        pageCounterColor = Color(0xFFD2DDF5),
        badgeBg = Color(0xFF00D4FF),
        badgeText = Color(0xFF080C17),
        accentHighlight = Color(0xFF00D4FF),
        cornerRadius = 10.dp,
        panelRadius = 12.dp,
        tabRadius = 10.dp,
        pillRadius = 18.dp,
        watchTabLabel = "HOME",
        guideTabLabel = "TV GUIDE"
    )

    val VirginMedia = RetruvioSkinSpec(
        skin = RetruvioBoxSkin.VIRGIN_MEDIA,
        headerTop = Color(0xFF8A0010),
        headerBottom = Color(0xFFC80019),
        headerRule = Color(0xFFFF4D62),
        bgTop = Color(0xFF1D090F),
        bgMid = Color(0xFF2C0D16),
        bgBottom = Color(0xFF12060A),
        panelFill = Color(0xFF240B13),
        panelBorder = Color(0xFFE10A24),
        rowTop = Color(0xFF31101A),
        rowBottom = Color(0xFF240A12),
        rowDivider = Color(0xFF6B1E32),
        focusTop = Color(0xFFFF243E),
        focusBottom = Color(0xFFD9001B),
        focusText = Color.White,
        focusBorder = Color.White,
        osdTop = Color(0xFF3D101D),
        osdMid = Color(0xFF2A0A14),
        osdBottom = Color(0xFF1A060C),
        osdBarDark = Color(0xFF120408),
        osdProgressTrack = Color(0xFF4D1827),
        osdProgressFill = Color(0xFFFF1F3A),
        textPrimary = Color.White,
        textSoft = Color(0xFFFAD7DE),
        textMuted = Color(0xFFD49AA8),
        pageCounterColor = Color(0xFFFAD7DE),
        badgeBg = Color(0xFFFF1F3A),
        badgeText = Color.White,
        accentHighlight = Color(0xFFFF334B),
        cornerRadius = 6.dp,
        panelRadius = 8.dp,
        tabRadius = 6.dp,
        pillRadius = 8.dp,
        watchTabLabel = "MY SHOWS",
        guideTabLabel = "TV GUIDE"
    )

    val FreeviewPlay = RetruvioSkinSpec(
        skin = RetruvioBoxSkin.FREEVIEW_PLAY,
        headerTop = Color(0xFF12141E),
        headerBottom = Color(0xFF1B1E2E),
        headerRule = Color(0xFFE6007E),
        bgTop = Color(0xFF141724),
        bgMid = Color(0xFF1D2234),
        bgBottom = Color(0xFF10131E),
        panelFill = Color(0xFF1C2032),
        panelBorder = Color(0xFFE6007E),
        rowTop = Color(0xFF252A40),
        rowBottom = Color(0xFF1E2235),
        rowDivider = Color(0xFF3A4161),
        focusTop = Color(0xFFFF1A94),
        focusBottom = Color(0xFFE6007E),
        focusText = Color.White,
        focusBorder = Color.White,
        osdTop = Color(0xFF242A40),
        osdMid = Color(0xFF1B2032),
        osdBottom = Color(0xFF141726),
        osdBarDark = Color(0xFF0E101B),
        osdProgressTrack = Color(0xFF313854),
        osdProgressFill = Color(0xFFE6007E),
        textPrimary = Color.White,
        textSoft = Color(0xFFE3E8F7),
        textMuted = Color(0xFF9EA8C7),
        pageCounterColor = Color(0xFFE3E8F7),
        badgeBg = Color(0xFFE6007E),
        badgeText = Color.White,
        accentHighlight = Color(0xFF00C8FF),
        cornerRadius = 5.dp,
        panelRadius = 6.dp,
        tabRadius = 5.dp,
        pillRadius = 6.dp,
        watchTabLabel = "EXPLORE",
        guideTabLabel = "TV GUIDE"
    )

    val Freesat = RetruvioSkinSpec(
        skin = RetruvioBoxSkin.FREESAT,
        headerTop = Color(0xFF1B0A38),
        headerBottom = Color(0xFF2B1157),
        headerRule = Color(0xFF00E0B8),
        bgTop = Color(0xFF200C42),
        bgMid = Color(0xFF301461),
        bgBottom = Color(0xFF15082C),
        panelFill = Color(0xFF281052),
        panelBorder = Color(0xFF00E0B8),
        rowTop = Color(0xFF37186E),
        rowBottom = Color(0xFF2B1259),
        rowDivider = Color(0xFF563096),
        focusTop = Color(0xFF33FFD8),
        focusBottom = Color(0xFF00D6AE),
        focusText = Color(0xFF140729),
        focusBorder = Color.White,
        osdTop = Color(0xFF3B1A75),
        osdMid = Color(0xFF2A1157),
        osdBottom = Color(0xFF1B0A3B),
        osdBarDark = Color(0xFF13072A),
        osdProgressTrack = Color(0xFF472585),
        osdProgressFill = Color(0xFF00E0B8),
        textPrimary = Color.White,
        textSoft = Color(0xFFE4D6FF),
        textMuted = Color(0xFFB59AE0),
        pageCounterColor = Color(0xFFE4D6FF),
        badgeBg = Color(0xFF00E0B8),
        badgeText = Color(0xFF140729),
        accentHighlight = Color(0xFF00E0B8),
        cornerRadius = 7.dp,
        panelRadius = 8.dp,
        tabRadius = 7.dp,
        pillRadius = 8.dp,
        watchTabLabel = "ON DEMAND",
        guideTabLabel = "TV GUIDE"
    )

    fun specFor(skin: RetruvioBoxSkin): RetruvioSkinSpec = when (skin) {
        RetruvioBoxSkin.SKY_DIGITAL_90S -> SkyDigital90s
        RetruvioBoxSkin.SKY_PLUS_HD_2010S -> SkyPlusHd2010s
        RetruvioBoxSkin.SKY_GLASS -> SkyGlass
        RetruvioBoxSkin.VIRGIN_MEDIA -> VirginMedia
        RetruvioBoxSkin.FREEVIEW_PLAY -> FreeviewPlay
        RetruvioBoxSkin.FREESAT -> Freesat
    }
}

val LocalRetruvioSkin = compositionLocalOf { RetruvioSkins.SkyDigital90s }
