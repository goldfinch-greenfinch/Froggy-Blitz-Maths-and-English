package com.example.domain.gamification

import com.example.domain.frog.FrogAppearance
import com.example.domain.frog.FrogColorPalette
import com.example.domain.frog.FrogPattern
import com.example.domain.frog.FrogTexture
import kotlin.random.Random

enum class PondCollectibleType(val id: String, val label: String) {
    CRITTER("CRITTER", "Pond Critter"),
    BIOME("BIOME", "Pond Biome"),
    SKIN("SKIN", "Rare Frog Skin");

    companion object {
        fun fromId(raw: String): PondCollectibleType? =
            entries.firstOrNull { it.id.equals(raw.trim(), ignoreCase = true) }
    }
}

enum class CritterMotion {
    HOVER,
    SWIM,
    PERCH
}

enum class CollectibleRarity(
    val label: String,
    val badgeBgHex: Long,
    val badgeTextHex: Long,
    val borderHex: Long,
    val weight: Int
) {
    COMMON("Common", 0xFFD6F7E2, 0xFF0A5C34, 0xFF56B87F, 46),
    UNCOMMON("Uncommon", 0xFFD6F3FA, 0xFF095169, 0xFF2FA8CC, 33),
    RARE("Rare", 0xFFECE7FF, 0xFF4B2FD4, 0xFF8C6EFF, 16),
    EPIC("Epic", 0xFFFFF0C2, 0xFF8A4B00, 0xFFFFB703, 5)
}

sealed interface PondCollectibleItem {
    val id: String
    val name: String
    val description: String
    val type: PondCollectibleType
    val rarity: CollectibleRarity
    val unlockHint: String
    val milestoneLevelsRequired: Int?
}

data class PondCritter(
    override val id: String,
    override val name: String,
    override val description: String,
    override val rarity: CollectibleRarity,
    override val unlockHint: String,
    override val milestoneLevelsRequired: Int?,
    val motion: CritterMotion,
    val primaryHex: Long,
    val secondaryHex: Long,
    val accentHex: Long
) : PondCollectibleItem {
    override val type: PondCollectibleType = PondCollectibleType.CRITTER
}

data class PondBiome(
    override val id: String,
    override val name: String,
    override val description: String,
    override val rarity: CollectibleRarity,
    override val unlockHint: String,
    override val milestoneLevelsRequired: Int?,
    val isDefaultUnlocked: Boolean = false,
    val isDarkBackdrop: Boolean = false,
    val topBgHex: Long,
    val midBgHex: Long,
    val bottomBgHex: Long,
    val accentHex: Long,
    val particleHex: Long
) : PondCollectibleItem {
    override val type: PondCollectibleType = PondCollectibleType.BIOME
}

data class FrogSkin(
    override val id: String,
    override val name: String,
    override val description: String,
    override val rarity: CollectibleRarity,
    override val unlockHint: String,
    override val milestoneLevelsRequired: Int?,
    val palette: FrogColorPalette,
    val texture: FrogTexture,
    val pattern: FrogPattern,
    val auraHex: Long
) : PondCollectibleItem {
    override val type: PondCollectibleType = PondCollectibleType.SKIN

    fun applyTo(base: FrogAppearance): FrogAppearance =
        base.copy(color = palette, texture = texture, pattern = pattern)
}

data class StampSetBonusDefinition(
    val rarity: StampRarity,
    val badgeTitle: String,
    val badgeSubtitle: String,
    val bonusStars: Int,
    val exclusiveAccessoryId: String,
    val exclusiveAccessoryName: String,
    val badgeAccentHex: Long
)

object PondCollectibleCatalog {

    const val MAX_EQUIPPED_CRITTERS = 3
    const val DEFAULT_BIOME_ID = "biome_sunny_pond"

    val critters: List<PondCritter> = listOf(
        PondCritter(
            id = "critter_glowing_firefly",
            name = "Glowing Firefly",
            description = "Floats near your frog with a cosy golden lantern glow.",
            rarity = CollectibleRarity.COMMON,
            unlockHint = "Win in pond games or complete 5 levels",
            milestoneLevelsRequired = 5,
            motion = CritterMotion.HOVER,
            primaryHex = 0xFFFFE066,
            secondaryHex = 0xFF3E4C3A,
            accentHex = 0xFFFFF8B8
        ),
        PondCritter(
            id = "critter_golden_dragonfly",
            name = "Golden Dragonfly",
            description = "Darts in playful figure-eights with shimmering amber wings.",
            rarity = CollectibleRarity.UNCOMMON,
            unlockHint = "Win in pond games or complete 15 levels",
            milestoneLevelsRequired = 15,
            motion = CritterMotion.HOVER,
            primaryHex = 0xFFFFB703,
            secondaryHex = 0xFF00B4D8,
            accentHex = 0xFFFFF3B0
        ),
        PondCritter(
            id = "critter_snapping_beetle",
            name = "Jewel Snapping Beetle",
            description = "An iridescent emerald beetle perched happily on the reeds.",
            rarity = CollectibleRarity.UNCOMMON,
            unlockHint = "Win in pond games or complete 25 levels",
            milestoneLevelsRequired = 25,
            motion = CritterMotion.PERCH,
            primaryHex = 0xFF10B981,
            secondaryHex = 0xFF065F46,
            accentHex = 0xFF38BDF8
        ),
        PondCritter(
            id = "critter_pond_turtle",
            name = "Painted Pond Turtle",
            description = "A friendly little turtle sunning itself by your lily pad.",
            rarity = CollectibleRarity.RARE,
            unlockHint = "Win in chests, wheel, or complete 40 levels",
            milestoneLevelsRequired = 40,
            motion = CritterMotion.PERCH,
            primaryHex = 0xFF3A864C,
            secondaryHex = 0xFFE9C46A,
            accentHex = 0xFFE76F51
        ),
        PondCritter(
            id = "critter_koi_minnow",
            name = "Koi Minnow",
            description = "Swishes gracefully beneath the pond ripples in orange and pearl.",
            rarity = CollectibleRarity.RARE,
            unlockHint = "Win in chests, wheel, or complete 60 levels",
            milestoneLevelsRequired = 60,
            motion = CritterMotion.SWIM,
            primaryHex = 0xFFFF6B35,
            secondaryHex = 0xFFFFFBF2,
            accentHex = 0xFF1D3557
        ),
        PondCritter(
            id = "critter_axolotl",
            name = "Rosy Axolotl",
            description = "A rare smiling water sprite with feathery pink gills!",
            rarity = CollectibleRarity.EPIC,
            unlockHint = "Rare prize from Tadpole Wheel, Chests, or 100 levels",
            milestoneLevelsRequired = 100,
            motion = CritterMotion.SWIM,
            primaryHex = 0xFFFFAFCC,
            secondaryHex = 0xFFFF5D8F,
            accentHex = 0xFFFFE5EC
        )
    )

    val biomes: List<PondBiome> = listOf(
        PondBiome(
            id = DEFAULT_BIOME_ID,
            name = "Classic Sunny Lily Pond",
            description = "Warm sunlit meadows, fresh ripples, and bright green pads.",
            rarity = CollectibleRarity.COMMON,
            unlockHint = "Unlocked from the start!",
            milestoneLevelsRequired = null,
            isDefaultUnlocked = true,
            isDarkBackdrop = false,
            topBgHex = 0xFFCDEFD9,
            midBgHex = 0xFFF4FBF6,
            bottomBgHex = 0xFFE9E2FA,
            accentHex = 0xFF169859,
            particleHex = 0xFF6EE7B7
        ),
        PondBiome(
            id = "biome_rainforest_mist",
            name = "Tropical Rainforest Mist",
            description = "Lush emerald ferns, soft canopy mist, and shimmering dew.",
            rarity = CollectibleRarity.UNCOMMON,
            unlockHint = "Win in pond games or complete 20 levels",
            milestoneLevelsRequired = 20,
            isDarkBackdrop = false,
            topBgHex = 0xFFAEE8D5,
            midBgHex = 0xFFE9FAF4,
            bottomBgHex = 0xFFCBEEDB,
            accentHex = 0xFF0E8F6B,
            particleHex = 0xFF34D399
        ),
        PondBiome(
            id = "biome_sakura_garden",
            name = "Sakura Koi Garden",
            description = "Drifting cherry blossom petals over tranquil jade waters.",
            rarity = CollectibleRarity.RARE,
            unlockHint = "Win in chests, wheel, or complete 45 levels",
            milestoneLevelsRequired = 45,
            isDarkBackdrop = false,
            topBgHex = 0xFFFFDCE8,
            midBgHex = 0xFFFFF7FA,
            bottomBgHex = 0xFFD9F3EE,
            accentHex = 0xFFE0578A,
            particleHex = 0xFFF472B6
        ),
        PondBiome(
            id = "biome_sunset_swamp",
            name = "Sunset Swamp",
            description = "Golden amber skies reflecting across swaying cattail reeds.",
            rarity = CollectibleRarity.RARE,
            unlockHint = "Win in chests, wheel, or complete 70 levels",
            milestoneLevelsRequired = 70,
            isDarkBackdrop = false,
            topBgHex = 0xFFFFD8A8,
            midBgHex = 0xFFFFF3E0,
            bottomBgHex = 0xFFEBD9F2,
            accentHex = 0xFFE07A22,
            particleHex = 0xFFFFB703
        ),
        PondBiome(
            id = "biome_night_pond",
            name = "Bioluminescent Night Pond",
            description = "Moonlit starlight water glowing with electric cyan fireflies.",
            rarity = CollectibleRarity.EPIC,
            unlockHint = "Rare prize from Tadpole Wheel, Chests, or 90 levels",
            milestoneLevelsRequired = 90,
            isDarkBackdrop = true,
            topBgHex = 0xFF0D1B2A,
            midBgHex = 0xFF162C3D,
            bottomBgHex = 0xFF112936,
            accentHex = 0xFF56CFE1,
            particleHex = 0xFF72EFDD
        )
    )

    val skins: List<FrogSkin> = listOf(
        FrogSkin(
            id = "skin_glass_frog",
            name = "Crystal Glass Frog",
            description = "Prismatic emerald-mint sheen with glistening crystal facets!",
            rarity = CollectibleRarity.RARE,
            unlockHint = "Win in pond games or complete 35 levels",
            milestoneLevelsRequired = 35,
            palette = FrogColorPalette.MINT_GLASS,
            texture = FrogTexture.CRYSTAL,
            pattern = FrogPattern.HEART_BELLY,
            auraHex = 0xFF56CFE1
        ),
        FrogSkin(
            id = "skin_blue_poison_dart",
            name = "Blue Poison Dart",
            description = "Electric rainforest cobalt coated in glossy ink-black spots.",
            rarity = CollectibleRarity.RARE,
            unlockHint = "Win in chests, wheel, or complete 55 levels",
            milestoneLevelsRequired = 55,
            palette = FrogColorPalette.CERULEAN,
            texture = FrogTexture.GLOSSY,
            pattern = FrogPattern.SPOTS,
            auraHex = 0xFF3B82F6
        ),
        FrogSkin(
            id = "skin_golden_mantella",
            name = "Golden Mantella",
            description = "Dazzling sunburst gold shimmer with warm starry glow!",
            rarity = CollectibleRarity.EPIC,
            unlockHint = "Rare prize from Tadpole Wheel, Chests, or 85 levels",
            milestoneLevelsRequired = 85,
            palette = FrogColorPalette.SUNBURST,
            texture = FrogTexture.SHIMMER,
            pattern = FrogPattern.DIAMONDS,
            auraHex = 0xFFFFCA3A
        ),
        FrogSkin(
            id = "skin_sakura_lotus",
            name = "Sakura Lotus",
            description = "Delicate petal-pink iridescent finish with twinkling stardust.",
            rarity = CollectibleRarity.EPIC,
            unlockHint = "Rare prize from Tadpole Wheel or Royal Chests",
            milestoneLevelsRequired = null,
            palette = FrogColorPalette.SAKURA,
            texture = FrogTexture.SHIMMER,
            pattern = FrogPattern.FRECKLES,
            auraHex = 0xFFF472B6
        )
    )

    val all: List<PondCollectibleItem> = critters + biomes + skins

    private val byIdMap: Map<String, PondCollectibleItem> = all.associateBy { it.id }

    fun byId(id: String): PondCollectibleItem? = byIdMap[id]

    fun critterById(id: String): PondCritter? = critters.firstOrNull { it.id == id }

    fun biomeById(id: String): PondBiome =
        biomes.firstOrNull { it.id == id } ?: biomes.first()

    fun skinById(id: String?): FrogSkin? =
        if (id.isNullOrBlank()) null else skins.firstOrNull { it.id == id }

    fun parseEquippedCritterIds(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() && critterById(it) != null }
            .distinct()
            .take(MAX_EQUIPPED_CRITTERS)
    }

    fun serializeEquippedCritterIds(ids: List<String>): String =
        ids.filter { critterById(it) != null }
            .distinct()
            .take(MAX_EQUIPPED_CRITTERS)
            .joinToString(",")

    /**
     * Returns any milestone-unlockable critters, biomes, or skins newly reached at [levelsCompleted].
     */
    fun evaluateMilestoneUnlocks(
        levelsCompleted: Int,
        alreadyUnlockedIds: Set<String>
    ): List<PondCollectibleItem> {
        return all.filter { item ->
            val req = item.milestoneLevelsRequired
            req != null && levelsCompleted >= req && item.id !in alreadyUnlockedIds
        }
    }

    /**
     * Rolls a weighted random unowned collectible (Critter, Biome, or Rare Skin).
     * Returns null if the player already owns every unlockable collectible.
     */
    fun rollUnownedCollectible(
        ownedIds: Set<String>,
        allowedTypes: Set<PondCollectibleType> = PondCollectibleType.entries.toSet(),
        rng: Random = Random.Default
    ): PondCollectibleItem? {
        val candidates = all.filter { item ->
            item.type in allowedTypes &&
                item.id !in ownedIds &&
                !(item is PondBiome && item.isDefaultUnlocked)
        }
        if (candidates.isEmpty()) return null
        val totalWeight = candidates.sumOf { it.rarity.weight }
        var roll = rng.nextInt(totalWeight)
        for (item in candidates) {
            if (roll < item.rarity.weight) return item
            roll -= item.rarity.weight
        }
        return candidates.last()
    }
}

object StampSetBonusEngine {

    val allDefinitions: List<StampSetBonusDefinition> = listOf(
        StampSetBonusDefinition(
            rarity = StampRarity.COMMON,
            badgeTitle = "Pond Naturalist",
            badgeSubtitle = "Collected all Common pond frogs!",
            bonusStars = 25,
            exclusiveAccessoryId = "head_lily_crown",
            exclusiveAccessoryName = "Lotus Garland Crown",
            badgeAccentHex = 0xFF169859
        ),
        StampSetBonusDefinition(
            rarity = StampRarity.RARE,
            badgeTitle = "Rainforest Explorer",
            badgeSubtitle = "Collected all Rare exotic frogs!",
            bonusStars = 50,
            exclusiveAccessoryId = "neck_explorer_compass",
            exclusiveAccessoryName = "Golden Pond Compass",
            badgeAccentHex = 0xFF168AAD
        ),
        StampSetBonusDefinition(
            rarity = StampRarity.EPIC,
            badgeTitle = "Canopy Champion",
            badgeSubtitle = "Collected all Epic frogs of the world!",
            bonusStars = 80,
            exclusiveAccessoryId = "back_biolum_wings",
            exclusiveAccessoryName = "Firefly Glow Wings",
            badgeAccentHex = 0xFF7B61FF
        ),
        StampSetBonusDefinition(
            rarity = StampRarity.MYTHIC,
            badgeTitle = "Mythic Pond Sovereign",
            badgeSubtitle = "Collected every Legendary Mythic frog!",
            bonusStars = 120,
            exclusiveAccessoryId = "held_starlight_lantern",
            exclusiveAccessoryName = "Starlight Lotus Lantern",
            badgeAccentHex = 0xFFFFB703
        )
    )

    private val byRarityMap = allDefinitions.associateBy { it.rarity }

    fun definitionFor(rarity: StampRarity): StampSetBonusDefinition =
        byRarityMap.getValue(rarity)

    fun setProgress(rarity: StampRarity, ownedStampIds: Set<String>): Pair<Int, Int> {
        val setStamps = FrogStampCatalog.byRarity(rarity)
        val owned = setStamps.count { it.id in ownedStampIds }
        return owned to setStamps.size
    }

    fun isSetComplete(rarity: StampRarity, ownedStampIds: Set<String>): Boolean {
        val setStamps = FrogStampCatalog.byRarity(rarity)
        return setStamps.isNotEmpty() && setStamps.all { it.id in ownedStampIds }
    }

    /**
     * Evaluates which rarity sets are now 100% complete and have not yet been claimed.
     */
    fun evaluateNewlyCompletedSets(
        ownedStampIds: Set<String>,
        claimedRarityNames: Set<String>
    ): List<StampSetBonusDefinition> {
        return allDefinitions.filter { def ->
            def.rarity.name !in claimedRarityNames && isSetComplete(def.rarity, ownedStampIds)
        }
    }
}
