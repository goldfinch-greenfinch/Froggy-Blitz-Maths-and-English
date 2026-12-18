package com.example.domain.gamification

import kotlin.random.Random

/**
 * Represents a food item that can be selected and fed to compatible pond pets.
 * Starter treats are always unlocked for their signature pet; specialty foods are
 * unlocked through in-game random encounters and celebrated with an achievement pop-up.
 */
data class PetFoodItem(
    val id: String,
    val name: String,
    val shortLabel: String,
    val description: String,
    val yumMessage: String,
    val visual: PetTreatVisual,
    val rarity: CollectibleRarity,
    val primaryHex: Long,
    val accentHex: Long,
    val fullnessGain: Int,
    val happinessGain: Int,
    val bondXpGain: Int,
    val compatibleCritterIds: Set<String>,
    val dietGroupLabel: String,
    val isStarter: Boolean = false
) {
    fun toTreatInfo(): PetTreatInfo = PetTreatInfo(
        treatName = name,
        shortLabel = shortLabel,
        visual = visual,
        primaryHex = primaryHex,
        accentHex = accentHex,
        yumMessage = yumMessage
    )
}

object PetFoodCatalog {

    private val flyerCritterIds = setOf(
        "critter_glowing_firefly",
        "critter_golden_dragonfly",
        "critter_lunar_moth",
        "critter_celestial_lotus_phoenix"
    )

    private val muncherCritterIds = setOf(
        "critter_pond_snail",
        "critter_snapping_beetle",
        "critter_pond_turtle",
        "critter_lotus_duckling"
    )

    private val swimmerCritterIds = setOf(
        "critter_koi_minnow",
        "critter_river_otter",
        "critter_kingfisher",
        "critter_axolotl"
    )

    private val starlightCritterIds = setOf(
        "critter_crystal_newt",
        "critter_rainbow_seahorse",
        "critter_starlight_jelly",
        "critter_emerald_water_dragon"
    )

    /**
     * 18 unlockable specialty pet foods discovered through random pond encounters.
     * Different pets prefer different menus based on their species diet group.
     */
    val unlockableFoods: List<PetFoodItem> = listOf(
        // === Nectar & Blossom Flyers ===
        PetFoodItem(
            id = "food_pollen_puffs",
            name = "Golden Pollen Puffs",
            shortLabel = "Pollen Puffs",
            description = "Fluffy golden puffs dusted with sweet meadow pollen.",
            yumMessage = "Fluffy sweet nectar crunch!",
            visual = PetTreatVisual.POLLEN_PUFFS,
            rarity = CollectibleRarity.COMMON,
            primaryHex = 0xFFF59E0B,
            accentHex = 0xFFFEF3C7,
            fullnessGain = 30,
            happinessGain = 10,
            bondXpGain = 15,
            compatibleCritterIds = flyerCritterIds,
            dietGroupLabel = "Nectar & Blossom Lovers"
        ),
        PetFoodItem(
            id = "food_nectar_cupcake",
            name = "Lily Nectar Cupcake",
            shortLabel = "Cupcake",
            description = "A tiny blossom cake frosted with whipped lily nectar.",
            yumMessage = "Mmmm! Frosted flower heaven!",
            visual = PetTreatVisual.NECTAR_CUPCAKE,
            rarity = CollectibleRarity.UNCOMMON,
            primaryHex = 0xFFEC4899,
            accentHex = 0xFFFCE7F3,
            fullnessGain = 34,
            happinessGain = 14,
            bondXpGain = 18,
            compatibleCritterIds = flyerCritterIds,
            dietGroupLabel = "Nectar & Blossom Lovers"
        ),
        PetFoodItem(
            id = "food_firefly_jelly",
            name = "Glowberry Jelly Drop",
            shortLabel = "Glow Jelly",
            description = "Shimmering twilight jelly that makes wings sparkle!",
            yumMessage = "Wobble slurp! Sparkling wings!",
            visual = PetTreatVisual.GLOWBERRY_JELLY,
            rarity = CollectibleRarity.RARE,
            primaryHex = 0xFF8B5CF6,
            accentHex = 0xFFEDE9FE,
            fullnessGain = 40,
            happinessGain = 18,
            bondXpGain = 24,
            compatibleCritterIds = flyerCritterIds,
            dietGroupLabel = "Nectar & Blossom Lovers"
        ),
        PetFoodItem(
            id = "food_sunburst_tart",
            name = "Sunburst Honey Tart",
            shortLabel = "Honey Tart",
            description = "Warm golden honeycomb tart baked in a lotus petal.",
            yumMessage = "Golden warm honeycomb delight!",
            visual = PetTreatVisual.SUNBURST_TART,
            rarity = CollectibleRarity.EPIC,
            primaryHex = 0xFFEA580C,
            accentHex = 0xFFFFEDD5,
            fullnessGain = 48,
            happinessGain = 24,
            bondXpGain = 30,
            compatibleCritterIds = flyerCritterIds,
            dietGroupLabel = "Nectar & Blossom Lovers"
        ),

        // === Garden & Leaf Munchers ===
        PetFoodItem(
            id = "food_mint_rolls",
            name = "Dewy Mint Leaf Rolls",
            shortLabel = "Mint Rolls",
            description = "Crisp garden mint rolled with cool morning dew.",
            yumMessage = "Fresh leafy crunch munch!",
            visual = PetTreatVisual.MINT_ROLLS,
            rarity = CollectibleRarity.COMMON,
            primaryHex = 0xFF10B981,
            accentHex = 0xFFD1FAE5,
            fullnessGain = 30,
            happinessGain = 10,
            bondXpGain = 15,
            compatibleCritterIds = muncherCritterIds,
            dietGroupLabel = "Garden & Leaf Munchers"
        ),
        PetFoodItem(
            id = "food_crunchy_acorn_pie",
            name = "Crunchy Acorn Pie",
            shortLabel = "Acorn Pie",
            description = "A nutty woodland mini-pie with a golden leaf crust.",
            yumMessage = "CRUNCH! Warm woodland pie!",
            visual = PetTreatVisual.ACORN_PIE,
            rarity = CollectibleRarity.UNCOMMON,
            primaryHex = 0xFFB45309,
            accentHex = 0xFFFEF3C7,
            fullnessGain = 34,
            happinessGain = 14,
            bondXpGain = 18,
            compatibleCritterIds = muncherCritterIds,
            dietGroupLabel = "Garden & Leaf Munchers"
        ),
        PetFoodItem(
            id = "food_berry_salad",
            name = "Moss & Berry Salad",
            shortLabel = "Berry Salad",
            description = "Juicy pond berries tossed with velvety emerald greens.",
            yumMessage = "Juicy pop! Best salad ever!",
            visual = PetTreatVisual.BERRY_SALAD,
            rarity = CollectibleRarity.RARE,
            primaryHex = 0xFF16A34A,
            accentHex = 0xFFDCFCE7,
            fullnessGain = 40,
            happinessGain = 18,
            bondXpGain = 24,
            compatibleCritterIds = muncherCritterIds,
            dietGroupLabel = "Garden & Leaf Munchers"
        ),
        PetFoodItem(
            id = "food_golden_melon",
            name = "Golden Pond Melon",
            shortLabel = "Gold Melon",
            description = "Sweet sunlit melon slices that crackle with freshness!",
            yumMessage = "Splashy sweet melon chomp!",
            visual = PetTreatVisual.GOLDEN_MELON,
            rarity = CollectibleRarity.EPIC,
            primaryHex = 0xFFEAB308,
            accentHex = 0xFFFEF9C3,
            fullnessGain = 48,
            happinessGain = 24,
            bondXpGain = 30,
            compatibleCritterIds = muncherCritterIds,
            dietGroupLabel = "Garden & Leaf Munchers"
        ),

        // === Splash & Stream Swimmers ===
        PetFoodItem(
            id = "food_kelp_crackers",
            name = "Crispy Kelp Crackers",
            shortLabel = "Kelp Crisp",
            description = "Savoury pond-crunch crackers shaped like tiny waves.",
            yumMessage = "Snap crackle! Wave crunch!",
            visual = PetTreatVisual.KELP_CRACKERS,
            rarity = CollectibleRarity.COMMON,
            primaryHex = 0xFF0D9488,
            accentHex = 0xFFCCFBF1,
            fullnessGain = 30,
            happinessGain = 10,
            bondXpGain = 15,
            compatibleCritterIds = swimmerCritterIds,
            dietGroupLabel = "Splash & Stream Swimmers"
        ),
        PetFoodItem(
            id = "food_river_sushi",
            name = "Lilypad River Roll",
            shortLabel = "River Roll",
            description = "A neat seaweed roll packed with crunchy stream treats.",
            yumMessage = "Chomp gulp! Deluxe river roll!",
            visual = PetTreatVisual.RIVER_SUSHI,
            rarity = CollectibleRarity.UNCOMMON,
            primaryHex = 0xFFF97316,
            accentHex = 0xFFFFEDD5,
            fullnessGain = 34,
            happinessGain = 14,
            bondXpGain = 18,
            compatibleCritterIds = swimmerCritterIds,
            dietGroupLabel = "Splash & Stream Swimmers"
        ),
        PetFoodItem(
            id = "food_oyster_pearl_bites",
            name = "Pearl Shell Bites",
            shortLabel = "Pearl Bites",
            description = "Glistening pink-shell delicacies from the deep reef.",
            yumMessage = "Crack & sparkle! So tasty!",
            visual = PetTreatVisual.PEARL_SHELL_BITES,
            rarity = CollectibleRarity.RARE,
            primaryHex = 0xFFEC4899,
            accentHex = 0xFFFCE7F3,
            fullnessGain = 40,
            happinessGain = 18,
            bondXpGain = 24,
            compatibleCritterIds = swimmerCritterIds,
            dietGroupLabel = "Splash & Stream Swimmers"
        ),
        PetFoodItem(
            id = "food_coral_feast",
            name = "Royal Coral Platter",
            shortLabel = "Coral Feast",
            description = "A sparkling stream feast fit for the fastest swimmers!",
            yumMessage = "Splash-tastic royal reef feast!",
            visual = PetTreatVisual.CORAL_PLATTER,
            rarity = CollectibleRarity.EPIC,
            primaryHex = 0xFF0284C7,
            accentHex = 0xFFE0F2FE,
            fullnessGain = 48,
            happinessGain = 24,
            bondXpGain = 30,
            compatibleCritterIds = swimmerCritterIds,
            dietGroupLabel = "Splash & Stream Swimmers"
        ),

        // === Crystal & Starlight Wonders ===
        PetFoodItem(
            id = "food_prism_drops",
            name = "Prism Sugar Drops",
            shortLabel = "Prism Drops",
            description = "Colourful crystal droplets that chime as they crunch.",
            yumMessage = "Ting-a-ling! Prismatic yum!",
            visual = PetTreatVisual.PRISM_DROPS,
            rarity = CollectibleRarity.COMMON,
            primaryHex = 0xFF06B6D4,
            accentHex = 0xFFCFFAFE,
            fullnessGain = 30,
            happinessGain = 10,
            bondXpGain = 15,
            compatibleCritterIds = starlightCritterIds,
            dietGroupLabel = "Crystal & Starlight Wonders"
        ),
        PetFoodItem(
            id = "food_moon_mochi",
            name = "Moonbeam Mochi",
            shortLabel = "Moon Mochi",
            description = "Squishy lavender rice cake glowing with soft starlight.",
            yumMessage = "Squishy dreamy starlight nibble!",
            visual = PetTreatVisual.MOON_MOCHI,
            rarity = CollectibleRarity.UNCOMMON,
            primaryHex = 0xFFA855F7,
            accentHex = 0xFFF3E8FF,
            fullnessGain = 34,
            happinessGain = 14,
            bondXpGain = 18,
            compatibleCritterIds = starlightCritterIds,
            dietGroupLabel = "Crystal & Starlight Wonders"
        ),
        PetFoodItem(
            id = "food_aurora_sorbet",
            name = "Aurora Ice Sorbet",
            shortLabel = "Aurora Scoop",
            description = "Swirling northern-lights scoop that fizzes on the tongue!",
            yumMessage = "Fizzle chill! Magical rainbow!",
            visual = PetTreatVisual.AURORA_SORBET,
            rarity = CollectibleRarity.RARE,
            primaryHex = 0xFF6366F1,
            accentHex = 0xFFE0E7FF,
            fullnessGain = 40,
            happinessGain = 18,
            bondXpGain = 24,
            compatibleCritterIds = starlightCritterIds,
            dietGroupLabel = "Crystal & Starlight Wonders"
        ),
        PetFoodItem(
            id = "food_dragonfruit_crystal",
            name = "Crystal Dragonfruit",
            shortLabel = "Dragonfruit",
            description = "A dazzling faceted superfruit pulsing with emerald energy.",
            yumMessage = "SPARKLE CRUNCH! Pure magic!",
            visual = PetTreatVisual.CRYSTAL_DRAGONFRUIT,
            rarity = CollectibleRarity.EPIC,
            primaryHex = 0xFFD946EF,
            accentHex = 0xFFFAE8FF,
            fullnessGain = 48,
            happinessGain = 24,
            bondXpGain = 30,
            compatibleCritterIds = starlightCritterIds,
            dietGroupLabel = "Crystal & Starlight Wonders"
        ),

        // === Legendary Cross-Pond Feasts ===
        PetFoodItem(
            id = "food_rainbow_lily_cake",
            name = "Rainbow Lily Cake",
            shortLabel = "Rainbow Cake",
            description = "A towering layered rainbow cake crowned with glowing petals!",
            yumMessage = "WOAH! Best rainbow cake EVER!",
            visual = PetTreatVisual.RAINBOW_CAKE,
            rarity = CollectibleRarity.LEGENDARY,
            primaryHex = 0xFFF43F5E,
            accentHex = 0xFFFFE4E6,
            fullnessGain = 55,
            happinessGain = 30,
            bondXpGain = 36,
            compatibleCritterIds = flyerCritterIds + muncherCritterIds,
            dietGroupLabel = "Flyers & Garden Munchers"
        ),
        PetFoodItem(
            id = "food_starlight_banquet",
            name = "Starlight Pond Banquet",
            shortLabel = "Star Banquet",
            description = "A mythical shimmering platter bursting with cosmic flavours!",
            yumMessage = "COSMIC FEAST! Over the moon!",
            visual = PetTreatVisual.STARLIGHT_BANQUET,
            rarity = CollectibleRarity.LEGENDARY,
            primaryHex = 0xFF7C3AED,
            accentHex = 0xFFFEF08A,
            fullnessGain = 55,
            happinessGain = 30,
            bondXpGain = 36,
            compatibleCritterIds = swimmerCritterIds + starlightCritterIds,
            dietGroupLabel = "Swimmers & Starlight Wonders"
        )
    )

    private val unlockableById: Map<String, PetFoodItem> = unlockableFoods.associateBy { it.id }

    fun starterFoodIdFor(critterId: String): String = "starter_$critterId"

    fun starterFoodFor(critterId: String): PetFoodItem {
        val base = PetCareEngine.treatFor(critterId)
        val critterName = PondCollectibleCatalog.critterById(critterId)?.name ?: "Pond Pet"
        return PetFoodItem(
            id = starterFoodIdFor(critterId),
            name = base.treatName,
            shortLabel = base.shortLabel,
            description = "$critterName's favourite everyday pond snack.",
            yumMessage = base.yumMessage,
            visual = base.visual,
            rarity = CollectibleRarity.COMMON,
            primaryHex = base.primaryHex,
            accentHex = base.accentHex,
            fullnessGain = 26,
            happinessGain = 6,
            bondXpGain = 12,
            compatibleCritterIds = setOf(critterId),
            dietGroupLabel = "$critterName Classic",
            isStarter = true
        )
    }

    fun byId(foodId: String): PetFoodItem? {
        if (foodId.startsWith("starter_")) {
            val critterId = foodId.removePrefix("starter_")
            if (PondCollectibleCatalog.critterById(critterId) != null) {
                return starterFoodFor(critterId)
            }
        }
        return unlockableById[foodId]
    }

    /**
     * Full menu for a specific pet: its unique starter treat first, followed by
     * all specialty unlockable foods tailored to its species diet group.
     */
    fun menuForCritter(critterId: String): List<PetFoodItem> {
        val starter = starterFoodFor(critterId)
        val compatible = unlockableFoods
            .filter { critterId in it.compatibleCritterIds }
            .sortedBy { it.rarity.ordinal }
        return listOf(starter) + compatible
    }

    fun isFoodUnlockedForCritter(
        food: PetFoodItem,
        critterId: String,
        unlockedFoodIds: Set<String>
    ): Boolean {
        if (critterId !in food.compatibleCritterIds) return false
        return food.isStarter || food.id in unlockedFoodIds
    }

    fun resolveSelectedFood(
        critterId: String,
        selectedFoodId: String,
        unlockedFoodIds: Set<String>
    ): PetFoodItem {
        val menu = menuForCritter(critterId)
        if (selectedFoodId.isNotBlank()) {
            val match = menu.firstOrNull {
                it.id == selectedFoodId && isFoodUnlockedForCritter(it, critterId, unlockedFoodIds)
            }
            if (match != null) return match
        }
        return menu.first()
    }

    fun compatibleCrittersFor(food: PetFoodItem): List<PondCritter> =
        PondCollectibleCatalog.critters.filter { it.id in food.compatibleCritterIds }

    /**
     * Rolls a locked specialty pet food from an in-game random encounter.
     * Prioritizes foods loved by the player's currently unlocked pets so newly unlocked
     * snacks can be tried right away on the Pet Screen, while still allowing discovery
     * of foods for future pets.
     */
    fun rollUnownedFood(
        ownedFoodIds: Set<String>,
        ownedCritterIds: Set<String> = emptySet(),
        maxRarity: CollectibleRarity = CollectibleRarity.LEGENDARY,
        rng: Random = Random.Default
    ): PetFoodItem? {
        val candidates = unlockableFoods.filter {
            it.id !in ownedFoodIds && it.rarity.ordinal <= maxRarity.ordinal
        }
        if (candidates.isEmpty()) return null

        val preferred = if (ownedCritterIds.isNotEmpty()) {
            candidates.filter { food -> food.compatibleCritterIds.any { it in ownedCritterIds } }
        } else {
            emptyList()
        }

        val pool = if (preferred.isNotEmpty() && rng.nextFloat() < 0.72f) preferred else candidates

        fun rarityWeight(rarity: CollectibleRarity): Int = when (rarity) {
            CollectibleRarity.COMMON -> 44
            CollectibleRarity.UNCOMMON -> 30
            CollectibleRarity.RARE -> 16
            CollectibleRarity.EPIC -> 7
            CollectibleRarity.LEGENDARY -> 3
            CollectibleRarity.MYTHIC -> 2
        }

        val totalWeight = pool.sumOf { rarityWeight(it.rarity) }
        var roll = rng.nextInt(totalWeight)
        for (item in pool) {
            val w = rarityWeight(item.rarity)
            if (roll < w) return item
            roll -= w
        }
        return pool.last()
    }

    /**
     * Evaluates whether a completed random encounter yields a bonus Pet Food discovery
     * (in addition to direct Chest or Lily-Pad food drops).
     */
    fun rollEncounterBonusFood(
        encounterSourceChance: Float,
        ownedFoodIds: Set<String>,
        ownedCritterIds: Set<String>,
        maxRarity: CollectibleRarity = CollectibleRarity.LEGENDARY,
        rng: Random = Random.Default
    ): PetFoodItem? {
        if (encounterSourceChance <= 0f) return null
        if (rng.nextFloat() >= encounterSourceChance) return null
        return rollUnownedFood(
            ownedFoodIds = ownedFoodIds,
            ownedCritterIds = ownedCritterIds,
            maxRarity = maxRarity,
            rng = rng
        )
    }
}
