package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.QuestionVisual
import com.example.domain.model.ShapeType
import com.example.domain.model.Solid3DType
import com.example.ui.theme.BerryPlum
import com.example.ui.theme.GentleCoral
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.SkyCerulean
import com.example.ui.theme.SproutEmerald
import com.example.ui.theme.SunnyAmber
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Custom Jetpack Compose Canvas renderers for the 6 extended UK Primary
 * visual diagrams: Doubles Mirror, Dial Scales, Symmetry, 3D Solids,
 * Thermometer, and Coordinate Grids.
 */
object ExtendedVisualRenderers {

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

    fun DrawScope.drawDoublesMirror(
        v: QuestionVisual.DoublesMirrorDiagram,
        ink: Color,
        pondPhase: Float = 0f
    ) {
        val midX = size.width / 2f
        val dash = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 6.dp.toPx()), 0f)
        drawLine(
            color = SkyCerulean.copy(alpha = 0.7f),
            start = Offset(midX, 8.dp.toPx()),
            end = Offset(midX, size.height - 8.dp.toPx()),
            strokeWidth = 2.5.dp.toPx(),
            pathEffect = dash,
            cap = StrokeCap.Round
        )

        val count = v.countPerSide.coerceIn(1, 6)
        val cols = if (count <= 3) count else 3
        val rows = (count + cols - 1) / cols
        val halfW = size.width * 0.44f
        val radius = min(halfW / (cols * 2.55f), size.height / (rows * 2.7f))
            .coerceIn(11.dp.toPx(), 21.dp.toPx())
        val gap = radius * 2.45f

        fun drawLilyGroup(centerX: Float, primaryGreen: Color, alpha: Float, indexOffset: Int, showBlossom: Boolean) {
            val startX = centerX - ((cols - 1) * gap) / 2f
            val startY = (size.height - (rows - 1) * gap) / 2f - (if (v.isHalving) 8.dp.toPx() else 0f)
            for (i in 0 until count) {
                val r = i / cols
                val c = i % cols
                val cx = startX + c * gap
                val cy = startY + r * gap
                drawCountingLilyPad(
                    center = Offset(cx, cy),
                    radius = radius,
                    primaryGreen = primaryGreen,
                    phase = pondPhase,
                    index = indexOffset + i,
                    hasBlossom = showBlossom && i == 0,
                    alpha = alpha
                )
            }
        }

        drawLilyGroup(
            centerX = size.width * 0.25f,
            primaryGreen = SproutEmerald,
            alpha = 1f,
            indexOffset = 0,
            showBlossom = true
        )
        drawLilyGroup(
            centerX = size.width * 0.75f,
            primaryGreen = if (v.isHalving) SproutEmerald else Color(0xFF84CC16),
            alpha = if (v.isHalving) 0.36f else 1f,
            indexOffset = count,
            showBlossom = !v.isHalving
        )
        if (v.isHalving) {
            drawLabel("1 half", size.width * 0.25f, size.height - 8.dp.toPx(), 15.sp.toPx(), ink.toArgbInt())
        }
    }

    fun DrawScope.drawDialScale(v: QuestionVisual.DialScaleDiagram, ink: Color) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = min(size.width, size.height) * 0.46f
        val dialInk = InkCharcoal

        drawCircle(Color.White, radius = r, center = Offset(cx, cy))
        drawCircle(SkyCerulean, radius = r, center = Offset(cx, cy), style = Stroke(4.dp.toPx()))

        val totalSteps = (v.maxGrams / v.stepGrams).coerceAtLeast(4)
        for (i in 0 until totalSteps) {
            val grams = i * v.stepGrams
            val angleDeg = (grams.toDouble() / v.maxGrams.toDouble()) * 360.0 - 90.0
            val rad = Math.toRadians(angleDeg)
            val isMajor = (grams % 100 == 0) || totalSteps <= 10
            val inner = r * (if (isMajor) 0.80f else 0.88f)
            val outer = r * 0.96f
            drawLine(
                color = if (isMajor) dialInk else dialInk.copy(alpha = 0.45f),
                start = Offset(cx + (inner * cos(rad)).toFloat(), cy + (inner * sin(rad)).toFloat()),
                end = Offset(cx + (outer * cos(rad)).toFloat(), cy + (outer * sin(rad)).toFloat()),
                strokeWidth = if (isMajor) 2.2.dp.toPx() else 1.2.dp.toPx(),
                cap = StrokeCap.Round
            )
            if (isMajor && (totalSteps <= 10 || grams % 100 == 0)) {
                val tx = cx + (r * 0.64f * cos(rad)).toFloat()
                val ty = cy + (r * 0.64f * sin(rad)).toFloat()
                drawLabel("${grams}g", tx, ty, r * 0.17f, dialInk.toArgbInt())
            }
        }

        val pointerAngle = Math.toRadians((v.pointerGrams.toDouble() / v.maxGrams.toDouble()) * 360.0 - 90.0)
        drawLine(
            color = GentleCoral,
            start = Offset(cx, cy),
            end = Offset(cx + (r * 0.72f * cos(pointerAngle)).toFloat(), cy + (r * 0.72f * sin(pointerAngle)).toFloat()),
            strokeWidth = 3.5.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawCircle(dialInk, radius = 5.dp.toPx(), center = Offset(cx, cy))
    }

    fun DrawScope.drawSymmetry(v: QuestionVisual.SymmetryDiagram, ink: Color) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = min(size.width, size.height) * 0.36f
        val fill = BerryPlum.copy(alpha = 0.22f)
        val strokeW = 3.dp.toPx()

        when (v.shapeType) {
            ShapeType.RECTANGLE -> {
                val rw = r * 2.4f
                val rh = r * 1.45f
                drawRect(fill, Offset(cx - rw / 2f, cy - rh / 2f), Size(rw, rh))
                drawRect(BerryPlum, Offset(cx - rw / 2f, cy - rh / 2f), Size(rw, rh), style = Stroke(strokeW))
            }
            ShapeType.SQUARE -> {
                val s = r * 1.75f
                drawRect(fill, Offset(cx - s / 2f, cy - s / 2f), Size(s, s))
                drawRect(BerryPlum, Offset(cx - s / 2f, cy - s / 2f), Size(s, s), style = Stroke(strokeW))
            }
            else -> {
                val sides = v.shapeType.sides
                val path = Path()
                for (i in 0 until sides) {
                    val a = -PI / 2.0 + 2.0 * PI * i / sides
                    val px = cx + (r * cos(a)).toFloat()
                    val py = cy + (r * sin(a)).toFloat()
                    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                path.close()
                drawPath(path, fill)
                drawPath(path, BerryPlum, style = Stroke(strokeW))
            }
        }

        if (v.showMirrorLine) {
            val dash = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 6.dp.toPx()), 0f)
            if (v.isSymmetricLine) {
                drawLine(
                    color = SproutEmerald,
                    start = Offset(cx, cy - r * 1.25f),
                    end = Offset(cx, cy + r * 1.25f),
                    strokeWidth = 3.dp.toPx(),
                    pathEffect = dash,
                    cap = StrokeCap.Round
                )
            } else {
                val shiftX = r * 0.42f
                drawLine(
                    color = GentleCoral,
                    start = Offset(cx + shiftX - r * 0.25f, cy - r * 1.2f),
                    end = Offset(cx + shiftX + r * 0.35f, cy + r * 1.2f),
                    strokeWidth = 3.dp.toPx(),
                    pathEffect = dash,
                    cap = StrokeCap.Round
                )
            }
        }
    }

    fun DrawScope.drawSolid3D(v: QuestionVisual.Solid3DDiagram, ink: Color) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val u = min(size.width, size.height) * 0.26f
        val frontFill = SkyCerulean.copy(alpha = 0.24f)
        val sideFill = SkyCerulean.copy(alpha = 0.42f)
        val topFill = SkyCerulean.copy(alpha = 0.14f)
        val dash = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 5.dp.toPx()), 0f)
        val mainStroke = 2.4.dp.toPx()
        val backStroke = 1.6.dp.toPx()

        when (v.solidType) {
            Solid3DType.CUBE, Solid3DType.CUBOID -> {
                val w = if (v.solidType == Solid3DType.CUBOID) u * 2.1f else u * 1.45f
                val h = u * 1.35f
                val dx = u * 0.62f
                val dy = -u * 0.45f
                val x0 = cx - w / 2f - dx * 0.35f
                val y0 = cy - h / 2f - dy * 0.35f

                drawRect(frontFill, Offset(x0, y0), Size(w, h))
                val top = Path().apply {
                    moveTo(x0, y0)
                    lineTo(x0 + dx, y0 + dy)
                    lineTo(x0 + w + dx, y0 + dy)
                    lineTo(x0 + w, y0)
                    close()
                }
                drawPath(top, topFill)
                val right = Path().apply {
                    moveTo(x0 + w, y0)
                    lineTo(x0 + w + dx, y0 + dy)
                    lineTo(x0 + w + dx, y0 + h + dy)
                    lineTo(x0 + w, y0 + h)
                    close()
                }
                drawPath(right, sideFill)
                drawRect(ink, Offset(x0, y0), Size(w, h), style = Stroke(mainStroke))
                drawPath(top, ink, style = Stroke(mainStroke))
                drawPath(right, ink, style = Stroke(mainStroke))
                drawLine(ink.copy(alpha = 0.35f), Offset(x0 + dx, y0 + dy), Offset(x0 + dx, y0 + h + dy), backStroke, pathEffect = dash)
                drawLine(ink.copy(alpha = 0.35f), Offset(x0, y0 + h), Offset(x0 + dx, y0 + h + dy), backStroke, pathEffect = dash)
                drawLine(ink.copy(alpha = 0.35f), Offset(x0 + dx, y0 + h + dy), Offset(x0 + w + dx, y0 + h + dy), backStroke, pathEffect = dash)
            }
            Solid3DType.CYLINDER -> {
                val rw = u * 1.6f
                val rh = u * 2.0f
                val ovalH = u * 0.55f
                val left = cx - rw / 2f
                val topY = cy - rh / 2f
                drawRect(frontFill, Offset(left, topY + ovalH / 2f), Size(rw, rh - ovalH))
                drawOval(sideFill, Offset(left, topY + rh - ovalH), Size(rw, ovalH))
                drawOval(topFill, Offset(left, topY), Size(rw, ovalH))
                drawOval(ink, Offset(left, topY), Size(rw, ovalH), style = Stroke(mainStroke))
                drawLine(ink, Offset(left, topY + ovalH / 2f), Offset(left, topY + rh - ovalH / 2f), mainStroke)
                drawLine(ink, Offset(left + rw, topY + ovalH / 2f), Offset(left + rw, topY + rh - ovalH / 2f), mainStroke)
                drawArc(ink, 0f, 180f, false, Offset(left, topY + rh - ovalH), Size(rw, ovalH), style = Stroke(mainStroke))
                drawArc(ink.copy(alpha = 0.35f), 180f, 180f, false, Offset(left, topY + rh - ovalH), Size(rw, ovalH), style = Stroke(backStroke, pathEffect = dash))
            }
            Solid3DType.CONE -> {
                val rw = u * 1.8f
                val ovalH = u * 0.55f
                val apex = Offset(cx, cy - u * 1.25f)
                val baseY = cy + u * 0.95f
                val body = Path().apply {
                    moveTo(apex.x, apex.y)
                    lineTo(cx - rw / 2f, baseY)
                    lineTo(cx + rw / 2f, baseY)
                    close()
                }
                drawPath(body, frontFill)
                drawOval(sideFill, Offset(cx - rw / 2f, baseY - ovalH / 2f), Size(rw, ovalH))
                drawLine(ink, apex, Offset(cx - rw / 2f, baseY), mainStroke)
                drawLine(ink, apex, Offset(cx + rw / 2f, baseY), mainStroke)
                drawArc(ink, 0f, 180f, false, Offset(cx - rw / 2f, baseY - ovalH / 2f), Size(rw, ovalH), style = Stroke(mainStroke))
                drawArc(ink.copy(alpha = 0.35f), 180f, 180f, false, Offset(cx - rw / 2f, baseY - ovalH / 2f), Size(rw, ovalH), style = Stroke(backStroke, pathEffect = dash))
            }
            Solid3DType.SQUARE_PYRAMID -> {
                val apex = Offset(cx, cy - u * 1.2f)
                val fl = Offset(cx - u * 1.15f, cy + u * 0.95f)
                val fr = Offset(cx + u * 0.55f, cy + u * 1.05f)
                val br = Offset(cx + u * 1.25f, cy + u * 0.35f)
                val bl = Offset(cx - u * 0.45f, cy + u * 0.28f)
                val f1 = Path().apply { moveTo(apex.x, apex.y); lineTo(fl.x, fl.y); lineTo(fr.x, fr.y); close() }
                val f2 = Path().apply { moveTo(apex.x, apex.y); lineTo(fr.x, fr.y); lineTo(br.x, br.y); close() }
                drawPath(f1, frontFill)
                drawPath(f2, sideFill)
                drawPath(f1, ink, style = Stroke(mainStroke))
                drawPath(f2, ink, style = Stroke(mainStroke))
                drawLine(ink.copy(alpha = 0.35f), apex, bl, backStroke, pathEffect = dash)
                drawLine(ink.copy(alpha = 0.35f), fl, bl, backStroke, pathEffect = dash)
                drawLine(ink.copy(alpha = 0.35f), bl, br, backStroke, pathEffect = dash)
            }
            Solid3DType.TRIANGULAR_PRISM -> {
                val t1 = Offset(cx - u * 0.95f, cy - u * 0.85f)
                val l1 = Offset(cx - u * 1.55f, cy + u * 0.85f)
                val r1 = Offset(cx - u * 0.25f, cy + u * 0.85f)
                val dx = u * 1.65f
                val dy = -u * 0.32f
                val t2 = Offset(t1.x + dx, t1.y + dy)
                val l2 = Offset(l1.x + dx, l1.y + dy)
                val r2 = Offset(r1.x + dx, r1.y + dy)

                val frontTri = Path().apply { moveTo(t1.x, t1.y); lineTo(l1.x, l1.y); lineTo(r1.x, r1.y); close() }
                val sideQuad = Path().apply { moveTo(t1.x, t1.y); lineTo(t2.x, t2.y); lineTo(r2.x, r2.y); lineTo(r1.x, r1.y); close() }
                drawPath(frontTri, frontFill)
                drawPath(sideQuad, sideFill)
                drawPath(frontTri, ink, style = Stroke(mainStroke))
                drawPath(sideQuad, ink, style = Stroke(mainStroke))
                drawLine(ink.copy(alpha = 0.35f), l1, l2, backStroke, pathEffect = dash)
                drawLine(ink.copy(alpha = 0.35f), t2, l2, backStroke, pathEffect = dash)
                drawLine(ink.copy(alpha = 0.35f), l2, r2, backStroke, pathEffect = dash)
            }
        }
    }

    fun DrawScope.drawThermometer(v: QuestionVisual.ThermometerDiagram, ink: Color) {
        val cx = size.width * 0.42f
        val tubeW = 18.dp.toPx()
        val topY = 10.dp.toPx()
        val bulbR = 16.dp.toPx()
        val bottomY = size.height - bulbR * 2f - 2.dp.toPx()
        val tubeH = bottomY - topY

        drawRoundRect(Color.White, Offset(cx - tubeW / 2f, topY), Size(tubeW, tubeH + bulbR), CornerRadius(9.dp.toPx()))
        drawRoundRect(ink.copy(alpha = 0.6f), Offset(cx - tubeW / 2f, topY), Size(tubeW, tubeH + bulbR), CornerRadius(9.dp.toPx()), style = Stroke(2.dp.toPx()))

        val range = (v.maxTemp - v.minTemp).coerceAtLeast(1).toFloat()
        val ratio = ((v.currentTemp - v.minTemp) / range).coerceIn(0f, 1f)
        val fillTopY = bottomY - tubeH * ratio

        drawRoundRect(
            color = GentleCoral,
            topLeft = Offset(cx - tubeW * 0.32f, fillTopY),
            size = Size(tubeW * 0.64f, (bottomY - fillTopY) + bulbR),
            cornerRadius = CornerRadius(6.dp.toPx())
        )
        drawCircle(GentleCoral, radius = bulbR, center = Offset(cx, bottomY + bulbR * 0.85f))
        drawCircle(ink.copy(alpha = 0.6f), radius = bulbR, center = Offset(cx, bottomY + bulbR * 0.85f), style = Stroke(2.dp.toPx()))

        for (t in v.minTemp..v.maxTemp) {
            val rTick = (t - v.minTemp) / range
            val y = bottomY - tubeH * rTick
            val isMajor = t % 5 == 0
            val isZero = t == 0
            val tickLen = if (isZero) 18.dp.toPx() else if (isMajor) 14.dp.toPx() else 7.dp.toPx()
            drawLine(
                color = if (isZero) SkyCerulean else ink,
                start = Offset(cx + tubeW / 2f + 3.dp.toPx(), y),
                end = Offset(cx + tubeW / 2f + 3.dp.toPx() + tickLen, y),
                strokeWidth = if (isZero) 2.5.dp.toPx() else if (isMajor) 1.6.dp.toPx() else 1.dp.toPx()
            )
            if (isMajor) {
                drawLabel(
                    text = "${t}°C",
                    x = cx + tubeW / 2f + 44.dp.toPx(),
                    y = y,
                    textSizePx = if (isZero) 14.sp.toPx() else 12.sp.toPx(),
                    colorInt = if (isZero) SkyCerulean.toArgbInt() else ink.toArgbInt()
                )
            }
        }
    }

    fun DrawScope.drawCoordinateGrid(v: QuestionVisual.CoordinateGridDiagram, ink: Color) {
        val pad = 18.dp.toPx()
        val gridSize = min(size.width, size.height) - pad * 2f
        val left = (size.width - gridSize) / 2f
        val top = (size.height - gridSize) / 2f
        val span = (v.maxCoord - v.minCoord).coerceAtLeast(1)
        val step = gridSize / span.toFloat()

        fun xOf(cxVal: Int): Float = left + (cxVal - v.minCoord) * step
        fun yOf(cyVal: Int): Float = top + (v.maxCoord - cyVal) * step

        val gridInk = InkCharcoal
        drawRect(Color.White, Offset(left, top), Size(gridSize, gridSize))

        val labelPx = 11.sp.toPx()
        for (i in v.minCoord..v.maxCoord) {
            val gx = xOf(i)
            val gy = yOf(i)
            val isAxis = i == 0
            drawLine(
                color = if (isAxis) gridInk else gridInk.copy(alpha = 0.22f),
                start = Offset(gx, top),
                end = Offset(gx, top + gridSize),
                strokeWidth = if (isAxis) 2.2.dp.toPx() else 1.dp.toPx()
            )
            drawLine(
                color = if (isAxis) gridInk else gridInk.copy(alpha = 0.22f),
                start = Offset(left, gy),
                end = Offset(left + gridSize, gy),
                strokeWidth = if (isAxis) 2.2.dp.toPx() else 1.dp.toPx()
            )

            if (v.minCoord == 0 || i != 0) {
                val insideGrid = v.minCoord < 0
                val labelColor = if (insideGrid) gridInk.toArgbInt() else ink.toArgbInt()
                val labelY = if (insideGrid) yOf(0) + 12.dp.toPx() else top + gridSize + 12.dp.toPx()
                val labelX = if (insideGrid) xOf(0) - 12.dp.toPx() else left - 12.dp.toPx()
                if (span <= 6 || i % 2 == 0) {
                    drawLabel(i.toString(), gx, labelY, labelPx, labelColor)
                    drawLabel(i.toString(), labelX, gy, labelPx, labelColor)
                }
            }
        }

        val px = xOf(v.pointX)
        val py = yOf(v.pointY)
        drawCircle(SunnyAmber.copy(alpha = 0.35f), radius = 10.dp.toPx(), center = Offset(px, py))
        drawCircle(GentleCoral, radius = 6.dp.toPx(), center = Offset(px, py))
        drawCircle(Color.White, radius = 2.4.dp.toPx(), center = Offset(px, py))
    }
}
