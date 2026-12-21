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
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.QuestionVisual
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
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Shared amphibian visual helpers and bespoke illustrated renderers for
 * Ruler Measurement (caterpillar, pencil, crayon, ribbon, paintbrush, leaf, twig, feather),
 * Pond Measuring Jugs (BeakerDiagram), Frog-Pond Clocks (AnalogueClock), and metallic UK Coins.
 */
object RulerAndMeasureVisualRenderers {

    internal fun Color.toArgbInt(): Int {
        val a = (alpha * 255).toInt() and 0xFF
        val r = (red * 255).toInt() and 0xFF
        val g = (green * 255).toInt() and 0xFF
        val b = (blue * 255).toInt() and 0xFF
        return (a shl 24) or (r shl 16) or (g shl 8) or b
    }

    internal fun DrawScope.drawTextCentered(
        text: String,
        x: Float,
        y: Float,
        textSizePx: Float,
        colorInt: Int = InkCharcoal.toArgbInt(),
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

    /**
     * Soft ambient pond water caustics and subtle corner ripples painted beneath level diagrams
     * so every puzzle lives inside the sunlit lily-pond sanctuary without hurting contrast.
     */
    internal fun DrawScope.drawPondDiagramAmbiance(
        pondPhase: Float,
        tint: Color = SkyCerulean,
        intensity: Float = 1f
    ) {
        val w = size.width
        val h = size.height
        val drift = sin(pondPhase) * 6.dp.toPx()

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    tint.copy(alpha = 0.08f * intensity),
                    Color.Transparent
                ),
                center = Offset(w * 0.14f + drift, h * 0.18f),
                radius = min(w, h) * 0.65f
            ),
            radius = min(w, h) * 0.65f,
            center = Offset(w * 0.14f + drift, h * 0.18f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    SproutEmerald.copy(alpha = 0.07f * intensity),
                    Color.Transparent
                ),
                center = Offset(w * 0.88f - drift, h * 0.86f),
                radius = min(w, h) * 0.58f
            ),
            radius = min(w, h) * 0.58f,
            center = Offset(w * 0.88f - drift, h * 0.86f)
        )

        // Subtle animated corner water ripple arc
        val rippleT = (((pondPhase / (2.0 * PI).toFloat()) % 1f) + 1f) % 1f
        val rAlpha = (1f - rippleT) * 0.15f * intensity
        if (rAlpha > 0.01f) {
            drawCircle(
                color = tint.copy(alpha = rAlpha),
                radius = 12.dp.toPx() + rippleT * 20.dp.toPx(),
                center = Offset(w * 0.92f, h * 0.14f),
                style = Stroke(width = 1.2.dp.toPx())
            )
        }
    }

    /**
     * Crisp floating pill badge for geometric dimensions (e.g. "6 cm", "8 cm") so labels pop cleanly.
     */
    internal fun DrawScope.drawDimensionPill(
        text: String,
        cx: Float,
        cy: Float,
        textSizePx: Float,
        bgColor: Color = Color.White,
        borderColor: Color = SproutEmerald.copy(alpha = 0.65f),
        textColor: Color = InkCharcoal
    ) {
        val paint = android.graphics.Paint().apply {
            textSize = textSizePx
            isAntiAlias = true
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }
        val textW = paint.measureText(text)
        val padH = 8.dp.toPx()
        val padV = 4.dp.toPx()
        val pillW = (textW + padH * 2f).coerceAtLeast(28.dp.toPx())
        val pillH = textSizePx + padV * 2f
        val clampedCx = cx.coerceIn(pillW / 2f + 2.dp.toPx(), size.width - pillW / 2f - 2.dp.toPx())
        val clampedCy = cy.coerceIn(pillH / 2f + 2.dp.toPx(), size.height - pillH / 2f - 2.dp.toPx())

        drawRoundRect(
            color = bgColor,
            topLeft = Offset(clampedCx - pillW / 2f, clampedCy - pillH / 2f),
            size = Size(pillW, pillH),
            cornerRadius = CornerRadius(pillH / 2f)
        )
        drawRoundRect(
            color = borderColor,
            topLeft = Offset(clampedCx - pillW / 2f, clampedCy - pillH / 2f),
            size = Size(pillW, pillH),
            cornerRadius = CornerRadius(pillH / 2f),
            style = Stroke(width = 1.5.dp.toPx())
        )
        drawTextCentered(text, clampedCx, clampedCy, textSizePx, textColor.toArgbInt(), bold = true)
    }

    /**
     * Adorable compact amphibian frog sprite drawn cleanly at any small scale
     * for NumberLine hop arcs, SequenceTiles, Compass headings, and pond accents.
     */
    internal fun DrawScope.drawMiniHoppingFrog(
        center: Offset,
        radius: Float,
        facingRight: Boolean = true,
        tiltDeg: Float = 0f,
        bodyColor: Color = PondLilyBright,
        darkColor: Color = PondDeep
    ) {
        val dir = if (facingRight) 1f else -1f
        rotate(degrees = tiltDeg, pivot = center) {
            // Soft cast shadow
            drawOval(
                color = darkColor.copy(alpha = 0.18f),
                topLeft = Offset(center.x - radius * 0.95f, center.y + radius * 0.50f),
                size = Size(radius * 1.90f, radius * 0.52f)
            )
            // Folded springy hind leg
            drawOval(
                color = SproutEmerald,
                topLeft = Offset(
                    center.x + (if (facingRight) -radius * 1.02f else radius * 0.14f),
                    center.y + radius * 0.04f
                ),
                size = Size(radius * 0.88f, radius * 0.62f)
            )
            // Front little foot
            drawCircle(
                color = SproutEmerald,
                radius = radius * 0.24f,
                center = Offset(center.x + dir * radius * 0.56f, center.y + radius * 0.56f)
            )
            // Plump gradient frog body
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFA7F3D0), bodyColor, SproutEmerald),
                    center = Offset(center.x + dir * radius * 0.12f, center.y - radius * 0.16f),
                    radius = radius * 1.25f
                ),
                topLeft = Offset(center.x - radius * 0.90f, center.y - radius * 0.64f),
                size = Size(radius * 1.80f, radius * 1.28f)
            )
            // Cream frog belly
            drawOval(
                color = Color(0xFFECFDF5).copy(alpha = 0.88f),
                topLeft = Offset(center.x - radius * 0.48f, center.y + radius * 0.04f),
                size = Size(radius * 0.96f, radius * 0.50f)
            )
            // Twin perched frog eyes
            val eye1 = Offset(center.x + dir * radius * 0.22f, center.y - radius * 0.62f)
            val eye2 = Offset(center.x + dir * radius * 0.62f, center.y - radius * 0.56f)
            listOf(eye1, eye2).forEach { e ->
                drawCircle(bodyColor, radius * 0.34f, e)
                drawCircle(Color.White, radius * 0.24f, e)
                drawCircle(InkCharcoal, radius * 0.13f, Offset(e.x + dir * radius * 0.05f, e.y))
                drawCircle(Color.White, radius * 0.055f, Offset(e.x - radius * 0.04f, e.y - radius * 0.06f))
            }
            // Rosy cheek + happy frog smile
            drawCircle(
                color = LotusPink.copy(alpha = 0.60f),
                radius = radius * 0.15f,
                center = Offset(center.x + dir * radius * 0.50f, center.y - radius * 0.08f)
            )
            val smilePath = Path().apply {
                moveTo(center.x + dir * radius * 0.22f, center.y - radius * 0.02f)
                quadraticTo(
                    center.x + dir * radius * 0.54f,
                    center.y + radius * 0.18f,
                    center.x + dir * radius * 0.82f,
                    center.y - radius * 0.04f
                )
            }
            drawPath(smilePath, darkColor.copy(alpha = 0.78f), style = Stroke(radius * 0.11f, cap = StrokeCap.Round))
        }
    }

    // ==================== 1. ILLUSTRATED AMPHIBIAN POND RULER ====================

    fun DrawScope.drawRulerDiagram(
        v: QuestionVisual.RulerDiagram,
        ink: Color,
        pondPhase: Float
    ) {
        drawPondDiagramAmbiance(pondPhase, tint = SproutEmerald, intensity = 0.85f)

        val padX = size.width * 0.055f
        val rulerW = size.width - padX * 2f
        val rulerTop = size.height * 0.52f
        val rulerH = size.height * 0.43f
        val pxPerCm = rulerW / v.maxCm.toFloat()

        val objStart = padX + v.startCm * pxPerCm
        val objEnd = padX + v.endCm * pxPerCm
        val objTop = size.height * 0.06f
        val objH = size.height * 0.34f
        val objCy = objTop + objH * 0.52f

        // Crisp dashed alignment guides dropping accurately from object ends to ruler ticks
        val guideDash = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx()), 0f)
        drawLine(
            color = GentleCoral.copy(alpha = 0.88f),
            start = Offset(objStart, objCy + objH * 0.22f),
            end = Offset(objStart, rulerTop + 2.dp.toPx()),
            strokeWidth = 2.dp.toPx(),
            pathEffect = guideDash,
            cap = StrokeCap.Round
        )
        drawLine(
            color = GentleCoral.copy(alpha = 0.88f),
            start = Offset(objEnd, objCy + objH * 0.22f),
            end = Offset(objEnd, rulerTop + 2.dp.toPx()),
            strokeWidth = 2.dp.toPx(),
            pathEffect = guideDash,
            cap = StrokeCap.Round
        )

        // Draw bespoke, unmistakable artwork matching v.objectLabel, strictly bounded to [objStart, objEnd]!
        drawRulerObjectArtwork(
            label = v.objectLabel,
            startX = objStart,
            endX = objEnd,
            topY = objTop,
            height = objH,
            pondPhase = pondPhase
        )

        // Handcrafted honey-bamboo pond ruler body with soft drop shadow
        val bodyLeft = padX - 6.dp.toPx()
        val bodyW = rulerW + 12.dp.toPx()
        val corner = 8.dp.toPx()
        drawRoundRect(
            color = Color(0xFF92400E).copy(alpha = 0.16f),
            topLeft = Offset(bodyLeft, rulerTop + 3.dp.toPx()),
            size = Size(bodyW, rulerH),
            cornerRadius = CornerRadius(corner)
        )
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFFF4C4), Color(0xFFFDE08E), Color(0xFFF3C35A)),
                startY = rulerTop,
                endY = rulerTop + rulerH
            ),
            topLeft = Offset(bodyLeft, rulerTop),
            size = Size(bodyW, rulerH),
            cornerRadius = CornerRadius(corner)
        )
        // Glossy top bamboo sheen
        drawRoundRect(
            color = Color.White.copy(alpha = 0.35f),
            topLeft = Offset(bodyLeft + 3.dp.toPx(), rulerTop + 2.dp.toPx()),
            size = Size(bodyW - 6.dp.toPx(), rulerH * 0.18f),
            cornerRadius = CornerRadius(4.dp.toPx())
        )
        // Subtle bamboo segment rings across the ruler
        for (node in 1..2) {
            val nx = bodyLeft + bodyW * (node / 3f)
            drawLine(
                color = Color(0xFFD97706).copy(alpha = 0.16f),
                start = Offset(nx, rulerTop + 3.dp.toPx()),
                end = Offset(nx, rulerTop + rulerH - 3.dp.toPx()),
                strokeWidth = 2.dp.toPx()
            )
        }
        drawRoundRect(
            color = Color(0xFFC27803),
            topLeft = Offset(bodyLeft, rulerTop),
            size = Size(bodyW, rulerH),
            cornerRadius = CornerRadius(corner),
            style = Stroke(2.dp.toPx())
        )

        // Precision centimetre, half-centimetre & subtle millimetre tick marks
        val rulerInk = InkCharcoal
        val labelPx = if (v.maxCm > 12) 13.5.sp.toPx() else 15.5.sp.toPx()
        val showMmTicks = pxPerCm >= 18.dp.toPx()
        for (cm in 0..v.maxCm) {
            val x = padX + cm * pxPerCm
            drawLine(
                color = rulerInk,
                start = Offset(x, rulerTop),
                end = Offset(x, rulerTop + rulerH * 0.42f),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
            if (v.maxCm <= 14 || cm % 2 == 0) {
                drawTextCentered(
                    text = cm.toString(),
                    x = x,
                    y = rulerTop + rulerH * 0.74f,
                    textSizePx = labelPx,
                    colorInt = rulerInk.toArgbInt()
                )
            }
            if (cm < v.maxCm) {
                val halfX = x + pxPerCm * 0.5f
                drawLine(
                    color = rulerInk.copy(alpha = 0.75f),
                    start = Offset(halfX, rulerTop),
                    end = Offset(halfX, rulerTop + rulerH * 0.30f),
                    strokeWidth = 1.6.dp.toPx(),
                    cap = StrokeCap.Round
                )
                if (showMmTicks) {
                    for (mm in 1..9) {
                        if (mm == 5) continue
                        val mx = x + pxPerCm * (mm / 10f)
                        drawLine(
                            color = rulerInk.copy(alpha = 0.32f),
                            start = Offset(mx, rulerTop),
                            end = Offset(mx, rulerTop + rulerH * 0.16f),
                            strokeWidth = 0.9.dp.toPx()
                        )
                    }
                }
            }
        }

        // Tiny glowing coral alignment pin beads right on the ruler top edge
        listOf(objStart, objEnd).forEach { gx ->
            drawCircle(Color.White, radius = 4.2.dp.toPx(), center = Offset(gx, rulerTop))
            drawCircle(GentleCoral, radius = 2.8.dp.toPx(), center = Offset(gx, rulerTop))
        }
        // Subtle "cm" unit badge at the right corner of the ruler
        drawTextCentered(
            text = "cm",
            x = bodyLeft + bodyW - 14.dp.toPx(),
            y = rulerTop + rulerH - 9.dp.toPx(),
            textSizePx = 11.5.sp.toPx(),
            colorInt = Color(0xFF92400E).toArgbInt()
        )
    }

    private fun DrawScope.drawRulerObjectArtwork(
        label: String,
        startX: Float,
        endX: Float,
        topY: Float,
        height: Float,
        pondPhase: Float
    ) {
        val objW = (endX - startX).coerceAtLeast(18.dp.toPx())
        val cy = topY + height * 0.54f
        val key = label.lowercase().trim()

        when {
            "caterpillar" in key || "worm" in key || "grub" in key -> {
                drawCaterpillarObject(startX, endX, cy, height, pondPhase)
            }
            "pencil" in key -> {
                drawPencilObject(startX, endX, cy, height, pondPhase)
            }
            "crayon" in key -> {
                drawCrayonObject(startX, endX, cy, height, pondPhase)
            }
            "ribbon" in key -> {
                drawRibbonObject(startX, endX, cy, height, pondPhase)
            }
            "paintbrush" in key || "brush" in key -> {
                drawPaintbrushObject(startX, endX, cy, height, pondPhase)
            }
            "leaf" in key -> {
                drawPondLeafObject(startX, endX, cy, height, pondPhase)
            }
            "twig" in key || "stick" in key || "reed" in key -> {
                drawMossyTwigObject(startX, endX, cy, height, pondPhase)
            }
            "feather" in key -> {
                drawKingfisherFeatherObject(startX, endX, cy, height, pondPhase)
            }
            else -> {
                // Default cute amphibian caterpillar fallback so no measurement item is ever a plain box!
                drawCaterpillarObject(startX, endX, cy, height, pondPhase)
            }
        }
    }

    private fun DrawScope.drawCaterpillarObject(
        startX: Float,
        endX: Float,
        cy: Float,
        height: Float,
        pondPhase: Float
    ) {
        val totalW = (endX - startX).coerceAtLeast(24.dp.toPx())
        val baseR = (height * 0.34f).coerceAtMost(totalW * 0.28f).coerceAtLeast(7.dp.toPx())
        val headR = (baseR * 1.12f).coerceAtMost(height * 0.40f)
        val tailR = baseR * 0.88f

        // Compute segment centers from tail (leftmost edge = startX) to head (rightmost edge = endX)
        val firstCx = startX + tailR
        val headCx = (endX - headR).coerceAtLeast(firstCx + baseR * 0.8f)
        val span = (headCx - firstCx).coerceAtLeast(1f)
        val bodyCount = max(3, (span / (baseR * 1.18f)).roundToInt() + 1).coerceAtMost(12)

        // Soft cast shadow under the caterpillar
        drawOval(
            color = PondDeep.copy(alpha = 0.14f),
            topLeft = Offset(startX + 2.dp.toPx(), cy + baseR * 0.72f),
            size = Size((totalW - 4.dp.toPx()).coerceAtLeast(10f), baseR * 0.56f)
        )

        // Draw body segments from tail toward head so each front segment overlaps nicely
        for (i in 0 until bodyCount - 1) {
            val t = if (bodyCount <= 2) 0f else i.toFloat() / (bodyCount - 1).toFloat()
            val sx = firstCx + span * t
            val segR = if (i == 0) tailR else baseR * (0.94f + 0.08f * sin(t * PI).toFloat())
            // Gentle living caterpillar inching wave (locked strictly inside horizontal bounds)
            val waveY = sin(pondPhase * 2f - i * 0.85f) * segR * 0.18f
            val sy = cy + waveY

            // Cute little stubby darker-green prolegs underneath
            val legSwing = sin(pondPhase * 2f - i * 1.1f) * segR * 0.14f
            drawLine(
                color = PondDeep,
                start = Offset(sx - segR * 0.22f, sy + segR * 0.68f),
                end = Offset(sx - segR * 0.28f + legSwing, sy + segR * 1.18f),
                strokeWidth = (segR * 0.22f).coerceAtLeast(2.dp.toPx()),
                cap = StrokeCap.Round
            )
            drawLine(
                color = PondDeep,
                start = Offset(sx + segR * 0.22f, sy + segR * 0.68f),
                end = Offset(sx + segR * 0.28f - legSwing, sy + segR * 1.18f),
                strokeWidth = (segR * 0.22f).coerceAtLeast(2.dp.toPx()),
                cap = StrokeCap.Round
            )

            // Plump alternating emerald & sunny-lime segments
            val lightTone = if (i % 2 == 0) Color(0xFFA7F3D0) else Color(0xFFD9F99D)
            val midTone = if (i % 2 == 0) PondLilyBright else Color(0xFF84CC16)
            val deepTone = if (i % 2 == 0) SproutEmerald else Color(0xFF4D7C0F)

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(lightTone, midTone, deepTone),
                    center = Offset(sx - segR * 0.25f, sy - segR * 0.28f),
                    radius = segR * 1.25f
                ),
                radius = segR,
                center = Offset(sx, sy)
            )
            drawCircle(
                color = PondDeep.copy(alpha = 0.40f),
                radius = segR,
                center = Offset(sx, sy),
                style = Stroke(1.3.dp.toPx())
            )
            // Cute golden dorsal spot + glossy dewdrop highlight
            drawCircle(
                color = FrogGold.copy(alpha = 0.85f),
                radius = segR * 0.22f,
                center = Offset(sx, sy - segR * 0.36f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.55f),
                radius = segR * 0.18f,
                center = Offset(sx - segR * 0.32f, sy - segR * 0.36f)
            )
        }

        // Expressive caterpillar head right at endX (rightmost cheek touches endX exactly!)
        val headBob = sin(pondPhase * 2f - bodyCount * 0.85f) * headR * 0.12f
        val hy = cy - headR * 0.08f + headBob

        // Bobbing curved antennae with golden tips (kept tucked inside [startX, endX]!)
        val antSway = sin(pondPhase * 2f) * headR * 0.18f
        val ant1Tip = Offset(headCx - headR * 0.18f + antSway, hy - headR * 1.48f)
        val ant2Tip = Offset(headCx + headR * 0.32f - antSway * 0.6f, hy - headR * 1.44f)
        val ant1Path = Path().apply {
            moveTo(headCx - headR * 0.08f, hy - headR * 0.78f)
            quadraticTo(headCx - headR * 0.36f, hy - headR * 1.18f, ant1Tip.x, ant1Tip.y)
        }
        val ant2Path = Path().apply {
            moveTo(headCx + headR * 0.22f, hy - headR * 0.78f)
            quadraticTo(headCx + headR * 0.42f, hy - headR * 1.16f, ant2Tip.x, ant2Tip.y)
        }
        drawPath(ant1Path, PondDeep, style = Stroke(1.8.dp.toPx(), cap = StrokeCap.Round))
        drawPath(ant2Path, PondDeep, style = Stroke(1.8.dp.toPx(), cap = StrokeCap.Round))
        drawCircle(FrogGold, headR * 0.18f, ant1Tip)
        drawCircle(FrogGold, headR * 0.18f, ant2Tip)

        // Head circle
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFBBF7D0), Color(0xFF4ADE80), SproutEmerald),
                center = Offset(headCx - headR * 0.24f, hy - headR * 0.26f),
                radius = headR * 1.25f
            ),
            radius = headR,
            center = Offset(headCx, hy)
        )
        drawCircle(
            color = PondDeep.copy(alpha = 0.55f),
            radius = headR,
            center = Offset(headCx, hy),
            style = Stroke(1.5.dp.toPx())
        )
        // Big sparkling eyes
        val eyeL = Offset(headCx - headR * 0.10f, hy - headR * 0.20f)
        val eyeR = Offset(headCx + headR * 0.36f, hy - headR * 0.20f)
        listOf(eyeL, eyeR).forEach { e ->
            drawCircle(Color.White, headR * 0.26f, e)
            drawCircle(InkCharcoal, headR * 0.14f, Offset(e.x + headR * 0.05f, e.y))
            drawCircle(Color.White, headR * 0.06f, Offset(e.x - headR * 0.04f, e.y - headR * 0.07f))
        }
        // Rosy cheek & cheerful smile
        drawCircle(LotusPink.copy(alpha = 0.65f), headR * 0.17f, Offset(headCx + headR * 0.02f, hy + headR * 0.22f))
        val smile = Path().apply {
            moveTo(headCx + headR * 0.10f, hy + headR * 0.26f)
            quadraticTo(headCx + headR * 0.36f, hy + headR * 0.52f, headCx + headR * 0.62f, hy + headR * 0.20f)
        }
        drawPath(smile, PondDeep, style = Stroke(1.6.dp.toPx(), cap = StrokeCap.Round))
    }

    private fun DrawScope.drawPencilObject(
        startX: Float,
        endX: Float,
        cy: Float,
        height: Float,
        pondPhase: Float
    ) {
        val totalW = (endX - startX).coerceAtLeast(24.dp.toPx())
        val bodyH = (height * 0.50f).coerceAtMost(24.dp.toPx())
        val top = cy - bodyH / 2f
        val eraserW = min(bodyH * 0.72f, totalW * 0.16f)
        val ferruleW = min(bodyH * 0.45f, totalW * 0.10f)
        val tipW = min(bodyH * 1.25f, totalW * 0.26f)
        val shaftStart = startX + eraserW + ferruleW
        val shaftEnd = (endX - tipW).coerceAtLeast(shaftStart + 4.dp.toPx())

        // Soft cast shadow
        drawRoundRect(
            color = InkCharcoal.copy(alpha = 0.12f),
            topLeft = Offset(startX + 2.dp.toPx(), top + 3.dp.toPx()),
            size = Size(totalW - 4.dp.toPx(), bodyH),
            cornerRadius = CornerRadius(bodyH / 2f)
        )
        // Pink rubber eraser (left edge strictly at startX)
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFFFB3C6), LotusPink, Color(0xFFDB2777))),
            topLeft = Offset(startX, top),
            size = Size(eraserW + 4.dp.toPx(), bodyH),
            cornerRadius = CornerRadius(bodyH * 0.34f)
        )
        // Metallic silver ferrule with grip lines
        drawRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFF1F5F9), Color(0xFFCBD5E1), Color(0xFF64748B))),
            topLeft = Offset(startX + eraserW, top),
            size = Size(ferruleW, bodyH)
        )
        drawLine(
            Color(0xFF475569).copy(alpha = 0.55f),
            Offset(startX + eraserW + ferruleW * 0.35f, top + 2.dp.toPx()),
            Offset(startX + eraserW + ferruleW * 0.35f, top + bodyH - 2.dp.toPx()),
            1.2.dp.toPx()
        )
        drawLine(
            Color(0xFF475569).copy(alpha = 0.55f),
            Offset(startX + eraserW + ferruleW * 0.68f, top + 2.dp.toPx()),
            Offset(startX + eraserW + ferruleW * 0.68f, top + bodyH - 2.dp.toPx()),
            1.2.dp.toPx()
        )
        // Hexagonal pond-amber wooden shaft (3 shaded stripes)
        val shaftW = shaftEnd - shaftStart
        drawRect(Color(0xFFFFE57F), Offset(shaftStart, top), Size(shaftW, bodyH * 0.32f))
        drawRect(SunnyAmber, Offset(shaftStart, top + bodyH * 0.32f), Size(shaftW, bodyH * 0.38f))
        drawRect(Color(0xFFC27803), Offset(shaftStart, top + bodyH * 0.70f), Size(shaftW, bodyH * 0.30f))
        // Subtle sliding specular glint along shaft
        val glintT = (((pondPhase / (2.0 * PI).toFloat()) % 1f) + 1f) % 1f
        val glintX = shaftStart + shaftW * (0.12f + glintT * 0.76f)
        drawLine(
            Color.White.copy(alpha = 0.55f),
            Offset(glintX - 6.dp.toPx(), top + bodyH * 0.16f),
            Offset(glintX + 6.dp.toPx(), top + bodyH * 0.16f),
            2.2.dp.toPx(),
            cap = StrokeCap.Round
        )
        // Sharpened wood cone & graphite point strictly ending at endX
        val conePath = Path().apply {
            moveTo(shaftEnd, top)
            lineTo(endX, cy)
            lineTo(shaftEnd, top + bodyH)
            close()
        }
        drawPath(
            conePath,
            Brush.verticalGradient(listOf(Color(0xFFFDE68A), Color(0xFFE7C08A), Color(0xFFC69358)))
        )
        val leadStart = shaftEnd + (endX - shaftEnd) * 0.66f
        val leadHalfH = bodyH * 0.17f
        val leadPath = Path().apply {
            moveTo(leadStart, cy - leadHalfH)
            lineTo(endX, cy)
            lineTo(leadStart, cy + leadHalfH)
            close()
        }
        drawPath(leadPath, InkCharcoal)
    }

    private fun DrawScope.drawCrayonObject(
        startX: Float,
        endX: Float,
        cy: Float,
        height: Float,
        pondPhase: Float
    ) {
        val totalW = (endX - startX).coerceAtLeast(24.dp.toPx())
        val bodyH = (height * 0.54f).coerceAtMost(26.dp.toPx())
        val top = cy - bodyH / 2f
        val tipW = min(bodyH * 1.05f, totalW * 0.24f)
        val bodyEnd = (endX - tipW).coerceAtLeast(startX + 8.dp.toPx())
        val bodyW = bodyEnd - startX

        // Shadow
        drawRoundRect(
            color = InkCharcoal.copy(alpha = 0.12f),
            topLeft = Offset(startX + 2.dp.toPx(), top + 3.dp.toPx()),
            size = Size(totalW - 4.dp.toPx(), bodyH),
            cornerRadius = CornerRadius(6.dp.toPx())
        )
        // Vivid cerulean-teal wax body
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF67E8F9), SkyCerulean, Color(0xFF0C4A6E))),
            topLeft = Offset(startX, top),
            size = Size(bodyW + 3.dp.toPx(), bodyH),
            cornerRadius = CornerRadius(4.dp.toPx())
        )
        // Tapered wax tip ending precisely at endX
        val tipPath = Path().apply {
            moveTo(bodyEnd, top + bodyH * 0.12f)
            lineTo(endX, cy - bodyH * 0.10f)
            lineTo(endX, cy + bodyH * 0.10f)
            lineTo(bodyEnd, top + bodyH * 0.88f)
            close()
        }
        drawPath(tipPath, Brush.verticalGradient(listOf(Color(0xFF38BDF8), SkyCerulean, Color(0xFF0E7490))))

        // Paper wrapper in center with crisp dark stripe bands
        val wrapL = startX + bodyW * 0.12f
        val wrapW = bodyW * 0.76f
        if (wrapW > 12.dp.toPx()) {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFFE0F7FA), Color(0xFFBAE6FD), Color(0xFF7DD3FC))),
                topLeft = Offset(wrapL, top),
                size = Size(wrapW, bodyH)
            )
            val stripeW = (wrapW * 0.09f).coerceIn(2.5.dp.toPx(), 5.dp.toPx())
            drawRect(InkCharcoal.copy(alpha = 0.78f), Offset(wrapL + wrapW * 0.08f, top), Size(stripeW, bodyH))
            drawRect(InkCharcoal.copy(alpha = 0.78f), Offset(wrapL + wrapW * 0.84f, top), Size(stripeW, bodyH))
            // Center decorative pond oval
            drawOval(
                color = InkCharcoal.copy(alpha = 0.72f),
                topLeft = Offset(wrapL + wrapW * 0.34f, top + bodyH * 0.24f),
                size = Size(wrapW * 0.32f, bodyH * 0.52f)
            )
        }
        // Wax sheen
        val shimmer = 0.32f + 0.16f * sin(pondPhase)
        drawLine(
            Color.White.copy(alpha = shimmer),
            Offset(startX + 4.dp.toPx(), top + bodyH * 0.18f),
            Offset(bodyEnd - 2.dp.toPx(), top + bodyH * 0.18f),
            2.2.dp.toPx(),
            cap = StrokeCap.Round
        )
    }

    private fun DrawScope.drawRibbonObject(
        startX: Float,
        endX: Float,
        cy: Float,
        height: Float,
        pondPhase: Float
    ) {
        val totalW = (endX - startX).coerceAtLeast(20.dp.toPx())
        val ribH = (height * 0.50f).coerceAtMost(24.dp.toPx())
        val top = cy - ribH / 2f
        val notchDepth = min(ribH * 0.38f, totalW * 0.12f)
        val waveAmp = ribH * 0.10f

        val ribbonPath = Path().apply {
            moveTo(startX, top)
            val steps = 16
            for (i in 1..steps) {
                val t = i.toFloat() / steps
                val x = startX + totalW * t
                val y = top + sin(t * PI * 2.0 + pondPhase).toFloat() * waveAmp * sin(t * PI).toFloat()
                lineTo(x, y)
            }
            // Swallowtail V-notch on right end (outer tips sit strictly at endX!)
            lineTo(endX - notchDepth, cy)
            lineTo(endX, top + ribH)
            for (i in steps - 1 downTo 0) {
                val t = i.toFloat() / steps
                val x = startX + totalW * t
                val y = top + ribH + sin(t * PI * 2.0 + pondPhase).toFloat() * waveAmp * sin(t * PI).toFloat()
                lineTo(x, y)
            }
            // Swallowtail V-notch on left end (outer tips sit strictly at startX!)
            lineTo(startX + notchDepth, cy)
            close()
        }

        drawPath(
            path = ribbonPath,
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0xFFEC4899), LotusPink, Color(0xFFF9A8D4), Color(0xFFEC4899)),
                startX = startX,
                endX = endX
            )
        )
        drawPath(
            path = ribbonPath,
            color = Color(0xFFBE185D).copy(alpha = 0.72f),
            style = Stroke(1.6.dp.toPx(), join = StrokeJoin.Round)
        )
        // Golden stitched border threads along ribbon
        val stitchDash = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx()), 0f)
        drawLine(
            color = FrogGold.copy(alpha = 0.85f),
            start = Offset(startX + notchDepth * 0.8f, top + ribH * 0.22f),
            end = Offset(endX - notchDepth * 0.8f, top + ribH * 0.22f),
            strokeWidth = 1.4.dp.toPx(),
            pathEffect = stitchDash
        )
        drawLine(
            color = FrogGold.copy(alpha = 0.85f),
            start = Offset(startX + notchDepth * 0.8f, top + ribH * 0.78f),
            end = Offset(endX - notchDepth * 0.8f, top + ribH * 0.78f),
            strokeWidth = 1.4.dp.toPx(),
            pathEffect = stitchDash
        )
    }

    private fun DrawScope.drawPaintbrushObject(
        startX: Float,
        endX: Float,
        cy: Float,
        height: Float,
        pondPhase: Float
    ) {
        val totalW = (endX - startX).coerceAtLeast(24.dp.toPx())
        val maxH = (height * 0.56f).coerceAtMost(26.dp.toPx())
        val ferruleW = min(maxH * 0.65f, totalW * 0.14f)
        val bristleW = min(maxH * 1.25f, totalW * 0.26f)
        val ferruleStart = (endX - bristleW - ferruleW).coerceAtLeast(startX + totalW * 0.35f)
        val bristleStart = ferruleStart + ferruleW

        // Tapered wooden brush handle starting strictly at startX
        val handlePath = Path().apply {
            moveTo(startX, cy - maxH * 0.18f)
            quadraticTo((startX + ferruleStart) / 2f, cy - maxH * 0.36f, ferruleStart, cy - maxH * 0.30f)
            lineTo(ferruleStart, cy + maxH * 0.30f)
            quadraticTo((startX + ferruleStart) / 2f, cy + maxH * 0.36f, startX, cy + maxH * 0.18f)
            close()
        }
        drawPath(
            handlePath,
            Brush.verticalGradient(listOf(Color(0xFFD97706), Color(0xFFB45309), Color(0xFF78350F)))
        )
        drawCircle(Color(0xFFB45309), maxH * 0.18f, Offset(startX + maxH * 0.18f, cy))

        // Silver metal ferrule
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFF8FAFC), Color(0xFFCBD5E1), Color(0xFF64748B))),
            topLeft = Offset(ferruleStart, cy - maxH * 0.32f),
            size = Size(ferruleW, maxH * 0.64f),
            cornerRadius = CornerRadius(2.dp.toPx())
        )

        // Sculpted bristles dipped in pond-emerald paint ending strictly at endX
        val bristlePath = Path().apply {
            moveTo(bristleStart, cy - maxH * 0.30f)
            quadraticTo(bristleStart + bristleW * 0.45f, cy - maxH * 0.52f, endX, cy)
            quadraticTo(bristleStart + bristleW * 0.45f, cy + maxH * 0.52f, bristleStart, cy + maxH * 0.30f)
            close()
        }
        drawPath(
            bristlePath,
            Brush.horizontalGradient(
                colors = listOf(Color(0xFFFDE68A), Color(0xFFE5C185), PondLilyBright, SproutEmerald),
                startX = bristleStart,
                endX = endX
            )
        )
        drawPath(bristlePath, PondDeep.copy(alpha = 0.45f), style = Stroke(1.3.dp.toPx()))
        // Glossy wet paint highlight on brush tip
        val pulse = 0.55f + 0.35f * sin(pondPhase * 2f)
        drawCircle(
            color = Color.White.copy(alpha = pulse),
            radius = maxH * 0.11f,
            center = Offset(endX - bristleW * 0.28f, cy - maxH * 0.12f)
        )
    }

    private fun DrawScope.drawPondLeafObject(
        startX: Float,
        endX: Float,
        cy: Float,
        height: Float,
        pondPhase: Float
    ) {
        val totalW = (endX - startX).coerceAtLeast(24.dp.toPx())
        val leafH = (height * 0.72f).coerceAtMost(34.dp.toPx())
        val stemW = min(14.dp.toPx(), totalW * 0.14f)
        val bladeStart = startX + stemW
        val bladeW = (endX - bladeStart).coerceAtLeast(12.dp.toPx())

        // Short leafy petiole stem starting precisely at startX
        drawLine(
            color = PondDeep,
            start = Offset(startX, cy + leafH * 0.04f),
            end = Offset(bladeStart + 4.dp.toPx(), cy),
            strokeWidth = 3.2.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Graceful botanical pond leaf blade ending precisely at endX
        val leafPath = Path().apply {
            moveTo(bladeStart, cy)
            cubicTo(
                bladeStart + bladeW * 0.24f, cy - leafH * 0.58f,
                bladeStart + bladeW * 0.72f, cy - leafH * 0.50f,
                endX, cy
            )
            cubicTo(
                bladeStart + bladeW * 0.72f, cy + leafH * 0.50f,
                bladeStart + bladeW * 0.24f, cy + leafH * 0.58f,
                bladeStart, cy
            )
            close()
        }
        drawPath(
            path = leafPath,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF86EFAC), PondLilyBright, SproutEmerald, PondMid),
                startY = cy - leafH * 0.5f,
                endY = cy + leafH * 0.5f
            )
        )
        drawPath(leafPath, PondDeep.copy(alpha = 0.6f), style = Stroke(1.5.dp.toPx()))

        // Central spine & angled leaf veins
        drawLine(
            color = Color(0xFFDCFCE7).copy(alpha = 0.85f),
            start = Offset(bladeStart + 2.dp.toPx(), cy),
            end = Offset(endX - 4.dp.toPx(), cy),
            strokeWidth = 1.8.dp.toPx(),
            cap = StrokeCap.Round
        )
        val veinCount = max(3, (bladeW / 24.dp.toPx()).roundToInt()).coerceAtMost(6)
        for (i in 1..veinCount) {
            val t = i.toFloat() / (veinCount + 1)
            val vx = bladeStart + bladeW * t
            val spanY = leafH * 0.34f * sin(t * PI).toFloat()
            drawLine(
                Color(0xFFDCFCE7).copy(alpha = 0.60f),
                Offset(vx, cy),
                Offset(vx + bladeW * 0.08f, cy - spanY),
                1.2.dp.toPx(),
                StrokeCap.Round
            )
            drawLine(
                Color(0xFFDCFCE7).copy(alpha = 0.60f),
                Offset(vx, cy),
                Offset(vx + bladeW * 0.08f, cy + spanY),
                1.2.dp.toPx(),
                StrokeCap.Round
            )
        }

        // Sparkling animated morning dewdrop perched on the leaf
        val dewX = bladeStart + bladeW * 0.42f
        val dewY = cy - leafH * 0.14f + sin(pondPhase * 1.5f) * 1.2.dp.toPx()
        val dewR = (leafH * 0.13f).coerceIn(3.dp.toPx(), 5.5.dp.toPx())
        drawCircle(SkyCerulean.copy(alpha = 0.45f), dewR * 1.15f, Offset(dewX, dewY + 1.dp.toPx()))
        drawCircle(Color(0xFFE0F2FE), dewR, Offset(dewX, dewY))
        drawCircle(Color.White, dewR * 0.42f, Offset(dewX - dewR * 0.28f, dewY - dewR * 0.28f))
    }

    private fun DrawScope.drawMossyTwigObject(
        startX: Float,
        endX: Float,
        cy: Float,
        height: Float,
        pondPhase: Float
    ) {
        val totalW = (endX - startX).coerceAtLeast(24.dp.toPx())
        val thick = (height * 0.26f).coerceIn(7.dp.toPx(), 13.dp.toPx())

        // Organic slightly bowed pond driftwood twig strictly spanning [startX, endX]
        val twigPath = Path().apply {
            moveTo(startX, cy - thick * 0.45f)
            quadraticTo(startX + totalW * 0.35f, cy - thick * 0.72f, startX + totalW * 0.65f, cy - thick * 0.32f)
            quadraticTo(startX + totalW * 0.85f, cy - thick * 0.50f, endX, cy - thick * 0.32f)
            lineTo(endX, cy + thick * 0.32f)
            quadraticTo(startX + totalW * 0.85f, cy + thick * 0.46f, startX + totalW * 0.65f, cy + thick * 0.56f)
            quadraticTo(startX + totalW * 0.35f, cy + thick * 0.30f, startX, cy + thick * 0.45f)
            close()
        }
        drawPath(
            twigPath,
            Brush.verticalGradient(listOf(Color(0xFFA16207), Color(0xFF78350F), Color(0xFF451A03)))
        )
        drawPath(twigPath, Color(0xFF451A03).copy(alpha = 0.65f), style = Stroke(1.3.dp.toPx()))
        // Bark wood-grain streaks & mossy patch
        drawLine(
            Color(0xFFD97706).copy(alpha = 0.45f),
            Offset(startX + totalW * 0.14f, cy - thick * 0.12f),
            Offset(startX + totalW * 0.52f, cy - thick * 0.16f),
            1.4.dp.toPx(),
            StrokeCap.Round
        )
        drawOval(
            color = PondLilyBright.copy(alpha = 0.78f),
            topLeft = Offset(startX + totalW * 0.26f, cy - thick * 0.62f),
            size = Size(totalW * 0.16f, thick * 0.48f)
        )

        // Cute swaying mini sprouting emerald leaf buds along the twig
        val budSway = sin(pondPhase * 1.8f) * 6f
        listOf(0.32f to -1f, 0.70f to -1f).forEach { (frac, side) ->
            val bx = startX + totalW * frac
            val by = cy + side * thick * 0.45f
            rotate(degrees = -26f + budSway, pivot = Offset(bx, by)) {
                drawOval(
                    brush = Brush.linearGradient(listOf(Color(0xFF86EFAC), SproutEmerald)),
                    topLeft = Offset(bx - 2.dp.toPx(), by - 11.dp.toPx()),
                    size = Size(12.dp.toPx(), 7.dp.toPx())
                )
            }
        }
    }

    private fun DrawScope.drawKingfisherFeatherObject(
        startX: Float,
        endX: Float,
        cy: Float,
        height: Float,
        pondPhase: Float
    ) {
        val totalW = (endX - startX).coerceAtLeast(24.dp.toPx())
        val vaneH = (height * 0.66f).coerceAtMost(30.dp.toPx())
        val quillW = min(18.dp.toPx(), totalW * 0.18f)
        val vaneStart = startX + quillW
        val vaneW = (endX - vaneStart).coerceAtLeast(12.dp.toPx())
        val flutter = sin(pondPhase * 1.5f) * 1.2.dp.toPx()

        // Lush layered kingfisher cerulean-to-amber feather plume ending strictly at endX
        val vanePath = Path().apply {
            moveTo(vaneStart, cy)
            cubicTo(
                vaneStart + vaneW * 0.20f, cy - vaneH * 0.56f + flutter,
                vaneStart + vaneW * 0.78f, cy - vaneH * 0.52f - flutter,
                endX, cy
            )
            cubicTo(
                vaneStart + vaneW * 0.78f, cy + vaneH * 0.48f - flutter,
                vaneStart + vaneW * 0.20f, cy + vaneH * 0.52f + flutter,
                vaneStart, cy
            )
            close()
        }
        drawPath(
            vanePath,
            Brush.horizontalGradient(
                colors = listOf(Color(0xFFBAE6FD), SkyCerulean, Color(0xFF0284C7), SunnyAmber),
                startX = vaneStart,
                endX = endX
            )
        )
        drawPath(vanePath, Color(0xFF0369A1).copy(alpha = 0.55f), style = Stroke(1.3.dp.toPx()))

        // Subtle feather barb diagonal streaks
        val barbs = max(4, (vaneW / 14.dp.toPx()).roundToInt()).coerceAtMost(9)
        for (i in 1..barbs) {
            val t = i.toFloat() / (barbs + 1)
            val bx = vaneStart + vaneW * t
            val span = vaneH * 0.34f * sin(t * PI).toFloat()
            drawLine(
                Color.White.copy(alpha = 0.38f),
                Offset(bx, cy),
                Offset(bx + vaneW * 0.06f, cy - span),
                1.1.dp.toPx(),
                StrokeCap.Round
            )
            drawLine(
                Color.White.copy(alpha = 0.38f),
                Offset(bx, cy),
                Offset(bx + vaneW * 0.06f, cy + span),
                1.1.dp.toPx(),
                StrokeCap.Round
            )
        }

        // Cream curved quill rachis shaft starting precisely at startX
        drawLine(
            color = Color(0xFFFFFBF0),
            start = Offset(startX, cy + vaneH * 0.06f),
            end = Offset(endX - 3.dp.toPx(), cy),
            strokeWidth = 2.6.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xFFCBD5E1),
            start = Offset(startX, cy + vaneH * 0.06f),
            end = Offset(vaneStart + 2.dp.toPx(), cy + vaneH * 0.02f),
            strokeWidth = 1.2.dp.toPx(),
            cap = StrokeCap.Round
        )
    }

    // ==================== 2. POND GLASS MEASURING JUG (BEAKER) ====================

    fun DrawScope.drawBeakerDiagram(
        v: QuestionVisual.BeakerDiagram,
        ink: Color,
        pondPhase: Float
    ) {
        drawPondDiagramAmbiance(pondPhase, tint = SkyCerulean, intensity = 0.9f)

        val jugW = (size.width * 0.46f).coerceIn(112.dp.toPx(), 168.dp.toPx())
        val jugH = size.height * 0.86f
        val left = (size.width - jugW) / 2f - 6.dp.toPx()
        val top = (size.height - jugH) / 2f + 2.dp.toPx()
        val bottom = top + jugH
        val basePad = 6.dp.toPx()
        val usableH = jugH - 16.dp.toPx()
        val zeroY = bottom - basePad

        // Curved glass handle on the right side of the jug
        val handlePath = Path().apply {
            moveTo(left + jugW, top + jugH * 0.18f)
            cubicTo(
                left + jugW + 30.dp.toPx(), top + jugH * 0.16f,
                left + jugW + 30.dp.toPx(), top + jugH * 0.72f,
                left + jugW, top + jugH * 0.72f
            )
        }
        drawPath(handlePath, Color.White.copy(alpha = 0.60f), style = Stroke(8.dp.toPx(), cap = StrokeCap.Round))
        drawPath(handlePath, SkyCerulean.copy(alpha = 0.55f), style = Stroke(2.4.dp.toPx(), cap = StrokeCap.Round))

        // Jug body path with pouring lip spout on top-left
        val spoutW = 14.dp.toPx()
        val cornerR = 12.dp.toPx()
        val jugPath = Path().apply {
            moveTo(left - spoutW, top)
            lineTo(left + jugW, top)
            lineTo(left + jugW, bottom - cornerR)
            quadraticTo(left + jugW, bottom, left + jugW - cornerR, bottom)
            lineTo(left + cornerR, bottom)
            quadraticTo(left, bottom, left, bottom - cornerR)
            lineTo(left, top + 14.dp.toPx())
            lineTo(left - spoutW, top)
            close()
        }

        // Translucent glass jug background
        drawPath(
            jugPath,
            Brush.horizontalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.86f),
                    Color(0xFFF0F9FF).copy(alpha = 0.75f),
                    Color.White.copy(alpha = 0.90f)
                ),
                startX = left,
                endX = left + jugW
            )
        )

        // Animated pond water fill clipped cleanly inside the glass jug
        val fillRatio = (v.filledMl.toFloat() / v.maxMl.toFloat()).coerceIn(0f, 1f)
        val surfaceY = zeroY - usableH * fillRatio

        if (fillRatio > 0f) {
            clipPath(jugPath) {
                val wavePath = Path().apply {
                    moveTo(left - 4.dp.toPx(), bottom)
                    lineTo(left - 4.dp.toPx(), surfaceY)
                    val segs = 18
                    // Very gentle ripple (±1.4dp) centered right on surfaceY so reading exact ml is crystal clear
                    val amp = 1.4.dp.toPx()
                    for (s in 1..segs) {
                        val t = s.toFloat() / segs
                        val wx = left + jugW * t
                        val wy = surfaceY + sin(t * PI * 2.0 + pondPhase * 1.5f).toFloat() * amp
                        lineTo(wx, wy)
                    }
                    lineTo(left + jugW + 4.dp.toPx(), bottom)
                    close()
                }
                drawPath(
                    wavePath,
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF38BDF8).copy(alpha = 0.56f),
                            SkyCerulean.copy(alpha = 0.62f),
                            Color(0xFF0E7490).copy(alpha = 0.68f)
                        ),
                        startY = surfaceY,
                        endY = bottom
                    )
                )

                // Rising pond water bubbles inside the jug
                val waterDepth = (bottom - surfaceY).coerceAtLeast(1f)
                for (b in 0..4) {
                    val bt = (((pondPhase / (2.0 * PI).toFloat()) + b * 0.21f) % 1f + 1f) % 1f
                    val bx = left + jugW * (0.24f + (b * 0.15f) % 0.58f) + sin(pondPhase + b * 2f) * 2.dp.toPx()
                    val by = bottom - basePad - bt * (waterDepth - 8.dp.toPx()).coerceAtLeast(4f)
                    if (by > surfaceY + 4.dp.toPx()) {
                        val br = (2.2f + (b % 2) * 1.2f).dp.toPx()
                        drawCircle(Color.White.copy(alpha = 0.55f * (1f - bt)), br, Offset(bx, by))
                    }
                }

                // Crisp bright meniscus line right at exact tick height
                drawLine(
                    color = Color(0xFF0284C7),
                    start = Offset(left, surfaceY),
                    end = Offset(left + jugW, surfaceY),
                    strokeWidth = 2.2.dp.toPx()
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.68f),
                    start = Offset(left + 6.dp.toPx(), surfaceY + 1.5.dp.toPx()),
                    end = Offset(left + jugW - 8.dp.toPx(), surfaceY + 1.5.dp.toPx()),
                    strokeWidth = 1.4.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Cute tiny floating pond lily pad bobbing gently on top of the water surface
            if (fillRatio >= 0.14f && fillRatio <= 0.92f) {
                val padX = left + jugW * 0.34f + sin(pondPhase) * 3.dp.toPx()
                val padY = surfaceY - 1.dp.toPx() + cos(pondPhase * 1.5f) * 1.dp.toPx()
                drawOval(
                    color = PondLilyBright,
                    topLeft = Offset(padX - 11.dp.toPx(), padY - 3.dp.toPx()),
                    size = Size(22.dp.toPx(), 6.dp.toPx())
                )
                drawCircle(LotusPink, 2.6.dp.toPx(), Offset(padX - 3.dp.toPx(), padY - 2.5.dp.toPx()))
                drawCircle(FrogGold, 1.3.dp.toPx(), Offset(padX - 3.dp.toPx(), padY - 2.5.dp.toPx()))
            }
        }

        // Vertical glossy glass reflection strip
        drawRoundRect(
            color = Color.White.copy(alpha = 0.38f),
            topLeft = Offset(left + jugW - 14.dp.toPx(), top + 12.dp.toPx()),
            size = Size(6.dp.toPx(), jugH - 28.dp.toPx()),
            cornerRadius = CornerRadius(3.dp.toPx())
        )

        // Jug glass outline
        drawPath(
            jugPath,
            color = InkCharcoal.copy(alpha = 0.72f),
            style = Stroke(2.4.dp.toPx(), join = StrokeJoin.Round)
        )

        // Crisp precision ml scale markings & labels (including 0ml baseline)
        val minor = v.minorStepMl.coerceIn(1, v.stepMl)
        var ml = minor
        val labelPx = 13.sp.toPx()
        // Baseline 0ml tick
        drawLine(
            color = InkCharcoal.copy(alpha = 0.72f),
            start = Offset(left + 2.dp.toPx(), zeroY),
            end = Offset(left + 16.dp.toPx(), zeroY),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawTextCentered(
            text = "0ml",
            x = left + jugW + 20.dp.toPx(),
            y = zeroY,
            textSizePx = 11.sp.toPx(),
            colorInt = InkCharcoal.copy(alpha = 0.7f).toArgbInt()
        )
        while (ml <= v.maxMl) {
            val ratio = ml.toFloat() / v.maxMl.toFloat()
            val y = zeroY - usableH * ratio
            val isMajor = ml % v.stepMl == 0
            val isHalf = !isMajor && v.stepMl % 2 == 0 && ml % (v.stepMl / 2) == 0
            val tickLen = when {
                isMajor -> 22.dp.toPx()
                isHalf -> 15.dp.toPx()
                else -> 10.dp.toPx()
            }
            val tickWidth = when {
                isMajor -> 2.3.dp.toPx()
                isHalf -> 1.7.dp.toPx()
                else -> 1.3.dp.toPx()
            }
            drawLine(
                color = if (isMajor) InkCharcoal else InkCharcoal.copy(alpha = 0.68f),
                start = Offset(left + 1.dp.toPx(), y),
                end = Offset(left + tickLen, y),
                strokeWidth = tickWidth,
                cap = StrokeCap.Round
            )
            if (isMajor) {
                drawDimensionPill(
                    text = "${ml}ml",
                    cx = left + jugW * 0.70f,
                    cy = y,
                    textSizePx = labelPx,
                    bgColor = Color.White.copy(alpha = 0.90f),
                    borderColor = SkyCerulean.copy(alpha = 0.45f),
                    textColor = InkCharcoal
                )
            }
            ml += minor
        }
        if (v.deltaMl != 0) {
            val isPourIn = v.deltaMl > 0
            val badgeText = if (isPourIn) "+${v.deltaMl} ml" else "${v.deltaMl} ml"
            drawDimensionPill(
                text = badgeText,
                cx = left - spoutW * 0.5f,
                cy = top - 10.dp.toPx(),
                textSizePx = 12.5.sp.toPx(),
                bgColor = if (isPourIn) SproutEmerald else GentleCoral,
                borderColor = Color.White,
                textColor = Color.White
            )
        }
    }

    // ==================== 3. FROG-POND LILY ANALOGUE CLOCK ====================

    fun DrawScope.drawAnalogueClock(
        v: QuestionVisual.AnalogueClock,
        ink: Color,
        pondPhase: Float
    ) {
        drawPondDiagramAmbiance(pondPhase, tint = SproutEmerald, intensity = 0.85f)

        val cx = size.width / 2f
        val cy = size.height * 0.54f
        val r = min(size.width * 0.42f, size.height * 0.42f)
        val dialInk = InkCharcoal

        // Soft cast pond shadow
        drawCircle(
            color = PondDeep.copy(alpha = 0.14f),
            radius = r * 1.04f,
            center = Offset(cx, cy + 4.dp.toPx())
        )

        // Cute twin frog eyes perched atop the 10:30 & 1:30 bezel (with subtle living blink!)
        val eyeR = r * 0.24f
        val blinkWave = sin(pondPhase * 0.5f)
        val isBlinking = blinkWave > 0.96f
        val leftEye = Offset(cx - r * 0.58f, cy - r * 0.86f)
        val rightEye = Offset(cx + r * 0.58f, cy - r * 0.86f)
        listOf(leftEye, rightEye).forEach { e ->
            drawCircle(SproutEmerald, eyeR * 1.15f, e)
            drawCircle(PondLilyBright, eyeR * 0.98f, e)
            drawCircle(Color.White, eyeR * 0.72f, e)
            if (isBlinking) {
                drawLine(
                    color = PondDeep,
                    start = Offset(e.x - eyeR * 0.48f, e.y),
                    end = Offset(e.x + eyeR * 0.48f, e.y),
                    strokeWidth = 2.2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            } else {
                val glanceX = sin(pondPhase) * eyeR * 0.12f
                drawCircle(InkCharcoal, eyeR * 0.36f, Offset(e.x + glanceX, e.y + eyeR * 0.04f))
                drawCircle(Color.White, eyeR * 0.14f, Offset(e.x + glanceX - eyeR * 0.12f, e.y - eyeR * 0.12f))
            }
        }

        // Rich emerald lily-pad outer clock frame
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(PondLilyBright, SproutEmerald, PondDeep),
                center = Offset(cx - r * 0.25f, cy - r * 0.25f),
                radius = r * 1.25f
            ),
            radius = r * 1.07f,
            center = Offset(cx, cy)
        )
        // Warm cream clock dial face
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White, Color(0xFFF6FDF8)),
                center = Offset(cx, cy - r * 0.18f),
                radius = r
            ),
            radius = r * 0.96f,
            center = Offset(cx, cy)
        )
        drawCircle(
            color = SproutEmerald.copy(alpha = 0.25f),
            radius = r * 0.92f,
            center = Offset(cx, cy),
            style = Stroke(1.4.dp.toPx())
        )

        // Subtle mini lotus accent tucked at bottom rim
        drawMiniLotusBloom(
            center = Offset(cx, cy + r * 1.03f),
            radius = r * 0.14f,
            petalColor = LotusPink,
            coreColor = FrogGold
        )

        // Crisp 60 minute & 12 hour ticks
        for (m in 0 until 60) {
            val angle = Math.toRadians((m * 6 - 90).toDouble())
            val isHour = m % 5 == 0
            val inner = r * (if (isHour) 0.78f else 0.85f)
            val outer = r * 0.91f
            drawLine(
                color = if (isHour) dialInk else dialInk.copy(alpha = 0.35f),
                start = Offset(cx + (inner * cos(angle)).toFloat(), cy + (inner * sin(angle)).toFloat()),
                end = Offset(cx + (outer * cos(angle)).toFloat(), cy + (outer * sin(angle)).toFloat()),
                strokeWidth = if (isHour) 2.4.dp.toPx() else 1.1.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        // Crystal-clear clock numerals 1..12 (or Roman numerals I..XII for Y3 statutory time!)
        val romanNumerals = listOf("I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X", "XI", "XII")
        for (h in 1..12) {
            val angle = Math.toRadians((h * 30 - 90).toDouble())
            val labelDist = if (v.useRomanNumerals) 0.62f else 0.64f
            val tx = cx + (r * labelDist * cos(angle)).toFloat()
            val ty = cy + (r * labelDist * sin(angle)).toFloat()
            val labelText = if (v.useRomanNumerals) romanNumerals[h - 1] else h.toString()
            val textPx = if (v.useRomanNumerals) r * 0.165f else r * 0.23f
            drawTextCentered(
                text = labelText,
                x = tx,
                y = ty,
                textSizePx = textPx,
                colorInt = if (h % 3 == 0) PondDeep.toArgbInt() else dialInk.toArgbInt()
            )
        }

        // Sculpted sky-cerulean minute hand (longer, crisp dart tip)
        val minAngle = Math.toRadians((v.minute * 6.0) - 90.0)
        val minTip = Offset(cx + (r * 0.72f * cos(minAngle)).toFloat(), cy + (r * 0.72f * sin(minAngle)).toFloat())
        val minTail = Offset(cx - (r * 0.14f * cos(minAngle)).toFloat(), cy - (r * 0.14f * sin(minAngle)).toFloat())
        drawLine(
            color = SkyCerulean,
            start = minTail,
            end = minTip,
            strokeWidth = 3.6.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Sculpted deep-ink hour hand (shorter & thicker)
        val hourAngle = Math.toRadians(((v.hour % 12) * 30.0 + v.minute * 0.5) - 90.0)
        val hourTip = Offset(cx + (r * 0.46f * cos(hourAngle)).toFloat(), cy + (r * 0.46f * sin(hourAngle)).toFloat())
        val hourTail = Offset(cx - (r * 0.10f * cos(hourAngle)).toFloat(), cy - (r * 0.10f * sin(hourAngle)).toFloat())
        drawLine(
            color = dialInk,
            start = hourTail,
            end = hourTip,
            strokeWidth = 5.4.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Golden lotus hub cap
        drawCircle(FrogGold, radius = 6.dp.toPx(), center = Offset(cx, cy))
        drawCircle(dialInk, radius = 6.dp.toPx(), center = Offset(cx, cy), style = Stroke(1.6.dp.toPx()))
        drawCircle(Color.White.copy(alpha = 0.7f), radius = 2.dp.toPx(), center = Offset(cx - 1.5.dp.toPx(), cy - 1.5.dp.toPx()))
    }

    // ==================== 4. METALLIC UK COINS & POLYMER BANKNOTES ON LILY-POND MAT ====================

    fun DrawScope.drawUkCoins(
        v: QuestionVisual.UkCoinsDiagram,
        pondPhase: Float
    ) {
        drawPondDiagramAmbiance(pondPhase, tint = SunnyAmber, intensity = 0.75f)

        val hasNotes = v.notesPounds.isNotEmpty()
        val hasCoins = v.coinsPence.isNotEmpty()

        // ---- Draw authentic UK Polymer Banknotes (£5 teal, £10 amber-orange, £20 royal purple, £50 crimson) ----
        if (hasNotes) {
            val noteCount = v.notesPounds.size
            val noteRegionTop = if (hasCoins) size.height * 0.04f else size.height * 0.16f
            val noteRegionH = if (hasCoins) size.height * 0.44f else size.height * 0.68f
            val noteGap = 10.dp.toPx()
            val maxWPerNote = ((size.width - 16.dp.toPx() - (noteCount - 1) * noteGap) / noteCount)
                .coerceAtLeast(56.dp.toPx())
            val noteH = min(noteRegionH * 0.86f, maxWPerNote * 0.56f)
                .coerceIn(36.dp.toPx(), 74.dp.toPx())
            val noteW = min(maxWPerNote, noteH * 1.90f)
                .coerceIn(66.dp.toPx(), 138.dp.toPx())
            val totalNotesW = noteCount * noteW + (noteCount - 1) * noteGap
            val startNoteX = (size.width - totalNotesW) / 2f
            val baseNoteY = noteRegionTop + (noteRegionH - noteH) / 2f

            v.notesPounds.forEachIndexed { idx, pounds ->
                val bobY = sin(pondPhase + idx * 1.15f) * 1.6.dp.toPx()
                val nx = startNoteX + idx * (noteW + noteGap)
                val ny = baseNoteY + bobY
                drawUkBanknote(
                    pounds = pounds,
                    left = nx,
                    top = ny,
                    width = noteW,
                    height = noteH,
                    pondPhase = pondPhase,
                    index = idx
                )
            }
        }

        // ---- Draw Metallic UK Coins ----
        if (!hasCoins) return

        val count = v.coinsPence.size.coerceAtLeast(1)
        val coinRegionTop = if (hasNotes) size.height * 0.52f else 0f
        val coinRegionH = if (hasNotes) size.height * 0.48f else size.height
        val maxR = min((size.width / (count * 2.35f)), coinRegionH * 0.40f)
            .coerceIn(17.dp.toPx(), if (hasNotes) 31.dp.toPx() else 37.dp.toPx())
        val gap = maxR * 2.24f
        val startX = (size.width - (count - 1) * gap) / 2f
        val cy = coinRegionTop + coinRegionH / 2f

        v.coinsPence.forEachIndexed { i, pence ->
            val bobY = sin(pondPhase + i * 0.85f) * 1.8.dp.toPx()
            val cx = startX + i * gap
            val coinCy = cy + bobY
            val label = if (pence >= 100) "£${pence / 100}" else "${pence}p"
            val r = when (pence) {
                1, 5 -> maxR * 0.84f
                2, 10 -> maxR * 0.94f
                else -> maxR
            }

            // Soft cast shadow beneath coin
            drawCircle(
                color = InkCharcoal.copy(alpha = 0.15f),
                radius = r * 0.96f,
                center = Offset(cx + 2.dp.toPx(), coinCy + 4.dp.toPx())
            )

            when (pence) {
                20, 50 -> {
                    // Authentic 7-sided Reuleaux-style heptagonal silver UK 20p / 50p
                    val path = buildPolygonPath(cx, coinCy, r, 7)
                    val innerPath = buildPolygonPath(cx, coinCy, r * 0.82f, 7)
                    drawPath(
                        path,
                        Brush.linearGradient(
                            colors = listOf(Color(0xFFF8FAFC), Color(0xFFCBD5E1), Color(0xFF94A3B8)),
                            start = Offset(cx - r, coinCy - r),
                            end = Offset(cx + r, coinCy + r)
                        )
                    )
                    drawPath(innerPath, Color(0xFFE2E8F0).copy(alpha = 0.65f))
                    drawPath(path, Color(0xFF64748B), style = Stroke(2.2.dp.toPx(), join = StrokeJoin.Round))
                    drawPath(innerPath, Color(0xFF94A3B8), style = Stroke(1.dp.toPx()))
                }
                100 -> {
                    // Authentic 12-sided bi-metallic UK £1 coin (gold ring + silver core!)
                    val outerPath = buildPolygonPath(cx, coinCy, r, 12)
                    drawPath(
                        outerPath,
                        Brush.linearGradient(
                            colors = listOf(Color(0xFFFFF3B0), FrogGold, Color(0xFFB45309)),
                            start = Offset(cx - r, coinCy - r),
                            end = Offset(cx + r, coinCy + r)
                        )
                    )
                    drawPath(outerPath, Color(0xFF92400E), style = Stroke(2.dp.toPx(), join = StrokeJoin.Round))
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White, Color(0xFFE2E8F0), Color(0xFF94A3B8)),
                            center = Offset(cx - r * 0.2f, coinCy - r * 0.2f),
                            radius = r * 0.8f
                        ),
                        radius = r * 0.66f,
                        center = Offset(cx, coinCy)
                    )
                    drawCircle(Color(0xFF64748B).copy(alpha = 0.6f), r * 0.66f, Offset(cx, coinCy), style = Stroke(1.2.dp.toPx()))
                }
                200 -> {
                    // Authentic round bi-metallic UK £2 coin (gold outer ring + silver inner disc)
                    drawCircle(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFFFFF3B0), FrogGold, Color(0xFFB45309)),
                            start = Offset(cx - r, coinCy - r),
                            end = Offset(cx + r, coinCy + r)
                        ),
                        radius = r,
                        center = Offset(cx, coinCy)
                    )
                    drawCircle(Color(0xFF92400E), r, Offset(cx, coinCy), style = Stroke(2.dp.toPx()))
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White, Color(0xFFE2E8F0), Color(0xFF94A3B8)),
                            center = Offset(cx - r * 0.2f, coinCy - r * 0.2f),
                            radius = r * 0.8f
                        ),
                        radius = r * 0.68f,
                        center = Offset(cx, coinCy)
                    )
                    drawCircle(Color(0xFF64748B).copy(alpha = 0.6f), r * 0.68f, Offset(cx, coinCy), style = Stroke(1.2.dp.toPx()))
                }
                1, 2 -> {
                    // Warm bronze-copper 1p / 2p coin
                    drawCircle(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFFF3B387), Color(0xFFD07A46), Color(0xFF8C4620)),
                            start = Offset(cx - r, coinCy - r),
                            end = Offset(cx + r, coinCy + r)
                        ),
                        radius = r,
                        center = Offset(cx, coinCy)
                    )
                    drawCircle(
                        color = Color(0xFFE69F6E).copy(alpha = 0.65f),
                        radius = r * 0.80f,
                        center = Offset(cx, coinCy)
                    )
                    drawCircle(Color(0xFF7C3A16), r, Offset(cx, coinCy), style = Stroke(2.dp.toPx()))
                    drawCircle(Color(0xFF9A4E24).copy(alpha = 0.65f), r * 0.80f, Offset(cx, coinCy), style = Stroke(1.2.dp.toPx()))
                }
                else -> {
                    // Brushed silver 5p / 10p coin
                    drawCircle(
                        brush = Brush.linearGradient(
                            colors = listOf(Color.White, Color(0xFFCBD5E1), Color(0xFF64748B)),
                            start = Offset(cx - r, coinCy - r),
                            end = Offset(cx + r, coinCy + r)
                        ),
                        radius = r,
                        center = Offset(cx, coinCy)
                    )
                    drawCircle(Color(0xFFE2E8F0).copy(alpha = 0.72f), r * 0.80f, Offset(cx, coinCy))
                    drawCircle(Color(0xFF475569), r, Offset(cx, coinCy), style = Stroke(2.dp.toPx()))
                    drawCircle(Color(0xFF94A3B8), r * 0.80f, Offset(cx, coinCy), style = Stroke(1.1.dp.toPx()))
                }
            }

            // Subtle animated metallic shine glint
            val glintAlpha = (0.25f + 0.30f * sin(pondPhase * 1.4f + i * 1.2f)).coerceIn(0f, 0.55f)
            drawArc(
                color = Color.White.copy(alpha = glintAlpha),
                startAngle = 205f,
                sweepAngle = 55f,
                useCenter = false,
                topLeft = Offset(cx - r * 0.76f, coinCy - r * 0.76f),
                size = Size(r * 1.52f, r * 1.52f),
                style = Stroke(2.2.dp.toPx(), cap = StrokeCap.Round)
            )

            drawTextCentered(
                text = label,
                x = cx,
                y = coinCy,
                textSizePx = r * 0.58f,
                colorInt = InkCharcoal.toArgbInt()
            )
        }
    }

    private fun DrawScope.drawUkBanknote(
        pounds: Int,
        left: Float,
        top: Float,
        width: Float,
        height: Float,
        pondPhase: Float,
        index: Int
    ) {
        val corner = CornerRadius(8.dp.toPx())
        // Authentic Bank of England polymer note colours
        val (lightTone, midTone, deepTone, borderTone) = when (pounds) {
            5 -> QuadColors(Color(0xFFCCFBF1), Color(0xFF2DD4BF), Color(0xFF0F766E), Color(0xFF115E59))
            10 -> QuadColors(Color(0xFFFFEDD5), Color(0xFFFB923C), Color(0xFFC2410C), Color(0xFF9A3412))
            20 -> QuadColors(Color(0xFFF3E8FF), Color(0xFFA855F7), Color(0xFF6B21A8), Color(0xFF581C87))
            else -> QuadColors(Color(0xFFFFE4E6), Color(0xFFFB7185), Color(0xFFBE123C), Color(0xFF881337))
        }

        // Soft cast shadow
        drawRoundRect(
            color = InkCharcoal.copy(alpha = 0.16f),
            topLeft = Offset(left + 2.dp.toPx(), top + 3.5.dp.toPx()),
            size = Size(width, height),
            cornerRadius = corner
        )

        // Polymer note gradient body
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(lightTone, midTone, deepTone),
                start = Offset(left, top),
                end = Offset(left + width, top + height)
            ),
            topLeft = Offset(left, top),
            size = Size(width, height),
            cornerRadius = corner
        )

        // Inner decorative guilloché frame
        val inset = 4.dp.toPx()
        drawRoundRect(
            color = Color.White.copy(alpha = 0.36f),
            topLeft = Offset(left + inset, top + inset),
            size = Size((width - inset * 2).coerceAtLeast(1f), (height - inset * 2).coerceAtLeast(1f)),
            cornerRadius = CornerRadius(5.dp.toPx()),
            style = Stroke(1.2.dp.toPx())
        )

        // Clear polymer security window strip on the right with metallic shimmer
        val foilW = width * 0.16f
        val foilX = left + width - foilW - inset * 1.6f
        val shimmer = (0.32f + 0.20f * sin(pondPhase * 1.5f + index * 1.4f)).coerceIn(0.15f, 0.6f)
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = shimmer + 0.15f),
                    FrogGold.copy(alpha = shimmer),
                    Color.White.copy(alpha = shimmer + 0.1f)
                ),
                startY = top + inset,
                endY = top + height - inset
            ),
            topLeft = Offset(foilX, top + inset * 1.2f),
            size = Size(foilW, (height - inset * 2.4f).coerceAtLeast(1f)),
            cornerRadius = CornerRadius(4.dp.toPx())
        )

        // Subtle circular watermark medallion behind main denomination
        val badgeCx = left + width * 0.44f
        val badgeCy = top + height * 0.52f
        drawCircle(
            color = Color.White.copy(alpha = 0.22f),
            radius = height * 0.34f,
            center = Offset(badgeCx, badgeCy)
        )

        // Outer crisp border
        drawRoundRect(
            color = borderTone,
            topLeft = Offset(left, top),
            size = Size(width, height),
            cornerRadius = corner,
            style = Stroke(1.8.dp.toPx())
        )

        val label = "£$pounds"
        // Top-left corner denomination badge
        drawTextCentered(
            text = label,
            x = left + width * 0.17f,
            y = top + height * 0.26f,
            textSizePx = (height * 0.24f).coerceIn(10.sp.toPx(), 13.sp.toPx()),
            colorInt = borderTone.toArgbInt()
        )

        // Bold central denomination value (high contrast white with crisp shadow)
        val mainSize = (height * 0.46f).coerceIn(16.sp.toPx(), 26.sp.toPx())
        drawTextCentered(
            text = label,
            x = badgeCx + 1.dp.toPx(),
            y = badgeCy + 1.dp.toPx(),
            textSizePx = mainSize,
            colorInt = borderTone.toArgbInt()
        )
        drawTextCentered(
            text = label,
            x = badgeCx,
            y = badgeCy,
            textSizePx = mainSize,
            colorInt = android.graphics.Color.WHITE
        )
    }

    private data class QuadColors(
        val light: Color,
        val mid: Color,
        val deep: Color,
        val border: Color
    )

    private fun buildPolygonPath(cx: Float, cy: Float, radius: Float, sides: Int): Path {
        val path = Path()
        for (s in 0 until sides) {
            val a = -PI / 2.0 + 2.0 * PI * s / sides
            val px = cx + (radius * cos(a)).toFloat()
            val py = cy + (radius * sin(a)).toFloat()
            if (s == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        path.close()
        return path
    }
}
