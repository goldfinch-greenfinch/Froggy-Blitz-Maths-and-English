package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.gamification.CritterMotion
import com.example.domain.gamification.PondBiome
import com.example.domain.gamification.PondCritter
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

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
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(7200, easing = LinearEasing), RepeatMode.Restart),
        label = "biome_phase"
    )
    val glowPulse by transition.animateFloat(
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

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(topColor, midColor, bottomColor)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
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
                    listOf(0.06f, 0.12f, 0.89f, 0.94f).forEachIndexed { idx, nx ->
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
                else -> {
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

/**
 * Renders up to 3 equipped tiny animated Pond Critter Pets swimming, hovering, or perching
 * right around the player's frog avatar on the Home screen!
 */
@Composable
fun PondCritterCompanionsCanvas(
    equippedCritters: List<PondCritter>,
    modifier: Modifier = Modifier
) {
    if (equippedCritters.isEmpty()) return

    val transition = rememberInfiniteTransition(label = "pond_critters")
    val t by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
        label = "critter_orbit"
    )
    val wingFlutter by transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(220, easing = LinearEasing), RepeatMode.Reverse),
        label = "wing_flutter"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        equippedCritters.take(3).forEachIndexed { index, critter ->
            val slot = when (index) {
                0 -> Offset(w * 0.14f, h * 0.28f)
                1 -> Offset(w * 0.86f, h * 0.26f)
                else -> Offset(w * 0.84f, h * 0.78f)
            }
            val pos = when (critter.motion) {
                CritterMotion.HOVER -> Offset(
                    x = slot.x + cos(t + index * 2f) * 14.dp.toPx(),
                    y = slot.y + sin(t * 2f + index) * 8.dp.toPx()
                )
                CritterMotion.SWIM -> Offset(
                    x = (if (index == 0) w * 0.16f else w * 0.82f) + sin(t + index) * 16.dp.toPx(),
                    y = h * 0.82f + cos(t * 2f + index) * 5.dp.toPx()
                )
                CritterMotion.PERCH -> Offset(
                    x = if (index == 0) w * 0.14f else w * 0.86f,
                    y = h * 0.78f + sin(t + index) * 2.5.dp.toPx()
                )
            }
            drawCritterSprite(
                critter = critter,
                center = pos,
                scalePx = 15.dp.toPx(),
                phase = t + index * 1.3f,
                wingFlutter = wingFlutter
            )
        }
    }
}

/**
 * Renders EVERY unlocked Pond Critter Pet together across the pond stage (used in Dev QA
 * to inspect all 16 animated critters simultaneously across sky, lily banks, and water).
 */
@Composable
fun PondAllCrittersCanvas(
    critters: List<PondCritter>,
    modifier: Modifier = Modifier
) {
    if (critters.isEmpty()) return

    val transition = rememberInfiniteTransition(label = "pond_all_critters")
    val t by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(4600, easing = LinearEasing), RepeatMode.Restart),
        label = "all_critter_orbit"
    )
    val wingFlutter by transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(220, easing = LinearEasing), RepeatMode.Reverse),
        label = "all_wing_flutter"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val hoverers = critters.filter { it.motion == CritterMotion.HOVER }
        val perchers = critters.filter { it.motion == CritterMotion.PERCH }
        val swimmers = critters.filter { it.motion == CritterMotion.SWIM }
        val spriteScale = 12.dp.toPx()

        // Upper sky canopy arc for hovering/flying pets
        val hoverAnchors = listOf(
            Offset(0.11f, 0.24f),
            Offset(0.24f, 0.14f),
            Offset(0.40f, 0.11f),
            Offset(0.60f, 0.11f),
            Offset(0.76f, 0.14f),
            Offset(0.89f, 0.24f),
            Offset(0.14f, 0.44f),
            Offset(0.86f, 0.44f)
        )
        hoverers.forEachIndexed { idx, critter ->
            val anchor = hoverAnchors[idx % hoverAnchors.size]
            val pos = Offset(
                x = w * anchor.x + cos(t + idx * 1.1f) * 8.dp.toPx(),
                y = h * anchor.y + sin(t * 2f + idx * 0.9f) * 5.dp.toPx()
            )
            drawCritterSprite(
                critter = critter,
                center = pos,
                scalePx = spriteScale,
                phase = t + idx * 0.85f,
                wingFlutter = wingFlutter
            )
        }

        // Mid-lower lily-pad banks for perching pets
        val perchAnchors = listOf(
            Offset(0.11f, 0.65f),
            Offset(0.89f, 0.63f),
            Offset(0.26f, 0.70f),
            Offset(0.74f, 0.70f)
        )
        perchers.forEachIndexed { idx, critter ->
            val anchor = perchAnchors[idx % perchAnchors.size]
            val pos = Offset(
                x = w * anchor.x,
                y = h * anchor.y + sin(t + idx * 1.4f) * 2.dp.toPx()
            )
            drawCritterSprite(
                critter = critter,
                center = pos,
                scalePx = spriteScale,
                phase = t + idx * 1.1f,
                wingFlutter = wingFlutter
            )
        }

        // Lower pond ripples for swimming pets
        val swimAnchors = listOf(
            Offset(0.10f, 0.86f),
            Offset(0.26f, 0.90f),
            Offset(0.42f, 0.88f),
            Offset(0.58f, 0.88f),
            Offset(0.74f, 0.90f),
            Offset(0.90f, 0.86f)
        )
        swimmers.forEachIndexed { idx, critter ->
            val anchor = swimAnchors[idx % swimAnchors.size]
            val pos = Offset(
                x = w * anchor.x + sin(t + idx * 1.2f) * 9.dp.toPx(),
                y = h * anchor.y + cos(t * 2f + idx * 0.8f) * 3.5.dp.toPx()
            )
            drawCritterSprite(
                critter = critter,
                center = pos,
                scalePx = spriteScale,
                phase = t + idx * 0.95f,
                wingFlutter = wingFlutter
            )
        }
    }
}

@Composable
fun PondCritterPreviewIcon(
    critter: PondCritter,
    size: Dp = 46.dp,
    modifier: Modifier = Modifier
) {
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
                else -> {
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

