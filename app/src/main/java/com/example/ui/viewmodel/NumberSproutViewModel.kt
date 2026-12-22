package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.QuestionSpeechFormatter
import com.example.audio.SoundEffectsPlayer
import com.example.audio.UkSpeechEngine
import com.example.data.local.AppDatabase
import com.example.data.local.AttemptLogEntity
import com.example.data.local.CategoryProgressEntity
import com.example.data.local.ChildProfileEntity
import com.example.data.local.ClaimedStampSetBonusEntity
import com.example.data.local.CollectedStampEntity
import com.example.data.local.MiniGameStatEntity
import com.example.data.local.PetCareEntity
import com.example.data.local.SessionCategoryDiffEntity
import com.example.data.local.SessionRecordEntity
import com.example.data.local.UnlockedAchievementEntity
import com.example.data.local.UnlockedPetFoodEntity
import com.example.data.local.UnlockedPondCollectibleEntity
import com.example.data.local.parsedEquippedAccessories
import com.example.data.local.parsedOwnedAccessories
import com.example.data.repository.MathsRepository
import com.example.domain.curriculum.AchievementDefinition
import com.example.domain.curriculum.CurriculumRegistry
import com.example.domain.curriculum.Subject
import com.example.domain.engine.AdaptiveEngine
import com.example.domain.engine.AnswerMatcher
import com.example.domain.engine.QuestionHintEngine
import com.example.domain.frog.AccessoryCatalog
import com.example.domain.frog.AccessoryCategory
import com.example.domain.frog.FrogAccessory
import com.example.domain.frog.FrogAppearanceUnlocks
import com.example.domain.gamification.ChestLootItem
import com.example.domain.gamification.CroakChorusResult
import com.example.domain.gamification.DailyBonusClaimOutcome
import com.example.domain.gamification.DailyMiniGoalEngine
import com.example.domain.gamification.FireflyConnectResult
import com.example.domain.gamification.FlyFrenzyResult
import com.example.domain.gamification.FrogBirthdayEngine
import com.example.domain.gamification.FrogBirthdayGift
import com.example.domain.gamification.FrogHopBonusPrize
import com.example.domain.gamification.FrogHopStepOutcome
import com.example.domain.gamification.FrogSkin
import com.example.domain.gamification.FrogStampCatalog
import com.example.domain.gamification.FrogspawnDefenceResult
import com.example.domain.gamification.LilyPadLeapResult
import com.example.domain.gamification.LilyPadPrize
import com.example.domain.gamification.MiniGameId
import com.example.domain.gamification.PebbleSkimResult
import com.example.domain.gamification.PendingFrogBirthday
import com.example.domain.gamification.PetCareAction
import com.example.domain.gamification.PetCareEngine
import com.example.domain.gamification.PetFoodItem
import com.example.domain.gamification.PondBiome
import com.example.domain.gamification.PondCritter
import com.example.domain.gamification.SeasonalCalendar
import com.example.domain.gamification.SeasonalEncounterEngine
import com.example.domain.gamification.SeasonalEncounterPrize
import com.example.domain.gamification.SeasonalEvent
import com.example.domain.gamification.SlotOutcome
import com.example.domain.gamification.StampSetBonusDefinition
import com.example.domain.gamification.TadpoleDashResult
import com.example.domain.gamification.TadpoleWheelOutcome
import com.example.domain.gamification.TadpoleWheelPrize
import com.example.domain.gamification.WorldEncounter
import com.example.domain.gamification.WorldEncounterEngine
import com.example.domain.generator.english.EnglishGenHelpers
import com.example.domain.model.InputMode
import com.example.domain.model.MathQuestion
import com.example.ui.components.PendingFoodUnlockReveal
import com.example.ui.components.PendingFrogRewardReveal
import com.example.ui.components.PendingPetReveal
import com.example.ui.components.PendingStampReveal
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class NumberSproutViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MathsRepository(AppDatabase.getInstance(application))
    val soundPlayer = SoundEffectsPlayer()
    val speechEngine = UkSpeechEngine(application)
    val isSpeaking: StateFlow<Boolean> = speechEngine.isSpeaking

    private val _profilesLoaded = MutableStateFlow(false)
    val profilesLoaded: StateFlow<Boolean> = _profilesLoaded.asStateFlow()

    val profiles: StateFlow<List<ChildProfileEntity>> = repository.observeAllProfiles()
        .onEach { _profilesLoaded.value = true }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _activeProfileId = MutableStateFlow<Long?>(null)
    val activeProfileId: StateFlow<Long?> = _activeProfileId.asStateFlow()

    private val _activeProfileSnapshot = MutableStateFlow<ChildProfileEntity?>(null)
    val activeProfileSnapshot: StateFlow<ChildProfileEntity?> = _activeProfileSnapshot.asStateFlow()

    val activeProfile: StateFlow<ChildProfileEntity?> = _activeProfileId
        .flatMapLatest { id -> if (id == null) flowOf(null) else repository.observeProfile(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val activeProgress: StateFlow<List<CategoryProgressEntity>> = _activeProfileId
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.observeCategoryProgress(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeAchievements: StateFlow<List<UnlockedAchievementEntity>> = _activeProfileId
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.observeAchievements(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeCollectedStamps: StateFlow<List<CollectedStampEntity>> = _activeProfileId
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.observeCollectedStamps(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeUnlockedCollectibles: StateFlow<List<UnlockedPondCollectibleEntity>> = _activeProfileId
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.observeUnlockedCollectibles(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activePetCareStates: StateFlow<List<PetCareEntity>> = _activeProfileId
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.observePetCareStates(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeUnlockedPetFoods: StateFlow<List<UnlockedPetFoodEntity>> = _activeProfileId
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.observeUnlockedPetFoods(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeClaimedSetBonuses: StateFlow<List<ClaimedStampSetBonusEntity>> = _activeProfileId
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.observeClaimedSetBonuses(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentSessions: StateFlow<List<SessionRecordEntity>> = _activeProfileId
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.observeRecentSessions(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeMiniGameStats: StateFlow<List<MiniGameStatEntity>> = _activeProfileId
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.observeMiniGameStats(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _drillDownCategoryId = MutableStateFlow<String?>(null)
    val drillDownAttempts: StateFlow<List<AttemptLogEntity>> = combine(
        _activeProfileId,
        _drillDownCategoryId
    ) { pid, catId -> pid to catId }
        .flatMapLatest { (pid, catId) ->
            if (pid == null || catId == null) flowOf(emptyList())
            else repository.observeCategoryAttempts(pid, catId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _practiceState = MutableStateFlow(PracticeUiState())
    val practiceState: StateFlow<PracticeUiState> = _practiceState.asStateFlow()

    private val _lastSummary = MutableStateFlow<SessionSummaryUiState?>(null)
    val lastSummary: StateFlow<SessionSummaryUiState?> = _lastSummary.asStateFlow()

    private val _starBurstEvent = MutableStateFlow<StarBurstEvent?>(null)
    val starBurstEvent: StateFlow<StarBurstEvent?> = _starBurstEvent.asStateFlow()

    private val _shopState = MutableStateFlow(ShopUiState())
    val shopState: StateFlow<ShopUiState> = _shopState.asStateFlow()

    private val _lastDailyBonusOutcome = MutableStateFlow<DailyBonusClaimOutcome?>(null)
    val lastDailyBonusOutcome: StateFlow<DailyBonusClaimOutcome?> = _lastDailyBonusOutcome.asStateFlow()

    private val _petBondLevelUp = MutableStateFlow<PetCareEngine.BondLevelUpEvent?>(null)
    val petBondLevelUp: StateFlow<PetCareEngine.BondLevelUpEvent?> = _petBondLevelUp.asStateFlow()

    private val _shopEquipSparkleToken = MutableStateFlow(0)
    val shopEquipSparkleToken: StateFlow<Int> = _shopEquipSparkleToken.asStateFlow()

    val currentSeason: SeasonalEvent
        get() = SeasonalCalendar.currentSeason()

    private var isClaimingDailyBonus: Boolean = false

    // In-session mutable tracking state
    private var activeSubject: Subject = Subject.MATHS
    private var focusedCategoryId: String? = null
    private var focusedCategoryTitle: String? = null
    private var currentSessionId: Long = 0L
    private var sessionStartedAt: Long = 0L
    private var sessionStartMathsAgeMonths: Int = AdaptiveEngine.MIN_MATHS_AGE_MONTHS
    private var questionShownAtMs: Long = 0L
    private var globalConsecutiveWrong: Int = 0
    private var lastCategoryId: String? = null
    private var secondLastCategoryId: String? = null
    private var sessionFastCount: Int = 0
    private var sessionStarsEarned: Int = 0
    private var sessionDailyGoalCompleted: Boolean = false
    private var sessionDailyGoalAnsweredToday: Int = 0
    private var pendingShopItemsForEncounter: List<FrogAccessory> = emptyList()
    private var correctSinceLastEncounter: Int = 0
    private var queuedEncounter: WorldEncounter? = null
    private val pendingStampRevealQueue = ArrayDeque<PendingStampReveal>()
    private val pendingPetRevealQueue = ArrayDeque<PendingPetReveal>()
    private val pendingFoodUnlockQueue = ArrayDeque<PendingFoodUnlockReveal>()
    private val pendingFrogRewardQueue = ArrayDeque<PendingFrogRewardReveal>()
    private val pendingSetBonusQueue = ArrayDeque<StampSetBonusDefinition>()
    private val sessionLootItems = mutableListOf<SessionLootItem>()
    private var pendingCollectibleNotice: String? = null
    private var topicNoticeCounter: Long = 0L
    private var starBurstCounter: Long = 0L
    private val correctlyAnsweredSignatures = mutableSetOf<String>()
    private val answeredTimestamps = mutableMapOf<String, Long>()
    private var lastQuestionSignature: String? = null
    private val sessionCategoryStartSnapshot = mutableMapOf<String, CategoryProgressEntity>()
    private val sessionCategoryAttempts = mutableMapOf<String, Pair<Int, Int>>() // answered to correct
    private val sessionAchievementsEarned = mutableListOf<AchievementDefinition>()
    private val pendingBirthdayQueue = ArrayDeque<PendingFrogBirthday>()
    private val sessionCelebratedBirthdays = mutableListOf<Int>()
    private val persistenceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var autoAdvanceJob: Job? = null
    private var evaluateTurnJob: Job? = null
    private var isEvaluatingAnswer: Boolean = false
    private var isAdvancingTurn: Boolean = false
    private var isEncounterActionInFlight: Boolean = false
    private var isStartingSession: Boolean = false
    private var isFinishingSession: Boolean = false
    private var slotOutcomeRevealed: Boolean = false
    private var wheelOutcomeRevealed: Boolean = false
    private val purchasingAccessoryIds = mutableSetOf<String>()

    init {
        viewModelScope.launch {
            activeProfile.collect { profile ->
                if (profile != null) {
                    _activeProfileSnapshot.value = profile
                    soundPlayer.isEnabled = profile.soundEnabled
                    speechEngine.isEnabled = profile.ttsEnabled
                }
            }
        }
    }

    fun selectProfile(profileId: Long, playSound: Boolean = true) {
        val selected = profiles.value.firstOrNull { it.id == profileId }
        if (selected != null) {
            soundPlayer.isEnabled = selected.soundEnabled
            speechEngine.isEnabled = selected.ttsEnabled
        }
        if (playSound) {
            soundPlayer.playTap()
        }
        val switchingProfile = _activeProfileId.value != profileId
        if (switchingProfile) {
            autoAdvanceJob?.cancel()
            speechEngine.stop()
            _drillDownCategoryId.value = null
            _lastSummary.value = null
            _shopState.value = ShopUiState()
            _lastDailyBonusOutcome.value = null
        }
        _activeProfileSnapshot.value = selected
        _activeProfileId.value = profileId
        viewModelScope.launch {
            repository.ensureAllCategoriesSeeded(profileId)
        }
    }

    fun clearActiveProfile() {
        flushActiveSessionTimestamp()
        autoAdvanceJob?.cancel()
        speechEngine.stop()
        soundPlayer.isEnabled = true
        speechEngine.isEnabled = true
        _activeProfileId.value = null
        _activeProfileSnapshot.value = null
        _drillDownCategoryId.value = null
        _lastSummary.value = null
        _shopState.value = ShopUiState()
        _lastDailyBonusOutcome.value = null
        pendingFoodUnlockQueue.clear()
        pendingFrogRewardQueue.clear()
        pendingBirthdayQueue.clear()
        sessionCelebratedBirthdays.clear()
        _practiceState.value = PracticeUiState()
    }

    fun createProfile(
        name: String,
        avatarKey: String,
        onCreated: (Long) -> Unit
    ) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        viewModelScope.launch {
            val created = repository.createProfile(cleanName, avatarKey, startingYearGroup = 0)
            _activeProfileSnapshot.value = created
            _activeProfileId.value = created.id
            soundPlayer.playCorrect(2)
            onCreated(created.id)
        }
    }

    fun updateProfileDetails(profileId: Long, name: String, avatarKey: String) {
        viewModelScope.launch {
            val existing = repository.getProfile(profileId) ?: return@launch
            val cleanName = name.trim().ifEmpty { existing.name }
            repository.updateProfile(existing.copy(name = cleanName, avatarKey = avatarKey))
            soundPlayer.playCorrect(1)
        }
    }

    fun deleteProfile(profileId: Long) {
        soundPlayer.playBackNav()
        viewModelScope.launch {
            if (_activeProfileId.value == profileId) {
                autoAdvanceJob?.cancel()
                speechEngine.stop()
                _activeProfileId.value = null
                _activeProfileSnapshot.value = null
                _drillDownCategoryId.value = null
                _lastSummary.value = null
                _shopState.value = ShopUiState()
                _lastDailyBonusOutcome.value = null
                _practiceState.value = PracticeUiState()
            }
            repository.deleteProfile(profileId)
        }
    }

    fun toggleSound() {
        val profile = activeProfile.value ?: _activeProfileSnapshot.value ?: return
        val next = !profile.soundEnabled
        soundPlayer.isEnabled = next
        if (next) soundPlayer.playTap()
        viewModelScope.launch {
            repository.setSoundEnabled(profile.id, next)
        }
    }

    fun toggleTts() {
        val profile = activeProfile.value ?: _activeProfileSnapshot.value ?: return
        val next = !profile.ttsEnabled
        speechEngine.isEnabled = next
        if (next) {
            soundPlayer.playTap()
            speakCurrentQuestion()
        } else {
            speechEngine.stop()
        }
        viewModelScope.launch {
            repository.setTtsEnabled(profile.id, next)
        }
    }

    fun dismissPetBondLevelUp() {
        _petBondLevelUp.value = null
    }

    fun setDrillDownCategory(categoryId: String?) {
        _drillDownCategoryId.value = categoryId
    }

    fun startPracticeSession(
        subject: Subject = Subject.MATHS,
        focusedCategoryId: String? = null,
        onReady: () -> Unit = {}
    ) {
        if (isStartingSession) return
        val profileId = _activeProfileId.value ?: return
        isStartingSession = true
        autoAdvanceJob?.cancel()
        speechEngine.stop()
        viewModelScope.launch {
            try {
                // Let any in-flight autosave finish before starting a new session
                evaluateTurnJob?.join()
                val profile = repository.getProfile(profileId) ?: return@launch
                var progress = repository.ensureAllCategoriesSeeded(profileId)
                if (progress.isEmpty()) {
                    progress = AdaptiveEngine.seedInitialProgress(profileId, profile.startingYearGroup)
                    repository.upsertAllProgress(progress)
                }

                activeSubject = subject
                this@NumberSproutViewModel.focusedCategoryId = focusedCategoryId
                this@NumberSproutViewModel.focusedCategoryTitle = focusedCategoryId?.let {
                    runCatching { CurriculumRegistry.getCategory(it).title }.getOrNull()
                }
                sessionStartedAt = System.currentTimeMillis()
                sessionStartMathsAgeMonths = if (subject == Subject.ENGLISH) {
                    profile.englishAgeMonths
                } else {
                    profile.mathsAgeMonths
                }
                // Session row is created atomically on the first answered turn so 0-question exits never leave orphan rows.
                currentSessionId = 0L
                globalConsecutiveWrong = 0
                lastCategoryId = null
                secondLastCategoryId = null
                sessionFastCount = 0
                sessionStarsEarned = 0
                sessionDailyGoalCompleted = false
                sessionDailyGoalAnsweredToday = DailyMiniGoalEngine.evaluateStatus(
                    profile.dailyGoalDate,
                    profile.dailyGoalCount,
                    profile.dailyGoalClaimedDate
                ).answeredToday
                pendingShopItemsForEncounter = emptyList()
                correctSinceLastEncounter = 0
                queuedEncounter = null
                pendingStampRevealQueue.clear()
                pendingPetRevealQueue.clear()
                pendingFoodUnlockQueue.clear()
                pendingFrogRewardQueue.clear()
                pendingSetBonusQueue.clear()
                sessionLootItems.clear()
                pendingCollectibleNotice = null
                val answeredHistory = repository.getAnsweredQuestions(profileId)
                correctlyAnsweredSignatures.clear()
                answeredTimestamps.clear()
                for (entry in answeredHistory) {
                    if (entry.lastWasCorrect) {
                        correctlyAnsweredSignatures.add(entry.signature)
                    }
                    answeredTimestamps[entry.signature] = entry.lastAnsweredAt
                }
                lastQuestionSignature = null
                sessionCategoryStartSnapshot.clear()
                sessionCategoryAttempts.clear()
                sessionAchievementsEarned.clear()
                pendingBirthdayQueue.clear()
                sessionCelebratedBirthdays.clear()
                isEvaluatingAnswer = false
                isAdvancingTurn = false
                isEncounterActionInFlight = false
                slotOutcomeRevealed = false
                wheelOutcomeRevealed = false

                progress.forEach { sessionCategoryStartSnapshot[it.categoryId] = it }

                val plan = withContext(Dispatchers.Default) {
                    AdaptiveEngine.selectNextQuestion(
                        progressList = progress,
                        globalConsecutiveWrong = 0,
                        lastCategoryId = null,
                        secondLastCategoryId = null,
                        subject = subject,
                        recentQuestionSignatures = correctlyAnsweredSignatures,
                        lastQuestionSignature = lastQuestionSignature,
                        answeredTimestamps = answeredTimestamps,
                        focusedCategoryId = this@NumberSproutViewModel.focusedCategoryId
                    )
                }
                persistNewlyUnlocked(profileId, progress, plan.newlyUnlockedCategoryIds)
                lastQuestionSignature = AdaptiveEngine.questionSignature(plan.question)

                questionShownAtMs = System.currentTimeMillis()
                _practiceState.value = PracticeUiState(
                    isActive = true,
                    activeSubject = subject,
                    focusedCategoryId = this@NumberSproutViewModel.focusedCategoryId,
                    focusedCategoryTitle = this@NumberSproutViewModel.focusedCategoryTitle,
                    currentQuestion = plan.question,
                    selectionReason = plan.reason,
                    userInput = "",
                    selectedTileIndices = emptyList(),
                    feedback = AnswerFeedback.Idle,
                    currentStreak = 0,
                    bestSessionStreak = 0,
                    sessionQuestionsCount = 0,
                    sessionCorrectCount = 0,
                    currentLevelNumber = profile.levelsCompleted + 1,
                    levelsCompletedTotal = profile.levelsCompleted,
                    newlyUnlockedTopicNotice = null
                )
                soundPlayer.playTap()
                speakIfAuto(plan.question)
                onReady()
            } finally {
                isStartingSession = false
            }
        }
    }

    private fun speakIfAuto(question: MathQuestion) {
        if (question.autoSpeak && speechEngine.isEnabled && !question.speechText.isNullOrBlank()) {
            speechEngine.speak(question.speechText)
        }
    }

    fun speakCurrentQuestion() {
        val question = _practiceState.value.currentQuestion ?: return
        val spoken = QuestionSpeechFormatter.format(question)
        if (spoken.isNotBlank()) {
            speechEngine.speak(spoken, force = true)
        }
    }

    fun speakCurrentPrompt(slow: Boolean = false) {
        val text = _practiceState.value.currentQuestion?.speechText ?: return
        if (slow) speechEngine.speakSlow(text, force = true) else speechEngine.speak(text, force = true)
    }

    fun speakCurrentSentence() {
        val text = _practiceState.value.currentQuestion?.speechSentence ?: return
        speechEngine.speak(text, force = true)
    }

    private fun emitStarBurst(amount: Int, label: String) {
        if (amount <= 0) return
        starBurstCounter += 1L
        _starBurstEvent.value = StarBurstEvent(
            id = starBurstCounter,
            amount = amount,
            label = label
        )
        soundPlayer.playStarCollect(amount)
    }

    fun consumeStarBurst(eventId: Long) {
        if (_starBurstEvent.value?.id == eventId) {
            _starBurstEvent.value = null
        }
    }

    fun appendKeypadInput(token: String) {
        val current = _practiceState.value
        if (!canAcceptInput(current)) return
        if (token == "." && current.userInput.contains(".")) return
        val maxLen = maxOf(10, (current.currentQuestion?.correctAnswer?.length ?: 6) + 2)
        if (current.userInput.length >= maxLen) return
        val nextText = if (token == "." && current.userInput.isEmpty()) "0." else current.userInput + token
        _practiceState.update { it.copy(userInput = nextText) }

        val question = current.currentQuestion
        if (question != null && AnswerMatcher.shouldAutoSubmitKeypad(nextText, question.correctAnswer)) {
            evaluateAnswer(nextText)
        } else {
            soundPlayer.playTap()
        }
    }

    fun backspaceKeypad() {
        val current = _practiceState.value
        if (!canAcceptInput(current)) return
        if (current.userInput.isEmpty()) return
        soundPlayer.playTap()
        _practiceState.update { it.copy(userInput = it.userInput.dropLast(1)) }
    }

    fun submitChoice(choice: String) {
        val current = _practiceState.value
        if (!canAcceptInput(current)) return
        _practiceState.update { it.copy(userInput = choice) }
        evaluateAnswer(choice)
    }

    fun submitKeypadAnswer() {
        val current = _practiceState.value
        if (!canAcceptInput(current)) return
        val answer = current.userInput.trim()
        if (answer.isEmpty()) return
        evaluateAnswer(answer)
    }

    private fun canAcceptInput(state: PracticeUiState): Boolean =
        !isEvaluatingAnswer &&
            !isAdvancingTurn &&
            state.feedback is AnswerFeedback.Idle &&
            state.pendingEncounter == null &&
            state.pendingStampReveal == null &&
            state.pendingPetReveal == null &&
            state.pendingFoodUnlock == null &&
            state.pendingFrogReward == null &&
            state.pendingSetBonus == null &&
            state.pendingBatchedRewards.isEmpty() &&
            state.pendingBirthday == null

    fun useHintForCurrentQuestion() {
        val current = _practiceState.value
        if (!canAcceptInput(current) || current.hintUsedForCurrentQuestion) return
        val question = current.currentQuestion ?: return
        val hint = QuestionHintEngine.buildHint(question)
        soundPlayer.playTabSwitch()
        _practiceState.update {
            it.copy(
                hintUsedForCurrentQuestion = true,
                hintText = hint.tipText,
                eliminatedChoiceIndices = hint.eliminatedChoiceIndices,
                hintRevealedPrefix = hint.revealedPrefix
            )
        }
    }

    fun skipCorrectAutoAdvance() {
        val state = _practiceState.value
        if (state.feedback !is AnswerFeedback.Correct || isAdvancingTurn) return
        autoAdvanceJob?.cancel()
        isAdvancingTurn = true
        viewModelScope.launch {
            try {
                advanceToNextOrAchievement()
            } finally {
                isAdvancingTurn = false
            }
        }
    }

    fun dismissTopicNotice() {
        _practiceState.update { it.copy(newlyUnlockedTopicNotice = null) }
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
        val current = _practiceState.value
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
        _practiceState.update { it.copy(selectedTileIndices = nextIndices, userInput = assembled) }

        if (nextIndices.size >= maxSlots && AnswerMatcher.answersMatch(assembled, question.correctAnswer)) {
            evaluateAnswer(assembled)
        } else {
            soundPlayer.playTap()
        }
    }

    fun removePlacedSlot(slotPos: Int) {
        val current = _practiceState.value
        if (!canAcceptInput(current)) return
        val question = current.currentQuestion ?: return
        if (slotPos !in current.selectedTileIndices.indices) return

        val nextIndices = current.selectedTileIndices.toMutableList().apply { removeAt(slotPos) }
        val assembled = assembleSelectedTiles(question, nextIndices)
        soundPlayer.playTap()
        _practiceState.update { it.copy(selectedTileIndices = nextIndices, userInput = assembled) }
    }

    fun backspaceTile() {
        val current = _practiceState.value
        if (!canAcceptInput(current) || current.selectedTileIndices.isEmpty()) return
        val question = current.currentQuestion ?: return
        val nextIndices = current.selectedTileIndices.dropLast(1)
        val assembled = assembleSelectedTiles(question, nextIndices)
        soundPlayer.playTap()
        _practiceState.update { it.copy(selectedTileIndices = nextIndices, userInput = assembled) }
    }

    fun clearSelectedTiles() {
        val current = _practiceState.value
        if (!canAcceptInput(current) || current.selectedTileIndices.isEmpty()) return
        soundPlayer.playTap()
        _practiceState.update { it.copy(selectedTileIndices = emptyList(), userInput = "") }
    }

    fun submitAssembledTiles() {
        val current = _practiceState.value
        if (!canAcceptInput(current)) return
        val answer = current.userInput.trim()
        if (answer.isEmpty()) return
        evaluateAnswer(answer)
    }

    fun submitTappedWord(rawToken: String) {
        val current = _practiceState.value
        if (!canAcceptInput(current)) return
        val cleaned = EnglishGenHelpers.cleanToken(rawToken)
        if (cleaned.isEmpty()) return
        _practiceState.update { it.copy(userInput = cleaned) }
        evaluateAnswer(cleaned)
    }

    fun submitPunctuationGap(tokenIndex: Int) {
        val current = _practiceState.value
        if (!canAcceptInput(current)) return
        val question = current.currentQuestion ?: return
        val token = question.sentenceTokens.getOrNull(tokenIndex) ?: return
        val mark = question.punctuationMarkToPlace ?: ","
        val submitted = "$token$mark"
        _practiceState.update { it.copy(userInput = submitted) }
        evaluateAnswer(submitted)
    }

    private fun evaluateAnswer(submittedRaw: String) {
        if (isEvaluatingAnswer) return
        val profileId = _activeProfileId.value ?: return
        val state = _practiceState.value
        val question = state.currentQuestion ?: return
        isEvaluatingAnswer = true
        speechEngine.stop()
        val responseTimeMs = (System.currentTimeMillis() - questionShownAtMs).coerceAtLeast(300L)

        val isCaseSensitiveChoice = question.inputMode == InputMode.MULTIPLE_CHOICE &&
            question.choices.any { it != question.correctAnswer && it.equals(question.correctAnswer, ignoreCase = true) }
        val isCorrect = AnswerMatcher.answersMatch(submittedRaw, question.correctAnswer, caseSensitive = isCaseSensitiveChoice)

        evaluateTurnJob = viewModelScope.launch {
            try {
            val profile = repository.getProfile(profileId) ?: return@launch
            val allProgress = repository.getCategoryProgress(profileId).toMutableList()
            val idx = allProgress.indexOfFirst { it.categoryId == question.categoryId }
            val currentCatProgress = if (idx >= 0) {
                allProgress[idx]
            } else {
                CategoryProgressEntity(profileId = profileId, categoryId = question.categoryId, isUnlocked = true)
            }

            if (!sessionCategoryStartSnapshot.containsKey(question.categoryId)) {
                sessionCategoryStartSnapshot[question.categoryId] = currentCatProgress
            }

            val outcome = AdaptiveEngine.scoreAttempt(
                current = currentCatProgress,
                relativeScale = question.relativeScale,
                isCorrect = isCorrect,
                rawResponseTimeMs = responseTimeMs
            )

            if (idx >= 0) {
                allProgress[idx] = outcome.updatedProgress
            } else {
                allProgress.add(outcome.updatedProgress)
            }

            val prevPair = sessionCategoryAttempts[question.categoryId] ?: (0 to 0)
            sessionCategoryAttempts[question.categoryId] =
                (prevPair.first + 1) to (prevPair.second + if (isCorrect) 1 else 0)

            val newStreak = if (isCorrect) state.currentStreak + 1 else 0
            val newBestSessionStreak = maxOf(state.bestSessionStreak, newStreak)
            val nextQuestionsCount = state.sessionQuestionsCount + 1
            val nextCorrectCount = state.sessionCorrectCount + if (isCorrect) 1 else 0

            if (isCorrect) {
                globalConsecutiveWrong = 0
                if (outcome.isFastFluency) sessionFastCount++
            } else {
                globalConsecutiveWrong++
            }

            val newSubjectComposite = AdaptiveEngine.computeCompositeScore(allProgress, activeSubject)
            val newSubjectAge = AdaptiveEngine.compositeToMathsAgeMonths(newSubjectComposite)

            // Every completed level = +1 star!
            val levelStarsEarned = if (isCorrect) AccessoryCatalog.STARS_PER_LEVEL else 0
            val newLevelsCompleted = profile.levelsCompleted + if (isCorrect) 1 else 0

            // Check for new Achievement Stamps (every achievement = +5 stars + its mapped Stamp!)
            val alreadyUnlocked = repository.getUnlockedAchievements(profileId).map { it.achievementId }.toSet()
            val newBestStreakOverall = maxOf(profile.bestStreak, newStreak)
            val newlyEarned = AdaptiveEngine.evaluateNewAchievements(
                alreadyUnlockedIds = alreadyUnlocked,
                totalQuestionsAnswered = profile.totalQuestionsAnswered + 1,
                totalCorrect = profile.totalCorrect + if (isCorrect) 1 else 0,
                currentStreak = newStreak,
                sessionFastCount = sessionFastCount,
                progressList = allProgress,
                startMathsAgeMonths = sessionStartMathsAgeMonths,
                newMathsAgeMonths = newSubjectAge,
                levelsCompleted = newLevelsCompleted,
                bestStreak = newBestStreakOverall
            )

            // Evaluate Frog Learning Age birthday milestones (turning 5..11 years old!)
            val nextMathsAge = if (activeSubject == Subject.ENGLISH) profile.mathsAgeMonths else newSubjectAge
            val nextEnglishAge = if (activeSubject == Subject.ENGLISH) newSubjectAge else profile.englishAgeMonths
            val newFrogAgeMonths = AdaptiveEngine.computeFrogLearningAgeMonths(nextMathsAge, nextEnglishAge)
            val crossedBirthdayAges = AdaptiveEngine.evaluateBirthdayMilestones(
                previousHighestAgeCelebrated = profile.highestBirthdayAgeCelebrated,
                newFrogAgeMonths = newFrogAgeMonths
            )
            val updatedHighestBirthday = maxOf(
                profile.highestBirthdayAgeCelebrated,
                crossedBirthdayAges.maxOrNull() ?: profile.highestBirthdayAgeCelebrated
            )

            val dailyGoalResult = DailyMiniGoalEngine.recordAnsweredQuestion(
                dailyGoalDate = profile.dailyGoalDate,
                dailyGoalCount = profile.dailyGoalCount,
                dailyGoalClaimedDate = profile.dailyGoalClaimedDate
            )
            sessionDailyGoalAnsweredToday = dailyGoalResult.newCount
            if (dailyGoalResult.justCompleted) {
                sessionDailyGoalCompleted = true
                sessionLootItems.add(
                    SessionLootItem.BonusStarsLoot(
                        stars = dailyGoalResult.starsAwarded,
                        label = "Daily Goal!",
                        subtitle = "+${dailyGoalResult.starsAwarded} ★ & ${dailyGoalResult.keysAwarded} Key"
                    )
                )
            }

            val achievementStarsEarned = newlyEarned.size * AccessoryCatalog.STARS_PER_ACHIEVEMENT
            val birthdayStarsEarned = crossedBirthdayAges.size * FrogBirthdayEngine.BIRTHDAY_BONUS_STARS
            val totalTurnStars = levelStarsEarned + achievementStarsEarned + birthdayStarsEarned + dailyGoalResult.starsAwarded
            sessionStarsEarned += totalTurnStars

            if (crossedBirthdayAges.isNotEmpty()) {
                val ownedAcc = profile.parsedOwnedAccessories()
                val ownedStampIds = repository.getCollectedStamps(profileId).map { it.stampId }.toSet()
                val ownedCollectibleIds = repository.getUnlockedCollectibles(profileId).map { it.collectibleId }.toSet()
                val ownedFoodIds = repository.getUnlockedPetFoods(profileId).map { it.foodId }.toSet()
                for (birthdayYear in crossedBirthdayAges) {
                    sessionCelebratedBirthdays.add(birthdayYear)
                    pendingBirthdayQueue.addLast(
                        FrogBirthdayEngine.createPendingBirthday(
                            ageYears = birthdayYear,
                            ownedAccessoryIds = ownedAcc,
                            ownedStampIds = ownedStampIds,
                            ownedCollectibleIds = ownedCollectibleIds,
                            ownedFoodIds = ownedFoodIds,
                            levelsCompleted = newLevelsCompleted
                        )
                    )
                }
            }

            if (isCorrect) {
                // Big hot-streak milestone (every 15+ streak): spawn celebratory Tadpole Wheel of Fortune!
                if (WorldEncounterEngine.shouldTriggerTadpoleWheel(newStreak)) {
                    queuedEncounter = WorldEncounter.TadpoleWheel(streakMilestone = newStreak)
                    correctSinceLastEncounter = 0
                } else {
                    // Random pond encounters (~every 10 correct answers): PondShop (most common!), Slot, Chest, Lily Pads, Frog Hop, mini-games & Seasonal Surprise
                    correctSinceLastEncounter++
                    if (queuedEncounter == null && WorldEncounterEngine.shouldTriggerEncounter(correctSinceLastEncounter)) {
                        val ownedStampIds = repository.getCollectedStamps(profileId).map { it.stampId }.toSet()
                        val ownedFoodIds = repository.getUnlockedPetFoods(profileId).map { it.foodId }.toSet()
                        val ownedCritterIds = repository.getUnlockedCollectibles(profileId).map { it.collectibleId }.toSet()
                        val bestByGame = repository.getMiniGameStats(profileId).associate { it.gameId to it.highScore }
                        val rolled = WorldEncounterEngine.rollWorldEncounter(
                            currentKeys = profile.keys + dailyGoalResult.keysAwarded,
                            ownedStampIds = ownedStampIds,
                            ownedFoodIds = ownedFoodIds,
                            ownedCritterIds = ownedCritterIds,
                            activeSeason = SeasonalCalendar.currentSeason()
                        )
                        queuedEncounter = when (rolled) {
                            is WorldEncounter.PondShop -> {
                                val ownedAcc = profile.parsedOwnedAccessories()
                                val shopItems = AccessoryCatalog.rollShopItems(
                                    ownedIds = ownedAcc,
                                    levelsCompleted = newLevelsCompleted,
                                    activeSeason = currentSeason
                                )
                                pendingShopItemsForEncounter = shopItems
                                val nextStars = profile.stars + totalTurnStars
                                rolled.copy(
                                    offeredItemIds = shopItems.map { it.id },
                                    previewRarities = shopItems.map { it.rarity },
                                    maxAffordable = shopItems.any { it.price <= nextStars }
                                )
                            }
                            is WorldEncounter.FlyFrenzy -> rolled.copy(bestScore = bestByGame[MiniGameId.FLY_FRENZY.id] ?: 0)
                            is WorldEncounter.FrogspawnDefence -> rolled.copy(bestScore = bestByGame[MiniGameId.FROGSPAWN_DEFENCE.id] ?: 0)
                            is WorldEncounter.TadpoleDash -> rolled.copy(bestScore = bestByGame[MiniGameId.TADPOLE_DASH.id] ?: 0)
                            is WorldEncounter.CroakChorus -> rolled.copy(bestScore = bestByGame[MiniGameId.CROAK_CHORUS.id] ?: 0)
                            is WorldEncounter.LilyPadLeap -> rolled.copy(bestScore = bestByGame[MiniGameId.LILY_PAD_LEAP.id] ?: 0)
                            is WorldEncounter.PebbleSkim -> rolled.copy(bestScore = bestByGame[MiniGameId.PEBBLE_SKIM.id] ?: 0)
                            is WorldEncounter.FireflyConnect -> rolled.copy(bestScore = bestByGame[MiniGameId.FIREFLY_CONNECT.id] ?: 0)
                            else -> rolled
                        }
                        correctSinceLastEncounter = 0
                    }
                }
            }

            val updatedProfile = if (activeSubject == Subject.ENGLISH) {
                profile.copy(
                    totalQuestionsAnswered = profile.totalQuestionsAnswered + 1,
                    totalCorrect = profile.totalCorrect + if (isCorrect) 1 else 0,
                    bestStreak = maxOf(profile.bestStreak, newStreak),
                    englishCompositeScore = newSubjectComposite,
                    englishAgeMonths = newSubjectAge,
                    stars = profile.stars + totalTurnStars,
                    keys = profile.keys + dailyGoalResult.keysAwarded,
                    levelsCompleted = newLevelsCompleted,
                    highestBirthdayAgeCelebrated = updatedHighestBirthday,
                    dailyGoalDate = dailyGoalResult.newDateKey,
                    dailyGoalCount = dailyGoalResult.newCount,
                    dailyGoalClaimedDate = dailyGoalResult.newClaimedDate
                )
            } else {
                profile.copy(
                    totalQuestionsAnswered = profile.totalQuestionsAnswered + 1,
                    totalCorrect = profile.totalCorrect + if (isCorrect) 1 else 0,
                    bestStreak = maxOf(profile.bestStreak, newStreak),
                    compositeScore = newSubjectComposite,
                    mathsAgeMonths = newSubjectAge,
                    stars = profile.stars + totalTurnStars,
                    keys = profile.keys + dailyGoalResult.keysAwarded,
                    levelsCompleted = newLevelsCompleted,
                    highestBirthdayAgeCelebrated = updatedHighestBirthday,
                    dailyGoalDate = dailyGoalResult.newDateKey,
                    dailyGoalCount = dailyGoalResult.newCount,
                    dailyGoalClaimedDate = dailyGoalResult.newClaimedDate
                )
            }

            val now = System.currentTimeMillis()
            val progressById = allProgress.associateBy { it.categoryId }
            val diffEntities = buildSessionCategoryDiffEntities(progressById)
            val sessionSnapshot = SessionRecordEntity(
                id = currentSessionId,
                profileId = profileId,
                subject = activeSubject.id,
                startedAt = sessionStartedAt,
                endedAt = now,
                questionsCount = nextQuestionsCount,
                correctCount = nextCorrectCount,
                bestStreak = newBestSessionStreak,
                startMathsAgeMonths = sessionStartMathsAgeMonths,
                endMathsAgeMonths = newSubjectAge
            )
            val attempt = AttemptLogEntity(
                profileId = profileId,
                sessionId = currentSessionId,
                categoryId = question.categoryId,
                level = question.level,
                relativeScale = question.relativeScale,
                isCorrect = isCorrect,
                responseTimeMs = outcome.clampedTimeMs,
                masteryDelta = outcome.masteryDelta,
                timestamp = now
            )

            val questionSig = AdaptiveEngine.questionSignature(question)

            // Persist the entire turn + complete session record + earned stars + Achievement Stamps atomically
            val autosaveResult = withContext(NonCancellable) {
                repository.autosaveTurn(
                    session = sessionSnapshot,
                    updatedProgress = outcome.updatedProgress,
                    attempt = attempt,
                    updatedProfile = updatedProfile,
                    unlockedAchievementIds = newlyEarned.map { it.id },
                    categoryDiffs = diffEntities,
                    questionSignature = questionSig
                )
            }
            currentSessionId = autosaveResult.sessionId
            enqueueCompletedSetBonuses(autosaveResult.newlyCompletedSets)

            if (isCorrect) {
                correctlyAnsweredSignatures.add(questionSig)
                val milestoneCollectibles = withContext(NonCancellable) {
                    repository.unlockCollectiblesIfMilestoneReached(profileId, newLevelsCompleted)
                }
                if (milestoneCollectibles.isNotEmpty()) {
                    val sourceLabel = "Level $newLevelsCompleted Milestone"
                    milestoneCollectibles.forEach { item ->
                        when (item) {
                            is PondCritter -> {
                                sessionLootItems.add(SessionLootItem.PetLoot(item.id, item.name, item.rarity.label))
                                pendingPetRevealQueue.addLast(
                                    PendingPetReveal(
                                        critter = item,
                                        sourceLabel = "$sourceLabel!"
                                    )
                                )
                            }
                            is FrogSkin -> {
                                sessionLootItems.add(SessionLootItem.SkinLoot(item.id, item.name, item.rarity.label))
                                pendingFrogRewardQueue.addLast(
                                    PendingFrogRewardReveal.Skin(
                                        skin = item,
                                        sourceLabel = sourceLabel
                                    )
                                )
                            }
                            is PondBiome -> {
                                sessionLootItems.add(SessionLootItem.BiomeLoot(item.id, item.name, item.rarity.label))
                                pendingFrogRewardQueue.addLast(
                                    PendingFrogRewardReveal.Biome(
                                        biome = item,
                                        sourceLabel = sourceLabel
                                    )
                                )
                            }
                        }
                    }
                }
                val unlockedLooks = FrogAppearanceUnlocks.newlyUnlockedAtLevel(newLevelsCompleted)
                if (unlockedLooks.isNotEmpty()) {
                    val sourceLabel = "Level $newLevelsCompleted Milestone"
                    unlockedLooks.forEach { traitEvent ->
                        sessionLootItems.add(SessionLootItem.TraitLoot(traitEvent.traitName, traitEvent.tabLabel))
                        pendingFrogRewardQueue.addLast(
                            PendingFrogRewardReveal.FrogLookTrait(
                                trait = traitEvent,
                                sourceLabel = sourceLabel
                            )
                        )
                    }
                }
            } else {
                // Missed questions remain eligible for future review
                correctlyAnsweredSignatures.remove(questionSig)
            }
            answeredTimestamps[questionSig] = now

            for (ach in newlyEarned) {
                sessionAchievementsEarned.add(ach)
                val earnedStamp = FrogStampCatalog.byId(ach.stampId)
                if (earnedStamp != null) {
                    sessionLootItems.add(
                        SessionLootItem.StampLoot(earnedStamp.id, earnedStamp.name, "Achievement")
                    )
                    pendingStampRevealQueue.addLast(
                        PendingStampReveal(
                            stamp = earnedStamp,
                            isDuplicate = false,
                            newCount = 1,
                            duplicateBonusStars = 0,
                            achievementTitle = ach.title,
                            achievementSubtitle = ach.subtitle,
                            achievementBonusStars = AccessoryCatalog.STARS_PER_ACHIEVEMENT
                        )
                    )
                }
            }

            secondLastCategoryId = lastCategoryId
            lastCategoryId = question.categoryId

            val feedback = if (isCorrect) {
                soundPlayer.playCorrect(newStreak)
                emitStarBurst(
                    amount = AccessoryCatalog.STARS_PER_LEVEL + dailyGoalResult.starsAwarded,
                    label = if (dailyGoalResult.justCompleted) "+${1 + dailyGoalResult.starsAwarded} ★ Daily Goal!" else "+1 ★"
                )
                AnswerFeedback.Correct(
                    message = if (outcome.isFastFluency) "Lightning fast!" else PRAISE_MESSAGES[newStreak % PRAISE_MESSAGES.size],
                    isFast = outcome.isFastFluency
                )
            } else {
                soundPlayer.playWrong()
                AnswerFeedback.Incorrect(
                    correctAnswer = formatAnswerWithUnit(question.correctAnswer, question.unitSuffix),
                    explanation = question.explanation
                )
            }

            _practiceState.update {
                it.copy(
                    feedback = feedback,
                    wrongAnswerShakeToken = if (isCorrect) it.wrongAnswerShakeToken else it.wrongAnswerShakeToken + 1,
                    currentStreak = newStreak,
                    bestSessionStreak = newBestSessionStreak,
                    sessionQuestionsCount = nextQuestionsCount,
                    sessionCorrectCount = nextCorrectCount,
                    levelsCompletedTotal = newLevelsCompleted
                )
            }

            // Relaxed readable advance (tap anywhere to skip immediately!)
            autoAdvanceJob?.cancel()
            if (isCorrect) {
                val advanceDelayMs = if (speechEngine.isEnabled && question.autoSpeak) 980L else 720L
                autoAdvanceJob = viewModelScope.launch {
                    delay(advanceDelayMs)
                    if (isAdvancingTurn) return@launch
                    isAdvancingTurn = true
                    try {
                        advanceToNextOrAchievement()
                    } finally {
                        isAdvancingTurn = false
                    }
                }
            }
            } finally {
                isEvaluatingAnswer = false
            }
        }
    }

    fun continueAfterFeedback() {
        if (isAdvancingTurn) return
        isAdvancingTurn = true
        autoAdvanceJob?.cancel()
        soundPlayer.playTap()
        viewModelScope.launch {
            try {
                advanceToNextOrAchievement()
            } finally {
                isAdvancingTurn = false
            }
        }
    }


    fun pickBirthdayGift(index: Int) {
        if (isEncounterActionInFlight) return
        val current = _practiceState.value.pendingBirthday ?: return
        if (current.pickedIndex != null || index !in current.giftOptions.indices) return
        soundPlayer.playBirthdayBalloonPop()
        _practiceState.update { state ->
            val bday = state.pendingBirthday ?: return@update state
            state.copy(pendingBirthday = bday.copy(pickedIndex = index))
        }
    }

    fun claimBirthdayGiftAndContinue(equipIfPossible: Boolean) {
        if (isAdvancingTurn || isEncounterActionInFlight) return
        val profileId = _activeProfileId.value ?: return
        val birthday = _practiceState.value.pendingBirthday ?: return
        val pickedGift = birthday.pickedGift ?: return
        if (birthday.isClaimed) return

        isAdvancingTurn = true
        isEncounterActionInFlight = true
        _practiceState.update { state ->
            val bday = state.pendingBirthday ?: return@update state
            state.copy(pendingBirthday = bday.copy(isClaimed = true))
        }

        viewModelScope.launch {
            try {
                val result = withContext(NonCancellable) {
                    repository.applyBirthdayGift(
                        profileId = profileId,
                        gift = pickedGift,
                        birthdayAgeYears = birthday.ageYears,
                        equipIfPossible = equipIfPossible
                    )
                }
                if (result != null) {
                    enqueueCompletedSetBonuses(result.newlyCompletedSets)
                }
                when (pickedGift) {
                    is FrogBirthdayGift.BonusBundle -> {
                        sessionStarsEarned += pickedGift.stars
                        emitStarBurst(pickedGift.stars, "+${pickedGift.stars} ★ Birthday Gift!")
                        if (pickedGift.keys > 0) soundPlayer.playKeyCollect()
                    }
                    is FrogBirthdayGift.Stamp -> {
                        soundPlayer.playStampPress(pickedGift.stamp.rarity.ordinal)
                        if (pickedGift.duplicateBonusStars > 0) {
                            sessionStarsEarned += pickedGift.duplicateBonusStars
                            emitStarBurst(pickedGift.duplicateBonusStars, "+${pickedGift.duplicateBonusStars} ★ Foil!")
                        }
                    }
                    is FrogBirthdayGift.Accessory -> {
                        if (equipIfPossible) soundPlayer.playEquip() else soundPlayer.playShopBuy()
                    }
                    is FrogBirthdayGift.Collectible -> {
                        soundPlayer.playPetUnlocked(pickedGift.item.rarity.ordinal)
                    }
                    is FrogBirthdayGift.PetFood -> {
                        soundPlayer.playFoodUnlocked(pickedGift.food.rarity.ordinal)
                    }
                }
                _practiceState.update { it.copy(pendingBirthday = null) }
                advanceToNextOrAchievement()
            } finally {
                isEncounterActionInFlight = false
                isAdvancingTurn = false
            }
        }
    }

    private suspend fun advanceToNextOrAchievement() {
        if (pendingBirthdayQueue.isNotEmpty()) {
            val nextBirthday = pendingBirthdayQueue.removeFirst()
            soundPlayer.playBirthdayFanfare()
            emitStarBurst(nextBirthday.birthdayStarsBonus, "+${nextBirthday.birthdayStarsBonus} ★ Happy Birthday!")
            _practiceState.update {
                it.copy(
                    feedback = AnswerFeedback.Idle,
                    pendingStampReveal = null,
                    pendingBatchedRewards = emptyList(),
                    pendingBirthday = nextBirthday
                )
            }
            return
        }
        drainNextRewardOrEncounter()
    }

    /**
     * Unified reward & encounter queue drainer (replaces duplicated advanceToShopOrNextQuestion +
     * showNextSetBonusOrLoadQuestion). When 2+ celebration items are queued together, batches them
     * into a single consolidated MultiRewardCelebrationOverlay carousel (item 11).
     */
    private suspend fun drainNextRewardOrEncounter() {
        val queuedCount = pendingStampRevealQueue.size +
            pendingPetRevealQueue.size +
            pendingFoodUnlockQueue.size +
            pendingFrogRewardQueue.size +
            pendingSetBonusQueue.size

        if (queuedCount >= 2) {
            val batch = mutableListOf<BatchedRewardItem>()
            while (pendingStampRevealQueue.isNotEmpty()) {
                val sr = pendingStampRevealQueue.removeFirst()
                if (sr.achievementBonusStars > 0) {
                    emitStarBurst(sr.achievementBonusStars, "+${sr.achievementBonusStars} ★ Achievement!")
                }
                batch.add(BatchedRewardItem.AchievementStamp(sr))
            }
            while (pendingPetRevealQueue.isNotEmpty()) {
                batch.add(BatchedRewardItem.Pet(pendingPetRevealQueue.removeFirst()))
            }
            while (pendingFoodUnlockQueue.isNotEmpty()) {
                batch.add(BatchedRewardItem.Food(pendingFoodUnlockQueue.removeFirst()))
            }
            while (pendingFrogRewardQueue.isNotEmpty()) {
                batch.add(BatchedRewardItem.FrogReward(pendingFrogRewardQueue.removeFirst()))
            }
            while (pendingSetBonusQueue.isNotEmpty()) {
                val bonus = pendingSetBonusQueue.removeFirst()
                soundPlayer.playSetBonusFanfare()
                emitStarBurst(bonus.bonusStars, "+${bonus.bonusStars} ★ Set Bonus!")
                batch.add(BatchedRewardItem.SetBonus(bonus))
            }
            _practiceState.update {
                it.copy(
                    feedback = AnswerFeedback.Idle,
                    pendingEncounter = null,
                    pendingStampReveal = null,
                    pendingPetReveal = null,
                    pendingFoodUnlock = null,
                    pendingFrogReward = null,
                    pendingSetBonus = null,
                    pendingBirthday = null,
                    pendingBatchedRewards = batch
                )
            }
            return
        }

        if (pendingStampRevealQueue.isNotEmpty()) {
            val nextStampReveal = pendingStampRevealQueue.removeFirst()
            if (nextStampReveal.isAchievementUnlock) {
                soundPlayer.playAchievement()
                if (nextStampReveal.achievementBonusStars > 0) {
                    emitStarBurst(
                        nextStampReveal.achievementBonusStars,
                        "+${nextStampReveal.achievementBonusStars} ★ Achievement Stamp!"
                    )
                }
            }
            _practiceState.update {
                it.copy(
                    feedback = AnswerFeedback.Idle,
                    pendingEncounter = null,
                    pendingBirthday = null,
                    pendingPetReveal = null,
                    pendingFoodUnlock = null,
                    pendingFrogReward = null,
                    pendingSetBonus = null,
                    pendingBatchedRewards = emptyList(),
                    pendingStampReveal = nextStampReveal
                )
            }
            return
        }
        if (pendingPetRevealQueue.isNotEmpty()) {
            val nextPet = pendingPetRevealQueue.removeFirst()
            _practiceState.update {
                it.copy(
                    feedback = AnswerFeedback.Idle,
                    pendingEncounter = null,
                    pendingStampReveal = null,
                    pendingFoodUnlock = null,
                    pendingFrogReward = null,
                    pendingSetBonus = null,
                    pendingBatchedRewards = emptyList(),
                    pendingPetReveal = nextPet
                )
            }
            return
        }
        if (pendingFoodUnlockQueue.isNotEmpty()) {
            val nextFood = pendingFoodUnlockQueue.removeFirst()
            _practiceState.update {
                it.copy(
                    feedback = AnswerFeedback.Idle,
                    pendingEncounter = null,
                    pendingStampReveal = null,
                    pendingPetReveal = null,
                    pendingFrogReward = null,
                    pendingSetBonus = null,
                    pendingBatchedRewards = emptyList(),
                    pendingFoodUnlock = nextFood
                )
            }
            return
        }
        if (pendingFrogRewardQueue.isNotEmpty()) {
            val nextReward = pendingFrogRewardQueue.removeFirst()
            _practiceState.update {
                it.copy(
                    feedback = AnswerFeedback.Idle,
                    pendingEncounter = null,
                    pendingStampReveal = null,
                    pendingPetReveal = null,
                    pendingFoodUnlock = null,
                    pendingSetBonus = null,
                    pendingBatchedRewards = emptyList(),
                    pendingFrogReward = nextReward
                )
            }
            return
        }
        if (pendingSetBonusQueue.isNotEmpty()) {
            val bonus = pendingSetBonusQueue.removeFirst()
            soundPlayer.playSetBonusFanfare()
            emitStarBurst(bonus.bonusStars, "+${bonus.bonusStars} ★ Set Bonus!")
            _practiceState.update {
                it.copy(
                    feedback = AnswerFeedback.Idle,
                    pendingEncounter = null,
                    pendingStampReveal = null,
                    pendingPetReveal = null,
                    pendingFoodUnlock = null,
                    pendingFrogReward = null,
                    pendingBatchedRewards = emptyList(),
                    pendingSetBonus = bonus
                )
            }
            return
        }
        val encounter = queuedEncounter
        if (encounter != null) {
            queuedEncounter = null
            soundPlayer.playShopOpen()
            _practiceState.update {
                it.copy(
                    feedback = AnswerFeedback.Idle,
                    pendingStampReveal = null,
                    pendingPetReveal = null,
                    pendingFoodUnlock = null,
                    pendingFrogReward = null,
                    pendingSetBonus = null,
                    pendingBatchedRewards = emptyList(),
                    pendingEncounter = encounter
                )
            }
        } else {
            _practiceState.update {
                it.copy(
                    pendingEncounter = null,
                    pendingStampReveal = null,
                    pendingPetReveal = null,
                    pendingFoodUnlock = null,
                    pendingFrogReward = null,
                    pendingSetBonus = null,
                    pendingBatchedRewards = emptyList()
                )
            }
            loadNextQuestion()
        }
    }

    fun dismissBatchedRewardsAndContinue() {
        if (isAdvancingTurn) return
        isAdvancingTurn = true
        soundPlayer.playTap()
        viewModelScope.launch {
            try {
                _practiceState.update { it.copy(pendingBatchedRewards = emptyList()) }
                drainNextRewardOrEncounter()
            } finally {
                isAdvancingTurn = false
            }
        }
    }

    private suspend fun advanceToShopOrNextQuestion() = drainNextRewardOrEncounter()

    // === World Encounter Handlers (Pond Shop, Slot Machine, Chests, Lily Pads, Risk-or-Keep Hop, Tadpole Wheel) ===

    private fun enqueueCompletedSetBonuses(completedSets: List<StampSetBonusDefinition>) {
        for (bonus in completedSets) {
            pendingSetBonusQueue.addLast(bonus)
            sessionStarsEarned += bonus.bonusStars
            sessionLootItems.add(
                SessionLootItem.BonusStarsLoot(bonus.bonusStars, "${bonus.rarity.label} Set!", "Set Bonus")
            )
        }
    }

    private fun enqueueUnlockedFoods(foods: List<PetFoodItem>, sourceLabel: String) {
        for (food in foods) {
            sessionLootItems.add(SessionLootItem.FoodLoot(food.id, food.name, food.rarity.label))
            pendingFoodUnlockQueue.addLast(
                PendingFoodUnlockReveal(
                    food = food,
                    sourceLabel = sourceLabel
                )
            )
        }
    }

    private suspend fun showNextSetBonusOrLoadQuestion() = drainNextRewardOrEncounter()

    fun pullSlotMachineLever() {
        if (isEncounterActionInFlight) return
        val profileId = _activeProfileId.value ?: return
        val currentEncounter = _practiceState.value.pendingEncounter as? WorldEncounter.SlotMachine ?: return
        if (currentEncounter.hasSpun) return
        isEncounterActionInFlight = true
        slotOutcomeRevealed = false

        viewModelScope.launch {
            try {
                val ownedStampIds = repository.getCollectedStamps(profileId).map { it.stampId }.toSet()
                val outcome = WorldEncounterEngine.rollSlotOutcome(
                    ownedStampIds = ownedStampIds
                )
                val result = withContext(NonCancellable) {
                    repository.applySlotMachineOutcome(profileId, outcome)
                }
                if (result != null) {
                    enqueueCompletedSetBonuses(result.newlyCompletedSets)
                    enqueueUnlockedFoods(result.newlyUnlockedFoods, "Pond Slot Machine")
                    when (outcome) {
                        is SlotOutcome.GoldStars -> sessionStarsEarned += outcome.amount
                        is SlotOutcome.Stamp -> if (outcome.duplicateBonusStars > 0) {
                            sessionStarsEarned += outcome.duplicateBonusStars
                        }
                        else -> Unit
                    }
                }
                _practiceState.update { state ->
                    val slot = state.pendingEncounter as? WorldEncounter.SlotMachine ?: return@update state
                    state.copy(pendingEncounter = slot.copy(hasSpun = true, outcome = outcome, isRevealComplete = false))
                }
            } finally {
                isEncounterActionInFlight = false
            }
        }
    }

    fun onSlotReelTick() {
        soundPlayer.playReelTick()
    }

    fun onSlotRevealComplete(outcome: SlotOutcome) {
        if (slotOutcomeRevealed) return
        slotOutcomeRevealed = true
        _practiceState.update { state ->
            val slot = state.pendingEncounter as? WorldEncounter.SlotMachine ?: return@update state
            state.copy(pendingEncounter = slot.copy(isRevealComplete = true))
        }
        when (outcome) {
            is SlotOutcome.Nothing -> soundPlayer.playSlotMiss()
            is SlotOutcome.GoldStars -> {
                soundPlayer.playSlotWin(isBig = outcome.isJackpot)
                emitStarBurst(outcome.amount, "+${outcome.amount} ★ Gold!")
            }
            is SlotOutcome.Key -> soundPlayer.playKeyCollect()
            is SlotOutcome.Stamp -> {
                soundPlayer.playSlotWin(isBig = true)
            }
        }
    }

    fun continueFromSlotMachine() {
        if (isAdvancingTurn) return
        val profileId = _activeProfileId.value ?: return
        val slot = _practiceState.value.pendingEncounter as? WorldEncounter.SlotMachine ?: return
        isAdvancingTurn = true
        slotOutcomeRevealed = false
        soundPlayer.playTap()
        viewModelScope.launch {
            try {
                val outcome = slot.outcome
                if (outcome is SlotOutcome.Stamp) {
                    val savedCount = repository.getCollectedStamp(profileId, outcome.stamp.id)?.count ?: 1
                    val reveal = PendingStampReveal(
                        stamp = outcome.stamp,
                        isDuplicate = outcome.isDuplicate,
                        newCount = savedCount,
                        duplicateBonusStars = outcome.duplicateBonusStars
                    )
                    if (outcome.duplicateBonusStars > 0) {
                        emitStarBurst(outcome.duplicateBonusStars, "+${outcome.duplicateBonusStars} ★ Foil!")
                    }
                    _practiceState.update { it.copy(pendingEncounter = null, pendingStampReveal = reveal) }
                } else {
                    showNextSetBonusOrLoadQuestion()
                }
            } finally {
                isAdvancingTurn = false
            }
        }
    }

    fun unlockPracticeChest() {
        if (isEncounterActionInFlight) return
        val profileId = _activeProfileId.value ?: return
        val chest = _practiceState.value.pendingEncounter as? WorldEncounter.TreasureChest ?: return
        if (chest.isOpened) return
        isEncounterActionInFlight = true

        viewModelScope.launch {
            try {
                val profile = repository.getProfile(profileId) ?: return@launch
                if (profile.keys < chest.tier.keysRequired) {
                    soundPlayer.playWrong()
                    return@launch
                }
                val ownedAcc = profile.parsedOwnedAccessories()
                val ownedStamps = repository.getCollectedStamps(profileId).map { it.stampId }.toSet()
                val ownedCollectibles = repository.getUnlockedCollectibles(profileId).map { it.collectibleId }.toSet()
                val ownedFoods = repository.getUnlockedPetFoods(profileId).map { it.foodId }.toSet()
                val loot = WorldEncounterEngine.rollChestLoot(
                    tier = chest.tier,
                    ownedAccessoryIds = ownedAcc,
                    ownedStampIds = ownedStamps,
                    ownedCollectibleIds = ownedCollectibles,
                    levelsCompleted = profile.levelsCompleted,
                    ownedFoodIds = ownedFoods,
                    ownedCritterIds = ownedCollectibles
                )
                val result = withContext(NonCancellable) {
                    repository.unlockChestAndApplyLoot(
                        profileId = profileId,
                        tier = chest.tier,
                        loot = loot
                    )
                }
                if (result != null) {
                    enqueueCompletedSetBonuses(result.newlyCompletedSets)
                    enqueueUnlockedFoods(result.newlyUnlockedFoods, chest.tier.title)
                    soundPlayer.playChestUnlock()
                    val goldWon = loot.sumOf {
                        when (it) {
                            is ChestLootItem.GoldStars -> it.amount
                            is ChestLootItem.Stamp -> it.duplicateBonusStars
                            else -> 0
                        }
                    }
                    if (goldWon > 0) {
                        sessionStarsEarned += goldWon
                        emitStarBurst(goldWon, "+$goldWon ★ Chest!")
                    }
                    _practiceState.update { state ->
                        val current = state.pendingEncounter as? WorldEncounter.TreasureChest ?: return@update state
                        state.copy(pendingEncounter = current.copy(isOpened = true, loot = loot))
                    }
                }
            } finally {
                isEncounterActionInFlight = false
            }
        }
    }

    fun continueFromPracticeChest() {
        if (isAdvancingTurn) return
        val profileId = _activeProfileId.value ?: return
        val chest = _practiceState.value.pendingEncounter as? WorldEncounter.TreasureChest ?: return
        isAdvancingTurn = true
        soundPlayer.playTap()
        viewModelScope.launch {
            try {
                chest.loot.forEach { lootItem ->
                    when (lootItem) {
                        is ChestLootItem.Accessory -> {
                            pendingFrogRewardQueue.addLast(
                                PendingFrogRewardReveal.Accessory(
                                    accessory = lootItem.accessory,
                                    sourceLabel = chest.tier.title
                                )
                            )
                        }
                        is ChestLootItem.Collectible -> when (val item = lootItem.item) {
                            is PondCritter -> pendingPetRevealQueue.addLast(
                                PendingPetReveal(
                                    critter = item,
                                    sourceLabel = "${chest.tier.title} Treasure!"
                                )
                            )
                            is FrogSkin -> pendingFrogRewardQueue.addLast(
                                PendingFrogRewardReveal.Skin(
                                    skin = item,
                                    sourceLabel = chest.tier.title
                                )
                            )
                            is PondBiome -> pendingFrogRewardQueue.addLast(
                                PendingFrogRewardReveal.Biome(
                                    biome = item,
                                    sourceLabel = chest.tier.title
                                )
                            )
                        }
                        else -> Unit
                    }
                }
                val stampItems = chest.loot.filterIsInstance<ChestLootItem.Stamp>()
                if (stampItems.isNotEmpty()) {
                    val savedById = repository.getCollectedStamps(profileId).associateBy { it.stampId }
                    stampItems.forEach { item ->
                        pendingStampRevealQueue.addLast(
                            PendingStampReveal(
                                stamp = item.stamp,
                                isDuplicate = item.isDuplicate,
                                newCount = savedById[item.stamp.id]?.count ?: 1,
                                duplicateBonusStars = item.duplicateBonusStars
                            )
                        )
                    }
                    val first = pendingStampRevealQueue.removeFirst()
                    _practiceState.update { it.copy(pendingEncounter = null, pendingStampReveal = first) }
                } else {
                    showNextSetBonusOrLoadQuestion()
                }
            } finally {
                isAdvancingTurn = false
            }
        }
    }

    fun pickLuckyLilyPad(index: Int) {
        if (isEncounterActionInFlight) return
        val profileId = _activeProfileId.value ?: return
        val lily = _practiceState.value.pendingEncounter as? WorldEncounter.LuckyLilyPads ?: return
        if (lily.pickedIndex != null || index !in lily.pads.indices) return
        isEncounterActionInFlight = true

        val prize = lily.pads[index]
        viewModelScope.launch {
            try {
                val result = withContext(NonCancellable) {
                    repository.applyLilyPadOutcome(profileId, prize)
                }
                if (result != null) {
                    enqueueCompletedSetBonuses(result.newlyCompletedSets)
                    enqueueUnlockedFoods(result.newlyUnlockedFoods, "Lucky Lily Pads")
                }
                when (prize) {
                    LilyPadPrize.Splash -> soundPlayer.playSlotMiss()
                    is LilyPadPrize.GoldStars -> {
                        soundPlayer.playSlotWin(isBig = prize.amount >= 15)
                        sessionStarsEarned += prize.amount
                        emitStarBurst(prize.amount, "+${prize.amount} ★ Pad!")
                    }
                    is LilyPadPrize.Key -> soundPlayer.playKeyCollect()
                    is LilyPadPrize.Stamp -> {
                        soundPlayer.playSlotWin(isBig = true)
                        if (prize.duplicateBonusStars > 0) {
                            sessionStarsEarned += prize.duplicateBonusStars
                            emitStarBurst(prize.duplicateBonusStars, "+${prize.duplicateBonusStars} ★ Foil!")
                        }
                    }
                    is LilyPadPrize.PetFood -> soundPlayer.playFoodUnlocked(prize.food.rarity.ordinal)
                }
                _practiceState.update { state ->
                    val current = state.pendingEncounter as? WorldEncounter.LuckyLilyPads ?: return@update state
                    state.copy(pendingEncounter = current.copy(pickedIndex = index))
                }
            } finally {
                isEncounterActionInFlight = false
            }
        }
    }

    fun continueFromLilyPad() {
        if (isAdvancingTurn) return
        val profileId = _activeProfileId.value ?: return
        val lily = _practiceState.value.pendingEncounter as? WorldEncounter.LuckyLilyPads ?: return
        isAdvancingTurn = true
        soundPlayer.playTap()
        viewModelScope.launch {
            try {
                val pickedPrize = lily.pickedIndex?.let { lily.pads.getOrNull(it) }
                if (pickedPrize is LilyPadPrize.Stamp) {
                    val savedCount = repository.getCollectedStamp(profileId, pickedPrize.stamp.id)?.count ?: 1
                    val reveal = PendingStampReveal(
                        stamp = pickedPrize.stamp,
                        isDuplicate = pickedPrize.isDuplicate,
                        newCount = savedCount,
                        duplicateBonusStars = pickedPrize.duplicateBonusStars
                    )
                    _practiceState.update { it.copy(pendingEncounter = null, pendingStampReveal = reveal) }
                } else {
                    showNextSetBonusOrLoadQuestion()
                }
            } finally {
                isAdvancingTurn = false
            }
        }
    }

    // === Seasonal Surprise Encounter Handlers ===

    fun openSeasonalSurprise() {
        if (isEncounterActionInFlight) return
        val profileId = _activeProfileId.value ?: return
        val seasonal = _practiceState.value.pendingEncounter as? WorldEncounter.SeasonalSurprise ?: return
        if (seasonal.isOpened) return
        isEncounterActionInFlight = true

        viewModelScope.launch {
            try {
                val profile = repository.getProfile(profileId) ?: return@launch
                val ownedAccessoryIds = profile.parsedOwnedAccessories()
                val ownedStampIds = repository.getCollectedStamps(profileId).map { it.stampId }.toSet()
                val ownedFoodIds = repository.getUnlockedPetFoods(profileId).map { it.foodId }.toSet()
                val ownedCritterIds = repository.getUnlockedCollectibles(profileId).map { it.collectibleId }.toSet()

                val prize = SeasonalEncounterEngine.rollSeasonalPrize(
                    season = seasonal.season,
                    ownedAccessoryIds = ownedAccessoryIds,
                    ownedStampIds = ownedStampIds,
                    ownedFoodIds = ownedFoodIds,
                    ownedCritterIds = ownedCritterIds
                )
                val note = SeasonalEncounterEngine.pickFestiveNote(seasonal.season)
                val sourceLabel = SeasonalEncounterEngine.specFor(seasonal.season).gameTitle

                val result = withContext(NonCancellable) {
                    repository.applySeasonalSurpriseOutcome(profileId, seasonal.season, prize)
                }
                if (result != null) {
                    enqueueCompletedSetBonuses(result.newlyCompletedSets)
                    enqueueUnlockedFoods(result.newlyUnlockedFoods, sourceLabel)
                }

                soundPlayer.playSeasonalSurpriseOpen()
                when (prize) {
                    is SeasonalEncounterPrize.GoldStars -> {
                        sessionStarsEarned += prize.amount
                        emitStarBurst(prize.amount, "+${prize.amount} ★ Festive!")
                    }
                    is SeasonalEncounterPrize.Key -> soundPlayer.playKeyCollect()
                    is SeasonalEncounterPrize.Accessory -> Unit
                    is SeasonalEncounterPrize.PetFood -> soundPlayer.playFoodUnlocked(prize.food.rarity.ordinal)
                    is SeasonalEncounterPrize.Stamp -> {
                        if (prize.duplicateBonusStars > 0) {
                            sessionStarsEarned += prize.duplicateBonusStars
                            emitStarBurst(prize.duplicateBonusStars, "+${prize.duplicateBonusStars} ★ Foil!")
                        }
                    }
                }

                _practiceState.update { state ->
                    val current = state.pendingEncounter as? WorldEncounter.SeasonalSurprise ?: return@update state
                    state.copy(
                        pendingEncounter = current.copy(
                            isOpened = true,
                            prize = prize,
                            festiveNote = note
                        )
                    )
                }
            } finally {
                isEncounterActionInFlight = false
            }
        }
    }

    fun continueFromSeasonalSurprise() {
        if (isAdvancingTurn) return
        val profileId = _activeProfileId.value ?: return
        val seasonal = _practiceState.value.pendingEncounter as? WorldEncounter.SeasonalSurprise ?: return
        isAdvancingTurn = true
        soundPlayer.playTap()
        viewModelScope.launch {
            try {
                when (val prize = seasonal.prize) {
                    is SeasonalEncounterPrize.Stamp -> {
                        val savedCount = repository.getCollectedStamp(profileId, prize.stamp.id)?.count ?: 1
                        val reveal = PendingStampReveal(
                            stamp = prize.stamp,
                            isDuplicate = prize.isDuplicate,
                            newCount = savedCount,
                            duplicateBonusStars = prize.duplicateBonusStars
                        )
                        _practiceState.update { it.copy(pendingEncounter = null, pendingStampReveal = reveal) }
                    }
                    is SeasonalEncounterPrize.Accessory -> {
                        pendingFrogRewardQueue.addLast(
                            PendingFrogRewardReveal.Accessory(
                                accessory = prize.accessory,
                                sourceLabel = SeasonalEncounterEngine.specFor(seasonal.season).gameTitle
                            )
                        )
                        showNextSetBonusOrLoadQuestion()
                    }
                    else -> showNextSetBonusOrLoadQuestion()
                }
            } finally {
                isAdvancingTurn = false
            }
        }
    }

    // === Risk-or-Keep Frog Hop Handlers ===

    fun hopNextFrogPad() {
        if (isEncounterActionInFlight) return
        val profileId = _activeProfileId.value ?: return
        val hop = _practiceState.value.pendingEncounter as? WorldEncounter.RiskOrKeepHop ?: return
        if (hop.hasSplashed || hop.hasBanked || hop.currentStep >= WorldEncounterEngine.FROG_HOP_MAX_STEPS) return
        isEncounterActionInFlight = true

        viewModelScope.launch {
            try {
                val profileLevels = repository.getProfile(profileId)?.levelsCompleted ?: 0
                val ownedStamps = repository.getCollectedStamps(profileId).map { it.stampId }.toSet()
                val ownedCollectibles = repository.getUnlockedCollectibles(profileId).map { it.collectibleId }.toSet()
                when (val stepOutcome = WorldEncounterEngine.rollFrogHopStep(
                    currentStep = hop.currentStep,
                    currentPotStars = hop.potStars,
                    ownedStampIds = ownedStamps,
                    ownedCollectibleIds = ownedCollectibles,
                    levelsCompleted = profileLevels
                )) {
                    is FrogHopStepOutcome.Splashed -> {
                        soundPlayer.playFrogHopSplash()
                        _practiceState.update { state ->
                            val current = state.pendingEncounter as? WorldEncounter.RiskOrKeepHop ?: return@update state
                            state.copy(
                                pendingEncounter = current.copy(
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
                        if (reachedFinal) {
                            val result = withContext(NonCancellable) {
                                repository.applyFrogHopBankOutcome(
                                    profileId = profileId,
                                    potStars = stepOutcome.newPotStars,
                                    bonusPrize = stepOutcome.bonusPrize
                                )
                            }
                            if (result != null) {
                                enqueueCompletedSetBonuses(result.newlyCompletedSets)
                                enqueueUnlockedFoods(result.newlyUnlockedFoods, "Triple Frog Hop")
                            }
                            val extraGold = (stepOutcome.bonusPrize as? FrogHopBonusPrize.ExtraGold)?.amount ?: 0
                            val dupStars = (stepOutcome.bonusPrize as? FrogHopBonusPrize.Stamp)?.duplicateBonusStars ?: 0
                            val totalStars = stepOutcome.newPotStars + extraGold + dupStars
                            sessionStarsEarned += totalStars
                            if (stepOutcome.bonusPrize is FrogHopBonusPrize.Key) {
                                soundPlayer.playKeyCollect()
                            }
                            soundPlayer.playSlotWin(isBig = true)
                            emitStarBurst(totalStars, "+$totalStars ★ Triple Hop!")
                        }
                        _practiceState.update { state ->
                            val current = state.pendingEncounter as? WorldEncounter.RiskOrKeepHop ?: return@update state
                            state.copy(
                                pendingEncounter = current.copy(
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
            } finally {
                isEncounterActionInFlight = false
            }
        }
    }

    fun bankFrogHopPot() {
        if (isEncounterActionInFlight) return
        val profileId = _activeProfileId.value ?: return
        val hop = _practiceState.value.pendingEncounter as? WorldEncounter.RiskOrKeepHop ?: return
        if (hop.hasSplashed || hop.hasBanked || hop.potStars <= 0) return
        isEncounterActionInFlight = true

        viewModelScope.launch {
            try {
                val result = withContext(NonCancellable) {
                    repository.applyFrogHopBankOutcome(
                        profileId = profileId,
                        potStars = hop.potStars,
                        bonusPrize = null
                    )
                }
                if (result != null) {
                    enqueueUnlockedFoods(result.newlyUnlockedFoods, "Frog Hop")
                }
                sessionStarsEarned += hop.potStars
                soundPlayer.playSlotWin(isBig = hop.potStars >= 8)
                emitStarBurst(hop.potStars, "+${hop.potStars} ★ Banked!")
                _practiceState.update { state ->
                    val current = state.pendingEncounter as? WorldEncounter.RiskOrKeepHop ?: return@update state
                    state.copy(
                        pendingEncounter = current.copy(
                            hasBanked = true,
                            statusMessage = "Smart move! You safely banked +${current.potStars} Gold Stars!"
                        )
                    )
                }
            } finally {
                isEncounterActionInFlight = false
            }
        }
    }

    fun continueFromFrogHop() {
        if (isAdvancingTurn) return
        val profileId = _activeProfileId.value ?: return
        val hop = _practiceState.value.pendingEncounter as? WorldEncounter.RiskOrKeepHop ?: return
        isAdvancingTurn = true
        soundPlayer.playTap()
        viewModelScope.launch {
            try {
                val bonus = hop.bonusPrize
                if (!hop.hasSplashed && bonus is FrogHopBonusPrize.Collectible) {
                    when (val item = bonus.item) {
                        is PondCritter -> pendingPetRevealQueue.addLast(
                            PendingPetReveal(
                                critter = item,
                                sourceLabel = "Triple Frog Hop Bonus!"
                            )
                        )
                        is FrogSkin -> pendingFrogRewardQueue.addLast(
                            PendingFrogRewardReveal.Skin(
                                skin = item,
                                sourceLabel = "Triple Frog Hop"
                            )
                        )
                        is PondBiome -> pendingFrogRewardQueue.addLast(
                            PendingFrogRewardReveal.Biome(
                                biome = item,
                                sourceLabel = "Triple Frog Hop"
                            )
                        )
                    }
                }
                if (!hop.hasSplashed && bonus is FrogHopBonusPrize.Stamp) {
                    val savedCount = repository.getCollectedStamp(profileId, bonus.stamp.id)?.count ?: 1
                    val reveal = PendingStampReveal(
                        stamp = bonus.stamp,
                        isDuplicate = bonus.isDuplicate,
                        newCount = savedCount,
                        duplicateBonusStars = bonus.duplicateBonusStars
                    )
                    _practiceState.update { it.copy(pendingEncounter = null, pendingStampReveal = reveal) }
                } else {
                    showNextSetBonusOrLoadQuestion()
                }
            } finally {
                isAdvancingTurn = false
            }
        }
    }

    // === Tadpole Wheel of Fortune (15+ Hot Streak) Handlers ===

    fun spinTadpoleWheel() {
        if (isEncounterActionInFlight) return
        val profileId = _activeProfileId.value ?: return
        val wheel = _practiceState.value.pendingEncounter as? WorldEncounter.TadpoleWheel ?: return
        if (wheel.hasSpun) return
        isEncounterActionInFlight = true
        wheelOutcomeRevealed = false

        viewModelScope.launch {
            try {
                val profileLevels = repository.getProfile(profileId)?.levelsCompleted ?: 0
                val ownedStamps = repository.getCollectedStamps(profileId).map { it.stampId }.toSet()
                val ownedCollectibles = repository.getUnlockedCollectibles(profileId).map { it.collectibleId }.toSet()
                val outcome = WorldEncounterEngine.rollTadpoleWheelOutcome(
                    ownedStampIds = ownedStamps,
                    ownedCollectibleIds = ownedCollectibles,
                    levelsCompleted = profileLevels
                )
                val result = withContext(NonCancellable) {
                    repository.applyTadpoleWheelOutcome(profileId, outcome)
                }
                if (result != null) {
                    enqueueCompletedSetBonuses(result.newlyCompletedSets)
                    enqueueUnlockedFoods(result.newlyUnlockedFoods, "Tadpole Wheel of Fortune")
                    when (val prize = outcome.prize) {
                        is TadpoleWheelPrize.GoldStars -> sessionStarsEarned += prize.amount
                        is TadpoleWheelPrize.Stamp -> if (prize.duplicateBonusStars > 0) {
                            sessionStarsEarned += prize.duplicateBonusStars
                        }
                        else -> Unit
                    }
                }
                _practiceState.update { state ->
                    val current = state.pendingEncounter as? WorldEncounter.TadpoleWheel ?: return@update state
                    state.copy(pendingEncounter = current.copy(hasSpun = true, outcome = outcome, isRevealComplete = false))
                }
            } finally {
                isEncounterActionInFlight = false
            }
        }
    }

    fun onWheelTick(pitchBoost: Double) {
        soundPlayer.playWheelTick(pitchBoost)
    }

    fun onTadpoleWheelRevealComplete(outcome: TadpoleWheelOutcome) {
        if (wheelOutcomeRevealed) return
        wheelOutcomeRevealed = true
        _practiceState.update { state ->
            val current = state.pendingEncounter as? WorldEncounter.TadpoleWheel ?: return@update state
            state.copy(pendingEncounter = current.copy(isRevealComplete = true))
        }
        when (val prize = outcome.prize) {
            is TadpoleWheelPrize.GoldStars -> {
                soundPlayer.playSlotWin(isBig = prize.amount >= 12)
                emitStarBurst(prize.amount, "+${prize.amount} ★ Hot Wheel!")
            }
            is TadpoleWheelPrize.Key -> soundPlayer.playKeyCollect()
            is TadpoleWheelPrize.Collectible -> soundPlayer.playAchievement()
            is TadpoleWheelPrize.Stamp -> {
                soundPlayer.playSlotWin(isBig = true)
            }
        }
    }

    fun continueFromTadpoleWheel() {
        if (isAdvancingTurn) return
        val profileId = _activeProfileId.value ?: return
        val wheel = _practiceState.value.pendingEncounter as? WorldEncounter.TadpoleWheel ?: return
        isAdvancingTurn = true
        wheelOutcomeRevealed = false
        soundPlayer.playTap()
        viewModelScope.launch {
            try {
                val prize = wheel.outcome?.prize
                if (prize is TadpoleWheelPrize.Collectible) {
                    when (val item = prize.item) {
                        is PondCritter -> pendingPetRevealQueue.addLast(
                            PendingPetReveal(
                                critter = item,
                                sourceLabel = "Tadpole Wheel Prize!"
                            )
                        )
                        is FrogSkin -> pendingFrogRewardQueue.addLast(
                            PendingFrogRewardReveal.Skin(
                                skin = item,
                                sourceLabel = "Tadpole Wheel"
                            )
                        )
                        is PondBiome -> pendingFrogRewardQueue.addLast(
                            PendingFrogRewardReveal.Biome(
                                biome = item,
                                sourceLabel = "Tadpole Wheel"
                            )
                        )
                    }
                }
                if (prize is TadpoleWheelPrize.Stamp) {
                    val savedCount = repository.getCollectedStamp(profileId, prize.stamp.id)?.count ?: 1
                    val reveal = PendingStampReveal(
                        stamp = prize.stamp,
                        isDuplicate = prize.isDuplicate,
                        newCount = savedCount,
                        duplicateBonusStars = prize.duplicateBonusStars
                    )
                    if (prize.duplicateBonusStars > 0) {
                        emitStarBurst(prize.duplicateBonusStars, "+${prize.duplicateBonusStars} ★ Foil!")
                    }
                    _practiceState.update { it.copy(pendingEncounter = null, pendingStampReveal = reveal) }
                } else {
                    showNextSetBonusOrLoadQuestion()
                }
            } finally {
                isAdvancingTurn = false
            }
        }
    }

    // === Fly Frenzy Mini-Game Handlers ===

    fun playFlyCatchSound(starValue: Int) {
        soundPlayer.playFlyCatch(starValue)
    }

    fun completeFlyFrenzy(result: FlyFrenzyResult) {
        if (isEncounterActionInFlight) return
        val profileId = _activeProfileId.value ?: return
        val currentFly = _practiceState.value.pendingEncounter as? WorldEncounter.FlyFrenzy ?: return
        if (currentFly.isFinished) return
        isEncounterActionInFlight = true

        viewModelScope.launch {
            try {
                val applied = withContext(NonCancellable) {
                    repository.recordMiniGamePlayAndReward(
                        profileId = profileId,
                        gameId = MiniGameId.FLY_FRENZY,
                        score = result.totalStars,
                        starsEarned = result.totalStars,
                        detailValue = result.fliesCaught,
                        sourceLabel = "Fly Frenzy"
                    )
                }
                if (result.totalStars > 0) {
                    if (applied != null) {
                        enqueueUnlockedFoods(applied.newlyUnlockedFoods, "Fly Frenzy")
                    }
                    sessionStarsEarned += result.totalStars
                    soundPlayer.playSlotWin(isBig = result.totalStars >= 12 || applied?.isNewMiniGameHighScore == true)
                    emitStarBurst(
                        result.totalStars,
                        if (applied?.isNewMiniGameHighScore == true) "+${result.totalStars} ★ NEW HIGH SCORE!" else "+${result.totalStars} ★ Fly Feast!"
                    )
                } else {
                    soundPlayer.playSlotMiss()
                }
                _practiceState.update { state ->
                    val active = state.pendingEncounter as? WorldEncounter.FlyFrenzy ?: return@update state
                    state.copy(
                        pendingEncounter = active.copy(
                            isFinished = true,
                            starsEarned = result.totalStars,
                            fliesCaught = result.fliesCaught,
                            caughtByType = result.caughtByType,
                            bestScore = applied?.miniGameHighScore ?: maxOf(active.bestScore, result.totalStars),
                            isNewHighScore = applied?.isNewMiniGameHighScore == true
                        )
                    )
                }
            } finally {
                isEncounterActionInFlight = false
            }
        }
    }

    fun continueFromFlyFrenzy() {
        if (isAdvancingTurn) return
        if (_practiceState.value.pendingEncounter !is WorldEncounter.FlyFrenzy) return
        isAdvancingTurn = true
        soundPlayer.playTap()
        viewModelScope.launch {
            try {
                showNextSetBonusOrLoadQuestion()
            } finally {
                isAdvancingTurn = false
            }
        }
    }

    // === Frogspawn Defence Mini-Game Handlers ===

    fun playPredatorRepelSound() {
        soundPlayer.playPredatorRepel()
    }

    fun playSpawnEatenSound() {
        soundPlayer.playSpawnEaten()
    }

    fun completeFrogspawnDefence(result: FrogspawnDefenceResult) {
        if (isEncounterActionInFlight) return
        val profileId = _activeProfileId.value ?: return
        val currentDefence = _practiceState.value.pendingEncounter as? WorldEncounter.FrogspawnDefence ?: return
        if (currentDefence.isFinished) return
        isEncounterActionInFlight = true

        viewModelScope.launch {
            try {
                val applied = withContext(NonCancellable) {
                    repository.recordMiniGamePlayAndReward(
                        profileId = profileId,
                        gameId = MiniGameId.FROGSPAWN_DEFENCE,
                        score = result.totalGold,
                        starsEarned = result.totalGold,
                        detailValue = result.survivingEggs,
                        sourceLabel = "Pond Defence"
                    )
                }
                if (result.totalGold > 0) {
                    if (applied != null) {
                        enqueueUnlockedFoods(applied.newlyUnlockedFoods, "Pond Defence")
                    }
                    sessionStarsEarned += result.totalGold
                    soundPlayer.playSlotWin(isBig = result.totalGold >= 14 || applied?.isNewMiniGameHighScore == true)
                    emitStarBurst(
                        result.totalGold,
                        if (applied?.isNewMiniGameHighScore == true) "+${result.totalGold} Gold NEW HIGH SCORE!" else "+${result.totalGold} Gold Saved!"
                    )
                } else {
                    soundPlayer.playSlotMiss()
                }
                _practiceState.update { state ->
                    val active = state.pendingEncounter as? WorldEncounter.FrogspawnDefence ?: return@update state
                    state.copy(
                        pendingEncounter = active.copy(
                            isFinished = true,
                            goldEarned = result.totalGold,
                            survivingEggs = result.survivingEggs,
                            totalEggs = result.totalEggs,
                            predatorsRepelled = result.predatorsRepelled,
                            survivingByType = result.survivingByType,
                            bestScore = applied?.miniGameHighScore ?: maxOf(active.bestScore, result.totalGold),
                            isNewHighScore = applied?.isNewMiniGameHighScore == true
                        )
                    )
                }
            } finally {
                isEncounterActionInFlight = false
            }
        }
    }

    fun continueFromFrogspawnDefence() {
        if (isAdvancingTurn) return
        if (_practiceState.value.pendingEncounter !is WorldEncounter.FrogspawnDefence) return
        isAdvancingTurn = true
        soundPlayer.playTap()
        viewModelScope.launch {
            try {
                showNextSetBonusOrLoadQuestion()
            } finally {
                isAdvancingTurn = false
            }
        }
    }

    // === Tadpole Dash Mini-Game Handlers ===

    fun playGemCollectSound(starValue: Int) {
        soundPlayer.playGemCollect(starValue)
    }

    fun playLogBonkSound() {
        soundPlayer.playLogBonk()
    }

    fun completeTadpoleDash(result: TadpoleDashResult) {
        if (isEncounterActionInFlight) return
        val profileId = _activeProfileId.value ?: return
        val currentDash = _practiceState.value.pendingEncounter as? WorldEncounter.TadpoleDash ?: return
        if (currentDash.isFinished) return
        isEncounterActionInFlight = true

        viewModelScope.launch {
            try {
                val applied = withContext(NonCancellable) {
                    repository.recordMiniGamePlayAndReward(
                        profileId = profileId,
                        gameId = MiniGameId.TADPOLE_DASH,
                        score = result.totalStars,
                        starsEarned = result.totalStars,
                        detailValue = result.gemsCollected,
                        sourceLabel = "Tadpole Dash"
                    )
                }
                if (result.totalStars > 0) {
                    if (applied != null) {
                        enqueueUnlockedFoods(applied.newlyUnlockedFoods, "Tadpole Dash")
                    }
                    sessionStarsEarned += result.totalStars
                    soundPlayer.playSlotWin(isBig = result.totalStars >= 12 || applied?.isNewMiniGameHighScore == true)
                    emitStarBurst(
                        result.totalStars,
                        if (applied?.isNewMiniGameHighScore == true) "+${result.totalStars} ★ NEW HIGH SCORE!" else "+${result.totalStars} ★ Stream Dash!"
                    )
                } else {
                    soundPlayer.playSlotMiss()
                }
                _practiceState.update { state ->
                    val active = state.pendingEncounter as? WorldEncounter.TadpoleDash ?: return@update state
                    state.copy(
                        pendingEncounter = active.copy(
                            isFinished = true,
                            starsEarned = result.totalStars,
                            gemsCollected = result.gemsCollected,
                            hazardsDodged = result.hazardsDodged,
                            bestCombo = result.bestCombo,
                            collectedByType = result.collectedByType,
                            bestScore = applied?.miniGameHighScore ?: maxOf(active.bestScore, result.totalStars),
                            isNewHighScore = applied?.isNewMiniGameHighScore == true
                        )
                    )
                }
            } finally {
                isEncounterActionInFlight = false
            }
        }
    }

    fun continueFromTadpoleDash() {
        if (isAdvancingTurn) return
        if (_practiceState.value.pendingEncounter !is WorldEncounter.TadpoleDash) return
        isAdvancingTurn = true
        soundPlayer.playTap()
        viewModelScope.launch {
            try {
                showNextSetBonusOrLoadQuestion()
            } finally {
                isAdvancingTurn = false
            }
        }
    }

    // === Croak Chorus Mini-Game Handlers ===

    fun playChorusPadSound(padIndex: Int) {
        soundPlayer.playChorusPad(padIndex)
    }

    fun playChorusRoundClearSound(round: Int) {
        soundPlayer.playChorusRoundClear(round)
    }

    fun playWrongSound() {
        soundPlayer.playWrong()
    }

    fun completeCroakChorus(result: CroakChorusResult) {
        if (isEncounterActionInFlight) return
        val profileId = _activeProfileId.value ?: return
        val currentChorus = _practiceState.value.pendingEncounter as? WorldEncounter.CroakChorus ?: return
        if (currentChorus.isFinished) return
        isEncounterActionInFlight = true

        viewModelScope.launch {
            try {
                val applied = withContext(NonCancellable) {
                    repository.recordMiniGamePlayAndReward(
                        profileId = profileId,
                        gameId = MiniGameId.CROAK_CHORUS,
                        score = result.totalStars,
                        starsEarned = result.totalStars,
                        detailValue = result.roundsCleared,
                        sourceLabel = "Croak Chorus"
                    )
                }
                if (result.totalStars > 0) {
                    if (applied != null) {
                        enqueueUnlockedFoods(applied.newlyUnlockedFoods, "Croak Chorus")
                    }
                    sessionStarsEarned += result.totalStars
                    soundPlayer.playSlotWin(isBig = result.totalStars >= 10 || applied?.isNewMiniGameHighScore == true)
                    emitStarBurst(
                        result.totalStars,
                        if (applied?.isNewMiniGameHighScore == true) "+${result.totalStars} ★ NEW HIGH SCORE!" else "+${result.totalStars} ★ Croak Chorus!"
                    )
                } else {
                    soundPlayer.playSlotMiss()
                }
                _practiceState.update { state ->
                    val active = state.pendingEncounter as? WorldEncounter.CroakChorus ?: return@update state
                    state.copy(
                        pendingEncounter = active.copy(
                            isFinished = true,
                            starsEarned = result.totalStars,
                            roundsCleared = result.roundsCleared,
                            longestPattern = result.longestPattern,
                            totalCorrectNotes = result.totalCorrectNotes,
                            bestScore = applied?.miniGameHighScore ?: maxOf(active.bestScore, result.totalStars),
                            isNewHighScore = applied?.isNewMiniGameHighScore == true
                        )
                    )
                }
            } finally {
                isEncounterActionInFlight = false
            }
        }
    }

    fun continueFromCroakChorus() {
        if (isAdvancingTurn) return
        if (_practiceState.value.pendingEncounter !is WorldEncounter.CroakChorus) return
        isAdvancingTurn = true
        soundPlayer.playTap()
        viewModelScope.launch {
            try {
                showNextSetBonusOrLoadQuestion()
            } finally {
                isAdvancingTurn = false
            }
        }
    }

    fun playLeapJumpSound(isMushroom: Boolean) {
        soundPlayer.playFrogHop()
        if (isMushroom) soundPlayer.playLeapBounce(isMushroom = true)
    }

    fun playLeapLandSound(isMushroom: Boolean) {
        soundPlayer.playLeapBounce(isMushroom = isMushroom)
    }

    fun playPebbleSkipSound(skipNumber: Int) {
        soundPlayer.playPebbleSkip(skipNumber)
    }

    fun playFireflyChimeSound(stepIndex: Int) {
        soundPlayer.playFireflyChime(stepIndex)
    }

    fun completeLilyPadLeap(result: LilyPadLeapResult) {
        if (isEncounterActionInFlight) return
        val profileId = _activeProfileId.value ?: return
        val current = _practiceState.value.pendingEncounter as? WorldEncounter.LilyPadLeap ?: return
        if (current.isFinished) return
        isEncounterActionInFlight = true

        viewModelScope.launch {
            try {
                val applied = withContext(NonCancellable) {
                    repository.recordMiniGamePlayAndReward(
                        profileId = profileId,
                        gameId = MiniGameId.LILY_PAD_LEAP,
                        score = result.totalStars,
                        starsEarned = result.totalStars,
                        detailValue = result.padsLanded,
                        sourceLabel = "Lily Pad Leap"
                    )
                }
                if (result.totalStars > 0) {
                    if (applied != null) enqueueUnlockedFoods(applied.newlyUnlockedFoods, "Lily Pad Leap")
                    sessionStarsEarned += result.totalStars
                    soundPlayer.playSlotWin(isBig = result.totalStars >= 12 || applied?.isNewMiniGameHighScore == true)
                    emitStarBurst(
                        result.totalStars,
                        if (applied?.isNewMiniGameHighScore == true) "+${result.totalStars} ★ NEW HIGH SCORE!" else "+${result.totalStars} ★ Lily Pad Leap!"
                    )
                } else {
                    soundPlayer.playSlotMiss()
                }
                _practiceState.update { state ->
                    val active = state.pendingEncounter as? WorldEncounter.LilyPadLeap ?: return@update state
                    state.copy(
                        pendingEncounter = active.copy(
                            isFinished = true,
                            starsEarned = result.totalStars,
                            padsLanded = result.padsLanded,
                            dragonfliesCaught = result.dragonfliesCaught,
                            bestCombo = result.bestCombo,
                            splashedOut = result.splashedOut,
                            bestScore = applied?.miniGameHighScore ?: maxOf(active.bestScore, result.totalStars),
                            isNewHighScore = applied?.isNewMiniGameHighScore == true
                        )
                    )
                }
            } finally {
                isEncounterActionInFlight = false
            }
        }
    }

    fun continueFromLilyPadLeap() {
        if (isAdvancingTurn) return
        if (_practiceState.value.pendingEncounter !is WorldEncounter.LilyPadLeap) return
        isAdvancingTurn = true
        soundPlayer.playTap()
        viewModelScope.launch {
            try {
                showNextSetBonusOrLoadQuestion()
            } finally {
                isAdvancingTurn = false
            }
        }
    }

    fun completePebbleSkim(result: PebbleSkimResult) {
        if (isEncounterActionInFlight) return
        val profileId = _activeProfileId.value ?: return
        val current = _practiceState.value.pendingEncounter as? WorldEncounter.PebbleSkim ?: return
        if (current.isFinished) return
        isEncounterActionInFlight = true

        viewModelScope.launch {
            try {
                val applied = withContext(NonCancellable) {
                    repository.recordMiniGamePlayAndReward(
                        profileId = profileId,
                        gameId = MiniGameId.PEBBLE_SKIM,
                        score = result.totalStars,
                        starsEarned = result.totalStars,
                        detailValue = result.totalSkips,
                        sourceLabel = "Pebble Skim"
                    )
                }
                if (result.totalStars > 0) {
                    if (applied != null) enqueueUnlockedFoods(applied.newlyUnlockedFoods, "Pebble Skim")
                    sessionStarsEarned += result.totalStars
                    soundPlayer.playSlotWin(isBig = result.totalStars >= 12 || applied?.isNewMiniGameHighScore == true)
                    emitStarBurst(
                        result.totalStars,
                        if (applied?.isNewMiniGameHighScore == true) "+${result.totalStars} ★ NEW HIGH SCORE!" else "+${result.totalStars} ★ Pebble Skim!"
                    )
                } else {
                    soundPlayer.playSlotMiss()
                }
                _practiceState.update { state ->
                    val active = state.pendingEncounter as? WorldEncounter.PebbleSkim ?: return@update state
                    state.copy(
                        pendingEncounter = active.copy(
                            isFinished = true,
                            starsEarned = result.totalStars,
                            targetsHit = result.targetsHit,
                            totalSkips = result.totalSkips,
                            bestShotSkips = result.bestShotSkips,
                            bestScore = applied?.miniGameHighScore ?: maxOf(active.bestScore, result.totalStars),
                            isNewHighScore = applied?.isNewMiniGameHighScore == true
                        )
                    )
                }
            } finally {
                isEncounterActionInFlight = false
            }
        }
    }

    fun continueFromPebbleSkim() {
        if (isAdvancingTurn) return
        if (_practiceState.value.pendingEncounter !is WorldEncounter.PebbleSkim) return
        isAdvancingTurn = true
        soundPlayer.playTap()
        viewModelScope.launch {
            try {
                showNextSetBonusOrLoadQuestion()
            } finally {
                isAdvancingTurn = false
            }
        }
    }

    fun completeFireflyConnect(result: FireflyConnectResult) {
        if (isEncounterActionInFlight) return
        val profileId = _activeProfileId.value ?: return
        val current = _practiceState.value.pendingEncounter as? WorldEncounter.FireflyConnect ?: return
        if (current.isFinished) return
        isEncounterActionInFlight = true

        viewModelScope.launch {
            try {
                val applied = withContext(NonCancellable) {
                    repository.recordMiniGamePlayAndReward(
                        profileId = profileId,
                        gameId = MiniGameId.FIREFLY_CONNECT,
                        score = result.totalStars,
                        starsEarned = result.totalStars,
                        detailValue = result.constellationsCleared,
                        sourceLabel = "Firefly Connect"
                    )
                }
                if (result.totalStars > 0) {
                    if (applied != null) enqueueUnlockedFoods(applied.newlyUnlockedFoods, "Firefly Connect")
                    sessionStarsEarned += result.totalStars
                    soundPlayer.playSlotWin(isBig = result.totalStars >= 12 || applied?.isNewMiniGameHighScore == true)
                    emitStarBurst(
                        result.totalStars,
                        if (applied?.isNewMiniGameHighScore == true) "+${result.totalStars} ★ NEW HIGH SCORE!" else "+${result.totalStars} ★ Firefly Connect!"
                    )
                } else {
                    soundPlayer.playSlotMiss()
                }
                _practiceState.update { state ->
                    val active = state.pendingEncounter as? WorldEncounter.FireflyConnect ?: return@update state
                    state.copy(
                        pendingEncounter = active.copy(
                            isFinished = true,
                            starsEarned = result.totalStars,
                            constellationsCleared = result.constellationsCleared,
                            longestPath = result.longestPath,
                            totalLinksMade = result.totalLinksMade,
                            bestScore = applied?.miniGameHighScore ?: maxOf(active.bestScore, result.totalStars),
                            isNewHighScore = applied?.isNewMiniGameHighScore == true
                        )
                    )
                }
            } finally {
                isEncounterActionInFlight = false
            }
        }
    }

    fun continueFromFireflyConnect() {
        if (isAdvancingTurn) return
        if (_practiceState.value.pendingEncounter !is WorldEncounter.FireflyConnect) return
        isAdvancingTurn = true
        soundPlayer.playTap()
        viewModelScope.launch {
            try {
                showNextSetBonusOrLoadQuestion()
            } finally {
                isAdvancingTurn = false
            }
        }
    }

    fun playStampSlamSound(rarityOrdinal: Int) {
        soundPlayer.playStampPress(rarityOrdinal)
    }

    fun playPetUnlockedSound(rarityOrdinal: Int) {
        soundPlayer.playPetUnlocked(rarityOrdinal)
    }

    fun playFoodUnlockedSound(rarityOrdinal: Int) {
        soundPlayer.playFoodUnlocked(rarityOrdinal)
    }

    fun playFrogRewardUnlockedSound(rarityOrdinal: Int) {
        soundPlayer.playFrogRewardUnlocked(rarityOrdinal)
    }

    fun dismissPracticeStampReveal() {
        if (isAdvancingTurn) return
        isAdvancingTurn = true
        soundPlayer.playTap()
        viewModelScope.launch {
            try {
                if (pendingStampRevealQueue.isNotEmpty()) {
                    val next = pendingStampRevealQueue.removeFirst()
                    if (next.isAchievementUnlock) {
                        soundPlayer.playAchievement()
                        if (next.achievementBonusStars > 0) {
                            emitStarBurst(
                                next.achievementBonusStars,
                                "+${next.achievementBonusStars} ★ Achievement Stamp!"
                            )
                        }
                    }
                    _practiceState.update { it.copy(pendingStampReveal = next) }
                } else {
                    showNextSetBonusOrLoadQuestion()
                }
            } finally {
                isAdvancingTurn = false
            }
        }
    }

    fun dismissPetReveal(equipInPond: Boolean) {
        if (isAdvancingTurn) return
        val profileId = _activeProfileId.value
        val currentReveal = _practiceState.value.pendingPetReveal ?: return
        isAdvancingTurn = true
        if (equipInPond) soundPlayer.playEquip() else soundPlayer.playTap()
        viewModelScope.launch {
            try {
                if (equipInPond && profileId != null) {
                    withContext(NonCancellable) {
                        repository.equipCritter(profileId, currentReveal.critter.id)
                    }
                }
                showNextSetBonusOrLoadQuestion()
            } finally {
                isAdvancingTurn = false
            }
        }
    }

    fun dismissFoodUnlockReveal() {
        if (isAdvancingTurn || _practiceState.value.pendingFoodUnlock == null) return
        isAdvancingTurn = true
        soundPlayer.playTap()
        viewModelScope.launch {
            try {
                showNextSetBonusOrLoadQuestion()
            } finally {
                isAdvancingTurn = false
            }
        }
    }

    fun dismissFrogRewardReveal(equipNow: Boolean) {
        if (isAdvancingTurn) return
        val profileId = _activeProfileId.value
        val currentReveal = _practiceState.value.pendingFrogReward ?: return
        isAdvancingTurn = true
        if (equipNow) soundPlayer.playEquip() else soundPlayer.playTap()
        viewModelScope.launch {
            try {
                if (equipNow && profileId != null) {
                    withContext(NonCancellable) {
                        when (currentReveal) {
                            is PendingFrogRewardReveal.Accessory ->
                                repository.equipOwnedAccessory(profileId, currentReveal.accessory)
                            is PendingFrogRewardReveal.Skin ->
                                repository.setEquippedSkin(profileId, currentReveal.skin.id)
                            is PendingFrogRewardReveal.Biome ->
                                repository.setEquippedBiome(profileId, currentReveal.biome.id)
                            is PendingFrogRewardReveal.FrogLookTrait ->
                                repository.applyFrogTraitAppearance(profileId, currentReveal.trait.applyTo)
                        }
                    }
                }
                showNextSetBonusOrLoadQuestion()
            } finally {
                isAdvancingTurn = false
            }
        }
    }

    fun dismissSetBonusCelebration() {
        if (isAdvancingTurn) return
        isAdvancingTurn = true
        soundPlayer.playTap()
        viewModelScope.launch {
            try {
                showNextSetBonusOrLoadQuestion()
            } finally {
                isAdvancingTurn = false
            }
        }
    }

    // === Frog Soundboard & Pond Collection Customization ===

    fun playStampCroak(stampId: String) {
        soundPlayer.playFrogCroak(stampId)
    }

    fun toggleEquipCritter(critterId: String) {
        val profileId = _activeProfileId.value ?: return
        soundPlayer.playEquip()
        viewModelScope.launch {
            repository.toggleEquipCritter(profileId, critterId)
        }
    }

    fun renamePet(critterId: String, newName: String) {
        val profileId = _activeProfileId.value ?: return
        soundPlayer.playEquip()
        viewModelScope.launch {
            repository.renamePet(profileId, critterId, newName)
        }
    }

    fun selectPetFood(critterId: String, foodId: String) {
        val profileId = _activeProfileId.value ?: return
        soundPlayer.playTap()
        viewModelScope.launch {
            repository.setSelectedPetFood(profileId, critterId, foodId)
        }
    }

    fun feedPet(critterId: String, foodId: String? = null) {
        val profileId = _activeProfileId.value ?: return
        soundPlayer.playPetFeed()
        viewModelScope.launch {
            val res = repository.performPetCareActionWithReward(profileId, critterId, PetCareAction.FEED, foodId = foodId)
            res?.bondLevelUp?.let { levelUp ->
                soundPlayer.playAchievement()
                emitStarBurst(levelUp.bonusStars, "+${levelUp.bonusStars} ★ Bond Lvl ${levelUp.newLevel}!")
                _petBondLevelUp.value = levelUp
            }
        }
    }

    fun cuddlePet(critterId: String) {
        val profileId = _activeProfileId.value ?: return
        soundPlayer.playPetCuddle()
        viewModelScope.launch {
            val res = repository.performPetCareActionWithReward(profileId, critterId, PetCareAction.PET)
            res?.bondLevelUp?.let { levelUp ->
                soundPlayer.playAchievement()
                emitStarBurst(levelUp.bonusStars, "+${levelUp.bonusStars} ★ Bond Lvl ${levelUp.newLevel}!")
                _petBondLevelUp.value = levelUp
            }
        }
    }

    fun cleanPet(critterId: String) {
        val profileId = _activeProfileId.value ?: return
        soundPlayer.playPetClean()
        viewModelScope.launch {
            val res = repository.performPetCareActionWithReward(profileId, critterId, PetCareAction.CLEAN)
            res?.bondLevelUp?.let { levelUp ->
                soundPlayer.playAchievement()
                emitStarBurst(levelUp.bonusStars, "+${levelUp.bonusStars} ★ Bond Lvl ${levelUp.newLevel}!")
                _petBondLevelUp.value = levelUp
            }
        }
    }

    fun playPetScrubSound() {
        soundPlayer.playPetScrub()
    }

    fun playPetShowerSpraySound() {
        soundPlayer.playPetShowerSpray()
    }

    fun playPetHeartPopSound() {
        soundPlayer.playPetHeartPop()
    }

    fun selectPondBiome(biomeId: String) {
        val profileId = _activeProfileId.value ?: return
        viewModelScope.launch {
            val updated = repository.setEquippedBiome(profileId, biomeId, currentSeason)
            if (updated != null) {
                soundPlayer.playEquip()
            } else {
                soundPlayer.playLockedBump()
            }
        }
    }

    fun selectRareSkin(skinId: String?) {
        val profileId = _activeProfileId.value ?: return
        soundPlayer.playEquip()
        viewModelScope.launch {
            repository.setEquippedSkin(profileId, skinId)
        }
    }

    // === Daily Login / Play Streak Bonus ===

    fun claimDailyBonus() {
        if (isClaimingDailyBonus) return
        val profileId = _activeProfileId.value ?: return
        isClaimingDailyBonus = true
        viewModelScope.launch {
            try {
                val season = currentSeason
                val outcome = withContext(NonCancellable) {
                    repository.claimDailyBonus(
                        profileId = profileId,
                        todayKey = SeasonalCalendar.dateKeyFor(),
                        yesterdayKey = SeasonalCalendar.yesterdayDateKey(),
                        activeSeason = season
                    )
                }
                if (outcome != null) {
                    _lastDailyBonusOutcome.value = outcome
                    soundPlayer.playDailyBonusClaim(outcome.dayInCycle)
                    if (outcome.starsAwarded > 0) {
                        emitStarBurst(outcome.starsAwarded, "+${outcome.starsAwarded} ★ Day ${outcome.dayInCycle}!")
                    }
                } else {
                    soundPlayer.playLockedBump()
                }
            } finally {
                isClaimingDailyBonus = false
            }
        }
    }

    fun dismissDailyBonusOutcome() {
        _lastDailyBonusOutcome.value = null
    }

    // === Whole-App UI Sound Helpers ===

    fun playTapSound() {
        soundPlayer.playTap()
    }

    fun playPondSplashSound() {
        soundPlayer.playPondSplash()
    }

    fun playFrogHopSound() {
        soundPlayer.playFrogHop()
    }

    fun playTabSwitchSound() {
        soundPlayer.playTabSwitch()
    }

    fun playBackNavSound() {
        soundPlayer.playBackNav()
    }

    fun playLockedBumpSound() {
        soundPlayer.playLockedBump()
    }

    fun playEquipSound() {
        soundPlayer.playEquip()
    }

    fun playAchievementSound() {
        soundPlayer.playAchievement()
    }

    fun playFrogHopSafeSound(step: Int) {
        soundPlayer.playFrogHopSafe(step)
    }

    fun playFrogHopSplashSound() {
        soundPlayer.playFrogHopSplash()
    }

    fun playChestUnlockSound() {
        soundPlayer.playChestUnlock()
    }

    fun playSeasonalSurpriseOpenSound() {
        soundPlayer.playSeasonalSurpriseOpen()
    }

    fun playBirthdayBalloonPopSound() {
        soundPlayer.playBirthdayBalloonPop()
    }

    fun playStarWinSound(count: Int = 2) {
        soundPlayer.playStarCollect(count)
    }

    fun playCountdownTickSound(isGo: Boolean) {
        if (isGo) soundPlayer.playCorrect(2) else soundPlayer.playWheelTick(0.15)
    }

    fun openShopFromMilestone(onReady: () -> Unit) {
        if (isAdvancingTurn) return
        val profileId = _activeProfileId.value ?: return
        if (_practiceState.value.pendingEncounter !is WorldEncounter.PondShop) return
        isAdvancingTurn = true
        viewModelScope.launch {
            try {
                val profile = repository.getProfile(profileId) ?: return@launch
                val owned = profile.parsedOwnedAccessories()
                val rolled = pendingShopItemsForEncounter
                    .filter { it.id !in owned }
                    .ifEmpty {
                        AccessoryCatalog.rollShopItems(
                            ownedIds = owned,
                            levelsCompleted = profile.levelsCompleted,
                            activeSeason = currentSeason
                        )
                    }
                pendingShopItemsForEncounter = emptyList()
                _practiceState.update { it.copy(pendingEncounter = null) }
                _shopState.value = ShopUiState(
                    isActive = true,
                    milestoneLevel = profile.levelsCompleted + 1,
                    offeredItems = rolled,
                    purchasedIds = emptySet(),
                    previewAccessoryId = rolled.firstOrNull()?.id,
                    justUnlockedWardrobe = false
                )
                soundPlayer.playShopOpen()
                onReady()
            } finally {
                isAdvancingTurn = false
            }
        }
    }

    fun skipShopAndContinuePractice() {
        if (isAdvancingTurn || _practiceState.value.pendingEncounter !is WorldEncounter.PondShop) return
        isAdvancingTurn = true
        pendingShopItemsForEncounter = emptyList()
        soundPlayer.playTap()
        viewModelScope.launch {
            try {
                _practiceState.update { it.copy(pendingEncounter = null) }
                drainNextRewardOrEncounter()
            } finally {
                isAdvancingTurn = false
            }
        }
    }

    fun selectShopPreview(accessoryId: String?) {
        soundPlayer.playTap()
        _shopState.update { it.copy(previewAccessoryId = accessoryId) }
    }

    fun buyShopAccessory(accessory: FrogAccessory, equipImmediately: Boolean = false) {
        val profileId = _activeProfileId.value ?: return
        if (!purchasingAccessoryIds.add(accessory.id)) return
        viewModelScope.launch {
            try {
                val before = repository.getProfile(profileId) ?: return@launch
                val hadWardrobeBefore = before.parsedOwnedAccessories().isNotEmpty()
                val updated = repository.purchaseAccessory(
                    profileId = profileId,
                    accessory = accessory,
                    equipImmediately = equipImmediately,
                    autoEquipIfSlotEmpty = false
                )
                if (updated != null) {
                    sessionLootItems.add(
                        SessionLootItem.GearLoot(accessory.id, accessory.name, accessory.rarity.label)
                    )
                    if (equipImmediately) {
                        // Instant sparkle celebration on the Fitting Pad frog instead of redundant pop-up!
                        soundPlayer.playEquip()
                        _shopEquipSparkleToken.value += 1
                    } else {
                        soundPlayer.playShopBuy()
                    }
                    _shopState.update { current ->
                        current.copy(
                            purchasedIds = current.purchasedIds + accessory.id,
                            previewAccessoryId = if (equipImmediately) accessory.id else current.previewAccessoryId?.takeUnless { it == accessory.id },
                            justUnlockedWardrobe = current.justUnlockedWardrobe || !hadWardrobeBefore,
                            pendingRewardReveal = if (equipImmediately) {
                                null
                            } else {
                                PendingFrogRewardReveal.Accessory(
                                    accessory = accessory,
                                    sourceLabel = "Mystery Pond Shop",
                                    alreadyEquipped = false
                                )
                            }
                        )
                    }
                } else {
                    soundPlayer.playWrong()
                }
            } finally {
                purchasingAccessoryIds.remove(accessory.id)
            }
        }
    }

    fun dismissShopRewardReveal(equipNow: Boolean) {
        val current = _shopState.value.pendingRewardReveal ?: return
        val profileId = _activeProfileId.value
        if (equipNow) soundPlayer.playEquip() else soundPlayer.playTap()
        _shopState.update { it.copy(pendingRewardReveal = null) }
        if (equipNow && profileId != null && current is PendingFrogRewardReveal.Accessory && !current.alreadyEquipped) {
            viewModelScope.launch {
                repository.equipOwnedAccessory(profileId, current.accessory)
            }
        }
    }

    fun leaveShopAndContinuePractice(onContinue: () -> Unit) {
        if (isAdvancingTurn) return
        isAdvancingTurn = true
        soundPlayer.playTap()
        _shopState.update { it.copy(isActive = false) }
        viewModelScope.launch {
            try {
                if (queuedEncounter != null) {
                    advanceToShopOrNextQuestion()
                } else {
                    loadNextQuestion()
                }
                onContinue()
            } finally {
                isAdvancingTurn = false
            }
        }
    }

    fun toggleEquipAccessory(accessory: FrogAccessory) {
        val profile = activeProfile.value ?: _activeProfileSnapshot.value ?: return
        if (accessory.id !in profile.parsedOwnedAccessories()) return
        val nextEquipped = profile.parsedEquippedAccessories().toggle(accessory)
        soundPlayer.playEquip()
        viewModelScope.launch {
            repository.updateEquippedAccessories(profile.id, nextEquipped)
        }
    }

    fun unequipCategory(category: AccessoryCategory) {
        val profile = activeProfile.value ?: _activeProfileSnapshot.value ?: return
        val current = profile.parsedEquippedAccessories()
        if (current.accessoryIdFor(category) == null) return
        val nextEquipped = current.withoutCategory(category)
        soundPlayer.playTap()
        viewModelScope.launch {
            repository.updateEquippedAccessories(profile.id, nextEquipped)
        }
    }

    private suspend fun loadNextQuestion() {
        val profileId = _activeProfileId.value ?: return
        speechEngine.stop()
        val profile = repository.getProfile(profileId)
        val progress = repository.getCategoryProgress(profileId)
        val plan = withContext(Dispatchers.Default) {
            AdaptiveEngine.selectNextQuestion(
                progressList = progress,
                globalConsecutiveWrong = globalConsecutiveWrong,
                lastCategoryId = lastCategoryId,
                secondLastCategoryId = secondLastCategoryId,
                subject = activeSubject,
                recentQuestionSignatures = correctlyAnsweredSignatures,
                lastQuestionSignature = lastQuestionSignature,
                answeredTimestamps = answeredTimestamps,
                focusedCategoryId = focusedCategoryId
            )
        }
        persistNewlyUnlocked(profileId, progress, plan.newlyUnlockedCategoryIds)
        lastQuestionSignature = AdaptiveEngine.questionSignature(plan.question)

        val unlockedNotice = pendingCollectibleNotice?.also { pendingCollectibleNotice = null }
            ?: plan.newlyUnlockedCategoryIds.firstOrNull()?.let { id ->
                "New topic unlocked: ${CurriculumRegistry.getCategory(id).title}!"
            }
        if (unlockedNotice != null) topicNoticeCounter += 1L

        val completed = profile?.levelsCompleted ?: _practiceState.value.levelsCompletedTotal
        questionShownAtMs = System.currentTimeMillis()
        isEvaluatingAnswer = false
        _practiceState.update {
            it.copy(
                activeSubject = activeSubject,
                focusedCategoryId = focusedCategoryId,
                focusedCategoryTitle = focusedCategoryTitle,
                currentQuestion = plan.question,
                selectionReason = plan.reason,
                userInput = "",
                selectedTileIndices = emptyList(),
                feedback = AnswerFeedback.Idle,
                hintUsedForCurrentQuestion = false,
                hintText = null,
                eliminatedChoiceIndices = emptySet(),
                hintRevealedPrefix = null,
                currentLevelNumber = completed + 1,
                levelsCompletedTotal = completed,
                pendingEncounter = null,
                pendingStampReveal = null,
                pendingPetReveal = null,
                pendingFoodUnlock = null,
                pendingFrogReward = null,
                pendingSetBonus = null,
                pendingBatchedRewards = emptyList(),
                pendingBirthday = null,
                newlyUnlockedTopicNotice = unlockedNotice,
                newlyUnlockedTopicNoticeId = topicNoticeCounter
            )
        }
        speakIfAuto(plan.question)
    }

    private suspend fun persistNewlyUnlocked(
        profileId: Long,
        currentList: List<CategoryProgressEntity>,
        newlyUnlockedIds: List<String>
    ) {
        if (newlyUnlockedIds.isEmpty()) return
        val byId = currentList.associateBy { it.categoryId }
        val toSave = newlyUnlockedIds.map { catId ->
            (byId[catId] ?: CategoryProgressEntity(profileId = profileId, categoryId = catId))
                .copy(isUnlocked = true)
        }
        repository.upsertAllProgress(toSave)
    }

    private fun buildSessionCategoryDiffEntities(
        progressById: Map<String, CategoryProgressEntity>
    ): List<SessionCategoryDiffEntity> {
        val diffEntities = mutableListOf<SessionCategoryDiffEntity>()
        for ((catId, counts) in sessionCategoryAttempts) {
            val startSnap = sessionCategoryStartSnapshot[catId]
            val endSnap = progressById[catId] ?: continue
            diffEntities.add(
                SessionCategoryDiffEntity(
                    sessionId = currentSessionId,
                    categoryId = catId,
                    startMasteryScore = startSnap?.masteryScore ?: 0.0,
                    endMasteryScore = endSnap.masteryScore,
                    startLevel = startSnap?.currentLevel ?: 1,
                    endLevel = endSnap.currentLevel,
                    questionsAnswered = counts.first,
                    correctCount = counts.second
                )
            )
        }
        return diffEntities
    }

    /**
     * Refreshes the autosaved session's endedAt timestamp when the app goes to background
     * or closes without explicitly tapping Finish. Does not interrupt an active session if the user returns.
     */
    fun flushActiveSessionTimestamp() {
        val sessionId = currentSessionId
        val state = _practiceState.value
        if (!state.isActive || sessionId <= 0L || state.sessionQuestionsCount <= 0) return
        val now = System.currentTimeMillis()
        persistenceScope.launch {
            repository.updateSessionEndedAt(sessionId, now)
        }
    }

    fun pauseAudioOnBackground() {
        soundPlayer.pausePlayback()
        speechEngine.stop()
    }

    override fun onCleared() {
        flushActiveSessionTimestamp()
        soundPlayer.shutdown()
        speechEngine.shutdown()
        super.onCleared()
    }

    fun finishPracticeSession(onFinished: (hasSummary: Boolean) -> Unit) {
        if (isFinishingSession) return
        isFinishingSession = true
        autoAdvanceJob?.cancel()
        speechEngine.stop()
        val profileId = _activeProfileId.value ?: run {
            isFinishingSession = false
            onFinished(false)
            return
        }

        viewModelScope.launch {
            try {
                // Wait for any in-flight answer turn to complete its atomic autosave before summarizing.
                evaluateTurnJob?.join()
                val state = _practiceState.value
                isAdvancingTurn = false
                isEvaluatingAnswer = false
                isEncounterActionInFlight = false
                slotOutcomeRevealed = false
                wheelOutcomeRevealed = false
                pendingFoodUnlockQueue.clear()
                pendingFrogRewardQueue.clear()
                pendingBirthdayQueue.clear()
                _practiceState.update {
                    it.copy(
                        isActive = false,
                        pendingEncounter = null,
                        pendingStampReveal = null,
                        pendingPetReveal = null,
                        pendingFoodUnlock = null,
                        pendingFrogReward = null,
                        pendingSetBonus = null,
                        pendingBatchedRewards = emptyList(),
                        pendingBirthday = null
                    )
                }

                if (state.sessionQuestionsCount == 0) {
                    currentSessionId = 0L
                    onFinished(false)
                    return@launch
                }

                val profile = repository.getProfile(profileId)
                val endProgressById = repository.getCategoryProgress(profileId).associateBy { it.categoryId }
                val endSubjectAge = if (activeSubject == Subject.ENGLISH) {
                    profile?.englishAgeMonths ?: sessionStartMathsAgeMonths
                } else {
                    profile?.mathsAgeMonths ?: sessionStartMathsAgeMonths
                }

                val diffEntities = buildSessionCategoryDiffEntities(endProgressById)
                val diffUis = diffEntities.map { diff ->
                    CategoryDiffUi(
                        categoryId = diff.categoryId,
                        title = CurriculumRegistry.getCategory(diff.categoryId).title,
                        startScore = diff.startMasteryScore,
                        endScore = diff.endMasteryScore,
                        startLevel = diff.startLevel,
                        endLevel = diff.endLevel,
                        questionsAnswered = diff.questionsAnswered,
                        correctCount = diff.correctCount
                    )
                }

                val sortedDiffs = diffUis.sortedByDescending { kotlin.math.abs(it.scoreDelta) }

                withContext(NonCancellable) {
                    repository.finishSession(
                        session = SessionRecordEntity(
                            id = currentSessionId,
                            profileId = profileId,
                            subject = activeSubject.id,
                            startedAt = sessionStartedAt,
                            endedAt = System.currentTimeMillis(),
                            questionsCount = state.sessionQuestionsCount,
                            correctCount = state.sessionCorrectCount,
                            bestStreak = state.bestSessionStreak,
                            startMathsAgeMonths = sessionStartMathsAgeMonths,
                            endMathsAgeMonths = endSubjectAge
                        ),
                        diffs = diffEntities
                    )
                }
                currentSessionId = 0L

                _lastSummary.value = SessionSummaryUiState(
                    subject = activeSubject,
                    questionsCount = state.sessionQuestionsCount,
                    correctCount = state.sessionCorrectCount,
                    bestStreak = state.bestSessionStreak,
                    startMathsAgeMonths = sessionStartMathsAgeMonths,
                    endMathsAgeMonths = endSubjectAge,
                    categoryDiffs = sortedDiffs,
                    achievementsEarned = sessionAchievementsEarned.toList(),
                    starsEarnedInSession = sessionStarsEarned,
                    celebratedBirthdayAges = sessionCelebratedBirthdays.toList(),
                    sessionLoot = sessionLootItems.toList(),
                    dailyGoalJustCompleted = sessionDailyGoalCompleted,
                    dailyGoalAnsweredToday = sessionDailyGoalAnsweredToday,
                    dailyGoalTarget = DailyMiniGoalEngine.TARGET_QUESTIONS
                )
                soundPlayer.playSessionFinish()
                onFinished(true)
            } finally {
                isFinishingSession = false
            }
        }
    }

    private fun formatAnswerWithUnit(answer: String, suffix: String?): String =
        if (suffix.isNullOrBlank()) answer else "$answer $suffix"

    companion object {
        private val PRAISE_MESSAGES = listOf(
            "Brilliant!", "Spot on!", "Super fast!", "Awesome!", "Well done!", "Nailed it!"
        )
    }
}
