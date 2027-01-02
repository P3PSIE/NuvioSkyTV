package com.nuvio.tv.ui.sky

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin

/**
 * Pure-Kotlin PCM sound effect synthesizer for authentic UK Set-Top Box UI sounds.
 * Pre-renders the iconic Virgin Media TiVo sounds (warm upward "bloop" on move,
 * bright resonant two-tone "boing / ba-ding" on select, soft downward "bwoop" on back,
 * and low double-thud on edge bump) with zero external audio assets.
 */
object SkyBoxSfxPlayer {
    private const val SAMPLE_RATE = 24_000
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val movePcm: ShortArray by lazy { renderMoveBloop() }
    private val selectPcm: ShortArray by lazy { renderSelectBoing() }
    private val backPcm: ShortArray by lazy { renderBackBwoop() }
    private val bumpPcm: ShortArray by lazy { renderEdgeBump() }

    fun playMoveIfVirgin(skin: RetruvioBoxSkin) {
        if (skin == RetruvioBoxSkin.VIRGIN_MEDIA) playSamples(movePcm)
    }

    fun playSelectIfVirgin(skin: RetruvioBoxSkin) {
        if (skin == RetruvioBoxSkin.VIRGIN_MEDIA) playSamples(selectPcm)
    }

    fun playBackIfVirgin(skin: RetruvioBoxSkin) {
        if (skin == RetruvioBoxSkin.VIRGIN_MEDIA) playSamples(backPcm)
    }

    fun playBumpIfVirgin(skin: RetruvioBoxSkin) {
        if (skin == RetruvioBoxSkin.VIRGIN_MEDIA) playSamples(bumpPcm)
    }

    private fun playSamples(pcm: ShortArray) {
        scope.launch {
            runCatching {
                val byteLen = pcm.size * 2
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(byteLen)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.play()
                val durationMs = ((pcm.size.toLong() * 1000L) / SAMPLE_RATE) + 40L
                Thread.sleep(durationMs)
                track.stop()
                track.release()
            }
        }
    }

    /** Iconic TiVo navigation "bloop!" (285Hz -> 435Hz -> 380Hz rounded sine glide) */
    private fun renderMoveBloop(): ShortArray {
        val durSec = 0.082
        val count = (SAMPLE_RATE * durSec).toInt()
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val freq = if (t < 0.048) {
                285.0 * (435.0 / 285.0).pow(t / 0.048)
            } else {
                435.0 * (380.0 / 435.0).pow((t - 0.048) / 0.034)
            }
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val attack = (t / 0.008).coerceIn(0.0, 1.0)
            val decay = exp(-t * 36.0)
            val sample = (sin(phase) * 0.85 + sin(phase * 2.0) * 0.15) * attack * decay * 0.42
            out[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    /** Iconic TiVo select / OK "ba-ding / boing!" (bright two-tone chime) */
    private fun renderSelectBoing(): ShortArray {
        val durSec = 0.19
        val count = (SAMPLE_RATE * durSec).toInt()
        val out = ShortArray(count)
        var phase1 = 0.0
        var phase2 = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            var mix = 0.0

            // Tone 1: 440Hz -> 587.33Hz
            if (t < 0.095) {
                val f1 = 440.0 * (587.33 / 440.0).pow((t / 0.055).coerceIn(0.0, 1.0))
                phase1 += 2.0 * PI * f1 / SAMPLE_RATE
                val env1 = (t / 0.009).coerceIn(0.0, 1.0) * exp(-t * 28.0)
                mix += (sin(phase1) * 0.78 + sin(phase1 * 2.0) * 0.22) * env1 * 0.40
            }

            // Tone 2: 587.33Hz -> 783.99Hz starting at 42ms
            if (t >= 0.042) {
                val t2 = t - 0.042
                val f2 = 587.33 * (783.99 / 587.33).pow((t2 / 0.07).coerceIn(0.0, 1.0))
                phase2 += 2.0 * PI * f2 / SAMPLE_RATE
                val env2 = (t2 / 0.009).coerceIn(0.0, 1.0) * exp(-t2 * 22.0)
                mix += (sin(phase2) * 0.8 + sin(phase2 * 2.0) * 0.2) * env2 * 0.36
            }

            out[i] = (mix * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    /** Iconic TiVo back "bwoop" (warm downward sweep 440Hz -> 225Hz) */
    private fun renderBackBwoop(): ShortArray {
        val durSec = 0.095
        val count = (SAMPLE_RATE * durSec).toInt()
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val freq = 440.0 * (225.0 / 440.0).pow((t / 0.088).coerceIn(0.0, 1.0))
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val env = (t / 0.008).coerceIn(0.0, 1.0) * exp(-t * 30.0)
            val sample = sin(phase) * env * 0.38
            out[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    /** Iconic TiVo edge bump double-thud */
    private fun renderEdgeBump(): ShortArray {
        val durSec = 0.14
        val count = (SAMPLE_RATE * durSec).toInt()
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val localT = if (t < 0.068) t else t - 0.068
            val freq = 165.0 * (105.0 / 165.0).pow((localT / 0.055).coerceIn(0.0, 1.0))
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val env = (localT / 0.006).coerceIn(0.0, 1.0) * exp(-localT * 42.0)
            val sample = sin(phase) * env * 0.42
            out[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }
}
