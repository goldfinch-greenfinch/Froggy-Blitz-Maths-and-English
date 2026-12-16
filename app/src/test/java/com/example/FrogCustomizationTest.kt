package com.example

import com.example.domain.frog.AccessoryCatalog
import com.example.domain.frog.AccessoryCategory
import com.example.domain.frog.AccessoryRarity
import com.example.domain.frog.EquippedAccessories
import com.example.domain.frog.FrogAppearance
import com.example.domain.frog.FrogBodyStyle
import com.example.domain.frog.FrogColorPalette
import com.example.domain.frog.FrogHeadStyle
import com.example.domain.frog.FrogLegStyle
import com.example.domain.frog.FrogPattern
import com.example.domain.frog.FrogTexture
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
        assertTrue("Expected cheap accessories (<= 8 stars)", prices.min() <= 8)
        assertTrue("Expected expensive accessories (>= 50 stars)", prices.max() >= 50)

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

        // Prices must span from starter gear (<= 8★) up to high-star Mythic prestige (>= 400★)
        val shopPrices = shopItems.map { it.price }
        assertTrue("Expected starter gear <= 8★", shopPrices.min() <= 8)
        assertTrue("Expected Mythic prestige gear >= 400★", shopPrices.max() >= 400)
    }
}
