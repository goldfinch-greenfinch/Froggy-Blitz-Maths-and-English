package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Lightweight, zero-asset synthesized sound effects player using Android AudioTrack.
 * Generates warm, gentle marimba-style tones suitable for young learners.
 */
class SoundEffectsPlayer {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    @Volatile
    var isEnabled: Boolean = true

    fun shutdown() {
        scope.cancel()
    }

    fun playTap() {
        if (!isEnabled) return
        playSequence(listOf(ToneNote(520.0, 40, 0.14)))
    }

    fun playCorrect(streak: Int = 1) {
        if (!isEnabled) return
        val shift = (streak.coerceAtMost(6) - 1) * 28.0
        playSequence(
            listOf(
                ToneNote(523.25 + shift, 85, 0.24),
                ToneNote(659.25 + shift, 125, 0.28)
            )
        )
    }

    fun playWrong() {
        if (!isEnabled) return
        playSequence(
            listOf(
                ToneNote(310.0, 100, 0.18),
                ToneNote(255.0, 140, 0.16)
            )
        )
    }

    fun playAchievement() {
        if (!isEnabled) return
        playSequence(
            listOf(
                ToneNote(523.25, 90, 0.26),
                ToneNote(659.25, 90, 0.26),
                ToneNote(783.99, 100, 0.28),
                ToneNote(1046.50, 220, 0.30)
            )
        )
    }

    fun playSessionFinish() {
        if (!isEnabled) return
        playSequence(
            listOf(
                ToneNote(440.0, 90, 0.22),
                ToneNote(554.37, 90, 0.24),
                ToneNote(659.25, 110, 0.26),
                ToneNote(880.0, 240, 0.28)
            )
        )
    }

    fun playStarCollect(count: Int = 1) {
        if (!isEnabled) return
        val notes = if (count >= 5) {
            listOf(
                ToneNote(783.99, 65, 0.22),
                ToneNote(987.77, 65, 0.24),
                ToneNote(1174.66, 70, 0.26),
                ToneNote(1567.98, 150, 0.28)
            )
        } else {
            listOf(
                ToneNote(880.0, 60, 0.20),
                ToneNote(1174.66, 95, 0.24)
            )
        }
        playSequence(notes)
    }

    fun playShopOpen() {
        if (!isEnabled) return
        playSequence(
            listOf(
                ToneNote(587.33, 80, 0.22),
                ToneNote(739.99, 80, 0.24),
                ToneNote(880.0, 150, 0.26)
            )
        )
    }

    fun playShopBuy() {
        if (!isEnabled) return
        playSequence(
            listOf(
                ToneNote(659.25, 75, 0.24),
                ToneNote(880.0, 75, 0.26),
                ToneNote(1318.51, 175, 0.28)
            )
        )
    }

    fun playEquip() {
        if (!isEnabled) return
        playSequence(
            listOf(
                ToneNote(587.33, 55, 0.18),
                ToneNote(783.99, 85, 0.22)
            )
        )
    }

    fun playReelTick() {
        if (!isEnabled) return
        playSequence(listOf(ToneNote(680.0, 28, 0.12)))
    }

    fun playSlotMiss() {
        if (!isEnabled) return
        playSequence(
            listOf(
                ToneNote(392.0, 75, 0.16),
                ToneNote(329.63, 110, 0.14)
            )
        )
    }

    fun playSlotWin(isBig: Boolean = false) {
        if (!isEnabled) return
        val notes = if (isBig) {
            listOf(
                ToneNote(523.25, 70, 0.24),
                ToneNote(659.25, 70, 0.25),
                ToneNote(783.99, 75, 0.27),
                ToneNote(1046.50, 85, 0.28),
                ToneNote(1318.51, 220, 0.30)
            )
        } else {
            listOf(
                ToneNote(587.33, 70, 0.22),
                ToneNote(783.99, 80, 0.24),
                ToneNote(1046.50, 150, 0.26)
            )
        }
        playSequence(notes)
    }

    fun playKeyCollect() {
        if (!isEnabled) return
        playSequence(
            listOf(
                ToneNote(987.77, 55, 0.22),
                ToneNote(1318.51, 65, 0.24),
                ToneNote(1567.98, 130, 0.26)
            )
        )
    }

    fun playChestUnlock() {
        if (!isEnabled) return
        playSequence(
            listOf(
                ToneNote(440.0, 65, 0.20),
                ToneNote(554.37, 70, 0.23),
                ToneNote(659.25, 80, 0.26),
                ToneNote(880.0, 110, 0.28),
                ToneNote(1108.73, 210, 0.30)
            )
        )
    }

    fun playStampPress(rarityOrdinal: Int = 0) {
        if (!isEnabled) return
        val boost = rarityOrdinal.coerceIn(0, 3) * 65.0
        playSequence(
            listOf(
                ToneNote(220.0, 55, 0.26), // crisp ink stamper thump
                ToneNote(523.25 + boost, 75, 0.24),
                ToneNote(659.25 + boost, 80, 0.26),
                ToneNote(1046.50 + boost, 220, 0.30)
            )
        )
    }

    fun playFrogCroak(stampId: String) {
        if (!isEnabled) return
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val profile = FrogCroakSynthesizer.profileFor(stampId)
                val pcm = FrogCroakSynthesizer.synthesizePcm(profile, sampleRate)
                if (pcm.isEmpty()) return@runCatching
                playPcmBlocking(pcm, sampleRate)
            }
        }
    }

    fun playFrogHopSafe(step: Int) {
        if (!isEnabled) return
        val lift = (step.coerceIn(1, 3) - 1) * 110.0
        playSequence(
            listOf(
                ToneNote(480.0 + lift, 55, 0.22),
                ToneNote(720.0 + lift, 110, 0.26)
            )
        )
    }

    fun playFrogHopSplash() {
        if (!isEnabled) return
        playSequence(
            listOf(
                ToneNote(360.0, 70, 0.20),
                ToneNote(240.0, 95, 0.18),
                ToneNote(175.0, 140, 0.16)
            )
        )
    }

    fun playWheelTick(pitchBoost: Double = 0.0) {
        if (!isEnabled) return
        playSequence(listOf(ToneNote(720.0 + pitchBoost.coerceIn(0.0, 320.0), 22, 0.14)))
    }

    fun playSetBonusFanfare() {
        if (!isEnabled) return
        playSequence(
            listOf(
                ToneNote(523.25, 85, 0.26),
                ToneNote(659.25, 85, 0.27),
                ToneNote(783.99, 95, 0.28),
                ToneNote(1046.50, 110, 0.30),
                ToneNote(1318.51, 120, 0.30),
                ToneNote(1567.98, 280, 0.32)
            )
        )
    }

    private data class ToneNote(
        val freqHz: Double,
        val durationMs: Int,
        val volume: Double
    )

    private fun playSequence(notes: List<ToneNote>) {
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val totalSamples = notes.sumOf { (sampleRate * it.durationMs) / 1000 }
                if (totalSamples <= 0) return@runCatching
                val pcm = ShortArray(totalSamples)
                var offset = 0
                for (note in notes) {
                    val count = (sampleRate * note.durationMs) / 1000
                    for (i in 0 until count) {
                        val t = i.toDouble() / sampleRate
                        val attack = (i.toDouble() / (sampleRate * 0.008)).coerceAtMost(1.0)
                        val decay = exp(-4.8 * (i.toDouble() / count))
                        val env = attack * decay
                        // Fundamental + gentle 2nd harmonic for warm marimba feel
                        val wave = 0.80 * sin(2.0 * PI * note.freqHz * t) +
                            0.20 * sin(4.0 * PI * note.freqHz * t)
                        val sample = (wave * env * note.volume * Short.MAX_VALUE).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        pcm[offset + i] = sample.toShort()
                    }
                    offset += count
                }
                playPcmBlocking(pcm, sampleRate)
            }
        }
    }

    private suspend fun playPcmBlocking(pcm: ShortArray, sampleRate: Int) {
        val minBuffer = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(pcm.size * 2)

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(minBuffer)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        try {
            if (track.state != AudioTrack.STATE_INITIALIZED) return
            val written = track.write(pcm, 0, pcm.size)
            if (written <= 0) return
            track.play()
            val sleepMs = ((pcm.size.toLong() * 1000L) / sampleRate) + 60L
            kotlinx.coroutines.delay(sleepMs)
        } finally {
            runCatching {
                if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    track.stop()
                }
            }
            runCatching { track.release() }
        }
    }
}

