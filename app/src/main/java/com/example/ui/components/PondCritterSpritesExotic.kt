package com.example.ui.components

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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal fun DrawScope.drawKingfisher(
    center: Offset,
    s: Float,
    wingFlutter: Float,
    primary: Color,
    secondary: Color,
    accent: Color
) {
    // Sleek sapphire wedge tail feathers anchored cleanly into rump
    val tailPath = Path().apply {
        moveTo(center.x - s * 0.34f, center.y + s * 0.06f)
        lineTo(center.x - s * 0.98f, center.y + s * 0.02f)
        lineTo(center.x - s * 0.90f, center.y + s * 0.24f)
        lineTo(center.x - s * 0.34f, center.y + s * 0.24f)
        close()
    }
    drawPath(tailPath, Color(0xFF023E8A))

    // Far fluttering sapphire wing — sculpted feathered bird wing anchored inside the shoulder (no floating oval!)
    rotate(degrees = -12f + wingFlutter * 18f, pivot = Offset(center.x + s * 0.06f, center.y - s * 0.12f)) {
        val farWing = Path().apply {
            moveTo(center.x + s * 0.14f, center.y - s * 0.10f)
            cubicTo(
                center.x - s * 0.06f, center.y - s * 0.56f,
                center.x - s * 0.44f, center.y - s * 0.88f,
                center.x - s * 0.64f, center.y - s * 0.78f
            )
            cubicTo(
                center.x - s * 0.60f, center.y - s * 0.46f,
                center.x - s * 0.36f, center.y - s * 0.18f,
                center.x - s * 0.14f, center.y - s * 0.04f
            )
            close()
        }
        drawPath(
            farWing,
            Brush.linearGradient(
                colors = listOf(accent, primary, Color(0xFF023E8A)),
                start = Offset(center.x - s * 0.56f, center.y - s * 0.82f),
                end = Offset(center.x + s * 0.10f, center.y - s * 0.06f)
            )
        )
    }

    // Tiny tucked orange kingfisher feet under belly
    drawOval(Color(0xFFE85D04), Offset(center.x - s * 0.06f, center.y + s * 0.38f), Size(s * 0.14f, s * 0.10f))
    drawOval(Color(0xFFE85D04), Offset(center.x + s * 0.10f, center.y + s * 0.38f), Size(s * 0.14f, s * 0.10f))

    // Smooth plump teardrop bird torso in warm sunset-orange chest
    val torsoPath = Path().apply {
        moveTo(center.x + s * 0.48f, center.y - s * 0.08f)
        cubicTo(
            center.x + s * 0.56f, center.y + s * 0.32f,
            center.x + s * 0.14f, center.y + s * 0.48f,
            center.x - s * 0.24f, center.y + s * 0.34f
        )
        cubicTo(
            center.x - s * 0.52f, center.y + s * 0.24f,
            center.x - s * 0.54f, center.y - s * 0.08f,
            center.x - s * 0.20f, center.y - s * 0.24f
        )
        cubicTo(
            center.x + s * 0.06f, center.y - s * 0.36f,
            center.x + s * 0.42f, center.y - s * 0.30f,
            center.x + s * 0.48f, center.y - s * 0.08f
        )
        close()
    }
    drawPath(
        torsoPath,
        Brush.verticalGradient(listOf(Color(0xFFFFB703), secondary, Color(0xFFDC5B00)))
    )

    // Sleek iridescent sapphire-and-turquoise back mantle flowing smoothly along the upper back
    val mantlePath = Path().apply {
        moveTo(center.x + s * 0.36f, center.y - s * 0.24f)
        cubicTo(
            center.x + s * 0.06f, center.y - s * 0.38f,
            center.x - s * 0.44f, center.y - s * 0.18f,
            center.x - s * 0.50f, center.y + s * 0.12f
        )
        quadraticTo(center.x - s * 0.06f, center.y + s * 0.08f, center.x + s * 0.32f, center.y - s * 0.04f)
        close()
    }
    drawPath(
        mantlePath,
        Brush.horizontalGradient(listOf(Color(0xFF023E8A), primary, accent))
    )

    // Near fluttering feathered wing anchored cleanly at the shoulder
    rotate(degrees = 10f - wingFlutter * 16f, pivot = Offset(center.x + s * 0.12f, center.y - s * 0.06f)) {
        val nearWing = Path().apply {
            moveTo(center.x + s * 0.18f, center.y - s * 0.10f)
            cubicTo(
                center.x - s * 0.06f, center.y - s * 0.24f,
                center.x - s * 0.44f, center.y - s * 0.16f,
                center.x - s * 0.62f, center.y + s * 0.06f
            )
            cubicTo(
                center.x - s * 0.40f, center.y + s * 0.20f,
                center.x - s * 0.04f, center.y + s * 0.18f,
                center.x + s * 0.16f, center.y + s * 0.04f
            )
            close()
        }
        drawPath(
            nearWing,
            Brush.horizontalGradient(listOf(Color(0xFF023E8A), primary, Color(0xFF0096C7)))
        )
        // Iridescent turquoise feather highlight stripe inside wing
        val featherSheen = Path().apply {
            moveTo(center.x + s * 0.06f, center.y - s * 0.04f)
            quadraticTo(center.x - s * 0.18f, center.y - s * 0.06f, center.x - s * 0.40f, center.y + s * 0.04f)
        }
        drawPath(featherSheen, accent.copy(alpha = 0.85f), style = Stroke(s * 0.065f, cap = StrokeCap.Round))
    }

    // Crisp cobalt head, iconic white throat patch, warm orange cheek & dagger beak
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF00B4D8), primary, Color(0xFF023E8A)),
            center = Offset(center.x + s * 0.36f, center.y - s * 0.32f),
            radius = s * 0.44f
        ),
        radius = s * 0.32f,
        center = Offset(center.x + s * 0.42f, center.y - s * 0.24f)
    )
    // Pure white throat crescent + iconic orange cheek patch
    drawOval(Color.White, Offset(center.x + s * 0.24f, center.y - s * 0.12f), Size(s * 0.34f, s * 0.20f))
    drawOval(secondary, Offset(center.x + s * 0.28f, center.y - s * 0.20f), Size(s * 0.20f, s * 0.12f))

    // Sleek long pointed kingfisher dagger beak
    val beak = Path().apply {
        moveTo(center.x + s * 0.66f, center.y - s * 0.32f)
        lineTo(center.x + s * 1.22f, center.y - s * 0.20f)
        lineTo(center.x + s * 0.64f, center.y - s * 0.12f)
        close()
    }
    drawPath(beak, Color(0xFF1E293B))
    drawLine(
        Color(0xFF64748B),
        Offset(center.x + s * 0.68f, center.y - s * 0.27f),
        Offset(center.x + s * 1.12f, center.y - s * 0.20f),
        s * 0.025f,
        StrokeCap.Round
    )

    // Bright sparkling eye
    drawCircle(Color.White, s * 0.10f, Offset(center.x + s * 0.50f, center.y - s * 0.29f))
    drawCircle(Color(0xFF0F172A), s * 0.058f, Offset(center.x + s * 0.52f, center.y - s * 0.29f))
    drawCircle(Color.White, s * 0.022f, Offset(center.x + s * 0.50f, center.y - s * 0.31f))
}

internal fun DrawScope.drawLunarMoth(
    center: Offset,
    s: Float,
    phase: Float,
    wingFlutter: Float,
    primary: Color,
    secondary: Color,
    accent: Color
) {
    val glowA = 0.36f + 0.22f * sin(phase * 2f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(primary.copy(alpha = glowA), Color.Transparent),
            center = center,
            radius = s * 1.24f
        ),
        radius = s * 1.24f,
        center = center
    )

    val flap = wingFlutter * 12f
    // Symmetric sculpted left & right seafoam luna moth wings (anchored cleanly at center)
    for (dir in listOf(-1f, 1f)) {
        rotate(degrees = dir * (6f - flap), pivot = center) {
            // Swept arched forewing
            val foreWing = Path().apply {
                moveTo(center.x, center.y - s * 0.26f)
                cubicTo(
                    center.x + dir * s * 0.42f, center.y - s * 0.74f,
                    center.x + dir * s * 1.06f, center.y - s * 0.78f,
                    center.x + dir * s * 1.08f, center.y - s * 0.42f
                )
                cubicTo(
                    center.x + dir * s * 1.04f, center.y - s * 0.06f,
                    center.x + dir * s * 0.46f, center.y + s * 0.04f,
                    center.x, center.y + s * 0.02f
                )
                close()
            }
            drawPath(
                foreWing,
                Brush.linearGradient(
                    colors = listOf(Color(0xFF38B000), primary, accent),
                    start = Offset(center.x, center.y),
                    end = Offset(center.x + dir * s * 1.05f, center.y - s * 0.60f)
                )
            )
            // Soft golden-lavender leading wing border
            val leadingEdge = Path().apply {
                moveTo(center.x + dir * s * 0.06f, center.y - s * 0.28f)
                cubicTo(
                    center.x + dir * s * 0.44f, center.y - s * 0.72f,
                    center.x + dir * s * 0.98f, center.y - s * 0.74f,
                    center.x + dir * s * 1.04f, center.y - s * 0.44f
                )
            }
            drawPath(leadingEdge, Color(0xFFFFE5A3).copy(alpha = 0.75f), style = Stroke(s * 0.045f, cap = StrokeCap.Round))

            // Rounded hindwing smoothly flowing into an elegant swallowtail ribbon
            val hindWing = Path().apply {
                moveTo(center.x, center.y - s * 0.04f)
                cubicTo(
                    center.x + dir * s * 0.66f, center.y - s * 0.02f,
                    center.x + dir * s * 0.84f, center.y + s * 0.36f,
                    center.x + dir * s * 0.56f, center.y + s * 0.52f
                )
                quadraticTo(
                    center.x + dir * s * 0.64f, center.y + s * 0.76f,
                    center.x + dir * s * 0.48f, center.y + s * 0.90f
                )
                quadraticTo(
                    center.x + dir * s * 0.36f, center.y + s * 0.64f,
                    center.x + dir * s * 0.30f, center.y + s * 0.46f
                )
                quadraticTo(
                    center.x + dir * s * 0.14f, center.y + s * 0.38f,
                    center.x, center.y + s * 0.22f
                )
                close()
            }
            drawPath(hindWing, primary.copy(alpha = 0.92f))

            // Luminous moonbeam eyespot
            val spot = Offset(center.x + dir * s * 0.58f, center.y - s * 0.32f)
            drawCircle(secondary, s * 0.135f, spot)
            drawCircle(accent, s * 0.07f, spot)
            drawCircle(Color.White, s * 0.03f, Offset(spot.x - dir * s * 0.02f, spot.y - s * 0.02f))
        }
    }

    // Cozy fluffy cream moth body (abdomen + plump thorax + small cute head)
    drawOval(Color(0xFFFFF8E8), Offset(center.x - s * 0.13f, center.y - s * 0.04f), Size(s * 0.26f, s * 0.46f))
    drawOval(Color(0xFFFFFBF2), Offset(center.x - s * 0.18f, center.y - s * 0.36f), Size(s * 0.36f, s * 0.42f))
    drawCircle(Color(0xFFFFFBF2), s * 0.16f, Offset(center.x, center.y - s * 0.44f))

    // Delicate curved feathery golden antennae
    for (dir in listOf(-1f, 1f)) {
        val ant = Path().apply {
            moveTo(center.x + dir * s * 0.07f, center.y - s * 0.56f)
            quadraticTo(center.x + dir * s * 0.20f, center.y - s * 0.78f, center.x + dir * s * 0.36f, center.y - s * 0.80f)
        }
        drawPath(ant, Color(0xFFFFB703), style = Stroke(s * 0.055f, cap = StrokeCap.Round))
    }

    // Sweet dark eyes with tiny catchlights
    drawCircle(Color(0xFF1F2937), s * 0.055f, Offset(center.x - s * 0.075f, center.y - s * 0.45f))
    drawCircle(Color(0xFF1F2937), s * 0.055f, Offset(center.x + s * 0.075f, center.y - s * 0.45f))
    drawCircle(Color.White, s * 0.02f, Offset(center.x - s * 0.09f, center.y - s * 0.47f))
    drawCircle(Color.White, s * 0.02f, Offset(center.x + s * 0.06f, center.y - s * 0.47f))
}

internal fun DrawScope.drawAxolotl(
    center: Offset,
    s: Float,
    phase: Float,
    primary: Color,
    secondary: Color,
    accent: Color
) {
    val tailSwish = sin(phase * 2.5f) * s * 0.16f

    // Translucent ribbon tail fin + smoothly tapered pink tail core
    val tailFin = Path().apply {
        moveTo(center.x - s * 0.34f, center.y - s * 0.18f)
        quadraticTo(center.x - s * 0.80f, center.y - s * 0.44f + tailSwish, center.x - s * 1.14f, center.y + tailSwish)
        quadraticTo(center.x - s * 0.80f, center.y + s * 0.42f + tailSwish, center.x - s * 0.34f, center.y + s * 0.18f)
        close()
    }
    drawPath(tailFin, accent.copy(alpha = 0.85f))

    val tailCore = Path().apply {
        moveTo(center.x - s * 0.36f, center.y - s * 0.11f)
        quadraticTo(center.x - s * 0.76f, center.y - s * 0.08f + tailSwish * 0.6f, center.x - s * 1.06f, center.y + tailSwish)
        quadraticTo(center.x - s * 0.76f, center.y + s * 0.10f + tailSwish * 0.6f, center.x - s * 0.36f, center.y + s * 0.13f)
        close()
    }
    drawPath(tailCore, primary)

    // Neat stubby little pink axolotl feet
    drawOval(primary, Offset(center.x - s * 0.42f, center.y + s * 0.22f), Size(s * 0.24f, s * 0.22f))
    drawOval(primary, Offset(center.x + s * 0.08f, center.y + s * 0.22f), Size(s * 0.24f, s * 0.22f))

    // Plump rosy torso
    drawOval(
        brush = Brush.verticalGradient(listOf(accent, primary, Color(0xFFFF8FAB))),
        topLeft = Offset(center.x - s * 0.56f, center.y - s * 0.26f),
        size = Size(s * 0.96f, s * 0.58f)
    )

    // Iconic fanned feathery pink gills radiating behind the head (no parallel sticks across the body!)
    val gillSpecs = listOf(
        Triple(Offset(0.24f, -0.18f), Offset(0.06f, -0.46f), Offset(-0.08f, -0.54f)),
        Triple(Offset(0.20f, -0.04f), Offset(-0.04f, -0.18f), Offset(-0.18f, -0.20f)),
        Triple(Offset(0.24f, 0.12f), Offset(0.02f, 0.20f), Offset(-0.10f, 0.28f))
    )
    gillSpecs.forEach { (startFrac, ctrlFrac, endFrac) ->
        val p0 = Offset(center.x + startFrac.x * s, center.y + startFrac.y * s)
        val p1 = Offset(center.x + ctrlFrac.x * s, center.y + ctrlFrac.y * s)
        val p2 = Offset(center.x + endFrac.x * s, center.y + endFrac.y * s)
        val gillPath = Path().apply {
            moveTo(p0.x, p0.y)
            quadraticTo(p1.x, p1.y, p2.x, p2.y)
        }
        drawPath(gillPath, secondary, style = Stroke(s * 0.085f, cap = StrokeCap.Round))
        // Soft feathery frond puffs along each stalk
        drawCircle(Color(0xFFFF85A2), s * 0.065f, Offset((p0.x + p2.x) * 0.5f, (p0.y + p2.y) * 0.5f - s * 0.04f))
        drawCircle(Color(0xFFFF85A2), s * 0.072f, p2)
    }

    // Distinct adorable rounded axolotl head
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accent, primary, Color(0xFFFF8FAB)),
            center = Offset(center.x + s * 0.44f, center.y - s * 0.10f),
            radius = s * 0.42f
        ),
        radius = s * 0.34f,
        center = Offset(center.x + s * 0.48f, center.y - s * 0.02f)
    )

    // Kawaii dark eye, rosy cheek & sweet wide axolotl smile
    drawCircle(Color(0xFF1F2937), s * 0.095f, Offset(center.x + s * 0.58f, center.y - s * 0.08f))
    drawCircle(Color.White, s * 0.036f, Offset(center.x + s * 0.55f, center.y - s * 0.11f))
    drawCircle(secondary.copy(alpha = 0.42f), s * 0.085f, Offset(center.x + s * 0.48f, center.y + s * 0.10f))
    val smile = Path().apply {
        moveTo(center.x + s * 0.56f, center.y + s * 0.12f)
        quadraticTo(center.x + s * 0.68f, center.y + s * 0.20f, center.x + s * 0.78f, center.y + s * 0.08f)
    }
    drawPath(smile, Color(0xFF9D174D), style = Stroke(s * 0.042f, cap = StrokeCap.Round))
}

internal fun DrawScope.drawCrystalNewt(
    center: Offset,
    s: Float,
    phase: Float,
    primary: Color,
    secondary: Color,
    accent: Color
) {
    val tailWave = sin(phase * 2.8f) * s * 0.18f

    // Translucent sparkling tail
    val tail = Path().apply {
        moveTo(center.x - s * 0.34f, center.y - s * 0.14f)
        quadraticTo(center.x - s * 0.80f, center.y - s * 0.40f + tailWave, center.x - s * 1.16f, center.y + tailWave)
        quadraticTo(center.x - s * 0.80f, center.y + s * 0.38f + tailWave, center.x - s * 0.34f, center.y + s * 0.16f)
        close()
    }
    drawPath(tail, Brush.horizontalGradient(listOf(secondary.copy(alpha = 0.70f), primary.copy(alpha = 0.88f))))

    // Continuous scalloped amethyst dorsal crest hugging the exact back & tail contour (zero floating dots!)
    val crestPath = Path().apply {
        moveTo(center.x + s * 0.30f, center.y - s * 0.18f)
        quadraticTo(center.x + s * 0.16f, center.y - s * 0.46f, center.x + s * 0.02f, center.y - s * 0.32f)
        quadraticTo(center.x - s * 0.12f, center.y - s * 0.50f, center.x - s * 0.26f, center.y - s * 0.30f)
        quadraticTo(center.x - s * 0.42f, center.y - s * 0.44f + tailWave * 0.25f, center.x - s * 0.56f, center.y - s * 0.22f + tailWave * 0.45f)
        quadraticTo(center.x - s * 0.74f, center.y - s * 0.30f + tailWave * 0.70f, center.x - s * 0.90f, center.y - s * 0.06f + tailWave * 0.85f)
        lineTo(center.x - s * 0.42f, center.y - s * 0.02f)
        lineTo(center.x + s * 0.26f, center.y - s * 0.08f)
        close()
    }
    drawPath(
        crestPath,
        Brush.verticalGradient(listOf(Color(0xFFE0AAFF), secondary.copy(alpha = 0.90f)))
    )

    // Neat little aquamarine newt feet
    drawOval(primary, Offset(center.x - s * 0.40f, center.y + s * 0.20f), Size(s * 0.24f, s * 0.20f))
    drawOval(primary, Offset(center.x + s * 0.14f, center.y + s * 0.20f), Size(s * 0.24f, s * 0.20f))

    // Sleek crystal aquamarine torso + distinct rounded newt head
    drawOval(
        brush = Brush.linearGradient(listOf(Color.White, accent, primary, Color(0xFF0096C7))),
        topLeft = Offset(center.x - s * 0.54f, center.y - s * 0.24f),
        size = Size(s * 0.98f, s * 0.54f)
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White, accent, primary),
            center = Offset(center.x + s * 0.48f, center.y - s * 0.12f),
            radius = s * 0.40f
        ),
        radius = s * 0.30f,
        center = Offset(center.x + s * 0.54f, center.y - s * 0.04f)
    )

    // Starry crystal speckles, jewel eye & friendly smile
    drawCircle(Color.White.copy(alpha = 0.85f), s * 0.065f, Offset(center.x - s * 0.22f, center.y - s * 0.04f))
    drawCircle(Color(0xFFE0AAFF), s * 0.075f, Offset(center.x + s * 0.08f, center.y + s * 0.05f))
    drawCircle(Color.White, s * 0.11f, Offset(center.x + s * 0.62f, center.y - s * 0.09f))
    drawCircle(secondary, s * 0.06f, Offset(center.x + s * 0.64f, center.y - s * 0.09f))
    drawCircle(Color.White, s * 0.024f, Offset(center.x + s * 0.61f, center.y - s * 0.11f))

    val smile = Path().apply {
        moveTo(center.x + s * 0.64f, center.y + s * 0.10f)
        quadraticTo(center.x + s * 0.74f, center.y + s * 0.15f, center.x + s * 0.80f, center.y + s * 0.06f)
    }
    drawPath(smile, Color(0xFF023E8A), style = Stroke(s * 0.038f, cap = StrokeCap.Round))
}

internal fun DrawScope.drawRainbowSeahorse(
    center: Offset,
    s: Float,
    phase: Float,
    wingFlutter: Float,
    primary: Color,
    secondary: Color,
    accent: Color
) {
    val sway = sin(phase * 2.4f) * s * 0.04f

    // Fluttering translucent golden dorsal fin anchored cleanly into the middle-back
    rotate(degrees = wingFlutter * 16f, pivot = Offset(center.x - s * 0.20f, center.y - s * 0.02f)) {
        val fin = Path().apply {
            moveTo(center.x - s * 0.18f, center.y - s * 0.20f)
            quadraticTo(center.x - s * 0.72f, center.y - s * 0.18f, center.x - s * 0.64f, center.y + s * 0.16f)
            quadraticTo(center.x - s * 0.38f, center.y + s * 0.22f, center.x - s * 0.18f, center.y + s * 0.14f)
            close()
        }
        drawPath(fin, accent.copy(alpha = 0.85f))
    }

    // Royal scalloped head & nape crest fin (replaces two stiff sticks)
    val crownCrest = Path().apply {
        moveTo(center.x + s * 0.14f, center.y - s * 0.80f)
        quadraticTo(center.x - s * 0.02f, center.y - s * 1.02f, center.x - s * 0.14f, center.y - s * 0.78f)
        quadraticTo(center.x - s * 0.34f, center.y - s * 0.82f, center.x - s * 0.24f, center.y - s * 0.56f)
        quadraticTo(center.x - s * 0.38f, center.y - s * 0.44f, center.x - s * 0.22f, center.y - s * 0.28f)
        lineTo(center.x - s * 0.04f, center.y - s * 0.36f)
        close()
    }
    drawPath(crownCrest, Brush.verticalGradient(listOf(accent, secondary)))

    // Genuine tapering inward-curling spiral seahorse tail (no closed padlock loop!)
    val tailSpiral = Path().apply {
        moveTo(center.x - s * 0.08f, center.y + s * 0.28f)
        cubicTo(
            center.x - s * 0.22f, center.y + s * 0.74f,
            center.x + s * 0.26f + sway, center.y + s * 0.96f,
            center.x + s * 0.36f + sway, center.y + s * 0.72f
        )
        cubicTo(
            center.x + s * 0.42f + sway, center.y + s * 0.56f,
            center.x + s * 0.20f + sway, center.y + s * 0.48f,
            center.x + s * 0.14f + sway, center.y + s * 0.62f
        )
    }
    drawPath(
        tailSpiral,
        Brush.verticalGradient(listOf(accent, secondary)),
        style = Stroke(s * 0.15f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    // Tapered inner spiral curl tip
    drawCircle(secondary, s * 0.055f, Offset(center.x + s * 0.14f + sway, center.y + s * 0.62f))

    // Graceful S-curved prismatic torso & arched neck
    val bodyPath = Path().apply {
        moveTo(center.x + s * 0.02f, center.y - s * 0.42f)
        cubicTo(
            center.x + s * 0.44f, center.y - s * 0.24f,
            center.x + s * 0.46f, center.y + s * 0.28f,
            center.x + s * 0.04f, center.y + s * 0.44f
        )
        cubicTo(
            center.x - s * 0.28f, center.y + s * 0.48f,
            center.x - s * 0.36f, center.y + s * 0.02f,
            center.x - s * 0.22f, center.y - s * 0.38f
        )
        close()
    }
    drawPath(bodyPath, Brush.verticalGradient(listOf(primary, accent, secondary)))

    // Pearlescent belly ridges
    for (r in 0..2) {
        val ry = center.y - s * 0.12f + r * s * 0.16f
        drawLine(Color.White.copy(alpha = 0.70f), Offset(center.x + s * 0.12f, ry), Offset(center.x + s * 0.32f, ry), s * 0.048f, StrokeCap.Round)
    }

    // Proud rounded head + cute flared trumpet snout
    drawCircle(primary, s * 0.29f, Offset(center.x + s * 0.06f, center.y - s * 0.56f))
    val snout = Path().apply {
        moveTo(center.x + s * 0.26f, center.y - s * 0.62f)
        quadraticTo(center.x + s * 0.50f, center.y - s * 0.58f, center.x + s * 0.70f, center.y - s * 0.64f)
        lineTo(center.x + s * 0.70f, center.y - s * 0.46f)
        quadraticTo(center.x + s * 0.50f, center.y - s * 0.50f, center.x + s * 0.26f, center.y - s * 0.48f)
        close()
    }
    drawPath(snout, primary)

    // Sparkling eye
    drawCircle(Color.White, s * 0.105f, Offset(center.x + s * 0.14f, center.y - s * 0.59f))
    drawCircle(Color(0xFF1F2937), s * 0.058f, Offset(center.x + s * 0.16f, center.y - s * 0.59f))
    drawCircle(Color.White, s * 0.024f, Offset(center.x + s * 0.14f, center.y - s * 0.61f))
}

internal fun DrawScope.drawStarlightJelly(
    center: Offset,
    s: Float,
    phase: Float,
    primary: Color,
    secondary: Color,
    accent: Color
) {
    val pulse = 0.55f + 0.28f * sin(phase * 2.2f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(secondary.copy(alpha = 0.40f * pulse), primary.copy(alpha = 0.22f * pulse), Color.Transparent),
            center = Offset(center.x, center.y - s * 0.12f),
            radius = s * 1.32f
        ),
        radius = s * 1.32f,
        center = Offset(center.x, center.y - s * 0.12f)
    )

    // 4 flowing luminous starlight ribbon tentacles
    listOf(-0.38f, -0.13f, 0.13f, 0.38f).forEachIndexed { idx, tx ->
        val sway = sin(phase * 2.5f + idx * 1.1f) * s * 0.16f
        val tentacle = Path().apply {
            moveTo(center.x + tx * s, center.y + s * 0.08f)
            quadraticTo(center.x + tx * s + sway, center.y + s * 0.50f, center.x + tx * s - sway * 0.55f, center.y + s * 0.92f)
        }
        val tint = if (idx % 2 == 0) secondary else accent
        drawPath(tentacle, tint.copy(alpha = 0.85f), style = Stroke(s * 0.082f, cap = StrokeCap.Round))
        drawCircle(Color.White, s * 0.052f, Offset(center.x + tx * s - sway * 0.55f, center.y + s * 0.92f))
    }

    // Translucent cosmic jelly bell dome with organic scalloped rim (replaces flat rigid bar)
    val bellPath = Path().apply {
        moveTo(center.x - s * 0.70f, center.y + s * 0.06f)
        cubicTo(
            center.x - s * 0.72f, center.y - s * 0.74f,
            center.x + s * 0.72f, center.y - s * 0.74f,
            center.x + s * 0.70f, center.y + s * 0.06f
        )
        // Soft 4-scallop frilly bottom edge
        quadraticTo(center.x + s * 0.52f, center.y + s * 0.22f, center.x + s * 0.35f, center.y + s * 0.08f)
        quadraticTo(center.x + s * 0.18f, center.y + s * 0.22f, center.x, center.y + s * 0.08f)
        quadraticTo(center.x - s * 0.18f, center.y + s * 0.22f, center.x - s * 0.35f, center.y + s * 0.08f)
        quadraticTo(center.x - s * 0.52f, center.y + s * 0.22f, center.x - s * 0.70f, center.y + s * 0.06f)
        close()
    }
    drawPath(
        bellPath,
        Brush.radialGradient(
            colors = listOf(Color.White, secondary.copy(alpha = 0.82f), primary),
            center = Offset(center.x - s * 0.16f, center.y - s * 0.42f),
            radius = s * 0.92f
        )
    )
    drawPath(bellPath, accent.copy(alpha = 0.55f), style = Stroke(s * 0.045f, join = StrokeJoin.Round))

    // Soft glass highlight crescent on bell
    drawOval(Color.White.copy(alpha = 0.40f), Offset(center.x - s * 0.44f, center.y - s * 0.56f), Size(s * 0.36f, s * 0.16f))

    // Kawaii starry eyes, blush cheeks & tiny smile
    drawCircle(Color(0xFF1E1B4B), s * 0.082f, Offset(center.x - s * 0.22f, center.y - s * 0.20f))
    drawCircle(Color.White, s * 0.034f, Offset(center.x - s * 0.25f, center.y - s * 0.23f))
    drawCircle(Color(0xFF1E1B4B), s * 0.082f, Offset(center.x + s * 0.22f, center.y - s * 0.20f))
    drawCircle(Color.White, s * 0.034f, Offset(center.x + s * 0.19f, center.y - s * 0.23f))
    drawCircle(accent.copy(alpha = 0.42f), s * 0.068f, Offset(center.x - s * 0.34f, center.y - s * 0.10f))
    drawCircle(accent.copy(alpha = 0.42f), s * 0.068f, Offset(center.x + s * 0.34f, center.y - s * 0.10f))
    val smile = Path().apply {
        moveTo(center.x - s * 0.08f, center.y - s * 0.11f)
        quadraticTo(center.x, center.y - s * 0.04f, center.x + s * 0.08f, center.y - s * 0.11f)
    }
    drawPath(smile, Color(0xFF1E1B4B), style = Stroke(s * 0.038f, cap = StrokeCap.Round))
}

internal fun DrawScope.drawEmeraldWaterDragon(
    center: Offset,
    s: Float,
    phase: Float,
    wingFlutter: Float,
    primary: Color,
    secondary: Color,
    accent: Color
) {
    val glowA = 0.38f + 0.22f * sin(phase * 2f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accent.copy(alpha = glowA), primary.copy(alpha = glowA * 0.32f), Color.Transparent),
            center = center,
            radius = s * 1.32f
        ),
        radius = s * 1.32f,
        center = center
    )

    // Sculpted fluttering scalloped teal-and-gold dragon wing anchored cleanly into upper back
    rotate(degrees = -12f + wingFlutter * 18f, pivot = Offset(center.x + s * 0.02f, center.y - s * 0.14f)) {
        val wing = Path().apply {
            moveTo(center.x - s * 0.04f, center.y - s * 0.14f)
            lineTo(center.x - s * 0.72f, center.y - s * 0.88f)
            quadraticTo(center.x - s * 0.36f, center.y - s * 0.70f, center.x - s * 0.14f, center.y - s * 0.78f)
            quadraticTo(center.x + s * 0.04f, center.y - s * 0.62f, center.x + s * 0.18f, center.y - s * 0.66f)
            lineTo(center.x + s * 0.16f, center.y - s * 0.14f)
            close()
        }
        drawPath(wing, Brush.verticalGradient(listOf(accent, primary)))
        drawPath(wing, secondary.copy(alpha = 0.88f), style = Stroke(s * 0.05f, join = StrokeJoin.Round))
    }

    // Sleek tapering emerald dragon tail ending in a pointed aqua leaf-fin (no uniform tube + ball!)
    val tailWave = sin(phase * 2.8f) * s * 0.14f
    val tipX = center.x - s * 1.04f
    val tipY = center.y - s * 0.10f + tailWave
    val tailPath = Path().apply {
        moveTo(center.x - s * 0.36f, center.y - s * 0.02f)
        quadraticTo(center.x - s * 0.78f, center.y + s * 0.16f + tailWave * 0.7f, tipX, tipY)
        quadraticTo(center.x - s * 0.82f, center.y + s * 0.42f + tailWave * 0.7f, center.x - s * 0.34f, center.y + s * 0.28f)
        close()
    }
    drawPath(tailPath, Brush.verticalGradient(listOf(Color(0xFF34D399), primary, Color(0xFF065F46))))

    // Pointed aqua leaf fin at tail tip
    val tailFin = Path().apply {
        moveTo(tipX + s * 0.04f, tipY)
        quadraticTo(tipX - s * 0.14f, tipY - s * 0.22f, tipX - s * 0.24f, tipY - s * 0.12f)
        quadraticTo(tipX - s * 0.18f, tipY + s * 0.14f, tipX + s * 0.04f, tipY + s * 0.06f)
        close()
    }
    drawPath(tailFin, accent)

    // Subtle tucked little emerald dragon paws
    drawOval(Color(0xFF065F46), Offset(center.x - s * 0.36f, center.y + s * 0.26f), Size(s * 0.22f, s * 0.18f))
    drawOval(Color(0xFF065F46), Offset(center.x + s * 0.16f, center.y + s * 0.26f), Size(s * 0.22f, s * 0.18f))

    // Sinuous emerald body + golden belly plates
    drawOval(
        brush = Brush.verticalGradient(listOf(Color(0xFF34D399), primary, Color(0xFF065F46))),
        topLeft = Offset(center.x - s * 0.54f, center.y - s * 0.26f),
        size = Size(s * 1.12f, s * 0.64f)
    )
    drawOval(secondary, Offset(center.x - s * 0.28f, center.y + s * 0.08f), Size(s * 0.70f, s * 0.26f))

    // Gracefully swept curved golden dragon horns (replaces stiff straight sticks)
    val farHorn = Path().apply {
        moveTo(center.x + s * 0.56f, center.y - s * 0.40f)
        quadraticTo(center.x + s * 0.50f, center.y - s * 0.64f, center.x + s * 0.36f, center.y - s * 0.74f)
    }
    val nearHorn = Path().apply {
        moveTo(center.x + s * 0.42f, center.y - s * 0.38f)
        quadraticTo(center.x + s * 0.30f, center.y - s * 0.62f, center.x + s * 0.14f, center.y - s * 0.70f)
    }
    drawPath(farHorn, secondary, style = Stroke(s * 0.075f, cap = StrokeCap.Round))
    drawPath(nearHorn, secondary, style = Stroke(s * 0.08f, cap = StrokeCap.Round))

    // Cohesive sculpted dragon head & rounded snout (seamless contour, no sharp oval patch or stray blue dot!)
    val headPath = Path().apply {
        moveTo(center.x + s * 0.24f, center.y - s * 0.20f)
        cubicTo(
            center.x + s * 0.28f, center.y - s * 0.54f,
            center.x + s * 0.74f, center.y - s * 0.50f,
            center.x + s * 0.82f, center.y - s * 0.24f
        )
        cubicTo(
            center.x + s * 1.06f, center.y - s * 0.22f,
            center.x + s * 1.08f, center.y + s * 0.04f,
            center.x + s * 0.84f, center.y + s * 0.08f
        )
        cubicTo(
            center.x + s * 0.66f, center.y + s * 0.18f,
            center.x + s * 0.26f, center.y + s * 0.12f,
            center.x + s * 0.24f, center.y - s * 0.20f
        )
        close()
    }
    drawPath(
        headPath,
        Brush.verticalGradient(listOf(Color(0xFF34D399), primary, Color(0xFF047857)))
    )

    // Bright golden eye, cute nostril & gentle dragon smile
    drawCircle(secondary, s * 0.105f, Offset(center.x + s * 0.60f, center.y - s * 0.22f))
    drawCircle(Color(0xFF0F172A), s * 0.054f, Offset(center.x + s * 0.62f, center.y - s * 0.22f))
    drawCircle(Color.White, s * 0.024f, Offset(center.x + s * 0.59f, center.y - s * 0.24f))
    drawCircle(Color(0xFF064E3B), s * 0.03f, Offset(center.x + s * 0.92f, center.y - s * 0.12f))
    val smile = Path().apply {
        moveTo(center.x + s * 0.72f, center.y - s * 0.02f)
        quadraticTo(center.x + s * 0.84f, center.y + s * 0.04f, center.x + s * 0.94f, center.y - s * 0.02f)
    }
    drawPath(smile, Color(0xFF064E3B), style = Stroke(s * 0.036f, cap = StrokeCap.Round))
}

internal fun DrawScope.drawCelestialLotusPhoenix(
    center: Offset,
    s: Float,
    phase: Float,
    wingFlutter: Float,
    primary: Color,
    secondary: Color,
    accent: Color
) {
    val pulse = 0.60f + 0.28f * sin(phase * 2.4f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(primary.copy(alpha = 0.52f * pulse), secondary.copy(alpha = 0.28f * pulse), accent.copy(alpha = 0.16f * pulse), Color.Transparent),
            center = center,
            radius = s * 1.50f
        ),
        radius = s * 1.50f,
        center = center
    )

    // Triple flowing nebula tail plumes with graceful teardrop feather tips
    listOf(-0.22f, 0.04f, 0.28f).forEachIndexed { idx, dy ->
        val sway = sin(phase * 2.6f + idx * 0.9f) * s * 0.14f
        val endX = center.x - s * 1.18f
        val endY = center.y + (dy * 1.40f) * s + sway
        val plume = Path().apply {
            moveTo(center.x - s * 0.28f, center.y + s * 0.08f)
            quadraticTo(center.x - s * 0.74f, center.y + dy * s + sway, endX, endY)
        }
        val tint = when (idx) {
            0 -> primary
            1 -> secondary
            else -> accent
        }
        drawPath(plume, tint.copy(alpha = 0.90f), style = Stroke(s * 0.095f, cap = StrokeCap.Round))
        // Luminous feather-tip teardrop
        drawOval(tint, Offset(endX - s * 0.10f, endY - s * 0.07f), Size(s * 0.20f, s * 0.14f))
        drawCircle(Color.White, s * 0.045f, Offset(endX, endY))
    }

    // Far sweeping lotus-flame wing anchored cleanly into upper back
    val flap = wingFlutter * 18f
    rotate(degrees = -14f + flap, pivot = Offset(center.x + s * 0.04f, center.y - s * 0.12f)) {
        val farWing = Path().apply {
            moveTo(center.x - s * 0.04f, center.y - s * 0.08f)
            quadraticTo(center.x - s * 0.60f, center.y - s * 0.94f, center.x + s * 0.22f, center.y - s * 0.88f)
            quadraticTo(center.x + s * 0.36f, center.y - s * 0.44f, center.x + s * 0.14f, center.y - s * 0.06f)
            close()
        }
        drawPath(farWing, Brush.linearGradient(listOf(accent, secondary, primary)))
        drawPath(farWing, Color.White.copy(alpha = 0.65f), style = Stroke(s * 0.04f))
    }

    // Radiant golden-lotus bird body
    drawOval(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFF8DC), primary, secondary)),
        topLeft = Offset(center.x - s * 0.38f, center.y - s * 0.24f),
        size = Size(s * 0.92f, s * 0.62f)
    )

    // Near sculpted feathered phoenix wing layered cleanly over the body (anchored at shoulder)
    rotate(degrees = 10f - flap * 0.75f, pivot = Offset(center.x + s * 0.10f, center.y - s * 0.02f)) {
        val nearWing = Path().apply {
            moveTo(center.x + s * 0.16f, center.y - s * 0.06f)
            cubicTo(
                center.x - s * 0.06f, center.y - s * 0.18f,
                center.x - s * 0.44f, center.y - s * 0.10f,
                center.x - s * 0.58f, center.y + s * 0.14f
            )
            cubicTo(
                center.x - s * 0.36f, center.y + s * 0.26f,
                center.x - s * 0.04f, center.y + s * 0.24f,
                center.x + s * 0.16f, center.y + s * 0.08f
            )
            close()
        }
        drawPath(nearWing, Brush.horizontalGradient(listOf(secondary, primary, Color(0xFFFFF3B0))))
        drawPath(nearWing, Color.White.copy(alpha = 0.65f), style = Stroke(s * 0.032f))
    }

    // Gracefully backward-sweeping lotus crest plumes (never collide with halo!)
    val crestUpper = Path().apply {
        moveTo(center.x + s * 0.38f, center.y - s * 0.46f)
        quadraticTo(center.x + s * 0.20f, center.y - s * 0.62f, center.x + s * 0.02f, center.y - s * 0.58f)
    }
    val crestLower = Path().apply {
        moveTo(center.x + s * 0.32f, center.y - s * 0.38f)
        quadraticTo(center.x + s * 0.16f, center.y - s * 0.46f, center.x + s * 0.04f, center.y - s * 0.40f)
    }
    drawPath(crestUpper, secondary, style = Stroke(s * 0.075f, cap = StrokeCap.Round))
    drawPath(crestLower, accent, style = Stroke(s * 0.065f, cap = StrokeCap.Round))

    // Noble phoenix head
    drawCircle(primary, s * 0.29f, Offset(center.x + s * 0.48f, center.y - s * 0.24f))

    // Crisp unobstructed golden celestial halo floating cleanly above the crown
    drawOval(
        color = Color(0xFFFFE66D),
        topLeft = Offset(center.x + s * 0.24f, center.y - s * 0.80f),
        size = Size(s * 0.48f, s * 0.15f),
        style = Stroke(s * 0.058f)
    )

    // Sleek golden beak & starry eye
    val beak = Path().apply {
        moveTo(center.x + s * 0.72f, center.y - s * 0.30f)
        lineTo(center.x + s * 1.04f, center.y - s * 0.20f)
        lineTo(center.x + s * 0.72f, center.y - s * 0.12f)
        close()
    }
    drawPath(beak, Color(0xFFFFE66D))
    drawCircle(Color(0xFF1E1B4B), s * 0.09f, Offset(center.x + s * 0.56f, center.y - s * 0.28f))
    drawCircle(Color.White, s * 0.038f, Offset(center.x + s * 0.53f, center.y - s * 0.31f))

    // Orbiting stardust motes
    for (m in 0..2) {
        val angle = phase * 1.8f + m * (2f * PI.toFloat() / 3f)
        val mx = center.x + cos(angle) * s * 1.02f
        val my = center.y + sin(angle) * s * 0.60f
        drawCircle(if (m % 2 == 0) accent else Color(0xFFFFE66D), s * 0.065f, Offset(mx, my))
        drawCircle(Color.White, s * 0.032f, Offset(mx, my))
    }
}
