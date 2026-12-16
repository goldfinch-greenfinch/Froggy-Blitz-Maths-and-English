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
import kotlin.math.cos
import kotlin.math.sin

/**
 * Renders rich multi-layered surface patterns (polka spots, tapered stripes, freckles,
 * tropical diamonds, glossy heart belly) cleanly clipped to a frog body or head region.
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
            val outer = patColor.copy(alpha = 0.50f)
            val core = patColor.copy(alpha = 0.30f)
            val spots = if (isBody) {
                listOf(
                    Triple(cx - 0.175f * s, cy - 0.055f * s, 0.038f * s),
                    Triple(cx + 0.175f * s, cy - 0.035f * s, 0.032f * s),
                    Triple(cx - 0.145f * s, cy + 0.068f * s, 0.034f * s),
                    Triple(cx + 0.150f * s, cy + 0.075f * s, 0.029f * s),
                    Triple(cx - 0.210f * s, cy + 0.015f * s, 0.022f * s),
                    Triple(cx + 0.205f * s, cy + 0.025f * s, 0.021f * s)
                )
            } else {
                listOf(
                    Triple(cx - 0.068f * s, region.top + 0.052f * s, 0.029f * s),
                    Triple(cx + 0.062f * s, region.top + 0.062f * s, 0.024f * s),
                    Triple(cx - 0.005f * s, region.top + 0.032f * s, 0.021f * s),
                    Triple(cx - 0.135f * s, region.top + 0.095f * s, 0.018f * s),
                    Triple(cx + 0.138f * s, region.top + 0.098f * s, 0.017f * s)
                )
            }
            spots.forEach { (px, py, r) ->
                drawCircle(outer, r, Offset(px, py))
                drawCircle(core, r * 0.55f, Offset(px + r * 0.12f, py + r * 0.12f))
            }
        }

        FrogPattern.STRIPES -> {
            val c = patColor.copy(alpha = 0.46f)
            val edge = patColor.copy(alpha = 0.24f)
            if (isBody) {
                listOf(-0.065f, 0.015f, 0.095f).forEach { yOff ->
                    val y0 = cy + yOff * s
                    val leftBand = Path().apply {
                        moveTo(region.left - 0.02f * s, y0 - 0.016f * s)
                        quadraticTo(cx - 0.15f * s, y0 + 0.002f * s, cx - 0.105f * s, y0 + 0.018f * s)
                        quadraticTo(cx - 0.155f * s, y0 + 0.024f * s, region.left - 0.02f * s, y0 + 0.016f * s)
                        close()
                    }
                    val rightBand = Path().apply {
                        moveTo(region.right + 0.02f * s, y0 - 0.016f * s)
                        quadraticTo(cx + 0.15f * s, y0 + 0.002f * s, cx + 0.105f * s, y0 + 0.018f * s)
                        quadraticTo(cx + 0.155f * s, y0 + 0.024f * s, region.right + 0.02f * s, y0 + 0.016f * s)
                        close()
                    }
                    drawPath(leftBand, c)
                    drawPath(rightBand, c)
                    drawPath(leftBand, edge, style = Stroke(s * 0.006f))
                    drawPath(rightBand, edge, style = Stroke(s * 0.006f))
                }
            } else {
                listOf(-0.055f, 0f, 0.055f).forEachIndexed { idx, xOff ->
                    val len = if (idx == 1) 0.078f else 0.064f
                    val band = Path().apply {
                        moveTo(cx + (xOff - 0.014f) * s, region.top - 0.01f * s)
                        lineTo(cx + (xOff + 0.014f) * s, region.top - 0.01f * s)
                        quadraticTo(cx + xOff * 0.85f * s, region.top + len * s, cx + xOff * 0.70f * s, region.top + len * s)
                        close()
                    }
                    drawPath(band, c)
                }
            }
        }

        FrogPattern.FRECKLES -> {
            val c = patColor.copy(alpha = 0.56f)
            if (!isBody) {
                val dots = listOf(
                    Triple(-0.158f, 0.008f, 0.011f),
                    Triple(-0.128f, 0.020f, 0.009f),
                    Triple(-0.145f, 0.036f, 0.008f),
                    Triple(-0.108f, 0.006f, 0.007f),
                    Triple(0.158f, 0.008f, 0.011f),
                    Triple(0.128f, 0.020f, 0.009f),
                    Triple(0.145f, 0.036f, 0.008f),
                    Triple(0.108f, 0.006f, 0.007f)
                )
                dots.forEach { (dx, dy, r) ->
                    drawCircle(c, r * s, Offset(cx + dx * s, cy + dy * s))
                }
            } else {
                val bodyDots = listOf(
                    Triple(-0.155f, -0.015f, 0.014f),
                    Triple(-0.180f, 0.030f, 0.011f),
                    Triple(-0.140f, 0.055f, 0.010f),
                    Triple(0.155f, -0.015f, 0.014f),
                    Triple(0.180f, 0.030f, 0.011f),
                    Triple(0.140f, 0.055f, 0.010f)
                )
                bodyDots.forEach { (dx, dy, r) ->
                    drawCircle(c, r * s, Offset(cx + dx * s, cy + dy * s))
                }
            }
        }

        FrogPattern.DIAMONDS -> {
            val c = patColor.copy(alpha = 0.48f)
            val inner = Color.White.copy(alpha = 0.26f)
            val spots = if (isBody) {
                listOf(
                    Triple(cx - 0.165f * s, cy - 0.015f * s, 0.036f * s),
                    Triple(cx + 0.165f * s, cy - 0.015f * s, 0.036f * s),
                    Triple(cx - 0.145f * s, cy + 0.072f * s, 0.025f * s),
                    Triple(cx + 0.145f * s, cy + 0.072f * s, 0.025f * s)
                )
            } else {
                listOf(
                    Triple(cx, region.top + 0.054f * s, 0.030f * s),
                    Triple(cx - 0.075f * s, region.top + 0.075f * s, 0.019f * s),
                    Triple(cx + 0.075f * s, region.top + 0.075f * s, 0.019f * s)
                )
            }
            spots.forEach { (px, py, r) ->
                val d = Path().apply {
                    moveTo(px, py - r)
                    lineTo(px + r * 0.85f, py)
                    lineTo(px, py + r)
                    lineTo(px - r * 0.85f, py)
                    close()
                }
                drawPath(d, c)
                val innerD = Path().apply {
                    moveTo(px, py - r * 0.45f)
                    lineTo(px + r * 0.38f, py)
                    lineTo(px, py + r * 0.45f)
                    lineTo(px - r * 0.38f, py)
                    close()
                }
                drawPath(innerD, inner)
            }
        }

        FrogPattern.HEART_BELLY -> {
            if (isBody) {
                val pulse = 1f + anim.throatPulse * 0.055f
                val r = 0.058f * s * pulse
                val hy = cy + 0.030f * s
                val heart = Path().apply {
                    moveTo(cx, hy + r * 0.80f)
                    cubicTo(cx - r * 1.15f, hy + r * 0.10f, cx - r * 0.98f, hy - r * 0.86f, cx, hy - r * 0.24f)
                    cubicTo(cx + r * 0.98f, hy - r * 0.86f, cx + r * 1.15f, hy + r * 0.10f, cx, hy + r * 0.80f)
                    close()
                }
                drawPath(heart, cheek.copy(alpha = 0.82f))
                drawPath(heart, patColor.copy(alpha = 0.25f), style = Stroke(s * 0.008f, join = StrokeJoin.Round))
                // Glossy heart specular glint
                drawOval(
                    color = Color.White.copy(alpha = 0.55f),
                    topLeft = Offset(cx - r * 0.58f, hy - r * 0.42f),
                    size = Size(r * 0.34f, r * 0.20f)
                )
            }
        }
    }
}

/**
 * Draws outer contour silhouette reliefs so tactile textures like BUMPY and FUZZY physically
 * reshape the frog's outline (bumpy toad warts on flanks/shoulders/cheeks, mossy plush tufts).
 * Drawn right before the main body/head fill so they merge seamlessly into the skin!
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

    when (texture) {
        FrogTexture.BUMPY -> {
            // Protruding 3D toad bumps along the contour so the frog's silhouette looks genuinely bumpy!
            val cx = region.center.x
            val w = region.width
            val h = region.height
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
            val w = region.width
            val h = region.height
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

        else -> Unit
    }
}

/**
 * Draws rich, tactile inner surface textures clipped to a body or head path.
 * Includes animated highlights, dewdrops, 3D raised toad bumps, river pebbles,
 * overlapping dragon scales, plush tufts, twinkling stardust, and prismatic crystal facets!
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
            // Soft velvet satin sheen + subtle warm bottom bounce light
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.20f),
                        Color.Transparent,
                        skinDark.copy(alpha = 0.16f)
                    ),
                    startY = region.top,
                    endY = region.bottom
                ),
                topLeft = region.topLeft,
                size = region.size
            )
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.24f), Color.Transparent),
                    center = Offset(region.left + region.width * 0.32f, region.top + region.height * 0.22f),
                    radius = region.width * 0.36f
                ),
                topLeft = Offset(region.left + region.width * 0.08f, region.top + region.height * 0.04f),
                size = Size(region.width * 0.48f, region.height * 0.34f)
            )
        }

        FrogTexture.GLOSSY -> {
            // Wet glossy specular ribbons + glistening animated water dewdrops
            val shimmerShift = sin(phase * 2f * PI.toFloat()) * 0.012f * s
            drawOval(
                brush = Brush.linearGradient(
                    colors = listOf(Color.White.copy(alpha = 0.56f), Color.White.copy(alpha = 0.12f)),
                    start = Offset(region.left + region.width * 0.14f, region.top + region.height * 0.10f),
                    end = Offset(region.left + region.width * 0.42f, region.top + region.height * 0.30f)
                ),
                topLeft = Offset(region.left + region.width * 0.14f + shimmerShift, region.top + region.height * 0.10f),
                size = Size(region.width * 0.28f, region.height * 0.15f)
            )
            drawOval(
                color = Color.White.copy(alpha = 0.32f),
                topLeft = Offset(region.left + region.width * 0.68f - shimmerShift * 0.5f, region.top + region.height * 0.18f),
                size = Size(region.width * 0.14f, region.height * 0.09f)
            )
            // Sparkling water droplets with bottom shadow + pinpoint highlight
            val drops = if (isBody) {
                listOf(
                    Triple(0.22f, 0.34f, 0.016f),
                    Triple(0.76f, 0.36f, 0.014f),
                    Triple(0.26f, 0.62f, 0.013f),
                    Triple(0.74f, 0.66f, 0.015f)
                )
            } else {
                listOf(
                    Triple(0.46f, 0.16f, 0.015f),
                    Triple(0.26f, 0.28f, 0.012f),
                    Triple(0.74f, 0.30f, 0.013f)
                )
            }
            drops.forEachIndexed { idx, (fx, fy, rFrac) ->
                val driftY = if (anim.isAnimated) ((phase + idx * 0.25f) % 1f) * 0.012f * s else 0f
                val cx = region.left + region.width * fx
                val cy = region.top + region.height * fy + driftY
                val r = rFrac * s
                drawCircle(skinDark.copy(alpha = 0.24f), r, Offset(cx + r * 0.2f, cy + r * 0.32f))
                drawCircle(Color(0x88E0F7FF), r, Offset(cx, cy))
                drawCircle(Color.White.copy(alpha = 0.90f), r * 0.38f, Offset(cx - r * 0.28f, cy - r * 0.30f))
            }
        }

        FrogTexture.BUMPY -> {
            // Bold, tactile 3D raised toad warts & knobby ridges!
            // Each bump has a cast drop-shadow, 3D shaded dome, dark rim edge, and bright top-left highlight.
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
            // Dense river-pebble dimpled texture with soft dual-tone rings
            val dimpleDark = skinDark.copy(alpha = 0.28f)
            val dimpleLight = Color.White.copy(alpha = 0.26f)
            val pts = if (isBody) {
                listOf(
                    Triple(0.18f, 0.26f, 0.020f),
                    Triple(0.82f, 0.28f, 0.019f),
                    Triple(0.24f, 0.46f, 0.016f),
                    Triple(0.76f, 0.48f, 0.017f),
                    Triple(0.20f, 0.66f, 0.019f),
                    Triple(0.80f, 0.68f, 0.018f),
                    Triple(0.32f, 0.30f, 0.013f),
                    Triple(0.68f, 0.32f, 0.013f),
                    Triple(0.30f, 0.74f, 0.014f),
                    Triple(0.70f, 0.74f, 0.014f)
                )
            } else {
                listOf(
                    Triple(0.32f, 0.20f, 0.016f),
                    Triple(0.50f, 0.14f, 0.017f),
                    Triple(0.68f, 0.20f, 0.016f),
                    Triple(0.18f, 0.40f, 0.015f),
                    Triple(0.82f, 0.40f, 0.015f),
                    Triple(0.24f, 0.62f, 0.013f),
                    Triple(0.76f, 0.62f, 0.013f)
                )
            }
            pts.forEach { (fx, fy, rFrac) ->
                val p = Offset(region.left + region.width * fx, region.top + region.height * fy)
                val r = rFrac * s
                drawOval(dimpleDark, Offset(p.x - r, p.y - r * 0.78f), Size(r * 2f, r * 1.56f))
                drawOval(dimpleLight, Offset(p.x - r * 0.65f, p.y - r * 0.56f), Size(r * 0.9f, r * 0.55f))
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
                    // Keep middle belly softly toned so the frog's belly still reads clearly
                    val distFromCenter = kotlin.math.abs(sx - region.center.x) / (region.width * 0.5f)
                    val alphaMul = if (isBody && distFromCenter < 0.46f && row >= 2) 0.36f else 0.78f
                    val wave = if (anim.isAnimated) {
                        val w = sin((phase * 2f * PI).toFloat() - row * 0.7f - col * 0.45f)
                        ((w + 1f) * 0.5f) * 0.24f
                    } else 0.08f

                    // Scale crescent fill + crisp dark rim
                    drawArc(
                        color = lerp(skin, Color.White, 0.32f).copy(alpha = (0.28f + wave) * alphaMul),
                        startAngle = 15f,
                        sweepAngle = 150f,
                        useCenter = false,
                        topLeft = Offset(sx - scaleW / 2f, sy - scaleH / 2f),
                        size = Size(scaleW, scaleH),
                        style = Stroke(width = s * 0.011f, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = skinDark.copy(alpha = 0.42f * alphaMul),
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
            val tuftLight = Color.White.copy(alpha = 0.30f)
            val tuftDark = skinDark.copy(alpha = 0.24f)
            val strokeLen = 0.022f * s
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
                drawLine(tuftDark, Offset(px, py + s * 0.005f), Offset(px + dx, py + dy + s * 0.005f), s * 0.010f, StrokeCap.Round)
                drawLine(tuftLight, Offset(px, py), Offset(px + dx, py + dy), s * 0.009f, StrokeCap.Round)
            }
        }

        FrogTexture.SHIMMER -> {
            // Animated diagonal pearl-gold iridescent sheen + twinkling 4-point stardust sparkles
            val sweepX = region.left + region.width * ((phase * 1.6f) - 0.3f)
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0x55FFF5B8),
                        Color(0x44C4B5FD),
                        Color.Transparent
                    ),
                    start = Offset(sweepX - region.width * 0.28f, region.top),
                    end = Offset(sweepX + region.width * 0.28f, region.bottom)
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
                } else 0.9f
                val p = Offset(region.left + region.width * fx, region.top + region.height * fy)
                val r = 0.025f * s * twinkle
                drawFourPointSparkle(p, r, Color(0xFFFFF4B8).copy(alpha = 0.92f * twinkle))
                drawCircle(Color.White.copy(alpha = 0.85f * twinkle), r * 0.22f, p)
            }
        }

        FrogTexture.CRYSTAL -> {
            // Multi-plane translucent prismatic glass-frog facets with animated light glint
            val pulse = if (anim.isAnimated) {
                0.75f + 0.25f * sin((phase * 2f * PI).toFloat())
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
            drawPath(facet1, Color.White.copy(alpha = 0.38f * pulse))
            drawPath(facet2, Color(0xFFB3F4FF).copy(alpha = 0.32f * pulse))
            drawPath(facet3, Color(0xFFDDD6FE).copy(alpha = 0.26f * pulse))
            drawPath(facet4, Color.White.copy(alpha = 0.24f))

            // Crisp prismatic facet edge ridges
            val edgeStroke = Stroke(width = s * 0.008f, join = StrokeJoin.Round)
            drawPath(facet1, Color.White.copy(alpha = 0.52f), style = edgeStroke)
            drawPath(facet2, Color.White.copy(alpha = 0.42f), style = edgeStroke)
            drawPath(facet4, Color(0xFFE0F7FF).copy(alpha = 0.35f), style = edgeStroke)

            // Animated crystal glint sparkle at central vertex
            val vertex = Offset(region.left + region.width * 0.54f, region.top + region.height * 0.08f)
            drawFourPointSparkle(vertex, 0.024f * s * pulse, Color.White.copy(alpha = 0.88f))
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
    // 1. Cast drop shadow slightly bottom-right
    drawCircle(
        color = skinDark.copy(alpha = 0.38f),
        radius = radius * 1.06f,
        center = Offset(center.x + radius * 0.22f, center.y + radius * 0.26f)
    )
    // 2. Shaded 3D dome
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(skinLight, skin, skinDark.copy(alpha = 0.88f)),
            center = Offset(center.x - radius * 0.30f, center.y - radius * 0.30f),
            radius = radius * 1.35f
        ),
        radius = radius,
        center = center
    )
    // 3. Subtle contour ring for crisp readability at any size
    drawCircle(
        color = skinDark.copy(alpha = 0.55f),
        radius = radius,
        center = center,
        style = Stroke(width = strokeW)
    )
    // 4. Crisp top-left specular highlight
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
