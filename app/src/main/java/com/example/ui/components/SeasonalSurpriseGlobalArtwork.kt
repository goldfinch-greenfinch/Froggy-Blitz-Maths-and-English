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
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom animated Canvas artwork for the 12 global & UK seasonal surprise minigames.
 * Each renderer animates smoothly from closed (`openProgress = 0f`) to festive reveal (`1f`).
 */

internal fun DrawScope.drawNewYearPartyPopper(
    openProgress: Float,
    phase: Float,
    w: Float,
    h: Float,
    cx: Float,
    cy: Float
) {
    val p = openProgress.coerceIn(0f, 1.15f)
    val coneApex = Offset(cx - w * 0.24f, cy + h * 0.28f)
    val rimCenter = Offset(cx + w * 0.08f, cy - h * 0.06f)

    // Exploding confetti streamers, stars & cork pop when pulled!
    if (p > 0.08f) {
        val bp = p.coerceAtMost(1f)
        val colors = listOf(Color(0xFFFFD54F), Color(0xFFFF4081), Color(0xFF40C4FF), Color(0xFF69F0AE), Color(0xFFFFAB40))
        for (i in 0 until 7) {
            val ang = (-75.0 + i * 16.0) * PI / 180.0
            val len = w * (0.18f + 0.24f * bp)
            val ex = rimCenter.x + (cos(ang) * len).toFloat()
            val ey = rimCenter.y + (sin(ang) * len).toFloat()
            val ctrl = Offset(
                (rimCenter.x + ex) * 0.5f + sin(phase + i * 1.4f) * 6.dp.toPx(),
                (rimCenter.y + ey) * 0.5f - 10.dp.toPx()
            )
            val streamer = Path().apply {
                moveTo(rimCenter.x, rimCenter.y)
                quadraticTo(ctrl.x, ctrl.y, ex, ey)
            }
            drawPath(streamer, color = colors[i % colors.size], style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
            drawCircle(colors[(i + 2) % colors.size], 3.8.dp.toPx() * bp, Offset(ex, ey))
        }
        drawMiniStar(
            cx = cx + w * 0.24f,
            cy = cy - h * 0.28f + sin(phase) * 3.dp.toPx(),
            r = 10.dp.toPx() * bp,
            color = Color(0xFFFFD54F)
        )
    }

    // Pull string dangling from bottom apex
    val pullY = coneApex.y + h * (0.10f + 0.06f * p)
    drawLine(
        color = Color(0xFFFFD54F),
        start = coneApex,
        end = Offset(coneApex.x - w * 0.04f, pullY),
        strokeWidth = 2.6.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawCircle(Color(0xFFFFCA28), 4.5.dp.toPx(), Offset(coneApex.x - w * 0.04f, pullY))

    // Festive party popper cone tilted toward top-right
    val recoil = p.coerceAtMost(1f) * w * 0.03f
    withTransform({
        translate(left = -recoil, top = recoil)
    }) {
        val rimLeft = Offset(rimCenter.x - w * 0.16f, rimCenter.y - h * 0.16f)
        val rimRight = Offset(rimCenter.x + w * 0.16f, rimCenter.y + h * 0.16f)
        val conePath = Path().apply {
            moveTo(coneApex.x, coneApex.y)
            lineTo(rimLeft.x, rimLeft.y)
            lineTo(rimRight.x, rimRight.y)
            close()
        }
        drawPath(
            conePath,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF1A237E), Color(0xFF283593), Color(0xFF3949AB)),
                start = coneApex,
                end = rimCenter
            )
        )
        // Diagonal gold stripes across cone
        drawLine(
            color = Color(0xFFFFD54F),
            start = Offset((coneApex.x + rimLeft.x) * 0.5f, (coneApex.y + rimLeft.y) * 0.5f),
            end = Offset((coneApex.x + rimRight.x) * 0.5f, (coneApex.y + rimRight.y) * 0.5f),
            strokeWidth = 6.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawPath(conePath, color = Color(0xFFFFCA28), style = Stroke(2.2.dp.toPx(), join = StrokeJoin.Round))

        // Open cone mouth ellipse
        withTransform({
            rotate(degrees = 45f, pivot = rimCenter)
        }) {
            drawOval(
                color = if (p > 0.1f) Color(0xFFFFF59D) else Color(0xFFFFCA28),
                topLeft = Offset(rimCenter.x - w * 0.22f, rimCenter.y - h * 0.065f),
                size = Size(w * 0.44f, h * 0.13f)
            )
            drawOval(
                color = Color(0xFF1A237E),
                topLeft = Offset(rimCenter.x - w * 0.22f, rimCenter.y - h * 0.065f),
                size = Size(w * 0.44f, h * 0.13f),
                style = Stroke(2.dp.toPx())
            )
        }
        // Star decal on cone
        drawMiniStar(
            cx = cx - w * 0.06f,
            cy = cy + h * 0.12f,
            r = 7.dp.toPx(),
            color = Color(0xFFFFF59D)
        )
    }
}

internal fun DrawScope.drawChineseNewYearEnvelope(
    openProgress: Float,
    phase: Float,
    w: Float,
    h: Float,
    cx: Float,
    cy: Float
) {
    val p = openProgress.coerceIn(0f, 1.15f)
    val envW = w * 0.54f
    val envH = h * 0.64f
    val left = cx - envW * 0.5f
    val top = cy - envH * 0.44f

    // Rising lucky gold coin & lantern sparks when unsealed!
    if (p > 0.08f) {
        val bp = p.coerceAtMost(1f)
        val coinY = top + envH * 0.12f - bp * h * 0.20f + sin(phase * 1.6f) * 2.5.dp.toPx()
        drawCircle(Color(0xFFFFB300), 18.dp.toPx() * bp, Offset(cx, coinY))
        drawCircle(Color(0xFFFFE082), 14.dp.toPx() * bp, Offset(cx, coinY))
        drawRect(
            color = Color(0xFFC62828),
            topLeft = Offset(cx - 5.dp.toPx() * bp, coinY - 5.dp.toPx() * bp),
            size = Size(10.dp.toPx() * bp, 10.dp.toPx() * bp)
        )
        drawCircle(Color(0xFFB71C1C), 18.dp.toPx() * bp, Offset(cx, coinY), style = Stroke(1.8.dp.toPx()))
    }

    // Crimson red envelope body
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFE53935), Color(0xFFB71C1C)), top, top + envH),
        topLeft = Offset(left, top),
        size = Size(envW, envH),
        cornerRadius = CornerRadius(12.dp.toPx())
    )
    // Ornate golden double frame inside envelope
    drawRoundRect(
        color = Color(0xFFFFD54F),
        topLeft = Offset(left + 6.dp.toPx(), top + 6.dp.toPx()),
        size = Size(envW - 12.dp.toPx(), envH - 12.dp.toPx()),
        cornerRadius = CornerRadius(8.dp.toPx()),
        style = Stroke(1.6.dp.toPx())
    )
    drawRoundRect(
        color = Color(0xFFFFB300),
        topLeft = Offset(left, top),
        size = Size(envW, envH),
        cornerRadius = CornerRadius(12.dp.toPx()),
        style = Stroke(2.4.dp.toPx())
    )

    // Top curved flap flips upward when opened
    val flapY = top + envH * 0.34f - p.coerceAtMost(1f) * envH * 0.56f
    val flap = Path().apply {
        moveTo(left + 2f, top + 6.dp.toPx())
        quadraticTo(cx, flapY, left + envW - 2f, top + 6.dp.toPx())
        lineTo(left + envW - 2f, top + 2f)
        lineTo(left + 2f, top + 2f)
        close()
    }
    drawPath(flap, color = if (p > 0.5f) Color(0xFFD32F2F) else Color(0xFFC62828))
    drawPath(flap, color = Color(0xFFFFD54F), style = Stroke(2.dp.toPx(), join = StrokeJoin.Round))

    // Gold medallion seal (shrinks away on open)
    val sealScale = (1f - p * 1.15f).coerceIn(0f, 1f)
    if (sealScale > 0.05f) {
        val sy = top + envH * 0.30f
        drawCircle(Color(0xFFFFB300), 15.dp.toPx() * sealScale, Offset(cx, sy))
        drawCircle(Color(0xFFFFF176), 11.dp.toPx() * sealScale, Offset(cx, sy))
        drawMiniStar(cx, sy, 7.dp.toPx() * sealScale, Color(0xFFC62828))
    }

    // Bottom golden cloud waves emblem
    drawCircle(Color(0xFFFFD54F).copy(alpha = 0.85f), 5.dp.toPx(), Offset(cx - 8.dp.toPx(), top + envH * 0.78f))
    drawCircle(Color(0xFFFFD54F).copy(alpha = 0.85f), 6.5.dp.toPx(), Offset(cx, top + envH * 0.76f))
    drawCircle(Color(0xFFFFD54F).copy(alpha = 0.85f), 5.dp.toPx(), Offset(cx + 8.dp.toPx(), top + envH * 0.78f))
}

internal fun DrawScope.drawRamadanLantern(
    openProgress: Float,
    phase: Float,
    w: Float,
    h: Float,
    cx: Float,
    cy: Float
) {
    val p = openProgress.coerceIn(0f, 1.15f)
    val lampW = w * 0.44f
    val lampH = h * 0.42f
    val bodyTop = cy - lampH * 0.38f

    // Warm golden inner starlight radiating outward when lantern opens!
    val glowStrength = 0.30f + 0.65f * p.coerceAtMost(1f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFF59D).copy(alpha = glowStrength), Color(0xFFFFB300).copy(alpha = glowStrength * 0.45f), Color.Transparent),
            center = Offset(cx, bodyTop + lampH * 0.5f),
            radius = w * (0.28f + 0.24f * p.coerceAtMost(1f))
        ),
        radius = w * (0.28f + 0.24f * p.coerceAtMost(1f)),
        center = Offset(cx, bodyTop + lampH * 0.5f)
    )

    // Hanging brass ring & ornate Islamic dome cap
    val domeTop = bodyTop - h * 0.22f
    drawCircle(Color(0xFFFFCA28), 7.dp.toPx(), Offset(cx, domeTop - 5.dp.toPx()), style = Stroke(2.6.dp.toPx()))
    val dome = Path().apply {
        moveTo(cx - lampW * 0.56f, bodyTop)
        cubicTo(cx - lampW * 0.45f, domeTop + h * 0.08f, cx - lampW * 0.14f, domeTop + h * 0.02f, cx, domeTop)
        cubicTo(cx + lampW * 0.14f, domeTop + h * 0.02f, cx + lampW * 0.45f, domeTop + h * 0.08f, cx + lampW * 0.56f, bodyTop)
        close()
    }
    drawPath(dome, brush = Brush.verticalGradient(listOf(Color(0xFFFFE082), Color(0xFFD4A017)), domeTop, bodyTop))
    drawPath(dome, color = Color(0xFF7A5600), style = Stroke(2.dp.toPx(), join = StrokeJoin.Round))

    // Lantern glass chamber
    val chamber = Path().apply {
        moveTo(cx - lampW * 0.52f, bodyTop)
        lineTo(cx + lampW * 0.52f, bodyTop)
        lineTo(cx + lampW * 0.40f, bodyTop + lampH)
        lineTo(cx - lampW * 0.40f, bodyTop + lampH)
        close()
    }
    drawPath(
        chamber,
        brush = Brush.verticalGradient(
            listOf(
                if (p > 0.15f) Color(0xFFFFFDE7) else Color(0xFF3949AB),
                if (p > 0.15f) Color(0xFFFFD54F) else Color(0xFF1A237E)
            ),
            bodyTop,
            bodyTop + lampH
        )
    )
    // Stained-glass mullion bars
    drawLine(Color(0xFFFFCA28), Offset(cx - lampW * 0.18f, bodyTop), Offset(cx - lampW * 0.14f, bodyTop + lampH), 2.4.dp.toPx())
    drawLine(Color(0xFFFFCA28), Offset(cx + lampW * 0.18f, bodyTop), Offset(cx + lampW * 0.14f, bodyTop + lampH), 2.4.dp.toPx())
    drawPath(chamber, color = Color(0xFFD4A017), style = Stroke(2.6.dp.toPx(), join = StrokeJoin.Round))

    // Glowing candle flame & rising crescent moon when lit!
    val flameCenter = Offset(cx, bodyTop + lampH * 0.55f)
    val flameScale = 0.65f + 0.55f * p.coerceAtMost(1f) + 0.08f * sin(phase * 3f)
    val flame = Path().apply {
        moveTo(flameCenter.x, flameCenter.y - 14.dp.toPx() * flameScale)
        quadraticTo(flameCenter.x + 8.dp.toPx() * flameScale, flameCenter.y, flameCenter.x, flameCenter.y + 8.dp.toPx() * flameScale)
        quadraticTo(flameCenter.x - 8.dp.toPx() * flameScale, flameCenter.y, flameCenter.x, flameCenter.y - 14.dp.toPx() * flameScale)
        close()
    }
    drawPath(flame, color = Color(0xFFFFAB00))
    drawCircle(Color(0xFFFFFDE7), 4.dp.toPx() * flameScale, Offset(cx, flameCenter.y))

    // Ornate flared brass base
    val basePath = Path().apply {
        moveTo(cx - lampW * 0.42f, bodyTop + lampH)
        lineTo(cx + lampW * 0.42f, bodyTop + lampH)
        lineTo(cx + lampW * 0.56f, bodyTop + lampH + h * 0.11f)
        lineTo(cx - lampW * 0.56f, bodyTop + lampH + h * 0.11f)
        close()
    }
    drawPath(basePath, brush = Brush.verticalGradient(listOf(Color(0xFFFFD54F), Color(0xFFB8860B)), bodyTop + lampH, bodyTop + lampH + h * 0.11f))
    drawPath(basePath, color = Color(0xFF7A5600), style = Stroke(2.dp.toPx(), join = StrokeJoin.Round))

    // Rising crescent & stars above lantern when opened
    if (p > 0.12f) {
        val bp = p.coerceAtMost(1f)
        val moonCenter = Offset(cx + w * 0.26f, domeTop + h * 0.06f - bp * 6.dp.toPx())
        drawCircle(Color(0xFFFFF59D).copy(alpha = bp), 10.dp.toPx() * bp, moonCenter)
        drawCircle(Color(0xFF1A237E).copy(alpha = bp), 8.dp.toPx() * bp, Offset(moonCenter.x + 4.dp.toPx() * bp, moonCenter.y - 2.dp.toPx() * bp))
        drawSeasonalSparkle(Offset(cx - w * 0.27f, domeTop + h * 0.08f), 6.dp.toPx() * bp, Color(0xFFFFF59D).copy(alpha = bp))
    }
}

internal fun DrawScope.drawStPatricksPotOfGold(
    openProgress: Float,
    phase: Float,
    w: Float,
    h: Float,
    cx: Float,
    cy: Float
) {
    val p = openProgress.coerceIn(0f, 1.15f)
    val potW = w * 0.62f
    val potH = h * 0.42f
    val potTop = cy - potH * 0.16f

    // Rainbow arc erupting behind pot when opened!
    if (p > 0.08f) {
        val bp = p.coerceAtMost(1f)
        val rainbowColors = listOf(
            Color(0xFFFF5252), Color(0xFFFFAB40), Color(0xFFFFEE58),
            Color(0xFF69F0AE), Color(0xFF40C4FF), Color(0xFFB388FF)
        )
        rainbowColors.forEachIndexed { idx, col ->
            val r = w * (0.44f - idx * 0.032f)
            drawArc(
                color = col.copy(alpha = 0.88f * bp),
                startAngle = 180f,
                sweepAngle = 180f * bp,
                useCenter = false,
                topLeft = Offset(cx - r, potTop + h * 0.12f - r),
                size = Size(r * 2f, r * 1.85f),
                style = Stroke(width = 4.2.dp.toPx(), cap = StrokeCap.Round)
            )
        }
    }

    // Mound of shiny gold coins heaped at rim (jumps higher on open!)
    val coinLift = p.coerceAtMost(1f) * h * 0.12f
    val coinOffsets = listOf(-0.20f, -0.10f, 0f, 0.10f, 0.20f, -0.14f, 0.05f, 0.15f)
    coinOffsets.forEachIndexed { idx, ox ->
        val rowBoost = if (idx >= 5) 10.dp.toPx() else 0f
        val bounce = if (p > 0.1f) sin(phase * 2.5f + idx) * 3.dp.toPx() else 0f
        val cPos = Offset(cx + ox * potW, potTop - rowBoost - coinLift * (if (idx >= 5) 1.3f else 0.7f) + bounce)
        drawCircle(Color(0xFFFFB300), 8.5.dp.toPx(), cPos)
        drawCircle(Color(0xFFFFEB3B), 6.dp.toPx(), cPos)
        drawCircle(Color(0xFFC68400), 8.5.dp.toPx(), cPos, style = Stroke(1.4.dp.toPx()))
    }

    // Cast-iron cauldron belly
    drawOval(
        brush = Brush.verticalGradient(listOf(Color(0xFF37474F), Color(0xFF1C262B)), potTop, potTop + potH),
        topLeft = Offset(cx - potW * 0.5f, potTop),
        size = Size(potW, potH)
    )
    // Specular iron highlight
    drawOval(
        color = Color.White.copy(alpha = 0.16f),
        topLeft = Offset(cx - potW * 0.34f, potTop + potH * 0.18f),
        size = Size(potW * 0.18f, potH * 0.36f)
    )
    // Cauldron lip collar
    drawRoundRect(
        color = Color(0xFF263238),
        topLeft = Offset(cx - potW * 0.46f, potTop - h * 0.04f),
        size = Size(potW * 0.92f, h * 0.11f),
        cornerRadius = CornerRadius(10.dp.toPx())
    )
    drawRoundRect(
        color = Color(0xFF546E7A),
        topLeft = Offset(cx - potW * 0.46f, potTop - h * 0.04f),
        size = Size(potW * 0.92f, h * 0.11f),
        cornerRadius = CornerRadius(10.dp.toPx()),
        style = Stroke(2.dp.toPx())
    )
    // Emerald shamrock crest painted on front of pot
    drawShamrockLeaf(
        center = Offset(cx, potTop + potH * 0.55f),
        radius = 7.dp.toPx(),
        color = Color(0xFF2ECC71)
    )
}

internal fun DrawScope.drawHoliColourPot(
    openProgress: Float,
    phase: Float,
    w: Float,
    h: Float,
    cx: Float,
    cy: Float
) {
    val p = openProgress.coerceIn(0f, 1.15f)
    val potW = w * 0.56f
    val potH = h * 0.40f
    val potTop = cy - potH * 0.12f

    // Vibrant gulal colour powder puffs exploding upward when opened!
    val powderColors = listOf(
        Color(0xFFFF1744), Color(0xFFFFEA00), Color(0xFF00E5FF),
        Color(0xFFD500F9), Color(0xFF00E676), Color(0xFFFF6D00)
    )
    if (p > 0.06f) {
        val bp = p.coerceAtMost(1f)
        for (i in 0 until 8) {
            val ang = (-160.0 + i * 20.0) * PI / 180.0
            val dist = w * (0.14f + 0.28f * bp)
            val px = cx + (cos(ang) * dist).toFloat()
            val py = potTop + (sin(ang) * dist).toFloat() + sin(phase * 2f + i) * 3.dp.toPx()
            val col = powderColors[i % powderColors.size]
            drawCircle(col.copy(alpha = 0.85f * bp), (11f + (i % 3) * 3f).dp.toPx() * bp, Offset(px, py))
            drawCircle(col.copy(alpha = 0.35f * bp), 17.dp.toPx() * bp, Offset(px, py))
        }
    }

    // Heaped magenta & saffron colour powder mound inside rim
    drawOval(
        color = Color(0xFFFF4081),
        topLeft = Offset(cx - potW * 0.38f, potTop - h * 0.10f),
        size = Size(potW * 0.76f, h * 0.18f)
    )
    drawOval(
        color = Color(0xFFFFD600),
        topLeft = Offset(cx - potW * 0.24f, potTop - h * 0.13f),
        size = Size(potW * 0.48f, h * 0.14f)
    )

    // Painted festival brass matka pot
    drawOval(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFB74D), Color(0xFFE65100)), potTop, potTop + potH),
        topLeft = Offset(cx - potW * 0.5f, potTop),
        size = Size(potW, potH)
    )
    // Zig-zag colourful festival band around belly
    val bandY = potTop + potH * 0.52f
    val zig = Path().apply {
        moveTo(cx - potW * 0.46f, bandY)
        for (s in 1..6) {
            val sx = cx - potW * 0.46f + potW * 0.92f * (s / 6f)
            val sy = bandY + if (s % 2 == 0) 6.dp.toPx() else -6.dp.toPx()
            lineTo(sx, sy)
        }
    }
    drawPath(zig, color = Color(0xFF00E5FF), style = Stroke(3.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawRoundRect(
        color = Color(0xFFFFCA28),
        topLeft = Offset(cx - potW * 0.40f, potTop - h * 0.03f),
        size = Size(potW * 0.80f, h * 0.09f),
        cornerRadius = CornerRadius(8.dp.toPx())
    )
    drawOval(
        color = Color(0xFF8D2800),
        topLeft = Offset(cx - potW * 0.5f, potTop),
        size = Size(potW, potH),
        style = Stroke(2.2.dp.toPx())
    )
}

internal fun DrawScope.drawSummerSolsticeSundial(
    openProgress: Float,
    phase: Float,
    w: Float,
    h: Float,
    cx: Float,
    cy: Float
) {
    val p = openProgress.coerceIn(0f, 1.15f)
    val dialR = w * 0.30f

    // Radiant rotating sunbeams around medallion (grow dramatically when awakened!)
    val rayBoost = 1f + 0.45f * p.coerceAtMost(1f)
    val spinDeg = (phase * 180f / PI.toFloat()) * (0.15f + 0.35f * p.coerceAtMost(1f))
    withTransform({
        rotate(degrees = spinDeg, pivot = Offset(cx, cy))
    }) {
        for (i in 0 until 12) {
            val ang = (i * 30.0) * PI / 180.0
            val outerR = dialR * (if (i % 2 == 0) 1.48f else 1.24f) * rayBoost
            val rayPath = Path().apply {
                moveTo(cx + (cos(ang - 0.14) * dialR * 0.92f).toFloat(), cy + (sin(ang - 0.14) * dialR * 0.92f).toFloat())
                lineTo(cx + (cos(ang) * outerR).toFloat(), cy + (sin(ang) * outerR).toFloat())
                lineTo(cx + (cos(ang + 0.14) * dialR * 0.92f).toFloat(), cy + (sin(ang + 0.14) * dialR * 0.92f).toFloat())
                close()
            }
            drawPath(rayPath, color = if (i % 2 == 0) Color(0xFFFFB300) else Color(0xFFFF7043))
        }
    }

    // Carved golden solstice disc
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0xFFFFF59D), Color(0xFFFFCA28), Color(0xFFEF6C00)),
            center = Offset(cx, cy),
            radius = dialR
        ),
        radius = dialR,
        center = Offset(cx, cy)
    )
    drawCircle(Color(0xFFBF360C), dialR, Offset(cx, cy), style = Stroke(2.4.dp.toPx()))
    drawCircle(Color(0xFFFFF9C4), dialR * 0.72f, Offset(cx, cy), style = Stroke(1.8.dp.toPx()))

    // Friendly smiling midsummer sun face in center
    drawCircle(Color(0xFF6D2C00), 3.2.dp.toPx(), Offset(cx - dialR * 0.24f, cy - dialR * 0.12f))
    drawCircle(Color(0xFF6D2C00), 3.2.dp.toPx(), Offset(cx + dialR * 0.24f, cy - dialR * 0.12f))
    drawArc(
        color = Color(0xFF6D2C00),
        startAngle = 15f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(cx - dialR * 0.28f, cy - dialR * 0.08f),
        size = Size(dialR * 0.56f, dialR * 0.36f),
        style = Stroke(2.6.dp.toPx(), cap = StrokeCap.Round)
    )

    // Floating sunflower blooms when opened
    if (p > 0.12f) {
        val bp = p.coerceAtMost(1f)
        drawMiniFlower(Offset(cx - w * 0.32f, cy - h * 0.28f * bp), Color(0xFFFFEB3B), Color(0xFF795548))
        drawMiniFlower(Offset(cx + w * 0.32f, cy - h * 0.24f * bp), Color(0xFFFF9800), Color(0xFF5D4037))
    }
}

internal fun DrawScope.drawSummerCarnivalShell(
    openProgress: Float,
    phase: Float,
    w: Float,
    h: Float,
    cx: Float,
    cy: Float
) {
    val p = openProgress.coerceIn(0f, 1.15f)
    val shellW = w * 0.68f
    val shellH = h * 0.44f
    val hingeY = cy + h * 0.18f

    // Bottom shell dish
    drawOval(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFAB91), Color(0xFFFF7043)), hingeY - shellH * 0.35f, hingeY + shellH * 0.35f),
        topLeft = Offset(cx - shellW * 0.5f, hingeY - shellH * 0.30f),
        size = Size(shellW, shellH * 0.56f)
    )
    drawOval(
        color = Color(0xFFBF360C),
        topLeft = Offset(cx - shellW * 0.5f, hingeY - shellH * 0.30f),
        size = Size(shellW, shellH * 0.56f),
        style = Stroke(2.dp.toPx())
    )

    // Shimmering ocean pearl & bubbles revealed as top shell opens!
    if (p > 0.06f) {
        val bp = p.coerceAtMost(1f)
        val pearlY = hingeY - shellH * (0.14f + 0.16f * bp) + sin(phase * 2f) * 2.dp.toPx()
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color.White, Color(0xFFE0F7FA), Color(0xFF80DEEA)),
                center = Offset(cx - 4.dp.toPx(), pearlY - 4.dp.toPx()),
                radius = 16.dp.toPx() * bp
            ),
            radius = 15.dp.toPx() * bp,
            center = Offset(cx, pearlY)
        )
        drawCircle(Color(0xFF00ACC1), 15.dp.toPx() * bp, Offset(cx, pearlY), style = Stroke(1.6.dp.toPx()))
        // Rising sea bubbles
        for (i in 0 until 4) {
            val drift = ((phase / (2f * PI).toFloat()) + i * 0.25f) % 1f
            val bx = cx + (i - 1.5f) * w * 0.16f
            val by = hingeY - shellH * 0.4f - drift * h * 0.36f
            drawCircle(Color(0xFFB2EBF2).copy(alpha = (1f - drift) * bp), 4.dp.toPx(), Offset(bx, by), style = Stroke(1.8.dp.toPx()))
        }
    }

    // Scalloped coral top shell valve lifts back on hinge!
    withTransform({
        translate(top = -p.coerceAtMost(1f) * h * 0.24f)
        scale(scaleX = 1f, scaleY = 1f - 0.32f * p.coerceAtMost(1f), pivot = Offset(cx, hingeY))
    }) {
        val fan = Path().apply {
            moveTo(cx - shellW * 0.18f, hingeY + h * 0.04f)
            quadraticTo(cx - shellW * 0.54f, hingeY - shellH * 0.18f, cx - shellW * 0.46f, hingeY - shellH * 0.62f)
            quadraticTo(cx - shellW * 0.22f, hingeY - shellH * 1.04f, cx, hingeY - shellH * 0.96f)
            quadraticTo(cx + shellW * 0.22f, hingeY - shellH * 1.04f, cx + shellW * 0.46f, hingeY - shellH * 0.62f)
            quadraticTo(cx + shellW * 0.54f, hingeY - shellH * 0.18f, cx + shellW * 0.18f, hingeY + h * 0.04f)
            close()
        }
        drawPath(
            fan,
            brush = Brush.verticalGradient(listOf(Color(0xFFFFCCBC), Color(0xFFFF8A65), Color(0xFFE64A19)), hingeY - shellH, hingeY)
        )
        // Fluted scallop ribs
        for (rib in -2..2) {
            drawLine(
                color = Color(0xFFD84315).copy(alpha = 0.55f),
                start = Offset(cx, hingeY),
                end = Offset(cx + rib * shellW * 0.18f, hingeY - shellH * (0.90f - kotlin.math.abs(rib) * 0.09f)),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
        drawPath(fan, color = Color(0xFFBF360C), style = Stroke(2.2.dp.toPx(), join = StrokeJoin.Round))
    }
}

internal fun DrawScope.drawMidAutumnMooncakeTin(
    openProgress: Float,
    phase: Float,
    w: Float,
    h: Float,
    cx: Float,
    cy: Float
) {
    val p = openProgress.coerceIn(0f, 1.15f)
    val tinW = w * 0.64f
    val tinH = h * 0.30f
    val tinTop = cy + h * 0.04f

    // Glowing harvest mooncake rising when lid lifts!
    if (p > 0.08f) {
        val bp = p.coerceAtMost(1f)
        val cakeY = tinTop - h * 0.12f * bp + sin(phase * 1.5f) * 2.dp.toPx()
        val cakeR = w * 0.18f * bp
        // Scalloped mooncake edge
        for (i in 0 until 10) {
            val a = (i * 36.0) * PI / 180.0
            drawCircle(
                Color(0xFFD9822B),
                cakeR * 0.34f,
                Offset(cx + (cos(a) * cakeR * 0.85f).toFloat(), cakeY + (sin(a) * cakeR * 0.85f).toFloat())
            )
        }
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xFFFFE082), Color(0xFFD9822B)), Offset(cx, cakeY), cakeR),
            radius = cakeR,
            center = Offset(cx, cakeY)
        )
        drawCircle(Color(0xFF8D4E00), cakeR * 0.68f, Offset(cx, cakeY), style = Stroke(1.6.dp.toPx()))
        drawMiniStar(cx, cakeY, cakeR * 0.38f, Color(0xFFFFF8E1))
    }

    // Round jade & gold tin base
    drawRoundRect(
        brush = Brush.horizontalGradient(listOf(Color(0xFF1A237E), Color(0xFF283593), Color(0xFF1A237E)), cx - tinW * 0.5f, cx + tinW * 0.5f),
        topLeft = Offset(cx - tinW * 0.5f, tinTop),
        size = Size(tinW, tinH),
        cornerRadius = CornerRadius(14.dp.toPx())
    )
    drawLine(Color(0xFFFFD54F), Offset(cx - tinW * 0.48f, tinTop + tinH * 0.5f), Offset(cx + tinW * 0.48f, tinTop + tinH * 0.5f), 3.dp.toPx())
    drawRoundRect(
        color = Color(0xFFFFCA28),
        topLeft = Offset(cx - tinW * 0.5f, tinTop),
        size = Size(tinW, tinH),
        cornerRadius = CornerRadius(14.dp.toPx()),
        style = Stroke(2.2.dp.toPx())
    )

    // Domed embossed gold-moon lid lifts & tilts left
    withTransform({
        translate(left = -p * w * 0.08f, top = -p * h * 0.24f)
        rotate(degrees = -p * 20f, pivot = Offset(cx - tinW * 0.35f, tinTop))
    }) {
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF3949AB), Color(0xFF1A237E)), tinTop - h * 0.14f, tinTop + h * 0.04f),
            topLeft = Offset(cx - tinW * 0.53f, tinTop - h * 0.12f),
            size = Size(tinW * 1.06f, h * 0.16f),
            cornerRadius = CornerRadius(12.dp.toPx())
        )
        drawRoundRect(
            color = Color(0xFFFFD54F),
            topLeft = Offset(cx - tinW * 0.53f, tinTop - h * 0.12f),
            size = Size(tinW * 1.06f, h * 0.16f),
            cornerRadius = CornerRadius(12.dp.toPx()),
            style = Stroke(2.2.dp.toPx())
        )
        // Golden full-moon knob on lid
        drawCircle(Color(0xFFFFE082), 8.dp.toPx(), Offset(cx, tinTop - h * 0.14f))
        drawCircle(Color(0xFFFFB300), 8.dp.toPx(), Offset(cx, tinTop - h * 0.14f), style = Stroke(1.8.dp.toPx()))
    }
}

internal fun DrawScope.drawBonfireCrackleRocket(
    openProgress: Float,
    phase: Float,
    w: Float,
    h: Float,
    cx: Float,
    cy: Float
) {
    val p = openProgress.coerceIn(0f, 1.15f)

    // Dazzling firework chrysanthemum burst in sky when launched!
    if (p > 0.08f) {
        val bp = p.coerceAtMost(1f)
        val burstCenter = Offset(cx, cy - h * 0.20f)
        val burstCols = listOf(Color(0xFFFFD54F), Color(0xFFFF5252), Color(0xFF40C4FF), Color(0xFFFF9100), Color(0xFFE040FB))
        for (i in 0 until 12) {
            val a = (i * 30.0 + phase * 10.0) * PI / 180.0
            val r = w * (0.16f + 0.24f * bp)
            val end = Offset(burstCenter.x + (cos(a) * r).toFloat(), burstCenter.y + (sin(a) * r).toFloat())
            drawLine(
                color = burstCols[i % burstCols.size].copy(alpha = 0.90f * bp),
                start = burstCenter,
                end = end,
                strokeWidth = 2.8.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawCircle(burstCols[(i + 1) % burstCols.size].copy(alpha = bp), 3.6.dp.toPx() * bp, end)
        }
    }

    // Rocket rises upward with sparkling exhaust trail!
    val launchLift = p.coerceAtMost(1f) * h * 0.18f
    withTransform({
        translate(top = -launchLift)
        rotate(degrees = 14f, pivot = Offset(cx, cy))
    }) {
        // Wooden guide stick
        drawLine(
            color = Color(0xFFD7CCC8),
            start = Offset(cx, cy + h * 0.12f),
            end = Offset(cx, cy + h * 0.40f),
            strokeWidth = 3.5.dp.toPx(),
            cap = StrokeCap.Round
        )
        // Sparkling flame tail
        val flameH = h * (0.12f + 0.14f * p.coerceAtMost(1f)) + sin(phase * 4f) * 3.dp.toPx()
        val exhaust = Path().apply {
            moveTo(cx - w * 0.07f, cy + h * 0.12f)
            lineTo(cx, cy + h * 0.12f + flameH)
            lineTo(cx + w * 0.07f, cy + h * 0.12f)
            close()
        }
        drawPath(exhaust, color = Color(0xFFFFAB00))

        // Striped firework barrel
        val bodyW = w * 0.22f
        val bodyH = h * 0.36f
        val bodyTop = cy - bodyH * 0.65f
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(Color(0xFFD32F2F), Color(0xFFFF5252), Color(0xFFB71C1C)), cx - bodyW * 0.5f, cx + bodyW * 0.5f),
            topLeft = Offset(cx - bodyW * 0.5f, bodyTop),
            size = Size(bodyW, bodyH),
            cornerRadius = CornerRadius(6.dp.toPx())
        )
        drawLine(Color(0xFFFFD54F), Offset(cx - bodyW * 0.45f, bodyTop + bodyH * 0.30f), Offset(cx + bodyW * 0.45f, bodyTop + bodyH * 0.48f), 5.dp.toPx())
        drawLine(Color(0xFF40C4FF), Offset(cx - bodyW * 0.45f, bodyTop + bodyH * 0.62f), Offset(cx + bodyW * 0.45f, bodyTop + bodyH * 0.80f), 5.dp.toPx())
        drawRoundRect(
            color = Color(0xFFFFCA28),
            topLeft = Offset(cx - bodyW * 0.5f, bodyTop),
            size = Size(bodyW, bodyH),
            cornerRadius = CornerRadius(6.dp.toPx()),
            style = Stroke(2.dp.toPx())
        )
        // Pointed golden nose cone
        val cone = Path().apply {
            moveTo(cx - bodyW * 0.66f, bodyTop + 2.dp.toPx())
            lineTo(cx, bodyTop - h * 0.20f)
            lineTo(cx + bodyW * 0.66f, bodyTop + 2.dp.toPx())
            close()
        }
        drawPath(cone, brush = Brush.verticalGradient(listOf(Color(0xFFFFF176), Color(0xFFFFA000)), bodyTop - h * 0.20f, bodyTop))
        drawPath(cone, color = Color(0xFFBF360C), style = Stroke(2.dp.toPx(), join = StrokeJoin.Round))
    }
}

internal fun DrawScope.drawDiwaliDiyaLamp(
    openProgress: Float,
    phase: Float,
    w: Float,
    h: Float,
    cx: Float,
    cy: Float
) {
    val p = openProgress.coerceIn(0f, 1.15f)
    val bowlW = w * 0.68f
    val bowlH = h * 0.28f
    val bowlTop = cy + h * 0.05f

    // Warm radiant diya glow expanding on light-up!
    val glowR = w * (0.24f + 0.30f * p.coerceAtMost(1f))
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0xFFFFF59D).copy(alpha = 0.45f + 0.48f * p.coerceAtMost(1f)), Color(0xFFFF6D00).copy(alpha = 0.32f), Color.Transparent),
            center = Offset(cx, bowlTop - h * 0.14f),
            radius = glowR
        ),
        radius = glowR,
        center = Offset(cx, bowlTop - h * 0.14f)
    )

    // Tall golden flame blossoming brightly when lit!
    val flameScale = 0.55f + 0.72f * p.coerceAtMost(1f) + 0.08f * sin(phase * 3f)
    val flameBaseY = bowlTop + h * 0.02f
    val outerFlame = Path().apply {
        moveTo(cx, flameBaseY - h * 0.34f * flameScale)
        cubicTo(cx + w * 0.18f * flameScale, flameBaseY - h * 0.14f * flameScale, cx + w * 0.12f * flameScale, flameBaseY, cx, flameBaseY)
        cubicTo(cx - w * 0.12f * flameScale, flameBaseY, cx - w * 0.18f * flameScale, flameBaseY - h * 0.14f * flameScale, cx, flameBaseY - h * 0.34f * flameScale)
        close()
    }
    drawPath(outerFlame, brush = Brush.verticalGradient(listOf(Color(0xFFFFEA00), Color(0xFFFF6D00)), flameBaseY - h * 0.34f * flameScale, flameBaseY))
    val innerFlame = Path().apply {
        moveTo(cx, flameBaseY - h * 0.20f * flameScale)
        quadraticTo(cx + w * 0.07f * flameScale, flameBaseY - h * 0.05f * flameScale, cx, flameBaseY)
        quadraticTo(cx - w * 0.07f * flameScale, flameBaseY - h * 0.05f * flameScale, cx, flameBaseY - h * 0.20f * flameScale)
        close()
    }
    drawPath(innerFlame, color = Color(0xFFFFFDE7))

    // Painted terracotta clay diya bowl with lotus rim & golden dots
    val bowl = Path().apply {
        moveTo(cx - bowlW * 0.50f, bowlTop)
        quadraticTo(cx, bowlTop + bowlH * 0.24f, cx + bowlW * 0.50f, bowlTop)
        cubicTo(cx + bowlW * 0.42f, bowlTop + bowlH * 1.05f, cx + bowlW * 0.18f, bowlTop + bowlH * 1.15f, cx, bowlTop + bowlH * 1.15f)
        cubicTo(cx - bowlW * 0.18f, bowlTop + bowlH * 1.15f, cx - bowlW * 0.42f, bowlTop + bowlH * 1.05f, cx - bowlW * 0.50f, bowlTop)
        close()
    }
    drawPath(
        bowl,
        brush = Brush.verticalGradient(listOf(Color(0xFFE64A19), Color(0xFFB71C1C)), bowlTop, bowlTop + bowlH * 1.15f)
    )
    // Decorative rangoli golden scallops on diya body
    for (d in -2..2) {
        drawCircle(
            color = if (d % 2 == 0) Color(0xFFFFD54F) else Color(0xFFFF80AB),
            radius = 4.2.dp.toPx(),
            center = Offset(cx + d * bowlW * 0.14f, bowlTop + bowlH * 0.58f)
        )
    }
    drawPath(bowl, color = Color(0xFFFFCA28), style = Stroke(2.2.dp.toPx(), join = StrokeJoin.Round))

    // Marigold blossoms flanking diya when lit!
    if (p > 0.12f) {
        drawMiniFlower(Offset(cx - w * 0.34f, bowlTop + h * 0.08f), Color(0xFFFFAB00), Color(0xFFFF6D00))
        drawMiniFlower(Offset(cx + w * 0.34f, bowlTop + h * 0.08f), Color(0xFFFF4081), Color(0xFFFFD600))
    }
}

internal fun DrawScope.drawThanksgivingCornucopia(
    openProgress: Float,
    phase: Float,
    w: Float,
    h: Float,
    cx: Float,
    cy: Float
) {
    val p = openProgress.coerceIn(0f, 1.15f)

    // Autumn maple leaves fluttering out on open!
    if (p > 0.10f) {
        val bp = p.coerceAtMost(1f)
        val leafColors = listOf(Color(0xFFE65100), Color(0xFFC62828), Color(0xFFFFB300), Color(0xFFD84315))
        for (i in 0 until 5) {
            val ang = (-160.0 + i * 28.0) * PI / 180.0
            val dist = w * (0.18f + 0.24f * bp)
            val lx = cx - w * 0.08f + (cos(ang) * dist).toFloat()
            val ly = cy - h * 0.04f + (sin(ang) * dist).toFloat() + sin(phase * 2f + i) * 3.dp.toPx()
            drawOval(
                color = leafColors[i % leafColors.size].copy(alpha = 0.90f * bp),
                topLeft = Offset(lx - 6.dp.toPx(), ly - 4.dp.toPx()),
                size = Size(12.dp.toPx(), 8.dp.toPx())
            )
        }
    }

    // Woven golden horn of plenty curving from right tail to open left mouth
    val horn = Path().apply {
        moveTo(cx - w * 0.12f, cy - h * 0.20f)
        cubicTo(cx + w * 0.16f, cy - h * 0.24f, cx + w * 0.34f, cy - h * 0.04f, cx + w * 0.38f, cy + h * 0.04f)
        cubicTo(cx + w * 0.32f, cy + h * 0.24f, cx + w * 0.06f, cy + h * 0.28f, cx - w * 0.14f, cy + h * 0.26f)
        close()
    }
    drawPath(
        horn,
        brush = Brush.verticalGradient(listOf(Color(0xFFDCA156), Color(0xFFA05E22), Color(0xFF6D3B10)), cy - h * 0.24f, cy + h * 0.28f)
    )
    // Woven wicker ribs
    for (r in 0..3) {
        val rx = cx - w * 0.02f + r * w * 0.10f
        drawArc(
            color = Color(0xFF5D2F0A).copy(alpha = 0.65f),
            startAngle = -65f,
            sweepAngle = 130f,
            useCenter = false,
            topLeft = Offset(rx - w * 0.08f, cy - h * (0.18f - r * 0.03f)),
            size = Size(w * 0.16f, h * (0.42f - r * 0.06f)),
            style = Stroke(2.2.dp.toPx(), cap = StrokeCap.Round)
        )
    }
    drawPath(horn, color = Color(0xFF5D2F0A), style = Stroke(2.2.dp.toPx(), join = StrokeJoin.Round))

    // Open woven mouth rim
    drawOval(
        color = Color(0xFF4E260A),
        topLeft = Offset(cx - w * 0.28f, cy - h * 0.20f),
        size = Size(w * 0.30f, h * 0.46f)
    )
    drawOval(
        color = Color(0xFFDCA156),
        topLeft = Offset(cx - w * 0.28f, cy - h * 0.20f),
        size = Size(w * 0.30f, h * 0.46f),
        style = Stroke(4.5.dp.toPx())
    )

    // Harvest produce spilling out (mini pumpkin, rosy apple, golden wheat & berries)
    val spill = p.coerceAtMost(1f) * w * 0.08f
    // Mini harvest pumpkin
    drawOval(
        color = Color(0xFFFF7043),
        topLeft = Offset(cx - w * 0.32f - spill, cy + h * 0.02f),
        size = Size(w * 0.24f, h * 0.22f)
    )
    drawOval(
        color = Color(0xFFBF360C),
        topLeft = Offset(cx - w * 0.32f - spill, cy + h * 0.02f),
        size = Size(w * 0.24f, h * 0.22f),
        style = Stroke(1.8.dp.toPx())
    )
    // Rosy autumn apple
    drawCircle(Color(0xFFD32F2F), 10.dp.toPx(), Offset(cx - w * 0.16f - spill * 0.6f, cy - h * 0.06f))
    drawCircle(Color(0xFFFFEB3B), 7.dp.toPx(), Offset(cx - w * 0.28f - spill * 0.8f, cy - h * 0.03f))
    // Purple harvest grapes
    drawCircle(Color(0xFF7B1FA2), 5.dp.toPx(), Offset(cx - w * 0.08f - spill * 0.4f, cy + h * 0.14f))
    drawCircle(Color(0xFF9C27B0), 5.dp.toPx(), Offset(cx - w * 0.13f - spill * 0.4f, cy + h * 0.19f))
}

internal fun DrawScope.drawWinterSolsticeSnowGlobe(
    openProgress: Float,
    phase: Float,
    w: Float,
    h: Float,
    cx: Float,
    cy: Float
) {
    val p = openProgress.coerceIn(0f, 1.15f)
    val globeR = w * 0.33f
    val globeCenter = Offset(cx, cy - h * 0.06f)

    // Shimmering aurora ribbons fanning out above globe when shaken!
    if (p > 0.08f) {
        val bp = p.coerceAtMost(1f)
        val auroraPath = Path().apply {
            moveTo(cx - w * 0.42f, globeCenter.y - globeR * 0.55f)
            quadraticTo(cx - w * 0.12f, globeCenter.y - globeR * (1.28f + 0.12f * sin(phase)), cx + w * 0.12f, globeCenter.y - globeR * 1.05f)
            quadraticTo(cx + w * 0.30f, globeCenter.y - globeR * (1.30f - 0.12f * sin(phase)), cx + w * 0.44f, globeCenter.y - globeR * 0.65f)
        }
        drawPath(
            auroraPath,
            brush = Brush.horizontalGradient(
                listOf(Color(0xFF00E5A0).copy(alpha = 0.85f * bp), Color(0xFF40C4FF).copy(alpha = 0.85f * bp), Color(0xFFB388FF).copy(alpha = 0.85f * bp))
            ),
            style = Stroke(width = 7.dp.toPx() * bp, cap = StrokeCap.Round)
        )
    }

    // Crystal glass sphere interior (starry twilight sky + aurora glow)
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0xFF1D4E89), Color(0xFF0D2847), Color(0xFF07172E)),
            center = globeCenter,
            radius = globeR
        ),
        radius = globeR,
        center = globeCenter
    )
    // Aurora ribbon inside the globe
    drawArc(
        color = Color(0xFF00E5A0).copy(alpha = 0.45f + 0.40f * p.coerceAtMost(1f)),
        startAngle = 205f,
        sweepAngle = 130f,
        useCenter = false,
        topLeft = Offset(globeCenter.x - globeR * 0.72f, globeCenter.y - globeR * 0.72f),
        size = Size(globeR * 1.44f, globeR * 0.90f),
        style = Stroke(5.dp.toPx(), cap = StrokeCap.Round)
    )
    // Snowy frosted pine tree inside globe
    val treeBaseY = globeCenter.y + globeR * 0.62f
    val pine = Path().apply {
        moveTo(cx, globeCenter.y - globeR * 0.35f)
        lineTo(cx - globeR * 0.42f, treeBaseY)
        lineTo(cx + globeR * 0.42f, treeBaseY)
        close()
    }
    drawPath(pine, color = Color(0xFF1B5E20))
    // Snow cap on pine
    val snowCap = Path().apply {
        moveTo(cx, globeCenter.y - globeR * 0.35f)
        lineTo(cx - globeR * 0.20f, globeCenter.y + globeR * 0.08f)
        lineTo(cx + globeR * 0.20f, globeCenter.y + globeR * 0.08f)
        close()
    }
    drawPath(snowCap, color = Color(0xFFE0F7FA))
    // Snow drift floor inside globe
    drawOval(
        color = Color(0xFFE0F7FA),
        topLeft = Offset(cx - globeR * 0.78f, treeBaseY - globeR * 0.14f),
        size = Size(globeR * 1.56f, globeR * 0.42f)
    )
    // Swirling snowflakes (extra lively when shaken!)
    val snowCount = if (p > 0.1f) 10 else 5
    for (s in 0 until snowCount) {
        val ang = phase * (1f + 0.8f * p) + s * 1.1f
        val rFrac = 0.25f + (s % 4) * 0.17f
        val sx = globeCenter.x + cos(ang) * globeR * rFrac
        val sy = globeCenter.y - globeR * 0.12f + sin(ang * 1.3f) * globeR * (rFrac * 0.8f)
        drawCircle(Color.White.copy(alpha = 0.90f), 2.2.dp.toPx(), Offset(sx, sy))
    }

    // Glass dome specular highlight & frosty rim
    drawArc(
        color = Color.White.copy(alpha = 0.55f),
        startAngle = 210f,
        sweepAngle = 55f,
        useCenter = false,
        topLeft = Offset(globeCenter.x - globeR * 0.84f, globeCenter.y - globeR * 0.84f),
        size = Size(globeR * 1.68f, globeR * 1.68f),
        style = Stroke(3.5.dp.toPx(), cap = StrokeCap.Round)
    )
    drawCircle(Color(0xFF80DEEA), globeR, globeCenter, style = Stroke(2.4.dp.toPx()))

    // Carved midnight & silver snow-globe pedestal base
    val baseTop = globeCenter.y + globeR * 0.72f
    val baseW = globeR * 1.56f
    val baseH = h * 0.16f
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF283593), Color(0xFF1A237E)), baseTop, baseTop + baseH),
        topLeft = Offset(cx - baseW * 0.5f, baseTop),
        size = Size(baseW, baseH),
        cornerRadius = CornerRadius(8.dp.toPx())
    )
    drawRoundRect(
        color = Color(0xFF80DEEA),
        topLeft = Offset(cx - baseW * 0.5f, baseTop),
        size = Size(baseW, baseH),
        cornerRadius = CornerRadius(8.dp.toPx()),
        style = Stroke(2.dp.toPx())
    )
    drawMiniStar(cx, baseTop + baseH * 0.5f, 5.5.dp.toPx(), Color(0xFFFFF59D))
}
