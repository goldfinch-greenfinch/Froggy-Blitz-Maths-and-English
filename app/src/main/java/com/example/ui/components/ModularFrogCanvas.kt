package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
import androidx.compose.ui.graphics.lerp
import com.example.domain.frog.AccessoryCategory
import com.example.domain.frog.EquippedAccessories
import com.example.domain.frog.FrogAppearance
import com.example.domain.frog.FrogBodyStyle
import com.example.domain.frog.FrogHeadStyle
import com.example.domain.frog.FrogLegStyle
import com.example.domain.frog.FrogPattern
import com.example.domain.frog.FrogTexture
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Renders a detailed, richly shaded, and living modular frog character from any combination of:
 * Head, Body, Legs, Colour Palette, Texture (including 3D Bumpy Toad, Scales, Plush, Glossy,
 * Stardust, Crystal), Pattern, and Equipped Accessories.
 *
 * Uses strict shared anatomical anchor seams + hierarchical skeletal transforms (feet-pivoted
 * squash-and-stretch breathing & hop, neck-pivoted head tilt carrying eyewear & headgear)
 * so every combination stays tightly aligned and expressive.
 */
@Composable
fun ModularFrogCanvas(
    appearance: FrogAppearance,
    equipped: EquippedAccessories = EquippedAccessories.EMPTY,
    modifier: Modifier = Modifier,
    showLilyPad: Boolean = true,
    animateIdle: Boolean = false,
    hopTrigger: Int = 0
) {
    val anim = rememberFrogAnimationState(
        animateIdle = animateIdle,
        reactionKey = Triple(appearance, equipped, hopTrigger)
    )

    Canvas(modifier = modifier) {
        val s = min(size.width, size.height)
        val ox = (size.width - s) / 2f
        val oy = (size.height - s) / 2f + 0.036f * s
        val cx = ox + 0.50f * s
        val totalBobFrac = anim.bobOffsetFrac + anim.equipBounceY
        val dy = totalBobFrac * s

        val skin = Color(appearance.color.skinHex)
        val skinDark = Color(appearance.color.skinDarkHex)
        val skinLight = lerp(skin, Color.White, 0.32f)
        val belly = Color(appearance.color.bellyHex)
        val bellyWarm = lerp(belly, skin, 0.14f)
        val cheek = Color(appearance.color.cheekHex)
        val iris = Color(appearance.color.eyeIrisHex)
        val patColor = Color(appearance.color.patternHex)
        val ink = Color(0xFF16241D)

        // Exact anatomical anchors per head style — headTopY rests cleanly atop the eye domes so headgear never covers eyeballs
        val eyeYNorm = when (appearance.head) {
            FrogHeadStyle.BIG_EYED_TREE -> 0.295f
            FrogHeadStyle.ROUND_RAIN -> 0.375f
            FrogHeadStyle.SLEEPY_CHILL -> 0.325f
            FrogHeadStyle.HORNED_PACMAN -> 0.325f
            else -> 0.315f
        }
        val eyeSpreadNorm = when (appearance.head) {
            FrogHeadStyle.ROUND_RAIN -> 0.115f
            FrogHeadStyle.BIG_EYED_TREE -> 0.145f
            else -> 0.138f
        }
        val headTopYNorm = when (appearance.head) {
            FrogHeadStyle.BIG_EYED_TREE -> 0.196f
            FrogHeadStyle.HORNED_PACMAN -> 0.236f
            FrogHeadStyle.SLEEPY_CHILL -> 0.236f
            FrogHeadStyle.ROUND_RAIN -> 0.286f
            else -> 0.226f
        }

        val anchors = FrogAnchors(
            ox = ox,
            oy = oy + dy,
            s = s,
            headTopY = oy + dy + headTopYNorm * s,
            eyeY = oy + dy + eyeYNorm * s,
            eyeSpreadX = eyeSpreadNorm * s,
            neckY = oy + dy + 0.515f * s,
            backCenterY = oy + dy + 0.635f * s,
            heldHandX = ox + 0.72f * s,
            heldHandY = oy + dy + 0.76f * s
        )

        // 1. Living Pond Lily Pad & Animated Ripples (anchored to ground plane)
        if (showLilyPad) {
            drawDetailedLilyPad(ox, oy, s, totalBobFrac, anim)
        }

        // Hierarchical frog rig pivoted cleanly at the lily-pad feet contact plane
        val footPivot = Offset(cx, oy + 0.835f * s)
        val rigScaleX = anim.equipScale * anim.breathScaleX
        val rigScaleY = anim.equipScale * anim.breathScaleY

        scale(scaleX = rigScaleX, scaleY = rigScaleY, pivot = footPivot) {
            // 2. Back Equipment (animated wings, billowing cape, jetpack flames, backpack)
            drawFrogAccessory(equipped.accessoryIdFor(AccessoryCategory.BACK), anchors, anim)

            // 3. Optional Swishing Tadpole Tail peeking behind body
            if (appearance.body == FrogBodyStyle.TINY_TADPOLE) {
                drawDetailedTadpoleTail(ox, oy + dy, s, skin, skinLight, skinDark, anim)
            }

            // 4. Back Haunches & Hind Feet with volumetric shading & matching texture detail
            drawDetailedBackLegs(
                ox = ox,
                oy = oy + dy,
                s = s,
                style = appearance.legs,
                texture = appearance.texture,
                skin = skin,
                skinLight = skinLight,
                skinDark = skinDark,
                belly = belly
            )

            // 5. Torso / Body: outer tactile texture silhouette -> volumetric gradient -> belly -> vocal sac -> pattern -> inner texture
            val bodyRect = bodyBoundsFor(ox, oy + dy, s, appearance.body)
            val bodyPath = buildDetailedBodyPath(ox, oy + dy, s, appearance.body)

            drawOuterTextureSilhouette(
                texture = appearance.texture,
                region = bodyRect,
                s = s,
                skin = skin,
                skinDark = skinDark,
                isBody = true
            )

            // Volumetric 3D body gradient fill
            drawPath(
                path = bodyPath,
                brush = Brush.radialGradient(
                    colors = listOf(skinLight, skin, skinDark),
                    center = Offset(cx - 0.08f * s, oy + dy + 0.56f * s),
                    radius = 0.36f * s
                )
            )

            clipPath(bodyPath) {
                drawDetailedBodyBelly(ox, oy + dy, s, appearance.body, belly, bellyWarm, skinDark, anim)
                drawPatternOnRegion(
                    pattern = appearance.pattern,
                    region = bodyRect,
                    s = s,
                    patColor = patColor,
                    cheek = cheek,
                    isBody = true,
                    anim = anim
                )
                drawTextureOnRegion(
                    texture = appearance.texture,
                    region = bodyRect,
                    s = s,
                    skin = skin,
                    skinDark = skinDark,
                    isBody = true,
                    anim = anim
                )
                // Soft ambient shadow cast by the head onto the upper chest
                drawOval(
                    color = skinDark.copy(alpha = 0.28f),
                    topLeft = Offset(cx - 0.21f * s, oy + dy + 0.47f * s),
                    size = Size(0.42f * s, 0.095f * s)
                )
            }
            drawPath(bodyPath, skinDark, style = Stroke(s * 0.017f, join = StrokeJoin.Round))

            // 6. Front Arms / Articulated Hands overlapping lower torso cleanly
            drawDetailedFrontHands(ox, oy + dy, s, appearance.legs, skin, skinLight, skinDark, belly)

            // 7. Neckwear Accessory seated cleanly on the neck collar seam
            drawFrogAccessory(equipped.accessoryIdFor(AccessoryCategory.NECKWEAR), anchors, anim)

            // 8-10. Head + Eyewear + Headgear grouped inside subtle living head tilt around neck pivot!
            rotate(degrees = anim.headTiltDeg, pivot = Offset(cx, anchors.neckY)) {
                drawDetailedHead(
                    ox = ox,
                    oy = oy + dy,
                    s = s,
                    style = appearance.head,
                    skin = skin,
                    skinLight = skinLight,
                    skinDark = skinDark,
                    belly = belly,
                    cheek = cheek,
                    iris = iris,
                    patColor = patColor,
                    ink = ink,
                    pattern = appearance.pattern,
                    texture = appearance.texture,
                    eyeY = anchors.eyeY,
                    eyeSpreadX = anchors.eyeSpreadX,
                    anim = anim
                )

                // Eyewear snapped tightly onto eye anchors
                drawFrogAccessory(equipped.accessoryIdFor(AccessoryCategory.EYEWEAR), anchors, anim)

                // Headgear snapped cleanly onto crown anchor
                drawFrogAccessory(equipped.accessoryIdFor(AccessoryCategory.HEADGEAR), anchors, anim)
            }

            // 11. Held Item Accessory snapped neatly to the front hand
            drawFrogAccessory(equipped.accessoryIdFor(AccessoryCategory.HELD), anchors, anim)
        }

        // 12. Joyful Equip / Customization Sparkle Burst Ring
        if (anim.equipSparkle > 0f && anim.equipSparkle < 1f) {
            drawEquipSparkleBurst(cx, oy + 0.54f * s, s, anim.equipSparkle)
        }
    }
}

private fun DrawScope.drawDetailedLilyPad(
    ox: Float,
    oy: Float,
    s: Float,
    bobFrac: Float,
    anim: FrogAnimationState
) {
    val cx = ox + 0.50f * s
    val padY = oy + 0.845f * s

    // Gently expanding pond water ripple rings
    if (anim.isAnimated) {
        val r1 = anim.ripplePhase
        val r2 = (anim.ripplePhase + 0.5f) % 1f
        listOf(r1, r2).forEach { p ->
            val rx = (0.39f + p * 0.085f) * s
            val ry = (0.072f + p * 0.025f) * s
            val alpha = (1f - p) * 0.24f
            drawOval(
                color = Color(0xFF38BDF8).copy(alpha = alpha),
                topLeft = Offset(cx - rx, padY - ry + 0.012f * s),
                size = Size(rx * 2f, ry * 2f),
                style = Stroke(width = s * 0.008f)
            )
        }
    }

    // Soft water reflection shadow
    drawOval(
        color = Color(0xFF0A6847).copy(alpha = 0.22f),
        topLeft = Offset(cx - 0.42f * s, padY - 0.055f * s),
        size = Size(0.84f * s, 0.165f * s)
    )

    // Lily pad main leaf with classic V-notch & warm sunlit gradient
    val padRect = Rect(cx - 0.39f * s, padY - 0.070f * s, cx + 0.39f * s, padY + 0.080f * s)
    val padPath = Path().apply {
        addOval(padRect)
    }
    drawPath(
        path = padPath,
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF52D17A), Color(0xFF289D4E), Color(0xFF166934)),
            center = Offset(cx - 0.10f * s, padY - 0.02f * s),
            radius = 0.44f * s
        )
    )

    // Subtle radial leaf veins
    clipPath(padPath) {
        val veinColor = Color(0xFF86EFAC).copy(alpha = 0.42f)
        val center = Offset(cx - 0.02f * s, padY + 0.005f * s)
        listOf(-155.0, -120.0, -40.0, 25.0, 75.0, 145.0).forEach { deg ->
            val rad = deg * PI / 180.0
            val end = Offset(
                center.x + (cos(rad) * 0.34f * s).toFloat(),
                center.y + (sin(rad) * 0.065f * s).toFloat()
            )
            drawLine(veinColor, center, end, strokeWidth = s * 0.007f, cap = StrokeCap.Round)
        }
        // Classic lily pad V-notch on bottom-right edge
        val notch = Path().apply {
            moveTo(cx + 0.17f * s, padY + 0.008f * s)
            lineTo(cx + 0.40f * s, padY - 0.015f * s)
            lineTo(cx + 0.36f * s, padY + 0.055f * s)
            close()
        }
        drawPath(notch, Color(0xFF0E7C52).copy(alpha = 0.48f))
    }

    drawOval(
        color = Color(0xFF14532D).copy(alpha = 0.65f),
        topLeft = padRect.topLeft,
        size = padRect.size,
        style = Stroke(width = s * 0.012f)
    )

    // Tiny cute floating pink lotus bud perched on the left lily pad edge
    val budX = cx - 0.30f * s
    val budY = padY - 0.006f * s
    val petal = Path().apply {
        moveTo(budX, budY - 0.036f * s)
        quadraticTo(budX - 0.032f * s, budY - 0.005f * s, budX, budY + 0.012f * s)
        quadraticTo(budX + 0.032f * s, budY - 0.005f * s, budX, budY - 0.036f * s)
        close()
    }
    drawOval(Color(0xFFF472B6), Offset(budX - 0.034f * s, budY - 0.016f * s), Size(0.036f * s, 0.024f * s))
    drawOval(Color(0xFFF472B6), Offset(budX - 0.002f * s, budY - 0.016f * s), Size(0.036f * s, 0.024f * s))
    drawPath(petal, Color(0xFFFBCFE8))
    drawPath(petal, Color(0xFFDB2777).copy(alpha = 0.65f), style = Stroke(s * 0.007f))

    // Dynamic ground contact shadow directly under frog (shrinks softly as frog hops up!)
    val liftFactor = (1f + bobFrac * 3.5f).coerceIn(0.68f, 1.05f)
    drawOval(
        color = Color(0xFF072F1C).copy(alpha = 0.24f * liftFactor),
        topLeft = Offset(cx - 0.26f * s * liftFactor, padY - 0.032f * s),
        size = Size(0.52f * s * liftFactor, 0.072f * s * liftFactor)
    )
}

private fun DrawScope.drawDetailedTadpoleTail(
    ox: Float,
    oy: Float,
    s: Float,
    skin: Color,
    skinLight: Color,
    skinDark: Color,
    anim: FrogAnimationState
) {
    val root = Offset(ox + 0.65f * s, oy + 0.72f * s)
    rotate(degrees = anim.tailWagDeg, pivot = root) {
        // Translucent outer swimming fin membrane
        val fin = Path().apply {
            moveTo(ox + 0.64f * s, oy + 0.74f * s)
            cubicTo(ox + 0.88f * s, oy + 0.80f * s, ox + 0.93f * s, oy + 0.61f * s, ox + 0.84f * s, oy + 0.56f * s)
            cubicTo(ox + 0.79f * s, oy + 0.65f * s, ox + 0.73f * s, oy + 0.64f * s, ox + 0.64f * s, oy + 0.66f * s)
            close()
        }
        drawPath(fin, skinLight.copy(alpha = 0.55f))
        drawPath(fin, skinDark.copy(alpha = 0.65f), style = Stroke(s * 0.011f, join = StrokeJoin.Round))

        // Muscular inner tail core
        val core = Path().apply {
            moveTo(ox + 0.64f * s, oy + 0.725f * s)
            quadraticTo(ox + 0.83f * s, oy + 0.73f * s, ox + 0.84f * s, oy + 0.605f * s)
            quadraticTo(ox + 0.77f * s, oy + 0.685f * s, ox + 0.65f * s, oy + 0.68f * s)
            close()
        }
        drawPath(
            path = core,
            brush = Brush.linearGradient(
                colors = listOf(skin, skinLight),
                start = root,
                end = Offset(ox + 0.84f * s, oy + 0.60f * s)
            )
        )
        drawPath(core, skinDark, style = Stroke(s * 0.012f, join = StrokeJoin.Round))
    }
}

private fun DrawScope.drawDetailedBackLegs(
    ox: Float,
    oy: Float,
    s: Float,
    style: FrogLegStyle,
    texture: FrogTexture,
    skin: Color,
    skinLight: Color,
    skinDark: Color,
    belly: Color
) {
    val cx = ox + 0.50f * s
    val strokeW = s * 0.016f

    fun DrawScope.drawHaunch(hx: Float, hy: Float, w: Float, h: Float, dir: Float) {
        val rect = Rect(hx - w / 2f, hy - h / 2f, hx + w / 2f, hy + h / 2f)
        val haunchPath = Path().apply { addOval(rect) }
        drawPath(
            path = haunchPath,
            brush = Brush.radialGradient(
                colors = listOf(skinLight, skin, skinDark),
                center = Offset(hx - dir * w * 0.12f, hy - h * 0.22f),
                radius = w * 0.78f
            )
        )
        // Carry tactile bumps or gloss onto hind haunches too!
        if (texture == FrogTexture.BUMPY) {
            drawRaisedToadBump(
                center = Offset(hx + dir * w * 0.24f, hy - h * 0.14f),
                radius = 0.020f * s,
                skin = skin,
                skinLight = skinLight,
                skinDark = skinDark,
                strokeW = s * 0.007f
            )
            drawRaisedToadBump(
                center = Offset(hx + dir * w * 0.30f, hy + h * 0.12f),
                radius = 0.016f * s,
                skin = skin,
                skinLight = skinLight,
                skinDark = skinDark,
                strokeW = s * 0.007f
            )
        } else if (texture == FrogTexture.GLOSSY) {
            drawOval(
                color = Color.White.copy(alpha = 0.42f),
                topLeft = Offset(hx - w * 0.18f, hy - h * 0.34f),
                size = Size(w * 0.34f, h * 0.20f)
            )
        }
        // Subtle knee-fold crease line
        drawArc(
            color = skinDark.copy(alpha = 0.45f),
            startAngle = if (dir > 0) 210f else -30f,
            sweepAngle = 70f,
            useCenter = false,
            topLeft = Offset(hx - w * 0.34f, hy - h * 0.26f),
            size = Size(w * 0.68f, h * 0.64f),
            style = Stroke(s * 0.010f, cap = StrokeCap.Round)
        )
        drawOval(skinDark, rect.topLeft, rect.size, style = Stroke(strokeW))
    }

    when (style) {
        FrogLegStyle.CLASSIC_WEBBED -> {
            listOf(-1f, 1f).forEach { dir ->
                val hx = cx + dir * 0.215f * s
                val hy = oy + 0.73f * s
                drawHaunch(hx, hy, 0.215f * s, 0.168f * s, dir)

                // Webbed membrane + 3 sculpted toes with specular tips
                val footX = cx + dir * 0.268f * s
                val footY = oy + 0.822f * s
                val web = Path().apply {
                    moveTo(footX - dir * 0.055f * s, footY)
                    lineTo(footX + dir * 0.075f * s, footY - 0.022f * s)
                    quadraticTo(footX + dir * 0.068f * s, footY + 0.018f * s, footX + dir * 0.042f * s, footY + 0.022f * s)
                    quadraticTo(footX + dir * 0.010f * s, footY + 0.028f * s, footX - dir * 0.020f * s, footY + 0.024f * s)
                    close()
                }
                drawPath(web, lerp(skin, belly, 0.30f))
                drawPath(web, skinDark, style = Stroke(strokeW * 0.85f, join = StrokeJoin.Round))

                val toes = listOf(
                    Offset(footX + dir * 0.072f * s, footY - 0.014f * s) to 0.024f * s,
                    Offset(footX + dir * 0.038f * s, footY + 0.012f * s) to 0.025f * s,
                    Offset(footX - dir * 0.004f * s, footY + 0.019f * s) to 0.023f * s
                )
                toes.forEach { (pt, r) ->
                    drawCircle(skin, r, pt)
                    drawCircle(skinLight.copy(alpha = 0.7f), r * 0.42f, Offset(pt.x - r * 0.22f, pt.y - r * 0.25f))
                    drawCircle(skinDark, r, pt, style = Stroke(strokeW * 0.72f))
                }
            }
        }

        FrogLegStyle.TREE_SUCKER -> {
            val padColor = Color(0xFFFF9F43)
            val padLight = Color(0xFFFFD399)
            val padDark = Color(0xFFC2590A)
            listOf(-1f, 1f).forEach { dir ->
                val leg = Path().apply {
                    moveTo(cx + dir * 0.14f * s, oy + 0.69f * s)
                    quadraticTo(cx + dir * 0.35f * s, oy + 0.61f * s, cx + dir * 0.295f * s, oy + 0.79f * s)
                    lineTo(cx + dir * 0.22f * s, oy + 0.815f * s)
                    quadraticTo(cx + dir * 0.245f * s, oy + 0.71f * s, cx + dir * 0.12f * s, oy + 0.755f * s)
                    close()
                }
                drawPath(
                    path = leg,
                    brush = Brush.linearGradient(
                        colors = listOf(skinLight, skin, skinDark),
                        start = Offset(cx + dir * 0.20f * s, oy + 0.62f * s),
                        end = Offset(cx + dir * 0.28f * s, oy + 0.82f * s)
                    )
                )
                drawPath(leg, skinDark, style = Stroke(strokeW, join = StrokeJoin.Round))

                val fx = cx + dir * 0.27f * s
                val fy = oy + 0.82f * s
                val pads = listOf(
                    Offset(fx + dir * 0.065f * s, fy - 0.010f * s) to 0.029f * s,
                    Offset(fx + dir * 0.026f * s, fy + 0.017f * s) to 0.029f * s,
                    Offset(fx - dir * 0.020f * s, fy + 0.020f * s) to 0.027f * s
                )
                pads.forEach { (pt, r) ->
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(padLight, padColor, padDark),
                            center = Offset(pt.x - r * 0.25f, pt.y - r * 0.28f),
                            radius = r * 1.3f
                        ),
                        radius = r,
                        center = pt
                    )
                    drawCircle(Color.White.copy(alpha = 0.72f), r * 0.30f, Offset(pt.x - r * 0.26f, pt.y - r * 0.28f))
                    drawCircle(padDark, r, pt, style = Stroke(strokeW * 0.65f))
                }
            }
        }

        FrogLegStyle.CHUBBY_STUBBY -> {
            listOf(-1f, 1f).forEach { dir ->
                val hx = cx + dir * 0.20f * s
                val hy = oy + 0.76f * s
                drawHaunch(hx, hy, 0.195f * s, 0.135f * s, dir)
                // Adorable tucked stubby paw bean
                val px = hx + dir * 0.055f * s
                val py = hy + 0.028f * s
                drawCircle(belly, 0.026f * s, Offset(px, py))
                drawCircle(Color.White.copy(alpha = 0.6f), 0.010f * s, Offset(px - 0.006f * s, py - 0.008f * s))
                drawCircle(skinDark.copy(alpha = 0.55f), 0.026f * s, Offset(px, py), style = Stroke(strokeW * 0.6f))
            }
        }

        FrogLegStyle.SPRINGY_LONG -> {
            listOf(-1f, 1f).forEach { dir ->
                val knee = Offset(cx + dir * 0.35f * s, oy + 0.61f * s)
                val hip = Offset(cx + dir * 0.14f * s, oy + 0.72f * s)
                val ankle = Offset(cx + dir * 0.24f * s, oy + 0.81f * s)

                drawLine(skinDark, hip, knee, 0.094f * s, cap = StrokeCap.Round)
                drawLine(skin, hip, knee, 0.066f * s, cap = StrokeCap.Round)
                drawLine(skinLight.copy(alpha = 0.55f), Offset(hip.x, hip.y - 0.012f * s), Offset(knee.x, knee.y - 0.012f * s), 0.020f * s, cap = StrokeCap.Round)

                drawLine(skinDark, knee, ankle, 0.076f * s, cap = StrokeCap.Round)
                drawLine(skin, knee, ankle, 0.050f * s, cap = StrokeCap.Round)

                val footLeft = if (dir > 0) ankle.x - 0.02f * s else ankle.x - 0.13f * s
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(skinLight, skin)),
                    topLeft = Offset(footLeft, oy + 0.798f * s),
                    size = Size(0.15f * s, 0.050f * s),
                    cornerRadius = CornerRadius(0.025f * s)
                )
                drawRoundRect(
                    color = skinDark,
                    topLeft = Offset(footLeft, oy + 0.798f * s),
                    size = Size(0.15f * s, 0.050f * s),
                    cornerRadius = CornerRadius(0.025f * s),
                    style = Stroke(strokeW)
                )
            }
        }

        FrogLegStyle.FINNED_SWIMMER -> {
            val finLight = Color(0xFF7DD3FC)
            val finMid = Color(0xFF38BDF8)
            val finDark = Color(0xFF0369A1)
            listOf(-1f, 1f).forEach { dir ->
                val hx = cx + dir * 0.205f * s
                val hy = oy + 0.74f * s
                drawHaunch(hx, hy, 0.20f * s, 0.152f * s, dir)

                val paddle = Path().apply {
                    moveTo(cx + dir * 0.21f * s, oy + 0.79f * s)
                    lineTo(cx + dir * 0.40f * s, oy + 0.775f * s)
                    quadraticTo(cx + dir * 0.39f * s, oy + 0.855f * s, cx + dir * 0.23f * s, oy + 0.858f * s)
                    close()
                }
                drawPath(
                    path = paddle,
                    brush = Brush.linearGradient(
                        colors = listOf(finLight, finMid),
                        start = Offset(cx + dir * 0.22f * s, oy + 0.78f * s),
                        end = Offset(cx + dir * 0.38f * s, oy + 0.86f * s)
                    )
                )
                // Aquatic fin rays
                drawLine(finDark.copy(alpha = 0.45f), Offset(cx + dir * 0.23f * s, oy + 0.815f * s), Offset(cx + dir * 0.38f * s, oy + 0.80f * s), s * 0.008f, StrokeCap.Round)
                drawLine(finDark.copy(alpha = 0.45f), Offset(cx + dir * 0.23f * s, oy + 0.832f * s), Offset(cx + dir * 0.35f * s, oy + 0.838f * s), s * 0.008f, StrokeCap.Round)
                drawPath(paddle, finDark, style = Stroke(strokeW, join = StrokeJoin.Round))
            }
        }

        FrogLegStyle.ROYAL_BOOTED -> {
            val goldLight = Color(0xFFFFEE99)
            val gold = Color(0xFFFFC32B)
            val goldDark = Color(0xFFA36B00)
            listOf(-1f, 1f).forEach { dir ->
                val hx = cx + dir * 0.21f * s
                val hy = oy + 0.73f * s
                drawHaunch(hx, hy, 0.21f * s, 0.162f * s, dir)

                // Ornate golden curled boot with ruby stud
                val fx = cx + dir * 0.265f * s
                val fy = oy + 0.816f * s
                val bootRect = Rect(fx - 0.078f * s, fy - 0.034f * s, fx + 0.078f * s, fy + 0.034f * s)
                drawOval(
                    brush = Brush.verticalGradient(listOf(goldLight, gold, goldDark), startY = bootRect.top, endY = bootRect.bottom),
                    topLeft = bootRect.topLeft,
                    size = bootRect.size
                )
                drawOval(goldDark, bootRect.topLeft, bootRect.size, style = Stroke(strokeW))
                // Curled royal toe tip
                val tip = Offset(fx + dir * 0.072f * s, fy - 0.024f * s)
                drawCircle(gold, 0.024f * s, tip)
                drawCircle(Color.White.copy(alpha = 0.75f), 0.008f * s, Offset(tip.x - 0.006f * s, tip.y - 0.007f * s))
                drawCircle(goldDark, 0.024f * s, tip, style = Stroke(strokeW * 0.7f))
                // Tiny ruby boot jewel
                drawCircle(Color(0xFFE63946), 0.013f * s, Offset(fx, fy))
            }
        }
    }
}

private fun DrawScope.drawDetailedFrontHands(
    ox: Float,
    oy: Float,
    s: Float,
    style: FrogLegStyle,
    skin: Color,
    skinLight: Color,
    skinDark: Color,
    belly: Color
) {
    val cx = ox + 0.50f * s
    val strokeW = s * 0.015f
    val padColor = when (style) {
        FrogLegStyle.TREE_SUCKER -> Color(0xFFFF9F43)
        FrogLegStyle.ROYAL_BOOTED -> Color(0xFFFFC32B)
        FrogLegStyle.FINNED_SWIMMER -> Color(0xFF38BDF8)
        else -> skin
    }
    val padHighlight = lerp(padColor, Color.White, 0.45f)

    listOf(-1f, 1f).forEach { dir ->
        val shoulder = Offset(cx + dir * 0.145f * s, oy + 0.638f * s)
        val elbow = Offset(cx + dir * 0.155f * s, oy + 0.720f * s)
        val wrist = Offset(cx + dir * 0.118f * s, oy + 0.790f * s)

        // Articulated bent arm path with subtle highlight
        val armPath = Path().apply {
            moveTo(shoulder.x, shoulder.y)
            quadraticTo(elbow.x, elbow.y, wrist.x, wrist.y)
        }
        drawPath(armPath, skinDark, style = Stroke(0.072f * s, cap = StrokeCap.Round))
        drawPath(armPath, skin, style = Stroke(0.048f * s, cap = StrokeCap.Round))
        drawPath(armPath, skinLight.copy(alpha = 0.45f), style = Stroke(0.018f * s, cap = StrokeCap.Round))

        // Detailed 3-fingered hand with specular dots
        val hx = wrist.x
        val hy = oy + 0.815f * s
        val fingers = listOf(
            Offset(hx - 0.025f * s, hy) to 0.023f * s,
            Offset(hx, hy + 0.008f * s) to 0.026f * s,
            Offset(hx + 0.025f * s, hy) to 0.023f * s
        )
        fingers.forEach { (pt, r) ->
            drawCircle(padColor, r, pt)
            drawCircle(padHighlight.copy(alpha = 0.75f), r * 0.36f, Offset(pt.x - r * 0.25f, pt.y - r * 0.25f))
            drawCircle(skinDark, r, pt, style = Stroke(strokeW * 0.72f))
        }
        if (style == FrogLegStyle.CHUBBY_STUBBY) {
            drawCircle(belly, 0.016f * s, Offset(hx, hy))
        }
    }
}

private fun bodyBoundsFor(ox: Float, oy: Float, s: Float, style: FrogBodyStyle): Rect {
    val cx = ox + 0.50f * s
    return when (style) {
        FrogBodyStyle.PLUMP_PEAR -> Rect(cx - 0.225f * s, oy + 0.488f * s, cx + 0.225f * s, oy + 0.828f * s)
        FrogBodyStyle.ROUND_CHUBBY -> Rect(cx - 0.260f * s, oy + 0.482f * s, cx + 0.260f * s, oy + 0.836f * s)
        FrogBodyStyle.SLEEK_ATHLETIC -> Rect(cx - 0.185f * s, oy + 0.488f * s, cx + 0.185f * s, oy + 0.818f * s)
        FrogBodyStyle.WIDE_BULLFROG -> Rect(cx - 0.270f * s, oy + 0.492f * s, cx + 0.270f * s, oy + 0.828f * s)
        FrogBodyStyle.TINY_TADPOLE -> Rect(cx - 0.180f * s, oy + 0.498f * s, cx + 0.180f * s, oy + 0.804f * s)
        FrogBodyStyle.ROYAL_PUFF -> Rect(cx - 0.235f * s, oy + 0.484f * s, cx + 0.235f * s, oy + 0.832f * s)
    }
}

private fun buildDetailedBodyPath(ox: Float, oy: Float, s: Float, style: FrogBodyStyle): Path {
    val cx = ox + 0.50f * s
    val r = bodyBoundsFor(ox, oy, s, style)
    return when (style) {
        FrogBodyStyle.PLUMP_PEAR -> Path().apply {
            // Organic pear-contoured frog torso (narrower neck, plush rounded hips)
            moveTo(cx, r.top)
            cubicTo(cx + r.width * 0.42f, r.top, r.right, r.top + r.height * 0.48f, cx + r.width * 0.46f, r.bottom - r.height * 0.12f)
            cubicTo(cx + r.width * 0.34f, r.bottom + r.height * 0.03f, cx - r.width * 0.34f, r.bottom + r.height * 0.03f, cx - r.width * 0.46f, r.bottom - r.height * 0.12f)
            cubicTo(r.left, r.top + r.height * 0.48f, cx - r.width * 0.42f, r.top, cx, r.top)
            close()
        }

        FrogBodyStyle.WIDE_BULLFROG -> Path().apply {
            // Broad strong chest tapering softly toward the lily pad
            moveTo(cx, r.top)
            cubicTo(cx + r.width * 0.52f, r.top, r.right + 0.01f * s, r.top + r.height * 0.40f, cx + r.width * 0.44f, r.bottom - r.height * 0.10f)
            cubicTo(cx + r.width * 0.28f, r.bottom + r.height * 0.03f, cx - r.width * 0.28f, r.bottom + r.height * 0.03f, cx - r.width * 0.44f, r.bottom - r.height * 0.10f)
            cubicTo(r.left - 0.01f * s, r.top + r.height * 0.40f, cx - r.width * 0.52f, r.top, cx, r.top)
            close()
        }

        else -> Path().apply { addOval(r) }
    }
}

private fun DrawScope.drawDetailedBodyBelly(
    ox: Float,
    oy: Float,
    s: Float,
    style: FrogBodyStyle,
    belly: Color,
    bellyWarm: Color,
    skinDark: Color,
    anim: FrogAnimationState
) {
    val cx = ox + 0.50f * s
    val (wFrac, hFrac, topNorm) = when (style) {
        FrogBodyStyle.ROUND_CHUBBY -> Triple(0.35f, 0.255f, 0.568f)
        FrogBodyStyle.WIDE_BULLFROG -> Triple(0.38f, 0.245f, 0.558f)
        FrogBodyStyle.SLEEK_ATHLETIC -> Triple(0.24f, 0.235f, 0.560f)
        FrogBodyStyle.TINY_TADPOLE -> Triple(0.245f, 0.205f, 0.578f)
        FrogBodyStyle.ROYAL_PUFF -> Triple(0.33f, 0.265f, 0.542f)
        else -> Triple(0.30f, 0.245f, 0.562f)
    }

    val bellyRect = Rect(
        cx - (wFrac / 2f) * s,
        oy + topNorm * s,
        cx + (wFrac / 2f) * s,
        oy + (topNorm + hFrac) * s
    )
    drawOval(
        brush = Brush.verticalGradient(
            colors = listOf(Color.White.copy(alpha = 0.25f).let { lerp(belly, Color.White, 0.22f) }, belly, bellyWarm),
            startY = bellyRect.top,
            endY = bellyRect.bottom
        ),
        topLeft = bellyRect.topLeft,
        size = bellyRect.size
    )
    drawOval(
        color = skinDark.copy(alpha = 0.14f),
        topLeft = bellyRect.topLeft,
        size = bellyRect.size,
        style = Stroke(s * 0.008f)
    )

    // Animated amphibian vocal throat sac! Extra prominent on Wide Bullfrog, subtle on all frogs!
    val sacScale = if (style == FrogBodyStyle.WIDE_BULLFROG) 1.0f else 0.72f
    val sacExpand = 1f + anim.throatPulse * (if (style == FrogBodyStyle.WIDE_BULLFROG) 0.14f else 0.07f)
    val sacW = 0.21f * s * sacScale * sacExpand
    val sacH = 0.088f * s * sacScale * sacExpand
    val sacY = oy + 0.550f * s
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.42f), belly.copy(alpha = 0.25f), Color.Transparent),
            center = Offset(cx, sacY + sacH * 0.35f),
            radius = sacW * 0.65f
        ),
        topLeft = Offset(cx - sacW / 2f, sacY),
        size = Size(sacW, sacH)
    )

    // Style-specific chest/dorsal craft details
    when (style) {
        FrogBodyStyle.ROYAL_PUFF -> {
            // Plush scalloped chest highlight arcs
            listOf(-0.065f, 0f, 0.065f).forEach { xOff ->
                drawOval(
                    color = Color.White.copy(alpha = 0.42f),
                    topLeft = Offset(cx + xOff * s - 0.042f * s, oy + 0.562f * s),
                    size = Size(0.084f * s, 0.052f * s)
                )
            }
        }

        FrogBodyStyle.SLEEK_ATHLETIC -> {
            // Authentic tree-frog dorsolateral ridge highlights
            listOf(-1f, 1f).forEach { dir ->
                val ridge = Path().apply {
                    moveTo(cx + dir * 0.125f * s, oy + 0.535f * s)
                    quadraticTo(cx + dir * 0.160f * s, oy + 0.660f * s, cx + dir * 0.120f * s, oy + 0.775f * s)
                }
                drawPath(ridge, Color.White.copy(alpha = 0.32f), style = Stroke(s * 0.011f, cap = StrokeCap.Round))
            }
        }

        else -> Unit
    }
}

private fun DrawScope.drawDetailedHead(
    ox: Float,
    oy: Float,
    s: Float,
    style: FrogHeadStyle,
    skin: Color,
    skinLight: Color,
    skinDark: Color,
    belly: Color,
    cheek: Color,
    iris: Color,
    patColor: Color,
    ink: Color,
    pattern: FrogPattern,
    texture: FrogTexture,
    eyeY: Float,
    eyeSpreadX: Float,
    anim: FrogAnimationState
) {
    val cx = ox + 0.50f * s
    val strokeW = s * 0.017f
    val lx = cx - eyeSpreadX
    val rx = cx + eyeSpreadX

    // Horned Pacman sculpted brow horns with shaded ivory tips
    if (style == FrogHeadStyle.HORNED_PACMAN) {
        listOf(-1f, 1f).forEach { dir ->
            val horn = Path().apply {
                moveTo(cx + dir * 0.205f * s, oy + 0.312f * s)
                quadraticTo(cx + dir * 0.195f * s, oy + 0.225f * s, cx + dir * 0.165f * s, oy + 0.188f * s)
                quadraticTo(cx + dir * 0.125f * s, oy + 0.245f * s, cx + dir * 0.088f * s, oy + 0.280f * s)
                close()
            }
            drawPath(
                path = horn,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFF4CC), skinLight, skinDark),
                    startY = oy + 0.188f * s,
                    endY = oy + 0.312f * s
                )
            )
            drawPath(horn, skinDark, style = Stroke(strokeW * 0.85f, join = StrokeJoin.Round))
        }
    }

    // Sculpted volumetric outer eye turret domes
    val outerEyeR = when (style) {
        FrogHeadStyle.BIG_EYED_TREE -> 0.100f * s
        FrogHeadStyle.ROUND_RAIN -> 0f
        else -> 0.088f * s
    }
    if (outerEyeR > 0f) {
        listOf(lx, rx).forEach { ex ->
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(skinLight, skin, skinDark),
                    center = Offset(ex - outerEyeR * 0.25f, eyeY - outerEyeR * 0.32f),
                    radius = outerEyeR * 1.35f
                ),
                radius = outerEyeR,
                center = Offset(ex, eyeY)
            )
            // Subtle bump on top of eye ridge if Bumpy Toad!
            if (texture == FrogTexture.BUMPY) {
                drawRaisedToadBump(
                    center = Offset(ex + (if (ex < cx) -1f else 1f) * outerEyeR * 0.58f, eyeY - outerEyeR * 0.65f),
                    radius = 0.017f * s,
                    skin = skin,
                    skinLight = skinLight,
                    skinDark = skinDark,
                    strokeW = s * 0.007f
                )
            }
            drawCircle(skinDark, outerEyeR, Offset(ex, eyeY), style = Stroke(strokeW))
        }
    }

    val headRect = when (style) {
        FrogHeadStyle.ROUND_RAIN -> Rect(cx - 0.255f * s, oy + 0.285f * s, cx + 0.255f * s, oy + 0.556f * s)
        FrogHeadStyle.HORNED_PACMAN -> Rect(cx - 0.280f * s, oy + 0.304f * s, cx + 0.280f * s, oy + 0.556f * s)
        FrogHeadStyle.BIG_EYED_TREE -> Rect(cx - 0.248f * s, oy + 0.304f * s, cx + 0.248f * s, oy + 0.546f * s)
        else -> Rect(cx - 0.264f * s, oy + 0.298f * s, cx + 0.264f * s, oy + 0.552f * s)
    }

    // Outer tactile silhouette bumps / fuzz along the head contour
    drawOuterTextureSilhouette(
        texture = texture,
        region = headRect,
        s = s,
        skin = skin,
        skinDark = skinDark,
        isBody = false
    )

    val headPath = Path().apply { addOval(headRect) }
    // Volumetric 3D shaded head fill
    drawPath(
        path = headPath,
        brush = Brush.radialGradient(
            colors = listOf(skinLight, skin, skinDark),
            center = Offset(cx - 0.08f * s, headRect.top + headRect.height * 0.26f),
            radius = headRect.width * 0.72f
        )
    )

    // Clipped soft chin highlight, pattern & tactile texture
    clipPath(headPath) {
        drawOval(
            brush = Brush.verticalGradient(
                colors = listOf(belly.copy(alpha = 0.80f), belly.copy(alpha = 0.48f)),
                startY = oy + 0.452f * s,
                endY = oy + 0.565f * s
            ),
            topLeft = Offset(cx - 0.175f * s, oy + 0.452f * s),
            size = Size(0.35f * s, 0.118f * s)
        )
        drawPatternOnRegion(
            pattern = pattern,
            region = headRect,
            s = s,
            patColor = patColor,
            cheek = cheek,
            isBody = false,
            anim = anim
        )
        drawTextureOnRegion(
            texture = texture,
            region = headRect,
            s = s,
            skin = skin,
            skinDark = skinDark,
            isBody = false,
            anim = anim
        )
    }
    drawPath(headPath, skinDark, style = Stroke(strokeW))

    // Living Expressive Eyes (gradient iris, glancing pupil, dual catchlights, smooth animated blinking!)
    val lookDx = anim.pupilLookX * 0.014f * s
    val lookDy = anim.pupilLookY * 0.010f * s
    val irisRing = lerp(iris, skinDark, 0.35f)

    listOf(lx, rx).forEach { ex ->
        val (irisR, pupilR) = when (style) {
            FrogHeadStyle.BIG_EYED_TREE -> 0.075f * s to 0.049f * s
            FrogHeadStyle.ROUND_RAIN -> 0.054f * s to 0.037f * s
            FrogHeadStyle.SLEEPY_CHILL -> 0.062f * s to 0.035f * s
            else -> 0.063f * s to 0.038f * s
        }
        val eyeCenter = Offset(ex, eyeY)
        val eyeClip = Path().apply {
            addOval(Rect(ex - irisR, eyeY - irisR, ex + irisR, eyeY + irisR))
        }

        // Eye socket shadow rim
        drawCircle(skinDark.copy(alpha = 0.45f), irisR + s * 0.007f, eyeCenter)

        // Rich gradient iris
        val baseIris = if (style == FrogHeadStyle.ROUND_RAIN) Color.White else iris
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White, baseIris, lerp(baseIris, Color(0xFFFFD166), 0.28f)),
                center = Offset(ex - irisR * 0.22f, eyeY - irisR * 0.25f),
                radius = irisR * 1.25f
            ),
            radius = irisR,
            center = eyeCenter
        )

        clipPath(eyeClip) {
            val pupilYOff = if (style == FrogHeadStyle.SLEEPY_CHILL) 0.008f * s else 0f
            val pCenter = Offset(ex + lookDx, eyeY + pupilYOff + lookDy)

            // Deep glossy pupil with subtle sapphire-tinted inner sheen
            drawCircle(ink, pupilR, pCenter)
            drawCircle(
                color = Color(0xFF334155).copy(alpha = 0.55f),
                radius = pupilR * 0.55f,
                center = Offset(pCenter.x + pupilR * 0.20f, pCenter.y + pupilR * 0.24f)
            )

            // Sparkling dual specular catchlights
            drawCircle(Color.White, pupilR * 0.42f, Offset(pCenter.x - pupilR * 0.36f, pCenter.y - pupilR * 0.38f))
            drawCircle(Color.White.copy(alpha = 0.85f), pupilR * 0.20f, Offset(pCenter.x + pupilR * 0.36f, pCenter.y + pupilR * 0.34f))

            // Base relaxed half-eyelid for SLEEPY_CHILL + animated blink sweep for all styles!
            val baseClosed = if (style == FrogHeadStyle.SLEEPY_CHILL) 0.46f else 0f
            val lidCover = (baseClosed + (1f - baseClosed) * anim.blinkAmount).coerceIn(0f, 1f)
            if (lidCover > 0.01f) {
                val lidBottomY = (eyeY - irisR) + lidCover * (irisR * 2.04f)
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(skinLight, skin),
                        startY = eyeY - irisR,
                        endY = lidBottomY
                    ),
                    topLeft = Offset(ex - irisR * 1.1f, eyeY - irisR * 1.1f),
                    size = Size(irisR * 2.2f, (lidBottomY - (eyeY - irisR * 1.1f)).coerceAtLeast(0f))
                )
                // Curved eyelid lash line
                val lashY = lidBottomY
                drawLine(
                    color = skinDark,
                    start = Offset(ex - irisR * 1.05f, lashY),
                    end = Offset(ex + irisR * 1.05f, lashY),
                    strokeWidth = s * 0.015f,
                    cap = StrokeCap.Round
                )
            }
        }
        // Crisp iris outline
        drawCircle(irisRing, irisR, eyeCenter, style = Stroke(s * 0.010f))
    }

    // Soft airbrushed radial-gradient rosy cheeks + glossy cheek dot
    val cheekR = if (style == FrogHeadStyle.CHEEKY_DART) 0.056f * s else 0.046f * s
    val cheekY = oy + 0.446f * s
    listOf(-1f, 1f).forEach { dir ->
        val chCenter = Offset(cx + dir * 0.165f * s, cheekY)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(cheek.copy(alpha = 0.72f), cheek.copy(alpha = 0.22f), Color.Transparent),
                center = chCenter,
                radius = cheekR
            ),
            radius = cheekR,
            center = chCenter
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.45f),
            radius = 0.008f * s,
            center = Offset(chCenter.x - dir * 0.012f * s, chCenter.y - 0.010f * s)
        )
    }

    // Sculpted nostrils with soft inner highlight
    listOf(-0.032f, 0.032f).forEach { nx ->
        drawOval(
            color = ink.copy(alpha = 0.72f),
            topLeft = Offset(cx + nx * s - 0.011f * s, oy + 0.398f * s),
            size = Size(0.022f * s, 0.016f * s)
        )
        drawCircle(
            color = skinLight.copy(alpha = 0.55f),
            radius = 0.005f * s,
            center = Offset(cx + nx * s, oy + 0.394f * s)
        )
    }

    // Expressive Detailed Mouth per Head Style
    when (style) {
        FrogHeadStyle.ROUND_RAIN -> {
            drawArc(
                color = ink,
                startAngle = 202f,
                sweepAngle = 136f,
                useCenter = false,
                topLeft = Offset(cx - 0.088f * s, oy + 0.445f * s),
                size = Size(0.176f * s, 0.078f * s),
                style = Stroke(s * 0.022f, cap = StrokeCap.Round)
            )
            // Cute dimples at pout corners
            drawCircle(ink.copy(alpha = 0.55f), 0.008f * s, Offset(cx - 0.084f * s, oy + 0.474f * s))
            drawCircle(ink.copy(alpha = 0.55f), 0.008f * s, Offset(cx + 0.084f * s, oy + 0.474f * s))
        }

        FrogHeadStyle.HORNED_PACMAN -> {
            drawArc(
                color = ink,
                startAngle = 10f,
                sweepAngle = 160f,
                useCenter = false,
                topLeft = Offset(cx - 0.170f * s, oy + 0.402f * s),
                size = Size(0.340f * s, 0.108f * s),
                style = Stroke(s * 0.024f, cap = StrokeCap.Round)
            )
            // Happy corner smile creases
            drawArc(ink.copy(alpha = 0.7f), 220f, 90f, false, Offset(cx - 0.184f * s, oy + 0.440f * s), Size(0.032f * s, 0.032f * s), style = Stroke(s * 0.012f, cap = StrokeCap.Round))
            drawArc(ink.copy(alpha = 0.7f), 230f, 90f, false, Offset(cx + 0.152f * s, oy + 0.440f * s), Size(0.032f * s, 0.032f * s), style = Stroke(s * 0.012f, cap = StrokeCap.Round))
        }

        FrogHeadStyle.CHEEKY_DART -> {
            drawArc(
                color = ink,
                startAngle = 16f,
                sweepAngle = 148f,
                useCenter = false,
                topLeft = Offset(cx - 0.125f * s, oy + 0.412f * s),
                size = Size(0.250f * s, 0.092f * s),
                style = Stroke(s * 0.022f, cap = StrokeCap.Round)
            )
            // Animated wiggling glossy pink tongue blep!
            val wiggleY = anim.tongueWiggle * 0.009f * s
            val tongue = Path().apply {
                moveTo(cx + 0.008f * s, oy + 0.494f * s)
                quadraticTo(cx + 0.056f * s, oy + 0.568f * s + wiggleY, cx + 0.088f * s, oy + 0.486f * s)
                close()
            }
            drawPath(
                path = tongue,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFF8FAB), Color(0xFFFF5C8A)),
                    startY = oy + 0.486f * s,
                    endY = oy + 0.568f * s
                )
            )
            // Center tongue crease & wet gloss dot
            drawLine(
                color = Color(0xFFC93B5B).copy(alpha = 0.65f),
                start = Offset(cx + 0.048f * s, oy + 0.496f * s),
                end = Offset(cx + 0.052f * s, oy + 0.526f * s + wiggleY * 0.6f),
                strokeWidth = s * 0.009f,
                cap = StrokeCap.Round
            )
            drawCircle(Color.White.copy(alpha = 0.72f), 0.008f * s, Offset(cx + 0.036f * s, oy + 0.512f * s))
            drawPath(tongue, Color(0xFFB83254), style = Stroke(s * 0.012f, join = StrokeJoin.Round))
        }

        else -> {
            drawArc(
                color = ink,
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(cx - 0.128f * s, oy + 0.408f * s),
                size = Size(0.256f * s, 0.098f * s),
                style = Stroke(s * 0.022f, cap = StrokeCap.Round)
            )
            // Cute smiling lip corner accents
            drawCircle(ink.copy(alpha = 0.45f), 0.007f * s, Offset(cx - 0.130f * s, oy + 0.464f * s))
            drawCircle(ink.copy(alpha = 0.45f), 0.007f * s, Offset(cx + 0.130f * s, oy + 0.464f * s))
        }
    }
}

private fun DrawScope.drawEquipSparkleBurst(cx: Float, cy: Float, s: Float, progress: Float) {
    val fade = (1f - progress).coerceIn(0f, 1f)
    val radius = s * (0.28f + progress * 0.24f)
    val colors = listOf(Color(0xFFFFCA3A), Color(0xFF4ADE80), Color(0xFF38BDF8), Color(0xFFFF85A2))
    for (i in 0 until 8) {
        val angle = (i * 45.0 + progress * 24.0) * PI / 180.0
        val px = cx + (cos(angle) * radius).toFloat()
        val py = cy + (sin(angle) * radius * 0.88f).toFloat()
        val starR = s * (0.034f * (1f - progress * 0.45f))
        drawFourPointSparkle(Offset(px, py), starR, colors[i % colors.size].copy(alpha = 0.90f * fade))
    }
}
