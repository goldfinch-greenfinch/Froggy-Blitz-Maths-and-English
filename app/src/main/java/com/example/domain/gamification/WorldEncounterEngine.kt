package com.example.domain.gamification

import com.example.domain.frog.AccessoryCatalog
import com.example.domain.frog.AccessoryRarity
import com.example.domain.frog.FrogAccessory
import kotlin.math.roundToInt
import kotlin.random.Random

enum class ChestTier(
    val id: String,
    val title: String,
    val subtitle: String,
    val keysRequired: Int,
    val minItems: Int,
    val maxItems: Int,
    val primaryColorHex: Long,
    val trimColorHex: Long,
    val glowColorHex: Long,
    val boostedStampRarity: Boolean
) {
    WOODEN(
        id = "WOODEN",
        title = "Wooden Lily Chest",
        subtitle = "1–2 pond surprises inside",
        keysRequired = 1,
        minItems = 1,
        maxItems = 2,
        primaryColorHex = 0xFF9C6644,
        trimColorHex = 0xFFE9C46A,
        glowColorHex = 0xFFFFE5A3,
        boostedStampRarity = false
    ),
    EMERALD(
        id = "EMERALD",
        title = "Emerald Reef Chest",
        subtitle = "2–3 cool treasures inside",
        keysRequired = 2,
        minItems = 2,
        maxItems = 3,
        primaryColorHex = 0xFF169859,
        trimColorHex = 0xFF56CFE1,
        glowColorHex = 0xFFA3F7D4,
        boostedStampRarity = false
    ),
    ROYAL(
        id = "ROYAL",
        title = "Royal Golden Chest",
        subtitle = "3–4 rare & mythic treasures!",
        keysRequired = 3,
        minItems = 3,
        maxItems = 4,
        primaryColorHex = 0xFF7B61FF,
        trimColorHex = 0xFFFFCA3A,
        glowColorHex = 0xFFFFE680,
        boostedStampRarity = true
    );

    companion object {
        fun fromId(raw: String): ChestTier? = entries.firstOrNull { it.id.equals(raw.trim(), ignoreCase = true) }
    }
}

enum class SlotSymbol(val label: String) {
    SPLASH("Splash"),
    STAR("Gold Stars"),
    KEY("Pond Key"),
    STAMP("Frog Stamp")
}

sealed interface SlotOutcome {
    val reels: List<SlotSymbol>

    data class Nothing(
        override val reels: List<SlotSymbol>,
        val funnyMessage: String
    ) : SlotOutcome

    data class GoldStars(
        override val reels: List<SlotSymbol>,
        val amount: Int,
        val isJackpot: Boolean
    ) : SlotOutcome

    data class Key(
        override val reels: List<SlotSymbol>,
        val count: Int = 1
    ) : SlotOutcome

    data class Stamp(
        override val reels: List<SlotSymbol>,
        val stamp: FrogStamp,
        val isDuplicate: Boolean,
        val duplicateBonusStars: Int
    ) : SlotOutcome
}

sealed interface ChestLootItem {
    data class GoldStars(val amount: Int) : ChestLootItem
    data class Accessory(val accessory: FrogAccessory) : ChestLootItem
    data class Collectible(val item: PondCollectibleItem) : ChestLootItem
    data class PetFood(val food: PetFoodItem) : ChestLootItem
    data class Stamp(
        val stamp: FrogStamp,
        val isDuplicate: Boolean,
        val duplicateBonusStars: Int
    ) : ChestLootItem
}

sealed interface LilyPadPrize {
    data object Splash : LilyPadPrize
    data class GoldStars(val amount: Int) : LilyPadPrize
    data class Key(val count: Int = 1) : LilyPadPrize
    data class PetFood(val food: PetFoodItem) : LilyPadPrize
    data class Stamp(
        val stamp: FrogStamp,
        val isDuplicate: Boolean,
        val duplicateBonusStars: Int
    ) : LilyPadPrize
}

// === Risk-or-Keep Frog Hop ===

sealed interface FrogHopBonusPrize {
    data class Key(val count: Int = 1) : FrogHopBonusPrize
    data class Stamp(
        val stamp: FrogStamp,
        val isDuplicate: Boolean,
        val duplicateBonusStars: Int
    ) : FrogHopBonusPrize
    data class Collectible(val item: PondCollectibleItem) : FrogHopBonusPrize
    data class ExtraGold(val amount: Int) : FrogHopBonusPrize
}

sealed interface FrogHopStepOutcome {
    data class Safe(
        val stepReached: Int,
        val newPotStars: Int,
        val bonusPrize: FrogHopBonusPrize?
    ) : FrogHopStepOutcome

    data class Splashed(
        val lostPotStars: Int,
        val funnyMessage: String
    ) : FrogHopStepOutcome
}

// === Tadpole Wheel of Fortune (15+ Streak Special) ===

enum class TadpoleWheelSlice(
    val shortLabel: String,
    val colorHex: Long,
    val textHex: Long,
    val weight: Int
) {
    STARS_12("12 ★", 0xFFFFE5A3, 0xFF5C3A00, 22),
    STARS_20("20 ★", 0xFFB8F2E6, 0xFF0A4D3C, 16),
    STARS_16("16 ★", 0xFFD6F7E2, 0xFF0A5C34, 18),
    MYSTERY_KEY("1 KEY", 0xFFCAF0F8, 0xFF035388, 12),
    STARS_35("35 ★", 0xFFFFD6A5, 0xFF7A3E00, 9),
    POND_TOKEN("POND!", 0xFFFFD6E0, 0xFF8A1C4A, 6),
    RARE_STAMP("STAMP", 0xFFECE7FF, 0xFF4B2FD4, 14),
    DOUBLE_KEY("2 KEYS", 0xFF90E0EF, 0xFF023E8A, 3)
}

sealed interface TadpoleWheelPrize {
    data class GoldStars(val amount: Int) : TadpoleWheelPrize
    data class Key(val count: Int) : TadpoleWheelPrize
    data class Collectible(val item: PondCollectibleItem) : TadpoleWheelPrize
    data class Stamp(
        val stamp: FrogStamp,
        val isDuplicate: Boolean,
        val duplicateBonusStars: Int
    ) : TadpoleWheelPrize
}

data class TadpoleWheelOutcome(
    val sliceIndex: Int,
    val slice: TadpoleWheelSlice,
    val prize: TadpoleWheelPrize
)

sealed interface WorldEncounter {
    data class SlotMachine(
        val hasSpun: Boolean = false,
        val outcome: SlotOutcome? = null,
        val isRevealComplete: Boolean = false
    ) : WorldEncounter

    data class TreasureChest(
        val tier: ChestTier,
        val isOpened: Boolean = false,
        val loot: List<ChestLootItem> = emptyList()
    ) : WorldEncounter

    data class LuckyLilyPads(
        val pads: List<LilyPadPrize>,
        val pickedIndex: Int? = null
    ) : WorldEncounter

    data class RiskOrKeepHop(
        val currentStep: Int = 0, // 0 = bank, 1..3 = lily pads
        val potStars: Int = 0,
        val bonusPrize: FrogHopBonusPrize? = null,
        val hasSplashed: Boolean = false,
        val hasBanked: Boolean = false,
        val statusMessage: String = ""
    ) : WorldEncounter

    data class TadpoleWheel(
        val streakMilestone: Int,
        val hasSpun: Boolean = false,
        val outcome: TadpoleWheelOutcome? = null,
        val isRevealComplete: Boolean = false
    ) : WorldEncounter

    data class FlyFrenzy(
        val isFinished: Boolean = false,
        val starsEarned: Int = 0,
        val fliesCaught: Int = 0,
        val caughtByType: Map<FlyType, Int> = emptyMap(),
        val bestScore: Int = 0,
        val isNewHighScore: Boolean = false
    ) : WorldEncounter

    data class FrogspawnDefence(
        val isFinished: Boolean = false,
        val goldEarned: Int = 0,
        val survivingEggs: Int = 0,
        val totalEggs: Int = FrogspawnDefenceEngine.INITIAL_EGG_COUNT,
        val predatorsRepelled: Int = 0,
        val survivingByType: Map<FrogspawnType, Int> = emptyMap(),
        val bestScore: Int = 0,
        val isNewHighScore: Boolean = false
    ) : WorldEncounter

    data class TadpoleDash(
        val isFinished: Boolean = false,
        val starsEarned: Int = 0,
        val gemsCollected: Int = 0,
        val hazardsDodged: Int = 0,
        val bestCombo: Int = 0,
        val collectedByType: Map<StreamObjectType, Int> = emptyMap(),
        val bestScore: Int = 0,
        val isNewHighScore: Boolean = false
    ) : WorldEncounter

    data class CroakChorus(
        val isFinished: Boolean = false,
        val starsEarned: Int = 0,
        val roundsCleared: Int = 0,
        val longestPattern: Int = 0,
        val totalCorrectNotes: Int = 0,
        val bestScore: Int = 0,
        val isNewHighScore: Boolean = false
    ) : WorldEncounter

    data class LilyPadLeap(
        val isFinished: Boolean = false,
        val starsEarned: Int = 0,
        val padsLanded: Int = 0,
        val dragonfliesCaught: Int = 0,
        val bestCombo: Int = 0,
        val splashedOut: Boolean = false,
        val bestScore: Int = 0,
        val isNewHighScore: Boolean = false
    ) : WorldEncounter

    data class PebbleSkim(
        val isFinished: Boolean = false,
        val starsEarned: Int = 0,
        val targetsHit: Int = 0,
        val totalSkips: Int = 0,
        val bestShotSkips: Int = 0,
        val bestScore: Int = 0,
        val isNewHighScore: Boolean = false
    ) : WorldEncounter

    data class FireflyConnect(
        val isFinished: Boolean = false,
        val starsEarned: Int = 0,
        val constellationsCleared: Int = 0,
        val longestPath: Int = 0,
        val totalLinksMade: Int = 0,
        val bestScore: Int = 0,
        val isNewHighScore: Boolean = false
    ) : WorldEncounter

    data class SeasonalSurprise(
        val season: SeasonalEvent,
        val isOpened: Boolean = false,
        val prize: SeasonalEncounterPrize? = null,
        val festiveNote: String = ""
    ) : WorldEncounter

    data class PondShop(
        val offeredItemIds: List<String> = emptyList(),
        val previewRarities: List<AccessoryRarity> = emptyList(),
        val maxAffordable: Boolean = true
    ) : WorldEncounter
}

object WorldEncounterEngine {

    const val TADPOLE_WHEEL_STREAK_INTERVAL = 15
    const val FROG_HOP_MAX_STEPS = 3
    const val FROG_HOP_START_POT_STARS = 8

    private val splashMessages = listOf(
        "Splish-splash! Just ripples this time!",
        "Ribbit! A cheeky tadpole stole the prize!",
        "Plop! Empty lily pad — better luck next time!",
        "Almost! Keep hopping for the next pond surprise!"
    )

    private val hopSplashMessages = listOf(
        "Kerplunk! That lily pad tipped right into the pond!",
        "Splash! A wobbly pad sent the stars swimming!",
        "Plop! So close—keep hopping for the next adventure!"
    )

    /**
     * Decides whether a random pond encounter appears after a correct quiz answer.
     * Tuned to average ~10 correct answers (min gap 7, mode & median 10) so quizzes stay
     * snappy while pond surprises arrive at an exciting pace.
     */
    fun shouldTriggerEncounter(
        correctSinceLastEncounter: Int,
        rng: Random = Random.Default
    ): Boolean {
        val chance = when {
            correctSinceLastEncounter < 7 -> 0f
            correctSinceLastEncounter == 7 -> 0.10f
            correctSinceLastEncounter == 8 -> 0.16f
            correctSinceLastEncounter == 9 -> 0.24f
            correctSinceLastEncounter == 10 -> 0.34f
            correctSinceLastEncounter == 11 -> 0.44f
            else -> 0.55f
        }
        return chance > 0f && rng.nextFloat() < chance
    }

    /**
     * Special celebratory Tadpole Wheel of Fortune ONLY triggers on big hot streaks
     * (every 15+ streak milestone: 15, 30, 45, ...).
     */
    fun shouldTriggerTadpoleWheel(currentStreak: Int): Boolean =
        currentStreak >= TADPOLE_WHEEL_STREAK_INTERVAL &&
            currentStreak % TADPOLE_WHEEL_STREAK_INTERVAL == 0

    /**
     * Picks which random world encounter spawns across the signature pond encounters.
     * Mystery Pond Shop is intentionally the most common random encounter in both modes!
     *
     * Outside holiday seasons ([SeasonalEvent.NONE]):
     * - 12% Mystery Pond Shop (strictly most common!)
     * - 8% each for the other 11 regular encounters (Slot, Lucky Lily-Pads, Frog Hop,
     *   Treasure Chest, Fly Frenzy, Frogspawn Defence, Tadpole Dash, Croak Chorus,
     *   Lily Pad Leap, Pebble Skim, Firefly Connect)
     *
     * During an active UK seasonal event ([SeasonalEvent.isActiveHoliday]):
     * - 16% Mystery Pond Shop (strictly most common!)
     * - 7% Seasonal Surprise (strictly no more common than any other encounter!)
     * - 7% each for the other 11 regular encounters
     */
    fun rollWorldEncounter(
        currentKeys: Int,
        ownedStampIds: Set<String>,
        rng: Random = Random.Default,
        ownedFoodIds: Set<String> = emptySet(),
        ownedCritterIds: Set<String> = emptySet(),
        activeSeason: SeasonalEvent = SeasonalEvent.NONE
    ): WorldEncounter {
        val r = rng.nextInt(100)
        if (activeSeason.isActiveHoliday) {
            return when {
                r < 7 -> WorldEncounter.SeasonalSurprise(season = activeSeason)
                r < 23 -> WorldEncounter.PondShop()
                r < 30 -> WorldEncounter.SlotMachine()
                r < 37 -> WorldEncounter.LuckyLilyPads(
                    pads = generateLuckyLilyPads(
                        ownedStampIds = ownedStampIds,
                        rng = rng,
                        ownedFoodIds = ownedFoodIds,
                        ownedCritterIds = ownedCritterIds
                    )
                )
                r < 44 -> WorldEncounter.RiskOrKeepHop()
                r < 51 -> WorldEncounter.TreasureChest(tier = rollChestTier(currentKeys, rng))
                r < 58 -> WorldEncounter.FlyFrenzy()
                r < 65 -> WorldEncounter.FrogspawnDefence()
                r < 72 -> WorldEncounter.TadpoleDash()
                r < 79 -> WorldEncounter.CroakChorus()
                r < 86 -> WorldEncounter.LilyPadLeap()
                r < 93 -> WorldEncounter.PebbleSkim()
                else -> WorldEncounter.FireflyConnect()
            }
        }
        return when {
            r < 12 -> WorldEncounter.PondShop()
            r < 20 -> WorldEncounter.SlotMachine()
            r < 28 -> WorldEncounter.LuckyLilyPads(
                pads = generateLuckyLilyPads(
                    ownedStampIds = ownedStampIds,
                    rng = rng,
                    ownedFoodIds = ownedFoodIds,
                    ownedCritterIds = ownedCritterIds
                )
            )
            r < 36 -> WorldEncounter.RiskOrKeepHop()
            r < 44 -> WorldEncounter.TreasureChest(tier = rollChestTier(currentKeys, rng))
            r < 52 -> WorldEncounter.FlyFrenzy()
            r < 60 -> WorldEncounter.FrogspawnDefence()
            r < 68 -> WorldEncounter.TadpoleDash()
            r < 76 -> WorldEncounter.CroakChorus()
            r < 84 -> WorldEncounter.LilyPadLeap()
            r < 92 -> WorldEncounter.PebbleSkim()
            else -> WorldEncounter.FireflyConnect()
        }
    }

    private fun rollChestTier(currentKeys: Int, rng: Random): ChestTier {
        val r = rng.nextInt(100)
        return if (currentKeys >= 3) {
            when {
                r < 48 -> ChestTier.WOODEN
                r < 82 -> ChestTier.EMERALD
                else -> ChestTier.ROYAL
            }
        } else {
            when {
                r < 62 -> ChestTier.WOODEN
                r < 90 -> ChestTier.EMERALD
                else -> ChestTier.ROYAL
            }
        }
    }

    /**
     * Pure game-of-chance Pond Slot Machine probabilities (no pity or guaranteed wins):
     * - 44% Nothing (splashes & dramatic 2-match teases)
     * - 32% Gold Stars (10..80, skewed across the range with big jackpots >= 40★)
     * - 10% Pond Key
     * - 14% Encounter Frog Stamp!
     */
    fun rollSlotOutcome(
        ownedStampIds: Set<String>,
        rng: Random = Random.Default
    ): SlotOutcome {
        val roll = rng.nextInt(100)
        return when {
            roll < 44 -> {
                SlotOutcome.Nothing(
                    reels = generateMissReels(rng),
                    funnyMessage = splashMessages[rng.nextInt(splashMessages.size)]
                )
            }
            roll < 76 -> {
                val gold = rollWeightedGold(min = 10, max = 80, rng = rng)
                SlotOutcome.GoldStars(
                    reels = listOf(SlotSymbol.STAR, SlotSymbol.STAR, SlotSymbol.STAR),
                    amount = gold,
                    isJackpot = gold >= 40
                )
            }
            roll < 86 -> {
                SlotOutcome.Key(
                    reels = listOf(SlotSymbol.KEY, SlotSymbol.KEY, SlotSymbol.KEY),
                    count = 1
                )
            }
            else -> {
                val stamp = FrogStampCatalog.rollStamp(ownedStampIds = ownedStampIds, boostedRarity = false, rng = rng)
                val isDup = stamp.id in ownedStampIds
                SlotOutcome.Stamp(
                    reels = listOf(SlotSymbol.STAMP, SlotSymbol.STAMP, SlotSymbol.STAMP),
                    stamp = stamp,
                    isDuplicate = isDup,
                    duplicateBonusStars = if (isDup) stamp.rarity.duplicateBonusStars else 0
                )
            }
        }
    }

    /**
     * Pure-chance single hop in Risk-or-Keep Frog Hop (3 steps, no pity auto-wins).
     * Escalating risk makes banking vs pushing your luck genuinely rewarding (~17.5% full clear):
     * - Step 1: 72% safe -> sets pot to 8 Gold Stars
     * - Step 2: 58% safe -> doubles pot to 16 Gold Stars
     * - Step 3: 42% safe -> doubles pot to 32 Gold Stars + Pad 3 Mystery Bonus:
     *   35% Extra Gold (+18★), 35% 2 Pond Keys, 18% Boosted Frog Stamp, 12% Epic Pond Collectible
     */
    fun safeChanceForFrogHopStep(nextStep: Int): Float = when (nextStep) {
        1 -> 0.72f
        2 -> 0.58f
        3 -> 0.42f
        else -> 0f
    }

    fun rollFrogHopStep(
        currentStep: Int,
        currentPotStars: Int,
        ownedStampIds: Set<String>,
        ownedCollectibleIds: Set<String> = emptySet(),
        rng: Random = Random.Default,
        levelsCompleted: Int = Int.MAX_VALUE
    ): FrogHopStepOutcome {
        val nextStep = (currentStep + 1).coerceIn(1, FROG_HOP_MAX_STEPS)
        val safeChance = safeChanceForFrogHopStep(nextStep)
        if (rng.nextFloat() >= safeChance) {
            return FrogHopStepOutcome.Splashed(
                lostPotStars = currentPotStars,
                funnyMessage = hopSplashMessages[rng.nextInt(hopSplashMessages.size)]
            )
        }

        val newPot = if (currentPotStars <= 0) FROG_HOP_START_POT_STARS else currentPotStars * 2
        val bonusPrize: FrogHopBonusPrize? = if (nextStep >= FROG_HOP_MAX_STEPS) {
            val bonusRoll = rng.nextInt(100)
            when {
                bonusRoll < 28 -> FrogHopBonusPrize.ExtraGold(18)
                bonusRoll < 56 -> FrogHopBonusPrize.Key(2)
                bonusRoll < 88 -> {
                    val stamp = FrogStampCatalog.rollStamp(
                        ownedStampIds = ownedStampIds,
                        boostedRarity = true,
                        rng = rng
                    )
                    val isDup = stamp.id in ownedStampIds
                    FrogHopBonusPrize.Stamp(
                        stamp = stamp,
                        isDuplicate = isDup,
                        duplicateBonusStars = if (isDup) stamp.rarity.duplicateBonusStars else 0
                    )
                }
                else -> {
                    val collectible = PondCollectibleCatalog.rollUnownedCollectible(
                        ownedIds = ownedCollectibleIds,
                        maxRarity = CollectibleRarity.EPIC,
                        levelsCompleted = levelsCompleted,
                        rng = rng
                    )
                    if (collectible != null) {
                        FrogHopBonusPrize.Collectible(collectible)
                    } else {
                        FrogHopBonusPrize.ExtraGold(22)
                    }
                }
            }
        } else null

        return FrogHopStepOutcome.Safe(
            stepReached = nextStep,
            newPotStars = newPot,
            bonusPrize = bonusPrize
        )
    }

    /**
     * Weighted pure-chance spin for the celebratory Tadpole Wheel of Fortune (15+ hot streaks).
     * Total weights sum to 100 across 8 slices; every spin wins a generous hot-streak prize.
     */
    fun rollTadpoleWheelOutcome(
        ownedStampIds: Set<String>,
        ownedCollectibleIds: Set<String> = emptySet(),
        rng: Random = Random.Default,
        levelsCompleted: Int = Int.MAX_VALUE
    ): TadpoleWheelOutcome {
        val slices = TadpoleWheelSlice.entries
        val totalWeight = slices.sumOf { it.weight }
        var roll = rng.nextInt(totalWeight)
        var pickedIndex = 0
        for (i in slices.indices) {
            if (roll < slices[i].weight) {
                pickedIndex = i
                break
            }
            roll -= slices[i].weight
        }
        val slice = slices[pickedIndex]
        val prize: TadpoleWheelPrize = when (slice) {
            TadpoleWheelSlice.STARS_12 -> TadpoleWheelPrize.GoldStars(12)
            TadpoleWheelSlice.STARS_16 -> TadpoleWheelPrize.GoldStars(16)
            TadpoleWheelSlice.STARS_20 -> TadpoleWheelPrize.GoldStars(20)
            TadpoleWheelSlice.STARS_35 -> TadpoleWheelPrize.GoldStars(35)
            TadpoleWheelSlice.MYSTERY_KEY -> TadpoleWheelPrize.Key(1)
            TadpoleWheelSlice.DOUBLE_KEY -> TadpoleWheelPrize.Key(2)
            TadpoleWheelSlice.POND_TOKEN -> {
                val item = PondCollectibleCatalog.rollUnownedCollectible(
                    ownedIds = ownedCollectibleIds,
                    maxRarity = CollectibleRarity.MYTHIC,
                    levelsCompleted = levelsCompleted,
                    rng = rng
                )
                if (item != null) TadpoleWheelPrize.Collectible(item) else TadpoleWheelPrize.GoldStars(35)
            }
            TadpoleWheelSlice.RARE_STAMP -> {
                val stamp = FrogStampCatalog.rollStamp(
                    ownedStampIds = ownedStampIds,
                    boostedRarity = true,
                    rng = rng
                )
                val isDup = stamp.id in ownedStampIds
                TadpoleWheelPrize.Stamp(
                    stamp = stamp,
                    isDuplicate = isDup,
                    duplicateBonusStars = if (isDup) stamp.rarity.duplicateBonusStars else 0
                )
            }
        }
        return TadpoleWheelOutcome(
            sliceIndex = pickedIndex,
            slice = slice,
            prize = prize
        )
    }

    /**
     * Generates skewed gold amounts cleanly distributed across the full [[min], [max]] range:
     * - 45% lower tier (0%..22% of span)
     * - 32% solid tier (22%..48% of span)
     * - 15% high tier (48%..72% of span)
     * - 6% big win tier (72%..90% of span)
     * - 2% MEGA JACKPOT tier (90%..100% of span)
     */
    fun rollWeightedGold(min: Int = 10, max: Int = 80, rng: Random = Random.Default): Int {
        if (max <= min) return min
        val r = rng.nextInt(1000)
        val fraction = when {
            r < 450 -> rng.nextFloat() * 0.22f
            r < 770 -> 0.22f + rng.nextFloat() * 0.26f
            r < 920 -> 0.48f + rng.nextFloat() * 0.24f
            r < 980 -> 0.72f + rng.nextFloat() * 0.18f
            else -> 0.90f + rng.nextFloat() * 0.10f
        }
        val span = max - min
        return (min + (span * fraction).roundToInt()).coerceIn(min, max)
    }

    private fun generateMissReels(rng: Random): List<SlotSymbol> {
        val all = SlotSymbol.entries
        if (rng.nextFloat() < 0.36f) {
            val tease = listOf(SlotSymbol.STAR, SlotSymbol.KEY, SlotSymbol.STAMP)[rng.nextInt(3)]
            return listOf(tease, tease, SlotSymbol.SPLASH)
        }
        val a = all[rng.nextInt(all.size)]
        val b = all[rng.nextInt(all.size)]
        var c = all[rng.nextInt(all.size)]
        if (a == b && b == c) {
            c = SlotSymbol.SPLASH
            if (a == SlotSymbol.SPLASH) return listOf(SlotSymbol.SPLASH, SlotSymbol.STAR, SlotSymbol.SPLASH)
        }
        return listOf(a, b, c)
    }

    /**
     * Rolls 1 or more loot items for a key-locked Treasure Chest.
     * Stamps remain rare & exciting; higher-tier chests meaningfully improve gear, collectibles,
     * and stamp odds without flooding collections.
     */
    fun rollChestLoot(
        tier: ChestTier,
        ownedAccessoryIds: Set<String>,
        ownedStampIds: Set<String>,
        rng: Random = Random.Default,
        ownedCollectibleIds: Set<String> = emptySet(),
        levelsCompleted: Int = Int.MAX_VALUE,
        ownedFoodIds: Set<String> = emptySet(),
        ownedCritterIds: Set<String> = emptySet()
    ): List<ChestLootItem> {
        val itemCount = rng.nextInt(tier.minItems, tier.maxItems + 1)
        val results = mutableListOf<ChestLootItem>()
        val tempOwnedAcc = ownedAccessoryIds.toMutableSet()
        val tempOwnedStamps = ownedStampIds.toMutableSet()
        val tempOwnedCollectibles = ownedCollectibleIds.toMutableSet()
        val tempOwnedFoods = ownedFoodIds.toMutableSet()

        val (goldCutoff, gearCutoff) = when (tier) {
            ChestTier.WOODEN -> 60 to 82   // 60% Gold, 22% Gear/Food/Collectible, 18% Encounter Stamp
            ChestTier.EMERALD -> 47 to 74  // 47% Gold, 27% Gear/Food/Collectible, 26% Encounter Stamp
            ChestTier.ROYAL -> 35 to 65    // 35% Gold, 30% Gear/Food/Collectible, 35% Encounter Stamp (boosted!)
        }

        val petFoodShare = when (tier) {
            ChestTier.WOODEN -> 0.28f
            ChestTier.EMERALD -> 0.28f
            ChestTier.ROYAL -> 0.24f
        }

        val maxFoodRarity = when (tier) {
            ChestTier.WOODEN -> CollectibleRarity.UNCOMMON
            ChestTier.EMERALD -> CollectibleRarity.EPIC
            ChestTier.ROYAL -> CollectibleRarity.LEGENDARY
        }

        val collectibleShare = when (tier) {
            ChestTier.WOODEN -> 0.24f
            ChestTier.EMERALD -> 0.34f
            ChestTier.ROYAL -> 0.42f
        }

        val maxCollectibleRarity = when (tier) {
            ChestTier.WOODEN -> CollectibleRarity.UNCOMMON
            ChestTier.EMERALD -> CollectibleRarity.RARE
            ChestTier.ROYAL -> CollectibleRarity.MYTHIC
        }

        for (i in 0 until itemCount) {
            val roll = rng.nextInt(100)
            when {
                roll < goldCutoff -> {
                    val gold = when (tier) {
                        ChestTier.WOODEN -> rollWeightedGold(min = 10, max = 24, rng = rng)
                        ChestTier.EMERALD -> rollWeightedGold(min = 16, max = 38, rng = rng)
                        ChestTier.ROYAL -> rollWeightedGold(min = 24, max = 60, rng = rng)
                    }
                    results.add(ChestLootItem.GoldStars(gold))
                }
                roll < gearCutoff -> {
                    val maybeFood = if (rng.nextFloat() < petFoodShare) {
                        PetFoodCatalog.rollUnownedFood(
                            ownedFoodIds = tempOwnedFoods,
                            ownedCritterIds = ownedCritterIds,
                            maxRarity = maxFoodRarity,
                            rng = rng
                        )
                    } else null

                    if (maybeFood != null) {
                        tempOwnedFoods.add(maybeFood.id)
                        results.add(ChestLootItem.PetFood(maybeFood))
                    } else {
                        val maybeCollectible = if (rng.nextFloat() < collectibleShare) {
                            PondCollectibleCatalog.rollUnownedCollectible(
                                ownedIds = tempOwnedCollectibles,
                                maxRarity = maxCollectibleRarity,
                                levelsCompleted = levelsCompleted,
                                rng = rng
                            )
                        } else null

                        if (maybeCollectible != null) {
                            tempOwnedCollectibles.add(maybeCollectible.id)
                            results.add(ChestLootItem.Collectible(maybeCollectible))
                        } else {
                            val acc = pickChestAccessory(tier, tempOwnedAcc, levelsCompleted, rng)
                            if (acc != null) {
                                tempOwnedAcc.add(acc.id)
                                results.add(ChestLootItem.Accessory(acc))
                            } else {
                                val fallbackFood = PetFoodCatalog.rollUnownedFood(
                                    ownedFoodIds = tempOwnedFoods,
                                    ownedCritterIds = ownedCritterIds,
                                    maxRarity = maxFoodRarity,
                                    rng = rng
                                )
                                if (fallbackFood != null) {
                                    tempOwnedFoods.add(fallbackFood.id)
                                    results.add(ChestLootItem.PetFood(fallbackFood))
                                } else {
                                    val fallbackCollectible = PondCollectibleCatalog.rollUnownedCollectible(
                                        ownedIds = tempOwnedCollectibles,
                                        maxRarity = maxCollectibleRarity,
                                        levelsCompleted = levelsCompleted,
                                        rng = rng
                                    )
                                    if (fallbackCollectible != null) {
                                        tempOwnedCollectibles.add(fallbackCollectible.id)
                                        results.add(ChestLootItem.Collectible(fallbackCollectible))
                                    } else {
                                        val bonus = when (tier) {
                                            ChestTier.WOODEN -> 16
                                            ChestTier.EMERALD -> 26
                                            ChestTier.ROYAL -> 40
                                        }
                                        results.add(ChestLootItem.GoldStars(bonus))
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {
                    val stamp = FrogStampCatalog.rollStamp(
                        ownedStampIds = tempOwnedStamps,
                        boostedRarity = tier.boostedStampRarity,
                        rng = rng
                    )
                    val isDup = stamp.id in tempOwnedStamps
                    tempOwnedStamps.add(stamp.id)
                    results.add(
                        ChestLootItem.Stamp(
                            stamp = stamp,
                            isDuplicate = isDup,
                            duplicateBonusStars = if (isDup) stamp.rarity.duplicateBonusStars else 0
                        )
                    )
                }
            }
        }
        return results
    }

    private fun pickChestAccessory(
        tier: ChestTier,
        ownedIds: Set<String>,
        levelsCompleted: Int,
        rng: Random
    ): FrogAccessory? {
        val unowned = AccessoryCatalog.all.filter { it.id !in ownedIds && !it.isSetBonusExclusive }
        if (unowned.isEmpty()) return null

        val tierWeights: Map<AccessoryRarity, Int> = when (tier) {
            ChestTier.WOODEN -> mapOf(
                AccessoryRarity.COMMON to 70,
                AccessoryRarity.UNCOMMON to 30
            )
            ChestTier.EMERALD -> mapOf(
                AccessoryRarity.UNCOMMON to 42,
                AccessoryRarity.RARE to 43,
                AccessoryRarity.EPIC to 15
            )
            ChestTier.ROYAL -> mapOf(
                AccessoryRarity.RARE to 18,
                AccessoryRarity.EPIC to 42,
                AccessoryRarity.LEGENDARY to 30,
                AccessoryRarity.MYTHIC to 10
            )
        }

        val maxLevelTier = AccessoryCatalog.maxShopRarityForLevels(levelsCompleted).tier
        val levelGatedWeights = tierWeights.filterKeys { it.tier <= maxLevelTier }

        val primaryPool = if (levelGatedWeights.isNotEmpty()) {
            unowned.filter { it.rarity in levelGatedWeights }
        } else {
            emptyList()
        }
        if (primaryPool.isNotEmpty()) {
            val totalWeight = primaryPool.sumOf { levelGatedWeights.getValue(it.rarity) }
            var roll = rng.nextInt(totalWeight)
            for (item in primaryPool) {
                val w = levelGatedWeights.getValue(item.rarity)
                if (roll < w) return item
                roll -= w
            }
            return primaryPool.last()
        }

        // If the chest's own level-gated band has no unowned items (e.g. Royal chest opened early),
        // pick from the player's highest unlocked unowned tier before stepping above their level cap.
        val unlockedUnowned = unowned.filter { it.rarity.tier <= maxLevelTier }
        if (unlockedUnowned.isNotEmpty()) {
            val bestUnlockedTier = unlockedUnowned.maxOf { it.rarity.tier }
            val bestPool = unlockedUnowned.filter { it.rarity.tier == bestUnlockedTier }
            return bestPool[rng.nextInt(bestPool.size)]
        }

        // Only if all unlocked tiers are 100% owned, step to the closest remaining tier.
        val sortedFallback = when (tier) {
            ChestTier.WOODEN, ChestTier.EMERALD -> unowned.sortedBy { it.rarity.tier }
            ChestTier.ROYAL -> unowned.sortedByDescending { it.rarity.tier }
        }
        val fallbackTier = sortedFallback.first().rarity
        val fallbackPool = sortedFallback.filter { it.rarity == fallbackTier }
        return fallbackPool[rng.nextInt(fallbackPool.size)]
    }

    /**
     * Generates 3 shuffled lily-pad prizes for the Lucky Lily-Pad Pick encounter:
     * - Pad C: always Splash
     * - Pad A: 42% Splash, 24% Uncommon Pet Food (or 8..14★), 22% Gold Stars (8..15★), 12% Encounter Stamp
     * - Pad B: guaranteed pond treasure — 30% Gold Stars (14..32★), 20% Pond Key,
     *   18% Epic Pet Food (or 16..30★), 32% Encounter Stamp
     */
    fun generateLuckyLilyPads(
        ownedStampIds: Set<String>,
        rng: Random = Random.Default,
        ownedFoodIds: Set<String> = emptySet(),
        ownedCritterIds: Set<String> = emptySet()
    ): List<LilyPadPrize> {
        val tempOwnedFoods = ownedFoodIds.toMutableSet()
        val tempOwnedStamps = ownedStampIds.toMutableSet()
        val rollA = rng.nextInt(100)
        val prizeA: LilyPadPrize = when {
            rollA < 42 -> LilyPadPrize.Splash
            rollA < 66 -> {
                val food = PetFoodCatalog.rollUnownedFood(
                    ownedFoodIds = tempOwnedFoods,
                    ownedCritterIds = ownedCritterIds,
                    maxRarity = CollectibleRarity.UNCOMMON,
                    rng = rng
                )
                if (food != null) {
                    tempOwnedFoods.add(food.id)
                    LilyPadPrize.PetFood(food)
                } else {
                    LilyPadPrize.GoldStars(rng.nextInt(8, 15))
                }
            }
            rollA < 88 -> LilyPadPrize.GoldStars(rng.nextInt(8, 16))
            else -> {
                val stamp = FrogStampCatalog.rollStamp(ownedStampIds = tempOwnedStamps, boostedRarity = false, rng = rng)
                val isDup = stamp.id in tempOwnedStamps
                tempOwnedStamps.add(stamp.id)
                LilyPadPrize.Stamp(stamp, isDup, if (isDup) stamp.rarity.duplicateBonusStars else 0)
            }
        }
        val prizeB: LilyPadPrize = when (rng.nextInt(100)) {
            in 0..29 -> LilyPadPrize.GoldStars(rollWeightedGold(min = 14, max = 32, rng = rng))
            in 30..49 -> LilyPadPrize.Key(1)
            in 50..67 -> {
                val food = PetFoodCatalog.rollUnownedFood(
                    ownedFoodIds = tempOwnedFoods,
                    ownedCritterIds = ownedCritterIds,
                    maxRarity = CollectibleRarity.EPIC,
                    rng = rng
                )
                if (food != null) {
                    tempOwnedFoods.add(food.id)
                    LilyPadPrize.PetFood(food)
                } else {
                    LilyPadPrize.GoldStars(rollWeightedGold(min = 16, max = 30, rng = rng))
                }
            }
            else -> {
                val stamp = FrogStampCatalog.rollStamp(ownedStampIds = tempOwnedStamps, boostedRarity = true, rng = rng)
                val isDup = stamp.id in tempOwnedStamps
                LilyPadPrize.Stamp(stamp, isDup, if (isDup) stamp.rarity.duplicateBonusStars else 0)
            }
        }
        val prizeC: LilyPadPrize = LilyPadPrize.Splash
        return listOf(prizeA, prizeB, prizeC).shuffled(rng)
    }
}
