package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PeopleOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.CategoryProgressEntity
import com.example.data.local.ChildProfileEntity
import com.example.data.local.hasUnlockedWardrobe
import com.example.data.local.parsedEquippedAccessories
import com.example.data.local.parsedOwnedAccessories
import com.example.domain.curriculum.CurriculumRegistry
import com.example.domain.engine.AdaptiveEngine
import com.example.domain.frog.AccessoryCatalog
import com.example.domain.frog.FrogAppearance
import com.example.ui.components.ProfileAvatar
import com.example.ui.theme.FrogGold

import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.MenuBook
import com.example.domain.curriculum.Subject
import com.example.domain.gamification.FrogStampCatalog
import com.example.ui.theme.BerryPlum
import com.example.ui.theme.BerryPlumSoft
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.InkMuted
import com.example.ui.theme.SkyCerulean
import com.example.ui.theme.SkyCeruleanSoft
import com.example.ui.theme.SproutEmerald
import com.example.ui.theme.SproutEmeraldSoft
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.SunnyAmberOnSoft
import com.example.ui.theme.SunnyAmberSoft

import androidx.compose.material.icons.filled.Pets
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.data.local.parsedEquippedCritterIds
import com.example.data.local.resolvedEquippedBiome
import com.example.data.local.resolvedFrogAppearance
import com.example.domain.gamification.PondCollectibleCatalog
import com.example.ui.components.PondBiomeBackdrop
import com.example.ui.components.PondCollectionDrawer
import com.example.ui.components.PondCritterCompanionsCanvas

@Composable
fun HomeScreen(
    profile: ChildProfileEntity,
    progressList: List<CategoryProgressEntity>,
    achievementCount: Int,
    stampCount: Int = 0,
    unlockedCollectibleIds: Set<String> = emptySet(),
    onStartMaths: () -> Unit,
    onStartEnglish: () -> Unit,
    onOpenStampBook: () -> Unit = {},
    onOpenStats: () -> Unit,
    onOpenWardrobe: () -> Unit,
    onEditFrog: () -> Unit,
    onSwitchProfile: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleCritter: (String) -> Unit = {},
    onSelectBiome: (String) -> Unit = {},
    onSelectSkin: (String?) -> Unit = {},
    onOpenDevSampler: (() -> Unit)? = null
) {
    BackHandler(onBack = onSwitchProfile)

    var showPondCollectionDrawer by remember { mutableStateOf(false) }

    val mathsMasteredCount = remember(progressList) {
        progressList.count { it.isMastered && CurriculumRegistry.subjectOfCategory(it.categoryId) == Subject.MATHS }
    }
    val englishMasteredCount = remember(progressList) {
        progressList.count { it.isMastered && CurriculumRegistry.subjectOfCategory(it.categoryId) == Subject.ENGLISH }
    }
    val baseAppearance = remember(profile.avatarKey) { FrogAppearance.fromKey(profile.avatarKey) }
    val appearance = remember(profile.avatarKey, profile.equippedSkinId) { profile.resolvedFrogAppearance() }
    val equipped = remember(profile.equippedAccessories) { profile.parsedEquippedAccessories() }
    val ownedCount = remember(profile.ownedAccessoryIds) { profile.parsedOwnedAccessories().size }
    val equippedBiome = remember(profile.equippedBiomeId) { profile.resolvedEquippedBiome() }
    val equippedCritterIds = remember(profile.equippedCritterIds) { profile.parsedEquippedCritterIds() }
    val equippedCritters = remember(equippedCritterIds) {
        equippedCritterIds.mapNotNull { PondCollectibleCatalog.critterById(it) }
    }
    val headerTextColor = if (equippedBiome.isDarkBackdrop) Color(0xFFF0FDF9) else InkCharcoal
    val headerSubtextColor = if (equippedBiome.isDarkBackdrop) Color(0xFFB7E4DC) else InkMuted
    val wardrobeUnlocked = profile.hasUnlockedWardrobe()
    val levelsUntilShop = AccessoryCatalog.LEVELS_PER_SHOP_OFFER -
        (profile.levelsCompleted % AccessoryCatalog.LEVELS_PER_SHOP_OFFER)

    Scaffold(containerColor = Color.Transparent) { innerPadding ->
        PondBiomeBackdrop(
            biome = equippedBiome,
            isPracticeMode = false,
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter
            ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top utility controls grouped on the left so Top-Right Star HUD stays completely clear
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 136.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = onSwitchProfile,
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.testTag("switch_profile_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PeopleOutline,
                                contentDescription = stringResource(R.string.home_switch_profile),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Frogs",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        IconButton(
                            onClick = onToggleSound,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("sound_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (profile.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                                contentDescription = if (profile.soundEnabled) "Mute sound effects" else "Enable sound effects",
                                tint = if (profile.soundEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (onOpenDevSampler != null) {
                        Surface(
                            onClick = onOpenDevSampler,
                            shape = RoundedCornerShape(50),
                            color = SunnyAmberSoft,
                            border = BorderStroke(1.2.dp, SunnyAmber),
                            modifier = Modifier.testTag("home_dev_qa_entry_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.BugReport,
                                    contentDescription = stringResource(R.string.dev_sampler_title),
                                    tint = SunnyAmberOnSoft,
                                    modifier = Modifier.size(17.dp)
                                )
                                Text(
                                    text = stringResource(R.string.dev_sampler_button),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = SunnyAmberOnSoft
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Interactive Modular Frog Character + Animated Equipped Pond Critters!
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(142.dp),
                    contentAlignment = Alignment.Center
                ) {
                    PondCritterCompanionsCanvas(
                        equippedCritters = equippedCritters,
                        modifier = Modifier.fillMaxSize()
                    )
                    ProfileAvatar(
                        appearance = appearance,
                        equippedAccessories = equipped,
                        size = 118.dp,
                        borderColor = MaterialTheme.colorScheme.surface,
                        borderWidth = 5.dp,
                        animateIdle = true,
                        modifier = Modifier
                            .testTag("home_frog_avatar")
                            .clickable(onClick = onEditFrog)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = onEditFrog,
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.testTag("home_edit_frog_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "Customise frog",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Edit Frog",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    Surface(
                        onClick = { showPondCollectionDrawer = true },
                        shape = RoundedCornerShape(50),
                        color = Color(0xFFDDF4FC),
                        border = BorderStroke(1.2.dp, SkyCerulean),
                        modifier = Modifier.testTag("home_pond_pets_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Pets,
                                contentDescription = "Open Pets & Pond",
                                tint = Color(0xFF035388),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Pets & Pond",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF035388)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.tertiaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Storefront,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Shop in $levelsUntilShop",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Hi, ${profile.name}!",
                    style = MaterialTheme.typography.displaySmall,
                    color = headerTextColor,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "${equippedBiome.name} • Level ${profile.levelsCompleted + 1}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = headerSubtextColor,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Two distinct clickable Game Launch Cards: Maths Blitz & English Blitz!
                SubjectGameLaunchCard(
                    title = "Maths Blitz",
                    subtitle = "Numbers, shapes, times tables & SATs",
                    ageLabel = stringResource(R.string.home_maths_age),
                    ageValue = AdaptiveEngine.formatMathsAge(profile.mathsAgeMonths),
                    masteredText = "$mathsMasteredCount/${CurriculumRegistry.categories.size} mastered",
                    accentColor = SproutEmerald,
                    softTint = SproutEmeraldSoft,
                    icon = Icons.Filled.Calculate,
                    ageTestTag = "home_maths_age_text",
                    cardTestTag = "start_maths_button",
                    onPlay = onStartMaths
                )

                Spacer(modifier = Modifier.height(12.dp))

                SubjectGameLaunchCard(
                    title = "English Blitz",
                    subtitle = "Phonics, spelling, grammar & reading",
                    ageLabel = stringResource(R.string.home_english_age),
                    ageValue = AdaptiveEngine.formatMathsAge(profile.englishAgeMonths),
                    masteredText = "$englishMasteredCount/${CurriculumRegistry.englishCategories.size} mastered",
                    accentColor = BerryPlum,
                    softTint = BerryPlumSoft,
                    icon = Icons.Filled.MenuBook,
                    ageTestTag = "home_english_age_text",
                    cardTestTag = "start_english_button",
                    onPlay = onStartEnglish
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Frog Stamp Book Banner Card
                Card(
                    onClick = onOpenStampBook,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_stamp_book_button"),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF3)),
                    border = BorderStroke(1.6.dp, SunnyAmber.copy(alpha = 0.7f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(15.dp),
                                color = SunnyAmberSoft,
                                border = BorderStroke(1.2.dp, FrogGold),
                                modifier = Modifier.size(46.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Book,
                                        contentDescription = stringResource(R.string.home_stamp_book),
                                        tint = SunnyAmberOnSoft,
                                        modifier = Modifier.size(25.dp)
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = "Frog Stamp Book",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "$stampCount/${FrogStampCatalog.all.size} rare & real frogs collected",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (profile.keys > 0) SkyCeruleanSoft else SunnyAmberSoft
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Key,
                                    contentDescription = null,
                                    tint = if (profile.keys > 0) SkyCerulean else SunnyAmberOnSoft,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "${profile.keys}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (profile.keys > 0) SkyCerulean else SunnyAmberOnSoft
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Shared Frog Profile Highlights strip
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp, horizontal = 10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        MiniStatBadge(
                            icon = Icons.Filled.LocalFireDepartment,
                            tint = MaterialTheme.colorScheme.tertiary,
                            value = "${profile.bestStreak}",
                            label = "Hop Streak"
                        )
                        MiniStatBadge(
                            icon = Icons.Filled.EmojiEvents,
                            tint = MaterialTheme.colorScheme.secondary,
                            value = "$achievementCount",
                            label = "Trophies"
                        )
                        MiniStatBadge(
                            icon = Icons.Filled.Spa,
                            tint = MaterialTheme.colorScheme.primary,
                            value = "${mathsMasteredCount + englishMasteredCount}/${CurriculumRegistry.allCategories.size}",
                            label = "Total Pads"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Secondary Row: Frog Wardrobe (once unlocked!) & My Pond Stats
                if (wardrobeUnlocked) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onOpenWardrobe,
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .testTag("open_wardrobe_button"),
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                            ),
                            border = BorderStroke(1.6.dp, FrogGold)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Checkroom,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Equip ($ownedCount)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        OutlinedButton(
                            onClick = onOpenStats,
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .testTag("open_stats_button"),
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(2.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f))
                        ) {
                            Icon(
                                imageVector = Icons.Filled.BarChart,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Pond Stats",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                } else {
                    OutlinedButton(
                        onClick = onOpenStats,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("open_stats_button"),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(2.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f))
                    ) {
                        Icon(
                            imageVector = Icons.Filled.BarChart,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.home_stats),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("wardrobe_locked_hint")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Buy your first item in the Pond Shop (every 10 levels) to unlock Equip!",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
        }

        if (showPondCollectionDrawer) {
            PondCollectionDrawer(
                unlockedCollectibleIds = unlockedCollectibleIds,
                equippedCritterIds = equippedCritterIds,
                equippedBiomeId = equippedBiome.id,
                equippedSkinId = profile.equippedSkinId.ifBlank { null },
                baseFrogAppearance = baseAppearance,
                equippedAccessories = equipped,
                levelsCompleted = profile.levelsCompleted,
                onToggleCritter = onToggleCritter,
                onSelectBiome = onSelectBiome,
                onSelectSkin = onSelectSkin,
                onDismiss = { showPondCollectionDrawer = false }
            )
        }
    }
}

@Composable
private fun SubjectGameLaunchCard(
    title: String,
    subtitle: String,
    ageLabel: String,
    ageValue: String,
    masteredText: String,
    accentColor: Color,
    softTint: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    ageTestTag: String,
    cardTestTag: String,
    onPlay: () -> Unit
) {
    Card(
        onClick = onPlay,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(cardTestTag),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(2.dp, accentColor.copy(alpha = 0.55f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            softTint.copy(alpha = 0.60f),
                            MaterialTheme.colorScheme.surface
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = accentColor,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = CircleShape,
                    color = accentColor,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = "Start $title",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = ageLabel.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = accentColor
                    )
                    Text(
                        text = ageValue,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.testTag(ageTestTag)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = softTint
                ) {
                    Text(
                        text = masteredText,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniStatBadge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    value: String,
    label: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            shape = CircleShape,
            color = tint.copy(alpha = 0.14f),
            modifier = Modifier.size(38.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = value, style = MaterialTheme.typography.titleMedium)
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
