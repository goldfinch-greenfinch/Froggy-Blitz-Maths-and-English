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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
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
import com.example.ui.components.AccessoryIconPreview
import com.example.ui.components.ModularFrogCanvas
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
    val lockedCount = categoryItems.size - ownedInCategory.size
    val equippedInCategory = equipped.accessoryFor(selectedCategory)

    val stageBrush = Brush.verticalGradient(
        colors = listOf(
            SkyCeruleanSoft.copy(alpha = 0.68f),
            Color(appearance.color.badgeBgHex).copy(alpha = 0.85f),
            SproutEmeraldSoft.copy(alpha = 0.6f)
        )
    )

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
                // Live Frog Preview Header Stage
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(stageBrush)
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(end = 136.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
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
                            Column {
                                Text(
                                    text = "Frog Wardrobe",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "${ownedIds.size}/${AccessoryCatalog.all.size} gear • ${appearance.texture.label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Live animated Frog wearing all active accessories (tap to hop!)
                        Box(
                            modifier = Modifier
                                .size(176.dp)
                                .clip(CircleShape)
                                .clickable { tapHopCount++ }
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

                        // Active equipped slot summary chips
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)
                        ) {
                            items(AccessoryCategory.entries, key = { it.name }) { cat ->
                                val worn = equipped.accessoryFor(cat)
                                Surface(
                                    onClick = { selectedCategory = cat },
                                    shape = RoundedCornerShape(50),
                                    color = if (worn != null) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surface.copy(alpha = 0.78f)
                                    },
                                    border = BorderStroke(
                                        1.dp,
                                        if (cat == selectedCategory) SproutEmerald else MaterialTheme.colorScheme.outline
                                    )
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

                // Category Tabs (Headgear, Eyewear, Neckwear, Back Gear, Held Item)
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(AccessoryCategory.entries, key = { it.name }) { cat ->
                        val isSelected = selectedCategory == cat
                        val countOwned = AccessoryCatalog.byCategory(cat).count { it.id in ownedIds }
                        Surface(
                            onClick = { selectedCategory = cat },
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.testTag("wardrobe_tab_${cat.name.lowercase()}")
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
                    modifier = Modifier
                        .weight(1f)
                        .navigationBarsPadding(),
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
                            isEquipped = isEquipped,
                            onClick = { onToggleEquip(item) }
                        )
                    }

                    // Show locked mystery count card if more exist in Shop for this category
                    if (lockedCount > 0) {
                        item(key = "locked_hint_${selectedCategory.name}") {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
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
                                        color = MaterialTheme.colorScheme.surface,
                                        modifier = Modifier.size(56.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Filled.Lock,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "$lockedCount More",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "Common to Mythic in Shop & Chests!",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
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
}

@Composable
private fun WardrobeItemCard(
    accessory: FrogAccessory,
    isEquipped: Boolean,
    onClick: () -> Unit
) {
    val tier = accessory.rarity.tier
    val rarityBg = Color(accessory.rarity.badgeColorHex)
    val rarityFg = Color(accessory.rarity.textColorHex)
    val rarityBorder = Color(accessory.rarity.borderHex)
    val rarityGlow = Color(accessory.rarity.glowHex)
    val isDarkMythic = !isEquipped && tier >= 6

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("wardrobe_item_${accessory.id}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = when {
                isEquipped -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                isDarkMythic -> Color(0xFF1F1642)
                else -> MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            width = when {
                isEquipped -> 2.5.dp
                tier >= 5 -> 2.dp
                tier == 4 -> 1.5.dp
                else -> 1.2.dp
            },
            color = when {
                isEquipped -> SproutEmerald
                tier >= 4 -> rarityBorder
                else -> MaterialTheme.colorScheme.outline
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isEquipped || tier >= 5) 4.dp else 1.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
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
                    color = rarityBg,
                    border = BorderStroke(1.dp, rarityBorder)
                ) {
                    Text(
                        text = "T$tier • ${accessory.rarity.label}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = rarityFg,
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
                                    rarityGlow.copy(alpha = if (tier >= 5) 0.50f else 0.28f),
                                    rarityBg.copy(alpha = if (isDarkMythic) 0.90f else 0.45f)
                                )
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    AccessoryIconPreview(
                        accessory = accessory,
                        size = 52.dp,
                        animate = tier >= 4
                    )
                }
                Spacer(modifier = Modifier.height(7.dp))
                Text(
                    text = accessory.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isDarkMythic) Color(0xFFFFF8E1) else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = if (isEquipped) "Wearing" else "Tap to wear",
                    style = MaterialTheme.typography.labelSmall,
                    color = when {
                        isEquipped -> SproutEmerald
                        isDarkMythic -> Color(0xFFD8CCFF)
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    fontWeight = if (isEquipped) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}
