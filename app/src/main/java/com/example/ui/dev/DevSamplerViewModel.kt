package com.example.ui.dev

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.QuestionSpeechFormatter
import com.example.audio.SoundEffectsPlayer
import com.example.audio.UkSpeechEngine
import com.example.data.local.MiniGameStatEntity
import com.example.data.local.toEntity
import com.example.data.local.toSnapshot
import com.example.domain.curriculum.CurriculumRegistry
import com.example.domain.curriculum.MathCategory
import com.example.domain.curriculum.Subject
import com.example.domain.gamification.ChestLootItem
import com.example.domain.gamification.CroakChorusResult
import com.example.domain.gamification.FireflyConnectResult
import com.example.domain.gamification.FlyFrenzyResult
import com.example.domain.gamification.FrogHopBonusPrize
import com.example.domain.gamification.FrogHopStepOutcome
import com.example.domain.gamification.FrogSkin
import com.example.domain.gamification.FrogspawnDefenceResult
import com.example.domain.gamification.LilyPadLeapResult
import com.example.domain.gamification.LilyPadPrize
import com.example.domain.gamification.MiniGameId
import com.example.domain.gamification.PebbleSkimResult
import com.example.domain.gamification.MiniGameRecordOutcome
import com.example.domain.gamification.MiniGameStatsEngine
import com.example.domain.gamification.PondBiome
import com.example.domain.gamification.PondCritter
import com.example.domain.gamification.SeasonalEncounterEngine
import com.example.domain.gamification.SeasonalEncounterPrize
import com.example.domain.gamification.SlotOutcome
import com.example.domain.gamification.TadpoleDashResult
import com.example.domain.gamification.TadpoleWheelOutcome
import com.example.domain.gamification.TadpoleWheelPrize
import com.example.domain.gamification.WorldEncounter
import com.example.domain.gamification.WorldEncounterEngine
import com.example.domain.generator.QuestionGenerator
import com.example.domain.model.InputMode
import com.example.domain.model.MathQuestion
import com.example.ui.components.PendingFoodUnlockReveal
import com.example.ui.components.PendingFrogRewardReveal
import com.example.ui.components.PendingPetReveal
import com.example.ui.components.PendingStampReveal
import com.example.ui.viewmodel.AnswerFeedback
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class DevSubjectFilter(val label: String) {
    ALL("All"),
    MATHS("Maths"),
    ENGLISH("English")
}

enum class DevCategoryOutcome {
    UNTESTED,
    PASSED,
    FAILED,
    SKIPPED
}

data class DevSamplerUiState(
    val subjectFilter: DevSubjectFilter = DevSubjectFilter.ALL,
    val selectedLevel: Int? = null, // null = Random (1..5)
    val categories: List<MathCategory> = emptyList(),
    val currentIndex: Int = 0,
    val currentQuestion: MathQuestion? = null,
    val generatorError: String? = null,
    val userInput: String = "",
    val selectedTileIndices: List<Int> = emptyList(),
    val feedback: AnswerFeedback = AnswerFeedback.Idle,
    val outcomes: Map<String, DevCategoryOutcome> = emptyMap(),
    val autoAdvanceOnCorrect: Boolean = true,
    val showAnswerPeek: Boolean = true,
    val isRunComplete: Boolean = false
) {
    val currentCategory: MathCategory?
        get() = categories.getOrNull(currentIndex)

    val totalCount: Int
        get() = categories.size

    val passedCount: Int
        get() = categories.count { outcomes[it.id] == DevCategoryOutcome.PASSED }

    val failedCount: Int
        get() = categories.count { outcomes[it.id] == DevCategoryOutcome.FAILED }

    val skippedCount: Int
        get() = categories.count { outcomes[it.id] == DevCategoryOutcome.SKIPPED }
}

/**
 * Pure in-memory QA harness for stepping sequentially through 1 sampled question
 * from every Maths and English curriculum category. Never mutates Room profiles or stats.
 */
class DevSamplerViewModel(application: Application) : AndroidViewModel(application) {

    private val soundPlayer = SoundEffectsPlayer()
    private val speechEngine = UkSpeechEngine(application)
    val isSpeaking: StateFlow<Boolean> = speechEngine.isSpeaking

    private val _state = MutableStateFlow(DevSamplerUiState())
    val state: StateFlow<DevSamplerUiState> = _state.asStateFlow()

    private val _qaMode = MutableStateFlow(DevQaMode.CATEGORIES)
    val qaMode: StateFlow<DevQaMode> = _qaMode.asStateFlow()

    private val _encounterState = MutableStateFlow(DevEncounterUiState())
    val encounterState: StateFlow<DevEncounterUiState> = _encounterState.asStateFlow()

    private val _visualState = MutableStateFlow(DevVisualUiState())
    val visualState: StateFlow<DevVisualUiState> = _visualState.asStateFlow()

    private val _qaMiniGameStats = MutableStateFlow(initialQaMiniGameStats())
    val qaMiniGameStats: StateFlow<List<MiniGameStatEntity>> = _qaMiniGameStats.asStateFlow()

    private var autoAdvanceJob: Job? = null
    private val qaPendingStampQueue = ArrayDeque<PendingStampReveal>()
    private val qaPendingPetQueue = ArrayDeque<PendingPetReveal>()
    private val qaPendingFoodQueue = ArrayDeque<PendingFoodUnlockReveal>()
    private val qaPendingFrogRewardQueue = ArrayDeque<PendingFrogRewardReveal>()

    init {
        startQueue(DevSubjectFilter.ALL, selectedLevel = null)
    }

    fun selectQaMode(mode: DevQaMode) {
        if (_qaMode.value == mode) return
        soundPlayer.playTap()
        autoAdvanceJob?.cancel()
        speechEngine.stop()
        _qaMode.value = mode
    }

    // --- Pure in-memory Spontaneous Encounters QA Cycler ---

    private fun clearQaRewardQueues() {
        qaPendingStampQueue.clear()
        qaPendingPetQueue.clear()
        qaPendingFoodQueue.clear()
        qaPendingFrogRewardQueue.clear()
    }

    fun jumpToEncounterPreset(preset: DevEncounterPreset) {
        val idx = DevEncounterPreset.entries.indexOf(preset)
        if (idx < 0) return
        _qaMode.value = DevQaMode.ENCOUNTERS
        selectEncounterIndex(idx)
    }

    fun jumpToVisualPreset(preset: DevVisualPreset) {
        val idx = DevVisualPreset.entries.indexOf(preset)
        if (idx < 0) return
        _qaMode.value = DevQaMode.VISUALS
        selectVisualIndex(idx)
    }

    private fun qaBestScoreFor(preset: DevEncounterPreset): Int {
        val gameId = preset.miniGameIdOrNull() ?: return 0
        return _qaMiniGameStats.value.firstOrNull { it.gameId == gameId.id }?.highScore ?: 0
    }

    private fun recordQaMiniGamePlay(
        gameId: MiniGameId,
        score: Int,
        starsEarned: Int,
        detailValue: Int
    ): MiniGameRecordOutcome {
        val existing = _qaMiniGameStats.value.firstOrNull { it.gameId == gameId.id }?.toSnapshot()
        val outcome = MiniGameStatsEngine.recordPlay(
            existing = existing,
            gameId = gameId,
            score = score,
            starsEarned = starsEarned,
            detailValue = detailValue
        )
        val entity = outcome.updated.toEntity(profileId = 1L)
        _qaMiniGameStats.update { list ->
            list.filterNot { it.gameId == gameId.id } + entity
        }
        return outcome
    }

    fun selectEncounterIndex(index: Int) {
        val presets = DevEncounterPreset.entries
        val safeIdx = ((index % presets.size) + presets.size) % presets.size
        soundPlayer.playTap()
        clearQaRewardQueues()
        val preset = presets[safeIdx]
        val best = qaBestScoreFor(preset)
        _encounterState.update { current ->
            current.copy(
                currentIndex = safeIdx,
                instanceId = current.instanceId + 1,
                encounter = preset.createFreshEncounter(bestScore = best),
                pendingBirthday = preset.createFreshBirthday(),
                pendingStampReveal = null,
                pendingPetReveal = null,
                pendingFoodUnlock = null,
                pendingFrogReward = null
            )
        }
        if (preset == DevEncounterPreset.BIRTHDAY_BALLOON_POP) {
            soundPlayer.playBirthdayFanfare()
        }
    }

    fun nextEncounter() {
        selectEncounterIndex(_encounterState.value.currentIndex + 1)
    }

    fun previousEncounter() {
        selectEncounterIndex(_encounterState.value.currentIndex - 1)
    }

    fun qaPickBirthdayGift(index: Int) {
        val current = _encounterState.value.pendingBirthday ?: return
        if (current.pickedIndex != null || index !in current.giftOptions.indices) return
        soundPlayer.playBirthdayBalloonPop()
        _encounterState.update { state ->
            val bday = state.pendingBirthday ?: return@update state
            state.copy(pendingBirthday = bday.copy(pickedIndex = index))
        }
    }

    fun qaClaimBirthdayGift() {
        soundPlayer.playTap()
        resetCurrentEncounter()
    }

    fun resetCurrentEncounter() {
        soundPlayer.playTap()
        clearQaRewardQueues()
        val preset = _encounterState.value.currentPreset
        val best = qaBestScoreFor(preset)
        _encounterState.update {
            it.copy(
                instanceId = it.instanceId + 1,
                encounter = preset.createFreshEncounter(bestScore = best),
                pendingBirthday = preset.createFreshBirthday(),
                pendingStampReveal = null,
                pendingPetReveal = null,
                pendingFoodUnlock = null,
                pendingFrogReward = null
            )
        }
    }

    fun adjustSimulatedKeys(delta: Int) {
        soundPlayer.playTap()
        _encounterState.update { current ->
            current.copy(simulatedKeys = (current.simulatedKeys + delta).coerceIn(0, 5))
        }
    }

    fun qaPullSlotLever() {
        val slot = _encounterState.value.encounter as? WorldEncounter.SlotMachine ?: return
        if (slot.hasSpun) return
        val outcome = WorldEncounterEngine.rollSlotOutcome(ownedStampIds = emptySet())
        _encounterState.update { current ->
            val active = current.encounter as? WorldEncounter.SlotMachine ?: return@update current
            current.copy(encounter = active.copy(hasSpun = true, outcome = outcome))
        }
    }

    fun qaSlotReelTick() {
        soundPlayer.playReelTick()
    }

    fun qaSlotRevealComplete(outcome: SlotOutcome) {
        when (outcome) {
            is SlotOutcome.Nothing -> soundPlayer.playSlotMiss()
            is SlotOutcome.GoldStars -> soundPlayer.playSlotWin(isBig = outcome.isJackpot)
            is SlotOutcome.Key -> soundPlayer.playKeyCollect()
            is SlotOutcome.Stamp -> soundPlayer.playSlotWin(isBig = true)
        }
    }

    fun qaUnlockChest() {
        val current = _encounterState.value
        val chest = current.encounter as? WorldEncounter.TreasureChest ?: return
        if (chest.isOpened) return
        if (current.simulatedKeys < chest.tier.keysRequired) {
            soundPlayer.playWrong()
            return
        }
        val loot = WorldEncounterEngine.rollChestLoot(
            tier = chest.tier,
            ownedAccessoryIds = emptySet(),
            ownedStampIds = emptySet(),
            ownedCollectibleIds = emptySet()
        )
        soundPlayer.playChestUnlock()
        _encounterState.update { st ->
            val active = st.encounter as? WorldEncounter.TreasureChest ?: return@update st
            st.copy(
                simulatedKeys = (st.simulatedKeys - active.tier.keysRequired).coerceAtLeast(0),
                encounter = active.copy(isOpened = true, loot = loot)
            )
        }
    }

    fun qaPickLilyPad(index: Int) {
        val lily = _encounterState.value.encounter as? WorldEncounter.LuckyLilyPads ?: return
        if (lily.pickedIndex != null || index !in lily.pads.indices) return
        when (val prize = lily.pads[index]) {
            LilyPadPrize.Splash -> soundPlayer.playSlotMiss()
            is LilyPadPrize.GoldStars -> soundPlayer.playSlotWin(isBig = prize.amount >= 15)
            is LilyPadPrize.Key -> soundPlayer.playKeyCollect()
            is LilyPadPrize.PetFood -> soundPlayer.playFoodUnlocked(prize.food.rarity.ordinal)
            is LilyPadPrize.Stamp -> soundPlayer.playSlotWin(isBig = true)
        }
        _encounterState.update { st ->
            val active = st.encounter as? WorldEncounter.LuckyLilyPads ?: return@update st
            st.copy(encounter = active.copy(pickedIndex = index))
        }
    }

    fun qaOpenSeasonalSurprise() {
        val seasonal = _encounterState.value.encounter as? WorldEncounter.SeasonalSurprise ?: return
        if (seasonal.isOpened) return
        val prize = SeasonalEncounterEngine.rollSeasonalPrize(
            season = seasonal.season,
            ownedAccessoryIds = emptySet(),
            ownedStampIds = emptySet(),
            ownedFoodIds = emptySet(),
            ownedCritterIds = emptySet()
        )
        val note = SeasonalEncounterEngine.pickFestiveNote(seasonal.season)
        soundPlayer.playSeasonalSurpriseOpen()
        when (prize) {
            is SeasonalEncounterPrize.Key -> soundPlayer.playKeyCollect()
            is SeasonalEncounterPrize.PetFood -> soundPlayer.playFoodUnlocked(prize.food.rarity.ordinal)
            else -> Unit
        }
        _encounterState.update { st ->
            val active = st.encounter as? WorldEncounter.SeasonalSurprise ?: return@update st
            st.copy(
                encounter = active.copy(
                    isOpened = true,
                    prize = prize,
                    festiveNote = note
                )
            )
        }
    }

    fun qaHopNextFrogPad() {
        val hop = _encounterState.value.encounter as? WorldEncounter.RiskOrKeepHop ?: return
        if (hop.hasSplashed || hop.hasBanked || hop.currentStep >= WorldEncounterEngine.FROG_HOP_MAX_STEPS) return
        when (val stepOutcome = WorldEncounterEngine.rollFrogHopStep(
            currentStep = hop.currentStep,
            currentPotStars = hop.potStars,
            ownedStampIds = emptySet(),
            ownedCollectibleIds = emptySet()
        )) {
            is FrogHopStepOutcome.Splashed -> {
                soundPlayer.playFrogHopSplash()
                _encounterState.update { st ->
                    val active = st.encounter as? WorldEncounter.RiskOrKeepHop ?: return@update st
                    st.copy(
                        encounter = active.copy(
                            potStars = 0,
                            hasSplashed = true,
                            statusMessage = stepOutcome.funnyMessage
                        )
                    )
                }
            }
            is FrogHopStepOutcome.Safe -> {
                soundPlayer.playFrogHopSafe(stepOutcome.stepReached)
                val reachedFinal = stepOutcome.stepReached >= WorldEncounterEngine.FROG_HOP_MAX_STEPS
                if (reachedFinal) soundPlayer.playSlotWin(isBig = true)
                _encounterState.update { st ->
                    val active = st.encounter as? WorldEncounter.RiskOrKeepHop ?: return@update st
                    st.copy(
                        encounter = active.copy(
                            currentStep = stepOutcome.stepReached,
                            potStars = stepOutcome.newPotStars,
                            bonusPrize = stepOutcome.bonusPrize,
                            hasBanked = reachedFinal,
                            statusMessage = if (reachedFinal) {
                                "Amazing! You conquered all 3 lily pads for +${stepOutcome.newPotStars} ★ + a bonus prize!"
                            } else {
                                "Safe landing on Pad ${stepOutcome.stepReached}! Bank +${stepOutcome.newPotStars} ★ or risk doubling?"
                            }
                        )
                    )
                }
            }
        }
    }

    fun qaBankFrogHopPot() {
        val hop = _encounterState.value.encounter as? WorldEncounter.RiskOrKeepHop ?: return
        if (hop.hasSplashed || hop.hasBanked || hop.potStars <= 0) return
        soundPlayer.playSlotWin(isBig = hop.potStars >= 8)
        _encounterState.update { st ->
            val active = st.encounter as? WorldEncounter.RiskOrKeepHop ?: return@update st
            st.copy(
                encounter = active.copy(
                    hasBanked = true,
                    statusMessage = "Smart move! You safely banked +${active.potStars} Gold Stars!"
                )
            )
        }
    }

    fun qaSpinTadpoleWheel() {
        val wheel = _encounterState.value.encounter as? WorldEncounter.TadpoleWheel ?: return
        if (wheel.hasSpun) return
        val outcome = WorldEncounterEngine.rollTadpoleWheelOutcome(
            ownedStampIds = emptySet(),
            ownedCollectibleIds = emptySet()
        )
        _encounterState.update { st ->
            val active = st.encounter as? WorldEncounter.TadpoleWheel ?: return@update st
            st.copy(encounter = active.copy(hasSpun = true, outcome = outcome))
        }
    }

    fun qaWheelTick(pitchBoost: Double) {
        soundPlayer.playWheelTick(pitchBoost)
    }

    fun qaTadpoleWheelRevealComplete(outcome: TadpoleWheelOutcome) {
        when (val prize = outcome.prize) {
            is TadpoleWheelPrize.GoldStars -> soundPlayer.playSlotWin(isBig = prize.amount >= 12)
            is TadpoleWheelPrize.Key -> soundPlayer.playKeyCollect()
            is TadpoleWheelPrize.Collectible -> soundPlayer.playAchievement()
            is TadpoleWheelPrize.Stamp -> soundPlayer.playSlotWin(isBig = true)
        }
    }

    fun qaFlyCaughtSound(starValue: Int) {
        soundPlayer.playFlyCatch(starValue)
    }

    fun qaFinishFlyFrenzy(result: FlyFrenzyResult) {
        val record = recordQaMiniGamePlay(
            gameId = MiniGameId.FLY_FRENZY,
            score = result.totalStars,
            starsEarned = result.totalStars,
            detailValue = result.fliesCaught
        )
        if (result.totalStars > 0) {
            soundPlayer.playSlotWin(isBig = result.totalStars >= 12 || record.isNewHighScore)
        } else {
            soundPlayer.playSlotMiss()
        }
        _encounterState.update { st ->
            val active = st.encounter as? WorldEncounter.FlyFrenzy ?: return@update st
            st.copy(
                encounter = active.copy(
                    isFinished = true,
                    starsEarned = result.totalStars,
                    fliesCaught = result.fliesCaught,
                    caughtByType = result.caughtByType,
                    bestScore = record.updated.highScore,
                    isNewHighScore = record.isNewHighScore
                )
            )
        }
    }

    fun qaPredatorRepelSound() {
        soundPlayer.playPredatorRepel()
    }

    fun qaSpawnEatenSound() {
        soundPlayer.playSpawnEaten()
    }

    fun qaFinishFrogspawnDefence(result: FrogspawnDefenceResult) {
        val record = recordQaMiniGamePlay(
            gameId = MiniGameId.FROGSPAWN_DEFENCE,
            score = result.totalGold,
            starsEarned = result.totalGold,
            detailValue = result.survivingEggs
        )
        if (result.totalGold > 0) {
            soundPlayer.playSlotWin(isBig = result.totalGold >= 14 || record.isNewHighScore)
        } else {
            soundPlayer.playSlotMiss()
        }
        _encounterState.update { st ->
            val active = st.encounter as? WorldEncounter.FrogspawnDefence ?: return@update st
            st.copy(
                encounter = active.copy(
                    isFinished = true,
                    goldEarned = result.totalGold,
                    survivingEggs = result.survivingEggs,
                    totalEggs = result.totalEggs,
                    predatorsRepelled = result.predatorsRepelled,
                    survivingByType = result.survivingByType,
                    bestScore = record.updated.highScore,
                    isNewHighScore = record.isNewHighScore
                )
            )
        }
    }

    fun qaGemCollectSound(starValue: Int) {
        soundPlayer.playGemCollect(starValue)
    }

    fun qaLogBonkSound() {
        soundPlayer.playLogBonk()
    }

    fun qaFinishTadpoleDash(result: TadpoleDashResult) {
        val record = recordQaMiniGamePlay(
            gameId = MiniGameId.TADPOLE_DASH,
            score = result.totalStars,
            starsEarned = result.totalStars,
            detailValue = result.gemsCollected
        )
        if (result.totalStars > 0) {
            soundPlayer.playSlotWin(isBig = result.totalStars >= 12 || record.isNewHighScore)
        } else {
            soundPlayer.playSlotMiss()
        }
        _encounterState.update { st ->
            val active = st.encounter as? WorldEncounter.TadpoleDash ?: return@update st
            st.copy(
                encounter = active.copy(
                    isFinished = true,
                    starsEarned = result.totalStars,
                    gemsCollected = result.gemsCollected,
                    hazardsDodged = result.hazardsDodged,
                    bestCombo = result.bestCombo,
                    collectedByType = result.collectedByType,
                    bestScore = record.updated.highScore,
                    isNewHighScore = record.isNewHighScore
                )
            )
        }
    }

    fun qaChorusPadSound(padIndex: Int) {
        soundPlayer.playChorusPad(padIndex)
    }

    fun qaChorusRoundClearSound(round: Int) {
        soundPlayer.playChorusRoundClear(round)
    }

    fun qaWrongSound() {
        soundPlayer.playWrong()
    }

    fun qaFinishCroakChorus(result: CroakChorusResult) {
        val record = recordQaMiniGamePlay(
            gameId = MiniGameId.CROAK_CHORUS,
            score = result.totalStars,
            starsEarned = result.totalStars,
            detailValue = result.roundsCleared
        )
        if (result.totalStars > 0) {
            soundPlayer.playSlotWin(isBig = result.totalStars >= 10 || record.isNewHighScore)
        } else {
            soundPlayer.playSlotMiss()
        }
        _encounterState.update { st ->
            val active = st.encounter as? WorldEncounter.CroakChorus ?: return@update st
            st.copy(
                encounter = active.copy(
                    isFinished = true,
                    starsEarned = result.totalStars,
                    roundsCleared = result.roundsCleared,
                    longestPattern = result.longestPattern,
                    totalCorrectNotes = result.totalCorrectNotes,
                    bestScore = record.updated.highScore,
                    isNewHighScore = record.isNewHighScore
                )
            )
        }
    }

    fun qaLeapJumpSound(isMushroom: Boolean) {
        soundPlayer.playFrogHop()
        if (isMushroom) soundPlayer.playLeapBounce(isMushroom = true)
    }

    fun qaLeapLandSound(isMushroom: Boolean) {
        soundPlayer.playLeapBounce(isMushroom = isMushroom)
    }

    fun qaLeapSplashSound() {
        soundPlayer.playFrogHopSplash()
    }

    fun qaFinishLilyPadLeap(result: LilyPadLeapResult) {
        val record = recordQaMiniGamePlay(
            gameId = MiniGameId.LILY_PAD_LEAP,
            score = result.totalStars,
            starsEarned = result.totalStars,
            detailValue = result.padsLanded
        )
        if (result.totalStars > 0) soundPlayer.playSlotWin(isBig = result.totalStars >= 12 || record.isNewHighScore)
        else soundPlayer.playSlotMiss()
        _encounterState.update { st ->
            val active = st.encounter as? WorldEncounter.LilyPadLeap ?: return@update st
            st.copy(
                encounter = active.copy(
                    isFinished = true,
                    starsEarned = result.totalStars,
                    padsLanded = result.padsLanded,
                    dragonfliesCaught = result.dragonfliesCaught,
                    bestCombo = result.bestCombo,
                    splashedOut = result.splashedOut,
                    bestScore = record.updated.highScore,
                    isNewHighScore = record.isNewHighScore
                )
            )
        }
    }

    fun qaPebbleSkipSound(skipNumber: Int) {
        soundPlayer.playPebbleSkip(skipNumber)
    }

    fun qaFinishPebbleSkim(result: PebbleSkimResult) {
        val record = recordQaMiniGamePlay(
            gameId = MiniGameId.PEBBLE_SKIM,
            score = result.totalStars,
            starsEarned = result.totalStars,
            detailValue = result.totalSkips
        )
        if (result.totalStars > 0) soundPlayer.playSlotWin(isBig = result.totalStars >= 12 || record.isNewHighScore)
        else soundPlayer.playSlotMiss()
        _encounterState.update { st ->
            val active = st.encounter as? WorldEncounter.PebbleSkim ?: return@update st
            st.copy(
                encounter = active.copy(
                    isFinished = true,
                    starsEarned = result.totalStars,
                    targetsHit = result.targetsHit,
                    totalSkips = result.totalSkips,
                    bestShotSkips = result.bestShotSkips,
                    bestScore = record.updated.highScore,
                    isNewHighScore = record.isNewHighScore
                )
            )
        }
    }

    fun qaFireflyChimeSound(stepIndex: Int) {
        soundPlayer.playFireflyChime(stepIndex)
    }

    fun qaFinishFireflyConnect(result: FireflyConnectResult) {
        val record = recordQaMiniGamePlay(
            gameId = MiniGameId.FIREFLY_CONNECT,
            score = result.totalStars,
            starsEarned = result.totalStars,
            detailValue = result.constellationsCleared
        )
        if (result.totalStars > 0) soundPlayer.playSlotWin(isBig = result.totalStars >= 12 || record.isNewHighScore)
        else soundPlayer.playSlotMiss()
        _encounterState.update { st ->
            val active = st.encounter as? WorldEncounter.FireflyConnect ?: return@update st
            st.copy(
                encounter = active.copy(
                    isFinished = true,
                    starsEarned = result.totalStars,
                    constellationsCleared = result.constellationsCleared,
                    longestPath = result.longestPath,
                    totalLinksMade = result.totalLinksMade,
                    bestScore = record.updated.highScore,
                    isNewHighScore = record.isNewHighScore
                )
            )
        }
    }

    fun qaStampSlamSound(rarityOrdinal: Int) {
        soundPlayer.playStampPress(rarityOrdinal)
    }

    fun qaPetUnlockedSound(rarityOrdinal: Int) {
        soundPlayer.playPetUnlocked(rarityOrdinal)
    }

    fun qaFoodUnlockedSound(rarityOrdinal: Int) {
        soundPlayer.playFoodUnlocked(rarityOrdinal)
    }

    fun qaFrogRewardUnlockedSound(rarityOrdinal: Int) {
        soundPlayer.playFrogRewardUnlocked(rarityOrdinal)
    }

    fun qaContinueFromEncounter() {
        val enc = _encounterState.value.encounter
        clearQaRewardQueues()
        when (enc) {
            is WorldEncounter.SlotMachine -> {
                (enc.outcome as? SlotOutcome.Stamp)?.let {
                    qaPendingStampQueue.addLast(PendingStampReveal(it.stamp, it.isDuplicate, 1, it.duplicateBonusStars))
                }
            }
            is WorldEncounter.TreasureChest -> {
                enc.loot.forEach { lootItem ->
                    when (lootItem) {
                        is ChestLootItem.Stamp -> qaPendingStampQueue.addLast(
                            PendingStampReveal(lootItem.stamp, lootItem.isDuplicate, 1, lootItem.duplicateBonusStars)
                        )
                        is ChestLootItem.PetFood -> qaPendingFoodQueue.addLast(
                            PendingFoodUnlockReveal(lootItem.food, enc.tier.title)
                        )
                        is ChestLootItem.Accessory -> qaPendingFrogRewardQueue.addLast(
                            PendingFrogRewardReveal.Accessory(lootItem.accessory, enc.tier.title)
                        )
                        is ChestLootItem.Collectible -> when (val item = lootItem.item) {
                            is PondCritter -> qaPendingPetQueue.addLast(
                                PendingPetReveal(item, "${enc.tier.title} Treasure!")
                            )
                            is FrogSkin -> qaPendingFrogRewardQueue.addLast(
                                PendingFrogRewardReveal.Skin(item, enc.tier.title)
                            )
                            is PondBiome -> qaPendingFrogRewardQueue.addLast(
                                PendingFrogRewardReveal.Biome(item, enc.tier.title)
                            )
                        }
                        is ChestLootItem.GoldStars -> Unit
                    }
                }
            }
            is WorldEncounter.LuckyLilyPads -> {
                when (val picked = enc.pickedIndex?.let { enc.pads.getOrNull(it) }) {
                    is LilyPadPrize.Stamp -> qaPendingStampQueue.addLast(
                        PendingStampReveal(picked.stamp, picked.isDuplicate, 1, picked.duplicateBonusStars)
                    )
                    is LilyPadPrize.PetFood -> qaPendingFoodQueue.addLast(
                        PendingFoodUnlockReveal(picked.food, "Lucky Lily Pads")
                    )
                    else -> Unit
                }
            }
            is WorldEncounter.RiskOrKeepHop -> if (!enc.hasSplashed) {
                when (val bonus = enc.bonusPrize) {
                    is FrogHopBonusPrize.Stamp -> qaPendingStampQueue.addLast(
                        PendingStampReveal(bonus.stamp, bonus.isDuplicate, 1, bonus.duplicateBonusStars)
                    )
                    is FrogHopBonusPrize.Collectible -> when (val item = bonus.item) {
                        is PondCritter -> qaPendingPetQueue.addLast(PendingPetReveal(item, "Triple Frog Hop Bonus!"))
                        is FrogSkin -> qaPendingFrogRewardQueue.addLast(PendingFrogRewardReveal.Skin(item, "Triple Frog Hop"))
                        is PondBiome -> qaPendingFrogRewardQueue.addLast(PendingFrogRewardReveal.Biome(item, "Triple Frog Hop"))
                    }
                    else -> Unit
                }
            }
            is WorldEncounter.TadpoleWheel -> {
                when (val prize = enc.outcome?.prize) {
                    is TadpoleWheelPrize.Stamp -> qaPendingStampQueue.addLast(
                        PendingStampReveal(prize.stamp, prize.isDuplicate, 1, prize.duplicateBonusStars)
                    )
                    is TadpoleWheelPrize.Collectible -> when (val item = prize.item) {
                        is PondCritter -> qaPendingPetQueue.addLast(PendingPetReveal(item, "Tadpole Wheel Prize!"))
                        is FrogSkin -> qaPendingFrogRewardQueue.addLast(PendingFrogRewardReveal.Skin(item, "Tadpole Wheel"))
                        is PondBiome -> qaPendingFrogRewardQueue.addLast(PendingFrogRewardReveal.Biome(item, "Tadpole Wheel"))
                    }
                    else -> Unit
                }
            }
            is WorldEncounter.FlyFrenzy -> Unit
            is WorldEncounter.FrogspawnDefence -> Unit
            is WorldEncounter.TadpoleDash -> Unit
            is WorldEncounter.CroakChorus -> Unit
            is WorldEncounter.LilyPadLeap -> Unit
            is WorldEncounter.PebbleSkim -> Unit
            is WorldEncounter.FireflyConnect -> Unit
            is WorldEncounter.SeasonalSurprise -> {
                val sourceLabel = SeasonalEncounterEngine.specFor(enc.season).gameTitle
                when (val prize = enc.prize) {
                    is SeasonalEncounterPrize.Stamp -> qaPendingStampQueue.addLast(
                        PendingStampReveal(prize.stamp, prize.isDuplicate, 1, prize.duplicateBonusStars)
                    )
                    is SeasonalEncounterPrize.PetFood -> qaPendingFoodQueue.addLast(
                        PendingFoodUnlockReveal(prize.food, sourceLabel)
                    )
                    is SeasonalEncounterPrize.Accessory -> qaPendingFrogRewardQueue.addLast(
                        PendingFrogRewardReveal.Accessory(prize.accessory, sourceLabel)
                    )
                    else -> Unit
                }
            }
            is WorldEncounter.PondShop -> Unit
        }
        advanceNextQaEncounterRevealOrNext()
    }

    fun qaDismissStampReveal() {
        advanceNextQaEncounterRevealOrNext()
    }

    private fun advanceNextQaEncounterRevealOrNext() {
        when {
            qaPendingStampQueue.isNotEmpty() -> {
                soundPlayer.playTap()
                val next = qaPendingStampQueue.removeFirst()
                _encounterState.update {
                    it.copy(
                        pendingStampReveal = next,
                        pendingPetReveal = null,
                        pendingFoodUnlock = null,
                        pendingFrogReward = null
                    )
                }
            }
            qaPendingPetQueue.isNotEmpty() -> {
                soundPlayer.playTap()
                val next = qaPendingPetQueue.removeFirst()
                _encounterState.update {
                    it.copy(
                        pendingStampReveal = null,
                        pendingPetReveal = next,
                        pendingFoodUnlock = null,
                        pendingFrogReward = null
                    )
                }
            }
            qaPendingFoodQueue.isNotEmpty() -> {
                soundPlayer.playTap()
                val next = qaPendingFoodQueue.removeFirst()
                _encounterState.update {
                    it.copy(
                        pendingStampReveal = null,
                        pendingPetReveal = null,
                        pendingFoodUnlock = next,
                        pendingFrogReward = null
                    )
                }
            }
            qaPendingFrogRewardQueue.isNotEmpty() -> {
                soundPlayer.playTap()
                val next = qaPendingFrogRewardQueue.removeFirst()
                _encounterState.update {
                    it.copy(
                        pendingStampReveal = null,
                        pendingPetReveal = null,
                        pendingFoodUnlock = null,
                        pendingFrogReward = next
                    )
                }
            }
            else -> nextEncounter()
        }
    }

    // --- Pure in-memory Visuals & Stamp Book QA Cycler ---

    fun selectVisualIndex(index: Int) {
        val presets = DevVisualPreset.entries
        val safeIdx = ((index % presets.size) + presets.size) % presets.size
        soundPlayer.playTap()
        _visualState.update { current ->
            current.copy(
                currentIndex = safeIdx,
                instanceId = current.instanceId + 1
            )
        }
    }

    fun nextVisual() {
        selectVisualIndex(_visualState.value.currentIndex + 1)
    }

    fun previousVisual() {
        selectVisualIndex(_visualState.value.currentIndex - 1)
    }

    fun resetCurrentVisual() {
        soundPlayer.playTap()
        _visualState.update { current ->
            current.copy(instanceId = current.instanceId + 1)
        }
    }

    fun qaPlayStampCroak(stampId: String) {
        soundPlayer.playFrogCroak(stampId)
    }

    fun selectSubjectFilter(filter: DevSubjectFilter) {
        if (_state.value.subjectFilter == filter && !_state.value.isRunComplete) return
        soundPlayer.playTap()
        startQueue(filter, _state.value.selectedLevel)
    }

    fun selectLevel(level: Int?) {
        soundPlayer.playTap()
        _state.update { it.copy(selectedLevel = level) }
        if (!_state.value.isRunComplete) {
            loadQuestionAt(_state.value.currentIndex, avoidSignature = null)
        }
    }

    fun toggleAutoAdvance() {
        soundPlayer.playTap()
        _state.update { it.copy(autoAdvanceOnCorrect = !it.autoAdvanceOnCorrect) }
    }

    fun toggleAnswerPeek() {
        soundPlayer.playTap()
        _state.update { it.copy(showAnswerPeek = !it.showAnswerPeek) }
    }

    fun restartRun() {
        soundPlayer.playTap()
        startQueue(_state.value.subjectFilter, _state.value.selectedLevel)
    }

    fun retryFlaggedCategories() {
        val current = _state.value
        val flagged = current.categories.filter { cat ->
            val outcome = current.outcomes[cat.id]
            outcome == DevCategoryOutcome.FAILED || outcome == DevCategoryOutcome.SKIPPED
        }
        if (flagged.isEmpty()) {
            restartRun()
            return
        }
        soundPlayer.playTap()
        autoAdvanceJob?.cancel()
        speechEngine.stop()
        _state.update {
            it.copy(
                categories = flagged,
                currentIndex = 0,
                outcomes = emptyMap(),
                isRunComplete = false
            )
        }
        loadQuestionAt(0, avoidSignature = null)
    }

    fun rerollCurrentQuestion() {
        val current = _state.value
        if (current.isRunComplete) return
        soundPlayer.playTap()
        val prevSig = current.currentQuestion?.let { "${it.level}|${it.prompt}|${it.focusText}|${it.expression}|${it.correctAnswer}" }
        loadQuestionAt(current.currentIndex, avoidSignature = prevSig)
    }

    fun previousCategory() {
        val current = _state.value
        if (current.isRunComplete) {
            soundPlayer.playTap()
            val lastIdx = (current.categories.lastIndex).coerceAtLeast(0)
            _state.update { it.copy(isRunComplete = false) }
            loadQuestionAt(lastIdx, avoidSignature = null)
            return
        }
        if (current.currentIndex <= 0) return
        soundPlayer.playTap()
        loadQuestionAt(current.currentIndex - 1, avoidSignature = null)
    }

    fun nextCategory() {
        val current = _state.value
        if (current.categories.isEmpty()) return
        autoAdvanceJob?.cancel()
        speechEngine.stop()
        soundPlayer.playTap()

        val activeCat = current.currentCategory
        val updatedOutcomes = if (activeCat != null && current.outcomes[activeCat.id] == null) {
            current.outcomes + (activeCat.id to DevCategoryOutcome.SKIPPED)
        } else {
            current.outcomes
        }

        val nextIdx = current.currentIndex + 1
        if (nextIdx >= current.categories.size) {
            _state.update {
                it.copy(
                    outcomes = updatedOutcomes,
                    isRunComplete = true,
                    feedback = AnswerFeedback.Idle
                )
            }
        } else {
            _state.update { it.copy(outcomes = updatedOutcomes, isRunComplete = false) }
            loadQuestionAt(nextIdx, avoidSignature = null)
        }
    }

    fun jumpToCategory(index: Int) {
        val current = _state.value
        if (index !in current.categories.indices) return
        soundPlayer.playTap()
        _state.update { it.copy(isRunComplete = false) }
        loadQuestionAt(index, avoidSignature = null)
    }

    fun stopAudio() {
        autoAdvanceJob?.cancel()
        speechEngine.stop()
    }

    fun speakCurrentQuestion() {
        val question = _state.value.currentQuestion ?: return
        val spoken = QuestionSpeechFormatter.format(question)
        if (spoken.isNotBlank()) {
            speechEngine.speak(spoken, force = true)
        }
    }

    fun speakCurrentPrompt(slow: Boolean = false) {
        val text = _state.value.currentQuestion?.speechText ?: return
        if (slow) speechEngine.speakSlow(text, force = true) else speechEngine.speak(text, force = true)
    }

    fun speakCurrentSentence() {
        val text = _state.value.currentQuestion?.speechSentence ?: return
        speechEngine.speak(text, force = true)
    }

    // --- Interactive answer handlers mirroring NumberSproutViewModel ---

    private fun canAcceptInput(state: DevSamplerUiState): Boolean =
        !state.isRunComplete &&
            state.currentQuestion != null &&
            state.feedback is AnswerFeedback.Idle

    fun appendKeypadInput(token: String) {
        val current = _state.value
        if (!canAcceptInput(current)) return
        if (token == "." && current.userInput.contains(".")) return
        if (current.userInput.length >= 6) return
        val nextText = if (token == "." && current.userInput.isEmpty()) "0." else current.userInput + token
        _state.update { it.copy(userInput = nextText) }

        val question = current.currentQuestion ?: return
        val expectedLength = question.correctAnswer.trim().length
        when {
            answersMatch(nextText, question.correctAnswer) -> evaluateAnswer(nextText)
            nextText.length >= expectedLength -> evaluateAnswer(nextText)
            else -> soundPlayer.playTap()
        }
    }

    fun backspaceKeypad() {
        val current = _state.value
        if (!canAcceptInput(current) || current.userInput.isEmpty()) return
        soundPlayer.playTap()
        _state.update { it.copy(userInput = it.userInput.dropLast(1)) }
    }

    fun submitKeypadAnswer() {
        val current = _state.value
        if (!canAcceptInput(current)) return
        val answer = current.userInput.trim()
        if (answer.isEmpty()) return
        evaluateAnswer(answer)
    }

    fun submitChoice(choice: String) {
        val current = _state.value
        if (!canAcceptInput(current)) return
        _state.update { it.copy(userInput = choice) }
        evaluateAnswer(choice)
    }

    private fun assembleSelectedTiles(question: MathQuestion, indices: List<Int>): String {
        val tokens = indices.mapNotNull { question.tilePool.getOrNull(it) }
        return if (question.inputMode == InputMode.SENTENCE_BUILDER) {
            val sep = if (question.correctAnswer.contains(" → ")) " → " else " "
            tokens.joinToString(sep)
        } else {
            tokens.joinToString("")
        }
    }

    fun toggleScrambleTile(bankIndex: Int) {
        val current = _state.value
        if (!canAcceptInput(current)) return
        val question = current.currentQuestion ?: return
        if (bankIndex !in question.tilePool.indices || bankIndex in current.selectedTileIndices) return

        val maxSlots = if (question.inputMode == InputMode.SENTENCE_BUILDER) {
            question.tilePool.size
        } else {
            question.targetSlotCount.coerceAtLeast(1)
        }
        if (current.selectedTileIndices.size >= maxSlots) return

        val nextIndices = current.selectedTileIndices + bankIndex
        val assembled = assembleSelectedTiles(question, nextIndices)
        _state.update { it.copy(selectedTileIndices = nextIndices, userInput = assembled) }

        if (nextIndices.size >= maxSlots && answersMatch(assembled, question.correctAnswer)) {
            evaluateAnswer(assembled)
        } else {
            soundPlayer.playTap()
        }
    }

    fun removePlacedSlot(slotPos: Int) {
        val current = _state.value
        if (!canAcceptInput(current)) return
        val question = current.currentQuestion ?: return
        if (slotPos !in current.selectedTileIndices.indices) return

        val nextIndices = current.selectedTileIndices.toMutableList().apply { removeAt(slotPos) }
        val assembled = assembleSelectedTiles(question, nextIndices)
        soundPlayer.playTap()
        _state.update { it.copy(selectedTileIndices = nextIndices, userInput = assembled) }
    }

    fun backspaceTile() {
        val current = _state.value
        if (!canAcceptInput(current) || current.selectedTileIndices.isEmpty()) return
        val question = current.currentQuestion ?: return
        val nextIndices = current.selectedTileIndices.dropLast(1)
        val assembled = assembleSelectedTiles(question, nextIndices)
        soundPlayer.playTap()
        _state.update { it.copy(selectedTileIndices = nextIndices, userInput = assembled) }
    }

    fun clearSelectedTiles() {
        val current = _state.value
        if (!canAcceptInput(current) || current.selectedTileIndices.isEmpty()) return
        soundPlayer.playTap()
        _state.update { it.copy(selectedTileIndices = emptyList(), userInput = "") }
    }

    fun submitAssembledTiles() {
        val current = _state.value
        if (!canAcceptInput(current)) return
        val answer = current.userInput.trim()
        if (answer.isEmpty()) return
        evaluateAnswer(answer)
    }

    fun submitTappedWord(rawToken: String) {
        val current = _state.value
        if (!canAcceptInput(current)) return
        val cleaned = rawToken.trim()
            .trimEnd('.', ',', '?', '!', ';', ':', '"', '\'', '’')
            .trimStart('"', '\'', '‘')
        if (cleaned.isEmpty()) return
        _state.update { it.copy(userInput = cleaned) }
        evaluateAnswer(cleaned)
    }

    fun submitPunctuationGap(tokenIndex: Int) {
        val current = _state.value
        if (!canAcceptInput(current)) return
        val question = current.currentQuestion ?: return
        val token = question.sentenceTokens.getOrNull(tokenIndex) ?: return
        val mark = question.punctuationMarkToPlace ?: ","
        val submitted = "$token$mark"
        _state.update { it.copy(userInput = submitted) }
        evaluateAnswer(submitted)
    }

    private fun evaluateAnswer(submittedRaw: String) {
        val current = _state.value
        val question = current.currentQuestion ?: return
        val category = current.currentCategory ?: return
        speechEngine.stop()

        val isCaseSensitiveChoice = question.inputMode == InputMode.MULTIPLE_CHOICE &&
            question.choices.any { it != question.correctAnswer && it.equals(question.correctAnswer, ignoreCase = true) }
        val isCorrect = answersMatch(submittedRaw, question.correctAnswer, caseSensitive = isCaseSensitiveChoice)

        val outcome = if (isCorrect) DevCategoryOutcome.PASSED else DevCategoryOutcome.FAILED
        val feedback = if (isCorrect) {
            soundPlayer.playCorrect(1)
            AnswerFeedback.Correct(message = "Passed!", isFast = false)
        } else {
            soundPlayer.playWrong()
            val formatted = if (question.unitSuffix.isNullOrBlank()) {
                question.correctAnswer
            } else {
                "${question.correctAnswer} ${question.unitSuffix}"
            }
            AnswerFeedback.Incorrect(
                correctAnswer = formatted,
                explanation = question.explanation
            )
        }

        _state.update {
            it.copy(
                feedback = feedback,
                outcomes = it.outcomes + (category.id to outcome)
            )
        }

        autoAdvanceJob?.cancel()
        if (isCorrect && _state.value.autoAdvanceOnCorrect) {
            autoAdvanceJob = viewModelScope.launch {
                delay(650L)
                nextCategory()
            }
        }
    }

    private fun startQueue(filter: DevSubjectFilter, selectedLevel: Int?) {
        autoAdvanceJob?.cancel()
        speechEngine.stop()
        val categories = categoriesForFilter(filter)
        _state.update {
            it.copy(
                subjectFilter = filter,
                selectedLevel = selectedLevel,
                categories = categories,
                currentIndex = 0,
                outcomes = emptyMap(),
                isRunComplete = false
            )
        }
        loadQuestionAt(0, avoidSignature = null)
    }

    private fun loadQuestionAt(index: Int, avoidSignature: String?) {
        autoAdvanceJob?.cancel()
        speechEngine.stop()
        val current = _state.value
        val category = current.categories.getOrNull(index) ?: return

        val sampleResult = runCatching {
            sampleCategoryQuestion(
                categoryId = category.id,
                fixedLevel = current.selectedLevel,
                avoidSignature = avoidSignature
            )
        }

        val question = sampleResult.getOrNull()
        val errorText = sampleResult.exceptionOrNull()?.let { ex ->
            "${ex::class.simpleName}: ${ex.message ?: "Unknown generator error"}"
        }

        _state.update {
            it.copy(
                currentIndex = index,
                currentQuestion = question,
                generatorError = errorText,
                userInput = "",
                selectedTileIndices = emptyList(),
                feedback = AnswerFeedback.Idle
            )
        }

        if (question != null && question.autoSpeak && speechEngine.isEnabled && !question.speechText.isNullOrBlank()) {
            speechEngine.speak(question.speechText)
        }
    }

    override fun onCleared() {
        autoAdvanceJob?.cancel()
        soundPlayer.shutdown()
        speechEngine.shutdown()
        super.onCleared()
    }

    companion object {
        fun categoriesForFilter(filter: DevSubjectFilter): List<MathCategory> = when (filter) {
            DevSubjectFilter.ALL -> CurriculumRegistry.categories + CurriculumRegistry.englishCategories
            DevSubjectFilter.MATHS -> CurriculumRegistry.categories
            DevSubjectFilter.ENGLISH -> CurriculumRegistry.englishCategories
        }

        fun sampleCategoryQuestion(
            categoryId: String,
            fixedLevel: Int?,
            avoidSignature: String? = null,
            rng: Random = Random.Default
        ): MathQuestion {
            var candidate: MathQuestion? = null
            repeat(6) {
                val level = fixedLevel?.coerceIn(1, 5) ?: rng.nextInt(1, 6)
                val targetScale = rng.nextDouble(0.15, 0.90)
                val q = QuestionGenerator.generate(
                    categoryId = categoryId,
                    level = level,
                    targetScale = targetScale,
                    rng = rng
                )
                candidate = q
                val sig = "${q.level}|${q.prompt}|${q.focusText}|${q.expression}|${q.correctAnswer}"
                if (avoidSignature == null || sig != avoidSignature) {
                    return q
                }
            }
            return candidate!!
        }

        internal fun answersMatch(submitted: String, expected: String, caseSensitive: Boolean = false): Boolean {
            val cleanSub = submitted.trim().replace('’', '\'').replace('‘', '\'').replace(Regex("\\s+"), " ")
            val cleanExp = expected.trim().replace('’', '\'').replace('‘', '\'').replace(Regex("\\s+"), " ")
            if (if (caseSensitive) cleanSub == cleanExp else cleanSub.equals(cleanExp, ignoreCase = true)) return true
            val numSub = cleanSub.toDoubleOrNull()
            val numExp = cleanExp.toDoubleOrNull()
            if (numSub != null && numExp != null) {
                return kotlin.math.abs(numSub - numExp) < 0.0001
            }
            return false
        }

        private fun initialQaMiniGameStats(): List<MiniGameStatEntity> {
            val now = System.currentTimeMillis()
            return listOf(
                MiniGameStatEntity(
                    profileId = 1L,
                    gameId = MiniGameId.FLY_FRENZY.id,
                    highScore = 8,
                    lastScore = 6,
                    totalPlays = 3,
                    totalStarsEarned = 18,
                    bestDetailValue = 6,
                    lastPlayedAt = now - 300_000L,
                    highScoreAchievedAt = now - 600_000L
                ),
                MiniGameStatEntity(
                    profileId = 1L,
                    gameId = MiniGameId.FROGSPAWN_DEFENCE.id,
                    highScore = 14,
                    lastScore = 10,
                    totalPlays = 2,
                    totalStarsEarned = 24,
                    bestDetailValue = 4,
                    lastPlayedAt = now - 900_000L,
                    highScoreAchievedAt = now - 900_000L
                ),
                MiniGameStatEntity(
                    profileId = 1L,
                    gameId = MiniGameId.TADPOLE_DASH.id,
                    highScore = 6,
                    lastScore = 6,
                    totalPlays = 1,
                    totalStarsEarned = 6,
                    bestDetailValue = 4,
                    lastPlayedAt = now - 1_200_000L,
                    highScoreAchievedAt = now - 1_200_000L
                ),
                MiniGameStatEntity(
                    profileId = 1L,
                    gameId = MiniGameId.CROAK_CHORUS.id,
                    highScore = 5,
                    lastScore = 5,
                    totalPlays = 1,
                    totalStarsEarned = 5,
                    bestDetailValue = 2,
                    lastPlayedAt = now - 1_500_000L,
                    highScoreAchievedAt = now - 1_500_000L
                )
            )
        }
    }
}
