package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.gamification.PetTreatInfo
import com.example.domain.gamification.PetTreatVisual
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Small crisp Compose icon showing a pet's unique favourite food treat.
 */
@Composable
fun PetTreatIcon(
    treat: PetTreatInfo,
    size: Dp = 32.dp,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = treat.treatName }
    ) {
        drawPetTreat(
            treat = treat,
            center = Offset(this.size.width * 0.5f, this.size.height * 0.5f),
            radiusPx = this.size.minDimension * 0.44f
        )
    }
}

/**
 * Renders 16 completely distinct, colourful pond-themed food illustrations — one unique
 * treat per pet species — usable both on the Feed button and flying into the pet's mouth!
 */
internal fun DrawScope.drawPetTreat(
    treat: PetTreatInfo,
    center: Offset,
    radiusPx: Float
) {
    val r = radiusPx
    val primary = Color(treat.primaryHex)
    val accent = Color(treat.accentHex)

    when (treat.visual) {
        PetTreatVisual.HONEY_DEWDROP -> {
            // Glowing golden honey droplet with tiny sparkle
            val drop = Path().apply {
                moveTo(center.x, center.y - r * 1.05f)
                cubicTo(
                    center.x + r * 0.92f, center.y - r * 0.05f,
                    center.x + r * 0.88f, center.y + r * 0.98f,
                    center.x, center.y + r * 0.98f
                )
                cubicTo(
                    center.x - r * 0.88f, center.y + r * 0.98f,
                    center.x - r * 0.92f, center.y - r * 0.05f,
                    center.x, center.y - r * 1.05f
                )
                close()
            }
            drawPath(
                drop,
                brush = Brush.verticalGradient(
                    colors = listOf(accent, primary, Color(0xFFD97706)),
                    startY = center.y - r,
                    endY = center.y + r
                )
            )
            drawPath(drop, color = Color(0xFF92400E).copy(alpha = 0.4f), style = Stroke(r * 0.10f))
            drawOval(
                color = Color.White.copy(alpha = 0.85f),
                topLeft = Offset(center.x - r * 0.36f, center.y - r * 0.05f),
                size = Size(r * 0.28f, r * 0.48f)
            )
        }

        PetTreatVisual.CLOVER_LEAF -> {
            // Crisp 3-leaf lucky pond clover with stem
            drawLine(
                color = Color(0xFF15803D),
                start = Offset(center.x, center.y + r * 0.1f),
                end = Offset(center.x - r * 0.12f, center.y + r * 0.98f),
                strokeWidth = r * 0.18f,
                cap = StrokeCap.Round
            )
            val leafCenters = listOf(
                Offset(center.x, center.y - r * 0.44f),
                Offset(center.x - r * 0.46f, center.y + r * 0.14f),
                Offset(center.x + r * 0.46f, center.y + r * 0.14f)
            )
            leafCenters.forEach { lc ->
                drawCircle(primary, r * 0.46f, lc)
                drawCircle(accent.copy(alpha = 0.45f), r * 0.24f, Offset(lc.x - r * 0.08f, lc.y - r * 0.08f))
            }
            drawCircle(Color(0xFF15803D), r * 0.15f, Offset(center.x, center.y + r * 0.04f))
        }

        PetTreatVisual.BERRY_CLUSTER -> {
            // Plump ruby/pink berry trio topped with emerald crown leaves
            val berries = listOf(
                Offset(center.x - r * 0.36f, center.y + r * 0.18f),
                Offset(center.x + r * 0.36f, center.y + r * 0.18f),
                Offset(center.x, center.y + r * 0.46f),
                Offset(center.x, center.y - r * 0.08f)
            )
            // Crown leaves at top
            drawOval(
                color = Color(0xFF16A34A),
                topLeft = Offset(center.x - r * 0.72f, center.y - r * 0.85f),
                size = Size(r * 0.72f, r * 0.42f)
            )
            drawOval(
                color = Color(0xFF22C55E),
                topLeft = Offset(center.x, center.y - r * 0.85f),
                size = Size(r * 0.72f, r * 0.42f)
            )
            berries.forEach { b ->
                drawCircle(primary, r * 0.42f, b)
                drawCircle(Color(0xFF9D174D).copy(alpha = 0.45f), r * 0.42f, b, style = Stroke(r * 0.08f))
                drawCircle(Color.White.copy(alpha = 0.78f), r * 0.13f, Offset(b.x - r * 0.14f, b.y - r * 0.14f))
            }
        }

        PetTreatVisual.AMBER_ACORN -> {
            // Glossy golden sap acorn with brown crosshatched cap
            val nut = Path().apply {
                moveTo(center.x - r * 0.65f, center.y - r * 0.18f)
                cubicTo(
                    center.x - r * 0.72f, center.y + r * 0.65f,
                    center.x - r * 0.18f, center.y + r * 0.96f,
                    center.x, center.y + r * 1.02f
                )
                cubicTo(
                    center.x + r * 0.18f, center.y + r * 0.96f,
                    center.x + r * 0.72f, center.y + r * 0.65f,
                    center.x + r * 0.65f, center.y - r * 0.18f
                )
                close()
            }
            drawPath(nut, brush = Brush.verticalGradient(listOf(accent, primary)))
            // Stem & cap
            drawLine(
                color = Color(0xFF78350F),
                start = Offset(center.x, center.y - r * 0.62f),
                end = Offset(center.x + r * 0.14f, center.y - r * 1.02f),
                strokeWidth = r * 0.18f,
                cap = StrokeCap.Round
            )
            drawOval(
                color = Color(0xFF92400E),
                topLeft = Offset(center.x - r * 0.78f, center.y - r * 0.66f),
                size = Size(r * 1.56f, r * 0.62f)
            )
            drawOval(
                color = Color.White.copy(alpha = 0.65f),
                topLeft = Offset(center.x - r * 0.36f, center.y + r * 0.08f),
                size = Size(r * 0.22f, r * 0.42f)
            )
        }

        PetTreatVisual.CRISP_LETTUCE -> {
            // Layered curly emerald watercress / lettuce rosette
            for (i in 0 until 6) {
                val ang = i * (2.0 * PI / 6.0)
                val lx = center.x + (cos(ang) * r * 0.40f).toFloat()
                val ly = center.y + (sin(ang) * r * 0.36f).toFloat()
                drawCircle(if (i % 2 == 0) primary else Color(0xFF22C55E), r * 0.48f, Offset(lx, ly))
            }
            drawCircle(accent, r * 0.44f, center)
            // Crisp centre leaf rib
            drawLine(
                color = Color.White.copy(alpha = 0.85f),
                start = Offset(center.x, center.y + r * 0.42f),
                end = Offset(center.x, center.y - r * 0.36f),
                strokeWidth = r * 0.13f,
                cap = StrokeCap.Round
            )
        }

        PetTreatVisual.GOLDEN_PELLETS -> {
            // Trio of crunchy golden pond fish pellets with sparkle glint
            val pellets = listOf(
                Triple(Offset(center.x - r * 0.40f, center.y + r * 0.28f), r * 0.42f, primary),
                Triple(Offset(center.x + r * 0.42f, center.y + r * 0.22f), r * 0.38f, Color(0xFFF59E0B)),
                Triple(Offset(center.x, center.y - r * 0.32f), r * 0.44f, primary)
            )
            pellets.forEach { (p, pr, col) ->
                drawCircle(col, pr, p)
                drawCircle(Color(0xFFB45309).copy(alpha = 0.45f), pr, p, style = Stroke(r * 0.08f))
                drawCircle(accent, pr * 0.36f, Offset(p.x - pr * 0.28f, p.y - pr * 0.28f))
            }
        }

        PetTreatVisual.SWEET_PEA_POD -> {
            // Curved emerald pea pod opened to show 3 bright green peas
            rotate(-22f, pivot = center) {
                drawOval(
                    color = Color(0xFF15803D),
                    topLeft = Offset(center.x - r * 0.96f, center.y - r * 0.42f),
                    size = Size(r * 1.92f, r * 0.88f)
                )
                drawOval(
                    color = Color(0xFF22C55E),
                    topLeft = Offset(center.x - r * 0.86f, center.y - r * 0.24f),
                    size = Size(r * 1.72f, r * 0.60f)
                )
                val peaXs = listOf(-0.46f, 0f, 0.46f)
                peaXs.forEach { dx ->
                    val pc = Offset(center.x + r * dx, center.y - r * 0.04f)
                    drawCircle(Color(0xFF86EFAC), r * 0.27f, pc)
                    drawCircle(Color(0xFF16A34A), r * 0.27f, pc, style = Stroke(r * 0.06f))
                    drawCircle(Color.White.copy(alpha = 0.8f), r * 0.08f, Offset(pc.x - r * 0.08f, pc.y - r * 0.08f))
                }
            }
        }

        PetTreatVisual.PEARL_CLAM -> {
            // Rosy scalloped clam shell opened slightly with gleaming white pearl inside
            drawOval(
                color = Color(0xFFDB2777),
                topLeft = Offset(center.x - r * 0.88f, center.y - r * 0.72f),
                size = Size(r * 1.76f, r * 1.05f)
            )
            // Scallop ridges on top shell
            for (dx in listOf(-0.42f, 0f, 0.42f)) {
                drawLine(
                    color = accent.copy(alpha = 0.55f),
                    start = Offset(center.x, center.y - r * 0.65f),
                    end = Offset(center.x + r * dx, center.y + r * 0.05f),
                    strokeWidth = r * 0.09f,
                    cap = StrokeCap.Round
                )
            }
            // Lower shell lip
            drawOval(
                color = primary,
                topLeft = Offset(center.x - r * 0.86f, center.y + r * 0.06f),
                size = Size(r * 1.72f, r * 0.66f)
            )
            // Gleaming white pearl in the center!
            val pearlCenter = Offset(center.x, center.y + r * 0.14f)
            drawCircle(Color(0xFFFDF2F8), r * 0.34f, pearlCenter)
            drawCircle(Color(0xFFE2E8F0), r * 0.34f, pearlCenter, style = Stroke(r * 0.06f))
            drawCircle(Color.White, r * 0.12f, Offset(pearlCenter.x - r * 0.11f, pearlCenter.y - r * 0.11f))
        }

        PetTreatVisual.SILVER_MINNOW -> {
            // Sleek silver-blue minnow fish snack with forked tail & eye
            val tail = Path().apply {
                moveTo(center.x - r * 0.42f, center.y)
                lineTo(center.x - r * 0.98f, center.y - r * 0.48f)
                lineTo(center.x - r * 0.76f, center.y)
                lineTo(center.x - r * 0.98f, center.y + r * 0.48f)
                close()
            }
            drawPath(tail, color = Color(0xFF0284C7))
            drawOval(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF0EA5E9), accent, Color.White),
                    startY = center.y - r * 0.46f,
                    endY = center.y + r * 0.46f
                ),
                topLeft = Offset(center.x - r * 0.58f, center.y - r * 0.44f),
                size = Size(r * 1.46f, r * 0.88f)
            )
            drawOval(
                color = Color(0xFF0369A1).copy(alpha = 0.45f),
                topLeft = Offset(center.x - r * 0.58f, center.y - r * 0.44f),
                size = Size(r * 1.46f, r * 0.88f),
                style = Stroke(r * 0.08f)
            )
            drawCircle(Color(0xFF0F172A), r * 0.12f, Offset(center.x + r * 0.50f, center.y - r * 0.08f))
            drawCircle(Color.White, r * 0.045f, Offset(center.x + r * 0.53f, center.y - r * 0.11f))
        }

        PetTreatVisual.MOON_BLOSSOM -> {
            // Luminous violet 5-petal moonflower with golden glowing center
            for (i in 0 until 5) {
                val ang = (i * 72.0 - 90.0) * PI / 180.0
                val px = center.x + (cos(ang) * r * 0.48f).toFloat()
                val py = center.y + (sin(ang) * r * 0.48f).toFloat()
                drawCircle(primary, r * 0.40f, Offset(px, py))
                drawCircle(accent.copy(alpha = 0.65f), r * 0.22f, Offset(px, py))
            }
            drawCircle(Color(0xFFFFE66D), r * 0.30f, center)
            drawCircle(Color.White.copy(alpha = 0.85f), r * 0.12f, Offset(center.x - r * 0.08f, center.y - r * 0.08f))
        }

        PetTreatVisual.PINK_SHRIMP -> {
            // Cute curved rosy pond shrimp with stripe bands & tail fan
            // Curved body arc made of overlapping plump segments
            val segs = listOf(
                Triple(Offset(center.x + r * 0.24f, center.y - r * 0.42f), r * 0.38f, primary),
                Triple(Offset(center.x - r * 0.22f, center.y - r * 0.24f), r * 0.36f, Color(0xFFFF758F)),
                Triple(Offset(center.x - r * 0.44f, center.y + r * 0.18f), r * 0.30f, primary),
                Triple(Offset(center.x - r * 0.14f, center.y + r * 0.54f), r * 0.24f, Color(0xFFFF758F))
            )
            // Tail fan
            drawOval(
                color = Color(0xFFE11D48),
                topLeft = Offset(center.x + r * 0.02f, center.y + r * 0.38f),
                size = Size(r * 0.52f, r * 0.36f)
            )
            segs.forEach { (pt, sr, col) ->
                drawCircle(col, sr, pt)
                drawCircle(accent.copy(alpha = 0.55f), sr * 0.35f, Offset(pt.x - sr * 0.2f, pt.y - sr * 0.2f))
            }
            // Tiny black eye + feeler
            drawCircle(Color(0xFF1E293B), r * 0.09f, Offset(center.x + r * 0.42f, center.y - r * 0.48f))
            drawLine(
                color = primary,
                start = Offset(center.x + r * 0.56f, center.y - r * 0.32f),
                end = Offset(center.x + r * 0.90f, center.y - r * 0.06f),
                strokeWidth = r * 0.08f,
                cap = StrokeCap.Round
            )
        }

        PetTreatVisual.CRYSTAL_KELP -> {
            // Faceted glowing cyan crystal shard wrapped with green kelp ribbon
            val crystal = Path().apply {
                moveTo(center.x, center.y - r * 1.02f)
                lineTo(center.x + r * 0.62f, center.y - r * 0.18f)
                lineTo(center.x + r * 0.42f, center.y + r * 0.92f)
                lineTo(center.x - r * 0.42f, center.y + r * 0.92f)
                lineTo(center.x - r * 0.62f, center.y - r * 0.18f)
                close()
            }
            drawPath(crystal, brush = Brush.verticalGradient(listOf(accent, primary, Color(0xFF0E7490))))
            drawPath(crystal, color = Color.White.copy(alpha = 0.75f), style = Stroke(r * 0.08f))
            // Bright facet line
            drawLine(
                color = Color.White.copy(alpha = 0.7f),
                start = Offset(center.x, center.y - r * 0.94f),
                end = Offset(center.x - r * 0.12f, center.y + r * 0.84f),
                strokeWidth = r * 0.08f
            )
            // Emerald kelp wrap around waist
            drawOval(
                color = Color(0xFF10B981),
                topLeft = Offset(center.x - r * 0.66f, center.y + r * 0.12f),
                size = Size(r * 1.32f, r * 0.34f)
            )
        }

        PetTreatVisual.STAR_CANDY -> {
            // Rainbow pastel starlight candy (konpeito-style spiky star)
            val points = 8
            val star = Path().apply {
                for (i in 0 until points * 2) {
                    val ang = i * (PI / points) - PI / 2.0
                    val dist = if (i % 2 == 0) r * 0.96f else r * 0.48f
                    val px = center.x + (cos(ang) * dist).toFloat()
                    val py = center.y + (sin(ang) * dist).toFloat()
                    if (i == 0) moveTo(px, py) else lineTo(px, py)
                }
                close()
            }
            drawPath(
                star,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFF6B9D), Color(0xFFFFE66D), Color(0xFF72EFDD), Color(0xFFC084FC)),
                    start = Offset(center.x - r, center.y - r),
                    end = Offset(center.x + r, center.y + r)
                )
            )
            drawPath(star, color = Color.White.copy(alpha = 0.8f), style = Stroke(r * 0.08f))
            drawCircle(Color.White.copy(alpha = 0.85f), r * 0.20f, Offset(center.x - r * 0.12f, center.y - r * 0.12f))
        }

        PetTreatVisual.NEBULA_ORBS -> {
            // Glowing cosmic violet & turquoise plankton cluster with ring halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(primary.copy(alpha = 0.45f), Color.Transparent),
                    center = center,
                    radius = r * 1.05f
                ),
                radius = r * 1.05f,
                center = center
            )
            drawOval(
                color = accent.copy(alpha = 0.72f),
                topLeft = Offset(center.x - r * 0.88f, center.y - r * 0.30f),
                size = Size(r * 1.76f, r * 0.60f),
                style = Stroke(r * 0.10f)
            )
            drawCircle(primary, r * 0.44f, Offset(center.x - r * 0.14f, center.y + r * 0.04f))
            drawCircle(accent, r * 0.32f, Offset(center.x + r * 0.34f, center.y - r * 0.22f))
            drawCircle(Color(0xFFFDE047), r * 0.18f, Offset(center.x - r * 0.36f, center.y - r * 0.38f))
            drawCircle(Color.White, r * 0.12f, Offset(center.x - r * 0.22f, center.y - r * 0.06f))
        }

        PetTreatVisual.LOTUS_FRUIT -> {
            // Exotic emerald-and-gold dragon lotus fruit with spiky golden crown
            // Crown petals
            for (dx in listOf(-0.42f, 0f, 0.42f)) {
                val leaf = Path().apply {
                    moveTo(center.x + r * dx, center.y - r * 1.02f)
                    lineTo(center.x + r * (dx + 0.26f), center.y - r * 0.35f)
                    lineTo(center.x + r * (dx - 0.26f), center.y - r * 0.35f)
                    close()
                }
                drawPath(leaf, color = Color(0xFF059669))
            }
            // Fruit body
            drawOval(
                brush = Brush.verticalGradient(listOf(primary, Color(0xFF047857))),
                topLeft = Offset(center.x - r * 0.74f, center.y - r * 0.50f),
                size = Size(r * 1.48f, r * 1.44f)
            )
            // Golden dragon-scale diamonds
            drawCircle(accent, r * 0.14f, Offset(center.x - r * 0.26f, center.y + r * 0.08f))
            drawCircle(accent, r * 0.14f, Offset(center.x + r * 0.26f, center.y + r * 0.08f))
            drawCircle(accent, r * 0.14f, Offset(center.x, center.y + r * 0.42f))
        }

        PetTreatVisual.SUN_PEACH -> {
            // Radiant flame-gold sunbeam peach with bright emerald leaf & solar glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFE066).copy(alpha = 0.65f), Color.Transparent),
                    center = center,
                    radius = r * 1.08f
                ),
                radius = r * 1.08f,
                center = center
            )
            // Heart-shaped golden peach body
            drawCircle(
                brush = Brush.verticalGradient(listOf(accent, primary, Color(0xFFEA580C))),
                radius = r * 0.74f,
                center = Offset(center.x, center.y + r * 0.14f)
            )
            // Leaf on top
            drawOval(
                color = Color(0xFF22C55E),
                topLeft = Offset(center.x + r * 0.04f, center.y - r * 0.94f),
                size = Size(r * 0.68f, r * 0.38f)
            )
            // Warm glossy highlight
            drawOval(
                color = Color.White.copy(alpha = 0.80f),
                topLeft = Offset(center.x - r * 0.42f, center.y - r * 0.26f),
                size = Size(r * 0.26f, r * 0.44f)
            )
        }
    }
}
