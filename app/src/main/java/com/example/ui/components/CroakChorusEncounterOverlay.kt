package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.gamification.ChorusFrogPad
import com.example.domain.gamification.ChorusTapOutcome
import com.example.domain.gamification.CroakChorusEngine
import com.example.domain.gamification.CroakChorusResult
import com.example.domain.gamification.PondBiome
import com.example.domain.gamification.WorldEncounter
import com.example.ui.theme.FrogGold
import com.example.ui.theme.GentleCoral
import com.example.ui.theme.GentleCoralOnSoft
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.SproutEmerald
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.SunnyAmberOnSoft
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private enum class CroakChorusPhase {
    READY,
    WATCHING,
    PLAYER_TURN,
    ROUND_CLEAR,
    FINISHED
}

private val ChorusViolet = Color(0xFF7B4FD6)
private val ChorusVioletSoft = Color(0xFFEDE6FC)
private val ChorusVioletOnSoft = Color(0xFF47218C)

/**
 * Interactive Croak Chorus musical memory mini-game!
 * Features distinct silhouettes & shape badges per frog (#16), free-play sound-check on READY,
 * replay-melody button, 1 forgiving retry, multi-note clear bursts (#17), haptics (#6),
 * custom frog conductor badge (#30), biome twilight backdrop (#31), medals (#32),
 * hoisted Canvas paths (#34), and externalized copy (#38).
 */
@Composable
fun CroakChorusEncounterOverlay(
    encounter: WorldEncounter.CroakChorus,
    onChorusPadSound: (Int) -> Unit,
    onRoundClearSound: (Int) -> Unit,
    onWrongSound: () -> Unit,
    onFinish: (CroakChorusResult) -> Unit,
    onContinue: () -> Unit
) {
    val haptics = rememberFroggyHaptics()
    val activeBiome = LocalActivePondBiome.current
    val reducedMotion = LocalReducedMotion.current

    var phase by remember {
        mutableStateOf(if (encounter.isFinished) CroakChorusPhase.FINISHED else CroakChorusPhase.READY)
    }
    var sequence by remember { mutableStateOf<List<Int>>(emptyList()) }
    var currentInputIndex by remember { mutableIntStateOf(0) }
    var roundsCleared by remember { mutableIntStateOf(encounter.roundsCleared) }
    var liveStars by remember { mutableIntStateOf(encounter.starsEarned) }
    var totalCorrectNotes by remember { mutableIntStateOf(encounter.totalCorrectNotes) }
    var litPadIndex by remember { mutableStateOf<Int?>(null) }
    var wrongPadIndex by remember { mutableStateOf<Int?>(null) }
    var retriesLeft by remember { mutableIntStateOf(1) }
    var showingRetryMessage by remember { mutableStateOf(false) }
    var replaysUsedThisRound by remember { mutableStateOf(false) }
    var playbackTrigger by remember { mutableIntStateOf(0) }
    var celebrationBurst by remember { mutableStateOf(false) }
    var hasReportedFinish by remember { mutableStateOf(encounter.isFinished) }
    val scope = rememberCoroutineScope()

    // Hoisted reusable Path objects (#34)
    val reedPath = remember { Path() }
    val shapePath = remember { Path() }

    val ambient = rememberInfiniteTransition(label = "croak_chorus_ambient")
    val fireflyPhase by ambient.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
        label = "firefly_glow"
    )

    LaunchedEffect(encounter.isFinished) {
        if (encounter.isFinished) {
            phase = CroakChorusPhase.FINISHED
            hasReportedFinish = true
        }
    }

    LaunchedEffect(phase, playbackTrigger) {
        if (phase != CroakChorusPhase.WATCHING || sequence.isEmpty()) return@LaunchedEffect
        litPadIndex = null
        wrongPadIndex = null
        delay(380L)
        val stepMs = CroakChorusEngine.playbackStepDelayMs(roundsCleared + 1)
        val litMs = (stepMs * 0.65f).toLong().coerceAtLeast(165L)
        val gapMs = (stepMs - litMs).coerceAtLeast(75L)

        for (padIdx in sequence) {
            litPadIndex = padIdx
            onChorusPadSound(padIdx)
            delay(litMs)
            litPadIndex = null
            delay(gapMs)
        }
        showingRetryMessage = false
        currentInputIndex = 0
        phase = CroakChorusPhase.PLAYER_TURN
    }

    val displayStars = if (encounter.isFinished) encounter.starsEarned else liveStars
    val displayRounds = if (encounter.isFinished) encounter.roundsCleared else roundsCleared
    val displayBest = maxOf(encounter.bestScore, displayStars)

    fun handlePadTap(padIndex: Int) {
        // Free-play sound-check while READY (#17)!
        if (phase == CroakChorusPhase.READY) {
            onChorusPadSound(padIndex)
            haptics.tap()
            scope.launch {
                litPadIndex = padIndex
                delay(240L)
                if (litPadIndex == padIndex) litPadIndex = null
            }
            return
        }
        if (phase != CroakChorusPhase.PLAYER_TURN) return

        val outcome = CroakChorusEngine.evaluateTap(
            sequence = sequence,
            currentInputIndex = currentInputIndex,
            tappedPadIndex = padIndex,
            roundsClearedSoFar = roundsCleared,
            starsEarnedSoFar = liveStars
        )

        when (outcome) {
            is ChorusTapOutcome.CorrectStep -> {
                onChorusPadSound(padIndex)
                haptics.tap()
                totalCorrectNotes += 1
                currentInputIndex = outcome.nextInputIndex
                scope.launch {
                    litPadIndex = padIndex
                    delay(200L)
                    if (litPadIndex == padIndex) litPadIndex = null
                }
            }
            is ChorusTapOutcome.RoundCleared -> {
                onChorusPadSound(padIndex)
                haptics.success()
                totalCorrectNotes += 1
                roundsCleared = outcome.roundNumber
                liveStars = outcome.totalStarsSoFar
                replaysUsedThisRound = false
                celebrationBurst = true
                phase = CroakChorusPhase.ROUND_CLEAR
                scope.launch {
                    litPadIndex = padIndex
                    delay(220L)
                    litPadIndex = null
                    onRoundClearSound(outcome.roundNumber)
                    delay(760L)
                    celebrationBurst = false
                    sequence = CroakChorusEngine.appendNextStep(sequence)
                    currentInputIndex = 0
                    playbackTrigger += 1
                    phase = CroakChorusPhase.WATCHING
                }
            }
            is ChorusTapOutcome.WrongPad -> {
                onWrongSound()
                haptics.errorBump()
                wrongPadIndex = padIndex
                if (retriesLeft > 0) {
                    // Forgiving first mistake (#17)!
                    retriesLeft -= 1
                    showingRetryMessage = true
                    scope.launch {
                        delay(420L)
                        wrongPadIndex = null
                        playbackTrigger += 1
                        phase = CroakChorusPhase.WATCHING
                    }
                } else {
                    phase = CroakChorusPhase.FINISHED
                    if (!hasReportedFinish) {
                        hasReportedFinish = true
                        val result = CroakChorusEngine.calculateResult(
                            totalStars = liveStars,
                            roundsCleared = roundsCleared,
                            totalCorrectNotes = totalCorrectNotes
                        )
                        onFinish(result)
                    }
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF140D2A).copy(alpha = 0.84f))
            .safeDrawingPadding()
            .testTag("croak_chorus_encounter_overlay"),
        contentAlignment = Alignment.Center
    ) {
        MiniGameResponsiveShell(modifier = Modifier.fillMaxSize()) { _, cardMaxWidth ->
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = cardMaxWidth)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    shape = RoundedCornerShape(32.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(3.dp, ChorusViolet),
                    elevation = CardDefaults.cardElevation(defaultElevation = 14.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            MiniGameFrogPilotBadge(size = 38.dp)
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = ChorusVioletSoft,
                                border = BorderStroke(1.3.dp, ChorusViolet)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Filled.MusicNote, contentDescription = null, tint = ChorusVioletOnSoft, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = stringResource(R.string.croak_chorus_badge),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = ChorusVioletOnSoft
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(38.dp))
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = stringResource(R.string.croak_chorus_title),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val currentRound = displayRounds + 1
                            val liveTempo = CroakChorusEngine.tempoMultiplierForRound(currentRound)
                            val roundLabel = if (currentRound >= 2 && liveTempo >= 1.1f) {
                                "Round $currentRound • ${String.format(Locale.US, "%.1f", liveTempo)}×"
                            } else {
                                "Round $currentRound"
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = ChorusVioletSoft,
                                border = BorderStroke(1.4.dp, ChorusViolet),
                                modifier = Modifier.testTag("croak_chorus_round_chip")
                            ) {
                                Text(
                                    text = roundLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = ChorusVioletOnSoft,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }

                            if (retriesLeft > 0 && phase != CroakChorusPhase.FINISHED) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = SproutEmerald.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, SproutEmerald.copy(alpha = 0.6f))
                                ) {
                                    Text(
                                        text = "1 Retry",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = SproutEmerald,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.weight(1f))

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFFFFF5D6),
                                border = BorderStroke(1.4.dp, FrogGold),
                                modifier = Modifier.testTag("croak_chorus_score_chip")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Filled.Star, contentDescription = null, tint = SunnyAmberOnSoft, modifier = Modifier.size(16.dp))
                                    Text("+$displayStars ★", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold, color = SunnyAmberOnSoft)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Twilight Firefly Pond Stage harmonized with active biome (#31)
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = Color(0xFF152546),
                            border = BorderStroke(2.5.dp, Color(activeBiome.accentHex).copy(alpha = 0.72f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("croak_chorus_stage")
                        ) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                Canvas(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .clip(RoundedCornerShape(24.dp))
                                ) {
                                    drawTwilightChorusBackdrop(
                                        fireflyPhase = if (reducedMotion) 0f else fireflyPhase,
                                        biome = activeBiome,
                                        celebrationBurst = celebrationBurst,
                                        reedPath = reedPath
                                    )
                                }

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    val statusText = when {
                                        showingRetryMessage -> stringResource(R.string.croak_chorus_second_chance)
                                        phase == CroakChorusPhase.READY -> stringResource(R.string.croak_chorus_free_play)
                                        phase == CroakChorusPhase.WATCHING -> stringResource(R.string.croak_chorus_watch_listen)
                                        phase == CroakChorusPhase.PLAYER_TURN ->
                                            "${stringResource(R.string.croak_chorus_your_turn)} ($currentInputIndex/${sequence.size})"
                                        phase == CroakChorusPhase.ROUND_CLEAR -> stringResource(R.string.croak_chorus_round_clear)
                                        else -> {
                                            val longest = if (displayRounds == 0) 0 else CroakChorusEngine.INITIAL_SEQUENCE_LENGTH + displayRounds - 1
                                            stringResource(R.string.croak_chorus_cleared_summary, displayRounds, longest)
                                        }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = Color(0xFF0B142C).copy(alpha = 0.80f),
                                        border = BorderStroke(
                                            1.3.dp,
                                            when {
                                                showingRetryMessage -> SunnyAmber
                                                phase == CroakChorusPhase.PLAYER_TURN -> FrogGold
                                                phase == CroakChorusPhase.ROUND_CLEAR -> Color(0xFF7CF7B5)
                                                else -> Color(0xFFB39DFF)
                                            }
                                        )
                                    ) {
                                        Text(
                                            text = statusText,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }

                                    if (sequence.isNotEmpty() && phase != CroakChorusPhase.READY && phase != CroakChorusPhase.FINISHED) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            sequence.forEachIndexed { idx, _ ->
                                                val done = phase == CroakChorusPhase.ROUND_CLEAR ||
                                                    (phase == CroakChorusPhase.PLAYER_TURN && idx < currentInputIndex)
                                                val isCurrent = phase == CroakChorusPhase.PLAYER_TURN && idx == currentInputIndex
                                                Box(
                                                    modifier = Modifier
                                                        .size(if (isCurrent) 10.dp else 8.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            when {
                                                                done -> FrogGold
                                                                isCurrent -> Color(0xFFA7F3D0)
                                                                else -> Color.White.copy(alpha = 0.28f)
                                                            }
                                                        )
                                                )
                                            }
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        ChorusFrogPadTile(
                                            pad = ChorusFrogPad.EMERALD_TREE,
                                            isLit = litPadIndex == 0,
                                            isWrong = wrongPadIndex == 0,
                                            enabled = phase == CroakChorusPhase.PLAYER_TURN || phase == CroakChorusPhase.READY,
                                            shapePath = shapePath,
                                            onTap = { handlePadTap(0) },
                                            modifier = Modifier.weight(1f)
                                        )
                                        ChorusFrogPadTile(
                                            pad = ChorusFrogPad.SUNNY_TOAD,
                                            isLit = litPadIndex == 1,
                                            isWrong = wrongPadIndex == 1,
                                            enabled = phase == CroakChorusPhase.PLAYER_TURN || phase == CroakChorusPhase.READY,
                                            shapePath = shapePath,
                                            onTap = { handlePadTap(1) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        ChorusFrogPadTile(
                                            pad = ChorusFrogPad.SKY_GLASS,
                                            isLit = litPadIndex == 2,
                                            isWrong = wrongPadIndex == 2,
                                            enabled = phase == CroakChorusPhase.PLAYER_TURN || phase == CroakChorusPhase.READY,
                                            shapePath = shapePath,
                                            onTap = { handlePadTap(2) },
                                            modifier = Modifier.weight(1f)
                                        )
                                        ChorusFrogPadTile(
                                            pad = ChorusFrogPad.BERRY_DART,
                                            isLit = litPadIndex == 3,
                                            isWrong = wrongPadIndex == 3,
                                            enabled = phase == CroakChorusPhase.PLAYER_TURN || phase == CroakChorusPhase.READY,
                                            shapePath = shapePath,
                                            onTap = { handlePadTap(3) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }

                                    // Optional once-per-round Replay Melody button (#17)
                                    if (phase == CroakChorusPhase.PLAYER_TURN && !replaysUsedThisRound) {
                                        OutlinedButton(
                                            onClick = {
                                                replaysUsedThisRound = true
                                                haptics.tap()
                                                playbackTrigger += 1
                                                phase = CroakChorusPhase.WATCHING
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.65f)),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("croak_chorus_replay_button")
                                        ) {
                                            Icon(Icons.Filled.Replay, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(stringResource(R.string.croak_chorus_replay), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }

                        AnimatedVisibility(
                            visible = phase == CroakChorusPhase.FINISHED,
                            enter = fadeIn(tween(240)) + scaleIn(spring(dampingRatio = 0.72f))
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = if (displayStars > 0) Color(0xFFFFF5D6) else Color(0xFFFFECE9),
                                    border = BorderStroke(2.dp, if (displayStars > 0) FrogGold else GentleCoral),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("croak_chorus_result_card")
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        if (encounter.isNewHighScore) {
                                            NewHighScoreBadge(modifier = Modifier.testTag("croak_chorus_new_high_badge"))
                                        }
                                        Text(
                                            text = if (displayStars > 0) stringResource(R.string.croak_chorus_finished_great)
                                            else stringResource(R.string.croak_chorus_finished_try),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (displayStars > 0) SunnyAmberOnSoft else GentleCoralOnSoft,
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = "$displayRounds ${if (displayRounds == 1) "round" else "rounds"} cleared  •  +$displayStars Gold Stars!",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = InkCharcoal,
                                            textAlign = TextAlign.Center
                                        )
                                        MiniGameMedalBanner(
                                            score = displayStars,
                                            previousBest = encounter.bestScore,
                                            isNewHighScore = encounter.isNewHighScore,
                                            unitSuffix = "★",
                                            bronze = 8,
                                            silver = 15,
                                            gold = 24,
                                            crown = 36
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        when (phase) {
                            CroakChorusPhase.READY -> {
                                Button(
                                    onClick = {
                                        sequence = CroakChorusEngine.createInitialSequence()
                                        currentInputIndex = 0
                                        roundsCleared = 0
                                        liveStars = 0
                                        totalCorrectNotes = 0
                                        retriesLeft = 1
                                        showingRetryMessage = false
                                        replaysUsedThisRound = false
                                        wrongPadIndex = null
                                        playbackTrigger += 1
                                        haptics.tap()
                                        phase = CroakChorusPhase.WATCHING
                                    },
                                    shape = RoundedCornerShape(20.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = ChorusViolet),
                                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 54.dp)
                                        .testTag("croak_chorus_start_button")
                                ) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(stringResource(R.string.croak_chorus_start_cta), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                }
                            }
                            CroakChorusPhase.WATCHING,
                            CroakChorusPhase.PLAYER_TURN,
                            CroakChorusPhase.ROUND_CLEAR -> {
                                Text(
                                    text = if (phase == CroakChorusPhase.PLAYER_TURN) {
                                        "Tap in order! Next bonus: +${CroakChorusEngine.starsForRoundCleared(roundsCleared + 1)} ★"
                                    } else {
                                        stringResource(R.string.croak_chorus_watch_closely)
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = ChorusViolet,
                                    textAlign = TextAlign.Center
                                )
                            }
                            CroakChorusPhase.FINISHED -> {
                                Button(
                                    onClick = {
                                        haptics.tap()
                                        onContinue()
                                    },
                                    shape = RoundedCornerShape(20.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = SproutEmerald),
                                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 54.dp)
                                        .testTag("croak_chorus_continue_button")
                                ) {
                                    Text(stringResource(R.string.croak_chorus_continue), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChorusFrogPadTile(
    pad: ChorusFrogPad,
    isLit: Boolean,
    isWrong: Boolean,
    enabled: Boolean,
    shapePath: Path,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (isLit) 1.07f else 1f,
        animationSpec = spring(dampingRatio = 0.55f),
        label = "chorus_pad_scale_${pad.padIndex}"
    )
    val baseColor = Color(pad.baseColorHex)
    val glowColor = Color(pad.glowColorHex)
    val bellyColor = Color(pad.bellyColorHex)
    val shapeGlyph = when (pad) {
        ChorusFrogPad.EMERALD_TREE -> "●"
        ChorusFrogPad.SUNNY_TOAD -> "▲"
        ChorusFrogPad.SKY_GLASS -> "◆"
        ChorusFrogPad.BERRY_DART -> "■"
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = when {
            isWrong -> GentleCoral
            isLit -> glowColor
            else -> baseColor.copy(alpha = 0.36f)
        },
        border = BorderStroke(
            width = if (isLit || isWrong) 3.dp else 1.8.dp,
            color = if (isLit || isWrong) Color.White else glowColor.copy(alpha = 0.72f)
        ),
        modifier = modifier
            .scale(scale)
            .heightIn(min = 104.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClickLabel = "${pad.frogName} frog (${pad.noteLabel})",
                onClick = onTap
            )
            .testTag("croak_chorus_pad_${pad.padIndex}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Canvas(modifier = Modifier.size(64.dp)) {
                drawDistinctChorusFrog(
                    pad = pad,
                    baseColor = baseColor,
                    glowColor = glowColor,
                    bellyColor = bellyColor,
                    isSinging = isLit,
                    isWrong = isWrong,
                    shapePath = shapePath
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "$shapeGlyph ${pad.frogName}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isLit) InkCharcoal else Color.White
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isLit) InkCharcoal.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.18f)
                ) {
                    Text(
                        text = pad.noteLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isLit) InkCharcoal else Color.White,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawTwilightChorusBackdrop(
    fireflyPhase: Float,
    biome: PondBiome,
    celebrationBurst: Boolean,
    reedPath: Path
) {
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(biome.topBgHex).copy(alpha = 0.85f),
                Color(biome.midBgHex),
                Color(biome.bottomBgHex)
            )
        )
    )
    drawRect(Color(0xFF0A0D24).copy(alpha = 0.36f))

    val moonC = Offset(size.width * 0.88f, size.height * 0.11f)
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFFFFF5B8).copy(alpha = 0.32f), Color.Transparent), moonC, 28.dp.toPx()),
        radius = 28.dp.toPx(),
        center = moonC
    )
    drawCircle(Color(0xFFFFF6C7), 10.dp.toPx(), moonC)

    val reedCol = Color(0xFF071B2A).copy(alpha = 0.55f)
    val sway = sin(fireflyPhase * 0.7f) * 3.dp.toPx()
    listOf(0.03f, 0.06f, 0.94f, 0.97f).forEachIndexed { i, xFrac ->
        val bx = size.width * xFrac
        val topY = size.height * (0.28f + (i % 2) * 0.16f)
        reedPath.reset()
        reedPath.moveTo(bx, size.height)
        reedPath.quadraticTo(bx + sway * 0.4f, (size.height + topY) * 0.5f, bx + sway, topY)
        drawPath(reedPath, reedCol, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
    }

    val anchors = listOf(
        Offset(0.12f, 0.22f), Offset(0.88f, 0.20f),
        Offset(0.20f, 0.80f), Offset(0.84f, 0.78f),
        Offset(0.50f, 0.52f), Offset(0.08f, 0.54f)
    )
    anchors.forEachIndexed { i, frac ->
        val driftX = cos(fireflyPhase + i * 1.3f) * 8.dp.toPx()
        val driftY = sin(fireflyPhase * 1.2f + i * 0.9f) * 6.dp.toPx()
        val pulse = 0.45f + 0.55f * ((sin(fireflyPhase * 2f + i * 1.7f) + 1f) * 0.5f)
        val pos = Offset(frac.x * size.width + driftX, frac.y * size.height + driftY)
        drawCircle(Color(biome.accentHex).copy(alpha = 0.35f * pulse), 10.dp.toPx(), pos)
        drawCircle(Color(0xFFFFF8C4).copy(alpha = 0.95f * pulse), 2.6.dp.toPx(), pos)
    }

    // Multi-note celebration burst on round clear (#17)
    if (celebrationBurst) {
        for (n in 0 until 8) {
            val ang = n * (PI / 4.0) + fireflyPhase * 0.5
            val dist = size.minDimension * 0.34f
            val nc = Offset(
                size.width * 0.5f + (cos(ang) * dist).toFloat(),
                size.height * 0.5f + (sin(ang) * dist * 0.8f).toFloat()
            )
            drawFourPointSparkle(nc, 6.dp.toPx(), if (n % 2 == 0) FrogGold else Color(0xFF7CF7B5))
        }
    }
}

/**
 * Distinct amphibian silhouette per ChorusFrogPad (#16):
 * - EMERALD_TREE: sleek oval tree frog with suction-cup side toes
 * - SUNNY_TOAD: wide chunky toad with wart bumps & rounded brow
 * - SKY_GLASS: luminous crystal-round glass frog with inner translucent heart glow
 * - BERRY_DART: diamond-pointed sleek poison dart frog with bold chevron marks
 */
private fun DrawScope.drawDistinctChorusFrog(
    pad: ChorusFrogPad,
    baseColor: Color,
    glowColor: Color,
    bellyColor: Color,
    isSinging: Boolean,
    isWrong: Boolean,
    shapePath: Path
) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.56f
    val r = size.minDimension * 0.32f

    if (isSinging) {
        drawCircle(Color.White.copy(alpha = 0.55f), r * 1.54f, Offset(cx, cy - r * 0.05f), style = Stroke(width = 2.2.dp.toPx()))
        drawCircle(Color.White.copy(alpha = 0.28f), r * 1.84f, Offset(cx, cy - r * 0.05f), style = Stroke(width = 1.4.dp.toPx()))
    }

    drawOval(
        brush = Brush.horizontalGradient(
            if (isSinging) listOf(Color(0xFF39D98A), Color(0xFF7CF7B5), Color(0xFF39D98A))
            else listOf(Color(0xFF176B45), Color(0xFF289662), Color(0xFF176B45)),
            cx - r * 1.38f,
            cx + r * 1.38f
        ),
        topLeft = Offset(cx - r * 1.38f, cy + r * 0.28f),
        size = Size(r * 2.76f, r * 0.92f)
    )

    when (pad) {
        ChorusFrogPad.EMERALD_TREE -> {
            // Sleek tree frog with cute round toe pads
            drawCircle(baseColor, r * 0.22f, Offset(cx - r * 0.98f, cy + r * 0.32f))
            drawCircle(baseColor, r * 0.22f, Offset(cx + r * 0.98f, cy + r * 0.32f))
            drawOval(Brush.radialGradient(listOf(glowColor, baseColor), Offset(cx - r * 0.2f, cy - r * 0.3f), r * 1.3f), Offset(cx - r * 0.85f, cy - r * 0.68f), Size(r * 1.70f, r * 1.45f))
        }
        ChorusFrogPad.SUNNY_TOAD -> {
            // Chunky broad toad silhouette with brow ridge
            drawOval(Brush.radialGradient(listOf(glowColor, baseColor), Offset(cx, cy - r * 0.1f), r * 1.45f), Offset(cx - r * 1.12f, cy - r * 0.56f), Size(r * 2.24f, r * 1.38f))
            drawCircle(baseColor.copy(alpha = 0.8f), r * 0.14f, Offset(cx - r * 0.72f, cy - r * 0.18f))
            drawCircle(baseColor.copy(alpha = 0.8f), r * 0.16f, Offset(cx + r * 0.68f, cy - r * 0.12f))
        }
        ChorusFrogPad.SKY_GLASS -> {
            // Translucent diamond-soft glass frog with inner glowing core
            drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.92f), glowColor.copy(alpha = 0.75f), baseColor), Offset(cx, cy - r * 0.08f), r * 1.15f), r * 0.92f, Offset(cx, cy - r * 0.04f))
            drawCircle(Color.White.copy(alpha = 0.65f), r * 0.26f, Offset(cx, cy + r * 0.12f))
        }
        ChorusFrogPad.BERRY_DART -> {
            // Sleek angular poison dart frog silhouette
            shapePath.reset()
            shapePath.moveTo(cx, cy - r * 0.82f)
            shapePath.lineTo(cx + r * 0.98f, cy - r * 0.02f)
            shapePath.lineTo(cx + r * 0.70f, cy + r * 0.72f)
            shapePath.lineTo(cx - r * 0.70f, cy + r * 0.72f)
            shapePath.lineTo(cx - r * 0.98f, cy - r * 0.02f)
            shapePath.close()
            drawPath(shapePath, Brush.verticalGradient(listOf(glowColor, baseColor), cy - r, cy + r))
            drawCircle(FrogGold.copy(alpha = 0.85f), r * 0.16f, Offset(cx - r * 0.42f, cy - r * 0.24f))
            drawCircle(FrogGold.copy(alpha = 0.85f), r * 0.16f, Offset(cx + r * 0.42f, cy - r * 0.24f))
        }
    }

    val sacRadius = if (isSinging) r * 0.56f else r * 0.34f
    drawCircle(
        brush = Brush.radialGradient(if (isSinging) listOf(Color.White, glowColor, bellyColor) else listOf(Color.White.copy(alpha = 0.7f), bellyColor), Offset(cx - sacRadius * 0.25f, cy + r * 0.20f), sacRadius * 1.25f),
        radius = sacRadius,
        center = Offset(cx, cy + r * 0.26f)
    )

    val eyeY = cy - r * 0.56f
    val eyeDx = r * 0.46f
    drawCircle(baseColor, r * 0.34f, Offset(cx - eyeDx, eyeY))
    drawCircle(baseColor, r * 0.34f, Offset(cx + eyeDx, eyeY))
    drawCircle(Color.White, r * 0.24f, Offset(cx - eyeDx, eyeY))
    drawCircle(Color.White, r * 0.24f, Offset(cx + eyeDx, eyeY))
    if (isWrong) {
        listOf(-1f, 1f).forEach { dir ->
            val ex = cx + dir * eyeDx
            drawLine(InkCharcoal, Offset(ex - r * 0.11f, eyeY - r * 0.10f), Offset(ex + r * 0.11f, eyeY + r * 0.10f), 1.8.dp.toPx(), StrokeCap.Round)
            drawLine(InkCharcoal, Offset(ex + r * 0.11f, eyeY - r * 0.10f), Offset(ex - r * 0.11f, eyeY + r * 0.10f), 1.8.dp.toPx(), StrokeCap.Round)
        }
    } else {
        drawCircle(InkCharcoal, r * 0.13f, Offset(cx - eyeDx, eyeY))
        drawCircle(InkCharcoal, r * 0.13f, Offset(cx + eyeDx, eyeY))
        drawCircle(Color.White, r * 0.05f, Offset(cx - eyeDx - r * 0.05f, eyeY - r * 0.05f))
        drawCircle(Color.White, r * 0.05f, Offset(cx + eyeDx - r * 0.05f, eyeY - r * 0.05f))
    }

    if (isSinging) {
        drawCircle(Color(0xFF5A1A2E), r * 0.21f, Offset(cx, cy - r * 0.08f))
        drawCircle(Color(0xFFFF7A9B), r * 0.10f, Offset(cx, cy - r * 0.01f))
        // Floating pair of musical notes (♪ ♫) while singing (#17)
        listOf(1.08f to -0.85f, -1.16f to -0.62f).forEach { (ox, oy) ->
            val noteBase = Offset(cx + r * ox, cy + r * oy)
            drawCircle(Color.White, r * 0.13f, noteBase)
            drawLine(Color.White, Offset(noteBase.x + r * 0.10f, noteBase.y), Offset(noteBase.x + r * 0.10f, noteBase.y - r * 0.50f), 1.8.dp.toPx(), StrokeCap.Round)
        }
    } else {
        drawArc(InkCharcoal, 20f, 140f, false, Offset(cx - r * 0.36f, cy - r * 0.26f), Size(r * 0.72f, r * 0.32f), style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
    }
}
