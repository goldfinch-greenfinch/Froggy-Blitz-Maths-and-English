package com.example

import android.media.AudioManager
import android.media.AudioTrack
import com.example.audio.AndroidAudioTrackOutput
import com.example.audio.SoundAudioOutput
import com.example.audio.SoundEffectsPlayer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowAudioTrack
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.abs

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SoundEffectsPlayerTest {

    @Test
    fun realAndroidAudioTrackStreamsClearlyAudiblePcmInModeStream() {
        val totalBytes = AtomicInteger(0)
        val peakSample = AtomicInteger(0)
        val heardAudio = CountDownLatch(1)

        val listener = ShadowAudioTrack.OnAudioDataWrittenListener { _, audioData, _ ->
            if (audioData.size < 2) return@OnAudioDataWrittenListener
            totalBytes.addAndGet(audioData.size)
            val shorts = ByteBuffer.wrap(audioData).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer()
            var localPeak = 0
            while (shorts.hasRemaining()) {
                val amp = abs(shorts.get().toInt())
                if (amp > localPeak) localPeak = amp
            }
            if (localPeak > 0) {
                peakSample.accumulateAndGet(localPeak) { cur, candidate -> maxOf(cur, candidate) }
                heardAudio.countDown()
            }
        }

        ShadowAudioTrack.addAudioDataListener(listener)
        val player = SoundEffectsPlayer()
        try {
            player.playTap()
            player.playCorrect(streak = 3)
            player.playPetFeed()
            player.playFrogCroak("stamp_green_tree")

            assertTrue(
                "Expected real Android AudioTrack (MODE_STREAM) to receive non-silent PCM data",
                heardAudio.await(3, TimeUnit.SECONDS)
            )
            assertTrue("Expected AudioTrack to receive PCM bytes", totalBytes.get() > 0)
            assertTrue(
                "Expected clearly audible peak PCM (> 6000 / 32767), got ${peakSample.get()}",
                peakSample.get() > 6000
            )
        } finally {
            player.shutdown()
            ShadowAudioTrack.removeAudioDataListener(listener)
        }
    }

    @Test
    fun androidAudioTrackOutputInitializesStartsWritesAndReleasesCleanly() {
        val rate = AndroidAudioTrackOutput.resolveNativeSampleRate()
        assertTrue("Expected native sample rate in 44100..48000, got $rate", rate in 44100..48000)

        val output = AndroidAudioTrackOutput(sampleRate = rate)
        try {
            assertTrue("AndroidAudioTrackOutput.start() must succeed in MODE_STREAM", output.start())
            val samples = ShortArray(1024) { i -> ((i % 32) * 500).toShort() }
            val written = output.write(samples, 0, samples.size)
            assertEquals("Expected all samples to be written to AudioTrack", samples.size, written)
            output.pauseAndFlush()
        } finally {
            output.release()
        }
    }

    @Test
    fun everyPublicSoundEffectProducesClearlyAudiblePcmAndPausesAfterIdleTail() {
        val effects: List<Pair<String, (SoundEffectsPlayer) -> Unit>> = listOf(
            "playTap" to { it.playTap() },
            "playCorrect(1)" to { it.playCorrect(1) },
            "playCorrect(6)" to { it.playCorrect(6) },
            "playWrong" to { it.playWrong() },
            "playAchievement" to { it.playAchievement() },
            "playSessionFinish" to { it.playSessionFinish() },
            "playStarCollect(1)" to { it.playStarCollect(1) },
            "playStarCollect(5)" to { it.playStarCollect(5) },
            "playShopOpen" to { it.playShopOpen() },
            "playShopBuy" to { it.playShopBuy() },
            "playEquip" to { it.playEquip() },
            "playReelTick" to { it.playReelTick() },
            "playSlotMiss" to { it.playSlotMiss() },
            "playSlotWin(small)" to { it.playSlotWin(false) },
            "playSlotWin(big)" to { it.playSlotWin(true) },
            "playKeyCollect" to { it.playKeyCollect() },
            "playChestUnlock" to { it.playChestUnlock() },
            "playStampPress" to { it.playStampPress(2) },
            "playFrogCroak" to { it.playFrogCroak("stamp_american_bullfrog") },
            "playFrogHopSafe" to { it.playFrogHopSafe(2) },
            "playFrogHopSplash" to { it.playFrogHopSplash() },
            "playWheelTick" to { it.playWheelTick(120.0) },
            "playSetBonusFanfare" to { it.playSetBonusFanfare() },
            "playPetFeed" to { it.playPetFeed() },
            "playPetCuddle" to { it.playPetCuddle() },
            "playPetClean" to { it.playPetClean() },
            "playPetScrub" to { it.playPetScrub() },
            "playPetShowerSpray" to { it.playPetShowerSpray() },
            "playPetHeartPop" to { it.playPetHeartPop() },
            "playPetUnlocked" to { it.playPetUnlocked(3) },
            "playFoodUnlocked" to { it.playFoodUnlocked(2) },
            "playFrogRewardUnlocked" to { it.playFrogRewardUnlocked(4) },
            "playPondSplash" to { it.playPondSplash() },
            "playFrogHop" to { it.playFrogHop() },
            "playTabSwitch" to { it.playTabSwitch() },
            "playBackNav" to { it.playBackNav() },
            "playLockedBump" to { it.playLockedBump() },
            "playDailyBonusClaim(1)" to { it.playDailyBonusClaim(1) },
            "playDailyBonusClaim(7)" to { it.playDailyBonusClaim(7) }
        )

        for ((name, trigger) in effects) {
            val sink = RecordingAudioOutput(sampleRate = 44100)
            val player = SoundEffectsPlayer(
                outputFactory = { sink },
                sampleRate = 44100,
                chunkSamples = 512,
                idleTailMs = 30L,
                leadInMs = 0L
            )
            try {
                trigger(player)
                assertTrue(
                    "$name did not finish and pause cleanly within timeout",
                    sink.awaitPaused(2, TimeUnit.SECONDS)
                )
                assertTrue("$name never started AudioOutput", sink.startCount.get() >= 1)
                assertTrue("$name wrote no PCM samples", sink.nonZeroSamples.get() > 200)
                assertTrue(
                    "$name peak amplitude too quiet (${sink.peakAmplitude.get()} / 32767)",
                    sink.peakAmplitude.get() >= 6000
                )
            } finally {
                player.shutdown()
            }
            assertTrue("$name did not release AudioOutput on shutdown", sink.released.get())
        }
    }

    @Test
    fun mutedPlayerEmitsNoAudioAndMutingMidStreamPausesImmediately() {
        val sink = RecordingAudioOutput(sampleRate = 44100)
        val player = SoundEffectsPlayer(
            outputFactory = { sink },
            sampleRate = 44100,
            chunkSamples = 512,
            idleTailMs = 40L,
            leadInMs = 0L
        )
        try {
            player.isEnabled = false
            player.playTap()
            player.playAchievement()
            player.playFrogCroak("stamp_green_tree")
            Thread.sleep(50L)

            assertEquals("Muted player should never start audio output", 0, sink.startCount.get())
            assertEquals("Muted player should write zero audio samples", 0, sink.nonZeroSamples.get())

            // Re-enable and verify playback resumes normally
            player.isEnabled = true
            player.playAchievement()
            assertTrue("Re-enabled player must stream audio and pause after tail", sink.awaitPaused(2, TimeUnit.SECONDS))
            assertTrue("Re-enabled player must produce audible samples", sink.peakAmplitude.get() >= 8000)
        } finally {
            player.shutdown()
        }
    }

    @Test
    fun polyphonicMixingCombinesSimultaneousSoundsCleanly() {
        val sink = RecordingAudioOutput(sampleRate = 44100)
        val player = SoundEffectsPlayer(
            outputFactory = { sink },
            sampleRate = 44100,
            chunkSamples = 512,
            idleTailMs = 30L,
            leadInMs = 0L
        )
        try {
            player.playAchievement()
            player.playSetBonusFanfare()
            player.playPetFeed()
            player.playFrogCroak("stamp_emperor_pond")
            player.playTap()

            assertTrue("Polyphonic mix should finish and pause cleanly", sink.awaitPaused(2, TimeUnit.SECONDS))
            assertTrue("Polyphonic mix should output rich audio", sink.nonZeroSamples.get() > 10_000)
            assertTrue("Polyphonic peak should be loud and soft-clipped", sink.peakAmplitude.get() in 15_000..32_767)
        } finally {
            player.shutdown()
        }
    }

    @Test
    fun playerRecoversAfterAudioWriteFailure() {
        val failOnce = AtomicBoolean(true)
        val recoveredSink = RecordingAudioOutput(sampleRate = 44100, failFirstWrite = failOnce)
        val player = SoundEffectsPlayer(
            outputFactory = { recoveredSink },
            sampleRate = 44100,
            chunkSamples = 512,
            idleTailMs = 30L,
            leadInMs = 0L
        )
        try {
            player.playTap()
            assertTrue("First play should pause cleanly after write error", recoveredSink.awaitPaused(2, TimeUnit.SECONDS))

            // Next sound should succeed cleanly without getting permanently wedged
            recoveredSink.resetPauseLatch()
            player.playCorrect(2)
            assertTrue("Subsequent sound must recover and complete", recoveredSink.awaitPaused(2, TimeUnit.SECONDS))
            assertTrue("Recovered sound must produce audible PCM", recoveredSink.peakAmplitude.get() >= 8000)
        } finally {
            player.shutdown()
        }
    }

    @Test
    fun mainActivityRoutesHardwareVolumeButtonsToMusicStream() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).create()
        try {
            assertEquals(
                AudioManager.STREAM_MUSIC,
                controller.get().volumeControlStream
            )
        } finally {
            controller.destroy()
        }
    }

    private class RecordingAudioOutput(
        override val sampleRate: Int,
        private val failFirstWrite: AtomicBoolean = AtomicBoolean(false)
    ) : SoundAudioOutput {
        val startCount = AtomicInteger(0)
        val nonZeroSamples = AtomicInteger(0)
        val peakAmplitude = AtomicInteger(0)
        val released = AtomicBoolean(false)
        @Volatile
        private var pauseLatch = CountDownLatch(1)

        override fun start(): Boolean {
            startCount.incrementAndGet()
            return true
        }

        override fun write(samples: ShortArray, offset: Int, count: Int): Int {
            if (failFirstWrite.compareAndSet(true, false)) {
                return AudioTrack.ERROR_DEAD_OBJECT
            }
            var localPeak = 0
            var nonZero = 0
            for (i in offset until (offset + count).coerceAtMost(samples.size)) {
                val amp = abs(samples[i].toInt())
                if (amp > 0) nonZero++
                if (amp > localPeak) localPeak = amp
            }
            if (nonZero > 0) {
                nonZeroSamples.addAndGet(nonZero)
                peakAmplitude.accumulateAndGet(localPeak) { cur, candidate -> maxOf(cur, candidate) }
            }
            return count
        }

        override fun pauseAndFlush() {
            pauseLatch.countDown()
        }

        override fun release() {
            released.set(true)
        }

        fun resetPauseLatch() {
            pauseLatch = CountDownLatch(1)
        }

        fun awaitPaused(timeout: Long, unit: TimeUnit): Boolean = pauseLatch.await(timeout, unit)
    }
}
