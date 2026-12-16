package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.FrogGold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Illustrated Mystery Pond Shop emblem — a vibrant pondside stall with striped emerald-and-cream
 * awning, warm timber shopfront, sparkling mystery display window, and golden star crest.
 * Renders crisply at both compact header sizes (42dp) and milestone hero sizes (92dp) in light and dark themes.
 */
@Composable
fun MysteryPondShopBadge(
    size: Dp = 88.dp,
    circular: Boolean = true,
    contentDescriptionText: String? = "Mystery Pond Shop",
    modifier: Modifier = Modifier
) {
    val shape: Shape = if (circular) CircleShape else RoundedCornerShape(14.dp)
    val borderWidth = if (size >= 64.dp) 3.dp else 1.8.dp

    Surface(
        shape = shape,
        color = Color(0xFF0E6E52),
        border = BorderStroke(borderWidth, FrogGold),
        shadowElevation = if (size >= 64.dp) 6.dp else 2.dp,
        modifier = modifier
            .size(size)
            .let { base ->
                if (contentDescriptionText != null) {
                    base.semantics { contentDescription = contentDescriptionText }
                } else {
                    base
                }
            }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val s = min(this.size.width, this.size.height)
                val cx = this.size.width / 2f
                val cy = this.size.height / 2f

                // Sunlit pond-sky backdrop gradient
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF159782),
                            Color(0xFF0C5B47)
                        )
                    )
                )

                // Soft glowing aura behind the shop
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFFE57F).copy(alpha = 0.42f),
                            Color.Transparent
                        ),
                        center = Offset(cx, cy * 0.92f),
                        radius = s * 0.46f
                    ),
                    radius = s * 0.46f,
                    center = Offset(cx, cy * 0.92f)
                )

                // Lily pad base beneath the shop stall
                drawOval(
                    color = Color(0xFF39C679),
                    topLeft = Offset(cx - s * 0.36f, cy + s * 0.20f),
                    size = Size(s * 0.72f, s * 0.16f)
                )
                drawOval(
                    color = Color(0xFF126B3F),
                    topLeft = Offset(cx - s * 0.36f, cy + s * 0.20f),
                    size = Size(s * 0.72f, s * 0.16f),
                    style = Stroke(width = s * 0.022f)
                )

                val outlineColor = Color(0xFF3B2209)
                val strokeW = s * 0.026f

                // Warm honey-wood shopfront body
                val bodyW = s * 0.50f
                val bodyH = s * 0.30f
                val bodyLeft = cx - bodyW / 2f
                val bodyTop = cy - s * 0.02f
                drawRoundRect(
                    color = Color(0xFFFDE6B5),
                    topLeft = Offset(bodyLeft, bodyTop),
                    size = Size(bodyW, bodyH),
                    cornerRadius = CornerRadius(s * 0.04f, s * 0.04f)
                )
                drawRoundRect(
                    color = outlineColor,
                    topLeft = Offset(bodyLeft, bodyTop),
                    size = Size(bodyW, bodyH),
                    cornerRadius = CornerRadius(s * 0.04f, s * 0.04f),
                    style = Stroke(width = strokeW)
                )

                // Wooden shop counter sill along the bottom
                val counterH = s * 0.085f
                drawRoundRect(
                    color = Color(0xFFD98A3A),
                    topLeft = Offset(bodyLeft - s * 0.03f, bodyTop + bodyH - counterH),
                    size = Size(bodyW + s * 0.06f, counterH),
                    cornerRadius = CornerRadius(s * 0.03f, s * 0.03f)
                )
                drawRoundRect(
                    color = outlineColor,
                    topLeft = Offset(bodyLeft - s * 0.03f, bodyTop + bodyH - counterH),
                    size = Size(bodyW + s * 0.06f, counterH),
                    cornerRadius = CornerRadius(s * 0.03f, s * 0.03f),
                    style = Stroke(width = strokeW * 0.85f)
                )

                // Shop display window (deep twilight blue with sparkling mystery gift)
                val winW = s * 0.22f
                val winH = s * 0.16f
                val winLeft = cx - winW / 2f
                val winTop = bodyTop + s * 0.045f
                drawRoundRect(
                    color = Color(0xFF1D4E89),
                    topLeft = Offset(winLeft, winTop),
                    size = Size(winW, winH),
                    cornerRadius = CornerRadius(s * 0.04f, s * 0.04f)
                )
                drawRoundRect(
                    color = outlineColor,
                    topLeft = Offset(winLeft, winTop),
                    size = Size(winW, winH),
                    cornerRadius = CornerRadius(s * 0.04f, s * 0.04f),
                    style = Stroke(width = strokeW * 0.8f)
                )

                // Little golden sparkle star inside window
                drawShopStar(
                    cx = cx,
                    cy = winTop + winH * 0.52f,
                    outerR = s * 0.052f,
                    fill = Color(0xFFFFD84D),
                    stroke = Color(0xFF9C5E00),
                    strokeWidth = s * 0.014f
                )

                // Striped scalloped boutique awning (5 bold stripes)
                val awningTop = cy - s * 0.21f
                val awningBottom = cy + s * 0.015f
                val awningTopW = s * 0.50f
                val awningBotW = s * 0.62f
                val stripeCount = 5
                val stripeColors = listOf(
                    Color(0xFFE85D54), // playful coral-red
                    Color(0xFFFFF8E8), // warm cream
                    Color(0xFF28B463), // froggy emerald
                    Color(0xFFFFF8E8), // warm cream
                    Color(0xFFE85D54)  // playful coral-red
                )

                for (i in 0 until stripeCount) {
                    val t0 = i.toFloat() / stripeCount
                    val t1 = (i + 1).toFloat() / stripeCount
                    val xTop0 = cx - awningTopW / 2f + awningTopW * t0
                    val xTop1 = cx - awningTopW / 2f + awningTopW * t1
                    val xBot0 = cx - awningBotW / 2f + awningBotW * t0
                    val xBot1 = cx - awningBotW / 2f + awningBotW * t1

                    val stripePath = Path().apply {
                        moveTo(xTop0, awningTop)
                        lineTo(xTop1, awningTop)
                        lineTo(xBot1, awningBottom)
                        lineTo(xBot0, awningBottom)
                        close()
                    }
                    drawPath(stripePath, color = stripeColors[i])

                    // Rounded scallop drop at bottom of each stripe
                    val scallopCx = (xBot0 + xBot1) / 2f
                    val scallopR = (xBot1 - xBot0) / 2f
                    drawCircle(
                        color = stripeColors[i],
                        radius = scallopR,
                        center = Offset(scallopCx, awningBottom)
                    )
                }

                // Crisp outline around awning trapezoid
                val awningOutline = Path().apply {
                    moveTo(cx - awningTopW / 2f, awningTop)
                    lineTo(cx + awningTopW / 2f, awningTop)
                    lineTo(cx + awningBotW / 2f, awningBottom)
                    lineTo(cx - awningBotW / 2f, awningBottom)
                    close()
                }
                drawPath(
                    path = awningOutline,
                    color = outlineColor,
                    style = Stroke(width = strokeW, join = StrokeJoin.Round, cap = StrokeCap.Round)
                )

                // Golden star crest sitting proudly on the shop roof
                drawShopStar(
                    cx = cx,
                    cy = awningTop - s * 0.085f,
                    outerR = s * 0.115f,
                    fill = Color(0xFFFFCA3A),
                    stroke = Color(0xFF7A4500),
                    strokeWidth = s * 0.020f
                )

                // Bright sparkle dots flanking the roof crest
                drawCircle(
                    color = Color(0xFFFFF6CC),
                    radius = s * 0.022f,
                    center = Offset(cx - s * 0.24f, awningTop - s * 0.06f)
                )
                drawCircle(
                    color = Color(0xFFFFF6CC),
                    radius = s * 0.018f,
                    center = Offset(cx + s * 0.25f, awningTop - s * 0.09f)
                )
            }
        }
    }
}

private fun DrawScope.drawShopStar(
    cx: Float,
    cy: Float,
    outerR: Float,
    fill: Color,
    stroke: Color,
    strokeWidth: Float
) {
    val innerR = outerR * 0.46f
    val path = Path().apply {
        for (i in 0 until 10) {
            val angle = (-90.0 + i * 36.0) * PI / 180.0
            val r = if (i % 2 == 0) outerR else innerR
            val px = cx + (cos(angle) * r).toFloat()
            val py = cy + (sin(angle) * r).toFloat()
            if (i == 0) moveTo(px, py) else lineTo(px, py)
        }
        close()
    }
    drawPath(path, color = fill)
    drawPath(
        path = path,
        color = stroke,
        style = Stroke(width = strokeWidth, join = StrokeJoin.Round)
    )
}
