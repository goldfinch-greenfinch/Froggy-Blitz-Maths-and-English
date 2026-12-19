package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.material3.minimumInteractiveComponentSize
import com.example.domain.frog.EquippedAccessories
import com.example.domain.frog.FrogAppearance
import com.example.domain.gamification.PetCareEngine
import com.example.domain.gamification.PetCareSnapshot
import com.example.domain.gamification.PondCollectibleCatalog
import com.example.domain.gamification.SeasonalCalendar
import com.example.domain.gamification.SeasonalEvent
import com.example.ui.theme.BerryPlum
import com.example.ui.theme.FrogGold
import com.example.ui.theme.SproutEmerald

/**
 * Pond Customization & Collection Drawer letting students equip Pond Critter Pets (up to 3),
 * switch Pond Biomes (including active UK seasonal ponds), and swap Rare Frog Skins.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PondCollectionDrawer(
    unlockedCollectibleIds: Set<String>,
    equippedCritterIds: List<String>,
    equippedBiomeId: String,
    equippedSkinId: String?,
    baseFrogAppearance: FrogAppearance,
    equippedAccessories: EquippedAccessories,
    levelsCompleted: Int,
    petCareById: Map<String, PetCareSnapshot> = emptyMap(),
    activeSeason: SeasonalEvent = SeasonalCalendar.currentSeason(),
    onOpenPetDetail: ((String) -> Unit)? = null,
    onToggleCritter: (String) -> Unit,
    onSelectBiome: (String) -> Unit,
    onSelectSkin: (String?) -> Unit,
    onTabSwitchSound: () -> Unit = {},
    onLockedBumpSound: () -> Unit = {},
    onBackSound: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember { mutableIntStateOf(0) }
    var lockedHint by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = {
            onBackSound()
            onDismiss()
        },
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("pond_collection_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LilyPadEmblemIcon(size = 20.dp, tint = SproutEmerald, showBloom = true)
                        Text(
                            text = "Pets & Pond World",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Text(
                        text = "Win collectibles in pond games or level up ($levelsCompleted levels done)!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = {
                        onBackSound()
                        onDismiss()
                    },
                    modifier = Modifier.testTag("pond_collection_close_button")
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close Pond Collection")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 3 Pill Tabs: Critters | Biomes | Rare Skins
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PondDrawerTabPill(
                    label = "Pets (${equippedCritterIds.size}/${PondCollectibleCatalog.MAX_EQUIPPED_CRITTERS})",
                    icon = Icons.Filled.Pets,
                    selected = selectedTab == 0,
                    accent = SproutEmerald,
                    onClick = {
                        if (selectedTab != 0) onTabSwitchSound()
                        selectedTab = 0
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("pond_tab_critters")
                )
                PondDrawerTabPill(
                    label = "Biomes",
                    icon = Icons.Filled.Landscape,
                    selected = selectedTab == 1,
                    accent = Color(0xFF168AAD),
                    onClick = {
                        if (selectedTab != 1) onTabSwitchSound()
                        selectedTab = 1
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("pond_tab_biomes")
                )
                PondDrawerTabPill(
                    label = "Skins",
                    icon = Icons.Filled.AutoAwesome,
                    selected = selectedTab == 2,
                    accent = BerryPlum,
                    onClick = {
                        if (selectedTab != 2) onTabSwitchSound()
                        selectedTab = 2
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("pond_tab_skins")
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            LilyPadDivider()
            if (lockedHint != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    border = BorderStroke(1.dp, FrogGold.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pond_locked_hint_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = lockedHint.orEmpty(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 240.dp, max = 420.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (selectedTab) {
                    0 -> {
                        item(key = "pets_progress_banner") {
                            val unlockedPetCount = PondCollectibleCatalog.critters.count { it.id in unlockedCollectibleIds }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = SproutEmerald.copy(alpha = 0.10f),
                                border = BorderStroke(1.dp, SproutEmerald.copy(alpha = 0.30f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("pond_pets_progress_banner")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Unlocked $unlockedPetCount / ${PondCollectibleCatalog.critters.size} Pets",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = SproutEmerald
                                        )
                                        Text(
                                            text = "Lvl ${levelsCompleted + 1} • $levelsCompleted / ${PondCollectibleCatalog.MAX_PET_UNLOCK_LEVEL}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (unlockedPetCount > 0 && onOpenPetDetail != null) {
                                        Text(
                                            text = "Tap any unlocked pet to name, feed, pet & clean it!",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                        items(PondCollectibleCatalog.critters, key = { it.id }) { critter ->
                            val isOwned = critter.id in unlockedCollectibleIds
                            val isEquipped = critter.id in equippedCritterIds
                            val care = remember(petCareById, critter.id) {
                                val raw = petCareById[critter.id] ?: PetCareEngine.defaultSnapshot(critter.id)
                                PetCareEngine.withTimeDrift(raw)
                            }
                            val displayTitle = if (isOwned) care.displayName(critter) else critter.name
                            val careSubtitle = if (isOwned) {
                                val speciesPrefix = if (care.customName.isNotBlank()) "${critter.name} • " else ""
                                val careTag = if (care.needsCare) " • Needs care!" else ""
                                "${speciesPrefix}Bond Lvl ${care.bondLevel} • ${care.overallMood.label}$careTag"
                            } else {
                                critter.unlockHint
                            }
                            PondCollectibleRowCard(
                                title = displayTitle,
                                subtitle = careSubtitle,
                                rarityLabel = critter.rarity.label,
                                rarityBg = Color(critter.rarity.badgeBgHex),
                                rarityText = Color(critter.rarity.badgeTextHex),
                                isOwned = isOwned,
                                isEquipped = isEquipped,
                                onClick = {
                                    if (isOwned) {
                                        lockedHint = null
                                        if (onOpenPetDetail != null) {
                                            onOpenPetDetail(critter.id)
                                        } else {
                                            onToggleCritter(critter.id)
                                        }
                                    } else {
                                        onLockedBumpSound()
                                        lockedHint = "${critter.name}: ${critter.unlockHint}"
                                    }
                                },
                                onTrailingActionClick = if (isOwned && onOpenPetDetail != null) {
                                    { onToggleCritter(critter.id) }
                                } else null,
                                trailingActionLabel = if (isEquipped) "Pond" else "Add",
                                trailingActionTestTag = "pond_toggle_equip_${critter.id}",
                                modifier = Modifier.testTag("pond_item_${critter.id}")
                            ) {
                                PondCritterPreviewIcon(
                                    critter = critter,
                                    size = 48.dp,
                                    animate = isOwned
                                )
                            }
                        }
                    }
                    1 -> {
                        val sortedBiomes = PondCollectibleCatalog.biomes.sortedWith(
                            compareByDescending<com.example.domain.gamification.PondBiome> {
                                it.seasonalEvent != null && it.seasonalEvent == activeSeason
                            }.thenByDescending {
                                PondCollectibleCatalog.isBiomeAvailable(it, unlockedCollectibleIds, activeSeason)
                            }.thenBy { it.seasonalEvent != null }
                        )
                        items(sortedBiomes, key = { it.id }) { biome ->
                            val isPermanentlyOwned = biome.isDefaultUnlocked || biome.id in unlockedCollectibleIds
                            val isActiveSeasonalNow = biome.seasonalEvent != null && biome.seasonalEvent == activeSeason
                            val isAvailable = PondCollectibleCatalog.isBiomeAvailable(biome, unlockedCollectibleIds, activeSeason)
                            val isEquipped = equippedBiomeId == biome.id
                            val badgeLabel = when {
                                isActiveSeasonalNow -> "${biome.seasonalEvent!!.displayName} • Active!"
                                biome.seasonalEvent != null -> biome.seasonalEvent.displayName
                                else -> biome.rarity.label
                            }
                            val badgeBg = if (biome.seasonalEvent != null) {
                                Color(biome.seasonalEvent.badgeBgHex)
                            } else {
                                Color(biome.rarity.badgeBgHex)
                            }
                            val badgeText = if (biome.seasonalEvent != null) {
                                Color(biome.seasonalEvent.badgeTextHex)
                            } else {
                                Color(biome.rarity.badgeTextHex)
                            }
                            val biomeSubtitle = when {
                                isActiveSeasonalNow && !isPermanentlyOwned ->
                                    "In Season Now (${biome.seasonalEvent!!.dateRangeLabel})! ${biome.description}"
                                isAvailable -> biome.description
                                else -> biome.unlockHint
                            }
                            PondCollectibleRowCard(
                                title = biome.name,
                                subtitle = biomeSubtitle,
                                rarityLabel = badgeLabel,
                                rarityBg = badgeBg,
                                rarityText = badgeText,
                                isOwned = isAvailable,
                                isEquipped = isEquipped,
                                onClick = {
                                    if (isAvailable) {
                                        lockedHint = null
                                        onSelectBiome(biome.id)
                                    } else {
                                        onLockedBumpSound()
                                        lockedHint = "${biome.name}: ${biome.unlockHint}"
                                    }
                                },
                                modifier = Modifier.testTag("pond_item_${biome.id}")
                            ) {
                                PondBiomePreviewSwatch(biome = biome, size = 48.dp)
                            }
                        }
                    }
                    else -> {
                        item(key = "skin_default_custom") {
                            val isEquipped = equippedSkinId.isNullOrBlank()
                            PondCollectibleRowCard(
                                title = "My Custom Frog",
                                subtitle = "Use your own custom Frog Maker colors and pattern.",
                                rarityLabel = "Custom",
                                rarityBg = Color(0xFFD6F7E2),
                                rarityText = Color(0xFF0A5C34),
                                isOwned = true,
                                isEquipped = isEquipped,
                                onClick = { onSelectSkin(null) },
                                modifier = Modifier.testTag("pond_skin_custom")
                            ) {
                                ModularFrogCanvas(
                                    appearance = baseFrogAppearance,
                                    equipped = equippedAccessories,
                                    modifier = Modifier.size(48.dp),
                                    animateIdle = false
                                )
                            }
                        }
                        items(PondCollectibleCatalog.skins, key = { it.id }) { skin ->
                            val isOwned = skin.id in unlockedCollectibleIds
                            val isEquipped = equippedSkinId == skin.id
                            PondCollectibleRowCard(
                                title = skin.name,
                                subtitle = if (isOwned) skin.description else skin.unlockHint,
                                rarityLabel = skin.rarity.label,
                                rarityBg = Color(skin.rarity.badgeBgHex),
                                rarityText = Color(skin.rarity.badgeTextHex),
                                isOwned = isOwned,
                                isEquipped = isEquipped,
                                onClick = {
                                    if (isOwned) {
                                        lockedHint = null
                                        onSelectSkin(skin.id)
                                    } else {
                                        onLockedBumpSound()
                                        lockedHint = "${skin.name}: ${skin.unlockHint}"
                                    }
                                },
                                modifier = Modifier.testTag("pond_item_${skin.id}")
                            ) {
                                ModularFrogCanvas(
                                    appearance = skin.applyTo(baseFrogAppearance),
                                    equipped = EquippedAccessories.EMPTY,
                                    modifier = Modifier.size(48.dp),
                                    animateIdle = false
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
private fun PondDrawerTabPill(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) accent else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        border = if (selected) BorderStroke(1.5.dp, accent) else null
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PondCollectibleRowCard(
    title: String,
    subtitle: String,
    rarityLabel: String,
    rarityBg: Color,
    rarityText: Color,
    isOwned: Boolean,
    isEquipped: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onTrailingActionClick: (() -> Unit)? = null,
    trailingActionLabel: String = "Equip",
    trailingActionTestTag: String? = null,
    leadingIcon: @Composable () -> Unit
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = when {
            isEquipped -> SproutEmerald.copy(alpha = 0.12f)
            isOwned -> MaterialTheme.colorScheme.surface
            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        },
        border = BorderStroke(
            width = if (isEquipped) 2.2.dp else 1.2.dp,
            color = when {
                isEquipped -> SproutEmerald
                isOwned -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .lilyPadCornerWatermark(
                    tint = SproutEmerald,
                    alpha = if (isEquipped) 0.085f else if (isOwned) 0.04f else 0.02f,
                    topRight = true,
                    scaleFraction = 0.44f
                )
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Box(modifier = if (isOwned) Modifier else Modifier.alpha(0.42f)) {
                    leadingIcon()
                }
                if (!isOwned) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xCC1E293B),
                        modifier = Modifier.size(26.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = "Locked",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = if (isOwned) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = rarityBg
                    ) {
                        Text(
                            text = rarityLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = rarityText,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (onTrailingActionClick != null && isOwned) {
                Surface(
                    onClick = onTrailingActionClick,
                    shape = RoundedCornerShape(14.dp),
                    color = if (isEquipped) SproutEmerald.copy(alpha = 0.16f) else Color(0xFFFFF3CC),
                    border = BorderStroke(
                        width = 1.2.dp,
                        color = if (isEquipped) SproutEmerald else FrogGold
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .then(
                            if (trailingActionTestTag != null) {
                                Modifier.testTag(trailingActionTestTag)
                            } else Modifier
                        )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (isEquipped) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "In Pond",
                                tint = SproutEmerald,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = trailingActionLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isEquipped) SproutEmerald else Color(0xFF6B3E00)
                        )
                    }
                }
            } else if (isEquipped) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Equipped",
                    tint = SproutEmerald,
                    modifier = Modifier.size(26.dp)
                )
            } else if (isOwned) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFFFF3CC),
                    border = BorderStroke(1.dp, FrogGold)
                ) {
                    Text(
                        text = "Equip",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF6B3E00),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}
