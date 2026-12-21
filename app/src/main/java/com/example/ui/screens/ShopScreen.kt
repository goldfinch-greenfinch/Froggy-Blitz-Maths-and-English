package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ChildProfileEntity
import com.example.data.local.parsedEquippedAccessories
import com.example.data.local.parsedOwnedAccessories
import com.example.data.local.resolvedFrogAppearance
import com.example.domain.frog.AccessoryCatalog
import com.example.domain.frog.FrogAccessory
import com.example.domain.frog.FrogAppearance
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.geometry.Offset
import com.example.ui.components.AccessoryIconPreview
import com.example.ui.components.AmphibianPondBackdrop
import com.example.ui.components.FrogRewardUnlockedOverlay
import com.example.ui.components.LocalTopRightHudWidth
import com.example.ui.components.ModularFrogCanvas
import com.example.ui.components.MysteryPondShopBadge
import com.example.ui.components.lilyPadCornerWatermark
import com.example.ui.components.rememberFroggyHaptics
import com.example.ui.theme.FrogGold
import com.example.ui.theme.SproutEmerald
import com.example.ui.theme.SunnyAmber
import com.example.ui.viewmodel.ShopUiState
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Mystery Pond Shop offered every 10 completed levels!
 * Displays 4 purely random unowned accessories with scaled prices (cheap to expensive).
 * Tap any item to preview trying it on your custom frog before buying.
 */
@Composable
fun ShopScreen(
    profile: ChildProfileEntity,
    shopState: ShopUiState,
    onPreviewItem: (String?) -> Unit,
    onBuyItem: (FrogAccessory) -> Unit,
    onBuyAndEquipItem: (FrogAccessory) -> Unit,
    onToggleEquipItem: (FrogAccessory) -> Unit,
    onOpenWardrobe: () -> Unit,
    onContinueNextLevel: () -> Unit,
    onFrogRewardSound: (Int) -> Unit = {},
    onFrogHopSound: () -> Unit = {},
    onDismissRewardReveal: (Boolean) -> Unit = {},
    equipSparkleToken: Int = 0
) {
    BackHandler(onBack = onContinueNextLevel)
    BackHandler(enabled = shopState.pendingRewardReveal != null) { onDismissRewardReveal(false) }

    val haptics = rememberFroggyHaptics()
    val sparkleBurst = remember { Animatable(0f) }
    val appearance = remember(profile.avatarKey, profile.equippedSkinId) { profile.resolvedFrogAppearance() }
    val ownedIds = remember(profile.ownedAccessoryIds) { profile.parsedOwnedAccessories() }
    val baseEquipped = remember(profile.equippedAccessories) { profile.parsedEquippedAccessories() }
    var tapHopCount by remember { mutableIntStateOf(0) }

    LaunchedEffect(equipSparkleToken) {
        if (equipSparkleToken > 0) {
            tapHopCount++
            haptics.rewardSlam()
            sparkleBurst.snapTo(0.01f)
            sparkleBurst.animateTo(1f, tween(680, easing = FastOutSlowInEasing))
            sparkleBurst.snapTo(0f)
        }
    }

    // Live Try-On preview: temporarily layer unowned tapped items onto the frog;
    // once owned, show the frog's real equipped state so Buy vs Buy & Equip is immediately visible!
    val previewAccessory = remember(shopState.previewAccessoryId) {
        shopState.previewAccessoryId?.let { AccessoryCatalog.byId(it) }
    }
    val previewEquipped = remember(baseEquipped, previewAccessory, ownedIds) {
        if (previewAccessory != null && previewAccessory.id !in ownedIds) {
            baseEquipped.withEquipped(previewAccessory)
        } else {
            baseEquipped
        }
    }

    val anyAffordable = remember(shopState.offeredItems, ownedIds, profile.stars) {
        shopState.offeredItems.any { it.id !in ownedIds && profile.stars >= it.price }
    }
    val nextLevelNum = profile.levelsCompleted + 1

    Box(modifier = Modifier.fillMaxSize()) {
    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (ownedIds.isNotEmpty()) {
                        OutlinedButton(
                            onClick = onOpenWardrobe,
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.8.dp, MaterialTheme.colorScheme.secondary),
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("shop_open_wardrobe_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Checkroom,
                                contentDescription = "Open Wardrobe",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Equip",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }

                    Button(
                        onClick = onContinueNextLevel,
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag("shop_next_level_button")
                    ) {
                        Text(
                            text = "Next Level (Lvl $nextLevelNum)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        AmphibianPondBackdrop(
            accentTint = SunnyAmber,
            warmHighlight = true,
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = innerPadding.calculateBottomPadding()),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 620.dp)
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                val hudEndPad = LocalTopRightHudWidth.current.takeIf { it > 0.dp } ?: 152.dp
                // Header leaving clear space on top-right for persistent Level & Star HUD
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = hudEndPad),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MysteryPondShopBadge(
                        size = 44.dp,
                        circular = false,
                        contentDescriptionText = null
                    )
                    val maxShopTier = remember(profile.levelsCompleted) {
                        AccessoryCatalog.maxShopRarityForLevels(profile.levelsCompleted)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Mystery Pond Shop",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Lvl ${profile.levelsCompleted + 1} • Up to ${maxShopTier.label} gear",
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Live Try-On Frog Stage framed with subtle Pond Boutique artwork
                val surfaceColor = MaterialTheme.colorScheme.surface
                val isDark = surfaceColor.luminance() < 0.5f
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = surfaceColor),
                    border = BorderStroke(1.6.dp, FrogGold.copy(alpha = 0.65f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_pond_shop_banner_1797429547702),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            alpha = if (isDark) 0.16f else 0.22f,
                            modifier = Modifier
                                .matchParentSize()
                                .clip(RoundedCornerShape(24.dp))
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.horizontalGradient(
                                        0.0f to surfaceColor.copy(alpha = 0.78f),
                                        0.55f to surfaceColor.copy(alpha = 0.90f),
                                        1.0f to surfaceColor.copy(alpha = 0.72f)
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                        Box(
                            modifier = Modifier
                                .size(104.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    Color(appearance.color.badgeBgHex),
                                    RoundedCornerShape(20.dp)
                                )
                                .clickable {
                                    tapHopCount++
                                    onFrogHopSound()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            ModularFrogCanvas(
                                appearance = appearance,
                                equipped = previewEquipped,
                                showLilyPad = true,
                                animateIdle = true,
                                hopTrigger = tapHopCount,
                                modifier = Modifier.fillMaxSize()
                            )
                            if (sparkleBurst.value > 0f) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val p = sparkleBurst.value
                                    val alpha = (1f - p).coerceIn(0f, 1f)
                                    val cx = size.width * 0.5f
                                    val cy = size.height * 0.5f
                                    for (i in 0 until 10) {
                                        val angle = (i * (360.0 / 10.0)) * PI / 180.0
                                        val r = size.minDimension * (0.18f + p * 0.34f)
                                        val sx = cx + (cos(angle) * r).toFloat()
                                        val sy = cy + (sin(angle) * r).toFloat()
                                        drawCircle(
                                            color = (if (i % 2 == 0) FrogGold else Color.White).copy(alpha = alpha),
                                            radius = (4.5f * alpha + 1.5f).dp.toPx(),
                                            center = Offset(sx, sy)
                                        )
                                    }
                                }
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            val stageHeadline = when {
                                previewAccessory == null -> "${profile.name}'s Fitting Pad"
                                previewAccessory.id !in ownedIds -> "Trying on: ${previewAccessory.name}"
                                baseEquipped.isEquipped(previewAccessory.id) -> "Wearing: ${previewAccessory.name}"
                                else -> "Owned: ${previewAccessory.name}"
                            }
                            Text(
                                text = stageHeadline,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = previewAccessory?.description
                                    ?: "Tap any of the 4 random mystery accessories below to try them on!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (previewAccessory != null) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color(previewAccessory.rarity.badgeColorHex),
                                        border = BorderStroke(1.dp, Color(previewAccessory.rarity.borderHex))
                                    ) {
                                        Text(
                                            text = "T${previewAccessory.rarity.tier} • ${previewAccessory.rarity.tierTitle}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(previewAccessory.rarity.textColorHex),
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.secondaryContainer
                                    ) {
                                        Text(
                                            text = previewAccessory.category.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    }
                }

                // Celebration banner when player unlocks the Wardrobe for the very first time!
                AnimatedVisibility(visible = shopState.justUnlockedWardrobe) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.5.dp, SproutEmerald),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = SproutEmerald,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Frog Wardrobe Unlocked! Tap Equip anytime to swap your gear!",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (shopState.offeredItems.isEmpty()) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        shape = RoundedCornerShape(26.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = SunnyAmber,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Master Frog Collector!",
                                style = MaterialTheme.typography.headlineSmall,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Incredible! You already own every single accessory in the Mystery Pond Shop!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    if (!anyAffordable && shopState.purchasedIds.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                        ) {
                            Text(
                                text = "Ooh, pricey mystery draw this time! Save up stars for the next 10-level shop visit!",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }

                    // 2x2 Grid of 4 Random Mystery Accessories
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(shopState.offeredItems, key = { it.id }) { item ->
                            val isOwned = item.id in ownedIds || item.id in shopState.purchasedIds
                            val isEquipped = baseEquipped.isEquipped(item.id)
                            val canAfford = profile.stars >= item.price
                            val isPreviewing = shopState.previewAccessoryId == item.id

                            ShopAccessoryCard(
                                accessory = item,
                                isOwned = isOwned,
                                isEquipped = isEquipped,
                                canAfford = canAfford,
                                isPreviewing = isPreviewing,
                                onPreview = { onPreviewItem(item.id) },
                                onBuy = { onBuyItem(item) },
                                onBuyAndEquip = { onBuyAndEquipItem(item) },
                                onToggleEquip = { onToggleEquipItem(item) }
                            )
                        }
                    }
                }
            }
        }
        }
    }

    AnimatedVisibility(
        visible = shopState.pendingRewardReveal != null,
        enter = fadeIn(tween(200)) + scaleIn(spring(dampingRatio = 0.72f, stiffness = 300f)),
        exit = fadeOut(tween(160))
    ) {
        shopState.pendingRewardReveal?.let { reveal ->
            FrogRewardUnlockedOverlay(
                reveal = reveal,
                frogAppearance = appearance,
                equippedAccessories = baseEquipped,
                onUnlockSound = onFrogRewardSound,
                onDismiss = onDismissRewardReveal
            )
        }
    }
    }
}

@Composable
private fun ShopAccessoryCard(
    accessory: FrogAccessory,
    isOwned: Boolean,
    isEquipped: Boolean,
    canAfford: Boolean,
    isPreviewing: Boolean,
    onPreview: () -> Unit,
    onBuy: () -> Unit,
    onBuyAndEquip: () -> Unit,
    onToggleEquip: () -> Unit
) {
    val rarityBg = Color(accessory.rarity.badgeColorHex)
    val rarityFg = Color(accessory.rarity.textColorHex)
    val rarityBorder = Color(accessory.rarity.borderHex)
    val rarityGlow = Color(accessory.rarity.glowHex)
    val tier = accessory.rarity.tier
    val isHighTier = tier >= 5

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("shop_item_${accessory.id}")
            .clickable(onClick = onPreview),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = when {
                isOwned -> lerp(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.primaryContainer, 0.45f)
                tier >= 6 -> Color(0xFF1F1642)
                else -> MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            width = when {
                isPreviewing || isEquipped -> 2.6.dp
                tier >= 5 -> 2.dp
                tier == 4 -> 1.6.dp
                else -> 1.2.dp
            },
            color = when {
                isEquipped -> SproutEmerald
                isOwned -> SproutEmerald.copy(alpha = 0.70f)
                isPreviewing -> FrogGold
                tier >= 4 -> rarityBorder
                else -> MaterialTheme.colorScheme.outline
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isPreviewing || isHighTier) 5.dp else 2.dp)
    ) {
        val isDarkMythicCard = !isOwned && tier >= 6
        val cardTitleColor = if (isDarkMythicCard) Color(0xFFFFF8E1) else MaterialTheme.colorScheme.onSurface
        val cardMetaColor = if (isDarkMythicCard) Color(0xFFD8CCFF) else MaterialTheme.colorScheme.onSurfaceVariant

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .lilyPadCornerWatermark(
                    tint = if (isDarkMythicCard) FrogGold else rarityBorder,
                    alpha = if (isDarkMythicCard) 0.10f else 0.06f,
                    topRight = false
                )
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = rarityBg,
                    border = BorderStroke(1.dp, rarityBorder),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Text(
                        text = "T$tier • ${accessory.rarity.label}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = rarityFg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                Text(
                    text = accessory.category.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = cardMetaColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Box(
                modifier = Modifier
                    .size(72.dp)
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                rarityGlow.copy(alpha = if (isHighTier) 0.48f else 0.28f),
                                if (isDarkMythicCard) Color(0xFF2D1E63) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                            )
                        ),
                        shape = RoundedCornerShape(18.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                AccessoryIconPreview(
                    accessory = accessory,
                    size = 60.dp,
                    animate = tier >= 3
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = accessory.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = cardTitleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )

            accessory.seasonalEvent?.let { season ->
                Spacer(modifier = Modifier.height(3.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(season.badgeBgHex),
                    border = BorderStroke(1.dp, Color(season.badgeBorderHex))
                ) {
                    Text(
                        text = season.displayName,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(season.badgeTextHex),
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Clear star price pill
            Surface(
                shape = RoundedCornerShape(50),
                color = if (isDarkMythicCard) Color(0xFF39277A) else MaterialTheme.colorScheme.tertiaryContainer,
                border = if (isHighTier) BorderStroke(1.dp, FrogGold.copy(alpha = 0.7f)) else null
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = if (isDarkMythicCard) FrogGold else SunnyAmber,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${accessory.price} Stars",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isDarkMythicCard) Color(0xFFFFF3B0) else MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (isOwned) {
                if (isEquipped) {
                    Button(
                        onClick = onToggleEquip,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SproutEmerald,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("shop_toggle_equip_${accessory.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = stringResource(R.string.shop_equipped),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                } else {
                    OutlinedButton(
                        onClick = onToggleEquip,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.6.dp, MaterialTheme.colorScheme.primary),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("shop_toggle_equip_${accessory.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Checkroom,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = stringResource(R.string.shop_equip),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1
                        )
                    }
                }
            } else if (canAfford) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Button(
                        onClick = onBuyAndEquip,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("buy_and_equip_item_${accessory.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Checkroom,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.shop_buy_and_equip),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    OutlinedButton(
                        onClick = onBuy,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            1.3.dp,
                            if (isDarkMythicCard) FrogGold.copy(alpha = 0.75f) else MaterialTheme.colorScheme.outline
                        ),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("buy_item_${accessory.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = if (isDarkMythicCard) FrogGold else SunnyAmber,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.shop_buy_only),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isDarkMythicCard) Color(0xFFFFF8E1) else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                    }
                }
            } else {
                Button(
                    onClick = {},
                    enabled = false,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        disabledContainerColor = if (isDarkMythicCard) Color(0xFF33256B) else MaterialTheme.colorScheme.surfaceVariant,
                        disabledContentColor = if (isDarkMythicCard) Color(0xFFE9DDFF) else MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("buy_item_${accessory.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${accessory.price} ★",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
