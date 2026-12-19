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
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws a glossy pink/rose love heart with a bright specular highlight,
 * used when rubbing the pet to cuddle it.
 */
internal fun DrawScope.drawLoveHeart(
    center: Offset,
    sizePx: Float,
    color: Color,
    alpha: Float = 1f
) {
    if (alpha <= 0.01f || sizePx <= 0.5f) return
    val s = sizePx
    val path = Path().apply {
        moveTo(center.x, center.y + s * 0.65f)
        cubicTo(
            center.x - s * 1.12f, center.y + s * 0.04f,
            center.x - s * 0.86f, center.y - s * 0.96f,
            center.x, center.y - s * 0.28f
        )
        cubicTo(
            center.x + s * 0.86f, center.y - s * 0.96f,
            center.x + s * 1.12f, center.y + s * 0.04f,
            center.x, center.y + s * 0.65f
        )
        close()
    }
    drawPath(path = path, color = color.copy(alpha = alpha))
    drawPath(
        path = path,
        color = Color.White.copy(alpha = alpha * 0.42f),
        style = Stroke(width = (s * 0.11f).coerceAtLeast(1f))
    )
    // Cute glossy highlight dot on upper-left lobe
    drawCircle(
        color = Color.White.copy(alpha = alpha * 0.72f),
        radius = s * 0.17f,
        center = Offset(center.x - s * 0.34f, center.y - s * 0.26f)
    )
}

/**
 * Draws a crisp 4-point sparkle star for clean gleams and yummy food bursts.
 */
internal fun DrawScope.drawSparkleStar(center: Offset, radius: Float, color: Color) {
    val r = radius
    val inner = r * 0.30f
    val path = Path().apply {
        moveTo(center.x, center.y - r)
        lineTo(center.x + inner, center.y - inner)
        lineTo(center.x + r, center.y)
        lineTo(center.x + inner, center.y + inner)
        lineTo(center.x, center.y + r)
        lineTo(center.x - inner, center.y + inner)
        lineTo(center.x - r, center.y)
        lineTo(center.x - inner, center.y - inner)
        close()
    }
    drawPath(path = path, color = color)
}

/**
 * Draws an iridescent soap bubble with a white rim and curved specular glint.
 */
internal fun DrawScope.drawSoapBubble(
    center: Offset,
    radiusPx: Float,
    alpha: Float
) {
    if (alpha <= 0.01f || radiusPx <= 0.5f) return
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.White.copy(alpha = alpha * 0.22f),
                Color(0xFF90E0EF).copy(alpha = alpha * 0.46f),
                Color(0xFFC084FC).copy(alpha = alpha * 0.32f)
            ),
            center = center,
            radius = radiusPx
        ),
        radius = radiusPx,
        center = center
    )
    drawCircle(
        color = Color.White.copy(alpha = alpha * 0.90f),
        radius = radiusPx,
        center = center,
        style = Stroke(width = 1.4.dp.toPx())
    )
    drawCircle(
        color = Color.White.copy(alpha = alpha),
        radius = radiusPx * 0.28f,
        center = Offset(center.x - radiusPx * 0.32f, center.y - radiusPx * 0.32f)
    )
}

/**
 * Draws fluffy white & sky-tinted soap suds clinging to the pet's body while scrubbing.
 */
internal fun DrawScope.drawPetFoamSuds(
    petCenter: Offset,
    petScalePx: Float,
    sudsAmount: Float,
    idlePhase: Float
) {
    if (sudsAmount <= 0.02f) return
    val clamped = sudsAmount.coerceIn(0f, 1f)
    val puffs = listOf(
        Triple(Offset(-0.42f, -0.34f), 0.27f, 0.05f),
        Triple(Offset(0.05f, -0.52f), 0.32f, 0.14f),
        Triple(Offset(0.42f, -0.26f), 0.26f, 0.22f),
        Triple(Offset(-0.48f, 0.14f), 0.25f, 0.30f),
        Triple(Offset(0.00f, 0.18f), 0.28f, 0.38f),
        Triple(Offset(0.46f, 0.20f), 0.24f, 0.46f),
        Triple(Offset(-0.22f, -0.14f), 0.23f, 0.56f),
        Triple(Offset(0.24f, -0.06f), 0.24f, 0.68f),
        Triple(Offset(-0.14f, -0.62f), 0.24f, 0.78f),
        Triple(Offset(0.22f, -0.56f), 0.22f, 0.86f)
    )
    puffs.forEachIndexed { idx, (relOffset, relR, threshold) ->
        val localGrow = ((clamped - threshold * 0.75f) / 0.35f).coerceIn(0f, 1f)
        if (localGrow <= 0.02f) return@forEachIndexed
        val wobble = 1f + 0.045f * sin(idlePhase * 2.2f + idx)
        val cx = petCenter.x + relOffset.x * petScalePx
        val cy = petCenter.y + relOffset.y * petScalePx
        val r = relR * petScalePx * localGrow * wobble
        drawCircle(
            color = Color(0xFFE0F7FA).copy(alpha = 0.82f * localGrow),
            radius = r * 1.06f,
            center = Offset(cx, cy + 1.5.dp.toPx())
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.94f * localGrow),
            radius = r,
            center = Offset(cx, cy)
        )
        drawCircle(
            color = Color(0xFFBAE6FD).copy(alpha = 0.55f * localGrow),
            radius = r,
            center = Offset(cx, cy),
            style = Stroke(width = 1.dp.toPx())
        )
        drawCircle(
            color = Color.White,
            radius = r * 0.28f,
            center = Offset(cx - r * 0.28f, cy - r * 0.28f)
        )
    }
}

/**
 * Draws the draggable sunny-yellow porous bath sponge with a soft foam edge.
 */
internal fun DrawScope.drawBathSponge(
    center: Offset,
    isGrabbed: Boolean,
    tiltDeg: Float,
    pulsePhase: Float,
    showPulseHint: Boolean
) {
    val w = 48.dp.toPx()
    val h = 34.dp.toPx()
    val scaleFactor = if (isGrabbed) 1.12f else 1f

    // Subtle pulsing grab ring when resting and recommended
    if (!isGrabbed && showPulseHint) {
        val pulse = 0.5f + 0.5f * sin(pulsePhase * 2.4f)
        drawCircle(
            color = Color(0xFFFFD166).copy(alpha = 0.20f + pulse * 0.22f),
            radius = 30.dp.toPx() + pulse * 5.dp.toPx(),
            center = center
        )
    }

    // Soft resting dock / lifted shadow
    drawOval(
        color = Color.Black.copy(alpha = if (isGrabbed) 0.20f else 0.16f),
        topLeft = Offset(
            center.x - w * 0.46f * scaleFactor,
            center.y + (if (isGrabbed) 16.dp.toPx() else 12.dp.toPx())
        ),
        size = Size(w * 0.92f * scaleFactor, 9.dp.toPx())
    )

    rotate(degrees = tiltDeg, pivot = center) {
        val sw = w * scaleFactor
        val sh = h * scaleFactor
        val topLeft = Offset(center.x - sw / 2f, center.y - sh / 2f)

        // Bottom golden sponge thickness layer
        drawRoundRect(
            color = Color(0xFFF59E0B),
            topLeft = Offset(topLeft.x, topLeft.y + 4.dp.toPx()),
            size = Size(sw, sh),
            cornerRadius = CornerRadius(12.dp.toPx())
        )

        // Main sunny yellow sponge cushion
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFFF08A), Color(0xFFFACC15), Color(0xFFEAB308)),
                startY = topLeft.y,
                endY = topLeft.y + sh
            ),
            topLeft = topLeft,
            size = Size(sw, sh),
            cornerRadius = CornerRadius(12.dp.toPx())
        )

        // Soft warm outline
        drawRoundRect(
            color = Color(0xFFB45309).copy(alpha = 0.55f),
            topLeft = topLeft,
            size = Size(sw, sh),
            cornerRadius = CornerRadius(12.dp.toPx()),
            style = Stroke(width = 1.6.dp.toPx())
        )

        // Sponge pores for unmistakable tactile look
        val pores = listOf(
            Triple(-0.28f, -0.18f, 3.0f),
            Triple(-0.04f, -0.24f, 2.4f),
            Triple(0.24f, -0.16f, 3.2f),
            Triple(-0.18f, 0.14f, 2.7f),
            Triple(0.08f, 0.10f, 3.3f),
            Triple(0.30f, 0.16f, 2.3f),
            Triple(-0.32f, 0.08f, 2.0f)
        )
        pores.forEach { (px, py, rDp) ->
            drawCircle(
                color = Color(0xFFD97706).copy(alpha = 0.55f),
                radius = rDp.dp.toPx() * scaleFactor,
                center = Offset(center.x + px * sw, center.y + py * sh)
            )
            drawCircle(
                color = Color(0xFFFFFBEB).copy(alpha = 0.45f),
                radius = rDp.dp.toPx() * 0.48f * scaleFactor,
                center = Offset(center.x + px * sw - 0.8.dp.toPx(), center.y + py * sh - 0.8.dp.toPx())
            )
        }

        // Cute white foamy suds clinging to top corner of the sponge
        val foamCenters = listOf(
            Offset(center.x - sw * 0.32f, topLeft.y + 1.dp.toPx()) to 6.5.dp.toPx(),
            Offset(center.x - sw * 0.18f, topLeft.y - 1.dp.toPx()) to 5.5.dp.toPx(),
            Offset(center.x - sw * 0.40f, topLeft.y + 6.dp.toPx()) to 4.5.dp.toPx()
        )
        foamCenters.forEach { (fc, fr) ->
            drawCircle(Color.White.copy(alpha = 0.94f), fr * scaleFactor, fc)
            drawCircle(
                Color(0xFFBAE6FD).copy(alpha = 0.6f),
                fr * scaleFactor,
                fc,
                style = Stroke(width = 0.9.dp.toPx())
            )
        }
    }
}

/**
 * Computes the unit spray direction vector for the handheld shower head based on
 * where it is held relative to the pet, so water naturally jets downward & toward the pet.
 */
internal fun computeShowerSprayDirection(
    headCenter: Offset,
    petCenter: Offset
): Offset {
    val dx = (petCenter.x - headCenter.x) * 0.42f
    val dy = (petCenter.y - headCenter.y).coerceAtLeast(52f)
    val len = kotlin.math.hypot(dx, dy).coerceAtLeast(1f)
    return Offset(dx / len, dy / len)
}

/**
 * Draws the wall-mounted flexible shower hose (animated cubic Bezier curve),
 * the chrome & sky-blue handheld showerhead, and live spraying water jets when held!
 */
internal fun DrawScope.drawShowerHoseAndHead(
    wallAnchor: Offset,
    headCenter: Offset,
    petCenter: Offset,
    isSpraying: Boolean,
    animPhase: Float,
    showPulseHint: Boolean
) {
    val sprayDir = computeShowerSprayDirection(headCenter, petCenter)
    val sprayAngleDeg = (atan2(sprayDir.y, sprayDir.x) * 180.0 / PI).toFloat()
    val scaleFactor = if (isSpraying) 1.08f else 1f

    // 1. Live water jet streams & sparkling droplets shooting from showerhead face when grabbed!
    if (isSpraying) {
        val sprayOrigin = Offset(
            headCenter.x + sprayDir.x * 16.dp.toPx(),
            headCenter.y + sprayDir.y * 16.dp.toPx()
        )
        val perp = Offset(-sprayDir.y, sprayDir.x)
        val sprayLen = 104.dp.toPx()

        // Soft translucent misty cone
        val conePath = Path().apply {
            moveTo(sprayOrigin.x - perp.x * 8.dp.toPx(), sprayOrigin.y - perp.y * 8.dp.toPx())
            lineTo(sprayOrigin.x + perp.x * 8.dp.toPx(), sprayOrigin.y + perp.y * 8.dp.toPx())
            lineTo(
                sprayOrigin.x + sprayDir.x * sprayLen + perp.x * 36.dp.toPx(),
                sprayOrigin.y + sprayDir.y * sprayLen + perp.y * 36.dp.toPx()
            )
            lineTo(
                sprayOrigin.x + sprayDir.x * sprayLen - perp.x * 36.dp.toPx(),
                sprayOrigin.y + sprayDir.y * sprayLen - perp.y * 36.dp.toPx()
            )
            close()
        }
        drawPath(
            path = conePath,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFF7DD3FC).copy(alpha = 0.42f),
                    Color(0xFF38BDF8).copy(alpha = 0.22f),
                    Color.Transparent
                ),
                start = sprayOrigin,
                end = Offset(sprayOrigin.x + sprayDir.x * sprayLen, sprayOrigin.y + sprayDir.y * sprayLen)
            )
        )

        // 5 animated streaming water jets with moving dash beads
        for (jetIdx in -2..2) {
            val spreadFrac = jetIdx / 2f
            val startPt = Offset(
                sprayOrigin.x + perp.x * (spreadFrac * 7.5.dp.toPx()),
                sprayOrigin.y + perp.y * (spreadFrac * 7.5.dp.toPx())
            )
            val endPt = Offset(
                sprayOrigin.x + sprayDir.x * sprayLen + perp.x * (spreadFrac * 30.dp.toPx()),
                sprayOrigin.y + sprayDir.y * sprayLen + perp.y * (spreadFrac * 30.dp.toPx())
            )
            // Stream line
            drawLine(
                color = Color(0xFFBAE6FD).copy(alpha = 0.65f),
                start = startPt,
                end = endPt,
                strokeWidth = 2.0.dp.toPx(),
                cap = StrokeCap.Round
            )
            // Animated flying droplets along each jet
            for (d in 0 until 3) {
                val t = (((animPhase / (2f * PI.toFloat())) * 3.8f + d / 3f + (jetIdx + 2) * 0.11f) % 1f)
                val px = startPt.x + (endPt.x - startPt.x) * t
                val py = startPt.y + (endPt.y - startPt.y) * t
                val dropAlpha = (1f - t * 0.72f).coerceIn(0f, 1f)
                drawCircle(
                    color = if (d % 2 == 0) Color.White.copy(alpha = dropAlpha * 0.92f)
                    else Color(0xFF38BDF8).copy(alpha = dropAlpha * 0.92f),
                    radius = (3.2f - t * 1.0f).dp.toPx(),
                    center = Offset(px, py)
                )
            }
        }
    }

    // 2. Flexible curved chrome shower hose connecting wall bracket -> handle bottom
    val handleEndOffset = Offset(
        headCenter.x - sprayDir.x * 20.dp.toPx(),
        headCenter.y - sprayDir.y * 20.dp.toPx()
    )
    val sagY = (maxOf(wallAnchor.y, handleEndOffset.y) + 56.dp.toPx())
        .coerceAtMost(size.height - 8.dp.toPx())
    val ctrl1 = Offset(wallAnchor.x + 8.dp.toPx(), sagY)
    val ctrl2 = Offset(handleEndOffset.x + 28.dp.toPx(), sagY)
    val hosePath = Path().apply {
        moveTo(wallAnchor.x, wallAnchor.y)
        cubicTo(ctrl1.x, ctrl1.y, ctrl2.x, ctrl2.y, handleEndOffset.x, handleEndOffset.y)
    }

    // Hose outer shadow / dark steel edge
    drawPath(
        path = hosePath,
        color = Color(0xFF475569).copy(alpha = 0.85f),
        style = Stroke(width = 8.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    // Hose main metallic silver body
    drawPath(
        path = hosePath,
        color = Color(0xFFCBD5E1),
        style = Stroke(width = 5.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    // Hose glossy bright highlight
    drawPath(
        path = hosePath,
        color = Color.White.copy(alpha = 0.75f),
        style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    )

    // Wall chrome mount bracket on top-right edge
    drawCircle(Color(0xFF64748B), 10.dp.toPx(), wallAnchor)
    drawCircle(Color(0xFFE2E8F0), 7.dp.toPx(), wallAnchor)
    drawCircle(Color.White, 2.5.dp.toPx(), Offset(wallAnchor.x - 2.dp.toPx(), wallAnchor.y - 2.dp.toPx()))

    // 3. Pulsing grab cue around showerhead when resting & ready to rinse!
    if (!isSpraying && showPulseHint) {
        val pulse = 0.5f + 0.5f * sin(animPhase * 2.6f)
        drawCircle(
            color = Color(0xFF38BDF8).copy(alpha = 0.22f + pulse * 0.28f),
            radius = 29.dp.toPx() + pulse * 6.dp.toPx(),
            center = headCenter
        )
    }

    // 4. Handheld showerhead + handle rotated toward spray direction
    rotate(degrees = sprayAngleDeg - 90f, pivot = headCenter) {
        val handleW = 11.dp.toPx() * scaleFactor
        val handleH = 26.dp.toPx() * scaleFactor
        // Handle stem (pointing up/back toward hose)
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0xFF0284C7), Color(0xFF38BDF8), Color(0xFFBAE6FD)),
                startX = headCenter.x - handleW / 2f,
                endX = headCenter.x + handleW / 2f
            ),
            topLeft = Offset(headCenter.x - handleW / 2f, headCenter.y - handleH),
            size = Size(handleW, handleH + 4.dp.toPx()),
            cornerRadius = CornerRadius(5.dp.toPx())
        )
        drawRoundRect(
            color = Color(0xFF0369A1),
            topLeft = Offset(headCenter.x - handleW / 2f, headCenter.y - handleH),
            size = Size(handleW, handleH + 4.dp.toPx()),
            cornerRadius = CornerRadius(5.dp.toPx()),
            style = Stroke(width = 1.4.dp.toPx())
        )

        // Flared chrome & cerulean shower head bell
        val bellPath = Path().apply {
            moveTo(headCenter.x - 7.dp.toPx() * scaleFactor, headCenter.y - 4.dp.toPx() * scaleFactor)
            lineTo(headCenter.x + 7.dp.toPx() * scaleFactor, headCenter.y - 4.dp.toPx() * scaleFactor)
            lineTo(headCenter.x + 17.dp.toPx() * scaleFactor, headCenter.y + 12.dp.toPx() * scaleFactor)
            lineTo(headCenter.x - 17.dp.toPx() * scaleFactor, headCenter.y + 12.dp.toPx() * scaleFactor)
            close()
        }
        drawPath(
            path = bellPath,
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0xFF0284C7), Color(0xFF7DD3FC), Color(0xFFE0F2FE)),
                startX = headCenter.x - 17.dp.toPx() * scaleFactor,
                endX = headCenter.x + 17.dp.toPx() * scaleFactor
            )
        )
        drawPath(
            path = bellPath,
            color = Color(0xFF0369A1),
            style = Stroke(width = 1.6.dp.toPx(), join = StrokeJoin.Round)
        )

        // Nozzle face plate with spray jet dots
        drawOval(
            color = Color(0xFFE2E8F0),
            topLeft = Offset(
                headCenter.x - 17.dp.toPx() * scaleFactor,
                headCenter.y + 8.dp.toPx() * scaleFactor
            ),
            size = Size(34.dp.toPx() * scaleFactor, 9.dp.toPx() * scaleFactor)
        )
        drawOval(
            color = Color(0xFF64748B),
            topLeft = Offset(
                headCenter.x - 17.dp.toPx() * scaleFactor,
                headCenter.y + 8.dp.toPx() * scaleFactor
            ),
            size = Size(34.dp.toPx() * scaleFactor, 9.dp.toPx() * scaleFactor),
            style = Stroke(width = 1.2.dp.toPx())
        )
        for (dotIdx in -2..2) {
            drawCircle(
                color = if (isSpraying) Color(0xFF0284C7) else Color(0xFF64748B),
                radius = 1.5.dp.toPx() * scaleFactor,
                center = Offset(
                    headCenter.x + dotIdx * 5.2.dp.toPx() * scaleFactor,
                    headCenter.y + 12.5.dp.toPx() * scaleFactor
                )
            )
        }
    }
}

/**
 * Draws the cosy wooden/lily serving dish where the draggable food treat rests in Feed Mode,
 * plus gentle animated guiding dots toward the pet while resting.
 */
internal fun DrawScope.drawFoodServingDish(
    dishCenter: Offset,
    petCenter: Offset,
    isFoodResting: Boolean,
    animPhase: Float
) {
    val rx = 31.dp.toPx()
    val ry = 12.dp.toPx()
    // Dish shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.22f),
        topLeft = Offset(dishCenter.x - rx * 1.04f, dishCenter.y - ry * 0.4f + 5.dp.toPx()),
        size = Size(rx * 2.08f, ry * 1.9f)
    )
    // Wooden bowl base
    drawOval(
        color = Color(0xFF92400E),
        topLeft = Offset(dishCenter.x - rx, dishCenter.y - ry * 0.4f + 2.dp.toPx()),
        size = Size(rx * 2f, ry * 1.85f)
    )
    // Warm cream saucer interior
    drawOval(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFFFFFBEB), Color(0xFFFDE68A)),
            startY = dishCenter.y - ry,
            endY = dishCenter.y + ry
        ),
        topLeft = Offset(dishCenter.x - rx * 0.90f, dishCenter.y - ry * 0.85f),
        size = Size(rx * 1.80f, ry * 1.55f)
    )
    drawOval(
        color = Color(0xFFD97706).copy(alpha = 0.65f),
        topLeft = Offset(dishCenter.x - rx * 0.90f, dishCenter.y - ry * 0.85f),
        size = Size(rx * 1.80f, ry * 1.55f),
        style = Stroke(width = 1.5.dp.toPx())
    )

    // Subtle animated dotted trail guiding kids to drag the treat up to their pet!
    if (isFoodResting) {
        for (step in 1..3) {
            val baseT = 0.24f + step * 0.16f
            val wave = ((animPhase / (2f * PI.toFloat())) * 1.4f + step * 0.28f) % 1f
            val alpha = sin(wave * PI).toFloat().coerceIn(0f, 1f) * 0.72f
            val px = dishCenter.x + (petCenter.x - dishCenter.x) * baseT
            val py = (dishCenter.y - 12.dp.toPx()) + (petCenter.y - (dishCenter.y - 12.dp.toPx())) * baseT
            drawCircle(
                color = Color.White.copy(alpha = alpha),
                radius = (3.0f + step * 0.4f).dp.toPx(),
                center = Offset(px, py)
            )
        }
    }
}
