package com.example.ui.components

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
import androidx.compose.ui.graphics.lerp
import com.example.domain.frog.FrogColorPalette
import com.example.domain.frog.FrogEyeStyle
import com.example.domain.frog.FrogHeadStyle
import com.example.domain.frog.FrogMouthStyle
import com.example.domain.frog.FrogPattern
import com.example.domain.frog.FrogTexture
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Renders highly detailed, anatomically distinct frog heads across all 10 [FrogHeadStyle]s,
 * 8 independent [FrogEyeStyle]s, and 8 expressive [FrogMouthStyle]s. Every single head, eye,
 * and mouth variant has its own dedicated contour silhouette and anatomical signature while
 * keeping crown and eye-socket anchors strictly aligned for seamless headgear and eyewear fit.
 */
internal fun DrawScope.drawDetailedHead(
    ox: Float,
    oy: Float,
    s: Float,
    style: FrogHeadStyle,
    eyeStyle: FrogEyeStyle,
    mouthStyle: FrogMouthStyle,
    headRect: Rect,
    outerEyeR: Float,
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
    colorPalette: FrogColorPalette = FrogColorPalette.EMERALD,
    eyeY: Float,
    eyeSpreadX: Float,
    anim: FrogAnimationState
) {
    val cx = ox + 0.50f * s
    val strokeW = s * 0.017f
    val lx = cx - eyeSpreadX
    val rx = cx + eyeSpreadX

    // 1. Behind/above-head species silhouettes & head-only crown FX (strictly in the head/above-head zone!)
    when (style) {
        FrogHeadStyle.AXOLOTL_GILL -> drawAxolotlSideGills(cx, oy, s, cheek, skinLight, skinDark, anim)
        FrogHeadStyle.MOSSY_CREST -> drawMossyEarFrills(headRect, s, skin, skinLight, skinDark, patColor, anim)
        FrogHeadStyle.CROWNED_TOAD -> drawToadParotoidGlands(headRect, s, skin, skinLight, skinDark, anim)
        FrogHeadStyle.LOTUS_BLOOM -> drawLotusBloomPetals(headRect, s, cheek, skinDark, anim)
        FrogHeadStyle.DRAGON_CREST -> drawDragonHornsAndEars(cx, oy, s, skinLight, skinDark, anim)
        FrogHeadStyle.CELESTIAL_HALO -> drawCelestialCrownHalo(cx, oy, s, anim)
        else -> Unit
    }

    // 2. Horned Pacman sculpted supraorbital horns (angled slightly outward so crown headgear fits cleanly!)
    if (style == FrogHeadStyle.HORNED_PACMAN) {
        listOf(-1f, 1f).forEach { dir ->
            val horn = Path().apply {
                moveTo(cx + dir * 0.220f * s, oy + 0.316f * s)
                quadraticTo(cx + dir * 0.242f * s, oy + 0.220f * s, cx + dir * 0.200f * s, oy + 0.178f * s)
                quadraticTo(cx + dir * 0.146f * s, oy + 0.236f * s, cx + dir * 0.106f * s, oy + 0.284f * s)
                close()
            }
            drawPath(
                path = horn,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFF4CC), skinLight, skinDark),
                    startY = oy + 0.178f * s,
                    endY = oy + 0.316f * s
                )
            )
            drawLine(
                color = Color.White.copy(alpha = 0.55f),
                start = Offset(cx + dir * 0.196f * s, oy + 0.194f * s),
                end = Offset(cx + dir * 0.158f * s, oy + 0.278f * s),
                strokeWidth = s * 0.008f,
                cap = StrokeCap.Round
            )
            drawPath(horn, skinDark, style = Stroke(strokeW * 0.85f, join = StrokeJoin.Round))
            // Epic horn-tip amber spark glinting strictly above each ivory horn!
            val sparkPulse = if (anim.isAnimated) 0.55f + 0.45f * ((sin((anim.sparklePhase + if (dir > 0) 0f else 0.45f) * 2f * PI.toFloat()) + 1f) * 0.5f) else 0.92f
            val tipPt = Offset(cx + dir * 0.204f * s, oy + 0.168f * s - sparkPulse * 0.008f * s)
            drawFourPointSparkle(tipPt, 0.020f * s * sparkPulse, Color(0xFFFFD166).copy(alpha = 0.92f * sparkPulse))
        }
    }

    // 3. Sculpted volumetric outer eye turret domes (with species-specific stalk/turret shapes!)
    if (outerEyeR > 0f) {
        // BIG_EYED_TREE gets tall articulated eye-stalk necks connecting turrets to the slender skull
        if (style == FrogHeadStyle.BIG_EYED_TREE) {
            listOf(lx, rx).forEach { ex ->
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(skinLight, skin),
                        startY = eyeY,
                        endY = headRect.top + 0.06f * s
                    ),
                    topLeft = Offset(ex - outerEyeR * 0.62f, eyeY),
                    size = Size(outerEyeR * 1.24f, (headRect.top + 0.055f * s - eyeY).coerceAtLeast(0.02f * s)),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(outerEyeR * 0.45f)
                )
            }
        }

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
            if (texture == FrogTexture.BUMPY || style == FrogHeadStyle.CROWNED_TOAD) {
                drawRaisedToadBump(
                    center = Offset(ex + (if (ex < cx) -1f else 1f) * outerEyeR * 0.56f, eyeY - outerEyeR * 0.62f),
                    radius = 0.017f * s,
                    skin = skin,
                    skinLight = skinLight,
                    skinDark = skinDark,
                    strokeW = s * 0.007f
                )
            } else if (style == FrogHeadStyle.MOSSY_CREST) {
                val side = if (ex < cx) -1f else 1f
                drawCircle(
                    color = lerp(skinLight, Color(0xFFA7F3D0), 0.35f),
                    radius = 0.020f * s,
                    center = Offset(ex + side * outerEyeR * 0.66f, eyeY - outerEyeR * 0.48f)
                )
            }
            drawCircle(skinDark, outerEyeR, Offset(ex, eyeY), style = Stroke(strokeW))
        }
    }

    // 4. Outer tactile silhouette bumps / fuzz along the head contour
    drawOuterTextureSilhouette(
        texture = texture,
        region = headRect,
        s = s,
        skin = skin,
        skinDark = skinDark,
        isBody = false
    )

    // 5. Custom sculpted amphibian head contour path — 100% dedicated path per FrogHeadStyle!
    val headPath = buildSculptedHeadPath(headRect, s, style)
    drawPath(
        path = headPath,
        brush = Brush.radialGradient(
            colors = listOf(skinLight, skin, skinDark),
            center = Offset(cx - 0.08f * s, headRect.top + headRect.height * 0.25f),
            radius = headRect.width * 0.74f
        )
    )

    // 6. Clipped soft chin highlight, tympanum ear-discs, pattern & tactile texture
    clipPath(headPath) {
        drawOval(
            brush = Brush.verticalGradient(
                colors = listOf(belly.copy(alpha = 0.84f), belly.copy(alpha = 0.48f)),
                startY = oy + 0.452f * s,
                endY = oy + 0.565f * s
            ),
            topLeft = Offset(cx - 0.180f * s, oy + 0.452f * s),
            size = Size(0.360f * s, 0.118f * s)
        )

        // Subtle anatomical tympanum (amphibian eardrum) circles behind the cheeks on classic/naturalistic species
        if (style != FrogHeadStyle.ROUND_RAIN && style != FrogHeadStyle.AXOLOTL_GILL && style != FrogHeadStyle.SLEEPY_CHILL) {
            listOf(-1f, 1f).forEach { dir ->
                val tx = cx + dir * (headRect.width * 0.39f)
                val ty = oy + 0.415f * s
                val tr = 0.028f * s
                drawCircle(skinDark.copy(alpha = 0.22f), tr, Offset(tx, ty))
                drawCircle(skinLight.copy(alpha = 0.28f), tr * 0.65f, Offset(tx - dir * 0.004f * s, ty - 0.004f * s))
                drawCircle(skinDark.copy(alpha = 0.34f), tr, Offset(tx, ty), style = Stroke(s * 0.006f))
            }
        }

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

        drawColorPaletteLuster(
            palette = colorPalette,
            region = headRect,
            s = s,
            anim = anim
        )

        drawArc(
            color = Color.White.copy(alpha = 0.26f),
            startAngle = 215f,
            sweepAngle = 110f,
            useCenter = false,
            topLeft = Offset(headRect.left + headRect.width * 0.14f, headRect.top + s * 0.012f),
            size = Size(headRect.width * 0.72f, headRect.height * 0.45f),
            style = Stroke(s * 0.012f, cap = StrokeCap.Round)
        )
    }

    // Crisp outer contour ink stroke
    drawPath(headPath, skinDark, style = Stroke(strokeW, join = StrokeJoin.Round))

    // 7. Species-specific facial anatomical sculpture details (every single head has a clear signature!)
    when (style) {
        FrogHeadStyle.CLASSIC_DOME -> {
            // Classic pond frog supratympanic brow-bridge highlight arc
            drawArc(
                color = skinLight.copy(alpha = 0.55f),
                startAngle = 205f,
                sweepAngle = 130f,
                useCenter = false,
                topLeft = Offset(cx - 0.110f * s, oy + 0.320f * s),
                size = Size(0.220f * s, 0.072f * s),
                style = Stroke(s * 0.011f, cap = StrokeCap.Round)
            )
        }

        FrogHeadStyle.SLEEPY_CHILL -> {
            // Wide serene Zen brow shelf & soft relaxed cheek pillows (distinct regardless of eye style!)
            val zenBrow = Path().apply {
                moveTo(cx - 0.205f * s, eyeY - 0.010f * s)
                quadraticTo(cx, eyeY + 0.022f * s, cx + 0.205f * s, eyeY - 0.010f * s)
            }
            drawPath(zenBrow, skinDark.copy(alpha = 0.36f), style = Stroke(s * 0.014f, cap = StrokeCap.Round))
            // Calm zen forehead serenity curve & pillowy cheek folds
            drawArc(
                color = skinDark.copy(alpha = 0.28f),
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(cx - 0.072f * s, oy + 0.336f * s),
                size = Size(0.144f * s, 0.044f * s),
                style = Stroke(s * 0.009f, cap = StrokeCap.Round)
            )
            listOf(-1f, 1f).forEach { dir ->
                val pillowX = cx + dir * 0.212f * s
                drawArc(
                    color = skinDark.copy(alpha = 0.34f),
                    startAngle = if (dir < 0) 95f else 15f,
                    sweepAngle = 70f,
                    useCenter = false,
                    topLeft = Offset(pillowX - 0.046f * s, oy + 0.436f * s),
                    size = Size(0.092f * s, 0.068f * s),
                    style = Stroke(s * 0.010f, cap = StrokeCap.Round)
                )
            }
        }

        FrogHeadStyle.ROUND_RAIN -> {
            // Plump desert rain frog cheek creases + adorable chubby double-chin fold
            listOf(-1f, 1f).forEach { dir ->
                drawArc(
                    color = skinDark.copy(alpha = 0.34f),
                    startAngle = if (dir < 0) 115f else 15f,
                    sweepAngle = 55f,
                    useCenter = false,
                    topLeft = Offset(cx + dir * 0.138f * s - 0.045f * s, oy + 0.436f * s),
                    size = Size(0.090f * s, 0.072f * s),
                    style = Stroke(s * 0.010f, cap = StrokeCap.Round)
                )
            }
            drawArc(
                color = skinDark.copy(alpha = 0.30f),
                startAngle = 20f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(cx - 0.078f * s, oy + 0.506f * s),
                size = Size(0.156f * s, 0.036f * s),
                style = Stroke(s * 0.009f, cap = StrokeCap.Round)
            )
        }

        FrogHeadStyle.BIG_EYED_TREE -> {
            // Sleek concave tree-frog cheek contours emphasizing the huge perched eye stalks
            listOf(-1f, 1f).forEach { dir ->
                drawLine(
                    color = skinLight.copy(alpha = 0.55f),
                    start = Offset(cx + dir * 0.068f * s, oy + 0.348f * s),
                    end = Offset(cx + dir * 0.145f * s, oy + 0.422f * s),
                    strokeWidth = s * 0.010f,
                    cap = StrokeCap.Round
                )
            }
        }

        FrogHeadStyle.CHEEKY_DART -> {
            // Cute puffed cheek pouches, smiling dimple brackets, and glossy arrow snout bridge
            val snoutArrow = Path().apply {
                moveTo(cx, oy + 0.330f * s)
                lineTo(cx + 0.036f * s, oy + 0.386f * s)
                lineTo(cx, oy + 0.402f * s)
                lineTo(cx - 0.036f * s, oy + 0.386f * s)
                close()
            }
            drawPath(snoutArrow, skinLight.copy(alpha = 0.52f))
            listOf(-1f, 1f).forEach { dir ->
                val dx = cx + dir * 0.195f * s
                drawArc(
                    color = skinDark.copy(alpha = 0.42f),
                    startAngle = if (dir < 0) 135f else -45f,
                    sweepAngle = 90f,
                    useCenter = false,
                    topLeft = Offset(dx - 0.032f * s, oy + 0.424f * s),
                    size = Size(0.064f * s, 0.070f * s),
                    style = Stroke(s * 0.011f, cap = StrokeCap.Round)
                )
            }
        }

        FrogHeadStyle.LONG_SNOUT -> {
            // Unmistakable elongated Pinocchio explorer nose protruding cleanly down the face!
            val snout = Path().apply {
                moveTo(cx - 0.036f * s, oy + 0.356f * s)
                quadraticTo(cx, oy + 0.326f * s, cx + 0.036f * s, oy + 0.356f * s)
                cubicTo(cx + 0.056f * s, oy + 0.406f * s, cx + 0.044f * s, oy + 0.448f * s, cx, oy + 0.456f * s)
                cubicTo(cx - 0.044f * s, oy + 0.448f * s, cx - 0.056f * s, oy + 0.406f * s, cx - 0.036f * s, oy + 0.356f * s)
                close()
            }
            drawPath(
                path = snout,
                brush = Brush.radialGradient(
                    colors = listOf(skinLight, skin, skinDark.copy(alpha = 0.88f)),
                    center = Offset(cx - 0.010f * s, oy + 0.384f * s),
                    radius = 0.068f * s
                )
            )
            drawPath(snout, skinDark.copy(alpha = 0.80f), style = Stroke(s * 0.012f, join = StrokeJoin.Round))
            drawLine(
                color = Color.White.copy(alpha = 0.62f),
                start = Offset(cx - 0.010f * s, oy + 0.362f * s),
                end = Offset(cx - 0.012f * s, oy + 0.418f * s),
                strokeWidth = s * 0.009f,
                cap = StrokeCap.Round
            )
            // Rare explorer nose-tip twinkle gleam
            val noseTwinkle = if (anim.isAnimated) 0.45f + 0.55f * ((sin(anim.sparklePhase * 2f * PI.toFloat()) + 1f) * 0.5f) else 0.88f
            drawFourPointSparkle(Offset(cx - 0.014f * s, oy + 0.366f * s), 0.014f * s * noseTwinkle, Color(0xFFFFF8D6).copy(alpha = 0.90f * noseTwinkle))
        }

        FrogHeadStyle.MOSSY_CREST -> {
            // Cute twin mossy leaf-tuft brow sprouts nestled neatly on the forehead (below headTopY)
            val leafLight = lerp(skinLight, Color(0xFF86EFAC), 0.42f)
            listOf(-1f, 1f).forEach { dir ->
                val sprout = Path().apply {
                    moveTo(cx + dir * 0.010f * s, oy + 0.336f * s)
                    quadraticTo(cx + dir * 0.048f * s, oy + 0.296f * s, cx + dir * 0.064f * s, oy + 0.318f * s)
                    quadraticTo(cx + dir * 0.044f * s, oy + 0.344f * s, cx + dir * 0.010f * s, oy + 0.336f * s)
                    close()
                }
                drawPath(sprout, leafLight)
                drawPath(sprout, skinDark, style = Stroke(s * 0.008f, join = StrokeJoin.Round))
            }
        }

        FrogHeadStyle.HORNED_PACMAN -> {
            // Sculpted angular horned brow-shield ridges connecting down from the horns
            listOf(-1f, 1f).forEach { dir ->
                drawLine(
                    color = skinDark.copy(alpha = 0.48f),
                    start = Offset(cx + dir * 0.092f * s, oy + 0.362f * s),
                    end = Offset(cx + dir * 0.030f * s, oy + 0.376f * s),
                    strokeWidth = s * 0.012f,
                    cap = StrokeCap.Round
                )
            }
        }

        FrogHeadStyle.CROWNED_TOAD -> {
            // Prominent sculpted golden-ivory cranial crown ridge & forehead diamond crest!
            val ridgeColor = lerp(skinLight, Color(0xFFFFE599), 0.48f)
            val bridge = Path().apply {
                moveTo(lx + 0.032f * s, eyeY + 0.036f * s)
                quadraticTo(cx - 0.042f * s, eyeY + 0.002f * s, cx, eyeY - 0.022f * s)
                quadraticTo(cx + 0.042f * s, eyeY + 0.002f * s, rx - 0.032f * s, eyeY + 0.036f * s)
            }
            drawPath(bridge, skinDark.copy(alpha = 0.72f), style = Stroke(s * 0.025f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(bridge, ridgeColor, style = Stroke(s * 0.014f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            // Regal cranial diamond stud
            val dy = eyeY + 0.010f * s
            val r = 0.020f * s
            val stud = Path().apply {
                moveTo(cx, dy - r)
                lineTo(cx + r * 0.80f, dy)
                lineTo(cx, dy + r)
                lineTo(cx - r * 0.80f, dy)
                close()
            }
            drawPath(stud, ridgeColor)
            drawPath(stud, skinDark.copy(alpha = 0.65f), style = Stroke(s * 0.007f, join = StrokeJoin.Round))
            val studTw = if (anim.isAnimated) 0.55f + 0.45f * ((sin(anim.sparklePhase * 2f * PI.toFloat()) + 1f) * 0.5f) else 0.92f
            drawFourPointSparkle(Offset(cx, dy), 0.017f * s * studTw, Color.White.copy(alpha = 0.92f * studTw))
        }

        FrogHeadStyle.AXOLOTL_GILL -> {
            // Shimmering translucent water-sprite brow finlet & luminous cheek pearls
            val finColor = lerp(cheek, Color(0xFFFFD6E8), 0.45f)
            val browFin = Path().apply {
                moveTo(cx - 0.054f * s, oy + 0.326f * s)
                quadraticTo(cx - 0.024f * s, oy + 0.292f * s, cx, oy + 0.308f * s)
                quadraticTo(cx + 0.024f * s, oy + 0.292f * s, cx + 0.054f * s, oy + 0.326f * s)
                quadraticTo(cx, oy + 0.336f * s, cx - 0.054f * s, oy + 0.326f * s)
                close()
            }
            drawPath(browFin, finColor.copy(alpha = 0.75f))
            drawPath(browFin, skinDark.copy(alpha = 0.45f), style = Stroke(s * 0.007f, join = StrokeJoin.Round))
            listOf(-1f, 1f).forEach { dir ->
                drawCircle(Color.White.copy(alpha = 0.72f), 0.010f * s, Offset(cx + dir * 0.172f * s, oy + 0.428f * s))
                drawCircle(finColor.copy(alpha = 0.80f), 0.007f * s, Offset(cx + dir * 0.198f * s, oy + 0.448f * s))
            }
        }

        FrogHeadStyle.LOTUS_BLOOM -> {
            // Blooming lotus brow bud + glowing golden pollen stamens
            val budPetal = Color(0xFFFFB3D9)
            val budDeep = Color(0xFFDB2777)
            val bud = Path().apply {
                moveTo(cx, oy + 0.302f * s)
                quadraticTo(cx + 0.044f * s, oy + 0.326f * s, cx, oy + 0.352f * s)
                quadraticTo(cx - 0.044f * s, oy + 0.326f * s, cx, oy + 0.302f * s)
                close()
            }
            drawPath(bud, Brush.verticalGradient(listOf(Color.White, budPetal, budDeep), oy + 0.302f * s, oy + 0.352f * s))
            drawPath(bud, budDeep.copy(alpha = 0.65f), style = Stroke(s * 0.007f, join = StrokeJoin.Round))
            // Shimmering golden pollen dots drifting slightly
            val floatY = if (anim.isAnimated) sin(anim.sparklePhase * 2f * PI.toFloat()) * 0.008f * s else 0f
            listOf(-0.045f, 0.045f).forEach { dx ->
                drawCircle(Color(0xFFFFE66D), 0.009f * s, Offset(cx + dx * s, oy + 0.328f * s + floatY))
            }
        }

        FrogHeadStyle.DRAGON_CREST -> {
            // Animated flowing imperial dragon whiskers sweeping out from the snout + glowing jade brow gem!
            val wave = if (anim.isAnimated) sin(anim.capeWave * 1.15f) * 0.018f * s else 0f
            val whiskerGold = Color(0xFFFFD166)
            val whiskerDark = Color(0xFF9A5B00)
            listOf(-1f, 1f).forEach { dir ->
                val wPath = Path().apply {
                    moveTo(cx + dir * 0.115f * s, oy + 0.432f * s)
                    cubicTo(
                        cx + dir * 0.220f * s, oy + 0.415f * s - wave * 0.5f,
                        cx + dir * 0.275f * s, oy + 0.482f * s + wave,
                        cx + dir * 0.335f * s, oy + 0.448f * s - wave
                    )
                }
                drawPath(wPath, whiskerDark, style = Stroke(s * 0.020f, cap = StrokeCap.Round))
                drawPath(wPath, whiskerGold, style = Stroke(s * 0.011f, cap = StrokeCap.Round))
                drawCircle(Color(0xFFFFF5B8), 0.011f * s, Offset(cx + dir * 0.335f * s, oy + 0.448f * s - wave))
            }
            // Sculpted glowing jade forehead dragon crest gem
            val gemY = eyeY + 0.014f * s
            val gem = Path().apply {
                moveTo(cx, gemY - 0.026f * s)
                lineTo(cx + 0.020f * s, gemY)
                lineTo(cx, gemY + 0.026f * s)
                lineTo(cx - 0.020f * s, gemY)
                close()
            }
            drawPath(gem, Color(0xFF34D399))
            drawPath(gem, Color(0xFFFFE66D), style = Stroke(s * 0.007f, join = StrokeJoin.Round))
            drawCircle(Color.White.copy(alpha = 0.85f), 0.006f * s, Offset(cx - 0.004f * s, gemY - 0.006f * s))
        }

        FrogHeadStyle.CELESTIAL_HALO -> {
            // Luminous golden crescent-moon third-eye emblem + sparkling stardust cheek constellation!
            val glow = if (anim.isAnimated) 0.78f + 0.22f * sin(anim.sparklePhase * 2f * PI.toFloat()) else 0.95f
            val moonC = Offset(cx, eyeY + 0.012f * s)
            drawCircle(Color(0xFFFFE66D).copy(alpha = 0.32f * glow), 0.034f * s, moonC)
            drawCircle(Color(0xFFFFF3B0), 0.020f * s, moonC)
            drawCircle(skin, 0.016f * s, Offset(moonC.x + 0.008f * s, moonC.y - 0.004f * s))
            // Twinkling cheek star freckles
            listOf(-1f, 1f).forEach { dir ->
                drawFourPointSparkle(
                    Offset(cx + dir * 0.176f * s, oy + 0.422f * s),
                    0.016f * s * glow,
                    Color(0xFFFFF59D)
                )
                drawCircle(Color(0xFF64DFDF), 0.007f * s, Offset(cx + dir * 0.198f * s, oy + 0.448f * s))
            }
        }
    }

    // 8. Independent Living Expressive Eyes (8 genuinely unique eye styles!)
    drawExpressiveEyes(
        lx = lx,
        rx = rx,
        eyeY = eyeY,
        s = s,
        headStyle = style,
        eyeStyle = eyeStyle,
        skin = skin,
        skinLight = skinLight,
        skinDark = skinDark,
        iris = iris,
        ink = ink,
        anim = anim
    )

    // 9. Soft airbrushed radial-gradient rosy cheeks + glossy cheek highlight
    val cheekR = when (style) {
        FrogHeadStyle.CHEEKY_DART -> 0.062f * s
        FrogHeadStyle.ROUND_RAIN -> 0.056f * s
        FrogHeadStyle.AXOLOTL_GILL -> 0.052f * s
        else -> 0.046f * s
    }
    val cheekY = oy + 0.450f * s
    val cheekSpread = if (style == FrogHeadStyle.CHEEKY_DART || style == FrogHeadStyle.SLEEPY_CHILL) 0.180f * s else 0.165f * s
    listOf(-1f, 1f).forEach { dir ->
        val chCenter = Offset(cx + dir * cheekSpread, cheekY)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(cheek.copy(alpha = 0.74f), cheek.copy(alpha = 0.24f), Color.Transparent),
                center = chCenter,
                radius = cheekR
            ),
            radius = cheekR,
            center = chCenter
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.48f),
            radius = 0.008f * s,
            center = Offset(chCenter.x - dir * 0.012f * s, chCenter.y - 0.010f * s)
        )
    }

    // 10. Sculpted nostrils (shifted right onto the explorer nose tip for LONG_SNOUT!)
    val nostrilY = when (style) {
        FrogHeadStyle.LONG_SNOUT -> oy + 0.424f * s
        FrogHeadStyle.ROUND_RAIN -> oy + 0.412f * s
        else -> oy + 0.398f * s
    }
    val nostrilSpread = if (style == FrogHeadStyle.LONG_SNOUT) 0.017f else 0.032f
    listOf(-nostrilSpread, nostrilSpread).forEach { nx ->
        drawOval(
            color = ink.copy(alpha = 0.72f),
            topLeft = Offset(cx + nx * s - 0.010f * s, nostrilY),
            size = Size(0.020f * s, 0.015f * s)
        )
        drawCircle(
            color = skinLight.copy(alpha = 0.58f),
            radius = 0.0045f * s,
            center = Offset(cx + nx * s, nostrilY - 0.004f * s)
        )
    }

    // 11. Independent Expressive Detailed Mouth (8 genuinely unique mouth styles!)
    drawExpressiveMouth(
        cx = cx,
        oy = oy,
        s = s,
        mouthStyle = mouthStyle,
        ink = ink,
        anim = anim
    )
}

/**
 * Every single one of the 10 [FrogHeadStyle]s has its own dedicated silhouette contour —
 * zero shared fallback branches or plain ovals!
 */
private fun buildSculptedHeadPath(r: Rect, s: Float, style: FrogHeadStyle): Path {
    val cx = r.center.x
    val w = r.width
    val h = r.height
    return when (style) {
        FrogHeadStyle.CLASSIC_DOME -> Path().apply {
            // Classic balanced pond-frog head with gentle rounded brow & friendly cheeks
            moveTo(cx, r.top)
            cubicTo(cx + w * 0.38f, r.top, r.right, r.top + h * 0.34f, r.right - w * 0.02f, r.top + h * 0.66f)
            cubicTo(cx + w * 0.38f, r.bottom + h * 0.02f, cx - w * 0.38f, r.bottom + h * 0.02f, r.left + w * 0.02f, r.top + h * 0.66f)
            cubicTo(r.left, r.top + h * 0.34f, cx - w * 0.38f, r.top, cx, r.top)
            close()
        }

        FrogHeadStyle.SLEEPY_CHILL -> Path().apply {
            // Wide, low-slung relaxed Zen mochi-dome — flat serene crown & wide pillowy lower cheeks
            moveTo(cx, r.top + h * 0.04f)
            cubicTo(cx + w * 0.44f, r.top + h * 0.02f, r.right + 0.014f * s, r.top + h * 0.36f, r.right + 0.008f * s, r.bottom - h * 0.24f)
            cubicTo(cx + w * 0.46f, r.bottom + h * 0.05f, cx - w * 0.46f, r.bottom + h * 0.05f, r.left - 0.008f * s, r.bottom - h * 0.24f)
            cubicTo(r.left - 0.014f * s, r.top + h * 0.36f, cx - w * 0.44f, r.top + h * 0.02f, cx, r.top + h * 0.04f)
            close()
        }

        FrogHeadStyle.ROUND_RAIN -> Path().apply {
            // Ultra-round plush pebble dome with domed crown and chubby teardrop bottom
            moveTo(cx, r.top - h * 0.04f)
            cubicTo(cx + w * 0.46f, r.top - h * 0.02f, r.right + 0.012f * s, r.top + h * 0.44f, r.right - w * 0.01f, r.bottom - h * 0.16f)
            cubicTo(cx + w * 0.38f, r.bottom + h * 0.08f, cx - w * 0.38f, r.bottom + h * 0.08f, r.left + w * 0.01f, r.bottom - h * 0.16f)
            cubicTo(r.left - 0.012f * s, r.top + h * 0.44f, cx - w * 0.46f, r.top - h * 0.02f, cx, r.top - h * 0.04f)
            close()
        }

        FrogHeadStyle.BIG_EYED_TREE -> Path().apply {
            // Delicate, slender rainforest tree-frog heart-tapered V-chin silhouette
            moveTo(cx, r.top + h * 0.05f)
            cubicTo(cx + w * 0.36f, r.top + h * 0.02f, r.right - w * 0.02f, r.top + h * 0.36f, r.right - w * 0.10f, r.top + h * 0.72f)
            cubicTo(cx + w * 0.24f, r.bottom + h * 0.03f, cx - w * 0.24f, r.bottom + h * 0.03f, r.left + w * 0.10f, r.top + h * 0.72f)
            cubicTo(r.left + w * 0.02f, r.top + h * 0.36f, cx - w * 0.36f, r.top + h * 0.02f, cx, r.top + h * 0.05f)
            close()
        }

        FrogHeadStyle.CHEEKY_DART -> Path().apply {
            // Playful chipmunk-puffed lower cheeks with tucked temple waist & cute dimpled chin
            moveTo(cx, r.top)
            cubicTo(cx + w * 0.32f, r.top, r.right - w * 0.08f, r.top + h * 0.24f, r.right - w * 0.04f, r.top + h * 0.44f)
            cubicTo(r.right + 0.020f * s, r.top + h * 0.56f, r.right + 0.016f * s, r.bottom - h * 0.14f, cx + w * 0.28f, r.bottom + h * 0.02f)
            quadraticTo(cx, r.bottom + h * 0.06f, cx - w * 0.28f, r.bottom + h * 0.02f)
            cubicTo(r.left - 0.016f * s, r.bottom - h * 0.14f, r.left - 0.020f * s, r.top + h * 0.56f, r.left + w * 0.04f, r.top + h * 0.44f)
            cubicTo(r.left + w * 0.08f, r.top + h * 0.24f, cx - w * 0.32f, r.top, cx, r.top)
            close()
        }

        FrogHeadStyle.LONG_SNOUT -> Path().apply {
            // Sleek elongated explorer diamond-snout silhouette tapering to an aerodynamic chin
            moveTo(cx, r.top - h * 0.05f)
            cubicTo(cx + w * 0.30f, r.top - h * 0.02f, r.right, r.top + h * 0.28f, r.right - w * 0.05f, r.top + h * 0.62f)
            cubicTo(cx + w * 0.28f, r.bottom + h * 0.06f, cx - w * 0.28f, r.bottom + h * 0.06f, r.left + w * 0.05f, r.top + h * 0.62f)
            cubicTo(r.left, r.top + h * 0.28f, cx - w * 0.30f, r.top - h * 0.02f, cx, r.top - h * 0.05f)
            close()
        }

        FrogHeadStyle.MOSSY_CREST -> Path().apply {
            // Organic scalloped botanical woodland contour with leafy brow wave
            moveTo(cx, r.top - h * 0.03f)
            quadraticTo(cx + w * 0.18f, r.top + h * 0.04f, cx + w * 0.34f, r.top + h * 0.04f)
            cubicTo(r.right + 0.008f * s, r.top + h * 0.26f, r.right + 0.006f * s, r.top + h * 0.66f, r.right - w * 0.08f, r.bottom - h * 0.14f)
            cubicTo(cx + w * 0.32f, r.bottom + h * 0.04f, cx - w * 0.32f, r.bottom + h * 0.04f, r.left + w * 0.08f, r.bottom - h * 0.14f)
            cubicTo(r.left - 0.006f * s, r.top + h * 0.66f, r.left - 0.008f * s, r.top + h * 0.26f, cx - w * 0.34f, r.top + h * 0.04f)
            quadraticTo(cx - w * 0.18f, r.top + h * 0.04f, cx, r.top - h * 0.03f)
            close()
        }

        FrogHeadStyle.HORNED_PACMAN -> Path().apply {
            // Broad, low, wide-jawed Pacman frog trapezoid-bowl silhouette
            moveTo(cx, r.top)
            cubicTo(cx + w * 0.34f, r.top, r.right + 0.016f * s, r.top + h * 0.36f, r.right - w * 0.02f, r.bottom - h * 0.20f)
            cubicTo(cx + w * 0.42f, r.bottom + h * 0.05f, cx - w * 0.42f, r.bottom + h * 0.05f, r.left + w * 0.02f, r.bottom - h * 0.20f)
            cubicTo(r.left - 0.016f * s, r.top + h * 0.36f, cx - w * 0.34f, r.top, cx, r.top)
            close()
        }

        FrogHeadStyle.CROWNED_TOAD -> Path().apply {
            // Regal angular toad silhouette with sculpted high brow crown & strong jaw cheekbones
            moveTo(cx, r.top - h * 0.05f)
            lineTo(cx + w * 0.32f, r.top + h * 0.03f)
            cubicTo(r.right + 0.006f * s, r.top + h * 0.28f, r.right + 0.008f * s, r.top + h * 0.66f, r.right - w * 0.06f, r.bottom - h * 0.12f)
            cubicTo(cx + w * 0.30f, r.bottom + h * 0.04f, cx - w * 0.30f, r.bottom + h * 0.04f, r.left + w * 0.06f, r.bottom - h * 0.12f)
            cubicTo(r.left - 0.008f * s, r.top + h * 0.66f, r.left - 0.006f * s, r.top + h * 0.28f, cx - w * 0.32f, r.top + h * 0.03f)
            close()
        }

        FrogHeadStyle.AXOLOTL_GILL -> Path().apply {
            // Smooth, soft aquatic-sprite oval-teardrop face tapering gently toward the gills
            moveTo(cx, r.top + h * 0.02f)
            cubicTo(cx + w * 0.40f, r.top, r.right, r.top + h * 0.30f, r.right - w * 0.04f, r.top + h * 0.64f)
            cubicTo(cx + w * 0.34f, r.bottom + h * 0.04f, cx - w * 0.34f, r.bottom + h * 0.04f, r.left + w * 0.04f, r.top + h * 0.64f)
            cubicTo(r.left, r.top + h * 0.30f, cx - w * 0.40f, r.top, cx, r.top + h * 0.02f)
            close()
        }

        FrogHeadStyle.LOTUS_BLOOM -> Path().apply {
            // Serene botanical lotus-bud face with gracefully curved tapered petals cheeks
            moveTo(cx, r.top - h * 0.02f)
            cubicTo(cx + w * 0.36f, r.top + h * 0.02f, r.right - w * 0.01f, r.top + h * 0.34f, r.right - w * 0.03f, r.top + h * 0.62f)
            cubicTo(cx + w * 0.36f, r.bottom + h * 0.05f, cx - w * 0.36f, r.bottom + h * 0.05f, r.left + w * 0.03f, r.top + h * 0.62f)
            cubicTo(r.left + w * 0.01f, r.top + h * 0.34f, cx - w * 0.36f, r.top + h * 0.02f, cx, r.top - h * 0.02f)
            close()
        }

        FrogHeadStyle.DRAGON_CREST -> Path().apply {
            // Fierce cute imperial dragon-frog skull with sculpted angular cheekbones & proud chin
            moveTo(cx, r.top - h * 0.04f)
            lineTo(cx + w * 0.35f, r.top + h * 0.06f)
            cubicTo(r.right + 0.012f * s, r.top + h * 0.32f, r.right + 0.008f * s, r.top + h * 0.58f, r.right - w * 0.09f, r.bottom - h * 0.14f)
            quadraticTo(cx, r.bottom + h * 0.08f, r.left + w * 0.09f, r.bottom - h * 0.14f)
            cubicTo(r.left - 0.008f * s, r.top + h * 0.58f, r.left - 0.012f * s, r.top + h * 0.32f, cx - w * 0.35f, r.top + h * 0.06f)
            close()
        }

        FrogHeadStyle.CELESTIAL_HALO -> Path().apply {
            // Sleek luminous star-sovereign oval contour with gently peaked astral brow
            moveTo(cx, r.top - h * 0.03f)
            cubicTo(cx + w * 0.38f, r.top + h * 0.01f, r.right, r.top + h * 0.32f, r.right - w * 0.05f, r.top + h * 0.68f)
            cubicTo(cx + w * 0.30f, r.bottom + h * 0.05f, cx - w * 0.30f, r.bottom + h * 0.05f, r.left + w * 0.05f, r.top + h * 0.68f)
            cubicTo(r.left, r.top + h * 0.32f, cx - w * 0.38f, r.top + h * 0.01f, cx, r.top - h * 0.03f)
            close()
        }
    }
}

private fun DrawScope.drawLotusBloomPetals(
    headRect: Rect,
    s: Float,
    cheek: Color,
    skinDark: Color,
    anim: FrogAnimationState
) {
    val petalOuter = Color(0xFFF472B6)
    val petalInner = Color(0xFFFCE7F3)
    val petalEdge = Color(0xFFBE185D)
    val breathe = if (anim.isAnimated) sin(anim.sparklePhase * 2f * PI.toFloat()) * 4.5f else 0f
    val cx = headRect.center.x
    val halfW = headRect.width * 0.45f

    listOf(-1f, 1f).forEach { dir ->
        val petals = listOf(
            Triple(0.24f, 0.115f, -34f),
            Triple(0.46f, 0.132f, -4f),
            Triple(0.68f, 0.106f, 24f)
        )
        petals.forEachIndexed { idx, (yFrac, lenNorm, baseDeg) ->
            val root = Offset(cx + dir * (halfW - 0.012f * s), headRect.top + headRect.height * yFrac)
            val ang = dir * (baseDeg + breathe * (0.8f + idx * 0.15f))
            rotate(degrees = ang, pivot = root) {
                val p = Path().apply {
                    moveTo(root.x, root.y - 0.026f * s)
                    cubicTo(
                        root.x + dir * lenNorm * 0.55f * s, root.y - 0.052f * s,
                        root.x + dir * lenNorm * 0.90f * s, root.y - 0.026f * s,
                        root.x + dir * lenNorm * s, root.y
                    )
                    cubicTo(
                        root.x + dir * lenNorm * 0.90f * s, root.y + 0.026f * s,
                        root.x + dir * lenNorm * 0.55f * s, root.y + 0.052f * s,
                        root.x, root.y + 0.026f * s
                    )
                    close()
                }
                drawPath(
                    path = p,
                    brush = Brush.linearGradient(
                        colors = listOf(petalOuter, lerp(petalInner, cheek, 0.25f), Color.White),
                        start = root,
                        end = Offset(root.x + dir * lenNorm * s, root.y)
                    )
                )
                drawPath(p, petalEdge.copy(alpha = 0.72f), style = Stroke(s * 0.009f, join = StrokeJoin.Round))
            }
        }
    }
    // Floating pink-gold lotus pollen sparkles rising gently strictly above the head!
    val drift = if (anim.isAnimated) anim.sparklePhase else 0.4f
    listOf(
        Triple(-0.22f, 0.04f, 0.0f),
        Triple(0.22f, 0.06f, 0.45f),
        Triple(0.0f, -0.06f, 0.72f)
    ).forEachIndexed { idx, (dx, dy, off) ->
        val cyc = (drift + off) % 1f
        val tw = 0.50f + 0.50f * ((sin(cyc * 2f * PI.toFloat()) + 1f) * 0.5f)
        val px = cx + dx * s
        val py = headRect.top + (dy - cyc * 0.08f) * s
        val col = if (idx == 2) Color(0xFFFFB3D9) else Color(0xFFFFE66D)
        drawFourPointSparkle(Offset(px, py), 0.020f * s * tw, col.copy(alpha = 0.92f * tw))
    }
}

private fun DrawScope.drawDragonHornsAndEars(
    cx: Float,
    oy: Float,
    s: Float,
    skinLight: Color,
    skinDark: Color,
    anim: FrogAnimationState
) {
    val glow = if (anim.isAnimated) 0.78f + 0.22f * sin(anim.sparklePhase * 2f * PI.toFloat()) else 0.95f
    val hornGold = Color(0xFFFFCA3A)
    val hornTip = Color(0xFFFFF8D6)
    val hornDark = Color(0xFF92400E)

    listOf(-1f, 1f).forEach { dir ->
        // Sweeping royal jade-gold antler horn curving gracefully outward
        val horn = Path().apply {
            moveTo(cx + dir * 0.165f * s, oy + 0.296f * s)
            cubicTo(cx + dir * 0.255f * s, oy + 0.242f * s, cx + dir * 0.275f * s, oy + 0.172f * s, cx + dir * 0.315f * s, oy + 0.148f * s)
            cubicTo(cx + dir * 0.295f * s, oy + 0.205f * s, cx + dir * 0.278f * s, oy + 0.268f * s, cx + dir * 0.232f * s, oy + 0.326f * s)
            close()
        }
        drawPath(
            path = horn,
            brush = Brush.linearGradient(
                colors = listOf(hornDark, hornGold, hornTip),
                start = Offset(cx + dir * 0.18f * s, oy + 0.31f * s),
                end = Offset(cx + dir * 0.31f * s, oy + 0.15f * s)
            )
        )
        drawPath(horn, hornDark, style = Stroke(s * 0.012f, join = StrokeJoin.Round))

        // Secondary swept dragon cheek fin behind temples
        val fin = Path().apply {
            moveTo(cx + dir * 0.235f * s, oy + 0.356f * s)
            quadraticTo(cx + dir * 0.338f * s, oy + 0.340f * s, cx + dir * 0.352f * s, oy + 0.398f * s)
            quadraticTo(cx + dir * 0.300f * s, oy + 0.422f * s, cx + dir * 0.242f * s, oy + 0.430f * s)
            close()
        }
        drawPath(fin, lerp(skinLight, Color(0xFFFFD166), 0.38f))
        drawPath(fin, skinDark, style = Stroke(s * 0.010f, join = StrokeJoin.Round))

        // Glowing ember spark floating right off each horn tip!
        val tipPt = Offset(cx + dir * 0.322f * s, oy + (0.136f - glow * 0.014f) * s)
        drawFourPointSparkle(tipPt, 0.022f * s * glow, Color(0xFFFFE66D).copy(alpha = 0.94f * glow))
    }
}

private fun DrawScope.drawCelestialCrownHalo(
    cx: Float,
    oy: Float,
    s: Float,
    anim: FrogAnimationState
) {
    val phase = anim.sparklePhase
    val bob = if (anim.isAnimated) sin(phase * 2f * PI.toFloat()) * 0.012f * s else 0f
    val haloY = oy + 0.168f * s + bob
    val rx = 0.225f * s
    val ry = 0.052f * s

    // Soft radiant golden-cyan halo aura
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x66FFE66D), Color(0x2864DFDF), Color.Transparent),
            center = Offset(cx, haloY),
            radius = rx * 1.35f
        ),
        topLeft = Offset(cx - rx * 1.3f, haloY - ry * 2.2f),
        size = Size(rx * 2.6f, ry * 4.4f)
    )
    // Luminous double golden celestial ring
    drawOval(
        brush = Brush.sweepGradient(
            colors = listOf(Color(0xFFFFE66D), Color(0xFF64DFDF), Color.White, Color(0xFFFFB703), Color(0xFFFFE66D)),
            center = Offset(cx, haloY)
        ),
        topLeft = Offset(cx - rx, haloY - ry),
        size = Size(rx * 2f, ry * 2f),
        style = Stroke(width = s * 0.016f)
    )
    // Orbiting twin astral moons gliding smoothly around the halo!
    val orbitAng = if (anim.isAnimated) anim.ripplePhase * 2f * PI.toFloat() else 0.55f
    listOf(0f, PI.toFloat()).forEachIndexed { idx, offset ->
        val a = orbitAng + offset
        val mx = cx + cos(a) * rx
        val my = haloY + sin(a) * ry
        val starCol = if (idx == 0) Color(0xFFFFF59D) else Color(0xFF64DFDF)
        drawFourPointSparkle(Offset(mx, my), 0.028f * s, starCol)
        drawCircle(Color.White, 0.008f * s, Offset(mx, my))
    }
}

private fun DrawScope.drawToadParotoidGlands(
    headRect: Rect,
    s: Float,
    skin: Color,
    skinLight: Color,
    skinDark: Color,
    anim: FrogAnimationState
) {
    val cx = headRect.center.x
    val halfW = headRect.width * 0.46f
    val ridgeTint = lerp(skin, Color(0xFFFFE599), 0.16f)
    listOf(-1f, 1f).forEach { dir ->
        val gx = cx + dir * halfW
        val gy = headRect.top + headRect.height * 0.32f
        rotate(degrees = dir * 24f, pivot = Offset(gx, gy)) {
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(skinLight, ridgeTint, skinDark),
                    center = Offset(gx - dir * 0.012f * s, gy - 0.012f * s),
                    radius = 0.068f * s
                ),
                topLeft = Offset(gx - 0.036f * s, gy - 0.056f * s),
                size = Size(0.072f * s, 0.112f * s)
            )
            drawOval(
                color = skinDark,
                topLeft = Offset(gx - 0.036f * s, gy - 0.056f * s),
                size = Size(0.072f * s, 0.112f * s),
                style = Stroke(s * 0.012f)
            )
        }
    }
    // Legendary royal crest glow & hovering golden crown sparkles strictly above the head!
    val phase = anim.sparklePhase
    val pulse = if (anim.isAnimated) 0.75f + 0.25f * sin(phase * 2f * PI.toFloat()) else 0.94f
    val crownY = headRect.top - 0.052f * s
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x55FFE66D).copy(alpha = 0.48f * pulse), Color.Transparent),
            center = Offset(cx, crownY),
            radius = 0.18f * s
        ),
        topLeft = Offset(cx - 0.18f * s, crownY - 0.065f * s),
        size = Size(0.36f * s, 0.13f * s)
    )
    listOf(
        Triple(-0.115f, 0.018f, 0.0f),
        Triple(0f, -0.022f, 0.35f),
        Triple(0.115f, 0.018f, 0.70f)
    ).forEach { (dx, dy, off) ->
        val cyc = if (anim.isAnimated) (phase + off) % 1f else 0.42f
        val tw = 0.50f + 0.50f * ((sin(cyc * 2f * PI.toFloat()) + 1f) * 0.5f)
        drawFourPointSparkle(
            Offset(cx + dx * s, crownY + dy * s - cyc * 0.016f * s),
            0.022f * s * tw,
            Color(0xFFFFE66D).copy(alpha = 0.95f * tw)
        )
    }
}

private fun DrawScope.drawAxolotlSideGills(
    cx: Float,
    oy: Float,
    s: Float,
    cheek: Color,
    skinLight: Color,
    skinDark: Color,
    anim: FrogAnimationState
) {
    val gillBase = lerp(cheek, Color(0xFFFF6B9D), 0.45f)
    val gillTip = lerp(gillBase, Color(0xFFFFD6E8), 0.55f)
    val gillOutline = lerp(skinDark, Color(0xFF9D174D), 0.55f)
    val swayBase = sin(anim.capeWave * 0.9f) * 5.5f

    listOf(-1f, 1f).forEach { dir ->
        val stalks = listOf(
            Triple(0.398f, -24f, 0.122f),
            Triple(0.436f, -3f, 0.136f),
            Triple(0.474f, 19f, 0.116f)
        )
        stalks.forEachIndexed { idx, (yNorm, angleDeg, lenNorm) ->
            val root = Offset(cx + dir * 0.232f * s, oy + yNorm * s)
            val animDeg = dir * (angleDeg + swayBase * (0.7f + idx * 0.22f))
            rotate(degrees = animDeg, pivot = root) {
                val endX = root.x + dir * lenNorm * s
                for (f in 1..3) {
                    val t = f / 3.4f
                    val fx = root.x + dir * (lenNorm * s * t)
                    drawOval(
                        color = gillTip,
                        topLeft = Offset(fx - 0.016f * s, root.y - 0.025f * s),
                        size = Size(0.032f * s, 0.050f * s)
                    )
                    drawOval(
                        color = gillOutline.copy(alpha = 0.55f),
                        topLeft = Offset(fx - 0.016f * s, root.y - 0.025f * s),
                        size = Size(0.032f * s, 0.050f * s),
                        style = Stroke(s * 0.006f)
                    )
                }
                drawLine(gillOutline, root, Offset(endX, root.y), s * 0.026f, StrokeCap.Round)
                drawLine(gillBase, root, Offset(endX, root.y), s * 0.016f, StrokeCap.Round)
                drawCircle(gillTip, 0.016f * s, Offset(endX, root.y))
                drawCircle(skinLight.copy(alpha = 0.65f), 0.006f * s, Offset(endX - dir * 0.004f * s, root.y - 0.004f * s))
            }
        }
    }

    // Mythic water-sprite luminous aqua-pink pearl bubbles & magic sparkles floating above the head!
    val phase = anim.sparklePhase
    listOf(
        Triple(-0.18f, 0.20f, 0.0f),
        Triple(0.18f, 0.19f, 0.34f),
        Triple(-0.07f, 0.15f, 0.62f),
        Triple(0.08f, 0.16f, 0.85f)
    ).forEachIndexed { idx, (dx, yNorm, off) ->
        val cyc = if (anim.isAnimated) (phase + off) % 1f else 0.40f
        val tw = 0.52f + 0.48f * ((sin(cyc * 2f * PI.toFloat()) + 1f) * 0.5f)
        val pt = Offset(cx + dx * s + sin(cyc * 2f * PI.toFloat()) * 0.012f * s, oy + (yNorm - cyc * 0.045f) * s)
        if (idx % 2 == 0) {
            drawCircle(Color(0x8864DFDF).copy(alpha = 0.72f * tw), 0.015f * s, pt)
            drawCircle(Color.White.copy(alpha = 0.90f * tw), 0.015f * s, pt, style = Stroke(s * 0.005f))
            drawCircle(Color.White.copy(alpha = 0.92f * tw), 0.005f * s, Offset(pt.x - 0.004f * s, pt.y - 0.004f * s))
        } else {
            drawFourPointSparkle(pt, 0.022f * s * tw, Color(0xFFFFB3D9).copy(alpha = 0.95f * tw))
        }
    }
}

private fun DrawScope.drawMossyEarFrills(
    headRect: Rect,
    s: Float,
    skin: Color,
    skinLight: Color,
    skinDark: Color,
    patColor: Color,
    anim: FrogAnimationState
) {
    val leafLight = lerp(skinLight, Color(0xFF86EFAC), 0.42f)
    val leafMid = lerp(skin, patColor, 0.20f)
    val cx = headRect.center.x
    val halfW = headRect.width * 0.48f
    val rustle = if (anim.isAnimated) sin(anim.capeWave * 0.8f) * 3.5f else 0f

    listOf(-1f, 1f).forEach { dir ->
        val tufts = listOf(
            Triple(0.28f, 0.066f, -18f),
            Triple(0.50f, 0.076f, 2f),
            Triple(0.72f, 0.058f, 20f)
        )
        tufts.forEach { (yFrac, lenNorm, tilt) ->
            val root = Offset(cx + dir * (halfW - 0.012f * s), headRect.top + headRect.height * yFrac)
            rotate(degrees = dir * (tilt + rustle), pivot = root) {
                val frond = Path().apply {
                    moveTo(root.x, root.y - 0.024f * s)
                    quadraticTo(root.x + dir * lenNorm * 0.65f * s, root.y - 0.036f * s, root.x + dir * lenNorm * s, root.y)
                    quadraticTo(root.x + dir * lenNorm * 0.60f * s, root.y + 0.034f * s, root.x, root.y + 0.024f * s)
                    close()
                }
                drawPath(
                    path = frond,
                    brush = Brush.linearGradient(
                        colors = listOf(leafMid, leafLight),
                        start = root,
                        end = Offset(root.x + dir * lenNorm * s, root.y)
                    )
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.45f),
                    start = root,
                    end = Offset(root.x + dir * lenNorm * 0.72f * s, root.y),
                    strokeWidth = s * 0.006f,
                    cap = StrokeCap.Round
                )
                drawPath(frond, skinDark, style = Stroke(s * 0.010f, join = StrokeJoin.Round))
            }
        }
    }
    // Rare glowing emerald leaf spores floating gently above the mossy crest!
    val phase = anim.sparklePhase
    listOf(-0.09f to 0.1f, 0.09f to 0.6f).forEach { (dx, off) ->
        val cyc = if (anim.isAnimated) (phase + off) % 1f else 0.45f
        val tw = 0.45f + 0.55f * ((sin(cyc * 2f * PI.toFloat()) + 1f) * 0.5f)
        val pt = Offset(cx + dx * s, headRect.top - (0.045f + cyc * 0.035f) * s)
        drawCircle(Color(0xFF86EFAC).copy(alpha = 0.85f * tw), 0.011f * s, pt)
        drawCircle(Color.White.copy(alpha = 0.85f * tw), 0.004f * s, pt)
    }
}

private fun DrawScope.drawExpressiveEyes(
    lx: Float,
    rx: Float,
    eyeY: Float,
    s: Float,
    headStyle: FrogHeadStyle,
    eyeStyle: FrogEyeStyle,
    skin: Color,
    skinLight: Color,
    skinDark: Color,
    iris: Color,
    ink: Color,
    anim: FrogAnimationState
) {
    val lookDx = anim.pupilLookX * 0.014f * s
    val lookDy = anim.pupilLookY * 0.010f * s
    val phase = anim.sparklePhase

    val baseIrisR = when (headStyle) {
        FrogHeadStyle.BIG_EYED_TREE -> 0.079f * s
        FrogHeadStyle.ROUND_RAIN -> 0.055f * s
        FrogHeadStyle.SLEEPY_CHILL -> 0.060f * s
        else -> 0.065f * s
    }
    val basePupilR = when (headStyle) {
        FrogHeadStyle.BIG_EYED_TREE -> 0.049f * s
        FrogHeadStyle.ROUND_RAIN -> 0.037f * s
        FrogHeadStyle.SLEEPY_CHILL -> 0.036f * s
        else -> 0.040f * s
    }

    listOf(lx, rx).forEachIndexed { eyeIdx, ex ->
        val sideDir = if (eyeIdx == 0) -1f else 1f
        val eyeCenter = Offset(ex, eyeY)
        val eyeClip = Path().apply {
            addOval(Rect(ex - baseIrisR, eyeY - baseIrisR, ex + baseIrisR, eyeY + baseIrisR))
        }

        // Recessed eye socket shadow rim
        drawCircle(skinDark.copy(alpha = 0.46f), baseIrisR + s * 0.007f, eyeCenter)

        // Distinct iris palette per EyeStyle so every style is instantly recognizable
        when (eyeStyle) {
            FrogEyeStyle.RED_EYED_TREE -> {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFFD166), Color(0xFFFF2E4C), Color(0xFF9F1239)),
                        center = Offset(ex - baseIrisR * 0.22f, eyeY - baseIrisR * 0.25f),
                        radius = baseIrisR * 1.25f
                    ),
                    radius = baseIrisR,
                    center = eyeCenter
                )
            }

            FrogEyeStyle.GOLDEN_CAT -> {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFFFBEB), Color(0xFFFFC300), Color(0xFFB45309)),
                        center = Offset(ex - baseIrisR * 0.20f, eyeY - baseIrisR * 0.24f),
                        radius = baseIrisR * 1.25f
                    ),
                    radius = baseIrisR,
                    center = eyeCenter
                )
            }

            FrogEyeStyle.HYPNO_SWIRL -> {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFE0F2FE), Color(0xFF38BDF8), Color(0xFF4F46E5)),
                        center = eyeCenter,
                        radius = baseIrisR * 1.15f
                    ),
                    radius = baseIrisR,
                    center = eyeCenter
                )
            }

            FrogEyeStyle.BUTTON_PEBBLE -> {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF334155), Color(0xFF0F172A), Color(0xFF020617)),
                        center = Offset(ex - baseIrisR * 0.25f, eyeY - baseIrisR * 0.25f),
                        radius = baseIrisR * 1.25f
                    ),
                    radius = baseIrisR,
                    center = eyeCenter
                )
            }

            FrogEyeStyle.HEART_SHINE -> {
                // Warm blush-pink rose tinted iris so Sweet Hearts pops unmistakably!
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFFF5F8), Color(0xFFFFC2D9), Color(0xFFF472B6)),
                        center = Offset(ex - baseIrisR * 0.20f, eyeY - baseIrisR * 0.22f),
                        radius = baseIrisR * 1.28f
                    ),
                    radius = baseIrisR,
                    center = eyeCenter
                )
            }

            FrogEyeStyle.STARRY_SPARKLE -> {
                // Deep twilight-indigo cosmos iris so Starry Eyes shimmers like a night sky!
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF6366F1), Color(0xFF312E81), Color(0xFF0F172A)),
                        center = Offset(ex - baseIrisR * 0.18f, eyeY - baseIrisR * 0.20f),
                        radius = baseIrisR * 1.25f
                    ),
                    radius = baseIrisR,
                    center = eyeCenter
                )
            }

            FrogEyeStyle.SOLAR_FLARE -> {
                // Blazing molten-gold and sunset-orange solar corona iris!
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFFFBEB), Color(0xFFFFB703), Color(0xFFEA580C), Color(0xFF9A3412)),
                        center = eyeCenter,
                        radius = baseIrisR * 1.15f
                    ),
                    radius = baseIrisR,
                    center = eyeCenter
                )
            }

            FrogEyeStyle.PRISM_GEM -> {
                // Animated shifting rainbow-crystal prism iris!
                val shift = if (anim.isAnimated) phase * 360f else 30f
                rotate(degrees = shift, pivot = eyeCenter) {
                    drawCircle(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                Color(0xFFF472B6),
                                Color(0xFFFFE66D),
                                Color(0xFF34D399),
                                Color(0xFF38BDF8),
                                Color(0xFFA855F7),
                                Color(0xFFF472B6)
                            ),
                            center = eyeCenter
                        ),
                        radius = baseIrisR,
                        center = eyeCenter
                    )
                }
            }

            FrogEyeStyle.GALAXY_VORTEX -> {
                // Deep ultraviolet-abyss cosmic vortex iris!
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF7C3AED), Color(0xFF1E1B4B), Color(0xFF020617)),
                        center = eyeCenter,
                        radius = baseIrisR * 1.18f
                    ),
                    radius = baseIrisR,
                    center = eyeCenter
                )
            }

            else -> {
                val baseIris = if (headStyle == FrogHeadStyle.ROUND_RAIN) Color.White else iris
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White, baseIris, lerp(baseIris, Color(0xFFFFD166), 0.28f)),
                        center = Offset(ex - baseIrisR * 0.22f, eyeY - baseIrisR * 0.25f),
                        radius = baseIrisR * 1.25f
                    ),
                    radius = baseIrisR,
                    center = eyeCenter
                )
            }
        }

        clipPath(eyeClip) {
            val pupilYOff = if (eyeStyle == FrogEyeStyle.SLEEPY_ZEN) 0.011f * s else 0f
            val pCenter = Offset(ex + lookDx, eyeY + pupilYOff + lookDy)

            when (eyeStyle) {
                FrogEyeStyle.RED_EYED_TREE -> {
                    val slitW = basePupilR * 0.66f
                    val slitH = baseIrisR * 1.54f
                    drawOval(
                        color = ink,
                        topLeft = Offset(pCenter.x - slitW / 2f, pCenter.y - slitH / 2f),
                        size = Size(slitW, slitH)
                    )
                    drawCircle(Color.White, basePupilR * 0.36f, Offset(pCenter.x - basePupilR * 0.34f, pCenter.y - basePupilR * 0.44f))
                    drawCircle(Color.White.copy(alpha = 0.75f), basePupilR * 0.16f, Offset(pCenter.x + basePupilR * 0.28f, pCenter.y + basePupilR * 0.34f))
                }

                FrogEyeStyle.GOLDEN_CAT -> {
                    // Radiating golden-amber iris flecks with subtle animated metallic shimmer + sharp horizontal slit pupil!
                    val glintShift = if (anim.isAnimated) phase * 360f * 0.25f else 0f
                    rotate(degrees = glintShift, pivot = eyeCenter) {
                        for (i in 0 until 8) {
                            val a = (i * 45.0) * PI / 180.0
                            val p0 = Offset(eyeCenter.x + (cos(a) * baseIrisR * 0.54f).toFloat(), eyeCenter.y + (sin(a) * baseIrisR * 0.54f).toFloat())
                            val p1 = Offset(eyeCenter.x + (cos(a) * baseIrisR * 0.90f).toFloat(), eyeCenter.y + (sin(a) * baseIrisR * 0.90f).toFloat())
                            drawLine(Color(0xFFFFF59D).copy(alpha = 0.72f), p0, p1, s * 0.0065f, StrokeCap.Round)
                        }
                    }
                    val pW = baseIrisR * 1.38f
                    val pH = basePupilR * 0.72f
                    val horizPupil = Path().apply {
                        moveTo(pCenter.x - pW * 0.5f, pCenter.y)
                        quadraticTo(pCenter.x, pCenter.y - pH * 0.72f, pCenter.x + pW * 0.5f, pCenter.y)
                        quadraticTo(pCenter.x, pCenter.y + pH * 0.72f, pCenter.x - pW * 0.5f, pCenter.y)
                        close()
                    }
                    drawPath(horizPupil, ink)
                    drawCircle(Color.White, basePupilR * 0.32f, Offset(pCenter.x - basePupilR * 0.40f, pCenter.y - basePupilR * 0.20f))
                    drawCircle(Color(0xFFFFF59D), basePupilR * 0.16f, Offset(pCenter.x + basePupilR * 0.38f, pCenter.y + basePupilR * 0.16f))
                }

                FrogEyeStyle.STARRY_SPARKLE -> {
                    // Deep cosmos pupil bursting with bright twinkling twin golden & white stars!
                    val bigR = basePupilR * 1.05f
                    drawCircle(Color(0xFF090D24), bigR, pCenter)
                    val tw = if (anim.isAnimated) 0.82f + 0.24f * sin(phase * 2f * PI.toFloat()) else 0.95f
                    val starRot = if (anim.isAnimated) sin(phase * 2f * PI.toFloat()) * 14f else 0f
                    rotate(degrees = starRot, pivot = Offset(pCenter.x - bigR * 0.18f, pCenter.y - bigR * 0.18f)) {
                        drawFourPointSparkle(
                            Offset(pCenter.x - bigR * 0.18f, pCenter.y - bigR * 0.18f),
                            baseIrisR * 0.54f * tw,
                            Color(0xFFFFF59D)
                        )
                    }
                    drawFourPointSparkle(
                        Offset(pCenter.x + bigR * 0.44f, pCenter.y + bigR * 0.34f),
                        baseIrisR * 0.30f * (1.30f - tw * 0.28f),
                        Color.White
                    )
                    drawCircle(Color(0xFF7DD3FC), baseIrisR * 0.13f, Offset(pCenter.x + bigR * 0.36f, pCenter.y - bigR * 0.42f))
                    drawCircle(Color(0xFFF472B6), baseIrisR * 0.10f, Offset(pCenter.x - bigR * 0.46f, pCenter.y + bigR * 0.42f))
                }

                FrogEyeStyle.HYPNO_SWIRL -> {
                    val spin = if (anim.isAnimated) phase * 360f * 0.6f else 22f
                    rotate(degrees = spin, pivot = pCenter) {
                        drawArc(Color.White.copy(alpha = 0.92f), 0f, 250f, false, Offset(pCenter.x - baseIrisR * 0.76f, pCenter.y - baseIrisR * 0.76f), Size(baseIrisR * 1.52f, baseIrisR * 1.52f), style = Stroke(s * 0.013f, cap = StrokeCap.Round))
                        drawArc(Color(0xFFFFF59D).copy(alpha = 0.94f), 140f, 230f, false, Offset(pCenter.x - baseIrisR * 0.46f, pCenter.y - baseIrisR * 0.46f), Size(baseIrisR * 0.92f, baseIrisR * 0.92f), style = Stroke(s * 0.012f, cap = StrokeCap.Round))
                    }
                    drawCircle(ink, basePupilR * 0.46f, pCenter)
                    drawCircle(Color.White, basePupilR * 0.22f, Offset(pCenter.x - basePupilR * 0.16f, pCenter.y - basePupilR * 0.18f))
                }

                FrogEyeStyle.HEART_SHINE -> {
                    val bigR = basePupilR * 1.15f
                    drawCircle(Color(0xFF3B0764), bigR, pCenter)
                    drawCircle(Color(0xFFBE185D).copy(alpha = 0.55f), bigR * 0.68f, Offset(pCenter.x, pCenter.y + bigR * 0.26f))
                    // Gently pulsing bright-pink glowing heart catchlight inside the eye!
                    val heartPulse = if (anim.isAnimated) 0.92f + 0.14f * ((sin(phase * 2f * PI.toFloat()) + 1f) * 0.5f) else 1.0f
                    val hr = baseIrisR * 0.44f * heartPulse
                    val hx = pCenter.x - bigR * 0.12f
                    val hy = pCenter.y - bigR * 0.12f
                    val heart = Path().apply {
                        moveTo(hx, hy + hr * 0.74f)
                        cubicTo(hx - hr * 1.18f, hy + hr * 0.08f, hx - hr * 0.96f, hy - hr * 0.86f, hx, hy - hr * 0.20f)
                        cubicTo(hx + hr * 0.96f, hy - hr * 0.86f, hx + hr * 1.18f, hy + hr * 0.08f, hx, hy + hr * 0.74f)
                        close()
                    }
                    drawPath(heart, Color(0xFFFF7EB6))
                    drawPath(heart, Color.White.copy(alpha = 0.85f), style = Stroke(s * 0.005f, join = StrokeJoin.Round))
                    drawFourPointSparkle(
                        Offset(pCenter.x + bigR * 0.36f, pCenter.y + bigR * 0.30f),
                        bigR * 0.28f * heartPulse,
                        Color.White
                    )
                }

                FrogEyeStyle.BUTTON_PEBBLE -> {
                    drawCircle(Color.White, baseIrisR * 0.32f, Offset(pCenter.x - baseIrisR * 0.28f, pCenter.y - baseIrisR * 0.30f))
                    drawCircle(Color.White.copy(alpha = 0.82f), baseIrisR * 0.14f, Offset(pCenter.x + baseIrisR * 0.28f, pCenter.y + baseIrisR * 0.28f))
                }

                FrogEyeStyle.SLEEPY_ZEN -> {
                    drawCircle(ink, basePupilR * 0.96f, pCenter)
                    drawCircle(Color.White, basePupilR * 0.34f, Offset(pCenter.x - basePupilR * 0.32f, pCenter.y - basePupilR * 0.10f))
                }

                FrogEyeStyle.SOLAR_FLARE -> {
                    // Animated rotating fiery solar flare corona + molten gold ring pupil!
                    val spin = if (anim.isAnimated) phase * 360f * 0.5f else 18f
                    rotate(degrees = spin, pivot = pCenter) {
                        for (i in 0 until 8) {
                            val a = (i * 45.0) * PI / 180.0
                            val p0 = Offset(pCenter.x + (cos(a) * baseIrisR * 0.36f).toFloat(), pCenter.y + (sin(a) * baseIrisR * 0.36f).toFloat())
                            val p1 = Offset(pCenter.x + (cos(a) * baseIrisR * 0.90f).toFloat(), pCenter.y + (sin(a) * baseIrisR * 0.90f).toFloat())
                            drawLine(Color(0xFFFFF59D).copy(alpha = 0.88f), p0, p1, s * 0.010f, StrokeCap.Round)
                        }
                    }
                    drawCircle(Color(0xFF7C2D12), basePupilR * 0.82f, pCenter)
                    drawCircle(Color(0xFFFFE66D), basePupilR * 0.82f, pCenter, style = Stroke(s * 0.008f))
                    drawCircle(Color.White, basePupilR * 0.34f, Offset(pCenter.x - basePupilR * 0.28f, pCenter.y - basePupilR * 0.30f))
                }

                FrogEyeStyle.PRISM_GEM -> {
                    // Cut-diamond polygonal crystal core + animated rainbow gem facets & sparkle!
                    val gemR = basePupilR * 1.08f
                    val diamond = Path().apply {
                        moveTo(pCenter.x, pCenter.y - gemR)
                        lineTo(pCenter.x + gemR * 0.86f, pCenter.y)
                        lineTo(pCenter.x, pCenter.y + gemR)
                        lineTo(pCenter.x - gemR * 0.86f, pCenter.y)
                        close()
                    }
                    drawPath(diamond, Color(0xFF1E1B4B).copy(alpha = 0.78f))
                    drawPath(diamond, Color.White.copy(alpha = 0.90f), style = Stroke(s * 0.008f, join = StrokeJoin.Miter))
                    val gl = if (anim.isAnimated) 0.78f + 0.22f * sin(phase * 2f * PI.toFloat()) else 0.95f
                    drawFourPointSparkle(
                        Offset(pCenter.x - gemR * 0.24f, pCenter.y - gemR * 0.26f),
                        baseIrisR * 0.44f * gl,
                        Color.White
                    )
                    drawCircle(Color(0xFF64DFDF), baseIrisR * 0.14f, Offset(pCenter.x + gemR * 0.34f, pCenter.y + gemR * 0.32f))
                }

                FrogEyeStyle.GALAXY_VORTEX -> {
                    // Spinning twin cosmic spiral arms + orbiting glowing micro-stars!
                    val spin = if (anim.isAnimated) anim.ripplePhase * 360f else 35f
                    rotate(degrees = spin, pivot = pCenter) {
                        drawArc(
                            color = Color(0xFF64DFDF).copy(alpha = 0.92f),
                            startAngle = 0f,
                            sweepAngle = 150f,
                            useCenter = false,
                            topLeft = Offset(pCenter.x - baseIrisR * 0.74f, pCenter.y - baseIrisR * 0.74f),
                            size = Size(baseIrisR * 1.48f, baseIrisR * 1.48f),
                            style = Stroke(s * 0.013f, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = Color(0xFFF472B6).copy(alpha = 0.90f),
                            startAngle = 180f,
                            sweepAngle = 150f,
                            useCenter = false,
                            topLeft = Offset(pCenter.x - baseIrisR * 0.62f, pCenter.y - baseIrisR * 0.62f),
                            size = Size(baseIrisR * 1.24f, baseIrisR * 1.24f),
                            style = Stroke(s * 0.012f, cap = StrokeCap.Round)
                        )
                        drawCircle(Color(0xFFFFF59D), baseIrisR * 0.14f, Offset(pCenter.x + baseIrisR * 0.56f, pCenter.y - baseIrisR * 0.28f))
                        drawCircle(Color.White, baseIrisR * 0.12f, Offset(pCenter.x - baseIrisR * 0.52f, pCenter.y + baseIrisR * 0.30f))
                    }
                    drawCircle(Color(0xFF020617), basePupilR * 0.50f, pCenter)
                    drawFourPointSparkle(pCenter, baseIrisR * 0.36f, Color.White)
                }

                FrogEyeStyle.BRIGHT_POND -> {
                    drawCircle(ink, basePupilR, pCenter)
                    drawCircle(
                        color = Color(0xFF334155).copy(alpha = 0.55f),
                        radius = basePupilR * 0.55f,
                        center = Offset(pCenter.x + basePupilR * 0.20f, pCenter.y + basePupilR * 0.24f)
                    )
                    drawCircle(Color.White, basePupilR * 0.42f, Offset(pCenter.x - basePupilR * 0.36f, pCenter.y - basePupilR * 0.38f))
                    drawCircle(Color.White.copy(alpha = 0.85f), basePupilR * 0.20f, Offset(pCenter.x + basePupilR * 0.36f, pCenter.y + basePupilR * 0.34f))
                }
            }

            // Relaxed half-eyelid for SLEEPY_ZEN + smooth animated blink sweep for ALL eye styles!
            val baseClosed = if (eyeStyle == FrogEyeStyle.SLEEPY_ZEN) 0.50f else 0f
            val lidCover = (baseClosed + (1f - baseClosed) * anim.blinkAmount).coerceIn(0f, 1f)
            if (lidCover > 0.01f) {
                val lidBottomY = (eyeY - baseIrisR) + lidCover * (baseIrisR * 2.04f)
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(skinLight, skin),
                        startY = eyeY - baseIrisR,
                        endY = lidBottomY
                    ),
                    topLeft = Offset(ex - baseIrisR * 1.1f, eyeY - baseIrisR * 1.1f),
                    size = Size(baseIrisR * 2.2f, (lidBottomY - (eyeY - baseIrisR * 1.1f)).coerceAtLeast(0f))
                )
                drawLine(
                    color = skinDark,
                    start = Offset(ex - baseIrisR * 1.05f, lidBottomY),
                    end = Offset(ex + baseIrisR * 1.05f, lidBottomY),
                    strokeWidth = s * 0.016f,
                    cap = StrokeCap.Round
                )
            }
        }

        // Cute outer lash accents for HEART_SHINE
        if (eyeStyle == FrogEyeStyle.HEART_SHINE) {
            drawLine(
                color = Color(0xFF9D174D),
                start = Offset(ex + sideDir * baseIrisR * 0.86f, eyeY - baseIrisR * 0.34f),
                end = Offset(ex + sideDir * baseIrisR * 1.16f, eyeY - baseIrisR * 0.56f),
                strokeWidth = s * 0.011f,
                cap = StrokeCap.Round
            )
        }

        // Crisp iris outline ring
        val rimColor = when (eyeStyle) {
            FrogEyeStyle.RED_EYED_TREE -> Color(0xFF881337)
            FrogEyeStyle.GOLDEN_CAT -> Color(0xFF92400E)
            FrogEyeStyle.BUTTON_PEBBLE -> Color(0xFF0F172A)
            FrogEyeStyle.HEART_SHINE -> Color(0xFFBE185D)
            FrogEyeStyle.STARRY_SPARKLE -> Color(0xFF312E81)
            FrogEyeStyle.HYPNO_SWIRL -> Color(0xFF3730A3)
            FrogEyeStyle.SOLAR_FLARE -> Color(0xFFC2410C)
            FrogEyeStyle.PRISM_GEM -> Color(0xFFFFFFFF)
            FrogEyeStyle.GALAXY_VORTEX -> Color(0xFF64DFDF)
            else -> lerp(iris, skinDark, 0.38f)
        }
        drawCircle(rimColor, baseIrisR, eyeCenter, style = Stroke(s * 0.010f))
    }
}

private fun DrawScope.drawExpressiveMouth(
    cx: Float,
    oy: Float,
    s: Float,
    mouthStyle: FrogMouthStyle,
    ink: Color,
    anim: FrogAnimationState
) {
    when (mouthStyle) {
        FrogMouthStyle.GRUMPY_POUT -> {
            drawArc(
                color = ink,
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(cx - 0.094f * s, oy + 0.444f * s),
                size = Size(0.188f * s, 0.082f * s),
                style = Stroke(s * 0.023f, cap = StrokeCap.Round)
            )
            // Adorable sculpted lower-lip pout crease underneath the frown
            drawArc(
                color = ink.copy(alpha = 0.45f),
                startAngle = 215f,
                sweepAngle = 110f,
                useCenter = false,
                topLeft = Offset(cx - 0.044f * s, oy + 0.482f * s),
                size = Size(0.088f * s, 0.032f * s),
                style = Stroke(s * 0.011f, cap = StrokeCap.Round)
            )
            drawCircle(ink.copy(alpha = 0.55f), 0.008f * s, Offset(cx - 0.090f * s, oy + 0.474f * s))
            drawCircle(ink.copy(alpha = 0.55f), 0.008f * s, Offset(cx + 0.090f * s, oy + 0.474f * s))
        }

        FrogMouthStyle.WIDE_PACMAN -> {
            // Huge cheek-to-cheek ecstatic crescent grin with parted bright smile & bold corner creases!
            val grin = Path().apply {
                moveTo(cx - 0.178f * s, oy + 0.444f * s)
                quadraticTo(cx, oy + 0.482f * s, cx + 0.178f * s, oy + 0.444f * s)
                quadraticTo(cx, oy + 0.540f * s, cx - 0.178f * s, oy + 0.444f * s)
                close()
            }
            drawPath(grin, Color(0xFF9F1239))
            clipPath(grin) {
                drawOval(
                    color = Color(0xFFFFFBEB),
                    topLeft = Offset(cx - 0.155f * s, oy + 0.440f * s),
                    size = Size(0.310f * s, 0.042f * s)
                )
            }
            drawPath(grin, ink, style = Stroke(s * 0.019f, join = StrokeJoin.Round, cap = StrokeCap.Round))
            // Rare subtle pearly grin highlight sweep
            val grinGleamX = cx + (if (anim.isAnimated) sin(anim.sparklePhase * 2f * PI.toFloat()) * 0.08f else 0.05f) * s
            drawCircle(Color.White.copy(alpha = 0.85f), 0.010f * s, Offset(grinGleamX, oy + 0.464f * s))
            // Bold joyful cheek smile brackets
            drawArc(ink.copy(alpha = 0.72f), 205f, 105f, false, Offset(cx - 0.194f * s, oy + 0.428f * s), Size(0.036f * s, 0.038f * s), style = Stroke(s * 0.013f, cap = StrokeCap.Round))
            drawArc(ink.copy(alpha = 0.72f), 230f, 105f, false, Offset(cx + 0.158f * s, oy + 0.428f * s), Size(0.036f * s, 0.038f * s), style = Stroke(s * 0.013f, cap = StrokeCap.Round))
        }

        FrogMouthStyle.CHEEKY_BLEP -> {
            drawArc(
                color = ink,
                startAngle = 16f,
                sweepAngle = 148f,
                useCenter = false,
                topLeft = Offset(cx - 0.125f * s, oy + 0.412f * s),
                size = Size(0.250f * s, 0.092f * s),
                style = Stroke(s * 0.022f, cap = StrokeCap.Round)
            )
            val wiggleY = anim.tongueWiggle * 0.009f * s
            val tongue = Path().apply {
                moveTo(cx + 0.004f * s, oy + 0.494f * s)
                quadraticTo(cx + 0.056f * s, oy + 0.574f * s + wiggleY, cx + 0.092f * s, oy + 0.486f * s)
                close()
            }
            drawPath(
                path = tongue,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFF8FAB), Color(0xFFFF5C8A)),
                    startY = oy + 0.486f * s,
                    endY = oy + 0.574f * s
                )
            )
            drawLine(
                color = Color(0xFFC93B5B).copy(alpha = 0.65f),
                start = Offset(cx + 0.048f * s, oy + 0.496f * s),
                end = Offset(cx + 0.052f * s, oy + 0.530f * s + wiggleY * 0.6f),
                strokeWidth = s * 0.009f,
                cap = StrokeCap.Round
            )
            drawCircle(Color.White.copy(alpha = 0.72f), 0.009f * s, Offset(cx + 0.036f * s, oy + 0.514f * s))
            drawPath(tongue, Color(0xFFB83254), style = Stroke(s * 0.012f, join = StrokeJoin.Round))
        }

        FrogMouthStyle.CAT_SMILE -> {
            val wPath = Path().apply {
                moveTo(cx - 0.112f * s, oy + 0.460f * s)
                quadraticTo(cx - 0.056f * s, oy + 0.516f * s, cx, oy + 0.472f * s)
                quadraticTo(cx + 0.056f * s, oy + 0.516f * s, cx + 0.112f * s, oy + 0.460f * s)
            }
            drawPath(wPath, ink, style = Stroke(s * 0.022f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }

        FrogMouthStyle.OPEN_CROAK -> {
            val openScale = 1f + anim.throatPulse * 0.10f
            val mW = 0.168f * s
            val mH = 0.076f * s * openScale
            val mTop = oy + 0.446f * s
            val mouthPath = Path().apply {
                moveTo(cx - mW * 0.5f, mTop)
                quadraticTo(cx, mTop + 0.014f * s, cx + mW * 0.5f, mTop)
                cubicTo(cx + mW * 0.46f, mTop + mH * 1.15f, cx - mW * 0.46f, mTop + mH * 1.15f, cx - mW * 0.5f, mTop)
                close()
            }
            drawPath(mouthPath, Color(0xFF7F1D1D))
            clipPath(mouthPath) {
                drawOval(
                    brush = Brush.verticalGradient(listOf(Color(0xFFFF8FAB), Color(0xFFE11D48))),
                    topLeft = Offset(cx - mW * 0.34f, mTop + mH * 0.42f),
                    size = Size(mW * 0.68f, mH * 0.68f)
                )
            }
            drawPath(mouthPath, ink, style = Stroke(s * 0.017f, join = StrokeJoin.Round))
        }

        FrogMouthStyle.TOOTHY_GRIN -> {
            // Mischievous cheeky smirk with crisp twin playful baby fangs that read cleanly at any size!
            val smirk = Path().apply {
                moveTo(cx - 0.132f * s, oy + 0.468f * s)
                quadraticTo(cx - 0.015f * s, oy + 0.506f * s, cx + 0.136f * s, oy + 0.450f * s)
            }
            drawPath(smirk, ink, style = Stroke(s * 0.023f, cap = StrokeCap.Round))
            // Prominent playful right baby fang
            val rightFang = Path().apply {
                moveTo(cx + 0.036f * s, oy + 0.484f * s)
                lineTo(cx + 0.068f * s, oy + 0.538f * s)
                lineTo(cx + 0.094f * s, oy + 0.470f * s)
                close()
            }
            // Cute smaller left counter-fang
            val leftFang = Path().apply {
                moveTo(cx - 0.088f * s, oy + 0.478f * s)
                lineTo(cx - 0.066f * s, oy + 0.514f * s)
                lineTo(cx - 0.044f * s, oy + 0.486f * s)
                close()
            }
            drawPath(rightFang, Color(0xFFFFFBEB))
            drawPath(rightFang, ink, style = Stroke(s * 0.012f, join = StrokeJoin.Round))
            drawPath(leftFang, Color(0xFFFFFBEB))
            drawPath(leftFang, ink, style = Stroke(s * 0.011f, join = StrokeJoin.Round))
            // Epic crisp animated fang-tip sparkle gleaming right off the baby fang!
            val fangTw = if (anim.isAnimated) 0.55f + 0.45f * ((sin(anim.sparklePhase * 2f * PI.toFloat()) + 1f) * 0.5f) else 0.95f
            drawFourPointSparkle(
                Offset(cx + 0.072f * s, oy + 0.530f * s),
                0.024f * s * fangTw,
                Color(0xFFFFF59D).copy(alpha = 0.95f * fangTw)
            )
            drawCircle(Color.White.copy(alpha = 0.92f * fangTw), 0.006f * s, Offset(cx + 0.072f * s, oy + 0.530f * s))
        }

        FrogMouthStyle.WHISTLE_O -> {
            val oPulse = 1f + anim.throatPulse * 0.08f
            val rW = 0.032f * s * oPulse
            val rH = 0.028f * s * oPulse
            drawOval(
                color = Color(0xFF9F1239),
                topLeft = Offset(cx - rW, oy + 0.464f * s - rH),
                size = Size(rW * 2f, rH * 2f)
            )
            drawOval(
                color = Color(0xFFFF8FAB).copy(alpha = 0.75f),
                topLeft = Offset(cx - rW * 0.65f, oy + 0.468f * s),
                size = Size(rW * 1.30f, rH * 0.75f)
            )
            drawOval(
                color = ink,
                topLeft = Offset(cx - rW, oy + 0.464f * s - rH),
                size = Size(rW * 2f, rH * 2f),
                style = Stroke(s * 0.017f)
            )
        }

        FrogMouthStyle.BUBBLE_BLOW -> {
            // Adorable pursed smile blowing a softly pulsing, iridescent floating soap bubble!
            drawArc(
                color = ink,
                startAngle = 15f,
                sweepAngle = 125f,
                useCenter = false,
                topLeft = Offset(cx - 0.095f * s, oy + 0.422f * s),
                size = Size(0.170f * s, 0.072f * s),
                style = Stroke(s * 0.020f, cap = StrokeCap.Round)
            )
            val puff = if (anim.isAnimated) 0.88f + 0.16f * ((sin(anim.sparklePhase * 2f * PI.toFloat()) + 1f) * 0.5f) else 1.0f
            val bR = 0.056f * s * puff
            val bCenter = Offset(cx + 0.088f * s, oy + 0.484f * s - (puff - 0.88f) * 0.06f * s)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.18f), Color(0x667DD3FC), Color(0x77F472B6)),
                    center = Offset(bCenter.x - bR * 0.25f, bCenter.y - bR * 0.25f),
                    radius = bR * 1.2f
                ),
                radius = bR,
                center = bCenter
            )
            drawCircle(Color.White.copy(alpha = 0.82f), bR, bCenter, style = Stroke(s * 0.008f))
            drawOval(
                color = Color.White.copy(alpha = 0.90f),
                topLeft = Offset(bCenter.x - bR * 0.54f, bCenter.y - bR * 0.52f),
                size = Size(bR * 0.42f, bR * 0.24f)
            )
            drawCircle(Color.White.copy(alpha = 0.78f), bR * 0.14f, Offset(bCenter.x + bR * 0.36f, bCenter.y + bR * 0.36f))
            // Floating miniature companion bubble drifting right off the main bubble!
            val miniDrift = if (anim.isAnimated) anim.sparklePhase else 0.35f
            val miniPt = Offset(bCenter.x + 0.056f * s + sin(miniDrift * 2f * PI.toFloat()) * 0.008f * s, bCenter.y - (0.020f + miniDrift * 0.045f) * s)
            drawCircle(Color(0x667DD3FC), 0.016f * s, miniPt)
            drawCircle(Color.White.copy(alpha = 0.85f), 0.016f * s, miniPt, style = Stroke(s * 0.005f))
            drawCircle(Color.White, 0.005f * s, Offset(miniPt.x - 0.004f * s, miniPt.y - 0.004f * s))
        }

        FrogMouthStyle.SPARKLE_SMILE -> {
            // Radiant pearly-white crescent smile with an animated flashing 4-point star-glint!
            val grin = Path().apply {
                moveTo(cx - 0.132f * s, oy + 0.448f * s)
                quadraticTo(cx, oy + 0.464f * s, cx + 0.132f * s, oy + 0.448f * s)
                quadraticTo(cx, oy + 0.532f * s, cx - 0.132f * s, oy + 0.448f * s)
                close()
            }
            drawPath(
                path = grin,
                brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFFFFBEB), Color(0xFFE0F2FE)), oy + 0.448f * s, oy + 0.530f * s)
            )
            drawPath(grin, ink, style = Stroke(s * 0.019f, join = StrokeJoin.Round, cap = StrokeCap.Round))
            // Animated gleaming star-flash + counter-twinkling mini glint right on the dazzle grin!
            val flash = if (anim.isAnimated) 0.65f + 0.55f * ((sin(anim.sparklePhase * 2f * PI.toFloat()) + 1f) * 0.5f) else 1.0f
            val glintPt = Offset(cx + 0.105f * s, oy + 0.462f * s)
            val rotDeg = if (anim.isAnimated) anim.sparklePhase * 90f else 15f
            rotate(degrees = rotDeg, pivot = glintPt) {
                drawFourPointSparkle(glintPt, 0.044f * s * flash, Color(0xFFFFE66D))
                drawFourPointSparkle(glintPt, 0.028f * s * flash, Color.White)
            }
            val flash2 = if (anim.isAnimated) 0.55f + 0.55f * ((sin((anim.sparklePhase + 0.5f) * 2f * PI.toFloat()) + 1f) * 0.5f) else 0.85f
            drawFourPointSparkle(Offset(cx - 0.085f * s, oy + 0.474f * s), 0.022f * s * flash2, Color.White)
        }

        FrogMouthStyle.DRAGON_PUFF -> {
            // Mischievous dragon-fanged grin exhaling dancing turquoise-gold magic flame wisps!
            val smirk = Path().apply {
                moveTo(cx - 0.125f * s, oy + 0.464f * s)
                quadraticTo(cx, oy + 0.502f * s, cx + 0.125f * s, oy + 0.456f * s)
            }
            drawPath(smirk, ink, style = Stroke(s * 0.022f, cap = StrokeCap.Round))
            // Crisp dragon fang
            val fang = Path().apply {
                moveTo(cx - 0.072f * s, oy + 0.478f * s)
                lineTo(cx - 0.052f * s, oy + 0.518f * s)
                lineTo(cx - 0.032f * s, oy + 0.484f * s)
                close()
            }
            drawPath(fang, Color(0xFFFFFBEB))
            drawPath(fang, ink, style = Stroke(s * 0.011f, join = StrokeJoin.Round))

            // Animated dancing magic flame puff curling out of the right mouth corner!
            val flicker = if (anim.isAnimated) sin(anim.sparklePhase * 4f * PI.toFloat()) * 0.012f * s else 0f
            val flameOuter = Path().apply {
                moveTo(cx + 0.056f * s, oy + 0.476f * s)
                cubicTo(cx + 0.130f * s, oy + 0.444f * s - flicker, cx + 0.186f * s, oy + 0.488f * s + flicker, cx + 0.214f * s, oy + 0.440f * s - flicker)
                cubicTo(cx + 0.194f * s, oy + 0.526f * s + flicker, cx + 0.118f * s, oy + 0.532f * s, cx + 0.056f * s, oy + 0.476f * s)
                close()
            }
            drawPath(
                path = flameOuter,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF64DFDF), Color(0xFFFFB703), Color(0xFFFF595E)),
                    start = Offset(cx + 0.06f * s, oy + 0.48f * s),
                    end = Offset(cx + 0.21f * s, oy + 0.45f * s)
                )
            )
            // Bright white-gold core + drifting magic spark
            drawCircle(Color(0xFFFFF59D), 0.018f * s, Offset(cx + 0.112f * s, oy + 0.486f * s))
            drawFourPointSparkle(
                Offset(cx + 0.222f * s, oy + 0.425f * s - flicker),
                0.022f * s,
                Color(0xFFFFE66D)
            )
        }

        FrogMouthStyle.HAPPY_SMILE -> {
            drawArc(
                color = ink,
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(cx - 0.122f * s, oy + 0.408f * s),
                size = Size(0.244f * s, 0.094f * s),
                style = Stroke(s * 0.022f, cap = StrokeCap.Round)
            )
            drawCircle(ink.copy(alpha = 0.45f), 0.007f * s, Offset(cx - 0.124f * s, oy + 0.462f * s))
            drawCircle(ink.copy(alpha = 0.45f), 0.007f * s, Offset(cx + 0.124f * s, oy + 0.462f * s))
        }
    }
}
