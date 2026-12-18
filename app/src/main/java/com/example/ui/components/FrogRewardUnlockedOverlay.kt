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
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.Palette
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
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.frog.EquippedAccessories
import com.example.domain.frog.FrogAccessory
import com.example.domain.frog.FrogAppearance
import com.example.domain.frog.FrogTraitUnlockEvent
import com.example.domain.gamification.FrogSkin
import com.example.domain.gamification.PondBiome
import com.example.ui.theme.FrogGold
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.InkMuted
import com.example.ui.theme.SproutEmerald
import com.example.ui.theme.SunnyAmberOnSoft
import com.example.ui.theme.SunnyAmberSoft
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

sealed interface PendingFrogRewardReveal {
    val sourceLabel: String
    val rarityOrdinal: Int

    data class Accessory(
        val accessory: FrogAccessory,
        override val sourceLabel: String,
        val alreadyEquipped: Boolean = false
    ) : PendingFrogRewardReveal {
        override val rarityOrdinal: Int get() = accessory.rarity.ordinal
    }

    data class Skin(
        val skin: FrogSkin,
        override val sourceLabel: String
    ) : PendingFrogRewardReveal {
        override val rarityOrdinal: Int get() = skin.rarity.ordinal
    }

    data class Biome(
        val biome: PondBiome,
        override val sourceLabel: String
    ) : PendingFrogRewardReveal {
        override val rarityOrdinal: Int get() = biome.rarity.ordinal
    }

    data class FrogLookTrait(
        val trait: FrogTraitUnlockEvent,
        override val sourceLabel: String
    ) : PendingFrogRewardReveal {
        override val rarityOrdinal: Int get() = trait.tier.ordinal
    }
}

private data class RewardStyleMeta(
    val bannerRes: Int,
    val rarityLabel: String,
    val categoryLabel: String,
    val title: String,
    val description: String,
    val rarityBorder: Color,
    val rarityBg: Color,
    val rarityText: Color,
    val accentGlow: Color,
    val primaryCtaRes: Int,
    val primaryIcon: ImageVector,
    val secondaryCtaRes: Int?,
    val showEquipChoice: Boolean
)

/**
 * Celebratory Achievement Pop-Up shown right inside the Maths/English practice & shop flow
 * whenever the player unlocks a frog accessory, rare frog skin, pond biome, or frog look trait.
 */
@Composable
fun FrogRewardUnlockedOverlay(
    reveal: PendingFrogRewardReveal,
    frogAppearance: FrogAppearance,
    equippedAccessories: EquippedAccessories,
    onUnlockSound: (Int) -> Unit,
    onDismiss: (equipNow: Boolean) -> Unit
) {
    val meta = remember(reveal) {
        when (reveal) {
            is PendingFrogRewardReveal.Accessory -> RewardStyleMeta(
                bannerRes = R.string.frog_reward_accessory_banner,
                rarityLabel = reveal.accessory.rarity.label.uppercase(),
                categoryLabel = reveal.accessory.category.label.uppercase(),
                title = reveal.accessory.name,
                description = reveal.accessory.description,
                rarityBorder = Color(reveal.accessory.rarity.borderHex),
                rarityBg = Color(reveal.accessory.rarity.badgeColorHex),
                rarityText = Color(reveal.accessory.rarity.textColorHex),
                accentGlow = Color(reveal.accessory.rarity.glowHex),
                primaryCtaRes = if (reveal.alreadyEquipped) {
                    R.string.frog_reward_equipped_shop_cta
                } else {
                    R.string.frog_reward_wear_accessory_cta
                },
                primaryIcon = Icons.Filled.Checkroom,
                secondaryCtaRes = if (reveal.alreadyEquipped) null else R.string.frog_reward_save_wardrobe_cta,
                showEquipChoice = !reveal.alreadyEquipped
            )

            is PendingFrogRewardReveal.Skin -> RewardStyleMeta(
                bannerRes = R.string.frog_reward_skin_banner,
                rarityLabel = reveal.skin.rarity.label.uppercase(),
                categoryLabel = "RARE FROG SKIN",
                title = reveal.skin.name,
                description = reveal.skin.description,
                rarityBorder = Color(reveal.skin.rarity.borderHex),
                rarityBg = Color(reveal.skin.rarity.badgeBgHex),
                rarityText = Color(reveal.skin.rarity.badgeTextHex),
                accentGlow = Color(reveal.skin.auraHex),
                primaryCtaRes = R.string.frog_reward_wear_skin_cta,
                primaryIcon = Icons.Filled.AutoAwesome,
                secondaryCtaRes = R.string.frog_reward_save_collection_cta,
                showEquipChoice = true
            )

            is PendingFrogRewardReveal.Biome -> RewardStyleMeta(
                bannerRes = R.string.frog_reward_biome_banner,
                rarityLabel = reveal.biome.rarity.label.uppercase(),
                categoryLabel = "POND BIOME",
                title = reveal.biome.name,
                description = reveal.biome.description,
                rarityBorder = Color(reveal.biome.rarity.borderHex),
                rarityBg = Color(reveal.biome.rarity.badgeBgHex),
                rarityText = Color(reveal.biome.rarity.badgeTextHex),
                accentGlow = Color(reveal.biome.accentHex),
                primaryCtaRes = R.string.frog_reward_use_biome_cta,
                primaryIcon = Icons.Filled.Landscape,
                secondaryCtaRes = R.string.frog_reward_save_collection_cta,
                showEquipChoice = true
            )

            is PendingFrogRewardReveal.FrogLookTrait -> RewardStyleMeta(
                bannerRes = R.string.frog_reward_trait_banner,
                rarityLabel = reveal.trait.tier.label.uppercase(),
                categoryLabel = "FROG ${reveal.trait.tabLabel.uppercase()}",
                title = reveal.trait.traitName,
                description = reveal.trait.subtitle,
                rarityBorder = Color(reveal.trait.tier.borderHex),
                rarityBg = Color(reveal.trait.tier.badgeBgHex),
                rarityText = Color(reveal.trait.tier.badgeTextHex),
                accentGlow = Color(reveal.trait.tier.borderHex),
                primaryCtaRes = R.string.frog_reward_try_trait_cta,
                primaryIcon = Icons.Filled.Palette,
                secondaryCtaRes = R.string.frog_reward_save_customiser_cta,
                showEquipChoice = true
            )
        }
    }

    val stageScale = remember(reveal) { Animatable(0.25f) }
    val burstProgress = remember(reveal) { Animatable(0f) }
    val cardPop = remember(reveal) { Animatable(0f) }
    var showDetails by remember(reveal) { mutableStateOf(false) }

    val currentOnUnlockSound by rememberUpdatedState(onUnlockSound)

    val infinite = rememberInfiniteTransition(label = "frog_reward_unlock_ambient")
    val rayAngleState = infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(11500, easing = LinearEasing)),
        label = "frog_reward_rays"
    )
    val bobPhaseState = infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "frog_reward_bob"
    )

    LaunchedEffect(reveal) {
        currentOnUnlockSound(reveal.rarityOrdinal)
        launch {
            cardPop.animateTo(1f, tween(80))
            cardPop.animateTo(0f, spring(dampingRatio = 0.52f, stiffness = 460f))
        }
        launch {
            burstProgress.animateTo(1f, tween(880, easing = FastOutSlowInEasing))
        }
        launch {
            stageScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        delay(210L)
        showDetails = true
    }

    val confettiColors = remember(reveal) {
        listOf(
            FrogGold,
            meta.rarityBorder,
            meta.accentGlow,
            SproutEmerald,
            Color(0xFF38BDF8),
            Color(0xFFFF6B9D)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A1D24).copy(alpha = 0.84f))
            .safeDrawingPadding()
            .testTag("frog_reward_unlocked_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 430.dp)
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
                            text = stringResource(meta.bannerRes),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = SunnyAmberOnSoft,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = stringResource(R.string.frog_reward_won_in, reveal.sourceLabel),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = InkMuted,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Celebratory Stage with Spinning Rays, Confetti Burst, and Live Frog Preview
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(198.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val rayAngle = rayAngleState.value
                        val bp = burstProgress.value
                        val w = size.width
                        val h = size.height
                        val cx = w * 0.5f
                        val cy = h * 0.50f

                        val rayCount = if (reveal.rarityOrdinal >= 3) 16 else 12
                        for (i in 0 until rayCount) {
                            val angle = (rayAngle + i * (360f / rayCount)) * PI / 180.0
                            val rayCol = if (i % 2 == 0) FrogGold else meta.rarityBorder
                            drawLine(
                                color = rayCol.copy(alpha = 0.18f),
                                start = Offset(cx, cy),
                                end = Offset(
                                    cx + (cos(angle) * w * 0.54f).toFloat(),
                                    cy + (sin(angle) * h * 0.62f).toFloat()
                                ),
                                strokeWidth = 9.dp.toPx()
                            )
                        }

                        if (bp > 0.01f && bp < 0.99f) {
                            val alpha = (1f - bp).coerceIn(0f, 1f)
                            drawCircle(
                                color = FrogGold.copy(alpha = alpha * 0.55f),
                                radius = (42f + bp * 96f).dp.toPx().coerceAtMost(w * 0.48f),
                                center = Offset(cx, cy),
                                style = Stroke(width = (4f * alpha).dp.toPx())
                            )
                            for (i in 0 until 18) {
                                val ang = i * (2.0 * PI / 18.0)
                                val dist = (42f + bp * 88f) * density
                                val px = cx + (cos(ang) * dist).toFloat()
                                val py = cy + (sin(ang) * dist).toFloat()
                                drawCircle(
                                    color = confettiColors[i % confettiColors.size].copy(alpha = alpha),
                                    radius = (4.8f * alpha + 1.5f).dp.toPx(),
                                    center = Offset(px, py)
                                )
                            }
                        }

                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    meta.accentGlow.copy(alpha = 0.45f),
                                    meta.rarityBorder.copy(alpha = 0.18f),
                                    Color.Transparent
                                ),
                                center = Offset(cx, cy),
                                radius = 92.dp.toPx()
                            ),
                            radius = 92.dp.toPx(),
                            center = Offset(cx, cy)
                        )
                    }

                    val bobOffsetPx = sin(bobPhaseState.value) * 4f
                    Box(
                        modifier = Modifier
                            .graphicsLayer {
                                val s = stageScale.value.coerceAtLeast(0.05f)
                                scaleX = s
                                scaleY = s
                                translationY = bobOffsetPx * density
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        when (reveal) {
                            is PendingFrogRewardReveal.Accessory -> {
                                val previewEquipped = remember(equippedAccessories, reveal.accessory) {
                                    equippedAccessories.withEquipped(reveal.accessory)
                                }
                                Box(
                                    modifier = Modifier.size(180.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = Color.White,
                                        border = BorderStroke(3.5.dp, FrogGold),
                                        shadowElevation = 6.dp,
                                        modifier = Modifier.size(156.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Brush.verticalGradient(
                                                        listOf(Color.White, meta.rarityBg.copy(alpha = 0.65f))
                                                    )
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            ModularFrogCanvas(
                                                appearance = frogAppearance,
                                                equipped = previewEquipped,
                                                showLilyPad = true,
                                                animateIdle = true,
                                                modifier = Modifier.size(134.dp)
                                            )
                                        }
                                    }
                                    // Crisp standalone accessory medallion badge in bottom-right corner
                                    Surface(
                                        shape = CircleShape,
                                        color = Color.White,
                                        border = BorderStroke(2.2.dp, meta.rarityBorder),
                                        shadowElevation = 5.dp,
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .size(62.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            AccessoryIconPreview(
                                                accessory = reveal.accessory,
                                                size = 50.dp,
                                                animate = true
                                            )
                                        }
                                    }
                                }
                            }

                            is PendingFrogRewardReveal.Skin -> {
                                val previewAppearance = remember(frogAppearance, reveal.skin) {
                                    reveal.skin.applyTo(frogAppearance)
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White,
                                    border = BorderStroke(4.dp, meta.rarityBorder),
                                    shadowElevation = 8.dp,
                                    modifier = Modifier.size(164.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.radialGradient(
                                                    listOf(
                                                        Color.White,
                                                        Color(reveal.skin.auraHex).copy(alpha = 0.28f)
                                                    )
                                                )
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        ModularFrogCanvas(
                                            appearance = previewAppearance,
                                            equipped = equippedAccessories,
                                            showLilyPad = true,
                                            animateIdle = true,
                                            modifier = Modifier.size(142.dp)
                                        )
                                    }
                                }
                            }

                            is PendingFrogRewardReveal.Biome -> {
                                Box(
                                    modifier = Modifier
                                        .width(236.dp)
                                        .height(158.dp)
                                        .clip(RoundedCornerShape(24.dp))
                                        .border(3.5.dp, FrogGold, RoundedCornerShape(24.dp))
                                ) {
                                    PondBiomeBackdrop(
                                        biome = reveal.biome,
                                        isPracticeMode = false,
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        ModularFrogCanvas(
                                            appearance = frogAppearance,
                                            equipped = equippedAccessories,
                                            showLilyPad = true,
                                            animateIdle = true,
                                            modifier = Modifier
                                                .size(126.dp)
                                                .align(Alignment.Center)
                                        )
                                    }
                                }
                            }

                            is PendingFrogRewardReveal.FrogLookTrait -> {
                                val previewAppearance = remember(frogAppearance, reveal.trait) {
                                    reveal.trait.applyTo(frogAppearance)
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White,
                                    border = BorderStroke(4.dp, meta.rarityBorder),
                                    shadowElevation = 8.dp,
                                    modifier = Modifier.size(164.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(Color.White, meta.rarityBg.copy(alpha = 0.72f))
                                                )
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        ModularFrogCanvas(
                                            appearance = previewAppearance,
                                            equipped = equippedAccessories,
                                            showLilyPad = true,
                                            animateIdle = true,
                                            modifier = Modifier.size(142.dp)
                                        )
                                    }
                                }
                            }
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
                        // Rarity & Category Pill
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = meta.rarityBg,
                            border = BorderStroke(1.2.dp, meta.rarityBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = meta.rarityText,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "${meta.rarityLabel} • ${meta.categoryLabel}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = meta.rarityText
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = meta.title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = InkCharcoal,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.testTag("frog_reward_unlocked_title")
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = meta.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkMuted,
                            textAlign = TextAlign.Center
                        )

                        if (reveal is PendingFrogRewardReveal.Accessory && reveal.accessory.price > 0) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = SunnyAmberSoft,
                                border = BorderStroke(1.dp, FrogGold)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Star,
                                        contentDescription = null,
                                        tint = SunnyAmberOnSoft,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = reveal.accessory.rarity.tierTitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = SunnyAmberOnSoft
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Primary Action Button (Equip immediately & continue, or continue if already equipped)
                        Button(
                            onClick = { onDismiss(meta.showEquipChoice) },
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SproutEmerald),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 54.dp)
                                .testTag("frog_reward_unlocked_primary_button")
                        ) {
                            Icon(
                                imageVector = meta.primaryIcon,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(meta.primaryCtaRes),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                        }

                        if (meta.secondaryCtaRes != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = { onDismiss(false) },
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.5.dp, meta.rarityBorder.copy(alpha = 0.65f)),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("frog_reward_unlocked_secondary_button")
                            ) {
                                Text(
                                    text = stringResource(meta.secondaryCtaRes),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = InkCharcoal
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
