package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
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
    val s = scalePx

    when (critter.id) {
        "critter_glowing_firefly" -> {
            val glowA = 0.50f + 0.35f * sin(phase * 2f)
            val tailCenter = Offset(center.x - s * 0.44f, center.y + s * 0.12f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = glowA), primary.copy(alpha = glowA * 0.45f), Color.Transparent),
                    center = tailCenter,
                    radius = s * 1.45f
                ),
                radius = s * 1.45f,
                center = tailCenter
            )
            rotate(degrees = -14f + wingFlutter * 22f, pivot = Offset(center.x + s * 0.05f, center.y - s * 0.18f)) {
                drawOval(Color.White.copy(alpha = 0.72f), Offset(center.x - s * 0.46f, center.y - s * 0.92f), Size(s * 0.84f, s * 0.44f))
                drawOval(Color(0xFFCBD5E1).copy(alpha = 0.65f), Offset(center.x - s * 0.46f, center.y - s * 0.92f), Size(s * 0.84f, s * 0.44f), style = Stroke(s * 0.05f))
                drawLine(Color(0xFF94A3B8).copy(alpha = 0.45f), Offset(center.x + s * 0.02f, center.y - s * 0.56f), Offset(center.x - s * 0.28f, center.y - s * 0.78f), s * 0.04f)
            }
            rotate(degrees = 8f - wingFlutter * 16f, pivot = Offset(center.x + s * 0.12f, center.y - s * 0.16f)) {
                drawOval(Color(0xFFE0F2FE).copy(alpha = 0.58f), Offset(center.x - s * 0.18f, center.y - s * 0.84f), Size(s * 0.70f, s * 0.36f))
            }
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White, primary, Color(0xFFF59E0B)),
                    center = tailCenter,
                    radius = s * 0.58f
                ),
                topLeft = Offset(center.x - s * 0.82f, center.y - s * 0.20f),
                size = Size(s * 0.76f, s * 0.58f)
            )
            drawOval(secondary, Offset(center.x - s * 0.24f, center.y - s * 0.34f), Size(s * 0.80f, s * 0.58f))
            drawCircle(Color(0xFF283326), s * 0.28f, Offset(center.x + s * 0.50f, center.y - s * 0.08f))
            drawCircle(Color.White, s * 0.09f, Offset(center.x + s * 0.58f, center.y - s * 0.14f))
            drawCircle(Color(0xFF0F172A), s * 0.045f, Offset(center.x + s * 0.60f, center.y - s * 0.14f))
            drawLine(secondary, Offset(center.x + s * 0.66f, center.y - s * 0.22f), Offset(center.x + s * 0.90f, center.y - s * 0.44f), s * 0.055f, StrokeCap.Round)
            drawLine(secondary, Offset(center.x + s * 0.72f, center.y - s * 0.12f), Offset(center.x + s * 0.96f, center.y - s * 0.26f), s * 0.055f, StrokeCap.Round)
        }

        "critter_golden_dragonfly" -> {
            val flap = wingFlutter * 15f
            rotate(degrees = -12f + flap, pivot = Offset(center.x + s * 0.12f, center.y - s * 0.08f)) {
                drawOval(
                    brush = Brush.horizontalGradient(listOf(secondary.copy(alpha = 0.35f), accent.copy(alpha = 0.80f), Color.White.copy(alpha = 0.75f))),
                    topLeft = Offset(center.x - s * 0.92f, center.y - s * 0.72f),
                    size = Size(s * 1.12f, s * 0.36f)
                )
                drawOval(Color.White.copy(alpha = 0.72f), Offset(center.x - s * 0.92f, center.y - s * 0.72f), Size(s * 1.12f, s * 0.36f), style = Stroke(s * 0.045f))
                drawOval(
                    brush = Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.75f), accent.copy(alpha = 0.80f), secondary.copy(alpha = 0.35f))),
                    topLeft = Offset(center.x + s * 0.06f, center.y - s * 0.72f),
                    size = Size(s * 1.04f, s * 0.34f)
                )
            }
            rotate(degrees = 10f - flap * 0.8f, pivot = Offset(center.x + s * 0.10f, center.y - s * 0.04f)) {
                drawOval(secondary.copy(alpha = 0.56f), Offset(center.x - s * 0.78f, center.y - s * 0.32f), Size(s * 0.96f, s * 0.28f))
                drawOval(secondary.copy(alpha = 0.56f), Offset(center.x + s * 0.04f, center.y - s * 0.32f), Size(s * 0.90f, s * 0.26f))
            }
            for (seg in 0..4) {
                val sx = center.x - s * (0.20f + seg * 0.18f)
                val sy = center.y + s * (0.04f + seg * 0.07f)
                drawOval(
                    color = if (seg % 2 == 0) primary else Color(0xFFD97706),
                    topLeft = Offset(sx - s * 0.12f, sy - s * 0.09f),
                    size = Size(s * 0.24f, s * 0.18f)
                )
            }
            drawOval(
                brush = Brush.verticalGradient(listOf(Color(0xFFFFF3B0), primary, Color(0xFFB45309))),
                topLeft = Offset(center.x - s * 0.10f, center.y - s * 0.24f),
                size = Size(s * 0.56f, s * 0.44f)
            )
            drawCircle(Color(0xFF0096C7), s * 0.22f, Offset(center.x + s * 0.54f, center.y - s * 0.12f))
            drawCircle(Color(0xFF023E8A), s * 0.12f, Offset(center.x + s * 0.58f, center.y - s * 0.14f))
            drawCircle(Color.White, s * 0.06f, Offset(center.x + s * 0.50f, center.y - s * 0.20f))
        }

        "critter_snapping_beetle" -> {
            for (lx in listOf(-0.44f, 0.02f, 0.42f)) {
                drawLine(Color(0xFF064E3B), Offset(center.x + lx * s, center.y + s * 0.30f), Offset(center.x + (lx - 0.14f) * s, center.y + s * 0.62f), s * 0.08f, StrokeCap.Round)
            }
            drawOval(secondary, Offset(center.x - s * 0.84f, center.y - s * 0.44f), Size(s * 1.60f, s * 0.98f))
            drawOval(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF6EE7B7), primary, accent, secondary),
                    start = Offset(center.x - s * 0.7f, center.y - s * 0.45f),
                    end = Offset(center.x + s * 0.6f, center.y + s * 0.5f)
                ),
                topLeft = Offset(center.x - s * 0.74f, center.y - s * 0.42f),
                size = Size(s * 1.32f, s * 0.86f)
            )
            drawLine(Color(0xFF042F2E).copy(alpha = 0.7f), Offset(center.x - s * 0.70f, center.y + s * 0.02f), Offset(center.x + s * 0.48f, center.y + s * 0.02f), s * 0.06f, StrokeCap.Round)
            drawOval(Color.White.copy(alpha = 0.42f), Offset(center.x - s * 0.52f, center.y - s * 0.32f), Size(s * 0.72f, s * 0.20f))
            drawCircle(Color(0xFF065F46), s * 0.30f, Offset(center.x + s * 0.58f, center.y - s * 0.02f))
            drawCircle(Color.White, s * 0.10f, Offset(center.x + s * 0.64f, center.y - s * 0.12f))
            drawCircle(Color(0xFF0F172A), s * 0.05f, Offset(center.x + s * 0.66f, center.y - s * 0.12f))
            drawLine(Color(0xFFFFE57F), Offset(center.x + s * 0.80f, center.y - s * 0.10f), Offset(center.x + s * 1.00f, center.y - s * 0.24f), s * 0.06f, StrokeCap.Round)
            drawLine(Color(0xFFFFE57F), Offset(center.x + s * 0.80f, center.y + s * 0.08f), Offset(center.x + s * 1.00f, center.y + s * 0.20f), s * 0.06f, StrokeCap.Round)
        }

        "critter_pond_turtle" -> {
            drawOval(Color(0xFF40916C), Offset(center.x - s * 0.60f, center.y + s * 0.26f), Size(s * 0.38f, s * 0.34f))
            drawOval(Color(0xFF40916C), Offset(center.x + s * 0.22f, center.y + s * 0.26f), Size(s * 0.38f, s * 0.34f))
            drawOval(secondary, Offset(center.x - s * 0.78f, center.y + s * 0.16f), Size(s * 1.48f, s * 0.34f))
            drawArc(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF52B788), primary, Color(0xFF1B4332)),
                    center = Offset(center.x - s * 0.18f, center.y - s * 0.28f),
                    radius = s * 0.95f
                ),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(center.x - s * 0.78f, center.y - s * 0.58f),
                size = Size(s * 1.44f, s * 1.44f)
            )
            drawOval(accent.copy(alpha = 0.85f), Offset(center.x - s * 0.42f, center.y - s * 0.34f), Size(s * 0.34f, s * 0.26f))
            drawOval(secondary.copy(alpha = 0.88f), Offset(center.x - s * 0.02f, center.y - s * 0.38f), Size(s * 0.36f, s * 0.28f))
            drawOval(accent.copy(alpha = 0.80f), Offset(center.x + s * 0.26f, center.y - s * 0.16f), Size(s * 0.24f, s * 0.20f))
            drawRoundRect(secondary, Offset(center.x - s * 0.82f, center.y + s * 0.10f), Size(s * 1.54f, s * 0.14f), CornerRadius(s * 0.07f))
            drawCircle(Color(0xFF52B788), s * 0.34f, Offset(center.x + s * 0.80f, center.y + s * 0.02f))
            drawOval(accent, Offset(center.x + s * 0.64f, center.y + s * 0.04f), Size(s * 0.22f, s * 0.10f))
            drawCircle(Color.White, s * 0.11f, Offset(center.x + s * 0.88f, center.y - s * 0.08f))
            drawCircle(Color(0xFF0F172A), s * 0.055f, Offset(center.x + s * 0.90f, center.y - s * 0.08f))
        }

        "critter_koi_minnow" -> {
            val tailSwish = sin(phase * 3f) * s * 0.22f
            val tail = Path().apply {
                moveTo(center.x - s * 0.42f, center.y)
                quadraticTo(center.x - s * 0.78f, center.y - s * 0.56f + tailSwish, center.x - s * 1.12f, center.y - s * 0.44f + tailSwish)
                quadraticTo(center.x - s * 0.82f, center.y + tailSwish * 0.6f, center.x - s * 1.12f, center.y + s * 0.44f + tailSwish)
                quadraticTo(center.x - s * 0.78f, center.y + s * 0.56f + tailSwish, center.x - s * 0.42f, center.y)
                close()
            }
            drawPath(
                path = tail,
                brush = Brush.horizontalGradient(listOf(primary.copy(alpha = 0.72f), secondary.copy(alpha = 0.92f)))
            )
            drawOval(primary.copy(alpha = 0.75f), Offset(center.x - s * 0.26f, center.y - s * 0.58f), Size(s * 0.52f, s * 0.26f))
            drawOval(secondary.copy(alpha = 0.80f), Offset(center.x - s * 0.10f, center.y + s * 0.28f), Size(s * 0.44f, s * 0.24f))
            drawOval(
                brush = Brush.verticalGradient(listOf(Color.White, secondary, Color(0xFFE2E8F0))),
                topLeft = Offset(center.x - s * 0.62f, center.y - s * 0.40f),
                size = Size(s * 1.46f, s * 0.80f)
            )
            drawOval(primary, Offset(center.x - s * 0.06f, center.y - s * 0.34f), Size(s * 0.54f, s * 0.42f))
            drawOval(primary, Offset(center.x - s * 0.46f, center.y - s * 0.10f), Size(s * 0.38f, s * 0.34f))
            drawCircle(accent, s * 0.13f, Offset(center.x - s * 0.18f, center.y + s * 0.14f))
            drawCircle(Color(0xFF0F172A), s * 0.10f, Offset(center.x + s * 0.58f, center.y - s * 0.08f))
            drawCircle(Color.White, s * 0.038f, Offset(center.x + s * 0.55f, center.y - s * 0.11f))
            drawLine(primary, Offset(center.x + s * 0.80f, center.y + s * 0.08f), Offset(center.x + s * 0.96f, center.y + s * 0.20f), s * 0.05f, StrokeCap.Round)
        }

        "critter_axolotl" -> {
            val tailSwish = sin(phase * 2.5f) * s * 0.18f
            val tailFin = Path().apply {
                moveTo(center.x - s * 0.36f, center.y - s * 0.18f)
                quadraticTo(center.x - s * 0.82f, center.y - s * 0.46f + tailSwish, center.x - s * 1.15f, center.y + tailSwish)
                quadraticTo(center.x - s * 0.82f, center.y + s * 0.44f + tailSwish, center.x - s * 0.36f, center.y + s * 0.20f)
                close()
            }
            drawPath(tailFin, accent.copy(alpha = 0.85f))
            drawLine(primary, Offset(center.x - s * 0.40f, center.y + s * 0.02f), Offset(center.x - s * 1.06f, center.y + tailSwish), s * 0.24f, StrokeCap.Round)
            drawOval(
                brush = Brush.verticalGradient(listOf(accent, primary, Color(0xFFFF8FAB))),
                topLeft = Offset(center.x - s * 0.56f, center.y - s * 0.38f),
                size = Size(s * 1.34f, s * 0.78f)
            )
            drawCircle(primary, s * 0.14f, Offset(center.x - s * 0.26f, center.y + s * 0.38f))
            drawCircle(primary, s * 0.14f, Offset(center.x + s * 0.28f, center.y + s * 0.38f))
            listOf(-0.34f, -0.10f, 0.14f).forEachIndexed { i, dy ->
                val start = Offset(center.x + s * 0.20f, center.y + dy * s)
                val end = Offset(center.x - s * (0.04f + i * 0.04f), center.y + (dy - 0.36f) * s)
                drawLine(secondary, start, end, s * 0.11f, StrokeCap.Round)
                drawCircle(Color(0xFFFF85A2), s * 0.08f, end)
            }
            drawCircle(Color(0xFF1F2937), s * 0.10f, Offset(center.x + s * 0.54f, center.y - s * 0.08f))
            drawCircle(Color.White, s * 0.036f, Offset(center.x + s * 0.51f, center.y - s * 0.11f))
            drawCircle(secondary.copy(alpha = 0.45f), s * 0.11f, Offset(center.x + s * 0.44f, center.y + s * 0.14f))
        }

        // ==================== 10 NEW POND PETS (LEVELS 190 -> 1,000) ====================

        "critter_river_otter" -> {
            // Soft aqua water ripple underneath
            drawOval(
                color = accent.copy(alpha = 0.38f),
                topLeft = Offset(center.x - s * 1.02f, center.y + s * 0.26f),
                size = Size(s * 2.04f, s * 0.42f),
                style = Stroke(s * 0.07f)
            )
            // Swishing otter tail
            val tailBob = sin(phase * 2.4f) * s * 0.12f
            drawLine(
                color = Color(0xFF6B3E1E),
                start = Offset(center.x - s * 0.48f, center.y + s * 0.16f),
                end = Offset(center.x - s * 1.05f, center.y + s * 0.04f + tailBob),
                strokeWidth = s * 0.26f,
                cap = StrokeCap.Round
            )
            // Cozy cocoa otter body & soft cream tummy
            drawOval(
                brush = Brush.verticalGradient(listOf(Color(0xFFA46B39), primary, Color(0xFF5C3317))),
                topLeft = Offset(center.x - s * 0.72f, center.y - s * 0.32f),
                size = Size(s * 1.38f, s * 0.76f)
            )
            drawOval(secondary, Offset(center.x - s * 0.36f, center.y - s * 0.08f), Size(s * 0.76f, s * 0.46f))
            // Lucky pink pearl clam held by little paws
            drawOval(Color(0xFFFFB3C6), Offset(center.x - s * 0.12f, center.y - s * 0.20f), Size(s * 0.38f, s * 0.30f))
            drawOval(Color(0xFFFFE5EC), Offset(center.x - s * 0.04f, center.y - s * 0.14f), Size(s * 0.20f, s * 0.14f))
            drawCircle(primary, s * 0.12f, Offset(center.x - s * 0.12f, center.y + s * 0.02f))
            drawCircle(primary, s * 0.12f, Offset(center.x + s * 0.24f, center.y + s * 0.02f))
            // Rounded ears + otter head + cream muzzle
            drawCircle(Color(0xFF6B3E1E), s * 0.14f, Offset(center.x + s * 0.36f, center.y - s * 0.46f))
            drawCircle(Color(0xFF6B3E1E), s * 0.14f, Offset(center.x + s * 0.72f, center.y - s * 0.44f))
            drawCircle(primary, s * 0.38f, Offset(center.x + s * 0.56f, center.y - s * 0.16f))
            drawOval(secondary, Offset(center.x + s * 0.38f, center.y - s * 0.18f), Size(s * 0.48f, s * 0.34f))
            // Shiny nose, eyes & whiskers
            drawOval(Color(0xFF2B1810), Offset(center.x + s * 0.64f, center.y - s * 0.12f), Size(s * 0.18f, s * 0.12f))
            drawCircle(Color(0xFF1F2937), s * 0.085f, Offset(center.x + s * 0.56f, center.y - s * 0.24f))
            drawCircle(Color.White, s * 0.032f, Offset(center.x + s * 0.53f, center.y - s * 0.27f))
            drawLine(Color(0xFF5C3317), Offset(center.x + s * 0.78f, center.y - s * 0.04f), Offset(center.x + s * 1.00f, center.y - s * 0.10f), s * 0.04f, StrokeCap.Round)
            drawLine(Color(0xFF5C3317), Offset(center.x + s * 0.78f, center.y + s * 0.04f), Offset(center.x + s * 0.98f, center.y + s * 0.08f), s * 0.04f, StrokeCap.Round)
        }

        "critter_kingfisher" -> {
            // Tail feathers
            val tailPath = Path().apply {
                moveTo(center.x - s * 0.36f, center.y + s * 0.06f)
                lineTo(center.x - s * 1.04f, center.y - s * 0.12f)
                lineTo(center.x - s * 0.92f, center.y + s * 0.26f)
                close()
            }
            drawPath(tailPath, Color(0xFF023E8A))
            // Back fluttering sapphire wing
            rotate(degrees = -18f + wingFlutter * 24f, pivot = Offset(center.x - s * 0.02f, center.y - s * 0.16f)) {
                drawOval(
                    brush = Brush.linearGradient(listOf(accent, primary, Color(0xFF023E8A))),
                    topLeft = Offset(center.x - s * 0.56f, center.y - s * 0.94f),
                    size = Size(s * 0.88f, s * 0.52f)
                )
            }
            // Warm sunset-orange chest & sleek sapphire back
            drawOval(secondary, Offset(center.x - s * 0.44f, center.y - s * 0.18f), Size(s * 0.96f, s * 0.68f))
            drawArc(
                brush = Brush.horizontalGradient(listOf(Color(0xFF023E8A), primary, accent)),
                startAngle = 185f,
                sweepAngle = 170f,
                useCenter = true,
                topLeft = Offset(center.x - s * 0.50f, center.y - s * 0.36f),
                size = Size(s * 1.06f, s * 0.74f)
            )
            // Front wing accent
            rotate(degrees = 10f - wingFlutter * 20f, pivot = Offset(center.x + s * 0.04f, center.y - s * 0.06f)) {
                drawOval(primary, Offset(center.x - s * 0.44f, center.y - s * 0.24f), Size(s * 0.74f, s * 0.34f))
                drawOval(accent.copy(alpha = 0.75f), Offset(center.x - s * 0.30f, center.y - s * 0.16f), Size(s * 0.44f, s * 0.14f))
            }
            // Cobalt head, white throat patch, pointed kingfisher beak & sparkling eye
            drawCircle(primary, s * 0.34f, Offset(center.x + s * 0.42f, center.y - s * 0.22f))
            drawOval(Color.White, Offset(center.x + s * 0.22f, center.y - s * 0.12f), Size(s * 0.34f, s * 0.20f))
            val beak = Path().apply {
                moveTo(center.x + s * 0.68f, center.y - s * 0.32f)
                lineTo(center.x + s * 1.24f, center.y - s * 0.18f)
                lineTo(center.x + s * 0.68f, center.y - s * 0.08f)
                close()
            }
            drawPath(beak, Color(0xFF1E293B))
            drawCircle(Color.White, s * 0.11f, Offset(center.x + s * 0.50f, center.y - s * 0.28f))
            drawCircle(Color(0xFF0F172A), s * 0.06f, Offset(center.x + s * 0.52f, center.y - s * 0.28f))
        }

        "critter_pond_snail" -> {
            val bob = sin(phase * 2f) * s * 0.06f
            // Soft golden-cream snail body
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(Color(0xFFFFD166), secondary, Color(0xFFFFF8DC))),
                topLeft = Offset(center.x - s * 0.88f, center.y + s * 0.12f),
                size = Size(s * 1.72f, s * 0.42f),
                cornerRadius = CornerRadius(s * 0.22f)
            )
            // Opalescent lavender-and-pearl spiral shell
            val shellCenter = Offset(center.x - s * 0.16f, center.y - s * 0.16f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White, accent, primary, Color(0xFF6D28D9)),
                    center = Offset(shellCenter.x - s * 0.14f, shellCenter.y - s * 0.16f),
                    radius = s * 0.68f
                ),
                radius = s * 0.58f,
                center = shellCenter
            )
            // Golden spiral swirl rings on shell
            drawArc(
                color = Color(0xFFFFE5A3),
                startAngle = 20f,
                sweepAngle = 290f,
                useCenter = false,
                topLeft = Offset(shellCenter.x - s * 0.38f, shellCenter.y - s * 0.38f),
                size = Size(s * 0.76f, s * 0.76f),
                style = Stroke(s * 0.075f, cap = StrokeCap.Round)
            )
            drawArc(
                color = Color.White.copy(alpha = 0.85f),
                startAngle = 40f,
                sweepAngle = 250f,
                useCenter = false,
                topLeft = Offset(shellCenter.x - s * 0.18f, shellCenter.y - s * 0.18f),
                size = Size(s * 0.36f, s * 0.36f),
                style = Stroke(s * 0.065f, cap = StrokeCap.Round)
            )
            // Cute smiling head + bobbing eyestalks
            drawCircle(secondary, s * 0.26f, Offset(center.x + s * 0.64f, center.y + s * 0.20f))
            drawLine(secondary, Offset(center.x + s * 0.58f, center.y + s * 0.02f), Offset(center.x + s * 0.52f, center.y - s * 0.36f + bob), s * 0.08f, StrokeCap.Round)
            drawLine(secondary, Offset(center.x + s * 0.74f, center.y + s * 0.02f), Offset(center.x + s * 0.86f, center.y - s * 0.32f - bob), s * 0.08f, StrokeCap.Round)
            drawCircle(Color.White, s * 0.11f, Offset(center.x + s * 0.52f, center.y - s * 0.38f + bob))
            drawCircle(Color(0xFF1F2937), s * 0.055f, Offset(center.x + s * 0.54f, center.y - s * 0.38f + bob))
            drawCircle(Color.White, s * 0.11f, Offset(center.x + s * 0.86f, center.y - s * 0.34f - bob))
            drawCircle(Color(0xFF1F2937), s * 0.055f, Offset(center.x + s * 0.88f, center.y - s * 0.34f - bob))
            drawCircle(Color(0xFFFF85A2).copy(alpha = 0.55f), s * 0.08f, Offset(center.x + s * 0.72f, center.y + s * 0.28f))
        }

        "critter_lunar_moth" -> {
            val glowA = 0.38f + 0.24f * sin(phase * 2f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(primary.copy(alpha = glowA), Color.Transparent),
                    center = center,
                    radius = s * 1.25f
                ),
                radius = s * 1.25f,
                center = center
            )
            val flap = wingFlutter * 14f
            // Left & right seafoam swallowtail wings
            rotate(degrees = -8f + flap, pivot = center) {
                drawOval(
                    brush = Brush.linearGradient(listOf(accent, primary, Color(0xFF38B000))),
                    topLeft = Offset(center.x - s * 1.06f, center.y - s * 0.72f),
                    size = Size(s * 1.06f, s * 0.72f)
                )
                // Swallowtail ribbon on left hindwing
                val leftTail = Path().apply {
                    moveTo(center.x - s * 0.58f, center.y - s * 0.06f)
                    quadraticTo(center.x - s * 0.84f, center.y + s * 0.42f, center.x - s * 0.54f, center.y + s * 0.90f)
                    quadraticTo(center.x - s * 0.30f, center.y + s * 0.45f, center.x - s * 0.16f, center.y + s * 0.04f)
                    close()
                }
                drawPath(leftTail, primary.copy(alpha = 0.90f))
                drawCircle(secondary, s * 0.14f, Offset(center.x - s * 0.58f, center.y - s * 0.34f))
                drawCircle(accent, s * 0.07f, Offset(center.x - s * 0.58f, center.y - s * 0.34f))
            }
            rotate(degrees = 8f - flap, pivot = center) {
                drawOval(
                    brush = Brush.linearGradient(listOf(Color(0xFF38B000), primary, accent)),
                    topLeft = Offset(center.x, center.y - s * 0.72f),
                    size = Size(s * 1.06f, s * 0.72f)
                )
                val rightTail = Path().apply {
                    moveTo(center.x + s * 0.58f, center.y - s * 0.06f)
                    quadraticTo(center.x + s * 0.84f, center.y + s * 0.42f, center.x + s * 0.54f, center.y + s * 0.90f)
                    quadraticTo(center.x + s * 0.30f, center.y + s * 0.45f, center.x + s * 0.16f, center.y + s * 0.04f)
                    close()
                }
                drawPath(rightTail, primary.copy(alpha = 0.90f))
                drawCircle(secondary, s * 0.14f, Offset(center.x + s * 0.58f, center.y - s * 0.34f))
                drawCircle(accent, s * 0.07f, Offset(center.x + s * 0.58f, center.y - s * 0.34f))
            }
            // Fluffy cream thorax & feathery golden antennae
            drawOval(Color(0xFFFFFBF2), Offset(center.x - s * 0.18f, center.y - s * 0.46f), Size(s * 0.36f, s * 0.86f))
            drawLine(Color(0xFFFFB703), Offset(center.x - s * 0.08f, center.y - s * 0.44f), Offset(center.x - s * 0.32f, center.y - s * 0.82f), s * 0.08f, StrokeCap.Round)
            drawLine(Color(0xFFFFB703), Offset(center.x + s * 0.08f, center.y - s * 0.44f), Offset(center.x + s * 0.32f, center.y - s * 0.82f), s * 0.08f, StrokeCap.Round)
            drawCircle(Color(0xFF1F2937), s * 0.055f, Offset(center.x - s * 0.08f, center.y - s * 0.34f))
            drawCircle(Color(0xFF1F2937), s * 0.055f, Offset(center.x + s * 0.08f, center.y - s * 0.34f))
        }

        "critter_crystal_newt" -> {
            val tailWave = sin(phase * 2.8f) * s * 0.20f
            // Translucent sparkling tail
            val tail = Path().apply {
                moveTo(center.x - s * 0.34f, center.y - s * 0.18f)
                quadraticTo(center.x - s * 0.80f, center.y - s * 0.44f + tailWave, center.x - s * 1.18f, center.y + tailWave)
                quadraticTo(center.x - s * 0.80f, center.y + s * 0.42f + tailWave, center.x - s * 0.34f, center.y + s * 0.20f)
                close()
            }
            drawPath(tail, Brush.horizontalGradient(listOf(secondary.copy(alpha = 0.72f), primary.copy(alpha = 0.86f))))
            // Glowing amethyst scalloped dorsal crest
            for (i in 0..4) {
                val cx = center.x - s * 0.56f + i * s * 0.24f
                val cy = center.y - s * 0.34f + (if (i == 0) tailWave * 0.35f else 0f)
                drawCircle(secondary.copy(alpha = 0.85f), s * 0.13f, Offset(cx, cy))
                drawCircle(Color(0xFFE0AAFF), s * 0.055f, Offset(cx, cy - s * 0.03f))
            }
            // Crystal aquamarine body & feet
            drawCircle(primary, s * 0.14f, Offset(center.x - s * 0.28f, center.y + s * 0.36f))
            drawCircle(primary, s * 0.14f, Offset(center.x + s * 0.32f, center.y + s * 0.36f))
            drawOval(
                brush = Brush.linearGradient(listOf(Color.White, accent, primary, Color(0xFF0096C7))),
                topLeft = Offset(center.x - s * 0.58f, center.y - s * 0.32f),
                size = Size(s * 1.42f, s * 0.68f)
            )
            // Crystalline starry spots & jewel eye
            drawCircle(Color.White.copy(alpha = 0.85f), s * 0.075f, Offset(center.x - s * 0.18f, center.y - s * 0.06f))
            drawCircle(Color(0xFFE0AAFF), s * 0.085f, Offset(center.x + s * 0.12f, center.y + s * 0.06f))
            drawCircle(Color.White, s * 0.12f, Offset(center.x + s * 0.58f, center.y - s * 0.08f))
            drawCircle(secondary, s * 0.065f, Offset(center.x + s * 0.60f, center.y - s * 0.08f))
        }

        "critter_lotus_duckling" -> {
            // Soft water ripple
            drawOval(
                color = Color(0xFF56CFE1).copy(alpha = 0.42f),
                topLeft = Offset(center.x - s * 0.92f, center.y + s * 0.34f),
                size = Size(s * 1.84f, s * 0.36f),
                style = Stroke(s * 0.07f)
            )
            // Fluffy golden duckling body & upturned tail
            val tail = Path().apply {
                moveTo(center.x - s * 0.50f, center.y - s * 0.04f)
                lineTo(center.x - s * 0.96f, center.y - s * 0.24f)
                lineTo(center.x - s * 0.62f, center.y + s * 0.26f)
                close()
            }
            drawPath(tail, primary)
            drawOval(
                brush = Brush.verticalGradient(listOf(Color(0xFFFFF3B0), primary, Color(0xFFF4A261))),
                topLeft = Offset(center.x - s * 0.72f, center.y - s * 0.14f),
                size = Size(s * 1.32f, s * 0.68f)
            )
            // Little flapping golden wing
            rotate(degrees = wingFlutter * 10f, pivot = Offset(center.x - s * 0.02f, center.y + s * 0.12f)) {
                drawOval(Color(0xFFFFE57F), Offset(center.x - s * 0.38f, center.y + s * 0.02f), Size(s * 0.56f, s * 0.32f))
            }
            // Cute round head, orange bill & rosy cheek
            drawCircle(primary, s * 0.40f, Offset(center.x + s * 0.44f, center.y - s * 0.26f))
            drawOval(secondary, Offset(center.x + s * 0.72f, center.y - s * 0.24f), Size(s * 0.36f, s * 0.20f))
            drawCircle(Color(0xFF1F2937), s * 0.095f, Offset(center.x + s * 0.56f, center.y - s * 0.34f))
            drawCircle(Color.White, s * 0.036f, Offset(center.x + s * 0.53f, center.y - s * 0.37f))
            drawCircle(accent.copy(alpha = 0.52f), s * 0.10f, Offset(center.x + s * 0.44f, center.y - s * 0.16f))
            // Mini blooming pink lotus crown on top of head!
            val crown = Offset(center.x + s * 0.40f, center.y - s * 0.68f)
            drawOval(Color(0xFF2DC653), Offset(crown.x - s * 0.30f, crown.y + s * 0.02f), Size(s * 0.60f, s * 0.16f))
            drawOval(accent, Offset(crown.x - s * 0.26f, crown.y - s * 0.16f), Size(s * 0.24f, s * 0.26f))
            drawOval(accent, Offset(crown.x + s * 0.02f, crown.y - s * 0.16f), Size(s * 0.24f, s * 0.26f))
            drawOval(Color(0xFFFFB3C6), Offset(crown.x - s * 0.12f, crown.y - s * 0.24f), Size(s * 0.24f, s * 0.30f))
            drawCircle(Color(0xFFFFE66D), s * 0.07f, Offset(crown.x, crown.y - s * 0.06f))
        }

        "critter_rainbow_seahorse" -> {
            val bob = sin(phase * 2.5f) * s * 0.08f
            // Fluttering translucent golden dorsal fin
            rotate(degrees = wingFlutter * 18f, pivot = Offset(center.x - s * 0.26f, center.y - s * 0.04f)) {
                val fin = Path().apply {
                    moveTo(center.x - s * 0.22f, center.y - s * 0.24f)
                    quadraticTo(center.x - s * 0.78f, center.y - s * 0.20f, center.x - s * 0.68f, center.y + s * 0.18f)
                    quadraticTo(center.x - s * 0.42f, center.y + s * 0.22f, center.x - s * 0.22f, center.y + s * 0.16f)
                    close()
                }
                drawPath(fin, accent.copy(alpha = 0.85f))
            }
            // Curled spiral prismatic tail
            drawArc(
                brush = Brush.verticalGradient(listOf(primary, accent, secondary)),
                startAngle = -20f,
                sweepAngle = 250f,
                useCenter = false,
                topLeft = Offset(center.x - s * 0.34f, center.y + s * 0.26f + bob),
                size = Size(s * 0.64f, s * 0.64f),
                style = Stroke(s * 0.20f, cap = StrokeCap.Round)
            )
            // S-curved prismatic torso
            drawOval(
                brush = Brush.verticalGradient(listOf(primary, accent, secondary)),
                topLeft = Offset(center.x - s * 0.34f, center.y - s * 0.36f),
                size = Size(s * 0.74f, s * 0.84f)
            )
            // Belly ridges
            for (r in 0..2) {
                val ry = center.y - s * 0.14f + r * s * 0.18f
                drawLine(Color.White.copy(alpha = 0.68f), Offset(center.x + s * 0.10f, ry), Offset(center.x + s * 0.34f, ry), s * 0.055f, StrokeCap.Round)
            }
            // Head, royal crest spikes & cute trumpet snout
            drawCircle(primary, s * 0.32f, Offset(center.x + s * 0.10f, center.y - s * 0.56f))
            drawLine(accent, Offset(center.x - s * 0.06f, center.y - s * 0.80f), Offset(center.x - s * 0.22f, center.y - s * 0.98f), s * 0.09f, StrokeCap.Round)
            drawLine(secondary, Offset(center.x + s * 0.08f, center.y - s * 0.84f), Offset(center.x + s * 0.04f, center.y - s * 1.04f), s * 0.09f, StrokeCap.Round)
            drawRoundRect(
                color = primary,
                topLeft = Offset(center.x + s * 0.30f, center.y - s * 0.62f),
                size = Size(s * 0.46f, s * 0.16f),
                cornerRadius = CornerRadius(s * 0.08f)
            )
            drawCircle(Color.White, s * 0.11f, Offset(center.x + s * 0.18f, center.y - s * 0.60f))
            drawCircle(Color(0xFF1F2937), s * 0.06f, Offset(center.x + s * 0.20f, center.y - s * 0.60f))
        }

        "critter_starlight_jelly" -> {
            val pulse = 0.55f + 0.30f * sin(phase * 2.2f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(secondary.copy(alpha = 0.42f * pulse), primary.copy(alpha = 0.24f * pulse), Color.Transparent),
                    center = Offset(center.x, center.y - s * 0.12f),
                    radius = s * 1.35f
                ),
                radius = s * 1.35f,
                center = Offset(center.x, center.y - s * 0.12f)
            )
            // 4 flowing starlight ribbon tentacles
            listOf(-0.42f, -0.14f, 0.14f, 0.42f).forEachIndexed { idx, tx ->
                val sway = sin(phase * 2.5f + idx * 1.1f) * s * 0.18f
                val tentacle = Path().apply {
                    moveTo(center.x + tx * s, center.y + s * 0.10f)
                    quadraticTo(center.x + tx * s + sway, center.y + s * 0.52f, center.x + tx * s - sway * 0.6f, center.y + s * 0.96f)
                }
                val tint = if (idx % 2 == 0) secondary else accent
                drawPath(tentacle, tint.copy(alpha = 0.85f), style = Stroke(s * 0.09f, cap = StrokeCap.Round))
                drawCircle(Color.White, s * 0.055f, Offset(center.x + tx * s - sway * 0.6f, center.y + s * 0.96f))
            }
            // Translucent cosmic jelly bell dome
            drawArc(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White, secondary.copy(alpha = 0.82f), primary),
                    center = Offset(center.x - s * 0.14f, center.y - s * 0.44f),
                    radius = s * 0.90f
                ),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(center.x - s * 0.72f, center.y - s * 0.80f),
                size = Size(s * 1.44f, s * 1.66f)
            )
            // Scalloped luminous rim
            drawRoundRect(
                color = accent.copy(alpha = 0.72f),
                topLeft = Offset(center.x - s * 0.74f, center.y + s * 0.02f),
                size = Size(s * 1.48f, s * 0.16f),
                cornerRadius = CornerRadius(s * 0.08f)
            )
            // Kawaii starry eyes on the bell
            drawCircle(Color(0xFF1E1B4B), s * 0.085f, Offset(center.x - s * 0.22f, center.y - s * 0.22f))
            drawCircle(Color.White, s * 0.035f, Offset(center.x - s * 0.25f, center.y - s * 0.25f))
            drawCircle(Color(0xFF1E1B4B), s * 0.085f, Offset(center.x + s * 0.22f, center.y - s * 0.22f))
            drawCircle(Color.White, s * 0.035f, Offset(center.x + s * 0.19f, center.y - s * 0.25f))
        }

        "critter_emerald_water_dragon" -> {
            val glowA = 0.42f + 0.25f * sin(phase * 2f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = glowA), primary.copy(alpha = glowA * 0.35f), Color.Transparent),
                    center = center,
                    radius = s * 1.35f
                ),
                radius = s * 1.35f,
                center = center
            )
            // Fluttering teal-and-gold dragon wings
            rotate(degrees = -14f + wingFlutter * 20f, pivot = Offset(center.x - s * 0.04f, center.y - s * 0.14f)) {
                val wing = Path().apply {
                    moveTo(center.x - s * 0.04f, center.y - s * 0.16f)
                    lineTo(center.x - s * 0.76f, center.y - s * 0.94f)
                    quadraticTo(center.x - s * 0.20f, center.y - s * 0.74f, center.x + s * 0.22f, center.y - s * 0.76f)
                    lineTo(center.x + s * 0.14f, center.y - s * 0.16f)
                    close()
                }
                drawPath(wing, Brush.verticalGradient(listOf(accent, primary)))
                drawPath(wing, secondary.copy(alpha = 0.85f), style = Stroke(s * 0.055f))
            }
            // Curving emerald tail with aqua fin tip
            val tailWave = sin(phase * 2.8f) * s * 0.16f
            val tailPath = Path().apply {
                moveTo(center.x - s * 0.36f, center.y + s * 0.08f)
                quadraticTo(center.x - s * 0.84f, center.y + s * 0.40f + tailWave, center.x - s * 1.12f, center.y - s * 0.08f + tailWave)
            }
            drawPath(tailPath, primary, style = Stroke(s * 0.24f, cap = StrokeCap.Round))
            drawCircle(accent, s * 0.16f, Offset(center.x - s * 1.12f, center.y - s * 0.10f + tailWave))
            // Sinuous emerald body + golden belly plates
            drawOval(
                brush = Brush.verticalGradient(listOf(Color(0xFF34D399), primary, Color(0xFF065F46))),
                topLeft = Offset(center.x - s * 0.56f, center.y - s * 0.30f),
                size = Size(s * 1.18f, s * 0.70f)
            )
            drawOval(secondary, Offset(center.x - s * 0.28f, center.y + s * 0.04f), Size(s * 0.74f, s * 0.30f))
            // Dragon head, golden curved horns, aqua mane & bright golden eye
            drawCircle(primary, s * 0.34f, Offset(center.x + s * 0.56f, center.y - s * 0.16f))
            drawOval(Color(0xFF34D399), Offset(center.x + s * 0.64f, center.y - s * 0.18f), Size(s * 0.42f, s * 0.26f))
            drawLine(secondary, Offset(center.x + s * 0.46f, center.y - s * 0.44f), Offset(center.x + s * 0.26f, center.y - s * 0.78f), s * 0.09f, StrokeCap.Round)
            drawLine(secondary, Offset(center.x + s * 0.62f, center.y - s * 0.44f), Offset(center.x + s * 0.52f, center.y - s * 0.76f), s * 0.09f, StrokeCap.Round)
            drawCircle(accent, s * 0.12f, Offset(center.x + s * 0.26f, center.y - s * 0.26f))
            drawCircle(secondary, s * 0.11f, Offset(center.x + s * 0.64f, center.y - s * 0.22f))
            drawCircle(Color(0xFF0F172A), s * 0.055f, Offset(center.x + s * 0.66f, center.y - s * 0.22f))
        }

        else -> {
            // Celestial Lotus Phoenix — Ultimate Level 1,000 Mythic Pond Pet!
            val pulse = 0.62f + 0.30f * sin(phase * 2.4f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(primary.copy(alpha = 0.55f * pulse), secondary.copy(alpha = 0.30f * pulse), accent.copy(alpha = 0.18f * pulse), Color.Transparent),
                    center = center,
                    radius = s * 1.55f
                ),
                radius = s * 1.55f,
                center = center
            )
            // Flowing triple nebula phoenix tail plumes
            listOf(-0.24f, 0.02f, 0.28f).forEachIndexed { idx, dy ->
                val sway = sin(phase * 2.6f + idx * 0.9f) * s * 0.16f
                val plume = Path().apply {
                    moveTo(center.x - s * 0.26f, center.y + s * 0.06f)
                    quadraticTo(
                        center.x - s * 0.76f,
                        center.y + dy * s + sway,
                        center.x - s * 1.24f,
                        center.y + (dy * 1.45f) * s + sway
                    )
                }
                val color = when (idx) {
                    0 -> primary
                    1 -> secondary
                    else -> accent
                }
                drawPath(plume, color.copy(alpha = 0.92f), style = Stroke(s * 0.12f, cap = StrokeCap.Round))
                drawCircle(Color.White, s * 0.075f, Offset(center.x - s * 1.24f, center.y + (dy * 1.45f) * s + sway))
            }
            // Sweeping lotus-flame wings
            val flap = wingFlutter * 20f
            rotate(degrees = -16f + flap, pivot = Offset(center.x + s * 0.02f, center.y - s * 0.12f)) {
                val upperWing = Path().apply {
                    moveTo(center.x - s * 0.06f, center.y - s * 0.08f)
                    quadraticTo(center.x - s * 0.62f, center.y - s * 0.98f, center.x + s * 0.26f, center.y - s * 0.92f)
                    quadraticTo(center.x + s * 0.42f, center.y - s * 0.46f, center.x + s * 0.14f, center.y - s * 0.06f)
                    close()
                }
                drawPath(upperWing, Brush.linearGradient(listOf(accent, secondary, primary)))
                drawPath(upperWing, Color.White.copy(alpha = 0.70f), style = Stroke(s * 0.045f))
            }
            rotate(degrees = 14f - flap * 0.75f, pivot = Offset(center.x + s * 0.06f, center.y + s * 0.06f)) {
                drawOval(
                    brush = Brush.horizontalGradient(listOf(secondary, primary, Color(0xFFFFF3B0))),
                    topLeft = Offset(center.x - s * 0.46f, center.y - s * 0.14f),
                    size = Size(s * 0.74f, s * 0.36f)
                )
            }
            // Radiant golden-lotus body & noble head
            drawOval(
                brush = Brush.verticalGradient(listOf(Color(0xFFFFF8DC), primary, secondary)),
                topLeft = Offset(center.x - s * 0.38f, center.y - s * 0.26f),
                size = Size(s * 0.94f, s * 0.64f)
            )
            drawCircle(primary, s * 0.31f, Offset(center.x + s * 0.50f, center.y - s * 0.24f))
            // Lotus crown crest + golden celestial halo above head
            drawLine(secondary, Offset(center.x + s * 0.38f, center.y - s * 0.52f), Offset(center.x + s * 0.22f, center.y - s * 0.78f), s * 0.09f, StrokeCap.Round)
            drawLine(accent, Offset(center.x + s * 0.50f, center.y - s * 0.54f), Offset(center.x + s * 0.44f, center.y - s * 0.84f), s * 0.09f, StrokeCap.Round)
            drawOval(
                color = Color(0xFFFFE66D),
                topLeft = Offset(center.x + s * 0.24f, center.y - s * 0.96f),
                size = Size(s * 0.52f, s * 0.18f),
                style = Stroke(s * 0.065f)
            )
            // Beak & starry eye
            val beak = Path().apply {
                moveTo(center.x + s * 0.76f, center.y - s * 0.30f)
                lineTo(center.x + s * 1.06f, center.y - s * 0.20f)
                lineTo(center.x + s * 0.76f, center.y - s * 0.12f)
                close()
            }
            drawPath(beak, Color(0xFFFFE66D))
            drawCircle(Color(0xFF1E1B4B), s * 0.095f, Offset(center.x + s * 0.58f, center.y - s * 0.28f))
            drawCircle(Color.White, s * 0.042f, Offset(center.x + s * 0.55f, center.y - s * 0.31f))
            // Orbiting stardust motes
            for (m in 0..2) {
                val angle = phase * 1.8f + m * (2f * PI.toFloat() / 3f)
                val mx = center.x + cos(angle) * s * 1.04f
                val my = center.y + sin(angle) * s * 0.62f
                drawCircle(if (m % 2 == 0) accent else Color(0xFFFFE66D), s * 0.07f, Offset(mx, my))
                drawCircle(Color.White, s * 0.035f, Offset(mx, my))
            }
        }
    }
}
