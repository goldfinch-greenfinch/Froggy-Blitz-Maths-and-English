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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WaterDrop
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.gamification.ChestLootItem
import com.example.domain.gamification.ChestTier
import com.example.domain.gamification.LilyPadPrize
import com.example.domain.gamification.WorldEncounter
import com.example.ui.theme.BerryPlum
import com.example.ui.theme.FrogGold
import com.example.ui.theme.GentleCoral
import com.example.ui.theme.GentleCoralOnSoft
import com.example.ui.theme.GentleCoralSoft
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.InkMuted
import com.example.ui.theme.SkyCerulean
import com.example.ui.theme.SkyCeruleanOnSoft
import com.example.ui.theme.SkyCeruleanSoft
import com.example.ui.theme.SproutEmerald
import com.example.ui.theme.SproutEmeraldOnSoft
import com.example.ui.theme.SproutEmeraldSoft
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.SunnyAmberOnSoft
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun TreasureChestEncounterOverlay(
    encounter: WorldEncounter.TreasureChest,
    playerKeys: Int,
    onUnlockChest: () -> Unit,
    onContinue: () -> Unit
) {
    val tier = encounter.tier
    val hasEnoughKeys = playerKeys >= tier.keysRequired
    val haptics = rememberFroggyHaptics()
    val sounds = LocalMiniGameSounds.current
    val biome = LocalActivePondBiome.current
    var skipOpenAnim by remember(encounter.tier, encounter.isOpened) { mutableStateOf(false) }

    val shakeOffset = remember(encounter.tier) { Animatable(0f) }
    val wobbleDeg = remember(encounter.tier) { Animatable(0f) }
    val chestScaleX = remember(encounter.tier) { Animatable(1f) }
    val chestScaleY = remember(encounter.tier) { Animatable(1f) }
    val lidOpenProgress = remember(encounter.tier) { Animatable(if (encounter.isOpened) 1f else 0f) }
    val keyTurnProgress = remember(encounter.tier) { Animatable(0f) }

    val ambient = rememberInfiniteTransition(label = "chest_ambient")
    val shimmerPhaseState = ambient.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "shimmer_phase"
    )
    val readyBobState = ambient.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "ready_bob"
    )

    LaunchedEffect(encounter.isOpened, skipOpenAnim) {
        if (encounter.isOpened) {
            if (skipOpenAnim) {
                shakeOffset.snapTo(0f)
                wobbleDeg.snapTo(0f)
                chestScaleX.snapTo(1f)
                chestScaleY.snapTo(1f)
                keyTurnProgress.snapTo(0f)
                lidOpenProgress.snapTo(1f)
                return@LaunchedEffect
            }
            // Key-into-keyhole slide & turn animation (#23)!
            sounds.onChestUnlock()
            keyTurnProgress.snapTo(0f)
            keyTurnProgress.animateTo(1f, tween(340, easing = FastOutSlowInEasing))
            haptics.tap()

            // Anticipation squash + rumble wobble
            launch { chestScaleX.animateTo(1.08f, tween(90)) }
            launch { chestScaleY.animateTo(0.91f, tween(90)) }
            repeat(3) {
                launch { wobbleDeg.animateTo(5f, tween(45)) }
                shakeOffset.animateTo(10f, tween(45))
                launch { wobbleDeg.animateTo(-5f, tween(45)) }
                shakeOffset.animateTo(-10f, tween(45))
            }
            launch { wobbleDeg.animateTo(0f, tween(50)) }
            shakeOffset.animateTo(0f, tween(45))

            // Explosive pop open!
            haptics.rewardSlam()
            keyTurnProgress.snapTo(0f)
            launch {
                chestScaleX.animateTo(0.94f, tween(90))
                chestScaleX.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
            }
            launch {
                chestScaleY.animateTo(1.12f, tween(90))
                chestScaleY.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
            }
            lidOpenProgress.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
            )
        } else {
            lidOpenProgress.snapTo(0f)
            keyTurnProgress.snapTo(0f)
            shakeOffset.snapTo(0f)
            wobbleDeg.snapTo(0f)
            chestScaleX.snapTo(1f)
            chestScaleY.snapTo(1f)
        }
    }

    val primaryColor = Color(tier.primaryColorHex)
    val trimColor = Color(tier.trimColorHex)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(biome.bottomBgHex).copy(alpha = 0.80f))
            .clickable(enabled = encounter.isOpened && !skipOpenAnim && lidOpenProgress.value < 0.99f) {
                haptics.tap()
                skipOpenAnim = true
            }
            .safeDrawingPadding()
            .testTag("chest_encounter_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .padding(horizontal = 18.dp, vertical = 14.dp),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(3.dp, trimColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 14.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(tier.glowColorHex).copy(alpha = 0.22f),
                                MaterialTheme.colorScheme.surface
                            )
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val missingKeys = (tier.keysRequired - playerKeys).coerceAtLeast(0)
                val keyWordRequired = if (tier.keysRequired == 1) "Key" else "Keys"
                val keyWordMissing = if (missingKeys == 1) "Key" else "Keys"

                // Always high-contrast pill in both Light & Dark mode
                val badgeBg = when {
                    encounter.isOpened -> Color(tier.glowColorHex)
                    hasEnoughKeys -> Color(tier.glowColorHex)
                    else -> GentleCoralSoft
                }
                val badgeBorder = when {
                    encounter.isOpened || hasEnoughKeys -> trimColor
                    else -> GentleCoral
                }
                val badgeContentColor = when {
                    encounter.isOpened || hasEnoughKeys -> InkCharcoal
                    else -> GentleCoralOnSoft
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = badgeBg,
                    border = BorderStroke(1.5.dp, badgeBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (encounter.isOpened || hasEnoughKeys) Icons.Filled.LockOpen else Icons.Filled.Lock,
                            contentDescription = null,
                            tint = badgeContentColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = when {
                                encounter.isOpened -> "CHEST UNLOCKED!"
                                hasEnoughKeys -> "SUNKEN TREASURE • READY!"
                                else -> "LOCKED CHEST • KEYS NEEDED"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = badgeContentColor,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = tier.title,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = tier.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Custom Canvas Treasure Chest with key-turn animation, idle shimmer, wobble/squash unlock & rays
                Box(contentAlignment = Alignment.Center) {
                    TreasureChestArtwork(
                        tier = tier,
                        openProgressProvider = { lidOpenProgress.value },
                        shimmerPhaseProvider = { shimmerPhaseState.value },
                        showReadyGlow = hasEnoughKeys && !encounter.isOpened,
                        size = 136.dp,
                        modifier = Modifier.graphicsLayer {
                            translationX = shakeOffset.value
                            translationY = if (hasEnoughKeys && !encounter.isOpened) readyBobState.value else 0f
                            rotationZ = wobbleDeg.value
                            scaleX = chestScaleX.value
                            scaleY = chestScaleY.value
                        }
                    )
                    if (keyTurnProgress.value > 0.01f) {
                        val kp = keyTurnProgress.value
                        Icon(
                            imageVector = Icons.Filled.Key,
                            contentDescription = null,
                            tint = FrogGold,
                            modifier = Modifier
                                .size(38.dp)
                                .graphicsLayer {
                                    translationY = (1f - kp.coerceAtMost(0.55f) / 0.55f) * 38f
                                    rotationZ = ((kp - 0.5f).coerceAtLeast(0f) * 2f) * 90f
                                    val sc = 1f + 0.25f * sin(kp * PI).toFloat()
                                    scaleX = sc
                                    scaleY = sc
                                }
                        )
                    }
                    MiniGameFrogPilotBadge(
                        size = 34.dp,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 2.dp, bottom = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (!encounter.isOpened) {
                    // Prominent Key Requirement & Shortage Status Card
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (hasEnoughKeys) SkyCeruleanSoft else GentleCoralSoft,
                        border = BorderStroke(
                            2.dp,
                            if (hasEnoughKeys) SkyCerulean else GentleCoral
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("chest_key_status_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val filledSlots = playerKeys.coerceAtMost(tier.keysRequired)
                                repeat(tier.keysRequired) { slotIndex ->
                                    val isFilled = slotIndex < filledSlots
                                    Surface(
                                        shape = CircleShape,
                                        color = if (isFilled) SkyCerulean else Color.White.copy(alpha = 0.80f),
                                        border = BorderStroke(
                                            width = 2.dp,
                                            color = if (isFilled) SkyCeruleanOnSoft else GentleCoral
                                        ),
                                        modifier = Modifier.size(38.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = if (isFilled) Icons.Filled.Key else Icons.Filled.Lock,
                                                contentDescription = if (isFilled) "Key available" else "Key missing",
                                                tint = if (isFilled) Color.White else GentleCoral,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Text(
                                text = if (hasEnoughKeys) {
                                    "You have enough Pond Keys!"
                                } else {
                                    "Not Enough Pond Keys!"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (hasEnoughKeys) SkyCeruleanOnSoft else GentleCoralOnSoft,
                                textAlign = TextAlign.Center
                            )

                            Text(
                                text = if (hasEnoughKeys) {
                                    "Costs ${tier.keysRequired} $keyWordRequired  •  You have $playerKeys"
                                } else {
                                    "Needs ${tier.keysRequired} $keyWordRequired  •  You only have $playerKeys (need $missingKeys more)"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = InkCharcoal,
                                textAlign = TextAlign.Center
                            )

                            if (!hasEnoughKeys) {
                                Text(
                                    text = stringResource(R.string.chest_locked_summary),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = GentleCoralOnSoft.copy(alpha = 0.90f),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (hasEnoughKeys) {
                        Button(
                            onClick = onUnlockChest,
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .miniGameActionSemantics("Unlock treasure chest")
                                .testTag("unlock_chest_button")
                        ) {
                            Icon(Icons.Filled.LockOpen, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Unlock (${tier.keysRequired} $keyWordRequired)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = {
                                sounds.onUiTap()
                                onContinue()
                            },
                            shape = RoundedCornerShape(18.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("chest_leave_button")
                        ) {
                            Text(
                                text = "Save Keys & Keep Hopping",
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        // Single consolidated shortage action button (#23)
                        Button(
                            onClick = {
                                sounds.onChestLocked()
                                haptics.tap()
                                onContinue()
                            },
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SproutEmerald),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .miniGameActionSemantics("Leave locked chest and keep hopping")
                                .testTag("chest_leave_button")
                        ) {
                            Icon(Icons.Filled.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Need $missingKeys More $keyWordMissing • Keep Hopping",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    // Staggered spring reveal for each loot card!
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        encounter.loot.forEachIndexed { idx, item ->
                            StaggeredChestLootItem(index = idx, fastReveal = skipOpenAnim) {
                                ChestLootCard(item = item)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    val hasStamp = encounter.loot.any { it is ChestLootItem.Stamp }
                    Button(
                        onClick = onContinue,
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (hasStamp) BerryPlum else SproutEmerald
                        ),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .testTag("chest_collect_continue_button")
                    ) {
                        if (hasStamp) {
                            Icon(Icons.Filled.Book, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(
                            text = if (hasStamp) "Press Stamp Into Book!" else "Collect All & Continue",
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

@Composable
private fun StaggeredChestLootItem(
    index: Int,
    fastReveal: Boolean = false,
    content: @Composable () -> Unit
) {
    val reveal = remember(index) { Animatable(if (fastReveal) 1f else 0f) }
    LaunchedEffect(index, fastReveal) {
        if (fastReveal) {
            reveal.snapTo(1f)
            return@LaunchedEffect
        }
        delay(220L + index * 110L)
        reveal.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMediumLow)
        )
    }
    Box(
        modifier = Modifier.graphicsLayer {
            alpha = reveal.value.coerceIn(0f, 1f)
            translationY = (1f - reveal.value) * 28f
            val sc = 0.88f + 0.12f * reveal.value
            scaleX = sc
            scaleY = sc
        }
    ) {
        content()
    }
}

@Composable
private fun ChestLootCard(item: ChestLootItem) {
    when (item) {
        is ChestLootItem.GoldStars -> {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFFFFF5D6),
                border = BorderStroke(1.5.dp, FrogGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GoldStarTreasureEmblem(size = 46.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "+${item.amount} Gold Stars",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = SunnyAmberOnSoft
                        )
                        Text(
                            text = "Spend in the Mystery Pond Shop!",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted
                        )
                    }
                }
            }
        }
        is ChestLootItem.Accessory -> {
            val isMythicTier = item.accessory.rarity.tier >= 6
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(item.accessory.rarity.badgeColorHex).copy(alpha = 0.95f),
                border = BorderStroke(
                    width = if (isMythicTier) 2.2.dp else 1.5.dp,
                    color = Color(item.accessory.rarity.borderHex)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AccessoryIconPreview(
                        accessory = item.accessory,
                        size = 48.dp,
                        animate = item.accessory.rarity.tier >= 4
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.accessory.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isMythicTier) Color(item.accessory.rarity.textColorHex) else InkCharcoal,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Tier ${item.accessory.rarity.tier} ${item.accessory.rarity.label} Gear • Unlocked in Equip!",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isMythicTier) Color(item.accessory.rarity.glowHex) else InkMuted
                        )
                    }
                }
            }
        }
        is ChestLootItem.Collectible -> {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(item.item.rarity.badgeBgHex),
                border = BorderStroke(1.8.dp, Color(item.item.rarity.borderHex)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PondCollectiblePreviewBadge(item = item.item, size = 48.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.item.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(item.item.rarity.badgeTextHex),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${item.item.rarity.label} ${item.item.type.label} • Unlocked in Pets & Pond!",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted
                        )
                    }
                }
            }
        }
        is ChestLootItem.PetFood -> {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(item.food.rarity.badgeBgHex),
                border = BorderStroke(1.8.dp, Color(item.food.rarity.borderHex)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PetTreatIcon(treat = item.food.toTreatInfo(), size = 48.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.food.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(item.food.rarity.badgeTextHex),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${item.food.rarity.label} Pet Food • ${item.food.dietGroupLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted
                        )
                    }
                }
            }
        }
        is ChestLootItem.Stamp -> {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(item.stamp.rarity.badgeBgHex),
                border = BorderStroke(2.dp, Color(item.stamp.rarity.borderHex)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FrogStampArtwork(
                        stamp = item.stamp,
                        collected = true,
                        size = 46.dp,
                        animateEffects = false
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${item.stamp.name} Stamp!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = InkCharcoal
                        )
                        Text(
                            text = if (item.isDuplicate) {
                                "${item.stamp.rarity.label} Foil Upgrade +${item.duplicateBonusStars} ★"
                            } else {
                                "NEW ${item.stamp.rarity.label} Frog Stamp!"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(item.stamp.rarity.badgeTextHex),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TreasureChestArtwork(
    tier: ChestTier,
    openProgress: Float = 0f,
    modifier: Modifier = Modifier,
    shimmerPhase: Float = 0f,
    showReadyGlow: Boolean = false,
    size: Dp = 110.dp,
    openProgressProvider: (() -> Float)? = null,
    shimmerPhaseProvider: (() -> Float)? = null
) {
    val body = Color(tier.primaryColorHex)
    val trim = Color(tier.trimColorHex)
    val glow = Color(tier.glowColorHex)
    val facetPath = remember { Path() }
    val crownPath = remember { Path() }
    val slotPath = remember { Path() }

    Canvas(modifier = modifier.size(size)) {
        val resolvedOpenProgress = openProgressProvider?.invoke() ?: openProgress
        val resolvedShimmerPhase = shimmerPhaseProvider?.invoke() ?: shimmerPhase
        val openProgress = resolvedOpenProgress
        val shimmerPhase = resolvedShimmerPhase
        val w = this.size.width
        val h = this.size.height
        val cx = w * 0.5f

        // Subtle rising sunken-pond bubbles behind chest
        for (b in 0 until 4) {
            val frac = ((shimmerPhase / (2f * PI).toFloat()) + b * 0.27f) % 1f
            val bx = cx + sin(b * 2.1f + shimmerPhase * 0.8f) * w * 0.34f
            val by = h * (0.86f - frac * 0.72f)
            val bAlpha = (1f - frac) * 0.36f
            drawCircle(
                color = Color(0xFF9BF6FF).copy(alpha = bAlpha),
                radius = (2.2f + (b % 2) * 1.1f).dp.toPx(),
                center = Offset(bx, by),
                style = Stroke(1.1.dp.toPx())
            )
        }

        // Idle key-ready magical glow aura + orbiting 4-point star glints
        if (showReadyGlow && openProgress <= 0.05f) {
            val pulse = 0.55f + 0.35f * sin(shimmerPhase)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glow.copy(alpha = 0.52f * pulse), Color.Transparent),
                    center = Offset(cx, h * 0.50f),
                    radius = w * 0.48f
                ),
                radius = w * 0.48f,
                center = Offset(cx, h * 0.50f)
            )
            for (s in 0 until 3) {
                val ang = shimmerPhase + s * (2f * PI / 3f).toFloat()
                val sx = cx + cos(ang) * w * 0.40f
                val sy = h * 0.48f + sin(ang) * h * 0.30f
                val starAlpha = (0.45f + 0.55f * ((sin(shimmerPhase * 2f + s * 1.6f) + 1f) * 0.5f))
                drawFourPointSparkle(
                    center = Offset(sx, sy),
                    r = (4.2f + 2.0f * starAlpha).dp.toPx(),
                    color = Color(0xFFFFF8CC).copy(alpha = starAlpha)
                )
            }
        }

        // Golden glow burst + sweeping rays + rising 4-point sparkles behind open chest
        if (openProgress > 0.05f) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glow.copy(alpha = 0.88f * openProgress), Color.Transparent),
                    center = Offset(cx, h * 0.44f),
                    radius = w * 0.54f * openProgress
                ),
                radius = w * 0.54f * openProgress,
                center = Offset(cx, h * 0.44f)
            )
            val rayDrift = sin(shimmerPhase) * 6.0
            for (i in 0 until 9) {
                val a = (-168.0 + i * 19.5 + rayDrift) * PI / 180.0
                drawLine(
                    color = FrogGold.copy(alpha = 0.70f * openProgress),
                    start = Offset(cx, h * 0.46f),
                    end = Offset(
                        cx + (cos(a) * w * 0.50f * openProgress).toFloat(),
                        h * 0.46f + (sin(a) * h * 0.45f * openProgress).toFloat()
                    ),
                    strokeWidth = 3.5.dp.toPx()
                )
            }
            // Rising twinkling 4-point gold sparkles
            for (s in 0 until 6) {
                val frac = ((shimmerPhase / (2f * PI).toFloat()) + s / 6f) % 1f
                val sx = cx + sin(s * 1.9f + shimmerPhase) * w * 0.28f
                val sy = h * (0.48f - frac * 0.40f)
                val alpha = (1f - frac) * openProgress
                drawFourPointSparkle(
                    center = Offset(sx, sy),
                    r = (5.2f * (1f - frac * 0.35f)).dp.toPx(),
                    color = Color(0xFFFFF4B8).copy(alpha = alpha)
                )
            }
        }

        // Shadow under chest
        drawOval(
            color = Color.Black.copy(alpha = 0.22f),
            topLeft = Offset(w * 0.12f, h * 0.80f),
            size = Size(w * 0.76f, h * 0.15f)
        )

        // Tier-specific richer 3D shading colors
        val bodyLight = when (tier) {
            ChestTier.WOODEN -> Color(0xFFB5723D)
            ChestTier.EMERALD -> Color(0xFF34D399)
            ChestTier.ROYAL -> Color(0xFF9F7AEA)
        }
        val bodyDeep = when (tier) {
            ChestTier.WOODEN -> Color(0xFF5C3216)
            ChestTier.EMERALD -> Color(0xFF065F46)
            ChestTier.ROYAL -> Color(0xFF3B1378)
        }
        val metalHighlight = Color(0xFFFFF7CC)
        val metalShadow = Color(0xFF9A5B00)

        // Chest Base Box with 3D vertical bevel gradient
        val boxLeft = w * 0.14f
        val boxTop = h * 0.48f
        val boxW = w * 0.72f
        val boxH = h * 0.36f
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(body, bodyDeep),
                startY = boxTop,
                endY = boxTop + boxH
            ),
            topLeft = Offset(boxLeft, boxTop),
            size = Size(boxW, boxH),
            cornerRadius = CornerRadius(10.dp.toPx())
        )

        // Tier-specific surface texture on base box
        when (tier) {
            ChestTier.WOODEN -> {
                // Horizontal plank grooves
                drawLine(bodyDeep.copy(alpha = 0.75f), Offset(boxLeft + 4f, boxTop + boxH * 0.34f), Offset(boxLeft + boxW - 4f, boxTop + boxH * 0.34f), 2.dp.toPx())
                drawLine(bodyDeep.copy(alpha = 0.75f), Offset(boxLeft + 4f, boxTop + boxH * 0.67f), Offset(boxLeft + boxW - 4f, boxTop + boxH * 0.67f), 2.dp.toPx())
            }
            ChestTier.EMERALD -> {
                // Crystal facet sheen diamonds on emerald panels (hoisted Path #34)
                facetPath.reset()
                facetPath.moveTo(cx, boxTop + boxH * 0.18f)
                facetPath.lineTo(cx + boxW * 0.14f, boxTop + boxH * 0.50f)
                facetPath.lineTo(cx, boxTop + boxH * 0.82f)
                facetPath.lineTo(cx - boxW * 0.14f, boxTop + boxH * 0.50f)
                facetPath.close()
                drawPath(facetPath, Color(0xFF6EE7B7).copy(alpha = 0.32f))
                drawPath(facetPath, Color(0xFFA7F3D0).copy(alpha = 0.65f), style = Stroke(1.2.dp.toPx()))
            }
            ChestTier.ROYAL -> {
                // Quilted royal diamond tufting lines
                for (dx in listOf(-0.24f, 0f, 0.24f)) {
                    drawLine(Color(0xFFE9D5FF).copy(alpha = 0.28f), Offset(cx + boxW * dx, boxTop + 3f), Offset(cx + boxW * (dx + 0.14f), boxTop + boxH - 3f), 1.3.dp.toPx())
                    drawLine(Color(0xFFE9D5FF).copy(alpha = 0.28f), Offset(cx + boxW * dx, boxTop + 3f), Offset(cx + boxW * (dx - 0.14f), boxTop + boxH - 3f), 1.3.dp.toPx())
                }
            }
        }

        // Metallic vertical bands with specular highlight & rivets
        val strapBrush = Brush.horizontalGradient(listOf(metalShadow, trim, metalHighlight, trim))
        listOf(0.14f, 0.76f).forEach { frac ->
            val sx = boxLeft + boxW * frac
            drawRect(strapBrush, Offset(sx, boxTop), Size(boxW * 0.10f, boxH))
            // Rivet studs
            val rivetColor = if (tier == ChestTier.ROYAL) Color(0xFFF43F5E) else metalHighlight
            drawCircle(rivetColor, 2.2.dp.toPx(), Offset(sx + boxW * 0.05f, boxTop + boxH * 0.24f))
            drawCircle(rivetColor, 2.2.dp.toPx(), Offset(sx + boxW * 0.05f, boxTop + boxH * 0.76f))
        }
        drawRoundRect(
            color = trim,
            topLeft = Offset(boxLeft, boxTop),
            size = Size(boxW, boxH),
            cornerRadius = CornerRadius(10.dp.toPx()),
            style = Stroke(2.6.dp.toPx())
        )

        // Gleaming overflowing treasure mound (gold coins, rubies, sapphires & pearls) when open!
        if (openProgress > 0.12f) {
            val p = openProgress
            // Deep velvet interior lip
            drawRoundRect(
                color = Color(0xFF2B1308),
                topLeft = Offset(boxLeft + boxW * 0.05f, boxTop - h * 0.04f * p),
                size = Size(boxW * 0.90f, h * 0.12f * p),
                cornerRadius = CornerRadius(6.dp.toPx())
            )
            // Mound of gleaming gold coins
            drawOval(
                brush = Brush.verticalGradient(listOf(Color(0xFFFFF6B3), FrogGold, Color(0xFFB45309))),
                topLeft = Offset(boxLeft + boxW * 0.09f, boxTop - h * 0.10f * p),
                size = Size(boxW * 0.82f, h * 0.18f * p)
            )
            // Sparkling individual coins & jewels poking above rim
            drawCircle(Color(0xFFFFF5B8), w * 0.045f * p, Offset(cx - w * 0.18f, boxTop - h * 0.03f * p))
            drawCircle(Color(0xFFFFC107), w * 0.048f * p, Offset(cx + w * 0.02f, boxTop - h * 0.055f * p))
            drawCircle(Color(0xFFEF4444), w * 0.040f * p, Offset(cx - w * 0.07f, boxTop - h * 0.015f * p)) // Ruby
            drawCircle(Color(0xFF38BDF8), w * 0.038f * p, Offset(cx + w * 0.16f, boxTop - h * 0.02f * p)) // Sapphire
            drawCircle(Color(0xFFA7F3D0), w * 0.034f * p, Offset(cx + w * 0.09f, boxTop - h * 0.06f * p)) // Emerald
            drawCircle(Color.White.copy(alpha = 0.9f), w * 0.018f * p, Offset(cx - w * 0.08f, boxTop - h * 0.025f * p))
            drawCircle(Color.White.copy(alpha = 0.9f), w * 0.016f * p, Offset(cx + w * 0.15f, boxTop - h * 0.03f * p))
        }

        // Domed Lid rises & tilts back when opened
        val lidLift = openProgress * h * 0.22f
        val lidTop = h * 0.23f - lidLift
        val lidH = h * (0.27f - openProgress * 0.06f)
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(bodyLight, body, bodyDeep),
                startY = lidTop,
                endY = lidTop + lidH
            ),
            topLeft = Offset(boxLeft - w * 0.025f, lidTop),
            size = Size(boxW + w * 0.05f, lidH),
            cornerRadius = CornerRadius(18.dp.toPx())
        )
        // Specular curved highlight along lid dome
        drawRoundRect(
            color = Color.White.copy(alpha = 0.24f),
            topLeft = Offset(boxLeft + w * 0.04f, lidTop + lidH * 0.14f),
            size = Size(boxW - w * 0.08f, lidH * 0.20f),
            cornerRadius = CornerRadius(8.dp.toPx())
        )
        // Lid metallic straps + crown emblem on Royal chest
        listOf(0.14f, 0.76f).forEach { frac ->
            val sx = boxLeft + boxW * frac
            drawRect(strapBrush, Offset(sx, lidTop), Size(boxW * 0.10f, lidH))
        }
        if (tier == ChestTier.ROYAL) {
            // Tiny golden filigree crown crest centered on royal lid (hoisted Path #34)
            val cTop = lidTop + lidH * 0.22f
            val cBot = lidTop + lidH * 0.68f
            crownPath.reset()
            crownPath.moveTo(cx - w * 0.10f, cBot)
            crownPath.lineTo(cx - w * 0.12f, cTop + 6f)
            crownPath.lineTo(cx - w * 0.04f, cBot - 8f)
            crownPath.lineTo(cx, cTop)
            crownPath.lineTo(cx + w * 0.04f, cBot - 8f)
            crownPath.lineTo(cx + w * 0.12f, cTop + 6f)
            crownPath.lineTo(cx + w * 0.10f, cBot)
            crownPath.close()
            drawPath(crownPath, FrogGold)
            drawCircle(Color(0xFF38BDF8), 2.2.dp.toPx(), Offset(cx, (cTop + cBot) * 0.54f))
        }
        drawRoundRect(
            color = trim,
            topLeft = Offset(boxLeft - w * 0.025f, lidTop),
            size = Size(boxW + w * 0.05f, lidH),
            cornerRadius = CornerRadius(18.dp.toPx()),
            style = Stroke(2.6.dp.toPx())
        )

        // Ornate Frog-Crest Golden Lock Plate
        val lockW = w * 0.21f
        val lockH = h * 0.19f
        val lockTop = boxTop - lockH * 0.34f
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(metalHighlight, trim, metalShadow)),
            topLeft = Offset(cx - lockW * 0.5f, lockTop),
            size = Size(lockW, lockH),
            cornerRadius = CornerRadius(7.dp.toPx())
        )
        drawRoundRect(
            color = metalShadow,
            topLeft = Offset(cx - lockW * 0.5f, lockTop),
            size = Size(lockW, lockH),
            cornerRadius = CornerRadius(7.dp.toPx()),
            style = Stroke(1.6.dp.toPx())
        )
        // Keyhole silhouette (circle + tapered slot)
        val keyCy = lockTop + lockH * 0.42f
        drawCircle(Color(0xFF2B1B0E), w * 0.028f, Offset(cx, keyCy))
        slotPath.reset()
        slotPath.moveTo(cx - w * 0.014f, keyCy)
        slotPath.lineTo(cx + w * 0.014f, keyCy)
        slotPath.lineTo(cx + w * 0.022f, lockTop + lockH * 0.78f)
        slotPath.lineTo(cx - w * 0.022f, lockTop + lockH * 0.78f)
        slotPath.close()
        drawPath(slotPath, Color(0xFF2B1B0E))
        // Subtle metallic star glint on corner of lock plate
        val glintPulse = ((sin(shimmerPhase * 1.5f) + 1f) * 0.5f)
        if (glintPulse > 0.55f) {
            val gAlpha = ((glintPulse - 0.55f) / 0.45f).coerceIn(0f, 1f)
            drawFourPointSparkle(
                center = Offset(cx + lockW * 0.36f, lockTop + lockH * 0.16f),
                r = (3.8f + 2.4f * gAlpha).dp.toPx(),
                color = Color.White.copy(alpha = 0.90f * gAlpha)
            )
        }
    }
}

@Composable
fun LuckyLilyPadEncounterOverlay(
    encounter: WorldEncounter.LuckyLilyPads,
    onPickPad: (Int) -> Unit,
    onContinue: () -> Unit
) {
    val haptics = rememberFroggyHaptics()
    val sounds = LocalMiniGameSounds.current
    val biome = LocalActivePondBiome.current
    val reducedMotion = LocalReducedMotion.current

    var shuffling by remember(encounter.pads) { mutableStateOf(!reducedMotion && encounter.pickedIndex == null) }
    var skipReveal by remember(encounter.pickedIndex) { mutableStateOf(false) }
    val shuffleProgress = remember(encounter.pads) { Animatable(0f) }

    LaunchedEffect(encounter.pads, encounter.pickedIndex) {
        if (encounter.pickedIndex == null && !reducedMotion) {
            shuffling = true
            shuffleProgress.snapTo(0f)
            shuffleProgress.animateTo(1f, tween(680, easing = FastOutSlowInEasing))
            shuffling = false
        } else {
            shuffling = false
            shuffleProgress.snapTo(1f)
        }
    }

    val bobTransition = rememberInfiniteTransition(label = "lily_pad_bob")
    val bobPhaseState = bobTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(if (reducedMotion) 5500 else 2400, easing = LinearEasing), RepeatMode.Restart),
        label = "bob"
    )

    val picked = encounter.pickedIndex
    val pickedPrize = picked?.let { encounter.pads.getOrNull(it) }

    LaunchedEffect(picked) {
        if (picked != null) {
            sounds.onLilyFlip()
            if (pickedPrize != null && pickedPrize !is LilyPadPrize.Splash) {
                delay(240L)
                sounds.onLilyWin()
                haptics.rewardSlam()
            } else {
                haptics.tap()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(biome.bottomBgHex).copy(alpha = 0.80f))
            .clickable(enabled = picked != null && !skipReveal) { skipReveal = true }
            .safeDrawingPadding()
            .testTag("lily_pad_encounter_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .padding(horizontal = 18.dp, vertical = 14.dp),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(3.dp, SproutEmerald),
            elevation = CardDefaults.cardElevation(defaultElevation = 14.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = SproutEmeraldSoft,
                    border = BorderStroke(1.3.dp, SproutEmerald)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Spa,
                            contentDescription = null,
                            tint = SproutEmeraldOnSoft,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "MYSTERY LILY PADS!",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = SproutEmeraldOnSoft
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MiniGameFrogPilotBadge(size = 34.dp)
                    Text(
                        text = if (picked == null) "Pick a Lucky Lily Pad!" else "Lily Pad Flipped!",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                }
                Text(
                    text = when {
                        picked != null -> "Let's see what was hiding underneath all 3 pads!"
                        shuffling -> stringResource(R.string.lucky_lily_shuffling)
                        else -> stringResource(R.string.lucky_lily_pick_prompt)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Biome-harmonized pond water tray behind the 3 floating lily-pad cards (#31)
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = Color(biome.bottomBgHex),
                    border = BorderStroke(2.dp, Color(biome.accentHex).copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Canvas(modifier = Modifier.matchParentSize()) {
                            val phase = bobPhaseState.value
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(Color(biome.midBgHex), Color(biome.bottomBgHex))
                                )
                            )
                            // Drifting sunlit water shimmer lines
                            for (line in 0 until 5) {
                                val lx = ((phase * 16f + line * 74f) % (size.width + 48f)) - 24f
                                val ly = size.height * (0.14f + line * 0.18f)
                                drawLine(
                                    color = Color(biome.accentHex).copy(alpha = 0.24f),
                                    start = Offset(lx, ly),
                                    end = Offset(lx + 28.dp.toPx(), ly),
                                    strokeWidth = 1.8.dp.toPx()
                                )
                            }
                            // Soft water ripple rings behind the 3 pad columns
                            for (col in 0 until 3) {
                                val rx = size.width * (0.18f + col * 0.32f)
                                val ry = size.height * 0.56f
                                val expand = (sin(phase + col * 1.4f) * 0.5f + 0.5f)
                                drawOval(
                                    color = Color(biome.accentHex).copy(alpha = 0.18f * (1f - expand * 0.4f)),
                                    topLeft = Offset(rx - (24f + expand * 8f).dp.toPx(), ry - (16f + expand * 5f).dp.toPx()),
                                    size = Size((48f + expand * 16f).dp.toPx(), (32f + expand * 10f).dp.toPx()),
                                    style = Stroke(1.3.dp.toPx())
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            encounter.pads.forEachIndexed { idx, prize ->
                                val isChosen = picked == idx
                                val isRevealed = picked != null

                                LilyPadPickCard(
                                    index = idx,
                                    prize = prize,
                                    isRevealed = isRevealed,
                                    isChosen = isChosen,
                                    skipReveal = skipReveal,
                                    shuffling = shuffling,
                                    shuffleProgressProvider = { shuffleProgress.value },
                                    bobPhaseState = bobPhaseState,
                                    onClick = {
                                        if (!isRevealed && !shuffling) {
                                            haptics.tap()
                                            onPickPad(idx)
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = pickedPrize != null,
                    enter = fadeIn(tween(240)) + scaleIn(spring(dampingRatio = 0.7f))
                ) {
                    if (pickedPrize != null) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Spacer(modifier = Modifier.height(16.dp))
                            val headline = when (pickedPrize) {
                                LilyPadPrize.Splash -> "Splish! Just pond water this time!"
                                is LilyPadPrize.GoldStars -> "Yay! You found +${pickedPrize.amount} Gold Stars!"
                                is LilyPadPrize.Key -> "Awesome! You found a gleaming Pond Key!"
                                is LilyPadPrize.PetFood -> "Yum! You uncovered ${pickedPrize.food.name} for your pets!"
                                is LilyPadPrize.Stamp -> "JACKPOT! You uncovered ${pickedPrize.stamp.name}!"
                            }
                            Text(
                                text = headline,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            val isStamp = pickedPrize is LilyPadPrize.Stamp
                            val isPetFood = pickedPrize is LilyPadPrize.PetFood
                            Button(
                                onClick = onContinue,
                                shape = RoundedCornerShape(20.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = when {
                                        isStamp -> BerryPlum
                                        isPetFood -> SunnyAmber
                                        else -> SproutEmerald
                                    }
                                ),
                                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 54.dp)
                                    .testTag("lily_pad_continue_button")
                            ) {
                                Text(
                                    text = when {
                                        isStamp -> "Press Into Stamp Book!"
                                        isPetFood -> "Claim New Pet Food!"
                                        else -> "Keep Hopping"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isPetFood) SunnyAmberOnSoft else Color.White,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LilyPadPickCard(
    index: Int,
    prize: LilyPadPrize,
    isRevealed: Boolean,
    isChosen: Boolean,
    skipReveal: Boolean = false,
    shuffling: Boolean = false,
    shuffleProgressProvider: () -> Float = { 1f },
    bobPhaseState: androidx.compose.runtime.State<Float>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Real 3D rotationY flip (0° -> 180°), chosen pad flips first & unpicked pads follow 260ms later!
    val flipDegrees = remember(index, isRevealed) { Animatable(0f) }
    val popScale = remember(index, isRevealed) { Animatable(1f) }
    val burstProgress = remember(index, isRevealed) { Animatable(0f) }
    val leafPath = remember { Path() }

    LaunchedEffect(isRevealed, isChosen, skipReveal) {
        if (isRevealed) {
            if (skipReveal) {
                flipDegrees.snapTo(180f)
                popScale.snapTo(if (isChosen) 1.04f else 0.94f)
                burstProgress.snapTo(1f)
                return@LaunchedEffect
            }
            if (!isChosen) {
                delay(260L)
            }
            flipDegrees.animateTo(
                targetValue = 180f,
                animationSpec = tween(420, easing = FastOutSlowInEasing)
            )
            if (isChosen) {
                launch {
                    popScale.snapTo(1.12f)
                    popScale.animateTo(1.04f, spring(dampingRatio = 0.55f))
                }
                if (prize !is LilyPadPrize.Splash) {
                    launch { burstProgress.animateTo(1f, tween(650, easing = FastOutSlowInEasing)) }
                }
            }
        } else {
            flipDegrees.snapTo(0f)
            popScale.snapTo(1f)
            burstProgress.snapTo(0f)
        }
    }

    val showingBack by remember(flipDegrees) {
        androidx.compose.runtime.derivedStateOf { flipDegrees.value >= 90f }
    }
    val petalOuter = when (index % 3) {
        0 -> Color(0xFFF472B6)
        1 -> Color(0xFF38BDF8)
        else -> Color(0xFFF59E0B)
    }
    val petalInner = when (index % 3) {
        0 -> Color(0xFFFFB6D9)
        1 -> Color(0xFFBAE6FD)
        else -> Color(0xFFFDE68A)
    }
    val padLabel = stringResource(R.string.lucky_lily_tap_pad, index + 1)

    Box(
        modifier = modifier.height(140.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    cameraDistance = 12f * density
                    val sp = shuffleProgressProvider()
                    val shuffleX = if (shuffling) {
                        sin(sp * PI.toFloat() * 3f + index * 2.1f) * (1f - sp) * 26f
                    } else 0f
                    translationX = shuffleX
                    translationY = if (!isRevealed) sin(bobPhaseState.value + index * 1.4f) * 6f else 0f
                    rotationY = flipDegrees.value
                    val baseScale = when {
                        isChosen && showingBack -> popScale.value
                        isRevealed && !isChosen && showingBack -> 0.94f
                        else -> 1f
                    }
                    scaleX = baseScale
                    scaleY = baseScale
                    alpha = if (isRevealed && !isChosen && showingBack) 0.72f else 1f
                }
                .clickable(enabled = !isRevealed && !shuffling, onClick = onClick)
                .miniGameActionSemantics(padLabel)
                .testTag("lily_pad_choice_$index"),
            shape = RoundedCornerShape(22.dp),
            color = when {
                !showingBack -> Color(0xFFD6F7E2)
                prize is LilyPadPrize.GoldStars -> Color(0xFFFFF4D1)
                prize is LilyPadPrize.Key -> Color(0xFFDDF4FC)
                prize is LilyPadPrize.PetFood -> Color(prize.food.rarity.badgeBgHex)
                prize is LilyPadPrize.Stamp -> Color(prize.stamp.rarity.badgeBgHex)
                else -> MaterialTheme.colorScheme.surfaceVariant
            },
            border = BorderStroke(
                width = if (isChosen && showingBack) 3.dp else 1.6.dp,
                color = when {
                    isChosen && showingBack -> FrogGold
                    !showingBack -> SproutEmerald
                    else -> MaterialTheme.colorScheme.outlineVariant
                }
            )
        ) {
            if (!showingBack) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Canvas(modifier = Modifier.size(66.dp)) {
                        val cx = size.width * 0.5f
                        val cy = size.height * 0.5f
                        val r = size.minDimension * 0.40f
                        val phase = bobPhaseState.value
                        val ripple = (sin(phase + index * 1.2f) * 0.5f + 0.5f)
                        drawCircle(
                            color = SproutEmerald.copy(alpha = 0.24f * (1f - ripple * 0.5f)),
                            radius = r + 3.dp.toPx() + ripple * 4.dp.toPx(),
                            center = Offset(cx, cy),
                            style = Stroke(1.5.dp.toPx())
                        )
                        drawCircle(
                            color = Color(0xFF0A4D2F).copy(alpha = 0.22f),
                            radius = r * 0.96f,
                            center = Offset(cx + 1.5.dp.toPx(), cy + 2.5.dp.toPx())
                        )
                        leafPath.reset()
                        leafPath.moveTo(cx, cy)
                        leafPath.arcTo(
                            rect = androidx.compose.ui.geometry.Rect(
                                center = Offset(cx, cy),
                                radius = r
                            ),
                            startAngleDegrees = 24f,
                            sweepAngleDegrees = 312f,
                            forceMoveTo = false
                        )
                        leafPath.close()
                        drawPath(
                            path = leafPath,
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFF4ADE80), Color(0xFF169859), Color(0xFF0D6E40)),
                                center = Offset(cx - r * 0.22f, cy - r * 0.24f),
                                radius = r * 1.25f
                            )
                        )
                        drawPath(leafPath, Color(0xFF0E7041), style = Stroke(1.8.dp.toPx()))
                        listOf(75.0, 125.0, 180.0, 235.0, 290.0).forEach { deg ->
                            val rad = deg * PI / 180.0
                            drawLine(
                                color = Color(0xFF86EFAC).copy(alpha = 0.52f),
                                start = Offset(cx, cy),
                                end = Offset(cx + (cos(rad) * r * 0.80f).toFloat(), cy + (sin(rad) * r * 0.80f).toFloat()),
                                strokeWidth = 1.3.dp.toPx()
                            )
                        }
                        drawCircle(
                            color = Color(0xFFE0FAFF).copy(alpha = 0.78f),
                            radius = 2.6.dp.toPx(),
                            center = Offset(cx + r * 0.16f, cy + r * 0.34f)
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 1.0.dp.toPx(),
                            center = Offset(cx + r * 0.12f, cy + r * 0.30f)
                        )
                        // Distinct flower petal colors per pad (#22)
                        val bx = cx - r * 0.26f
                        val by = cy - r * 0.22f
                        drawCircle(petalOuter, radius = 4.6.dp.toPx(), center = Offset(bx - 2.4.dp.toPx(), by + 1.2.dp.toPx()))
                        drawCircle(petalOuter, radius = 4.6.dp.toPx(), center = Offset(bx + 2.4.dp.toPx(), by + 1.2.dp.toPx()))
                        drawCircle(petalInner, radius = 4.8.dp.toPx(), center = Offset(bx, by - 1.5.dp.toPx()))
                        drawCircle(Color(0xFFFFE57F), radius = 2.2.dp.toPx(), center = Offset(bx, by))
                        val glint = (sin(phase * 1.4f + index * 2.1f) * 0.5f + 0.5f)
                        drawFourPointSparkle(
                            center = Offset(cx + r * 0.42f, cy - r * 0.42f),
                            r = (2.6f + 2.2f * glint).dp.toPx(),
                            color = Color(0xFFFFF8CC).copy(alpha = 0.45f + 0.50f * glint)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = padLabel,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = SproutEmeraldOnSoft
                    )
                }
            } else {
                // Counter-rotate 180° on Y so the revealed prize face renders un-mirrored!
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { rotationY = 180f }
                        .padding(horizontal = 6.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    when (prize) {
                        LilyPadPrize.Splash -> {
                            WaterSplashEmblem(size = 44.dp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Splash",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = InkCharcoal,
                                textAlign = TextAlign.Center
                            )
                        }
                        is LilyPadPrize.GoldStars -> {
                            GoldStarTreasureEmblem(size = 46.dp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "+${prize.amount} ★",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = SunnyAmberOnSoft,
                                textAlign = TextAlign.Center
                            )
                        }
                        is LilyPadPrize.Key -> {
                            OrnatePondKeyEmblem(size = 46.dp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "+1 Key",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = SkyCeruleanOnSoft,
                                textAlign = TextAlign.Center
                            )
                        }
                        is LilyPadPrize.PetFood -> {
                            PetTreatIcon(treat = prize.food.toTreatInfo(), size = 48.dp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = prize.food.shortLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(prize.food.rarity.badgeTextHex),
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        is LilyPadPrize.Stamp -> {
                            FrogStampArtwork(stamp = prize.stamp, collected = true, size = 56.dp, animateEffects = false)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = prize.stamp.rarity.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(prize.stamp.rarity.badgeTextHex),
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Golden 4-point star sparkle burst overlay around winning chosen pad!
        if (isChosen && burstProgress.value > 0.02f && burstProgress.value < 0.99f) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val p = burstProgress.value
                val alpha = (1f - p).coerceIn(0f, 1f)
                val cx = size.width * 0.5f
                val cy = size.height * 0.5f
                for (i in 0 until 8) {
                    val a = (i * 45.0) * PI / 180.0
                    val dist = (size.minDimension * 0.25f) + (size.minDimension * 0.36f * p)
                    val pos = Offset(cx + (cos(a) * dist).toFloat(), cy + (sin(a) * dist).toFloat())
                    drawFourPointSparkle(
                        center = pos,
                        r = (6.5f * alpha + 1.5f).dp.toPx(),
                        color = if (i % 2 == 0) FrogGold.copy(alpha = alpha) else Color(0xFFFFF8CC).copy(alpha = alpha)
                    )
                }
            }
        }
    }
}
