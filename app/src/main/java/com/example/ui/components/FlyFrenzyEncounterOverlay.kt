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
import androidx.compose.material.icons.filled.BugReport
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
    val ageSec: Float = 0f,
    val durationSec: Float = 0.19f
)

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
 * with its tongue for 1★, 2★, or 4★ before the timer runs out.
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

                val stepSpeed = if (phase == FlyFrenzyPhase.READY) 0.55f else 1f
                var updatedFlies = FlyFrenzyEngine.stepFlies(flies, dt * stepSpeed)
                spawnAccum += dt

                val targetMax = if (phase == FlyFrenzyPhase.READY) 5 else FlyFrenzyEngine.MAX_ACTIVE_FLIES
                val spawnInterval = if (phase == FlyFrenzyPhase.READY) 0.7f else FlyFrenzyEngine.SPAWN_INTERVAL_SECONDS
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
    val displayStars = if (encounter.isFinished) encounter.starsEarned else liveStars
    val displayCaught = if (encounter.isFinished) encounter.fliesCaught else liveCaught
    val displayByType = if (encounter.isFinished) encounter.caughtByType else caughtByType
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
                                            hit = true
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
                                            targetY = tapY.coerceAtMost(0.75f),
                                            hit = false,
                                            durationSec = 0.14f
                                        )
                                    }
                                }
                            }
                    ) {
                        val arenaW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
                        val arenaH = constraints.maxHeight.toFloat().coerceAtLeast(1f)
                        val frogSizeDp = 78.dp
                        val frogSizePx = with(LocalDensity.current) { frogSizeDp.toPx() }
                        val mouthNormX = 0.5f
                        val mouthNormY = 0.78f

                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawFlyArenaBackdrop(waterPhase = waterPhase)

                            // Buzzing flies
                            for (fly in flies) {
                                drawBuzzingFly(
                                    center = Offset(fly.x * size.width, fly.y * size.height),
                                    fly = fly
                                )
                            }

                            // Elastic pink frog tongue zapping toward the tapped fly!
                            tongueEffect?.let { eff ->
                                val progress = (eff.ageSec / eff.durationSec).coerceIn(0f, 1f)
                                val extend = sin(progress * PI).toFloat()
                                val origin = Offset(mouthNormX * size.width, mouthNormY * size.height)
                                val target = Offset(eff.targetX * size.width, eff.targetY * size.height)
                                val tip = Offset(
                                    x = origin.x + (target.x - origin.x) * extend,
                                    y = origin.y + (target.y - origin.y) * extend
                                )
                                drawLine(
                                    color = Color(0xFFD9436B),
                                    start = origin,
                                    end = tip,
                                    strokeWidth = 8.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                                drawLine(
                                    color = Color(0xFFFF85A2),
                                    start = origin,
                                    end = tip,
                                    strokeWidth = 4.5.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                                drawCircle(
                                    color = Color(0xFFFF6B8B),
                                    radius = if (eff.hit) 7.dp.toPx() else 5.dp.toPx(),
                                    center = tip
                                )
                                if (eff.hit && progress < 0.65f) {
                                    val burstAlpha = (1f - progress / 0.65f).coerceIn(0f, 1f)
                                    for (s in 0 until 6) {
                                        val ang = s * (PI / 3.0)
                                        val dist = (8f + progress * 24f).dp.toPx()
                                        drawCircle(
                                            color = FrogGold.copy(alpha = burstAlpha),
                                            radius = 3.dp.toPx(),
                                            center = Offset(
                                                target.x + (cos(ang) * dist).toFloat(),
                                                target.y + (sin(ang) * dist).toFloat()
                                            )
                                        )
                                    }
                                }
                            }
                        }

                        // Player's Frog sitting on the bottom lily pad
                        Box(
                            modifier = Modifier
                                .offset {
                                    IntOffset(
                                        x = ((arenaW - frogSizePx) * 0.5f).roundToInt(),
                                        y = (arenaH * 0.69f).roundToInt()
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
                                hopTrigger = frogHopTrigger
                            )
                        }

                        // Floating +Star popups where each fly was eaten
                        popups.forEach { popup ->
                            val p = (popup.ageSec / popup.durationSec).coerceIn(0f, 1f)
                            val risePx = with(LocalDensity.current) { (28.dp * p).toPx() }
                            val alpha = (1f - p * p).coerceIn(0f, 1f)
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (popup.starValue >= 4) FrogGold else Color(0xFFFFF5D6),
                                border = BorderStroke(1.2.dp, SunnyAmber),
                                modifier = Modifier
                                    .offset {
                                        IntOffset(
                                            x = (popup.x * arenaW - 36f).roundToInt().coerceIn(8, (arenaW - 92f).roundToInt().coerceAtLeast(8)),
                                            y = (popup.y * arenaH - 22f - risePx).roundToInt().coerceAtLeast(6)
                                        )
                                    }
                            ) {
                                Text(
                                    text = "+${popup.starValue} ★",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = SunnyAmberOnSoft.copy(alpha = alpha),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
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
                Color(0xFF8BE2E8),
                Color(0xFFC5F4E6),
                Color(0xFF2FA38F)
            ),
            startY = 0f,
            endY = waterTop
        ),
        size = Size(size.width, waterTop)
    )
    // Sunlit pond water along bottom
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF147A7B), Color(0xFF0A434A)),
            startY = waterTop,
            endY = size.height
        ),
        topLeft = Offset(0f, waterTop),
        size = Size(size.width, size.height - waterTop)
    )
    // Gentle sunlit water shimmer
    for (i in 0 until 4) {
        val sx = ((waterPhase * 16f + i * 95f) % (size.width + 60f)) - 30f
        val sy = waterTop + (size.height - waterTop) * (0.24f + i * 0.21f)
        drawLine(
            color = Color(0xFF8FF5EC).copy(alpha = 0.28f),
            start = Offset(sx, sy),
            end = Offset(sx + 30.dp.toPx(), sy),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
    // Decorative swaying reeds on left and right banks
    val reedColor = Color(0xFF1A6B4A).copy(alpha = 0.55f)
    val sway = sin(waterPhase) * 5.dp.toPx()
    listOf(0.06f, 0.11f, 0.90f, 0.95f).forEachIndexed { idx, xFrac ->
        val bx = size.width * xFrac
        val topY = size.height * (0.34f + (idx % 2) * 0.12f)
        val path = Path().apply {
            moveTo(bx, waterTop + 8.dp.toPx())
            quadraticTo(bx + sway * 0.5f, (waterTop + topY) * 0.5f, bx + sway, topY)
        }
        drawPath(path, color = reedColor, style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round))
    }
}

private fun DrawScope.drawBuzzingFly(
    center: Offset,
    fly: ActiveFly
) {
    val r = fly.type.visualRadiusDp.dp.toPx()
    val facing = if (fly.vx >= 0f) 1f else -1f
    val wingFlap = sin(fly.ageSec * 46f + fly.bobPhase)

    // Golden Crown Fly sparkle aura & trail
    if (fly.type == FlyType.ROYAL_GOLD_FLY) {
        drawCircle(
            color = FrogGold.copy(alpha = 0.30f),
            radius = r * 1.48f,
            center = center
        )
        drawCircle(
            color = Color(0xFFFFF5A8).copy(alpha = 0.55f),
            radius = r * 1.15f,
            center = center,
            style = Stroke(width = 1.6.dp.toPx())
        )
        // Tiny trailing gold dust behind flight path
        drawCircle(
            color = FrogGold.copy(alpha = 0.65f),
            radius = r * 0.22f,
            center = Offset(center.x - facing * r * 1.45f, center.y + r * 0.12f)
        )
    }

    // Translucent fluttering double wings
    val wingColor = when (fly.type) {
        FlyType.ROYAL_GOLD_FLY -> Color(0xFFFFFCE0).copy(alpha = 0.90f)
        FlyType.STRIPE_HOVERFLY -> Color(0xFFE6FAFF).copy(alpha = 0.88f)
        FlyType.POND_FLY -> Color(0xFFF4FBFF).copy(alpha = 0.85f)
    }
    val wingLift = wingFlap * r * 0.36f
    // Back wing
    drawOval(
        color = wingColor,
        topLeft = Offset(center.x - r * 0.70f, center.y - r * 0.98f + wingLift),
        size = Size(r * 0.92f, r * 0.58f)
    )
    // Front wing
    drawOval(
        color = wingColor,
        topLeft = Offset(center.x - r * 0.12f, center.y - r * 1.02f - wingLift * 0.7f),
        size = Size(r * 0.92f, r * 0.58f)
    )

    // Glossy little black fly body
    val bodyW = r * 1.42f
    val bodyH = r * 0.92f
    drawOval(
        color = Color(0xFF15181C),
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
            // Tiny golden crown band across its black back
            drawOval(
                color = FrogGold,
                topLeft = Offset(center.x - r * 0.32f, center.y - r * 0.30f),
                size = Size(r * 0.56f, r * 0.58f)
            )
        }
        FlyType.POND_FLY -> {
            // Subtle glossy charcoal highlight on black body
            drawOval(
                color = Color(0xFF475569).copy(alpha = 0.65f),
                topLeft = Offset(center.x - r * 0.35f, center.y - r * 0.28f),
                size = Size(r * 0.50f, r * 0.22f)
            )
        }
    }

    // Head + bright little cartoon eye
    val headCenter = Offset(center.x + facing * r * 0.56f, center.y - r * 0.04f)
    drawCircle(
        color = Color(0xFF101215),
        radius = r * 0.36f,
        center = headCenter
    )
    drawCircle(
        color = Color.White,
        radius = r * 0.17f,
        center = Offset(headCenter.x + facing * r * 0.10f, headCenter.y - r * 0.08f)
    )
    drawCircle(
        color = Color(0xFF101215),
        radius = r * 0.08f,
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
