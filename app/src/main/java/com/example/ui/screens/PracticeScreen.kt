package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.VoiceOverOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.curriculum.CurriculumRegistry
import com.example.domain.curriculum.Subject
import com.example.domain.model.InputMode
import com.example.domain.model.MathQuestion
import com.example.ui.components.EnglishActionCuePill
import com.example.ui.components.EnglishVisualContent
import com.example.ui.components.LetterTileScramblePad
import com.example.ui.components.MissingLettersChoicePad
import com.example.ui.components.MysteryPondShopBadge
import com.example.ui.components.PunctuationDropPad
import com.example.ui.components.QuestionVisualCanvas
import com.example.ui.components.ResponsiveChoiceCards
import com.example.ui.components.SentenceOrderBuilderPad
import com.example.ui.components.TapWordSentencePad
import com.example.ui.components.UkSpeechControlBar
import com.example.ui.theme.BerryPlum
import com.example.ui.theme.BerryPlumOnSoft
import com.example.ui.theme.BerryPlumSoft
import com.example.ui.theme.GentleCoral
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.SproutEmerald
import com.example.ui.theme.SunnyAmber
import com.example.ui.viewmodel.AnswerFeedback
import com.example.ui.viewmodel.PracticeUiState
import com.example.domain.frog.AccessoryCatalog
import com.example.domain.frog.EquippedAccessories
import com.example.domain.frog.FrogAppearance
import com.example.domain.gamification.CroakChorusResult
import com.example.domain.gamification.FireflyConnectResult
import com.example.domain.gamification.FlyFrenzyResult
import com.example.domain.gamification.FrogspawnDefenceResult
import com.example.domain.gamification.LilyPadLeapResult
import com.example.domain.gamification.PebbleSkimResult
import com.example.domain.gamification.PondBiome
import com.example.domain.gamification.PondCollectibleCatalog
import com.example.domain.gamification.SlotOutcome
import com.example.domain.gamification.TadpoleDashResult
import com.example.domain.gamification.TadpoleWheelOutcome
import com.example.domain.gamification.WorldEncounter
import androidx.compose.foundation.Image
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.ui.components.CroakChorusEncounterOverlay
import com.example.ui.components.FireflyConnectEncounterOverlay
import com.example.ui.components.FlyFrenzyEncounterOverlay
import com.example.ui.components.FrogBirthdayOverlay
import com.example.ui.components.FrogRewardUnlockedOverlay
import com.example.ui.components.FrogspawnDefenceEncounterOverlay
import com.example.ui.components.LilyPadEmblemIcon
import com.example.ui.components.LilyPadLeapEncounterOverlay
import com.example.ui.components.PebbleSkimEncounterOverlay
import com.example.ui.components.LocalTopRightHudWidth
import com.example.ui.components.LuckyLilyPadEncounterOverlay
import com.example.ui.components.MultiRewardCelebrationOverlay
import com.example.ui.components.PetFoodUnlockedOverlay
import com.example.ui.components.PetUnlockedAnimationOverlay
import com.example.ui.components.PondBiomeBackdrop
import com.example.ui.components.RiskOrKeepHopEncounterOverlay
import com.example.ui.components.SeasonalSurpriseEncounterOverlay
import com.example.ui.components.SlotMachineEncounterOverlay
import com.example.ui.components.StampBookAddAnimationOverlay
import com.example.ui.components.StampSetBonusCelebrationOverlay
import com.example.ui.components.TadpoleDashEncounterOverlay
import com.example.ui.components.TadpoleWheelEncounterOverlay
import com.example.ui.components.TreasureChestEncounterOverlay
import com.example.ui.components.drawTactilePondKeycap
import com.example.ui.components.lilyPadCornerWatermark
import androidx.compose.runtime.CompositionLocalProvider
import com.example.ui.components.LocalActivePondBiome
import com.example.ui.components.LocalMiniGameFrog
import com.example.ui.components.LocalMiniGameSounds
import com.example.ui.components.LocalReducedMotion
import com.example.ui.components.MiniGameFrogContext
import com.example.ui.components.MiniGameSoundHooks
import com.example.ui.components.rememberFroggyHaptics
import com.example.ui.components.rememberSystemReducedMotion
import com.example.ui.theme.FrogGold
import com.example.ui.theme.SproutEmeraldDark
import com.example.ui.theme.SunnyAmberOnSoft
import com.example.ui.theme.SunnyAmberSoft
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PracticeScreen(
    state: PracticeUiState,
    soundEnabled: Boolean,
    ttsEnabled: Boolean = true,
    isSpeaking: Boolean,
    playerKeys: Int = 0,
    starBalance: Int = 0,
    frogName: String = "Your Frog",
    activeBiome: PondBiome = PondCollectibleCatalog.biomes.first(),
    frogAppearance: FrogAppearance = FrogAppearance.starterPresets.first().second,
    equippedAccessories: EquippedAccessories = EquippedAccessories.EMPTY,
    onAppendDigit: (String) -> Unit,
    onBackspace: () -> Unit,
    onSubmitKeypad: () -> Unit,
    onSubmitChoice: (String) -> Unit,
    onTapBankTile: (Int) -> Unit,
    onRemovePlacedSlot: (Int) -> Unit,
    onBackspaceTile: () -> Unit,
    onClearTiles: () -> Unit,
    onSubmitAssembledTiles: () -> Unit,
    onTapWord: (String) -> Unit,
    onTapPunctuationGap: (Int) -> Unit,
    onSpeakPrompt: (Boolean) -> Unit,
    onSpeakSentence: () -> Unit,
    onSpeakQuestion: () -> Unit = { onSpeakPrompt(false) },
    onUseHint: () -> Unit = {},
    onSkipCorrectAutoAdvance: () -> Unit = {},
    onDismissTopicNotice: () -> Unit = {},
    onDismissBatchedRewards: () -> Unit = {},
    onContinueAfterFeedback: () -> Unit,
    onVisitShop: () -> Unit,
    onSkipShop: () -> Unit,
    onPullSlotLever: () -> Unit = {},
    onSlotReelTick: () -> Unit = {},
    onSlotRevealComplete: (SlotOutcome) -> Unit = {},
    onContinueFromSlot: () -> Unit = {},
    onUnlockChest: () -> Unit = {},
    onContinueFromChest: () -> Unit = {},
    onPickLilyPad: (Int) -> Unit = {},
    onContinueFromLilyPad: () -> Unit = {},
    onHopNextFrogPad: () -> Unit = {},
    onBankFrogHopPot: () -> Unit = {},
    onContinueFromFrogHop: () -> Unit = {},
    onSpinTadpoleWheel: () -> Unit = {},
    onWheelTick: (Double) -> Unit = {},
    onTadpoleWheelRevealComplete: (TadpoleWheelOutcome) -> Unit = {},
    onContinueFromTadpoleWheel: () -> Unit = {},
    onFlyCaughtSound: (Int) -> Unit = {},
    onFinishFlyFrenzy: (FlyFrenzyResult) -> Unit = {},
    onContinueFromFlyFrenzy: () -> Unit = {},
    onPredatorRepelSound: () -> Unit = {},
    onSpawnEatenSound: () -> Unit = {},
    onFinishFrogspawnDefence: (FrogspawnDefenceResult) -> Unit = {},
    onContinueFromFrogspawnDefence: () -> Unit = {},
    onGemCollectedSound: (Int) -> Unit = {},
    onLogBonkSound: () -> Unit = {},
    onFinishTadpoleDash: (TadpoleDashResult) -> Unit = {},
    onContinueFromTadpoleDash: () -> Unit = {},
    onChorusPadSound: (Int) -> Unit = {},
    onChorusRoundClearSound: (Int) -> Unit = {},
    onChorusWrongSound: () -> Unit = {},
    onFinishCroakChorus: (CroakChorusResult) -> Unit = {},
    onContinueFromCroakChorus: () -> Unit = {},
    onLeapJumpSound: (Boolean) -> Unit = {},
    onLeapLandSound: (Boolean) -> Unit = {},
    onLeapSplashSound: () -> Unit = {},
    onFinishLilyPadLeap: (LilyPadLeapResult) -> Unit = {},
    onContinueFromLilyPadLeap: () -> Unit = {},
    onPebbleSkipSound: (Int) -> Unit = {},
    onPebbleTargetHitSound: (Int) -> Unit = {},
    onPebbleReedBumpSound: () -> Unit = {},
    onFinishPebbleSkim: (PebbleSkimResult) -> Unit = {},
    onContinueFromPebbleSkim: () -> Unit = {},
    onFireflyChimeSound: (Int) -> Unit = {},
    onFireflyRoundClearSound: (Int) -> Unit = {},
    onFireflyWrongSound: () -> Unit = {},
    onFinishFireflyConnect: (FireflyConnectResult) -> Unit = {},
    onContinueFromFireflyConnect: () -> Unit = {},
    onOpenSeasonalSurprise: () -> Unit = {},
    onContinueFromSeasonalSurprise: () -> Unit = {},
    onStampSlamSound: (Int) -> Unit = {},
    onDismissStampReveal: () -> Unit = {},
    onPetUnlockedSound: (Int) -> Unit = {},
    onDismissPetReveal: (Boolean) -> Unit = {},
    onFoodUnlockedSound: (Int) -> Unit = {},
    onDismissFoodUnlock: () -> Unit = {},
    onFrogRewardUnlockedSound: (Int) -> Unit = {},
    onDismissFrogReward: (Boolean) -> Unit = {},
    onDismissSetBonus: () -> Unit = {},
    onPickBirthdayGift: (Int) -> Unit = {},
    onClaimBirthdayGift: (Boolean) -> Unit = {},
    onToggleSound: () -> Unit,
    onToggleTts: () -> Unit = {},
    miniGameSounds: MiniGameSoundHooks = MiniGameSoundHooks(),
    onFinishSession: () -> Unit
) {
    val haptics = rememberFroggyHaptics()
    val hasBatchedRewards = state.pendingBatchedRewards.isNotEmpty()

    LaunchedEffect(state.newlyUnlockedTopicNoticeId) {
        if (state.newlyUnlockedTopicNotice != null) {
            delay(2800L)
            onDismissTopicNotice()
        }
    }

    LaunchedEffect(state.wrongAnswerShakeToken) {
        if (state.wrongAnswerShakeToken > 0) {
            haptics.errorBump()
        }
    }

    BackHandler(onBack = onFinishSession)
    BackHandler(enabled = hasBatchedRewards, onBack = onDismissBatchedRewards)
    BackHandler(enabled = state.pendingEncounter != null) {
        when (val encounter = state.pendingEncounter) {
            is WorldEncounter.SlotMachine -> {
                if (encounter.isRevealComplete) onContinueFromSlot()
            }
            is WorldEncounter.TreasureChest -> onContinueFromChest()
            is WorldEncounter.LuckyLilyPads -> {
                if (encounter.pickedIndex != null) onContinueFromLilyPad()
            }
            is WorldEncounter.RiskOrKeepHop -> {
                if (encounter.hasSplashed || encounter.hasBanked) onContinueFromFrogHop()
            }
            is WorldEncounter.TadpoleWheel -> {
                if (encounter.isRevealComplete) onContinueFromTadpoleWheel()
            }
            is WorldEncounter.FlyFrenzy -> {
                if (encounter.isFinished) onContinueFromFlyFrenzy()
            }
            is WorldEncounter.FrogspawnDefence -> {
                if (encounter.isFinished) onContinueFromFrogspawnDefence()
            }
            is WorldEncounter.TadpoleDash -> {
                if (encounter.isFinished) onContinueFromTadpoleDash()
            }
            is WorldEncounter.CroakChorus -> {
                if (encounter.isFinished) onContinueFromCroakChorus()
            }
            is WorldEncounter.LilyPadLeap -> {
                if (encounter.isFinished) onContinueFromLilyPadLeap()
            }
            is WorldEncounter.PebbleSkim -> {
                if (encounter.isFinished) onContinueFromPebbleSkim()
            }
            is WorldEncounter.FireflyConnect -> {
                if (encounter.isFinished) onContinueFromFireflyConnect()
            }
            is WorldEncounter.SeasonalSurprise -> {
                if (encounter.isOpened) onContinueFromSeasonalSurprise()
            }
            is WorldEncounter.PondShop -> onSkipShop()
            null -> Unit
        }
    }
    BackHandler(enabled = state.pendingStampReveal != null, onBack = onDismissStampReveal)
    BackHandler(enabled = state.pendingPetReveal != null) { onDismissPetReveal(false) }
    BackHandler(enabled = state.pendingFoodUnlock != null, onBack = onDismissFoodUnlock)
    BackHandler(enabled = state.pendingFrogReward != null) { onDismissFrogReward(false) }
    BackHandler(enabled = state.pendingSetBonus != null, onBack = onDismissSetBonus)
    BackHandler(enabled = state.pendingBirthday != null) {
        val bday = state.pendingBirthday
        if (bday != null && bday.pickedIndex != null && !bday.isClaimed) {
            onClaimBirthdayGift(false)
        }
    }

    PondBiomeBackdrop(
        biome = activeBiome,
        isPracticeMode = true
    ) {
        Scaffold(
            containerColor = Color.Transparent
        ) { innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .padding(innerPadding)
            ) {
                val availableHeight = maxHeight
                val isCompactHeight = availableHeight < 760.dp
                val isNarrowPhone = maxWidth < 380.dp
                val verticalPad = if (isCompactHeight) 8.dp else 12.dp
                val horizontalPad = if (isNarrowPhone) 12.dp else 16.dp
                val hudEndPad = LocalTopRightHudWidth.current.takeIf { it > 0.dp }
                    ?: if (isNarrowPhone) 176.dp else 188.dp
                val minCardHeight = when {
                    availableHeight >= 820.dp -> 196.dp
                    availableHeight >= 740.dp -> 160.dp
                    else -> 124.dp
                }
                val questionScrollState = rememberScrollState()
                LaunchedEffect(state.sessionQuestionsCount) {
                    questionScrollState.scrollTo(0)
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (state.feedback is AnswerFeedback.Correct) {
                                Modifier.clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { onSkipCorrectAutoAdvance() }
                            } else Modifier
                        )
                        .padding(horizontal = horizontalPad, vertical = verticalPad),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Row 1: Finish, SFX & Voice toggles — clears dynamically measured top-right HUD
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = hudEndPad),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            onClick = onFinishSession,
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                            border = BorderStroke(1.3.dp, MaterialTheme.colorScheme.outline),
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("finish_session_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Flag,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = stringResource(R.string.practice_finish),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                            border = BorderStroke(1.3.dp, MaterialTheme.colorScheme.outline),
                            shadowElevation = 2.dp
                        ) {
                            IconButton(
                                onClick = onToggleSound,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("practice_sound_toggle")
                            ) {
                                Icon(
                                    imageVector = if (soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                                    contentDescription = "Toggle sound effects",
                                    tint = if (soundEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                            border = BorderStroke(1.3.dp, MaterialTheme.colorScheme.outline),
                            shadowElevation = 2.dp
                        ) {
                            IconButton(
                                onClick = onToggleTts,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("practice_tts_toggle")
                            ) {
                                Icon(
                                    imageVector = if (ttsEnabled) Icons.Filled.RecordVoiceOver else Icons.Filled.VoiceOverOff,
                                    contentDescription = "Toggle read-aloud voice",
                                    tint = if (ttsEnabled) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Row 2: Topic pill (or Focused Pad pill), Streak badge, and pre-mistake Frog Tip button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            state.currentQuestion?.let { q ->
                                val cat = CurriculumRegistry.getCategory(q.categoryId)
                                val isEnglish = state.activeSubject == Subject.ENGLISH
                                val isFocused = state.focusedCategoryId != null
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (isEnglish) BerryPlumSoft else MaterialTheme.colorScheme.secondaryContainer,
                                    border = if (isFocused) BorderStroke(1.4.dp, FrogGold) else if (isEnglish) BorderStroke(1.dp, BerryPlum.copy(alpha = 0.4f)) else null,
                                    modifier = Modifier.weight(1f, fill = false)
                                ) {
                                    Text(
                                        text = if (isFocused) "Focus: ${state.focusedCategoryTitle ?: cat.shortTitle}" else cat.shortTitle,
                                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isEnglish) BerryPlumOnSoft else MaterialTheme.colorScheme.onSecondaryContainer,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }

                            AnimatedVisibility(visible = state.currentStreak >= 2) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.tertiaryContainer
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.LocalFireDepartment,
                                            contentDescription = "Streak",
                                            tint = SunnyAmber,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(2.dp))
                                        Text(
                                            text = "${state.currentStreak}",
                                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        if (state.feedback is AnswerFeedback.Idle && state.currentQuestion != null) {
                            Surface(
                                onClick = {
                                    haptics.tap()
                                    onUseHint()
                                },
                                enabled = !state.hintUsedForCurrentQuestion,
                                shape = RoundedCornerShape(50),
                                color = if (state.hintUsedForCurrentQuestion) SunnyAmberSoft else MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                                border = BorderStroke(1.3.dp, if (state.hintUsedForCurrentQuestion) FrogGold else SunnyAmber),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("practice_hint_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Lightbulb,
                                        contentDescription = "Show Frog Tip hint",
                                        tint = SunnyAmberOnSoft,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (state.hintUsedForCurrentQuestion) "Tip Shown" else "Frog Tip",
                                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
                                        fontWeight = FontWeight.Bold,
                                        color = SunnyAmberOnSoft,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    // Scrollable question area so primary answer inputs remain anchored on compact screens (item 6)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(questionScrollState),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Spacer(modifier = Modifier.height(if (isCompactHeight) 4.dp else 8.dp))

                        val question = state.currentQuestion
                        if (question != null) {
                            AnimatedContent(
                                targetState = state.sessionQuestionsCount to question,
                                contentAlignment = Alignment.TopCenter,
                                transitionSpec = {
                                    (slideInHorizontally(tween(170)) { it / 4 } + fadeIn(tween(150)))
                                        .togetherWith(slideOutHorizontally(tween(130)) { -it / 4 } + fadeOut(tween(110)))
                                },
                                label = "question_transition",
                                modifier = Modifier.fillMaxWidth()
                            ) { (_, q) ->
                                QuestionCardContent(
                                    question = q,
                                    userInput = state.userInput,
                                    feedback = state.feedback,
                                    soundEnabled = soundEnabled && ttsEnabled,
                                    isSpeaking = isSpeaking,
                                    wrongAnswerShakeToken = state.wrongAnswerShakeToken,
                                    hintText = state.hintText,
                                    hintRevealedPrefix = state.hintRevealedPrefix,
                                    onSpeakPrompt = onSpeakPrompt,
                                    onSpeakSentence = onSpeakSentence,
                                    onSpeakQuestion = onSpeakQuestion,
                                    promptTextColor = if (activeBiome.isDarkBackdrop) Color(0xFFF0FDF9) else InkCharcoal,
                                    compactMode = isCompactHeight,
                                    minCardHeight = minCardHeight
                                )
                            }
                        }

                        if (state.feedback is AnswerFeedback.Correct) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Tap anywhere for next →",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (activeBiome.isDarkBackdrop) Color(0xFFD6F5E3) else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.testTag("tap_to_skip_hint")
                            )
                        }

                        Spacer(modifier = Modifier.height(if (isCompactHeight) 4.dp else 8.dp))
                    }

                    Spacer(modifier = Modifier.height(if (isCompactHeight) 6.dp else 8.dp))

                    // Bottom group: keypad/choices anchored cleanly at the bottom (and smoothly reachable by scroll if tall)
                    when (val fb = state.feedback) {
                        is AnswerFeedback.Incorrect -> {
                            Card(
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 6.dp)
                                    .testTag("feedback_incorrect_card")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(if (isCompactHeight) 14.dp else 18.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "Good hop! The answer is ${state.currentQuestion?.contextualAnswer ?: fb.correctAnswer}",
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontSize = if (isCompactHeight) 20.sp else 24.sp,
                                            lineHeight = if (isCompactHeight) 26.sp else 30.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = fb.explanation,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontSize = if (isCompactHeight) 16.sp else 19.sp,
                                            lineHeight = if (isCompactHeight) 22.sp else 26.sp,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.94f),
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Button(
                                        onClick = onContinueAfterFeedback,
                                        shape = RoundedCornerShape(18.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(50.dp)
                                            .testTag("continue_after_wrong_button")
                                    ) {
                                        Text(
                                            text = stringResource(R.string.practice_next),
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                    }
                                }
                            }
                        }
                        AnswerFeedback.Idle, is AnswerFeedback.Correct -> {
                            state.currentQuestion?.let { q ->
                                val accentColor = if (state.activeSubject == Subject.ENGLISH) BerryPlum else MaterialTheme.colorScheme.secondary
                                when (q.inputMode) {
                                    InputMode.NUMBER_PAD -> {
                                        KidNumberPad(
                                            allowDecimal = q.allowDecimal,
                                            hasInput = state.userInput.isNotEmpty() && fb is AnswerFeedback.Idle,
                                            onDigit = onAppendDigit,
                                            onBackspace = onBackspace,
                                            onSubmit = onSubmitKeypad,
                                            compactMode = isCompactHeight
                                        )
                                    }
                                    InputMode.MULTIPLE_CHOICE -> {
                                        ResponsiveChoiceCards(
                                            choices = q.choices,
                                            accentColor = accentColor,
                                            onSelect = onSubmitChoice,
                                            compactMode = isCompactHeight,
                                            eliminatedChoiceIndices = state.eliminatedChoiceIndices
                                        )
                                    }
                                    InputMode.MISSING_LETTERS -> {
                                        MissingLettersChoicePad(
                                            choices = q.choices,
                                            onSelect = onSubmitChoice,
                                            compactMode = isCompactHeight,
                                            eliminatedChoiceIndices = state.eliminatedChoiceIndices
                                        )
                                    }
                                    InputMode.LETTER_SCRAMBLE, InputMode.AUDIO_SPELLING_TILES -> {
                                        LetterTileScramblePad(
                                            tilePool = q.tilePool,
                                            selectedIndices = state.selectedTileIndices,
                                            targetSlotCount = q.targetSlotCount.takeIf { it > 0 } ?: q.correctAnswer.length,
                                            feedback = state.feedback,
                                            onTapBankTile = onTapBankTile,
                                            onRemoveSlotAt = onRemovePlacedSlot,
                                            onClear = onClearTiles,
                                            onBackspace = onBackspaceTile,
                                            onSubmit = onSubmitAssembledTiles,
                                            compactMode = isCompactHeight
                                        )
                                    }
                                    InputMode.SENTENCE_BUILDER -> {
                                        SentenceOrderBuilderPad(
                                            tilePool = q.tilePool,
                                            selectedIndices = state.selectedTileIndices,
                                            feedback = state.feedback,
                                            onTapBankTile = onTapBankTile,
                                            onRemoveSlotAt = onRemovePlacedSlot,
                                            onBackspace = onBackspaceTile,
                                            onClear = onClearTiles,
                                            onSubmit = onSubmitAssembledTiles,
                                            submitLabel = if (q.categoryId == "eng_alphabet_order") "Check A–Z Order" else "Check Order",
                                            compactMode = isCompactHeight
                                        )
                                    }
                                    InputMode.TAP_WORD_IN_SENTENCE -> {
                                        TapWordSentencePad(
                                            sentenceTokens = q.sentenceTokens,
                                            selectedWord = state.userInput,
                                            feedback = state.feedback,
                                            onTapWord = onTapWord,
                                            actionCue = q.actionCue
                                        )
                                    }
                                    InputMode.PUNCTUATION_DROP -> {
                                        PunctuationDropPad(
                                            sentenceTokens = q.sentenceTokens,
                                            markToPlace = q.punctuationMarkToPlace ?: ",",
                                            feedback = state.feedback,
                                            onTapGapAfterToken = onTapPunctuationGap
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Floating auto-dismissing topic unlock toast so it never shifts the question card (item 4)
            AnimatedVisibility(
                visible = state.newlyUnlockedTopicNotice != null,
                enter = fadeIn(tween(180)) + scaleIn(spring(dampingRatio = 0.72f)),
                exit = fadeOut(tween(160)),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 68.dp, start = 20.dp, end = 20.dp)
            ) {
                state.newlyUnlockedTopicNotice?.let { notice ->
                    Surface(
                        onClick = onDismissTopicNotice,
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
                        shadowElevation = 6.dp,
                        modifier = Modifier.testTag("topic_unlock_toast")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = notice,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

            // Consolidated Multi-Reward Reveal Carousel when 2+ rewards unlock together (item 11)
            AnimatedVisibility(
                visible = hasBatchedRewards,
                enter = fadeIn(tween(200)) + scaleIn(spring(dampingRatio = 0.72f, stiffness = 300f)),
                exit = fadeOut(tween(160))
            ) {
                MultiRewardCelebrationOverlay(
                    items = state.pendingBatchedRewards,
                    frogAppearance = frogAppearance,
                    equippedAccessories = equippedAccessories,
                    onRewardSound = onFrogRewardUnlockedSound,
                    onClaimAll = onDismissBatchedRewards
                )
            }

            // Random Pond World Encounters (incl. commonest WorldEncounter.PondShop!)
            val reducedMotion = rememberSystemReducedMotion()
            val miniGameFrogContext = remember(frogAppearance, equippedAccessories) {
                MiniGameFrogContext(frogAppearance, equippedAccessories)
            }
            AnimatedVisibility(
                visible = state.pendingEncounter != null &&
                    !hasBatchedRewards &&
                    state.pendingStampReveal == null &&
                    state.pendingPetReveal == null &&
                    state.pendingFoodUnlock == null &&
                    state.pendingFrogReward == null &&
                    state.pendingSetBonus == null,
                enter = fadeIn(tween(220)) + scaleIn(spring(dampingRatio = 0.72f, stiffness = 320f)),
                exit = fadeOut(tween(160))
            ) {
                CompositionLocalProvider(
                    LocalActivePondBiome provides activeBiome,
                    LocalMiniGameFrog provides miniGameFrogContext,
                    LocalMiniGameSounds provides miniGameSounds,
                    LocalReducedMotion provides reducedMotion
                ) {
                when (val enc = state.pendingEncounter) {
                    is WorldEncounter.SlotMachine -> {
                        SlotMachineEncounterOverlay(
                            encounter = enc,
                            onPullLever = onPullSlotLever,
                            onReelTick = onSlotReelTick,
                            onRevealComplete = onSlotRevealComplete,
                            onContinue = onContinueFromSlot
                        )
                    }
                    is WorldEncounter.TreasureChest -> {
                        TreasureChestEncounterOverlay(
                            encounter = enc,
                            playerKeys = playerKeys,
                            onUnlockChest = onUnlockChest,
                            onContinue = onContinueFromChest
                        )
                    }
                    is WorldEncounter.LuckyLilyPads -> {
                        LuckyLilyPadEncounterOverlay(
                            encounter = enc,
                            onPickPad = onPickLilyPad,
                            onContinue = onContinueFromLilyPad
                        )
                    }
                    is WorldEncounter.RiskOrKeepHop -> {
                        RiskOrKeepHopEncounterOverlay(
                            encounter = enc,
                            frogAppearance = frogAppearance,
                            equippedAccessories = equippedAccessories,
                            onHopNextPad = onHopNextFrogPad,
                            onBankPot = onBankFrogHopPot,
                            onContinue = onContinueFromFrogHop
                        )
                    }
                    is WorldEncounter.TadpoleWheel -> {
                        TadpoleWheelEncounterOverlay(
                            encounter = enc,
                            onSpinWheel = onSpinTadpoleWheel,
                            onWheelTick = onWheelTick,
                            onRevealComplete = onTadpoleWheelRevealComplete,
                            onContinue = onContinueFromTadpoleWheel
                        )
                    }
                    is WorldEncounter.FlyFrenzy -> {
                        FlyFrenzyEncounterOverlay(
                            encounter = enc,
                            frogAppearance = frogAppearance,
                            equippedAccessories = equippedAccessories,
                            onFlyCaughtSound = onFlyCaughtSound,
                            onFinish = onFinishFlyFrenzy,
                            onContinue = onContinueFromFlyFrenzy
                        )
                    }
                    is WorldEncounter.FrogspawnDefence -> {
                        FrogspawnDefenceEncounterOverlay(
                            encounter = enc,
                            onPredatorRepelSound = onPredatorRepelSound,
                            onSpawnEatenSound = onSpawnEatenSound,
                            onFinish = onFinishFrogspawnDefence,
                            onContinue = onContinueFromFrogspawnDefence
                        )
                    }
                    is WorldEncounter.TadpoleDash -> {
                        TadpoleDashEncounterOverlay(
                            encounter = enc,
                            onGemCollectedSound = onGemCollectedSound,
                            onLogBonkSound = onLogBonkSound,
                            onFinish = onFinishTadpoleDash,
                            onContinue = onContinueFromTadpoleDash
                        )
                    }
                    is WorldEncounter.CroakChorus -> {
                        CroakChorusEncounterOverlay(
                            encounter = enc,
                            onChorusPadSound = onChorusPadSound,
                            onRoundClearSound = onChorusRoundClearSound,
                            onWrongSound = onChorusWrongSound,
                            onFinish = onFinishCroakChorus,
                            onContinue = onContinueFromCroakChorus
                        )
                    }
                    is WorldEncounter.LilyPadLeap -> {
                        LilyPadLeapEncounterOverlay(
                            encounter = enc,
                            onJumpSound = onLeapJumpSound,
                            onLandSound = onLeapLandSound,
                            onSplashSound = onLeapSplashSound,
                            onFinish = onFinishLilyPadLeap,
                            onContinue = onContinueFromLilyPadLeap
                        )
                    }
                    is WorldEncounter.PebbleSkim -> {
                        PebbleSkimEncounterOverlay(
                            encounter = enc,
                            onSkipSound = onPebbleSkipSound,
                            onTargetHitSound = onPebbleTargetHitSound,
                            onReedBumpSound = onPebbleReedBumpSound,
                            onFinish = onFinishPebbleSkim,
                            onContinue = onContinueFromPebbleSkim
                        )
                    }
                    is WorldEncounter.FireflyConnect -> {
                        FireflyConnectEncounterOverlay(
                            encounter = enc,
                            onChimeSound = onFireflyChimeSound,
                            onRoundClearSound = onFireflyRoundClearSound,
                            onWrongSound = onFireflyWrongSound,
                            onFinish = onFinishFireflyConnect,
                            onContinue = onContinueFromFireflyConnect
                        )
                    }
                    is WorldEncounter.SeasonalSurprise -> {
                        SeasonalSurpriseEncounterOverlay(
                            encounter = enc,
                            onOpenSurprise = onOpenSeasonalSurprise,
                            onContinue = onContinueFromSeasonalSurprise
                        )
                    }
                    is WorldEncounter.PondShop -> {
                        ShopOfferMilestoneOverlay(
                            encounter = enc,
                            starBalance = starBalance,
                            onVisitShop = onVisitShop,
                            onSkipShop = onSkipShop
                        )
                    }
                    null -> Unit
                }
                }
            }

            // Theatrical Add-to-Stamp-Book Press Animation whenever a Frog Stamp is won!
            AnimatedVisibility(
                visible = state.pendingStampReveal != null && !hasBatchedRewards,
                enter = fadeIn(tween(200)),
                exit = fadeOut(tween(160))
            ) {
                state.pendingStampReveal?.let { reveal ->
                    StampBookAddAnimationOverlay(
                        reveal = reveal,
                        onStampSlamSound = { onStampSlamSound(reveal.stamp.rarity.ordinal) },
                        onContinue = onDismissStampReveal
                    )
                }
            }

            // Theatrical New Pet Earned Hatch & Splash Celebration Animation!
            AnimatedVisibility(
                visible = state.pendingPetReveal != null && !hasBatchedRewards,
                enter = fadeIn(tween(200)),
                exit = fadeOut(tween(160))
            ) {
                state.pendingPetReveal?.let { reveal ->
                    PetUnlockedAnimationOverlay(
                        reveal = reveal,
                        onHatchSound = { onPetUnlockedSound(reveal.critter.rarity.ordinal) },
                        onContinue = onDismissPetReveal
                    )
                }
            }

            // Celebratory Pet Food Unlocked Achievement Pop-Up!
            AnimatedVisibility(
                visible = state.pendingFoodUnlock != null && !hasBatchedRewards,
                enter = fadeIn(tween(200)) + scaleIn(spring(dampingRatio = 0.72f, stiffness = 300f)),
                exit = fadeOut(tween(160))
            ) {
                state.pendingFoodUnlock?.let { reveal ->
                    PetFoodUnlockedOverlay(
                        reveal = reveal,
                        onUnlockSound = { onFoodUnlockedSound(reveal.food.rarity.ordinal) },
                        onDismiss = onDismissFoodUnlock
                    )
                }
            }

            // Celebratory Frog Accessory / Skin / Biome / Look Trait Unlocked Achievement Pop-Up!
            AnimatedVisibility(
                visible = state.pendingFrogReward != null && !hasBatchedRewards,
                enter = fadeIn(tween(200)) + scaleIn(spring(dampingRatio = 0.72f, stiffness = 300f)),
                exit = fadeOut(tween(160))
            ) {
                state.pendingFrogReward?.let { reveal ->
                    FrogRewardUnlockedOverlay(
                        reveal = reveal,
                        frogAppearance = frogAppearance,
                        equippedAccessories = equippedAccessories,
                        onUnlockSound = onFrogRewardUnlockedSound,
                        onDismiss = onDismissFrogReward
                    )
                }
            }

            // Stamp Set Completion Bonus Celebration Overlay!
            AnimatedVisibility(
                visible = state.pendingSetBonus != null && !hasBatchedRewards,
                enter = fadeIn(tween(220)) + scaleIn(spring(dampingRatio = 0.7f, stiffness = 300f)),
                exit = fadeOut(tween(160))
            ) {
                state.pendingSetBonus?.let { bonus ->
                    StampSetBonusCelebrationOverlay(
                        bonus = bonus,
                        onContinue = onDismissSetBonus
                    )
                }
            }

            // Frog Learning Age Birthday Party, Special Achievement & Balloon Pop Free Gift Mini-Game!
            AnimatedVisibility(
                visible = state.pendingBirthday != null,
                enter = fadeIn(tween(240)) + scaleIn(spring(dampingRatio = 0.72f, stiffness = 280f)),
                exit = fadeOut(tween(180))
            ) {
                state.pendingBirthday?.let { birthday ->
                    CompositionLocalProvider(
                        LocalActivePondBiome provides activeBiome,
                        LocalMiniGameFrog provides miniGameFrogContext,
                        LocalMiniGameSounds provides miniGameSounds,
                        LocalReducedMotion provides reducedMotion
                    ) {
                        FrogBirthdayOverlay(
                            birthday = birthday,
                            frogName = frogName,
                            frogAppearance = frogAppearance,
                            equippedAccessories = equippedAccessories,
                            onPickGift = onPickBirthdayGift,
                            onClaimGift = onClaimBirthdayGift
                        )
                    }
                }
            }
        }
    }
    }
}

@Composable
internal fun ShopOfferMilestoneOverlay(
    encounter: WorldEncounter.PondShop = WorldEncounter.PondShop(),
    starBalance: Int = 0,
    onVisitShop: () -> Unit,
    onSkipShop: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF062A1B).copy(alpha = 0.68f))
            .safeDrawingPadding()
            .testTag("shop_milestone_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 410.dp)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(3.dp, FrogGold),
            elevation = CardDefaults.cardElevation(defaultElevation = 14.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Image(
                    painter = painterResource(id = R.drawable.img_pond_shop_banner_1797429547702),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(132.dp)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(132.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    MaterialTheme.colorScheme.surface.copy(alpha = 0.25f),
                                    MaterialTheme.colorScheme.surface
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.96f),
                        border = BorderStroke(1.3.dp, FrogGold),
                        shadowElevation = 3.dp
                    ) {
                        Text(
                            text = "MYSTERY SHOP FOUND!",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    MysteryPondShopBadge(
                        size = 86.dp,
                        circular = true,
                        contentDescriptionText = "Mystery Pond Shop"
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Mystery Pond Shop Open!",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (encounter.maxAffordable) {
                            "Fresh gear popped up on your lily pad — and you can afford something shiny!"
                        } else {
                            "Fresh frog accessories popped up to preview while you save up Gold Stars!"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Star balance & rarity teaser row (item 13)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SunnyAmberSoft,
                        border = BorderStroke(1.2.dp, FrogGold)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = SunnyAmber,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "You have $starBalance ★",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = SunnyAmberOnSoft
                            )
                        }
                    }

                    if (encounter.previewRarities.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            encounter.previewRarities.distinct().take(4).forEach { rarity ->
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color(rarity.badgeColorHex),
                                    border = BorderStroke(1.dp, Color(rarity.borderHex))
                                ) {
                                    Text(
                                        text = rarity.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(rarity.textColorHex),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = onVisitShop,
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("visit_shop_button")
                    ) {
                        Icon(Icons.Filled.Storefront, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Visit Mystery Shop",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = onSkipShop,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("skip_shop_button")
                    ) {
                        Text(
                            text = "Keep Hopping",
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuestionPromptHeader(
    prompt: String,
    isSpeaking: Boolean,
    onSpeakQuestion: () -> Unit,
    emphasized: Boolean = false,
    compactMode: Boolean = false,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    modifier: Modifier = Modifier
) {
    val isLongPrompt = prompt.length > 68
    val fontSize = when {
        emphasized && isLongPrompt -> if (compactMode) 19.sp else 22.sp
        emphasized -> if (compactMode) 22.sp else 26.sp
        isLongPrompt -> if (compactMode) 16.sp else 18.sp
        else -> if (compactMode) 18.sp else 21.sp
    }
    val lineHeight = when {
        emphasized && isLongPrompt -> if (compactMode) 25.sp else 29.sp
        emphasized -> if (compactMode) 28.sp else 33.sp
        isLongPrompt -> if (compactMode) 21.sp else 24.sp
        else -> if (compactMode) 23.sp else 27.sp
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = prompt,
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = fontSize,
                lineHeight = lineHeight,
                fontWeight = if (emphasized) FontWeight.Bold else FontWeight.SemiBold
            ),
            color = textColor,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .weight(1f, fill = false)
                .testTag("question_prompt_text")
        )
        Spacer(modifier = Modifier.width(8.dp))
        // Pulsing ring around mic button while speaking (item 22)
        val pulseTransition = rememberInfiniteTransition(label = "mic_speaking_pulse")
        val pulseScale by pulseTransition.animateFloat(
            initialValue = 1f,
            targetValue = if (isSpeaking) 1.24f else 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(550, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "mic_pulse_scale"
        )
        Box(contentAlignment = Alignment.Center) {
            if (isSpeaking) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .graphicsLayer {
                            scaleX = pulseScale
                            scaleY = pulseScale
                        }
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.28f), CircleShape)
                )
            }
            Surface(
                onClick = onSpeakQuestion,
                shape = CircleShape,
                color = if (isSpeaking) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                },
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("tts_question_mic_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Read question aloud",
                        tint = if (isSpeaking) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
internal fun QuestionCardContent(
    question: MathQuestion,
    userInput: String,
    feedback: AnswerFeedback,
    soundEnabled: Boolean,
    isSpeaking: Boolean,
    wrongAnswerShakeToken: Int = 0,
    hintText: String? = null,
    hintRevealedPrefix: String? = null,
    onSpeakPrompt: (Boolean) -> Unit,
    onSpeakSentence: () -> Unit,
    onSpeakQuestion: () -> Unit = { onSpeakPrompt(false) },
    promptTextColor: Color = MaterialTheme.colorScheme.onBackground,
    compactMode: Boolean = false,
    minCardHeight: Dp = 156.dp
) {
    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(wrongAnswerShakeToken) {
        if (wrongAnswerShakeToken > 0) {
            shakeOffset.snapTo(0f)
            listOf(-14f, 14f, -10f, 10f, -6f, 6f, 0f).forEach { target ->
                shakeOffset.animateTo(target, tween(40))
            }
        }
    }
    val hasCenterFocus = question.visual != null ||
        question.englishVisual != null ||
        !question.expression.isNullOrBlank() ||
        !question.focusText.isNullOrBlank()
    val hasSpeechHelpers = !question.speechText.isNullOrBlank() || !question.speechSentence.isNullOrBlank()

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Generic level description sits cleanly at the top so all question facts stay centrally in focus
        if (hasCenterFocus) {
            QuestionPromptHeader(
                prompt = question.prompt,
                isSpeaking = isSpeaking,
                onSpeakQuestion = onSpeakQuestion,
                emphasized = false,
                compactMode = compactMode,
                textColor = promptTextColor,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
            )
            Spacer(modifier = Modifier.height(if (compactMode) 6.dp else 8.dp))
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = minCardHeight)
                .testTag("question_card"),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.97f)),
            border = BorderStroke(
                width = 2.dp,
                color = when (feedback) {
                    is AnswerFeedback.Correct -> SproutEmerald
                    is AnswerFeedback.Incorrect -> GentleCoral
                    AnswerFeedback.Idle -> MaterialTheme.colorScheme.outline
                }
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = minCardHeight)
                    .lilyPadCornerWatermark(
                        tint = when (feedback) {
                            is AnswerFeedback.Correct -> SproutEmerald
                            is AnswerFeedback.Incorrect -> GentleCoral
                            AnswerFeedback.Idle -> MaterialTheme.colorScheme.primary
                        },
                        alpha = 0.05f,
                        topRight = true,
                        scaleFraction = 0.28f
                    )
                    .padding(
                        horizontal = if (question.visual != null || question.englishVisual != null) 12.dp else 18.dp,
                        vertical = if (compactMode) 12.dp else 16.dp
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(if (compactMode) 10.dp else 14.dp)
                ) {
                    if (!hasCenterFocus) {
                        if (!question.actionCue.isNullOrBlank() &&
                            question.inputMode != InputMode.TAP_WORD_IN_SENTENCE &&
                            question.inputMode != InputMode.PUNCTUATION_DROP
                        ) {
                            EnglishActionCuePill(cue = question.actionCue)
                        }
                        QuestionPromptHeader(
                            prompt = question.prompt,
                            isSpeaking = isSpeaking,
                            onSpeakQuestion = onSpeakQuestion,
                            emphasized = true,
                            compactMode = compactMode
                        )
                    } else if (!question.actionCue.isNullOrBlank() &&
                        question.englishVisual == null &&
                        question.inputMode != InputMode.TAP_WORD_IN_SENTENCE &&
                        question.inputMode != InputMode.PUNCTUATION_DROP
                    ) {
                        EnglishActionCuePill(cue = question.actionCue)
                    }

                    if (question.visual != null) {
                        QuestionVisualCanvas(
                            visual = question.visual,
                            compactMode = compactMode
                        )
                    }

                    if (question.englishVisual != null) {
                        EnglishVisualContent(
                            visual = question.englishVisual,
                            selectedPreview = if (question.inputMode == InputMode.MISSING_LETTERS || question.inputMode == InputMode.MULTIPLE_CHOICE) {
                                when (feedback) {
                                    is AnswerFeedback.Incorrect -> question.correctAnswer
                                    is AnswerFeedback.Correct -> userInput.takeIf { it.isNotBlank() } ?: question.correctAnswer
                                    AnswerFeedback.Idle -> null
                                }
                            } else null,
                            isCorrectPreview = feedback !is AnswerFeedback.Idle,
                            actionCue = question.actionCue,
                            promptText = question.prompt
                        )
                    }

                    if (!question.focusText.isNullOrBlank()) {
                        val hasSiblingContent = question.visual != null ||
                            question.englishVisual != null ||
                            !question.expression.isNullOrBlank()
                        val focusFontSize = when {
                            hasSiblingContent -> when {
                                question.focusText.length > 90 -> if (compactMode) 15.sp else 16.sp
                                else -> if (compactMode) 16.sp else 18.sp
                            }
                            question.focusText.length > 130 -> if (compactMode) 16.sp else 18.sp
                            question.focusText.length > 70 -> if (compactMode) 18.sp else 20.sp
                            else -> if (compactMode) 19.sp else 22.sp
                        }
                        if (hasSiblingContent) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("question_focus_text")
                            ) {
                                Text(
                                    text = question.focusText,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontSize = focusFontSize,
                                        lineHeight = focusFontSize * 1.3f,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = if (compactMode) 8.dp else 10.dp)
                                )
                            }
                        } else {
                            Text(
                                text = question.focusText,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontSize = focusFontSize,
                                    lineHeight = focusFontSize * 1.32f,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp)
                                    .testTag("question_focus_text")
                            )
                        }
                    }

                    if (!question.expression.isNullOrBlank()) {
                        val exprFontSize = when {
                            question.expression.length > 16 -> if (compactMode) 28.sp else 34.sp
                            compactMode -> 36.sp
                            else -> 44.sp
                        }
                        Text(
                            text = question.expression,
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontSize = exprFontSize,
                                lineHeight = exprFontSize * 1.18f
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                    }

                    // Frog Tip Hint banner inside card when requested (item 8)
                    AnimatedVisibility(visible = !hintText.isNullOrBlank() || !hintRevealedPrefix.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SunnyAmberSoft,
                            border = BorderStroke(1.2.dp, FrogGold),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("practice_hint_banner")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Lightbulb,
                                    contentDescription = null,
                                    tint = SunnyAmberOnSoft,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = buildString {
                                        val cleanHint = hintText?.trim().orEmpty()
                                        val cleanPrefix = hintRevealedPrefix?.trim().orEmpty()
                                        if (cleanHint.isNotEmpty()) append(cleanHint)
                                        if (cleanPrefix.isNotEmpty() && !cleanHint.contains(cleanPrefix, ignoreCase = true)) {
                                            if (isNotEmpty()) append(" ")
                                            append("Starts with \"$cleanPrefix\"")
                                        }
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = SunnyAmberOnSoft
                                )
                            }
                        }
                    }

                    if (question.inputMode == InputMode.NUMBER_PAD) {
                        val isCorrectFlash = feedback is AnswerFeedback.Correct
                        val isIncorrectFlash = feedback is AnswerFeedback.Incorrect
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = when {
                                isCorrectFlash -> MaterialTheme.colorScheme.primaryContainer
                                isIncorrectFlash -> MaterialTheme.colorScheme.errorContainer
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                            },
                            border = BorderStroke(
                                2.dp,
                                when {
                                    isCorrectFlash -> SproutEmerald
                                    isIncorrectFlash -> MaterialTheme.colorScheme.error
                                    userInput.isNotEmpty() -> MaterialTheme.colorScheme.secondary
                                    else -> MaterialTheme.colorScheme.outline
                                }
                            ),
                            modifier = Modifier
                                .widthIn(min = 152.dp)
                                .graphicsLayer { translationX = shakeOffset.value }
                                .testTag("answer_display_box")
                        ) {
                            Row(
                                modifier = Modifier.padding(
                                    horizontal = 22.dp,
                                    vertical = if (compactMode) 8.dp else 12.dp
                                ),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isCorrectFlash) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = "Correct",
                                        tint = SproutEmerald,
                                        modifier = Modifier.size(26.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                } else if (isIncorrectFlash) {
                                    Icon(
                                        imageVector = Icons.Filled.Cancel,
                                        contentDescription = "Incorrect",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(26.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                }
                                if (!question.unitPrefix.isNullOrBlank()) {
                                    Text(
                                        text = question.unitPrefix,
                                        style = if (compactMode) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.headlineMedium,
                                        color = when {
                                            isCorrectFlash -> SproutEmerald
                                            isIncorrectFlash -> MaterialTheme.colorScheme.error
                                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                }
                                Text(
                                    text = userInput.ifEmpty { "?" },
                                    style = if (compactMode) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.displaySmall,
                                    color = when {
                                        userInput.isEmpty() -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                                        isCorrectFlash -> SproutEmerald
                                        isIncorrectFlash -> MaterialTheme.colorScheme.error
                                        else -> MaterialTheme.colorScheme.onSurface
                                    }
                                )
                                if (!question.unitSuffix.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = question.unitSuffix,
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = if (isIncorrectFlash) {
                                            MaterialTheme.colorScheme.error
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }
                            }
                        }
                        val expectsLargeInteger = !question.allowDecimal &&
                            question.correctAnswer.length >= 4 &&
                            question.correctAnswer.all { it.isDigit() }
                        if (expectsLargeInteger && feedback is AnswerFeedback.Idle) {
                            Text(
                                text = "Digits only — no commas needed",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                                textAlign = TextAlign.Center
                            )
                        }
                    } else if (feedback is AnswerFeedback.Correct) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Correct",
                            tint = SproutEmerald,
                            modifier = Modifier.size(34.dp)
                        )
                    } else if (feedback is AnswerFeedback.Incorrect) {
                        Icon(
                            imageVector = Icons.Filled.Cancel,
                            contentDescription = "Incorrect",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }
            }
        }

        // Audio helper strip sits quietly below the focus card so it never crowds the main puzzle
        if (hasSpeechHelpers) {
            Spacer(modifier = Modifier.height(if (compactMode) 6.dp else 8.dp))
            UkSpeechControlBar(
                speechText = question.speechText,
                speechSentence = question.speechSentence,
                soundEnabled = soundEnabled,
                isSpeaking = isSpeaking,
                onSpeak = { onSpeakPrompt(false) },
                onSpeakSlow = { onSpeakPrompt(true) },
                onSpeakSentence = onSpeakSentence
            )
        }
    }
}

private val KEYPAD_ROWS = listOf(
    listOf("1", "2", "3"),
    listOf("4", "5", "6"),
    listOf("7", "8", "9")
)

@Composable
internal fun KidNumberPad(
    allowDecimal: Boolean,
    hasInput: Boolean,
    onDigit: (String) -> Unit,
    onBackspace: () -> Unit,
    onSubmit: () -> Unit,
    compactMode: Boolean = false
) {
    val keyHeight = if (compactMode) 50.dp else 58.dp
    val actionHeight = if (compactMode) 48.dp else 54.dp
    val rowSpacing = if (compactMode) 6.dp else 8.dp
    val haptics = rememberFroggyHaptics()
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(rowSpacing)
    ) {
        KEYPAD_ROWS.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { d ->
                    KeypadButton(
                        label = d,
                        onClick = {
                            haptics.tap()
                            onDigit(d)
                        },
                        keyHeight = keyHeight,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("keypad_$d")
                    )
                }
            }
        }
        // Bottom row keeps Backspace pinned consistently in the bottom-left corner for integer & decimal modes (item 5)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                onClick = {
                    haptics.tap()
                    onBackspace()
                },
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .weight(1f)
                    .height(actionHeight)
                    .testTag("keypad_backspace")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Backspace,
                        contentDescription = "Backspace",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            KeypadButton(
                label = "0",
                onClick = {
                    haptics.tap()
                    onDigit("0")
                },
                keyHeight = keyHeight,
                modifier = Modifier
                    .weight(1f)
                    .testTag("keypad_0")
            )

            if (allowDecimal) {
                KeypadButton(
                    label = ".",
                    onClick = {
                        haptics.tap()
                        onDigit(".")
                    },
                    keyHeight = keyHeight,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("keypad_dot")
                )
            } else {
                Button(
                    onClick = {
                        haptics.confirm()
                        onSubmit()
                    },
                    enabled = hasInput,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .weight(1f)
                        .height(actionHeight)
                        .testTag("submit_answer_button")
                ) {
                    Icon(Icons.Filled.Check, contentDescription = "Submit answer")
                }
            }
        }

        if (allowDecimal) {
            Button(
                onClick = {
                    haptics.confirm()
                    onSubmit()
                },
                enabled = hasInput,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(actionHeight)
                    .testTag("submit_answer_button")
            ) {
                Icon(Icons.Filled.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.practice_check), style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun KeypadButton(
    label: String,
    onClick: () -> Unit,
    keyHeight: Dp = 58.dp,
    modifier: Modifier = Modifier
) {
    val topColor = MaterialTheme.colorScheme.surface
    val lipColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.72f)
    val borderColor = MaterialTheme.colorScheme.outline
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        modifier = modifier
            .height(keyHeight)
            .clip(RoundedCornerShape(18.dp))
            .drawBehind {
                drawTactilePondKeycap(
                    topColor = topColor,
                    bottomLipColor = lipColor,
                    borderColor = borderColor,
                    cornerRadiusPx = 18.dp.toPx(),
                    lipDepthPx = 3.5.dp.toPx()
                )
            }
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(bottom = 3.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.headlineSmall.copy(fontSize = if (keyHeight < 54.dp) 24.sp else 27.sp),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}


