package com.example

import com.example.domain.curriculum.CurriculumRegistry
import com.example.domain.engine.AnswerMatcher
import com.example.domain.frog.AccessoryCatalog
import com.example.domain.frog.AccessoryCategory
import com.example.domain.gamification.FrogStampCatalog
import com.example.domain.gamification.PondCollectibleCatalog
import com.example.domain.gamification.StampRarity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AnswerMatcherTest {

    @Test
    fun answersMatch_normalizesWhitespaceAndCurlyApostrophes() {
        assertTrue(AnswerMatcher.answersMatch("  it’s   sunny ", "it's sunny"))
        assertTrue(AnswerMatcher.answersMatch("London", "london", caseSensitive = false))
        assertFalse(AnswerMatcher.answersMatch("london", "London", caseSensitive = true))
    }

    @Test
    fun answersMatch_handlesNumericEquivalence() {
        assertTrue(AnswerMatcher.answersMatch("3.50", "3.5"))
        assertTrue(AnswerMatcher.answersMatch("0.5", ".5"))
        assertFalse(AnswerMatcher.answersMatch("3.51", "3.5"))
    }

    @Test
    fun shouldAutoSubmitKeypad_doesNotPrematurelySubmitIncompleteDecimalOrNegative() {
        assertFalse(AnswerMatcher.shouldAutoSubmitKeypad("", "5"))
        assertFalse(AnswerMatcher.shouldAutoSubmitKeypad("-", "-5"))
        assertFalse(AnswerMatcher.shouldAutoSubmitKeypad("0.", "0.5"))
        assertFalse(AnswerMatcher.shouldAutoSubmitKeypad("3.", "3"))
        assertTrue(AnswerMatcher.shouldAutoSubmitKeypad("0.5", "0.5"))
        assertTrue(AnswerMatcher.shouldAutoSubmitKeypad("5", "5"))
        assertTrue(AnswerMatcher.shouldAutoSubmitKeypad("12", "15"))
        assertFalse(AnswerMatcher.shouldAutoSubmitKeypad("1", "15"))
    }

    @Test
    fun precomputedCatalogLookupsMatchFullLists() {
        for (category in AccessoryCategory.entries) {
            val expected = AccessoryCatalog.all.filter { it.category == category }.sortedBy { it.price }
            assertEquals(expected, AccessoryCatalog.byCategory(category))
        }

        for (rarity in StampRarity.entries) {
            val expected = FrogStampCatalog.all.filter { it.rarity == rarity }
            assertEquals(expected, FrogStampCatalog.byRarity(rarity))
        }

        for (critter in PondCollectibleCatalog.critters) {
            assertEquals(critter, PondCollectibleCatalog.critterById(critter.id))
            assertEquals(critter, PondCollectibleCatalog.byId(critter.id))
        }
        for (biome in PondCollectibleCatalog.biomes) {
            assertEquals(biome, PondCollectibleCatalog.biomeById(biome.id))
        }
        for (skin in PondCollectibleCatalog.skins) {
            assertEquals(skin, PondCollectibleCatalog.skinById(skin.id))
        }
        assertNull(PondCollectibleCatalog.skinById(null))
        assertNull(PondCollectibleCatalog.critterById("nonexistent_id"))

        for (achievement in CurriculumRegistry.achievements) {
            assertNotNull(CurriculumRegistry.achievementById(achievement.id))
            assertEquals(achievement, CurriculumRegistry.achievementById(achievement.id))
        }
        assertNull(CurriculumRegistry.achievementById("nonexistent_achievement"))
    }
}
