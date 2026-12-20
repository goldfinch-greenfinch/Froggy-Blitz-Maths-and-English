package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Renders front accessories (Headgear, Eyewear, Neckwear) for the 12 new global seasonal events.
 */
internal fun DrawScope.drawGlobalSeasonalFrontAccessory(
    accessoryId: String,
    a: FrogAnchors,
    anim: FrogAnimationState
): Boolean {
    val cx = a.x(0.50f)
    val s = a.s
    val phase = anim.sparklePhase
    val pulse = 0.85f + 0.15f * sin(phase * 2.4f)

    when (accessoryId) {
        // ==================== NEW YEAR'S ====================
        "head_new_year_top_hat" -> {
            val baseY = a.headTopY + s * 0.02f
            drawOval(Color(0xFF1E1B4B), Offset(cx - s * 0.25f, baseY - s * 0.04f), Size(s * 0.50f, s * 0.08f))
            drawOval(Color(0xFFFFD54F), Offset(cx - s * 0.25f, baseY - s * 0.04f), Size(s * 0.50f, s * 0.08f), style = Stroke(s * 0.012f))
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF3730A3), Color(0xFF1E1B4B))),
                topLeft = Offset(cx - s * 0.16f, baseY - s * 0.24f),
                size = Size(s * 0.32f, s * 0.23f),
                cornerRadius = CornerRadius(s * 0.03f)
            )
            drawRoundRect(Color(0xFFFFD54F), Offset(cx - s * 0.16f, baseY - s * 0.075f), Size(s * 0.32f, s * 0.045f), CornerRadius(s * 0.01f))
            drawMiniStar(cx, baseY - s * 0.14f, s * 0.045f * pulse, Color(0xFFFFF59D))
            drawMiniStar(cx - s * 0.09f, baseY - s * 0.18f, s * 0.024f, Color(0xFFA5B4FC))
            drawMiniStar(cx + s * 0.09f, baseY - s * 0.17f, s * 0.024f, Color(0xFFF472B6))
            return true
        }
        "eye_new_year_star_specs" -> {
            val ey = a.eyeY
            val ex = a.eyeSpreadX
            val leftC = Offset(cx - ex, ey)
            val rightC = Offset(cx + ex, ey)
            drawLine(Color(0xFFFFD54F), Offset(leftC.x + s * 0.07f, ey), Offset(rightC.x - s * 0.07f, ey), s * 0.018f, StrokeCap.Round)
            listOf(leftC, rightC).forEach { c ->
                drawMiniStar(c.x, c.y, s * 0.105f, Color(0xFFFFD54F))
                drawMiniStar(c.x, c.y, s * 0.072f, Color(0xFF312E81).copy(alpha = 0.88f))
                drawCircle(Color(0xFFFFF59D), s * 0.018f * pulse, Offset(c.x - s * 0.02f, c.y - s * 0.02f))
            }
            return true
        }

        // ==================== CHINESE NEW YEAR ====================
        "head_cny_dragon_hood" -> {
            val baseY = a.headTopY + s * 0.02f
            // Fluffy golden lion-dragon mane crest
            for (i in -2..2) {
                drawCircle(Color(0xFFFFCA3A), s * 0.055f, Offset(cx + i * s * 0.075f, baseY - s * 0.09f + kotlin.math.abs(i) * s * 0.015f))
            }
            // Crimson embroidered silk dome
            drawArc(
                brush = Brush.verticalGradient(listOf(Color(0xFFEF4444), Color(0xFFB91C1C))),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - s * 0.20f, baseY - s * 0.21f),
                size = Size(s * 0.40f, s * 0.24f)
            )
            drawRoundRect(Color(0xFFFFD166), Offset(cx - s * 0.21f, baseY - s * 0.04f), Size(s * 0.42f, s * 0.048f), CornerRadius(s * 0.02f))
            // Golden dragon horns + lucky forehead pearl
            drawLine(Color(0xFFFFD166), Offset(cx - s * 0.10f, baseY - s * 0.16f), Offset(cx - s * 0.16f, baseY - s * 0.25f), s * 0.022f, StrokeCap.Round)
            drawLine(Color(0xFFFFD166), Offset(cx + s * 0.10f, baseY - s * 0.16f), Offset(cx + s * 0.16f, baseY - s * 0.25f), s * 0.022f, StrokeCap.Round)
            drawCircle(Color(0xFFFFF3B0), s * 0.036f * pulse, Offset(cx, baseY - s * 0.12f))
            drawCircle(Color(0xFFD97706), s * 0.036f * pulse, Offset(cx, baseY - s * 0.12f), style = Stroke(s * 0.010f))
            return true
        }
        "neck_cny_jade_tassel" -> {
            val ny = a.neckY
            drawArc(Color(0xFFDC2626), 15f, 150f, false, Offset(cx - s * 0.20f, ny - s * 0.08f), Size(s * 0.40f, s * 0.14f), style = Stroke(s * 0.030f, cap = StrokeCap.Round))
            // Jade circular pendant + lucky crimson tassel
            drawCircle(Color(0xFF10B981), s * 0.048f, Offset(cx, ny + s * 0.055f))
            drawCircle(Color(0xFFFFD166), s * 0.048f, Offset(cx, ny + s * 0.055f), style = Stroke(s * 0.011f))
            drawCircle(Color(0xFFD1FAE5), s * 0.016f, Offset(cx, ny + s * 0.055f))
            drawLine(Color(0xFFDC2626), Offset(cx, ny + s * 0.10f), Offset(cx, ny + s * 0.17f), s * 0.024f, StrokeCap.Round)
            drawLine(Color(0xFFFFD166), Offset(cx - s * 0.015f, ny + s * 0.11f), Offset(cx + s * 0.015f, ny + s * 0.11f), s * 0.012f)
            return true
        }

        // ==================== RAMADAN ====================
        "head_ramadan_crescent_cap" -> {
            val baseY = a.headTopY + s * 0.02f
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF1E3A8A), Color(0xFF172554))),
                topLeft = Offset(cx - s * 0.18f, baseY - s * 0.15f),
                size = Size(s * 0.36f, s * 0.16f),
                cornerRadius = CornerRadius(s * 0.06f)
            )
            drawRoundRect(Color(0xFFF59E0B), Offset(cx - s * 0.18f, baseY - s * 0.035f), Size(s * 0.36f, s * 0.032f), CornerRadius(s * 0.014f))
            // Golden crescent moon emblem on front
            val mc = Offset(cx, baseY - s * 0.09f)
            drawCircle(Color(0xFFFDE68A), s * 0.045f, mc)
            drawCircle(Color(0xFF1E3A8A), s * 0.036f, Offset(mc.x - s * 0.018f, mc.y - s * 0.008f))
            drawMiniStar(cx + s * 0.055f, baseY - s * 0.10f, s * 0.022f * pulse, Color(0xFFFDE68A))
            return true
        }

        // ==================== ST. PATRICK'S DAY ====================
        "head_st_patricks_top_hat" -> {
            val baseY = a.headTopY + s * 0.02f
            drawOval(Color(0xFF15803D), Offset(cx - s * 0.25f, baseY - s * 0.04f), Size(s * 0.50f, s * 0.085f))
            drawOval(Color(0xFF064E3B), Offset(cx - s * 0.25f, baseY - s * 0.04f), Size(s * 0.50f, s * 0.085f), style = Stroke(s * 0.013f))
            val crown = Path().apply {
                moveTo(cx - s * 0.14f, baseY - s * 0.01f)
                lineTo(cx - s * 0.17f, baseY - s * 0.24f)
                lineTo(cx + s * 0.17f, baseY - s * 0.24f)
                lineTo(cx + s * 0.14f, baseY - s * 0.01f)
                close()
            }
            drawPath(crown, Brush.verticalGradient(listOf(Color(0xFF22C55E), Color(0xFF15803D))))
            drawPath(crown, Color(0xFF064E3B), style = Stroke(s * 0.013f, join = StrokeJoin.Round))
            drawRoundRect(Color(0xFF111827), Offset(cx - s * 0.145f, baseY - s * 0.075f), Size(s * 0.29f, s * 0.045f), CornerRadius(s * 0.01f))
            drawRoundRect(Color(0xFFFACC15), Offset(cx - s * 0.048f, baseY - s * 0.082f), Size(s * 0.096f, s * 0.058f), CornerRadius(s * 0.012f), style = Stroke(s * 0.015f))
            drawShamrockLeaf(Offset(cx + s * 0.11f, baseY - s * 0.13f), s * 0.038f, Color(0xFF86EFAC))
            return true
        }
        "neck_st_patricks_clover_bow" -> {
            val ny = a.neckY
            listOf(-1f, 1f).forEach { dir ->
                drawOval(Color(0xFF16A34A), Offset(cx + (if (dir < 0) -s * 0.13f else s * 0.01f), ny + s * 0.005f), Size(s * 0.12f, s * 0.075f))
                drawOval(Color(0xFF064E3B), Offset(cx + (if (dir < 0) -s * 0.13f else s * 0.01f), ny + s * 0.005f), Size(s * 0.12f, s * 0.075f), style = Stroke(s * 0.010f))
            }
            drawShamrockLeaf(Offset(cx, ny + s * 0.042f), s * 0.036f, Color(0xFFFACC15))
            return true
        }

        // ==================== HOLI COLOUR FEST ====================
        "head_holi_colour_bandana" -> {
            val baseY = a.headTopY + s * 0.015f
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(Color(0xFFEC4899), Color(0xFFFACC15), Color(0xFF06B6D4), Color(0xFFA855F7))),
                topLeft = Offset(cx - s * 0.21f, baseY - s * 0.07f),
                size = Size(s * 0.42f, s * 0.075f),
                cornerRadius = CornerRadius(s * 0.032f)
            )
            // Playful colour powder puffs popping above headband
            drawCircle(Color(0xFFEC4899), s * 0.038f * pulse, Offset(cx - s * 0.11f, baseY - s * 0.095f))
            drawCircle(Color(0xFF06B6D4), s * 0.042f * pulse, Offset(cx, baseY - s * 0.115f))
            drawCircle(Color(0xFFFACC15), s * 0.038f * pulse, Offset(cx + s * 0.11f, baseY - s * 0.095f))
            return true
        }
        "neck_holi_colour_scarf" -> {
            val ny = a.neckY
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(Color(0xFFEC4899), Color(0xFFF97316), Color(0xFFFACC15), Color(0xFF06B6D4))),
                topLeft = Offset(cx - s * 0.21f, ny - s * 0.01f),
                size = Size(s * 0.42f, s * 0.074f),
                cornerRadius = CornerRadius(s * 0.035f)
            )
            drawRoundRect(Color(0xFF06B6D4), Offset(cx + s * 0.08f, ny + s * 0.045f), Size(s * 0.08f, s * 0.11f), CornerRadius(s * 0.02f))
            drawCircle(Color(0xFFFACC15), s * 0.020f, Offset(cx + s * 0.12f, ny + s * 0.095f))
            drawCircle(Color(0xFFEC4899), s * 0.018f, Offset(cx + s * 0.12f, ny + s * 0.135f))
            return true
        }

        // ==================== SUMMER SOLSTICE ====================
        "head_solstice_sun_crown" -> {
            val baseY = a.headTopY + s * 0.015f
            for (i in 0 until 7) {
                val ang = (200.0 + i * 23.0) * PI / 180.0
                val p0 = Offset(cx + cos(ang).toFloat() * s * 0.10f, baseY - s * 0.02f + sin(ang).toFloat() * s * 0.08f)
                val p1 = Offset(cx + cos(ang).toFloat() * s * 0.23f, baseY - s * 0.02f + sin(ang).toFloat() * s * 0.20f)
                drawLine(Color(0xFFFFB703), p0, p1, s * 0.024f, StrokeCap.Round)
            }
            drawArc(Color(0xFFD97706), 190f, 160f, false, Offset(cx - s * 0.19f, baseY - s * 0.08f), Size(s * 0.38f, s * 0.18f), style = Stroke(s * 0.024f, cap = StrokeCap.Round))
            // Centre sunflower medallion
            drawCircle(Color(0xFFFACC15), s * 0.052f * pulse, Offset(cx, baseY - s * 0.10f))
            drawCircle(Color(0xFF78350F), s * 0.026f, Offset(cx, baseY - s * 0.10f))
            return true
        }
        "eye_solstice_sunburst_shades" -> {
            val ey = a.eyeY
            val ex = a.eyeSpreadX
            val leftC = Offset(cx - ex, ey)
            val rightC = Offset(cx + ex, ey)
            drawLine(Color(0xFFF59E0B), Offset(leftC.x + s * 0.07f, ey), Offset(rightC.x - s * 0.07f, ey), s * 0.018f)
            listOf(leftC, rightC).forEach { c ->
                for (r in 0 until 8) {
                    val ang = r * (2.0 * PI / 8.0)
                    drawLine(Color(0xFFFFB703), c, Offset(c.x + cos(ang).toFloat() * s * 0.105f, c.y + sin(ang).toFloat() * s * 0.105f), s * 0.014f, StrokeCap.Round)
                }
                drawCircle(Color(0xFFFFB703), s * 0.082f, c)
                drawCircle(Color(0xFF0EA5E9).copy(alpha = 0.85f), s * 0.064f, c)
                drawCircle(Color.White.copy(alpha = 0.65f), s * 0.018f, Offset(c.x - s * 0.022f, c.y - s * 0.022f))
            }
            return true
        }

        // ==================== SUMMER CARNIVAL ====================
        "head_carnival_sun_hat" -> {
            val baseY = a.headTopY + s * 0.02f
            drawOval(Color(0xFFFDE68A), Offset(cx - s * 0.30f, baseY - s * 0.05f), Size(s * 0.60f, s * 0.10f))
            drawOval(Color(0xFFD97706), Offset(cx - s * 0.30f, baseY - s * 0.05f), Size(s * 0.60f, s * 0.10f), style = Stroke(s * 0.013f))
            drawArc(Color(0xFFFCD34D), 180f, 180f, true, Offset(cx - s * 0.16f, baseY - s * 0.17f), Size(s * 0.32f, s * 0.20f))
            drawRoundRect(Color(0xFFF43F5E), Offset(cx - s * 0.165f, baseY - s * 0.055f), Size(s * 0.33f, s * 0.036f), CornerRadius(s * 0.015f))
            drawCircle(Color(0xFF0EA5E9), s * 0.034f, Offset(cx + s * 0.13f, baseY - s * 0.045f))
            drawCircle(Color(0xFFFFF59D), s * 0.014f, Offset(cx + s * 0.13f, baseY - s * 0.045f))
            return true
        }
        "neck_carnival_lei" -> {
            val ny = a.neckY
            val colors = listOf(Color(0xFFF43F5E), Color(0xFFFACC15), Color(0xFF38BDF8), Color(0xFFA855F7), Color(0xFFFB923C))
            for (i in 0 until 5) {
                val fx = cx + (i - 2) * s * 0.085f
                val fy = ny + s * 0.025f + (2 - kotlin.math.abs(i - 2)) * s * 0.018f
                drawCircle(colors[i], s * 0.042f, Offset(fx, fy))
                drawCircle(Color.White, s * 0.014f, Offset(fx, fy))
            }
            return true
        }

        // ==================== MID-AUTUMN MOON ====================
        "head_mid_autumn_rabbit_ears" -> {
            val baseY = a.headTopY + s * 0.01f
            val sway = sin(anim.capeWave) * 4f
            rotate(degrees = -10f + sway, pivot = Offset(cx - s * 0.08f, baseY)) {
                drawOval(Color(0xFFF8FAFC), Offset(cx - s * 0.14f, baseY - s * 0.26f), Size(s * 0.10f, s * 0.26f))
                drawOval(Color(0xFFFDE68A), Offset(cx - s * 0.118f, baseY - s * 0.22f), Size(s * 0.056f, s * 0.18f))
            }
            rotate(degrees = 12f - sway, pivot = Offset(cx + s * 0.08f, baseY)) {
                drawOval(Color(0xFFF8FAFC), Offset(cx + s * 0.04f, baseY - s * 0.26f), Size(s * 0.10f, s * 0.26f))
                drawOval(Color(0xFFFDE68A), Offset(cx + s * 0.062f, baseY - s * 0.22f), Size(s * 0.056f, s * 0.18f))
            }
            drawCircle(Color(0xFFFBBF24), s * 0.036f, Offset(cx, baseY - s * 0.025f))
            drawCircle(Color(0xFF0F766E), s * 0.026f, Offset(cx - s * 0.014f, baseY - s * 0.032f))
            return true
        }

        // ==================== BONFIRE NIGHT ====================
        "head_bonfire_beanie" -> {
            val baseY = a.headTopY + s * 0.02f
            drawArc(
                brush = Brush.verticalGradient(listOf(Color(0xFFEA580C), Color(0xFF9A3412))),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - s * 0.19f, baseY - s * 0.20f),
                size = Size(s * 0.38f, s * 0.24f)
            )
            drawRoundRect(Color(0xFFFBBF24), Offset(cx - s * 0.20f, baseY - s * 0.045f), Size(s * 0.40f, s * 0.055f), CornerRadius(s * 0.025f))
            drawCircle(Color(0xFFFEF3C7), s * 0.048f, Offset(cx, baseY - s * 0.20f))
            drawCircle(Color(0xFFEA580C), s * 0.048f, Offset(cx, baseY - s * 0.20f), style = Stroke(s * 0.010f))
            return true
        }
        "neck_bonfire_scarf" -> {
            val ny = a.neckY
            drawRoundRect(Color(0xFF9A3412), Offset(cx - s * 0.21f, ny - s * 0.01f), Size(s * 0.42f, s * 0.075f), CornerRadius(s * 0.035f))
            drawLine(Color(0xFFFBBF24), Offset(cx - s * 0.18f, ny + s * 0.026f), Offset(cx + s * 0.18f, ny + s * 0.026f), s * 0.015f)
            drawRoundRect(Color(0xFFEA580C), Offset(cx + s * 0.08f, ny + s * 0.05f), Size(s * 0.085f, s * 0.115f), CornerRadius(s * 0.02f))
            drawLine(Color(0xFFFEF3C7), Offset(cx + s * 0.085f, ny + s * 0.12f), Offset(cx + s * 0.16f, ny + s * 0.12f), s * 0.014f)
            return true
        }

        // ==================== DIWALI ====================
        "head_diwali_marigold_crown" -> {
            val baseY = a.headTopY + s * 0.02f
            // Royal magenta & saffron festive turban crown with ruby jewel plume
            drawOval(Color(0xFFA21CAF), Offset(cx - s * 0.21f, baseY - s * 0.13f), Size(s * 0.42f, s * 0.15f))
            drawOval(Color(0xFFF59E0B), Offset(cx - s * 0.17f, baseY - s * 0.17f), Size(s * 0.34f, s * 0.14f))
            drawLine(Color(0xFFFDE047), Offset(cx - s * 0.16f, baseY - s * 0.06f), Offset(cx + s * 0.16f, baseY - s * 0.12f), s * 0.018f, StrokeCap.Round)
            // Sparkling jeweled kalgi plume
            drawOval(Color(0xFFFEF08A), Offset(cx - s * 0.035f, baseY - s * 0.25f), Size(s * 0.07f, s * 0.11f))
            drawCircle(Color(0xFFE11D48), s * 0.035f * pulse, Offset(cx, baseY - s * 0.13f))
            drawCircle(Color(0xFFFFD166), s * 0.035f * pulse, Offset(cx, baseY - s * 0.13f), style = Stroke(s * 0.010f))
            return true
        }
        "neck_diwali_marigold_garland" -> {
            val ny = a.neckY
            for (i in 0 until 7) {
                val frac = (i - 3) / 3f
                val fx = cx + frac * s * 0.18f
                val fy = ny + s * 0.01f + (1f - frac * frac) * s * 0.065f
                val col = if (i % 2 == 0) Color(0xFFF97316) else Color(0xFFFACC15)
                drawCircle(col, s * 0.036f, Offset(fx, fy))
                drawCircle(Color(0xFF9A3412), s * 0.012f, Offset(fx, fy))
            }
            return true
        }

        // ==================== THANKSGIVING ====================
        "head_thanksgiving_pilgrim_hat" -> {
            val baseY = a.headTopY + s * 0.02f
            drawOval(Color(0xFF451A03), Offset(cx - s * 0.25f, baseY - s * 0.04f), Size(s * 0.50f, s * 0.085f))
            val crown = Path().apply {
                moveTo(cx - s * 0.15f, baseY - s * 0.01f)
                lineTo(cx - s * 0.13f, baseY - s * 0.22f)
                lineTo(cx + s * 0.13f, baseY - s * 0.22f)
                lineTo(cx + s * 0.15f, baseY - s * 0.01f)
                close()
            }
            drawPath(crown, Brush.verticalGradient(listOf(Color(0xFF78350F), Color(0xFF451A03))))
            drawRoundRect(Color(0xFFB45309), Offset(cx - s * 0.145f, baseY - s * 0.075f), Size(s * 0.29f, s * 0.045f), CornerRadius(s * 0.01f))
            drawRoundRect(Color(0xFFFBBF24), Offset(cx - s * 0.045f, baseY - s * 0.082f), Size(s * 0.09f, s * 0.058f), CornerRadius(s * 0.012f), style = Stroke(s * 0.014f))
            drawOval(Color(0xFFDC2626), Offset(cx + s * 0.09f, baseY - s * 0.15f), Size(s * 0.06f, s * 0.08f))
            return true
        }
        "neck_thanksgiving_maple_scarf" -> {
            val ny = a.neckY
            drawRoundRect(Color(0xFFD97706), Offset(cx - s * 0.21f, ny - s * 0.01f), Size(s * 0.42f, s * 0.075f), CornerRadius(s * 0.036f))
            drawRoundRect(Color(0xFFDC2626), Offset(cx + s * 0.08f, ny + s * 0.05f), Size(s * 0.085f, s * 0.115f), CornerRadius(s * 0.02f))
            drawCircle(Color(0xFFDC2626), s * 0.036f, Offset(cx, ny + s * 0.045f))
            drawMiniStar(cx, ny + s * 0.045f, s * 0.022f, Color(0xFFFDE68A))
            return true
        }

        // ==================== WINTER SOLSTICE ====================
        "head_winter_solstice_antlers" -> {
            val baseY = a.headTopY + s * 0.015f
            listOf(-1f, 1f).forEach { dir ->
                val root = Offset(cx + dir * s * 0.10f, baseY - s * 0.01f)
                val tip = Offset(cx + dir * s * 0.24f, baseY - s * 0.23f)
                drawLine(Color(0xFFBAE6FD), root, tip, s * 0.028f, StrokeCap.Round)
                drawLine(Color(0xFF38BDF8), Offset(cx + dir * s * 0.16f, baseY - s * 0.10f), Offset(cx + dir * s * 0.10f, baseY - s * 0.20f), s * 0.020f, StrokeCap.Round)
                drawLine(Color(0xFF34D399), Offset(cx + dir * s * 0.19f, baseY - s * 0.15f), Offset(cx + dir * s * 0.27f, baseY - s * 0.14f), s * 0.018f, StrokeCap.Round)
                drawMiniStar(tip.x, tip.y, s * 0.028f * pulse, Color(0xFFA7F3D0))
            }
            drawMiniStar(cx, baseY - s * 0.09f, s * 0.034f * pulse, Color(0xFFE0F2FE))
            return true
        }
    }
    return false
}

/**
 * Renders Back Gear accessories for the 12 new global seasonal events.
 */
internal fun DrawScope.drawGlobalSeasonalBackAccessory(
    accessoryId: String,
    a: FrogAnchors,
    anim: FrogAnimationState
): Boolean {
    val cx = a.x(0.50f)
    val s = a.s
    val by = a.backCenterY - s * 0.02f
    val wave = sin(anim.capeWave) * s * 0.03f
    val flapDeg = anim.wingFlap * 10f
    val flapScaleX = 1f - kotlin.math.abs(anim.wingFlap) * 0.12f

    when (accessoryId) {
        "back_ramadan_starlight_cape" -> {
            val cloak = Path().apply {
                moveTo(cx - s * 0.16f, by - s * 0.10f)
                lineTo(cx + s * 0.16f, by - s * 0.10f)
                quadraticTo(cx + s * 0.34f + wave, by + s * 0.14f, cx + s * 0.26f + wave, by + s * 0.34f)
                quadraticTo(cx, by + s * 0.40f, cx - s * 0.26f + wave, by + s * 0.34f)
                quadraticTo(cx - s * 0.34f + wave, by + s * 0.14f, cx - s * 0.16f, by - s * 0.10f)
                close()
            }
            drawPath(cloak, Brush.verticalGradient(listOf(Color(0xFF1E3A8A), Color(0xFF0F172A))))
            drawPath(cloak, Color(0xFFF59E0B), style = Stroke(s * 0.014f, join = StrokeJoin.Round))
            drawMiniStar(cx - s * 0.14f, by + s * 0.16f, s * 0.026f, Color(0xFFFDE68A))
            drawMiniStar(cx + s * 0.15f, by + s * 0.20f, s * 0.026f, Color(0xFFFDE68A))
            return true
        }
        "back_mid_autumn_moon_wings" -> {
            listOf(-1f, 1f).forEach { dir ->
                val pivot = Offset(cx + dir * s * 0.10f, by)
                rotate(degrees = dir * flapDeg, pivot = pivot) {
                    scale(scaleX = flapScaleX, scaleY = 1f, pivot = pivot) {
                        val ribbon = Path().apply {
                            moveTo(cx + dir * s * 0.08f, by - s * 0.04f)
                            cubicTo(cx + dir * s * 0.26f, by - s * 0.22f, cx + dir * s * 0.44f, by - s * 0.10f, cx + dir * s * 0.38f, by + s * 0.14f)
                            cubicTo(cx + dir * s * 0.28f, by + s * 0.20f, cx + dir * s * 0.16f, by + s * 0.14f, cx + dir * s * 0.08f, by + s * 0.06f)
                            close()
                        }
                        drawPath(ribbon, Brush.verticalGradient(listOf(Color(0xFF2DD4BF), Color(0xFF0F766E), Color(0xFFFBBF24))))
                        drawPath(ribbon, Color(0xFFFEF3C7), style = Stroke(s * 0.012f, join = StrokeJoin.Round))
                    }
                }
            }
            return true
        }
        "back_winter_solstice_aurora_cape" -> {
            val cloak = Path().apply {
                moveTo(cx - s * 0.16f, by - s * 0.10f)
                lineTo(cx + s * 0.16f, by - s * 0.10f)
                quadraticTo(cx + s * 0.36f + wave, by + s * 0.12f, cx + s * 0.28f + wave, by + s * 0.35f)
                quadraticTo(cx, by + s * 0.42f, cx - s * 0.28f + wave, by + s * 0.35f)
                quadraticTo(cx - s * 0.36f + wave, by + s * 0.12f, cx - s * 0.16f, by - s * 0.10f)
                close()
            }
            drawPath(cloak, Brush.verticalGradient(listOf(Color(0xFF34D399).copy(alpha = 0.85f), Color(0xFF22D3EE).copy(alpha = 0.85f), Color(0xFF7C3AED).copy(alpha = 0.90f))))
            drawPath(cloak, Color(0xFFE0F2FE), style = Stroke(s * 0.014f, join = StrokeJoin.Round))
            drawMiniStar(cx - s * 0.14f, by + s * 0.18f, s * 0.025f, Color.White)
            drawMiniStar(cx + s * 0.14f, by + s * 0.14f, s * 0.025f, Color(0xFFA7F3D0))
            return true
        }
    }
    return false
}

/**
 * Renders Held Items for the 12 new global seasonal events.
 */
internal fun DrawScope.drawGlobalSeasonalHeldAccessory(
    accessoryId: String,
    a: FrogAnchors,
    anim: FrogAnimationState
): Boolean {
    val hx = a.heldHandX
    val hy = a.heldHandY
    val s = a.s
    val phase = anim.sparklePhase
    val pulse = 0.85f + 0.15f * sin(phase * 3.0f)

    when (accessoryId) {
        "held_new_year_sparkler" -> {
            drawLine(Color(0xFF94A3B8), Offset(hx, hy + s * 0.06f), Offset(hx + s * 0.03f, hy - s * 0.14f), s * 0.016f, StrokeCap.Round)
            val tip = Offset(hx + s * 0.03f, hy - s * 0.15f)
            for (k in 0 until 8) {
                val ang = k * (2.0 * PI / 8.0) + phase * 0.5
                drawLine(Color(0xFFFFD54F), tip, Offset(tip.x + cos(ang).toFloat() * s * 0.09f * pulse, tip.y + sin(ang).toFloat() * s * 0.09f * pulse), s * 0.012f, StrokeCap.Round)
            }
            drawCircle(Color.White, s * 0.026f * pulse, tip)
            return true
        }
        "held_cny_red_lantern" -> {
            drawLine(Color(0xFFFFD166), Offset(hx, hy - s * 0.16f), Offset(hx, hy + s * 0.08f), s * 0.014f, StrokeCap.Round)
            drawOval(Color(0xFFDC2626), Offset(hx - s * 0.075f, hy - s * 0.12f), Size(s * 0.15f, s * 0.16f))
            drawOval(Color(0xFFFFCA3A), Offset(hx - s * 0.075f, hy - s * 0.12f), Size(s * 0.15f, s * 0.16f), style = Stroke(s * 0.012f))
            drawRect(Color(0xFFFFCA3A), Offset(hx - s * 0.04f, hy - s * 0.135f), Size(s * 0.08f, s * 0.024f))
            drawRect(Color(0xFFFFCA3A), Offset(hx - s * 0.04f, hy + s * 0.035f), Size(s * 0.08f, s * 0.024f))
            drawCircle(Color(0xFFFFF3B0).copy(alpha = 0.75f * pulse), s * 0.028f, Offset(hx, hy - s * 0.04f))
            return true
        }
        "held_ramadan_fanoos_lantern" -> {
            drawArc(Color(0xFFF59E0B), 180f, 180f, false, Offset(hx - s * 0.045f, hy - s * 0.18f), Size(s * 0.09f, s * 0.08f), style = Stroke(s * 0.014f))
            val body = Path().apply {
                moveTo(hx, hy - s * 0.15f)
                lineTo(hx + s * 0.075f, hy - s * 0.07f)
                lineTo(hx + s * 0.055f, hy + s * 0.07f)
                lineTo(hx - s * 0.055f, hy + s * 0.07f)
                lineTo(hx - s * 0.075f, hy - s * 0.07f)
                close()
            }
            drawPath(body, Color(0xFF1E3A8A))
            drawPath(body, Color(0xFFF59E0B), style = Stroke(s * 0.015f, join = StrokeJoin.Round))
            drawCircle(Color(0xFFFEF08A), s * 0.036f * pulse, Offset(hx, hy - s * 0.01f))
            return true
        }
        "held_st_patricks_gold_pot" -> {
            // Tiny rainbow peek + iron pot overflowing with gold coins
            drawArc(Color(0xFFEF4444), 190f, 160f, false, Offset(hx - s * 0.08f, hy - s * 0.13f), Size(s * 0.16f, s * 0.12f), style = Stroke(s * 0.014f))
            drawCircle(Color(0xFFFACC15), s * 0.028f, Offset(hx - s * 0.04f, hy - s * 0.03f))
            drawCircle(Color(0xFFFACC15), s * 0.028f, Offset(hx + s * 0.04f, hy - s * 0.03f))
            drawCircle(Color(0xFFFFF3B0), s * 0.030f, Offset(hx, hy - s * 0.05f))
            drawOval(Color(0xFF1F2937), Offset(hx - s * 0.085f, hy - s * 0.03f), Size(s * 0.17f, s * 0.13f))
            drawRoundRect(Color(0xFF374151), Offset(hx - s * 0.09f, hy - s * 0.035f), Size(s * 0.18f, s * 0.030f), CornerRadius(s * 0.015f))
            return true
        }
        "held_holi_water_blaster" -> {
            rotate(degrees = -28f, pivot = Offset(hx, hy)) {
                drawRoundRect(
                    brush = Brush.horizontalGradient(listOf(Color(0xFFEC4899), Color(0xFFFACC15), Color(0xFF06B6D4))),
                    topLeft = Offset(hx - s * 0.06f, hy - s * 0.04f),
                    size = Size(s * 0.16f, s * 0.065f),
                    cornerRadius = CornerRadius(s * 0.025f)
                )
                drawCircle(Color(0xFFEC4899), s * 0.020f * pulse, Offset(hx + s * 0.13f, hy - s * 0.02f))
                drawCircle(Color(0xFF06B6D4), s * 0.018f * pulse, Offset(hx + s * 0.16f, hy + s * 0.01f))
                drawCircle(Color(0xFFFACC15), s * 0.016f * pulse, Offset(hx + s * 0.15f, hy - s * 0.05f))
            }
            return true
        }
        "held_solstice_sunflower" -> {
            drawLine(Color(0xFF15803D), Offset(hx, hy + s * 0.08f), Offset(hx, hy - s * 0.09f), s * 0.022f, StrokeCap.Round)
            val fc = Offset(hx, hy - s * 0.11f)
            for (i in 0 until 8) {
                val ang = i * (2.0 * PI / 8.0)
                drawCircle(Color(0xFFFACC15), s * 0.030f, Offset(fc.x + cos(ang).toFloat() * s * 0.052f, fc.y + sin(ang).toFloat() * s * 0.052f))
            }
            drawCircle(Color(0xFF78350F), s * 0.042f, fc)
            return true
        }
        "held_carnival_ice_lolly" -> {
            drawLine(Color(0xFFD97706), Offset(hx, hy + s * 0.07f), Offset(hx, hy - s * 0.02f), s * 0.024f, StrokeCap.Round)
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFFF43F5E), Color(0xFFFACC15), Color(0xFF38BDF8))),
                topLeft = Offset(hx - s * 0.052f, hy - s * 0.18f),
                size = Size(s * 0.104f, s * 0.165f),
                cornerRadius = CornerRadius(s * 0.045f)
            )
            drawRoundRect(Color.White.copy(alpha = 0.55f), Offset(hx - s * 0.032f, hy - s * 0.15f), Size(s * 0.018f, s * 0.10f), CornerRadius(s * 0.01f))
            return true
        }
        "held_mid_autumn_mooncake" -> {
            // Glowing golden lotus sky lantern
            drawLine(Color(0xFF92400E), Offset(hx, hy + s * 0.06f), Offset(hx, hy - s * 0.04f), s * 0.014f, StrokeCap.Round)
            drawOval(Color(0xFFF59E0B), Offset(hx - s * 0.08f, hy - s * 0.16f), Size(s * 0.16f, s * 0.14f))
            drawOval(Color(0xFFFEF3C7), Offset(hx - s * 0.05f, hy - s * 0.13f), Size(s * 0.10f, s * 0.08f))
            drawCircle(Color.White.copy(alpha = 0.85f * pulse), s * 0.024f, Offset(hx, hy - s * 0.09f))
            return true
        }
        "held_bonfire_sparkler" -> {
            drawLine(Color(0xFF475569), Offset(hx, hy + s * 0.07f), Offset(hx + s * 0.02f, hy - s * 0.13f), s * 0.016f, StrokeCap.Round)
            val tip = Offset(hx + s * 0.02f, hy - s * 0.14f)
            for (k in 0 until 10) {
                val ang = k * (2.0 * PI / 10.0) - phase * 0.7
                val col = if (k % 2 == 0) Color(0xFFFB923C) else Color(0xFFFFD166)
                drawLine(col, tip, Offset(tip.x + cos(ang).toFloat() * s * 0.095f * pulse, tip.y + sin(ang).toFloat() * s * 0.095f * pulse), s * 0.012f, StrokeCap.Round)
            }
            drawCircle(Color.White, s * 0.024f * pulse, tip)
            return true
        }
        "held_diwali_diya_lamp" -> {
            // Terracotta bowl + glowing saffron flame
            drawArc(Color(0xFFC2410C), 0f, 180f, true, Offset(hx - s * 0.095f, hy - s * 0.04f), Size(s * 0.19f, s * 0.14f))
            drawLine(Color(0xFFFACC15), Offset(hx - s * 0.085f, hy + s * 0.03f), Offset(hx + s * 0.085f, hy + s * 0.03f), s * 0.016f, StrokeCap.Round)
            drawCircle(Color(0x55FDE047), s * 0.075f * pulse, Offset(hx, hy - s * 0.05f))
            drawOval(Color(0xFFF97316), Offset(hx - s * 0.030f, hy - s * 0.12f), Size(s * 0.060f, s * 0.10f))
            drawOval(Color(0xFFFEF08A), Offset(hx - s * 0.018f, hy - s * 0.095f), Size(s * 0.036f, s * 0.065f))
            return true
        }
        "held_thanksgiving_cornucopia" -> {
            val horn = Path().apply {
                moveTo(hx - s * 0.09f, hy + s * 0.05f)
                quadraticTo(hx - s * 0.06f, hy - s * 0.12f, hx + s * 0.08f, hy - s * 0.08f)
                lineTo(hx + s * 0.09f, hy + s * 0.05f)
                close()
            }
            drawPath(horn, Color(0xFFD97706))
            drawPath(horn, Color(0xFF78350F), style = Stroke(s * 0.012f, join = StrokeJoin.Round))
            drawCircle(Color(0xFFDC2626), s * 0.030f, Offset(hx + s * 0.05f, hy - s * 0.04f))
            drawCircle(Color(0xFFFACC15), s * 0.026f, Offset(hx + s * 0.085f, hy + s * 0.01f))
            drawCircle(Color(0xFF16A34A), s * 0.022f, Offset(hx + s * 0.02f, hy + s * 0.015f))
            return true
        }
        "held_winter_solstice_snowglobe" -> {
            // Wooden pedestal + frosted glass globe + aurora glow inside
            drawRoundRect(Color(0xFF1E3A8A), Offset(hx - s * 0.065f, hy + s * 0.02f), Size(s * 0.13f, s * 0.055f), CornerRadius(s * 0.02f))
            val gc = Offset(hx, hy - s * 0.055f)
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0xFF34D399), Color(0xFF0E7490), Color(0xFF1E1B4B)), gc, s * 0.095f),
                radius = s * 0.092f,
                center = gc
            )
            drawCircle(Color(0xFFE0F2FE), s * 0.092f, gc, style = Stroke(s * 0.013f))
            drawCircle(Color.White, s * 0.015f, Offset(gc.x - s * 0.03f, gc.y - s * 0.03f))
            drawCircle(Color.White, s * 0.012f, Offset(gc.x + s * 0.03f, gc.y - s * 0.01f))
            drawCircle(Color(0xFFA7F3D0), s * 0.014f * pulse, Offset(gc.x, gc.y + s * 0.02f))
            return true
        }
    }
    return false
}
