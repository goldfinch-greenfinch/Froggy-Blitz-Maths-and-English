package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.WaterDrop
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.frog.EquippedAccessories
import com.example.domain.frog.FrogAppearance
import com.example.domain.gamification.FrogHopBonusPrize
import com.example.domain.gamification.WorldEncounter
import com.example.domain.gamification.WorldEncounterEngine
import com.example.ui.theme.BerryPlum
import com.example.ui.theme.BerryPlumOnSoft
import com.example.ui.theme.FrogGold
import com.example.ui.theme.GentleCoral
import com.example.ui.theme.GentleCoralOnSoft
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.InkMuted
import com.example.ui.theme.SproutEmerald
import com.example.ui.theme.SproutEmeraldOnSoft
import com.example.ui.theme.SproutEmeraldSoft
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.SunnyAmberOnSoft
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val FROG_HOP_CONFETTI_COLORS = listOf(FrogGold, Color(0xFFFF85A2), Color(0xFF7BE8E0), Color(0xFFA7F3D0))

/**
 * Push-your-luck Risk-or-Keep Frog Hop encounter!
 * Hop across up to 3 floating lily pads (8★ → 16★ → 32★ + Rare Bonus!).
 * Features parabolic frog leap arcs, squash-and-stretch landings, pond ripples,
 * splash tumble animation on a miss, and dark-mode-safe high-contrast text.
 */
@Composable
fun RiskOrKeepHopEncounterOverlay(
    encounter: WorldEncounter.RiskOrKeepHop,
    frogAppearance: FrogAppearance,
    equippedAccessories: EquippedAccessories,
    onHopNextPad: () -> Unit,
    onBankPot: () -> Unit,
    onContinue: () -> Unit
) {
    val haptics = rememberFroggyHaptics()
    val sounds = LocalMiniGameSounds.current
    val biome = LocalActivePondBiome.current
    val reducedMotion = LocalReducedMotion.current

    val frogTrackPos = remember { Animatable(encounter.currentStep.toFloat()) }
    val hopArc = remember { Animatable(0f) }
    val frogScaleX = remember { Animatable(1f) }
    val frogScaleY = remember { Animatable(1f) }
    val splashProgress = remember { Animatable(if (encounter.hasSplashed) 1f else 0f) }
    val splashWobble = remember { Animatable(0f) }
    val victoryBurst = remember { Animatable(0f) }
    val potPopScale = remember { Animatable(1f) }

    val animatedPotStars by animateIntAsState(
        targetValue = encounter.potStars,
        animationSpec = tween(320, easing = FastOutSlowInEasing),
        label = "hop_pot_stars"
    )

    val ambient = rememberInfiniteTransition(label = "frog_hop_pond")
    val waterPhaseState = ambient.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(if (reducedMotion) 6000 else 2800, easing = LinearEasing), RepeatMode.Restart),
        label = "water_phase"
    )
    val crownPulseState = ambient.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "crown_pulse"
    )
    val padPath = remember { Path() }

    // Smooth parabolic leap + squash-and-stretch landing whenever currentStep changes
    LaunchedEffect(encounter.currentStep) {
        if (encounter.currentStep == 0) {
            frogTrackPos.snapTo(0f)
            hopArc.snapTo(0f)
            frogScaleX.snapTo(1f)
            frogScaleY.snapTo(1f)
            splashProgress.snapTo(0f)
            splashWobble.snapTo(0f)
            victoryBurst.snapTo(0f)
            return@LaunchedEffect
        }

        haptics.tap()
        sounds.onHopSafe(encounter.currentStep)

        // Quick crouch anticipation
        launch { frogScaleX.animateTo(1.18f, tween(80)) }
        frogScaleY.animateTo(0.82f, tween(80))

        // Parabolic jump across the pond!
        launch {
            frogTrackPos.animateTo(
                targetValue = encounter.currentStep.toFloat(),
                animationSpec = tween(420, easing = FastOutSlowInEasing)
            )
        }
        launch {
            frogScaleX.animateTo(0.86f, tween(180))
            frogScaleX.animateTo(1.20f, tween(160))
            frogScaleX.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
        }
        launch {
            frogScaleY.animateTo(1.22f, tween(180))
            frogScaleY.animateTo(0.84f, tween(160))
            frogScaleY.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
        }
        hopArc.snapTo(0f)
        hopArc.animateTo(1f, tween(420, easing = LinearEasing))
        hopArc.snapTo(0f)

        // Pot pop & final pad victory burst!
        launch {
            potPopScale.snapTo(1.16f)
            potPopScale.animateTo(1f, spring(dampingRatio = 0.55f))
        }
        if (encounter.currentStep >= WorldEncounterEngine.FROG_HOP_MAX_STEPS) {
            haptics.rewardSlam()
            victoryBurst.snapTo(0f)
            launch { victoryBurst.animateTo(1f, tween(860, easing = FastOutSlowInEasing)) }
        } else {
            haptics.success()
        }
    }

    // Wobble anticipation + crack before tumbling into the water on a splash! (#21)
    LaunchedEffect(encounter.hasSplashed) {
        if (encounter.hasSplashed) {
            haptics.wrong()
            sounds.onHopSplash()
            val targetX = (encounter.currentStep + 0.55f).coerceAtMost(3f)
            if (!reducedMotion) {
                repeat(2) {
                    splashWobble.animateTo(1f, tween(48))
                    splashWobble.animateTo(-1f, tween(48))
                }
                splashWobble.animateTo(0f, tween(40))
            }
            launch {
                frogTrackPos.animateTo(targetX, tween(360, easing = FastOutSlowInEasing))
            }
            splashProgress.snapTo(0f)
            splashProgress.animateTo(1f, tween(680, easing = FastOutSlowInEasing))
        } else {
            splashProgress.snapTo(0f)
            splashWobble.snapTo(0f)
        }
    }

    val nextStep = encounter.currentStep + 1
    val nextSafeChancePct = (WorldEncounterEngine.safeChanceForFrogHopStep(nextStep) * 100f).toInt()
    val finished = encounter.hasSplashed || encounter.hasBanked
    val riskDroplets = when {
        nextSafeChancePct >= 75 -> 1
        nextSafeChancePct >= 55 -> 2
        else -> 3
    }
    val riskText = when (riskDroplets) {
        1 -> stringResource(R.string.frog_hop_risk_low)
        2 -> stringResource(R.string.frog_hop_risk_medium)
        else -> stringResource(R.string.frog_hop_risk_high)
    }
    val riskColor = when (riskDroplets) {
        1 -> SproutEmerald
        2 -> SunnyAmber
        else -> GentleCoral
    }
    val padLabels = listOf(
        "Start",
        stringResource(R.string.frog_hop_pad_1),
        stringResource(R.string.frog_hop_pad_2),
        stringResource(R.string.frog_hop_pad_3)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF06251F).copy(alpha = 0.78f))
            .safeDrawingPadding()
            .testTag("frog_hop_encounter_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .padding(horizontal = 18.dp, vertical = 14.dp),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(3.dp, if (encounter.hasSplashed) GentleCoral else SproutEmerald),
            elevation = CardDefaults.cardElevation(defaultElevation = 14.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = SproutEmeraldSoft,
                    border = BorderStroke(1.3.dp, SproutEmerald)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Spa,
                            contentDescription = null,
                            tint = SproutEmeraldOnSoft,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(R.string.frog_hop_badge),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = SproutEmeraldOnSoft
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Lily-Pad Double-Up!",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = encounter.statusMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Current Pot Banner (Explicit dark-mode-safe text colors on light pastel surface)
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (encounter.hasSplashed) Color(0xFFFFECE9) else Color(0xFFFFF5D6),
                    border = BorderStroke(2.dp, if (encounter.hasSplashed) GentleCoral else FrogGold),
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            scaleX = potPopScale.value
                            scaleY = potPopScale.value
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (encounter.hasSplashed) "Round Pot Lost" else "Prize Pot",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (encounter.hasSplashed) GentleCoralOnSoft else SunnyAmberOnSoft
                            )
                            Text(
                                text = if (encounter.hasSplashed) {
                                    "Your saved stars are safe!"
                                } else {
                                    "Pad ${encounter.currentStep} of ${WorldEncounterEngine.FROG_HOP_MAX_STEPS}"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = InkMuted
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (encounter.hasSplashed) "0 ★" else "+$animatedPotStars ★",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (encounter.hasSplashed) GentleCoralOnSoft else SunnyAmberOnSoft
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Animated Pond Stepping-Stone Lily Pad Track
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xFF0E4D52),
                    border = BorderStroke(2.5.dp, Color(0xFF4AD3C5).copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(132.dp)
                ) {
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(24.dp))
                    ) {
                        val trackW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
                        val trackH = constraints.maxHeight.toFloat().coerceAtLeast(1f)
                        val padCenters = remember(trackW) { List(4) { i -> trackW * (0.13f + i * 0.246f) } }
                        val padBaseY = trackH * 0.68f

                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val waterPhase = waterPhaseState.value
                            val crownPulse = crownPulseState.value
                            // Biome-harmonized pond water gradient (#31)
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color(biome.topBgHex).copy(alpha = 0.72f),
                                        Color(biome.midBgHex),
                                        Color(biome.bottomBgHex)
                                    )
                                )
                            )
                            // Soft horizon sunlit reflection band along upper water
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFFBFFAF0).copy(alpha = 0.24f),
                                        Color.Transparent
                                    ),
                                    startY = 0f,
                                    endY = size.height * 0.28f
                                ),
                                topLeft = Offset.Zero,
                                size = Size(size.width, size.height * 0.28f)
                            )
                            // Gentle animated water shimmer streaks
                            for (line in 0 until 5) {
                                val lx = ((waterPhase * 18f + line * 82f) % (size.width + 64f)) - 32f
                                val ly = size.height * (0.18f + line * 0.16f)
                                drawLine(
                                    color = Color(0xFF8FF5EC).copy(alpha = 0.22f),
                                    start = Offset(lx, ly),
                                    end = Offset(lx + 32.dp.toPx(), ly),
                                    strokeWidth = 1.8.dp.toPx()
                                )
                            }
                            // Mossy left & right pond bank reeds framing the crossing
                            val sway = sin(waterPhase) * 3.dp.toPx()
                            listOf(
                                Triple(8.dp.toPx(), 42.dp.toPx(), 1f),
                                Triple(15.dp.toPx(), 32.dp.toPx(), 0.7f),
                                Triple(size.width - 8.dp.toPx(), 44.dp.toPx(), -1f),
                                Triple(size.width - 15.dp.toPx(), 33.dp.toPx(), -0.7f)
                            ).forEach { (rx, rh, dir) ->
                                drawLine(
                                    color = Color(0xFF0A5237).copy(alpha = 0.75f),
                                    start = Offset(rx, size.height),
                                    end = Offset(rx + sway * dir, size.height - rh),
                                    strokeWidth = 2.6.dp.toPx()
                                )
                                drawOval(
                                    color = Color(0xFF6B3E26).copy(alpha = 0.85f),
                                    topLeft = Offset(rx + sway * dir - 2.6.dp.toPx(), size.height - rh - 3.dp.toPx()),
                                    size = Size(5.2.dp.toPx(), 11.dp.toPx())
                                )
                            }

                            // Subtle dotted leap-arc preview to the next pad while deciding Hop vs Bank
                            if (!finished && encounter.currentStep in 0..2) {
                                val fromX = padCenters[encounter.currentStep]
                                val toX = padCenters[encounter.currentStep + 1]
                                val dotCount = 6
                                for (stepDot in 1 until dotCount) {
                                    val t = stepDot.toFloat() / dotCount.toFloat()
                                    val dotX = lerpFloat(fromX, toX, t)
                                    val dotY = padBaseY - 12.dp.toPx() - sin(t * PI).toFloat() * (size.height * 0.34f)
                                    val pulse = 0.35f + 0.40f * ((sin(waterPhase * 2f - stepDot * 0.7f) + 1f) * 0.5f)
                                    drawCircle(
                                        color = Color(0xFFFFF5B8).copy(alpha = pulse),
                                        radius = 2.4.dp.toPx(),
                                        center = Offset(dotX, dotY)
                                    )
                                }
                            }

                            // Stepping pads with underwater shadow, 3D shading, leaf veins & ripples
                            for (i in 0..3) {
                                val cx = padCenters[i]
                                val wobbleExtra = if (encounter.hasSplashed && i == (encounter.currentStep + 1).coerceAtMost(3)) {
                                    splashWobble.value * 5.dp.toPx()
                                } else 0f
                                val bobY = sin(waterPhase + i * 1.15f) * 3.dp.toPx()
                                val cy = padBaseY + bobY + wobbleExtra
                                val isReached = i <= encounter.currentStep && !encounter.hasSplashed
                                val isFinalPad = i == 3

                                // Ripple halo under lily pad
                                val rippleExpand = (sin(waterPhase + i * 1.3f) * 0.5f + 0.5f)
                                drawOval(
                                    color = Color(0xFF8FF5EC).copy(alpha = 0.18f + 0.16f * (1f - rippleExpand)),
                                    topLeft = Offset(cx - 28.dp.toPx() - rippleExpand * 4.dp.toPx(), cy - 11.dp.toPx()),
                                    size = Size(56.dp.toPx() + rippleExpand * 8.dp.toPx(), 24.dp.toPx()),
                                    style = Stroke(1.5.dp.toPx())
                                )

                                // Pad 3 golden treasure aura
                                if (isFinalPad) {
                                    drawOval(
                                        brush = Brush.radialGradient(
                                            colors = listOf(FrogGold.copy(alpha = 0.42f * crownPulse), Color.Transparent),
                                            center = Offset(cx, cy),
                                            radius = 36.dp.toPx()
                                        ),
                                        topLeft = Offset(cx - 34.dp.toPx(), cy - 18.dp.toPx()),
                                        size = Size(68.dp.toPx(), 34.dp.toPx())
                                    )
                                }

                                // Soft dark water shadow under lily pad
                                val padW = if (isFinalPad) 52.dp.toPx() else 46.dp.toPx()
                                val padH = 22.dp.toPx()
                                drawOval(
                                    color = Color(0xFF042228).copy(alpha = 0.42f),
                                    topLeft = Offset(cx - padW * 0.50f, cy - padH * 0.36f),
                                    size = Size(padW, padH)
                                )

                                // Lily pad body with characteristic V-notch & 3D radial gradient
                                val padBrush = when {
                                    isFinalPad -> Brush.radialGradient(
                                        colors = listOf(Color(0xFFFFF4B3), FrogGold, Color(0xFFD97706)),
                                        center = Offset(cx - padW * 0.14f, cy - padH * 0.18f),
                                        radius = padW * 0.65f
                                    )
                                    isReached -> Brush.radialGradient(
                                        colors = listOf(Color(0xFF5CE199), SproutEmerald, Color(0xFF116D43)),
                                        center = Offset(cx - padW * 0.14f, cy - padH * 0.18f),
                                        radius = padW * 0.65f
                                    )
                                    else -> Brush.radialGradient(
                                        colors = listOf(Color(0xFF39B578), Color(0xFF228456), Color(0xFF125236)),
                                        center = Offset(cx - padW * 0.14f, cy - padH * 0.18f),
                                        radius = padW * 0.65f
                                    )
                                }
                                padPath.reset()
                                padPath.moveTo(cx, cy)
                                padPath.arcTo(
                                    rect = Rect(cx - padW * 0.5f, cy - padH * 0.5f, cx + padW * 0.5f, cy + padH * 0.5f),
                                    startAngleDegrees = 20f,
                                    sweepAngleDegrees = 320f,
                                    forceMoveTo = false
                                )
                                padPath.close()
                                drawPath(padPath, brush = padBrush)
                                // Delicate radial leaf veins
                                listOf(115.0, 185.0, 255.0).forEach { deg ->
                                    val rad = deg * PI / 180.0
                                    drawLine(
                                        color = if (isFinalPad) Color(0xFFFFFBE0).copy(alpha = 0.55f) else Color(0xFFA7F3D0).copy(alpha = 0.42f),
                                        start = Offset(cx, cy),
                                        end = Offset(
                                            cx + (cos(rad) * padW * 0.36f).toFloat(),
                                            cy + (sin(rad) * padH * 0.36f).toFloat()
                                        ),
                                        strokeWidth = 1.2.dp.toPx()
                                    )
                                }
                                drawPath(
                                    padPath,
                                    color = if (isFinalPad) Color(0xFFFFF5C0) else Color(0xFF8DF2B4).copy(alpha = 0.72f),
                                    style = Stroke(1.8.dp.toPx())
                                )

                                // Sparkling lotus blossom & twinkle on Pad 3 prize pad
                                if (isFinalPad) {
                                    val blossomCenter = Offset(cx + padW * 0.22f, cy - padH * 0.24f)
                                    drawCircle(Color(0xFFFF85B3), 4.2.dp.toPx(), blossomCenter)
                                    drawCircle(Color(0xFFFFC1DC), 2.8.dp.toPx(), blossomCenter + Offset(-1.dp.toPx(), -1.dp.toPx()))
                                    drawCircle(Color(0xFFFFF5B8), 1.6.dp.toPx(), blossomCenter)
                                    drawFourPointSparkle(
                                        center = Offset(cx - padW * 0.28f, cy - padH * 0.52f),
                                        r = (3.5f + 2.2f * crownPulse).dp.toPx(),
                                        color = Color(0xFFFFF8CC).copy(alpha = crownPulse)
                                    )
                                }
                            }

                            // Splash explosion rings & water droplets!
                            val sp = splashProgress.value
                            if (encounter.hasSplashed && sp > 0.02f) {
                                val splashX = lerpFloat(padCenters[encounter.currentStep.coerceIn(0, 2)], padCenters[(encounter.currentStep + 1).coerceIn(1, 3)], 0.55f)
                                val splashY = padBaseY + 2.dp.toPx()
                                val ringAlpha = (1f - sp * 0.85f).coerceIn(0f, 1f)
                                drawOval(
                                    color = Color(0xFFCCF8FF).copy(alpha = ringAlpha),
                                    topLeft = Offset(splashX - (18f + sp * 36f).dp.toPx(), splashY - (7f + sp * 12f).dp.toPx()),
                                    size = Size((36f + sp * 72f).dp.toPx(), (14f + sp * 24f).dp.toPx()),
                                    style = Stroke(2.5.dp.toPx())
                                )
                                drawOval(
                                    color = Color.White.copy(alpha = ringAlpha * 0.65f),
                                    topLeft = Offset(splashX - (10f + sp * 22f).dp.toPx(), splashY - (4f + sp * 7f).dp.toPx()),
                                    size = Size((20f + sp * 44f).dp.toPx(), (8f + sp * 14f).dp.toPx()),
                                    style = Stroke(1.6.dp.toPx())
                                )
                                for (d in 0 until 7) {
                                    val angle = (-155.0 + d * 22.0) * PI / 180.0
                                    val dist = (14f + sp * 38f).dp.toPx()
                                    val dropX = splashX + (cos(angle) * dist).toFloat()
                                    val dropY = splashY + (sin(angle) * dist).toFloat() + (sp * sp * 18f).dp.toPx()
                                    drawCircle(
                                        color = Color(0xFFE0FAFF).copy(alpha = ringAlpha),
                                        radius = (3.8f * (1f - sp * 0.5f)).dp.toPx(),
                                        center = Offset(dropX, dropY)
                                    )
                                }
                            }

                            // Crisp 4-point star victory confetti around Pad 3!
                            val vb = victoryBurst.value
                            if (vb > 0.02f && vb < 0.99f) {
                                val alpha = (1f - vb).coerceIn(0f, 1f)
                                val originX = padCenters[3]
                                val originY = padBaseY - 22.dp.toPx()
                                for (c in 0 until 12) {
                                    val ang = (c * 30.0) * PI / 180.0
                                    val dist = (16f + vb * 56f).dp.toPx()
                                    val pos = Offset(
                                        originX + (cos(ang) * dist).toFloat(),
                                        originY + (sin(ang) * dist * 0.8f).toFloat()
                                    )
                                    val col = FROG_HOP_CONFETTI_COLORS[c % FROG_HOP_CONFETTI_COLORS.size].copy(alpha = alpha)
                                    if (c % 2 == 0) {
                                        drawFourPointSparkle(
                                            center = pos,
                                            r = (6.5f * alpha + 2f).dp.toPx(),
                                            color = col
                                        )
                                    } else {
                                        drawCircle(
                                            color = col,
                                            radius = (3.8f * alpha + 1f).dp.toPx(),
                                            center = pos
                                        )
                                    }
                                }
                            }
                        }

                        // Frog Avatar riding smoothly along the exact pad pixel coordinates (deferred to layout/draw phases)
                        val frogSizeDp = 58.dp
                        val frogSizePx = with(LocalDensity.current) { frogSizeDp.toPx() }

                        Box(
                            modifier = Modifier
                                .offset {
                                    val clampedIdx = frogTrackPos.value.coerceIn(0f, 3f)
                                    val lowerIdx = clampedIdx.toInt().coerceIn(0, 2)
                                    val frac = clampedIdx - lowerIdx
                                    val frogCenterX = lerpFloat(padCenters[lowerIdx], padCenters[lowerIdx + 1], frac)
                                    val arc = hopArc.value
                                    val jumpLiftPx = sin(arc * PI).toFloat() * (trackH * 0.36f)
                                    val idleBobPx = if (!encounter.hasSplashed && arc == 0f) {
                                        sin(waterPhaseState.value + clampedIdx * 1.15f) * 3f
                                    } else 0f
                                    val splashSinkPx = if (encounter.hasSplashed) splashProgress.value * (trackH * 0.24f) else 0f
                                    IntOffset(
                                        x = (frogCenterX - frogSizePx * 0.5f).roundToInt(),
                                        y = (padBaseY - frogSizePx * 0.82f - jumpLiftPx + idleBobPx + splashSinkPx).roundToInt()
                                    )
                                }
                                .size(frogSizeDp)
                                .graphicsLayer {
                                    scaleX = frogScaleX.value
                                    scaleY = frogScaleY.value
                                    rotationZ = if (encounter.hasSplashed) splashProgress.value * 42f else 0f
                                    alpha = if (encounter.hasSplashed) (1f - splashProgress.value * 0.65f).coerceIn(0.35f, 1f) else 1f
                                }
                        ) {
                            ModularFrogCanvas(
                                appearance = frogAppearance,
                                equipped = equippedAccessories,
                                modifier = Modifier.fillMaxSize(),
                                showLilyPad = false,
                                animateIdle = !encounter.hasSplashed
                            )
                        }

                        // Water droplet badge positioned directly over the actual splash point
                        if (encounter.hasSplashed) {
                            val splashX = lerpFloat(
                                padCenters[encounter.currentStep.coerceIn(0, 2)],
                                padCenters[(encounter.currentStep + 1).coerceIn(1, 3)],
                                0.55f
                            )
                            val dropSizePx = with(LocalDensity.current) { 30.dp.toPx() }
                            Icon(
                                imageVector = Icons.Filled.WaterDrop,
                                contentDescription = "Splashed in pond",
                                tint = Color(0xFFA6F1FF),
                                modifier = Modifier
                                    .offset {
                                        IntOffset(
                                            x = (splashX - dropSizePx * 0.5f).roundToInt(),
                                            y = (padBaseY - dropSizePx * 0.45f).roundToInt()
                                        )
                                    }
                                    .size(30.dp)
                                    .graphicsLayer {
                                        alpha = if (splashProgress.value > 0.35f) 1f else 0f
                                    }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Clean, non-crowded Pad Labels aligned directly under the 4 stepping stones
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    padLabels.forEachIndexed { idx, label ->
                        val isActivePad = idx == encounter.currentStep && !encounter.hasSplashed
                        val isPassedPad = idx < encounter.currentStep && !encounter.hasSplashed
                        if (idx == 3) {
                            // High-contrast gold pill for Pad 3 in both Light & Dark themes (#2)
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFFFF3C4),
                                border = BorderStroke(1.dp, SunnyAmber),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = SunnyAmberOnSoft,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    modifier = Modifier.padding(horizontal = 2.dp, vertical = 2.dp)
                                )
                            }
                        } else {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isActivePad) FontWeight.ExtraBold else FontWeight.SemiBold,
                                color = when {
                                    isActivePad -> SproutEmerald
                                    isPassedPad -> MaterialTheme.colorScheme.onSurface
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Visual risk droplet gauge alongside percentage (#21)
                if (!finished && encounter.currentStep < WorldEncounterEngine.FROG_HOP_MAX_STEPS) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = riskColor.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, riskColor.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            repeat(3) { dropIdx ->
                                Icon(
                                    imageVector = Icons.Filled.WaterDrop,
                                    contentDescription = null,
                                    tint = if (dropIdx < riskDroplets) riskColor else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "$riskText • $nextSafeChancePct%",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Pad 3 Bonus Prize Banner (dark-mode-safe explicit InkCharcoal & BerryPlumOnSoft)
                val bonusPrize = encounter.bonusPrize
                AnimatedVisibility(
                    visible = bonusPrize != null,
                    enter = fadeIn(tween(240)) + scaleIn(spring(dampingRatio = 0.68f))
                ) {
                    if (bonusPrize != null) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = Color(0xFFECE7FF),
                                border = BorderStroke(2.dp, BerryPlum),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    when (bonusPrize) {
                                        is FrogHopBonusPrize.Key -> {
                                            OrnatePondKeyEmblem(size = 42.dp)
                                            Text(
                                                text = "Pad 3 Bonus: +${bonusPrize.count} Mystery ${if (bonusPrize.count == 1) "Key" else "Keys"}!",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = InkCharcoal,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        is FrogHopBonusPrize.Stamp -> {
                                            FrogStampArtwork(stamp = bonusPrize.stamp, collected = true, size = 44.dp, animateEffects = false)
                                            Text(
                                                text = "Pad 3 Bonus: ${bonusPrize.stamp.name} Stamp!",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = BerryPlumOnSoft,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        is FrogHopBonusPrize.Collectible -> {
                                            PondCollectiblePreviewBadge(item = bonusPrize.item, size = 44.dp)
                                            Text(
                                                text = "Pad 3 Bonus: ${bonusPrize.item.name}!",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = SproutEmeraldOnSoft,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        is FrogHopBonusPrize.ExtraGold -> {
                                            GoldStarTreasureEmblem(size = 42.dp)
                                            Text(
                                                text = "Pad 3 Bonus: +${bonusPrize.amount} Extra Gold Stars!",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = SunnyAmberOnSoft,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (!finished) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (encounter.potStars > 0) {
                            val bankLabel = stringResource(R.string.frog_hop_bank_cta, encounter.potStars)
                            Button(
                                onClick = {
                                    haptics.success()
                                    sounds.onUiTap()
                                    onBankPot()
                                },
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = FrogGold),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 54.dp)
                                    .miniGameActionSemantics(bankLabel)
                                    .testTag("frog_hop_bank_button")
                            ) {
                                Icon(Icons.Filled.Savings, contentDescription = null, tint = InkCharcoal, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = bankLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = InkCharcoal,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        val hopLabel = stringResource(R.string.frog_hop_next_cta, nextStep, nextSafeChancePct)
                        Button(
                            onClick = {
                                haptics.tap()
                                onHopNextPad()
                            },
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SproutEmerald),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                            modifier = Modifier
                                .weight(1.2f)
                                .heightIn(min = 54.dp)
                                .miniGameActionSemantics(hopLabel)
                                .testTag("frog_hop_jump_button")
                        ) {
                            Text(
                                text = hopLabel,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    val hasStamp = !encounter.hasSplashed && encounter.bonusPrize is FrogHopBonusPrize.Stamp
                    Button(
                        onClick = onContinue,
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (hasStamp) BerryPlum else SproutEmerald
                        ),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .testTag("frog_hop_continue_button")
                    ) {
                        if (hasStamp) {
                            Icon(Icons.Filled.Book, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(
                            text = if (hasStamp) "Press Stamp Into Book!" else "Keep Hopping",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

private fun lerpFloat(start: Float, end: Float, fraction: Float): Float =
    start + (end - start) * fraction
