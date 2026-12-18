package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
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
 * Renders highly detailed, animated Back Gear accessories (Backpack, Butterfly Wings,
 * Billowing Hero Cape, Flickering Rocket Jetpack, Beating Emerald Dragon Wings).
 */
internal fun DrawScope.drawBackAccessory(
    accessoryId: String,
    a: FrogAnchors,
    anim: FrogAnimationState
) {
    val cx = a.x(0.50f)
    val s = a.s
    val wave = anim.capeWave
    val phase = anim.sparklePhase

    when (accessoryId) {
        "back_leaf_pack" -> {
            val by = a.backCenterY
            val packDark = Color(0xFF14532D)
            val packRect = Rect(cx - s * 0.295f, by - s * 0.115f, cx + s * 0.295f, by + s * 0.145f)
            // Side pockets peeking out
            drawRoundRect(Color(0xFF15803D), Offset(packRect.left - s * 0.025f, by - s * 0.02f), Size(s * 0.06f, s * 0.11f), CornerRadius(s * 0.024f))
            drawRoundRect(Color(0xFF15803D), Offset(packRect.right - s * 0.035f, by - s * 0.02f), Size(s * 0.06f, s * 0.11f), CornerRadius(s * 0.024f))
            drawRoundRect(packDark, Offset(packRect.left - s * 0.025f, by - s * 0.02f), Size(s * 0.06f, s * 0.11f), CornerRadius(s * 0.024f), style = Stroke(s * 0.012f))
            drawRoundRect(packDark, Offset(packRect.right - s * 0.035f, by - s * 0.02f), Size(s * 0.06f, s * 0.11f), CornerRadius(s * 0.024f), style = Stroke(s * 0.012f))

            // Main stitched satchel body
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF22C55E), Color(0xFF15803D), packDark), startY = packRect.top, endY = packRect.bottom),
                topLeft = packRect.topLeft,
                size = packRect.size,
                cornerRadius = CornerRadius(s * 0.085f)
            )
            drawRoundRect(Color(0xFF86EFAC), Offset(packRect.left + s * 0.018f, packRect.top + s * 0.018f), Size(packRect.width - s * 0.036f, packRect.height - s * 0.036f), CornerRadius(s * 0.07f), style = Stroke(s * 0.008f))
            drawRoundRect(packDark, packRect.topLeft, packRect.size, CornerRadius(s * 0.085f), style = Stroke(s * 0.016f))

            // Wooden adventure buckles on straps
            listOf(-0.23f, 0.23f).forEach { sx ->
                drawCircle(Color(0xFFD97706), s * 0.022f, Offset(cx + sx * s, by - s * 0.03f))
                drawCircle(Color(0xFF78350F), s * 0.022f, Offset(cx + sx * s, by - s * 0.03f), style = Stroke(s * 0.008f))
            }

            // Bouncy adventure leaf sprig tucked behind backpack
            val leafSway = sin(wave) * 8f
            rotate(degrees = leafSway, pivot = Offset(cx + s * 0.22f, by - s * 0.11f)) {
                val sprig = Path().apply {
                    moveTo(cx + s * 0.22f, by - s * 0.11f)
                    quadraticTo(cx + s * 0.30f, by - s * 0.21f, cx + s * 0.34f, by - s * 0.13f)
                    quadraticTo(cx + s * 0.28f, by - s * 0.09f, cx + s * 0.22f, by - s * 0.11f)
                    close()
                }
                drawPath(sprig, Color(0xFF4ADE80))
                drawPath(sprig, packDark, style = Stroke(s * 0.011f))
            }
        }

        "back_butterfly_wings" -> {
            val by = a.backCenterY - s * 0.02f
            val outline = Color(0xFF4C1D95)
            // Graceful animated wing flutter (both horizontal perspective squeeze + subtle flap angle!)
            val flapDeg = anim.wingFlap * 11f
            val flapScaleX = 1f - kotlin.math.abs(anim.wingFlap) * 0.16f

            listOf(-1f, 1f).forEach { dir ->
                val pivot = Offset(cx + dir * s * 0.10f, by)
                rotate(degrees = dir * flapDeg, pivot = pivot) {
                    scale(scaleX = flapScaleX, scaleY = 1f, pivot = pivot) {
                        // Upper butterfly wing with scalloped organic silhouette
                        val upper = Path().apply {
                            moveTo(cx + dir * s * 0.10f, by - s * 0.02f)
                            cubicTo(cx + dir * s * 0.24f, by - s * 0.27f, cx + dir * s * 0.48f, by - s * 0.25f, cx + dir * s * 0.45f, by - s * 0.07f)
                            cubicTo(cx + dir * s * 0.43f, by + s * 0.03f, cx + dir * s * 0.24f, by + s * 0.03f, cx + dir * s * 0.10f, by + s * 0.01f)
                            close()
                        }
                        drawPath(
                            path = upper,
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFFF5D0FE), Color(0xFFA78BFA), Color(0xFF7C3AED)),
                                center = Offset(cx + dir * s * 0.30f, by - s * 0.11f),
                                radius = s * 0.26f
                            )
                        )
                        // Lower amber-gold scalloped wing
                        val lower = Path().apply {
                            moveTo(cx + dir * s * 0.11f, by + s * 0.01f)
                            cubicTo(cx + dir * s * 0.34f, by - s * 0.02f, cx + dir * s * 0.41f, by + s * 0.15f, cx + dir * s * 0.30f, by + s * 0.18f)
                            cubicTo(cx + dir * s * 0.20f, by + s * 0.20f, cx + dir * s * 0.13f, by + s * 0.10f, cx + dir * s * 0.11f, by + s * 0.01f)
                            close()
                        }
                        drawPath(
                            path = lower,
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFFFEF08A), Color(0xFFFFB703), Color(0xFFEA580C)),
                                center = Offset(cx + dir * s * 0.25f, by + s * 0.08f),
                                radius = s * 0.18f
                            )
                        )
                        // Delicate wing veins
                        drawLine(outline.copy(alpha = 0.45f), Offset(cx + dir * s * 0.12f, by - s * 0.02f), Offset(cx + dir * s * 0.39f, by - s * 0.14f), s * 0.008f)
                        drawLine(outline.copy(alpha = 0.45f), Offset(cx + dir * s * 0.12f, by), Offset(cx + dir * s * 0.34f, by + s * 0.09f), s * 0.008f)

                        // Glowing iridescent wing eye-spots
                        drawCircle(Color(0xFFFFE57F), s * 0.040f, Offset(cx + dir * s * 0.33f, by - s * 0.115f))
                        drawCircle(Color(0xFFEC4899), s * 0.022f, Offset(cx + dir * s * 0.33f, by - s * 0.115f))
                        drawCircle(Color.White.copy(alpha = 0.90f), s * 0.011f, Offset(cx + dir * s * 0.32f, by - s * 0.125f))
                        drawCircle(Color.White.copy(alpha = 0.78f), s * 0.018f, Offset(cx + dir * s * 0.27f, by + s * 0.095f))

                        drawPath(upper, outline, style = Stroke(s * 0.014f, join = StrokeJoin.Round))
                        drawPath(lower, outline, style = Stroke(s * 0.013f, join = StrokeJoin.Round))
                    }
                }
            }
        }

        "back_hero_cape" -> {
            val by = a.backCenterY
            // Dynamic animated wind billow along the bottom hem of the cape!
            val billowL = sin(wave) * s * 0.032f
            val billowR = cos(wave) * s * 0.032f
            val billowMid = sin(wave + 1.2f) * s * 0.020f

            // Inner golden lining peeking along bottom edge
            val lining = Path().apply {
                moveTo(cx - s * 0.20f, by - s * 0.13f)
                lineTo(cx + s * 0.20f, by - s * 0.13f)
                quadraticTo(cx + s * 0.30f + billowR * 0.5f, by + s * 0.06f, cx + s * 0.36f + billowR, by + s * 0.215f)
                quadraticTo(cx, by + s * 0.285f + billowMid, cx - s * 0.36f + billowL, by + s * 0.215f)
                quadraticTo(cx - s * 0.30f + billowL * 0.5f, by + s * 0.06f, cx - s * 0.20f, by - s * 0.13f)
                close()
            }
            drawPath(lining, Color(0xFFFFCA3A))

            // Main flowing crimson hero cape
            val cape = Path().apply {
                moveTo(cx - s * 0.205f, by - s * 0.135f)
                lineTo(cx + s * 0.205f, by - s * 0.135f)
                quadraticTo(cx + s * 0.29f + billowR * 0.5f, by + s * 0.05f, cx + s * 0.345f + billowR, by + s * 0.195f)
                quadraticTo(cx + s * 0.14f, by + s * 0.255f + billowMid, cx, by + s * 0.235f - billowMid * 0.6f)
                quadraticTo(cx - s * 0.14f, by + s * 0.255f - billowMid, cx - s * 0.345f + billowL, by + s * 0.195f)
                quadraticTo(cx - s * 0.29f + billowL * 0.5f, by + s * 0.05f, cx - s * 0.205f, by - s * 0.135f)
                close()
            }
            drawPath(
                path = cape,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFEF4444), Color(0xFFDC2626), Color(0xFF991B1B)),
                    startY = by - s * 0.14f,
                    endY = by + s * 0.26f
                )
            )
            // Flowing fold highlight lines
            drawLine(Color(0xFFFCA5A5).copy(alpha = 0.40f), Offset(cx - s * 0.16f, by - s * 0.08f), Offset(cx - s * 0.26f + billowL * 0.7f, by + s * 0.16f), s * 0.014f, StrokeCap.Round)
            drawLine(Color(0xFFFCA5A5).copy(alpha = 0.40f), Offset(cx + s * 0.16f, by - s * 0.08f), Offset(cx + s * 0.26f + billowR * 0.7f, by + s * 0.16f), s * 0.014f, StrokeCap.Round)
            drawPath(cape, Color(0xFF7F1D1D), style = Stroke(s * 0.015f, join = StrokeJoin.Round))
        }

        "back_jetpack" -> {
            val by = a.backCenterY
            val dark = Color(0xFF334155)
            // Central thruster connector bridge
            drawRoundRect(dark, Offset(cx - s * 0.20f, by - s * 0.05f), Size(s * 0.40f, s * 0.09f), CornerRadius(s * 0.03f))

            listOf(-1f to (cx - s * 0.26f), 1f to (cx + s * 0.17f)).forEach { (dir, rx) ->
                val centerX = rx + s * 0.045f
                // Animated flickering multi-layered rocket flames!
                val flicker = if (anim.isAnimated) 0.80f + 0.35f * sin(wave * 3.5f + dir) else 1f
                val outerFlame = Path().apply {
                    moveTo(rx + s * 0.008f, by + s * 0.115f)
                    quadraticTo(centerX - s * 0.02f, by + s * 0.18f, centerX, by + s * (0.14f + 0.115f * flicker))
                    quadraticTo(centerX + s * 0.02f, by + s * 0.18f, rx + s * 0.082f, by + s * 0.115f)
                    close()
                }
                val innerFlame = Path().apply {
                    moveTo(rx + s * 0.024f, by + s * 0.115f)
                    lineTo(centerX, by + s * (0.13f + 0.072f * flicker))
                    lineTo(rx + s * 0.066f, by + s * 0.115f)
                    close()
                }
                drawPath(outerFlame, Color(0xFFF97316))
                drawPath(innerFlame, Color(0xFFFEF08A))

                // Rising thruster spark particles
                if (anim.isAnimated) {
                    val spP = (phase + if (dir > 0) 0.5f else 0f) % 1f
                    drawCircle(
                        Color(0xFFFFE57F).copy(alpha = (1f - spP) * 0.85f),
                        s * 0.013f * (1f - spP * 0.4f),
                        Offset(centerX + sin(wave * 2f + dir) * s * 0.018f, by + s * (0.19f + spP * 0.08f))
                    )
                }

                // Exhaust nozzle bell
                drawRoundRect(Color(0xFF475569), Offset(rx + s * 0.010f, by + s * 0.095f), Size(s * 0.070f, s * 0.035f), CornerRadius(s * 0.010f))

                // Brushed-steel rocket canister with red nose cone & metallic sheen
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFF94A3B8), Color(0xFFF8FAFC), Color(0xFFCBD5E1), Color(0xFF64748B)),
                        startX = rx,
                        endX = rx + s * 0.090f
                    ),
                    topLeft = Offset(rx, by - s * 0.125f),
                    size = Size(s * 0.090f, s * 0.230f),
                    cornerRadius = CornerRadius(s * 0.044f)
                )
                // Red thruster cap
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFFF87171), Color(0xFFDC2626)), startY = by - s * 0.125f, endY = by - s * 0.060f),
                    topLeft = Offset(rx, by - s * 0.125f),
                    size = Size(s * 0.090f, s * 0.068f),
                    cornerRadius = CornerRadius(s * 0.036f)
                )
                // Pressure stripe + rivets
                drawLine(Color(0xFFFFCA3A), Offset(rx + s * 0.006f, by + s * 0.035f), Offset(rx + s * 0.084f, by + s * 0.035f), s * 0.018f)
                drawRoundRect(dark, Offset(rx, by - s * 0.125f), Size(s * 0.090f, s * 0.230f), CornerRadius(s * 0.044f), style = Stroke(s * 0.013f))
            }
        }

        "back_dragon_wings" -> {
            val by = a.backCenterY - s * 0.035f
            val wingDark = Color(0xFF065F46)
            val gold = Color(0xFFFFCA3A)
            val beatDeg = anim.wingFlap * 9.5f
            val beatScaleX = 1f - kotlin.math.abs(anim.wingFlap) * 0.12f

            listOf(-1f, 1f).forEach { dir ->
                val pivot = Offset(cx + dir * s * 0.12f, by)
                rotate(degrees = dir * beatDeg, pivot = pivot) {
                    scale(scaleX = beatScaleX, scaleY = 1f, pivot = pivot) {
                        val tip = Offset(cx + dir * s * 0.455f, by - s * 0.225f)
                        val mid = Offset(cx + dir * s * 0.405f, by + s * 0.055f)
                        val inner = Offset(cx + dir * s * 0.255f, by + s * 0.115f)
                        val wing = Path().apply {
                            moveTo(cx + dir * s * 0.12f, by - s * 0.02f)
                            quadraticTo(cx + dir * s * 0.28f, by - s * 0.18f, tip.x, tip.y)
                            quadraticTo(cx + dir * s * 0.44f, by - s * 0.07f, mid.x, mid.y)
                            quadraticTo(cx + dir * s * 0.33f, by - s * 0.01f, inner.x, inner.y)
                            quadraticTo(cx + dir * s * 0.18f, by + s * 0.06f, cx + dir * s * 0.12f, by + s * 0.04f)
                            close()
                        }
                        drawPath(
                            path = wing,
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFF6EE7B7), Color(0xFF10B981), Color(0xFF047857)),
                                start = tip,
                                end = pivot
                            )
                        )
                        // Sculpted dragon wing bone ribs
                        drawLine(wingDark, pivot, tip, s * 0.020f, StrokeCap.Round)
                        drawLine(wingDark, Offset(cx + dir * s * 0.28f, by - s * 0.12f), mid, s * 0.013f, StrokeCap.Round)
                        drawLine(wingDark, Offset(cx + dir * s * 0.24f, by - s * 0.08f), inner, s * 0.012f, StrokeCap.Round)
                        drawPath(wing, wingDark, style = Stroke(s * 0.016f, join = StrokeJoin.Round))

                        // Gleaming golden wing-tip talon claw
                        val claw = Path().apply {
                            moveTo(tip.x - dir * s * 0.018f, tip.y + s * 0.010f)
                            lineTo(tip.x + dir * s * 0.036f, tip.y - s * 0.040f)
                            lineTo(tip.x + dir * s * 0.016f, tip.y + s * 0.022f)
                            close()
                        }
                        drawPath(claw, gold)
                        drawPath(claw, Color(0xFF9A5B00), style = Stroke(s * 0.009f, join = StrokeJoin.Round))
                    }
                }
            }
        }

        "back_biolum_wings" -> {
            val by = a.backCenterY - s * 0.025f
            val flapDeg = anim.wingFlap * 12f
            val glowPulse = 0.72f + 0.28f * sin(phase * 2f * PI.toFloat())

            listOf(-1f, 1f).forEach { dir ->
                val pivot = Offset(cx + dir * s * 0.11f, by)
                rotate(degrees = dir * flapDeg, pivot = pivot) {
                    val wing = Path().apply {
                        moveTo(pivot.x, by - s * 0.01f)
                        cubicTo(
                            cx + dir * s * 0.28f, by - s * 0.24f,
                            cx + dir * s * 0.48f, by - s * 0.14f,
                            cx + dir * s * 0.42f, by + s * 0.02f
                        )
                        cubicTo(
                            cx + dir * s * 0.36f, by + s * 0.13f,
                            cx + dir * s * 0.20f, by + s * 0.10f,
                            pivot.x, by + s * 0.03f
                        )
                        close()
                    }
                    drawPath(
                        path = wing,
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFCCFBF1).copy(alpha = 0.90f),
                                Color(0xFF2DD4BF).copy(alpha = 0.72f),
                                Color(0xFF6366F1).copy(alpha = 0.65f)
                            ),
                            center = Offset(cx + dir * s * 0.30f, by - s * 0.06f),
                            radius = s * 0.28f
                        )
                    )
                    drawPath(wing, Color(0xFF99F6E4), style = Stroke(s * 0.014f, join = StrokeJoin.Round))
                    drawCircle(
                        color = Color(0xFFFEF08A).copy(alpha = 0.85f * glowPulse),
                        radius = s * 0.030f,
                        center = Offset(cx + dir * s * 0.33f, by - s * 0.07f)
                    )
                    drawCircle(
                        color = Color(0xFF5EEAD4).copy(alpha = 0.80f * glowPulse),
                        radius = s * 0.018f,
                        center = Offset(cx + dir * s * 0.26f, by + s * 0.04f)
                    )
                }
            }
        }
        else -> {
            if (!drawSeasonalBackAccessory(accessoryId, a, anim)) {
                drawPrestigeBackAccessory(accessoryId, a, anim)
            }
        }
    }
}

/**
 * Renders highly detailed, animated Held Items snapped neatly to the frog's front hand
 * (Swirl Lollipop, Rising-Bubbles Bubble Wand, Raindrop Leaf Umbrella, Knight's Sword,
 * Orbiting-Sparkle Star Magic Wand, Radiant Rainbow Sceptre).
 */
internal fun DrawScope.drawHeldAccessory(
    accessoryId: String,
    a: FrogAnchors,
    anim: FrogAnimationState
) {
    val s = a.s
    val hx = a.heldHandX
    val hy = a.heldHandY
    val wave = anim.capeWave
    val phase = anim.sparklePhase
    val heldTilt = sin(wave * 0.9f) * 5.5f

    rotate(degrees = heldTilt, pivot = Offset(hx, hy)) {
        when (accessoryId) {
            "held_lollipop" -> {
                // Shaded white paper stick
                drawLine(Color(0xFF94A3B8), Offset(hx, hy + s * 0.035f), Offset(hx + s * 0.062f, hy - s * 0.165f), s * 0.024f, StrokeCap.Round)
                drawLine(Color(0xFFF8FAFC), Offset(hx, hy + s * 0.035f), Offset(hx + s * 0.062f, hy - s * 0.165f), s * 0.015f, StrokeCap.Round)
                // Little candy wrapper bow tied under lollipop
                val bowPt = Offset(hx + s * 0.044f, hy - s * 0.105f)
                drawCircle(Color(0xFF38BDF8), s * 0.018f, Offset(bowPt.x - s * 0.018f, bowPt.y))
                drawCircle(Color(0xFF38BDF8), s * 0.018f, Offset(bowPt.x + s * 0.018f, bowPt.y))
                drawCircle(Color(0xFF0284C7), s * 0.012f, bowPt)

                val candyCenter = Offset(hx + s * 0.068f, hy - s * 0.195f)
                val candyR = s * 0.076f
                // Rainbow swirl base
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFF85A2), Color(0xFFEC4899), Color(0xFFBE185D)),
                        center = Offset(candyCenter.x - s * 0.02f, candyCenter.y - s * 0.02f),
                        radius = candyR * 1.25f
                    ),
                    radius = candyR,
                    center = candyCenter
                )
                // Animated rotating candy spiral arcs!
                rotate(degrees = phase * 360f * 0.25f, pivot = candyCenter) {
                    drawArc(Color(0xFFFFCA3A), 0f, 240f, false, Offset(candyCenter.x - s * 0.052f, candyCenter.y - s * 0.052f), Size(s * 0.104f, s * 0.104f), style = Stroke(s * 0.016f, cap = StrokeCap.Round))
                    drawArc(Color(0xFF38BDF8), 120f, 220f, false, Offset(candyCenter.x - s * 0.032f, candyCenter.y - s * 0.032f), Size(s * 0.064f, s * 0.064f), style = Stroke(s * 0.014f, cap = StrokeCap.Round))
                    drawArc(Color.White, 220f, 200f, false, Offset(candyCenter.x - s * 0.014f, candyCenter.y - s * 0.014f), Size(s * 0.028f, s * 0.028f), style = Stroke(s * 0.011f, cap = StrokeCap.Round))
                }
                // Sugar candy glossy sheen
                drawOval(Color.White.copy(alpha = 0.58f), Offset(candyCenter.x - s * 0.044f, candyCenter.y - s * 0.056f), Size(s * 0.042f, s * 0.022f))
                drawCircle(Color(0xFF9D174D), candyR, candyCenter, style = Stroke(s * 0.012f))
            }

            "held_bubble_wand" -> {
                // Translucent sky-blue bubble wand handle + soap hoop
                drawLine(Color(0xFF0369A1), Offset(hx, hy + s * 0.032f), Offset(hx + s * 0.052f, hy - s * 0.145f), s * 0.024f, StrokeCap.Round)
                drawLine(Color(0xFF38BDF8), Offset(hx, hy + s * 0.032f), Offset(hx + s * 0.052f, hy - s * 0.145f), s * 0.014f, StrokeCap.Round)
                val hoop = Offset(hx + s * 0.066f, hy - s * 0.185f)
                drawCircle(Color(0x55BAE6FD), s * 0.046f, hoop)
                drawCircle(Color(0xFF0284C7), s * 0.046f, hoop, style = Stroke(s * 0.017f))
                drawCircle(Color(0xFF7DD3FC), s * 0.046f, hoop, style = Stroke(s * 0.007f))

                // Continuously rising, drifting iridescent soap bubbles!
                val bubbles = listOf(
                    Triple(0.0f, 0.036f, Color(0xFFBAE6FD)),
                    Triple(0.35f, 0.028f, Color(0xFFDDD6FE)),
                    Triple(0.68f, 0.022f, Color(0xFFFBCFE8))
                )
                bubbles.forEachIndexed { idx, (offset, rFrac, tint) ->
                    val p = if (anim.isAnimated) (phase + offset) % 1f else (0.25f + idx * 0.25f)
                    val bx = hoop.x + s * (0.045f + p * 0.095f) + sin(wave + idx * 2f) * s * 0.016f
                    val by = hoop.y - s * (0.045f + p * 0.145f)
                    val alpha = if (anim.isAnimated) (1f - p * 0.72f) else 0.85f
                    val r = rFrac * s * (0.85f + p * 0.25f)
                    drawCircle(tint.copy(alpha = 0.50f * alpha), r, Offset(bx, by))
                    drawCircle(Color.White.copy(alpha = 0.78f * alpha), r, Offset(bx, by), style = Stroke(s * 0.008f))
                    drawCircle(Color.White.copy(alpha = 0.92f * alpha), r * 0.30f, Offset(bx - r * 0.32f, by - r * 0.32f))
                }
            }

            "held_leaf_umbrella" -> {
                val brown = Color(0xFF78350F)
                val woodLight = Color(0xFFB45309)
                // Curved J-hook wooden umbrella handle
                drawLine(brown, Offset(hx, hy + s * 0.035f), Offset(hx + s * 0.062f, hy - s * 0.225f), s * 0.024f, StrokeCap.Round)
                drawLine(woodLight, Offset(hx, hy + s * 0.035f), Offset(hx + s * 0.062f, hy - s * 0.225f), s * 0.011f, StrokeCap.Round)
                drawArc(brown, 0f, 170f, false, Offset(hx - s * 0.034f, hy + s * 0.015f), Size(s * 0.038f, s * 0.040f), style = Stroke(s * 0.018f, cap = StrokeCap.Round))

                // Sculpted tropical leaf umbrella canopy with gradient & ribs
                val canopyRect = Rect(hx - s * 0.098f, hy - s * 0.312f, hx + s * 0.218f, hy - s * 0.125f)
                drawArc(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF4ADE80), Color(0xFF16A34A), Color(0xFF14532D)),
                        center = Offset(hx + s * 0.055f, hy - s * 0.285f),
                        radius = s * 0.19f
                    ),
                    startAngle = 190f,
                    sweepAngle = 160f,
                    useCenter = true,
                    topLeft = canopyRect.topLeft,
                    size = canopyRect.size
                )
                // Leaf canopy ribs
                val apex = Offset(hx + s * 0.060f, hy - s * 0.305f)
                listOf(-0.10f, -0.02f, 0.06f, 0.14f).forEach { rx ->
                    drawLine(Color(0xFFBBF7D0).copy(alpha = 0.55f), apex, Offset(hx + rx * s, hy - s * 0.215f), s * 0.007f, StrokeCap.Round)
                }
                drawArc(Color(0xFF14532D), 190f, 160f, false, canopyRect.topLeft, canopyRect.size, style = Stroke(s * 0.015f))
                // Leaf tip finial
                drawCircle(Color(0xFF15803D), s * 0.015f, Offset(hx + s * 0.060f, hy - s * 0.315f))

                // Animated glistening raindrop dripping gently off canopy rim
                val dropP = if (anim.isAnimated) phase else 0.35f
                drawCircle(
                    Color(0xFF7DD3FC).copy(alpha = 0.85f * (1f - dropP * 0.6f)),
                    s * 0.013f,
                    Offset(hx + s * 0.195f, hy - s * 0.205f + dropP * s * 0.065f)
                )
            }

            "held_wooden_sword" -> {
                val bladeDark = Color(0xFF6B3E16)
                // Beveled dual-tone wooden blade
                val bladeLeft = Path().apply {
                    moveTo(hx + s * 0.008f, hy - s * 0.042f)
                    lineTo(hx + s * 0.095f, hy - s * 0.275f)
                    lineTo(hx + s * 0.060f, hy - s * 0.145f)
                    lineTo(hx + s * 0.028f, hy - s * 0.032f)
                    close()
                }
                val bladeRight = Path().apply {
                    moveTo(hx + s * 0.028f, hy - s * 0.032f)
                    lineTo(hx + s * 0.095f, hy - s * 0.275f)
                    lineTo(hx + s * 0.125f, hy - s * 0.228f)
                    lineTo(hx + s * 0.048f, hy - s * 0.022f)
                    close()
                }
                drawPath(bladeLeft, Color(0xFFF3C68F))
                drawPath(bladeRight, Color(0xFFC88A4B))
                drawPath(bladeLeft, bladeDark, style = Stroke(s * 0.012f, join = StrokeJoin.Round))
                drawPath(bladeRight, bladeDark, style = Stroke(s * 0.012f, join = StrokeJoin.Round))

                // Animated blade shine sparkle
                val glint = 0.55f + 0.45f * sin(phase * 2f * PI.toFloat())
                drawFourPointSparkle(Offset(hx + s * 0.088f, hy - s * 0.235f), s * 0.024f * glint, Color.White.copy(alpha = 0.85f))

                // Ornate golden crossguard with ruby stud & leather-wrapped hilt
                drawLine(Color(0xFF9A5B00), Offset(hx - s * 0.036f, hy - s * 0.058f), Offset(hx + s * 0.084f, hy - s * 0.008f), s * 0.034f, StrokeCap.Round)
                drawLine(Color(0xFFFFCA3A), Offset(hx - s * 0.036f, hy - s * 0.058f), Offset(hx + s * 0.084f, hy - s * 0.008f), s * 0.022f, StrokeCap.Round)
                drawLine(Color(0xFF7C2D12), Offset(hx - s * 0.002f, hy + s * 0.042f), Offset(hx + s * 0.025f, hy - s * 0.030f), s * 0.026f, StrokeCap.Round)
                // Ruby center gem + gold pommel
                drawCircle(Color(0xFFE11D48), s * 0.016f, Offset(hx + s * 0.024f, hy - s * 0.033f))
                drawCircle(Color(0xFFFFCA3A), s * 0.018f, Offset(hx - s * 0.004f, hy + s * 0.046f))
                drawCircle(Color(0xFF9A5B00), s * 0.018f, Offset(hx - s * 0.004f, hy + s * 0.046f), style = Stroke(s * 0.008f))
            }

            "held_magic_wand" -> {
                // Twisted amethyst & gold wand shaft
                drawLine(Color(0xFF4C1D95), Offset(hx, hy + s * 0.035f), Offset(hx + s * 0.082f, hy - s * 0.205f), s * 0.028f, StrokeCap.Round)
                drawLine(Color(0xFF8B5CF6), Offset(hx, hy + s * 0.035f), Offset(hx + s * 0.082f, hy - s * 0.205f), s * 0.016f, StrokeCap.Round)
                // Gold collar ring below star
                drawCircle(Color(0xFFFFCA3A), s * 0.018f, Offset(hx + s * 0.072f, hy - s * 0.175f))

                val starCenter = Offset(hx + s * 0.088f, hy - s * 0.228f)
                val pulse = 0.90f + 0.14f * sin(phase * 2f * PI.toFloat())
                // Soft golden aura halo
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color(0x88FFF59D), Color.Transparent), starCenter, s * 0.115f * pulse),
                    radius = s * 0.115f * pulse,
                    center = starCenter
                )
                rotate(degrees = sin(wave) * 12f, pivot = starCenter) {
                    drawStarShape(starCenter.x, starCenter.y, s * 0.074f * pulse, Color(0xFFFFCA3A), Color(0xFFB45309), s * 0.013f)
                    drawStarShape(starCenter.x, starCenter.y, s * 0.042f * pulse, Color(0xFFFFFBEB), Color.Transparent, 0f)
                }

                // Orbiting twinkling magic sparkles!
                val orbitColors = listOf(Color(0xFFFF85A2), Color(0xFF38BDF8), Color(0xFFFEF08A))
                orbitColors.forEachIndexed { idx, col ->
                    val ang = (phase * 2f * PI).toFloat() + idx * (2f * PI.toFloat() / 3f)
                    val sx = starCenter.x + cos(ang) * s * 0.092f
                    val sy = starCenter.y + sin(ang) * s * 0.078f
                    drawFourPointSparkle(Offset(sx, sy), s * 0.022f, col)
                }
            }

            "held_rainbow_sceptre" -> {
                // Ornate golden staff with curled cradle prongs
                drawLine(Color(0xFF9A5B00), Offset(hx - s * 0.010f, hy + s * 0.052f), Offset(hx + s * 0.082f, hy - s * 0.225f), s * 0.032f, StrokeCap.Round)
                drawLine(Color(0xFFFFCA3A), Offset(hx - s * 0.010f, hy + s * 0.052f), Offset(hx + s * 0.082f, hy - s * 0.225f), s * 0.020f, StrokeCap.Round)
                drawLine(Color(0xFFFFF59D), Offset(hx - s * 0.008f, hy + s * 0.045f), Offset(hx + s * 0.078f, hy - s * 0.215f), s * 0.007f, StrokeCap.Round)

                val orb = Offset(hx + s * 0.092f, hy - s * 0.258f)
                val pulse = 0.92f + 0.14f * sin(phase * 2f * PI.toFloat())

                // Radiant prismatic aura rings
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x88C084FC), Color(0x4438BDF8), Color.Transparent),
                        center = orb,
                        radius = s * 0.135f * pulse
                    ),
                    radius = s * 0.135f * pulse,
                    center = orb
                )

                // Golden filigree crescent cradle holding the orb
                drawArc(Color(0xFFFFB703), 15f, 150f, false, Offset(orb.x - s * 0.076f, orb.y - s * 0.068f), Size(s * 0.152f, s * 0.145f), style = Stroke(s * 0.018f, cap = StrokeCap.Round))

                // Rotating prismatic rainbow crystal orb!
                rotate(degrees = phase * 360f, pivot = orb) {
                    drawCircle(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                Color(0xFFFF6B9D),
                                Color(0xFFFFCA3A),
                                Color(0xFF4ADE80),
                                Color(0xFF38BDF8),
                                Color(0xFFA78BFA),
                                Color(0xFFFF6B9D)
                            ),
                            center = orb
                        ),
                        radius = s * 0.065f,
                        center = orb
                    )
                }
                // Translucent inner crystal glass depth + bright specular highlight
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.80f), Color.White.copy(alpha = 0.15f), Color.Transparent),
                        center = Offset(orb.x - s * 0.022f, orb.y - s * 0.024f),
                        radius = s * 0.065f
                    ),
                    radius = s * 0.065f,
                    center = orb
                )
                drawCircle(Color(0xFFFFCA3A), s * 0.065f, orb, style = Stroke(s * 0.014f))

                // Orbiting starlight motes around the sceptre orb
                for (i in 0 until 3) {
                    val ang = (phase * 2f * PI).toFloat() + i * 2.094f
                    val oxPt = Offset(orb.x + cos(ang) * s * 0.105f, orb.y + sin(ang) * s * 0.088f)
                    drawFourPointSparkle(oxPt, s * 0.024f * pulse, Color(0xFFFFFBEB))
                }
            }

            "held_starlight_lantern" -> {
                val goldDark = Color(0xFF9A5B00)
                // Curved golden shepherd hook holding a hanging glowing lotus lantern
                drawLine(goldDark, Offset(hx, hy + s * 0.035f), Offset(hx + s * 0.055f, hy - s * 0.21f), s * 0.024f, StrokeCap.Round)
                drawLine(Color(0xFFFFCA3A), Offset(hx, hy + s * 0.035f), Offset(hx + s * 0.055f, hy - s * 0.21f), s * 0.014f, StrokeCap.Round)
                drawArc(
                    color = Color(0xFFFFCA3A),
                    startAngle = 190f,
                    sweepAngle = 165f,
                    useCenter = false,
                    topLeft = Offset(hx + s * 0.045f, hy - s * 0.255f),
                    size = Size(s * 0.095f, s * 0.085f),
                    style = Stroke(s * 0.014f, cap = StrokeCap.Round)
                )
                val lampCenter = Offset(hx + s * 0.135f, hy - s * 0.155f)
                val pulse = 0.82f + 0.22f * sin(phase * 2f * PI.toFloat())
                // Warm starlight glow halo
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xBBFEF08A), Color(0x5538BDF8), Color.Transparent),
                        center = lampCenter,
                        radius = s * 0.13f * pulse
                    ),
                    radius = s * 0.13f * pulse,
                    center = lampCenter
                )
                // Lantern glass body + gold cap & base
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White, Color(0xFFFEF08A), Color(0xFF60A5FA)),
                        center = lampCenter,
                        radius = s * 0.068f
                    ),
                    topLeft = Offset(lampCenter.x - s * 0.048f, lampCenter.y - s * 0.056f),
                    size = Size(s * 0.096f, s * 0.112f)
                )
                drawOval(
                    color = goldDark,
                    topLeft = Offset(lampCenter.x - s * 0.048f, lampCenter.y - s * 0.056f),
                    size = Size(s * 0.096f, s * 0.112f),
                    style = Stroke(s * 0.012f)
                )
                drawRoundRect(Color(0xFFFFCA3A), Offset(lampCenter.x - s * 0.036f, lampCenter.y - s * 0.068f), Size(s * 0.072f, s * 0.022f), CornerRadius(s * 0.01f))
                drawRoundRect(Color(0xFFFFCA3A), Offset(lampCenter.x - s * 0.030f, lampCenter.y + s * 0.048f), Size(s * 0.060f, s * 0.020f), CornerRadius(s * 0.01f))
                drawMiniStar(lampCenter.x, lampCenter.y, s * 0.028f * pulse, Color.White)
            }
            else -> {
                if (!drawSeasonalHeldAccessory(accessoryId, a, anim)) {
                    drawPrestigeHeldAccessory(accessoryId, a, anim)
                }
            }
        }
    }
}
