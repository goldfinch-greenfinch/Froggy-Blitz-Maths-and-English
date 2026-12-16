package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.frog.AccessoryCatalog
import com.example.domain.gamification.StampSetBonusDefinition
import com.example.ui.theme.FrogGold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Celebratory unlock animation modal shown whenever a student completes a full rarity row/set
 * (Common, Rare, Epic, or Mythic) in the Frog Stamp Book.
 */
@Composable
fun StampSetBonusCelebrationOverlay(
    bonus: StampSetBonusDefinition,
    onContinue: () -> Unit
) {
    val popScale = remember { Animatable(0.6f) }
    LaunchedEffect(bonus.rarity) {
        popScale.snapTo(0.6f)
        popScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }

    val spin = rememberInfiniteTransition(label = "set_bonus_rays")
    val rayAngle by spin.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
        label = "ray_angle"
    )

    val accent = Color(bonus.badgeAccentHex)
    val exclusiveAccessory = remember(bonus.exclusiveAccessoryId) {
        AccessoryCatalog.byId(bonus.exclusiveAccessoryId)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF10172A).copy(alpha = 0.84f))
            .safeDrawingPadding()
            .testTag("stamp_set_bonus_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .padding(horizontal = 18.dp, vertical = 14.dp)
                .graphicsLayer {
                    scaleX = popScale.value
                    scaleY = popScale.value
                },
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(3.dp, FrogGold),
            elevation = CardDefaults.cardElevation(defaultElevation = 18.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                accent.copy(alpha = 0.18f),
                                MaterialTheme.colorScheme.surface
                            )
                        )
                    )
                    .padding(horizontal = 22.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(bonus.rarity.badgeBgHex),
                    border = BorderStroke(1.5.dp, accent)
                ) {
                    Text(
                        text = "${bonus.rarity.label.uppercase()} STAMP SET COMPLETE!",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(bonus.rarity.badgeTextHex),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Rotating celebratory burst + twinkling sparkles + golden trophy badge
                Box(
                    modifier = Modifier.size(130.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val c = Offset(size.width * 0.5f, size.height * 0.5f)
                        val r = size.minDimension * 0.48f
                        for (i in 0 until 12) {
                            val rad = ((rayAngle + i * 30f) * PI / 180.0)
                            drawLine(
                                color = if (i % 2 == 0) FrogGold.copy(alpha = 0.55f) else accent.copy(alpha = 0.45f),
                                start = c,
                                end = Offset(c.x + (cos(rad) * r).toFloat(), c.y + (sin(rad) * r).toFloat()),
                                strokeWidth = 5.dp.toPx()
                            )
                        }
                        // Twinkling orbiting sparkles
                        for (s in 0 until 6) {
                            val sRad = ((-rayAngle * 1.4f + s * 60f) * PI / 180.0)
                            val pulse = 0.55f + 0.45f * sin((rayAngle * 3f + s * 60f) * PI / 180.0).toFloat()
                            drawCircle(
                                color = FrogGold.copy(alpha = 0.85f * pulse),
                                radius = (3.5f * pulse + 1f).dp.toPx(),
                                center = Offset(
                                    c.x + (cos(sRad) * r * 0.92f).toFloat(),
                                    c.y + (sin(sRad) * r * 0.92f).toFloat()
                                )
                            )
                        }
                    }
                    StampSetMedallionArtwork(
                        rarity = bonus.rarity,
                        size = 98.dp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = bonus.badgeTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = bonus.badgeSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Gold Star Burst Reward Pill
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFFFFF5D6),
                    border = BorderStroke(1.8.dp, FrogGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        GoldStarTreasureEmblem(size = 32.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "+${bonus.bonusStars} Gold Stars Burst!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF7A4500)
                        )
                    }
                }

                if (exclusiveAccessory != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = accent.copy(alpha = 0.12f),
                        border = BorderStroke(1.8.dp, accent),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AccessoryIconPreview(accessory = exclusiveAccessory, size = 50.dp, animate = true)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Exclusive Frog Gear!",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = accent
                                )
                                Text(
                                    text = exclusiveAccessory.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Ready to wear in your Frog Wardrobe!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = onContinue,
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp)
                        .testTag("set_bonus_continue_button")
                ) {
                    Text(
                        text = "Awesome! Keep Hopping",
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
