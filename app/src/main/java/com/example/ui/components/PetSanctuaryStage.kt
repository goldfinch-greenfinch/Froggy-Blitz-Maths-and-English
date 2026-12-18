package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.gamification.CritterMotion
import com.example.domain.gamification.PetCareAction
import com.example.domain.gamification.PetCareEngine
import com.example.domain.gamification.PetTreatInfo
import com.example.domain.gamification.PondBiome
import com.example.domain.gamification.PondCritter
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

data class PetStageEffectEvent(
    val id: Long,
    val action: PetCareAction,
    val reactionText: String,
    val treat: PetTreatInfo? = null
)

/**
 * Interactive close-up pond habitat for a single pet.
 * Responds to Feed (flying treat + chomp bounce), Pet (floating hearts + happy wiggle),
 * Clean (iridescent soap bubbles + sparkle shine), and direct taps on the pet!
 */
@Composable
fun PetSanctuaryStage(
    critter: PondCritter,
    biome: PondBiome,
    cleanliness: Int,
    effectEvent: PetStageEffectEvent?,
    onTapPet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val defaultTreat = remember(critter.id) { PetCareEngine.treatFor(critter.id) }
    val treat = effectEvent?.treat ?: defaultTreat
    val infinite = rememberInfiniteTransition(label = "sanctuary_pet_idle")
    val idlePhaseState = infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(4600, easing = LinearEasing), RepeatMode.Restart),
        label = "sanctuary_phase"
    )
    val wingFlutterState = infinite.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(220, easing = LinearEasing), RepeatMode.Reverse),
        label = "sanctuary_flutter"
    )
    val wanderPhaseState = infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(6800, easing = LinearEasing), RepeatMode.Restart),
        label = "sanctuary_wander"
    )

    val petOffsetX = remember { Animatable(0f) }
    val petOffsetY = remember { Animatable(0f) }
    val petScaleX = remember { Animatable(1f) }
    val petScaleY = remember { Animatable(1f) }
    val petRotation = remember { Animatable(0f) }
    val effectProgress = remember { Animatable(1f) }

    LaunchedEffect(effectEvent?.id) {
        if (effectEvent == null) return@LaunchedEffect
        effectProgress.snapTo(0f)
        petOffsetX.snapTo(0f)
        petOffsetY.snapTo(0f)
        petScaleX.snapTo(1f)
        petScaleY.snapTo(1f)
        petRotation.snapTo(0f)

        when (effectEvent.action) {
            PetCareAction.FEED -> {
                // Distinct EATING choreography: anticipation crouch -> catch hop -> 3 rhythmic chomp/munch cycles -> happy full-belly puff!
                launch { effectProgress.animateTo(1f, tween(1180, easing = FastOutSlowInEasing)) }
                launch {
                    // Anticipation crouch while treat arcs in, then catch hop, then chew settle
                    petOffsetY.animateTo(5f, tween(150))
                    petOffsetY.animateTo(-22f, tween(170, easing = FastOutSlowInEasing))
                    petOffsetY.animateTo(3f, tween(130))
                    // 3 bouncy munch nods
                    repeat(3) {
                        petOffsetY.animateTo(-5f, tween(75))
                        petOffsetY.animateTo(3f, tween(85))
                    }
                    petOffsetY.animateTo(0f, spring(dampingRatio = 0.65f, stiffness = 420f))
                }
                launch {
                    // Squash crouch -> vertical stretch catch -> 3 wide chewing chomps -> content belly puff
                    petScaleX.animateTo(1.12f, tween(150))
                    petScaleX.animateTo(0.88f, tween(170))
                    petScaleX.animateTo(1.06f, tween(110))
                    repeat(3) {
                        petScaleX.animateTo(1.19f, tween(75))
                        petScaleX.animateTo(0.92f, tween(85))
                    }
                    petScaleX.animateTo(1.08f, tween(120))
                    petScaleX.animateTo(1f, spring(dampingRatio = 0.6f, stiffness = 360f))
                }
                launch {
                    petScaleY.animateTo(0.86f, tween(150))
                    petScaleY.animateTo(1.16f, tween(170))
                    petScaleY.animateTo(0.94f, tween(110))
                    repeat(3) {
                        petScaleY.animateTo(0.83f, tween(75))
                        petScaleY.animateTo(1.09f, tween(85))
                    }
                    petScaleY.animateTo(1.05f, tween(120))
                    petScaleY.animateTo(1f, spring(dampingRatio = 0.6f, stiffness = 360f))
                }
                launch {
                    // Head tilts forward to catch, then rhythmic munch nods
                    petRotation.animateTo(-10f, tween(160))
                    petRotation.animateTo(12f, tween(160))
                    repeat(3) {
                        petRotation.animateTo(-7f, tween(75))
                        petRotation.animateTo(7f, tween(85))
                    }
                    petRotation.animateTo(0f, spring(dampingRatio = 0.65f, stiffness = 400f))
                }
            }

            PetCareAction.PET -> {
                // Distinct CUDDLE choreography: cozy melting nuzzle squash -> slow affectionate purr sway -> buoyant heart lift!
                launch { effectProgress.animateTo(1f, tween(1150, easing = FastOutSlowInEasing)) }
                launch {
                    petOffsetY.animateTo(8f, tween(220, easing = FastOutSlowInEasing))
                    petOffsetY.animateTo(5f, tween(240))
                    petOffsetY.animateTo(-9f, tween(260, easing = FastOutSlowInEasing))
                    petOffsetY.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = 300f))
                }
                launch {
                    petScaleX.animateTo(1.18f, tween(230, easing = FastOutSlowInEasing))
                    petScaleX.animateTo(1.10f, tween(250))
                    petScaleX.animateTo(0.96f, tween(240))
                    petScaleX.animateTo(1f, spring(dampingRatio = 0.7f, stiffness = 320f))
                }
                launch {
                    petScaleY.animateTo(0.82f, tween(230, easing = FastOutSlowInEasing))
                    petScaleY.animateTo(0.90f, tween(250))
                    petScaleY.animateTo(1.08f, tween(240))
                    petScaleY.animateTo(1f, spring(dampingRatio = 0.7f, stiffness = 320f))
                }
                launch {
                    // Slow affectionate nuzzle rock left & right
                    petRotation.animateTo(14f, tween(220, easing = FastOutSlowInEasing))
                    petRotation.animateTo(-14f, tween(260, easing = FastOutSlowInEasing))
                    petRotation.animateTo(10f, tween(230, easing = FastOutSlowInEasing))
                    petRotation.animateTo(-6f, tween(190, easing = FastOutSlowInEasing))
                    petRotation.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = 320f))
                }
                launch {
                    // Gentle cozy side-to-side nuzzle sway
                    petOffsetX.animateTo(7f, tween(220))
                    petOffsetX.animateTo(-7f, tween(260))
                    petOffsetX.animateTo(4f, tween(230))
                    petOffsetX.animateTo(0f, spring(dampingRatio = 0.7f, stiffness = 340f))
                }
            }

            PetCareAction.CLEAN -> {
                // Distinct BUBBLE BATH choreography: soapy scrub wiggle -> joyful full 360° bubbly spin -> rapid wet-pet shake-off -> sparkling stretch!
                launch { effectProgress.animateTo(1f, tween(1260, easing = FastOutSlowInEasing)) }
                launch {
                    // Scrub wiggle -> spin hop -> shake settle -> proud gleam
                    petOffsetY.animateTo(3f, tween(180))
                    petOffsetY.animateTo(-18f, tween(240, easing = FastOutSlowInEasing))
                    petOffsetY.animateTo(2f, tween(180))
                    petOffsetY.animateTo(0f, spring(dampingRatio = 0.65f, stiffness = 420f))
                }
                launch {
                    // Rapid scrub back-and-forth, pause during spin, then fast wet-pet shiver shake!
                    petOffsetX.animateTo(-8f, tween(85))
                    petOffsetX.animateTo(8f, tween(90))
                    petOffsetX.animateTo(0f, tween(70))
                    kotlinx.coroutines.delay(340L)
                    repeat(4) {
                        petOffsetX.animateTo(-6f, tween(45))
                        petOffsetX.animateTo(6f, tween(45))
                    }
                    petOffsetX.animateTo(0f, tween(100))
                }
                launch {
                    // Full joyful 360° bubbly spin, then wet-pet shake-off tilts!
                    petRotation.animateTo(-10f, tween(100))
                    petRotation.animateTo(10f, tween(100))
                    petRotation.animateTo(360f, tween(390, easing = FastOutSlowInEasing))
                    petRotation.snapTo(0f)
                    repeat(4) {
                        petRotation.animateTo(-12f, tween(45))
                        petRotation.animateTo(12f, tween(45))
                    }
                    petRotation.animateTo(0f, spring(dampingRatio = 0.62f, stiffness = 420f))
                }
                launch {
                    // Compact during spin, quiver during shake, proud clean stretch at finish
                    petScaleX.animateTo(1.06f, tween(180))
                    petScaleX.animateTo(0.90f, tween(220))
                    petScaleX.animateTo(1.08f, tween(180))
                    repeat(3) {
                        petScaleX.animateTo(1.11f, tween(55))
                        petScaleX.animateTo(0.92f, tween(55))
                    }
                    petScaleX.animateTo(0.94f, tween(110))
                    petScaleX.animateTo(1f, spring(dampingRatio = 0.65f, stiffness = 360f))
                }
                launch {
                    petScaleY.animateTo(0.94f, tween(180))
                    petScaleY.animateTo(1.10f, tween(220))
                    petScaleY.animateTo(0.93f, tween(180))
                    repeat(3) {
                        petScaleY.animateTo(0.91f, tween(55))
                        petScaleY.animateTo(1.07f, tween(55))
                    }
                    petScaleY.animateTo(1.13f, tween(110))
                    petScaleY.animateTo(1f, spring(dampingRatio = 0.65f, stiffness = 360f))
                }
            }
        }
    }

    val rarityColor = Color(critter.rarity.borderHex)
    val accentColor = Color(biome.accentHex)

    Surface(
        shape = RoundedCornerShape(30.dp),
        color = if (biome.isDarkBackdrop) Color(0xFF0E2534) else Color(0xFFF6FDF8),
        border = BorderStroke(2.2.dp, rarityColor.copy(alpha = 0.68f)),
        shadowElevation = 6.dp,
        modifier = modifier
            .fillMaxWidth()
            .height(236.dp)
            .clip(RoundedCornerShape(30.dp))
            .testTag("pet_sanctuary_stage")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(critter.id) {
                        detectTapGestures { onTapPet() }
                    }
            ) {
                val idlePhase = idlePhaseState.value
                val wingFlutter = wingFlutterState.value
                val wanderPhase = wanderPhaseState.value
                val w = size.width
                val h = size.height

                // Cozy miniature pond sky-to-water backdrop
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(biome.topBgHex).copy(alpha = 0.92f),
                            Color(biome.midBgHex).copy(alpha = 0.95f),
                            Color(biome.bottomBgHex).copy(alpha = 0.96f)
                        )
                    )
                )

                // Soft glowing sunbeam / moonlight halo behind pet
                val glowCenter = Offset(w * 0.5f, h * 0.44f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(critter.accentHex).copy(alpha = 0.30f),
                            rarityColor.copy(alpha = 0.14f),
                            Color.Transparent
                        ),
                        center = glowCenter,
                        radius = h * 0.52f
                    ),
                    radius = h * 0.52f,
                    center = glowCenter
                )

                // Pond water surface band + gentle ripples
                val padCenterY = h * 0.76f
                drawOval(
                    color = accentColor.copy(alpha = if (biome.isDarkBackdrop) 0.24f else 0.16f),
                    topLeft = Offset(w * 0.06f, h * 0.63f),
                    size = Size(w * 0.88f, h * 0.30f)
                )
                val rippleGrow = 1f + 0.05f * sin(idlePhase)
                val mainPadRx = (w * 0.30f).coerceIn(82.dp.toPx(), 112.dp.toPx())
                val mainPadRy = mainPadRx * 0.34f
                drawOval(
                    color = accentColor.copy(alpha = 0.28f),
                    topLeft = Offset(w * 0.5f - mainPadRx * 1.18f * rippleGrow, padCenterY - mainPadRy * 1.24f * rippleGrow),
                    size = Size(mainPadRx * 2.36f * rippleGrow, mainPadRy * 2.48f * rippleGrow),
                    style = Stroke(1.8.dp.toPx())
                )

                // Distant accent lily pads for pond depth
                val padTopColor = if (biome.isDarkBackdrop) Color(0xFF34D399) else Color(0xFF52E06B)
                val padBottomColor = if (biome.isDarkBackdrop) Color(0xFF0F766E) else Color(0xFF1EA84B)
                val padRimColor = if (biome.isDarkBackdrop) Color(0xFF0B4F4A) else Color(0xFF147A38)
                drawFloatingLilyPad(
                    center = Offset(w * 0.17f, h * 0.70f),
                    radiusX = 32.dp.toPx(),
                    radiusY = 11.dp.toPx(),
                    notchAngleDeg = 155f,
                    topColor = padTopColor.copy(alpha = 0.72f),
                    bottomColor = padBottomColor.copy(alpha = 0.72f),
                    rimColor = padRimColor.copy(alpha = 0.72f),
                    shadowAlpha = 0.14f
                )
                drawFloatingLilyPad(
                    center = Offset(w * 0.85f, h * 0.71f),
                    radiusX = 28.dp.toPx(),
                    radiusY = 10.dp.toPx(),
                    notchAngleDeg = -25f,
                    topColor = padTopColor.copy(alpha = 0.68f),
                    bottomColor = padBottomColor.copy(alpha = 0.68f),
                    rimColor = padRimColor.copy(alpha = 0.68f),
                    shadowAlpha = 0.14f
                )

                // Hero flat horizontal lily pad resting on the sanctuary pond
                drawFloatingLilyPad(
                    center = Offset(w * 0.5f, padCenterY),
                    radiusX = mainPadRx,
                    radiusY = mainPadRy,
                    notchAngleDeg = 18f,
                    topColor = padTopColor,
                    bottomColor = padBottomColor,
                    rimColor = padRimColor
                )
                drawMiniLotusBloom(
                    center = Offset(w * 0.5f + mainPadRx * 0.68f, padCenterY - mainPadRy * 0.48f),
                    radius = 10.dp.toPx(),
                    petalColor = Color(0xFFFF85A2).copy(alpha = 0.92f),
                    coreColor = Color(0xFFFFE66D)
                )

                // Pet gentle wandering across its flat lily pad sanctuary + action-specific offsets
                val p = effectProgress.value
                val wanderDamp = if (effectEvent != null && p < 0.95f) 0.35f else 1f
                val wanderX = sin(wanderPhase) * 26.dp.toPx() * wanderDamp
                val facingRight = cos(wanderPhase) >= -0.05f
                val baseY = when (critter.motion) {
                    CritterMotion.HOVER -> h * 0.44f + sin(idlePhase * 1.5f) * 8.dp.toPx()
                    CritterMotion.SWIM -> h * 0.54f + cos(idlePhase * 1.4f) * 5.dp.toPx()
                    CritterMotion.PERCH -> h * 0.56f - abs(sin(idlePhase * 1.2f)) * 4.dp.toPx()
                }
                val actionDx = petOffsetX.value.dp.toPx()
                val actionDy = petOffsetY.value.dp.toPx()
                val petCenter = Offset(w * 0.5f + wanderX + actionDx, baseY + actionDy)
                val petScale = 44.dp.toPx()

                // Warm cuddle glow behind pet during PET action
                if (effectEvent?.action == PetCareAction.PET && p < 0.98f) {
                    val auraAlpha = sin(p * PI).toFloat().coerceIn(0f, 1f) * 0.44f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFF85A2).copy(alpha = auraAlpha),
                                Color(0xFFFFD166).copy(alpha = auraAlpha * 0.45f),
                                Color.Transparent
                            ),
                            center = petCenter,
                            radius = petScale * 2.1f
                        ),
                        radius = petScale * 2.1f,
                        center = petCenter
                    )
                }

                // Soft shadow grounded directly on the flat lily pad surface
                val liftFactor = ((-petOffsetY.value) / 24f).coerceIn(-0.15f, 1f)
                val shadowScale = (1f - liftFactor * 0.28f).coerceIn(0.58f, 1.12f)
                drawOval(
                    color = Color(0xFF0A4726).copy(alpha = 0.22f),
                    topLeft = Offset(
                        petCenter.x - petScale * 0.72f * shadowScale,
                        padCenterY - 4.dp.toPx()
                    ),
                    size = Size(petScale * 1.44f * shadowScale, 11.dp.toPx() * shadowScale)
                )

                // Draw the star pet with its distinct per-action squash/stretch & rotation choreography
                val flipX = if (facingRight) petScaleX.value else -petScaleX.value
                rotate(degrees = petRotation.value, pivot = petCenter) {
                    scale(scaleX = flipX, scaleY = petScaleY.value, pivot = petCenter) {
                        drawCritterSprite(
                            critter = critter,
                            center = petCenter,
                            scalePx = petScale,
                            phase = idlePhase,
                            wingFlutter = wingFlutter
                        )
                    }
                }

                // Playful pond-mud speckles when cleanliness is low (fades as pet gets cleaner!)
                if (cleanliness < 68) {
                    val mudAlpha = ((68 - cleanliness) / 40f).coerceIn(0.18f, 0.78f)
                    val spots = listOf(
                        Offset(-20f, 8f) to 5.5f,
                        Offset(16f, -6f) to 4.5f,
                        Offset(-6f, -14f) to 3.8f,
                        Offset(24f, 12f) to 5.0f
                    )
                    spots.forEach { (delta, rDp) ->
                        drawCircle(
                            color = Color(0xFF795548).copy(alpha = mudAlpha),
                            radius = rDp.dp.toPx(),
                            center = Offset(petCenter.x + delta.x.dp.toPx(), petCenter.y + delta.y.dp.toPx())
                        )
                    }
                }

                // Sparkling sheen when pet is extra clean!
                if (cleanliness >= 90) {
                    for (sIdx in 0..3) {
                        val a = idlePhase + sIdx * (PI.toFloat() / 2f)
                        val sx = petCenter.x + cos(a) * (petScale * 1.25f)
                        val sy = petCenter.y + sin(a) * (petScale * 0.85f)
                        val starA = (0.45f + 0.45f * sin(idlePhase * 2f + sIdx)).coerceIn(0f, 1f)
                        drawSparkleStar(Offset(sx, sy), 6.dp.toPx(), Color.White.copy(alpha = starA))
                    }
                }

                // Active care action particle & visual overlays
                if (effectEvent != null && p < 0.99f) {
                    when (effectEvent.action) {
                        PetCareAction.FEED -> {
                            if (p < 0.36f) {
                                // Arcing custom pet-specific treat tossing into the pet's mouth!
                                val t = (p / 0.36f).coerceIn(0f, 1f)
                                val startPos = Offset(w * 0.5f, h * 0.96f)
                                val treatX = startPos.x + (petCenter.x - startPos.x) * t
                                val arcLift = sin(t * PI).toFloat() * 62.dp.toPx()
                                val treatY = startPos.y + (petCenter.y - startPos.y) * t - arcLift
                                val treatRadius = (21.dp.toPx() * (1f - t * 0.25f))
                                rotate(degrees = t * 260f, pivot = Offset(treatX, treatY)) {
                                    drawPetTreat(
                                        treat = treat,
                                        center = Offset(treatX, treatY),
                                        radiusPx = treatRadius
                                    )
                                }
                            } else {
                                // Crunchy bite crumbs + happy chewing blush + yum sparkles bursting outward!
                                val burstT = ((p - 0.36f) / 0.64f).coerceIn(0f, 1f)
                                val a = (1f - burstT).coerceIn(0f, 1f)
                                // Happy rosy munch cheeks
                                val cheekAlpha = sin(burstT * PI).toFloat().coerceIn(0f, 1f) * 0.55f
                                drawCircle(
                                    color = Color(0xFFFF85A2).copy(alpha = cheekAlpha),
                                    radius = 7.dp.toPx(),
                                    center = Offset(petCenter.x - 16.dp.toPx(), petCenter.y + 4.dp.toPx())
                                )
                                drawCircle(
                                    color = Color(0xFFFF85A2).copy(alpha = cheekAlpha),
                                    radius = 7.dp.toPx(),
                                    center = Offset(petCenter.x + 16.dp.toPx(), petCenter.y + 4.dp.toPx())
                                )
                                for (i in 0 until 12) {
                                    val ang = i * (2f * PI.toFloat() / 12f) + 0.22f
                                    val dist = (14f + burstT * 62f).dp.toPx()
                                    val gravityDrop = burstT * burstT * 28.dp.toPx()
                                    val sx = petCenter.x + cos(ang) * dist
                                    val sy = petCenter.y + sin(ang) * dist + gravityDrop
                                    if (i % 2 == 0) {
                                        val crumbR = (4.0f * a + 1.6f).dp.toPx()
                                        drawCircle(
                                            color = Color(if (i % 4 == 0) treat.primaryHex else treat.accentHex).copy(alpha = a),
                                            radius = crumbR,
                                            center = Offset(sx, sy)
                                        )
                                    } else {
                                        drawSparkleStar(
                                            center = Offset(sx, sy - gravityDrop * 0.55f),
                                            radius = (6.8f * a + 2f).dp.toPx(),
                                            color = Color(0xFFFFD166).copy(alpha = a)
                                        )
                                    }
                                }
                            }
                        }

                        PetCareAction.PET -> {
                            // Rosy affectionate cheeks + floating warm hearts rising around the nuzzling pet!
                            val cheekAlpha = sin(p * PI).toFloat().coerceIn(0f, 1f) * 0.65f
                            drawCircle(
                                color = Color(0xFFFF5D8F).copy(alpha = cheekAlpha),
                                radius = 8.dp.toPx(),
                                center = Offset(petCenter.x - 18.dp.toPx(), petCenter.y + 5.dp.toPx())
                            )
                            drawCircle(
                                color = Color(0xFFFF5D8F).copy(alpha = cheekAlpha),
                                radius = 8.dp.toPx(),
                                center = Offset(petCenter.x + 18.dp.toPx(), petCenter.y + 5.dp.toPx())
                            )
                            val a = (1f - p * 0.85f).coerceIn(0f, 1f)
                            for (i in 0 until 8) {
                                val spreadX = ((i - 3.5f) * 19f).dp.toPx() + sin(p * 6.5f + i) * 7.dp.toPx()
                                val riseY = -(16f + p * 82f + (i % 3) * 12f).dp.toPx()
                                val heartSize = (9.5f + (i % 3) * 3.2f).dp.toPx() * (0.72f + 0.28f * sin(p * PI).toFloat())
                                drawHeartShape(
                                    center = Offset(petCenter.x + spreadX, petCenter.y + riseY),
                                    sizePx = heartSize,
                                    color = if (i % 2 == 0) Color(0xFFFF5D8F).copy(alpha = a) else Color(0xFFFF85A2).copy(alpha = a)
                                )
                            }
                        }

                        PetCareAction.CLEAN -> {
                            // Phase 1-2: Swirling soap bubbles; Phase 3: Wet-pet shake-off droplet spray; Phase 4: Gleaming shine ring!
                            val a = (1f - p * 0.72f).coerceIn(0f, 1f)
                            drawCircle(
                                color = Color(0xFF72EFDD).copy(alpha = a * 0.68f),
                                radius = (26f + p * 72f).dp.toPx(),
                                center = petCenter,
                                style = Stroke(width = (3.6f * a).dp.toPx())
                            )
                            for (i in 0 until 10) {
                                val ang = i * (2f * PI.toFloat() / 10f) + p * 3.2f
                                val dist = (20f + (i % 3) * 15f + p * 38f).dp.toPx()
                                val bx = petCenter.x + cos(ang) * dist
                                val by = petCenter.y + sin(ang) * dist - p * 34.dp.toPx()
                                val br = (6f + (i % 4) * 2.8f).dp.toPx()
                                drawCircle(Color(0xFF90E0EF).copy(alpha = a * 0.44f), br, Offset(bx, by))
                                drawCircle(Color.White.copy(alpha = a * 0.90f), br, Offset(bx, by), style = Stroke(1.4.dp.toPx()))
                                drawCircle(Color.White.copy(alpha = a), br * 0.28f, Offset(bx - br * 0.32f, by - br * 0.32f))
                            }
                            // Radial water droplet spray during the shake-off phase (p >= 0.52)
                            if (p >= 0.52f) {
                                val sprayT = ((p - 0.52f) / 0.48f).coerceIn(0f, 1f)
                                val dropAlpha = (1f - sprayT).coerceIn(0f, 1f)
                                for (d in 0 until 12) {
                                    val ang = d * (2f * PI.toFloat() / 12f) + 0.15f
                                    val dist = (22f + sprayT * 70f).dp.toPx()
                                    val dx = petCenter.x + cos(ang) * dist
                                    val dy = petCenter.y + sin(ang) * dist + sprayT * sprayT * 18.dp.toPx()
                                    drawCircle(
                                        color = Color(0xFF48CAE4).copy(alpha = dropAlpha * 0.9f),
                                        radius = (3.4f * dropAlpha + 1.5f).dp.toPx(),
                                        center = Offset(dx, dy)
                                    )
                                    if (d % 3 == 0) {
                                        drawSparkleStar(
                                            center = Offset(dx, dy - 6.dp.toPx()),
                                            radius = (7f * dropAlpha + 2f).dp.toPx(),
                                            color = Color.White.copy(alpha = dropAlpha)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Friendly floating reaction bubble at the top of the stage
            AnimatedVisibility(
                visible = effectEvent != null,
                enter = fadeIn(tween(180)) + scaleIn(spring(dampingRatio = 0.68f)),
                exit = fadeOut(tween(240)),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 10.dp)
            ) {
                effectEvent?.let { ev ->
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.95f),
                        border = BorderStroke(1.5.dp, rarityColor),
                        shadowElevation = 3.dp
                    ) {
                        Text(
                            text = ev.reactionText,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF1F2937),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Subtle tap-to-pet cue pill in bottom corner
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.Black.copy(alpha = 0.24f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
            ) {
                Text(
                    text = "Tap pet to cuddle!",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

private fun DrawScope.drawHeartShape(center: Offset, sizePx: Float, color: Color) {
    val s = sizePx
    val path = Path().apply {
        moveTo(center.x, center.y + s * 0.65f)
        cubicTo(
            center.x - s * 1.1f, center.y + s * 0.05f,
            center.x - s * 0.85f, center.y - s * 0.95f,
            center.x, center.y - s * 0.28f
        )
        cubicTo(
            center.x + s * 0.85f, center.y - s * 0.95f,
            center.x + s * 1.1f, center.y + s * 0.05f,
            center.x, center.y + s * 0.65f
        )
        close()
    }
    drawPath(path = path, color = color)
}

private fun DrawScope.drawSparkleStar(center: Offset, radius: Float, color: Color) {
    val r = radius
    val inner = r * 0.30f
    val path = Path().apply {
        moveTo(center.x, center.y - r)
        lineTo(center.x + inner, center.y - inner)
        lineTo(center.x + r, center.y)
        lineTo(center.x + inner, center.y + inner)
        lineTo(center.x, center.y + r)
        lineTo(center.x - inner, center.y + inner)
        lineTo(center.x - r, center.y)
        lineTo(center.x - inner, center.y - inner)
        close()
    }
    drawPath(path = path, color = color)
}
