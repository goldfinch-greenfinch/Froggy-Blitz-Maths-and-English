package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Renders a detailed, richly shaded, and living modular frog character from any combination of:
 * Head (10 species), Eyes (8 styles), Mouth (8 expressions), Body (9 silhouettes),
 * Legs (8 styles), Colour Palette (16 palettes), Texture (10 finishes), Pattern (11 markings),
 * and Equipped Accessories across all 5 slots.
 *
 * Uses [FrogAnatomyRig] for shared anatomical anchor seams + hierarchical skeletal transforms
 * so every accessory fits every frog combination cleanly without clipping, floating, or overlap.
 */
@Composable
fun ModularFrogCanvas(
    appearance: FrogAppearance,
    equipped: EquippedAccessories = EquippedAccessories.EMPTY,
    modifier: Modifier = Modifier,
    showLilyPad: Boolean = true,
    animateIdle: Boolean = false,
    hopTrigger: Int = 0,
    externalAnimDriver: FrogAnimationDriver? = null
) {
    val animDriver = externalAnimDriver ?: rememberFrogAnimationDriver(
        animateIdle = animateIdle,
        reactionKey = Triple(appearance, equipped, hopTrigger)
    )

    Canvas(modifier = modifier) {
        val anim = animDriver.currentState()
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

        val rig = FrogAnatomyRig.compute(
            appearance = appearance,
            ox = ox,
            oyShifted = oy + dy,
            s = s
        )
        val anchors = rig.anchors
        val bodyRect = rig.bodyRect
        val headRect = rig.headRect
        val heldId = equipped.accessoryIdFor(AccessoryCategory.HELD)
        val hasHeldItem = !heldId.isNullOrBlank()

        // 0. Body-Owned Background Aura (strictly behind torso so it stacks cleanly with head, eyes, mouth, and legs)
        drawBodyBackdropAura(
            style = appearance.body,
            cx = cx,
            cy = oy + 0.65f * s + dy * 0.5f,
            s = s,
            skin = skin,
            skinLight = skinLight,
            anim = anim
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

            // 3. Optional Behind-Body Species Attachments (Tadpole Tail, Crystal Shoulder Spires, Astral Back Ring)
            when (appearance.body) {
                FrogBodyStyle.TINY_TADPOLE -> drawDetailedTadpoleTail(ox, oy + dy, s, skin, skinLight, skinDark, anim)
                FrogBodyStyle.CRYSTAL_SHELL -> drawCrystalShellBackSpires(cx, oy + dy, s, skinLight, anim)
                FrogBodyStyle.ASTRAL_CLOAK -> drawAstralCloakRingBack(cx, oy + dy, s, anim)
                else -> Unit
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
                belly = belly,
                anim = anim
            )

            // 5. Torso / Body: outer tactile texture silhouette -> volumetric gradient -> belly -> vocal sac -> pattern -> inner texture
            val bodyPath = buildDetailedBodyPath(ox, oy + dy, s, appearance.body, bodyRect)

            drawOuterTextureSilhouette(
                texture = appearance.texture,
                region = bodyRect,
                s = s,
                skin = skin,
                skinDark = skinDark,
                isBody = true
            )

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
                drawColorPaletteLuster(
                    palette = appearance.color,
                    region = bodyRect,
                    s = s,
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

            // 5b. Optional Front Torso Orbit Ring for Astral Cloak
            if (appearance.body == FrogBodyStyle.ASTRAL_CLOAK) {
                drawAstralCloakRingFront(cx, oy + dy, s, anim)
            }

            // 6. Front Arms / Articulated Hands overlapping lower torso cleanly (right arm reaches out when gripping a held item!)
            drawDetailedFrontHands(
                ox = ox,
                oy = oy + dy,
                s = s,
                style = appearance.legs,
                bodyRect = bodyRect,
                anchors = anchors,
                hasHeldItem = hasHeldItem,
                skin = skin,
                skinLight = skinLight,
                skinDark = skinDark,
                belly = belly,
                anim = anim
            )

            // 7. Neckwear Accessory seated cleanly on the neck collar seam (scaled to body neck width)
            drawFrogAccessory(equipped.accessoryIdFor(AccessoryCategory.NECKWEAR), anchors, anim)

            // 8-10. Head + Eyewear + Headgear grouped inside subtle living head tilt around neck pivot!
            rotate(degrees = anim.headTiltDeg, pivot = Offset(cx, anchors.neckY)) {
                drawDetailedHead(
                    ox = ox,
                    oy = oy + dy,
                    s = s,
                    style = appearance.head,
                    eyeStyle = appearance.eyes,
                    mouthStyle = appearance.mouth,
                    headRect = headRect,
                    outerEyeR = rig.outerEyeR,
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
                    colorPalette = appearance.color,
                    eyeY = anchors.eyeY,
                    eyeSpreadX = anchors.eyeSpreadX,
                    anim = anim
                )

                // Eyewear snapped tightly onto eye anchors
                drawFrogAccessory(equipped.accessoryIdFor(AccessoryCategory.EYEWEAR), anchors, anim)

                // Headgear snapped cleanly onto crown anchor
                drawFrogAccessory(equipped.accessoryIdFor(AccessoryCategory.HEADGEAR), anchors, anim)
            }

            // 11. Held Item Accessory snapped neatly to the front hand + fingers wrapped over handle!
            if (hasHeldItem) {
                drawFrogAccessory(heldId, anchors, anim)
                drawHeldHandGripFingers(
                    s = s,
                    style = appearance.legs,
                    anchors = anchors,
                    skin = skin,
                    skinLight = skinLight,
                    skinDark = skinDark
                )
            }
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

    drawOval(
        color = Color(0xFF0A6847).copy(alpha = 0.22f),
        topLeft = Offset(cx - 0.42f * s, padY - 0.055f * s),
        size = Size(0.84f * s, 0.165f * s)
    )

    val padRect = Rect(cx - 0.39f * s, padY - 0.070f * s, cx + 0.39f * s, padY + 0.080f * s)
    val padPath = Path().apply { addOval(padRect) }
    drawPath(
        path = padPath,
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF52D17A), Color(0xFF289D4E), Color(0xFF166934)),
            center = Offset(cx - 0.10f * s, padY - 0.02f * s),
            radius = 0.44f * s
        )
    )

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

    // Floating pink lotus bud perched on the left lily pad edge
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

    val liftFactor = (1f + bobFrac * 3.5f).coerceIn(0.68f, 1.05f)
    drawOval(
        color = Color(0xFF072F1C).copy(alpha = 0.24f * liftFactor),
        topLeft = Offset(cx - 0.26f * s * liftFactor, padY - 0.032f * s),
        size = Size(0.52f * s * liftFactor, 0.072f * s * liftFactor)
    )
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
