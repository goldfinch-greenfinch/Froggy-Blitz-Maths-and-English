package com.example.domain.frog

import kotlin.random.Random

enum class FrogHeadStyle(val label: String, val subtitle: String) {
    CLASSIC_DOME("Classic Pond", "Bright round eyes"),
    BIG_EYED_TREE("Starry Tree", "Big glossy eyes"),
    HORNED_PACMAN("Horned Frog", "Cute brow horns"),
    SLEEPY_CHILL("Chill Zen", "Relaxed happy eyes"),
    ROUND_RAIN("Rain Pebble", "Button eyes & pout"),
    CHEEKY_DART("Cheeky Bleps", "Rosy cheeks & blep")
}

enum class FrogBodyStyle(val label: String, val subtitle: String) {
    PLUMP_PEAR("Classic Plump", "Friendly pear belly"),
    ROUND_CHUBBY("Chubby Orb", "Super round pebble"),
    SLEEK_ATHLETIC("Nimble Tree", "Agile jumper torso"),
    WIDE_BULLFROG("Mighty Bull", "Wide proud chest"),
    TINY_TADPOLE("Tadpole Tail", "Cute curled pond tail"),
    ROYAL_PUFF("Puffy Chest", "Soft heart belly")
}

enum class FrogLegStyle(val label: String, val subtitle: String) {
    CLASSIC_WEBBED("Webbed Hop", "Classic 3-toe pads"),
    TREE_SUCKER("Sticky Pads", "Bright round suckers"),
    CHUBBY_STUBBY("Stubby Paws", "Tiny tucked toes"),
    SPRINGY_LONG("High Jumper", "Long springy knees"),
    FINNED_SWIMMER("Pond Flippers", "Wide aqua paddles"),
    ROYAL_BOOTED("Tufted Toes", "Curled golden tips")
}

enum class FrogColorPalette(
    val label: String,
    val skinHex: Long,
    val skinDarkHex: Long,
    val bellyHex: Long,
    val cheekHex: Long,
    val eyeIrisHex: Long,
    val badgeBgHex: Long,
    val patternHex: Long
) {
    EMERALD(
        label = "Lily Green",
        skinHex = 0xFF2EB866,
        skinDarkHex = 0xFF197A40,
        bellyHex = 0xFFD9F9C6,
        cheekHex = 0xFFFF9898,
        eyeIrisHex = 0xFFFFF8D6,
        badgeBgHex = 0xFFDFF7E2,
        patternHex = 0xFF156E38
    ),
    CERULEAN(
        label = "Blue Dart",
        skinHex = 0xFF2C7BE5,
        skinDarkHex = 0xFF15499C,
        bellyHex = 0xFFC7E4FF,
        cheekHex = 0xFFFF9EC5,
        eyeIrisHex = 0xFFFFF5CC,
        badgeBgHex = 0xFFD9EEFF,
        patternHex = 0xFF10326E
    ),
    STRAWBERRY(
        label = "Berry Red",
        skinHex = 0xFFE6485A,
        skinDarkHex = 0xFFA61F31,
        bellyHex = 0xFFFFCBD3,
        cheekHex = 0xFFFFD166,
        eyeIrisHex = 0xFFFFFFFF,
        badgeBgHex = 0xFFFFE3E7,
        patternHex = 0xFF7D1422
    ),
    SUNBURST(
        label = "Golden Toad",
        skinHex = 0xFFF5A623,
        skinDarkHex = 0xFFB86C04,
        bellyHex = 0xFFFFF1B8,
        cheekHex = 0xFFFF7B54,
        eyeIrisHex = 0xFFFFFCE6,
        badgeBgHex = 0xFFFFF3C7,
        patternHex = 0xFFA35400
    ),
    MINT_GLASS(
        label = "Aqua Glass",
        skinHex = 0xFF20C2A5,
        skinDarkHex = 0xFF0E7D6A,
        bellyHex = 0xFFC4FFF0,
        cheekHex = 0xFFFF9EB8,
        eyeIrisHex = 0xFFE8FFF9,
        badgeBgHex = 0xFFD7FAF2,
        patternHex = 0xFF0A6656
    ),
    BERRY_PLUM(
        label = "Galaxy Plum",
        skinHex = 0xFF8B63F6,
        skinDarkHex = 0xFF532EB8,
        bellyHex = 0xFFE6DCFF,
        cheekHex = 0xFFFF94CC,
        eyeIrisHex = 0xFFFFF0A6,
        badgeBgHex = 0xFFEDE6FF,
        patternHex = 0xFF3E1C96
    ),
    TANGERINE(
        label = "Sunset Hop",
        skinHex = 0xFFF27435,
        skinDarkHex = 0xFFB34410,
        bellyHex = 0xFFFFDFC2,
        cheekHex = 0xFFFFD166,
        eyeIrisHex = 0xFFFFFBEB,
        badgeBgHex = 0xFFFFE8D6,
        patternHex = 0xFF8C3108
    ),
    SAKURA(
        label = "Lotus Pink",
        skinHex = 0xFFF073A6,
        skinDarkHex = 0xFFB0386B,
        bellyHex = 0xFFFFDFEC,
        cheekHex = 0xFFFFB5C8,
        eyeIrisHex = 0xFFFFFFFF,
        badgeBgHex = 0xFFFFE3F0,
        patternHex = 0xFF942454
    ),
    SANDY_PEACH(
        label = "Desert Sand",
        skinHex = 0xFFD9945E,
        skinDarkHex = 0xFF965627,
        bellyHex = 0xFFFFECDB,
        cheekHex = 0xFFFF8A80,
        eyeIrisHex = 0xFFFFF9E6,
        badgeBgHex = 0xFFFFEBDC,
        patternHex = 0xFF7D431A
    ),
    MIDNIGHT_TEAL(
        label = "Pond Teal",
        skinHex = 0xFF158A7D,
        skinDarkHex = 0xFF09524A,
        bellyHex = 0xFFC2F5E8,
        cheekHex = 0xFFFF9E80,
        eyeIrisHex = 0xFFFFE57F,
        badgeBgHex = 0xFFD4F3EE,
        patternHex = 0xFF063D37
    )
}

enum class FrogTexture(val label: String, val subtitle: String) {
    SMOOTH("Smooth", "Soft satin pond skin"),
    GLOSSY("Dewy Gloss", "Wet glossy droplets"),
    BUMPY("Bumpy Toad", "3D warts & knobby ridges"),
    PEBBLED("Pebbled", "River stone dimples"),
    SCALY("Pond Scales", "Overlapping dragon scales"),
    FUZZY("Mossy Plush", "Soft fuzzy pond tufts"),
    SHIMMER("Stardust", "Twinkling magic sheen"),
    CRYSTAL("Crystal", "Prismatic glass facets")
}

enum class FrogPattern(val label: String, val subtitle: String) {
    NONE("Solid", "Clean classic skin"),
    SPOTS("Polka Spots", "Dart-frog speckles"),
    STRIPES("Pond Stripes", "Playful tiger bands"),
    FRECKLES("Freckles", "Cute cheek dots"),
    DIAMONDS("Diamonds", "Tropical patches"),
    HEART_BELLY("Heart Belly", "Sweet belly emblem")
}

enum class FrogCustomizationTab(val label: String) {
    HEAD("Head"),
    BODY("Body"),
    LEGS("Legs"),
    COLOR("Colour"),
    TEXTURE("Texture"),
    PATTERN("Pattern")
}

data class FrogAppearance(
    val head: FrogHeadStyle = FrogHeadStyle.CLASSIC_DOME,
    val body: FrogBodyStyle = FrogBodyStyle.PLUMP_PEAR,
    val legs: FrogLegStyle = FrogLegStyle.CLASSIC_WEBBED,
    val color: FrogColorPalette = FrogColorPalette.EMERALD,
    val texture: FrogTexture = FrogTexture.GLOSSY,
    val pattern: FrogPattern = FrogPattern.SPOTS
) {
    fun toKey(): String =
        "$PREFIX|head=${head.name}|body=${body.name}|legs=${legs.name}|color=${color.name}|tex=${texture.name}|pat=${pattern.name}"

    fun shortDescription(): String = "${color.label} • ${texture.label}"

    fun withRareSkin(skinId: String?): FrogAppearance {
        val skin = com.example.domain.gamification.PondCollectibleCatalog.skinById(skinId)
        return skin?.applyTo(this) ?: this
    }

    companion object {
        private const val PREFIX = "frog:v1"

        val starterPresets: List<Pair<String, FrogAppearance>> = listOf(
            "Tree Frog" to FrogAppearance(
                head = FrogHeadStyle.BIG_EYED_TREE,
                body = FrogBodyStyle.SLEEK_ATHLETIC,
                legs = FrogLegStyle.TREE_SUCKER,
                color = FrogColorPalette.EMERALD,
                texture = FrogTexture.GLOSSY,
                pattern = FrogPattern.NONE
            ),
            "Blue Dart" to FrogAppearance(
                head = FrogHeadStyle.CHEEKY_DART,
                body = FrogBodyStyle.SLEEK_ATHLETIC,
                legs = FrogLegStyle.SPRINGY_LONG,
                color = FrogColorPalette.CERULEAN,
                texture = FrogTexture.GLOSSY,
                pattern = FrogPattern.SPOTS
            ),
            "Bumpy Toad" to FrogAppearance(
                head = FrogHeadStyle.CLASSIC_DOME,
                body = FrogBodyStyle.WIDE_BULLFROG,
                legs = FrogLegStyle.CLASSIC_WEBBED,
                color = FrogColorPalette.EMERALD,
                texture = FrogTexture.BUMPY,
                pattern = FrogPattern.DIAMONDS
            ),
            "Berry Frog" to FrogAppearance(
                head = FrogHeadStyle.CHEEKY_DART,
                body = FrogBodyStyle.PLUMP_PEAR,
                legs = FrogLegStyle.TREE_SUCKER,
                color = FrogColorPalette.STRAWBERRY,
                texture = FrogTexture.GLOSSY,
                pattern = FrogPattern.FRECKLES
            ),
            "Golden Toad" to FrogAppearance(
                head = FrogHeadStyle.CLASSIC_DOME,
                body = FrogBodyStyle.ROYAL_PUFF,
                legs = FrogLegStyle.ROYAL_BOOTED,
                color = FrogColorPalette.SUNBURST,
                texture = FrogTexture.SHIMMER,
                pattern = FrogPattern.HEART_BELLY
            ),
            "Glass Frog" to FrogAppearance(
                head = FrogHeadStyle.BIG_EYED_TREE,
                body = FrogBodyStyle.TINY_TADPOLE,
                legs = FrogLegStyle.FINNED_SWIMMER,
                color = FrogColorPalette.MINT_GLASS,
                texture = FrogTexture.CRYSTAL,
                pattern = FrogPattern.SPOTS
            ),
            "Horned Frog" to FrogAppearance(
                head = FrogHeadStyle.HORNED_PACMAN,
                body = FrogBodyStyle.ROUND_CHUBBY,
                legs = FrogLegStyle.CHUBBY_STUBBY,
                color = FrogColorPalette.TANGERINE,
                texture = FrogTexture.SCALY,
                pattern = FrogPattern.STRIPES
            ),
            "Rain Frog" to FrogAppearance(
                head = FrogHeadStyle.ROUND_RAIN,
                body = FrogBodyStyle.ROUND_CHUBBY,
                legs = FrogLegStyle.CHUBBY_STUBBY,
                color = FrogColorPalette.SANDY_PEACH,
                texture = FrogTexture.FUZZY,
                pattern = FrogPattern.FRECKLES
            )
        )

        fun random(rng: Random = Random.Default): FrogAppearance = FrogAppearance(
            head = FrogHeadStyle.entries[rng.nextInt(FrogHeadStyle.entries.size)],
            body = FrogBodyStyle.entries[rng.nextInt(FrogBodyStyle.entries.size)],
            legs = FrogLegStyle.entries[rng.nextInt(FrogLegStyle.entries.size)],
            color = FrogColorPalette.entries[rng.nextInt(FrogColorPalette.entries.size)],
            texture = FrogTexture.entries[rng.nextInt(FrogTexture.entries.size)],
            pattern = FrogPattern.entries[rng.nextInt(FrogPattern.entries.size)]
        )

        fun fromKey(key: String?): FrogAppearance {
            if (key.isNullOrBlank()) return starterPresets.first().second
            if (key.startsWith("$PREFIX|")) {
                val parts = key.split("|").drop(1).associate { token ->
                    val idx = token.indexOf('=')
                    if (idx > 0) token.substring(0, idx) to token.substring(idx + 1) else "" to ""
                }
                return FrogAppearance(
                    head = parts["head"]?.let { runCatching { FrogHeadStyle.valueOf(it) }.getOrNull() }
                        ?: FrogHeadStyle.CLASSIC_DOME,
                    body = parts["body"]?.let { runCatching { FrogBodyStyle.valueOf(it) }.getOrNull() }
                        ?: FrogBodyStyle.PLUMP_PEAR,
                    legs = parts["legs"]?.let { runCatching { FrogLegStyle.valueOf(it) }.getOrNull() }
                        ?: FrogLegStyle.CLASSIC_WEBBED,
                    color = parts["color"]?.let { runCatching { FrogColorPalette.valueOf(it) }.getOrNull() }
                        ?: FrogColorPalette.EMERALD,
                    texture = parts["tex"]?.let { runCatching { FrogTexture.valueOf(it) }.getOrNull() }
                        ?: FrogTexture.GLOSSY,
                    pattern = parts["pat"]?.let { runCatching { FrogPattern.valueOf(it) }.getOrNull() }
                        ?: FrogPattern.SPOTS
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
                    pattern = FrogPattern.STRIPES
                )
                else -> starterPresets.first().second
            }
        }
    }
}
