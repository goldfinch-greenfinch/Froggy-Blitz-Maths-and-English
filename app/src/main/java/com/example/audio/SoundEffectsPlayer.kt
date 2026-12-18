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
import kotlin.random.Random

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
    private val foleyCache = ConcurrentHashMap<String, ShortArray>()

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
        foleyCache.clear()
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

    fun playPetFeed() {
        if (!isEnabled) return
        playFoley(FOLEY_PET_CRUNCH) { synthesizePetCrunchPcm() }
    }

    fun playPetCuddle() {
        if (!isEnabled) return
        playFoley(FOLEY_PET_CUDDLE) { synthesizePetCuddlePcm() }
    }

    fun playPetClean() {
        if (!isEnabled) return
        playFoley(FOLEY_PET_CLEAN) { synthesizePetBubbleCleanPcm() }
    }

    fun playPetUnlocked(rarityOrdinal: Int = 0) {
        if (!isEnabled) return
        val lift = rarityOrdinal.coerceIn(0, 5) * 32.0
        playSequence(
            listOf(
                ToneNote(440.0 + lift, 65, 0.22),
                ToneNote(554.37 + lift, 65, 0.24),
                ToneNote(659.25 + lift, 75, 0.26),
                ToneNote(880.0 + lift, 95, 0.28),
                ToneNote(1108.73 + lift, 110, 0.29),
                ToneNote(1318.51 + lift, 240, 0.30)
            )
        )
    }

    fun playFoodUnlocked(rarityOrdinal: Int = 0) {
        if (!isEnabled) return
        val lift = rarityOrdinal.coerceIn(0, 5) * 28.0
        playSequence(
            listOf(
                ToneNote(523.25 + lift, 65, 0.24),
                ToneNote(659.25 + lift, 65, 0.25),
                ToneNote(783.99 + lift, 75, 0.27),
                ToneNote(1046.50 + lift, 90, 0.29),
                ToneNote(1318.51 + lift, 220, 0.30)
            )
        )
    }

    fun playFrogRewardUnlocked(rarityOrdinal: Int = 0) {
        if (!isEnabled) return
        val lift = rarityOrdinal.coerceIn(0, 5) * 30.0
        playSequence(
            listOf(
                ToneNote(493.88 + lift, 65, 0.24),
                ToneNote(659.25 + lift, 65, 0.25),
                ToneNote(783.99 + lift, 75, 0.27),
                ToneNote(987.77 + lift, 85, 0.28),
                ToneNote(1318.51 + lift, 230, 0.30)
            )
        )
    }

    fun playPondSplash() {
        if (!isEnabled) return
        playFoley(FOLEY_POND_SPLASH) { synthesizePondSplashPcm() }
    }

    fun playFrogHop() {
        if (!isEnabled) return
        playFoley(FOLEY_FROG_HOP) { synthesizeFrogHopBoingPcm() }
    }

    fun playTabSwitch() {
        if (!isEnabled) return
        playSequence(TAB_SWITCH_NOTES, dropIfBusy = true)
    }

    fun playBackNav() {
        if (!isEnabled) return
        playSequence(BACK_NAV_NOTES, dropIfBusy = true)
    }

    fun playLockedBump() {
        if (!isEnabled) return
        playSequence(LOCKED_BUMP_NOTES, dropIfBusy = true)
    }

    fun playDailyBonusClaim(dayNumber: Int = 1) {
        if (!isEnabled) return
        if (dayNumber >= 7) {
            playSequence(DAILY_BONUS_GRAND_NOTES)
        } else {
            val lift = (dayNumber.coerceIn(1, 6) - 1) * 26.0
            playSequence(
                listOf(
                    ToneNote(523.25 + lift, 65, 0.24),
                    ToneNote(659.25 + lift, 65, 0.25),
                    ToneNote(783.99 + lift, 80, 0.27),
                    ToneNote(1046.50 + lift, 190, 0.30)
                )
            )
        }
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

    private fun playFoley(cacheKey: String, synthesize: () -> ShortArray) {
        scope.launch {
            runCatching {
                val pcm = foleyCache.getOrPut(cacheKey, synthesize)
                if (pcm.isEmpty()) return@runCatching
                playPcmBlocking(pcm, SAMPLE_RATE, dropIfBusy = false)
            }
        }
    }

    /**
     * Synthesizes a playful cartoon "CRUNCH - CRUNCH - MUNCH + happy gulp" sound
     * using crisp noise crackles, resonant bite thumps, and a cute rising swallow pop.
     */
    private fun synthesizePetCrunchPcm(): ShortArray {
        val durationSec = 0.54
        val totalSamples = (SAMPLE_RATE * durationSec).toInt()
        val buf = DoubleArray(totalSamples)
        val rng = Random(4207)

        // Three crisp crunchy bites
        val biteStarts = doubleArrayOf(0.00, 0.135, 0.27)
        val biteDurations = doubleArrayOf(0.095, 0.095, 0.105)
        val biteResonanceHz = doubleArrayOf(640.0, 720.0, 580.0)

        for (b in biteStarts.indices) {
            val startIdx = (biteStarts[b] * SAMPLE_RATE).toInt()
            val count = (biteDurations[b] * SAMPLE_RATE).toInt()
            var lpNoise = 0.0
            var prevLp = 0.0
            var phase = 0.0
            for (i in 0 until count) {
                val idx = startIdx + i
                if (idx >= totalSamples) break
                val t = i.toDouble() / SAMPLE_RATE
                val progress = i.toDouble() / count

                // Fast snappy envelope with micro-crackle pulses inside each crunch
                val attack = (i.toDouble() / (SAMPLE_RATE * 0.004)).coerceAtMost(1.0)
                val decay = exp(-5.8 * progress)
                val microCrackle = 0.55 + 0.45 * sin(2.0 * PI * (38.0 + b * 9.0) * t)
                val env = attack * decay * microCrackle.coerceAtLeast(0.15)

                // Band-shaped crispy noise (high-passed - low-passed) for real crunch snap
                val white = rng.nextDouble(-1.0, 1.0)
                lpNoise += 0.48 * (white - lpNoise)
                val crispNoise = lpNoise - prevLp * 0.65
                prevLp = lpNoise

                // Occasional tiny crisp snap impulse (simulates snapping leaf / shell / pellet)
                val snapSpike = if (rng.nextDouble() < 0.045) rng.nextDouble(-1.0, 1.0) * 0.75 else 0.0

                // Woody mid-frequency jaw chomp sweeping down quickly
                val freq = biteResonanceHz[b] * (1.0 - 0.58 * progress)
                phase += 2.0 * PI * freq / SAMPLE_RATE
                val body = sin(phase) * exp(-10.0 * progress)

                buf[idx] += (crispNoise * 0.62 + snapSpike * 0.35 + body * 0.38) * env * 0.85
            }
        }

        // Cute happy rising "gulp / yum!" pop at the end
        val gulpStart = (0.39 * SAMPLE_RATE).toInt()
        val gulpCount = (0.12 * SAMPLE_RATE).toInt()
        var gulpPhase = 0.0
        for (i in 0 until gulpCount) {
            val idx = gulpStart + i
            if (idx >= totalSamples) break
            val progress = i.toDouble() / gulpCount
            val freq = 340.0 + 440.0 * progress * progress
            gulpPhase += 2.0 * PI * freq / SAMPLE_RATE
            val env = sin(PI * progress) * exp(-1.8 * progress)
            val wave = 0.78 * sin(gulpPhase) + 0.22 * sin(gulpPhase * 2.0)
            buf[idx] += wave * env * 0.36
        }

        return buf.toClampedPcm16()
    }

    /**
     * Synthesizes a warm affectionate pet purr/coo trill topped with two soft heart chimes.
     */
    private fun synthesizePetCuddlePcm(): ShortArray {
        val durationSec = 0.46
        val totalSamples = (SAMPLE_RATE * durationSec).toInt()
        val buf = DoubleArray(totalSamples)

        // Gentle purring/cooing upward glide
        val cooCount = (0.34 * SAMPLE_RATE).toInt()
        var phase = 0.0
        for (i in 0 until cooCount) {
            val t = i.toDouble() / SAMPLE_RATE
            val p = i.toDouble() / cooCount
            val freq = 300.0 + 145.0 * sin(p * PI * 0.65)
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val purrMod = 0.68 + 0.32 * sin(2.0 * PI * 24.0 * t)
            val env = sin(PI * p) * purrMod
            val wave = 0.75 * sin(phase) + 0.25 * sin(phase * 2.0)
            buf[i] += wave * env * 0.26
        }

        // Two warm sparkling heart chimes
        val chimes = listOf(Triple(0.18, 783.99, 0.14), Triple(0.27, 1046.50, 0.17))
        for ((startSec, freqHz, durSec) in chimes) {
            val startIdx = (startSec * SAMPLE_RATE).toInt()
            val count = (durSec * SAMPLE_RATE).toInt()
            for (i in 0 until count) {
                val idx = startIdx + i
                if (idx >= totalSamples) break
                val t = i.toDouble() / SAMPLE_RATE
                val p = i.toDouble() / count
                val attack = (i.toDouble() / (SAMPLE_RATE * 0.008)).coerceAtMost(1.0)
                val env = attack * exp(-5.2 * p)
                buf[idx] += (0.82 * sin(2.0 * PI * freqHz * t) + 0.18 * sin(4.0 * PI * freqHz * t)) * env * 0.24
            }
        }

        return buf.toClampedPcm16()
    }

    /**
     * Synthesizes a soapy scrub-swish followed by 4 playful ascending popping soap bubbles!
     */
    private fun synthesizePetBubbleCleanPcm(): ShortArray {
        val durationSec = 0.50
        val totalSamples = (SAMPLE_RATE * durationSec).toInt()
        val buf = DoubleArray(totalSamples)
        val rng = Random(9012)

        // Two soft fizzy scrub-swish strokes
        val swishStarts = doubleArrayOf(0.0, 0.10)
        for (startSec in swishStarts) {
            val startIdx = (startSec * SAMPLE_RATE).toInt()
            val count = (0.095 * SAMPLE_RATE).toInt()
            var lp = 0.0
            for (i in 0 until count) {
                val idx = startIdx + i
                if (idx >= totalSamples) break
                val p = i.toDouble() / count
                val white = rng.nextDouble(-1.0, 1.0)
                lp += 0.28 * (white - lp)
                val band = white - lp
                val env = sin(PI * p)
                buf[idx] += band * env * 0.16
            }
        }

        // 4 ascending liquid soap-bubble pops (fast pitch-up chirps)
        val bubbles = listOf(
            Triple(0.14, 420.0, 980.0),
            Triple(0.22, 560.0, 1260.0),
            Triple(0.30, 710.0, 1520.0),
            Triple(0.38, 860.0, 1840.0)
        )
        for ((startSec, f0, f1) in bubbles) {
            val startIdx = (startSec * SAMPLE_RATE).toInt()
            val count = (0.055 * SAMPLE_RATE).toInt()
            var phase = 0.0
            for (i in 0 until count) {
                val idx = startIdx + i
                if (idx >= totalSamples) break
                val p = i.toDouble() / count
                val freq = f0 + (f1 - f0) * p * p
                phase += 2.0 * PI * freq / SAMPLE_RATE
                val env = sin(PI * p) * exp(-2.2 * p)
                buf[idx] += sin(phase) * env * 0.34
            }
        }

        return buf.toClampedPcm16()
    }

    /**
     * Synthesizes a warm, cheerful water plop + sparkling pond ripple for tapping the lily pad / entering the pond.
     */
    private fun synthesizePondSplashPcm(): ShortArray {
        val durationSec = 0.36
        val totalSamples = (SAMPLE_RATE * durationSec).toInt()
        val buf = DoubleArray(totalSamples)
        val rng = Random(3141)

        // Liquid upward bubble-plop
        val plopCount = (0.12 * SAMPLE_RATE).toInt()
        var phase = 0.0
        for (i in 0 until plopCount) {
            val p = i.toDouble() / plopCount
            val freq = 260.0 + 540.0 * p * p
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val env = sin(PI * p) * exp(-2.2 * p)
            buf[i] += sin(phase) * env * 0.36
        }

        // Gentle water spray shimmer
        var lp = 0.0
        val sprayStart = (0.04 * SAMPLE_RATE).toInt()
        val sprayCount = (0.16 * SAMPLE_RATE).toInt()
        for (i in 0 until sprayCount) {
            val idx = sprayStart + i
            if (idx >= totalSamples) break
            val p = i.toDouble() / sprayCount
            val white = rng.nextDouble(-1.0, 1.0)
            lp += 0.24 * (white - lp)
            val env = sin(PI * p) * exp(-2.8 * p)
            buf[idx] += (white - lp) * env * 0.14
        }

        // Two bright pond-chime sparkles
        val chimes = listOf(0.11 to 783.99, 0.18 to 1046.50)
        for ((startSec, freqHz) in chimes) {
            val startIdx = (startSec * SAMPLE_RATE).toInt()
            val count = (0.14 * SAMPLE_RATE).toInt()
            for (i in 0 until count) {
                val idx = startIdx + i
                if (idx >= totalSamples) break
                val t = i.toDouble() / SAMPLE_RATE
                val p = i.toDouble() / count
                val attack = (i.toDouble() / (SAMPLE_RATE * 0.006)).coerceAtMost(1.0)
                val env = attack * exp(-5.0 * p)
                buf[idx] += (0.80 * sin(2.0 * PI * freqHz * t) + 0.20 * sin(4.0 * PI * freqHz * t)) * env * 0.22
            }
        }
        return buf.toClampedPcm16()
    }

    /**
     * Synthesizes a playful elastic cartoon frog boing-hop!
     */
    private fun synthesizeFrogHopBoingPcm(): ShortArray {
        val durationSec = 0.20
        val totalSamples = (SAMPLE_RATE * durationSec).toInt()
        val buf = DoubleArray(totalSamples)
        var phase = 0.0
        for (i in 0 until totalSamples) {
            val p = i.toDouble() / totalSamples
            val freq = 240.0 + 420.0 * sin(p * PI * 0.62)
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val attack = (i.toDouble() / (SAMPLE_RATE * 0.006)).coerceAtMost(1.0)
            val env = attack * exp(-3.4 * p)
            val wave = 0.78 * sin(phase) + 0.22 * sin(phase * 2.0)
            buf[i] = wave * env * 0.28
        }
        return buf.toClampedPcm16()
    }

    private fun DoubleArray.toClampedPcm16(): ShortArray {
        val out = ShortArray(size)
        for (i in indices) {
            val clamped = (this[i] * Short.MAX_VALUE).roundToInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            out[i] = clamped.toShort()
        }
        return out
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
        val TAB_SWITCH_NOTES = listOf(ToneNote(620.0, 32, 0.13))
        val BACK_NAV_NOTES = listOf(
            ToneNote(523.25, 38, 0.13),
            ToneNote(415.30, 55, 0.12)
        )
        val LOCKED_BUMP_NOTES = listOf(
            ToneNote(210.0, 55, 0.17),
            ToneNote(175.0, 65, 0.14)
        )
        val DAILY_BONUS_GRAND_NOTES = listOf(
            ToneNote(523.25, 70, 0.25),
            ToneNote(659.25, 70, 0.26),
            ToneNote(783.99, 75, 0.28),
            ToneNote(1046.50, 90, 0.29),
            ToneNote(1318.51, 100, 0.30),
            ToneNote(1567.98, 250, 0.32)
        )
        const val FOLEY_PET_CRUNCH = "foley_pet_crunch"
        const val FOLEY_PET_CUDDLE = "foley_pet_cuddle"
        const val FOLEY_PET_CLEAN = "foley_pet_clean"
        const val FOLEY_POND_SPLASH = "foley_pond_splash"
        const val FOLEY_FROG_HOP = "foley_frog_hop"
    }
}

