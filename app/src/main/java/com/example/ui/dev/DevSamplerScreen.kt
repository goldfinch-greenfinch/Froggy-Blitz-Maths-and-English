package com.example.ui.dev

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.domain.curriculum.CurriculumRegistry
import com.example.domain.curriculum.Subject
import com.example.domain.model.InputMode
import com.example.ui.components.LetterTileScramblePad
import com.example.ui.components.MissingLettersChoicePad
import com.example.ui.components.PunctuationDropPad
import com.example.ui.components.ResponsiveChoiceCards
import com.example.ui.components.SentenceOrderBuilderPad
import com.example.ui.components.TapWordSentencePad
import com.example.ui.screens.KidNumberPad
import com.example.ui.screens.QuestionCardContent
import com.example.ui.theme.BerryPlum
import com.example.ui.theme.BerryPlumSoft
import com.example.ui.theme.SproutEmerald
import com.example.ui.theme.SproutEmeraldSoft
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.SunnyAmberOnSoft
import com.example.ui.theme.SunnyAmberSoft
import com.example.ui.viewmodel.AnswerFeedback

@Composable
fun DevSamplerScreen(
    onClose: () -> Unit,
    samplerViewModel: DevSamplerViewModel = viewModel()
) {
    val state by samplerViewModel.state.collectAsStateWithLifecycle()
    val qaMode by samplerViewModel.qaMode.collectAsStateWithLifecycle()
    val encounterState by samplerViewModel.encounterState.collectAsStateWithLifecycle()
    val visualState by samplerViewModel.visualState.collectAsStateWithLifecycle()
    val qaMiniGameStats by samplerViewModel.qaMiniGameStats.collectAsStateWithLifecycle()
    val isSpeaking by samplerViewModel.isSpeaking.collectAsStateWithLifecycle()
    var showJumpDialog by remember { mutableStateOf(false) }

    DisposableEffect(samplerViewModel) {
        onDispose { samplerViewModel.stopAudio() }
    }

    BackHandler(onBack = {
        samplerViewModel.stopAudio()
        onClose()
    })

    val activeCategory = state.currentCategory
    val activeSubject = activeCategory?.subject ?: Subject.MATHS
    val isEnglish = activeSubject == Subject.ENGLISH
    val subjectAccent = if (isEnglish) BerryPlum else SproutEmerald

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (qaMode == DevQaMode.ENCOUNTERS) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 6.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { samplerViewModel.previousEncounter() },
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("dev_encounter_prev_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.dev_sampler_prev),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.dev_sampler_prev),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        OutlinedButton(
                            onClick = { samplerViewModel.resetCurrentEncounter() },
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("dev_encounter_reset_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = stringResource(R.string.dev_encounter_reset),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.dev_encounter_reset),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        Button(
                            onClick = { samplerViewModel.nextEncounter() },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SunnyAmber),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("dev_encounter_next_button")
                        ) {
                            Text(
                                text = stringResource(R.string.dev_sampler_next),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = SunnyAmberOnSoft,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = SunnyAmberOnSoft,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            } else if (qaMode == DevQaMode.VISUALS) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 6.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { samplerViewModel.previousVisual() },
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("dev_visual_prev_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.dev_sampler_prev),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.dev_sampler_prev),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        OutlinedButton(
                            onClick = { samplerViewModel.resetCurrentVisual() },
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("dev_visual_replay_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = stringResource(R.string.dev_visual_replay),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.dev_visual_replay),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        Button(
                            onClick = { samplerViewModel.nextVisual() },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BerryPlum),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("dev_visual_next_button")
                        ) {
                            Text(
                                text = stringResource(R.string.dev_sampler_next),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            } else if (!state.isRunComplete) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 6.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { samplerViewModel.previousCategory() },
                            enabled = state.currentIndex > 0,
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("dev_prev_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.dev_sampler_prev),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.dev_sampler_prev),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        OutlinedButton(
                            onClick = { samplerViewModel.rerollCurrentQuestion() },
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("dev_reroll_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = stringResource(R.string.dev_sampler_reroll),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.dev_sampler_reroll),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        val isLast = state.currentIndex >= state.totalCount - 1
                        Button(
                            onClick = { samplerViewModel.nextCategory() },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = subjectAccent),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("dev_next_button")
                        ) {
                            Text(
                                text = if (isLast) {
                                    stringResource(R.string.dev_sampler_finish_run)
                                } else {
                                    stringResource(R.string.dev_sampler_next)
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Row 1: Close, Dev Title + Emulator-Only tag, and Jump-to-Category index pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(
                            onClick = {
                                samplerViewModel.stopAudio()
                                onClose()
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("dev_sampler_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = stringResource(R.string.dev_sampler_close),
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.BugReport,
                                    contentDescription = null,
                                    tint = SunnyAmber,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = stringResource(R.string.dev_sampler_title),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Text(
                                text = stringResource(R.string.dev_sampler_emulator_badge),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        onClick = { showJumpDialog = true },
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.testTag("dev_jump_list_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.FormatListNumbered,
                                contentDescription = "Open category list",
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = when (qaMode) {
                                    DevQaMode.ENCOUNTERS -> "${encounterState.currentIndex + 1} / ${encounterState.totalCount}"
                                    DevQaMode.VISUALS -> "${visualState.currentIndex + 1} / ${visualState.totalCount}"
                                    DevQaMode.CATEGORIES -> "${(state.currentIndex + 1).coerceAtMost(state.totalCount)} / ${state.totalCount}"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Mode Switcher: Quiz (68) | Games (7) | Visuals (13)
                val allCount = CurriculumRegistry.allCategories.size
                val mathsCount = CurriculumRegistry.categories.size
                val engCount = CurriculumRegistry.englishCategories.size
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DevQaModePill(
                        label = stringResource(R.string.dev_qa_mode_categories, allCount),
                        icon = Icons.Filled.Quiz,
                        selected = qaMode == DevQaMode.CATEGORIES,
                        accent = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.onPrimary,
                        testTag = "dev_mode_categories",
                        onClick = { samplerViewModel.selectQaMode(DevQaMode.CATEGORIES) },
                        modifier = Modifier.weight(1f)
                    )
                    DevQaModePill(
                        label = stringResource(R.string.dev_qa_mode_encounters, encounterState.totalCount),
                        icon = Icons.Filled.Casino,
                        selected = qaMode == DevQaMode.ENCOUNTERS,
                        accent = SunnyAmber,
                        selectedTextColor = SunnyAmberOnSoft,
                        testTag = "dev_mode_encounters",
                        onClick = { samplerViewModel.selectQaMode(DevQaMode.ENCOUNTERS) },
                        modifier = Modifier.weight(1f)
                    )
                    DevQaModePill(
                        label = stringResource(R.string.dev_qa_mode_visuals, visualState.totalCount),
                        icon = Icons.Filled.Palette,
                        selected = qaMode == DevQaMode.VISUALS,
                        accent = BerryPlum,
                        selectedTextColor = Color.White,
                        testTag = "dev_mode_visuals",
                        onClick = { samplerViewModel.selectQaMode(DevQaMode.VISUALS) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // 1-Tap "Recent Changes" Quick-Jump Strip for fast emulator QA inspection
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .testTag("dev_recent_changes_strip"),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.dev_recent_changes_label) + ":",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    DevRecentQuickJumpChip(
                        label = "Daily Screen",
                        selected = qaMode == DevQaMode.VISUALS && visualState.currentPreset == DevVisualPreset.SCREEN_DAILY_REWARD,
                        accent = SunnyAmber,
                        testTag = "dev_quick_daily_reward_screen",
                        onClick = { samplerViewModel.jumpToVisualPreset(DevVisualPreset.SCREEN_DAILY_REWARD) }
                    )
                    DevRecentQuickJumpChip(
                        label = "Xmas Cracker",
                        selected = qaMode == DevQaMode.ENCOUNTERS && encounterState.currentPreset == DevEncounterPreset.SEASONAL_CHRISTMAS,
                        accent = Color(0xFFC62828),
                        testTag = "dev_quick_seasonal_christmas",
                        onClick = { samplerViewModel.jumpToEncounterPreset(DevEncounterPreset.SEASONAL_CHRISTMAS) }
                    )
                    DevRecentQuickJumpChip(
                        label = "Easter Egg",
                        selected = qaMode == DevQaMode.ENCOUNTERS && encounterState.currentPreset == DevEncounterPreset.SEASONAL_EASTER,
                        accent = Color(0xFF7B4FD6),
                        testTag = "dev_quick_seasonal_easter",
                        onClick = { samplerViewModel.jumpToEncounterPreset(DevEncounterPreset.SEASONAL_EASTER) }
                    )
                    DevRecentQuickJumpChip(
                        label = "Love Letter",
                        selected = qaMode == DevQaMode.ENCOUNTERS && encounterState.currentPreset == DevEncounterPreset.SEASONAL_VALENTINES,
                        accent = Color(0xFFD81B60),
                        testTag = "dev_quick_seasonal_valentines",
                        onClick = { samplerViewModel.jumpToEncounterPreset(DevEncounterPreset.SEASONAL_VALENTINES) }
                    )
                    DevRecentQuickJumpChip(
                        label = "Keepsake Box",
                        selected = qaMode == DevQaMode.ENCOUNTERS && encounterState.currentPreset == DevEncounterPreset.SEASONAL_HEART_AVERSARY,
                        accent = Color(0xFFE63973),
                        testTag = "dev_quick_seasonal_heart",
                        onClick = { samplerViewModel.jumpToEncounterPreset(DevEncounterPreset.SEASONAL_HEART_AVERSARY) }
                    )
                    DevRecentQuickJumpChip(
                        label = "Pumpkin",
                        selected = qaMode == DevQaMode.ENCOUNTERS && encounterState.currentPreset == DevEncounterPreset.SEASONAL_HALLOWEEN,
                        accent = Color(0xFFE85D04),
                        testTag = "dev_quick_seasonal_halloween",
                        onClick = { samplerViewModel.jumpToEncounterPreset(DevEncounterPreset.SEASONAL_HALLOWEEN) }
                    )
                    DevRecentQuickJumpChip(
                        label = "Tadpole Dash",
                        selected = qaMode == DevQaMode.ENCOUNTERS && encounterState.currentPreset == DevEncounterPreset.TADPOLE_DASH,
                        accent = Color(0xFF009688),
                        testTag = "dev_quick_tadpole_dash",
                        onClick = { samplerViewModel.jumpToEncounterPreset(DevEncounterPreset.TADPOLE_DASH) }
                    )
                    DevRecentQuickJumpChip(
                        label = "Croak Chorus",
                        selected = qaMode == DevQaMode.ENCOUNTERS && encounterState.currentPreset == DevEncounterPreset.CROAK_CHORUS,
                        accent = Color(0xFF7B4FD6),
                        testTag = "dev_quick_croak_chorus",
                        onClick = { samplerViewModel.jumpToEncounterPreset(DevEncounterPreset.CROAK_CHORUS) }
                    )
                    DevRecentQuickJumpChip(
                        label = "High Scores",
                        selected = qaMode == DevQaMode.VISUALS && visualState.currentPreset == DevVisualPreset.SCREEN_STATS,
                        accent = SproutEmerald,
                        testTag = "dev_quick_high_scores",
                        onClick = { samplerViewModel.jumpToVisualPreset(DevVisualPreset.SCREEN_STATS) }
                    )
                    DevRecentQuickJumpChip(
                        label = "Fly Frenzy",
                        selected = qaMode == DevQaMode.ENCOUNTERS && encounterState.currentPreset == DevEncounterPreset.FLY_FRENZY,
                        accent = SproutEmerald,
                        testTag = "dev_quick_fly_frenzy",
                        onClick = { samplerViewModel.jumpToEncounterPreset(DevEncounterPreset.FLY_FRENZY) }
                    )
                    DevRecentQuickJumpChip(
                        label = "Pond Defence",
                        selected = qaMode == DevQaMode.ENCOUNTERS && encounterState.currentPreset == DevEncounterPreset.FROGSPAWN_DEFENCE,
                        accent = Color(0xFF2196D3),
                        testTag = "dev_quick_pond_defence",
                        onClick = { samplerViewModel.jumpToEncounterPreset(DevEncounterPreset.FROGSPAWN_DEFENCE) }
                    )
                    DevRecentQuickJumpChip(
                        label = "Daily Bonus",
                        selected = qaMode == DevQaMode.VISUALS && visualState.currentPreset == DevVisualPreset.DAILY_BONUS_MODAL,
                        accent = SunnyAmber,
                        testTag = "dev_quick_daily_bonus",
                        onClick = { samplerViewModel.jumpToVisualPreset(DevVisualPreset.DAILY_BONUS_MODAL) }
                    )
                    DevRecentQuickJumpChip(
                        label = "Seasons",
                        selected = qaMode == DevQaMode.VISUALS && visualState.currentPreset == DevVisualPreset.SEASONAL_EVENTS_SHOWCASE,
                        accent = BerryPlum,
                        testTag = "dev_quick_seasons",
                        onClick = { samplerViewModel.jumpToVisualPreset(DevVisualPreset.SEASONAL_EVENTS_SHOWCASE) }
                    )
                    DevRecentQuickJumpChip(
                        label = "Birthday Pop",
                        selected = qaMode == DevQaMode.ENCOUNTERS && encounterState.currentPreset == DevEncounterPreset.BIRTHDAY_BALLOON_POP,
                        accent = BerryPlum,
                        testTag = "dev_quick_birthday_pop",
                        onClick = { samplerViewModel.jumpToEncounterPreset(DevEncounterPreset.BIRTHDAY_BALLOON_POP) }
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                if (qaMode == DevQaMode.ENCOUNTERS) {
                    val encProgress = (encounterState.currentIndex + 1).toFloat() / encounterState.totalCount.toFloat()
                    LinearProgressIndicator(
                        progress = { encProgress },
                        color = SunnyAmber,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    DevEncounterCyclerHost(
                        state = encounterState,
                        onAdjustSimulatedKeys = { samplerViewModel.adjustSimulatedKeys(it) },
                        onPullSlotLever = { samplerViewModel.qaPullSlotLever() },
                        onSlotReelTick = { samplerViewModel.qaSlotReelTick() },
                        onSlotRevealComplete = { samplerViewModel.qaSlotRevealComplete(it) },
                        onUnlockChest = { samplerViewModel.qaUnlockChest() },
                        onPickLilyPad = { samplerViewModel.qaPickLilyPad(it) },
                        onHopNextFrogPad = { samplerViewModel.qaHopNextFrogPad() },
                        onBankFrogHopPot = { samplerViewModel.qaBankFrogHopPot() },
                        onSpinTadpoleWheel = { samplerViewModel.qaSpinTadpoleWheel() },
                        onWheelTick = { samplerViewModel.qaWheelTick(it) },
                        onTadpoleWheelRevealComplete = { samplerViewModel.qaTadpoleWheelRevealComplete(it) },
                        onFlyCaughtSound = { samplerViewModel.qaFlyCaughtSound(it) },
                        onFinishFlyFrenzy = { samplerViewModel.qaFinishFlyFrenzy(it) },
                        onPredatorRepelSound = { samplerViewModel.qaPredatorRepelSound() },
                        onSpawnEatenSound = { samplerViewModel.qaSpawnEatenSound() },
                        onFinishFrogspawnDefence = { samplerViewModel.qaFinishFrogspawnDefence(it) },
                        onGemCollectedSound = { samplerViewModel.qaGemCollectSound(it) },
                        onLogBonkSound = { samplerViewModel.qaLogBonkSound() },
                        onFinishTadpoleDash = { samplerViewModel.qaFinishTadpoleDash(it) },
                        onChorusPadSound = { samplerViewModel.qaChorusPadSound(it) },
                        onChorusRoundClearSound = { samplerViewModel.qaChorusRoundClearSound(it) },
                        onChorusWrongSound = { samplerViewModel.qaWrongSound() },
                        onFinishCroakChorus = { samplerViewModel.qaFinishCroakChorus(it) },
                        onLeapJumpSound = { samplerViewModel.qaLeapJumpSound(it) },
                        onLeapLandSound = { samplerViewModel.qaLeapLandSound(it) },
                        onLeapSplashSound = { samplerViewModel.qaLeapSplashSound() },
                        onFinishLilyPadLeap = { samplerViewModel.qaFinishLilyPadLeap(it) },
                        onPebbleSkipSound = { samplerViewModel.qaPebbleSkipSound(it) },
                        onPebbleTargetHitSound = { samplerViewModel.qaGemCollectSound(it) },
                        onPebbleReedBumpSound = { samplerViewModel.qaLogBonkSound() },
                        onFinishPebbleSkim = { samplerViewModel.qaFinishPebbleSkim(it) },
                        onFireflyChimeSound = { samplerViewModel.qaFireflyChimeSound(it) },
                        onFireflyRoundClearSound = { samplerViewModel.qaChorusRoundClearSound(it) },
                        onFireflyWrongSound = { samplerViewModel.qaWrongSound() },
                        onFinishFireflyConnect = { samplerViewModel.qaFinishFireflyConnect(it) },
                        onOpenSeasonalSurprise = { samplerViewModel.qaOpenSeasonalSurprise() },
                        onEncounterContinue = { samplerViewModel.qaContinueFromEncounter() },
                        onStampSlamSound = { samplerViewModel.qaStampSlamSound(it) },
                        onPetUnlockedSound = { samplerViewModel.qaPetUnlockedSound(it) },
                        onFoodUnlockedSound = { samplerViewModel.qaFoodUnlockedSound(it) },
                        onFrogRewardUnlockedSound = { samplerViewModel.qaFrogRewardUnlockedSound(it) },
                        onDismissStampReveal = { samplerViewModel.qaDismissStampReveal() },
                        onDismissRewardReveal = { samplerViewModel.qaDismissStampReveal() },
                        onPickBirthdayGift = { samplerViewModel.qaPickBirthdayGift(it) },
                        onClaimBirthdayGift = { samplerViewModel.qaClaimBirthdayGift() },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )
                } else if (qaMode == DevQaMode.VISUALS) {
                    val visualProgress = (visualState.currentIndex + 1).toFloat() / visualState.totalCount.toFloat()
                    LinearProgressIndicator(
                        progress = { visualProgress },
                        color = BerryPlum,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    DevVisualsCyclerHost(
                        state = visualState,
                        qaMiniGameStats = qaMiniGameStats,
                        onPlayStampCroak = { samplerViewModel.qaPlayStampCroak(it) },
                        onStampSlamSound = { samplerViewModel.qaStampSlamSound(it) },
                        onFoodUnlockedSound = { samplerViewModel.qaFoodUnlockedSound(it) },
                        onPetUnlockedSound = { samplerViewModel.qaPetUnlockedSound(it) },
                        onFrogRewardUnlockedSound = { samplerViewModel.qaFrogRewardUnlockedSound(it) },
                        onAdvanceNext = { samplerViewModel.nextVisual() },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )
                } else {
                // Row 2: Subject filter tabs (All 68 / Maths 34 / English 34)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SubjectFilterPill(
                        label = "All ($allCount)",
                        selected = state.subjectFilter == DevSubjectFilter.ALL,
                        accent = MaterialTheme.colorScheme.primary,
                        testTag = "dev_filter_all",
                        onClick = { samplerViewModel.selectSubjectFilter(DevSubjectFilter.ALL) },
                        modifier = Modifier.weight(1f)
                    )
                    SubjectFilterPill(
                        label = "Maths ($mathsCount)",
                        selected = state.subjectFilter == DevSubjectFilter.MATHS,
                        accent = SproutEmerald,
                        testTag = "dev_filter_maths",
                        onClick = { samplerViewModel.selectSubjectFilter(DevSubjectFilter.MATHS) },
                        modifier = Modifier.weight(1f)
                    )
                    SubjectFilterPill(
                        label = "English ($engCount)",
                        selected = state.subjectFilter == DevSubjectFilter.ENGLISH,
                        accent = BerryPlum,
                        testTag = "dev_filter_english",
                        onClick = { samplerViewModel.selectSubjectFilter(DevSubjectFilter.ENGLISH) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Row 3: Level selector (Rnd, L1..L5) + Answer Peek & Auto-Advance toggles
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CompactDevChip(
                        label = "Rnd",
                        selected = state.selectedLevel == null,
                        testTag = "dev_level_rnd",
                        onClick = { samplerViewModel.selectLevel(null) }
                    )
                    for (lvl in 1..5) {
                        CompactDevChip(
                            label = "L$lvl",
                            selected = state.selectedLevel == lvl,
                            testTag = "dev_level_$lvl",
                            onClick = { samplerViewModel.selectLevel(lvl) }
                        )
                    }

                    Spacer(modifier = Modifier.width(2.dp))

                    Surface(
                        onClick = { samplerViewModel.toggleAnswerPeek() },
                        shape = RoundedCornerShape(50),
                        color = if (state.showAnswerPeek) SunnyAmberSoft else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            1.dp,
                            if (state.showAnswerPeek) SunnyAmber else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier.testTag("dev_peek_toggle")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = if (state.showAnswerPeek) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                contentDescription = "Toggle answer peek",
                                tint = if (state.showAnswerPeek) SunnyAmberOnSoft else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Ans",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (state.showAnswerPeek) SunnyAmberOnSoft else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        onClick = { samplerViewModel.toggleAutoAdvance() },
                        shape = RoundedCornerShape(50),
                        color = if (state.autoAdvanceOnCorrect) SproutEmeraldSoft else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            1.dp,
                            if (state.autoAdvanceOnCorrect) SproutEmerald else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier.testTag("dev_auto_advance_toggle")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.FastForward,
                                contentDescription = "Toggle auto advance",
                                tint = if (state.autoAdvanceOnCorrect) SproutEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Auto",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (state.autoAdvanceOnCorrect) SproutEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Progress bar across active category queue
                val progressFraction = if (state.totalCount > 0) {
                    if (state.isRunComplete) 1f else (state.currentIndex + 1).toFloat() / state.totalCount.toFloat()
                } else 0f
                LinearProgressIndicator(
                    progress = { progressFraction },
                    color = subjectAccent,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                )

                Spacer(modifier = Modifier.height(6.dp))

                if (state.isRunComplete) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        DevRunSummaryCard(
                            state = state,
                            onJumpToCategory = { samplerViewModel.jumpToCategory(it) },
                            onRetryFlagged = { samplerViewModel.retryFlaggedCategories() },
                            onRestartAll = { samplerViewModel.restartRun() }
                        )
                    }
                } else {
                    // Category telemetry header card
                    if (activeCategory != null) {
                        val question = state.currentQuestion
                        val levelIdx = ((question?.level ?: 1) - 1).coerceIn(0, activeCategory.levelTitles.lastIndex)
                        val levelName = activeCategory.levelTitles.getOrNull(levelIdx).orEmpty()

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.2.dp, subjectAccent.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("dev_category_header")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (isEnglish) BerryPlumSoft else SproutEmeraldSoft
                                    ) {
                                        Text(
                                            text = if (isEnglish) "ENG #${activeCategory.curriculumOrder}" else "MATH #${activeCategory.curriculumOrder}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = subjectAccent,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }

                                    Text(
                                        text = activeCategory.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )

                                    OutcomeIcon(
                                        outcome = state.outcomes[activeCategory.id] ?: DevCategoryOutcome.UNTESTED
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${activeCategory.id} • L${question?.level ?: 1}: $levelName",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )

                                    if (state.showAnswerPeek && question != null) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = SunnyAmberSoft,
                                            modifier = Modifier.testTag("dev_answer_peek_chip")
                                        ) {
                                            Text(
                                                text = "Ans: ${question.correctAnswer}",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = SunnyAmberOnSoft,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier
                                                    .widthIn(max = 170.dp)
                                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Question Card Area (exact production renderer!)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        val errorText = state.generatorError
                        val question = state.currentQuestion
                        when {
                            errorText != null -> {
                                Card(
                                    shape = RoundedCornerShape(24.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .testTag("dev_generator_error_card")
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(20.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = "Generator Exception",
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = errorText,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                            question != null -> {
                                AnimatedContent(
                                    targetState = question,
                                    transitionSpec = {
                                        (slideInHorizontally(tween(150)) { it / 5 } + fadeIn(tween(130)))
                                            .togetherWith(slideOutHorizontally(tween(110)) { -it / 5 } + fadeOut(tween(90)))
                                    },
                                    label = "dev_question_transition"
                                ) { q ->
                                    QuestionCardContent(
                                        question = q,
                                        userInput = state.userInput,
                                        feedback = state.feedback,
                                        soundEnabled = true,
                                        isSpeaking = isSpeaking,
                                        onSpeakPrompt = { slow -> samplerViewModel.speakCurrentPrompt(slow) },
                                        onSpeakSentence = { samplerViewModel.speakCurrentSentence() },
                                        onSpeakQuestion = { samplerViewModel.speakCurrentQuestion() }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Exact interactive input pad or incorrect explanation card
                    when (val fb = state.feedback) {
                        is AnswerFeedback.Incorrect -> {
                            Card(
                                shape = RoundedCornerShape(22.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("dev_feedback_incorrect_card")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "Expected: ${fb.correctAnswer}",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontSize = 19.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = fb.explanation,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.92f),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                        AnswerFeedback.Idle, is AnswerFeedback.Correct -> {
                            state.currentQuestion?.let { q ->
                                val accentColor = if (isEnglish) BerryPlum else MaterialTheme.colorScheme.secondary
                                when (q.inputMode) {
                                    InputMode.NUMBER_PAD -> {
                                        KidNumberPad(
                                            allowDecimal = q.allowDecimal,
                                            hasInput = state.userInput.isNotEmpty() && fb is AnswerFeedback.Idle,
                                            onDigit = { samplerViewModel.appendKeypadInput(it) },
                                            onBackspace = { samplerViewModel.backspaceKeypad() },
                                            onSubmit = { samplerViewModel.submitKeypadAnswer() }
                                        )
                                    }
                                    InputMode.MULTIPLE_CHOICE -> {
                                        ResponsiveChoiceCards(
                                            choices = q.choices,
                                            accentColor = accentColor,
                                            onSelect = { samplerViewModel.submitChoice(it) }
                                        )
                                    }
                                    InputMode.MISSING_LETTERS -> {
                                        MissingLettersChoicePad(
                                            choices = q.choices,
                                            onSelect = { samplerViewModel.submitChoice(it) }
                                        )
                                    }
                                    InputMode.LETTER_SCRAMBLE, InputMode.AUDIO_SPELLING_TILES -> {
                                        LetterTileScramblePad(
                                            tilePool = q.tilePool,
                                            selectedIndices = state.selectedTileIndices,
                                            targetSlotCount = q.targetSlotCount.takeIf { it > 0 } ?: q.correctAnswer.length,
                                            feedback = state.feedback,
                                            onTapBankTile = { samplerViewModel.toggleScrambleTile(it) },
                                            onRemoveSlotAt = { samplerViewModel.removePlacedSlot(it) },
                                            onClear = { samplerViewModel.clearSelectedTiles() },
                                            onBackspace = { samplerViewModel.backspaceTile() },
                                            onSubmit = { samplerViewModel.submitAssembledTiles() }
                                        )
                                    }
                                    InputMode.SENTENCE_BUILDER -> {
                                        SentenceOrderBuilderPad(
                                            tilePool = q.tilePool,
                                            selectedIndices = state.selectedTileIndices,
                                            feedback = state.feedback,
                                            onTapBankTile = { samplerViewModel.toggleScrambleTile(it) },
                                            onRemoveSlotAt = { samplerViewModel.removePlacedSlot(it) },
                                            onClear = { samplerViewModel.clearSelectedTiles() },
                                            onSubmit = { samplerViewModel.submitAssembledTiles() }
                                        )
                                    }
                                    InputMode.TAP_WORD_IN_SENTENCE -> {
                                        TapWordSentencePad(
                                            sentenceTokens = q.sentenceTokens,
                                            selectedWord = state.userInput,
                                            feedback = state.feedback,
                                            onTapWord = { samplerViewModel.submitTappedWord(it) },
                                            actionCue = q.actionCue
                                        )
                                    }
                                    InputMode.PUNCTUATION_DROP -> {
                                        PunctuationDropPad(
                                            sentenceTokens = q.sentenceTokens,
                                            markToPlace = q.punctuationMarkToPlace ?: ",",
                                            feedback = state.feedback,
                                            onTapGapAfterToken = { samplerViewModel.submitPunctuationGap(it) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                }
            }
        }
    }

    if (showJumpDialog) {
        when (qaMode) {
            DevQaMode.ENCOUNTERS -> {
                DevEncounterJumpDialog(
                    presets = encounterState.presets,
                    currentIndex = encounterState.currentIndex,
                    onSelectIndex = { samplerViewModel.selectEncounterIndex(it) },
                    onDismiss = { showJumpDialog = false }
                )
            }
            DevQaMode.VISUALS -> {
                DevVisualJumpDialog(
                    presets = visualState.presets,
                    currentIndex = visualState.currentIndex,
                    onSelectIndex = { samplerViewModel.selectVisualIndex(it) },
                    onDismiss = { showJumpDialog = false }
                )
            }
            DevQaMode.CATEGORIES -> {
                DevCategoryJumpDialog(
                    categories = state.categories,
                    currentIndex = state.currentIndex,
                    outcomes = state.outcomes,
                    onSelectIndex = { samplerViewModel.jumpToCategory(it) },
                    onDismiss = { showJumpDialog = false }
                )
            }
        }
    }
}

@Composable
private fun DevQaModePill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    accent: Color,
    selectedTextColor: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) accent else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, if (selected) accent else MaterialTheme.colorScheme.outline),
        modifier = modifier
            .height(48.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) selectedTextColor else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                color = if (selected) selectedTextColor else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SubjectFilterPill(
    label: String,
    selected: Boolean,
    accent: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) accent else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, if (selected) accent else MaterialTheme.colorScheme.outline),
        modifier = modifier.testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CompactDevChip(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
        modifier = Modifier.testTag(testTag)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun DevRecentQuickJumpChip(
    label: String,
    selected: Boolean,
    accent: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) accent else accent.copy(alpha = 0.12f),
        border = BorderStroke(1.2.dp, accent.copy(alpha = if (selected) 1f else 0.55f)),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.ExtraBold,
            color = if (selected) Color.White else accent,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
        )
    }
}
