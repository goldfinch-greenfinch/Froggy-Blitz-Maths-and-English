package com.example.ui.components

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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.gamification.FrogspawnDefenceEngine
import com.example.domain.gamification.FrogspawnDefenceResult
import com.example.domain.gamification.FrogspawnEgg
import com.example.domain.gamification.FrogspawnType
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
import java.util.Locale
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private enum class FrogspawnPhase {
    READY,
    PLAYING,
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

/**
 * Interactive Pond Frogspawn Defence encounter!
 * Protect the cluster of Pearl (3 Gold), Emerald (6 Gold), and Golden (10 Gold) frogspawn
 * in the middle of the pond by tapping incoming predators as they speed up before time runs out!
 */
@Composable
fun FrogspawnDefenceEncounterOverlay(
    encounter: WorldEncounter.FrogspawnDefence,
    onPredatorRepelSound: () -> Unit,
    onSpawnEatenSound: () -> Unit,
    onFinish: (FrogspawnDefenceResult) -> Unit,
    onContinue: () -> Unit
) {
    var phase by remember {
        mutableStateOf(if (encounter.isFinished) FrogspawnPhase.FINISHED else FrogspawnPhase.READY)
    }
    var remainingSec by remember { mutableFloatStateOf(FrogspawnDefenceEngine.ROUND_DURATION_SECONDS) }
    var eggs by remember { mutableStateOf(FrogspawnDefenceEngine.createInitialFrogspawn()) }
    var predators by remember { mutableStateOf<List<PondPredator>>(emptyList()) }
    var nextPredatorId by remember { mutableIntStateOf(1) }
    var predatorsRepelled by remember { mutableIntStateOf(encounter.predatorsRepelled) }
    var splashes by remember { mutableStateOf<List<PondSplashRing>>(emptyList()) }
    var hasReportedFinish by remember { mutableStateOf(encounter.isFinished) }

    val ambient = rememberInfiniteTransition(label = "frogspawn_pond_ambient")
    val waterPhase by ambient.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(3400, easing = LinearEasing), RepeatMode.Restart),
        label = "pond_caustics"
    )

    LaunchedEffect(encounter.isFinished) {
        if (encounter.isFinished) {
            phase = FrogspawnPhase.FINISHED
            hasReportedFinish = true
        }
    }

    // Frame-driven simulation loop during PLAYING (and brief scatter animation on FINISHED)
    LaunchedEffect(phase) {
        if (phase != FrogspawnPhase.PLAYING && phase != FrogspawnPhase.FINISHED) return@LaunchedEffect
        var lastNanos = 0L
        var spawnAccum = 0.65f // First predator arrives promptly after pressing start

        while (phase == FrogspawnPhase.PLAYING || (phase == FrogspawnPhase.FINISHED && (predators.isNotEmpty() || splashes.isNotEmpty()))) {
            withFrameNanos { frameNanos ->
                if (lastNanos == 0L) {
                    lastNanos = frameNanos
                    return@withFrameNanos
                }
                val dt = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = frameNanos

                if (splashes.isNotEmpty()) {
                    splashes = splashes.mapNotNull { ring ->
                        val nextAge = ring.ageSec + dt
                        if (nextAge >= ring.durationSec) null else ring.copy(ageSec = nextAge)
                    }
                }

                if (phase == FrogspawnPhase.PLAYING) {
                    val elapsed = (FrogspawnDefenceEngine.ROUND_DURATION_SECONDS - remainingSec).coerceAtLeast(0f)
                    spawnAccum += dt
                    val activeIncomingCount = predators.count { !it.isFleeing }
                    val interval = FrogspawnDefenceEngine.spawnIntervalForElapsed(elapsed)
                    if (spawnAccum >= interval && activeIncomingCount < FrogspawnDefenceEngine.MAX_ACTIVE_PREDATORS) {
                        spawnAccum = 0f
                        val spawned = FrogspawnDefenceEngine.spawnPredator(
                            id = nextPredatorId,
                            eggs = eggs,
                            elapsedSec = elapsed
                        )
                        if (spawned != null) {
                            nextPredatorId++
                            predators = predators + spawned
                        }
                    }

                    val speedMult = FrogspawnDefenceEngine.speedMultiplierForElapsed(elapsed)
                    val step = FrogspawnDefenceEngine.stepSimulation(
                        predators = predators,
                        eggs = eggs,
                        dtSec = dt,
                        speedMultiplier = speedMult
                    )
                    predators = step.predators
                    eggs = step.eggs

                    if (step.newlyEatenEggs.isNotEmpty()) {
                        onSpawnEatenSound()
                        splashes = splashes + step.newlyEatenEggs.map { eaten ->
                            PondSplashRing(x = eaten.x, y = eaten.y, isHit = false, isDanger = true, durationSec = 0.55f)
                        }
                    }

                    val nextRemaining = (remainingSec - dt).coerceAtLeast(0f)
                    remainingSec = nextRemaining
                    val allEaten = eggs.none { it.isAlive }
                    if (nextRemaining <= 0f || allEaten) {
                        phase = FrogspawnPhase.FINISHED
                        predators = FrogspawnDefenceEngine.makeAllPredatorsFlee(predators)
                        if (!hasReportedFinish) {
                            hasReportedFinish = true
                            val result = FrogspawnDefenceEngine.calculateResult(eggs, predatorsRepelled)
                            onFinish(result)
                        }
                    }
                } else {
                    // Let fleeing predators finish darting off-screen
                    val step = FrogspawnDefenceEngine.stepSimulation(predators, eggs, dt)
                    predators = step.predators
                }
            }
        }
    }

    val liveSurvivingEggs = eggs.count { it.isAlive }
    val livePotentialGold = eggs.filter { it.isAlive }.sumOf { it.type.goldValue }
    val displaySurviving = if (encounter.isFinished) encounter.survivingEggs else liveSurvivingEggs
    val displayTotalEggs = if (encounter.isFinished) encounter.totalEggs else eggs.size
    val displayGold = if (encounter.isFinished) encounter.goldEarned else livePotentialGold
    val displayBest = maxOf(encounter.bestScore, if (encounter.isFinished) displayGold else 0)
    val displayByType = if (encounter.isFinished) {
        encounter.survivingByType
    } else {
        FrogspawnType.entries.associateWith { t -> eggs.count { it.isAlive && it.type == t } }.filterValues { it > 0 }
    }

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
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 440.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(3.dp, if (isUrgent) GentleCoral else SkyCerulean),
            elevation = CardDefaults.cardElevation(defaultElevation = 14.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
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
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = null,
                            tint = SkyCeruleanOnSoft,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(R.string.frogspawn_badge),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = SkyCeruleanOnSoft
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = stringResource(R.string.frogspawn_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Frogspawn Gold Legend Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FrogspawnType.entries.forEach { type ->
                        FrogspawnLegendChip(
                            type = type,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Live Timer + Surviving Gold HUD Row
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
                            Icon(
                                imageVector = Icons.Filled.Timer,
                                contentDescription = null,
                                tint = if (isUrgent) GentleCoralOnSoft else SunnyAmberOnSoft,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${secondsDisplay}s",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isUrgent) GentleCoralOnSoft else SunnyAmberOnSoft
                            )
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

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFFFF5D6),
                        border = BorderStroke(1.4.dp, FrogGold),
                        modifier = Modifier.testTag("frogspawn_gold_chip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = SunnyAmberOnSoft,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "$displayGold Gold",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = SunnyAmberOnSoft
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Interactive Top-Down Pond Arena
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xFF0A434A),
                    border = BorderStroke(2.5.dp, Color(0xFF4AD3C5).copy(alpha = 0.70f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(276.dp)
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
                                        predators = predators,
                                        tapX = tapX,
                                        tapY = tapY
                                    )
                                    if (hit != null) {
                                        predators = hit.updatedPredators
                                        predatorsRepelled += 1
                                        splashes = splashes + PondSplashRing(
                                            x = hit.repelledPredator.x,
                                            y = hit.repelledPredator.y,
                                            isHit = true
                                        )
                                        onPredatorRepelSound()
                                    } else {
                                        splashes = splashes + PondSplashRing(
                                            x = tapX,
                                            y = tapY,
                                            isHit = false,
                                            durationSec = 0.30f
                                        )
                                    }
                                }
                            }
                    ) {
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
                                    style = TextStyle(
                                        color = badgeColor,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                )
                            }
                        }

                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawTopDownPondBackdrop(
                                waterPhase = waterPhase,
                                isCelebration = phase == FrogspawnPhase.FINISHED && liveSurvivingEggs > 0
                            )

                            // Soft translucent jelly cushion unifying the living frogspawn nest
                            val livingEggs = eggs.filter { it.isAlive }
                            if (livingEggs.isNotEmpty()) {
                                val pondCenter = Offset(size.width * 0.5f, size.height * 0.5f)
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            Color(0xFFCFFAF4).copy(alpha = 0.24f),
                                            Color(0xFF7BE8E0).copy(alpha = 0.10f),
                                            Color.Transparent
                                        ),
                                        center = pondCenter,
                                        radius = size.minDimension * 0.21f
                                    ),
                                    radius = size.minDimension * 0.21f,
                                    center = pondCenter
                                )
                            }

                            // Frogspawn eggs clustered in the middle of the pond + perfectly centered bobbing gold badges
                            for (egg in livingEggs) {
                                val bob = sin(waterPhase + egg.id * 1.1f) * 2.dp.toPx()
                                val center = Offset(egg.x * size.width, egg.y * size.height + bob)
                                drawFrogspawnEgg(
                                    center = center,
                                    egg = egg,
                                    minDim = size.minDimension,
                                    waterPhase = waterPhase
                                )
                                val measured = eggValueLabels[egg.type]
                                if (measured != null) {
                                    drawText(
                                        textLayoutResult = measured,
                                        topLeft = Offset(
                                            x = center.x - measured.size.width * 0.5f,
                                            y = center.y - measured.size.height * 0.5f
                                        )
                                    )
                                }
                            }

                            // Incoming & fleeing predators
                            for (predator in predators) {
                                drawPondPredator(
                                    center = Offset(predator.x * size.width, predator.y * size.height),
                                    predator = predator
                                )
                            }

                            // Splash ripples & startled water droplets
                            for (ring in splashes) {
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
                                    radius = (10f + p * (if (ring.isHit) 32f else 20f)).dp.toPx(),
                                    center = Offset(cx, cy),
                                    style = Stroke(width = (if (ring.isHit) 2.8f else 1.8f).dp.toPx())
                                )
                                if (ring.isHit) {
                                    drawCircle(
                                        color = Color.White.copy(alpha = alpha * 0.55f),
                                        radius = (5f + p * 18f).dp.toPx(),
                                        center = Offset(cx, cy),
                                        style = Stroke(width = 1.6.dp.toPx())
                                    )
                                    for (d in 0 until 6) {
                                        val ang = d * (PI / 3.0) + p * 0.5
                                        val dist = (10f + p * 28f).dp.toPx()
                                        drawCircle(
                                            color = Color.White.copy(alpha = alpha),
                                            radius = (2.8f * alpha + 0.8f).dp.toPx(),
                                            center = Offset(
                                                cx + (cos(ang) * dist).toFloat(),
                                                cy + (sin(ang) * dist).toFloat()
                                            )
                                        )
                                    }
                                }
                            }
                        }

                        // Live safe-eggs & speed badges in top-left corner of the pond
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
                                Text(
                                    text = "$displaySurviving/$displayTotalEggs Safe",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            if (phase == FrogspawnPhase.PLAYING && liveSpeedMultiplier >= 1.15f) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (liveSpeedMultiplier >= 1.60f) GentleCoral.copy(alpha = 0.90f) else Color(0xFF06251F).copy(alpha = 0.76f),
                                    border = BorderStroke(1.dp, if (liveSpeedMultiplier >= 1.60f) Color.White.copy(alpha = 0.85f) else SunnyAmber),
                                    modifier = Modifier.testTag("frogspawn_speed_badge")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Bolt,
                                            contentDescription = null,
                                            tint = if (liveSpeedMultiplier >= 1.60f) Color.White else FrogGold,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = "${String.format(Locale.US, "%.1f", liveSpeedMultiplier)}×",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White
                                        )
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
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.EmojiEvents,
                                        contentDescription = null,
                                        tint = FrogGold,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.mini_game_best_label, "$displayBest Gold"),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        // Ready instruction overlay banner
                        if (phase == FrogspawnPhase.READY) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = Color(0xFF0A2A27).copy(alpha = 0.84f),
                                border = BorderStroke(1.5.dp, Color(0xFF7BE8E0)),
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.frogspawn_intro_hint),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }

                // Result summary card when finished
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
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                if (encounter.isNewHighScore) {
                                    NewHighScoreBadge(modifier = Modifier.testTag("frogspawn_new_high_badge"))
                                    Spacer(modifier = Modifier.height(6.dp))
                                }
                                Text(
                                    text = if (displayGold > 0) {
                                        stringResource(R.string.frogspawn_time_up)
                                    } else {
                                        stringResource(R.string.frogspawn_all_eaten)
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (displayGold > 0) SunnyAmberOnSoft else GentleCoralOnSoft,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "$displaySurviving/$displayTotalEggs frogspawn survived  •  +$displayGold Gold!",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = InkCharcoal,
                                    textAlign = TextAlign.Center
                                )
                                if (displayBest > 0) {
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = stringResource(R.string.mini_game_best_label, "$displayBest Gold"),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = SkyCeruleanOnSoft
                                    )
                                }
                                if (displayByType.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        FrogspawnType.entries.forEach { type ->
                                            val count = displayByType[type] ?: 0
                                            if (count > 0) {
                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = Color.White.copy(alpha = 0.85f),
                                                    border = BorderStroke(1.dp, Color(type.rimColorHex))
                                                ) {
                                                    Text(
                                                        text = "${count}× ${type.shortName} (${type.goldValue})",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = InkCharcoal,
                                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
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

                Spacer(modifier = Modifier.height(14.dp))

                when (phase) {
                    FrogspawnPhase.READY -> {
                        Button(
                            onClick = {
                                remainingSec = FrogspawnDefenceEngine.ROUND_DURATION_SECONDS
                                eggs = FrogspawnDefenceEngine.createInitialFrogspawn()
                                predators = emptyList()
                                nextPredatorId = 1
                                predatorsRepelled = 0
                                splashes = emptyList()
                                phase = FrogspawnPhase.PLAYING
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
                            Text(
                                text = stringResource(R.string.frogspawn_start_cta),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }
                    FrogspawnPhase.PLAYING -> {
                        Text(
                            text = "Tap the predators before they eat the frogspawn! ($predatorsRepelled splashed)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = SkyCerulean,
                            textAlign = TextAlign.Center
                        )
                    }
                    FrogspawnPhase.FINISHED -> {
                        Button(
                            onClick = onContinue,
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SproutEmerald),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 54.dp)
                                .testTag("frogspawn_continue_button")
                        ) {
                            Text(
                                text = stringResource(R.string.frogspawn_continue),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FrogspawnLegendChip(
    type: FrogspawnType,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(type.jellyColorHex).copy(alpha = 0.65f),
        border = BorderStroke(1.2.dp, Color(type.rimColorHex)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Canvas(modifier = Modifier.size(15.dp)) {
                val r = size.minDimension * 0.45f
                drawCircle(color = Color(type.jellyColorHex), radius = r, center = center)
                drawCircle(color = Color(type.rimColorHex), radius = r, center = center, style = Stroke(1.4.dp.toPx()))
                drawCircle(color = Color(type.coreColorHex), radius = r * 0.40f, center = center)
            }
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "${type.shortName} ${type.goldValue}g",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                fontWeight = FontWeight.ExtraBold,
                color = InkCharcoal,
                maxLines = 1
            )
        }
    }
}

private fun DrawScope.drawTopDownPondBackdrop(
    waterPhase: Float,
    isCelebration: Boolean
) {
    val pondCenter = Offset(size.width * 0.5f, size.height * 0.5f)
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFF229996),
                Color(0xFF106A70),
                Color(0xFF073640)
            ),
            center = pondCenter,
            radius = size.maxDimension * 0.72f
        )
    )

    // Subtle deep underwater river pebbles for pond-floor depth
    val pebbleSpots = listOf(
        Triple(0.22f, 0.24f, 11f),
        Triple(0.76f, 0.28f, 9f),
        Triple(0.28f, 0.76f, 10f),
        Triple(0.72f, 0.74f, 12f),
        Triple(0.50f, 0.20f, 8f),
        Triple(0.54f, 0.82f, 9f)
    )
    pebbleSpots.forEach { (fx, fy, radDp) ->
        drawOval(
            color = Color(0xFF052931).copy(alpha = 0.34f),
            topLeft = Offset(size.width * fx - radDp.dp.toPx(), size.height * fy - radDp.dp.toPx() * 0.7f),
            size = Size(radDp.dp.toPx() * 2f, radDp.dp.toPx() * 1.4f)
        )
    }

    // Drifting sunlit water caustic shimmer arcs
    for (c in 0 until 4) {
        val ang = waterPhase * 0.4f + c * 1.57f
        val cx = pondCenter.x + cos(ang) * size.minDimension * 0.28f
        val cy = pondCenter.y + sin(ang) * size.minDimension * 0.22f
        drawArc(
            color = Color(0xFFA6FAF0).copy(alpha = 0.14f),
            startAngle = (c * 90f) + waterPhase * 15f,
            sweepAngle = 70f,
            useCenter = false,
            topLeft = Offset(cx - 24.dp.toPx(), cy - 16.dp.toPx()),
            size = Size(48.dp.toPx(), 32.dp.toPx()),
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
    }

    // Subtle concentric pond ripples radiating from the frogspawn sanctuary
    for (ring in 0 until 3) {
        val expand = ((waterPhase / (2f * PI.toFloat()) + ring * 0.33f) % 1f)
        val radius = size.minDimension * (0.14f + expand * 0.36f)
        drawCircle(
            color = Color(0xFF8CF2EB).copy(alpha = (1f - expand) * 0.24f),
            radius = radius,
            center = pondCenter,
            style = Stroke(width = 1.6.dp.toPx())
        )
    }

    // Soft sanctuary glow behind central frogspawn nest
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                if (isCelebration) FrogGold.copy(alpha = 0.34f) else Color(0xFF7BE8E0).copy(alpha = 0.22f),
                Color.Transparent
            ),
            center = pondCenter,
            radius = size.minDimension * 0.24f
        ),
        radius = size.minDimension * 0.24f,
        center = pondCenter
    )

    // Decorative notched corner lily pads with veins & blooming lotus blossoms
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
        // Drop shadow in pond
        drawCircle(Color(0xFF04262E).copy(alpha = 0.45f), r * 1.04f, Offset(c.x + 2.dp.toPx(), c.y + 3.dp.toPx()))
        val padPath = Path().apply {
            moveTo(c.x, c.y)
            arcTo(
                rect = Rect(center = c, radius = r),
                startAngleDegrees = notchAngle + 18f,
                sweepAngleDegrees = 324f,
                forceMoveTo = false
            )
            close()
        }
        drawPath(
            path = padPath,
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF3CC27A), Color(0xFF1F8755), Color(0xFF115838)),
                center = Offset(c.x - r * 0.2f, c.y - r * 0.2f),
                radius = r * 1.3f
            )
        )
        drawPath(padPath, Color(0xFF8FF5B8).copy(alpha = 0.45f), style = Stroke(1.3.dp.toPx()))
        // Delicate leaf veins
        for (v in 0 until 4) {
            val vRad = (notchAngle + 65f + v * 68f) * PI / 180.0
            drawLine(
                color = Color(0xFF9DF7C0).copy(alpha = 0.35f),
                start = c,
                end = Offset(c.x + (cos(vRad) * r * 0.78f).toFloat(), c.y + (sin(vRad) * r * 0.78f).toFloat()),
                strokeWidth = 1.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
        // Blooming pink lotus on two corners
        if (hasLotus) {
            val lc = Offset(c.x - r * 0.12f, c.y - r * 0.10f)
            for (pet in 0 until 6) {
                val a = pet * (PI / 3.0) + waterPhase * 0.08
                drawCircle(
                    color = if (pet % 2 == 0) Color(0xFFFF85B3) else Color(0xFFFFBBD4),
                    radius = 4.2.dp.toPx(),
                    center = Offset(lc.x + (cos(a) * 4.dp.toPx()).toFloat(), lc.y + (sin(a) * 4.dp.toPx()).toFloat())
                )
            }
            drawCircle(FrogGold, 2.8.dp.toPx(), lc)
        }
    }
}

private fun DrawScope.drawFrogspawnEgg(
    center: Offset,
    egg: FrogspawnEgg,
    minDim: Float,
    waterPhase: Float
) {
    val r = (egg.type.radiusNorm * minDim).coerceIn(11.dp.toPx(), 18.dp.toPx())
    val pulse = 1f + sin(waterPhase * 2f + egg.id) * 0.045f
    val pr = r * pulse

    if (egg.type == FrogspawnType.GOLDEN) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(FrogGold.copy(alpha = 0.42f), Color.Transparent),
                center = center,
                radius = pr * 1.55f
            ),
            radius = pr * 1.55f,
            center = center
        )
    }

    // Soft underwater drop shadow
    drawCircle(
        color = Color(0xFF05242B).copy(alpha = 0.32f),
        radius = pr * 0.96f,
        center = Offset(center.x + 1.2.dp.toPx(), center.y + 2.dp.toPx())
    )

    // Luminous 3D radial-gradient frogspawn jelly orb
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.92f),
                Color(egg.type.jellyColorHex).copy(alpha = 0.90f),
                Color(egg.type.rimColorHex).copy(alpha = 0.78f)
            ),
            center = Offset(center.x - pr * 0.25f, center.y - pr * 0.28f),
            radius = pr * 1.22f
        ),
        radius = pr,
        center = center
    )
    drawCircle(
        color = Color(egg.type.rimColorHex),
        radius = pr,
        center = center,
        style = Stroke(width = 1.8.dp.toPx())
    )

    // Translucent soft inner embryo halo (kept subtle so the centered gold number stays crisp!)
    drawCircle(
        color = Color(egg.type.coreColorHex).copy(alpha = 0.16f),
        radius = pr * 0.56f,
        center = center
    )

    // Glossy specular shine dot + tiny secondary glint
    drawCircle(
        color = Color.White.copy(alpha = 0.88f),
        radius = pr * 0.21f,
        center = Offset(center.x - pr * 0.34f, center.y - pr * 0.35f)
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.55f),
        radius = pr * 0.10f,
        center = Offset(center.x + pr * 0.32f, center.y + pr * 0.34f)
    )

    if (egg.type == FrogspawnType.GOLDEN) {
        val tw = 0.55f + 0.45f * ((sin(waterPhase * 2.5f + egg.id) + 1f) * 0.5f)
        drawFourPointSparkle(
            center = Offset(center.x + pr * 0.62f, center.y - pr * 0.62f),
            r = 4.dp.toPx() * tw,
            color = Color(0xFFFFF8C4).copy(alpha = tw)
        )
    }
}

private fun DrawScope.drawPondPredator(
    center: Offset,
    predator: PondPredator
) {
    val deg = (predator.angleRad * 180f / PI.toFloat())
    val wiggle = sin(predator.swimPhase) * 6.dp.toPx()
    val bodyColor = Color(predator.type.bodyColorHex)
    val accentColor = Color(predator.type.accentColorHex)

    rotate(degrees = deg, pivot = center) {
        // Subtle underwater shadow beneath predator
        drawOval(
            color = Color(0xFF04232B).copy(alpha = 0.35f),
            topLeft = Offset(center.x - 13.dp.toPx(), center.y - 6.dp.toPx()),
            size = Size(28.dp.toPx(), 16.dp.toPx())
        )

        // Water wake V-trail behind swimming predator
        val wakeAlpha = if (predator.isFleeing) 0.62f else 0.32f
        drawLine(
            color = Color(0xFFB5F8FF).copy(alpha = wakeAlpha),
            start = Offset(center.x - 12.dp.toPx(), center.y - 3.dp.toPx()),
            end = Offset(center.x - 29.dp.toPx(), center.y - 13.dp.toPx()),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xFFB5F8FF).copy(alpha = wakeAlpha),
            start = Offset(center.x - 12.dp.toPx(), center.y + 3.dp.toPx()),
            end = Offset(center.x - 29.dp.toPx(), center.y + 13.dp.toPx()),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )

        when (predator.type) {
            PredatorType.POND_FISH -> {
                // Animated wagging forked tail fin
                val tailPath = Path().apply {
                    moveTo(center.x - 11.dp.toPx(), center.y)
                    lineTo(center.x - 23.dp.toPx(), center.y - 9.5.dp.toPx() + wiggle * 0.45f)
                    lineTo(center.x - 18.dp.toPx(), center.y + wiggle * 0.25f)
                    lineTo(center.x - 23.dp.toPx(), center.y + 9.5.dp.toPx() + wiggle * 0.45f)
                    close()
                }
                drawPath(tailPath, accentColor)
                // Swept pectoral side fins
                drawOval(
                    color = accentColor.copy(alpha = 0.92f),
                    topLeft = Offset(center.x - 4.dp.toPx(), center.y - 13.5.dp.toPx()),
                    size = Size(9.dp.toPx(), 7.dp.toPx())
                )
                drawOval(
                    color = accentColor.copy(alpha = 0.92f),
                    topLeft = Offset(center.x - 4.dp.toPx(), center.y + 6.5.dp.toPx()),
                    size = Size(9.dp.toPx(), 7.dp.toPx())
                )
                // Streamlined 3D shaded pike body
                drawOval(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF7CA9BA), bodyColor, Color(0xFF284754)),
                        startY = center.y - 8.dp.toPx(),
                        endY = center.y + 8.dp.toPx()
                    ),
                    topLeft = Offset(center.x - 14.dp.toPx(), center.y - 8.5.dp.toPx()),
                    size = Size(30.dp.toPx(), 17.dp.toPx())
                )
                // Subtle scale stripes & gill arch
                for (stripe in -1..1) {
                    val sx = center.x + stripe * 5.dp.toPx() - 2.dp.toPx()
                    drawLine(
                        color = Color(0xFFBDE3F0).copy(alpha = 0.45f),
                        start = Offset(sx, center.y - 5.dp.toPx()),
                        end = Offset(sx - 2.dp.toPx(), center.y + 5.dp.toPx()),
                        strokeWidth = 1.4.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
                // Dorsal spine highlight
                drawLine(
                    color = Color(0xFFCFF3FF).copy(alpha = 0.72f),
                    start = Offset(center.x - 8.dp.toPx(), center.y),
                    end = Offset(center.x + 8.dp.toPx(), center.y),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
                // Bright eyes near snout
                drawCircle(Color.White, 2.9.dp.toPx(), Offset(center.x + 9.5.dp.toPx(), center.y - 3.6.dp.toPx()))
                drawCircle(Color.White, 2.9.dp.toPx(), Offset(center.x + 9.5.dp.toPx(), center.y + 3.6.dp.toPx()))
                drawCircle(InkCharcoal, 1.5.dp.toPx(), Offset(center.x + 10.5.dp.toPx(), center.y - 3.6.dp.toPx()))
                drawCircle(InkCharcoal, 1.5.dp.toPx(), Offset(center.x + 10.5.dp.toPx(), center.y + 3.6.dp.toPx()))
            }

            PredatorType.DIVING_BEETLE -> {
                // Paddling oar-legs on both sides
                val legSwing = wiggle * 0.42f
                for (l in -1..1) {
                    val lx = center.x + l * 5.dp.toPx()
                    drawLine(
                        color = accentColor,
                        start = Offset(lx, center.y - 6.dp.toPx()),
                        end = Offset(lx - 3.5.dp.toPx() + legSwing, center.y - 13.5.dp.toPx()),
                        strokeWidth = 2.2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = accentColor,
                        start = Offset(lx, center.y + 6.dp.toPx()),
                        end = Offset(lx - 3.5.dp.toPx() - legSwing, center.y + 13.5.dp.toPx()),
                        strokeWidth = 2.2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
                // Curved front antennae
                drawLine(
                    color = accentColor,
                    start = Offset(center.x + 10.dp.toPx(), center.y - 3.dp.toPx()),
                    end = Offset(center.x + 17.dp.toPx(), center.y - 8.dp.toPx()),
                    strokeWidth = 1.4.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = accentColor,
                    start = Offset(center.x + 10.dp.toPx(), center.y + 3.dp.toPx()),
                    end = Offset(center.x + 17.dp.toPx(), center.y + 8.dp.toPx()),
                    strokeWidth = 1.4.dp.toPx(),
                    cap = StrokeCap.Round
                )
                // Glossy metallic beetle shell with amber rim
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF4B5563), bodyColor, Color(0xFF111827)),
                        center = Offset(center.x - 2.dp.toPx(), center.y - 3.dp.toPx()),
                        radius = 15.dp.toPx()
                    ),
                    topLeft = Offset(center.x - 12.dp.toPx(), center.y - 9.5.dp.toPx()),
                    size = Size(24.dp.toPx(), 19.dp.toPx())
                )
                drawOval(
                    color = accentColor.copy(alpha = 0.85f),
                    topLeft = Offset(center.x - 12.dp.toPx(), center.y - 9.5.dp.toPx()),
                    size = Size(24.dp.toPx(), 19.dp.toPx()),
                    style = Stroke(1.6.dp.toPx())
                )
                // Wing-case seam + glossy specular highlight
                drawLine(
                    color = accentColor,
                    start = Offset(center.x - 10.dp.toPx(), center.y),
                    end = Offset(center.x + 6.dp.toPx(), center.y),
                    strokeWidth = 1.6.dp.toPx()
                )
                drawOval(
                    color = Color.White.copy(alpha = 0.35f),
                    topLeft = Offset(center.x - 6.dp.toPx(), center.y - 6.5.dp.toPx()),
                    size = Size(9.dp.toPx(), 3.8.dp.toPx())
                )
                // Glowing amber eyes
                drawCircle(Color(0xFFFFD166), 2.3.dp.toPx(), Offset(center.x + 9.dp.toPx(), center.y - 3.6.dp.toPx()))
                drawCircle(Color(0xFFFFD166), 2.3.dp.toPx(), Offset(center.x + 9.dp.toPx(), center.y + 3.6.dp.toPx()))
            }

            PredatorType.SNAPPING_CRAYFISH -> {
                // Sweeping rear antennae whiskers
                drawLine(
                    color = accentColor.copy(alpha = 0.75f),
                    start = Offset(center.x + 6.dp.toPx(), center.y - 4.dp.toPx()),
                    end = Offset(center.x - 8.dp.toPx(), center.y - 14.dp.toPx()),
                    strokeWidth = 1.2.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = accentColor.copy(alpha = 0.75f),
                    start = Offset(center.x + 6.dp.toPx(), center.y + 4.dp.toPx()),
                    end = Offset(center.x - 8.dp.toPx(), center.y + 14.dp.toPx()),
                    strokeWidth = 1.2.dp.toPx(),
                    cap = StrokeCap.Round
                )
                // Tail fan
                drawOval(
                    color = accentColor,
                    topLeft = Offset(center.x - 22.dp.toPx(), center.y - 6.5.dp.toPx() + wiggle * 0.25f),
                    size = Size(10.dp.toPx(), 13.dp.toPx())
                )
                // Segmented 3D coral-red shell body
                drawOval(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFFF8F75), bodyColor, Color(0xFF991B1B)),
                        startY = center.y - 8.dp.toPx(),
                        endY = center.y + 8.dp.toPx()
                    ),
                    topLeft = Offset(center.x - 14.dp.toPx(), center.y - 8.dp.toPx()),
                    size = Size(25.dp.toPx(), 16.dp.toPx())
                )
                // Shell segment ridges
                for (seg in -2..0) {
                    val sx = center.x + seg * 4.5.dp.toPx()
                    drawLine(
                        color = Color(0xFF7F1D1D).copy(alpha = 0.55f),
                        start = Offset(sx, center.y - 6.dp.toPx()),
                        end = Offset(sx, center.y + 6.dp.toPx()),
                        strokeWidth = 1.3.dp.toPx()
                    )
                }
                // Two bold front snapping claws with opening V-pincers
                val clawWiggle = sin(predator.swimPhase * 1.4f) * 2.2.dp.toPx()
                drawOval(
                    color = accentColor,
                    topLeft = Offset(center.x + 7.dp.toPx(), center.y - 12.5.dp.toPx() - clawWiggle),
                    size = Size(11.dp.toPx(), 6.5.dp.toPx())
                )
                drawOval(
                    color = accentColor,
                    topLeft = Offset(center.x + 7.dp.toPx(), center.y + 6.dp.toPx() + clawWiggle),
                    size = Size(11.dp.toPx(), 6.5.dp.toPx())
                )
                drawCircle(Color.White, 2.5.dp.toPx(), Offset(center.x + 7.5.dp.toPx(), center.y - 3.dp.toPx()))
                drawCircle(Color.White, 2.5.dp.toPx(), Offset(center.x + 7.5.dp.toPx(), center.y + 3.dp.toPx()))
                drawCircle(InkCharcoal, 1.3.dp.toPx(), Offset(center.x + 8.5.dp.toPx(), center.y - 3.dp.toPx()))
                drawCircle(InkCharcoal, 1.3.dp.toPx(), Offset(center.x + 8.5.dp.toPx(), center.y + 3.dp.toPx()))
            }
        }

        // Startled splash bubbles trailing behind fleeing predators!
        if (predator.isFleeing) {
            drawCircle(Color.White.copy(alpha = 0.85f), 2.8.dp.toPx(), Offset(center.x - 19.dp.toPx(), center.y - 6.dp.toPx()))
            drawCircle(Color(0xFFB8F8FF).copy(alpha = 0.85f), 2.1.dp.toPx(), Offset(center.x - 24.dp.toPx(), center.y + 5.dp.toPx()))
        }
    }
}
