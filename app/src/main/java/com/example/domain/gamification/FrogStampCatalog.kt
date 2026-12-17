package com.example.domain.gamification

import kotlin.random.Random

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
        duplicateBonusStars = 3,
        baseWeight = 60,
        boostedWeight = 34
    ),
    RARE(
        label = "Rare",
        badgeBgHex = 0xFFD6F3FA,
        badgeTextHex = 0xFF095169,
        borderHex = 0xFF2FA8CC,
        accentHex = 0xFF168AAD,
        duplicateBonusStars = 6,
        baseWeight = 27,
        boostedWeight = 38
    ),
    EPIC(
        label = "Epic",
        badgeBgHex = 0xFFECE7FF,
        badgeTextHex = 0xFF4B2FD4,
        borderHex = 0xFF8C6EFF,
        accentHex = 0xFF7B61FF,
        duplicateBonusStars = 12,
        baseWeight = 11,
        boostedWeight = 21
    ),
    MYTHIC(
        label = "Mythic",
        badgeBgHex = 0xFFFFF0C2,
        badgeTextHex = 0xFF8A4B00,
        borderHex = 0xFFFFB703,
        accentHex = 0xFFE86252,
        duplicateBonusStars = 25,
        baseWeight = 2,
        boostedWeight = 7
    )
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
    AURORA_GLACIER
}

enum class StampMarking {
    SMOOTH,
    LEOPARD_SPOTS,
    WARTY_MOSS,
    RED_EYED_STRIPES,
    POISON_SPOTS,
    GLASS_HEART,
    HORNED_BROW,
    BRIGHT_TOMATO,
    GLIDING_WEBBED,
    GOLDEN_GLOW,
    GRUMPY_SAND,
    MOSS_CAMO,
    PURPLE_NOSE,
    MILK_BANDS,
    COSMIC_STARS,
    ROYAL_CROWN,
    STRAWBERRY_JEANS,
    BUMBLEBEE_BANDS,
    LEAF_CAMO_HORN,
    HARLEQUIN_SPLASH,
    KOI_CALICO,
    AURORA_PRISM,
    JADE_DRAGON,
    SOLAR_PHOENIX
}

data class FrogStamp(
    val id: String,
    val number: Int,
    val name: String,
    val scientificName: String,
    val rarity: StampRarity,
    val habitat: String,
    val funFact: String,
    val bodyColorHex: Long,
    val accentColorHex: Long,
    val bellyColorHex: Long,
    val eyeColorHex: Long,
    val backdrop: StampBackdrop,
    val marking: StampMarking,
    val isRealSpecies: Boolean = true
)

object FrogStampCatalog {

    val all: List<FrogStamp> = listOf(
        // === COMMON (9 real frogs: #1-#6 original + #21-#23) ===
        FrogStamp(
            id = "stamp_green_tree",
            number = 1,
            name = "Green Tree Frog",
            scientificName = "Hyla cinerea",
            rarity = StampRarity.COMMON,
            habitat = "Sunny Lily Ponds",
            funFact = "Sticky suction-cup toes let it climb smooth leaves and even glass windows!",
            bodyColorHex = 0xFF43C66E,
            accentColorHex = 0xFFBDF7A8,
            bellyColorHex = 0xFFEFFFE5,
            eyeColorHex = 0xFFFFD166,
            backdrop = StampBackdrop.LILY_POND,
            marking = StampMarking.SMOOTH
        ),
        FrogStamp(
            id = "stamp_european_common",
            number = 2,
            name = "European Pond Frog",
            scientificName = "Rana temporaria",
            rarity = StampRarity.COMMON,
            habitat = "UK & European Meadows",
            funFact = "Can breathe right through its moist skin while snoozing under pond mud in winter.",
            bodyColorHex = 0xFF7FA650,
            accentColorHex = 0xFF4B632B,
            bellyColorHex = 0xFFF4F1D6,
            eyeColorHex = 0xFFE9C46A,
            backdrop = StampBackdrop.LILY_POND,
            marking = StampMarking.LEOPARD_SPOTS
        ),
        FrogStamp(
            id = "stamp_american_bullfrog",
            number = 3,
            name = "Giant Bullfrog",
            scientificName = "Lithobates catesbeianus",
            rarity = StampRarity.COMMON,
            habitat = "Deep Reedy Lakes",
            funFact = "Its booming 'jug-o-rum' croak can be heard more than a quarter of a mile away!",
            bodyColorHex = 0xFF3E8948,
            accentColorHex = 0xFF24522E,
            bellyColorHex = 0xFFEAF4C4,
            eyeColorHex = 0xFFD9A738,
            backdrop = StampBackdrop.LILY_POND,
            marking = StampMarking.WARTY_MOSS
        ),
        FrogStamp(
            id = "stamp_wood_frog",
            number = 4,
            name = "Frosty Wood Frog",
            scientificName = "Lithobates sylvaticus",
            rarity = StampRarity.COMMON,
            habitat = "Northern Forests",
            funFact = "Survives freezing solid in winter using natural sugar antifreeze, then thaws out in spring!",
            bodyColorHex = 0xFFB8764C,
            accentColorHex = 0xFF4D2B1B,
            bellyColorHex = 0xFFFBE9D8,
            eyeColorHex = 0xFFE3A857,
            backdrop = StampBackdrop.AUTUMN_CANOPY,
            marking = StampMarking.SMOOTH
        ),
        FrogStamp(
            id = "stamp_leopard_frog",
            number = 5,
            name = "Leopard Frog",
            scientificName = "Lithobates pipiens",
            rarity = StampRarity.COMMON,
            habitat = "Grassy Wetlands",
            funFact = "Named for its bold oval spots—and it can leap more than 10 times its own body length!",
            bodyColorHex = 0xFF56B368,
            accentColorHex = 0xFF214429,
            bellyColorHex = 0xFFF5FBE8,
            eyeColorHex = 0xFFF4D35E,
            backdrop = StampBackdrop.WOODLAND_MOSS,
            marking = StampMarking.LEOPARD_SPOTS
        ),
        FrogStamp(
            id = "stamp_garden_toad",
            number = 6,
            name = "Garden Toad",
            scientificName = "Bufo bufo",
            rarity = StampRarity.COMMON,
            habitat = "Cosy Woodland Gardens",
            funFact = "Prefers walking slowly to hopping and can gobble dozens of garden slugs in one night!",
            bodyColorHex = 0xFFA67B5B,
            accentColorHex = 0xFF5D3F2A,
            bellyColorHex = 0xFFF1E3CF,
            eyeColorHex = 0xFFE76F51,
            backdrop = StampBackdrop.WOODLAND_MOSS,
            marking = StampMarking.WARTY_MOSS
        ),

        // === RARE (10 iconic real frogs: #7-#12 original + #24-#27) ===
        FrogStamp(
            id = "stamp_red_eyed_tree",
            number = 7,
            name = "Red-Eyed Tree Frog",
            scientificName = "Agalychnis callidryas",
            rarity = StampRarity.RARE,
            habitat = "Central American Canopy",
            funFact = "Flashes its bright scarlet eyes and neon blue sides to startle predators at night!",
            bodyColorHex = 0xFF2FD65B,
            accentColorHex = 0xFF279AF1,
            bellyColorHex = 0xFFFFF3B0,
            eyeColorHex = 0xFFE63946,
            backdrop = StampBackdrop.RAINFOREST_LEAF,
            marking = StampMarking.RED_EYED_STRIPES
        ),
        FrogStamp(
            id = "stamp_blue_dart",
            number = 8,
            name = "Blue Poison Dart Frog",
            scientificName = "Dendrobates tinctorius azureus",
            rarity = StampRarity.RARE,
            habitat = "Suriname Rainforest",
            funFact = "Every single frog has its own unique pattern of ink-black spots, just like fingerprints!",
            bodyColorHex = 0xFF2B6CF6,
            accentColorHex = 0xFF101B3B,
            bellyColorHex = 0xFF7CB8FF,
            eyeColorHex = 0xFF1C2541,
            backdrop = StampBackdrop.RAINFOREST_LEAF,
            marking = StampMarking.POISON_SPOTS
        ),
        FrogStamp(
            id = "stamp_glass_frog",
            number = 9,
            name = "Crystal Glass Frog",
            scientificName = "Hyalinobatrachium fleischmanni",
            rarity = StampRarity.RARE,
            habitat = "Misty Cloud Forests",
            funFact = "Its tummy skin is see-through like glass—you can even spot its tiny beating heart!",
            bodyColorHex = 0xFF7BE8A8,
            accentColorHex = 0xFFD9FFF0,
            bellyColorHex = 0xFFE5FFF5,
            eyeColorHex = 0xFFFFE66D,
            backdrop = StampBackdrop.CRYSTAL_STREAM,
            marking = StampMarking.GLASS_HEART
        ),
        FrogStamp(
            id = "stamp_pacman_horned",
            number = 10,
            name = "Pacman Horned Frog",
            scientificName = "Ceratophrys cranwelli",
            rarity = StampRarity.RARE,
            habitat = "South American Grasslands",
            funFact = "Round as a pancake with little eyebrow horns and a giant mouth—it loves burrowing in moss!",
            bodyColorHex = 0xFF8BD450,
            accentColorHex = 0xFFD97724,
            bellyColorHex = 0xFFFFF3CC,
            eyeColorHex = 0xFFF4A261,
            backdrop = StampBackdrop.WOODLAND_MOSS,
            marking = StampMarking.HORNED_BROW
        ),
        FrogStamp(
            id = "stamp_tomato_frog",
            number = 11,
            name = "Madagascar Tomato Frog",
            scientificName = "Dyscophus antongilii",
            rarity = StampRarity.RARE,
            habitat = "Madagascar Swamps",
            funFact = "When surprised, it puffs up like a bright red balloon to look way too big to eat!",
            bodyColorHex = 0xFFE8483C,
            accentColorHex = 0xFFFF9F1C,
            bellyColorHex = 0xFFFFEAD2,
            eyeColorHex = 0xFFFFD166,
            backdrop = StampBackdrop.TROPICAL_MIST,
            marking = StampMarking.BRIGHT_TOMATO
        ),
        FrogStamp(
            id = "stamp_flying_frog",
            number = 12,
            name = "Wallace's Flying Frog",
            scientificName = "Rhacophorus nigropalmatus",
            rarity = StampRarity.RARE,
            habitat = "Borneo Treetops",
            funFact = "Spreads huge webbed feet like parachutes to glide up to 15 metres from tree to tree!",
            bodyColorHex = 0xFF33B864,
            accentColorHex = 0xFFFFB703,
            bellyColorHex = 0xFFFCFAC2,
            eyeColorHex = 0xFFFDF0D5,
            backdrop = StampBackdrop.RAINFOREST_LEAF,
            marking = StampMarking.GLIDING_WEBBED
        ),

        // === EPIC (10 extraordinary real frogs: #13-#17 original + #28-#32) ===
        FrogStamp(
            id = "stamp_golden_poison",
            number = 13,
            name = "Golden Poison Frog",
            scientificName = "Phyllobates terribilis",
            rarity = StampRarity.EPIC,
            habitat = "Colombian Rainforest",
            funFact = "No bigger than a paperclip, its dazzling gold colour warns predators to stay well away!",
            bodyColorHex = 0xFFFFC300,
            accentColorHex = 0xFFFF7B00,
            bellyColorHex = 0xFFFFF4B8,
            eyeColorHex = 0xFF1D1E2C,
            backdrop = StampBackdrop.TROPICAL_MIST,
            marking = StampMarking.GOLDEN_GLOW
        ),
        FrogStamp(
            id = "stamp_desert_rain",
            number = 14,
            name = "Desert Rain Frog",
            scientificName = "Breviceps macrops",
            rarity = StampRarity.EPIC,
            habitat = "Namibian Sand Dunes",
            funFact = "Looks like a grumpy sand-covered dumpling and lets out an adorable squeaky-toy battle cry!",
            bodyColorHex = 0xFFE2B986,
            accentColorHex = 0xFFB07D4F,
            bellyColorHex = 0xFFF9EBD7,
            eyeColorHex = 0xFF2B2D42,
            backdrop = StampBackdrop.DESERT_DUNES,
            marking = StampMarking.GRUMPY_SAND
        ),
        FrogStamp(
            id = "stamp_vietnamese_mossy",
            number = 15,
            name = "Vietnamese Mossy Frog",
            scientificName = "Theloderma corticale",
            rarity = StampRarity.EPIC,
            habitat = "Flooded Mountain Caves",
            funFact = "Master of disguise—its bumpy emerald-and-black skin looks exactly like a tuft of wet moss!",
            bodyColorHex = 0xFF2D8A56,
            accentColorHex = 0xFF1A3A2A,
            bellyColorHex = 0xFF8AC99B,
            eyeColorHex = 0xFF9EF01A,
            backdrop = StampBackdrop.CRYSTAL_STREAM,
            marking = StampMarking.MOSS_CAMO
        ),
        FrogStamp(
            id = "stamp_purple_indian",
            number = 16,
            name = "Indian Purple Frog",
            scientificName = "Nasikabatrachus sahyadrensis",
            rarity = StampRarity.EPIC,
            habitat = "Western Ghats Burrows",
            funFact = "A living fossil with a tiny pointed snout that spends almost the whole year underground!",
            bodyColorHex = 0xFF7B4EC9,
            accentColorHex = 0xFF472580,
            bellyColorHex = 0xFFCDB4F7,
            eyeColorHex = 0xFF1D1A39,
            backdrop = StampBackdrop.TROPICAL_MIST,
            marking = StampMarking.PURPLE_NOSE
        ),
        FrogStamp(
            id = "stamp_amazon_milk",
            number = 17,
            name = "Amazon Milk Frog",
            scientificName = "Trachycephalus resinifictrix",
            rarity = StampRarity.EPIC,
            habitat = "Amazon River Canopy",
            funFact = "Sports cool mint-blue and chocolate bands, with golden eyes shaped like tiny plus signs!",
            bodyColorHex = 0xFF9AD9E6,
            accentColorHex = 0xFF5C4033,
            bellyColorHex = 0xFFF2FCFF,
            eyeColorHex = 0xFFFFCA3A,
            backdrop = StampBackdrop.RAINFOREST_LEAF,
            marking = StampMarking.MILK_BANDS
        ),

        // === MYTHIC (7 ultra-rare legends: #18-#20 original + #33-#36) ===
        FrogStamp(
            id = "stamp_golden_toad",
            number = 18,
            name = "Monteverde Golden Toad",
            scientificName = "Incilius periglenes",
            rarity = StampRarity.MYTHIC,
            habitat = "Misty Cloud Forest Peaks",
            funFact = "A legendary real frog once called the 'jewel of the cloud forest' for its glowing sunset-orange shine!",
            bodyColorHex = 0xFFFF8C00,
            accentColorHex = 0xFFFFE14D,
            bellyColorHex = 0xFFFFF3B0,
            eyeColorHex = 0xFF2B1B00,
            backdrop = StampBackdrop.ROYAL_PALACE,
            marking = StampMarking.GOLDEN_GLOW,
            isRealSpecies = true
        ),
        FrogStamp(
            id = "stamp_starlight_crystal",
            number = 19,
            name = "Starlight Crystal Frog",
            scientificName = "Hyla caelestis",
            rarity = StampRarity.MYTHIC,
            habitat = "Midnight Lily Nebula",
            funFact = "Mythic Pond Legend! Said to leap across shooting stars and sprinkle maths magic on the pond.",
            bodyColorHex = 0xFF5E60CE,
            accentColorHex = 0xFF64DFDF,
            bellyColorHex = 0xFFE0FBFC,
            eyeColorHex = 0xFFFFE66D,
            backdrop = StampBackdrop.STARLIGHT_SKY,
            marking = StampMarking.COSMIC_STARS,
            isRealSpecies = false
        ),
        FrogStamp(
            id = "stamp_emperor_pond",
            number = 20,
            name = "Emperor Lily Frog",
            scientificName = "Rana imperator",
            rarity = StampRarity.MYTHIC,
            habitat = "Golden Lotus Throne",
            funFact = "Mythic Pond Royalty! Crowned ruler of every lily pad in Froggy Blitz—only the luckiest explorers find this stamp!",
            bodyColorHex = 0xFF169859,
            accentColorHex = 0xFFFFCA3A,
            bellyColorHex = 0xFFFFF6D6,
            eyeColorHex = 0xFFFFD166,
            backdrop = StampBackdrop.ROYAL_PALACE,
            marking = StampMarking.ROYAL_CROWN,
            isRealSpecies = false
        ),

        // === NEW COMMON STAMPS (#21-#23) ===
        FrogStamp(
            id = "stamp_whites_tree",
            number = 21,
            name = "White's Dumpy Tree Frog",
            scientificName = "Litoria caerulea",
            rarity = StampRarity.COMMON,
            habitat = "Australian Rainforests",
            funFact = "Famous for its chubby smiling face and waxy turquoise-green skin that locks in moisture!",
            bodyColorHex = 0xFF3FB998,
            accentColorHex = 0xFF1D7A66,
            bellyColorHex = 0xFFE8FFF7,
            eyeColorHex = 0xFFEAB308,
            backdrop = StampBackdrop.BAMBOO_GROVE,
            marking = StampMarking.SMOOTH
        ),
        FrogStamp(
            id = "stamp_spring_peeper",
            number = 22,
            name = "Spring Peeper",
            scientificName = "Pseudacris crucifer",
            rarity = StampRarity.COMMON,
            habitat = "Springtime Marshes",
            funFact = "Barely the size of a paperclip, its cheerful high-pitched 'peep!' announces the arrival of spring!",
            bodyColorHex = 0xFFC59668,
            accentColorHex = 0xFF6B4226,
            bellyColorHex = 0xFFFFF3E0,
            eyeColorHex = 0xFFD99B26,
            backdrop = StampBackdrop.AUTUMN_CANOPY,
            marking = StampMarking.LEOPARD_SPOTS
        ),
        FrogStamp(
            id = "stamp_pacific_chorus",
            number = 23,
            name = "Pacific Chorus Frog",
            scientificName = "Pseudacris regilla",
            rarity = StampRarity.COMMON,
            habitat = "Pacific Coastal Creeks",
            funFact = "This is the real Hollywood frog behind the famous 'ribbit-ribbit' sound heard in movies!",
            bodyColorHex = 0xFF64B852,
            accentColorHex = 0xFF284F24,
            bellyColorHex = 0xFFF4FBE4,
            eyeColorHex = 0xFFEBC14B,
            backdrop = StampBackdrop.CRYSTAL_STREAM,
            marking = StampMarking.SMOOTH
        ),

        // === NEW RARE STAMPS (#24-#27) ===
        FrogStamp(
            id = "stamp_strawberry_dart",
            number = 24,
            name = "Strawberry Dart Frog",
            scientificName = "Oophaga pumilio",
            rarity = StampRarity.RARE,
            habitat = "Costa Rican Rainforest",
            funFact = "Nicknamed the 'Blue Jeans Frog' for its ruby-red body and bright denim-blue hind legs!",
            bodyColorHex = 0xFFE63946,
            accentColorHex = 0xFF2563EB,
            bellyColorHex = 0xFFFFB5A7,
            eyeColorHex = 0xFF141824,
            backdrop = StampBackdrop.RAINFOREST_LEAF,
            marking = StampMarking.STRAWBERRY_JEANS
        ),
        FrogStamp(
            id = "stamp_bumblebee_dart",
            number = 25,
            name = "Bumblebee Poison Frog",
            scientificName = "Dendrobates leucomelas",
            rarity = StampRarity.RARE,
            habitat = "Venezuelan Highland Forest",
            funFact = "Unlike most frogs, it sings a musical bird-like trill while showing off its bee-yellow stripes!",
            bodyColorHex = 0xFFFFC914,
            accentColorHex = 0xFF18181B,
            bellyColorHex = 0xFFFFF3B0,
            eyeColorHex = 0xFF18181B,
            backdrop = StampBackdrop.TROPICAL_MIST,
            marking = StampMarking.BUMBLEBEE_BANDS
        ),
        FrogStamp(
            id = "stamp_goliath_frog",
            number = 26,
            name = "African Goliath Frog",
            scientificName = "Conraua goliath",
            rarity = StampRarity.RARE,
            habitat = "Cameroon Waterfall Rivers",
            funFact = "The biggest frog on Earth—as heavy as a house cat, and it even builds tiny stone nests for tadpoles!",
            bodyColorHex = 0xFF5D7A44,
            accentColorHex = 0xFF334725,
            bellyColorHex = 0xFFEFE6C8,
            eyeColorHex = 0xFFE0A43B,
            backdrop = StampBackdrop.CRYSTAL_STREAM,
            marking = StampMarking.WARTY_MOSS
        ),
        FrogStamp(
            id = "stamp_malaysian_leaf",
            number = 27,
            name = "Malaysian Leaf Frog",
            scientificName = "Megophrys nasuta",
            rarity = StampRarity.RARE,
            habitat = "Borneo Forest Floor",
            funFact = "Has pointed leaf-shaped projections above its eyes and nose so it vanishes completely in fallen leaves!",
            bodyColorHex = 0xFFA46A3E,
            accentColorHex = 0xFF59331A,
            bellyColorHex = 0xFFEBD2B8,
            eyeColorHex = 0xFFD97706,
            backdrop = StampBackdrop.AUTUMN_CANOPY,
            marking = StampMarking.LEAF_CAMO_HORN
        ),

        // === NEW EPIC STAMPS (#28-#32) ===
        FrogStamp(
            id = "stamp_black_rain",
            number = 28,
            name = "Black Rain Frog",
            scientificName = "Breviceps fuscus",
            rarity = StampRarity.EPIC,
            habitat = "South African Mountain Slopes",
            funFact = "A famously grumpy little avocado-shaped frog that puffs up like a pebble when disturbed!",
            bodyColorHex = 0xFF3B363C,
            accentColorHex = 0xFF1F1C21,
            bellyColorHex = 0xFF7B737D,
            eyeColorHex = 0xFF1A1A24,
            backdrop = StampBackdrop.VOLCANIC_BASALT,
            marking = StampMarking.GRUMPY_SAND
        ),
        FrogStamp(
            id = "stamp_harlequin_toad",
            number = 29,
            name = "Clown Harlequin Toad",
            scientificName = "Atelopus varius",
            rarity = StampRarity.EPIC,
            habitat = "Cloud Forest Streams",
            funFact = "Painted in bold neon yellow, crimson, and ink-black swirls—it waves its tiny hands to say hello!",
            bodyColorHex = 0xFF1E1E28,
            accentColorHex = 0xFFFFD60A,
            bellyColorHex = 0xFFFF595E,
            eyeColorHex = 0xFFFFCA3A,
            backdrop = StampBackdrop.TROPICAL_MIST,
            marking = StampMarking.HARLEQUIN_SPLASH
        ),
        FrogStamp(
            id = "stamp_pumpkin_toadlet",
            number = 30,
            name = "Fluorescent Pumpkin Toadlet",
            scientificName = "Brachycephalus ephippium",
            rarity = StampRarity.EPIC,
            habitat = "Brazilian Atlantic Forest",
            funFact = "Smaller than a fingernail and bright tangerine—its bony skull even glows neon blue under UV light!",
            bodyColorHex = 0xFFFF6D00,
            accentColorHex = 0xFFFFB703,
            bellyColorHex = 0xFFFFE0B2,
            eyeColorHex = 0xFF1A1412,
            backdrop = StampBackdrop.AUTUMN_CANOPY,
            marking = StampMarking.GOLDEN_GLOW
        ),
        FrogStamp(
            id = "stamp_surinam_horned",
            number = 31,
            name = "Ornate Horned Frog",
            scientificName = "Ceratophrys ornata",
            rarity = StampRarity.EPIC,
            habitat = "Argentine Pampas",
            funFact = "Wears a vibrant emerald, ruby, and amber patchwork pattern with bold pointed brow crests!",
            bodyColorHex = 0xFF38A169,
            accentColorHex = 0xFFC53030,
            bellyColorHex = 0xFFFFF5D6,
            eyeColorHex = 0xFFFFB703,
            backdrop = StampBackdrop.WOODLAND_MOSS,
            marking = StampMarking.HORNED_BROW
        ),
        FrogStamp(
            id = "stamp_starry_reed",
            number = 32,
            name = "Starry Night Reed Frog",
            scientificName = "Heterixalus alboguttatus",
            rarity = StampRarity.EPIC,
            habitat = "Madagascar Reeds",
            funFact = "Velvety midnight-slate back sprinkled with bright golden-amber dots like a tiny starry night!",
            bodyColorHex = 0xFF282E42,
            accentColorHex = 0xFFFFB703,
            bellyColorHex = 0xFFE2E8F0,
            eyeColorHex = 0xFFFFD166,
            backdrop = StampBackdrop.STARLIGHT_SKY,
            marking = StampMarking.POISON_SPOTS
        ),

        // === NEW MYTHIC STAMPS (#33-#36) ===
        FrogStamp(
            id = "stamp_koi_lotus",
            number = 33,
            name = "Imperial Koi Lotus Frog",
            scientificName = "Rana nishikigoi",
            rarity = StampRarity.MYTHIC,
            habitat = "Sacred Sakura Koi Sanctuary",
            funFact = "Mythic Pond Legend! Painted like a prized vermilion-and-pearl koi swimming beneath falling cherry blossoms.",
            bodyColorHex = 0xFFFFFBF2,
            accentColorHex = 0xFFE63946,
            bellyColorHex = 0xFFFFF0D9,
            eyeColorHex = 0xFFFFB703,
            backdrop = StampBackdrop.BAMBOO_GROVE,
            marking = StampMarking.KOI_CALICO,
            isRealSpecies = false
        ),
        FrogStamp(
            id = "stamp_aurora_glass",
            number = 34,
            name = "Aurora Glass Frog",
            scientificName = "Hyalinobatrachium aurora",
            rarity = StampRarity.MYTHIC,
            habitat = "Northern Starlight Glacier",
            funFact = "Mythic Pond Legend! Shimmers with ribbons of turquoise, violet, and mint light like the Northern Lights!",
            bodyColorHex = 0xFF48CAE4,
            accentColorHex = 0xFFA78BFA,
            bellyColorHex = 0xFFE0FBFC,
            eyeColorHex = 0xFF80FFDB,
            backdrop = StampBackdrop.AURORA_GLACIER,
            marking = StampMarking.AURORA_PRISM,
            isRealSpecies = false
        ),
        FrogStamp(
            id = "stamp_jade_dragon",
            number = 35,
            name = "Celestial Jade Dragon Frog",
            scientificName = "Theloderma draconis",
            rarity = StampRarity.MYTHIC,
            habitat = "Cloud Peak Bamboo Temple",
            funFact = "Mythic Pond Legend! Guarded by sculpted imperial jade scales and twin golden dragon crests!",
            bodyColorHex = 0xFF0F9D6E,
            accentColorHex = 0xFFFFCA3A,
            bellyColorHex = 0xFFD1FAE5,
            eyeColorHex = 0xFFFFE57F,
            backdrop = StampBackdrop.BAMBOO_GROVE,
            marking = StampMarking.JADE_DRAGON,
            isRealSpecies = false
        ),
        FrogStamp(
            id = "stamp_solar_phoenix",
            number = 36,
            name = "Solar Phoenix Sunfrog",
            scientificName = "Phyllobates solis",
            rarity = StampRarity.MYTHIC,
            habitat = "Sunlit Volcanic Caldera",
            funFact = "Mythic Pond Legend! Radiates golden solar flares and sparks with every heroic maths leap!",
            bodyColorHex = 0xFFF94144,
            accentColorHex = 0xFFFFCA3A,
            bellyColorHex = 0xFFFFF3B0,
            eyeColorHex = 0xFFFFE66D,
            backdrop = StampBackdrop.VOLCANIC_BASALT,
            marking = StampMarking.SOLAR_PHOENIX,
            isRealSpecies = false
        )
    )

    private val mapById = all.associateBy { it.id }
    private val mapByRarity: Map<StampRarity, List<FrogStamp>> = all.groupBy { it.rarity }

    fun byId(id: String): FrogStamp? = mapById[id]

    fun byRarity(rarity: StampRarity): List<FrogStamp> = mapByRarity[rarity].orEmpty()

    /**
     * Rolls a FrogStamp respecting rarity weights. Within the chosen rarity tier, slightly favors
     * uncollected stamps so students keep discovering new frogs, while duplicates remain possible.
     */
    fun rollStamp(
        ownedStampIds: Set<String> = emptySet(),
        boostedRarity: Boolean = false,
        rng: Random = Random.Default
    ): FrogStamp {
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
        val pool = byRarity(pickedRarity)
        val unownedInTier = pool.filter { it.id !in ownedStampIds }
        // 75% bias toward an uncollected frog in the rolled tier so collections feel rewarding
        val candidates = if (unownedInTier.isNotEmpty() && rng.nextFloat() < 0.75f) unownedInTier else pool
        return candidates[rng.nextInt(candidates.size)]
    }
}
