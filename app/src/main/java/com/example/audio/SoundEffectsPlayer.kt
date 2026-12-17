package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import java.util.Collections
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Lightweight, zero-asset synthesized sound effects player using Android AudioTrack.
 * Generates warm, gentle marimba-style tones suitable for young learners, with PCM caching
 * and bounded AudioTrack concurrency to prevent AudioFlinger exhaustion on rapid taps.
 */
class SoundEffectsPlayer {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val playbackPermits = Semaphore(MAX_CONCURRENT_TRACKS)
    private val activeTracks = Collections.newSetFromMap(ConcurrentHashMap<AudioTrack, Boolean>())
    private val toneCache = ConcurrentHashMap<List<ToneNote>, ShortArray>()
    private val croakCache = ConcurrentHashMap<String, ShortArray>()

    @Volatile
    var isEnabled: Boolean = true

    fun shutdown() {
        scope.cancel()
        activeTracks.toList().forEach { track ->
            activeTracks.remove(track)
            runCatching {
                if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    track.stop()
                }
            }
            runCatching { track.release() }
        }
        toneCache.clear()
        croakCache.clear()
    }

    fun playTap() {
        if (!isEnabled) return
        playSequence(TAP_NOTES, dropIfBusy = true)
    }

    fun playCorrect(streak: Int = 1) {
        if (!isEnabled) return
        val clamped = streak.coerceIn(1, 6)
        val shift = (clamped - 1) * 28.0
        playSequence(
            listOf(
                ToneNote(523.25 + shift, 85, 0.24),
                ToneNote(659.25 + shift, 125, 0.28)
            )
        )
    }

    fun playWrong() {
        if (!isEnabled) return
        playSequence(WRONG_NOTES)
    }

    fun playAchievement() {
        if (!isEnabled) return
        playSequence(ACHIEVEMENT_NOTES)
    }

    fun playSessionFinish() {
        if (!isEnabled) return
        playSequence(SESSION_FINISH_NOTES)
    }

    fun playStarCollect(count: Int = 1) {
        if (!isEnabled) return
        playSequence(if (count >= 5) STAR_COLLECT_BIG_NOTES else STAR_COLLECT_SMALL_NOTES)
    }

    fun playShopOpen() {
        if (!isEnabled) return
        playSequence(SHOP_OPEN_NOTES)
    }

    fun playShopBuy() {
        if (!isEnabled) return
        playSequence(SHOP_BUY_NOTES)
    }

    fun playEquip() {
        if (!isEnabled) return
        playSequence(EQUIP_NOTES)
    }

    fun playReelTick() {
        if (!isEnabled) return
        playSequence(REEL_TICK_NOTES, dropIfBusy = true)
    }

    fun playSlotMiss() {
        if (!isEnabled) return
        playSequence(SLOT_MISS_NOTES)
    }

    fun playSlotWin(isBig: Boolean = false) {
        if (!isEnabled) return
        playSequence(if (isBig) SLOT_WIN_BIG_NOTES else SLOT_WIN_SMALL_NOTES)
    }

    fun playKeyCollect() {
        if (!isEnabled) return
        playSequence(KEY_COLLECT_NOTES)
    }

    fun playChestUnlock() {
        if (!isEnabled) return
        playSequence(CHEST_UNLOCK_NOTES)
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
                val pcm = croakCache.getOrPut(stampId) {
                    if (croakCache.size >= MAX_CROAK_CACHE) {
                        croakCache.clear()
                    }
                    val profile = FrogCroakSynthesizer.profileFor(stampId)
                    FrogCroakSynthesizer.synthesizePcm(profile, SAMPLE_RATE)
                }
                if (pcm.isEmpty()) return@runCatching
                playPcmBlocking(pcm, SAMPLE_RATE, dropIfBusy = false)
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
        playSequence(FROG_HOP_SPLASH_NOTES)
    }

    fun playWheelTick(pitchBoost: Double = 0.0) {
        if (!isEnabled) return
        // Quantize pitch boost into 20 Hz steps so wheel ticks hit the PCM cache
        val quantizedBoost = ((pitchBoost.coerceIn(0.0, 320.0) / 20.0).roundToInt() * 20.0)
        playSequence(
            listOf(ToneNote(720.0 + quantizedBoost, 22, 0.14)),
            dropIfBusy = true
        )
    }

    fun playSetBonusFanfare() {
        if (!isEnabled) return
        playSequence(SET_BONUS_FANFARE_NOTES)
    }

    private data class ToneNote(
        val freqHz: Double,
        val durationMs: Int,
        val volume: Double
    )

    private fun playSequence(notes: List<ToneNote>, dropIfBusy: Boolean = false) {
        scope.launch {
            runCatching {
                val pcm = getOrSynthesizeNotes(notes)
                if (pcm.isEmpty()) return@runCatching
                playPcmBlocking(pcm, SAMPLE_RATE, dropIfBusy = dropIfBusy)
            }
        }
    }

    private fun getOrSynthesizeNotes(notes: List<ToneNote>): ShortArray {
        toneCache[notes]?.let { return it }
        val totalSamples = notes.sumOf { (SAMPLE_RATE * it.durationMs) / 1000 }
        if (totalSamples <= 0) return ShortArray(0)
        val pcm = ShortArray(totalSamples)
        var offset = 0
        for (note in notes) {
            val count = (SAMPLE_RATE * note.durationMs) / 1000
            for (i in 0 until count) {
                val t = i.toDouble() / SAMPLE_RATE
                val attack = (i.toDouble() / (SAMPLE_RATE * 0.008)).coerceAtMost(1.0)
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
        if (toneCache.size < MAX_TONE_CACHE) {
            toneCache.putIfAbsent(notes, pcm)
        }
        return pcm
    }

    private suspend fun playPcmBlocking(pcm: ShortArray, sampleRate: Int, dropIfBusy: Boolean) {
        if (dropIfBusy) {
            if (!playbackPermits.tryAcquire()) return
        } else {
            playbackPermits.acquire()
        }
        var track: AudioTrack? = null
        try {
            val minBuffer = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(pcm.size * 2)

            val built = AudioTrack.Builder()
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
            track = built
            activeTracks.add(built)

            if (built.state != AudioTrack.STATE_INITIALIZED) return
            val written = built.write(pcm, 0, pcm.size)
            if (written <= 0) return
            built.play()
            val sleepMs = ((pcm.size.toLong() * 1000L) / sampleRate) + 60L
            delay(sleepMs)
        } finally {
            track?.let { active ->
                activeTracks.remove(active)
                runCatching {
                    if (active.playState == AudioTrack.PLAYSTATE_PLAYING) {
                        active.stop()
                    }
                }
                runCatching { active.release() }
            }
            playbackPermits.release()
        }
    }

    private companion object {
        const val SAMPLE_RATE = 22050
        const val MAX_CONCURRENT_TRACKS = 4
        const val MAX_TONE_CACHE = 64
        const val MAX_CROAK_CACHE = 24

        val TAP_NOTES = listOf(ToneNote(520.0, 40, 0.14))
        val WRONG_NOTES = listOf(
            ToneNote(310.0, 100, 0.18),
            ToneNote(255.0, 140, 0.16)
        )
        val ACHIEVEMENT_NOTES = listOf(
            ToneNote(523.25, 90, 0.26),
            ToneNote(659.25, 90, 0.26),
            ToneNote(783.99, 100, 0.28),
            ToneNote(1046.50, 220, 0.30)
        )
        val SESSION_FINISH_NOTES = listOf(
            ToneNote(440.0, 90, 0.22),
            ToneNote(554.37, 90, 0.24),
            ToneNote(659.25, 110, 0.26),
            ToneNote(880.0, 240, 0.28)
        )
        val STAR_COLLECT_BIG_NOTES = listOf(
            ToneNote(783.99, 65, 0.22),
            ToneNote(987.77, 65, 0.24),
            ToneNote(1174.66, 70, 0.26),
            ToneNote(1567.98, 150, 0.28)
        )
        val STAR_COLLECT_SMALL_NOTES = listOf(
            ToneNote(880.0, 60, 0.20),
            ToneNote(1174.66, 95, 0.24)
        )
        val SHOP_OPEN_NOTES = listOf(
            ToneNote(587.33, 80, 0.22),
            ToneNote(739.99, 80, 0.24),
            ToneNote(880.0, 150, 0.26)
        )
        val SHOP_BUY_NOTES = listOf(
            ToneNote(659.25, 75, 0.24),
            ToneNote(880.0, 75, 0.26),
            ToneNote(1318.51, 175, 0.28)
        )
        val EQUIP_NOTES = listOf(
            ToneNote(587.33, 55, 0.18),
            ToneNote(783.99, 85, 0.22)
        )
        val REEL_TICK_NOTES = listOf(ToneNote(680.0, 28, 0.12))
        val SLOT_MISS_NOTES = listOf(
            ToneNote(392.0, 75, 0.16),
            ToneNote(329.63, 110, 0.14)
        )
        val SLOT_WIN_BIG_NOTES = listOf(
            ToneNote(523.25, 70, 0.24),
            ToneNote(659.25, 70, 0.25),
            ToneNote(783.99, 75, 0.27),
            ToneNote(1046.50, 85, 0.28),
            ToneNote(1318.51, 220, 0.30)
        )
        val SLOT_WIN_SMALL_NOTES = listOf(
            ToneNote(587.33, 70, 0.22),
            ToneNote(783.99, 80, 0.24),
            ToneNote(1046.50, 150, 0.26)
        )
        val KEY_COLLECT_NOTES = listOf(
            ToneNote(987.77, 55, 0.22),
            ToneNote(1318.51, 65, 0.24),
            ToneNote(1567.98, 130, 0.26)
        )
        val CHEST_UNLOCK_NOTES = listOf(
            ToneNote(440.0, 65, 0.20),
            ToneNote(554.37, 70, 0.23),
            ToneNote(659.25, 80, 0.26),
            ToneNote(880.0, 110, 0.28),
            ToneNote(1108.73, 210, 0.30)
        )
        val FROG_HOP_SPLASH_NOTES = listOf(
            ToneNote(360.0, 70, 0.20),
            ToneNote(240.0, 95, 0.18),
            ToneNote(175.0, 140, 0.16)
        )
        val SET_BONUS_FANFARE_NOTES = listOf(
            ToneNote(523.25, 85, 0.26),
            ToneNote(659.25, 85, 0.27),
            ToneNote(783.99, 95, 0.28),
            ToneNote(1046.50, 110, 0.30),
            ToneNote(1318.51, 120, 0.30),
            ToneNote(1567.98, 280, 0.32)
        )
    }
}

