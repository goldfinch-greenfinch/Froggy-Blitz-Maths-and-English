package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.FractionVisualStyle
import com.example.domain.model.QuestionVisual
import com.example.domain.model.ShapeType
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
 * Parametric Jetpack Compose Canvas renderer for all UK Primary maths diagram types.
 * Uses DrawScope dimensions, density-scaled dp/sp units, and gentle amphibian pond animations
 * deferred to the draw phase so every level visual is crisp, lively, and effortless to read.
 */
@Composable
private fun rememberPondAnimationPhaseState(): State<Float> {
    val transition = rememberInfiniteTransition(label = "pond_counters_anim")
    return transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pond_wave_phase"
    )
}

@Composable
fun QuestionVisualCanvas(
    visual: QuestionVisual,
    modifier: Modifier = Modifier,
    compactMode: Boolean = false
) {
    val pondPhaseState = rememberPondAnimationPhaseState()

    val isPondWaterVisual = visual is QuestionVisual.DotCluster ||
        visual is QuestionVisual.TenFrame ||
        visual is QuestionVisual.ArrayGrid ||
        visual is QuestionVisual.DoublesMirrorDiagram ||
        visual is QuestionVisual.NumberLine ||
        visual is QuestionVisual.SequenceTilesDiagram ||
        visual is QuestionVisual.BeakerDiagram ||
        visual is QuestionVisual.CircleMeasureDiagram ||
        visual is QuestionVisual.CoordinateGridDiagram

    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val bgBrush = when {
        isPondWaterVisual && !isDark -> Brush.verticalGradient(
            colors = listOf(
                SkyCerulean.copy(alpha = 0.13f),
                Color(0xFFE0F7F4).copy(alpha = 0.72f),
                SproutEmerald.copy(alpha = 0.11f)
            )
        )
        isPondWaterVisual && isDark -> Brush.verticalGradient(
            colors = listOf(
                Color(0xFF0E2A30).copy(alpha = 0.72f),
                Color(0xFF102822).copy(alpha = 0.80f)
            )
        )
        !isDark -> Brush.verticalGradient(
            colors = listOf(
                Color(0xFFF3FBF6),
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.52f)
            )
        )
        else -> Brush.verticalGradient(
            colors = listOf(
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.62f),
                Color(0xFF12261F).copy(alpha = 0.85f)
            )
        )
    }
    val borderColor = if (isPondWaterVisual) {
        SkyCerulean.copy(alpha = if (isDark) 0.34f else 0.28f)
    } else {
        SproutEmerald.copy(alpha = if (isDark) 0.28f else 0.22f)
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
        is QuestionVisual.TimetableDiagram,
        is QuestionVisual.TallyChartDiagram,
        is QuestionVisual.PictogramDiagram,
        is QuestionVisual.VennDiagram,
        is QuestionVisual.RectilinearLShapeDiagram -> if (compactMode) 182.dp else 220.dp
        is QuestionVisual.NumberLine,
        is QuestionVisual.SequenceTilesDiagram,
        is QuestionVisual.Net3DDiagram,
        is QuestionVisual.TriangleAreaDiagram,
        is QuestionVisual.ParallelogramAreaDiagram -> if (compactMode) 166.dp else 196.dp
        is QuestionVisual.UkCoinsDiagram -> when {
            visual.notesPounds.isNotEmpty() && visual.coinsPence.isNotEmpty() -> if (compactMode) 186.dp else 224.dp
            visual.notesPounds.isNotEmpty() -> if (compactMode) 136.dp else 160.dp
            else -> if (compactMode) 158.dp else 188.dp
        }
        is QuestionVisual.RulerDiagram -> if (compactMode) 150.dp else 176.dp
        is QuestionVisual.HighlightedNumberDiagram,
        is QuestionVisual.RoundingNumberLineDiagram,
        is QuestionVisual.FunctionMachineDiagram -> if (compactMode) 136.dp else 156.dp
        is QuestionVisual.PlaceValueShiftDiagram,
        is QuestionVisual.DualClockDiagram,
        is QuestionVisual.QuadAnglesDiagram,
        is QuestionVisual.BarModelDiagram,
        is QuestionVisual.EqualSharingDiagram,
        is QuestionVisual.MeanBlocksDiagram -> if (compactMode) 168.dp else 196.dp
        else -> if (compactMode) 158.dp else 188.dp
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
            .background(bgBrush)
            .border(1.2.dp, borderColor, RoundedCornerShape(22.dp))
            .padding(horizontal = horizontalPad, vertical = 10.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val pondPhase = pondPhaseState.value
            when (visual) {
                is QuestionVisual.DotCluster -> drawDotCluster(visual, pondPhase)
                is QuestionVisual.TenFrame -> drawTenFrame(visual, inkColor, pondPhase)
                is QuestionVisual.NumberLine -> drawNumberLine(visual, inkColor, pondPhase)
                is QuestionVisual.BaseTenBlocks -> drawBaseTenBlocks(visual, inkColor, pondPhase)
                is QuestionVisual.ShapeDiagram -> drawShapeDiagram(visual, inkColor, pondPhase)
                is QuestionVisual.AngleDiagram -> drawAngleDiagram(visual, inkColor, pondPhase)
                is QuestionVisual.RulerDiagram -> with(RulerAndMeasureVisualRenderers) { drawRulerDiagram(visual, inkColor, pondPhase) }
                is QuestionVisual.BeakerDiagram -> with(RulerAndMeasureVisualRenderers) { drawBeakerDiagram(visual, inkColor, pondPhase) }
                is QuestionVisual.AnalogueClock -> with(RulerAndMeasureVisualRenderers) { drawAnalogueClock(visual, inkColor, pondPhase) }
                is QuestionVisual.UkCoinsDiagram -> with(RulerAndMeasureVisualRenderers) { drawUkCoins(visual, pondPhase) }
                is QuestionVisual.ArrayGrid -> drawArrayGrid(visual, pondPhase)
                is QuestionVisual.FractionDiagram -> drawFractionDiagram(visual, inkColor, pondPhase)
                is QuestionVisual.BarChartDiagram -> drawBarChart(visual, inkColor, pondPhase)
                is QuestionVisual.HundredSquare -> drawHundredSquare(visual, inkColor, pondPhase)
                is QuestionVisual.DoublesMirrorDiagram -> with(ExtendedVisualRenderers) { drawDoublesMirror(visual, inkColor, pondPhase) }
                is QuestionVisual.DialScaleDiagram -> with(ExtendedVisualRenderers) { drawDialScale(visual, inkColor, pondPhase) }
                is QuestionVisual.SymmetryDiagram -> with(ExtendedVisualRenderers) { drawSymmetry(visual, inkColor, pondPhase) }
                is QuestionVisual.Solid3DDiagram -> with(ExtendedVisualRenderers) { drawSolid3D(visual, inkColor, pondPhase) }
                is QuestionVisual.ThermometerDiagram -> with(ExtendedVisualRenderers) { drawThermometer(visual, inkColor, pondPhase) }
                is QuestionVisual.CoordinateGridDiagram -> with(ExtendedVisualRenderers) { drawCoordinateGrid(visual, inkColor, pondPhase) }
                is QuestionVisual.CalendarDiagram -> with(FullCurriculumVisualRenderers) { drawCalendar(visual, inkColor, pondPhase) }
                is QuestionVisual.CompassDiagram -> with(FullCurriculumVisualRenderers) { drawCompass(visual, inkColor, pondPhase) }
                is QuestionVisual.SequenceTilesDiagram -> with(FullCurriculumVisualRenderers) { drawSequenceTiles(visual, inkColor, pondPhase) }
                is QuestionVisual.SquareGridDiagram -> with(FullCurriculumVisualRenderers) { drawSquareGrid(visual, inkColor, pondPhase) }
                is QuestionVisual.CuboidVolumeDiagram -> with(FullCurriculumVisualRenderers) { drawCuboidVolume(visual, inkColor, pondPhase) }
                is QuestionVisual.CircleMeasureDiagram -> with(FullCurriculumVisualRenderers) { drawCircleMeasure(visual, inkColor, pondPhase) }
                is QuestionVisual.TriangleAnglesDiagram -> with(FullCurriculumVisualRenderers) { drawTriangleAngles(visual, inkColor, pondPhase) }
                is QuestionVisual.LineGraphDiagram -> with(FullCurriculumVisualRenderers) { drawLineGraph(visual, inkColor, pondPhase) }
                is QuestionVisual.PieChartDiagram -> with(FullCurriculumVisualRenderers) { drawPieChart(visual, inkColor, pondPhase) }
                is QuestionVisual.TimetableDiagram -> with(FullCurriculumVisualRenderers) { drawTimetable(visual, inkColor, pondPhase) }
                is QuestionVisual.TallyChartDiagram -> with(ExpandedMathsVisualRenderers) { drawTallyChart(visual, inkColor, pondPhase) }
                is QuestionVisual.PictogramDiagram -> with(ExpandedMathsVisualRenderers) { drawPictogram(visual, inkColor, pondPhase) }
                is QuestionVisual.VennDiagram -> with(ExpandedMathsVisualRenderers) { drawVennDiagram(visual, inkColor, pondPhase) }
                is QuestionVisual.LineRelationDiagram -> with(ExpandedMathsVisualRenderers) { drawLineRelation(visual, inkColor, pondPhase) }
                is QuestionVisual.PolygonClassifyDiagram -> with(ExpandedMathsVisualRenderers) { drawPolygonClassify(visual, inkColor, pondPhase) }
                is QuestionVisual.Net3DDiagram -> with(ExpandedMathsVisualRenderers) { drawNet3D(visual, inkColor, pondPhase) }
                is QuestionVisual.RectilinearLShapeDiagram -> with(ExpandedMathsVisualRenderers) { drawRectilinearLShape(visual, inkColor, pondPhase) }
                is QuestionVisual.TriangleAreaDiagram -> with(ExpandedMathsVisualRenderers) { drawTriangleArea(visual, inkColor, pondPhase) }
                is QuestionVisual.ParallelogramAreaDiagram -> with(ExpandedMathsVisualRenderers) { drawParallelogramArea(visual, inkColor, pondPhase) }
                is QuestionVisual.HighlightedNumberDiagram -> with(ExtraMathsVisualRenderers) { drawHighlightedNumber(visual, inkColor, pondPhase) }
                is QuestionVisual.PlaceValueShiftDiagram -> with(ExtraMathsVisualRenderers) { drawPlaceValueShift(visual, inkColor, pondPhase) }
                is QuestionVisual.RoundingNumberLineDiagram -> with(ExtraMathsVisualRenderers) { drawRoundingNumberLine(visual, inkColor, pondPhase) }
                is QuestionVisual.DualClockDiagram -> with(ExtraMathsVisualRenderers) { drawDualClocks(visual, inkColor, pondPhase) }
                is QuestionVisual.QuadAnglesDiagram -> with(ExtraMathsVisualRenderers) { drawQuadAngles(visual, inkColor, pondPhase) }
                is QuestionVisual.BarModelDiagram -> with(ExtraMathsVisualRenderers) { drawBarModel(visual, inkColor, pondPhase) }
                is QuestionVisual.FunctionMachineDiagram -> with(ExtraMathsVisualRenderers) { drawFunctionMachine(visual, inkColor, pondPhase) }
                is QuestionVisual.EqualSharingDiagram -> with(ExtraMathsVisualRenderers) { drawEqualSharing(visual, inkColor, pondPhase) }
                is QuestionVisual.MeanBlocksDiagram -> with(ExtraMathsVisualRenderers) { drawMeanBlocks(visual, inkColor, pondPhase) }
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
    with(RulerAndMeasureVisualRenderers) {
        drawPondDiagramAmbiance(pondPhase, tint = SkyCerulean, intensity = 0.9f)
    }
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
    with(RulerAndMeasureVisualRenderers) {
        drawPondDiagramAmbiance(pondPhase, tint = SkyCerulean, intensity = 0.85f)
    }
    val cols = 5
    val rows = if (v.totalSlots <= 5) 1 else 2
    val cellSize = min((size.width * 0.88f) / cols, (size.height * 0.82f) / rows)
    val gridW = cellSize * cols
    val gridH = cellSize * rows
    val left = (size.width - gridW) / 2f
    val top = (size.height - gridH) / 2f

    val corner = 12.dp.toPx()
    val useFrogspawn = v.totalSlots <= 5

    // Soft cast pond shadow beneath the bamboo pond tray
    drawRoundRect(
        color = PondDeep.copy(alpha = 0.14f),
        topLeft = Offset(left + 2.dp.toPx(), top + 4.dp.toPx()),
        size = Size(gridW, gridH),
        cornerRadius = CornerRadius(corner)
    )
    // Cool sunlit lagoon tray backdrop
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFFE0F7FA), Color(0xFFCCFBF1)),
            startY = top,
            endY = top + gridH
        ),
        topLeft = Offset(left, top),
        size = Size(gridW, gridH),
        cornerRadius = CornerRadius(corner)
    )
    for (r in 0 until rows) {
        for (c in 0 until cols) {
            val x = left + c * cellSize
            val y = top + r * cellSize
            drawRect(
                color = PondDeep.copy(alpha = 0.22f),
                topLeft = Offset(x, y),
                size = Size(cellSize, cellSize),
                style = Stroke(1.6.dp.toPx())
            )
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
    // Warm handcrafted bamboo dock border
    drawRoundRect(
        color = Color(0xFFB45309).copy(alpha = 0.72f),
        topLeft = Offset(left, top),
        size = Size(gridW, gridH),
        cornerRadius = CornerRadius(corner),
        style = Stroke(3.2.dp.toPx())
    )
}

/**
 * Large, frog-hop themed number line where every number sits in a spacious lily-pad badge,
 * an animated mini frog hops gracefully toward the mystery "?" spot, and every number is crisp.
 */
private fun DrawScope.drawNumberLine(v: QuestionVisual.NumberLine, ink: Color, pondPhase: Float) {
    with(RulerAndMeasureVisualRenderers) {
        drawPondDiagramAmbiance(pondPhase, tint = SkyCerulean, intensity = 0.85f)
    }
    val count = v.count.coerceAtLeast(2)
    val maxNumChars = (0 until count).maxOf { (v.start + it * v.step).toString().length }
    val slotW = size.width / count.toFloat()
    val padX = (slotW * 0.52f).coerceIn(22.dp.toPx(), 42.dp.toPx())
    val usableW = (size.width - padX * 2f).coerceAtLeast(1f)
    val stepX = usableW / (count - 1)

    val lineY = size.height * 0.45f
    val arcH = (size.height * 0.33f).coerceIn(28.dp.toPx(), 54.dp.toPx())

    // Pond hop arcs between each stepping stone
    for (i in 0 until count - 1) {
        val x = padX + i * stepX
        val touchesMissing = (i == v.highlightIndex || i + 1 == v.highlightIndex)
        drawArc(
            color = if (touchesMissing) SunnyAmber.copy(alpha = 0.90f) else SproutEmerald.copy(alpha = 0.55f),
            startAngle = 192f,
            sweepAngle = 156f,
            useCenter = false,
            topLeft = Offset(x + 2.dp.toPx(), lineY - arcH),
            size = Size((stepX - 4.dp.toPx()).coerceAtLeast(8f), arcH * 1.35f),
            style = Stroke(width = if (touchesMissing) 3.4.dp.toPx() else 2.6.dp.toPx(), cap = StrokeCap.Round)
        )
    }

    // Shimmering pond stream track bar
    drawLine(
        color = SkyCerulean.copy(alpha = 0.25f),
        start = Offset(padX - 8.dp.toPx(), lineY),
        end = Offset(size.width - padX + 8.dp.toPx(), lineY),
        strokeWidth = 9.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawLine(
        color = SkyCerulean.copy(alpha = 0.80f),
        start = Offset(padX - 6.dp.toPx(), lineY),
        end = Offset(size.width - padX + 6.dp.toPx(), lineY),
        strokeWidth = 3.8.dp.toPx(),
        cap = StrokeCap.Round
    )

    // Animated tiny green frog hopping along the arc leading into the mystery "?" lily pad!
    val hopArcIdx = when {
        v.highlightIndex > 0 -> v.highlightIndex - 1
        else -> 0
    }.coerceIn(0, count - 2)
    val facingRight = v.highlightIndex > 0
    val hopT = (((pondPhase / (2.0 * PI).toFloat()) % 1f) + 1f) % 1f
    val easedT = 0.5f - 0.5f * cos(hopT * PI).toFloat()
    val fromX = padX + hopArcIdx * stepX
    val toX = padX + (hopArcIdx + 1) * stepX
    val frogX = if (facingRight) fromX + (toX - fromX) * easedT else toX - (toX - fromX) * easedT
    val frogLift = sin(easedT * PI).toFloat() * (arcH * 0.78f)
    val frogY = lineY - 8.dp.toPx() - frogLift
    val frogTilt = if (facingRight) (0.5f - easedT) * -28f else (0.5f - easedT) * 28f
    with(RulerAndMeasureVisualRenderers) {
        drawMiniHoppingFrog(
            center = Offset(frogX, frogY),
            radius = (stepX * 0.16f).coerceIn(7.5.dp.toPx(), 11.5.dp.toPx()),
            facingRight = facingRight,
            tiltDeg = frogTilt
        )
    }

    // Generous badge dimensions scaled proportionally to available space & screen density
    val pillW = (stepX * 0.88f).coerceIn(38.dp.toPx(), 64.dp.toPx())
    val pillH = (size.height * 0.34f).coerceIn(42.dp.toPx(), 56.dp.toPx())
    val pillTop = lineY + 14.dp.toPx()
    val pillCenterY = pillTop + pillH / 2f

    val maxDesiredSp = when {
        maxNumChars >= 4 -> 17.sp.toPx()
        maxNumChars == 3 -> 20.sp.toPx()
        else -> 24.sp.toPx()
    }
    val fitWidthFactor = when {
        maxNumChars >= 4 -> 0.31f
        maxNumChars == 3 -> 0.39f
        else -> 0.52f
    }
    val numTextPx = min(maxDesiredSp, min(pillW * fitWidthFactor, pillH * 0.58f))
        .coerceAtLeast(15.sp.toPx())

    val glowPulse = 0.24f + 0.14f * sin(pondPhase * 2f)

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
            radius = if (isMissing) 9.5.dp.toPx() else 7.2.dp.toPx(),
            primaryGreen = if (isMissing) SunnyAmber else SproutEmerald,
            phase = pondPhase,
            index = i,
            hasBlossom = isMissing
        )

        if (isMissing) {
            val boxW = (pillW * 1.10f).coerceAtMost(stepX * 0.96f)
            val boxH = pillH * 1.14f
            val boxTop = pillCenterY - boxH / 2f
            val glowPad = (4.5f + 1.5f * sin(pondPhase * 2f)).dp.toPx()
            // Warm pulsing golden highlight glow
            drawRoundRect(
                color = FrogGold.copy(alpha = glowPulse),
                topLeft = Offset(x - boxW / 2f - glowPad, boxTop - glowPad),
                size = Size(boxW + glowPad * 2f, boxH + glowPad * 2f),
                cornerRadius = CornerRadius(17.dp.toPx())
            )
            // Bold golden mystery badge
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(FrogGold, SunnyAmber),
                    startY = boxTop,
                    endY = boxTop + boxH
                ),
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

/**
 * Amphibian-styled Base-Ten blocks:
 * - Hundreds (if present): 10×10 woven lily-reed square mats
 * - Tens: Segmented emerald bamboo stalks with subtle leaf sprouts & 10 clear joints
 * - Ones: Glossy golden pond-amber dewdrop cubes
 */
private fun DrawScope.drawBaseTenBlocks(v: QuestionVisual.BaseTenBlocks, ink: Color, pondPhase: Float) {
    with(RulerAndMeasureVisualRenderers) {
        drawPondDiagramAmbiance(pondPhase, tint = SproutEmerald, intensity = 0.75f)
    }
    val rodH = size.height * 0.74f
    val startY = (size.height - rodH) / 2f + 4.dp.toPx()
    val flatSize = (rodH * 0.82f).coerceAtMost(size.width * 0.28f)
    val flatGap = 8.dp.toPx()
    val hundredsW = if (v.hundreds > 0) v.hundreds * (flatSize + flatGap) + 8.dp.toPx() else 0f

    val rodW = (size.width * 0.052f).coerceIn(11.dp.toPx(), 19.dp.toPx())
    val rodGap = 7.dp.toPx()
    val cubeSize = (rodH / 10f * 1.52f).coerceIn(13.dp.toPx(), 19.dp.toPx())
    val cubeGap = 4.5.dp.toPx()
    val onesCols = (v.ones + 4) / 5
    val onesW = if (v.ones > 0) onesCols * (cubeSize + cubeGap) + 12.dp.toPx() else 0f
    val groupW = hundredsW + v.tens * (rodW + rodGap) + onesW
    var curX = ((size.width - groupW) / 2f).coerceAtLeast(8.dp.toPx())

    // Hundreds mats (10x10 pond moss tiles)
    repeat(v.hundreds) {
        val fy = startY + (rodH - flatSize)
        drawRoundRect(
            color = PondDeep.copy(alpha = 0.14f),
            topLeft = Offset(curX + 2.dp.toPx(), fy + 3.dp.toPx()),
            size = Size(flatSize, flatSize),
            cornerRadius = CornerRadius(5.dp.toPx())
        )
        drawRoundRect(
            brush = Brush.linearGradient(listOf(Color(0xFF6EE7B7), SkyCerulean)),
            topLeft = Offset(curX, fy),
            size = Size(flatSize, flatSize),
            cornerRadius = CornerRadius(5.dp.toPx())
        )
        val cell = flatSize / 10f
        for (i in 1..9) {
            drawLine(Color.White.copy(alpha = 0.45f), Offset(curX + i * cell, fy), Offset(curX + i * cell, fy + flatSize), 0.9.dp.toPx())
            drawLine(Color.White.copy(alpha = 0.45f), Offset(curX, fy + i * cell), Offset(curX + flatSize, fy + i * cell), 0.9.dp.toPx())
        }
        drawRoundRect(PondDeep.copy(alpha = 0.55f), Offset(curX, fy), Size(flatSize, flatSize), CornerRadius(5.dp.toPx()), style = Stroke(1.5.dp.toPx()))
        curX += flatSize + flatGap
    }
    if (v.hundreds > 0) curX += 6.dp.toPx()

    // Tens rods styled as segmented emerald bamboo stalks with gentle leaf bud on top!
    val leafSway = sin(pondPhase * 1.4f) * 2.dp.toPx()
    repeat(v.tens) { idx ->
        // Cast shadow
        drawRoundRect(
            color = PondDeep.copy(alpha = 0.14f),
            topLeft = Offset(curX + 2.dp.toPx(), startY + 2.dp.toPx()),
            size = Size(rodW, rodH),
            cornerRadius = CornerRadius(5.dp.toPx())
        )
        // Bamboo stalk gradient
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0xFF6EE7B7), PondLilyBright, SproutEmerald, PondMid),
                startX = curX,
                endX = curX + rodW
            ),
            topLeft = Offset(curX, startY),
            size = Size(rodW, rodH),
            cornerRadius = CornerRadius(5.dp.toPx())
        )
        // Glossy vertical sheen
        drawRoundRect(
            color = Color.White.copy(alpha = 0.30f),
            topLeft = Offset(curX + rodW * 0.16f, startY + 3.dp.toPx()),
            size = Size(rodW * 0.22f, rodH - 6.dp.toPx()),
            cornerRadius = CornerRadius(3.dp.toPx())
        )
        // 10 crisp bamboo node dividers
        val segH = rodH / 10f
        for (s in 1..9) {
            val ny = startY + s * segH
            drawLine(
                color = Color(0xFFECFDF5).copy(alpha = 0.85f),
                start = Offset(curX + 1.dp.toPx(), ny),
                end = Offset(curX + rodW - 1.dp.toPx(), ny),
                strokeWidth = 1.6.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = PondDeep.copy(alpha = 0.32f),
                start = Offset(curX + 1.dp.toPx(), ny + 1.2.dp.toPx()),
                end = Offset(curX + rodW - 1.dp.toPx(), ny + 1.2.dp.toPx()),
                strokeWidth = 0.9.dp.toPx()
            )
        }
        drawRoundRect(
            color = PondDeep.copy(alpha = 0.50f),
            topLeft = Offset(curX, startY),
            size = Size(rodW, rodH),
            cornerRadius = CornerRadius(5.dp.toPx()),
            style = Stroke(1.3.dp.toPx())
        )
        // Cute tiny sprouting leaf at the top of each bamboo stalk
        val sway = if (idx % 2 == 0) leafSway else -leafSway
        drawOval(
            color = PondLilyBright,
            topLeft = Offset(curX + rodW * 0.45f + sway * 0.3f, startY - 7.dp.toPx()),
            size = Size(8.dp.toPx(), 4.5.dp.toPx())
        )
        curX += rodW + rodGap
    }

    curX += 10.dp.toPx()
    // Ones cubes styled as glossy golden pond-amber dewdrop cubes
    for (o in 0 until v.ones) {
        val col = o / 5
        val row = o % 5
        val x = curX + col * (cubeSize + cubeGap)
        val y = startY + rodH - (row + 1) * (cubeSize + cubeGap)
        drawRoundRect(
            color = Color(0xFF92400E).copy(alpha = 0.16f),
            topLeft = Offset(x + 1.5.dp.toPx(), y + 2.dp.toPx()),
            size = Size(cubeSize, cubeSize),
            cornerRadius = CornerRadius(4.5.dp.toPx())
        )
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFFF3B0), FrogGold, SunnyAmber),
                start = Offset(x, y),
                end = Offset(x + cubeSize, y + cubeSize)
            ),
            topLeft = Offset(x, y),
            size = Size(cubeSize, cubeSize),
            cornerRadius = CornerRadius(4.5.dp.toPx())
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.62f),
            radius = cubeSize * 0.16f,
            center = Offset(x + cubeSize * 0.30f, y + cubeSize * 0.28f)
        )
        drawRoundRect(
            color = Color(0xFFB45309).copy(alpha = 0.55f),
            topLeft = Offset(x, y),
            size = Size(cubeSize, cubeSize),
            cornerRadius = CornerRadius(4.5.dp.toPx()),
            style = Stroke(1.3.dp.toPx())
        )
    }
}

private fun DrawScope.drawShapeDiagram(v: QuestionVisual.ShapeDiagram, ink: Color, pondPhase: Float) {
    with(RulerAndMeasureVisualRenderers) {
        drawPondDiagramAmbiance(pondPhase, tint = SkyCerulean, intensity = 0.85f)
    }
    val cx = size.width / 2f
    val cy = size.height / 2f
    val r = min(size.width, size.height) * 0.33f
    val fillBrush = if (v.emphasiseArea) {
        Brush.linearGradient(
            colors = listOf(PondLilyBright.copy(alpha = 0.62f), SproutEmerald.copy(alpha = 0.50f)),
            start = Offset(cx - r, cy - r),
            end = Offset(cx + r, cy + r)
        )
    } else {
        Brush.linearGradient(
            colors = listOf(PondLilyBright.copy(alpha = 0.32f), SkyCerulean.copy(alpha = 0.34f)),
            start = Offset(cx - r, cy - r),
            end = Offset(cx + r, cy + r)
        )
    }
    val shapeStrokeColor = if (v.emphasisePerimeter) SunnyAmber else SkyCerulean
    val strokeW = if (v.emphasisePerimeter) 5.5.dp.toPx() else 3.2.dp.toPx()
    val vertexDotR = 4.2.dp.toPx()

    fun drawVertexDot(pt: Offset) {
        drawCircle(Color.White, vertexDotR + 1.4.dp.toPx(), pt)
        drawCircle(SproutEmerald, vertexDotR, pt)
    }

    when (v.shapeType) {
        ShapeType.CIRCLE -> {
            // Expanding subtle pond ripple ring around the circle
            val rippleT = (((pondPhase / (2.0 * PI).toFloat()) % 1f) + 1f) % 1f
            drawCircle(
                color = SkyCerulean.copy(alpha = (1f - rippleT) * 0.26f),
                radius = r * (1.02f + rippleT * 0.18f),
                center = Offset(cx, cy),
                style = Stroke(1.6.dp.toPx())
            )
            drawCircle(fillBrush, radius = r, center = Offset(cx, cy))
            drawCircle(SkyCerulean, radius = r, center = Offset(cx, cy), style = Stroke(strokeW))
        }
        ShapeType.RECTANGLE -> {
            val rectW = (r * 2.35f).coerceAtMost(size.width * 0.56f)
            val rectH = r * 1.38f
            val left = cx - rectW / 2f - if (v.heightLabel != null) 14.dp.toPx() else 0f
            val top = cy - rectH / 2f + if (v.widthLabel != null) 10.dp.toPx() else 0f
            drawRect(fillBrush, Offset(left, top), Size(rectW, rectH))
            if (v.showGridCols > 0 && v.showGridRows > 0) {
                val cw = rectW / v.showGridCols
                val ch = rectH / v.showGridRows
                for (c in 1 until v.showGridCols) {
                    drawLine(SkyCerulean.copy(alpha = 0.48f), Offset(left + c * cw, top), Offset(left + c * cw, top + rectH), 1.5.dp.toPx())
                }
                for (row in 1 until v.showGridRows) {
                    drawLine(SkyCerulean.copy(alpha = 0.48f), Offset(left, top + row * ch), Offset(left + rectW, top + row * ch), 1.5.dp.toPx())
                }
            }
            drawRect(shapeStrokeColor, Offset(left, top), Size(rectW, rectH), style = Stroke(strokeW, join = StrokeJoin.Round))
            listOf(
                Offset(left, top), Offset(left + rectW, top),
                Offset(left, top + rectH), Offset(left + rectW, top + rectH)
            ).forEach { drawVertexDot(it) }
            val labelPx = 15.sp.toPx()
            with(RulerAndMeasureVisualRenderers) {
                v.widthLabel?.let { drawDimensionPill(it, left + rectW / 2f, top - 16.dp.toPx(), labelPx) }
                v.heightLabel?.let { drawDimensionPill(it, left + rectW + 34.dp.toPx(), top + rectH / 2f, labelPx) }
            }
        }
        ShapeType.SQUARE -> {
            val side = r * 1.70f
            val left = cx - side / 2f - if (v.heightLabel != null) 12.dp.toPx() else 0f
            val top = cy - side / 2f + if (v.widthLabel != null) 10.dp.toPx() else 0f
            drawRect(fillBrush, Offset(left, top), Size(side, side))
            if (v.showGridCols > 0 && v.showGridRows > 0) {
                val cw = side / v.showGridCols
                val ch = side / v.showGridRows
                for (c in 1 until v.showGridCols) {
                    drawLine(SkyCerulean.copy(alpha = 0.48f), Offset(left + c * cw, top), Offset(left + c * cw, top + side), 1.5.dp.toPx())
                }
                for (row in 1 until v.showGridRows) {
                    drawLine(SkyCerulean.copy(alpha = 0.48f), Offset(left, top + row * ch), Offset(left + side, top + row * ch), 1.5.dp.toPx())
                }
            }
            drawRect(shapeStrokeColor, Offset(left, top), Size(side, side), style = Stroke(strokeW, join = StrokeJoin.Round))
            listOf(
                Offset(left, top), Offset(left + side, top),
                Offset(left, top + side), Offset(left + side, top + side)
            ).forEach { drawVertexDot(it) }
            val labelPx = 15.sp.toPx()
            with(RulerAndMeasureVisualRenderers) {
                v.widthLabel?.let { drawDimensionPill(it, left + side / 2f, top - 16.dp.toPx(), labelPx) }
                v.heightLabel?.let { drawDimensionPill(it, left + side + 34.dp.toPx(), top + side / 2f, labelPx) }
            }
        }
        else -> {
            val sides = v.shapeType.sides
            val path = Path()
            val startAngle = -PI / 2.0
            val polyCy = cy + if (v.widthLabel != null) -4.dp.toPx() else 0f
            val vertices = mutableListOf<Offset>()
            for (i in 0 until sides) {
                val angle = startAngle + (2.0 * PI * i / sides)
                val px = cx + (r * cos(angle)).toFloat()
                val py = polyCy + (r * sin(angle)).toFloat()
                vertices.add(Offset(px, py))
                if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            path.close()
            drawPath(path, fillBrush)
            drawPath(path, SkyCerulean, style = Stroke(strokeW, join = StrokeJoin.Round))
            vertices.forEach { drawVertexDot(it) }
            v.widthLabel?.let {
                with(RulerAndMeasureVisualRenderers) {
                    drawDimensionPill(it, cx, polyCy + r + 16.dp.toPx(), 15.sp.toPx())
                }
            }
        }
    }
}

private fun DrawScope.drawAngleDiagram(v: QuestionVisual.AngleDiagram, ink: Color, pondPhase: Float) {
    with(RulerAndMeasureVisualRenderers) {
        drawPondDiagramAmbiance(pondPhase, tint = SunnyAmber, intensity = 0.8f)
    }
    if (v.showCrossingLines) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val len = min(size.width * 0.38f, size.height * 0.42f)
        val ang = Math.toRadians(32.0)
        drawLine(PondDeep, Offset(cx - len, cy), Offset(cx + len, cy), 3.6.dp.toPx(), StrokeCap.Round)
        drawLine(
            SkyCerulean,
            Offset(cx - (len * cos(ang)).toFloat(), cy + (len * sin(ang)).toFloat()),
            Offset(cx + (len * cos(ang)).toFloat(), cy - (len * sin(ang)).toFloat()),
            3.6.dp.toPx(),
            StrokeCap.Round
        )
        val arcR = len * 0.42f
        drawArc(FrogGold.copy(alpha = 0.30f), -32f, 32f, true, Offset(cx - arcR, cy - arcR), Size(arcR * 2, arcR * 2))
        drawArc(GentleCoral.copy(alpha = 0.25f), 148f, 32f, true, Offset(cx - arcR, cy - arcR), Size(arcR * 2, arcR * 2))
        with(RulerAndMeasureVisualRenderers) {
            drawDimensionPill("${v.degrees}°", cx + arcR * 1.45f, cy - arcR * 0.40f, 14.sp.toPx(), borderColor = SunnyAmber)
        }
        drawCircle(GentleCoral, 14.dp.toPx(), Offset(cx - arcR * 1.45f, cy + arcR * 0.40f))
        drawCenteredText("?", cx - arcR * 1.45f, cy + arcR * 0.40f, 16.sp.toPx(), android.graphics.Color.WHITE)
        drawCircle(FrogGold, 5.5.dp.toPx(), Offset(cx, cy))
        return
    }
    if (v.showFullTurnPoint) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val len = min(size.width * 0.34f, size.height * 0.40f)
        val a1 = v.degrees.coerceIn(30, 300)
        val r1 = Math.toRadians(a1.toDouble())
        drawLine(PondDeep, Offset(cx, cy), Offset(cx + len, cy), 3.6.dp.toPx(), StrokeCap.Round)
        drawLine(SkyCerulean, Offset(cx, cy), Offset(cx + (len * cos(r1)).toFloat(), cy - (len * sin(r1)).toFloat()), 3.6.dp.toPx(), StrokeCap.Round)
        val arcR = len * 0.42f
        drawArc(FrogGold.copy(alpha = 0.28f), -a1.toFloat(), a1.toFloat(), true, Offset(cx - arcR, cy - arcR), Size(arcR * 2, arcR * 2))
        drawArc(GentleCoral.copy(alpha = 0.20f), -a1.toFloat(), -(360 - a1).toFloat(), true, Offset(cx - arcR, cy - arcR), Size(arcR * 2, arcR * 2))
        drawArc(SunnyAmber, -a1.toFloat(), a1.toFloat(), false, Offset(cx - arcR, cy - arcR), Size(arcR * 2, arcR * 2), style = Stroke(3.dp.toPx()))
        val knownMid = Math.toRadians(a1 / 2.0)
        with(RulerAndMeasureVisualRenderers) {
            drawDimensionPill("${a1}°", cx + (arcR * 1.55f * cos(knownMid)).toFloat(), cy - (arcR * 1.55f * sin(knownMid)).toFloat(), 14.sp.toPx(), borderColor = SunnyAmber)
        }
        val unkMid = Math.toRadians(a1 + (360 - a1) / 2.0)
        val ux = cx + (arcR * 1.50f * cos(unkMid)).toFloat()
        val uy = cy - (arcR * 1.50f * sin(unkMid)).toFloat()
        drawCircle(GentleCoral, 14.dp.toPx(), Offset(ux, uy))
        drawCenteredText("?", ux, uy, 16.sp.toPx(), android.graphics.Color.WHITE)
        drawCircle(FrogGold, 5.5.dp.toPx(), Offset(cx, cy))
        return
    }

    val origin = Offset(size.width * 0.48f, if (v.isReflex) size.height * 0.52f else size.height * 0.78f)
    val rayLen = min(size.width * 0.36f, size.height * (if (v.isReflex) 0.38f else 0.64f))
    val rad = Math.toRadians(v.degrees.toDouble())
    val endX = origin.x + (rayLen * cos(rad)).toFloat()
    val endY = origin.y - (rayLen * sin(rad)).toFloat()
    val rayStroke = 3.8.dp.toPx()

    // Soft golden angle fan wedge fill
    if (v.degrees != 90 || v.showStraightLineCompanion || v.isReflex) {
        val arcR = rayLen * 0.48f
        if (v.isReflex) {
            drawArc(
                color = BerryPlum.copy(alpha = 0.24f),
                startAngle = 0f,
                sweepAngle = (360 - v.degrees).toFloat(),
                useCenter = true,
                topLeft = Offset(origin.x - arcR, origin.y - arcR),
                size = Size(arcR * 2, arcR * 2)
            )
            drawArc(
                color = BerryPlum,
                startAngle = 0f,
                sweepAngle = (360 - v.degrees).toFloat(),
                useCenter = false,
                topLeft = Offset(origin.x - arcR, origin.y - arcR),
                size = Size(arcR * 2, arcR * 2),
                style = Stroke(3.4.dp.toPx(), cap = StrokeCap.Round)
            )
        } else {
            drawArc(
                color = FrogGold.copy(alpha = 0.24f),
                startAngle = -v.degrees.toFloat(),
                sweepAngle = v.degrees.toFloat(),
                useCenter = true,
                topLeft = Offset(origin.x - arcR, origin.y - arcR),
                size = Size(arcR * 2, arcR * 2)
            )
        }
        if (v.showStraightLineCompanion) {
            drawArc(
                color = GentleCoral.copy(alpha = 0.16f),
                startAngle = -180f,
                sweepAngle = (180 - v.degrees).toFloat(),
                useCenter = true,
                topLeft = Offset(origin.x - arcR, origin.y - arcR),
                size = Size(arcR * 2, arcR * 2)
            )
        }
    }

    // Pond-reed base ray (to right)
    drawLine(PondDeep, origin, Offset(origin.x + rayLen, origin.y), strokeWidth = rayStroke, cap = StrokeCap.Round)
    drawCircle(SproutEmerald, 4.dp.toPx(), Offset(origin.x + rayLen, origin.y))
    if (v.showStraightLineCompanion) {
        drawLine(PondDeep, origin, Offset(origin.x - rayLen, origin.y), strokeWidth = rayStroke, cap = StrokeCap.Round)
        drawCircle(SproutEmerald, 4.dp.toPx(), Offset(origin.x - rayLen, origin.y))
    }
    // Second lagoon-blue ray
    drawLine(SkyCerulean, origin, Offset(endX, endY), strokeWidth = rayStroke, cap = StrokeCap.Round)
    drawCircle(SkyCerulean, 4.5.dp.toPx(), Offset(endX, endY))

    if (v.degrees == 90 && !v.showStraightLineCompanion && !v.isReflex) {
        val box = 19.dp.toPx()
        drawRect(FrogGold.copy(alpha = 0.36f), Offset(origin.x, origin.y - box), Size(box, box))
        drawRect(SunnyAmber, Offset(origin.x, origin.y - box), Size(box, box), style = Stroke(2.4.dp.toPx()))
    } else if (!v.isReflex) {
        val arcR = rayLen * 0.45f
        drawArc(
            color = SunnyAmber,
            startAngle = -v.degrees.toFloat(),
            sweepAngle = v.degrees.toFloat(),
            useCenter = false,
            topLeft = Offset(origin.x - arcR, origin.y - arcR),
            size = Size(arcR * 2, arcR * 2),
            style = Stroke(3.2.dp.toPx(), cap = StrokeCap.Round)
        )
        if (v.showStraightLineCompanion) {
            val midKnown = Math.toRadians(v.degrees / 2.0)
            with(RulerAndMeasureVisualRenderers) {
                drawDimensionPill(
                    text = "${v.degrees}°",
                    cx = origin.x + (arcR * 1.48f * cos(midKnown)).toFloat(),
                    cy = origin.y - (arcR * 1.48f * sin(midKnown)).toFloat(),
                    textSizePx = 15.5.sp.toPx(),
                    borderColor = SunnyAmber
                )
            }
            val midUnknown = Math.toRadians(v.degrees + (180 - v.degrees) / 2.0)
            val ux = origin.x + (arcR * 1.48f * cos(midUnknown)).toFloat()
            val uy = origin.y - (arcR * 1.48f * sin(midUnknown)).toFloat()
            val pulseR = 17.dp.toPx() + sin(pondPhase * 2f) * 1.5.dp.toPx()
            drawCircle(GentleCoral.copy(alpha = 0.24f), radius = pulseR + 4.dp.toPx(), center = Offset(ux, uy))
            drawCircle(GentleCoral, radius = 16.5.dp.toPx(), center = Offset(ux, uy))
            drawCircle(Color.White, radius = 16.5.dp.toPx(), center = Offset(ux, uy), style = Stroke(2.dp.toPx()))
            drawCenteredText("?", ux, uy, 19.sp.toPx(), android.graphics.Color.WHITE)
        }
    }

    // Golden lotus pivot bead at angle vertex
    drawCircle(FrogGold, radius = 6.dp.toPx(), center = origin)
    drawCircle(PondDeep, radius = 6.dp.toPx(), center = origin, style = Stroke(1.8.dp.toPx()))
}

private fun DrawScope.drawArrayGrid(v: QuestionVisual.ArrayGrid, pondPhase: Float) {
    with(RulerAndMeasureVisualRenderers) {
        drawPondDiagramAmbiance(pondPhase, tint = SkyCerulean, intensity = 0.9f)
    }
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

/**
 * Amphibian-themed Fraction Diagrams:
 * - PIE: Sliced floating Pond Lily-Pad Pie with expanding ripple ring, radial leaf veins on shaded wedges, and lotus center!
 * - BAR: Glossy bamboo/water-lily iris fraction bar with dewdrop highlight and crisp dividers!
 */
private fun DrawScope.drawFractionDiagram(v: QuestionVisual.FractionDiagram, ink: Color, pondPhase: Float) {
    with(RulerAndMeasureVisualRenderers) {
        drawPondDiagramAmbiance(pondPhase, tint = SproutEmerald, intensity = 0.85f)
    }
    val lineInk = InkCharcoal
    val strokeW = 2.2.dp.toPx()
    if (v.style == FractionVisualStyle.PIE) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = min(size.width, size.height) * 0.42f

        // Expanding soft pond water ripple halo
        val rippleT = (((pondPhase / (2.0 * PI).toFloat()) % 1f) + 1f) % 1f
        drawCircle(
            color = SkyCerulean.copy(alpha = (1f - rippleT) * 0.28f),
            radius = r * (1.04f + rippleT * 0.16f),
            center = Offset(cx, cy),
            style = Stroke(1.5.dp.toPx())
        )
        // Soft water shadow under lily pie
        drawCircle(
            color = PondDeep.copy(alpha = 0.14f),
            radius = r,
            center = Offset(cx + 2.dp.toPx(), cy + 3.dp.toPx())
        )

        val sweep = 360f / v.denominator
        val shadedBrush = Brush.radialGradient(
            colors = listOf(Color(0xFF86EFAC), PondLilyBright, SproutEmerald),
            center = Offset(cx - r * 0.16f, cy - r * 0.16f),
            radius = r * 1.15f
        )
        for (i in 0 until v.denominator) {
            val start = -90f + i * sweep
            val isShaded = i < v.numerator
            if (isShaded) {
                drawArc(shadedBrush, start, sweep, true, Offset(cx - r, cy - r), Size(r * 2, r * 2))
                // Delicate leaf vein down the centre of each shaded lily slice
                val midRad = Math.toRadians((start + sweep / 2f).toDouble())
                drawLine(
                    color = Color(0xFFDCFCE7).copy(alpha = 0.62f),
                    start = Offset(cx, cy),
                    end = Offset(cx + (cos(midRad) * r * 0.78f).toFloat(), cy + (sin(midRad) * r * 0.78f).toFloat()),
                    strokeWidth = 1.6.dp.toPx(),
                    cap = StrokeCap.Round
                )
            } else {
                drawArc(Color(0xFFFAFFFC), start, sweep, true, Offset(cx - r, cy - r), Size(r * 2, r * 2))
            }
            drawArc(lineInk.copy(alpha = 0.65f), start, sweep, true, Offset(cx - r, cy - r), Size(r * 2, r * 2), style = Stroke(strokeW))
        }
        // Tiny golden lotus dot right at the center of the lily pie
        drawCircle(FrogGold, radius = 4.5.dp.toPx(), center = Offset(cx, cy))
        drawCircle(PondDeep.copy(alpha = 0.55f), radius = 4.5.dp.toPx(), center = Offset(cx, cy), style = Stroke(1.2.dp.toPx()))
    } else {
        val barW = size.width * 0.88f
        val barH = size.height * 0.48f
        val left = (size.width - barW) / 2f
        val top = (size.height - barH) / 2f
        val segW = barW / v.denominator

        // Soft cast shadow
        drawRoundRect(
            color = PondDeep.copy(alpha = 0.14f),
            topLeft = Offset(left + 2.dp.toPx(), top + 3.5.dp.toPx()),
            size = Size(barW, barH),
            cornerRadius = CornerRadius(10.dp.toPx())
        )
        for (i in 0 until v.denominator) {
            val sx = left + i * segW
            val isShaded = i < v.numerator
            if (isShaded) {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF8B78F6), BerryPlum, Color(0xFF4C35C7)),
                        startY = top,
                        endY = top + barH
                    ),
                    topLeft = Offset(sx, top),
                    size = Size(segW, barH)
                )
                // Glossy top dewdrop sheen
                drawRect(
                    color = Color.White.copy(alpha = 0.24f),
                    topLeft = Offset(sx + 2.dp.toPx(), top + 2.dp.toPx()),
                    size = Size((segW - 4.dp.toPx()).coerceAtLeast(2f), barH * 0.28f)
                )
            } else {
                drawRect(Color(0xFFFCFFFD), Offset(sx, top), Size(segW, barH))
            }
            drawRect(lineInk.copy(alpha = 0.65f), Offset(sx, top), Size(segW, barH), style = Stroke(strokeW))
        }
    }
}

private fun DrawScope.drawBarChart(v: QuestionVisual.BarChartDiagram, ink: Color, pondPhase: Float) {
    with(RulerAndMeasureVisualRenderers) {
        drawPondDiagramAmbiance(pondPhase, tint = SproutEmerald, intensity = 0.65f)
    }
    val leftPad = 32.dp.toPx()
    val bottomPad = 24.dp.toPx()
    val topPad = 22.dp.toPx()
    val chartW = size.width - leftPad - 10.dp.toPx()
    val chartH = size.height - topPad - bottomPad

    drawCenteredText(v.title, size.width / 2f, 9.dp.toPx(), 16.sp.toPx(), ink.toArgbCompat())

    // Subtle crisp chart plot backdrop
    drawRoundRect(
        color = Color.White.copy(alpha = 0.55f),
        topLeft = Offset(leftPad, topPad),
        size = Size(chartW, chartH),
        cornerRadius = CornerRadius(6.dp.toPx())
    )

    var tick = 0
    val axisLabelPx = 14.5.sp.toPx()
    while (tick <= v.maxScale) {
        val ratio = tick.toFloat() / v.maxScale.toFloat()
        val y = topPad + chartH * (1f - ratio)
        drawLine(
            color = if (tick == 0) ink.copy(alpha = 0.45f) else ink.copy(alpha = 0.16f),
            start = Offset(leftPad, y),
            end = Offset(leftPad + chartW, y),
            strokeWidth = if (tick == 0) 1.6.dp.toPx() else 1.dp.toPx()
        )
        drawCenteredText(tick.toString(), leftPad - 15.dp.toPx(), y, axisLabelPx, ink.toArgbCompat(), bold = true)
        tick += v.stepScale
    }
    drawLine(ink.copy(alpha = 0.45f), Offset(leftPad, topPad), Offset(leftPad, topPad + chartH), 1.6.dp.toPx())

    val barPalettes = listOf(
        PondLilyBright to SproutEmerald,
        Color(0xFF38BDF8) to SkyCerulean,
        FrogGold to SunnyAmber,
        Color(0xFF9B8AFB) to BerryPlum
    )
    val slotW = chartW / v.values.size.coerceAtLeast(1)
    val barW = slotW * 0.56f

    v.values.forEachIndexed { i, value ->
        val h = chartH * (value.toFloat() / v.maxScale.toFloat()).coerceIn(0f, 1f)
        val x = leftPad + i * slotW + (slotW - barW) / 2f
        val y = topPad + chartH - h
        val (topCol, botCol) = barPalettes[i % barPalettes.size]
        if (h > 1f) {
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(topCol, botCol), startY = y, endY = topPad + chartH),
                topLeft = Offset(x, y),
                size = Size(barW, h),
                cornerRadius = CornerRadius(7.dp.toPx())
            )
            // Glossy vertical pond-reed sheen on left side of each bar
            drawRoundRect(
                color = Color.White.copy(alpha = 0.28f),
                topLeft = Offset(x + 3.dp.toPx(), y + 3.dp.toPx()),
                size = Size((barW * 0.24f).coerceAtLeast(3.dp.toPx()), (h - 6.dp.toPx()).coerceAtLeast(1f)),
                cornerRadius = CornerRadius(4.dp.toPx())
            )
            drawRoundRect(
                color = botCol.copy(alpha = 0.85f),
                topLeft = Offset(x, y),
                size = Size(barW, h),
                cornerRadius = CornerRadius(7.dp.toPx()),
                style = Stroke(1.3.dp.toPx())
            )
        }
        drawCenteredText(v.labels.getOrElse(i) { "" }, x + barW / 2f, topPad + chartH + 15.dp.toPx(), 15.sp.toPx(), ink.toArgbCompat())
    }
}

private fun DrawScope.drawHundredSquare(v: QuestionVisual.HundredSquare, ink: Color, pondPhase: Float) {
    with(RulerAndMeasureVisualRenderers) {
        drawPondDiagramAmbiance(pondPhase, tint = SkyCerulean, intensity = 0.7f)
    }
    val gridSize = min(size.width, size.height) * 0.90f
    val left = (size.width - gridSize) / 2f
    val top = (size.height - gridSize) / 2f
    val cell = gridSize / 10f

    // Soft cast shadow under pond tile board
    drawRoundRect(
        color = PondDeep.copy(alpha = 0.14f),
        topLeft = Offset(left + 2.dp.toPx(), top + 3.dp.toPx()),
        size = Size(gridSize, gridSize),
        cornerRadius = CornerRadius(4.dp.toPx())
    )

    val gridInk = InkCharcoal
    for (r in 0 until 10) {
        for (c in 0 until 10) {
            val idx = c * 10 + r
            val x = left + c * cell
            val y = top + r * cell
            if (idx < v.shadedCells) {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF38BDF8), SkyCerulean),
                        start = Offset(x, y),
                        end = Offset(x + cell, y + cell)
                    ),
                    topLeft = Offset(x, y),
                    size = Size(cell, cell)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.32f),
                    radius = cell * 0.16f,
                    center = Offset(x + cell * 0.30f, y + cell * 0.30f)
                )
            } else {
                drawRect(Color(0xFFFAFFFD), Offset(x, y), Size(cell, cell))
            }
            drawRect(gridInk.copy(alpha = 0.24f), Offset(x, y), Size(cell, cell), style = Stroke(0.9.dp.toPx()))
        }
    }
    // Crisp halfway 5×5 guide lines to help kids subitise 50% / 5 columns easily
    drawLine(PondDeep.copy(alpha = 0.45f), Offset(left + gridSize / 2f, top), Offset(left + gridSize / 2f, top + gridSize), 1.6.dp.toPx())
    drawLine(PondDeep.copy(alpha = 0.45f), Offset(left, top + gridSize / 2f), Offset(left + gridSize, top + gridSize / 2f), 1.6.dp.toPx())
    drawRect(PondDeep.copy(alpha = 0.72f), Offset(left, top), Size(gridSize, gridSize), style = Stroke(2.2.dp.toPx()))
}

private fun Color.toArgbCompat(): Int {
    val a = (alpha * 255).toInt() and 0xFF
    val r = (red * 255).toInt() and 0xFF
    val g = (green * 255).toInt() and 0xFF
    val b = (blue * 255).toInt() and 0xFF
    return (a shl 24) or (r shl 16) or (g shl 8) or b
}
