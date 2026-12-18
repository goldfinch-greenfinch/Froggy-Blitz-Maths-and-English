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
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.gamification.CollectibleRarity
import com.example.domain.gamification.PetCareEngine
import com.example.domain.gamification.PondCritter
import com.example.ui.theme.FrogGold
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.InkMuted
import com.example.ui.theme.SproutEmerald
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class PendingPetReveal(
    val critter: PondCritter,
    val sourceLabel: String = "Pond Milestone!"
)

/**
 * Full-screen theatrical "New Pond Pet Earned!" hatch & splash animation:
 * 1. A shimmering pond lotus bud wobbles & glows over a lily pad with spinning rarity rays.
 * 2. Splash & star confetti burst outward as the brand-new animated Pond Pet springs out!
 * 3. Shows rarity badge, pet description, favourite treat, and lets the player put it
 *    straight into their pond or keep hopping!
 */
@Composable
fun PetUnlockedAnimationOverlay(
    reveal: PendingPetReveal,
    onHatchSound: () -> Unit,
    onContinue: (equipInPond: Boolean) -> Unit
) {
    val critter = reveal.critter
    val treat = remember(critter.id) { PetCareEngine.treatFor(critter.id) }

    val eggWobble = remember(reveal) { Animatable(0f) }
    val eggScale = remember(reveal) { Animatable(0.75f) }
    val cardPop = remember(reveal) { Animatable(0f) }
    val burstProgress = remember(reveal) { Animatable(0f) }
    val petScale = remember(reveal) { Animatable(0f) }
    var hatched by remember(reveal) { mutableStateOf(false) }
    var showDetails by remember(reveal) { mutableStateOf(false) }

    val currentOnHatchSound by rememberUpdatedState(onHatchSound)

    val infinite = rememberInfiniteTransition(label = "pet_unlock_rays")
    val rayAngleState = infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(11000, easing = LinearEasing)),
        label = "pet_rays"
    )
    val petPhaseState = infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(3400, easing = LinearEasing), RepeatMode.Restart),
        label = "pet_idle_phase"
    )
    val wingFlutterState = infinite.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(200, easing = LinearEasing), RepeatMode.Reverse),
        label = "pet_wing_flutter"
    )

    LaunchedEffect(reveal) {
        // Phase 1: Shimmering lotus bud arrives & wobbles playfully
        eggScale.animateTo(1.06f, spring(dampingRatio = 0.6f, stiffness = 360f))
        eggWobble.animateTo(-14f, tween(90))
        eggWobble.animateTo(15f, tween(95))
        eggWobble.animateTo(-18f, tween(90))
        eggWobble.animateTo(18f, tween(85))
        eggWobble.animateTo(0f, tween(70))

        // Phase 2: Magical splash & star burst — pet springs out!
        hatched = true
        currentOnHatchSound()
        launch {
            cardPop.animateTo(1f, tween(75))
            cardPop.animateTo(0f, spring(dampingRatio = 0.48f, stiffness = 480f))
        }
        launch {
            burstProgress.animateTo(1f, tween(780, easing = FastOutSlowInEasing))
        }
        launch {
            petScale.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)
            )
        }

        delay(320L)
        showDetails = true
    }

    val rarityColor = Color(critter.rarity.borderHex)
    val rarityBg = Color(critter.rarity.badgeBgHex)
    val rarityText = Color(critter.rarity.badgeTextHex)
    val sparkleColors = remember(critter.id) {
        listOf(
            rarityColor,
            Color(critter.primaryHex),
            Color(critter.accentHex),
            FrogGold,
            Color(0xFF56CFE1),
            Color(0xFFFF85A2)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A2418).copy(alpha = 0.80f))
            .safeDrawingPadding()
            .testTag("pet_unlocked_animation_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .padding(horizontal = 20.dp, vertical = 14.dp)
                .graphicsLayer {
                    val pop = cardPop.value
                    scaleX = 1f + pop * 0.035f
                    scaleY = 1f - pop * 0.03f
                },
            shape = RoundedCornerShape(30.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDF7)),
            border = BorderStroke(3.dp, rarityColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 18.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header ribbon
                Surface(
                    shape = RoundedCornerShape(50),
                    color = rarityBg,
                    border = BorderStroke(1.4.dp, rarityColor)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Pets,
                            contentDescription = null,
                            tint = rarityText,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "NEW POND PET EARNED!",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = rarityText
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = reveal.sourceLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = InkMuted,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Theatrical Pond Hatch & Animated Pet Stage
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(216.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val rayAngle = rayAngleState.value
                        val petPhase = petPhaseState.value
                        val wingFlutter = wingFlutterState.value
                        val w = size.width
                        val h = size.height
                        val cx = w * 0.5f
                        val cy = h * 0.50f

                        // Spinning rarity light rays
                        val rayCount = if (critter.rarity == CollectibleRarity.MYTHIC || critter.rarity == CollectibleRarity.LEGENDARY) 16 else 10
                        for (i in 0 until rayCount) {
                            val angle = (rayAngle + i * (360f / rayCount)) * PI / 180.0
                            drawLine(
                                color = rarityColor.copy(alpha = 0.16f),
                                start = Offset(cx, cy),
                                end = Offset(
                                    cx + (cos(angle) * w * 0.56f).toFloat(),
                                    cy + (sin(angle) * h * 0.65f).toFloat()
                                ),
                                strokeWidth = 10.dp.toPx()
                            )
                        }

                        // Glowing pond water oval & flat perspective floating lily pad stage
                        val padY = h * 0.78f
                        drawOval(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFF90E0EF).copy(alpha = 0.55f), Color(0xFF2FA8CC).copy(alpha = 0.12f), Color.Transparent),
                                center = Offset(cx, padY),
                                radius = w * 0.44f
                            ),
                            topLeft = Offset(cx - w * 0.44f, h * 0.62f),
                            size = Size(w * 0.88f, h * 0.30f)
                        )
                        val padRx = (w * 0.30f).coerceIn(66.dp.toPx(), 92.dp.toPx())
                        val padRy = padRx * 0.34f
                        drawFloatingLilyPad(
                            center = Offset(cx, padY),
                            radiusX = padRx,
                            radiusY = padRy,
                            notchAngleDeg = 18f,
                            topColor = Color(0xFF52E06B),
                            bottomColor = Color(0xFF1EA84B),
                            rimColor = Color(0xFF147A38)
                        )

                        if (!hatched) {
                            // Shimmering pond lotus bud waiting to pop open!
                            val budCenter = Offset(cx, cy + 4.dp.toPx())
                            rotate(degrees = eggWobble.value, pivot = Offset(cx, h * 0.76f)) {
                                scale(eggScale.value, eggScale.value, pivot = budCenter) {
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            colors = listOf(Color(critter.accentHex).copy(alpha = 0.65f), rarityColor.copy(alpha = 0.20f), Color.Transparent),
                                            center = budCenter,
                                            radius = 68.dp.toPx()
                                        ),
                                        radius = 68.dp.toPx(),
                                        center = budCenter
                                    )
                                    // Pearlescent lotus egg shell
                                    drawOval(
                                        brush = Brush.verticalGradient(
                                            colors = listOf(Color.White, Color(critter.accentHex), rarityColor)
                                        ),
                                        topLeft = Offset(budCenter.x - 34.dp.toPx(), budCenter.y - 42.dp.toPx()),
                                        size = Size(68.dp.toPx(), 84.dp.toPx())
                                    )
                                    drawOval(
                                        color = Color.White.copy(alpha = 0.75f),
                                        topLeft = Offset(budCenter.x - 20.dp.toPx(), budCenter.y - 28.dp.toPx()),
                                        size = Size(16.dp.toPx(), 26.dp.toPx())
                                    )
                                    // Decorative petal cradle at base
                                    drawOval(
                                        color = Color(0xFFFF85A2).copy(alpha = 0.85f),
                                        topLeft = Offset(budCenter.x - 42.dp.toPx(), budCenter.y + 14.dp.toPx()),
                                        size = Size(34.dp.toPx(), 24.dp.toPx())
                                    )
                                    drawOval(
                                        color = Color(0xFFFF85A2).copy(alpha = 0.85f),
                                        topLeft = Offset(budCenter.x + 8.dp.toPx(), budCenter.y + 14.dp.toPx()),
                                        size = Size(34.dp.toPx(), 24.dp.toPx())
                                    )
                                }
                            }
                        } else {
                            // Splash ripples & starburst confetti!
                            val bp = burstProgress.value
                            if (bp > 0.01f && bp < 0.99f) {
                                val a = (1f - bp).coerceIn(0f, 1f)
                                drawCircle(
                                    color = rarityColor.copy(alpha = a * 0.58f),
                                    radius = (34f + bp * 112f).dp.toPx().coerceAtMost(w * 0.48f),
                                    center = Offset(cx, cy),
                                    style = Stroke(width = (4.5f * a).dp.toPx())
                                )
                                drawCircle(
                                    color = Color(0xFF56CFE1).copy(alpha = a * 0.45f),
                                    radius = (20f + bp * 84f).dp.toPx(),
                                    center = Offset(cx, cy),
                                    style = Stroke(width = (3f * a).dp.toPx())
                                )
                                for (i in 0 until 16) {
                                    val ang = i * (2.0 * PI / 16.0)
                                    val dist = (32f + bp * 96f) * density
                                    val px = cx + (cos(ang) * dist).toFloat()
                                    val py = cy + (sin(ang) * dist).toFloat()
                                    drawCircle(
                                        color = sparkleColors[i % sparkleColors.size].copy(alpha = a),
                                        radius = (5.5f * a + 1.5f).dp.toPx(),
                                        center = Offset(px, py)
                                    )
                                }
                            }

                            // The newly earned animated Pond Pet bouncing proudly!
                            val s = petScale.value.coerceAtLeast(0.01f)
                            val bobY = sin(petPhase * 1.4f) * 7.dp.toPx()
                            val petCenter = Offset(cx, cy - 4.dp.toPx() + bobY)
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color(critter.accentHex).copy(alpha = 0.42f), rarityColor.copy(alpha = 0.14f), Color.Transparent),
                                    center = petCenter,
                                    radius = 74.dp.toPx()
                                ),
                                radius = 74.dp.toPx(),
                                center = petCenter
                            )
                            scale(s, s, pivot = petCenter) {
                                drawCritterSprite(
                                    critter = critter,
                                    center = petCenter,
                                    scalePx = 46.dp.toPx(),
                                    phase = petPhase,
                                    wingFlutter = wingFlutter
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                AnimatedVisibility(
                    visible = showDetails,
                    enter = fadeIn(tween(240)) + scaleIn(spring(dampingRatio = 0.72f))
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = rarityBg
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = rarityText,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "${critter.rarity.label.uppercase()} POND PET",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = rarityText
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = critter.name,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = InkCharcoal,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.testTag("pet_unlocked_name_text")
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFFF3F8F1),
                            border = BorderStroke(1.dp, Color(0xFFD2E5D3)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = critter.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkCharcoal,
                                    textAlign = TextAlign.Center
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Restaurant,
                                        contentDescription = null,
                                        tint = SproutEmerald,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "Favourite treat: ${treat.treatName}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = SproutEmerald
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = { onContinue(true) },
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SproutEmerald),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 54.dp)
                                .testTag("pet_unlocked_equip_continue_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                text = "Add to Pond & Keep Hopping!",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedButton(
                            onClick = { onContinue(false) },
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("pet_unlocked_keep_hopping_button")
                        ) {
                            Text(
                                text = "Keep in Pets Collection",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = InkMuted
                            )
                        }
                    }
                }
            }
        }
    }
}
