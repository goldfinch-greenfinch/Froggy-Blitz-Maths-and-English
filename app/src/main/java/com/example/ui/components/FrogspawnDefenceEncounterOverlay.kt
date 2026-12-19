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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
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
 * Protect the cluster of Pearl (2 Gold), Emerald (4 Gold), and Golden (6 Gold) frogspawn
 * in the middle of the pond by tapping incoming predators to splash them away before time runs out!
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

                    val step = FrogspawnDefenceEngine.stepSimulation(predators, eggs, dt)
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
    val displayByType = if (encounter.isFinished) {
        encounter.survivingByType
    } else {
        FrogspawnType.entries.associateWith { t -> eggs.count { it.isAlive && it.type == t } }.filterValues { it > 0 }
    }

    val isUrgent = phase == FrogspawnPhase.PLAYING && remainingSec <= 3.5f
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
                        val arenaW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
                        val arenaH = constraints.maxHeight.toFloat().coerceAtLeast(1f)

                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawTopDownPondBackdrop(
                                waterPhase = waterPhase,
                                isCelebration = phase == FrogspawnPhase.FINISHED && liveSurvivingEggs > 0
                            )

                            // Frogspawn eggs clustered in the middle of the pond
                            for (egg in eggs) {
                                if (!egg.isAlive) continue
                                val bob = sin(waterPhase + egg.id * 1.1f) * 2.dp.toPx()
                                val center = Offset(egg.x * size.width, egg.y * size.height + bob)
                                drawFrogspawnEgg(
                                    center = center,
                                    egg = egg,
                                    minDim = size.minDimension,
                                    waterPhase = waterPhase
                                )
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
                                    radius = (10f + p * (if (ring.isHit) 30f else 20f)).dp.toPx(),
                                    center = Offset(cx, cy),
                                    style = Stroke(width = (if (ring.isHit) 2.8f else 1.8f).dp.toPx())
                                )
                                if (ring.isHit) {
                                    for (d in 0 until 6) {
                                        val ang = d * (PI / 3.0) + p * 0.5
                                        val dist = (10f + p * 26f).dp.toPx()
                                        drawCircle(
                                            color = Color.White.copy(alpha = alpha),
                                            radius = 2.6.dp.toPx(),
                                            center = Offset(
                                                cx + (cos(ang) * dist).toFloat(),
                                                cy + (sin(ang) * dist).toFloat()
                                            )
                                        )
                                    }
                                }
                            }
                        }

                        // Tiny crisp gold-value badges on each living frogspawn egg so players see which are worth 2, 4, or 6 Gold
                        eggs.forEach { egg ->
                            if (!egg.isAlive) return@forEach
                            val badgeColor = when (egg.type) {
                                FrogspawnType.GOLDEN -> Color(0xFF6B3D00)
                                FrogspawnType.EMERALD -> Color(0xFF064E3B)
                                FrogspawnType.PEARL -> Color(0xFF1F3B36)
                            }
                            Text(
                                text = "${egg.type.goldValue}",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                fontWeight = FontWeight.ExtraBold,
                                color = badgeColor,
                                modifier = Modifier.offset {
                                    IntOffset(
                                        x = (egg.x * arenaW - 9f).roundToInt(),
                                        y = (egg.y * arenaH - 12f).roundToInt()
                                    )
                                }
                            )
                        }

                        // Live safe-eggs badge in top-left corner of the pond
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF06251F).copy(alpha = 0.72f),
                            border = BorderStroke(1.dp, Color(0xFF7BE8E0).copy(alpha = 0.55f)),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(10.dp)
                        ) {
                            Text(
                                text = "$displaySurviving/$displayTotalEggs Safe",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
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
                Color(0xFF1E8B8A),
                Color(0xFF106469),
                Color(0xFF083942)
            ),
            center = pondCenter,
            radius = size.maxDimension * 0.72f
        )
    )

    // Subtle concentric pond ripples radiating from the frogspawn sanctuary
    for (ring in 0 until 3) {
        val expand = ((waterPhase / (2f * PI.toFloat()) + ring * 0.33f) % 1f)
        val radius = size.minDimension * (0.14f + expand * 0.36f)
        drawCircle(
            color = Color(0xFF8CF2EB).copy(alpha = (1f - expand) * 0.22f),
            radius = radius,
            center = pondCenter,
            style = Stroke(width = 1.6.dp.toPx())
        )
    }

    // Soft sanctuary glow behind central frogspawn nest
    drawCircle(
        color = if (isCelebration) FrogGold.copy(alpha = 0.28f) else Color(0xFF7BE8E0).copy(alpha = 0.16f),
        radius = size.minDimension * 0.20f,
        center = pondCenter
    )

    // Decorative corner lily pads framing the pond rim
    val padCenters = listOf(
        Offset(size.width * 0.08f, size.height * 0.14f),
        Offset(size.width * 0.92f, size.height * 0.16f),
        Offset(size.width * 0.10f, size.height * 0.88f),
        Offset(size.width * 0.90f, size.height * 0.86f)
    )
    padCenters.forEachIndexed { idx, p ->
        val bob = sin(waterPhase + idx * 1.5f) * 2.dp.toPx()
        drawCircle(
            color = Color(0xFF1F7A52).copy(alpha = 0.72f),
            radius = 18.dp.toPx(),
            center = Offset(p.x, p.y + bob)
        )
        drawCircle(
            color = Color(0xFF6FE3A4).copy(alpha = 0.35f),
            radius = 18.dp.toPx(),
            center = Offset(p.x, p.y + bob),
            style = Stroke(1.4.dp.toPx())
        )
    }
}

private fun DrawScope.drawFrogspawnEgg(
    center: Offset,
    egg: FrogspawnEgg,
    minDim: Float,
    waterPhase: Float
) {
    val r = (egg.type.radiusNorm * minDim).coerceIn(11.dp.toPx(), 18.dp.toPx())
    val pulse = 1f + sin(waterPhase * 2f + egg.id) * 0.04f
    val pr = r * pulse

    if (egg.type == FrogspawnType.GOLDEN) {
        drawCircle(
            color = FrogGold.copy(alpha = 0.32f),
            radius = pr * 1.38f,
            center = center
        )
    }
    // Translucent outer frogspawn jelly orb
    drawCircle(
        color = Color(egg.type.jellyColorHex).copy(alpha = 0.88f),
        radius = pr,
        center = center
    )
    drawCircle(
        color = Color(egg.type.rimColorHex),
        radius = pr,
        center = center,
        style = Stroke(width = 1.8.dp.toPx())
    )
    // Inner embryo nucleus
    drawCircle(
        color = Color(egg.type.coreColorHex).copy(alpha = 0.25f),
        radius = pr * 0.56f,
        center = center
    )
    // Glossy specular shine dot
    drawCircle(
        color = Color.White.copy(alpha = 0.82f),
        radius = pr * 0.22f,
        center = Offset(center.x - pr * 0.32f, center.y - pr * 0.34f)
    )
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
        // Water wake V-trail behind swimming predator
        val wakeAlpha = if (predator.isFleeing) 0.55f else 0.30f
        drawLine(
            color = Color(0xFFB5F8FF).copy(alpha = wakeAlpha),
            start = Offset(center.x - 12.dp.toPx(), center.y - 3.dp.toPx()),
            end = Offset(center.x - 28.dp.toPx(), center.y - 12.dp.toPx()),
            strokeWidth = 1.8.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xFFB5F8FF).copy(alpha = wakeAlpha),
            start = Offset(center.x - 12.dp.toPx(), center.y + 3.dp.toPx()),
            end = Offset(center.x - 28.dp.toPx(), center.y + 12.dp.toPx()),
            strokeWidth = 1.8.dp.toPx(),
            cap = StrokeCap.Round
        )

        when (predator.type) {
            PredatorType.POND_FISH -> {
                // Animated wagging forked tail fin
                val tailPath = Path().apply {
                    moveTo(center.x - 11.dp.toPx(), center.y)
                    lineTo(center.x - 22.dp.toPx(), center.y - 9.dp.toPx() + wiggle * 0.45f)
                    lineTo(center.x - 18.dp.toPx(), center.y + wiggle * 0.25f)
                    lineTo(center.x - 22.dp.toPx(), center.y + 9.dp.toPx() + wiggle * 0.45f)
                    close()
                }
                drawPath(tailPath, accentColor)
                // Side fins
                drawOval(
                    color = accentColor.copy(alpha = 0.9f),
                    topLeft = Offset(center.x - 4.dp.toPx(), center.y - 13.dp.toPx()),
                    size = Size(8.dp.toPx(), 7.dp.toPx())
                )
                drawOval(
                    color = accentColor.copy(alpha = 0.9f),
                    topLeft = Offset(center.x - 4.dp.toPx(), center.y + 6.dp.toPx()),
                    size = Size(8.dp.toPx(), 7.dp.toPx())
                )
                // Streamlined pike body
                drawOval(
                    color = bodyColor,
                    topLeft = Offset(center.x - 14.dp.toPx(), center.y - 8.dp.toPx()),
                    size = Size(29.dp.toPx(), 16.dp.toPx())
                )
                // Dorsal stripe
                drawLine(
                    color = Color(0xFF9AC5D4).copy(alpha = 0.65f),
                    start = Offset(center.x - 8.dp.toPx(), center.y),
                    end = Offset(center.x + 8.dp.toPx(), center.y),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
                // Bright eyes near snout
                drawCircle(Color.White, 2.8.dp.toPx(), Offset(center.x + 9.dp.toPx(), center.y - 3.6.dp.toPx()))
                drawCircle(Color.White, 2.8.dp.toPx(), Offset(center.x + 9.dp.toPx(), center.y + 3.6.dp.toPx()))
                drawCircle(InkCharcoal, 1.4.dp.toPx(), Offset(center.x + 10.dp.toPx(), center.y - 3.6.dp.toPx()))
                drawCircle(InkCharcoal, 1.4.dp.toPx(), Offset(center.x + 10.dp.toPx(), center.y + 3.6.dp.toPx()))
            }

            PredatorType.DIVING_BEETLE -> {
                // Paddling legs on both sides
                val legSwing = wiggle * 0.4f
                for (l in -1..1) {
                    val lx = center.x + l * 5.dp.toPx()
                    drawLine(
                        color = accentColor,
                        start = Offset(lx, center.y - 6.dp.toPx()),
                        end = Offset(lx - 3.dp.toPx() + legSwing, center.y - 13.dp.toPx()),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = accentColor,
                        start = Offset(lx, center.y + 6.dp.toPx()),
                        end = Offset(lx - 3.dp.toPx() - legSwing, center.y + 13.dp.toPx()),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
                // Glossy beetle shell
                drawOval(
                    color = bodyColor,
                    topLeft = Offset(center.x - 12.dp.toPx(), center.y - 9.dp.toPx()),
                    size = Size(24.dp.toPx(), 18.dp.toPx())
                )
                drawLine(
                    color = accentColor,
                    start = Offset(center.x - 10.dp.toPx(), center.y),
                    end = Offset(center.x + 6.dp.toPx(), center.y),
                    strokeWidth = 1.6.dp.toPx()
                )
                // Little pincers & bright eyes
                drawCircle(Color(0xFFFFD166), 2.2.dp.toPx(), Offset(center.x + 9.dp.toPx(), center.y - 3.5.dp.toPx()))
                drawCircle(Color(0xFFFFD166), 2.2.dp.toPx(), Offset(center.x + 9.dp.toPx(), center.y + 3.5.dp.toPx()))
            }

            PredatorType.SNAPPING_CRAYFISH -> {
                // Tail fan
                drawOval(
                    color = accentColor,
                    topLeft = Offset(center.x - 21.dp.toPx(), center.y - 6.dp.toPx() + wiggle * 0.25f),
                    size = Size(9.dp.toPx(), 12.dp.toPx())
                )
                // Segmented red body
                drawOval(
                    color = bodyColor,
                    topLeft = Offset(center.x - 14.dp.toPx(), center.y - 7.5.dp.toPx()),
                    size = Size(24.dp.toPx(), 15.dp.toPx())
                )
                // Two bold front snapping claws
                val clawWiggle = sin(predator.swimPhase * 1.4f) * 2.dp.toPx()
                drawOval(
                    color = accentColor,
                    topLeft = Offset(center.x + 7.dp.toPx(), center.y - 12.dp.toPx() - clawWiggle),
                    size = Size(10.dp.toPx(), 6.dp.toPx())
                )
                drawOval(
                    color = accentColor,
                    topLeft = Offset(center.x + 7.dp.toPx(), center.y + 6.dp.toPx() + clawWiggle),
                    size = Size(10.dp.toPx(), 6.dp.toPx())
                )
                drawCircle(Color.White, 2.4.dp.toPx(), Offset(center.x + 7.dp.toPx(), center.y - 3.dp.toPx()))
                drawCircle(Color.White, 2.4.dp.toPx(), Offset(center.x + 7.dp.toPx(), center.y + 3.dp.toPx()))
                drawCircle(InkCharcoal, 1.2.dp.toPx(), Offset(center.x + 8.dp.toPx(), center.y - 3.dp.toPx()))
                drawCircle(InkCharcoal, 1.2.dp.toPx(), Offset(center.x + 8.dp.toPx(), center.y + 3.dp.toPx()))
            }
        }
    }
}
