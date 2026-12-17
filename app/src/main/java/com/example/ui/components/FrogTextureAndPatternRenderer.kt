package com.example.ui.components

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
import androidx.compose.ui.graphics.lerp
import com.example.domain.frog.FrogPattern
import com.example.domain.frog.FrogTexture
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Renders 11 unmistakably distinct surface patterns cleanly clipped to a frog body or head region.
 * Every pattern has its own bespoke silhouette vocabulary (ringed polka dots, tapered tiger stripes,
 * tiny nose/cheek freckles, faceted harlequin diamonds, pulsing heart belly + cheek mini-hearts,
 * reticulated Amazon dart marbling, angular jungle chevrons, connected galaxy constellations,
 * multi-lobed organic piebald cow patches, and pointed bandit eye-mask + racing stripes).
 */
internal fun DrawScope.drawPatternOnRegion(
    pattern: FrogPattern,
    region: Rect,
    s: Float,
    patColor: Color,
    cheek: Color,
    isBody: Boolean,
    anim: FrogAnimationState = FrogAnimationState.STATIC
) {
    val cx = region.center.x
    val cy = region.center.y
    when (pattern) {
        FrogPattern.NONE -> Unit

        FrogPattern.SPOTS -> {
            // Crisp ringed polka-dots with bright accent halo so they read unmistakably vs freckles & cow patches
            val outer = patColor.copy(alpha = 0.56f)
            val ring = Color.White.copy(alpha = 0.24f)
            val core = patColor.copy(alpha = 0.34f)
            val spots = if (isBody) {
                listOf(
                    Triple(cx - 0.175f * s, cy - 0.055f * s, 0.036f * s),
                    Triple(cx + 0.175f * s, cy - 0.035f * s, 0.031f * s),
                    Triple(cx - 0.145f * s, cy + 0.068f * s, 0.033f * s),
                    Triple(cx + 0.150f * s, cy + 0.075f * s, 0.029f * s),
                    Triple(cx - 0.210f * s, cy + 0.015f * s, 0.022f * s),
                    Triple(cx + 0.205f * s, cy + 0.025f * s, 0.021f * s)
                )
            } else {
                listOf(
                    Triple(cx - 0.068f * s, region.top + 0.052f * s, 0.028f * s),
                    Triple(cx + 0.062f * s, region.top + 0.062f * s, 0.024f * s),
                    Triple(cx - 0.005f * s, region.top + 0.030f * s, 0.020f * s),
                    Triple(cx - 0.135f * s, region.top + 0.095f * s, 0.018f * s),
                    Triple(cx + 0.138f * s, region.top + 0.098f * s, 0.017f * s)
                )
            }
            spots.forEach { (px, py, r) ->
                drawCircle(outer, r, Offset(px, py))
                drawCircle(ring, r * 0.78f, Offset(px, py), style = Stroke(s * 0.005f))
                drawCircle(core, r * 0.48f, Offset(px + r * 0.10f, py + r * 0.10f))
            }
        }

        FrogPattern.STRIPES -> {
            // Bold tapered horizontal tiger stripes across flanks + vertical forehead crown bands
            val c = patColor.copy(alpha = 0.54f)
            val edge = patColor.copy(alpha = 0.28f)
            if (isBody) {
                listOf(-0.070f, 0.012f, 0.094f).forEach { yOff ->
                    val y0 = cy + yOff * s
                    val leftBand = Path().apply {
                        moveTo(region.left - 0.02f * s, y0 - 0.018f * s)
                        quadraticTo(cx - 0.145f * s, y0 + 0.002f * s, cx - 0.098f * s, y0 + 0.016f * s)
                        quadraticTo(cx - 0.150f * s, y0 + 0.026f * s, region.left - 0.02f * s, y0 + 0.018f * s)
                        close()
                    }
                    val rightBand = Path().apply {
                        moveTo(region.right + 0.02f * s, y0 - 0.018f * s)
                        quadraticTo(cx + 0.145f * s, y0 + 0.002f * s, cx + 0.098f * s, y0 + 0.016f * s)
                        quadraticTo(cx + 0.150f * s, y0 + 0.026f * s, region.right + 0.02f * s, y0 + 0.018f * s)
                        close()
                    }
                    drawPath(leftBand, c)
                    drawPath(rightBand, c)
                    drawPath(leftBand, edge, style = Stroke(s * 0.006f))
                    drawPath(rightBand, edge, style = Stroke(s * 0.006f))
                }
            } else {
                listOf(-0.056f, 0f, 0.056f).forEachIndexed { idx, xOff ->
                    val len = if (idx == 1) 0.082f else 0.066f
                    val band = Path().apply {
                        moveTo(cx + (xOff - 0.015f) * s, region.top - 0.01f * s)
                        lineTo(cx + (xOff + 0.015f) * s, region.top - 0.01f * s)
                        quadraticTo(cx + xOff * 0.85f * s, region.top + len * s, cx + xOff * 0.68f * s, region.top + len * s)
                        close()
                    }
                    drawPath(band, c)
                }
            }
        }

        FrogPattern.FRECKLES -> {
            // Delicate warm sun-kissed sprinkle clusters across cheeks & nose bridge (distinct from big Spots)
            val warmFreckle = lerp(patColor, Color(0xFF7C3F18), 0.35f).copy(alpha = 0.68f)
            if (!isBody) {
                val dots = listOf(
                    // Left cheek cluster
                    Triple(-0.158f, 0.006f, 0.010f),
                    Triple(-0.130f, 0.018f, 0.009f),
                    Triple(-0.146f, 0.034f, 0.008f),
                    Triple(-0.110f, 0.004f, 0.007f),
                    // Right cheek cluster
                    Triple(0.158f, 0.006f, 0.010f),
                    Triple(0.130f, 0.018f, 0.009f),
                    Triple(0.146f, 0.034f, 0.008f),
                    Triple(0.110f, 0.004f, 0.007f),
                    // Cute nose-bridge dust sprinkles
                    Triple(-0.032f, -0.012f, 0.007f),
                    Triple(0.000f, -0.020f, 0.008f),
                    Triple(0.032f, -0.012f, 0.007f),
                    Triple(-0.016f, 0.002f, 0.006f),
                    Triple(0.018f, 0.002f, 0.006f)
                )
                dots.forEach { (dx, dy, r) ->
                    drawCircle(warmFreckle, r * s, Offset(cx + dx * s, cy + dy * s))
                }
            } else {
                val bodyDots = listOf(
                    Triple(-0.158f, -0.020f, 0.011f),
                    Triple(-0.184f, 0.018f, 0.009f),
                    Triple(-0.144f, 0.048f, 0.008f),
                    Triple(-0.168f, 0.072f, 0.007f),
                    Triple(0.158f, -0.020f, 0.011f),
                    Triple(0.184f, 0.018f, 0.009f),
                    Triple(0.144f, 0.048f, 0.008f),
                    Triple(0.168f, 0.072f, 0.007f)
                )
                bodyDots.forEach { (dx, dy, r) ->
                    drawCircle(warmFreckle, r * s, Offset(cx + dx * s, cy + dy * s))
                }
            }
        }

        FrogPattern.DIAMONDS -> {
            // Crisp harlequin diamond tiles with bright inner nested diamond facets
            val c = patColor.copy(alpha = 0.56f)
            val inner = Color.White.copy(alpha = 0.36f)
            val spots = if (isBody) {
                listOf(
                    Triple(cx - 0.168f * s, cy - 0.020f * s, 0.038f * s),
                    Triple(cx + 0.168f * s, cy - 0.020f * s, 0.038f * s),
                    Triple(cx - 0.146f * s, cy + 0.072f * s, 0.028f * s),
                    Triple(cx + 0.146f * s, cy + 0.072f * s, 0.028f * s)
                )
            } else {
                listOf(
                    Triple(cx, region.top + 0.052f * s, 0.032f * s),
                    Triple(cx - 0.078f * s, region.top + 0.076f * s, 0.021f * s),
                    Triple(cx + 0.078f * s, region.top + 0.076f * s, 0.021f * s)
                )
            }
            spots.forEach { (px, py, r) ->
                val d = Path().apply {
                    moveTo(px, py - r)
                    lineTo(px + r * 0.82f, py)
                    lineTo(px, py + r)
                    lineTo(px - r * 0.82f, py)
                    close()
                }
                drawPath(d, c)
                val innerD = Path().apply {
                    moveTo(px, py - r * 0.48f)
                    lineTo(px + r * 0.38f, py)
                    lineTo(px, py + r * 0.48f)
                    lineTo(px - r * 0.38f, py)
                    close()
                }
                drawPath(innerD, inner)
            }
        }

        FrogPattern.HEART_BELLY -> {
            // Pulsing glossy heart on the belly PLUS cute tiny rosy heart marks & sparkle glint on the heart!
            val pulse = 1f + anim.throatPulse * 0.055f
            val heartTw = if (anim.isAnimated) 0.50f + 0.50f * ((sin(anim.sparklePhase * 2f * PI.toFloat()) + 1f) * 0.5f) else 0.92f
            if (isBody) {
                val r = 0.062f * s * pulse
                val hy = cy + 0.028f * s
                drawStylizedHeart(Offset(cx, hy), r, cheek.copy(alpha = 0.88f), patColor.copy(alpha = 0.28f), s)
                drawFourPointSparkle(Offset(cx - r * 0.42f, hy - r * 0.34f), 0.018f * s * heartTw, Color.White.copy(alpha = 0.94f * heartTw))
            } else {
                // Cute miniature heart brow emblem
                val rTop = 0.022f * s * pulse
                drawStylizedHeart(
                    Offset(cx, region.top + 0.054f * s),
                    rTop,
                    cheek.copy(alpha = 0.86f),
                    patColor.copy(alpha = 0.25f),
                    s * 0.6f
                )
            }
        }

        FrogPattern.DART_SADDLE -> {
            // Authentic Amazon poison-dart reticulated marble lattice webbing with pulsing iridescent rim veins!
            val pulse = if (anim.isAnimated) 0.55f + 0.45f * ((sin(anim.sparklePhase * 2f * PI.toFloat()) + 1f) * 0.5f) else 0.90f
            val ink = patColor.copy(alpha = 0.72f)
            val brightVein = Color(0xFFE0F7FF).copy(alpha = 0.62f * pulse)
            val webStroke = Stroke(width = s * 0.017f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            val rimStroke = Stroke(width = s * 0.008f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            if (isBody) {
                // Reticulated organic marble web hugging both flanks
                listOf(-1f, 1f).forEach { dir ->
                    val flankWeb = Path().apply {
                        moveTo(cx + dir * 0.24f * s, cy - 0.11f * s)
                        cubicTo(cx + dir * 0.15f * s, cy - 0.08f * s, cx + dir * 0.19f * s, cy - 0.01f * s, cx + dir * 0.12f * s, cy + 0.02f * s)
                        cubicTo(cx + dir * 0.18f * s, cy + 0.06f * s, cx + dir * 0.14f * s, cy + 0.12f * s, cx + dir * 0.22f * s, cy + 0.13f * s)
                    }
                    val branch1 = Path().apply {
                        moveTo(cx + dir * 0.17f * s, cy - 0.045f * s)
                        quadraticTo(cx + dir * 0.22f * s, cy - 0.02f * s, cx + dir * 0.25f * s, cy - 0.04f * s)
                    }
                    val branch2 = Path().apply {
                        moveTo(cx + dir * 0.15f * s, cy + 0.055f * s)
                        quadraticTo(cx + dir * 0.21f * s, cy + 0.04f * s, cx + dir * 0.25f * s, cy + 0.07f * s)
                    }
                    drawPath(flankWeb, ink, style = webStroke)
                    drawPath(branch1, ink, style = webStroke)
                    drawPath(branch2, ink, style = webStroke)
                    drawPath(flankWeb, brightVein, style = rimStroke)
                }
            } else {
                // Jagged reticulated dorsal crown marble net across forehead & temples
                val net = Path().apply {
                    moveTo(cx - 0.14f * s, region.top + 0.02f * s)
                    lineTo(cx - 0.06f * s, region.top + 0.065f * s)
                    lineTo(cx, region.top + 0.032f * s)
                    lineTo(cx + 0.06f * s, region.top + 0.065f * s)
                    lineTo(cx + 0.14f * s, region.top + 0.02f * s)
                }
                val centerFork = Path().apply {
                    moveTo(cx, region.top + 0.032f * s)
                    lineTo(cx, region.top + 0.095f * s)
                }
                drawPath(net, ink, style = webStroke)
                drawPath(centerFork, ink, style = Stroke(width = s * 0.014f, cap = StrokeCap.Round))
                drawPath(net, brightVein, style = rimStroke)
                drawCircle(ink, 0.020f * s, Offset(cx - 0.165f * s, cy + 0.015f * s))
                drawCircle(ink, 0.020f * s, Offset(cx + 0.165f * s, cy + 0.015f * s))
            }
        }

        FrogPattern.CHEVRON_BACK -> {
            // Bold layered angular tropical V-chevrons with subtle traveling highlight pulse!
            val chev = patColor.copy(alpha = 0.58f)
            val stroke = Stroke(width = s * 0.019f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            val phase = anim.sparklePhase
            if (isBody) {
                listOf(-0.072f, 0.010f, 0.092f).forEachIndexed { idx, yOff ->
                    val y0 = cy + yOff * s
                    val glintAlpha = if (anim.isAnimated) 0.16f + 0.28f * ((sin((phase + idx * 0.33f) * 2f * PI.toFloat()) + 1f) * 0.5f) else 0.22f
                    listOf(-1f, 1f).forEach { dir ->
                        val p = Path().apply {
                            moveTo(cx + dir * 0.25f * s, y0 - 0.025f * s)
                            lineTo(cx + dir * 0.155f * s, y0 + 0.010f * s)
                            lineTo(cx + dir * 0.235f * s, y0 + 0.038f * s)
                        }
                        drawPath(p, chev, style = stroke)
                        drawPath(p, Color.White.copy(alpha = glintAlpha), style = Stroke(width = s * 0.006f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    }
                }
            } else {
                listOf(0.028f, 0.064f).forEachIndexed { idx, yOff ->
                    val span = if (idx == 0) 0.096f else 0.068f
                    val p = Path().apply {
                        moveTo(cx - span * s, region.top + yOff * s)
                        lineTo(cx, region.top + (yOff + 0.036f) * s)
                        lineTo(cx + span * s, region.top + yOff * s)
                    }
                    drawPath(p, chev, style = Stroke(width = s * 0.017f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
            }
        }

        FrogPattern.STAR_GALAXY -> {
            // Cosmic twilight nebula veil + connected constellation starlines + golden crescent moon!
            val phase = anim.sparklePhase
            val glow = if (anim.isAnimated) 0.72f + 0.28f * sin(phase * 2f * PI.toFloat()) else 0.94f
            val starGold = Color(0xFFFFF0A6).copy(alpha = 0.92f * glow)
            val starAqua = Color(0xFF72EFDD).copy(alpha = 0.88f)
            val lineTint = Color(0xFFE0F2FE).copy(alpha = 0.42f)

            // Subtle cosmic nebula wash
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x386366F1), Color(0x22A855F7), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = region.width * 0.56f
                ),
                topLeft = region.topLeft,
                size = region.size
            )

            if (isBody) {
                val leftPts = listOf(
                    Offset(cx - 0.165f * s, cy - 0.056f * s),
                    Offset(cx - 0.198f * s, cy + 0.008f * s),
                    Offset(cx - 0.148f * s, cy + 0.068f * s)
                )
                val rightPts = listOf(
                    Offset(cx + 0.168f * s, cy - 0.036f * s),
                    Offset(cx + 0.200f * s, cy + 0.022f * s),
                    Offset(cx + 0.152f * s, cy + 0.074f * s)
                )
                // Delicate constellation connecting lines
                drawLine(lineTint, leftPts[0], leftPts[1], s * 0.005f, StrokeCap.Round)
                drawLine(lineTint, leftPts[1], leftPts[2], s * 0.005f, StrokeCap.Round)
                drawLine(lineTint, rightPts[0], rightPts[1], s * 0.005f, StrokeCap.Round)
                drawLine(lineTint, rightPts[1], rightPts[2], s * 0.005f, StrokeCap.Round)

                drawFourPointSparkle(leftPts[0], 0.027f * s, starGold)
                drawCircle(Color.White.copy(alpha = 0.85f), 0.008f * s, leftPts[1])
                drawFourPointSparkle(leftPts[2], 0.022f * s, starAqua)

                drawFourPointSparkle(rightPts[0], 0.023f * s, starAqua)
                drawCircle(Color.White.copy(alpha = 0.85f), 0.008f * s, rightPts[1])
                drawFourPointSparkle(rightPts[2], 0.026f * s, starGold)
            } else {
                // Golden crescent moon on forehead + flanking constellation stars
                val moonC = Offset(cx, region.top + 0.056f * s)
                val leftStar = Offset(cx - 0.092f * s, region.top + 0.068f * s)
                val rightStar = Offset(cx + 0.092f * s, region.top + 0.068f * s)
                drawLine(lineTint, leftStar, moonC, s * 0.0045f, StrokeCap.Round)
                drawLine(lineTint, moonC, rightStar, s * 0.0045f, StrokeCap.Round)

                drawCircle(starGold, 0.027f * s, moonC)
                drawCircle(patColor.copy(alpha = 0.65f), 0.021f * s, Offset(moonC.x + 0.010f * s, moonC.y - 0.005f * s))
                drawFourPointSparkle(leftStar, 0.020f * s, starAqua)
                drawFourPointSparkle(rightStar, 0.020f * s, starGold)
            }
        }

        FrogPattern.COW_PATCHES -> {
            // Authentic multi-lobed organic piebald/cow-patch silhouettes (zero plain ovals!)
            val patchC = patColor.copy(alpha = 0.56f)
            if (isBody) {
                // Large asymmetrical kidney/clover cow patch on left flank
                val leftCow = Path().apply {
                    moveTo(region.left - 0.01f * s, cy - 0.095f * s)
                    cubicTo(cx - 0.15f * s, cy - 0.125f * s, cx - 0.11f * s, cy - 0.035f * s, cx - 0.155f * s, cy - 0.010f * s)
                    cubicTo(cx - 0.115f * s, cy + 0.025f * s, cx - 0.130f * s, cy + 0.075f * s, cx - 0.195f * s, cy + 0.060f * s)
                    cubicTo(cx - 0.22f * s, cy + 0.052f * s, region.left - 0.02f * s, cy + 0.025f * s, region.left - 0.01f * s, cy - 0.095f * s)
                    close()
                }
                // Irregular wavy dairy-cow patch on lower-right hip
                val rightCow = Path().apply {
                    moveTo(region.right + 0.01f * s, cy - 0.020f * s)
                    cubicTo(cx + 0.14f * s, cy - 0.055f * s, cx + 0.115f * s, cy + 0.025f * s, cx + 0.150f * s, cy + 0.055f * s)
                    cubicTo(cx + 0.115f * s, cy + 0.095f * s, cx + 0.165f * s, cy + 0.140f * s, region.right + 0.02f * s, cy + 0.110f * s)
                    close()
                }
                // Small organic blob on lower-left hip
                val hipBlob = Path().apply {
                    moveTo(cx - 0.155f * s, cy + 0.078f * s)
                    cubicTo(cx - 0.120f * s, cy + 0.062f * s, cx - 0.105f * s, cy + 0.112f * s, cx - 0.145f * s, cy + 0.118f * s)
                    cubicTo(cx - 0.180f * s, cy + 0.122f * s, cx - 0.182f * s, cy + 0.092f * s, cx - 0.155f * s, cy + 0.078f * s)
                    close()
                }
                drawPath(leftCow, patchC)
                drawPath(rightCow, patchC)
                drawPath(hipBlob, patchC)
            } else {
                // Iconic asymmetrical cow patch draped across left forehead + smaller right temple splash
                val browCow = Path().apply {
                    moveTo(cx - 0.16f * s, region.top - 0.01f * s)
                    cubicTo(cx - 0.02f * s, region.top - 0.01f * s, cx + 0.02f * s, region.top + 0.055f * s, cx - 0.045f * s, region.top + 0.075f * s)
                    cubicTo(cx - 0.085f * s, region.top + 0.088f * s, cx - 0.095f * s, region.top + 0.115f * s, cx - 0.165f * s, region.top + 0.095f * s)
                    close()
                }
                val rightSplash = Path().apply {
                    moveTo(cx + 0.095f * s, region.top + 0.018f * s)
                    cubicTo(cx + 0.155f * s, region.top + 0.012f * s, cx + 0.180f * s, region.top + 0.072f * s, cx + 0.125f * s, region.top + 0.080f * s)
                    cubicTo(cx + 0.085f * s, region.top + 0.084f * s, cx + 0.070f * s, region.top + 0.036f * s, cx + 0.095f * s, region.top + 0.018f * s)
                    close()
                }
                drawPath(browCow, patchC)
                drawPath(rightSplash, patchC)
            }
        }

        FrogPattern.MASK_BANDIT -> {
            // Bold pointed raccoon/hero eye-mask wrap across upper face + sleek gleaming racing stripes!
            val maskC = patColor.copy(alpha = 0.66f)
            val rimC = Color.White.copy(alpha = 0.34f)
            val tw = if (anim.isAnimated) 0.50f + 0.50f * ((sin(anim.sparklePhase * 2f * PI.toFloat()) + 1f) * 0.5f) else 0.92f
            if (!isBody) {
                val band = Path().apply {
                    moveTo(region.left - 0.01f * s, region.top + region.height * 0.14f)
                    quadraticTo(cx, region.top + region.height * 0.28f, region.right + 0.01f * s, region.top + region.height * 0.14f)
                    lineTo(region.right + 0.01f * s, region.top + region.height * 0.48f)
                    quadraticTo(cx + 0.07f * s, region.top + region.height * 0.56f, cx, region.top + region.height * 0.44f)
                    quadraticTo(cx - 0.07f * s, region.top + region.height * 0.56f, region.left - 0.01f * s, region.top + region.height * 0.48f)
                    close()
                }
                drawPath(band, maskC)
                drawPath(band, rimC, style = Stroke(s * 0.007f, join = StrokeJoin.Round))
                // Legendary hero-mask starlight glint right on the brow bridge!
                drawFourPointSparkle(Offset(cx, region.top + region.height * 0.30f), 0.022f * s * tw, Color(0xFFFFF59D).copy(alpha = 0.94f * tw))
            } else {
                listOf(-1f, 1f).forEach { dir ->
                    val stripe = Path().apply {
                        moveTo(cx + dir * 0.165f * s, region.top + 0.01f * s)
                        quadraticTo(cx + dir * 0.215f * s, cy, cx + dir * 0.155f * s, region.bottom - 0.02f * s)
                    }
                    drawPath(stripe, maskC, style = Stroke(s * 0.028f, cap = StrokeCap.Round))
                    drawPath(stripe, rimC.copy(alpha = 0.22f + 0.28f * tw), style = Stroke(s * 0.007f, cap = StrokeCap.Round))
                }
            }
        }

        FrogPattern.AURORA_RIBBONS -> {
            // Gently undulating translucent northern-lights ribbons curving across forehead & flanks + ribbon sparkles!
            val wave = if (anim.isAnimated) sin(anim.sparklePhase * 2f * PI.toFloat()) * 0.018f * s else 0f
            val tw = if (anim.isAnimated) 0.55f + 0.45f * ((sin(anim.sparklePhase * 2f * PI.toFloat()) + 1f) * 0.5f) else 0.94f
            val auroraBrush = Brush.linearGradient(
                colors = listOf(Color(0xAA34D399), Color(0xBB38BDF8), Color(0xAAA855F7), Color(0x99F472B6)),
                start = region.topLeft,
                end = region.bottomRight
            )
            if (isBody) {
                listOf(-1f, 1f).forEach { dir ->
                    val ribbon = Path().apply {
                        moveTo(cx + dir * 0.23f * s, region.top + 0.02f * s)
                        cubicTo(
                            cx + dir * 0.12f * s, cy - 0.06f * s + wave,
                            cx + dir * 0.24f * s, cy + 0.04f * s - wave,
                            cx + dir * 0.15f * s, region.bottom - 0.02f * s
                        )
                    }
                    drawPath(ribbon, auroraBrush, style = Stroke(s * 0.036f, cap = StrokeCap.Round))
                    drawPath(ribbon, Color.White.copy(alpha = 0.48f), style = Stroke(s * 0.010f, cap = StrokeCap.Round))
                    drawFourPointSparkle(Offset(cx + dir * 0.18f * s, cy + wave), 0.019f * s * tw, Color(0xFF64DFDF).copy(alpha = 0.94f * tw))
                }
            } else {
                val crownRibbon = Path().apply {
                    moveTo(region.left - 0.01f * s, region.top + 0.065f * s + wave)
                    cubicTo(cx - 0.07f * s, region.top + 0.015f * s - wave, cx + 0.07f * s, region.top + 0.105f * s + wave, region.right + 0.01f * s, region.top + 0.045f * s - wave)
                }
                drawPath(crownRibbon, auroraBrush, style = Stroke(s * 0.032f, cap = StrokeCap.Round))
                drawPath(crownRibbon, Color.White.copy(alpha = 0.52f), style = Stroke(s * 0.009f, cap = StrokeCap.Round))
                drawFourPointSparkle(Offset(cx, region.top + 0.060f * s), 0.018f * s * tw, Color.White.copy(alpha = 0.92f * tw))
            }
        }

        FrogPattern.SACRED_RUNES -> {
            // Glowing animated golden-aqua mystical astral sigils across brow & flanks!
            val pulse = if (anim.isAnimated) 0.68f + 0.32f * ((sin(anim.sparklePhase * 2f * PI.toFloat()) + 1f) * 0.5f) else 0.94f
            val runeGold = Color(0xFFFFE66D).copy(alpha = 0.92f * pulse)
            val runeGlow = Color(0xFF64DFDF).copy(alpha = 0.45f * pulse)
            if (isBody) {
                listOf(-1f, 1f).forEach { dir ->
                    val rx = cx + dir * 0.172f * s
                    val ry = cy + 0.005f * s
                    val r = 0.032f * s
                    val diamond = Path().apply {
                        moveTo(rx, ry - r)
                        lineTo(rx + r * 0.72f, ry)
                        lineTo(rx, ry + r)
                        lineTo(rx - r * 0.72f, ry)
                        close()
                    }
                    drawPath(diamond, runeGlow, style = Stroke(s * 0.018f, join = StrokeJoin.Miter))
                    drawPath(diamond, runeGold, style = Stroke(s * 0.009f, join = StrokeJoin.Miter))
                    drawCircle(Color.White.copy(alpha = 0.92f * pulse), 0.007f * s, Offset(rx, ry))
                    drawLine(runeGold, Offset(rx, ry + r * 1.15f), Offset(rx, ry + r * 2.1f), s * 0.008f, StrokeCap.Round)
                    drawCircle(runeGold, 0.008f * s, Offset(rx, ry - r * 1.45f))
                }
            } else {
                // Illuminated astral brow sigil: crescent + vertical starline + flanking dots
                val sy = region.top + 0.056f * s
                drawArc(
                    color = runeGlow,
                    startAngle = 20f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(cx - 0.056f * s, sy - 0.034f * s),
                    size = Size(0.112f * s, 0.068f * s),
                    style = Stroke(s * 0.018f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = runeGold,
                    startAngle = 20f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(cx - 0.056f * s, sy - 0.034f * s),
                    size = Size(0.112f * s, 0.068f * s),
                    style = Stroke(s * 0.009f, cap = StrokeCap.Round)
                )
                drawFourPointSparkle(Offset(cx, sy - 0.006f * s), 0.022f * s * pulse, Color.White)
                drawCircle(runeGold, 0.008f * s, Offset(cx - 0.088f * s, sy + 0.012f * s))
                drawCircle(runeGold, 0.008f * s, Offset(cx + 0.088f * s, sy + 0.012f * s))
            }
        }
    }
}

private fun DrawScope.drawStylizedHeart(
    center: Offset,
    r: Float,
    fill: Color,
    outline: Color,
    s: Float
) {
    val heart = Path().apply {
        moveTo(center.x, center.y + r * 0.80f)
        cubicTo(center.x - r * 1.15f, center.y + r * 0.10f, center.x - r * 0.98f, center.y - r * 0.86f, center.x, center.y - r * 0.24f)
        cubicTo(center.x + r * 0.98f, center.y - r * 0.86f, center.x + r * 1.15f, center.y + r * 0.10f, center.x, center.y + r * 0.80f)
        close()
    }
    drawPath(heart, fill)
    drawPath(heart, outline, style = Stroke(s * 0.008f, join = StrokeJoin.Round))
    drawOval(
        color = Color.White.copy(alpha = 0.58f),
        topLeft = Offset(center.x - r * 0.58f, center.y - r * 0.42f),
        size = Size(r * 0.34f, r * 0.20f)
    )
}

/**
 * Draws outer contour silhouette reliefs so tactile textures physically reshape or illuminate
 * the frog's silhouette:
 * - BUMPY: protruding 3D toad warts along shoulders, flanks, and cheeks
 * - FUZZY: plush mossy scalloped tufts hugging the outline
 * - SCALY: crisp overlapping dragon/fish ridge fins along outer flanks
 * - CRYSTAL: sharp prismatic faceted glass edge spikes
 * - BIOLUMINESCENT: soft neon firefly halo breathing around the silhouette
 */
internal fun DrawScope.drawOuterTextureSilhouette(
    texture: FrogTexture,
    region: Rect,
    s: Float,
    skin: Color,
    skinDark: Color,
    isBody: Boolean
) {
    val skinLight = lerp(skin, Color.White, 0.28f)
    val strokeW = s * 0.015f
    val w = region.width
    val h = region.height

    when (texture) {
        FrogTexture.BUMPY -> {
            // Protruding 3D toad bumps along the contour
            val cx = region.center.x
            val bumps = if (isBody) {
                listOf(
                    Triple(region.left + w * 0.04f, region.top + h * 0.28f, 0.032f * s),
                    Triple(region.left - w * 0.01f, region.top + h * 0.48f, 0.036f * s),
                    Triple(region.left + w * 0.05f, region.top + h * 0.68f, 0.030f * s),
                    Triple(region.right - w * 0.04f, region.top + h * 0.28f, 0.032f * s),
                    Triple(region.right + w * 0.01f, region.top + h * 0.48f, 0.036f * s),
                    Triple(region.right - w * 0.05f, region.top + h * 0.68f, 0.030f * s)
                )
            } else {
                listOf(
                    Triple(region.left + w * 0.03f, region.top + h * 0.40f, 0.026f * s),
                    Triple(region.left + w * 0.02f, region.top + h * 0.62f, 0.028f * s),
                    Triple(region.right - w * 0.03f, region.top + h * 0.40f, 0.026f * s),
                    Triple(region.right - w * 0.02f, region.top + h * 0.62f, 0.028f * s),
                    Triple(cx - w * 0.14f, region.top + h * 0.03f, 0.023f * s),
                    Triple(cx + w * 0.14f, region.top + h * 0.03f, 0.023f * s)
                )
            }
            bumps.forEach { (bx, by, r) ->
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(skinLight, skin, skinDark),
                        center = Offset(bx - r * 0.30f, by - r * 0.30f),
                        radius = r * 1.35f
                    ),
                    radius = r,
                    center = Offset(bx, by)
                )
                drawCircle(skinDark, r, Offset(bx, by), style = Stroke(strokeW))
            }
        }

        FrogTexture.FUZZY -> {
            // Soft plush mossy scalloped tufts hugging the contour
            val tuftColor = lerp(skin, Color.White, 0.16f)
            val tufts = if (isBody) {
                listOf(
                    Offset(region.left + w * 0.03f, region.top + h * 0.26f) to 0.026f * s,
                    Offset(region.left + w * 0.00f, region.top + h * 0.44f) to 0.028f * s,
                    Offset(region.left + w * 0.02f, region.top + h * 0.62f) to 0.025f * s,
                    Offset(region.right - w * 0.03f, region.top + h * 0.26f) to 0.026f * s,
                    Offset(region.right - w * 0.00f, region.top + h * 0.44f) to 0.028f * s,
                    Offset(region.right - w * 0.02f, region.top + h * 0.62f) to 0.025f * s
                )
            } else {
                listOf(
                    Offset(region.left + w * 0.04f, region.top + h * 0.38f) to 0.022f * s,
                    Offset(region.left + w * 0.02f, region.top + h * 0.56f) to 0.024f * s,
                    Offset(region.right - w * 0.04f, region.top + h * 0.38f) to 0.022f * s,
                    Offset(region.right - w * 0.02f, region.top + h * 0.56f) to 0.024f * s
                )
            }
            tufts.forEach { (pt, r) ->
                drawCircle(tuftColor, r, pt)
                drawCircle(skinDark.copy(alpha = 0.72f), r, pt, style = Stroke(strokeW * 0.8f))
            }
        }

        FrogTexture.SCALY -> {
            // Pointed overlapping dragon-scale serrations along outer torso flanks
            if (isBody) {
                val scaleFill = lerp(skin, skinLight, 0.35f)
                listOf(-1f, 1f).forEach { dir ->
                    val edgeX = if (dir < 0) region.left + w * 0.04f else region.right - w * 0.04f
                    listOf(0.28f, 0.46f, 0.64f).forEach { fy ->
                        val sy = region.top + h * fy
                        val spike = Path().apply {
                            moveTo(edgeX - dir * 0.010f * s, sy - 0.028f * s)
                            lineTo(edgeX + dir * 0.028f * s, sy + 0.008f * s)
                            lineTo(edgeX - dir * 0.008f * s, sy + 0.030f * s)
                            close()
                        }
                        drawPath(spike, scaleFill)
                        drawPath(spike, skinDark, style = Stroke(strokeW * 0.75f, join = StrokeJoin.Round))
                    }
                }
            }
        }

        FrogTexture.CRYSTAL -> {
            // Subtle faceted crystalline edge prism shards on shoulders
            if (isBody) {
                listOf(-1f, 1f).forEach { dir ->
                    val edgeX = if (dir < 0) region.left + w * 0.05f else region.right - w * 0.05f
                    val sy = region.top + h * 0.34f
                    val prism = Path().apply {
                        moveTo(edgeX, sy - 0.036f * s)
                        lineTo(edgeX + dir * 0.030f * s, sy - 0.008f * s)
                        lineTo(edgeX + dir * 0.018f * s, sy + 0.030f * s)
                        lineTo(edgeX - dir * 0.012f * s, sy + 0.024f * s)
                        close()
                    }
                    drawPath(prism, Color(0x99B3F4FF))
                    drawPath(prism, Color.White.copy(alpha = 0.75f), style = Stroke(strokeW * 0.65f, join = StrokeJoin.Miter))
                }
            }
        }

        FrogTexture.BIOLUMINESCENT -> {
            // Tight contour-hugging neon aqua rim glow (stays strictly on the skin contour so Body backdrops stay clear!)
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x4572EFDD), Color(0x1C56CFE1), Color.Transparent),
                    center = region.center,
                    radius = maxOf(w, h) * 0.56f
                ),
                topLeft = Offset(region.left - w * 0.06f, region.top - h * 0.06f),
                size = Size(w * 1.12f, h * 1.12f)
            )
        }

        FrogTexture.HOLOGRAPHIC -> {
            // Tight iridescent rainbow prism contour rim!
            drawOval(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        Color(0x44F472B6),
                        Color(0x44FFE66D),
                        Color(0x4434D399),
                        Color(0x4438BDF8),
                        Color(0x44A855F7),
                        Color(0x44F472B6)
                    ),
                    center = region.center
                ),
                topLeft = Offset(region.left - w * 0.05f, region.top - h * 0.05f),
                size = Size(w * 1.10f, h * 1.10f)
            )
        }

        FrogTexture.NEBULA_AURA -> {
            // Tight contour-hugging cosmic violet-aqua rim sheen (inner mist + starfield live strictly on the skin!)
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x587C3AED), Color(0x2838BDF8), Color.Transparent),
                    center = region.center,
                    radius = maxOf(w, h) * 0.58f
                ),
                topLeft = Offset(region.left - w * 0.07f, region.top - h * 0.07f),
                size = Size(w * 1.14f, h * 1.14f)
            )
        }

        else -> Unit
    }
}

/**
 * Draws 10 genuinely distinct, tactile inner surface textures clipped to a body or head path.
 */
internal fun DrawScope.drawTextureOnRegion(
    texture: FrogTexture,
    region: Rect,
    s: Float,
    skin: Color,
    skinDark: Color,
    isBody: Boolean,
    anim: FrogAnimationState = FrogAnimationState.STATIC
) {
    val skinLight = lerp(skin, Color.White, 0.38f)
    val phase = anim.sparklePhase

    when (texture) {
        FrogTexture.SMOOTH -> {
            // Clean soft velvet satin sheen with warm bounce light
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.18f),
                        Color.Transparent,
                        skinDark.copy(alpha = 0.15f)
                    ),
                    startY = region.top,
                    endY = region.bottom
                ),
                topLeft = region.topLeft,
                size = region.size
            )
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(region.left + region.width * 0.32f, region.top + region.height * 0.22f),
                    radius = region.width * 0.34f
                ),
                topLeft = Offset(region.left + region.width * 0.08f, region.top + region.height * 0.04f),
                size = Size(region.width * 0.46f, region.height * 0.32f)
            )
        }

        FrogTexture.GLOSSY -> {
            // Wet rainforest sheen + glistening animated water dewdrops
            val shimmerShift = sin(phase * 2f * PI.toFloat()) * 0.012f * s
            drawOval(
                brush = Brush.linearGradient(
                    colors = listOf(Color.White.copy(alpha = 0.56f), Color.White.copy(alpha = 0.10f)),
                    start = Offset(region.left + region.width * 0.14f, region.top + region.height * 0.10f),
                    end = Offset(region.left + region.width * 0.42f, region.top + region.height * 0.30f)
                ),
                topLeft = Offset(region.left + region.width * 0.14f + shimmerShift, region.top + region.height * 0.10f),
                size = Size(region.width * 0.28f, region.height * 0.15f)
            )
            drawOval(
                color = Color.White.copy(alpha = 0.34f),
                topLeft = Offset(region.left + region.width * 0.68f - shimmerShift * 0.5f, region.top + region.height * 0.18f),
                size = Size(region.width * 0.14f, region.height * 0.09f)
            )
            val drops = if (isBody) {
                listOf(
                    Triple(0.20f, 0.32f, 0.019f),
                    Triple(0.78f, 0.34f, 0.017f),
                    Triple(0.24f, 0.62f, 0.016f),
                    Triple(0.76f, 0.66f, 0.018f),
                    Triple(0.15f, 0.48f, 0.013f)
                )
            } else {
                listOf(
                    Triple(0.46f, 0.15f, 0.017f),
                    Triple(0.24f, 0.28f, 0.014f),
                    Triple(0.76f, 0.30f, 0.015f)
                )
            }
            drops.forEachIndexed { idx, (fx, fy, rFrac) ->
                val driftY = if (anim.isAnimated) ((phase + idx * 0.25f) % 1f) * 0.012f * s else 0f
                val cx = region.left + region.width * fx
                val cy = region.top + region.height * fy + driftY
                val r = rFrac * s
                drawCircle(skinDark.copy(alpha = 0.28f), r, Offset(cx + r * 0.22f, cy + r * 0.34f))
                drawCircle(Color(0x99E0F7FF), r, Offset(cx, cy))
                drawCircle(Color.White.copy(alpha = 0.94f), r * 0.40f, Offset(cx - r * 0.28f, cy - r * 0.30f))
            }
        }

        FrogTexture.BUMPY -> {
            // Bold, tactile 3D raised toad warts & knobby ridges (cast bottom-right shadow, bright top-left dome)
            val bumps = if (isBody) {
                listOf(
                    Triple(0.16f, 0.24f, 0.026f),
                    Triple(0.84f, 0.24f, 0.026f),
                    Triple(0.24f, 0.40f, 0.023f),
                    Triple(0.76f, 0.40f, 0.023f),
                    Triple(0.15f, 0.56f, 0.025f),
                    Triple(0.85f, 0.56f, 0.025f),
                    Triple(0.25f, 0.72f, 0.021f),
                    Triple(0.75f, 0.72f, 0.021f),
                    Triple(0.36f, 0.22f, 0.018f),
                    Triple(0.64f, 0.22f, 0.018f),
                    Triple(0.20f, 0.34f, 0.015f),
                    Triple(0.80f, 0.34f, 0.015f)
                )
            } else {
                listOf(
                    Triple(0.22f, 0.26f, 0.020f),
                    Triple(0.78f, 0.26f, 0.020f),
                    Triple(0.50f, 0.16f, 0.022f),
                    Triple(0.36f, 0.21f, 0.017f),
                    Triple(0.64f, 0.21f, 0.017f),
                    Triple(0.14f, 0.48f, 0.019f),
                    Triple(0.86f, 0.48f, 0.019f),
                    Triple(0.19f, 0.68f, 0.016f),
                    Triple(0.81f, 0.68f, 0.016f)
                )
            }
            bumps.forEach { (fx, fy, rFrac) ->
                drawRaisedToadBump(
                    center = Offset(region.left + region.width * fx, region.top + region.height * fy),
                    radius = rFrac * s,
                    skin = skin,
                    skinLight = skinLight,
                    skinDark = skinDark,
                    strokeW = s * 0.008f
                )
            }
        }

        FrogTexture.PEBBLED -> {
            // Hammered matte river-stone CONCAVE dimple craters (inverse lighting of raised BUMPY:
            // dark inner top-left bowl shadow + crisp bright bottom-right stone rim!)
            val craterShadow = skinDark.copy(alpha = 0.40f)
            val craterMid = skinDark.copy(alpha = 0.18f)
            val craterRim = Color.White.copy(alpha = 0.42f)
            val pts = if (isBody) {
                listOf(
                    Triple(0.17f, 0.24f, 0.024f),
                    Triple(0.83f, 0.26f, 0.023f),
                    Triple(0.23f, 0.44f, 0.020f),
                    Triple(0.77f, 0.46f, 0.021f),
                    Triple(0.18f, 0.64f, 0.023f),
                    Triple(0.82f, 0.66f, 0.022f),
                    Triple(0.32f, 0.28f, 0.016f),
                    Triple(0.68f, 0.30f, 0.016f),
                    Triple(0.30f, 0.74f, 0.017f),
                    Triple(0.70f, 0.74f, 0.017f)
                )
            } else {
                listOf(
                    Triple(0.30f, 0.20f, 0.019f),
                    Triple(0.50f, 0.14f, 0.020f),
                    Triple(0.70f, 0.20f, 0.019f),
                    Triple(0.16f, 0.42f, 0.018f),
                    Triple(0.84f, 0.42f, 0.018f),
                    Triple(0.22f, 0.64f, 0.015f),
                    Triple(0.78f, 0.64f, 0.015f)
                )
            }
            pts.forEach { (fx, fy, rFrac) ->
                val p = Offset(region.left + region.width * fx, region.top + region.height * fy)
                val rx = rFrac * s * 1.15f
                val ry = rFrac * s * 0.85f
                // Subtle matte recessed stone pocket
                drawOval(
                    color = craterMid,
                    topLeft = Offset(p.x - rx, p.y - ry),
                    size = Size(rx * 2f, ry * 2f)
                )
                // Inner top-left shadow arc (creates unmistakable recessed/dimpled depth!)
                drawArc(
                    color = craterShadow,
                    startAngle = 190f,
                    sweepAngle = 155f,
                    useCenter = false,
                    topLeft = Offset(p.x - rx, p.y - ry),
                    size = Size(rx * 2f, ry * 2f),
                    style = Stroke(width = s * 0.009f, cap = StrokeCap.Round)
                )
                // Bright bottom-right lip catchlight
                drawArc(
                    color = craterRim,
                    startAngle = 15f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(p.x - rx, p.y - ry),
                    size = Size(rx * 2f, ry * 2f),
                    style = Stroke(width = s * 0.008f, cap = StrokeCap.Round)
                )
            }
        }

        FrogTexture.SCALY -> {
            // Overlapping iridescent dragon/pond scales with traveling shimmer wave
            val scaleW = 0.056f * s
            val scaleH = 0.042f * s
            val rows = if (isBody) 6 else 4
            val cols = if (isBody) 7 else 6
            val startY = region.top + region.height * 0.08f
            val rowStep = (region.height * 0.80f) / rows
            val colStep = (region.width * 0.92f) / cols

            for (row in 0 until rows) {
                val stagger = if (row % 2 == 1) colStep * 0.5f else 0f
                for (col in 0 until cols) {
                    val sx = region.left + region.width * 0.04f + col * colStep + stagger
                    val sy = startY + row * rowStep
                    val distFromCenter = abs(sx - region.center.x) / (region.width * 0.5f)
                    val alphaMul = if (isBody && distFromCenter < 0.46f && row >= 2) 0.36f else 0.82f
                    val wave = if (anim.isAnimated) {
                        val w = sin((phase * 2f * PI).toFloat() - row * 0.7f - col * 0.45f)
                        ((w + 1f) * 0.5f) * 0.24f
                    } else 0.08f

                    drawArc(
                        color = lerp(skin, Color.White, 0.34f).copy(alpha = (0.30f + wave) * alphaMul),
                        startAngle = 15f,
                        sweepAngle = 150f,
                        useCenter = false,
                        topLeft = Offset(sx - scaleW / 2f, sy - scaleH / 2f),
                        size = Size(scaleW, scaleH),
                        style = Stroke(width = s * 0.011f, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = skinDark.copy(alpha = 0.46f * alphaMul),
                        startAngle = 18f,
                        sweepAngle = 144f,
                        useCenter = false,
                        topLeft = Offset(sx - scaleW / 2f, sy - scaleH / 2f + s * 0.008f),
                        size = Size(scaleW, scaleH),
                        style = Stroke(width = s * 0.009f, cap = StrokeCap.Round)
                    )
                }
            }
        }

        FrogTexture.FUZZY -> {
            // Soft painterly plush moss/velvet fuzz strokes
            val tuftLight = Color.White.copy(alpha = 0.34f)
            val tuftDark = skinDark.copy(alpha = 0.28f)
            val strokeLen = 0.024f * s
            val strokes = if (isBody) {
                listOf(
                    Offset(0.18f, 0.26f) to -0.35f,
                    Offset(0.24f, 0.36f) to -0.25f,
                    Offset(0.17f, 0.50f) to -0.40f,
                    Offset(0.23f, 0.64f) to -0.20f,
                    Offset(0.82f, 0.26f) to 0.35f,
                    Offset(0.76f, 0.36f) to 0.25f,
                    Offset(0.83f, 0.50f) to 0.40f,
                    Offset(0.77f, 0.64f) to 0.20f,
                    Offset(0.35f, 0.20f) to -0.15f,
                    Offset(0.65f, 0.20f) to 0.15f
                )
            } else {
                listOf(
                    Offset(0.22f, 0.24f) to -0.30f,
                    Offset(0.36f, 0.16f) to -0.12f,
                    Offset(0.50f, 0.14f) to 0.0f,
                    Offset(0.64f, 0.16f) to 0.12f,
                    Offset(0.78f, 0.24f) to 0.30f,
                    Offset(0.15f, 0.46f) to -0.42f,
                    Offset(0.85f, 0.46f) to 0.42f
                )
            }
            strokes.forEach { (normPos, tilt) ->
                val px = region.left + region.width * normPos.x
                val py = region.top + region.height * normPos.y
                val dx = tilt * strokeLen
                val dy = strokeLen
                drawLine(tuftDark, Offset(px, py + s * 0.005f), Offset(px + dx, py + dy + s * 0.005f), s * 0.011f, StrokeCap.Round)
                drawLine(tuftLight, Offset(px, py), Offset(px + dx, py + dy), s * 0.009f, StrokeCap.Round)
            }
        }

        FrogTexture.SHIMMER -> {
            // Animated diagonal pearlescent rainbow-gold iridescent sweep + 4-point stardust sparkles
            val sweepX = region.left + region.width * ((phase * 1.6f) - 0.3f)
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0x66FFF5B8),
                        Color(0x55F9A8D4),
                        Color(0x55C4B5FD),
                        Color.Transparent
                    ),
                    start = Offset(sweepX - region.width * 0.32f, region.top),
                    end = Offset(sweepX + region.width * 0.32f, region.bottom)
                ),
                topLeft = region.topLeft,
                size = region.size
            )

            val pts = if (isBody) {
                listOf(
                    Triple(0.22f, 0.26f, 0.0f),
                    Triple(0.78f, 0.32f, 0.28f),
                    Triple(0.32f, 0.64f, 0.54f),
                    Triple(0.70f, 0.68f, 0.78f),
                    Triple(0.50f, 0.20f, 0.42f)
                )
            } else {
                listOf(
                    Triple(0.28f, 0.26f, 0.15f),
                    Triple(0.72f, 0.28f, 0.62f),
                    Triple(0.48f, 0.16f, 0.85f),
                    Triple(0.18f, 0.56f, 0.38f),
                    Triple(0.82f, 0.56f, 0.08f)
                )
            }
            pts.forEach { (fx, fy, offset) ->
                val twinkle = if (anim.isAnimated) {
                    val v = sin(((phase + offset) * 2f * PI).toFloat())
                    0.55f + 0.45f * ((v + 1f) * 0.5f)
                } else 0.92f
                val p = Offset(region.left + region.width * fx, region.top + region.height * fy)
                val r = 0.026f * s * twinkle
                drawFourPointSparkle(p, r, Color(0xFFFFF4B8).copy(alpha = 0.94f * twinkle))
                drawCircle(Color.White.copy(alpha = 0.88f * twinkle), r * 0.22f, p)
            }
        }

        FrogTexture.CRYSTAL -> {
            // Multi-plane translucent prismatic glass-frog facets with crisp geometric edges
            val pulse = if (anim.isAnimated) {
                0.78f + 0.22f * sin((phase * 2f * PI).toFloat())
            } else 1f
            val facet1 = Path().apply {
                moveTo(region.left + region.width * 0.10f, region.top + region.height * 0.16f)
                lineTo(region.left + region.width * 0.54f, region.top + region.height * 0.06f)
                lineTo(region.left + region.width * 0.36f, region.top + region.height * 0.48f)
                close()
            }
            val facet2 = Path().apply {
                moveTo(region.left + region.width * 0.54f, region.top + region.height * 0.06f)
                lineTo(region.left + region.width * 0.90f, region.top + region.height * 0.38f)
                lineTo(region.left + region.width * 0.54f, region.top + region.height * 0.56f)
                lineTo(region.left + region.width * 0.36f, region.top + region.height * 0.48f)
                close()
            }
            val facet3 = Path().apply {
                moveTo(region.left + region.width * 0.12f, region.top + region.height * 0.54f)
                lineTo(region.left + region.width * 0.36f, region.top + region.height * 0.48f)
                lineTo(region.left + region.width * 0.28f, region.top + region.height * 0.86f)
                close()
            }
            val facet4 = Path().apply {
                moveTo(region.left + region.width * 0.54f, region.top + region.height * 0.56f)
                lineTo(region.left + region.width * 0.88f, region.top + region.height * 0.42f)
                lineTo(region.left + region.width * 0.74f, region.top + region.height * 0.84f)
                close()
            }
            drawPath(facet1, Color.White.copy(alpha = 0.42f * pulse))
            drawPath(facet2, Color(0xFFB3F4FF).copy(alpha = 0.36f * pulse))
            drawPath(facet3, Color(0xFFDDD6FE).copy(alpha = 0.30f * pulse))
            drawPath(facet4, Color.White.copy(alpha = 0.28f))

            val edgeStroke = Stroke(width = s * 0.009f, join = StrokeJoin.Miter)
            drawPath(facet1, Color.White.copy(alpha = 0.62f), style = edgeStroke)
            drawPath(facet2, Color.White.copy(alpha = 0.50f), style = edgeStroke)
            drawPath(facet4, Color(0xFFE0F7FF).copy(alpha = 0.44f), style = edgeStroke)

            val vertex = Offset(region.left + region.width * 0.54f, region.top + region.height * 0.08f)
            drawFourPointSparkle(vertex, 0.025f * s * pulse, Color.White.copy(alpha = 0.92f))
        }

        FrogTexture.BIOLUMINESCENT -> {
            // Interconnected neon firefly bio-vein filaments linking pulsing cyan & amber glow nodes!
            val glowColor = Color(0xFF56F0DC)
            val warmGlow = Color(0xFFFFF59D)
            val nodes = if (isBody) {
                listOf(
                    Triple(0.18f, 0.24f, 0.0f),
                    Triple(0.24f, 0.50f, 0.62f),
                    Triple(0.20f, 0.74f, 0.80f),
                    Triple(0.82f, 0.26f, 0.35f),
                    Triple(0.76f, 0.52f, 0.18f),
                    Triple(0.80f, 0.74f, 0.48f)
                )
            } else {
                listOf(
                    Triple(0.15f, 0.54f, 0.28f),
                    Triple(0.24f, 0.26f, 0.12f),
                    Triple(0.50f, 0.15f, 0.45f),
                    Triple(0.76f, 0.26f, 0.78f),
                    Triple(0.85f, 0.54f, 0.66f)
                )
            }
            val pts = nodes.map { (fx, fy, _) ->
                Offset(region.left + region.width * fx, region.top + region.height * fy)
            }
            val veinGlow = glowColor.copy(alpha = 0.54f)
            val veinCore = Color.White.copy(alpha = 0.60f)
            if (isBody) {
                // Left flank glowing vein chain + right flank glowing vein chain
                listOf(0 to 1, 1 to 2, 3 to 4, 4 to 5).forEach { (a, b) ->
                    drawLine(veinGlow, pts[a], pts[b], s * 0.014f, StrokeCap.Round)
                    drawLine(veinCore, pts[a], pts[b], s * 0.005f, StrokeCap.Round)
                }
            } else {
                // Continuous glowing crown arch across brow and temples
                for (i in 0 until pts.lastIndex) {
                    drawLine(veinGlow, pts[i], pts[i + 1], s * 0.012f, StrokeCap.Round)
                    drawLine(veinCore, pts[i], pts[i + 1], s * 0.0045f, StrokeCap.Round)
                }
            }

            nodes.forEachIndexed { idx, (_, _, offset) ->
                val pulse = if (anim.isAnimated) {
                    0.65f + 0.35f * ((sin(((phase + offset) * 2f * PI).toFloat()) + 1f) * 0.5f)
                } else 0.94f
                val pt = pts[idx]
                val c = if (idx % 2 == 0) glowColor else warmGlow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(c.copy(alpha = 0.90f * pulse), c.copy(alpha = 0.26f * pulse), Color.Transparent),
                        center = pt,
                        radius = 0.040f * s * pulse
                    ),
                    radius = 0.040f * s * pulse,
                    center = pt
                )
                drawCircle(Color.White.copy(alpha = 0.95f * pulse), 0.009f * s, pt)
            }
        }

        FrogTexture.CERAMIC_GLAZE -> {
            // Kiln-fired celadon porcelain: glossy studio-lamp window reflection + fine craquelure glaze hairline cracks!
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.34f),
                        Color.Transparent,
                        Color(0xFFBAE6FD).copy(alpha = 0.22f)
                    ),
                    startY = region.top,
                    endY = region.bottom
                ),
                topLeft = region.topLeft,
                size = region.size
            )

            // Fine artisan celadon porcelain craquelure glaze crackle fissures (makes it unmistakably ceramic vs Glossy!)
            val crackDark = skinDark.copy(alpha = 0.34f)
            val crackHighlight = Color.White.copy(alpha = 0.42f)
            val crackStroke = Stroke(width = s * 0.0065f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            val cracks = if (isBody) {
                listOf(
                    Path().apply {
                        moveTo(region.left + region.width * 0.14f, region.top + region.height * 0.24f)
                        lineTo(region.left + region.width * 0.24f, region.top + region.height * 0.38f)
                        lineTo(region.left + region.width * 0.19f, region.top + region.height * 0.58f)
                        lineTo(region.left + region.width * 0.28f, region.top + region.height * 0.72f)
                    },
                    Path().apply {
                        moveTo(region.left + region.width * 0.24f, region.top + region.height * 0.38f)
                        lineTo(region.left + region.width * 0.35f, region.top + region.height * 0.32f)
                    },
                    Path().apply {
                        moveTo(region.left + region.width * 0.86f, region.top + region.height * 0.28f)
                        lineTo(region.left + region.width * 0.75f, region.top + region.height * 0.44f)
                        lineTo(region.left + region.width * 0.82f, region.top + region.height * 0.64f)
                        lineTo(region.left + region.width * 0.72f, region.top + region.height * 0.78f)
                    },
                    Path().apply {
                        moveTo(region.left + region.width * 0.75f, region.top + region.height * 0.44f)
                        lineTo(region.left + region.width * 0.65f, region.top + region.height * 0.40f)
                    }
                )
            } else {
                listOf(
                    Path().apply {
                        moveTo(region.left + region.width * 0.22f, region.top + region.height * 0.18f)
                        lineTo(region.left + region.width * 0.34f, region.top + region.height * 0.32f)
                        lineTo(region.left + region.width * 0.28f, region.top + region.height * 0.50f)
                    },
                    Path().apply {
                        moveTo(region.left + region.width * 0.78f, region.top + region.height * 0.22f)
                        lineTo(region.left + region.width * 0.68f, region.top + region.height * 0.36f)
                        lineTo(region.left + region.width * 0.75f, region.top + region.height * 0.54f)
                    }
                )
            }
            cracks.forEach { p ->
                drawPath(p, crackDark, style = crackStroke)
                // Tiny offset highlight along crack edge for glazed porcelain depth
                drawPath(
                    Path().apply { addPath(p, Offset(s * 0.004f, s * 0.004f)) },
                    crackHighlight,
                    style = Stroke(width = s * 0.004f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            // Crisp curved studio-window porcelain highlight ribbon with subtle animated glaze shimmer!
            val glazeShift = if (anim.isAnimated) sin(phase * 2f * PI.toFloat()) * 6f else 0f
            drawArc(
                color = Color.White.copy(alpha = 0.86f),
                startAngle = 198f + glazeShift,
                sweepAngle = 58f,
                useCenter = false,
                topLeft = Offset(region.left + region.width * 0.09f, region.top + region.height * 0.07f),
                size = Size(region.width * 0.76f, region.height * 0.68f),
                style = Stroke(width = s * 0.020f, cap = StrokeCap.Round)
            )
            // Secondary studio reflection sparkle dot below ribbon
            val glazeTw = if (anim.isAnimated) 0.55f + 0.45f * ((sin(phase * 2f * PI.toFloat()) + 1f) * 0.5f) else 0.94f
            drawFourPointSparkle(
                Offset(region.left + region.width * 0.20f, region.top + region.height * 0.46f),
                0.020f * s * glazeTw,
                Color.White.copy(alpha = 0.92f * glazeTw)
            )
        }

        FrogTexture.HOLOGRAPHIC -> {
            // Animated sweeping chromatic rainbow-foil holographic sheen + spectral diamond glints!
            val sweep = if (anim.isAnimated) (phase * 1.8f) - 0.4f else 0.48f
            val sx = region.left + region.width * sweep
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0x33F472B6),
                        Color(0x55FFE66D),
                        Color(0x5534D399),
                        Color(0x6638BDF8),
                        Color(0x55A855F7),
                        Color(0x33F472B6)
                    ),
                    start = Offset(sx - region.width * 0.55f, region.top),
                    end = Offset(sx + region.width * 0.55f, region.bottom)
                ),
                topLeft = region.topLeft,
                size = region.size
            )
            // Crisp angled foil-prism highlight ribbons
            drawLine(
                color = Color.White.copy(alpha = 0.58f),
                start = Offset(sx - region.width * 0.18f, region.top),
                end = Offset(sx + region.width * 0.22f, region.bottom),
                strokeWidth = s * 0.032f
            )
            val glintPts = if (isBody) {
                listOf(Triple(0.24f, 0.30f, 0.1f), Triple(0.76f, 0.46f, 0.45f), Triple(0.32f, 0.72f, 0.8f))
            } else {
                listOf(Triple(0.30f, 0.24f, 0.2f), Triple(0.72f, 0.34f, 0.65f))
            }
            glintPts.forEach { (fx, fy, off) ->
                val tw = if (anim.isAnimated) 0.55f + 0.45f * ((sin(((phase + off) * 2f * PI).toFloat()) + 1f) * 0.5f) else 0.94f
                drawFourPointSparkle(
                    Offset(region.left + region.width * fx, region.top + region.height * fy),
                    0.026f * s * tw,
                    Color.White.copy(alpha = 0.95f * tw)
                )
            }
        }

        FrogTexture.NEBULA_AURA -> {
            // Swirling deep-space cosmic mist clouds + twinkling multi-colour starfield!
            val drift = if (anim.isAnimated) sin(phase * 2f * PI.toFloat()) * 0.05f * region.width else 0f
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x706D28D9), Color(0x4038BDF8), Color.Transparent),
                    center = Offset(region.left + region.width * 0.34f + drift, region.top + region.height * 0.36f),
                    radius = region.width * 0.52f
                ),
                topLeft = region.topLeft,
                size = region.size
            )
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x66EC4899), Color(0x308B5CF6), Color.Transparent),
                    center = Offset(region.left + region.width * 0.68f - drift, region.top + region.height * 0.66f),
                    radius = region.width * 0.48f
                ),
                topLeft = region.topLeft,
                size = region.size
            )
            val stars = if (isBody) {
                listOf(
                    Triple(0.20f, 0.24f, 0.0f),
                    Triple(0.78f, 0.28f, 0.25f),
                    Triple(0.26f, 0.54f, 0.50f),
                    Triple(0.74f, 0.60f, 0.75f),
                    Triple(0.50f, 0.18f, 0.40f),
                    Triple(0.32f, 0.78f, 0.62f),
                    Triple(0.68f, 0.76f, 0.88f)
                )
            } else {
                listOf(
                    Triple(0.26f, 0.22f, 0.10f),
                    Triple(0.50f, 0.14f, 0.42f),
                    Triple(0.74f, 0.24f, 0.72f),
                    Triple(0.18f, 0.54f, 0.28f),
                    Triple(0.82f, 0.52f, 0.60f)
                )
            }
            stars.forEachIndexed { idx, (fx, fy, off) ->
                val tw = if (anim.isAnimated) 0.50f + 0.50f * ((sin(((phase + off) * 2f * PI).toFloat()) + 1f) * 0.5f) else 0.95f
                val pt = Offset(region.left + region.width * fx, region.top + region.height * fy)
                val col = when (idx % 3) {
                    0 -> Color(0xFFFFF59D)
                    1 -> Color(0xFF64DFDF)
                    else -> Color.White
                }
                if (idx % 2 == 0) {
                    drawFourPointSparkle(pt, 0.025f * s * tw, col.copy(alpha = 0.96f * tw))
                } else {
                    drawCircle(col.copy(alpha = 0.90f * tw), 0.009f * s * tw, pt)
                }
            }
        }
    }
}

/**
 * Draws a tactile 3D raised bump/wart used on body, head, and haunches when texture == BUMPY.
 */
internal fun DrawScope.drawRaisedToadBump(
    center: Offset,
    radius: Float,
    skin: Color,
    skinLight: Color,
    skinDark: Color,
    strokeW: Float
) {
    drawCircle(
        color = skinDark.copy(alpha = 0.38f),
        radius = radius * 1.06f,
        center = Offset(center.x + radius * 0.22f, center.y + radius * 0.26f)
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(skinLight, skin, skinDark.copy(alpha = 0.88f)),
            center = Offset(center.x - radius * 0.30f, center.y - radius * 0.30f),
            radius = radius * 1.35f
        ),
        radius = radius,
        center = center
    )
    drawCircle(
        color = skinDark.copy(alpha = 0.55f),
        radius = radius,
        center = center,
        style = Stroke(width = strokeW)
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.62f),
        radius = radius * 0.32f,
        center = Offset(center.x - radius * 0.30f, center.y - radius * 0.30f)
    )
}

internal fun DrawScope.drawFourPointSparkle(center: Offset, r: Float, color: Color) {
    val star = Path().apply {
        moveTo(center.x, center.y - r)
        lineTo(center.x + r * 0.28f, center.y - r * 0.28f)
        lineTo(center.x + r, center.y)
        lineTo(center.x + r * 0.28f, center.y + r * 0.28f)
        lineTo(center.x, center.y + r)
        lineTo(center.x - r * 0.28f, center.y + r * 0.28f)
        lineTo(center.x - r, center.y)
        lineTo(center.x - r * 0.28f, center.y - r * 0.28f)
        close()
    }
    drawPath(star, color)
}
