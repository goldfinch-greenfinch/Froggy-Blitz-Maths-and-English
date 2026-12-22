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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material.icons.rounded.Favorite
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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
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
import com.example.domain.gamification.LeapPadKind
import com.example.domain.gamification.LilyPadLeapEngine
import com.example.domain.gamification.LilyPadLeapResult
import com.example.domain.gamification.RiverRow
import com.example.domain.gamification.RiverRowKind
import com.example.domain.gamification.RowJumpOutcome
import com.example.domain.gamification.WorldEncounter
import com.example.ui.theme.FrogGold
import com.example.ui.theme.SproutEmerald
import com.example.ui.theme.SunnyAmber
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

private enum class LeapPhase { READY, COUNTDOWN, PLAYING, PAUSED, FINISHED }

private data class LeapBurstParticle(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val color: Color,
    val sizeDp: Float,
    val life: Float = 1f
)

private data class LeapPopup(
    val id: Int,
    val x: Float,
    val y: Float,
    val text: String,
    val color: Color,
    val life: Float = 1f
)

private data class ActiveRowHop(
    val startX: Float,
    val startRow: Float,
    val targetX: Float,
    val targetRow: Int,
    val targetPadId: Int? = null,
    val progress: Float = 0f,
    val durationSec: Float = 0.18f,
    val isSuperBounce: Boolean = false
)

private const val VISIBLE_ROWS_SPAN = 5.4f

@Composable
fun LilyPadLeapEncounterOverlay(
    encounter: WorldEncounter.LilyPadLeap,
    onJumpSound: (Boolean) -> Unit,
    onLandSound: (Boolean) -> Unit,
    onSplashSound: () -> Unit,
    onFinish: (LilyPadLeapResult) -> Unit,
    onContinue: () -> Unit
) {
    val haptics = rememberFroggyHaptics()
    val frogCtx = LocalMiniGameFrog.current
    val sounds = LocalMiniGameSounds.current
    val reducedMotion = LocalReducedMotion.current
    val density = LocalDensity.current

    var nextPadId by remember { mutableIntStateOf(1) }
    fun buildInitialRows(): List<RiverRow> =
        (0..9).map { idx -> LilyPadLeapEngine.generateRow(idx, { nextPadId++ }, Random.Default) }

    var phase by remember {
        mutableStateOf(if (encounter.isFinished) LeapPhase.FINISHED else LeapPhase.READY)
    }
    var countdownValue by remember { mutableIntStateOf(3) }
    var elapsedSec by remember { mutableFloatStateOf(0f) }
    var lives by remember { mutableIntStateOf(LilyPadLeapEngine.INITIAL_LIVES) }
    var rows by remember { mutableStateOf(buildInitialRows()) }
    var currentRow by remember { mutableIntStateOf(0) }
    var cameraRow by remember { mutableFloatStateOf(0f) }
    var frogX by remember { mutableFloatStateOf(0.50f) }
    var standingPadId by remember { mutableIntStateOf(-1) }
    var hopTrigger by remember { mutableIntStateOf(0) }
    var activeHop by remember { mutableStateOf<ActiveRowHop?>(null) }
    var arenaSize by remember { mutableStateOf(IntSize(1, 1)) }
    var shakeTimer by remember { mutableFloatStateOf(0f) }
    var idleCrackSec by remember { mutableFloatStateOf(0f) }
    var pendingMushroomRow by remember { mutableIntStateOf(-1) }
    var pendingMushroomTargetPadId by remember { mutableIntStateOf(-1) }
    var mushroomSquishTimer by remember { mutableFloatStateOf(0f) }

    var liveStars by remember { mutableIntStateOf(encounter.starsEarned) }
    var padsLanded by remember { mutableIntStateOf(encounter.padsLanded) }
    var dragonfliesCaught by remember { mutableIntStateOf(encounter.dragonfliesCaught) }
    var combo by remember { mutableIntStateOf(0) }
    var bestCombo by remember { mutableIntStateOf(encounter.bestCombo) }
    var particles by remember { mutableStateOf<List<LeapBurstParticle>>(emptyList()) }
    var popups by remember { mutableStateOf<List<LeapPopup>>(emptyList()) }
    var nextPopupId by remember { mutableIntStateOf(1) }
    var hasReportedFinish by remember { mutableStateOf(encounter.isFinished) }
    var splashedOut by remember { mutableStateOf(encounter.splashedOut) }

    val padPath = remember { Path() }

    val ambient = rememberInfiniteTransition(label = "river_ambient")
    val wavePhase by ambient.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(2800, easing = LinearEasing), RepeatMode.Restart),
        label = "river_wave"
    )

    fun spawnBurst(nx: Float, ny: Float, color: Color, count: Int = 10) {
        val fresh = (0 until count).map { i ->
            val ang = (i * (2f * PI.toFloat() / count)) + Random.nextFloat() * 0.3f
            val spd = 0.18f + Random.nextFloat() * 0.24f
            LeapBurstParticle(nx, ny, cos(ang) * spd, sin(ang) * spd - 0.08f, color, 4f + Random.nextFloat() * 3.5f)
        }
        particles = (particles + fresh).takeLast(48)
    }

    fun finishGame(outOfLives: Boolean) {
        if (hasReportedFinish) return
        hasReportedFinish = true
        splashedOut = outOfLives
        phase = LeapPhase.FINISHED
        onFinish(
            LilyPadLeapEngine.calculateResult(
                rawStars = liveStars,
                padsLanded = padsLanded,
                dragonfliesCaught = dragonfliesCaught,
                bestCombo = bestCombo,
                splashedOut = outOfLives
            )
        )
    }

    fun screenYForRow(rowFloat: Float): Float {
        val rel = rowFloat - cameraRow
        // Row 0 sits comfortably at 0.84 height; upward rows march toward 0.12 height
        return 0.84f - (rel / VISIBLE_ROWS_SPAN) * 0.84f
    }

    fun triggerJumpTo(targetXNormalized: Float) {
        if (phase != LeapPhase.PLAYING || activeHop != null || pendingMushroomRow >= 0) return
        val nextRowIdx = currentRow + 1
        if (rows.none { it.rowIndex == nextRowIdx }) return
        // Honest aim: jump directly to where the player tapped so open water splashes!
        val aimX = targetXNormalized.coerceIn(0.06f, 0.94f)
        activeHop = ActiveRowHop(
            startX = frogX,
            startRow = currentRow.toFloat(),
            targetX = aimX,
            targetRow = nextRowIdx,
            progress = 0f,
            durationSec = 0.18f,
            isSuperBounce = false
        )
        hopTrigger += 1
        idleCrackSec = 0f
        onJumpSound(false)
        haptics.tap()
    }

    LaunchedEffect(encounter.isFinished) {
        if (encounter.isFinished) {
            phase = LeapPhase.FINISHED
            hasReportedFinish = true
        }
    }

    MiniGameLifecycleAutoPause(enabled = phase == LeapPhase.PLAYING) { phase = LeapPhase.PAUSED }
    BackHandler(enabled = phase == LeapPhase.PLAYING) { phase = LeapPhase.PAUSED }

    LaunchedEffect(phase) {
        if (phase != LeapPhase.COUNTDOWN) return@LaunchedEffect
        for (tick in listOf(3, 2, 1, 0)) {
            countdownValue = tick
            sounds.onCountdownTick(tick == 0)
            delay(if (tick == 0) 360L else 520L)
        }
        phase = LeapPhase.PLAYING
    }

    LaunchedEffect(phase) {
        if (phase != LeapPhase.PLAYING) return@LaunchedEffect
        var lastNanos = withFrameNanos { it }
        while (phase == LeapPhase.PLAYING) {
            val now = withFrameNanos { it }
            val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
            lastNanos = now

            elapsedSec += dt
            if (elapsedSec >= LilyPadLeapEngine.ROUND_DURATION_SECONDS) {
                finishGame(outOfLives = false)
                break
            }

            if (shakeTimer > 0f) shakeTimer = (shakeTimer - dt).coerceAtLeast(0f)

            // Drift horizontal rows smoothly
            rows = LilyPadLeapEngine.stepRows(rows, dt)

            // Ensure buffer rows ahead
            val maxRow = rows.maxOfOrNull { it.rowIndex } ?: 0
            if (maxRow < currentRow + 8) {
                val extra = ((maxRow + 1)..(currentRow + 9)).map { idx ->
                    LilyPadLeapEngine.generateRow(idx, { nextPadId++ }, Random.Default)
                }
                rows = (rows + extra).filter { it.rowIndex >= currentRow - 2 }
            }

            // Smooth camera follow upward
            val desiredCamera = (currentRow - 0.5f).coerceAtLeast(0f)
            cameraRow += (desiredCamera - cameraRow) * (dt * 7.5f).coerceAtMost(1f)

            val hop = activeHop
            if (hop == null) {
                val curRowObj = rows.firstOrNull { it.rowIndex == currentRow }
                val standingPad = curRowObj?.pads?.firstOrNull { it.id == standingPadId }

                if (pendingMushroomRow >= 0) {
                    // Brief bouncy squish anticipation while perched securely on the mushroom cap
                    if (standingPad != null) {
                        frogX = standingPad.x.coerceIn(0.08f, 0.92f)
                    }
                    mushroomSquishTimer -= dt
                    val boostRow = rows.firstOrNull { it.rowIndex == pendingMushroomRow }
                    if (mushroomSquishTimer <= 0f) {
                        val safePad = boostRow?.let { LilyPadLeapEngine.pickMushroomLandingPad(it, frogX) }
                        val launchRow = pendingMushroomRow
                        pendingMushroomRow = -1
                        pendingMushroomTargetPadId = -1
                        if (safePad != null) {
                            activeHop = ActiveRowHop(
                                startX = frogX,
                                startRow = currentRow.toFloat(),
                                targetX = safePad.x.coerceIn(0.12f, 0.88f),
                                targetRow = launchRow,
                                targetPadId = safePad.id,
                                progress = 0f,
                                durationSec = 0.36f,
                                isSuperBounce = true
                            )
                            hopTrigger += 1
                            onJumpSound(true)
                        }
                    } else if (boostRow != null) {
                        val candidate = boostRow.pads.firstOrNull { it.id == pendingMushroomTargetPadId && it.x in 0.12f..0.88f }
                            ?: LilyPadLeapEngine.pickMushroomLandingPad(boostRow, frogX)
                        pendingMushroomTargetPadId = candidate?.id ?: -1
                    }
                } else {
                    if (curRowObj != null && curRowObj.flowSpeedPerSec != 0f) {
                        frogX = standingPad?.x ?: (frogX + curRowObj.flowSpeedPerSec * dt)
                        // Drifted off screen edges -> single-fall splash!
                        if (frogX < 0.03f || frogX > 0.97f) {
                            lives -= 1
                            combo = 0
                            shakeTimer = 0.25f
                            onSplashSound()
                            haptics.errorBump()
                            spawnBurst(frogX.coerceIn(0.08f, 0.92f), screenYForRow(currentRow.toFloat()), Color(0xFFB3E5FC), 16)
                            popups = popups + LeapPopup(nextPopupId++, frogX.coerceIn(0.18f, 0.82f), screenYForRow(currentRow.toFloat()) - 0.06f, "SPLASH!", Color(0xFFFF8A80))
                            if (lives <= 0) {
                                finishGame(outOfLives = true)
                                break
                            }
                            val safe = curRowObj.pads.minByOrNull { abs(it.x - 0.50f) }
                            frogX = safe?.x?.coerceIn(0.18f, 0.82f) ?: 0.50f
                            standingPadId = safe?.id ?: -1
                        }
                    }
                    // Check fragile cracked pad timer
                    if (standingPad?.kind == LeapPadKind.FRAGILE) {
                        idleCrackSec += dt
                        if (idleCrackSec >= LilyPadLeapEngine.FRAGILE_SINK_TIME_SEC) {
                            idleCrackSec = 0f
                            lives -= 1
                            combo = 0
                            shakeTimer = 0.22f
                            onSplashSound()
                            haptics.errorBump()
                            spawnBurst(frogX.coerceIn(0.08f, 0.92f), screenYForRow(currentRow.toFloat()), Color(0xFFFFCC80), 14)
                            popups = popups + LeapPopup(nextPopupId++, frogX.coerceIn(0.18f, 0.82f), screenYForRow(currentRow.toFloat()) - 0.06f, "CRACK!", Color(0xFFFFCC80))
                            if (lives <= 0) {
                                finishGame(outOfLives = true)
                                break
                            }
                            val fallback = curRowObj.pads.firstOrNull { it.kind != LeapPadKind.FRAGILE } ?: curRowObj.pads.firstOrNull()
                            frogX = fallback?.x?.coerceIn(0.18f, 0.82f) ?: 0.50f
                            standingPadId = fallback?.id ?: -1
                        }
                    } else {
                        idleCrackSec = 0f
                    }
                }
            } else {
                val nextProg = (hop.progress + dt / hop.durationSec).coerceAtMost(1f)
                val nextRowObj = rows.firstOrNull { it.rowIndex == hop.targetRow }

                var resolvedTargetPadId = hop.targetPadId
                val trackedX = if (hop.isSuperBounce && nextRowObj != null) {
                    val liveTarget = nextRowObj.pads.firstOrNull { it.id == resolvedTargetPadId && it.x in 0.08f..0.92f }
                        ?: LilyPadLeapEngine.pickMushroomLandingPad(nextRowObj, frogX)?.also {
                            resolvedTargetPadId = it.id
                        }
                    liveTarget?.x?.coerceIn(0.10f, 0.90f) ?: hop.targetX
                } else {
                    // Normal hops land strictly where the player tapped in screen space
                    hop.targetX
                }
                frogX = hop.startX + (trackedX - hop.startX) * nextProg

                if (nextProg >= 1f) {
                    activeHop = null
                    val landedRow = rows.firstOrNull { it.rowIndex == hop.targetRow }
                    if (landedRow == null) {
                        currentRow = hop.targetRow
                    } else if (hop.isSuperBounce) {
                        // Guaranteed clean center landing from a mushroom bounce — never chains or splashes!
                        val safePad = landedRow.pads.firstOrNull { it.id == resolvedTargetPadId }
                            ?: LilyPadLeapEngine.pickMushroomLandingPad(landedRow, trackedX)
                        currentRow = landedRow.rowIndex
                        if (safePad != null) {
                            frogX = safePad.x.coerceIn(0.08f, 0.92f)
                            standingPadId = safePad.id
                            val caughtDragonfly = safePad.hasDragonfly && !safePad.dragonflyCollected
                            val stars = LeapPadKind.CLASSIC.starValue +
                                (if (caughtDragonfly) LilyPadLeapEngine.DRAGONFLY_BONUS_STARS else 0) +
                                (if (combo >= 3) 1 else 0)
                            padsLanded += 1
                            combo += 1
                            if (combo > bestCombo) bestCombo = combo
                            liveStars = (liveStars + stars).coerceAtMost(LilyPadLeapEngine.MAX_STAR_REWARD_CAP)
                            if (caughtDragonfly) dragonfliesCaught += 1
                            if (caughtDragonfly) {
                                rows = rows.map { r ->
                                    if (r.rowIndex != landedRow.rowIndex) r
                                    else r.copy(pads = r.pads.map { p ->
                                        if (p.id == safePad.id) p.copy(dragonflyCollected = true) else p
                                    })
                                }
                            }
                            onLandSound(false)
                            haptics.success()
                            val sy = screenYForRow(currentRow.toFloat())
                            spawnBurst(frogX, sy, Color(0xFFA5D6A7), 10)
                            val label = if (caughtDragonfly) "+${stars}★ FLY!" else "+${stars}★"
                            popups = popups + LeapPopup(nextPopupId++, frogX.coerceIn(0.18f, 0.82f), sy - 0.08f, label, if (caughtDragonfly) FrogGold else Color(0xFFB9F6CA))
                        }
                    } else {
                        when (val outcome = LilyPadLeapEngine.evaluateLanding(trackedX, landedRow, combo)) {
                            is RowJumpOutcome.Landed -> {
                                currentRow = landedRow.rowIndex
                                frogX = outcome.pad.x.coerceIn(0.08f, 0.92f)
                                standingPadId = outcome.pad.id
                                padsLanded += 1
                                combo += 1
                                if (combo > bestCombo) bestCombo = combo
                                liveStars = (liveStars + outcome.starsGained).coerceAtMost(LilyPadLeapEngine.MAX_STAR_REWARD_CAP)
                                if (outcome.caughtDragonfly) dragonfliesCaught += 1
                                rows = rows.map { r ->
                                    if (r.rowIndex != landedRow.rowIndex) r
                                    else r.copy(pads = r.pads.map { p ->
                                        if (p.id == outcome.pad.id) p.copy(dragonflyCollected = p.dragonflyCollected || outcome.caughtDragonfly)
                                        else p
                                    })
                                }
                                onLandSound(outcome.isMushroomSuperBounce)
                                haptics.success()
                                val sy = screenYForRow(currentRow.toFloat())
                                spawnBurst(frogX, sy, if (outcome.isMushroomSuperBounce) FrogGold else Color(0xFFA5D6A7), if (outcome.isMushroomSuperBounce) 14 else 8)
                                val label = buildString {
                                    append("+${outcome.starsGained}★")
                                    if (outcome.caughtDragonfly) append(" FLY!")
                                    else if (outcome.isMushroomSuperBounce) append(" BOING!")
                                    else if (outcome.isPerfectCenter) append(" NICE!")
                                }
                                popups = popups + LeapPopup(nextPopupId++, frogX.coerceIn(0.18f, 0.82f), sy - 0.08f, label, if (outcome.isMushroomSuperBounce || outcome.caughtDragonfly) FrogGold else Color(0xFFB9F6CA))

                                // Red Mushroom briefly squishes, then launches cleanly to an on-screen classic pad 2 rows up!
                                if (outcome.isMushroomSuperBounce) {
                                    val boostRowIdx = currentRow + 2
                                    val boostRow = rows.firstOrNull { it.rowIndex == boostRowIdx }
                                    pendingMushroomRow = boostRowIdx
                                    mushroomSquishTimer = LilyPadLeapEngine.MUSHROOM_SQUISH_DELAY_SEC
                                    pendingMushroomTargetPadId = boostRow?.let {
                                        LilyPadLeapEngine.pickMushroomLandingPad(it, frogX)?.id
                                    } ?: -1
                                }
                            }
                            RowJumpOutcome.Splashed -> {
                                lives -= 1
                                combo = 0
                                shakeTimer = 0.28f
                                onSplashSound()
                                haptics.errorBump()
                                val sy = screenYForRow(hop.targetRow.toFloat())
                                spawnBurst(trackedX.coerceIn(0.08f, 0.92f), sy, Color(0xFFB3E5FC), 16)
                                popups = popups + LeapPopup(nextPopupId++, trackedX.coerceIn(0.18f, 0.82f), sy - 0.06f, "SPLASH!", Color(0xFFFF8A80))
                                if (lives <= 0) {
                                    finishGame(outOfLives = true)
                                    break
                                }
                                val prevRow = rows.firstOrNull { it.rowIndex == currentRow }
                                val rescue = prevRow?.pads?.minByOrNull { abs(it.x - frogX) }
                                frogX = rescue?.x?.coerceIn(0.16f, 0.84f) ?: 0.50f
                                standingPadId = rescue?.id ?: -1
                            }
                        }
                    }
                } else {
                    activeHop = hop.copy(targetX = trackedX, targetPadId = resolvedTargetPadId, progress = nextProg)
                }
            }

            particles = particles.map {
                it.copy(x = it.x + it.vx * dt, y = it.y + it.vy * dt, vy = it.vy + 0.5f * dt, life = it.life - dt * 2.1f)
            }.filter { it.life > 0f }
            popups = popups.map { it.copy(y = it.y - dt * 0.14f, life = it.life - dt * 1.25f) }.filter { it.life > 0f }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.58f))
            .clickable(enabled = true, onClick = {})
            .testTag("lily_pad_leap_overlay"),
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
                        // Header bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MiniGameFrogPilotBadge(size = 38.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.lily_leap_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = if (phase == LeapPhase.PLAYING || phase == LeapPhase.PAUSED) {
                                        "Row ${currentRow + 1} • Best ${encounter.bestScore} ★"
                                    } else {
                                        stringResource(R.string.mini_game_best_label, "${encounter.bestScore} ★")
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (phase == LeapPhase.PLAYING || phase == LeapPhase.PAUSED) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (lives > 0) Color(0x1EE53935) else Color(0x2078909C),
                                    border = BorderStroke(1.dp, if (lives > 0) Color(0x55E53935) else Color.Transparent)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Favorite,
                                            contentDescription = null,
                                            tint = if (lives > 0) Color(0xFFE53935) else Color(0x5578909C),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "1-fall",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (lives > 0) Color(0xFFC62828) else Color(0xFF607D8B)
                                        )
                                    }
                                }
                                MiniGamePauseButton(
                                    onClick = { phase = LeapPhase.PAUSED },
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        if (phase == LeapPhase.PLAYING || phase == LeapPhase.PAUSED) {
                            val remaining = (LilyPadLeapEngine.ROUND_DURATION_SECONDS - elapsedSec).coerceAtLeast(0f)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.Timer, contentDescription = null, tint = SproutEmerald, modifier = Modifier.size(16.dp))
                                LinearProgressIndicator(
                                    progress = { (remaining / LilyPadLeapEngine.ROUND_DURATION_SECONDS).coerceIn(0f, 1f) },
                                    color = if (remaining < 7f) Color(0xFFE65100) else SproutEmerald,
                                    trackColor = SproutEmerald.copy(alpha = 0.16f),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                )
                                Surface(shape = RoundedCornerShape(10.dp), color = FrogGold.copy(alpha = 0.24f)) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFC48600), modifier = Modifier.size(14.dp))
                                        Text("$liveStars", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = Color(0xFF7A4E00))
                                    }
                                }
                            }
                        }

                        // Lush River Arena
                        val shakeOffsetPx = if (shakeTimer > 0f && !reducedMotion) sin(shakeTimer * 65f) * 8f else 0f
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(arenaHeight + 24.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .onSizeChanged { arenaSize = it }
                                .graphicsLayer { translationX = shakeOffsetPx }
                                .pointerInput(phase, currentRow) {
                                    if (phase != LeapPhase.PLAYING) return@pointerInput
                                    detectTapGestures { offset ->
                                        val w = arenaSize.width.coerceAtLeast(1).toFloat()
                                        triggerJumpTo(offset.x / w)
                                    }
                                }
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val w = size.width
                                val h = size.height

                                // Rich sunlit river depth gradient
                                drawRect(
                                    brush = Brush.verticalGradient(
                                        listOf(Color(0xFF0A4F68), Color(0xFF0D7A8E), Color(0xFF159AA8), Color(0xFF0E6E7D))
                                    )
                                )

                                // Horizontal shimmering water bands for each visible river row
                                rows.forEach { row ->
                                    val ry = screenYForRow(row.rowIndex.toFloat()) * h
                                    if (ry < -60f || ry > h + 60f) return@forEach

                                    if (row.kind == RiverRowKind.START_BANK) {
                                        // Mossy south bank with pebbles & grass!
                                        drawRect(
                                            brush = Brush.verticalGradient(
                                                listOf(Color(0xFF56A846), Color(0xFF3A8233))
                                            ),
                                            topLeft = Offset(0f, ry - 26.dp.toPx()),
                                            size = Size(w, h - (ry - 26.dp.toPx()) + 16.dp.toPx())
                                        )
                                        drawLine(
                                            color = Color(0xFFB2FF59).copy(alpha = 0.45f),
                                            start = Offset(0f, ry - 26.dp.toPx()),
                                            end = Offset(w, ry - 26.dp.toPx()),
                                            strokeWidth = 4.dp.toPx()
                                        )
                                        for (g in 0..8) {
                                            val gx = (g + 0.5f) * (w / 9f)
                                            drawCircle(Color(0xFF81C784).copy(alpha = 0.45f), 8.dp.toPx(), Offset(gx, ry + 14.dp.toPx()))
                                            if (g % 2 == 0) {
                                                drawCircle(Color(0xFFFFEB3B), 3.dp.toPx(), Offset(gx + 10.dp.toPx(), ry + 6.dp.toPx()))
                                            }
                                        }
                                        return@forEach
                                    }

                                    // Alternating subtle current lane shading + flow ripples
                                    if (row.rowIndex % 2 == 0) {
                                        drawRect(
                                            color = Color.White.copy(alpha = 0.055f),
                                            topLeft = Offset(0f, ry - 26.dp.toPx()),
                                            size = Size(w, 52.dp.toPx())
                                        )
                                    }
                                    if (row.flowSpeedPerSec != 0f) {
                                        val dirSign = if (row.flowSpeedPerSec > 0f) 1f else -1f
                                        val drift = if (reducedMotion) 0f else (elapsedSec * row.flowSpeedPerSec * w) % 72f
                                        var x = -72f
                                        while (x < w + 72f) {
                                            val lx = x + drift
                                            drawLine(
                                                color = Color.White.copy(alpha = 0.17f),
                                                start = Offset(lx, ry),
                                                end = Offset(lx + 24f * dirSign, ry),
                                                strokeWidth = 2.dp.toPx(),
                                                cap = StrokeCap.Round
                                            )
                                            x += 72f
                                        }
                                    }

                                    val isNextRow = row.rowIndex == currentRow + 1 && phase == LeapPhase.PLAYING && pendingMushroomRow < 0

                                    // Draw each lily pad or bouncy mushroom in the row
                                    row.pads.forEach { pad ->
                                        val cx = pad.x * w
                                        val rx = pad.halfWidthFrac * w
                                        val ryPad = 21.dp.toPx()
                                        val standingCrack = pad.id == standingPadId && pad.kind == LeapPadKind.FRAGILE
                                        val isMushroomSquishing = pad.id == standingPadId && pendingMushroomRow >= 0 && pad.kind == LeapPadKind.MUSHROOM
                                        val isBounceTarget = (pad.id == pendingMushroomTargetPadId && pendingMushroomRow == row.rowIndex) ||
                                            (activeHop?.isSuperBounce == true && activeHop?.targetPadId == pad.id && activeHop?.targetRow == row.rowIndex)
                                        val wobble = if (standingCrack && !reducedMotion) sin(elapsedSec * 45f) * 3.dp.toPx() else 0f

                                        // Pulsing unmistakable "TAP HERE" halo on every pad in the very next row!
                                        if (isNextRow) {
                                            val pulse = 1.0f + 0.10f * sin(wavePhase * 3f + pad.id)
                                            drawOval(
                                                color = FrogGold.copy(alpha = 0.34f),
                                                topLeft = Offset(cx - rx * pulse - 4.dp.toPx(), ry - ryPad * pulse - 3.dp.toPx()),
                                                size = Size(rx * 2f * pulse + 8.dp.toPx(), ryPad * 2f * pulse + 6.dp.toPx()),
                                                style = Stroke(width = 3.dp.toPx())
                                            )
                                        }

                                        // Bright landing ring on the destination lily pad during a mushroom bounce!
                                        if (isBounceTarget) {
                                            val ringPulse = 1.12f + 0.10f * sin(wavePhase * 6f)
                                            drawOval(
                                                color = Color(0xFFFFF176).copy(alpha = 0.85f),
                                                topLeft = Offset(cx - rx * ringPulse - 5.dp.toPx(), ry - ryPad * ringPulse - 4.dp.toPx()),
                                                size = Size(rx * 2f * ringPulse + 10.dp.toPx(), ryPad * 2f * ringPulse + 8.dp.toPx()),
                                                style = Stroke(width = 3.5.dp.toPx())
                                            )
                                        }

                                        // Shadow in water
                                        drawOval(
                                            color = Color(0xFF042B36).copy(alpha = 0.38f),
                                            topLeft = Offset(cx - rx + wobble, ry - ryPad + 5.dp.toPx()),
                                            size = Size(rx * 2f, ryPad * 2f)
                                        )

                                        when (pad.kind) {
                                            LeapPadKind.MUSHROOM -> {
                                                // Cute red bouncy toadstool with squish compression on bounce!
                                                val sx = if (isMushroomSquishing) 1.18f else 1f
                                                val syScale = if (isMushroomSquishing) 0.78f else 1f
                                                val mRx = rx * sx
                                                val mRy = ryPad * syScale
                                                drawOval(
                                                    if (isMushroomSquishing) Color(0xFFFF7043) else Color(0xFFE53935),
                                                    Offset(cx - mRx, ry - mRy),
                                                    Size(mRx * 2f, mRy * 2f)
                                                )
                                                drawOval(Color(0xFFFF8A80).copy(alpha = 0.38f), Offset(cx - mRx * 0.78f, ry - mRy * 0.76f), Size(mRx * 1.1f, mRy * 0.9f))
                                                drawCircle(Color.White, 4.5.dp.toPx(), Offset(cx - mRx * 0.35f, ry - 4.dp.toPx() * syScale))
                                                drawCircle(Color.White, 5.5.dp.toPx(), Offset(cx + mRx * 0.25f, ry - 2.dp.toPx() * syScale))
                                                drawCircle(Color.White, 3.2.dp.toPx(), Offset(cx - mRx * 0.05f, ry + 7.dp.toPx() * syScale))
                                                drawOval(Color(0xFFB71C1C), Offset(cx - mRx, ry - mRy), Size(mRx * 2f, mRy * 2f), style = Stroke(2.dp.toPx()))
                                            }
                                            LeapPadKind.FRAGILE, LeapPadKind.CLASSIC -> {
                                                val base = if (pad.kind == LeapPadKind.FRAGILE) Color(0xFFAFB42B) else Color(0xFF38A14B)
                                                val rim = if (pad.kind == LeapPadKind.FRAGILE) Color(0xFFF0F4C3) else Color(0xFF81C784)
                                                // Real notched lily pad wedge!
                                                padPath.reset()
                                                padPath.arcTo(
                                                    Rect(cx - rx + wobble, ry - ryPad, cx + rx + wobble, ry + ryPad),
                                                    startAngleDegrees = 25f,
                                                    sweepAngleDegrees = 310f,
                                                    forceMoveTo = false
                                                )
                                                padPath.lineTo(cx + wobble, ry)
                                                padPath.close()
                                                drawPath(padPath, color = base)
                                                drawPath(padPath, color = rim, style = Stroke(2.dp.toPx()))
                                                // Radial veins
                                                drawLine(rim.copy(alpha = 0.45f), Offset(cx + wobble, ry), Offset(cx - rx * 0.65f + wobble, ry), strokeWidth = 1.5.dp.toPx())
                                                drawLine(rim.copy(alpha = 0.45f), Offset(cx + wobble, ry), Offset(cx - rx * 0.25f + wobble, ry - ryPad * 0.68f), strokeWidth = 1.5.dp.toPx())
                                                drawLine(rim.copy(alpha = 0.45f), Offset(cx + wobble, ry), Offset(cx - rx * 0.25f + wobble, ry + ryPad * 0.68f), strokeWidth = 1.5.dp.toPx())
                                                // Occasional pink blossom
                                                if (pad.kind == LeapPadKind.CLASSIC && pad.flowerSeed % 3 == 0) {
                                                    val fx = cx - rx * 0.48f
                                                    val fy = ry - ryPad * 0.25f
                                                    drawCircle(Color(0xFFF48FB1), 5.dp.toPx(), Offset(fx, fy))
                                                    drawCircle(FrogGold, 2.2.dp.toPx(), Offset(fx, fy))
                                                }
                                                if (pad.kind == LeapPadKind.FRAGILE) {
                                                    // Clear zig-zag crack line warning!
                                                    drawLine(Color(0xFF5D4037), Offset(cx - rx * 0.45f + wobble, ry - 4.dp.toPx()), Offset(cx + wobble, ry + 2.dp.toPx()), strokeWidth = 2.dp.toPx())
                                                    drawLine(Color(0xFF5D4037), Offset(cx + wobble, ry + 2.dp.toPx()), Offset(cx + rx * 0.35f + wobble, ry - 5.dp.toPx()), strokeWidth = 2.dp.toPx())
                                                }
                                            }
                                        }

                                        // Bonus hovering dragonfly!
                                        if (pad.hasDragonfly && !pad.dragonflyCollected) {
                                            val flap = if (reducedMotion) 0f else sin(wavePhase * 8f + pad.id) * 3.dp.toPx()
                                            val dy = ry - 20.dp.toPx() + sin(wavePhase * 2f + pad.id) * 3.dp.toPx()
                                            drawOval(Color(0xFF80DEEA).copy(alpha = 0.85f), Offset(cx - 14.dp.toPx(), dy - 5.dp.toPx() + flap), Size(12.dp.toPx(), 6.dp.toPx()))
                                            drawOval(Color(0xFF80DEEA).copy(alpha = 0.85f), Offset(cx + 2.dp.toPx(), dy - 5.dp.toPx() - flap), Size(12.dp.toPx(), 6.dp.toPx()))
                                            drawCircle(FrogGold, 5.dp.toPx(), Offset(cx, dy))
                                        }
                                    }
                                }

                                // Burst particles
                                particles.forEach { p ->
                                    drawCircle(
                                        color = p.color.copy(alpha = p.life.coerceIn(0f, 1f)),
                                        radius = p.sizeDp.dp.toPx() * p.life.coerceIn(0.3f, 1f),
                                        center = Offset(p.x * w, p.y * h)
                                    )
                                }
                            }

                            // Render the player's REAL customized frog!
                            val hop = activeHop
                            val frogRowDraw = if (hop != null) {
                                hop.startRow + (hop.targetRow - hop.startRow) * hop.progress
                            } else {
                                currentRow.toFloat()
                            }
                            val frogArcLiftPx = if (hop != null) {
                                val t = hop.progress
                                val peak = if (hop.isSuperBounce) 64f else 38f
                                with(density) { (4f * t * (1f - t) * peak).dp.toPx() }
                            } else 0f
                            val isSquishing = pendingMushroomRow >= 0 && hop == null
                            val frogScaleX = when {
                                hop != null -> 1f + sin(hop.progress * PI.toFloat()) * (if (hop.isSuperBounce) 0.42f else 0.24f)
                                isSquishing -> 1.14f
                                else -> 1f
                            }
                            val frogScaleY = when {
                                hop != null -> 1f + sin(hop.progress * PI.toFloat()) * (if (hop.isSuperBounce) 0.42f else 0.24f)
                                isSquishing -> 0.80f
                                else -> 1f
                            }
                            val frogSizeDp = 58.dp
                            val frogSizePx = with(density) { frogSizeDp.toPx() }
                            val fxPx = frogX * arenaSize.width
                            val fyPx = screenYForRow(frogRowDraw) * arenaSize.height - frogArcLiftPx

                            if (arenaSize.width > 1) {
                                Box(
                                    modifier = Modifier
                                        .offset {
                                            IntOffset(
                                                (fxPx - frogSizePx / 2f).roundToInt(),
                                                (fyPx - frogSizePx * 0.56f).roundToInt()
                                            )
                                        }
                                        .size(frogSizeDp)
                                        .graphicsLayer {
                                            scaleX = frogScaleX
                                            scaleY = frogScaleY
                                        }
                                ) {
                                    ModularFrogCanvas(
                                        appearance = frogCtx.appearance,
                                        equipped = frogCtx.equippedAccessories,
                                        modifier = Modifier.fillMaxSize(),
                                        showLilyPad = false,
                                        animateIdle = true,
                                        hopTrigger = hopTrigger
                                    )
                                }
                            }

                            // Real pixel-anchored floating popups!
                            popups.forEach { pop ->
                                Text(
                                    text = pop.text,
                                    color = pop.color.copy(alpha = pop.life.coerceIn(0f, 1f)),
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.sp,
                                    modifier = Modifier
                                        .offset {
                                            IntOffset(
                                                (pop.x * arenaSize.width - 36f).roundToInt().coerceIn(8, (arenaSize.width - 96).coerceAtLeast(8)),
                                                (pop.y * arenaSize.height).roundToInt().coerceIn(8, (arenaSize.height - 32).coerceAtLeast(8))
                                            )
                                        }
                                )
                            }

                            if (phase == LeapPhase.COUNTDOWN) {
                                MiniGameCountdownOverlay(countdownValue = countdownValue)
                            }

                            androidx.compose.animation.AnimatedVisibility(visible = phase == LeapPhase.READY, enter = fadeIn(), exit = fadeOut()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color(0xFF062C38).copy(alpha = 0.76f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.padding(horizontal = 24.dp)
                                    ) {
                                        Text(
                                            text = "Hop Up the River!",
                                            color = FrogGold,
                                            fontWeight = FontWeight.Black,
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text(
                                            text = "Tap a glowing lily pad in the row ahead to leap! Starts calm, speeds up fast, and one splash ends the run.",
                                            color = Color.White,
                                            style = MaterialTheme.typography.bodyMedium,
                                            textAlign = TextAlign.Center
                                        )
                                        Button(
                                            onClick = { phase = LeapPhase.COUNTDOWN },
                                            shape = RoundedCornerShape(16.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = SproutEmerald),
                                            modifier = Modifier
                                                .height(50.dp)
                                                .testTag("lily_pad_leap_start_button")
                                        ) {
                                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                            Spacer(Modifier.width(6.dp))
                                            Text(stringResource(R.string.lily_leap_start_cta), fontWeight = FontWeight.ExtraBold)
                                        }
                                    }
                                }
                            }

                            androidx.compose.animation.AnimatedVisibility(visible = phase == LeapPhase.FINISHED, enter = fadeIn(), exit = fadeOut()) {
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
                                            text = if (splashedOut && encounter.starsEarned < 8) {
                                                stringResource(R.string.lily_leap_finished_splash)
                                            } else {
                                                stringResource(R.string.lily_leap_finished_great)
                                            },
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold,
                                            style = MaterialTheme.typography.titleMedium,
                                            textAlign = TextAlign.Center
                                        )
                                        Text("+${encounter.starsEarned} ★", color = FrogGold, fontSize = 30.sp, fontWeight = FontWeight.Black)
                                        Text(
                                            text = stringResource(R.string.lily_leap_summary, encounter.padsLanded, encounter.dragonfliesCaught, encounter.bestCombo),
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
                                                .testTag("lily_pad_leap_continue_button")
                                        ) {
                                            Text(stringResource(R.string.croak_chorus_continue), fontWeight = FontWeight.ExtraBold)
                                        }
                                    }
                                }
                            }
                        }

                        if (phase == LeapPhase.PLAYING) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SproutEmerald.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, SproutEmerald.copy(alpha = 0.3f))
                            ) {
                                Text(
                                    text = if (currentRow < 3) {
                                        "Tap a gold-ringed lily pad ahead!"
                                    } else if (currentRow < 7) {
                                        "Time drifting lily pads! One splash ends the run!"
                                    } else {
                                        "Rapids ahead! Hop fast off cracked pads!"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SproutEmerald,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (phase == LeapPhase.PAUSED) {
            MiniGamePauseOverlay(
                gameTitle = stringResource(R.string.lily_leap_title),
                onResume = { phase = LeapPhase.PLAYING },
                onFinishEarly = { finishGame(outOfLives = false) }
            )
        }
    }
}
