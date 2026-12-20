package com.example

import com.example.domain.curriculum.CurriculumRegistry
import com.example.domain.curriculum.Subject
import com.example.domain.gamification.WorldEncounter
import com.example.ui.dev.DevEncounterPreset
import com.example.ui.dev.DevEnvironment
import com.example.ui.dev.DevQaMode
import com.example.ui.dev.DevSamplerViewModel
import com.example.ui.dev.DevSubjectFilter
import com.example.ui.dev.DevVisualPreset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class DevSamplerTest {

    @Test
    fun devToolsBlockedOnPlayStoreOrReleaseOrRealDevice() {
        assertFalse(DevEnvironment.evaluateAccess(isDebugBuild = false, isPlayStoreInstall = true, isEmulator = false))
        assertFalse(DevEnvironment.evaluateAccess(isDebugBuild = false, isPlayStoreInstall = false, isEmulator = true))
        assertFalse(DevEnvironment.evaluateAccess(isDebugBuild = true, isPlayStoreInstall = true, isEmulator = true))
        assertFalse(DevEnvironment.evaluateAccess(isDebugBuild = true, isPlayStoreInstall = false, isEmulator = false))
        assertTrue(DevEnvironment.evaluateAccess(isDebugBuild = true, isPlayStoreInstall = false, isEmulator = true))
    }

    @Test
    fun emulatorDetectionRecognisesEmulatorsAndRejectsRealDevices() {
        // Android Emulator (ranchu / sdk_gphone)
        assertTrue(
            DevEnvironment.isEmulatorProperties(
                fingerprint = "google/sdk_gphone64_x86_64/emu64xa:15/AP31/12345:userdebug/dev-keys",
                model = "sdk_gphone64_x86_64",
                manufacturer = "Google",
                brand = "google",
                device = "emu64xa",
                product = "sdk_gphone64_x86_64",
                hardware = "ranchu",
                board = "goldfish_x86_64"
            )
        )
        // Cuttlefish cloud emulator
        assertTrue(
            DevEnvironment.isEmulatorProperties(
                fingerprint = "google/aosp_cf_x86_64_phone/vsoc_x86_64:14/AP2A/999:userdebug/test-keys",
                model = "Cuttlefish x86_64 phone",
                manufacturer = "Google",
                brand = "Android",
                device = "vsoc_x86_64",
                product = "cf_x86_64_phone",
                hardware = "cutf_cvm",
                board = "cutf"
            )
        )
        // Physical Pixel phone
        assertFalse(
            DevEnvironment.isEmulatorProperties(
                fingerprint = "google/shiba/shiba:15/AP3A.241005.015/123456:user/release-keys",
                model = "Pixel 8",
                manufacturer = "Google",
                brand = "google",
                device = "shiba",
                product = "shiba",
                hardware = "shiba",
                board = "shiba"
            )
        )
        // Physical Samsung phone
        assertFalse(
            DevEnvironment.isEmulatorProperties(
                fingerprint = "samsung/e3qxxx/e3q:14/UP1A.231005.007/S928BXXU:user/release-keys",
                model = "SM-S928B",
                manufacturer = "samsung",
                brand = "samsung",
                device = "e3q",
                product = "e3qxxx",
                hardware = "qcom",
                board = "pineapple"
            )
        )
    }

    @Test
    fun samplerQueueCoversEveryMathsAndEnglishCategorySequentially() {
        val maths = DevSamplerViewModel.categoriesForFilter(DevSubjectFilter.MATHS)
        val english = DevSamplerViewModel.categoriesForFilter(DevSubjectFilter.ENGLISH)
        val all = DevSamplerViewModel.categoriesForFilter(DevSubjectFilter.ALL)

        assertEquals(CurriculumRegistry.categories.size, maths.size)
        assertEquals(CurriculumRegistry.englishCategories.size, english.size)
        assertEquals(maths.size + english.size, all.size)
        assertTrue(maths.all { it.subject == Subject.MATHS })
        assertTrue(english.all { it.subject == Subject.ENGLISH })
        assertEquals(all.size, all.map { it.id }.toSet().size)
    }

    @Test
    fun samplerGeneratesValidQuestionForEveryMathsAndEnglishCategory() {
        val rng = Random(42)
        val allCategories = DevSamplerViewModel.categoriesForFilter(DevSubjectFilter.ALL)
        for (category in allCategories) {
            val question = DevSamplerViewModel.sampleCategoryQuestion(
                categoryId = category.id,
                fixedLevel = null,
                rng = rng
            )
            assertEquals("Category mismatch for ${category.id}", category.id, question.categoryId)
            assertTrue("Blank prompt for ${category.id}", question.prompt.isNotBlank())
            assertTrue("Blank answer for ${category.id}", question.correctAnswer.isNotBlank())
            assertTrue("Level out of range for ${category.id}", question.level in 1..5)
        }
    }

    @Test
    fun devQaEncountersExcludePlinkoAndVisualsCoverStampBookAndOverlays() {
        assertEquals(listOf(DevQaMode.CATEGORIES, DevQaMode.ENCOUNTERS, DevQaMode.VISUALS), DevQaMode.entries)

        val encounters = DevEncounterPreset.entries
        assertEquals(17, encounters.size)
        assertTrue(DevEncounterPreset.FLY_FRENZY in encounters)
        assertTrue(DevEncounterPreset.FROGSPAWN_DEFENCE in encounters)
        assertTrue(DevEncounterPreset.TADPOLE_DASH in encounters)
        assertTrue(DevEncounterPreset.CROAK_CHORUS in encounters)
        assertTrue(DevEncounterPreset.BIRTHDAY_BALLOON_POP in encounters)
        assertTrue(DevEncounterPreset.SEASONAL_CHRISTMAS in encounters)
        assertTrue(DevEncounterPreset.SEASONAL_EASTER in encounters)
        assertTrue(DevEncounterPreset.SEASONAL_VALENTINES in encounters)
        assertTrue(DevEncounterPreset.SEASONAL_HEART_AVERSARY in encounters)
        assertTrue(DevEncounterPreset.SEASONAL_HALLOWEEN in encounters)
        assertTrue(DevEncounterPreset.SEASONAL_CHRISTMAS.createFreshEncounter() is WorldEncounter.SeasonalSurprise)
        assertTrue(DevEncounterPreset.SEASONAL_EASTER.createFreshEncounter() is WorldEncounter.SeasonalSurprise)
        assertTrue(DevEncounterPreset.SEASONAL_VALENTINES.createFreshEncounter() is WorldEncounter.SeasonalSurprise)
        assertTrue(DevEncounterPreset.SEASONAL_HEART_AVERSARY.createFreshEncounter() is WorldEncounter.SeasonalSurprise)
        assertTrue(DevEncounterPreset.SEASONAL_HALLOWEEN.createFreshEncounter() is WorldEncounter.SeasonalSurprise)
        assertTrue(DevEncounterPreset.BIRTHDAY_BALLOON_POP.createFreshBirthday() != null)
        assertTrue(encounters.none { it.name.contains("PLINKO", ignoreCase = true) })
        encounters.forEach { preset ->
            assertTrue(preset.title.isNotBlank())
            preset.createFreshEncounter()
        }

        val visuals = DevVisualPreset.entries
        assertEquals(34, visuals.size)
        visuals.forEach { preset ->
            assertTrue("Blank title for ${preset.name}", preset.title.isNotBlank())
            assertTrue("Blank subtitle for ${preset.name}", preset.subtitle.isNotBlank())
            assertTrue("Blank badgeTag for ${preset.name}", preset.badgeTag.isNotBlank())
        }
        assertTrue(DevVisualPreset.UNLOCK_PET_FOOD_OVERLAY in visuals)
        assertTrue(DevVisualPreset.UNLOCK_FROG_ACCESSORY_OVERLAY in visuals)
        assertTrue(DevVisualPreset.UNLOCK_FROG_SKIN_OVERLAY in visuals)
        assertTrue(DevVisualPreset.UNLOCK_POND_BIOME_OVERLAY in visuals)
        assertTrue(DevVisualPreset.UNLOCK_FROG_LOOK_TRAIT_OVERLAY in visuals)
        assertTrue(DevVisualPreset.UNLOCK_PET_HATCH_OVERLAY in visuals)
        assertTrue(DevVisualPreset.DAILY_BONUS_MODAL in visuals)
        assertTrue(DevVisualPreset.SEASONAL_EVENTS_SHOWCASE in visuals)
        assertTrue(DevVisualPreset.STAMP_BOOK_FULL in visuals)
        assertTrue(DevVisualPreset.STAMP_BOOK_PARTIAL in visuals)
        assertTrue(DevVisualPreset.ALL_STAMPS_GALLERY in visuals)
        assertTrue(DevVisualPreset.STAMP_REVEAL_MYTHIC in visuals)
        assertTrue(DevVisualPreset.SET_BONUS_MYTHIC in visuals)
        assertTrue(DevVisualPreset.ACHIEVEMENT_STAMP_REVEAL in visuals)
        assertTrue(DevVisualPreset.SHOP_MILESTONE_OVERLAY in visuals)
        assertTrue(DevVisualPreset.POND_BIOMES_AND_CRITTERS in visuals)
        assertTrue(
            DevVisualPreset.POND_BIOMES_AND_CRITTERS.title.contains("16 Pets") &&
                DevVisualPreset.POND_BIOMES_AND_CRITTERS.subtitle.contains("16 pets unlocked", ignoreCase = true)
        )
        assertTrue(DevVisualPreset.ACCESSORIES_AND_SKINS in visuals)
        assertTrue(DevVisualPreset.SCREEN_DAILY_REWARD in visuals)
        assertTrue(DevVisualPreset.SCREEN_HOME in visuals)
        assertTrue(DevVisualPreset.SCREEN_STATS in visuals)
    }
}
