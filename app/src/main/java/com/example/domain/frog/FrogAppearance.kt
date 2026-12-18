package com.example.domain.frog

import kotlin.random.Random

enum class FrogTraitTier(
    val label: String,
    val badgeBgHex: Long,
    val badgeTextHex: Long,
    val borderHex: Long
) {
    STARTER("Starter", 0xFFD6F7E2, 0xFF0A5C34, 0xFF56B87F),
    UNCOMMON("Uncommon", 0xFFD6F3FA, 0xFF095169, 0xFF2FA8CC),
    RARE("Rare", 0xFFECE7FF, 0xFF4B2FD4, 0xFF8C6EFF),
    EPIC("Epic", 0xFFFFE0F0, 0xFF8F1D58, 0xFFE0578A),
    LEGENDARY("Legendary", 0xFFFFF0C2, 0xFF8A4B00, 0xFFFFB703),
    MYTHIC("Mythic", 0xFF1E1B4B, 0xFFFFE66D, 0xFF64DFDF);

    companion object {
        fun forLevel(requiredLevels: Int): FrogTraitTier = when {
            requiredLevels <= 0 -> STARTER
            requiredLevels <= 450 -> UNCOMMON
            requiredLevels <= 1200 -> RARE
            requiredLevels <= 2300 -> EPIC
            requiredLevels <= 3500 -> LEGENDARY
            else -> MYTHIC
        }
    }
}

enum class FrogHeadStyle(val label: String, val subtitle: String, val unlockLevels: Int = 0) {
    CLASSIC_DOME("Classic Pond", "Sculpted brow & cheeks", 0),
    SLEEPY_CHILL("Chill Zen", "Soft mellow dome", 0),
    ROUND_RAIN("Rain Pebble", "Plump round pebble", 0),
    BIG_EYED_TREE("Starry Tree", "Tall glossy eye turrets", 100),
    CHEEKY_DART("Cheeky Dart", "Tapered snout & dimples", 325),
    LONG_SNOUT("Explorer Snout", "Pointy Pinocchio nose", 675),
    MOSSY_CREST("Mossy Leaf", "Fringed leafy ear tufts", 1100),
    HORNED_PACMAN("Horned Frog", "Wide jaw & ivory horns", 1650),
    LOTUS_BLOOM("Lotus Crest", "Blooming waterlily petals", 2200),
    CROWNED_TOAD("Crowned Toad", "Regal bony brow ridges", 2750),
    DRAGON_CREST("Pond Dragon", "Jade horns & flowing whiskers", 3250),
    AXOLOTL_GILL("Water Sprite", "Feathery glowing gills", 3800),
    CELESTIAL_HALO("Star Sovereign", "Orbiting golden starlight halo", 4550);

    val tier: FrogTraitTier get() = FrogTraitTier.forLevel(unlockLevels)
}

enum class FrogEyeStyle(val label: String, val subtitle: String, val unlockLevels: Int = 0) {
    BRIGHT_POND("Bright Pond", "Glossy round catchlights", 0),
    SLEEPY_ZEN("Chill Lids", "Relaxed half-closed lids", 0),
    BUTTON_PEBBLE("Button Beads", "Glossy plush bead eyes", 0),
    RED_EYED_TREE("Ruby Tree", "Vibrant ruby vertical slit", 175),
    HEART_SHINE("Sweet Hearts", "Glowing heart catchlights", 525),
    GOLDEN_CAT("Golden Amber", "Metallic gold slit iris", 975),
    HYPNO_SWIRL("Pond Ripple", "Shimmering aqua rings", 1550),
    SOLAR_FLARE("Solar Flare", "Blazing rotating sun iris", 2450),
    STARRY_SPARKLE("Starry Eyes", "Twin starlight sparkles", 3050),
    PRISM_GEM("Prism Gem", "Shifting rainbow crystal iris", 3700),
    GALAXY_VORTEX("Cosmic Swirl", "Spinning nebula vortex", 4700);

    val tier: FrogTraitTier get() = FrogTraitTier.forLevel(unlockLevels)
}

enum class FrogMouthStyle(val label: String, val subtitle: String, val unlockLevels: Int = 0) {
    HAPPY_SMILE("Pond Smile", "Classic cheerful grin", 0),
    GRUMPY_POUT("Rain Pout", "Adorable grumpy frown", 0),
    WHISTLE_O("Curious O", "Cute little humming O", 0),
    CAT_SMILE("Bouncy :3", "Sweet curled W-smile", 75),
    OPEN_CROAK("Joyful Croak", "Singing open smile", 275),
    WIDE_PACMAN("Big Grin", "Extra-wide happy mouth", 625),
    CHEEKY_BLEP("Cheeky Blep", "Wiggling pink tongue", 1050),
    BUBBLE_BLOW("Bubble Pop", "Shimmering floating bubble", 1475),
    TOOTHY_GRIN("Tiny Fang", "Playful little baby fang", 2050),
    SPARKLE_SMILE("Dazzle Grin", "Gleaming star-flash smile", 2900),
    DRAGON_PUFF("Ember Puff", "Dancing magic flame wisps", 4125);

    val tier: FrogTraitTier get() = FrogTraitTier.forLevel(unlockLevels)
}

enum class FrogBodyStyle(val label: String, val subtitle: String, val unlockLevels: Int = 0) {
    PLUMP_PEAR("Classic Plump", "Friendly pear belly", 0),
    ROUND_CHUBBY("Chubby Orb", "Super round pebble", 0),
    SLEEK_ATHLETIC("Nimble Tree", "Agile jumper torso", 0),
    LONG_DART("Slender Dart", "Graceful arched torso", 225),
    WIDE_BULLFROG("Mighty Bull", "Wide proud chest", 575),
    MOSSY_HUNCH("Forest Toad", "Broad mossy shoulders", 1000),
    TINY_TADPOLE("Tadpole Tail", "Curled pond swimmer tail", 1525),
    BUBBLE_SAC("Vocal Croaker", "Giant shimmering sac", 2375),
    CRYSTAL_SHELL("Crystal Back", "Glowing amethyst gem ridges", 2825),
    ROYAL_PUFF("Puffy Chest", "Plush scalloped belly", 3375),
    ASTRAL_CLOAK("Nebula Float", "Orbiting cosmic rune ring", 4275);

    val tier: FrogTraitTier get() = FrogTraitTier.forLevel(unlockLevels)
}

enum class FrogLegStyle(val label: String, val subtitle: String, val unlockLevels: Int = 0) {
    CLASSIC_WEBBED("Webbed Hop", "Classic 3-toe webs", 0),
    CHUBBY_STUBBY("Stubby Paws", "Tiny tucked toe beans", 0),
    TREE_SUCKER("Sticky Pads", "Bright round suckers", 125),
    SPRINGY_LONG("High Jumper", "Long springy knees", 400),
    FINNED_SWIMMER("Pond Flippers", "Wide aqua paddles", 875),
    MOSSY_FRINGED("Leafy Fringes", "Camo leaf-fringed legs", 1400),
    ROYAL_BOOTED("Tufted Toes", "Curled golden tips", 2525),
    CLOUD_BOUNCE("Cloud Hoppers", "Floating puffy cloud paws", 3100),
    GLIDING_PARACHUTE("Glider Webs", "Huge flying-frog fans", 3600),
    STARLIGHT_STEP("Astral Steps", "Orbiting comet-ring boots", 4425);

    val tier: FrogTraitTier get() = FrogTraitTier.forLevel(unlockLevels)
}

enum class FrogColorPalette(
    val label: String,
    val skinHex: Long,
    val skinDarkHex: Long,
    val bellyHex: Long,
    val cheekHex: Long,
    val eyeIrisHex: Long,
    val badgeBgHex: Long,
    val patternHex: Long,
    val unlockLevels: Int = 0
) {
    EMERALD(
        label = "Lily Green",
        skinHex = 0xFF2EB866,
        skinDarkHex = 0xFF197A40,
        bellyHex = 0xFFD9F9C6,
        cheekHex = 0xFFFF9898,
        eyeIrisHex = 0xFFFFF8D6,
        badgeBgHex = 0xFFDFF7E2,
        patternHex = 0xFF156E38,
        unlockLevels = 0
    ),
    LIME_TREE(
        label = "Neon Leaf",
        skinHex = 0xFF7AD92B,
        skinDarkHex = 0xFF3F8A12,
        bellyHex = 0xFFF2FFBA,
        cheekHex = 0xFFFF8A80,
        eyeIrisHex = 0xFFFFF3B0,
        badgeBgHex = 0xFFE9FBD4,
        patternHex = 0xFF2E6B0C,
        unlockLevels = 0
    ),
    SANDY_PEACH(
        label = "Desert Sand",
        skinHex = 0xFFD9945E,
        skinDarkHex = 0xFF965627,
        bellyHex = 0xFFFFECDB,
        cheekHex = 0xFFFF8A80,
        eyeIrisHex = 0xFFFFF9E6,
        badgeBgHex = 0xFFFFEBDC,
        patternHex = 0xFF7D431A,
        unlockLevels = 0
    ),
    MOSS_FOREST(
        label = "Forest Moss",
        skinHex = 0xFF56824B,
        skinDarkHex = 0xFF2B4A26,
        bellyHex = 0xFFE6EBC8,
        cheekHex = 0xFFE5987C,
        eyeIrisHex = 0xFFFFE082,
        badgeBgHex = 0xFFE1ECDC,
        patternHex = 0xFF263B1F,
        unlockLevels = 0
    ),
    MIDNIGHT_TEAL(
        label = "Pond Teal",
        skinHex = 0xFF0E6B74,
        skinDarkHex = 0xFF063B42,
        bellyHex = 0xFFB8E6E0,
        cheekHex = 0xFFFF9E80,
        eyeIrisHex = 0xFFFFE57F,
        badgeBgHex = 0xFFD4F3EE,
        patternHex = 0xFF042B30,
        unlockLevels = 50
    ),
    TANGERINE(
        label = "Sunset Hop",
        skinHex = 0xFFFF6B1A,
        skinDarkHex = 0xFFB53B00,
        bellyHex = 0xFFFFE2C4,
        cheekHex = 0xFFFFD166,
        eyeIrisHex = 0xFFFFFBEB,
        badgeBgHex = 0xFFFFE8D6,
        patternHex = 0xFF8C2800,
        unlockLevels = 150
    ),
    STRAWBERRY(
        label = "Berry Red",
        skinHex = 0xFFD92B48,
        skinDarkHex = 0xFF8F1228,
        bellyHex = 0xFFFFCBD5,
        cheekHex = 0xFFFFD166,
        eyeIrisHex = 0xFFFFFFFF,
        badgeBgHex = 0xFFFFE3E7,
        patternHex = 0xFF630A1A,
        unlockLevels = 300
    ),
    CERULEAN(
        label = "Blue Dart",
        skinHex = 0xFF1D5FD6,
        skinDarkHex = 0xFF0E3482,
        bellyHex = 0xFFC2DFFF,
        cheekHex = 0xFFFF9EC5,
        eyeIrisHex = 0xFFFFF5CC,
        badgeBgHex = 0xFFD9EEFF,
        patternHex = 0xFF091E4D,
        unlockLevels = 475
    ),
    CORAL_REEF(
        label = "Coral Reef",
        skinHex = 0xFFFF785A,
        skinDarkHex = 0xFFC44029,
        bellyHex = 0xFFBDF7F2,
        cheekHex = 0xFFFFD166,
        eyeIrisHex = 0xFFE0FBFC,
        badgeBgHex = 0xFFFFE8E0,
        patternHex = 0xFF0D8A8A,
        unlockLevels = 750
    ),
    SAKURA(
        label = "Lotus Pink",
        skinHex = 0xFFF279B4,
        skinDarkHex = 0xFFB33977,
        bellyHex = 0xFFFFE8F3,
        cheekHex = 0xFFFFA8C8,
        eyeIrisHex = 0xFFFFFFFF,
        badgeBgHex = 0xFFFFE3F0,
        patternHex = 0xFF8C2058,
        unlockLevels = 1075
    ),
    ARCTIC_FROST(
        label = "Glacier Ice",
        skinHex = 0xFF8BD8FF,
        skinDarkHex = 0xFF3378AD,
        bellyHex = 0xFFF5FBFF,
        cheekHex = 0xFFFFB5D8,
        eyeIrisHex = 0xFFFFFFFF,
        badgeBgHex = 0xFFE6F7FF,
        patternHex = 0xFF2B6CB0,
        unlockLevels = 1350
    ),
    MINT_GLASS(
        label = "Aqua Glass",
        skinHex = 0xFF4BEBC4,
        skinDarkHex = 0xFF13947A,
        bellyHex = 0xFFE6FFF9,
        cheekHex = 0xFFFF9EB8,
        eyeIrisHex = 0xFFE8FFF9,
        badgeBgHex = 0xFFD9FFF5,
        patternHex = 0xFF0E87C9,
        unlockLevels = 1800
    ),
    SAKURA_GOLD(
        label = "Royal Blossom",
        skinHex = 0xFFD9388A,
        skinDarkHex = 0xFF8C1454,
        bellyHex = 0xFFFFF2B2,
        cheekHex = 0xFFFFB347,
        eyeIrisHex = 0xFFFFF8DC,
        badgeBgHex = 0xFFFFE3F3,
        patternHex = 0xFFD4920B,
        unlockLevels = 2250
    ),
    POISON_GOLD(
        label = "Bumble Dart",
        skinHex = 0xFFFFE429,
        skinDarkHex = 0xFFB59200,
        bellyHex = 0xFFFFFBD6,
        cheekHex = 0xFFFF7F50,
        eyeIrisHex = 0xFFFFFFFF,
        badgeBgHex = 0xFFFFF8CC,
        patternHex = 0xFF181A20,
        unlockLevels = 2625
    ),
    BERRY_PLUM(
        label = "Galaxy Plum",
        skinHex = 0xFF8B5CF6,
        skinDarkHex = 0xFF4C1D95,
        bellyHex = 0xFFE9DDFF,
        cheekHex = 0xFFFF94CC,
        eyeIrisHex = 0xFFFFF0A6,
        badgeBgHex = 0xFFEDE6FF,
        patternHex = 0xFF3B1385,
        unlockLevels = 3200
    ),
    AURORA_NEON(
        label = "Aurora Neon",
        skinHex = 0xFF00D4A8,
        skinDarkHex = 0xFF007A68,
        bellyHex = 0xFFE6D9FF,
        cheekHex = 0xFFF472B6,
        eyeIrisHex = 0xFFE0F7FF,
        badgeBgHex = 0xFFD5FFF7,
        patternHex = 0xFF7C3AED,
        unlockLevels = 3650
    ),
    SUNBURST(
        label = "Golden Toad",
        skinHex = 0xFFE89B1C,
        skinDarkHex = 0xFF8F5100,
        bellyHex = 0xFFFFF6D1,
        cheekHex = 0xFFFF7B54,
        eyeIrisHex = 0xFFFFFCE6,
        badgeBgHex = 0xFFFFF2C2,
        patternHex = 0xFF9C4B00,
        unlockLevels = 4000
    ),
    OBSIDIAN_STAR(
        label = "Midnight Ink",
        skinHex = 0xFF2B2F5C,
        skinDarkHex = 0xFF12142E,
        bellyHex = 0xFFD0D9FF,
        cheekHex = 0xFFFF7EB6,
        eyeIrisHex = 0xFF72EFDD,
        badgeBgHex = 0xFFE2E5F8,
        patternHex = 0xFF72EFDD,
        unlockLevels = 4625
    ),
    SOLAR_PHOENIX(
        label = "Solar Phoenix",
        skinHex = 0xFF9E1930,
        skinDarkHex = 0xFF5C0A18,
        bellyHex = 0xFFFFE66D,
        cheekHex = 0xFFFFA938,
        eyeIrisHex = 0xFFFFF5B8,
        badgeBgHex = 0xFFFFE2DC,
        patternHex = 0xFFFF8C00,
        unlockLevels = 4925
    );

    val tier: FrogTraitTier get() = FrogTraitTier.forLevel(unlockLevels)
}

enum class FrogTexture(val label: String, val subtitle: String, val unlockLevels: Int = 0) {
    SMOOTH("Smooth", "Soft satin pond skin", 0),
    GLOSSY("Dewy Gloss", "Wet glossy droplets", 0),
    PEBBLED("Pebbled", "River stone dimples", 200),
    BUMPY("Bumpy Toad", "3D warts & knobby ridges", 450),
    FUZZY("Mossy Plush", "Soft fuzzy pond tufts", 825),
    SCALY("Pond Scales", "Overlapping dragon scales", 1300),
    CERAMIC_GLAZE("Porcelain", "Crisp painted studio glaze", 1950),
    SHIMMER("Stardust", "Twinkling magic sheen", 3000),
    HOLOGRAPHIC("Holo Prism", "Shifting rainbow foil sheen", 3550),
    CRYSTAL("Crystal", "Prismatic glass facets", 3925),
    BIOLUMINESCENT("Firefly Glow", "Luminous neon speckles", 4775),
    NEBULA_AURA("Cosmic Mist", "Swirling nebula & stardust", 5000);

    val tier: FrogTraitTier get() = FrogTraitTier.forLevel(unlockLevels)
}

enum class FrogPattern(val label: String, val subtitle: String, val unlockLevels: Int = 0) {
    NONE("Solid", "Clean classic skin", 0),
    FRECKLES("Freckles", "Cute cheek dots", 0),
    SPOTS("Polka Spots", "Dart-frog speckles", 60),
    STRIPES("Pond Stripes", "Playful tiger bands", 250),
    COW_PATCHES("Lily Patches", "Dappled pond camo", 550),
    DIAMONDS("Diamonds", "Tropical patches", 925),
    HEART_BELLY("Heart Belly", "Sweet belly emblem", 1250),
    CHEVRON_BACK("Chevrons", "Layered jungle V-stripes", 1750),
    MASK_BANDIT("Eye Mask", "Sleek rainforest mask", 2675),
    DART_SADDLE("Dart Marble", "Bold poison-dart blotches", 3450),
    AURORA_RIBBONS("Aurora Waves", "Flowing northern-lights ribbons", 3850),
    STAR_GALAXY("Starry Sky", "Twinkling moon & stars", 4475),
    SACRED_RUNES("Mystic Runes", "Pulsing astral sigils", 4850);

    val tier: FrogTraitTier get() = FrogTraitTier.forLevel(unlockLevels)
}

enum class FrogCustomizationTab(val label: String) {
    HEAD("Head"),
    EYES("Eyes"),
    MOUTH("Mouth"),
    BODY("Body"),
    LEGS("Legs"),
    COLOR("Colour"),
    TEXTURE("Texture"),
    PATTERN("Pattern")
}

data class FrogTraitUnlockEvent(
    val tab: FrogCustomizationTab,
    val tabLabel: String,
    val traitName: String,
    val subtitle: String,
    val requiredLevels: Int,
    val tier: FrogTraitTier,
    val applyTo: (FrogAppearance) -> FrogAppearance
)

object FrogAppearanceUnlocks {

    const val MAX_TRAIT_UNLOCK_LEVEL = 5000

    val totalTraitCount: Int =
        FrogHeadStyle.entries.size +
            FrogEyeStyle.entries.size +
            FrogMouthStyle.entries.size +
            FrogBodyStyle.entries.size +
            FrogLegStyle.entries.size +
            FrogColorPalette.entries.size +
            FrogTexture.entries.size +
            FrogPattern.entries.size

    fun isHeadUnlocked(style: FrogHeadStyle, levelsCompleted: Int, preserved: FrogAppearance? = null): Boolean =
        levelsCompleted >= style.unlockLevels || preserved?.head == style

    fun isEyeUnlocked(style: FrogEyeStyle, levelsCompleted: Int, preserved: FrogAppearance? = null): Boolean =
        levelsCompleted >= style.unlockLevels || preserved?.eyes == style

    fun isMouthUnlocked(style: FrogMouthStyle, levelsCompleted: Int, preserved: FrogAppearance? = null): Boolean =
        levelsCompleted >= style.unlockLevels || preserved?.mouth == style

    fun isBodyUnlocked(style: FrogBodyStyle, levelsCompleted: Int, preserved: FrogAppearance? = null): Boolean =
        levelsCompleted >= style.unlockLevels || preserved?.body == style

    fun isLegUnlocked(style: FrogLegStyle, levelsCompleted: Int, preserved: FrogAppearance? = null): Boolean =
        levelsCompleted >= style.unlockLevels || preserved?.legs == style

    fun isColorUnlocked(palette: FrogColorPalette, levelsCompleted: Int, preserved: FrogAppearance? = null): Boolean =
        levelsCompleted >= palette.unlockLevels || preserved?.color == palette

    fun isTextureUnlocked(texture: FrogTexture, levelsCompleted: Int, preserved: FrogAppearance? = null): Boolean =
        levelsCompleted >= texture.unlockLevels || preserved?.texture == texture

    fun isPatternUnlocked(pattern: FrogPattern, levelsCompleted: Int, preserved: FrogAppearance? = null): Boolean =
        levelsCompleted >= pattern.unlockLevels || preserved?.pattern == pattern

    fun requiredLevelsForAppearance(appearance: FrogAppearance): Int = maxOf(
        appearance.head.unlockLevels,
        appearance.eyes.unlockLevels,
        appearance.mouth.unlockLevels,
        appearance.body.unlockLevels,
        appearance.legs.unlockLevels,
        appearance.color.unlockLevels,
        appearance.texture.unlockLevels,
        appearance.pattern.unlockLevels
    )

    fun isAppearanceUnlocked(
        appearance: FrogAppearance,
        levelsCompleted: Int,
        preserved: FrogAppearance? = null
    ): Boolean =
        isHeadUnlocked(appearance.head, levelsCompleted, preserved) &&
            isEyeUnlocked(appearance.eyes, levelsCompleted, preserved) &&
            isMouthUnlocked(appearance.mouth, levelsCompleted, preserved) &&
            isBodyUnlocked(appearance.body, levelsCompleted, preserved) &&
            isLegUnlocked(appearance.legs, levelsCompleted, preserved) &&
            isColorUnlocked(appearance.color, levelsCompleted, preserved) &&
            isTextureUnlocked(appearance.texture, levelsCompleted, preserved) &&
            isPatternUnlocked(appearance.pattern, levelsCompleted, preserved)

    fun unlockedTraitCount(levelsCompleted: Int): Int =
        FrogHeadStyle.entries.count { levelsCompleted >= it.unlockLevels } +
            FrogEyeStyle.entries.count { levelsCompleted >= it.unlockLevels } +
            FrogMouthStyle.entries.count { levelsCompleted >= it.unlockLevels } +
            FrogBodyStyle.entries.count { levelsCompleted >= it.unlockLevels } +
            FrogLegStyle.entries.count { levelsCompleted >= it.unlockLevels } +
            FrogColorPalette.entries.count { levelsCompleted >= it.unlockLevels } +
            FrogTexture.entries.count { levelsCompleted >= it.unlockLevels } +
            FrogPattern.entries.count { levelsCompleted >= it.unlockLevels }

    /**
     * Returns any frog appearance traits newly unlocked strictly at [newLevelsCompleted].
     */
    fun newlyUnlockedAtLevel(newLevelsCompleted: Int): List<FrogTraitUnlockEvent> {
        if (newLevelsCompleted <= 0) return emptyList()
        val events = mutableListOf<FrogTraitUnlockEvent>()
        FrogHeadStyle.entries.filter { it.unlockLevels == newLevelsCompleted }.forEach { style ->
            events += FrogTraitUnlockEvent(
                tab = FrogCustomizationTab.HEAD,
                tabLabel = FrogCustomizationTab.HEAD.label,
                traitName = style.label,
                subtitle = style.subtitle,
                requiredLevels = style.unlockLevels,
                tier = style.tier,
                applyTo = { it.copy(head = style) }
            )
        }
        FrogEyeStyle.entries.filter { it.unlockLevels == newLevelsCompleted }.forEach { style ->
            events += FrogTraitUnlockEvent(
                tab = FrogCustomizationTab.EYES,
                tabLabel = FrogCustomizationTab.EYES.label,
                traitName = style.label,
                subtitle = style.subtitle,
                requiredLevels = style.unlockLevels,
                tier = style.tier,
                applyTo = { it.copy(eyes = style) }
            )
        }
        FrogMouthStyle.entries.filter { it.unlockLevels == newLevelsCompleted }.forEach { style ->
            events += FrogTraitUnlockEvent(
                tab = FrogCustomizationTab.MOUTH,
                tabLabel = FrogCustomizationTab.MOUTH.label,
                traitName = style.label,
                subtitle = style.subtitle,
                requiredLevels = style.unlockLevels,
                tier = style.tier,
                applyTo = { it.copy(mouth = style) }
            )
        }
        FrogBodyStyle.entries.filter { it.unlockLevels == newLevelsCompleted }.forEach { style ->
            events += FrogTraitUnlockEvent(
                tab = FrogCustomizationTab.BODY,
                tabLabel = FrogCustomizationTab.BODY.label,
                traitName = style.label,
                subtitle = style.subtitle,
                requiredLevels = style.unlockLevels,
                tier = style.tier,
                applyTo = { it.copy(body = style) }
            )
        }
        FrogLegStyle.entries.filter { it.unlockLevels == newLevelsCompleted }.forEach { style ->
            events += FrogTraitUnlockEvent(
                tab = FrogCustomizationTab.LEGS,
                tabLabel = FrogCustomizationTab.LEGS.label,
                traitName = style.label,
                subtitle = style.subtitle,
                requiredLevels = style.unlockLevels,
                tier = style.tier,
                applyTo = { it.copy(legs = style) }
            )
        }
        FrogColorPalette.entries.filter { it.unlockLevels == newLevelsCompleted }.forEach { palette ->
            events += FrogTraitUnlockEvent(
                tab = FrogCustomizationTab.COLOR,
                tabLabel = FrogCustomizationTab.COLOR.label,
                traitName = palette.label,
                subtitle = "Vibrant new frog colour palette!",
                requiredLevels = palette.unlockLevels,
                tier = palette.tier,
                applyTo = { it.copy(color = palette) }
            )
        }
        FrogTexture.entries.filter { it.unlockLevels == newLevelsCompleted }.forEach { tex ->
            events += FrogTraitUnlockEvent(
                tab = FrogCustomizationTab.TEXTURE,
                tabLabel = FrogCustomizationTab.TEXTURE.label,
                traitName = tex.label,
                subtitle = tex.subtitle,
                requiredLevels = tex.unlockLevels,
                tier = tex.tier,
                applyTo = { it.copy(texture = tex) }
            )
        }
        FrogPattern.entries.filter { it.unlockLevels == newLevelsCompleted }.forEach { pat ->
            events += FrogTraitUnlockEvent(
                tab = FrogCustomizationTab.PATTERN,
                tabLabel = FrogCustomizationTab.PATTERN.label,
                traitName = pat.label,
                subtitle = pat.subtitle,
                requiredLevels = pat.unlockLevels,
                tier = pat.tier,
                applyTo = { it.copy(pattern = pat) }
            )
        }
        return events
    }

    fun randomUnlocked(
        levelsCompleted: Int,
        preserved: FrogAppearance? = null,
        rng: Random = Random.Default
    ): FrogAppearance {
        val heads = FrogHeadStyle.entries.filter { isHeadUnlocked(it, levelsCompleted, preserved) }
        val eyes = FrogEyeStyle.entries.filter { isEyeUnlocked(it, levelsCompleted, preserved) }
        val mouths = FrogMouthStyle.entries.filter { isMouthUnlocked(it, levelsCompleted, preserved) }
        val bodies = FrogBodyStyle.entries.filter { isBodyUnlocked(it, levelsCompleted, preserved) }
        val legs = FrogLegStyle.entries.filter { isLegUnlocked(it, levelsCompleted, preserved) }
        val colors = FrogColorPalette.entries.filter { isColorUnlocked(it, levelsCompleted, preserved) }
        val textures = FrogTexture.entries.filter { isTextureUnlocked(it, levelsCompleted, preserved) }
        val patterns = FrogPattern.entries.filter { isPatternUnlocked(it, levelsCompleted, preserved) }
        return FrogAppearance(
            head = heads[rng.nextInt(heads.size)],
            body = bodies[rng.nextInt(bodies.size)],
            legs = legs[rng.nextInt(legs.size)],
            color = colors[rng.nextInt(colors.size)],
            texture = textures[rng.nextInt(textures.size)],
            pattern = patterns[rng.nextInt(patterns.size)],
            eyes = eyes[rng.nextInt(eyes.size)],
            mouth = mouths[rng.nextInt(mouths.size)]
        )
    }
}

data class FrogAppearance(
    val head: FrogHeadStyle = FrogHeadStyle.CLASSIC_DOME,
    val body: FrogBodyStyle = FrogBodyStyle.PLUMP_PEAR,
    val legs: FrogLegStyle = FrogLegStyle.CLASSIC_WEBBED,
    val color: FrogColorPalette = FrogColorPalette.EMERALD,
    val texture: FrogTexture = FrogTexture.GLOSSY,
    val pattern: FrogPattern = FrogPattern.NONE,
    val eyes: FrogEyeStyle = FrogEyeStyle.BRIGHT_POND,
    val mouth: FrogMouthStyle = FrogMouthStyle.HAPPY_SMILE
) {
    fun toKey(): String =
        "$PREFIX|head=${head.name}|body=${body.name}|legs=${legs.name}|color=${color.name}|tex=${texture.name}|pat=${pattern.name}|eyes=${eyes.name}|mouth=${mouth.name}"

    fun shortDescription(): String = "${head.label} • ${color.label}"

    fun detailedSummary(): String = "${head.label} • ${color.label} • ${texture.label}"

    fun withRareSkin(skinId: String?): FrogAppearance {
        val skin = com.example.domain.gamification.PondCollectibleCatalog.skinById(skinId)
        return skin?.applyTo(this) ?: this
    }

    /** Highest rarity tier among all 8 equipped anatomical parts, driving progressive aura/sparkle FX. */
    fun highestTraitTier(): FrogTraitTier = listOf(
        head.tier,
        eyes.tier,
        mouth.tier,
        body.tier,
        legs.tier,
        color.tier,
        texture.tier,
        pattern.tier
    ).maxBy { it.ordinal }

    /** Counts how many Epic+ traits are active so stacking multiple high-level parts amplifies magic sparkles. */
    fun highTierTraitCount(): Int = listOf(
        head.tier,
        eyes.tier,
        mouth.tier,
        body.tier,
        legs.tier,
        color.tier,
        texture.tier,
        pattern.tier
    ).count { it.ordinal >= FrogTraitTier.EPIC.ordinal }

    companion object {
        private const val PREFIX = "frog:v1"

        /**
         * Curated 4 Level-0 starter frogs built strictly from starter traits.
         * Shown on initial frog creation so new players start with friendly pond classics
         * and unlock wilder species as they level up!
         */
        val initialStarterPresets: List<Pair<String, FrogAppearance>> = listOf(
            "Pond Hopper" to FrogAppearance(
                head = FrogHeadStyle.CLASSIC_DOME,
                body = FrogBodyStyle.PLUMP_PEAR,
                legs = FrogLegStyle.CLASSIC_WEBBED,
                color = FrogColorPalette.EMERALD,
                texture = FrogTexture.GLOSSY,
                pattern = FrogPattern.NONE,
                eyes = FrogEyeStyle.BRIGHT_POND,
                mouth = FrogMouthStyle.HAPPY_SMILE
            ),
            "Leaf Jumper" to FrogAppearance(
                head = FrogHeadStyle.CLASSIC_DOME,
                body = FrogBodyStyle.SLEEK_ATHLETIC,
                legs = FrogLegStyle.CLASSIC_WEBBED,
                color = FrogColorPalette.LIME_TREE,
                texture = FrogTexture.GLOSSY,
                pattern = FrogPattern.FRECKLES,
                eyes = FrogEyeStyle.BRIGHT_POND,
                mouth = FrogMouthStyle.HAPPY_SMILE
            ),
            "Rain Pebble" to FrogAppearance(
                head = FrogHeadStyle.ROUND_RAIN,
                body = FrogBodyStyle.ROUND_CHUBBY,
                legs = FrogLegStyle.CHUBBY_STUBBY,
                color = FrogColorPalette.SANDY_PEACH,
                texture = FrogTexture.SMOOTH,
                pattern = FrogPattern.FRECKLES,
                eyes = FrogEyeStyle.BUTTON_PEBBLE,
                mouth = FrogMouthStyle.GRUMPY_POUT
            ),
            "Chill Moss" to FrogAppearance(
                head = FrogHeadStyle.SLEEPY_CHILL,
                body = FrogBodyStyle.PLUMP_PEAR,
                legs = FrogLegStyle.CHUBBY_STUBBY,
                color = FrogColorPalette.MOSS_FOREST,
                texture = FrogTexture.SMOOTH,
                pattern = FrogPattern.NONE,
                eyes = FrogEyeStyle.SLEEPY_ZEN,
                mouth = FrogMouthStyle.WHISTLE_O
            )
        )

        val starterPresets: List<Pair<String, FrogAppearance>> = listOf(
            "Tree Frog" to FrogAppearance(
                head = FrogHeadStyle.BIG_EYED_TREE,
                body = FrogBodyStyle.SLEEK_ATHLETIC,
                legs = FrogLegStyle.TREE_SUCKER,
                color = FrogColorPalette.LIME_TREE,
                texture = FrogTexture.GLOSSY,
                pattern = FrogPattern.NONE,
                eyes = FrogEyeStyle.RED_EYED_TREE,
                mouth = FrogMouthStyle.HAPPY_SMILE
            ),
            "Blue Dart" to FrogAppearance(
                head = FrogHeadStyle.CHEEKY_DART,
                body = FrogBodyStyle.LONG_DART,
                legs = FrogLegStyle.SPRINGY_LONG,
                color = FrogColorPalette.CERULEAN,
                texture = FrogTexture.GLOSSY,
                pattern = FrogPattern.DART_SADDLE,
                eyes = FrogEyeStyle.BRIGHT_POND,
                mouth = FrogMouthStyle.CHEEKY_BLEP
            ),
            "Bumpy Toad" to FrogAppearance(
                head = FrogHeadStyle.CROWNED_TOAD,
                body = FrogBodyStyle.WIDE_BULLFROG,
                legs = FrogLegStyle.CLASSIC_WEBBED,
                color = FrogColorPalette.EMERALD,
                texture = FrogTexture.BUMPY,
                pattern = FrogPattern.DIAMONDS,
                eyes = FrogEyeStyle.GOLDEN_CAT,
                mouth = FrogMouthStyle.WIDE_PACMAN
            ),
            "Berry Frog" to FrogAppearance(
                head = FrogHeadStyle.CHEEKY_DART,
                body = FrogBodyStyle.PLUMP_PEAR,
                legs = FrogLegStyle.TREE_SUCKER,
                color = FrogColorPalette.STRAWBERRY,
                texture = FrogTexture.GLOSSY,
                pattern = FrogPattern.FRECKLES,
                eyes = FrogEyeStyle.HEART_SHINE,
                mouth = FrogMouthStyle.CAT_SMILE
            ),
            "Golden Toad" to FrogAppearance(
                head = FrogHeadStyle.CLASSIC_DOME,
                body = FrogBodyStyle.ROYAL_PUFF,
                legs = FrogLegStyle.ROYAL_BOOTED,
                color = FrogColorPalette.SUNBURST,
                texture = FrogTexture.SHIMMER,
                pattern = FrogPattern.HEART_BELLY,
                eyes = FrogEyeStyle.STARRY_SPARKLE,
                mouth = FrogMouthStyle.HAPPY_SMILE
            ),
            "Glass Frog" to FrogAppearance(
                head = FrogHeadStyle.BIG_EYED_TREE,
                body = FrogBodyStyle.TINY_TADPOLE,
                legs = FrogLegStyle.FINNED_SWIMMER,
                color = FrogColorPalette.MINT_GLASS,
                texture = FrogTexture.CRYSTAL,
                pattern = FrogPattern.SPOTS,
                eyes = FrogEyeStyle.HYPNO_SWIRL,
                mouth = FrogMouthStyle.WHISTLE_O
            ),
            "Horned Frog" to FrogAppearance(
                head = FrogHeadStyle.HORNED_PACMAN,
                body = FrogBodyStyle.ROUND_CHUBBY,
                legs = FrogLegStyle.CHUBBY_STUBBY,
                color = FrogColorPalette.TANGERINE,
                texture = FrogTexture.SCALY,
                pattern = FrogPattern.CHEVRON_BACK,
                eyes = FrogEyeStyle.GOLDEN_CAT,
                mouth = FrogMouthStyle.TOOTHY_GRIN
            ),
            "Rain Frog" to FrogAppearance(
                head = FrogHeadStyle.ROUND_RAIN,
                body = FrogBodyStyle.ROUND_CHUBBY,
                legs = FrogLegStyle.CHUBBY_STUBBY,
                color = FrogColorPalette.SANDY_PEACH,
                texture = FrogTexture.FUZZY,
                pattern = FrogPattern.FRECKLES,
                eyes = FrogEyeStyle.BUTTON_PEBBLE,
                mouth = FrogMouthStyle.GRUMPY_POUT
            ),
            "Mossy Frog" to FrogAppearance(
                head = FrogHeadStyle.MOSSY_CREST,
                body = FrogBodyStyle.MOSSY_HUNCH,
                legs = FrogLegStyle.MOSSY_FRINGED,
                color = FrogColorPalette.MOSS_FOREST,
                texture = FrogTexture.BUMPY,
                pattern = FrogPattern.COW_PATCHES,
                eyes = FrogEyeStyle.GOLDEN_CAT,
                mouth = FrogMouthStyle.HAPPY_SMILE
            ),
            "Water Sprite" to FrogAppearance(
                head = FrogHeadStyle.AXOLOTL_GILL,
                body = FrogBodyStyle.TINY_TADPOLE,
                legs = FrogLegStyle.FINNED_SWIMMER,
                color = FrogColorPalette.SAKURA,
                texture = FrogTexture.BIOLUMINESCENT,
                pattern = FrogPattern.FRECKLES,
                eyes = FrogEyeStyle.STARRY_SPARKLE,
                mouth = FrogMouthStyle.CAT_SMILE
            ),
            "Glider Frog" to FrogAppearance(
                head = FrogHeadStyle.LONG_SNOUT,
                body = FrogBodyStyle.LONG_DART,
                legs = FrogLegStyle.GLIDING_PARACHUTE,
                color = FrogColorPalette.POISON_GOLD,
                texture = FrogTexture.CERAMIC_GLAZE,
                pattern = FrogPattern.MASK_BANDIT,
                eyes = FrogEyeStyle.RED_EYED_TREE,
                mouth = FrogMouthStyle.OPEN_CROAK
            ),
            "Cosmic Frog" to FrogAppearance(
                head = FrogHeadStyle.BIG_EYED_TREE,
                body = FrogBodyStyle.BUBBLE_SAC,
                legs = FrogLegStyle.SPRINGY_LONG,
                color = FrogColorPalette.OBSIDIAN_STAR,
                texture = FrogTexture.BIOLUMINESCENT,
                pattern = FrogPattern.STAR_GALAXY,
                eyes = FrogEyeStyle.STARRY_SPARKLE,
                mouth = FrogMouthStyle.OPEN_CROAK
            ),
            "Lotus Spirit" to FrogAppearance(
                head = FrogHeadStyle.LOTUS_BLOOM,
                body = FrogBodyStyle.CRYSTAL_SHELL,
                legs = FrogLegStyle.CLOUD_BOUNCE,
                color = FrogColorPalette.SAKURA_GOLD,
                texture = FrogTexture.SHIMMER,
                pattern = FrogPattern.HEART_BELLY,
                eyes = FrogEyeStyle.HEART_SHINE,
                mouth = FrogMouthStyle.BUBBLE_BLOW
            ),
            "Pond Dragon" to FrogAppearance(
                head = FrogHeadStyle.DRAGON_CREST,
                body = FrogBodyStyle.CRYSTAL_SHELL,
                legs = FrogLegStyle.ROYAL_BOOTED,
                color = FrogColorPalette.SOLAR_PHOENIX,
                texture = FrogTexture.SCALY,
                pattern = FrogPattern.SACRED_RUNES,
                eyes = FrogEyeStyle.SOLAR_FLARE,
                mouth = FrogMouthStyle.DRAGON_PUFF
            ),
            "Aurora Mystic" to FrogAppearance(
                head = FrogHeadStyle.AXOLOTL_GILL,
                body = FrogBodyStyle.ASTRAL_CLOAK,
                legs = FrogLegStyle.STARLIGHT_STEP,
                color = FrogColorPalette.AURORA_NEON,
                texture = FrogTexture.HOLOGRAPHIC,
                pattern = FrogPattern.AURORA_RIBBONS,
                eyes = FrogEyeStyle.PRISM_GEM,
                mouth = FrogMouthStyle.SPARKLE_SMILE
            ),
            "Star Sovereign" to FrogAppearance(
                head = FrogHeadStyle.CELESTIAL_HALO,
                body = FrogBodyStyle.ASTRAL_CLOAK,
                legs = FrogLegStyle.STARLIGHT_STEP,
                color = FrogColorPalette.OBSIDIAN_STAR,
                texture = FrogTexture.NEBULA_AURA,
                pattern = FrogPattern.SACRED_RUNES,
                eyes = FrogEyeStyle.GALAXY_VORTEX,
                mouth = FrogMouthStyle.SPARKLE_SMILE
            )
        )

        /**
         * All presets sorted by unlock requirement: the 4 classic starter frogs first,
         * followed by the 12 exotic species presets from easiest to hardest.
         */
        val allPresetsByProgression: List<Pair<String, FrogAppearance>> =
            initialStarterPresets + starterPresets.sortedBy {
                FrogAppearanceUnlocks.requiredLevelsForAppearance(it.second)
            }

        fun random(rng: Random = Random.Default): FrogAppearance = FrogAppearance(
            head = FrogHeadStyle.entries[rng.nextInt(FrogHeadStyle.entries.size)],
            body = FrogBodyStyle.entries[rng.nextInt(FrogBodyStyle.entries.size)],
            legs = FrogLegStyle.entries[rng.nextInt(FrogLegStyle.entries.size)],
            color = FrogColorPalette.entries[rng.nextInt(FrogColorPalette.entries.size)],
            texture = FrogTexture.entries[rng.nextInt(FrogTexture.entries.size)],
            pattern = FrogPattern.entries[rng.nextInt(FrogPattern.entries.size)],
            eyes = FrogEyeStyle.entries[rng.nextInt(FrogEyeStyle.entries.size)],
            mouth = FrogMouthStyle.entries[rng.nextInt(FrogMouthStyle.entries.size)]
        )

        private fun defaultEyesForHead(head: FrogHeadStyle): FrogEyeStyle = when (head) {
            FrogHeadStyle.SLEEPY_CHILL -> FrogEyeStyle.SLEEPY_ZEN
            FrogHeadStyle.ROUND_RAIN -> FrogEyeStyle.BUTTON_PEBBLE
            else -> FrogEyeStyle.BRIGHT_POND
        }

        private fun defaultMouthForHead(head: FrogHeadStyle): FrogMouthStyle = when (head) {
            FrogHeadStyle.ROUND_RAIN -> FrogMouthStyle.GRUMPY_POUT
            FrogHeadStyle.HORNED_PACMAN -> FrogMouthStyle.WIDE_PACMAN
            FrogHeadStyle.CHEEKY_DART -> FrogMouthStyle.CHEEKY_BLEP
            else -> FrogMouthStyle.HAPPY_SMILE
        }

        fun fromKey(key: String?): FrogAppearance {
            if (key.isNullOrBlank()) return initialStarterPresets.first().second
            if (key.startsWith("$PREFIX|")) {
                val parts = key.split("|").drop(1).associate { token ->
                    val idx = token.indexOf('=')
                    if (idx > 0) token.substring(0, idx) to token.substring(idx + 1) else "" to ""
                }
                val head = parts["head"]?.let { runCatching { FrogHeadStyle.valueOf(it) }.getOrNull() }
                    ?: FrogHeadStyle.CLASSIC_DOME
                return FrogAppearance(
                    head = head,
                    body = parts["body"]?.let { runCatching { FrogBodyStyle.valueOf(it) }.getOrNull() }
                        ?: FrogBodyStyle.PLUMP_PEAR,
                    legs = parts["legs"]?.let { runCatching { FrogLegStyle.valueOf(it) }.getOrNull() }
                        ?: FrogLegStyle.CLASSIC_WEBBED,
                    color = parts["color"]?.let { runCatching { FrogColorPalette.valueOf(it) }.getOrNull() }
                        ?: FrogColorPalette.EMERALD,
                    texture = parts["tex"]?.let { runCatching { FrogTexture.valueOf(it) }.getOrNull() }
                        ?: FrogTexture.GLOSSY,
                    pattern = parts["pat"]?.let { runCatching { FrogPattern.valueOf(it) }.getOrNull() }
                        ?: FrogPattern.SPOTS,
                    eyes = parts["eyes"]?.let { runCatching { FrogEyeStyle.valueOf(it) }.getOrNull() }
                        ?: defaultEyesForHead(head),
                    mouth = parts["mouth"]?.let { runCatching { FrogMouthStyle.valueOf(it) }.getOrNull() }
                        ?: defaultMouthForHead(head)
                )
            }

            // Graceful legacy key mapping for existing profiles
            return when (key) {
                "tree_frog", "fox" -> starterPresets[0].second
                "dart_frog", "owl" -> starterPresets[1].second
                "crown_frog", "panda", "golden_frog", "bee" -> starterPresets[4].second
                "bullfrog", "dino" -> starterPresets[2].second
                "strawberry_frog", "octopus" -> starterPresets[3].second
                "glass_frog", "penguin" -> starterPresets[5].second
                "pacman_frog", "robot" -> starterPresets[6].second
                "rain_frog", "cat" -> starterPresets[7].second
                "ninja_frog", "rocket" -> FrogAppearance(
                    head = FrogHeadStyle.SLEEPY_CHILL,
                    body = FrogBodyStyle.SLEEK_ATHLETIC,
                    legs = FrogLegStyle.SPRINGY_LONG,
                    color = FrogColorPalette.MIDNIGHT_TEAL,
                    texture = FrogTexture.SMOOTH,
                    pattern = FrogPattern.MASK_BANDIT,
                    eyes = FrogEyeStyle.SLEEPY_ZEN,
                    mouth = FrogMouthStyle.HAPPY_SMILE
                )
                else -> initialStarterPresets.first().second
            }
        }
    }
}
