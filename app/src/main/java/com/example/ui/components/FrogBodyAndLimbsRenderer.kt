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
import androidx.compose.ui.graphics.lerp
import com.example.domain.frog.FrogBodyStyle
import com.example.domain.frog.FrogLegStyle
import com.example.domain.frog.FrogTexture
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Builds sculpted, 100% distinct organic torso silhouettes for all 9 [FrogBodyStyle]s —
 * zero shared fallbacks or generic ovals!
 */
internal fun buildDetailedBodyPath(
    ox: Float,
    oy: Float,
    s: Float,
    style: FrogBodyStyle,
    bodyRect: Rect
): Path {
    val cx = ox + 0.50f * s
    val r = bodyRect
    val w = r.width
    val h = r.height
    return when (style) {
        FrogBodyStyle.PLUMP_PEAR -> Path().apply {
            // Classic pear: narrower shoulders flaring smoothly to a cosy rounded lower tummy
            moveTo(cx, r.top)
            cubicTo(cx + w * 0.34f, r.top + h * 0.02f, r.right, r.top + h * 0.54f, cx + w * 0.46f, r.bottom - h * 0.12f)
            cubicTo(cx + w * 0.34f, r.bottom + h * 0.03f, cx - w * 0.34f, r.bottom + h * 0.03f, cx - w * 0.46f, r.bottom - h * 0.12f)
            cubicTo(r.left, r.top + h * 0.54f, cx - w * 0.34f, r.top + h * 0.02f, cx, r.top)
            close()
        }

        FrogBodyStyle.ROUND_CHUBBY -> Path().apply {
            // Ultra-round plush mochi orb bulging wide right across the equator!
            moveTo(cx, r.top - h * 0.02f)
            cubicTo(cx + w * 0.54f, r.top - h * 0.02f, r.right + 0.018f * s, r.top + h * 0.48f, r.right - w * 0.04f, r.bottom - h * 0.16f)
            cubicTo(cx + w * 0.42f, r.bottom + h * 0.06f, cx - w * 0.42f, r.bottom + h * 0.06f, r.left + w * 0.04f, r.bottom - h * 0.16f)
            cubicTo(r.left - 0.018f * s, r.top + h * 0.48f, cx - w * 0.54f, r.top - h * 0.02f, cx, r.top - h * 0.02f)
            close()
        }

        FrogBodyStyle.SLEEK_ATHLETIC -> Path().apply {
            // Nimble inverted V-taper gymnast torso: crisp athletic shoulders tapering to a trim waist
            moveTo(cx, r.top)
            cubicTo(cx + w * 0.50f, r.top, r.right + 0.016f * s, r.top + h * 0.24f, r.right - w * 0.08f, r.top + h * 0.56f)
            cubicTo(cx + w * 0.34f, r.bottom, cx - w * 0.34f, r.bottom, r.left + w * 0.08f, r.top + h * 0.56f)
            cubicTo(r.left - 0.016f * s, r.top + h * 0.24f, cx - w * 0.50f, r.top, cx, r.top)
            close()
        }

        FrogBodyStyle.LONG_DART -> Path().apply {
            // Graceful hourglass rainforest dart-frog silhouette with noticeably cinched mid-waist!
            moveTo(cx, r.top)
            cubicTo(cx + w * 0.44f, r.top + h * 0.04f, r.right + 0.008f * s, r.top + h * 0.24f, cx + w * 0.36f, r.top + h * 0.54f)
            cubicTo(r.right + 0.006f * s, r.top + h * 0.78f, cx + w * 0.38f, r.bottom + h * 0.02f, cx, r.bottom + h * 0.02f)
            cubicTo(cx - w * 0.38f, r.bottom + h * 0.02f, r.left - 0.006f * s, r.top + h * 0.78f, cx - w * 0.36f, r.top + h * 0.54f)
            cubicTo(r.left - 0.008f * s, r.top + h * 0.24f, cx - w * 0.44f, r.top + h * 0.04f, cx, r.top)
            close()
        }

        FrogBodyStyle.WIDE_BULLFROG -> Path().apply {
            // Broad heroic barrel-chested bullfrog trapezoid widest across the mighty upper chest!
            moveTo(cx, r.top - h * 0.01f)
            cubicTo(cx + w * 0.56f, r.top - h * 0.01f, r.right + 0.022f * s, r.top + h * 0.32f, r.right - w * 0.04f, r.bottom - h * 0.16f)
            cubicTo(cx + w * 0.36f, r.bottom + h * 0.02f, cx - w * 0.36f, r.bottom + h * 0.02f, r.left + w * 0.04f, r.bottom - h * 0.16f)
            cubicTo(r.left - 0.022f * s, r.top + h * 0.32f, cx - w * 0.56f, r.top - h * 0.01f, cx, r.top - h * 0.01f)
            close()
        }

        FrogBodyStyle.MOSSY_HUNCH -> Path().apply {
            // Organic woodland-toad hunched silhouette with raised scalloped mossy shoulder mounds
            moveTo(cx, r.top - 0.008f * s)
            cubicTo(cx + w * 0.24f, r.top - 0.022f * s, cx + w * 0.48f, r.top - 0.024f * s, r.right + 0.012f * s, r.top + h * 0.24f)
            quadraticTo(r.right + 0.024f * s, r.top + h * 0.44f, r.right - w * 0.02f, r.top + h * 0.62f)
            cubicTo(r.right + 0.006f * s, r.bottom - h * 0.08f, cx + w * 0.34f, r.bottom + h * 0.04f, cx, r.bottom + h * 0.02f)
            cubicTo(cx - w * 0.34f, r.bottom + h * 0.04f, r.left - 0.006f * s, r.bottom - h * 0.08f, r.left + w * 0.02f, r.top + h * 0.62f)
            quadraticTo(r.left - 0.024f * s, r.top + h * 0.44f, r.left - 0.012f * s, r.top + h * 0.24f)
            cubicTo(cx - w * 0.48f, r.top - 0.024f * s, cx - w * 0.24f, r.top - 0.022f * s, cx, r.top - 0.008f * s)
            close()
        }

        FrogBodyStyle.TINY_TADPOLE -> Path().apply {
            // Compact petite rounded baby-tadpole teardrop torso (paired with swishing tail!)
            moveTo(cx, r.top + h * 0.02f)
            cubicTo(cx + w * 0.48f, r.top + h * 0.04f, r.right + 0.006f * s, r.top + h * 0.46f, cx + w * 0.38f, r.bottom - h * 0.10f)
            cubicTo(cx + w * 0.22f, r.bottom + h * 0.03f, cx - w * 0.22f, r.bottom + h * 0.03f, cx - w * 0.38f, r.bottom - h * 0.10f)
            cubicTo(r.left - 0.006f * s, r.top + h * 0.46f, cx - w * 0.48f, r.top + h * 0.04f, cx, r.top + h * 0.02f)
            close()
        }

        FrogBodyStyle.BUBBLE_SAC -> Path().apply {
            // Proud singing croaker torso — full inflated upper throat tapering neatly to grounded hips
            moveTo(cx, r.top)
            cubicTo(cx + w * 0.54f, r.top + h * 0.04f, r.right + 0.016f * s, r.top + h * 0.42f, cx + w * 0.40f, r.bottom - h * 0.12f)
            cubicTo(cx + w * 0.28f, r.bottom + h * 0.03f, cx - w * 0.28f, r.bottom + h * 0.03f, cx - w * 0.40f, r.bottom - h * 0.12f)
            cubicTo(r.left - 0.016f * s, r.top + h * 0.42f, cx - w * 0.54f, r.top + h * 0.04f, cx, r.top)
            close()
        }

        FrogBodyStyle.ROYAL_PUFF -> Path().apply {
            // Regal puffed-out pigeon-chest silhouette with buoyant scalloped plush upper chest!
            moveTo(cx, r.top)
            cubicTo(cx + w * 0.46f, r.top, r.right + 0.016f * s, r.top + h * 0.26f, r.right - w * 0.01f, r.top + h * 0.50f)
            cubicTo(r.right + 0.010f * s, r.top + h * 0.72f, cx + w * 0.44f, r.bottom + h * 0.02f, cx, r.bottom + h * 0.04f)
            cubicTo(cx - w * 0.44f, r.bottom + h * 0.02f, r.left - 0.010f * s, r.top + h * 0.72f, r.left + w * 0.01f, r.top + h * 0.50f)
            cubicTo(r.left - 0.016f * s, r.top + h * 0.26f, cx - w * 0.46f, r.top, cx, r.top)
            close()
        }

        FrogBodyStyle.CRYSTAL_SHELL -> Path().apply {
            // Faceted hexagonal crystal-armoured torso silhouette with crisp beveled shoulders!
            moveTo(cx, r.top - h * 0.01f)
            lineTo(cx + w * 0.40f, r.top + h * 0.08f)
            lineTo(r.right + 0.012f * s, r.top + h * 0.42f)
            lineTo(r.right - w * 0.08f, r.bottom - h * 0.14f)
            lineTo(cx + w * 0.22f, r.bottom + h * 0.03f)
            lineTo(cx - w * 0.22f, r.bottom + h * 0.03f)
            lineTo(r.left + w * 0.08f, r.bottom - h * 0.14f)
            lineTo(r.left - 0.012f * s, r.top + h * 0.42f)
            lineTo(cx - w * 0.40f, r.top + h * 0.08f)
            close()
        }

        FrogBodyStyle.ASTRAL_CLOAK -> Path().apply {
            // Sleek levitating mystic lantern-tapered torso designed to float inside its cosmic orbit ring!
            moveTo(cx, r.top)
            cubicTo(cx + w * 0.44f, r.top + h * 0.02f, r.right + 0.008f * s, r.top + h * 0.34f, cx + w * 0.38f, r.bottom - h * 0.16f)
            quadraticTo(cx, r.bottom + h * 0.08f, cx - w * 0.38f, r.bottom - h * 0.16f)
            cubicTo(r.left - 0.008f * s, r.top + h * 0.34f, cx - w * 0.44f, r.top + h * 0.02f, cx, r.top)
            close()
        }
    }
}

internal fun DrawScope.drawDetailedBodyBelly(
    ox: Float,
    oy: Float,
    s: Float,
    style: FrogBodyStyle,
    belly: Color,
    bellyWarm: Color,
    skinDark: Color,
    anim: FrogAnimationState
) {
    val cx = ox + 0.50f * s
    val bellyTopColor = lerp(belly, Color.White, 0.26f)

    when (style) {
        FrogBodyStyle.PLUMP_PEAR -> {
            val bellyRect = Rect(cx - 0.148f * s, oy + 0.562f * s, cx + 0.148f * s, oy + 0.806f * s)
            drawOval(
                brush = Brush.verticalGradient(listOf(bellyTopColor, belly, bellyWarm), bellyRect.top, bellyRect.bottom),
                topLeft = bellyRect.topLeft,
                size = bellyRect.size
            )
            drawArc(
                color = skinDark.copy(alpha = 0.15f),
                startAngle = 20f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(bellyRect.left + bellyRect.width * 0.14f, bellyRect.top + bellyRect.height * 0.46f),
                size = Size(bellyRect.width * 0.72f, bellyRect.height * 0.42f),
                style = Stroke(s * 0.007f, cap = StrokeCap.Round)
            )
            drawOval(skinDark.copy(alpha = 0.18f), bellyRect.topLeft, bellyRect.size, style = Stroke(s * 0.008f))
        }

        FrogBodyStyle.ROUND_CHUBBY -> {
            // Huge full-moon circular chubby belly + adorable squishy side tummy dimples!
            val rOrb = 0.165f * s
            val orbCenter = Offset(cx, oy + 0.692f * s)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(bellyTopColor, belly, bellyWarm),
                    center = Offset(cx - 0.03f * s, orbCenter.y - 0.04f * s),
                    radius = rOrb * 1.25f
                ),
                radius = rOrb,
                center = orbCenter
            )
            drawCircle(skinDark.copy(alpha = 0.20f), rOrb, orbCenter, style = Stroke(s * 0.009f))
            // Squishy mochi tummy-roll creases on left & right sides
            listOf(-1f, 1f).forEach { dir ->
                drawArc(
                    color = skinDark.copy(alpha = 0.28f),
                    startAngle = if (dir < 0) 130f else -40f,
                    sweepAngle = 90f,
                    useCenter = false,
                    topLeft = Offset(cx + dir * 0.188f * s - 0.036f * s, oy + 0.648f * s),
                    size = Size(0.072f * s, 0.078f * s),
                    style = Stroke(s * 0.010f, cap = StrokeCap.Round)
                )
            }
        }

        FrogBodyStyle.SLEEK_ATHLETIC -> {
            // Sporty V-tapered athletic chest/belly shield + sculpted pectoral tone arcs
            val vBelly = Path().apply {
                moveTo(cx - 0.132f * s, oy + 0.562f * s)
                quadraticTo(cx, oy + 0.542f * s, cx + 0.132f * s, oy + 0.562f * s)
                cubicTo(cx + 0.126f * s, oy + 0.680f * s, cx + 0.068f * s, oy + 0.786f * s, cx, oy + 0.802f * s)
                cubicTo(cx - 0.068f * s, oy + 0.786f * s, cx - 0.126f * s, oy + 0.680f * s, cx - 0.132f * s, oy + 0.562f * s)
                close()
            }
            drawPath(vBelly, Brush.verticalGradient(listOf(bellyTopColor, belly, bellyWarm), oy + 0.545f * s, oy + 0.802f * s))
            drawPath(vBelly, skinDark.copy(alpha = 0.22f), style = Stroke(s * 0.009f, join = StrokeJoin.Round))
            // Crisp athletic chevron chest contour lines
            listOf(-1f, 1f).forEach { dir ->
                drawArc(
                    color = skinDark.copy(alpha = 0.24f),
                    startAngle = if (dir < 0) 20f else 100f,
                    sweepAngle = 60f,
                    useCenter = false,
                    topLeft = Offset(cx + dir * 0.048f * s - 0.052f * s, oy + 0.580f * s),
                    size = Size(0.104f * s, 0.060f * s),
                    style = Stroke(s * 0.009f, cap = StrokeCap.Round)
                )
            }
        }

        FrogBodyStyle.LONG_DART -> {
            // Slender tapered diamond-stripe belly + luminous high-contrast dorsolateral ridges!
            val dartBelly = Path().apply {
                moveTo(cx, oy + 0.544f * s)
                cubicTo(cx + 0.098f * s, oy + 0.590f * s, cx + 0.072f * s, oy + 0.665f * s, cx + 0.090f * s, oy + 0.735f * s)
                quadraticTo(cx + 0.048f * s, oy + 0.804f * s, cx, oy + 0.812f * s)
                quadraticTo(cx - 0.048f * s, oy + 0.804f * s, cx - 0.090f * s, oy + 0.735f * s)
                cubicTo(cx - 0.072f * s, oy + 0.665f * s, cx - 0.098f * s, oy + 0.590f * s, cx, oy + 0.544f * s)
                close()
            }
            drawPath(dartBelly, Brush.verticalGradient(listOf(bellyTopColor, belly, bellyWarm), oy + 0.544f * s, oy + 0.812f * s))
            drawPath(dartBelly, skinDark.copy(alpha = 0.24f), style = Stroke(s * 0.008f))
            // Gleaming twin rainforest dart-frog dorsolateral stripe ridges
            listOf(-1f, 1f).forEach { dir ->
                val ridge = Path().apply {
                    moveTo(cx + dir * 0.118f * s, oy + 0.520f * s)
                    quadraticTo(cx + dir * 0.148f * s, oy + 0.655f * s, cx + dir * 0.116f * s, oy + 0.790f * s)
                }
                drawPath(ridge, Color.White.copy(alpha = 0.54f), style = Stroke(s * 0.015f, cap = StrokeCap.Round))
                drawPath(ridge, skinDark.copy(alpha = 0.22f), style = Stroke(s * 0.006f, cap = StrokeCap.Round))
            }
        }

        FrogBodyStyle.WIDE_BULLFROG -> {
            // Massive broad bullfrog belly plate + muscular twin chest shelves + proud throat band
            val plate = Path().apply {
                moveTo(cx - 0.188f * s, oy + 0.578f * s)
                quadraticTo(cx, oy + 0.540f * s, cx + 0.188f * s, oy + 0.578f * s)
                cubicTo(cx + 0.212f * s, oy + 0.680f * s, cx + 0.180f * s, oy + 0.795f * s, cx, oy + 0.808f * s)
                cubicTo(cx - 0.180f * s, oy + 0.795f * s, cx - 0.212f * s, oy + 0.680f * s, cx - 0.188f * s, oy + 0.578f * s)
                close()
            }
            drawPath(plate, Brush.verticalGradient(listOf(bellyTopColor, belly, bellyWarm), oy + 0.540f * s, oy + 0.808f * s))
            drawPath(plate, skinDark.copy(alpha = 0.24f), style = Stroke(s * 0.010f))
            // Broad twin muscular pectoral shelves
            listOf(-1f, 1f).forEach { dir ->
                drawArc(
                    color = skinDark.copy(alpha = 0.26f),
                    startAngle = 15f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(cx + dir * 0.072f * s - 0.068f * s, oy + 0.584f * s),
                    size = Size(0.136f * s, 0.066f * s),
                    style = Stroke(s * 0.012f, cap = StrokeCap.Round)
                )
            }
            // Subtle horizontal bullfrog rib lines across lower belly
            drawLine(
                color = skinDark.copy(alpha = 0.18f),
                start = Offset(cx - 0.115f * s, oy + 0.706f * s),
                end = Offset(cx + 0.115f * s, oy + 0.706f * s),
                strokeWidth = s * 0.008f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = skinDark.copy(alpha = 0.16f),
                start = Offset(cx - 0.088f * s, oy + 0.752f * s),
                end = Offset(cx + 0.088f * s, oy + 0.752f * s),
                strokeWidth = s * 0.008f,
                cap = StrokeCap.Round
            )
        }

        FrogBodyStyle.MOSSY_HUNCH -> {
            // Woodland forest toad: scalloped organic bark-belly + mossy shoulder ridge tufts!
            val mossyBelly = Path().apply {
                moveTo(cx, oy + 0.562f * s)
                quadraticTo(cx + 0.082f * s, oy + 0.548f * s, cx + 0.145f * s, oy + 0.592f * s)
                quadraticTo(cx + 0.195f * s, oy + 0.655f * s, cx + 0.155f * s, oy + 0.742f * s)
                quadraticTo(cx + 0.095f * s, oy + 0.812f * s, cx, oy + 0.806f * s)
                quadraticTo(cx - 0.095f * s, oy + 0.812f * s, cx - 0.155f * s, oy + 0.742f * s)
                quadraticTo(cx - 0.195f * s, oy + 0.655f * s, cx - 0.145f * s, oy + 0.592f * s)
                quadraticTo(cx - 0.082f * s, oy + 0.548f * s, cx, oy + 0.562f * s)
                close()
            }
            drawPath(mossyBelly, Brush.verticalGradient(listOf(bellyTopColor, belly, bellyWarm), oy + 0.550f * s, oy + 0.810f * s))
            drawPath(mossyBelly, skinDark.copy(alpha = 0.28f), style = Stroke(s * 0.010f, join = StrokeJoin.Round))
            // Prominent hunched mossy shoulder ridges & woodland leaf-patch accents
            val mossTint = lerp(belly, Color(0xFF4ADE80), 0.36f)
            listOf(-1f, 1f).forEach { dir ->
                drawOval(
                    color = mossTint.copy(alpha = 0.52f),
                    topLeft = Offset(cx + dir * 0.195f * s - 0.052f * s, oy + 0.515f * s),
                    size = Size(0.104f * s, 0.072f * s)
                )
                drawArc(
                    color = skinDark.copy(alpha = 0.36f),
                    startAngle = if (dir < 0) 125f else 5f,
                    sweepAngle = 55f,
                    useCenter = false,
                    topLeft = Offset(cx + dir * 0.148f * s - 0.062f * s, oy + 0.530f * s),
                    size = Size(0.124f * s, 0.102f * s),
                    style = Stroke(s * 0.013f, cap = StrokeCap.Round)
                )
            }
        }

        FrogBodyStyle.TINY_TADPOLE -> {
            // Cute petite round baby-frog belly spot leaving lots of room for the swishing tail
            val bellyRect = Rect(cx - 0.114f * s, oy + 0.588f * s, cx + 0.114f * s, oy + 0.774f * s)
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.88f), belly, bellyWarm),
                    center = Offset(cx - 0.02f * s, oy + 0.655f * s),
                    radius = 0.135f * s
                ),
                topLeft = bellyRect.topLeft,
                size = bellyRect.size
            )
            drawOval(skinDark.copy(alpha = 0.20f), bellyRect.topLeft, bellyRect.size, style = Stroke(s * 0.008f))
        }

        FrogBodyStyle.BUBBLE_SAC -> {
            // Base lower tummy behind the giant vocal sac
            val bellyRect = Rect(cx - 0.155f * s, oy + 0.610f * s, cx + 0.155f * s, oy + 0.810f * s)
            drawOval(
                brush = Brush.verticalGradient(listOf(belly, bellyWarm), bellyRect.top, bellyRect.bottom),
                topLeft = bellyRect.topLeft,
                size = bellyRect.size
            )
            // Iconic giant translucent inflated singing frog vocal bubble sac!
            val expand = 1f + anim.throatPulse * 0.18f
            val sacW = 0.340f * s * expand
            val sacH = 0.182f * s * expand
            val sacY = oy + 0.534f * s
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.90f),
                        lerp(belly, Color(0xFF7DD3FC), 0.42f).copy(alpha = 0.88f),
                        lerp(bellyWarm, Color(0xFF38BDF8), 0.28f).copy(alpha = 0.74f)
                    ),
                    center = Offset(cx - sacW * 0.16f, sacY + sacH * 0.28f),
                    radius = sacW * 0.68f
                ),
                topLeft = Offset(cx - sacW / 2f, sacY),
                size = Size(sacW, sacH)
            )
            // Crisp soap-bubble specular highlight crescent & pinpoint glint
            drawArc(
                color = Color.White.copy(alpha = 0.90f),
                startAngle = 200f,
                sweepAngle = 78f,
                useCenter = false,
                topLeft = Offset(cx - sacW * 0.38f, sacY + sacH * 0.12f),
                size = Size(sacW * 0.76f, sacH * 0.72f),
                style = Stroke(s * 0.015f, cap = StrokeCap.Round)
            )
            drawCircle(Color.White.copy(alpha = 0.88f), 0.014f * s, Offset(cx + sacW * 0.24f, sacY + sacH * 0.66f))
            drawOval(
                color = skinDark.copy(alpha = 0.46f),
                topLeft = Offset(cx - sacW / 2f, sacY),
                size = Size(sacW, sacH),
                style = Stroke(s * 0.012f)
            )
        }

        FrogBodyStyle.ROYAL_PUFF -> {
            // Unmistakable plush scalloped puff-chest ruff + quilted scalloped royal belly apron!
            val apron = Path().apply {
                moveTo(cx - 0.165f * s, oy + 0.585f * s)
                quadraticTo(cx, oy + 0.555f * s, cx + 0.165f * s, oy + 0.585f * s)
                cubicTo(cx + 0.185f * s, oy + 0.685f * s, cx + 0.155f * s, oy + 0.790f * s, cx + 0.075f * s, oy + 0.798f * s)
                quadraticTo(cx, oy + 0.822f * s, cx - 0.075f * s, oy + 0.798f * s)
                cubicTo(cx - 0.155f * s, oy + 0.790f * s, cx - 0.185f * s, oy + 0.685f * s, cx - 0.165f * s, oy + 0.585f * s)
                close()
            }
            drawPath(apron, Brush.verticalGradient(listOf(Color(0xFFFFFDF0), belly, bellyWarm), oy + 0.560f * s, oy + 0.818f * s))
            // Plush vertical quilted belly pleats
            listOf(-0.075f, 0f, 0.075f).forEach { px ->
                drawLine(
                    color = skinDark.copy(alpha = 0.20f),
                    start = Offset(cx + px * s, oy + 0.618f * s),
                    end = Offset(cx + px * s * 0.88f, oy + 0.790f * s),
                    strokeWidth = s * 0.008f,
                    cap = StrokeCap.Round
                )
            }
            drawPath(apron, skinDark.copy(alpha = 0.30f), style = Stroke(s * 0.010f, join = StrokeJoin.Round))

            // Prominent triple-cloud puffed chest collar pillows across the upper chest!
            val puffColors = listOf(Color.White, lerp(belly, Color(0xFFFFF5CC), 0.45f), bellyWarm)
            listOf(
                Triple(-0.095f, 0.578f, 0.064f),
                Triple(0.095f, 0.578f, 0.064f),
                Triple(0f, 0.584f, 0.074f)
            ).forEach { (dx, dy, rPuff) ->
                val pc = Offset(cx + dx * s, oy + dy * s)
                drawOval(
                    brush = Brush.radialGradient(puffColors, Offset(pc.x - rPuff * 0.25f * s, pc.y - rPuff * 0.28f * s), rPuff * 1.4f * s),
                    topLeft = Offset(pc.x - rPuff * s, pc.y - rPuff * 0.68f * s),
                    size = Size(rPuff * 2f * s, rPuff * 1.36f * s)
                )
                drawOval(
                    color = skinDark.copy(alpha = 0.38f),
                    topLeft = Offset(pc.x - rPuff * s, pc.y - rPuff * 0.68f * s),
                    size = Size(rPuff * 2f * s, rPuff * 1.36f * s),
                    style = Stroke(s * 0.009f)
                )
            }
        }

        FrogBodyStyle.CRYSTAL_SHELL -> {
            // Faceted glowing amethyst-prism chest gem plate pulsing softly with internal crystal light!
            val pulse = if (anim.isAnimated) 0.80f + 0.20f * sin(anim.sparklePhase * 2f * PI.toFloat()) else 0.94f
            val hexPlate = Path().apply {
                moveTo(cx, oy + 0.556f * s)
                lineTo(cx + 0.132f * s, oy + 0.614f * s)
                lineTo(cx + 0.118f * s, oy + 0.742f * s)
                lineTo(cx, oy + 0.804f * s)
                lineTo(cx - 0.118f * s, oy + 0.742f * s)
                lineTo(cx - 0.132f * s, oy + 0.614f * s)
                close()
            }
            drawPath(
                path = hexPlate,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFF3E8FF), lerp(belly, Color(0xFFC084FC), 0.38f), lerp(bellyWarm, Color(0xFF7DD3FC), 0.32f)),
                    startY = oy + 0.556f * s,
                    endY = oy + 0.804f * s
                )
            )
            // Internal prism facet lines + glowing heart diamond core
            drawLine(Color.White.copy(alpha = 0.68f), Offset(cx, oy + 0.556f * s), Offset(cx, oy + 0.804f * s), s * 0.006f)
            drawLine(Color.White.copy(alpha = 0.56f), Offset(cx - 0.132f * s, oy + 0.614f * s), Offset(cx + 0.118f * s, oy + 0.742f * s), s * 0.005f)
            drawLine(Color.White.copy(alpha = 0.56f), Offset(cx + 0.132f * s, oy + 0.614f * s), Offset(cx - 0.118f * s, oy + 0.742f * s), s * 0.005f)
            drawPath(hexPlate, Color(0xFF9333EA).copy(alpha = 0.52f), style = Stroke(s * 0.010f, join = StrokeJoin.Miter))
            drawFourPointSparkle(Offset(cx, oy + 0.678f * s), 0.042f * s * pulse, Color.White.copy(alpha = 0.92f * pulse))
        }

        FrogBodyStyle.ASTRAL_CLOAK -> {
            // Deep cosmic twilight belly shield with pulsing golden-cyan astral starlight sigil!
            val pulse = if (anim.isAnimated) 0.76f + 0.24f * sin(anim.sparklePhase * 2f * PI.toFloat()) else 0.94f
            val shield = Path().apply {
                moveTo(cx, oy + 0.548f * s)
                cubicTo(cx + 0.142f * s, oy + 0.578f * s, cx + 0.125f * s, oy + 0.725f * s, cx, oy + 0.798f * s)
                cubicTo(cx - 0.125f * s, oy + 0.725f * s, cx - 0.142f * s, oy + 0.578f * s, cx, oy + 0.548f * s)
                close()
            }
            drawPath(
                path = shield,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF312E81), Color(0xFF1E1B4B), Color(0xFF0F172A)),
                    startY = oy + 0.548f * s,
                    endY = oy + 0.798f * s
                )
            )
            drawPath(shield, Color(0xFFFFE66D).copy(alpha = 0.78f), style = Stroke(s * 0.009f, join = StrokeJoin.Round))
            // Glowing astral rune emblem in chest center
            val rc = Offset(cx, oy + 0.672f * s)
            drawCircle(Color(0xFF64DFDF).copy(alpha = 0.72f * pulse), 0.052f * s, rc, style = Stroke(s * 0.007f))
            drawFourPointSparkle(rc, 0.048f * s * pulse, Color(0xFFFFF0A6).copy(alpha = 0.95f))
            drawCircle(Color.White, 0.010f * s, rc)
        }
    }

    // Subtle animated throat shimmer on non-bubble-sac bodies
    if (style != FrogBodyStyle.BUBBLE_SAC && style != FrogBodyStyle.ROYAL_PUFF && style != FrogBodyStyle.ASTRAL_CLOAK) {
        val sacScale = if (style == FrogBodyStyle.WIDE_BULLFROG) 1.0f else 0.70f
        val sacExpand = 1f + anim.throatPulse * (if (style == FrogBodyStyle.WIDE_BULLFROG) 0.14f else 0.07f)
        val sacW = 0.20f * s * sacScale * sacExpand
        val sacH = 0.082f * s * sacScale * sacExpand
        val sacY = oy + 0.550f * s
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.40f), belly.copy(alpha = 0.22f), Color.Transparent),
                center = Offset(cx, sacY + sacH * 0.35f),
                radius = sacW * 0.65f
            ),
            topLeft = Offset(cx - sacW / 2f, sacY),
            size = Size(sacW, sacH)
        )
    }
}

/**
 * Glowing faceted amethyst-cyan crystal shoulder spires rising behind [FrogBodyStyle.CRYSTAL_SHELL].
 */
internal fun DrawScope.drawCrystalShellBackSpires(
    cx: Float,
    oy: Float,
    s: Float,
    skinLight: Color,
    anim: FrogAnimationState
) {
    val glow = if (anim.isAnimated) 0.78f + 0.22f * sin(anim.sparklePhase * 2f * PI.toFloat()) else 0.95f
    val crystalLight = Color(0xFFE9D5FF)
    val crystalMid = Color(0xFFA855F7)
    val crystalCyan = Color(0xFF38BDF8)
    val crystalEdge = Color(0xFF581C87)

    listOf(-1f, 1f).forEach { dir ->
        val bigCrystal = Path().apply {
            moveTo(cx + dir * 0.175f * s, oy + 0.585f * s)
            lineTo(cx + dir * 0.345f * s, oy + 0.470f * s)
            lineTo(cx + dir * 0.375f * s, oy + 0.525f * s)
            lineTo(cx + dir * 0.245f * s, oy + 0.648f * s)
            close()
        }
        val smallCrystal = Path().apply {
            moveTo(cx + dir * 0.215f * s, oy + 0.635f * s)
            lineTo(cx + dir * 0.365f * s, oy + 0.578f * s)
            lineTo(cx + dir * 0.345f * s, oy + 0.652f * s)
            lineTo(cx + dir * 0.225f * s, oy + 0.692f * s)
            close()
        }
        drawPath(
            bigCrystal,
            Brush.linearGradient(
                listOf(crystalMid, crystalLight, crystalCyan),
                Offset(cx + dir * 0.18f * s, oy + 0.60f * s),
                Offset(cx + dir * 0.37f * s, oy + 0.48f * s)
            )
        )
        drawPath(smallCrystal, Brush.linearGradient(listOf(crystalCyan, lerp(crystalLight, skinLight, 0.25f)), Offset(cx + dir * 0.22f * s, oy + 0.65f * s), Offset(cx + dir * 0.36f * s, oy + 0.58f * s)))
        drawPath(bigCrystal, crystalEdge, style = Stroke(s * 0.011f, join = StrokeJoin.Miter))
        drawPath(smallCrystal, crystalEdge, style = Stroke(s * 0.010f, join = StrokeJoin.Miter))
        // Crisp animated prism glint on crystal tip
        drawFourPointSparkle(
            Offset(cx + dir * 0.352f * s, oy + 0.474f * s),
            0.025f * s * glow,
            Color.White.copy(alpha = 0.94f * glow)
        )
    }
}

/**
 * Back arc of the tilted luminous levitation ring wrapping around [FrogBodyStyle.ASTRAL_CLOAK].
 */
internal fun DrawScope.drawAstralCloakRingBack(
    cx: Float,
    oy: Float,
    s: Float,
    anim: FrogAnimationState
) {
    val ringY = oy + 0.680f * s
    val tilt = -12f + if (anim.isAnimated) sin(anim.sparklePhase * 2f * PI.toFloat()) * 4f else 0f
    val rx = 0.335f * s
    val ry = 0.092f * s
    rotate(degrees = tilt, pivot = Offset(cx, ringY)) {
        drawArc(
            color = Color(0xFF64DFDF).copy(alpha = 0.72f),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(cx - rx, ringY - ry),
            size = Size(rx * 2f, ry * 2f),
            style = Stroke(width = s * 0.014f, cap = StrokeCap.Round)
        )
    }
}

/**
 * Front arc + gliding stardust orb of the tilted levitation ring wrapping in front of [FrogBodyStyle.ASTRAL_CLOAK].
 */
internal fun DrawScope.drawAstralCloakRingFront(
    cx: Float,
    oy: Float,
    s: Float,
    anim: FrogAnimationState
) {
    val ringY = oy + 0.680f * s
    val tilt = -12f + if (anim.isAnimated) sin(anim.sparklePhase * 2f * PI.toFloat()) * 4f else 0f
    val rx = 0.335f * s
    val ry = 0.092f * s
    rotate(degrees = tilt, pivot = Offset(cx, ringY)) {
        drawArc(
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0xFF64DFDF), Color(0xFFFFE66D), Color.White, Color(0xFFF472B6), Color(0xFF64DFDF)),
                startX = cx - rx,
                endX = cx + rx
            ),
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(cx - rx, ringY - ry),
            size = Size(rx * 2f, ry * 2f),
            style = Stroke(width = s * 0.015f, cap = StrokeCap.Round)
        )
        val orbPhase = if (anim.isAnimated) anim.sparklePhase else 0.25f
        val orbAng = orbPhase * PI.toFloat()
        val ox = cx + cos(orbAng) * rx
        val oyOrb = ringY + sin(orbAng) * ry
        drawFourPointSparkle(Offset(ox, oyOrb), 0.026f * s, Color(0xFFFFF59D))
    }
}

internal fun DrawScope.drawDetailedTadpoleTail(
    ox: Float,
    oy: Float,
    s: Float,
    skin: Color,
    skinLight: Color,
    skinDark: Color,
    anim: FrogAnimationState
) {
    val root = Offset(ox + 0.63f * s, oy + 0.72f * s)
    rotate(degrees = anim.tailWagDeg, pivot = root) {
        val fin = Path().apply {
            moveTo(ox + 0.62f * s, oy + 0.75f * s)
            cubicTo(ox + 0.89f * s, oy + 0.83f * s, ox + 0.96f * s, oy + 0.59f * s, ox + 0.85f * s, oy + 0.53f * s)
            cubicTo(ox + 0.79f * s, oy + 0.64f * s, ox + 0.72f * s, oy + 0.63f * s, ox + 0.62f * s, oy + 0.65f * s)
            close()
        }
        drawPath(fin, skinLight.copy(alpha = 0.62f))
        drawPath(fin, skinDark.copy(alpha = 0.68f), style = Stroke(s * 0.012f, join = StrokeJoin.Round))

        val core = Path().apply {
            moveTo(ox + 0.62f * s, oy + 0.73f * s)
            quadraticTo(ox + 0.84f * s, oy + 0.74f * s, ox + 0.85f * s, oy + 0.585f * s)
            quadraticTo(ox + 0.77f * s, oy + 0.680f * s, ox + 0.63f * s, oy + 0.675f * s)
            close()
        }
        drawPath(
            path = core,
            brush = Brush.linearGradient(
                colors = listOf(skin, skinLight),
                start = root,
                end = Offset(ox + 0.85f * s, oy + 0.58f * s)
            )
        )
        drawPath(core, skinDark, style = Stroke(s * 0.012f, join = StrokeJoin.Round))
    }
}

internal fun DrawScope.drawDetailedBackLegs(
    ox: Float,
    oy: Float,
    s: Float,
    style: FrogLegStyle,
    texture: FrogTexture,
    skin: Color,
    skinLight: Color,
    skinDark: Color,
    belly: Color,
    anim: FrogAnimationState = FrogAnimationState.STATIC
) {
    val cx = ox + 0.50f * s
    val strokeW = s * 0.016f

    fun DrawScope.drawHaunch(hx: Float, hy: Float, w: Float, h: Float, dir: Float) {
        val rect = Rect(hx - w / 2f, hy - h / 2f, hx + w / 2f, hy + h / 2f)
        val haunchPath = Path().apply { addOval(rect) }
        drawPath(
            path = haunchPath,
            brush = Brush.radialGradient(
                colors = listOf(skinLight, skin, skinDark),
                center = Offset(hx - dir * w * 0.12f, hy - h * 0.22f),
                radius = w * 0.78f
            )
        )
        if (texture == FrogTexture.BUMPY) {
            drawRaisedToadBump(
                center = Offset(hx + dir * w * 0.24f, hy - h * 0.14f),
                radius = 0.020f * s,
                skin = skin,
                skinLight = skinLight,
                skinDark = skinDark,
                strokeW = s * 0.007f
            )
            drawRaisedToadBump(
                center = Offset(hx + dir * w * 0.30f, hy + h * 0.12f),
                radius = 0.016f * s,
                skin = skin,
                skinLight = skinLight,
                skinDark = skinDark,
                strokeW = s * 0.007f
            )
        } else if (texture == FrogTexture.GLOSSY || texture == FrogTexture.CERAMIC_GLAZE) {
            drawOval(
                color = Color.White.copy(alpha = 0.44f),
                topLeft = Offset(hx - w * 0.18f, hy - h * 0.34f),
                size = Size(w * 0.34f, h * 0.20f)
            )
        } else if (texture == FrogTexture.BIOLUMINESCENT) {
            drawCircle(Color(0xFF72EFDD).copy(alpha = 0.78f), 0.014f * s, Offset(hx + dir * w * 0.22f, hy - h * 0.12f))
        }
        drawArc(
            color = skinDark.copy(alpha = 0.45f),
            startAngle = if (dir > 0) 210f else -30f,
            sweepAngle = 70f,
            useCenter = false,
            topLeft = Offset(hx - w * 0.34f, hy - h * 0.26f),
            size = Size(w * 0.68f, h * 0.64f),
            style = Stroke(s * 0.010f, cap = StrokeCap.Round)
        )
        drawOval(skinDark, rect.topLeft, rect.size, style = Stroke(strokeW))
    }

    when (style) {
        FrogLegStyle.CLASSIC_WEBBED -> {
            listOf(-1f, 1f).forEach { dir ->
                val hx = cx + dir * 0.215f * s
                val hy = oy + 0.73f * s
                drawHaunch(hx, hy, 0.215f * s, 0.168f * s, dir)

                val footX = cx + dir * 0.268f * s
                val footY = oy + 0.822f * s
                val web = Path().apply {
                    moveTo(footX - dir * 0.055f * s, footY)
                    lineTo(footX + dir * 0.075f * s, footY - 0.022f * s)
                    quadraticTo(footX + dir * 0.068f * s, footY + 0.018f * s, footX + dir * 0.042f * s, footY + 0.022f * s)
                    quadraticTo(footX + dir * 0.010f * s, footY + 0.028f * s, footX - dir * 0.020f * s, footY + 0.024f * s)
                    close()
                }
                drawPath(web, lerp(skin, belly, 0.34f))
                drawPath(web, skinDark, style = Stroke(strokeW * 0.85f, join = StrokeJoin.Round))

                val toes = listOf(
                    Offset(footX + dir * 0.072f * s, footY - 0.014f * s) to 0.024f * s,
                    Offset(footX + dir * 0.038f * s, footY + 0.012f * s) to 0.025f * s,
                    Offset(footX - dir * 0.004f * s, footY + 0.019f * s) to 0.023f * s
                )
                toes.forEach { (pt, r) ->
                    drawCircle(skin, r, pt)
                    drawCircle(skinLight.copy(alpha = 0.7f), r * 0.42f, Offset(pt.x - r * 0.22f, pt.y - r * 0.25f))
                    drawCircle(skinDark, r, pt, style = Stroke(strokeW * 0.72f))
                }
            }
        }

        FrogLegStyle.CHUBBY_STUBBY -> {
            // Adorable tucked stubby paws with visible pastel toe beans & main paw cushion!
            val beanTint = lerp(belly, Color(0xFFFFB5C8), 0.42f)
            listOf(-1f, 1f).forEach { dir ->
                val hx = cx + dir * 0.195f * s
                val hy = oy + 0.755f * s
                drawHaunch(hx, hy, 0.185f * s, 0.128f * s, dir)

                // Cute rounded upturned stubby paw pad showing off toe beans!
                val pawX = cx + dir * 0.252f * s
                val pawY = oy + 0.808f * s
                drawOval(
                    brush = Brush.radialGradient(listOf(skinLight, skin), Offset(pawX, pawY - 0.01f * s), 0.068f * s),
                    topLeft = Offset(pawX - 0.056f * s, pawY - 0.042f * s),
                    size = Size(0.112f * s, 0.084f * s)
                )
                drawOval(skinDark, Offset(pawX - 0.056f * s, pawY - 0.042f * s), Size(0.112f * s, 0.084f * s), style = Stroke(strokeW * 0.88f))
                // Main cushion pad + 3 tiny cute pastel toe beans
                drawCircle(beanTint, 0.021f * s, Offset(pawX - dir * 0.006f * s, pawY + 0.010f * s))
                listOf(
                    Offset(pawX + dir * 0.026f * s, pawY - 0.014f * s),
                    Offset(pawX + dir * 0.004f * s, pawY - 0.022f * s),
                    Offset(pawX + dir * 0.028f * s, pawY + 0.012f * s)
                ).forEach { bean ->
                    drawCircle(beanTint, 0.011f * s, bean)
                }
            }
        }

        FrogLegStyle.TREE_SUCKER -> {
            // Slender bent tree-frog limbs + bright oversized tangerine adhesive suction-cup discs!
            val padColor = Color(0xFFFF8C24)
            val padLight = Color(0xFFFFDF9E)
            val padDark = Color(0xFFB84700)
            listOf(-1f, 1f).forEach { dir ->
                val leg = Path().apply {
                    moveTo(cx + dir * 0.14f * s, oy + 0.69f * s)
                    quadraticTo(cx + dir * 0.35f * s, oy + 0.61f * s, cx + dir * 0.295f * s, oy + 0.79f * s)
                    lineTo(cx + dir * 0.22f * s, oy + 0.815f * s)
                    quadraticTo(cx + dir * 0.245f * s, oy + 0.71f * s, cx + dir * 0.12f * s, oy + 0.755f * s)
                    close()
                }
                drawPath(
                    path = leg,
                    brush = Brush.linearGradient(
                        colors = listOf(skinLight, skin, skinDark),
                        start = Offset(cx + dir * 0.20f * s, oy + 0.62f * s),
                        end = Offset(cx + dir * 0.28f * s, oy + 0.82f * s)
                    )
                )
                drawPath(leg, skinDark, style = Stroke(strokeW, join = StrokeJoin.Round))

                val fx = cx + dir * 0.27f * s
                val fy = oy + 0.82f * s
                val pads = listOf(
                    Offset(fx + dir * 0.072f * s, fy - 0.014f * s) to 0.032f * s,
                    Offset(fx + dir * 0.028f * s, fy + 0.018f * s) to 0.032f * s,
                    Offset(fx - dir * 0.022f * s, fy + 0.022f * s) to 0.030f * s
                )
                pads.forEach { (pt, r) ->
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(padLight, padColor, padDark),
                            center = Offset(pt.x - r * 0.25f, pt.y - r * 0.28f),
                            radius = r * 1.3f
                        ),
                        radius = r,
                        center = pt
                    )
                    // Concentric suction-cup ring detail!
                    drawCircle(padDark.copy(alpha = 0.45f), r * 0.56f, pt, style = Stroke(s * 0.005f))
                    drawCircle(Color.White.copy(alpha = 0.76f), r * 0.28f, Offset(pt.x - r * 0.26f, pt.y - r * 0.28f))
                    drawCircle(padDark, r, pt, style = Stroke(strokeW * 0.65f))
                }
            }
        }

        FrogLegStyle.SPRINGY_LONG -> {
            // Tall Z-folded grasshopper-spring knees rising high + sculpted long springy jump-toes!
            listOf(-1f, 1f).forEach { dir ->
                val knee = Offset(cx + dir * 0.375f * s, oy + 0.565f * s)
                val hip = Offset(cx + dir * 0.145f * s, oy + 0.715f * s)
                val ankle = Offset(cx + dir * 0.245f * s, oy + 0.812f * s)

                drawLine(skinDark, hip, knee, 0.090f * s, cap = StrokeCap.Round)
                drawLine(skin, hip, knee, 0.062f * s, cap = StrokeCap.Round)
                drawLine(skinLight.copy(alpha = 0.58f), Offset(hip.x, hip.y - 0.012f * s), Offset(knee.x, knee.y - 0.012f * s), 0.019f * s, cap = StrokeCap.Round)

                drawLine(skinDark, knee, ankle, 0.072f * s, cap = StrokeCap.Round)
                drawLine(skin, knee, ankle, 0.046f * s, cap = StrokeCap.Round)
                // Crisp knee joint cap highlight
                drawCircle(skinLight.copy(alpha = 0.65f), 0.020f * s, Offset(knee.x - dir * 0.006f * s, knee.y - 0.012f * s))

                // Long sprung athletic toes fanned forward for big leaps
                val toeTips = listOf(
                    Offset(ankle.x + dir * 0.145f * s, oy + 0.806f * s),
                    Offset(ankle.x + dir * 0.128f * s, oy + 0.836f * s),
                    Offset(ankle.x + dir * 0.088f * s, oy + 0.850f * s)
                )
                toeTips.forEach { tip ->
                    drawLine(skinDark, ankle, tip, 0.034f * s, cap = StrokeCap.Round)
                    drawLine(skinLight, ankle, tip, 0.016f * s, cap = StrokeCap.Round)
                }
                // Rare energetic kinetic spring-hop motion arcs strictly beside the knees!
                val hopPulse = if (anim.isAnimated) 0.45f + 0.55f * ((sin(anim.sparklePhase * 2f * PI.toFloat()) + 1f) * 0.5f) else 0.85f
                drawArc(
                    color = Color(0xFFFFF59D).copy(alpha = 0.65f * hopPulse),
                    startAngle = if (dir > 0) -65f else 175f,
                    sweepAngle = 70f,
                    useCenter = false,
                    topLeft = Offset(knee.x - 0.056f * s, knee.y - 0.056f * s),
                    size = Size(0.112f * s, 0.112f * s),
                    style = Stroke(s * 0.010f, cap = StrokeCap.Round)
                )
            }
        }

        FrogLegStyle.FINNED_SWIMMER -> {
            // Wide scalloped aqua-blue fish-fin flippers with luminous fin rays & shimmering water droplets!
            val finLight = Color(0xFFBAE6FD)
            val finMid = Color(0xFF0EA5E9)
            val finDark = Color(0xFF0369A1)
            val splashShift = if (anim.isAnimated) anim.sparklePhase else 0.4f
            listOf(-1f, 1f).forEach { dir ->
                val hx = cx + dir * 0.205f * s
                val hy = oy + 0.74f * s
                drawHaunch(hx, hy, 0.195f * s, 0.148f * s, dir)

                val paddle = Path().apply {
                    moveTo(cx + dir * 0.205f * s, oy + 0.785f * s)
                    lineTo(cx + dir * 0.415f * s, oy + 0.760f * s)
                    quadraticTo(cx + dir * 0.388f * s, oy + 0.808f * s, cx + dir * 0.412f * s, oy + 0.836f * s)
                    quadraticTo(cx + dir * 0.350f * s, oy + 0.844f * s, cx + dir * 0.340f * s, oy + 0.868f * s)
                    quadraticTo(cx + dir * 0.270f * s, oy + 0.864f * s, cx + dir * 0.215f * s, oy + 0.848f * s)
                    close()
                }
                drawPath(
                    path = paddle,
                    brush = Brush.linearGradient(
                        colors = listOf(finLight, finMid, finDark),
                        start = Offset(cx + dir * 0.21f * s, oy + 0.77f * s),
                        end = Offset(cx + dir * 0.41f * s, oy + 0.86f * s)
                    )
                )
                drawLine(Color.White.copy(alpha = 0.65f), Offset(cx + dir * 0.22f * s, oy + 0.805f * s), Offset(cx + dir * 0.40f * s, oy + 0.776f * s), s * 0.008f, StrokeCap.Round)
                drawLine(Color.White.copy(alpha = 0.58f), Offset(cx + dir * 0.22f * s, oy + 0.822f * s), Offset(cx + dir * 0.39f * s, oy + 0.830f * s), s * 0.008f, StrokeCap.Round)
                drawLine(Color.White.copy(alpha = 0.50f), Offset(cx + dir * 0.22f * s, oy + 0.836f * s), Offset(cx + dir * 0.33f * s, oy + 0.858f * s), s * 0.007f, StrokeCap.Round)
                drawPath(paddle, finDark, style = Stroke(strokeW, join = StrokeJoin.Round))

                // Rare animated aqua water-droplet splashes glistening off the flipper tips!
                val cyc = (splashShift + if (dir > 0) 0f else 0.5f) % 1f
                val tw = 0.50f + 0.50f * ((sin(cyc * 2f * PI.toFloat()) + 1f) * 0.5f)
                val dropPt = Offset(cx + dir * (0.422f + cyc * 0.022f) * s, oy + (0.768f - cyc * 0.036f) * s)
                drawCircle(Color(0xFF7DD3FC).copy(alpha = 0.85f * tw), 0.014f * s, dropPt)
                drawCircle(Color.White.copy(alpha = 0.92f * tw), 0.006f * s, Offset(dropPt.x - 0.003f * s, dropPt.y - 0.003f * s))
            }
        }

        FrogLegStyle.MOSSY_FRINGED -> {
            // Pointed jagged fern-leaf camo fringes swaying softly + glowing dewdrop sparkles on leafy toes!
            val leafLight = lerp(skinLight, Color(0xFF86EFAC), 0.46f)
            val leafMid = lerp(skin, Color(0xFF22C55E), 0.32f)
            val rustle = if (anim.isAnimated) sin(anim.capeWave * 0.9f) * 4.5f else 0f
            val phase = anim.sparklePhase
            listOf(-1f, 1f).forEach { dir ->
                val hx = cx + dir * 0.215f * s
                val hy = oy + 0.73f * s
                // Pointed botanical fern fronds sprouting off the outer haunch
                listOf(
                    Triple(-0.048f, -24f, 0.072f),
                    Triple(0.0f, 4f, 0.082f),
                    Triple(0.045f, 26f, 0.068f)
                ).forEachIndexed { idx, (yOff, deg, len) ->
                    val root = Offset(hx + dir * 0.080f * s, hy + yOff * s)
                    rotate(degrees = dir * (deg + rustle * (0.8f + idx * 0.15f)), pivot = root) {
                        val leaf = Path().apply {
                            moveTo(root.x, root.y - 0.018f * s)
                            quadraticTo(root.x + dir * len * 0.65f * s, root.y - 0.028f * s, root.x + dir * len * s, root.y)
                            quadraticTo(root.x + dir * len * 0.60f * s, root.y + 0.028f * s, root.x, root.y + 0.018f * s)
                            close()
                        }
                        drawPath(leaf, Brush.linearGradient(listOf(leafMid, leafLight), root, Offset(root.x + dir * len * s, root.y)))
                        drawPath(leaf, skinDark, style = Stroke(strokeW * 0.65f, join = StrokeJoin.Round))
                    }
                }
                drawHaunch(hx, hy, 0.210f * s, 0.162f * s, dir)

                // Pointed leafy toes
                val footX = cx + dir * 0.265f * s
                val footY = oy + 0.822f * s
                listOf(
                    Triple(0.086f, -0.022f, -18f),
                    Triple(0.062f, 0.012f, 8f),
                    Triple(0.018f, 0.026f, 34f)
                ).forEach { (dx, dy, ang) ->
                    val base = Offset(footX, footY)
                    val tip = Offset(footX + dir * dx * s, footY + dy * s)
                    rotate(degrees = dir * ang, pivot = base) {
                        val leafToe = Path().apply {
                            moveTo(base.x, base.y - 0.015f * s)
                            quadraticTo((base.x + tip.x) * 0.5f, base.y - 0.024f * s, tip.x, base.y)
                            quadraticTo((base.x + tip.x) * 0.5f, base.y + 0.024f * s, base.x, base.y + 0.015f * s)
                            close()
                        }
                        drawPath(leafToe, leafLight)
                        drawPath(leafToe, skinDark, style = Stroke(strokeW * 0.65f, join = StrokeJoin.Round))
                    }
                }
                // Epic twinkling emerald-gold woodland dewdrop sparkles right on the leafy feet!
                val tw = if (anim.isAnimated) 0.50f + 0.50f * ((sin((phase + if (dir > 0) 0f else 0.45f) * 2f * PI.toFloat()) + 1f) * 0.5f) else 0.92f
                drawFourPointSparkle(
                    Offset(footX + dir * 0.082f * s, footY - 0.028f * s),
                    0.022f * s * tw,
                    Color(0xFFBEF264).copy(alpha = 0.94f * tw)
                )
            }
        }

        FrogLegStyle.ROYAL_BOOTED -> {
            // Regal jeweled ankle cuffs + upturned spiral-curled golden royal slippers with twinkling gem & gold glints!
            val goldLight = Color(0xFFFFF3B0)
            val gold = Color(0xFFFFB703)
            val goldDark = Color(0xFF9A5B00)
            val phase = anim.sparklePhase
            listOf(-1f, 1f).forEach { dir ->
                val hx = cx + dir * 0.21f * s
                val hy = oy + 0.725f * s
                drawHaunch(hx, hy, 0.208f * s, 0.158f * s, dir)

                val fx = cx + dir * 0.262f * s
                val fy = oy + 0.818f * s
                // Upturned genie-curled royal golden slipper!
                val slipper = Path().apply {
                    moveTo(fx - dir * 0.068f * s, fy - 0.028f * s)
                    quadraticTo(fx + dir * 0.012f * s, fy - 0.036f * s, fx + dir * 0.066f * s, fy - 0.016f * s)
                    quadraticTo(fx + dir * 0.104f * s, fy - 0.056f * s, fx + dir * 0.088f * s, fy - 0.072f * s)
                    cubicTo(fx + dir * 0.132f * s, fy - 0.058f * s, fx + dir * 0.120f * s, fy + 0.032f * s, fx + dir * 0.034f * s, fy + 0.036f * s)
                    quadraticTo(fx - dir * 0.056f * s, fy + 0.038f * s, fx - dir * 0.068f * s, fy - 0.028f * s)
                    close()
                }
                drawPath(
                    path = slipper,
                    brush = Brush.verticalGradient(listOf(goldLight, gold, goldDark), startY = fy - 0.070f * s, endY = fy + 0.038f * s)
                )
                drawPath(slipper, goldDark, style = Stroke(strokeW * 0.88f, join = StrokeJoin.Round))
                // Golden curl finial orb + ruby clasp gem
                val curlTip = Offset(fx + dir * 0.086f * s, fy - 0.066f * s)
                drawCircle(goldLight, 0.016f * s, curlTip)
                drawCircle(goldDark, 0.016f * s, curlTip, style = Stroke(strokeW * 0.55f))
                drawCircle(Color(0xFFE11D48), 0.016f * s, Offset(fx - dir * 0.008f * s, fy + 0.002f * s))
                drawCircle(Color.White.copy(alpha = 0.78f), 0.006f * s, Offset(fx - dir * 0.012f * s, fy - 0.003f * s))

                // Legendary flashing golden sparkle glints strictly on the royal slipper tip & ruby clasp!
                val tw1 = if (anim.isAnimated) 0.50f + 0.50f * ((sin((phase + if (dir > 0) 0f else 0.5f) * 2f * PI.toFloat()) + 1f) * 0.5f) else 0.95f
                drawFourPointSparkle(curlTip, 0.028f * s * tw1, Color(0xFFFFF59D).copy(alpha = 0.96f * tw1))
                drawFourPointSparkle(
                    Offset(fx - dir * 0.008f * s, fy + 0.002f * s),
                    0.019f * s * (1.25f - tw1 * 0.4f),
                    Color.White.copy(alpha = 0.92f)
                )
            }
        }

        FrogLegStyle.GLIDING_PARACHUTE -> {
            // Wallace's flying frog huge animated fluttering sunset-orange gliding fan webs + wind-stream sparks!
            val webLight = Color(0xFFFFD166)
            val webMid = Color(0xFFFF6B1A)
            val webDark = Color(0xFF9A3412)
            val flutter = if (anim.isAnimated) sin(anim.capeWave * 1.15f) * 4.5f else 0f
            val phase = anim.sparklePhase
            listOf(-1f, 1f).forEach { dir ->
                val hx = cx + dir * 0.21f * s
                val hy = oy + 0.73f * s
                drawHaunch(hx, hy, 0.205f * s, 0.158f * s, dir)

                val fx = cx + dir * 0.255f * s
                val fy = oy + 0.806f * s
                rotate(degrees = dir * flutter, pivot = Offset(fx, fy)) {
                    val fan = Path().apply {
                        moveTo(fx - dir * 0.042f * s, fy - 0.012f * s)
                        lineTo(fx + dir * 0.155f * s, fy - 0.052f * s)
                        quadraticTo(fx + dir * 0.165f * s, fy + 0.022f * s, fx + dir * 0.100f * s, fy + 0.048f * s)
                        quadraticTo(fx + dir * 0.025f * s, fy + 0.058f * s, fx - dir * 0.032f * s, fy + 0.032f * s)
                        close()
                    }
                    drawPath(
                        path = fan,
                        brush = Brush.radialGradient(
                            colors = listOf(webLight.copy(alpha = 0.94f), webMid.copy(alpha = 0.90f), webDark.copy(alpha = 0.86f)),
                            center = Offset(fx + dir * 0.05f * s, fy),
                            radius = 0.17f * s
                        )
                    )
                    val tips = listOf(
                        Offset(fx + dir * 0.150f * s, fy - 0.044f * s),
                        Offset(fx + dir * 0.126f * s, fy + 0.012f * s),
                        Offset(fx + dir * 0.066f * s, fy + 0.044f * s),
                        Offset(fx + dir * 0.002f * s, fy + 0.044f * s)
                    )
                    tips.forEach { tip ->
                        drawLine(skinDark.copy(alpha = 0.78f), Offset(fx - dir * 0.020f * s, fy + 0.005f * s), tip, s * 0.012f, StrokeCap.Round)
                        drawCircle(webLight, 0.019f * s, tip)
                        drawCircle(webDark, 0.019f * s, tip, style = Stroke(strokeW * 0.65f))
                    }
                    drawPath(fan, webDark, style = Stroke(strokeW * 0.8f, join = StrokeJoin.Round))
                }
                // Mythic luminous golden wind-stream arcs & gliding sparks trailing strictly off the glider webs!
                val cyc = if (anim.isAnimated) (phase + if (dir > 0) 0f else 0.5f) % 1f else 0.4f
                val tw = 0.50f + 0.50f * ((sin(cyc * 2f * PI.toFloat()) + 1f) * 0.5f)
                drawArc(
                    color = Color(0xFFFFE66D).copy(alpha = 0.72f * tw),
                    startAngle = if (dir > 0) -45f else 155f,
                    sweepAngle = 70f,
                    useCenter = false,
                    topLeft = Offset(fx + dir * 0.08f * s - 0.08f * s, fy - 0.068f * s),
                    size = Size(0.16f * s, 0.11f * s),
                    style = Stroke(s * 0.010f, cap = StrokeCap.Round)
                )
                drawFourPointSparkle(
                    Offset(fx + dir * (0.155f + cyc * 0.025f) * s, fy - (0.048f + cyc * 0.032f) * s),
                    0.026f * s * tw,
                    Color(0xFFFFF59D).copy(alpha = 0.96f * tw)
                )
            }
        }

        FrogLegStyle.CLOUD_BOUNCE -> {
            // Billowing animated pearl-white cumulus cloud hoppers + golden star motes strictly around the feet!
            val bob = if (anim.isAnimated) sin(anim.sparklePhase * 2f * PI.toFloat()) * 0.010f * s else 0f
            val cloudRim = Color(0xFF93C5FD)
            listOf(-1f, 1f).forEach { dir ->
                val hx = cx + dir * 0.205f * s
                val hy = oy + 0.728f * s
                drawHaunch(hx, hy, 0.200f * s, 0.152f * s, dir)

                val fx = cx + dir * 0.268f * s
                val fy = oy + 0.808f * s + bob
                val puffs = listOf(
                    Triple(-0.042f, 0.008f, 0.044f),
                    Triple(0.012f, -0.012f, 0.052f),
                    Triple(0.068f, 0.006f, 0.044f),
                    Triple(0.018f, 0.022f, 0.042f)
                )
                puffs.forEach { (dx, dy, r) ->
                    val pt = Offset(fx + dir * dx * s, fy + dy * s)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White, Color(0xFFE0F2FE), Color(0xFFBAE6FD)),
                            center = Offset(pt.x, pt.y - r * 0.25f * s),
                            radius = r * 1.3f * s
                        ),
                        radius = r * s,
                        center = pt
                    )
                }
                // Crisp outer cloud puff rim accents
                puffs.take(3).forEach { (dx, dy, r) ->
                    val pt = Offset(fx + dir * dx * s, fy + dy * s)
                    drawArc(
                        color = cloudRim.copy(alpha = 0.75f),
                        startAngle = 190f,
                        sweepAngle = 160f,
                        useCenter = false,
                        topLeft = Offset(pt.x - r * s, pt.y - r * s),
                        size = Size(r * 2f * s, r * 2f * s),
                        style = Stroke(s * 0.009f, cap = StrokeCap.Round)
                    )
                }
                val tw = if (anim.isAnimated) 0.55f + 0.45f * ((sin((anim.sparklePhase + if (dir > 0) 0f else 0.5f) * 2f * PI.toFloat()) + 1f) * 0.5f) else 0.95f
                drawFourPointSparkle(
                    Offset(fx + dir * 0.105f * s, fy - 0.026f * s - bob),
                    0.025f * s * tw,
                    Color(0xFFFFE66D)
                )
                drawFourPointSparkle(
                    Offset(fx + dir * 0.032f * s, fy - 0.052f * s - bob * 0.6f),
                    0.016f * s * (1.25f - tw * 0.4f),
                    Color.White
                )
            }
        }

        FrogLegStyle.STARLIGHT_STEP -> {
            // Celestial astral boots encircled by animated orbiting comet-light rings & star finials!
            val spin = if (anim.isAnimated) anim.sparklePhase * 2f * PI.toFloat() else 0.7f
            listOf(-1f, 1f).forEach { dir ->
                val hx = cx + dir * 0.208f * s
                val hy = oy + 0.728f * s
                drawHaunch(hx, hy, 0.202f * s, 0.155f * s, dir)

                val fx = cx + dir * 0.268f * s
                val fy = oy + 0.816f * s
                val boot = Path().apply {
                    moveTo(fx - dir * 0.064f * s, fy - 0.026f * s)
                    quadraticTo(fx + dir * 0.025f * s, fy - 0.040f * s, fx + dir * 0.098f * s, fy - 0.008f * s)
                    quadraticTo(fx + dir * 0.114f * s, fy + 0.036f * s, fx + dir * 0.035f * s, fy + 0.038f * s)
                    quadraticTo(fx - dir * 0.056f * s, fy + 0.038f * s, fx - dir * 0.064f * s, fy - 0.026f * s)
                    close()
                }
                drawPath(
                    path = boot,
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF312E81), Color(0xFF6366F1), Color(0xFF64DFDF)),
                        start = Offset(fx - dir * 0.06f * s, fy - 0.02f * s),
                        end = Offset(fx + dir * 0.10f * s, fy + 0.03f * s)
                    )
                )
                drawPath(boot, Color(0xFFFFE66D), style = Stroke(strokeW * 0.85f, join = StrokeJoin.Round))

                // Orbiting golden comet-ring glowing around each boot!
                val rx = 0.092f * s
                val ry = 0.032f * s
                drawOval(
                    color = Color(0xFF64DFDF).copy(alpha = 0.82f),
                    topLeft = Offset(fx + dir * 0.014f * s - rx, fy - ry),
                    size = Size(rx * 2f, ry * 2f),
                    style = Stroke(s * 0.009f)
                )
                val sx = fx + dir * 0.014f * s + cos(spin + if (dir > 0) 0f else PI.toFloat()) * rx
                val sy = fy + sin(spin + if (dir > 0) 0f else PI.toFloat()) * ry
                drawFourPointSparkle(Offset(sx, sy), 0.026f * s, Color(0xFFFFF59D))
            }
        }
    }
}

/**
 * Draws articulated front arms & hands tailored to each [FrogLegStyle] so front limbs match
 * hind limbs seamlessly. When [hasHeldItem] is true, the right arm lifts cleanly to grip it!
 */
internal fun DrawScope.drawDetailedFrontHands(
    ox: Float,
    oy: Float,
    s: Float,
    style: FrogLegStyle,
    bodyRect: Rect,
    anchors: FrogAnchors,
    hasHeldItem: Boolean,
    skin: Color,
    skinLight: Color,
    skinDark: Color,
    belly: Color,
    anim: FrogAnimationState = FrogAnimationState.STATIC
) {
    val cx = ox + 0.50f * s
    val strokeW = s * 0.015f
    val padColor = frontHandPadColor(style, skin, skinLight)
    val padHighlight = lerp(padColor, Color.White, 0.45f)
    val shoulderOffset = (bodyRect.width * 0.31f).coerceIn(0.118f * s, 0.172f * s)
    val armWidthOuter = when (style) {
        FrogLegStyle.CHUBBY_STUBBY -> 0.080f * s
        FrogLegStyle.SPRINGY_LONG -> 0.060f * s
        else -> 0.072f * s
    }
    val armWidthInner = armWidthOuter * 0.66f

    listOf(-1f, 1f).forEach { dir ->
        val shoulder = Offset(cx + dir * shoulderOffset, oy + 0.638f * s)
        val isGrippingRight = hasHeldItem && dir > 0f

        val elbow = if (isGrippingRight) {
            Offset(cx + shoulderOffset + 0.062f * s, oy + 0.735f * s)
        } else {
            val elbowFlare = if (style == FrogLegStyle.SPRINGY_LONG) 0.026f * s else 0.012f * s
            Offset(cx + dir * (shoulderOffset + elbowFlare), oy + 0.720f * s)
        }
        val wrist = if (isGrippingRight) {
            Offset(anchors.heldHandX, anchors.heldHandY)
        } else {
            Offset(cx + dir * (shoulderOffset - 0.024f * s), oy + 0.790f * s)
        }

        val armPath = Path().apply {
            moveTo(shoulder.x, shoulder.y)
            quadraticTo(elbow.x, elbow.y, wrist.x, wrist.y)
        }
        drawPath(armPath, skinDark, style = Stroke(armWidthOuter, cap = StrokeCap.Round))
        drawPath(armPath, skin, style = Stroke(armWidthInner, cap = StrokeCap.Round))
        drawPath(armPath, skinLight.copy(alpha = 0.45f), style = Stroke(armWidthOuter * 0.25f, cap = StrokeCap.Round))

        // Style-specific elbow / wrist accents
        if (style == FrogLegStyle.MOSSY_FRINGED) {
            val leaf = Path().apply {
                moveTo(elbow.x, elbow.y - 0.014f * s)
                quadraticTo(elbow.x + dir * 0.036f * s, elbow.y - 0.018f * s, elbow.x + dir * 0.050f * s, elbow.y + 0.004f * s)
                quadraticTo(elbow.x + dir * 0.028f * s, elbow.y + 0.020f * s, elbow.x, elbow.y + 0.012f * s)
                close()
            }
            drawPath(leaf, lerp(skinLight, Color(0xFF86EFAC), 0.46f))
            drawPath(leaf, skinDark, style = Stroke(s * 0.008f, join = StrokeJoin.Round))
        } else if (style == FrogLegStyle.ROYAL_BOOTED) {
            // Gleaming golden wrist cuff + twinkling cuff glint!
            drawRoundRect(
                color = Color(0xFFFFCA3A),
                topLeft = Offset(wrist.x - 0.030f * s, wrist.y - 0.016f * s),
                size = Size(0.060f * s, 0.022f * s),
                cornerRadius = CornerRadius(0.010f * s)
            )
            drawRoundRect(
                color = Color(0xFF9A5B00),
                topLeft = Offset(wrist.x - 0.030f * s, wrist.y - 0.016f * s),
                size = Size(0.060f * s, 0.022f * s),
                cornerRadius = CornerRadius(0.010f * s),
                style = Stroke(s * 0.007f)
            )
            val cuffTw = if (anim.isAnimated) 0.45f + 0.55f * ((sin((anim.sparklePhase + if (dir > 0) 0.25f else 0.75f) * 2f * PI.toFloat()) + 1f) * 0.5f) else 0.90f
            drawFourPointSparkle(Offset(wrist.x, wrist.y - 0.005f * s), 0.016f * s * cuffTw, Color.White.copy(alpha = 0.92f * cuffTw))
        }

        if (!isGrippingRight) {
            val hx = wrist.x
            val hy = oy + 0.815f * s

            when (style) {
                FrogLegStyle.GLIDING_PARACHUTE -> {
                    // Mini sunset-orange parachute webbing fan connecting front glider fingers!
                    val web = Path().apply {
                        moveTo(hx - 0.040f * s, hy - 0.004f * s)
                        lineTo(hx, hy + 0.026f * s)
                        lineTo(hx + 0.040f * s, hy - 0.004f * s)
                        lineTo(hx, hy - 0.020f * s)
                        close()
                    }
                    drawPath(web, Color(0xFFFF7B29))
                    drawPath(web, Color(0xFF9A3412), style = Stroke(strokeW * 0.6f, join = StrokeJoin.Round))
                }

                FrogLegStyle.FINNED_SWIMMER -> {
                    // Scalloped aqua front paddle web
                    drawOval(
                        brush = Brush.verticalGradient(listOf(Color(0xFFBAE6FD), Color(0xFF0EA5E9)), hy - 0.026f * s, hy + 0.030f * s),
                        topLeft = Offset(hx - 0.044f * s, hy - 0.022f * s),
                        size = Size(0.088f * s, 0.050f * s)
                    )
                    drawOval(Color(0xFF0369A1), Offset(hx - 0.044f * s, hy - 0.022f * s), Size(0.088f * s, 0.050f * s), style = Stroke(strokeW * 0.72f))
                }

                FrogLegStyle.CHUBBY_STUBBY -> {
                    // Round squishy single mitten paw with cute pastel bean pad!
                    drawCircle(skin, 0.034f * s, Offset(hx, hy))
                    drawCircle(lerp(belly, Color(0xFFFFB5C8), 0.42f), 0.018f * s, Offset(hx, hy + 0.004f * s))
                    drawCircle(skinDark, 0.034f * s, Offset(hx, hy), style = Stroke(strokeW * 0.78f))
                }

                FrogLegStyle.CLOUD_BOUNCE -> {
                    // Fluffy miniature cloud-puff mittens!
                    listOf(
                        Offset(hx - 0.018f * s, hy) to 0.024f * s,
                        Offset(hx + 0.018f * s, hy) to 0.024f * s,
                        Offset(hx, hy - 0.010f * s) to 0.027f * s
                    ).forEach { (pt, r) ->
                        drawCircle(Color.White, r, pt)
                        drawCircle(Color(0xFF93C5FD), r, pt, style = Stroke(s * 0.007f))
                    }
                }

                FrogLegStyle.STARLIGHT_STEP -> {
                    // Glowing golden-aqua astral wrist ring & twinkling star paw!
                    val tw = if (anim.isAnimated) 0.80f + 0.20f * sin(anim.sparklePhase * 2f * PI.toFloat()) else 0.95f
                    drawOval(
                        color = Color(0xFF64DFDF).copy(alpha = 0.85f),
                        topLeft = Offset(hx - 0.038f * s, hy - 0.016f * s),
                        size = Size(0.076f * s, 0.032f * s),
                        style = Stroke(s * 0.008f)
                    )
                    drawFourPointSparkle(Offset(hx, hy), 0.032f * s * tw, Color(0xFFFFE66D))
                    drawCircle(Color.White, 0.010f * s, Offset(hx, hy))
                }

                else -> {
                    val fingerR = when (style) {
                        FrogLegStyle.TREE_SUCKER -> 0.026f * s
                        FrogLegStyle.SPRINGY_LONG -> 0.020f * s
                        else -> 0.023f * s
                    }
                    val spread = if (style == FrogLegStyle.SPRINGY_LONG) 0.030f * s else 0.025f * s
                    val fingers = listOf(
                        Offset(hx - spread, hy) to fingerR,
                        Offset(hx, hy + 0.008f * s) to fingerR * 1.12f,
                        Offset(hx + spread, hy) to fingerR
                    )
                    fingers.forEach { (pt, r) ->
                        drawCircle(padColor, r, pt)
                        drawCircle(padHighlight.copy(alpha = 0.75f), r * 0.36f, Offset(pt.x - r * 0.25f, pt.y - r * 0.25f))
                        drawCircle(skinDark, r, pt, style = Stroke(strokeW * 0.72f))
                    }
                }
            }
        }
    }
}

/**
 * Draws the frog's fingers wrapped cleanly OVER the held item handle at ([anchors.heldHandX], [anchors.heldHandY])
 * so swords, wands, umbrellas, lollipops, lanterns, and sceptres look genuinely gripped in-hand!
 */
internal fun DrawScope.drawHeldHandGripFingers(
    s: Float,
    style: FrogLegStyle,
    anchors: FrogAnchors,
    skin: Color,
    skinLight: Color,
    skinDark: Color
) {
    val strokeW = s * 0.014f
    val padColor = frontHandPadColor(style, skin, skinLight)
    val padHighlight = lerp(padColor, Color.White, 0.45f)
    val hx = anchors.heldHandX
    val hy = anchors.heldHandY

    val gripFingers = listOf(
        Offset(hx - 0.018f * s, hy - 0.012f * s) to 0.021f * s,
        Offset(hx + 0.008f * s, hy + 0.002f * s) to 0.023f * s,
        Offset(hx - 0.012f * s, hy + 0.018f * s) to 0.020f * s
    )
    gripFingers.forEach { (pt, r) ->
        drawCircle(padColor, r, pt)
        drawCircle(padHighlight.copy(alpha = 0.75f), r * 0.35f, Offset(pt.x - r * 0.24f, pt.y - r * 0.24f))
        drawCircle(skinDark, r, pt, style = Stroke(strokeW * 0.72f))
    }
}

private fun frontHandPadColor(style: FrogLegStyle, skin: Color, skinLight: Color): Color = when (style) {
    FrogLegStyle.TREE_SUCKER -> Color(0xFFFF8C24)
    FrogLegStyle.ROYAL_BOOTED -> Color(0xFFFFC32B)
    FrogLegStyle.FINNED_SWIMMER -> Color(0xFF0EA5E9)
    FrogLegStyle.GLIDING_PARACHUTE -> Color(0xFFFF6B1A)
    FrogLegStyle.MOSSY_FRINGED -> lerp(skinLight, Color(0xFF86EFAC), 0.46f)
    FrogLegStyle.CLOUD_BOUNCE -> Color.White
    FrogLegStyle.STARLIGHT_STEP -> Color(0xFFFFE66D)
    else -> skin
}
