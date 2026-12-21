package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.QuestionVisual
import com.example.ui.components.RulerAndMeasureVisualRenderers.drawDimensionPill
import com.example.ui.components.RulerAndMeasureVisualRenderers.drawPondDiagramAmbiance
import com.example.ui.components.RulerAndMeasureVisualRenderers.drawTextCentered
import com.example.ui.components.RulerAndMeasureVisualRenderers.toArgbInt
import com.example.ui.theme.BerryPlum
import com.example.ui.theme.FrogGold
import com.example.ui.theme.GentleCoral
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.PondDeep
import com.example.ui.theme.PondLilyBright
import com.example.ui.theme.SkyCerulean
import com.example.ui.theme.SproutEmerald
import com.example.ui.theme.SunnyAmber
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Intuition-boosting pond-themed Canvas renderers for the 9 new UK Primary Maths diagrams:
 * HighlightedNumberDiagram, PlaceValueShiftDiagram, RoundingNumberLineDiagram,
 * DualClockDiagram, QuadAnglesDiagram, BarModelDiagram, FunctionMachineDiagram,
 * EqualSharingDiagram, and MeanBlocksDiagram.
 */
object ExtraMathsVisualRenderers {

    // 1. Highlighted digit card (e.g. "3,452" with '4' glowing in amber)
    fun DrawScope.drawHighlightedNumber(
        v: QuestionVisual.HighlightedNumberDiagram,
        ink: Color,
        pondPhase: Float
    ) {
        drawPondDiagramAmbiance(pondPhase, tint = SunnyAmber, intensity = 0.7f)
        val chars = v.formattedNumber.toList()
        if (chars.isEmpty()) return

        val padX = 14.dp.toPx()
        val usableW = size.width - padX * 2f
        val tileGap = 4.dp.toPx()
        val commaCount = chars.count { it == ',' || it == '.' }
        val digitCount = chars.size - commaCount
        val slotUnits = digitCount + commaCount * 0.45f
        val unitW = ((usableW - tileGap * (chars.size - 1)) / slotUnits.coerceAtLeast(1f))
            .coerceIn(22.dp.toPx(), 46.dp.toPx())
        val tileH = (size.height * 0.46f).coerceIn(48.dp.toPx(), 68.dp.toPx())
        val totalW = chars.sumOf { (if (it == ',' || it == '.') unitW * 0.45f else unitW).toDouble() }.toFloat() +
            tileGap * (chars.size - 1)

        var curX = (size.width - totalW) / 2f
        val centerY = if (!v.subtitle.isNullOrBlank()) size.height * 0.44f else size.height * 0.50f
        val topY = centerY - tileH / 2f
        val pulse = 0.25f + 0.14f * sin(pondPhase * 2f)

        chars.forEachIndexed { idx, ch ->
            val isPunct = ch == ',' || ch == '.'
            val w = if (isPunct) unitW * 0.45f else unitW
            val isTarget = idx == v.highlightIndex
            if (isPunct) {
                drawTextCentered(
                    text = ch.toString(),
                    x = curX + w / 2f,
                    y = centerY + tileH * 0.16f,
                    textSizePx = (unitW * 0.72f).coerceIn(20.sp.toPx(), 32.sp.toPx()),
                    colorInt = ink.toArgbInt()
                )
            } else if (isTarget) {
                val glowPad = 4.dp.toPx()
                drawRoundRect(
                    color = FrogGold.copy(alpha = pulse),
                    topLeft = Offset(curX - glowPad, topY - glowPad - 4.dp.toPx()),
                    size = Size(w + glowPad * 2f, tileH + glowPad * 2f + 4.dp.toPx()),
                    cornerRadius = CornerRadius(14.dp.toPx())
                )
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(FrogGold, SunnyAmber)),
                    topLeft = Offset(curX, topY - 4.dp.toPx()),
                    size = Size(w, tileH + 4.dp.toPx()),
                    cornerRadius = CornerRadius(12.dp.toPx())
                )
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(curX, topY - 4.dp.toPx()),
                    size = Size(w, tileH + 4.dp.toPx()),
                    cornerRadius = CornerRadius(12.dp.toPx()),
                    style = Stroke(2.2.dp.toPx())
                )
                drawTextCentered(
                    text = ch.toString(),
                    x = curX + w / 2f,
                    y = centerY - 2.dp.toPx(),
                    textSizePx = (min(w, tileH) * 0.62f).coerceIn(18.sp.toPx(), 30.sp.toPx()),
                    colorInt = android.graphics.Color.WHITE
                )
                // Crisp pointer chevron underneath the highlighted digit
                val py = topY + tileH + 6.dp.toPx()
                val ptr = Path().apply {
                    moveTo(curX + w / 2f, py)
                    lineTo(curX + w / 2f - 6.dp.toPx(), py + 7.dp.toPx())
                    lineTo(curX + w / 2f + 6.dp.toPx(), py + 7.dp.toPx())
                    close()
                }
                drawPath(ptr, SunnyAmber)
            } else {
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(curX, topY),
                    size = Size(w, tileH),
                    cornerRadius = CornerRadius(11.dp.toPx())
                )
                drawRoundRect(
                    color = SproutEmerald.copy(alpha = 0.55f),
                    topLeft = Offset(curX, topY),
                    size = Size(w, tileH),
                    cornerRadius = CornerRadius(11.dp.toPx()),
                    style = Stroke(1.8.dp.toPx())
                )
                drawTextCentered(
                    text = ch.toString(),
                    x = curX + w / 2f,
                    y = centerY,
                    textSizePx = (min(w, tileH) * 0.58f).coerceIn(17.sp.toPx(), 28.sp.toPx()),
                    colorInt = InkCharcoal.toArgbInt()
                )
            }
            curX += w + tileGap
        }

        v.subtitle?.takeIf { it.isNotBlank() }?.let { sub ->
            drawDimensionPill(
                text = sub,
                cx = size.width / 2f,
                cy = size.height - 16.dp.toPx(),
                textSizePx = 12.5.sp.toPx(),
                bgColor = Color(0xFFFFFBEB),
                borderColor = SunnyAmber,
                textColor = InkCharcoal
            )
        }
    }

    // 2. Place-value shift strip (H T O . t h th) with directional shift badge
    fun DrawScope.drawPlaceValueShift(
        v: QuestionVisual.PlaceValueShiftDiagram,
        ink: Color,
        pondPhase: Float
    ) {
        drawPondDiagramAmbiance(pondPhase, tint = SkyCerulean, intensity = 0.7f)
        val headers = listOf("Th", "H", "T", "O", ".", "t", "h", "th")
        val padX = 10.dp.toPx()
        val tableW = size.width - padX * 2f
        val topY = 18.dp.toPx()
        val rowH = (size.height * 0.25f).coerceIn(30.dp.toPx(), 40.dp.toPx())
        val colW = tableW / (headers.size - 0.55f)

        // Header strip
        var curX = padX
        headers.forEach { h ->
            val w = if (h == ".") colW * 0.45f else colW
            val isDot = h == "."
            if (!isDot) {
                drawRoundRect(
                    color = if (h in listOf("t", "h", "th")) SkyCerulean.copy(alpha = 0.20f) else SproutEmerald.copy(alpha = 0.22f),
                    topLeft = Offset(curX + 1.5.dp.toPx(), topY),
                    size = Size(w - 3.dp.toPx(), rowH),
                    cornerRadius = CornerRadius(6.dp.toPx())
                )
            }
            drawTextCentered(
                text = h,
                x = curX + w / 2f,
                y = topY + rowH / 2f,
                textSizePx = if (isDot) 18.sp.toPx() else 12.sp.toPx(),
                colorInt = PondDeep.toArgbInt()
            )
            curX += w
        }

        // Parse value into integer & fractional digits aligned around decimal column index 4
        val clean = v.valueText.replace(",", "").trim()
        val dotParts = clean.split(".")
        val intDigits = dotParts.getOrNull(0).orEmpty().filter { it.isDigit() }
        val fracDigits = dotParts.getOrNull(1).orEmpty().filter { it.isDigit() }

        val valY = topY + rowH + 6.dp.toPx()
        val cellMap = mutableMapOf<Int, String>()
        intDigits.reversed().forEachIndexed { idx, c ->
            val colIdx = 3 - idx
            if (colIdx in 0..3) cellMap[colIdx] = c.toString()
        }
        fracDigits.forEachIndexed { idx, c ->
            val colIdx = 5 + idx
            if (colIdx in 5..7) cellMap[colIdx] = c.toString()
        }

        curX = padX
        headers.forEachIndexed { idx, h ->
            val w = if (h == ".") colW * 0.45f else colW
            if (h == ".") {
                drawCircle(InkCharcoal, 3.dp.toPx(), Offset(curX + w / 2f, valY + rowH * 0.68f))
            } else {
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(curX + 1.5.dp.toPx(), valY),
                    size = Size(w - 3.dp.toPx(), rowH),
                    cornerRadius = CornerRadius(6.dp.toPx())
                )
                drawRoundRect(
                    color = SkyCerulean.copy(alpha = 0.40f),
                    topLeft = Offset(curX + 1.5.dp.toPx(), valY),
                    size = Size(w - 3.dp.toPx(), rowH),
                    cornerRadius = CornerRadius(6.dp.toPx()),
                    style = Stroke(1.3.dp.toPx())
                )
                cellMap[idx]?.let { d ->
                    drawTextCentered(d, curX + w / 2f, valY + rowH / 2f, 16.sp.toPx(), InkCharcoal.toArgbInt())
                }
            }
            curX += w
        }

        // Directional shift arrow bar underneath
        val arrowY = valY + rowH + 26.dp.toPx()
        val dir = if (v.shiftLeft) -1f else 1f
        val arrowLen = min(tableW * 0.48f, 150.dp.toPx())
        val startX = size.width / 2f - dir * arrowLen / 2f
        val endX = size.width / 2f + dir * arrowLen / 2f
        val bob = sin(pondPhase * 2f) * 3.dp.toPx() * dir
        drawLine(
            color = if (v.shiftLeft) SproutEmerald else GentleCoral,
            start = Offset(startX, arrowY),
            end = Offset(endX + bob, arrowY),
            strokeWidth = 4.dp.toPx(),
            cap = StrokeCap.Round
        )
        val tipX = endX + bob
        val head = Path().apply {
            moveTo(tipX, arrowY)
            lineTo(tipX - dir * 10.dp.toPx(), arrowY - 7.dp.toPx())
            lineTo(tipX - dir * 10.dp.toPx(), arrowY + 7.dp.toPx())
            close()
        }
        drawPath(head, if (v.shiftLeft) SproutEmerald else GentleCoral)

        val placesWord = if (v.places == 1) "1 place" else "${v.places} places"
        val dirWord = if (v.shiftLeft) "left" else "right"
        drawDimensionPill(
            text = "${v.factorLabel}  •  Shift $placesWord $dirWord",
            cx = size.width / 2f,
            cy = (arrowY + 24.dp.toPx()).coerceAtMost(size.height - 14.dp.toPx()),
            textSizePx = 12.sp.toPx(),
            borderColor = if (v.shiftLeft) SproutEmerald else GentleCoral
        )
    }

    // 3. Rounding number line with low / midpoint / high & pulsing marker dot
    fun DrawScope.drawRoundingNumberLine(
        v: QuestionVisual.RoundingNumberLineDiagram,
        ink: Color,
        pondPhase: Float
    ) {
        drawPondDiagramAmbiance(pondPhase, tint = SproutEmerald, intensity = 0.75f)
        val padX = 32.dp.toPx()
        val lineY = size.height * 0.54f
        val lineW = (size.width - padX * 2f).coerceAtLeast(60.dp.toPx())
        val midX = padX + lineW / 2f
        val rightX = padX + lineW

        // Track
        drawLine(SkyCerulean.copy(alpha = 0.30f), Offset(padX, lineY), Offset(rightX, lineY), 10.dp.toPx(), StrokeCap.Round)
        drawLine(SkyCerulean, Offset(padX, lineY), Offset(rightX, lineY), 3.5.dp.toPx(), StrokeCap.Round)

        // End & midpoint ticks
        listOf(padX to v.lowLabel, midX to v.midLabel, rightX to v.highLabel).forEachIndexed { idx, (tx, label) ->
            val isMid = idx == 1
            drawLine(
                color = if (isMid) SunnyAmber else PondDeep,
                start = Offset(tx, lineY - if (isMid) 12.dp.toPx() else 16.dp.toPx()),
                end = Offset(tx, lineY + if (isMid) 12.dp.toPx() else 16.dp.toPx()),
                strokeWidth = if (isMid) 2.6.dp.toPx() else 3.2.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawDimensionPill(
                text = label,
                cx = tx,
                cy = lineY + 32.dp.toPx(),
                textSizePx = if (isMid) 12.sp.toPx() else 13.5.sp.toPx(),
                bgColor = if (isMid) Color(0xFFFFFBEB) else Color.White,
                borderColor = if (isMid) SunnyAmber else SproutEmerald
            )
        }

        // Value marker pin
        val clampedFrac = v.markerFraction.coerceIn(0.02f, 0.98f)
        val mx = padX + lineW * clampedFrac
        val pulse = 1f + 0.14f * sin(pondPhase * 2f)
        drawCircle(GentleCoral.copy(alpha = 0.25f), 11.dp.toPx() * pulse, Offset(mx, lineY))
        drawCircle(GentleCoral, 7.5.dp.toPx(), Offset(mx, lineY))
        drawCircle(Color.White, 7.5.dp.toPx(), Offset(mx, lineY), style = Stroke(2.dp.toPx()))
        drawLine(GentleCoral, Offset(mx, lineY - 8.dp.toPx()), Offset(mx, lineY - 24.dp.toPx()), 2.2.dp.toPx(), StrokeCap.Round)
        drawDimensionPill(
            text = v.valueLabel,
            cx = mx,
            cy = lineY - 38.dp.toPx(),
            textSizePx = 13.5.sp.toPx(),
            bgColor = GentleCoral,
            borderColor = Color.White,
            textColor = Color.White
        )
    }

    // 4. Dual analogue clocks side by side with elapsed arrow
    fun DrawScope.drawDualClocks(
        v: QuestionVisual.DualClockDiagram,
        ink: Color,
        pondPhase: Float
    ) {
        drawPondDiagramAmbiance(pondPhase, tint = SproutEmerald, intensity = 0.7f)
        val r = min(size.width * 0.18f, size.height * 0.34f)
        val cy = size.height * 0.48f
        val leftCx = size.width * 0.25f
        val rightCx = size.width * 0.75f

        drawMiniClock(Offset(leftCx, cy), r, v.startHour, v.startMinute, SproutEmerald)
        drawMiniClock(Offset(rightCx, cy), r, v.endHour, v.endMinute, SkyCerulean)

        // Elapsed arrow between clocks
        val ax1 = leftCx + r + 14.dp.toPx()
        val ax2 = rightCx - r - 14.dp.toPx()
        if (ax2 > ax1 + 10.dp.toPx()) {
            drawLine(SunnyAmber, Offset(ax1, cy), Offset(ax2, cy), 3.4.dp.toPx(), StrokeCap.Round)
            val head = Path().apply {
                moveTo(ax2 + 2.dp.toPx(), cy)
                lineTo(ax2 - 8.dp.toPx(), cy - 6.dp.toPx())
                lineTo(ax2 - 8.dp.toPx(), cy + 6.dp.toPx())
                close()
            }
            drawPath(head, SunnyAmber)
        }
        drawDimensionPill("Start", leftCx, cy + r + 18.dp.toPx(), 12.sp.toPx(), borderColor = SproutEmerald)
        drawDimensionPill("End", rightCx, cy + r + 18.dp.toPx(), 12.sp.toPx(), borderColor = SkyCerulean)
    }

    private fun DrawScope.drawMiniClock(
        center: Offset,
        r: Float,
        hour: Int,
        minute: Int,
        rimColor: Color
    ) {
        drawCircle(rimColor, r * 1.09f, center)
        drawCircle(Color.White, r, center)
        for (i in 0 until 12) {
            val rad = Math.toRadians(i * 30.0 - 90.0)
            val inner = if (i % 3 == 0) r * 0.72f else r * 0.80f
            drawLine(
                color = InkCharcoal.copy(alpha = if (i % 3 == 0) 0.9f else 0.45f),
                start = Offset(center.x + (inner * cos(rad)).toFloat(), center.y + (inner * sin(rad)).toFloat()),
                end = Offset(center.x + (r * 0.92f * cos(rad)).toFloat(), center.y + (r * 0.92f * sin(rad)).toFloat()),
                strokeWidth = if (i % 3 == 0) 2.2.dp.toPx() else 1.2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
        val minRad = Math.toRadians(minute * 6.0 - 90.0)
        val hourRad = Math.toRadians(((hour % 12) + minute / 60.0) * 30.0 - 90.0)
        drawLine(
            color = PondDeep,
            start = center,
            end = Offset(center.x + (r * 0.50f * cos(hourRad)).toFloat(), center.y + (r * 0.50f * sin(hourRad)).toFloat()),
            strokeWidth = 3.2.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = GentleCoral,
            start = center,
            end = Offset(center.x + (r * 0.74f * cos(minRad)).toFloat(), center.y + (r * 0.74f * sin(minRad)).toFloat()),
            strokeWidth = 2.2.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawCircle(FrogGold, 3.8.dp.toPx(), center)
    }

    // 5. Quadrilateral interior angles diagram (3 known pills + pulsing ?)
    fun DrawScope.drawQuadAngles(
        v: QuestionVisual.QuadAnglesDiagram,
        ink: Color,
        pondPhase: Float
    ) {
        drawPondDiagramAmbiance(pondPhase, tint = SkyCerulean, intensity = 0.75f)
        val bl = Offset(size.width * 0.22f, size.height * 0.80f)
        val br = Offset(size.width * 0.78f, size.height * 0.80f)
        val tr = Offset(size.width * 0.70f, size.height * 0.20f)
        val tl = Offset(size.width * 0.32f, size.height * 0.22f)

        val path = Path().apply {
            moveTo(tl.x, tl.y); lineTo(tr.x, tr.y); lineTo(br.x, br.y); lineTo(bl.x, bl.y); close()
        }
        drawPath(
            path,
            Brush.verticalGradient(listOf(PondLilyBright.copy(alpha = 0.28f), SkyCerulean.copy(alpha = 0.26f)))
        )
        drawPath(path, SkyCerulean, style = Stroke(3.dp.toPx(), join = StrokeJoin.Round))

        val pillPx = 13.5.sp.toPx()
        val a0 = v.angles.getOrElse(0) { 90 }
        val a1 = v.angles.getOrElse(1) { 90 }
        val a2 = v.angles.getOrElse(2) { 90 }
        drawDimensionPill("$a0°", bl.x + 28.dp.toPx(), bl.y - 18.dp.toPx(), pillPx, borderColor = SproutEmerald)
        drawDimensionPill("$a1°", br.x - 28.dp.toPx(), br.y - 18.dp.toPx(), pillPx, borderColor = SunnyAmber)
        drawDimensionPill("$a2°", tl.x + 28.dp.toPx(), tl.y + 18.dp.toPx(), pillPx, borderColor = BerryPlum)

        val qx = tr.x - 26.dp.toPx()
        val qy = tr.y + 20.dp.toPx()
        val pulseR = 16.dp.toPx() + sin(pondPhase * 2f) * 1.4.dp.toPx()
        drawCircle(GentleCoral.copy(alpha = 0.24f), pulseR + 4.dp.toPx(), Offset(qx, qy))
        drawCircle(GentleCoral, 15.dp.toPx(), Offset(qx, qy))
        drawCircle(Color.White, 15.dp.toPx(), Offset(qx, qy), style = Stroke(2.dp.toPx()))
        drawTextCentered(v.missingLabel, qx, qy, 16.sp.toPx(), android.graphics.Color.WHITE)
    }

    // 6. UK White Rose style proportional bar model
    fun DrawScope.drawBarModel(
        v: QuestionVisual.BarModelDiagram,
        ink: Color,
        pondPhase: Float
    ) {
        drawPondDiagramAmbiance(pondPhase, tint = SproutEmerald, intensity = 0.7f)
        val padX = 24.dp.toPx()
        val barW = (size.width - padX * 2f).coerceAtLeast(100.dp.toPx())
        val barH = (size.height * 0.34f).coerceIn(40.dp.toPx(), 56.dp.toPx())
        val totalParts = (v.leftParts + v.rightParts).coerceAtLeast(1)
        val leftFrac = v.leftParts.toFloat() / totalParts.toFloat()
        val leftW = barW * leftFrac
        val rightW = barW - leftW
        val barTop = size.height * 0.44f

        // Top total bracket
        val bracketY = barTop - 16.dp.toPx()
        drawLine(PondDeep, Offset(padX, bracketY), Offset(padX, bracketY + 9.dp.toPx()), 2.dp.toPx(), StrokeCap.Round)
        drawLine(PondDeep, Offset(padX + barW, bracketY), Offset(padX + barW, bracketY + 9.dp.toPx()), 2.dp.toPx(), StrokeCap.Round)
        drawLine(PondDeep, Offset(padX, bracketY), Offset(padX + barW, bracketY), 2.dp.toPx(), StrokeCap.Round)
        drawDimensionPill(
            text = v.totalLabel,
            cx = size.width / 2f,
            cy = bracketY - 12.dp.toPx(),
            textSizePx = 13.5.sp.toPx(),
            bgColor = Color(0xFFFFFBEB),
            borderColor = SunnyAmber
        )

        // Left & right bars
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(PondLilyBright, SproutEmerald)),
            topLeft = Offset(padX, barTop),
            size = Size(leftW, barH),
            cornerRadius = CornerRadius(10.dp.toPx())
        )
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF38BDF8), SkyCerulean)),
            topLeft = Offset(padX + leftW, barTop),
            size = Size(rightW, barH),
            cornerRadius = CornerRadius(10.dp.toPx())
        )
        // Part divider lines
        val unitW = barW / totalParts
        for (i in 1 until totalParts) {
            val dx = padX + i * unitW
            drawLine(
                color = Color.White.copy(alpha = if (i == v.leftParts) 0.95f else 0.55f),
                start = Offset(dx, barTop),
                end = Offset(dx, barTop + barH),
                strokeWidth = if (i == v.leftParts) 3.dp.toPx() else 1.5.dp.toPx()
            )
        }
        drawRoundRect(
            color = PondDeep.copy(alpha = 0.65f),
            topLeft = Offset(padX, barTop),
            size = Size(barW, barH),
            cornerRadius = CornerRadius(10.dp.toPx()),
            style = Stroke(2.dp.toPx())
        )

        // Segment labels below
        val lblY = barTop + barH + 22.dp.toPx()
        drawDimensionPill(v.leftLabel, padX + leftW / 2f, lblY, 12.5.sp.toPx(), borderColor = SproutEmerald)
        drawDimensionPill(v.rightLabel, padX + leftW + rightW / 2f, lblY, 12.5.sp.toPx(), borderColor = SkyCerulean)
    }

    // 7. Function machine pipeline (Input -> Rule boxes -> Output)
    fun DrawScope.drawFunctionMachine(
        v: QuestionVisual.FunctionMachineDiagram,
        ink: Color,
        pondPhase: Float
    ) {
        drawPondDiagramAmbiance(pondPhase, tint = BerryPlum, intensity = 0.7f)
        val nodes = listOf(v.inputText) + v.steps + listOf(v.outputText)
        val count = nodes.size.coerceAtLeast(2)
        val padX = 12.dp.toPx()
        val arrowW = 18.dp.toPx()
        val boxW = ((size.width - padX * 2f - arrowW * (count - 1)) / count).coerceAtLeast(36.dp.toPx())
        val boxH = (size.height * 0.42f).coerceIn(48.dp.toPx(), 66.dp.toPx())
        val startX = (size.width - (boxW * count + arrowW * (count - 1))) / 2f
        val topY = (size.height - boxH) / 2f
        val cy = topY + boxH / 2f

        nodes.forEachIndexed { idx, label ->
            val x = startX + idx * (boxW + arrowW)
            val isInput = idx == 0
            val isOutput = idx == count - 1
            val bgBrush = when {
                isOutput -> Brush.verticalGradient(listOf(FrogGold, SunnyAmber))
                isInput -> Brush.verticalGradient(listOf(PondLilyBright, SproutEmerald))
                else -> Brush.verticalGradient(listOf(Color(0xFFEDE9FE), Color(0xFFDDD6FE)))
            }
            val border = when {
                isOutput -> Color.White
                isInput -> PondDeep.copy(alpha = 0.5f)
                else -> BerryPlum
            }
            val textColor = when {
                isInput || isOutput -> android.graphics.Color.WHITE
                else -> InkCharcoal.toArgbInt()
            }
            drawRoundRect(
                brush = bgBrush,
                topLeft = Offset(x, topY),
                size = Size(boxW, boxH),
                cornerRadius = CornerRadius(14.dp.toPx())
            )
            drawRoundRect(
                color = border,
                topLeft = Offset(x, topY),
                size = Size(boxW, boxH),
                cornerRadius = CornerRadius(14.dp.toPx()),
                style = Stroke(2.dp.toPx())
            )
            val fontSize = when {
                label.length >= 6 -> 13.sp.toPx()
                label.length >= 4 -> 15.sp.toPx()
                else -> 19.sp.toPx()
            }.coerceAtMost(boxH * 0.42f)
            drawTextCentered(label, x + boxW / 2f, cy, fontSize, textColor)

            if (idx < count - 1) {
                val ax1 = x + boxW + 2.dp.toPx()
                val ax2 = x + boxW + arrowW - 3.dp.toPx()
                drawLine(PondDeep, Offset(ax1, cy), Offset(ax2, cy), 2.8.dp.toPx(), StrokeCap.Round)
                val head = Path().apply {
                    moveTo(ax2 + 1.dp.toPx(), cy)
                    lineTo(ax2 - 6.dp.toPx(), cy - 5.dp.toPx())
                    lineTo(ax2 - 6.dp.toPx(), cy + 5.dp.toPx())
                    close()
                }
                drawPath(head, PondDeep)
            }
        }
    }

    // 8. Equal sharing diagram (total frogspawn eggs + empty lily-pad rings to share into)
    fun DrawScope.drawEqualSharing(
        v: QuestionVisual.EqualSharingDiagram,
        ink: Color,
        pondPhase: Float
    ) {
        drawPondDiagramAmbiance(pondPhase, tint = SkyCerulean, intensity = 0.8f)
        val total = v.totalItems.coerceIn(1, 24)
        val groups = v.groups.coerceIn(1, 6)

        // Top row(s) of frogspawn eggs to share
        val cols = min(total, 10)
        val rows = (total + cols - 1) / cols
        val eggR = min(size.width / (cols * 2.8f), 11.dp.toPx()).coerceAtLeast(6.5.dp.toPx())
        val gapX = eggR * 2.45f
        val startEggX = (size.width - (cols - 1) * gapX) / 2f
        val startEggY = 24.dp.toPx()
        for (i in 0 until total) {
            val r = i / cols
            val c = i % cols
            drawFrogspawnEgg(
                center = Offset(startEggX + c * gapX, startEggY + r * gapX),
                radius = eggR,
                tintColor = SkyCerulean,
                phase = pondPhase,
                index = i
            )
        }

        // Bottom row of empty lily-pad baskets showing how many equal groups
        val padDash = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx()), 0f)
        val groupR = min(size.width / (groups * 2.6f), 26.dp.toPx()).coerceAtLeast(16.dp.toPx())
        val groupGap = groupR * 2.45f
        val groupStartX = (size.width - (groups - 1) * groupGap) / 2f
        val groupY = size.height * 0.72f
        for (g in 0 until groups) {
            val gx = groupStartX + g * groupGap
            drawCircle(PondLilyBright.copy(alpha = 0.16f), groupR, Offset(gx, groupY))
            drawCircle(
                color = SproutEmerald,
                radius = groupR,
                center = Offset(gx, groupY),
                style = Stroke(2.2.dp.toPx(), pathEffect = padDash)
            )
            drawTextCentered("?", gx, groupY, 15.sp.toPx(), PondDeep.toArgbInt())
        }
    }

    // 9. Mean blocks diagram (uneven stacks to build levelling intuition)
    fun DrawScope.drawMeanBlocks(
        v: QuestionVisual.MeanBlocksDiagram,
        ink: Color,
        pondPhase: Float
    ) {
        drawPondDiagramAmbiance(pondPhase, tint = SunnyAmber, intensity = 0.7f)
        val values = v.values.take(6)
        if (values.isEmpty()) return
        val maxVal = values.maxOrNull()?.coerceAtLeast(1) ?: 1
        val padX = 28.dp.toPx()
        val usableW = (size.width - padX * 2f).coerceAtLeast(80.dp.toPx())
        val slotW = usableW / values.size.toFloat()
        val blockW = (slotW * 0.56f).coerceIn(22.dp.toPx(), 44.dp.toPx())
        val baseY = size.height - 26.dp.toPx()
        val maxStackH = size.height - 52.dp.toPx()
        val unitH = (maxStackH / maxVal.toFloat()).coerceAtMost(22.dp.toPx())

        val palette = listOf(SproutEmerald, SkyCerulean, SunnyAmber, BerryPlum)
        values.forEachIndexed { idx, count ->
            val cx = padX + idx * slotW + slotW / 2f
            val bx = cx - blockW / 2f
            val col = palette[idx % palette.size]
            for (b in 0 until count) {
                val by = baseY - (b + 1) * unitH + 1.5.dp.toPx()
                val bh = (unitH - 3.dp.toPx()).coerceAtLeast(4.dp.toPx())
                drawRoundRect(
                    color = col.copy(alpha = 0.88f),
                    topLeft = Offset(bx, by),
                    size = Size(blockW, bh),
                    cornerRadius = CornerRadius(4.dp.toPx())
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.55f),
                    topLeft = Offset(bx, by),
                    size = Size(blockW, bh),
                    cornerRadius = CornerRadius(4.dp.toPx()),
                    style = Stroke(1.dp.toPx())
                )
            }
            drawTextCentered(
                text = count.toString(),
                x = cx,
                y = baseY + 13.dp.toPx(),
                textSizePx = 13.sp.toPx(),
                colorInt = ink.toArgbInt()
            )
        }
        drawLine(ink.copy(alpha = 0.35f), Offset(padX - 8.dp.toPx(), baseY), Offset(size.width - padX + 8.dp.toPx(), baseY), 2.dp.toPx(), StrokeCap.Round)
    }
}
