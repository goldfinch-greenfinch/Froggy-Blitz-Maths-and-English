package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Process
import android.util.Log
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random

/**
 * Low-level streaming PCM sink abstraction so [SoundEffectsPlayer] uses a real persistent
 * `AudioTrack` (`MODE_STREAM`) on Android devices while remaining deterministically testable.
 */
internal interface SoundAudioOutput {
    val sampleRate: Int
    fun start(): Boolean
    fun write(samples: ShortArray, offset: Int, count: Int): Int
    fun pauseAndFlush()
    fun release()
}

/**
 * Production Android `AudioTrack` (`MODE_STREAM`) output routed to `USAGE_MEDIA` (`STREAM_MUSIC`).
 *
 * Why `MODE_STREAM` instead of `MODE_STATIC`:
 * 1. `MODE_STATIC` initializes to `STATE_NO_STATIC_DATA` (not `STATE_INITIALIZED`) before `write()`,
 *    and tears down AudioFlinger tracks on every short sound, causing cold-start latency cutoff.
 * 2. A single persistent `MODE_STREAM` track with an idle silence tail guarantees every millisecond
 *    of short UI taps and fanfares drains cleanly through AudioFlinger and Bluetooth/speaker DACs.
 */
internal class AndroidAudioTrackOutput(
    override val sampleRate: Int,
    private val chunkSamples: Int = DEFAULT_CHUNK_SAMPLES
) : SoundAudioOutput {

    private var track: AudioTrack? = null
    private var pcmByteScratch = ByteArray(chunkSamples * BYTES_PER_SAMPLE)

    private fun buildTrack(): AudioTrack? {
        return runCatching {
            val minBytes = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val targetBytes = maxOf(
                if (minBytes > 0) minBytes else 0,
                chunkSamples * BYTES_PER_SAMPLE * 4
            ).let { bytes ->
                if (bytes % BYTES_PER_SAMPLE == 0) bytes else bytes + 1
            }

            val built = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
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
                .setBufferSizeInBytes(targetBytes)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()

            if (built.state != AudioTrack.STATE_INITIALIZED) {
                Log.w(TAG, "AudioTrack failed to initialize (state=${built.state}, rate=$sampleRate)")
                runCatching { built.release() }
                null
            } else {
                runCatching { built.setVolume(AudioTrack.getMaxVolume()) }
                built
            }
        }.onFailure { err ->
            Log.w(TAG, "Failed to build AudioTrack (rate=$sampleRate)", err)
        }.getOrNull()
    }

    override fun start(): Boolean {
        val active = track ?: buildTrack()?.also { track = it } ?: return false
        if (active.state != AudioTrack.STATE_INITIALIZED) {
            release()
            val rebuilt = buildTrack()?.also { track = it } ?: return false
            return startTrack(rebuilt)
        }
        return startTrack(active)
    }

    private fun startTrack(active: AudioTrack): Boolean {
        return runCatching {
            if (active.playState != AudioTrack.PLAYSTATE_PLAYING) {
                active.play()
            }
            true
        }.onFailure { err ->
            Log.w(TAG, "AudioTrack.play() failed, rebuilding track", err)
            release()
        }.getOrDefault(false)
    }

    override fun write(samples: ShortArray, offset: Int, count: Int): Int {
        val active = track ?: return AudioTrack.ERROR_INVALID_OPERATION
        val byteCount = count * BYTES_PER_SAMPLE
        if (byteCount <= 0) return 0
        if (pcmByteScratch.size < byteCount) {
            pcmByteScratch = ByteArray(byteCount)
        }
        for (i in 0 until count) {
            val s = samples[offset + i].toInt()
            val byteIndex = i * BYTES_PER_SAMPLE
            pcmByteScratch[byteIndex] = (s and 0xFF).toByte()
            pcmByteScratch[byteIndex + 1] = ((s ushr 8) and 0xFF).toByte()
        }

        val writtenBytes = runCatching {
            active.write(pcmByteScratch, 0, byteCount, AudioTrack.WRITE_BLOCKING)
        }.getOrDefault(AudioTrack.ERROR_DEAD_OBJECT)

        if (writtenBytes >= 0) return writtenBytes / BYTES_PER_SAMPLE

        // Self-heal if audio routing changed (e.g. Bluetooth connect/disconnect -> ERROR_DEAD_OBJECT)
        Log.w(TAG, "AudioTrack.write() returned $writtenBytes, rebuilding stream")
        release()
        if (!start()) return writtenBytes
        val recovered = track ?: return writtenBytes
        val retryBytes = runCatching {
            recovered.write(pcmByteScratch, 0, byteCount, AudioTrack.WRITE_BLOCKING)
        }.getOrDefault(writtenBytes)
        return if (retryBytes >= 0) retryBytes / BYTES_PER_SAMPLE else retryBytes
    }

    override fun pauseAndFlush() {
        val active = track ?: return
        runCatching {
            if (active.playState == AudioTrack.PLAYSTATE_PLAYING) {
                active.pause()
            }
            active.flush()
        }
    }

    override fun release() {
        val active = track ?: return
        track = null
        runCatching {
            if (active.playState == AudioTrack.PLAYSTATE_PLAYING) {
                active.pause()
                active.flush()
                active.stop()
            }
        }
        runCatching { active.release() }
    }

    companion object {
        private const val TAG = "AndroidAudioTrackOutput"
        private const val BYTES_PER_SAMPLE = 2
        const val DEFAULT_CHUNK_SAMPLES = 1024

        fun resolveNativeSampleRate(): Int {
            val nativeRate = runCatching {
                AudioTrack.getNativeOutputSampleRate(AudioManager.STREAM_MUSIC)
            }.getOrDefault(DEFAULT_SAMPLE_RATE)
            return if (nativeRate in 44100..48000) nativeRate else DEFAULT_SAMPLE_RATE
        }

        const val DEFAULT_SAMPLE_RATE = 44100
    }
}

/**
 * Lightweight, zero-asset synthesized sound effects player powered by a single persistent
 * polyphonic `AudioTrack` (`MODE_STREAM`) software mixer.
 *
 * Generates warm, clearly audible marimba-style tones, playful pet foley, and 40 distinct
 * amphibian croaks with PCM caching, soft-clipped polyphony, automatic audio-route recovery,
 * and zero CPU usage when idle.
 */
class SoundEffectsPlayer internal constructor(
    private val outputFactory: () -> SoundAudioOutput,
    internal val sampleRate: Int,
    private val chunkSamples: Int = AndroidAudioTrackOutput.DEFAULT_CHUNK_SAMPLES,
    private val idleTailMs: Long = DEFAULT_IDLE_TAIL_MS,
    private val leadInMs: Long = DEFAULT_LEAD_IN_MS
) {

    constructor() : this(
        outputFactory = {
            val rate = AndroidAudioTrackOutput.resolveNativeSampleRate()
            AndroidAudioTrackOutput(rate, AndroidAudioTrackOutput.DEFAULT_CHUNK_SAMPLES)
        },
        sampleRate = AndroidAudioTrackOutput.resolveNativeSampleRate()
    )

    private class ActiveVoice(
        val pcm: ShortArray,
        var offset: Int = 0
    )

    private class PendingSound(
        val dropIfBusy: Boolean,
        val pcm: ShortArray? = null,
        val synthesizer: (() -> ShortArray)? = null
    )

    private val lock = ReentrantLock()
    private val hasWorkCondition = lock.newCondition()
    private val pendingQueue = ArrayDeque<PendingSound>()
    private val activeVoices = ArrayList<ActiveVoice>(MAX_POLYPHONY)

    private val toneCache = ConcurrentHashMap<List<ToneNote>, ShortArray>()
    private val croakCache = ConcurrentHashMap<String, ShortArray>()
    private val foleyCache = ConcurrentHashMap<String, ShortArray>()

    @Volatile
    private var isShutDown: Boolean = false

    @Volatile
    private var pauseRequested: Boolean = false

    private var mixerThread: Thread? = null

    @Volatile
    private var _isEnabled: Boolean = true

    var isEnabled: Boolean
        get() = _isEnabled
        set(value) {
            _isEnabled = value
            if (!value) {
                pausePlayback()
            }
        }

    /**
     * Immediately silences active sounds and pauses the streaming AudioTrack (e.g. on mute or
     * when the app moves to the background). Playback resumes automatically on the next sound.
     */
    fun pausePlayback() {
        lock.withLock {
            pendingQueue.clear()
            activeVoices.clear()
            pauseRequested = true
            hasWorkCondition.signalAll()
        }
    }

    fun shutdown() {
        val threadToJoin: Thread? = lock.withLock {
            if (isShutDown) return
            isShutDown = true
            pendingQueue.clear()
            activeVoices.clear()
            pauseRequested = true
            val existing = mixerThread
            mixerThread = null
            hasWorkCondition.signalAll()
            existing
        }
        if (threadToJoin != null && threadToJoin !== Thread.currentThread()) {
            runCatching { threadToJoin.join(500L) }
        }
        toneCache.clear()
        croakCache.clear()
        foleyCache.clear()
    }

    fun playTap() {
        if (!_isEnabled) return
        playSequence(TAP_NOTES, dropIfBusy = true)
    }

    fun playCorrect(streak: Int = 1) {
        if (!_isEnabled) return
        val clamped = streak.coerceIn(1, 6)
        val shift = (clamped - 1) * 28.0
        playSequence(
            listOf(
                ToneNote(523.25 + shift, 85, 0.50),
                ToneNote(659.25 + shift, 135, 0.56)
            )
        )
    }

    fun playWrong() {
        if (!_isEnabled) return
        playSequence(WRONG_NOTES)
    }

    fun playAchievement() {
        if (!_isEnabled) return
        playSequence(ACHIEVEMENT_NOTES)
    }

    fun playSessionFinish() {
        if (!_isEnabled) return
        playSequence(SESSION_FINISH_NOTES)
    }

    fun playStarCollect(count: Int = 1) {
        if (!_isEnabled) return
        playSequence(if (count >= 5) STAR_COLLECT_BIG_NOTES else STAR_COLLECT_SMALL_NOTES)
    }

    fun playShopOpen() {
        if (!_isEnabled) return
        playSequence(SHOP_OPEN_NOTES)
    }

    fun playShopBuy() {
        if (!_isEnabled) return
        playSequence(SHOP_BUY_NOTES)
    }

    fun playEquip() {
        if (!_isEnabled) return
        playSequence(EQUIP_NOTES)
    }

    fun playReelTick() {
        if (!_isEnabled) return
        playSequence(REEL_TICK_NOTES, dropIfBusy = true)
    }

    fun playSlotMiss() {
        if (!_isEnabled) return
        playSequence(SLOT_MISS_NOTES)
    }

    fun playSlotWin(isBig: Boolean = false) {
        if (!_isEnabled) return
        playSequence(if (isBig) SLOT_WIN_BIG_NOTES else SLOT_WIN_SMALL_NOTES)
    }

    fun playKeyCollect() {
        if (!_isEnabled) return
        playSequence(KEY_COLLECT_NOTES)
    }

    fun playChestUnlock() {
        if (!_isEnabled) return
        playSequence(CHEST_UNLOCK_NOTES)
    }

    fun playSeasonalSurpriseOpen() {
        if (!_isEnabled) return
        playSequence(SEASONAL_SURPRISE_OPEN_NOTES)
    }

    fun playStampPress(rarityOrdinal: Int = 0) {
        if (!_isEnabled) return
        val boost = rarityOrdinal.coerceIn(0, 3) * 65.0
        playSequence(
            listOf(
                ToneNote(220.0, 58, 0.54), // crisp ink stamper thump
                ToneNote(523.25 + boost, 78, 0.52),
                ToneNote(659.25 + boost, 84, 0.56),
                ToneNote(1046.50 + boost, 225, 0.62)
            )
        )
    }

    fun playFrogCroak(stampId: String) {
        if (!_isEnabled) return
        val cached = croakCache[stampId]
        if (cached != null) {
            enqueuePcm(cached, dropIfBusy = false)
            return
        }
        enqueueSynthesis(dropIfBusy = false) {
            croakCache.getOrPut(stampId) {
                if (croakCache.size >= MAX_CROAK_CACHE) {
                    croakCache.clear()
                }
                val profile = FrogCroakSynthesizer.profileFor(stampId)
                val raw = FrogCroakSynthesizer.synthesizePcm(profile, sampleRate)
                amplifyPcm(raw, CROAK_GAIN)
            }
        }
    }

    fun playFrogHopSafe(step: Int) {
        if (!_isEnabled) return
        val lift = (step.coerceIn(1, 3) - 1) * 110.0
        playSequence(
            listOf(
                ToneNote(480.0 + lift, 60, 0.48),
                ToneNote(720.0 + lift, 115, 0.54)
            )
        )
    }

    fun playFrogHopSplash() {
        if (!_isEnabled) return
        playSequence(FROG_HOP_SPLASH_NOTES)
    }

    fun playFlyCatch(starValue: Int = 1) {
        if (!_isEnabled) return
        val notes = when {
            starValue >= 4 -> FLY_CATCH_ROYAL_NOTES
            starValue >= 2 -> FLY_CATCH_STRIPE_NOTES
            else -> FLY_CATCH_COMMON_NOTES
        }
        playSequence(notes, dropIfBusy = true)
    }

    fun playPredatorRepel() {
        if (!_isEnabled) return
        playSequence(PREDATOR_REPEL_NOTES, dropIfBusy = true)
    }

    fun playSpawnEaten() {
        if (!_isEnabled) return
        playSequence(SPAWN_EATEN_NOTES)
    }

    fun playGemCollect(starValue: Int = 1) {
        if (!_isEnabled) return
        val notes = when {
            starValue >= 4 -> GEM_COLLECT_DRAGONFLY_NOTES
            starValue >= 2 -> GEM_COLLECT_LOTUS_NOTES
            else -> GEM_COLLECT_PEARL_NOTES
        }
        playSequence(notes, dropIfBusy = true)
    }

    fun playLogBonk() {
        if (!_isEnabled) return
        playSequence(LOG_BONK_NOTES, dropIfBusy = true)
    }

    fun playChorusPad(padIndex: Int) {
        if (!_isEnabled) return
        val notes = when (padIndex.coerceIn(0, 3)) {
            0 -> CHORUS_PAD_0_NOTES
            1 -> CHORUS_PAD_1_NOTES
            2 -> CHORUS_PAD_2_NOTES
            else -> CHORUS_PAD_3_NOTES
        }
        playSequence(notes, dropIfBusy = false)
    }

    fun playChorusRoundClear(round: Int = 1) {
        if (!_isEnabled) return
        val lift = (round.coerceIn(1, 8) - 1) * 28.0
        playSequence(
            listOf(
                ToneNote(523.25 + lift, 64, 0.50),
                ToneNote(659.25 + lift, 64, 0.54),
                ToneNote(783.99 + lift, 72, 0.58),
                ToneNote(1046.50 + lift, 155, 0.62)
            )
        )
    }

    fun playWheelTick(pitchBoost: Double = 0.0) {
        if (!_isEnabled) return
        // Quantize pitch boost into 20 Hz steps so wheel ticks hit the PCM cache
        val quantizedBoost = ((pitchBoost.coerceIn(0.0, 320.0) / 20.0).roundToInt() * 20.0)
        playSequence(
            listOf(ToneNote(720.0 + quantizedBoost, 28, 0.36)),
            dropIfBusy = true
        )
    }

    fun playSetBonusFanfare() {
        if (!_isEnabled) return
        playSequence(SET_BONUS_FANFARE_NOTES)
    }

    fun playBirthdayFanfare() {
        if (!_isEnabled) return
        playSequence(BIRTHDAY_FANFARE_NOTES)
    }

    fun playBirthdayBalloonPop() {
        if (!_isEnabled) return
        playSequence(BIRTHDAY_BALLOON_POP_NOTES)
    }

    fun playPetFeed() {
        if (!_isEnabled) return
        playFoley(FOLEY_PET_CRUNCH) { synthesizePetCrunchPcm() }
    }

    fun playPetCuddle() {
        if (!_isEnabled) return
        playFoley(FOLEY_PET_CUDDLE) { synthesizePetCuddlePcm() }
    }

    fun playPetClean() {
        if (!_isEnabled) return
        playFoley(FOLEY_PET_CLEAN) { synthesizePetBubbleCleanPcm() }
    }

    fun playPetScrub() {
        if (!_isEnabled) return
        playFoley(FOLEY_PET_SCRUB) { synthesizePetScrubPcm() }
    }

    fun playPetShowerSpray() {
        if (!_isEnabled) return
        playFoley(FOLEY_PET_SHOWER) { synthesizePetShowerSprayPcm() }
    }

    fun playPetHeartPop() {
        if (!_isEnabled) return
        playFoley(FOLEY_PET_HEART) { synthesizePetHeartPopPcm() }
    }

    fun playPetUnlocked(rarityOrdinal: Int = 0) {
        if (!_isEnabled) return
        val lift = rarityOrdinal.coerceIn(0, 5) * 32.0
        playSequence(
            listOf(
                ToneNote(440.0 + lift, 68, 0.48),
                ToneNote(554.37 + lift, 68, 0.52),
                ToneNote(659.25 + lift, 78, 0.55),
                ToneNote(880.0 + lift, 96, 0.58),
                ToneNote(1108.73 + lift, 112, 0.60),
                ToneNote(1318.51 + lift, 240, 0.64)
            )
        )
    }

    fun playFoodUnlocked(rarityOrdinal: Int = 0) {
        if (!_isEnabled) return
        val lift = rarityOrdinal.coerceIn(0, 5) * 28.0
        playSequence(
            listOf(
                ToneNote(523.25 + lift, 68, 0.50),
                ToneNote(659.25 + lift, 68, 0.52),
                ToneNote(783.99 + lift, 78, 0.56),
                ToneNote(1046.50 + lift, 92, 0.60),
                ToneNote(1318.51 + lift, 225, 0.62)
            )
        )
    }

    fun playFrogRewardUnlocked(rarityOrdinal: Int = 0) {
        if (!_isEnabled) return
        val lift = rarityOrdinal.coerceIn(0, 5) * 30.0
        playSequence(
            listOf(
                ToneNote(493.88 + lift, 68, 0.50),
                ToneNote(659.25 + lift, 68, 0.52),
                ToneNote(783.99 + lift, 78, 0.56),
                ToneNote(987.77 + lift, 88, 0.58),
                ToneNote(1318.51 + lift, 235, 0.62)
            )
        )
    }

    fun playPondSplash() {
        if (!_isEnabled) return
        playFoley(FOLEY_POND_SPLASH) { synthesizePondSplashPcm() }
    }

    fun playFrogHop() {
        if (!_isEnabled) return
        playFoley(FOLEY_FROG_HOP) { synthesizeFrogHopBoingPcm() }
    }

    fun playTabSwitch() {
        if (!_isEnabled) return
        playSequence(TAB_SWITCH_NOTES, dropIfBusy = true)
    }

    fun playBackNav() {
        if (!_isEnabled) return
        playSequence(BACK_NAV_NOTES, dropIfBusy = true)
    }

    fun playLockedBump() {
        if (!_isEnabled) return
        playSequence(LOCKED_BUMP_NOTES, dropIfBusy = true)
    }

    fun playDailyBonusClaim(dayNumber: Int = 1) {
        if (!_isEnabled) return
        if (dayNumber >= 7) {
            playSequence(DAILY_BONUS_GRAND_NOTES)
        } else {
            val lift = (dayNumber.coerceIn(1, 6) - 1) * 26.0
            playSequence(
                listOf(
                    ToneNote(523.25 + lift, 68, 0.50),
                    ToneNote(659.25 + lift, 68, 0.52),
                    ToneNote(783.99 + lift, 82, 0.56),
                    ToneNote(1046.50 + lift, 195, 0.62)
                )
            )
        }
    }

    fun playPebbleSkip(skipNumber: Int = 1) {
        if (!_isEnabled) return
        val base = 340.0 + (skipNumber.coerceIn(1, 7) - 1) * 55.0
        playSequence(
            listOf(
                ToneNote(base, 42, 0.42),
                ToneNote(base * 1.24, 52, 0.34)
            ),
            dropIfBusy = true
        )
    }

    fun playFireflyChime(stepIndex: Int = 0) {
        if (!_isEnabled) return
        val scale = doubleArrayOf(523.25, 587.33, 659.25, 783.99, 880.0, 1046.50, 1174.66)
        val freq = scale[stepIndex.coerceIn(0, scale.lastIndex)]
        playSequence(
            listOf(
                ToneNote(freq, 78, 0.44),
                ToneNote(freq * 1.5, 95, 0.22)
            ),
            dropIfBusy = true
        )
    }

    fun playLeapBounce(isMushroom: Boolean = false) {
        if (!_isEnabled) return
        val notes = if (isMushroom) {
            listOf(
                ToneNote(330.0, 50, 0.48),
                ToneNote(493.88, 60, 0.52),
                ToneNote(739.99, 95, 0.48)
            )
        } else {
            listOf(
                ToneNote(415.30, 48, 0.40),
                ToneNote(554.37, 62, 0.36)
            )
        }
        playSequence(notes, dropIfBusy = true)
    }

    internal data class ToneNote(
        val freqHz: Double,
        val durationMs: Int,
        val volume: Double
    )

    private fun playSequence(notes: List<ToneNote>, dropIfBusy: Boolean = false) {
        val cached = toneCache[notes]
        if (cached != null) {
            enqueuePcm(cached, dropIfBusy = dropIfBusy)
            return
        }
        enqueueSynthesis(dropIfBusy = dropIfBusy) {
            getOrSynthesizeNotes(notes)
        }
    }

    private fun playFoley(cacheKey: String, synthesize: () -> ShortArray) {
        val cached = foleyCache[cacheKey]
        if (cached != null) {
            enqueuePcm(cached, dropIfBusy = false)
            return
        }
        enqueueSynthesis(dropIfBusy = false) {
            foleyCache.getOrPut(cacheKey, synthesize)
        }
    }

    private fun enqueuePcm(pcm: ShortArray, dropIfBusy: Boolean) {
        if (!_isEnabled || isShutDown || pcm.isEmpty()) return
        lock.withLock {
            if (isShutDown || !_isEnabled) return
            if (dropIfBusy && (activeVoices.size + pendingQueue.size) >= MAX_POLYPHONY) {
                return
            }
            if (pendingQueue.size >= MAX_PENDING_QUEUE) {
                pendingQueue.removeFirst()
            }
            pendingQueue.addLast(PendingSound(dropIfBusy = dropIfBusy, pcm = pcm))
            pauseRequested = false
            ensureMixerThreadLocked()
            hasWorkCondition.signalAll()
        }
    }

    private fun enqueueSynthesis(dropIfBusy: Boolean, synthesizer: () -> ShortArray) {
        if (!_isEnabled || isShutDown) return
        lock.withLock {
            if (isShutDown || !_isEnabled) return
            if (dropIfBusy && (activeVoices.size + pendingQueue.size) >= MAX_POLYPHONY) {
                return
            }
            if (pendingQueue.size >= MAX_PENDING_QUEUE) {
                pendingQueue.removeFirst()
            }
            pendingQueue.addLast(PendingSound(dropIfBusy = dropIfBusy, synthesizer = synthesizer))
            pauseRequested = false
            ensureMixerThreadLocked()
            hasWorkCondition.signalAll()
        }
    }

    private fun ensureMixerThreadLocked() {
        val existing = mixerThread
        if (existing != null && existing.isAlive) return
        val thread = Thread(::runMixerLoop, "FroggyAudioMixer").apply {
            isDaemon = true
        }
        mixerThread = thread
        thread.start()
    }

    private fun runMixerLoop() {
        runCatching { Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO) }
        var output: SoundAudioOutput? = null
        val mixBuffer = ShortArray(chunkSamples)
        val silenceChunk = ShortArray(chunkSamples)
        val idleTailChunks = ((idleTailMs * sampleRate) / (1000L * chunkSamples)).toInt().coerceAtLeast(1)
        val leadInSamples = ((leadInMs * sampleRate) / 1000L).toInt().coerceIn(0, chunkSamples)

        try {
            while (true) {
                // Park cleanly when idle (0% CPU) until a sound is queued or shutdown is requested
                lock.withLock {
                    while (!isShutDown && pendingQueue.isEmpty() && activeVoices.isEmpty()) {
                        if (pauseRequested) {
                            pauseRequested = false
                        }
                        try {
                            hasWorkCondition.await()
                        } catch (_: InterruptedException) {
                            if (isShutDown) break
                        }
                    }
                    if (isShutDown) return
                }

                // Lazily open & start the persistent streaming output
                val sink = output ?: runCatching { outputFactory() }
                    .onFailure { Log.w(TAG, "Failed to create SoundAudioOutput", it) }
                    .getOrNull()
                    ?.also { output = it }

                if (sink == null || !sink.start()) {
                    lock.withLock {
                        pendingQueue.clear()
                        activeVoices.clear()
                    }
                    runCatching { Thread.sleep(100L) }
                    continue
                }

                // Tiny silence lead-in prevents DAC pop when waking hardware from standby
                if (leadInSamples > 0) {
                    val leadWritten = sink.write(silenceChunk, 0, leadInSamples)
                    if (leadWritten < 0) {
                        sink.pauseAndFlush()
                        continue
                    }
                }

                var silentChunksWritten = 0
                while (!isShutDown) {
                    if (pauseRequested || !_isEnabled) {
                        lock.withLock {
                            pendingQueue.clear()
                            activeVoices.clear()
                            pauseRequested = false
                        }
                        sink.pauseAndFlush()
                        break
                    }

                    // Drain any newly queued sounds (synthesizing cache misses outside the lock)
                    drainPendingQueue()

                    val hasAudio = mixNextChunk(mixBuffer)
                    if (hasAudio) {
                        silentChunksWritten = 0
                        val written = sink.write(mixBuffer, 0, chunkSamples)
                        if (written < 0) {
                            sink.pauseAndFlush()
                            break
                        }
                    } else {
                        // Stream zeroed silence tail so AudioFlinger & Bluetooth/speaker buffers
                        // finish draining completely before we pause the track
                        val written = sink.write(silenceChunk, 0, chunkSamples)
                        if (written < 0) {
                            sink.pauseAndFlush()
                            break
                        }
                        silentChunksWritten++
                        if (silentChunksWritten >= idleTailChunks) {
                            sink.pauseAndFlush()
                            break
                        }
                    }
                }
            }
        } finally {
            runCatching { output?.release() }
        }
    }

    private fun drainPendingQueue() {
        while (true) {
            val next = lock.withLock {
                if (pendingQueue.isEmpty()) null else pendingQueue.removeFirst()
            } ?: return

            val pcm = next.pcm ?: runCatching { next.synthesizer?.invoke() }.getOrNull()
            if (pcm == null || pcm.isEmpty()) continue

            lock.withLock {
                if (pauseRequested || !_isEnabled || isShutDown) return
                if (activeVoices.size >= MAX_POLYPHONY) {
                    if (next.dropIfBusy) continue
                    // Evict the oldest voice so high-priority feedback sounds always play
                    activeVoices.removeAt(0)
                }
                activeVoices.add(ActiveVoice(pcm, offset = 0))
            }
        }
    }

    private fun mixNextChunk(outBuffer: ShortArray): Boolean {
        return lock.withLock {
            if (activeVoices.isEmpty()) return@withLock false
            val voiceCount = activeVoices.size
            for (i in 0 until outBuffer.size) {
                var sum = 0.0
                for (v in 0 until voiceCount) {
                    val voice = activeVoices[v]
                    val pos = voice.offset + i
                    if (pos < voice.pcm.size) {
                        sum += voice.pcm[pos].toDouble()
                    }
                }
                outBuffer[i] = softClipSample(sum)
            }
            for (v in activeVoices.lastIndex downTo 0) {
                val voice = activeVoices[v]
                voice.offset += outBuffer.size
                if (voice.offset >= voice.pcm.size) {
                    activeVoices.removeAt(v)
                }
            }
            true
        }
    }

    private fun softClipSample(sum: Double): Short {
        val absSum = abs(sum)
        val shaped = if (absSum <= SOFT_CLIP_KNEE) {
            sum
        } else {
            // Smooth saturation above ~85% full-scale so polyphonic fanfares never harshly clip
            val normalized = sum / MAX_PCM_AMPLITUDE
            tanh(normalized) * MAX_PCM_AMPLITUDE
        }
        return shaped.roundToInt()
            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            .toShort()
    }

    private fun amplifyPcm(pcm: ShortArray, gain: Double): ShortArray {
        if (pcm.isEmpty() || gain == 1.0) return pcm
        val out = ShortArray(pcm.size)
        for (i in pcm.indices) {
            out[i] = softClipSample(pcm[i].toDouble() * gain)
        }
        return out
    }

    internal fun getOrSynthesizeNotes(notes: List<ToneNote>): ShortArray {
        toneCache[notes]?.let { return it }
        val totalSamples = notes.sumOf { (sampleRate * it.durationMs) / 1000 }
        if (totalSamples <= 0) return ShortArray(0)
        val pcm = ShortArray(totalSamples)
        var offset = 0
        val fadeOutSamples = (sampleRate * 0.003).toInt().coerceAtLeast(1)
        for (note in notes) {
            val count = (sampleRate * note.durationMs) / 1000
            if (count <= 0) continue
            val attackSamples = (sampleRate * 0.003).coerceAtMost(count * 0.15).coerceAtLeast(1.0)
            val decaySpan = (count - attackSamples).coerceAtLeast(1.0)
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val attack = (i.toDouble() / attackSamples).coerceAtMost(1.0)
                val decayProgress = ((i - attackSamples) / decaySpan).coerceAtLeast(0.0)
                val decay = exp(-3.2 * decayProgress)
                val releaseFade = if (i >= count - fadeOutSamples) {
                    ((count - i).toDouble() / fadeOutSamples).coerceIn(0.0, 1.0)
                } else {
                    1.0
                }
                val env = attack * decay * releaseFade
                // Fundamental + gentle 2nd harmonic for warm marimba feel
                val wave = 0.80 * sin(2.0 * PI * note.freqHz * t) +
                    0.20 * sin(4.0 * PI * note.freqHz * t)
                val sample = (wave * env * note.volume * MAX_PCM_AMPLITUDE).roundToInt()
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

    /**
     * Synthesizes a playful cartoon "CRUNCH - CRUNCH - MUNCH + happy gulp" sound
     * using crisp noise crackles, resonant bite thumps, and a cute rising swallow pop.
     */
    private fun synthesizePetCrunchPcm(): ShortArray {
        val durationSec = 0.54
        val totalSamples = (sampleRate * durationSec).toInt()
        val buf = DoubleArray(totalSamples)
        val rng = Random(4207)
        val filterScale = (REFERENCE_FOLEY_RATE / sampleRate.toDouble()).coerceIn(0.25, 1.0)

        // Three crisp crunchy bites
        val biteStarts = doubleArrayOf(0.00, 0.135, 0.27)
        val biteDurations = doubleArrayOf(0.095, 0.095, 0.105)
        val biteResonanceHz = doubleArrayOf(640.0, 720.0, 580.0)

        for (b in biteStarts.indices) {
            val startIdx = (biteStarts[b] * sampleRate).toInt()
            val count = (biteDurations[b] * sampleRate).toInt()
            var lpNoise = 0.0
            var prevLp = 0.0
            var phase = 0.0
            for (i in 0 until count) {
                val idx = startIdx + i
                if (idx >= totalSamples) break
                val t = i.toDouble() / sampleRate
                val progress = i.toDouble() / count

                // Fast snappy envelope with micro-crackle pulses inside each crunch
                val attack = (i.toDouble() / (sampleRate * 0.003)).coerceAtMost(1.0)
                val decay = exp(-4.8 * progress)
                val microCrackle = 0.55 + 0.45 * sin(2.0 * PI * (38.0 + b * 9.0) * t)
                val env = attack * decay * microCrackle.coerceAtLeast(0.15)

                // Band-shaped crispy noise for real crunch snap
                val white = rng.nextDouble(-1.0, 1.0)
                lpNoise += (0.48 * filterScale) * (white - lpNoise)
                val crispNoise = lpNoise - prevLp * 0.65
                prevLp = lpNoise

                // Occasional tiny crisp snap impulse
                val snapSpike = if (rng.nextDouble() < 0.045 * filterScale) {
                    rng.nextDouble(-1.0, 1.0) * 0.85
                } else {
                    0.0
                }

                // Woody mid-frequency jaw chomp sweeping down quickly
                val freq = biteResonanceHz[b] * (1.0 - 0.58 * progress)
                phase += 2.0 * PI * freq / sampleRate
                val body = sin(phase) * exp(-8.5 * progress)

                buf[idx] += (crispNoise * 0.65 + snapSpike * 0.35 + body * 0.48) * env * 1.15
            }
        }

        // Cute happy rising "gulp / yum!" pop at the end
        val gulpStart = (0.39 * sampleRate).toInt()
        val gulpCount = (0.12 * sampleRate).toInt()
        var gulpPhase = 0.0
        for (i in 0 until gulpCount) {
            val idx = gulpStart + i
            if (idx >= totalSamples) break
            val progress = i.toDouble() / gulpCount
            val freq = 340.0 + 440.0 * progress * progress
            gulpPhase += 2.0 * PI * freq / sampleRate
            val env = sin(PI * progress) * exp(-1.6 * progress)
            val wave = 0.78 * sin(gulpPhase) + 0.22 * sin(gulpPhase * 2.0)
            buf[idx] += wave * env * 0.56
        }

        return buf.toClampedPcm16()
    }

    /**
     * Synthesizes a warm affectionate pet purr/coo trill topped with two soft heart chimes.
     */
    private fun synthesizePetCuddlePcm(): ShortArray {
        val durationSec = 0.46
        val totalSamples = (sampleRate * durationSec).toInt()
        val buf = DoubleArray(totalSamples)

        // Gentle purring/cooing upward glide
        val cooCount = (0.34 * sampleRate).toInt()
        var phase = 0.0
        for (i in 0 until cooCount) {
            val t = i.toDouble() / sampleRate
            val p = i.toDouble() / cooCount
            val freq = 300.0 + 145.0 * sin(p * PI * 0.65)
            phase += 2.0 * PI * freq / sampleRate
            val purrMod = 0.68 + 0.32 * sin(2.0 * PI * 24.0 * t)
            val env = sin(PI * p) * purrMod
            val wave = 0.75 * sin(phase) + 0.25 * sin(phase * 2.0)
            buf[i] += wave * env * 0.46
        }

        // Two warm sparkling heart chimes
        val chimes = listOf(Triple(0.18, 783.99, 0.14), Triple(0.27, 1046.50, 0.17))
        for ((startSec, freqHz, durSec) in chimes) {
            val startIdx = (startSec * sampleRate).toInt()
            val count = (durSec * sampleRate).toInt()
            for (i in 0 until count) {
                val idx = startIdx + i
                if (idx >= totalSamples) break
                val t = i.toDouble() / sampleRate
                val p = i.toDouble() / count
                val attack = (i.toDouble() / (sampleRate * 0.004)).coerceAtMost(1.0)
                val env = attack * exp(-4.2 * p)
                buf[idx] += (0.82 * sin(2.0 * PI * freqHz * t) + 0.18 * sin(4.0 * PI * freqHz * t)) * env * 0.48
            }
        }

        return buf.toClampedPcm16()
    }

    /**
     * Synthesizes a soapy scrub-swish followed by 4 playful ascending popping soap bubbles!
     */
    private fun synthesizePetBubbleCleanPcm(): ShortArray {
        val durationSec = 0.50
        val totalSamples = (sampleRate * durationSec).toInt()
        val buf = DoubleArray(totalSamples)
        val rng = Random(9012)
        val filterScale = (REFERENCE_FOLEY_RATE / sampleRate.toDouble()).coerceIn(0.25, 1.0)

        // Two soft fizzy scrub-swish strokes
        val swishStarts = doubleArrayOf(0.0, 0.10)
        for (startSec in swishStarts) {
            val startIdx = (startSec * sampleRate).toInt()
            val count = (0.095 * sampleRate).toInt()
            var lp = 0.0
            for (i in 0 until count) {
                val idx = startIdx + i
                if (idx >= totalSamples) break
                val p = i.toDouble() / count
                val white = rng.nextDouble(-1.0, 1.0)
                lp += (0.28 * filterScale) * (white - lp)
                val band = white - lp
                val env = sin(PI * p)
                buf[idx] += band * env * 0.28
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
            val startIdx = (startSec * sampleRate).toInt()
            val count = (0.055 * sampleRate).toInt()
            var phase = 0.0
            for (i in 0 until count) {
                val idx = startIdx + i
                if (idx >= totalSamples) break
                val p = i.toDouble() / count
                val freq = f0 + (f1 - f0) * p * p
                phase += 2.0 * PI * freq / sampleRate
                val env = sin(PI * p) * exp(-1.8 * p)
                buf[idx] += sin(phase) * env * 0.58
            }
        }

        return buf.toClampedPcm16()
    }

    /**
     * Synthesizes a quick soapy sponge-scrub swish topped with a playful soap bubble pop.
     */
    private fun synthesizePetScrubPcm(): ShortArray {
        val durationSec = 0.22
        val totalSamples = (sampleRate * durationSec).toInt()
        val buf = DoubleArray(totalSamples)
        val rng = Random(4411)
        val filterScale = (REFERENCE_FOLEY_RATE / sampleRate.toDouble()).coerceIn(0.25, 1.0)

        // Fizzy sponge swish across the pet's coat
        val swishCount = (0.14 * sampleRate).toInt()
        var lp = 0.0
        for (i in 0 until swishCount) {
            val p = i.toDouble() / swishCount
            val white = rng.nextDouble(-1.0, 1.0)
            lp += (0.26 * filterScale) * (white - lp)
            val band = white - lp
            val env = sin(PI * p)
            buf[i] += band * env * 0.42
        }

        // Cute ascending soap bubble pop
        val popStart = (0.11 * sampleRate).toInt()
        val popCount = (0.065 * sampleRate).toInt()
        var phase = 0.0
        for (i in 0 until popCount) {
            val idx = popStart + i
            if (idx >= totalSamples) break
            val p = i.toDouble() / popCount
            val freq = 520.0 + 760.0 * p * p
            phase += 2.0 * PI * freq / sampleRate
            val env = sin(PI * p) * exp(-1.6 * p)
            buf[idx] += sin(phase) * env * 0.62
        }

        return buf.toClampedPcm16()
    }

    /**
     * Synthesizes a refreshing handheld shower-hose spray shimmer with sparkling water droplets.
     */
    private fun synthesizePetShowerSprayPcm(): ShortArray {
        val durationSec = 0.26
        val totalSamples = (sampleRate * durationSec).toInt()
        val buf = DoubleArray(totalSamples)
        val rng = Random(7721)
        val filterScale = (REFERENCE_FOLEY_RATE / sampleRate.toDouble()).coerceIn(0.25, 1.0)

        // Soft bright water spray noise stream
        var lp = 0.0
        for (i in 0 until totalSamples) {
            val p = i.toDouble() / totalSamples
            val white = rng.nextDouble(-1.0, 1.0)
            lp += (0.34 * filterScale) * (white - lp)
            val spray = white - lp * 0.82
            val env = sin(PI * p) * 0.48
            buf[i] += spray * env
        }

        // Two sparkling water-drop plinks inside the spray
        val drops = listOf(Triple(0.05, 840.0, 1340.0), Triple(0.14, 980.0, 1580.0))
        for ((startSec, f0, f1) in drops) {
            val startIdx = (startSec * sampleRate).toInt()
            val count = (0.055 * sampleRate).toInt()
            var phase = 0.0
            for (i in 0 until count) {
                val idx = startIdx + i
                if (idx >= totalSamples) break
                val p = i.toDouble() / count
                val freq = f0 + (f1 - f0) * p * p
                phase += 2.0 * PI * freq / sampleRate
                val env = sin(PI * p) * exp(-2.0 * p)
                buf[idx] += sin(phase) * env * 0.45
            }
        }

        return buf.toClampedPcm16()
    }

    /**
     * Synthesizes a soft affectionate rising chime as love hearts float up while rubbing the pet.
     */
    private fun synthesizePetHeartPopPcm(): ShortArray {
        val durationSec = 0.19
        val totalSamples = (sampleRate * durationSec).toInt()
        val buf = DoubleArray(totalSamples)

        val notes = listOf(Triple(0.0, 659.25, 0.11), Triple(0.06, 880.0, 0.12))
        for ((startSec, freqHz, durSec) in notes) {
            val startIdx = (startSec * sampleRate).toInt()
            val count = (durSec * sampleRate).toInt()
            for (i in 0 until count) {
                val idx = startIdx + i
                if (idx >= totalSamples) break
                val t = i.toDouble() / sampleRate
                val p = i.toDouble() / count
                val attack = (i.toDouble() / (sampleRate * 0.004)).coerceAtMost(1.0)
                val env = attack * exp(-4.8 * p)
                buf[idx] += (0.80 * sin(2.0 * PI * freqHz * t) + 0.20 * sin(4.0 * PI * freqHz * t)) * env * 0.52
            }
        }

        return buf.toClampedPcm16()
    }

    /**
     * Synthesizes a warm, cheerful water plop + sparkling pond ripple for tapping the lily pad / entering the pond.
     */
    private fun synthesizePondSplashPcm(): ShortArray {
        val durationSec = 0.36
        val totalSamples = (sampleRate * durationSec).toInt()
        val buf = DoubleArray(totalSamples)
        val rng = Random(3141)
        val filterScale = (REFERENCE_FOLEY_RATE / sampleRate.toDouble()).coerceIn(0.25, 1.0)

        // Liquid upward bubble-plop
        val plopCount = (0.12 * sampleRate).toInt()
        var phase = 0.0
        for (i in 0 until plopCount) {
            val p = i.toDouble() / plopCount
            val freq = 260.0 + 540.0 * p * p
            phase += 2.0 * PI * freq / sampleRate
            val env = sin(PI * p) * exp(-1.8 * p)
            buf[i] += sin(phase) * env * 0.58
        }

        // Gentle water spray shimmer
        var lp = 0.0
        val sprayStart = (0.04 * sampleRate).toInt()
        val sprayCount = (0.16 * sampleRate).toInt()
        for (i in 0 until sprayCount) {
            val idx = sprayStart + i
            if (idx >= totalSamples) break
            val p = i.toDouble() / sprayCount
            val white = rng.nextDouble(-1.0, 1.0)
            lp += (0.24 * filterScale) * (white - lp)
            val env = sin(PI * p) * exp(-2.4 * p)
            buf[idx] += (white - lp) * env * 0.24
        }

        // Two bright pond-chime sparkles
        val chimes = listOf(0.11 to 783.99, 0.18 to 1046.50)
        for ((startSec, freqHz) in chimes) {
            val startIdx = (startSec * sampleRate).toInt()
            val count = (0.14 * sampleRate).toInt()
            for (i in 0 until count) {
                val idx = startIdx + i
                if (idx >= totalSamples) break
                val t = i.toDouble() / sampleRate
                val p = i.toDouble() / count
                val attack = (i.toDouble() / (sampleRate * 0.004)).coerceAtMost(1.0)
                val env = attack * exp(-4.0 * p)
                buf[idx] += (0.80 * sin(2.0 * PI * freqHz * t) + 0.20 * sin(4.0 * PI * freqHz * t)) * env * 0.44
            }
        }
        return buf.toClampedPcm16()
    }

    /**
     * Synthesizes a playful elastic cartoon frog boing-hop!
     */
    private fun synthesizeFrogHopBoingPcm(): ShortArray {
        val durationSec = 0.20
        val totalSamples = (sampleRate * durationSec).toInt()
        val buf = DoubleArray(totalSamples)
        var phase = 0.0
        for (i in 0 until totalSamples) {
            val p = i.toDouble() / totalSamples
            val freq = 240.0 + 420.0 * sin(p * PI * 0.62)
            phase += 2.0 * PI * freq / sampleRate
            val attack = (i.toDouble() / (sampleRate * 0.004)).coerceAtMost(1.0)
            val env = attack * exp(-2.8 * p)
            val wave = 0.78 * sin(phase) + 0.22 * sin(phase * 2.0)
            buf[i] = wave * env * 0.56
        }
        return buf.toClampedPcm16()
    }

    private fun DoubleArray.toClampedPcm16(): ShortArray {
        val out = ShortArray(size)
        for (i in indices) {
            out[i] = softClipSample(this[i] * MAX_PCM_AMPLITUDE)
        }
        return out
    }

    private companion object {
        const val TAG = "SoundEffectsPlayer"
        const val REFERENCE_FOLEY_RATE = 22050.0
        const val MAX_POLYPHONY = 8
        const val MAX_PENDING_QUEUE = 16
        const val MAX_TONE_CACHE = 64
        const val MAX_CROAK_CACHE = 40
        const val DEFAULT_IDLE_TAIL_MS = 2500L
        const val DEFAULT_LEAD_IN_MS = 12L
        const val MAX_PCM_AMPLITUDE = 32767.0
        const val SOFT_CLIP_KNEE = 27850.0
        const val CROAK_GAIN = 1.75

        val TAP_NOTES = listOf(ToneNote(520.0, 48, 0.38))
        val WRONG_NOTES = listOf(
            ToneNote(310.0, 105, 0.46),
            ToneNote(255.0, 145, 0.44)
        )
        val ACHIEVEMENT_NOTES = listOf(
            ToneNote(523.25, 92, 0.54),
            ToneNote(659.25, 92, 0.56),
            ToneNote(783.99, 104, 0.60),
            ToneNote(1046.50, 225, 0.64)
        )
        val SESSION_FINISH_NOTES = listOf(
            ToneNote(440.0, 92, 0.50),
            ToneNote(554.37, 92, 0.54),
            ToneNote(659.25, 112, 0.58),
            ToneNote(880.0, 245, 0.62)
        )
        val STAR_COLLECT_BIG_NOTES = listOf(
            ToneNote(783.99, 68, 0.50),
            ToneNote(987.77, 68, 0.54),
            ToneNote(1174.66, 74, 0.58),
            ToneNote(1567.98, 155, 0.62)
        )
        val STAR_COLLECT_SMALL_NOTES = listOf(
            ToneNote(880.0, 64, 0.48),
            ToneNote(1174.66, 100, 0.54)
        )
        val SHOP_OPEN_NOTES = listOf(
            ToneNote(587.33, 82, 0.50),
            ToneNote(739.99, 82, 0.54),
            ToneNote(880.0, 155, 0.58)
        )
        val SHOP_BUY_NOTES = listOf(
            ToneNote(659.25, 78, 0.54),
            ToneNote(880.0, 78, 0.58),
            ToneNote(1318.51, 180, 0.62)
        )
        val EQUIP_NOTES = listOf(
            ToneNote(587.33, 58, 0.46),
            ToneNote(783.99, 92, 0.52)
        )
        val REEL_TICK_NOTES = listOf(ToneNote(680.0, 32, 0.36))
        val SLOT_MISS_NOTES = listOf(
            ToneNote(392.0, 78, 0.44),
            ToneNote(329.63, 115, 0.40)
        )
        val SLOT_WIN_BIG_NOTES = listOf(
            ToneNote(523.25, 72, 0.52),
            ToneNote(659.25, 72, 0.55),
            ToneNote(783.99, 78, 0.58),
            ToneNote(1046.50, 88, 0.60),
            ToneNote(1318.51, 225, 0.65)
        )
        val SLOT_WIN_SMALL_NOTES = listOf(
            ToneNote(587.33, 72, 0.50),
            ToneNote(783.99, 82, 0.54),
            ToneNote(1046.50, 155, 0.58)
        )
        val KEY_COLLECT_NOTES = listOf(
            ToneNote(987.77, 58, 0.50),
            ToneNote(1318.51, 68, 0.54),
            ToneNote(1567.98, 135, 0.58)
        )
        val CHEST_UNLOCK_NOTES = listOf(
            ToneNote(440.0, 68, 0.48),
            ToneNote(554.37, 72, 0.52),
            ToneNote(659.25, 82, 0.56),
            ToneNote(880.0, 112, 0.60),
            ToneNote(1108.73, 215, 0.64)
        )
        val FROG_HOP_SPLASH_NOTES = listOf(
            ToneNote(360.0, 74, 0.48),
            ToneNote(240.0, 98, 0.45),
            ToneNote(175.0, 145, 0.42)
        )
        val FLY_CATCH_COMMON_NOTES = listOf(
            ToneNote(310.0, 28, 0.42),
            ToneNote(783.99, 68, 0.48)
        )
        val FLY_CATCH_STRIPE_NOTES = listOf(
            ToneNote(340.0, 28, 0.44),
            ToneNote(880.0, 56, 0.50),
            ToneNote(1174.66, 86, 0.54)
        )
        val FLY_CATCH_ROYAL_NOTES = listOf(
            ToneNote(392.0, 28, 0.48),
            ToneNote(987.77, 56, 0.54),
            ToneNote(1318.51, 66, 0.58),
            ToneNote(1567.98, 125, 0.62)
        )
        val PREDATOR_REPEL_NOTES = listOf(
            ToneNote(460.0, 34, 0.46),
            ToneNote(680.0, 62, 0.50)
        )
        val SPAWN_EATEN_NOTES = listOf(
            ToneNote(320.0, 58, 0.48),
            ToneNote(210.0, 95, 0.46)
        )
        val GEM_COLLECT_PEARL_NOTES = listOf(
            ToneNote(783.99, 44, 0.46),
            ToneNote(1046.50, 74, 0.52)
        )
        val GEM_COLLECT_LOTUS_NOTES = listOf(
            ToneNote(659.25, 42, 0.48),
            ToneNote(987.77, 52, 0.52),
            ToneNote(1318.51, 92, 0.56)
        )
        val GEM_COLLECT_DRAGONFLY_NOTES = listOf(
            ToneNote(783.99, 40, 0.50),
            ToneNote(1046.50, 48, 0.54),
            ToneNote(1318.51, 56, 0.58),
            ToneNote(1567.98, 125, 0.62)
        )
        val LOG_BONK_NOTES = listOf(
            ToneNote(230.0, 56, 0.52),
            ToneNote(165.0, 96, 0.48)
        )
        val CHORUS_PAD_0_NOTES = listOf(
            ToneNote(392.00, 58, 0.48), // G4 Emerald Tree Frog
            ToneNote(523.25, 165, 0.56)
        )
        val CHORUS_PAD_1_NOTES = listOf(
            ToneNote(440.00, 58, 0.48), // A4 Sunny Toad
            ToneNote(587.33, 165, 0.56)
        )
        val CHORUS_PAD_2_NOTES = listOf(
            ToneNote(493.88, 58, 0.48), // B4 Sky Glass Frog
            ToneNote(659.25, 165, 0.56)
        )
        val CHORUS_PAD_3_NOTES = listOf(
            ToneNote(587.33, 58, 0.48), // D5 Berry Dart Frog
            ToneNote(783.99, 165, 0.56)
        )
        val SET_BONUS_FANFARE_NOTES = listOf(
            ToneNote(523.25, 88, 0.54),
            ToneNote(659.25, 88, 0.56),
            ToneNote(783.99, 98, 0.60),
            ToneNote(1046.50, 112, 0.62),
            ToneNote(1318.51, 122, 0.64),
            ToneNote(1567.98, 285, 0.68)
        )
        val TAB_SWITCH_NOTES = listOf(ToneNote(620.0, 38, 0.36))
        val BACK_NAV_NOTES = listOf(
            ToneNote(523.25, 42, 0.38),
            ToneNote(415.30, 62, 0.36)
        )
        val LOCKED_BUMP_NOTES = listOf(
            ToneNote(210.0, 62, 0.46),
            ToneNote(175.0, 74, 0.42)
        )
        val DAILY_BONUS_GRAND_NOTES = listOf(
            ToneNote(523.25, 72, 0.54),
            ToneNote(659.25, 72, 0.56),
            ToneNote(783.99, 78, 0.60),
            ToneNote(1046.50, 92, 0.62),
            ToneNote(1318.51, 102, 0.64),
            ToneNote(1567.98, 255, 0.68)
        )
        val BIRTHDAY_FANFARE_NOTES = listOf(
            ToneNote(523.25, 95, 0.54),  // C5
            ToneNote(523.25, 75, 0.52),  // C5
            ToneNote(587.33, 145, 0.56), // D5
            ToneNote(523.25, 145, 0.58), // C5
            ToneNote(698.46, 155, 0.62), // F5
            ToneNote(659.25, 275, 0.65)  // E5
        )
        val BIRTHDAY_BALLOON_POP_NOTES = listOf(
            ToneNote(260.0, 38, 0.62),   // crisp balloon pop thump
            ToneNote(880.0, 62, 0.54),
            ToneNote(1174.66, 78, 0.58),
            ToneNote(1567.98, 175, 0.64)
        )
        val SEASONAL_SURPRISE_OPEN_NOTES = listOf(
            ToneNote(295.0, 36, 0.60),   // crisp cracker-snap / seal-pop thump
            ToneNote(659.25, 65, 0.54),  // E5
            ToneNote(783.99, 72, 0.58),  // G5
            ToneNote(1046.50, 88, 0.62), // C6
            ToneNote(1318.51, 200, 0.66) // E6 festive sparkle finish
        )
        const val FOLEY_PET_CRUNCH = "foley_pet_crunch"
        const val FOLEY_PET_CUDDLE = "foley_pet_cuddle"
        const val FOLEY_PET_CLEAN = "foley_pet_clean"
        const val FOLEY_PET_SCRUB = "foley_pet_scrub"
        const val FOLEY_PET_SHOWER = "foley_pet_shower"
        const val FOLEY_PET_HEART = "foley_pet_heart"
        const val FOLEY_POND_SPLASH = "foley_pond_splash"
        const val FOLEY_FROG_HOP = "foley_frog_hop"
    }
}
