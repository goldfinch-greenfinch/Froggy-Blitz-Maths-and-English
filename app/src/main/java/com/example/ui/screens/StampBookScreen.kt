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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.FrogCroakSynthesizer
import com.example.data.local.CategoryProgressEntity
import com.example.data.local.ChildProfileEntity
import com.example.data.local.CollectedStampEntity
import com.example.domain.engine.AdaptiveEngine
import com.example.domain.engine.AdaptiveEngine.AchievementProgress
import com.example.domain.frog.AccessoryCatalog
import com.example.domain.gamification.FrogStamp
import com.example.domain.gamification.FrogStampCatalog
import com.example.domain.gamification.StampRarity
import com.example.domain.gamification.StampSetBonusDefinition
import com.example.domain.gamification.StampSetBonusEngine
import com.example.domain.gamification.StampSource
import com.example.ui.components.AmphibianPondBackdrop
import com.example.ui.components.AmphibianSectionHeader
import com.example.ui.components.FrogStampArtwork
import com.example.ui.components.LilyPadDivider
import com.example.ui.components.LilyPadEmblemIcon
import com.example.ui.components.OrnatePondKeyEmblem
import com.example.ui.components.StampSetBonusCelebrationOverlay
import com.example.ui.components.StampSetMedallionArtwork
import com.example.ui.components.WaterRippleProgressBar
import com.example.ui.components.lilyPadCornerWatermark
import com.example.ui.theme.FrogGold
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.InkMuted
import com.example.ui.theme.PondLilyBright
import com.example.ui.theme.PondParchment
import com.example.ui.theme.PondParchmentBorder
import com.example.ui.theme.SkyCerulean
import com.example.ui.theme.SkyCeruleanOnSoft
import com.example.ui.theme.SproutEmerald
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.SunnyAmberOnSoft
import com.example.ui.theme.SunnyAmberSoft

private val CROAK_RIPPLE_DELAYS = listOf(0f, 0.25f, 0.5f)

@Composable
fun StampBookScreen(
    profile: ChildProfileEntity,
    collectedStamps: List<CollectedStampEntity>,
    progressList: List<CategoryProgressEntity> = emptyList(),
    unlockedAchievementIds: Set<String> = emptySet(),
    claimedSetBonusRarities: Set<String> = emptySet(),
    onPlayStampCroak: (String) -> Unit = {},
    onTapSound: () -> Unit = {},
    onTabSwitchSound: () -> Unit = {},
    onLockedBumpSound: () -> Unit = {},
    onBackSound: () -> Unit = {},
    onBack: () -> Unit
) {
    var selectedSource by remember { mutableStateOf<StampSource?>(null) }
    var selectedFilter by remember { mutableStateOf<StampRarity?>(null) }
    var inspectedStamp by remember { mutableStateOf<FrogStamp?>(null) }
    var inspectedSetBonus by remember { mutableStateOf<StampSetBonusDefinition?>(null) }

    BackHandler(enabled = inspectedSetBonus != null) { inspectedSetBonus = null }
    BackHandler(enabled = inspectedStamp != null && inspectedSetBonus == null) { inspectedStamp = null }
    BackHandler(enabled = inspectedStamp == null && inspectedSetBonus == null, onBack = onBack)

    val collectedById = remember(collectedStamps) {
        collectedStamps.associateBy { FrogStampCatalog.canonicalId(it.stampId) }
    }
    val totalCount = FrogStampCatalog.all.size
    val collectedCount = FrogStampCatalog.all.count { it.id in collectedById }
    val achievementOwnedCount = FrogStampCatalog.achievementStamps.count { it.id in collectedById }
    val encounterOwnedCount = FrogStampCatalog.encounterStamps.count { it.id in collectedById }

    val achievementProgressByStampId = remember(profile, progressList, collectedById, unlockedAchievementIds) {
        FrogStampCatalog.achievementStamps.mapNotNull { stamp ->
            val achId = stamp.achievementId ?: return@mapNotNull null
            val unlocked = stamp.id in collectedById || achId in unlockedAchievementIds
            val progress = AdaptiveEngine.evaluateAchievementProgress(
                achievementId = achId,
                levelsCompleted = profile.levelsCompleted,
                totalCorrect = profile.totalCorrect,
                bestStreak = profile.bestStreak,
                progressList = progressList,
                isAlreadyUnlocked = unlocked
            ) ?: return@mapNotNull null
            stamp.id to progress
        }.toMap()
    }

    val sourceBaseStamps = remember(selectedSource) {
        if (selectedSource == null) FrogStampCatalog.all else FrogStampCatalog.bySource(selectedSource!!)
    }
    val filteredStamps = remember(sourceBaseStamps, selectedFilter) {
        if (selectedFilter == null) sourceBaseStamps else sourceBaseStamps.filter { it.rarity == selectedFilter }
    }

    AmphibianPondBackdrop(
        accentTint = SunnyAmber,
        warmHighlight = true
    ) {
        Scaffold(containerColor = Color.Transparent) { innerPadding ->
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
                    val topRightHudClearance = com.example.ui.components.LocalTopRightHudWidth.current.takeIf { it > 0.dp } ?: 172.dp
                    // Top Bar leaving top-right clear for persistent Frog + Level + Star HUD
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(start = 16.dp, end = topRightHudClearance, top = 12.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                            shadowElevation = 2.dp
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("stamp_book_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                LilyPadEmblemIcon(size = 18.dp, tint = SproutEmerald, showBloom = true)
                                Text(
                                    text = "Stamp Book",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                            Text(
                                text = "$collectedCount/$totalCount amphibians • Lvl ${profile.levelsCompleted + 1}",
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Album Completion + 50/50 Split + Key Balance Summary Card
                    item(span = { GridItemSpan(3) }) {
                        AlbumSummaryCard(
                            collectedCount = collectedCount,
                            totalCount = totalCount,
                            achievementOwnedCount = achievementOwnedCount,
                            achievementTotalCount = FrogStampCatalog.achievementStamps.size,
                            encounterOwnedCount = encounterOwnedCount,
                            encounterTotalCount = FrogStampCatalog.encounterStamps.size,
                            keyCount = profile.keys,
                            collectedById = collectedById
                        )
                    }

                    // Rarity Set Completion Bonuses Strip
                    item(span = { GridItemSpan(3) }) {
                        StampSetCompletionBonusStrip(
                            ownedStampIds = collectedById.keys,
                            claimedSetBonusRarities = claimedSetBonusRarities,
                            onInspectBonus = { def ->
                                onTapSound()
                                inspectedSetBonus = def
                            }
                        )
                    }

                    // Source Filter Tabs (All | Achievements 20 | Encounters 20)
                    item(span = { GridItemSpan(3) }) {
                        StampSourceSegmentedBar(
                            selectedSource = selectedSource,
                            allOwned = collectedCount,
                            allTotal = totalCount,
                            achievementOwned = achievementOwnedCount,
                            achievementTotal = FrogStampCatalog.achievementStamps.size,
                            encounterOwned = encounterOwnedCount,
                            encounterTotal = FrogStampCatalog.encounterStamps.size,
                            onSelect = { next ->
                                if (selectedSource != next) onTabSwitchSound()
                                selectedSource = next
                            }
                        )
                    }

                    // Rarity Filter Chips (counts reflect active source filter!)
                    item(span = { GridItemSpan(3) }) {
                        val baseOwned = sourceBaseStamps.count { it.id in collectedById }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                RarityFilterPill(
                                    label = "All ($baseOwned/${sourceBaseStamps.size})",
                                    selected = selectedFilter == null,
                                    accentColor = SproutEmerald,
                                    onClick = {
                                        if (selectedFilter != null) onTabSwitchSound()
                                        selectedFilter = null
                                    }
                                )
                            }
                            items(StampRarity.entries) { rarity ->
                                val tierAll = sourceBaseStamps.filter { it.rarity == rarity }
                                val tierOwned = tierAll.count { it.id in collectedById }
                                RarityFilterPill(
                                    label = "${rarity.label} ($tierOwned/${tierAll.size})",
                                    selected = selectedFilter == rarity,
                                    accentColor = Color(rarity.borderHex),
                                    onClick = {
                                        if (selectedFilter != rarity) onTabSwitchSound()
                                        selectedFilter = rarity
                                    }
                                )
                            }
                        }
                    }

                    // Stamp Album Grid Items
                    items(filteredStamps, key = { it.id }) { stamp ->
                        val record = collectedById[stamp.id]
                        val isCollected = record != null
                        StampAlbumSlotCard(
                            stamp = stamp,
                            collected = isCollected,
                            duplicateCount = record?.count ?: 0,
                            achievementProgress = achievementProgressByStampId[stamp.id],
                            onClick = {
                                if (isCollected) onTapSound() else onLockedBumpSound()
                                inspectedStamp = stamp
                            }
                        )
                    }
                }
            }

            // Stamp Detail Inspector Dialog Overlay
            AnimatedVisibility(
                visible = inspectedStamp != null,
                enter = fadeIn(tween(180)) + scaleIn(spring(dampingRatio = 0.72f)),
                exit = fadeOut(tween(140))
            ) {
                inspectedStamp?.let { stamp ->
                    val record = collectedById[stamp.id]
                    StampDetailOverlay(
                        stamp = stamp,
                        record = record,
                        achievementProgress = achievementProgressByStampId[stamp.id],
                        onPlayCroak = { onPlayStampCroak(stamp.id) },
                        onDismiss = {
                            onBackSound()
                            inspectedStamp = null
                        }
                    )
                }
            }

            // Re-inspect earned Stamp Set Bonus Badge
            AnimatedVisibility(
                visible = inspectedSetBonus != null,
                enter = fadeIn(tween(180)) + scaleIn(spring(dampingRatio = 0.72f)),
                exit = fadeOut(tween(140))
            ) {
                inspectedSetBonus?.let { bonus ->
                    StampSetBonusCelebrationOverlay(
                        bonus = bonus,
                        onContinue = {
                            onBackSound()
                            inspectedSetBonus = null
                        }
                    )
                }
            }
            }
        }
    }
}

@Composable
private fun AlbumSummaryCard(
    collectedCount: Int,
    totalCount: Int,
    achievementOwnedCount: Int,
    achievementTotalCount: Int,
    encounterOwnedCount: Int,
    encounterTotalCount: Int,
    keyCount: Int,
    collectedById: Map<String, CollectedStampEntity>
) {
    val progress = if (totalCount > 0) collectedCount.toFloat() / totalCount else 0f
    val foilCount = collectedById.values.count { it.count >= 2 }
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = if (isDark) MaterialTheme.colorScheme.surface else PondParchment),
        border = BorderStroke(1.6.dp, if (isDark) SunnyAmber.copy(alpha = 0.45f) else PondParchmentBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .lilyPadCornerWatermark(tint = SunnyAmber, alpha = 0.08f, topRight = true, scaleFraction = 0.44f)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Collector's Album & Achievements",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isDark) MaterialTheme.colorScheme.onSurface else InkCharcoal
                    )
                    Text(
                        text = "$achievementOwnedCount/$achievementTotalCount Achievements • $encounterOwnedCount/$encounterTotalCount Encounters" +
                            if (foilCount > 0) " • $foilCount Foil" else "",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isDark) MaterialTheme.colorScheme.onSurfaceVariant else InkMuted
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFDDF4FC),
                    border = BorderStroke(1.2.dp, SkyCerulean)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        OrnatePondKeyEmblem(size = 20.dp)
                        Text(
                            text = "$keyCount ${if (keyCount == 1) "Key" else "Keys"}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = SkyCeruleanOnSoft
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            WaterRippleProgressBar(
                progress = progress,
                fillColor = SproutEmerald,
                secondaryFillColor = PondLilyBright,
                trackColor = if (isDark) MaterialTheme.colorScheme.surfaceVariant else Color(0xFFE9E2D0),
                height = 11.dp
            )
        }
    }
}

@Composable
private fun StampSourceSegmentedBar(
    selectedSource: StampSource?,
    allOwned: Int,
    allTotal: Int,
    achievementOwned: Int,
    achievementTotal: Int,
    encounterOwned: Int,
    encounterTotal: Int,
    onSelect: (StampSource?) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            data class SourceTab(
                val source: StampSource?,
                val label: String,
                val countLabel: String,
                val accent: Color,
                val tag: String
            )
            val tabs = listOf(
                SourceTab(null, "All", "$allOwned/$allTotal", SproutEmerald, "stamp_source_filter_all"),
                SourceTab(StampSource.ACHIEVEMENT, "Achievements", "$achievementOwned/$achievementTotal", SunnyAmber, "stamp_source_filter_achievement"),
                SourceTab(StampSource.ENCOUNTER, "Encounters", "$encounterOwned/$encounterTotal", SkyCerulean, "stamp_source_filter_encounter")
            )
            tabs.forEach { tab ->
                val isSelected = selectedSource == tab.source
                Surface(
                    onClick = { onSelect(tab.source) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) tab.accent else Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag(tab.tag)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    ) {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = tab.countLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White.copy(alpha = 0.92f) else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StampSetCompletionBonusStrip(
    ownedStampIds: Set<String>,
    claimedSetBonusRarities: Set<String>,
    onInspectBonus: (StampSetBonusDefinition) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AmphibianSectionHeader(
            title = "Set Completion Bonuses",
            accent = FrogGold
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(StampSetBonusEngine.allDefinitions, key = { it.rarity.name }) { def ->
                val (owned, total) = StampSetBonusEngine.setProgress(def.rarity, ownedStampIds)
                val isCompleted = owned >= total || def.rarity.name in claimedSetBonusRarities
                Surface(
                    onClick = { if (isCompleted) onInspectBonus(def) },
                    enabled = isCompleted,
                    shape = RoundedCornerShape(18.dp),
                    color = if (isCompleted) Color(def.rarity.badgeBgHex) else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = if (isCompleted) 2.dp else 1.2.dp,
                        color = if (isCompleted) FrogGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier.testTag("set_bonus_card_${def.rarity.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            StampSetMedallionArtwork(
                                rarity = def.rarity,
                                size = 40.dp
                            )
                            if (isCompleted) {
                                Surface(
                                    shape = CircleShape,
                                    color = SproutEmerald,
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .size(16.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = "${def.badgeTitle} earned",
                                            tint = Color.White,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                            }
                        }
                        Column {
                            Text(
                                text = "${def.rarity.label} Set ($owned/$total)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isCompleted) Color(def.rarity.badgeTextHex) else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isCompleted) {
                                    "${def.badgeTitle} • Earned!"
                                } else {
                                    "+${def.bonusStars} ★ & ${def.exclusiveAccessoryName}"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isCompleted) InkMuted else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RarityFilterPill(
    label: String,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) accentColor else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.3.dp, if (selected) accentColor else MaterialTheme.colorScheme.outline),
        modifier = Modifier.minimumInteractiveComponentSize()
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun StampAlbumSlotCard(
    stamp: FrogStamp,
    collected: Boolean,
    duplicateCount: Int,
    achievementProgress: AchievementProgress?,
    onClick: () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val isAchievement = stamp.source == StampSource.ACHIEVEMENT
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = when {
            collected && isDark -> MaterialTheme.colorScheme.surface
            collected -> PondParchment
            isDark -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            else -> Color(0xFFF3F6F2)
        },
        border = BorderStroke(
            width = if (collected && stamp.rarity == StampRarity.MYTHIC) 2.dp else 1.2.dp,
            color = if (collected) {
                Color(stamp.rarity.borderHex).copy(alpha = 0.72f)
            } else if (isAchievement) {
                SunnyAmber.copy(alpha = 0.55f)
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
            }
        ),
        shadowElevation = if (collected) 3.dp else 0.dp,
        modifier = Modifier.testTag("stamp_slot_${stamp.id}")
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .lilyPadCornerWatermark(
                        tint = Color(stamp.rarity.borderHex),
                        alpha = if (collected) 0.075f else 0.03f,
                        topRight = true,
                        scaleFraction = 0.42f
                    )
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(contentAlignment = Alignment.Center) {
                    FrogStampArtwork(
                        stamp = stamp,
                        collected = collected,
                        duplicateCount = duplicateCount,
                        size = 86.dp,
                        animateEffects = collected
                    )
                    if (!collected) {
                        Surface(
                            shape = CircleShape,
                            color = if (isAchievement) Color(0xDD9A5B00) else Color(0xCC1E293B),
                            modifier = Modifier.size(28.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isAchievement) Icons.Filled.EmojiEvents else Icons.Filled.Lock,
                                    contentDescription = if (isAchievement) "Locked Achievement Stamp" else "Locked Encounter Stamp",
                                    tint = Color.White,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = when {
                        collected -> stamp.name
                        achievementProgress != null -> achievementProgress.achievement.title
                        else -> "Chests • Slot • Pads"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (collected) {
                        if (isDark) MaterialTheme.colorScheme.onSurface else InkCharcoal
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                if (!collected && achievementProgress != null) {
                    Spacer(modifier = Modifier.height(3.dp))
                    LinearProgressIndicator(
                        progress = { achievementProgress.fraction },
                        color = SunnyAmber,
                        trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(50))
                    )
                }
            }

            // Compact source emblem pill in top-right corner
            Surface(
                shape = CircleShape,
                color = if (isAchievement) SunnyAmberSoft else Color(0xFFE0F4FC),
                border = BorderStroke(1.dp, if (isAchievement) FrogGold else SkyCerulean.copy(alpha = 0.7f)),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(5.dp)
                    .size(20.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isAchievement) Icons.Filled.EmojiEvents else Icons.Filled.Explore,
                        contentDescription = stamp.source.label,
                        tint = if (isAchievement) SunnyAmberOnSoft else SkyCeruleanOnSoft,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StampDetailOverlay(
    stamp: FrogStamp,
    record: CollectedStampEntity?,
    achievementProgress: AchievementProgress?,
    onPlayCroak: () -> Unit,
    onDismiss: () -> Unit
) {
    val isCollected = record != null
    val rarityColor = Color(stamp.rarity.borderHex)
    val rarityBg = Color(stamp.rarity.badgeBgHex)
    val rarityText = Color(stamp.rarity.badgeTextHex)
    val croakProfile = remember(stamp.id) { FrogCroakSynthesizer.profileFor(stamp.id) }
    var croakTrigger by remember { mutableIntStateOf(0) }
    val rippleProgress = remember { Animatable(0f) }

    LaunchedEffect(croakTrigger) {
        if (croakTrigger > 0) {
            rippleProgress.snapTo(0f)
            rippleProgress.animateTo(1f, tween(780, easing = FastOutSlowInEasing))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A2418).copy(alpha = 0.74f))
            .clickable(onClick = onDismiss)
            .safeDrawingPadding()
            .testTag("stamp_detail_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 390.dp)
                .padding(horizontal = 22.dp)
                .clickable(enabled = false) {},
            shape = RoundedCornerShape(30.dp),
            colors = CardDefaults.cardColors(containerColor = PondParchment),
            border = BorderStroke(3.dp, if (isCollected) rarityColor else Color(0xFFB5C7BA)),
            elevation = CardDefaults.cardElevation(defaultElevation = 14.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .lilyPadCornerWatermark(
                        tint = if (isCollected) rarityColor else SproutEmerald,
                        alpha = 0.065f,
                        topRight = true,
                        scaleFraction = 0.30f
                    )
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(shape = RoundedCornerShape(50), color = rarityBg) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (isCollected) Icons.Filled.AutoAwesome else Icons.Filled.Lock,
                                contentDescription = null,
                                tint = rarityText,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "${stamp.rarity.label.uppercase()} • #${stamp.number}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = rarityText
                            )
                        }
                    }

                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close stamp details",
                            tint = InkCharcoal
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Interactive Stamp Portrait with Concentric Soundboard Pond Ripples!
                Box(
                    modifier = Modifier
                        .size(176.dp)
                        .clickable(enabled = isCollected) {
                            croakTrigger++
                            onPlayCroak()
                        }
                        .testTag("stamp_detail_artwork_croak"),
                    contentAlignment = Alignment.Center
                ) {
                    if (isCollected && croakTrigger > 0 && rippleProgress.value < 0.99f) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val center = Offset(size.width * 0.5f, size.height * 0.5f)
                            val maxR = size.minDimension * 0.50f
                            val p = rippleProgress.value
                            CROAK_RIPPLE_DELAYS.forEach { delayFrac ->
                                val localP = ((p - delayFrac) / (1f - delayFrac)).coerceIn(0f, 1f)
                                if (localP > 0f) {
                                    drawCircle(
                                        color = rarityColor.copy(alpha = (1f - localP) * 0.72f),
                                        radius = maxR * (0.45f + localP * 0.55f),
                                        center = center,
                                        style = Stroke((4f * (1f - localP * 0.5f)).dp.toPx())
                                    )
                                }
                            }
                        }
                    }
                    FrogStampArtwork(
                        stamp = stamp,
                        collected = isCollected,
                        duplicateCount = record?.count ?: 0,
                        size = 152.dp,
                        animateEffects = isCollected
                    )
                }

                if (isCollected) {
                    Surface(
                        onClick = {
                            croakTrigger++
                            onPlayCroak()
                        },
                        shape = RoundedCornerShape(50),
                        color = rarityBg,
                        border = BorderStroke(1.5.dp, rarityColor),
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .testTag("stamp_croak_soundboard_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Play amphibian call",
                                tint = rarityText,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Hear Call: \"${croakProfile.callText}\"",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = rarityText
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (isCollected) {
                    Text(
                        text = stamp.name,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = InkCharcoal,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = stamp.scientificName,
                        style = MaterialTheme.typography.bodySmall,
                        fontStyle = FontStyle.Italic,
                        color = InkMuted,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(shape = RoundedCornerShape(50), color = rarityBg) {
                            Text(
                                text = stamp.amphibianGroup,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = rarityText,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Surface(shape = RoundedCornerShape(50), color = Color(0xFFE7F5EC)) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Filled.Public, contentDescription = null, tint = SproutEmerald, modifier = Modifier.size(14.dp))
                                Text(
                                    text = stamp.habitat,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0A5C34),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    if (record != null && record.count >= 2) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(shape = RoundedCornerShape(50), color = Color(0xFFFFF2D4)) {
                            Text(
                                text = "★ Shiny Foil ×${record.count}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF7A4A00),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    LilyPadDivider(
                        color = Color(0xFFDCE6D8),
                        emblemColor = rarityColor.copy(alpha = 0.65f)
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
                            modifier = Modifier.padding(14.dp)
                        )
                    }

                    if (achievementProgress != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        AchievementRequirementCard(
                            progress = achievementProgress,
                            isUnlocked = true
                        )
                    }
                } else if (achievementProgress != null) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SunnyAmberSoft,
                        border = BorderStroke(1.2.dp, FrogGold)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = null,
                                tint = SunnyAmberOnSoft,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "ACHIEVEMENT STAMP",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = SunnyAmberOnSoft
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = achievementProgress.achievement.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = InkCharcoal,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    AchievementRequirementCard(
                        progress = achievementProgress,
                        isUnlocked = false
                    )
                } else {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFFE0F4FC),
                        border = BorderStroke(1.2.dp, SkyCerulean)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Explore,
                                contentDescription = null,
                                tint = SkyCeruleanOnSoft,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "ENCOUNTER STAMP",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = SkyCeruleanOnSoft
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Undiscovered ${stamp.rarity.label} Amphibian",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = InkCharcoal,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Found in: Royal Chest • Slot Machine • Frog Hop • Lucky Lily Pads • Tadpole Wheel • Seasonal Surprises • Daily Bonus • Birthday Balloons",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("stamp_detail_drop_source_hint")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFE0F4FC),
                        border = BorderStroke(1.dp, SkyCerulean.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = "Best odds: Tadpole Wheel & Frog Hop Step 3!",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = SkyCeruleanOnSoft,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = if (isCollected) rarityColor else SproutEmerald),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text("Close", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun AchievementRequirementCard(
    progress: AchievementProgress,
    isUnlocked: Boolean
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isUnlocked) Color(0xFFFFF8E1) else Color(0xFFFFFBF0),
        border = BorderStroke(1.4.dp, if (isUnlocked) FrogGold else SunnyAmber.copy(alpha = 0.65f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("stamp_detail_achievement_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (isUnlocked) Icons.Filled.CheckCircle else Icons.Filled.EmojiEvents,
                        contentDescription = null,
                        tint = if (isUnlocked) SproutEmerald else SunnyAmberOnSoft,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (isUnlocked) "Earned: ${progress.achievement.title}" else "How to Unlock",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = InkCharcoal
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isUnlocked) Color(0xFFE5F6EC) else SunnyAmberSoft
                ) {
                    Text(
                        text = if (isUnlocked) "Completed ✓" else "+${AccessoryCatalog.STARS_PER_ACHIEVEMENT} ★ + Stamp",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isUnlocked) Color(0xFF0A5C34) else SunnyAmberOnSoft,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = progress.achievement.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = InkMuted
            )

            WaterRippleProgressBar(
                progress = progress.fraction,
                fillColor = if (isUnlocked) SproutEmerald else SunnyAmber,
                secondaryFillColor = if (isUnlocked) PondLilyBright else FrogGold,
                trackColor = Color(0xFFEBE2CE),
                height = 8.dp,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = progress.progressLabel,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (isUnlocked) SproutEmerald else SunnyAmberOnSoft
            )
        }
    }
}
