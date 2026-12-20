package com.example.ui.components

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
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import com.example.domain.gamification.AmphibianBodyPlan
import com.example.domain.gamification.FrogStamp
import com.example.domain.gamification.StampMarking
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Dedicated naturalist Canvas renderer for non-frog amphibian orders:
 * Salamanders, Crested Newts, Axolotls, Blind Cave Olms, Japanese Giant Salamanders,
 * Ringed Caecilians (Order Gymnophiona), and Greater Aquatic Sirens.
 * Also renders body-plan-accurate mystery silhouettes for locked stamps.
 */
internal fun DrawScope.drawNonFrogAmphibian(
    stamp: FrogStamp,
    left: Float,
    top: Float,
    w: Float,
    h: Float,
    pulsePhase: Float
) {
    when (stamp.bodyPlan) {
        AmphibianBodyPlan.SALAMANDER -> drawSalamanderPlate(stamp, left, top, w, h, pulsePhase)
        AmphibianBodyPlan.CRESTED_NEWT -> drawCrestedNewtPlate(stamp, left, top, w, h, pulsePhase)
        AmphibianBodyPlan.AXOLOTL -> drawAxolotlPlate(stamp, left, top, w, h, pulsePhase)
        AmphibianBodyPlan.CAVE_OLM -> drawCaveOlmPlate(stamp, left, top, w, h, pulsePhase)
        AmphibianBodyPlan.GIANT_SALAMANDER -> drawGiantSalamanderPlate(stamp, left, top, w, h)
        AmphibianBodyPlan.CAECILIAN -> drawCaecilianPlate(stamp, left, top, w, h)
        AmphibianBodyPlan.SIREN -> drawSirenPlate(stamp, left, top, w, h, pulsePhase)
        else -> Unit
    }
}

private fun DrawScope.drawSalamanderPlate(
    stamp: FrogStamp,
    left: Float,
    top: Float,
    w: Float,
    h: Float,
    pulsePhase: Float
) {
    val body = Color(stamp.bodyColorHex)
    val accent = Color(stamp.accentColorHex)
    val belly = Color(stamp.bellyColorHex)
    val eye = Color(stamp.eyeColorHex)
    val bodyLight = lerp(body, Color.White, 0.30f)
    val bodyDark = lerp(body, Color(0xFF0A0D12), 0.38f)
    val ink = Color(0xFF111916).copy(alpha = 0.84f)

    val cx = left + w * 0.50f
    val cy = top + h * 0.57f

    // Mythic radiant aura for Imperial Koi & Solar Phoenix Salamanders
    if (stamp.marking == StampMarking.SOLAR_PHOENIX_PLUMES || stamp.marking == StampMarking.KOI_CALICO_SAKURA) {
        val pulse = 0.88f + 0.12f * sin(pulsePhase)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(accent.copy(alpha = 0.52f), Color.Transparent),
                center = Offset(cx, cy - h * 0.04f),
                radius = w * 0.48f * pulse
            ),
            radius = w * 0.48f * pulse,
            center = Offset(cx, cy - h * 0.04f)
        )
    }

    // Contact shadow
    drawOval(
        brush = Brush.radialGradient(
            listOf(Color(0xFF09120E).copy(alpha = 0.38f), Color.Transparent),
            center = Offset(cx, cy + h * 0.22f),
            radius = w * 0.42f
        ),
        topLeft = Offset(cx - w * 0.40f, cy + h * 0.14f),
        size = Size(w * 0.80f, h * 0.16f)
    )

    // Sweeping sinuous S-curved salamander body + tail (head left-upper, curving tail right)
    val bodyPath = Path().apply {
        // Rounded salamander snout at left
        moveTo(left + w * 0.14f, cy - h * 0.06f)
        // Upper crown & neck arching gracefully
        cubicTo(left + w * 0.14f, cy - h * 0.22f, left + w * 0.34f, cy - h * 0.22f, left + w * 0.46f, cy - h * 0.12f)
        // Torso back flowing into sweeping upward-curled tail!
        cubicTo(left + w * 0.62f, cy - h * 0.04f, left + w * 0.72f, cy - h * 0.18f, left + w * 0.84f, cy - h * 0.30f)
        // Tapered tail tip
        quadraticTo(left + w * 0.90f, cy - h * 0.32f, left + w * 0.88f, cy - h * 0.22f)
        // Underside of sweeping tail
        cubicTo(left + w * 0.80f, cy - h * 0.02f, left + w * 0.68f, cy + h * 0.16f, left + w * 0.52f, cy + h * 0.14f)
        // Rounded tummy to throat & lower jaw
        cubicTo(left + w * 0.38f, cy + h * 0.14f, left + w * 0.24f, cy + h * 0.08f, left + w * 0.16f, cy + h * 0.02f)
        quadraticTo(left + w * 0.12f, cy - h * 0.02f, left + w * 0.14f, cy - h * 0.06f)
        close()
    }

    // Back-side far limbs
    val farFront = Offset(left + w * 0.36f, cy + h * 0.04f)
    val farHind = Offset(left + w * 0.60f, cy + h * 0.08f)
    listOf(farFront to Offset(farFront.x - w * 0.05f, farFront.y + h * 0.16f), farHind to Offset(farHind.x + w * 0.05f, farHind.y + h * 0.14f)).forEach { (a, b) ->
        drawLine(bodyDark, a, b, w * 0.052f, StrokeCap.Round)
    }

    // Solar Phoenix blazing flame dorsal plumes behind body
    if (stamp.marking == StampMarking.SOLAR_PHOENIX_PLUMES) {
        val flicker = sin(pulsePhase * 2f) * h * 0.025f
        val plume = Path().apply {
            moveTo(left + w * 0.24f, cy - h * 0.16f)
            quadraticTo(left + w * 0.30f, cy - h * 0.36f + flicker, left + w * 0.42f, cy - h * 0.16f)
            quadraticTo(left + w * 0.52f, cy - h * 0.34f - flicker, left + w * 0.62f, cy - h * 0.12f)
            quadraticTo(left + w * 0.74f, cy - h * 0.38f + flicker, left + w * 0.85f, cy - h * 0.28f)
            lineTo(left + w * 0.70f, cy - h * 0.04f)
            close()
        }
        drawPath(plume, Brush.verticalGradient(listOf(Color(0xFFFFF8DC), Color(0xFFFFCA3A), Color(0xFFF94144))))
    }

    // Imperial Koi golden flowing tail ribbon
    if (stamp.marking == StampMarking.KOI_CALICO_SAKURA) {
        val fin = Path().apply {
            moveTo(left + w * 0.56f, cy - h * 0.08f)
            quadraticTo(left + w * 0.74f, cy - h * 0.34f, left + w * 0.90f, cy - h * 0.30f)
            quadraticTo(left + w * 0.84f, cy - h * 0.06f, left + w * 0.64f, cy + h * 0.06f)
            close()
        }
        drawPath(fin, Brush.linearGradient(listOf(Color(0x99FFF3B0), Color(0x88FFB3C6), Color(0xAAFFCA3A))))
    }

    // Volumetric 3D salamander torso fill
    drawPath(
        path = bodyPath,
        brush = Brush.radialGradient(
            colors = listOf(bodyLight, body, bodyDark),
            center = Offset(left + w * 0.36f, cy - h * 0.10f),
            radius = w * 0.58f
        )
    )

    clipPath(bodyPath) {
        // Subtle belly underside tint
        drawOval(
            color = belly.copy(alpha = 0.58f),
            topLeft = Offset(left + w * 0.22f, cy + h * 0.03f),
            size = Size(w * 0.48f, h * 0.14f)
        )

        // Species-specific salamander markings!
        when (stamp.marking) {
            StampMarking.YELLOW_POLKA_ROWS -> {
                // Neat twin rows of sunny yellow polka dots along obsidian back & tail
                val dots = listOf(
                    0.26f to -0.11f, 0.36f to -0.10f, 0.46f to -0.05f, 0.56f to 0.00f,
                    0.66f to -0.02f, 0.76f to -0.12f, 0.83f to -0.22f,
                    0.32f to -0.02f, 0.44f to 0.03f, 0.58f to 0.06f
                )
                dots.forEachIndexed { idx, (dx, dy) ->
                    val r = w * if (idx < 7) 0.034f else 0.024f
                    drawCircle(accent, r, Offset(left + w * dx, cy + h * dy))
                }
            }
            StampMarking.SCARLET_JEWEL_EFT -> {
                // Iconic black-ringed scarlet crimson spots along vivid tangerine body!
                val jewels = listOf(0.32f to -0.10f, 0.44f to -0.04f, 0.55f to 0.00f, 0.66f to -0.03f, 0.76f to -0.12f)
                jewels.forEach { (jx, jy) ->
                    val c = Offset(left + w * jx, cy + h * jy)
                    drawCircle(Color(0xFF1A1412), w * 0.038f, c)
                    drawCircle(accent, w * 0.027f, c)
                    drawCircle(Color.White.copy(alpha = 0.55f), w * 0.009f, Offset(c.x - w * 0.008f, c.y - w * 0.008f))
                }
            }
            StampMarking.MOLTEN_FIRE_FLAMES -> {
                // Bold molten-gold irregular fire-salamander stripes & blotches!
                val stripe = Path().apply {
                    moveTo(left + w * 0.24f, cy - h * 0.14f)
                    quadraticTo(left + w * 0.38f, cy - h * 0.04f, left + w * 0.52f, cy - h * 0.06f)
                    quadraticTo(left + w * 0.68f, cy - h * 0.02f, left + w * 0.82f, cy - h * 0.22f)
                }
                drawPath(stripe, accent, style = Stroke(w * 0.056f, cap = StrokeCap.Round))
                drawOval(accent, Offset(left + w * 0.32f, cy - h * 0.02f), Size(w * 0.11f, h * 0.07f))
                drawOval(accent, Offset(left + w * 0.54f, cy + h * 0.02f), Size(w * 0.12f, h * 0.07f))
            }
            StampMarking.KOI_CALICO_SAKURA -> {
                // Kohaku / Sanke vermilion crimson & sumi-black calico patches on porcelain white!
                drawOval(accent, Offset(left + w * 0.18f, cy - h * 0.18f), Size(w * 0.16f, h * 0.12f))
                drawOval(accent, Offset(left + w * 0.42f, cy - h * 0.12f), Size(w * 0.20f, h * 0.15f))
                drawOval(accent, Offset(left + w * 0.70f, cy - h * 0.24f), Size(w * 0.16f, h * 0.14f))
                drawCircle(Color(0xFF1A1C24), w * 0.036f, Offset(left + w * 0.38f, cy + h * 0.03f))
                drawCircle(Color(0xFF1A1C24), w * 0.032f, Offset(left + w * 0.64f, cy - h * 0.02f))
                drawCircle(Color(0xFFFFCA3A), w * 0.022f, Offset(left + w * 0.25f, cy - h * 0.14f))
            }
            StampMarking.SOLAR_PHOENIX_PLUMES -> {
                // Incandescent golden solar chevron streaks along crimson body
                val glowLine = Path().apply {
                    moveTo(left + w * 0.24f, cy - h * 0.10f)
                    quadraticTo(left + w * 0.50f, cy + h * 0.04f, left + w * 0.84f, cy - h * 0.24f)
                }
                drawPath(glowLine, accent, style = Stroke(w * 0.038f, cap = StrokeCap.Round))
                drawPath(glowLine, Color(0xFFFFF8DC), style = Stroke(w * 0.014f, cap = StrokeCap.Round))
            }
            else -> Unit
        }

        // Glossy wet salamander highlight along spine
        val sheen = Path().apply {
            moveTo(left + w * 0.20f, cy - h * 0.14f)
            quadraticTo(left + w * 0.44f, cy - h * 0.12f, left + w * 0.72f, cy - h * 0.12f)
        }
        drawPath(sheen, Color.White.copy(alpha = 0.35f), style = Stroke(w * 0.022f, cap = StrokeCap.Round))
    }

    drawPath(bodyPath, ink, style = Stroke(w * 0.015f, join = StrokeJoin.Round))

    // Near-side foreground sprawling salamander legs + 4 dainty toes
    val legColor = if (stamp.marking == StampMarking.MOLTEN_FIRE_FLAMES) lerp(body, accent, 0.28f) else body
    listOf(
        Offset(left + w * 0.30f, cy + h * 0.04f) to Offset(left + w * 0.25f, cy + h * 0.21f),
        Offset(left + w * 0.55f, cy + h * 0.07f) to Offset(left + w * 0.59f, cy + h * 0.22f)
    ).forEach { (hip, foot) ->
        drawLine(ink, hip, foot, w * 0.068f, StrokeCap.Round)
        drawLine(legColor, hip, foot, w * 0.046f, StrokeCap.Round)
        listOf(-0.04f to 0.03f, 0f to 0.04f, 0.04f to 0.02f).forEach { (tx, ty) ->
            drawLine(legColor, foot, Offset(foot.x + w * tx, foot.y + h * ty), w * 0.018f, StrokeCap.Round)
        }
    }

    // Expressive glossy amphibian eye & gentle smile at left snout
    val eyeCenter = Offset(left + w * 0.22f, cy - h * 0.11f)
    drawCircle(ink, w * 0.046f, eyeCenter)
    drawCircle(eye, w * 0.038f, eyeCenter)
    drawCircle(Color(0xFF0A0C10), w * 0.022f, eyeCenter)
    drawCircle(Color.White, w * 0.012f, Offset(eyeCenter.x - w * 0.011f, eyeCenter.y - w * 0.011f))
    // Smile line
    drawLine(ink, Offset(left + w * 0.14f, cy - h * 0.02f), Offset(left + w * 0.24f, cy - h * 0.01f), w * 0.012f, StrokeCap.Round)
}

private fun DrawScope.drawCrestedNewtPlate(
    stamp: FrogStamp,
    left: Float,
    top: Float,
    w: Float,
    h: Float,
    pulsePhase: Float
) {
    val body = Color(stamp.bodyColorHex)
    val accent = Color(stamp.accentColorHex)
    val belly = Color(stamp.bellyColorHex)
    val eye = Color(stamp.eyeColorHex)
    val bodyLight = lerp(body, Color.White, 0.28f)
    val bodyDark = lerp(body, Color(0xFF090E0C), 0.36f)
    val ink = Color(0xFF101A15).copy(alpha = 0.85f)

    val cx = left + w * 0.50f
    val cy = top + h * 0.60f
    val isDragon = stamp.marking == StampMarking.IMPERIAL_JADE_DRAGON
    val isComet = stamp.marking == StampMarking.OPALINE_COMET_CREST
    val isGreatCrested = stamp.marking == StampMarking.DRAGON_SAWTOOTH_CREST

    if (isDragon || isComet) {
        val pulse = 0.88f + 0.12f * sin(pulsePhase)
        val auraColors = if (isComet) {
            listOf(Color(0x6680FFDB), Color(0x44A78BFA), Color.Transparent)
        } else {
            listOf(Color(0x66FFCA3A), Color(0x3310B981), Color.Transparent)
        }
        drawCircle(
            brush = Brush.radialGradient(
                auraColors,
                center = Offset(cx, cy - h * 0.08f),
                radius = w * 0.52f * pulse
            ),
            radius = w * 0.52f * pulse,
            center = Offset(cx, cy - h * 0.08f)
        )
    }

    // Prominent scalloped / saw-tooth aquatic dorsal & tail crest!
    val crestPath = Path().apply {
        moveTo(left + w * 0.26f, cy - h * 0.12f)
        val peaks = if (isGreatCrested || isDragon || isComet) 7 else 5
        val crestH = when {
            isComet -> h * 0.24f
            isDragon -> h * 0.23f
            isGreatCrested -> h * 0.19f
            else -> h * 0.12f
        }
        for (i in 0 until peaks) {
            val tMid = (i + 0.5f) / peaks
            val t1 = (i + 1f) / peaks
            val xMid = left + w * (0.28f + tMid * 0.56f)
            val x1 = left + w * (0.28f + t1 * 0.56f)
            val baseArcY = cy - h * (0.12f + sin(tMid * PI.toFloat()) * 0.06f)
            val tipY = baseArcY - crestH * (0.55f + 0.45f * sin(tMid * PI.toFloat()))
            if (isGreatCrested || isDragon || isComet) {
                lineTo(xMid, tipY)
                lineTo(x1, baseArcY - h * 0.02f)
            } else {
                quadraticTo(xMid, tipY, x1, baseArcY)
            }
        }
        lineTo(left + w * 0.86f, cy - h * 0.06f)
        lineTo(left + w * 0.28f, cy - h * 0.02f)
        close()
    }
    val crestBrush = when {
        isComet -> Brush.verticalGradient(listOf(Color(0xFFFFF8DC), Color(0xFF80FFDB), Color(0xFFA78BFA), Color(0xFF4C1D95)))
        isDragon -> Brush.verticalGradient(listOf(Color(0xFFFFE57F), Color(0xFF2DD4BF), Color(0xFF0F9D6E)))
        isGreatCrested -> Brush.verticalGradient(listOf(Color(0xFF525A66), Color(0xFF2B2F36)))
        else -> Brush.verticalGradient(listOf(Color(0xFFD4B06A), Color(0xFF8C6D38)))
    }
    drawPath(crestPath, crestBrush)
    drawPath(crestPath, ink, style = Stroke(w * 0.012f, join = StrokeJoin.Round))

    // Lower aquatic tail fin
    val tailFin = Path().apply {
        moveTo(left + w * 0.56f, cy + h * 0.08f)
        quadraticTo(left + w * 0.78f, cy + h * 0.18f, left + w * 0.90f, cy - h * 0.04f)
        lineTo(left + w * 0.62f, cy)
        close()
    }
    drawPath(tailFin, lerp(body, belly, 0.35f).copy(alpha = 0.85f))

    // Newt body & head profile
    val bodyPath = Path().apply {
        moveTo(left + w * 0.12f, cy - h * 0.04f)
        cubicTo(left + w * 0.14f, cy - h * 0.18f, left + w * 0.34f, cy - h * 0.18f, left + w * 0.50f, cy - h * 0.08f)
        cubicTo(left + w * 0.68f, cy - h * 0.02f, left + w * 0.82f, cy - h * 0.12f, left + w * 0.90f, cy - h * 0.04f)
        cubicTo(left + w * 0.80f, cy + h * 0.08f, left + w * 0.66f, cy + h * 0.10f, left + w * 0.50f, cy + h * 0.12f)
        cubicTo(left + w * 0.34f, cy + h * 0.14f, left + w * 0.16f, cy + h * 0.06f, left + w * 0.12f, cy - h * 0.04f)
        close()
    }
    drawPath(bodyPath, Brush.radialGradient(listOf(bodyLight, body, bodyDark), Offset(left + w * 0.36f, cy - h * 0.06f), w * 0.56f))

    clipPath(bodyPath) {
        // Vibrant orange / jade underside belly band
        drawRect(
            brush = Brush.verticalGradient(listOf(Color.Transparent, belly)),
            topLeft = Offset(left + w * 0.18f, cy + h * 0.01f),
            size = Size(w * 0.46f, h * 0.14f)
        )
        when (stamp.marking) {
            StampMarking.SMOOTH_NEWT_BELLY_SPOTS -> {
                listOf(0.28f to -0.06f, 0.38f to -0.04f, 0.48f to -0.02f, 0.34f to 0.06f, 0.45f to 0.07f, 0.56f to 0.03f).forEach { (sx, sy) ->
                    drawCircle(accent, w * 0.024f, Offset(left + w * sx, cy + h * sy))
                }
            }
            StampMarking.DRAGON_SAWTOOTH_CREST -> {
                // Iconic shimmering silver-white tail flash & tiny white cheek flecks!
                drawOval(accent, Offset(left + w * 0.62f, cy - h * 0.04f), Size(w * 0.22f, h * 0.065f))
                listOf(0.24f to 0.02f, 0.30f to 0.05f, 0.36f to 0.03f, 0.42f to 0.06f).forEach { (wx, wy) ->
                    drawCircle(Color.White.copy(alpha = 0.78f), w * 0.011f, Offset(left + w * wx, cy + h * wy))
                }
            }
            StampMarking.IMPERIAL_JADE_DRAGON -> {
                // Sculpted golden imperial dragon scales along emerald flank
                for (i in 0..5) {
                    val sx = left + w * (0.28f + i * 0.09f)
                    val sy = cy - h * 0.04f + (i % 2) * h * 0.05f
                    drawArc(accent, 0f, 180f, false, Offset(sx - w * 0.04f, sy - w * 0.025f), Size(w * 0.08f, w * 0.05f), style = Stroke(w * 0.012f))
                }
            }
            StampMarking.OPALINE_COMET_CREST -> {
                // Iridescent comet-tail stardust streak flowing along flank into sweeping tail!
                val cometRibbon = Path().apply {
                    moveTo(left + w * 0.26f, cy - h * 0.05f)
                    cubicTo(left + w * 0.46f, cy + h * 0.03f, left + w * 0.68f, cy - h * 0.04f, left + w * 0.88f, cy - h * 0.04f)
                }
                drawPath(cometRibbon, Brush.horizontalGradient(listOf(Color(0xFFFFF8DC), Color(0xFF80FFDB), Color(0xFFE0AAFF))), style = Stroke(w * 0.034f, cap = StrokeCap.Round))
                listOf(0.32f to -0.02f, 0.46f to 0.03f, 0.62f to -0.01f, 0.76f to -0.03f).forEachIndexed { idx, (sx, sy) ->
                    val tw = 0.7f + 0.3f * sin(pulsePhase + idx)
                    drawStampTinyStar(Offset(left + w * sx, cy + h * sy), w * 0.022f * tw, Color(0xFFFFF8DC))
                }
            }
            else -> Unit
        }
    }
    drawPath(bodyPath, ink, style = Stroke(w * 0.015f, join = StrokeJoin.Round))

    // Jade Dragon twin golden whiskers OR Opaline Comet stardust streamers!
    if (isDragon || isComet) {
        val wisp = sin(pulsePhase) * h * 0.025f
        val whiskerColor = if (isComet) Color(0xFF80FFDB) else accent
        val whisker1 = Path().apply {
            moveTo(left + w * 0.16f, cy - h * 0.04f)
            cubicTo(left + w * 0.08f, cy - h * 0.16f + wisp, left + w * 0.20f, cy - h * 0.28f - wisp, left + w * 0.32f, cy - h * 0.26f)
        }
        val whisker2 = Path().apply {
            moveTo(left + w * 0.16f, cy + h * 0.01f)
            cubicTo(left + w * 0.06f, cy + h * 0.08f - wisp, left + w * 0.10f, cy + h * 0.18f + wisp, left + w * 0.20f, cy + h * 0.16f)
        }
        drawPath(whisker1, whiskerColor, style = Stroke(w * 0.018f, cap = StrokeCap.Round))
        drawPath(whisker2, whiskerColor, style = Stroke(w * 0.015f, cap = StrokeCap.Round))
    }

    // Dainty sprawling newt limbs
    listOf(
        Offset(left + w * 0.30f, cy + h * 0.05f) to Offset(left + w * 0.24f, cy + h * 0.20f),
        Offset(left + w * 0.54f, cy + h * 0.06f) to Offset(left + w * 0.59f, cy + h * 0.20f)
    ).forEach { (hip, foot) ->
        drawLine(ink, hip, foot, w * 0.058f, StrokeCap.Round)
        drawLine(body, hip, foot, w * 0.038f, StrokeCap.Round)
    }

    // Glowing eye
    val eyeC = Offset(left + w * 0.21f, cy - h * 0.08f)
    drawCircle(ink, w * 0.044f, eyeC)
    drawCircle(eye, w * 0.036f, eyeC)
    drawCircle(Color(0xFF0A0D10), w * 0.019f, eyeC)
    drawCircle(Color.White, w * 0.011f, Offset(eyeC.x - w * 0.010f, eyeC.y - w * 0.010f))
}

private fun DrawScope.drawAxolotlPlate(
    stamp: FrogStamp,
    left: Float,
    top: Float,
    w: Float,
    h: Float,
    pulsePhase: Float
) {
    val body = Color(stamp.bodyColorHex)
    val accent = Color(stamp.accentColorHex)
    val belly = Color(stamp.bellyColorHex)
    val eye = Color(stamp.eyeColorHex)
    val bodyLight = lerp(body, Color.White, 0.35f)
    val bodyDark = lerp(body, Color(0xFF281230), 0.28f)
    val ink = Color(0xFF1F1629).copy(alpha = 0.80f)

    val cx = left + w * 0.50f
    val cy = top + h * 0.56f
    val isCosmic = stamp.marking == StampMarking.COSMIC_NEBULA_AXOLOTL

    if (isCosmic) {
        val glow = 0.85f + 0.15f * sin(pulsePhase)
        drawCircle(
            brush = Brush.radialGradient(listOf(accent.copy(alpha = 0.55f), body.copy(alpha = 0.25f), Color.Transparent), Offset(cx, cy - h * 0.06f), w * 0.50f * glow),
            radius = w * 0.50f * glow,
            center = Offset(cx, cy - h * 0.06f)
        )
    }

    // Translucent ribbon tail sweeping behind right side!
    val tailPath = Path().apply {
        moveTo(cx + w * 0.14f, cy + h * 0.08f)
        cubicTo(cx + w * 0.38f, cy + h * 0.04f, cx + w * 0.44f, cy - h * 0.20f, cx + w * 0.30f, cy - h * 0.28f)
        cubicTo(cx + w * 0.24f, cy - h * 0.14f, cx + w * 0.26f, cy + h * 0.16f, cx + w * 0.06f, cy + h * 0.24f)
        close()
    }
    drawPath(tailPath, Brush.linearGradient(listOf(body.copy(alpha = 0.85f), accent.copy(alpha = 0.50f))))
    drawPath(tailPath, ink.copy(alpha = 0.55f), style = Stroke(w * 0.011f))

    // 6 Iconic feathery external gill fronds (3 left, 3 right)!
    val gillSway = sin(pulsePhase) * h * 0.018f
    listOf(-1f, 1f).forEach { dir ->
        listOf(-0.26f to -0.22f, -0.34f to -0.10f, -0.30f to 0.02f).forEachIndexed { idx, (gx, gy) ->
            val root = Offset(cx + dir * w * 0.18f, cy + h * (gy * 0.6f - 0.06f))
            val tip = Offset(cx + dir * w * (abs(gx) + 0.14f), cy + h * gy + (if (idx == 0) gillSway else -gillSway * 0.6f))
            drawLine(ink.copy(alpha = 0.65f), root, tip, w * 0.044f, StrokeCap.Round)
            drawLine(accent, root, tip, w * 0.030f, StrokeCap.Round)
            // Delicate feathery gill filaments along each stalk
            for (f in 1..3) {
                val t = f / 4f
                val px = root.x + (tip.x - root.x) * t
                val py = root.y + (tip.y - root.y) * t
                drawLine(lerp(accent, Color.White, 0.30f), Offset(px, py), Offset(px + dir * w * 0.025f, py - h * 0.036f), w * 0.012f, StrokeCap.Round)
                drawLine(lerp(accent, Color.White, 0.22f), Offset(px, py), Offset(px + dir * w * 0.020f, py + h * 0.034f), w * 0.012f, StrokeCap.Round)
            }
        }
    }

    // Soft plump seated axolotl torso
    drawOval(
        brush = Brush.radialGradient(listOf(bodyLight, body, bodyDark), Offset(cx - w * 0.06f, cy + h * 0.08f), w * 0.34f),
        topLeft = Offset(cx - w * 0.22f, cy + h * 0.02f),
        size = Size(w * 0.44f, h * 0.30f)
    )
    drawOval(ink, Offset(cx - w * 0.22f, cy + h * 0.02f), Size(w * 0.44f, h * 0.30f), style = Stroke(w * 0.013f))
    // Soft belly glow
    drawOval(belly.copy(alpha = 0.85f), Offset(cx - w * 0.13f, cy + h * 0.09f), Size(w * 0.26f, h * 0.19f))

    // Cute tiny legs
    listOf(-1f, 1f).forEach { dir ->
        val armStart = Offset(cx + dir * w * 0.17f, cy + h * 0.16f)
        val armEnd = Offset(cx + dir * w * 0.26f, cy + h * 0.26f)
        drawLine(ink, armStart, armEnd, w * 0.056f, StrokeCap.Round)
        drawLine(body, armStart, armEnd, w * 0.038f, StrokeCap.Round)
    }

    // Wide adorable rounded axolotl head!
    val headRect = Offset(cx - w * 0.26f, cy - h * 0.24f)
    val headSize = Size(w * 0.52f, h * 0.34f)
    drawOval(
        brush = Brush.radialGradient(listOf(bodyLight, body, bodyDark), Offset(cx - w * 0.08f, cy - h * 0.14f), w * 0.34f),
        topLeft = headRect,
        size = headSize
    )
    drawOval(ink, headRect, headSize, style = Stroke(w * 0.014f))

    // Cosmic star constellation markings on Starlight Crystal Axolotl (#32)!
    if (isCosmic) {
        drawStampTinyStar(Offset(cx, cy - h * 0.14f), w * 0.042f, Color(0xFFFFF8DC))
        drawStampTinyStar(Offset(cx - w * 0.08f, cy + h * 0.16f), w * 0.030f, Color(0xFF80FFDB))
        drawStampTinyStar(Offset(cx + w * 0.10f, cy + h * 0.20f), w * 0.028f, Color(0xFFFFE66D))
        drawLine(Color(0x9980FFDB), Offset(cx - w * 0.08f, cy + h * 0.16f), Offset(cx + w * 0.10f, cy + h * 0.20f), w * 0.009f)
    } else {
        // Rosy blush cheeks for Pink Mexican Axolotl (#13)
        drawCircle(accent.copy(alpha = 0.26f), w * 0.055f, Offset(cx - w * 0.15f, cy - h * 0.04f))
        drawCircle(accent.copy(alpha = 0.26f), w * 0.055f, Offset(cx + w * 0.15f, cy - h * 0.04f))
    }

    // Iconic wide-set bright bead eyes + signature axolotl wide gentle smile!
    listOf(-1f, 1f).forEach { dir ->
        val ex = cx + dir * w * 0.135f
        val ey = cy - h * 0.09f
        drawCircle(eye, w * 0.042f, Offset(ex, ey))
        if (isCosmic) {
            drawCircle(Color(0xFFFFF8DC), w * 0.018f, Offset(ex - w * 0.010f, ey - w * 0.012f))
        } else {
            drawCircle(Color.White, w * 0.015f, Offset(ex - w * 0.012f, ey - w * 0.012f))
        }
    }
    val smile = Path().apply {
        moveTo(cx - w * 0.11f, cy - h * 0.02f)
        quadraticTo(cx, cy + h * 0.055f, cx + w * 0.11f, cy - h * 0.02f)
    }
    drawPath(smile, ink, style = Stroke(w * 0.015f, cap = StrokeCap.Round))
}

private fun DrawScope.drawCaveOlmPlate(
    stamp: FrogStamp,
    left: Float,
    top: Float,
    w: Float,
    h: Float,
    pulsePhase: Float
) {
    val body = Color(stamp.bodyColorHex)
    val accent = Color(stamp.accentColorHex)
    val belly = Color(stamp.bellyColorHex)
    val bodyLight = lerp(body, Color.White, 0.45f)
    val ink = Color(0xFF4A3548).copy(alpha = 0.65f)

    val cy = top + h * 0.56f
    // Ghostly bioluminescent shimmer behind the Blind Cave Olm
    val glow = 0.78f + 0.22f * sin(pulsePhase)
    drawOval(
        brush = Brush.radialGradient(listOf(Color(0x5580FFDB).copy(alpha = 0.45f * glow), Color.Transparent), Offset(left + w * 0.50f, cy), w * 0.48f),
        topLeft = Offset(left + w * 0.04f, cy - h * 0.26f),
        size = Size(w * 0.92f, h * 0.52f)
    )

    // Graceful elongated pearlescent serpentine S-ribbon body (Proteus anguinus)
    val olmPath = Path().apply {
        moveTo(left + w * 0.12f, cy - h * 0.02f)
        // Blunt elongated pearly snout & long slender neck
        cubicTo(left + w * 0.14f, cy - h * 0.12f, left + w * 0.28f, cy - h * 0.14f, left + w * 0.42f, cy - h * 0.04f)
        cubicTo(left + w * 0.58f, cy + h * 0.08f, left + w * 0.72f, cy - h * 0.18f, left + w * 0.88f, cy - h * 0.12f)
        // Translucent paddle tail tip
        quadraticTo(left + w * 0.92f, cy - h * 0.06f, left + w * 0.86f, cy + h * 0.00f)
        cubicTo(left + w * 0.72f, cy - h * 0.02f, left + w * 0.56f, cy + h * 0.20f, left + w * 0.40f, cy + h * 0.08f)
        cubicTo(left + w * 0.28f, cy - h * 0.02f, left + w * 0.16f, cy + h * 0.06f, left + w * 0.12f, cy - h * 0.02f)
        close()
    }
    drawPath(olmPath, Brush.linearGradient(listOf(bodyLight, body, belly)))
    drawPath(olmPath, ink, style = Stroke(w * 0.013f, join = StrokeJoin.Round))

    // Iconic tiny crimson feathery external gill tufts right behind the head!
    listOf(-0.04f, 0.02f).forEach { gy ->
        val root = Offset(left + w * 0.27f, cy + h * (gy - 0.06f))
        val tip1 = Offset(root.x + w * 0.055f, root.y - h * 0.095f)
        val tip2 = Offset(root.x + w * 0.075f, root.y - h * 0.055f)
        drawLine(accent, root, tip1, w * 0.022f, StrokeCap.Round)
        drawLine(accent, root, tip2, w * 0.018f, StrokeCap.Round)
    }

    // Tiny vestigial slender limbs (3 toes front, 2 toes back!)
    drawLine(body, Offset(left + w * 0.34f, cy + h * 0.03f), Offset(left + w * 0.32f, cy + h * 0.14f), w * 0.024f, StrokeCap.Round)
    drawLine(body, Offset(left + w * 0.62f, cy + h * 0.08f), Offset(left + w * 0.65f, cy + h * 0.18f), w * 0.024f, StrokeCap.Round)

    // Blind cave salamander — subtle pale recessed eye dot (no big pupil!)
    drawCircle(Color(0xFFC98CA7), w * 0.014f, Offset(left + w * 0.19f, cy - h * 0.05f))
}

private fun DrawScope.drawGiantSalamanderPlate(
    stamp: FrogStamp,
    left: Float,
    top: Float,
    w: Float,
    h: Float
) {
    val body = Color(stamp.bodyColorHex)
    val accent = Color(stamp.accentColorHex)
    val belly = Color(stamp.bellyColorHex)
    val bodyLight = lerp(body, Color.White, 0.24f)
    val bodyDark = lerp(body, Color(0xFF120C09), 0.42f)
    val ink = Color(0xFF1C1410).copy(alpha = 0.85f)

    val cy = top + h * 0.58f

    // Broad, heavy, majestic Japanese Giant Salamander curving across river boulders
    val giantPath = Path().apply {
        // Wide flattened paddle head at left
        moveTo(left + w * 0.10f, cy - h * 0.02f)
        cubicTo(left + w * 0.10f, cy - h * 0.22f, left + w * 0.34f, cy - h * 0.24f, left + w * 0.50f, cy - h * 0.14f)
        // Heavy wrinkly torso into broad muscular river paddle tail
        cubicTo(left + w * 0.66f, cy - h * 0.06f, left + w * 0.78f, cy - h * 0.20f, left + w * 0.89f, cy - h * 0.12f)
        quadraticTo(left + w * 0.93f, cy - h * 0.02f, left + w * 0.86f, cy + h * 0.08f)
        cubicTo(left + w * 0.72f, cy + h * 0.18f, left + w * 0.56f, cy + h * 0.16f, left + w * 0.42f, cy + h * 0.16f)
        cubicTo(left + w * 0.26f, cy + h * 0.16f, left + w * 0.10f, cy + h * 0.10f, left + w * 0.10f, cy - h * 0.02f)
        close()
    }
    drawPath(giantPath, Brush.radialGradient(listOf(bodyLight, body, bodyDark), Offset(left + w * 0.34f, cy - h * 0.08f), w * 0.56f))

    clipPath(giantPath) {
        // Signature river-stone mottled blotches & fleshy lateral skin folds!
        listOf(
            Triple(0.24f, -0.08f, 0.060f), Triple(0.38f, -0.10f, 0.068f), Triple(0.52f, -0.02f, 0.064f),
            Triple(0.68f, -0.04f, 0.062f), Triple(0.80f, -0.06f, 0.052f), Triple(0.42f, 0.06f, 0.054f)
        ).forEach { (mx, my, mr) ->
            drawOval(accent.copy(alpha = 0.75f), Offset(left + w * (mx - mr), cy + h * (my - mr * 0.7f)), Size(w * mr * 2f, h * mr * 1.4f))
        }
        // Wavy oxygen-absorbing lateral skin fold ribbon
        val fold = Path().apply {
            moveTo(left + w * 0.26f, cy + h * 0.04f)
            cubicTo(left + w * 0.38f, cy + h * 0.11f, left + w * 0.48f, cy + h * 0.01f, left + w * 0.62f, cy + h * 0.08f)
        }
        drawPath(fold, belly.copy(alpha = 0.65f), style = Stroke(w * 0.022f, cap = StrokeCap.Round))
    }
    drawPath(giantPath, ink, style = Stroke(w * 0.016f, join = StrokeJoin.Round))

    // Heavy stout river-gripping legs
    listOf(
        Offset(left + w * 0.30f, cy + h * 0.10f) to Offset(left + w * 0.25f, cy + h * 0.24f),
        Offset(left + w * 0.56f, cy + h * 0.11f) to Offset(left + w * 0.60f, cy + h * 0.24f)
    ).forEach { (a, b) ->
        drawLine(ink, a, b, w * 0.088f, StrokeCap.Round)
        drawLine(body, a, b, w * 0.064f, StrokeCap.Round)
    }

    // Tiny lidless bead eyes set wide on flat broad head + sensory head tubercles
    drawCircle(Color(0xFF14100E), w * 0.024f, Offset(left + w * 0.18f, cy - h * 0.09f))
    drawCircle(Color.White.copy(alpha = 0.8f), w * 0.008f, Offset(left + w * 0.175f, cy - h * 0.095f))
    drawCircle(Color(0xFF14100E), w * 0.020f, Offset(left + w * 0.27f, cy - h * 0.13f))
    drawLine(ink, Offset(left + w * 0.11f, cy + h * 0.02f), Offset(left + w * 0.24f, cy + h * 0.04f), w * 0.014f, StrokeCap.Round)
}

private fun DrawScope.drawCaecilianPlate(
    stamp: FrogStamp,
    left: Float,
    top: Float,
    w: Float,
    h: Float
) {
    val body = Color(stamp.bodyColorHex)
    val accent = Color(stamp.accentColorHex)
    val bodyLight = lerp(body, Color.White, 0.32f)
    val bodyDark = lerp(body, Color(0xFF0A1020), 0.42f)
    val ink = Color(0xFF0F172A).copy(alpha = 0.85f)

    val cx = left + w * 0.50f
    val cy = top + h * 0.56f

    // Coiled glossy Ringed Caecilian (Siphonops annulatus — legless amphibian!)
    val coilPath = Path().apply {
        moveTo(left + w * 0.18f, cy + h * 0.20f)
        cubicTo(left + w * 0.06f, cy - h * 0.02f, left + w * 0.28f, cy - h * 0.30f, left + w * 0.58f, cy - h * 0.22f)
        cubicTo(left + w * 0.86f, cy - h * 0.14f, left + w * 0.88f, cy + h * 0.18f, left + w * 0.56f, cy + h * 0.22f)
        cubicTo(left + w * 0.34f, cy + h * 0.24f, left + w * 0.28f, cy + h * 0.04f, left + w * 0.48f, cy - h * 0.02f)
    }

    // Thick glossy cylindrical coil outline + volumetric body fill
    drawPath(coilPath, ink, style = Stroke(w * 0.185f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(
        coilPath,
        Brush.linearGradient(listOf(bodyDark, body, bodyLight, body)),
        style = Stroke(w * 0.155f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )

    // Iconic crisp ivory-white annuli rings wrapped regularly around the coiled slate-blue body!
    val ringPoints = listOf(
        Triple(0.16f, 0.12f, -35f), Triple(0.17f, -0.02f, -65f), Triple(0.24f, -0.14f, -45f),
        Triple(0.36f, -0.22f, -15f), Triple(0.50f, -0.24f, 5f), Triple(0.64f, -0.20f, 25f),
        Triple(0.76f, -0.10f, 55f), Triple(0.80f, 0.04f, 88f), Triple(0.74f, 0.16f, -50f),
        Triple(0.60f, 0.22f, -10f), Triple(0.44f, 0.20f, 15f), Triple(0.36f, 0.10f, 60f)
    )
    ringPoints.forEach { (rx, ry, angleDeg) ->
        val p = Offset(left + w * rx, cy + h * ry)
        val rad = (angleDeg + 90f) * PI.toFloat() / 180f
        val half = w * 0.070f
        drawLine(
            color = accent.copy(alpha = 0.92f),
            start = Offset(p.x - cos(rad) * half, p.y - sin(rad) * half),
            end = Offset(p.x + cos(rad) * half, p.y + sin(rad) * half),
            strokeWidth = w * 0.017f,
            cap = StrokeCap.Round
        )
    }

    // Glossy specular ridge along coil
    drawPath(coilPath, Color.White.copy(alpha = 0.24f), style = Stroke(w * 0.028f, cap = StrokeCap.Round))

    // Blunt smooth burrowing head resting at center of coil + tiny eye & sensory tentacle!
    val headC = Offset(left + w * 0.50f, cy - h * 0.02f)
    drawOval(bodyLight, Offset(headC.x - w * 0.06f, headC.y - h * 0.06f), Size(w * 0.15f, h * 0.12f))
    drawOval(ink, Offset(headC.x - w * 0.06f, headC.y - h * 0.06f), Size(w * 0.15f, h * 0.12f), style = Stroke(w * 0.012f))
    drawCircle(Color(0xFF0E131F), w * 0.016f, Offset(headC.x + w * 0.03f, headC.y - h * 0.015f))
    drawCircle(Color.White, w * 0.006f, Offset(headC.x + w * 0.026f, headC.y - h * 0.018f))
    // Tiny sensory chemoreceptor tentacle near snout
    drawLine(accent, Offset(headC.x + w * 0.075f, headC.y + h * 0.005f), Offset(headC.x + w * 0.11f, headC.y + h * 0.020f), w * 0.010f, StrokeCap.Round)
}

private fun DrawScope.drawSirenPlate(
    stamp: FrogStamp,
    left: Float,
    top: Float,
    w: Float,
    h: Float,
    pulsePhase: Float
) {
    val body = Color(stamp.bodyColorHex)
    val accent = Color(stamp.accentColorHex)
    val belly = Color(stamp.bellyColorHex)
    val bodyLight = lerp(body, Color.White, 0.26f)
    val bodyDark = lerp(body, Color(0xFF071A1A), 0.42f)
    val ink = Color(0xFF0C2020).copy(alpha = 0.85f)

    val cy = top + h * 0.55f

    // Flowing eel-like aquatic body with ribbon tail fin (Greater Siren — ONLY front legs!)
    val tailFin = Path().apply {
        moveTo(left + w * 0.44f, cy - h * 0.10f)
        cubicTo(left + w * 0.64f, cy - h * 0.24f, left + w * 0.82f, cy - h * 0.06f, left + w * 0.92f, cy - h * 0.18f)
        cubicTo(left + w * 0.90f, cy + h * 0.10f, left + w * 0.66f, cy + h * 0.24f, left + w * 0.46f, cy + h * 0.10f)
        close()
    }
    drawPath(tailFin, belly.copy(alpha = 0.55f))

    val sirenBody = Path().apply {
        moveTo(left + w * 0.12f, cy - h * 0.04f)
        cubicTo(left + w * 0.14f, cy - h * 0.18f, left + w * 0.34f, cy - h * 0.16f, left + w * 0.50f, cy - h * 0.04f)
        cubicTo(left + w * 0.66f, cy + h * 0.08f, left + w * 0.78f, cy - h * 0.16f, left + w * 0.90f, cy - h * 0.14f)
        cubicTo(left + w * 0.82f, cy + h * 0.04f, left + w * 0.66f, cy + h * 0.20f, left + w * 0.46f, cy + h * 0.08f)
        cubicTo(left + w * 0.32f, cy + h * 0.02f, left + w * 0.16f, cy + h * 0.08f, left + w * 0.12f, cy - h * 0.04f)
        close()
    }
    drawPath(sirenBody, Brush.radialGradient(listOf(bodyLight, body, bodyDark), Offset(left + w * 0.34f, cy - h * 0.06f), w * 0.56f))

    clipPath(sirenBody) {
        // Golden siren speckles along shimmering olive-teal flank
        listOf(
            0.28f to -0.07f, 0.38f to -0.05f, 0.48f to 0.00f, 0.58f to 0.06f,
            0.68f to 0.02f, 0.78f to -0.05f, 0.34f to 0.01f, 0.54f to 0.08f
        ).forEach { (sx, sy) ->
            drawCircle(accent, w * 0.018f, Offset(left + w * sx, cy + h * sy))
        }
    }
    drawPath(sirenBody, ink, style = Stroke(w * 0.015f, join = StrokeJoin.Round))

    // Lush fern-like crimson-and-gold external gills right behind head!
    val sway = sin(pulsePhase) * h * 0.016f
    listOf(-0.08f, -0.03f, 0.02f).forEachIndexed { idx, gy ->
        val root = Offset(left + w * 0.28f, cy + h * gy)
        val tip = Offset(root.x + w * 0.08f, root.y - h * (0.11f - idx * 0.02f) + sway)
        drawLine(Color(0xFF9E2A2B), root, tip, w * 0.026f, StrokeCap.Round)
        drawLine(Color(0xFFE07A5F), root, tip, w * 0.014f, StrokeCap.Round)
    }

    // Biologically accurate: ONLY tiny front legs, ZERO hind legs!
    val shoulder = Offset(left + w * 0.34f, cy + h * 0.04f)
    val hand = Offset(left + w * 0.30f, cy + h * 0.16f)
    drawLine(ink, shoulder, hand, w * 0.044f, StrokeCap.Round)
    drawLine(bodyLight, shoulder, hand, w * 0.028f, StrokeCap.Round)

    // Bright golden siren eye
    val eyeC = Offset(left + w * 0.19f, cy - h * 0.07f)
    drawCircle(Color(0xFFD9ED92), w * 0.028f, eyeC)
    drawCircle(Color(0xFF0A1414), w * 0.015f, eyeC)
    drawCircle(Color.White, w * 0.008f, Offset(eyeC.x - w * 0.006f, eyeC.y - w * 0.006f))
}

/**
 * Draws a tantalizing mystery silhouette matching the actual amphibian body plan
 * on uncollected stamps so players can spot axolotl gills, dragon crests, coiled caecilians, etc.!
 */
internal fun DrawScope.drawLockedAmphibianSilhouette(
    bodyPlan: AmphibianBodyPlan,
    left: Float,
    top: Float,
    w: Float,
    h: Float
) {
    val cx = left + w * 0.5f
    val cy = top + h * 0.56f
    val sil = Color(0xFFAABEB0)

    when (bodyPlan) {
        AmphibianBodyPlan.AXOLOTL -> {
            // Wide head + 6 unmistakable feathery gill stalks + torso!
            listOf(-1f, 1f).forEach { dir ->
                listOf(-0.20f, -0.10f, 0.0f).forEach { gy ->
                    drawLine(sil, Offset(cx + dir * w * 0.16f, cy + h * gy), Offset(cx + dir * w * 0.38f, cy + h * (gy - 0.04f)), w * 0.040f, StrokeCap.Round)
                }
            }
            drawOval(sil, Offset(cx - w * 0.24f, cy - h * 0.22f), Size(w * 0.48f, h * 0.30f))
            drawOval(sil, Offset(cx - w * 0.18f, cy + h * 0.02f), Size(w * 0.36f, h * 0.24f))
        }
        AmphibianBodyPlan.SALAMANDER,
        AmphibianBodyPlan.CRESTED_NEWT,
        AmphibianBodyPlan.GIANT_SALAMANDER -> {
            val path = Path().apply {
                moveTo(left + w * 0.14f, cy)
                cubicTo(left + w * 0.24f, cy - h * 0.22f, left + w * 0.56f, cy - h * 0.10f, left + w * 0.86f, cy - h * 0.24f)
                cubicTo(left + w * 0.80f, cy + h * 0.08f, left + w * 0.56f, cy + h * 0.18f, left + w * 0.14f, cy)
                close()
            }
            drawPath(path, sil)
            drawLine(sil, Offset(left + w * 0.30f, cy + h * 0.04f), Offset(left + w * 0.25f, cy + h * 0.20f), w * 0.052f, StrokeCap.Round)
            drawLine(sil, Offset(left + w * 0.56f, cy + h * 0.06f), Offset(left + w * 0.60f, cy + h * 0.20f), w * 0.052f, StrokeCap.Round)
        }
        AmphibianBodyPlan.CAVE_OLM,
        AmphibianBodyPlan.SIREN -> {
            val wave = Path().apply {
                moveTo(left + w * 0.14f, cy)
                cubicTo(left + w * 0.34f, cy - h * 0.18f, left + w * 0.56f, cy + h * 0.18f, left + w * 0.86f, cy - h * 0.10f)
            }
            drawPath(wave, sil, style = Stroke(w * 0.13f, cap = StrokeCap.Round))
        }
        AmphibianBodyPlan.CAECILIAN -> {
            val coil = Path().apply {
                moveTo(left + w * 0.22f, cy + h * 0.16f)
                cubicTo(left + w * 0.10f, cy - h * 0.18f, left + w * 0.80f, cy - h * 0.26f, left + w * 0.78f, cy + h * 0.06f)
                cubicTo(left + w * 0.76f, cy + h * 0.24f, left + w * 0.34f, cy + h * 0.22f, left + w * 0.46f, cy)
            }
            drawPath(coil, sil, style = Stroke(w * 0.14f, cap = StrokeCap.Round))
        }
        AmphibianBodyPlan.GLIDING_FROG -> {
            // Wide outstretched parachute limbs!
            drawOval(sil, Offset(cx - w * 0.44f, cy - h * 0.14f), Size(w * 0.26f, h * 0.18f))
            drawOval(sil, Offset(cx + w * 0.18f, cy - h * 0.14f), Size(w * 0.26f, h * 0.18f))
            drawOval(sil, Offset(cx - w * 0.44f, cy + h * 0.06f), Size(w * 0.28f, h * 0.20f))
            drawOval(sil, Offset(cx + w * 0.16f, cy + h * 0.06f), Size(w * 0.28f, h * 0.20f))
            drawOval(sil, Offset(cx - w * 0.22f, cy - h * 0.18f), Size(w * 0.44f, h * 0.36f))
        }
        else -> {
            // Classic frog/toad silhouette
            drawOval(sil, Offset(cx - w * 0.36f, cy + h * 0.02f), Size(w * 0.22f, h * 0.24f))
            drawOval(sil, Offset(cx + w * 0.14f, cy + h * 0.02f), Size(w * 0.22f, h * 0.24f))
            drawOval(sil, Offset(cx - w * 0.26f, cy - h * 0.14f), Size(w * 0.52f, h * 0.34f))
            drawCircle(sil, w * 0.10f, Offset(cx - w * 0.15f, cy - h * 0.16f))
            drawCircle(sil, w * 0.10f, Offset(cx + w * 0.15f, cy - h * 0.16f))
        }
    }
}

private fun abs(v: Float): Float = if (v < 0f) -v else v
