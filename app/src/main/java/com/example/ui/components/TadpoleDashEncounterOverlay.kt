package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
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
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Waves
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.gamification.StreamObject
import com.example.domain.gamification.StreamObjectType
import com.example.domain.gamification.TadpoleDashEngine
import com.example.domain.gamification.TadpoleDashResult
import com.example.domain.gamification.WorldEncounter
import com.example.ui.theme.FrogGold
import com.example.ui.theme.GentleCoral
import com.example.ui.theme.GentleCoralOnSoft
import com.example.ui.theme.InkCharcoal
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

private enum class TadpoleDashPhase {
    READY,
    PLAYING,
    FINISHED
}

private data class TadpolePopup(
    val id: Int,
    val lane: Int,
    val label: String,
    val isBonk: Boolean,
    val ageSec: Float = 0f,
    val durationSec: Float = 0.65f
)

private data class StreamBurstEffect(
    val lane: Int,
    val isBonk: Boolean,
    val ageSec: Float = 0f,
    val durationSec: Float = 0.42f
)

private val StreamTeal = Color(0xFF009688)
private val StreamTealSoft = Color(0xFFD8F5F0)
private val StreamTealOnSoft = Color(0xFF06544D)

/**
 * Interactive 3-lane Tadpole Dash mini-game!
 * Guide a speedy tadpole down an accelerating emerald stream, tapping lanes (or Left/Centre/Right buttons)
 * to collect Dewdrop Pearls (2★), Lotus Blooms (3★), and Dragonfly Gems (6★) while dodging Mossy Logs.
 */
@Composable
fun TadpoleDashEncounterOverlay(
    encounter: WorldEncounter.TadpoleDash,
    onGemCollectedSound: (Int) -> Unit,
    onLogBonkSound: () -> Unit,
    onFinish: (TadpoleDashResult) -> Unit,
    onContinue: () -> Unit
) {
    val haptics = rememberFroggyHaptics()
    var phase by remember {
        mutableStateOf(if (encounter.isFinished) TadpoleDashPhase.FINISHED else TadpoleDashPhase.READY)
    }
    var remainingSec by remember { mutableFloatStateOf(TadpoleDashEngine.ROUND_DURATION_SECONDS) }
    var tadpoleLane by remember { mutableIntStateOf(1) }
    var objects by remember { mutableStateOf(TadpoleDashEngine.createInitialObjects()) }
    var nextObjId by remember { mutableIntStateOf(3) }
    var collectedByType by remember { mutableStateOf(encounter.collectedByType) }
    var liveStars by remember { mutableIntStateOf(encounter.starsEarned) }
    var liveGems by remember { mutableIntStateOf(encounter.gemsCollected) }
    var hazardsDodged by remember { mutableIntStateOf(encounter.hazardsDodged) }
    var hitsTaken by remember { mutableIntStateOf(0) }
    var currentCombo by remember { mutableIntStateOf(0) }
    var bestCombo by remember { mutableIntStateOf(encounter.bestCombo) }
    var invulnRemainingSec by remember { mutableFloatStateOf(0f) }
    var popups by remember { mutableStateOf<List<TadpolePopup>>(emptyList()) }
    var bursts by remember { mutableStateOf<List<StreamBurstEffect>>(emptyList()) }
    var nextPopupId by remember { mutableIntStateOf(1) }
    var hasReportedFinish by remember { mutableStateOf(encounter.isFinished) }

    val smoothTadpoleX by animateFloatAsState(
        targetValue = TadpoleDashEngine.laneCenterX(tadpoleLane),
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
        label = "tadpole_lane_x"
    )

    var flowOffset by remember { mutableFloatStateOf(0f) }

    val ambient = rememberInfiniteTransition(label = "tadpole_stream_ambient")
    val idleFlowOffset by ambient.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1150, easing = LinearEasing), RepeatMode.Restart),
        label = "stream_flow_idle"
    )
    val tailPhase by ambient.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(360, easing = LinearEasing), RepeatMode.Restart),
        label = "tadpole_tail"
    )

    LaunchedEffect(encounter.isFinished) {
        if (encounter.isFinished) {
            phase = TadpoleDashPhase.FINISHED
            hasReportedFinish = true
        }
    }

    LaunchedEffect(phase) {
        if (phase != TadpoleDashPhase.PLAYING) return@LaunchedEffect
        var lastNanos = 0L
        var spawnAccum = 0.25f

        while (phase == TadpoleDashPhase.PLAYING) {
            withFrameNanos { frameNanos ->
                if (lastNanos == 0L) {
                    lastNanos = frameNanos
                    return@withFrameNanos
                }
                val dt = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = frameNanos

                val elapsed = (TadpoleDashEngine.ROUND_DURATION_SECONDS - remainingSec).coerceAtLeast(0f)
                val liveStreamSpeed = TadpoleDashEngine.streamSpeedForElapsed(elapsed)
                flowOffset = (flowOffset + dt * liveStreamSpeed * 2.15f) % 1f
                if (invulnRemainingSec > 0f) {
                    invulnRemainingSec = (invulnRemainingSec - dt).coerceAtLeast(0f)
                }

                if (popups.isNotEmpty()) {
                    popups = popups.mapNotNull { p ->
                        val nextAge = p.ageSec + dt
                        if (nextAge >= p.durationSec) null else p.copy(ageSec = nextAge)
                    }
                }
                if (bursts.isNotEmpty()) {
                    bursts = bursts.mapNotNull { b ->
                        val nextAge = b.ageSec + dt
                        if (nextAge >= b.durationSec) null else b.copy(ageSec = nextAge)
                    }
                }

                spawnAccum += dt
                val interval = TadpoleDashEngine.spawnIntervalForElapsed(elapsed)
                var currentObjs = objects
                if (spawnAccum >= interval && currentObjs.size < TadpoleDashEngine.MAX_ACTIVE_OBJECTS) {
                    spawnAccum = 0f
                    currentObjs = currentObjs + TadpoleDashEngine.spawnStreamObject(
                        id = nextObjId++,
                        existingObjects = currentObjs
                    )
                }

                val step = TadpoleDashEngine.stepStream(
                    objects = currentObjs,
                    tadpoleLane = tadpoleLane,
                    dtSec = dt,
                    elapsedSec = elapsed,
                    isInvulnerable = invulnRemainingSec > 0f
                )
                objects = step.objects
                hazardsDodged += step.hazardsDodged

                if (step.collected.isNotEmpty()) {
                    var nextMap = collectedByType
                    for (item in step.collected) {
                        val prev = nextMap[item.type] ?: 0
                        nextMap = nextMap + (item.type to (prev + 1))
                        liveGems += 1
                        liveStars += item.type.starValue
                        currentCombo += 1
                        if (currentCombo > bestCombo) bestCombo = currentCombo
                        popups = popups + TadpolePopup(
                            id = nextPopupId++,
                            lane = item.lane,
                            label = "+${item.type.starValue} ★",
                            isBonk = false
                        )
                        bursts = bursts + StreamBurstEffect(lane = item.lane, isBonk = false)
                        onGemCollectedSound(item.type.starValue)
                        haptics.tap()
                    }
                    collectedByType = nextMap
                }

                if (step.hitHazard) {
                    hitsTaken += 1
                    currentCombo = 0
                    invulnRemainingSec = TadpoleDashEngine.INVULNERABLE_DURATION_SEC
                    popups = popups + TadpolePopup(
                        id = nextPopupId++,
                        lane = tadpoleLane,
                        label = "SPLASH!",
                        isBonk = true
                    )
                    bursts = bursts + StreamBurstEffect(lane = tadpoleLane, isBonk = true)
                    onLogBonkSound()
                    haptics.errorBump()
                }

                val nextRemaining = (remainingSec - dt).coerceAtLeast(0f)
                remainingSec = nextRemaining
                if (nextRemaining <= 0f) {
                    phase = TadpoleDashPhase.FINISHED
                    objects = emptyList()
                    if (!hasReportedFinish) {
                        hasReportedFinish = true
                        val result = TadpoleDashEngine.calculateResult(
                            collectedByType = collectedByType,
                            hazardsDodged = hazardsDodged,
                            hitsTaken = hitsTaken,
                            bestCombo = bestCombo
                        )
                        onFinish(result)
                    }
                }
            }
        }
    }

    val isUrgent = phase == TadpoleDashPhase.PLAYING && remainingSec <= 3.5f
    val elapsedForHud = (TadpoleDashEngine.ROUND_DURATION_SECONDS - remainingSec).coerceAtLeast(0f)
    val liveSpeedMultiplier = TadpoleDashEngine.speedMultiplierForElapsed(elapsedForHud)
    val activeFlowOffset = if (phase == TadpoleDashPhase.PLAYING) flowOffset else idleFlowOffset
    val liveComboBonus = TadpoleDashEngine.comboBonusStarsFor(bestCombo)
    val finishedComboBonus = TadpoleDashEngine.comboBonusStarsFor(encounter.bestCombo)
    val displayStars = if (encounter.isFinished) encounter.starsEarned else (liveStars + liveComboBonus)
    val displayGems = if (encounter.isFinished) encounter.gemsCollected else liveGems
    val displayByType = if (encounter.isFinished) encounter.collectedByType else collectedByType
    val displayComboBonus = if (encounter.isFinished) finishedComboBonus else liveComboBonus
    val displayBest = maxOf(encounter.bestScore, displayStars)
    val timerFraction = (remainingSec / TadpoleDashEngine.ROUND_DURATION_SECONDS).coerceIn(0f, 1f)
    val secondsDisplay = ceil(remainingSec.toDouble()).toInt().coerceAtLeast(0)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF042422).copy(alpha = 0.82f))
            .safeDrawingPadding()
            .testTag("tadpole_dash_encounter_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 440.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(3.dp, if (isUrgent) GentleCoral else StreamTeal),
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
                    color = StreamTealSoft,
                    border = BorderStroke(1.3.dp, StreamTeal)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Waves,
                            contentDescription = null,
                            tint = StreamTealOnSoft,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(R.string.tadpole_dash_badge),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = StreamTealOnSoft
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = stringResource(R.string.tadpole_dash_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Stream item legend chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    StreamLegendChip(StreamObjectType.DEWDROP_PEARL, "${StreamObjectType.DEWDROP_PEARL.starValue}★", Color(0xFFE0F7FA), Color(0xFF26C6DA), Modifier.weight(1f))
                    StreamLegendChip(StreamObjectType.LOTUS_BLOOM, "${StreamObjectType.LOTUS_BLOOM.starValue}★", Color(0xFFFCE4EC), Color(0xFFEC407A), Modifier.weight(1f))
                    StreamLegendChip(StreamObjectType.DRAGONFLY_GEM, "${StreamObjectType.DRAGONFLY_GEM.starValue}★", Color(0xFFFFF5D6), FrogGold, Modifier.weight(1f))
                    StreamLegendChip(StreamObjectType.MOSSY_LOG, "Dodge", Color(0xFFEFEBE9), Color(0xFF795548), Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Timer + Progress + Score HUD
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isUrgent) Color(0xFFFFECE9) else SunnyAmberSoft,
                        border = BorderStroke(1.4.dp, if (isUrgent) GentleCoral else SunnyAmber),
                        modifier = Modifier.testTag("tadpole_dash_timer_chip")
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
                        color = if (isUrgent) GentleCoral else StreamTeal,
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
                        modifier = Modifier.testTag("tadpole_dash_score_chip")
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
                                text = "+$displayStars ★",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = SunnyAmberOnSoft
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Interactive 3-Lane Stream Arena
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xFF07575B),
                    border = BorderStroke(2.5.dp, Color(0xFF56E0D0).copy(alpha = 0.72f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .testTag("tadpole_dash_arena")
                ) {
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(24.dp))
                            .pointerInput(phase) {
                                if (phase != TadpoleDashPhase.PLAYING) return@pointerInput
                                awaitEachGesture {
                                    val down = awaitFirstDown(requireUnconsumed = false)
                                    val w = size.width.toFloat().coerceAtLeast(1f)
                                    val normX = (down.position.x / w).coerceIn(0f, 1f)
                                    tadpoleLane = TadpoleDashEngine.laneForTapX(normX)
                                }
                            }
                    ) {
                        val density = LocalDensity.current
                        val arenaW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
                        val arenaH = constraints.maxHeight.toFloat().coerceAtLeast(1f)
                        val targetLaneX = TadpoleDashEngine.laneCenterX(tadpoleLane)
                        val bankDeg = ((targetLaneX - smoothTadpoleX) * 68f).coerceIn(-22f, 22f)

                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawRushingStreamBackdrop(
                                flowOffset = activeFlowOffset,
                                activeLane = tadpoleLane
                            )

                            for (obj in objects) {
                                val cx = TadpoleDashEngine.laneCenterX(obj.lane) * size.width
                                val cy = obj.y * size.height
                                drawStreamObject(center = Offset(cx, cy), obj = obj)
                            }

                            // Collect sparkles & log-bonk splash rings
                            for (b in bursts) {
                                val p = (b.ageSec / b.durationSec).coerceIn(0f, 1f)
                                val alpha = (1f - p).coerceIn(0f, 1f)
                                val bc = Offset(
                                    x = TadpoleDashEngine.laneCenterX(b.lane) * size.width,
                                    y = TadpoleDashEngine.TADPOLE_Y * size.height
                                )
                                drawCircle(
                                    color = (if (b.isBonk) GentleCoral else FrogGold).copy(alpha = alpha * 0.85f),
                                    radius = (12f + p * 26f).dp.toPx(),
                                    center = bc,
                                    style = Stroke(width = 2.4.dp.toPx())
                                )
                                if (!b.isBonk) {
                                    for (s in 0 until 6) {
                                        val ang = s * (PI / 3.0) + p * 0.4
                                        val dist = (10f + p * 24f).dp.toPx()
                                        drawFourPointSparkle(
                                            center = Offset(bc.x + (cos(ang) * dist).toFloat(), bc.y + (sin(ang) * dist).toFloat()),
                                            r = (4.2f * alpha + 1.2f).dp.toPx(),
                                            color = if (s % 2 == 0) FrogGold.copy(alpha = alpha) else Color.White.copy(alpha = alpha)
                                        )
                                    }
                                }
                            }

                            // Draw the player's swimming tadpole with smooth steering bank & glowing combo wake trail
                            val isBlinking = invulnRemainingSec > 0f && ((invulnRemainingSec * 14f).toInt() % 2 == 0)
                            drawSwimmingTadpole(
                                center = Offset(smoothTadpoleX * size.width, TadpoleDashEngine.TADPOLE_Y * size.height),
                                tailPhase = tailPhase,
                                bankDeg = bankDeg,
                                isHurtBlink = isBlinking,
                                comboLevel = currentCombo
                            )
                        }

                        // Live Speed + Combo Streak pills in top-left of stream
                        if (phase == TadpoleDashPhase.PLAYING && (liveSpeedMultiplier >= 1.15f || currentCombo >= 3)) {
                            Row(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (liveSpeedMultiplier >= 1.15f) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (liveSpeedMultiplier >= 1.65f) GentleCoral.copy(alpha = 0.90f) else Color(0xFF042422).copy(alpha = 0.78f),
                                        border = BorderStroke(1.dp, if (liveSpeedMultiplier >= 1.65f) Color.White.copy(alpha = 0.85f) else SunnyAmber),
                                        modifier = Modifier.testTag("tadpole_dash_speed_badge")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Bolt,
                                                contentDescription = null,
                                                tint = if (liveSpeedMultiplier >= 1.65f) Color.White else FrogGold,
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
                                if (currentCombo >= 3) {
                                    val mult = TadpoleDashEngine.comboMultiplierFor(currentCombo)
                                    val bonusStars = TadpoleDashEngine.comboBonusStarsFor(currentCombo)
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = FrogGold.copy(alpha = 0.94f),
                                        border = BorderStroke(1.2.dp, Color(0xFFFFF8D6))
                                    ) {
                                        Text(
                                            text = if (bonusStars > 0) "${currentCombo}× • +${bonusStars}★" else "${currentCombo}× (${mult}x)",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = InkCharcoal,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Best score pill in top-right of stream
                        if (displayBest > 0) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFF042422).copy(alpha = 0.74f),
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
                                        text = stringResource(R.string.mini_game_best_label, "$displayBest ★"),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        // Floating +Star / SPLASH popups with smooth whole-pill alpha & scale pop
                        popups.forEach { popup ->
                            val p = (popup.ageSec / popup.durationSec).coerceIn(0f, 1f)
                            val risePx = with(density) { (32.dp * p).toPx() }
                            val fadeAlpha = (1f - p * p).coerceIn(0f, 1f)
                            val popScale = if (p < 0.2f) 0.78f + (p / 0.2f) * 0.28f else 1.06f - p * 0.10f
                            val laneX = TadpoleDashEngine.laneCenterX(popup.lane) * arenaW
                            val halfPillW = with(density) { 28.dp.toPx() }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (popup.isBonk) Color(0xFFFFECE9) else Color(0xFFFFF5D6),
                                border = BorderStroke(1.3.dp, if (popup.isBonk) GentleCoral else FrogGold),
                                shadowElevation = 3.dp,
                                modifier = Modifier
                                    .offset {
                                        IntOffset(
                                            x = (laneX - halfPillW).roundToInt()
                                                .coerceIn(8, (arenaW - halfPillW * 2.2f).roundToInt().coerceAtLeast(8)),
                                            y = (TadpoleDashEngine.TADPOLE_Y * arenaH - with(density) { 30.dp.toPx() } - risePx).roundToInt().coerceAtLeast(6)
                                        )
                                    }
                                    .graphicsLayer {
                                        alpha = fadeAlpha
                                        scaleX = popScale
                                        scaleY = popScale
                                    }
                            ) {
                                Text(
                                    text = popup.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (popup.isBonk) GentleCoralOnSoft else SunnyAmberOnSoft,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }

                        if (phase == TadpoleDashPhase.READY) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = Color(0xFF042422).copy(alpha = 0.84f),
                                border = BorderStroke(1.5.dp, Color(0xFF7BE8E0)),
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(horizontal = 14.dp, vertical = 14.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.tadpole_dash_intro_hint),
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

                // Accessible 3-lane steering buttons while playing
                if (phase == TadpoleDashPhase.PLAYING) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val labels = listOf(
                            stringResource(R.string.tadpole_dash_lane_left),
                            stringResource(R.string.tadpole_dash_lane_centre),
                            stringResource(R.string.tadpole_dash_lane_right)
                        )
                        labels.forEachIndexed { laneIdx, label ->
                            val selected = tadpoleLane == laneIdx
                            Button(
                                onClick = { tadpoleLane = laneIdx },
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (selected) StreamTeal else StreamTealSoft,
                                    contentColor = if (selected) Color.White else StreamTealOnSoft
                                ),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("tadpole_lane_btn_$laneIdx")
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }

                // Result summary card
                AnimatedVisibility(
                    visible = phase == TadpoleDashPhase.FINISHED,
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
                                .testTag("tadpole_dash_result_card")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                if (encounter.isNewHighScore) {
                                    NewHighScoreBadge(modifier = Modifier.testTag("tadpole_dash_new_high_badge"))
                                    Spacer(modifier = Modifier.height(6.dp))
                                }
                                Text(
                                    text = if (displayStars > 0) {
                                        stringResource(R.string.tadpole_dash_time_up)
                                    } else {
                                        stringResource(R.string.tadpole_dash_none_collected)
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (displayStars > 0) SunnyAmberOnSoft else GentleCoralOnSoft,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "$displayGems treasures  •  +$displayStars Gold Stars!",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = InkCharcoal,
                                    textAlign = TextAlign.Center
                                )
                                if (displayComboBonus > 0) {
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = FrogGold.copy(alpha = 0.25f),
                                        border = BorderStroke(1.dp, FrogGold)
                                    ) {
                                        Text(
                                            text = "Combo Bonus: +$displayComboBonus ★ (Best ${if (encounter.isFinished) encounter.bestCombo else bestCombo}×)",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = SunnyAmberOnSoft,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                if (displayBest > 0) {
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = stringResource(R.string.mini_game_best_label, "$displayBest ★"),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = StreamTealOnSoft
                                    )
                                }
                                if (displayByType.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        StreamObjectType.entries.filter { !it.isHazard }.forEach { type ->
                                            val count = displayByType[type] ?: 0
                                            if (count > 0) {
                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = Color.White.copy(alpha = 0.85f),
                                                    border = BorderStroke(1.dp, SunnyAmber.copy(alpha = 0.6f))
                                                ) {
                                                    Text(
                                                        text = "${count}× ${type.shortName} (${type.starValue}★)",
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
                    TadpoleDashPhase.READY -> {
                        Button(
                            onClick = {
                                remainingSec = TadpoleDashEngine.ROUND_DURATION_SECONDS
                                tadpoleLane = 1
                                objects = TadpoleDashEngine.createInitialObjects()
                                nextObjId = 3
                                collectedByType = emptyMap()
                                liveStars = 0
                                liveGems = 0
                                hazardsDodged = 0
                                hitsTaken = 0
                                currentCombo = 0
                                bestCombo = 0
                                invulnRemainingSec = 0f
                                popups = emptyList()
                                bursts = emptyList()
                                phase = TadpoleDashPhase.PLAYING
                            },
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = StreamTeal),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 54.dp)
                                .testTag("tadpole_dash_start_button")
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.tadpole_dash_start_cta),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }
                    TadpoleDashPhase.PLAYING -> {
                        Text(
                            text = "Tap any stream lane to dodge logs! ($displayGems collected)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = StreamTeal,
                            textAlign = TextAlign.Center
                        )
                    }
                    TadpoleDashPhase.FINISHED -> {
                        Button(
                            onClick = onContinue,
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SproutEmerald),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 54.dp)
                                .testTag("tadpole_dash_continue_button")
                        ) {
                            Text(
                                text = stringResource(R.string.tadpole_dash_continue),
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
internal fun NewHighScoreBadge(modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(50),
        color = FrogGold,
        border = BorderStroke(1.5.dp, Color(0xFFB36B00)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.EmojiEvents,
                contentDescription = null,
                tint = Color(0xFF5C3400),
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = stringResource(R.string.mini_game_new_high_score),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF5C3400)
            )
        }
    }
}

@Composable
private fun StreamLegendChip(
    type: StreamObjectType,
    tagText: String,
    bgColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(11.dp),
        color = bgColor,
        border = BorderStroke(1.2.dp, borderColor),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Canvas(modifier = Modifier.size(13.dp)) {
                val c = Offset(size.width * 0.5f, size.height * 0.5f)
                val r = size.minDimension * 0.42f
                when (type) {
                    StreamObjectType.DEWDROP_PEARL -> {
                        drawCircle(Color(0xFFE0F7FA), r, c)
                        drawCircle(Color(0xFF26C6DA), r, c, style = Stroke(1.3.dp.toPx()))
                        drawCircle(Color.White, r * 0.35f, Offset(c.x - r * 0.25f, c.y - r * 0.25f))
                    }
                    StreamObjectType.LOTUS_BLOOM -> {
                        drawCircle(Color(0xFF279B5B), r * 1.05f, c)
                        drawCircle(Color(0xFFFF80AB), r * 0.72f, c)
                        drawCircle(FrogGold, r * 0.35f, c)
                    }
                    StreamObjectType.DRAGONFLY_GEM -> {
                        val d = Path().apply {
                            moveTo(c.x, c.y - r)
                            lineTo(c.x + r * 0.85f, c.y)
                            lineTo(c.x, c.y + r)
                            lineTo(c.x - r * 0.85f, c.y)
                            close()
                        }
                        drawPath(d, FrogGold)
                        drawPath(d, Color(0xFFB36B00), style = Stroke(1.dp.toPx()))
                    }
                    StreamObjectType.MOSSY_LOG -> {
                        drawRoundRect(
                            color = Color(0xFF6D4C41),
                            topLeft = Offset(c.x - r, c.y - r * 0.55f),
                            size = Size(r * 2f, r * 1.1f),
                            cornerRadius = CornerRadius(3.dp.toPx())
                        )
                        drawOval(
                            color = Color(0xFF66BB6A),
                            topLeft = Offset(c.x - r * 0.6f, c.y - r * 0.65f),
                            size = Size(r * 0.9f, r * 0.55f)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = tagText,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                fontWeight = FontWeight.ExtraBold,
                color = InkCharcoal,
                maxLines = 1
            )
        }
    }
}

private fun DrawScope.drawRushingStreamBackdrop(
    flowOffset: Float,
    activeLane: Int
) {
    // Rich rushing emerald-teal river gradient
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF0E8890),
                Color(0xFF0A616C),
                Color(0xFF063A47)
            )
        )
    )

    // Subtle parallax underwater pebbles scrolling smoothly
    for (p in 0..5) {
        val px = size.width * (0.16f + (p * 0.14f) % 0.70f)
        val py = (((p * 0.19f + flowOffset * 0.5f) % 1.15f) - 0.08f) * size.height
        drawOval(
            color = Color(0xFF042A33).copy(alpha = 0.25f),
            topLeft = Offset(px - 8.dp.toPx(), py - 5.dp.toPx()),
            size = Size(16.dp.toPx(), 10.dp.toPx())
        )
    }

    // Lush mossy river banks on far left and right edges with scrolling foliage tufts & wildflowers
    val bankW = size.width * 0.062f
    drawRect(
        brush = Brush.horizontalGradient(listOf(Color(0xFF145E3B), Color(0xFF248C56)), 0f, bankW),
        topLeft = Offset.Zero,
        size = Size(bankW, size.height)
    )
    drawRect(
        brush = Brush.horizontalGradient(listOf(Color(0xFF248C56), Color(0xFF145E3B)), size.width - bankW, size.width),
        topLeft = Offset(size.width - bankW, 0f),
        size = Size(bankW, size.height)
    )
    // Shoreline foam edge
    drawLine(Color(0xFFA6FAF0).copy(alpha = 0.35f), Offset(bankW, 0f), Offset(bankW, size.height), 1.8.dp.toPx())
    drawLine(Color(0xFFA6FAF0).copy(alpha = 0.35f), Offset(size.width - bankW, 0f), Offset(size.width - bankW, size.height), 1.8.dp.toPx())

    for (tuft in 0..5) {
        val ty = (((tuft / 6f + flowOffset) % 1.18f) - 0.09f) * size.height
        val tuftR = (7f + (tuft % 2) * 3f).dp.toPx()
        // Left bank mossy tuft
        drawCircle(Color(0xFF34B36E), tuftR, Offset(bankW * 0.45f, ty))
        if (tuft % 2 == 0) {
            drawCircle(Color(0xFFFFEB7F), 2.5.dp.toPx(), Offset(bankW * 0.50f, ty))
        }
        // Right bank mossy tuft
        val rty = (((tuft / 6f + 0.08f + flowOffset) % 1.18f) - 0.09f) * size.height
        drawCircle(Color(0xFF34B36E), tuftR, Offset(size.width - bankW * 0.45f, rty))
        if (tuft % 2 == 1) {
            drawCircle(Color(0xFFFF9EC4), 2.5.dp.toPx(), Offset(size.width - bankW * 0.50f, rty))
        }
    }

    // Soft glowing highlight column for the active lane
    val laneWidth = (size.width - bankW * 2f) / 3f
    val activeLeft = bankW + activeLane * laneWidth
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF7BE8E0).copy(alpha = 0.06f),
                Color(0xFF7BE8E0).copy(alpha = 0.16f),
                Color(0xFF7BE8E0).copy(alpha = 0.08f)
            )
        ),
        topLeft = Offset(activeLeft, 0f),
        size = Size(laneWidth, size.height)
    )

    // Lane divider water-current lines
    for (div in 1..2) {
        val x = bankW + div * laneWidth
        for (dash in 0..6) {
            val y = ((dash / 6f + flowOffset) % 1.15f - 0.08f) * size.height
            drawLine(
                color = Color(0xFF9DF6EE).copy(alpha = 0.28f),
                start = Offset(x, y),
                end = Offset(x, y + 20.dp.toPx()),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }

    // Animated rushing water foam streaks in each lane
    for (lane in 0..2) {
        val cx = TadpoleDashEngine.laneCenterX(lane) * size.width
        for (s in 0..2) {
            val y = (((s * 0.34f + lane * 0.17f + flowOffset) % 1.1f) - 0.05f) * size.height
            drawLine(
                color = Color.White.copy(alpha = 0.20f),
                start = Offset(cx - 12.dp.toPx() + s * 10.dp.toPx(), y),
                end = Offset(cx - 12.dp.toPx() + s * 10.dp.toPx(), y + 18.dp.toPx()),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

private fun DrawScope.drawStreamObject(
    center: Offset,
    obj: StreamObject
) {
    val bob = sin(obj.wobblePhase) * 2.5.dp.toPx()
    val c = Offset(center.x + bob * 0.5f, center.y)

    when (obj.type) {
        StreamObjectType.DEWDROP_PEARL -> {
            val r = 13.5.dp.toPx()
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0xFF80DEEA).copy(alpha = 0.45f), Color.Transparent), c, r * 1.55f),
                radius = r * 1.55f,
                center = c
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White, Color(0xFFE0F7FA), Color(0xFF4DD0E1)),
                    center = Offset(c.x - r * 0.25f, c.y - r * 0.28f),
                    radius = r * 1.2f
                ),
                radius = r,
                center = c
            )
            drawCircle(color = Color(0xFF00ACC1), radius = r, center = c, style = Stroke(1.8.dp.toPx()))
            drawCircle(color = Color.White, radius = r * 0.28f, center = Offset(c.x - r * 0.32f, c.y - r * 0.32f))
        }
        StreamObjectType.LOTUS_BLOOM -> {
            val r = 15.5.dp.toPx()
            // Drop shadow + notched green lily pad backing
            drawCircle(Color(0xFF04262E).copy(alpha = 0.35f), r * 1.18f, Offset(c.x + 1.5.dp.toPx(), c.y + 2.dp.toPx()))
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0xFF39C074), Color(0xFF1A7C4A)), c, r * 1.2f),
                radius = r * 1.18f,
                center = c
            )
            // Outer dark pink petals + inner bright pink petals
            for (p in 0 until 6) {
                val ang = p * (PI / 3.0) + obj.wobblePhase * 0.14
                val px = c.x + (cos(ang) * r * 0.56f).toFloat()
                val py = c.y + (sin(ang) * r * 0.56f).toFloat()
                drawCircle(color = Color(0xFFF06292), radius = r * 0.44f, center = Offset(px, py))
                val ipx = c.x + (cos(ang + 0.52) * r * 0.34f).toFloat()
                val ipy = c.y + (sin(ang + 0.52) * r * 0.34f).toFloat()
                drawCircle(color = Color(0xFFFFC1E3), radius = r * 0.32f, center = Offset(ipx, ipy))
            }
            drawCircle(color = FrogGold, radius = r * 0.34f, center = c)
            drawCircle(color = Color(0xFFFFF8D6), radius = r * 0.14f, center = Offset(c.x - r * 0.1f, c.y - r * 0.1f))
        }
        StreamObjectType.DRAGONFLY_GEM -> {
            val r = 16.5.dp.toPx()
            val wingLift = sin(obj.wobblePhase * 3.5f) * 2.dp.toPx()
            drawCircle(
                brush = Brush.radialGradient(listOf(FrogGold.copy(alpha = 0.48f), Color.Transparent), c, r * 1.7f),
                radius = r * 1.7f,
                center = c
            )
            // Translucent shimmering dragonfly wings flanking the gem
            drawOval(
                color = Color(0xFFD6F9FF).copy(alpha = 0.72f),
                topLeft = Offset(c.x - r * 1.45f, c.y - r * 0.35f + wingLift),
                size = Size(r * 0.95f, r * 0.48f)
            )
            drawOval(
                color = Color(0xFFD6F9FF).copy(alpha = 0.72f),
                topLeft = Offset(c.x + r * 0.50f, c.y - r * 0.35f + wingLift),
                size = Size(r * 0.95f, r * 0.48f)
            )
            // Faceted sparkling diamond gem
            val diamond = Path().apply {
                moveTo(c.x, c.y - r)
                lineTo(c.x + r * 0.82f, c.y)
                lineTo(c.x, c.y + r)
                lineTo(c.x - r * 0.82f, c.y)
                close()
            }
            drawPath(
                path = diamond,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFF5A8), FrogGold, Color(0xFFD97706)),
                    startY = c.y - r,
                    endY = c.y + r
                )
            )
            drawPath(diamond, color = Color(0xFFFFF8D6), style = Stroke(1.8.dp.toPx()))
            // Inner facet shine
            drawFourPointSparkle(Offset(c.x - r * 0.25f, c.y - r * 0.35f), r * 0.34f, Color.White)
        }
        StreamObjectType.MOSSY_LOG -> {
            val w = 54.dp.toPx()
            val h = 22.dp.toPx()
            val topLeft = Offset(c.x - w * 0.5f, c.y - h * 0.5f)
            // Deep water drop shadow under floating log
            drawRoundRect(
                color = Color(0xFF031F26).copy(alpha = 0.44f),
                topLeft = Offset(topLeft.x + 2.dp.toPx(), topLeft.y + 4.dp.toPx()),
                size = Size(w, h),
                cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
            )
            // Upstream whitewater foam curling around top edge of log
            drawLine(
                color = Color.White.copy(alpha = 0.55f),
                start = Offset(topLeft.x + 6.dp.toPx(), topLeft.y - 2.dp.toPx()),
                end = Offset(topLeft.x + w - 6.dp.toPx(), topLeft.y - 2.dp.toPx()),
                strokeWidth = 2.6.dp.toPx(),
                cap = StrokeCap.Round
            )
            // Rich 3D shaded warm brown log bark
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF8D6E63), Color(0xFF6D4C41), Color(0xFF4E342E)),
                    startY = topLeft.y,
                    endY = topLeft.y + h
                ),
                topLeft = topLeft,
                size = Size(w, h),
                cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
            )
            // Bark grain grooves
            drawLine(
                color = Color(0xFF3E2723).copy(alpha = 0.55f),
                start = Offset(topLeft.x + 8.dp.toPx(), c.y + 2.dp.toPx()),
                end = Offset(topLeft.x + w * 0.62f, c.y + 2.dp.toPx()),
                strokeWidth = 1.4.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawRoundRect(
                color = Color(0xFF3E2723),
                topLeft = topLeft,
                size = Size(w, h),
                cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                style = Stroke(1.8.dp.toPx())
            )
            // Cut timber end ring with concentric growth ring
            val endC = Offset(c.x + w * 0.37f, c.y)
            drawCircle(color = Color(0xFFD7CCC8), radius = h * 0.36f, center = endC)
            drawCircle(color = Color(0xFFA1887F), radius = h * 0.21f, center = endC, style = Stroke(1.2.dp.toPx()))
            // Lush green moss cushions on top
            drawOval(
                color = Color(0xFF66BB6A),
                topLeft = Offset(c.x - w * 0.36f, c.y - h * 0.46f),
                size = Size(w * 0.36f, h * 0.48f)
            )
            drawOval(
                color = Color(0xFFA5D6A7).copy(alpha = 0.6f),
                topLeft = Offset(c.x - w * 0.30f, c.y - h * 0.38f),
                size = Size(w * 0.18f, h * 0.22f)
            )
            drawOval(
                color = Color(0xFF43A047),
                topLeft = Offset(c.x + w * 0.02f, c.y - h * 0.34f),
                size = Size(w * 0.24f, h * 0.36f)
            )
        }
    }
}

private fun DrawScope.drawSwimmingTadpole(
    center: Offset,
    tailPhase: Float,
    bankDeg: Float,
    isHurtBlink: Boolean,
    comboLevel: Int = 0
) {
    val alpha = if (isHurtBlink) 0.45f else 1f
    val r = 16.5.dp.toPx()
    val tailWag = sin(tailPhase) * 9.dp.toPx()

    // Glowing golden wake trail when on a 3+ treasure combo!
    if (comboLevel >= 3) {
        val wakeIntensity = (comboLevel / 8f).coerceIn(0.45f, 1f)
        val wakeColor = if (comboLevel >= 8) Color(0xFFFFF0A8) else FrogGold
        val wakeH = r * (3.2f + wakeIntensity * 1.4f)
        drawOval(
            brush = Brush.verticalGradient(
                colors = listOf(wakeColor.copy(alpha = 0.52f * wakeIntensity * alpha), Color.Transparent),
                startY = center.y + r * 0.4f,
                endY = center.y + wakeH
            ),
            topLeft = Offset(center.x - r * 0.95f, center.y + r * 0.3f),
            size = Size(r * 1.9f, wakeH)
        )
        for (i in 1..3) {
            val sparkY = center.y + r * (1.2f + i * 0.72f)
            val sparkX = center.x + sin(tailPhase + i * 1.4f) * (r * 0.65f)
            drawFourPointSparkle(
                center = Offset(sparkX, sparkY),
                r = (3.6f - i * 0.6f).dp.toPx(),
                color = wakeColor.copy(alpha = (0.9f - i * 0.22f) * alpha)
            )
        }
    }

    // Soft glowing water halo
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                (if (comboLevel >= 3) FrogGold else Color(0xFF80F5E6)).copy(alpha = (if (comboLevel >= 3) 0.42f else 0.34f) * alpha),
                Color.Transparent
            ),
            center = center,
            radius = r * 1.75f
        ),
        radius = r * 1.75f,
        center = center
    )

    rotate(degrees = bankDeg, pivot = center) {
        // Trailing swim bubbles behind tail
        val b1Offset = ((tailPhase / (2f * PI.toFloat())) % 1f)
        drawCircle(
            color = Color(0xFFCFFAF4).copy(alpha = (1f - b1Offset) * 0.55f * alpha),
            radius = 2.6.dp.toPx(),
            center = Offset(center.x + tailWag * 0.5f, center.y + r * (1.8f + b1Offset * 1.1f))
        )
        drawCircle(
            color = Color.White.copy(alpha = (1f - b1Offset) * 0.45f * alpha),
            radius = 1.8.dp.toPx(),
            center = Offset(center.x - tailWag * 0.3f, center.y + r * (2.2f + b1Offset * 0.9f))
        )

        // Translucent outer tail fin membrane
        val finPath = Path().apply {
            moveTo(center.x - r * 0.44f, center.y + r * 0.55f)
            quadraticTo(
                center.x + tailWag * 0.7f - r * 0.14f,
                center.y + r * 1.45f,
                center.x + tailWag,
                center.y + r * 2.30f
            )
            quadraticTo(
                center.x + tailWag * 0.5f + r * 0.34f,
                center.y + r * 1.45f,
                center.x + r * 0.44f,
                center.y + r * 0.55f
            )
            close()
        }
        drawPath(finPath, color = Color(0xFF7CF7B5).copy(alpha = 0.42f * alpha))

        // Wiggling emerald tadpole tail streaming downward
        val tailPath = Path().apply {
            moveTo(center.x - r * 0.30f, center.y + r * 0.55f)
            quadraticTo(
                center.x + tailWag * 0.6f,
                center.y + r * 1.35f,
                center.x + tailWag,
                center.y + r * 2.12f
            )
            quadraticTo(
                center.x + tailWag * 0.4f + r * 0.22f,
                center.y + r * 1.35f,
                center.x + r * 0.30f,
                center.y + r * 0.55f
            )
            close()
        }
        drawPath(tailPath, color = Color(0xFF2ED47A).copy(alpha = alpha))

        // Plump glossy 3D emerald tadpole body
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF4BE08E).copy(alpha = alpha), Color(0xFF169859).copy(alpha = alpha), Color(0xFF0B5C35).copy(alpha = alpha)),
                center = Offset(center.x - r * 0.25f, center.y - r * 0.30f),
                radius = r * 1.35f
            ),
            topLeft = Offset(center.x - r * 0.88f, center.y - r * 0.96f),
            size = Size(r * 1.76f, r * 1.90f)
        )
        drawOval(
            color = Color(0xFF0A472A).copy(alpha = 0.72f * alpha),
            topLeft = Offset(center.x - r * 0.88f, center.y - r * 0.96f),
            size = Size(r * 1.76f, r * 1.90f),
            style = Stroke(1.6.dp.toPx())
        )
        drawOval(
            color = Color(0xFFA7F3D0).copy(alpha = 0.48f * alpha),
            topLeft = Offset(center.x - r * 0.50f, center.y - r * 0.74f),
            size = Size(r * 0.80f, r * 0.52f)
        )

        // Cute rosy cheeks
        drawCircle(Color(0xFFFF85A2).copy(alpha = 0.55f * alpha), r * 0.16f, Offset(center.x - r * 0.56f, center.y - r * 0.08f))
        drawCircle(Color(0xFFFF85A2).copy(alpha = 0.55f * alpha), r * 0.16f, Offset(center.x + r * 0.56f, center.y - r * 0.08f))

        // Bright cartoon eyes pointing upstream with glossy catchlights
        val eyeY = center.y - r * 0.36f
        val eyeOffsetX = r * 0.36f
        drawCircle(Color.White.copy(alpha = alpha), r * 0.29f, Offset(center.x - eyeOffsetX, eyeY))
        drawCircle(Color.White.copy(alpha = alpha), r * 0.29f, Offset(center.x + eyeOffsetX, eyeY))
        drawCircle(InkCharcoal.copy(alpha = alpha), r * 0.15f, Offset(center.x - eyeOffsetX, eyeY - r * 0.06f))
        drawCircle(InkCharcoal.copy(alpha = alpha), r * 0.15f, Offset(center.x + eyeOffsetX, eyeY - r * 0.06f))
        drawCircle(Color.White.copy(alpha = alpha), r * 0.06f, Offset(center.x - eyeOffsetX - r * 0.05f, eyeY - r * 0.12f))
        drawCircle(Color.White.copy(alpha = alpha), r * 0.06f, Offset(center.x + eyeOffsetX - r * 0.05f, eyeY - r * 0.12f))
    }
}
