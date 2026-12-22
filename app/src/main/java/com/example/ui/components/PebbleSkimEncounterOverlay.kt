package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.gamification.PebbleSkimEngine
import com.example.domain.gamification.PebbleSkimResult
import com.example.domain.gamification.SkimObjectKind
import com.example.domain.gamification.SkimPebble
import com.example.domain.gamification.WorldEncounter
import com.example.ui.theme.FrogGold
import com.example.ui.theme.SkyCerulean
import com.example.ui.theme.SproutEmerald
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

private enum class SkimPhase { READY, COUNTDOWN, PLAYING, PAUSED, FINISHED }

private data class SkimRippleRing(
    val x: Float,
    val y: Float,
    val life: Float = 1f,
    val accent: Color = Color.White,
    val maxDp: Float = 44f
)

private data class SkimParticle(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val color: Color,
    val life: Float = 1f
)

private data class SkimPopup(
    val x: Float,
    val y: Float,
    val text: String,
    val color: Color,
    val life: Float = 1f
)

@Composable
fun PebbleSkimEncounterOverlay(
    encounter: WorldEncounter.PebbleSkim,
    onSkipSound: (Int) -> Unit,
    onTargetHitSound: (Int) -> Unit,
    onReedBumpSound: () -> Unit,
    onFinish: (PebbleSkimResult) -> Unit,
    onContinue: () -> Unit
) {
    val haptics = rememberFroggyHaptics()
    val sounds = LocalMiniGameSounds.current
    val frogCtx = LocalMiniGameFrog.current
    val reducedMotion = LocalReducedMotion.current
    val density = LocalDensity.current

    var phase by remember {
        mutableStateOf(if (encounter.isFinished) SkimPhase.FINISHED else SkimPhase.READY)
    }
    var countdownValue by remember { mutableIntStateOf(3) }
    var pebblesLeft by remember { mutableIntStateOf(PebbleSkimEngine.TOTAL_PEBBLES) }
    var roundIndex by remember { mutableIntStateOf(0) }
    var windAccelX by remember { mutableFloatStateOf(0f) }
    var targets by remember { mutableStateOf(PebbleSkimEngine.generatePondTargets(0, Random.Default)) }
    var activePebble by remember { mutableStateOf<SkimPebble?>(null) }
    var pullDx by remember { mutableFloatStateOf(0f) }
    var pullDy by remember { mutableFloatStateOf(0f) }
    var isAiming by remember { mutableStateOf(false) }
    var hasShotOnce by remember { mutableStateOf(false) }
    var frogThrowTrigger by remember { mutableIntStateOf(0) }
    var canvasSize by remember { mutableStateOf(IntSize(1, 1)) }
    var elapsedSec by remember { mutableFloatStateOf(0f) }

    var liveStars by remember { mutableIntStateOf(encounter.starsEarned) }
    var targetsHit by remember { mutableIntStateOf(encounter.targetsHit) }
    var totalSkips by remember { mutableIntStateOf(encounter.totalSkips) }
    var bestShotSkips by remember { mutableIntStateOf(encounter.bestShotSkips) }
    var ripples by remember { mutableStateOf<List<SkimRippleRing>>(emptyList()) }
    var particles by remember { mutableStateOf<List<SkimParticle>>(emptyList()) }
    var popups by remember { mutableStateOf<List<SkimPopup>>(emptyList()) }
    var hasReportedFinish by remember { mutableStateOf(encounter.isFinished) }

    val starPath = remember { Path() }
    val aimDash = remember { PathEffect.dashPathEffect(floatArrayOf(9f, 9f), 0f) }

    val ambient = rememberInfiniteTransition(label = "pebble_skim_ambient")
    val wavePhase by ambient.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(3400, easing = LinearEasing), RepeatMode.Restart),
        label = "pond_wave"
    )

    fun spawnSplash(nx: Float, ny: Float, color: Color, count: Int = 10) {
        val fresh = (0 until count).map { i ->
            val a = i * (2f * PI.toFloat() / count) + Random.nextFloat() * 0.25f
            val s = 0.14f + Random.nextFloat() * 0.22f
            SkimParticle(nx, ny, cos(a) * s, sin(a) * s, color)
        }
        particles = (particles + fresh).takeLast(45)
    }

    fun completeGame() {
        if (hasReportedFinish) return
        hasReportedFinish = true
        phase = SkimPhase.FINISHED
        onFinish(
            PebbleSkimEngine.calculateResult(
                rawStars = liveStars,
                targetsHit = targetsHit,
                totalSkips = totalSkips,
                bestShotSkips = bestShotSkips
            )
        )
    }

    LaunchedEffect(encounter.isFinished) {
        if (encounter.isFinished) {
            phase = SkimPhase.FINISHED
            hasReportedFinish = true
        }
    }

    MiniGameLifecycleAutoPause(enabled = phase == SkimPhase.PLAYING) {
        isAiming = false
        phase = SkimPhase.PAUSED
    }
    BackHandler(enabled = phase == SkimPhase.PLAYING) {
        isAiming = false
        phase = SkimPhase.PAUSED
    }

    LaunchedEffect(phase) {
        if (phase != SkimPhase.COUNTDOWN) return@LaunchedEffect
        for (tick in listOf(3, 2, 1, 0)) {
            countdownValue = tick
            sounds.onCountdownTick(tick == 0)
            delay(if (tick == 0) 360L else 520L)
        }
        phase = SkimPhase.PLAYING
    }

    // Smooth 60fps loop for moving targets, logs, skipping pebble, wind, particles & popups
    LaunchedEffect(phase) {
        if (phase != SkimPhase.PLAYING) return@LaunchedEffect
        var lastNanos = withFrameNanos { it }
        while (phase == SkimPhase.PLAYING) {
            val now = withFrameNanos { it }
            val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
            lastNanos = now
            elapsedSec += dt

            targets = PebbleSkimEngine.stepTargets(targets, dt)

            val cur = activePebble
            if (cur != null && cur.active) {
                val step = PebbleSkimEngine.stepPebble(cur, targets, dt, windAccelX = windAccelX)
                targets = step.targets

                if (step.skippedThisStep) {
                    onSkipSound(step.pebble.skipsCount)
                    ripples = ripples + SkimRippleRing(step.pebble.x, step.pebble.y)
                }
                if (step.bouncedOffBankOrRock) {
                    onSkipSound(step.pebble.skipsCount + 1)
                    haptics.tap()
                    spawnSplash(step.pebble.x, step.pebble.y, Color(0xFFA5D6A7), 8)
                    popups = popups + SkimPopup(step.pebble.x, step.pebble.y - 0.05f, "BANK!", Color(0xFFB9F6CA))
                }
                if (step.targetsHitThisStep > 0) {
                    targetsHit += step.targetsHitThisStep
                    liveStars = (liveStars + step.starsGainedThisStep).coerceAtMost(PebbleSkimEngine.MAX_STAR_REWARD_CAP)
                    onTargetHitSound(step.starsGainedThisStep)
                    haptics.success()
                    ripples = ripples + SkimRippleRing(step.pebble.x, step.pebble.y, accent = FrogGold, maxDp = 58f)
                    spawnSplash(step.pebble.x, step.pebble.y, FrogGold, 12)
                    popups = popups + SkimPopup(step.pebble.x, step.pebble.y - 0.06f, "+${step.starsGainedThisStep}★", FrogGold)
                } else if (step.starsGainedThisStep > 0 && step.bouncedOffBankOrRock) {
                    liveStars = (liveStars + step.starsGainedThisStep).coerceAtMost(PebbleSkimEngine.MAX_STAR_REWARD_CAP)
                }
                if (step.hitHazard) {
                    onReedBumpSound()
                    haptics.errorBump()
                    spawnSplash(step.pebble.x, step.pebble.y, Color(0xFFD7CCC8), 10)
                    popups = popups + SkimPopup(step.pebble.x, step.pebble.y - 0.05f, "BONK!", Color(0xFFFF8A80))
                }

                if (step.ended) {
                    totalSkips += step.pebble.skipsCount
                    if (step.pebble.skipsCount > bestShotSkips) bestShotSkips = step.pebble.skipsCount
                    activePebble = null
                    val remainingScoreTargets = targets.count { !it.kind.isHazard && !it.kind.isBouncer && !it.hit }
                    if (remainingScoreTargets == 0) {
                        roundIndex += 1
                        pebblesLeft += PebbleSkimEngine.POND_CLEAR_BONUS_STONES
                        windAccelX = PebbleSkimEngine.windForRound(roundIndex, Random.Default)
                        targets = PebbleSkimEngine.generatePondTargets(roundIndex, Random.Default)
                        popups = popups + SkimPopup(0.50f, 0.30f, "POND ${roundIndex + 1}! +${PebbleSkimEngine.POND_CLEAR_BONUS_STONES} STONE", FrogGold)
                        haptics.success()
                    } else if (pebblesLeft <= 0) {
                        completeGame()
                        break
                    }
                } else {
                    activePebble = step.pebble
                }
            }

            ripples = ripples.map { it.copy(life = it.life - dt * 1.45f) }.filter { it.life > 0f }
            particles = particles.map { it.copy(x = it.x + it.vx * dt, y = it.y + it.vy * dt, life = it.life - dt * 2.1f) }.filter { it.life > 0f }
            popups = popups.map { it.copy(y = it.y - dt * 0.13f, life = it.life - dt * 1.15f) }.filter { it.life > 0f }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.58f))
            .clickable(enabled = true, onClick = {})
            .testTag("pebble_skim_overlay"),
        contentAlignment = Alignment.Center
    ) {
        MiniGameResponsiveShell(modifier = Modifier.fillMaxSize()) { arenaHeight, cardMaxWidth ->
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Card(
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
                    modifier = Modifier
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .widthIn(max = cardMaxWidth)
                        .fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MiniGameFrogPilotBadge(size = 38.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.pebble_skim_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "Pond ${roundIndex + 1} • Best ${encounter.bestScore} ★",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (phase == SkimPhase.PLAYING || phase == SkimPhase.PAUSED) {
                                Surface(shape = RoundedCornerShape(10.dp), color = SkyCerulean.copy(alpha = 0.16f)) {
                                    Text(
                                        text = "$pebblesLeft left",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp,
                                        color = SkyCerulean,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Surface(shape = RoundedCornerShape(10.dp), color = FrogGold.copy(alpha = 0.24f)) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFC48600), modifier = Modifier.size(14.dp))
                                        Text("$liveStars", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = Color(0xFF7A4E00))
                                    }
                                }
                                MiniGamePauseButton(
                                    onClick = {
                                        isAiming = false
                                        phase = SkimPhase.PAUSED
                                    },
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        // Wind indicator banner (Round 2+)
                        if ((phase == SkimPhase.PLAYING || phase == SkimPhase.PAUSED) && abs(windAccelX) > 0.01f) {
                            val dirLabel = if (windAccelX > 0f) "Wind →" else "← Wind"
                            val strengthLabel = if (abs(windAccelX) > 0.32f) "Strong" else "Breeze"
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFF0288D1).copy(alpha = 0.14f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(Icons.Rounded.Air, contentDescription = null, tint = Color(0xFF0288D1), modifier = Modifier.size(16.dp))
                                    Text("$strengthLabel $dirLabel", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF01579B))
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(arenaHeight + 28.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .onSizeChanged { canvasSize = it }
                                .pointerInput(phase, activePebble != null, pebblesLeft) {
                                    if (phase != SkimPhase.PLAYING) return@pointerInput
                                    detectDragGestures(
                                        onDragStart = {
                                            if (activePebble == null && pebblesLeft > 0) {
                                                isAiming = true
                                                pullDx = 0f
                                                pullDy = 0f
                                            }
                                        },
                                        onDrag = { change, dragAmount ->
                                            if (!isAiming) return@detectDragGestures
                                            change.consume()
                                            val w = canvasSize.width.coerceAtLeast(1).toFloat()
                                            val h = canvasSize.height.coerceAtLeast(1).toFloat()
                                            pullDx = (pullDx + dragAmount.x / w).coerceIn(-0.34f, 0.34f)
                                            pullDy = (pullDy + dragAmount.y / h).coerceIn(-0.06f, 0.24f)
                                        },
                                        onDragCancel = {
                                            isAiming = false
                                            pullDx = 0f
                                            pullDy = 0f
                                        },
                                        onDragEnd = {
                                            if (isAiming && activePebble == null && pebblesLeft > 0) {
                                                val vel = PebbleSkimEngine.velocityFromPull(pullDx, pullDy)
                                                if (vel != null) {
                                                    hasShotOnce = true
                                                    pebblesLeft -= 1
                                                    frogThrowTrigger += 1
                                                    activePebble = PebbleSkimEngine.launchPebble(vel.first, vel.second)
                                                    onSkipSound(1)
                                                    haptics.tap()
                                                }
                                            }
                                            isAiming = false
                                            pullDx = 0f
                                            pullDy = 0f
                                        }
                                    )
                                }
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val w = size.width
                                val h = size.height

                                // Serene layered pond depth
                                drawRect(
                                    brush = Brush.verticalGradient(
                                        listOf(Color(0xFF0A4D68), Color(0xFF088395), Color(0xFF05BFDB), Color(0xFF0B6E75))
                                    )
                                )

                                // Sun sheen reflection & wind streaks
                                drawOval(
                                    brush = Brush.radialGradient(
                                        listOf(Color.White.copy(alpha = 0.20f), Color.Transparent),
                                        center = Offset(w * 0.50f, h * 0.28f),
                                        radius = w * 0.42f
                                    ),
                                    topLeft = Offset(w * 0.08f, h * 0.04f),
                                    size = Size(w * 0.84f, h * 0.48f)
                                )
                                if (abs(windAccelX) > 0.01f && !reducedMotion) {
                                    val wSign = if (windAccelX > 0f) 1f else -1f
                                    val offsetShift = (elapsedSec * 90f * wSign) % w
                                    for (i in 0..4) {
                                        val wy = h * (0.16f + i * 0.12f)
                                        val wx = ((i * w * 0.23f + offsetShift) % w + w) % w
                                        drawLine(
                                            color = Color.White.copy(alpha = 0.22f),
                                            start = Offset(wx, wy),
                                            end = Offset(wx + 28.dp.toPx() * wSign, wy),
                                            strokeWidth = 2.dp.toPx(),
                                            cap = StrokeCap.Round
                                        )
                                    }
                                }

                                // Soft grassy river banks left & right
                                drawRect(Color(0xFF43A047), Offset(0f, 0f), Size(14.dp.toPx(), h))
                                drawRect(Color(0xFF43A047), Offset(w - 14.dp.toPx(), 0f), Size(14.dp.toPx(), h))
                                drawLine(Color(0xFFA5D6A7).copy(alpha = 0.6f), Offset(14.dp.toPx(), 0f), Offset(14.dp.toPx(), h), 3.dp.toPx())
                                drawLine(Color(0xFFA5D6A7).copy(alpha = 0.6f), Offset(w - 14.dp.toPx(), 0f), Offset(w - 14.dp.toPx(), h), 3.dp.toPx())

                                // Targets, mossy boulders, logs & reed clusters
                                targets.forEach { t ->
                                    if (t.hit) return@forEach
                                    val cx = t.x * w
                                    val cy = t.y * h
                                    val rad = t.radiusFrac * w
                                    when (t.kind) {
                                        SkimObjectKind.RIPPLE_RING -> {
                                            val pulse = if (reducedMotion) 1f else 0.94f + 0.08f * sin(wavePhase * 2f + t.id)
                                            drawCircle(Color(0xFF4DD0E1).copy(alpha = 0.30f), rad * pulse, Offset(cx, cy))
                                            drawCircle(Color.White, rad * 0.88f, Offset(cx, cy), style = Stroke(3.dp.toPx()))
                                            drawCircle(Color(0xFF00ACC1), rad * 0.45f, Offset(cx, cy))
                                            drawCircle(Color.White, rad * 0.18f, Offset(cx, cy))
                                        }
                                        SkimObjectKind.BIG_LOTUS -> {
                                            drawCircle(Color(0xFF1B5E20).copy(alpha = 0.35f), rad * 1.05f, Offset(cx, cy + 4.dp.toPx()))
                                            for (p in 0..6) {
                                                val ang = p * (2.0 * PI / 7.0) + (if (reducedMotion) 0.0 else sin(wavePhase + t.id) * 0.04)
                                                drawCircle(
                                                    color = if (p % 2 == 0) Color(0xFFF06292) else Color(0xFFF8BBD0),
                                                    radius = rad * 0.44f,
                                                    center = Offset(cx + cos(ang).toFloat() * rad * 0.46f, cy + sin(ang).toFloat() * rad * 0.46f)
                                                )
                                            }
                                            drawCircle(FrogGold, rad * 0.30f, Offset(cx, cy))
                                        }
                                        SkimObjectKind.GOLD_STAR -> {
                                            drawCircle(FrogGold.copy(alpha = 0.30f), rad * 1.25f, Offset(cx, cy))
                                            starPath.reset()
                                            for (i in 0 until 10) {
                                                val r = if (i % 2 == 0) rad * 0.95f else rad * 0.44f
                                                val a = -PI / 2.0 + i * (PI / 5.0)
                                                val px = cx + cos(a).toFloat() * r
                                                val py = cy + sin(a).toFloat() * r
                                                if (i == 0) starPath.moveTo(px, py) else starPath.lineTo(px, py)
                                            }
                                            starPath.close()
                                            drawPath(starPath, color = FrogGold)
                                            drawPath(starPath, color = Color(0xFFFFF8E1), style = Stroke(2.dp.toPx()))
                                        }
                                        SkimObjectKind.MOSS_BOULDER -> {
                                            drawOval(Color(0xFF042B36).copy(alpha = 0.45f), Offset(cx - rad, cy - rad * 0.65f + 5.dp.toPx()), Size(rad * 2f, rad * 1.45f))
                                            drawOval(Color(0xFF78909C), Offset(cx - rad, cy - rad * 0.72f), Size(rad * 2f, rad * 1.44f))
                                            drawOval(Color(0xFF81C784).copy(alpha = 0.75f), Offset(cx - rad * 0.70f, cy - rad * 0.68f), Size(rad * 1.3f, rad * 0.65f))
                                            drawOval(Color(0xFF37474F), Offset(cx - rad, cy - rad * 0.72f), Size(rad * 2f, rad * 1.44f), style = Stroke(2.dp.toPx()))
                                        }
                                        SkimObjectKind.MOVING_LOG -> {
                                            val top = Offset(cx - rad * 1.25f, cy - rad * 0.36f)
                                            val sz = Size(rad * 2.5f, rad * 0.72f)
                                            drawRoundRect(Color(0xFF6D4C41), top, sz, CornerRadius(10.dp.toPx(), 10.dp.toPx()))
                                            drawRoundRect(Color(0xFF3E2723), top, sz, CornerRadius(10.dp.toPx(), 10.dp.toPx()), style = Stroke(2.dp.toPx()))
                                            drawLine(Color(0xFFA1887F), top + Offset(8.dp.toPx(), 6.dp.toPx()), top + Offset(sz.width - 10.dp.toPx(), 6.dp.toPx()), 2.dp.toPx())
                                        }
                                        SkimObjectKind.REED_CLUSTER -> {
                                            drawOval(Color(0xFF1B5E20).copy(alpha = 0.48f), Offset(cx - rad, cy - rad * 0.6f), Size(rad * 2f, rad * 1.2f))
                                            for (blade in -1..1) {
                                                val bx = cx + blade * 7.dp.toPx()
                                                drawLine(Color(0xFF5D4037), Offset(bx, cy + rad * 0.35f), Offset(bx + blade * 3.dp.toPx(), cy - rad * 0.9f), 4.dp.toPx(), cap = StrokeCap.Round)
                                                drawOval(Color(0xFF3E2723), Offset(bx + blade * 3.dp.toPx() - 4.dp.toPx(), cy - rad * 0.95f - 8.dp.toPx()), Size(8.dp.toPx(), 15.dp.toPx()))
                                            }
                                        }
                                    }
                                }

                                // Expanding water ripple rings
                                ripples.forEach { r ->
                                    val rad = ((1f - r.life) * r.maxDp + 8f).dp.toPx()
                                    drawCircle(r.accent.copy(alpha = r.life * 0.68f), rad, Offset(r.x * w, r.y * h), style = Stroke(2.5.dp.toPx()))
                                }

                                // Mossy wooden shoreline dock at bottom with twin slingshot posts!
                                val lx = PebbleSkimEngine.LAUNCH_X * w
                                val ly = PebbleSkimEngine.LAUNCH_Y * h
                                val postSpread = 34.dp.toPx()
                                val leftPost = Offset(lx - postSpread, ly)
                                val rightPost = Offset(lx + postSpread, ly)

                                drawRoundRect(
                                    color = Color(0xFF6D4C41),
                                    topLeft = Offset(w * 0.24f, ly + 8.dp.toPx()),
                                    size = Size(w * 0.52f, h - ly),
                                    cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
                                )
                                drawRoundRect(
                                    color = Color(0xFF8D6E63),
                                    topLeft = Offset(w * 0.26f, ly + 12.dp.toPx()),
                                    size = Size(w * 0.48f, 12.dp.toPx()),
                                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                                )

                                // Stretchy twin slingshot bands & stone!
                                val pullLen = hypot(pullDx, pullDy)
                                val stonePos = if (isAiming && pullLen > 0.005f) {
                                    Offset(
                                        lx + (pullDx / pullLen) * (pullLen.coerceAtMost(0.22f) * w),
                                        ly + (pullDy / pullLen) * (pullLen.coerceAtMost(0.20f) * h)
                                    )
                                } else Offset(lx, ly)

                                if (activePebble == null && pebblesLeft > 0) {
                                    // Slingshot cords
                                    drawLine(Color(0xFFFFCA28), leftPost, stonePos, strokeWidth = 5.dp.toPx(), cap = StrokeCap.Round)
                                    drawLine(Color(0xFFFFCA28), rightPost, stonePos, strokeWidth = 5.dp.toPx(), cap = StrokeCap.Round)

                                    // Unmistakable pulsing "GRAB & PULL" halo on the ready stone!
                                    if (!isAiming) {
                                        val halo = 1.0f + 0.28f * sin(wavePhase * 3f)
                                        drawCircle(
                                            color = FrogGold.copy(alpha = if (!hasShotOnce) 0.55f else 0.28f),
                                            radius = 22.dp.toPx() * halo,
                                            center = stonePos,
                                            style = Stroke(3.dp.toPx())
                                        )
                                    }

                                    // Shortened skill-based aim line (shows launch direction only — wind curves it!)
                                    val previewVel = if (isAiming) PebbleSkimEngine.velocityFromPull(pullDx, pullDy) else null
                                    if (previewVel != null) {
                                        val spd = hypot(previewVel.first, previewVel.second)
                                        val power = ((spd - PebbleSkimEngine.MIN_LAUNCH_SPEED) /
                                            (PebbleSkimEngine.MAX_LAUNCH_SPEED - PebbleSkimEngine.MIN_LAUNCH_SPEED)).coerceIn(0f, 1f)
                                        val powerColor = if (power > 0.72f) FrogGold else Color(0xFF81C784)
                                        drawCircle(
                                            color = powerColor.copy(alpha = 0.65f),
                                            radius = (18f + power * 10f).dp.toPx(),
                                            center = stonePos,
                                            style = Stroke(3.dp.toPx())
                                        )
                                        val end = Offset(
                                            (PebbleSkimEngine.LAUNCH_X + previewVel.first * 0.20f) * w,
                                            (PebbleSkimEngine.LAUNCH_Y + previewVel.second * 0.20f) * h
                                        )
                                        drawLine(
                                            color = powerColor,
                                            start = stonePos,
                                            end = end,
                                            strokeWidth = 3.5.dp.toPx(),
                                            pathEffect = aimDash,
                                            cap = StrokeCap.Round
                                        )
                                        drawCircle(powerColor, 4.5.dp.toPx(), end)
                                    }

                                    // Big glossy river stone perched right in the sling!
                                    drawOval(Color(0xFF263238).copy(alpha = 0.4f), Offset(stonePos.x - 16.dp.toPx(), stonePos.y - 7.dp.toPx()), Size(32.dp.toPx(), 22.dp.toPx()))
                                    drawOval(Color(0xFFECEFF1), Offset(stonePos.x - 16.dp.toPx(), stonePos.y - 11.dp.toPx()), Size(32.dp.toPx(), 22.dp.toPx()))
                                    drawOval(Color.White.copy(alpha = 0.85f), Offset(stonePos.x - 10.dp.toPx(), stonePos.y - 8.dp.toPx()), Size(14.dp.toPx(), 7.dp.toPx()))
                                    drawOval(Color(0xFF455A64), Offset(stonePos.x - 16.dp.toPx(), stonePos.y - 11.dp.toPx()), Size(32.dp.toPx(), 22.dp.toPx()), style = Stroke(2.dp.toPx()))
                                }

                                // Wooden slingshot posts (drawn in front for real depth)
                                drawCircle(Color(0xFF4E342E), 8.dp.toPx(), leftPost)
                                drawCircle(Color(0xFF8D6E63), 5.dp.toPx(), leftPost)
                                drawCircle(Color(0xFF4E342E), 8.dp.toPx(), rightPost)
                                drawCircle(Color(0xFF8D6E63), 5.dp.toPx(), rightPost)

                                // Skipping stone in flight
                                activePebble?.let { peb ->
                                    val px = peb.x * w
                                    val py = peb.y * h
                                    drawOval(Color.Black.copy(alpha = 0.35f), Offset(px - 12.dp.toPx(), py - 2.dp.toPx()), Size(24.dp.toPx(), 12.dp.toPx()))
                                    drawOval(Color(0xFFECEFF1), Offset(px - 13.dp.toPx(), py - 8.dp.toPx()), Size(26.dp.toPx(), 16.dp.toPx()))
                                    drawOval(Color(0xFF455A64), Offset(px - 13.dp.toPx(), py - 8.dp.toPx()), Size(26.dp.toPx(), 16.dp.toPx()), style = Stroke(2.dp.toPx()))
                                }

                                // Particles
                                particles.forEach { p ->
                                    drawCircle(p.color.copy(alpha = p.life.coerceIn(0f, 1f)), 4.dp.toPx() * p.life, Offset(p.x * w, p.y * h))
                                }
                            }

                            // Custom Frog perched right beside the slingshot jetty!
                            if (canvasSize.width > 1) {
                                val fDp = 50.dp
                                val fPx = with(density) { fDp.toPx() }
                                Box(
                                    modifier = Modifier
                                        .offset {
                                            IntOffset(
                                                (canvasSize.width * 0.25f - fPx / 2f).roundToInt(),
                                                (canvasSize.height * 0.85f - fPx / 2f).roundToInt()
                                            )
                                        }
                                        .size(fDp)
                                ) {
                                    ModularFrogCanvas(
                                        appearance = frogCtx.appearance,
                                        equipped = frogCtx.equippedAccessories,
                                        modifier = Modifier.fillMaxSize(),
                                        showLilyPad = false,
                                        animateIdle = true,
                                        hopTrigger = frogThrowTrigger
                                    )
                                }
                            }

                            // Crisp "PULL DOWN!" label right below the stone before first shot!
                            if (phase == SkimPhase.PLAYING && !hasShotOnce && activePebble == null && !isAiming) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = FrogGold,
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 12.dp)
                                ) {
                                    Text(
                                        text = "↓ PULL STONE BACK ↓",
                                        color = Color(0xFF3E2700),
                                        fontWeight = FontWeight.Black,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            // Real pixel-anchored popups
                            popups.forEach { pop ->
                                Text(
                                    text = pop.text,
                                    color = pop.color.copy(alpha = pop.life.coerceIn(0f, 1f)),
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.sp,
                                    modifier = Modifier.offset {
                                        IntOffset(
                                            (pop.x * canvasSize.width - 36f).roundToInt().coerceIn(8, (canvasSize.width - 110).coerceAtLeast(8)),
                                            (pop.y * canvasSize.height).roundToInt().coerceIn(8, (canvasSize.height - 32).coerceAtLeast(8))
                                        )
                                    }
                                )
                            }

                            if (phase == SkimPhase.COUNTDOWN) {
                                MiniGameCountdownOverlay(countdownValue = countdownValue)
                            }

                            androidx.compose.animation.AnimatedVisibility(visible = phase == SkimPhase.READY, enter = fadeIn(), exit = fadeOut()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color(0xFF062C38).copy(alpha = 0.78f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.padding(horizontal = 24.dp)
                                    ) {
                                        Text("Slingshot Stone Skimmer!", color = FrogGold, fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            text = "Pull back the glowing river stone on the dock! Clear ponds to face cross-winds, moving logs & mossy bank-shot boulders!",
                                            color = Color.White,
                                            style = MaterialTheme.typography.bodyMedium,
                                            textAlign = TextAlign.Center
                                        )
                                        Button(
                                            onClick = { phase = SkimPhase.COUNTDOWN },
                                            shape = RoundedCornerShape(16.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = SkyCerulean),
                                            modifier = Modifier
                                                .height(50.dp)
                                                .testTag("pebble_skim_start_button")
                                        ) {
                                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                            Spacer(Modifier.width(6.dp))
                                            Text(stringResource(R.string.pebble_skim_start_cta), fontWeight = FontWeight.ExtraBold)
                                        }
                                    }
                                }
                            }

                            androidx.compose.animation.AnimatedVisibility(visible = phase == SkimPhase.FINISHED, enter = fadeIn(), exit = fadeOut()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color(0xFF062C38).copy(alpha = 0.88f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.padding(20.dp)
                                    ) {
                                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = FrogGold, modifier = Modifier.size(30.dp))
                                        Text(
                                            text = if (encounter.starsEarned >= 10) stringResource(R.string.pebble_skim_finished_great)
                                            else stringResource(R.string.pebble_skim_finished_try),
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold,
                                            style = MaterialTheme.typography.titleMedium,
                                            textAlign = TextAlign.Center
                                        )
                                        Text("+${encounter.starsEarned} ★", color = FrogGold, fontSize = 30.sp, fontWeight = FontWeight.Black)
                                        Text(
                                            text = stringResource(R.string.pebble_skim_summary, encounter.targetsHit, encounter.totalSkips, encounter.bestShotSkips),
                                            color = Color.White.copy(alpha = 0.88f),
                                            style = MaterialTheme.typography.labelMedium,
                                            textAlign = TextAlign.Center
                                        )
                                        MiniGameMedalBanner(
                                            score = encounter.starsEarned,
                                            previousBest = encounter.bestScore,
                                            isNewHighScore = encounter.isNewHighScore,
                                            unitSuffix = "★",
                                            bronze = 8,
                                            silver = 18,
                                            gold = 30,
                                            crown = 44
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Button(
                                            onClick = onContinue,
                                            shape = RoundedCornerShape(16.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = SproutEmerald),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("pebble_skim_continue_button")
                                        ) {
                                            Text(stringResource(R.string.croak_chorus_continue), fontWeight = FontWeight.ExtraBold)
                                        }
                                    }
                                }
                            }
                        }

                        if (phase == SkimPhase.PLAYING) {
                            Text(
                                text = "Bounce off mossy rocks & banks for +2★ trick bonuses!",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        if (phase == SkimPhase.PAUSED) {
            MiniGamePauseOverlay(
                gameTitle = stringResource(R.string.pebble_skim_title),
                onResume = { phase = SkimPhase.PLAYING },
                onFinishEarly = { completeGame() }
            )
        }
    }
}
