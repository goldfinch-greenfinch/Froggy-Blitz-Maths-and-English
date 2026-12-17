package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.curriculum.AchievementDefinition
import com.example.ui.theme.GentleCoral
import com.example.ui.theme.SkyCerulean
import com.example.ui.theme.SproutEmerald
import com.example.ui.theme.SunnyAmber
import kotlin.math.sin

private val TROPHY_CONFETTI_COLORS = listOf(SunnyAmber, SproutEmerald, SkyCerulean, Color(0xFFFF9EC5), GentleCoral)

/**
 * Full-screen celebratory Frog Trophy Achievement Unlocked overlay used during practice
 * and when tapping an earned frog achievement on the Frog Pond stats screen.
 */
@Composable
fun FrogTrophyCelebrationOverlay(
    achievement: AchievementDefinition,
    onContinue: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "frog_trophy_fx")
    val phaseState = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
        label = "confetti_phase"
    )
    val trophyBobYState = infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "trophy_bob"
    )

    val tapToContinueText = stringResource(R.string.achievement_tap_to_continue)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF062A1B).copy(alpha = 0.68f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClickLabel = tapToContinueText,
                onClick = onContinue
            )
            .testTag("achievement_overlay"),
        contentAlignment = Alignment.Center
    ) {
        // Falling pond sparkles & golden firefly confetti
        Canvas(modifier = Modifier.fillMaxSize()) {
            val phase = phaseState.value
            for (i in 0 until 32) {
                val x = ((i * 73) % 100) / 100f * size.width + sin(phase * 6.28f + i) * 26f
                val y = ((phase + (i * 0.13f)) % 1f) * size.height
                drawCircle(
                    color = TROPHY_CONFETTI_COLORS[i % TROPHY_CONFETTI_COLORS.size],
                    radius = (6f + (i % 4) * 3.2f),
                    center = Offset(x, y)
                )
            }
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            val trophySize = if (maxHeight < 620.dp) 144.dp else 184.dp

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp),
                shape = RoundedCornerShape(34.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(3.dp, SunnyAmber.copy(alpha = 0.85f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 14.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    SunnyAmber.copy(alpha = 0.14f),
                                    MaterialTheme.colorScheme.surface,
                                    SproutEmerald.copy(alpha = 0.08f)
                                )
                            )
                        )
                        .padding(horizontal = 24.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.dp, SproutEmerald.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = "FROG ACHIEVEMENT UNLOCKED!",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Frog-themed trophy picture hero medallion
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .graphicsLayer {
                                translationY = trophyBobYState.value * density
                            }
                            .size(trophySize)
                            .clip(RoundedCornerShape(32.dp))
                            .border(
                                width = 4.dp,
                                brush = Brush.linearGradient(
                                    colors = listOf(SunnyAmber, Color(0xFFFFE57F), SproutEmerald)
                                ),
                                shape = RoundedCornerShape(32.dp)
                            )
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_frog_trophy),
                            contentDescription = "Frog trophy achievement picture",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("frog_trophy_image")
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = achievement.title,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = achievement.subtitle,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        border = BorderStroke(1.5.dp, SunnyAmber),
                        modifier = Modifier.testTag("achievement_stars_earned")
                    ) {
                        Text(
                            text = "+5 ★ Stars Earned!",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = tapToContinueText,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Compact circular frog-trophy badge thumbnail for earned achievements in lists/shelves.
 */
@Composable
fun FrogTrophyBadgeThumbnail(
    size: Dp = 28.dp,
    modifier: Modifier = Modifier
) {
    Image(
        painter = painterResource(id = R.drawable.img_frog_trophy),
        contentDescription = "Frog trophy badge",
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .border(1.5.dp, SunnyAmber, CircleShape)
    )
}
