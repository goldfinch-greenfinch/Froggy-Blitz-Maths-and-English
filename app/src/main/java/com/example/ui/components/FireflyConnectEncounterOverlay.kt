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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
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
import com.example.domain.gamification.FireflyConnectEngine
import com.example.domain.gamification.FireflyConnectResult
import com.example.domain.gamification.FireflyKind
import com.example.domain.gamification.SwarmFirefly
import com.example.domain.gamification.WorldEncounter
import com.example.ui.theme.FrogGold
import com.example.ui.theme.SproutEmerald
import com.example.ui.theme.SunnyAmber
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

private enum class SwarmPhase { READY, COUNTDOWN, PLAYING, PAUSED, FINISHED }

private data class SwarmSpark(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val color: Color,
    val life: Float = 1f
)

private data class SwarmPopup(
    val x: Float,
    val y: Float,
    val text: String,
    val color: Color,
    val life: Float = 1f
)

@Composable
fun FireflyConnectEncounterOverlay(
    encounter: WorldEncounter.FireflyConnect,
    onChimeSound: (Int) -> Unit,
    onRoundClearSound: (Int) -> Unit,
    onWrongSound: () -> Unit,
    onFinish: (FireflyConnectResult) -> Unit,
    onContinue: () -> Unit
) {
    val haptics = rememberFroggyHaptics()
    val frogCtx = LocalMiniGameFrog.current
    val sounds = LocalMiniGameSounds.current
    val reducedMotion = LocalReducedMotion.current
    val density = LocalDensity.current

    var nextId by remember { mutableIntStateOf(1) }
    var phase by remember {
        mutableStateOf(if (encounter.isFinished) SwarmPhase.FINISHED else SwarmPhase.READY)
    }
    var countdownValue by remember { mutableIntStateOf(3) }
    var elapsedSec by remember { mutableFloatStateOf(0f) }
    var swarm by remember {
        mutableStateOf(FireflyConnectEngine.createInitialSwarm({ nextId++ }, Random.Default))
    }
    var activeChain by remember { mutableStateOf<List<SwarmFirefly>>(emptyList()) }
    var dragFinger by remember { mutableStateOf<Offset?>(null) }
    var canvasSize by remember { mutableStateOf(IntSize(1, 1)) }
    var shakeTimer by remember { mutableFloatStateOf(0f) }
    var frogCheerTrigger by remember { mutableIntStateOf(0) }

    var liveStars by remember { mutableIntStateOf(encounter.starsEarned) }
    var chainsCleared by remember { mutableIntStateOf(encounter.constellationsCleared) }
    var longestChain by remember { mutableIntStateOf(encounter.longestPath) }
    var totalCaught by remember { mutableIntStateOf(encounter.totalLinksMade) }
    var sparks by remember { mutableStateOf<List<SwarmSpark>>(emptyList()) }
    var popups by remember { mutableStateOf<List<SwarmPopup>>(emptyList()) }
    var announcedWave by remember { mutableIntStateOf(1) }
    var hasReportedFinish by remember { mutableStateOf(encounter.isFinished) }

    val ribbonPath = remember { Path() }

    val ambient = rememberInfiniteTransition(label = "twilight_ambient")
    val twinkle by ambient.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
        label = "twinkle"
    )

    fun spawnSparks(nx: Float, ny: Float, color: Color, count: Int = 10) {
        val fresh = (0 until count).map { i ->
            val a = i * (2f * PI.toFloat() / count) + Random.nextFloat() * 0.35f
            val s = 0.14f + Random.nextFloat() * 0.25f
            SwarmSpark(nx, ny, cos(a) * s, sin(a) * s, color)
        }
        sparks = (sparks + fresh).takeLast(55)
    }

    fun finishGame() {
        if (hasReportedFinish) return
        hasReportedFinish = true
        activeChain = emptyList()
        dragFinger = null
        phase = SwarmPhase.FINISHED
        onFinish(
            FireflyConnectEngine.calculateResult(
                rawStars = liveStars,
                chainsCleared = chainsCleared,
                longestChain = longestChain,
                totalCaught = totalCaught
            )
        )
    }

    fun refillSwarm() {
        var working = swarm
        val targetFriendly = FireflyConnectEngine.targetSwarmSize(elapsedSec)
        val friendlyMissing = (targetFriendly - working.count { !it.kind.isHazard }).coerceAtLeast(0)
        repeat(friendlyMissing) {
            val nextKind = FireflyConnectEngine.pickBalancedReplacementKind(working, elapsedSec, Random.Default)
            working = working + FireflyConnectEngine.spawnFirefly(
                id = nextId++,
                forcedKind = nextKind,
                elapsedSec = elapsedSec,
                fromEdge = true,
                rng = Random.Default
            )
        }
        val targetGnats = FireflyConnectEngine.targetGnatCount(elapsedSec)
        val gnatsMissing = (targetGnats - working.count { it.kind.isHazard }).coerceAtLeast(0)
        repeat(gnatsMissing) {
            working = working + FireflyConnectEngine.spawnFirefly(
                id = nextId++,
                forcedKind = FireflyKind.STORM_GNAT,
                elapsedSec = elapsedSec,
                fromEdge = true,
                rng = Random.Default
            )
        }
        if (working.size != swarm.size) {
            swarm = working
        }
    }

    fun hitFireflyAt(pos: Offset): SwarmFirefly? {
        val w = canvasSize.width.coerceAtLeast(1).toFloat()
        val h = canvasSize.height.coerceAtLeast(1).toFloat()
        val pad = minOf(w, h) * 0.045f
        return swarm.minByOrNull { f ->
            hypot(f.x * w - pos.x, f.y * h - pos.y)
        }?.takeIf { f ->
            hypot(f.x * w - pos.x, f.y * h - pos.y) <= f.radiusFrac * minOf(w, h) + pad
        }
    }

    LaunchedEffect(encounter.isFinished) {
        if (encounter.isFinished) {
            phase = SwarmPhase.FINISHED
            hasReportedFinish = true
        }
    }

    MiniGameLifecycleAutoPause(enabled = phase == SwarmPhase.PLAYING) {
        activeChain = emptyList()
        dragFinger = null
        phase = SwarmPhase.PAUSED
    }
    BackHandler(enabled = phase == SwarmPhase.PLAYING) {
        activeChain = emptyList()
        dragFinger = null
        phase = SwarmPhase.PAUSED
    }

    LaunchedEffect(phase) {
        if (phase != SwarmPhase.COUNTDOWN) return@LaunchedEffect
        for (tick in listOf(3, 2, 1, 0)) {
            countdownValue = tick
            sounds.onCountdownTick(tick == 0)
            delay(if (tick == 0) 360L else 520L)
        }
        phase = SwarmPhase.PLAYING
    }

    LaunchedEffect(phase) {
        if (phase != SwarmPhase.PLAYING) return@LaunchedEffect
        var lastNanos = withFrameNanos { it }
        while (phase == SwarmPhase.PLAYING) {
            val now = withFrameNanos { it }
            val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
            lastNanos = now
            elapsedSec += dt

            if (elapsedSec >= FireflyConnectEngine.ROUND_DURATION_SECONDS) {
                finishGame()
                break
            }

            if (shakeTimer > 0f) shakeTimer = (shakeTimer - dt).coerceAtLeast(0f)

            // Announce wave shifts clearly instead of quietly changing the rules mid-match
            val currentWave = when {
                elapsedSec < 10f -> 1
                elapsedSec < 19f -> 2
                else -> 3
            }
            if (currentWave > announcedWave) {
                announcedWave = currentWave
                val msg = if (currentWave == 2) "+Pink & Gnat!" else "Faster Swirl!"
                popups = popups + SwarmPopup(0.50f, 0.20f, msg, FrogGold)
            }

            swarm = FireflyConnectEngine.stepSwarm(swarm, dt)
            // Keep activeChain positions synced smoothly with drifting fireflies!
            if (activeChain.isNotEmpty()) {
                val byId = swarm.associateBy { it.id }
                activeChain = activeChain.mapNotNull { byId[it.id] }
            }
            refillSwarm()

            sparks = sparks.map {
                it.copy(x = it.x + it.vx * dt, y = it.y + it.vy * dt, life = it.life - dt * 2.0f)
            }.filter { it.life > 0f }
            popups = popups.map {
                it.copy(y = it.y - dt * 0.14f, life = it.life - dt * 1.25f)
            }.filter { it.life > 0f }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.58f))
            .clickable(enabled = true, onClick = {})
            .testTag("firefly_connect_overlay"),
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
                                    text = "Firefly Swarm!",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = stringResource(R.string.mini_game_best_label, "${encounter.bestScore} ★"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (phase == SwarmPhase.PLAYING || phase == SwarmPhase.PAUSED) {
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
                                        activeChain = emptyList()
                                        dragFinger = null
                                        phase = SwarmPhase.PAUSED
                                    },
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        if (phase == SwarmPhase.PLAYING || phase == SwarmPhase.PAUSED) {
                            val remaining = (FireflyConnectEngine.ROUND_DURATION_SECONDS - elapsedSec).coerceAtLeast(0f)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.Timer, contentDescription = null, tint = SunnyAmber, modifier = Modifier.size(16.dp))
                                LinearProgressIndicator(
                                    progress = { (remaining / FireflyConnectEngine.ROUND_DURATION_SECONDS).coerceIn(0f, 1f) },
                                    color = if (remaining < 6f) Color(0xFFFF7043) else SunnyAmber,
                                    trackColor = SunnyAmber.copy(alpha = 0.18f),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                )
                                val waveLabel = when {
                                    elapsedSec < 10f -> "Wave 1"
                                    elapsedSec < 19f -> "Wave 2"
                                    else -> "Wave 3"
                                }
                                Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFF283593).copy(alpha = 0.15f)) {
                                    Text(
                                        text = waveLabel,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF283593),
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        // Moonlit Twilight Pond Arena
                        val shakePx = if (shakeTimer > 0f && !reducedMotion) sin(shakeTimer * 70f) * 9f else 0f
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(arenaHeight + 28.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .onSizeChanged { canvasSize = it }
                                .graphicsLayer { translationX = shakePx }
                                .pointerInput(phase) {
                                    if (phase != SwarmPhase.PLAYING) return@pointerInput
                                    detectDragGestures(
                                        onDragStart = { start ->
                                            dragFinger = start
                                            val hit = hitFireflyAt(start)
                                            if (hit != null) {
                                                if (hit.kind.isHazard) {
                                                    shakeTimer = 0.25f
                                                    onWrongSound()
                                                    haptics.errorBump()
                                                    popups = popups + SwarmPopup(hit.x, hit.y - 0.05f, "ZAP!", Color(0xFFFF80AB))
                                                    activeChain = emptyList()
                                                } else {
                                                    activeChain = listOf(hit)
                                                    onChimeSound(0)
                                                    haptics.tap()
                                                }
                                            }
                                        },
                                        onDrag = { change, _ ->
                                            change.consume()
                                            dragFinger = change.position
                                            val hit = hitFireflyAt(change.position) ?: return@detectDragGestures
                                            if (hit.kind.isHazard) {
                                                if (activeChain.isNotEmpty()) {
                                                    shakeTimer = 0.25f
                                                    onWrongSound()
                                                    haptics.errorBump()
                                                    spawnSparks(hit.x, hit.y, Color(0xFFD500F9), 10)
                                                    popups = popups + SwarmPopup(hit.x, hit.y - 0.05f, "GNAT!", Color(0xFFFF80AB))
                                                    activeChain = emptyList()
                                                }
                                            } else if (FireflyConnectEngine.canAddToChain(activeChain, hit)) {
                                                activeChain = activeChain + hit
                                                onChimeSound(activeChain.lastIndex)
                                                haptics.tap()
                                            }
                                        },
                                        onDragCancel = {
                                            activeChain = emptyList()
                                            dragFinger = null
                                        },
                                        onDragEnd = {
                                            val outcome = FireflyConnectEngine.evaluateChainRelease(activeChain)
                                            if (outcome.accepted) {
                                                val caughtIds = activeChain.map { it.id }.toSet()
                                                val last = activeChain.last()
                                                val burstColor = Color(last.kind.glowHex)
                                                activeChain.forEach { f -> spawnSparks(f.x, f.y, Color(f.kind.glowHex), 6) }
                                                swarm = swarm.filterNot { it.id in caughtIds }
                                                liveStars = (liveStars + outcome.starsAwarded).coerceAtMost(FireflyConnectEngine.MAX_STAR_REWARD_CAP)
                                                chainsCleared += 1
                                                totalCaught += activeChain.size
                                                if (activeChain.size > longestChain) longestChain = activeChain.size
                                                frogCheerTrigger += 1
                                                onRoundClearSound(activeChain.size)
                                                haptics.success()
                                                val label = if (activeChain.size >= 4) "+${outcome.starsAwarded}★ WOW!" else "+${outcome.starsAwarded}★"
                                                popups = popups + SwarmPopup(last.x, (last.y - 0.06f).coerceAtLeast(0.12f), label, burstColor)
                                            }
                                            activeChain = emptyList()
                                            dragFinger = null
                                        }
                                    )
                                }
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val w = size.width
                                val h = size.height

                                // Lush deep midnight indigo-to-pond-teal sky
                                drawRect(
                                    brush = Brush.verticalGradient(
                                        listOf(Color(0xFF0A1230), Color(0xFF13254D), Color(0xFF123D4E), Color(0xFF0A2E33))
                                    )
                                )

                                // Distant twinkling stars
                                for (s in 0..14) {
                                    val sx = ((s * 73) % 100) / 100f * w
                                    val sy = ((s * 37) % 52) / 100f * h
                                    val alpha = if (reducedMotion) 0.45f else (0.25f + 0.55f * (0.5f + 0.5f * sin(twinkle * 1.4f + s)))
                                    drawCircle(Color(0xFFFFF8E1).copy(alpha = alpha), (1.3f + (s % 2)).dp.toPx(), Offset(sx, sy))
                                }

                                // Soft crescent moon & pond shimmer
                                val moonPos = Offset(w * 0.82f, h * 0.16f)
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        listOf(Color(0xFFFFF59D).copy(alpha = 0.25f), Color.Transparent),
                                        center = moonPos,
                                        radius = 48.dp.toPx()
                                    ),
                                    radius = 48.dp.toPx(),
                                    center = moonPos
                                )
                                drawCircle(Color(0xFFFFF9C4), 20.dp.toPx(), moonPos)
                                drawCircle(Color(0xFF101C3F), 17.dp.toPx(), moonPos + Offset(-6.dp.toPx(), -4.dp.toPx()))

                                // Silhouetted pond water edge & cattails
                                drawRect(Color(0xFF072126).copy(alpha = 0.65f), Offset(0f, h * 0.84f), Size(w, h * 0.16f))
                                for (c in listOf(0.08f, 0.14f, 0.88f, 0.94f)) {
                                    val cx = c * w
                                    drawLine(Color(0xFF0D3B3E), Offset(cx, h), Offset(cx + (if (c < 0.5f) 6f else -6f), h * 0.64f), 4.dp.toPx(), cap = StrokeCap.Round)
                                }

                                // Silky glowing chain ribbon while sweeping!
                                if (activeChain.isNotEmpty()) {
                                    val chainColor = Color(activeChain.firstOrNull { !it.kind.isWild }?.kind?.glowHex ?: 0xFFFFF59D)
                                    ribbonPath.reset()
                                    ribbonPath.moveTo(activeChain.first().x * w, activeChain.first().y * h)
                                    for (i in 1 until activeChain.size) {
                                        ribbonPath.lineTo(activeChain[i].x * w, activeChain[i].y * h)
                                    }
                                    dragFinger?.let { finger ->
                                        ribbonPath.lineTo(finger.x, finger.y)
                                    }
                                    drawPath(ribbonPath, chainColor.copy(alpha = 0.35f), style = Stroke(14.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
                                    drawPath(ribbonPath, chainColor, style = Stroke(5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
                                }

                                // Swarm fireflies & purple Storm Gnats
                                val activeChainColor = activeChain.firstOrNull { !it.kind.isWild }?.kind
                                swarm.forEach { f ->
                                    val cx = f.x * w
                                    val cy = f.y * h
                                    val entryScale = f.spawnProgress.coerceIn(0.15f, 1f)
                                    val rad = f.radiusFrac * minOf(w, h) * entryScale
                                    val isSelected = activeChain.any { it.id == f.id }
                                    val matchesActive = activeChain.isEmpty() ||
                                        isSelected ||
                                        (!f.kind.isHazard && (activeChainColor == null || f.kind.isWild || f.kind == activeChainColor))
                                    val focusAlpha = if (activeChain.isEmpty() || matchesActive || f.kind.isHazard) {
                                        f.spawnProgress.coerceIn(0.25f, 1f)
                                    } else {
                                        0.34f * f.spawnProgress.coerceIn(0.25f, 1f)
                                    }
                                    val flap = if (reducedMotion) 0f else sin(f.wingPhase) * 3.dp.toPx() * entryScale

                                    if (f.kind.isHazard) {
                                        // Distinct spiky purple Storm Gnat hazard!
                                        drawCircle(
                                            brush = Brush.radialGradient(
                                                listOf(Color(0xFFD500F9).copy(alpha = 0.45f * focusAlpha), Color.Transparent),
                                                center = Offset(cx, cy),
                                                radius = rad * 1.6f
                                            ),
                                            radius = rad * 1.6f,
                                            center = Offset(cx, cy)
                                        )
                                        drawOval(Color(0xFFCE93D8).copy(alpha = 0.72f * focusAlpha), Offset(cx - rad * 1.0f, cy - 5.dp.toPx() + flap), Size(rad * 0.9f, 7.dp.toPx()))
                                        drawOval(Color(0xFFCE93D8).copy(alpha = 0.72f * focusAlpha), Offset(cx + rad * 0.1f, cy - 5.dp.toPx() - flap), Size(rad * 0.9f, 7.dp.toPx()))
                                        drawCircle(Color(0xFF4A148C).copy(alpha = focusAlpha), rad * 0.62f, Offset(cx, cy))
                                        drawCircle(Color(0xFFFF1744).copy(alpha = focusAlpha), 2.8.dp.toPx(), Offset(cx - 4.dp.toPx(), cy - 2.dp.toPx()))
                                        drawCircle(Color(0xFFFF1744).copy(alpha = focusAlpha), 2.8.dp.toPx(), Offset(cx + 4.dp.toPx(), cy - 2.dp.toPx()))
                                    } else {
                                        val bodyColor = if (f.kind.isWild) Color(0xFFFFFDE7) else Color(f.kind.colorHex)
                                        val glowColor = Color(f.kind.glowHex)
                                        val haloScale = if (isSelected) 2.2f else if (activeChain.isNotEmpty() && matchesActive) 1.95f else 1.72f

                                        drawCircle(
                                            brush = Brush.radialGradient(
                                                listOf(glowColor.copy(alpha = (if (isSelected) 0.78f else 0.42f) * focusAlpha), Color.Transparent),
                                                center = Offset(cx, cy),
                                                radius = rad * haloScale
                                            ),
                                            radius = rad * haloScale,
                                            center = Offset(cx, cy)
                                        )
                                        // Fluttering wings
                                        drawOval(Color.White.copy(alpha = 0.62f * focusAlpha), Offset(cx - rad * 0.95f, cy - 7.dp.toPx() + flap), Size(rad * 0.85f, 8.dp.toPx()))
                                        drawOval(Color.White.copy(alpha = 0.62f * focusAlpha), Offset(cx + rad * 0.10f, cy - 7.dp.toPx() - flap), Size(rad * 0.85f, 8.dp.toPx()))
                                        // Glowing body lantern
                                        drawCircle(bodyColor.copy(alpha = focusAlpha), rad * (if (isSelected) 0.76f else 0.64f), Offset(cx, cy))
                                        drawCircle(Color.White.copy(alpha = 0.90f * focusAlpha), rad * 0.28f, Offset(cx - 2.dp.toPx(), cy - 2.dp.toPx()))
                                        // Wild Pearl Firefly gets a steady tri-colour halo ring so it NEVER looks like a flickering colour change!
                                        if (f.kind.isWild) {
                                            drawArc(
                                                color = Color(0xFFFFD54F).copy(alpha = focusAlpha),
                                                startAngle = 0f,
                                                sweepAngle = 120f,
                                                useCenter = false,
                                                topLeft = Offset(cx - rad * 0.92f, cy - rad * 0.92f),
                                                size = Size(rad * 1.84f, rad * 1.84f),
                                                style = Stroke(3.dp.toPx(), cap = StrokeCap.Round)
                                            )
                                            drawArc(
                                                color = Color(0xFF4DD0A7).copy(alpha = focusAlpha),
                                                startAngle = 120f,
                                                sweepAngle = 120f,
                                                useCenter = false,
                                                topLeft = Offset(cx - rad * 0.92f, cy - rad * 0.92f),
                                                size = Size(rad * 1.84f, rad * 1.84f),
                                                style = Stroke(3.dp.toPx(), cap = StrokeCap.Round)
                                            )
                                            drawArc(
                                                color = Color(0xFFFF7EB3).copy(alpha = focusAlpha),
                                                startAngle = 240f,
                                                sweepAngle = 120f,
                                                useCenter = false,
                                                topLeft = Offset(cx - rad * 0.92f, cy - rad * 0.92f),
                                                size = Size(rad * 1.84f, rad * 1.84f),
                                                style = Stroke(3.dp.toPx(), cap = StrokeCap.Round)
                                            )
                                        }
                                        // Highlight ring on active match candidates while dragging!
                                        if (isSelected) {
                                            drawCircle(Color.White, rad * 0.95f, Offset(cx, cy), style = Stroke(2.8.dp.toPx()))
                                        } else if (activeChain.isNotEmpty() && matchesActive) {
                                            drawCircle(glowColor.copy(alpha = 0.72f), rad * 0.90f, Offset(cx, cy), style = Stroke(2.dp.toPx()))
                                        }
                                    }
                                }

                                // Burst sparks
                                sparks.forEach { sp ->
                                    drawCircle(sp.color.copy(alpha = sp.life.coerceIn(0f, 1f)), 4.dp.toPx() * sp.life, Offset(sp.x * w, sp.y * h))
                                }
                            }

                            // Active chain preview badge
                            if (activeChain.size >= 2 && phase == SwarmPhase.PLAYING) {
                                val previewStars = FireflyConnectEngine.starsForChain(activeChain.size, activeChain.any { it.kind.isWild })
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = FrogGold,
                                    modifier = Modifier
                                        .align(Alignment.TopCenter)
                                        .padding(top = 10.dp)
                                ) {
                                    Text(
                                        text = "${activeChain.size}× CHAIN (+$previewStars★)",
                                        color = Color(0xFF3E2700),
                                        fontWeight = FontWeight.Black,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            // Custom cheering Frog perched at corner twilight pad
                            if (canvasSize.width > 1) {
                                val fDp = 46.dp
                                val fPx = with(density) { fDp.toPx() }
                                Box(
                                    modifier = Modifier
                                        .offset {
                                            IntOffset(
                                                (canvasSize.width * 0.14f - fPx / 2f).roundToInt(),
                                                (canvasSize.height * 0.90f - fPx / 2f).roundToInt()
                                            )
                                        }
                                        .size(fDp)
                                ) {
                                    ModularFrogCanvas(
                                        appearance = frogCtx.appearance,
                                        equipped = frogCtx.equippedAccessories,
                                        modifier = Modifier.fillMaxSize(),
                                        showLilyPad = true,
                                        animateIdle = true,
                                        hopTrigger = frogCheerTrigger
                                    )
                                }
                            }

                            // Real pixel-positioned popups
                            popups.forEach { pop ->
                                Text(
                                    text = pop.text,
                                    color = pop.color.copy(alpha = pop.life.coerceIn(0f, 1f)),
                                    fontWeight = FontWeight.Black,
                                    fontSize = 15.sp,
                                    modifier = Modifier.offset {
                                        IntOffset(
                                            (pop.x * canvasSize.width - 36f).roundToInt().coerceIn(8, (canvasSize.width - 96).coerceAtLeast(8)),
                                            (pop.y * canvasSize.height).roundToInt().coerceIn(8, (canvasSize.height - 32).coerceAtLeast(8))
                                        )
                                    }
                                )
                            }

                            if (phase == SwarmPhase.COUNTDOWN) {
                                MiniGameCountdownOverlay(countdownValue = countdownValue)
                            }

                            androidx.compose.animation.AnimatedVisibility(visible = phase == SwarmPhase.READY, enter = fadeIn(), exit = fadeOut()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color(0xFF0A1230).copy(alpha = 0.80f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.padding(horizontal = 24.dp)
                                    ) {
                                        Text("Sweep Matching Fireflies!", color = FrogGold, fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            text = "Drag one ribbon through 2+ matching fireflies to catch big chains! Rainbows match any colour — dodge purple Storm Gnats!",
                                            color = Color.White,
                                            style = MaterialTheme.typography.bodyMedium,
                                            textAlign = TextAlign.Center
                                        )
                                        Button(
                                            onClick = { phase = SwarmPhase.COUNTDOWN },
                                            shape = RoundedCornerShape(16.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = SunnyAmber),
                                            modifier = Modifier
                                                .height(50.dp)
                                                .testTag("firefly_connect_start_button")
                                        ) {
                                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color(0xFF3E2700))
                                            Spacer(Modifier.width(6.dp))
                                            Text(stringResource(R.string.firefly_connect_start_cta), fontWeight = FontWeight.ExtraBold, color = Color(0xFF3E2700))
                                        }
                                    }
                                }
                            }

                            androidx.compose.animation.AnimatedVisibility(visible = phase == SwarmPhase.FINISHED, enter = fadeIn(), exit = fadeOut()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color(0xFF0A1230).copy(alpha = 0.88f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.padding(20.dp)
                                    ) {
                                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = FrogGold, modifier = Modifier.size(30.dp))
                                        Text(
                                            text = if (encounter.constellationsCleared >= 2) stringResource(R.string.firefly_connect_finished_great)
                                            else stringResource(R.string.firefly_connect_finished_try),
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold,
                                            style = MaterialTheme.typography.titleMedium,
                                            textAlign = TextAlign.Center
                                        )
                                        Text("+${encounter.starsEarned} ★", color = FrogGold, fontSize = 30.sp, fontWeight = FontWeight.Black)
                                        Text(
                                            text = "${encounter.constellationsCleared} chains • Best chain ${encounter.longestPath} • ${encounter.totalLinksMade} fireflies",
                                            color = Color.White.copy(alpha = 0.88f),
                                            style = MaterialTheme.typography.labelMedium,
                                            textAlign = TextAlign.Center
                                        )
                                        MiniGameMedalBanner(
                                            score = encounter.starsEarned,
                                            previousBest = encounter.bestScore,
                                            isNewHighScore = encounter.isNewHighScore,
                                            unitSuffix = "★",
                                            bronze = 10,
                                            silver = 22,
                                            gold = 36,
                                            crown = 52
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Button(
                                            onClick = onContinue,
                                            shape = RoundedCornerShape(16.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = SproutEmerald),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("firefly_connect_continue_button")
                                        ) {
                                            Text(stringResource(R.string.croak_chorus_continue), fontWeight = FontWeight.ExtraBold)
                                        }
                                    }
                                }
                            }
                        }

                        if (phase == SwarmPhase.PLAYING) {
                            Text(
                                text = "Drag across 2+ matching colours • Prism fireflies are wild!",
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

        if (phase == SwarmPhase.PAUSED) {
            MiniGamePauseOverlay(
                gameTitle = "Firefly Swarm!",
                onResume = { phase = SwarmPhase.PLAYING },
                onFinishEarly = { finishGame() }
            )
        }
    }
}
