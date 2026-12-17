package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.gamification.FrogStamp
import com.example.domain.gamification.StampRarity
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Renders an authentic, collectible naturalist postage-style Frog Stamp with perforated edges,
 * engraved double-line framing, postage denomination badge, vintage wavy cancellation postmark,
 * realistic 3D amphibian artwork, and rarity-scaled metallic/holographic foil effects.
 */
@Composable
fun FrogStampArtwork(
    stamp: FrogStamp,
    collected: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 116.dp,
    duplicateCount: Int = 1,
    animateEffects: Boolean = true
) {
    val isShinyFoil = collected && duplicateCount >= 2
    val shouldAnimate = animateEffects && collected && (stamp.rarity != StampRarity.COMMON || isShinyFoil)

    val shimmerState: State<Float>? = if (shouldAnimate) {
        val transition = rememberInfiniteTransition(label = "stamp_shimmer_${stamp.id}")
        transition.animateFloat(
            initialValue = -0.4f,
            targetValue = 1.4f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = when (stamp.rarity) {
                        StampRarity.MYTHIC -> 2000
                        StampRarity.EPIC -> 2500
                        else -> 3200
                    },
                    easing = LinearEasing
                ),
                repeatMode = RepeatMode.Restart
            ),
            label = "shimmer"
        )
    } else {
        null
    }

    val pulseState: State<Float>? = if (shouldAnimate && (stamp.rarity == StampRarity.EPIC || stamp.rarity == StampRarity.MYTHIC)) {
        val transition = rememberInfiniteTransition(label = "stamp_pulse_${stamp.id}")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(2800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "pulse"
        )
    } else {
        null
    }

    val desc = if (collected) {
        "${stamp.name}, ${stamp.rarity.label} frog stamp"
    } else {
        "Uncollected ${stamp.rarity.label} frog stamp number ${stamp.number}"
    }

    Box(
        modifier = modifier
            .size(width = size, height = size * 1.16f)
            .semantics { contentDescription = desc },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val shimmerProgress = shimmerState?.value ?: -1f
            val pulsePhase = pulseState?.value ?: 0f
            val w = this.size.width
            val h = this.size.height
            val pad = w * 0.042f
            val perfR = w * 0.035f

            // Realistic lifted paper drop shadow
            drawRoundRect(
                color = Color.Black.copy(alpha = if (collected) 0.18f else 0.07f),
                topLeft = Offset(pad + 2.dp.toPx(), pad + 3.dp.toPx()),
                size = Size(w - pad * 2f, h - pad * 2f),
                cornerRadius = CornerRadius(5.dp.toPx())
            )

            // Authentic postage paper stock scaled by rarity
            val paperBrush = when {
                !collected -> Brush.verticalGradient(listOf(Color(0xFFEDF0EB), Color(0xFFDFE6DC)))
                stamp.rarity == StampRarity.MYTHIC -> Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFFFF6C7),
                        Color(0xFFFFCA3A),
                        Color(0xFFFF85A2),
                        Color(0xFF7B61FF),
                        Color(0xFF56CFE1),
                        Color(0xFFFFE66D)
                    ),
                    start = Offset(w * (shimmerProgress - 0.5f), 0f),
                    end = Offset(w * (shimmerProgress + 0.8f), h)
                )
                stamp.rarity == StampRarity.EPIC -> Brush.linearGradient(
                    colors = listOf(Color(0xFFF9F4FF), Color(0xFFDFCEFF), Color(0xFFFFEBA8)),
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
                )
                stamp.rarity == StampRarity.RARE -> Brush.linearGradient(
                    colors = listOf(Color(0xFFECFBFF), Color(0xFFC5F0FF), Color(0xFFE7FFF7)),
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
                )
                else -> Brush.verticalGradient(listOf(Color(0xFFFFFCF3), Color(0xFFF5EFE0)))
            }

            // Perforated postage stamp body
            val stampPath = buildPerforatedStampPath(w, h, pad, perfR)
            drawPath(stampPath, brush = paperBrush)
            drawPath(
                path = stampPath,
                color = if (collected) Color(stamp.rarity.borderHex) else Color(0xFFB5C4B9),
                style = Stroke(width = if (stamp.rarity == StampRarity.MYTHIC && collected) 2.0.dp.toPx() else 1.2.dp.toPx())
            )

            // Inner artwork plate frame
            val frameLeft = pad + w * 0.082f
            val frameTop = pad + h * 0.078f
            val frameW = w - (frameLeft * 2f)
            val frameH = h - (frameTop * 2f) - h * 0.085f

            if (!collected) {
                drawLockedStampInner(frameLeft, frameTop, frameW, frameH, stamp.rarity)
            } else {
                clipRect(frameLeft, frameTop, frameLeft + frameW, frameTop + frameH) {
                    drawRealisticStampBackdrop(stamp.backdrop, frameLeft, frameTop, frameW, frameH)
                    drawRealisticStampFrog(stamp, frameLeft, frameTop, frameW, frameH)

                    // Subtle botanical plate vignette around edges for painterly realism
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.Transparent, Color.Transparent, Color(0x280D1B14)),
                            center = Offset(frameLeft + frameW * 0.5f, frameTop + frameH * 0.5f),
                            radius = frameW * 0.85f
                        ),
                        topLeft = Offset(frameLeft, frameTop),
                        size = Size(frameW, frameH)
                    )

                    // Metallic / holographic rarity foil sheen sweep
                    if (shimmerProgress in -0.35f..1.35f) {
                        val sweepX = frameLeft + frameW * shimmerProgress
                        val sheenColors = when {
                            stamp.rarity == StampRarity.MYTHIC -> listOf(
                                Color.Transparent,
                                Color(0x55FF85A2),
                                Color(0x77FFF8DC),
                                Color(0x5556CFE1),
                                Color.Transparent
                            )
                            stamp.rarity == StampRarity.EPIC || isShinyFoil -> listOf(
                                Color.Transparent,
                                Color(0x55FFE680),
                                Color(0x66FFFFFF),
                                Color.Transparent
                            )
                            else -> listOf(
                                Color.Transparent,
                                Color(0x48FFFFFF),
                                Color.Transparent
                            )
                        }
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = sheenColors,
                                start = Offset(sweepX - frameW * 0.35f, frameTop),
                                end = Offset(sweepX + frameW * 0.35f, frameTop + frameH)
                            ),
                            topLeft = Offset(frameLeft, frameTop),
                            size = Size(frameW, frameH)
                        )
                    }
                }

                // Double engraved postage border (outer bold + inner fine filigree hairline)
                val innerStroke = when (stamp.rarity) {
                    StampRarity.MYTHIC -> 2.2.dp.toPx()
                    StampRarity.EPIC -> 1.8.dp.toPx()
                    StampRarity.RARE -> 1.4.dp.toPx()
                    StampRarity.COMMON -> 1.1.dp.toPx()
                }
                drawRoundRect(
                    color = Color(stamp.rarity.borderHex),
                    topLeft = Offset(frameLeft, frameTop),
                    size = Size(frameW, frameH),
                    cornerRadius = CornerRadius(3.5.dp.toPx()),
                    style = Stroke(width = innerStroke)
                )
                val inset = 2.4.dp.toPx()
                drawRoundRect(
                    color = Color.White.copy(alpha = if (stamp.rarity == StampRarity.MYTHIC) 0.58f else 0.34f),
                    topLeft = Offset(frameLeft + inset, frameTop + inset),
                    size = Size(frameW - inset * 2f, frameH - inset * 2f),
                    cornerRadius = CornerRadius(2.dp.toPx()),
                    style = Stroke(width = 0.75.dp.toPx())
                )

                // Vintage postage cancellation mark (double ring + wavy postal ink lines)
                val pmCenter = Offset(frameLeft + frameW * 0.21f, frameTop + frameH * 0.20f)
                val inkAlpha = if (stamp.rarity == StampRarity.MYTHIC) 0.16f else 0.14f
                val pmInk = Color(0xFF14241C).copy(alpha = inkAlpha)
                drawCircle(pmInk, frameW * 0.15f, pmCenter, style = Stroke(0.9.dp.toPx()))
                drawCircle(pmInk, frameW * 0.11f, pmCenter, style = Stroke(0.6.dp.toPx()))
                for (waveIdx in 0..2) {
                    val wy = pmCenter.y - frameH * 0.045f + waveIdx * frameH * 0.045f
                    val wavePath = Path().apply {
                        moveTo(pmCenter.x + frameW * 0.15f, wy)
                        quadraticTo(pmCenter.x + frameW * 0.23f, wy - frameH * 0.02f, pmCenter.x + frameW * 0.30f, wy)
                        quadraticTo(pmCenter.x + frameW * 0.37f, wy + frameH * 0.02f, pmCenter.x + frameW * 0.44f, wy)
                    }
                    drawPath(wavePath, pmInk, style = Stroke(0.8.dp.toPx(), cap = StrokeCap.Round))
                }

                // Rarity embellishments (rosettes, faceted gems, mythic royal wax seal)
                when (stamp.rarity) {
                    StampRarity.COMMON -> {
                        // Delicate botanical corner pips
                        drawCircle(Color(stamp.rarity.borderHex).copy(alpha = 0.75f), 2.dp.toPx(), Offset(frameLeft + 5.dp.toPx(), frameTop + 5.dp.toPx()))
                        drawCircle(Color(stamp.rarity.borderHex).copy(alpha = 0.75f), 2.dp.toPx(), Offset(frameLeft + frameW - 5.dp.toPx(), frameTop + 5.dp.toPx()))
                    }
                    StampRarity.RARE -> {
                        drawStampTinyStar(Offset(frameLeft + frameW - 7.dp.toPx(), frameTop + 7.dp.toPx()), 4.5.dp.toPx(), Color(0xFF168AAD))
                        drawStampMiniDiamond(Offset(frameLeft + 7.dp.toPx(), frameTop + frameH - 7.dp.toPx()), 3.5.dp.toPx(), Color(0xFF56CFE1))
                    }
                    StampRarity.EPIC -> {
                        val twinkle = 0.72f + 0.28f * sin(pulsePhase)
                        drawStampMiniDiamond(Offset(frameLeft + 8.dp.toPx(), frameTop + 8.dp.toPx()), 5.dp.toPx() * twinkle, Color(0xFFFFCA3A))
                        drawStampMiniDiamond(Offset(frameLeft + frameW - 8.dp.toPx(), frameTop + 8.dp.toPx()), 5.dp.toPx() * twinkle, Color(0xFF7B61FF))
                        drawStampTinyStar(Offset(frameLeft + frameW - 8.dp.toPx(), frameTop + frameH - 8.dp.toPx()), 5.dp.toPx(), Color(0xFFFFCA3A))
                    }
                    StampRarity.MYTHIC -> {
                        val twinkleA = 0.72f + 0.28f * sin(pulsePhase)
                        val twinkleB = 0.72f + 0.28f * cos(pulsePhase)
                        drawStampTinyStar(Offset(frameLeft + 8.dp.toPx(), frameTop + 8.dp.toPx()), 5.8.dp.toPx() * twinkleA, Color(0xFFFFE66D))
                        drawStampTinyStar(Offset(frameLeft + frameW - 8.dp.toPx(), frameTop + 8.dp.toPx()), 5.8.dp.toPx() * twinkleB, Color(0xFFFF85A2))
                        // Embossed royal crimson-and-gold wax seal at bottom-right corner
                        val sealCenter = Offset(frameLeft + frameW - 9.dp.toPx(), frameTop + frameH - 8.dp.toPx())
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFFFF7A6B), Color(0xFFD62828), Color(0xFF8B1A1A)),
                                center = Offset(sealCenter.x - 2.dp.toPx(), sealCenter.y - 2.dp.toPx()),
                                radius = 9.dp.toPx()
                            ),
                            radius = 8.2.dp.toPx(),
                            center = sealCenter
                        )
                        drawCircle(Color(0xFFFFCA3A), 8.2.dp.toPx(), sealCenter, style = Stroke(1.5.dp.toPx()))
                        drawStampTinyStar(sealCenter, 4.3.dp.toPx(), Color(0xFFFFF8DC))
                    }
                }
            }
        }

        // Postage denomination corner stamp (authentic philatelic touch when large enough)
        if (collected && size >= 84.dp) {
            val denom = when (stamp.rarity) {
                StampRarity.COMMON -> "5c"
                StampRarity.RARE -> "15c"
                StampRarity.EPIC -> "50c"
                StampRarity.MYTHIC -> "100c"
            }
            Surface(
                shape = RoundedCornerShape(4.dp),
                color = Color(0xFFFFFCF3).copy(alpha = 0.88f),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = size * 0.14f, top = size * 0.14f)
            ) {
                Text(
                    text = denom,
                    fontSize = (size.value * 0.068f).coerceIn(7f, 10.5f).sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(stamp.rarity.badgeTextHex),
                    modifier = Modifier.padding(horizontal = 3.dp, vertical = 0.5.dp)
                )
            }
        }

        // Bottom stamp number / postage denomination strip
        val numberText = "#${stamp.number.toString().padStart(2, '0')}"
        Text(
            text = if (collected) "$numberText • ${stamp.rarity.label.uppercase()}" else "$numberText • ???",
            fontSize = (size.value * 0.075f).coerceIn(7.5f, 12f).sp,
            fontWeight = FontWeight.ExtraBold,
            color = if (collected) Color(stamp.rarity.badgeTextHex) else Color(0xFF74877B),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = size * 0.062f)
        )

        // Shiny foil duplicate badge if player found 2+ of this stamp
        if (isShinyFoil) {
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xFFFFCA3A),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 4.dp, end = 4.dp)
            ) {
                Text(
                    text = "★×$duplicateCount",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF4A2E00),
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                )
            }
        }
    }
}

private fun buildPerforatedStampPath(w: Float, h: Float, pad: Float, r: Float): Path {
    val path = Path()
    val left = pad
    val top = pad
    val right = w - pad
    val bottom = h - pad
    val step = r * 2.55f

    path.moveTo(left, top)
    // Top edge scallops
    var x = left + step * 0.55f
    while (x + r < right - r * 0.5f) {
        path.lineTo(x - r, top)
        path.quadraticTo(x, top + r * 0.95f, x + r, top)
        x += step
    }
    path.lineTo(right, top)

    // Right edge scallops
    var y = top + step * 0.55f
    while (y + r < bottom - r * 0.5f) {
        path.lineTo(right, y - r)
        path.quadraticTo(right - r * 0.95f, y, right, y + r)
        y += step
    }
    path.lineTo(right, bottom)

    // Bottom edge scallops
    x = right - step * 0.55f
    while (x - r > left + r * 0.5f) {
        path.lineTo(x + r, bottom)
        path.quadraticTo(x, bottom - r * 0.95f, x - r, bottom)
        x -= step
    }
    path.lineTo(left, bottom)

    // Left edge scallops
    y = bottom - step * 0.55f
    while (y - r > top + r * 0.5f) {
        path.lineTo(left, y + r)
        path.quadraticTo(left + r * 0.95f, y, left, y - r)
        y -= step
    }
    path.close()
    return path
}

private fun DrawScope.drawLockedStampInner(
    left: Float,
    top: Float,
    w: Float,
    h: Float,
    rarity: StampRarity
) {
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFE3EBE5), Color(0xFFD2DFD6))),
        topLeft = Offset(left, top),
        size = Size(w, h),
        cornerRadius = CornerRadius(4.dp.toPx())
    )
    drawRoundRect(
        color = Color(rarity.borderHex).copy(alpha = 0.45f),
        topLeft = Offset(left, top),
        size = Size(w, h),
        cornerRadius = CornerRadius(4.dp.toPx()),
        style = Stroke(width = 1.2.dp.toPx())
    )
    // Embossed botanical frog silhouette
    val cx = left + w * 0.5f
    val cy = top + h * 0.56f
    val sil = Color(0xFFAABEB0)
    // Folded hind leg silhouettes
    drawOval(sil, Offset(cx - w * 0.36f, cy + h * 0.02f), Size(w * 0.22f, h * 0.24f))
    drawOval(sil, Offset(cx + w * 0.14f, cy + h * 0.02f), Size(w * 0.22f, h * 0.24f))
    // Torso & eye turrets
    drawOval(sil, Offset(cx - w * 0.26f, cy - h * 0.14f), Size(w * 0.52f, h * 0.34f))
    drawCircle(sil, w * 0.10f, Offset(cx - w * 0.15f, cy - h * 0.16f))
    drawCircle(sil, w * 0.10f, Offset(cx + w * 0.15f, cy - h * 0.16f))
}

private fun DrawScope.drawStampMiniDiamond(center: Offset, r: Float, color: Color) {
    val path = Path().apply {
        moveTo(center.x, center.y - r)
        lineTo(center.x + r * 0.68f, center.y)
        lineTo(center.x, center.y + r)
        lineTo(center.x - r * 0.68f, center.y)
        close()
    }
    drawPath(path, color)
}
