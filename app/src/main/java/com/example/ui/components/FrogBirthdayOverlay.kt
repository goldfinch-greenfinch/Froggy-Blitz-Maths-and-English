package com.example.ui.components

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.frog.EquippedAccessories
import com.example.domain.frog.FrogAppearance
import com.example.domain.gamification.FrogBirthdayEngine
import com.example.domain.gamification.FrogBirthdayGift
import com.example.domain.gamification.FrogSkin
import com.example.domain.gamification.PendingFrogBirthday
import com.example.domain.gamification.PondBiome
import com.example.domain.gamification.PondCritter
import com.example.ui.theme.FrogGold
import com.example.ui.theme.GentleCoral
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.InkMuted
import com.example.ui.theme.SkyCerulean
import com.example.ui.theme.SproutEmerald
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.SunnyAmberOnSoft
import com.example.ui.theme.SunnyAmberSoft
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val PARTY_CONFETTI_COLORS = listOf(
    Color(0xFFFF6B9D),
    SunnyAmber,
    SproutEmerald,
    SkyCerulean,
    Color(0xFF9B5DE5),
    GentleCoral
)

private val BALLOON_PALETTE = listOf(
    Color(0xFFFF5E8E), // Berry Pink
    Color(0xFFFFB703), // Sunny Gold
    Color(0xFF2EC4B6), // Lagoon Teal
    Color(0xFF3A86FF), // Sky Blue
    Color(0xFF9B5DE5)  // Party Violet
)

private enum class BirthdayOverlayStage {
    CELEBRATION,
    BALLOON_GAME
}

/**
 * Full-screen Frog Learning Age Birthday celebration overlay with:
 * 1) Birthday party celebration, flickering birthday cake candles, and Special Birthday Achievement.
 * 2) "Birthday Balloon Pop!" — a brand-new interactive mini-game where the player pops one of
 *    5 floating mystery party balloons to randomly unwrap and claim a guaranteed FREE gift!
 */
@Composable
fun FrogBirthdayOverlay(
    birthday: PendingFrogBirthday,
    frogName: String,
    frogAppearance: FrogAppearance,
    equippedAccessories: EquippedAccessories,
    onPickGift: (Int) -> Unit,
    onClaimGift: (equipIfPossible: Boolean) -> Unit
) {
    var stage by remember(birthday.ageYears) {
        mutableStateOf(
            if (birthday.pickedIndex != null) BirthdayOverlayStage.BALLOON_GAME
            else BirthdayOverlayStage.CELEBRATION
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "frog_birthday_fx")
    val confettiPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3400, easing = LinearEasing), RepeatMode.Restart),
        label = "birthday_confetti"
    )
    val bobPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "birthday_bob"
    )
    val candleFlicker by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(tween(420, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "candle_flicker"
    )

    val revealScale = remember(birthday.pickedIndex) { Animatable(if (birthday.pickedIndex != null) 0.55f else 1f) }
    LaunchedEffect(birthday.pickedIndex) {
        if (birthday.pickedIndex != null) {
            revealScale.snapTo(0.55f)
            revealScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A241A).copy(alpha = 0.82f))
            .testTag("frog_birthday_overlay"),
        contentAlignment = Alignment.Center
    ) {
        // Falling party confetti & streamers
        Canvas(modifier = Modifier.fillMaxSize()) {
            for (i in 0 until 34) {
                val x = ((i * 67) % 100) / 100f * size.width + sin(confettiPhase * 6.28f + i) * 24f
                val y = ((confettiPhase + i * 0.11f) % 1f) * size.height
                val col = PARTY_CONFETTI_COLORS[i % PARTY_CONFETTI_COLORS.size]
                if (i % 3 == 0) {
                    drawRoundRect(
                        color = col.copy(alpha = 0.88f),
                        topLeft = Offset(x, y),
                        size = Size(12f, 6f),
                        cornerRadius = CornerRadius(3f, 3f)
                    )
                } else {
                    drawCircle(
                        color = col.copy(alpha = 0.85f),
                        radius = 5f + (i % 3) * 2.5f,
                        center = Offset(x, y)
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 440.dp),
                shape = RoundedCornerShape(32.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDF7)),
                border = BorderStroke(3.dp, FrogGold),
                elevation = CardDefaults.cardElevation(defaultElevation = 18.dp)
            ) {
                AnimatedContent(
                    targetState = stage,
                    transitionSpec = {
                        (fadeIn(tween(240)) + scaleIn(initialScale = 0.94f, animationSpec = tween(240)))
                            .togetherWith(fadeOut(tween(180)))
                    },
                    label = "birthday_stage_transition"
                ) { currentStage ->
                    when (currentStage) {
                        BirthdayOverlayStage.CELEBRATION -> {
                            BirthdayPartyStage(
                                birthday = birthday,
                                frogName = frogName,
                                frogAppearance = frogAppearance,
                                equippedAccessories = equippedAccessories,
                                bobPhase = bobPhase,
                                candleFlicker = candleFlicker,
                                onPlayGiftGame = { stage = BirthdayOverlayStage.BALLOON_GAME }
                            )
                        }
                        BirthdayOverlayStage.BALLOON_GAME -> {
                            BirthdayBalloonGameStage(
                                birthday = birthday,
                                frogName = frogName,
                                frogAppearance = frogAppearance,
                                equippedAccessories = equippedAccessories,
                                bobPhase = bobPhase,
                                revealScale = revealScale.value,
                                onPickGift = onPickGift,
                                onClaimGift = onClaimGift
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BirthdayPartyStage(
    birthday: PendingFrogBirthday,
    frogName: String,
    frogAppearance: FrogAppearance,
    equippedAccessories: EquippedAccessories,
    bobPhase: Float,
    candleFlicker: Float,
    onPlayGiftGame: () -> Unit
) {
    val cleanName = frogName.trim().ifEmpty { "Your Frog" }
    val ordinal = FrogBirthdayEngine.ordinalAge(birthday.ageYears)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFFFFF3C4),
                        Color(0xFFFFFDF7),
                        Color(0xFFE8FAEE)
                    )
                )
            )
            .padding(horizontal = 22.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = Color(0xFFFFE5EE),
            border = BorderStroke(1.5.dp, Color(0xFFFF5E8E))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Cake,
                    contentDescription = null,
                    tint = Color(0xFFD81B60),
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "FROG BIRTHDAY MILESTONE!",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF9B1145)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Happy $ordinal Birthday, $cleanName!",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = InkCharcoal,
            textAlign = TextAlign.Center,
            modifier = Modifier.testTag("birthday_headline")
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = FrogBirthdayEngine.birthdayWish(birthday.ageYears, cleanName),
            style = MaterialTheme.typography.bodyMedium,
            color = InkMuted,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Frog + Birthday Lily Cake celebration stage
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.Bottom
        ) {
            Box(
                modifier = Modifier
                    .size(126.dp)
                    .graphicsLayer {
                        translationY = sin(bobPhase) * 6f
                    },
                contentAlignment = Alignment.Center
            ) {
                ModularFrogCanvas(
                    appearance = frogAppearance,
                    equipped = equippedAccessories,
                    showLilyPad = true,
                    animateIdle = true,
                    modifier = Modifier.size(120.dp)
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            BirthdayCakeIllustration(
                candleCount = birthday.ageYears,
                flicker = candleFlicker,
                modifier = Modifier.size(width = 118.dp, height = 114.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Special Birthday Achievement Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("birthday_achievement_card"),
            shape = RoundedCornerShape(22.dp),
            color = SunnyAmberSoft.copy(alpha = 0.72f),
            border = BorderStroke(1.8.dp, FrogGold)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FrogTrophyBadgeThumbnail(size = 46.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "SPECIAL ACHIEVEMENT UNLOCKED!",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = SunnyAmberOnSoft
                    )
                    Text(
                        text = birthday.achievement.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = InkCharcoal
                    )
                    Text(
                        text = "${birthday.achievement.subtitle} (+5 ★)",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onPlayGiftGame,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .testTag("birthday_play_gift_game_button"),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFE03E78),
                contentColor = Color.White
            ),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.CardGiftcard,
                contentDescription = null,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Play Birthday Balloon Pop!",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Pop a mystery party balloon to win a FREE birthday gift!",
            style = MaterialTheme.typography.labelMedium,
            color = InkMuted,
            textAlign = TextAlign.Center
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BirthdayBalloonGameStage(
    birthday: PendingFrogBirthday,
    frogName: String,
    frogAppearance: FrogAppearance,
    equippedAccessories: EquippedAccessories,
    bobPhase: Float,
    revealScale: Float,
    onPickGift: (Int) -> Unit,
    onClaimGift: (equipIfPossible: Boolean) -> Unit
) {
    val pickedGift = birthday.pickedGift
    val cleanName = frogName.trim().ifEmpty { "Your Frog" }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFFEAF7FF),
                        Color(0xFFFFFDF7),
                        Color(0xFFFFF5E1)
                    )
                )
            )
            .padding(horizontal = 20.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = SunnyAmberSoft,
            border = BorderStroke(1.5.dp, FrogGold)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.CardGiftcard,
                    contentDescription = null,
                    tint = SunnyAmberOnSoft,
                    modifier = Modifier.size(17.dp)
                )
                Text(
                    text = "BIRTHDAY BALLOON POP!",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = SunnyAmberOnSoft
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (pickedGift == null) {
            Text(
                text = "Pick a Mystery Balloon!",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = InkCharcoal,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Every balloon hides a FREE ${FrogBirthdayEngine.ordinalAge(birthday.ageYears)} birthday gift for $cleanName. Tap one to pop it!",
                style = MaterialTheme.typography.bodyMedium,
                color = InkMuted,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 5 floating glossy party balloons with dangling wrapped gifts
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("birthday_balloon_grid"),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                maxItemsInEachRow = 3
            ) {
                birthday.giftOptions.forEachIndexed { index, _ ->
                    val balloonColor = BALLOON_PALETTE[index % BALLOON_PALETTE.size]
                    val floatY = sin(bobPhase + index * 1.15f) * 7f
                    FloatingGiftBalloon(
                        index = index,
                        balloonColor = balloonColor,
                        floatOffsetPx = floatY,
                        onPop = { onPickGift(index) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "100% Free Gift Guaranteed!",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = SproutEmerald
            )
        } else {
            // Gift Unwrapped Reveal!
            Text(
                text = "POP! Free Birthday Gift!",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFFD81B60),
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("birthday_gift_revealed_title")
            )

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        scaleX = revealScale
                        scaleY = revealScale
                    }
                    .testTag("birthday_gift_showcase_card"),
                shape = RoundedCornerShape(26.dp),
                color = Color.White,
                border = BorderStroke(2.5.dp, Color(pickedGift.accentHex)),
                shadowElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(pickedGift.badgeBgHex)
                        ) {
                            Text(
                                text = pickedGift.rarityLabel.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(pickedGift.badgeTextHex),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = pickedGift.categoryLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    BirthdayGiftPreviewArtwork(
                        gift = pickedGift,
                        frogAppearance = frogAppearance,
                        equippedAccessories = equippedAccessories
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = pickedGift.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = InkCharcoal,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = pickedGift.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Peek at the other floating balloons
            val unpicked = birthday.giftOptions.mapIndexedNotNull { idx, g ->
                if (idx != birthday.pickedIndex) g else null
            }
            if (unpicked.isNotEmpty()) {
                Text(
                    text = "Also hidden in the other balloons:",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    unpicked.forEach { other ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFF3F7F4),
                            border = BorderStroke(1.dp, Color(0xFFD5E3DA))
                        ) {
                            Text(
                                text = other.title,
                                style = MaterialTheme.typography.labelSmall,
                                color = InkMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            val canEquip = pickedGift is FrogBirthdayGift.Accessory ||
                pickedGift is FrogBirthdayGift.Collectible
            val primaryLabel = when (pickedGift) {
                is FrogBirthdayGift.Accessory -> "Wear Now & Keep Hopping!"
                is FrogBirthdayGift.Collectible -> when (pickedGift.item) {
                    is FrogSkin -> "Wear Skin & Keep Hopping!"
                    is PondBiome -> "Use World & Keep Hopping!"
                    is PondCritter -> "Add Pet & Keep Hopping!"
                }
                else -> "Collect Gift & Keep Hopping!"
            }

            Button(
                onClick = { onClaimGift(canEquip) },
                enabled = !birthday.isClaimed,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .testTag("birthday_claim_gift_button"),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SproutEmerald,
                    contentColor = Color.White
                )
            ) {
                Icon(
                    imageVector = if (pickedGift is FrogBirthdayGift.Accessory) Icons.Filled.Checkroom else Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = primaryLabel,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            if (canEquip) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { onClaimGift(false) },
                    enabled = !birthday.isClaimed,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("birthday_save_gift_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = "Keep in Collection & Continue",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun FloatingGiftBalloon(
    index: Int,
    balloonColor: Color,
    floatOffsetPx: Float,
    onPop: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(92.dp)
            .heightIn(min = 118.dp)
            .graphicsLayer { translationY = floatOffsetPx }
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onPop)
            .semantics {
                role = Role.Button
                contentDescription = "Mystery Birthday Balloon ${index + 1}. Tap to pop for a free gift."
            }
            .testTag("birthday_balloon_$index")
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(modifier = Modifier.size(width = 76.dp, height = 104.dp)) {
            val cx = size.width * 0.5f
            val balloonCy = size.height * 0.34f
            val rx = size.width * 0.39f
            val ry = size.height * 0.31f

            // Wavy balloon string down to gift box
            val stringPath = Path().apply {
                moveTo(cx, balloonCy + ry + 5f)
                cubicTo(
                    cx - 7f, balloonCy + ry + 16f,
                    cx + 7f, balloonCy + ry + 26f,
                    cx, size.height * 0.77f
                )
            }
            drawPath(
                path = stringPath,
                color = Color(0xFF7A8B82),
                style = Stroke(width = 2.4f, cap = StrokeCap.Round)
            )

            // Balloon oval body
            drawOval(
                color = balloonColor,
                topLeft = Offset(cx - rx, balloonCy - ry),
                size = Size(rx * 2f, ry * 2f)
            )
            // Glossy shine highlight
            drawOval(
                color = Color.White.copy(alpha = 0.36f),
                topLeft = Offset(cx - rx * 0.62f, balloonCy - ry * 0.68f),
                size = Size(rx * 0.45f, ry * 0.52f)
            )
            // Knot triangle
            val knot = Path().apply {
                moveTo(cx - 5f, balloonCy + ry + 5f)
                lineTo(cx + 5f, balloonCy + ry + 5f)
                lineTo(cx, balloonCy + ry - 1f)
                close()
            }
            drawPath(knot, color = balloonColor)

            // Little wrapped mystery gift box hanging below
            val boxW = size.width * 0.34f
            val boxH = size.height * 0.20f
            val boxLeft = cx - boxW * 0.5f
            val boxTop = size.height * 0.76f
            drawRoundRect(
                color = SunnyAmber,
                topLeft = Offset(boxLeft, boxTop),
                size = Size(boxW, boxH),
                cornerRadius = CornerRadius(5f, 5f)
            )
            // Ribbon cross
            drawRect(
                color = Color(0xFFE03E78),
                topLeft = Offset(cx - 2.5f, boxTop),
                size = Size(5f, boxH)
            )
            drawRect(
                color = Color(0xFFE03E78),
                topLeft = Offset(boxLeft, boxTop + boxH * 0.42f),
                size = Size(boxW, 4.5f)
            )
        }
        Text(
            text = "Pop #${index + 1}",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.ExtraBold,
            color = InkCharcoal
        )
    }
}

@Composable
private fun BirthdayCakeIllustration(
    candleCount: Int,
    flicker: Float,
    modifier: Modifier = Modifier
) {
    val visibleCandles = candleCount.coerceIn(1, 7)
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val plateY = h * 0.88f

        // Lily pad cake plate
        drawOval(
            color = Color(0xFF42B874),
            topLeft = Offset(w * 0.05f, plateY - h * 0.08f),
            size = Size(w * 0.90f, h * 0.16f)
        )

        // Bottom sponge tier
        val tierLeft = w * 0.14f
        val tierWidth = w * 0.72f
        val tierTop = h * 0.46f
        val tierHeight = h * 0.40f
        drawRoundRect(
            color = Color(0xFFFFD6A5),
            topLeft = Offset(tierLeft, tierTop),
            size = Size(tierWidth, tierHeight),
            cornerRadius = CornerRadius(14f, 14f)
        )
        // Strawberry jam stripe
        drawRect(
            color = Color(0xFFFF6B9D),
            topLeft = Offset(tierLeft, tierTop + tierHeight * 0.48f),
            size = Size(tierWidth, tierHeight * 0.14f)
        )
        // Frosting cap with scallops
        drawRoundRect(
            color = Color(0xFFFFF5F8),
            topLeft = Offset(tierLeft - 3f, tierTop - 2f),
            size = Size(tierWidth + 6f, tierHeight * 0.34f),
            cornerRadius = CornerRadius(14f, 14f)
        )
        for (i in 0 until 5) {
            val sx = tierLeft + tierWidth * (0.12f + i * 0.19f)
            drawCircle(
                color = Color(0xFFFFF5F8),
                radius = w * 0.075f,
                center = Offset(sx, tierTop + tierHeight * 0.30f)
            )
        }
        // Party sprinkles
        val sprinkleCols = listOf(Color(0xFFFF5E8E), SkyCerulean, SunnyAmber, SproutEmerald)
        for (i in 0 until 6) {
            val sx = tierLeft + tierWidth * (0.14f + i * 0.14f)
            val sy = tierTop + tierHeight * (0.14f + (i % 2) * 0.10f)
            drawCircle(
                color = sprinkleCols[i % sprinkleCols.size],
                radius = 3.2f,
                center = Offset(sx, sy)
            )
        }

        // Lit birthday candles
        val candleStartX = tierLeft + tierWidth * 0.16f
        val candleSpan = tierWidth * 0.68f
        val candleW = (w * 0.06f).coerceAtLeast(6f)
        val candleH = h * 0.24f
        val candleTop = tierTop - candleH + 2f
        for (i in 0 until visibleCandles) {
            val frac = if (visibleCandles == 1) 0.5f else i.toFloat() / (visibleCandles - 1)
            val cx = candleStartX + candleSpan * frac
            val cCol = PARTY_CONFETTI_COLORS[i % PARTY_CONFETTI_COLORS.size]
            drawRoundRect(
                color = cCol,
                topLeft = Offset(cx - candleW * 0.5f, candleTop),
                size = Size(candleW, candleH),
                cornerRadius = CornerRadius(3f, 3f)
            )
            // Warm glow halo
            drawCircle(
                color = SunnyAmber.copy(alpha = 0.28f * flicker),
                radius = 10f * flicker,
                center = Offset(cx, candleTop - 7f)
            )
            // Flame teardrop
            drawOval(
                color = Color(0xFFFF9F1C),
                topLeft = Offset(cx - 4.5f * flicker, candleTop - 14f * flicker),
                size = Size(9f * flicker, 13f * flicker)
            )
            drawOval(
                color = Color(0xFFFFF3B0),
                topLeft = Offset(cx - 2.2f, candleTop - 10f),
                size = Size(4.4f, 7f)
            )
        }
    }
}

@Composable
private fun BirthdayGiftPreviewArtwork(
    gift: FrogBirthdayGift,
    frogAppearance: FrogAppearance,
    equippedAccessories: EquippedAccessories
) {
    when (gift) {
        is FrogBirthdayGift.Accessory -> {
            val previewEquipped = remember(equippedAccessories, gift.accessory) {
                equippedAccessories.withEquipped(gift.accessory)
            }
            Box(modifier = Modifier.size(134.dp), contentAlignment = Alignment.Center) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFF4FBF6),
                    border = BorderStroke(2.5.dp, Color(gift.accentHex)),
                    modifier = Modifier.size(122.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        ModularFrogCanvas(
                            appearance = frogAppearance,
                            equipped = previewEquipped,
                            showLilyPad = true,
                            animateIdle = true,
                            modifier = Modifier.size(106.dp)
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    border = BorderStroke(2.dp, Color(gift.accentHex)),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        AccessoryIconPreview(accessory = gift.accessory, size = 38.dp, animate = true)
                    }
                }
            }
        }
        is FrogBirthdayGift.Collectible -> {
            when (val item = gift.item) {
                is PondCritter -> {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFFF4FBF6),
                        border = BorderStroke(2.5.dp, Color(gift.accentHex)),
                        modifier = Modifier.size(116.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            PondCritterPreviewIcon(critter = item, size = 86.dp, animate = true)
                        }
                    }
                }
                is FrogSkin -> {
                    val skinned = remember(frogAppearance, item) { item.applyTo(frogAppearance) }
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFFF4FBF6),
                        border = BorderStroke(2.5.dp, Color(gift.accentHex)),
                        modifier = Modifier.size(122.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            ModularFrogCanvas(
                                appearance = skinned,
                                equipped = equippedAccessories,
                                showLilyPad = true,
                                animateIdle = true,
                                modifier = Modifier.size(106.dp)
                            )
                        }
                    }
                }
                is PondBiome -> {
                    Box(
                        modifier = Modifier
                            .size(width = 160.dp, height = 96.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(item.topBgHex),
                                        Color(item.midBgHex),
                                        Color(item.bottomBgHex)
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        ModularFrogCanvas(
                            appearance = frogAppearance,
                            equipped = equippedAccessories,
                            showLilyPad = true,
                            animateIdle = true,
                            modifier = Modifier.size(82.dp)
                        )
                    }
                }
            }
        }
        is FrogBirthdayGift.PetFood -> {
            Surface(
                shape = CircleShape,
                color = Color(gift.badgeBgHex).copy(alpha = 0.55f),
                border = BorderStroke(2.5.dp, Color(gift.accentHex)),
                modifier = Modifier.size(112.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    PetTreatIcon(treat = gift.food.toTreatInfo(), size = 76.dp)
                }
            }
        }
        is FrogBirthdayGift.Stamp -> {
            FrogStampArtwork(
                stamp = gift.stamp,
                collected = true,
                size = 122.dp,
                duplicateCount = if (gift.isDuplicate) 2 else 1
            )
        }
        is FrogBirthdayGift.BonusBundle -> {
            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = SunnyAmberSoft,
                    border = BorderStroke(2.5.dp, FrogGold),
                    modifier = Modifier.size(76.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = Color(0xFFD97706),
                            modifier = Modifier.size(30.dp)
                        )
                        Text(
                            text = "+${gift.stars}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = SunnyAmberOnSoft
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFE0F7FA),
                    border = BorderStroke(2.5.dp, SkyCerulean),
                    modifier = Modifier.size(76.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Key,
                            contentDescription = null,
                            tint = SkyCerulean,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = "+${gift.keys}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF0A5C75)
                        )
                    }
                }
            }
        }
    }
}
