package com.nuvio.tv.ui.sky

import androidx.annotation.DrawableRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.nuvio.tv.R
import kotlinx.coroutines.delay
import kotlin.random.Random

private data class RetroTvAd(
    @DrawableRes val drawableRes: Int,
    val channelTag: String,
    val headline: String,
    val tickerLine: String
)

private val RetroUkTvAds = listOf(
    RetroTvAd(
        drawableRes = R.drawable.retro_ad_teletext_holidays,
        channelTag = "P.500 · TELE-DEALS",
        headline = "Last-Minute Sun Holidays from £149",
        tickerLine = "TELETEXT P.500 · MAJORCA 7 NIGHTS £149 · ABTA PROTECTED"
    ),
    RetroTvAd(
        drawableRes = R.drawable.retro_ad_dialup_56k,
        channelTag = "AD · SUPERNET 56K",
        headline = "Unlimited 56K Dial-Up · Free CD-ROM",
        tickerLine = "SURF FROM 1p/MIN AFTER 6PM · NO CONTRACT · PLUG INTO PHONE LINE"
    ),
    RetroTvAd(
        drawableRes = R.drawable.retro_ad_vhs_rental,
        channelTag = "CH 701 · VIDEO NIGHT",
        headline = "Friday Night VHS · 2 New Releases £5",
        tickerLine = "MEGA VIDEO NIGHTS · OPEN UNTIL 10PM · BE KIND, PLEASE REWIND"
    ),
    RetroTvAd(
        drawableRes = R.drawable.retro_ad_ringtones,
        channelTag = "CH 460 · TONE ZONE",
        headline = "Polyphonic Ringtones · Text 'TUNE' to 80800",
        tickerLine = "COMPATIBLE WITH ALL NOKIA & MOTOROLA HANDSETS · £1.50/MSG"
    ),
    RetroTvAd(
        drawableRes = R.drawable.retro_ad_digital_switch,
        channelTag = "UKTV · PUBLIC INFO",
        headline = "Digital Broadcast Switchover Guide",
        tickerLine = "CHECK YOUR AERIAL & SCART LEAD · TUNING IN ACROSS THE UK"
    ),
    RetroTvAd(
        drawableRes = R.drawable.retro_ad_interactive_games,
        channelTag = "ACTIVE · CH 999",
        headline = "Interactive TV Games · Play With Your Remote",
        tickerLine = "PRESS RED FOR PUZZLES, QUIZ & ARCADE CLASSICS · 50p PER SESSION"
    )
)

/**
 * Era-authentic rotating 90s–00s UK TV commercial & EPG promo monitor card.
 * Intentionally non-focusable so remote D-pad navigation stays locked to the EPG rows.
 */
@Composable
fun SkyRetroAdMonitorCard(
    modifier: Modifier = Modifier
) {
    val skin = LocalRetruvioSkin.current
    val scartEnabled = LocalRetruvioScartEnabled.current
    val panelShape = RoundedCornerShape(skin.panelRadius)
    val screenShape = RoundedCornerShape(skin.cornerRadius.coerceAtLeast(2.dp))

    var adIndex by remember { mutableIntStateOf(Random.nextInt(RetroUkTvAds.size)) }
    var switchingStatic by remember { mutableStateOf(false) }
    var liveDotOn by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(11_500L)
            if (scartEnabled) {
                switchingStatic = true
                delay(150L)
            }
            adIndex = (adIndex + 1) % RetroUkTvAds.size
            if (scartEnabled) {
                delay(110L)
                switchingStatic = false
            }
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(900L)
            liveDotOn = !liveDotOn
        }
    }

    val currentAd = RetroUkTvAds[adIndex]

    Column(
        modifier = modifier
            .background(skin.panelFill, panelShape)
            .border(1.5.dp, skin.panelBorder.copy(alpha = 0.9f), panelShape)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Top EPG Ad Monitor Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(skin.headerBrush, RoundedCornerShape(skin.cornerRadius.coerceAtLeast(2.dp)))
                .padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(if (liveDotOn) skin.accentHighlight else skin.accentHighlight.copy(alpha = 0.35f))
                )
                Text(
                    text = currentAd.channelTag,
                    color = skin.textPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.7.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = "AD ${adIndex + 1}/${RetroUkTvAds.size}",
                color = skin.accentHighlight,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.6.sp
            )
        }

        // 4:3 CRT / Mini-TV Ad Window
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 3f)
                .clip(screenShape)
                .background(Color.Black)
                .border(1.5.dp, skin.headerRule.copy(alpha = 0.85f), screenShape)
        ) {
            Crossfade(
                targetState = currentAd,
                animationSpec = tween(durationMillis = 360),
                label = "retroAdCrossfade"
            ) { ad ->
                Image(
                    painter = painterResource(id = ad.drawableRes),
                    contentDescription = ad.headline,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Subtle CRT curved glass reflection sheen + broadcast corner tag
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to Color.White.copy(alpha = 0.09f),
                                0.22f to Color.Transparent,
                                0.82f to Color.Transparent,
                                1.0f to Color.Black.copy(alpha = 0.28f)
                            )
                        )
                    )
            )

            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .background(Color.Black.copy(alpha = 0.68f), RoundedCornerShape(2.dp))
                    .padding(horizontal = 5.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "ADVERTISEMENT",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
            }

            // Brief analog channel-switch static flash when SCART artifacts are enabled
            if (switchingStatic) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val rng = Random(System.nanoTime())
                    drawRect(Color(0x8810141A))
                    val rows = 26
                    val rowH = size.height / rows
                    for (r in 0 until rows) {
                        val alpha = rng.nextFloat() * 0.45f + 0.12f
                        drawRect(
                            color = if (rng.nextBoolean()) Color.White.copy(alpha = alpha) else Color(0xFF4BE8FF).copy(alpha = alpha * 0.6f),
                            topLeft = Offset(0f, r * rowH),
                            size = Size(size.width, (rowH * 0.65f).coerceAtLeast(2f))
                        )
                    }
                }
            }
        }

        // Era Promo Headline + Teletext-style Ticker Strip
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = currentAd.headline,
                color = skin.textPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(skin.osdBarDark, RoundedCornerShape(skin.cornerRadius.coerceAtLeast(2.dp)))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = currentAd.tickerLine,
                    color = skin.accentHighlight,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.4.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Nostalgic Digibox Signal Quality / SCART Lock bar + rotation pips
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (scartEnabled) "SCART RGB · LOCK OK" else "HDMI HD · LOCK OK",
                    color = skin.textMuted,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
                Box(
                    modifier = Modifier
                        .width(42.dp)
                        .height(5.dp)
                        .background(skin.osdProgressTrack, RoundedCornerShape(2.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.84f)
                            .height(5.dp)
                            .background(skin.osdProgressFill, RoundedCornerShape(2.dp))
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                RetroUkTvAds.indices.forEach { i ->
                    Box(
                        modifier = Modifier
                            .size(width = if (i == adIndex) 12.dp else 5.dp, height = 5.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(
                                if (i == adIndex) skin.accentHighlight
                                else skin.textMuted.copy(alpha = 0.35f)
                            )
                    )
                }
            }
        }
    }
}
