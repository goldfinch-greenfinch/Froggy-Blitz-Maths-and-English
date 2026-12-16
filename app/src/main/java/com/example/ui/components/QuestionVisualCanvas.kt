package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.FractionVisualStyle
import com.example.domain.model.QuestionVisual
import com.example.domain.model.ShapeType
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
 * Parametric Jetpack Compose Canvas renderer for all UK Primary maths diagram types.
 * Uses DrawScope dimensions and density-scaled dp/sp units so diagrams and missing-spot
 * numbers remain large, crisp, and effortless to read on every screen density.
 */
@Composable
private fun rememberPondAnimationPhase(): Float {
    val transition = rememberInfiniteTransition(label = "pond_counters_anim")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pond_wave_phase"
    )
    return phase
}

@Composable
fun QuestionVisualCanvas(
    visual: QuestionVisual,
    modifier: Modifier = Modifier
) {
    val isPondCountingVisual = visual is QuestionVisual.DotCluster ||
        visual is QuestionVisual.TenFrame ||
        visual is QuestionVisual.ArrayGrid ||
        visual is QuestionVisual.DoublesMirrorDiagram ||
        visual is QuestionVisual.NumberLine

    val pondPhase = if (isPondCountingVisual) rememberPondAnimationPhase() else 0f

    val bgColor = if (isPondCountingVisual) {
        SkyCerulean.copy(alpha = 0.14f)
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    }
    val inkColor = MaterialTheme.colorScheme.onSurface
    val cardHeight = when (visual) {
        is QuestionVisual.AnalogueClock,
        is QuestionVisual.HundredSquare,
        is QuestionVisual.BarChartDiagram,
        is QuestionVisual.BeakerDiagram,
        is QuestionVisual.DialScaleDiagram,
        is QuestionVisual.ThermometerDiagram,
        is QuestionVisual.CoordinateGridDiagram,
        is QuestionVisual.CalendarDiagram,
        is QuestionVisual.CompassDiagram,
        is QuestionVisual.LineGraphDiagram,
        is QuestionVisual.PieChartDiagram,
        is QuestionVisual.TimetableDiagram -> 216.dp
        is QuestionVisual.NumberLine,
        is QuestionVisual.SequenceTilesDiagram -> 192.dp
        is QuestionVisual.RulerDiagram -> 160.dp
        else -> 184.dp
    }
    val horizontalPad = when (visual) {
        is QuestionVisual.NumberLine,
        is QuestionVisual.SequenceTilesDiagram -> 6.dp
        else -> 12.dp
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(cardHeight)
            .clip(RoundedCornerShape(22.dp))
            .background(bgColor)
            .padding(horizontal = horizontalPad, vertical = 12.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            when (visual) {
                is QuestionVisual.DotCluster -> drawDotCluster(visual, pondPhase)
                is QuestionVisual.TenFrame -> drawTenFrame(visual, inkColor, pondPhase)
                is QuestionVisual.NumberLine -> drawNumberLine(visual, inkColor, pondPhase)
                is QuestionVisual.BaseTenBlocks -> drawBaseTenBlocks(visual, inkColor)
                is QuestionVisual.ShapeDiagram -> drawShapeDiagram(visual, inkColor)
                is QuestionVisual.AngleDiagram -> drawAngleDiagram(visual, inkColor)
                is QuestionVisual.RulerDiagram -> drawRulerDiagram(visual, inkColor)
                is QuestionVisual.BeakerDiagram -> drawBeakerDiagram(visual, inkColor)
                is QuestionVisual.AnalogueClock -> drawAnalogueClock(visual, inkColor)
                is QuestionVisual.UkCoinsDiagram -> drawUkCoins(visual)
                is QuestionVisual.ArrayGrid -> drawArrayGrid(visual, pondPhase)
                is QuestionVisual.FractionDiagram -> drawFractionDiagram(visual, inkColor)
                is QuestionVisual.BarChartDiagram -> drawBarChart(visual, inkColor)
                is QuestionVisual.HundredSquare -> drawHundredSquare(visual, inkColor)
                is QuestionVisual.DoublesMirrorDiagram -> with(ExtendedVisualRenderers) { drawDoublesMirror(visual, inkColor, pondPhase) }
                is QuestionVisual.DialScaleDiagram -> with(ExtendedVisualRenderers) { drawDialScale(visual, inkColor) }
                is QuestionVisual.SymmetryDiagram -> with(ExtendedVisualRenderers) { drawSymmetry(visual, inkColor) }
                is QuestionVisual.Solid3DDiagram -> with(ExtendedVisualRenderers) { drawSolid3D(visual, inkColor) }
                is QuestionVisual.ThermometerDiagram -> with(ExtendedVisualRenderers) { drawThermometer(visual, inkColor) }
                is QuestionVisual.CoordinateGridDiagram -> with(ExtendedVisualRenderers) { drawCoordinateGrid(visual, inkColor) }
                is QuestionVisual.CalendarDiagram -> with(FullCurriculumVisualRenderers) { drawCalendar(visual, inkColor) }
                is QuestionVisual.CompassDiagram -> with(FullCurriculumVisualRenderers) { drawCompass(visual, inkColor) }
                is QuestionVisual.SequenceTilesDiagram -> with(FullCurriculumVisualRenderers) { drawSequenceTiles(visual, inkColor) }
                is QuestionVisual.SquareGridDiagram -> with(FullCurriculumVisualRenderers) { drawSquareGrid(visual, inkColor) }
                is QuestionVisual.CuboidVolumeDiagram -> with(FullCurriculumVisualRenderers) { drawCuboidVolume(visual, inkColor) }
                is QuestionVisual.CircleMeasureDiagram -> with(FullCurriculumVisualRenderers) { drawCircleMeasure(visual, inkColor) }
                is QuestionVisual.TriangleAnglesDiagram -> with(FullCurriculumVisualRenderers) { drawTriangleAngles(visual, inkColor) }
                is QuestionVisual.LineGraphDiagram -> with(FullCurriculumVisualRenderers) { drawLineGraph(visual, inkColor) }
                is QuestionVisual.PieChartDiagram -> with(FullCurriculumVisualRenderers) { drawPieChart(visual, inkColor) }
                is QuestionVisual.TimetableDiagram -> with(FullCurriculumVisualRenderers) { drawTimetable(visual, inkColor) }
            }
        }
    }
}

/**
 * Draws an animated translucent pond frogspawn egg with a gently bobbing dark tadpole nucleus,
 * glossy jelly sheen, and expanding water ripple ring.
 */
internal fun DrawScope.drawFrogspawnEgg(
    center: Offset,
    radius: Float,
    tintColor: Color,
    phase: Float,
    index: Int,
    alpha: Float = 1f
) {
    val bobY = sin(phase + index * 0.85f) * radius * 0.09f
    val swayX = cos(phase + index * 0.65f) * radius * 0.04f
    val pulse = 1f + 0.035f * sin(phase + index * 1.1f)
    val c = Offset(center.x + swayX, center.y + bobY)
    val r = radius * pulse

    // Soft expanding pond ripple
    val rippleT = (((phase / (2.0 * PI).toFloat()) + index * 0.17f) % 1f + 1f) % 1f
    val rippleAlpha = (1f - rippleT) * 0.28f * alpha
    if (rippleAlpha > 0.02f) {
        drawCircle(
            color = SkyCerulean.copy(alpha = rippleAlpha),
            radius = r * (1.02f + rippleT * 0.34f),
            center = c,
            style = Stroke(width = 1.4.dp.toPx())
        )
    }

    // Translucent outer frogspawn jelly sac
    val jellyBrush = Brush.radialGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.82f * alpha),
            tintColor.copy(alpha = 0.24f * alpha),
            tintColor.copy(alpha = 0.46f * alpha)
        ),
        center = Offset(c.x - r * 0.18f, c.y - r * 0.18f),
        radius = r * 1.15f
    )
    drawCircle(brush = jellyBrush, radius = r, center = c)
    drawCircle(
        color = tintColor.copy(alpha = 0.72f * alpha),
        radius = r,
        center = c,
        style = Stroke(width = 1.6.dp.toPx())
    )

    // Gently wiggling organic frogspawn embryo center
    val nucleusOffset = Offset(
        x = cos(phase + index * 1.35f) * r * 0.08f,
        y = sin(phase * 1.0f + index * 0.95f) * r * 0.08f
    )
    val nucCenter = Offset(c.x + nucleusOffset.x, c.y + nucleusOffset.y)
    val nucR = r * 0.36f
    drawCircle(
        color = Color(0xFF1E293B).copy(alpha = 0.92f * alpha),
        radius = nucR,
        center = nucCenter
    )
    // Tiny cute tail-bud wiggle speck on embryo
    drawCircle(
        color = Color(0xFF334155).copy(alpha = 0.78f * alpha),
        radius = nucR * 0.42f,
        center = Offset(nucCenter.x + nucR * 0.55f, nucCenter.y + nucR * 0.35f)
    )
    // Tiny highlight dot on embryo
    drawCircle(
        color = Color.White.copy(alpha = 0.65f * alpha),
        radius = nucR * 0.24f,
        center = Offset(nucCenter.x - nucR * 0.30f, nucCenter.y - nucR * 0.30f)
    )

    // Glossy jelly highlight arc on upper-left
    drawArc(
        color = Color.White.copy(alpha = 0.80f * alpha),
        startAngle = 205f,
        sweepAngle = 62f,
        useCenter = false,
        topLeft = Offset(c.x - r * 0.76f, c.y - r * 0.76f),
        size = Size(r * 1.52f, r * 1.52f),
        style = Stroke(width = (r * 0.14f).coerceAtLeast(1.8f), cap = StrokeCap.Round)
    )
}

/**
 * Draws an animated floating lily pad with classic V-notch wedge, radial leaf veins,
 * expanding pond ripple, and optional pink lotus bud.
 */
internal fun DrawScope.drawCountingLilyPad(
    center: Offset,
    radius: Float,
    primaryGreen: Color,
    phase: Float,
    index: Int,
    hasBlossom: Boolean = false,
    alpha: Float = 1f
) {
    val bobY = sin(phase + index * 0.78f) * radius * 0.09f
    val bobScale = 1f + 0.03f * sin(phase + index * 0.92f)
    val c = Offset(center.x, center.y + bobY)
    val r = radius * bobScale

    // Subtle expanding pond water ripple
    val rippleT = (((phase / (2.0 * PI).toFloat()) + index * 0.21f) % 1f + 1f) % 1f
    val rippleAlpha = (1f - rippleT) * 0.30f * alpha
    if (rippleAlpha > 0.02f) {
        drawCircle(
            color = SkyCerulean.copy(alpha = rippleAlpha),
            radius = r * (1.03f + rippleT * 0.32f),
            center = c,
            style = Stroke(width = 1.4.dp.toPx())
        )
    }

    // Gentle pond shadow underneath
    drawCircle(
        color = Color(0xFF0369A1).copy(alpha = 0.16f * alpha),
        radius = r * 0.98f,
        center = Offset(c.x + r * 0.08f, c.y + r * 0.12f)
    )

    // Classic lily pad wedge (clean 44-degree V-notch)
    val notchCenterDeg = -28f + (index % 4) * 18f
    val notchHalf = 22f
    val startAngle = notchCenterDeg + notchHalf
    val sweepAngle = 360f - notchHalf * 2f

    val padBrush = Brush.radialGradient(
        colors = listOf(
            Color(0xFFA7F3D0).copy(alpha = alpha),
            primaryGreen.copy(alpha = alpha),
            Color(0xFF15803D).copy(alpha = alpha)
        ),
        center = Offset(c.x - r * 0.18f, c.y - r * 0.18f),
        radius = r * 1.15f
    )
    drawArc(
        brush = padBrush,
        startAngle = startAngle,
        sweepAngle = sweepAngle,
        useCenter = true,
        topLeft = Offset(c.x - r, c.y - r),
        size = Size(r * 2f, r * 2f)
    )
    drawArc(
        color = Color(0xFF14532D).copy(alpha = 0.45f * alpha),
        startAngle = startAngle,
        sweepAngle = sweepAngle,
        useCenter = true,
        topLeft = Offset(c.x - r, c.y - r),
        size = Size(r * 2f, r * 2f),
        style = Stroke(width = 1.4.dp.toPx())
    )

    // Delicate radial leaf veins
    val veinColor = Color(0xFFDCFCE7).copy(alpha = 0.55f * alpha)
    for (vIdx in 1..5) {
        val deg = startAngle + sweepAngle * (vIdx / 6f)
        val rad = Math.toRadians(deg.toDouble())
        drawLine(
            color = veinColor,
            start = c,
            end = Offset(
                c.x + (cos(rad) * r * 0.78f).toFloat(),
                c.y + (sin(rad) * r * 0.78f).toFloat()
            ),
            strokeWidth = (r * 0.07f).coerceAtLeast(1.1f),
            cap = StrokeCap.Round
        )
    }

    // Optional cute pink pond lotus blossom on the pad
    if (hasBlossom) {
        val bCenter = Offset(c.x - r * 0.28f, c.y - r * 0.22f)
        val br = r * 0.25f
        val petalColor = Color(0xFFF472B6).copy(alpha = alpha)
        for (p in 0 until 5) {
            val a = -PI / 2.0 + p * (2.0 * PI / 5.0)
            drawCircle(
                color = petalColor,
                radius = br * 0.62f,
                center = Offset(
                    bCenter.x + (cos(a) * br * 0.52f).toFloat(),
                    bCenter.y + (sin(a) * br * 0.52f).toFloat()
                )
            )
        }
        drawCircle(
            color = Color(0xFFFACC15).copy(alpha = alpha),
            radius = br * 0.42f,
            center = bCenter
        )
    }
}

private fun DrawScope.drawCenteredText(
    text: String,
    x: Float,
    y: Float,
    textSizePx: Float,
    colorInt: Int = android.graphics.Color.parseColor("#1E293B"),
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

private fun DrawScope.drawDotCluster(v: QuestionVisual.DotCluster, pondPhase: Float) {
    val useFrogspawn = v.dotColorIndex % 2 == 0
    val spawnPalette = listOf(SkyCerulean, SproutEmerald, SunnyAmber, GentleCoral)
    val lilyPalette = listOf(SproutEmerald, Color(0xFF4ADE80), Color(0xFF10B981), Color(0xFF84CC16))

    val total = v.groups.sum().coerceAtLeast(1)
    val cols = if (total <= 5) total else 5
    val rows = (total + cols - 1) / cols
    val radius = min(size.width / (cols * 2.55f), size.height / (rows * 2.55f))
        .coerceIn(13.dp.toPx(), 27.dp.toPx())
    val gapX = radius * 2.48f
    val gapY = radius * 2.48f
    val startX = (size.width - (cols - 1) * gapX) / 2f
    val startY = (size.height - (rows - 1) * gapY) / 2f

    var idx = 0
    for (gIdx in v.groups.indices) {
        val tint = if (useFrogspawn) {
            spawnPalette[(v.dotColorIndex / 2 + gIdx) % spawnPalette.size]
        } else {
            lilyPalette[(v.dotColorIndex / 2 + gIdx) % lilyPalette.size]
        }
        repeat(v.groups[gIdx]) {
            val r = idx / cols
            val c = idx % cols
            val cx = startX + c * gapX
            val cy = startY + r * gapY
            if (useFrogspawn) {
                drawFrogspawnEgg(
                    center = Offset(cx, cy),
                    radius = radius,
                    tintColor = tint,
                    phase = pondPhase,
                    index = idx
                )
            } else {
                drawCountingLilyPad(
                    center = Offset(cx, cy),
                    radius = radius,
                    primaryGreen = tint,
                    phase = pondPhase,
                    index = idx,
                    hasBlossom = (gIdx % 2 == 1) || (v.groups.size == 1 && idx % 3 == 0)
                )
            }
            idx++
        }
    }
}

private fun DrawScope.drawTenFrame(v: QuestionVisual.TenFrame, ink: Color, pondPhase: Float) {
    val cols = 5
    val rows = if (v.totalSlots <= 5) 1 else 2
    val cellSize = min((size.width * 0.90f) / cols, (size.height * 0.84f) / rows)
    val gridW = cellSize * cols
    val gridH = cellSize * rows
    val left = (size.width - gridW) / 2f
    val top = (size.height - gridH) / 2f

    val frameInk = InkCharcoal
    val corner = 10.dp.toPx()
    val useFrogspawn = v.totalSlots <= 5
    drawRoundRect(
        color = Color(0xFFE0F7FA).copy(alpha = 0.86f),
        topLeft = Offset(left, top),
        size = Size(gridW, gridH),
        cornerRadius = CornerRadius(corner)
    )
    for (r in 0 until rows) {
        for (c in 0 until cols) {
            val x = left + c * cellSize
            val y = top + r * cellSize
            drawRect(frameInk.copy(alpha = 0.28f), Offset(x, y), Size(cellSize, cellSize), style = Stroke(1.8.dp.toPx()))
            val slotIdx = r * cols + c
            if (slotIdx < v.filledCount) {
                val center = Offset(x + cellSize / 2f, y + cellSize / 2f)
                if (useFrogspawn) {
                    drawFrogspawnEgg(
                        center = center,
                        radius = cellSize * 0.36f,
                        tintColor = SkyCerulean,
                        phase = pondPhase,
                        index = slotIdx
                    )
                } else {
                    drawCountingLilyPad(
                        center = center,
                        radius = cellSize * 0.36f,
                        primaryGreen = SproutEmerald,
                        phase = pondPhase,
                        index = slotIdx,
                        hasBlossom = slotIdx % 4 == 0
                    )
                }
            }
        }
    }
    drawRoundRect(frameInk.copy(alpha = 0.6f), Offset(left, top), Size(gridW, gridH), CornerRadius(corner), style = Stroke(2.5.dp.toPx()))
}

/**
 * Large, frog-hop themed number line where every number sits in a spacious lily-pad badge
 * and the missing "?" mystery spot is extra large, glowing, and effortless to read.
 */
private fun DrawScope.drawNumberLine(v: QuestionVisual.NumberLine, ink: Color, pondPhase: Float) {
    val count = v.count.coerceAtLeast(2)
    val maxNumChars = (0 until count).maxOf { (v.start + it * v.step).toString().length }
    val slotW = size.width / count.toFloat()
    val padX = (slotW * 0.52f).coerceIn(22.dp.toPx(), 42.dp.toPx())
    val usableW = (size.width - padX * 2f).coerceAtLeast(1f)
    val stepX = usableW / (count - 1)

    val lineY = size.height * 0.43f
    val arcH = (size.height * 0.32f).coerceIn(28.dp.toPx(), 54.dp.toPx())

    // Pond hop arcs between each stepping stone
    for (i in 0 until count - 1) {
        val x = padX + i * stepX
        val touchesMissing = (i == v.highlightIndex || i + 1 == v.highlightIndex)
        drawArc(
            color = if (touchesMissing) SunnyAmber.copy(alpha = 0.85f) else SproutEmerald.copy(alpha = 0.60f),
            startAngle = 192f,
            sweepAngle = 156f,
            useCenter = false,
            topLeft = Offset(x + 2.dp.toPx(), lineY - arcH),
            size = Size((stepX - 4.dp.toPx()).coerceAtLeast(8f), arcH * 1.35f),
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
        )
    }

    // Main pond track bar
    drawLine(
        color = SkyCerulean.copy(alpha = 0.72f),
        start = Offset(padX - 6.dp.toPx(), lineY),
        end = Offset(size.width - padX + 6.dp.toPx(), lineY),
        strokeWidth = 4.dp.toPx(),
        cap = StrokeCap.Round
    )

    // Generous badge dimensions scaled proportionally to available space & screen density
    val pillW = (stepX * 0.88f).coerceIn(38.dp.toPx(), 64.dp.toPx())
    val pillH = (size.height * 0.34f).coerceIn(42.dp.toPx(), 56.dp.toPx())
    val pillTop = lineY + 14.dp.toPx()
    val pillCenterY = pillTop + pillH / 2f

    val maxDesiredSp = when {
        maxNumChars >= 4 -> 15.sp.toPx()
        maxNumChars == 3 -> 18.sp.toPx()
        else -> 22.sp.toPx()
    }
    val fitWidthFactor = when {
        maxNumChars >= 4 -> 0.31f
        maxNumChars == 3 -> 0.39f
        else -> 0.52f
    }
    val numTextPx = min(maxDesiredSp, min(pillW * fitWidthFactor, pillH * 0.56f))
        .coerceAtLeast(13.sp.toPx())

    for (i in 0 until count) {
        val x = padX + i * stepX
        val isMissing = i == v.highlightIndex

        // Tick mark & animated lily-pad stepping node on the track
        drawLine(
            color = if (isMissing) SunnyAmber else SproutEmerald,
            start = Offset(x, lineY),
            end = Offset(x, pillTop),
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawCountingLilyPad(
            center = Offset(x, lineY),
            radius = if (isMissing) 9.dp.toPx() else 7.dp.toPx(),
            primaryGreen = if (isMissing) SunnyAmber else SproutEmerald,
            phase = pondPhase,
            index = i,
            hasBlossom = isMissing
        )

        if (isMissing) {
            val boxW = (pillW * 1.10f).coerceAtMost(stepX * 0.96f)
            val boxH = pillH * 1.14f
            val boxTop = pillCenterY - boxH / 2f
            val glowPad = 4.dp.toPx()
            // Warm golden highlight glow
            drawRoundRect(
                color = SunnyAmber.copy(alpha = 0.28f),
                topLeft = Offset(x - boxW / 2f - glowPad, boxTop - glowPad),
                size = Size(boxW + glowPad * 2f, boxH + glowPad * 2f),
                cornerRadius = CornerRadius(16.dp.toPx())
            )
            // Bold golden mystery badge
            drawRoundRect(
                color = SunnyAmber,
                topLeft = Offset(x - boxW / 2f, boxTop),
                size = Size(boxW, boxH),
                cornerRadius = CornerRadius(13.dp.toPx())
            )
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(x - boxW / 2f, boxTop),
                size = Size(boxW, boxH),
                cornerRadius = CornerRadius(13.dp.toPx()),
                style = Stroke(2.5.dp.toPx())
            )
            val qTextPx = min(26.sp.toPx(), boxH * 0.62f)
            drawCenteredText("?", x, pillCenterY, qTextPx, android.graphics.Color.WHITE)
        } else {
            // Crisp high-contrast lily-pad number card
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(x - pillW / 2f, pillTop),
                size = Size(pillW, pillH),
                cornerRadius = CornerRadius(12.dp.toPx())
            )
            drawRoundRect(
                color = SproutEmerald.copy(alpha = 0.65f),
                topLeft = Offset(x - pillW / 2f, pillTop),
                size = Size(pillW, pillH),
                cornerRadius = CornerRadius(12.dp.toPx()),
                style = Stroke(2.dp.toPx())
            )
            val num = v.start + i * v.step
            drawCenteredText(num.toString(), x, pillCenterY, numTextPx, InkCharcoal.toArgbCompat())
        }
    }
}

private fun DrawScope.drawBaseTenBlocks(v: QuestionVisual.BaseTenBlocks, ink: Color) {
    val rodW = (size.width * 0.048f).coerceIn(10.dp.toPx(), 18.dp.toPx())
    val rodH = size.height * 0.76f
    val startY = (size.height - rodH) / 2f
    val rodGap = 6.dp.toPx()
    val cubeSize = (rodH / 10f * 1.45f).coerceIn(12.dp.toPx(), 18.dp.toPx())
    val cubeGap = 4.dp.toPx()
    val onesCols = (v.ones + 4) / 5
    val onesW = if (v.ones > 0) onesCols * (cubeSize + cubeGap) + 12.dp.toPx() else 0f
    val groupW = v.tens * (rodW + rodGap) + onesW
    var curX = ((size.width - groupW) / 2f).coerceAtLeast(8.dp.toPx())

    repeat(v.tens) {
        drawRoundRect(SproutEmerald, Offset(curX, startY), Size(rodW, rodH), CornerRadius(4.dp.toPx()))
        val segH = rodH / 10f
        for (s in 1..9) {
            drawLine(
                Color.White.copy(alpha = 0.55f),
                Offset(curX, startY + s * segH),
                Offset(curX + rodW, startY + s * segH),
                1.2.dp.toPx()
            )
        }
        curX += rodW + rodGap
    }

    curX += 10.dp.toPx()
    for (o in 0 until v.ones) {
        val col = o / 5
        val row = o % 5
        val x = curX + col * (cubeSize + cubeGap)
        val y = startY + rodH - (row + 1) * (cubeSize + cubeGap)
        drawRoundRect(SunnyAmber, Offset(x, y), Size(cubeSize, cubeSize), CornerRadius(3.dp.toPx()))
        drawRoundRect(ink.copy(alpha = 0.25f), Offset(x, y), Size(cubeSize, cubeSize), CornerRadius(3.dp.toPx()), style = Stroke(1.2.dp.toPx()))
    }
}

private fun DrawScope.drawShapeDiagram(v: QuestionVisual.ShapeDiagram, ink: Color) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val r = min(size.width, size.height) * 0.34f
    val fill = SkyCerulean.copy(alpha = 0.22f)
    val strokeW = 3.dp.toPx()

    when (v.shapeType) {
        ShapeType.CIRCLE -> {
            drawCircle(fill, radius = r, center = Offset(cx, cy))
            drawCircle(SkyCerulean, radius = r, center = Offset(cx, cy), style = Stroke(strokeW))
        }
        ShapeType.RECTANGLE -> {
            val rectW = (r * 2.4f).coerceAtMost(size.width * 0.64f)
            val rectH = r * 1.40f
            val left = cx - rectW / 2f
            val top = cy - rectH / 2f + 6.dp.toPx()
            drawRect(fill, Offset(left, top), Size(rectW, rectH))
            if (v.showGridCols > 0 && v.showGridRows > 0) {
                val cw = rectW / v.showGridCols
                val ch = rectH / v.showGridRows
                for (c in 1 until v.showGridCols) {
                    drawLine(SkyCerulean.copy(alpha = 0.45f), Offset(left + c * cw, top), Offset(left + c * cw, top + rectH), 1.5.dp.toPx())
                }
                for (row in 1 until v.showGridRows) {
                    drawLine(SkyCerulean.copy(alpha = 0.45f), Offset(left, top + row * ch), Offset(left + rectW, top + row * ch), 1.5.dp.toPx())
                }
            }
            drawRect(SkyCerulean, Offset(left, top), Size(rectW, rectH), style = Stroke(strokeW))
            val labelPx = 15.sp.toPx()
            v.widthLabel?.let { drawCenteredText(it, cx, top - 12.dp.toPx(), labelPx, ink.toArgbCompat()) }
            v.heightLabel?.let { drawCenteredText(it, left + rectW + 28.dp.toPx(), top + rectH / 2f, labelPx, ink.toArgbCompat()) }
        }
        ShapeType.SQUARE -> {
            val side = r * 1.75f
            drawRect(fill, Offset(cx - side / 2f, cy - side / 2f), Size(side, side))
            drawRect(SkyCerulean, Offset(cx - side / 2f, cy - side / 2f), Size(side, side), style = Stroke(strokeW))
        }
        else -> {
            val sides = v.shapeType.sides
            val path = Path()
            val startAngle = -PI / 2.0
            for (i in 0 until sides) {
                val angle = startAngle + (2.0 * PI * i / sides)
                val px = cx + (r * cos(angle)).toFloat()
                val py = cy + (r * sin(angle)).toFloat()
                if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            path.close()
            drawPath(path, fill)
            drawPath(path, SkyCerulean, style = Stroke(strokeW))
        }
    }
}

private fun DrawScope.drawAngleDiagram(v: QuestionVisual.AngleDiagram, ink: Color) {
    val origin = Offset(size.width * 0.48f, size.height * 0.78f)
    val rayLen = min(size.width * 0.36f, size.height * 0.64f)
    val rad = Math.toRadians(v.degrees.toDouble())
    val endX = origin.x + (rayLen * cos(rad)).toFloat()
    val endY = origin.y - (rayLen * sin(rad)).toFloat()
    val rayStroke = 3.5.dp.toPx()

    // Base ray (to right)
    drawLine(ink, origin, Offset(origin.x + rayLen, origin.y), strokeWidth = rayStroke, cap = StrokeCap.Round)
    if (v.showStraightLineCompanion) {
        drawLine(ink, origin, Offset(origin.x - rayLen, origin.y), strokeWidth = rayStroke, cap = StrokeCap.Round)
    }
    // Second ray
    drawLine(SkyCerulean, origin, Offset(endX, endY), strokeWidth = rayStroke, cap = StrokeCap.Round)

    if (v.degrees == 90 && !v.showStraightLineCompanion) {
        val box = 18.dp.toPx()
        drawRect(SunnyAmber.copy(alpha = 0.35f), Offset(origin.x, origin.y - box), Size(box, box))
        drawRect(SunnyAmber, Offset(origin.x, origin.y - box), Size(box, box), style = Stroke(2.2.dp.toPx()))
    } else {
        val arcR = rayLen * 0.42f
        drawArc(
            color = SunnyAmber,
            startAngle = -v.degrees.toFloat(),
            sweepAngle = v.degrees.toFloat(),
            useCenter = false,
            topLeft = Offset(origin.x - arcR, origin.y - arcR),
            size = Size(arcR * 2, arcR * 2),
            style = Stroke(3.dp.toPx(), cap = StrokeCap.Round)
        )
        if (v.showStraightLineCompanion) {
            val midKnown = Math.toRadians(v.degrees / 2.0)
            drawCenteredText(
                "${v.degrees}°",
                origin.x + (arcR * 1.52f * cos(midKnown)).toFloat(),
                origin.y - (arcR * 1.52f * sin(midKnown)).toFloat(),
                16.sp.toPx(),
                ink.toArgbCompat()
            )
            val midUnknown = Math.toRadians(v.degrees + (180 - v.degrees) / 2.0)
            val ux = origin.x + (arcR * 1.52f * cos(midUnknown)).toFloat()
            val uy = origin.y - (arcR * 1.52f * sin(midUnknown)).toFloat()
            drawCircle(GentleCoral, radius = 16.dp.toPx(), center = Offset(ux, uy))
            drawCenteredText("?", ux, uy, 18.sp.toPx(), android.graphics.Color.WHITE)
        }
    }
}

private fun DrawScope.drawRulerDiagram(v: QuestionVisual.RulerDiagram, ink: Color) {
    val padX = size.width * 0.06f
    val rulerW = size.width - padX * 2f
    val rulerTop = size.height * 0.46f
    val rulerH = size.height * 0.46f
    val pxPerCm = rulerW / v.maxCm.toFloat()

    // Illustrated object above ruler
    val objStart = padX + v.startCm * pxPerCm
    val objEnd = padX + v.endCm * pxPerCm
    val objTop = size.height * 0.10f
    val objH = size.height * 0.24f

    drawRoundRect(
        color = SproutEmerald,
        topLeft = Offset(objStart, objTop),
        size = Size((objEnd - objStart).coerceAtLeast(10.dp.toPx()), objH),
        cornerRadius = CornerRadius(8.dp.toPx())
    )
    drawLine(GentleCoral, Offset(objStart, objTop + objH), Offset(objStart, rulerTop), strokeWidth = 2.dp.toPx())
    drawLine(GentleCoral, Offset(objEnd, objTop + objH), Offset(objEnd, rulerTop), strokeWidth = 2.dp.toPx())

    // Ruler body
    drawRoundRect(Color(0xFFFFE8A3), Offset(padX - 4.dp.toPx(), rulerTop), Size(rulerW + 8.dp.toPx(), rulerH), CornerRadius(7.dp.toPx()))
    drawRoundRect(SunnyAmber, Offset(padX - 4.dp.toPx(), rulerTop), Size(rulerW + 8.dp.toPx(), rulerH), CornerRadius(7.dp.toPx()), style = Stroke(2.dp.toPx()))

    val rulerInk = InkCharcoal
    val labelPx = 14.sp.toPx()
    for (cm in 0..v.maxCm) {
        val x = padX + cm * pxPerCm
        drawLine(rulerInk, Offset(x, rulerTop), Offset(x, rulerTop + rulerH * 0.40f), strokeWidth = 2.dp.toPx())
        if (v.maxCm <= 12 || cm % 2 == 0) {
            drawCenteredText(cm.toString(), x, rulerTop + rulerH * 0.72f, labelPx, rulerInk.toArgbCompat())
        }
        if (cm < v.maxCm) {
            val halfX = x + pxPerCm * 0.5f
            drawLine(rulerInk.copy(alpha = 0.65f), Offset(halfX, rulerTop), Offset(halfX, rulerTop + rulerH * 0.24f), strokeWidth = 1.4.dp.toPx())
        }
    }
}

private fun DrawScope.drawBeakerDiagram(v: QuestionVisual.BeakerDiagram, ink: Color) {
    val beakerW = (size.width * 0.48f).coerceAtMost(170.dp.toPx())
    val beakerH = size.height * 0.86f
    val left = (size.width - beakerW) / 2f
    val top = (size.height - beakerH) / 2f

    val fillRatio = (v.filledMl.toFloat() / v.maxMl.toFloat()).coerceIn(0f, 1f)
    val waterH = (beakerH - 8.dp.toPx()) * fillRatio
    drawRoundRect(
        color = SkyCerulean.copy(alpha = 0.45f),
        topLeft = Offset(left + 4.dp.toPx(), top + beakerH - waterH - 3.dp.toPx()),
        size = Size(beakerW - 8.dp.toPx(), waterH),
        cornerRadius = CornerRadius(6.dp.toPx())
    )
    drawRoundRect(ink.copy(alpha = 0.75f), Offset(left, top), Size(beakerW, beakerH), CornerRadius(10.dp.toPx()), style = Stroke(2.5.dp.toPx()))

    var ml = v.stepMl
    val labelPx = 14.sp.toPx()
    while (ml <= v.maxMl) {
        val ratio = ml.toFloat() / v.maxMl.toFloat()
        val y = top + beakerH - (beakerH - 8.dp.toPx()) * ratio - 3.dp.toPx()
        drawLine(ink, Offset(left, y), Offset(left + 16.dp.toPx(), y), strokeWidth = 2.dp.toPx())
        drawCenteredText("${ml}ml", left + beakerW * 0.62f, y, labelPx, ink.toArgbCompat())
        ml += v.stepMl
    }
}

private fun DrawScope.drawAnalogueClock(v: QuestionVisual.AnalogueClock, ink: Color) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val r = min(size.width, size.height) * 0.46f
    val dialInk = InkCharcoal

    drawCircle(Color.White, radius = r, center = Offset(cx, cy))
    drawCircle(SproutEmerald, radius = r, center = Offset(cx, cy), style = Stroke(4.dp.toPx()))

    for (m in 0 until 60) {
        val angle = Math.toRadians((m * 6 - 90).toDouble())
        val isHour = m % 5 == 0
        val inner = r * (if (isHour) 0.83f else 0.90f)
        val outer = r * 0.95f
        drawLine(
            color = if (isHour) dialInk else dialInk.copy(alpha = 0.35f),
            start = Offset(cx + (inner * cos(angle)).toFloat(), cy + (inner * sin(angle)).toFloat()),
            end = Offset(cx + (outer * cos(angle)).toFloat(), cy + (outer * sin(angle)).toFloat()),
            strokeWidth = if (isHour) 2.2.dp.toPx() else 1.dp.toPx(),
            cap = StrokeCap.Round
        )
    }

    for (h in 1..12) {
        val angle = Math.toRadians((h * 30 - 90).toDouble())
        val tx = cx + (r * 0.68f * cos(angle)).toFloat()
        val ty = cy + (r * 0.68f * sin(angle)).toFloat()
        drawCenteredText(h.toString(), tx, ty, r * 0.22f, dialInk.toArgbCompat())
    }

    val minAngle = Math.toRadians((v.minute * 6.0) - 90.0)
    drawLine(
        color = SkyCerulean,
        start = Offset(cx, cy),
        end = Offset(cx + (r * 0.72f * cos(minAngle)).toFloat(), cy + (r * 0.72f * sin(minAngle)).toFloat()),
        strokeWidth = 3.2.dp.toPx(),
        cap = StrokeCap.Round
    )
    val hourAngle = Math.toRadians(((v.hour % 12) * 30.0 + v.minute * 0.5) - 90.0)
    drawLine(
        color = dialInk,
        start = Offset(cx, cy),
        end = Offset(cx + (r * 0.46f * cos(hourAngle)).toFloat(), cy + (r * 0.46f * sin(hourAngle)).toFloat()),
        strokeWidth = 5.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawCircle(SunnyAmber, radius = 5.dp.toPx(), center = Offset(cx, cy))
    drawCircle(dialInk, radius = 5.dp.toPx(), center = Offset(cx, cy), style = Stroke(1.5.dp.toPx()))
}

private fun DrawScope.drawUkCoins(v: QuestionVisual.UkCoinsDiagram) {
    val count = v.coinsPence.size.coerceAtLeast(1)
    val maxR = min((size.width / (count * 2.35f)), size.height * 0.36f)
        .coerceIn(18.dp.toPx(), 36.dp.toPx())
    val gap = maxR * 2.22f
    val startX = (size.width - (count - 1) * gap) / 2f
    val cy = size.height / 2f

    v.coinsPence.forEachIndexed { i, pence ->
        val cx = startX + i * gap
        val label = when {
            pence >= 100 -> "£${pence / 100}"
            else -> "${pence}p"
        }
        val (outerColor, innerColor, isHeptagon) = when (pence) {
            1, 2 -> Triple(Color(0xFFB86B3B), Color(0xFFD68A59), false)
            5, 10 -> Triple(Color(0xFF94A3B8), Color(0xFFCBD5E1), false)
            20, 50 -> Triple(Color(0xFF8B9AB0), Color(0xFFD8E1EC), true)
            else -> Triple(Color(0xFFE0B235), Color(0xFFE2E8F0), false)
        }
        val r = if (pence == 1 || pence == 5) maxR * 0.86f else maxR
        if (isHeptagon) {
            val path = Path()
            for (s in 0 until 7) {
                val a = -PI / 2.0 + 2.0 * PI * s / 7.0
                val px = cx + (r * cos(a)).toFloat()
                val py = cy + (r * sin(a)).toFloat()
                if (s == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            path.close()
            drawPath(path, innerColor)
            drawPath(path, outerColor, style = Stroke(2.5.dp.toPx()))
        } else {
            drawCircle(outerColor, radius = r, center = Offset(cx, cy))
            drawCircle(innerColor, radius = r * 0.78f, center = Offset(cx, cy))
        }
        drawCenteredText(label, cx, cy, r * 0.62f, android.graphics.Color.parseColor("#1E293B"))
    }
}

private fun DrawScope.drawArrayGrid(v: QuestionVisual.ArrayGrid, pondPhase: Float) {
    val cell = min(size.width / (v.cols + 1.1f), size.height / (v.rows + 0.75f))
        .coerceIn(15.dp.toPx(), 34.dp.toPx())
    val startX = (size.width - (v.cols - 1) * cell) / 2f
    val startY = (size.height - (v.rows - 1) * cell) / 2f
    val useLilyPads = (v.rows + v.cols) % 2 == 0
    val rowGreens = listOf(SproutEmerald, Color(0xFF4ADE80), Color(0xFF10B981), Color(0xFF84CC16))
    val rowSpawnTints = listOf(SkyCerulean, SproutEmerald, SunnyAmber, GentleCoral)

    var idx = 0
    for (r in 0 until v.rows) {
        for (c in 0 until v.cols) {
            val cx = startX + c * cell
            val cy = startY + r * cell
            if (useLilyPads) {
                drawCountingLilyPad(
                    center = Offset(cx, cy),
                    radius = cell * 0.38f,
                    primaryGreen = rowGreens[r % rowGreens.size],
                    phase = pondPhase,
                    index = idx,
                    hasBlossom = (c == 0 && r % 2 == 0)
                )
            } else {
                drawFrogspawnEgg(
                    center = Offset(cx, cy),
                    radius = cell * 0.38f,
                    tintColor = rowSpawnTints[r % rowSpawnTints.size],
                    phase = pondPhase,
                    index = idx
                )
            }
            idx++
        }
    }
}

private fun DrawScope.drawFractionDiagram(v: QuestionVisual.FractionDiagram, ink: Color) {
    val lineInk = InkCharcoal
    val strokeW = 2.2.dp.toPx()
    if (v.style == FractionVisualStyle.PIE) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = min(size.width, size.height) * 0.43f
        val sweep = 360f / v.denominator
        for (i in 0 until v.denominator) {
            val start = -90f + i * sweep
            val fill = if (i < v.numerator) SproutEmerald else Color.White
            drawArc(fill, start, sweep, true, Offset(cx - r, cy - r), Size(r * 2, r * 2))
            drawArc(lineInk.copy(alpha = 0.65f), start, sweep, true, Offset(cx - r, cy - r), Size(r * 2, r * 2), style = Stroke(strokeW))
        }
    } else {
        val barW = size.width * 0.88f
        val barH = size.height * 0.48f
        val left = (size.width - barW) / 2f
        val top = (size.height - barH) / 2f
        val segW = barW / v.denominator
        for (i in 0 until v.denominator) {
            val fill = if (i < v.numerator) BerryPlum else Color.White
            drawRect(fill, Offset(left + i * segW, top), Size(segW, barH))
            drawRect(lineInk.copy(alpha = 0.65f), Offset(left + i * segW, top), Size(segW, barH), style = Stroke(strokeW))
        }
    }
}

private fun DrawScope.drawBarChart(v: QuestionVisual.BarChartDiagram, ink: Color) {
    val leftPad = 32.dp.toPx()
    val bottomPad = 24.dp.toPx()
    val topPad = 20.dp.toPx()
    val chartW = size.width - leftPad - 10.dp.toPx()
    val chartH = size.height - topPad - bottomPad

    drawCenteredText(v.title, size.width / 2f, 8.dp.toPx(), 15.sp.toPx(), ink.toArgbCompat())

    var tick = 0
    val axisLabelPx = 13.sp.toPx()
    while (tick <= v.maxScale) {
        val ratio = tick.toFloat() / v.maxScale.toFloat()
        val y = topPad + chartH * (1f - ratio)
        drawLine(ink.copy(alpha = 0.16f), Offset(leftPad, y), Offset(leftPad + chartW, y), 1.dp.toPx())
        drawCenteredText(tick.toString(), leftPad - 14.dp.toPx(), y, axisLabelPx, ink.toArgbCompat(), bold = false)
        tick += v.stepScale
    }

    val barColors = listOf(SproutEmerald, SkyCerulean, SunnyAmber, BerryPlum)
    val slotW = chartW / v.values.size.coerceAtLeast(1)
    val barW = slotW * 0.56f

    v.values.forEachIndexed { i, value ->
        val h = chartH * (value.toFloat() / v.maxScale.toFloat()).coerceIn(0f, 1f)
        val x = leftPad + i * slotW + (slotW - barW) / 2f
        val y = topPad + chartH - h
        drawRoundRect(barColors[i % barColors.size], Offset(x, y), Size(barW, h), CornerRadius(6.dp.toPx()))
        drawCenteredText(v.labels.getOrElse(i) { "" }, x + barW / 2f, topPad + chartH + 14.dp.toPx(), 14.sp.toPx(), ink.toArgbCompat())
    }
}

private fun DrawScope.drawHundredSquare(v: QuestionVisual.HundredSquare, ink: Color) {
    val gridSize = min(size.width, size.height) * 0.90f
    val left = (size.width - gridSize) / 2f
    val top = (size.height - gridSize) / 2f
    val cell = gridSize / 10f

    val gridInk = InkCharcoal
    for (r in 0 until 10) {
        for (c in 0 until 10) {
            val idx = c * 10 + r
            val fill = if (idx < v.shadedCells) SkyCerulean else Color.White
            drawRect(fill, Offset(left + c * cell, top + r * cell), Size(cell, cell))
            drawRect(gridInk.copy(alpha = 0.28f), Offset(left + c * cell, top + r * cell), Size(cell, cell), style = Stroke(1.dp.toPx()))
        }
    }
    drawRect(gridInk.copy(alpha = 0.65f), Offset(left, top), Size(gridSize, gridSize), style = Stroke(2.dp.toPx()))
}

private fun Color.toArgbCompat(): Int {
    val a = (alpha * 255).toInt() and 0xFF
    val r = (red * 255).toInt() and 0xFF
    val g = (green * 255).toInt() and 0xFF
    val b = (blue * 255).toInt() and 0xFF
    return (a shl 24) or (r shl 16) or (g shl 8) or b
}
