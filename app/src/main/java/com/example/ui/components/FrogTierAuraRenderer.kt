package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import com.example.domain.frog.FrogBodyStyle
import com.example.domain.frog.FrogColorPalette
import com.example.domain.frog.FrogTraitTier
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Renders background-aura effects that belong STRICTLY to [FrogBodyStyle] (behind the torso),
 * so body auras never overlap or clash with above-head effects, eye FX, mouth FX, leg FX,
 * skin textures, or surface patterns. Every higher-level body earns a unique, progressively
 * richer backdrop effect.
 */
internal fun DrawScope.drawBodyBackdropAura(
    style: FrogBodyStyle,
    cx: Float,
    cy: Float,
    s: Float,
    skin: Color,
    skinLight: Color,
    anim: FrogAnimationState
) {
    val phase = anim.sparklePhase
    val life = anim.ripplePhase
    val pulse = if (anim.isAnimated) 0.85f + 0.15f * sin(phase * 2f * PI.toFloat()) else 0.94f

    when (style) {
        // Starter bodies: clean, natural pond silhouettes without backdrop clutter
        FrogBodyStyle.PLUMP_PEAR,
        FrogBodyStyle.ROUND_CHUBBY,
        FrogBodyStyle.SLEEK_ATHLETIC -> Unit

        // Uncommon (Lvl 15): sleek rainforest dart-wind motion arcs hugging behind the flanks
        FrogBodyStyle.LONG_DART -> {
            val shift = if (anim.isAnimated) sin(phase * 2f * PI.toFloat()) * 0.012f * s else 0f
            val arcColor = lerp(skinLight, Color(0xFF7DD3FC), 0.45f).copy(alpha = 0.28f * pulse)
            listOf(-1f, 1f).forEach { dir ->
                drawArc(
                    color = arcColor,
                    startAngle = if (dir < 0) 145f else -35f,
                    sweepAngle = 70f,
                    useCenter = false,
                    topLeft = Offset(cx - 0.34f * s + dir * shift, cy - 0.18f * s),
                    size = Size(0.68f * s, 0.36f * s),
                    style = Stroke(width = s * 0.012f, cap = StrokeCap.Round)
                )
            }
        }

        // Rare (Lvl 30): powerful pulsing bullfrog earth-amber resonance rings behind the broad chest
        FrogBodyStyle.WIDE_BULLFROG -> {
            val r1 = if (anim.isAnimated) (0.26f + life * 0.16f) * s else 0.34f * s
            val a1 = if (anim.isAnimated) (1f - life) * 0.32f else 0.22f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFCA3A).copy(alpha = 0.16f * pulse), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = 0.38f * s
                ),
                radius = 0.38f * s,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = Color(0xFFFFB703).copy(alpha = a1),
                radius = r1,
                center = Offset(cx, cy),
                style = Stroke(width = s * 0.012f)
            )
        }

        // Rare (Lvl 55): drifting emerald woodland moss mist & rising golden forest firefly spores
        FrogBodyStyle.MOSSY_HUNCH -> {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF4ADE80).copy(alpha = 0.20f * pulse), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = 0.40f * s
                ),
                radius = 0.40f * s,
                center = Offset(cx, cy)
            )
            listOf(
                Triple(-0.34f, -0.06f, 0.10f),
                Triple(0.35f, -0.02f, 0.48f),
                Triple(-0.32f, 0.12f, 0.78f),
                Triple(0.33f, 0.10f, 0.30f)
            ).forEach { (dx, dy, off) ->
                val cycle = if (anim.isAnimated) (phase + off) % 1f else 0.45f
                val tw = 0.45f + 0.55f * ((sin(cycle * 2f * PI.toFloat()) + 1f) * 0.5f)
                val pt = Offset(cx + dx * s, cy + (dy - (cycle - 0.5f) * 0.08f) * s)
                drawCircle(Color(0xFFBEF264).copy(alpha = 0.72f * tw), 0.014f * s, pt)
                drawCircle(Color.White.copy(alpha = 0.75f * tw), 0.005f * s, pt)
            }
        }

        // Epic (Lvl 85): aquatic pond-current backdrop glow + rising iridescent tadpole bubbles behind torso
        FrogBodyStyle.TINY_TADPOLE -> {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF38BDF8).copy(alpha = 0.24f * pulse), Color(0xFF7DD3FC).copy(alpha = 0.08f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = 0.42f * s
                ),
                radius = 0.42f * s,
                center = Offset(cx, cy)
            )
            listOf(
                Triple(-0.33f, 0.04f, 0.05f),
                Triple(0.36f, -0.04f, 0.38f),
                Triple(-0.37f, -0.10f, 0.65f),
                Triple(0.32f, 0.12f, 0.85f)
            ).forEachIndexed { idx, (dx, dy, off) ->
                val cycle = if (anim.isAnimated) (phase + off) % 1f else 0.35f
                val bR = (0.018f + (idx % 2) * 0.008f) * s
                val pt = Offset(cx + dx * s + sin(cycle * 2f * PI.toFloat()) * 0.012f * s, cy + (dy + (0.5f - cycle) * 0.12f) * s)
                drawCircle(Color(0x66BAE6FD), bR, pt)
                drawCircle(Color.White.copy(alpha = 0.78f), bR, pt, style = Stroke(s * 0.005f))
                drawCircle(Color.White.copy(alpha = 0.90f), bR * 0.28f, Offset(pt.x - bR * 0.28f, pt.y - bR * 0.28f))
            }
        }

        // Legendary (Lvl 120): concentric sonic vocal-croak soundwaves rippling behind the torso!
        FrogBodyStyle.BUBBLE_SAC -> {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF38BDF8).copy(alpha = 0.30f * pulse), Color(0xFF818CF8).copy(alpha = 0.12f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = 0.45f * s
                ),
                radius = 0.45f * s,
                center = Offset(cx, cy)
            )
            listOf(0f, 0.5f).forEach { off ->
                val p = if (anim.isAnimated) (life + off) % 1f else 0.28f + off * 0.6f
                val waveR = (0.24f + p * 0.22f) * s
                val alpha = (1f - p) * 0.55f
                drawArc(
                    color = Color(0xFF7DD3FC).copy(alpha = alpha),
                    startAngle = 140f,
                    sweepAngle = 80f,
                    useCenter = false,
                    topLeft = Offset(cx - waveR, cy - waveR * 0.82f),
                    size = Size(waveR * 2f, waveR * 1.64f),
                    style = Stroke(width = s * 0.015f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = Color(0xFF7DD3FC).copy(alpha = alpha),
                    startAngle = -40f,
                    sweepAngle = 80f,
                    useCenter = false,
                    topLeft = Offset(cx - waveR, cy - waveR * 0.82f),
                    size = Size(waveR * 2f, waveR * 1.64f),
                    style = Stroke(width = s * 0.015f, cap = StrokeCap.Round)
                )
            }
        }

        // Legendary (Lvl 135): radiant amethyst-cyan crystal prism glow + rotating faceted crystal rays behind torso!
        FrogBodyStyle.CRYSTAL_SHELL -> {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFC084FC).copy(alpha = 0.34f * pulse),
                        Color(0xFF38BDF8).copy(alpha = 0.16f * pulse),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = 0.46f * s
                ),
                radius = 0.46f * s,
                center = Offset(cx, cy)
            )
            val rot = if (anim.isAnimated) life * 360f * 0.30f else 15f
            rotate(degrees = rot, pivot = Offset(cx, cy)) {
                for (i in 0 until 6) {
                    val ang = (i * 60.0) * PI / 180.0
                    val p0 = Offset(cx + (cos(ang) * 0.20f * s).toFloat(), cy + (sin(ang) * 0.20f * s).toFloat())
                    val p1 = Offset(cx + (cos(ang) * 0.43f * s * pulse).toFloat(), cy + (sin(ang) * 0.43f * s * pulse).toFloat())
                    val col = if (i % 2 == 0) Color(0xFFE9D5FF) else Color(0xFF7DD3FC)
                    drawLine(
                        brush = Brush.linearGradient(listOf(col.copy(alpha = 0.46f * pulse), Color.Transparent), p0, p1),
                        start = p0,
                        end = p1,
                        strokeWidth = s * 0.022f,
                        cap = StrokeCap.Round
                    )
                }
            }
        }

        // Legendary (Lvl 160): regal golden sunburst halo + rotating royal sunbeams behind torso!
        FrogBodyStyle.ROYAL_PUFF -> {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFD166).copy(alpha = 0.36f * pulse),
                        Color(0xFFFF9F1C).copy(alpha = 0.15f * pulse),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = 0.47f * s
                ),
                radius = 0.47f * s,
                center = Offset(cx, cy)
            )
            val rayRot = if (anim.isAnimated) life * 360f * 0.35f else 18f
            rotate(degrees = rayRot, pivot = Offset(cx, cy)) {
                for (i in 0 until 8) {
                    val ang = (i * 45.0) * PI / 180.0
                    val innerR = 0.21f * s
                    val outerR = (0.42f + (i % 2) * 0.04f) * s * pulse
                    val p0 = Offset(cx + (cos(ang) * innerR).toFloat(), cy + (sin(ang) * innerR).toFloat())
                    val p1 = Offset(cx + (cos(ang) * outerR).toFloat(), cy + (sin(ang) * outerR).toFloat())
                    drawLine(
                        brush = Brush.linearGradient(listOf(Color(0xFFFFF3B0).copy(alpha = 0.44f * pulse), Color.Transparent), p0, p1),
                        start = p0,
                        end = p1,
                        strokeWidth = s * 0.022f,
                        cap = StrokeCap.Round
                    )
                }
            }
        }

        // Mythic (Lvl 205): showstopping cosmic aurora nebula backdrop + multi-color rotating rays + stardust behind torso!
        FrogBodyStyle.ASTRAL_CLOAK -> {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF64DFDF).copy(alpha = 0.36f * pulse),
                        Color(0xFFA855F7).copy(alpha = 0.24f * pulse),
                        Color(0xFFFFD166).copy(alpha = 0.10f * pulse),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = 0.49f * s
                ),
                radius = 0.49f * s,
                center = Offset(cx, cy)
            )
            val rayRot = if (anim.isAnimated) life * 360f * 0.5f else 24f
            rotate(degrees = rayRot, pivot = Offset(cx, cy)) {
                val rayColors = listOf(Color(0xFFFFE66D), Color(0xFF64DFDF), Color(0xFFF472B6))
                for (i in 0 until 10) {
                    val ang = (i * 36.0) * PI / 180.0
                    val innerR = 0.19f * s
                    val outerR = (0.44f + (i % 2) * 0.04f) * s * pulse
                    val startPt = Offset(cx + (cos(ang) * innerR).toFloat(), cy + (sin(ang) * innerR).toFloat())
                    val endPt = Offset(cx + (cos(ang) * outerR).toFloat(), cy + (sin(ang) * outerR).toFloat())
                    drawLine(
                        brush = Brush.linearGradient(
                            colors = listOf(rayColors[i % rayColors.size].copy(alpha = 0.46f * pulse), Color.Transparent),
                            start = startPt,
                            end = endPt
                        ),
                        start = startPt,
                        end = endPt,
                        strokeWidth = s * 0.020f,
                        cap = StrokeCap.Round
                    )
                }
            }
            // Flanking cosmic nebula sparkles strictly flanking the torso zone
            listOf(
                Triple(-0.38f, -0.02f, Color(0xFFFFE66D)),
                Triple(0.39f, 0.02f, Color(0xFF64DFDF)),
                Triple(-0.34f, 0.14f, Color(0xFFF472B6)),
                Triple(0.35f, -0.10f, Color.White)
            ).forEachIndexed { idx, (dx, dy, col) ->
                val cycle = if (anim.isAnimated) (phase + idx * 0.25f) % 1f else 0.4f
                val tw = 0.45f + 0.55f * ((sin(cycle * 2f * PI.toFloat()) + 1f) * 0.5f)
                val pt = Offset(cx + dx * s, cy + dy * s)
                drawFourPointSparkle(pt, 0.028f * s * tw, col.copy(alpha = 0.92f * tw))
            }
        }
    }
}

/**
 * Renders palette-specific living skin luster strictly clipped inside the frog's skin for
 * higher-tier [FrogColorPalette]s (`EPIC` -> soft sheen, `LEGENDARY` -> metallic/iridescent sweep,
 * `MYTHIC` -> living prismatic ember/starlight glow inside the skin). Never spills outside the skin!
 */
internal fun DrawScope.drawColorPaletteLuster(
    palette: FrogColorPalette,
    region: Rect,
    s: Float,
    anim: FrogAnimationState
) {
    val tier = palette.tier
    if (tier.ordinal < FrogTraitTier.EPIC.ordinal) return

    val phase = anim.sparklePhase
    val sweepX = region.left + region.width * (if (anim.isAnimated) (phase * 1.6f) - 0.3f else 0.45f)
    val accent = when (palette) {
        FrogColorPalette.ARCTIC_FROST -> Color(0xFFE0F2FE)
        FrogColorPalette.MINT_GLASS -> Color(0xFFA7F3D0)
        FrogColorPalette.SAKURA_GOLD -> Color(0xFFFFE66D)
        FrogColorPalette.POISON_GOLD -> Color(0xFFFFF59D)
        FrogColorPalette.BERRY_PLUM -> Color(0xFFE9D5FF)
        FrogColorPalette.AURORA_NEON -> Color(0xFF64DFDF)
        FrogColorPalette.SUNBURST -> Color(0xFFFFF3B0)
        FrogColorPalette.OBSIDIAN_STAR -> Color(0xFF72EFDD)
        FrogColorPalette.SOLAR_PHOENIX -> Color(0xFFFFD166)
        else -> Color.White
    }

    val bandAlpha = when (tier) {
        FrogTraitTier.EPIC -> 0.16f
        FrogTraitTier.LEGENDARY -> 0.24f
        FrogTraitTier.MYTHIC -> 0.30f
        else -> 0f
    }

    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(Color.Transparent, accent.copy(alpha = bandAlpha), Color.Transparent),
            start = Offset(sweepX - region.width * 0.28f, region.top),
            end = Offset(sweepX + region.width * 0.28f, region.bottom)
        ),
        topLeft = region.topLeft,
        size = region.size
    )

    // Mythic palettes add tiny localized inner skin micro-glints that stay cleanly inside the clip
    if (tier == FrogTraitTier.MYTHIC) {
        val tw1 = if (anim.isAnimated) 0.45f + 0.55f * ((sin(phase * 2f * PI.toFloat()) + 1f) * 0.5f) else 0.9f
        val tw2 = if (anim.isAnimated) 0.45f + 0.55f * ((sin((phase + 0.5f) * 2f * PI.toFloat()) + 1f) * 0.5f) else 0.85f
        drawFourPointSparkle(
            Offset(region.left + region.width * 0.26f, region.top + region.height * 0.30f),
            0.018f * s * tw1,
            accent.copy(alpha = 0.88f * tw1)
        )
        drawFourPointSparkle(
            Offset(region.left + region.width * 0.74f, region.top + region.height * 0.44f),
            0.016f * s * tw2,
            Color.White.copy(alpha = 0.85f * tw2)
        )
    }
}
