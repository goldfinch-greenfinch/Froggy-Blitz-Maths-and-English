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
 * Museum-grade naturalist wildlife-plate Canvas renderer for all 40 collectible Amphibian Stamps.
 * Routes non-frog orders (Salamanders, Newts, Axolotls, Cave Olm, Giant Salamander, Caecilian, Siren)
 * to [drawNonFrogAmphibian], and renders 4 distinct Anuran body plans (Tree Frog, Pond Frog,
 * Chubby Toad/Burrower, Gliding Frog) with 100% unique per-species markings and live effects.
 */
internal fun DrawScope.drawRealisticStampFrog(
    stamp: FrogStamp,
    left: Float,
    top: Float,
    w: Float,
    h: Float,
    pulsePhase: Float = 0f
) {
    when (stamp.bodyPlan) {
        AmphibianBodyPlan.SALAMANDER,
        AmphibianBodyPlan.CRESTED_NEWT,
        AmphibianBodyPlan.AXOLOTL,
        AmphibianBodyPlan.CAVE_OLM,
        AmphibianBodyPlan.GIANT_SALAMANDER,
        AmphibianBodyPlan.CAECILIAN,
        AmphibianBodyPlan.SIREN -> {
            drawNonFrogAmphibian(stamp, left, top, w, h, pulsePhase)
            return
        }
        else -> Unit
    }

    val body = Color(stamp.bodyColorHex)
    val accent = Color(stamp.accentColorHex)
    val belly = Color(stamp.bellyColorHex)
    val eye = Color(stamp.eyeColorHex)
    val bodyLight = lerp(body, Color.White, 0.34f)
    val bodyDark = lerp(body, Color(0xFF0B1D14), 0.38f)
    val inkOutline = Color(0xFF12211A).copy(alpha = 0.82f)

    val cx = left + w * 0.50f
    val isGlider = stamp.bodyPlan == AmphibianBodyPlan.GLIDING_FROG
    val isChubby = stamp.bodyPlan == AmphibianBodyPlan.CHUBBY_TOAD
    val isSlenderTree = stamp.bodyPlan == AmphibianBodyPlan.TREE_FROG
    val cy = top + h * (if (isGlider) 0.50f else 0.58f)

    val bodyW = w * when {
        isChubby -> 0.66f
        isGlider -> 0.44f
        isSlenderTree -> 0.49f
        else -> 0.56f
    }
    val bodyH = h * when {
        isChubby -> 0.43f
        isGlider -> 0.38f
        isSlenderTree -> 0.36f
        else -> 0.39f
    }

    // 1. Ambient contact shadow on the natural perch (softer / lower for mid-air gliders)
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF091A12).copy(alpha = if (isGlider) 0.22f else 0.42f), Color.Transparent),
            center = Offset(cx, cy + bodyH * (if (isGlider) 0.72f else 0.46f)),
            radius = bodyW * 0.72f
        ),
        topLeft = Offset(cx - bodyW * 0.70f, cy + bodyH * (if (isGlider) 0.58f else 0.32f)),
        size = Size(bodyW * 1.40f, bodyH * 0.30f)
    )

    // 2. Radiant mythic/UV aura behind extraordinary & Mythic frogs
    if (stamp.marking == StampMarking.CLOUD_FOREST_GOLD_GLOW ||
        stamp.marking == StampMarking.AURORA_PRISM_WINGS ||
        stamp.marking == StampMarking.ASTRAL_EMPEROR_CROWN ||
        stamp.marking == StampMarking.UV_FLUORESCENT_SKULL ||
        stamp.marking == StampMarking.MOONSTONE_CRESCENT_SIGIL ||
        stamp.marking == StampMarking.ECLIPSE_CORONA_RINGS
    ) {
        val pulse = 0.88f + 0.12f * sin(pulsePhase)
        val auraColor = when (stamp.marking) {
            StampMarking.UV_FLUORESCENT_SKULL -> Color(0xFF38F9FF)
            StampMarking.ASTRAL_EMPEROR_CROWN -> Color(0xFFFFCA3A)
            StampMarking.MOONSTONE_CRESCENT_SIGIL -> Color(0xFF90E0EF)
            StampMarking.ECLIPSE_CORONA_RINGS -> Color(0xFFFFB703)
            else -> accent
        }
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(auraColor.copy(alpha = 0.55f), bodyLight.copy(alpha = 0.20f), Color.Transparent),
                center = Offset(cx, cy - bodyH * 0.05f),
                radius = bodyW * 0.96f * pulse
            ),
            radius = bodyW * 0.96f * pulse,
            center = Offset(cx, cy - bodyH * 0.05f)
        )
        if (stamp.marking == StampMarking.ECLIPSE_CORONA_RINGS) {
            // Blazing golden solar-eclipse corona ring encircling the silhouette!
            drawCircle(
                color = Color(0xFFFFD166).copy(alpha = 0.72f * pulse),
                radius = bodyW * 0.72f,
                center = Offset(cx, cy - bodyH * 0.04f),
                style = Stroke(w * 0.022f)
            )
            drawCircle(
                color = Color(0xFFFFF8DC).copy(alpha = 0.85f),
                radius = w * 0.036f * pulse,
                center = Offset(cx + bodyW * 0.52f, cy - bodyH * 0.54f)
            )
        }
    }

    // 3. Hind legs & webbed feet (or dramatic outstretched parachute glide wings!)
    val hindLegBase = when (stamp.marking) {
        StampMarking.STRAWBERRY_BLUE_JEANS -> accent // Iconic denim-blue hind legs!
        else -> body
    }
    val hindLegDark = lerp(hindLegBase, Color(0xFF0B1D14), 0.34f)
    val hindLegLight = lerp(hindLegBase, Color.White, 0.26f)
    val footColor = when (stamp.marking) {
        StampMarking.RED_EYED_TIGER_FLANKS -> Color(0xFFFF6D00)
        StampMarking.PARACHUTE_GLIDE_WEBS -> Color(0xFFFFB703)
        StampMarking.AURORA_PRISM_WINGS -> Color(0xFF80FFDB)
        StampMarking.STRAWBERRY_BLUE_JEANS -> accent
        StampMarking.COCOA_SADDLE_CROSS_EYE -> Color(0xFF72C8E8)
        else -> lerp(hindLegBase, belly, 0.25f)
    }

    listOf(-1f, 1f).forEach { dir ->
        if (isGlider) {
            // Dramatic outstretched mid-air gliding parachute wings (both front & hind)!
            val webBrush = if (stamp.marking == StampMarking.AURORA_PRISM_WINGS) {
                Brush.linearGradient(
                    listOf(Color(0xCC80FFDB), Color(0xCCA78BFA), Color(0xCCFF85A2)),
                    start = Offset(cx, cy - bodyH * 0.2f),
                    end = Offset(cx + dir * bodyW * 0.95f, cy + bodyH * 0.45f)
                )
            } else {
                Brush.radialGradient(
                    listOf(Color(0xFFFFE66D), Color(0xFFFF9F1C), Color(0xFF1A1815)),
                    Offset(cx + dir * bodyW * 0.65f, cy + bodyH * 0.22f),
                    bodyW * 0.55f
                )
            }
            // Front parachute hand fan
            val frontWeb = Path().apply {
                moveTo(cx + dir * bodyW * 0.34f, cy - bodyH * 0.08f)
                lineTo(cx + dir * bodyW * 0.92f, cy - bodyH * 0.36f)
                quadraticTo(cx + dir * bodyW * 0.96f, cy - bodyH * 0.14f, cx + dir * bodyW * 0.84f, cy + bodyH * 0.02f)
                quadraticTo(cx + dir * bodyW * 0.58f, cy + bodyH * 0.04f, cx + dir * bodyW * 0.36f, cy + bodyH * 0.04f)
                close()
            }
            drawPath(frontWeb, webBrush)
            drawPath(frontWeb, inkOutline, style = Stroke(w * 0.011f, join = StrokeJoin.Round))

            // Huge hind parachute foot fan
            val hindWeb = Path().apply {
                moveTo(cx + dir * bodyW * 0.34f, cy + bodyH * 0.22f)
                lineTo(cx + dir * bodyW * 0.96f, cy + bodyH * 0.12f)
                quadraticTo(cx + dir * bodyW * 0.94f, cy + bodyH * 0.38f, cx + dir * bodyW * 0.78f, cy + bodyH * 0.56f)
                quadraticTo(cx + dir * bodyW * 0.52f, cy + bodyH * 0.54f, cx + dir * bodyW * 0.32f, cy + bodyH * 0.40f)
                close()
            }
            drawPath(hindWeb, webBrush)
            drawPath(hindWeb, inkOutline, style = Stroke(w * 0.011f, join = StrokeJoin.Round))

            // Slender outstretched glider limbs framing the parachute webs
            drawLine(inkOutline, Offset(cx + dir * bodyW * 0.32f, cy - bodyH * 0.06f), Offset(cx + dir * bodyW * 0.72f, cy - bodyH * 0.24f), w * 0.048f, StrokeCap.Round)
            drawLine(body, Offset(cx + dir * bodyW * 0.32f, cy - bodyH * 0.06f), Offset(cx + dir * bodyW * 0.72f, cy - bodyH * 0.24f), w * 0.032f, StrokeCap.Round)
            drawLine(inkOutline, Offset(cx + dir * bodyW * 0.30f, cy + bodyH * 0.26f), Offset(cx + dir * bodyW * 0.72f, cy + bodyH * 0.34f), w * 0.056f, StrokeCap.Round)
            drawLine(body, Offset(cx + dir * bodyW * 0.30f, cy + bodyH * 0.26f), Offset(cx + dir * bodyW * 0.72f, cy + bodyH * 0.34f), w * 0.038f, StrokeCap.Round)
        } else {
            // Folded muscular amphibian thigh
            val thighPath = Path().apply {
                moveTo(cx + dir * bodyW * 0.34f, cy - bodyH * 0.06f)
                cubicTo(
                    cx + dir * bodyW * 0.72f, cy - bodyH * 0.02f,
                    cx + dir * bodyW * 0.76f, cy + bodyH * 0.36f,
                    cx + dir * bodyW * 0.46f, cy + bodyH * 0.42f
                )
                quadraticTo(cx + dir * bodyW * 0.30f, cy + bodyH * 0.36f, cx + dir * bodyW * 0.30f, cy + bodyH * 0.14f)
                close()
            }
            drawPath(
                path = thighPath,
                brush = Brush.radialGradient(
                    colors = listOf(hindLegLight, hindLegBase, hindLegDark),
                    center = Offset(cx + dir * bodyW * 0.48f, cy + bodyH * 0.06f),
                    radius = bodyW * 0.42f
                )
            )
            // Pond frog dark thigh cross-bars (#02)
            if (stamp.marking == StampMarking.TEMPORAL_MASK_BARS) {
                clipPath(thighPath) {
                    drawLine(accent, Offset(cx + dir * bodyW * 0.36f, cy + bodyH * 0.06f), Offset(cx + dir * bodyW * 0.68f, cy + bodyH * 0.14f), w * 0.024f, StrokeCap.Round)
                    drawLine(accent, Offset(cx + dir * bodyW * 0.36f, cy + bodyH * 0.22f), Offset(cx + dir * bodyW * 0.66f, cy + bodyH * 0.28f), w * 0.024f, StrokeCap.Round)
                }
            }
            drawPath(thighPath, inkOutline, style = Stroke(w * 0.013f, join = StrokeJoin.Round))

            drawLine(
                color = hindLegDark.copy(alpha = 0.65f),
                start = Offset(cx + dir * bodyW * 0.56f, cy + bodyH * 0.20f),
                end = Offset(cx + dir * bodyW * 0.40f, cy + bodyH * 0.36f),
                strokeWidth = w * 0.014f,
                cap = StrokeCap.Round
            )

            // Splayed webbed hind toes + suction pads (larger suction pads for Tree Frogs!)
            val padScale = if (isSlenderTree) 1.32f else 1.0f
            val toeBase = Offset(cx + dir * bodyW * 0.52f, cy + bodyH * 0.42f)
            listOf(0.14f to 0.05f, 0.21f to 0.00f, 0.12f to -0.05f).forEach { (tx, ty) ->
                val tip = Offset(toeBase.x + dir * bodyW * tx, toeBase.y + bodyH * ty)
                drawLine(footColor, toeBase, tip, w * 0.022f, StrokeCap.Round)
                drawCircle(footColor, w * 0.019f * padScale, tip)
                drawCircle(inkOutline.copy(alpha = 0.55f), w * 0.019f * padScale, tip, style = Stroke(w * 0.007f))
            }
        }
    }

    // 4. Sculpted Anatomical Torso & Head Dome
    val torsoPath = Path().apply {
        val topY = cy - bodyH * 0.54f
        val botY = cy + bodyH * 0.44f
        moveTo(cx, topY)
        cubicTo(
            cx + bodyW * 0.34f, topY,
            cx + bodyW * 0.52f, cy - bodyH * 0.24f,
            cx + bodyW * 0.50f, cy + bodyH * 0.10f
        )
        cubicTo(
            cx + bodyW * 0.48f, cy + bodyH * 0.38f,
            cx + bodyW * 0.24f, botY,
            cx, botY
        )
        cubicTo(
            cx - bodyW * 0.24f, botY,
            cx - bodyW * 0.48f, cy + bodyH * 0.38f,
            cx - bodyW * 0.50f, cy + bodyH * 0.10f
        )
        cubicTo(
            cx - bodyW * 0.52f, cy - bodyH * 0.24f,
            cx - bodyW * 0.34f, topY,
            cx, topY
        )
        close()
    }

    drawPath(
        path = torsoPath,
        brush = Brush.radialGradient(
            colors = listOf(bodyLight, body, bodyDark),
            center = Offset(cx - bodyW * 0.14f, cy - bodyH * 0.28f),
            radius = bodyW * 0.88f
        )
    )

    clipPath(torsoPath) {
        val bellyAlpha = if (stamp.marking == StampMarking.TRANSLUCENT_GLASS_HEART || stamp.marking == StampMarking.AURORA_PRISM_WINGS) 0.58f else 0.94f
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(belly.copy(alpha = bellyAlpha), belly.copy(alpha = bellyAlpha * 0.72f), Color.Transparent),
                center = Offset(cx, cy + bodyH * 0.16f),
                radius = bodyW * 0.42f
            ),
            topLeft = Offset(cx - bodyW * 0.38f, cy - bodyH * 0.14f),
            size = Size(bodyW * 0.76f, bodyH * 0.62f)
        )

        if (!isChubby && !isGlider) {
            listOf(-1f, 1f).forEach { dir ->
                val ridge = Path().apply {
                    moveTo(cx + dir * bodyW * 0.24f, cy - bodyH * 0.32f)
                    quadraticTo(cx + dir * bodyW * 0.36f, cy, cx + dir * bodyW * 0.30f, cy + bodyH * 0.34f)
                }
                drawPath(ridge, bodyLight.copy(alpha = 0.42f), style = Stroke(w * 0.015f, cap = StrokeCap.Round))
            }
        }

        drawUniqueFrogMarkings(stamp, cx, cy, bodyW, bodyH, w, h, body, bodyLight, bodyDark, accent, belly, pulsePhase)

        // Wet glossy amphibian highlight
        drawOval(
            brush = Brush.linearGradient(
                colors = listOf(Color.White.copy(alpha = 0.42f), Color.Transparent),
                start = Offset(cx - bodyW * 0.26f, cy - bodyH * 0.48f),
                end = Offset(cx - bodyW * 0.05f, cy - bodyH * 0.20f)
            ),
            topLeft = Offset(cx - bodyW * 0.30f, cy - bodyH * 0.46f),
            size = Size(bodyW * 0.34f, bodyH * 0.22f)
        )
    }

    drawPath(torsoPath, inkOutline, style = Stroke(w * 0.015f, join = StrokeJoin.Round))

    // 5. Prominent Bronze Tympanum Ear Drums (Giant Bullfrog gets huge metallic bronze discs!)
    if (stamp.marking == StampMarking.BRONZE_TYMPANUM_SAC ||
        stamp.marking == StampMarking.TEMPORAL_MASK_BARS ||
        stamp.marking == StampMarking.PAROTOID_COPPER_WARTS
    ) {
        val discScale = if (stamp.marking == StampMarking.BRONZE_TYMPANUM_SAC) 1.42f else 1.0f
        listOf(-1f, 1f).forEach { dir ->
            val tyCenter = Offset(cx + dir * bodyW * 0.36f, cy - bodyH * 0.18f)
            drawCircle(bodyDark.copy(alpha = 0.65f), w * 0.036f * discScale, tyCenter)
            drawCircle(lerp(body, accent, 0.58f), w * 0.028f * discScale, tyCenter)
            drawCircle(Color(0xFFFFE66D).copy(alpha = 0.55f), w * 0.028f * discScale, tyCenter, style = Stroke(w * 0.008f))
        }
    }

    // 6. Articulated Front Forelimbs (skipped for mid-air Gliders whose front limbs are already outstretched)
    if (!isGlider) {
        val padScale = if (isSlenderTree) 1.30f else 1.0f
        listOf(-1f, 1f).forEach { dir ->
            val shoulder = Offset(cx + dir * bodyW * 0.30f, cy + bodyH * 0.06f)
            val wrist = Offset(cx + dir * bodyW * 0.21f, cy + bodyH * 0.44f)
            drawLine(inkOutline, shoulder, wrist, w * 0.072f, StrokeCap.Round)
            drawLine(lerp(body, bodyLight, 0.20f), shoulder, wrist, w * 0.050f, StrokeCap.Round)
            listOf(-0.07f to 0.05f, 0.0f to 0.08f, 0.08f to 0.04f).forEach { (fx, fy) ->
                val fTip = Offset(wrist.x + dir * bodyW * fx, wrist.y + bodyH * fy)
                drawLine(footColor, wrist, fTip, w * 0.020f, StrokeCap.Round)
                drawCircle(footColor, w * 0.016f * padScale, fTip)
            }
        }
    }

    // 7. Prominent Amphibian Eye Turrets, Species Crests, Textured Irises & Authentic Pupils
    val eyeOffsetX = bodyW * 0.27f
    val eyeCenterY = cy - bodyH * 0.46f
    val eyeOuterR = w * if (isSlenderTree || isGlider) 0.114f else 0.105f

    // Malaysian Leaf Frog sharp pointed leaf-brow horns & pointed leaf snout!
    if (stamp.marking == StampMarking.DEAD_LEAF_HORN_VEINS) {
        val hornH = eyeOuterR * 1.95f
        listOf(-1f, 1f).forEach { dir ->
            val ex = cx + dir * eyeOffsetX
            val horn = Path().apply {
                moveTo(ex - dir * eyeOuterR * 0.55f, eyeCenterY - eyeOuterR * 0.45f)
                lineTo(ex + dir * eyeOuterR * 0.32f, eyeCenterY - hornH)
                lineTo(ex + dir * eyeOuterR * 0.72f, eyeCenterY - eyeOuterR * 0.25f)
                close()
            }
            drawPath(horn, Brush.verticalGradient(listOf(bodyLight, body, bodyDark)))
            drawPath(horn, inkOutline, style = Stroke(w * 0.011f, join = StrokeJoin.Round))
        }
        val leafTip = Path().apply {
            moveTo(cx - w * 0.060f, cy - bodyH * 0.24f)
            lineTo(cx, cy - bodyH * 0.46f)
            lineTo(cx + w * 0.060f, cy - bodyH * 0.24f)
            close()
        }
        drawPath(leafTip, bodyLight)
        drawPath(leafTip, inkOutline, style = Stroke(w * 0.010f))
    }

    listOf(-1f, 1f).forEach { dir ->
        val ex = cx + dir * eyeOffsetX
        val eCenter = Offset(ex, eyeCenterY)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(bodyLight, body, bodyDark),
                center = Offset(ex - eyeOuterR * 0.25f, eyeCenterY - eyeOuterR * 0.30f),
                radius = eyeOuterR * 1.35f
            ),
            radius = eyeOuterR * 1.18f,
            center = eCenter
        )
        drawCircle(inkOutline, eyeOuterR * 1.18f, eCenter, style = Stroke(w * 0.012f))

        val irisLight = lerp(eye, Color.White, 0.35f)
        val irisDark = lerp(eye, Color.Black, 0.35f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(irisLight, eye, irisDark),
                center = Offset(ex - eyeOuterR * 0.16f, eyeCenterY - eyeOuterR * 0.18f),
                radius = eyeOuterR * 0.96f
            ),
            radius = eyeOuterR * 0.86f,
            center = eCenter
        )

        when (stamp.marking) {
            StampMarking.RED_EYED_TIGER_FLANKS -> {
                // Iconic vertical scarlet-eye cat slit
                drawOval(
                    color = Color(0xFF0B0E11),
                    topLeft = Offset(ex - eyeOuterR * 0.17f, eyeCenterY - eyeOuterR * 0.62f),
                    size = Size(eyeOuterR * 0.34f, eyeOuterR * 1.24f)
                )
            }
            StampMarking.COCOA_SADDLE_CROSS_EYE -> {
                // Iconic Amazon Milk Frog plus-shaped (+) cross pupil!
                drawRoundRect(
                    color = Color(0xFF14110F),
                    topLeft = Offset(ex - eyeOuterR * 0.56f, eyeCenterY - eyeOuterR * 0.16f),
                    size = Size(eyeOuterR * 1.12f, eyeOuterR * 0.32f),
                    cornerRadius = CornerRadius(eyeOuterR * 0.12f)
                )
                drawRoundRect(
                    color = Color(0xFF14110F),
                    topLeft = Offset(ex - eyeOuterR * 0.16f, eyeCenterY - eyeOuterR * 0.56f),
                    size = Size(eyeOuterR * 0.32f, eyeOuterR * 1.12f),
                    cornerRadius = CornerRadius(eyeOuterR * 0.12f)
                )
            }
            else -> {
                drawOval(
                    color = Color(0xFF0E1412),
                    topLeft = Offset(ex - eyeOuterR * 0.54f, eyeCenterY - eyeOuterR * 0.34f),
                    size = Size(eyeOuterR * 1.08f, eyeOuterR * 0.68f)
                )
            }
        }

        drawCircle(Color.White.copy(alpha = 0.95f), eyeOuterR * 0.22f, Offset(ex - eyeOuterR * 0.28f, eyeCenterY - eyeOuterR * 0.28f))
        drawCircle(Color.White.copy(alpha = 0.65f), eyeOuterR * 0.10f, Offset(ex + eyeOuterR * 0.26f, eyeCenterY + eyeOuterR * 0.22f))
    }

    // 8. Nostrils & Mouth Expression
    drawCircle(bodyDark, w * 0.012f, Offset(cx - bodyW * 0.10f, cy - bodyH * 0.28f))
    drawCircle(bodyDark, w * 0.012f, Offset(cx + bodyW * 0.10f, cy - bodyH * 0.28f))

    if (stamp.marking == StampMarking.GRUMPY_SAND_DUMPLING) {
        // Adorable furrowed Desert Rain Frog brows & pout!
        listOf(-1f, 1f).forEach { dir ->
            drawLine(
                color = inkOutline,
                start = Offset(cx + dir * (eyeOffsetX + eyeOuterR * 0.55f), eyeCenterY - eyeOuterR * 0.72f),
                end = Offset(cx + dir * (eyeOffsetX - eyeOuterR * 0.52f), eyeCenterY - eyeOuterR * 0.20f),
                strokeWidth = w * 0.022f,
                cap = StrokeCap.Round
            )
        }
        val frown = Path().apply {
            moveTo(cx - bodyW * 0.22f, cy - bodyH * 0.06f)
            quadraticTo(cx, cy - bodyH * 0.22f, cx + bodyW * 0.22f, cy - bodyH * 0.06f)
        }
        drawPath(frown, inkOutline, style = Stroke(w * 0.018f, cap = StrokeCap.Round))
    } else {
        val mouth = Path().apply {
            moveTo(cx - bodyW * 0.32f, cy - bodyH * 0.18f)
            quadraticTo(cx, cy - bodyH * 0.04f, cx + bodyW * 0.32f, cy - bodyH * 0.18f)
        }
        drawPath(mouth, inkOutline, style = Stroke(w * 0.015f, cap = StrokeCap.Round))
        drawLine(
            color = Color.White.copy(alpha = 0.28f),
            start = Offset(cx - bodyW * 0.20f, cy - bodyH * 0.14f),
            end = Offset(cx + bodyW * 0.20f, cy - bodyH * 0.14f),
            strokeWidth = w * 0.008f,
            cap = StrokeCap.Round
        )
    }

    // 9. Grand #36 Finale: Sovereign Astral Lotus Emperor's Jeweled Triple-Spire Crown & Cape Collar!
    if (stamp.marking == StampMarking.ASTRAL_EMPEROR_CROWN) {
        // Gilded royal collar / mantle beneath chin
        val collar = Path().apply {
            moveTo(cx - bodyW * 0.38f, cy - bodyH * 0.08f)
            quadraticTo(cx, cy + bodyH * 0.12f, cx + bodyW * 0.38f, cy - bodyH * 0.08f)
        }
        drawPath(collar, Color(0xFFFFCA3A), style = Stroke(w * 0.026f, cap = StrokeCap.Round))
        drawCircle(Color(0xFF56CFE1), w * 0.024f, Offset(cx, cy + bodyH * 0.02f))

        // Tall jeweled Sovereign Triple-Spire Crown
        val crownBottom = eyeCenterY - eyeOuterR * 0.68f
        val crownW = bodyW * 0.56f
        val crownH = h * 0.20f
        val crown = Path().apply {
            moveTo(cx - crownW * 0.50f, crownBottom)
            lineTo(cx - crownW * 0.60f, crownBottom - crownH * 0.92f)
            lineTo(cx - crownW * 0.24f, crownBottom - crownH * 0.46f)
            lineTo(cx, crownBottom - crownH * 1.28f)
            lineTo(cx + crownW * 0.24f, crownBottom - crownH * 0.46f)
            lineTo(cx + crownW * 0.60f, crownBottom - crownH * 0.92f)
            lineTo(cx + crownW * 0.50f, crownBottom)
            close()
        }
        drawPath(crown, Brush.verticalGradient(listOf(Color(0xFFFFF8DC), Color(0xFFFFCA3A), Color(0xFFB57200))))
        drawPath(crown, Color(0xFF6B3B00), style = Stroke(w * 0.013f, join = StrokeJoin.Round))
        // Glowing spire pearls + ruby & sapphire gems
        val gemGlow = 0.8f + 0.2f * sin(pulsePhase * 2f)
        drawCircle(Color(0xFFFFF8DC), w * 0.022f * gemGlow, Offset(cx, crownBottom - crownH * 1.28f))
        drawCircle(Color(0xFFE63946), w * 0.030f, Offset(cx, crownBottom - crownH * 0.40f))
        drawCircle(Color(0xFF56CFE1), w * 0.020f, Offset(cx - crownW * 0.28f, crownBottom - crownH * 0.26f))
        drawCircle(Color(0xFF56CFE1), w * 0.020f, Offset(cx + crownW * 0.28f, crownBottom - crownH * 0.26f))
    }
}

private fun DrawScope.drawUniqueFrogMarkings(
    stamp: FrogStamp,
    cx: Float,
    cy: Float,
    bodyW: Float,
    bodyH: Float,
    w: Float,
    h: Float,
    body: Color,
    bodyLight: Color,
    bodyDark: Color,
    accent: Color,
    belly: Color,
    pulsePhase: Float
) {
    when (stamp.marking) {
        StampMarking.LATERAL_CREAM_STRIPE -> {
            // #01 Green Tree Frog: unmistakable bright cream-white racing stripe along both sides!
            listOf(-1f, 1f).forEach { dir ->
                val stripe = Path().apply {
                    moveTo(cx + dir * bodyW * 0.28f, cy - bodyH * 0.26f)
                    quadraticTo(cx + dir * bodyW * 0.46f, cy + bodyH * 0.02f, cx + dir * bodyW * 0.38f, cy + bodyH * 0.34f)
                }
                drawPath(stripe, accent, style = Stroke(w * 0.028f, cap = StrokeCap.Round))
            }
        }

        StampMarking.TEMPORAL_MASK_BARS -> {
            // #02 Common Pond Frog: classic dark brown ear-patch masks behind eyes & subtle dorsal chevron
            listOf(-1f, 1f).forEach { dir ->
                drawOval(accent.copy(alpha = 0.85f), Offset(cx + dir * bodyW * 0.26f - (if (dir < 0) bodyW * 0.16f else 0f), cy - bodyH * 0.34f), Size(bodyW * 0.18f, bodyH * 0.22f))
            }
            val chevron = Path().apply {
                moveTo(cx - bodyW * 0.14f, cy - bodyH * 0.18f)
                lineTo(cx, cy - bodyH * 0.28f)
                lineTo(cx + bodyW * 0.14f, cy - bodyH * 0.18f)
            }
            drawPath(chevron, accent.copy(alpha = 0.72f), style = Stroke(w * 0.018f, cap = StrokeCap.Round))
        }

        StampMarking.BRONZE_TYMPANUM_SAC -> {
            // #03 Giant Bullfrog: big inflated sunlit-yellow booming vocal throat sac!
            drawOval(
                brush = Brush.radialGradient(listOf(Color(0xFFFFF59D), Color(0xFFFFCA3A), Color.Transparent), Offset(cx, cy + bodyH * 0.10f), bodyW * 0.36f),
                topLeft = Offset(cx - bodyW * 0.34f, cy - bodyH * 0.06f),
                size = Size(bodyW * 0.68f, bodyH * 0.42f)
            )
            // Deep olive mottling on upper shoulders
            drawOval(bodyDark.copy(alpha = 0.45f), Offset(cx - bodyW * 0.42f, cy - bodyH * 0.28f), Size(bodyW * 0.22f, bodyH * 0.16f))
            drawOval(bodyDark.copy(alpha = 0.45f), Offset(cx + bodyW * 0.20f, cy - bodyH * 0.28f), Size(bodyW * 0.22f, bodyH * 0.16f))
        }

        StampMarking.FROST_ROBBER_MASK -> {
            // #04 Frosty Wood Frog: unmistakable dark robber's bandit mask + delicate sparkling frost crystals!
            drawRoundRect(
                color = accent,
                topLeft = Offset(cx - bodyW * 0.46f, cy - bodyH * 0.36f),
                size = Size(bodyW * 0.92f, bodyH * 0.15f),
                cornerRadius = CornerRadius(w * 0.04f)
            )
            // Sparkling winter frost crystals along russet flanks
            listOf(-0.24f to 0.06f, 0.24f to 0.08f, 0f to -0.14f).forEach { (fx, fy) ->
                drawStampTinyStar(Offset(cx + bodyW * fx, cy + bodyH * fy), w * 0.022f, Color(0xFFE0FBFC))
            }
        }

        StampMarking.PAROTOID_COPPER_WARTS -> {
            // #05 Garden Toad: prominent kidney-shaped parotoid shoulder glands + warm earthy warts!
            listOf(-1f, 1f).forEach { dir ->
                val gx = if (dir < 0) cx - bodyW * 0.40f else cx + bodyW * 0.18f
                drawOval(accent, Offset(gx, cy - bodyH * 0.30f), Size(bodyW * 0.22f, bodyH * 0.14f))
                drawOval(bodyLight.copy(alpha = 0.55f), Offset(gx + bodyW * 0.03f, cy - bodyH * 0.28f), Size(bodyW * 0.12f, bodyH * 0.06f))
            }
            listOf(-0.30f to 0.06f, 0.30f to 0.06f, -0.18f to 0.22f, 0.18f to 0.22f, 0f to -0.34f).forEach { (wx, wy) ->
                val c = Offset(cx + bodyW * wx, cy + bodyH * wy)
                drawCircle(accent, w * 0.036f, c)
                drawCircle(bodyLight.copy(alpha = 0.70f), w * 0.014f, Offset(c.x - w * 0.01f, c.y - w * 0.01f))
            }
        }

        StampMarking.CROSS_BACK_BUBBLE -> {
            // #06 Spring Peeper: iconic dark St. Andrew's X-cross on brow/shoulders + puffed singing bubble!
            drawLine(accent, Offset(cx - bodyW * 0.20f, cy - bodyH * 0.36f), Offset(cx + bodyW * 0.20f, cy - bodyH * 0.12f), w * 0.022f, StrokeCap.Round)
            drawLine(accent, Offset(cx + bodyW * 0.20f, cy - bodyH * 0.36f), Offset(cx - bodyW * 0.20f, cy - bodyH * 0.12f), w * 0.022f, StrokeCap.Round)
            // Luminous inflated singing vocal bubble on throat
            drawCircle(
                brush = Brush.radialGradient(listOf(Color.White, Color(0xFFFFE5A8), Color(0xFFD99B26)), Offset(cx - w * 0.04f, cy + bodyH * 0.06f), bodyW * 0.30f),
                radius = bodyW * 0.28f,
                center = Offset(cx, cy + bodyH * 0.12f)
            )
        }

        StampMarking.RED_EYED_TIGER_FLANKS -> {
            // #10 Red-Eyed Tree Frog: cobalt side flanks laced with vertical cream-yellow tiger bars
            listOf(-1f, 1f).forEach { dir ->
                val flankX = if (dir < 0) cx - bodyW * 0.50f else cx + bodyW * 0.28f
                drawOval(accent, Offset(flankX, cy - bodyH * 0.08f), Size(bodyW * 0.22f, bodyH * 0.42f))
                for (bar in 0..2) {
                    val bx = flankX + bodyW * (0.05f + bar * 0.055f)
                    drawLine(Color(0xFFFFF3B0), Offset(bx, cy - bodyH * 0.02f), Offset(bx, cy + bodyH * 0.24f), w * 0.015f, StrokeCap.Round)
                }
            }
        }

        StampMarking.SAPPHIRE_INK_BLOTCHES -> {
            // #11 Blue Poison Dart Frog: irregular fingerprint-like ink-black blotches on electric sapphire!
            val spots = listOf(
                Triple(-0.28f, -0.24f, 0.058f), Triple(0.26f, -0.18f, 0.050f), Triple(-0.36f, 0.04f, 0.048f),
                Triple(0.34f, 0.06f, 0.054f), Triple(-0.08f, -0.36f, 0.036f), Triple(0.12f, -0.28f, 0.034f),
                Triple(-0.20f, 0.22f, 0.040f), Triple(0.22f, 0.24f, 0.036f)
            )
            spots.forEach { (sx, sy, sr) ->
                drawCircle(accent, w * sr, Offset(cx + bodyW * sx, cy + bodyH * sy))
            }
        }

        StampMarking.TRANSLUCENT_GLASS_HEART -> {
            // #12 Crystal Glass Frog: translucent glass ribs + visible beating ruby heart!
            val hx = cx
            val hy = cy + bodyH * 0.14f
            val hr = w * 0.046f
            drawCircle(Color(0x3310B981), w * 0.15f, Offset(hx, hy))
            for (r in -1..1) {
                drawArc(
                    color = Color.White.copy(alpha = 0.55f),
                    startAngle = 200f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(hx - w * 0.13f, hy - h * 0.08f + r * h * 0.035f),
                    size = Size(w * 0.26f, h * 0.06f),
                    style = Stroke(w * 0.009f)
                )
            }
            drawCircle(Color(0xFFE63946), hr, Offset(hx - hr * 0.52f, hy - hr * 0.18f))
            drawCircle(Color(0xFFE63946), hr, Offset(hx + hr * 0.52f, hy - hr * 0.18f))
            val heartPath = Path().apply {
                moveTo(hx - hr * 1.42f, hy + hr * 0.12f)
                lineTo(hx, hy + hr * 1.80f)
                lineTo(hx + hr * 1.42f, hy + hr * 0.12f)
                close()
            }
            drawPath(heartPath, Color(0xFFE63946))
            drawCircle(Color.White.copy(alpha = 0.72f), hr * 0.28f, Offset(hx - hr * 0.58f, hy - hr * 0.30f))
        }

        StampMarking.PARACHUTE_GLIDE_WEBS -> {
            // #16 Wallace's Flying Frog: crisp golden-cream side trim along sleek gliding emerald flanks!
            listOf(-1f, 1f).forEach { dir ->
                val trim = Path().apply {
                    moveTo(cx + dir * bodyW * 0.36f, cy - bodyH * 0.24f)
                    quadraticTo(cx + dir * bodyW * 0.46f, cy + bodyH * 0.06f, cx + dir * bodyW * 0.34f, cy + bodyH * 0.34f)
                }
                drawPath(trim, accent, style = Stroke(w * 0.022f, cap = StrokeCap.Round))
            }
        }

        StampMarking.DEAD_LEAF_HORN_VEINS -> {
            // #17 Malaysian Leaf Frog: crisp fallen-leaf midrib + diagonal veins
            drawLine(accent, Offset(cx, cy - bodyH * 0.44f), Offset(cx, cy + bodyH * 0.36f), w * 0.020f)
            drawLine(accent, Offset(cx - bodyW * 0.38f, cy - bodyH * 0.12f), Offset(cx, cy + bodyH * 0.02f), w * 0.014f)
            drawLine(accent, Offset(cx + bodyW * 0.38f, cy - bodyH * 0.12f), Offset(cx, cy + bodyH * 0.02f), w * 0.014f)
            drawLine(accent, Offset(cx - bodyW * 0.32f, cy + bodyH * 0.10f), Offset(cx, cy + bodyH * 0.22f), w * 0.013f)
            drawLine(accent, Offset(cx + bodyW * 0.32f, cy + bodyH * 0.10f), Offset(cx, cy + bodyH * 0.22f), w * 0.013f)
        }

        StampMarking.STRAWBERRY_BLUE_JEANS -> {
            // #18 Blue-Jeans Strawberry Frog: dark berry seed speckles across glossy crimson body
            listOf(-0.22f to -0.26f, 0.20f to -0.24f, -0.32f to -0.04f, 0.30f to -0.02f, 0f to -0.34f, -0.14f to 0.14f, 0.14f to 0.14f).forEach { (sx, sy) ->
                drawCircle(Color(0xFF4A0E16), w * 0.019f, Offset(cx + bodyW * sx, cy + bodyH * sy))
            }
        }

        StampMarking.GRUMPY_SAND_DUMPLING -> {
            // #20 Desert Rain Frog: textured Namibian sand grains speckled across round dumpling belly
            val grains = listOf(-0.28f to 0.12f, 0.24f to 0.14f, -0.12f to 0.24f, 0.14f to -0.14f, -0.20f to -0.12f, 0.30f to -0.06f, -0.32f to -0.08f)
            grains.forEach { (gx, gy) ->
                drawCircle(accent, w * 0.018f, Offset(cx + bodyW * gx, cy + bodyH * gy))
                drawCircle(bodyLight.copy(alpha = 0.65f), w * 0.011f, Offset(cx + bodyW * gx + w * 0.015f, cy + bodyH * gy + w * 0.010f))
            }
        }

        StampMarking.LICHEN_MOSS_TUBERCLES -> {
            // #21 Vietnamese Mossy Frog: jagged dark-emerald & neon-chartreuse lichen tufts!
            val bumps = listOf(
                -0.34f to -0.22f, 0.32f to -0.20f, -0.38f to 0.06f, 0.36f to 0.08f,
                0f to -0.36f, -0.20f to -0.30f, 0.20f to -0.28f, -0.26f to 0.22f, 0.26f to 0.20f
            )
            bumps.forEach { (bx, by) ->
                val c = Offset(cx + bodyW * bx, cy + bodyH * by)
                drawCircle(accent, w * 0.048f, c)
                drawCircle(Color(0xFF9EF01A).copy(alpha = 0.72f), w * 0.022f, Offset(c.x - w * 0.012f, c.y - w * 0.012f))
            }
        }

        StampMarking.COCOA_SADDLE_CROSS_EYE -> {
            // #22 Amazon Milk Frog: bold cocoa-chocolate saddles on porcelain sky-blue skin
            val saddle1 = Path().apply {
                moveTo(cx - bodyW * 0.48f, cy - bodyH * 0.24f)
                quadraticTo(cx, cy - bodyH * 0.06f, cx + bodyW * 0.48f, cy - bodyH * 0.24f)
                lineTo(cx + bodyW * 0.46f, cy - bodyH * 0.04f)
                quadraticTo(cx, cy + bodyH * 0.10f, cx - bodyW * 0.46f, cy - bodyH * 0.04f)
                close()
            }
            drawPath(saddle1, accent)
            drawOval(accent, Offset(cx - bodyW * 0.38f, cy + bodyH * 0.14f), Size(bodyW * 0.20f, bodyH * 0.16f))
            drawOval(accent, Offset(cx + bodyW * 0.18f, cy + bodyH * 0.14f), Size(bodyW * 0.20f, bodyH * 0.16f))
        }

        StampMarking.HARLEQUIN_NEON_SWIRLS -> {
            // #23 Clown Harlequin Toad: dramatic neon-yellow & coral-red ribbons on jet-black skin
            drawOval(accent, Offset(cx - bodyW * 0.42f, cy - bodyH * 0.30f), Size(bodyW * 0.32f, bodyH * 0.24f))
            drawOval(accent, Offset(cx + bodyW * 0.12f, cy - bodyH * 0.26f), Size(bodyW * 0.30f, bodyH * 0.22f))
            drawOval(belly, Offset(cx - bodyW * 0.32f, cy + bodyH * 0.04f), Size(bodyW * 0.26f, bodyH * 0.24f))
            drawOval(belly, Offset(cx + bodyW * 0.10f, cy + bodyH * 0.06f), Size(bodyW * 0.24f, bodyH * 0.22f))
        }

        StampMarking.UV_FLUORESCENT_SKULL -> {
            // #24 Fluorescent Pumpkin Toadlet: live pulsing electric-cyan UV-glowing bony skull & dorsal spine!
            val uvGlow = 0.65f + 0.35f * sin(pulsePhase * 1.5f)
            // Glowing UV cranial shield
            drawOval(accent.copy(alpha = 0.85f * uvGlow), Offset(cx - bodyW * 0.26f, cy - bodyH * 0.38f), Size(bodyW * 0.52f, bodyH * 0.20f))
            // Glowing UV vertebral plate & ribs!
            drawLine(accent.copy(alpha = 0.90f * uvGlow), Offset(cx, cy - bodyH * 0.22f), Offset(cx, cy + bodyH * 0.26f), w * 0.028f, StrokeCap.Round)
            for (r in 0..2) {
                val ry = cy - bodyH * 0.08f + r * bodyH * 0.13f
                drawLine(accent.copy(alpha = 0.72f * uvGlow), Offset(cx - bodyW * 0.22f, ry), Offset(cx + bodyW * 0.22f, ry), w * 0.014f, StrokeCap.Round)
            }
        }

        StampMarking.BURROW_SNOUT_PLUM -> {
            // #28 Indian Purple Frog: iconic pale pointed pig-like burrowing snout & velvety plum contour
            val snout = Path().apply {
                moveTo(cx - w * 0.065f, cy - bodyH * 0.24f)
                lineTo(cx, cy - bodyH * 0.02f)
                lineTo(cx + w * 0.065f, cy - bodyH * 0.24f)
                close()
            }
            drawPath(snout, belly)
            drawPath(snout, bodyDark, style = Stroke(w * 0.010f))
            drawOval(bodyDark.copy(alpha = 0.35f), Offset(cx - bodyW * 0.44f, cy + bodyH * 0.06f), Size(bodyW * 0.24f, bodyH * 0.24f))
            drawOval(bodyDark.copy(alpha = 0.35f), Offset(cx + bodyW * 0.20f, cy + bodyH * 0.06f), Size(bodyW * 0.24f, bodyH * 0.24f))
        }

        StampMarking.MIDNIGHT_STAR_FLECKS -> {
            // #29 Starry Night Reed Frog: luminous golden-amber star flecks twinkling across midnight-navy skin!
            val stars = listOf(
                -0.28f to -0.24f, 0.26f to -0.22f, -0.34f to 0.04f, 0.32f to 0.08f,
                0f to -0.34f, -0.14f to -0.10f, 0.16f to -0.06f, -0.20f to 0.22f, 0.20f to 0.24f
            )
            stars.forEachIndexed { idx, (sx, sy) ->
                val tw = 0.7f + 0.3f * sin(pulsePhase + idx * 0.9f)
                val c = Offset(cx + bodyW * sx, cy + bodyH * sy)
                drawCircle(accent.copy(alpha = 0.35f * tw), w * 0.036f, c)
                drawCircle(accent.copy(alpha = tw), w * 0.020f, c)
            }
        }

        StampMarking.CLOUD_FOREST_GOLD_GLOW -> {
            // #30 Monteverde Golden Toad: molten metallic gold luster + glowing amber crown shimmer!
            drawOval(
                brush = Brush.radialGradient(listOf(Color(0xFFFFF8DC).copy(alpha = 0.75f), accent.copy(alpha = 0.45f), Color.Transparent), Offset(cx, cy - bodyH * 0.14f), bodyW * 0.46f),
                topLeft = Offset(cx - bodyW * 0.44f, cy - bodyH * 0.40f),
                size = Size(bodyW * 0.88f, bodyH * 0.56f)
            )
            drawStampTinyStar(Offset(cx - bodyW * 0.24f, cy - bodyH * 0.18f), w * 0.028f, Color(0xFFFFF8DC))
            drawStampTinyStar(Offset(cx + bodyW * 0.22f, cy + bodyH * 0.08f), w * 0.024f, Color(0xFFFFF8DC))
        }

        StampMarking.AURORA_PRISM_WINGS -> {
            // #33 Aurora Prism Glass Frog: live iridescent prism wave + glowing crystal diamond heart!
            val shift = sin(pulsePhase) * bodyW * 0.16f
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0x6680FFDB), Color(0x77A78BFA), Color(0x66FF85A2), Color(0x6648CAE4)),
                    start = Offset(cx - bodyW * 0.45f + shift, cy - bodyH * 0.32f),
                    end = Offset(cx + bodyW * 0.45f + shift, cy + bodyH * 0.32f)
                ),
                topLeft = Offset(cx - bodyW * 0.48f, cy - bodyH * 0.38f),
                size = Size(bodyW * 0.96f, bodyH * 0.72f)
            )
            // Faceted glowing prism diamond heart inside chest!
            val hy = cy + bodyH * 0.14f
            val hr = w * (0.056f + 0.008f * sin(pulsePhase * 2f))
            val diamond = Path().apply {
                moveTo(cx, hy - hr)
                lineTo(cx + hr * 0.8f, hy)
                lineTo(cx, hy + hr)
                lineTo(cx - hr * 0.8f, hy)
                close()
            }
            drawPath(diamond, Color(0xFFFF85A2))
            drawPath(diamond, Color.White, style = Stroke(w * 0.010f))
        }

        StampMarking.NATTERJACK_GOLD_STRIPE -> {
            // #10 Natterjack Toad: iconic bright sulphur-yellow central dorsal racing stripe + olive-bronze coastal mottling!
            listOf(-0.30f to -0.18f, 0.30f to -0.16f, -0.34f to 0.10f, 0.32f to 0.12f, -0.22f to 0.24f, 0.22f to 0.24f).forEach { (wx, wy) ->
                val c = Offset(cx + bodyW * wx, cy + bodyH * wy)
                drawCircle(bodyDark.copy(alpha = 0.65f), w * 0.036f, c)
                drawCircle(Color(0xFFC98A42).copy(alpha = 0.65f), w * 0.018f, Offset(c.x - w * 0.006f, c.y - w * 0.006f))
            }
            // Signature bright yellow midline dorsal stripe from brow down back
            drawLine(
                color = accent,
                start = Offset(cx, cy - bodyH * 0.46f),
                end = Offset(cx, cy + bodyH * 0.38f),
                strokeWidth = w * 0.034f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFFFFF8DC).copy(alpha = 0.72f),
                start = Offset(cx, cy - bodyH * 0.44f),
                end = Offset(cx, cy + bodyH * 0.32f),
                strokeWidth = w * 0.012f,
                cap = StrokeCap.Round
            )
        }

        StampMarking.MOONSTONE_CRESCENT_SIGIL -> {
            // #37 Moonstone Tree Frog: luminous opalescent sheen + glowing silver-cyan crescent moon sigil!
            val glow = 0.75f + 0.25f * sin(pulsePhase * 1.5f)
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFE0FBFC).copy(alpha = 0.55f * glow), accent.copy(alpha = 0.28f), Color.Transparent),
                    center = Offset(cx, cy - bodyH * 0.10f),
                    radius = bodyW * 0.46f
                ),
                topLeft = Offset(cx - bodyW * 0.44f, cy - bodyH * 0.40f),
                size = Size(bodyW * 0.88f, bodyH * 0.68f)
            )
            // Glowing crescent moon sigil on upper torso
            val moonCenter = Offset(cx, cy - bodyH * 0.16f)
            drawCircle(Color(0xFFFFF8DC).copy(alpha = 0.92f * glow), w * 0.072f, moonCenter)
            drawCircle(body, w * 0.058f, Offset(moonCenter.x + w * 0.030f, moonCenter.y - w * 0.018f))
            // Pearl dew stars on flanks
            listOf(-0.28f to 0.08f, 0.28f to 0.08f, 0f to 0.20f).forEach { (sx, sy) ->
                drawStampTinyStar(Offset(cx + bodyW * sx, cy + bodyH * sy), w * 0.026f * glow, Color(0xFFE0FBFC))
            }
        }

        StampMarking.ECLIPSE_CORONA_RINGS -> {
            // #39 Solar Eclipse Toad: glowing golden corona rings etched over obsidian velvet skin!
            val glow = 0.78f + 0.22f * sin(pulsePhase * 1.8f)
            // Central solar eclipse ring on chest/back
            drawCircle(accent.copy(alpha = 0.30f * glow), w * 0.115f, Offset(cx, cy + bodyH * 0.04f))
            drawCircle(accent.copy(alpha = 0.95f * glow), w * 0.082f, Offset(cx, cy + bodyH * 0.04f), style = Stroke(w * 0.018f))
            drawCircle(Color(0xFF0E0B14), w * 0.064f, Offset(cx, cy + bodyH * 0.04f))
            // Twin golden shoulder corona rings + diamond flare
            listOf(-1f, 1f).forEach { dir ->
                val sc = Offset(cx + dir * bodyW * 0.30f, cy - bodyH * 0.12f)
                drawCircle(accent.copy(alpha = 0.85f * glow), w * 0.042f, sc, style = Stroke(w * 0.013f))
                drawCircle(Color(0xFFFFF8DC), w * 0.014f, Offset(sc.x + dir * w * 0.024f, sc.y - w * 0.024f))
            }
            // Diamond-ring crown spark between eyes
            drawStampTinyStar(Offset(cx, cy - bodyH * 0.32f), w * 0.034f * glow, Color(0xFFFFF8DC))
        }

        StampMarking.ASTRAL_EMPEROR_CROWN -> {
            // #40 Sovereign Astral Lotus Emperor: regal emerald-and-gold filigree medallions on flanks!
            listOf(-1f, 1f).forEach { dir ->
                val fx = cx + dir * bodyW * 0.28f
                val fy = cy + bodyH * 0.08f
                drawCircle(accent.copy(alpha = 0.82f), w * 0.048f, Offset(fx, fy), style = Stroke(w * 0.014f))
                drawStampTinyStar(Offset(fx, fy), w * 0.032f, Color(0xFFFFF8DC))
            }
            drawStampTinyStar(Offset(cx, cy + bodyH * 0.22f), w * 0.036f, Color(0xFF80FFDB))
        }

        else -> Unit
    }
}

internal fun DrawScope.drawStampTinyStar(center: Offset, r: Float, color: Color) {
    val path = Path().apply {
        for (i in 0 until 10) {
            val angle = (-90.0 + i * 36.0) * PI / 180.0
            val rad = if (i % 2 == 0) r else r * 0.44f
            val px = center.x + (cos(angle) * rad).toFloat()
            val py = center.y + (sin(angle) * rad).toFloat()
            if (i == 0) moveTo(px, py) else lineTo(px, py)
        }
        close()
    }
    drawPath(path, color)
}
