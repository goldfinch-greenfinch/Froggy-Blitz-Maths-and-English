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
                    // Classic Sunny Lily Pond: warm sunbeam glow + gentle pond ripples
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x44FFE57F).copy(alpha = 0.50f * alphaScale), Color.Transparent),
                            center = Offset(w * 0.18f, h * 0.08f),
                            radius = 120.dp.toPx()
                        ),
                        radius = 120.dp.toPx(),
                        center = Offset(w * 0.18f, h * 0.08f)
                    )
                    val rippleScale = 0.85f + 0.15f * glowPulse
                    drawOval(
                        color = accentColor.copy(alpha = 0.09f * alphaScale),
                        topLeft = Offset(w * 0.18f, h * 0.80f),
                        size = Size(w * 0.64f * rippleScale, h * 0.12f),
                        style = Stroke(2.dp.toPx())
                    )
                }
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
            val pos = when (critter.id) {
                "critter_glowing_firefly", "critter_golden_dragonfly" -> Offset(
                    x = slot.x + cos(t + index * 2f) * 14.dp.toPx(),
                    y = slot.y + sin(t * 2f + index) * 8.dp.toPx()
                )
                "critter_koi_minnow", "critter_axolotl" -> Offset(
                    x = (if (index == 0) w * 0.16f else w * 0.82f) + sin(t + index) * 16.dp.toPx(),
                    y = h * 0.82f + cos(t * 2f + index) * 5.dp.toPx()
                )
                else -> Offset(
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

private fun DrawScope.drawCritterSprite(
    critter: PondCritter,
    center: Offset,
    scalePx: Float,
    phase: Float,
    wingFlutter: Float
) {
    val primary = Color(critter.primaryHex)
    val secondary = Color(critter.secondaryHex)
    val accent = Color(critter.accentHex)
    val s = scalePx

    when (critter.id) {
        "critter_glowing_firefly" -> {
            // Layered radial lantern glow around abdomen
            val glowA = 0.50f + 0.35f * sin(phase * 2f)
            val tailCenter = Offset(center.x - s * 0.44f, center.y + s * 0.12f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = glowA), primary.copy(alpha = glowA * 0.45f), Color.Transparent),
                    center = tailCenter,
                    radius = s * 1.45f
                ),
                radius = s * 1.45f,
                center = tailCenter
            )
            // Paired translucent veined wings fluttering
            rotate(degrees = -14f + wingFlutter * 22f, pivot = Offset(center.x + s * 0.05f, center.y - s * 0.18f)) {
                drawOval(Color.White.copy(alpha = 0.72f), Offset(center.x - s * 0.46f, center.y - s * 0.92f), Size(s * 0.84f, s * 0.44f))
                drawOval(Color(0xFFCBD5E1).copy(alpha = 0.65f), Offset(center.x - s * 0.46f, center.y - s * 0.92f), Size(s * 0.84f, s * 0.44f), style = Stroke(s * 0.05f))
                drawLine(Color(0xFF94A3B8).copy(alpha = 0.45f), Offset(center.x + s * 0.02f, center.y - s * 0.56f), Offset(center.x - s * 0.28f, center.y - s * 0.78f), s * 0.04f)
            }
            rotate(degrees = 8f - wingFlutter * 16f, pivot = Offset(center.x + s * 0.12f, center.y - s * 0.16f)) {
                drawOval(Color(0xFFE0F2FE).copy(alpha = 0.58f), Offset(center.x - s * 0.18f, center.y - s * 0.84f), Size(s * 0.70f, s * 0.36f))
            }
            // Segmented thorax & dark wing covers + glowing lantern bulb
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White, primary, Color(0xFFF59E0B)),
                    center = tailCenter,
                    radius = s * 0.58f
                ),
                topLeft = Offset(center.x - s * 0.82f, center.y - s * 0.20f),
                size = Size(s * 0.76f, s * 0.58f)
            )
            drawOval(secondary, Offset(center.x - s * 0.24f, center.y - s * 0.34f), Size(s * 0.80f, s * 0.58f))
            // Warm bronze pronotum collar + cute head & delicate antennae
            drawCircle(Color(0xFF283326), s * 0.28f, Offset(center.x + s * 0.50f, center.y - s * 0.08f))
            drawCircle(Color.White, s * 0.09f, Offset(center.x + s * 0.58f, center.y - s * 0.14f))
            drawCircle(Color(0xFF0F172A), s * 0.045f, Offset(center.x + s * 0.60f, center.y - s * 0.14f))
            drawLine(secondary, Offset(center.x + s * 0.66f, center.y - s * 0.22f), Offset(center.x + s * 0.90f, center.y - s * 0.44f), s * 0.055f, StrokeCap.Round)
            drawLine(secondary, Offset(center.x + s * 0.72f, center.y - s * 0.12f), Offset(center.x + s * 0.96f, center.y - s * 0.26f), s * 0.055f, StrokeCap.Round)
        }
        "critter_golden_dragonfly" -> {
            // Iridescent double-pair veined dragonfly wings
            val flap = wingFlutter * 15f
            rotate(degrees = -12f + flap, pivot = Offset(center.x + s * 0.12f, center.y - s * 0.08f)) {
                drawOval(
                    brush = Brush.horizontalGradient(listOf(secondary.copy(alpha = 0.35f), accent.copy(alpha = 0.80f), Color.White.copy(alpha = 0.75f))),
                    topLeft = Offset(center.x - s * 0.92f, center.y - s * 0.72f),
                    size = Size(s * 1.12f, s * 0.36f)
                )
                drawOval(Color.White.copy(alpha = 0.72f), Offset(center.x - s * 0.92f, center.y - s * 0.72f), Size(s * 1.12f, s * 0.36f), style = Stroke(s * 0.045f))
                drawOval(
                    brush = Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.75f), accent.copy(alpha = 0.80f), secondary.copy(alpha = 0.35f))),
                    topLeft = Offset(center.x + s * 0.06f, center.y - s * 0.72f),
                    size = Size(s * 1.04f, s * 0.34f)
                )
            }
            rotate(degrees = 10f - flap * 0.8f, pivot = Offset(center.x + s * 0.10f, center.y - s * 0.04f)) {
                drawOval(secondary.copy(alpha = 0.56f), Offset(center.x - s * 0.78f, center.y - s * 0.32f), Size(s * 0.96f, s * 0.28f))
                drawOval(secondary.copy(alpha = 0.56f), Offset(center.x + s * 0.04f, center.y - s * 0.32f), Size(s * 0.90f, s * 0.26f))
            }
            // Segmented slender golden-amber abdomen tail
            for (seg in 0..4) {
                val sx = center.x - s * (0.20f + seg * 0.18f)
                val sy = center.y + s * (0.04f + seg * 0.07f)
                drawOval(
                    color = if (seg % 2 == 0) primary else Color(0xFFD97706),
                    topLeft = Offset(sx - s * 0.12f, sy - s * 0.09f),
                    size = Size(s * 0.24f, s * 0.18f)
                )
            }
            // Metallic thorax + large iridescent compound eyes
            drawOval(
                brush = Brush.verticalGradient(listOf(Color(0xFFFFF3B0), primary, Color(0xFFB45309))),
                topLeft = Offset(center.x - s * 0.10f, center.y - s * 0.24f),
                size = Size(s * 0.56f, s * 0.44f)
            )
            drawCircle(Color(0xFF0096C7), s * 0.22f, Offset(center.x + s * 0.54f, center.y - s * 0.12f))
            drawCircle(Color(0xFF023E8A), s * 0.12f, Offset(center.x + s * 0.58f, center.y - s * 0.14f))
            drawCircle(Color.White, s * 0.06f, Offset(center.x + s * 0.50f, center.y - s * 0.20f))
        }
        "critter_snapping_beetle" -> {
            // Tiny jointed bronze legs peeking below
            for (lx in listOf(-0.44f, 0.02f, 0.42f)) {
                drawLine(Color(0xFF064E3B), Offset(center.x + lx * s, center.y + s * 0.30f), Offset(center.x + (lx - 0.14f) * s, center.y + s * 0.62f), s * 0.08f, StrokeCap.Round)
            }
            // Shadow base + metallic emerald-to-sapphire iridescent carapace
            drawOval(secondary, Offset(center.x - s * 0.84f, center.y - s * 0.44f), Size(s * 1.60f, s * 0.98f))
            drawOval(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF6EE7B7), primary, accent, secondary),
                    start = Offset(center.x - s * 0.7f, center.y - s * 0.45f),
                    end = Offset(center.x + s * 0.6f, center.y + s * 0.5f)
                ),
                topLeft = Offset(center.x - s * 0.74f, center.y - s * 0.42f),
                size = Size(s * 1.32f, s * 0.86f)
            )
            // Wing seam + golden-cyan specular sheen
            drawLine(Color(0xFF042F2E).copy(alpha = 0.7f), Offset(center.x - s * 0.70f, center.y + s * 0.02f), Offset(center.x + s * 0.48f, center.y + s * 0.02f), s * 0.06f, StrokeCap.Round)
            drawOval(Color.White.copy(alpha = 0.42f), Offset(center.x - s * 0.52f, center.y - s * 0.32f), Size(s * 0.72f, s * 0.20f))
            // Pronotum head shield, cute pincers & bright eye
            drawCircle(Color(0xFF065F46), s * 0.30f, Offset(center.x + s * 0.58f, center.y - s * 0.02f))
            drawCircle(Color.White, s * 0.10f, Offset(center.x + s * 0.64f, center.y - s * 0.12f))
            drawCircle(Color(0xFF0F172A), s * 0.05f, Offset(center.x + s * 0.66f, center.y - s * 0.12f))
            drawLine(Color(0xFFFFE57F), Offset(center.x + s * 0.80f, center.y - s * 0.10f), Offset(center.x + s * 1.00f, center.y - s * 0.24f), s * 0.06f, StrokeCap.Round)
            drawLine(Color(0xFFFFE57F), Offset(center.x + s * 0.80f, center.y + s * 0.08f), Offset(center.x + s * 1.00f, center.y + s * 0.20f), s * 0.06f, StrokeCap.Round)
        }
        "critter_pond_turtle" -> {
            // Stubby webbed legs & tiny tail
            drawOval(Color(0xFF40916C), Offset(center.x - s * 0.60f, center.y + s * 0.26f), Size(s * 0.38f, s * 0.34f))
            drawOval(Color(0xFF40916C), Offset(center.x + s * 0.22f, center.y + s * 0.26f), Size(s * 0.38f, s * 0.34f))
            // Golden plastron underbelly
            drawOval(secondary, Offset(center.x - s * 0.78f, center.y + s * 0.16f), Size(s * 1.48f, s * 0.34f))
            // Sculpted 3D domed carapace shell with painted coral scutes
            drawArc(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF52B788), primary, Color(0xFF1B4332)),
                    center = Offset(center.x - s * 0.18f, center.y - s * 0.28f),
                    radius = s * 0.95f
                ),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(center.x - s * 0.78f, center.y - s * 0.58f),
                size = Size(s * 1.44f, s * 1.44f)
            )
            // Scute hexagons / painted patches
            drawOval(accent.copy(alpha = 0.85f), Offset(center.x - s * 0.42f, center.y - s * 0.34f), Size(s * 0.34f, s * 0.26f))
            drawOval(secondary.copy(alpha = 0.88f), Offset(center.x - s * 0.02f, center.y - s * 0.38f), Size(s * 0.36f, s * 0.28f))
            drawOval(accent.copy(alpha = 0.80f), Offset(center.x + s * 0.26f, center.y - s * 0.16f), Size(s * 0.24f, s * 0.20f))
            // Warm rim lip
            drawRoundRect(secondary, Offset(center.x - s * 0.82f, center.y + s * 0.10f), Size(s * 1.54f, s * 0.14f), CornerRadius(s * 0.07f))
            // Smiling head with red painted cheek stripe
            drawCircle(Color(0xFF52B788), s * 0.34f, Offset(center.x + s * 0.80f, center.y + s * 0.02f))
            drawOval(accent, Offset(center.x + s * 0.64f, center.y + s * 0.04f), Size(s * 0.22f, s * 0.10f))
            drawCircle(Color.White, s * 0.11f, Offset(center.x + s * 0.88f, center.y - s * 0.08f))
            drawCircle(Color(0xFF0F172A), s * 0.055f, Offset(center.x + s * 0.90f, center.y - s * 0.08f))
        }
        "critter_koi_minnow" -> {
            // Flowing forked translucent veil tail + pectoral fins
            val tailSwish = sin(phase * 3f) * s * 0.22f
            val tail = Path().apply {
                moveTo(center.x - s * 0.42f, center.y)
                quadraticTo(center.x - s * 0.78f, center.y - s * 0.56f + tailSwish, center.x - s * 1.12f, center.y - s * 0.44f + tailSwish)
                quadraticTo(center.x - s * 0.82f, center.y + tailSwish * 0.6f, center.x - s * 1.12f, center.y + s * 0.44f + tailSwish)
                quadraticTo(center.x - s * 0.78f, center.y + s * 0.56f + tailSwish, center.x - s * 0.42f, center.y)
                close()
            }
            drawPath(
                path = tail,
                brush = Brush.horizontalGradient(listOf(primary.copy(alpha = 0.72f), secondary.copy(alpha = 0.92f)))
            )
            // Flowing dorsal & ventral fins
            drawOval(primary.copy(alpha = 0.75f), Offset(center.x - s * 0.26f, center.y - s * 0.58f), Size(s * 0.52f, s * 0.26f))
            drawOval(secondary.copy(alpha = 0.80f), Offset(center.x - s * 0.10f, center.y + s * 0.28f), Size(s * 0.44f, s * 0.24f))
            // Sleek pearlescent koi body
            drawOval(
                brush = Brush.verticalGradient(listOf(Color.White, secondary, Color(0xFFE2E8F0))),
                topLeft = Offset(center.x - s * 0.62f, center.y - s * 0.40f),
                size = Size(s * 1.46f, s * 0.80f)
            )
            // Classic Kohaku/Sanke vermilion & sumi ink calico patches
            drawOval(primary, Offset(center.x - s * 0.06f, center.y - s * 0.34f), Size(s * 0.54f, s * 0.42f))
            drawOval(primary, Offset(center.x - s * 0.46f, center.y - s * 0.10f), Size(s * 0.38f, s * 0.34f))
            drawCircle(accent, s * 0.13f, Offset(center.x - s * 0.18f, center.y + s * 0.14f))
            // Eye + tiny koi whisker barbels
            drawCircle(Color(0xFF0F172A), s * 0.10f, Offset(center.x + s * 0.58f, center.y - s * 0.08f))
            drawCircle(Color.White, s * 0.038f, Offset(center.x + s * 0.55f, center.y - s * 0.11f))
            drawLine(primary, Offset(center.x + s * 0.80f, center.y + s * 0.08f), Offset(center.x + s * 0.96f, center.y + s * 0.20f), s * 0.05f, StrokeCap.Round)
        }
        else -> {
            // Rosy Axolotl with translucent finned tail, feathery triple gill fronds & sweet smile!
            val tailSwish = sin(phase * 2.5f) * s * 0.18f
            val tailFin = Path().apply {
                moveTo(center.x - s * 0.36f, center.y - s * 0.18f)
                quadraticTo(center.x - s * 0.82f, center.y - s * 0.46f + tailSwish, center.x - s * 1.15f, center.y + tailSwish)
                quadraticTo(center.x - s * 0.82f, center.y + s * 0.44f + tailSwish, center.x - s * 0.36f, center.y + s * 0.20f)
                close()
            }
            drawPath(tailFin, accent.copy(alpha = 0.85f))
            drawLine(primary, Offset(center.x - s * 0.40f, center.y + s * 0.02f), Offset(center.x - s * 1.06f, center.y + tailSwish), s * 0.24f, StrokeCap.Round)
            // Soft rosy body & rounded head
            drawOval(
                brush = Brush.verticalGradient(listOf(accent, primary, Color(0xFFFF8FAB))),
                topLeft = Offset(center.x - s * 0.56f, center.y - s * 0.38f),
                size = Size(s * 1.34f, s * 0.78f)
            )
            // Little stubby pink feet
            drawCircle(primary, s * 0.14f, Offset(center.x - s * 0.26f, center.y + s * 0.38f))
            drawCircle(primary, s * 0.14f, Offset(center.x + s * 0.28f, center.y + s * 0.38f))
            // Adorable triple feathery gill stalks with fluffy tips
            listOf(-0.34f, -0.10f, 0.14f).forEachIndexed { i, dy ->
                val start = Offset(center.x + s * 0.20f, center.y + dy * s)
                val end = Offset(center.x - s * (0.04f + i * 0.04f), center.y + (dy - 0.36f) * s)
                drawLine(secondary, start, end, s * 0.11f, StrokeCap.Round)
                drawCircle(Color(0xFFFF85A2), s * 0.08f, end)
            }
            // Glossy bead eyes, rosy cheek & smile
            drawCircle(Color(0xFF1F2937), s * 0.10f, Offset(center.x + s * 0.54f, center.y - s * 0.08f))
            drawCircle(Color.White, s * 0.036f, Offset(center.x + s * 0.51f, center.y - s * 0.11f))
            drawCircle(secondary.copy(alpha = 0.45f), s * 0.11f, Offset(center.x + s * 0.44f, center.y + s * 0.14f))
        }
    }
}
