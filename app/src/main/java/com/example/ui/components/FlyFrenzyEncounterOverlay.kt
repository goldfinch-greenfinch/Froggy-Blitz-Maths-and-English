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
import com.example.domain.gamification.WorldEncounter
import com.example.ui.theme.FrogGold
import com.example.ui.theme.GentleCoral
import com.example.ui.theme.GentleCoralOnSoft
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.SproutEmerald
import com.example.ui.theme.SproutEmeraldOnSoft
import com.example.ui.theme.SproutEmeraldSoft
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.SunnyAmberOnSoft
import com.example.ui.theme.SunnyAmberSoft
import java.util.Locale
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private enum class FlyFrenzyPhase {
    READY,
    PLAYING,
    FINISHED
}

private data class TongueSnapEffect(
    val targetX: Float,
    val targetY: Float,
    val hit: Boolean,
    val caughtType: FlyType? = null,
    val ageSec: Float = 0f,
    val durationSec: Float = 0.21f
)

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

private data class FlyCatchPopup(
    val id: Int,
    val x: Float,
    val y: Float,
    val starValue: Int,
    val ageSec: Float = 0f,
    val durationSec: Float = 0.65f
)

/**
 * Interactive fast-reflex Fly Frenzy encounter!
 * Buzzing black flies zoom across the pond — tap them quickly so your frog snaps them up
 * with its tongue for 2★, 3★, or 6★ as the swarm speeds up before the timer runs out.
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
    var phase by remember {
        mutableStateOf(if (encounter.isFinished) FlyFrenzyPhase.FINISHED else FlyFrenzyPhase.READY)
    }
    var remainingSec by remember { mutableFloatStateOf(FlyFrenzyEngine.ROUND_DURATION_SECONDS) }
    var flies by remember { mutableStateOf(FlyFrenzyEngine.createInitialFlies()) }
    var nextFlyId by remember { mutableIntStateOf(FlyFrenzyEngine.INITIAL_FLIES_COUNT + 1) }
    var caughtByType by remember { mutableStateOf<Map<FlyType, Int>>(encounter.caughtByType) }
    var liveStars by remember { mutableIntStateOf(encounter.starsEarned) }
    var liveCaught by remember { mutableIntStateOf(encounter.fliesCaught) }
    var tongueEffect by remember { mutableStateOf<TongueSnapEffect?>(null) }
    var popups by remember { mutableStateOf<List<FlyCatchPopup>>(emptyList()) }
    var nextPopupId by remember { mutableIntStateOf(1) }
    var frogHopTrigger by remember { mutableIntStateOf(0) }
    var hasReportedFinish by remember { mutableStateOf(encounter.isFinished) }

    val ambient = rememberInfiniteTransition(label = "fly_frenzy_ambient")
    val waterPhase by ambient.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(3000, easing = LinearEasing), RepeatMode.Restart),
        label = "pond_wave"
    )

    // Sync if ViewModel marks finished
    LaunchedEffect(encounter.isFinished) {
        if (encounter.isFinished) {
            phase = FlyFrenzyPhase.FINISHED
            hasReportedFinish = true
        }
    }

    // Smooth frame-driven simulation loop while READY (gentle preview buzz) or PLAYING
    LaunchedEffect(phase) {
        if (phase == FlyFrenzyPhase.FINISHED) return@LaunchedEffect
        var lastNanos = 0L
        var spawnAccum = 0f

        while (phase == FlyFrenzyPhase.READY || phase == FlyFrenzyPhase.PLAYING) {
            withFrameNanos { frameNanos ->
                if (lastNanos == 0L) {
                    lastNanos = frameNanos
                    return@withFrameNanos
                }
                val dt = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = frameNanos

                val elapsed = (FlyFrenzyEngine.ROUND_DURATION_SECONDS - remainingSec).coerceAtLeast(0f)
                val stepSpeed = if (phase == FlyFrenzyPhase.READY) {
                    0.55f
                } else {
                    FlyFrenzyEngine.speedMultiplierForElapsed(elapsed)
                }
                var updatedFlies = FlyFrenzyEngine.stepFlies(flies, dt, speedMultiplier = stepSpeed)
                spawnAccum += dt

                val targetMax = if (phase == FlyFrenzyPhase.READY) {
                    5
                } else {
                    FlyFrenzyEngine.maxActiveFliesForElapsed(elapsed)
                }
                val spawnInterval = if (phase == FlyFrenzyPhase.READY) {
                    0.7f
                } else {
                    FlyFrenzyEngine.spawnIntervalForElapsed(elapsed)
                }
                if (spawnAccum >= spawnInterval && updatedFlies.size < targetMax) {
                    spawnAccum = 0f
                    updatedFlies = updatedFlies + FlyFrenzyEngine.spawnFly(id = nextFlyId)
                    nextFlyId++
                }
                flies = updatedFlies

                tongueEffect = tongueEffect?.let { eff ->
                    val nextAge = eff.ageSec + dt
                    if (nextAge >= eff.durationSec) null else eff.copy(ageSec = nextAge)
                }

                if (popups.isNotEmpty()) {
                    popups = popups.mapNotNull { p ->
                        val nextAge = p.ageSec + dt
                        if (nextAge >= p.durationSec) null else p.copy(ageSec = nextAge)
                    }
                }

                if (phase == FlyFrenzyPhase.PLAYING) {
                    val nextRemaining = (remainingSec - dt).coerceAtLeast(0f)
                    remainingSec = nextRemaining
                    if (nextRemaining <= 0f) {
                        phase = FlyFrenzyPhase.FINISHED
                        flies = emptyList()
                        if (!hasReportedFinish) {
                            hasReportedFinish = true
                            val result = FlyFrenzyEngine.calculateResult(caughtByType)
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
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 440.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(3.dp, if (isUrgent) GentleCoral else SproutEmerald),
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

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = stringResource(R.string.fly_frenzy_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Fly Star-Value Legend Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FlyLegendChip(
                        type = FlyType.POND_FLY,
                        label = "Black",
                        modifier = Modifier.weight(1f)
                    )
                    FlyLegendChip(
                        type = FlyType.STRIPE_HOVERFLY,
                        label = "Striped",
                        modifier = Modifier.weight(1f)
                    )
                    FlyLegendChip(
                        type = FlyType.ROYAL_GOLD_FLY,
                        label = "Golden",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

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
                        color = if (isUrgent) GentleCoral else SproutEmerald,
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

                // Interactive Pond & Sky Fly-Catching Arena
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xFF0E4D52),
                    border = BorderStroke(2.5.dp, Color(0xFF4AD3C5).copy(alpha = 0.65f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(256.dp)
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
                                        flies = flies,
                                        tapX = tapX,
                                        tapY = tapY
                                    )
                                    if (hit != null) {
                                        val caught = hit.caughtFly
                                        flies = hit.remainingFlies
                                        val nextCount = (caughtByType[caught.type] ?: 0) + 1
                                        caughtByType = caughtByType + (caught.type to nextCount)
                                        liveCaught += 1
                                        liveStars += caught.type.starValue
                                        frogHopTrigger += 1
                                        tongueEffect = TongueSnapEffect(
                                            targetX = caught.x,
                                            targetY = caught.y,
                                            hit = true,
                                            caughtType = caught.type
                                        )
                                        popups = popups + FlyCatchPopup(
                                            id = nextPopupId++,
                                            x = caught.x,
                                            y = caught.y,
                                            starValue = caught.type.starValue
                                        )
                                        onFlyCaughtSound(caught.type.starValue)
                                    } else {
                                        tongueEffect = TongueSnapEffect(
                                            targetX = tapX,
                                            targetY = tapY.coerceAtMost(0.74f),
                                            hit = false,
                                            durationSec = 0.16f
                                        )
                                    }
                                }
                            }
                    ) {
                        val density = LocalDensity.current
                        val arenaW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
                        val arenaH = constraints.maxHeight.toFloat().coerceAtLeast(1f)
                        val frogSizeDp = 82.dp
                        val frogSizePx = with(density) { frogSizeDp.toPx() }
                        val frogLeftPx = (arenaW - frogSizePx) * 0.5f
                        val frogTopPx = (arenaH - frogSizePx - with(density) { 2.dp.toPx() })
                            .coerceAtLeast(arenaH * 0.65f)

                        // Share one animation driver between the frog and foreground tongue so
                        // the tongue stays pixel-locked to the frog's mouth through breathing & hops.
                        val frogAnimDriver = rememberFrogAnimationDriver(
                            animateIdle = true,
                            reactionKey = Triple(frogAppearance, equippedAccessories, frogHopTrigger)
                        )

                        // Layer 1: Sunlit sky, pond water, reeds, lotus & buzzing flies
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawFlyArenaBackdrop(waterPhase = waterPhase)

                            for (fly in flies) {
                                drawBuzzingFly(
                                    center = Offset(fly.x * size.width, fly.y * size.height),
                                    fly = fly
                                )
                            }
                        }

                        // Layer 2: Player's Frog seated on the bottom lily pad
                        Box(
                            modifier = Modifier
                                .offset {
                                    IntOffset(
                                        x = frogLeftPx.roundToInt(),
                                        y = frogTopPx.roundToInt()
                                    )
                                }
                                .size(frogSizeDp)
                        ) {
                            ModularFrogCanvas(
                                appearance = frogAppearance,
                                equipped = equippedAccessories,
                                modifier = Modifier.fillMaxSize(),
                                showLilyPad = true,
                                animateIdle = true,
                                hopTrigger = frogHopTrigger,
                                externalAnimDriver = frogAnimDriver
                            )
                        }

                        // Layer 3 (Foreground ABOVE frog): Open mouth cavity + elastic tongue zapping
                        // squarely out of the frog's mouth toward the tapped fly!
                        if (tongueEffect != null) {
                            Canvas(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("fly_frenzy_tongue_layer")
                            ) {
                                val eff = tongueEffect ?: return@Canvas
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

                                // Open mouth cavity right over the frog's mouth while zapping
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

                                // Organic slight whip curve from mouth to target
                                val dx = tip.x - origin.x
                                val dy = tip.y - origin.y
                                val whipBend = (1f - extend) * 8.dp.toPx() * (if (dx >= 0f) -1f else 1f)
                                val control = Offset(
                                    x = (origin.x + tip.x) * 0.5f + whipBend * 0.35f,
                                    y = (origin.y + tip.y) * 0.5f - kotlin.math.abs(dx) * 0.05f
                                )
                                val tonguePath = Path().apply {
                                    moveTo(origin.x, origin.y)
                                    quadraticTo(control.x, control.y, tip.x, tip.y)
                                }

                                // Outer deep berry rim + bright pink core + glossy highlight ribbon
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
                                val highlightPath = Path().apply {
                                    moveTo(origin.x, origin.y - 1.dp.toPx())
                                    quadraticTo(
                                        control.x,
                                        control.y - 1.3.dp.toPx(),
                                        tip.x,
                                        tip.y - 1.dp.toPx()
                                    )
                                }
                                drawPath(
                                    path = highlightPath,
                                    color = Color(0xFFFFC2D4).copy(alpha = 0.78f),
                                    style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
                                )

                                // Sticky rounded bulbous tongue tip + specular dot
                                val tipR = if (eff.hit) 6.6.dp.toPx() else 4.8.dp.toPx()
                                drawCircle(
                                    color = Color(0xFFC22D58),
                                    radius = tipR + 1.2.dp.toPx(),
                                    center = tip
                                )
                                drawCircle(
                                    color = Color(0xFFFF668B),
                                    radius = tipR,
                                    center = tip
                                )
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.72f),
                                    radius = tipR * 0.32f,
                                    center = Offset(tip.x - tipR * 0.28f, tip.y - tipR * 0.28f)
                                )

                                // Caught fly briefly stuck to retracting tongue tip on its way to the mouth!
                                if (eff.hit && eff.caughtType != null && progress >= 0.45f) {
                                    drawCircle(
                                        color = Color(0xFF15181C),
                                        radius = 4.2.dp.toPx(),
                                        center = tip
                                    )
                                    if (eff.caughtType == FlyType.ROYAL_GOLD_FLY) {
                                        drawCircle(
                                            color = FrogGold,
                                            radius = 2.4.dp.toPx(),
                                            center = tip
                                        )
                                    } else if (eff.caughtType == FlyType.STRIPE_HOVERFLY) {
                                        drawCircle(
                                            color = SunnyAmber,
                                            radius = 2.dp.toPx(),
                                            center = tip
                                        )
                                    }
                                }

                                // Sparkle catch burst at target on hit (or tiny water puff on miss)
                                if (eff.hit && progress < 0.75f) {
                                    val burstP = (progress / 0.75f).coerceIn(0f, 1f)
                                    val burstAlpha = (1f - burstP).coerceIn(0f, 1f)
                                    drawCircle(
                                        color = FrogGold.copy(alpha = burstAlpha * 0.75f),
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
                                            color = if (s % 2 == 0) FrogGold.copy(alpha = burstAlpha)
                                            else Color.White.copy(alpha = burstAlpha)
                                        )
                                    }
                                } else if (!eff.hit && progress in 0.35f..0.85f) {
                                    val missP = ((progress - 0.35f) / 0.50f).coerceIn(0f, 1f)
                                    drawCircle(
                                        color = Color.White.copy(alpha = (1f - missP) * 0.45f),
                                        radius = (5f + missP * 12f).dp.toPx(),
                                        center = target,
                                        style = Stroke(width = 1.4.dp.toPx())
                                    )
                                }
                            }
                        }

                        // Floating +Star popups where each fly was eaten (smooth whole-pill fade & pop)
                        popups.forEach { popup ->
                            val p = (popup.ageSec / popup.durationSec).coerceIn(0f, 1f)
                            val risePx = with(density) { (30.dp * p).toPx() }
                            val fadeAlpha = (1f - p * p).coerceIn(0f, 1f)
                            val popScale = if (p < 0.2f) 0.75f + (p / 0.2f) * 0.32f else 1.07f - p * 0.10f
                            val pillHalfW = with(density) { 26.dp.toPx() }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (popup.starValue >= FlyType.ROYAL_GOLD_FLY.starValue) FrogGold else Color(0xFFFFF5D6),
                                border = BorderStroke(1.3.dp, SunnyAmber),
                                shadowElevation = 3.dp,
                                modifier = Modifier
                                    .offset {
                                        IntOffset(
                                            x = (popup.x * arenaW - pillHalfW).roundToInt()
                                                .coerceIn(8, (arenaW - pillHalfW * 2.2f).roundToInt().coerceAtLeast(8)),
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
                                    text = "+${popup.starValue} ★",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = SunnyAmberOnSoft,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }

                        if (phase == FlyFrenzyPhase.PLAYING && liveSpeedMultiplier >= 1.15f) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (liveSpeedMultiplier >= 1.55f) GentleCoral.copy(alpha = 0.90f) else Color(0xFF06251F).copy(alpha = 0.76f),
                                border = BorderStroke(1.dp, if (liveSpeedMultiplier >= 1.55f) Color.White.copy(alpha = 0.85f) else SunnyAmber),
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(10.dp)
                                    .testTag("fly_frenzy_speed_badge")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Bolt,
                                        contentDescription = null,
                                        tint = if (liveSpeedMultiplier >= 1.55f) Color.White else FrogGold,
                                        modifier = Modifier.size(13.dp)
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
                                        text = stringResource(R.string.mini_game_best_label, "$displayBest ★"),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        // Ready prompt pill overlaid lightly above frog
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
                    }
                }

                // Result summary banner when round finishes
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
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                if (encounter.isNewHighScore) {
                                    NewHighScoreBadge(modifier = Modifier.testTag("fly_frenzy_new_high_badge"))
                                    Spacer(modifier = Modifier.height(6.dp))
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
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "$displayCaught flies eaten  •  +$displayStars Gold Stars!",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = InkCharcoal,
                                    textAlign = TextAlign.Center
                                )
                                if (displayBest > 0) {
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = stringResource(R.string.mini_game_best_label, "$displayBest ★"),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = SproutEmeraldOnSoft
                                    )
                                }
                                if (displayByType.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(6.dp))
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
                                                        text = "${count}× (${type.starValue}★)",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = InkCharcoal,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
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
                                flies = FlyFrenzyEngine.createInitialFlies()
                                nextFlyId = FlyFrenzyEngine.INITIAL_FLIES_COUNT + 1
                                caughtByType = emptyMap()
                                liveStars = 0
                                liveCaught = 0
                                popups = emptyList()
                                phase = FlyFrenzyPhase.PLAYING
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
                    FlyFrenzyPhase.PLAYING -> {
                        Text(
                            text = "Quick! Tap the buzzing black flies! ($displayCaught eaten)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = SproutEmerald,
                            textAlign = TextAlign.Center
                        )
                    }
                    FlyFrenzyPhase.FINISHED -> {
                        Button(
                            onClick = onContinue,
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

@Composable
private fun FlyLegendChip(
    type: FlyType,
    label: String,
    modifier: Modifier = Modifier
) {
    val bgColor = when (type) {
        FlyType.POND_FLY -> Color(0xFFF1F5F4)
        FlyType.STRIPE_HOVERFLY -> Color(0xFFFFF5DC)
        FlyType.ROYAL_GOLD_FLY -> Color(0xFFFFF0B8)
    }
    val borderColor = when (type) {
        FlyType.POND_FLY -> Color(0xFF9EB5AE)
        FlyType.STRIPE_HOVERFLY -> SunnyAmber
        FlyType.ROYAL_GOLD_FLY -> FrogGold
    }
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = BorderStroke(1.2.dp, borderColor),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Canvas(modifier = Modifier.size(18.dp)) {
                drawMiniFlyGlyph(type)
            }
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "$label ${type.starValue}★",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                fontWeight = FontWeight.ExtraBold,
                color = InkCharcoal,
                maxLines = 1
            )
        }
    }
}

private fun DrawScope.drawFlyArenaBackdrop(waterPhase: Float) {
    val waterTop = size.height * 0.72f
    // Warm sunlit sky above the pond
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF72D6EC),
                Color(0xFFBDF3E8),
                Color(0xFFE7FAEA)
            ),
            startY = 0f,
            endY = waterTop
        ),
        size = Size(size.width, waterTop)
    )

    // Soft glowing sun in upper-left sky
    val sunCenter = Offset(size.width * 0.14f, size.height * 0.16f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFF7C2).copy(alpha = 0.85f), Color(0xFFFFE57F).copy(alpha = 0.25f), Color.Transparent),
            center = sunCenter,
            radius = 38.dp.toPx()
        ),
        radius = 38.dp.toPx(),
        center = sunCenter
    )
    drawCircle(color = Color(0xFFFFFBE0), radius = 12.dp.toPx(), center = sunCenter)

    // Gentle drifting soft sky clouds
    val cloudDrift = sin(waterPhase * 0.5f) * 8.dp.toPx()
    listOf(
        Triple(0.34f, 0.15f, 1.0f),
        Triple(0.74f, 0.20f, 0.82f)
    ).forEach { (cxFrac, cyFrac, sc) ->
        val cx = size.width * cxFrac + cloudDrift * sc
        val cy = size.height * cyFrac
        val col = Color.White.copy(alpha = 0.58f)
        drawOval(col, Offset(cx - 22.dp.toPx() * sc, cy - 7.dp.toPx() * sc), Size(44.dp.toPx() * sc, 14.dp.toPx() * sc))
        drawCircle(col, 9.dp.toPx() * sc, Offset(cx - 8.dp.toPx() * sc, cy - 5.dp.toPx() * sc))
        drawCircle(col, 11.dp.toPx() * sc, Offset(cx + 6.dp.toPx() * sc, cy - 6.dp.toPx() * sc))
    }

    // Distant lush misty pond banks along the horizon
    val farHills = Path().apply {
        moveTo(0f, waterTop)
        quadraticTo(size.width * 0.22f, waterTop - 26.dp.toPx(), size.width * 0.46f, waterTop - 8.dp.toPx())
        quadraticTo(size.width * 0.74f, waterTop - 28.dp.toPx(), size.width, waterTop - 6.dp.toPx())
        lineTo(size.width, waterTop)
        close()
    }
    drawPath(farHills, color = Color(0xFF45B387).copy(alpha = 0.42f))

    // Sunlit pond water along bottom
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF198B8B), Color(0xFF106369), Color(0xFF093B42)),
            startY = waterTop,
            endY = size.height
        ),
        topLeft = Offset(0f, waterTop),
        size = Size(size.width, size.height - waterTop)
    )
    // Bright horizon water highlight band
    drawLine(
        color = Color(0xFFA6FAF0).copy(alpha = 0.42f),
        start = Offset(0f, waterTop + 1.dp.toPx()),
        end = Offset(size.width, waterTop + 1.dp.toPx()),
        strokeWidth = 2.dp.toPx()
    )

    // Gentle sunlit water shimmer streaks
    for (i in 0 until 5) {
        val sx = ((waterPhase * 18f + i * 82f) % (size.width + 64f)) - 32f
        val sy = waterTop + (size.height - waterTop) * (0.18f + i * 0.17f)
        drawLine(
            color = Color(0xFF9DF8F0).copy(alpha = 0.30f),
            start = Offset(sx, sy),
            end = Offset(sx + (24f + (i % 2) * 14f).dp.toPx(), sy),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
    }

    // Floating side lily pads with a tiny pink lotus flower
    val sideBob = sin(waterPhase + 1.1f) * 1.5.dp.toPx()
    drawOval(
        color = Color(0xFF1E8755).copy(alpha = 0.85f),
        topLeft = Offset(size.width * 0.13f, waterTop + 12.dp.toPx() + sideBob),
        size = Size(34.dp.toPx(), 12.dp.toPx())
    )
    // Tiny lotus bud on left pad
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

    // Decorative swaying reeds & cattails (bulrushes) on left and right banks
    val reedColor = Color(0xFF196E4B).copy(alpha = 0.72f)
    val sway = sin(waterPhase) * 5.dp.toPx()
    listOf(0.05f, 0.10f, 0.90f, 0.95f).forEachIndexed { idx, xFrac ->
        val bx = size.width * xFrac
        val topY = size.height * (0.34f + (idx % 2) * 0.12f)
        val tipX = bx + sway * (if (idx % 2 == 0) 1f else 0.7f)
        val path = Path().apply {
            moveTo(bx, waterTop + 10.dp.toPx())
            quadraticTo(bx + sway * 0.45f, (waterTop + topY) * 0.5f, tipX, topY)
        }
        drawPath(path, color = reedColor, style = Stroke(width = 3.6.dp.toPx(), cap = StrokeCap.Round))
        // Brown velvety cattail head on the taller outer reeds
        if (idx == 0 || idx == 3) {
            val headTop = topY + 6.dp.toPx()
            drawLine(
                color = Color(0xFF6D422A),
                start = Offset(tipX - sway * 0.15f, headTop),
                end = Offset(tipX - sway * 0.30f, headTop + 16.dp.toPx()),
                strokeWidth = 7.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFF8D5A3C).copy(alpha = 0.65f),
                start = Offset(tipX - sway * 0.15f - 1.5.dp.toPx(), headTop + 2.dp.toPx()),
                end = Offset(tipX - sway * 0.25f - 1.5.dp.toPx(), headTop + 12.dp.toPx()),
                strokeWidth = 1.8.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

private fun DrawScope.drawBuzzingFly(
    center: Offset,
    fly: ActiveFly
) {
    val r = fly.type.visualRadiusDp.dp.toPx()
    val facing = if (fly.vx >= 0f) 1f else -1f
    val wingFlap = sin(fly.ageSec * 48f + fly.bobPhase)

    // Subtle dotted buzz trail behind flying insects
    for (t in 1..3) {
        val trailAlpha = (0.34f - t * 0.09f).coerceAtLeast(0.05f)
        val trailColor = if (fly.type == FlyType.ROYAL_GOLD_FLY) FrogGold else Color.White
        drawCircle(
            color = trailColor.copy(alpha = trailAlpha),
            radius = (2.2f - t * 0.45f).dp.toPx(),
            center = Offset(
                center.x - facing * (r * (0.95f + t * 0.62f)),
                center.y + sin(fly.ageSec * 14f - t * 0.8f) * 2.5.dp.toPx()
            )
        )
    }

    // Golden Crown Fly sparkle aura & twinkling glint
    if (fly.type == FlyType.ROYAL_GOLD_FLY) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(FrogGold.copy(alpha = 0.42f), Color.Transparent),
                center = center,
                radius = r * 1.65f
            ),
            radius = r * 1.65f,
            center = center
        )
        drawCircle(
            color = Color(0xFFFFF5A8).copy(alpha = 0.62f),
            radius = r * 1.18f,
            center = center,
            style = Stroke(width = 1.5.dp.toPx())
        )
        drawFourPointSparkle(
            center = Offset(center.x - facing * r * 1.15f, center.y - r * 0.75f),
            r = r * 0.34f,
            color = Color(0xFFFFF8C4)
        )
    }

    // Translucent iridescent double wings with crisp edge outline
    val wingColor = when (fly.type) {
        FlyType.ROYAL_GOLD_FLY -> Color(0xFFFFFCE0).copy(alpha = 0.92f)
        FlyType.STRIPE_HOVERFLY -> Color(0xFFE0FAFF).copy(alpha = 0.90f)
        FlyType.POND_FLY -> Color(0xFFF0FAFF).copy(alpha = 0.88f)
    }
    val wingEdge = Color(0xFF7DD3FC).copy(alpha = 0.55f)
    val wingLift = wingFlap * r * 0.38f
    // Back wing
    val backWingPos = Offset(center.x - r * 0.72f, center.y - r * 0.98f + wingLift)
    val wingSize = Size(r * 0.94f, r * 0.58f)
    drawOval(color = wingColor, topLeft = backWingPos, size = wingSize)
    drawOval(color = wingEdge, topLeft = backWingPos, size = wingSize, style = Stroke(0.9.dp.toPx()))
    // Front wing
    val frontWingPos = Offset(center.x - r * 0.12f, center.y - r * 1.04f - wingLift * 0.7f)
    drawOval(color = wingColor, topLeft = frontWingPos, size = wingSize)
    drawOval(color = wingEdge, topLeft = frontWingPos, size = wingSize, style = Stroke(0.9.dp.toPx()))

    // Tiny tucked fly legs underneath body
    for (leg in -1..1) {
        val lx = center.x + leg * r * 0.24f
        drawLine(
            color = Color(0xFF1E2229),
            start = Offset(lx, center.y + r * 0.30f),
            end = Offset(lx - facing * r * 0.14f, center.y + r * 0.62f),
            strokeWidth = 1.1.dp.toPx(),
            cap = StrokeCap.Round
        )
    }

    // Glossy little black fly body
    val bodyW = r * 1.44f
    val bodyH = r * 0.94f
    drawOval(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF2B313B), Color(0xFF101317)),
            startY = center.y - bodyH * 0.5f,
            endY = center.y + bodyH * 0.5f
        ),
        topLeft = Offset(center.x - bodyW * 0.5f, center.y - bodyH * 0.5f),
        size = Size(bodyW, bodyH)
    )

    // Type-specific markings (kept clearly black fly with crisp visual distinction)
    when (fly.type) {
        FlyType.STRIPE_HOVERFLY -> {
            drawLine(
                color = SunnyAmber,
                start = Offset(center.x - facing * r * 0.18f, center.y - r * 0.34f),
                end = Offset(center.x - facing * r * 0.18f, center.y + r * 0.34f),
                strokeWidth = 2.4.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = FrogGold,
                start = Offset(center.x - facing * r * 0.44f, center.y - r * 0.28f),
                end = Offset(center.x - facing * r * 0.44f, center.y + r * 0.28f),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
        FlyType.ROYAL_GOLD_FLY -> {
            drawOval(
                color = FrogGold,
                topLeft = Offset(center.x - r * 0.32f, center.y - r * 0.30f),
                size = Size(r * 0.56f, r * 0.58f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.78f),
                radius = r * 0.12f,
                center = Offset(center.x - r * 0.08f, center.y - r * 0.12f)
            )
        }
        FlyType.POND_FLY -> {
            drawOval(
                color = Color(0xFF5A6B82).copy(alpha = 0.65f),
                topLeft = Offset(center.x - r * 0.36f, center.y - r * 0.28f),
                size = Size(r * 0.52f, r * 0.22f)
            )
        }
    }

    // Head + bright expressive cartoon eye
    val headCenter = Offset(center.x + facing * r * 0.56f, center.y - r * 0.04f)
    drawCircle(
        color = Color(0xFF101215),
        radius = r * 0.36f,
        center = headCenter
    )
    drawCircle(
        color = Color.White,
        radius = r * 0.18f,
        center = Offset(headCenter.x + facing * r * 0.10f, headCenter.y - r * 0.08f)
    )
    drawCircle(
        color = Color(0xFF101215),
        radius = r * 0.09f,
        center = Offset(headCenter.x + facing * r * 0.14f, headCenter.y - r * 0.08f)
    )
}

private fun DrawScope.drawMiniFlyGlyph(type: FlyType) {
    val c = Offset(size.width * 0.5f, size.height * 0.56f)
    val r = size.minDimension * 0.34f
    if (type == FlyType.ROYAL_GOLD_FLY) {
        drawCircle(color = FrogGold.copy(alpha = 0.45f), radius = r * 1.45f, center = c)
    }
    drawOval(
        color = Color(0xFFEAF7FF),
        topLeft = Offset(c.x - r * 0.9f, c.y - r * 1.15f),
        size = Size(r * 1.0f, r * 0.7f)
    )
    drawOval(
        color = Color(0xFFEAF7FF),
        topLeft = Offset(c.x - r * 0.1f, c.y - r * 1.15f),
        size = Size(r * 1.0f, r * 0.7f)
    )
    drawOval(
        color = Color(0xFF14171A),
        topLeft = Offset(c.x - r * 0.85f, c.y - r * 0.55f),
        size = Size(r * 1.7f, r * 1.1f)
    )
    if (type == FlyType.STRIPE_HOVERFLY) {
        drawLine(
            color = SunnyAmber,
            start = Offset(c.x - r * 0.15f, c.y - r * 0.4f),
            end = Offset(c.x - r * 0.15f, c.y + r * 0.4f),
            strokeWidth = 1.8.dp.toPx()
        )
    } else if (type == FlyType.ROYAL_GOLD_FLY) {
        drawCircle(color = FrogGold, radius = r * 0.38f, center = c)
    }
}
