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

internal fun DrawScope.drawHeartShape(
    center: Offset,
    radius: Float,
    color: Color,
    outlineColor: Color? = null,
    outlineWidth: Float = 0f
) {
    val path = Path().apply {
        moveTo(center.x, center.y + radius * 0.92f)
        cubicTo(
            center.x - radius * 1.15f, center.y + radius * 0.15f,
            center.x - radius * 1.05f, center.y - radius * 0.85f,
            center.x, center.y - radius * 0.25f
        )
        cubicTo(
            center.x + radius * 1.05f, center.y - radius * 0.85f,
            center.x + radius * 1.15f, center.y + radius * 0.15f,
            center.x, center.y + radius * 0.92f
        )
        close()
    }
    drawPath(path, color)
    if (outlineColor != null && outlineWidth > 0f) {
        drawPath(path, outlineColor, style = Stroke(outlineWidth, join = StrokeJoin.Round))
    }
}

/**
 * Renders UK seasonal front accessories (Headgear, Eyewear, Neckwear).
 * Returns true if the accessory ID was handled.
 */
internal fun DrawScope.drawSeasonalFrontAccessory(
    accessoryId: String,
    a: FrogAnchors,
    anim: FrogAnimationState
): Boolean {
    val cx = a.x(0.50f)
    val s = a.s
    val phase = anim.sparklePhase
    val pulse = 0.85f + 0.15f * sin(phase * 2.4f)

    when (accessoryId) {
        // ==================== VALENTINE'S DAY ====================
        "head_cupid_heart_crown" -> {
            val baseY = a.headTopY + s * 0.015f
            val goldDark = Color(0xFF92400E)
            // Rose-gold curved headband
            drawArc(
                color = Color(0xFFF4A261),
                startAngle = 195f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(cx - s * 0.19f, baseY - s * 0.09f),
                size = Size(s * 0.38f, s * 0.22f),
                style = Stroke(s * 0.022f, cap = StrokeCap.Round)
            )
            drawArc(
                color = Color(0xFFFFD166),
                startAngle = 205f,
                sweepAngle = 130f,
                useCenter = false,
                topLeft = Offset(cx - s * 0.19f, baseY - s * 0.09f),
                size = Size(s * 0.38f, s * 0.22f),
                style = Stroke(s * 0.010f, cap = StrokeCap.Round)
            )
            // Flanking rosy hearts + tall ruby centre heart
            drawHeartShape(Offset(cx - s * 0.11f, baseY - s * 0.07f), s * 0.042f, Color(0xFFFF5C8A), Color(0xFF880E4F), s * 0.010f)
            drawHeartShape(Offset(cx + s * 0.11f, baseY - s * 0.07f), s * 0.042f, Color(0xFFFF5C8A), Color(0xFF880E4F), s * 0.010f)
            drawHeartShape(Offset(cx, baseY - s * 0.11f), s * 0.062f * pulse, Color(0xFFE11D48), goldDark, s * 0.012f)
            drawCircle(Color.White.copy(alpha = 0.85f), s * 0.013f, Offset(cx - s * 0.018f, baseY - s * 0.125f))
            return true
        }

        // ==================== EASTER SPRING ====================
        "head_easter_bunny_ears" -> {
            val baseY = a.headTopY + s * 0.01f
            val earSway = sin(anim.capeWave) * 5f
            // Left upright fluffy bunny ear
            rotate(degrees = -14f + earSway, pivot = Offset(cx - s * 0.08f, baseY)) {
                drawOval(Color(0xFFFFFBF5), Offset(cx - s * 0.145f, baseY - s * 0.27f), Size(s * 0.11f, s * 0.27f))
                drawOval(Color(0xFFFFB3C6), Offset(cx - s * 0.122f, baseY - s * 0.23f), Size(s * 0.064f, s * 0.19f))
                drawOval(Color(0xFF94A3B8), Offset(cx - s * 0.145f, baseY - s * 0.27f), Size(s * 0.11f, s * 0.27f), style = Stroke(s * 0.013f))
            }
            // Right playful floppy bunny ear
            rotate(degrees = 18f - earSway, pivot = Offset(cx + s * 0.08f, baseY)) {
                drawOval(Color(0xFFFFFBF5), Offset(cx + s * 0.035f, baseY - s * 0.25f), Size(s * 0.11f, s * 0.25f))
                drawOval(Color(0xFFFFB3C6), Offset(cx + s * 0.058f, baseY - s * 0.21f), Size(s * 0.064f, s * 0.17f))
                drawOval(Color(0xFF94A3B8), Offset(cx + s * 0.035f, baseY - s * 0.25f), Size(s * 0.11f, s * 0.25f), style = Stroke(s * 0.013f))
            }
            // Pastel lavender ribbon & yellow daisy at base
            drawRoundRect(Color(0xFFC4B5FD), Offset(cx - s * 0.13f, baseY - s * 0.025f), Size(s * 0.26f, s * 0.045f), CornerRadius(s * 0.02f))
            drawCircle(Color(0xFFFFD166), s * 0.026f, Offset(cx, baseY - s * 0.005f))
            return true
        }

        "neck_spring_ribbon" -> {
            val ny = a.neckY
            val ribbonOutline = Color(0xFF4C1D95)
            // Pastel mint collar band
            drawArc(
                color = Color(0xFF6EE7B7),
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(cx - s * 0.20f, ny - s * 0.09f),
                size = Size(s * 0.40f, s * 0.14f),
                style = Stroke(s * 0.030f, cap = StrokeCap.Round)
            )
            // Spring bow loops
            listOf(-1f, 1f).forEach { dir ->
                drawOval(
                    color = Color(0xFFC4B5FD),
                    topLeft = Offset(cx + (if (dir < 0) -s * 0.11f else s * 0.01f), ny + s * 0.01f),
                    size = Size(s * 0.10f, s * 0.068f)
                )
                drawOval(
                    color = ribbonOutline,
                    topLeft = Offset(cx + (if (dir < 0) -s * 0.11f else s * 0.01f), ny + s * 0.01f),
                    size = Size(s * 0.10f, s * 0.068f),
                    style = Stroke(s * 0.010f)
                )
            }
            // Bright daffodil blossom centre
            val flowerC = Offset(cx, ny + s * 0.045f)
            for (i in 0 until 6) {
                val ang = i * (PI / 3.0)
                drawCircle(
                    color = Color(0xFFFFE66D),
                    radius = s * 0.022f,
                    center = Offset(flowerC.x + cos(ang).toFloat() * s * 0.024f, flowerC.y + sin(ang).toFloat() * s * 0.024f)
                )
            }
            drawCircle(Color(0xFFF59E0B), s * 0.020f, flowerC)
            return true
        }

        // ==================== HEART-AVERSARY (END OF JUNE) ====================
        "head_heart_aversary_tiara" -> {
            val baseY = a.headTopY + s * 0.015f
            val goldRim = Color(0xFF92400E)
            // Radiant golden tiara arch
            val arch = Path().apply {
                moveTo(cx - s * 0.19f, baseY + s * 0.01f)
                lineTo(cx - s * 0.14f, baseY - s * 0.09f)
                lineTo(cx - s * 0.06f, baseY - s * 0.04f)
                lineTo(cx, baseY - s * 0.14f)
                lineTo(cx + s * 0.06f, baseY - s * 0.04f)
                lineTo(cx + s * 0.14f, baseY - s * 0.09f)
                lineTo(cx + s * 0.19f, baseY + s * 0.01f)
                close()
            }
            drawPath(
                path = arch,
                brush = Brush.verticalGradient(listOf(Color(0xFFFFF3B0), Color(0xFFFFB703), Color(0xFFD97706)))
            )
            drawPath(arch, goldRim, style = Stroke(s * 0.012f, join = StrokeJoin.Round))
            // Interlocking twin Heart-aversary hearts at crown peak
            drawHeartShape(Offset(cx - s * 0.026f, baseY - s * 0.105f), s * 0.044f * pulse, Color(0xFFE63973), Color(0xFF880E4F), s * 0.009f)
            drawHeartShape(Offset(cx + s * 0.026f, baseY - s * 0.105f), s * 0.044f * pulse, Color(0xFFFF6B9D), Color(0xFF880E4F), s * 0.009f)
            // Sparkling turquoise side gems
            drawCircle(Color(0xFF2DD4BF), s * 0.018f, Offset(cx - s * 0.12f, baseY - s * 0.055f))
            drawCircle(Color(0xFF2DD4BF), s * 0.018f, Offset(cx + s * 0.12f, baseY - s * 0.055f))
            drawMiniStar(cx, baseY - s * 0.165f, s * 0.024f * pulse, Color(0xFFFFF8DC))
            return true
        }

        "eye_heart_aversary_glitter" -> {
            val ey = a.eyeY
            val ex = a.eyeSpreadX
            val leftC = Offset(cx - ex, ey)
            val rightC = Offset(cx + ex, ey)
            // Golden bridge
            drawLine(Color(0xFFFFB703), Offset(leftC.x + s * 0.07f, ey - s * 0.01f), Offset(rightC.x - s * 0.07f, ey - s * 0.01f), s * 0.018f, StrokeCap.Round)
            // Twin glitter coral-pink heart lenses with gold frames
            listOf(leftC, rightC).forEach { c ->
                drawHeartShape(c, s * 0.092f, Color(0xFFFFB703), Color(0xFF92400E), s * 0.012f)
                drawHeartShape(c, s * 0.074f, Color(0xFFE63973).copy(alpha = 0.84f))
                drawMiniStar(c.x - s * 0.022f, c.y - s * 0.020f, s * 0.020f * pulse, Color(0xFFFFF8DC))
            }
            return true
        }

        // ==================== HALLOWEEN ====================
        "head_pumpkin_witch_hat" -> {
            val baseY = a.headTopY + s * 0.02f
            val darkPurple = Color(0xFF1E1033)
            // Wide curving witch brim
            drawOval(
                brush = Brush.horizontalGradient(listOf(Color(0xFF3B1D60), Color(0xFF4C1D95), Color(0xFF2E1065))),
                topLeft = Offset(cx - s * 0.28f, baseY - s * 0.045f),
                size = Size(s * 0.56f, s * 0.095f)
            )
            drawOval(darkPurple, Offset(cx - s * 0.28f, baseY - s * 0.045f), Size(s * 0.56f, s * 0.095f), style = Stroke(s * 0.014f))
            // Bent pointed witch cone
            val cone = Path().apply {
                moveTo(cx - s * 0.16f, baseY - s * 0.01f)
                quadraticTo(cx - s * 0.08f, baseY - s * 0.20f, cx + s * 0.08f, baseY - s * 0.27f)
                quadraticTo(cx + s * 0.06f, baseY - s * 0.14f, cx + s * 0.16f, baseY - s * 0.01f)
                close()
            }
            drawPath(cone, Brush.verticalGradient(listOf(Color(0xFF5B21B6), Color(0xFF2E1065))))
            drawPath(cone, darkPurple, style = Stroke(s * 0.014f, join = StrokeJoin.Round))
            // Pumpkin-orange hatband & golden buckle
            drawRoundRect(Color(0xFFFF7A00), Offset(cx - s * 0.155f, baseY - s * 0.055f), Size(s * 0.31f, s * 0.042f), CornerRadius(s * 0.015f))
            drawRoundRect(Color(0xFFFFD166), Offset(cx - s * 0.042f, baseY - s * 0.062f), Size(s * 0.084f, s * 0.056f), CornerRadius(s * 0.012f), style = Stroke(s * 0.014f))
            return true
        }

        // ==================== CHRISTMAS ====================
        "head_santa_frog_hat" -> {
            val baseY = a.headTopY + s * 0.02f
            val crimsonDark = Color(0xFF7F1D1D)
            // Slouchy crimson velvet Santa cone drooping to the right
            val hatBody = Path().apply {
                moveTo(cx - s * 0.19f, baseY - s * 0.01f)
                cubicTo(cx - s * 0.14f, baseY - s * 0.25f, cx + s * 0.10f, baseY - s * 0.26f, cx + s * 0.25f, baseY - s * 0.09f)
                quadraticTo(cx + s * 0.18f, baseY - s * 0.02f, cx + s * 0.16f, baseY - s * 0.01f)
                close()
            }
            drawPath(
                path = hatBody,
                brush = Brush.verticalGradient(listOf(Color(0xFFEF4444), Color(0xFFDC2626), Color(0xFFB91C1C)))
            )
            drawPath(hatBody, crimsonDark, style = Stroke(s * 0.014f, join = StrokeJoin.Round))
            // Fluffy snow-white brim
            drawRoundRect(Color(0xFFFFFBF5), Offset(cx - s * 0.22f, baseY - s * 0.048f), Size(s * 0.44f, s * 0.072f), CornerRadius(s * 0.036f))
            drawRoundRect(Color(0xFFCBD5E1), Offset(cx - s * 0.22f, baseY - s * 0.048f), Size(s * 0.44f, s * 0.072f), CornerRadius(s * 0.036f), style = Stroke(s * 0.012f))
            // Fluffy pom-pom bobble at drooping tip
            drawCircle(Color(0xFFFFFBF5), s * 0.048f, Offset(cx + s * 0.26f, baseY - s * 0.075f))
            drawCircle(Color(0xFFCBD5E1), s * 0.048f, Offset(cx + s * 0.26f, baseY - s * 0.075f), style = Stroke(s * 0.011f))
            return true
        }

        "neck_holly_bell_scarf" -> {
            val ny = a.neckY
            val pineDark = Color(0xFF064E3B)
            // Evergreen knitted wrap around neck
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(Color(0xFF15803D), Color(0xFF16A34A), Color(0xFF15803D))),
                topLeft = Offset(cx - s * 0.21f, ny - s * 0.01f),
                size = Size(s * 0.42f, s * 0.078f),
                cornerRadius = CornerRadius(s * 0.038f)
            )
            drawRoundRect(pineDark, Offset(cx - s * 0.21f, ny - s * 0.01f), Size(s * 0.42f, s * 0.078f), CornerRadius(s * 0.038f), style = Stroke(s * 0.012f))
            // Crimson scarf tail with gold stripe
            drawRoundRect(Color(0xFFDC2626), Offset(cx + s * 0.08f, ny + s * 0.05f), Size(s * 0.085f, s * 0.115f), CornerRadius(s * 0.022f))
            drawLine(Color(0xFFFFD166), Offset(cx + s * 0.085f, ny + s * 0.13f), Offset(cx + s * 0.16f, ny + s * 0.13f), s * 0.016f)
            drawRoundRect(Color(0xFF7F1D1D), Offset(cx + s * 0.08f, ny + s * 0.05f), Size(s * 0.085f, s * 0.115f), CornerRadius(s * 0.022f), style = Stroke(s * 0.010f))
            // Golden jingle bell & holly berries at centre
            drawCircle(Color(0xFFFFD166), s * 0.032f, Offset(cx, ny + s * 0.048f))
            drawCircle(Color(0xFF92400E), s * 0.032f, Offset(cx, ny + s * 0.048f), style = Stroke(s * 0.010f))
            drawCircle(Color(0xFFDC2626), s * 0.015f, Offset(cx - s * 0.042f, ny + s * 0.022f))
            drawCircle(Color(0xFFDC2626), s * 0.015f, Offset(cx - s * 0.062f, ny + s * 0.036f))
            return true
        }
    }
    return drawGlobalSeasonalFrontAccessory(accessoryId, a, anim)
}

/**
 * Renders UK seasonal Back Gear accessories. Returns true if handled.
 */
internal fun DrawScope.drawSeasonalBackAccessory(
    accessoryId: String,
    a: FrogAnchors,
    anim: FrogAnimationState
): Boolean {
    val cx = a.x(0.50f)
    val s = a.s
    val by = a.backCenterY - s * 0.02f
    val flapDeg = anim.wingFlap * 12f
    val flapScaleX = 1f - kotlin.math.abs(anim.wingFlap) * 0.14f

    when (accessoryId) {
        "back_cupid_wings" -> {
            listOf(-1f, 1f).forEach { dir ->
                val pivot = Offset(cx + dir * s * 0.10f, by)
                rotate(degrees = dir * flapDeg, pivot = pivot) {
                    scale(scaleX = flapScaleX, scaleY = 1f, pivot = pivot) {
                        val wing = Path().apply {
                            moveTo(cx + dir * s * 0.09f, by)
                            cubicTo(cx + dir * s * 0.24f, by - s * 0.26f, cx + dir * s * 0.46f, by - s * 0.22f, cx + dir * s * 0.42f, by - s * 0.02f)
                            cubicTo(cx + dir * s * 0.36f, by + s * 0.14f, cx + dir * s * 0.22f, by + s * 0.16f, cx + dir * s * 0.09f, by + s * 0.06f)
                            close()
                        }
                        drawPath(
                            path = wing,
                            brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFFFE4EE), Color(0xFFFFB3C6)))
                        )
                        drawPath(wing, Color(0xFFDB2777).copy(alpha = 0.65f), style = Stroke(s * 0.013f, join = StrokeJoin.Round))
                        // Soft feather scallops
                        drawLine(Color(0xFFF472B6).copy(alpha = 0.5f), Offset(cx + dir * s * 0.16f, by - s * 0.06f), Offset(cx + dir * s * 0.36f, by - s * 0.12f), s * 0.010f, StrokeCap.Round)
                        drawLine(Color(0xFFF472B6).copy(alpha = 0.5f), Offset(cx + dir * s * 0.15f, by + s * 0.02f), Offset(cx + dir * s * 0.33f, by + s * 0.03f), s * 0.010f, StrokeCap.Round)
                    }
                }
            }
            return true
        }

        "back_spooky_bat_wings" -> {
            listOf(-1f, 1f).forEach { dir ->
                val pivot = Offset(cx + dir * s * 0.10f, by)
                rotate(degrees = dir * (flapDeg * 1.25f), pivot = pivot) {
                    scale(scaleX = flapScaleX, scaleY = 1f, pivot = pivot) {
                        val wing = Path().apply {
                            moveTo(cx + dir * s * 0.09f, by - s * 0.02f)
                            lineTo(cx + dir * s * 0.34f, by - s * 0.22f)
                            lineTo(cx + dir * s * 0.46f, by - s * 0.06f)
                            quadraticTo(cx + dir * s * 0.36f, by + s * 0.01f, cx + dir * s * 0.36f, by + s * 0.12f)
                            quadraticTo(cx + dir * s * 0.26f, by + s * 0.05f, cx + dir * s * 0.22f, by + s * 0.14f)
                            quadraticTo(cx + dir * s * 0.15f, by + s * 0.06f, cx + dir * s * 0.09f, by + s * 0.08f)
                            close()
                        }
                        drawPath(
                            path = wing,
                            brush = Brush.verticalGradient(listOf(Color(0xFF4C1D95), Color(0xFF2E1065), Color(0xFF1E1033)))
                        )
                        drawPath(wing, Color(0xFFFF9248).copy(alpha = 0.72f), style = Stroke(s * 0.013f, join = StrokeJoin.Round))
                    }
                }
            }
            return true
        }
    }
    return drawGlobalSeasonalBackAccessory(accessoryId, a, anim)
}

/**
 * Renders UK seasonal Held Items snapped to the frog's front hand. Returns true if handled.
 */
internal fun DrawScope.drawSeasonalHeldAccessory(
    accessoryId: String,
    a: FrogAnchors,
    anim: FrogAnimationState
): Boolean {
    val hx = a.heldHandX
    val hy = a.heldHandY
    val s = a.s
    val phase = anim.sparklePhase

    when (accessoryId) {
        "held_rose_bouquet" -> {
            // Wrapped kraft cone & stems
            val cone = Path().apply {
                moveTo(hx - s * 0.02f, hy + s * 0.06f)
                lineTo(hx - s * 0.08f, hy - s * 0.07f)
                lineTo(hx + s * 0.08f, hy - s * 0.07f)
                close()
            }
            drawPath(cone, Color(0xFFFFD6E8))
            drawPath(cone, Color(0xFFBE185D), style = Stroke(s * 0.010f))
            // 3 velvet red roses
            listOf(Offset(-0.045f, -0.095f), Offset(0.045f, -0.095f), Offset(0f, -0.125f)).forEach { off ->
                val rc = Offset(hx + off.x * s, hy + off.y * s)
                drawCircle(Color(0xFFE11D48), s * 0.042f, rc)
                drawCircle(Color(0xFF881337), s * 0.042f, rc, style = Stroke(s * 0.010f))
                drawCircle(Color(0xFFFF99AC), s * 0.016f, Offset(rc.x - s * 0.010f, rc.y - s * 0.010f))
            }
            return true
        }

        "held_easter_egg_basket" -> {
            // Curved wicker handle
            drawArc(
                color = Color(0xFF92400E),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(hx - s * 0.085f, hy - s * 0.14f),
                size = Size(s * 0.17f, s * 0.15f),
                style = Stroke(s * 0.016f, cap = StrokeCap.Round)
            )
            // Pastel painted Easter eggs peeking out
            drawOval(Color(0xFFFF99C8), Offset(hx - s * 0.075f, hy - s * 0.085f), Size(s * 0.062f, s * 0.082f))
            drawOval(Color(0xFFA9DEF9), Offset(hx + s * 0.012f, hy - s * 0.085f), Size(s * 0.062f, s * 0.082f))
            drawOval(Color(0xFFFCF6BD), Offset(hx - s * 0.032f, hy - s * 0.105f), Size(s * 0.066f, s * 0.086f))
            // Woven basket body
            drawRoundRect(Color(0xFFD97706), Offset(hx - s * 0.095f, hy - s * 0.03f), Size(s * 0.19f, s * 0.11f), CornerRadius(s * 0.035f))
            drawRoundRect(Color(0xFF78350F), Offset(hx - s * 0.095f, hy - s * 0.03f), Size(s * 0.19f, s * 0.11f), CornerRadius(s * 0.035f), style = Stroke(s * 0.012f))
            drawLine(Color(0xFFF59E0B), Offset(hx - s * 0.08f, hy + s * 0.025f), Offset(hx + s * 0.08f, hy + s * 0.025f), s * 0.012f)
            return true
        }

        "held_heart_balloon" -> {
            val bobY = sin(phase * 2.2f) * s * 0.022f
            val balloonC = Offset(hx + s * 0.03f, hy - s * 0.22f + bobY)
            // Curving golden ribbon string
            val stringPath = Path().apply {
                moveTo(hx, hy + s * 0.02f)
                quadraticTo(hx - s * 0.03f, hy - s * 0.09f, balloonC.x, balloonC.y + s * 0.09f)
            }
            drawPath(stringPath, Color(0xFFFFB703), style = Stroke(s * 0.012f, cap = StrokeCap.Round))
            // Radiant Heart-aversary balloon
            drawHeartShape(balloonC, s * 0.105f, Color(0xFFE63973), Color(0xFFFFD166), s * 0.014f)
            drawHeartShape(Offset(balloonC.x, balloonC.y + s * 0.005f), s * 0.052f, Color(0xFFFFB703).copy(alpha = 0.85f))
            drawCircle(Color.White.copy(alpha = 0.85f), s * 0.018f, Offset(balloonC.x - s * 0.036f, balloonC.y - s * 0.032f))
            return true
        }

        "held_jack_lantern" -> {
            // Handle
            drawArc(
                color = Color(0xFF1E293B),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(hx - s * 0.075f, hy - s * 0.10f),
                size = Size(s * 0.15f, s * 0.12f),
                style = Stroke(s * 0.015f, cap = StrokeCap.Round)
            )
            // Glowing orange pumpkin body
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFB703), Color(0xFFFF7A00), Color(0xFFC2410C)),
                    center = Offset(hx, hy + s * 0.02f),
                    radius = s * 0.11f
                ),
                topLeft = Offset(hx - s * 0.095f, hy - s * 0.035f),
                size = Size(s * 0.19f, s * 0.145f)
            )
            drawOval(Color(0xFF7C2D12), Offset(hx - s * 0.095f, hy - s * 0.035f), Size(s * 0.19f, s * 0.145f), style = Stroke(s * 0.012f))
            // Friendly glowing eyes & cheeky grin
            drawCircle(Color(0xFFFFF3B0), s * 0.018f, Offset(hx - s * 0.034f, hy + s * 0.018f))
            drawCircle(Color(0xFFFFF3B0), s * 0.018f, Offset(hx + s * 0.034f, hy + s * 0.018f))
            drawArc(
                color = Color(0xFFFFF3B0),
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(hx - s * 0.045f, hy + s * 0.028f),
                size = Size(s * 0.090f, s * 0.048f),
                style = Stroke(s * 0.014f, cap = StrokeCap.Round)
            )
            return true
        }

        "held_candy_cane" -> {
            // Classic hooked red-and-white peppermint candy cane
            val canePath = Path().apply {
                moveTo(hx - s * 0.015f, hy + s * 0.08f)
                lineTo(hx - s * 0.015f, hy - s * 0.13f)
                cubicTo(hx - s * 0.015f, hy - s * 0.22f, hx + s * 0.105f, hy - s * 0.22f, hx + s * 0.105f, hy - s * 0.135f)
            }
            drawPath(canePath, Color(0xFF991B1B), style = Stroke(s * 0.056f, cap = StrokeCap.Round))
            drawPath(canePath, Color(0xFFFFFBF5), style = Stroke(s * 0.040f, cap = StrokeCap.Round))
            // Peppermint red stripes
            listOf(0.04f, -0.02f, -0.08f, -0.14f).forEach { dy ->
                drawLine(Color(0xFFDC2626), Offset(hx - s * 0.032f, hy + dy * s), Offset(hx + s * 0.004f, hy + (dy - 0.02f) * s), s * 0.018f, StrokeCap.Round)
            }
            drawCircle(Color(0xFFDC2626), s * 0.016f, Offset(hx + s * 0.045f, hy - s * 0.195f))
            drawCircle(Color(0xFFDC2626), s * 0.016f, Offset(hx + s * 0.098f, hy - s * 0.150f))
            // Little green festive bow
            drawCircle(Color(0xFF16A34A), s * 0.022f, Offset(hx - s * 0.015f, hy - s * 0.035f))
            drawCircle(Color(0xFFFFD166), s * 0.010f, Offset(hx - s * 0.015f, hy - s * 0.035f))
            return true
        }
    }
    return drawGlobalSeasonalHeldAccessory(accessoryId, a, anim)
}
