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
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.LineRelationType
import com.example.domain.model.PolygonKind
import com.example.domain.model.QuestionVisual
import com.example.domain.model.Solid3DType
import com.example.ui.components.RulerAndMeasureVisualRenderers.drawDimensionPill
import com.example.ui.components.RulerAndMeasureVisualRenderers.drawPondDiagramAmbiance
import com.example.ui.components.RulerAndMeasureVisualRenderers.drawTextCentered
import com.example.ui.components.RulerAndMeasureVisualRenderers.toArgbInt
import com.example.ui.theme.BerryPlum
import com.example.ui.theme.FrogGold
import com.example.ui.theme.GentleCoral
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.LotusPink
import com.example.ui.theme.PondDeep
import com.example.ui.theme.PondLilyBright
import com.example.ui.theme.SkyCerulean
import com.example.ui.theme.SproutEmerald
import com.example.ui.theme.SunnyAmber
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Bespoke Jetpack Compose Canvas renderers for the complete UK KS1 & KS2 Maths expansion:
 * Tally charts, Pictograms (full & half symbols), Venn diagrams, Line relationships,
 * Triangle & Quadrilateral classification diagrams, 3D Nets, Rectilinear L-shapes,
 * and Triangle / Parallelogram area diagrams.
 */
object ExpandedMathsVisualRenderers {

    // ==================== 1. TALLY CHART ====================

    fun DrawScope.drawTallyChart(v: QuestionVisual.TallyChartDiagram, ink: Color, pondPhase: Float) {
        drawPondDiagramAmbiance(pondPhase, tint = SproutEmerald, intensity = 0.7f)

        val rows = v.labels.size.coerceAtMost(v.counts.size).coerceAtLeast(1)
        val padX = 10.dp.toPx()
        val tableTop = 26.dp.toPx()
        val tableH = (size.height - tableTop - 8.dp.toPx()).coerceAtLeast(60.dp.toPx())
        val tableW = size.width - padX * 2f

        drawTextCentered(v.title, size.width / 2f, 13.dp.toPx(), 13.5.sp.toPx(), PondDeep.toArgbInt())

        // Soft parchment card backdrop
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(padX, tableTop),
            size = Size(tableW, tableH),
            cornerRadius = CornerRadius(12.dp.toPx())
        )
        drawRoundRect(
            color = SproutEmerald.copy(alpha = 0.45f),
            topLeft = Offset(padX, tableTop),
            size = Size(tableW, tableH),
            cornerRadius = CornerRadius(12.dp.toPx()),
            style = Stroke(1.6.dp.toPx())
        )

        val headerH = 20.dp.toPx()
        val rowH = (tableH - headerH) / rows
        val splitX = padX + tableW * 0.34f
        drawRoundRect(
            color = SproutEmerald.copy(alpha = 0.14f),
            topLeft = Offset(padX, tableTop),
            size = Size(tableW, headerH),
            cornerRadius = CornerRadius(12.dp.toPx())
        )
        drawTextCentered("Item", padX + (splitX - padX) / 2f, tableTop + headerH / 2f, 11.sp.toPx(), PondDeep.toArgbInt())
        drawTextCentered("Tally", splitX + (tableW - (splitX - padX)) / 2f, tableTop + headerH / 2f, 11.sp.toPx(), PondDeep.toArgbInt())
        drawLine(
            color = SproutEmerald.copy(alpha = 0.35f),
            start = Offset(splitX, tableTop),
            end = Offset(splitX, tableTop + tableH),
            strokeWidth = 1.4.dp.toPx()
        )
        val bodyTop = tableTop + headerH

        val rowColors = listOf(SproutEmerald, SkyCerulean, SunnyAmber, BerryPlum)
        for (i in 0 until rows) {
            val yTop = bodyTop + i * rowH
            val cy = yTop + rowH / 2f
            drawLine(
                color = SproutEmerald.copy(alpha = 0.22f),
                start = Offset(padX + 4.dp.toPx(), yTop),
                end = Offset(padX + tableW - 4.dp.toPx(), yTop),
                strokeWidth = 1.dp.toPx()
            )
            drawTextCentered(
                text = v.labels[i],
                x = padX + (splitX - padX) / 2f,
                y = cy,
                textSizePx = 13.sp.toPx(),
                colorInt = InkCharcoal.toArgbInt()
            )

            // Draw classic 5-bar tally gates
            val count = v.counts[i].coerceAtLeast(0)
            val fullGates = count / 5
            val rem = count % 5
            val totalGroups = fullGates + if (rem > 0) 1 else 0
            val availW = tableW - (splitX - padX) - 18.dp.toPx()
            val gateSpacing = if (totalGroups > 0) min(38.dp.toPx(), availW / totalGroups.coerceAtLeast(1)) else 32.dp.toPx()
            val strokeGap = (gateSpacing * 0.16f).coerceIn(4.dp.toPx(), 6.5.dp.toPx())
            val barH = (rowH * 0.56f).coerceIn(14.dp.toPx(), 24.dp.toPx())
            val strokeColor = rowColors[i % rowColors.size]
            var curX = splitX + 12.dp.toPx()

            repeat(fullGates) {
                for (b in 0 until 4) {
                    val bx = curX + b * strokeGap
                    drawLine(
                        color = strokeColor,
                        start = Offset(bx, cy - barH / 2f),
                        end = Offset(bx, cy + barH / 2f),
                        strokeWidth = 2.4.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
                // Diagonal 5th bar across the 4 vertical bars
                drawLine(
                    color = PondDeep,
                    start = Offset(curX - 3.dp.toPx(), cy + barH * 0.36f),
                    end = Offset(curX + 3 * strokeGap + 3.dp.toPx(), cy - barH * 0.36f),
                    strokeWidth = 2.5.dp.toPx(),
                    cap = StrokeCap.Round
                )
                curX += gateSpacing
            }
            for (b in 0 until rem) {
                val bx = curX + b * strokeGap
                drawLine(
                    color = strokeColor,
                    start = Offset(bx, cy - barH / 2f),
                    end = Offset(bx, cy + barH / 2f),
                    strokeWidth = 2.4.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
    }

    // ==================== 2. PICTOGRAM (FULL & HALF SYMBOLS) ====================

    fun DrawScope.drawPictogram(v: QuestionVisual.PictogramDiagram, ink: Color, pondPhase: Float) {
        drawPondDiagramAmbiance(pondPhase, tint = SkyCerulean, intensity = 0.7f)

        val rows = v.labels.size.coerceAtMost(v.values.size).coerceAtLeast(1)
        val padX = 10.dp.toPx()
        val keyY = 16.dp.toPx()

        // Header title + Key badge showing a mini symbol and half-value when even
        val halfNote = if (v.keyUnit % 2 == 0 && v.keyUnit >= 2) "  •  Half = ${v.keyUnit / 2}" else ""
        val keyPillText = "${v.title}   •   Key: ● = ${v.keyUnit}$halfNote"
        drawDimensionPill(
            text = keyPillText,
            cx = size.width / 2f,
            cy = keyY,
            textSizePx = 11.5.sp.toPx(),
            bgColor = Color(0xFFECFDF5),
            borderColor = SproutEmerald.copy(alpha = 0.65f),
            textColor = PondDeep
        )

        val tableTop = 34.dp.toPx()
        val tableH = (size.height - tableTop - 6.dp.toPx()).coerceAtLeast(60.dp.toPx())
        val tableW = size.width - padX * 2f

        drawRoundRect(
            color = Color.White,
            topLeft = Offset(padX, tableTop),
            size = Size(tableW, tableH),
            cornerRadius = CornerRadius(12.dp.toPx())
        )
        drawRoundRect(
            color = SkyCerulean.copy(alpha = 0.45f),
            topLeft = Offset(padX, tableTop),
            size = Size(tableW, tableH),
            cornerRadius = CornerRadius(12.dp.toPx()),
            style = Stroke(1.6.dp.toPx())
        )

        val rowH = tableH / rows
        val splitX = padX + tableW * 0.30f
        drawLine(
            color = SkyCerulean.copy(alpha = 0.35f),
            start = Offset(splitX, tableTop),
            end = Offset(splitX, tableTop + tableH),
            strokeWidth = 1.4.dp.toPx()
        )

        val unit = v.keyUnit.coerceAtLeast(1)
        val maxSymbols = v.values.maxOfOrNull { (it + unit - 1) / unit }?.coerceAtLeast(1) ?: 1
        val availW = tableW - (splitX - padX) - 16.dp.toPx()
        val slotW = min(rowH * 0.78f, availW / maxSymbols.toFloat())
        val symR = (slotW * 0.38f).coerceIn(7.dp.toPx(), 13.dp.toPx())

        val palette = listOf(SproutEmerald, SkyCerulean, SunnyAmber, LotusPink)

        for (i in 0 until rows) {
            val yTop = tableTop + i * rowH
            val cy = yTop + rowH / 2f
            if (i > 0) {
                drawLine(
                    color = SkyCerulean.copy(alpha = 0.22f),
                    start = Offset(padX + 4.dp.toPx(), yTop),
                    end = Offset(padX + tableW - 4.dp.toPx(), yTop),
                    strokeWidth = 1.dp.toPx()
                )
            }
            drawTextCentered(
                text = v.labels[i],
                x = padX + (splitX - padX) / 2f,
                y = cy,
                textSizePx = 12.5.sp.toPx(),
                colorInt = InkCharcoal.toArgbInt()
            )

            val value = v.values[i].coerceAtLeast(0)
            val fullCount = value / unit
            val hasHalf = (value % unit) > 0
            val color = palette[i % palette.size]

            for (s in 0 until fullCount) {
                val sx = splitX + 12.dp.toPx() + symR + s * slotW
                drawPictogramSymbol(Offset(sx, cy), symR, color, halfOnly = false)
            }
            if (hasHalf) {
                val sx = splitX + 12.dp.toPx() + symR + fullCount * slotW
                drawPictogramSymbol(Offset(sx, cy), symR, color, halfOnly = true)
            }
        }
    }

    private fun DrawScope.drawPictogramSymbol(
        center: Offset,
        radius: Float,
        color: Color,
        halfOnly: Boolean
    ) {
        if (halfOnly) {
            clipRect(
                left = center.x - radius - 2f,
                top = center.y - radius - 2f,
                right = center.x,
                bottom = center.y + radius + 2f
            ) {
                drawCircle(color = color.copy(alpha = 0.88f), radius = radius, center = center)
                drawCircle(color = Color.White.copy(alpha = 0.45f), radius = radius * 0.32f, center = Offset(center.x - radius * 0.30f, center.y - radius * 0.30f))
                drawCircle(color = PondDeep.copy(alpha = 0.55f), radius = radius, center = center, style = Stroke(1.5.dp.toPx()))
            }
            // Crisp vertical cut line so half-symbol is unmistakable
            drawLine(
                color = PondDeep.copy(alpha = 0.75f),
                start = Offset(center.x, center.y - radius),
                end = Offset(center.x, center.y + radius),
                strokeWidth = 1.5.dp.toPx()
            )
        } else {
            drawCircle(color = color.copy(alpha = 0.88f), radius = radius, center = center)
            drawCircle(color = Color.White.copy(alpha = 0.45f), radius = radius * 0.32f, center = Offset(center.x - radius * 0.30f, center.y - radius * 0.30f))
            drawCircle(color = PondDeep.copy(alpha = 0.55f), radius = radius, center = center, style = Stroke(1.5.dp.toPx()))
        }
    }

    // ==================== 3. VENN DIAGRAM ====================

    fun DrawScope.drawVennDiagram(v: QuestionVisual.VennDiagram, ink: Color, pondPhase: Float) {
        drawPondDiagramAmbiance(pondPhase, tint = SkyCerulean, intensity = 0.65f)

        val pad = 8.dp.toPx()
        // Outer universal frame
        drawRoundRect(
            color = Color.White.copy(alpha = 0.90f),
            topLeft = Offset(pad, pad),
            size = Size(size.width - pad * 2f, size.height - pad * 2f),
            cornerRadius = CornerRadius(14.dp.toPx())
        )
        drawRoundRect(
            color = InkCharcoal.copy(alpha = 0.25f),
            topLeft = Offset(pad, pad),
            size = Size(size.width - pad * 2f, size.height - pad * 2f),
            cornerRadius = CornerRadius(14.dp.toPx()),
            style = Stroke(1.4.dp.toPx())
        )

        val cy = size.height * 0.56f
        val r = min(size.width * 0.28f, size.height * 0.37f)
        val sep = r * 0.62f
        val leftC = Offset(size.width / 2f - sep, cy)
        val rightC = Offset(size.width / 2f + sep, cy)

        // Left & right overlapping rings
        drawCircle(SkyCerulean.copy(alpha = 0.16f), r, leftC)
        drawCircle(SproutEmerald.copy(alpha = 0.16f), r, rightC)
        drawCircle(SkyCerulean, r, leftC, style = Stroke(2.4.dp.toPx()))
        drawCircle(SproutEmerald, r, rightC, style = Stroke(2.4.dp.toPx()))

        // Ring titles above circles
        drawTextCentered(v.leftLabel, leftC.x - r * 0.18f, pad + 16.dp.toPx(), 12.sp.toPx(), Color(0xFF0369A1).toArgbInt())
        drawTextCentered(v.rightLabel, rightC.x + r * 0.18f, pad + 16.dp.toPx(), 12.sp.toPx(), PondDeep.toArgbInt())

        // Draw items neatly stacked inside each region
        fun drawRegionItems(items: List<String>, cx: Float, startY: Float, colorInt: Int) {
            if (items.isEmpty()) return
            val stepY = (r * 0.42f).coerceIn(15.dp.toPx(), 21.dp.toPx())
            val topY = startY - ((items.size - 1) * stepY) / 2f
            val txtSize = if (items.size >= 4) 11.5.sp.toPx() else 13.5.sp.toPx()
            items.forEachIndexed { idx, item ->
                drawTextCentered(item, cx, topY + idx * stepY, txtSize, colorInt)
            }
        }

        drawRegionItems(v.leftOnly, leftC.x - r * 0.38f, cy, InkCharcoal.toArgbInt())
        if (v.hideOverlapItems) {
            drawCircle(GentleCoral, 14.dp.toPx(), Offset(size.width / 2f, cy))
            drawTextCentered("?", size.width / 2f, cy, 16.sp.toPx(), android.graphics.Color.WHITE)
        } else {
            drawRegionItems(v.both, size.width / 2f, cy, BerryPlum.toArgbInt())
        }
        drawRegionItems(v.rightOnly, rightC.x + r * 0.38f, cy, InkCharcoal.toArgbInt())

        if (v.outside.isNotEmpty()) {
            drawTextCentered(
                text = "Outside: ${v.outside.joinToString(", ")}",
                x = size.width / 2f,
                y = size.height - pad - 10.dp.toPx(),
                textSizePx = 11.5.sp.toPx(),
                colorInt = InkCharcoal.copy(alpha = 0.78f).toArgbInt()
            )
        }
    }

    // ==================== 4. LINES & RELATIONSHIPS ====================

    fun DrawScope.drawLineRelation(v: QuestionVisual.LineRelationDiagram, ink: Color, pondPhase: Float) {
        drawPondDiagramAmbiance(pondPhase, tint = SkyCerulean, intensity = 0.75f)

        // Subtle square grid backdrop so horizontal/vertical/perpendicular are visually crystal clear
        val gridStep = 22.dp.toPx()
        val gridColor = SkyCerulean.copy(alpha = 0.14f)
        var gx = gridStep
        while (gx < size.width) {
            drawLine(gridColor, Offset(gx, 0f), Offset(gx, size.height), 1.dp.toPx())
            gx += gridStep
        }
        var gy = gridStep
        while (gy < size.height) {
            drawLine(gridColor, Offset(0f, gy), Offset(size.width, gy), 1.dp.toPx())
            gy += gridStep
        }

        val cx = size.width / 2f
        val cy = size.height / 2f
        val strokeW = 4.2.dp.toPx()

        when (v.relationType) {
            LineRelationType.HORIZONTAL -> {
                val x1 = size.width * 0.16f
                val x2 = size.width * 0.84f
                drawLine(SkyCerulean, Offset(x1, cy), Offset(x2, cy), strokeW, StrokeCap.Round)
                drawArrowTip(Offset(x1, cy), PI.toFloat(), SkyCerulean)
                drawArrowTip(Offset(x2, cy), 0f, SkyCerulean)
            }
            LineRelationType.VERTICAL -> {
                val y1 = size.height * 0.14f
                val y2 = size.height * 0.86f
                drawLine(SproutEmerald, Offset(cx, y1), Offset(cx, y2), strokeW, StrokeCap.Round)
                drawArrowTip(Offset(cx, y1), (-PI / 2.0).toFloat(), SproutEmerald)
                drawArrowTip(Offset(cx, y2), (PI / 2.0).toFloat(), SproutEmerald)
            }
            LineRelationType.DIAGONAL -> {
                val p1 = Offset(size.width * 0.22f, size.height * 0.78f)
                val p2 = Offset(size.width * 0.78f, size.height * 0.22f)
                drawLine(SunnyAmber, p1, p2, strokeW, StrokeCap.Round)
                val ang = atan2(p2.y - p1.y, p2.x - p1.x)
                drawArrowTip(p2, ang, SunnyAmber)
                drawArrowTip(p1, ang + PI.toFloat(), SunnyAmber)
            }
            LineRelationType.PARALLEL -> {
                val sep = 26.dp.toPx()
                val x1 = size.width * 0.18f
                val x2 = size.width * 0.82f
                val dy = -16.dp.toPx()
                val a1 = Offset(x1, cy - sep / 2f - dy / 2f)
                val a2 = Offset(x2, cy - sep / 2f + dy / 2f)
                val b1 = Offset(x1, cy + sep / 2f - dy / 2f)
                val b2 = Offset(x2, cy + sep / 2f + dy / 2f)
                drawLine(SkyCerulean, a1, a2, strokeW, StrokeCap.Round)
                drawLine(SproutEmerald, b1, b2, strokeW, StrokeCap.Round)
                val ang = atan2(a2.y - a1.y, a2.x - a1.x)
                // Parallel chevron markers at midpoint
                drawArrowTip(Offset((a1.x + a2.x) / 2f, (a1.y + a2.y) / 2f), ang, PondDeep)
                drawArrowTip(Offset((b1.x + b2.x) / 2f, (b1.y + b2.y) / 2f), ang, PondDeep)
            }
            LineRelationType.PERPENDICULAR -> {
                val halfW = size.width * 0.30f
                val halfH = size.height * 0.36f
                drawLine(SkyCerulean, Offset(cx - halfW, cy), Offset(cx + halfW, cy), strokeW, StrokeCap.Round)
                drawLine(SproutEmerald, Offset(cx, cy - halfH), Offset(cx, cy + halfH), strokeW, StrokeCap.Round)
                // Right-angle square marker
                val box = 16.dp.toPx()
                drawRect(FrogGold.copy(alpha = 0.38f), Offset(cx, cy - box), Size(box, box))
                drawRect(SunnyAmber, Offset(cx, cy - box), Size(box, box), style = Stroke(2.2.dp.toPx()))
            }
        }
    }

    private fun DrawScope.drawArrowTip(tip: Offset, angleRad: Float, color: Color) {
        val len = 10.dp.toPx()
        val spread = 0.48f
        val left = Offset(tip.x - len * cos(angleRad - spread), tip.y - len * sin(angleRad - spread))
        val right = Offset(tip.x - len * cos(angleRad + spread), tip.y - len * sin(angleRad + spread))
        drawLine(color, tip, left, 3.dp.toPx(), StrokeCap.Round)
        drawLine(color, tip, right, 3.dp.toPx(), StrokeCap.Round)
    }

    // ==================== 5. POLYGON CLASSIFICATION ====================

    fun DrawScope.drawPolygonClassify(v: QuestionVisual.PolygonClassifyDiagram, ink: Color, pondPhase: Float) {
        drawPondDiagramAmbiance(pondPhase, tint = SproutEmerald, intensity = 0.75f)

        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = min(size.width, size.height) * 0.36f

        val pts: List<Offset> = when (v.polygonKind) {
            PolygonKind.EQUILATERAL_TRIANGLE -> listOf(
                Offset(cx, cy - r),
                Offset(cx + r * 0.866f, cy + r * 0.55f),
                Offset(cx - r * 0.866f, cy + r * 0.55f)
            )
            PolygonKind.ISOSCELES_TRIANGLE -> listOf(
                Offset(cx, cy - r * 1.05f),
                Offset(cx + r * 0.56f, cy + r * 0.75f),
                Offset(cx - r * 0.56f, cy + r * 0.75f)
            )
            PolygonKind.SCALENE_TRIANGLE -> listOf(
                Offset(cx - r * 0.32f, cy - r * 0.88f),
                Offset(cx + r * 1.15f, cy + r * 0.65f),
                Offset(cx - r * 0.95f, cy + r * 0.45f)
            )
            PolygonKind.RIGHT_ANGLED_TRIANGLE -> listOf(
                Offset(cx - r * 0.75f, cy - r * 0.85f),
                Offset(cx + r * 0.95f, cy + r * 0.72f),
                Offset(cx - r * 0.75f, cy + r * 0.72f)
            )
            PolygonKind.PARALLELOGRAM -> listOf(
                Offset(cx - r * 0.72f, cy - r * 0.58f),
                Offset(cx + r * 1.08f, cy - r * 0.58f),
                Offset(cx + r * 0.72f, cy + r * 0.58f),
                Offset(cx - r * 1.08f, cy + r * 0.58f)
            )
            PolygonKind.RHOMBUS -> listOf(
                Offset(cx, cy - r * 0.98f),
                Offset(cx + r * 0.72f, cy),
                Offset(cx, cy + r * 0.98f),
                Offset(cx - r * 0.72f, cy)
            )
            PolygonKind.TRAPEZIUM -> listOf(
                Offset(cx - r * 0.55f, cy - r * 0.62f),
                Offset(cx + r * 0.55f, cy - r * 0.62f),
                Offset(cx + r * 1.08f, cy + r * 0.62f),
                Offset(cx - r * 1.08f, cy + r * 0.62f)
            )
            PolygonKind.KITE -> listOf(
                Offset(cx, cy - r * 0.98f),
                Offset(cx + r * 0.68f, cy - r * 0.16f),
                Offset(cx, cy + r * 1.04f),
                Offset(cx - r * 0.68f, cy - r * 0.16f)
            )
            PolygonKind.REGULAR_PENTAGON -> regularPolygon(cx, cy, r * 0.95f, 5)
            PolygonKind.IRREGULAR_PENTAGON -> listOf(
                Offset(cx - r * 0.25f, cy - r * 0.92f),
                Offset(cx + r * 0.95f, cy - r * 0.42f),
                Offset(cx + r * 0.62f, cy + r * 0.78f),
                Offset(cx - r * 0.92f, cy + r * 0.72f),
                Offset(cx - r * 0.85f, cy - r * 0.18f)
            )
            PolygonKind.REGULAR_HEXAGON -> regularPolygon(cx, cy, r * 0.95f, 6)
            PolygonKind.IRREGULAR_HEXAGON -> listOf(
                Offset(cx - r * 0.50f, cy - r * 0.88f),
                Offset(cx + r * 0.82f, cy - r * 0.72f),
                Offset(cx + r * 1.05f, cy + r * 0.10f),
                Offset(cx + r * 0.45f, cy + r * 0.85f),
                Offset(cx - r * 0.88f, cy + r * 0.68f),
                Offset(cx - r * 0.95f, cy - r * 0.12f)
            )
        }

        val path = Path().apply {
            pts.forEachIndexed { idx, p -> if (idx == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y) }
            close()
        }
        drawPath(
            path,
            Brush.linearGradient(listOf(PondLilyBright.copy(alpha = 0.30f), SkyCerulean.copy(alpha = 0.30f)))
        )
        drawPath(path, SkyCerulean, style = Stroke(3.2.dp.toPx(), join = StrokeJoin.Round))

        if (v.showTickMarks) {
            when (v.polygonKind) {
                PolygonKind.EQUILATERAL_TRIANGLE -> {
                    for (i in 0..2) drawSideTicks(pts[i], pts[(i + 1) % 3], 1, PondDeep)
                }
                PolygonKind.ISOSCELES_TRIANGLE -> {
                    drawSideTicks(pts[0], pts[1], 1, PondDeep)
                    drawSideTicks(pts[2], pts[0], 1, PondDeep)
                }
                PolygonKind.RIGHT_ANGLED_TRIANGLE -> {
                    val corner = pts[2]
                    val box = 15.dp.toPx()
                    drawRect(FrogGold.copy(alpha = 0.35f), Offset(corner.x, corner.y - box), Size(box, box))
                    drawRect(SunnyAmber, Offset(corner.x, corner.y - box), Size(box, box), style = Stroke(2.dp.toPx()))
                }
                PolygonKind.RHOMBUS -> {
                    for (i in 0..3) drawSideTicks(pts[i], pts[(i + 1) % 4], 1, PondDeep)
                }
                PolygonKind.PARALLELOGRAM -> {
                    drawSideTicks(pts[0], pts[1], 1, PondDeep)
                    drawSideTicks(pts[2], pts[3], 1, PondDeep)
                    drawSideTicks(pts[1], pts[2], 2, SunnyAmber)
                    drawSideTicks(pts[3], pts[0], 2, SunnyAmber)
                }
                PolygonKind.TRAPEZIUM -> {
                    drawArrowTip(midpoint(pts[0], pts[1]), 0f, PondDeep)
                    drawArrowTip(midpoint(pts[3], pts[2]), 0f, PondDeep)
                }
                PolygonKind.KITE -> {
                    drawSideTicks(pts[0], pts[1], 1, PondDeep)
                    drawSideTicks(pts[3], pts[0], 1, PondDeep)
                    drawSideTicks(pts[1], pts[2], 2, SunnyAmber)
                    drawSideTicks(pts[2], pts[3], 2, SunnyAmber)
                }
                PolygonKind.REGULAR_PENTAGON, PolygonKind.REGULAR_HEXAGON -> {
                    for (i in pts.indices) drawSideTicks(pts[i], pts[(i + 1) % pts.size], 1, PondDeep)
                }
                else -> Unit
            }
        }

        pts.forEach { p ->
            drawCircle(Color.White, 5.dp.toPx(), p)
            drawCircle(SproutEmerald, 3.6.dp.toPx(), p)
        }
    }

    private fun regularPolygon(cx: Float, cy: Float, r: Float, sides: Int): List<Offset> =
        (0 until sides).map { i ->
            val ang = -PI / 2.0 + (2.0 * PI * i / sides)
            Offset(cx + (r * cos(ang)).toFloat(), cy + (r * sin(ang)).toFloat())
        }

    private fun midpoint(a: Offset, b: Offset): Offset = Offset((a.x + b.x) / 2f, (a.y + b.y) / 2f)

    private fun DrawScope.drawSideTicks(a: Offset, b: Offset, count: Int, color: Color) {
        val mid = midpoint(a, b)
        val dx = b.x - a.x
        val dy = b.y - a.y
        val len = kotlin.math.hypot(dx.toDouble(), dy.toDouble()).toFloat().coerceAtLeast(1f)
        val ux = dx / len
        val uy = dy / len
        val nx = -uy
        val ny = ux
        val tickHalf = 5.5.dp.toPx()
        val gap = 4.dp.toPx()
        for (i in 0 until count) {
            val offsetAlong = (i - (count - 1) / 2f) * gap
            val cx = mid.x + ux * offsetAlong
            val cy = mid.y + uy * offsetAlong
            drawLine(
                color = color,
                start = Offset(cx - nx * tickHalf, cy - ny * tickHalf),
                end = Offset(cx + nx * tickHalf, cy + ny * tickHalf),
                strokeWidth = 2.2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }

    // ==================== 6. 3D SHAPE NETS ====================

    fun DrawScope.drawNet3D(v: QuestionVisual.Net3DDiagram, ink: Color, pondPhase: Float) {
        drawPondDiagramAmbiance(pondPhase, tint = SunnyAmber, intensity = 0.65f)

        val cx = size.width / 2f
        val cy = size.height / 2f
        val fill = Color(0xFFD1FAE5)
        val altFill = Color(0xFFBAE6FD)
        val border = PondDeep
        val foldDash = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx()), 0f)

        fun drawFaceRect(left: Float, top: Float, w: Float, h: Float, faceColor: Color = fill) {
            drawRect(faceColor, Offset(left, top), Size(w, h))
            drawRect(border, Offset(left, top), Size(w, h), style = Stroke(2.dp.toPx()))
        }

        fun drawFoldLine(a: Offset, b: Offset) {
            drawLine(SunnyAmber, a, b, 2.dp.toPx(), pathEffect = foldDash)
        }

        when (v.solidType) {
            Solid3DType.CUBE -> {
                val s = min(size.width / 5.4f, size.height / 3.8f)
                val startX = cx - s * 2f
                val midY = cy - s * 0.5f
                val topCol = if (v.variant % 2 == 0) 1 else 0
                val botCol = if (v.variant % 2 == 0) 1 else 2
                // 4 horizontal squares
                for (c in 0..3) {
                    drawFaceRect(startX + c * s, midY, s, s, if (c % 2 == 0) fill else altFill)
                }
                drawFaceRect(startX + topCol * s, midY - s, s, s, altFill)
                drawFaceRect(startX + botCol * s, midY + s, s, s, altFill)
                for (c in 1..3) {
                    drawFoldLine(Offset(startX + c * s, midY), Offset(startX + c * s, midY + s))
                }
                drawFoldLine(Offset(startX + topCol * s, midY), Offset(startX + (topCol + 1) * s, midY))
                drawFoldLine(Offset(startX + botCol * s, midY + s), Offset(startX + (botCol + 1) * s, midY + s))
            }
            Solid3DType.CUBOID -> {
                val u = min(size.width / 7.2f, size.height / 4.2f)
                val longW = u * 1.85f
                val shortW = u * 1.05f
                val h = u * 1.15f
                val totalW = longW * 2 + shortW * 2
                val x0 = cx - totalW / 2f
                val y0 = cy - h / 2f
                val widths = listOf(shortW, longW, shortW, longW)
                var curX = x0
                widths.forEachIndexed { idx, w ->
                    drawFaceRect(curX, y0, w, h, if (idx % 2 == 0) altFill else fill)
                    if (idx > 0) drawFoldLine(Offset(curX, y0), Offset(curX, y0 + h))
                    curX += w
                }
                val midX = x0 + shortW
                drawFaceRect(midX, y0 - shortW, longW, shortW, altFill)
                drawFaceRect(midX, y0 + h, longW, shortW, altFill)
                drawFoldLine(Offset(midX, y0), Offset(midX + longW, y0))
                drawFoldLine(Offset(midX, y0 + h), Offset(midX + longW, y0 + h))
            }
            Solid3DType.SQUARE_PYRAMID -> {
                val s = min(size.width, size.height) * 0.25f
                val half = s / 2f
                val triH = s * 0.92f
                drawFaceRect(cx - half, cy - half, s, s, altFill)
                val triangles = listOf(
                    listOf(Offset(cx - half, cy - half), Offset(cx + half, cy - half), Offset(cx, cy - half - triH)),
                    listOf(Offset(cx + half, cy - half), Offset(cx + half, cy + half), Offset(cx + half + triH, cy)),
                    listOf(Offset(cx + half, cy + half), Offset(cx - half, cy + half), Offset(cx, cy + half + triH)),
                    listOf(Offset(cx - half, cy + half), Offset(cx - half, cy - half), Offset(cx - half - triH, cy))
                )
                triangles.forEach { t ->
                    val p = Path().apply {
                        moveTo(t[0].x, t[0].y); lineTo(t[1].x, t[1].y); lineTo(t[2].x, t[2].y); close()
                    }
                    drawPath(p, fill)
                    drawPath(p, border, style = Stroke(2.dp.toPx(), join = StrokeJoin.Round))
                    drawFoldLine(t[0], t[1])
                }
            }
            Solid3DType.TETRAHEDRON -> {
                val side = min(size.width, size.height) * 0.40f
                val h = side * 0.866f
                // Outer big equilateral triangle divided into 4 congruent equilateral triangles
                val top = Offset(cx, cy - h * 0.92f)
                val bl = Offset(cx - side, cy + h * 0.82f)
                val br = Offset(cx + side, cy + h * 0.82f)
                val m1 = midpoint(top, bl)
                val m2 = midpoint(top, br)
                val m3 = midpoint(bl, br)
                val outer = Path().apply { moveTo(top.x, top.y); lineTo(br.x, br.y); lineTo(bl.x, bl.y); close() }
                drawPath(outer, fill)
                val inner = Path().apply { moveTo(m1.x, m1.y); lineTo(m2.x, m2.y); lineTo(m3.x, m3.y); close() }
                drawPath(inner, altFill)
                drawPath(outer, border, style = Stroke(2.2.dp.toPx(), join = StrokeJoin.Round))
                drawFoldLine(m1, m2); drawFoldLine(m2, m3); drawFoldLine(m3, m1)
            }
            Solid3DType.TRIANGULAR_PRISM -> {
                val rectW = min(size.width * 0.20f, 54.dp.toPx())
                val rectH = size.height * 0.56f
                val x0 = cx - rectW * 1.5f
                val y0 = cy - rectH / 2f
                for (i in 0..2) {
                    drawFaceRect(x0 + i * rectW, y0, rectW, rectH, if (i == 1) fill else altFill)
                    if (i > 0) drawFoldLine(Offset(x0 + i * rectW, y0), Offset(x0 + i * rectW, y0 + rectH))
                }
                val triH = rectW * 0.82f
                val midLeft = x0 + rectW
                val midRight = x0 + rectW * 2f
                val topTri = Path().apply {
                    moveTo(midLeft, y0); lineTo(midRight, y0); lineTo(cx, y0 - triH); close()
                }
                val botTri = Path().apply {
                    moveTo(midLeft, y0 + rectH); lineTo(midRight, y0 + rectH); lineTo(cx, y0 + rectH + triH); close()
                }
                listOf(topTri, botTri).forEach { tp ->
                    drawPath(tp, Color(0xFFFEF3C7))
                    drawPath(tp, border, style = Stroke(2.dp.toPx(), join = StrokeJoin.Round))
                }
                drawFoldLine(Offset(midLeft, y0), Offset(midRight, y0))
                drawFoldLine(Offset(midLeft, y0 + rectH), Offset(midRight, y0 + rectH))
            }
            Solid3DType.CYLINDER -> {
                val rectW = size.width * 0.54f
                val rectH = size.height * 0.36f
                val r = (size.height * 0.21f).coerceAtMost(rectW * 0.24f)
                drawFaceRect(cx - rectW / 2f, cy - rectH / 2f, rectW, rectH, fill)
                val topC = Offset(cx - rectW * 0.12f, cy - rectH / 2f - r)
                val botC = Offset(cx + rectW * 0.12f, cy + rectH / 2f + r)
                listOf(topC, botC).forEach { c ->
                    drawCircle(altFill, r, c)
                    drawCircle(border, r, c, style = Stroke(2.dp.toPx()))
                }
            }
            Solid3DType.CONE, Solid3DType.SPHERE -> {
                val fanR = min(size.width, size.height) * 0.42f
                val apex = Offset(cx, cy - fanR * 0.55f)
                val fanPath = Path().apply {
                    moveTo(apex.x, apex.y)
                    arcTo(
                        rect = androidx.compose.ui.geometry.Rect(apex.x - fanR, apex.y - fanR, apex.x + fanR, apex.y + fanR),
                        startAngleDegrees = 35f,
                        sweepAngleDegrees = 110f,
                        forceMoveTo = false
                    )
                    close()
                }
                drawPath(fanPath, fill)
                drawPath(fanPath, border, style = Stroke(2.dp.toPx(), join = StrokeJoin.Round))
                val baseR = fanR * 0.36f
                val baseC = Offset(cx, apex.y + fanR + baseR)
                drawCircle(altFill, baseR, baseC)
                drawCircle(border, baseR, baseC, style = Stroke(2.dp.toPx()))
            }
        }
    }

    // ==================== 7. RECTILINEAR L-SHAPE (AREA & PERIMETER) ====================

    fun DrawScope.drawRectilinearLShape(v: QuestionVisual.RectilinearLShapeDiagram, ink: Color, pondPhase: Float) {
        drawPondDiagramAmbiance(pondPhase, tint = SkyCerulean, intensity = 0.7f)

        val padX = 52.dp.toPx()
        val padY = 30.dp.toPx()
        val availW = (size.width - padX * 2f).coerceAtLeast(60.dp.toPx())
        val availH = (size.height - padY * 2f).coerceAtLeast(60.dp.toPx())

        val scale = min(availW / v.totalWidth.toFloat(), availH / v.totalHeight.toFloat())
        val w = v.totalWidth * scale
        val h = v.totalHeight * scale
        val cutW = v.cutWidth * scale
        val cutH = v.cutHeight * scale

        val left = (size.width - w) / 2f
        val top = (size.height - h) / 2f + 4.dp.toPx()
        val innerX = left + (w - cutW)
        val innerY = top + cutH

        // Classic L-shape (top-right corner cut out)
        val pts = listOf(
            Offset(left, top),
            Offset(innerX, top),
            Offset(innerX, innerY),
            Offset(left + w, innerY),
            Offset(left + w, top + h),
            Offset(left, top + h)
        )
        val path = Path().apply {
            pts.forEachIndexed { i, p -> if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y) }
            close()
        }
        drawPath(
            path,
            if (v.emphasiseArea) {
                Brush.linearGradient(listOf(PondLilyBright.copy(alpha = 0.60f), SproutEmerald.copy(alpha = 0.48f)))
            } else {
                Brush.linearGradient(listOf(PondLilyBright.copy(alpha = 0.30f), SkyCerulean.copy(alpha = 0.30f)))
            }
        )
        drawPath(
            path,
            if (v.emphasisePerimeter) SunnyAmber else SkyCerulean,
            style = Stroke(if (v.emphasisePerimeter) 5.dp.toPx() else 3.dp.toPx(), join = StrokeJoin.Round)
        )

        val pillPx = 12.5.sp.toPx()
        val topBarW = v.totalWidth - v.cutWidth
        val rightBarH = v.totalHeight - v.cutHeight

        // Outer full dimensions: bottom & left
        drawDimensionPill("${v.totalWidth} ${v.unit}", left + w / 2f, top + h + 15.dp.toPx(), pillPx)
        drawDimensionPill("${v.totalHeight} ${v.unit}", left - 26.dp.toPx(), top + h / 2f, pillPx)
        // Top horizontal segment & right vertical segment
        drawDimensionPill("$topBarW ${v.unit}", (left + innerX) / 2f, top - 14.dp.toPx(), pillPx)
        drawDimensionPill("$rightBarH ${v.unit}", left + w + 26.dp.toPx(), (innerY + top + h) / 2f, pillPx)

        if (!v.hideInnerDims) {
            drawDimensionPill("${v.cutHeight} ${v.unit}", innerX + 24.dp.toPx(), (top + innerY) / 2f, 11.5.sp.toPx(), borderColor = SunnyAmber)
            drawDimensionPill("${v.cutWidth} ${v.unit}", (innerX + left + w) / 2f, innerY - 13.dp.toPx(), 11.5.sp.toPx(), borderColor = SunnyAmber)
        } else {
            drawDimensionPill("?", innerX + 18.dp.toPx(), (top + innerY) / 2f, 11.5.sp.toPx(), bgColor = GentleCoral, borderColor = Color.White, textColor = Color.White)
            drawDimensionPill("?", (innerX + left + w) / 2f, innerY - 13.dp.toPx(), 11.5.sp.toPx(), bgColor = GentleCoral, borderColor = Color.White, textColor = Color.White)
        }
    }

    // ==================== 8. TRIANGLE AREA DIAGRAM ====================

    fun DrawScope.drawTriangleArea(v: QuestionVisual.TriangleAreaDiagram, ink: Color, pondPhase: Float) {
        drawPondDiagramAmbiance(pondPhase, tint = SproutEmerald, intensity = 0.7f)

        val baseW = size.width * 0.54f
        val triH = size.height * 0.56f
        val baseY = size.height * 0.76f
        val leftX = (size.width - baseW) / 2f
        val rightX = leftX + baseW
        val apexX = if (v.isRightAngled) leftX else leftX + baseW * 0.38f
        val apexY = baseY - triH

        val path = Path().apply {
            moveTo(leftX, baseY)
            lineTo(rightX, baseY)
            lineTo(apexX, apexY)
            close()
        }
        drawPath(
            path,
            Brush.linearGradient(listOf(PondLilyBright.copy(alpha = 0.32f), SkyCerulean.copy(alpha = 0.28f)))
        )
        drawPath(path, SkyCerulean, style = Stroke(3.2.dp.toPx(), join = StrokeJoin.Round))

        // Dashed perpendicular height line + right-angle box
        val dash = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx()), 0f)
        if (!v.isRightAngled) {
            drawLine(GentleCoral, Offset(apexX, apexY), Offset(apexX, baseY), 2.4.dp.toPx(), pathEffect = dash)
        }
        val box = 13.dp.toPx()
        drawRect(FrogGold.copy(alpha = 0.40f), Offset(apexX, baseY - box), Size(box, box))
        drawRect(SunnyAmber, Offset(apexX, baseY - box), Size(box, box), style = Stroke(1.8.dp.toPx()))

        val pillPx = 13.5.sp.toPx()
        drawDimensionPill("${v.base} ${v.unit}", (leftX + rightX) / 2f, baseY + 17.dp.toPx(), pillPx)
        val hLabelX = if (v.isRightAngled) leftX - 30.dp.toPx() else apexX + 30.dp.toPx()
        drawDimensionPill("${v.height} ${v.unit}", hLabelX, (apexY + baseY) / 2f, pillPx, borderColor = GentleCoral)
    }

    // ==================== 9. PARALLELOGRAM AREA DIAGRAM ====================

    fun DrawScope.drawParallelogramArea(v: QuestionVisual.ParallelogramAreaDiagram, ink: Color, pondPhase: Float) {
        drawPondDiagramAmbiance(pondPhase, tint = SkyCerulean, intensity = 0.7f)

        val baseW = size.width * 0.46f
        val slantDx = size.width * 0.13f
        val paraH = size.height * 0.54f
        val baseY = size.height * 0.76f
        val topY = baseY - paraH
        val blX = (size.width - baseW - slantDx) / 2f
        val brX = blX + baseW
        val tlX = blX + slantDx
        val trX = brX + slantDx

        val path = Path().apply {
            moveTo(blX, baseY)
            lineTo(brX, baseY)
            lineTo(trX, topY)
            lineTo(tlX, topY)
            close()
        }
        drawPath(
            path,
            Brush.linearGradient(listOf(SkyCerulean.copy(alpha = 0.28f), PondLilyBright.copy(alpha = 0.32f)))
        )
        drawPath(path, SkyCerulean, style = Stroke(3.2.dp.toPx(), join = StrokeJoin.Round))

        // Dashed perpendicular height line from top-left vertex to base
        val dash = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx()), 0f)
        drawLine(GentleCoral, Offset(tlX, topY), Offset(tlX, baseY), 2.4.dp.toPx(), pathEffect = dash)
        val box = 13.dp.toPx()
        drawRect(FrogGold.copy(alpha = 0.40f), Offset(tlX, baseY - box), Size(box, box))
        drawRect(SunnyAmber, Offset(tlX, baseY - box), Size(box, box), style = Stroke(1.8.dp.toPx()))

        val pillPx = 13.5.sp.toPx()
        drawDimensionPill("${v.base} ${v.unit}", (blX + brX) / 2f, baseY + 17.dp.toPx(), pillPx)
        drawDimensionPill("${v.height} ${v.unit}", tlX + 28.dp.toPx(), (topY + baseY) / 2f, pillPx, borderColor = GentleCoral)

        v.slantSide?.let { slant ->
            drawDimensionPill(
                text = "$slant ${v.unit}",
                cx = (brX + trX) / 2f + 26.dp.toPx(),
                cy = (baseY + topY) / 2f,
                textSizePx = 12.5.sp.toPx(),
                borderColor = InkCharcoal.copy(alpha = 0.45f)
            )
        }
    }
}
