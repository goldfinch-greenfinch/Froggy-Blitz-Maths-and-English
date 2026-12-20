package com.example.domain.gamification

import kotlin.random.Random

/**
 * How a collectible Amphibian Stamp is earned:
 * - [ENCOUNTER]: Discovered in pond encounters (Slot Machine, Treasure Chests, Lucky Lily Pads,
 *   Risk-or-Keep Frog Hop, Tadpole Wheel, Seasonal Surprises, Daily Pond Bonus, Frog Birthdays).
 * - [ACHIEVEMENT]: Deterministically awarded 1-to-1 by completing a Froggy Blitz Achievement
 *   balanced across the Level 1 – Level 5,000 journey.
 */
enum class StampSource(val label: String, val shortLabel: String) {
    ENCOUNTER("Pond Encounter", "Encounter"),
    ACHIEVEMENT("Achievement", "Achievement")
}

enum class StampRarity(
    val label: String,
    val badgeBgHex: Long,
    val badgeTextHex: Long,
    val borderHex: Long,
    val accentHex: Long,
    val duplicateBonusStars: Int,
    val baseWeight: Int,
    val boostedWeight: Int
) {
    COMMON(
        label = "Common",
        badgeBgHex = 0xFFD6F7E2,
        badgeTextHex = 0xFF0A5C34,
        borderHex = 0xFF56B87F,
        accentHex = 0xFF169859,
        duplicateBonusStars = 10,
        baseWeight = 40,
        boostedWeight = 18
    ),
    RARE(
        label = "Rare",
        badgeBgHex = 0xFFD6F3FA,
        badgeTextHex = 0xFF095169,
        borderHex = 0xFF2FA8CC,
        accentHex = 0xFF168AAD,
        duplicateBonusStars = 25,
        baseWeight = 32,
        boostedWeight = 32
    ),
    EPIC(
        label = "Epic",
        badgeBgHex = 0xFFECE7FF,
        badgeTextHex = 0xFF4B2FD4,
        borderHex = 0xFF8C6EFF,
        accentHex = 0xFF7B61FF,
        duplicateBonusStars = 50,
        baseWeight = 18,
        boostedWeight = 28
    ),
    MYTHIC(
        label = "Mythic",
        badgeBgHex = 0xFFFFF0C2,
        badgeTextHex = 0xFF8A4B00,
        borderHex = 0xFFFFB703,
        accentHex = 0xFFE86252,
        duplicateBonusStars = 100,
        baseWeight = 10,
        boostedWeight = 22
    )
}

/**
 * Distinct anatomical body plans across all three living amphibian orders
 * (Anura: frogs/toads, Caudata: salamanders/newts/axolotls/olms/sirens,
 * Gymnophiona: caecilians) so stamps have unmistakably unique silhouettes.
 */
enum class AmphibianBodyPlan {
    TREE_FROG,
    POND_FROG,
    CHUBBY_TOAD,
    GLIDING_FROG,
    SALAMANDER,
    CRESTED_NEWT,
    AXOLOTL,
    CAVE_OLM,
    GIANT_SALAMANDER,
    CAECILIAN,
    SIREN
}

enum class StampBackdrop {
    LILY_POND,
    RAINFOREST_LEAF,
    WOODLAND_MOSS,
    TROPICAL_MIST,
    DESERT_DUNES,
    CRYSTAL_STREAM,
    STARLIGHT_SKY,
    ROYAL_PALACE,
    BAMBOO_GROVE,
    VOLCANIC_BASALT,
    AUTUMN_CANOPY,
    AURORA_GLACIER,
    SUBTERRANEAN_CAVE,
    MOUNTAIN_RIVERBED,
    CYPRESS_BAYOU,
    EMERALD_SOIL_BURROW,
    SAKURA_KOI_POND,
    ASTRAL_LOTUS_THRONE
}

/**
 * Every single one of the 40 stamps has its own dedicated StampMarking entry
 * so no two stamps ever share identical patterns or visual motifs.
 */
enum class StampMarking {
    // Common (#01-#10)
    LATERAL_CREAM_STRIPE,      // #01 Green Tree Frog
    TEMPORAL_MASK_BARS,        // #02 Common Pond Frog
    BRONZE_TYMPANUM_SAC,       // #03 Giant Bullfrog
    FROST_ROBBER_MASK,         // #04 Frosty Wood Frog
    PAROTOID_COPPER_WARTS,     // #05 Garden Toad
    CROSS_BACK_BUBBLE,         // #06 Spring Peeper
    SMOOTH_NEWT_BELLY_SPOTS,   // #07 Smooth Pond Newt
    YELLOW_POLKA_ROWS,         // #08 Spotted Salamander
    SCARLET_JEWEL_EFT,         // #09 Red-Spotted Eft
    NATTERJACK_GOLD_STRIPE,    // #10 UK Natterjack Toad

    // Rare (#11-#20)
    RED_EYED_TIGER_FLANKS,     // #11 Red-Eyed Tree Frog
    SAPPHIRE_INK_BLOTCHES,     // #12 Blue Poison Dart Frog
    TRANSLUCENT_GLASS_HEART,   // #13 Crystal Glass Frog
    ROSE_FEATHER_GILLS,        // #14 Pink Mexican Axolotl
    DRAGON_SAWTOOTH_CREST,     // #15 Great Crested Newt
    PARACHUTE_GLIDE_WEBS,      // #16 Wallace's Flying Frog
    DEAD_LEAF_HORN_VEINS,      // #17 Malaysian Leaf Frog
    STRAWBERRY_BLUE_JEANS,     // #18 Blue-Jeans Dart Frog
    IVORY_ACCORDION_RINGS,     // #19 Ringed Caecilian
    MOLTEN_FIRE_FLAMES,        // #20 Fire Salamander

    // Epic (#21-#30)
    GRUMPY_SAND_DUMPLING,      // #21 Desert Rain Frog
    LICHEN_MOSS_TUBERCLES,     // #22 Vietnamese Mossy Frog
    COCOA_SADDLE_CROSS_EYE,    // #23 Amazon Milk Frog
    HARLEQUIN_NEON_SWIRLS,     // #24 Clown Harlequin Toad
    UV_FLUORESCENT_SKULL,      // #25 Fluorescent Pumpkin Toadlet
    PEARL_CAVE_CRYSTAL_GILLS,  // #26 Blind Cave Olm
    RIVER_STONE_FOLDS,         // #27 Japanese Giant Salamander
    GOLDEN_FLECK_SIREN,        // #28 Greater Aquatic Siren
    BURROW_SNOUT_PLUM,         // #29 Indian Purple Frog
    MIDNIGHT_STAR_FLECKS,      // #30 Starry Night Reed Frog

    // Mythic (#31-#40 — strictly escalating prestige levels 3..12)
    CLOUD_FOREST_GOLD_GLOW,    // #31 Monteverde Golden Toad
    KOI_CALICO_SAKURA,         // #32 Imperial Koi Salamander
    COSMIC_NEBULA_AXOLOTL,     // #33 Starlight Crystal Axolotl
    AURORA_PRISM_WINGS,        // #34 Aurora Prism Glass Frog
    IMPERIAL_JADE_DRAGON,      // #35 Celestial Jade Dragon Newt
    SOLAR_PHOENIX_PLUMES,      // #36 Solar Phoenix Salamander
    MOONSTONE_CRESCENT_SIGIL,  // #37 Moonstone Crystal Tree Frog
    OPALINE_COMET_CREST,       // #38 Opaline Comet Newt
    ECLIPSE_CORONA_RINGS,      // #39 Obsidian Eclipse Toad
    ASTRAL_EMPEROR_CROWN       // #40 Astral Lotus Emperor (Grand Level 5,000 Finale)
}

data class FrogStamp(
    val id: String,
    val number: Int,
    val name: String,
    val scientificName: String,
    val amphibianGroup: String,
    val bodyPlan: AmphibianBodyPlan,
    val rarity: StampRarity,
    val source: StampSource,
    val achievementId: String? = null,
    val habitat: String,
    val funFact: String,
    val bodyColorHex: Long,
    val accentColorHex: Long,
    val bellyColorHex: Long,
    val eyeColorHex: Long,
    val backdrop: StampBackdrop,
    val marking: StampMarking,
    val isRealSpecies: Boolean = true,
    /**
     * Prestige rank within the album: 0 for Common, 1 for Rare, 2 for Epic,
     * and strictly escalating 3..12 across Mythic #31..#40 so later stamps
     * become increasingly ornate, animated, and special.
     */
    val prestigeLevel: Int = 0,
    val postageDenomination: String = "5c"
)

object FrogStampCatalog {

    val all: List<FrogStamp> = listOf(
        // =========================================================================
        // COMMON (#01-#10) — 5 Achievement + 5 Encounter
        // =========================================================================
        FrogStamp(
            id = "stamp_green_tree",
            number = 1,
            name = "Green Tree Frog",
            scientificName = "Hyla cinerea",
            amphibianGroup = "Tree Frog",
            bodyPlan = AmphibianBodyPlan.TREE_FROG,
            rarity = StampRarity.COMMON,
            source = StampSource.ACHIEVEMENT,
            achievementId = "first_correct",
            habitat = "Sunny Lily Ponds",
            funFact = "Sticky suction-cup toes and a crisp cream side-stripe let it cling effortlessly to tall reeds and leaves!",
            bodyColorHex = 0xFF43C66E,
            accentColorHex = 0xFFF2FFD4,
            bellyColorHex = 0xFFEFFFE5,
            eyeColorHex = 0xFFFFD166,
            backdrop = StampBackdrop.LILY_POND,
            marking = StampMarking.LATERAL_CREAM_STRIPE,
            prestigeLevel = 0,
            postageDenomination = "5c"
        ),
        FrogStamp(
            id = "stamp_european_common",
            number = 2,
            name = "Common Pond Frog",
            scientificName = "Rana temporaria",
            amphibianGroup = "Pond Frog",
            bodyPlan = AmphibianBodyPlan.POND_FROG,
            rarity = StampRarity.COMMON,
            source = StampSource.ENCOUNTER,
            habitat = "European Meadows",
            funFact = "Wears dark cheek masks behind its eyes and can breathe through its moist skin while snoozing underwater in winter.",
            bodyColorHex = 0xFF8EA854,
            accentColorHex = 0xFF4A3B22,
            bellyColorHex = 0xFFF4F1D6,
            eyeColorHex = 0xFFE9C46A,
            backdrop = StampBackdrop.LILY_POND,
            marking = StampMarking.TEMPORAL_MASK_BARS,
            prestigeLevel = 0,
            postageDenomination = "5c"
        ),
        FrogStamp(
            id = "stamp_american_bullfrog",
            number = 3,
            name = "Giant Bullfrog",
            scientificName = "Lithobates catesbeianus",
            amphibianGroup = "Bullfrog",
            bodyPlan = AmphibianBodyPlan.POND_FROG,
            rarity = StampRarity.COMMON,
            source = StampSource.ACHIEVEMENT,
            achievementId = "streak_5",
            habitat = "Deep Reedy Lakes",
            funFact = "Its booming 'jug-o-rum' croak resonates from a bright yellow throat sac and carries over a quarter of a mile!",
            bodyColorHex = 0xFF3E8948,
            accentColorHex = 0xFF8A6728,
            bellyColorHex = 0xFFFFF08A,
            eyeColorHex = 0xFFD9A738,
            backdrop = StampBackdrop.CRYSTAL_STREAM,
            marking = StampMarking.BRONZE_TYMPANUM_SAC,
            prestigeLevel = 0,
            postageDenomination = "5c"
        ),
        FrogStamp(
            id = "stamp_wood_frog",
            number = 4,
            name = "Frosty Wood Frog",
            scientificName = "Lithobates sylvaticus",
            amphibianGroup = "Woodland Frog",
            bodyPlan = AmphibianBodyPlan.POND_FROG,
            rarity = StampRarity.COMMON,
            source = StampSource.ENCOUNTER,
            habitat = "Northern Forests",
            funFact = "Survives freezing solid in winter using natural sugar antifreeze, then hops awake when spring snow melts!",
            bodyColorHex = 0xFFB8764C,
            accentColorHex = 0xFF3C2014,
            bellyColorHex = 0xFFFBE9D8,
            eyeColorHex = 0xFFE3A857,
            backdrop = StampBackdrop.AUTUMN_CANOPY,
            marking = StampMarking.FROST_ROBBER_MASK,
            prestigeLevel = 0,
            postageDenomination = "5c"
        ),
        FrogStamp(
            id = "stamp_garden_toad",
            number = 5,
            name = "Garden Toad",
            scientificName = "Bufo bufo",
            amphibianGroup = "Toad",
            bodyPlan = AmphibianBodyPlan.CHUBBY_TOAD,
            rarity = StampRarity.COMMON,
            source = StampSource.ACHIEVEMENT,
            achievementId = "dual_explorer",
            habitat = "Woodland Gardens",
            funFact = "Prefers a calm slow walk over hopping and can gobble dozens of garden slugs in a single evening!",
            bodyColorHex = 0xFFA67B5B,
            accentColorHex = 0xFF5D3F2A,
            bellyColorHex = 0xFFF1E3CF,
            eyeColorHex = 0xFFE76F51,
            backdrop = StampBackdrop.WOODLAND_MOSS,
            marking = StampMarking.PAROTOID_COPPER_WARTS,
            prestigeLevel = 0,
            postageDenomination = "5c"
        ),
        FrogStamp(
            id = "stamp_spring_peeper",
            number = 6,
            name = "Spring Peeper",
            scientificName = "Pseudacris crucifer",
            amphibianGroup = "Chorus Frog",
            bodyPlan = AmphibianBodyPlan.TREE_FROG,
            rarity = StampRarity.COMMON,
            source = StampSource.ENCOUNTER,
            habitat = "Springtime Marshes",
            funFact = "Tiny as a paperclip with a neat X-mark across its back—its cheerful bell-like 'peep!' announces spring!",
            bodyColorHex = 0xFFC59668,
            accentColorHex = 0xFF5E371B,
            bellyColorHex = 0xFFFFF3D6,
            eyeColorHex = 0xFFD99B26,
            backdrop = StampBackdrop.AUTUMN_CANOPY,
            marking = StampMarking.CROSS_BACK_BUBBLE,
            prestigeLevel = 0,
            postageDenomination = "5c"
        ),
        FrogStamp(
            id = "stamp_smooth_newt",
            number = 7,
            name = "Smooth Pond Newt",
            scientificName = "Lissotriton vulgaris",
            amphibianGroup = "Newt",
            bodyPlan = AmphibianBodyPlan.CRESTED_NEWT,
            rarity = StampRarity.COMMON,
            source = StampSource.ENCOUNTER,
            habitat = "Garden Wildlife Ponds",
            funFact = "Lives on land in winter, then grows a wavy swimming crest and spotted tangerine belly for spring pond life!",
            bodyColorHex = 0xFFA8894C,
            accentColorHex = 0xFF3E301B,
            bellyColorHex = 0xFFFF9F45,
            eyeColorHex = 0xFFE9C46A,
            backdrop = StampBackdrop.LILY_POND,
            marking = StampMarking.SMOOTH_NEWT_BELLY_SPOTS,
            prestigeLevel = 0,
            postageDenomination = "10c"
        ),
        FrogStamp(
            id = "stamp_spotted_salamander",
            number = 8,
            name = "Spotted Salamander",
            scientificName = "Ambystoma maculatum",
            amphibianGroup = "Salamander",
            bodyPlan = AmphibianBodyPlan.SALAMANDER,
            rarity = StampRarity.COMMON,
            source = StampSource.ACHIEVEMENT,
            achievementId = "level_50",
            habitat = "Damp Oak Forests",
            funFact = "Secretive mole salamander with two sunny rows of yellow polka dots—its eggs even partner with green algae for oxygen!",
            bodyColorHex = 0xFF282D38,
            accentColorHex = 0xFFFFD60A,
            bellyColorHex = 0xFF6B7280,
            eyeColorHex = 0xFF141820,
            backdrop = StampBackdrop.WOODLAND_MOSS,
            marking = StampMarking.YELLOW_POLKA_ROWS,
            prestigeLevel = 0,
            postageDenomination = "10c"
        ),
        FrogStamp(
            id = "stamp_eastern_red_eft",
            number = 9,
            name = "Red-Spotted Eft",
            scientificName = "Notophthalmus viridescens",
            amphibianGroup = "Newt",
            bodyPlan = AmphibianBodyPlan.SALAMANDER,
            rarity = StampRarity.COMMON,
            source = StampSource.ENCOUNTER,
            habitat = "Misty Moss Trails",
            funFact = "This bright tangerine juvenile newt wanders forest floors for up to 7 years before turning olive-green and returning to water!",
            bodyColorHex = 0xFFF97316,
            accentColorHex = 0xFFDC2626,
            bellyColorHex = 0xFFFFD97D,
            eyeColorHex = 0xFFFFB703,
            backdrop = StampBackdrop.AUTUMN_CANOPY,
            marking = StampMarking.SCARLET_JEWEL_EFT,
            prestigeLevel = 0,
            postageDenomination = "10c"
        ),
        FrogStamp(
            id = "stamp_natterjack_toad",
            number = 10,
            name = "UK Natterjack Toad",
            scientificName = "Epidalea calamita",
            amphibianGroup = "Running Toad",
            bodyPlan = AmphibianBodyPlan.CHUBBY_TOAD,
            rarity = StampRarity.COMMON,
            source = StampSource.ACHIEVEMENT,
            achievementId = "level_150",
            habitat = "British Coastal Dunes",
            funFact = "Britain's rarest toad wears a bright golden stripe down its spine and scuttles fast across sandy dunes like a tiny mouse!",
            bodyColorHex = 0xFF6C8A58,
            accentColorHex = 0xFFFFE047,
            bellyColorHex = 0xFFF2F0D8,
            eyeColorHex = 0xFFD9ED92,
            backdrop = StampBackdrop.DESERT_DUNES,
            marking = StampMarking.NATTERJACK_GOLD_STRIPE,
            prestigeLevel = 0,
            postageDenomination = "10c"
        ),

        // =========================================================================
        // RARE (#11-#20) — 5 Achievement + 5 Encounter
        // =========================================================================
        FrogStamp(
            id = "stamp_red_eyed_tree",
            number = 11,
            name = "Red-Eyed Tree Frog",
            scientificName = "Agalychnis callidryas",
            amphibianGroup = "Tree Frog",
            bodyPlan = AmphibianBodyPlan.TREE_FROG,
            rarity = StampRarity.RARE,
            source = StampSource.ACHIEVEMENT,
            achievementId = "streak_10",
            habitat = "Central American Canopy",
            funFact = "Flashes its bright scarlet vertical-slit eyes and neon cobalt tiger sides to startle predators at night!",
            bodyColorHex = 0xFF2FD65B,
            accentColorHex = 0xFF279AF1,
            bellyColorHex = 0xFFFFF3B0,
            eyeColorHex = 0xFFE63946,
            backdrop = StampBackdrop.RAINFOREST_LEAF,
            marking = StampMarking.RED_EYED_TIGER_FLANKS,
            prestigeLevel = 1,
            postageDenomination = "15c"
        ),
        FrogStamp(
            id = "stamp_blue_dart",
            number = 12,
            name = "Blue Poison Dart Frog",
            scientificName = "Dendrobates tinctorius azureus",
            amphibianGroup = "Dart Frog",
            bodyPlan = AmphibianBodyPlan.POND_FROG,
            rarity = StampRarity.RARE,
            source = StampSource.ENCOUNTER,
            habitat = "Suriname Rainforest",
            funFact = "Every individual wears its own one-of-a-kind pattern of ink-black spots across sapphire skin—just like fingerprints!",
            bodyColorHex = 0xFF2B6CF6,
            accentColorHex = 0xFF0E1630,
            bellyColorHex = 0xFF7CB8FF,
            eyeColorHex = 0xFF1C2541,
            backdrop = StampBackdrop.RAINFOREST_LEAF,
            marking = StampMarking.SAPPHIRE_INK_BLOTCHES,
            prestigeLevel = 1,
            postageDenomination = "15c"
        ),
        FrogStamp(
            id = "stamp_glass_frog",
            number = 13,
            name = "Crystal Glass Frog",
            scientificName = "Hyalinobatrachium fleischmanni",
            amphibianGroup = "Glass Frog",
            bodyPlan = AmphibianBodyPlan.TREE_FROG,
            rarity = StampRarity.RARE,
            source = StampSource.ACHIEVEMENT,
            achievementId = "first_mastery",
            habitat = "Misty Cloud Forests",
            funFact = "Its tummy skin is transparent like glass—while sleeping it even hides its red blood cells in its liver to turn invisible!",
            bodyColorHex = 0xFF7BE8A8,
            accentColorHex = 0xFFD9FFF0,
            bellyColorHex = 0xFFE5FFF5,
            eyeColorHex = 0xFFFFE66D,
            backdrop = StampBackdrop.CRYSTAL_STREAM,
            marking = StampMarking.TRANSLUCENT_GLASS_HEART,
            prestigeLevel = 1,
            postageDenomination = "15c"
        ),
        FrogStamp(
            id = "stamp_pink_axolotl",
            number = 14,
            name = "Pink Mexican Axolotl",
            scientificName = "Ambystoma mexicanum",
            amphibianGroup = "Axolotl",
            bodyPlan = AmphibianBodyPlan.AXOLOTL,
            rarity = StampRarity.RARE,
            source = StampSource.ENCOUNTER,
            habitat = "Lake Xochimilco Canals",
            funFact = "Forever smiling with six feathery pink gill fronds, the axolotl can amazingly regrow lost limbs, tails, and even parts of its heart!",
            bodyColorHex = 0xFFFFC8D8,
            accentColorHex = 0xFFE6397A,
            bellyColorHex = 0xFFFFF0F5,
            eyeColorHex = 0xFF1E1B24,
            backdrop = StampBackdrop.CRYSTAL_STREAM,
            marking = StampMarking.ROSE_FEATHER_GILLS,
            prestigeLevel = 1,
            postageDenomination = "20c"
        ),
        FrogStamp(
            id = "stamp_great_crested_newt",
            number = 15,
            name = "Great Crested Newt",
            scientificName = "Triturus cristatus",
            amphibianGroup = "Crested Newt",
            bodyPlan = AmphibianBodyPlan.CRESTED_NEWT,
            rarity = StampRarity.RARE,
            source = StampSource.ACHIEVEMENT,
            achievementId = "eng_word_wizard",
            habitat = "Ancient Meadow Ponds",
            funFact = "Looks like a tiny water-dragon with a dramatic jagged back crest, silver tail flash, and blazing orange-and-black belly!",
            bodyColorHex = 0xFF2B2F36,
            accentColorHex = 0xFFCFD8E3,
            bellyColorHex = 0xFFFF7B00,
            eyeColorHex = 0xFFFFD166,
            backdrop = StampBackdrop.LILY_POND,
            marking = StampMarking.DRAGON_SAWTOOTH_CREST,
            prestigeLevel = 1,
            postageDenomination = "20c"
        ),
        FrogStamp(
            id = "stamp_flying_frog",
            number = 16,
            name = "Wallace's Flying Frog",
            scientificName = "Rhacophorus nigropalmatus",
            amphibianGroup = "Gliding Frog",
            bodyPlan = AmphibianBodyPlan.GLIDING_FROG,
            rarity = StampRarity.RARE,
            source = StampSource.ACHIEVEMENT,
            achievementId = "level_400",
            habitat = "Borneo Treetops",
            funFact = "Spreads giant saffron-and-black webbed hands and feet like parachutes to glide up to 15 metres between rainforest trees!",
            bodyColorHex = 0xFF33B864,
            accentColorHex = 0xFFFFB703,
            bellyColorHex = 0xFFFCFAC2,
            eyeColorHex = 0xFFFDF0D5,
            backdrop = StampBackdrop.RAINFOREST_LEAF,
            marking = StampMarking.PARACHUTE_GLIDE_WEBS,
            prestigeLevel = 1,
            postageDenomination = "25c"
        ),
        FrogStamp(
            id = "stamp_malaysian_leaf",
            number = 17,
            name = "Malaysian Leaf Frog",
            scientificName = "Megophrys nasuta",
            amphibianGroup = "Horned Frog",
            bodyPlan = AmphibianBodyPlan.CHUBBY_TOAD,
            rarity = StampRarity.RARE,
            source = StampSource.ENCOUNTER,
            habitat = "Borneo Forest Floor",
            funFact = "Has crisp triangular leaf-shaped projections over its eyes and snout so it vanishes completely among fallen leaves!",
            bodyColorHex = 0xFFA46A3E,
            accentColorHex = 0xFF59331A,
            bellyColorHex = 0xFFEBD2B8,
            eyeColorHex = 0xFFD97706,
            backdrop = StampBackdrop.AUTUMN_CANOPY,
            marking = StampMarking.DEAD_LEAF_HORN_VEINS,
            prestigeLevel = 1,
            postageDenomination = "25c"
        ),
        FrogStamp(
            id = "stamp_strawberry_dart",
            number = 18,
            name = "Blue-Jeans Dart Frog",
            scientificName = "Oophaga pumilio",
            amphibianGroup = "Dart Frog",
            bodyPlan = AmphibianBodyPlan.POND_FROG,
            rarity = StampRarity.RARE,
            source = StampSource.ENCOUNTER,
            habitat = "Costa Rican Rainforest",
            funFact = "Famous for its ruby strawberry body and bright denim-blue hind legs—mums carry tadpoles up trees one by one on their backs!",
            bodyColorHex = 0xFFE63946,
            accentColorHex = 0xFF2563EB,
            bellyColorHex = 0xFFFFB5A7,
            eyeColorHex = 0xFF141824,
            backdrop = StampBackdrop.RAINFOREST_LEAF,
            marking = StampMarking.STRAWBERRY_BLUE_JEANS,
            prestigeLevel = 1,
            postageDenomination = "25c"
        ),
        FrogStamp(
            id = "stamp_ringed_caecilian",
            number = 19,
            name = "Ringed Caecilian",
            scientificName = "Siphonops annulatus",
            amphibianGroup = "Caecilian",
            bodyPlan = AmphibianBodyPlan.CAECILIAN,
            rarity = StampRarity.RARE,
            source = StampSource.ENCOUNTER,
            habitat = "Amazon Soil Burrows",
            funFact = "A real legless amphibian! Wrapped in glossy slate-blue and ivory accordion rings, it navigates underground using tiny face tentacles!",
            bodyColorHex = 0xFF2B4C7E,
            accentColorHex = 0xFFF4F6FA,
            bellyColorHex = 0xFF6B8BB8,
            eyeColorHex = 0xFF111827,
            backdrop = StampBackdrop.EMERALD_SOIL_BURROW,
            marking = StampMarking.IVORY_ACCORDION_RINGS,
            prestigeLevel = 1,
            postageDenomination = "25c"
        ),
        FrogStamp(
            id = "stamp_fire_salamander",
            number = 20,
            name = "Fire Salamander",
            scientificName = "Salamandra salamandra",
            amphibianGroup = "Salamander",
            bodyPlan = AmphibianBodyPlan.SALAMANDER,
            rarity = StampRarity.RARE,
            source = StampSource.ACHIEVEMENT,
            achievementId = "level_800",
            habitat = "European Beech Woods",
            funFact = "Glossy jet-black with bold molten-gold stripes—ancient legends believed it was born from embers because it sheltered inside logs!",
            bodyColorHex = 0xFF191B22,
            accentColorHex = 0xFFFFC300,
            bellyColorHex = 0xFF333642,
            eyeColorHex = 0xFF14141A,
            backdrop = StampBackdrop.WOODLAND_MOSS,
            marking = StampMarking.MOLTEN_FIRE_FLAMES,
            prestigeLevel = 1,
            postageDenomination = "30c"
        ),

        // =========================================================================
        // EPIC (#21-#30) — 5 Achievement + 5 Encounter
        // =========================================================================
        FrogStamp(
            id = "stamp_desert_rain",
            number = 21,
            name = "Desert Rain Frog",
            scientificName = "Breviceps macrops",
            amphibianGroup = "Rain Frog",
            bodyPlan = AmphibianBodyPlan.CHUBBY_TOAD,
            rarity = StampRarity.EPIC,
            source = StampSource.ACHIEVEMENT,
            achievementId = "streak_20",
            habitat = "Namibian Sand Dunes",
            funFact = "Looks like a permanently grumpy sand-covered dumpling and lets out an adorable squeaky-toy battle cry when startled!",
            bodyColorHex = 0xFFE2B986,
            accentColorHex = 0xFFB07D4F,
            bellyColorHex = 0xFFF9EBD7,
            eyeColorHex = 0xFF2B2D42,
            backdrop = StampBackdrop.DESERT_DUNES,
            marking = StampMarking.GRUMPY_SAND_DUMPLING,
            prestigeLevel = 2,
            postageDenomination = "50c"
        ),
        FrogStamp(
            id = "stamp_vietnamese_mossy",
            number = 22,
            name = "Vietnamese Mossy Frog",
            scientificName = "Theloderma corticale",
            amphibianGroup = "Mossy Frog",
            bodyPlan = AmphibianBodyPlan.CHUBBY_TOAD,
            rarity = StampRarity.EPIC,
            source = StampSource.ENCOUNTER,
            habitat = "Flooded Mountain Caves",
            funFact = "Master of disguise—its bumpy emerald, lichen-green, and black skin looks indistinguishable from a tuft of wet cave moss!",
            bodyColorHex = 0xFF2D8A56,
            accentColorHex = 0xFF1A3A2A,
            bellyColorHex = 0xFF8AC99B,
            eyeColorHex = 0xFF9EF01A,
            backdrop = StampBackdrop.CRYSTAL_STREAM,
            marking = StampMarking.LICHEN_MOSS_TUBERCLES,
            prestigeLevel = 2,
            postageDenomination = "50c"
        ),
        FrogStamp(
            id = "stamp_amazon_milk",
            number = 23,
            name = "Amazon Milk Frog",
            scientificName = "Trachycephalus resinifictrix",
            amphibianGroup = "Tree Frog",
            bodyPlan = AmphibianBodyPlan.TREE_FROG,
            rarity = StampRarity.EPIC,
            source = StampSource.ACHIEVEMENT,
            achievementId = "explorer_15",
            habitat = "Amazon River Canopy",
            funFact = "Sports porcelain mint-blue and rich cocoa bands, powdery blue toe discs, and golden eyes shaped like tiny plus signs (+)!",
            bodyColorHex = 0xFF9AD9E6,
            accentColorHex = 0xFF5C4033,
            bellyColorHex = 0xFFF2FCFF,
            eyeColorHex = 0xFFFFCA3A,
            backdrop = StampBackdrop.TROPICAL_MIST,
            marking = StampMarking.COCOA_SADDLE_CROSS_EYE,
            prestigeLevel = 2,
            postageDenomination = "50c"
        ),
        FrogStamp(
            id = "stamp_harlequin_toad",
            number = 24,
            name = "Clown Harlequin Toad",
            scientificName = "Atelopus varius",
            amphibianGroup = "Harlequin Toad",
            bodyPlan = AmphibianBodyPlan.POND_FROG,
            rarity = StampRarity.EPIC,
            source = StampSource.ENCOUNTER,
            habitat = "Cloud Forest Streams",
            funFact = "Painted in dazzling lemon-yellow, coral-crimson, and obsidian swirls—it waves its front hands to signal friends beside noisy waterfalls!",
            bodyColorHex = 0xFF1E1E28,
            accentColorHex = 0xFFFFD60A,
            bellyColorHex = 0xFFFF595E,
            eyeColorHex = 0xFFFFCA3A,
            backdrop = StampBackdrop.TROPICAL_MIST,
            marking = StampMarking.HARLEQUIN_NEON_SWIRLS,
            prestigeLevel = 2,
            postageDenomination = "50c"
        ),
        FrogStamp(
            id = "stamp_pumpkin_toadlet",
            number = 25,
            name = "Fluorescent Pumpkin Toadlet",
            scientificName = "Brachycephalus ephippium",
            amphibianGroup = "Toadlet",
            bodyPlan = AmphibianBodyPlan.CHUBBY_TOAD,
            rarity = StampRarity.EPIC,
            source = StampSource.ACHIEVEMENT,
            achievementId = "mastery_5",
            habitat = "Brazilian Atlantic Forest",
            funFact = "Smaller than a fingernail and bright tangerine—the bony plates beneath its skin glow electric neon-cyan under ultraviolet light!",
            bodyColorHex = 0xFFFF6D00,
            accentColorHex = 0xFF38F9FF,
            bellyColorHex = 0xFFFFD180,
            eyeColorHex = 0xFF1A1412,
            backdrop = StampBackdrop.VOLCANIC_BASALT,
            marking = StampMarking.UV_FLUORESCENT_SKULL,
            prestigeLevel = 2,
            postageDenomination = "60c"
        ),
        FrogStamp(
            id = "stamp_cave_olm",
            number = 26,
            name = "Blind Cave Olm",
            scientificName = "Proteus anguinus",
            amphibianGroup = "Cave Olm",
            bodyPlan = AmphibianBodyPlan.CAVE_OLM,
            rarity = StampRarity.EPIC,
            source = StampSource.ENCOUNTER,
            habitat = "Karst Underground Caves",
            funFact = "Once nicknamed 'baby dragon' in folklore! This pearly cave salamander has crimson gill plumes, lives up to 100 years, and senses electricity!",
            bodyColorHex = 0xFFF5D8E0,
            accentColorHex = 0xFFE63956,
            bellyColorHex = 0xFFFFF5F8,
            eyeColorHex = 0xFFE8B4C4,
            backdrop = StampBackdrop.SUBTERRANEAN_CAVE,
            marking = StampMarking.PEARL_CAVE_CRYSTAL_GILLS,
            prestigeLevel = 2,
            postageDenomination = "65c"
        ),
        FrogStamp(
            id = "stamp_japanese_giant_salamander",
            number = 27,
            name = "Japanese Giant Salamander",
            scientificName = "Andrias japonicus",
            amphibianGroup = "Giant Salamander",
            bodyPlan = AmphibianBodyPlan.GIANT_SALAMANDER,
            rarity = StampRarity.EPIC,
            source = StampSource.ACHIEVEMENT,
            achievementId = "level_1500",
            habitat = "Cold Mountain Rivers",
            funFact = "One of the largest amphibians on Earth—growing up to 1.5 metres long! Its wrinkly river-stone folds absorb oxygen straight from rushing streams.",
            bodyColorHex = 0xFF6B5344,
            accentColorHex = 0xFF33261E,
            bellyColorHex = 0xFFB8A08E,
            eyeColorHex = 0xFF1E1916,
            backdrop = StampBackdrop.MOUNTAIN_RIVERBED,
            marking = StampMarking.RIVER_STONE_FOLDS,
            prestigeLevel = 2,
            postageDenomination = "65c"
        ),
        FrogStamp(
            id = "stamp_greater_siren",
            number = 28,
            name = "Greater Aquatic Siren",
            scientificName = "Siren lacertina",
            amphibianGroup = "Siren",
            bodyPlan = AmphibianBodyPlan.SIREN,
            rarity = StampRarity.EPIC,
            source = StampSource.ENCOUNTER,
            habitat = "Misty Cypress Bayous",
            funFact = "A remarkable two-legged aquatic amphibian! It has lush feathery gills, tiny front arms, NO hind legs at all, and sings clicking underwater notes!",
            bodyColorHex = 0xFF2D6A6A,
            accentColorHex = 0xFFE9C46A,
            bellyColorHex = 0xFF83C5BE,
            eyeColorHex = 0xFFD9ED92,
            backdrop = StampBackdrop.CYPRESS_BAYOU,
            marking = StampMarking.GOLDEN_FLECK_SIREN,
            prestigeLevel = 2,
            postageDenomination = "70c"
        ),
        FrogStamp(
            id = "stamp_purple_indian",
            number = 29,
            name = "Indian Purple Frog",
            scientificName = "Nasikabatrachus sahyadrensis",
            amphibianGroup = "Burrowing Frog",
            bodyPlan = AmphibianBodyPlan.CHUBBY_TOAD,
            rarity = StampRarity.EPIC,
            source = StampSource.ENCOUNTER,
            habitat = "Western Ghats Burrows",
            funFact = "A living fossil whose ancestors hopped alongside dinosaurs! It spends almost the entire year underground, emerging only for monsoon rain.",
            bodyColorHex = 0xFF7B4EC9,
            accentColorHex = 0xFF472580,
            bellyColorHex = 0xFFD9C4FA,
            eyeColorHex = 0xFF1D1A39,
            backdrop = StampBackdrop.EMERALD_SOIL_BURROW,
            marking = StampMarking.BURROW_SNOUT_PLUM,
            prestigeLevel = 2,
            postageDenomination = "70c"
        ),
        FrogStamp(
            id = "stamp_starry_reed",
            number = 30,
            name = "Starry Night Reed Frog",
            scientificName = "Heterixalus alboguttatus",
            amphibianGroup = "Reed Frog",
            bodyPlan = AmphibianBodyPlan.TREE_FROG,
            rarity = StampRarity.EPIC,
            source = StampSource.ACHIEVEMENT,
            achievementId = "level_2500",
            habitat = "Madagascar Moonlit Reeds",
            funFact = "Its velvety midnight-indigo back is sprinkled with glowing amber-gold star dots like a tiny painted night sky!",
            bodyColorHex = 0xFF232946,
            accentColorHex = 0xFFFFCA3A,
            bellyColorHex = 0xFFE2E8F0,
            eyeColorHex = 0xFFFFD166,
            backdrop = StampBackdrop.STARLIGHT_SKY,
            marking = StampMarking.MIDNIGHT_STAR_FLECKS,
            prestigeLevel = 2,
            postageDenomination = "75c"
        ),

        // =========================================================================
        // MYTHIC (#31-#40) — 5 Achievement + 5 Encounter (Prestige Levels 3..12!)
        // =========================================================================
        FrogStamp(
            id = "stamp_golden_toad",
            number = 31,
            name = "Monteverde Golden Toad",
            scientificName = "Incilius periglenes",
            amphibianGroup = "Mythic Jewel Toad",
            bodyPlan = AmphibianBodyPlan.CHUBBY_TOAD,
            rarity = StampRarity.MYTHIC,
            source = StampSource.ACHIEVEMENT,
            achievementId = "mastery_15",
            habitat = "Misty Cloud Forest Peaks",
            funFact = "Mythic Legend I! A real lost treasure once hailed as the 'jewel of the cloud forest' for its radiant molten-gold sunset shine!",
            bodyColorHex = 0xFFFF9100,
            accentColorHex = 0xFFFFEA70,
            bellyColorHex = 0xFFFFF4BD,
            eyeColorHex = 0xFF2B1800,
            backdrop = StampBackdrop.TROPICAL_MIST,
            marking = StampMarking.CLOUD_FOREST_GOLD_GLOW,
            isRealSpecies = true,
            prestigeLevel = 3,
            postageDenomination = "100c"
        ),
        FrogStamp(
            id = "stamp_koi_salamander",
            number = 32,
            name = "Imperial Koi Salamander",
            scientificName = "Cynops nishikigoi",
            amphibianGroup = "Mythic Salamander",
            bodyPlan = AmphibianBodyPlan.SALAMANDER,
            rarity = StampRarity.MYTHIC,
            source = StampSource.ENCOUNTER,
            habitat = "Sacred Sakura Koi Sanctuary",
            funFact = "Mythic Legend II! Painted in porcelain pearl, vermilion, and sumi-ink koi patches, gliding beneath falling cherry blossoms!",
            bodyColorHex = 0xFFFFFBF2,
            accentColorHex = 0xFFE63946,
            bellyColorHex = 0xFFFFEED6,
            eyeColorHex = 0xFFFFB703,
            backdrop = StampBackdrop.SAKURA_KOI_POND,
            marking = StampMarking.KOI_CALICO_SAKURA,
            isRealSpecies = false,
            prestigeLevel = 4,
            postageDenomination = "150c"
        ),
        FrogStamp(
            id = "stamp_starlight_axolotl",
            number = 33,
            name = "Starlight Crystal Axolotl",
            scientificName = "Ambystoma caelestis",
            amphibianGroup = "Mythic Axolotl",
            bodyPlan = AmphibianBodyPlan.AXOLOTL,
            rarity = StampRarity.MYTHIC,
            source = StampSource.ACHIEVEMENT,
            achievementId = "level_3250",
            habitat = "Midnight Lily Nebula",
            funFact = "Mythic Legend III! Its glowing crystal gill fronds shimmer with constellations as it swims through pools of pure starlight!",
            bodyColorHex = 0xFF5E60CE,
            accentColorHex = 0xFF64DFDF,
            bellyColorHex = 0xFFE0FBFC,
            eyeColorHex = 0xFFFFE66D,
            backdrop = StampBackdrop.STARLIGHT_SKY,
            marking = StampMarking.COSMIC_NEBULA_AXOLOTL,
            isRealSpecies = false,
            prestigeLevel = 5,
            postageDenomination = "200c"
        ),
        FrogStamp(
            id = "stamp_aurora_glass",
            number = 34,
            name = "Aurora Prism Glass Frog",
            scientificName = "Hyalinobatrachium aurora",
            amphibianGroup = "Mythic Glider",
            bodyPlan = AmphibianBodyPlan.GLIDING_FROG,
            rarity = StampRarity.MYTHIC,
            source = StampSource.ENCOUNTER,
            habitat = "Northern Starlight Glacier",
            funFact = "Mythic Legend IV! Soars across polar skies on translucent prism-webbed wings that refract the living Northern Lights!",
            bodyColorHex = 0xFF48CAE4,
            accentColorHex = 0xFFA78BFA,
            bellyColorHex = 0xFFE0FBFC,
            eyeColorHex = 0xFF80FFDB,
            backdrop = StampBackdrop.AURORA_GLACIER,
            marking = StampMarking.AURORA_PRISM_WINGS,
            isRealSpecies = false,
            prestigeLevel = 6,
            postageDenomination = "300c"
        ),
        FrogStamp(
            id = "stamp_jade_dragon",
            number = 35,
            name = "Celestial Jade Dragon Newt",
            scientificName = "Triturus draconis",
            amphibianGroup = "Mythic Dragon Newt",
            bodyPlan = AmphibianBodyPlan.CRESTED_NEWT,
            rarity = StampRarity.MYTHIC,
            source = StampSource.ACHIEVEMENT,
            achievementId = "level_4000",
            habitat = "Cloud Peak Bamboo Temple",
            funFact = "Mythic Legend V! Sculpted in glowing imperial jade with twin golden dragon whiskers and a shimmering temple-cloud crest!",
            bodyColorHex = 0xFF0F9D6E,
            accentColorHex = 0xFFFFCA3A,
            bellyColorHex = 0xFFD1FAE5,
            eyeColorHex = 0xFFFFE57F,
            backdrop = StampBackdrop.BAMBOO_GROVE,
            marking = StampMarking.IMPERIAL_JADE_DRAGON,
            isRealSpecies = false,
            prestigeLevel = 7,
            postageDenomination = "450c"
        ),
        FrogStamp(
            id = "stamp_solar_phoenix",
            number = 36,
            name = "Solar Phoenix Salamander",
            scientificName = "Salamandra solis",
            amphibianGroup = "Mythic Fire Salamander",
            bodyPlan = AmphibianBodyPlan.SALAMANDER,
            rarity = StampRarity.MYTHIC,
            source = StampSource.ENCOUNTER,
            habitat = "Sunlit Volcanic Caldera",
            funFact = "Mythic Legend VI! Born of ancient salamander flame lore—crowned with incandescent solar plumes that trail golden embers!",
            bodyColorHex = 0xFFE63946,
            accentColorHex = 0xFFFFCA3A,
            bellyColorHex = 0xFFFFF3B0,
            eyeColorHex = 0xFFFFE66D,
            backdrop = StampBackdrop.VOLCANIC_BASALT,
            marking = StampMarking.SOLAR_PHOENIX_PLUMES,
            isRealSpecies = false,
            prestigeLevel = 8,
            postageDenomination = "600c"
        ),
        FrogStamp(
            id = "stamp_moonstone_tree",
            number = 37,
            name = "Moonstone Crystal Frog",
            scientificName = "Hyla lunaris",
            amphibianGroup = "Mythic Lunar Frog",
            bodyPlan = AmphibianBodyPlan.TREE_FROG,
            rarity = StampRarity.MYTHIC,
            source = StampSource.ENCOUNTER,
            habitat = "Silver Moonbeam Canopy",
            funFact = "Mythic Legend VII! Shimmers like carved opalescent moonstone with a glowing silver crescent crown that lights up misty night ponds!",
            bodyColorHex = 0xFFC7D8F2,
            accentColorHex = 0xFF72EFDD,
            bellyColorHex = 0xFFF5F9FF,
            eyeColorHex = 0xFF56CFE1,
            backdrop = StampBackdrop.STARLIGHT_SKY,
            marking = StampMarking.MOONSTONE_CRESCENT_SIGIL,
            isRealSpecies = false,
            prestigeLevel = 9,
            postageDenomination = "750c"
        ),
        FrogStamp(
            id = "stamp_comet_newt",
            number = 38,
            name = "Opaline Comet Newt",
            scientificName = "Triturus cometa",
            amphibianGroup = "Mythic Star Newt",
            bodyPlan = AmphibianBodyPlan.CRESTED_NEWT,
            rarity = StampRarity.MYTHIC,
            source = StampSource.ACHIEVEMENT,
            achievementId = "level_4500",
            habitat = "Frozen Comet Lagoon",
            funFact = "Mythic Legend VIII! Leaves a shimmering trail of icy violet stardust as its opaline comet-tail crest arcs across northern skies!",
            bodyColorHex = 0xFF4361EE,
            accentColorHex = 0xFFFFD6FF,
            bellyColorHex = 0xFFE0FBFC,
            eyeColorHex = 0xFFFFE66D,
            backdrop = StampBackdrop.AURORA_GLACIER,
            marking = StampMarking.OPALINE_COMET_CREST,
            isRealSpecies = false,
            prestigeLevel = 10,
            postageDenomination = "850c"
        ),
        FrogStamp(
            id = "stamp_eclipse_toad",
            number = 39,
            name = "Obsidian Eclipse Toad",
            scientificName = "Anaxyrus eclipsa",
            amphibianGroup = "Mythic Eclipse Toad",
            bodyPlan = AmphibianBodyPlan.CHUBBY_TOAD,
            rarity = StampRarity.MYTHIC,
            source = StampSource.ENCOUNTER,
            habitat = "Obsidian Corona Spire",
            funFact = "Mythic Legend IX! Cloaked in volcanic midnight obsidian ringed by a blazing golden solar-eclipse halo that hums with ancient thunder!",
            bodyColorHex = 0xFF201D2B,
            accentColorHex = 0xFFFFB703,
            bellyColorHex = 0xFF4A3C5C,
            eyeColorHex = 0xFFFFD166,
            backdrop = StampBackdrop.VOLCANIC_BASALT,
            marking = StampMarking.ECLIPSE_CORONA_RINGS,
            isRealSpecies = false,
            prestigeLevel = 11,
            postageDenomination = "900c"
        ),
        FrogStamp(
            id = "stamp_emperor_pond",
            number = 40,
            name = "Astral Lotus Emperor",
            scientificName = "Amphibia imperator",
            amphibianGroup = "Grand Sovereign",
            bodyPlan = AmphibianBodyPlan.POND_FROG,
            rarity = StampRarity.MYTHIC,
            source = StampSource.ACHIEVEMENT,
            achievementId = "level_5000",
            habitat = "Celestial Golden Lotus Throne",
            funFact = "Grand Crown Jewel #40! Jeweled ruler of all amphibians across pond, rainforest, cave, and cosmos—awarded to Level 5,000 legends!",
            bodyColorHex = 0xFF12945B,
            accentColorHex = 0xFFFFCA3A,
            bellyColorHex = 0xFFFFF6D6,
            eyeColorHex = 0xFFFFE66D,
            backdrop = StampBackdrop.ASTRAL_LOTUS_THRONE,
            marking = StampMarking.ASTRAL_EMPEROR_CROWN,
            isRealSpecies = false,
            prestigeLevel = 12,
            postageDenomination = "★1000"
        )
    )

    /**
     * Maps retired duplicate-frog IDs from earlier app versions to their upgraded amphibian
     * counterparts so existing saved Stamp Books preserve every unlocked stamp seamlessly.
     */
    private val legacyIdAliases: Map<String, String> = mapOf(
        "stamp_leopard_frog" to "stamp_smooth_newt",
        "stamp_whites_tree" to "stamp_spotted_salamander",
        "stamp_pacific_chorus" to "stamp_eastern_red_eft",
        "stamp_pacman_horned" to "stamp_pink_axolotl",
        "stamp_tomato_frog" to "stamp_fire_salamander",
        "stamp_bumblebee_dart" to "stamp_great_crested_newt",
        "stamp_goliath_frog" to "stamp_ringed_caecilian",
        "stamp_golden_poison" to "stamp_cave_olm",
        "stamp_black_rain" to "stamp_japanese_giant_salamander",
        "stamp_surinam_horned" to "stamp_greater_siren",
        "stamp_koi_lotus" to "stamp_koi_salamander",
        "stamp_starlight_crystal" to "stamp_starlight_axolotl"
    )

    private val mapById = all.associateBy { it.id }
    private val mapByRarity: Map<StampRarity, List<FrogStamp>> = all.groupBy { it.rarity }
    private val mapBySource: Map<StampSource, List<FrogStamp>> = all.groupBy { it.source }
    private val mapByAchievementId: Map<String, FrogStamp> = all
        .mapNotNull { stamp -> stamp.achievementId?.let { it to stamp } }
        .toMap()

    val encounterStamps: List<FrogStamp> = mapBySource[StampSource.ENCOUNTER].orEmpty()
    val achievementStamps: List<FrogStamp> = mapBySource[StampSource.ACHIEVEMENT].orEmpty()

    private val encounterByRarity: Map<StampRarity, List<FrogStamp>> =
        encounterStamps.groupBy { it.rarity }

    fun canonicalId(id: String): String = legacyIdAliases[id] ?: id

    fun byId(id: String): FrogStamp? = mapById[canonicalId(id)]

    fun byRarity(rarity: StampRarity): List<FrogStamp> = mapByRarity[rarity].orEmpty()

    fun bySource(source: StampSource): List<FrogStamp> = mapBySource[source].orEmpty()

    fun byAchievementId(achievementId: String): FrogStamp? = mapByAchievementId[achievementId]

    /**
     * Rolls an ENCOUNTER FrogStamp respecting rarity weights.
     * - Exclusively rolls from [StampSource.ENCOUNTER] stamps (Achievement stamps are earned
     *   deterministically via achievements and never dilute encounter rolls!).
     * - Strongly favors uncollected encounter stamps (92% within the rolled rarity tier).
     * - If the rolled tier's encounter stamps are already 100% owned while other tiers still have
     *   uncollected encounter stamps, redirects 85% of the time to an uncollected tier so players
     *   make steady, satisfying progress all the way to a complete Encounter album!
     */
    fun rollStamp(
        ownedStampIds: Set<String> = emptySet(),
        boostedRarity: Boolean = false,
        rng: Random = Random.Default
    ): FrogStamp {
        val canonicalOwned = ownedStampIds.map(::canonicalId).toSet()
        val rarities = StampRarity.entries
        val totalWeight = rarities.sumOf { if (boostedRarity) it.boostedWeight else it.baseWeight }
        var roll = rng.nextInt(totalWeight)
        var pickedRarity = StampRarity.COMMON
        for (r in rarities) {
            val w = if (boostedRarity) r.boostedWeight else r.baseWeight
            if (roll < w) {
                pickedRarity = r
                break
            }
            roll -= w
        }

        val tierPool = encounterByRarity[pickedRarity].orEmpty()
        val unownedInTier = tierPool.filter { it.id !in canonicalOwned }
        if (unownedInTier.isNotEmpty()) {
            val candidates = if (rng.nextFloat() < 0.92f) unownedInTier else tierPool
            return candidates[rng.nextInt(candidates.size)]
        }

        // Rolled rarity tier is already complete — redirect 85% of the time to another tier that still needs stamps!
        val tiersWithUnowned = rarities.filter { r ->
            encounterByRarity[r].orEmpty().any { it.id !in canonicalOwned }
        }
        if (tiersWithUnowned.isNotEmpty() && rng.nextFloat() < 0.85f) {
            val redirectTotalWeight = tiersWithUnowned.sumOf {
                if (boostedRarity) it.boostedWeight else it.baseWeight
            }
            var redirectRoll = rng.nextInt(redirectTotalWeight)
            var chosenTier = tiersWithUnowned.last()
            for (r in tiersWithUnowned) {
                val w = if (boostedRarity) r.boostedWeight else r.baseWeight
                if (redirectRoll < w) {
                    chosenTier = r
                    break
                }
                redirectRoll -= w
            }
            val unownedPool = encounterByRarity[chosenTier].orEmpty().filter { it.id !in canonicalOwned }
            return unownedPool[rng.nextInt(unownedPool.size)]
        }

        return tierPool[rng.nextInt(tierPool.size)]
    }
}
