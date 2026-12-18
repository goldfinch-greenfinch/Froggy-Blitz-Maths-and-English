package com.example

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.view.View
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.example.data.local.CategoryProgressEntity
import com.example.data.local.ChildProfileEntity
import com.example.data.local.CollectedStampEntity
import com.example.data.local.SessionRecordEntity
import com.example.data.local.UnlockedAchievementEntity
import com.example.data.local.parsedEquippedAccessories
import com.example.data.local.resolvedActiveBiome
import com.example.data.local.resolvedFrogAppearance
import com.example.domain.curriculum.CurriculumRegistry
import com.example.domain.curriculum.EnglishCurriculumRegistry
import com.example.domain.curriculum.Subject
import com.example.domain.engine.SelectionReason
import com.example.domain.frog.AccessoryCatalog
import com.example.domain.frog.AccessoryCategory
import com.example.domain.frog.EquippedAccessories
import com.example.domain.frog.FrogAppearance
import com.example.domain.gamification.DailyBonusEngine
import com.example.domain.gamification.FrogStampCatalog
import com.example.domain.gamification.PetCareEngine
import com.example.domain.gamification.PondCollectibleCatalog
import com.example.domain.gamification.SeasonalEvent
import com.example.domain.model.EnglishVisual
import com.example.domain.model.FractionVisualStyle
import com.example.domain.model.InputMode
import com.example.domain.model.MathQuestion
import com.example.domain.model.QuestionVisual
import com.example.ui.components.PersistentStarHudOverlay
import com.example.ui.screens.FrogCreatorScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PracticeScreen
import com.example.ui.screens.StampBookScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.theme.NumberSproutTheme
import com.example.ui.viewmodel.AnswerFeedback
import com.example.ui.viewmodel.PracticeUiState
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper

/**
 * Generates real Google Play Store phone, 7-inch tablet, and 10-inch tablet screenshots directly
 * from Froggy Blitz's Jetpack Compose screens using Robolectric Native Graphics.
 *
 * Skipped during regular unit test runs; run explicitly with:
 *   GENERATE_STORE_SCREENSHOTS=true ./gradlew :app:testDebugUnitTest --rerun-tasks --tests "com.example.PlayStoreScreenshotGeneratorTest"
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w412dp-h800dp-xxhdpi")
class PlayStoreScreenshotGeneratorTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private fun requireGenerationEnabled() {
        assumeTrue(
            System.getenv("GENERATE_STORE_SCREENSHOTS") == "true" ||
                System.getProperty("generateStoreScreenshots") == "true"
        )
    }

    private fun outputDir(imageType: String): File {
        val projectRoot = File(System.getProperty("user.dir") ?: ".").let { cwd ->
            if (cwd.name == "app") cwd.parentFile else cwd
        }
        return File(projectRoot, "play-store/images/$imageType").apply { mkdirs() }
    }

    private fun sampleAccessories(): Pair<String, String> {
        val hat = AccessoryCatalog.all.firstOrNull { it.category == AccessoryCategory.HEADGEAR }
        val eyewear = AccessoryCatalog.all.firstOrNull { it.category == AccessoryCategory.EYEWEAR }
        val neckwear = AccessoryCatalog.all.firstOrNull { it.category == AccessoryCategory.NECKWEAR }
        val held = AccessoryCatalog.all.firstOrNull { it.category == AccessoryCategory.HELD }
        val owned = listOfNotNull(hat, eyewear, neckwear, held)
            .plus(AccessoryCatalog.all.take(6))
            .map { it.id }
            .distinct()
            .joinToString(",")
        val slots = buildMap {
            if (hat != null) put(hat.category, hat.id)
            if (neckwear != null) put(neckwear.category, neckwear.id)
        }
        return owned to EquippedAccessories(slots).serialize()
    }

    private fun sampleProfile(): ChildProfileEntity {
        val (ownedAcc, equippedAcc) = sampleAccessories()
        val equippedCritters = PondCollectibleCatalog.critters.take(3).joinToString(",") { it.id }
        val defaultBiomeId = PondCollectibleCatalog.biomes.first().id
        val starterFrog = FrogAppearance.starterPresets.first().second
        return ChildProfileEntity(
            id = 1L,
            name = "Lily",
            avatarKey = starterFrog.toKey(),
            startingYearGroup = 3,
            soundEnabled = true,
            totalQuestionsAnswered = 248,
            totalCorrect = 224,
            bestStreak = 14,
            compositeScore = 64.5,
            mathsAgeMonths = 98,       // 8 yrs 2 mos
            englishCompositeScore = 61.0,
            englishAgeMonths = 95,     // 7 yrs 11 mos
            stars = 185,
            levelsCompleted = 14,
            ownedAccessoryIds = ownedAcc,
            equippedAccessories = equippedAcc,
            keys = 3,
            equippedCritterIds = equippedCritters,
            equippedBiomeId = defaultBiomeId,
            dailyBonusStreak = 4,
            lastDailyBonusDate = LocalDate.now().minusDays(1).toString(),
            totalDailyBonusesClaimed = 11
        )
    }

    private fun sampleProgress(profileId: Long): List<CategoryProgressEntity> {
        val now = System.currentTimeMillis()
        val maths = CurriculumRegistry.categories.take(10).mapIndexed { index, cat ->
            CategoryProgressEntity(
                profileId = profileId,
                categoryId = cat.id,
                masteryScore = (92.0 - index * 6.5).coerceIn(28.0, 96.0),
                currentLevel = (5 - index / 2).coerceIn(2, 5),
                questionsAnswered = 18 + index * 3,
                correctCount = 16 + index * 2,
                avgFluencyMs = 3400.0 + index * 250.0,
                consecutiveRight = 4,
                lastPractisedAt = now - index * 3_600_000L,
                isMastered = index < 4,
                isUnlocked = true
            )
        }
        val english = EnglishCurriculumRegistry.categories.take(10).mapIndexed { index, cat ->
            CategoryProgressEntity(
                profileId = profileId,
                categoryId = cat.id,
                masteryScore = (89.0 - index * 6.0).coerceIn(30.0, 94.0),
                currentLevel = (5 - index / 2).coerceIn(2, 5),
                questionsAnswered = 16 + index * 2,
                correctCount = 14 + index * 2,
                avgFluencyMs = 3800.0 + index * 220.0,
                consecutiveRight = 3,
                lastPractisedAt = now - index * 4_200_000L,
                isMastered = index < 3,
                isUnlocked = true
            )
        }
        return maths + english
    }

    private fun captureScreen(imageType: String, filename: String, content: @Composable () -> Unit) {
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.setContent {
            NumberSproutTheme(activeSeason = SeasonalEvent.NONE) {
                content()
            }
        }
        repeat(6) {
            composeTestRule.mainClock.advanceTimeBy(120L)
            ShadowLooper.idleMainLooper()
        }

        lateinit var bitmap: Bitmap
        composeTestRule.runOnUiThread {
            val decorView: View = composeTestRule.activity.window.decorView
            val width = decorView.width.coerceAtLeast(1)
            val height = decorView.height.coerceAtLeast(1)
            val raw = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(raw)
            canvas.drawColor(Color.WHITE)
            decorView.draw(canvas)
            bitmap = raw
        }

        val outFile = File(outputDir(imageType), filename)
        FileOutputStream(outFile).use { stream ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
        }
        assertTrue("Screenshot was not created: ${outFile.absolutePath}", outFile.length() > 10_000L)
    }

    @Composable
    private fun HomeShowcase() {
        val profile = sampleProfile()
        val progress = sampleProgress(profile.id)
        val unlockedCollectibles = PondCollectibleCatalog.critters.take(4).map { it.id }.toSet() +
            PondCollectibleCatalog.biomes.take(2).map { it.id }.toSet()
        val petCareById = PondCollectibleCatalog.critters.take(3).associate { critter ->
            critter.id to PetCareEngine.defaultSnapshot(critter.id).copy(
                fullness = 88,
                happiness = 94,
                cleanliness = 90,
                bondXp = 140
            )
        }
        val dailyBonusStatus = DailyBonusEngine.evaluateStatus(
            dailyBonusStreak = profile.dailyBonusStreak,
            lastDailyBonusDate = profile.lastDailyBonusDate,
            totalDailyBonusesClaimed = profile.totalDailyBonusesClaimed
        )

        Box(modifier = Modifier.fillMaxSize()) {
            HomeScreen(
                profile = profile,
                progressList = progress,
                achievementCount = 9,
                stampCount = 16,
                unlockedCollectibleIds = unlockedCollectibles,
                petCareById = petCareById,
                activeSeason = SeasonalEvent.NONE,
                dailyBonusStatus = dailyBonusStatus,
                onStartMaths = {},
                onStartEnglish = {},
                onOpenStampBook = {},
                onOpenStats = {},
                onOpenWardrobe = {},
                onEditFrog = {},
                onSwitchProfile = {},
                onToggleSound = {}
            )
            PersistentStarHudOverlay(
                starCount = profile.stars,
                currentLevel = profile.levelsCompleted + 1,
                keyCount = profile.keys,
                visible = true,
                starBurstEvent = null,
                onBurstConsumed = {},
                frogAppearance = null,
                equippedAccessories = EquippedAccessories.EMPTY
            )
        }
    }

    @Composable
    private fun MathsBlitzShowcase() {
        val profile = sampleProfile()
        val fractionsCategory = CurriculumRegistry.categories.firstOrNull {
            it.id.contains("fraction", ignoreCase = true)
        } ?: CurriculumRegistry.categories.first()

        val mathsQuestion = MathQuestion(
            id = "store_shot_maths_1",
            categoryId = fractionsCategory.id,
            level = 3,
            relativeScale = 0.52,
            prompt = "What fraction of the lily pie is shaded?",
            expression = null,
            visual = QuestionVisual.FractionDiagram(
                numerator = 3,
                denominator = 4,
                style = FractionVisualStyle.PIE
            ),
            inputMode = InputMode.MULTIPLE_CHOICE,
            correctAnswer = "3/4",
            choices = listOf("1/4", "2/4", "3/4", "3/5"),
            explanation = "3 out of 4 equal slices are shaded, which is 3/4!"
        )

        val state = PracticeUiState(
            isActive = true,
            activeSubject = Subject.MATHS,
            currentQuestion = mathsQuestion,
            selectionReason = SelectionReason.FRONTIER,
            feedback = AnswerFeedback.Idle,
            currentStreak = 6,
            bestSessionStreak = 8,
            sessionQuestionsCount = 6,
            sessionCorrectCount = 6,
            currentLevelNumber = 15,
            levelsCompletedTotal = 14
        )

        Box(modifier = Modifier.fillMaxSize()) {
            PracticeScreen(
                state = state,
                soundEnabled = true,
                isSpeaking = false,
                playerKeys = profile.keys,
                activeBiome = profile.resolvedActiveBiome(SeasonalEvent.NONE),
                frogAppearance = profile.resolvedFrogAppearance(),
                equippedAccessories = profile.parsedEquippedAccessories(),
                onAppendDigit = {},
                onBackspace = {},
                onSubmitKeypad = {},
                onSubmitChoice = {},
                onTapBankTile = {},
                onRemovePlacedSlot = {},
                onBackspaceTile = {},
                onClearTiles = {},
                onSubmitAssembledTiles = {},
                onTapWord = {},
                onTapPunctuationGap = {},
                onSpeakPrompt = {},
                onSpeakSentence = {},
                onContinueAfterFeedback = {},
                onDismissAchievement = {},
                onVisitShop = {},
                onSkipShop = {},
                onToggleSound = {},
                onFinishSession = {}
            )
            PersistentStarHudOverlay(
                starCount = profile.stars,
                currentLevel = state.currentLevelNumber,
                keyCount = profile.keys,
                visible = true,
                starBurstEvent = null,
                onBurstConsumed = {},
                frogAppearance = profile.resolvedFrogAppearance(),
                equippedAccessories = profile.parsedEquippedAccessories()
            )
        }
    }

    @Composable
    private fun EnglishBlitzShowcase() {
        val profile = sampleProfile()
        val phonicsCategory = EnglishCurriculumRegistry.categories.firstOrNull {
            it.id.contains("phonics", ignoreCase = true) || it.id.contains("spell", ignoreCase = true)
        } ?: EnglishCurriculumRegistry.categories.first()

        val englishQuestion = MathQuestion(
            id = "store_shot_english_1",
            categoryId = phonicsCategory.id,
            level = 2,
            relativeScale = 0.45,
            prompt = "Tap the letter tiles in order to spell this pond word:",
            englishVisual = EnglishVisual.PhonicsSoundButtons(
                segments = listOf("s", "p", "l", "a", "sh"),
                barIndices = setOf(4),
                clueText = "A joyful frog leap into the pond!"
            ),
            inputMode = InputMode.LETTER_SCRAMBLE,
            correctAnswer = "splash",
            tilePool = listOf("p", "s", "h", "l", "a", "s"),
            targetSlotCount = 6,
            speechText = "splash",
            speechSentence = "The little green frog jumped into the pond with a big splash.",
            actionCue = "BUILD THE WORD",
            explanation = "s-p-l-a-sh blends together to spell splash!"
        )

        val state = PracticeUiState(
            isActive = true,
            activeSubject = Subject.ENGLISH,
            currentQuestion = englishQuestion,
            selectionReason = SelectionReason.FRONTIER,
            selectedTileIndices = listOf(1, 0, 3),
            feedback = AnswerFeedback.Idle,
            currentStreak = 5,
            bestSessionStreak = 7,
            sessionQuestionsCount = 4,
            sessionCorrectCount = 4,
            currentLevelNumber = 15,
            levelsCompletedTotal = 14
        )

        Box(modifier = Modifier.fillMaxSize()) {
            PracticeScreen(
                state = state,
                soundEnabled = true,
                isSpeaking = false,
                playerKeys = profile.keys,
                activeBiome = profile.resolvedActiveBiome(SeasonalEvent.NONE),
                frogAppearance = profile.resolvedFrogAppearance(),
                equippedAccessories = profile.parsedEquippedAccessories(),
                onAppendDigit = {},
                onBackspace = {},
                onSubmitKeypad = {},
                onSubmitChoice = {},
                onTapBankTile = {},
                onRemovePlacedSlot = {},
                onBackspaceTile = {},
                onClearTiles = {},
                onSubmitAssembledTiles = {},
                onTapWord = {},
                onTapPunctuationGap = {},
                onSpeakPrompt = {},
                onSpeakSentence = {},
                onContinueAfterFeedback = {},
                onDismissAchievement = {},
                onVisitShop = {},
                onSkipShop = {},
                onToggleSound = {},
                onFinishSession = {}
            )
            PersistentStarHudOverlay(
                starCount = profile.stars,
                currentLevel = state.currentLevelNumber,
                keyCount = profile.keys,
                visible = true,
                starBurstEvent = null,
                onBurstConsumed = {},
                frogAppearance = profile.resolvedFrogAppearance(),
                equippedAccessories = profile.parsedEquippedAccessories()
            )
        }
    }

    @Composable
    private fun FrogCreatorShowcase() {
        val profile = sampleProfile()
        FrogCreatorScreen(
            title = "Edit Lily's Frog",
            confirmLabel = "Save Frog!",
            initialName = profile.name,
            initialAppearance = profile.resolvedFrogAppearance(),
            equippedAccessories = profile.parsedEquippedAccessories(),
            canOpenWardrobe = true,
            isInitialCreation = false,
            levelsCompleted = profile.levelsCompleted,
            preservedAppearance = profile.resolvedFrogAppearance(),
            onOpenWardrobe = { _, _ -> },
            onBack = {},
            onConfirm = { _, _ -> }
        )
    }

    @Composable
    private fun StampBookShowcase() {
        val profile = sampleProfile()
        val now = System.currentTimeMillis()
        val collected = FrogStampCatalog.all.take(18).mapIndexed { index, stamp ->
            CollectedStampEntity(
                profileId = profile.id,
                stampId = stamp.id,
                count = if (index % 3 == 0) 2 else 1,
                firstCollectedAt = now - (18 - index) * 86_400_000L,
                lastCollectedAt = now - index * 3_600_000L
            )
        }

        Box(modifier = Modifier.fillMaxSize()) {
            StampBookScreen(
                profile = profile,
                collectedStamps = collected,
                claimedSetBonusRarities = setOf("COMMON"),
                onBack = {}
            )
            PersistentStarHudOverlay(
                starCount = profile.stars,
                currentLevel = profile.levelsCompleted + 1,
                keyCount = profile.keys,
                visible = true,
                starBurstEvent = null,
                onBurstConsumed = {},
                frogAppearance = null,
                equippedAccessories = EquippedAccessories.EMPTY
            )
        }
    }

    @Composable
    private fun ProgressStatsShowcase() {
        val profile = sampleProfile()
        val progress = sampleProgress(profile.id)
        val now = System.currentTimeMillis()
        val achievements = CurriculumRegistry.achievements.take(8).mapIndexed { idx, ach ->
            UnlockedAchievementEntity(
                profileId = profile.id,
                achievementId = ach.id,
                unlockedAt = now - idx * 86_400_000L,
                sessionId = (idx + 1).toLong()
            )
        }
        val sessions = listOf(
            SessionRecordEntity(
                id = 1L,
                profileId = profile.id,
                startedAt = now - 3_600_000L,
                endedAt = now - 3_240_000L,
                questionsCount = 12,
                correctCount = 11,
                bestStreak = 8,
                startMathsAgeMonths = 96,
                endMathsAgeMonths = 98,
                subject = Subject.MATHS.id
            ),
            SessionRecordEntity(
                id = 2L,
                profileId = profile.id,
                startedAt = now - 86_400_000L,
                endedAt = now - 86_000_000L,
                questionsCount = 10,
                correctCount = 9,
                bestStreak = 7,
                startMathsAgeMonths = 95,
                endMathsAgeMonths = 96,
                subject = Subject.MATHS.id
            ),
            SessionRecordEntity(
                id = 3L,
                profileId = profile.id,
                startedAt = now - 172_800_000L,
                endedAt = now - 172_400_000L,
                questionsCount = 10,
                correctCount = 10,
                bestStreak = 10,
                startMathsAgeMonths = 93,
                endMathsAgeMonths = 95,
                subject = Subject.ENGLISH.id
            )
        )

        StatsScreen(
            profile = profile,
            progressList = progress,
            achievements = achievements,
            recentSessions = sessions,
            drillDownAttempts = emptyList(),
            onSelectCategoryForDrillDown = {},
            onBack = {}
        )
    }

    // =========================================================================
    // Phone Screenshots (1236 x 2400 px — w412dp-h800dp-xxhdpi)
    // =========================================================================

    @Test
    fun phone_01_home_pond() {
        requireGenerationEnabled()
        captureScreen("phoneScreenshots", "01_home_pond.png") { HomeShowcase() }
    }

    @Test
    fun phone_02_maths_blitz() {
        requireGenerationEnabled()
        captureScreen("phoneScreenshots", "02_maths_blitz.png") { MathsBlitzShowcase() }
    }

    @Test
    fun phone_03_english_blitz() {
        requireGenerationEnabled()
        captureScreen("phoneScreenshots", "03_english_blitz.png") { EnglishBlitzShowcase() }
    }

    @Test
    fun phone_04_frog_creator() {
        requireGenerationEnabled()
        captureScreen("phoneScreenshots", "04_frog_creator.png") { FrogCreatorShowcase() }
    }

    @Test
    fun phone_05_stamp_book() {
        requireGenerationEnabled()
        captureScreen("phoneScreenshots", "05_stamp_book.png") { StampBookShowcase() }
    }

    @Test
    fun phone_06_progress_stats() {
        requireGenerationEnabled()
        captureScreen("phoneScreenshots", "06_progress_stats.png") { ProgressStatsShowcase() }
    }

    // =========================================================================
    // 7-Inch Tablet Screenshots (1200 x 1920 px — w600dp-h960dp-xhdpi)
    // =========================================================================

    @Test
    @Config(qualifiers = "w600dp-h960dp-xhdpi")
    fun tablet7_01_home_pond() {
        requireGenerationEnabled()
        captureScreen("sevenInchScreenshots", "01_home_pond.png") { HomeShowcase() }
    }

    @Test
    @Config(qualifiers = "w600dp-h960dp-xhdpi")
    fun tablet7_02_maths_blitz() {
        requireGenerationEnabled()
        captureScreen("sevenInchScreenshots", "02_maths_blitz.png") { MathsBlitzShowcase() }
    }

    @Test
    @Config(qualifiers = "w600dp-h960dp-xhdpi")
    fun tablet7_03_english_blitz() {
        requireGenerationEnabled()
        captureScreen("sevenInchScreenshots", "03_english_blitz.png") { EnglishBlitzShowcase() }
    }

    @Test
    @Config(qualifiers = "w600dp-h960dp-xhdpi")
    fun tablet7_04_frog_creator() {
        requireGenerationEnabled()
        captureScreen("sevenInchScreenshots", "04_frog_creator.png") { FrogCreatorShowcase() }
    }

    @Test
    @Config(qualifiers = "w600dp-h960dp-xhdpi")
    fun tablet7_05_stamp_book() {
        requireGenerationEnabled()
        captureScreen("sevenInchScreenshots", "05_stamp_book.png") { StampBookShowcase() }
    }

    @Test
    @Config(qualifiers = "w600dp-h960dp-xhdpi")
    fun tablet7_06_progress_stats() {
        requireGenerationEnabled()
        captureScreen("sevenInchScreenshots", "06_progress_stats.png") { ProgressStatsShowcase() }
    }

    // =========================================================================
    // 10-Inch Tablet Screenshots (1600 x 2560 px — w800dp-h1280dp-xhdpi)
    // =========================================================================

    @Test
    @Config(qualifiers = "w800dp-h1280dp-xhdpi")
    fun tablet10_01_home_pond() {
        requireGenerationEnabled()
        captureScreen("tenInchScreenshots", "01_home_pond.png") { HomeShowcase() }
    }

    @Test
    @Config(qualifiers = "w800dp-h1280dp-xhdpi")
    fun tablet10_02_maths_blitz() {
        requireGenerationEnabled()
        captureScreen("tenInchScreenshots", "02_maths_blitz.png") { MathsBlitzShowcase() }
    }

    @Test
    @Config(qualifiers = "w800dp-h1280dp-xhdpi")
    fun tablet10_03_english_blitz() {
        requireGenerationEnabled()
        captureScreen("tenInchScreenshots", "03_english_blitz.png") { EnglishBlitzShowcase() }
    }

    @Test
    @Config(qualifiers = "w800dp-h1280dp-xhdpi")
    fun tablet10_04_frog_creator() {
        requireGenerationEnabled()
        captureScreen("tenInchScreenshots", "04_frog_creator.png") { FrogCreatorShowcase() }
    }

    @Test
    @Config(qualifiers = "w800dp-h1280dp-xhdpi")
    fun tablet10_05_stamp_book() {
        requireGenerationEnabled()
        captureScreen("tenInchScreenshots", "05_stamp_book.png") { StampBookShowcase() }
    }

    @Test
    @Config(qualifiers = "w800dp-h1280dp-xhdpi")
    fun tablet10_06_progress_stats() {
        requireGenerationEnabled()
        captureScreen("tenInchScreenshots", "06_progress_stats.png") { ProgressStatsShowcase() }
    }
}
