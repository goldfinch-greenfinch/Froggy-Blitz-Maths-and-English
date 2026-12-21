package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.gamification.FrogspawnDefenceEngine
import com.example.domain.gamification.FrogspawnDefenceResult
import com.example.domain.gamification.FrogspawnEgg
import com.example.domain.gamification.FrogspawnType
import com.example.domain.gamification.PondBiome
import com.example.domain.gamification.PondPredator
import com.example.domain.gamification.PredatorType
import com.example.domain.gamification.WorldEncounter
import com.example.ui.theme.FrogGold
import com.example.ui.theme.GentleCoral
import com.example.ui.theme.GentleCoralOnSoft
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.SkyCerulean
import com.example.ui.theme.SkyCeruleanOnSoft
import com.example.ui.theme.SkyCeruleanSoft
import com.example.ui.theme.SproutEmerald
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.SunnyAmberOnSoft
import com.example.ui.theme.SunnyAmberSoft
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

private enum class FrogspawnPhase {
    READY,
    COUNTDOWN,
    PLAYING,
    PAUSED,
    FINISHED
}

private data class PondSplashRing(
    val x: Float,
    val y: Float,
    val isHit: Boolean,
    val isDanger: Boolean = false,
    val ageSec: Float = 0f,
    val durationSec: Float = 0.45f
)

private data class DefencePopup(
    val id: Int,
    val x: Float,
    val y: Float,
    val label: String,
    val isLoss: Boolean,
    val ageSec: Float = 0f,
    val durationSec: Float = 0.65f
)

private class FrogspawnSimState {
    var eggs: List<FrogspawnEgg> = FrogspawnDefenceEngine.createInitialFrogspawn()
    var predators: List<PondPredator> = emptyList()
    var nextPredatorId: Int = 1
    var splashes: List<PondSplashRing> = emptyList()
    var popups: List<DefencePopup> = emptyList()
    var nextPopupId: Int = 1
    var spawnAccum: Float = 0.65f
    var goldFlashSec: Float = 0f
}

/**
 * Interactive Pond Frogspawn Defence encounter!
 * Features distinct predator movement (#18), golden-egg danger pulses, egg wobble & `-10g` loss flash,
 * rapid-repel streaks + floating SPLASH popups (#19), near-miss ripple pushback (#20),
 * haptics (#6), pause/auto-pause (#8), 3-2-1-GO countdown (#9), custom frog badge (#30),
 * biome backdrop (#31), medals (#32), hoisted Paths (#34), reduced recomposition (#35),
 * and responsive tablet sizing (#36).
 */
@Composable
fun FrogspawnDefenceEncounterOverlay(
    encounter: WorldEncounter.FrogspawnDefence,
    onPredatorRepelSound: () -> Unit,
    onSpawnEatenSound: () -> Unit,
    onFinish: (FrogspawnDefenceResult) -> Unit,
    onContinue: () -> Unit
) {
    val haptics = rememberFroggyHaptics()
    val soundHooks = LocalMiniGameSounds.current
    val activeBiome = LocalActivePondBiome.current
    val reducedMotion = LocalReducedMotion.current

    var phase by remember {
        mutableStateOf(if (encounter.isFinished) FrogspawnPhase.FINISHED else FrogspawnPhase.READY)
    }
    var countdownValue by remember { mutableIntStateOf(3) }
    var remainingSec by remember { mutableFloatStateOf(FrogspawnDefenceEngine.ROUND_DURATION_SECONDS) }
    var predatorsRepelled by remember { mutableIntStateOf(encounter.predatorsRepelled) }
    var repelStreak by remember { mutableIntStateOf(0) }
    var bestRepelStreak by remember { mutableIntStateOf(0) }
    var hasReportedFinish by remember { mutableStateOf(encounter.isFinished) }
    var frameTick by remember { mutableIntStateOf(0) }
    var popupTick by remember { mutableIntStateOf(0) }

    val sim = remember { FrogspawnSimState() }

    // Hoisted reusable Path objects (#34)
    val padPath = remember { Path() }
    val tailPath = remember { Path() }

    val ambient = rememberInfiniteTransition(label = "frogspawn_pond_ambient")
    val waterPhase by ambient.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(3400, easing = LinearEasing), RepeatMode.Restart),
        label = "pond_caustics"
    )

    MiniGameLifecycleAutoPause(enabled = phase == FrogspawnPhase.PLAYING) {
        phase = FrogspawnPhase.PAUSED
    }

    BackHandler(enabled = phase == FrogspawnPhase.PLAYING || phase == FrogspawnPhase.PAUSED) {
        phase = if (phase == FrogspawnPhase.PLAYING) FrogspawnPhase.PAUSED else FrogspawnPhase.PLAYING
    }

    LaunchedEffect(encounter.isFinished) {
        if (encounter.isFinished) {
            phase = FrogspawnPhase.FINISHED
            hasReportedFinish = true
        }
    }

    // 3-2-1-GO countdown (#9)
    LaunchedEffect(phase) {
        if (phase != FrogspawnPhase.COUNTDOWN) return@LaunchedEffect
        for (tick in listOf(3, 2, 1, 0)) {
            countdownValue = tick
            soundHooks.onCountdownTick(tick == 0)
            if (tick == 0) haptics.success() else haptics.tap()
            delay(if (tick == 0) 420L else 540L)
        }
        phase = FrogspawnPhase.PLAYING
    }

    LaunchedEffect(phase) {
        if (phase != FrogspawnPhase.PLAYING && phase != FrogspawnPhase.FINISHED) return@LaunchedEffect
        var lastNanos = 0L

        while (phase == FrogspawnPhase.PLAYING || (phase == FrogspawnPhase.FINISHED && (sim.predators.isNotEmpty() || sim.splashes.isNotEmpty()))) {
            withFrameNanos { frameNanos ->
                if (lastNanos == 0L) {
                    lastNanos = frameNanos
                    return@withFrameNanos
                }
                val dt = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = frameNanos

                if (sim.goldFlashSec > 0f) sim.goldFlashSec = (sim.goldFlashSec - dt).coerceAtLeast(0f)

                if (sim.splashes.isNotEmpty()) {
                    sim.splashes = sim.splashes.mapNotNull { ring ->
                        val nextAge = ring.ageSec + dt
                        if (nextAge >= ring.durationSec) null else ring.copy(ageSec = nextAge)
                    }
                }
                if (sim.popups.isNotEmpty()) {
                    sim.popups = sim.popups.mapNotNull { p ->
                        val nextAge = p.ageSec + dt
                        if (nextAge >= p.durationSec) null else p.copy(ageSec = nextAge)
                    }
                    popupTick++
                }

                if (phase == FrogspawnPhase.PLAYING) {
                    val elapsed = (FrogspawnDefenceEngine.ROUND_DURATION_SECONDS - remainingSec).coerceAtLeast(0f)
                    sim.spawnAccum += dt
                    val activeIncomingCount = sim.predators.count { !it.isFleeing }
                    val interval = FrogspawnDefenceEngine.spawnIntervalForElapsed(elapsed)
                    if (sim.spawnAccum >= interval && activeIncomingCount < FrogspawnDefenceEngine.MAX_ACTIVE_PREDATORS) {
                        sim.spawnAccum = 0f
                        val spawned = FrogspawnDefenceEngine.spawnPredator(
                            id = sim.nextPredatorId,
                            eggs = sim.eggs,
                            elapsedSec = elapsed
                        )
                        if (spawned != null) {
                            sim.nextPredatorId++
                            sim.predators = sim.predators + spawned
                        }
                    }

                    val speedMult = FrogspawnDefenceEngine.speedMultiplierForElapsed(elapsed)
                    val step = FrogspawnDefenceEngine.stepSimulation(
                        predators = sim.predators,
                        eggs = sim.eggs,
                        dtSec = dt,
                        speedMultiplier = speedMult
                    )
                    sim.predators = step.predators
                    sim.eggs = step.eggs

                    if (step.newlyEatenEggs.isNotEmpty()) {
                        repelStreak = 0
                        sim.goldFlashSec = 0.45f
                        haptics.errorBump()
                        onSpawnEatenSound()
                        step.newlyEatenEggs.forEach { eaten ->
                            sim.splashes = sim.splashes + PondSplashRing(x = eaten.x, y = eaten.y, isHit = false, isDanger = true, durationSec = 0.55f)
                            sim.popups = sim.popups + DefencePopup(
                                id = sim.nextPopupId++,
                                x = eaten.x,
                                y = eaten.y,
                                label = "-${eaten.type.goldValue}g!",
                                isLoss = true
                            )
                        }
                        popupTick++
                    }

                    val nextRemaining = (remainingSec - dt).coerceAtLeast(0f)
                    remainingSec = nextRemaining
                    if (nextRemaining <= 0f || sim.eggs.none { it.isAlive }) {
                        phase = FrogspawnPhase.FINISHED
                        sim.predators = FrogspawnDefenceEngine.makeAllPredatorsFlee(sim.predators)
                        if (!hasReportedFinish) {
                            hasReportedFinish = true
                            onFinish(FrogspawnDefenceEngine.calculateResult(sim.eggs, predatorsRepelled, bestRepelStreak))
                        }
                    }
                } else {
                    val step = FrogspawnDefenceEngine.stepSimulation(sim.predators, sim.eggs, dt)
                    sim.predators = step.predators
                }
                frameTick++
            }
        }
    }

    val liveSurvivingEggs = sim.eggs.count { it.isAlive }
    val livePotentialGold = sim.eggs.filter { it.isAlive }.sumOf { it.type.goldValue }
    val liveStreakBonus = FrogspawnDefenceEngine.streakBonusGoldFor(bestRepelStreak)
    val displaySurviving = if (encounter.isFinished) encounter.survivingEggs else liveSurvivingEggs
    val displayTotalEggs = if (encounter.isFinished) encounter.totalEggs else sim.eggs.size
    val displayGold = if (encounter.isFinished) encounter.goldEarned else (livePotentialGold + liveStreakBonus)
    val displayBest = maxOf(encounter.bestScore, displayGold)
    val isUrgent = phase == FrogspawnPhase.PLAYING && remainingSec <= 3.5f
    val elapsedForHud = (FrogspawnDefenceEngine.ROUND_DURATION_SECONDS - remainingSec).coerceAtLeast(0f)
    val liveSpeedMultiplier = FrogspawnDefenceEngine.speedMultiplierForElapsed(elapsedForHud)
    val timerFraction = (remainingSec / FrogspawnDefenceEngine.ROUND_DURATION_SECONDS).coerceIn(0f, 1f)
    val secondsDisplay = ceil(remainingSec.toDouble()).toInt().coerceAtLeast(0)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF06251F).copy(alpha = 0.80f))
            .safeDrawingPadding()
            .testTag("frogspawn_defence_encounter_overlay"),
        contentAlignment = Alignment.Center
    ) {
        MiniGameResponsiveShell(modifier = Modifier.fillMaxSize()) { arenaHeight, cardMaxWidth ->
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = cardMaxWidth)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    shape = RoundedCornerShape(32.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(3.dp, if (isUrgent || sim.goldFlashSec > 0f) GentleCoral else SkyCerulean),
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
                                color = SkyCeruleanSoft,
                                border = BorderStroke(1.3.dp, SkyCerulean)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Filled.Shield, contentDescription = null, tint = SkyCeruleanOnSoft, modifier = Modifier.size(16.dp))
                                    Text(stringResource(R.string.frogspawn_badge), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold, color = SkyCeruleanOnSoft)
                                }
                            }
                            if (phase == FrogspawnPhase.PLAYING) {
                                MiniGamePauseButton(onClick = { phase = FrogspawnPhase.PAUSED })
                            } else {
                                Spacer(modifier = Modifier.width(38.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = stringResource(R.string.frogspawn_title),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FrogspawnType.entries.forEach { type ->
                                FrogspawnLegendChip(type = type, modifier = Modifier.weight(1f))
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isUrgent) Color(0xFFFFECE9) else SunnyAmberSoft,
                                border = BorderStroke(1.4.dp, if (isUrgent) GentleCoral else SunnyAmber),
                                modifier = Modifier.testTag("frogspawn_timer_chip")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Filled.Timer, contentDescription = null, tint = if (isUrgent) GentleCoralOnSoft else SunnyAmberOnSoft, modifier = Modifier.size(16.dp))
                                    Text("${secondsDisplay}s", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold, color = if (isUrgent) GentleCoralOnSoft else SunnyAmberOnSoft)
                                }
                            }

                            LinearProgressIndicator(
                                progress = { timerFraction },
                                color = if (isUrgent) GentleCoral else SkyCerulean,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(50))
                            )

                            val goldChipShake = if (!reducedMotion && sim.goldFlashSec > 0f) sin(sim.goldFlashSec * 60f) * 6f else 0f
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (sim.goldFlashSec > 0f) Color(0xFFFFE5E2) else Color(0xFFFFF5D6),
                                border = BorderStroke(1.4.dp, if (sim.goldFlashSec > 0f) GentleCoral else FrogGold),
                                modifier = Modifier
                                    .graphicsLayer { translationX = goldChipShake }
                                    .testTag("frogspawn_gold_chip")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Filled.Star, contentDescription = null, tint = if (sim.goldFlashSec > 0f) GentleCoralOnSoft else SunnyAmberOnSoft, modifier = Modifier.size(16.dp))
                                    Text("$displayGold Gold", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold, color = if (sim.goldFlashSec > 0f) GentleCoralOnSoft else SunnyAmberOnSoft)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = Color(0xFF0A434A),
                            border = BorderStroke(2.5.dp, Color(activeBiome.accentHex).copy(alpha = 0.70f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(arenaHeight)
                                .testTag("frogspawn_defence_arena")
                        ) {
                            BoxWithConstraints(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(24.dp))
                                    .pointerInput(phase) {
                                        if (phase != FrogspawnPhase.PLAYING) return@pointerInput
                                        awaitEachGesture {
                                            val down = awaitFirstDown(requireUnconsumed = false)
                                            val w = size.width.toFloat().coerceAtLeast(1f)
                                            val h = size.height.toFloat().coerceAtLeast(1f)
                                            val tapX = (down.position.x / w).coerceIn(0f, 1f)
                                            val tapY = (down.position.y / h).coerceIn(0f, 1f)

                                            val hit = FrogspawnDefenceEngine.tryRepelPredatorAt(
                                                predators = sim.predators,
                                                tapX = tapX,
                                                tapY = tapY
                                            )
                                            if (hit != null) {
                                                sim.predators = hit.updatedPredators
                                                predatorsRepelled += 1
                                                repelStreak += 1
                                                if (repelStreak > bestRepelStreak) bestRepelStreak = repelStreak
                                                sim.splashes = sim.splashes + PondSplashRing(x = hit.repelledPredator.x, y = hit.repelledPredator.y, isHit = true)
                                                sim.popups = sim.popups + DefencePopup(
                                                    id = sim.nextPopupId++,
                                                    x = hit.repelledPredator.x,
                                                    y = hit.repelledPredator.y,
                                                    label = if (repelStreak >= 3) "SPLASH ×$repelStreak!" else "SPLASH!",
                                                    isLoss = false
                                                )
                                                popupTick++
                                                haptics.tap()
                                                onPredatorRepelSound()
                                            } else {
                                                // Gentle ripple pushback on near-miss taps (#20)
                                                sim.predators = FrogspawnDefenceEngine.nudgePredatorsFromRipple(
                                                    predators = sim.predators,
                                                    tapX = tapX,
                                                    tapY = tapY
                                                )
                                                sim.splashes = sim.splashes + PondSplashRing(x = tapX, y = tapY, isHit = false, durationSec = 0.34f)
                                                haptics.tap()
                                            }
                                            frameTick++
                                        }
                                    }
                            ) {
                                val density = LocalDensity.current
                                val arenaW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
                                val arenaH = constraints.maxHeight.toFloat().coerceAtLeast(1f)
                                val textMeasurer = rememberTextMeasurer()
                                val eggValueLabels = remember(textMeasurer) {
                                    FrogspawnType.entries.associateWith { type ->
                                        val badgeColor = when (type) {
                                            FrogspawnType.GOLDEN -> Color(0xFF5C3300)
                                            FrogspawnType.EMERALD -> Color(0xFF064E3B)
                                            FrogspawnType.PEARL -> Color(0xFF153632)
                                        }
                                        textMeasurer.measure(
                                            text = "${type.goldValue}",
                                            style = TextStyle(color = badgeColor, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                                        )
                                    }
                                }

                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val _tick = frameTick
                                    val phaseNow = if (reducedMotion) 0f else waterPhase
                                    drawTopDownPondBackdrop(
                                        waterPhase = phaseNow,
                                        biome = activeBiome,
                                        isCelebration = phase == FrogspawnPhase.FINISHED && liveSurvivingEggs > 0,
                                        padPath = padPath
                                    )

                                    val livingEggs = sim.eggs.filter { it.isAlive }
                                    for (egg in livingEggs) {
                                        val nearestPredDist = sim.predators
                                            .filter { !it.isFleeing }
                                            .minOfOrNull { hypot(it.x - egg.x, it.y - egg.y) } ?: 1f
                                        val inDanger = nearestPredDist < 0.22f
                                        val dangerWobble = if (inDanger && !reducedMotion) sin(phaseNow * 18f + egg.id) * 2.5.dp.toPx() else 0f
                                        val bob = sin(phaseNow + egg.id * 1.1f) * 2.dp.toPx()
                                        val center = Offset(egg.x * size.width + dangerWobble, egg.y * size.height + bob)

                                        // Pulsing red danger warning ring (#19)
                                        if (inDanger) {
                                            val pulse = 0.55f + 0.45f * sin(phaseNow * 12f)
                                            drawCircle(
                                                color = GentleCoral.copy(alpha = 0.72f * pulse),
                                                radius = (egg.type.radiusNorm * size.minDimension * 1.5f).coerceAtLeast(18.dp.toPx()),
                                                center = center,
                                                style = Stroke(width = 2.6.dp.toPx())
                                            )
                                        }
                                        drawFrogspawnEgg(center, egg, size.minDimension, phaseNow)
                                        eggValueLabels[egg.type]?.let { measured ->
                                            drawText(
                                                textLayoutResult = measured,
                                                topLeft = Offset(center.x - measured.size.width * 0.5f, center.y - measured.size.height * 0.5f)
                                            )
                                        }
                                    }

                                    for (predator in sim.predators) {
                                        drawPondPredator(
                                            center = Offset(predator.x * size.width, predator.y * size.height),
                                            predator = predator,
                                            tailPath = tailPath
                                        )
                                    }

                                    for (ring in sim.splashes) {
                                        val p = (ring.ageSec / ring.durationSec).coerceIn(0f, 1f)
                                        val alpha = (1f - p).coerceIn(0f, 1f)
                                        val cx = ring.x * size.width
                                        val cy = ring.y * size.height
                                        val baseColor = when {
                                            ring.isDanger -> GentleCoral
                                            ring.isHit -> Color(0xFFB8F8FF)
                                            else -> Color(0xFF7BE8E0)
                                        }
                                        drawCircle(
                                            color = baseColor.copy(alpha = alpha * 0.85f),
                                            radius = (10f + p * (if (ring.isHit) 32f else 24f)).dp.toPx(),
                                            center = Offset(cx, cy),
                                            style = Stroke(width = (if (ring.isHit) 2.8f else 2f).dp.toPx())
                                        )
                                    }
                                    if (_tick < 0) Unit
                                }

                                if (popupTick >= 0) {
                                    sim.popups.forEach { popup ->
                                        val p = (popup.ageSec / popup.durationSec).coerceIn(0f, 1f)
                                        val risePx = with(density) { (28.dp * p).toPx() }
                                        val fadeAlpha = (1f - p * p).coerceIn(0f, 1f)
                                        val halfW = with(density) { 30.dp.toPx() }
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = if (popup.isLoss) Color(0xFFFFE5E2) else Color(0xFFDDF7FF),
                                            border = BorderStroke(1.2.dp, if (popup.isLoss) GentleCoral else SkyCerulean),
                                            modifier = Modifier
                                                .offset {
                                                    IntOffset(
                                                        x = (popup.x * arenaW - halfW).roundToInt().coerceIn(8, (arenaW - halfW * 2.1f).roundToInt().coerceAtLeast(8)),
                                                        y = (popup.y * arenaH - with(density) { 18.dp.toPx() } - risePx).roundToInt().coerceAtLeast(6)
                                                    )
                                                }
                                                .graphicsLayer { alpha = fadeAlpha }
                                        ) {
                                            Text(
                                                text = popup.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (popup.isLoss) GentleCoralOnSoft else SkyCeruleanOnSoft,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color(0xFF06251F).copy(alpha = 0.72f),
                                        border = BorderStroke(1.dp, Color(0xFF7BE8E0).copy(alpha = 0.55f))
                                    ) {
                                        Text("$displaySurviving/$displayTotalEggs Safe", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, color = Color.White, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                    }
                                    if (phase == FrogspawnPhase.PLAYING && liveSpeedMultiplier >= 1.15f) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (liveSpeedMultiplier >= 1.60f) GentleCoral.copy(alpha = 0.90f) else Color(0xFF06251F).copy(alpha = 0.76f),
                                            border = BorderStroke(1.dp, SunnyAmber),
                                            modifier = Modifier.testTag("frogspawn_speed_badge")
                                        ) {
                                            Row(modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Filled.Bolt, contentDescription = null, tint = FrogGold, modifier = Modifier.size(12.dp))
                                                Text("${String.format(Locale.US, "%.1f", liveSpeedMultiplier)}×", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                            }
                                        }
                                    }
                                }

                                if (displayBest > 0) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color(0xFF06251F).copy(alpha = 0.72f),
                                        border = BorderStroke(1.dp, FrogGold.copy(alpha = 0.65f)),
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(10.dp)
                                    ) {
                                        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = FrogGold, modifier = Modifier.size(13.dp))
                                            Text(stringResource(R.string.mini_game_best_label, "$displayBest Gold"), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                        }
                                    }
                                }

                                if (phase == FrogspawnPhase.READY) {
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = Color(0xFF0A2A27).copy(alpha = 0.84f),
                                        border = BorderStroke(1.5.dp, Color(0xFF7BE8E0)),
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .padding(horizontal = 14.dp, vertical = 12.dp)
                                    ) {
                                        Text(stringResource(R.string.frogspawn_intro_hint), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = Color.White, textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp))
                                    }
                                }

                                if (phase == FrogspawnPhase.COUNTDOWN) {
                                    MiniGameCountdownOverlay(countdownValue = countdownValue)
                                }
                            }
                        }

                        AnimatedVisibility(
                            visible = phase == FrogspawnPhase.FINISHED,
                            enter = fadeIn(tween(240)) + scaleIn(spring(dampingRatio = 0.72f))
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = if (displayGold > 0) Color(0xFFFFF5D6) else Color(0xFFFFECE9),
                                    border = BorderStroke(2.dp, if (displayGold > 0) FrogGold else GentleCoral),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("frogspawn_result_card")
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        if (encounter.isNewHighScore) {
                                            NewHighScoreBadge(modifier = Modifier.testTag("frogspawn_new_high_badge"))
                                        }
                                        Text(
                                            text = if (displayGold > 0) stringResource(R.string.frogspawn_time_up)
                                            else stringResource(R.string.frogspawn_all_eaten),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (displayGold > 0) SunnyAmberOnSoft else GentleCoralOnSoft,
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = "$displaySurviving/$displayTotalEggs saved  •  +$displayGold Gold!",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = InkCharcoal,
                                            textAlign = TextAlign.Center
                                        )
                                        if (liveStreakBonus > 0) {
                                            Surface(shape = RoundedCornerShape(50), color = SkyCeruleanSoft, border = BorderStroke(1.dp, SkyCerulean)) {
                                                Text(
                                                    text = stringResource(R.string.frogspawn_streak_bonus, liveStreakBonus),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = SkyCeruleanOnSoft,
                                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                        MiniGameMedalBanner(
                                            score = displayGold,
                                            previousBest = encounter.bestScore,
                                            isNewHighScore = encounter.isNewHighScore,
                                            unitSuffix = "g",
                                            bronze = 15,
                                            silver = 25,
                                            gold = 36,
                                            crown = 45
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        when (phase) {
                            FrogspawnPhase.READY -> {
                                Button(
                                    onClick = {
                                        remainingSec = FrogspawnDefenceEngine.ROUND_DURATION_SECONDS
                                        sim.eggs = FrogspawnDefenceEngine.createInitialFrogspawn()
                                        sim.predators = emptyList()
                                        sim.nextPredatorId = 1
                                        sim.splashes = emptyList()
                                        sim.popups = emptyList()
                                        sim.goldFlashSec = 0f
                                        predatorsRepelled = 0
                                        repelStreak = 0
                                        bestRepelStreak = 0
                                        haptics.tap()
                                        phase = FrogspawnPhase.COUNTDOWN
                                    },
                                    shape = RoundedCornerShape(20.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = SkyCerulean),
                                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 54.dp)
                                        .testTag("frogspawn_start_button")
                                ) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(stringResource(R.string.frogspawn_start_cta), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                }
                            }
                            FrogspawnPhase.COUNTDOWN, FrogspawnPhase.PLAYING, FrogspawnPhase.PAUSED -> {
                                Text(
                                    text = stringResource(R.string.frogspawn_repelled_hint, predatorsRepelled),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = SkyCerulean,
                                    textAlign = TextAlign.Center
                                )
                            }
                            FrogspawnPhase.FINISHED -> {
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
                                        .testTag("frogspawn_continue_button")
                                ) {
                                    Text(stringResource(R.string.frogspawn_continue), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (phase == FrogspawnPhase.PAUSED) {
            MiniGamePauseOverlay(
                gameTitle = stringResource(R.string.frogspawn_title),
                onResume = { phase = FrogspawnPhase.PLAYING },
                onFinishEarly = {
                    phase = FrogspawnPhase.FINISHED
                    sim.predators = FrogspawnDefenceEngine.makeAllPredatorsFlee(sim.predators)
                    if (!hasReportedFinish) {
                        hasReportedFinish = true
                        onFinish(FrogspawnDefenceEngine.calculateResult(sim.eggs, predatorsRepelled, bestRepelStreak))
                    }
                }
            )
        }
    }
}

@Composable
private fun FrogspawnLegendChip(type: FrogspawnType, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(type.jellyColorHex).copy(alpha = 0.65f),
        border = BorderStroke(1.2.dp, Color(type.rimColorHex)),
        modifier = modifier
    ) {
        Row(modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            Canvas(modifier = Modifier.size(15.dp)) {
                val r = size.minDimension * 0.45f
                drawCircle(Color(type.jellyColorHex), r, center)
                drawCircle(Color(type.rimColorHex), r, center, style = Stroke(1.4.dp.toPx()))
                drawCircle(Color(type.coreColorHex), r * 0.40f, center)
            }
            Spacer(modifier = Modifier.width(4.dp))
            Text("${type.shortName} ${type.goldValue}g", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), fontWeight = FontWeight.ExtraBold, color = InkCharcoal, maxLines = 1)
        }
    }
}

private fun DrawScope.drawTopDownPondBackdrop(
    waterPhase: Float,
    biome: PondBiome,
    isCelebration: Boolean,
    padPath: Path
) {
    val pondCenter = Offset(size.width * 0.5f, size.height * 0.5f)
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color(biome.midBgHex), Color(biome.bottomBgHex)),
            center = pondCenter,
            radius = size.maxDimension * 0.72f
        )
    )
    for (ring in 0 until 3) {
        val expand = ((waterPhase / (2f * PI.toFloat()) + ring * 0.33f) % 1f)
        drawCircle(
            color = Color(biome.accentHex).copy(alpha = (1f - expand) * 0.24f),
            radius = size.minDimension * (0.14f + expand * 0.36f),
            center = pondCenter,
            style = Stroke(width = 1.6.dp.toPx())
        )
    }
    if (isCelebration) {
        drawCircle(FrogGold.copy(alpha = 0.22f), size.minDimension * 0.28f, pondCenter)
    }

    val padSpecs = listOf(
        Triple(Offset(size.width * 0.09f, size.height * 0.15f), 25f, true),
        Triple(Offset(size.width * 0.91f, size.height * 0.16f), 145f, false),
        Triple(Offset(size.width * 0.10f, size.height * 0.87f), 315f, false),
        Triple(Offset(size.width * 0.90f, size.height * 0.85f), 205f, true)
    )
    padSpecs.forEachIndexed { idx, (p, notchAngle, hasLotus) ->
        val bob = sin(waterPhase + idx * 1.5f) * 2.dp.toPx()
        val c = Offset(p.x, p.y + bob)
        val r = 20.dp.toPx()
        padPath.reset()
        padPath.moveTo(c.x, c.y)
        padPath.arcTo(rect = Rect(center = c, radius = r), startAngleDegrees = notchAngle + 18f, sweepAngleDegrees = 324f, forceMoveTo = false)
        padPath.close()
        drawPath(padPath, Brush.radialGradient(listOf(Color(0xFF3CC27A), Color(0xFF1F8755)), Offset(c.x - r * 0.2f, c.y - r * 0.2f), r * 1.3f))
        if (hasLotus) {
            drawCircle(Color(0xFFFF85B3), 5.dp.toPx(), Offset(c.x, c.y))
            drawCircle(FrogGold, 2.4.dp.toPx(), Offset(c.x, c.y))
        }
    }
}

private fun DrawScope.drawFrogspawnEgg(center: Offset, egg: FrogspawnEgg, minDim: Float, waterPhase: Float) {
    val r = (egg.type.radiusNorm * minDim).coerceIn(11.dp.toPx(), 18.dp.toPx())
    val pr = r * (1f + sin(waterPhase * 2f + egg.id) * 0.045f)
    if (egg.type == FrogspawnType.GOLDEN) {
        drawCircle(brush = Brush.radialGradient(listOf(FrogGold.copy(alpha = 0.42f), Color.Transparent), center, pr * 1.55f), radius = pr * 1.55f, center = center)
    }
    drawCircle(brush = Brush.radialGradient(listOf(Color.White.copy(alpha = 0.92f), Color(egg.type.jellyColorHex).copy(alpha = 0.90f), Color(egg.type.rimColorHex).copy(alpha = 0.78f)), Offset(center.x - pr * 0.25f, center.y - pr * 0.28f), pr * 1.22f), radius = pr, center = center)
    drawCircle(Color(egg.type.rimColorHex), pr, center, style = Stroke(width = 1.8.dp.toPx()))
    drawCircle(Color.White.copy(alpha = 0.88f), pr * 0.21f, Offset(center.x - pr * 0.34f, center.y - pr * 0.35f))
}

private fun DrawScope.drawPondPredator(center: Offset, predator: PondPredator, tailPath: Path) {
    val deg = (predator.angleRad * 180f / PI.toFloat())
    val wiggle = sin(predator.swimPhase) * 6.dp.toPx()
    val bodyColor = Color(predator.type.bodyColorHex)
    val accentColor = Color(predator.type.accentColorHex)

    rotate(degrees = deg, pivot = center) {
        val wakeAlpha = if (predator.isFleeing) 0.62f else 0.32f
        drawLine(Color(0xFFB5F8FF).copy(alpha = wakeAlpha), Offset(center.x - 12.dp.toPx(), center.y - 3.dp.toPx()), Offset(center.x - 29.dp.toPx(), center.y - 13.dp.toPx()), 2.dp.toPx(), StrokeCap.Round)
        drawLine(Color(0xFFB5F8FF).copy(alpha = wakeAlpha), Offset(center.x - 12.dp.toPx(), center.y + 3.dp.toPx()), Offset(center.x - 29.dp.toPx(), center.y + 13.dp.toPx()), 2.dp.toPx(), StrokeCap.Round)

        when (predator.type) {
            PredatorType.POND_FISH -> {
                tailPath.reset()
                tailPath.moveTo(center.x - 11.dp.toPx(), center.y)
                tailPath.lineTo(center.x - 23.dp.toPx(), center.y - 9.5.dp.toPx() + wiggle * 0.45f)
                tailPath.lineTo(center.x - 18.dp.toPx(), center.y + wiggle * 0.25f)
                tailPath.lineTo(center.x - 23.dp.toPx(), center.y + 9.5.dp.toPx() + wiggle * 0.45f)
                tailPath.close()
                drawPath(tailPath, accentColor)
                drawOval(Brush.verticalGradient(listOf(Color(0xFF7CA9BA), bodyColor, Color(0xFF284754)), center.y - 8.dp.toPx(), center.y + 8.dp.toPx()), Offset(center.x - 14.dp.toPx(), center.y - 8.5.dp.toPx()), Size(30.dp.toPx(), 17.dp.toPx()))
                drawCircle(Color.White, 2.9.dp.toPx(), Offset(center.x + 9.5.dp.toPx(), center.y - 3.6.dp.toPx()))
                drawCircle(Color.White, 2.9.dp.toPx(), Offset(center.x + 9.5.dp.toPx(), center.y + 3.6.dp.toPx()))
                drawCircle(InkCharcoal, 1.5.dp.toPx(), Offset(center.x + 10.5.dp.toPx(), center.y - 3.6.dp.toPx()))
                drawCircle(InkCharcoal, 1.5.dp.toPx(), Offset(center.x + 10.5.dp.toPx(), center.y + 3.6.dp.toPx()))
            }
            PredatorType.DIVING_BEETLE -> {
                val legSwing = wiggle * 0.42f
                for (l in -1..1) {
                    val lx = center.x + l * 5.dp.toPx()
                    drawLine(accentColor, Offset(lx, center.y - 6.dp.toPx()), Offset(lx - 3.5.dp.toPx() + legSwing, center.y - 13.5.dp.toPx()), 2.2.dp.toPx(), StrokeCap.Round)
                    drawLine(accentColor, Offset(lx, center.y + 6.dp.toPx()), Offset(lx - 3.5.dp.toPx() - legSwing, center.y + 13.5.dp.toPx()), 2.2.dp.toPx(), StrokeCap.Round)
                }
                drawOval(Brush.radialGradient(listOf(Color(0xFF4B5563), bodyColor, Color(0xFF111827)), Offset(center.x - 2.dp.toPx(), center.y - 3.dp.toPx()), 15.dp.toPx()), Offset(center.x - 12.dp.toPx(), center.y - 9.5.dp.toPx()), Size(24.dp.toPx(), 19.dp.toPx()))
                drawOval(accentColor.copy(alpha = 0.85f), Offset(center.x - 12.dp.toPx(), center.y - 9.5.dp.toPx()), Size(24.dp.toPx(), 19.dp.toPx()), style = Stroke(1.6.dp.toPx()))
                drawCircle(Color(0xFFFFD166), 2.3.dp.toPx(), Offset(center.x + 9.dp.toPx(), center.y - 3.6.dp.toPx()))
                drawCircle(Color(0xFFFFD166), 2.3.dp.toPx(), Offset(center.x + 9.dp.toPx(), center.y + 3.6.dp.toPx()))
            }
            PredatorType.SNAPPING_CRAYFISH -> {
                drawOval(accentColor, Offset(center.x - 22.dp.toPx(), center.y - 6.5.dp.toPx() + wiggle * 0.25f), Size(10.dp.toPx(), 13.dp.toPx()))
                drawOval(Brush.verticalGradient(listOf(Color(0xFFFF8F75), bodyColor, Color(0xFF991B1B)), center.y - 8.dp.toPx(), center.y + 8.dp.toPx()), Offset(center.x - 14.dp.toPx(), center.y - 8.dp.toPx()), Size(25.dp.toPx(), 16.dp.toPx()))
                val clawWiggle = sin(predator.swimPhase * 1.4f) * 2.2.dp.toPx()
                drawOval(accentColor, Offset(center.x + 7.dp.toPx(), center.y - 12.5.dp.toPx() - clawWiggle), Size(11.dp.toPx(), 6.5.dp.toPx()))
                drawOval(accentColor, Offset(center.x + 7.dp.toPx(), center.y + 6.dp.toPx() + clawWiggle), Size(11.dp.toPx(), 6.5.dp.toPx()))
                drawCircle(Color.White, 2.5.dp.toPx(), Offset(center.x + 7.5.dp.toPx(), center.y - 3.dp.toPx()))
                drawCircle(Color.White, 2.5.dp.toPx(), Offset(center.x + 7.5.dp.toPx(), center.y + 3.dp.toPx()))
            }
        }
    }
}
