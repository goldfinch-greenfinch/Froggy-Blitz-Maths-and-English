package com.example.ui.components

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.gestures.drag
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
import com.example.domain.gamification.PondBiome
import com.example.domain.gamification.StreamObject
import com.example.domain.gamification.StreamObjectType
import com.example.domain.gamification.TadpoleDashEngine
import com.example.domain.gamification.TadpoleDashResult
import com.example.domain.gamification.WorldEncounter
import com.example.ui.theme.FrogGold
import com.example.ui.theme.GentleCoral
import com.example.ui.theme.GentleCoralOnSoft
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.SkyCerulean
import com.example.ui.theme.SproutEmerald
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.SunnyAmberOnSoft
import com.example.ui.theme.SunnyAmberSoft
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private enum class TadpoleDashPhase {
    READY,
    COUNTDOWN,
    PLAYING,
    PAUSED,
    FINISHED
}

private data class TadpolePopup(
    val id: Int,
    val lane: Int,
    val label: String,
    val isBonk: Boolean,
    val isPowerUp: Boolean = false,
    val ageSec: Float = 0f,
    val durationSec: Float = 0.68f
)

private data class StreamBurstEffect(
    val lane: Int,
    val isBonk: Boolean,
    val isShield: Boolean = false,
    val ageSec: Float = 0f,
    val durationSec: Float = 0.42f
)

private class TadpoleDashSimState {
    var objects: List<StreamObject> = TadpoleDashEngine.createInitialObjects()
    var nextObjId: Int = 3
    var popups: List<TadpolePopup> = emptyList()
    var bursts: List<StreamBurstEffect> = emptyList()
    var nextPopupId: Int = 1
    var flowOffset: Float = 0f
    var spawnAccum: Float = 0.25f
    var hitstopSec: Float = 0f
    var shakeSec: Float = 0f
}

private val StreamTeal = Color(0xFF009688)
private val StreamTealSoft = Color(0xFFD8F5F0)
private val StreamTealOnSoft = Color(0xFF06544D)

/**
 * Interactive 3-lane Tadpole Dash mini-game!
 * Features real combo multiplier math (#1), swipe steering + camera shake/hitstop + clean-run bonus (#14),
 * Bubble Shield & Lily Whirlpool pickups (#15), biome backdrop (#31), custom frog badge (#30),
 * 3-2-1-GO countdown (#9), pause/auto-pause (#8), medal banner (#32), hoisted Paths (#34),
 * reduced recomposition (#35), and responsive tablet sizing (#36).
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
    val soundHooks = LocalMiniGameSounds.current
    val activeBiome = LocalActivePondBiome.current
    val reducedMotion = LocalReducedMotion.current
    val frogCtx = LocalMiniGameFrog.current

    var phase by remember {
        mutableStateOf(if (encounter.isFinished) TadpoleDashPhase.FINISHED else TadpoleDashPhase.READY)
    }
    var countdownValue by remember { mutableIntStateOf(3) }
    var remainingSec by remember { mutableFloatStateOf(TadpoleDashEngine.ROUND_DURATION_SECONDS) }
    var tadpoleLane by remember { mutableIntStateOf(1) }
    var collectedByType by remember { mutableStateOf(encounter.collectedByType) }
    var liveEarnedStars by remember { mutableIntStateOf(encounter.starsEarned) }
    var liveMultBonusStars by remember { mutableIntStateOf(0) }
    var liveGems by remember { mutableIntStateOf(encounter.gemsCollected) }
    var hazardsDodged by remember { mutableIntStateOf(encounter.hazardsDodged) }
    var hitsTaken by remember { mutableIntStateOf(0) }
    var currentCombo by remember { mutableIntStateOf(0) }
    var bestCombo by remember { mutableIntStateOf(encounter.bestCombo) }
    var invulnRemainingSec by remember { mutableFloatStateOf(0f) }
    var shieldRemainingSec by remember { mutableFloatStateOf(0f) }
    var boostRemainingSec by remember { mutableFloatStateOf(0f) }
    var hasReportedFinish by remember { mutableStateOf(encounter.isFinished) }
    var frameTick by remember { mutableIntStateOf(0) }
    var popupTick by remember { mutableIntStateOf(0) }

    val sim = remember { TadpoleDashSimState() }

    // Hoisted reusable Path objects (#34)
    val diamondPath = remember { Path() }
    val finPath = remember { Path() }
    val tailPath = remember { Path() }

    val smoothTadpoleX by animateFloatAsState(
        targetValue = TadpoleDashEngine.laneCenterX(tadpoleLane),
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
        label = "tadpole_lane_x"
    )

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

    MiniGameLifecycleAutoPause(enabled = phase == TadpoleDashPhase.PLAYING) {
        phase = TadpoleDashPhase.PAUSED
    }

    BackHandler(enabled = phase == TadpoleDashPhase.PLAYING || phase == TadpoleDashPhase.PAUSED) {
        phase = if (phase == TadpoleDashPhase.PLAYING) TadpoleDashPhase.PAUSED else TadpoleDashPhase.PLAYING
    }

    LaunchedEffect(encounter.isFinished) {
        if (encounter.isFinished) {
            phase = TadpoleDashPhase.FINISHED
            hasReportedFinish = true
        }
    }

    // 3-2-1-GO countdown (#9)
    LaunchedEffect(phase) {
        if (phase != TadpoleDashPhase.COUNTDOWN) return@LaunchedEffect
        for (tick in listOf(3, 2, 1, 0)) {
            countdownValue = tick
            soundHooks.onCountdownTick(tick == 0)
            if (tick == 0) haptics.success() else haptics.tap()
            delay(if (tick == 0) 420L else 540L)
        }
        phase = TadpoleDashPhase.PLAYING
    }

    LaunchedEffect(phase) {
        if (phase != TadpoleDashPhase.PLAYING) return@LaunchedEffect
        var lastNanos = 0L

        while (phase == TadpoleDashPhase.PLAYING) {
            withFrameNanos { frameNanos ->
                if (lastNanos == 0L) {
                    lastNanos = frameNanos
                    return@withFrameNanos
                }
                val rawDt = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = frameNanos

                // Brief impact hitstop & camera shake on mossy log bonks (#14)
                if (sim.shakeSec > 0f) sim.shakeSec = (sim.shakeSec - rawDt).coerceAtLeast(0f)
                if (sim.hitstopSec > 0f) {
                    sim.hitstopSec = (sim.hitstopSec - rawDt).coerceAtLeast(0f)
                    frameTick++
                    return@withFrameNanos
                }
                val dt = rawDt

                val elapsed = (TadpoleDashEngine.ROUND_DURATION_SECONDS - remainingSec).coerceAtLeast(0f)
                val boostFactor = if (boostRemainingSec > 0f) 1.38f else 1f
                val liveStreamSpeed = TadpoleDashEngine.streamSpeedForElapsed(elapsed) * boostFactor
                sim.flowOffset = (sim.flowOffset + dt * liveStreamSpeed * 2.15f) % 1f
                if (invulnRemainingSec > 0f) invulnRemainingSec = (invulnRemainingSec - dt).coerceAtLeast(0f)
                if (shieldRemainingSec > 0f) shieldRemainingSec = (shieldRemainingSec - dt).coerceAtLeast(0f)
                if (boostRemainingSec > 0f) boostRemainingSec = (boostRemainingSec - dt).coerceAtLeast(0f)

                if (sim.popups.isNotEmpty()) {
                    sim.popups = sim.popups.mapNotNull { p ->
                        val nextAge = p.ageSec + dt
                        if (nextAge >= p.durationSec) null else p.copy(ageSec = nextAge)
                    }
                    popupTick++
                }
                if (sim.bursts.isNotEmpty()) {
                    sim.bursts = sim.bursts.mapNotNull { b ->
                        val nextAge = b.ageSec + dt
                        if (nextAge >= b.durationSec) null else b.copy(ageSec = nextAge)
                    }
                }

                sim.spawnAccum += dt
                val interval = TadpoleDashEngine.spawnIntervalForElapsed(elapsed) / (if (boostRemainingSec > 0f) 1.2f else 1f)
                var currentObjs = sim.objects
                if (sim.spawnAccum >= interval && currentObjs.size < TadpoleDashEngine.MAX_ACTIVE_OBJECTS) {
                    sim.spawnAccum = 0f
                    currentObjs = currentObjs + TadpoleDashEngine.spawnStreamObject(
                        id = sim.nextObjId++,
                        existingObjects = currentObjs
                    )
                }

                val step = TadpoleDashEngine.stepStream(
                    objects = currentObjs,
                    tadpoleLane = tadpoleLane,
                    dtSec = dt,
                    elapsedSec = elapsed,
                    isInvulnerable = invulnRemainingSec > 0f,
                    hasShield = shieldRemainingSec > 0f,
                    speedBoostFactor = boostFactor
                )
                sim.objects = step.objects
                hazardsDodged += step.hazardsDodged

                if (step.collected.isNotEmpty()) {
                    var nextMap = collectedByType
                    for (item in step.collected) {
                        val prev = nextMap[item.type] ?: 0
                        nextMap = nextMap + (item.type to (prev + 1))
                        liveGems += 1
                        currentCombo += 1
                        if (currentCombo > bestCombo) bestCombo = currentCombo

                        // Real combo multiplier applied (#1)!
                        val earned = TadpoleDashEngine.earnedStarsForPickup(item.type, currentCombo)
                        val multBonus = (earned - item.type.starValue).coerceAtLeast(0)
                        liveEarnedStars += earned
                        liveMultBonusStars += multBonus

                        val mult = TadpoleDashEngine.comboMultiplierFor(currentCombo)
                        val label = when {
                            item.type.isShieldPickup -> "SHIELD! +${earned}★"
                            item.type.isBoostPickup -> "BOOST! +${earned}★"
                            mult > 1 -> "+${earned}★ (${mult}x!)"
                            else -> "+${earned} ★"
                        }
                        if (item.type.isShieldPickup) {
                            shieldRemainingSec = TadpoleDashEngine.SHIELD_DURATION_SEC
                            haptics.success()
                        } else if (item.type.isBoostPickup) {
                            boostRemainingSec = TadpoleDashEngine.BOOST_DURATION_SEC
                            haptics.success()
                        } else {
                            haptics.tap()
                        }

                        sim.popups = sim.popups + TadpolePopup(
                            id = sim.nextPopupId++,
                            lane = item.lane,
                            label = label,
                            isBonk = false,
                            isPowerUp = item.type.isShieldPickup || item.type.isBoostPickup
                        )
                        sim.bursts = sim.bursts + StreamBurstEffect(
                            lane = item.lane,
                            isBonk = false,
                            isShield = item.type.isShieldPickup
                        )
                        onGemCollectedSound(earned)
                        popupTick++
                    }
                    collectedByType = nextMap
                }

                if (step.absorbedByShield) {
                    shieldRemainingSec = 0f
                    invulnRemainingSec = 0.65f
                    sim.popups = sim.popups + TadpolePopup(
                        id = sim.nextPopupId++,
                        lane = tadpoleLane,
                        label = "SAVED!",
                        isBonk = false,
                        isPowerUp = true
                    )
                    sim.bursts = sim.bursts + StreamBurstEffect(lane = tadpoleLane, isBonk = false, isShield = true)
                    soundHooks.onLilyWin()
                    haptics.success()
                    popupTick++
                } else if (step.hitHazard) {
                    hitsTaken += 1
                    currentCombo = 0
                    invulnRemainingSec = TadpoleDashEngine.INVULNERABLE_DURATION_SEC
                    sim.hitstopSec = 0.065f
                    sim.shakeSec = 0.28f
                    sim.popups = sim.popups + TadpolePopup(
                        id = sim.nextPopupId++,
                        lane = tadpoleLane,
                        label = "SPLASH!",
                        isBonk = true
                    )
                    sim.bursts = sim.bursts + StreamBurstEffect(lane = tadpoleLane, isBonk = true)
                    onLogBonkSound()
                    haptics.errorBump()
                    popupTick++
                }
                frameTick++

                val nextRemaining = (remainingSec - dt).coerceAtLeast(0f)
                remainingSec = nextRemaining
                if (nextRemaining <= 0f) {
                    phase = TadpoleDashPhase.FINISHED
                    sim.objects = emptyList()
                    if (!hasReportedFinish) {
                        hasReportedFinish = true
                        val result = TadpoleDashEngine.calculateResult(
                            collectedByType = collectedByType,
                            hazardsDodged = hazardsDodged,
                            hitsTaken = hitsTaken,
                            bestCombo = bestCombo,
                            comboMultiplierBonusStars = liveMultBonusStars,
                            awardCleanRunBonus = true
                        )
                        onFinish(result)
                    }
                }
            }
        }
    }

    val isUrgent = phase == TadpoleDashPhase.PLAYING && remainingSec <= 3.5f
    val elapsedForHud = (TadpoleDashEngine.ROUND_DURATION_SECONDS - remainingSec).coerceAtLeast(0f)
    val liveSpeedMultiplier = TadpoleDashEngine.speedMultiplierForElapsed(elapsedForHud) *
        (if (boostRemainingSec > 0f) 1.38f else 1f)
    val liveComboBonus = TadpoleDashEngine.comboBonusStarsFor(bestCombo)
    val cleanRunPreview = if (hitsTaken == 0 && (liveGems > 0 || hazardsDodged > 0)) TadpoleDashEngine.CLEAN_RUN_BONUS_STARS else 0
    val finishedComboBonus = TadpoleDashEngine.comboBonusStarsFor(encounter.bestCombo)
    val displayStars = if (encounter.isFinished) encounter.starsEarned else (liveEarnedStars + liveComboBonus + cleanRunPreview)
    val displayGems = if (encounter.isFinished) encounter.gemsCollected else liveGems
    val displayDodged = if (encounter.isFinished) encounter.hazardsDodged else hazardsDodged
    val displayByType = if (encounter.isFinished) encounter.collectedByType else collectedByType
    val displayComboBonus = if (encounter.isFinished) finishedComboBonus else liveComboBonus
    val displayBest = maxOf(encounter.bestScore, displayStars)
    val timerFraction = (remainingSec / TadpoleDashEngine.ROUND_DURATION_SECONDS).coerceIn(0f, 1f)
    val secondsDisplay = ceil(remainingSec.toDouble()).toInt().coerceAtLeast(0)
    val currentMult = TadpoleDashEngine.comboMultiplierFor(currentCombo)
    val tadpoleTint = remember(frogCtx.appearance.color) {
        Color(frogCtx.appearance.color.skinHex)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF042422).copy(alpha = 0.82f))
            .safeDrawingPadding()
            .testTag("tadpole_dash_encounter_overlay"),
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
                    border = BorderStroke(
                        3.dp,
                        when {
                            boostRemainingSec > 0f -> FrogGold
                            shieldRemainingSec > 0f -> SkyCerulean
                            isUrgent -> GentleCoral
                            else -> StreamTeal
                        }
                    ),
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
                                color = StreamTealSoft,
                                border = BorderStroke(1.3.dp, StreamTeal)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Filled.Waves, contentDescription = null, tint = StreamTealOnSoft, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = stringResource(R.string.tadpole_dash_badge),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = StreamTealOnSoft
                                    )
                                }
                            }
                            if (phase == TadpoleDashPhase.PLAYING) {
                                MiniGamePauseButton(onClick = { phase = TadpoleDashPhase.PAUSED })
                            } else {
                                Spacer(modifier = Modifier.width(38.dp))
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

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            StreamLegendChip(StreamObjectType.DEWDROP_PEARL, "2★", Color(0xFFE0F7FA), Color(0xFF26C6DA), diamondPath, Modifier.weight(1f))
                            StreamLegendChip(StreamObjectType.LOTUS_BLOOM, "3★", Color(0xFFFCE4EC), Color(0xFFEC407A), diamondPath, Modifier.weight(1f))
                            StreamLegendChip(StreamObjectType.DRAGONFLY_GEM, "6★", Color(0xFFFFF5D6), FrogGold, diamondPath, Modifier.weight(1f))
                            StreamLegendChip(StreamObjectType.BUBBLE_SHIELD, "Shield", Color(0xFFE0F2FE), SkyCerulean, diamondPath, Modifier.weight(1f))
                            StreamLegendChip(StreamObjectType.MOSSY_LOG, "Dodge", Color(0xFFEFEBE9), Color(0xFF795548), diamondPath, Modifier.weight(1f))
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
                                modifier = Modifier.testTag("tadpole_dash_timer_chip")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Filled.Timer, contentDescription = null, tint = if (isUrgent) GentleCoralOnSoft else SunnyAmberOnSoft, modifier = Modifier.size(16.dp))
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
                                    Icon(Icons.Filled.Star, contentDescription = null, tint = SunnyAmberOnSoft, modifier = Modifier.size(16.dp))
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

                        val shakeOffset = if (!reducedMotion && sim.shakeSec > 0f) {
                            sin(sim.shakeSec * 55f) * 8f * (sim.shakeSec / 0.28f)
                        } else 0f

                        // Interactive 3-Lane Stream Arena (#14 swipe + #36 responsive height)
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = Color(0xFF07575B),
                            border = BorderStroke(
                                2.5.dp,
                                when {
                                    boostRemainingSec > 0f -> FrogGold
                                    shieldRemainingSec > 0f -> SkyCerulean
                                    else -> Color(activeBiome.accentHex).copy(alpha = 0.72f)
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(arenaHeight)
                                .graphicsLayer { translationX = shakeOffset }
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
                                            val startX = down.position.x
                                            var totalDragX = 0f
                                            var swiped = false
                                            drag(down.id) { change ->
                                                totalDragX += change.position.x - change.previousPosition.x
                                                if (!swiped && abs(totalDragX) > 36f) {
                                                    swiped = true
                                                    val nextLane = (tadpoleLane + if (totalDragX > 0f) 1 else -1).coerceIn(0, 2)
                                                    if (nextLane != tadpoleLane) {
                                                        tadpoleLane = nextLane
                                                        haptics.tap()
                                                    }
                                                }
                                            }
                                            if (!swiped) {
                                                val w = size.width.toFloat().coerceAtLeast(1f)
                                                val normX = (startX / w).coerceIn(0f, 1f)
                                                val target = TadpoleDashEngine.laneForTapX(normX)
                                                if (target != tadpoleLane) haptics.tap()
                                                tadpoleLane = target
                                            }
                                        }
                                    }
                            ) {
                                val density = LocalDensity.current
                                val arenaW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
                                val arenaH = constraints.maxHeight.toFloat().coerceAtLeast(1f)
                                val targetLaneX = TadpoleDashEngine.laneCenterX(tadpoleLane)
                                val bankDeg = ((targetLaneX - smoothTadpoleX) * 68f).coerceIn(-22f, 22f)

                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val _tick = frameTick
                                    val activeFlow = if (phase == TadpoleDashPhase.PLAYING) sim.flowOffset else if (reducedMotion) 0f else idleFlowOffset
                                    drawRushingStreamBackdrop(
                                        flowOffset = activeFlow,
                                        activeLane = tadpoleLane,
                                        biome = activeBiome,
                                        isBoosted = boostRemainingSec > 0f
                                    )

                                    for (obj in sim.objects) {
                                        val cx = TadpoleDashEngine.laneCenterX(obj.lane) * size.width
                                        val cy = obj.y * size.height
                                        drawStreamObject(center = Offset(cx, cy), obj = obj, diamondPath = diamondPath)
                                    }

                                    for (b in sim.bursts) {
                                        val p = (b.ageSec / b.durationSec).coerceIn(0f, 1f)
                                        val alpha = (1f - p).coerceIn(0f, 1f)
                                        val bc = Offset(
                                            x = TadpoleDashEngine.laneCenterX(b.lane) * size.width,
                                            y = TadpoleDashEngine.TADPOLE_Y * size.height
                                        )
                                        val ringColor = when {
                                            b.isBonk -> GentleCoral
                                            b.isShield -> SkyCerulean
                                            else -> FrogGold
                                        }
                                        drawCircle(ringColor.copy(alpha = alpha * 0.85f), (12f + p * 26f).dp.toPx(), bc, style = Stroke(width = 2.4.dp.toPx()))
                                    }

                                    val isBlinking = invulnRemainingSec > 0f && ((invulnRemainingSec * 14f).toInt() % 2 == 0)
                                    drawSwimmingTadpole(
                                        center = Offset(smoothTadpoleX * size.width, TadpoleDashEngine.TADPOLE_Y * size.height),
                                        tailPhase = if (reducedMotion) 0f else tailPhase,
                                        bankDeg = bankDeg,
                                        isHurtBlink = isBlinking,
                                        comboLevel = currentCombo,
                                        hasShield = shieldRemainingSec > 0f,
                                        isBoosted = boostRemainingSec > 0f,
                                        bodyTint = tadpoleTint,
                                        finPath = finPath,
                                        tailPath = tailPath
                                    )
                                    if (_tick < 0) Unit
                                }

                                // Top-left HUD pills: Speed / Shield / Boost / Multiplier Combo
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (phase == TadpoleDashPhase.PLAYING && (liveSpeedMultiplier >= 1.15f || currentCombo >= 3)) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                                            if (liveSpeedMultiplier >= 1.15f) {
                                                Surface(
                                                    shape = RoundedCornerShape(12.dp),
                                                    color = if (boostRemainingSec > 0f) FrogGold else if (liveSpeedMultiplier >= 1.65f) GentleCoral.copy(alpha = 0.90f) else Color(0xFF042422).copy(alpha = 0.78f),
                                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.85f)),
                                                    modifier = Modifier.testTag("tadpole_dash_speed_badge")
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                                    ) {
                                                        Icon(Icons.Filled.Bolt, contentDescription = null, tint = if (boostRemainingSec > 0f) InkCharcoal else FrogGold, modifier = Modifier.size(12.dp))
                                                        Text(
                                                            text = "${String.format(Locale.US, "%.1f", liveSpeedMultiplier)}×",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            color = if (boostRemainingSec > 0f) InkCharcoal else Color.White
                                                        )
                                                    }
                                                }
                                            }
                                            if (currentCombo >= 3) {
                                                Surface(
                                                    shape = RoundedCornerShape(12.dp),
                                                    color = FrogGold.copy(alpha = 0.94f),
                                                    border = BorderStroke(1.2.dp, Color(0xFFFFF8D6))
                                                ) {
                                                    Text(
                                                        text = if (currentMult > 1) "${currentCombo}× • ${currentMult}x ★!" else "${currentCombo}× Streak",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = InkCharcoal,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    if (phase == TadpoleDashPhase.PLAYING && shieldRemainingSec > 0f) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = SkyCerulean.copy(alpha = 0.90f),
                                            border = BorderStroke(1.dp, Color.White)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                Icon(Icons.Filled.Shield, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                                                Text(stringResource(R.string.mini_game_shield_active), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                            }
                                        }
                                    }
                                }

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
                                            Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = FrogGold, modifier = Modifier.size(13.dp))
                                            Text(
                                                text = stringResource(R.string.mini_game_best_label, "$displayBest ★"),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }

                                if (popupTick >= 0) {
                                    sim.popups.forEach { popup ->
                                        val p = (popup.ageSec / popup.durationSec).coerceIn(0f, 1f)
                                        val risePx = with(density) { (32.dp * p).toPx() }
                                        val fadeAlpha = (1f - p * p).coerceIn(0f, 1f)
                                        val popScale = if (p < 0.2f) 0.78f + (p / 0.2f) * 0.28f else 1.06f - p * 0.10f
                                        val laneX = TadpoleDashEngine.laneCenterX(popup.lane) * arenaW
                                        val halfPillW = with(density) { 36.dp.toPx() }
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = when {
                                                popup.isBonk -> Color(0xFFFFECE9)
                                                popup.isPowerUp -> Color(0xFFDDF5FF)
                                                else -> Color(0xFFFFF5D6)
                                            },
                                            border = BorderStroke(
                                                1.3.dp,
                                                when {
                                                    popup.isBonk -> GentleCoral
                                                    popup.isPowerUp -> SkyCerulean
                                                    else -> FrogGold
                                                }
                                            ),
                                            shadowElevation = 3.dp,
                                            modifier = Modifier
                                                .offset {
                                                    IntOffset(
                                                        x = (laneX - halfPillW).roundToInt()
                                                            .coerceIn(8, (arenaW - halfPillW * 2.1f).roundToInt().coerceAtLeast(8)),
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
                                                color = if (popup.isBonk) GentleCoralOnSoft else InkCharcoal,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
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

                                if (phase == TadpoleDashPhase.COUNTDOWN) {
                                    MiniGameCountdownOverlay(countdownValue = countdownValue)
                                }
                            }
                        }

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
                                        onClick = {
                                            if (tadpoleLane != laneIdx) haptics.tap()
                                            tadpoleLane = laneIdx
                                        },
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
                                        Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                            }
                        }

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
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        if (encounter.isNewHighScore) {
                                            NewHighScoreBadge(modifier = Modifier.testTag("tadpole_dash_new_high_badge"))
                                        }
                                        Text(
                                            text = if (displayStars > 0) stringResource(R.string.tadpole_dash_time_up)
                                            else stringResource(R.string.tadpole_dash_none_collected),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (displayStars > 0) SunnyAmberOnSoft else GentleCoralOnSoft,
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = "$displayGems treasures  •  ${stringResource(R.string.tadpole_dash_dodged, displayDodged)}  •  +$displayStars ★",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = InkCharcoal,
                                            textAlign = TextAlign.Center
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            if (displayComboBonus > 0) {
                                                Surface(
                                                    shape = RoundedCornerShape(50),
                                                    color = FrogGold.copy(alpha = 0.25f),
                                                    border = BorderStroke(1.dp, FrogGold)
                                                ) {
                                                    Text(
                                                        text = "Combo +${displayComboBonus}★",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = SunnyAmberOnSoft,
                                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                                    )
                                                }
                                            }
                                            if (cleanRunPreview > 0 && !encounter.isFinished || (encounter.isFinished && hitsTaken == 0 && displayDodged > 0)) {
                                                Surface(
                                                    shape = RoundedCornerShape(50),
                                                    color = SproutEmerald.copy(alpha = 0.2f),
                                                    border = BorderStroke(1.dp, SproutEmerald)
                                                ) {
                                                    Text(
                                                        text = stringResource(R.string.tadpole_dash_clean_run, TadpoleDashEngine.CLEAN_RUN_BONUS_STARS),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = StreamTealOnSoft,
                                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                                    )
                                                }
                                            }
                                        }
                                        MiniGameMedalBanner(
                                            score = displayStars,
                                            previousBest = encounter.bestScore,
                                            isNewHighScore = encounter.isNewHighScore,
                                            unitSuffix = "★",
                                            bronze = 14,
                                            silver = 26,
                                            gold = 40,
                                            crown = 58
                                        )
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
                                        sim.objects = TadpoleDashEngine.createInitialObjects()
                                        sim.nextObjId = 3
                                        sim.popups = emptyList()
                                        sim.bursts = emptyList()
                                        sim.hitstopSec = 0f
                                        sim.shakeSec = 0f
                                        collectedByType = emptyMap()
                                        liveEarnedStars = 0
                                        liveMultBonusStars = 0
                                        liveGems = 0
                                        hazardsDodged = 0
                                        hitsTaken = 0
                                        currentCombo = 0
                                        bestCombo = 0
                                        invulnRemainingSec = 0f
                                        shieldRemainingSec = 0f
                                        boostRemainingSec = 0f
                                        haptics.tap()
                                        phase = TadpoleDashPhase.COUNTDOWN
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
                                    Text(stringResource(R.string.tadpole_dash_start_cta), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                }
                            }
                            TadpoleDashPhase.COUNTDOWN, TadpoleDashPhase.PLAYING, TadpoleDashPhase.PAUSED -> {
                                Text(
                                    text = stringResource(R.string.tadpole_dash_swipe_hint),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = StreamTeal,
                                    textAlign = TextAlign.Center
                                )
                            }
                            TadpoleDashPhase.FINISHED -> {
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
                                        .testTag("tadpole_dash_continue_button")
                                ) {
                                    Text(stringResource(R.string.tadpole_dash_continue), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (phase == TadpoleDashPhase.PAUSED) {
            MiniGamePauseOverlay(
                gameTitle = stringResource(R.string.tadpole_dash_title),
                onResume = { phase = TadpoleDashPhase.PLAYING },
                onFinishEarly = {
                    phase = TadpoleDashPhase.FINISHED
                    sim.objects = emptyList()
                    if (!hasReportedFinish) {
                        hasReportedFinish = true
                        onFinish(
                            TadpoleDashEngine.calculateResult(
                                collectedByType = collectedByType,
                                hazardsDodged = hazardsDodged,
                                hitsTaken = hitsTaken,
                                bestCombo = bestCombo,
                                comboMultiplierBonusStars = liveMultBonusStars,
                                awardCleanRunBonus = true
                            )
                        )
                    }
                }
            )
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
            Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = Color(0xFF5C3400), modifier = Modifier.size(16.dp))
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
    diamondPath: Path,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bgColor,
        border = BorderStroke(1.1.dp, borderColor),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 3.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Canvas(modifier = Modifier.size(12.dp)) {
                val c = Offset(size.width * 0.5f, size.height * 0.5f)
                val r = size.minDimension * 0.42f
                when (type) {
                    StreamObjectType.DEWDROP_PEARL -> {
                        drawCircle(Color(0xFFE0F7FA), r, c)
                        drawCircle(Color(0xFF26C6DA), r, c, style = Stroke(1.2.dp.toPx()))
                    }
                    StreamObjectType.LOTUS_BLOOM -> {
                        drawCircle(Color(0xFF279B5B), r * 1.05f, c)
                        drawCircle(Color(0xFFFF80AB), r * 0.72f, c)
                    }
                    StreamObjectType.DRAGONFLY_GEM -> {
                        diamondPath.reset()
                        diamondPath.moveTo(c.x, c.y - r)
                        diamondPath.lineTo(c.x + r * 0.85f, c.y)
                        diamondPath.lineTo(c.x, c.y + r)
                        diamondPath.lineTo(c.x - r * 0.85f, c.y)
                        diamondPath.close()
                        drawPath(diamondPath, FrogGold)
                    }
                    StreamObjectType.BUBBLE_SHIELD -> {
                        drawCircle(SkyCerulean.copy(alpha = 0.45f), r, c)
                        drawCircle(SkyCerulean, r, c, style = Stroke(1.4.dp.toPx()))
                    }
                    StreamObjectType.LILY_BOOST -> {
                        drawCircle(FrogGold.copy(alpha = 0.55f), r, c)
                        drawCircle(SunnyAmber, r * 0.6f, c, style = Stroke(1.4.dp.toPx()))
                    }
                    StreamObjectType.MOSSY_LOG -> {
                        drawRoundRect(Color(0xFF6D4C41), Offset(c.x - r, c.y - r * 0.55f), Size(r * 2f, r * 1.1f), CornerRadius(3.dp.toPx()))
                    }
                }
            }
            Spacer(modifier = Modifier.width(2.dp))
            Text(
                text = tagText,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                fontWeight = FontWeight.ExtraBold,
                color = InkCharcoal,
                maxLines = 1
            )
        }
    }
}

private fun DrawScope.drawRushingStreamBackdrop(
    flowOffset: Float,
    activeLane: Int,
    biome: PondBiome,
    isBoosted: Boolean
) {
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(biome.midBgHex), Color(biome.bottomBgHex))
        )
    )
    if (isBoosted) {
        drawRect(FrogGold.copy(alpha = 0.14f))
    }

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

    val laneWidth = (size.width - bankW * 2f) / 3f
    val activeLeft = bankW + activeLane * laneWidth
    drawRect(
        color = Color(biome.accentHex).copy(alpha = 0.16f),
        topLeft = Offset(activeLeft, 0f),
        size = Size(laneWidth, size.height)
    )

    for (div in 1..2) {
        val x = bankW + div * laneWidth
        for (dash in 0..6) {
            val y = ((dash / 6f + flowOffset) % 1.15f - 0.08f) * size.height
            drawLine(Color(0xFF9DF6EE).copy(alpha = 0.28f), Offset(x, y), Offset(x, y + 20.dp.toPx()), 2.dp.toPx(), StrokeCap.Round)
        }
    }

    for (lane in 0..2) {
        val cx = TadpoleDashEngine.laneCenterX(lane) * size.width
        for (s in 0..2) {
            val y = (((s * 0.34f + lane * 0.17f + flowOffset) % 1.1f) - 0.05f) * size.height
            drawLine(Color.White.copy(alpha = 0.22f), Offset(cx - 12.dp.toPx() + s * 10.dp.toPx(), y), Offset(cx - 12.dp.toPx() + s * 10.dp.toPx(), y + 18.dp.toPx()), 2.dp.toPx(), StrokeCap.Round)
        }
    }
}

private fun DrawScope.drawStreamObject(
    center: Offset,
    obj: StreamObject,
    diamondPath: Path
) {
    val bob = sin(obj.wobblePhase) * 2.5.dp.toPx()
    val c = Offset(center.x + bob * 0.5f, center.y)

    when (obj.type) {
        StreamObjectType.DEWDROP_PEARL -> {
            val r = 13.5.dp.toPx()
            drawCircle(brush = Brush.radialGradient(listOf(Color(0xFF80DEEA).copy(alpha = 0.45f), Color.Transparent), c, r * 1.55f), radius = r * 1.55f, center = c)
            drawCircle(brush = Brush.radialGradient(listOf(Color.White, Color(0xFFE0F7FA), Color(0xFF4DD0E1)), Offset(c.x - r * 0.25f, c.y - r * 0.28f), r * 1.2f), radius = r, center = c)
            drawCircle(Color(0xFF00ACC1), r, c, style = Stroke(1.8.dp.toPx()))
            drawCircle(Color.White, r * 0.28f, Offset(c.x - r * 0.32f, c.y - r * 0.32f))
        }
        StreamObjectType.LOTUS_BLOOM -> {
            val r = 15.5.dp.toPx()
            drawCircle(brush = Brush.radialGradient(listOf(Color(0xFF39C074), Color(0xFF1A7C4A)), c, r * 1.2f), radius = r * 1.18f, center = c)
            for (p in 0 until 6) {
                val ang = p * (PI / 3.0) + obj.wobblePhase * 0.14
                drawCircle(Color(0xFFF06292), r * 0.44f, Offset(c.x + (cos(ang) * r * 0.56f).toFloat(), c.y + (sin(ang) * r * 0.56f).toFloat()))
            }
            drawCircle(FrogGold, r * 0.34f, c)
        }
        StreamObjectType.DRAGONFLY_GEM -> {
            val r = 16.5.dp.toPx()
            val wingLift = sin(obj.wobblePhase * 3.5f) * 2.dp.toPx()
            drawOval(Color(0xFFD6F9FF).copy(alpha = 0.72f), Offset(c.x - r * 1.45f, c.y - r * 0.35f + wingLift), Size(r * 0.95f, r * 0.48f))
            drawOval(Color(0xFFD6F9FF).copy(alpha = 0.72f), Offset(c.x + r * 0.50f, c.y - r * 0.35f + wingLift), Size(r * 0.95f, r * 0.48f))
            diamondPath.reset()
            diamondPath.moveTo(c.x, c.y - r)
            diamondPath.lineTo(c.x + r * 0.82f, c.y)
            diamondPath.lineTo(c.x, c.y + r)
            diamondPath.lineTo(c.x - r * 0.82f, c.y)
            diamondPath.close()
            drawPath(diamondPath, Brush.verticalGradient(listOf(Color(0xFFFFF5A8), FrogGold, Color(0xFFD97706)), c.y - r, c.y + r))
            drawPath(diamondPath, Color(0xFFFFF8D6), style = Stroke(1.8.dp.toPx()))
            drawFourPointSparkle(Offset(c.x - r * 0.25f, c.y - r * 0.35f), r * 0.34f, Color.White)
        }
        StreamObjectType.BUBBLE_SHIELD -> {
            val r = 15.dp.toPx()
            drawCircle(SkyCerulean.copy(alpha = 0.32f), r * 1.3f, c)
            drawCircle(Color(0xFFE0F7FF).copy(alpha = 0.7f), r, c)
            drawCircle(SkyCerulean, r, c, style = Stroke(2.4.dp.toPx()))
            drawCircle(Color.White.copy(alpha = 0.85f), r * 0.28f, Offset(c.x - r * 0.32f, c.y - r * 0.32f))
        }
        StreamObjectType.LILY_BOOST -> {
            val r = 16.dp.toPx()
            drawCircle(FrogGold.copy(alpha = 0.35f), r * 1.35f, c)
            drawCircle(SunnyAmber, r, c, style = Stroke(3.dp.toPx()))
            drawCircle(Color(0xFFFFF8C4), r * 0.62f, c, style = Stroke(2.dp.toPx()))
            drawFourPointSparkle(c, r * 0.45f, FrogGold)
        }
        StreamObjectType.MOSSY_LOG -> {
            val w = 54.dp.toPx()
            val h = 22.dp.toPx()
            val topLeft = Offset(c.x - w * 0.5f, c.y - h * 0.5f)
            drawRoundRect(Color(0xFF031F26).copy(alpha = 0.44f), Offset(topLeft.x + 2.dp.toPx(), topLeft.y + 4.dp.toPx()), Size(w, h), CornerRadius(10.dp.toPx()))
            drawRoundRect(Brush.verticalGradient(listOf(Color(0xFF8D6E63), Color(0xFF4E342E)), topLeft.y, topLeft.y + h), topLeft, Size(w, h), CornerRadius(10.dp.toPx()))
            drawRoundRect(Color(0xFF3E2723), topLeft, Size(w, h), CornerRadius(10.dp.toPx()), style = Stroke(1.8.dp.toPx()))
            drawOval(Color(0xFF66BB6A), Offset(c.x - w * 0.36f, c.y - h * 0.46f), Size(w * 0.36f, h * 0.48f))
            drawCircle(Color(0xFFD7CCC8), h * 0.36f, Offset(c.x + w * 0.37f, c.y))
        }
    }
}

private fun DrawScope.drawSwimmingTadpole(
    center: Offset,
    tailPhase: Float,
    bankDeg: Float,
    isHurtBlink: Boolean,
    comboLevel: Int,
    hasShield: Boolean,
    isBoosted: Boolean,
    bodyTint: Color,
    finPath: Path,
    tailPath: Path
) {
    val alpha = if (isHurtBlink) 0.45f else 1f
    val r = 16.5.dp.toPx()
    val tailWag = sin(tailPhase) * 9.dp.toPx()

    if (comboLevel >= 3 || isBoosted) {
        val wakeColor = if (isBoosted) Color(0xFFFFF0A8) else FrogGold
        drawOval(
            brush = Brush.verticalGradient(listOf(wakeColor.copy(alpha = 0.50f * alpha), Color.Transparent), center.y + r * 0.4f, center.y + r * 3.8f),
            topLeft = Offset(center.x - r * 0.95f, center.y + r * 0.3f),
            size = Size(r * 1.9f, r * 3.6f)
        )
    }

    if (hasShield) {
        drawCircle(SkyCerulean.copy(alpha = 0.24f), r * 1.8f, center)
        drawCircle(Color(0xFF8BE2FF), r * 1.8f, center, style = Stroke(width = 2.6.dp.toPx()))
    }

    rotate(degrees = bankDeg, pivot = center) {
        finPath.reset()
        finPath.moveTo(center.x - r * 0.44f, center.y + r * 0.55f)
        finPath.quadraticTo(center.x + tailWag * 0.7f - r * 0.14f, center.y + r * 1.45f, center.x + tailWag, center.y + r * 2.30f)
        finPath.quadraticTo(center.x + tailWag * 0.5f + r * 0.34f, center.y + r * 1.45f, center.x + r * 0.44f, center.y + r * 0.55f)
        finPath.close()
        drawPath(finPath, color = bodyTint.copy(alpha = 0.42f * alpha))

        tailPath.reset()
        tailPath.moveTo(center.x - r * 0.30f, center.y + r * 0.55f)
        tailPath.quadraticTo(center.x + tailWag * 0.6f, center.y + r * 1.35f, center.x + tailWag, center.y + r * 2.12f)
        tailPath.quadraticTo(center.x + tailWag * 0.4f + r * 0.22f, center.y + r * 1.35f, center.x + r * 0.30f, center.y + r * 0.55f)
        tailPath.close()
        drawPath(tailPath, color = bodyTint.copy(alpha = alpha))

        drawOval(
            brush = Brush.radialGradient(
                listOf(bodyTint.copy(alpha = alpha), Color(0xFF0B5C35).copy(alpha = alpha)),
                Offset(center.x - r * 0.25f, center.y - r * 0.30f),
                r * 1.35f
            ),
            topLeft = Offset(center.x - r * 0.88f, center.y - r * 0.96f),
            size = Size(r * 1.76f, r * 1.90f)
        )
        drawOval(Color(0xFF0A472A).copy(alpha = 0.72f * alpha), Offset(center.x - r * 0.88f, center.y - r * 0.96f), Size(r * 1.76f, r * 1.90f), style = Stroke(1.6.dp.toPx()))
        drawOval(Color.White.copy(alpha = 0.42f * alpha), Offset(center.x - r * 0.50f, center.y - r * 0.74f), Size(r * 0.80f, r * 0.52f))

        val eyeY = center.y - r * 0.36f
        val eyeOffsetX = r * 0.36f
        drawCircle(Color.White.copy(alpha = alpha), r * 0.29f, Offset(center.x - eyeOffsetX, eyeY))
        drawCircle(Color.White.copy(alpha = alpha), r * 0.29f, Offset(center.x + eyeOffsetX, eyeY))
        drawCircle(InkCharcoal.copy(alpha = alpha), r * 0.15f, Offset(center.x - eyeOffsetX, eyeY - r * 0.06f))
        drawCircle(InkCharcoal.copy(alpha = alpha), r * 0.15f, Offset(center.x + eyeOffsetX, eyeY - r * 0.06f))
    }
}
