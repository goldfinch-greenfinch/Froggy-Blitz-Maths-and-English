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
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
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
import com.example.domain.frog.EquippedAccessories
import com.example.domain.frog.FrogAppearance
import com.example.domain.gamification.ActiveFly
import com.example.domain.gamification.FlyFrenzyEngine
import com.example.domain.gamification.FlyFrenzyResult
import com.example.domain.gamification.FlyType
import com.example.domain.gamification.PondBiome
import com.example.domain.gamification.WorldEncounter
import com.example.ui.theme.FrogGold
import com.example.ui.theme.GentleCoral
import com.example.ui.theme.GentleCoralOnSoft
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.SkyCerulean
import com.example.ui.theme.SproutEmerald
import com.example.ui.theme.SproutEmeraldOnSoft
import com.example.ui.theme.SproutEmeraldSoft
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.SunnyAmberOnSoft
import com.example.ui.theme.SunnyAmberSoft
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private enum class FlyFrenzyPhase {
    READY,
    COUNTDOWN,
    PLAYING,
    PAUSED,
    FINISHED
}

private data class TongueSnapEffect(
    val targetX: Float,
    val targetY: Float,
    val hit: Boolean,
    val caughtType: FlyType? = null,
    val ageSec: Float = 0f,
    val durationSec: Float = 0.22f
)

private data class FlyCatchPopup(
    val id: Int,
    val x: Float,
    val y: Float,
    val label: String,
    val isGold: Boolean,
    val isFrost: Boolean,
    val isPenalty: Boolean,
    val ageSec: Float = 0f,
    val durationSec: Float = 0.68f
)

/**
 * Mutable frame-loop container so 60fps fly/tongue updates redraw only the Canvas rather than
 * replacing state lists and recomposing the entire overlay card (#35).
 */
private class FlyFrenzySimState {
    var flies: List<ActiveFly> = FlyFrenzyEngine.createInitialFlies()
    var nextFlyId: Int = FlyFrenzyEngine.INITIAL_FLIES_COUNT + 1
    var tongueEffect: TongueSnapEffect? = null
    var popups: List<FlyCatchPopup> = emptyList()
    var nextPopupId: Int = 1
    var gulpAgeSec: Float = 1f
    var spawnAccum: Float = 0f
}

/**
 * Computes the exact live pixel anchor of the frog's mouth inside the Fly Frenzy arena,
 * matching [ModularFrogCanvas]'s internal `oy`, breathing/hop bob, head tilt, and foot-pivot scaling
 * so the snapping tongue always emerges squarely from the frog's mouth—never its forehead or eyes.
 */
internal fun computeFlyFrenzyMouthOrigin(
    frogLeftPx: Float,
    frogTopPx: Float,
    frogSizePx: Float,
    anim: FrogAnimationState = FrogAnimationState.STATIC
): Offset {
    val s = frogSizePx
    val oy = 0.036f * s
    val cx = 0.50f * s
    val dy = (anim.bobOffsetFrac + anim.equipBounceY) * s
    val neckY = oy + dy + 0.515f * s
    val mouthLocalY = oy + dy + 0.484f * s

    val relY = mouthLocalY - neckY
    val tiltRad = anim.headTiltDeg * (PI / 180.0)
    val tiltedX = cx - (sin(tiltRad) * relY).toFloat()
    val tiltedY = neckY + (cos(tiltRad) * relY).toFloat()

    val footPivotY = oy + 0.835f * s
    val rigScaleX = anim.equipScale * anim.breathScaleX
    val rigScaleY = anim.equipScale * anim.breathScaleY
    val scaledX = cx + (tiltedX - cx) * rigScaleX
    val scaledY = footPivotY + (tiltedY - footPivotY) * rigScaleY

    return Offset(
        x = frogLeftPx + scaledX,
        y = frogTopPx + scaledY
    )
}

/**
 * Interactive fast-reflex Fly Frenzy encounter!
 * Features biome-harmonized backdrop, 3-2-1-GO countdown, pause/auto-pause, haptics, combo streaks,
 * Frost Chill slow-mo flies, decoy Bumblebees, miniature fly sprite on the retracting tongue,
 * frog gulp reaction, hoisted Canvas paths, and responsive tablet sizing.
 */
@Composable
fun FlyFrenzyEncounterOverlay(
    encounter: WorldEncounter.FlyFrenzy,
    frogAppearance: FrogAppearance,
    equippedAccessories: EquippedAccessories,
    onFlyCaughtSound: (Int) -> Unit,
    onFinish: (FlyFrenzyResult) -> Unit,
    onContinue: () -> Unit
) {
    val haptics = rememberFroggyHaptics()
    val soundHooks = LocalMiniGameSounds.current
    val activeBiome = LocalActivePondBiome.current
    val reducedMotion = LocalReducedMotion.current

    var phase by remember {
        mutableStateOf(if (encounter.isFinished) FlyFrenzyPhase.FINISHED else FlyFrenzyPhase.READY)
    }
    var countdownValue by remember { mutableIntStateOf(3) }
    var remainingSec by remember { mutableFloatStateOf(FlyFrenzyEngine.ROUND_DURATION_SECONDS) }
    var slowMoRemainingSec by remember { mutableFloatStateOf(0f) }
    var caughtByType by remember { mutableStateOf<Map<FlyType, Int>>(encounter.caughtByType) }
    var liveStars by remember { mutableIntStateOf(encounter.starsEarned) }
    var liveCaught by remember { mutableIntStateOf(encounter.fliesCaught) }
    var currentCombo by remember { mutableIntStateOf(0) }
    var bestCombo by remember { mutableIntStateOf(0) }
    var frogHopTrigger by remember { mutableIntStateOf(0) }
    var hasReportedFinish by remember { mutableStateOf(encounter.isFinished) }
    var frameTick by remember { mutableIntStateOf(0) }
    var popupTick by remember { mutableIntStateOf(0) }

    val sim = remember { FlyFrenzySimState() }

    // Hoisted reusable Path objects (#34)
    val tonguePath = remember { Path() }
    val highlightPath = remember { Path() }
    val hillsPath = remember { Path() }
    val reedPath = remember { Path() }

    val ambient = rememberInfiniteTransition(label = "fly_frenzy_ambient")
    val waterPhase by ambient.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(3000, easing = LinearEasing), RepeatMode.Restart),
        label = "pond_wave"
    )

    MiniGameLifecycleAutoPause(enabled = phase == FlyFrenzyPhase.PLAYING) {
        phase = FlyFrenzyPhase.PAUSED
    }

    BackHandler(enabled = phase == FlyFrenzyPhase.PLAYING || phase == FlyFrenzyPhase.PAUSED) {
        phase = if (phase == FlyFrenzyPhase.PLAYING) FlyFrenzyPhase.PAUSED else FlyFrenzyPhase.PLAYING
    }

    LaunchedEffect(encounter.isFinished) {
        if (encounter.isFinished) {
            phase = FlyFrenzyPhase.FINISHED
            hasReportedFinish = true
        }
    }

    // 3-2-1-GO! countdown (#9)
    LaunchedEffect(phase) {
        if (phase != FlyFrenzyPhase.COUNTDOWN) return@LaunchedEffect
        for (tick in listOf(3, 2, 1, 0)) {
            countdownValue = tick
            soundHooks.onCountdownTick(tick == 0)
            if (tick == 0) haptics.success() else haptics.tap()
            delay(if (tick == 0) 420L else 540L)
        }
        phase = FlyFrenzyPhase.PLAYING
    }

    // Frame-driven simulation loop while READY (preview buzz) or PLAYING (#35)
    LaunchedEffect(phase) {
        if (phase != FlyFrenzyPhase.READY && phase != FlyFrenzyPhase.PLAYING) return@LaunchedEffect
        var lastNanos = 0L

        while (phase == FlyFrenzyPhase.READY || phase == FlyFrenzyPhase.PLAYING) {
            withFrameNanos { frameNanos ->
                if (lastNanos == 0L) {
                    lastNanos = frameNanos
                    return@withFrameNanos
                }
                val dt = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = frameNanos

                val elapsed = (FlyFrenzyEngine.ROUND_DURATION_SECONDS - remainingSec).coerceAtLeast(0f)
                if (phase == FlyFrenzyPhase.PLAYING && slowMoRemainingSec > 0f) {
                    slowMoRemainingSec = (slowMoRemainingSec - dt).coerceAtLeast(0f)
                }
                val slowFactor = if (slowMoRemainingSec > 0f) FlyFrenzyEngine.SLOW_MO_FACTOR else 1f
                val stepSpeed = if (phase == FlyFrenzyPhase.READY) {
                    0.55f
                } else {
                    FlyFrenzyEngine.speedMultiplierForElapsed(elapsed) * slowFactor
                }

                var updatedFlies = FlyFrenzyEngine.stepFlies(sim.flies, dt, speedMultiplier = stepSpeed)
                sim.spawnAccum += dt
                val targetMax = if (phase == FlyFrenzyPhase.READY) 5 else FlyFrenzyEngine.maxActiveFliesForElapsed(elapsed)
                val spawnInterval = if (phase == FlyFrenzyPhase.READY) 0.72f else FlyFrenzyEngine.spawnIntervalForElapsed(elapsed)
                if (sim.spawnAccum >= spawnInterval && updatedFlies.size < targetMax) {
                    sim.spawnAccum = 0f
                    updatedFlies = updatedFlies + FlyFrenzyEngine.spawnFly(id = sim.nextFlyId++)
                }
                sim.flies = updatedFlies

                sim.tongueEffect = sim.tongueEffect?.let { eff ->
                    val nextAge = eff.ageSec + dt
                    if (nextAge >= eff.durationSec) null else eff.copy(ageSec = nextAge)
                }
                if (sim.gulpAgeSec < 0.45f) {
                    sim.gulpAgeSec = (sim.gulpAgeSec + dt).coerceAtMost(0.45f)
                }
                if (sim.popups.isNotEmpty()) {
                    sim.popups = sim.popups.mapNotNull { p ->
                        val nextAge = p.ageSec + dt
                        if (nextAge >= p.durationSec) null else p.copy(ageSec = nextAge)
                    }
                    popupTick++
                }
                frameTick++

                if (phase == FlyFrenzyPhase.PLAYING) {
                    val nextRemaining = (remainingSec - dt).coerceAtLeast(0f)
                    remainingSec = nextRemaining
                    if (nextRemaining <= 0f) {
                        phase = FlyFrenzyPhase.FINISHED
                        sim.flies = emptyList()
                        if (!hasReportedFinish) {
                            hasReportedFinish = true
                            val result = FlyFrenzyEngine.calculateResult(caughtByType, bestCombo = bestCombo)
                            onFinish(result)
                        }
                    }
                }
            }
        }
    }

    val isUrgent = phase == FlyFrenzyPhase.PLAYING && remainingSec <= 3.5f
    val elapsedForHud = (FlyFrenzyEngine.ROUND_DURATION_SECONDS - remainingSec).coerceAtLeast(0f)
    val liveSpeedMultiplier = FlyFrenzyEngine.speedMultiplierForElapsed(elapsedForHud)
    val frenzyHeat = if (phase == FlyFrenzyPhase.PLAYING) {
        ((liveSpeedMultiplier - 1.15f) / 0.75f).coerceIn(0f, 1f)
    } else 0f
    val displayStars = if (encounter.isFinished) encounter.starsEarned else liveStars
    val displayCaught = if (encounter.isFinished) encounter.fliesCaught else liveCaught
    val displayByType = if (encounter.isFinished) encounter.caughtByType else caughtByType
    val displayBest = maxOf(encounter.bestScore, displayStars)
    val timerFraction = (remainingSec / FlyFrenzyEngine.ROUND_DURATION_SECONDS).coerceIn(0f, 1f)
    val secondsDisplay = ceil(remainingSec.toDouble()).toInt().coerceAtLeast(0)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF06251F).copy(alpha = 0.80f))
            .safeDrawingPadding()
            .testTag("fly_frenzy_encounter_overlay"),
        contentAlignment = Alignment.Center
    ) {
        MiniGameResponsiveShell(modifier = Modifier.fillMaxSize()) { arenaHeight, cardMaxWidth ->
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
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
                            slowMoRemainingSec > 0f -> SkyCerulean
                            isUrgent -> GentleCoral
                            else -> SproutEmerald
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
                            Spacer(modifier = Modifier.width(48.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = SproutEmeraldSoft,
                                border = BorderStroke(1.3.dp, SproutEmerald)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.BugReport,
                                        contentDescription = null,
                                        tint = SproutEmeraldOnSoft,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.fly_frenzy_badge),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = SproutEmeraldOnSoft
                                    )
                                }
                            }
                            if (phase == FlyFrenzyPhase.PLAYING) {
                                MiniGamePauseButton(onClick = { phase = FlyFrenzyPhase.PAUSED })
                            } else {
                                Spacer(modifier = Modifier.width(48.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = stringResource(R.string.fly_frenzy_title),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        // Fly Legend Row (includes Frost Chill + Bee decoy hint)
                        Text(
                            text = stringResource(R.string.fly_frenzy_legend),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Live Timer + Score HUD Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isUrgent) Color(0xFFFFECE9) else SunnyAmberSoft,
                                border = BorderStroke(1.4.dp, if (isUrgent) GentleCoral else SunnyAmber),
                                modifier = Modifier.testTag("fly_frenzy_timer_chip")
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
                                color = when {
                                    slowMoRemainingSec > 0f -> SkyCerulean
                                    isUrgent -> GentleCoral
                                    else -> SproutEmerald
                                },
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
                                modifier = Modifier.testTag("fly_frenzy_score_chip")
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

                        // Interactive Pond & Sky Fly-Catching Arena (#36 responsive height)
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = Color(0xFF0E4D52),
                            border = BorderStroke(
                                2.5.dp,
                                when {
                                    slowMoRemainingSec > 0f -> SkyCerulean.copy(alpha = 0.85f)
                                    frenzyHeat > 0.5f -> SunnyAmber.copy(alpha = 0.85f)
                                    else -> Color(activeBiome.accentHex).copy(alpha = 0.65f)
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(arenaHeight)
                                .testTag("fly_frenzy_arena")
                        ) {
                            BoxWithConstraints(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(24.dp))
                                    .pointerInput(phase) {
                                        if (phase != FlyFrenzyPhase.PLAYING) return@pointerInput
                                        awaitEachGesture {
                                            val down = awaitFirstDown(requireUnconsumed = false)
                                            val w = size.width.toFloat().coerceAtLeast(1f)
                                            val h = size.height.toFloat().coerceAtLeast(1f)
                                            val tapX = (down.position.x / w).coerceIn(0f, 1f)
                                            val tapY = (down.position.y / h).coerceIn(0f, 1f)

                                            val hit = FlyFrenzyEngine.tryCatchFlyAt(
                                                flies = sim.flies,
                                                tapX = tapX,
                                                tapY = tapY
                                            )
                                            if (hit != null) {
                                                val caught = hit.caughtFly
                                                sim.flies = hit.remainingFlies
                                                val nextCount = (caughtByType[caught.type] ?: 0) + 1
                                                caughtByType = caughtByType + (caught.type to nextCount)
                                                frogHopTrigger += 1
                                                sim.gulpAgeSec = 0f

                                                if (caught.type.isHazardDecoy) {
                                                    currentCombo = 0
                                                    liveStars = (liveStars + caught.type.starValue).coerceAtLeast(0)
                                                    haptics.errorBump()
                                                    soundHooks.onHopSplash()
                                                    sim.popups = sim.popups + FlyCatchPopup(
                                                        id = sim.nextPopupId++,
                                                        x = caught.x,
                                                        y = caught.y,
                                                        label = "Buzz! ${caught.type.starValue}★",
                                                        isGold = false,
                                                        isFrost = false,
                                                        isPenalty = true
                                                    )
                                                } else {
                                                    currentCombo += 1
                                                    if (currentCombo > bestCombo) bestCombo = currentCombo
                                                    liveCaught += 1
                                                    liveStars += caught.type.starValue
                                                    if (caught.type.isSlowMoPowerUp) {
                                                        slowMoRemainingSec = FlyFrenzyEngine.SLOW_MO_DURATION_SEC
                                                        haptics.success()
                                                    } else if (caught.type == FlyType.ROYAL_GOLD_FLY) {
                                                        haptics.success()
                                                    } else {
                                                        haptics.tap()
                                                    }
                                                    sim.popups = sim.popups + FlyCatchPopup(
                                                        id = sim.nextPopupId++,
                                                        x = caught.x,
                                                        y = caught.y,
                                                        label = if (caught.type.isSlowMoPowerUp) {
                                                            "❄ +${caught.type.starValue}★"
                                                        } else {
                                                            "+${caught.type.starValue} ★"
                                                        },
                                                        isGold = caught.type == FlyType.ROYAL_GOLD_FLY,
                                                        isFrost = caught.type.isSlowMoPowerUp,
                                                        isPenalty = false
                                                    )
                                                    onFlyCaughtSound(caught.type.starValue)
                                                }
                                                sim.tongueEffect = TongueSnapEffect(
                                                    targetX = caught.x,
                                                    targetY = caught.y,
                                                    hit = !caught.type.isHazardDecoy,
                                                    caughtType = caught.type
                                                )
                                                popupTick++
                                                frameTick++
                                            } else {
                                                currentCombo = 0
                                                haptics.tap()
                                                sim.tongueEffect = TongueSnapEffect(
                                                    targetX = tapX,
                                                    targetY = tapY.coerceAtMost(0.74f),
                                                    hit = false,
                                                    durationSec = 0.16f
                                                )
                                                frameTick++
                                            }
                                        }
                                    }
                            ) {
                                val density = LocalDensity.current
                                val arenaW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
                                val arenaH = constraints.maxHeight.toFloat().coerceAtLeast(1f)
                                val frogSizeDp = (arenaHeight * 0.31f).coerceIn(78.dp, 98.dp)
                                val frogSizePx = with(density) { frogSizeDp.toPx() }
                                val frogLeftPx = (arenaW - frogSizePx) * 0.5f
                                val frogTopPx = (arenaH - frogSizePx - with(density) { 2.dp.toPx() })
                                    .coerceAtLeast(arenaH * 0.65f)

                                val frogAnimDriver = rememberFrogAnimationDriver(
                                    animateIdle = !reducedMotion,
                                    reactionKey = Triple(frogAppearance, equippedAccessories, frogHopTrigger)
                                )

                                // Layer 1: Biome-harmonized sky, frenzy heat shift, pond, reeds, & flies (#31, #34, #35)
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val _tick = frameTick
                                    drawFlyArenaBackdrop(
                                        waterPhase = if (reducedMotion) 0f else waterPhase,
                                        biome = activeBiome,
                                        frenzyHeat = frenzyHeat,
                                        isSlowMo = slowMoRemainingSec > 0f,
                                        hillsPath = hillsPath,
                                        reedPath = reedPath
                                    )
                                    for (fly in sim.flies) {
                                        drawBuzzingFly(
                                            center = Offset(fly.x * size.width, fly.y * size.height),
                                            fly = fly
                                        )
                                    }
                                    if (_tick < 0) Unit
                                }

                                // Layer 2: Player's custom Frog seated on the lily pad with brief gulp puff (#12)
                                val gulpPulse = if (sim.gulpAgeSec < 0.28f) {
                                    sin((sim.gulpAgeSec / 0.28f) * PI).toFloat() * 0.08f
                                } else 0f
                                Box(
                                    modifier = Modifier
                                        .offset {
                                            IntOffset(
                                                x = frogLeftPx.roundToInt(),
                                                y = frogTopPx.roundToInt()
                                            )
                                        }
                                        .size(frogSizeDp)
                                        .graphicsLayer {
                                            scaleX = 1f + gulpPulse
                                            scaleY = 1f - gulpPulse * 0.5f
                                        }
                                ) {
                                    ModularFrogCanvas(
                                        appearance = frogAppearance,
                                        equipped = equippedAccessories,
                                        modifier = Modifier.fillMaxSize(),
                                        showLilyPad = true,
                                        animateIdle = !reducedMotion,
                                        hopTrigger = frogHopTrigger,
                                        externalAnimDriver = frogAnimDriver
                                    )
                                }

                                // Layer 3: Elastic tongue + miniature caught fly sprite (#12, #34)
                                Canvas(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .testTag("fly_frenzy_tongue_layer")
                                ) {
                                    val _tick = frameTick
                                    val eff = sim.tongueEffect ?: return@Canvas
                                    val progress = (eff.ageSec / eff.durationSec).coerceIn(0f, 1f)
                                    val extend = sin(progress * PI).toFloat().coerceIn(0f, 1f)
                                    val anim = frogAnimDriver.currentState()
                                    val origin = computeFlyFrenzyMouthOrigin(
                                        frogLeftPx = frogLeftPx,
                                        frogTopPx = frogTopPx,
                                        frogSizePx = frogSizePx,
                                        anim = anim
                                    )
                                    val target = Offset(eff.targetX * size.width, eff.targetY * size.height)
                                    val tip = Offset(
                                        x = origin.x + (target.x - origin.x) * extend,
                                        y = origin.y + (target.y - origin.y) * extend
                                    )

                                    val mouthOpen = (extend * 1.35f).coerceIn(0.28f, 1f)
                                    val mouthW = frogSizePx * 0.165f * mouthOpen
                                    val mouthH = frogSizePx * 0.095f * mouthOpen
                                    drawOval(
                                        color = Color(0xFF5E1228),
                                        topLeft = Offset(origin.x - mouthW * 0.5f, origin.y - mouthH * 0.5f),
                                        size = Size(mouthW, mouthH)
                                    )
                                    drawOval(
                                        color = Color(0xFF16241D),
                                        topLeft = Offset(origin.x - mouthW * 0.5f, origin.y - mouthH * 0.5f),
                                        size = Size(mouthW, mouthH),
                                        style = Stroke(width = 1.4.dp.toPx())
                                    )

                                    val dx = tip.x - origin.x
                                    val whipBend = (1f - extend) * 8.dp.toPx() * (if (dx >= 0f) -1f else 1f)
                                    val control = Offset(
                                        x = (origin.x + tip.x) * 0.5f + whipBend * 0.35f,
                                        y = (origin.y + tip.y) * 0.5f - kotlin.math.abs(dx) * 0.05f
                                    )
                                    tonguePath.reset()
                                    tonguePath.moveTo(origin.x, origin.y)
                                    tonguePath.quadraticTo(control.x, control.y, tip.x, tip.y)
                                    drawPath(
                                        path = tonguePath,
                                        color = Color(0xFFC22D58),
                                        style = Stroke(width = 7.8.dp.toPx(), cap = StrokeCap.Round)
                                    )
                                    drawPath(
                                        path = tonguePath,
                                        color = Color(0xFFFF7A9B),
                                        style = Stroke(width = 4.8.dp.toPx(), cap = StrokeCap.Round)
                                    )

                                    highlightPath.reset()
                                    highlightPath.moveTo(origin.x, origin.y - 1.dp.toPx())
                                    highlightPath.quadraticTo(
                                        control.x,
                                        control.y - 1.3.dp.toPx(),
                                        tip.x,
                                        tip.y - 1.dp.toPx()
                                    )
                                    drawPath(
                                        path = highlightPath,
                                        color = Color(0xFFFFC2D4).copy(alpha = 0.78f),
                                        style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
                                    )

                                    val tipR = if (eff.hit) 6.6.dp.toPx() else 4.8.dp.toPx()
                                    drawCircle(Color(0xFFC22D58), tipR + 1.2.dp.toPx(), tip)
                                    drawCircle(Color(0xFFFF668B), tipR, tip)
                                    drawCircle(
                                        color = Color.White.copy(alpha = 0.72f),
                                        radius = tipR * 0.32f,
                                        center = Offset(tip.x - tipR * 0.28f, tip.y - tipR * 0.28f)
                                    )

                                    // Actual miniature fly sprite stuck to retracting tongue tip (#12)!
                                    if (eff.caughtType != null && progress >= 0.40f) {
                                        drawCaughtFlyOnTongue(tip = tip, type = eff.caughtType)
                                    }

                                    if (eff.hit && progress < 0.75f) {
                                        val burstP = (progress / 0.75f).coerceIn(0f, 1f)
                                        val burstAlpha = (1f - burstP).coerceIn(0f, 1f)
                                        val burstColor = if (eff.caughtType?.isSlowMoPowerUp == true) SkyCerulean else FrogGold
                                        drawCircle(
                                            color = burstColor.copy(alpha = burstAlpha * 0.75f),
                                            radius = (6f + burstP * 22f).dp.toPx(),
                                            center = target,
                                            style = Stroke(width = 2.dp.toPx())
                                        )
                                        for (s in 0 until 6) {
                                            val ang = s * (PI / 3.0) + burstP * 0.35
                                            val dist = (8f + burstP * 26f).dp.toPx()
                                            val sparkleCenter = Offset(
                                                target.x + (cos(ang) * dist).toFloat(),
                                                target.y + (sin(ang) * dist).toFloat()
                                            )
                                            drawFourPointSparkle(
                                                center = sparkleCenter,
                                                r = (4.5f * burstAlpha + 1.5f).dp.toPx(),
                                                color = if (s % 2 == 0) burstColor.copy(alpha = burstAlpha)
                                                else Color.White.copy(alpha = burstAlpha)
                                            )
                                        }
                                    } else if (!eff.hit && progress in 0.30f..0.88f) {
                                        val missP = ((progress - 0.30f) / 0.58f).coerceIn(0f, 1f)
                                        val missColor = if (eff.caughtType?.isHazardDecoy == true) GentleCoral else Color.White
                                        drawCircle(
                                            color = missColor.copy(alpha = (1f - missP) * 0.65f),
                                            radius = (5f + missP * 16f).dp.toPx(),
                                            center = target,
                                            style = Stroke(width = 2.dp.toPx())
                                        )
                                    }
                                    if (_tick < 0) Unit
                                }

                                // Floating popups (#35: reads popupTick)
                                if (popupTick >= 0) {
                                    sim.popups.forEach { popup ->
                                        val p = (popup.ageSec / popup.durationSec).coerceIn(0f, 1f)
                                        val risePx = with(density) { (30.dp * p).toPx() }
                                        val fadeAlpha = (1f - p * p).coerceIn(0f, 1f)
                                        val popScale = if (p < 0.2f) 0.75f + (p / 0.2f) * 0.32f else 1.07f - p * 0.10f
                                        val pillHalfW = with(density) { 30.dp.toPx() }
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = when {
                                                popup.isPenalty -> Color(0xFFFFE5E2)
                                                popup.isFrost -> Color(0xFFDDF5FF)
                                                popup.isGold -> FrogGold
                                                else -> Color(0xFFFFF5D6)
                                            },
                                            border = BorderStroke(
                                                1.3.dp,
                                                when {
                                                    popup.isPenalty -> GentleCoral
                                                    popup.isFrost -> SkyCerulean
                                                    else -> SunnyAmber
                                                }
                                            ),
                                            shadowElevation = 3.dp,
                                            modifier = Modifier
                                                .offset {
                                                    IntOffset(
                                                        x = (popup.x * arenaW - pillHalfW).roundToInt()
                                                            .coerceIn(8, (arenaW - pillHalfW * 2.1f).roundToInt().coerceAtLeast(8)),
                                                        y = (popup.y * arenaH - with(density) { 18.dp.toPx() } - risePx).roundToInt().coerceAtLeast(6)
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
                                                color = if (popup.isPenalty) GentleCoralOnSoft else InkCharcoal,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }

                                // Top-left HUD chips: Slow-Mo / Combo / Speed Multiplier
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (phase == FlyFrenzyPhase.PLAYING && slowMoRemainingSec > 0f) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = SkyCerulean.copy(alpha = 0.90f),
                                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.85f))
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                Icon(Icons.Filled.AcUnit, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                                                Text(
                                                    text = stringResource(R.string.mini_game_slow_mo),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = Color.White
                                                )
                                            }
                                        }
                                    } else if (phase == FlyFrenzyPhase.PLAYING && liveSpeedMultiplier >= 1.15f) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (liveSpeedMultiplier >= 1.55f) GentleCoral.copy(alpha = 0.90f) else Color(0xFF06251F).copy(alpha = 0.76f),
                                            border = BorderStroke(1.dp, if (liveSpeedMultiplier >= 1.55f) Color.White.copy(alpha = 0.85f) else SunnyAmber),
                                            modifier = Modifier.testTag("fly_frenzy_speed_badge")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                Icon(Icons.Filled.Bolt, contentDescription = null, tint = if (liveSpeedMultiplier >= 1.55f) Color.White else FrogGold, modifier = Modifier.size(13.dp))
                                                Text(
                                                    text = "${String.format(Locale.US, "%.1f", liveSpeedMultiplier)}×",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = Color.White
                                                )
                                            }
                                        }
                                    }
                                    if (phase == FlyFrenzyPhase.PLAYING && currentCombo >= 3) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = FrogGold,
                                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.85f))
                                        ) {
                                            Text(
                                                text = stringResource(R.string.fly_frenzy_combo_label, currentCombo),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = InkCharcoal,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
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

                                if (phase == FlyFrenzyPhase.READY) {
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = Color(0xFF0A2A27).copy(alpha = 0.80f),
                                        border = BorderStroke(1.5.dp, Color(0xFF7BE8E0)),
                                        modifier = Modifier
                                            .align(Alignment.TopCenter)
                                            .padding(horizontal = 16.dp, vertical = 14.dp)
                                    ) {
                                        Text(
                                            text = stringResource(R.string.fly_frenzy_intro_hint),
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                        )
                                    }
                                }

                                if (phase == FlyFrenzyPhase.COUNTDOWN) {
                                    MiniGameCountdownOverlay(countdownValue = countdownValue)
                                }
                            }
                        }

                        // Result summary card (#32 medals & proximity bar)
                        AnimatedVisibility(
                            visible = phase == FlyFrenzyPhase.FINISHED,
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
                                        .testTag("fly_frenzy_result_card")
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        if (encounter.isNewHighScore) {
                                            NewHighScoreBadge(modifier = Modifier.testTag("fly_frenzy_new_high_badge"))
                                        }
                                        Text(
                                            text = if (displayStars > 0) {
                                                stringResource(R.string.fly_frenzy_time_up)
                                            } else {
                                                stringResource(R.string.fly_frenzy_none_caught)
                                            },
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (displayStars > 0) SunnyAmberOnSoft else GentleCoralOnSoft,
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = "$displayCaught flies eaten  •  +$displayStars Gold Stars!",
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
                                            bronze = 12,
                                            silver = 22,
                                            gold = 34,
                                            crown = 48
                                        )
                                        if (displayByType.isNotEmpty()) {
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                FlyType.entries.forEach { type ->
                                                    val count = displayByType[type] ?: 0
                                                    if (count > 0) {
                                                        Surface(
                                                            shape = RoundedCornerShape(10.dp),
                                                            color = Color.White.copy(alpha = 0.85f),
                                                            border = BorderStroke(1.dp, SunnyAmber.copy(alpha = 0.6f))
                                                        ) {
                                                            Text(
                                                                text = if (type.isHazardDecoy) {
                                                                    "${count}× Bee"
                                                                } else {
                                                                    "${count}× (${type.starValue}★)"
                                                                },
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
                            FlyFrenzyPhase.READY -> {
                                Button(
                                    onClick = {
                                        remainingSec = FlyFrenzyEngine.ROUND_DURATION_SECONDS
                                        slowMoRemainingSec = 0f
                                        sim.flies = FlyFrenzyEngine.createInitialFlies()
                                        sim.nextFlyId = FlyFrenzyEngine.INITIAL_FLIES_COUNT + 1
                                        sim.popups = emptyList()
                                        sim.tongueEffect = null
                                        caughtByType = emptyMap()
                                        liveStars = 0
                                        liveCaught = 0
                                        currentCombo = 0
                                        bestCombo = 0
                                        haptics.tap()
                                        phase = FlyFrenzyPhase.COUNTDOWN
                                    },
                                    shape = RoundedCornerShape(20.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = SproutEmerald),
                                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 54.dp)
                                        .testTag("fly_frenzy_start_button")
                                ) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.fly_frenzy_start_cta),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                }
                            }
                            FlyFrenzyPhase.COUNTDOWN, FlyFrenzyPhase.PLAYING, FlyFrenzyPhase.PAUSED -> {
                                Text(
                                    text = "Quick! Tap flies & frost bugs — avoid bees! ($displayCaught eaten)",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = SproutEmerald,
                                    textAlign = TextAlign.Center
                                )
                            }
                            FlyFrenzyPhase.FINISHED -> {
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
                                        .testTag("fly_frenzy_continue_button")
                                ) {
                                    Text(
                                        text = stringResource(R.string.fly_frenzy_continue),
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

        if (phase == FlyFrenzyPhase.PAUSED) {
            MiniGamePauseOverlay(
                gameTitle = stringResource(R.string.fly_frenzy_title),
                onResume = { phase = FlyFrenzyPhase.PLAYING },
                onFinishEarly = {
                    phase = FlyFrenzyPhase.FINISHED
                    sim.flies = emptyList()
                    if (!hasReportedFinish) {
                        hasReportedFinish = true
                        onFinish(FlyFrenzyEngine.calculateResult(caughtByType, bestCombo = bestCombo))
                    }
                }
            )
        }
    }
}

private fun blendSkyColor(a: Color, b: Color, t: Float): Color {
    val k = t.coerceIn(0f, 1f)
    return Color(
        red = a.red + (b.red - a.red) * k,
        green = a.green + (b.green - a.green) * k,
        blue = a.blue + (b.blue - a.blue) * k,
        alpha = 1f
    )
}

private fun DrawScope.drawFlyArenaBackdrop(
    waterPhase: Float,
    biome: PondBiome,
    frenzyHeat: Float,
    isSlowMo: Boolean,
    hillsPath: Path,
    reedPath: Path
) {
    val waterTop = size.height * 0.72f
    val baseSkyTop = blendSkyColor(Color(biome.topBgHex), Color(0xFF72D6EC), 0.35f)
    val baseSkyBottom = blendSkyColor(Color(biome.midBgHex), Color(0xFFE7FAEA), 0.45f)
    val skyTop = when {
        isSlowMo -> blendSkyColor(baseSkyTop, Color(0xFF38BDF8), 0.38f)
        frenzyHeat > 0f -> blendSkyColor(baseSkyTop, Color(0xFFFFB703), frenzyHeat * 0.35f)
        else -> baseSkyTop
    }
    val skyBottom = when {
        isSlowMo -> blendSkyColor(baseSkyBottom, Color(0xFFD6F5FF), 0.42f)
        frenzyHeat > 0f -> blendSkyColor(baseSkyBottom, Color(0xFFFFE0A3), frenzyHeat * 0.35f)
        else -> baseSkyBottom
    }
    drawRect(
        brush = Brush.verticalGradient(colors = listOf(skyTop, skyBottom), startY = 0f, endY = waterTop),
        size = Size(size.width, waterTop)
    )

    // Glowing sun or moon matching biome backdrop
    val sunCenter = Offset(size.width * 0.14f, size.height * 0.16f)
    val orbColor = if (biome.isDarkBackdrop) Color(0xFFE0F2FE) else Color(0xFFFFFBE0)
    val orbGlow = if (biome.isDarkBackdrop) Color(biome.accentHex) else Color(0xFFFFE57F)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(orbColor.copy(alpha = 0.85f), orbGlow.copy(alpha = 0.28f), Color.Transparent),
            center = sunCenter,
            radius = 38.dp.toPx()
        ),
        radius = 38.dp.toPx(),
        center = sunCenter
    )
    drawCircle(color = orbColor, radius = 12.dp.toPx(), center = sunCenter)

    val cloudDrift = sin(waterPhase * 0.5f) * 8.dp.toPx()
    listOf(Triple(0.34f, 0.15f, 1.0f), Triple(0.74f, 0.20f, 0.82f)).forEach { (cxFrac, cyFrac, sc) ->
        val cx = size.width * cxFrac + cloudDrift * sc
        val cy = size.height * cyFrac
        val col = Color.White.copy(alpha = if (biome.isDarkBackdrop) 0.22f else 0.55f)
        drawOval(col, Offset(cx - 22.dp.toPx() * sc, cy - 7.dp.toPx() * sc), Size(44.dp.toPx() * sc, 14.dp.toPx() * sc))
        drawCircle(col, 9.dp.toPx() * sc, Offset(cx - 8.dp.toPx() * sc, cy - 5.dp.toPx() * sc))
        drawCircle(col, 11.dp.toPx() * sc, Offset(cx + 6.dp.toPx() * sc, cy - 6.dp.toPx() * sc))
    }

    // Hoisted hills path (#34)
    hillsPath.reset()
    hillsPath.moveTo(0f, waterTop)
    hillsPath.quadraticTo(size.width * 0.22f, waterTop - 26.dp.toPx(), size.width * 0.46f, waterTop - 8.dp.toPx())
    hillsPath.quadraticTo(size.width * 0.74f, waterTop - 28.dp.toPx(), size.width, waterTop - 6.dp.toPx())
    hillsPath.lineTo(size.width, waterTop)
    hillsPath.close()
    drawPath(hillsPath, color = blendSkyColor(Color(biome.midBgHex), Color(0xFF45B387), 0.5f).copy(alpha = 0.48f))

    // Pond water harmonized with biome (#31)
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(biome.midBgHex), Color(biome.bottomBgHex)),
            startY = waterTop,
            endY = size.height
        ),
        topLeft = Offset(0f, waterTop),
        size = Size(size.width, size.height - waterTop)
    )
    drawLine(
        color = Color(biome.accentHex).copy(alpha = 0.42f),
        start = Offset(0f, waterTop + 1.dp.toPx()),
        end = Offset(size.width, waterTop + 1.dp.toPx()),
        strokeWidth = 2.dp.toPx()
    )

    for (i in 0 until 5) {
        val sx = ((waterPhase * 18f + i * 82f) % (size.width + 64f)) - 32f
        val sy = waterTop + (size.height - waterTop) * (0.18f + i * 0.17f)
        drawLine(
            color = Color(0xFF9DF8F0).copy(alpha = 0.28f),
            start = Offset(sx, sy),
            end = Offset(sx + (24f + (i % 2) * 14f).dp.toPx(), sy),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
    }

    val sideBob = sin(waterPhase + 1.1f) * 1.5.dp.toPx()
    drawOval(
        color = Color(0xFF1E8755).copy(alpha = 0.85f),
        topLeft = Offset(size.width * 0.13f, waterTop + 12.dp.toPx() + sideBob),
        size = Size(34.dp.toPx(), 12.dp.toPx())
    )
    val lotusC = Offset(size.width * 0.13f + 16.dp.toPx(), waterTop + 15.dp.toPx() + sideBob)
    drawCircle(Color(0xFFFF85B3), 4.5.dp.toPx(), Offset(lotusC.x - 3.dp.toPx(), lotusC.y))
    drawCircle(Color(0xFFFF85B3), 4.5.dp.toPx(), Offset(lotusC.x + 3.dp.toPx(), lotusC.y))
    drawCircle(Color(0xFFFFC9DE), 4.5.dp.toPx(), Offset(lotusC.x, lotusC.y - 2.dp.toPx()))
    drawCircle(FrogGold, 2.dp.toPx(), lotusC)

    drawOval(
        color = Color(0xFF1E8755).copy(alpha = 0.80f),
        topLeft = Offset(size.width * 0.78f, waterTop + 16.dp.toPx() - sideBob),
        size = Size(30.dp.toPx(), 10.dp.toPx())
    )

    val reedColor = Color(0xFF196E4B).copy(alpha = 0.72f)
    val sway = sin(waterPhase) * 5.dp.toPx()
    listOf(0.05f, 0.10f, 0.90f, 0.95f).forEachIndexed { idx, xFrac ->
        val bx = size.width * xFrac
        val topY = size.height * (0.34f + (idx % 2) * 0.12f)
        val tipX = bx + sway * (if (idx % 2 == 0) 1f else 0.7f)
        reedPath.reset()
        reedPath.moveTo(bx, waterTop + 10.dp.toPx())
        reedPath.quadraticTo(bx + sway * 0.45f, (waterTop + topY) * 0.5f, tipX, topY)
        drawPath(reedPath, color = reedColor, style = Stroke(width = 3.6.dp.toPx(), cap = StrokeCap.Round))
        if (idx == 0 || idx == 3) {
            val headTop = topY + 6.dp.toPx()
            drawLine(Color(0xFF6D422A), Offset(tipX - sway * 0.15f, headTop), Offset(tipX - sway * 0.30f, headTop + 16.dp.toPx()), 7.dp.toPx(), StrokeCap.Round)
        }
    }
}

/**
 * Miniature winged insect drawn right onto the retracting tongue tip (#12).
 */
private fun DrawScope.drawCaughtFlyOnTongue(tip: Offset, type: FlyType) {
    val r = 5.5.dp.toPx()
    val wingCol = when (type) {
        FlyType.ICE_FLY -> Color(0xFFD6F5FF)
        FlyType.ROYAL_GOLD_FLY -> Color(0xFFFFFCE0)
        else -> Color(0xFFF0FAFF).copy(alpha = 0.9f)
    }
    drawOval(wingCol, Offset(tip.x - r * 1.1f, tip.y - r * 1.15f), Size(r * 1.05f, r * 0.65f))
    drawOval(wingCol, Offset(tip.x + r * 0.05f, tip.y - r * 1.15f), Size(r * 1.05f, r * 0.65f))
    val bodyCol = when (type) {
        FlyType.ICE_FLY -> Color(0xFF0EA5E9)
        FlyType.BUMBLEBEE -> Color(0xFFF59E0B)
        else -> Color(0xFF15181C)
    }
    drawOval(bodyCol, Offset(tip.x - r * 0.85f, tip.y - r * 0.52f), Size(r * 1.7f, r * 1.05f))
    if (type == FlyType.ROYAL_GOLD_FLY) {
        drawCircle(FrogGold, r * 0.38f, tip)
    } else if (type == FlyType.STRIPE_HOVERFLY || type == FlyType.BUMBLEBEE) {
        drawLine(if (type == FlyType.BUMBLEBEE) Color(0xFF1A1A1A) else SunnyAmber, Offset(tip.x, tip.y - r * 0.4f), Offset(tip.x, tip.y + r * 0.4f), 2.dp.toPx())
    }
}

private fun DrawScope.drawBuzzingFly(
    center: Offset,
    fly: ActiveFly
) {
    val r = fly.type.visualRadiusDp.dp.toPx()
    val facing = if (fly.vx >= 0f) 1f else -1f
    val wingFlap = sin(fly.ageSec * 48f + fly.bobPhase)

    for (t in 1..3) {
        val trailAlpha = (0.34f - t * 0.09f).coerceAtLeast(0.05f)
        val trailColor = when (fly.type) {
            FlyType.ROYAL_GOLD_FLY -> FrogGold
            FlyType.ICE_FLY -> SkyCerulean
            FlyType.BUMBLEBEE -> Color(0xFFFFD166)
            else -> Color.White
        }
        drawCircle(
            color = trailColor.copy(alpha = trailAlpha),
            radius = (2.2f - t * 0.45f).dp.toPx(),
            center = Offset(
                center.x - facing * (r * (0.95f + t * 0.62f)),
                center.y + sin(fly.ageSec * 14f - t * 0.8f) * 2.5.dp.toPx()
            )
        )
    }

    if (fly.type == FlyType.ROYAL_GOLD_FLY || fly.type == FlyType.ICE_FLY) {
        val auraColor = if (fly.type == FlyType.ICE_FLY) SkyCerulean else FrogGold
        drawCircle(
            brush = Brush.radialGradient(listOf(auraColor.copy(alpha = 0.45f), Color.Transparent), center, r * 1.65f),
            radius = r * 1.65f,
            center = center
        )
        drawCircle(auraColor.copy(alpha = 0.65f), r * 1.18f, center, style = Stroke(width = 1.5.dp.toPx()))
    }

    val wingColor = when (fly.type) {
        FlyType.ROYAL_GOLD_FLY -> Color(0xFFFFFCE0).copy(alpha = 0.92f)
        FlyType.ICE_FLY -> Color(0xFFE0F7FF).copy(alpha = 0.94f)
        FlyType.STRIPE_HOVERFLY -> Color(0xFFE0FAFF).copy(alpha = 0.90f)
        FlyType.BUMBLEBEE -> Color(0xFFFFF8DC).copy(alpha = 0.90f)
        FlyType.POND_FLY -> Color(0xFFF0FAFF).copy(alpha = 0.88f)
    }
    val wingEdge = if (fly.type == FlyType.ICE_FLY) Color(0xFF0EA5E9).copy(alpha = 0.7f) else Color(0xFF7DD3FC).copy(alpha = 0.55f)
    val wingLift = wingFlap * r * 0.38f
    val wingSize = Size(r * 0.94f, r * 0.58f)
    val backWingPos = Offset(center.x - r * 0.72f, center.y - r * 0.98f + wingLift)
    drawOval(wingColor, backWingPos, wingSize)
    drawOval(wingEdge, backWingPos, wingSize, style = Stroke(0.9.dp.toPx()))
    val frontWingPos = Offset(center.x - r * 0.12f, center.y - r * 1.04f - wingLift * 0.7f)
    drawOval(wingColor, frontWingPos, wingSize)
    drawOval(wingEdge, frontWingPos, wingSize, style = Stroke(0.9.dp.toPx()))

    val bodyW = r * 1.44f
    val bodyH = r * 0.94f
    val bodyColors = when (fly.type) {
        FlyType.ICE_FLY -> listOf(Color(0xFF38BDF8), Color(0xFF0369A1))
        FlyType.BUMBLEBEE -> listOf(Color(0xFFFFD166), Color(0xFFD97706))
        else -> listOf(Color(0xFF2B313B), Color(0xFF101317))
    }
    drawOval(
        brush = Brush.verticalGradient(bodyColors, center.y - bodyH * 0.5f, center.y + bodyH * 0.5f),
        topLeft = Offset(center.x - bodyW * 0.5f, center.y - bodyH * 0.5f),
        size = Size(bodyW, bodyH)
    )

    when (fly.type) {
        FlyType.STRIPE_HOVERFLY -> {
            drawLine(SunnyAmber, Offset(center.x - facing * r * 0.18f, center.y - r * 0.34f), Offset(center.x - facing * r * 0.18f, center.y + r * 0.34f), 2.4.dp.toPx(), StrokeCap.Round)
            drawLine(FrogGold, Offset(center.x - facing * r * 0.44f, center.y - r * 0.28f), Offset(center.x - facing * r * 0.44f, center.y + r * 0.28f), 2.dp.toPx(), StrokeCap.Round)
        }
        FlyType.BUMBLEBEE -> {
            // Bold black stripes + tiny red danger ring hint
            drawLine(Color(0xFF1A1A1A), Offset(center.x - facing * r * 0.12f, center.y - r * 0.40f), Offset(center.x - facing * r * 0.12f, center.y + r * 0.40f), 3.dp.toPx(), StrokeCap.Round)
            drawLine(Color(0xFF1A1A1A), Offset(center.x - facing * r * 0.44f, center.y - r * 0.30f), Offset(center.x - facing * r * 0.44f, center.y + r * 0.30f), 2.6.dp.toPx(), StrokeCap.Round)
            drawCircle(GentleCoral.copy(alpha = 0.55f), r * 1.15f, center, style = Stroke(width = 1.4.dp.toPx()))
        }
        FlyType.ICE_FLY -> {
            drawFourPointSparkle(center = center, r = r * 0.34f, color = Color.White)
        }
        FlyType.ROYAL_GOLD_FLY -> {
            drawOval(FrogGold, Offset(center.x - r * 0.32f, center.y - r * 0.30f), Size(r * 0.56f, r * 0.58f))
            drawCircle(Color.White.copy(alpha = 0.78f), r * 0.12f, Offset(center.x - r * 0.08f, center.y - r * 0.12f))
        }
        FlyType.POND_FLY -> {
            drawOval(Color(0xFF5A6B82).copy(alpha = 0.65f), Offset(center.x - r * 0.36f, center.y - r * 0.28f), Size(r * 0.52f, r * 0.22f))
        }
    }

    val headCenter = Offset(center.x + facing * r * 0.56f, center.y - r * 0.04f)
    drawCircle(Color(0xFF101215), r * 0.36f, headCenter)
    drawCircle(Color.White, r * 0.18f, Offset(headCenter.x + facing * r * 0.10f, headCenter.y - r * 0.08f))
    drawCircle(Color(0xFF101215), r * 0.09f, Offset(headCenter.x + facing * r * 0.14f, headCenter.y - r * 0.08f))
}
