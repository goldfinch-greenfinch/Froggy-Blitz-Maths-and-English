package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Renders the 22 prestige high-tier (Epic, Legendary, Mythic) Frog Accessories across
 * Headgear, Eyewear, Neckwear, Back Gear, and Held Items with rich metallic gradients,
 * faceted gems, and lively animated effects (orbiting moons, spinning cogs, scanning visors,
 * blazing phoenix wings, starry nebula cloaks, and spinning astronomical orreries).
 */
internal fun DrawScope.drawPrestigeFrontAccessory(
    accessoryId: String,
    a: FrogAnchors,
    anim: FrogAnimationState
) {
    val cx = a.x(0.50f)
    val s = a.s
    val phase = anim.sparklePhase
    val wave = anim.capeWave
    val pulse = 0.86f + 0.16f * sin(phase * 2f * PI.toFloat())

    when (accessoryId) {
        // ==================== PRESTIGE HEADGEAR ====================
        "head_samurai_kabuto" -> {
            val y = a.headTopY
            val lacquerDark = Color(0xFF5C0F1C)
            // Tiered shikoro side neck-guards
            val guard = Path().apply {
                moveTo(cx - s * 0.21f, y - s * 0.03f)
                lineTo(cx - s * 0.25f, y + s * 0.025f)
                lineTo(cx + s * 0.25f, y + s * 0.025f)
                lineTo(cx + s * 0.21f, y - s * 0.03f)
                close()
            }
            drawPath(guard, Color(0xFF881337))
            drawPath(guard, Color(0xFFFFCA3A), style = Stroke(s * 0.011f))

            // Crimson lacquered kabuto bowl dome
            val dome = Path().apply {
                moveTo(cx - s * 0.19f, y - s * 0.01f)
                cubicTo(cx - s * 0.20f, y - s * 0.16f, cx + s * 0.20f, y - s * 0.16f, cx + s * 0.19f, y - s * 0.01f)
                close()
            }
            drawPath(
                dome,
                Brush.radialGradient(
                    listOf(Color(0xFFE11D48), Color(0xFF9F1239), lacquerDark),
                    center = Offset(cx - s * 0.05f, y - s * 0.10f),
                    radius = s * 0.22f
                )
            )
            // Gold vertical helmet ribs
            listOf(-0.08f, 0f, 0.08f).forEach { rx ->
                drawLine(Color(0xFFFFCA3A).copy(alpha = 0.72f), Offset(cx + rx * s, y - s * 0.125f), Offset(cx + rx * s * 1.3f, y - s * 0.015f), s * 0.010f)
            }
            drawPath(dome, lacquerDark, style = Stroke(s * 0.013f))

            // Iconic gleaming golden crescent moon maedate crest
            val crest = Path().apply {
                moveTo(cx - s * 0.19f, y - s * 0.21f)
                quadraticTo(cx, y - s * 0.04f, cx + s * 0.19f, y - s * 0.21f)
                quadraticTo(cx, y - s * 0.10f, cx - s * 0.19f, y - s * 0.21f)
                close()
            }
            drawPath(crest, Brush.horizontalGradient(listOf(Color(0xFFFFF3B0), Color(0xFFFFB703), Color(0xFFFFF3B0))))
            drawPath(crest, Color(0xFF78350F), style = Stroke(s * 0.010f, join = StrokeJoin.Round))
            drawGemFacet(Offset(cx, y - s * 0.095f), s * 0.025f, Color(0xFF10B981), Color(0xFFA7F3D0), Color(0xFFFFCA3A))
        }

        "head_ice_tiara" -> {
            val y = a.headTopY
            val iceOutline = Color(0xFF0369A1)
            // Frosty magical aura behind tiara
            drawCircle(
                Brush.radialGradient(listOf(Color(0x55BAE6FD), Color.Transparent), Offset(cx, y - s * 0.10f), s * 0.22f * pulse),
                s * 0.22f * pulse,
                Offset(cx, y - s * 0.10f)
            )
            // Faceted crystal icicle spires
            val spires = listOf(
                Triple(-0.14f, 0.095f, 0.055f),
                Triple(-0.07f, 0.145f, 0.060f),
                Triple(0.0f, 0.195f, 0.072f),
                Triple(0.07f, 0.145f, 0.060f),
                Triple(0.14f, 0.095f, 0.055f)
            )
            spires.forEach { (ox, spireH, spireW) ->
                val spire = Path().apply {
                    moveTo(cx + ox * s - spireW * s * 0.5f, y - s * 0.012f)
                    lineTo(cx + ox * s, y - spireH * s)
                    lineTo(cx + ox * s + spireW * s * 0.5f, y - s * 0.012f)
                    close()
                }
                drawPath(
                    spire,
                    Brush.linearGradient(
                        listOf(Color.White, Color(0xFFBAE6FD), Color(0xFF0284C7)),
                        start = Offset(cx + ox * s, y - spireH * s),
                        end = Offset(cx + ox * s, y)
                    )
                )
                drawPath(spire, iceOutline, style = Stroke(s * 0.010f, join = StrokeJoin.Round))
            }
            // Platinum filigree band + sapphire center diamond
            drawRoundRect(
                Brush.horizontalGradient(listOf(Color(0xFFCBD5E1), Color.White, Color(0xFF94A3B8))),
                Offset(cx - s * 0.18f, y - s * 0.036f),
                Size(s * 0.36f, s * 0.034f),
                CornerRadius(s * 0.016f)
            )
            drawGemFacet(Offset(cx, y - s * 0.078f), s * 0.030f, Color(0xFF2563EB), Color(0xFFBAE6FD), Color.White)
            // Drifting frost sparkles
            drawFourPointSparkle(Offset(cx - s * 0.16f, y - s * 0.16f + sin(wave) * s * 0.015f), s * 0.024f * pulse, Color.White)
            drawFourPointSparkle(Offset(cx + s * 0.16f, y - s * 0.14f - sin(wave) * s * 0.015f), s * 0.022f * pulse, Color(0xFFBAE6FD))
        }

        "head_cyber_helm" -> {
            val y = a.headTopY
            val metalDark = Color(0xFF1E293B)
            // Twin neon cyber ear-fin antennae
            listOf(-1f, 1f).forEach { dir ->
                val fin = Path().apply {
                    moveTo(cx + dir * s * 0.17f, y - s * 0.03f)
                    lineTo(cx + dir * s * 0.25f, y - s * 0.19f)
                    lineTo(cx + dir * s * 0.13f, y - s * 0.12f)
                    close()
                }
                drawPath(fin, Color(0xFF334155))
                drawPath(fin, Color(0xFF22D3EE), style = Stroke(s * 0.011f, join = StrokeJoin.Round))
            }
            // Sleek titanium sculpted helmet shell
            val shell = Path().apply {
                moveTo(cx - s * 0.19f, y)
                lineTo(cx - s * 0.16f, y - s * 0.135f)
                lineTo(cx, y - s * 0.175f)
                lineTo(cx + s * 0.16f, y - s * 0.135f)
                lineTo(cx + s * 0.19f, y)
                close()
            }
            drawPath(
                shell,
                Brush.linearGradient(
                    listOf(Color(0xFFF8FAFC), Color(0xFF94A3B8), Color(0xFF334155)),
                    start = Offset(cx - s * 0.12f, y - s * 0.17f),
                    end = Offset(cx + s * 0.14f, y)
                )
            )
            drawPath(shell, metalDark, style = Stroke(s * 0.013f, join = StrokeJoin.Round))
            // Glowing cyan energy core & pulse stripes
            val coreAlpha = 0.70f + 0.30f * sin(phase * 2f * PI.toFloat())
            drawRoundRect(
                Color(0xFF06B6D4).copy(alpha = coreAlpha),
                Offset(cx - s * 0.025f, y - s * 0.145f),
                Size(s * 0.050f, s * 0.11f),
                CornerRadius(s * 0.02f)
            )
            drawLine(Color(0xFF67E8F9), Offset(cx - s * 0.13f, y - s * 0.045f), Offset(cx - s * 0.05f, y - s * 0.045f), s * 0.014f, StrokeCap.Round)
            drawLine(Color(0xFF67E8F9), Offset(cx + s * 0.05f, y - s * 0.045f), Offset(cx + s * 0.13f, y - s * 0.045f), s * 0.014f, StrokeCap.Round)
        }

        "head_celestial_halo" -> {
            val y = a.headTopY - s * 0.105f + sin(wave) * s * 0.014f
            // Soft cosmic glow behind halo
            drawOval(
                Brush.radialGradient(listOf(Color(0x66FFE66D), Color(0x337B61FF), Color.Transparent), Offset(cx, y), s * 0.28f),
                Offset(cx - s * 0.28f, y - s * 0.11f),
                Size(s * 0.56f, s * 0.22f)
            )
            // Outer prismatic halo ring
            drawOval(
                brush = Brush.sweepGradient(
                    listOf(Color(0xFFFFE66D), Color(0xFFFF85A2), Color(0xFF7B61FF), Color(0xFF64DFDF), Color(0xFFFFE66D)),
                    center = Offset(cx, y)
                ),
                topLeft = Offset(cx - s * 0.22f, y - s * 0.058f),
                size = Size(s * 0.44f, s * 0.116f),
                style = Stroke(s * 0.026f)
            )
            drawOval(
                Color.White.copy(alpha = 0.78f),
                Offset(cx - s * 0.22f, y - s * 0.058f),
                Size(s * 0.44f, s * 0.116f),
                style = Stroke(s * 0.008f)
            )
            // Orbiting miniature golden crescent moon & star planet!
            val ang1 = phase * 2f * PI.toFloat()
            val ang2 = ang1 + PI.toFloat()
            val mx1 = cx + cos(ang1) * s * 0.23f
            val my1 = y + sin(ang1) * s * 0.065f
            drawCircle(Color(0xFFFFF3B0), s * 0.032f, Offset(mx1, my1))
            drawCircle(Color(0xFF312E81), s * 0.024f, Offset(mx1 + s * 0.011f, my1 - s * 0.006f))

            val mx2 = cx + cos(ang2) * s * 0.23f
            val my2 = y + sin(ang2) * s * 0.065f
            drawMiniStar(mx2, my2, s * 0.036f * pulse, Color(0xFF64DFDF))
            drawFourPointSparkle(Offset(cx, y - s * 0.075f), s * 0.030f * pulse, Color(0xFFFFF8DC))
        }

        "head_emperor_diamond_crown" -> {
            val y = a.headTopY
            val crownW = s * 0.39f
            val crownH = s * 0.21f
            // Radiant prismatic sovereign halo
            drawCircle(
                Brush.radialGradient(listOf(Color(0x77FFE66D), Color(0x3364DFDF), Color.Transparent), Offset(cx, y - crownH * 0.55f), s * 0.28f * pulse),
                s * 0.28f * pulse,
                Offset(cx, y - crownH * 0.55f)
            )
            // Royal amethyst velvet dome inside crown
            drawOval(
                Brush.verticalGradient(listOf(Color(0xFF7C3AED), Color(0xFF3B0764))),
                Offset(cx - crownW * 0.36f, y - crownH * 0.80f),
                Size(crownW * 0.72f, crownH * 0.72f)
            )
            // Sculpted platinum-and-gold 5-spire lotus crown
            val crown = Path().apply {
                moveTo(cx - crownW * 0.48f, y)
                lineTo(cx - crownW * 0.54f, y - crownH * 0.78f)
                lineTo(cx - crownW * 0.26f, y - crownH * 0.42f)
                lineTo(cx - crownW * 0.14f, y - crownH * 0.94f)
                lineTo(cx, y - crownH * 0.54f)
                lineTo(cx, y - crownH * 1.18f)
                lineTo(cx, y - crownH * 0.54f)
                lineTo(cx + crownW * 0.14f, y - crownH * 0.94f)
                lineTo(cx + crownW * 0.26f, y - crownH * 0.42f)
                lineTo(cx + crownW * 0.54f, y - crownH * 0.78f)
                lineTo(cx + crownW * 0.48f, y)
                close()
            }
            drawPath(
                crown,
                Brush.linearGradient(
                    listOf(Color(0xFFF8FAFC), Color(0xFFFFE66D), Color(0xFFFFB703), Color(0xFFF8FAFC)),
                    start = Offset(cx - crownW * 0.5f, y - crownH),
                    end = Offset(cx + crownW * 0.5f, y)
                )
            )
            drawPath(crown, Color(0xFF78350F), style = Stroke(s * 0.013f, join = StrokeJoin.Round))

            // Central huge prismatic diamond + ruby & sapphire side jewels
            val dCenter = Offset(cx, y - crownH * 0.52f)
            val dPath = Path().apply {
                moveTo(dCenter.x, dCenter.y - s * 0.056f)
                lineTo(dCenter.x + s * 0.042f, dCenter.y)
                lineTo(dCenter.x, dCenter.y + s * 0.056f)
                lineTo(dCenter.x - s * 0.042f, dCenter.y)
                close()
            }
            drawPath(
                dPath,
                Brush.linearGradient(
                    listOf(Color.White, Color(0xFF67E8F9), Color(0xFFA78BFA), Color(0xFFF472B6)),
                    start = Offset(dCenter.x - s * 0.04f, dCenter.y - s * 0.05f),
                    end = Offset(dCenter.x + s * 0.04f, dCenter.y + s * 0.05f)
                )
            )
            drawPath(dPath, Color.White, style = Stroke(s * 0.010f))
            drawGemFacet(Offset(cx - crownW * 0.28f, y - crownH * 0.28f), s * 0.024f, Color(0xFFE11D48), Color(0xFFFDA4AF), Color(0xFFFFCA3A))
            drawGemFacet(Offset(cx + crownW * 0.28f, y - crownH * 0.28f), s * 0.024f, Color(0xFF2563EB), Color(0xFF93C5FD), Color(0xFFFFCA3A))
            drawFourPointSparkle(Offset(cx, y - crownH * 1.15f), s * 0.036f * pulse, Color.White)
        }

        // ==================== PRESTIGE EYEWEAR ====================
        "eye_steampunk_goggles" -> {
            val ey = a.eyeY
            val sp = a.eyeSpreadX
            val r = min(s * 0.114f, sp * 0.86f)
            // Leather strap & brass bridge
            drawLine(Color(0xFF5C3724), Offset(cx - sp - r, ey), Offset(cx + sp + r, ey), s * 0.032f, StrokeCap.Round)
            drawLine(Color(0xFFD97706), Offset(cx - sp * 0.36f, ey), Offset(cx + sp * 0.36f, ey), s * 0.022f, StrokeCap.Round)
            listOf(-1f, 1f).forEach { dir ->
                val lx = cx + dir * sp
                // Outer spinning brass cogwheel behind goggle rim!
                rotate(degrees = dir * phase * 360f * 0.5f, pivot = Offset(lx + dir * r * 0.55f, ey - r * 0.55f)) {
                    val gearC = Offset(lx + dir * r * 0.55f, ey - r * 0.55f)
                    drawCircle(Color(0xFFB45309), r * 0.34f, gearC)
                    for (t in 0 until 6) {
                        val aRad = (t * 60.0) * PI / 180.0
                        drawCircle(Color(0xFFF59E0B), r * 0.11f, Offset(gearC.x + (cos(aRad) * r * 0.36f).toFloat(), gearC.y + (sin(aRad) * r * 0.36f).toFloat()))
                    }
                    drawCircle(Color(0xFF451A03), r * 0.12f, gearC)
                }
                // Emerald glass lens + polished brass barrel rim
                drawCircle(
                    Brush.radialGradient(listOf(Color(0xFF6EE7B7), Color(0xFF059669), Color(0xFF064E3B)), Offset(lx - r * 0.25f, ey - r * 0.25f), r * 1.2f),
                    r * 0.82f,
                    Offset(lx, ey)
                )
                drawCircle(Color.White.copy(alpha = 0.55f), r * 0.22f, Offset(lx - r * 0.28f, ey - r * 0.28f))
                drawCircle(Color(0xFFD97706), r * 0.90f, Offset(lx, ey), style = Stroke(s * 0.028f))
                drawCircle(Color(0xFF78350F), r * 0.98f, Offset(lx, ey), style = Stroke(s * 0.010f))
            }
        }

        "eye_prism_visor" -> {
            val ey = a.eyeY
            val sp = a.eyeSpreadX
            val vw = sp * 2f + s * 0.22f
            val vh = min(s * 0.160f, sp * 1.32f)
            val visorRect = Rect(cx - vw * 0.5f, ey - vh * 0.5f, cx + vw * 0.5f, ey + vh * 0.5f)
            val visorPath = Path().apply {
                addRoundRect(androidx.compose.ui.geometry.RoundRect(visorRect, CornerRadius(vh * 0.45f)))
            }
            // Sleek dark obsidian visor shield with holographic rainbow gradient
            drawPath(
                visorPath,
                Brush.linearGradient(
                    listOf(Color(0xFF0F172A), Color(0xFF312E81), Color(0xFF0E7490), Color(0xFF0F172A)),
                    start = visorRect.topLeft,
                    end = visorRect.bottomRight
                )
            )
            // Animated scanning rainbow light beam!
            clipPath(visorPath) {
                val scanX = visorRect.left + vw * ((sin(phase * 2f * PI.toFloat()) * 0.5f) + 0.5f)
                drawRect(
                    brush = Brush.horizontalGradient(
                        listOf(Color.Transparent, Color(0x88FF6B9D), Color(0xCC67E8F9), Color(0x88FFE66D), Color.Transparent),
                        startX = scanX - vw * 0.22f,
                        endX = scanX + vw * 0.22f
                    ),
                    topLeft = Offset(scanX - vw * 0.22f, visorRect.top),
                    size = Size(vw * 0.44f, vh)
                )
            }
            drawPath(visorPath, Color(0xFF67E8F9), style = Stroke(s * 0.020f))
        }

        "eye_diamond_lorgnette" -> {
            val ey = a.eyeY
            val sp = a.eyeSpreadX
            val r = min(s * 0.114f, sp * 0.86f)
            drawLine(Color(0xFFFFCA3A), Offset(cx - sp * 0.35f, ey - r * 0.15f), Offset(cx + sp * 0.35f, ey - r * 0.15f), s * 0.020f, StrokeCap.Round)
            listOf(-1f, 1f).forEach { dir ->
                val lx = cx + dir * sp
                val oct = Path().apply {
                    for (i in 0 until 8) {
                        val aRad = (22.5 + i * 45.0) * PI / 180.0
                        val px = lx + (cos(aRad) * r).toFloat()
                        val py = ey + (sin(aRad) * r * 0.88f).toFloat()
                        if (i == 0) moveTo(px, py) else lineTo(px, py)
                    }
                    close()
                }
                drawPath(
                    oct,
                    Brush.linearGradient(
                        listOf(Color(0xFFE0F2FE), Color(0xFF38BDF8), Color(0xFFA78BFA), Color(0xFFF472B6)),
                        start = Offset(lx - r, ey - r),
                        end = Offset(lx + r, ey + r)
                    )
                )
                drawPath(oct, Color(0xFFFFCA3A), style = Stroke(s * 0.024f, join = StrokeJoin.Round))
                drawPath(oct, Color.White.copy(alpha = 0.72f), style = Stroke(s * 0.008f, join = StrokeJoin.Round))
                drawFourPointSparkle(Offset(lx - r * 0.45f, ey - r * 0.45f), s * 0.028f * pulse, Color.White)
            }
        }

        "eye_galaxy_shades" -> {
            val ey = a.eyeY
            val sp = a.eyeSpreadX
            val r = min(s * 0.118f, sp * 0.88f)
            drawLine(Color(0xFFFFE66D), Offset(cx - sp * 0.34f, ey - r * 0.15f), Offset(cx + sp * 0.34f, ey - r * 0.15f), s * 0.020f, StrokeCap.Round)
            listOf(-1f, 1f).forEach { dir ->
                val lx = cx + dir * sp
                val lensPath = Path().apply { addOval(Rect(lx - r, ey - r * 0.85f, lx + r, ey + r * 0.85f)) }
                drawPath(
                    lensPath,
                    Brush.radialGradient(
                        listOf(Color(0xFF7C3AED), Color(0xFF1E1B4B), Color(0xFF09051A)),
                        center = Offset(lx + sin(wave) * r * 0.25f, ey - r * 0.12f),
                        radius = r * 1.25f
                    )
                )
                clipPath(lensPath) {
                    // Swirling mini nebula & twinkling stars inside the lenses!
                    drawCircle(Color(0x55F472B6), r * 0.55f, Offset(lx - r * 0.25f, ey + r * 0.15f))
                    drawCircle(Color(0x5538BDF8), r * 0.45f, Offset(lx + r * 0.30f, ey - r * 0.20f))
                    drawMiniStar(lx - r * 0.28f, ey - r * 0.20f, r * 0.24f * pulse, Color(0xFFFFF8DC))
                    drawCircle(Color.White, r * 0.09f, Offset(lx + r * 0.34f, ey + r * 0.18f))
                    drawCircle(Color(0xFF64DFDF), r * 0.08f, Offset(lx + r * 0.05f, ey - r * 0.38f))
                }
                drawPath(
                    lensPath,
                    Brush.sweepGradient(listOf(Color(0xFFFFE66D), Color(0xFF64DFDF), Color(0xFFF472B6), Color(0xFFFFE66D)), Offset(lx, ey)),
                    style = Stroke(s * 0.022f)
                )
            }
        }

        // ==================== PRESTIGE NECKWEAR ====================
        "neck_emerald_pearls" -> {
            val ny = a.neckY
            for (i in -3..3) {
                val frac = i / 3f
                val px = cx + frac * s * 0.155f
                val py = ny + (1f - frac * frac) * s * 0.075f
                drawCircle(
                    Brush.radialGradient(listOf(Color.White, Color(0xFFF1F5F9), Color(0xFFCBD5E1)), Offset(px - s * 0.008f, py - s * 0.008f), s * 0.032f),
                    s * 0.025f,
                    Offset(px, py)
                )
                drawCircle(Color(0xFF94A3B8), s * 0.025f, Offset(px, py), style = Stroke(s * 0.006f))
            }
            // Faceted royal emerald centerpiece pendant
            drawGemFacet(Offset(cx, ny + s * 0.098f), s * 0.044f, Color(0xFF10B981), Color(0xFFA7F3D0), Color(0xFFFFCA3A))
        }

        "neck_dragon_amulet" -> {
            val ny = a.neckY
            // Sculpted golden dragon torque collar
            drawArc(
                Brush.horizontalGradient(listOf(Color(0xFFD97706), Color(0xFFFFF3B0), Color(0xFFD97706))),
                startAngle = 12f,
                sweepAngle = 156f,
                useCenter = false,
                topLeft = Offset(cx - s * 0.165f, ny - s * 0.04f),
                size = Size(s * 0.33f, s * 0.135f),
                style = Stroke(s * 0.028f, cap = StrokeCap.Round)
            )
            // Flaming ruby dragon-heart medallion
            val medC = Offset(cx, ny + s * 0.115f)
            drawCircle(
                Brush.radialGradient(listOf(Color(0x88FF6B6B), Color.Transparent), medC, s * 0.085f * pulse),
                s * 0.085f * pulse,
                medC
            )
            drawStarShape(medC.x, medC.y, s * 0.062f, Color(0xFFFFCA3A), Color(0xFF9A5B00), s * 0.011f)
            drawGemFacet(medC, s * 0.036f, Color(0xFFDC2626), Color(0xFFFCA5A5), Color(0xFFFFE66D))
        }

        "neck_astral_mantle" -> {
            val ny = a.neckY
            val mantle = Path().apply {
                moveTo(cx - s * 0.185f, ny - s * 0.008f)
                quadraticTo(cx, ny + s * 0.055f, cx + s * 0.185f, ny - s * 0.008f)
                lineTo(cx + s * 0.22f, ny + s * 0.085f)
                quadraticTo(cx, ny + s * 0.165f, cx - s * 0.22f, ny + s * 0.085f)
                close()
            }
            drawPath(
                mantle,
                Brush.linearGradient(
                    listOf(Color(0xFF1E1B4B), Color(0xFF4C1D95), Color(0xFF0E7490), Color(0xFF1E1B4B)),
                    start = Offset(cx - s * 0.20f, ny),
                    end = Offset(cx + s * 0.20f, ny + s * 0.14f)
                )
            )
            drawPath(mantle, Color(0xFFFFE66D), style = Stroke(s * 0.014f, join = StrokeJoin.Round))
            drawMiniStar(cx - s * 0.10f, ny + s * 0.075f, s * 0.022f * pulse, Color(0xFF64DFDF))
            drawMiniStar(cx + s * 0.10f, ny + s * 0.075f, s * 0.022f * pulse, Color(0xFFFF85A2))
            drawGemFacet(Offset(cx, ny + s * 0.085f), s * 0.036f, Color(0xFF6366F1), Color(0xFFE0E7FF), Color(0xFFFFE66D))
        }

        "neck_sovereign_regalia" -> {
            val ny = a.neckY
            // Royal crimson velvet & white ermine-trimmed mantle collar
            val collar = Path().apply {
                moveTo(cx - s * 0.195f, ny - s * 0.012f)
                quadraticTo(cx, ny + s * 0.048f, cx + s * 0.195f, ny - s * 0.012f)
                lineTo(cx + s * 0.23f, ny + s * 0.095f)
                quadraticTo(cx, ny + s * 0.168f, cx - s * 0.23f, ny + s * 0.095f)
                close()
            }
            drawPath(collar, Brush.verticalGradient(listOf(Color(0xFFBE123C), Color(0xFF881337))))
            // White ermine fur scalloped edge
            for (i in -3..3) {
                val fx = cx + i * s * 0.062f
                val fy = ny + s * 0.105f + (1f - (i * i) / 12f) * s * 0.035f
                drawCircle(Color(0xFFFFFBF2), s * 0.026f, Offset(fx, fy))
                if (i % 2 != 0) drawCircle(Color(0xFF1F2937), s * 0.008f, Offset(fx, fy))
            }
            drawPath(collar, Color(0xFFFFCA3A), style = Stroke(s * 0.014f, join = StrokeJoin.Round))
            // Blinding diamond starburst sovereign brooch
            val brooch = Offset(cx, ny + s * 0.085f)
            drawStarShape(brooch.x, brooch.y, s * 0.058f * pulse, Color(0xFFFFE66D), Color(0xFF9A5B00), s * 0.010f)
            drawGemFacet(brooch, s * 0.034f, Color(0xFF38BDF8), Color.White, Color(0xFFFFE66D))
            drawFourPointSparkle(Offset(brooch.x - s * 0.02f, brooch.y - s * 0.02f), s * 0.026f * pulse, Color.White)
        }
    }
}

internal fun DrawScope.drawPrestigeBackAccessory(
    accessoryId: String,
    a: FrogAnchors,
    anim: FrogAnimationState
) {
    val cx = a.x(0.50f)
    val s = a.s
    val by = a.backCenterY - s * 0.02f
    val wave = anim.capeWave
    val phase = anim.sparklePhase
    val pulse = 0.88f + 0.16f * sin(phase * 2f * PI.toFloat())
    val flapDeg = anim.wingFlap * 10f

    when (accessoryId) {
        "back_clockwork_wings" -> {
            val brassDark = Color(0xFF78350F)
            listOf(-1f, 1f).forEach { dir ->
                val pivot = Offset(cx + dir * s * 0.11f, by)
                rotate(degrees = dir * flapDeg * 0.8f, pivot = pivot) {
                    // Articulated golden-bronze mechanical feather blades
                    for (b in 0..3) {
                        val bladeAng = (-28f + b * 20f) * dir
                        rotate(degrees = bladeAng, pivot = pivot) {
                            val bladeLen = s * (0.36f - b * 0.035f)
                            val blade = Path().apply {
                                moveTo(pivot.x, pivot.y - s * 0.024f)
                                lineTo(pivot.x + dir * bladeLen, pivot.y - s * 0.045f)
                                lineTo(pivot.x + dir * (bladeLen + s * 0.035f), pivot.y)
                                lineTo(pivot.x + dir * bladeLen, pivot.y + s * 0.042f)
                                lineTo(pivot.x, pivot.y + s * 0.024f)
                                close()
                            }
                            drawPath(
                                blade,
                                Brush.linearGradient(
                                    listOf(Color(0xFFFFF3B0), Color(0xFFD97706), Color(0xFF92400E)),
                                    start = pivot,
                                    end = Offset(pivot.x + dir * bladeLen, pivot.y)
                                )
                            )
                            drawPath(blade, brassDark, style = Stroke(s * 0.011f, join = StrokeJoin.Round))
                        }
                    }
                    // Spinning brass clockwork gear at wing shoulder!
                    val gearC = Offset(cx + dir * s * 0.17f, by)
                    rotate(degrees = dir * phase * 360f, pivot = gearC) {
                        drawCircle(Color(0xFFF59E0B), s * 0.056f, gearC)
                        for (t in 0 until 8) {
                            val aRad = (t * 45.0) * PI / 180.0
                            drawCircle(Color(0xFFFFCA3A), s * 0.018f, Offset(gearC.x + (cos(aRad) * s * 0.060f).toFloat(), gearC.y + (sin(aRad) * s * 0.060f).toFloat()))
                        }
                        drawCircle(Color(0xFF451A03), s * 0.022f, gearC)
                    }
                }
            }
        }

        "back_frost_wings" -> {
            val iceRim = Color(0xFF0284C7)
            listOf(-1f, 1f).forEach { dir ->
                val pivot = Offset(cx + dir * s * 0.11f, by)
                rotate(degrees = dir * flapDeg, pivot = pivot) {
                    val wing = Path().apply {
                        moveTo(pivot.x, by - s * 0.02f)
                        lineTo(cx + dir * s * 0.34f, by - s * 0.25f)
                        lineTo(cx + dir * s * 0.47f, by - s * 0.14f)
                        lineTo(cx + dir * s * 0.38f, by - s * 0.02f)
                        lineTo(cx + dir * s * 0.43f, by + s * 0.08f)
                        lineTo(cx + dir * s * 0.28f, by + s * 0.16f)
                        lineTo(pivot.x, by + s * 0.04f)
                        close()
                    }
                    drawPath(
                        wing,
                        Brush.linearGradient(
                            listOf(Color.White, Color(0xFFBAE6FD), Color(0xFF38BDF8), Color(0xFF6366F1)),
                            start = Offset(cx + dir * s * 0.44f, by - s * 0.22f),
                            end = pivot
                        )
                    )
                    // Crystal prism facet lines
                    drawLine(Color.White.copy(alpha = 0.85f), pivot, Offset(cx + dir * s * 0.45f, by - s * 0.14f), s * 0.012f)
                    drawLine(Color.White.copy(alpha = 0.65f), pivot, Offset(cx + dir * s * 0.38f, by + s * 0.06f), s * 0.010f)
                    drawPath(wing, iceRim, style = Stroke(s * 0.014f, join = StrokeJoin.Round))
                    drawFourPointSparkle(Offset(cx + dir * s * 0.35f, by - s * 0.14f), s * 0.026f * pulse, Color.White)
                }
            }
        }

        "back_phoenix_wings" -> {
            val flicker = 0.90f + 0.14f * sin(wave * 2.5f)
            listOf(-1f, 1f).forEach { dir ->
                val pivot = Offset(cx + dir * s * 0.10f, by)
                rotate(degrees = dir * flapDeg * 1.15f, pivot = pivot) {
                    // Outer crimson-orange flame plumage
                    val outerWing = Path().apply {
                        moveTo(pivot.x, by - s * 0.03f)
                        cubicTo(cx + dir * s * 0.26f, by - s * 0.30f * flicker, cx + dir * s * 0.49f, by - s * 0.24f, cx + dir * s * 0.46f, by - s * 0.04f)
                        lineTo(cx + dir * s * 0.40f, by + s * 0.04f)
                        lineTo(cx + dir * s * 0.44f, by + s * 0.12f)
                        quadraticTo(cx + dir * s * 0.26f, by + s * 0.20f, pivot.x, by + s * 0.06f)
                        close()
                    }
                    drawPath(
                        outerWing,
                        Brush.radialGradient(
                            listOf(Color(0xFFFFF3B0), Color(0xFFFFB703), Color(0xFFF97316), Color(0xFFDC2626)),
                            center = Offset(cx + dir * s * 0.22f, by - s * 0.04f),
                            radius = s * 0.34f
                        )
                    )
                    // Inner golden feather layer
                    val innerWing = Path().apply {
                        moveTo(pivot.x, by - s * 0.01f)
                        cubicTo(cx + dir * s * 0.22f, by - s * 0.18f, cx + dir * s * 0.36f, by - s * 0.12f, cx + dir * s * 0.32f, by + s * 0.02f)
                        quadraticTo(cx + dir * s * 0.22f, by + s * 0.10f, pivot.x, by + s * 0.04f)
                        close()
                    }
                    drawPath(innerWing, Brush.linearGradient(listOf(Color(0xFFFFFBEB), Color(0xFFFFCA3A)), pivot, Offset(cx + dir * s * 0.34f, by - s * 0.08f)))
                    drawPath(outerWing, Color(0xFF991B1B), style = Stroke(s * 0.014f, join = StrokeJoin.Round))

                    // Rising ember sparks
                    val sp = (phase + if (dir > 0) 0.5f else 0f) % 1f
                    drawCircle(
                        Color(0xFFFFE66D).copy(alpha = (1f - sp) * 0.90f),
                        s * 0.018f * (1f - sp * 0.3f),
                        Offset(cx + dir * s * (0.34f + sp * 0.08f), by - s * (0.14f + sp * 0.14f))
                    )
                }
            }
        }

        "back_galaxy_cloak" -> {
            val billowL = sin(wave) * s * 0.036f
            val billowR = cos(wave) * s * 0.036f
            val billowMid = sin(wave + 1.1f) * s * 0.022f

            val cloak = Path().apply {
                moveTo(cx - s * 0.22f, by - s * 0.13f)
                lineTo(cx + s * 0.22f, by - s * 0.13f)
                quadraticTo(cx + s * 0.32f + billowR * 0.5f, by + s * 0.07f, cx + s * 0.38f + billowR, by + s * 0.24f)
                quadraticTo(cx, by + s * 0.31f + billowMid, cx - s * 0.38f + billowL, by + s * 0.24f)
                quadraticTo(cx - s * 0.32f + billowL * 0.5f, by + s * 0.07f, cx - s * 0.22f, by - s * 0.13f)
                close()
            }
            drawPath(
                cloak,
                Brush.linearGradient(
                    listOf(Color(0xFF09051A), Color(0xFF312E81), Color(0xFF581C87), Color(0xFF0F172A)),
                    start = Offset(cx - s * 0.30f, by - s * 0.12f),
                    end = Offset(cx + s * 0.30f, by + s * 0.28f)
                )
            )
            clipPath(cloak) {
                // Cosmic nebula clouds + glittering starfield inside cloak!
                drawCircle(Color(0x55F472B6), s * 0.16f, Offset(cx - s * 0.18f, by + s * 0.14f))
                drawCircle(Color(0x5538BDF8), s * 0.18f, Offset(cx + s * 0.20f, by + s * 0.12f))
                val stars = listOf(-0.24f to 0.14f, 0.24f to 0.12f, -0.14f to 0.21f, 0.16f to 0.20f, 0.28f to 0.18f, -0.28f to 0.18f)
                stars.forEachIndexed { idx, (sx, sy) ->
                    val tw = 0.65f + 0.35f * sin(phase * 2f * PI.toFloat() + idx)
                    drawMiniStar(cx + sx * s, by + sy * s, s * 0.022f * tw, if (idx % 2 == 0) Color(0xFFFFF8DC) else Color(0xFF64DFDF))
                }
            }
            // Gold braided royal trim
            drawPath(cloak, Color(0xFFFFCA3A), style = Stroke(s * 0.018f, join = StrokeJoin.Round))
        }

        "back_seraph_sunburst" -> {
            // Spinning celestial golden halo wheel behind the frog!
            val haloC = Offset(cx, by - s * 0.04f)
            rotate(degrees = phase * 360f * 0.25f, pivot = haloC) {
                for (i in 0 until 12) {
                    val rad = (i * 30.0) * PI / 180.0
                    val len = if (i % 2 == 0) s * 0.34f else s * 0.25f
                    drawLine(
                        color = if (i % 2 == 0) Color(0xFFFFE66D).copy(alpha = 0.85f) else Color(0xFF64DFDF).copy(alpha = 0.70f),
                        start = haloC,
                        end = Offset(haloC.x + (cos(rad) * len).toFloat(), haloC.y + (sin(rad) * len).toFloat()),
                        strokeWidth = s * 0.016f,
                        cap = StrokeCap.Round
                    )
                }
            }
            drawCircle(Color(0xFFFFCA3A), s * 0.22f, haloC, style = Stroke(s * 0.018f))

            // Radiant triple-feathered pearl & gold seraphic wings
            val beatScaleX = 1f - abs(anim.wingFlap) * 0.10f
            listOf(-1f, 1f).forEach { dir ->
                val pivot = Offset(cx + dir * s * 0.10f, by)
                rotate(degrees = dir * flapDeg, pivot = pivot) {
                    scale(scaleX = beatScaleX, scaleY = 1f, pivot = pivot) {
                        val wing = Path().apply {
                            moveTo(pivot.x, by - s * 0.02f)
                            cubicTo(cx + dir * s * 0.26f, by - s * 0.32f, cx + dir * s * 0.50f, by - s * 0.22f, cx + dir * s * 0.48f, by - s * 0.04f)
                            cubicTo(cx + dir * s * 0.44f, by + s * 0.12f, cx + dir * s * 0.28f, by + s * 0.18f, pivot.x, by + s * 0.06f)
                            close()
                        }
                        drawPath(
                            wing,
                            Brush.linearGradient(
                                listOf(Color.White, Color(0xFFFFF3B0), Color(0xFFFFCA3A), Color(0xFF64DFDF)),
                                start = Offset(cx + dir * s * 0.46f, by - s * 0.22f),
                                end = pivot
                            )
                        )
                        drawPath(wing, Color(0xFFB45309), style = Stroke(s * 0.014f, join = StrokeJoin.Round))
                        drawFourPointSparkle(Offset(cx + dir * s * 0.38f, by - s * 0.16f), s * 0.028f * pulse, Color.White)
                    }
                }
            }
        }
    }
}

internal fun DrawScope.drawPrestigeHeldAccessory(
    accessoryId: String,
    a: FrogAnchors,
    anim: FrogAnimationState
) {
    val s = a.s
    val hx = a.heldHandX
    val hy = a.heldHandY
    val phase = anim.sparklePhase
    val pulse = 0.88f + 0.16f * sin(phase * 2f * PI.toFloat())

    when (accessoryId) {
        "held_crystal_trident" -> {
            // Aquamarine gilded sea-king shaft
            drawLine(Color(0xFF0369A1), Offset(hx - s * 0.01f, hy + s * 0.05f), Offset(hx + s * 0.085f, hy - s * 0.24f), s * 0.028f, StrokeCap.Round)
            drawLine(Color(0xFF38BDF8), Offset(hx - s * 0.01f, hy + s * 0.05f), Offset(hx + s * 0.085f, hy - s * 0.24f), s * 0.015f, StrokeCap.Round)
            val head = Offset(hx + s * 0.085f, hy - s * 0.22f)
            // Golden trident crossbar + 3 crystal prongs
            drawArc(Color(0xFFFFCA3A), 15f, 150f, false, Offset(head.x - s * 0.075f, head.y - s * 0.06f), Size(s * 0.15f, s * 0.10f), style = Stroke(s * 0.018f, cap = StrokeCap.Round))
            // Center prong
            drawLine(Color(0xFF67E8F9), head, Offset(head.x + s * 0.025f, head.y - s * 0.115f), s * 0.024f, StrokeCap.Round)
            drawLine(Color.White, head, Offset(head.x + s * 0.025f, head.y - s * 0.115f), s * 0.010f, StrokeCap.Round)
            // Side prongs
            drawLine(Color(0xFF67E8F9), Offset(head.x - s * 0.062f, head.y - s * 0.01f), Offset(head.x - s * 0.052f, head.y - s * 0.095f), s * 0.018f, StrokeCap.Round)
            drawLine(Color(0xFF67E8F9), Offset(head.x + s * 0.068f, head.y + s * 0.015f), Offset(head.x + s * 0.088f, head.y - s * 0.072f), s * 0.018f, StrokeCap.Round)
            drawGemFacet(head, s * 0.024f, Color(0xFF06B6D4), Color.White, Color(0xFFFFCA3A))
            drawFourPointSparkle(Offset(head.x + s * 0.025f, head.y - s * 0.115f), s * 0.024f * pulse, Color.White)
        }

        "held_dragon_staff" -> {
            // Obsidian-and-gold forged shaft
            drawLine(Color(0xFF1E1B24), Offset(hx - s * 0.012f, hy + s * 0.052f), Offset(hx + s * 0.085f, hy - s * 0.23f), s * 0.032f, StrokeCap.Round)
            drawLine(Color(0xFFFFB703), Offset(hx - s * 0.012f, hy + s * 0.052f), Offset(hx + s * 0.085f, hy - s * 0.23f), s * 0.012f, StrokeCap.Round)
            val orb = Offset(hx + s * 0.092f, hy - s * 0.26f)
            // Golden dragon claws gripping fire orb
            drawArc(Color(0xFFFFCA3A), 10f, 160f, false, Offset(orb.x - s * 0.076f, orb.y - s * 0.066f), Size(s * 0.152f, s * 0.145f), style = Stroke(s * 0.020f, cap = StrokeCap.Round))
            // Blazing ember fire-orb + rising flame tongue
            drawCircle(
                Brush.radialGradient(listOf(Color(0x99FF6D00), Color.Transparent), orb, s * 0.135f * pulse),
                s * 0.135f * pulse,
                orb
            )
            drawCircle(
                Brush.radialGradient(listOf(Color(0xFFFFFBEB), Color(0xFFFFCA3A), Color(0xFFEA580C), Color(0xFF991B1B)), Offset(orb.x - s * 0.015f, orb.y - s * 0.015f), s * 0.072f),
                s * 0.064f,
                orb
            )
            drawCircle(Color(0xFFFFCA3A), s * 0.064f, orb, style = Stroke(s * 0.012f))
            drawFourPointSparkle(Offset(orb.x, orb.y - s * 0.082f), s * 0.028f * pulse, Color(0xFFFFF3B0))
        }

        "held_astral_orrery" -> {
            // Starlit celestial golden shaft
            drawLine(Color(0xFF312E81), Offset(hx - s * 0.012f, hy + s * 0.052f), Offset(hx + s * 0.084f, hy - s * 0.225f), s * 0.030f, StrokeCap.Round)
            drawLine(Color(0xFFFFCA3A), Offset(hx - s * 0.012f, hy + s * 0.052f), Offset(hx + s * 0.084f, hy - s * 0.225f), s * 0.014f, StrokeCap.Round)
            val center = Offset(hx + s * 0.095f, hy - s * 0.262f)
            // Soft starlight aura
            drawCircle(Brush.radialGradient(listOf(Color(0x667B61FF), Color.Transparent), center, s * 0.14f * pulse), s * 0.14f * pulse, center)
            // Spinning golden astronomical armillary rings!
            rotate(degrees = phase * 360f * 0.5f, pivot = center) {
                drawOval(Color(0xFFFFCA3A), Offset(center.x - s * 0.095f, center.y - s * 0.042f), Size(s * 0.19f, s * 0.084f), style = Stroke(s * 0.013f))
            }
            rotate(degrees = -phase * 360f * 0.4f + 60f, pivot = center) {
                drawOval(Color(0xFF64DFDF), Offset(center.x - s * 0.085f, center.y - s * 0.036f), Size(s * 0.17f, s * 0.072f), style = Stroke(s * 0.012f))
            }
            // Central glowing sun sphere
            drawCircle(
                Brush.radialGradient(listOf(Color.White, Color(0xFFFFE66D), Color(0xFFD97706)), center, s * 0.044f),
                s * 0.040f,
                center
            )
            // Orbiting miniature sapphire & rose planets!
            val a1 = phase * 2f * PI.toFloat()
            drawCircle(Color(0xFF38BDF8), s * 0.020f, Offset(center.x + cos(a1) * s * 0.092f, center.y + sin(a1) * s * 0.045f))
            drawCircle(Color(0xFFF472B6), s * 0.016f, Offset(center.x - cos(a1) * s * 0.075f, center.y + sin(a1) * s * 0.070f))
        }

        "held_imperial_sceptre" -> {
            // Platinum-and-gold sovereign staff
            drawLine(Color(0xFF475569), Offset(hx - s * 0.012f, hy + s * 0.056f), Offset(hx + s * 0.086f, hy - s * 0.228f), s * 0.034f, StrokeCap.Round)
            drawLine(Color(0xFFF8FAFC), Offset(hx - s * 0.012f, hy + s * 0.056f), Offset(hx + s * 0.086f, hy - s * 0.228f), s * 0.020f, StrokeCap.Round)
            drawLine(Color(0xFFFFCA3A), Offset(hx + s * 0.055f, hy - s * 0.165f), Offset(hx + s * 0.115f, hy - s * 0.185f), s * 0.022f, StrokeCap.Round)

            val top = Offset(hx + s * 0.096f, hy - s * 0.268f)
            // Blinding prismatic aura bursts
            drawCircle(
                Brush.radialGradient(listOf(Color(0x99FFFFFF), Color(0x6664DFDF), Color(0x44F472B6), Color.Transparent), top, s * 0.155f * pulse),
                s * 0.155f * pulse,
                top
            )
            // Sculpted golden lotus cradle
            val cradle = Path().apply {
                moveTo(top.x - s * 0.068f, top.y + s * 0.048f)
                quadraticTo(top.x, top.y + s * 0.085f, top.x + s * 0.068f, top.y + s * 0.048f)
                lineTo(top.x + s * 0.045f, top.y + s * 0.010f)
                lineTo(top.x - s * 0.045f, top.y + s * 0.010f)
                close()
            }
            drawPath(cradle, Color(0xFFFFCA3A))
            drawPath(cradle, Color(0xFF9A5B00), style = Stroke(s * 0.010f))

            // Faceted giant prismatic sovereign diamond
            val diamond = Path().apply {
                moveTo(top.x, top.y - s * 0.086f)
                lineTo(top.x + s * 0.068f, top.y - s * 0.018f)
                lineTo(top.x, top.y + s * 0.058f)
                lineTo(top.x - s * 0.068f, top.y - s * 0.018f)
                close()
            }
            rotate(degrees = sin(phase * 2f * PI.toFloat()) * 6f, pivot = top) {
                drawPath(
                    diamond,
                    Brush.sweepGradient(
                        listOf(Color.White, Color(0xFF67E8F9), Color(0xFFA78BFA), Color(0xFFFF85A2), Color(0xFFFFE66D), Color.White),
                        center = top
                    )
                )
                drawPath(diamond, Color.White, style = Stroke(s * 0.014f, join = StrokeJoin.Round))
            }
            // Orbiting starlight motes
            for (i in 0 until 4) {
                val ang = (phase * 2f * PI).toFloat() + i * (PI.toFloat() * 0.5f)
                drawFourPointSparkle(
                    Offset(top.x + cos(ang) * s * 0.115f, top.y + sin(ang) * s * 0.095f),
                    s * 0.026f * pulse,
                    if (i % 2 == 0) Color.White else Color(0xFFFFE66D)
                )
            }
        }
    }
}
