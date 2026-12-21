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
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.QuestionVisual
import com.example.ui.theme.BerryPlum
import com.example.ui.theme.FrogGold
import com.example.ui.theme.GentleCoral
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.LotusPink
import com.example.ui.theme.PondDeep
import com.example.ui.theme.PondLilyBright
import com.example.ui.theme.PondMid
import com.example.ui.theme.SkyCerulean
import com.example.ui.theme.SproutEmerald
import com.example.ui.theme.SunnyAmber
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Custom Jetpack Compose Canvas renderers for the 10 full-curriculum visual diagrams:
 * Pond Almanac Calendar, Pond Explorer Compass Rose, Frog-Hop Sequence Tiles,
 * Pond Garden Square Grids, Isometric Cuboid Volume, Circular Lily Pond Measure,
 * Triangle Angles, Pond Line Graph, Pie Chart, and Pond Express Timetables.
 */
object FullCurriculumVisualRenderers {

    private fun DrawScope.drawLabel(
        text: String,
        x: Float,
        y: Float,
        textSizePx: Float,
        colorInt: Int,
        bold: Boolean = true
    ) {
        val paint = android.graphics.Paint().apply {
            color = colorInt
            textSize = textSizePx
            textAlign = android.graphics.Paint.Align.CENTER
            isAntiAlias = true
            typeface = if (bold) android.graphics.Typeface.DEFAULT_BOLD else android.graphics.Typeface.DEFAULT
        }
        val baseline = y - (paint.descent() + paint.ascent()) / 2f
        drawContext.canvas.nativeCanvas.drawText(text, x, baseline, paint)
    }

    private fun Color.toArgbInt(): Int {
        val a = (alpha * 255).toInt() and 0xFF
        val r = (red * 255).toInt() and 0xFF
        val g = (green * 255).toInt() and 0xFF
        val b = (blue * 255).toInt() and 0xFF
        return (a shl 24) or (r shl 16) or (g shl 8) or b
    }

    fun DrawScope.drawCalendar(
        v: QuestionVisual.CalendarDiagram,
        ink: Color,
        pondPhase: Float = 0f
    ) {
        with(RulerAndMeasureVisualRenderers) {
            drawPondDiagramAmbiance(pondPhase, tint = SproutEmerald, intensity = 0.7f)
        }
        val cardW = (size.width * 0.92f).coerceAtMost(320.dp.toPx())
        val cardH = size.height * 0.90f
        val left = (size.width - cardW) / 2f
        val top = (size.height - cardH) / 2f + 4.dp.toPx()
        val headerH = cardH * 0.22f
        val corner = 12.dp.toPx()

        // Cast shadow & parchment almanac card
        drawRoundRect(
            color = PondDeep.copy(alpha = 0.14f),
            topLeft = Offset(left + 2.dp.toPx(), top + 3.dp.toPx()),
            size = Size(cardW, cardH),
            cornerRadius = CornerRadius(corner)
        )
        drawRoundRect(Color.White, Offset(left, top), Size(cardW, cardH), CornerRadius(corner))

        // Emerald pond gradient month banner
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(PondMid, SproutEmerald, PondLilyBright), startX = left, endX = left + cardW),
            topLeft = Offset(left, top),
            size = Size(cardW, headerH),
            cornerRadius = CornerRadius(corner)
        )
        // Spiral notebook rings at the top of the calendar
        for (ring in 1..4) {
            val rx = left + cardW * (ring / 5f)
            drawRoundRect(
                color = Color(0xFFE2E8F0),
                topLeft = Offset(rx - 3.dp.toPx(), top - 6.dp.toPx()),
                size = Size(6.dp.toPx(), 12.dp.toPx()),
                cornerRadius = CornerRadius(3.dp.toPx())
            )
            drawRoundRect(
                color = PondDeep.copy(alpha = 0.6f),
                topLeft = Offset(rx - 3.dp.toPx(), top - 6.dp.toPx()),
                size = Size(6.dp.toPx(), 12.dp.toPx()),
                cornerRadius = CornerRadius(3.dp.toPx()),
                style = Stroke(1.2.dp.toPx())
            )
        }
        // Decorative mini lily-pad emblems flanking the month name
        drawNotchedLilyPad(
            center = Offset(left + 18.dp.toPx(), top + headerH / 2f),
            radius = headerH * 0.28f,
            notchAngleDeg = 20f,
            fill = Color.White.copy(alpha = 0.30f),
            veinColor = Color.White.copy(alpha = 0.45f)
        )
        drawNotchedLilyPad(
            center = Offset(left + cardW - 18.dp.toPx(), top + headerH / 2f),
            radius = headerH * 0.28f,
            notchAngleDeg = 200f,
            fill = Color.White.copy(alpha = 0.30f),
            veinColor = Color.White.copy(alpha = 0.45f)
        )
        drawLabel(v.monthName, left + cardW / 2f, top + headerH / 2f, headerH * 0.56f, android.graphics.Color.WHITE)

        val headers = listOf("Mo", "Tu", "We", "Th", "Fr", "Sa", "Su")
        val colW = cardW / 7f
        val dowY = top + headerH + cardH * 0.09f
        // Subtle weekend tint columns (Sat & Sun)
        drawRect(
            color = SkyCerulean.copy(alpha = 0.06f),
            topLeft = Offset(left + 5 * colW, top + headerH),
            size = Size(colW * 2f, cardH - headerH)
        )
        headers.forEachIndexed { idx, d ->
            drawLabel(
                text = d,
                x = left + idx * colW + colW / 2f,
                y = dowY,
                textSizePx = 11.sp.toPx(),
                colorInt = if (idx >= 5) SproutEmerald.toArgbInt() else SkyCerulean.toArgbInt()
            )
        }

        val gridTop = top + headerH + cardH * 0.17f
        val totalSlots = v.startWeekdayIndex + v.daysInMonth
        val rows = ((totalSlots + 6) / 7).coerceAtLeast(5)
        val rowH = (top + cardH - gridTop - 4.dp.toPx()) / rows

        val cardInk = InkCharcoal
        val dayTextPx = min(12.5.sp.toPx(), rowH * 0.68f)
        val pulse = 1f + 0.07f * sin(pondPhase * 2f)
        val spanEnd = v.highlightEndDay
        for (day in 1..v.daysInMonth) {
            val slot = v.startWeekdayIndex + day - 1
            val r = slot / 7
            val c = slot % 7
            val cx = left + c * colW + colW / 2f
            val cy = gridTop + r * rowH + rowH / 2f
            val isEnd = spanEnd > 0 && day == spanEnd
            val isInSpan = spanEnd > v.highlightDay && day in (v.highlightDay + 1) until spanEnd
            if (isInSpan) {
                drawRoundRect(
                    color = FrogGold.copy(alpha = 0.24f),
                    topLeft = Offset(left + c * colW + 2.dp.toPx(), gridTop + r * rowH + 2.dp.toPx()),
                    size = Size(colW - 4.dp.toPx(), rowH - 4.dp.toPx()),
                    cornerRadius = CornerRadius(8.dp.toPx())
                )
            }
            if (day == v.highlightDay || isEnd) {
                val badgeR = min(colW, rowH) * 0.45f
                val badgeColor = if (isEnd) SproutEmerald else SunnyAmber
                drawCircle(badgeColor.copy(alpha = 0.30f), radius = badgeR * 1.25f * pulse, center = Offset(cx, cy))
                drawCircle(badgeColor, radius = badgeR, center = Offset(cx, cy))
                drawCircle(Color.White, radius = badgeR, center = Offset(cx, cy), style = Stroke(1.4.dp.toPx()))
                drawLabel(day.toString(), cx, cy, dayTextPx, android.graphics.Color.WHITE)
            } else {
                drawLabel(day.toString(), cx, cy, dayTextPx, cardInk.toArgbInt(), bold = false)
            }
        }
        drawRoundRect(PondDeep.copy(alpha = 0.28f), Offset(left, top), Size(cardW, cardH), CornerRadius(corner), style = Stroke(1.8.dp.toPx()))
    }

    private fun DrawScope.drawArrowHead(
        tipX: Float,
        tipY: Float,
        directionRad: Double,
        headLen: Float,
        color: Color
    ) {
        val spread = Math.toRadians(28.0)
        val back1 = directionRad + PI - spread
        val back2 = directionRad + PI + spread
        val path = Path().apply {
            moveTo(tipX, tipY)
            lineTo(tipX + (headLen * cos(back1)).toFloat(), tipY + (headLen * sin(back1)).toFloat())
            lineTo(tipX + (headLen * cos(back2)).toFloat(), tipY + (headLen * sin(back2)).toFloat())
            close()
        }
        drawPath(path, color)
    }

    fun DrawScope.drawCompass(
        v: QuestionVisual.CompassDiagram,
        ink: Color,
        pondPhase: Float = 0f
    ) {
        with(RulerAndMeasureVisualRenderers) {
            drawPondDiagramAmbiance(pondPhase, tint = SkyCerulean, intensity = 0.85f)
        }
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = min(size.width, size.height) * 0.45f
        val dialInk = InkCharcoal

        // Soft cast pond shadow + metallic emerald-gold explorer compass bezel
        drawCircle(PondDeep.copy(alpha = 0.14f), radius = r * 1.05f, center = Offset(cx, cy + 3.dp.toPx()))
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFF3B0), FrogGold, SproutEmerald, PondDeep),
                center = Offset(cx - r * 0.22f, cy - r * 0.22f),
                radius = r * 1.30f
            ),
            radius = r * 1.06f,
            center = Offset(cx, cy)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White, Color(0xFFF3FBF8)),
                center = Offset(cx, cy),
                radius = r
            ),
            radius = r * 0.96f,
            center = Offset(cx, cy)
        )
        drawCircle(SkyCerulean.copy(alpha = 0.30f), radius = r * 0.90f, center = Offset(cx, cy), style = Stroke(1.3.dp.toPx()))

        // Ornate 4-point decorative compass rose star in the subtle background
        val starOuter = r * 0.46f
        val starInner = r * 0.12f
        val starPath = Path()
        for (i in 0 until 8) {
            val a = Math.toRadians(i * 45.0 - 90.0)
            val radLen = if (i % 2 == 0) starOuter else starInner
            val sx = cx + (radLen * cos(a)).toFloat()
            val sy = cy + (radLen * sin(a)).toFloat()
            if (i == 0) starPath.moveTo(sx, sy) else starPath.lineTo(sx, sy)
        }
        starPath.close()
        drawPath(starPath, SkyCerulean.copy(alpha = 0.12f))
        drawPath(starPath, SkyCerulean.copy(alpha = 0.28f), style = Stroke(1.2.dp.toPx()))

        val points = if (v.showEightPoints) {
            listOf(0 to "N", 45 to "NE", 90 to "E", 135 to "SE", 180 to "S", 225 to "SW", 270 to "W", 315 to "NW")
        } else {
            listOf(0 to "N", 90 to "E", 180 to "S", 270 to "W")
        }

        for ((deg, label) in points) {
            val rad = Math.toRadians(deg - 90.0)
            val isMain = deg % 90 == 0
            drawLine(
                color = dialInk.copy(alpha = if (isMain) 0.22f else 0.12f),
                start = Offset(cx, cy),
                end = Offset(cx + (r * 0.56f * cos(rad)).toFloat(), cy + (r * 0.56f * sin(rad)).toFloat()),
                strokeWidth = if (isMain) 1.5.dp.toPx() else 1.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = if (deg == 0) GentleCoral else dialInk.copy(alpha = if (isMain) 0.55f else 0.30f),
                start = Offset(cx + (r * 0.88f * cos(rad)).toFloat(), cy + (r * 0.88f * sin(rad)).toFloat()),
                end = Offset(cx + (r * 0.95f * cos(rad)).toFloat(), cy + (r * 0.95f * sin(rad)).toFloat()),
                strokeWidth = if (isMain) 2.2.dp.toPx() else 1.2.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLabel(
                text = label,
                x = cx + (r * 0.74f * cos(rad)).toFloat(),
                y = cy + (r * 0.74f * sin(rad)).toFloat(),
                textSizePx = if (isMain) r * 0.22f else r * 0.155f,
                colorInt = if (deg == 0) GentleCoral.toArgbInt() else dialInk.toArgbInt()
            )
        }

        if (v.showTurnArc && v.turnDeg != 0) {
            val isFullTurn = abs(v.turnDeg) >= 360
            val sign = if (v.turnDeg >= 0) 1f else -1f
            val startAngleDeg = (v.startDirectionDeg - 90).toFloat()

            val wedgeR = r * 0.54f
            drawArc(
                color = PondLilyBright.copy(alpha = 0.26f),
                startAngle = startAngleDeg,
                sweepAngle = v.turnDeg.toFloat(),
                useCenter = true,
                topLeft = Offset(cx - wedgeR, cy - wedgeR),
                size = Size(wedgeR * 2, wedgeR * 2)
            )

            if (v.turnDeg % 360 != 0) {
                val endRayRad = Math.toRadians((v.startDirectionDeg + v.turnDeg) - 90.0)
                drawLine(
                    color = SproutEmerald.copy(alpha = 0.88f),
                    start = Offset(cx, cy),
                    end = Offset(cx + (r * 0.54f * cos(endRayRad)).toFloat(), cy + (r * 0.54f * sin(endRayRad)).toFloat()),
                    strokeWidth = 2.4.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            val arcR = r * 0.44f
            val visualSweep = if (isFullTurn) {
                332f * sign
            } else {
                (abs(v.turnDeg) - 12f).coerceAtLeast(16f) * sign
            }
            drawArc(
                color = SproutEmerald,
                startAngle = startAngleDeg,
                sweepAngle = visualSweep,
                useCenter = false,
                topLeft = Offset(cx - arcR, cy - arcR),
                size = Size(arcR * 2, arcR * 2),
                style = Stroke(3.8.dp.toPx(), cap = StrokeCap.Round)
            )

            val tipSweepDeg = if (isFullTurn) 346f * sign else (abs(v.turnDeg) - 2f) * sign
            val tipRad = Math.toRadians((startAngleDeg + tipSweepDeg).toDouble())
            val arcTipX = cx + (arcR * cos(tipRad)).toFloat()
            val arcTipY = cy + (arcR * sin(tipRad)).toFloat()
            val tangentRad = if (sign > 0f) tipRad + PI / 2.0 else tipRad - PI / 2.0
            drawArrowHead(
                tipX = arcTipX,
                tipY = arcTipY,
                directionRad = tangentRad,
                headLen = r * 0.17f,
                color = SproutEmerald
            )
        }

        // Start heading pointer arrow with gentle breathing glow
        val startRad = Math.toRadians(v.startDirectionDeg - 90.0)
        val shaftEndX = cx + (r * 0.46f * cos(startRad)).toFloat()
        val shaftEndY = cy + (r * 0.46f * sin(startRad)).toFloat()
        val arrowTipX = cx + (r * 0.58f * cos(startRad)).toFloat()
        val arrowTipY = cy + (r * 0.58f * sin(startRad)).toFloat()
        drawLine(GentleCoral.copy(alpha = 0.25f), Offset(cx, cy), Offset(shaftEndX, shaftEndY), strokeWidth = 7.dp.toPx(), cap = StrokeCap.Round)
        drawLine(GentleCoral, Offset(cx, cy), Offset(shaftEndX, shaftEndY), strokeWidth = 3.6.dp.toPx(), cap = StrokeCap.Round)
        drawArrowHead(
            tipX = arrowTipX,
            tipY = arrowTipY,
            directionRad = startRad,
            headLen = r * 0.17f,
            color = GentleCoral
        )
        // Golden frog-compass center pivot
        val hubPulse = 1f + 0.08f * sin(pondPhase * 2f)
        drawCircle(FrogGold, radius = 5.5.dp.toPx() * hubPulse, center = Offset(cx, cy))
        drawCircle(dialInk, radius = 5.5.dp.toPx() * hubPulse, center = Offset(cx, cy), style = Stroke(1.5.dp.toPx()))
    }

    /**
     * Spacious, frog-hop sequence stepping-stone tiles with gentle staggered wave bobbing,
     * an animated hopping frog leaping toward the mystery "?" tile, and glowing golden aura.
     */
    fun DrawScope.drawSequenceTiles(
        v: QuestionVisual.SequenceTilesDiagram,
        ink: Color,
        pondPhase: Float = 0f
    ) {
        with(RulerAndMeasureVisualRenderers) {
            drawPondDiagramAmbiance(pondPhase, tint = SkyCerulean, intensity = 0.85f)
        }
        val count = v.items.size.coerceAtLeast(1)
        val padX = 6.dp.toPx()
        val gap = 8.dp.toPx()
        val tileW = ((size.width - padX * 2f - gap * (count - 1)) / count)
            .coerceAtLeast(38.dp.toPx())
        val tileH = (size.height * 0.48f).coerceIn(56.dp.toPx(), 82.dp.toPx())
        val totalW = tileW * count + gap * (count - 1)
        val startX = (size.width - totalW) / 2f
        val baseTopY = size.height * 0.60f - tileH / 2f

        val maxLen = v.items.maxOf { it.length }
        val maxDesiredSp = when {
            maxLen >= 4 -> 17.sp.toPx()
            maxLen == 3 -> 21.sp.toPx()
            else -> 26.sp.toPx()
        }
        val widthFactor = when {
            maxLen >= 4 -> 0.30f
            maxLen == 3 -> 0.38f
            else -> 0.50f
        }
        val tileTextPx = min(maxDesiredSp, min(tileW * widthFactor, tileH * 0.48f))
            .coerceAtLeast(14.sp.toPx())

        // Frog-hop arcs arching gracefully between sequence tiles
        val arcH = (size.height * 0.25f).coerceIn(22.dp.toPx(), 40.dp.toPx())
        for (idx in 0 until count - 1) {
            val fromCx = startX + idx * (tileW + gap) + tileW / 2f
            val toCx = startX + (idx + 1) * (tileW + gap) + tileW / 2f
            val touchesMissing = (idx == v.highlightIndex || idx + 1 == v.highlightIndex)
            drawArc(
                color = if (touchesMissing) SunnyAmber.copy(alpha = 0.90f) else SproutEmerald.copy(alpha = 0.55f),
                startAngle = 195f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(fromCx, baseTopY - arcH),
                size = Size(toCx - fromCx, arcH * 1.45f),
                style = Stroke(if (touchesMissing) 3.2.dp.toPx() else 2.5.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        // Animated tiny hopping frog leaping smoothly along the arc toward the mystery "?" tile!
        if (count >= 2) {
            val hopIdx = if (v.highlightIndex > 0) v.highlightIndex - 1 else 0
            val clampedIdx = hopIdx.coerceIn(0, count - 2)
            val facingRight = v.highlightIndex > 0
            val hopT = (((pondPhase / (2.0 * PI).toFloat()) % 1f) + 1f) % 1f
            val easedT = 0.5f - 0.5f * cos(hopT * PI).toFloat()
            val fromCx = startX + clampedIdx * (tileW + gap) + tileW / 2f
            val toCx = startX + (clampedIdx + 1) * (tileW + gap) + tileW / 2f
            val fx = if (facingRight) fromCx + (toCx - fromCx) * easedT else toCx - (toCx - fromCx) * easedT
            val fy = baseTopY - 8.dp.toPx() - sin(easedT * PI).toFloat() * (arcH * 0.78f)
            val tilt = if (facingRight) (0.5f - easedT) * -26f else (0.5f - easedT) * 26f
            with(RulerAndMeasureVisualRenderers) {
                drawMiniHoppingFrog(
                    center = Offset(fx, fy),
                    radius = (tileW * 0.16f).coerceIn(7.dp.toPx(), 11.dp.toPx()),
                    facingRight = facingRight,
                    tiltDeg = tilt
                )
            }
        }

        val glowAlpha = 0.24f + 0.14f * sin(pondPhase * 2f)
        v.items.forEachIndexed { idx, label ->
            val x = startX + idx * (tileW + gap)
            val bobY = sin(pondPhase + idx * 0.8f) * 2.2.dp.toPx()
            val topY = baseTopY + bobY
            val isMissing = idx == v.highlightIndex

            // Water ripple shadow under each floating tile
            drawOval(
                color = SkyCerulean.copy(alpha = 0.18f),
                topLeft = Offset(x + 2.dp.toPx(), topY + tileH - 3.dp.toPx()),
                size = Size(tileW - 4.dp.toPx(), 8.dp.toPx())
            )

            if (isMissing) {
                val extraH = 8.dp.toPx()
                val mTop = topY - extraH / 2f
                val mHeight = tileH + extraH
                val glowPad = (4.dp.toPx() + sin(pondPhase * 2f) * 1.5.dp.toPx())
                drawRoundRect(
                    color = FrogGold.copy(alpha = glowAlpha),
                    topLeft = Offset(x - glowPad, mTop - glowPad),
                    size = Size(tileW + glowPad * 2f, mHeight + glowPad * 2f),
                    cornerRadius = CornerRadius(17.dp.toPx())
                )
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(FrogGold, SunnyAmber), startY = mTop, endY = mTop + mHeight),
                    topLeft = Offset(x, mTop),
                    size = Size(tileW, mHeight),
                    cornerRadius = CornerRadius(14.dp.toPx())
                )
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(x, mTop),
                    size = Size(tileW, mHeight),
                    cornerRadius = CornerRadius(14.dp.toPx()),
                    style = Stroke(2.5.dp.toPx())
                )
                val qTextPx = min(30.sp.toPx(), mHeight * 0.55f)
                drawLabel(
                    text = label,
                    x = x + tileW / 2f,
                    y = mTop + mHeight / 2f,
                    textSizePx = qTextPx,
                    colorInt = android.graphics.Color.WHITE
                )
            } else {
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFF0FDF6)), startY = topY, endY = topY + tileH),
                    topLeft = Offset(x, topY),
                    size = Size(tileW, tileH),
                    cornerRadius = CornerRadius(14.dp.toPx())
                )
                drawRoundRect(
                    color = SproutEmerald.copy(alpha = 0.72f),
                    topLeft = Offset(x, topY),
                    size = Size(tileW, tileH),
                    cornerRadius = CornerRadius(14.dp.toPx()),
                    style = Stroke(2.2.dp.toPx())
                )
                drawLabel(
                    text = label,
                    x = x + tileW / 2f,
                    y = topY + tileH / 2f,
                    textSizePx = tileTextPx,
                    colorInt = InkCharcoal.toArgbInt()
                )
            }
            if (idx < count - 1) {
                val midY = baseTopY + tileH / 2f
                drawLine(
                    color = SproutEmerald.copy(alpha = 0.40f),
                    start = Offset(x + tileW + 1.dp.toPx(), midY),
                    end = Offset(x + tileW + gap - 1.dp.toPx(), midY),
                    strokeWidth = 2.5.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
    }

    fun DrawScope.drawSquareGrid(
        v: QuestionVisual.SquareGridDiagram,
        ink: Color,
        pondPhase: Float = 0f
    ) {
        with(RulerAndMeasureVisualRenderers) {
            drawPondDiagramAmbiance(pondPhase, tint = SproutEmerald, intensity = 0.8f)
        }
        val n = v.sideLength.coerceIn(2, 8)
        val gridSize = min(size.width, size.height) * 0.68f
        val left = (size.width - gridSize) / 2f + 10.dp.toPx()
        val top = (size.height - gridSize) / 2f + 12.dp.toPx()
        val cell = gridSize / n

        // Soft cast shadow
        drawRoundRect(
            color = PondDeep.copy(alpha = 0.14f),
            topLeft = Offset(left + 2.dp.toPx(), top + 3.dp.toPx()),
            size = Size(gridSize, gridSize),
            cornerRadius = CornerRadius(4.dp.toPx())
        )
        for (r in 0 until n) {
            for (c in 0 until n) {
                val x = left + c * cell
                val y = top + r * cell
                val alt = (r + c) % 2 == 0
                drawRect(
                    color = if (alt) PondLilyBright.copy(alpha = 0.42f) else SproutEmerald.copy(alpha = 0.24f),
                    topLeft = Offset(x, y),
                    size = Size(cell, cell)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.28f),
                    radius = cell * 0.14f,
                    center = Offset(x + cell * 0.28f, y + cell * 0.28f)
                )
                drawRect(SproutEmerald, Offset(x, y), Size(cell, cell), style = Stroke(1.5.dp.toPx()))
            }
        }
        drawRect(PondDeep.copy(alpha = 0.65f), Offset(left, top), Size(gridSize, gridSize), style = Stroke(2.2.dp.toPx()))

        val labelPx = 15.sp.toPx()
        with(RulerAndMeasureVisualRenderers) {
            drawDimensionPill("$n", left + gridSize / 2f, top - 16.dp.toPx(), labelPx)
            drawDimensionPill("$n", left - 22.dp.toPx(), top + gridSize / 2f, labelPx)
        }
    }

    fun DrawScope.drawCuboidVolume(
        v: QuestionVisual.CuboidVolumeDiagram,
        ink: Color,
        pondPhase: Float = 0f
    ) {
        with(RulerAndMeasureVisualRenderers) {
            drawPondDiagramAmbiance(pondPhase, tint = SunnyAmber, intensity = 0.75f)
        }
        val bobY = sin(pondPhase) * 2.dp.toPx()
        val cx = size.width / 2f
        val cy = size.height * 0.54f + bobY
        if (v.showUnitCubes) {
            val maxDim = maxOf(v.length, v.width, v.height).toFloat()
            val u = (min(size.width, size.height) / (maxDim * 2.4f)).coerceIn(14.dp.toPx(), 28.dp.toPx())
            val dx = u * 0.62f
            val dy = -u * 0.38f
            val totalW = v.length * u + v.width * dx
            val totalH = v.height * u + v.width * (-dy)
            val originX = cx - totalW / 2f
            val originY = cy + totalH / 2f - v.height * u

            for (z in (v.width - 1) downTo 0) {
                for (y in 0 until v.height) {
                    for (x in 0 until v.length) {
                        val px = originX + x * u + z * dx
                        val py = originY + (v.height - 1 - y) * u + z * dy
                        drawUnitCube(px, py, u, dx, dy, ink)
                    }
                }
            }
        } else {
            val w = min(size.width * 0.40f, 124.dp.toPx())
            val h = min(size.height * 0.44f, 80.dp.toPx())
            val dx = w * 0.38f
            val dy = -h * 0.35f
            val x0 = cx - w / 2f - dx * 0.30f
            val y0 = cy - h / 2f - dy * 0.25f

            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF7DD3FC).copy(alpha = 0.50f), SkyCerulean.copy(alpha = 0.42f)), startY = y0, endY = y0 + h),
                topLeft = Offset(x0, y0),
                size = Size(w, h)
            )
            val topFace = Path().apply {
                moveTo(x0, y0); lineTo(x0 + dx, y0 + dy); lineTo(x0 + w + dx, y0 + dy); lineTo(x0 + w, y0); close()
            }
            val rightFace = Path().apply {
                moveTo(x0 + w, y0); lineTo(x0 + w + dx, y0 + dy); lineTo(x0 + w + dx, y0 + h + dy); lineTo(x0 + w, y0 + h); close()
            }
            drawPath(topFace, Color(0xFFA7F3D0).copy(alpha = 0.55f))
            drawPath(rightFace, PondMid.copy(alpha = 0.46f))
            val outlineW = 2.2.dp.toPx()
            drawRect(ink, Offset(x0, y0), Size(w, h), style = Stroke(outlineW, join = StrokeJoin.Round))
            drawPath(topFace, ink, style = Stroke(outlineW, join = StrokeJoin.Round))
            drawPath(rightFace, ink, style = Stroke(outlineW, join = StrokeJoin.Round))

            val labelPx = 13.5.sp.toPx()
            with(RulerAndMeasureVisualRenderers) {
                drawDimensionPill("${v.length} cm", x0 + w / 2f, y0 + h + 18.dp.toPx(), labelPx)
                drawDimensionPill("${v.width} cm", x0 + w + dx * 0.65f + 24.dp.toPx(), y0 + h + dy * 0.4f + 8.dp.toPx(), labelPx)
                if (v.hideHeightLabel) {
                    drawDimensionPill(
                        text = "? cm",
                        cx = x0 - 30.dp.toPx(),
                        cy = y0 + h / 2f,
                        textSizePx = 14.5.sp.toPx(),
                        bgColor = GentleCoral,
                        borderColor = Color.White,
                        textColor = Color.White
                    )
                } else {
                    drawDimensionPill("${v.height} cm", x0 - 30.dp.toPx(), y0 + h / 2f, labelPx)
                }
            }
        }
    }

    private fun DrawScope.drawUnitCube(x: Float, y: Float, u: Float, dx: Float, dy: Float, ink: Color) {
        drawRect(
            brush = Brush.verticalGradient(listOf(FrogGold.copy(alpha = 0.85f), SunnyAmber.copy(alpha = 0.88f)), startY = y, endY = y + u),
            topLeft = Offset(x, y),
            size = Size(u, u)
        )
        val top = Path().apply {
            moveTo(x, y); lineTo(x + dx, y + dy); lineTo(x + u + dx, y + dy); lineTo(x + u, y); close()
        }
        val right = Path().apply {
            moveTo(x + u, y); lineTo(x + u + dx, y + dy); lineTo(x + u + dx, y + u + dy); lineTo(x + u, y + u); close()
        }
        drawPath(top, Color(0xFFFFF3B0).copy(alpha = 0.92f))
        drawPath(right, Color(0xFFD97706).copy(alpha = 0.90f))
        val strokeW = 1.4.dp.toPx()
        drawRect(ink.copy(alpha = 0.65f), Offset(x, y), Size(u, u), style = Stroke(strokeW, join = StrokeJoin.Round))
        drawPath(top, ink.copy(alpha = 0.65f), style = Stroke(strokeW, join = StrokeJoin.Round))
        drawPath(right, ink.copy(alpha = 0.65f), style = Stroke(strokeW, join = StrokeJoin.Round))
    }

    fun DrawScope.drawCircleMeasure(
        v: QuestionVisual.CircleMeasureDiagram,
        ink: Color,
        pondPhase: Float = 0f
    ) {
        with(RulerAndMeasureVisualRenderers) {
            drawPondDiagramAmbiance(pondPhase, tint = SkyCerulean, intensity = 0.9f)
        }
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = min(size.width, size.height) * 0.40f

        // Animated expanding pond water ripple around the circular lagoon
        val rippleT = (((pondPhase / (2.0 * PI).toFloat()) % 1f) + 1f) % 1f
        drawCircle(
            color = SkyCerulean.copy(alpha = (1f - rippleT) * 0.34f),
            radius = r * (1.03f + rippleT * 0.18f),
            center = Offset(cx, cy),
            style = Stroke(1.6.dp.toPx())
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFE0F7FA), Color(0xFFBAE6FD).copy(alpha = 0.55f), SkyCerulean.copy(alpha = 0.28f)),
                center = Offset(cx - r * 0.18f, cy - r * 0.18f),
                radius = r * 1.15f
            ),
            radius = r,
            center = Offset(cx, cy)
        )
        drawCircle(SkyCerulean, radius = r, center = Offset(cx, cy), style = Stroke(3.2.dp.toPx()))

        val labelPx = 15.sp.toPx()
        if (v.showDiameter) {
            drawLine(SproutEmerald, Offset(cx - r, cy), Offset(cx + r, cy), strokeWidth = 3.6.dp.toPx(), cap = StrokeCap.Round)
            drawCircle(SproutEmerald, 4.5.dp.toPx(), Offset(cx - r, cy))
            drawCircle(SproutEmerald, 4.5.dp.toPx(), Offset(cx + r, cy))
            if (!v.hideMeasurementLabel) {
                with(RulerAndMeasureVisualRenderers) {
                    drawDimensionPill("${v.valueCm} cm", cx, cy - 22.dp.toPx(), labelPx, borderColor = SproutEmerald, textColor = PondDeep)
                }
            }
        } else {
            drawLine(GentleCoral, Offset(cx, cy), Offset(cx + r, cy), strokeWidth = 3.6.dp.toPx(), cap = StrokeCap.Round)
            drawCircle(GentleCoral, 4.5.dp.toPx(), Offset(cx + r, cy))
            if (!v.hideMeasurementLabel) {
                with(RulerAndMeasureVisualRenderers) {
                    drawDimensionPill("${v.valueCm} cm", cx + r * 0.52f, cy - 22.dp.toPx(), labelPx, borderColor = GentleCoral, textColor = GentleCoral)
                }
            }
        }
        // Center golden lotus bead
        drawCircle(FrogGold, radius = 5.dp.toPx(), center = Offset(cx, cy))
        drawCircle(PondDeep, radius = 5.dp.toPx(), center = Offset(cx, cy), style = Stroke(1.5.dp.toPx()))
    }

    fun DrawScope.drawTriangleAngles(
        v: QuestionVisual.TriangleAnglesDiagram,
        ink: Color,
        pondPhase: Float = 0f
    ) {
        with(RulerAndMeasureVisualRenderers) {
            drawPondDiagramAmbiance(pondPhase, tint = SkyCerulean, intensity = 0.8f)
        }
        val top = Offset(size.width * 0.50f, size.height * 0.10f)
        val left = Offset(size.width * 0.14f, size.height * 0.88f)
        val right = Offset(size.width * 0.86f, size.height * 0.88f)
        val path = Path().apply {
            moveTo(top.x, top.y); lineTo(left.x, left.y); lineTo(right.x, right.y); close()
        }
        drawPath(
            path,
            Brush.verticalGradient(listOf(Color(0xFFA7F3D0).copy(alpha = 0.35f), SkyCerulean.copy(alpha = 0.24f)), startY = top.y, endY = left.y)
        )

        // Subtle interior angle arcs at all 3 vertices so each angle is visually obvious
        val arcR = 24.dp.toPx()
        val leftTopDeg = Math.toDegrees(atan2((top.y - left.y).toDouble(), (top.x - left.x).toDouble())).toFloat()
        drawArc(
            color = SproutEmerald.copy(alpha = 0.35f),
            startAngle = leftTopDeg,
            sweepAngle = -leftTopDeg,
            useCenter = true,
            topLeft = Offset(left.x - arcR, left.y - arcR),
            size = Size(arcR * 2, arcR * 2)
        )
        val rightTopDeg = Math.toDegrees(atan2((top.y - right.y).toDouble(), (top.x - right.x).toDouble())).toFloat()
        drawArc(
            color = SunnyAmber.copy(alpha = 0.35f),
            startAngle = 180f,
            sweepAngle = rightTopDeg - 180f,
            useCenter = true,
            topLeft = Offset(right.x - arcR, right.y - arcR),
            size = Size(arcR * 2, arcR * 2)
        )

        drawPath(path, SkyCerulean, style = Stroke(3.2.dp.toPx(), join = StrokeJoin.Round))

        val labelPx = 14.sp.toPx()
        with(RulerAndMeasureVisualRenderers) {
            drawDimensionPill("${v.angleA}°", left.x + 42.dp.toPx(), left.y - 16.dp.toPx(), labelPx, borderColor = SproutEmerald)
            drawDimensionPill("${v.angleB}°", right.x - 42.dp.toPx(), right.y - 16.dp.toPx(), labelPx, borderColor = SunnyAmber)
        }
        val qy = top.y + 38.dp.toPx()
        val pulseR = 16.dp.toPx() + sin(pondPhase * 2f) * 1.4.dp.toPx()
        drawCircle(GentleCoral.copy(alpha = 0.24f), radius = pulseR + 4.dp.toPx(), center = Offset(top.x, qy))
        drawCircle(GentleCoral, radius = 15.5.dp.toPx(), center = Offset(top.x, qy))
        drawCircle(Color.White, radius = 15.5.dp.toPx(), center = Offset(top.x, qy), style = Stroke(2.dp.toPx()))
        drawLabel(v.missingLabel, top.x, qy, 17.sp.toPx(), android.graphics.Color.WHITE)
    }

    fun DrawScope.drawLineGraph(
        v: QuestionVisual.LineGraphDiagram,
        ink: Color,
        pondPhase: Float = 0f
    ) {
        with(RulerAndMeasureVisualRenderers) {
            drawPondDiagramAmbiance(pondPhase, tint = SkyCerulean, intensity = 0.65f)
        }
        val leftPad = 32.dp.toPx()
        val bottomPad = 24.dp.toPx()
        val topPad = 22.dp.toPx()
        val chartW = size.width - leftPad - 12.dp.toPx()
        val chartH = size.height - topPad - bottomPad

        drawLabel(v.title, size.width / 2f, 9.dp.toPx(), 13.5.sp.toPx(), ink.toArgbInt())
        drawRoundRect(
            color = Color.White.copy(alpha = 0.58f),
            topLeft = Offset(leftPad, topPad),
            size = Size(chartW, chartH),
            cornerRadius = CornerRadius(6.dp.toPx())
        )

        var tick = 0
        val axisPx = 11.5.sp.toPx()
        while (tick <= v.maxY) {
            val ratio = tick.toFloat() / v.maxY.toFloat()
            val y = topPad + chartH * (1f - ratio)
            drawLine(ink.copy(alpha = 0.18f), Offset(leftPad, y), Offset(leftPad + chartW, y), 1.dp.toPx())
            drawLabel(tick.toString(), leftPad - 14.dp.toPx(), y, axisPx, ink.toArgbInt(), bold = false)
            if (v.stepY >= 2 && tick + v.stepY / 2 < v.maxY) {
                val halfRatio = (tick + v.stepY / 2f) / v.maxY.toFloat()
                val halfY = topPad + chartH * (1f - halfRatio)
                drawLine(ink.copy(alpha = 0.08f), Offset(leftPad, halfY), Offset(leftPad + chartW, halfY), 0.8.dp.toPx())
            }
            tick += v.stepY
        }

        val count = v.yValues.size.coerceAtLeast(2)
        val stepX = chartW / (count - 1)
        val pts = v.yValues.mapIndexed { i, yVal ->
            val x = leftPad + i * stepX
            val y = topPad + chartH * (1f - (yVal.toFloat() / v.maxY.toFloat()).coerceIn(0f, 1f))
            Offset(x, y)
        }

        // Translucent pond-lagoon area gradient beneath the line graph
        val areaPath = Path().apply {
            moveTo(pts.first().x, topPad + chartH)
            pts.forEach { lineTo(it.x, it.y) }
            lineTo(pts.last().x, topPad + chartH)
            close()
        }
        drawPath(
            areaPath,
            Brush.verticalGradient(
                colors = listOf(SkyCerulean.copy(alpha = 0.28f), PondLilyBright.copy(alpha = 0.05f)),
                startY = topPad,
                endY = topPad + chartH
            )
        )

        for (i in 0 until pts.size - 1) {
            drawLine(SkyCerulean, pts[i], pts[i + 1], strokeWidth = 3.2.dp.toPx(), cap = StrokeCap.Round)
        }
        pts.forEachIndexed { i, pt ->
            val pulse = 1f + 0.12f * sin(pondPhase * 1.5f + i * 0.7f)
            drawCircle(PondLilyBright.copy(alpha = 0.26f), radius = 7.5.dp.toPx() * pulse, center = pt)
            drawCircle(Color.White, radius = 5.5.dp.toPx(), center = pt)
            drawCircle(SproutEmerald, radius = 3.8.dp.toPx(), center = pt)
            drawLabel(v.xLabels.getOrElse(i) { "" }, pt.x, topPad + chartH + 14.dp.toPx(), 11.5.sp.toPx(), ink.toArgbInt())
        }
    }

    fun DrawScope.drawPieChart(
        v: QuestionVisual.PieChartDiagram,
        ink: Color,
        pondPhase: Float = 0f
    ) {
        with(RulerAndMeasureVisualRenderers) {
            drawPondDiagramAmbiance(pondPhase, tint = SproutEmerald, intensity = 0.7f)
        }
        drawLabel(v.title, size.width / 2f, 9.dp.toPx(), 13.5.sp.toPx(), ink.toArgbInt())
        val cx = size.width * 0.34f
        val cy = size.height * 0.57f
        val r = min(size.width * 0.28f, size.height * 0.38f)
        val total = v.sliceValues.sum().coerceAtLeast(1).toFloat()
        val colors = listOf(SproutEmerald, SkyCerulean, SunnyAmber, BerryPlum)

        // Soft cast shadow under pie disc
        drawCircle(PondDeep.copy(alpha = 0.14f), radius = r, center = Offset(cx + 2.dp.toPx(), cy + 3.dp.toPx()))

        var startAngle = -90f
        v.sliceValues.forEachIndexed { i, value ->
            val sweep = (value / total) * 360f
            val isHighlighted = i == v.highlightSliceIndex
            val midRad = Math.toRadians((startAngle + sweep / 2f).toDouble())
            val pop = if (isHighlighted) 6.dp.toPx() else 0f
            val ox = cx + (pop * cos(midRad)).toFloat()
            val oy = cy + (pop * sin(midRad)).toFloat()
            drawArc(colors[i % colors.size], startAngle, sweep, true, Offset(ox - r, oy - r), Size(r * 2, r * 2))
            drawArc(
                color = if (isHighlighted) FrogGold else Color.White,
                startAngle = startAngle,
                sweepAngle = sweep,
                useCenter = true,
                topLeft = Offset(ox - r, oy - r),
                size = Size(r * 2, r * 2),
                style = Stroke(if (isHighlighted) 3.4.dp.toPx() else 2.2.dp.toPx())
            )
            if (v.showPercentLabels && sweep >= 34f) {
                val pct = kotlin.math.round((value / total) * 100f).toInt()
                val lx = ox + (r * 0.58f * cos(midRad)).toFloat()
                val ly = oy + (r * 0.58f * sin(midRad)).toFloat()
                drawLabel("$pct%", lx, ly, 11.5.sp.toPx(), android.graphics.Color.WHITE)
            }
            startAngle += sweep
        }
        // Subtle glossy sheen across top-left of pie + tiny lotus hub center
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.26f), Color.Transparent),
                center = Offset(cx - r * 0.25f, cy - r * 0.25f),
                radius = r * 0.95f
            ),
            radius = r,
            center = Offset(cx, cy)
        )
        drawCircle(Color.White, radius = 4.dp.toPx(), center = Offset(cx, cy))

        val legendX = size.width * 0.62f
        var ly = size.height * 0.32f
        val stepY = (size.height * 0.62f) / v.sliceLabels.size.coerceAtLeast(1)
        val labelPx = 13.sp.toPx()
        v.sliceLabels.forEachIndexed { i, label ->
            val col = colors[i % colors.size]
            drawCircle(col.copy(alpha = 0.22f), radius = 8.dp.toPx(), center = Offset(legendX, ly))
            drawCircle(col, radius = 5.5.dp.toPx(), center = Offset(legendX, ly))
            val paint = android.graphics.Paint().apply {
                color = ink.toArgbInt()
                textSize = labelPx
                textAlign = android.graphics.Paint.Align.LEFT
                isAntiAlias = true
                typeface = android.graphics.Typeface.DEFAULT_BOLD
            }
            val baseline = ly - (paint.descent() + paint.ascent()) / 2f
            drawContext.canvas.nativeCanvas.drawText(label, legendX + 13.dp.toPx(), baseline, paint)
            ly += stepY
        }
    }

    fun DrawScope.drawTimetable(
        v: QuestionVisual.TimetableDiagram,
        ink: Color,
        pondPhase: Float = 0f
    ) {
        with(RulerAndMeasureVisualRenderers) {
            drawPondDiagramAmbiance(pondPhase, tint = SkyCerulean, intensity = 0.65f)
        }
        val cardW = size.width * 0.96f
        val cardH = size.height * 0.94f
        val left = (size.width - cardW) / 2f
        val top = (size.height - cardH) / 2f
        val totalRows = v.rows.size + 1
        val rowH = cardH / totalRows
        val colW = cardW / v.columns.size.coerceAtLeast(1)
        val corner = 10.dp.toPx()

        drawRoundRect(
            color = PondDeep.copy(alpha = 0.14f),
            topLeft = Offset(left + 2.dp.toPx(), top + 3.dp.toPx()),
            size = Size(cardW, cardH),
            cornerRadius = CornerRadius(corner)
        )
        drawRoundRect(Color.White, Offset(left, top), Size(cardW, cardH), CornerRadius(corner))
        // Lagoon-to-emerald gradient header banner
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(SkyCerulean, SproutEmerald), startX = left, endX = left + cardW),
            topLeft = Offset(left, top),
            size = Size(cardW, rowH),
            cornerRadius = CornerRadius(corner)
        )
        val headerPx = 12.5.sp.toPx()
        v.columns.forEachIndexed { c, col ->
            drawLabel(col, left + c * colW + colW / 2f, top + rowH / 2f, headerPx, android.graphics.Color.WHITE)
        }

        val tableInk = InkCharcoal
        val cellPx = 12.sp.toPx()
        val hiAlpha = 0.20f + 0.08f * sin(pondPhase * 2f)
        v.rows.forEachIndexed { r, row ->
            val ry = top + (r + 1) * rowH
            val bg = when {
                r == v.highlightRow -> FrogGold.copy(alpha = hiAlpha)
                r % 2 == 1 -> SkyCerulean.copy(alpha = 0.07f)
                else -> Color.Transparent
            }
            if (bg != Color.Transparent) {
                drawRect(bg, Offset(left, ry), Size(cardW, rowH))
            }
            if (r == v.highlightRow) {
                drawRect(SunnyAmber, Offset(left, ry), Size(4.dp.toPx(), rowH))
            }
            drawLine(tableInk.copy(alpha = 0.10f), Offset(left, ry), Offset(left + cardW, ry), 0.9.dp.toPx())
            row.forEachIndexed { c, cell ->
                val isIntersect = r == v.highlightRow && c == v.highlightCol
                val isHiCol = c == v.highlightCol && v.highlightCol >= 0
                if (isHiCol) {
                    drawRect(
                        color = if (isIntersect) SunnyAmber.copy(alpha = 0.38f) else SkyCerulean.copy(alpha = 0.12f),
                        topLeft = Offset(left + c * colW, ry),
                        size = Size(colW, rowH)
                    )
                }
                if (cell.trim() == "?") {
                    drawRoundRect(
                        color = GentleCoral,
                        topLeft = Offset(left + c * colW + 6.dp.toPx(), ry + 4.dp.toPx()),
                        size = Size((colW - 12.dp.toPx()).coerceAtLeast(16.dp.toPx()), (rowH - 8.dp.toPx()).coerceAtLeast(16.dp.toPx())),
                        cornerRadius = CornerRadius(6.dp.toPx())
                    )
                    drawLabel("?", left + c * colW + colW / 2f, ry + rowH / 2f, cellPx + 2f, android.graphics.Color.WHITE, bold = true)
                } else {
                    drawLabel(cell, left + c * colW + colW / 2f, ry + rowH / 2f, cellPx, tableInk.toArgbInt(), bold = c == 0 || isIntersect)
                }
            }
        }
        // Subtle vertical column separators
        for (c in 1 until v.columns.size) {
            val cx = left + c * colW
            drawLine(tableInk.copy(alpha = 0.10f), Offset(cx, top + rowH), Offset(cx, top + cardH), 0.9.dp.toPx())
        }
        drawRoundRect(PondDeep.copy(alpha = 0.28f), Offset(left, top), Size(cardW, cardH), CornerRadius(corner), style = Stroke(1.8.dp.toPx()))
    }
}
