package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Renders animated full-screen backdrop ambiance for the 12 global seasonal biomes.
 * Returns true if [biomeId] was rendered.
 */
internal fun DrawScope.drawGlobalSeasonalBiomeBackdrop(
    biomeId: String,
    phase: Float,
    glowPulse: Float,
    alphaScale: Float,
    topColor: Color
): Boolean {
    val w = size.width
    val h = size.height
    when (biomeId) {
        "biome_seasonal_new_year" -> {
            // Sparkling midnight fireworks bursts + falling gold & indigo confetti
            val burstCenters = listOf(
                Triple(Offset(w * 0.22f, h * 0.16f), Color(0xFFFFD54F), 0.0f),
                Triple(Offset(w * 0.78f, h * 0.14f), Color(0xFF60A5FA), 0.35f),
                Triple(Offset(w * 0.50f, h * 0.24f), Color(0xFFF472B6), 0.68f)
            )
            burstCenters.forEach { (center, color, offset) ->
                val t = (phase + offset) % 1f
                val r = (18f + t * 44f).dp.toPx()
                val burstAlpha = sin(t * PI).toFloat() * 0.78f * alphaScale
                for (ray in 0 until 10) {
                    val ang = ray * (2.0 * PI / 10.0)
                    drawLine(
                        color = color.copy(alpha = burstAlpha),
                        start = Offset(center.x + cos(ang).toFloat() * r * 0.35f, center.y + sin(ang).toFloat() * r * 0.35f),
                        end = Offset(center.x + cos(ang).toFloat() * r, center.y + sin(ang).toFloat() * r),
                        strokeWidth = 2.2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawCircle(Color.White.copy(alpha = burstAlpha), 2.dp.toPx(), Offset(center.x + cos(ang).toFloat() * r, center.y + sin(ang).toFloat() * r))
                }
            }
            val confettiColors = listOf(Color(0xFFFFD54F), Color(0xFF818CF8), Color(0xFFF472B6), Color(0xFF34D399))
            for (i in 0 until 12) {
                val t = (phase + i * 0.085f) % 1f
                val x = w * ((0.06f + i * 0.09f) % 0.92f) + sin(phase * 2f * PI + i).toFloat() * 10.dp.toPx()
                val y = h * (t * 0.92f)
                val a = sin(t * PI).toFloat() * 0.68f * alphaScale
                rotate(degrees = t * 300f + i * 35f, pivot = Offset(x, y)) {
                    drawRect(confettiColors[i % confettiColors.size].copy(alpha = a), Offset(x - 3.dp.toPx(), y - 5.dp.toPx()), Size(6.dp.toPx(), 10.dp.toPx()))
                }
            }
            return true
        }

        "biome_seasonal_chinese_new_year" -> {
            // Glowing hanging red silk lanterns across top + rising golden coin sparkles
            drawLine(
                color = Color(0xFFFFB703).copy(alpha = 0.42f * alphaScale),
                start = Offset(0f, h * 0.06f),
                end = Offset(w, h * 0.06f),
                strokeWidth = 2.dp.toPx()
            )
            listOf(0.14f, 0.38f, 0.62f, 0.86f).forEachIndexed { idx, lx ->
                val sway = sin(phase * 2f * PI + idx * 1.1).toFloat() * 4.dp.toPx()
                val cx = w * lx + sway
                val cy = h * (0.11f + (idx % 2) * 0.03f)
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color(0x55FFB703).copy(alpha = 0.60f * glowPulse * alphaScale), Color.Transparent), Offset(cx, cy), 34.dp.toPx()),
                    radius = 34.dp.toPx(),
                    center = Offset(cx, cy)
                )
                drawOval(Color(0xFFDC2626).copy(alpha = 0.78f * alphaScale), Offset(cx - 12.dp.toPx(), cy - 15.dp.toPx()), Size(24.dp.toPx(), 30.dp.toPx()))
                drawOval(Color(0xFFFFCA3A).copy(alpha = 0.65f * alphaScale), Offset(cx - 12.dp.toPx(), cy - 15.dp.toPx()), Size(24.dp.toPx(), 30.dp.toPx()), style = Stroke(1.6.dp.toPx()))
                drawLine(Color(0xFFFFD166).copy(alpha = 0.75f * alphaScale), Offset(cx, cy + 15.dp.toPx()), Offset(cx, cy + 25.dp.toPx()), 2.dp.toPx(), StrokeCap.Round)
            }
            for (i in 0 until 10) {
                val t = (phase + i * 0.11f) % 1f
                val gx = w * (0.08f + ((i * 0.19f) % 0.84f)) + sin(phase * 2f * PI + i).toFloat() * 10.dp.toPx()
                val gy = h * (0.88f - t * 0.74f)
                val a = sin(t * PI).toFloat() * 0.65f * alphaScale
                drawMiniStar(gx, gy, (4f + (i % 3) * 1.5f).dp.toPx(), Color(0xFFFFD166).copy(alpha = a))
            }
            return true
        }

        "biome_seasonal_ramadan" -> {
            // Luminous golden crescent moon + twinkling stars + hanging ornate Fanoos lantern glows
            val moonCenter = Offset(w * 0.80f, h * 0.13f)
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0x66FBBF24).copy(alpha = 0.65f * alphaScale), Color.Transparent), moonCenter, 72.dp.toPx()),
                radius = 72.dp.toPx(),
                center = moonCenter
            )
            drawCircle(Color(0xFFFDE68A).copy(alpha = 0.90f * alphaScale), 22.dp.toPx(), moonCenter)
            drawCircle(topColor, 18.dp.toPx(), Offset(moonCenter.x - 8.dp.toPx(), moonCenter.y - 4.dp.toPx()))

            // Hanging lanterns along left/right upper corners
            listOf(0.12f, 0.24f, 0.88f).forEachIndexed { idx, nx ->
                val cx = w * nx
                val cy = h * (0.14f + (idx % 2) * 0.05f)
                drawLine(Color(0xFFF59E0B).copy(alpha = 0.45f * alphaScale), Offset(cx, 0f), Offset(cx, cy - 12.dp.toPx()), 1.5.dp.toPx())
                drawCircle(Color(0x55FBBF24).copy(alpha = 0.50f * glowPulse * alphaScale), 22.dp.toPx(), Offset(cx, cy))
                drawRoundRect(Color(0xFFF59E0B).copy(alpha = 0.62f * alphaScale), Offset(cx - 7.dp.toPx(), cy - 10.dp.toPx()), Size(14.dp.toPx(), 20.dp.toPx()), CornerRadius(5.dp.toPx()))
                drawCircle(Color(0xFFFFFBEB).copy(alpha = 0.78f * glowPulse * alphaScale), 4.dp.toPx(), Offset(cx, cy))
            }
            // Gentle twinkling desert-night stars
            for (i in 0 until 12) {
                val sx = w * (0.07f + ((i * 0.17f) % 0.86f))
                val sy = h * (0.10f + ((i * 0.13f) % 0.65f))
                val twinkle = (0.35f + 0.65f * ((sin(phase * 2f * PI + i * 1.4f).toFloat() + 1f) * 0.5f)) * alphaScale
                drawMiniStar(sx, sy, (3.2f + (i % 3) * 1.4f).dp.toPx(), Color(0xFFFEF08A).copy(alpha = twinkle * 0.80f))
            }
            return true
        }

        "biome_seasonal_st_patricks" -> {
            // Soft arching rainbow across upper sky + drifting lucky clovers & golden glints
            val rainbowColors = listOf(
                Color(0xFFEF4444), Color(0xFFF97316), Color(0xFFEAB308),
                Color(0xFF22C55E), Color(0xFF3B82F6), Color(0xFF8B5CF6)
            )
            rainbowColors.forEachIndexed { idx, col ->
                val inset = idx * 8.dp.toPx()
                drawArc(
                    color = col.copy(alpha = 0.22f * alphaScale),
                    startAngle = 190f,
                    sweepAngle = 160f,
                    useCenter = false,
                    topLeft = Offset(-w * 0.08f + inset, h * 0.04f + inset),
                    size = Size(w * 1.16f - inset * 2f, h * 0.42f - inset * 2f),
                    style = Stroke(7.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            for (i in 0 until 10) {
                val t = (phase + i * 0.11f) % 1f
                val x = w * ((0.08f + i * 0.13f + t * 0.12f) % 0.92f)
                val y = h * (t * 0.90f)
                val a = sin(t * PI).toFloat() * 0.55f * alphaScale
                if (i % 3 == 0) {
                    drawCircle(Color(0xFFF59E0B).copy(alpha = a), 4.5.dp.toPx(), Offset(x, y))
                    drawCircle(Color(0xFFFFF3B0).copy(alpha = a), 2.dp.toPx(), Offset(x - 1.dp.toPx(), y - 1.dp.toPx()))
                } else {
                    drawShamrockLeaf(Offset(x, y), 6.5.dp.toPx(), Color(0xFF16A34A).copy(alpha = a))
                }
            }
            return true
        }

        "biome_seasonal_holi" -> {
            // Soft blooming clouds of festive Holi colour powder + dancing colour flecks
            val holiClouds = listOf(
                Triple(Offset(w * 0.16f, h * 0.15f), Color(0xFFEC4899), 110.dp.toPx()),
                Triple(Offset(w * 0.84f, h * 0.18f), Color(0xFF06B6D4), 105.dp.toPx()),
                Triple(Offset(w * 0.20f, h * 0.80f), Color(0xFFFACC15), 115.dp.toPx()),
                Triple(Offset(w * 0.82f, h * 0.78f), Color(0xFFA855F7), 110.dp.toPx())
            )
            holiClouds.forEach { (center, color, rad) ->
                drawCircle(
                    brush = Brush.radialGradient(listOf(color.copy(alpha = 0.28f * glowPulse * alphaScale), Color.Transparent), center, rad),
                    radius = rad,
                    center = center
                )
            }
            val dots = listOf(Color(0xFFEC4899), Color(0xFF06B6D4), Color(0xFFEAB308), Color(0xFF22C55E), Color(0xFFA855F7), Color(0xFFF97316))
            for (i in 0 until 14) {
                val t = (phase + i * 0.075f) % 1f
                val x = w * (0.06f + ((i * 0.15f) % 0.88f)) + sin(phase * 2f * PI + i).toFloat() * 14.dp.toPx()
                val y = h * (0.92f - t * 0.82f)
                val a = sin(t * PI).toFloat() * 0.62f * alphaScale
                drawCircle(dots[i % dots.size].copy(alpha = a), (4f + (i % 3) * 2.2f).dp.toPx(), Offset(x, y))
            }
            return true
        }

        "biome_seasonal_summer_solstice" -> {
            // Radiant rotating Midsummer sunbeams + floating golden pollen & turquoise ripples
            val sunCenter = Offset(w * 0.50f, h * 0.13f)
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0x77FFD166).copy(alpha = 0.75f * alphaScale), Color.Transparent), sunCenter, 160.dp.toPx()),
                radius = 160.dp.toPx(),
                center = sunCenter
            )
            for (r in 0 until 12) {
                val ang = (r * 30.0 + phase * 30.0) * PI / 180.0
                drawLine(
                    color = Color(0xFFFFB703).copy(alpha = 0.22f * alphaScale),
                    start = Offset(sunCenter.x + cos(ang).toFloat() * 26.dp.toPx(), sunCenter.y + sin(ang).toFloat() * 26.dp.toPx()),
                    end = Offset(sunCenter.x + cos(ang).toFloat() * 110.dp.toPx(), sunCenter.y + sin(ang).toFloat() * 110.dp.toPx()),
                    strokeWidth = 6.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
            for (i in 0 until 10) {
                val t = (phase + i * 0.10f) % 1f
                val x = w * (0.08f + ((i * 0.19f) % 0.84f)) + sin(phase * 2f * PI + i).toFloat() * 10.dp.toPx()
                val y = h * (0.88f - t * 0.74f)
                val a = sin(t * PI).toFloat() * 0.62f * alphaScale
                drawMiniStar(x, y, (4.2f + (i % 2) * 1.8f).dp.toPx(), Color(0xFFFFB703).copy(alpha = a))
            }
            return true
        }

        "biome_seasonal_summer_carnival" -> {
            // Bright coastal sun + gentle ocean wave ribbons + floating shimmering bubbles
            val sun = Offset(w * 0.84f, h * 0.11f)
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0x66FFE066).copy(alpha = 0.65f * alphaScale), Color.Transparent), sun, 110.dp.toPx()),
                radius = 110.dp.toPx(),
                center = sun
            )
            // Soft ocean waves near lower third
            for (waveIdx in 0..1) {
                val wy = h * (0.76f + waveIdx * 0.08f)
                val waveShift = sin(phase * 2f * PI + waveIdx).toFloat() * 14.dp.toPx()
                drawOval(
                    color = Color(0xFF0EA5E9).copy(alpha = 0.12f * alphaScale),
                    topLeft = Offset(-w * 0.10f + waveShift, wy),
                    size = Size(w * 1.2f, h * 0.12f),
                    style = Stroke(2.5.dp.toPx())
                )
            }
            for (i in 0 until 10) {
                val t = (phase + i * 0.11f) % 1f
                val bx = w * (0.08f + ((i * 0.17f) % 0.84f)) + sin(phase * 2f * PI + i).toFloat() * 12.dp.toPx()
                val by = h * (0.90f - t * 0.76f)
                val a = sin(t * PI).toFloat() * 0.58f * alphaScale
                val r = (4f + (i % 3) * 2f).dp.toPx()
                drawCircle(Color.White.copy(alpha = a * 0.45f), r, Offset(bx, by))
                drawCircle(Color(0xFF38BDF8).copy(alpha = a * 0.75f), r, Offset(bx, by), style = Stroke(1.4.dp.toPx()))
            }
            return true
        }

        "biome_seasonal_mid_autumn" -> {
            // Luminous harvest full moon + drifting golden sky lanterns
            val moonCenter = Offset(w * 0.78f, h * 0.15f)
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0x77FDE68A).copy(alpha = 0.72f * alphaScale), Color.Transparent), moonCenter, 96.dp.toPx()),
                radius = 96.dp.toPx(),
                center = moonCenter
            )
            drawCircle(Color(0xFFFEF3C7).copy(alpha = 0.90f * alphaScale), 28.dp.toPx(), moonCenter)
            drawCircle(Color(0xFFF59E0B).copy(alpha = 0.18f * alphaScale), 7.dp.toPx(), Offset(moonCenter.x - 8.dp.toPx(), moonCenter.y - 6.dp.toPx()))
            drawCircle(Color(0xFFF59E0B).copy(alpha = 0.14f * alphaScale), 5.dp.toPx(), Offset(moonCenter.x + 9.dp.toPx(), moonCenter.y + 8.dp.toPx()))

            // Rising glowing Kongming sky lanterns
            for (i in 0 until 7) {
                val t = (phase + i * 0.15f) % 1f
                val lx = w * (0.10f + ((i * 0.16f) % 0.78f)) + sin(phase * 2f * PI + i).toFloat() * 10.dp.toPx()
                val ly = h * (0.86f - t * 0.74f)
                val a = sin(t * PI).toFloat() * 0.75f * alphaScale
                drawCircle(Color(0x44FBBF24).copy(alpha = a * 0.55f), 16.dp.toPx(), Offset(lx, ly))
                drawRoundRect(Color(0xFFF59E0B).copy(alpha = a * 0.85f), Offset(lx - 6.dp.toPx(), ly - 8.dp.toPx()), Size(12.dp.toPx(), 15.dp.toPx()), CornerRadius(4.dp.toPx()))
                drawCircle(Color(0xFFFFFBEB).copy(alpha = a), 3.dp.toPx(), Offset(lx, ly + 3.dp.toPx()))
            }
            return true
        }

        "biome_seasonal_bonfire" -> {
            // Crackling bonfire starbursts + rising golden campfire embers
            val bursts = listOf(
                Triple(Offset(w * 0.24f, h * 0.16f), Color(0xFFFB923C), 0.1f),
                Triple(Offset(w * 0.74f, h * 0.18f), Color(0xFFF43F5E), 0.55f)
            )
            bursts.forEach { (center, col, off) ->
                val t = (phase + off) % 1f
                val r = (14f + t * 40f).dp.toPx()
                val a = sin(t * PI).toFloat() * 0.76f * alphaScale
                for (k in 0 until 8) {
                    val ang = k * (2.0 * PI / 8.0)
                    drawLine(col.copy(alpha = a), Offset(center.x + cos(ang).toFloat() * r * 0.3f, center.y + sin(ang).toFloat() * r * 0.3f), Offset(center.x + cos(ang).toFloat() * r, center.y + sin(ang).toFloat() * r), 2.2.dp.toPx(), StrokeCap.Round)
                }
            }
            // Warm bonfire glow along bottom horizon
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0x55EA580C).copy(alpha = 0.50f * glowPulse * alphaScale), Color.Transparent), Offset(w * 0.50f, h * 0.94f), 140.dp.toPx()),
                radius = 140.dp.toPx(),
                center = Offset(w * 0.50f, h * 0.94f)
            )
            for (i in 0 until 12) {
                val t = (phase + i * 0.085f) % 1f
                val ex = w * (0.12f + ((i * 0.15f) % 0.76f)) + sin(phase * 3f * PI + i).toFloat() * 10.dp.toPx()
                val ey = h * (0.94f - t * 0.65f)
                val a = sin(t * PI).toFloat() * 0.78f * alphaScale
                drawCircle(if (i % 2 == 0) Color(0xFFFFD166).copy(alpha = a) else Color(0xFFFB923C).copy(alpha = a), 2.8.dp.toPx(), Offset(ex, ey))
            }
            return true
        }

        "biome_seasonal_diwali" -> {
            // Floating glowing clay diya lamps + twinkling golden rangoli sparkles
            listOf(0.14f, 0.36f, 0.64f, 0.86f).forEachIndexed { idx, dx ->
                val cx = w * dx
                val cy = h * (0.86f - (idx % 2) * 0.04f)
                val flicker = (0.70f + 0.30f * sin(phase * 4f * PI + idx * 1.5).toFloat()) * alphaScale
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color(0x66FDE047).copy(alpha = 0.58f * flicker), Color.Transparent), Offset(cx, cy - 8.dp.toPx()), 32.dp.toPx()),
                    radius = 32.dp.toPx(),
                    center = Offset(cx, cy - 8.dp.toPx())
                )
                drawOval(Color(0xFFC2410C).copy(alpha = 0.68f * alphaScale), Offset(cx - 12.dp.toPx(), cy - 4.dp.toPx()), Size(24.dp.toPx(), 10.dp.toPx()))
                drawOval(Color(0xFFFDE047).copy(alpha = 0.90f * flicker), Offset(cx - 3.5.dp.toPx(), cy - 15.dp.toPx()), Size(7.dp.toPx(), 12.dp.toPx()))
            }
            for (i in 0 until 12) {
                val t = (phase + i * 0.09f) % 1f
                val sx = w * (0.07f + ((i * 0.17f) % 0.86f))
                val sy = h * (0.82f - t * 0.70f)
                val a = sin(t * PI).toFloat() * 0.72f * alphaScale
                val col = when (i % 3) {
                    0 -> Color(0xFFFDE047)
                    1 -> Color(0xFFF97316)
                    else -> Color(0xFFE879F9)
                }
                drawMiniStar(sx, sy, (3.8f + (i % 3) * 1.5f).dp.toPx(), col.copy(alpha = a))
            }
            return true
        }

        "biome_seasonal_thanksgiving" -> {
            // Golden harvest glow + swirling autumn maple leaves + cosy pumpkins
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0x55F59E0B).copy(alpha = 0.52f * alphaScale), Color.Transparent), Offset(w * 0.50f, h * 0.15f), 145.dp.toPx()),
                radius = 145.dp.toPx(),
                center = Offset(w * 0.50f, h * 0.15f)
            )
            val leafColors = listOf(Color(0xFFDC2626), Color(0xFFEA580C), Color(0xFFD97706), Color(0xFFB45309))
            for (i in 0 until 10) {
                val t = (phase + i * 0.11f) % 1f
                val lx = w * ((0.06f + i * 0.14f + t * 0.18f) % 0.94f)
                val ly = h * (t * 0.92f)
                val a = sin(t * PI).toFloat() * 0.62f * alphaScale
                rotate(degrees = t * 220f + i * 42f, pivot = Offset(lx, ly)) {
                    drawOval(leafColors[i % leafColors.size].copy(alpha = a), Offset(lx - 7.dp.toPx(), ly - 4.dp.toPx()), Size(14.dp.toPx(), 8.dp.toPx()))
                }
            }
            return true
        }

        "biome_seasonal_winter_solstice" -> {
            // Shimmering Northern Lights aurora curtains + silver ice crystal stars
            val auroraColors = listOf(Color(0xFF34D399), Color(0xFF22D3EE), Color(0xFFA78BFA))
            auroraColors.forEachIndexed { idx, col ->
                val shift = sin(phase * 2f * PI + idx * 1.3).toFloat() * 24.dp.toPx()
                val ribbon = Path().apply {
                    moveTo(-w * 0.1f, h * (0.14f + idx * 0.06f) + shift)
                    quadraticTo(w * 0.35f, h * (0.04f + idx * 0.05f) - shift, w * 0.65f, h * (0.18f + idx * 0.05f) + shift)
                    quadraticTo(w * 0.88f, h * (0.24f + idx * 0.04f) - shift, w * 1.1f, h * (0.12f + idx * 0.06f))
                }
                drawPath(ribbon, col.copy(alpha = 0.24f * glowPulse * alphaScale), style = Stroke(24.dp.toPx(), cap = StrokeCap.Round))
            }
            for (i in 0 until 14) {
                val t = (phase + i * 0.075f) % 1f
                val sx = w * ((0.06f + i * 0.09f) % 0.92f) + sin(phase * 2f * PI + i).toFloat() * 10.dp.toPx()
                val sy = h * (t * 0.94f)
                val a = sin(t * PI).toFloat() * 0.78f * alphaScale
                drawMiniStar(sx, sy, (2.6f + (i % 3) * 1.2f).dp.toPx(), Color(0xFFE0F2FE).copy(alpha = a))
            }
            return true
        }
    }
    return false
}

/**
 * Renders circular medallion swatches for the 12 global seasonal biomes inside [PondBiomePreviewSwatch].
 * Returns true if [biomeId] was rendered.
 */
internal fun DrawScope.drawGlobalSeasonalBiomeSwatch(
    biomeId: String,
    c: Offset,
    r: Float,
    topColor: Color
): Boolean {
    when (biomeId) {
        "biome_seasonal_new_year" -> {
            for (k in 0 until 8) {
                val ang = k * (2.0 * PI / 8.0)
                drawLine(Color(0xFFFFD54F), Offset(c.x, c.y - r * 0.12f), Offset(c.x + cos(ang).toFloat() * r * 0.45f, c.y - r * 0.12f + sin(ang).toFloat() * r * 0.45f), r * 0.07f, StrokeCap.Round)
            }
            drawCircle(Color.White, r * 0.12f, Offset(c.x, c.y - r * 0.12f))
            drawRect(Color(0xFF1E1B4B).copy(alpha = 0.7f), Offset(c.x - r, c.y + r * 0.35f), Size(r * 2f, r * 0.7f))
            return true
        }
        "biome_seasonal_chinese_new_year" -> {
            drawOval(Color(0xFFDC2626), Offset(c.x - r * 0.38f, c.y - r * 0.42f), Size(r * 0.76f, r * 0.78f))
            drawOval(Color(0xFFFFCA3A), Offset(c.x - r * 0.38f, c.y - r * 0.42f), Size(r * 0.76f, r * 0.78f), style = Stroke(r * 0.08f))
            drawRect(Color(0xFFFFCA3A), Offset(c.x - r * 0.18f, c.y - r * 0.50f), Size(r * 0.36f, r * 0.12f))
            drawLine(Color(0xFFFFD166), Offset(c.x, c.y + r * 0.36f), Offset(c.x, c.y + r * 0.68f), r * 0.09f, StrokeCap.Round)
            return true
        }
        "biome_seasonal_ramadan" -> {
            val moon = Offset(c.x + r * 0.12f, c.y - r * 0.14f)
            drawCircle(Color(0xFFFDE68A), r * 0.42f, moon)
            drawCircle(topColor, r * 0.34f, Offset(moon.x - r * 0.18f, moon.y - r * 0.06f))
            drawMiniStar(c.x - r * 0.38f, c.y - r * 0.30f, r * 0.15f, Color(0xFFFBBF24))
            drawMiniStar(c.x + r * 0.44f, c.y + r * 0.32f, r * 0.12f, Color(0xFFFDE68A))
            return true
        }
        "biome_seasonal_st_patricks" -> {
            drawArc(Color(0xFFEF4444), 190f, 160f, false, Offset(c.x - r * 0.8f, c.y - r * 0.6f), Size(r * 1.6f, r * 1.1f), style = Stroke(r * 0.12f))
            drawArc(Color(0xFFFACC15), 190f, 160f, false, Offset(c.x - r * 0.68f, c.y - r * 0.48f), Size(r * 1.36f, r * 0.86f), style = Stroke(r * 0.12f))
            drawShamrockLeaf(Offset(c.x, c.y + r * 0.18f), r * 0.34f, Color(0xFF15803D))
            return true
        }
        "biome_seasonal_holi" -> {
            drawCircle(Color(0xFFEC4899), r * 0.36f, Offset(c.x - r * 0.26f, c.y - r * 0.14f))
            drawCircle(Color(0xFF06B6D4), r * 0.34f, Offset(c.x + r * 0.28f, c.y - r * 0.10f))
            drawCircle(Color(0xFFFACC15), r * 0.32f, Offset(c.x, c.y + r * 0.26f))
            return true
        }
        "biome_seasonal_summer_solstice" -> {
            drawCircle(Color(0xFFFFB703), r * 0.40f, Offset(c.x, c.y - r * 0.10f))
            drawCircle(Color(0xFFFFF3B0), r * 0.24f, Offset(c.x, c.y - r * 0.10f))
            drawRect(Color(0xFF38BDF8), Offset(c.x - r, c.y + r * 0.32f), Size(r * 2f, r * 0.72f))
            return true
        }
        "biome_seasonal_summer_carnival" -> {
            drawCircle(Color(0xFFFFE066), r * 0.26f, Offset(c.x + r * 0.38f, c.y - r * 0.38f))
            drawRect(Color(0xFF0EA5E9), Offset(c.x - r, c.y + r * 0.10f), Size(r * 2f, r * 0.45f))
            drawRect(Color(0xFFFDE68A), Offset(c.x - r, c.y + r * 0.46f), Size(r * 2f, r * 0.60f))
            return true
        }
        "biome_seasonal_mid_autumn" -> {
            drawCircle(Color(0xFFFEF3C7), r * 0.42f, Offset(c.x, c.y - r * 0.12f))
            drawRoundRect(Color(0xFFF59E0B), Offset(c.x - r * 0.20f, c.y + r * 0.14f), Size(r * 0.40f, r * 0.44f), CornerRadius(r * 0.12f))
            return true
        }
        "biome_seasonal_bonfire" -> {
            for (k in 0 until 8) {
                val ang = k * (2.0 * PI / 8.0)
                drawLine(Color(0xFFFB923C), Offset(c.x, c.y - r * 0.16f), Offset(c.x + cos(ang).toFloat() * r * 0.42f, c.y - r * 0.16f + sin(ang).toFloat() * r * 0.42f), r * 0.08f, StrokeCap.Round)
            }
            drawOval(Color(0xFFF43F5E), Offset(c.x - r * 0.22f, c.y + r * 0.20f), Size(r * 0.44f, r * 0.40f))
            drawOval(Color(0xFFFFD166), Offset(c.x - r * 0.12f, c.y + r * 0.30f), Size(r * 0.24f, r * 0.26f))
            return true
        }
        "biome_seasonal_diwali" -> {
            drawOval(Color(0xFFEA580C), Offset(c.x - r * 0.48f, c.y + r * 0.12f), Size(r * 0.96f, r * 0.40f))
            drawOval(Color(0xFFFDE047), Offset(c.x - r * 0.16f, c.y - r * 0.42f), Size(r * 0.32f, r * 0.56f))
            drawCircle(Color.White, r * 0.09f, Offset(c.x, c.y - r * 0.10f))
            return true
        }
        "biome_seasonal_thanksgiving" -> {
            drawOval(Color(0xFFEA580C), Offset(c.x - r * 0.45f, c.y - r * 0.04f), Size(r * 0.90f, r * 0.62f))
            drawCircle(Color(0xFFDC2626), r * 0.20f, Offset(c.x - r * 0.38f, c.y - r * 0.32f))
            drawCircle(Color(0xFFF59E0B), r * 0.18f, Offset(c.x + r * 0.38f, c.y - r * 0.26f))
            return true
        }
        "biome_seasonal_winter_solstice" -> {
            drawArc(Color(0xFF34D399), 200f, 140f, false, Offset(c.x - r * 0.85f, c.y - r * 0.52f), Size(r * 1.7f, r * 0.90f), style = Stroke(r * 0.18f, cap = StrokeCap.Round))
            drawArc(Color(0xFFA78BFA), 200f, 140f, false, Offset(c.x - r * 0.72f, c.y - r * 0.28f), Size(r * 1.44f, r * 0.75f), style = Stroke(r * 0.14f, cap = StrokeCap.Round))
            drawMiniStar(c.x, c.y + r * 0.28f, r * 0.20f, Color(0xFFE0F2FE))
            return true
        }
    }
    return false
}

internal fun DrawScope.drawShamrockLeaf(center: Offset, radius: Float, color: Color) {
    val petalR = radius * 0.56f
    drawCircle(color, petalR, Offset(center.x, center.y - petalR * 0.72f))
    drawCircle(color, petalR, Offset(center.x - petalR * 0.78f, center.y + petalR * 0.20f))
    drawCircle(color, petalR, Offset(center.x + petalR * 0.78f, center.y + petalR * 0.20f))
    drawLine(color, Offset(center.x, center.y + petalR * 0.25f), Offset(center.x, center.y + radius * 1.15f), radius * 0.22f, StrokeCap.Round)
}
