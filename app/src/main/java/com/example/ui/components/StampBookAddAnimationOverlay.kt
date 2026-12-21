package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.gamification.FrogStamp
import com.example.domain.gamification.StampRarity
import com.example.ui.theme.FrogGold
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.InkMuted
import com.example.ui.theme.SunnyAmber
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class PendingStampReveal(
    val stamp: FrogStamp,
    val isDuplicate: Boolean,
    val newCount: Int,
    val duplicateBonusStars: Int,
    val achievementTitle: String? = null,
    val achievementSubtitle: String? = null,
    val achievementBonusStars: Int = 0
) {
    val isAchievementUnlock: Boolean get() = !achievementTitle.isNullOrBlank()
}

/**
 * Full-screen theatrical "Add to Stamp Book" press animation:
 * 1. An open cream Frog Stamp Album page appears.
 * 2. The new stamp swoops in from above and lands in its numbered album slot.
 * 3. A wooden ink postmark stamper slams down with ink-ring + sparkle burst + sound!
 * 4. Reveals the frog's species name, rarity, real biology fun fact, and any shiny foil upgrade.
 */
@Composable
fun StampBookAddAnimationOverlay(
    reveal: PendingStampReveal,
    onStampSlamSound: () -> Unit,
    onContinue: () -> Unit
) {
    val stamp = reveal.stamp
    val haptics = rememberFroggyHaptics()
    val stampScale = remember(reveal) { Animatable(2.4f) }
    val stampOffsetY = remember(reveal) { Animatable(-240f) }
    val stampRotation = remember(reveal) { Animatable(-18f) }
    val bookTilt = remember(reveal) { Animatable(0f) }
    val stamperDrop = remember(reveal) { Animatable(-180f) }
    val stamperAlpha = remember(reveal) { Animatable(0f) }
    val burstProgress = remember(reveal) { Animatable(0f) }
    var showDetails by remember(reveal) { mutableStateOf(false) }
    var skipAnimation by remember(reveal) { mutableStateOf(false) }
    var didPlaySlam by remember(reveal) { mutableStateOf(false) }

    val currentOnStampSlamSound by rememberUpdatedState(onStampSlamSound)
    val infinite = rememberInfiniteTransition(label = "stamp_celebration_rays")
    val rayAngleState = infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(12000, easing = LinearEasing)),
        label = "rays"
    )

    LaunchedEffect(reveal, skipAnimation) {
        if (showDetails) return@LaunchedEffect
        if (skipAnimation) {
            stampOffsetY.snapTo(0f)
            stampScale.snapTo(1f)
            stampRotation.snapTo(0f)
            bookTilt.snapTo(0f)
            stamperAlpha.snapTo(0f)
            burstProgress.snapTo(1f)
            if (!didPlaySlam) {
                didPlaySlam = true
                haptics.rewardSlam()
                currentOnStampSlamSound()
            }
            showDetails = true
            return@LaunchedEffect
        }
        // Phase 1: Stamp swoops into the album slot
        launch {
            stampOffsetY.animateTo(
                0f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
            )
        }
        launch {
            stampScale.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
            )
        }
        launch {
            stampRotation.animateTo(
                0f,
                spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessLow)
            )
        }

        delay(440L)

        // Phase 2: Wooden rubber stamper drops & SLAMS onto the page!
        stamperAlpha.snapTo(1f)
        stamperDrop.animateTo(0f, tween(170, easing = FastOutSlowInEasing))
        if (!didPlaySlam) {
            didPlaySlam = true
            haptics.rewardSlam()
            currentOnStampSlamSound()
        }

        // Book impact shake + ink & sparkle burst
        launch {
            bookTilt.animateTo(1f, tween(70))
            bookTilt.animateTo(0f, spring(dampingRatio = 0.45f, stiffness = 500f))
        }
        launch {
            burstProgress.animateTo(1f, tween(700, easing = FastOutSlowInEasing))
        }

        delay(170L)
        // Lift stamper away
        launch {
            stamperDrop.animateTo(-140f, tween(220))
            stamperAlpha.animateTo(0f, tween(180))
        }

        delay(180L)
        showDetails = true
    }

    val rarityColor = Color(stamp.rarity.borderHex)
    val rarityBg = Color(stamp.rarity.badgeBgHex)
    val rarityText = Color(stamp.rarity.badgeTextHex)
    val sparkleColors = remember(rarityColor) {
        listOf(rarityColor, FrogGold, Color(0xFFFF85A2), Color(0xFF56CFE1))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A2418).copy(alpha = 0.78f))
            .clickable(enabled = !showDetails) { skipAnimation = true }
            .safeDrawingPadding()
            .testTag("stamp_add_animation_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .padding(horizontal = 20.dp, vertical = 14.dp)
                .graphicsLayer {
                    val impact = bookTilt.value
                    scaleX = 1f + impact * 0.03f
                    scaleY = 1f - impact * 0.03f
                },
            shape = RoundedCornerShape(30.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF3)),
            border = BorderStroke(3.dp, rarityColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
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
                    color = if (reveal.isAchievementUnlock) Color(0xFFFFF3CC) else rarityBg,
                    border = BorderStroke(1.5.dp, if (reveal.isAchievementUnlock) FrogGold else rarityColor)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (reveal.isAchievementUnlock) Icons.Filled.EmojiEvents else Icons.Filled.Book,
                            contentDescription = null,
                            tint = if (reveal.isAchievementUnlock) Color(0xFF9A5B00) else rarityText,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = when {
                                reveal.isAchievementUnlock -> "ACHIEVEMENT STAMP UNLOCKED!"
                                reveal.isDuplicate -> "SHINY FOIL UPGRADE! ★×${reveal.newCount}"
                                else -> "ADDED TO STAMP BOOK!"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (reveal.isAchievementUnlock) Color(0xFF7A4400) else rarityText
                        )
                    }
                }

                if (reveal.isAchievementUnlock) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color(0xFFFFF8E1),
                        border = BorderStroke(1.4.dp, FrogGold),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("achievement_stamp_banner")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = reveal.achievementTitle.orEmpty(),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = InkCharcoal
                                )
                                if (!reveal.achievementSubtitle.isNullOrBlank()) {
                                    Text(
                                        text = reveal.achievementSubtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkMuted
                                    )
                                }
                            }
                            if (reveal.achievementBonusStars > 0) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = FrogGold
                                ) {
                                    Text(
                                        text = "+${reveal.achievementBonusStars} ★",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF3E2700),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Open Stamp Book Page + Swooping Stamp + Stamper Impact Stage
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Rotating rarity rays + Open Album Page + Burst particles
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width * 0.5f
                        val cy = size.height * 0.5f

                        // Spinning rarity light rays behind the album page
                        val rayAngle = rayAngleState.value
                        val rayCount = if (stamp.rarity == StampRarity.MYTHIC) 16 else 10
                        for (i in 0 until rayCount) {
                            val angle = (rayAngle + i * (360f / rayCount)) * PI / 180.0
                            drawLine(
                                color = rarityColor.copy(alpha = 0.16f),
                                start = Offset(cx, cy),
                                end = Offset(
                                    cx + (cos(angle) * size.width * 0.55f).toFloat(),
                                    cy + (sin(angle) * size.height * 0.65f).toFloat()
                                ),
                                strokeWidth = 10.dp.toPx()
                            )
                        }

                        // Stitched leather album page background
                        val pageW = size.width * 0.86f
                        val pageH = size.height * 0.88f
                        val pLeft = cx - pageW * 0.5f
                        val pTop = cy - pageH * 0.5f
                        drawRoundRect(
                            color = Color(0xFF7B5230),
                            topLeft = Offset(pLeft - 5.dp.toPx(), pTop - 4.dp.toPx()),
                            size = Size(pageW + 10.dp.toPx(), pageH + 8.dp.toPx()),
                            cornerRadius = CornerRadius(18.dp.toPx())
                        )
                        drawRoundRect(
                            color = Color(0xFFFFF8E7),
                            topLeft = Offset(pLeft, pTop),
                            size = Size(pageW, pageH),
                            cornerRadius = CornerRadius(14.dp.toPx())
                        )
                        // Center album spine crease
                        drawLine(
                            color = Color(0xFFDDCBB0),
                            start = Offset(cx - pageW * 0.36f, pTop + 6.dp.toPx()),
                            end = Offset(cx - pageW * 0.36f, pTop + pageH - 6.dp.toPx()),
                            strokeWidth = 2.dp.toPx()
                        )
                        // Slot outline waiting for stamp
                        val slotW = 132.dp.toPx()
                        val slotH = 152.dp.toPx()
                        drawRoundRect(
                            color = rarityColor.copy(alpha = 0.32f),
                            topLeft = Offset(cx - slotW * 0.5f, cy - slotH * 0.5f),
                            size = Size(slotW, slotH),
                            cornerRadius = CornerRadius(10.dp.toPx()),
                            style = Stroke(width = 2.dp.toPx())
                        )

                        // Impact ink rings & colorful confetti sparkles!
                        val bp = burstProgress.value
                        if (bp > 0.01f && bp < 0.99f) {
                            val ringAlpha = (1f - bp).coerceIn(0f, 1f)
                            drawCircle(
                                color = rarityColor.copy(alpha = ringAlpha * 0.55f),
                                radius = (40f + bp * 110f).dp.toPx().coerceAtMost(size.width * 0.5f),
                                center = Offset(cx, cy),
                                style = Stroke(width = (4f * ringAlpha).dp.toPx())
                            )
                            for (i in 0 until 14) {
                                val a = (i * (360.0 / 14.0)) * PI / 180.0
                                val dist = (38f + bp * 92f) * density
                                val sx = cx + (cos(a) * dist).toFloat()
                                val sy = cy + (sin(a) * dist).toFloat()
                                drawCircle(
                                    color = sparkleColors[i % sparkleColors.size].copy(alpha = ringAlpha),
                                    radius = (5.5f * ringAlpha).dp.toPx(),
                                    center = Offset(sx, sy)
                                )
                            }
                        }
                    }

                    // Swooping Frog Stamp landing into the slot
                    FrogStampArtwork(
                        stamp = stamp,
                        collected = true,
                        duplicateCount = reveal.newCount,
                        size = 130.dp,
                        modifier = Modifier.graphicsLayer {
                            scaleX = stampScale.value
                            scaleY = stampScale.value
                            translationY = stampOffsetY.value
                            rotationZ = stampRotation.value
                        }
                    )

                    // Animated Wooden Rubber Stamper slamming onto the corner!
                    if (stamperAlpha.value > 0.02f) {
                        Canvas(
                            modifier = Modifier
                                .size(76.dp)
                                .align(Alignment.TopEnd)
                                .padding(top = 18.dp, end = 48.dp)
                                .graphicsLayer {
                                    alpha = stamperAlpha.value
                                    translationY = stamperDrop.value
                                }
                        ) {
                            val w = size.width
                            val h = size.height
                            // Handle knob
                            drawCircle(Color(0xFF8D5524), w * 0.22f, Offset(w * 0.5f, h * 0.22f))
                            // Handle neck
                            drawRoundRect(
                                color = Color(0xFFA66B36),
                                topLeft = Offset(w * 0.38f, h * 0.26f),
                                size = Size(w * 0.24f, h * 0.40f),
                                cornerRadius = CornerRadius(6.dp.toPx())
                            )
                            // Wooden base block
                            drawRoundRect(
                                color = Color(0xFF6B3E17),
                                topLeft = Offset(w * 0.12f, h * 0.62f),
                                size = Size(w * 0.76f, h * 0.22f),
                                cornerRadius = CornerRadius(5.dp.toPx())
                            )
                            // Ink rubber pad
                            drawRoundRect(
                                color = rarityColor,
                                topLeft = Offset(w * 0.16f, h * 0.84f),
                                size = Size(w * 0.68f, h * 0.10f),
                                cornerRadius = CornerRadius(3.dp.toPx())
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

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
                                    text = if (reveal.isAchievementUnlock) {
                                        "${stamp.rarity.label.uppercase()} ACHIEVEMENT  •  #${stamp.number}"
                                    } else {
                                        "${stamp.rarity.label.uppercase()} STAMP  •  #${stamp.number}"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = rarityText
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = stamp.name,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = InkCharcoal,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "${stamp.scientificName} • ${stamp.habitat}",
                            style = MaterialTheme.typography.bodySmall,
                            fontStyle = FontStyle.Italic,
                            color = InkMuted,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFFF3F8F1),
                            border = BorderStroke(1.dp, Color(0xFFD2E5D3)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stamp.funFact,
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkCharcoal,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }

                        if (reveal.isDuplicate && reveal.duplicateBonusStars > 0) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color(0xFFFFF2D4),
                                border = BorderStroke(1.2.dp, FrogGold)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Star,
                                        contentDescription = null,
                                        tint = SunnyAmber,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Duplicate Bonus: +${reveal.duplicateBonusStars} Gold Stars!",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF6B4200)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = onContinue,
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = rarityColor),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 54.dp)
                                .testTag("stamp_reveal_continue_button")
                        ) {
                            Text(
                                text = "Awesome! Keep Hopping",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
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
