package com.example.audio

import com.example.domain.gamification.FrogStampCatalog
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Synthesis recipe for a distinct species amphibian call/sound.
 * Uses pure mathematical PCM synthesis (frequency glide, amplitude modulation, resonant harmonics,
 * and rhythmic pulses) so every one of the 40 collected stamps—frogs, toads, salamanders, newts,
 * axolotls, olms, sirens, caecilians, and Mythic legends—plays its own unmistakable sound.
 */
data class FrogCroakProfile(
    val stampId: String,
    val callText: String,
    val baseFreqHz: Double,
    val endFreqHz: Double,
    val pulseCount: Int,
    val pulseDurationMs: Int,
    val gapMs: Int,
    val amRateHz: Double,
    val harmonicMix: Double,
    val trillDepth: Double = 0.0,
    val volume: Double = 0.30
)

object FrogCroakSynthesizer {

    val allProfiles: List<FrogCroakProfile> = listOf(
        // === COMMON (#01-#09) ===
        FrogCroakProfile(
            stampId = "stamp_green_tree",
            callText = "Queenk! Queenk!",
            baseFreqHz = 560.0,
            endFreqHz = 740.0,
            pulseCount = 2,
            pulseDurationMs = 115,
            gapMs = 85,
            amRateHz = 36.0,
            harmonicMix = 0.35,
            trillDepth = 0.06
        ),
        FrogCroakProfile(
            stampId = "stamp_european_common",
            callText = "Croo-croo-crook!",
            baseFreqHz = 215.0,
            endFreqHz = 265.0,
            pulseCount = 3,
            pulseDurationMs = 105,
            gapMs = 60,
            amRateHz = 24.0,
            harmonicMix = 0.45,
            trillDepth = 0.04
        ),
        FrogCroakProfile(
            stampId = "stamp_american_bullfrog",
            callText = "Jug-o-rum!",
            baseFreqHz = 128.0,
            endFreqHz = 96.0,
            pulseCount = 2,
            pulseDurationMs = 230,
            gapMs = 95,
            amRateHz = 18.0,
            harmonicMix = 0.62,
            trillDepth = 0.03,
            volume = 0.34
        ),
        FrogCroakProfile(
            stampId = "stamp_wood_frog",
            callText = "Quack-quack-quack!",
            baseFreqHz = 340.0,
            endFreqHz = 290.0,
            pulseCount = 3,
            pulseDurationMs = 70,
            gapMs = 55,
            amRateHz = 42.0,
            harmonicMix = 0.50
        ),
        FrogCroakProfile(
            stampId = "stamp_garden_toad",
            callText = "Qwark... qwark!",
            baseFreqHz = 180.0,
            endFreqHz = 165.0,
            pulseCount = 2,
            pulseDurationMs = 175,
            gapMs = 110,
            amRateHz = 28.0,
            harmonicMix = 0.55
        ),
        FrogCroakProfile(
            stampId = "stamp_spring_peeper",
            callText = "Peep! Peep! Peep!",
            baseFreqHz = 1420.0,
            endFreqHz = 1880.0,
            pulseCount = 3,
            pulseDurationMs = 78,
            gapMs = 68,
            amRateHz = 14.0,
            harmonicMix = 0.16,
            trillDepth = 0.03,
            volume = 0.26
        ),
        FrogCroakProfile(
            stampId = "stamp_smooth_newt",
            callText = "Bloop-swish-bloop!",
            baseFreqHz = 360.0,
            endFreqHz = 590.0,
            pulseCount = 3,
            pulseDurationMs = 82,
            gapMs = 58,
            amRateHz = 18.0,
            harmonicMix = 0.22,
            trillDepth = 0.05
        ),
        FrogCroakProfile(
            stampId = "stamp_spotted_salamander",
            callText = "Chik-chik! Rustle!",
            baseFreqHz = 620.0,
            endFreqHz = 440.0,
            pulseCount = 3,
            pulseDurationMs = 62,
            gapMs = 64,
            amRateHz = 38.0,
            harmonicMix = 0.30,
            trillDepth = 0.04
        ),
        FrogCroakProfile(
            stampId = "stamp_eastern_red_eft",
            callText = "Pip-pip! Moss-step!",
            baseFreqHz = 860.0,
            endFreqHz = 1040.0,
            pulseCount = 2,
            pulseDurationMs = 74,
            gapMs = 70,
            amRateHz = 26.0,
            harmonicMix = 0.20,
            trillDepth = 0.04
        ),

        // === RARE (#10-#19) ===
        FrogCroakProfile(
            stampId = "stamp_red_eyed_tree",
            callText = "Chack! Chack!",
            baseFreqHz = 820.0,
            endFreqHz = 620.0,
            pulseCount = 2,
            pulseDurationMs = 68,
            gapMs = 95,
            amRateHz = 58.0,
            harmonicMix = 0.32
        ),
        FrogCroakProfile(
            stampId = "stamp_blue_dart",
            callText = "Bzzzz-bzzzz!",
            baseFreqHz = 920.0,
            endFreqHz = 980.0,
            pulseCount = 3,
            pulseDurationMs = 95,
            gapMs = 45,
            amRateHz = 68.0,
            harmonicMix = 0.42,
            trillDepth = 0.10
        ),
        FrogCroakProfile(
            stampId = "stamp_glass_frog",
            callText = "Tink! Tink-ting!",
            baseFreqHz = 1240.0,
            endFreqHz = 1480.0,
            pulseCount = 3,
            pulseDurationMs = 80,
            gapMs = 65,
            amRateHz = 14.0,
            harmonicMix = 0.18,
            trillDepth = 0.03
        ),
        FrogCroakProfile(
            stampId = "stamp_pink_axolotl",
            callText = "Blub-blub! Glug!",
            baseFreqHz = 410.0,
            endFreqHz = 880.0,
            pulseCount = 3,
            pulseDurationMs = 90,
            gapMs = 52,
            amRateHz = 16.0,
            harmonicMix = 0.18,
            trillDepth = 0.07
        ),
        FrogCroakProfile(
            stampId = "stamp_fire_salamander",
            callText = "Krr-crackle! Hiss!",
            baseFreqHz = 290.0,
            endFreqHz = 210.0,
            pulseCount = 2,
            pulseDurationMs = 150,
            gapMs = 75,
            amRateHz = 50.0,
            harmonicMix = 0.56,
            trillDepth = 0.08
        ),
        FrogCroakProfile(
            stampId = "stamp_great_crested_newt",
            callText = "Splish-thrumm!",
            baseFreqHz = 250.0,
            endFreqHz = 420.0,
            pulseCount = 2,
            pulseDurationMs = 140,
            gapMs = 70,
            amRateHz = 28.0,
            harmonicMix = 0.44,
            trillDepth = 0.06
        ),
        FrogCroakProfile(
            stampId = "stamp_flying_frog",
            callText = "Whooo-pip-pip!",
            baseFreqHz = 640.0,
            endFreqHz = 1020.0,
            pulseCount = 3,
            pulseDurationMs = 85,
            gapMs = 55,
            amRateHz = 30.0,
            harmonicMix = 0.25,
            trillDepth = 0.09
        ),
        FrogCroakProfile(
            stampId = "stamp_malaysian_leaf",
            callText = "Honk! Kang-kang!",
            baseFreqHz = 370.0,
            endFreqHz = 260.0,
            pulseCount = 2,
            pulseDurationMs = 155,
            gapMs = 90,
            amRateHz = 32.0,
            harmonicMix = 0.56,
            trillDepth = 0.05
        ),
        FrogCroakProfile(
            stampId = "stamp_strawberry_dart",
            callText = "Chirp-chirp-buzz!",
            baseFreqHz = 980.0,
            endFreqHz = 1160.0,
            pulseCount = 3,
            pulseDurationMs = 72,
            gapMs = 42,
            amRateHz = 62.0,
            harmonicMix = 0.34,
            trillDepth = 0.09
        ),
        FrogCroakProfile(
            stampId = "stamp_ringed_caecilian",
            callText = "Thump-burr-burr!",
            baseFreqHz = 165.0,
            endFreqHz = 225.0,
            pulseCount = 3,
            pulseDurationMs = 92,
            gapMs = 54,
            amRateHz = 34.0,
            harmonicMix = 0.48,
            trillDepth = 0.05
        ),

        // === EPIC (#20-#29) ===
        FrogCroakProfile(
            stampId = "stamp_desert_rain",
            callText = "Squeeeak! Meep!",
            baseFreqHz = 1380.0,
            endFreqHz = 1760.0,
            pulseCount = 2,
            pulseDurationMs = 155,
            gapMs = 65,
            amRateHz = 16.0,
            harmonicMix = 0.22,
            trillDepth = 0.05,
            volume = 0.28
        ),
        FrogCroakProfile(
            stampId = "stamp_vietnamese_mossy",
            callText = "Ploop... ploop!",
            baseFreqHz = 430.0,
            endFreqHz = 690.0,
            pulseCount = 2,
            pulseDurationMs = 135,
            gapMs = 100,
            amRateHz = 20.0,
            harmonicMix = 0.28,
            trillDepth = 0.04
        ),
        FrogCroakProfile(
            stampId = "stamp_amazon_milk",
            callText = "Bong-bong-ribbet!",
            baseFreqHz = 390.0,
            endFreqHz = 510.0,
            pulseCount = 3,
            pulseDurationMs = 110,
            gapMs = 65,
            amRateHz = 22.0,
            harmonicMix = 0.34,
            trillDepth = 0.06
        ),
        FrogCroakProfile(
            stampId = "stamp_harlequin_toad",
            callText = "Zing-zing-pip!",
            baseFreqHz = 760.0,
            endFreqHz = 1080.0,
            pulseCount = 3,
            pulseDurationMs = 82,
            gapMs = 48,
            amRateHz = 54.0,
            harmonicMix = 0.30,
            trillDepth = 0.08
        ),
        FrogCroakProfile(
            stampId = "stamp_pumpkin_toadlet",
            callText = "Bzz-glow-pip!",
            baseFreqHz = 1320.0,
            endFreqHz = 1640.0,
            pulseCount = 4,
            pulseDurationMs = 58,
            gapMs = 42,
            amRateHz = 64.0,
            harmonicMix = 0.20,
            trillDepth = 0.07,
            volume = 0.26
        ),
        FrogCroakProfile(
            stampId = "stamp_cave_olm",
            callText = "Echo-drip... ping!",
            baseFreqHz = 680.0,
            endFreqHz = 1140.0,
            pulseCount = 3,
            pulseDurationMs = 128,
            gapMs = 72,
            amRateHz = 12.0,
            harmonicMix = 0.16,
            trillDepth = 0.06
        ),
        FrogCroakProfile(
            stampId = "stamp_japanese_giant_salamander",
            callText = "WHOOOM-river-rumble!",
            baseFreqHz = 104.0,
            endFreqHz = 82.0,
            pulseCount = 2,
            pulseDurationMs = 245,
            gapMs = 100,
            amRateHz = 15.0,
            harmonicMix = 0.65,
            trillDepth = 0.03,
            volume = 0.34
        ),
        FrogCroakProfile(
            stampId = "stamp_greater_siren",
            callText = "Tik-tik-sing!",
            baseFreqHz = 540.0,
            endFreqHz = 920.0,
            pulseCount = 4,
            pulseDurationMs = 68,
            gapMs = 44,
            amRateHz = 40.0,
            harmonicMix = 0.28,
            trillDepth = 0.08
        ),
        FrogCroakProfile(
            stampId = "stamp_purple_indian",
            callText = "Cluck-cluck-cluck!",
            baseFreqHz = 490.0,
            endFreqHz = 360.0,
            pulseCount = 4,
            pulseDurationMs = 62,
            gapMs = 45,
            amRateHz = 46.0,
            harmonicMix = 0.46
        ),
        FrogCroakProfile(
            stampId = "stamp_starry_reed",
            callText = "Chime-chink-chink!",
            baseFreqHz = 1040.0,
            endFreqHz = 1380.0,
            pulseCount = 3,
            pulseDurationMs = 88,
            gapMs = 55,
            amRateHz = 22.0,
            harmonicMix = 0.22,
            trillDepth = 0.05
        ),

        // === MYTHIC (#30-#36 — Increasingly Musical & Majestic Fanfares!) ===
        FrogCroakProfile(
            stampId = "stamp_golden_toad",
            callText = "Shimmerrr-croak!",
            baseFreqHz = 523.25,
            endFreqHz = 783.99,
            pulseCount = 3,
            pulseDurationMs = 120,
            gapMs = 55,
            amRateHz = 32.0,
            harmonicMix = 0.36,
            trillDepth = 0.08
        ),
        FrogCroakProfile(
            stampId = "stamp_koi_salamander",
            callText = "Sakura-ploop-chime!",
            baseFreqHz = 587.33,
            endFreqHz = 880.0,
            pulseCount = 3,
            pulseDurationMs = 125,
            gapMs = 52,
            amRateHz = 20.0,
            harmonicMix = 0.26,
            trillDepth = 0.07
        ),
        FrogCroakProfile(
            stampId = "stamp_starlight_axolotl",
            callText = "Starlight-blub-chime!",
            baseFreqHz = 880.0,
            endFreqHz = 1567.98,
            pulseCount = 4,
            pulseDurationMs = 108,
            gapMs = 48,
            amRateHz = 24.0,
            harmonicMix = 0.24,
            trillDepth = 0.10
        ),
        FrogCroakProfile(
            stampId = "stamp_aurora_glass",
            callText = "Aurora-prism-shimmer!",
            baseFreqHz = 783.99,
            endFreqHz = 1396.91,
            pulseCount = 4,
            pulseDurationMs = 120,
            gapMs = 46,
            amRateHz = 18.0,
            harmonicMix = 0.22,
            trillDepth = 0.11
        ),
        FrogCroakProfile(
            stampId = "stamp_jade_dragon",
            callText = "Jade-Dragon-Gong!",
            baseFreqHz = 293.66,
            endFreqHz = 587.33,
            pulseCount = 4,
            pulseDurationMs = 138,
            gapMs = 48,
            amRateHz = 24.0,
            harmonicMix = 0.50,
            trillDepth = 0.08,
            volume = 0.33
        ),
        FrogCroakProfile(
            stampId = "stamp_solar_phoenix",
            callText = "Solar-Flare-Crescendo!",
            baseFreqHz = 659.25,
            endFreqHz = 1318.51,
            pulseCount = 4,
            pulseDurationMs = 112,
            gapMs = 40,
            amRateHz = 34.0,
            harmonicMix = 0.36,
            trillDepth = 0.10,
            volume = 0.33
        ),
        FrogCroakProfile(
            stampId = "stamp_natterjack_toad",
            callText = "Krrra-krrra-krrra!",
            baseFreqHz = 290.0,
            endFreqHz = 360.0,
            pulseCount = 4,
            pulseDurationMs = 95,
            gapMs = 36,
            amRateHz = 52.0,
            harmonicMix = 0.54,
            trillDepth = 0.06,
            volume = 0.32
        ),
        FrogCroakProfile(
            stampId = "stamp_moonstone_tree",
            callText = "Luna-Chime-Trill!",
            baseFreqHz = 783.99,
            endFreqHz = 1174.66,
            pulseCount = 3,
            pulseDurationMs = 118,
            gapMs = 44,
            amRateHz = 20.0,
            harmonicMix = 0.24,
            trillDepth = 0.12,
            volume = 0.31
        ),
        FrogCroakProfile(
            stampId = "stamp_comet_newt",
            callText = "Comet-Shimmer-Glide!",
            baseFreqHz = 523.25,
            endFreqHz = 1046.50,
            pulseCount = 4,
            pulseDurationMs = 104,
            gapMs = 40,
            amRateHz = 28.0,
            harmonicMix = 0.30,
            trillDepth = 0.11,
            volume = 0.32
        ),
        FrogCroakProfile(
            stampId = "stamp_eclipse_toad",
            callText = "Corona-Thunder-Boom!",
            baseFreqHz = 146.83,
            endFreqHz = 220.0,
            pulseCount = 3,
            pulseDurationMs = 160,
            gapMs = 52,
            amRateHz = 38.0,
            harmonicMix = 0.58,
            trillDepth = 0.05,
            volume = 0.34
        ),
        FrogCroakProfile(
            stampId = "stamp_emperor_pond",
            callText = "Grand Sovereign Fanfare!",
            baseFreqHz = 392.0,
            endFreqHz = 1046.50,
            pulseCount = 5,
            pulseDurationMs = 115,
            gapMs = 38,
            amRateHz = 26.0,
            harmonicMix = 0.44,
            trillDepth = 0.08,
            volume = 0.34
        )
    )

    private val profileByStampId: Map<String, FrogCroakProfile> = allProfiles.associateBy { it.stampId }

    fun profileFor(stampId: String): FrogCroakProfile {
        val canonical = FrogStampCatalog.canonicalId(stampId)
        return profileByStampId[canonical] ?: FrogCroakProfile(
            stampId = canonical,
            callText = "Ribbit! Ribbit!",
            baseFreqHz = 420.0,
            endFreqHz = 580.0,
            pulseCount = 2,
            pulseDurationMs = 120,
            gapMs = 80,
            amRateHz = 32.0,
            harmonicMix = 0.38
        )
    }

    fun synthesizePcm(
        profile: FrogCroakProfile,
        sampleRate: Int = 22050
    ): ShortArray {
        val pulseSamples = (sampleRate * profile.pulseDurationMs) / 1000
        val gapSamples = (sampleRate * profile.gapMs) / 1000
        if (pulseSamples <= 0 || profile.pulseCount <= 0) return ShortArray(0)

        val totalSamples = profile.pulseCount * pulseSamples + (profile.pulseCount - 1) * gapSamples
        val pcm = ShortArray(totalSamples)
        var offset = 0

        for (p in 0 until profile.pulseCount) {
            val pulsePitchScale = 1.0 + (p * 0.045)
            var phase = 0.0
            for (i in 0 until pulseSamples) {
                val frac = i.toDouble() / pulseSamples.toDouble()
                val t = i.toDouble() / sampleRate.toDouble()
                val baseF = (profile.baseFreqHz + (profile.endFreqHz - profile.baseFreqHz) * frac) * pulsePitchScale
                val trill = if (profile.trillDepth > 0.0) {
                    1.0 + profile.trillDepth * sin(2.0 * PI * (profile.amRateHz * 0.5) * t)
                } else {
                    1.0
                }
                val instFreq = baseF * trill
                phase += (2.0 * PI * instFreq) / sampleRate

                val attack = (frac / 0.14).coerceAtMost(1.0)
                val release = exp(-3.4 * (frac - 0.15).coerceAtLeast(0.0))
                val amMod = 0.68 + 0.32 * sin(2.0 * PI * profile.amRateHz * t)
                val env = attack * release * amMod

                val fundamental = sin(phase)
                val harmonic2 = sin(phase * 2.0) * (profile.harmonicMix * 0.65)
                val harmonic3 = sin(phase * 3.0) * (profile.harmonicMix * 0.35)
                val mixed = (fundamental + harmonic2 + harmonic3) / (1.0 + profile.harmonicMix)

                val sample = (mixed * env * profile.volume * Short.MAX_VALUE)
                    .toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                pcm[offset + i] = sample.toShort()
            }
            offset += pulseSamples + if (p < profile.pulseCount - 1) gapSamples else 0
        }
        return pcm
    }
}
