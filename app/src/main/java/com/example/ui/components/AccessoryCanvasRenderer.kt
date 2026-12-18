package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.frog.AccessoryCategory
import com.example.domain.frog.FrogAccessory
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Standardized anatomical anchor coordinates in canvas pixel space so every accessory
 * fits seamlessly across all Head, Body, Leg, and Texture combinations without clipping or floating.
 */
data class FrogAnchors(
    val ox: Float,
    val oy: Float,
    val s: Float,
    val headTopY: Float,
    val eyeY: Float,
    val eyeSpreadX: Float,
    val neckY: Float,
    val backCenterY: Float,
    val heldHandX: Float,
    val heldHandY: Float,
    val headWidthScale: Float = 1f,
    val neckWidthScale: Float = 1f,
    val backSpreadOffset: Float = 0f
) {
    fun x(nx: Float): Float = ox + nx * s
    fun y(ny: Float): Float = oy + ny * s
}

/**
 * Standalone detailed vector icon preview for Shop & Wardrobe cards.
 */
@Composable
fun AccessoryIconPreview(
    accessory: FrogAccessory,
    size: Dp = 64.dp,
    modifier: Modifier = Modifier,
    animate: Boolean = false
) {
    val animDriver = rememberFrogAnimationDriver(animateIdle = animate)

    Canvas(modifier = modifier.size(size)) {
        val anim = animDriver.currentState()
        val side = min(this.size.width, this.size.height)
        val ox = (this.size.width - side) / 2f
        val oy = (this.size.height - side) / 2f
        val anchors = when (accessory.category) {
            AccessoryCategory.HEADGEAR -> FrogAnchors(
                ox = this.size.width / 2f - side * 1.80f / 2f,
                oy = oy,
                s = side * 1.80f,
                headTopY = oy + side * 0.72f,
                eyeY = oy + side * 0.6f,
                eyeSpreadX = side * 0.25f,
                neckY = oy + side * 0.5f,
                backCenterY = oy + side * 0.5f,
                heldHandX = ox + side * 0.5f,
                heldHandY = oy + side * 0.6f
            )

            AccessoryCategory.EYEWEAR -> FrogAnchors(
                ox = this.size.width / 2f - side * 1.35f / 2f,
                oy = oy,
                s = side * 1.35f,
                headTopY = oy + side * 0.3f,
                eyeY = oy + side * 0.52f,
                eyeSpreadX = side * 0.22f,
                neckY = oy + side * 0.5f,
                backCenterY = oy + side * 0.5f,
                heldHandX = ox + side * 0.5f,
                heldHandY = oy + side * 0.5f
            )

            AccessoryCategory.NECKWEAR -> FrogAnchors(
                ox = this.size.width / 2f - side * 1.65f / 2f,
                oy = oy,
                s = side * 1.65f,
                headTopY = oy + side * 0.3f,
                eyeY = oy + side * 0.4f,
                eyeSpreadX = side * 0.2f,
                neckY = oy + side * 0.44f,
                backCenterY = oy + side * 0.5f,
                heldHandX = ox + side * 0.5f,
                heldHandY = oy + side * 0.5f
            )

            AccessoryCategory.BACK -> FrogAnchors(
                ox = this.size.width / 2f - side * 1.02f / 2f,
                oy = oy,
                s = side * 1.02f,
                headTopY = oy + side * 0.3f,
                eyeY = oy + side * 0.4f,
                eyeSpreadX = side * 0.2f,
                neckY = oy + side * 0.5f,
                backCenterY = oy + side * 0.52f,
                heldHandX = ox + side * 0.5f,
                heldHandY = oy + side * 0.5f
            )

            AccessoryCategory.HELD -> FrogAnchors(
                ox = this.size.width / 2f - side * 1.35f / 2f,
                oy = oy,
                s = side * 1.35f,
                headTopY = oy + side * 0.3f,
                eyeY = oy + side * 0.4f,
                eyeSpreadX = side * 0.2f,
                neckY = oy + side * 0.5f,
                backCenterY = oy + side * 0.5f,
                heldHandX = this.size.width * 0.45f,
                heldHandY = oy + side * 0.72f
            )
        }

        drawFrogAccessory(accessoryId = accessory.id, a = anchors, anim = anim)
    }
}

fun DrawScope.drawFrogAccessory(
    accessoryId: String?,
    a: FrogAnchors,
    anim: FrogAnimationState = FrogAnimationState.STATIC
) {
    if (accessoryId.isNullOrBlank()) return
    val cx = a.x(0.50f)
    val s = a.s
    val ink = Color(0xFF16241D)
    val phase = anim.sparklePhase
    val wave = anim.capeWave

    when {
        accessoryId.startsWith("back_") -> {
            val backScaleX = if (s > 0f) {
                (1f + (a.backSpreadOffset / (0.225f * s))).coerceIn(0.88f, 1.15f)
            } else 1f
            scale(scaleX = backScaleX, scaleY = 1f, pivot = Offset(cx, a.backCenterY)) {
                drawBackAccessory(accessoryId, a, anim)
            }
        }
        accessoryId.startsWith("held_") -> drawHeldAccessory(accessoryId, a, anim)
        accessoryId.startsWith("head_") -> {
            scale(scaleX = a.headWidthScale, scaleY = 1f, pivot = Offset(cx, a.headTopY)) {
                drawFrontHeadOrEyeOrNeckAccessory(accessoryId, a, anim, cx, s, ink, phase, wave)
            }
        }
        accessoryId.startsWith("neck_") -> {
            scale(scaleX = a.neckWidthScale, scaleY = 1f, pivot = Offset(cx, a.neckY)) {
                drawFrontHeadOrEyeOrNeckAccessory(accessoryId, a, anim, cx, s, ink, phase, wave)
            }
        }
        else -> drawFrontHeadOrEyeOrNeckAccessory(accessoryId, a, anim, cx, s, ink, phase, wave)
    }
}

private fun DrawScope.drawFrontHeadOrEyeOrNeckAccessory(
    accessoryId: String,
    a: FrogAnchors,
    anim: FrogAnimationState,
    cx: Float,
    s: Float,
    ink: Color,
    phase: Float,
    wave: Float
) {
    when (accessoryId) {
            // ==================== HEADGEAR (7) ====================
            // All headgear rests cleanly at or above a.headTopY so the frog's eyeballs stay 100% uncovered!
            "head_lily_hat" -> {
                val y = a.headTopY
                val padRect = Rect(cx - s * 0.215f, y - s * 0.095f, cx + s * 0.215f, y + s * 0.008f)
                val padPath = Path().apply { addOval(padRect) }
                // Soft contact shadow directly along the upper dome rim
                drawOval(Color(0xFF0B3B24).copy(alpha = 0.22f), Offset(cx - s * 0.175f, y - s * 0.015f), Size(s * 0.35f, s * 0.028f))
                drawPath(
                    path = padPath,
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF4ADE80), Color(0xFF22A04B), Color(0xFF146331)),
                        center = Offset(cx - s * 0.05f, y - s * 0.058f),
                        radius = s * 0.24f
                    )
                )
                // Delicate leaf veins & lily notch
                clipPath(padPath) {
                    val veinC = Color(0xFFBBF7D0).copy(alpha = 0.50f)
                    val origin = Offset(cx, y - s * 0.044f)
                    listOf(-155.0, -110.0, -45.0, 145.0, 40.0).forEach { deg ->
                        val r = deg * PI / 180.0
                        drawLine(
                            veinC,
                            origin,
                            Offset(origin.x + (cos(r) * s * 0.20f).toFloat(), origin.y + (sin(r) * s * 0.052f).toFloat()),
                            s * 0.007f,
                            StrokeCap.Round
                        )
                    }
                    val notch = Path().apply {
                        moveTo(cx + s * 0.05f, y - s * 0.042f)
                        lineTo(cx + s * 0.21f, y - s * 0.072f)
                        lineTo(cx + s * 0.19f, y - s * 0.010f)
                        close()
                    }
                    drawPath(notch, Color(0xFF14532D).copy(alpha = 0.72f))
                }
                drawOval(Color(0xFF14532D), padRect.topLeft, padRect.size, style = Stroke(s * 0.014f))

                // Tiny pink blossom perched on right side of hat
                val bx = cx + s * 0.082f
                val by = y - s * 0.074f
                drawCircle(Color(0xFFF472B6), s * 0.022f, Offset(bx - s * 0.015f, by))
                drawCircle(Color(0xFFF472B6), s * 0.022f, Offset(bx + s * 0.015f, by))
                drawCircle(Color(0xFFFBCFE8), s * 0.024f, Offset(bx, by - s * 0.012f))
                drawCircle(Color(0xFFFFCA3A), s * 0.011f, Offset(bx, by - s * 0.003f))

                // Animated glistening water dewdrop sliding gently along hat brim
                val dropX = cx - s * 0.10f + sin(wave) * s * 0.014f
                val dropY = y - s * 0.048f + cos(wave) * s * 0.004f
                drawCircle(Color(0xFF0E7490).copy(alpha = 0.32f), s * 0.020f, Offset(dropX + s * 0.003f, dropY + s * 0.005f))
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White, Color(0xFFBAE6FD), Color(0xFF38BDF8)),
                        center = Offset(dropX - s * 0.006f, dropY - s * 0.007f),
                        radius = s * 0.026f
                    ),
                    radius = s * 0.020f,
                    center = Offset(dropX, dropY)
                )
                drawCircle(Color.White, s * 0.007f, Offset(dropX - s * 0.007f, dropY - s * 0.008f))
            }

            "head_leaf_sprout" -> {
                val y = a.headTopY
                val swayDeg = sin(wave) * 7.5f
                val pivot = Offset(cx, y + s * 0.010f)
                rotate(degrees = swayDeg, pivot = pivot) {
                    val stemColor = Color(0xFF15803D)
                    val stem = Path().apply {
                        moveTo(cx, y + s * 0.012f)
                        quadraticTo(cx - s * 0.018f, y - s * 0.045f, cx, y - s * 0.105f)
                    }
                    drawPath(stem, stemColor, style = Stroke(s * 0.022f, cap = StrokeCap.Round))

                    // Little curled sprout tendril
                    val curl = Path().apply {
                        moveTo(cx, y - s * 0.088f)
                        cubicTo(cx + s * 0.018f, y - s * 0.148f, cx - s * 0.046f, y - s * 0.174f, cx - s * 0.018f, y - s * 0.132f)
                    }
                    drawPath(curl, Color(0xFF22C55E), style = Stroke(s * 0.010f, cap = StrokeCap.Round))

                    val leftLeaf = Path().apply {
                        moveTo(cx, y - s * 0.088f)
                        cubicTo(cx - s * 0.072f, y - s * 0.192f, cx - s * 0.168f, y - s * 0.152f, cx - s * 0.158f, y - s * 0.076f)
                        quadraticTo(cx - s * 0.082f, y - s * 0.036f, cx, y - s * 0.088f)
                        close()
                    }
                    val rightLeaf = Path().apply {
                        moveTo(cx, y - s * 0.088f)
                        cubicTo(cx + s * 0.072f, y - s * 0.192f, cx + s * 0.168f, y - s * 0.152f, cx + s * 0.158f, y - s * 0.076f)
                        quadraticTo(cx + s * 0.082f, y - s * 0.036f, cx, y - s * 0.088f)
                        close()
                    }
                    val leafBrushL = Brush.linearGradient(
                        listOf(Color(0xFF86EFAC), Color(0xFF22C55E)),
                        start = Offset(cx - s * 0.14f, y - s * 0.165f),
                        end = Offset(cx, y - s * 0.075f)
                    )
                    val leafBrushR = Brush.linearGradient(
                        listOf(Color(0xFF86EFAC), Color(0xFF22C55E)),
                        start = Offset(cx + s * 0.14f, y - s * 0.165f),
                        end = Offset(cx, y - s * 0.075f)
                    )
                    drawPath(leftLeaf, leafBrushL)
                    drawPath(rightLeaf, leafBrushR)
                    drawLine(Color(0xFFDCFCE7), Offset(cx - s * 0.018f, y - s * 0.088f), Offset(cx - s * 0.122f, y - s * 0.102f), s * 0.008f, StrokeCap.Round)
                    drawLine(Color(0xFFDCFCE7), Offset(cx + s * 0.018f, y - s * 0.088f), Offset(cx + s * 0.122f, y - s * 0.102f), s * 0.008f, StrokeCap.Round)
                    drawPath(leftLeaf, stemColor, style = Stroke(s * 0.012f, join = StrokeJoin.Round))
                    drawPath(rightLeaf, stemColor, style = Stroke(s * 0.012f, join = StrokeJoin.Round))
                }
            }

            "head_daisy_flower" -> {
                val fx = cx
                val fy = a.headTopY - s * 0.090f
                val gentleSpin = sin(wave * 0.5f) * 6f
                // Small green side leaves resting right along the crown crest (never overlapping eyes)
                listOf(-1f, 1f).forEach { dir ->
                    val leaf = Path().apply {
                        moveTo(fx, a.headTopY - s * 0.008f)
                        quadraticTo(fx + dir * s * 0.085f, a.headTopY + s * 0.008f, fx + dir * s * 0.125f, a.headTopY - s * 0.032f)
                        quadraticTo(fx + dir * s * 0.068f, a.headTopY - s * 0.044f, fx, a.headTopY - s * 0.008f)
                        close()
                    }
                    drawPath(leaf, Color(0xFF22C55E))
                    drawPath(leaf, Color(0xFF15803D), style = Stroke(s * 0.010f))
                }
                rotate(degrees = gentleSpin, pivot = Offset(fx, fy)) {
                    // 8 sculpted oval petals positioned strictly above the frog's eyeballs
                    for (i in 0 until 8) {
                        val deg = i * 45f
                        rotate(degrees = deg, pivot = Offset(fx, fy)) {
                            drawOval(
                                brush = Brush.verticalGradient(
                                    colors = listOf(Color.White, Color(0xFFF1F5F9), Color(0xFFFFE4E6)),
                                    startY = fy - s * 0.098f,
                                    endY = fy - s * 0.016f
                                ),
                                topLeft = Offset(fx - s * 0.028f, fy - s * 0.096f),
                                size = Size(s * 0.056f, s * 0.078f)
                            )
                            drawOval(
                                color = Color(0xFFCBD5E1),
                                topLeft = Offset(fx - s * 0.028f, fy - s * 0.096f),
                                size = Size(s * 0.056f, s * 0.078f),
                                style = Stroke(s * 0.008f)
                            )
                        }
                    }
                    // Textured sunny golden pollen center
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFFFF59D), Color(0xFFFFCA3A), Color(0xFFD97706)),
                            center = Offset(fx - s * 0.011f, fy - s * 0.012f),
                            radius = s * 0.052f
                        ),
                        radius = s * 0.041f,
                        center = Offset(fx, fy)
                    )
                    drawCircle(Color(0xFFB45309), s * 0.041f, Offset(fx, fy), style = Stroke(s * 0.010f))
                    for (i in 0 until 5) {
                        val rad = (i * 72.0) * PI / 180.0
                        drawCircle(Color(0xFFFEF08A), s * 0.006f, Offset(fx + (cos(rad) * s * 0.018f).toFloat(), fy + (sin(rad) * s * 0.018f).toFloat()))
                    }
                }
            }

            "head_party_hat" -> {
                val y = a.headTopY
                val cone = Path().apply {
                    moveTo(cx - s * 0.112f, y - s * 0.006f)
                    lineTo(cx, y - s * 0.198f)
                    lineTo(cx + s * 0.112f, y - s * 0.006f)
                    quadraticTo(cx, y + s * 0.010f, cx - s * 0.112f, y - s * 0.006f)
                    close()
                }
                drawPath(
                    path = cone,
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFFA78BFA), Color(0xFF7B61FF), Color(0xFF4C1D95)),
                        start = Offset(cx - s * 0.10f, y - s * 0.16f),
                        end = Offset(cx + s * 0.11f, y)
                    )
                )
                clipPath(cone) {
                    drawLine(Color(0xFFFF85A2), Offset(cx - s * 0.12f, y - s * 0.025f), Offset(cx + s * 0.12f, y - s * 0.075f), s * 0.022f)
                    drawLine(Color(0xFF4ADE80), Offset(cx - s * 0.10f, y - s * 0.095f), Offset(cx + s * 0.10f, y - s * 0.145f), s * 0.020f)
                    drawCircle(Color(0xFFFFE57F), s * 0.012f, Offset(cx - s * 0.036f, y - s * 0.030f))
                    drawCircle(Color(0xFF38BDF8), s * 0.011f, Offset(cx + s * 0.044f, y - s * 0.038f))
                    drawCircle(Color.White.copy(alpha = 0.8f), s * 0.010f, Offset(cx - s * 0.016f, y - s * 0.140f))
                }
                drawPath(cone, Color(0xFF2E1065), style = Stroke(s * 0.013f, join = StrokeJoin.Round))

                // Scalloped ruffled party hat trim seated cleanly on crown crest
                for (i in -3..3) {
                    val rx = cx + i * s * 0.033f
                    val ry = y - s * 0.008f + (1f - (i / 3f) * (i / 3f)) * s * 0.008f
                    val c = if (i % 2 == 0) Color(0xFFFFCA3A) else Color(0xFFFF85A2)
                    drawCircle(c, s * 0.018f, Offset(rx, ry))
                    drawCircle(Color(0xFF2E1065).copy(alpha = 0.45f), s * 0.018f, Offset(rx, ry), style = Stroke(s * 0.007f))
                }

                // Bouncing fluffy golden pom-pom on tip!
                val pomBounce = sin(wave * 1.5f) * s * 0.010f
                val pomCenter = Offset(cx, y - s * 0.198f + pomBounce)
                for (i in 0 until 6) {
                    val rad = (i * 60.0 + phase * 90.0) * PI / 180.0
                    drawCircle(
                        Color(0xFFFFCA3A),
                        s * 0.020f,
                        Offset(pomCenter.x + (cos(rad) * s * 0.015f).toFloat(), pomCenter.y + (sin(rad) * s * 0.015f).toFloat())
                    )
                }
                drawCircle(Color(0xFFFFF59D), s * 0.020f, pomCenter)
                drawCircle(Color(0xFFB45309), s * 0.031f, pomCenter, style = Stroke(s * 0.009f))
            }

            "head_wizard_hat" -> {
                val y = a.headTopY
                val brimRect = Rect(cx - s * 0.220f, y - s * 0.052f, cx + s * 0.220f, y + s * 0.008f)
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF4338CA), Color(0xFF1E1B4B)),
                        center = Offset(cx - s * 0.05f, y - s * 0.024f),
                        radius = s * 0.24f
                    ),
                    topLeft = brimRect.topLeft,
                    size = brimRect.size
                )
                drawOval(Color(0xFF1E1B4B), brimRect.topLeft, brimRect.size, style = Stroke(s * 0.013f))

                // Curled animated wizard hat tip gently nodding!
                val tipSway = sin(wave) * s * 0.014f
                val tip = Path().apply {
                    moveTo(cx - s * 0.122f, y - s * 0.022f)
                    cubicTo(cx - s * 0.075f, y - s * 0.125f, cx + s * 0.01f, y - s * 0.195f, cx + s * 0.118f + tipSway, y - s * 0.214f)
                    cubicTo(cx + s * 0.064f + tipSway * 0.5f, y - s * 0.142f, cx + s * 0.082f, y - s * 0.085f, cx + s * 0.122f, y - s * 0.022f)
                    close()
                }
                drawPath(
                    path = tip,
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF6366F1), Color(0xFF3730A3), Color(0xFF1E1B4B)),
                        start = Offset(cx - s * 0.08f, y - s * 0.18f),
                        end = Offset(cx + s * 0.12f, y - s * 0.02f)
                    )
                )
                drawPath(tip, Color(0xFF1E1B4B), style = Stroke(s * 0.013f, join = StrokeJoin.Round))

                // Gold buckled band
                drawRoundRect(
                    brush = Brush.horizontalGradient(listOf(Color(0xFFD97706), Color(0xFFFFE57F), Color(0xFFD97706))),
                    topLeft = Offset(cx - s * 0.120f, y - s * 0.054f),
                    size = Size(s * 0.240f, s * 0.032f),
                    cornerRadius = CornerRadius(s * 0.014f)
                )
                drawRoundRect(Color(0xFF92400E), Offset(cx - s * 0.120f, y - s * 0.054f), Size(s * 0.240f, s * 0.032f), CornerRadius(s * 0.014f), style = Stroke(s * 0.009f))
                drawRoundRect(Color(0xFFFFF7D6), Offset(cx - s * 0.026f, y - s * 0.058f), Size(s * 0.052f, s * 0.040f), CornerRadius(s * 0.010f), style = Stroke(s * 0.012f))

                // Glowing twinkling stars & floating magic sparkle near tip!
                val twinkle = 0.72f + 0.28f * sin(phase * 2f * PI.toFloat())
                drawMiniStar(cx - s * 0.016f, y - s * 0.108f, s * 0.028f * twinkle, Color(0xFFFFF099))
                drawMiniStar(cx + s * 0.048f, y - s * 0.158f, s * 0.018f * (1.4f - twinkle * 0.4f), Color(0xFFBAE6FD))
                if (anim.isAnimated) {
                    drawFourPointSparkle(
                        Offset(cx + s * 0.145f + tipSway, y - s * 0.212f + sin(wave * 2f) * s * 0.010f),
                        s * 0.024f * twinkle,
                        Color(0xFFFFF59D)
                    )
                }
            }

            "head_viking_helm" -> {
                val y = a.headTopY
                val steelDark = Color(0xFF334155)
                // Shaded curved ivory horns sweeping cleanly above the eye domes
                listOf(-1f, 1f).forEach { dir ->
                    val horn = Path().apply {
                        moveTo(cx + dir * s * 0.122f, y - s * 0.052f)
                        quadraticTo(cx + dir * s * 0.248f, y - s * 0.088f, cx + dir * s * 0.208f, y - s * 0.208f)
                        quadraticTo(cx + dir * s * 0.168f, y - s * 0.120f, cx + dir * s * 0.098f, y - s * 0.098f)
                        close()
                    }
                    drawPath(
                        path = horn,
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFFFFFBEB), Color(0xFFFDE68A), Color(0xFFD6B98C)),
                            start = Offset(cx + dir * s * 0.205f, y - s * 0.205f),
                            end = Offset(cx + dir * s * 0.105f, y - s * 0.052f)
                        )
                    )
                    drawPath(horn, steelDark, style = Stroke(s * 0.012f, join = StrokeJoin.Round))
                    drawLine(
                        Color(0xFFD97706),
                        Offset(cx + dir * s * 0.118f, y - s * 0.056f),
                        Offset(cx + dir * s * 0.104f, y - s * 0.098f),
                        s * 0.018f,
                        StrokeCap.Round
                    )
                }
                // Brushed steel helmet dome seated cleanly above the brow
                val domeRect = Rect(cx - s * 0.145f, y - s * 0.165f, cx + s * 0.145f, y + s * 0.105f)
                drawArc(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFE2E8F0), Color(0xFF94A3B8), Color(0xFF475569)),
                        center = Offset(cx - s * 0.04f, y - s * 0.115f),
                        radius = s * 0.20f
                    ),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = domeRect.topLeft,
                    size = domeRect.size
                )
                drawLine(Color(0xFFF8FAFC), Offset(cx, y - s * 0.160f), Offset(cx, y - s * 0.036f), s * 0.022f, StrokeCap.Round)
                drawLine(steelDark, Offset(cx, y - s * 0.160f), Offset(cx, y - s * 0.036f), s * 0.009f, StrokeCap.Round)
                drawArc(steelDark, 180f, 180f, false, domeRect.topLeft, domeRect.size, style = Stroke(s * 0.014f))

                // Riveted gold brow band resting cleanly at y (never touching eyeballs)
                drawRoundRect(
                    brush = Brush.horizontalGradient(listOf(Color(0xFFB45309), Color(0xFFFFE082), Color(0xFFB45309))),
                    topLeft = Offset(cx - s * 0.152f, y - s * 0.042f),
                    size = Size(s * 0.304f, s * 0.044f),
                    cornerRadius = CornerRadius(s * 0.018f)
                )
                drawRoundRect(steelDark, Offset(cx - s * 0.152f, y - s * 0.042f), Size(s * 0.304f, s * 0.044f), CornerRadius(s * 0.018f), style = Stroke(s * 0.011f))
                listOf(-0.108f, -0.054f, 0f, 0.054f, 0.108f).forEach { rx ->
                    drawCircle(Color(0xFFFFF8DC), s * 0.009f, Offset(cx + rx * s, y - s * 0.020f))
                }
                val glintX = cx - s * 0.068f + sin(wave) * s * 0.024f
                drawCircle(Color.White.copy(alpha = 0.70f), s * 0.015f, Offset(glintX, y - s * 0.102f))
            }

            "head_royal_crown" -> {
                val y = a.headTopY
                val goldDark = Color(0xFF9A5B00)
                // Royal crimson velvet inner cap peeking inside crown
                drawArc(
                    color = Color(0xFF9F1239),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(cx - s * 0.112f, y - s * 0.120f),
                    size = Size(s * 0.224f, s * 0.205f)
                )
                val crown = Path().apply {
                    moveTo(cx - s * 0.136f, y - s * 0.004f)
                    lineTo(cx - s * 0.162f, y - s * 0.138f)
                    lineTo(cx - s * 0.070f, y - s * 0.074f)
                    lineTo(cx, y - s * 0.178f)
                    lineTo(cx + s * 0.070f, y - s * 0.074f)
                    lineTo(cx + s * 0.162f, y - s * 0.138f)
                    lineTo(cx + s * 0.136f, y - s * 0.004f)
                    quadraticTo(cx, y + s * 0.012f, cx - s * 0.136f, y - s * 0.004f)
                    close()
                }
                drawPath(
                    path = crown,
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFFFFF59D), Color(0xFFFFCA3A), Color(0xFFE09F00), Color(0xFFFFE57F)),
                        start = Offset(cx - s * 0.15f, y - s * 0.175f),
                        end = Offset(cx + s * 0.15f, y + s * 0.01f)
                    )
                )
                drawLine(goldDark.copy(alpha = 0.45f), Offset(cx - s * 0.128f, y - s * 0.025f), Offset(cx + s * 0.128f, y - s * 0.025f), s * 0.010f)
                drawPath(crown, goldDark, style = Stroke(s * 0.014f, join = StrokeJoin.Round))

                // Faceted jewels with specular catchlights
                drawGemFacet(Offset(cx, y - s * 0.058f), s * 0.023f, Color(0xFFE11D48), Color(0xFFFFB4C8), goldDark)
                drawGemFacet(Offset(cx - s * 0.076f, y - s * 0.048f), s * 0.018f, Color(0xFF0284C7), Color(0xFFBAE6FD), goldDark)
                drawGemFacet(Offset(cx + s * 0.076f, y - s * 0.048f), s * 0.018f, Color(0xFF0284C7), Color(0xFFBAE6FD), goldDark)

                // Glowing pearl finials
                listOf(
                    Offset(cx, y - s * 0.180f) to s * 0.019f,
                    Offset(cx - s * 0.162f, y - s * 0.140f) to s * 0.015f,
                    Offset(cx + s * 0.162f, y - s * 0.140f) to s * 0.015f
                ).forEach { (pt, r) ->
                    drawCircle(
                        brush = Brush.radialGradient(listOf(Color.White, Color(0xFFFFF3C4), Color(0xFFEAB308)), Offset(pt.x - r * 0.3f, pt.y - r * 0.3f), r * 1.4f),
                        radius = r,
                        center = pt
                    )
                    drawCircle(goldDark, r, pt, style = Stroke(s * 0.008f))
                }
                val sp = 0.6f + 0.4f * sin(phase * 2f * PI.toFloat())
                drawFourPointSparkle(Offset(cx + s * 0.10f, y - s * 0.168f), s * 0.026f * sp, Color(0xFFFFF9C4))
            }

            "head_lily_crown" -> {
                val y = a.headTopY
                val vineDark = Color(0xFF14532D)
                // Woven emerald leaf circlet
                drawArc(
                    color = Color(0xFF16A34A),
                    startAngle = 190f,
                    sweepAngle = 160f,
                    useCenter = false,
                    topLeft = Offset(cx - s * 0.17f, y - s * 0.095f),
                    size = Size(s * 0.34f, s * 0.14f),
                    style = Stroke(s * 0.028f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = vineDark,
                    startAngle = 190f,
                    sweepAngle = 160f,
                    useCenter = false,
                    topLeft = Offset(cx - s * 0.17f, y - s * 0.095f),
                    size = Size(s * 0.34f, s * 0.14f),
                    style = Stroke(s * 0.010f, cap = StrokeCap.Round)
                )
                // Radiant pink & pearl lotus blossoms crowning the garland
                val blossoms = listOf(
                    Triple(-0.105f, -0.055f, 0.032f),
                    Triple(0f, -0.098f, 0.044f),
                    Triple(0.105f, -0.055f, 0.032f)
                )
                blossoms.forEach { (dx, dy, rFrac) ->
                    val bx = cx + dx * s
                    val by = y + dy * s
                    val r = rFrac * s
                    for (p in -2..2) {
                        val rad = (-90.0 + p * 34.0) * PI / 180.0
                        val px = bx + (cos(rad) * r * 0.8f).toFloat()
                        val py = by + (sin(rad) * r * 0.8f).toFloat()
                        drawCircle(if (p % 2 == 0) Color(0xFFF472B6) else Color(0xFFFBCFE8), r * 0.55f, Offset(px, py))
                    }
                    drawCircle(Color(0xFFFFCA3A), r * 0.36f, Offset(bx, by))
                }
                val glow = 0.7f + 0.3f * sin(phase * 2f * PI.toFloat())
                drawFourPointSparkle(Offset(cx, y - s * 0.155f), s * 0.026f * glow, Color(0xFFFFF59D))
            }

            // ==================== EYEWEAR (6) ====================
            "eye_round_specs" -> {
                val ey = a.eyeY
                val lx = cx - a.eyeSpreadX
                val rx = cx + a.eyeSpreadX
                val r = min(s * 0.090f, a.eyeSpreadX * 0.80f)
                val frame = Color(0xFF1E293B)
                val sheenShift = sin(wave) * r * 0.18f

                // Arched nose bridge
                drawArc(
                    color = frame,
                    startAngle = 200f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(cx - (a.eyeSpreadX - r), ey - s * 0.032f),
                    size = Size(((a.eyeSpreadX - r) * 2f).coerceAtLeast(s * 0.04f), s * 0.055f),
                    style = Stroke(s * 0.019f, cap = StrokeCap.Round)
                )
                listOf(lx, rx).forEach { ex ->
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x55FFFFFF), Color(0x55BAE6FD), Color(0x3338BDF8)),
                            center = Offset(ex - r * 0.25f, ey - r * 0.25f),
                            radius = r * 1.2f
                        ),
                        radius = r,
                        center = Offset(ex, ey)
                    )
                    // Animated diagonal lens glint
                    drawLine(
                        color = Color.White.copy(alpha = 0.65f),
                        start = Offset(ex - r * 0.48f + sheenShift, ey - r * 0.42f),
                        end = Offset(ex - r * 0.12f + sheenShift, ey - r * 0.08f),
                        strokeWidth = s * 0.014f,
                        cap = StrokeCap.Round
                    )
                    drawCircle(frame, r, Offset(ex, ey), style = Stroke(s * 0.021f))
                    // Subtle metallic rim highlight
                    drawArc(Color(0xFF94A3B8), 210f, 70f, false, Offset(ex - r, ey - r), Size(r * 2f, r * 2f), style = Stroke(s * 0.007f, cap = StrokeCap.Round))
                }
            }

            "eye_heart_glasses" -> {
                val ey = a.eyeY
                val lx = cx - a.eyeSpreadX
                val rx = cx + a.eyeSpreadX
                val r = min(s * 0.090f, a.eyeSpreadX * 0.80f)
                val pink = Color(0xFFDB2777)
                val pinkLight = Color(0xFFF472B6)
                drawLine(pink, Offset(lx + r * 0.62f, ey), Offset(rx - r * 0.62f, ey), s * 0.018f, StrokeCap.Round)
                listOf(lx, rx).forEach { ex ->
                    drawHeartLens(ex, ey, r, Color(0x88FDA4AF), pink, s * 0.020f)
                    drawHeartLens(ex, ey, r * 0.86f, Color.Transparent, pinkLight.copy(alpha = 0.6f), s * 0.007f)
                    val glintAlpha = 0.55f + 0.35f * sin(phase * 2f * PI.toFloat())
                    drawCircle(Color.White.copy(alpha = glintAlpha), s * 0.014f, Offset(ex - r * 0.35f, ey - r * 0.26f))
                }
            }

            "eye_cool_shades" -> {
                val ey = a.eyeY
                val lx = cx - a.eyeSpreadX
                val rx = cx + a.eyeSpreadX
                val lensW = min(s * 0.180f, a.eyeSpreadX * 1.66f)
                val lensH = s * 0.118f
                val frame = Color(0xFF0F172A)
                // Sleek top brow bar
                drawLine(frame, Offset(lx - lensW * 0.45f, ey - lensH * 0.38f), Offset(rx + lensW * 0.45f, ey - lensH * 0.38f), s * 0.022f, StrokeCap.Round)
                val sweep = (phase * 1.4f - 0.2f).coerceIn(0f, 1f)
                listOf(lx, rx).forEach { ex ->
                    val rect = Rect(ex - lensW / 2f, ey - lensH / 2f, ex + lensW / 2f, ey + lensH / 2f)
                    val lensPath = Path().apply {
                        addRoundRect(androidx.compose.ui.geometry.RoundRect(rect, CornerRadius(s * 0.038f)))
                    }
                    drawPath(
                        path = lensPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF1E293B), Color(0xFF090E1A)),
                            startY = rect.top,
                            endY = rect.bottom
                        )
                    )
                    clipPath(lensPath) {
                        val gx = rect.left + rect.width * (0.15f + sweep * 0.65f)
                        drawLine(
                            color = Color.White.copy(alpha = 0.55f),
                            start = Offset(gx - lensW * 0.18f, rect.top - s * 0.01f),
                            end = Offset(gx + lensW * 0.08f, rect.bottom + s * 0.01f),
                            strokeWidth = s * 0.020f
                        )
                        drawLine(
                            color = Color(0xFF38BDF8).copy(alpha = 0.28f),
                            start = Offset(gx + lensW * 0.04f, rect.top - s * 0.01f),
                            end = Offset(gx + lensW * 0.24f, rect.bottom + s * 0.01f),
                            strokeWidth = s * 0.010f
                        )
                    }
                    drawPath(lensPath, frame, style = Stroke(s * 0.018f))
                    // Tiny metallic temple rivet
                    val rivetX = if (ex < cx) rect.left + s * 0.020f else rect.right - s * 0.020f
                    drawCircle(Color(0xFFE2E8F0), s * 0.008f, Offset(rivetX, rect.top + s * 0.024f))
                }
            }

            "eye_pirate_patch" -> {
                val ey = a.eyeY
                val rx = cx + a.eyeSpreadX
                val strap = Color(0xFF1E293B)
                val strapHalf = a.eyeSpreadX + s * 0.105f
                val patchR = min(s * 0.090f, a.eyeSpreadX * 0.82f)
                // Diagonal leather strap adapting cleanly to head width
                drawLine(strap, Offset(cx - strapHalf, ey - s * 0.062f), Offset(cx + strapHalf, ey + s * 0.040f), s * 0.024f, StrokeCap.Round)
                // Tiny brass strap buckle on left temple
                drawRoundRect(Color(0xFFD97706), Offset(cx - a.eyeSpreadX * 0.98f, ey - s * 0.044f), Size(s * 0.032f, s * 0.032f), CornerRadius(s * 0.008f))
                // Curved sculpted leather patch
                val patchRect = Rect(rx - patchR, ey - patchR * 0.91f, rx + patchR, ey + patchR * 0.91f)
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF334155), Color(0xFF0F172A)),
                        center = Offset(rx - s * 0.02f, ey - s * 0.02f),
                        radius = patchR * 1.22f
                    ),
                    topLeft = patchRect.topLeft,
                    size = patchRect.size
                )
                drawOval(Color(0xFF64748B).copy(alpha = 0.55f), Offset(patchRect.left + s * 0.012f, patchRect.top + s * 0.012f), Size(patchRect.width - s * 0.024f, patchRect.height - s * 0.024f), style = Stroke(s * 0.007f))
                // Gleaming gold pirate star emblem
                val pulse = 0.85f + 0.15f * sin(phase * 2f * PI.toFloat())
                drawMiniStar(rx, ey, patchR * 0.40f * pulse, Color(0xFFFFCA3A))
            }

            "eye_star_shades" -> {
                val ey = a.eyeY
                val lx = cx - a.eyeSpreadX
                val rx = cx + a.eyeSpreadX
                val r = min(s * 0.112f, a.eyeSpreadX * 0.90f)
                val gold = Color(0xFFFFB703)
                val pulse = 0.96f + 0.06f * sin(phase * 2f * PI.toFloat())
                drawLine(gold, Offset(lx + r * 0.50f, ey), Offset(rx - r * 0.50f, ey), s * 0.022f, StrokeCap.Round)
                listOf(lx, rx).forEach { ex ->
                    drawStarShape(ex, ey, r * pulse, Color(0xDD7C3AED), gold, s * 0.018f)
                    drawStarShape(ex, ey, r * 0.61f * pulse, Color(0x55F472B6), Color.Transparent, 0f)
                    drawCircle(Color.White.copy(alpha = 0.80f), s * 0.014f, Offset(ex - r * 0.22f, ey - r * 0.21f))
                }
            }

            "eye_golden_monocle" -> {
                val ey = a.eyeY
                val rx = cx + a.eyeSpreadX
                val r = min(s * 0.090f, a.eyeSpreadX * 0.82f)
                val gold = Color(0xFFFFB703)
                val goldDark = Color(0xFF9A5B00)
                // Gently swaying golden monocle chain with tiny beads!
                val sway = sin(wave) * s * 0.022f
                val chain = Path().apply {
                    moveTo(rx + r * 0.92f, ey + r * 0.18f)
                    quadraticTo(rx + s * 0.135f + sway, ey + s * 0.145f, rx + s * 0.045f + sway * 0.5f, ey + s * 0.23f)
                }
                drawPath(chain, goldDark, style = Stroke(s * 0.018f, cap = StrokeCap.Round))
                drawPath(chain, gold, style = Stroke(s * 0.011f, cap = StrokeCap.Round))
                // Crystal monocle lens
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x66FFFFFF), Color(0x55FEF3C7), Color(0x33F59E0B)),
                        center = Offset(rx - r * 0.25f, ey - r * 0.25f),
                        radius = r * 1.2f
                    ),
                    radius = r,
                    center = Offset(rx, ey)
                )
                drawLine(Color.White.copy(alpha = 0.72f), Offset(rx - r * 0.45f, ey - r * 0.40f), Offset(rx - r * 0.10f, ey - r * 0.05f), s * 0.015f, StrokeCap.Round)
                drawCircle(goldDark, r, Offset(rx, ey), style = Stroke(s * 0.026f))
                drawCircle(gold, r, Offset(rx, ey), style = Stroke(s * 0.017f))
                // Mounting eyelet
                drawCircle(gold, s * 0.018f, Offset(rx + r * 0.95f, ey + r * 0.14f))
                drawCircle(goldDark, s * 0.018f, Offset(rx + r * 0.95f, ey + r * 0.14f), style = Stroke(s * 0.008f))
            }

            // ==================== NECKWEAR (6) ====================
            "neck_polka_bow" -> {
                val ny = a.neckY + s * 0.018f
                val wiggle = sin(wave * 1.2f) * 3.5f
                rotate(degrees = wiggle, pivot = Offset(cx, ny)) {
                    val leftWing = Path().apply {
                        moveTo(cx, ny)
                        cubicTo(cx - s * 0.06f, ny - s * 0.055f, cx - s * 0.135f, ny - s * 0.072f, cx - s * 0.132f, ny)
                        cubicTo(cx - s * 0.135f, ny + s * 0.072f, cx - s * 0.06f, ny + s * 0.055f, cx, ny)
                        close()
                    }
                    val rightWing = Path().apply {
                        moveTo(cx, ny)
                        cubicTo(cx + s * 0.06f, ny - s * 0.055f, cx + s * 0.135f, ny - s * 0.072f, cx + s * 0.132f, ny)
                        cubicTo(cx + s * 0.135f, ny + s * 0.072f, cx + s * 0.06f, ny + s * 0.055f, cx, ny)
                        close()
                    }
                    val bowBrush = Brush.verticalGradient(listOf(Color(0xFFFF6B7A), Color(0xFFE11D48), Color(0xFF9F1239)), startY = ny - s * 0.06f, endY = ny + s * 0.06f)
                    drawPath(leftWing, bowBrush)
                    drawPath(rightWing, bowBrush)
                    // Crisp polka dots
                    listOf(
                        Offset(cx - s * 0.082f, ny - s * 0.020f),
                        Offset(cx - s * 0.068f, ny + s * 0.022f),
                        Offset(cx + s * 0.082f, ny - s * 0.020f),
                        Offset(cx + s * 0.068f, ny + s * 0.022f)
                    ).forEach { drawCircle(Color.White.copy(alpha = 0.92f), s * 0.014f, it) }
                    // Pleat creases
                    drawLine(Color(0xFF881337), Offset(cx - s * 0.022f, ny), Offset(cx - s * 0.055f, ny - s * 0.015f), s * 0.008f, StrokeCap.Round)
                    drawLine(Color(0xFF881337), Offset(cx + s * 0.022f, ny), Offset(cx + s * 0.055f, ny - s * 0.015f), s * 0.008f, StrokeCap.Round)
                    drawPath(leftWing, Color(0xFF881337), style = Stroke(s * 0.012f, join = StrokeJoin.Round))
                    drawPath(rightWing, Color(0xFF881337), style = Stroke(s * 0.012f, join = StrokeJoin.Round))
                    // Sculpted center knot
                    drawRoundRect(Color(0xFFBE123C), Offset(cx - s * 0.028f, ny - s * 0.030f), Size(s * 0.056f, s * 0.060f), CornerRadius(s * 0.020f))
                    drawCircle(Color.White.copy(alpha = 0.45f), s * 0.009f, Offset(cx - s * 0.008f, ny - s * 0.010f))
                    drawRoundRect(Color(0xFF881337), Offset(cx - s * 0.028f, ny - s * 0.030f), Size(s * 0.056f, s * 0.060f), CornerRadius(s * 0.020f), style = Stroke(s * 0.011f))
                }
            }

            "neck_red_bandana" -> {
                val ny = a.neckY
                val flutter = sin(wave * 1.4f) * s * 0.014f
                // Fluttering side knot tail
                val tail = Path().apply {
                    moveTo(cx + s * 0.14f, ny - s * 0.005f)
                    quadraticTo(cx + s * 0.22f, ny + s * 0.015f + flutter, cx + s * 0.24f, ny + s * 0.065f + flutter)
                    quadraticTo(cx + s * 0.19f, ny + s * 0.060f + flutter * 0.6f, cx + s * 0.135f, ny + s * 0.022f)
                    close()
                }
                drawPath(tail, Color(0xFFDC2626))
                drawPath(tail, Color(0xFF7F1D1D), style = Stroke(s * 0.011f, join = StrokeJoin.Round))

                val tri = Path().apply {
                    moveTo(cx - s * 0.185f, ny - s * 0.018f)
                    quadraticTo(cx, ny + s * 0.010f, cx + s * 0.185f, ny - s * 0.018f)
                    quadraticTo(cx + s * 0.10f, ny + s * 0.085f, cx, ny + s * 0.132f)
                    quadraticTo(cx - s * 0.10f, ny + s * 0.085f, cx - s * 0.185f, ny - s * 0.018f)
                    close()
                }
                drawPath(
                    path = tri,
                    brush = Brush.verticalGradient(listOf(Color(0xFFF97316), Color(0xFFE84A3C), Color(0xFFB91C1C)), startY = ny - s * 0.02f, endY = ny + s * 0.135f)
                )
                drawPath(tri, Color(0xFF7F1D1D), style = Stroke(s * 0.014f, join = StrokeJoin.Round))
                // Explorer star-compass crest & stitched trim
                drawMiniStar(cx, ny + s * 0.056f, s * 0.026f, Color(0xFFFFF1D6))
                drawCircle(Color(0xFFFFF1D6), s * 0.009f, Offset(cx - s * 0.068f, ny + s * 0.024f))
                drawCircle(Color(0xFFFFF1D6), s * 0.009f, Offset(cx + s * 0.068f, ny + s * 0.024f))
            }

            "neck_cozy_scarf" -> {
                val ny = a.neckY
                val blueDark = Color(0xFF0E5E7A)
                val stripe = Color(0xFFFFCA3A)
                val swayDeg = sin(wave) * 5.5f

                // Swaying fringed hanging scarf tail
                rotate(degrees = swayDeg, pivot = Offset(cx + s * 0.10f, ny + s * 0.02f)) {
                    val tailRect = Rect(cx + s * 0.058f, ny + s * 0.005f, cx + s * 0.142f, ny + s * 0.175f)
                    drawRoundRect(
                        brush = Brush.verticalGradient(listOf(Color(0xFF22A7D0), Color(0xFF168AAD)), startY = tailRect.top, endY = tailRect.bottom),
                        topLeft = tailRect.topLeft,
                        size = tailRect.size,
                        cornerRadius = CornerRadius(s * 0.024f)
                    )
                    drawLine(stripe, Offset(tailRect.left + s * 0.008f, ny + s * 0.105f), Offset(tailRect.right - s * 0.008f, ny + s * 0.105f), s * 0.022f)
                    drawLine(Color(0xFFFDE68A), Offset(tailRect.left + s * 0.008f, ny + s * 0.140f), Offset(tailRect.right - s * 0.008f, ny + s * 0.140f), s * 0.014f)
                    drawRoundRect(blueDark, tailRect.topLeft, tailRect.size, CornerRadius(s * 0.024f), style = Stroke(s * 0.012f))
                    // Cute yarn fringes
                    for (i in 0 until 4) {
                        val fx = tailRect.left + s * 0.014f + i * s * 0.019f
                        drawLine(stripe, Offset(fx, tailRect.bottom), Offset(fx, tailRect.bottom + s * 0.026f), s * 0.009f, StrokeCap.Round)
                    }
                }

                // Knitted collar wrap with rib texture
                val wrapRect = Rect(cx - s * 0.198f, ny - s * 0.035f, cx + s * 0.198f, ny + s * 0.044f)
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFF38BDF8), Color(0xFF168AAD), blueDark), startY = wrapRect.top, endY = wrapRect.bottom),
                    topLeft = wrapRect.topLeft,
                    size = wrapRect.size,
                    cornerRadius = CornerRadius(s * 0.038f)
                )
                listOf(-0.115f, 0f, 0.115f).forEach { sx ->
                    drawLine(stripe, Offset(cx + sx * s, wrapRect.top + s * 0.008f), Offset(cx + sx * s, wrapRect.bottom - s * 0.008f), s * 0.022f)
                }
                drawRoundRect(blueDark, wrapRect.topLeft, wrapRect.size, CornerRadius(s * 0.038f), style = Stroke(s * 0.013f))
            }

            "neck_daisy_lei" -> {
                val ny = a.neckY + s * 0.012f
                val colors = listOf(Color(0xFFFF85A2), Color(0xFFFFCA3A), Color(0xFFA78BFA), Color(0xFF4ADE80), Color(0xFFFF85A2))
                // Green tropical leaf tufts behind garland blossoms
                for (i in 0 until 4) {
                    val frac = (i - 1.5f) / 2f
                    val lx = cx + frac * s * 0.16f
                    val ly = ny + (1f - frac * frac) * s * 0.040f
                    drawOval(Color(0xFF16A34A), Offset(lx - s * 0.032f, ly - s * 0.016f), Size(s * 0.064f, s * 0.032f))
                }
                for (i in 0 until 5) {
                    val frac = (i - 2) / 2f
                    val bob = sin(wave + i * 0.8f) * s * 0.006f
                    val fx = cx + frac * s * 0.148f
                    val fy = ny + (1f - frac * frac) * s * 0.042f + bob
                    // 5-petal mini blossom
                    for (p in 0 until 5) {
                        val rad = (p * 72.0) * PI / 180.0
                        drawCircle(colors[i], s * 0.022f, Offset(fx + (cos(rad) * s * 0.022f).toFloat(), fy + (sin(rad) * s * 0.022f).toFloat()))
                    }
                    drawCircle(Color(0xFFFFF9DB), s * 0.016f, Offset(fx, fy))
                    drawCircle(Color(0xFFD97706), s * 0.008f, Offset(fx, fy))
                }
            }

            "neck_gold_medal" -> {
                val ny = a.neckY
                // Dual-stripe champion V-ribbon
                val ribbon = Path().apply {
                    moveTo(cx - s * 0.135f, ny - s * 0.022f)
                    lineTo(cx, ny + s * 0.112f)
                    lineTo(cx + s * 0.135f, ny - s * 0.022f)
                }
                drawPath(ribbon, Color(0xFF1D4ED8), style = Stroke(s * 0.038f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                drawPath(ribbon, Color(0xFF60A5FA), style = Stroke(s * 0.014f, cap = StrokeCap.Round, join = StrokeJoin.Round))

                val swing = sin(wave * 0.8f) * 4f
                val mCenter = Offset(cx, ny + s * 0.132f)
                rotate(degrees = swing, pivot = Offset(cx, ny + s * 0.09f)) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFFFF59D), Color(0xFFFFCA3A), Color(0xFFB45309)),
                            center = Offset(mCenter.x - s * 0.018f, mCenter.y - s * 0.020f),
                            radius = s * 0.075f
                        ),
                        radius = s * 0.060f,
                        center = mCenter
                    )
                    drawCircle(Color(0xFF92400E), s * 0.060f, mCenter, style = Stroke(s * 0.013f))
                    drawCircle(Color(0xFFFFE57F), s * 0.044f, mCenter, style = Stroke(s * 0.008f))
                    drawMiniStar(mCenter.x, mCenter.y, s * 0.034f, Color(0xFFFFFBEB))
                    val glint = 0.55f + 0.45f * sin(phase * 2f * PI.toFloat())
                    drawFourPointSparkle(Offset(mCenter.x + s * 0.035f, mCenter.y - s * 0.035f), s * 0.024f * glint, Color.White)
                }
            }

            "neck_royal_ruff" -> {
                val ny = a.neckY + s * 0.012f
                val gold = Color(0xFFFFCA3A)
                val goldDark = Color(0xFF9A5B00)
                for (i in -3..3) {
                    val px = cx + i * s * 0.049f
                    val py = ny + (1f - (i / 3f) * (i / 3f)) * s * 0.038f
                    drawCircle(
                        brush = Brush.radialGradient(listOf(Color(0xFFA855F7), Color(0xFF6B21A8), Color(0xFF4C1D95)), Offset(px, py - s * 0.01f), s * 0.05f),
                        radius = s * 0.044f,
                        center = Offset(px, py)
                    )
                    drawCircle(gold, s * 0.044f, Offset(px, py), style = Stroke(s * 0.012f))
                    // Little pearl bead at each scallop
                    drawCircle(Color(0xFFFFFBEB), s * 0.009f, Offset(px, py + s * 0.032f))
                }
                // Glowing faceted emerald brooch
                val broochCenter = Offset(cx, ny + s * 0.044f)
                val glow = 0.7f + 0.3f * sin(phase * 2f * PI.toFloat())
                drawCircle(Color(0xFF34D399).copy(alpha = 0.30f * glow), s * 0.056f, broochCenter)
                drawGemFacet(broochCenter, s * 0.036f, Color(0xFF059669), Color(0xFFA7F3D0), gold)
                drawCircle(goldDark, s * 0.038f, broochCenter, style = Stroke(s * 0.008f))
            }

            "neck_explorer_compass" -> {
                val ny = a.neckY
                val cord = Path().apply {
                    moveTo(cx - s * 0.135f, ny - s * 0.018f)
                    lineTo(cx, ny + s * 0.098f)
                    lineTo(cx + s * 0.135f, ny - s * 0.018f)
                }
                drawPath(cord, Color(0xFF78350F), style = Stroke(s * 0.024f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                val cCenter = Offset(cx, ny + s * 0.128f)
                val r = s * 0.062f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFFF59D), Color(0xFFFFB703), Color(0xFFB45309)),
                        center = Offset(cCenter.x - r * 0.25f, cCenter.y - r * 0.25f),
                        radius = r * 1.3f
                    ),
                    radius = r,
                    center = cCenter
                )
                drawCircle(Color(0xFF0E4D5C), r * 0.72f, cCenter)
                drawCircle(Color(0xFF78350F), r, cCenter, style = Stroke(s * 0.012f))
                val needleSpin = sin(wave * 1.3f) * 28f
                rotate(degrees = needleSpin, pivot = cCenter) {
                    val north = Path().apply {
                        moveTo(cCenter.x, cCenter.y - r * 0.56f)
                        lineTo(cCenter.x + r * 0.20f, cCenter.y)
                        lineTo(cCenter.x - r * 0.20f, cCenter.y)
                        close()
                    }
                    val south = Path().apply {
                        moveTo(cCenter.x, cCenter.y + r * 0.56f)
                        lineTo(cCenter.x + r * 0.20f, cCenter.y)
                        lineTo(cCenter.x - r * 0.20f, cCenter.y)
                        close()
                    }
                    drawPath(north, Color(0xFFEF4444))
                    drawPath(south, Color(0xFFE2E8F0))
                }
                drawCircle(Color(0xFFFFCA3A), s * 0.012f, cCenter)
            }
            else -> {
                if (!drawSeasonalFrontAccessory(accessoryId, a, anim)) {
                    drawPrestigeFrontAccessory(accessoryId, a, anim)
                }
            }
        }
}

internal fun DrawScope.drawGemFacet(
    center: Offset,
    r: Float,
    fill: Color,
    highlight: Color,
    rim: Color
) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(highlight, fill, Color(0xFF0F172A).copy(alpha = 0.65f)),
            center = Offset(center.x - r * 0.30f, center.y - r * 0.32f),
            radius = r * 1.45f
        ),
        radius = r,
        center = center
    )
    val facet = Path().apply {
        moveTo(center.x, center.y - r * 0.68f)
        lineTo(center.x + r * 0.56f, center.y)
        lineTo(center.x, center.y + r * 0.68f)
        lineTo(center.x - r * 0.56f, center.y)
        close()
    }
    drawPath(facet, Color.White.copy(alpha = 0.25f))
    drawCircle(Color.White.copy(alpha = 0.88f), r * 0.28f, Offset(center.x - r * 0.28f, center.y - r * 0.30f))
    drawCircle(rim, r, center, style = Stroke(r * 0.28f))
}

internal fun DrawScope.drawMiniStar(cx: Float, cy: Float, r: Float, color: Color) {
    val path = Path().apply {
        for (i in 0 until 10) {
            val angle = (-90.0 + i * 36.0) * PI / 180.0
            val rad = if (i % 2 == 0) r else r * 0.44f
            val px = cx + (cos(angle) * rad).toFloat()
            val py = cy + (sin(angle) * rad).toFloat()
            if (i == 0) moveTo(px, py) else lineTo(px, py)
        }
        close()
    }
    drawPath(path, color)
}

internal fun DrawScope.drawStarShape(
    cx: Float,
    cy: Float,
    r: Float,
    fill: Color,
    stroke: Color,
    strokeW: Float
) {
    val path = Path().apply {
        for (i in 0 until 10) {
            val angle = (-90.0 + i * 36.0) * PI / 180.0
            val rad = if (i % 2 == 0) r else r * 0.48f
            val px = cx + (cos(angle) * rad).toFloat()
            val py = cy + (sin(angle) * rad).toFloat()
            if (i == 0) moveTo(px, py) else lineTo(px, py)
        }
        close()
    }
    if (fill != Color.Transparent) drawPath(path, fill)
    if (stroke != Color.Transparent && strokeW > 0f) {
        drawPath(path, stroke, style = Stroke(strokeW, join = StrokeJoin.Round))
    }
}

internal fun DrawScope.drawHeartLens(
    cx: Float,
    cy: Float,
    r: Float,
    fill: Color,
    stroke: Color,
    strokeW: Float
) {
    val path = Path().apply {
        moveTo(cx, cy + r * 0.78f)
        cubicTo(cx - r * 1.12f, cy + r * 0.10f, cx - r * 0.96f, cy - r * 0.86f, cx, cy - r * 0.24f)
        cubicTo(cx + r * 0.96f, cy - r * 0.86f, cx + r * 1.12f, cy + r * 0.10f, cx, cy + r * 0.78f)
        close()
    }
    if (fill != Color.Transparent) drawPath(path, fill)
    if (stroke != Color.Transparent && strokeW > 0f) {
        drawPath(path, stroke, style = Stroke(strokeW, join = StrokeJoin.Round))
    }
}
