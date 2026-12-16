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
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import com.example.domain.gamification.FrogStamp
import com.example.domain.gamification.StampBackdrop
import com.example.domain.gamification.StampMarking
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Museum-grade botanical & wildlife-plate Canvas renderer for collectible Frog Stamps.
 * Draws layered atmospheric habitats, natural perches, volumetric 3D amphibian anatomy
 * (folded muscular hind legs, webbed toes/suction pads, front forelimbs, tapered snout,
 * tympanum ear discs, dorsal folds, wet skin sheen, and realistic textured irises/pupils).
 */
internal fun DrawScope.drawRealisticStampBackdrop(
    backdrop: StampBackdrop,
    left: Float,
    top: Float,
    w: Float,
    h: Float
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
    }

    drawRect(
        brush = Brush.verticalGradient(bgColors, startY = top, endY = top + h),
        topLeft = Offset(left, top),
        size = Size(w, h)
    )

    // Soft top-left sunlight/moonlight atmospheric glow
    val glowCol = when (backdrop) {
        StampBackdrop.STARLIGHT_SKY, StampBackdrop.AURORA_GLACIER -> Color(0x5580FFDB)
        StampBackdrop.VOLCANIC_BASALT -> Color(0x55FF7B00)
        StampBackdrop.ROYAL_PALACE -> Color(0x66FFE66D)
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
            // Distant sunlit reeds & bokeh water glints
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
            // Water surface horizon & concentric pond ripples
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
            // Detailed notched lily pad with veins & pink water-lily bud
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
            // Tiny pink lotus bloom on right corner of pad
            val lx = left + w * 0.80f
            val ly = top + h * 0.73f
            drawOval(Color(0xFFFF85A2), Offset(lx - w * 0.07f, ly - h * 0.03f), Size(w * 0.14f, h * 0.055f))
            drawOval(Color(0xFFFFC2D4), Offset(lx - w * 0.05f, ly - h * 0.045f), Size(w * 0.10f, h * 0.05f))
            drawCircle(Color(0xFFFFCA3A), w * 0.022f, Offset(lx, ly - h * 0.015f))
        }

        StampBackdrop.RAINFOREST_LEAF -> {
            // Layered tropical monstera / heliconia canopy shadows in background
            drawOval(Color(0xFF1B4332).copy(alpha = 0.70f), Offset(left - w * 0.18f, top - h * 0.08f), Size(w * 0.65f, h * 0.45f))
            drawOval(Color(0xFF2D6A4F).copy(alpha = 0.55f), Offset(left + w * 0.58f, top + h * 0.04f), Size(w * 0.60f, h * 0.42f))
            // Rain mist droplets
            listOf(0.18f to 0.24f, 0.80f to 0.18f, 0.72f to 0.38f, 0.24f to 0.42f).forEach { (dx, dy) ->
                drawCircle(Color(0x66D8F3DC), w * 0.018f, Offset(left + w * dx, top + h * dy))
            }
            // Broad angled glossy rainforest leaf perch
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
            // Midrib & herringbone leaf veins
            drawLine(Color(0xFF95D5B2).copy(alpha = 0.55f), Offset(left, top + h * 0.86f), Offset(left + w, top + h * 0.73f), w * 0.018f)
            for (v in 1..4) {
                val vx = left + w * (v * 0.20f)
                val vy = top + h * (0.86f - v * 0.026f)
                drawLine(Color(0xFF74C69D).copy(alpha = 0.35f), Offset(vx, vy), Offset(vx - w * 0.10f, vy - h * 0.09f), w * 0.008f)
                drawLine(Color(0xFF74C69D).copy(alpha = 0.35f), Offset(vx, vy), Offset(vx + w * 0.09f, vy + h * 0.08f), w * 0.008f)
            }
        }

        StampBackdrop.WOODLAND_MOSS -> {
            // Dappled forest light beams
            drawOval(Color(0x33FFF8DC), Offset(left + w * 0.15f, top + h * 0.05f), Size(w * 0.42f, h * 0.42f))
            // Fern silhouettes behind mossy stone
            listOf(0.14f to -1f, 0.86f to 1f).forEach { (fx, dir) ->
                val bx = left + w * fx
                drawLine(Color(0xFF2D6A4F).copy(alpha = 0.65f), Offset(bx, top + h * 0.78f), Offset(bx + dir * w * 0.08f, top + h * 0.30f), w * 0.018f, StrokeCap.Round)
                for (f in 0..3) {
                    val fy = top + h * (0.40f + f * 0.09f)
                    drawOval(Color(0xFF40916C).copy(alpha = 0.65f), Offset(bx - w * 0.07f, fy), Size(w * 0.14f, h * 0.036f))
                }
            }
            // Mossy woodland stone mound
            drawOval(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF52B788), Color(0xFF3A7D56), Color(0xFF2A4D3B)),
                    startY = top + h * 0.65f,
                    endY = top + h * 1.05f
                ),
                topLeft = Offset(left - w * 0.12f, top + h * 0.66f),
                size = Size(w * 1.24f, h * 0.46f)
            )
            // Small woodland mushroom detail
            drawRoundRect(Color(0xFFF5EBDC), Offset(left + w * 0.13f, top + h * 0.74f), Size(w * 0.036f, h * 0.08f), CornerRadius(w * 0.01f))
            drawArc(Color(0xFFD97724), 180f, 180f, true, Offset(left + w * 0.09f, top + h * 0.70f), Size(w * 0.115f, h * 0.085f))
        }

        StampBackdrop.TROPICAL_MIST -> {
            // Soft cloud-forest mist banks
            drawOval(Color.White.copy(alpha = 0.25f), Offset(left - w * 0.20f, top + h * 0.16f), Size(w * 0.90f, h * 0.24f))
            drawOval(Color.White.copy(alpha = 0.20f), Offset(left + w * 0.28f, top + h * 0.34f), Size(w * 0.85f, h * 0.20f))
            // Mossy wet branch perch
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
            // Glowing desert sun & distant mesa ridge
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFF8DC), Color(0xFFFFD166), Color.Transparent),
                    center = Offset(left + w * 0.78f, top + h * 0.22f),
                    radius = w * 0.25f
                ),
                radius = w * 0.25f,
                center = Offset(left + w * 0.78f, top + h * 0.22f)
            )
            // Back dune & foreground sand ripples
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
            // Shimmering waterfall mist & smooth river stones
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
            // Nebula swirl + starry constellation + crescent moon
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x557B61FF), Color(0x2264DFDF), Color.Transparent),
                    center = Offset(left + w * 0.36f, top + h * 0.34f),
                    radius = w * 0.56f
                ),
                radius = w * 0.56f,
                center = Offset(left + w * 0.36f, top + h * 0.34f)
            )
            val stars = listOf(0.14f to 0.16f, 0.30f to 0.24f, 0.52f to 0.14f, 0.18f to 0.44f, 0.84f to 0.44f, 0.68f to 0.28f)
            stars.forEachIndexed { idx, (sx, sy) ->
                drawCircle(Color(0xFFFFF8DC), w * (if (idx % 2 == 0) 0.018f else 0.012f), Offset(left + w * sx, top + h * sy))
            }
            drawCircle(Color(0xFFFFE66D), w * 0.11f, Offset(left + w * 0.79f, top + h * 0.21f))
            drawCircle(Color(0xFF180D3C), w * 0.095f, Offset(left + w * 0.84f, top + h * 0.18f))
            // Luminous crystal lotus pad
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
            // Ornate gilded lotus throne petals
            for (p in -2..2) {
                drawOval(
                    brush = Brush.verticalGradient(listOf(Color(0xFFFFB3C6), Color(0xFFE0578A))),
                    topLeft = Offset(cx + p * w * 0.14f - w * 0.12f, top + h * 0.69f + kotlin.math.abs(p) * h * 0.015f),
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
            // Vertical sunlit bamboo stalks with nodes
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
            // Tranquil jade water & mossy stepping stone
            drawOval(
                brush = Brush.verticalGradient(listOf(Color(0xFF40916C), Color(0xFF1B4332))),
                topLeft = Offset(left + w * 0.08f, top + h * 0.68f),
                size = Size(w * 0.84f, h * 0.28f)
            )
            // Drifting sakura petals
            drawOval(Color(0xFFFFB3C6), Offset(left + w * 0.28f, top + h * 0.22f), Size(w * 0.06f, h * 0.03f))
            drawOval(Color(0xFFFF85A2), Offset(left + w * 0.68f, top + h * 0.30f), Size(w * 0.055f, h * 0.028f))
        }

        StampBackdrop.VOLCANIC_BASALT -> {
            // Warm ember sparks & dark sculpted basalt rock shelf
            listOf(0.18f to 0.24f, 0.82f to 0.20f, 0.68f to 0.36f, 0.26f to 0.44f).forEach { (ex, ey) ->
                drawCircle(Color(0xFFFFB703).copy(alpha = 0.72f), w * 0.018f, Offset(left + w * ex, top + h * ey))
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
            drawLine(Color(0xFFFF6D00).copy(alpha = 0.55f), Offset(left + w * 0.14f, top + h * 0.82f), Offset(left + w * 0.38f, top + h * 0.92f), w * 0.014f)
        }

        StampBackdrop.AUTUMN_CANOPY -> {
            // Falling crimson/gold autumn leaves + forest-floor leaf litter perch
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
            // Shimmering northern-lights curtains
            val ribbon1 = Path().apply {
                moveTo(left, top + h * 0.34f)
                cubicTo(left + w * 0.32f, top + h * 0.12f, left + w * 0.66f, top + h * 0.44f, left + w, top + h * 0.18f)
                lineTo(left + w, top + h * 0.36f)
                cubicTo(left + w * 0.66f, top + h * 0.56f, left + w * 0.32f, top + h * 0.26f, left, top + h * 0.48f)
                close()
            }
            drawPath(
                ribbon1,
                Brush.horizontalGradient(listOf(Color(0x6680FFDB), Color(0x7772EFDD), Color(0x66A78BFA)))
            )
            // Crystalline ice-shelf perch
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
    }
}

internal fun DrawScope.drawRealisticStampFrog(
    stamp: FrogStamp,
    left: Float,
    top: Float,
    w: Float,
    h: Float
) {
    val body = Color(stamp.bodyColorHex)
    val accent = Color(stamp.accentColorHex)
    val belly = Color(stamp.bellyColorHex)
    val eye = Color(stamp.eyeColorHex)
    val bodyLight = lerp(body, Color.White, 0.34f)
    val bodyDark = lerp(body, Color(0xFF0B1D14), 0.38f)
    val inkOutline = Color(0xFF12211A).copy(alpha = 0.82f)

    val cx = left + w * 0.50f
    val cy = top + h * 0.58f

    val isChubby = stamp.marking == StampMarking.GRUMPY_SAND ||
        stamp.marking == StampMarking.HORNED_BROW ||
        stamp.marking == StampMarking.BRIGHT_TOMATO ||
        stamp.marking == StampMarking.PURPLE_NOSE

    val isSlenderTree = stamp.marking == StampMarking.RED_EYED_STRIPES ||
        stamp.marking == StampMarking.GLASS_HEART ||
        stamp.marking == StampMarking.GLIDING_WEBBED ||
        stamp.marking == StampMarking.AURORA_PRISM

    val bodyW = w * when {
        isChubby -> 0.66f
        isSlenderTree -> 0.50f
        else -> 0.56f
    }
    val bodyH = h * when {
        isChubby -> 0.43f
        isSlenderTree -> 0.36f
        else -> 0.39f
    }

    // 1. Ambient contact shadow on the natural perch
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF091A12).copy(alpha = 0.42f), Color.Transparent),
            center = Offset(cx, cy + bodyH * 0.46f),
            radius = bodyW * 0.72f
        ),
        topLeft = Offset(cx - bodyW * 0.70f, cy + bodyH * 0.32f),
        size = Size(bodyW * 1.40f, bodyH * 0.30f)
    )

    // 2. Radiant mythic/golden aura behind extraordinary frogs
    if (stamp.marking == StampMarking.GOLDEN_GLOW ||
        stamp.marking == StampMarking.COSMIC_STARS ||
        stamp.marking == StampMarking.AURORA_PRISM ||
        stamp.marking == StampMarking.SOLAR_PHOENIX ||
        stamp.marking == StampMarking.JADE_DRAGON
    ) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(accent.copy(alpha = 0.55f), bodyLight.copy(alpha = 0.22f), Color.Transparent),
                center = Offset(cx, cy - bodyH * 0.05f),
                radius = bodyW * 0.92f
            ),
            radius = bodyW * 0.92f,
            center = Offset(cx, cy - bodyH * 0.05f)
        )
    }

    // 3. Folded muscular amphibian hind legs & webbed toes gripping perch
    val hindLegBase = when (stamp.marking) {
        StampMarking.STRAWBERRY_JEANS -> accent // Iconic "Blue Jeans" hind legs!
        else -> body
    }
    val hindLegDark = lerp(hindLegBase, Color(0xFF0B1D14), 0.34f)
    val hindLegLight = lerp(hindLegBase, Color.White, 0.26f)
    val footColor = when (stamp.marking) {
        StampMarking.RED_EYED_STRIPES -> Color(0xFFFF6D00)
        StampMarking.GLIDING_WEBBED -> Color(0xFFFFB703)
        StampMarking.STRAWBERRY_JEANS -> accent
        else -> lerp(hindLegBase, belly, 0.25f)
    }

    listOf(-1f, 1f).forEach { dir ->
        // Huge fanned golden webbed parachute feet for Wallace's Flying Frog
        if (stamp.marking == StampMarking.GLIDING_WEBBED) {
            val webPath = Path().apply {
                moveTo(cx + dir * bodyW * 0.42f, cy + bodyH * 0.24f)
                lineTo(cx + dir * bodyW * 0.86f, cy + bodyH * 0.06f)
                quadraticTo(cx + dir * bodyW * 0.82f, cy + bodyH * 0.26f, cx + dir * bodyW * 0.84f, cy + bodyH * 0.40f)
                quadraticTo(cx + dir * bodyW * 0.64f, cy + bodyH * 0.46f, cx + dir * bodyW * 0.40f, cy + bodyH * 0.42f)
                close()
            }
            drawPath(webPath, Brush.radialGradient(listOf(Color(0xFFFFE66D), Color(0xFFFF9F1C)), Offset(cx + dir * bodyW * 0.62f, cy + bodyH * 0.24f), bodyW * 0.40f))
            drawPath(webPath, inkOutline, style = Stroke(w * 0.011f, join = StrokeJoin.Round))
        }

        // Folded muscular thigh
        val thighPath = Path().apply {
            moveTo(cx + dir * bodyW * 0.34f, cy - bodyH * 0.06f)
            cubicTo(
                cx + dir * bodyW * 0.72f, cy - bodyH * 0.02f,
                cx + dir * bodyW * 0.76f, cy + bodyH * 0.36f,
                cx + dir * bodyW * 0.46f, cy + bodyH * 0.42f
            )
            quadraticTo(cx + dir * bodyW * 0.30f, cy + bodyH * 0.36f, cx + dir * bodyW * 0.30f, cy + bodyH * 0.14f)
            close()
        }
        drawPath(
            path = thighPath,
            brush = Brush.radialGradient(
                colors = listOf(hindLegLight, hindLegBase, hindLegDark),
                center = Offset(cx + dir * bodyW * 0.48f, cy + bodyH * 0.06f),
                radius = bodyW * 0.42f
            )
        )
        drawPath(thighPath, inkOutline, style = Stroke(w * 0.013f, join = StrokeJoin.Round))

        // Folded lower shin crease
        drawLine(
            color = hindLegDark.copy(alpha = 0.65f),
            start = Offset(cx + dir * bodyW * 0.56f, cy + bodyH * 0.20f),
            end = Offset(cx + dir * bodyW * 0.40f, cy + bodyH * 0.36f),
            strokeWidth = w * 0.014f,
            cap = StrokeCap.Round
        )

        // Splayed webbed hind toes + round climbing suction pads
        val toeBase = Offset(cx + dir * bodyW * 0.52f, cy + bodyH * 0.42f)
        listOf(0.14f to 0.05f, 0.21f to 0.00f, 0.12f to -0.05f).forEach { (tx, ty) ->
            val tip = Offset(toeBase.x + dir * bodyW * tx, toeBase.y + bodyH * ty)
            drawLine(footColor, toeBase, tip, w * 0.022f, StrokeCap.Round)
            drawCircle(footColor, w * 0.019f, tip)
            drawCircle(inkOutline.copy(alpha = 0.55f), w * 0.019f, tip, style = Stroke(w * 0.007f))
        }
    }

    // 4. Sculpted Anatomical Torso & Head Dome (Organic amphibian silhouette)
    val torsoPath = Path().apply {
        val topY = cy - bodyH * 0.54f
        val botY = cy + bodyH * 0.44f
        moveTo(cx, topY)
        // Right cheek -> sloping shoulder -> rounded flank -> grounded belly base
        cubicTo(
            cx + bodyW * 0.34f, topY,
            cx + bodyW * 0.52f, cy - bodyH * 0.24f,
            cx + bodyW * 0.50f, cy + bodyH * 0.10f
        )
        cubicTo(
            cx + bodyW * 0.48f, cy + bodyH * 0.38f,
            cx + bodyW * 0.24f, botY,
            cx, botY
        )
        cubicTo(
            cx - bodyW * 0.24f, botY,
            cx - bodyW * 0.48f, cy + bodyH * 0.38f,
            cx - bodyW * 0.50f, cy + bodyH * 0.10f
        )
        cubicTo(
            cx - bodyW * 0.52f, cy - bodyH * 0.24f,
            cx - bodyW * 0.34f, topY,
            cx, topY
        )
        close()
    }

    // 3D volumetric amphibian skin fill
    drawPath(
        path = torsoPath,
        brush = Brush.radialGradient(
            colors = listOf(bodyLight, body, bodyDark),
            center = Offset(cx - bodyW * 0.14f, cy - bodyH * 0.28f),
            radius = bodyW * 0.88f
        )
    )

    // Clipped internal anatomy, belly, markings, dorsal folds & wet amphibian skin sheen!
    clipPath(torsoPath) {
        // Soft luminous belly & throat vocal sac gradient
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(
                    belly.copy(alpha = if (stamp.marking == StampMarking.GLASS_HEART) 0.72f else 0.95f),
                    belly.copy(alpha = if (stamp.marking == StampMarking.GLASS_HEART) 0.42f else 0.78f),
                    Color.Transparent
                ),
                center = Offset(cx, cy + bodyH * 0.16f),
                radius = bodyW * 0.42f
            ),
            topLeft = Offset(cx - bodyW * 0.38f, cy - bodyH * 0.14f),
            size = Size(bodyW * 0.76f, bodyH * 0.62f)
        )

        // Subtle anatomical dorsal-lateral skin ridges
        if (!isChubby) {
            listOf(-1f, 1f).forEach { dir ->
                val ridge = Path().apply {
                    moveTo(cx + dir * bodyW * 0.24f, cy - bodyH * 0.32f)
                    quadraticTo(cx + dir * bodyW * 0.36f, cy, cx + dir * bodyW * 0.30f, cy + bodyH * 0.34f)
                }
                drawPath(ridge, bodyLight.copy(alpha = 0.42f), style = Stroke(w * 0.015f, cap = StrokeCap.Round))
            }
        }

        // Species-accurate markings & textures
        drawRealisticSpeciesMarkings(stamp, cx, cy, bodyW, bodyH, w, h, body, bodyLight, bodyDark, accent, belly)

        // Wet glossy amphibian sheen across brow and upper shoulder
        drawOval(
            brush = Brush.linearGradient(
                colors = listOf(Color.White.copy(alpha = 0.42f), Color.Transparent),
                start = Offset(cx - bodyW * 0.26f, cy - bodyH * 0.48f),
                end = Offset(cx - bodyW * 0.05f, cy - bodyH * 0.20f)
            ),
            topLeft = Offset(cx - bodyW * 0.30f, cy - bodyH * 0.46f),
            size = Size(bodyW * 0.34f, bodyH * 0.22f)
        )
    }

    drawPath(torsoPath, inkOutline, style = Stroke(w * 0.015f, join = StrokeJoin.Round))

    // 5. Realistic Tympanum (ear drums) behind eyes for Pond/Bull/Goliath/Wood/Toad species
    if (stamp.marking == StampMarking.SMOOTH ||
        stamp.marking == StampMarking.LEOPARD_SPOTS ||
        stamp.marking == StampMarking.WARTY_MOSS
    ) {
        listOf(-1f, 1f).forEach { dir ->
            val tyCenter = Offset(cx + dir * bodyW * 0.35f, cy - bodyH * 0.19f)
            drawCircle(bodyDark.copy(alpha = 0.55f), w * 0.036f, tyCenter)
            drawCircle(lerp(body, accent, 0.45f), w * 0.028f, tyCenter)
            drawCircle(bodyLight.copy(alpha = 0.50f), w * 0.028f, tyCenter, style = Stroke(w * 0.007f))
        }
    }

    // 6. Articulated Front Forelimbs & Splayed Fingers resting on the perch
    listOf(-1f, 1f).forEach { dir ->
        val shoulder = Offset(cx + dir * bodyW * 0.30f, cy + bodyH * 0.06f)
        val wrist = Offset(cx + dir * bodyW * 0.21f, cy + bodyH * 0.44f)
        val armColor = when (stamp.marking) {
            StampMarking.RED_EYED_STRIPES -> body
            else -> body
        }
        drawLine(inkOutline, shoulder, wrist, w * 0.072f, StrokeCap.Round)
        drawLine(lerp(armColor, bodyLight, 0.20f), shoulder, wrist, w * 0.050f, StrokeCap.Round)
        // Three delicate front toes gripping forward
        listOf(-0.07f to 0.05f, 0.0f to 0.08f, 0.08f to 0.04f).forEach { (fx, fy) ->
            val fTip = Offset(wrist.x + dir * bodyW * fx, wrist.y + bodyH * fy)
            drawLine(footColor, wrist, fTip, w * 0.020f, StrokeCap.Round)
            drawCircle(footColor, w * 0.016f, fTip)
        }
    }

    // 7. Prominent Amphibian Eye Turrets, Brows, Textured Irises & Species-Accurate Pupils
    val eyeOffsetX = bodyW * 0.27f
    val eyeCenterY = cy - bodyH * 0.46f
    val eyeOuterR = w * if (isSlenderTree) 0.118f else 0.106f

    // Horned Frog / Malaysian Leaf Frog pointed brow crests!
    if (stamp.marking == StampMarking.HORNED_BROW || stamp.marking == StampMarking.LEAF_CAMO_HORN) {
        val hornH = if (stamp.marking == StampMarking.LEAF_CAMO_HORN) eyeOuterR * 1.85f else eyeOuterR * 1.50f
        listOf(-1f, 1f).forEach { dir ->
            val ex = cx + dir * eyeOffsetX
            val horn = Path().apply {
                moveTo(ex - dir * eyeOuterR * 0.55f, eyeCenterY - eyeOuterR * 0.45f)
                lineTo(ex + dir * eyeOuterR * 0.28f, eyeCenterY - hornH)
                lineTo(ex + dir * eyeOuterR * 0.72f, eyeCenterY - eyeOuterR * 0.25f)
                close()
            }
            drawPath(horn, Brush.verticalGradient(listOf(bodyLight, body, bodyDark)))
            drawPath(horn, inkOutline, style = Stroke(w * 0.011f, join = StrokeJoin.Round))
        }
        if (stamp.marking == StampMarking.LEAF_CAMO_HORN) {
            // Iconic pointed leaf snout projection
            val leafTip = Path().apply {
                moveTo(cx - w * 0.055f, cy - bodyH * 0.26f)
                lineTo(cx, cy - bodyH * 0.44f)
                lineTo(cx + w * 0.055f, cy - bodyH * 0.26f)
                close()
            }
            drawPath(leafTip, bodyLight)
            drawPath(leafTip, inkOutline, style = Stroke(w * 0.010f))
        }
    }

    // Jade Dragon twin golden whisker crests
    if (stamp.marking == StampMarking.JADE_DRAGON) {
        listOf(-1f, 1f).forEach { dir ->
            val crest = Path().apply {
                moveTo(cx + dir * eyeOffsetX, eyeCenterY - eyeOuterR * 0.85f)
                quadraticTo(cx + dir * bodyW * 0.46f, eyeCenterY - eyeOuterR * 1.65f, cx + dir * bodyW * 0.55f, eyeCenterY - eyeOuterR * 0.90f)
            }
            drawPath(crest, Color(0xFFFFCA3A), style = Stroke(w * 0.022f, cap = StrokeCap.Round))
        }
    }

    // Solar Phoenix blazing flame crown tufts
    if (stamp.marking == StampMarking.SOLAR_PHOENIX) {
        val flame = Path().apply {
            moveTo(cx - bodyW * 0.20f, eyeCenterY - eyeOuterR * 0.6f)
            quadraticTo(cx - bodyW * 0.16f, eyeCenterY - eyeOuterR * 1.8f, cx, eyeCenterY - eyeOuterR * 1.15f)
            quadraticTo(cx + bodyW * 0.04f, eyeCenterY - eyeOuterR * 2.15f, cx + bodyW * 0.14f, eyeCenterY - eyeOuterR * 1.20f)
            quadraticTo(cx + bodyW * 0.24f, eyeCenterY - eyeOuterR * 1.75f, cx + bodyW * 0.22f, eyeCenterY - eyeOuterR * 0.6f)
            close()
        }
        drawPath(flame, Brush.verticalGradient(listOf(Color(0xFFFFF3B0), Color(0xFFFFCA3A), Color(0xFFF94144))))
    }

    listOf(-1f, 1f).forEach { dir ->
        val ex = cx + dir * eyeOffsetX
        val eCenter = Offset(ex, eyeCenterY)
        // Outer fleshy eye turret socket
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(bodyLight, body, bodyDark),
                center = Offset(ex - eyeOuterR * 0.25f, eyeCenterY - eyeOuterR * 0.30f),
                radius = eyeOuterR * 1.35f
            ),
            radius = eyeOuterR * 1.18f,
            center = eCenter
        )
        drawCircle(inkOutline, eyeOuterR * 1.18f, eCenter, style = Stroke(w * 0.012f))

        // Metallic layered iris
        val irisLight = lerp(eye, Color.White, 0.35f)
        val irisDark = lerp(eye, Color.Black, 0.35f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(irisLight, eye, irisDark),
                center = Offset(ex - eyeOuterR * 0.16f, eyeCenterY - eyeOuterR * 0.18f),
                radius = eyeOuterR * 0.96f
            ),
            radius = eyeOuterR * 0.86f,
            center = eCenter
        )

        // Species-accurate pupil shape!
        when (stamp.marking) {
            StampMarking.RED_EYED_STRIPES -> {
                // Iconic vertical cat-slit pupil
                drawOval(
                    color = Color(0xFF0B0E11),
                    topLeft = Offset(ex - eyeOuterR * 0.17f, eyeCenterY - eyeOuterR * 0.62f),
                    size = Size(eyeOuterR * 0.34f, eyeOuterR * 1.24f)
                )
            }
            StampMarking.MILK_BANDS -> {
                // Iconic Amazon Milk Frog plus-shaped (+) cross pupil!
                drawRoundRect(
                    color = Color(0xFF14110F),
                    topLeft = Offset(ex - eyeOuterR * 0.56f, eyeCenterY - eyeOuterR * 0.16f),
                    size = Size(eyeOuterR * 1.12f, eyeOuterR * 0.32f),
                    cornerRadius = CornerRadius(eyeOuterR * 0.12f)
                )
                drawRoundRect(
                    color = Color(0xFF14110F),
                    topLeft = Offset(ex - eyeOuterR * 0.16f, eyeCenterY - eyeOuterR * 0.56f),
                    size = Size(eyeOuterR * 0.32f, eyeOuterR * 1.12f),
                    cornerRadius = CornerRadius(eyeOuterR * 0.12f)
                )
            }
            else -> {
                // Realistic horizontal oval amphibian pupil
                drawOval(
                    color = Color(0xFF0E1412),
                    topLeft = Offset(ex - eyeOuterR * 0.54f, eyeCenterY - eyeOuterR * 0.34f),
                    size = Size(eyeOuterR * 1.08f, eyeOuterR * 0.68f)
                )
            }
        }

        // Dual wet corneal reflections (primary & secondary catchlights)
        drawCircle(Color.White.copy(alpha = 0.95f), eyeOuterR * 0.22f, Offset(ex - eyeOuterR * 0.28f, eyeCenterY - eyeOuterR * 0.28f))
        drawCircle(Color.White.copy(alpha = 0.65f), eyeOuterR * 0.10f, Offset(ex + eyeOuterR * 0.26f, eyeCenterY + eyeOuterR * 0.22f))
    }

    // 8. Sculpted Snout Nostrils & Mouth Expression
    // Tiny realistic nostrils
    drawCircle(bodyDark, w * 0.012f, Offset(cx - bodyW * 0.10f, cy - bodyH * 0.28f))
    drawCircle(bodyDark, w * 0.012f, Offset(cx + bodyW * 0.10f, cy - bodyH * 0.28f))

    if (stamp.marking == StampMarking.GRUMPY_SAND) {
        // Adorable grumpy rain-frog brow & inverted pout!
        listOf(-1f, 1f).forEach { dir ->
            drawLine(
                color = inkOutline,
                start = Offset(cx + dir * (eyeOffsetX + eyeOuterR * 0.55f), eyeCenterY - eyeOuterR * 0.72f),
                end = Offset(cx + dir * (eyeOffsetX - eyeOuterR * 0.52f), eyeCenterY - eyeOuterR * 0.20f),
                strokeWidth = w * 0.022f,
                cap = StrokeCap.Round
            )
        }
        val frown = Path().apply {
            moveTo(cx - bodyW * 0.22f, cy - bodyH * 0.06f)
            quadraticTo(cx, cy - bodyH * 0.22f, cx + bodyW * 0.22f, cy - bodyH * 0.06f)
        }
        drawPath(frown, inkOutline, style = Stroke(w * 0.018f, cap = StrokeCap.Round))
    } else {
        // Natural sculpted amphibian jaw line with subtle under-chin shadow
        val mouth = Path().apply {
            moveTo(cx - bodyW * 0.32f, cy - bodyH * 0.18f)
            quadraticTo(cx, cy - bodyH * 0.04f, cx + bodyW * 0.32f, cy - bodyH * 0.18f)
        }
        drawPath(mouth, inkOutline, style = Stroke(w * 0.015f, cap = StrokeCap.Round))
        drawLine(
            color = Color.White.copy(alpha = 0.28f),
            start = Offset(cx - bodyW * 0.20f, cy - bodyH * 0.14f),
            end = Offset(cx + bodyW * 0.20f, cy - bodyH * 0.14f),
            strokeWidth = w * 0.008f,
            cap = StrokeCap.Round
        )
    }

    // 9. Emperor Lily Frog's Gilded Lotus Crown
    if (stamp.marking == StampMarking.ROYAL_CROWN) {
        val crownBottom = eyeCenterY - eyeOuterR * 0.72f
        val crownW = bodyW * 0.46f
        val crownH = h * 0.165f
        val crown = Path().apply {
            moveTo(cx - crownW * 0.50f, crownBottom)
            lineTo(cx - crownW * 0.58f, crownBottom - crownH * 0.95f)
            lineTo(cx - crownW * 0.22f, crownBottom - crownH * 0.48f)
            lineTo(cx, crownBottom - crownH * 1.20f)
            lineTo(cx + crownW * 0.22f, crownBottom - crownH * 0.48f)
            lineTo(cx + crownW * 0.58f, crownBottom - crownH * 0.95f)
            lineTo(cx + crownW * 0.50f, crownBottom)
            close()
        }
        drawPath(crown, Brush.verticalGradient(listOf(Color(0xFFFFF3B0), Color(0xFFFFCA3A), Color(0xFFD98B1E))))
        drawPath(crown, Color(0xFF7A4500), style = Stroke(w * 0.012f, join = StrokeJoin.Round))
        drawCircle(Color(0xFFE63946), w * 0.026f, Offset(cx, crownBottom - crownH * 0.40f))
        drawCircle(Color(0xFF56CFE1), w * 0.018f, Offset(cx - crownW * 0.26f, crownBottom - crownH * 0.26f))
        drawCircle(Color(0xFF56CFE1), w * 0.018f, Offset(cx + crownW * 0.26f, crownBottom - crownH * 0.26f))
    }
}

private fun DrawScope.drawRealisticSpeciesMarkings(
    stamp: FrogStamp,
    cx: Float,
    cy: Float,
    bodyW: Float,
    bodyH: Float,
    w: Float,
    h: Float,
    body: Color,
    bodyLight: Color,
    bodyDark: Color,
    accent: Color,
    belly: Color
) {
    when (stamp.marking) {
        StampMarking.LEOPARD_SPOTS -> {
            // Natural dark spots ringed with subtle pale halos (classic Rana/Lithobates pattern)
            val spots = listOf(
                Triple(-0.26f, -0.22f, 0.056f),
                Triple(0.24f, -0.20f, 0.052f),
                Triple(-0.34f, 0.06f, 0.050f),
                Triple(0.32f, 0.08f, 0.048f),
                Triple(0.0f, -0.34f, 0.042f),
                Triple(-0.18f, 0.24f, 0.036f),
                Triple(0.18f, 0.22f, 0.036f)
            )
            spots.forEach { (sx, sy, sr) ->
                val c = Offset(cx + bodyW * sx, cy + bodyH * sy)
                drawCircle(bodyLight.copy(alpha = 0.65f), w * (sr + 0.010f), c)
                drawOval(accent, Offset(c.x - w * sr, c.y - w * sr * 0.82f), Size(w * sr * 2f, w * sr * 1.64f))
            }
        }

        StampMarking.POISON_SPOTS -> {
            val spots = listOf(
                Triple(-0.28f, -0.24f, 0.055f),
                Triple(0.26f, -0.18f, 0.048f),
                Triple(-0.36f, 0.04f, 0.046f),
                Triple(0.34f, 0.06f, 0.052f),
                Triple(-0.08f, -0.36f, 0.036f),
                Triple(0.10f, -0.30f, 0.032f),
                Triple(-0.20f, 0.20f, 0.038f),
                Triple(0.22f, 0.24f, 0.034f)
            )
            spots.forEach { (sx, sy, sr) ->
                drawCircle(accent, w * sr, Offset(cx + bodyW * sx, cy + bodyH * sy))
            }
        }

        StampMarking.RED_EYED_STRIPES -> {
            // Vivid cobalt side flanks laced with vertical cream-yellow tiger bars
            listOf(-1f, 1f).forEach { dir ->
                val flankX = if (dir < 0) cx - bodyW * 0.50f else cx + bodyW * 0.28f
                drawOval(accent, Offset(flankX, cy - bodyH * 0.08f), Size(bodyW * 0.22f, bodyH * 0.42f))
                for (bar in 0..2) {
                    val bx = flankX + bodyW * (0.05f + bar * 0.055f)
                    drawLine(
                        color = Color(0xFFFFF3B0),
                        start = Offset(bx, cy - bodyH * 0.02f),
                        end = Offset(bx, cy + bodyH * 0.24f),
                        strokeWidth = w * 0.015f,
                        cap = StrokeCap.Round
                    )
                }
            }
        }

        StampMarking.GLASS_HEART -> {
            // Translucent glass ribs + visible ruby heart inside tummy
            val hx = cx
            val hy = cy + bodyH * 0.14f
            val hr = w * 0.046f
            drawCircle(Color(0x3310B981), w * 0.14f, Offset(hx, hy))
            for (r in -1..1) {
                drawArc(
                    color = Color.White.copy(alpha = 0.50f),
                    startAngle = 200f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(hx - w * 0.13f, hy - h * 0.08f + r * h * 0.035f),
                    size = Size(w * 0.26f, h * 0.06f),
                    style = Stroke(w * 0.009f)
                )
            }
            drawCircle(Color(0xFFE63946), hr, Offset(hx - hr * 0.52f, hy - hr * 0.18f))
            drawCircle(Color(0xFFE63946), hr, Offset(hx + hr * 0.52f, hy - hr * 0.18f))
            val heartPath = Path().apply {
                moveTo(hx - hr * 1.42f, hy + hr * 0.12f)
                lineTo(hx, hy + hr * 1.80f)
                lineTo(hx + hr * 1.42f, hy + hr * 0.12f)
                close()
            }
            drawPath(heartPath, Color(0xFFE63946))
            drawCircle(Color.White.copy(alpha = 0.72f), hr * 0.28f, Offset(hx - hr * 0.58f, hy - hr * 0.30f))
        }

        StampMarking.MOSS_CAMO, StampMarking.WARTY_MOSS -> {
            // Realistic textured skin tubercles / mossy tufts with sunlit crests
            val bumps = listOf(
                -0.34f to -0.22f, 0.32f to -0.20f, -0.38f to 0.06f, 0.36f to 0.08f,
                0f to -0.36f, -0.20f to -0.30f, 0.20f to -0.28f, -0.26f to 0.22f, 0.26f to 0.20f
            )
            bumps.forEach { (bx, by) ->
                val c = Offset(cx + bodyW * bx, cy + bodyH * by)
                drawCircle(accent, w * 0.044f, c)
                drawCircle(bodyLight.copy(alpha = 0.75f), w * 0.020f, Offset(c.x - w * 0.012f, c.y - w * 0.012f))
            }
        }

        StampMarking.MILK_BANDS -> {
            // Bold chocolate-brown saddles across creamy turquoise-mint skin
            val saddle1 = Path().apply {
                moveTo(cx - bodyW * 0.48f, cy - bodyH * 0.24f)
                quadraticTo(cx, cy - bodyH * 0.06f, cx + bodyW * 0.48f, cy - bodyH * 0.24f)
                lineTo(cx + bodyW * 0.46f, cy - bodyH * 0.04f)
                quadraticTo(cx, cy + bodyH * 0.10f, cx - bodyW * 0.46f, cy - bodyH * 0.04f)
                close()
            }
            drawPath(saddle1, accent)
            drawOval(accent, Offset(cx - bodyW * 0.38f, cy + bodyH * 0.14f), Size(bodyW * 0.20f, bodyH * 0.16f))
            drawOval(accent, Offset(cx + bodyW * 0.18f, cy + bodyH * 0.14f), Size(bodyW * 0.20f, bodyH * 0.16f))
        }

        StampMarking.BUMBLEBEE_BANDS -> {
            // Dramatic jet-black poison-dart bands across electric yellow
            drawRoundRect(accent, Offset(cx - bodyW * 0.52f, cy - bodyH * 0.26f), Size(bodyW * 1.04f, bodyH * 0.16f), CornerRadius(w * 0.04f))
            drawRoundRect(accent, Offset(cx - bodyW * 0.52f, cy + bodyH * 0.06f), Size(bodyW * 1.04f, bodyH * 0.15f), CornerRadius(w * 0.04f))
            drawCircle(accent, w * 0.042f, Offset(cx, cy - bodyH * 0.36f))
        }

        StampMarking.HARLEQUIN_SPLASH -> {
            // Vivid neon-yellow & coral harlequin ribbons on obsidian skin
            drawOval(accent, Offset(cx - bodyW * 0.42f, cy - bodyH * 0.30f), Size(bodyW * 0.32f, bodyH * 0.24f))
            drawOval(accent, Offset(cx + bodyW * 0.12f, cy - bodyH * 0.26f), Size(bodyW * 0.30f, bodyH * 0.22f))
            drawOval(belly, Offset(cx - bodyW * 0.32f, cy + bodyH * 0.04f), Size(bodyW * 0.26f, bodyH * 0.24f))
            drawOval(belly, Offset(cx + bodyW * 0.10f, cy + bodyH * 0.06f), Size(bodyW * 0.24f, bodyH * 0.22f))
        }

        StampMarking.STRAWBERRY_JEANS -> {
            // Tiny dark strawberry seed speckles across crimson upper back
            listOf(-0.22f to -0.26f, 0.20f to -0.24f, -0.32f to -0.04f, 0.30f to -0.02f, 0f to -0.34f).forEach { (sx, sy) ->
                drawCircle(Color(0xFF4A0E16), w * 0.018f, Offset(cx + bodyW * sx, cy + bodyH * sy))
            }
        }

        StampMarking.LEAF_CAMO_HORN -> {
            // Dead-leaf dark midrib & diagonal camouflage stripes
            drawLine(accent, Offset(cx, cy - bodyH * 0.44f), Offset(cx, cy + bodyH * 0.36f), w * 0.020f)
            drawLine(accent, Offset(cx - bodyW * 0.38f, cy - bodyH * 0.12f), Offset(cx, cy + bodyH * 0.02f), w * 0.014f)
            drawLine(accent, Offset(cx + bodyW * 0.38f, cy - bodyH * 0.12f), Offset(cx, cy + bodyH * 0.02f), w * 0.014f)
        }

        StampMarking.GRUMPY_SAND -> {
            val grains = listOf(-0.28f to 0.12f, 0.24f to 0.14f, -0.12f to 0.24f, 0.14f to -0.14f, -0.20f to -0.12f, 0.30f to -0.06f, -0.32f to -0.08f)
            grains.forEach { (gx, gy) ->
                drawCircle(accent, w * 0.018f, Offset(cx + bodyW * gx, cy + bodyH * gy))
                drawCircle(bodyLight.copy(alpha = 0.6f), w * 0.010f, Offset(cx + bodyW * gx + w * 0.015f, cy + bodyH * gy + w * 0.010f))
            }
        }

        StampMarking.PURPLE_NOSE -> {
            // Iconic pale pointed pig-like burrowing snout
            val snout = Path().apply {
                moveTo(cx - w * 0.055f, cy - bodyH * 0.22f)
                lineTo(cx, cy - bodyH * 0.04f)
                lineTo(cx + w * 0.055f, cy - bodyH * 0.22f)
                close()
            }
            drawPath(snout, belly)
            drawPath(snout, bodyDark, style = Stroke(w * 0.008f))
        }

        StampMarking.KOI_CALICO -> {
            // Prized Kohaku/Sanke vermilion-red & sumi-black calico koi patches
            drawOval(accent, Offset(cx - bodyW * 0.40f, cy - bodyH * 0.34f), Size(bodyW * 0.38f, bodyH * 0.30f))
            drawOval(accent, Offset(cx + bodyW * 0.10f, cy - bodyH * 0.06f), Size(bodyW * 0.36f, bodyH * 0.32f))
            drawCircle(Color(0xFF1A1C24), w * 0.046f, Offset(cx + bodyW * 0.22f, cy - bodyH * 0.22f))
            drawCircle(Color(0xFF1A1C24), w * 0.036f, Offset(cx - bodyW * 0.24f, cy + bodyH * 0.16f))
        }

        StampMarking.AURORA_PRISM -> {
            // Iridescent northern-lights prism waves across translucent body
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0x5580FFDB), Color(0x66A78BFA), Color(0x5548CAE4)),
                    start = Offset(cx - bodyW * 0.4f, cy - bodyH * 0.3f),
                    end = Offset(cx + bodyW * 0.4f, cy + bodyH * 0.3f)
                ),
                topLeft = Offset(cx - bodyW * 0.48f, cy - bodyH * 0.38f),
                size = Size(bodyW * 0.96f, bodyH * 0.72f)
            )
            drawStampTinyStar(Offset(cx - bodyW * 0.22f, cy - bodyH * 0.14f), w * 0.032f, Color.White)
            drawStampTinyStar(Offset(cx + bodyW * 0.22f, cy + bodyH * 0.08f), w * 0.028f, Color(0xFF80FFDB))
        }

        StampMarking.JADE_DRAGON -> {
            // Carved imperial jade scales & golden spine accents
            for (row in 0..2) {
                for (col in -1..1) {
                    val sx = cx + col * bodyW * 0.18f + (if (row % 2 == 1) bodyW * 0.09f else 0f)
                    val sy = cy - bodyH * 0.24f + row * bodyH * 0.18f
                    drawArc(
                        color = accent.copy(alpha = 0.65f),
                        startAngle = 0f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(sx - w * 0.045f, sy - w * 0.03f),
                        size = Size(w * 0.09f, w * 0.06f),
                        style = Stroke(w * 0.011f)
                    )
                }
            }
        }

        StampMarking.SOLAR_PHOENIX -> {
            // Blazing golden feather stripes across scarlet body
            listOf(-0.24f, 0f, 0.24f).forEach { ox ->
                val stripe = Path().apply {
                    moveTo(cx + bodyW * ox, cy - bodyH * 0.30f)
                    quadraticTo(cx + bodyW * (ox * 1.3f), cy, cx + bodyW * (ox * 0.8f), cy + bodyH * 0.28f)
                }
                drawPath(stripe, accent, style = Stroke(w * 0.022f, cap = StrokeCap.Round))
            }
        }

        StampMarking.COSMIC_STARS -> {
            drawStampTinyStar(Offset(cx - bodyW * 0.24f, cy - bodyH * 0.14f), w * 0.036f, Color(0xFFFFF8DC))
            drawStampTinyStar(Offset(cx + bodyW * 0.24f, cy + bodyH * 0.08f), w * 0.032f, Color(0xFFFFE66D))
            drawStampTinyStar(Offset(cx, cy + bodyH * 0.20f), w * 0.028f, Color(0xFF64DFDF))
        }

        StampMarking.BRIGHT_TOMATO -> {
            // Plump glossy crimson blush gradients along flanks
            drawOval(accent.copy(alpha = 0.45f), Offset(cx - bodyW * 0.44f, cy - bodyH * 0.16f), Size(bodyW * 0.26f, bodyH * 0.40f))
            drawOval(accent.copy(alpha = 0.45f), Offset(cx + bodyW * 0.18f, cy - bodyH * 0.16f), Size(bodyW * 0.26f, bodyH * 0.40f))
        }

        else -> {
            // Subtle natural lateral mottling for Smooth & Golden Glow species
            drawOval(accent.copy(alpha = 0.22f), Offset(cx - bodyW * 0.40f, cy - bodyH * 0.10f), Size(bodyW * 0.22f, bodyH * 0.30f))
            drawOval(accent.copy(alpha = 0.22f), Offset(cx + bodyW * 0.18f, cy - bodyH * 0.10f), Size(bodyW * 0.22f, bodyH * 0.30f))
        }
    }
}

internal fun DrawScope.drawStampTinyStar(center: Offset, r: Float, color: Color) {
    val path = Path().apply {
        for (i in 0 until 10) {
            val angle = (-90.0 + i * 36.0) * PI / 180.0
            val rad = if (i % 2 == 0) r else r * 0.44f
            val px = center.x + (cos(angle) * rad).toFloat()
            val py = center.y + (sin(angle) * rad).toFloat()
            if (i == 0) moveTo(px, py) else lineTo(px, py)
        }
        close()
    }
    drawPath(path, color)
}
