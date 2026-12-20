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
    COMMON("Common", 0xFFD6F7E2, 0xFF0A5C34, 0xFF56B87F, 48),
    UNCOMMON("Uncommon", 0xFFD6F3FA, 0xFF095169, 0xFF2FA8CC, 28),
    RARE("Rare", 0xFFECE7FF, 0xFF4B2FD4, 0xFF8C6EFF, 14),
    EPIC("Epic", 0xFFFFE0F0, 0xFF8F1D58, 0xFFE0578A, 6),
    LEGENDARY("Legendary", 0xFFFFF0C2, 0xFF8A4B00, 0xFFFFB703, 3),
    MYTHIC("Mythic", 0xFF1E1B4B, 0xFFFFE66D, 0xFF64DFDF, 1)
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
    val particleHex: Long,
    val seasonalEvent: SeasonalEvent? = null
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
    const val MAX_PET_UNLOCK_LEVEL = 5000
    const val DEFAULT_BIOME_ID = "biome_sunny_pond"
    const val EXPLICIT_DEFAULT_BIOME_ID = "biome_sunny_pond_manual"

    val critters: List<PondCritter> = listOf(
        // --- Tier 1: Common Starter Pond Bugs & Snails (Levels 25–100) ---
        PondCritter(
            id = "critter_glowing_firefly",
            name = "Glowing Firefly",
            description = "Floats near your frog with a cosy golden lantern glow.",
            rarity = CollectibleRarity.COMMON,
            unlockHint = "Win in pond games or complete 25 levels",
            milestoneLevelsRequired = 25,
            motion = CritterMotion.HOVER,
            primaryHex = 0xFFFFE066,
            secondaryHex = 0xFF3E4C3A,
            accentHex = 0xFFFFF8B8
        ),
        PondCritter(
            id = "critter_pond_snail",
            name = "Pearl Spiral Snail",
            description = "A cosy lavender-and-gold shell friend perched by your lily pad.",
            rarity = CollectibleRarity.COMMON,
            unlockHint = "Win in pond games or complete 100 levels",
            milestoneLevelsRequired = 100,
            motion = CritterMotion.PERCH,
            primaryHex = 0xFFB388EB,
            secondaryHex = 0xFFFFE5A3,
            accentHex = 0xFFF7AEF8
        ),
        // --- Tier 2: Uncommon Classic Pond Critters (Levels 175–475) ---
        PondCritter(
            id = "critter_golden_dragonfly",
            name = "Golden Dragonfly",
            description = "Darts in playful figure-eights with shimmering amber wings.",
            rarity = CollectibleRarity.UNCOMMON,
            unlockHint = "Win in pond games or complete 175 levels",
            milestoneLevelsRequired = 175,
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
            unlockHint = "Win in pond games or complete 300 levels",
            milestoneLevelsRequired = 300,
            motion = CritterMotion.PERCH,
            primaryHex = 0xFF10B981,
            secondaryHex = 0xFF065F46,
            accentHex = 0xFF38BDF8
        ),
        PondCritter(
            id = "critter_pond_turtle",
            name = "Painted Pond Turtle",
            description = "A friendly little turtle sunning itself by your lily pad.",
            rarity = CollectibleRarity.UNCOMMON,
            unlockHint = "Win in pond games or complete 475 levels",
            milestoneLevelsRequired = 475,
            motion = CritterMotion.PERCH,
            primaryHex = 0xFF3A864C,
            secondaryHex = 0xFFE9C46A,
            accentHex = 0xFFE76F51
        ),
        // --- Tier 3: Rare Charming Pond Animals (Levels 700–1,300) ---
        PondCritter(
            id = "critter_koi_minnow",
            name = "Koi Minnow",
            description = "Swishes gracefully beneath the pond ripples in orange and pearl.",
            rarity = CollectibleRarity.RARE,
            unlockHint = "Win in Emerald/Royal Chests, Wheel, or 700 levels",
            milestoneLevelsRequired = 700,
            motion = CritterMotion.SWIM,
            primaryHex = 0xFFFF6B35,
            secondaryHex = 0xFFFFFBF2,
            accentHex = 0xFF1D3557
        ),
        PondCritter(
            id = "critter_lotus_duckling",
            name = "Lotus Crown Duckling",
            description = "A sunny golden duckling paddling along in a blooming lotus hat!",
            rarity = CollectibleRarity.RARE,
            unlockHint = "Win in Emerald/Royal Chests, Wheel, or 975 levels",
            milestoneLevelsRequired = 975,
            motion = CritterMotion.SWIM,
            primaryHex = 0xFFFFD166,
            secondaryHex = 0xFFF77F00,
            accentHex = 0xFFFF85A2
        ),
        PondCritter(
            id = "critter_river_otter",
            name = "Splashy Otter Pup",
            description = "Floats playfully on the ripples clutching a lucky river clam!",
            rarity = CollectibleRarity.RARE,
            unlockHint = "Win in Emerald/Royal Chests, Wheel, or 1,300 levels",
            milestoneLevelsRequired = 1300,
            motion = CritterMotion.SWIM,
            primaryHex = 0xFF8D5524,
            secondaryHex = 0xFFF3D5B5,
            accentHex = 0xFF56CFE1
        ),
        // --- Tier 4: Epic Exotic & Magical Pond Creatures (Levels 1,675–2,550) ---
        PondCritter(
            id = "critter_kingfisher",
            name = "Sapphire Kingfisher",
            description = "A dazzling cobalt-and-amber pond bird darting above the reeds.",
            rarity = CollectibleRarity.EPIC,
            unlockHint = "Win in Royal Chest, Tadpole Wheel, or 1,675 levels",
            milestoneLevelsRequired = 1675,
            motion = CritterMotion.HOVER,
            primaryHex = 0xFF0077B6,
            secondaryHex = 0xFFFB8500,
            accentHex = 0xFF90E0EF
        ),
        PondCritter(
            id = "critter_lunar_moth",
            name = "Moonbeam Luna Moth",
            description = "Glides softly with seafoam swallowtail wings and glowing moonspots.",
            rarity = CollectibleRarity.EPIC,
            unlockHint = "Win in Royal Chest, Tadpole Wheel, or 2,100 levels",
            milestoneLevelsRequired = 2100,
            motion = CritterMotion.HOVER,
            primaryHex = 0xFF80ED99,
            secondaryHex = 0xFFC77DFF,
            accentHex = 0xFFFFF3B0
        ),
        PondCritter(
            id = "critter_axolotl",
            name = "Rosy Axolotl",
            description = "A beloved smiling water sprite with feathery pink gills!",
            rarity = CollectibleRarity.EPIC,
            unlockHint = "Rare prize from Royal Chest, Tadpole Wheel, or 2,550 levels",
            milestoneLevelsRequired = 2550,
            motion = CritterMotion.SWIM,
            primaryHex = 0xFFFFAFCC,
            secondaryHex = 0xFFFF5D8F,
            accentHex = 0xFFFFE5EC
        ),
        // --- Tier 5: Legendary Crystalline & Celestial Pets (Levels 3,025–4,000) ---
        PondCritter(
            id = "critter_crystal_newt",
            name = "Crystal Reef Newt",
            description = "A sparkling aquamarine pond newt with a glowing amethyst crest!",
            rarity = CollectibleRarity.LEGENDARY,
            unlockHint = "Legendary prize in Royal Chest, Wheel, or 3,025 levels",
            milestoneLevelsRequired = 3025,
            motion = CritterMotion.SWIM,
            primaryHex = 0xFF48CAE4,
            secondaryHex = 0xFF7209B7,
            accentHex = 0xFFCAF0F8
        ),
        PondCritter(
            id = "critter_rainbow_seahorse",
            name = "Prism Pond Seahorse",
            description = "A curly-tailed prismatic seahorse shimmering in coral, gold, and aqua!",
            rarity = CollectibleRarity.LEGENDARY,
            unlockHint = "Legendary prize in Royal Chest, Wheel, or 3,500 levels",
            milestoneLevelsRequired = 3500,
            motion = CritterMotion.SWIM,
            primaryHex = 0xFFFF6B9D,
            secondaryHex = 0xFF4CC9F0,
            accentHex = 0xFFFFE66D
        ),
        PondCritter(
            id = "critter_starlight_jelly",
            name = "Starlight Pond Jelly",
            description = "A floating celestial jellyfish trailing luminous starlight ribbons.",
            rarity = CollectibleRarity.LEGENDARY,
            unlockHint = "Legendary prize in Royal Chest, Wheel, or 4,000 levels",
            milestoneLevelsRequired = 4000,
            motion = CritterMotion.HOVER,
            primaryHex = 0xFF9B5DE5,
            secondaryHex = 0xFF00F5D4,
            accentHex = 0xFFF15BB5
        ),
        // --- Tier 6: Mythic Pond Legends (Levels 4,500–5,000) ---
        PondCritter(
            id = "critter_emerald_water_dragon",
            name = "Jade Pond Wyrmling",
            description = "A friendly emerald-and-gold water dragon guarding your lily pad!",
            rarity = CollectibleRarity.MYTHIC,
            unlockHint = "Mythic prize in Royal Chest, Wheel, or 4,500 levels",
            milestoneLevelsRequired = 4500,
            motion = CritterMotion.HOVER,
            primaryHex = 0xFF10B981,
            secondaryHex = 0xFFFFCA3A,
            accentHex = 0xFF56CFE1
        ),
        PondCritter(
            id = "critter_celestial_lotus_phoenix",
            name = "Celestial Lotus Phoenix",
            description = "The legendary Level 5,000 spirit bird crowned with orbiting stardust!",
            rarity = CollectibleRarity.MYTHIC,
            unlockHint = "Ultimate Mythic pet — Royal Chest, Wheel, or 5,000 levels!",
            milestoneLevelsRequired = MAX_PET_UNLOCK_LEVEL,
            motion = CritterMotion.HOVER,
            primaryHex = 0xFFFFB703,
            secondaryHex = 0xFFFF4D8D,
            accentHex = 0xFF72EFDD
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
            unlockHint = "Win in pond games or complete 400 levels",
            milestoneLevelsRequired = 400,
            isDarkBackdrop = false,
            topBgHex = 0xFFAEE8D5,
            midBgHex = 0xFFE9FAF4,
            bottomBgHex = 0xFFCBEEDB,
            accentHex = 0xFF0E8F6B,
            particleHex = 0xFF34D399
        ),
        PondBiome(
            id = "biome_sunset_swamp",
            name = "Sunset Swamp",
            description = "Golden amber skies reflecting across swaying cattail reeds.",
            rarity = CollectibleRarity.RARE,
            unlockHint = "Win in Emerald/Royal Chests, Wheel, or 1,200 levels",
            milestoneLevelsRequired = 1200,
            isDarkBackdrop = false,
            topBgHex = 0xFFFFD8A8,
            midBgHex = 0xFFFFF3E0,
            bottomBgHex = 0xFFEBD9F2,
            accentHex = 0xFFE07A22,
            particleHex = 0xFFFFB703
        ),
        PondBiome(
            id = "biome_sakura_garden",
            name = "Sakura Koi Garden",
            description = "Drifting cherry blossom petals over tranquil jade waters.",
            rarity = CollectibleRarity.RARE,
            unlockHint = "Win in Emerald/Royal Chests, Wheel, or 2,200 levels",
            milestoneLevelsRequired = 2200,
            isDarkBackdrop = false,
            topBgHex = 0xFFFFDCE8,
            midBgHex = 0xFFFFF7FA,
            bottomBgHex = 0xFFD9F3EE,
            accentHex = 0xFFE0578A,
            particleHex = 0xFFF472B6
        ),
        PondBiome(
            id = "biome_night_pond",
            name = "Bioluminescent Night Pond",
            description = "Moonlit starlight water glowing with electric cyan fireflies.",
            rarity = CollectibleRarity.EPIC,
            unlockHint = "Rare prize from Royal Chest, Tadpole Wheel, or 3,600 levels",
            milestoneLevelsRequired = 3600,
            isDarkBackdrop = true,
            topBgHex = 0xFF0D1B2A,
            midBgHex = 0xFF162C3D,
            bottomBgHex = 0xFF112936,
            accentHex = 0xFF56CFE1,
            particleHex = 0xFF72EFDD
        ),
        // ==================== GLOBAL & UK SEASONAL BACKGROUNDS ====================
        PondBiome(
            id = "biome_seasonal_new_year",
            name = "Midnight Fireworks Pond",
            description = "Sparkling New Year's fireworks, champagne starlight & confetti ripples!",
            rarity = CollectibleRarity.UNCOMMON,
            unlockHint = "Free during New Year's (27 Dec–6 Jan) or Daily Bonus!",
            milestoneLevelsRequired = null,
            isDarkBackdrop = true,
            topBgHex = 0xFF0D1030,
            midBgHex = 0xFF1A1E4D,
            bottomBgHex = 0xFF13193D,
            accentHex = 0xFFFFD54F,
            particleHex = 0xFFFFE57F,
            seasonalEvent = SeasonalEvent.NEW_YEAR
        ),
        PondBiome(
            id = "biome_seasonal_chinese_new_year",
            name = "Lantern Dragon Pond",
            description = "Glowing crimson silk lanterns, lucky gold coins & warm festive water!",
            rarity = CollectibleRarity.UNCOMMON,
            unlockHint = "Free during Chinese New Year (19 Jan–5 Feb) or Daily Bonus!",
            milestoneLevelsRequired = null,
            isDarkBackdrop = true,
            topBgHex = 0xFF3D0C0C,
            midBgHex = 0xFF6B1414,
            bottomBgHex = 0xFF4A1010,
            accentHex = 0xFFFFB703,
            particleHex = 0xFFFFD166,
            seasonalEvent = SeasonalEvent.CHINESE_NEW_YEAR
        ),
        PondBiome(
            id = "biome_seasonal_valentines",
            name = "Rose Heart Lagoon",
            description = "Valentine's floating hearts, rose petals & warm pink ripples!",
            rarity = CollectibleRarity.UNCOMMON,
            unlockHint = "Free during Valentine's Day (6–18 Feb) or Daily Bonus!",
            milestoneLevelsRequired = null,
            isDarkBackdrop = false,
            topBgHex = 0xFFFFD1E3,
            midBgHex = 0xFFFFF0F6,
            bottomBgHex = 0xFFFAD4E4,
            accentHex = 0xFFD81B60,
            particleHex = 0xFFFF5C8A,
            seasonalEvent = SeasonalEvent.VALENTINES
        ),
        PondBiome(
            id = "biome_seasonal_ramadan",
            name = "Crescent Lantern Oasis",
            description = "Starry sapphire twilight, golden crescent moon & glowing Fanoos lanterns!",
            rarity = CollectibleRarity.UNCOMMON,
            unlockHint = "Free during Ramadan (19 Feb–10 Mar) or Daily Bonus!",
            milestoneLevelsRequired = null,
            isDarkBackdrop = true,
            topBgHex = 0xFF0B1638,
            midBgHex = 0xFF152959,
            bottomBgHex = 0xFF0F2147,
            accentHex = 0xFFF59E0B,
            particleHex = 0xFFFDE68A,
            seasonalEvent = SeasonalEvent.RAMADAN
        ),
        PondBiome(
            id = "biome_seasonal_st_patricks",
            name = "Emerald Rainbow Pond",
            description = "Arching rainbow skies, drifting shamrocks & golden lucky sparkles!",
            rarity = CollectibleRarity.UNCOMMON,
            unlockHint = "Free during St. Patrick's Day (11–19 Mar) or Daily Bonus!",
            milestoneLevelsRequired = null,
            isDarkBackdrop = false,
            topBgHex = 0xFFC7F5D9,
            midBgHex = 0xFFEAFDF0,
            bottomBgHex = 0xFFB8ECCB,
            accentHex = 0xFF15803D,
            particleHex = 0xFFF59E0B,
            seasonalEvent = SeasonalEvent.ST_PATRICKS
        ),
        PondBiome(
            id = "biome_seasonal_holi",
            name = "Rainbow Holi Pond",
            description = "Joyful clouds of magenta, turquoise & marigold spring colour powder!",
            rarity = CollectibleRarity.UNCOMMON,
            unlockHint = "Free during Holi Colour Fest (20–26 Mar) or Daily Bonus!",
            milestoneLevelsRequired = null,
            isDarkBackdrop = false,
            topBgHex = 0xFFFFD9EC,
            midBgHex = 0xFFFFF7E0,
            bottomBgHex = 0xFFD2F5FA,
            accentHex = 0xFFDB2777,
            particleHex = 0xFF06B6D4,
            seasonalEvent = SeasonalEvent.HOLI
        ),
        PondBiome(
            id = "biome_seasonal_easter",
            name = "Easter Meadow Pond",
            description = "Spring daffodils, pastel painted eggs & blossoms by the reeds!",
            rarity = CollectibleRarity.UNCOMMON,
            unlockHint = "Free during Easter Spring (27 Mar–25 Apr) or Daily Bonus!",
            milestoneLevelsRequired = null,
            isDarkBackdrop = false,
            topBgHex = 0xFFD9F3FF,
            midBgHex = 0xFFFFFAE0,
            bottomBgHex = 0xFFC7F5E3,
            accentHex = 0xFF7B4FD6,
            particleHex = 0xFFFFCA3A,
            seasonalEvent = SeasonalEvent.EASTER
        ),
        PondBiome(
            id = "biome_seasonal_summer_solstice",
            name = "Midsummer Sunburst Lagoon",
            description = "Radiant longest-day sunbeams, golden sunflowers & turquoise ripples!",
            rarity = CollectibleRarity.UNCOMMON,
            unlockHint = "Free during Summer Solstice (10–19 Jun) or Daily Bonus!",
            milestoneLevelsRequired = null,
            isDarkBackdrop = false,
            topBgHex = 0xFFFFE599,
            midBgHex = 0xFFFFF8DC,
            bottomBgHex = 0xFFBDEEF5,
            accentHex = 0xFFE67E00,
            particleHex = 0xFFFFB703,
            seasonalEvent = SeasonalEvent.SUMMER_SOLSTICE
        ),
        PondBiome(
            id = "biome_seasonal_heart_aversary",
            name = "Heart-aversary Lagoon",
            description = "End-of-June twin-heart celebration with golden sparkles & sunlit lotus!",
            rarity = CollectibleRarity.RARE,
            unlockHint = "Free during Heart-aversary (20–30 June) or Daily Bonus!",
            milestoneLevelsRequired = null,
            isDarkBackdrop = false,
            topBgHex = 0xFFFFDCEB,
            midBgHex = 0xFFFFF5D6,
            bottomBgHex = 0xFFB8EFE8,
            accentHex = 0xFFE63973,
            particleHex = 0xFFFFB703,
            seasonalEvent = SeasonalEvent.HEART_AVERSARY
        ),
        PondBiome(
            id = "biome_seasonal_summer_carnival",
            name = "Tropical Beach Pond",
            description = "Sunny turquoise surf, bright beach parasols & floating ocean bubbles!",
            rarity = CollectibleRarity.UNCOMMON,
            unlockHint = "Free during Summer Carnival (20 Jul–10 Aug) or Daily Bonus!",
            milestoneLevelsRequired = null,
            isDarkBackdrop = false,
            topBgHex = 0xFFBCEBFF,
            midBgHex = 0xFFEBF9FF,
            bottomBgHex = 0xFFFFEAB8,
            accentHex = 0xFF0284C7,
            particleHex = 0xFFFF6B6B,
            seasonalEvent = SeasonalEvent.SUMMER_CARNIVAL
        ),
        PondBiome(
            id = "biome_seasonal_mid_autumn",
            name = "Harvest Moon Lantern Pond",
            description = "Glowing golden full moon, floating sky lanterns & autumn osmanthus!",
            rarity = CollectibleRarity.UNCOMMON,
            unlockHint = "Free during Mid-Autumn Moon (18–30 Sep) or Daily Bonus!",
            milestoneLevelsRequired = null,
            isDarkBackdrop = true,
            topBgHex = 0xFF111B33,
            midBgHex = 0xFF1C2E4A,
            bottomBgHex = 0xFF15293E,
            accentHex = 0xFFFBBF24,
            particleHex = 0xFFFDE68A,
            seasonalEvent = SeasonalEvent.MID_AUTUMN
        ),
        PondBiome(
            id = "biome_seasonal_halloween",
            name = "Spooky Pumpkin Hollow",
            description = "Glowing jack-o'-lanterns, friendly bats & a harvest moon!",
            rarity = CollectibleRarity.UNCOMMON,
            unlockHint = "Free during Halloween (15 Oct–2 Nov) or Daily Bonus!",
            milestoneLevelsRequired = null,
            isDarkBackdrop = true,
            topBgHex = 0xFF1A0F33,
            midBgHex = 0xFF2D174D,
            bottomBgHex = 0xFF21123B,
            accentHex = 0xFFFF7A00,
            particleHex = 0xFFFFB703,
            seasonalEvent = SeasonalEvent.HALLOWEEN
        ),
        PondBiome(
            id = "biome_seasonal_bonfire",
            name = "Bonfire Sparkler Pond",
            description = "Crisp November fireworks, dancing campfire embers & starry ripples!",
            rarity = CollectibleRarity.UNCOMMON,
            unlockHint = "Free during Bonfire Night (3–6 Nov) or Daily Bonus!",
            milestoneLevelsRequired = null,
            isDarkBackdrop = true,
            topBgHex = 0xFF1A1026,
            midBgHex = 0xFF2B1933,
            bottomBgHex = 0xFF29161E,
            accentHex = 0xFFFB923C,
            particleHex = 0xFFFFD166,
            seasonalEvent = SeasonalEvent.BONFIRE_NIGHT
        ),
        PondBiome(
            id = "biome_seasonal_diwali",
            name = "Diwali Festival of Lights",
            description = "Floating clay diya lamps, marigold blossoms & royal rangoli sparkles!",
            rarity = CollectibleRarity.UNCOMMON,
            unlockHint = "Free during Diwali (7–16 Nov) or Daily Bonus!",
            milestoneLevelsRequired = null,
            isDarkBackdrop = true,
            topBgHex = 0xFF290D3D,
            midBgHex = 0xFF42155C,
            bottomBgHex = 0xFF2E1245,
            accentHex = 0xFFFBBF24,
            particleHex = 0xFFFDE047,
            seasonalEvent = SeasonalEvent.DIWALI
        ),
        PondBiome(
            id = "biome_seasonal_thanksgiving",
            name = "Autumn Harvest Pond",
            description = "Warm cinnamon skies, swirling red maple leaves & cosy harvest pumpkins!",
            rarity = CollectibleRarity.UNCOMMON,
            unlockHint = "Free during Thanksgiving (17–30 Nov) or Daily Bonus!",
            milestoneLevelsRequired = null,
            isDarkBackdrop = false,
            topBgHex = 0xFFFFD8A8,
            midBgHex = 0xFFFFF2DB,
            bottomBgHex = 0xFFF5CCA0,
            accentHex = 0xFFB45309,
            particleHex = 0xFFDC2626,
            seasonalEvent = SeasonalEvent.THANKSGIVING
        ),
        PondBiome(
            id = "biome_seasonal_christmas",
            name = "Snowy Christmas Pond",
            description = "Drifting snowflakes, twinkling fairy lights & festive pines!",
            rarity = CollectibleRarity.UNCOMMON,
            unlockHint = "Free during Christmas (1–19 & 23–26 Dec) or Daily Bonus!",
            milestoneLevelsRequired = null,
            isDarkBackdrop = true,
            topBgHex = 0xFF0E2942,
            midBgHex = 0xFF19425E,
            bottomBgHex = 0xFF12364C,
            accentHex = 0xFFFFD166,
            particleHex = 0xFFE0F7FA,
            seasonalEvent = SeasonalEvent.CHRISTMAS
        ),
        PondBiome(
            id = "biome_seasonal_winter_solstice",
            name = "Aurora Solstice Pond",
            description = "Dancing emerald-violet Northern Lights, frosted stars & snow crystals!",
            rarity = CollectibleRarity.UNCOMMON,
            unlockHint = "Free during Winter Solstice (20–22 Dec) or Daily Bonus!",
            milestoneLevelsRequired = null,
            isDarkBackdrop = true,
            topBgHex = 0xFF071A2F,
            midBgHex = 0xFF0F2D45,
            bottomBgHex = 0xFF0B2338,
            accentHex = 0xFF22D3EE,
            particleHex = 0xFFA7F3D0,
            seasonalEvent = SeasonalEvent.WINTER_SOLSTICE
        )
    )

    val skins: List<FrogSkin> = listOf(
        FrogSkin(
            id = "skin_blue_poison_dart",
            name = "Blue Poison Dart",
            description = "Electric rainforest cobalt coated in glossy ink-black spots.",
            rarity = CollectibleRarity.RARE,
            unlockHint = "Win in Emerald/Royal Chests, Wheel, or 900 levels",
            milestoneLevelsRequired = 900,
            palette = FrogColorPalette.CERULEAN,
            texture = FrogTexture.GLOSSY,
            pattern = FrogPattern.SPOTS,
            auraHex = 0xFF3B82F6
        ),
        FrogSkin(
            id = "skin_glass_frog",
            name = "Crystal Glass Frog",
            description = "Prismatic emerald-mint sheen with glistening crystal facets!",
            rarity = CollectibleRarity.RARE,
            unlockHint = "Win in Emerald/Royal Chests, Wheel, or 1,800 levels",
            milestoneLevelsRequired = 1800,
            palette = FrogColorPalette.MINT_GLASS,
            texture = FrogTexture.CRYSTAL,
            pattern = FrogPattern.HEART_BELLY,
            auraHex = 0xFF56CFE1
        ),
        FrogSkin(
            id = "skin_sakura_lotus",
            name = "Sakura Lotus",
            description = "Delicate petal-pink iridescent finish with twinkling stardust.",
            rarity = CollectibleRarity.EPIC,
            unlockHint = "Rare prize from Royal Chest, Tadpole Wheel, or 3,100 levels",
            milestoneLevelsRequired = 3100,
            palette = FrogColorPalette.SAKURA,
            texture = FrogTexture.SHIMMER,
            pattern = FrogPattern.FRECKLES,
            auraHex = 0xFFF472B6
        ),
        FrogSkin(
            id = "skin_golden_mantella",
            name = "Golden Mantella",
            description = "Dazzling sunburst gold shimmer with warm starry glow!",
            rarity = CollectibleRarity.EPIC,
            unlockHint = "Rare prize from Royal Chest, Tadpole Wheel, or 4,400 levels",
            milestoneLevelsRequired = 4400,
            palette = FrogColorPalette.SUNBURST,
            texture = FrogTexture.SHIMMER,
            pattern = FrogPattern.DIAMONDS,
            auraHex = 0xFFFFCA3A
        )
    )

    val all: List<PondCollectibleItem> = critters + biomes + skins

    private val byIdMap: Map<String, PondCollectibleItem> = all.associateBy { it.id }

    fun byId(id: String): PondCollectibleItem? = byIdMap[id]

    fun critterById(id: String): PondCritter? = byIdMap[id] as? PondCritter

    fun biomeById(id: String): PondBiome {
        if (id == EXPLICIT_DEFAULT_BIOME_ID) return biomes.first()
        return (byIdMap[id] as? PondBiome) ?: biomes.first()
    }

    fun seasonalBiomeFor(season: SeasonalEvent): PondBiome? =
        if (!season.isActiveHoliday) null else biomes.firstOrNull { it.seasonalEvent == season }

    fun isBiomeAvailable(
        biome: PondBiome,
        unlockedIds: Set<String>,
        activeSeason: SeasonalEvent = SeasonalCalendar.currentSeason()
    ): Boolean = biome.isDefaultUnlocked ||
        biome.id in unlockedIds ||
        (biome.seasonalEvent != null && biome.seasonalEvent == activeSeason)

    /**
     * Resolves the biome to show: if the player is on the untouched default sunny pond and a UK holiday
     * season is active, automatically showcase the festive seasonal pond. If the player explicitly picked
     * Sunny Lily Pond (EXPLICIT_DEFAULT_BIOME_ID), always honour their choice!
     */
    fun effectiveBiome(
        equippedBiomeId: String,
        activeSeason: SeasonalEvent = SeasonalCalendar.currentSeason()
    ): PondBiome {
        if (equippedBiomeId == EXPLICIT_DEFAULT_BIOME_ID) {
            return biomes.first()
        }
        if (equippedBiomeId == DEFAULT_BIOME_ID && activeSeason.isActiveHoliday) {
            seasonalBiomeFor(activeSeason)?.let { return it }
        }
        return biomeById(equippedBiomeId)
    }

    fun skinById(id: String?): FrogSkin? =
        if (id.isNullOrBlank()) null else byIdMap[id] as? FrogSkin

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
     * Progressive rarity ceiling for random pond mini-game collectible drops across the 5,000-level
     * Maths & English combined journey so starter critters unlock first while Mythic pets stay endgame.
     */
    fun maxCollectibleRarityForLevels(levelsCompleted: Int): CollectibleRarity = when {
        levelsCompleted < 300 -> CollectibleRarity.UNCOMMON
        levelsCompleted < 900 -> CollectibleRarity.RARE
        levelsCompleted < 2000 -> CollectibleRarity.EPIC
        levelsCompleted < 3500 -> CollectibleRarity.LEGENDARY
        else -> CollectibleRarity.MYTHIC
    }

    /**
     * Rolls a weighted random unowned collectible (Critter, Biome, or Rare Skin),
     * capped at both [maxRarity] and the player's [levelsCompleted] progression band.
     * If all items within the current band are already owned, steps up only to the next
     * closest unowned rarity tier so early players never jump straight to Mythic legends.
     * Returns null if the player already owns every unlockable collectible.
     */
    fun rollUnownedCollectible(
        ownedIds: Set<String>,
        allowedTypes: Set<PondCollectibleType> = PondCollectibleType.entries.toSet(),
        maxRarity: CollectibleRarity = CollectibleRarity.MYTHIC,
        levelsCompleted: Int = Int.MAX_VALUE,
        rng: Random = Random.Default,
        activeSeason: SeasonalEvent = SeasonalCalendar.currentSeason()
    ): PondCollectibleItem? {
        val allEligible = all.filter { item ->
            item.type in allowedTypes &&
                item.id !in ownedIds &&
                !(item is PondBiome && item.isDefaultUnlocked) &&
                !(item is PondBiome && item.seasonalEvent != null && item.seasonalEvent != activeSeason)
        }
        if (allEligible.isEmpty()) return null
        val levelCap = maxCollectibleRarityForLevels(levelsCompleted)
        val effectiveMaxOrdinal = minOf(maxRarity.ordinal, levelCap.ordinal)
        val capped = allEligible.filter { it.rarity.ordinal <= effectiveMaxOrdinal }
        val candidates = if (capped.isNotEmpty()) {
            capped
        } else {
            val nextTierOrdinal = allEligible.minOf { it.rarity.ordinal }
            allEligible.filter { it.rarity.ordinal == nextTierOrdinal }
        }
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
            badgeSubtitle = "Collected all Common pond amphibians!",
            bonusStars = 125,
            exclusiveAccessoryId = "head_lily_crown",
            exclusiveAccessoryName = "Lotus Garland Crown",
            badgeAccentHex = 0xFF169859
        ),
        StampSetBonusDefinition(
            rarity = StampRarity.RARE,
            badgeTitle = "Rainforest Explorer",
            badgeSubtitle = "Collected all Rare exotic amphibians!",
            bonusStars = 250,
            exclusiveAccessoryId = "neck_explorer_compass",
            exclusiveAccessoryName = "Golden Pond Compass",
            badgeAccentHex = 0xFF168AAD
        ),
        StampSetBonusDefinition(
            rarity = StampRarity.EPIC,
            badgeTitle = "Canopy Champion",
            badgeSubtitle = "Collected all Epic amphibians of the world!",
            bonusStars = 400,
            exclusiveAccessoryId = "back_biolum_wings",
            exclusiveAccessoryName = "Firefly Glow Wings",
            badgeAccentHex = 0xFF7B61FF
        ),
        StampSetBonusDefinition(
            rarity = StampRarity.MYTHIC,
            badgeTitle = "Mythic Pond Sovereign",
            badgeSubtitle = "Collected every Legendary Mythic amphibian!",
            bonusStars = 600,
            exclusiveAccessoryId = "held_starlight_lantern",
            exclusiveAccessoryName = "Starlight Lotus Lantern",
            badgeAccentHex = 0xFFFFB703
        )
    )

    private val byRarityMap = allDefinitions.associateBy { it.rarity }

    fun definitionFor(rarity: StampRarity): StampSetBonusDefinition =
        byRarityMap.getValue(rarity)

    fun setProgress(rarity: StampRarity, ownedStampIds: Set<String>): Pair<Int, Int> {
        val canonicalOwned = ownedStampIds.map(FrogStampCatalog::canonicalId).toSet()
        val setStamps = FrogStampCatalog.byRarity(rarity)
        val owned = setStamps.count { it.id in canonicalOwned }
        return owned to setStamps.size
    }

    fun isSetComplete(rarity: StampRarity, ownedStampIds: Set<String>): Boolean {
        val canonicalOwned = ownedStampIds.map(FrogStampCatalog::canonicalId).toSet()
        val setStamps = FrogStampCatalog.byRarity(rarity)
        return setStamps.isNotEmpty() && setStamps.all { it.id in canonicalOwned }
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
