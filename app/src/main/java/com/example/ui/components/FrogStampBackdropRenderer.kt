package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.domain.gamification.FrogStamp
import com.example.domain.gamification.StampBackdrop
import com.example.domain.gamification.StampMarking
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws all 18 naturalistic amphibian habitats and live animated atmospheric effects
 * for higher-tier Epic & Mythic stamps.
 */
internal fun DrawScope.drawRealisticStampBackdrop(
    backdrop: StampBackdrop,
    left: Float,
    top: Float,
    w: Float,
    h: Float,
    pulsePhase: Float = 0f
) {
    val bgColors = when (backdrop) {
        StampBackdrop.LILY_POND -> listOf(Color(0xFFCDEEE5), Color(0xFF56C1CC), Color(0xFF1F7A8C))
        StampBackdrop.RAINFOREST_LEAF -> listOf(Color(0xFF0A3A3A), Color(0xFF125B50), Color(0xFF0E2F23))
        StampBackdrop.WOODLAND_MOSS -> listOf(Color(0xFFC9E4C5), Color(0xFF74B49B), Color(0xFF3A6B52))
        StampBackdrop.TROPICAL_MIST -> listOf(Color(0xFFFDE2C4), Color(0xFF9EC5B9), Color(0xFF3E5C5E))
        StampBackdrop.DESERT_DUNES -> listOf(Color(0xFFFFE6B8), Color(0xFFF3A75A), Color(0xFFB55D3B))
        StampBackdrop.CRYSTAL_STREAM -> listOf(Color(0xFFD8F6FA), Color(0xFF6FB2D2), Color(0xFF234E70))
        StampBackdrop.STARLIGHT_SKY -> listOf(Color(0xFF0B0524), Color(0xFF1D1147), Color(0xFF371B6E))
        StampBackdrop.ROYAL_PALACE -> listOf(Color(0xFF28124D), Color(0xFF5E2585), Color(0xFFC77D1A))
        StampBackdrop.BAMBOO_GROVE -> listOf(Color(0xFFDDF3E4), Color(0xFF7CC49E), Color(0xFF285943))
        StampBackdrop.VOLCANIC_BASALT -> listOf(Color(0xFF231F28), Color(0xFF422C34), Color(0xFF8C3B2B))
        StampBackdrop.AUTUMN_CANOPY -> listOf(Color(0xFFFFE5B4), Color(0xFFDF8B4C), Color(0xFF6B3A26))
        StampBackdrop.AURORA_GLACIER -> listOf(Color(0xFF091A33), Color(0xFF12466B), Color(0xFF208AAE))
        StampBackdrop.SUBTERRANEAN_CAVE -> listOf(Color(0xFF0B1628), Color(0xFF132D46), Color(0xFF1B4965))
        StampBackdrop.MOUNTAIN_RIVERBED -> listOf(Color(0xFFBCE6E2), Color(0xFF4A8B94), Color(0xFF1E434C))
        StampBackdrop.CYPRESS_BAYOU -> listOf(Color(0xFF26403B), Color(0xFF3A6058), Color(0xFF18302C))
        StampBackdrop.EMERALD_SOIL_BURROW -> listOf(Color(0xFF3C2A21), Color(0xFF5C4033), Color(0xFF231812))
        StampBackdrop.SAKURA_KOI_POND -> listOf(Color(0xFFFFE5EC), Color(0xFF9AC5C5), Color(0xFF1B4965))
        StampBackdrop.ASTRAL_LOTUS_THRONE -> listOf(Color(0xFF140836), Color(0xFF3A136E), Color(0xFF8F3E82), Color(0xFFD98B1E))
    }

    drawRect(
        brush = Brush.verticalGradient(bgColors, startY = top, endY = top + h),
        topLeft = Offset(left, top),
        size = Size(w, h)
    )

    val glowCol = when (backdrop) {
        StampBackdrop.STARLIGHT_SKY, StampBackdrop.AURORA_GLACIER -> Color(0x5580FFDB)
        StampBackdrop.SUBTERRANEAN_CAVE -> Color(0x5548CAE4)
        StampBackdrop.VOLCANIC_BASALT -> Color(0x55FF7B00)
        StampBackdrop.ROYAL_PALACE, StampBackdrop.ASTRAL_LOTUS_THRONE -> Color(0x66FFE66D)
        StampBackdrop.SAKURA_KOI_POND -> Color(0x66FFB3C6)
        else -> Color(0x44FFF8DC)
    }
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(glowCol, Color.Transparent),
            center = Offset(left + w * 0.25f, top + h * 0.20f),
            radius = w * 0.72f
        ),
        radius = w * 0.72f,
        center = Offset(left + w * 0.25f, top + h * 0.20f)
    )

    when (backdrop) {
        StampBackdrop.LILY_POND -> {
            listOf(0.12f, 0.19f, 0.84f, 0.90f).forEachIndexed { idx, rx ->
                val x = left + w * rx
                drawLine(
                    color = Color(0xFF1B5E42).copy(alpha = 0.45f),
                    start = Offset(x, top + h * 0.74f),
                    end = Offset(x + (if (idx % 2 == 0) -w * 0.04f else w * 0.03f), top + h * (0.24f + idx * 0.04f)),
                    strokeWidth = w * 0.024f,
                    cap = StrokeCap.Round
                )
            }
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0x442EC4B6), Color(0xAA0F4C5C)),
                    startY = top + h * 0.62f,
                    endY = top + h
                ),
                topLeft = Offset(left, top + h * 0.62f),
                size = Size(w, h * 0.38f)
            )
            drawOval(
                color = Color.White.copy(alpha = 0.28f),
                topLeft = Offset(left + w * 0.04f, top + h * 0.71f),
                size = Size(w * 0.92f, h * 0.23f),
                style = Stroke(w * 0.012f)
            )
            val padRect = Rect(left + w * 0.08f, top + h * 0.68f, left + w * 0.92f, top + h * 0.95f)
            val padPath = Path().apply {
                moveTo(padRect.center.x, padRect.center.y)
                arcTo(padRect, 18f, 326f, false)
                close()
            }
            drawPath(
                path = padPath,
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF52B788), Color(0xFF2D6A4F), Color(0xFF1B4332)),
                    center = Offset(left + w * 0.42f, top + h * 0.76f),
                    radius = w * 0.52f
                )
            )
            listOf(105.0, 165.0, 225.0, 290.0).forEach { deg ->
                val rad = deg * PI / 180.0
                drawLine(
                    color = Color(0xFF95D5B2).copy(alpha = 0.40f),
                    start = padRect.center,
                    end = Offset(
                        padRect.center.x + (cos(rad) * padRect.width * 0.42f).toFloat(),
                        padRect.center.y + (sin(rad) * padRect.height * 0.42f).toFloat()
                    ),
                    strokeWidth = w * 0.008f
                )
            }
            val lx = left + w * 0.80f
            val ly = top + h * 0.73f
            drawOval(Color(0xFFFF85A2), Offset(lx - w * 0.07f, ly - h * 0.03f), Size(w * 0.14f, h * 0.055f))
            drawOval(Color(0xFFFFC2D4), Offset(lx - w * 0.05f, ly - h * 0.045f), Size(w * 0.10f, h * 0.05f))
            drawCircle(Color(0xFFFFCA3A), w * 0.022f, Offset(lx, ly - h * 0.015f))
        }

        StampBackdrop.RAINFOREST_LEAF -> {
            drawOval(Color(0xFF1B4332).copy(alpha = 0.70f), Offset(left - w * 0.18f, top - h * 0.08f), Size(w * 0.65f, h * 0.45f))
            drawOval(Color(0xFF2D6A4F).copy(alpha = 0.55f), Offset(left + w * 0.58f, top + h * 0.04f), Size(w * 0.60f, h * 0.42f))
            listOf(0.18f to 0.24f, 0.80f to 0.18f, 0.72f to 0.38f, 0.24f to 0.42f).forEach { (dx, dy) ->
                drawCircle(Color(0x66D8F3DC), w * 0.018f, Offset(left + w * dx, top + h * dy))
            }
            val leafPath = Path().apply {
                moveTo(left - w * 0.08f, top + h * 0.76f)
                quadraticTo(left + w * 0.45f, top + h * 0.56f, left + w * 1.08f, top + h * 0.70f)
                lineTo(left + w * 1.08f, top + h * 1.04f)
                lineTo(left - w * 0.08f, top + h * 1.04f)
                close()
            }
            drawPath(
                path = leafPath,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF40916C), Color(0xFF2D6A4F), Color(0xFF1B4332)),
                    start = Offset(left, top + h * 0.64f),
                    end = Offset(left + w, top + h)
                )
            )
            drawLine(Color(0xFF95D5B2).copy(alpha = 0.55f), Offset(left, top + h * 0.86f), Offset(left + w, top + h * 0.73f), w * 0.018f)
            for (v in 1..4) {
                val vx = left + w * (v * 0.20f)
                val vy = top + h * (0.86f - v * 0.026f)
                drawLine(Color(0xFF74C69D).copy(alpha = 0.35f), Offset(vx, vy), Offset(vx - w * 0.10f, vy - h * 0.09f), w * 0.008f)
                drawLine(Color(0xFF74C69D).copy(alpha = 0.35f), Offset(vx, vy), Offset(vx + w * 0.09f, vy + h * 0.08f), w * 0.008f)
            }
        }

        StampBackdrop.WOODLAND_MOSS -> {
            drawOval(Color(0x33FFF8DC), Offset(left + w * 0.15f, top + h * 0.05f), Size(w * 0.42f, h * 0.42f))
            listOf(0.14f to -1f, 0.86f to 1f).forEach { (fx, dir) ->
                val bx = left + w * fx
                drawLine(Color(0xFF2D6A4F).copy(alpha = 0.65f), Offset(bx, top + h * 0.78f), Offset(bx + dir * w * 0.08f, top + h * 0.30f), w * 0.018f, StrokeCap.Round)
                for (f in 0..3) {
                    val fy = top + h * (0.40f + f * 0.09f)
                    drawOval(Color(0xFF40916C).copy(alpha = 0.65f), Offset(bx - w * 0.07f, fy), Size(w * 0.14f, h * 0.036f))
                }
            }
            drawOval(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF52B788), Color(0xFF3A7D56), Color(0xFF2A4D3B)),
                    startY = top + h * 0.65f,
                    endY = top + h * 1.05f
                ),
                topLeft = Offset(left - w * 0.12f, top + h * 0.66f),
                size = Size(w * 1.24f, h * 0.46f)
            )
            drawRoundRect(Color(0xFFF5EBDC), Offset(left + w * 0.13f, top + h * 0.74f), Size(w * 0.036f, h * 0.08f), CornerRadius(w * 0.01f))
            drawArc(Color(0xFFD97724), 180f, 180f, true, Offset(left + w * 0.09f, top + h * 0.70f), Size(w * 0.115f, h * 0.085f))
        }

        StampBackdrop.TROPICAL_MIST -> {
            val drift = sin(pulsePhase) * w * 0.035f
            drawOval(Color.White.copy(alpha = 0.25f), Offset(left - w * 0.20f + drift, top + h * 0.16f), Size(w * 0.90f, h * 0.24f))
            drawOval(Color.White.copy(alpha = 0.20f), Offset(left + w * 0.28f - drift, top + h * 0.34f), Size(w * 0.85f, h * 0.20f))
            val branch = Path().apply {
                moveTo(left - w * 0.05f, top + h * 0.78f)
                quadraticTo(left + w * 0.50f, top + h * 0.68f, left + w * 1.05f, top + h * 0.77f)
                lineTo(left + w * 1.05f, top + h * 0.98f)
                lineTo(left - w * 0.05f, top + h * 0.98f)
                close()
            }
            drawPath(
                branch,
                Brush.verticalGradient(listOf(Color(0xFF6B4F3B), Color(0xFF3E2C20)), startY = top + h * 0.68f, endY = top + h)
            )
            drawOval(Color(0xFF52B788).copy(alpha = 0.72f), Offset(left + w * 0.08f, top + h * 0.70f), Size(w * 0.32f, h * 0.08f))
            drawOval(Color(0xFF40916C).copy(alpha = 0.68f), Offset(left + w * 0.64f, top + h * 0.71f), Size(w * 0.28f, h * 0.07f))
        }

        StampBackdrop.DESERT_DUNES -> {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFF8DC), Color(0xFFFFD166), Color.Transparent),
                    center = Offset(left + w * 0.78f, top + h * 0.22f),
                    radius = w * 0.25f
                ),
                radius = w * 0.25f,
                center = Offset(left + w * 0.78f, top + h * 0.22f)
            )
            drawOval(Color(0xFFD98A4E), Offset(left - w * 0.25f, top + h * 0.56f), Size(w * 1.15f, h * 0.40f))
            drawOval(
                brush = Brush.verticalGradient(listOf(Color(0xFFF3C582), Color(0xFFC98042)), startY = top + h * 0.66f, endY = top + h),
                topLeft = Offset(left - w * 0.12f, top + h * 0.66f),
                size = Size(w * 1.24f, h * 0.48f)
            )
            for (r in 0..2) {
                val ry = top + h * (0.78f + r * 0.06f)
                drawLine(Color(0x668C4A22), Offset(left + w * 0.12f, ry), Offset(left + w * 0.88f, ry + h * 0.015f), w * 0.009f)
            }
        }

        StampBackdrop.CRYSTAL_STREAM -> {
            drawLine(Color.White.copy(alpha = 0.32f), Offset(left + w * 0.76f, top), Offset(left + w * 0.72f, top + h * 0.72f), w * 0.08f)
            drawLine(Color.White.copy(alpha = 0.22f), Offset(left + w * 0.86f, top), Offset(left + w * 0.84f, top + h * 0.72f), w * 0.05f)
            drawOval(
                brush = Brush.verticalGradient(listOf(Color(0xFF7B9EA8), Color(0xFF425D69)), startY = top + h * 0.66f, endY = top + h),
                topLeft = Offset(left + w * 0.05f, top + h * 0.68f),
                size = Size(w * 0.90f, h * 0.36f)
            )
            drawOval(Color(0x99E0FBFC), Offset(left + w * 0.16f, top + h * 0.72f), Size(w * 0.32f, h * 0.06f))
        }

        StampBackdrop.STARLIGHT_SKY -> {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x667B61FF), Color(0x3364DFDF), Color.Transparent),
                    center = Offset(left + w * 0.36f, top + h * 0.34f),
                    radius = w * 0.56f
                ),
                radius = w * 0.56f,
                center = Offset(left + w * 0.36f, top + h * 0.34f)
            )
            val stars = listOf(0.14f to 0.16f, 0.30f to 0.24f, 0.52f to 0.14f, 0.18f to 0.44f, 0.84f to 0.44f, 0.68f to 0.28f)
            stars.forEachIndexed { idx, (sx, sy) ->
                val twinkle = 0.65f + 0.35f * sin(pulsePhase + idx * 1.1f)
                drawCircle(
                    Color(0xFFFFF8DC).copy(alpha = twinkle),
                    w * (if (idx % 2 == 0) 0.019f else 0.013f),
                    Offset(left + w * sx, top + h * sy)
                )
            }
            drawCircle(Color(0xFFFFE66D), w * 0.11f, Offset(left + w * 0.79f, top + h * 0.21f))
            drawCircle(Color(0xFF180D3C), w * 0.095f, Offset(left + w * 0.84f, top + h * 0.18f))
            drawOval(
                brush = Brush.horizontalGradient(listOf(Color(0xFF3A0CA3), Color(0xFF4895EF), Color(0xFF4CC9F0))),
                topLeft = Offset(left + w * 0.08f, top + h * 0.70f),
                size = Size(w * 0.84f, h * 0.24f)
            )
        }

        StampBackdrop.ROYAL_PALACE -> {
            val cx = left + w * 0.5f
            val cy = top + h * 0.48f
            for (i in 0 until 16) {
                val a = (i * 22.5) * PI / 180.0
                drawLine(
                    color = Color(0xFFFFE66D).copy(alpha = if (i % 2 == 0) 0.24f else 0.12f),
                    start = Offset(cx, cy),
                    end = Offset(cx + (cos(a) * w).toFloat(), cy + (sin(a) * h).toFloat()),
                    strokeWidth = w * 0.036f
                )
            }
            for (p in -2..2) {
                drawOval(
                    brush = Brush.verticalGradient(listOf(Color(0xFFFFB3C6), Color(0xFFE0578A))),
                    topLeft = Offset(cx + p * w * 0.14f - w * 0.12f, top + h * 0.69f + abs(p) * h * 0.015f),
                    size = Size(w * 0.24f, h * 0.22f)
                )
            }
            drawOval(
                brush = Brush.verticalGradient(listOf(Color(0xFFFFE57F), Color(0xFFD98B1E))),
                topLeft = Offset(left + w * 0.14f, top + h * 0.72f),
                size = Size(w * 0.72f, h * 0.20f)
            )
        }

        StampBackdrop.BAMBOO_GROVE -> {
            listOf(0.14f, 0.26f, 0.78f, 0.89f).forEachIndexed { idx, bx ->
                val x = left + w * bx
                val stalkW = w * (if (idx % 2 == 0) 0.07f else 0.05f)
                drawRect(
                    brush = Brush.horizontalGradient(
                        listOf(Color(0xFF2D6A4F), Color(0xFF74C69D), Color(0xFF1B4332)),
                        startX = x - stalkW * 0.5f,
                        endX = x + stalkW * 0.5f
                    ),
                    topLeft = Offset(x - stalkW * 0.5f, top),
                    size = Size(stalkW, h * 0.86f)
                )
                for (n in 1..3) {
                    val ny = top + h * (n * 0.22f)
                    drawLine(Color(0xFF1B4332), Offset(x - stalkW * 0.6f, ny), Offset(x + stalkW * 0.6f, ny), w * 0.012f)
                }
            }
            // Temple cloud mist wisps
            val mistShift = sin(pulsePhase) * w * 0.04f
            drawOval(Color(0x55FFF8DC), Offset(left + w * 0.04f + mistShift, top + h * 0.54f), Size(w * 0.55f, h * 0.14f))
            drawOval(
                brush = Brush.verticalGradient(listOf(Color(0xFF40916C), Color(0xFF1B4332))),
                topLeft = Offset(left + w * 0.08f, top + h * 0.68f),
                size = Size(w * 0.84f, h * 0.28f)
            )
        }

        StampBackdrop.VOLCANIC_BASALT -> {
            // Animated rising glowing embers
            listOf(0.16f to 0.24f, 0.82f to 0.20f, 0.68f to 0.36f, 0.28f to 0.44f, 0.52f to 0.18f).forEachIndexed { idx, (ex, ey) ->
                val rise = ((pulsePhase / (2f * PI.toFloat()) + idx * 0.23f) % 1f)
                val emberY = top + h * ((ey - rise * 0.22f + 0.65f) % 0.65f)
                val alpha = (0.4f + 0.6f * sin(pulsePhase + idx)).coerceIn(0.2f, 1f)
                drawCircle(Color(0xFFFFCA3A).copy(alpha = alpha), w * 0.019f, Offset(left + w * ex, emberY))
            }
            val rock = Path().apply {
                moveTo(left, top + h * 0.76f)
                lineTo(left + w * 0.22f, top + h * 0.67f)
                lineTo(left + w * 0.78f, top + h * 0.67f)
                lineTo(left + w, top + h * 0.76f)
                lineTo(left + w, top + h)
                lineTo(left, top + h)
                close()
            }
            drawPath(rock, Brush.verticalGradient(listOf(Color(0xFF4A3F4B), Color(0xFF1F1B24)), startY = top + h * 0.67f, endY = top + h))
            drawLine(Color(0xFFFF6D00).copy(alpha = 0.68f), Offset(left + w * 0.14f, top + h * 0.82f), Offset(left + w * 0.38f, top + h * 0.92f), w * 0.015f)
            drawLine(Color(0xFFFFCA3A).copy(alpha = 0.55f), Offset(left + w * 0.64f, top + h * 0.84f), Offset(left + w * 0.86f, top + h * 0.90f), w * 0.012f)
        }

        StampBackdrop.AUTUMN_CANOPY -> {
            drawOval(Color(0xFFD97724).copy(alpha = 0.75f), Offset(left + w * 0.12f, top + h * 0.16f), Size(w * 0.12f, h * 0.06f))
            drawOval(Color(0xFFC53030).copy(alpha = 0.70f), Offset(left + w * 0.76f, top + h * 0.22f), Size(w * 0.13f, h * 0.065f))
            drawOval(
                brush = Brush.verticalGradient(listOf(Color(0xFFB56537), Color(0xFF6B3A26), Color(0xFF452418))),
                topLeft = Offset(left - w * 0.10f, top + h * 0.67f),
                size = Size(w * 1.20f, h * 0.42f)
            )
            drawOval(Color(0xFFE09F3E).copy(alpha = 0.72f), Offset(left + w * 0.12f, top + h * 0.75f), Size(w * 0.26f, h * 0.09f))
            drawOval(Color(0xFF9E2A2B).copy(alpha = 0.65f), Offset(left + w * 0.64f, top + h * 0.76f), Size(w * 0.25f, h * 0.08f))
        }

        StampBackdrop.AURORA_GLACIER -> {
            val wave = sin(pulsePhase) * h * 0.04f
            val ribbon1 = Path().apply {
                moveTo(left, top + h * 0.30f + wave)
                cubicTo(left + w * 0.32f, top + h * 0.08f - wave, left + w * 0.66f, top + h * 0.42f + wave, left + w, top + h * 0.16f - wave)
                lineTo(left + w, top + h * 0.34f - wave)
                cubicTo(left + w * 0.66f, top + h * 0.56f + wave, left + w * 0.32f, top + h * 0.24f - wave, left, top + h * 0.46f + wave)
                close()
            }
            drawPath(
                ribbon1,
                Brush.horizontalGradient(listOf(Color(0x7780FFDB), Color(0x8872EFDD), Color(0x77A78BFA), Color(0x66FF85A2)))
            )
            val ice = Path().apply {
                moveTo(left, top + h * 0.76f)
                lineTo(left + w * 0.20f, top + h * 0.68f)
                lineTo(left + w * 0.80f, top + h * 0.68f)
                lineTo(left + w, top + h * 0.76f)
                lineTo(left + w, top + h)
                lineTo(left, top + h)
                close()
            }
            drawPath(ice, Brush.verticalGradient(listOf(Color(0xFFE0FBFC), Color(0xFF90E0EF), Color(0xFF0077B6)), startY = top + h * 0.68f, endY = top + h))
        }

        StampBackdrop.SUBTERRANEAN_CAVE -> {
            // Hanging karst stalactites + glowing mineral crystals + underground cave pool
            listOf(0.14f to 0.28f, 0.30f to 0.18f, 0.74f to 0.24f, 0.88f to 0.32f).forEach { (sx, sh) ->
                val stal = Path().apply {
                    moveTo(left + w * (sx - 0.07f), top)
                    lineTo(left + w * sx, top + h * sh)
                    lineTo(left + w * (sx + 0.07f), top)
                    close()
                }
                drawPath(stal, Color(0xFF1F3B52))
            }
            // Glowing bioluminescent turquoise crystals on cave wall
            val crystalGlow = 0.65f + 0.35f * sin(pulsePhase)
            listOf(0.16f to 0.62f, 0.84f to 0.58f).forEach { (cxPos, cyPos) ->
                val crystal = Path().apply {
                    moveTo(left + w * cxPos, top + h * (cyPos - 0.12f))
                    lineTo(left + w * (cxPos + 0.055f), top + h * cyPos)
                    lineTo(left + w * cxPos, top + h * (cyPos + 0.08f))
                    lineTo(left + w * (cxPos - 0.055f), top + h * cyPos)
                    close()
                }
                drawPath(crystal, Color(0xFF72EFDD).copy(alpha = crystalGlow))
            }
            // Underground luminous mirror pool
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0x8838B6FF), Color(0xCC0D2842)), startY = top + h * 0.66f, endY = top + h),
                topLeft = Offset(left, top + h * 0.66f),
                size = Size(w, h * 0.34f)
            )
            drawOval(Color(0x5580FFDB), Offset(left + w * 0.10f, top + h * 0.73f), Size(w * 0.80f, h * 0.16f), style = Stroke(w * 0.010f))
        }

        StampBackdrop.MOUNTAIN_RIVERBED -> {
            // Flowing current ribbons + smooth rounded mossy river boulders
            for (c in 0..2) {
                val cy = top + h * (0.24f + c * 0.14f)
                val riverLine = Path().apply {
                    moveTo(left, cy)
                    quadraticTo(left + w * 0.50f, cy - h * 0.06f, left + w, cy + h * 0.04f)
                }
                drawPath(riverLine, Color.White.copy(alpha = 0.28f), style = Stroke(w * 0.022f, cap = StrokeCap.Round))
            }
            drawOval(Color(0xFF5D6B6A), Offset(left - w * 0.08f, top + h * 0.66f), Size(w * 0.48f, h * 0.34f))
            drawOval(Color(0xFF4A5857), Offset(left + w * 0.52f, top + h * 0.64f), Size(w * 0.54f, h * 0.38f))
            drawOval(
                brush = Brush.verticalGradient(listOf(Color(0xFF6B7F79), Color(0xFF394A47))),
                topLeft = Offset(left + w * 0.12f, top + h * 0.70f),
                size = Size(w * 0.76f, h * 0.32f)
            )
        }

        StampBackdrop.CYPRESS_BAYOU -> {
            // Misty cypress trunks, hanging Spanish moss, and calm emerald water
            listOf(0.12f, 0.86f).forEach { tx ->
                drawRect(Color(0xFF1F2E28), Offset(left + w * (tx - 0.05f), top), Size(w * 0.10f, h * 0.78f))
                drawOval(Color(0xFF52796F).copy(alpha = 0.55f), Offset(left + w * (tx - 0.09f), top + h * 0.08f), Size(w * 0.18f, h * 0.28f))
            }
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0x9934706A), Color(0xDD112926)), startY = top + h * 0.58f, endY = top + h),
                topLeft = Offset(left, top + h * 0.58f),
                size = Size(w, h * 0.42f)
            )
            // Floating duckweed dots
            listOf(0.22f to 0.74f, 0.34f to 0.82f, 0.74f to 0.76f, 0.62f to 0.86f).forEach { (dx, dy) ->
                drawCircle(Color(0xFF74C69D).copy(alpha = 0.6f), w * 0.018f, Offset(left + w * dx, top + h * dy))
            }
        }

        StampBackdrop.EMERALD_SOIL_BURROW -> {
            // Layered rainforest humus cross-section with mossy top crust & hanging roots
            drawRect(Color(0xFF40916C), Offset(left, top), Size(w, h * 0.16f))
            drawOval(Color(0xFF52B788), Offset(left - w * 0.10f, top + h * 0.04f), Size(w * 0.65f, h * 0.18f))
            drawOval(Color(0xFF2D6A4F), Offset(left + w * 0.45f, top + h * 0.03f), Size(w * 0.65f, h * 0.18f))
            // Delicate dangling roots
            listOf(0.22f, 0.50f, 0.78f).forEach { rx ->
                val root = Path().apply {
                    moveTo(left + w * rx, top + h * 0.14f)
                    quadraticTo(left + w * (rx - 0.05f), top + h * 0.28f, left + w * (rx + 0.03f), top + h * 0.40f)
                }
                drawPath(root, Color(0xFF8D6E63).copy(alpha = 0.65f), style = Stroke(w * 0.014f, cap = StrokeCap.Round))
            }
            // Burrow chamber shadow & pebbles
            drawOval(Color(0xFF281B14), Offset(left + w * 0.06f, top + h * 0.68f), Size(w * 0.88f, h * 0.28f))
            listOf(0.18f to 0.80f, 0.80f to 0.78f, 0.66f to 0.88f).forEach { (px, py) ->
                drawCircle(Color(0xFF795548), w * 0.028f, Offset(left + w * px, top + h * py))
            }
        }

        StampBackdrop.SAKURA_KOI_POND -> {
            // Tranquil indigo sanctuary pond + drifting pink sakura blossoms!
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0x66457B9D), Color(0xDD1D3557)), startY = top + h * 0.44f, endY = top + h),
                topLeft = Offset(left, top + h * 0.44f),
                size = Size(w, h * 0.56f)
            )
            // Soft water ripple rings
            val rippleR = w * (0.34f + 0.05f * sin(pulsePhase))
            drawCircle(Color.White.copy(alpha = 0.24f), rippleR, Offset(left + w * 0.50f, top + h * 0.66f), style = Stroke(w * 0.010f))
            // Sakura branch peeking from top-left
            drawLine(Color(0xFF5C3A2E), Offset(left, top + h * 0.14f), Offset(left + w * 0.42f, top + h * 0.26f), w * 0.026f, StrokeCap.Round)
            listOf(0.16f to 0.16f, 0.28f to 0.20f, 0.39f to 0.24f).forEach { (bx, by) ->
                drawCircle(Color(0xFFFFB3C6), w * 0.048f, Offset(left + w * bx, top + h * by))
                drawCircle(Color(0xFFFFE5EC), w * 0.022f, Offset(left + w * bx, top + h * by))
            }
            // Gently drifting sakura petals
            val drift = sin(pulsePhase) * w * 0.04f
            listOf(0.76f to 0.18f, 0.64f to 0.34f, 0.22f to 0.42f, 0.82f to 0.48f).forEachIndexed { idx, (px, py) ->
                drawOval(
                    color = if (idx % 2 == 0) Color(0xFFFF85A2) else Color(0xFFFFC2D4),
                    topLeft = Offset(left + w * px + (if (idx % 2 == 0) drift else -drift), top + h * py),
                    size = Size(w * 0.058f, h * 0.028f)
                )
            }
        }

        StampBackdrop.ASTRAL_LOTUS_THRONE -> {
            // Grand #36 Finale Backdrop: Rotating gilded sunburst rays + starfield + radiant lotus throne!
            val cx = left + w * 0.5f
            val cy = top + h * 0.46f
            val rotOffset = (pulsePhase * 180.0 / PI) * 0.25
            for (i in 0 until 18) {
                val a = (i * 20.0 + rotOffset) * PI / 180.0
                drawLine(
                    color = if (i % 2 == 0) Color(0xFFFFE66D).copy(alpha = 0.28f) else Color(0xFF80FFDB).copy(alpha = 0.16f),
                    start = Offset(cx, cy),
                    end = Offset(cx + (cos(a) * w).toFloat(), cy + (sin(a) * h).toFloat()),
                    strokeWidth = w * 0.032f
                )
            }
            // Celestial halo ring behind the Sovereign
            drawCircle(
                color = Color(0xFFFFE66D).copy(alpha = 0.45f + 0.25f * sin(pulsePhase)),
                radius = w * 0.36f,
                center = Offset(cx, cy),
                style = Stroke(w * 0.016f)
            )
            // Twinkling astral stars
            listOf(0.14f to 0.16f, 0.86f to 0.18f, 0.20f to 0.38f, 0.82f to 0.40f).forEachIndexed { idx, (sx, sy) ->
                val s = 0.7f + 0.3f * sin(pulsePhase + idx * 1.4f)
                drawStampTinyStar(Offset(left + w * sx, top + h * sy), w * 0.034f * s, Color(0xFFFFF8DC))
            }
            // Layered jeweled rose-and-gold lotus throne
            for (p in -2..2) {
                drawOval(
                    brush = Brush.verticalGradient(listOf(Color(0xFFFFC2D4), Color(0xFFE0578A), Color(0xFF8A1C54))),
                    topLeft = Offset(cx + p * w * 0.15f - w * 0.13f, top + h * 0.68f + abs(p) * h * 0.018f),
                    size = Size(w * 0.26f, h * 0.24f)
                )
            }
            drawOval(
                brush = Brush.verticalGradient(listOf(Color(0xFFFFF3B0), Color(0xFFFFCA3A), Color(0xFFB57200))),
                topLeft = Offset(left + w * 0.12f, top + h * 0.72f),
                size = Size(w * 0.76f, h * 0.20f)
            )
        }
    }
}

/**
 * Draws foreground animated prestige particles (pollen, stardust, aurora sparkles, embers)
 * layered gracefully over the creature for late-album Epic & Mythic stamps.
 */
internal fun DrawScope.drawPrestigeForegroundEffects(
    stamp: FrogStamp,
    left: Float,
    top: Float,
    w: Float,
    h: Float,
    pulsePhase: Float
) {
    if (stamp.prestigeLevel < 3 && stamp.marking != StampMarking.UV_FLUORESCENT_SKULL) return

    when (stamp.marking) {
        StampMarking.CLOUD_FOREST_GOLD_GLOW -> {
            // Drifting golden cloud-forest pollen motes
            listOf(0.20f to 0.28f, 0.78f to 0.24f, 0.82f to 0.56f, 0.18f to 0.62f).forEachIndexed { idx, (mx, my) ->
                val dy = sin(pulsePhase + idx * 1.5f) * h * 0.03f
                val alpha = 0.5f + 0.45f * cos(pulsePhase + idx)
                drawCircle(Color(0xFFFFF3B0).copy(alpha = alpha), w * 0.020f, Offset(left + w * mx, top + h * my + dy))
            }
        }
        StampMarking.COSMIC_NEBULA_AXOLOTL,
        StampMarking.AURORA_PRISM_WINGS,
        StampMarking.IMPERIAL_JADE_DRAGON,
        StampMarking.SOLAR_PHOENIX_PLUMES,
        StampMarking.MOONSTONE_CRESCENT_SIGIL,
        StampMarking.OPALINE_COMET_CREST -> {
            val sparkColor = when (stamp.marking) {
                StampMarking.COSMIC_NEBULA_AXOLOTL -> Color(0xFF80FFDB)
                StampMarking.AURORA_PRISM_WINGS -> Color(0xFFE0FBFC)
                StampMarking.IMPERIAL_JADE_DRAGON -> Color(0xFFFFCA3A)
                StampMarking.MOONSTONE_CRESCENT_SIGIL -> Color(0xFF90E0EF)
                StampMarking.OPALINE_COMET_CREST -> Color(0xFFC4B5FD)
                else -> Color(0xFFFFE66D)
            }
            listOf(0.16f to 0.22f, 0.84f to 0.20f, 0.82f to 0.56f, 0.18f to 0.58f).forEachIndexed { idx, (sx, sy) ->
                val scale = 0.6f + 0.4f * sin(pulsePhase + idx * 1.6f)
                drawStampTinyStar(Offset(left + w * sx, top + h * sy), w * 0.036f * scale, sparkColor)
            }
        }
        StampMarking.ECLIPSE_CORONA_RINGS -> {
            // Orbiting golden solar-eclipse corona flares around #39!
            val cx = left + w * 0.5f
            val cy = top + h * 0.52f
            for (i in 0 until 5) {
                val angle = -pulsePhase * 0.8f + i * (PI.toFloat() * 2f / 5f)
                val ox = cx + cos(angle) * w * 0.38f
                val oy = cy + sin(angle) * h * 0.32f
                val col = if (i % 2 == 0) Color(0xFFFFD166) else Color(0xFFFF8500)
                drawStampTinyStar(Offset(ox, oy), w * 0.034f, col)
            }
        }
        StampMarking.ASTRAL_EMPEROR_CROWN -> {
            // Orbiting golden & turquoise celestial diamonds around #40!
            val cx = left + w * 0.5f
            val cy = top + h * 0.50f
            for (i in 0 until 6) {
                val angle = pulsePhase + i * (PI.toFloat() * 2f / 6f)
                val ox = cx + cos(angle) * w * 0.40f
                val oy = cy + sin(angle) * h * 0.34f
                val col = if (i % 2 == 0) Color(0xFFFFE66D) else Color(0xFF80FFDB)
                drawStampTinyStar(Offset(ox, oy), w * 0.036f, col)
            }
        }
        else -> Unit
    }
}
