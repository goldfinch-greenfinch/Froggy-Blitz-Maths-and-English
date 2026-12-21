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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ChildProfileEntity
import com.example.data.local.frogLearningAgeMonths
import com.example.data.local.parsedEquippedAccessories
import com.example.data.local.resolvedFrogAppearance
import com.example.domain.curriculum.Subject
import com.example.domain.engine.AdaptiveEngine
import com.example.domain.gamification.FrogBirthdayEngine
import com.example.domain.gamification.FrogStampCatalog
import com.example.ui.components.AmphibianPondBackdrop
import com.example.ui.components.AmphibianSectionHeader
import com.example.ui.components.FrogStampArtwork
import com.example.ui.components.LilyPadStagePodium
import com.example.ui.components.ProfileAvatar
import com.example.ui.components.WaterRippleProgressBar
import com.example.ui.components.lilyPadCornerWatermark
import com.example.ui.theme.BerryPlum
import com.example.ui.theme.GentleCoral
import com.example.ui.theme.PondLilyBright
import com.example.ui.theme.SkyCerulean
import com.example.ui.theme.SproutEmerald
import com.example.ui.theme.SunnyAmber
import com.example.ui.viewmodel.CategoryDiffUi
import com.example.ui.viewmodel.SessionLootItem
import com.example.ui.viewmodel.SessionSummaryUiState
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun SessionSummaryScreen(
    profile: ChildProfileEntity,
    summary: SessionSummaryUiState,
    onFrogHopSound: () -> Unit = {},
    onPlayAgain: () -> Unit,
    onBackHome: () -> Unit
) {
    BackHandler(onBack = onBackHome)

    val accuracyPct = if (summary.questionsCount > 0) {
        ((summary.correctCount.toDouble() / summary.questionsCount) * 100.0).roundToInt()
    } else 0
    val ageDeltaMonths = summary.endMathsAgeMonths - summary.startMathsAgeMonths

    AmphibianPondBackdrop(
        accentTint = SunnyAmber,
        warmHighlight = true
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                    shadowElevation = 8.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = onBackHome,
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("summary_home_button"),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Icon(Icons.Filled.Home, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.summary_done))
                        }
                        Button(
                            onClick = onPlayAgain,
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("summary_play_again_button"),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Icon(Icons.Filled.Replay, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.summary_play_again))
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 600.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 42.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            val frogAppearance = remember(profile.avatarKey, profile.equippedSkinId) {
                                profile.resolvedFrogAppearance()
                            }
                            val equippedAccessories = remember(profile.equippedAccessories) {
                                profile.parsedEquippedAccessories()
                            }
                            Box(
                                contentAlignment = Alignment.BottomCenter,
                                modifier = Modifier.size(width = 160.dp, height = 114.dp)
                            ) {
                                LilyPadStagePodium(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(54.dp),
                                    padColor = PondLilyBright,
                                    rippleColor = SkyCerulean,
                                    animate = true
                                )
                                Box(
                                    modifier = Modifier
                                        .padding(bottom = 14.dp)
                                        .clickable(onClick = onFrogHopSound)
                                ) {
                                    ProfileAvatar(
                                        appearance = frogAppearance,
                                        equippedAccessories = equippedAccessories,
                                        size = 94.dp,
                                        animateIdle = true
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.summary_title),
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Level ${profile.levelsCompleted + 1} / ${com.example.domain.gamification.PondCollectibleCatalog.MAX_PET_UNLOCK_LEVEL}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        if (summary.starsEarnedInSession > 0) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                border = BorderStroke(1.5.dp, SunnyAmber)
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
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "+${summary.starsEarnedInSession} Stars Earned!",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        val starCount = summary.earnedStarsRibbon
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.testTag("summary_star_ribbon")
                        ) {
                            for (i in 1..3) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = if (i <= starCount) "Earned star $i of 3" else "Unfilled star $i of 3",
                                    tint = if (i <= starCount) SunnyAmber else MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }
                    }
                }

                // Core Session Highlights
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SummaryStatTile(
                            label = "Answered",
                            value = "${summary.questionsCount}",
                            modifier = Modifier.weight(1f)
                        )
                        SummaryStatTile(
                            label = "Accuracy",
                            value = "$accuracyPct%",
                            modifier = Modifier.weight(1f)
                        )
                        SummaryStatTile(
                            label = "Best Streak",
                            value = "${summary.bestStreak}",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Daily Mini-Goal Pill (Item 21)
                if (summary.dailyGoalTarget > 0) {
                    item {
                        val goalDone = summary.dailyGoalJustCompleted || summary.dailyGoalAnsweredToday >= summary.dailyGoalTarget
                        val progressFrac = (summary.dailyGoalAnsweredToday.toFloat() / summary.dailyGoalTarget.toFloat()).coerceIn(0f, 1f)
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (goalDone) Color(0xFFE7F8EE) else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.4.dp,
                                if (goalDone) SproutEmerald else SkyCerulean.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("summary_daily_mini_goal_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (goalDone) Icons.Filled.CheckCircle else Icons.Filled.Flag,
                                        contentDescription = "Daily mini goal",
                                        tint = if (goalDone) SproutEmerald else SkyCerulean,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = when {
                                            summary.dailyGoalJustCompleted -> "Daily Goal Complete! +10 ★ & 1 Key"
                                            goalDone -> "Daily Goal Completed Today! (${summary.dailyGoalAnsweredToday}/${summary.dailyGoalTarget})"
                                            else -> "Daily Goal: ${summary.dailyGoalAnsweredToday}/${summary.dailyGoalTarget} questions today"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (goalDone) Color(0xFF0A5C34) else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { progressFrac },
                                    color = if (goalDone) SproutEmerald else SkyCerulean,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                )
                            }
                        }
                    }
                }

                // Found This Session Loot Strip (Item 19)
                if (summary.sessionLoot.isNotEmpty()) {
                    item {
                        AmphibianSectionHeader(
                            title = "Found This Session",
                            accent = SkyCerulean
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.testTag("summary_loot_strip")
                        ) {
                            items(summary.sessionLoot.size) { index ->
                                val loot = summary.sessionLoot[index]
                                val accent = when (loot) {
                                    is SessionLootItem.StampLoot -> SunnyAmber
                                    is SessionLootItem.PetLoot -> SkyCerulean
                                    is SessionLootItem.FoodLoot -> SproutEmerald
                                    is SessionLootItem.GearLoot -> BerryPlum
                                    is SessionLootItem.BiomeLoot -> SkyCerulean
                                    is SessionLootItem.SkinLoot -> BerryPlum
                                    is SessionLootItem.TraitLoot -> SproutEmerald
                                    is SessionLootItem.BonusStarsLoot -> SunnyAmber
                                }
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.3.dp, accent.copy(alpha = 0.65f)),
                                    shadowElevation = 2.dp
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (loot is SessionLootItem.BonusStarsLoot) Icons.Filled.Star else Icons.Filled.CardGiftcard,
                                            contentDescription = null,
                                            tint = accent,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Column {
                                            Text(
                                                text = loot.label,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = loot.subtitle,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Frog Learning Age Card with delta & Birthday countdown
                item {
                    val isEnglish = summary.subject == Subject.ENGLISH
                    val subjectAccent = if (isEnglish) BerryPlum else SproutEmerald
                    val overallFrogAgeMonths = profile.frogLearningAgeMonths()
                    val nextBirthday = AdaptiveEngine.nextBirthdayYear(overallFrogAgeMonths)
                    val monthsToBirthday = AdaptiveEngine.monthsUntilNextBirthday(overallFrogAgeMonths)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.5.dp, subjectAccent.copy(alpha = 0.45f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .lilyPadCornerWatermark(tint = subjectAccent, alpha = 0.065f, topRight = true, scaleFraction = 0.44f)
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isEnglish) "${profile.name}'s Frog English Age" else "${profile.name}'s Frog Maths Age",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isEnglish) BerryPlum else MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = AdaptiveEngine.formatMathsAge(summary.endMathsAgeMonths),
                                        style = MaterialTheme.typography.headlineLarge
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                if (ageDeltaMonths != 0) {
                                    val up = ageDeltaMonths > 0
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (up) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = if (up) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown,
                                                contentDescription = null,
                                                tint = if (up) SproutEmerald else GentleCoral,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "${if (up) "+" else ""}$ageDeltaMonths mos",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (up) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer
                                            )
                                        }
                                    }
                                } else {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        Text(
                                            text = "Steady",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFFFFF0F6),
                                border = BorderStroke(1.dp, Color(0xFFFF5E8E).copy(alpha = 0.45f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Cake,
                                        contentDescription = "Frog Learning Age",
                                        tint = Color(0xFFD81B60),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = if (summary.celebratedBirthdayAges.isNotEmpty()) {
                                            val latest = summary.celebratedBirthdayAges.max()
                                            "Celebrated ${FrogBirthdayEngine.ordinalAge(latest)} Frog Birthday today! Overall Frog Age: ${AdaptiveEngine.formatMathsAgeShort(overallFrogAgeMonths)}"
                                        } else if (nextBirthday != null) {
                                            "Frog Learning Age: ${AdaptiveEngine.formatMathsAgeShort(overallFrogAgeMonths)} • $monthsToBirthday mo to ${FrogBirthdayEngine.ordinalAge(nextBirthday)} Birthday!"
                                        } else {
                                            "Frog Learning Age: ${AdaptiveEngine.formatMathsAgeShort(overallFrogAgeMonths)} • Age 11+ Legend!"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF9B1145)
                                    )
                                }
                            }
                        }
                    }
                }

                // Achievement Stamps unlocked in this session
                if (summary.achievementsEarned.isNotEmpty()) {
                    item {
                        AmphibianSectionHeader(
                            title = "New Achievement Stamps Earned",
                            accent = SunnyAmber
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(summary.achievementsEarned, key = { it.id }) { ach ->
                                val stamp = FrogStampCatalog.byId(ach.stampId)
                                val borderColor = stamp?.let { Color(it.rarity.borderHex) } ?: SunnyAmber
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.tertiaryContainer,
                                    border = BorderStroke(1.4.dp, borderColor.copy(alpha = 0.75f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (stamp != null) {
                                            FrogStampArtwork(
                                                stamp = stamp,
                                                collected = true,
                                                duplicateCount = 1,
                                                size = 44.dp,
                                                animateEffects = false
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = ach.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = MaterialTheme.colorScheme.onTertiaryContainer
                                            )
                                            if (stamp != null) {
                                                Text(
                                                    text = "${stamp.name} • +5 ★",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Category Progress Diffs (can go up or down!)
                item {
                    AmphibianSectionHeader(
                        title = "Lily Pad Progress This Session",
                        accent = if (summary.subject == Subject.ENGLISH) BerryPlum else SproutEmerald
                    )
                }

                items(summary.categoryDiffs, key = { it.categoryId }) { diff ->
                    CategoryDiffCard(diff = diff)
                }
            }
        }
    }
    }
}

@Composable
private fun SummaryStatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .lilyPadCornerWatermark(tint = SproutEmerald, alpha = 0.055f, topRight = true, scaleFraction = 0.42f)
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
            Text(text = label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun CategoryDiffCard(diff: CategoryDiffUi) {
    val isPositive = diff.scoreDelta >= 0.05
    val isNegative = diff.scoreDelta <= -0.05
    val deltaColor = when {
        isPositive -> SproutEmerald
        isNegative -> GentleCoral
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val deltaPrefix = when {
        isPositive -> "+"
        isNegative -> "−"
        else -> ""
    }
    val deltaText = "$deltaPrefix${abs(diff.scoreDelta).roundToInt()} pts"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("diff_card_${diff.categoryId}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = diff.title, style = MaterialTheme.typography.titleMedium)
                    val levelNote = if (diff.startLevel != diff.endLevel) {
                        "Level ${diff.startLevel} → Level ${diff.endLevel}  •  ${diff.correctCount}/${diff.questionsAnswered} right"
                    } else {
                        "Level ${diff.endLevel}  •  ${diff.correctCount}/${diff.questionsAnswered} right"
                    }
                    Text(
                        text = levelNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(50),
                    color = deltaColor.copy(alpha = 0.14f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isPositive || isNegative) {
                            Icon(
                                imageVector = if (isPositive) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown,
                                contentDescription = null,
                                tint = deltaColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        Text(
                            text = deltaText,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = deltaColor
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            WaterRippleProgressBar(
                progress = (diff.endScore / 100.0).toFloat().coerceIn(0f, 1f),
                fillColor = if (isNegative) GentleCoral else SproutEmerald,
                secondaryFillColor = if (isNegative) SunnyAmber else PondLilyBright,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                height = 10.dp
            )
        }
    }
}
