package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.frog.EquippedAccessories
import com.example.domain.frog.FrogAppearance
import com.example.domain.gamification.FrogSkin
import com.example.domain.gamification.PondBiome
import com.example.domain.gamification.PondCollectibleItem
import com.example.domain.gamification.PondCritter
import com.example.domain.gamification.StampRarity
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Stacked gleaming gold star coins with metallic radial bevels, embossed 5-point star,
 * specular sheen, and crisp 4-point sparkles.
 */
@Composable
fun GoldStarTreasureEmblem(
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Gold Star Coins" }
    ) {
        val w = this.size.width
        val h = this.size.height

        // Back-left coin peek
        val backC = Offset(w * 0.34f, h * 0.56f)
        val backR = w * 0.27f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFE57F), Color(0xFFE09F1F), Color(0xFFA65E00)),
                center = Offset(backC.x - backR * 0.25f, backC.y - backR * 0.25f),
                radius = backR * 1.4f
            ),
            radius = backR,
            center = backC
        )
        drawCircle(Color(0xFF9C5700), backR, backC, style = Stroke(w * 0.028f))

        // Back-right coin peek
        val rightC = Offset(w * 0.68f, h * 0.58f)
        val rightR = w * 0.25f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFEC99), Color(0xFFD98A00), Color(0xFF8F4B00)),
                center = Offset(rightC.x - rightR * 0.2f, rightC.y - rightR * 0.2f),
                radius = rightR * 1.4f
            ),
            radius = rightR,
            center = rightC
        )
        drawCircle(Color(0xFF8C4900), rightR, rightC, style = Stroke(w * 0.026f))

        // Hero front gold medallion coin
        val cx = w * 0.50f
        val cy = h * 0.50f
        val r = w * 0.38f

        // Drop shadow
        drawCircle(Color(0x33472400), r, Offset(cx, cy + h * 0.05f))

        // Outer metallic gold bevel
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFFF6BF), Color(0xFFFFC107), Color(0xFFB45309)),
                start = Offset(cx - r, cy - r),
                end = Offset(cx + r, cy + r)
            ),
            radius = r,
            center = Offset(cx, cy)
        )
        // Recessed coin inner face
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFEE99), Color(0xFFF5A623), Color(0xFFCA7A04)),
                center = Offset(cx - r * 0.22f, cy - r * 0.24f),
                radius = r * 1.15f
            ),
            radius = r * 0.80f,
            center = Offset(cx, cy)
        )
        drawCircle(Color(0xFFFFF8D6).copy(alpha = 0.72f), r * 0.80f, Offset(cx, cy), style = Stroke(w * 0.022f))
        drawCircle(Color(0xFF9A5200), r, Offset(cx, cy), style = Stroke(w * 0.032f))

        // Embossed 5-point star in center
        val starPath = buildFivePointStar(Offset(cx, cy), r * 0.54f, r * 0.24f)
        drawPath(starPath, Color(0xFF9C5400).copy(alpha = 0.45f))
        val liftedStar = buildFivePointStar(Offset(cx, cy - h * 0.015f), r * 0.52f, r * 0.23f)
        drawPath(
            path = liftedStar,
            brush = Brush.linearGradient(
                colors = listOf(Color.White, Color(0xFFFFF1A8), Color(0xFFF59E0B)),
                start = Offset(cx - r * 0.4f, cy - r * 0.4f),
                end = Offset(cx + r * 0.4f, cy + r * 0.4f)
            )
        )

        // Crisp specular twinkle sparks
        drawMiniSparkle(Offset(w * 0.82f, h * 0.20f), w * 0.11f, Color(0xFFFFF9DB))
        drawMiniSparkle(Offset(w * 0.18f, h * 0.24f), w * 0.075f, Color(0xFFFFE57F))
    }
}

/**
 * Ornate sapphire-and-gold filigree Pond Key with lotus bow, engraved bit teeth, and gem inlay.
 */
@Composable
fun OrnatePondKeyEmblem(
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Ornate Pond Key" }
    ) {
        val w = this.size.width
        val h = this.size.height
        val cx = w * 0.50f
        val cy = h * 0.50f

        // Soft sapphire aura behind key
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x5538BDF8), Color.Transparent),
                center = Offset(cx, cy),
                radius = w * 0.48f
            ),
            radius = w * 0.48f,
            center = Offset(cx, cy)
        )

        rotate(degrees = -38f, pivot = Offset(cx, cy)) {
            val shaftY = cy
            val bowX = w * 0.30f
            val tipX = w * 0.84f

            // Key shaft with metallic gold gradient
            val shaftBrush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFFF5B8), Color(0xFFEAB308), Color(0xFF92400E)),
                startY = shaftY - h * 0.07f,
                endY = shaftY + h * 0.07f
            )
            drawRoundRect(
                brush = shaftBrush,
                topLeft = Offset(bowX + w * 0.12f, shaftY - h * 0.055f),
                size = Size(tipX - bowX - w * 0.12f, h * 0.11f),
                cornerRadius = CornerRadius(h * 0.05f)
            )
            // Collar rings along shaft
            drawRoundRect(
                color = Color(0xFFFFE066),
                topLeft = Offset(w * 0.48f, shaftY - h * 0.08f),
                size = Size(w * 0.055f, h * 0.16f),
                cornerRadius = CornerRadius(w * 0.025f)
            )
            // Ornate bit teeth
            drawRoundRect(
                brush = shaftBrush,
                topLeft = Offset(w * 0.68f, shaftY + h * 0.03f),
                size = Size(w * 0.065f, h * 0.18f),
                cornerRadius = CornerRadius(w * 0.02f)
            )
            drawRoundRect(
                brush = shaftBrush,
                topLeft = Offset(w * 0.77f, shaftY + h * 0.03f),
                size = Size(w * 0.06f, h * 0.13f),
                cornerRadius = CornerRadius(w * 0.02f)
            )

            // Filigree trefoil bow ring
            val bowR = w * 0.19f
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFFF5C0), Color(0xFFF59E0B), Color(0xFF92400E)),
                    start = Offset(bowX - bowR, shaftY - bowR),
                    end = Offset(bowX + bowR, shaftY + bowR)
                ),
                radius = bowR,
                center = Offset(bowX, shaftY)
            )
            drawCircle(Color(0xFF78350F), bowR, Offset(bowX, shaftY), style = Stroke(w * 0.028f))

            // Faceted sapphire gem centerpiece in bow
            val gemR = bowR * 0.62f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFBAE6FD), Color(0xFF0284C7), Color(0xFF0C4A6E)),
                    center = Offset(bowX - gemR * 0.25f, shaftY - gemR * 0.25f),
                    radius = gemR * 1.3f
                ),
                radius = gemR,
                center = Offset(bowX, shaftY)
            )
            // Gem specular gleam
            drawCircle(
                color = Color.White.copy(alpha = 0.85f),
                radius = gemR * 0.26f,
                center = Offset(bowX - gemR * 0.28f, shaftY - gemR * 0.28f)
            )
        }

        drawMiniSparkle(Offset(w * 0.80f, h * 0.22f), w * 0.10f, Color(0xFFE0F2FE))
    }
}

/**
 * Miniature scalloped postage stamp seal with emerald frog crest for Slot Machine reels.
 */
@Composable
fun FrogStampSealEmblem(
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Frog Stamp Seal" }
    ) {
        val w = this.size.width
        val h = this.size.height
        val pad = w * 0.09f
        val left = pad
        val top = pad
        val stampW = w - pad * 2f
        val stampH = h - pad * 2f

        // Subtle stamp drop shadow
        drawRoundRect(
            color = Color(0x28311B66),
            topLeft = Offset(left + w * 0.025f, top + h * 0.04f),
            size = Size(stampW, stampH),
            cornerRadius = CornerRadius(w * 0.08f)
        )

        // Cream postage paper
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFFFDF7), Color(0xFFF6EFE0))
            ),
            topLeft = Offset(left, top),
            size = Size(stampW, stampH),
            cornerRadius = CornerRadius(w * 0.08f)
        )
        drawRoundRect(
            color = Color(0xFF7B61FF),
            topLeft = Offset(left, top),
            size = Size(stampW, stampH),
            cornerRadius = CornerRadius(w * 0.08f),
            style = Stroke(w * 0.038f)
        )

        // Perforation notches along border
        val notchColor = Color(0xFFF3EEFF)
        val notchR = w * 0.038f
        for (i in 0..4) {
            val fx = left + stampW * (0.14f + i * 0.18f)
            drawCircle(notchColor, notchR, Offset(fx, top))
            drawCircle(notchColor, notchR, Offset(fx, top + stampH))
            val fy = top + stampH * (0.14f + i * 0.18f)
            drawCircle(notchColor, notchR, Offset(left, fy))
            drawCircle(notchColor, notchR, Offset(left + stampW, fy))
        }

        // Inner botanical plum-to-indigo plate
        val innerPad = w * 0.18f
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF6D28D9), Color(0xFF4C1D95))
            ),
            topLeft = Offset(innerPad, innerPad),
            size = Size(w - innerPad * 2f, h - innerPad * 2f),
            cornerRadius = CornerRadius(w * 0.05f)
        )

        // Tiny gilded emerald frog silhouette inside the stamp!
        val cx = w * 0.50f
        val cy = h * 0.54f
        drawOval(
            color = Color(0xFF34D399),
            topLeft = Offset(cx - w * 0.17f, cy - h * 0.11f),
            size = Size(w * 0.34f, h * 0.24f)
        )
        drawCircle(Color(0xFF34D399), w * 0.07f, Offset(cx - w * 0.10f, cy - h * 0.13f))
        drawCircle(Color(0xFF34D399), w * 0.07f, Offset(cx + w * 0.10f, cy - h * 0.13f))
        drawCircle(Color(0xFFFFE57F), w * 0.036f, Offset(cx - w * 0.10f, cy - h * 0.13f))
        drawCircle(Color(0xFFFFE57F), w * 0.036f, Offset(cx + w * 0.10f, cy - h * 0.13f))
        drawCircle(Color(0xFF0F172A), w * 0.018f, Offset(cx - w * 0.10f, cy - h * 0.13f))
        drawCircle(Color(0xFF0F172A), w * 0.018f, Offset(cx + w * 0.10f, cy - h * 0.13f))

        // Tiny gold corner sparkle
        drawMiniSparkle(Offset(w * 0.78f, h * 0.22f), w * 0.085f, Color(0xFFFFE57F))
    }
}

/**
 * Glossy multi-droplet turquoise water splash with pond ripple arc.
 */
@Composable
fun WaterSplashEmblem(
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Water Splash" }
    ) {
        val w = this.size.width
        val h = this.size.height
        val cx = w * 0.50f

        // Bottom concentric pond ripples
        drawOval(
            color = Color(0xFF38BDF8).copy(alpha = 0.36f),
            topLeft = Offset(w * 0.12f, h * 0.68f),
            size = Size(w * 0.76f, h * 0.22f),
            style = Stroke(w * 0.038f)
        )
        drawOval(
            color = Color(0xFF0EA5E9).copy(alpha = 0.50f),
            topLeft = Offset(w * 0.24f, h * 0.72f),
            size = Size(w * 0.52f, h * 0.14f),
            style = Stroke(w * 0.032f)
        )

        // Hero center glossy teardrop
        val dropPath = Path().apply {
            moveTo(cx, h * 0.12f)
            cubicTo(cx + w * 0.24f, h * 0.42f, cx + w * 0.26f, h * 0.66f, cx, h * 0.72f)
            cubicTo(cx - w * 0.26f, h * 0.66f, cx - w * 0.24f, h * 0.42f, cx, h * 0.12f)
            close()
        }
        drawPath(
            path = dropPath,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFBAE6FD), Color(0xFF38BDF8), Color(0xFF0284C7)),
                start = Offset(cx - w * 0.16f, h * 0.18f),
                end = Offset(cx + w * 0.18f, h * 0.72f)
            )
        )
        drawPath(dropPath, Color(0xFF0369A1).copy(alpha = 0.6f), style = Stroke(w * 0.025f))

        // Specular crescent highlight inside droplet
        drawOval(
            color = Color.White.copy(alpha = 0.78f),
            topLeft = Offset(cx - w * 0.10f, h * 0.38f),
            size = Size(w * 0.07f, h * 0.17f)
        )

        // Two leaping side splash droplets
        drawCircle(Color(0xFF7DD3FC), w * 0.075f, Offset(w * 0.22f, h * 0.46f))
        drawCircle(Color.White.copy(alpha = 0.8f), w * 0.025f, Offset(w * 0.20f, h * 0.44f))
        drawCircle(Color(0xFF38BDF8), w * 0.065f, Offset(w * 0.79f, h * 0.42f))
        drawCircle(Color.White.copy(alpha = 0.8f), w * 0.022f, Offset(w * 0.77f, h * 0.40f))
    }
}

/**
 * Custom heraldic ribbon medallion unique to each StampRarity:
 * - COMMON: Emerald Botanical Laurel Medallion
 * - RARE: Sapphire Explorer Compass Crest
 * - EPIC: Amethyst Winged Canopy Shield
 * - MYTHIC: Radiant Golden Sovereign Starburst Crown Medallion
 */
@Composable
fun StampSetMedallionArtwork(
    rarity: StampRarity,
    size: Dp = 92.dp,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "${rarity.label} Set Medallion" }
    ) {
        val w = this.size.width
        val h = this.size.height
        val cx = w * 0.50f
        val cy = h * 0.44f
        val r = w * 0.36f

        val (ribbonColor, metalLight, metalDark, coreTop, coreBottom) = when (rarity) {
            StampRarity.COMMON -> MedallionPalette(
                ribbon = Color(0xFF15803D),
                metalLight = Color(0xFFFFF1A8),
                metalDark = Color(0xFFB45309),
                coreTop = Color(0xFF34D399),
                coreBottom = Color(0xFF065F46)
            )
            StampRarity.RARE -> MedallionPalette(
                ribbon = Color(0xFF0369A1),
                metalLight = Color(0xFFE0F2FE),
                metalDark = Color(0xFF0284C7),
                coreTop = Color(0xFF38BDF8),
                coreBottom = Color(0xFF0C4A6E)
            )
            StampRarity.EPIC -> MedallionPalette(
                ribbon = Color(0xFF6D28D9),
                metalLight = Color(0xFFF3E8FF),
                metalDark = Color(0xFF7E22CE),
                coreTop = Color(0xFFA855F7),
                coreBottom = Color(0xFF3B0764)
            )
            StampRarity.MYTHIC -> MedallionPalette(
                ribbon = Color(0xFFB91C1C),
                metalLight = Color(0xFFFFFBEB),
                metalDark = Color(0xFFB45309),
                coreTop = Color(0xFFFDE047),
                coreBottom = Color(0xFFD97706)
            )
        }

        // Trailing forked swallowtail ribbons below medallion
        val leftRibbon = Path().apply {
            moveTo(cx - r * 0.55f, cy + r * 0.58f)
            lineTo(cx - r * 0.85f, h * 0.96f)
            lineTo(cx - r * 0.44f, h * 0.86f)
            lineTo(cx - r * 0.14f, h * 0.96f)
            lineTo(cx - r * 0.08f, cy + r * 0.62f)
            close()
        }
        val rightRibbon = Path().apply {
            moveTo(cx + r * 0.55f, cy + r * 0.58f)
            lineTo(cx + r * 0.85f, h * 0.96f)
            lineTo(cx + r * 0.44f, h * 0.86f)
            lineTo(cx + r * 0.14f, h * 0.96f)
            lineTo(cx + r * 0.08f, cy + r * 0.62f)
            close()
        }
        drawPath(leftRibbon, ribbonColor)
        drawPath(rightRibbon, ribbonColor)
        drawPath(leftRibbon, metalLight.copy(alpha = 0.65f), style = Stroke(w * 0.018f))
        drawPath(rightRibbon, metalLight.copy(alpha = 0.65f), style = Stroke(w * 0.018f))

        // Scalloped sunburst flange behind medallion
        val points = if (rarity == StampRarity.MYTHIC) 16 else 12
        val flange = Path().apply {
            for (i in 0 until points * 2) {
                val rad = (i * PI / points) - PI / 2.0
                val radDist = if (i % 2 == 0) r * 1.15f else r * 0.96f
                val px = cx + (cos(rad) * radDist).toFloat()
                val py = cy + (sin(rad) * radDist).toFloat()
                if (i == 0) moveTo(px, py) else lineTo(px, py)
            }
            close()
        }
        drawPath(
            path = flange,
            brush = Brush.linearGradient(
                colors = listOf(metalLight, Color(0xFFFFC107), metalDark),
                start = Offset(cx - r, cy - r),
                end = Offset(cx + r, cy + r)
            )
        )
        drawPath(flange, metalDark.copy(alpha = 0.7f), style = Stroke(w * 0.02f, join = StrokeJoin.Round))

        // Inner enameled jewel disc
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(coreTop, coreBottom),
                center = Offset(cx - r * 0.25f, cy - r * 0.25f),
                radius = r * 1.15f
            ),
            radius = r * 0.82f,
            center = Offset(cx, cy)
        )
        drawCircle(metalLight.copy(alpha = 0.85f), r * 0.82f, Offset(cx, cy), style = Stroke(w * 0.024f))

        // Rarity-specific heraldic emblem in center
        when (rarity) {
            StampRarity.COMMON -> {
                // Botanical lily leaf & blooming lotus center
                for (ang in listOf(-45f, -15f, 15f, 45f)) {
                    rotate(degrees = ang, pivot = Offset(cx, cy + r * 0.22f)) {
                        drawOval(
                            color = Color(0xFFA7F3D0),
                            topLeft = Offset(cx - r * 0.14f, cy - r * 0.44f),
                            size = Size(r * 0.28f, r * 0.54f)
                        )
                    }
                }
                drawCircle(Color(0xFFFFF0A6), r * 0.18f, Offset(cx, cy + r * 0.06f))
            }
            StampRarity.RARE -> {
                // 4-point Explorer Compass Rose
                val compass = buildFourPointStar(Offset(cx, cy), r * 0.62f, r * 0.17f)
                drawPath(compass, Color.White)
                rotate(45f, Offset(cx, cy)) {
                    val minor = buildFourPointStar(Offset(cx, cy), r * 0.40f, r * 0.11f)
                    drawPath(minor, Color(0xFFBAE6FD))
                }
                drawCircle(Color(0xFF0284C7), r * 0.13f, Offset(cx, cy))
                drawCircle(Color.White, r * 0.06f, Offset(cx, cy))
            }
            StampRarity.EPIC -> {
                // Winged Firefly Crest + Amethyst Diamond
                for (sign in listOf(-1f, 1f)) {
                    val wing = Path().apply {
                        moveTo(cx, cy + r * 0.05f)
                        cubicTo(cx + sign * r * 0.24f, cy - r * 0.42f, cx + sign * r * 0.62f, cy - r * 0.36f, cx + sign * r * 0.56f, cy - r * 0.04f)
                        cubicTo(cx + sign * r * 0.48f, cy + r * 0.22f, cx + sign * r * 0.18f, cy + r * 0.26f, cx, cy + r * 0.14f)
                        close()
                    }
                    drawPath(wing, Color(0xFFE9D5FF))
                }
                val diamond = Path().apply {
                    moveTo(cx, cy - r * 0.42f)
                    lineTo(cx + r * 0.24f, cy)
                    lineTo(cx, cy + r * 0.42f)
                    lineTo(cx - r * 0.24f, cy)
                    close()
                }
                drawPath(diamond, Color(0xFFFFE57F))
            }
            StampRarity.MYTHIC -> {
                // Imperial 3-point Sovereign Crown with Ruby & Sapphire Jewels
                val crown = Path().apply {
                    moveTo(cx - r * 0.48f, cy + r * 0.26f)
                    lineTo(cx - r * 0.54f, cy - r * 0.22f)
                    lineTo(cx - r * 0.22f, cy + r * 0.02f)
                    lineTo(cx, cy - r * 0.42f)
                    lineTo(cx + r * 0.22f, cy + r * 0.02f)
                    lineTo(cx + r * 0.54f, cy - r * 0.22f)
                    lineTo(cx + r * 0.48f, cy + r * 0.26f)
                    close()
                }
                drawPath(crown, Color.White)
                drawPath(crown, Color(0xFFB45309), style = Stroke(w * 0.022f, join = StrokeJoin.Round))
                drawCircle(Color(0xFFEF4444), r * 0.10f, Offset(cx, cy + r * 0.06f))
                drawCircle(Color(0xFF38BDF8), r * 0.075f, Offset(cx - r * 0.28f, cy + r * 0.10f))
                drawCircle(Color(0xFF10B981), r * 0.075f, Offset(cx + r * 0.28f, cy + r * 0.10f))
            }
        }
    }
}

/**
 * Renders the REAL collectible preview for any PondCollectibleItem (Critter, Biome, or Rare Skin)
 * inside a rarity-framed medallion badge instead of a generic paw icon!
 */
@Composable
fun PondCollectiblePreviewBadge(
    item: PondCollectibleItem,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier
) {
    val borderColor = Color(item.rarity.borderHex)
    val bgColor = Color(item.rarity.badgeBgHex)
    val sampleAppearance = remember(item.id) {
        FrogAppearance.starterPresets.first().second
    }

    when (item) {
        is PondCritter -> {
            Surface(
                shape = CircleShape,
                color = bgColor,
                border = BorderStroke(2.dp, borderColor),
                modifier = modifier.size(size)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    PondCritterPreviewIcon(critter = item, size = size - 6.dp)
                }
            }
        }
        is PondBiome -> {
            PondBiomePreviewSwatch(
                biome = item,
                size = size,
                modifier = modifier
            )
        }
        is FrogSkin -> {
            val aura = Color(item.auraHex)
            Surface(
                shape = CircleShape,
                color = aura.copy(alpha = 0.20f),
                border = BorderStroke(2.2.dp, borderColor),
                modifier = modifier.size(size)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    ModularFrogCanvas(
                        appearance = item.applyTo(sampleAppearance),
                        equipped = EquippedAccessories(),
                        modifier = Modifier.fillMaxSize(),
                        showLilyPad = false,
                        animateIdle = false
                    )
                }
            }
        }
    }
}

private data class MedallionPalette(
    val ribbon: Color,
    val metalLight: Color,
    val metalDark: Color,
    val coreTop: Color,
    val coreBottom: Color
)

private fun buildFivePointStar(center: Offset, outerR: Float, innerR: Float): Path {
    return Path().apply {
        for (i in 0 until 10) {
            val rad = (i * PI / 5.0) - PI / 2.0
            val dist = if (i % 2 == 0) outerR else innerR
            val px = center.x + (cos(rad) * dist).toFloat()
            val py = center.y + (sin(rad) * dist).toFloat()
            if (i == 0) moveTo(px, py) else lineTo(px, py)
        }
        close()
    }
}

private fun buildFourPointStar(center: Offset, outerR: Float, innerR: Float): Path {
    return Path().apply {
        for (i in 0 until 8) {
            val rad = (i * PI / 4.0) - PI / 2.0
            val dist = if (i % 2 == 0) outerR else innerR
            val px = center.x + (cos(rad) * dist).toFloat()
            val py = center.y + (sin(rad) * dist).toFloat()
            if (i == 0) moveTo(px, py) else lineTo(px, py)
        }
        close()
    }
}

private fun DrawScope.drawMiniSparkle(center: Offset, radius: Float, color: Color) {
    drawLine(
        color = color,
        start = Offset(center.x, center.y - radius),
        end = Offset(center.x, center.y + radius),
        strokeWidth = (radius * 0.28f).coerceAtLeast(1.2f),
        cap = StrokeCap.Round
    )
    drawLine(
        color = color,
        start = Offset(center.x - radius, center.y),
        end = Offset(center.x + radius, center.y),
        strokeWidth = (radius * 0.28f).coerceAtLeast(1.2f),
        cap = StrokeCap.Round
    )
}
