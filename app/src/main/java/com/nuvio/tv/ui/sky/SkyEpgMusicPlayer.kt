package com.nuvio.tv.ui.sky

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Pure-Kotlin ambient background synthesizer evoking classic late-90s / 2000s UK Sky Digital EPG
 * lounge music (warm Rhodes electric piano voicings + gentle string pad + soft pentatonic plucks).
 * Automatically starts/stops based on menu visibility and pauses during video playback.
 */
object SkyEpgMusicPlayer {
    private const val TAG = "SkyEpgMusic"
    private const val SAMPLE_RATE = 22050
    private val running = AtomicBoolean(false)
    @Volatile
    private var workerThread: Thread? = null

    // Dreamy Sky-Digital-inspired 8-bar chill chord progression (Hz):
    // Bar 1-2: Dmaj9  | Bar 3-4: Bm9 | Bar 5-6: Gmaj9 | Bar 7-8: Asus4 -> A7add9
    private val chordProgression = arrayOf(
        doubleArrayOf(146.83, 220.00, 277.18, 329.63, 369.99), // Dmaj9
        doubleArrayOf(146.83, 220.00, 277.18, 329.63, 440.00), // Dmaj9 (voicing 2)
        doubleArrayOf(123.47, 185.00, 220.00, 277.18, 293.66), // Bm9
        doubleArrayOf(123.47, 185.00, 246.94, 293.66, 369.99), // Bm7
        doubleArrayOf(98.00, 146.83, 196.00, 246.94, 329.63),  // Gmaj9
        doubleArrayOf(98.00, 146.83, 220.00, 246.94, 369.99),  // Gmaj7
        doubleArrayOf(110.00, 164.81, 220.00, 293.66, 329.63), // Asus4
        doubleArrayOf(110.00, 164.81, 220.00, 277.18, 329.63)  // A6/9
    )

    // Gentle high bell / Rhodes sparkle melody notes (D major pentatonic)
    private val sparkleNotes = doubleArrayOf(
        587.33, 659.25, 739.99, 880.00, 739.99, 659.25, 587.33, 493.88,
        587.33, 739.99, 880.00, 1174.66, 880.00, 739.99, 659.25, 587.33
    )

    @Synchronized
    fun setPlaying(shouldPlay: Boolean) {
        if (shouldPlay) start() else stop()
    }

    @Synchronized
    private fun start() {
        if (running.get()) return
        running.set(true)
        val thread = Thread({
            renderLoop()
        }, "SkyEpgMusicSynth").apply {
            isDaemon = true
            priority = Thread.MIN_PRIORITY + 1
        }
        workerThread = thread
        thread.start()
    }

    @Synchronized
    fun stop() {
        running.set(false)
        workerThread?.interrupt()
        workerThread = null
    }

    private fun renderLoop() {
        var track: AudioTrack? = null
        try {
            val minBuf = AudioTrack.getMinBufferSize(
                SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_STEREO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(4096)

            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()

            val audioFormat = AudioFormat.Builder()
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setSampleRate(SAMPLE_RATE)
                .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                .build()

            track = AudioTrack.Builder()
                .setAudioAttributes(audioAttributes)
                .setAudioFormat(audioFormat)
                .setBufferSizeInBytes(minBuf * 2)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()

            track.play()

            val chunkFrames = 1024
            val pcm = ShortArray(chunkFrames * 2)
            val barDurationSec = 3.2 // Relaxed 75 BPM 4/4 feel
            val stepDurationSec = 0.8 // Soft 8th/quarter shimmer pluck
            var sampleIndex = 0L
            val masterGain = 0.14 // Gentle, unobtrusive EPG background level

            while (running.get()) {
                for (i in 0 until chunkFrames) {
                    val t = sampleIndex.toDouble() / SAMPLE_RATE.toDouble()
                    val fadeIn = (t / 1.5).coerceIn(0.0, 1.0)

                    val barPos = t / barDurationSec
                    val barIdx = (barPos.toInt()) % chordProgression.size
                    val barFrac = barPos - barPos.toInt()
                    val chord = chordProgression[barIdx]

                    // Soft envelope per bar so chords breathe smoothly like a 90s ROMpler pad
                    val padEnv = sin(PI * barFrac).coerceIn(0.18, 1.0)
                    // Rhodes percussive bell attack on bar start
                    val rhodesEnv = exp(-barFrac * 2.8)

                    var left = 0.0
                    var right = 0.0

                    // Lush warm string pad + Rhodes electric piano chord voices
                    for (v in chord.indices) {
                        val freq = chord[v]
                        val detune = 1.0 + (if (v % 2 == 0) 0.0018 else -0.0018)
                        val phaseL = 2.0 * PI * freq * t
                        val phaseR = 2.0 * PI * (freq * detune) * t

                        // Warm sine + subtle 2nd harmonic Rhodes tine
                        val padL = sin(phaseL) * 0.72 + sin(phaseL * 2.0) * 0.14 * rhodesEnv
                        val padR = sin(phaseR) * 0.72 + sin(phaseR * 2.0) * 0.14 * rhodesEnv
                        val weight = if (v == 0) 0.28 else 0.18
                        left += padL * weight * (0.55 * padEnv + 0.45 * rhodesEnv)
                        right += padR * weight * (0.55 * padEnv + 0.45 * rhodesEnv)
                    }

                    // Subtle stereo chorus sparkle pluck (classic Sky Guide vibe)
                    val stepPos = t / stepDurationSec
                    val stepIdx = (stepPos.toInt()) % sparkleNotes.size
                    val stepFrac = stepPos - stepPos.toInt()
                    // Rest on every 4th beat for airy feel
                    if (stepIdx % 4 != 3) {
                        val pluckFreq = sparkleNotes[stepIdx]
                        val pluckEnv = exp(-stepFrac * 5.2) * (1.0 - exp(-stepFrac * 45.0))
                        val pluck = (sin(2.0 * PI * pluckFreq * t) +
                            0.25 * sin(2.0 * PI * pluckFreq * 2.0 * t) * exp(-stepFrac * 9.0)) *
                            pluckEnv * 0.16
                        val panL = if (stepIdx % 2 == 0) 0.65 else 0.35
                        left += pluck * panL
                        right += pluck * (1.0 - panL)
                    }

                    // Subtle warm sub-bass pulse
                    val bassFreq = chord[0] * 0.5
                    val bassEnv = 0.65 + 0.35 * sin(2.0 * PI * barFrac)
                    val bass = sin(2.0 * PI * bassFreq * t) * 0.16 * bassEnv
                    left += bass
                    right += bass

                    val outL = (left * masterGain * fadeIn).coerceIn(-0.95, 0.95)
                    val outR = (right * masterGain * fadeIn).coerceIn(-0.95, 0.95)

                    pcm[i * 2] = (outL * Short.MAX_VALUE).toInt().toShort()
                    pcm[i * 2 + 1] = (outR * Short.MAX_VALUE).toInt().toShort()
                    sampleIndex++
                }

                if (!running.get()) break
                val written = track.write(pcm, 0, pcm.size)
                if (written < 0) break
            }
        } catch (_: InterruptedException) {
            // Normal shutdown
        } catch (t: Throwable) {
            Log.w(TAG, "Sky EPG synth stopped: ${t.message}")
        } finally {
            runCatching { track?.pause() }
            runCatching { track?.flush() }
            runCatching { track?.stop() }
            runCatching { track?.release() }
        }
    }
}
