package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.gamification.SeasonalEvent
import com.example.ui.theme.FrogGold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom illustrated Canvas artwork for all 5 UK seasonal pond encounters:
 * - CHRISTMAS: British Christmas Cracker (snaps apart with BANG starburst & snowflakes)
 * - EASTER: Painted Easter Surprise Egg (cracks zig-zag open with pastel confetti)
 * - VALENTINES: Wax-Sealed Love Letter Envelope (unseals heart & unfolds rising note)
 * - HEART_AVERSARY: Twin-Heart Keepsake Box (lid pops open with sunlit twin hearts)
 * - HALLOWEEN: Glowing Trick-or-Treat Pumpkin (lid lifts with amber glow & tiny bats)
 */
@Composable
fun SeasonalSurpriseArtwork(
    season: SeasonalEvent,
    openProgress: Float = 0f,
    shimmerPhase: Float = 0f,
    modifier: Modifier = Modifier,
    size: Dp = 156.dp,
    openProgressProvider: (() -> Float)? = null,
    shimmerPhaseProvider: (() -> Float)? = null
) {
    Canvas(modifier = modifier.size(size)) {
        val p = (openProgressProvider?.invoke() ?: openProgress).coerceIn(0f, 1.25f)
        val phase = shimmerPhaseProvider?.invoke() ?: shimmerPhase
        val w = this.size.width
        val h = this.size.height
        val cx = w * 0.5f
        val cy = h * 0.54f

        // Ambient seasonal aura + celebratory burst rays when opened
        drawSeasonalBackdropAura(season = season, openProgress = p, phase = phase)

        // Soft ground shadow
        drawOval(
            color = Color.Black.copy(alpha = 0.18f),
            topLeft = Offset(w * 0.16f, h * 0.82f),
            size = Size(w * 0.68f, h * 0.12f)
        )

        when (season) {
            SeasonalEvent.NEW_YEAR -> drawNewYearPartyPopper(p, phase, w, h, cx, cy)
            SeasonalEvent.CHINESE_NEW_YEAR -> drawChineseNewYearEnvelope(p, phase, w, h, cx, cy)
            SeasonalEvent.VALENTINES -> drawValentinesLoveLetter(p, phase, w, h, cx, cy)
            SeasonalEvent.RAMADAN -> drawRamadanLantern(p, phase, w, h, cx, cy)
            SeasonalEvent.ST_PATRICKS -> drawStPatricksPotOfGold(p, phase, w, h, cx, cy)
            SeasonalEvent.HOLI -> drawHoliColourPot(p, phase, w, h, cx, cy)
            SeasonalEvent.EASTER -> drawEasterSurpriseEgg(p, phase, w, h, cx, cy)
            SeasonalEvent.SUMMER_SOLSTICE -> drawSummerSolsticeSundial(p, phase, w, h, cx, cy)
            SeasonalEvent.HEART_AVERSARY -> drawHeartAversaryKeepsakeBox(p, phase, w, h, cx, cy)
            SeasonalEvent.SUMMER_CARNIVAL -> drawSummerCarnivalShell(p, phase, w, h, cx, cy)
            SeasonalEvent.MID_AUTUMN -> drawMidAutumnMooncakeTin(p, phase, w, h, cx, cy)
            SeasonalEvent.HALLOWEEN -> drawHalloweenPumpkin(p, phase, w, h, cx, cy)
            SeasonalEvent.BONFIRE_NIGHT -> drawBonfireCrackleRocket(p, phase, w, h, cx, cy)
            SeasonalEvent.DIWALI -> drawDiwaliDiyaLamp(p, phase, w, h, cx, cy)
            SeasonalEvent.THANKSGIVING -> drawThanksgivingCornucopia(p, phase, w, h, cx, cy)
            SeasonalEvent.WINTER_SOLSTICE -> drawWinterSolsticeSnowGlobe(p, phase, w, h, cx, cy)
            SeasonalEvent.CHRISTMAS, SeasonalEvent.NONE -> drawChristmasCracker(p, phase, w, h, cx, cy)
        }
    }
}

private fun DrawScope.drawSeasonalBackdropAura(
    season: SeasonalEvent,
    openProgress: Float,
    phase: Float
) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.50f
    val glowColor = when (season) {
        SeasonalEvent.NEW_YEAR -> Color(0xFFFFD54F)
        SeasonalEvent.CHINESE_NEW_YEAR -> Color(0xFFFF8A65)
        SeasonalEvent.VALENTINES -> Color(0xFFFF80AB)
        SeasonalEvent.RAMADAN -> Color(0xFFFFE082)
        SeasonalEvent.ST_PATRICKS -> Color(0xFF69F0AE)
        SeasonalEvent.HOLI -> Color(0xFFFF80AB)
        SeasonalEvent.EASTER -> Color(0xFFD1B3FF)
        SeasonalEvent.SUMMER_SOLSTICE -> Color(0xFFFFD54F)
        SeasonalEvent.HEART_AVERSARY -> Color(0xFFFFD166)
        SeasonalEvent.SUMMER_CARNIVAL -> Color(0xFF4DD0E1)
        SeasonalEvent.MID_AUTUMN -> Color(0xFFFFCA28)
        SeasonalEvent.HALLOWEEN -> Color(0xFFFF9F1C)
        SeasonalEvent.BONFIRE_NIGHT -> Color(0xFFFF7043)
        SeasonalEvent.DIWALI -> Color(0xFFFFB74D)
        SeasonalEvent.THANKSGIVING -> Color(0xFFFFAB40)
        SeasonalEvent.WINTER_SOLSTICE -> Color(0xFF40E0D0)
        SeasonalEvent.CHRISTMAS, SeasonalEvent.NONE -> Color(0xFFFFD54F)
    }
    val secondaryColor = Color(season.secondaryHex)

    // Idle gentle halo
    val idlePulse = 0.55f + 0.30f * sin(phase)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(glowColor.copy(alpha = 0.36f * idlePulse), Color.Transparent),
            center = Offset(cx, cy),
            radius = w * 0.48f
        ),
        radius = w * 0.48f,
        center = Offset(cx, cy)
    )

    // Celebratory sunburst rays & orbiting sparkles on open
    val burst = openProgress.coerceIn(0f, 1f)
    if (burst > 0.05f) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glowColor.copy(alpha = 0.72f * burst), Color.Transparent),
                center = Offset(cx, cy * 0.94f),
                radius = w * 0.54f * burst
            ),
            radius = w * 0.54f * burst,
            center = Offset(cx, cy * 0.94f)
        )
        val drift = sin(phase) * 7.0
        for (i in 0 until 10) {
            val angle = (i * 36.0 + drift) * PI / 180.0
            drawLine(
                color = (if (i % 2 == 0) FrogGold else glowColor).copy(alpha = 0.65f * burst),
                start = Offset(cx, cy * 0.92f),
                end = Offset(
                    cx + (cos(angle) * w * 0.48f * burst).toFloat(),
                    cy * 0.92f + (sin(angle) * h * 0.44f * burst).toFloat()
                ),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
        for (s in 0 until 6) {
            val frac = ((phase / (2f * PI).toFloat()) + s / 6f) % 1f
            val sx = cx + sin(s * 2.1f + phase) * w * 0.34f
            val sy = h * (0.56f - frac * 0.48f)
            val alpha = (1f - frac) * burst
            drawSeasonalSparkle(
                center = Offset(sx, sy),
                radius = (4.8f * (1f - frac * 0.3f)).dp.toPx(),
                color = (if (s % 2 == 0) Color(0xFFFFF9C4) else secondaryColor).copy(alpha = alpha)
            )
        }
    } else {
        // Gentle idle glints around closed surprise
        for (s in 0 until 3) {
            val ang = phase + s * (2f * PI / 3f).toFloat()
            val sx = cx + cos(ang) * w * 0.38f
            val sy = cy + sin(ang) * h * 0.28f
            val alpha = 0.40f + 0.55f * ((sin(phase * 2f + s * 1.4f) + 1f) * 0.5f)
            drawSeasonalSparkle(
                center = Offset(sx, sy),
                radius = 4.dp.toPx(),
                color = Color(0xFFFFF8CC).copy(alpha = alpha)
            )
        }
    }
}

private fun DrawScope.drawChristmasCracker(
    openProgress: Float,
    phase: Float,
    w: Float,
    h: Float,
    cx: Float,
    cy: Float
) {
    val split = openProgress.coerceIn(0f, 1.15f)
    val sep = split * w * 0.14f
    val tiltDeg = split * 18f
    val redMain = Color(0xFFD32F2F)
    val redDeep = Color(0xFF8E0000)
    val gold = Color(0xFFFFCA28)
    val goldLight = Color(0xFFFFF3B0)
    val hollyGreen = Color(0xFF1B7A43)

    // Left half of cracker
    withTransform({
        translate(left = -sep, top = split * h * 0.04f)
        rotate(degrees = -12f - tiltDeg, pivot = Offset(cx - w * 0.10f, cy))
    }) {
        drawCrackerHalf(isLeft = true, cx = cx, cy = cy, w = w, h = h, redMain = redMain, redDeep = redDeep, gold = gold, goldLight = goldLight)
    }

    // Right half of cracker
    withTransform({
        translate(left = sep, top = split * h * 0.04f)
        rotate(degrees = -12f + tiltDeg, pivot = Offset(cx + w * 0.10f, cy))
    }) {
        drawCrackerHalf(isLeft = false, cx = cx, cy = cy, w = w, h = h, redMain = redMain, redDeep = redDeep, gold = gold, goldLight = goldLight)
    }

    // Festive holly sprig in center when closed
    if (split < 0.35f) {
        val hollyAlpha = (1f - split / 0.35f).coerceIn(0f, 1f)
        withTransform({
            rotate(degrees = -12f, pivot = Offset(cx, cy))
        }) {
            drawOval(
                color = hollyGreen.copy(alpha = hollyAlpha),
                topLeft = Offset(cx - w * 0.11f, cy - h * 0.055f),
                size = Size(w * 0.11f, h * 0.07f)
            )
            drawOval(
                color = hollyGreen.copy(alpha = hollyAlpha),
                topLeft = Offset(cx, cy - h * 0.055f),
                size = Size(w * 0.11f, h * 0.07f)
            )
            drawCircle(Color(0xFFFF1744).copy(alpha = hollyAlpha), 3.6.dp.toPx(), Offset(cx, cy - h * 0.01f))
            drawCircle(Color(0xFFFF1744).copy(alpha = hollyAlpha), 3.dp.toPx(), Offset(cx - 4.dp.toPx(), cy + 2.dp.toPx()))
            drawCircle(Color(0xFFFF1744).copy(alpha = hollyAlpha), 3.dp.toPx(), Offset(cx + 4.dp.toPx(), cy + 2.dp.toPx()))
        }
    }

    // BANG! Comic starburst & snowflakes when snapped!
    if (split > 0.12f) {
        val p = split.coerceIn(0f, 1f)
        val starPath = Path()
        val spikes = 12
        for (i in 0 until spikes * 2) {
            val r = if (i % 2 == 0) w * 0.21f * p else w * 0.11f * p
            val a = i * PI / spikes
            val px = cx + (cos(a) * r).toFloat()
            val py = cy - h * 0.08f * p + (sin(a) * r).toFloat()
            if (i == 0) starPath.moveTo(px, py) else starPath.lineTo(px, py)
        }
        starPath.close()
        drawPath(starPath, color = gold.copy(alpha = 0.92f * p))
        drawPath(starPath, color = Color.White.copy(alpha = 0.85f * p), style = Stroke(2.dp.toPx()))

        // Drifting snowflakes
        for (i in 0 until 5) {
            val driftY = ((phase / (2f * PI).toFloat()) + i * 0.22f) % 1f
            val sx = cx + (i - 2) * w * 0.15f + sin(phase + i) * 5.dp.toPx()
            val sy = h * (0.14f + driftY * 0.56f)
            drawCircle(Color.White.copy(alpha = 0.85f * p), 2.8.dp.toPx(), Offset(sx, sy))
        }
    }
}

private fun DrawScope.drawCrackerHalf(
    isLeft: Boolean,
    cx: Float,
    cy: Float,
    w: Float,
    h: Float,
    redMain: Color,
    redDeep: Color,
    gold: Color,
    goldLight: Color
) {
    val dir = if (isLeft) -1f else 1f
    val bodyH = h * 0.26f
    val barrelLen = w * 0.22f
    val neckX = cx + dir * barrelLen
    val endX = cx + dir * (w * 0.42f)

    // Flared fringed tail cone
    val tail = Path().apply {
        moveTo(neckX, cy - bodyH * 0.28f)
        lineTo(endX, cy - bodyH * 0.56f)
        lineTo(endX - dir * w * 0.03f, cy - bodyH * 0.22f)
        lineTo(endX, cy)
        lineTo(endX - dir * w * 0.03f, cy + bodyH * 0.22f)
        lineTo(endX, cy + bodyH * 0.56f)
        lineTo(neckX, cy + bodyH * 0.28f)
        close()
    }
    drawPath(tail, brush = Brush.verticalGradient(listOf(redMain, redDeep), cy - bodyH * 0.5f, cy + bodyH * 0.5f))
    drawPath(tail, color = gold, style = Stroke(1.8.dp.toPx(), join = StrokeJoin.Round))

    // Main barrel half with jagged snap edge at center
    val barrel = Path().apply {
        moveTo(cx, cy - bodyH * 0.50f)
        lineTo(neckX, cy - bodyH * 0.48f)
        lineTo(neckX, cy + bodyH * 0.48f)
        lineTo(cx, cy + bodyH * 0.50f)
        lineTo(cx + dir * w * 0.035f, cy + bodyH * 0.22f)
        lineTo(cx - dir * w * 0.015f, cy)
        lineTo(cx + dir * w * 0.035f, cy - bodyH * 0.22f)
        close()
    }
    drawPath(barrel, brush = Brush.verticalGradient(listOf(Color(0xFFEF5350), redMain, redDeep), cy - bodyH * 0.5f, cy + bodyH * 0.5f))
    // Gold chevron accent stripe
    drawLine(
        color = goldLight,
        start = Offset(cx + dir * barrelLen * 0.42f, cy - bodyH * 0.46f),
        end = Offset(cx + dir * barrelLen * 0.68f, cy + bodyH * 0.46f),
        strokeWidth = 3.5.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawPath(barrel, color = gold, style = Stroke(2.dp.toPx(), join = StrokeJoin.Round))

    // Golden cinched ribbon tie at neck
    drawRoundRect(
        color = gold,
        topLeft = Offset(neckX - w * 0.025f, cy - bodyH * 0.34f),
        size = Size(w * 0.05f, bodyH * 0.68f),
        cornerRadius = CornerRadius(4.dp.toPx())
    )
    drawCircle(goldLight, 3.dp.toPx(), Offset(neckX, cy - bodyH * 0.36f))
}

private fun DrawScope.drawEasterSurpriseEgg(
    openProgress: Float,
    phase: Float,
    w: Float,
    h: Float,
    cx: Float,
    cy: Float
) {
    val p = openProgress.coerceIn(0f, 1.15f)
    val eggW = w * 0.52f
    val eggH = h * 0.64f
    val eggLeft = cx - eggW * 0.5f
    val eggTop = cy - eggH * 0.50f
    val midY = cy + h * 0.02f

    // Spring grass tufts behind egg base
    val grassGreen = Color(0xFF2E9E5B)
    for (i in -2..2) {
        val gx = cx + i * w * 0.11f
        val blade = Path().apply {
            moveTo(gx - 5.dp.toPx(), h * 0.84f)
            quadraticTo(gx + i * 4.dp.toPx(), h * 0.72f, gx + i * 6.dp.toPx(), h * 0.67f)
            lineTo(gx + 5.dp.toPx(), h * 0.84f)
            close()
        }
        drawPath(blade, color = grassGreen)
    }

    // Warm golden inner glow rising between halves when hatched
    if (p > 0.08f) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFF59D).copy(alpha = 0.92f * p.coerceAtMost(1f)), Color.Transparent),
                center = Offset(cx, midY - h * 0.08f * p),
                radius = eggW * 0.62f * p.coerceAtMost(1f)
            ),
            radius = eggW * 0.62f * p.coerceAtMost(1f),
            center = Offset(cx, midY - h * 0.08f * p)
        )
        // Pastel confetti dots bursting out
        val confetti = listOf(Color(0xFFFF80AB), Color(0xFF80DEEA), Color(0xFFFFD54F), Color(0xFFB388FF), Color(0xFFA5D6A7))
        for (i in 0 until 7) {
            val ang = (-155.0 + i * 22.0) * PI / 180.0
            val dist = w * (0.18f + 0.24f * p.coerceAtMost(1f))
            val px = cx + (cos(ang) * dist).toFloat()
            val py = midY + (sin(ang) * dist).toFloat() + sin(phase + i) * 3.dp.toPx()
            drawCircle(confetti[i % confetti.size], 3.8.dp.toPx(), Offset(px, py))
        }
    }

    // Bottom shell half (pastel lavender with mint polka dots & zig-zag rim)
    val bottomShell = Path().apply {
        moveTo(eggLeft + eggW * 0.03f, midY)
        lineTo(eggLeft + eggW * 0.22f, midY + h * 0.055f)
        lineTo(eggLeft + eggW * 0.40f, midY - h * 0.03f)
        lineTo(eggLeft + eggW * 0.60f, midY + h * 0.055f)
        lineTo(eggLeft + eggW * 0.78f, midY - h * 0.03f)
        lineTo(eggLeft + eggW * 0.97f, midY)
        cubicTo(
            eggLeft + eggW * 0.98f, eggTop + eggH * 0.94f,
            eggLeft + eggW * 0.78f, eggTop + eggH,
            cx, eggTop + eggH
        )
        cubicTo(
            eggLeft + eggW * 0.22f, eggTop + eggH,
            eggLeft + eggW * 0.02f, eggTop + eggH * 0.94f,
            eggLeft + eggW * 0.03f, midY
        )
        close()
    }
    drawPath(
        bottomShell,
        brush = Brush.verticalGradient(listOf(Color(0xFFB388FF), Color(0xFF7B4FD6)), midY, eggTop + eggH)
    )
    // Polka dots on bottom shell
    drawCircle(Color(0xFFFFE082), 5.5.dp.toPx(), Offset(cx - eggW * 0.22f, midY + eggH * 0.20f))
    drawCircle(Color(0xFF80CBC4), 6.dp.toPx(), Offset(cx, midY + eggH * 0.27f))
    drawCircle(Color(0xFFFFB2CC), 5.5.dp.toPx(), Offset(cx + eggW * 0.22f, midY + eggH * 0.20f))
    drawPath(bottomShell, color = Color(0xFF512DA8), style = Stroke(2.2.dp.toPx(), join = StrokeJoin.Round))

    // Top shell half lifts & tilts right when cracked open!
    withTransform({
        translate(left = p * w * 0.08f, top = -p * h * 0.20f)
        rotate(degrees = p * 26f, pivot = Offset(cx + eggW * 0.35f, midY))
    }) {
        val topShell = Path().apply {
            moveTo(eggLeft + eggW * 0.03f, midY)
            cubicTo(
                eggLeft + eggW * 0.04f, eggTop + eggH * 0.14f,
                eggLeft + eggW * 0.28f, eggTop,
                cx, eggTop
            )
            cubicTo(
                eggLeft + eggW * 0.72f, eggTop,
                eggLeft + eggW * 0.96f, eggTop + eggH * 0.14f,
                eggLeft + eggW * 0.97f, midY
            )
            lineTo(eggLeft + eggW * 0.78f, midY - h * 0.03f)
            lineTo(eggLeft + eggW * 0.60f, midY + h * 0.055f)
            lineTo(eggLeft + eggW * 0.40f, midY - h * 0.03f)
            lineTo(eggLeft + eggW * 0.22f, midY + h * 0.055f)
            close()
        }
        drawPath(
            topShell,
            brush = Brush.verticalGradient(listOf(Color(0xFFFFF1A8), Color(0xFFFFCA28), Color(0xFFF48FB1)), eggTop, midY)
        )
        // Specular egg highlight
        drawOval(
            color = Color.White.copy(alpha = 0.45f),
            topLeft = Offset(cx - eggW * 0.24f, eggTop + eggH * 0.10f),
            size = Size(eggW * 0.16f, eggH * 0.18f)
        )
        // Decorative spring band
        drawLine(
            color = Color(0xFF7B4FD6),
            start = Offset(eggLeft + eggW * 0.14f, eggTop + eggH * 0.33f),
            end = Offset(eggLeft + eggW * 0.86f, eggTop + eggH * 0.33f),
            strokeWidth = 4.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawPath(topShell, color = Color(0xFF512DA8), style = Stroke(2.2.dp.toPx(), join = StrokeJoin.Round))
    }

    // Tiny daffodil blossoms flanking egg
    drawMiniFlower(Offset(cx - eggW * 0.56f, h * 0.78f), Color(0xFFFFD54F), Color(0xFFF57C00))
    drawMiniFlower(Offset(cx + eggW * 0.56f, h * 0.77f), Color(0xFFFFB2CC), Color(0xFFFFD54F))
}

private fun DrawScope.drawValentinesLoveLetter(
    openProgress: Float,
    phase: Float,
    w: Float,
    h: Float,
    cx: Float,
    cy: Float
) {
    val p = openProgress.coerceIn(0f, 1.15f)
    val envW = w * 0.72f
    val envH = h * 0.46f
    val left = cx - envW * 0.5f
    val top = cy - envH * 0.30f

    // Back inner envelope pocket
    drawRoundRect(
        color = Color(0xFFFCE4EC),
        topLeft = Offset(left, top),
        size = Size(envW, envH),
        cornerRadius = CornerRadius(12.dp.toPx())
    )

    // Rising parchment love note when unsealed
    if (p > 0.08f) {
        val rise = p.coerceAtMost(1f) * envH * 0.58f
        val noteW = envW * 0.78f
        val noteH = envH * 0.78f
        drawRoundRect(
            color = Color(0xFFFFFDF7),
            topLeft = Offset(cx - noteW * 0.5f, top + envH * 0.10f - rise),
            size = Size(noteW, noteH),
            cornerRadius = CornerRadius(8.dp.toPx())
        )
        drawRoundRect(
            color = Color(0xFFF48FB1),
            topLeft = Offset(cx - noteW * 0.5f, top + envH * 0.10f - rise),
            size = Size(noteW, noteH),
            cornerRadius = CornerRadius(8.dp.toPx()),
            style = Stroke(1.6.dp.toPx())
        )
        // Little pink heart & lines on note
        drawHeartShape(
            center = Offset(cx, top + envH * 0.28f - rise),
            sizePx = 14.dp.toPx(),
            color = Color(0xFFE91E63)
        )
        drawLine(
            color = Color(0xFFF48FB1),
            start = Offset(cx - noteW * 0.28f, top + envH * 0.48f - rise),
            end = Offset(cx + noteW * 0.28f, top + envH * 0.48f - rise),
            strokeWidth = 2.4.dp.toPx(),
            cap = StrokeCap.Round
        )
    }

    // Front envelope side & bottom triangular folds
    val frontPocket = Path().apply {
        moveTo(left, top)
        lineTo(cx, top + envH * 0.52f)
        lineTo(left + envW, top)
        lineTo(left + envW, top + envH)
        lineTo(left, top + envH)
        close()
    }
    drawPath(
        frontPocket,
        brush = Brush.verticalGradient(listOf(Color(0xFFFFEBEE), Color(0xFFF8BBD0)), top, top + envH)
    )
    drawLine(Color(0xFFEC407A).copy(alpha = 0.45f), Offset(left + 4f, top + envH - 4f), Offset(cx, top + envH * 0.52f), 1.6.dp.toPx())
    drawLine(Color(0xFFEC407A).copy(alpha = 0.45f), Offset(left + envW - 4f, top + envH - 4f), Offset(cx, top + envH * 0.52f), 1.6.dp.toPx())
    drawRoundRect(
        color = Color(0xFFD81B60),
        topLeft = Offset(left, top),
        size = Size(envW, envH),
        cornerRadius = CornerRadius(12.dp.toPx()),
        style = Stroke(2.4.dp.toPx())
    )

    // Top triangular flap swings upward when unsealed!
    val flapTipY = top + envH * 0.58f - p.coerceAtMost(1f) * envH * 1.02f
    val topFlap = Path().apply {
        moveTo(left + 2f, top + 2f)
        lineTo(cx, flapTipY)
        lineTo(left + envW - 2f, top + 2f)
        close()
    }
    drawPath(topFlap, color = if (p > 0.5f) Color(0xFFFCE4EC) else Color(0xFFFFCDD2))
    drawPath(topFlap, color = Color(0xFFD81B60), style = Stroke(2.2.dp.toPx(), join = StrokeJoin.Round))

    // Glossy ruby wax heart seal (visible closed, pops away when opened)
    val sealScale = (1f - p * 1.2f).coerceIn(0f, 1f)
    if (sealScale > 0.05f) {
        drawCircle(Color(0xFFAD1457), 15.dp.toPx() * sealScale, Offset(cx, top + envH * 0.54f))
        drawCircle(Color(0xFFD81B60), 12.dp.toPx() * sealScale, Offset(cx, top + envH * 0.54f))
        drawHeartShape(
            center = Offset(cx, top + envH * 0.55f),
            sizePx = 11.dp.toPx() * sealScale,
            color = Color(0xFFFFD6E7)
        )
    }

    // Floating hearts bursting out when opened
    if (p > 0.15f) {
        val hp = p.coerceIn(0f, 1f)
        for (i in 0 until 4) {
            val drift = ((phase / (2f * PI).toFloat()) + i * 0.25f) % 1f
            val hx = cx + (i - 1.5f) * w * 0.17f + sin(phase + i * 1.3f) * 4.dp.toPx()
            val hy = top - h * 0.02f - drift * h * 0.24f
            drawHeartShape(
                center = Offset(hx, hy),
                sizePx = (9f + (i % 2) * 3f).dp.toPx() * hp,
                color = (if (i % 2 == 0) Color(0xFFE91E63) else Color(0xFFFF80AB)).copy(alpha = (1f - drift) * hp)
            )
        }
    }
}

private fun DrawScope.drawHeartAversaryKeepsakeBox(
    openProgress: Float,
    phase: Float,
    w: Float,
    h: Float,
    cx: Float,
    cy: Float
) {
    val p = openProgress.coerceIn(0f, 1.15f)
    val boxW = w * 0.64f
    val boxH = h * 0.34f
    val left = cx - boxW * 0.5f
    val boxTop = cy + h * 0.01f
    val ruby = Color(0xFFE63973)
    val rubyDeep = Color(0xFF9E1644)
    val gold = Color(0xFFFFB703)
    val goldLight = Color(0xFFFFE599)

    // Twin rising hearts & June sunshine burst when box opens
    if (p > 0.10f) {
        val hp = p.coerceAtMost(1f)
        val rise = hp * h * 0.20f + sin(phase * 1.5f) * 2.5.dp.toPx()
        drawHeartShape(Offset(cx - w * 0.10f, boxTop - rise), 18.dp.toPx() * hp, Color(0xFFE63973))
        drawHeartShape(Offset(cx + w * 0.10f, boxTop - rise - 4.dp.toPx()), 18.dp.toPx() * hp, gold)
    }

    // Velvet keepsake base box
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(ruby, rubyDeep), boxTop, boxTop + boxH),
        topLeft = Offset(left, boxTop),
        size = Size(boxW, boxH),
        cornerRadius = CornerRadius(12.dp.toPx())
    )
    // Vertical silk golden ribbon band
    drawRect(
        brush = Brush.horizontalGradient(listOf(gold, goldLight, gold), cx - boxW * 0.10f, cx + boxW * 0.10f),
        topLeft = Offset(cx - boxW * 0.09f, boxTop),
        size = Size(boxW * 0.18f, boxH)
    )
    drawRoundRect(
        color = gold,
        topLeft = Offset(left, boxTop),
        size = Size(boxW, boxH),
        cornerRadius = CornerRadius(12.dp.toPx()),
        style = Stroke(2.2.dp.toPx())
    )

    // Lid with golden bow lifts & tilts back when opened
    val lidH = h * 0.15f
    withTransform({
        translate(left = p * w * 0.04f, top = -p * h * 0.24f)
        rotate(degrees = -p * 18f, pivot = Offset(left, boxTop))
    }) {
        val lidTop = boxTop - lidH + h * 0.02f
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFFF6699), ruby), lidTop, lidTop + lidH),
            topLeft = Offset(left - w * 0.03f, lidTop),
            size = Size(boxW + w * 0.06f, lidH),
            cornerRadius = CornerRadius(10.dp.toPx())
        )
        drawRect(
            color = gold,
            topLeft = Offset(cx - boxW * 0.09f, lidTop),
            size = Size(boxW * 0.18f, lidH)
        )
        drawRoundRect(
            color = gold,
            topLeft = Offset(left - w * 0.03f, lidTop),
            size = Size(boxW + w * 0.06f, lidH),
            cornerRadius = CornerRadius(10.dp.toPx()),
            style = Stroke(2.2.dp.toPx())
        )
        // Silk ribbon bow loops on top of lid
        drawOval(
            color = gold,
            topLeft = Offset(cx - w * 0.18f, lidTop - h * 0.11f),
            size = Size(w * 0.17f, h * 0.12f),
            style = Stroke(4.5.dp.toPx())
        )
        drawOval(
            color = gold,
            topLeft = Offset(cx + w * 0.01f, lidTop - h * 0.11f),
            size = Size(w * 0.17f, h * 0.12f),
            style = Stroke(4.5.dp.toPx())
        )
        drawCircle(goldLight, 5.5.dp.toPx(), Offset(cx, lidTop - h * 0.03f))
    }
}

private fun DrawScope.drawHalloweenPumpkin(
    openProgress: Float,
    phase: Float,
    w: Float,
    h: Float,
    cx: Float,
    cy: Float
) {
    val p = openProgress.coerceIn(0f, 1.15f)
    val pumpW = w * 0.68f
    val pumpH = h * 0.50f
    val left = cx - pumpW * 0.5f
    val top = cy - pumpH * 0.34f

    // Warm spooky amber glow & tiny friendly bats when lid pops open!
    if (p > 0.08f) {
        val gp = p.coerceAtMost(1f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFD54F).copy(alpha = 0.90f * gp), Color(0xFFFF6D00).copy(alpha = 0.35f * gp), Color.Transparent),
                center = Offset(cx, top + pumpH * 0.08f),
                radius = pumpW * 0.58f * gp
            ),
            radius = pumpW * 0.58f * gp,
            center = Offset(cx, top + pumpH * 0.08f)
        )
        // Friendly tiny fluttering bat silhouettes
        for (b in listOf(-1f, 1f)) {
            val bx = cx + b * w * (0.20f + 0.10f * gp)
            val by = top - h * 0.12f * gp + sin(phase * 2.5f + b) * 4.dp.toPx()
            val batPath = Path().apply {
                moveTo(bx, by)
                quadraticTo(bx - 7.dp.toPx(), by - 6.dp.toPx(), bx - 12.dp.toPx(), by + 1.dp.toPx())
                quadraticTo(bx - 5.dp.toPx(), by + 3.dp.toPx(), bx, by + 2.dp.toPx())
                quadraticTo(bx + 5.dp.toPx(), by + 3.dp.toPx(), bx + 12.dp.toPx(), by + 1.dp.toPx())
                quadraticTo(bx + 7.dp.toPx(), by - 6.dp.toPx(), bx, by)
                close()
            }
            drawPath(batPath, color = Color(0xFF4A148C).copy(alpha = 0.88f * gp))
        }
    }

    // Ribbed pumpkin body (outer side lobes + plump center)
    val orangeDeep = Color(0xFFD84315)
    val orangeMid = Color(0xFFFB8C00)
    val orangeBright = Color(0xFFFFB74D)

    drawOval(
        brush = Brush.verticalGradient(listOf(orangeMid, orangeDeep), top, top + pumpH),
        topLeft = Offset(left, top + pumpH * 0.04f),
        size = Size(pumpW * 0.54f, pumpH * 0.94f)
    )
    drawOval(
        brush = Brush.verticalGradient(listOf(orangeMid, orangeDeep), top, top + pumpH),
        topLeft = Offset(left + pumpW * 0.46f, top + pumpH * 0.04f),
        size = Size(pumpW * 0.54f, pumpH * 0.94f)
    )
    drawOval(
        brush = Brush.verticalGradient(listOf(orangeBright, orangeMid, orangeDeep), top, top + pumpH),
        topLeft = Offset(cx - pumpW * 0.30f, top),
        size = Size(pumpW * 0.60f, pumpH)
    )
    // Outline around silhouette
    drawOval(
        color = Color(0xFF8D2800),
        topLeft = Offset(left, top + pumpH * 0.02f),
        size = Size(pumpW, pumpH * 0.96f),
        style = Stroke(2.2.dp.toPx())
    )

    // Friendly carved glowing jack-o'-lantern face!
    val glowYellow = if (p > 0.1f) Color(0xFFFFF9C4) else Color(0xFFFFD54F)
    val eyeY = top + pumpH * 0.44f
    for (dir in listOf(-1f, 1f)) {
        val ex = cx + dir * pumpW * 0.17f
        val eye = Path().apply {
            moveTo(ex, eyeY - 9.dp.toPx())
            lineTo(ex - 8.dp.toPx(), eyeY + 5.dp.toPx())
            lineTo(ex + 8.dp.toPx(), eyeY + 5.dp.toPx())
            close()
        }
        drawPath(eye, color = Color(0xFF4E1B00))
        drawPath(eye, color = glowYellow, style = Stroke(1.6.dp.toPx()))
    }
    // Cheerful carved smile
    val smile = Path().apply {
        moveTo(cx - pumpW * 0.22f, top + pumpH * 0.64f)
        quadraticTo(cx, top + pumpH * 0.86f, cx + pumpW * 0.22f, top + pumpH * 0.64f)
        quadraticTo(cx, top + pumpH * 0.74f, cx - pumpW * 0.22f, top + pumpH * 0.64f)
        close()
    }
    drawPath(smile, color = glowYellow)
    drawPath(smile, color = Color(0xFF4E1B00), style = Stroke(1.6.dp.toPx()))

    // Carved pumpkin cap lid & curly green vine stem lifts open!
    withTransform({
        translate(left = p * w * 0.10f, top = -p * h * 0.20f)
        rotate(degrees = p * 24f, pivot = Offset(cx + pumpW * 0.22f, top + pumpH * 0.12f))
    }) {
        drawOval(
            brush = Brush.verticalGradient(listOf(orangeBright, orangeMid), top - pumpH * 0.06f, top + pumpH * 0.18f),
            topLeft = Offset(cx - pumpW * 0.26f, top - pumpH * 0.03f),
            size = Size(pumpW * 0.52f, pumpH * 0.22f)
        )
        drawOval(
            color = Color(0xFF8D2800),
            topLeft = Offset(cx - pumpW * 0.26f, top - pumpH * 0.03f),
            size = Size(pumpW * 0.52f, pumpH * 0.22f),
            style = Stroke(2.dp.toPx())
        )
        // Green stem
        val stem = Path().apply {
            moveTo(cx - 5.dp.toPx(), top + pumpH * 0.05f)
            quadraticTo(cx - 4.dp.toPx(), top - h * 0.12f, cx + 6.dp.toPx(), top - h * 0.13f)
            lineTo(cx + 9.dp.toPx(), top - h * 0.08f)
            quadraticTo(cx + 3.dp.toPx(), top - h * 0.07f, cx + 5.dp.toPx(), top + pumpH * 0.05f)
            close()
        }
        drawPath(stem, color = Color(0xFF2E7D32))
        drawPath(stem, color = Color(0xFF1B5E20), style = Stroke(1.6.dp.toPx()))
    }
}

internal fun DrawScope.drawSeasonalSparkle(center: Offset, radius: Float, color: Color) {
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        quadraticTo(center.x, center.y, center.x + radius, center.y)
        quadraticTo(center.x, center.y, center.x, center.y + radius)
        quadraticTo(center.x, center.y, center.x - radius, center.y)
        quadraticTo(center.x, center.y, center.x, center.y - radius)
        close()
    }
    drawPath(path, color = color)
}

private fun DrawScope.drawHeartShape(center: Offset, sizePx: Float, color: Color) {
    val half = sizePx * 0.5f
    val path = Path().apply {
        moveTo(center.x, center.y + half * 0.85f)
        cubicTo(
            center.x - sizePx * 0.95f, center.y + half * 0.15f,
            center.x - sizePx * 0.72f, center.y - half * 0.85f,
            center.x, center.y - half * 0.28f
        )
        cubicTo(
            center.x + sizePx * 0.72f, center.y - half * 0.85f,
            center.x + sizePx * 0.95f, center.y + half * 0.15f,
            center.x, center.y + half * 0.85f
        )
        close()
    }
    drawPath(path, color = color)
}

internal fun DrawScope.drawMiniFlower(center: Offset, petalColor: Color, centerColor: Color) {
    val r = 4.2.dp.toPx()
    for (i in 0 until 5) {
        val a = (i * 72.0) * PI / 180.0
        drawCircle(
            color = petalColor,
            radius = r * 0.72f,
            center = Offset(center.x + (cos(a) * r).toFloat(), center.y + (sin(a) * r).toFloat())
        )
    }
    drawCircle(centerColor, r * 0.62f, center)
}
