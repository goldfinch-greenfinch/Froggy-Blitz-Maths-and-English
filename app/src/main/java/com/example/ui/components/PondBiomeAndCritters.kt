package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.gamification.CritterMotion
import com.example.domain.gamification.PetCareSnapshot
import com.example.domain.gamification.PondBiome
import com.example.domain.gamification.PondCritter
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

private val SWAMP_CATTAIL_X = floatArrayOf(0.06f, 0.12f, 0.89f, 0.94f)

/**
 * Atmospheric biome backdrop for both HomeScreen and PracticeScreen.
 * In Practice mode, decorative ambiance is softened so questions remain razor-sharp.
 */
@Composable
fun PondBiomeBackdrop(
    biome: PondBiome,
    isPracticeMode: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val transition = rememberInfiniteTransition(label = "biome_ambiance")
    val phaseState = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(7200, easing = LinearEasing), RepeatMode.Restart),
        label = "biome_phase"
    )
    val glowPulseState = transition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Reverse),
        label = "biome_glow"
    )

    val topColor = Color(biome.topBgHex)
    val midColor = Color(biome.midBgHex)
    val bottomColor = Color(biome.bottomBgHex)
    val accentColor = Color(biome.accentHex)
    val particleColor = Color(biome.particleHex)
    val alphaScale = if (isPracticeMode) 0.48f else 0.92f
    val bgBrush = remember(topColor, midColor, bottomColor) {
        Brush.verticalGradient(colors = listOf(topColor, midColor, bottomColor))
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgBrush)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val phase = phaseState.value
            val glowPulse = glowPulseState.value
            val w = size.width
            val h = size.height
            when (biome.id) {
                "biome_night_pond" -> {
                    // Crescent moon + glowing cyan firefly motes
                    val moonCenter = Offset(w * 0.82f, h * 0.12f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x6672EFDD), Color.Transparent),
                            center = moonCenter,
                            radius = 56.dp.toPx()
                        ),
                        radius = 56.dp.toPx(),
                        center = moonCenter
                    )
                    drawCircle(Color(0xFFFFF8DC).copy(alpha = 0.85f * alphaScale), 18.dp.toPx(), moonCenter)
                    drawCircle(topColor, 15.dp.toPx(), Offset(moonCenter.x + 7.dp.toPx(), moonCenter.y - 4.dp.toPx()))

                    // Floating bioluminescent orbs
                    for (i in 0 until 10) {
                        val t = (phase + i * 0.11f) % 1f
                        val x = w * (0.08f + ((i * 0.19f) % 0.84f)) + sin((phase * 2f * PI + i).toDouble()).toFloat() * 14.dp.toPx()
                        val y = h * (0.86f - t * 0.72f)
                        val r = (3.5f + (i % 3) * 1.8f).dp.toPx()
                        val a = sin(t * PI).toFloat() * glowPulse * alphaScale
                        drawCircle(particleColor.copy(alpha = 0.32f * a), r * 2.8f, Offset(x, y))
                        drawCircle(Color.White.copy(alpha = 0.85f * a), r, Offset(x, y))
                    }
                }
                "biome_sakura_garden" -> {
                    // Soft sunlit pond ripples + gently drifting sakura petals
                    drawOval(
                        color = accentColor.copy(alpha = 0.08f * alphaScale),
                        topLeft = Offset(w * 0.12f, h * 0.76f),
                        size = Size(w * 0.76f, h * 0.16f),
                        style = Stroke(2.dp.toPx())
                    )
                    for (i in 0 until 9) {
                        val t = (phase + i * 0.13f) % 1f
                        val px = w * ((0.10f + i * 0.14f + t * 0.22f) % 1f)
                        val py = h * (t * 0.92f)
                        val petalA = sin(t * PI).toFloat() * 0.75f * alphaScale
                        rotate(degrees = t * 240f + i * 40f, pivot = Offset(px, py)) {
                            drawOval(
                                color = particleColor.copy(alpha = petalA),
                                topLeft = Offset(px - 6.dp.toPx(), py - 3.5.dp.toPx()),
                                size = Size(12.dp.toPx(), 7.dp.toPx())
                            )
                        }
                    }
                }
                "biome_sunset_swamp" -> {
                    // Warm golden sunset disc + swaying cattail silhouettes
                    val sunCenter = Offset(w * 0.50f, h * 0.16f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x66FFB703).copy(alpha = 0.55f * alphaScale), Color.Transparent),
                            center = sunCenter,
                            radius = 120.dp.toPx()
                        ),
                        radius = 120.dp.toPx(),
                        center = sunCenter
                    )
                    val sway = sin(phase * 2f * PI).toFloat() * 6.dp.toPx()
                    SWAMP_CATTAIL_X.forEachIndexed { idx, nx ->
                        val baseX = w * nx
                        val topY = h * (0.70f + (idx % 2) * 0.06f)
                        drawLine(
                            color = Color(0xFF7C4A22).copy(alpha = 0.25f * alphaScale),
                            start = Offset(baseX, h),
                            end = Offset(baseX + sway, topY),
                            strokeWidth = 3.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        drawRoundRect(
                            color = Color(0xFF6B3A19).copy(alpha = 0.30f * alphaScale),
                            topLeft = Offset(baseX + sway - 4.5.dp.toPx(), topY - 12.dp.toPx()),
                            size = Size(9.dp.toPx(), 24.dp.toPx()),
                            cornerRadius = CornerRadius(4.dp.toPx())
                        )
                    }
                }
                "biome_rainforest_mist" -> {
                    // Soft canopy mist bands & emerald dewdrop sparkles
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White.copy(alpha = 0.35f * alphaScale), Color.Transparent),
                            center = Offset(w * 0.25f, h * 0.18f),
                            radius = w * 0.55f
                        ),
                        radius = w * 0.55f,
                        center = Offset(w * 0.25f, h * 0.18f)
                    )
                    for (i in 0 until 7) {
                        val t = (phase + i * 0.15f) % 1f
                        val x = w * (0.10f + i * 0.13f)
                        val y = h * (0.14f + t * 0.68f)
                        drawCircle(
                            color = particleColor.copy(alpha = 0.35f * sin(t * PI).toFloat() * alphaScale),
                            radius = 3.5.dp.toPx(),
                            center = Offset(x, y)
                        )
                    }
                }
                "biome_seasonal_valentines" -> {
                    // Warm rosy glow + gently rising hearts & rose petals
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x55FF85A2).copy(alpha = 0.50f * alphaScale), Color.Transparent),
                            center = Offset(w * 0.50f, h * 0.14f),
                            radius = 150.dp.toPx()
                        ),
                        radius = 150.dp.toPx(),
                        center = Offset(w * 0.50f, h * 0.14f)
                    )
                    for (i in 0 until 10) {
                        val t = (phase + i * 0.11f) % 1f
                        val hx = w * (0.08f + ((i * 0.19f) % 0.84f)) + sin((phase * 2f * PI + i).toDouble()).toFloat() * 14.dp.toPx()
                        val hy = h * (0.90f - t * 0.78f)
                        val a = sin(t * PI).toFloat() * 0.52f * alphaScale
                        drawHeartShape(
                            center = Offset(hx, hy),
                            radius = (6f + (i % 3) * 2.5f).dp.toPx(),
                            color = if (i % 2 == 0) Color(0xFFE11D48).copy(alpha = a) else Color(0xFFFF7AA2).copy(alpha = a)
                        )
                    }
                }
                "biome_seasonal_easter" -> {
                    // Spring sunbeam + pastel painted eggs on meadow edge + drifting spring blossoms
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x55FFE66D).copy(alpha = 0.58f * alphaScale), Color.Transparent),
                            center = Offset(w * 0.82f, h * 0.10f),
                            radius = 135.dp.toPx()
                        ),
                        radius = 135.dp.toPx(),
                        center = Offset(w * 0.82f, h * 0.10f)
                    )
                    // Subtle pastel Easter eggs nestled along lower corners
                    val eggColors = listOf(Color(0xFFFF99C8), Color(0xFFA9DEF9), Color(0xFFFCF6BD), Color(0xFFD0F4DE))
                    listOf(0.08f, 0.15f, 0.85f, 0.92f).forEachIndexed { idx, ex ->
                        drawOval(
                            color = eggColors[idx].copy(alpha = 0.42f * alphaScale),
                            topLeft = Offset(w * ex - 10.dp.toPx(), h * 0.88f - 14.dp.toPx()),
                            size = Size(20.dp.toPx(), 26.dp.toPx())
                        )
                    }
                    for (i in 0 until 8) {
                        val t = (phase + i * 0.13f) % 1f
                        val bx = w * ((0.12f + i * 0.13f + t * 0.16f) % 1f)
                        val by = h * (t * 0.88f)
                        val a = sin(t * PI).toFloat() * 0.58f * alphaScale
                        drawCircle(eggColors[i % eggColors.size].copy(alpha = a), 5.dp.toPx(), Offset(bx, by))
                        drawCircle(Color.White.copy(alpha = a * 0.8f), 2.dp.toPx(), Offset(bx, by))
                    }
                }
                "biome_seasonal_heart_aversary" -> {
                    // End-of-June radiant twin-heart sunlit aura + floating golden stars & ruby hearts
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x55FFB703).copy(alpha = 0.52f * alphaScale), Color(0x33FF5C8A).copy(alpha = 0.35f * alphaScale), Color.Transparent),
                            center = Offset(w * 0.50f, h * 0.16f),
                            radius = 165.dp.toPx()
                        ),
                        radius = 165.dp.toPx(),
                        center = Offset(w * 0.50f, h * 0.16f)
                    )
                    // Subtle celebratory twin hearts watermark in sky
                    drawHeartShape(Offset(w * 0.16f, h * 0.16f), 14.dp.toPx(), Color(0xFFE63973).copy(alpha = 0.18f * alphaScale))
                    drawHeartShape(Offset(w * 0.21f, h * 0.18f), 11.dp.toPx(), Color(0xFFFFB703).copy(alpha = 0.22f * alphaScale))
                    for (i in 0 until 10) {
                        val t = (phase + i * 0.10f) % 1f
                        val cx = w * (0.08f + ((i * 0.17f) % 0.84f)) + sin((phase * 2f * PI + i).toDouble()).toFloat() * 12.dp.toPx()
                        val cy = h * (0.88f - t * 0.78f)
                        val a = sin(t * PI).toFloat() * 0.58f * alphaScale
                        if (i % 2 == 0) {
                            drawHeartShape(Offset(cx, cy), (5.5f + (i % 3) * 2f).dp.toPx(), Color(0xFFE63973).copy(alpha = a))
                        } else {
                            drawMiniStar(cx, cy, (5f + (i % 2) * 2f).dp.toPx(), Color(0xFFFFB703).copy(alpha = a))
                        }
                    }
                }
                "biome_seasonal_halloween" -> {
                    // Harvest golden moon + fluttering friendly bats + glowing pumpkin lanterns
                    val moonCenter = Offset(w * 0.80f, h * 0.13f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x66FF9F1C).copy(alpha = 0.65f * alphaScale), Color.Transparent),
                            center = moonCenter,
                            radius = 66.dp.toPx()
                        ),
                        radius = 66.dp.toPx(),
                        center = moonCenter
                    )
                    drawCircle(Color(0xFFFFE599).copy(alpha = 0.88f * alphaScale), 20.dp.toPx(), moonCenter)
                    // Glowing pumpkin lantern orbs along bottom pond edge
                    listOf(0.11f, 0.89f).forEach { px ->
                        val c = Offset(w * px, h * 0.87f)
                        drawCircle(Color(0x44FF7A00).copy(alpha = 0.48f * glowPulse * alphaScale), 26.dp.toPx(), c)
                        drawOval(Color(0xFFFF7A00).copy(alpha = 0.42f * alphaScale), Offset(c.x - 14.dp.toPx(), c.y - 10.dp.toPx()), Size(28.dp.toPx(), 20.dp.toPx()))
                    }
                    // Floating spooky-cute golden firefly sparks & drifting bats
                    for (i in 0 until 8) {
                        val t = (phase + i * 0.125f) % 1f
                        val x = w * ((0.06f + i * 0.14f + t * 0.18f) % 1f)
                        val y = h * (0.18f + (i % 4) * 0.16f) + sin((phase * 4f * PI + i).toDouble()).toFloat() * 8.dp.toPx()
                        val a = sin(t * PI).toFloat() * 0.68f * alphaScale
                        if (i % 2 == 0) {
                            drawCircle(Color(0xFFFFB703).copy(alpha = a), 3.dp.toPx(), Offset(x, y))
                        } else {
                            // Tiny bat silhouette
                            drawArc(Color(0xFF0F071E).copy(alpha = a * 0.8f), 190f, 160f, false, Offset(x - 8.dp.toPx(), y - 3.dp.toPx()), Size(8.dp.toPx(), 6.dp.toPx()), style = Stroke(2.dp.toPx()))
                            drawArc(Color(0xFF0F071E).copy(alpha = a * 0.8f), 190f, 160f, false, Offset(x, y - 3.dp.toPx()), Size(8.dp.toPx(), 6.dp.toPx()), style = Stroke(2.dp.toPx()))
                        }
                    }
                }
                "biome_seasonal_christmas" -> {
                    // Twinkling festive fairy-light garlands + gently falling snowflakes
                    val lightColors = listOf(Color(0xFFFF595E), Color(0xFFFFCA3A), Color(0xFF8AC926), Color(0xFF56CFE1))
                    for (i in 0 until 7) {
                        val lx = w * (0.08f + i * 0.14f)
                        val ly = h * (0.055f + sin(i * 0.9f) * 0.015f)
                        val bulbPulse = (0.55f + 0.45f * sin(phase * 2f * PI + i * 1.1f).toFloat()) * alphaScale
                        val lc = lightColors[i % lightColors.size]
                        drawCircle(lc.copy(alpha = 0.28f * bulbPulse), 13.dp.toPx(), Offset(lx, ly))
                        drawCircle(lc.copy(alpha = 0.85f * bulbPulse), 4.dp.toPx(), Offset(lx, ly))
                    }
                    for (i in 0 until 14) {
                        val t = (phase + i * 0.075f) % 1f
                        val sx = w * ((0.05f + i * 0.09f) % 0.92f) + sin((phase * 2f * PI + i).toDouble()).toFloat() * 12.dp.toPx()
                        val sy = h * (t * 0.94f)
                        val a = sin(t * PI).toFloat() * 0.78f * alphaScale
                        val r = (2.5f + (i % 3) * 1.3f).dp.toPx()
                        drawCircle(Color.White.copy(alpha = a), r, Offset(sx, sy))
                    }
                }
                else -> if (!drawGlobalSeasonalBiomeBackdrop(biome.id, phase, glowPulse, alphaScale, topColor)) {
                    // Classic Sunny Lily Pond: warm sunbeam glow + gentle pond ripples + corner lily pads
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x55FFE57F).copy(alpha = 0.55f * alphaScale), Color.Transparent),
                            center = Offset(w * 0.16f, h * 0.08f),
                            radius = 148.dp.toPx()
                        ),
                        radius = 148.dp.toPx(),
                        center = Offset(w * 0.16f, h * 0.08f)
                    )
                    val rippleScale = 0.86f + 0.14f * glowPulse
                    drawOval(
                        color = accentColor.copy(alpha = 0.10f * alphaScale),
                        topLeft = Offset(w * 0.16f, h * 0.78f),
                        size = Size(w * 0.68f * rippleScale, h * 0.12f),
                        style = Stroke(2.dp.toPx())
                    )
                    drawOval(
                        color = accentColor.copy(alpha = 0.055f * alphaScale),
                        topLeft = Offset(w * 0.08f, h * 0.75f),
                        size = Size(w * 0.84f * rippleScale, h * 0.17f),
                        style = Stroke(1.4.dp.toPx())
                    )
                    // Subtle floating botanical lily pads along screen edges
                    drawNotchedLilyPad(
                        center = Offset(w * 0.04f, h * 0.30f),
                        radius = w * 0.11f,
                        notchAngleDeg = 18f,
                        fill = accentColor.copy(alpha = 0.10f * alphaScale),
                        veinColor = Color.White.copy(alpha = 0.14f * alphaScale)
                    )
                    drawNotchedLilyPad(
                        center = Offset(w * 0.96f, h * 0.82f),
                        radius = w * 0.15f,
                        notchAngleDeg = 195f,
                        fill = accentColor.copy(alpha = 0.11f * alphaScale),
                        veinColor = Color.White.copy(alpha = 0.14f * alphaScale)
                    )
                    drawMiniLotusBloom(
                        center = Offset(w * 0.91f, h * 0.78f),
                        radius = 14.dp.toPx(),
                        petalColor = Color(0xFFF47C9B).copy(alpha = 0.24f * alphaScale),
                        coreColor = Color(0xFFFFC837).copy(alpha = 0.30f * alphaScale)
                    )
                }
            }

            // Subtle signature notched lily-pad framing on all non-classic biomes as well
            if (biome.id != "biome_sunny_pond") {
                val edgePadAlpha = if (biome.isDarkBackdrop) 0.14f else 0.10f
                drawNotchedLilyPad(
                    center = Offset(w * 0.05f, h * 0.86f),
                    radius = w * 0.13f,
                    notchAngleDeg = -28f,
                    fill = accentColor.copy(alpha = edgePadAlpha * alphaScale),
                    veinColor = particleColor.copy(alpha = edgePadAlpha * 1.4f * alphaScale)
                )
                drawNotchedLilyPad(
                    center = Offset(w * 0.95f, h * 0.28f),
                    radius = w * 0.10f,
                    notchAngleDeg = 160f,
                    fill = accentColor.copy(alpha = edgePadAlpha * 0.85f * alphaScale),
                    veinColor = particleColor.copy(alpha = edgePadAlpha * 1.2f * alphaScale)
                )
            }
        }
        content()
    }
}

private class RoamingPetAgent(
    val critter: PondCritter,
    var nx: Float,
    var ny: Float,
    var targetX: Float,
    var targetY: Float,
    var facingRight: Boolean,
    var pauseSeconds: Float,
    var phase: Float,
    val speed: Float,
    val trail: ArrayDeque<Offset> = ArrayDeque()
)

private fun pickNextWaypoint(
    motion: CritterMotion,
    currentX: Float,
    rng: Random,
    avoidCenterBand: Boolean
): Offset {
    // Alternate across sides of the pond so pets visibly travel around rather than lingering in one corner
    val preferRight = when {
        currentX < 0.35f -> rng.nextFloat() < 0.80f
        currentX > 0.65f -> rng.nextFloat() < 0.20f
        else -> rng.nextBoolean()
    }
    var tx = if (preferRight) {
        0.58f + rng.nextFloat() * 0.34f
    } else {
        0.08f + rng.nextFloat() * 0.34f
    }
    var ty = when (motion) {
        CritterMotion.HOVER -> 0.14f + rng.nextFloat() * 0.48f
        CritterMotion.SWIM -> 0.64f + rng.nextFloat() * 0.24f
        CritterMotion.PERCH -> 0.56f + rng.nextFloat() * 0.30f
    }
    // Gently steer resting waypoints out of the hero frog's face center when desired
    if (avoidCenterBand && tx in 0.34f..0.66f && ty in 0.24f..0.72f) {
        tx = if (tx < 0.5f) 0.16f + rng.nextFloat() * 0.14f else 0.70f + rng.nextFloat() * 0.16f
    }
    return Offset(tx.coerceIn(0.08f, 0.92f), ty.coerceIn(0.12f, 0.90f))
}

private fun createInitialAgents(
    critters: List<PondCritter>,
    avoidCenterBand: Boolean
): List<RoamingPetAgent> {
    return critters.mapIndexed { idx, critter ->
        val rng = Random(critter.id.hashCode() * 31 + idx * 17)
        val startX = when (idx % 4) {
            0 -> 0.14f + rng.nextFloat() * 0.12f
            1 -> 0.74f + rng.nextFloat() * 0.14f
            2 -> 0.22f + rng.nextFloat() * 0.14f
            else -> 0.66f + rng.nextFloat() * 0.16f
        }
        val startY = when (critter.motion) {
            CritterMotion.HOVER -> 0.18f + (idx % 3) * 0.14f
            CritterMotion.SWIM -> 0.72f + (idx % 3) * 0.07f
            CritterMotion.PERCH -> 0.66f + (idx % 2) * 0.14f
        }.coerceIn(0.14f, 0.88f)
        val wp = pickNextWaypoint(critter.motion, startX, rng, avoidCenterBand)
        val speed = when (critter.motion) {
            CritterMotion.HOVER -> 0.14f + rng.nextFloat() * 0.05f
            CritterMotion.SWIM -> 0.11f + rng.nextFloat() * 0.04f
            CritterMotion.PERCH -> 0.085f + rng.nextFloat() * 0.03f
        }
        RoamingPetAgent(
            critter = critter,
            nx = startX,
            ny = startY,
            targetX = wp.x,
            targetY = wp.y,
            facingRight = wp.x >= startX,
            pauseSeconds = 0.25f * (idx % 3),
            phase = idx * 1.35f,
            speed = speed
        )
    }
}

private fun stepRoamingAgents(
    agents: List<RoamingPetAgent>,
    dtSec: Float,
    rng: Random,
    avoidCenterBand: Boolean,
    recordTrail: Boolean
) {
    for (agent in agents) {
        agent.phase += dtSec * when (agent.critter.motion) {
            CritterMotion.HOVER -> 3.4f
            CritterMotion.SWIM -> 2.8f
            CritterMotion.PERCH -> 2.4f
        }

        if (agent.pauseSeconds > 0f) {
            agent.pauseSeconds = (agent.pauseSeconds - dtSec).coerceAtLeast(0f)
            if (agent.pauseSeconds == 0f) {
                val next = pickNextWaypoint(agent.critter.motion, agent.nx, rng, avoidCenterBand)
                agent.targetX = next.x
                agent.targetY = next.y
            }
            continue
        }

        val dx = agent.targetX - agent.nx
        val dy = agent.targetY - agent.ny
        val dist = hypot(dx, dy)
        if (dist < 0.025f) {
            agent.pauseSeconds = when (agent.critter.motion) {
                CritterMotion.HOVER -> 0.45f + rng.nextFloat() * 0.65f
                CritterMotion.SWIM -> 0.35f + rng.nextFloat() * 0.60f
                CritterMotion.PERCH -> 0.90f + rng.nextFloat() * 1.15f
            }
        } else {
            val step = (agent.speed * dtSec).coerceAtMost(dist)
            val vx = (dx / dist) * step
            val vy = (dy / dist) * step
            agent.nx = (agent.nx + vx).coerceIn(0.07f, 0.93f)
            agent.ny = (agent.ny + vy).coerceIn(0.12f, 0.90f)
            if (abs(dx) > 0.012f) {
                agent.facingRight = dx >= 0f
            }
            if (recordTrail) {
                val last = agent.trail.lastOrNull()
                if (last == null || hypot(agent.nx - last.x, agent.ny - last.y) > 0.035f) {
                    agent.trail.addLast(Offset(agent.nx, agent.ny))
                    while (agent.trail.size > 6) {
                        agent.trail.removeFirst()
                    }
                }
            }
        }
    }
}

/**
 * Renders up to 3 equipped Pond Critter Pets actively roaming, swimming, flying, and exploring
 * around the player's pond on the Home screen. Tapping any pet opens its dedicated care screen!
 */
@Composable
fun PondCritterCompanionsCanvas(
    equippedCritters: List<PondCritter>,
    modifier: Modifier = Modifier,
    petCareById: Map<String, PetCareSnapshot> = emptyMap(),
    onPetClick: ((PondCritter) -> Unit)? = null
) {
    if (equippedCritters.isEmpty()) return

    val critterKey = remember(equippedCritters) { equippedCritters.map { it.id } }
    val agents = remember(critterKey) {
        createInitialAgents(equippedCritters.take(3), avoidCenterBand = true)
    }
    val frameTickState = remember { mutableLongStateOf(0L) }
    val canvasSizeRef = remember { FloatArray(2) }

    val transition = rememberInfiniteTransition(label = "pond_critters_flutter")
    val wingFlutterState = transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(210, easing = LinearEasing), RepeatMode.Reverse),
        label = "wing_flutter"
    )

    LaunchedEffect(critterKey) {
        val rng = Random(System.currentTimeMillis())
        var lastNanos = 0L
        while (true) {
            withFrameNanos { nowNanos ->
                if (lastNanos != 0L) {
                    val dt = ((nowNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    stepRoamingAgents(
                        agents = agents,
                        dtSec = dt,
                        rng = rng,
                        avoidCenterBand = true,
                        recordTrail = true
                    )
                    frameTickState.longValue = nowNanos
                }
                lastNanos = nowNanos
            }
        }
    }

    val tapModifier = if (onPetClick != null) {
        Modifier.pointerInput(critterKey, onPetClick) {
            detectTapGestures { tapOffset ->
                val w = canvasSizeRef[0]
                val h = canvasSizeRef[1]
                if (w <= 0f || h <= 0f) return@detectTapGestures
                val hitRadiusPx = 42.dp.toPx()
                var bestAgent: RoamingPetAgent? = null
                var bestDist = hitRadiusPx
                for (agent in agents) {
                    val px = agent.nx * w
                    val py = agent.ny * h
                    val d = hypot(tapOffset.x - px, tapOffset.y - py)
                    if (d <= bestDist) {
                        bestDist = d
                        bestAgent = agent
                    }
                }
                bestAgent?.let { onPetClick(it.critter) }
            }
        }
    } else {
        Modifier
    }

    Canvas(modifier = modifier.then(tapModifier)) {
        // Read frameTickState & wingFlutterState in draw phase only so host composable never recomposes at 60fps
        if (frameTickState.longValue < 0L) return@Canvas
        val wingFlutter = wingFlutterState.value
        val w = size.width
        val h = size.height
        canvasSizeRef[0] = w
        canvasSizeRef[1] = h
        val spriteScale = 16.dp.toPx()

        for (agent in agents) {
            // Subtle wake / stardust trail behind roaming pets
            agent.trail.forEachIndexed { trailIdx, pt ->
                val frac = (trailIdx + 1).toFloat() / (agent.trail.size + 1).toFloat()
                val tx = pt.x * w
                val ty = pt.y * h
                when (agent.critter.motion) {
                    CritterMotion.SWIM -> {
                        drawOval(
                            color = Color(0xFF56CFE1).copy(alpha = 0.24f * frac),
                            topLeft = Offset(tx - (9f * frac).dp.toPx(), ty + 4.dp.toPx()),
                            size = Size((18f * frac).dp.toPx(), (6f * frac).dp.toPx()),
                            style = Stroke(1.2.dp.toPx())
                        )
                    }
                    CritterMotion.HOVER -> {
                        drawCircle(
                            color = Color(agent.critter.accentHex).copy(alpha = 0.34f * frac),
                            radius = (2.6f * frac).dp.toPx(),
                            center = Offset(tx, ty)
                        )
                    }
                    CritterMotion.PERCH -> {
                        drawCircle(
                            color = Color(0xFF34D399).copy(alpha = 0.20f * frac),
                            radius = (2.2f * frac).dp.toPx(),
                            center = Offset(tx, ty + 8.dp.toPx())
                        )
                    }
                }
            }

            val bobY = when (agent.critter.motion) {
                CritterMotion.HOVER -> sin(agent.phase * 1.4f) * 6.dp.toPx()
                CritterMotion.SWIM -> cos(agent.phase * 1.3f) * 3.5.dp.toPx()
                CritterMotion.PERCH -> {
                    val hop = abs(sin(agent.phase * 1.5f))
                    if (agent.pauseSeconds > 0f) -hop * 1.5.dp.toPx() else -hop * 4.5.dp.toPx()
                }
            }
            val pos = Offset(
                x = agent.nx * w,
                y = (agent.ny * h + bobY).coerceIn(spriteScale, (h - spriteScale).coerceAtLeast(spriteScale))
            )

            // Soft touch-invitation aura beneath pet (lightweight concentric glow avoids per-frame Brush allocation)
            val auraColor = Color(agent.critter.accentHex)
            drawCircle(color = auraColor.copy(alpha = 0.11f), radius = spriteScale * 1.65f, center = pos)
            drawCircle(color = auraColor.copy(alpha = 0.13f), radius = spriteScale * 1.05f, center = pos)

            if (agent.facingRight) {
                drawCritterSprite(
                    critter = agent.critter,
                    center = pos,
                    scalePx = spriteScale,
                    phase = agent.phase,
                    wingFlutter = wingFlutter
                )
            } else {
                scale(scaleX = -1f, scaleY = 1f, pivot = pos) {
                    drawCritterSprite(
                        critter = agent.critter,
                        center = pos,
                        scalePx = spriteScale,
                        phase = agent.phase,
                        wingFlutter = wingFlutter
                    )
                }
            }

            // Tiny pulsing care badge if pet wants a snack/bath/cuddle
            val care = petCareById[agent.critter.id]
            if (care != null && care.needsCare) {
                val badgePos = Offset(pos.x + spriteScale * 0.9f, pos.y - spriteScale * 1.05f)
                val pulseR = (4.5f + sin(agent.phase * 2f) * 0.8f).dp.toPx()
                drawCircle(Color.White.copy(alpha = 0.92f), pulseR + 1.4.dp.toPx(), badgePos)
                drawCircle(Color(0xFFFF6B9D), pulseR, badgePos)
            }
        }
    }
}

/**
 * Renders EVERY unlocked Pond Critter Pet roaming freely across the pond stage (used in Dev QA
 * to inspect all 16 animated critters exploring sky, lily banks, and water simultaneously).
 */
@Composable
fun PondAllCrittersCanvas(
    critters: List<PondCritter>,
    modifier: Modifier = Modifier,
    onPetClick: ((PondCritter) -> Unit)? = null
) {
    if (critters.isEmpty()) return

    val critterKey = remember(critters) { critters.map { it.id } }
    val agents = remember(critterKey) {
        createInitialAgents(critters, avoidCenterBand = true)
    }
    val frameTickState = remember { mutableLongStateOf(0L) }
    val canvasSizeRef = remember { FloatArray(2) }

    val transition = rememberInfiniteTransition(label = "pond_all_critters")
    val wingFlutterState = transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(220, easing = LinearEasing), RepeatMode.Reverse),
        label = "all_wing_flutter"
    )

    LaunchedEffect(critterKey) {
        val rng = Random(System.currentTimeMillis() + 77L)
        var lastNanos = 0L
        while (true) {
            withFrameNanos { nowNanos ->
                if (lastNanos != 0L) {
                    val dt = ((nowNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    stepRoamingAgents(
                        agents = agents,
                        dtSec = dt,
                        rng = rng,
                        avoidCenterBand = true,
                        recordTrail = false
                    )
                    frameTickState.longValue = nowNanos
                }
                lastNanos = nowNanos
            }
        }
    }

    val tapModifier = if (onPetClick != null) {
        Modifier.pointerInput(critterKey, onPetClick) {
            detectTapGestures { tapOffset ->
                val w = canvasSizeRef[0]
                val h = canvasSizeRef[1]
                if (w <= 0f || h <= 0f) return@detectTapGestures
                val hitRadiusPx = 36.dp.toPx()
                var bestAgent: RoamingPetAgent? = null
                var bestDist = hitRadiusPx
                for (agent in agents) {
                    val px = agent.nx * w
                    val py = agent.ny * h
                    val d = hypot(tapOffset.x - px, tapOffset.y - py)
                    if (d <= bestDist) {
                        bestDist = d
                        bestAgent = agent
                    }
                }
                bestAgent?.let { onPetClick(it.critter) }
            }
        }
    } else {
        Modifier
    }

    Canvas(modifier = modifier.then(tapModifier)) {
        if (frameTickState.longValue < 0L) return@Canvas
        val wingFlutter = wingFlutterState.value
        val w = size.width
        val h = size.height
        canvasSizeRef[0] = w
        canvasSizeRef[1] = h
        val spriteScale = 12.dp.toPx()

        for (agent in agents) {
            val bobY = when (agent.critter.motion) {
                CritterMotion.HOVER -> sin(agent.phase * 1.4f) * 4.5.dp.toPx()
                CritterMotion.SWIM -> cos(agent.phase * 1.3f) * 3.dp.toPx()
                CritterMotion.PERCH -> -abs(sin(agent.phase * 1.4f)) * 3.dp.toPx()
            }
            val pos = Offset(
                x = agent.nx * w,
                y = (agent.ny * h + bobY).coerceIn(spriteScale, (h - spriteScale).coerceAtLeast(spriteScale))
            )
            if (agent.facingRight) {
                drawCritterSprite(
                    critter = agent.critter,
                    center = pos,
                    scalePx = spriteScale,
                    phase = agent.phase,
                    wingFlutter = wingFlutter
                )
            } else {
                scale(scaleX = -1f, scaleY = 1f, pivot = pos) {
                    drawCritterSprite(
                        critter = agent.critter,
                        center = pos,
                        scalePx = spriteScale,
                        phase = agent.phase,
                        wingFlutter = wingFlutter
                    )
                }
            }
        }
    }
}

@Composable
fun PondCritterPreviewIcon(
    critter: PondCritter,
    size: Dp = 46.dp,
    animate: Boolean = false,
    modifier: Modifier = Modifier
) {
    if (animate) {
        val transition = rememberInfiniteTransition(label = "pet_icon_anim")
        val phaseState = transition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
            label = "pet_icon_phase"
        )
        val flutterState = transition.animateFloat(
            initialValue = -1f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(240, easing = LinearEasing), RepeatMode.Reverse),
            label = "pet_icon_flutter"
        )
        Canvas(modifier = modifier.size(size)) {
            val phase = phaseState.value
            val flutter = flutterState.value
            val bob = sin(phase) * this.size.minDimension * 0.04f
            drawCritterSprite(
                critter = critter,
                center = Offset(this.size.width * 0.5f, this.size.height * 0.52f + bob),
                scalePx = this.size.minDimension * 0.34f,
                phase = phase,
                wingFlutter = flutter
            )
        }
    } else {
        Canvas(modifier = modifier.size(size)) {
            drawCritterSprite(
                critter = critter,
                center = Offset(this.size.width * 0.5f, this.size.height * 0.52f),
                scalePx = this.size.minDimension * 0.34f,
                phase = 0.6f,
                wingFlutter = 0.5f
            )
        }
    }
}

@Composable
fun PondBiomePreviewSwatch(
    biome: PondBiome,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val r = this.size.minDimension * 0.46f
        val c = Offset(this.size.width * 0.5f, this.size.height * 0.5f)
        val clipCircle = Path().apply {
            addOval(androidx.compose.ui.geometry.Rect(center = c, radius = r))
        }

        clipPath(clipCircle) {
            // Sky-to-water gradient
            drawCircle(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(biome.topBgHex), Color(biome.midBgHex), Color(biome.bottomBgHex)),
                    startY = c.y - r,
                    endY = c.y + r
                ),
                radius = r,
                center = c
            )

            when (biome.id) {
                "biome_night_pond" -> {
                    // Crescent moon + starlight sparkles + glowing cyan pond ripples
                    val moon = Offset(c.x + r * 0.34f, c.y - r * 0.34f)
                    drawCircle(Color(0x4472EFDD), r * 0.38f, moon)
                    drawCircle(Color(0xFFFFF8DC), r * 0.21f, moon)
                    drawCircle(Color(biome.topBgHex), r * 0.18f, Offset(moon.x + r * 0.09f, moon.y - r * 0.05f))
                    // Distant moonlit hill silhouette
                    drawOval(Color(0xFF0A2433), Offset(c.x - r * 1.1f, c.y + r * 0.16f), Size(r * 2.2f, r * 0.95f))
                    // Bioluminescent lily pad & glowing motes
                    drawOval(Color(0xFF164E63), Offset(c.x - r * 0.58f, c.y + r * 0.36f), Size(r * 1.02f, r * 0.34f))
                    drawOval(Color(0xFF72EFDD).copy(alpha = 0.72f), Offset(c.x - r * 0.58f, c.y + r * 0.36f), Size(r * 1.02f, r * 0.34f), style = Stroke(r * 0.05f))
                    listOf(Offset(-0.42f, -0.18f), Offset(-0.10f, -0.44f), Offset(0.18f, 0.05f), Offset(-0.32f, 0.12f)).forEach { pt ->
                        drawCircle(Color(0x6672EFDD), r * 0.12f, Offset(c.x + pt.x * r, c.y + pt.y * r))
                        drawCircle(Color.White, r * 0.05f, Offset(c.x + pt.x * r, c.y + pt.y * r))
                    }
                }
                "biome_sakura_garden" -> {
                    // Cherry blossom bough in upper-left + jade pond + floating petals
                    drawLine(
                        color = Color(0xFF6B3E2E),
                        start = Offset(c.x - r * 0.95f, c.y - r * 0.25f),
                        end = Offset(c.x + r * 0.15f, c.y - r * 0.52f),
                        strokeWidth = r * 0.10f,
                        cap = StrokeCap.Round
                    )
                    listOf(
                        Offset(-0.46f, -0.42f), Offset(-0.14f, -0.54f), Offset(0.14f, -0.48f), Offset(-0.28f, -0.26f)
                    ).forEach { b ->
                        drawCircle(Color(0xFFFFA6C9), r * 0.20f, Offset(c.x + b.x * r, c.y + b.y * r))
                        drawCircle(Color(0xFFFFE4EE), r * 0.10f, Offset(c.x + b.x * r, c.y + b.y * r))
                    }
                    // Tranquil jade koi pool
                    drawRect(
                        brush = Brush.verticalGradient(listOf(Color(0xFF9DE0D6), Color(0xFF4FB3A8))),
                        topLeft = Offset(c.x - r, c.y + r * 0.20f),
                        size = Size(r * 2f, r * 0.85f)
                    )
                    // Floating pink petals on pond
                    drawOval(Color(0xFFF472B6), Offset(c.x - r * 0.35f, c.y + r * 0.46f), Size(r * 0.28f, r * 0.14f))
                    drawOval(Color(0xFFFFB3D1), Offset(c.x + r * 0.24f, c.y + r * 0.32f), Size(r * 0.22f, r * 0.11f))
                }
                "biome_sunset_swamp" -> {
                    // Glowing golden sun setting behind cattails & violet-amber water
                    drawCircle(Color(0xFFFFD166), r * 0.34f, Offset(c.x, c.y - r * 0.04f))
                    drawCircle(Color(0xFFFFF4C2), r * 0.21f, Offset(c.x, c.y - r * 0.04f))
                    drawRect(
                        brush = Brush.verticalGradient(listOf(Color(0xFFE07A22).copy(alpha = 0.65f), Color(0xFF7B4397).copy(alpha = 0.65f))),
                        topLeft = Offset(c.x - r, c.y + r * 0.22f),
                        size = Size(r * 2f, r * 0.82f)
                    )
                    // Cattail reed silhouettes
                    listOf(-0.56f, 0.52f).forEach { rx ->
                        val bx = c.x + rx * r
                        drawLine(Color(0xFF5C2E14), Offset(bx, c.y + r), Offset(bx, c.y - r * 0.30f), r * 0.07f, StrokeCap.Round)
                        drawRoundRect(
                            color = Color(0xFF4A200B),
                            topLeft = Offset(bx - r * 0.09f, c.y - r * 0.42f),
                            size = Size(r * 0.18f, r * 0.36f),
                            cornerRadius = CornerRadius(r * 0.09f)
                        )
                    }
                }
                "biome_rainforest_mist" -> {
                    // Layered misty emerald mountains + lush fern fronds + waterfall ribbon
                    drawOval(Color(0xFF40916C).copy(alpha = 0.55f), Offset(c.x - r * 1.15f, c.y - r * 0.15f), Size(r * 1.6f, r * 1.2f))
                    drawOval(Color(0xFF2D6A4F).copy(alpha = 0.72f), Offset(c.x - r * 0.25f, c.y - r * 0.05f), Size(r * 1.4f, r * 1.1f))
                    // Misty waterfall streak
                    drawRoundRect(
                        color = Color(0xFFE0FBF6).copy(alpha = 0.75f),
                        topLeft = Offset(c.x + r * 0.14f, c.y - r * 0.12f),
                        size = Size(r * 0.18f, r * 0.68f),
                        cornerRadius = CornerRadius(r * 0.08f)
                    )
                    // Soft sunlit canopy mist band
                    drawOval(Color.White.copy(alpha = 0.55f), Offset(c.x - r * 0.8f, c.y + r * 0.28f), Size(r * 1.6f, r * 0.36f))
                    // Foreground dewdrop & emerald pad
                    drawOval(Color(0xFF169859), Offset(c.x - r * 0.65f, c.y + r * 0.44f), Size(r * 0.96f, r * 0.34f))
                }
                "biome_seasonal_valentines" -> {
                    drawRect(
                        brush = Brush.verticalGradient(listOf(Color(0xFFF9A8D4), Color(0xFFEC4899))),
                        topLeft = Offset(c.x - r, c.y + r * 0.24f),
                        size = Size(r * 2f, r * 0.80f)
                    )
                    drawHeartShape(Offset(c.x, c.y - r * 0.10f), r * 0.34f, Color(0xFFE11D48), Color.White, r * 0.05f)
                    drawHeartShape(Offset(c.x - r * 0.44f, c.y - r * 0.32f), r * 0.14f, Color(0xFFFF7AA2))
                    drawHeartShape(Offset(c.x + r * 0.46f, c.y - r * 0.28f), r * 0.14f, Color(0xFFFF7AA2))
                }
                "biome_seasonal_easter" -> {
                    drawCircle(Color(0xFFFFE66D), r * 0.24f, Offset(c.x + r * 0.42f, c.y - r * 0.42f))
                    drawOval(Color(0xFF86EFAC), Offset(c.x - r * 1.0f, c.y + r * 0.12f), Size(r * 2.0f, r * 0.90f))
                    drawOval(Color(0xFFFF99C8), Offset(c.x - r * 0.48f, c.y - r * 0.08f), Size(r * 0.38f, r * 0.50f))
                    drawOval(Color(0xFFA9DEF9), Offset(c.x + r * 0.10f, c.y - r * 0.06f), Size(r * 0.38f, r * 0.50f))
                    drawOval(Color(0xFFFCF6BD), Offset(c.x - r * 0.19f, c.y - r * 0.20f), Size(r * 0.40f, r * 0.52f))
                }
                "biome_seasonal_heart_aversary" -> {
                    drawCircle(Color(0xFFFFE599), r * 0.44f, Offset(c.x, c.y - r * 0.10f))
                    drawRect(
                        brush = Brush.verticalGradient(listOf(Color(0xFF5EEAD4), Color(0xFF0D9488))),
                        topLeft = Offset(c.x - r, c.y + r * 0.26f),
                        size = Size(r * 2f, r * 0.78f)
                    )
                    drawHeartShape(Offset(c.x - r * 0.18f, c.y - r * 0.10f), r * 0.28f, Color(0xFFE63973), Color.White, r * 0.04f)
                    drawHeartShape(Offset(c.x + r * 0.18f, c.y - r * 0.10f), r * 0.28f, Color(0xFFFFB703), Color.White, r * 0.04f)
                }
                "biome_seasonal_halloween" -> {
                    drawCircle(Color(0xFFFFE599), r * 0.26f, Offset(c.x + r * 0.36f, c.y - r * 0.36f))
                    drawOval(Color(0xFFFF7A00), Offset(c.x - r * 0.46f, c.y - r * 0.06f), Size(r * 0.92f, r * 0.68f))
                    drawCircle(Color(0xFFFFF3B0), r * 0.09f, Offset(c.x - r * 0.16f, c.y + r * 0.18f))
                    drawCircle(Color(0xFFFFF3B0), r * 0.09f, Offset(c.x + r * 0.16f, c.y + r * 0.18f))
                    drawRect(Color(0xFF15803D), Offset(c.x - r * 0.08f, c.y - r * 0.22f), Size(r * 0.16f, r * 0.18f))
                }
                "biome_seasonal_christmas" -> {
                    // Snowy evergreen tree & snowflakes
                    val tree = Path().apply {
                        moveTo(c.x, c.y - r * 0.56f)
                        lineTo(c.x - r * 0.48f, c.y + r * 0.42f)
                        lineTo(c.x + r * 0.48f, c.y + r * 0.42f)
                        close()
                    }
                    drawPath(tree, Color(0xFF15803D))
                    drawCircle(Color(0xFFFFD166), r * 0.12f, Offset(c.x, c.y - r * 0.56f))
                    drawCircle(Color(0xFFEF4444), r * 0.08f, Offset(c.x - r * 0.14f, c.y + r * 0.04f))
                    drawCircle(Color(0xFFFFCA3A), r * 0.08f, Offset(c.x + r * 0.16f, c.y + r * 0.18f))
                    listOf(Offset(-0.52f, -0.36f), Offset(0.48f, -0.28f), Offset(-0.44f, 0.22f)).forEach { pt ->
                        drawCircle(Color.White, r * 0.07f, Offset(c.x + pt.x * r, c.y + pt.y * r))
                    }
                }
                else -> if (!drawGlobalSeasonalBiomeSwatch(biome.id, c, r, Color(biome.topBgHex))) {
                    // Classic Sunny Lily Pond: warm sunbeam, rolling green hills, bright water & lotus lily pad
                    drawCircle(Color(0xFFFFE57F), r * 0.28f, Offset(c.x + r * 0.42f, c.y - r * 0.40f))
                    drawOval(Color(0xFF81D8A5), Offset(c.x - r * 1.0f, c.y + r * 0.02f), Size(r * 1.5f, r * 0.75f))
                    drawRect(
                        brush = Brush.verticalGradient(listOf(Color(0xFF67D5C4), Color(0xFF2FA8CC))),
                        topLeft = Offset(c.x - r, c.y + r * 0.24f),
                        size = Size(r * 2f, r * 0.80f)
                    )
                    // Lily pad + tiny pink lotus flower
                    drawOval(Color(0xFF169859), Offset(c.x - r * 0.56f, c.y + r * 0.34f), Size(r * 1.05f, r * 0.38f))
                    drawCircle(Color(0xFFFF85A2), r * 0.13f, Offset(c.x - r * 0.12f, c.y + r * 0.40f))
                    drawCircle(Color(0xFFFFE57F), r * 0.06f, Offset(c.x - r * 0.12f, c.y + r * 0.40f))
                }
            }
        }

        // Crisp double accent medallion border
        drawCircle(Color.White.copy(alpha = 0.80f), r - 1.5.dp.toPx(), c, style = Stroke(1.4.dp.toPx()))
        drawCircle(Color(biome.accentHex), r, c, style = Stroke(2.2.dp.toPx()))
    }
}

