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
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.domain.gamification.PondCritter
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal fun DrawScope.drawCritterSprite(
    critter: PondCritter,
    center: Offset,
    scalePx: Float,
    phase: Float,
    wingFlutter: Float
) {
    val primary = Color(critter.primaryHex)
    val secondary = Color(critter.secondaryHex)
    val accent = Color(critter.accentHex)

    when (critter.id) {
        "critter_glowing_firefly" -> drawGlowingFirefly(center, scalePx, phase, wingFlutter, primary, secondary, accent)
        "critter_pond_snail" -> drawPondSnail(center, scalePx, phase, primary, secondary, accent)
        "critter_golden_dragonfly" -> drawGoldenDragonfly(center, scalePx, wingFlutter, primary, secondary, accent)
        "critter_snapping_beetle" -> drawSnappingBeetle(center, scalePx, primary, secondary, accent)
        "critter_pond_turtle" -> drawPondTurtle(center, scalePx, primary, secondary, accent)
        "critter_koi_minnow" -> drawKoiMinnow(center, scalePx, phase, primary, secondary, accent)
        "critter_lotus_duckling" -> drawLotusDuckling(center, scalePx, wingFlutter, primary, secondary, accent)
        "critter_river_otter" -> drawRiverOtter(center, scalePx, phase, primary, secondary, accent)
        "critter_kingfisher" -> drawKingfisher(center, scalePx, wingFlutter, primary, secondary, accent)
        "critter_lunar_moth" -> drawLunarMoth(center, scalePx, phase, wingFlutter, primary, secondary, accent)
        "critter_axolotl" -> drawAxolotl(center, scalePx, phase, primary, secondary, accent)
        "critter_crystal_newt" -> drawCrystalNewt(center, scalePx, phase, primary, secondary, accent)
        "critter_rainbow_seahorse" -> drawRainbowSeahorse(center, scalePx, phase, wingFlutter, primary, secondary, accent)
        "critter_starlight_jelly" -> drawStarlightJelly(center, scalePx, phase, primary, secondary, accent)
        "critter_emerald_water_dragon" -> drawEmeraldWaterDragon(center, scalePx, phase, wingFlutter, primary, secondary, accent)
        else -> drawCelestialLotusPhoenix(center, scalePx, phase, wingFlutter, primary, secondary, accent)
    }
}

private fun DrawScope.drawGlowingFirefly(
    center: Offset,
    s: Float,
    phase: Float,
    wingFlutter: Float,
    primary: Color,
    secondary: Color,
    accent: Color
) {
    val glowA = 0.48f + 0.32f * sin(phase * 2f)
    val tailCenter = Offset(center.x - s * 0.44f, center.y + s * 0.14f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accent.copy(alpha = glowA), primary.copy(alpha = glowA * 0.42f), Color.Transparent),
            center = tailCenter,
            radius = s * 1.35f
        ),
        radius = s * 1.35f,
        center = tailCenter
    )

    // Back translucent wing — rooted directly inside thorax top so it never floats detached
    rotate(degrees = -10f + wingFlutter * 18f, pivot = Offset(center.x + s * 0.06f, center.y - s * 0.16f)) {
        val backWing = Path().apply {
            moveTo(center.x + s * 0.08f, center.y - s * 0.14f)
            cubicTo(
                center.x - s * 0.12f, center.y - s * 0.62f,
                center.x - s * 0.68f, center.y - s * 0.86f,
                center.x - s * 0.64f, center.y - s * 0.50f
            )
            cubicTo(
                center.x - s * 0.60f, center.y - s * 0.24f,
                center.x - s * 0.22f, center.y - s * 0.14f,
                center.x + s * 0.02f, center.y - s * 0.12f
            )
            close()
        }
        drawPath(backWing, Color(0xFFE0F2FE).copy(alpha = 0.62f))
        drawPath(backWing, Color(0xFF94A3B8).copy(alpha = 0.50f), style = Stroke(s * 0.04f))
    }

    // Front translucent wing — rooted smoothly into thorax top
    rotate(degrees = 6f - wingFlutter * 14f, pivot = Offset(center.x + s * 0.14f, center.y - s * 0.16f)) {
        val frontWing = Path().apply {
            moveTo(center.x + s * 0.14f, center.y - s * 0.14f)
            cubicTo(
                center.x + s * 0.04f, center.y - s * 0.66f,
                center.x - s * 0.36f, center.y - s * 0.90f,
                center.x - s * 0.42f, center.y - s * 0.56f
            )
            cubicTo(
                center.x - s * 0.46f, center.y - s * 0.30f,
                center.x - s * 0.12f, center.y - s * 0.14f,
                center.x + s * 0.08f, center.y - s * 0.12f
            )
            close()
        }
        drawPath(frontWing, Color.White.copy(alpha = 0.78f))
        drawPath(frontWing, Color(0xFFCBD5E1).copy(alpha = 0.70f), style = Stroke(s * 0.04f))
        drawLine(
            Color(0xFF94A3B8).copy(alpha = 0.45f),
            Offset(center.x + s * 0.06f, center.y - s * 0.22f),
            Offset(center.x - s * 0.26f, center.y - s * 0.60f),
            s * 0.032f,
            StrokeCap.Round
        )
    }

    // Subtle tucked legs beneath thorax
    drawLine(secondary, Offset(center.x + s * 0.04f, center.y + s * 0.20f), Offset(center.x - s * 0.06f, center.y + s * 0.36f), s * 0.055f, StrokeCap.Round)
    drawLine(secondary, Offset(center.x + s * 0.26f, center.y + s * 0.20f), Offset(center.x + s * 0.20f, center.y + s * 0.36f), s * 0.055f, StrokeCap.Round)

    // Warm glowing lantern abdomen
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color.White, primary, Color(0xFFF59E0B)),
            center = tailCenter,
            radius = s * 0.54f
        ),
        topLeft = Offset(center.x - s * 0.80f, center.y - s * 0.14f),
        size = Size(s * 0.74f, s * 0.54f)
    )
    // Soft lantern glow stripes
    drawArc(
        color = Color(0xFFD97706).copy(alpha = 0.32f),
        startAngle = -55f,
        sweepAngle = 110f,
        useCenter = false,
        topLeft = Offset(center.x - s * 0.62f, center.y - s * 0.10f),
        size = Size(s * 0.28f, s * 0.46f),
        style = Stroke(s * 0.04f, cap = StrokeCap.Round)
    )

    // Cosy dark olive thorax
    drawOval(
        brush = Brush.verticalGradient(listOf(Color(0xFF52634D), secondary, Color(0xFF283326))),
        topLeft = Offset(center.x - s * 0.22f, center.y - s * 0.26f),
        size = Size(s * 0.72f, s * 0.52f)
    )

    // Head, sparkling eye & gently curved antennae
    drawCircle(Color(0xFF283326), s * 0.26f, Offset(center.x + s * 0.48f, center.y - s * 0.06f))
    drawCircle(Color.White, s * 0.09f, Offset(center.x + s * 0.56f, center.y - s * 0.12f))
    drawCircle(Color(0xFF0F172A), s * 0.048f, Offset(center.x + s * 0.58f, center.y - s * 0.12f))
    drawCircle(Color.White, s * 0.02f, Offset(center.x + s * 0.56f, center.y - s * 0.14f))

    val antTop = Path().apply {
        moveTo(center.x + s * 0.62f, center.y - s * 0.24f)
        quadraticTo(center.x + s * 0.74f, center.y - s * 0.44f, center.x + s * 0.88f, center.y - s * 0.42f)
    }
    val antFront = Path().apply {
        moveTo(center.x + s * 0.68f, center.y - s * 0.14f)
        quadraticTo(center.x + s * 0.82f, center.y - s * 0.26f, center.x + s * 0.94f, center.y - s * 0.22f)
    }
    drawPath(antTop, secondary, style = Stroke(s * 0.05f, cap = StrokeCap.Round))
    drawPath(antFront, secondary, style = Stroke(s * 0.05f, cap = StrokeCap.Round))
    drawCircle(primary, s * 0.04f, Offset(center.x + s * 0.88f, center.y - s * 0.42f))
    drawCircle(primary, s * 0.04f, Offset(center.x + s * 0.94f, center.y - s * 0.22f))
}

private fun DrawScope.drawPondSnail(
    center: Offset,
    s: Float,
    phase: Float,
    primary: Color,
    secondary: Color,
    accent: Color
) {
    val bob = sin(phase * 2f) * s * 0.05f

    // Sculpted soft golden-cream snail foot & neck (tapered tail on left, gentle rise to head on right)
    val bodyPath = Path().apply {
        moveTo(center.x - s * 0.88f, center.y + s * 0.44f)
        quadraticTo(center.x - s * 0.56f, center.y + s * 0.16f, center.x + s * 0.36f, center.y + s * 0.16f)
        quadraticTo(center.x + s * 0.56f, center.y + s * 0.04f, center.x + s * 0.78f, center.y + s * 0.16f)
        quadraticTo(center.x + s * 0.92f, center.y + s * 0.32f, center.x + s * 0.78f, center.y + s * 0.48f)
        quadraticTo(center.x + s * 0.10f, center.y + s * 0.54f, center.x - s * 0.82f, center.y + s * 0.50f)
        quadraticTo(center.x - s * 0.94f, center.y + s * 0.48f, center.x - s * 0.88f, center.y + s * 0.44f)
        close()
    }
    drawPath(
        path = bodyPath,
        brush = Brush.horizontalGradient(listOf(Color(0xFFFFD166), secondary, Color(0xFFFFF8DC)))
    )

    // Opalescent lavender-and-pearl spiral shell nestled smoothly onto the snail's back
    val shellCenter = Offset(center.x - s * 0.16f, center.y - s * 0.10f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White, accent, primary, Color(0xFF6D28D9)),
            center = Offset(shellCenter.x - s * 0.14f, shellCenter.y - s * 0.16f),
            radius = s * 0.66f
        ),
        radius = s * 0.56f,
        center = shellCenter
    )
    // Continuous golden pearl spiral
    val spiralPath = Path().apply {
        val turns = 2.15f
        val steps = 36
        for (i in 0..steps) {
            val t = i.toFloat() / steps
            val angle = t * turns * 2f * PI.toFloat() + 0.5f
            val r = s * (0.04f + t * 0.40f)
            val px = shellCenter.x + cos(angle) * r
            val py = shellCenter.y + sin(angle) * r
            if (i == 0) moveTo(px, py) else lineTo(px, py)
        }
    }
    drawPath(spiralPath, Color(0xFFFFE5A3), style = Stroke(s * 0.068f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawCircle(Color.White.copy(alpha = 0.55f), s * 0.10f, Offset(shellCenter.x - s * 0.22f, shellCenter.y - s * 0.24f))

    // Cute rounded head + gentle curved eyestalks
    drawCircle(secondary, s * 0.24f, Offset(center.x + s * 0.64f, center.y + s * 0.18f))

    val leftStalk = Path().apply {
        moveTo(center.x + s * 0.56f, center.y + s * 0.02f)
        quadraticTo(center.x + s * 0.48f, center.y - s * 0.18f, center.x + s * 0.52f, center.y - s * 0.36f + bob)
    }
    val rightStalk = Path().apply {
        moveTo(center.x + s * 0.72f, center.y + s * 0.02f)
        quadraticTo(center.x + s * 0.80f, center.y - s * 0.16f, center.x + s * 0.84f, center.y - s * 0.32f - bob)
    }
    drawPath(leftStalk, secondary, style = Stroke(s * 0.075f, cap = StrokeCap.Round))
    drawPath(rightStalk, secondary, style = Stroke(s * 0.075f, cap = StrokeCap.Round))

    drawCircle(Color.White, s * 0.105f, Offset(center.x + s * 0.52f, center.y - s * 0.37f + bob))
    drawCircle(Color(0xFF1F2937), s * 0.055f, Offset(center.x + s * 0.54f, center.y - s * 0.37f + bob))
    drawCircle(Color.White, s * 0.022f, Offset(center.x + s * 0.52f, center.y - s * 0.39f + bob))

    drawCircle(Color.White, s * 0.105f, Offset(center.x + s * 0.84f, center.y - s * 0.33f - bob))
    drawCircle(Color(0xFF1F2937), s * 0.055f, Offset(center.x + s * 0.86f, center.y - s * 0.33f - bob))
    drawCircle(Color.White, s * 0.022f, Offset(center.x + s * 0.84f, center.y - s * 0.35f - bob))

    // Rosy cheek + happy little smile
    drawCircle(Color(0xFFFF85A2).copy(alpha = 0.52f), s * 0.07f, Offset(center.x + s * 0.66f, center.y + s * 0.25f))
    val smile = Path().apply {
        moveTo(center.x + s * 0.72f, center.y + s * 0.25f)
        quadraticTo(center.x + s * 0.79f, center.y + s * 0.31f, center.x + s * 0.84f, center.y + s * 0.23f)
    }
    drawPath(smile, Color(0xFF78350F), style = Stroke(s * 0.042f, cap = StrokeCap.Round))
}

private fun DrawScope.drawGoldenDragonfly(
    center: Offset,
    s: Float,
    wingFlutter: Float,
    primary: Color,
    secondary: Color,
    accent: Color
) {
    val flap = wingFlutter * 13f

    // All 4 slender shimmering wings rooted strictly into top of thorax and sweeping back (never over the face!)
    rotate(degrees = -8f + flap, pivot = Offset(center.x + s * 0.12f, center.y - s * 0.12f)) {
        val farForeWing = Path().apply {
            moveTo(center.x + s * 0.14f, center.y - s * 0.12f)
            cubicTo(
                center.x - s * 0.12f, center.y - s * 0.64f,
                center.x - s * 0.78f, center.y - s * 0.94f,
                center.x - s * 0.86f, center.y - s * 0.66f
            )
            cubicTo(
                center.x - s * 0.88f, center.y - s * 0.44f,
                center.x - s * 0.34f, center.y - s * 0.20f,
                center.x + s * 0.06f, center.y - s * 0.08f
            )
            close()
        }
        drawPath(
            farForeWing,
            Brush.linearGradient(listOf(secondary.copy(alpha = 0.42f), accent.copy(alpha = 0.72f), Color.White.copy(alpha = 0.65f)))
        )
        drawPath(farForeWing, Color.White.copy(alpha = 0.65f), style = Stroke(s * 0.032f))
    }

    rotate(degrees = 6f - flap * 0.8f, pivot = Offset(center.x + s * 0.06f, center.y - s * 0.08f)) {
        val farHindWing = Path().apply {
            moveTo(center.x + s * 0.08f, center.y - s * 0.08f)
            cubicTo(
                center.x - s * 0.24f, center.y - s * 0.42f,
                center.x - s * 0.88f, center.y - s * 0.56f,
                center.x - s * 0.90f, center.y - s * 0.34f
            )
            cubicTo(
                center.x - s * 0.88f, center.y - s * 0.14f,
                center.x - s * 0.36f, center.y - s * 0.08f,
                center.x + s * 0.02f, center.y - s * 0.04f
            )
            close()
        }
        drawPath(farHindWing, secondary.copy(alpha = 0.48f))
        drawPath(farHindWing, Color.White.copy(alpha = 0.55f), style = Stroke(s * 0.028f))
    }

    // Slender tapering segmented golden-amber abdomen
    for (seg in 0..4) {
        val t = seg / 4f
        val sx = center.x - s * (0.12f + seg * 0.20f)
        val sy = center.y + s * (0.04f + seg * 0.075f)
        val segW = s * (0.24f - t * 0.05f)
        val segH = s * (0.17f - t * 0.055f)
        drawOval(
            color = if (seg % 2 == 0) primary else Color(0xFFD97706),
            topLeft = Offset(sx - segW * 0.5f, sy - segH * 0.5f),
            size = Size(segW, segH)
        )
    }

    // Near pair of shimmering wings layered cleanly from thorax top
    rotate(degrees = -2f + flap * 1.05f, pivot = Offset(center.x + s * 0.16f, center.y - s * 0.12f)) {
        val nearForeWing = Path().apply {
            moveTo(center.x + s * 0.18f, center.y - s * 0.12f)
            cubicTo(
                center.x + s * 0.02f, center.y - s * 0.68f,
                center.x - s * 0.54f, center.y - s * 0.96f,
                center.x - s * 0.64f, center.y - s * 0.72f
            )
            cubicTo(
                center.x - s * 0.68f, center.y - s * 0.50f,
                center.x - s * 0.22f, center.y - s * 0.20f,
                center.x + s * 0.10f, center.y - s * 0.08f
            )
            close()
        }
        drawPath(
            nearForeWing,
            Brush.linearGradient(listOf(Color.White.copy(alpha = 0.80f), accent.copy(alpha = 0.76f), secondary.copy(alpha = 0.42f)))
        )
        drawPath(nearForeWing, Color.White.copy(alpha = 0.78f), style = Stroke(s * 0.036f))
        drawLine(
            Color.White.copy(alpha = 0.65f),
            Offset(center.x + s * 0.10f, center.y - s * 0.16f),
            Offset(center.x - s * 0.46f, center.y - s * 0.70f),
            s * 0.028f,
            StrokeCap.Round
        )
    }

    rotate(degrees = 10f - flap * 0.7f, pivot = Offset(center.x + s * 0.10f, center.y - s * 0.06f)) {
        val nearHindWing = Path().apply {
            moveTo(center.x + s * 0.12f, center.y - s * 0.08f)
            cubicTo(
                center.x - s * 0.14f, center.y - s * 0.36f,
                center.x - s * 0.70f, center.y - s * 0.44f,
                center.x - s * 0.74f, center.y - s * 0.24f
            )
            cubicTo(
                center.x - s * 0.72f, center.y - s * 0.06f,
                center.x - s * 0.28f, center.y - s * 0.04f,
                center.x + s * 0.06f, center.y - s * 0.02f
            )
            close()
        }
        drawPath(nearHindWing, accent.copy(alpha = 0.62f))
        drawPath(nearHindWing, Color.White.copy(alpha = 0.70f), style = Stroke(s * 0.03f))
    }

    // Plump shimmering golden thorax
    drawOval(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFF3B0), primary, Color(0xFFB45309))),
        topLeft = Offset(center.x - s * 0.08f, center.y - s * 0.24f),
        size = Size(s * 0.56f, s * 0.44f)
    )

    // Warm golden head + glossy jewel-cyan compound dragonfly eyes
    drawCircle(primary, s * 0.23f, Offset(center.x + s * 0.54f, center.y - s * 0.10f))
    drawCircle(Color(0xFF0096C7), s * 0.11f, Offset(center.x + s * 0.50f, center.y - s * 0.24f))
    drawCircle(Color(0xFF00B4D8), s * 0.15f, Offset(center.x + s * 0.62f, center.y - s * 0.14f))
    drawCircle(Color(0xFF023E8A), s * 0.075f, Offset(center.x + s * 0.65f, center.y - s * 0.14f))
    drawCircle(Color.White, s * 0.045f, Offset(center.x + s * 0.58f, center.y - s * 0.20f))
}

private fun DrawScope.drawSnappingBeetle(
    center: Offset,
    s: Float,
    primary: Color,
    secondary: Color,
    accent: Color
) {
    // 3 neat gently bent foreground beetle legs
    listOf(-0.38f, 0.00f, 0.36f).forEach { lx ->
        val leg = Path().apply {
            moveTo(center.x + lx * s, center.y + s * 0.26f)
            quadraticTo(center.x + (lx - 0.04f) * s, center.y + s * 0.46f, center.x + (lx - 0.16f) * s, center.y + s * 0.58f)
        }
        drawPath(leg, Color(0xFF064E3B), style = Stroke(s * 0.078f, cap = StrokeCap.Round))
    }

    // Under-body carapace
    drawOval(secondary, Offset(center.x - s * 0.78f, center.y - s * 0.12f), Size(s * 1.48f, s * 0.54f))

    // High glossy iridescent domed wing-case (elytra)
    val elytra = Path().apply {
        moveTo(center.x - s * 0.78f, center.y + s * 0.20f)
        cubicTo(
            center.x - s * 0.76f, center.y - s * 0.42f,
            center.x - s * 0.02f, center.y - s * 0.56f,
            center.x + s * 0.40f, center.y - s * 0.28f
        )
        lineTo(center.x + s * 0.40f, center.y + s * 0.26f)
        quadraticTo(center.x - s * 0.20f, center.y + s * 0.32f, center.x - s * 0.78f, center.y + s * 0.20f)
        close()
    }
    drawPath(
        elytra,
        Brush.linearGradient(
            colors = listOf(Color(0xFF6EE7B7), primary, accent, secondary),
            start = Offset(center.x - s * 0.70f, center.y - s * 0.46f),
            end = Offset(center.x + s * 0.42f, center.y + s * 0.34f)
        )
    )
    // Glossy jewel highlight arc on dome
    drawOval(
        Color.White.copy(alpha = 0.42f),
        Offset(center.x - s * 0.52f, center.y - s * 0.34f),
        Size(s * 0.62f, s * 0.18f)
    )

    // Smooth emerald pronotum shield collar
    drawOval(
        brush = Brush.verticalGradient(listOf(Color(0xFF34D399), Color(0xFF059669), secondary)),
        topLeft = Offset(center.x + s * 0.18f, center.y - s * 0.32f),
        size = Size(s * 0.44f, s * 0.60f)
    )

    // Cute rounded beetle head & glossy eye
    drawCircle(Color(0xFF065F46), s * 0.27f, Offset(center.x + s * 0.60f, center.y + s * 0.02f))
    drawCircle(Color.White, s * 0.10f, Offset(center.x + s * 0.66f, center.y - s * 0.07f))
    drawCircle(Color(0xFF0F172A), s * 0.052f, Offset(center.x + s * 0.68f, center.y - s * 0.07f))
    drawCircle(Color.White, s * 0.022f, Offset(center.x + s * 0.66f, center.y - s * 0.09f))

    // Neat inward-curving golden snapping pincers (compact & cute, not splayed sticks)
    val upperPincer = Path().apply {
        moveTo(center.x + s * 0.78f, center.y - s * 0.04f)
        quadraticTo(center.x + s * 0.98f, center.y - s * 0.14f, center.x + s * 1.02f, center.y + s * 0.01f)
    }
    val lowerPincer = Path().apply {
        moveTo(center.x + s * 0.78f, center.y + s * 0.12f)
        quadraticTo(center.x + s * 0.96f, center.y + s * 0.22f, center.x + s * 1.00f, center.y + s * 0.09f)
    }
    drawPath(upperPincer, Color(0xFFFFD166), style = Stroke(s * 0.068f, cap = StrokeCap.Round))
    drawPath(lowerPincer, Color(0xFFFFB703), style = Stroke(s * 0.065f, cap = StrokeCap.Round))
}

private fun DrawScope.drawPondTurtle(
    center: Offset,
    s: Float,
    primary: Color,
    secondary: Color,
    accent: Color
) {
    // Tiny cute stubby turtle tail peeking out the back
    val tail = Path().apply {
        moveTo(center.x - s * 0.70f, center.y + s * 0.12f)
        lineTo(center.x - s * 0.94f, center.y + s * 0.22f)
        lineTo(center.x - s * 0.68f, center.y + s * 0.28f)
        close()
    }
    drawPath(tail, Color(0xFF40916C))

    // Sturdy rounded feet
    drawOval(Color(0xFF40916C), Offset(center.x - s * 0.58f, center.y + s * 0.24f), Size(s * 0.36f, s * 0.34f))
    drawOval(Color(0xFF40916C), Offset(center.x + s * 0.22f, center.y + s * 0.24f), Size(s * 0.36f, s * 0.34f))

    // Warm cream-gold plastron belly
    drawOval(secondary, Offset(center.x - s * 0.76f, center.y + s * 0.14f), Size(s * 1.44f, s * 0.32f))

    // Smoothly connected green neck curving up into the head
    drawOval(Color(0xFF52B788), Offset(center.x + s * 0.44f, center.y - s * 0.06f), Size(s * 0.36f, s * 0.30f))

    // Domed painted shell
    drawArc(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF52B788), primary, Color(0xFF1B4332)),
            center = Offset(center.x - s * 0.18f, center.y - s * 0.28f),
            radius = s * 0.94f
        ),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(center.x - s * 0.78f, center.y - s * 0.58f),
        size = Size(s * 1.44f, s * 1.44f)
    )
    // Painted scute patches + glossy top highlight
    drawOval(accent.copy(alpha = 0.85f), Offset(center.x - s * 0.44f, center.y - s * 0.34f), Size(s * 0.34f, s * 0.24f))
    drawOval(secondary.copy(alpha = 0.88f), Offset(center.x - s * 0.04f, center.y - s * 0.38f), Size(s * 0.36f, s * 0.26f))
    drawOval(accent.copy(alpha = 0.80f), Offset(center.x + s * 0.24f, center.y - s * 0.16f), Size(s * 0.24f, s * 0.18f))
    drawOval(Color.White.copy(alpha = 0.24f), Offset(center.x - s * 0.38f, center.y - s * 0.48f), Size(s * 0.48f, s * 0.12f))
    drawRoundRect(secondary, Offset(center.x - s * 0.82f, center.y + s * 0.10f), Size(s * 1.54f, s * 0.14f), CornerRadius(s * 0.07f))

    // Friendly rounded head, painted coral ear-stripe, sparkling eye & gentle smile
    drawCircle(Color(0xFF52B788), s * 0.32f, Offset(center.x + s * 0.78f, center.y - s * 0.02f))
    drawOval(accent, Offset(center.x + s * 0.62f, center.y + s * 0.02f), Size(s * 0.22f, s * 0.10f))
    drawCircle(Color.White, s * 0.105f, Offset(center.x + s * 0.86f, center.y - s * 0.10f))
    drawCircle(Color(0xFF0F172A), s * 0.055f, Offset(center.x + s * 0.88f, center.y - s * 0.10f))
    drawCircle(Color.White, s * 0.022f, Offset(center.x + s * 0.86f, center.y - s * 0.12f))
    val smile = Path().apply {
        moveTo(center.x + s * 0.88f, center.y + s * 0.10f)
        quadraticTo(center.x + s * 0.98f, center.y + s * 0.15f, center.x + s * 1.06f, center.y + s * 0.06f)
    }
    drawPath(smile, Color(0xFF1B4332), style = Stroke(s * 0.042f, cap = StrokeCap.Round))
}

private fun DrawScope.drawKoiMinnow(
    center: Offset,
    s: Float,
    phase: Float,
    primary: Color,
    secondary: Color,
    accent: Color
) {
    val tailSwish = sin(phase * 3f) * s * 0.20f

    // Flowing bifurcated koi tail fin
    val tail = Path().apply {
        moveTo(center.x - s * 0.44f, center.y)
        quadraticTo(center.x - s * 0.78f, center.y - s * 0.56f + tailSwish, center.x - s * 1.14f, center.y - s * 0.42f + tailSwish)
        quadraticTo(center.x - s * 0.82f, center.y + tailSwish * 0.55f, center.x - s * 1.14f, center.y + s * 0.42f + tailSwish)
        quadraticTo(center.x - s * 0.78f, center.y + s * 0.56f + tailSwish, center.x - s * 0.44f, center.y)
        close()
    }
    drawPath(
        path = tail,
        brush = Brush.horizontalGradient(listOf(primary.copy(alpha = 0.74f), secondary.copy(alpha = 0.94f)))
    )

    // Sculpted swept dorsal fin (anchored smoothly on upper back — no flat oval!)
    val dorsalFin = Path().apply {
        moveTo(center.x + s * 0.22f, center.y - s * 0.30f)
        quadraticTo(center.x - s * 0.14f, center.y - s * 0.66f, center.x - s * 0.46f, center.y - s * 0.50f)
        quadraticTo(center.x - s * 0.32f, center.y - s * 0.32f, center.x - s * 0.24f, center.y - s * 0.22f)
        close()
    }
    drawPath(dorsalFin, primary.copy(alpha = 0.82f))

    // Sleek tapered koi body contour
    val bodyPath = Path().apply {
        moveTo(center.x + s * 0.86f, center.y)
        cubicTo(
            center.x + s * 0.80f, center.y - s * 0.44f,
            center.x - s * 0.14f, center.y - s * 0.44f,
            center.x - s * 0.52f, center.y - s * 0.08f
        )
        lineTo(center.x - s * 0.52f, center.y + s * 0.08f)
        cubicTo(
            center.x - s * 0.14f, center.y + s * 0.44f,
            center.x + s * 0.80f, center.y + s * 0.44f,
            center.x + s * 0.86f, center.y
        )
        close()
    }
    drawPath(
        path = bodyPath,
        brush = Brush.verticalGradient(listOf(Color.White, secondary, Color(0xFFE2E8F0)))
    )

    // Calico koi patches contained cleanly inside the body silhouette
    drawOval(primary, Offset(center.x - s * 0.04f, center.y - s * 0.32f), Size(s * 0.50f, s * 0.38f))
    drawOval(primary, Offset(center.x - s * 0.40f, center.y - s * 0.14f), Size(s * 0.32f, s * 0.26f))
    drawCircle(accent, s * 0.105f, Offset(center.x - s * 0.16f, center.y + s * 0.12f))

    // Sculpted swept pectoral fin layered cleanly over lower side
    val pectoralFin = Path().apply {
        moveTo(center.x + s * 0.26f, center.y + s * 0.16f)
        quadraticTo(center.x + s * 0.08f, center.y + s * 0.52f, center.x - s * 0.20f, center.y + s * 0.44f)
        quadraticTo(center.x - s * 0.06f, center.y + s * 0.26f, center.x + s * 0.08f, center.y + s * 0.16f)
        close()
    }
    drawPath(pectoralFin, secondary.copy(alpha = 0.88f))
    drawPath(pectoralFin, primary.copy(alpha = 0.45f), style = Stroke(s * 0.03f))

    // Glossy eye + delicate curved koi barbel
    drawCircle(Color(0xFF0F172A), s * 0.10f, Offset(center.x + s * 0.56f, center.y - s * 0.08f))
    drawCircle(Color.White, s * 0.038f, Offset(center.x + s * 0.53f, center.y - s * 0.11f))
    val barbel = Path().apply {
        moveTo(center.x + s * 0.78f, center.y + s * 0.08f)
        quadraticTo(center.x + s * 0.88f, center.y + s * 0.12f, center.x + s * 0.94f, center.y + s * 0.20f)
    }
    drawPath(barbel, primary, style = Stroke(s * 0.044f, cap = StrokeCap.Round))
}

private fun DrawScope.drawLotusDuckling(
    center: Offset,
    s: Float,
    wingFlutter: Float,
    primary: Color,
    secondary: Color,
    accent: Color
) {
    // Gentle subtle water ripple strokes underneath (no giant encircling hoop)
    drawArc(
        color = Color(0xFF56CFE1).copy(alpha = 0.42f),
        startAngle = 15f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(center.x - s * 0.78f, center.y + s * 0.34f),
        size = Size(s * 1.56f, s * 0.28f),
        style = Stroke(s * 0.055f, cap = StrokeCap.Round)
    )

    // Cute upturned duckling tail
    val tail = Path().apply {
        moveTo(center.x - s * 0.50f, center.y - s * 0.04f)
        lineTo(center.x - s * 0.92f, center.y - s * 0.22f)
        lineTo(center.x - s * 0.62f, center.y + s * 0.24f)
        close()
    }
    drawPath(tail, primary)

    // Fluffy golden duckling body
    drawOval(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFF3B0), primary, Color(0xFFF4A261))),
        topLeft = Offset(center.x - s * 0.70f, center.y - s * 0.14f),
        size = Size(s * 1.30f, s * 0.66f)
    )

    // Sculpted teardrop duckling wing
    rotate(degrees = wingFlutter * 9f, pivot = Offset(center.x + s * 0.04f, center.y + s * 0.12f)) {
        val wing = Path().apply {
            moveTo(center.x + s * 0.14f, center.y + s * 0.06f)
            cubicTo(
                center.x - s * 0.06f, center.y - s * 0.02f,
                center.x - s * 0.44f, center.y + s * 0.08f,
                center.x - s * 0.46f, center.y + s * 0.22f
            )
            cubicTo(
                center.x - s * 0.44f, center.y + s * 0.36f,
                center.x - s * 0.06f, center.y + s * 0.36f,
                center.x + s * 0.14f, center.y + s * 0.20f
            )
            close()
        }
        drawPath(wing, Color(0xFFFFE57F))
        drawPath(wing, Color(0xFFE09F3E).copy(alpha = 0.45f), style = Stroke(s * 0.035f))
    }

    // Round golden head, warm orange bill, bright eye & rosy cheek
    drawCircle(primary, s * 0.39f, Offset(center.x + s * 0.44f, center.y - s * 0.26f))
    drawOval(secondary, Offset(center.x + s * 0.70f, center.y - s * 0.24f), Size(s * 0.36f, s * 0.20f))
    drawCircle(Color(0xFF1F2937), s * 0.095f, Offset(center.x + s * 0.56f, center.y - s * 0.34f))
    drawCircle(Color.White, s * 0.036f, Offset(center.x + s * 0.53f, center.y - s * 0.37f))
    drawCircle(accent.copy(alpha = 0.52f), s * 0.095f, Offset(center.x + s * 0.44f, center.y - s * 0.16f))

    // Mini blooming pink lotus crown snugly on top of head
    val crown = Offset(center.x + s * 0.40f, center.y - s * 0.65f)
    drawOval(Color(0xFF2DC653), Offset(crown.x - s * 0.28f, crown.y + s * 0.01f), Size(s * 0.56f, s * 0.14f))
    drawOval(accent, Offset(crown.x - s * 0.24f, crown.y - s * 0.15f), Size(s * 0.22f, s * 0.24f))
    drawOval(accent, Offset(crown.x + s * 0.02f, crown.y - s * 0.15f), Size(s * 0.22f, s * 0.24f))
    drawOval(Color(0xFFFFB3C6), Offset(crown.x - s * 0.11f, crown.y - s * 0.22f), Size(s * 0.22f, s * 0.28f))
    drawCircle(Color(0xFFFFE66D), s * 0.065f, Offset(crown.x, crown.y - s * 0.06f))
}

private fun DrawScope.drawRiverOtter(
    center: Offset,
    s: Float,
    phase: Float,
    primary: Color,
    secondary: Color,
    accent: Color
) {
    val tailBob = sin(phase * 2.4f) * s * 0.10f

    // Subtle soft aqua ripple arc beneath the otter (replaces distracting giant ring)
    drawArc(
        color = accent.copy(alpha = 0.40f),
        startAngle = 14f,
        sweepAngle = 152f,
        useCenter = false,
        topLeft = Offset(center.x - s * 0.80f, center.y + s * 0.34f),
        size = Size(s * 1.60f, s * 0.28f),
        style = Stroke(s * 0.055f, cap = StrokeCap.Round)
    )

    // Sleek smoothly-tapered otter tail (thick at rump, tapering naturally to a rounded tip)
    val tailPath = Path().apply {
        moveTo(center.x - s * 0.42f, center.y + s * 0.02f)
        quadraticTo(center.x - s * 0.82f, center.y + s * 0.02f + tailBob * 0.6f, center.x - s * 1.12f, center.y + s * 0.12f + tailBob)
        quadraticTo(center.x - s * 1.16f, center.y + s * 0.20f + tailBob, center.x - s * 1.06f, center.y + s * 0.24f + tailBob)
        quadraticTo(center.x - s * 0.78f, center.y + s * 0.36f + tailBob * 0.5f, center.x - s * 0.40f, center.y + s * 0.34f)
        close()
    }
    drawPath(
        tailPath,
        Brush.verticalGradient(listOf(primary, Color(0xFF5C3317)))
    )

    // Neat tucked webbed hind paw
    drawOval(Color(0xFF5C3317), Offset(center.x - s * 0.56f, center.y + s * 0.32f), Size(s * 0.30f, s * 0.18f))

    // Cozy rounded cocoa otter torso
    drawOval(
        brush = Brush.verticalGradient(listOf(Color(0xFFA46B39), primary, Color(0xFF5C3317))),
        topLeft = Offset(center.x - s * 0.64f, center.y - s * 0.22f),
        size = Size(s * 1.24f, s * 0.70f)
    )
    // Soft warm cream-tan chest & tummy contour
    drawOval(
        brush = Brush.verticalGradient(listOf(secondary, Color(0xFFE6C29F))),
        topLeft = Offset(center.x - s * 0.18f, center.y - s * 0.02f),
        size = Size(s * 0.72f, s * 0.46f)
    )

    // Far small rounded otter ear peeking neatly on crown
    drawCircle(Color(0xFF6B3E1E), s * 0.115f, Offset(center.x + s * 0.54f, center.y - s * 0.48f))

    // Rounded cute otter head seamlessly joining body
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFA46B39), primary, Color(0xFF6B3E1E)),
            center = Offset(center.x + s * 0.40f, center.y - s * 0.26f),
            radius = s * 0.46f
        ),
        radius = s * 0.35f,
        center = Offset(center.x + s * 0.46f, center.y - s * 0.18f)
    )

    // Near small rounded otter ear nestled cleanly on the top-back of the head
    drawCircle(Color(0xFF6B3E1E), s * 0.115f, Offset(center.x + s * 0.22f, center.y - s * 0.40f))
    drawCircle(secondary, s * 0.055f, Offset(center.x + s * 0.23f, center.y - s * 0.39f))

    // Soft cream muzzle projecting cleanly forward
    drawOval(
        color = secondary,
        topLeft = Offset(center.x + s * 0.46f, center.y - s * 0.17f),
        size = Size(s * 0.42f, s * 0.28f)
    )

    // Glossy dark button nose right at the front tip of the muzzle
    drawOval(
        color = Color(0xFF2B1810),
        topLeft = Offset(center.x + s * 0.76f, center.y - s * 0.18f),
        size = Size(s * 0.14f, s * 0.10f)
    )
    drawCircle(Color.White.copy(alpha = 0.65f), s * 0.024f, Offset(center.x + s * 0.80f, center.y - s * 0.15f))

    // Cute happy otter smile under nose
    val smile = Path().apply {
        moveTo(center.x + s * 0.68f, center.y + s * 0.00f)
        quadraticTo(center.x + s * 0.78f, center.y + s * 0.06f, center.x + s * 0.84f, center.y - s * 0.02f)
    }
    drawPath(smile, Color(0xFF4A2511), style = Stroke(s * 0.038f, cap = StrokeCap.Round))

    // Friendly glossy dark eye with white catchlight + rosy cheek
    drawCircle(Color(0xFF1F2937), s * 0.085f, Offset(center.x + s * 0.56f, center.y - s * 0.25f))
    drawCircle(Color.White, s * 0.032f, Offset(center.x + s * 0.53f, center.y - s * 0.28f))
    drawCircle(Color(0xFFE07A5F).copy(alpha = 0.28f), s * 0.065f, Offset(center.x + s * 0.52f, center.y - s * 0.10f))

    // Delicate short otter whiskers
    drawLine(Color(0xFF5C3317).copy(alpha = 0.75f), Offset(center.x + s * 0.78f, center.y - s * 0.04f), Offset(center.x + s * 0.98f, center.y - s * 0.09f), s * 0.03f, StrokeCap.Round)
    drawLine(Color(0xFF5C3317).copy(alpha = 0.75f), Offset(center.x + s * 0.78f, center.y + s * 0.02f), Offset(center.x + s * 0.96f, center.y + s * 0.06f), s * 0.03f, StrokeCap.Round)

    // Cozy front arm + paws cradling a clean scalloped river clam shell neatly in front of the chest
    val arm = Path().apply {
        moveTo(center.x + s * 0.22f, center.y + s * 0.10f)
        quadraticTo(center.x + s * 0.34f, center.y + s * 0.34f, center.x + s * 0.55f, center.y + s * 0.31f)
    }
    drawPath(arm, primary, style = Stroke(s * 0.15f, cap = StrokeCap.Round))

    // Recognizable scalloped warm pearl-shell river clam held cleanly at the chest
    val clamCx = center.x + s * 0.60f
    val clamCy = center.y + s * 0.27f
    val clamPath = Path().apply {
        moveTo(clamCx, clamCy + s * 0.13f)
        cubicTo(
            clamCx - s * 0.19f, clamCy + s * 0.07f,
            clamCx - s * 0.19f, clamCy - s * 0.13f,
            clamCx, clamCy - s * 0.14f
        )
        cubicTo(
            clamCx + s * 0.19f, clamCy - s * 0.13f,
            clamCx + s * 0.19f, clamCy + s * 0.07f,
            clamCx, clamCy + s * 0.13f
        )
        close()
    }
    drawPath(clamPath, Brush.verticalGradient(listOf(Color(0xFFFFF8EE), Color(0xFFF3D5C8))))
    drawPath(clamPath, Color(0xFFC0846A).copy(alpha = 0.70f), style = Stroke(s * 0.03f))
    // Subtle fan ridges so it reads clearly as a seashell
    drawLine(Color(0xFFC0846A).copy(alpha = 0.58f), Offset(clamCx, clamCy + s * 0.10f), Offset(clamCx, clamCy - s * 0.11f), s * 0.024f, StrokeCap.Round)
    drawLine(Color(0xFFC0846A).copy(alpha = 0.52f), Offset(clamCx, clamCy + s * 0.10f), Offset(clamCx - s * 0.085f, clamCy - s * 0.085f), s * 0.022f, StrokeCap.Round)
    drawLine(Color(0xFFC0846A).copy(alpha = 0.52f), Offset(clamCx, clamCy + s * 0.10f), Offset(clamCx + s * 0.085f, clamCy - s * 0.085f), s * 0.022f, StrokeCap.Round)

    // Little paws hugging the sides of the clam
    drawCircle(Color(0xFF5C3317), s * 0.082f, Offset(clamCx - s * 0.125f, clamCy + s * 0.065f))
    drawCircle(Color(0xFF5C3317), s * 0.082f, Offset(clamCx + s * 0.125f, clamCy + s * 0.065f))
}
