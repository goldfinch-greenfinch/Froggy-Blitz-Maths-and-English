package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.QuestionVisual
import com.example.ui.theme.BerryPlum
import com.example.ui.theme.GentleCoral
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.SkyCerulean
import com.example.ui.theme.SproutEmerald
import com.example.ui.theme.SunnyAmber
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Custom Jetpack Compose Canvas renderers for the 10 full-curriculum visual diagrams:
 * Calendar, Compass Rose, Sequence Tiles, Square Grids, Isometric Cuboid Volume,
 * Circle Radius/Diameter, Triangle Angles, Line Graph, Pie Chart, and Timetables.
 * All dimensions and text sizes use density-aware dp/sp units for crisp legibility.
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

    fun DrawScope.drawCalendar(v: QuestionVisual.CalendarDiagram, ink: Color) {
        val cardW = (size.width * 0.94f).coerceAtMost(320.dp.toPx())
        val cardH = size.height * 0.94f
        val left = (size.width - cardW) / 2f
        val top = (size.height - cardH) / 2f
        val headerH = cardH * 0.21f
        val corner = 10.dp.toPx()

        drawRoundRect(Color.White, Offset(left, top), Size(cardW, cardH), CornerRadius(corner))
        drawRoundRect(SproutEmerald, Offset(left, top), Size(cardW, headerH), CornerRadius(corner))
        drawLabel(v.monthName, left + cardW / 2f, top + headerH / 2f, headerH * 0.56f, android.graphics.Color.WHITE)

        val headers = listOf("M", "T", "W", "T", "F", "S", "S")
        val colW = cardW / 7f
        val dowY = top + headerH + cardH * 0.09f
        headers.forEachIndexed { idx, d ->
            drawLabel(d, left + idx * colW + colW / 2f, dowY, 12.sp.toPx(), SkyCerulean.toArgbInt())
        }

        val gridTop = top + headerH + cardH * 0.17f
        val totalSlots = v.startWeekdayIndex + v.daysInMonth
        val rows = ((totalSlots + 6) / 7).coerceAtLeast(5)
        val rowH = (top + cardH - gridTop - 4.dp.toPx()) / rows

        val cardInk = InkCharcoal
        val dayTextPx = min(12.5.sp.toPx(), rowH * 0.68f)
        for (day in 1..v.daysInMonth) {
            val slot = v.startWeekdayIndex + day - 1
            val r = slot / 7
            val c = slot % 7
            val cx = left + c * colW + colW / 2f
            val cy = gridTop + r * rowH + rowH / 2f
            if (day == v.highlightDay) {
                drawCircle(SunnyAmber, radius = min(colW, rowH) * 0.45f, center = Offset(cx, cy))
                drawLabel(day.toString(), cx, cy, dayTextPx, android.graphics.Color.WHITE)
            } else {
                drawLabel(day.toString(), cx, cy, dayTextPx, cardInk.toArgbInt(), bold = false)
            }
        }
        drawRoundRect(cardInk.copy(alpha = 0.25f), Offset(left, top), Size(cardW, cardH), CornerRadius(corner), style = Stroke(1.8.dp.toPx()))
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

    fun DrawScope.drawCompass(v: QuestionVisual.CompassDiagram, ink: Color) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = min(size.width, size.height) * 0.46f
        val dialInk = InkCharcoal

        drawCircle(Color.White, radius = r, center = Offset(cx, cy))
        drawCircle(SkyCerulean, radius = r, center = Offset(cx, cy), style = Stroke(3.5.dp.toPx()))

        val points = if (v.showEightPoints) {
            listOf(0 to "N", 45 to "NE", 90 to "E", 135 to "SE", 180 to "S", 225 to "SW", 270 to "W", 315 to "NW")
        } else {
            listOf(0 to "N", 90 to "E", 180 to "S", 270 to "W")
        }

        for ((deg, label) in points) {
            val rad = Math.toRadians(deg - 90.0)
            val isMain = deg % 90 == 0
            drawLine(
                color = dialInk.copy(alpha = if (isMain) 0.24f else 0.14f),
                start = Offset(cx, cy),
                end = Offset(cx + (r * 0.58f * cos(rad)).toFloat(), cy + (r * 0.58f * sin(rad)).toFloat()),
                strokeWidth = if (isMain) 1.6.dp.toPx() else 1.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = if (deg == 0) GentleCoral else dialInk.copy(alpha = if (isMain) 0.55f else 0.30f),
                start = Offset(cx + (r * 0.90f * cos(rad)).toFloat(), cy + (r * 0.90f * sin(rad)).toFloat()),
                end = Offset(cx + (r * 0.97f * cos(rad)).toFloat(), cy + (r * 0.97f * sin(rad)).toFloat()),
                strokeWidth = if (isMain) 2.dp.toPx() else 1.2.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLabel(
                text = label,
                x = cx + (r * 0.76f * cos(rad)).toFloat(),
                y = cy + (r * 0.76f * sin(rad)).toFloat(),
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
                color = SproutEmerald.copy(alpha = 0.22f),
                startAngle = startAngleDeg,
                sweepAngle = v.turnDeg.toFloat(),
                useCenter = true,
                topLeft = Offset(cx - wedgeR, cy - wedgeR),
                size = Size(wedgeR * 2, wedgeR * 2)
            )

            if (v.turnDeg % 360 != 0) {
                val endRayRad = Math.toRadians((v.startDirectionDeg + v.turnDeg) - 90.0)
                drawLine(
                    color = SproutEmerald.copy(alpha = 0.85f),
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

        val startRad = Math.toRadians(v.startDirectionDeg - 90.0)
        val shaftEndX = cx + (r * 0.46f * cos(startRad)).toFloat()
        val shaftEndY = cy + (r * 0.46f * sin(startRad)).toFloat()
        val arrowTipX = cx + (r * 0.58f * cos(startRad)).toFloat()
        val arrowTipY = cy + (r * 0.58f * sin(startRad)).toFloat()
        drawLine(GentleCoral, Offset(cx, cy), Offset(shaftEndX, shaftEndY), strokeWidth = 3.5.dp.toPx(), cap = StrokeCap.Round)
        drawArrowHead(
            tipX = arrowTipX,
            tipY = arrowTipY,
            directionRad = startRad,
            headLen = r * 0.16f,
            color = GentleCoral
        )
        drawCircle(dialInk, radius = 4.5.dp.toPx(), center = Offset(cx, cy))
        drawCircle(Color.White, radius = 1.8.dp.toPx(), center = Offset(cx, cy))
    }

    /**
     * Spacious, frog-hop sequence stepping tiles using full available width & density-scaled typography
     * so every tile and the glowing missing "?" spot are huge and effortlessly readable.
     */
    fun DrawScope.drawSequenceTiles(v: QuestionVisual.SequenceTilesDiagram, ink: Color) {
        val count = v.items.size.coerceAtLeast(1)
        val padX = 6.dp.toPx()
        val gap = 8.dp.toPx()
        val tileW = ((size.width - padX * 2f - gap * (count - 1)) / count)
            .coerceAtLeast(38.dp.toPx())
        val tileH = (size.height * 0.50f).coerceIn(58.dp.toPx(), 84.dp.toPx())
        val totalW = tileW * count + gap * (count - 1)
        val startX = (size.width - totalW) / 2f
        val topY = size.height * 0.58f - tileH / 2f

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
                color = if (touchesMissing) SunnyAmber.copy(alpha = 0.85f) else SproutEmerald.copy(alpha = 0.55f),
                startAngle = 195f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(fromCx, topY - arcH),
                size = Size(toCx - fromCx, arcH * 1.45f),
                style = Stroke(2.8.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        v.items.forEachIndexed { idx, label ->
            val x = startX + idx * (tileW + gap)
            val isMissing = idx == v.highlightIndex
            if (isMissing) {
                val extraH = 8.dp.toPx()
                val mTop = topY - extraH / 2f
                val mHeight = tileH + extraH
                val glowPad = 4.dp.toPx()
                drawRoundRect(
                    color = SunnyAmber.copy(alpha = 0.28f),
                    topLeft = Offset(x - glowPad, mTop - glowPad),
                    size = Size(tileW + glowPad * 2f, mHeight + glowPad * 2f),
                    cornerRadius = CornerRadius(17.dp.toPx())
                )
                drawRoundRect(
                    color = SunnyAmber,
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
                    color = Color.White,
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
                val midY = topY + tileH / 2f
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

    fun DrawScope.drawSquareGrid(v: QuestionVisual.SquareGridDiagram, ink: Color) {
        val n = v.sideLength.coerceIn(2, 8)
        val gridSize = min(size.width, size.height) * 0.70f
        val left = (size.width - gridSize) / 2f
        val top = (size.height - gridSize) / 2f + 8.dp.toPx()
        val cell = gridSize / n

        for (r in 0 until n) {
            for (c in 0 until n) {
                drawRect(SproutEmerald.copy(alpha = 0.30f), Offset(left + c * cell, top + r * cell), Size(cell, cell))
                drawRect(SproutEmerald, Offset(left + c * cell, top + r * cell), Size(cell, cell), style = Stroke(1.5.dp.toPx()))
            }
        }
        val labelPx = 16.sp.toPx()
        drawLabel("$n", left + gridSize / 2f, top - 12.dp.toPx(), labelPx, ink.toArgbInt())
        drawLabel("$n", left - 16.dp.toPx(), top + gridSize / 2f, labelPx, ink.toArgbInt())
    }

    fun DrawScope.drawCuboidVolume(v: QuestionVisual.CuboidVolumeDiagram, ink: Color) {
        val cx = size.width / 2f
        val cy = size.height * 0.56f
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
            val w = min(size.width * 0.42f, 130.dp.toPx())
            val h = min(size.height * 0.46f, 84.dp.toPx())
            val dx = w * 0.38f
            val dy = -h * 0.35f
            val x0 = cx - w / 2f - dx * 0.35f
            val y0 = cy - h / 2f - dy * 0.35f

            drawRect(SkyCerulean.copy(alpha = 0.24f), Offset(x0, y0), Size(w, h))
            val topFace = Path().apply {
                moveTo(x0, y0); lineTo(x0 + dx, y0 + dy); lineTo(x0 + w + dx, y0 + dy); lineTo(x0 + w, y0); close()
            }
            val rightFace = Path().apply {
                moveTo(x0 + w, y0); lineTo(x0 + w + dx, y0 + dy); lineTo(x0 + w + dx, y0 + h + dy); lineTo(x0 + w, y0 + h); close()
            }
            drawPath(topFace, SkyCerulean.copy(alpha = 0.14f))
            drawPath(rightFace, SkyCerulean.copy(alpha = 0.42f))
            val outlineW = 2.2.dp.toPx()
            drawRect(ink, Offset(x0, y0), Size(w, h), style = Stroke(outlineW))
            drawPath(topFace, ink, style = Stroke(outlineW))
            drawPath(rightFace, ink, style = Stroke(outlineW))

            val labelPx = 14.sp.toPx()
            drawLabel("${v.length} cm", x0 + w / 2f, y0 + h + 16.dp.toPx(), labelPx, ink.toArgbInt())
            drawLabel("${v.width} cm", x0 + w + dx * 0.65f + 22.dp.toPx(), y0 + h + dy * 0.4f + 8.dp.toPx(), labelPx, ink.toArgbInt())
            val hLabel = if (v.hideHeightLabel) "? cm" else "${v.height} cm"
            val hColor = if (v.hideHeightLabel) GentleCoral.toArgbInt() else ink.toArgbInt()
            drawLabel(hLabel, x0 - 26.dp.toPx(), y0 + h / 2f, if (v.hideHeightLabel) 16.sp.toPx() else labelPx, hColor)
        }
    }

    private fun DrawScope.drawUnitCube(x: Float, y: Float, u: Float, dx: Float, dy: Float, ink: Color) {
        drawRect(SunnyAmber.copy(alpha = 0.65f), Offset(x, y), Size(u, u))
        val top = Path().apply {
            moveTo(x, y); lineTo(x + dx, y + dy); lineTo(x + u + dx, y + dy); lineTo(x + u, y); close()
        }
        val right = Path().apply {
            moveTo(x + u, y); lineTo(x + u + dx, y + dy); lineTo(x + u + dx, y + u + dy); lineTo(x + u, y + u); close()
        }
        drawPath(top, SunnyAmber.copy(alpha = 0.40f))
        drawPath(right, SunnyAmber.copy(alpha = 0.88f))
        val strokeW = 1.4.dp.toPx()
        drawRect(ink.copy(alpha = 0.7f), Offset(x, y), Size(u, u), style = Stroke(strokeW))
        drawPath(top, ink.copy(alpha = 0.7f), style = Stroke(strokeW))
        drawPath(right, ink.copy(alpha = 0.7f), style = Stroke(strokeW))
    }

    fun DrawScope.drawCircleMeasure(v: QuestionVisual.CircleMeasureDiagram, ink: Color) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = min(size.width, size.height) * 0.42f
        drawCircle(SkyCerulean.copy(alpha = 0.16f), radius = r, center = Offset(cx, cy))
        drawCircle(SkyCerulean, radius = r, center = Offset(cx, cy), style = Stroke(3.dp.toPx()))
        drawCircle(ink, radius = 3.5.dp.toPx(), center = Offset(cx, cy))

        val labelPx = 16.sp.toPx()
        if (v.showDiameter) {
            drawLine(SproutEmerald, Offset(cx - r, cy), Offset(cx + r, cy), strokeWidth = 3.2.dp.toPx(), cap = StrokeCap.Round)
            drawLabel("${v.valueCm} cm", cx, cy - 16.dp.toPx(), labelPx, SproutEmerald.toArgbInt())
        } else {
            drawLine(GentleCoral, Offset(cx, cy), Offset(cx + r, cy), strokeWidth = 3.2.dp.toPx(), cap = StrokeCap.Round)
            drawLabel("${v.valueCm} cm", cx + r / 2f, cy - 16.dp.toPx(), labelPx, GentleCoral.toArgbInt())
        }
    }

    fun DrawScope.drawTriangleAngles(v: QuestionVisual.TriangleAnglesDiagram, ink: Color) {
        val top = Offset(size.width * 0.50f, size.height * 0.12f)
        val left = Offset(size.width * 0.16f, size.height * 0.86f)
        val right = Offset(size.width * 0.84f, size.height * 0.86f)
        val path = Path().apply {
            moveTo(top.x, top.y); lineTo(left.x, left.y); lineTo(right.x, right.y); close()
        }
        drawPath(path, SkyCerulean.copy(alpha = 0.16f))
        drawPath(path, SkyCerulean, style = Stroke(3.dp.toPx()))

        val labelPx = 15.sp.toPx()
        drawLabel("${v.angleA}°", left.x + 34.dp.toPx(), left.y - 14.dp.toPx(), labelPx, ink.toArgbInt())
        drawLabel("${v.angleB}°", right.x - 34.dp.toPx(), right.y - 14.dp.toPx(), labelPx, ink.toArgbInt())
        val qy = top.y + 34.dp.toPx()
        drawCircle(GentleCoral, radius = 15.dp.toPx(), center = Offset(top.x, qy))
        drawLabel(v.missingLabel, top.x, qy, 17.sp.toPx(), android.graphics.Color.WHITE)
    }

    fun DrawScope.drawLineGraph(v: QuestionVisual.LineGraphDiagram, ink: Color) {
        val leftPad = 32.dp.toPx()
        val bottomPad = 24.dp.toPx()
        val topPad = 20.dp.toPx()
        val chartW = size.width - leftPad - 12.dp.toPx()
        val chartH = size.height - topPad - bottomPad

        drawLabel(v.title, size.width / 2f, 9.dp.toPx(), 13.sp.toPx(), ink.toArgbInt())

        var tick = 0
        val axisPx = 11.sp.toPx()
        while (tick <= v.maxY) {
            val ratio = tick.toFloat() / v.maxY.toFloat()
            val y = topPad + chartH * (1f - ratio)
            drawLine(ink.copy(alpha = 0.15f), Offset(leftPad, y), Offset(leftPad + chartW, y), 1.dp.toPx())
            drawLabel(tick.toString(), leftPad - 14.dp.toPx(), y, axisPx, ink.toArgbInt(), bold = false)
            tick += v.stepY
        }

        val count = v.yValues.size.coerceAtLeast(2)
        val stepX = chartW / (count - 1)
        val pts = v.yValues.mapIndexed { i, yVal ->
            val x = leftPad + i * stepX
            val y = topPad + chartH * (1f - (yVal.toFloat() / v.maxY.toFloat()).coerceIn(0f, 1f))
            Offset(x, y)
        }
        for (i in 0 until pts.size - 1) {
            drawLine(SkyCerulean, pts[i], pts[i + 1], strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
        }
        pts.forEachIndexed { i, pt ->
            drawCircle(Color.White, radius = 5.5.dp.toPx(), center = pt)
            drawCircle(SproutEmerald, radius = 3.8.dp.toPx(), center = pt)
            drawLabel(v.xLabels.getOrElse(i) { "" }, pt.x, topPad + chartH + 14.dp.toPx(), 11.sp.toPx(), ink.toArgbInt())
        }
    }

    fun DrawScope.drawPieChart(v: QuestionVisual.PieChartDiagram, ink: Color) {
        drawLabel(v.title, size.width / 2f, 9.dp.toPx(), 13.sp.toPx(), ink.toArgbInt())
        val cx = size.width * 0.34f
        val cy = size.height * 0.57f
        val r = min(size.width * 0.28f, size.height * 0.38f)
        val total = v.sliceValues.sum().coerceAtLeast(1).toFloat()
        val colors = listOf(SproutEmerald, SkyCerulean, SunnyAmber, BerryPlum)

        var startAngle = -90f
        v.sliceValues.forEachIndexed { i, value ->
            val sweep = (value / total) * 360f
            drawArc(colors[i % colors.size], startAngle, sweep, true, Offset(cx - r, cy - r), Size(r * 2, r * 2))
            drawArc(Color.White, startAngle, sweep, true, Offset(cx - r, cy - r), Size(r * 2, r * 2), style = Stroke(2.dp.toPx()))
            startAngle += sweep
        }

        val legendX = size.width * 0.63f
        var ly = size.height * 0.32f
        val stepY = (size.height * 0.62f) / v.sliceLabels.size.coerceAtLeast(1)
        val labelPx = 13.sp.toPx()
        v.sliceLabels.forEachIndexed { i, label ->
            drawCircle(colors[i % colors.size], radius = 5.5.dp.toPx(), center = Offset(legendX, ly))
            val paint = android.graphics.Paint().apply {
                color = ink.toArgbInt()
                textSize = labelPx
                textAlign = android.graphics.Paint.Align.LEFT
                isAntiAlias = true
                typeface = android.graphics.Typeface.DEFAULT_BOLD
            }
            val baseline = ly - (paint.descent() + paint.ascent()) / 2f
            drawContext.canvas.nativeCanvas.drawText(label, legendX + 12.dp.toPx(), baseline, paint)
            ly += stepY
        }
    }

    fun DrawScope.drawTimetable(v: QuestionVisual.TimetableDiagram, ink: Color) {
        val cardW = size.width * 0.96f
        val cardH = size.height * 0.94f
        val left = (size.width - cardW) / 2f
        val top = (size.height - cardH) / 2f
        val totalRows = v.rows.size + 1
        val rowH = cardH / totalRows
        val colW = cardW / v.columns.size.coerceAtLeast(1)
        val corner = 8.dp.toPx()

        drawRoundRect(Color.White, Offset(left, top), Size(cardW, cardH), CornerRadius(corner))
        drawRoundRect(SkyCerulean, Offset(left, top), Size(cardW, rowH), CornerRadius(corner))
        val headerPx = 12.sp.toPx()
        v.columns.forEachIndexed { c, col ->
            drawLabel(col, left + c * colW + colW / 2f, top + rowH / 2f, headerPx, android.graphics.Color.WHITE)
        }

        val tableInk = InkCharcoal
        val cellPx = 12.sp.toPx()
        v.rows.forEachIndexed { r, row ->
            val ry = top + (r + 1) * rowH
            val bg = when {
                r == v.highlightRow -> SunnyAmber.copy(alpha = 0.22f)
                r % 2 == 1 -> SkyCerulean.copy(alpha = 0.06f)
                else -> Color.Transparent
            }
            if (bg != Color.Transparent) {
                drawRect(bg, Offset(left, ry), Size(cardW, rowH))
            }
            row.forEachIndexed { c, cell ->
                drawLabel(cell, left + c * colW + colW / 2f, ry + rowH / 2f, cellPx, tableInk.toArgbInt(), bold = c == 0)
            }
        }
        drawRoundRect(tableInk.copy(alpha = 0.25f), Offset(left, top), Size(cardW, cardH), CornerRadius(corner), style = Stroke(1.8.dp.toPx()))
    }
}
