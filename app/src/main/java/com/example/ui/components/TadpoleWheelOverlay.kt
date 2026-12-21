package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.LocalFireDepartment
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
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.gamification.TadpoleWheelOutcome
import com.example.domain.gamification.TadpoleWheelPrize
import com.example.domain.gamification.TadpoleWheelSlice
import com.example.domain.gamification.WorldEncounter
import com.example.ui.theme.BerryPlum
import com.example.ui.theme.FrogGold
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.InkMuted
import com.example.ui.theme.SkyCerulean
import com.example.ui.theme.SkyCeruleanOnSoft
import com.example.ui.theme.SproutEmerald
import com.example.ui.theme.SunnyAmberOnSoft
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

private val WHEEL_BURST_COLORS = listOf(FrogGold, Color(0xFFFF85A2), SkyCerulean, Color.White)

@Composable
fun TadpoleWheelEncounterOverlay(
    encounter: WorldEncounter.TadpoleWheel,
    onSpinWheel: () -> Unit,
    onWheelTick: (Double) -> Unit,
    onRevealComplete: (TadpoleWheelOutcome) -> Unit,
    onContinue: () -> Unit
) {
    val slices = TadpoleWheelSlice.entries
    val sliceSweep = 360f / slices.size.toFloat()

    val haptics = rememberFroggyHaptics()
    val biome = LocalActivePondBiome.current
    val reducedMotion = LocalReducedMotion.current

    val wheelRotation = remember { Animatable(0f) }
    val pointerTilt = remember { Animatable(0f) }
    val winSparkle = remember { Animatable(0f) }
    var revealFinished by remember(encounter.hasSpun) { mutableStateOf(false) }
    var skipSpin by remember(encounter.hasSpun) { mutableStateOf(false) }
    var lastCrossedWedge by remember { mutableIntStateOf(-1) }
    var prevAngle by remember { mutableFloatStateOf(0f) }
    var dragAccum by remember { mutableFloatStateOf(0f) }

    val currentOnWheelTick by rememberUpdatedState(onWheelTick)
    val currentOnRevealComplete by rememberUpdatedState(onRevealComplete)

    val ambient = rememberInfiniteTransition(label = "wheel_ambient")
    val idleLightPhaseState = ambient.animateFloat(
        initialValue = 0f,
        targetValue = 16f,
        animationSpec = infiniteRepeatable(tween(if (reducedMotion) 2800 else 1400, easing = LinearEasing), RepeatMode.Restart),
        label = "idle_lights"
    )
    val winGlowPulseState = ambient.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.72f,
        animationSpec = infiniteRepeatable(tween(520, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "win_glow"
    )

    val outcome = encounter.outcome
    LaunchedEffect(outcome, skipSpin) {
        if (outcome != null && !revealFinished) {
            winSparkle.snapTo(0f)
            val sliceCenter = outcome.sliceIndex * sliceSweep + sliceSweep * 0.5f
            val baseTarget = ((270f - sliceCenter) % 360f + 360f) % 360f
            val fullSpins = 5 * 360f
            val targetAngle = fullSpins + baseTarget

            if (skipSpin || reducedMotion) {
                wheelRotation.snapTo(targetAngle)
                pointerTilt.snapTo(0f)
                haptics.rewardSlam()
                launch { winSparkle.animateTo(1f, tween(420, easing = FastOutSlowInEasing)) }
                revealFinished = true
                currentOnRevealComplete(outcome)
                return@LaunchedEffect
            }

            lastCrossedWedge = floor(wheelRotation.value / sliceSweep).toInt()
            prevAngle = wheelRotation.value

            wheelRotation.animateTo(
                targetValue = targetAngle,
                animationSpec = tween(
                    durationMillis = 3100,
                    easing = CubicBezierEasing(0.14f, 0.85f, 0.22f, 1.0f)
                )
            ) {
                val wedgeIdx = floor(value / sliceSweep).toInt()
                if (wedgeIdx != lastCrossedWedge) {
                    lastCrossedWedge = wedgeIdx
                    haptics.tap()
                    val speedRatio = ((value - prevAngle).coerceIn(0f, 25f) / 25f).toDouble()
                    currentOnWheelTick(speedRatio * 240.0)
                }
                prevAngle = value
            }
            pointerTilt.animateTo(-20f, tween(70))
            pointerTilt.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
            haptics.rewardSlam()
            launch { winSparkle.animateTo(1f, tween(760, easing = FastOutSlowInEasing)) }
            delay(110)
            revealFinished = true
            currentOnRevealComplete(outcome)
        }
    }

    val textMeasurer = rememberTextMeasurer()
    // Pre-measure all slice labels once rather than re-running TextLayout 8x every animation frame
    val measuredSliceLabels = remember(textMeasurer, slices) {
        slices.map { slice ->
            textMeasurer.measure(
                text = slice.shortLabel,
                style = TextStyle(
                    color = Color(slice.textHex),
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            )
        }
    }
    val tailPath = remember { Path() }
    val pointerPath = remember { Path() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(biome.bottomBgHex).copy(alpha = 0.84f))
            .clickable(enabled = outcome != null && !revealFinished) {
                haptics.tap()
                skipSpin = true
            }
            .safeDrawingPadding()
            .testTag("tadpole_wheel_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 430.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(3.dp, FrogGold),
            elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                FrogGold.copy(alpha = 0.20f),
                                MaterialTheme.colorScheme.surface
                            )
                        )
                    )
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFFFF0C2),
                    border = BorderStroke(1.5.dp, FrogGold)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocalFireDepartment,
                            contentDescription = null,
                            tint = Color(0xFFE86252),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${encounter.streakMilestone}-STREAK HOT WHEEL!",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = SunnyAmberOnSoft
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MiniGameFrogPilotBadge(size = 34.dp)
                    Text(
                        text = "Tadpole Wheel of Fortune",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                }
                Text(
                    text = if (!encounter.hasSpun) {
                        stringResource(R.string.tadpole_wheel_drag_hint)
                    } else if (!revealFinished) {
                        stringResource(R.string.mini_game_tap_to_skip)
                    } else {
                        "Amazing streak! Every spin is a guaranteed hot-streak pond prize!"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Spinning Wheel + Direct Drag/Flick Gesture + Pointer + Win Sparkle Canvas (#26)
                Box(
                    modifier = Modifier
                        .size(258.dp)
                        .pointerInput(encounter.hasSpun) {
                            if (encounter.hasSpun) return@pointerInput
                            detectDragGestures(
                                onDragStart = { dragAccum = 0f },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    dragAccum += kotlin.math.hypot(dragAmount.x.toDouble(), dragAmount.y.toDouble()).toFloat()
                                    if (dragAccum >= 64f) {
                                        dragAccum = 0f
                                        haptics.tap()
                                        onSpinWheel()
                                    }
                                }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width * 0.5f
                        val cy = size.height * 0.53f
                        val outerR = size.minDimension * 0.44f
                        val wheelR = outerR - 8.dp.toPx()
                        val hubOuterR = 23.dp.toPx()

                        // Soft golden drop glow behind wheel
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(FrogGold.copy(alpha = 0.30f), Color.Transparent),
                                center = Offset(cx, cy),
                                radius = outerR * 1.12f
                            ),
                            radius = outerR * 1.12f,
                            center = Offset(cx, cy)
                        )

                        // Outer gold rim
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFFFFE57F), FrogGold, Color(0xFFB45309)),
                                center = Offset(cx, cy),
                                radius = outerR
                            ),
                            radius = outerR,
                            center = Offset(cx, cy)
                        )

                        val currentRotation = wheelRotation.value
                        val winGlowPulse = winGlowPulseState.value
                        val idleLightPhase = idleLightPhaseState.value

                        // Rotating wheel slices + dynamically centered wedge labels (never clip!)
                        rotate(degrees = currentRotation, pivot = Offset(cx, cy)) {
                            slices.forEachIndexed { idx, slice ->
                                val startAngle = idx * sliceSweep
                                drawArc(
                                    color = Color(slice.colorHex),
                                    startAngle = startAngle,
                                    sweepAngle = sliceSweep,
                                    useCenter = true,
                                    topLeft = Offset(cx - wheelR, cy - wheelR),
                                    size = Size(wheelR * 2f, wheelR * 2f)
                                )
                                // Winning wedge spotlight pulse once settled!
                                if (revealFinished && outcome?.sliceIndex == idx) {
                                    drawArc(
                                        color = Color.White.copy(alpha = winGlowPulse * 0.44f),
                                        startAngle = startAngle,
                                        sweepAngle = sliceSweep,
                                        useCenter = true,
                                        topLeft = Offset(cx - wheelR, cy - wheelR),
                                        size = Size(wheelR * 2f, wheelR * 2f)
                                    )
                                }
                                drawArc(
                                    color = Color.White.copy(alpha = 0.88f),
                                    startAngle = startAngle,
                                    sweepAngle = sliceSweep,
                                    useCenter = true,
                                    topLeft = Offset(cx - wheelR, cy - wheelR),
                                    size = Size(wheelR * 2f, wheelR * 2f),
                                    style = Stroke(1.8.dp.toPx())
                                )

                                // Center pre-measured label radially between hub edge and outer rim
                                val midAngle = startAngle + sliceSweep * 0.5f
                                val measured = measuredSliceLabels[idx]
                                val innerEdge = hubOuterR + 6.dp.toPx()
                                val outerEdge = wheelR - 11.dp.toPx()
                                val radialSpan = (outerEdge - innerEdge).coerceAtLeast(1f)
                                val radialStart = innerEdge + ((radialSpan - measured.size.width) * 0.5f).coerceAtLeast(0f)

                                // Keep slice labels upright on left half of wheel (#26)
                                val worldAngle = (((midAngle + currentRotation) % 360f) + 360f) % 360f
                                val flipLabel = worldAngle in 90f..270f
                                rotate(degrees = midAngle, pivot = Offset(cx, cy)) {
                                    drawCircle(
                                        color = Color.White.copy(alpha = 0.55f),
                                        radius = 2.dp.toPx(),
                                        center = Offset(cx + wheelR - 5.5.dp.toPx(), cy)
                                    )
                                    val labelCx = cx + radialStart + measured.size.width * 0.5f
                                    if (flipLabel) {
                                        rotate(degrees = 180f, pivot = Offset(labelCx, cy)) {
                                            drawText(
                                                textLayoutResult = measured,
                                                topLeft = Offset(
                                                    x = cx + radialStart,
                                                    y = cy - measured.size.height * 0.5f
                                                )
                                            )
                                        }
                                    } else {
                                        drawText(
                                            textLayoutResult = measured,
                                            topLeft = Offset(
                                                x = cx + radialStart,
                                                y = cy - measured.size.height * 0.5f
                                            )
                                        )
                                    }
                                }
                            }
                        }

                        // Subtle recessed rim depth vignette around wheel face
                        drawCircle(
                            brush = Brush.radialGradient(
                                0.0f to Color.Transparent,
                                0.82f to Color.Transparent,
                                1.0f to Color.Black.copy(alpha = 0.22f),
                                center = Offset(cx, cy),
                                radius = wheelR
                            ),
                            radius = wheelR,
                            center = Offset(cx, cy)
                        )

                        // Chasing rim peg lights around outer ring with warm halos
                        val lightStep = if (outcome != null && !revealFinished) lastCrossedWedge else idleLightPhase.toInt()
                        for (i in 0 until 16) {
                            val rad = (i * 22.5) * PI / 180.0
                            val lx = cx + (cos(rad) * (outerR - 4.dp.toPx())).toFloat()
                            val ly = cy + (sin(rad) * (outerR - 4.dp.toPx())).toFloat()
                            val lit = if (revealFinished) (i % 2 == 0) == (winGlowPulse > 0.48f) else (i + lightStep) % 2 == 0
                            if (lit) {
                                drawCircle(
                                    color = Color(0xFFFFF5B8).copy(alpha = 0.42f),
                                    radius = 5.4.dp.toPx(),
                                    center = Offset(lx, ly)
                                )
                            }
                            drawCircle(
                                color = if (lit) Color(0xFFFFFBE0) else Color(0xFF9A5B00),
                                radius = if (lit) 3.dp.toPx() else 2.2.dp.toPx(),
                                center = Offset(lx, ly)
                            )
                        }

                        // Center emerald tadpole hub with 3D metallic ring & glossy shading
                        drawCircle(
                            color = Color.Black.copy(alpha = 0.24f),
                            radius = hubOuterR + 1.5.dp.toPx(),
                            center = Offset(cx, cy + 2.dp.toPx())
                        )
                        drawCircle(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0xFFFFF3B0), FrogGold, Color(0xFFB45309)),
                                startY = cy - hubOuterR,
                                endY = cy + hubOuterR
                            ),
                            radius = hubOuterR,
                            center = Offset(cx, cy)
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFF4ADE80), SproutEmerald, Color(0xFF0E6E42)),
                                center = Offset(cx - 5.dp.toPx(), cy - 6.dp.toPx()),
                                radius = 22.dp.toPx()
                            ),
                            radius = 19.dp.toPx(),
                            center = Offset(cx, cy)
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.35f),
                            radius = 19.dp.toPx(),
                            center = Offset(cx, cy),
                            style = Stroke(1.2.dp.toPx())
                        )
                        drawCircle(color = Color.White, radius = 5.6.dp.toPx(), center = Offset(cx - 2.dp.toPx(), cy))
                        tailPath.reset()
                        tailPath.moveTo(cx + 3.dp.toPx(), cy)
                        tailPath.quadraticTo(cx + 9.5.dp.toPx(), cy - 5.dp.toPx(), cx + 12.5.dp.toPx(), cy + 2.dp.toPx())
                        drawPath(tailPath, Color.White, style = Stroke(2.4.dp.toPx()))
                        drawCircle(color = Color(0xFF0A3D22), radius = 1.6.dp.toPx(), center = Offset(cx - 4.dp.toPx(), cy - 1.5.dp.toPx()))
                        drawCircle(color = Color.White, radius = 0.6.dp.toPx(), center = Offset(cx - 4.5.dp.toPx(), cy - 2.0.dp.toPx()))

                        // Pointer 4-point sparkle burst on settle!
                        val sp = winSparkle.value
                        if (sp > 0.02f && sp < 0.99f) {
                            val alpha = (1f - sp).coerceIn(0f, 1f)
                            val burstOrigin = Offset(cx, cy - wheelR + 8.dp.toPx())
                            for (p in 0 until 10) {
                                val a = (-165.0 + p * 17.0) * PI / 180.0
                                val dist = (10f + sp * 44f).dp.toPx()
                                val pos = Offset(
                                    burstOrigin.x + (cos(a) * dist).toFloat(),
                                    burstOrigin.y + (sin(a) * dist).toFloat()
                                )
                                val col = WHEEL_BURST_COLORS[p % WHEEL_BURST_COLORS.size].copy(alpha = alpha)
                                if (p % 2 == 0) {
                                    drawFourPointSparkle(
                                        center = pos,
                                        r = (6.4f * alpha + 1.5f).dp.toPx(),
                                        color = col
                                    )
                                } else {
                                    drawCircle(
                                        color = col,
                                        radius = (3.6f * alpha + 1f).dp.toPx(),
                                        center = pos
                                    )
                                }
                            }
                        }

                        // Subtle real-time pointer deflection during active spin (evaluated in draw phase)
                        val activePointerDeg = if (outcome != null && !revealFinished) {
                            val localFrac = ((currentRotation % sliceSweep) + sliceSweep) % sliceSweep / sliceSweep
                            -22f * sin(localFrac * PI).toFloat()
                        } else {
                            pointerTilt.value
                        }

                        // Animated top pointer clacker with drop shadow, gradient & gold pivot pin
                        val pointerPivot = Offset(cx, cy - outerR - 4.dp.toPx())
                        rotate(degrees = activePointerDeg, pivot = pointerPivot) {
                            // Soft cast shadow onto wheel
                            pointerPath.reset()
                            pointerPath.moveTo(cx, cy - wheelR + 12.dp.toPx())
                            pointerPath.lineTo(cx - 12.dp.toPx(), cy - outerR - 4.dp.toPx())
                            pointerPath.lineTo(cx + 12.dp.toPx(), cy - outerR - 4.dp.toPx())
                            pointerPath.close()
                            drawPath(pointerPath, Color.Black.copy(alpha = 0.24f))

                            pointerPath.reset()
                            pointerPath.moveTo(cx, cy - wheelR + 10.dp.toPx())
                            pointerPath.lineTo(cx - 12.dp.toPx(), cy - outerR - 6.dp.toPx())
                            pointerPath.lineTo(cx + 12.dp.toPx(), cy - outerR - 6.dp.toPx())
                            pointerPath.close()
                            drawPath(
                                path = pointerPath,
                                brush = Brush.verticalGradient(
                                    colors = listOf(Color(0xFFFF6B5E), Color(0xFFD92E24)),
                                    startY = cy - outerR - 6.dp.toPx(),
                                    endY = cy - wheelR + 10.dp.toPx()
                                )
                            )
                            drawPath(pointerPath, Color.White, style = Stroke(2.dp.toPx()))
                            // Gleaming gold pivot rivet
                            drawCircle(
                                color = FrogGold,
                                radius = 4.2.dp.toPx(),
                                center = Offset(cx, cy - outerR - 3.dp.toPx())
                            )
                            drawCircle(
                                color = Color(0xFFFFF8CC),
                                radius = 1.6.dp.toPx(),
                                center = Offset(cx - 1.dp.toPx(), cy - outerR - 4.dp.toPx())
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                AnimatedVisibility(
                    visible = revealFinished && outcome != null,
                    enter = fadeIn(tween(240)) + scaleIn(spring(dampingRatio = 0.7f))
                ) {
                    if (outcome != null) {
                        TadpoleWheelOutcomeCard(outcome = outcome)
                    }
                }

                if (revealFinished && outcome != null) {
                    Spacer(modifier = Modifier.height(14.dp))
                    val isStamp = outcome.prize is TadpoleWheelPrize.Stamp
                    Button(
                        onClick = onContinue,
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isStamp) BerryPlum else SproutEmerald
                        ),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .testTag("tadpole_wheel_continue_button")
                    ) {
                        if (isStamp) {
                            Icon(Icons.Filled.Book, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(
                            text = if (isStamp) "Press Stamp Into Book!" else "Claim & Keep Streak Going!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    Button(
                        onClick = onSpinWheel,
                        enabled = !encounter.hasSpun,
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706)),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .testTag("tadpole_wheel_spin_button")
                    ) {
                        Icon(Icons.Filled.Casino, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (encounter.hasSpun) "Spinning..." else "Spin the Hot-Streak Wheel!",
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

@Composable
private fun TadpoleWheelOutcomeCard(outcome: TadpoleWheelOutcome) {
    when (val prize = outcome.prize) {
        is TadpoleWheelPrize.GoldStars -> {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFFFFF5D6),
                border = BorderStroke(2.dp, FrogGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GoldStarTreasureEmblem(size = 48.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "+${prize.amount} Gold Stars!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = SunnyAmberOnSoft
                        )
                        Text(
                            text = "Hot-streak wheel bonus added to your stars!",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted
                        )
                    }
                }
            }
        }
        is TadpoleWheelPrize.Key -> {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFFDDF4FC),
                border = BorderStroke(2.dp, SkyCerulean),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OrnatePondKeyEmblem(size = 48.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "+${prize.count} Mystery ${if (prize.count == 1) "Key" else "Keys"}!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = SkyCeruleanOnSoft
                        )
                        Text(
                            text = "Save them for sunken Treasure Chests!",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted
                        )
                    }
                }
            }
        }
        is TadpoleWheelPrize.Collectible -> {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(prize.item.rarity.badgeBgHex),
                border = BorderStroke(2.dp, Color(prize.item.rarity.borderHex)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PondCollectiblePreviewBadge(item = prize.item, size = 50.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Unlocked ${prize.item.name}!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(prize.item.rarity.badgeTextHex)
                        )
                        Text(
                            text = "${prize.item.rarity.label} ${prize.item.type.label} — equip it in Pets & Pond!",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted
                        )
                    }
                }
            }
        }
        is TadpoleWheelPrize.Stamp -> {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(prize.stamp.rarity.badgeBgHex),
                border = BorderStroke(2.dp, Color(prize.stamp.rarity.borderHex)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FrogStampArtwork(stamp = prize.stamp, collected = true, size = 48.dp, animateEffects = false)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${prize.stamp.name} Stamp!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = InkCharcoal
                        )
                        Text(
                            text = if (prize.isDuplicate) {
                                "Foil Upgrade +${prize.duplicateBonusStars} ★"
                            } else {
                                "NEW ${prize.stamp.rarity.label} Frog Stamp!"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(prize.stamp.rarity.badgeTextHex)
                        )
                    }
                }
            }
        }
    }
}
