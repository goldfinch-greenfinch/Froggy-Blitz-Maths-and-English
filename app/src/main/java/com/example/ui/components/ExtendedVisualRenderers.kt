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
import com.example.domain.model.ShapeType
import com.example.domain.model.Solid3DType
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
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Custom Jetpack Compose Canvas renderers for the 6 extended UK Primary
 * visual diagrams: Doubles Mirror, Pond Weighing Dial Scales, Symmetry,
 * Shaded 3D Solids, Pond Weather Thermometer, and Pond Map Coordinate Grids.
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
        with(RulerAndMeasureVisualRenderers) {
            drawPondDiagramAmbiance(pondPhase, tint = SkyCerulean, intensity = 0.9f)
        }
        val midX = size.width / 2f
        // Shimmering pond reflection beam along the vertical symmetry axis
        drawLine(
            color = SkyCerulean.copy(alpha = 0.16f),
            start = Offset(midX, 8.dp.toPx()),
            end = Offset(midX, size.height - 8.dp.toPx()),
            strokeWidth = 9.dp.toPx(),
            cap = StrokeCap.Round
        )
        val dash = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 6.dp.toPx()), 0f)
        drawLine(
            color = SkyCerulean.copy(alpha = 0.85f),
            start = Offset(midX, 8.dp.toPx()),
            end = Offset(midX, size.height - 8.dp.toPx()),
            strokeWidth = 2.6.dp.toPx(),
            pathEffect = dash,
            cap = StrokeCap.Round
        )
        // Twinkling reflection water glints along the mirror line
        for (g in 0..2) {
            val gy = size.height * (0.20f + g * 0.30f)
            val glAlpha = 0.35f + 0.45f * ((sin(pondPhase * 2f + g * 1.4f) + 1f) * 0.5f)
            drawCircle(Color.White.copy(alpha = glAlpha), 3.dp.toPx(), Offset(midX, gy))
        }

        val count = v.countPerSide.coerceIn(1, 6)
        val cols = if (count <= 3) count else 3
        val rows = (count + cols - 1) / cols
        val halfW = size.width * 0.44f
        val radius = min(halfW / (cols * 2.55f), size.height / (rows * 2.7f))
            .coerceIn(11.dp.toPx(), 21.dp.toPx())
        val gap = radius * 2.45f

        fun drawLilyGroup(centerX: Float, primaryGreen: Color, alpha: Float, indexOffset: Int, showBlossom: Boolean) {
            val startX = centerX - ((cols - 1) * gap) / 2f
            val startY = (size.height - (rows - 1) * gap) / 2f - (if (v.isHalving) 10.dp.toPx() else 0f)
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
            alpha = if (v.isHalving) 0.34f else 1f,
            indexOffset = count,
            showBlossom = !v.isHalving
        )
        if (v.isHalving) {
            with(RulerAndMeasureVisualRenderers) {
                drawDimensionPill(
                    text = "1 half",
                    cx = size.width * 0.25f,
                    cy = size.height - 12.dp.toPx(),
                    textSizePx = 13.5.sp.toPx(),
                    borderColor = SproutEmerald
                )
            }
        }
    }

    /**
     * Sculpted amphibian pond kitchen weighing scale with a curved weighing pan on top,
     * tiny lotus cushion, emerald-bezel dial, and razor-sharp gram ticks & pointer needle.
     */
    fun DrawScope.drawDialScale(
        v: QuestionVisual.DialScaleDiagram,
        ink: Color,
        pondPhase: Float = 0f
    ) {
        with(RulerAndMeasureVisualRenderers) {
            drawPondDiagramAmbiance(pondPhase, tint = SkyCerulean, intensity = 0.8f)
        }
        val cx = size.width / 2f
        val cy = size.height * 0.58f
        val r = min(size.width * 0.40f, size.height * 0.38f)
        val dialInk = InkCharcoal

        // Gently settling weighing pan sitting atop the scale!
        val panBounce = sin(pondPhase * 1.6f) * 1.2.dp.toPx()
        val panY = cy - r - 18.dp.toPx() + panBounce
        val panW = r * 1.48f
        // Stem connecting pan to scale housing
        drawRect(
            color = Color(0xFF94A3B8),
            topLeft = Offset(cx - 5.dp.toPx(), panY + 6.dp.toPx()),
            size = Size(10.dp.toPx(), 16.dp.toPx())
        )
        // Curved metallic weighing pan bowl
        val panPath = Path().apply {
            moveTo(cx - panW / 2f, panY)
            lineTo(cx + panW / 2f, panY)
            quadraticTo(cx + panW * 0.38f, panY + 11.dp.toPx(), cx, panY + 11.dp.toPx())
            quadraticTo(cx - panW * 0.38f, panY + 11.dp.toPx(), cx - panW / 2f, panY)
            close()
        }
        drawPath(
            panPath,
            Brush.verticalGradient(listOf(Color(0xFFF8FAFC), Color(0xFFCBD5E1), Color(0xFF94A3B8)))
        )
        drawPath(panPath, Color(0xFF64748B), style = Stroke(1.6.dp.toPx(), join = StrokeJoin.Round))
        // Cute little emerald lily leaf & dewdrop perched in the scale pan
        drawOval(
            color = PondLilyBright,
            topLeft = Offset(cx - 16.dp.toPx(), panY - 6.dp.toPx()),
            size = Size(32.dp.toPx(), 8.dp.toPx())
        )
        drawMiniLotusBloom(
            center = Offset(cx, panY - 4.dp.toPx()),
            radius = 5.5.dp.toPx(),
            petalColor = LotusPink,
            coreColor = FrogGold
        )

        // Scale base feet & cast shadow
        drawRoundRect(
            color = PondDeep.copy(alpha = 0.14f),
            topLeft = Offset(cx - r * 0.84f, cy + r * 0.86f),
            size = Size(r * 1.68f, 10.dp.toPx()),
            cornerRadius = CornerRadius(5.dp.toPx())
        )
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(SproutEmerald, PondDeep)),
            topLeft = Offset(cx - r * 0.78f, cy + r * 0.72f),
            size = Size(r * 1.56f, r * 0.32f),
            cornerRadius = CornerRadius(8.dp.toPx())
        )

        // Sculpted outer bezel & crisp dial face
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF67E8F9), SkyCerulean, PondDeep),
                center = Offset(cx - r * 0.25f, cy - r * 0.25f),
                radius = r * 1.25f
            ),
            radius = r * 1.08f,
            center = Offset(cx, cy)
        )
        drawCircle(Color.White, radius = r * 0.96f, center = Offset(cx, cy))
        drawCircle(SkyCerulean.copy(alpha = 0.28f), radius = r * 0.92f, center = Offset(cx, cy), style = Stroke(1.2.dp.toPx()))

        val totalSteps = (v.maxGrams / v.stepGrams).coerceAtLeast(4)
        for (i in 0 until totalSteps) {
            val grams = i * v.stepGrams
            val angleDeg = (grams.toDouble() / v.maxGrams.toDouble()) * 360.0 - 90.0
            val rad = Math.toRadians(angleDeg)
            val isMajor = (grams % 100 == 0) || totalSteps <= 10
            val inner = r * (if (isMajor) 0.77f else 0.85f)
            val outer = r * 0.92f
            drawLine(
                color = if (isMajor) dialInk else dialInk.copy(alpha = 0.45f),
                start = Offset(cx + (inner * cos(rad)).toFloat(), cy + (inner * sin(rad)).toFloat()),
                end = Offset(cx + (outer * cos(rad)).toFloat(), cy + (outer * sin(rad)).toFloat()),
                strokeWidth = if (isMajor) 2.2.dp.toPx() else 1.2.dp.toPx(),
                cap = StrokeCap.Round
            )
            if (isMajor && (totalSteps <= 10 || grams % 100 == 0)) {
                val tx = cx + (r * 0.61f * cos(rad)).toFloat()
                val ty = cy + (r * 0.61f * sin(rad)).toFloat()
                drawLabel("${grams}g", tx, ty, r * 0.18f, dialInk.toArgbInt())
            }
        }

        // Tapered coral scale needle (micro settle wobble <= 0.35° so reading stays 100% exact)
        val microJitterDeg = sin(pondPhase * 2f) * 0.35
        val pointerAngle = Math.toRadians((v.pointerGrams.toDouble() / v.maxGrams.toDouble()) * 360.0 - 90.0 + microJitterDeg)
        val tipX = cx + (r * 0.74f * cos(pointerAngle)).toFloat()
        val tipY = cy + (r * 0.74f * sin(pointerAngle)).toFloat()
        val tailX = cx - (r * 0.16f * cos(pointerAngle)).toFloat()
        val tailY = cy - (r * 0.16f * sin(pointerAngle)).toFloat()
        drawLine(
            color = GentleCoral,
            start = Offset(tailX, tailY),
            end = Offset(tipX, tipY),
            strokeWidth = 3.8.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawCircle(FrogGold, radius = 6.dp.toPx(), center = Offset(cx, cy))
        drawCircle(dialInk, radius = 6.dp.toPx(), center = Offset(cx, cy), style = Stroke(1.6.dp.toPx()))
    }

    fun DrawScope.drawSymmetry(
        v: QuestionVisual.SymmetryDiagram,
        ink: Color,
        pondPhase: Float = 0f
    ) {
        with(RulerAndMeasureVisualRenderers) {
            drawPondDiagramAmbiance(pondPhase, tint = BerryPlum, intensity = 0.75f)
        }
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = min(size.width, size.height) * 0.36f
        val fillBrush = Brush.linearGradient(
            colors = listOf(BerryPlum.copy(alpha = 0.30f), Color(0xFF9B8AFB).copy(alpha = 0.20f)),
            start = Offset(cx - r, cy - r),
            end = Offset(cx + r, cy + r)
        )
        val strokeW = 3.2.dp.toPx()

        when (v.shapeType) {
            ShapeType.CIRCLE -> {
                drawCircle(fillBrush, radius = r, center = Offset(cx, cy))
                drawCircle(BerryPlum, radius = r, center = Offset(cx, cy), style = Stroke(strokeW))
            }
            ShapeType.RECTANGLE -> {
                val rw = r * 2.4f
                val rh = r * 1.45f
                drawRect(fillBrush, Offset(cx - rw / 2f, cy - rh / 2f), Size(rw, rh))
                drawRect(BerryPlum, Offset(cx - rw / 2f, cy - rh / 2f), Size(rw, rh), style = Stroke(strokeW, join = StrokeJoin.Round))
            }
            ShapeType.SQUARE -> {
                val s = r * 1.75f
                drawRect(fillBrush, Offset(cx - s / 2f, cy - s / 2f), Size(s, s))
                drawRect(BerryPlum, Offset(cx - s / 2f, cy - s / 2f), Size(s, s), style = Stroke(strokeW, join = StrokeJoin.Round))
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
                drawPath(path, fillBrush)
                drawPath(path, BerryPlum, style = Stroke(strokeW, join = StrokeJoin.Round))
            }
        }

        if (v.showMirrorLine) {
            val dashPhase = (pondPhase / (2.0 * PI).toFloat()) * 14.dp.toPx()
            val dash = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 6.dp.toPx()), dashPhase)
            // Always use the SAME neutral highlight colour so the colour never spoils Yes vs No!
            val lineColor = SunnyAmber
            val (start, end) = if (v.isSymmetricLine) {
                when (v.lineOrientation) {
                    1 -> Offset(cx - r * 1.35f, cy) to Offset(cx + r * 1.35f, cy)
                    2 -> Offset(cx - r * 1.05f, cy - r * 1.05f) to Offset(cx + r * 1.05f, cy + r * 1.05f)
                    else -> Offset(cx, cy - r * 1.25f) to Offset(cx, cy + r * 1.25f)
                }
            } else {
                when (v.lineOrientation) {
                    1 -> {
                        val shiftY = r * 0.44f
                        Offset(cx - r * 1.35f, cy + shiftY) to Offset(cx + r * 1.35f, cy + shiftY)
                    }
                    2 -> {
                        if (v.shapeType == ShapeType.RECTANGLE) {
                            val rw = r * 2.4f
                            val rh = r * 1.45f
                            Offset(cx - rw * 0.56f, cy - rh * 0.56f) to Offset(cx + rw * 0.56f, cy + rh * 0.56f)
                        } else {
                            val shiftX = r * 0.42f
                            Offset(cx + shiftX - r * 0.25f, cy - r * 1.2f) to Offset(cx + shiftX + r * 0.35f, cy + r * 1.2f)
                        }
                    }
                    else -> {
                        val shiftX = r * 0.46f
                        Offset(cx + shiftX, cy - r * 1.25f) to Offset(cx + shiftX, cy + r * 1.25f)
                    }
                }
            }
            // Soft warm halo behind mirror line + crisp animated dashes + endpoint beads
            drawLine(lineColor.copy(alpha = 0.22f), start, end, strokeWidth = 8.dp.toPx(), cap = StrokeCap.Round)
            drawLine(lineColor, start, end, strokeWidth = 3.2.dp.toPx(), pathEffect = dash, cap = StrokeCap.Round)
            val glintR = (3.4f + 1.0f * sin(pondPhase * 2f)).dp.toPx()
            drawCircle(FrogGold, glintR, start)
            drawCircle(FrogGold, glintR, end)
        }
    }

    fun DrawScope.drawSolid3D(
        v: QuestionVisual.Solid3DDiagram,
        ink: Color,
        pondPhase: Float = 0f
    ) {
        with(RulerAndMeasureVisualRenderers) {
            drawPondDiagramAmbiance(pondPhase, tint = SkyCerulean, intensity = 0.8f)
        }
        val bobY = sin(pondPhase) * 2.8.dp.toPx()
        val cx = size.width / 2f
        val cy = size.height * 0.48f + bobY
        val u = min(size.width, size.height) * 0.25f

        // Soft floating pond shadow underneath the 3D crystal solid
        val shadowScale = 1f - sin(pondPhase) * 0.06f
        drawOval(
            color = PondDeep.copy(alpha = 0.13f),
            topLeft = Offset(cx - u * 1.15f * shadowScale, size.height * 0.84f),
            size = Size(u * 2.30f * shadowScale, u * 0.42f * shadowScale)
        )

        val frontFill = Brush.verticalGradient(
            colors = listOf(Color(0xFF7DD3FC).copy(alpha = 0.55f), SkyCerulean.copy(alpha = 0.45f)),
            startY = cy - u * 1.2f,
            endY = cy + u * 1.2f
        )
        val sideFill = Brush.verticalGradient(
            colors = listOf(SkyCerulean.copy(alpha = 0.62f), PondMid.copy(alpha = 0.68f)),
            startY = cy - u * 1.2f,
            endY = cy + u * 1.2f
        )
        val topFill = Brush.linearGradient(
            colors = listOf(Color(0xFFA7F3D0).copy(alpha = 0.65f), Color(0xFFBAE6FD).copy(alpha = 0.55f)),
            start = Offset(cx - u, cy - u),
            end = Offset(cx + u, cy)
        )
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
                drawRect(ink, Offset(x0, y0), Size(w, h), style = Stroke(mainStroke, join = StrokeJoin.Round))
                drawPath(top, ink, style = Stroke(mainStroke, join = StrokeJoin.Round))
                drawPath(right, ink, style = Stroke(mainStroke, join = StrokeJoin.Round))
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
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFFBAE6FD).copy(alpha = 0.65f), SkyCerulean.copy(alpha = 0.42f), PondMid.copy(alpha = 0.65f)),
                        startX = left,
                        endX = left + rw
                    ),
                    topLeft = Offset(left, topY + ovalH / 2f),
                    size = Size(rw, rh - ovalH)
                )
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
                drawPath(
                    body,
                    Brush.horizontalGradient(
                        colors = listOf(Color(0xFFA7F3D0).copy(alpha = 0.65f), SkyCerulean.copy(alpha = 0.48f), PondMid.copy(alpha = 0.65f)),
                        startX = cx - rw / 2f,
                        endX = cx + rw / 2f
                    )
                )
                drawOval(sideFill, Offset(cx - rw / 2f, baseY - ovalH / 2f), Size(rw, ovalH))
                drawLine(ink, apex, Offset(cx - rw / 2f, baseY), mainStroke)
                drawLine(ink, apex, Offset(cx + rw / 2f, baseY), mainStroke)
                drawArc(ink, 0f, 180f, false, Offset(cx - rw / 2f, baseY - ovalH / 2f), Size(rw, ovalH), style = Stroke(mainStroke))
                drawArc(ink.copy(alpha = 0.35f), 180f, 180f, false, Offset(cx - rw / 2f, baseY - ovalH / 2f), Size(rw, ovalH), style = Stroke(backStroke, pathEffect = dash))
            }
            Solid3DType.SPHERE -> {
                val sr = u * 1.25f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White, Color(0xFF7DD3FC), SkyCerulean, PondMid),
                        center = Offset(cx - sr * 0.32f, cy - sr * 0.34f),
                        radius = sr * 1.45f
                    ),
                    radius = sr,
                    center = Offset(cx, cy)
                )
                drawCircle(Color.White.copy(alpha = 0.60f), radius = sr * 0.24f, center = Offset(cx - sr * 0.34f, cy - sr * 0.34f))
                drawCircle(ink, radius = sr, center = Offset(cx, cy), style = Stroke(mainStroke))
                val eqH = sr * 0.56f
                drawArc(ink, 0f, 180f, false, Offset(cx - sr, cy - eqH / 2f), Size(sr * 2f, eqH), style = Stroke(1.8.dp.toPx()))
                drawArc(ink.copy(alpha = 0.35f), 180f, 180f, false, Offset(cx - sr, cy - eqH / 2f), Size(sr * 2f, eqH), style = Stroke(backStroke, pathEffect = dash))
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
                drawPath(f1, ink, style = Stroke(mainStroke, join = StrokeJoin.Round))
                drawPath(f2, ink, style = Stroke(mainStroke, join = StrokeJoin.Round))
                drawLine(ink.copy(alpha = 0.35f), apex, bl, backStroke, pathEffect = dash)
                drawLine(ink.copy(alpha = 0.35f), fl, bl, backStroke, pathEffect = dash)
                drawLine(ink.copy(alpha = 0.35f), bl, br, backStroke, pathEffect = dash)
            }
            Solid3DType.TETRAHEDRON -> {
                val apex = Offset(cx, cy - u * 1.22f)
                val left = Offset(cx - u * 1.22f, cy + u * 0.88f)
                val front = Offset(cx + u * 0.15f, cy + u * 1.12f)
                val right = Offset(cx + u * 1.22f, cy + u * 0.52f)
                val f1 = Path().apply { moveTo(apex.x, apex.y); lineTo(left.x, left.y); lineTo(front.x, front.y); close() }
                val f2 = Path().apply { moveTo(apex.x, apex.y); lineTo(front.x, front.y); lineTo(right.x, right.y); close() }
                drawPath(f1, frontFill)
                drawPath(f2, sideFill)
                drawPath(f1, ink, style = Stroke(mainStroke, join = StrokeJoin.Round))
                drawPath(f2, ink, style = Stroke(mainStroke, join = StrokeJoin.Round))
                drawLine(ink.copy(alpha = 0.35f), left, right, backStroke, pathEffect = dash)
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
                drawPath(frontTri, topFill)
                drawPath(sideQuad, sideFill)
                drawPath(frontTri, ink, style = Stroke(mainStroke, join = StrokeJoin.Round))
                drawPath(sideQuad, ink, style = Stroke(mainStroke, join = StrokeJoin.Round))
                drawLine(ink.copy(alpha = 0.35f), l1, l2, backStroke, pathEffect = dash)
                drawLine(ink.copy(alpha = 0.35f), t2, l2, backStroke, pathEffect = dash)
                drawLine(ink.copy(alpha = 0.35f), l2, r2, backStroke, pathEffect = dash)
            }
        }
    }

    /**
     * Pond Weather Thermometer mounted on a warm honey-bamboo wooden plaque,
     * with frosty cerulean glow below freezing and warm coral mercury above!
     */
    fun DrawScope.drawThermometer(
        v: QuestionVisual.ThermometerDiagram,
        ink: Color,
        pondPhase: Float = 0f
    ) {
        val isFreezing = v.currentTemp <= 0
        with(RulerAndMeasureVisualRenderers) {
            drawPondDiagramAmbiance(
                pondPhase,
                tint = if (isFreezing) SkyCerulean else SunnyAmber,
                intensity = 0.85f
            )
        }
        val cx = size.width * 0.42f
        val tubeW = 19.dp.toPx()
        val topY = 14.dp.toPx()
        val bulbR = 16.dp.toPx()
        val bottomY = size.height - bulbR * 2f - 4.dp.toPx()
        val tubeH = bottomY - topY

        // Handcrafted honey-bamboo thermometer backing plaque
        val plaqueW = tubeW + 18.dp.toPx()
        val plaqueTop = topY - 8.dp.toPx()
        val plaqueH = (bottomY + bulbR * 1.95f) - plaqueTop + 4.dp.toPx()
        drawRoundRect(
            color = Color(0xFF92400E).copy(alpha = 0.14f),
            topLeft = Offset(cx - plaqueW / 2f + 2.dp.toPx(), plaqueTop + 3.dp.toPx()),
            size = Size(plaqueW, plaqueH),
            cornerRadius = CornerRadius(plaqueW / 2f)
        )
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0xFFFDE68A), Color(0xFFF3C35A), Color(0xFFD97706)),
                startX = cx - plaqueW / 2f,
                endX = cx + plaqueW / 2f
            ),
            topLeft = Offset(cx - plaqueW / 2f, plaqueTop),
            size = Size(plaqueW, plaqueH),
            cornerRadius = CornerRadius(plaqueW / 2f)
        )
        drawRoundRect(
            color = Color(0xFFB45309).copy(alpha = 0.72f),
            topLeft = Offset(cx - plaqueW / 2f, plaqueTop),
            size = Size(plaqueW, plaqueH),
            cornerRadius = CornerRadius(plaqueW / 2f),
            style = Stroke(1.8.dp.toPx())
        )

        // Glass tube cavity
        drawRoundRect(Color.White, Offset(cx - tubeW / 2f, topY), Size(tubeW, tubeH + bulbR), CornerRadius(9.5.dp.toPx()))
        drawRoundRect(InkCharcoal.copy(alpha = 0.55f), Offset(cx - tubeW / 2f, topY), Size(tubeW, tubeH + bulbR), CornerRadius(9.5.dp.toPx()), style = Stroke(1.8.dp.toPx()))

        val range = (v.maxTemp - v.minTemp).coerceAtLeast(1).toFloat()
        val ratio = ((v.currentTemp - v.minTemp) / range).coerceIn(0f, 1f)
        val fillTopY = bottomY - tubeH * ratio

        val mercuryTopColor = if (isFreezing) Color(0xFF38BDF8) else Color(0xFFF97316)
        val mercuryBotColor = if (isFreezing) Color(0xFF0284C7) else GentleCoral
        val bulbCenter = Offset(cx, bottomY + bulbR * 0.85f)

        // Animated glow halo around bulb
        val glowR = bulbR * (1.28f + 0.08f * sin(pondPhase * 2f))
        drawCircle(
            color = mercuryBotColor.copy(alpha = 0.22f),
            radius = glowR,
            center = bulbCenter
        )

        // Mercury column
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(mercuryTopColor, mercuryBotColor),
                startY = fillTopY,
                endY = bottomY + bulbR
            ),
            topLeft = Offset(cx - tubeW * 0.32f, fillTopY),
            size = Size(tubeW * 0.64f, (bottomY - fillTopY) + bulbR),
            cornerRadius = CornerRadius(6.dp.toPx())
        )
        // Glossy glass bulb
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White, mercuryTopColor, mercuryBotColor),
                center = Offset(bulbCenter.x - bulbR * 0.30f, bulbCenter.y - bulbR * 0.30f),
                radius = bulbR * 1.25f
            ),
            radius = bulbR,
            center = bulbCenter
        )
        drawCircle(InkCharcoal.copy(alpha = 0.55f), radius = bulbR, center = bulbCenter, style = Stroke(1.8.dp.toPx()))

        // Vertical glossy glass reflection along the tube
        drawRoundRect(
            color = Color.White.copy(alpha = 0.45f),
            topLeft = Offset(cx - tubeW * 0.34f, topY + 4.dp.toPx()),
            size = Size(3.dp.toPx(), tubeH - 4.dp.toPx()),
            cornerRadius = CornerRadius(2.dp.toPx())
        )

        // Weather icon cue on the left side of the plaque (snow crystals if <= 0°C, pond sun if > 0°C)
        val cueX = cx - plaqueW * 0.5f - 28.dp.toPx()
        val cueY = topY + tubeH * 0.32f + sin(pondPhase * 1.5f) * 2.5.dp.toPx()
        if (isFreezing) {
            // Crisp 6-pointed frost crystal
            val cr = 10.dp.toPx()
            for (k in 0..2) {
                val a = k * PI / 3.0 + pondPhase * 0.12
                drawLine(
                    color = SkyCerulean,
                    start = Offset(cueX - (cos(a) * cr).toFloat(), cueY - (sin(a) * cr).toFloat()),
                    end = Offset(cueX + (cos(a) * cr).toFloat(), cueY + (sin(a) * cr).toFloat()),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
            drawCircle(Color.White, 3.dp.toPx(), Offset(cueX, cueY))
        } else {
            // Warm pond sun
            val sr = 8.5.dp.toPx()
            for (k in 0..7) {
                val a = k * PI / 4.0 + pondPhase * 0.2
                drawLine(
                    color = SunnyAmber,
                    start = Offset(cueX + (cos(a) * sr * 1.2f).toFloat(), cueY + (sin(a) * sr * 1.2f).toFloat()),
                    end = Offset(cueX + (cos(a) * sr * 1.65f).toFloat(), cueY + (sin(a) * sr * 1.65f).toFloat()),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
            drawCircle(FrogGold, sr, Offset(cueX, cueY))
        }

        // Precision degree ticks & labels
        for (t in v.minTemp..v.maxTemp) {
            val rTick = (t - v.minTemp) / range
            val y = bottomY - tubeH * rTick
            val isMajor = t % 5 == 0
            val isZero = t == 0
            val tickStartX = cx + plaqueW / 2f + 4.dp.toPx()
            val tickLen = if (isZero) 19.dp.toPx() else if (isMajor) 14.dp.toPx() else 7.dp.toPx()
            drawLine(
                color = if (isZero) SkyCerulean else ink,
                start = Offset(tickStartX, y),
                end = Offset(tickStartX + tickLen, y),
                strokeWidth = if (isZero) 2.6.dp.toPx() else if (isMajor) 1.7.dp.toPx() else 1.dp.toPx(),
                cap = StrokeCap.Round
            )
            if (isMajor) {
                drawLabel(
                    text = "${t}°C",
                    x = tickStartX + 42.dp.toPx(),
                    y = y,
                    textSizePx = if (isZero) 14.5.sp.toPx() else 12.5.sp.toPx(),
                    colorInt = if (isZero) SkyCerulean.toArgbInt() else ink.toArgbInt()
                )
            }
        }
    }

    /**
     * Pond Treasure Map Coordinate Grid with aqua lagoon cells, arrowed axes,
     * and an animated pulsing mini lily-pad ripple beacon right on (pointX, pointY).
     */
    fun DrawScope.drawCoordinateGrid(
        v: QuestionVisual.CoordinateGridDiagram,
        ink: Color,
        pondPhase: Float = 0f
    ) {
        with(RulerAndMeasureVisualRenderers) {
            drawPondDiagramAmbiance(pondPhase, tint = SkyCerulean, intensity = 0.75f)
        }
        val pad = 18.dp.toPx()
        val gridSize = min(size.width, size.height) - pad * 2f
        val left = (size.width - gridSize) / 2f
        val top = (size.height - gridSize) / 2f
        val span = (v.maxCoord - v.minCoord).coerceAtLeast(1)
        val step = gridSize / span.toFloat()

        fun xOf(cxVal: Int): Float = left + (cxVal - v.minCoord) * step
        fun yOf(cyVal: Int): Float = top + (v.maxCoord - cyVal) * step

        val gridInk = InkCharcoal
        // Soft lagoon parchment map board
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFF0FDFB)), startY = top, endY = top + gridSize),
            topLeft = Offset(left, top),
            size = Size(gridSize, gridSize),
            cornerRadius = CornerRadius(4.dp.toPx())
        )

        val labelPx = 11.5.sp.toPx()
        for (i in v.minCoord..v.maxCoord) {
            val gx = xOf(i)
            val gy = yOf(i)
            val isAxis = i == 0
            drawLine(
                color = if (isAxis) PondDeep else SkyCerulean.copy(alpha = 0.22f),
                start = Offset(gx, top),
                end = Offset(gx, top + gridSize),
                strokeWidth = if (isAxis) 2.4.dp.toPx() else 1.dp.toPx()
            )
            drawLine(
                color = if (isAxis) PondDeep else SkyCerulean.copy(alpha = 0.22f),
                start = Offset(left, gy),
                end = Offset(left + gridSize, gy),
                strokeWidth = if (isAxis) 2.4.dp.toPx() else 1.dp.toPx()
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
        drawRect(PondDeep.copy(alpha = 0.45f), Offset(left, top), Size(gridSize, gridSize), style = Stroke(1.5.dp.toPx()))

        // Optional mirror reflection line (x-axis or y-axis)
        v.mirrorAxis?.let { axis ->
            val dash = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx()), 0f)
            if (axis.equals("y", ignoreCase = true) || axis.contains("vertical", ignoreCase = true)) {
                val mx = xOf(0)
                drawLine(SunnyAmber, Offset(mx, top), Offset(mx, top + gridSize), 3.dp.toPx(), pathEffect = dash)
            } else if (axis.equals("x", ignoreCase = true) || axis.contains("horizontal", ignoreCase = true)) {
                val my = yOf(0)
                drawLine(SunnyAmber, Offset(left, my), Offset(left + gridSize, my), 3.dp.toPx(), pathEffect = dash)
            }
        }

        // Optional extra corner points for missing-vertex rectangle puzzles
        v.extraPoints.forEach { (ex, ey) ->
            val epx = xOf(ex)
            val epy = yOf(ey)
            drawCircle(Color.White, 6.dp.toPx(), Offset(epx, epy))
            drawCircle(SkyCerulean, 4.2.dp.toPx(), Offset(epx, epy))
        }

        // Animated expanding water-ripple lily-pad beacon right at the exact plotted coordinate!
        val px = xOf(v.pointX)
        val py = yOf(v.pointY)
        val rippleT = (((pondPhase / (2.0 * PI).toFloat()) % 1f) + 1f) % 1f
        drawCircle(
            color = SproutEmerald.copy(alpha = (1f - rippleT) * 0.48f),
            radius = 8.dp.toPx() + rippleT * 10.dp.toPx(),
            center = Offset(px, py),
            style = Stroke(1.8.dp.toPx())
        )
        // Mini lily pad halo + high-contrast coral pinpoint centered accurately on (px, py)
        drawNotchedLilyPad(
            center = Offset(px, py),
            radius = 9.5.dp.toPx(),
            notchAngleDeg = -32f,
            fill = PondLilyBright.copy(alpha = 0.85f),
            veinColor = Color.White.copy(alpha = 0.45f)
        )
        drawCircle(Color.White, radius = 5.5.dp.toPx(), center = Offset(px, py))
        drawCircle(GentleCoral, radius = 3.8.dp.toPx(), center = Offset(px, py))
    }
}
