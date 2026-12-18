package com.example

import com.example.domain.frog.AccessoryCatalog
import com.example.domain.frog.AccessoryCategory
import com.example.domain.frog.AccessoryRarity
import com.example.domain.frog.EquippedAccessories
import com.example.domain.frog.FrogAppearance
import com.example.domain.frog.FrogAppearanceUnlocks
import com.example.domain.frog.FrogBodyStyle
import com.example.domain.frog.FrogColorPalette
import com.example.domain.frog.FrogCustomizationTab
import com.example.domain.frog.FrogEyeStyle
import com.example.domain.frog.FrogHeadStyle
import com.example.domain.frog.FrogLegStyle
import com.example.domain.frog.FrogMouthStyle
import com.example.domain.frog.FrogPattern
import com.example.domain.frog.FrogTexture
import com.example.domain.frog.FrogTraitTier
import com.example.ui.components.FrogAnatomyRig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class FrogCustomizationTest {

    @Test
    fun `modular frog appearance round-trips cleanly through key serialization`() {
        val custom = FrogAppearance(
            head = FrogHeadStyle.HORNED_PACMAN,
            body = FrogBodyStyle.TINY_TADPOLE,
            legs = FrogLegStyle.FINNED_SWIMMER,
            color = FrogColorPalette.BERRY_PLUM,
            texture = FrogTexture.CRYSTAL,
            pattern = FrogPattern.HEART_BELLY
        )
        val encoded = custom.toKey()
        val decoded = FrogAppearance.fromKey(encoded)
        assertEquals(custom, decoded)
    }

    @Test
    fun `legacy avatar keys gracefully map to modular frog appearances`() {
        val legacyKeys = listOf("tree_frog", "dart_frog", "crown_frog", "bullfrog", "strawberry_frog", "rain_frog", "ninja_frog")
        for (key in legacyKeys) {
            val appearance = FrogAppearance.fromKey(key)
            assertTrue(appearance.toKey().startsWith("frog:v1|"))
        }
    }

    @Test
    fun `star reward constants match game rules`() {
        assertEquals(1, AccessoryCatalog.STARS_PER_LEVEL)
        assertEquals(5, AccessoryCatalog.STARS_PER_ACHIEVEMENT)
        assertEquals(10, AccessoryCatalog.LEVELS_PER_SHOP_OFFER)
        assertEquals(4, AccessoryCatalog.SHOP_SLOT_COUNT)
    }

    @Test
    fun `shop rolls 4 distinct random unowned accessories with varied scaled prices`() {
        val prices = AccessoryCatalog.all.map { it.price }
        assertTrue("Expected starter accessories (<= 20 stars)", prices.min() <= 20)
        assertTrue("Expected prestige accessories (>= 2000 stars)", prices.max() >= 2000)

        val owned = setOf("head_lily_hat", "eye_round_specs")
        val rolled = AccessoryCatalog.rollShopItems(ownedIds = owned, count = 4, rng = Random(42))
        assertEquals(4, rolled.size)
        assertEquals(4, rolled.map { it.id }.distinct().size)
        assertTrue(rolled.none { it.id in owned })
    }

    @Test
    fun `equipping accessories enforces strictly one item per category`() {
        val lilyHat = AccessoryCatalog.byId("head_lily_hat")!!
        val crown = AccessoryCatalog.byId("head_royal_crown")!!
        val shades = AccessoryCatalog.byId("eye_cool_shades")!!

        val step1 = EquippedAccessories.EMPTY.withEquipped(lilyHat)
        assertEquals("head_lily_hat", step1.accessoryIdFor(AccessoryCategory.HEADGEAR))

        // Equipping another headgear replaces the previous headgear
        val step2 = step1.withEquipped(crown)
        assertEquals("head_royal_crown", step2.accessoryIdFor(AccessoryCategory.HEADGEAR))
        assertFalse(step2.isEquipped("head_lily_hat"))
        assertTrue(step2.isEquipped("head_royal_crown"))

        // Equipping eyewear keeps headgear intact
        val step3 = step2.withEquipped(shades)
        assertEquals("head_royal_crown", step3.accessoryIdFor(AccessoryCategory.HEADGEAR))
        assertEquals("eye_cool_shades", step3.accessoryIdFor(AccessoryCategory.EYEWEAR))

        // Serialization round-trip preserves exact slots
        val deserialized = EquippedAccessories.deserialize(step3.serialize())
        assertEquals(step3, deserialized)

        // Toggling an equipped item removes it
        val step4 = step3.toggle(crown)
        assertNull(step4.accessoryIdFor(AccessoryCategory.HEADGEAR))
        assertEquals("eye_cool_shades", step4.accessoryIdFor(AccessoryCategory.EYEWEAR))
    }

    @Test
    fun `all textures including bumpy round-trip cleanly without disturbing equipped gear`() {
        val base = FrogAppearance.starterPresets.first().second
        val gear = EquippedAccessories.EMPTY
            .withEquipped(AccessoryCatalog.byId("head_wizard_hat")!!)
            .withEquipped(AccessoryCatalog.byId("back_dragon_wings")!!)
            .withEquipped(AccessoryCatalog.byId("held_magic_wand")!!)

        assertTrue(FrogTexture.entries.contains(FrogTexture.BUMPY))
        assertTrue(FrogTexture.entries.contains(FrogTexture.SCALY))
        assertTrue(FrogTexture.entries.contains(FrogTexture.FUZZY))

        for (tex in FrogTexture.entries) {
            val modified = base.copy(texture = tex)
            val decoded = FrogAppearance.fromKey(modified.toKey())
            assertEquals(tex, decoded.texture)
            assertEquals(modified, decoded)
        }

        // Equipped accessories stay completely intact across texture changes
        val restoredGear = EquippedAccessories.deserialize(gear.serialize())
        assertEquals("head_wizard_hat", restoredGear.accessoryIdFor(AccessoryCategory.HEADGEAR))
        assertEquals("back_dragon_wings", restoredGear.accessoryIdFor(AccessoryCategory.BACK))
        assertEquals("held_magic_wand", restoredGear.accessoryIdFor(AccessoryCategory.HELD))
    }

    @Test
    fun `equipment spans all six progressive tiers with expensive prestige gear across every slot`() {
        assertEquals(6, AccessoryRarity.entries.size)
        assertEquals(AccessoryCatalog.all.size, AccessoryCatalog.all.map { it.id }.toSet().size)
        assertTrue("Expected at least 50 total accessories", AccessoryCatalog.all.size >= 50)

        val shopItems = AccessoryCatalog.all.filter { !it.isSetBonusExclusive }

        // Every tier must have purchasable shop items
        AccessoryRarity.entries.forEach { rarity ->
            val items = shopItems.filter { it.rarity == rarity }
            assertTrue("Expected shop accessories in tier $rarity", items.isNotEmpty())
        }

        // Every accessory slot must include Mythic prestige gear for high-star players
        AccessoryCategory.entries.forEach { category ->
            val mythics = AccessoryCatalog.byCategory(category).filter { it.rarity == AccessoryRarity.MYTHIC }
            assertTrue("Expected Mythic prestige item in $category", mythics.isNotEmpty())
        }

        // Prices must span from starter gear (<= 20★) up to high-star Mythic prestige (>= 2000★)
        val shopPrices = shopItems.map { it.price }
        assertTrue("Expected starter gear <= 20★", shopPrices.min() <= 20)
        assertTrue("Expected Mythic prestige gear >= 2000★", shopPrices.max() >= 2000)
    }

    @Test
    fun `expanded frog customization options and presets round-trip cleanly`() {
        assertEquals(8, FrogCustomizationTab.entries.size)
        assertTrue(FrogHeadStyle.entries.size >= 13)
        assertTrue(FrogEyeStyle.entries.size >= 11)
        assertTrue(FrogMouthStyle.entries.size >= 11)
        assertTrue(FrogBodyStyle.entries.size >= 11)
        assertTrue(FrogLegStyle.entries.size >= 10)
        assertTrue(FrogColorPalette.entries.size >= 19)
        assertTrue(FrogTexture.entries.size >= 12)
        assertTrue(FrogPattern.entries.size >= 13)
        assertTrue(FrogAppearance.starterPresets.size >= 16)

        for ((_, preset) in FrogAppearance.starterPresets) {
            assertEquals(preset, FrogAppearance.fromKey(preset.toKey()))
        }

        val base = FrogAppearance.starterPresets.first().second
        for (head in FrogHeadStyle.entries) {
            val v = base.copy(head = head)
            assertEquals(v, FrogAppearance.fromKey(v.toKey()))
        }
        for (eye in FrogEyeStyle.entries) {
            val v = base.copy(eyes = eye)
            assertEquals(v, FrogAppearance.fromKey(v.toKey()))
        }
        for (mouth in FrogMouthStyle.entries) {
            val v = base.copy(mouth = mouth)
            assertEquals(v, FrogAppearance.fromKey(v.toKey()))
        }
        for (body in FrogBodyStyle.entries) {
            val v = base.copy(body = body)
            assertEquals(v, FrogAppearance.fromKey(v.toKey()))
        }
        for (leg in FrogLegStyle.entries) {
            val v = base.copy(legs = leg)
            assertEquals(v, FrogAppearance.fromKey(v.toKey()))
        }
        for (color in FrogColorPalette.entries) {
            val v = base.copy(color = color)
            assertEquals(v, FrogAppearance.fromKey(v.toKey()))
        }
        for (pat in FrogPattern.entries) {
            val v = base.copy(pattern = pat)
            assertEquals(v, FrogAppearance.fromKey(v.toKey()))
        }
    }

    @Test
    fun `legacy frog v1 keys without eyes or mouth decode with sensible species defaults`() {
        val rainLegacy = "frog:v1|head=ROUND_RAIN|body=ROUND_CHUBBY|legs=CHUBBY_STUBBY|color=SANDY_PEACH|tex=FUZZY|pat=FRECKLES"
        val decodedRain = FrogAppearance.fromKey(rainLegacy)
        assertEquals(FrogHeadStyle.ROUND_RAIN, decodedRain.head)
        assertEquals(FrogEyeStyle.BUTTON_PEBBLE, decodedRain.eyes)
        assertEquals(FrogMouthStyle.GRUMPY_POUT, decodedRain.mouth)

        val sleepyLegacy = "frog:v1|head=SLEEPY_CHILL|body=PLUMP_PEAR|legs=CLASSIC_WEBBED|color=EMERALD|tex=SMOOTH|pat=NONE"
        val decodedSleepy = FrogAppearance.fromKey(sleepyLegacy)
        assertEquals(FrogEyeStyle.SLEEPY_ZEN, decodedSleepy.eyes)
        assertEquals(FrogMouthStyle.HAPPY_SMILE, decodedSleepy.mouth)
    }

    @Test
    fun `anatomy rig produces safe in-bounds accessory anchors for every head and body combination`() {
        val canvasSize = 200f
        for (head in FrogHeadStyle.entries) {
            for (body in FrogBodyStyle.entries) {
                val frog = FrogAppearance(head = head, body = body)
                val metrics = FrogAnatomyRig.compute(frog, ox = 0f, oyShifted = 0f, s = canvasSize)
                val a = metrics.anchors

                // Headgear sits cleanly above eye level with canvas headroom for crowns/hats
                assertTrue(
                    "headTopY out of bounds for $head/$body: ${a.headTopY}",
                    a.headTopY in (0.18f * canvasSize)..(0.32f * canvasSize)
                )
                assertTrue(
                    "headTopY must be above eyeY for $head/$body",
                    a.headTopY < a.eyeY
                )
                assertTrue(
                    "eyeY must be above neckY for $head/$body",
                    a.eyeY < a.neckY
                )

                // Eye spread fits dual-lens glasses cleanly without nose-bridge collision
                assertTrue(
                    "eyeSpreadX out of bounds for $head/$body: ${a.eyeSpreadX}",
                    a.eyeSpreadX in (0.10f * canvasSize)..(0.16f * canvasSize)
                )

                // Head and neck scales stay well-proportioned across extreme silhouettes
                assertTrue(
                    "headWidthScale out of bounds for $head: ${a.headWidthScale}",
                    a.headWidthScale in 0.90f..1.10f
                )
                assertTrue(
                    "neckWidthScale out of bounds for $body: ${a.neckWidthScale}",
                    a.neckWidthScale in 0.84f..1.14f
                )

                // Held hand anchor tracks the right torso flank so held items never clip or float
                assertTrue(
                    "heldHandX out of bounds for $body: ${a.heldHandX}",
                    a.heldHandX in (0.65f * canvasSize)..(0.80f * canvasSize)
                )
                assertTrue(
                    "heldHandX should align close to right body edge for $body",
                    a.heldHandX >= metrics.bodyRect.right - 0.04f * canvasSize
                )
                assertTrue(
                    "backCenterY should sit within torso vertical range for $body",
                    a.backCenterY in metrics.bodyRect.top..metrics.bodyRect.bottom
                )
            }
        }
    }

    @Test
    fun `initial frog presets are starter-only while cooler frog traits unlock progressively`() {
        assertEquals(4, FrogAppearance.initialStarterPresets.size)
        for ((name, preset) in FrogAppearance.initialStarterPresets) {
            assertTrue(
                "Starter preset $name must be unlocked at Level 0",
                FrogAppearanceUnlocks.isAppearanceUnlocked(preset, levelsCompleted = 0)
            )
            assertEquals(0, FrogAppearanceUnlocks.requiredLevelsForAppearance(preset))
        }

        // Starter count is meaningfully limited compared to full catalog
        val starterUnlocked = FrogAppearanceUnlocks.unlockedTraitCount(0)
        assertTrue("Expected limited starter traits (18..26), got $starterUnlocked", starterUnlocked in 18..26)
        assertTrue("Expected majority of traits to unlock by playing", starterUnlocked < FrogAppearanceUnlocks.totalTraitCount / 2)

        // Cooler / more exotic traits strictly require higher levels than starter traits
        assertTrue(FrogHeadStyle.AXOLOTL_GILL.unlockLevels > FrogHeadStyle.HORNED_PACMAN.unlockLevels)
        assertTrue(FrogHeadStyle.HORNED_PACMAN.unlockLevels > FrogHeadStyle.BIG_EYED_TREE.unlockLevels)
        assertTrue(FrogTexture.BIOLUMINESCENT.unlockLevels > FrogTexture.CRYSTAL.unlockLevels)
        assertTrue(FrogTexture.CRYSTAL.unlockLevels > FrogTexture.SMOOTH.unlockLevels)
        assertTrue(FrogColorPalette.OBSIDIAN_STAR.unlockLevels > FrogColorPalette.BERRY_PLUM.unlockLevels)
        assertTrue(FrogColorPalette.BERRY_PLUM.unlockLevels > FrogColorPalette.EMERALD.unlockLevels)
        assertTrue(FrogPattern.STAR_GALAXY.unlockLevels > FrogPattern.SPOTS.unlockLevels)

        // Randomising at level 0 never returns locked traits
        val rng = Random(1234)
        repeat(100) {
            val rolled = FrogAppearanceUnlocks.randomUnlocked(levelsCompleted = 0, rng = rng)
            assertTrue(
                "randomUnlocked(0) must only choose starter traits",
                FrogAppearanceUnlocks.isAppearanceUnlocked(rolled, levelsCompleted = 0)
            )
        }

        // Preserved legacy appearance remains unlocked even at Level 0
        val legacyCool = FrogAppearance(head = FrogHeadStyle.AXOLOTL_GILL, texture = FrogTexture.BIOLUMINESCENT)
        assertFalse(FrogAppearanceUnlocks.isAppearanceUnlocked(legacyCool, levelsCompleted = 0))
        assertTrue(FrogAppearanceUnlocks.isAppearanceUnlocked(legacyCool, levelsCompleted = 0, preserved = legacyCool))
    }

    @Test
    fun `shop rolls are level-gated so early shops stay achievable and mythic gear unlocks later`() {
        val rng = Random(999)

        // At Level 10, max rarity is Uncommon and at least 1 Common starter item is guaranteed
        assertEquals(AccessoryRarity.UNCOMMON, AccessoryCatalog.maxShopRarityForLevels(10))
        repeat(200) {
            val rolled = AccessoryCatalog.rollShopItems(ownedIds = emptySet(), levelsCompleted = 10, rng = rng)
            assertEquals(4, rolled.size)
            assertTrue("Level 10 shop must never offer Rare+ gear", rolled.all { it.rarity.tier <= AccessoryRarity.UNCOMMON.tier })
            assertTrue("Level 10 shop must include at least one Common starter item", rolled.any { it.rarity == AccessoryRarity.COMMON })
        }

        // Mid-game Level 1500 unlocks up to Epic, still no Legendary/Mythic
        assertEquals(AccessoryRarity.EPIC, AccessoryCatalog.maxShopRarityForLevels(1500))
        repeat(200) {
            val rolled = AccessoryCatalog.rollShopItems(ownedIds = emptySet(), levelsCompleted = 1500, rng = rng)
            assertTrue("Level 1500 shop must not offer Legendary/Mythic", rolled.all { it.rarity.tier <= AccessoryRarity.EPIC.tier })
        }

        // Endgame Level 3600 unlocks Mythic prestige gear in shop pool
        assertEquals(AccessoryRarity.MYTHIC, AccessoryCatalog.maxShopRarityForLevels(3600))
        var sawMythic = false
        repeat(400) {
            val rolled = AccessoryCatalog.rollShopItems(ownedIds = emptySet(), levelsCompleted = 3600, rng = rng)
            if (rolled.any { it.rarity == AccessoryRarity.MYTHIC }) sawMythic = true
        }
        assertTrue("Level 3600 shop should be able to roll Mythic gear", sawMythic)
    }

    @Test
    fun `every frog customization category has genuinely unique parts and distinct proportions`() {
        // Unique display labels within every single category
        assertEquals(FrogHeadStyle.entries.size, FrogHeadStyle.entries.map { it.label }.toSet().size)
        assertEquals(FrogEyeStyle.entries.size, FrogEyeStyle.entries.map { it.label }.toSet().size)
        assertEquals(FrogMouthStyle.entries.size, FrogMouthStyle.entries.map { it.label }.toSet().size)
        assertEquals(FrogBodyStyle.entries.size, FrogBodyStyle.entries.map { it.label }.toSet().size)
        assertEquals(FrogLegStyle.entries.size, FrogLegStyle.entries.map { it.label }.toSet().size)
        assertEquals(FrogColorPalette.entries.size, FrogColorPalette.entries.map { it.label }.toSet().size)
        assertEquals(FrogTexture.entries.size, FrogTexture.entries.map { it.label }.toSet().size)
        assertEquals(FrogPattern.entries.size, FrogPattern.entries.map { it.label }.toSet().size)

        // All 16 color palettes have distinct color triples and clear visual separation
        val paletteTriples = FrogColorPalette.entries.map { Triple(it.skinHex, it.bellyHex, it.patternHex) }.toSet()
        assertEquals("Every color palette must have a unique skin/belly/pattern triple", FrogColorPalette.entries.size, paletteTriples.size)

        fun rgbDistance(c1: Long, c2: Long): Int {
            val r1 = ((c1 shr 16) and 0xFF).toInt()
            val g1 = ((c1 shr 8) and 0xFF).toInt()
            val b1 = (c1 and 0xFF).toInt()
            val r2 = ((c2 shr 16) and 0xFF).toInt()
            val g2 = ((c2 shr 8) and 0xFF).toInt()
            val b2 = (c2 and 0xFF).toInt()
            return kotlin.math.abs(r1 - r2) + kotlin.math.abs(g1 - g2) + kotlin.math.abs(b1 - b2)
        }

        val palettes = FrogColorPalette.entries
        for (i in palettes.indices) {
            for (j in i + 1 until palettes.size) {
                val p1 = palettes[i]
                val p2 = palettes[j]
                val combinedDist = rgbDistance(p1.skinHex, p2.skinHex) +
                    rgbDistance(p1.bellyHex, p2.bellyHex) / 2 +
                    rgbDistance(p1.patternHex, p2.patternHex) / 2
                assertTrue(
                    "Palettes ${p1.name} and ${p2.name} are too visually similar (dist=$combinedDist)",
                    combinedDist >= 100
                )
            }
        }

        // Every head style produces a distinct anatomical rig signature
        val canvasSize = 200f
        val headSignatures = FrogHeadStyle.entries.map { head ->
            val m = FrogAnatomyRig.compute(FrogAppearance(head = head), ox = 0f, oyShifted = 0f, s = canvasSize)
            listOf(
                (m.headRect.width * 10).toInt(),
                (m.headRect.height * 10).toInt(),
                (m.anchors.eyeY * 10).toInt(),
                (m.anchors.eyeSpreadX * 10).toInt(),
                (m.outerEyeR * 10).toInt()
            )
        }.toSet()
        assertEquals(
            "Every FrogHeadStyle should have unique head/eye rig proportions",
            FrogHeadStyle.entries.size,
            headSignatures.size
        )

        // Every body style produces a distinct anatomical rig signature
        val bodySignatures = FrogBodyStyle.entries.map { body ->
            val m = FrogAnatomyRig.compute(FrogAppearance(body = body), ox = 0f, oyShifted = 0f, s = canvasSize)
            listOf(
                (m.bodyRect.width * 10).toInt(),
                (m.bodyRect.height * 10).toInt(),
                (m.bodyRect.top * 10).toInt(),
                (m.anchors.neckWidthScale * 100).toInt(),
                (m.anchors.heldHandX * 10).toInt()
            )
        }.toSet()
        assertEquals(
            "Every FrogBodyStyle should have unique body rig proportions",
            FrogBodyStyle.entries.size,
            bodySignatures.size
        )
    }

    @Test
    fun `higher level frog parts progressively escalate highestTraitTier and highTierTraitCount`() {
        val starter = FrogAppearance()
        assertEquals(FrogTraitTier.STARTER, starter.highestTraitTier())
        assertEquals(0, starter.highTierTraitCount())

        val epicFrog = starter.copy(
            head = FrogHeadStyle.LOTUS_BLOOM,
            mouth = FrogMouthStyle.BUBBLE_BLOW
        )
        assertEquals(FrogTraitTier.EPIC, epicFrog.highestTraitTier())
        assertEquals(2, epicFrog.highTierTraitCount())

        val legendaryFrog = epicFrog.copy(
            head = FrogHeadStyle.DRAGON_CREST,
            eyes = FrogEyeStyle.SOLAR_FLARE,
            body = FrogBodyStyle.CRYSTAL_SHELL,
            legs = FrogLegStyle.CLOUD_BOUNCE
        )
        assertEquals(FrogTraitTier.LEGENDARY, legendaryFrog.highestTraitTier())
        assertEquals(5, legendaryFrog.highTierTraitCount())

        val mythicFrog = FrogAppearance(
            head = FrogHeadStyle.CELESTIAL_HALO,
            eyes = FrogEyeStyle.GALAXY_VORTEX,
            mouth = FrogMouthStyle.DRAGON_PUFF,
            body = FrogBodyStyle.ASTRAL_CLOAK,
            legs = FrogLegStyle.STARLIGHT_STEP,
            color = FrogColorPalette.SOLAR_PHOENIX,
            texture = FrogTexture.NEBULA_AURA,
            pattern = FrogPattern.SACRED_RUNES
        )
        assertEquals(FrogTraitTier.MYTHIC, mythicFrog.highestTraitTier())
        assertEquals(8, mythicFrog.highTierTraitCount())

        // Every customization category includes at least one Legendary or Mythic endgame reward
        assertTrue(FrogHeadStyle.entries.any { it.tier == FrogTraitTier.MYTHIC })
        assertTrue(FrogEyeStyle.entries.any { it.tier == FrogTraitTier.MYTHIC })
        assertTrue(FrogMouthStyle.entries.any { it.tier == FrogTraitTier.MYTHIC })
        assertTrue(FrogBodyStyle.entries.any { it.tier == FrogTraitTier.MYTHIC })
        assertTrue(FrogLegStyle.entries.any { it.tier == FrogTraitTier.MYTHIC })
        assertTrue(FrogColorPalette.entries.any { it.tier == FrogTraitTier.MYTHIC })
        assertTrue(FrogTexture.entries.any { it.tier == FrogTraitTier.MYTHIC })
        assertTrue(FrogPattern.entries.any { it.tier == FrogTraitTier.MYTHIC })

        // Final unlock caps at Level 5000 (Maths & English combined) and unlocks the entire catalog
        val maxUnlockLevel = listOf(
            FrogHeadStyle.entries.maxOf { it.unlockLevels },
            FrogEyeStyle.entries.maxOf { it.unlockLevels },
            FrogMouthStyle.entries.maxOf { it.unlockLevels },
            FrogBodyStyle.entries.maxOf { it.unlockLevels },
            FrogLegStyle.entries.maxOf { it.unlockLevels },
            FrogColorPalette.entries.maxOf { it.unlockLevels },
            FrogTexture.entries.maxOf { it.unlockLevels },
            FrogPattern.entries.maxOf { it.unlockLevels }
        ).max()
        assertEquals(5000, FrogAppearanceUnlocks.MAX_TRAIT_UNLOCK_LEVEL)
        assertEquals(5000, maxUnlockLevel)
        assertEquals(FrogAppearanceUnlocks.totalTraitCount, FrogAppearanceUnlocks.unlockedTraitCount(5000))
        assertTrue(FrogAppearanceUnlocks.unlockedTraitCount(4999) < FrogAppearanceUnlocks.totalTraitCount)
    }
}


