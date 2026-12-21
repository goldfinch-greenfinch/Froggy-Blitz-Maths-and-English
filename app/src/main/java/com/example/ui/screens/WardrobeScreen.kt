package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ChildProfileEntity
import com.example.data.local.parsedEquippedAccessories
import com.example.data.local.parsedOwnedAccessories
import com.example.data.local.resolvedFrogAppearance
import com.example.domain.frog.AccessoryCatalog
import com.example.domain.frog.AccessoryCategory
import com.example.domain.frog.FrogAccessory
import com.example.domain.frog.FrogAppearance
import androidx.compose.ui.graphics.luminance
import com.example.ui.components.AccessoryIconPreview
import com.example.ui.components.LilyPadStagePodium
import com.example.ui.components.ModularFrogCanvas
import com.example.ui.components.lilyPadCornerWatermark
import com.example.ui.theme.PondLilyBright
import com.example.ui.theme.SkyCerulean
import com.example.ui.theme.SkyCeruleanSoft
import com.example.ui.theme.SproutEmerald
import com.example.ui.theme.SproutEmeraldSoft

/**
 * Equipment / Frog Wardrobe screen unlocked once the player owns at least 1 accessory.
 * Categorized into Headgear, Eyewear, Neckwear, Back Gear, and Held Item,
 * strictly enforcing ONE equipped item per category at a time.
 */
@Composable
fun WardrobeScreen(
    profile: ChildProfileEntity,
    onToggleEquip: (FrogAccessory) -> Unit,
    onUnequipCategory: (AccessoryCategory) -> Unit,
    onTabSwitchSound: () -> Unit = {},
    onFrogHopSound: () -> Unit = {},
    onLockedBumpSound: () -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val appearance = remember(profile.avatarKey, profile.equippedSkinId) { profile.resolvedFrogAppearance() }
    val ownedIds = remember(profile.ownedAccessoryIds) { profile.parsedOwnedAccessories() }
    val equipped = remember(profile.equippedAccessories) { profile.parsedEquippedAccessories() }

    // Default to the first category where the player owns at least 1 accessory
    val initialCategory = remember(ownedIds) {
        AccessoryCategory.entries.firstOrNull { cat ->
            AccessoryCatalog.byCategory(cat).any { it.id in ownedIds }
        } ?: AccessoryCategory.HEADGEAR
    }
    var selectedCategory by remember { mutableStateOf(initialCategory) }
    var tapHopCount by remember { mutableIntStateOf(0) }

    val categoryItems = remember(selectedCategory) { AccessoryCatalog.byCategory(selectedCategory) }
    val ownedInCategory = remember(categoryItems, ownedIds) {
        categoryItems.filter { it.id in ownedIds }.sortedByDescending { it.rarity.tier }
    }
    val lockedInCategory = remember(categoryItems, ownedIds) {
        categoryItems.filter { it.id !in ownedIds }.sortedBy { it.price }
    }
    val equippedInCategory = equipped.accessoryFor(selectedCategory)

    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val stageBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.80f),
                Color(appearance.color.skinDarkHex).copy(alpha = 0.50f),
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.90f)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                SkyCeruleanSoft.copy(alpha = 0.68f),
                Color(appearance.color.badgeBgHex).copy(alpha = 0.85f),
                SproutEmeraldSoft.copy(alpha = 0.62f)
            )
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding()),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
            ) {
                // Live Frog Preview Pond Stage with curved bottom edge & lily-pad podium
                Surface(
                    shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(stageBrush)
                        .lilyPadCornerWatermark(
                            tint = Color(appearance.color.skinHex),
                            alpha = 0.10f,
                            topRight = true,
                            scaleFraction = 0.30f
                        )
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val topRightHudClearance = com.example.ui.components.LocalTopRightHudWidth.current.takeIf { it > 0.dp } ?: 152.dp
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(end = topRightHudClearance),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                                shadowElevation = 2.dp
                            ) {
                                IconButton(
                                    onClick = onBack,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("wardrobe_back_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back",
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Frog Wardrobe",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "Lvl ${profile.levelsCompleted + 1} • ${ownedIds.size}/${AccessoryCatalog.all.size} gear",
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Live animated Frog perched on animated lily-pad podium (tap to hop!)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            LilyPadStagePodium(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .width(196.dp)
                                    .height(48.dp),
                                padColor = PondLilyBright,
                                rippleColor = SkyCerulean,
                                animate = true
                            )
                            Box(
                                modifier = Modifier
                                    .size(174.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        tapHopCount++
                                        onFrogHopSound()
                                    }
                                    .testTag("wardrobe_frog_preview"),
                                contentAlignment = Alignment.Center
                            ) {
                                ModularFrogCanvas(
                                    appearance = appearance,
                                    equipped = equipped,
                                    showLilyPad = true,
                                    animateIdle = true,
                                    hopTrigger = tapHopCount,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }

                        // Active equipped slot summary chips
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)
                        ) {
                            items(AccessoryCategory.entries, key = { it.name }) { cat ->
                                val worn = equipped.accessoryFor(cat)
                                Surface(
                                    onClick = {
                                        if (selectedCategory != cat) onTabSwitchSound()
                                        selectedCategory = cat
                                    },
                                    shape = RoundedCornerShape(50),
                                    color = if (worn != null) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surface.copy(alpha = 0.78f)
                                    },
                                    border = BorderStroke(
                                        1.dp,
                                        if (cat == selectedCategory) SproutEmerald else MaterialTheme.colorScheme.outline
                                    ),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text(
                                        text = if (worn != null) "${cat.label}: ${worn.name}" else "${cat.label}: None",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (worn != null) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                }

                // Category Tabs (Headgear, Eyewear, Neckwear, Back Gear, Held Item)
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(AccessoryCategory.entries, key = { it.name }) { cat ->
                        val isSelected = selectedCategory == cat
                        val countOwned = AccessoryCatalog.byCategory(cat).count { it.id in ownedIds }
                        Surface(
                            onClick = {
                                if (selectedCategory != cat) onTabSwitchSound()
                                selectedCategory = cat
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("wardrobe_tab_${cat.name.lowercase()}")
                        ) {
                            Text(
                                text = "${cat.label} ($countOwned)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }

                // Items Grid for Selected Category
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 136.dp),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Explicit "None / Take Off" card so player can always clear a category slot
                    item(key = "none_${selectedCategory.name}") {
                        val isNone = equippedInCategory == null
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("unequip_${selectedCategory.name.lowercase()}")
                                .clickable { onUnequipCategory(selectedCategory) },
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isNone) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f) else MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(
                                if (isNone) 2.2.dp else 1.2.dp,
                                if (isNone) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.size(56.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = "Unequip",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "None",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isNone) "Empty slot" else "Tap to remove",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Owned accessories in this category
                    items(ownedInCategory, key = { it.id }) { item ->
                        val isEquipped = equipped.isEquipped(item.id)
                        WardrobeItemCard(
                            accessory = item,
                            isOwned = true,
                            isEquipped = isEquipped,
                            onClick = { onToggleEquip(item) }
                        )
                    }

                    // Locked accessories shown disabled with clear lock symbol so players can browse what they can unlock
                    items(lockedInCategory, key = { "locked_${it.id}" }) { item ->
                        WardrobeItemCard(
                            accessory = item,
                            isOwned = false,
                            isEquipped = false,
                            onClick = onLockedBumpSound
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WardrobeItemCard(
    accessory: FrogAccessory,
    isOwned: Boolean,
    isEquipped: Boolean,
    onClick: (() -> Unit)?
) {
    val tier = accessory.rarity.tier
    val rarityBg = Color(accessory.rarity.badgeColorHex)
    val rarityFg = Color(accessory.rarity.textColorHex)
    val rarityBorder = Color(accessory.rarity.borderHex)
    val rarityGlow = Color(accessory.rarity.glowHex)
    val isDarkMythic = isOwned && !isEquipped && tier >= 6

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(if (isOwned) "wardrobe_item_${accessory.id}" else "wardrobe_locked_${accessory.id}")
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = when {
                !isOwned -> lerp(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.surfaceVariant, 0.56f)
                isEquipped -> lerp(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.primaryContainer, 0.72f)
                isDarkMythic -> Color(0xFF1F1642)
                else -> MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            width = when {
                !isOwned -> 1.1.dp
                isEquipped -> 2.5.dp
                tier >= 5 -> 2.dp
                tier == 4 -> 1.5.dp
                else -> 1.2.dp
            },
            color = when {
                !isOwned -> MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                isEquipped -> SproutEmerald
                tier >= 4 -> rarityBorder
                else -> MaterialTheme.colorScheme.outline
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (!isOwned) 0.dp else if (isEquipped || tier >= 5) 4.dp else 1.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .lilyPadCornerWatermark(
                    tint = if (isEquipped) SproutEmerald else rarityBorder,
                    alpha = if (!isOwned) 0.02f else if (isEquipped) 0.11f else 0.06f,
                    topRight = false
                )
        ) {
            if (isEquipped) {
                Surface(
                    shape = CircleShape,
                    color = SproutEmerald,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(22.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "Equipped",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = rarityBg.copy(alpha = if (isOwned) 1f else 0.65f),
                    border = BorderStroke(1.dp, rarityBorder.copy(alpha = if (isOwned) 1f else 0.5f))
                ) {
                    Text(
                        text = "T$tier • ${accessory.rarity.label}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = rarityFg.copy(alpha = if (isOwned) 1f else 0.8f),
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    rarityGlow.copy(alpha = if (!isOwned) 0.16f else if (tier >= 5) 0.50f else 0.28f),
                                    rarityBg.copy(alpha = if (!isOwned) 0.22f else if (isDarkMythic) 0.90f else 0.45f)
                                )
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Box(modifier = Modifier.then(if (isOwned) Modifier else Modifier.alpha(0.38f))) {
                        AccessoryIconPreview(
                            accessory = accessory,
                            size = 52.dp,
                            animate = isOwned && tier >= 4
                        )
                    }
                    if (!isOwned) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xCC1E293B),
                            modifier = Modifier.size(28.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = "Locked",
                                    tint = Color.White,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(7.dp))
                Text(
                    text = accessory.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = when {
                        !isOwned -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.80f)
                        isDarkMythic -> Color(0xFFFFF8E1)
                        else -> MaterialTheme.colorScheme.onSurface
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = when {
                        !isOwned && accessory.seasonalEvent != null -> "${accessory.seasonalEvent.displayName} • ${accessory.price} ★"
                        !isOwned && accessory.isSetBonusExclusive -> "Stamp Set Reward"
                        !isOwned -> "Shop • ${accessory.price} ★"
                        isEquipped -> "Wearing"
                        else -> "Tap to wear"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = when {
                        !isOwned && accessory.seasonalEvent != null -> Color(accessory.seasonalEvent.badgeTextHex)
                        !isOwned -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
                        isEquipped -> SproutEmerald
                        isDarkMythic -> Color(0xFFD8CCFF)
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    fontWeight = if (isEquipped || accessory.seasonalEvent != null) FontWeight.Bold else FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
