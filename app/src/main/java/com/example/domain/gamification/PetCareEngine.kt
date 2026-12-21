package com.example.domain.gamification

import kotlin.math.roundToInt

data class PetCareSnapshot(
    val critterId: String,
    val customName: String,
    val fullness: Int,
    val happiness: Int,
    val cleanliness: Int,
    val bondXp: Int,
    val timesFed: Int,
    val timesPetted: Int,
    val timesCleaned: Int,
    val lastUpdatedAt: Long,
    val selectedFoodId: String = ""
) {
    val bondLevel: Int
        get() = PetCareEngine.bondLevelForXp(bondXp)

    val bondTitle: String
        get() = PetCareEngine.bondTitleForLevel(bondLevel)

    val bondLevelProgress: Float
        get() = PetCareEngine.bondProgressFraction(bondXp)

    val overallMood: PetMood
        get() = PetCareEngine.computeMood(fullness, happiness, cleanliness)

    val needsCare: Boolean
        get() = fullness < 55 || happiness < 55 || cleanliness < 55

    fun displayName(critter: PondCritter): String =
        customName.trim().ifEmpty { critter.name }
}

enum class PetMood(val label: String, val reactionLine: String) {
    ECSTATIC("Overjoyed!", "Doing happy pond flips!"),
    HAPPY("Happy", "Loves exploring the lily pond!"),
    CONTENT("Cosy", "Ready for a snack or a cuddle!"),
    PECKISH("Wants a Snack", "Tummy is rumbling for a treat!"),
    MUDDY("Needs a Bath", "Covered in playful pond splashes!"),
    CUDDLY("Wants Pets", "Hoping for gentle head pats!")
}

enum class PetCareAction {
    FEED,
    PET,
    CLEAN
}

enum class PetTreatVisual {
    HONEY_DEWDROP,
    CLOVER_LEAF,
    BERRY_CLUSTER,
    AMBER_ACORN,
    CRISP_LETTUCE,
    GOLDEN_PELLETS,
    SWEET_PEA_POD,
    PEARL_CLAM,
    SILVER_MINNOW,
    MOON_BLOSSOM,
    PINK_SHRIMP,
    CRYSTAL_KELP,
    STAR_CANDY,
    NEBULA_ORBS,
    LOTUS_FRUIT,
    SUN_PEACH,
    // Unlockable specialty pet foods
    POLLEN_PUFFS,
    NECTAR_CUPCAKE,
    GLOWBERRY_JELLY,
    SUNBURST_TART,
    MINT_ROLLS,
    ACORN_PIE,
    BERRY_SALAD,
    GOLDEN_MELON,
    KELP_CRACKERS,
    RIVER_SUSHI,
    PEARL_SHELL_BITES,
    CORAL_PLATTER,
    PRISM_DROPS,
    MOON_MOCHI,
    AURORA_SORBET,
    CRYSTAL_DRAGONFRUIT,
    RAINBOW_CAKE,
    STARLIGHT_BANQUET
}

data class PetTreatInfo(
    val treatName: String,
    val shortLabel: String,
    val visual: PetTreatVisual,
    val primaryHex: Long,
    val accentHex: Long,
    val yumMessage: String
)

object PetCareEngine {
    const val DEFAULT_STAT = 72
    const val MIN_DRIFT_STAT = 28
    const val MAX_STAT = 100
    const val MAX_NAME_LENGTH = 18

    private const val DRIFT_INTERVAL_MS = 35L * 60L * 1000L // Gentle -1 point every 35 minutes
    private const val XP_PER_LEVEL = 40
    const val MAX_BOND_LEVEL = 10

    val suggestedNames: List<String> = listOf(
        "Pip", "Bubbles", "Sparkle", "Mochi", "Ziggy",
        "Clover", "Pebble", "Noodle", "Sunny", "Sprout",
        "Luna", "Ripple", "Biscuit", "Dewdrop", "Misty"
    )

    fun sanitizePetName(raw: String): String =
        raw.trim()
            .replace(Regex("\\s+"), " ")
            .take(MAX_NAME_LENGTH)

    fun defaultSnapshot(critterId: String, nowMs: Long = System.currentTimeMillis()): PetCareSnapshot =
        PetCareSnapshot(
            critterId = critterId,
            customName = "",
            fullness = DEFAULT_STAT,
            happiness = DEFAULT_STAT,
            cleanliness = DEFAULT_STAT,
            bondXp = 0,
            timesFed = 0,
            timesPetted = 0,
            timesCleaned = 0,
            lastUpdatedAt = nowMs
        )

    /**
     * Applies gentle, child-friendly time decay so pets stay lively and interactive
     * without ever feeling neglected or punishing.
     */
    fun withTimeDrift(snapshot: PetCareSnapshot, nowMs: Long = System.currentTimeMillis()): PetCareSnapshot {
        val elapsedMs = (nowMs - snapshot.lastUpdatedAt).coerceAtLeast(0L)
        val steps = (elapsedMs / DRIFT_INTERVAL_MS).toInt()
        if (steps <= 0) return snapshot
        return snapshot.copy(
            fullness = (snapshot.fullness - steps).coerceAtLeast(MIN_DRIFT_STAT),
            happiness = (snapshot.happiness - (steps / 2)).coerceAtLeast(MIN_DRIFT_STAT),
            cleanliness = (snapshot.cleanliness - ((steps * 2) / 3)).coerceAtLeast(MIN_DRIFT_STAT)
        )
    }

    fun applyAction(
        current: PetCareSnapshot,
        action: PetCareAction,
        nowMs: Long = System.currentTimeMillis(),
        food: PetFoodItem? = null
    ): PetCareSnapshot {
        val drifted = withTimeDrift(current, nowMs)
        return when (action) {
            PetCareAction.FEED -> {
                val fullnessBoost = food?.fullnessGain ?: 26
                val happinessBoost = food?.happinessGain ?: 6
                val baseXp = food?.bondXpGain ?: 12
                val xpGain = if (drifted.fullness < MAX_STAT) baseXp else (baseXp / 3).coerceAtLeast(4)
                drifted.copy(
                    fullness = (drifted.fullness + fullnessBoost).coerceAtMost(MAX_STAT),
                    happiness = (drifted.happiness + happinessBoost).coerceAtMost(MAX_STAT),
                    cleanliness = (drifted.cleanliness - 4).coerceAtLeast(MIN_DRIFT_STAT),
                    bondXp = (drifted.bondXp + xpGain).coerceAtMost(MAX_BOND_LEVEL * XP_PER_LEVEL),
                    timesFed = drifted.timesFed + 1,
                    lastUpdatedAt = nowMs
                )
            }
            PetCareAction.PET -> {
                val xpGain = if (drifted.happiness < MAX_STAT) 10 else 4
                drifted.copy(
                    happiness = (drifted.happiness + 22).coerceAtMost(MAX_STAT),
                    bondXp = (drifted.bondXp + xpGain).coerceAtMost(MAX_BOND_LEVEL * XP_PER_LEVEL),
                    timesPetted = drifted.timesPetted + 1,
                    lastUpdatedAt = nowMs
                )
            }
            PetCareAction.CLEAN -> {
                val xpGain = if (drifted.cleanliness < MAX_STAT) 12 else 4
                drifted.copy(
                    cleanliness = (drifted.cleanliness + 30).coerceAtMost(MAX_STAT),
                    happiness = (drifted.happiness + 8).coerceAtMost(MAX_STAT),
                    bondXp = (drifted.bondXp + xpGain).coerceAtMost(MAX_BOND_LEVEL * XP_PER_LEVEL),
                    timesCleaned = drifted.timesCleaned + 1,
                    lastUpdatedAt = nowMs
                )
            }
        }
    }

    fun bondLevelForXp(xp: Int): Int =
        ((xp.coerceAtLeast(0) / XP_PER_LEVEL) + 1).coerceIn(1, MAX_BOND_LEVEL)

    const val BOND_LEVEL_UP_BONUS_STARS = 5

    data class BondLevelUpEvent(
        val critterId: String,
        val previousLevel: Int,
        val newLevel: Int,
        val newTitle: String,
        val bonusStars: Int
    )

    fun detectBondLevelUp(before: PetCareSnapshot, after: PetCareSnapshot): BondLevelUpEvent? {
        val prevLevel = bondLevelForXp(before.bondXp)
        val newLevel = bondLevelForXp(after.bondXp)
        if (newLevel <= prevLevel) return null
        val levelsGained = newLevel - prevLevel
        return BondLevelUpEvent(
            critterId = after.critterId,
            previousLevel = prevLevel,
            newLevel = newLevel,
            newTitle = bondTitleForLevel(newLevel),
            bonusStars = levelsGained * BOND_LEVEL_UP_BONUS_STARS
        )
    }

    fun bondProgressFraction(xp: Int): Float {
        val safeXp = xp.coerceAtLeast(0)
        if (bondLevelForXp(safeXp) >= MAX_BOND_LEVEL) return 1f
        return (safeXp % XP_PER_LEVEL).toFloat() / XP_PER_LEVEL.toFloat()
    }

    fun bondTitleForLevel(level: Int): String = when (level) {
        1 -> "New Pond Pal"
        2 -> "Lily Buddy"
        3 -> "Ripple Mate"
        4 -> "Splash Friend"
        5 -> "Pond Bestie"
        6 -> "Golden Companion"
        7 -> "Lotus Guardian"
        8 -> "Starlight Partner"
        9 -> "Mythic Soulmate"
        else -> "Forever Best Friend"
    }

    fun computeMood(fullness: Int, happiness: Int, cleanliness: Int): PetMood {
        val avg = ((fullness + happiness + cleanliness) / 3.0).roundToInt()
        return when {
            fullness < 48 -> PetMood.PECKISH
            cleanliness < 48 -> PetMood.MUDDY
            happiness < 48 -> PetMood.CUDDLY
            avg >= 90 -> PetMood.ECSTATIC
            avg >= 72 -> PetMood.HAPPY
            else -> PetMood.CONTENT
        }
    }

    fun treatFor(critterId: String): PetTreatInfo = when (critterId) {
        "critter_glowing_firefly" -> PetTreatInfo(
            treatName = "Honey Dewdrop",
            shortLabel = "Dewdrop",
            visual = PetTreatVisual.HONEY_DEWDROP,
            primaryHex = 0xFFFFCA3A,
            accentHex = 0xFFFFF3B0,
            yumMessage = "Yum! Glowing brighter already!"
        )
        "critter_pond_snail" -> PetTreatInfo(
            treatName = "Crisp Clover Leaf",
            shortLabel = "Clover",
            visual = PetTreatVisual.CLOVER_LEAF,
            primaryHex = 0xFF22C55E,
            accentHex = 0xFFBBF7D0,
            yumMessage = "Crunch munch! So leafy!"
        )
        "critter_golden_dragonfly" -> PetTreatInfo(
            treatName = "Pond Berry Cluster",
            shortLabel = "Berries",
            visual = PetTreatVisual.BERRY_CLUSTER,
            primaryHex = 0xFFEC4899,
            accentHex = 0xFFFBCFE8,
            yumMessage = "Zippy sweet berry crunch!"
        )
        "critter_snapping_beetle" -> PetTreatInfo(
            treatName = "Golden Sap Acorn",
            shortLabel = "Acorn",
            visual = PetTreatVisual.AMBER_ACORN,
            primaryHex = 0xFFD97706,
            accentHex = 0xFFFDE68A,
            yumMessage = "CRUNCH! Shiny shell power!"
        )
        "critter_pond_turtle" -> PetTreatInfo(
            treatName = "Crunchy Watercress",
            shortLabel = "Greens",
            visual = PetTreatVisual.CRISP_LETTUCE,
            primaryHex = 0xFF16A34A,
            accentHex = 0xFF86EFAC,
            yumMessage = "Chomp chomp! Happy turtle wiggle!"
        )
        "critter_koi_minnow" -> PetTreatInfo(
            treatName = "Golden Pond Pellets",
            shortLabel = "Pellets",
            visual = PetTreatVisual.GOLDEN_PELLETS,
            primaryHex = 0xFFFF9F1C,
            accentHex = 0xFFFFE66D,
            yumMessage = "Glub crunch! Splashy tasty!"
        )
        "critter_lotus_duckling" -> PetTreatInfo(
            treatName = "Sweet Pea Pod",
            shortLabel = "Pea Pod",
            visual = PetTreatVisual.SWEET_PEA_POD,
            primaryHex = 0xFF4ADE80,
            accentHex = 0xFFDCFCE7,
            yumMessage = "Quack crunch! Delicious peas!"
        )
        "critter_river_otter" -> PetTreatInfo(
            treatName = "Pearl Clam Snack",
            shortLabel = "Clam",
            visual = PetTreatVisual.PEARL_CLAM,
            primaryHex = 0xFFF472B6,
            accentHex = 0xFFFFF1F2,
            yumMessage = "Crack & crunch! Best clam ever!"
        )
        "critter_kingfisher" -> PetTreatInfo(
            treatName = "Silver Minnow",
            shortLabel = "Minnow",
            visual = PetTreatVisual.SILVER_MINNOW,
            primaryHex = 0xFF38BDF8,
            accentHex = 0xFFE0F2FE,
            yumMessage = "Chirp gulp! Swooping with joy!"
        )
        "critter_lunar_moth" -> PetTreatInfo(
            treatName = "Moonflower Petal",
            shortLabel = "Moonflower",
            visual = PetTreatVisual.MOON_BLOSSOM,
            primaryHex = 0xFFC084FC,
            accentHex = 0xFFF5D0FE,
            yumMessage = "Flutter nibble! So dreamy!"
        )
        "critter_axolotl" -> PetTreatInfo(
            treatName = "Rosy Pond Shrimp",
            shortLabel = "Shrimp",
            visual = PetTreatVisual.PINK_SHRIMP,
            primaryHex = 0xFFFF5D8F,
            accentHex = 0xFFFFCCD5,
            yumMessage = "Snap crunch! Big axolotl smile!"
        )
        "critter_crystal_newt" -> PetTreatInfo(
            treatName = "Crystal Kelp Bite",
            shortLabel = "Crystal Kelp",
            visual = PetTreatVisual.CRYSTAL_KELP,
            primaryHex = 0xFF06B6D4,
            accentHex = 0xFFCFFAFE,
            yumMessage = "Sparkle crunch! Dazzling!"
        )
        "critter_rainbow_seahorse" -> PetTreatInfo(
            treatName = "Starlight Candy",
            shortLabel = "Star Candy",
            visual = PetTreatVisual.STAR_CANDY,
            primaryHex = 0xFFF472B6,
            accentHex = 0xFFFFE66D,
            yumMessage = "Crisp prismatic happy twirl!"
        )
        "critter_starlight_jelly" -> PetTreatInfo(
            treatName = "Nebula Plankton",
            shortLabel = "Nebula Orbs",
            visual = PetTreatVisual.NEBULA_ORBS,
            primaryHex = 0xFFA855F7,
            accentHex = 0xFF5EEAD4,
            yumMessage = "Cosmic popping yum!"
        )
        "critter_emerald_water_dragon" -> PetTreatInfo(
            treatName = "Emerald Lotus Fruit",
            shortLabel = "Lotus Fruit",
            visual = PetTreatVisual.LOTUS_FRUIT,
            primaryHex = 0xFF10B981,
            accentHex = 0xFFFFCA3A,
            yumMessage = "CRUNCH! Happy mini dragon purr!"
        )
        else -> PetTreatInfo(
            treatName = "Sunbeam Peach",
            shortLabel = "Sun Peach",
            visual = PetTreatVisual.SUN_PEACH,
            primaryHex = 0xFFFF8C00,
            accentHex = 0xFFFFE066,
            yumMessage = "Radiant juicy phoenix crunch!"
        )
    }
}
