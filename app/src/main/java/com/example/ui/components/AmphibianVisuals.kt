package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.FrogGold
import com.example.ui.theme.LotusPink
import com.example.ui.theme.PondLilyBright
import com.example.ui.theme.PondMid
import com.example.ui.theme.SkyCerulean
import com.example.ui.theme.SproutEmerald
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Clean, subtle botanical amphibian backdrop for secondary and hub screens.
 * Paints soft sunlit/moonlit water caustics, delicate notched lily pads at corners,
 * and minimal water ripples without ever competing with foreground readability.
 */
@Composable
fun AmphibianPondBackdrop(
    modifier: Modifier = Modifier,
    accentTint: Color = SproutEmerald,
    warmHighlight: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.5f

    val bgBrush = Brush.verticalGradient(
        colors = if (isDark) {
            listOf(
                colorScheme.background,
                Color(0xFF0F231C),
                colorScheme.background
            )
        } else {
            listOf(
                if (warmHighlight) Color(0xFFFFF8E8) else colorScheme.primaryContainer.copy(alpha = 0.52f),
                colorScheme.background,
                colorScheme.secondaryContainer.copy(alpha = 0.34f)
            )
        }
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgBrush)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val padAlpha = if (isDark) 0.08f else 0.09f
            val rippleAlpha = if (isDark) 0.09f else 0.11f

            // Soft sunlit / moonlit water caustic wash in top-left
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        (if (warmHighlight) FrogGold else accentTint).copy(alpha = if (isDark) 0.12f else 0.13f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.16f, h * 0.08f),
                    radius = w * 0.62f
                ),
                radius = w * 0.62f,
                center = Offset(w * 0.16f, h * 0.08f)
            )

            // Secondary gentle lagoon caustic glow in lower-right
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        SkyCerulean.copy(alpha = if (isDark) 0.10f else 0.09f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.88f, h * 0.84f),
                    radius = w * 0.56f
                ),
                radius = w * 0.56f,
                center = Offset(w * 0.88f, h * 0.84f)
            )

            // Subtle notched lily pad silhouettes tucked cleanly near margins
            drawNotchedLilyPad(
                center = Offset(w * 0.06f, h * 0.24f),
                radius = w * 0.13f,
                notchAngleDeg = 22f,
                fill = accentTint.copy(alpha = padAlpha),
                veinColor = accentTint.copy(alpha = padAlpha * 1.4f)
            )
            drawNotchedLilyPad(
                center = Offset(w * 0.94f, h * 0.62f),
                radius = w * 0.16f,
                notchAngleDeg = 205f,
                fill = SproutEmerald.copy(alpha = padAlpha),
                veinColor = SproutEmerald.copy(alpha = padAlpha * 1.35f)
            )
            drawNotchedLilyPad(
                center = Offset(w * 0.10f, h * 0.88f),
                radius = w * 0.11f,
                notchAngleDeg = -35f,
                fill = SkyCerulean.copy(alpha = padAlpha * 0.85f),
                veinColor = SkyCerulean.copy(alpha = padAlpha * 1.15f)
            )

            // Delicate concentric water ripple rings
            drawOval(
                color = accentTint.copy(alpha = rippleAlpha),
                topLeft = Offset(w * 0.64f, h * 0.13f),
                size = Size(w * 0.42f, w * 0.16f),
                style = Stroke(width = 1.4.dp.toPx())
            )
            drawOval(
                color = accentTint.copy(alpha = rippleAlpha * 0.55f),
                topLeft = Offset(w * 0.58f, h * 0.11f),
                size = Size(w * 0.54f, w * 0.20f),
                style = Stroke(width = 1.dp.toPx())
            )

            // Minimalist lotus bud petal accent near lower right
            drawMiniLotusBloom(
                center = Offset(w * 0.90f, h * 0.92f),
                radius = 16.dp.toPx(),
                petalColor = LotusPink.copy(alpha = if (isDark) 0.14f else 0.18f),
                coreColor = FrogGold.copy(alpha = if (isDark) 0.18f else 0.24f)
            )
        }
        content()
    }
}

/**
 * Subtle botanical lily-pad watermark drawn behind a card's content.
 * Keeps cards crisp, editorial, and unmistakably amphibian-themed without clutter.
 */
fun Modifier.lilyPadCornerWatermark(
    tint: Color = SproutEmerald,
    alpha: Float = 0.065f,
    topRight: Boolean = true,
    scaleFraction: Float = 0.34f
): Modifier = this.drawBehind {
    val radius = (size.minDimension * scaleFraction).coerceIn(22.dp.toPx(), 64.dp.toPx())
    val cx = if (topRight) size.width - radius * 0.28f else radius * 0.28f
    val cy = if (topRight) radius * 0.26f else size.height - radius * 0.26f
    val notchDeg = if (topRight) 145f else -35f

    drawCircle(
        color = tint.copy(alpha = alpha * 0.65f),
        radius = radius * 1.24f,
        center = Offset(cx, cy),
        style = Stroke(width = 1.2.dp.toPx())
    )
    drawNotchedLilyPad(
        center = Offset(cx, cy),
        radius = radius,
        notchAngleDeg = notchDeg,
        fill = tint.copy(alpha = alpha),
        veinColor = tint.copy(alpha = alpha * 1.45f)
    )
}

/**
 * Botanical lily-pad podium with gentle animated water ripple rings beneath a Frog Avatar.
 */
@Composable
fun LilyPadStagePodium(
    modifier: Modifier = Modifier,
    padColor: Color = PondLilyBright,
    rippleColor: Color = SkyCerulean,
    animate: Boolean = true
) {
    val transition = rememberInfiniteTransition(label = "lily_podium_ripple")
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ripple_phase"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.62f

        // Expanding soft pond water ripple rings
        val phase = if (animate) pulse else 0.35f
        for (i in 0..1) {
            val p = (phase + i * 0.5f) % 1f
            val rx = w * (0.34f + p * 0.16f)
            val ry = h * (0.24f + p * 0.14f)
            drawOval(
                color = rippleColor.copy(alpha = (1f - p) * 0.30f),
                topLeft = Offset(cx - rx, cy - ry),
                size = Size(rx * 2f, ry * 2f),
                style = Stroke(width = 1.6.dp.toPx())
            )
        }

        // Soft cast water shadow
        drawOval(
            color = Color(0x22074E38),
            topLeft = Offset(cx - w * 0.34f, cy - h * 0.16f + 3.dp.toPx()),
            size = Size(w * 0.68f, h * 0.38f)
        )

        // Sculpted floating lily pad oval with V-notch
        val padW = w * 0.66f
        val padH = h * 0.36f
        drawOval(
            brush = Brush.verticalGradient(
                colors = listOf(padColor, PondMid),
                startY = cy - padH * 0.5f,
                endY = cy + padH * 0.5f
            ),
            topLeft = Offset(cx - padW * 0.5f, cy - padH * 0.5f),
            size = Size(padW, padH)
        )
        drawOval(
            color = Color.White.copy(alpha = 0.32f),
            topLeft = Offset(cx - padW * 0.44f, cy - padH * 0.40f),
            size = Size(padW * 0.88f, padH * 0.40f)
        )

        // Crisp V-notch wedge on right side of lily pad
        val notchPath = Path().apply {
            moveTo(cx + padW * 0.14f, cy)
            lineTo(cx + padW * 0.52f, cy - padH * 0.24f)
            lineTo(cx + padW * 0.52f, cy + padH * 0.10f)
            close()
        }
        drawPath(notchPath, color = rippleColor.copy(alpha = 0.28f))

        // Tiny blossom perched on left edge of lily pad
        drawMiniLotusBloom(
            center = Offset(cx - padW * 0.38f, cy - padH * 0.10f),
            radius = (h * 0.14f).coerceIn(5.dp.toPx(), 10.dp.toPx()),
            petalColor = LotusPink,
            coreColor = FrogGold
        )
    }
}

/**
 * Sleek botanical progress bar with glossy dewdrop highlight and smooth animated progress.
 */
@Composable
fun WaterRippleProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    fillColor: Color = SproutEmerald,
    secondaryFillColor: Color = PondLilyBright,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    height: Dp = 11.dp
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        label = "water_ripple_progress"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(50))
            .background(trackColor)
    ) {
        if (animatedProgress > 0.005f) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedProgress.coerceAtLeast(0.04f))
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(fillColor, secondaryFillColor)
                        )
                    )
            ) {
                // Glossy top dewdrop sheen
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(height * 0.38f)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.36f),
                                    Color.Transparent
                                )
                            )
                        )
                )
            }
        }
    }
}

/**
 * Clean minimal notched lily-pad emblem icon for headers, badges, and dividers.
 */
@Composable
fun LilyPadEmblemIcon(
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    tint: Color = SproutEmerald,
    showBloom: Boolean = false
) {
    Canvas(modifier = modifier.size(size)) {
        val r = this.size.minDimension * 0.44f
        val c = Offset(this.size.width * 0.5f, this.size.height * 0.5f)
        drawNotchedLilyPad(
            center = c,
            radius = r,
            notchAngleDeg = -32f,
            fill = tint,
            veinColor = Color.White.copy(alpha = 0.42f)
        )
        if (showBloom) {
            drawMiniLotusBloom(
                center = Offset(c.x - r * 0.25f, c.y - r * 0.15f),
                radius = r * 0.36f,
                petalColor = LotusPink,
                coreColor = FrogGold
            )
        }
    }
}

/**
 * Editorial amphibian section header with a crisp mini lily-pad emblem.
 */
@Composable
fun AmphibianSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    accent: Color = SproutEmerald,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            LilyPadEmblemIcon(size = 18.dp, tint = accent, showBloom = true)
            androidx.compose.foundation.layout.Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        trailing?.invoke()
    }
}

/**
 * Clean botanical divider with a centered tiny notched lily pad.
 */
@Composable
fun LilyPadDivider(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.outlineVariant,
    emblemColor: Color = SproutEmerald.copy(alpha = 0.65f)
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(color)
        )
        LilyPadEmblemIcon(size = 14.dp, tint = emblemColor)
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(color)
        )
    }
}

internal fun DrawScope.drawNotchedLilyPad(
    center: Offset,
    radius: Float,
    notchAngleDeg: Float,
    fill: Color,
    veinColor: Color
) {
    val notchHalfAngle = 20f
    val startAngle = notchAngleDeg + notchHalfAngle
    val sweepAngle = 360f - notchHalfAngle * 2f
    val rect = Rect(center = center, radius = radius)

    val path = Path().apply {
        moveTo(center.x, center.y)
        arcTo(rect, startAngle, sweepAngle, forceMoveTo = false)
        close()
    }
    drawPath(path = path, color = fill)

    // Delicate radial leaf veins
    val veinAngles = listOf(70f, 130f, 190f, 250f, 300f)
    veinAngles.forEach { offsetDeg ->
        val rad = ((notchAngleDeg + offsetDeg) * PI / 180.0)
        val end = Offset(
            x = center.x + (cos(rad) * radius * 0.72f).toFloat(),
            y = center.y + (sin(rad) * radius * 0.72f).toFloat()
        )
        drawLine(
            color = veinColor,
            start = center,
            end = end,
            strokeWidth = (radius * 0.045f).coerceIn(1f, 3f),
            cap = StrokeCap.Round
        )
    }
}

/**
 * Draws a natural perspective-foreshortened horizontal lily pad floating flat on water,
 * complete with submerged shadow, 3D underside rim, elliptical V-notch, leaf veins, and rim highlight.
 */
internal fun DrawScope.drawFloatingLilyPad(
    center: Offset,
    radiusX: Float,
    radiusY: Float,
    notchAngleDeg: Float = 20f,
    topColor: Color = Color(0xFF4ADE80),
    bottomColor: Color = Color(0xFF16A34A),
    rimColor: Color = Color(0xFF15803D),
    veinColor: Color = Color(0xFFBBF7D0),
    shadowAlpha: Float = 0.22f
) {
    val notchHalfAngle = 16f
    val startAngle = notchAngleDeg + notchHalfAngle
    val sweepAngle = 360f - notchHalfAngle * 2f
    val thicknessPx = (radiusY * 0.16f).coerceIn(2.dp.toPx(), 5.5.dp.toPx())

    fun padPath(cy: Float, rx: Float, ry: Float): Path {
        val rect = Rect(
            left = center.x - rx,
            top = cy - ry,
            right = center.x + rx,
            bottom = cy + ry
        )
        return Path().apply {
            moveTo(center.x, cy)
            arcTo(rect, startAngle, sweepAngle, forceMoveTo = false)
            close()
        }
    }

    // 1. Soft submerged pond shadow
    drawPath(
        path = padPath(center.y + thicknessPx * 1.9f, radiusX * 1.03f, radiusY * 1.04f),
        color = Color(0xFF063A2B).copy(alpha = shadowAlpha)
    )

    // 2. 3D underside leaf rim thickness
    drawPath(
        path = padPath(center.y + thicknessPx, radiusX, radiusY),
        color = rimColor
    )

    // 3. Main lush horizontal leaf top surface with radial/vertical botanical shading
    val mainPath = padPath(center.y, radiusX, radiusY)
    drawPath(
        path = mainPath,
        brush = Brush.verticalGradient(
            colors = listOf(topColor, bottomColor),
            startY = center.y - radiusY,
            endY = center.y + radiusY
        )
    )

    // 4. Subtle glossy sunlit patch on upper-left quadrant
    drawOval(
        color = Color.White.copy(alpha = 0.22f),
        topLeft = Offset(center.x - radiusX * 0.62f, center.y - radiusY * 0.72f),
        size = Size(radiusX * 0.92f, radiusY * 0.62f)
    )

    // 5. Perspective-foreshortened radial leaf veins radiating from stem center
    val veinOffsets = listOf(58f, 108f, 158f, 206f, 256f, 306f)
    veinOffsets.forEach { offsetDeg ->
        val rad = (notchAngleDeg + offsetDeg) * PI / 180.0
        val end = Offset(
            x = center.x + (cos(rad) * radiusX * 0.80f).toFloat(),
            y = center.y + (sin(rad) * radiusY * 0.78f).toFloat()
        )
        drawLine(
            color = veinColor.copy(alpha = 0.42f),
            start = center,
            end = end,
            strokeWidth = (radiusY * 0.055f).coerceIn(1.dp.toPx(), 2.2.dp.toPx()),
            cap = StrokeCap.Round
        )
    }

    // 6. Crisp botanical leaf outline
    drawPath(
        path = mainPath,
        color = rimColor.copy(alpha = 0.55f),
        style = Stroke(width = 1.4.dp.toPx())
    )

    // Tiny stem dimple at center of pad
    drawOval(
        color = rimColor.copy(alpha = 0.35f),
        topLeft = Offset(center.x - radiusX * 0.06f, center.y - radiusY * 0.08f),
        size = Size(radiusX * 0.12f, radiusY * 0.16f)
    )
}

internal fun DrawScope.drawMiniLotusBloom(
    center: Offset,
    radius: Float,
    petalColor: Color,
    coreColor: Color
) {
    val petalCount = 6
    for (i in 0 until petalCount) {
        val angle = (i * 60.0 - 90.0) * PI / 180.0
        val px = center.x + (cos(angle) * radius * 0.56f).toFloat()
        val py = center.y + (sin(angle) * radius * 0.56f).toFloat()
        drawCircle(
            color = petalColor,
            radius = radius * 0.44f,
            center = Offset(px, py)
        )
    }
    drawCircle(
        color = coreColor,
        radius = radius * 0.30f,
        center = center
    )
}

internal fun DrawScope.drawTactilePondKeycap(
    topColor: Color,
    bottomLipColor: Color,
    borderColor: Color,
    cornerRadiusPx: Float,
    lipDepthPx: Float
) {
    // Bottom 3D lip
    drawRoundRect(
        color = bottomLipColor,
        topLeft = Offset(0f, lipDepthPx),
        size = Size(size.width, size.height - lipDepthPx),
        cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx)
    )
    // Main smooth top face
    drawRoundRect(
        color = topColor,
        topLeft = Offset.Zero,
        size = Size(size.width, size.height - lipDepthPx),
        cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx)
    )
    // Crisp subtle top sheen
    drawRoundRect(
        color = Color.White.copy(alpha = 0.24f),
        topLeft = Offset(2.dp.toPx(), 2.dp.toPx()),
        size = Size(size.width - 4.dp.toPx(), (size.height - lipDepthPx) * 0.34f),
        cornerRadius = CornerRadius(cornerRadiusPx * 0.8f, cornerRadiusPx * 0.8f)
    )
    // Clean outline
    drawRoundRect(
        color = borderColor,
        topLeft = Offset(0.5.dp.toPx(), 0.5.dp.toPx()),
        size = Size(size.width - 1.dp.toPx(), size.height - lipDepthPx - 1.dp.toPx()),
        cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx),
        style = Stroke(width = 1.2.dp.toPx())
    )
}
