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
import com.example.domain.gamification.AmphibianBodyPlan
import com.example.domain.gamification.FrogStamp
import com.example.domain.gamification.StampRarity
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Renders an authentic, collectible naturalist postage-style Amphibian Stamp with perforated edges,
 * engraved framing, escalating denominations (`5c` -> `★1000`), vintage wavy cancellation postmark,
 * bespoke multi-order amphibian artwork, and progressively richer metallic/holographic/filigree
 * prestige effects for higher-numbered & Mythic stamps (#01–#40).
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

    val infiniteTransition = if (shouldAnimate) {
        rememberInfiniteTransition(label = "stamp_fx_${stamp.id}")
    } else {
        null
    }

    val shimmerState: State<Float>? = infiniteTransition?.animateFloat(
        initialValue = -0.4f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when {
                    stamp.prestigeLevel >= 8 -> 1650
                    stamp.rarity == StampRarity.MYTHIC -> 2000
                    stamp.rarity == StampRarity.EPIC -> 2500
                    else -> 3200
                },
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer"
    )

    val pulseState: State<Float>? = if (infiniteTransition != null && (stamp.rarity == StampRarity.EPIC || stamp.rarity == StampRarity.MYTHIC)) {
        infiniteTransition.animateFloat(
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

    // Cache perforated stamp Path by measured dimensions so shimmering stamps do not reallocate Path every frame
    val cachedStampPath = androidx.compose.runtime.remember { Path() }
    val cachedPathDims = androidx.compose.runtime.remember { FloatArray(2) }

    val desc = if (collected) {
        "${stamp.name}, ${stamp.rarity.label} ${stamp.amphibianGroup} stamp"
    } else {
        "Uncollected ${stamp.rarity.label} amphibian stamp number ${stamp.number}"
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
            val prestige = stamp.prestigeLevel

            // Grand Finale (#35-#36) ambient outer golden radiance glow behind stamp paper!
            if (collected && prestige >= 7) {
                val glowAlpha = if (prestige >= 9) 0.42f else 0.28f
                val glowPulse = 0.85f + 0.15f * sin(pulsePhase)
                drawRoundRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFFCA3A).copy(alpha = glowAlpha * glowPulse), Color.Transparent),
                        center = Offset(w * 0.5f, h * 0.5f),
                        radius = h * 0.58f
                    ),
                    topLeft = Offset(0f, 0f),
                    size = Size(w, h),
                    cornerRadius = CornerRadius(10.dp.toPx())
                )
            }

            // Realistic lifted paper drop shadow
            drawRoundRect(
                color = Color.Black.copy(alpha = if (collected) 0.18f else 0.07f),
                topLeft = Offset(pad + 2.dp.toPx(), pad + 3.dp.toPx()),
                size = Size(w - pad * 2f, h - pad * 2f),
                cornerRadius = CornerRadius(5.dp.toPx())
            )

            // Authentic postage paper stock scaled by rarity AND late-Mythic prestige
            val paperBrush = when {
                !collected -> Brush.verticalGradient(listOf(Color(0xFFEDF0EB), Color(0xFFDFE6DC)))
                prestige >= 9 -> Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFFFF8DC),
                        Color(0xFFFFCA3A),
                        Color(0xFF80FFDB),
                        Color(0xFFFF85A2),
                        Color(0xFF9D4EDD),
                        Color(0xFFFFE66D)
                    ),
                    start = Offset(w * (shimmerProgress - 0.6f), 0f),
                    end = Offset(w * (shimmerProgress + 0.9f), h)
                )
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

            // Perforated postage stamp body (reused across frames for identical dimensions)
            if (cachedPathDims[0] != w || cachedPathDims[1] != h) {
                buildPerforatedStampPath(cachedStampPath, w, h, pad, perfR)
                cachedPathDims[0] = w
                cachedPathDims[1] = h
            }
            val stampPath = cachedStampPath
            drawPath(stampPath, brush = paperBrush)
            drawPath(
                path = stampPath,
                color = when {
                    !collected -> Color(0xFFB5C4B9)
                    prestige >= 8 -> Color(0xFFFFB703)
                    else -> Color(stamp.rarity.borderHex)
                },
                style = Stroke(
                    width = when {
                        !collected -> 1.2.dp.toPx()
                        prestige >= 9 -> 2.4.dp.toPx()
                        stamp.rarity == StampRarity.MYTHIC -> 2.0.dp.toPx()
                        else -> 1.2.dp.toPx()
                    }
                )
            )

            // Inner artwork plate frame
            val frameLeft = pad + w * 0.082f
            val frameTop = pad + h * 0.078f
            val frameW = w - (frameLeft * 2f)
            val frameH = h - (frameTop * 2f) - h * 0.085f

            if (!collected) {
                drawLockedStampInner(frameLeft, frameTop, frameW, frameH, stamp.rarity, stamp.bodyPlan)
            } else {
                clipRect(frameLeft, frameTop, frameLeft + frameW, frameTop + frameH) {
                    drawRealisticStampBackdrop(stamp.backdrop, frameLeft, frameTop, frameW, frameH, pulsePhase)
                    drawRealisticStampFrog(stamp, frameLeft, frameTop, frameW, frameH, pulsePhase)
                    drawPrestigeForegroundEffects(stamp, frameLeft, frameTop, frameW, frameH, pulsePhase)

                    // Subtle botanical plate vignette around edges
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
                            prestige >= 7 -> listOf(
                                Color.Transparent,
                                Color(0x66FF85A2),
                                Color(0x88FFF8DC),
                                Color(0x6680FFDB),
                                Color(0x55A78BFA),
                                Color.Transparent
                            )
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

                // Double engraved postage border (increasingly gilded for higher stamps)
                val innerStroke = when {
                    prestige >= 8 -> 2.5.dp.toPx()
                    stamp.rarity == StampRarity.MYTHIC -> 2.1.dp.toPx()
                    stamp.rarity == StampRarity.EPIC -> 1.8.dp.toPx()
                    stamp.rarity == StampRarity.RARE -> 1.4.dp.toPx()
                    else -> 1.1.dp.toPx()
                }
                drawRoundRect(
                    color = if (prestige >= 7) Color(0xFFFFCA3A) else Color(stamp.rarity.borderHex),
                    topLeft = Offset(frameLeft, frameTop),
                    size = Size(frameW, frameH),
                    cornerRadius = CornerRadius(3.5.dp.toPx()),
                    style = Stroke(width = innerStroke)
                )
                val inset = 2.4.dp.toPx()
                drawRoundRect(
                    color = if (prestige >= 9) Color(0xFFFFF8DC).copy(alpha = 0.80f) else Color.White.copy(alpha = if (stamp.rarity == StampRarity.MYTHIC) 0.58f else 0.34f),
                    topLeft = Offset(frameLeft + inset, frameTop + inset),
                    size = Size(frameW - inset * 2f, frameH - inset * 2f),
                    cornerRadius = CornerRadius(2.dp.toPx()),
                    style = Stroke(width = 0.8.dp.toPx())
                )

                // Ornate golden engraved filigree corner brackets for Mythic Tier III+ (#32-#36)!
                if (prestige >= 5) {
                    val bracketLen = frameW * (if (prestige >= 8) 0.16f else 0.12f)
                    val bracketCol = if (prestige >= 9) Color(0xFFFFF8DC) else Color(0xFFFFCA3A)
                    val sw = 1.6.dp.toPx()
                    // Top-left
                    drawLine(bracketCol, Offset(frameLeft + inset, frameTop + inset + bracketLen), Offset(frameLeft + inset, frameTop + inset), sw, StrokeCap.Round)
                    drawLine(bracketCol, Offset(frameLeft + inset, frameTop + inset), Offset(frameLeft + inset + bracketLen, frameTop + inset), sw, StrokeCap.Round)
                    // Top-right
                    drawLine(bracketCol, Offset(frameLeft + frameW - inset - bracketLen, frameTop + inset), Offset(frameLeft + frameW - inset, frameTop + inset), sw, StrokeCap.Round)
                    drawLine(bracketCol, Offset(frameLeft + frameW - inset, frameTop + inset), Offset(frameLeft + frameW - inset, frameTop + inset + bracketLen), sw, StrokeCap.Round)
                    // Bottom-left
                    drawLine(bracketCol, Offset(frameLeft + inset, frameTop + frameH - inset - bracketLen), Offset(frameLeft + inset, frameTop + frameH - inset), sw, StrokeCap.Round)
                    drawLine(bracketCol, Offset(frameLeft + inset, frameTop + frameH - inset), Offset(frameLeft + inset + bracketLen, frameTop + frameH - inset), sw, StrokeCap.Round)
                }

                // Vintage postage cancellation mark
                val pmCenter = Offset(frameLeft + frameW * 0.21f, frameTop + frameH * 0.20f)
                val pmInk = Color(0xFF14241C).copy(alpha = if (stamp.rarity == StampRarity.MYTHIC) 0.15f else 0.14f)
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

                // Rarity & Prestige Embellishments (escalating cleanly from Common -> Mythic Tier VII #36!)
                when (stamp.rarity) {
                    StampRarity.COMMON -> {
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
                        if (prestige >= 7) {
                            drawStampTinyStar(Offset(frameLeft + 8.dp.toPx(), frameTop + frameH - 8.dp.toPx()), 5.4.dp.toPx() * twinkleB, Color(0xFF80FFDB))
                        }

                        // Embossed royal wax/imperial seal — escalates to a crowned diamond-ring seal for #35-#36!
                        val sealCenter = Offset(frameLeft + frameW - 9.dp.toPx(), frameTop + frameH - 8.dp.toPx())
                        val sealR = if (prestige >= 9) 9.4.dp.toPx() else 8.2.dp.toPx()
                        val sealColors = when {
                            prestige >= 9 -> listOf(Color(0xFFFFF8DC), Color(0xFFFFCA3A), Color(0xFFE63946))
                            prestige >= 7 -> listOf(Color(0xFF80FFDB), Color(0xFF0F9D6E), Color(0xFF064E3B))
                            else -> listOf(Color(0xFFFF7A6B), Color(0xFFD62828), Color(0xFF8B1A1A))
                        }
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = sealColors,
                                center = Offset(sealCenter.x - 2.dp.toPx(), sealCenter.y - 2.dp.toPx()),
                                radius = sealR * 1.15f
                            ),
                            radius = sealR,
                            center = sealCenter
                        )
                        drawCircle(Color(0xFFFFCA3A), sealR, sealCenter, style = Stroke(if (prestige >= 9) 2.0.dp.toPx() else 1.5.dp.toPx()))
                        if (prestige >= 9) {
                            drawCircle(Color(0xFFFFF8DC), sealR * 0.72f, sealCenter, style = Stroke(0.8.dp.toPx()))
                        }
                        drawStampTinyStar(sealCenter, if (prestige >= 9) 5.0.dp.toPx() else 4.3.dp.toPx(), Color(0xFFFFF8DC))
                    }
                }
            }
        }

        // Postage denomination corner stamp (escalates from 5c -> ★1000 for #36!)
        if (collected && size >= 84.dp) {
            val isGrandFinale = stamp.prestigeLevel >= 9
            Surface(
                shape = RoundedCornerShape(4.dp),
                color = if (isGrandFinale) Color(0xFF28124D).copy(alpha = 0.92f) else Color(0xFFFFFCF3).copy(alpha = 0.90f),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = size * 0.14f, top = size * 0.14f)
            ) {
                Text(
                    text = stamp.postageDenomination,
                    fontSize = (size.value * 0.066f).coerceIn(7f, 10.5f).sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isGrandFinale) Color(0xFFFFE66D) else Color(stamp.rarity.badgeTextHex),
                    modifier = Modifier.padding(horizontal = 3.5.dp, vertical = 0.5.dp)
                )
            }
        }

        // Bottom stamp number / rarity strip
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

private fun buildPerforatedStampPath(path: Path, w: Float, h: Float, pad: Float, r: Float): Path {
    path.reset()
    val left = pad
    val top = pad
    val right = w - pad
    val bottom = h - pad
    val step = r * 2.55f

    path.moveTo(left, top)
    var x = left + step * 0.55f
    while (x + r < right - r * 0.5f) {
        path.lineTo(x - r, top)
        path.quadraticTo(x, top + r * 0.95f, x + r, top)
        x += step
    }
    path.lineTo(right, top)

    var y = top + step * 0.55f
    while (y + r < bottom - r * 0.5f) {
        path.lineTo(right, y - r)
        path.quadraticTo(right - r * 0.95f, y, right, y + r)
        y += step
    }
    path.lineTo(right, bottom)

    x = right - step * 0.55f
    while (x - r > left + r * 0.5f) {
        path.lineTo(x + r, bottom)
        path.quadraticTo(x, bottom - r * 0.95f, x - r, bottom)
        x -= step
    }
    path.lineTo(left, bottom)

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
    rarity: StampRarity,
    bodyPlan: AmphibianBodyPlan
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
    drawLockedAmphibianSilhouette(bodyPlan, left, top, w, h)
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
