package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.frog.EquippedAccessories
import com.example.domain.frog.FrogAppearance
import com.example.ui.theme.FrogGold
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.InkMuted
import com.example.ui.theme.SkyCerulean
import com.example.ui.theme.SproutEmerald
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.SunnyAmberSoft
import com.example.ui.viewmodel.BatchedRewardItem

/**
 * Consolidated multi-item reward reveal carousel (item 11) shown when 2+ unlocks trigger
 * on the same turn (e.g., Achievement Stamp + Set Bonus + Pet Food + Frog Look Trait).
 * Replaces long chains of blocking pop-ups with one punchy, tap-through showcase!
 */
@Composable
fun MultiRewardCelebrationOverlay(
    items: List<BatchedRewardItem>,
    frogAppearance: FrogAppearance,
    equippedAccessories: EquippedAccessories,
    onRewardSound: (Int) -> Unit = {},
    onClaimAll: () -> Unit
) {
    if (items.isEmpty()) return
    val haptics = rememberFroggyHaptics()
    var currentIndex by remember(items) { mutableIntStateOf(0) }
    val safeIndex = currentIndex.coerceIn(0, items.lastIndex)
    val current = items[safeIndex]
    val isLast = safeIndex >= items.lastIndex

    LaunchedEffect(safeIndex) {
        haptics.rewardSlam()
        val rarityOrdinal = when (current) {
            is BatchedRewardItem.AchievementStamp -> current.reveal.stamp.rarity.ordinal
            is BatchedRewardItem.Pet -> current.reveal.critter.rarity.ordinal
            is BatchedRewardItem.Food -> current.reveal.food.rarity.ordinal
            is BatchedRewardItem.FrogReward -> when (val r = current.reveal) {
                is PendingFrogRewardReveal.Accessory -> r.accessory.rarity.ordinal
                is PendingFrogRewardReveal.Skin -> r.skin.rarity.ordinal
                is PendingFrogRewardReveal.Biome -> r.biome.rarity.ordinal
                is PendingFrogRewardReveal.FrogLookTrait -> r.trait.tier.ordinal
            }
            is BatchedRewardItem.SetBonus -> current.bonus.rarity.ordinal
        }
        onRewardSound(rarityOrdinal)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xB80E1E28))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                if (isLast) {
                    onClaimAll()
                } else {
                    currentIndex = safeIndex + 1
                }
            }
            .padding(20.dp)
            .testTag("multi_reward_carousel_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(3.dp, FrogGold),
            shadowElevation = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {}
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header pill showing bundle count
                Surface(
                    shape = RoundedCornerShape(50),
                    color = SunnyAmberSoft,
                    border = BorderStroke(1.2.dp, FrogGold)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = SunnyAmber,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Pond Jackpot! ${safeIndex + 1} of ${items.size}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = InkCharcoal
                        )
                    }
                }

                // Pager dots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items.indices.forEach { idx ->
                        val active = idx == safeIndex
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(if (active) 24.dp else 8.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        active -> SproutEmerald
                                        idx < safeIndex -> FrogGold
                                        else -> MaterialTheme.colorScheme.outlineVariant
                                    }
                                )
                        )
                    }
                }

                // Animated item showcase
                AnimatedContent(
                    targetState = current,
                    transitionSpec = {
                        (fadeIn() + scaleIn(initialScale = 0.90f)) togetherWith fadeOut()
                    },
                    label = "reward_carousel_item"
                ) { item ->
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        when (item) {
                            is BatchedRewardItem.AchievementStamp -> {
                                val r = item.reveal
                                FrogStampArtwork(
                                    stamp = r.stamp,
                                    collected = true,
                                    duplicateCount = r.newCount,
                                    size = 112.dp,
                                    animateEffects = true
                                )
                                Text(
                                    text = r.achievementTitle ?: r.stamp.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = if (r.achievementBonusStars > 0) {
                                        "${r.stamp.name} Stamp • +${r.achievementBonusStars} ★"
                                    } else {
                                        "${r.stamp.rarity.label} Stamp added to album!"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkMuted,
                                    textAlign = TextAlign.Center
                                )
                            }

                            is BatchedRewardItem.Pet -> {
                                val critter = item.reveal.critter
                                Box(
                                    modifier = Modifier
                                        .size(116.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.radialGradient(
                                                listOf(
                                                    SproutEmerald.copy(alpha = 0.25f),
                                                    SkyCerulean.copy(alpha = 0.10f)
                                                )
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    PondCritterPreviewIcon(critter = critter, size = 84.dp)
                                }
                                Text(
                                    text = "New Pet: ${critter.name}!",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Filled.Pets, contentDescription = null, tint = SproutEmerald, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = "${critter.rarity.label} • ${item.reveal.sourceLabel}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = InkMuted
                                    )
                                }
                            }

                            is BatchedRewardItem.Food -> {
                                val food = item.reveal.food
                                Box(
                                    modifier = Modifier
                                        .size(110.dp)
                                        .clip(CircleShape)
                                        .background(Color(food.rarity.badgeBgHex)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    PetTreatIcon(treat = food.toTreatInfo(), size = 72.dp)
                                }
                                Text(
                                    text = "New Treat: ${food.name}!",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Filled.Restaurant, contentDescription = null, tint = SunnyAmber, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = "+${food.fullnessGain} Fullness • ${food.rarity.label}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = InkMuted
                                    )
                                }
                            }

                            is BatchedRewardItem.FrogReward -> {
                                val r = item.reveal
                                when (r) {
                                    is PendingFrogRewardReveal.Accessory -> {
                                        AccessoryIconPreview(accessory = r.accessory, size = 96.dp)
                                        Text(
                                            text = r.accessory.name,
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = "${r.accessory.rarity.label} Gear • ${r.sourceLabel}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = InkMuted
                                        )
                                    }
                                    is PendingFrogRewardReveal.Skin -> {
                                        ModularFrogCanvas(
                                            appearance = frogAppearance.withRareSkin(r.skin.id),
                                            equipped = equippedAccessories,
                                            showLilyPad = true,
                                            animateIdle = true,
                                            modifier = Modifier.size(112.dp)
                                        )
                                        Text(
                                            text = "Rare Skin: ${r.skin.name}!",
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = "${r.skin.rarity.label} • ${r.sourceLabel}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = InkMuted
                                        )
                                    }
                                    is PendingFrogRewardReveal.Biome -> {
                                        PondCollectiblePreviewBadge(item = r.biome, size = 96.dp)
                                        Text(
                                            text = "New Pond: ${r.biome.name}!",
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = "${r.biome.rarity.label} Biome • ${r.sourceLabel}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = InkMuted
                                        )
                                    }
                                    is PendingFrogRewardReveal.FrogLookTrait -> {
                                        ModularFrogCanvas(
                                            appearance = r.trait.applyTo(frogAppearance),
                                            equipped = equippedAccessories,
                                            showLilyPad = true,
                                            animateIdle = true,
                                            modifier = Modifier.size(112.dp)
                                        )
                                        Text(
                                            text = "${r.trait.tabLabel}: ${r.trait.traitName}!",
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = "Unlocked at Level ${r.trait.requiredLevels}!",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = InkMuted
                                        )
                                    }
                                }
                            }

                            is BatchedRewardItem.SetBonus -> {
                                StampSetMedallionArtwork(rarity = item.bonus.rarity, size = 108.dp)
                                Text(
                                    text = "${item.bonus.rarity.label} Set Complete!",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    textAlign = TextAlign.Center
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = FrogGold, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = "+${item.bonus.bonusStars} ★ & Exclusive Gear!",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = SproutEmerald
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Primary Next / Claim All CTA + quick Skip All option
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!isLast) {
                        Surface(
                            onClick = onClaimAll,
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .height(50.dp)
                                .testTag("multi_reward_skip_all_button")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            ) {
                                Text(
                                    text = "Collect All",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    Button(
                        onClick = {
                            if (isLast) onClaimAll() else currentIndex = safeIndex + 1
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SproutEmerald),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("multi_reward_next_button")
                    ) {
                        Text(
                            text = if (isLast) "Awesome!" else "Next Reward",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = if (isLast) Icons.Filled.Check else Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
