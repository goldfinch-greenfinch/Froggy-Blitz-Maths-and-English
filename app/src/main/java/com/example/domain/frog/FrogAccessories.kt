package com.example.domain.frog

import com.example.domain.gamification.SeasonalCalendar
import com.example.domain.gamification.SeasonalEvent
import kotlin.random.Random

enum class AccessoryCategory(val label: String) {
    HEADGEAR("Headgear"),
    EYEWEAR("Eyewear"),
    NECKWEAR("Neckwear"),
    BACK("Back Gear"),
    HELD("Held Item")
}

enum class AccessoryRarity(
    val tier: Int,
    val label: String,
    val tierTitle: String,
    val badgeColorHex: Long,
    val textColorHex: Long,
    val borderHex: Long,
    val glowHex: Long
) {
    COMMON(
        tier = 1,
        label = "Common",
        tierTitle = "Tier 1 • Pond Basics",
        badgeColorHex = 0xFFD6F7E2,
        textColorHex = 0xFF0A5C34,
        borderHex = 0xFF56B87F,
        glowHex = 0xFFE9FBF0
    ),
    UNCOMMON(
        tier = 2,
        label = "Uncommon",
        tierTitle = "Tier 2 • Explorer Gear",
        badgeColorHex = 0xFFD6F3FA,
        textColorHex = 0xFF095169,
        borderHex = 0xFF2FA8CC,
        glowHex = 0xFFE8FAFF
    ),
    RARE(
        tier = 3,
        label = "Rare",
        tierTitle = "Tier 3 • Champion Gear",
        badgeColorHex = 0xFFECE7FF,
        textColorHex = 0xFF4B2FD4,
        borderHex = 0xFF8C6EFF,
        glowHex = 0xFFF4F0FF
    ),
    EPIC(
        tier = 4,
        label = "Epic",
        tierTitle = "Tier 4 • Masterwork",
        badgeColorHex = 0xFFFFE0F0,
        textColorHex = 0xFF8F1D58,
        borderHex = 0xFFE0578A,
        glowHex = 0xFFFFF0F7
    ),
    LEGENDARY(
        tier = 5,
        label = "Legendary",
        tierTitle = "Tier 5 • Royal Relic",
        badgeColorHex = 0xFFFFF0C2,
        textColorHex = 0xFF8A4B00,
        borderHex = 0xFFFFB703,
        glowHex = 0xFFFFF9E2
    ),
    MYTHIC(
        tier = 6,
        label = "Mythic",
        tierTitle = "Tier 6 • Celestial Prestige",
        badgeColorHex = 0xFF1E1B4B,
        textColorHex = 0xFFFFE66D,
        borderHex = 0xFF64DFDF,
        glowHex = 0xFF312E81
    )
}

data class FrogAccessory(
    val id: String,
    val name: String,
    val category: AccessoryCategory,
    val price: Int,
    val rarity: AccessoryRarity,
    val description: String,
    val isSetBonusExclusive: Boolean = false,
    val seasonalEvent: SeasonalEvent? = null
)

/**
 * Holds at most ONE equipped accessory per [AccessoryCategory].
 */
data class EquippedAccessories(
    val slots: Map<AccessoryCategory, String> = emptyMap()
) {
    fun accessoryIdFor(category: AccessoryCategory): String? = slots[category]

    fun accessoryFor(category: AccessoryCategory): FrogAccessory? =
        slots[category]?.let { AccessoryCatalog.byId(it) }

    fun isEquipped(accessoryId: String): Boolean = slots.values.contains(accessoryId)

    /**
     * Enforces 1 accessory per category: equipping an item automatically replaces
     * any other item currently worn in the same category.
     */
    fun withEquipped(accessory: FrogAccessory): EquippedAccessories =
        copy(slots = slots + (accessory.category to accessory.id))

    fun toggle(accessory: FrogAccessory): EquippedAccessories =
        if (slots[accessory.category] == accessory.id) {
            withoutCategory(accessory.category)
        } else {
            withEquipped(accessory)
        }

    fun withoutCategory(category: AccessoryCategory): EquippedAccessories =
        copy(slots = slots - category)

    fun serialize(): String =
        slots.entries
            .sortedBy { it.key.ordinal }
            .joinToString(";") { (cat, id) -> "${cat.name}=$id" }

    companion object {
        val EMPTY = EquippedAccessories()

        fun deserialize(raw: String?): EquippedAccessories {
            if (raw.isNullOrBlank()) return EMPTY
            val map = mutableMapOf<AccessoryCategory, String>()
            raw.split(";").forEach { entry ->
                val idx = entry.indexOf('=')
                if (idx > 0) {
                    val cat = runCatching { AccessoryCategory.valueOf(entry.substring(0, idx)) }.getOrNull()
                    val accId = entry.substring(idx + 1).trim()
                    if (cat != null && accId.isNotEmpty() && AccessoryCatalog.byId(accId)?.category == cat) {
                        map[cat] = accId
                    }
                }
            }
            return EquippedAccessories(map)
        }
    }
}

object AccessoryCatalog {

    const val STARS_PER_LEVEL = 1
    const val STARS_PER_ACHIEVEMENT = 5
    const val LEVELS_PER_SHOP_OFFER = 10
    const val SHOP_SLOT_COUNT = 4

    val all: List<FrogAccessory> = listOf(
        // ==================== HEADGEAR (12 shop + 1 exclusive) ====================
        FrogAccessory(
            id = "head_lily_hat",
            name = "Lily Pad Hat",
            category = AccessoryCategory.HEADGEAR,
            price = 15,
            rarity = AccessoryRarity.COMMON,
            description = "A cosy green lily pad hat for sunny pond days."
        ),
        FrogAccessory(
            id = "head_leaf_sprout",
            name = "Twin Sprout",
            category = AccessoryCategory.HEADGEAR,
            price = 20,
            rarity = AccessoryRarity.COMMON,
            description = "Two bouncy little spring leaves right on top!"
        ),
        FrogAccessory(
            id = "head_daisy_flower",
            name = "Pond Daisy",
            category = AccessoryCategory.HEADGEAR,
            price = 35,
            rarity = AccessoryRarity.COMMON,
            description = "A cheerful blooming pond flower."
        ),
        FrogAccessory(
            id = "head_party_hat",
            name = "Confetti Party Hat",
            category = AccessoryCategory.HEADGEAR,
            price = 75,
            rarity = AccessoryRarity.UNCOMMON,
            description = "Striped birthday cone with a fluffy golden pom-pom."
        ),
        FrogAccessory(
            id = "head_wizard_hat",
            name = "Starry Wizard Hat",
            category = AccessoryCategory.HEADGEAR,
            price = 200,
            rarity = AccessoryRarity.RARE,
            description = "Enchanted indigo hat twinkling with maths stars."
        ),
        FrogAccessory(
            id = "head_viking_helm",
            name = "Pond Knight Helm",
            category = AccessoryCategory.HEADGEAR,
            price = 210,
            rarity = AccessoryRarity.RARE,
            description = "Brave gleaming helmet with curved ivory horns."
        ),
        FrogAccessory(
            id = "head_royal_crown",
            name = "Golden Frog Crown",
            category = AccessoryCategory.HEADGEAR,
            price = 450,
            rarity = AccessoryRarity.EPIC,
            description = "A sparkling ruby-studded crown fit for Frog Royalty."
        ),
        FrogAccessory(
            id = "head_samurai_kabuto",
            name = "Shogun Kabuto Helm",
            category = AccessoryCategory.HEADGEAR,
            price = 480,
            rarity = AccessoryRarity.EPIC,
            description = "Crimson-and-gold frog shogun helmet with a gleaming crescent crest!"
        ),
        FrogAccessory(
            id = "head_ice_tiara",
            name = "Frost Crystal Tiara",
            category = AccessoryCategory.HEADGEAR,
            price = 775,
            rarity = AccessoryRarity.LEGENDARY,
            description = "Shimmering sapphire-and-diamond icicle diadem with twinkling frost sparkles."
        ),
        FrogAccessory(
            id = "head_cyber_helm",
            name = "Mecha Cyber Helm",
            category = AccessoryCategory.HEADGEAR,
            price = 975,
            rarity = AccessoryRarity.LEGENDARY,
            description = "Futuristic titanium helmet with glowing neon cyan energy fins!"
        ),
        FrogAccessory(
            id = "head_celestial_halo",
            name = "Astral Orbit Halo",
            category = AccessoryCategory.HEADGEAR,
            price = 1900,
            rarity = AccessoryRarity.MYTHIC,
            description = "Floating celestial golden halo with orbiting crescent moons & stardust!"
        ),
        FrogAccessory(
            id = "head_emperor_diamond_crown",
            name = "Sovereign Diamond Crown",
            category = AccessoryCategory.HEADGEAR,
            price = 2400,
            rarity = AccessoryRarity.MYTHIC,
            description = "Ultimate platinum-and-diamond lotus crown pulsing with prismatic light!"
        ),

        // ==================== EYEWEAR (10 shop) ====================
        FrogAccessory(
            id = "eye_round_specs",
            name = "Clever Specs",
            category = AccessoryCategory.EYEWEAR,
            price = 25,
            rarity = AccessoryRarity.COMMON,
            description = "Smart round spectacles for speedy thinkers."
        ),
        FrogAccessory(
            id = "eye_heart_glasses",
            name = "Rosy Heart Specs",
            category = AccessoryCategory.EYEWEAR,
            price = 45,
            rarity = AccessoryRarity.COMMON,
            description = "Sweet pink heart-shaped frames."
        ),
        FrogAccessory(
            id = "eye_cool_shades",
            name = "Cool Pond Shades",
            category = AccessoryCategory.EYEWEAR,
            price = 80,
            rarity = AccessoryRarity.UNCOMMON,
            description = "Classic dark sunglasses with a sunny glint."
        ),
        FrogAccessory(
            id = "eye_pirate_patch",
            name = "Pirate Eyepatch",
            category = AccessoryCategory.EYEWEAR,
            price = 110,
            rarity = AccessoryRarity.UNCOMMON,
            description = "Ahoy! Ready to hunt for sunken pond treasure."
        ),
        FrogAccessory(
            id = "eye_star_shades",
            name = "Rockstar Shades",
            category = AccessoryCategory.EYEWEAR,
            price = 170,
            rarity = AccessoryRarity.RARE,
            description = "Dazzling golden star-shaped superstar glasses!"
        ),
        FrogAccessory(
            id = "eye_golden_monocle",
            name = "Royal Monocle",
            category = AccessoryCategory.EYEWEAR,
            price = 340,
            rarity = AccessoryRarity.EPIC,
            description = "Fancy golden monocle with a trailing chain."
        ),
        FrogAccessory(
            id = "eye_steampunk_goggles",
            name = "Clockwork Goggles",
            category = AccessoryCategory.EYEWEAR,
            price = 400,
            rarity = AccessoryRarity.EPIC,
            description = "Polished brass aviator goggles with spinning copper gears & emerald lenses!"
        ),
        FrogAccessory(
            id = "eye_prism_visor",
            name = "Cyber Prism Visor",
            category = AccessoryCategory.EYEWEAR,
            price = 825,
            rarity = AccessoryRarity.LEGENDARY,
            description = "Sleek holographic neon visor with a sweeping rainbow light beam!"
        ),
        FrogAccessory(
            id = "eye_diamond_lorgnette",
            name = "Imperial Diamond Shades",
            category = AccessoryCategory.EYEWEAR,
            price = 1450,
            rarity = AccessoryRarity.MYTHIC,
            description = "Faceted crystal-cut designer shades encrusted with spun gold & diamonds!"
        ),
        FrogAccessory(
            id = "eye_galaxy_shades",
            name = "Nebula Starlight Shades",
            category = AccessoryCategory.EYEWEAR,
            price = 2050,
            rarity = AccessoryRarity.MYTHIC,
            description = "Deep-space cosmic lenses sparkling with live swirling galaxies & stars!"
        ),

        // ==================== NECKWEAR (10 shop + 1 exclusive) ====================
        FrogAccessory(
            id = "neck_polka_bow",
            name = "Polka Bow Tie",
            category = AccessoryCategory.NECKWEAR,
            price = 20,
            rarity = AccessoryRarity.COMMON,
            description = "Dapper spotted bow tie for smart frogs."
        ),
        FrogAccessory(
            id = "neck_red_bandana",
            name = "Explorer Bandana",
            category = AccessoryCategory.NECKWEAR,
            price = 30,
            rarity = AccessoryRarity.COMMON,
            description = "Adventure-ready coral kerchief tied neat."
        ),
        FrogAccessory(
            id = "neck_cozy_scarf",
            name = "Striped Scarf",
            category = AccessoryCategory.NECKWEAR,
            price = 90,
            rarity = AccessoryRarity.UNCOMMON,
            description = "Snuggly knitted scarf with cosy stripes."
        ),
        FrogAccessory(
            id = "neck_daisy_lei",
            name = "Flower Garland",
            category = AccessoryCategory.NECKWEAR,
            price = 100,
            rarity = AccessoryRarity.UNCOMMON,
            description = "Colourful ring of tropical pond blossoms."
        ),
        FrogAccessory(
            id = "neck_gold_medal",
            name = "Champion Medal",
            category = AccessoryCategory.NECKWEAR,
            price = 180,
            rarity = AccessoryRarity.RARE,
            description = "Gleaming gold medal on a sky-blue ribbon."
        ),
        FrogAccessory(
            id = "neck_royal_ruff",
            name = "Gemmed Royal Collar",
            category = AccessoryCategory.NECKWEAR,
            price = 370,
            rarity = AccessoryRarity.EPIC,
            description = "Velvet royal collar clasped with an emerald gem."
        ),
        FrogAccessory(
            id = "neck_emerald_pearls",
            name = "Imperial Pearl Necklace",
            category = AccessoryCategory.NECKWEAR,
            price = 420,
            rarity = AccessoryRarity.EPIC,
            description = "Lustrous pond pearls clasped with a faceted royal emerald pendant."
        ),
        FrogAccessory(
            id = "neck_dragon_amulet",
            name = "Golden Dragon Amulet",
            category = AccessoryCategory.NECKWEAR,
            price = 875,
            rarity = AccessoryRarity.LEGENDARY,
            description = "Sculpted golden dragon torque cradling a pulsing ruby fire-heart!"
        ),
        FrogAccessory(
            id = "neck_astral_mantle",
            name = "Celestial Star Mantle",
            category = AccessoryCategory.NECKWEAR,
            price = 1600,
            rarity = AccessoryRarity.MYTHIC,
            description = "Iridescent midnight-cosmos collar laced with gold filigree & orbiting stars!"
        ),
        FrogAccessory(
            id = "neck_sovereign_regalia",
            name = "Grand Sovereign Collar",
            category = AccessoryCategory.NECKWEAR,
            price = 2150,
            rarity = AccessoryRarity.MYTHIC,
            description = "Royal velvet-and-ermine collar crowned with a blinding diamond starburst!"
        ),

        // ==================== BACK GEAR (10 shop + 1 exclusive) ====================
        FrogAccessory(
            id = "back_leaf_pack",
            name = "Leaf Backpack",
            category = AccessoryCategory.BACK,
            price = 35,
            rarity = AccessoryRarity.COMMON,
            description = "Handy green adventurer pack for pond snacks."
        ),
        FrogAccessory(
            id = "back_butterfly_wings",
            name = "Butterfly Wings",
            category = AccessoryCategory.BACK,
            price = 130,
            rarity = AccessoryRarity.UNCOMMON,
            description = "Fluttery lilac and amber fairy wings!"
        ),
        FrogAccessory(
            id = "back_hero_cape",
            name = "Super Hero Cape",
            category = AccessoryCategory.BACK,
            price = 190,
            rarity = AccessoryRarity.RARE,
            description = "Flowing crimson cape for super-fast maths hops."
        ),
        FrogAccessory(
            id = "back_jetpack",
            name = "Rocket Jetpack",
            category = AccessoryCategory.BACK,
            price = 260,
            rarity = AccessoryRarity.RARE,
            description = "Twin silver thrusters with bright star sparks!"
        ),
        FrogAccessory(
            id = "back_dragon_wings",
            name = "Emerald Dragon Wings",
            category = AccessoryCategory.BACK,
            price = 540,
            rarity = AccessoryRarity.EPIC,
            description = "Majestic soaring emerald and gold dragon wings."
        ),
        FrogAccessory(
            id = "back_clockwork_wings",
            name = "Steampunk Brass Wings",
            category = AccessoryCategory.BACK,
            price = 560,
            rarity = AccessoryRarity.EPIC,
            description = "Articulated bronze mechanical wings with spinning clockwork gears!"
        ),
        FrogAccessory(
            id = "back_frost_wings",
            name = "Glacial Crystal Wings",
            category = AccessoryCategory.BACK,
            price = 925,
            rarity = AccessoryRarity.LEGENDARY,
            description = "Faceted ice-diamond fairy wings shimmering with drifting snow motes!"
        ),
        FrogAccessory(
            id = "back_phoenix_wings",
            name = "Solar Phoenix Wings",
            category = AccessoryCategory.BACK,
            price = 1150,
            rarity = AccessoryRarity.LEGENDARY,
            description = "Blazing multi-layered fire-feather wings radiating glowing ember sparks!"
        ),
        FrogAccessory(
            id = "back_galaxy_cloak",
            name = "Starlight Nebula Cloak",
            category = AccessoryCategory.BACK,
            price = 1950,
            rarity = AccessoryRarity.MYTHIC,
            description = "Billowing royal midnight-space cape glittering with twinkling constellations!"
        ),
        FrogAccessory(
            id = "back_seraph_sunburst",
            name = "Celestial Sunburst Wings",
            category = AccessoryCategory.BACK,
            price = 2500,
            rarity = AccessoryRarity.MYTHIC,
            description = "Radiant golden-prismatic seraphic wings with a spinning solar halo wheel!"
        ),

        // ==================== HELD ITEMS (10 shop + 1 exclusive) ====================
        FrogAccessory(
            id = "held_lollipop",
            name = "Swirl Lollipop",
            category = AccessoryCategory.HELD,
            price = 25,
            rarity = AccessoryRarity.COMMON,
            description = "Sweet rainbow-swirl treat on a stick."
        ),
        FrogAccessory(
            id = "held_bubble_wand",
            name = "Bubble Wand",
            category = AccessoryCategory.HELD,
            price = 30,
            rarity = AccessoryRarity.COMMON,
            description = "Blows shimmering pond bubbles everywhere!"
        ),
        FrogAccessory(
            id = "held_leaf_umbrella",
            name = "Leaf Umbrella",
            category = AccessoryCategory.HELD,
            price = 100,
            rarity = AccessoryRarity.UNCOMMON,
            description = "Keeps rain off while hopping across lily pads."
        ),
        FrogAccessory(
            id = "held_wooden_sword",
            name = "Knight's Sword",
            category = AccessoryCategory.HELD,
            price = 120,
            rarity = AccessoryRarity.UNCOMMON,
            description = "Playful wooden sword with a golden hilt."
        ),
        FrogAccessory(
            id = "held_magic_wand",
            name = "Star Magic Wand",
            category = AccessoryCategory.HELD,
            price = 220,
            rarity = AccessoryRarity.RARE,
            description = "Casts sparkling maths spells with a golden star."
        ),
        FrogAccessory(
            id = "held_rainbow_sceptre",
            name = "Rainbow Sceptre",
            category = AccessoryCategory.HELD,
            price = 510,
            rarity = AccessoryRarity.EPIC,
            description = "Prismatic crystal orb staff radiating pond magic!"
        ),
        FrogAccessory(
            id = "held_crystal_trident",
            name = "Abyssal Crystal Trident",
            category = AccessoryCategory.HELD,
            price = 575,
            rarity = AccessoryRarity.EPIC,
            description = "Gleaming aquamarine sea-king trident sparkling with ocean pearls!"
        ),
        FrogAccessory(
            id = "held_dragon_staff",
            name = "Ember Dragon Staff",
            category = AccessoryCategory.HELD,
            price = 1025,
            rarity = AccessoryRarity.LEGENDARY,
            description = "Obsidian-and-gold dragon staff crowned with a flickering fire orb!"
        ),
        FrogAccessory(
            id = "held_astral_orrery",
            name = "Celestial Orrery Staff",
            category = AccessoryCategory.HELD,
            price = 1750,
            rarity = AccessoryRarity.MYTHIC,
            description = "Spinning golden astronomical rings with orbiting miniature planets!"
        ),
        FrogAccessory(
            id = "held_imperial_sceptre",
            name = "Grand Diamond Sceptre",
            category = AccessoryCategory.HELD,
            price = 2600,
            rarity = AccessoryRarity.MYTHIC,
            description = "The rarest treasure of the pond—platinum sceptre crowned with a prismatic diamond!"
        ),

        // ==================== STAMP SET BONUS EXCLUSIVES (4) ====================
        FrogAccessory(
            id = "head_lily_crown",
            name = "Lotus Garland Crown",
            category = AccessoryCategory.HEADGEAR,
            price = 225,
            rarity = AccessoryRarity.RARE,
            description = "Exclusive Common Stamp Set reward! Woven pond leaves & lotus blooms.",
            isSetBonusExclusive = true
        ),
        FrogAccessory(
            id = "neck_explorer_compass",
            name = "Golden Pond Compass",
            category = AccessoryCategory.NECKWEAR,
            price = 275,
            rarity = AccessoryRarity.EPIC,
            description = "Exclusive Rare Stamp Set reward! Points straight to hidden frogs.",
            isSetBonusExclusive = true
        ),
        FrogAccessory(
            id = "back_biolum_wings",
            name = "Firefly Glow Wings",
            category = AccessoryCategory.BACK,
            price = 700,
            rarity = AccessoryRarity.LEGENDARY,
            description = "Exclusive Epic Stamp Set reward! Luminous turquoise fairy-pond wings.",
            isSetBonusExclusive = true
        ),
        FrogAccessory(
            id = "held_starlight_lantern",
            name = "Starlight Lotus Lantern",
            category = AccessoryCategory.HELD,
            price = 1250,
            rarity = AccessoryRarity.MYTHIC,
            description = "Exclusive Mythic Stamp Set reward! Glowing celestial blossom lantern.",
            isSetBonusExclusive = true
        ),

        // ==================== UK SEASONAL ACCESSORIES (15: 3 per season) ====================
        // --- Valentine's Day (Feb) ---
        FrogAccessory(
            id = "head_cupid_heart_crown",
            name = "Cupid Heart Crown",
            category = AccessoryCategory.HEADGEAR,
            price = 45,
            rarity = AccessoryRarity.UNCOMMON,
            description = "Valentine's special! Rosy gold headband topped with ruby hearts.",
            seasonalEvent = SeasonalEvent.VALENTINES
        ),
        FrogAccessory(
            id = "back_cupid_wings",
            name = "Cupid Feather Wings",
            category = AccessoryCategory.BACK,
            price = 65,
            rarity = AccessoryRarity.UNCOMMON,
            description = "Valentine's special! Fluffy blush-white angel wings.",
            seasonalEvent = SeasonalEvent.VALENTINES
        ),
        FrogAccessory(
            id = "held_rose_bouquet",
            name = "Pond Rose Bouquet",
            category = AccessoryCategory.HELD,
            price = 40,
            rarity = AccessoryRarity.COMMON,
            description = "Valentine's special! Tied bunch of velvet red roses.",
            seasonalEvent = SeasonalEvent.VALENTINES
        ),

        // --- Easter Spring (Mar–Apr) ---
        FrogAccessory(
            id = "head_easter_bunny_ears",
            name = "Floppy Bunny Ears",
            category = AccessoryCategory.HEADGEAR,
            price = 40,
            rarity = AccessoryRarity.COMMON,
            description = "Easter special! Soft spring bunny ears with pink satin lining.",
            seasonalEvent = SeasonalEvent.EASTER
        ),
        FrogAccessory(
            id = "neck_spring_ribbon",
            name = "Daffodil Bow Collar",
            category = AccessoryCategory.NECKWEAR,
            price = 45,
            rarity = AccessoryRarity.UNCOMMON,
            description = "Easter special! Pastel meadow ribbon with a bright daffodil.",
            seasonalEvent = SeasonalEvent.EASTER
        ),
        FrogAccessory(
            id = "held_easter_egg_basket",
            name = "Painted Egg Basket",
            category = AccessoryCategory.HELD,
            price = 55,
            rarity = AccessoryRarity.UNCOMMON,
            description = "Easter special! Woven basket brimming with colourful Easter eggs.",
            seasonalEvent = SeasonalEvent.EASTER
        ),

        // --- Heart-aversary (End of June) ---
        FrogAccessory(
            id = "head_heart_aversary_tiara",
            name = "Heart-aversary Tiara",
            category = AccessoryCategory.HEADGEAR,
            price = 50,
            rarity = AccessoryRarity.UNCOMMON,
            description = "End-of-June Heart-aversary special! Radiant twin-heart golden tiara.",
            seasonalEvent = SeasonalEvent.HEART_AVERSARY
        ),
        FrogAccessory(
            id = "eye_heart_aversary_glitter",
            name = "Twin-Heart Shades",
            category = AccessoryCategory.EYEWEAR,
            price = 55,
            rarity = AccessoryRarity.UNCOMMON,
            description = "Heart-aversary special! Golden-rimmed coral heart shades with sparkle.",
            seasonalEvent = SeasonalEvent.HEART_AVERSARY
        ),
        FrogAccessory(
            id = "held_heart_balloon",
            name = "Heart-aversary Balloon",
            category = AccessoryCategory.HELD,
            price = 40,
            rarity = AccessoryRarity.COMMON,
            description = "Heart-aversary special! Floating ruby-and-gold celebration heart balloon!",
            seasonalEvent = SeasonalEvent.HEART_AVERSARY
        ),

        // --- Halloween (Oct) ---
        FrogAccessory(
            id = "head_pumpkin_witch_hat",
            name = "Spooky Witch Hat",
            category = AccessoryCategory.HEADGEAR,
            price = 45,
            rarity = AccessoryRarity.UNCOMMON,
            description = "Halloween special! Midnight witch hat with a bright pumpkin buckle.",
            seasonalEvent = SeasonalEvent.HALLOWEEN
        ),
        FrogAccessory(
            id = "back_spooky_bat_wings",
            name = "Velvet Bat Wings",
            category = AccessoryCategory.BACK,
            price = 60,
            rarity = AccessoryRarity.UNCOMMON,
            description = "Halloween special! Flappy twilight-purple bat wings!",
            seasonalEvent = SeasonalEvent.HALLOWEEN
        ),
        FrogAccessory(
            id = "held_jack_lantern",
            name = "Glowing Pumpkin Bucket",
            category = AccessoryCategory.HELD,
            price = 40,
            rarity = AccessoryRarity.COMMON,
            description = "Halloween special! Friendly grinning jack-o'-lantern trick-or-treat pail.",
            seasonalEvent = SeasonalEvent.HALLOWEEN
        ),

        // --- Christmas (Dec) ---
        FrogAccessory(
            id = "head_santa_frog_hat",
            name = "Festive Santa Hat",
            category = AccessoryCategory.HEADGEAR,
            price = 40,
            rarity = AccessoryRarity.COMMON,
            description = "Christmas special! Cosy crimson velvet hat with a fluffy white bobble.",
            seasonalEvent = SeasonalEvent.CHRISTMAS
        ),
        FrogAccessory(
            id = "neck_holly_bell_scarf",
            name = "Holly & Bell Scarf",
            category = AccessoryCategory.NECKWEAR,
            price = 50,
            rarity = AccessoryRarity.UNCOMMON,
            description = "Christmas special! Evergreen scarf pinned with holly berries & a gold bell.",
            seasonalEvent = SeasonalEvent.CHRISTMAS
        ),
        FrogAccessory(
            id = "held_candy_cane",
            name = "Peppermint Candy Cane",
            category = AccessoryCategory.HELD,
            price = 45,
            rarity = AccessoryRarity.UNCOMMON,
            description = "Christmas special! Giant red-and-white striped festive candy cane!",
            seasonalEvent = SeasonalEvent.CHRISTMAS
        )
    )

    private val mapById = all.associateBy { it.id }
    private val mapByCategory: Map<AccessoryCategory, List<FrogAccessory>> =
        AccessoryCategory.entries.associateWith { cat ->
            all.filter { it.category == cat }.sortedBy { it.price }
        }

    fun byId(id: String): FrogAccessory? = mapById[id]

    fun byCategory(category: AccessoryCategory): List<FrogAccessory> =
        mapByCategory[category].orEmpty()

    fun parseOwnedIds(raw: String?): Set<String> {
        if (raw.isNullOrBlank()) return emptySet()
        return raw.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() && mapById.containsKey(it) }
            .toSet()
    }

    fun serializeOwnedIds(ids: Set<String>): String =
        ids.filter { mapById.containsKey(it) }.sorted().joinToString(",")

    /**
     * Progressive shop rarity ceiling scaled across the 5,000-level Maths & English combined journey
     * so early shops offer achievable pond basics while rarer prestige gear unlocks deeper in the journey.
     */
    fun maxShopRarityForLevels(levelsCompleted: Int): AccessoryRarity = when {
        levelsCompleted < 300 -> AccessoryRarity.UNCOMMON
        levelsCompleted < 1000 -> AccessoryRarity.RARE
        levelsCompleted < 2200 -> AccessoryRarity.EPIC
        levelsCompleted < 3500 -> AccessoryRarity.LEGENDARY
        else -> AccessoryRarity.MYTHIC
    }

    private fun shopWeightForRarity(rarity: AccessoryRarity): Int = when (rarity) {
        AccessoryRarity.COMMON -> 38
        AccessoryRarity.UNCOMMON -> 28
        AccessoryRarity.RARE -> 17
        AccessoryRarity.EPIC -> 10
        AccessoryRarity.LEGENDARY -> 5
        AccessoryRarity.MYTHIC -> 2
    }

    fun seasonalAccessoriesFor(season: SeasonalEvent): List<FrogAccessory> =
        if (!season.isActiveHoliday) emptyList() else all.filter { it.seasonalEvent == season }

    /**
     * Rolls up to [count] (default 4) unowned shop accessories using progressive level gating,
     * rarity weights, and active UK seasonal highlights so festive gear shines in season!
     */
    fun rollShopItems(
        ownedIds: Set<String>,
        count: Int = SHOP_SLOT_COUNT,
        levelsCompleted: Int = Int.MAX_VALUE,
        rng: Random = Random.Default,
        activeSeason: SeasonalEvent = SeasonalCalendar.currentSeason()
    ): List<FrogAccessory> {
        val allUnowned = all.filter { item ->
            item.id !in ownedIds &&
                !item.isSetBonusExclusive &&
                (item.seasonalEvent == null || item.seasonalEvent == activeSeason)
        }
        if (allUnowned.isEmpty() || count <= 0) return emptyList()

        val maxTier = maxShopRarityForLevels(levelsCompleted).tier
        val pool = allUnowned.filter { it.rarity.tier <= maxTier }.toMutableList()

        // If unlocked tiers have fewer items left than [count], expand upward one tier at a time
        if (pool.size < count) {
            for (nextTier in (maxTier + 1)..AccessoryRarity.MYTHIC.tier) {
                if (pool.size >= count) break
                pool.addAll(allUnowned.filter { it.rarity.tier == nextTier })
            }
        }

        val picked = mutableListOf<FrogAccessory>()

        // During a UK seasonal event, guarantee 1 unowned in-season festive item if available!
        if (activeSeason.isActiveHoliday) {
            val seasonalPool = pool.filter { it.seasonalEvent == activeSeason }
            if (seasonalPool.isNotEmpty()) {
                val seasonalPick = seasonalPool[rng.nextInt(seasonalPool.size)]
                picked.add(seasonalPick)
                pool.remove(seasonalPick)
            }
        }

        // Guarantee at least one achievable starter item on early shop visits
        if (levelsCompleted < 300 && picked.size < count) {
            val starterCommons = pool.filter { it.rarity == AccessoryRarity.COMMON }
            if (starterCommons.isNotEmpty()) {
                val starterPick = starterCommons[rng.nextInt(starterCommons.size)]
                picked.add(starterPick)
                pool.remove(starterPick)
            }
        }

        // Weighted sampling without replacement so higher-tier items appear more rarely
        while (picked.size < count && pool.isNotEmpty()) {
            val totalWeight = pool.sumOf { item ->
                val base = shopWeightForRarity(item.rarity)
                if (item.seasonalEvent == activeSeason && activeSeason.isActiveHoliday) base * 3 else base
            }
            var roll = rng.nextInt(totalWeight)
            var chosenIndex = pool.lastIndex
            for (i in pool.indices) {
                val base = shopWeightForRarity(pool[i].rarity)
                val w = if (pool[i].seasonalEvent == activeSeason && activeSeason.isActiveHoliday) base * 3 else base
                if (roll < w) {
                    chosenIndex = i
                    break
                }
                roll -= w
            }
            picked.add(pool.removeAt(chosenIndex))
        }

        return picked.shuffled(rng)
    }
}
