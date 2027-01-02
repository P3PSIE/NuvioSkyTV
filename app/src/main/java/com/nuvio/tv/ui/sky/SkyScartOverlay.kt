package com.nuvio.tv.ui.sky

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.delay
import kotlin.random.Random

val LocalRetruvioScartEnabled = compositionLocalOf { true }
val LocalRetruvioRetroAdsEnabled = compositionLocalOf { true }

private data class ScartBand(
    val yFraction: Float,
    val heightFraction: Float,
    val alpha: Float,
    val chromaOffsetPx: Float,
    val tintCyan: Boolean
)

private data class ScartSpeck(
    val xFraction: Float,
    val yFraction: Float,
    val widthFraction: Float,
    val alpha: Float,
    val bright: Boolean
)

private data class ScartGlitchFrame(
    val active: Boolean = false,
    val flickerAlpha: Float = 0f,
    val bands: List<ScartBand> = emptyList(),
    val specks: List<ScartSpeck> = emptyList()
)

/**
 * Menu-only analog SCART / CRT signal overlay.
 * Renders subtle CRT scanlines, a slow 50Hz UK mains hum bar, glass vignette,
 * and randomized brief loose-SCART interference bursts (horizontal tear bands,
 * PAL RGB chroma crosstalk hairlines, and tracking static speckles).
 *
 * Strictly non-interactive and only composed on menu routes (never during video playback).
 */
@Composable
fun SkyScartAnalogOverlay(
    modifier: Modifier = Modifier
) {
    val skin = LocalRetruvioSkin.current.skin
    val eraIntensity = remember(skin) {
        when (skin) {
            RetruvioBoxSkin.SKY_DIGITAL_90S -> 1.0f
            RetruvioBoxSkin.VIRGIN_MEDIA,
            RetruvioBoxSkin.FREEVIEW_PLAY,
            RetruvioBoxSkin.FREESAT -> 0.85f
            RetruvioBoxSkin.SKY_PLUS_HD_2010S -> 0.72f
            RetruvioBoxSkin.SKY_GLASS -> 0.55f
        }
    }

    // Slow 50Hz UK mains ground-loop hum bar drifting gently upwards
    val infiniteTransition = rememberInfiniteTransition(label = "scartHumBar")
    val humProgress by infiniteTransition.animateFloat(
        initialValue = 1.15f,
        targetValue = -0.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scartHumProgress"
    )

    var glitchFrame by remember { mutableStateOf(ScartGlitchFrame()) }

    LaunchedEffect(Unit) {
        val rng = Random(System.currentTimeMillis())
        // Brief initial SCART signal lock-in flicker so toggling on gives immediate feedback
        delay(350L)
        repeat(4) {
            glitchFrame = generateScartBurstFrame(rng, eraIntensity)
            delay(42L)
        }
        glitchFrame = ScartGlitchFrame()

        while (true) {
            // Randomized realistic interval between loose-SCART glitches (3.8s - 11.5s)
            val waitMs = rng.nextLong(3_800L, 11_500L)
            delay(waitMs)

            val frames = rng.nextInt(3, 8)
            val anchorY = rng.nextFloat() * 0.84f + 0.08f
            repeat(frames) {
                glitchFrame = generateScartBurstFrame(rng, eraIntensity, anchorY = anchorY)
                delay(rng.nextLong(32L, 58L))
            }
            glitchFrame = ScartGlitchFrame()

            // Occasional quick double-tap stutter like a loose 21-pin SCART plug
            if (rng.nextFloat() < 0.28f) {
                delay(rng.nextLong(90L, 210L))
                repeat(rng.nextInt(2, 4)) {
                    glitchFrame = generateScartBurstFrame(rng, eraIntensity, anchorY = anchorY)
                    delay(36L)
                }
                glitchFrame = ScartGlitchFrame()
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        // 1. Subtle CRT horizontal scanlines
        val scanlineStep = (h / 240f).coerceIn(3f, 5.5f)
        val scanlineAlpha = 0.055f * eraIntensity
        var y = 0f
        while (y < h) {
            drawRect(
                color = Color.Black.copy(alpha = scanlineAlpha),
                topLeft = Offset(0f, y),
                size = Size(w, 1.25f)
            )
            y += scanlineStep
        }

        // 2. Slow rolling 50Hz mains SCART hum bar
        val humCenterY = humProgress * h
        val humHeight = h * 0.11f
        val humTop = humCenterY - humHeight / 2f
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    Color.White.copy(alpha = 0.032f * eraIntensity),
                    Color.Black.copy(alpha = 0.042f * eraIntensity),
                    Color.Transparent
                ),
                startY = humTop,
                endY = humTop + humHeight
            ),
            topLeft = Offset(0f, humTop),
            size = Size(w, humHeight)
        )

        // 3. Soft CRT tube corner vignette
        drawRect(
            brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.0f to Color.Transparent,
                    0.68f to Color.Transparent,
                    1.0f to Color.Black.copy(alpha = 0.16f * eraIntensity)
                ),
                center = Offset(w / 2f, h / 2f),
                radius = maxOf(w, h) * 0.72f
            ),
            topLeft = Offset.Zero,
            size = size
        )

        // 4. Random SCART interference burst (horizontal sync tear, PAL chroma bleed & static snow)
        val frame = glitchFrame
        if (frame.active) {
            if (frame.flickerAlpha > 0f) {
                drawRect(
                    color = Color.White.copy(alpha = frame.flickerAlpha),
                    topLeft = Offset.Zero,
                    size = size
                )
            }

            frame.bands.forEach { band ->
                val bandY = band.yFraction * h
                val bandH = (band.heightFraction * h).coerceAtLeast(2f)

                // Main horizontal sync tear / static wash bar
                drawRect(
                    color = Color.White.copy(alpha = band.alpha),
                    topLeft = Offset(0f, bandY),
                    size = Size(w, bandH)
                )

                // Classic PAL/SCART RGB chroma crosstalk fringes
                val topChroma = if (band.tintCyan) Color(0xFF33F0FF) else Color(0xFFFF38A8)
                val bottomChroma = if (band.tintCyan) Color(0xFFFF38A8) else Color(0xFF33F0FF)
                drawRect(
                    color = topChroma.copy(alpha = (band.alpha * 1.35f).coerceAtMost(0.28f)),
                    topLeft = Offset(band.chromaOffsetPx, (bandY - 1.5f).coerceAtLeast(0f)),
                    size = Size(w, 1.8f)
                )
                drawRect(
                    color = bottomChroma.copy(alpha = (band.alpha * 1.15f).coerceAtMost(0.24f)),
                    topLeft = Offset(-band.chromaOffsetPx, bandY + bandH),
                    size = Size(w, 1.5f)
                )
            }

            // Analog tracking static speckles
            frame.specks.forEach { speck ->
                val sx = speck.xFraction * w
                val sy = speck.yFraction * h
                val sw = (speck.widthFraction * w).coerceIn(5f, 38f)
                drawRect(
                    color = if (speck.bright) {
                        Color.White.copy(alpha = speck.alpha)
                    } else {
                        Color.Black.copy(alpha = speck.alpha * 0.75f)
                    },
                    topLeft = Offset(sx, sy),
                    size = Size(sw, 2.2f)
                )
            }
        }
    }
}

private fun generateScartBurstFrame(
    rng: Random,
    eraIntensity: Float,
    anchorY: Float = rng.nextFloat() * 0.84f + 0.08f
): ScartGlitchFrame {
    val bandCount = rng.nextInt(1, 4)
    val bands = List(bandCount) { idx ->
        val y = if (idx == 0) {
            (anchorY + (rng.nextFloat() - 0.5f) * 0.07f).coerceIn(0.03f, 0.95f)
        } else {
            rng.nextFloat() * 0.92f + 0.04f
        }
        ScartBand(
            yFraction = y,
            heightFraction = rng.nextFloat() * 0.016f + 0.003f,
            alpha = (rng.nextFloat() * 0.11f + 0.05f) * eraIntensity,
            chromaOffsetPx = (rng.nextFloat() - 0.5f) * 14f,
            tintCyan = rng.nextBoolean()
        )
    }

    val speckCount = rng.nextInt(12, 26)
    val specks = List(speckCount) { idx ->
        val nearBand = idx < speckCount * 2 / 3
        val sy = if (nearBand) {
            (anchorY + (rng.nextFloat() - 0.5f) * 0.14f).coerceIn(0.01f, 0.98f)
        } else {
            rng.nextFloat()
        }
        ScartSpeck(
            xFraction = rng.nextFloat() * 0.95f,
            yFraction = sy,
            widthFraction = rng.nextFloat() * 0.022f + 0.004f,
            alpha = (rng.nextFloat() * 0.28f + 0.10f) * eraIntensity,
            bright = rng.nextFloat() > 0.25f
        )
    }

    return ScartGlitchFrame(
        active = true,
        flickerAlpha = if (rng.nextFloat() < 0.35f) 0.028f * eraIntensity else 0f,
        bands = bands,
        specks = specks
    )
}
