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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.gamification.CollectibleRarity
import com.example.domain.gamification.PetFoodCatalog
import com.example.domain.gamification.PetFoodItem
import com.example.domain.gamification.PondCritter
import com.example.ui.theme.FrogGold
import com.example.ui.theme.GentleCoral
import com.example.ui.theme.GentleCoralSoft
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.InkMuted
import com.example.ui.theme.SkyCerulean
import com.example.ui.theme.SkyCeruleanSoft
import com.example.ui.theme.SproutEmerald
import com.example.ui.theme.SproutEmeraldSoft
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.SunnyAmberOnSoft
import com.example.ui.theme.SunnyAmberSoft
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class PendingFoodUnlockReveal(
    val food: PetFoodItem,
    val sourceLabel: String = "Pond Encounter!"
)

/**
 * Celebratory Achievement Pop-Up shown whenever the player unlocks a new type of pet food
 * through an in-game challenge or random encounter. Displays a trophy medallion, spinning
 * rarity rays, confetti burst, stat boost pills, and portraits of the pets who love this food.
 */
@Composable
fun PetFoodUnlockedOverlay(
    reveal: PendingFoodUnlockReveal,
    onUnlockSound: () -> Unit,
    onDismiss: () -> Unit
) {
    val food = reveal.food
    val treatInfo = remember(food.id) { food.toTreatInfo() }
    val compatibleCritters = remember(food.id) { PetFoodCatalog.compatibleCrittersFor(food) }

    val medalScale = remember(reveal) { Animatable(0f) }
    val burstProgress = remember(reveal) { Animatable(0f) }
    val cardPop = remember(reveal) { Animatable(0f) }
    var showDetails by remember(reveal) { mutableStateOf(false) }

    val currentOnUnlockSound by rememberUpdatedState(onUnlockSound)

    val infinite = rememberInfiniteTransition(label = "food_unlock_ambient")
    val rayAngleState = infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(12000, easing = LinearEasing)),
        label = "food_rays"
    )
    val bobPhaseState = infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "food_bob"
    )
    val wingFlutterState = infinite.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(240, easing = LinearEasing), RepeatMode.Reverse),
        label = "pet_preview_flutter"
    )

    LaunchedEffect(reveal) {
        currentOnUnlockSound()
        launch {
            cardPop.animateTo(1f, tween(80))
            cardPop.animateTo(0f, spring(dampingRatio = 0.52f, stiffness = 460f))
        }
        launch {
            burstProgress.animateTo(1f, tween(850, easing = FastOutSlowInEasing))
        }
        launch {
            medalScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        delay(220L)
        showDetails = true
    }

    val rarityColor = Color(food.rarity.borderHex)
    val rarityBg = Color(food.rarity.badgeBgHex)
    val rarityText = Color(food.rarity.badgeTextHex)
    val primaryColor = Color(food.primaryHex)
    val accentColor = Color(food.accentHex)

    val confettiColors = remember(food.id) {
        listOf(
            FrogGold,
            rarityColor,
            primaryColor,
            SproutEmerald,
            Color(0xFF38BDF8),
            Color(0xFFFF6B9D)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A1D24).copy(alpha = 0.82f))
            .safeDrawingPadding()
            .testTag("pet_food_unlocked_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .padding(horizontal = 20.dp, vertical = 14.dp)
                .graphicsLayer {
                    val pop = cardPop.value
                    scaleX = 1f + pop * 0.03f
                    scaleY = 1f - pop * 0.025f
                },
            shape = RoundedCornerShape(30.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDF7)),
            border = BorderStroke(3.dp, FrogGold),
            elevation = CardDefaults.cardElevation(defaultElevation = 18.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Golden Achievement Banner Pill
                Surface(
                    shape = RoundedCornerShape(50),
                    color = SunnyAmberSoft,
                    border = BorderStroke(1.6.dp, FrogGold)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = SunnyAmberOnSoft,
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = stringResource(R.string.pet_food_achievement_banner),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = SunnyAmberOnSoft
                        )
                    }
                }

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = stringResource(R.string.pet_food_discovered_in, reveal.sourceLabel),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = InkMuted,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Celebratory Medallion Stage with Spinning Rays & Confetti Burst
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val rayAngle = rayAngleState.value
                        val bobPhase = bobPhaseState.value
                        val bp = burstProgress.value
                        val ms = medalScale.value.coerceAtLeast(0.01f)
                        val w = size.width
                        val h = size.height
                        val cx = w * 0.5f
                        val cy = h * 0.50f

                        // Spinning golden & rarity celebration rays
                        val rayCount = if (food.rarity.ordinal >= CollectibleRarity.EPIC.ordinal) 16 else 12
                        for (i in 0 until rayCount) {
                            val angle = (rayAngle + i * (360f / rayCount)) * PI / 180.0
                            val rayCol = if (i % 2 == 0) FrogGold else rarityColor
                            drawLine(
                                color = rayCol.copy(alpha = 0.17f),
                                start = Offset(cx, cy),
                                end = Offset(
                                    cx + (cos(angle) * w * 0.54f).toFloat(),
                                    cy + (sin(angle) * h * 0.62f).toFloat()
                                ),
                                strokeWidth = 9.dp.toPx()
                            )
                        }

                        // Confetti & shockwave ring burst on unlock
                        if (bp > 0.01f && bp < 0.99f) {
                            val alpha = (1f - bp).coerceIn(0f, 1f)
                            drawCircle(
                                color = FrogGold.copy(alpha = alpha * 0.55f),
                                radius = (38f + bp * 96f).dp.toPx().coerceAtMost(w * 0.48f),
                                center = Offset(cx, cy),
                                style = Stroke(width = (4f * alpha).dp.toPx())
                            )
                            for (i in 0 until 16) {
                                val ang = i * (2.0 * PI / 16.0)
                                val dist = (36f + bp * 84f) * density
                                val px = cx + (cos(ang) * dist).toFloat()
                                val py = cy + (sin(ang) * dist).toFloat()
                                drawCircle(
                                    color = confettiColors[i % confettiColors.size].copy(alpha = alpha),
                                    radius = (4.8f * alpha + 1.5f).dp.toPx(),
                                    center = Offset(px, py)
                                )
                            }
                        }

                        // Floating golden achievement medallion + crisp treat artwork!
                        val bobY = sin(bobPhase) * 5.dp.toPx()
                        val medalCenter = Offset(cx, cy + bobY)
                        scale(ms, ms, pivot = medalCenter) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(accentColor.copy(alpha = 0.85f), rarityColor.copy(alpha = 0.20f), Color.Transparent),
                                    center = medalCenter,
                                    radius = 74.dp.toPx()
                                ),
                                radius = 74.dp.toPx(),
                                center = medalCenter
                            )
                            drawCircle(
                                brush = Brush.verticalGradient(
                                    colors = listOf(Color.White, accentColor.copy(alpha = 0.72f))
                                ),
                                radius = 58.dp.toPx(),
                                center = medalCenter
                            )
                            drawCircle(
                                color = FrogGold,
                                radius = 58.dp.toPx(),
                                center = medalCenter,
                                style = Stroke(width = 4.5.dp.toPx())
                            )
                            drawCircle(
                                color = rarityColor.copy(alpha = 0.55f),
                                radius = 51.dp.toPx(),
                                center = medalCenter,
                                style = Stroke(width = 2.dp.toPx())
                            )
                            drawPetTreat(
                                treat = treatInfo,
                                center = medalCenter,
                                radiusPx = 38.dp.toPx()
                            )
                        }
                    }
                }

                AnimatedVisibility(
                    visible = showDetails,
                    enter = fadeIn(tween(240)) + scaleIn(spring(dampingRatio = 0.72f))
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Rarity Pill
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = rarityBg,
                            border = BorderStroke(1.2.dp, rarityColor)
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
                                    text = "${food.rarity.label.uppercase()} PET TREAT",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = rarityText
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = food.name,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = InkCharcoal,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.testTag("food_unlocked_name_text")
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = food.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkMuted,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Stat Boost Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
                        ) {
                            FoodBoostChip(
                                label = "+${food.fullnessGain} Tummy",
                                bg = SproutEmeraldSoft,
                                accent = SproutEmerald
                            )
                            FoodBoostChip(
                                label = "+${food.happinessGain} Happy",
                                bg = GentleCoralSoft,
                                accent = GentleCoral
                            )
                            FoodBoostChip(
                                label = "+${food.bondXpGain} Bond",
                                bg = SkyCeruleanSoft,
                                accent = SkyCerulean
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Compatible Pets Preview Box
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color(0xFFF3F8F1),
                            border = BorderStroke(1.2.dp, Color(0xFFD2E5D3)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Pets,
                                        contentDescription = null,
                                        tint = SproutEmerald,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "Loved by ${food.dietGroupLabel}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = InkCharcoal
                                    )
                                }

                                val displayedCritters = compatibleCritters.take(4)
                                val extraCount = (compatibleCritters.size - displayedCritters.size).coerceAtLeast(0)
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    displayedCritters.forEach { critter ->
                                        MiniCritterPortrait(
                                            critter = critter,
                                            phase = bobPhaseState.value,
                                            wingFlutter = wingFlutterState.value
                                        )
                                    }
                                    if (extraCount > 0) {
                                        Surface(
                                            shape = CircleShape,
                                            color = SunnyAmberSoft,
                                            border = BorderStroke(1.2.dp, SunnyAmber),
                                            modifier = Modifier.size(40.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = "+$extraCount",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = SunnyAmberOnSoft
                                                )
                                            }
                                        }
                                    }
                                }

                                Text(
                                    text = stringResource(R.string.pet_food_feed_hint),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkMuted,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SproutEmerald),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 54.dp)
                                .testTag("food_unlocked_continue_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Restaurant,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.pet_food_unlock_continue),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FoodBoostChip(
    label: String,
    bg: Color,
    accent: Color
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = bg,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Favorite,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(11.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = InkCharcoal
            )
        }
    }
}

@Composable
private fun MiniCritterPortrait(
    critter: PondCritter,
    phase: Float,
    wingFlutter: Float
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.widthIn(max = 64.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = Color.White,
            border = BorderStroke(1.4.dp, Color(critter.rarity.borderHex)),
            modifier = Modifier.size(44.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCritterSprite(
                    critter = critter,
                    center = Offset(size.width * 0.5f, size.height * 0.54f),
                    scalePx = size.minDimension * 0.28f,
                    phase = phase,
                    wingFlutter = wingFlutter
                )
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = critter.name.substringAfterLast(' '),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = InkCharcoal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}
