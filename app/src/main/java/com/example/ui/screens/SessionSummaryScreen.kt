package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ChildProfileEntity
import com.example.data.local.parsedEquippedAccessories
import com.example.data.local.resolvedFrogAppearance
import com.example.domain.curriculum.Subject
import com.example.domain.engine.AdaptiveEngine
import com.example.ui.components.FrogTrophyBadgeThumbnail
import com.example.ui.components.ProfileAvatar
import com.example.ui.theme.BerryPlum
import com.example.ui.theme.GentleCoral
import com.example.ui.theme.SproutEmerald
import com.example.ui.theme.SunnyAmber
import com.example.ui.viewmodel.CategoryDiffUi
import com.example.ui.viewmodel.SessionSummaryUiState
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun SessionSummaryScreen(
    profile: ChildProfileEntity,
    summary: SessionSummaryUiState,
    onPlayAgain: () -> Unit,
    onBackHome: () -> Unit
) {
    BackHandler(onBack = onBackHome)

    val accuracyPct = if (summary.questionsCount > 0) {
        ((summary.correctCount.toDouble() / summary.questionsCount) * 100.0).roundToInt()
    } else 0
    val ageDeltaMonths = summary.endMathsAgeMonths - summary.startMathsAgeMonths

    val bgBrush = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
            MaterialTheme.colorScheme.background
        )
    )

    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                shadowElevation = 6.dp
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
                .background(bgBrush)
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
                            .padding(top = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        ProfileAvatar(
                            appearance = profile.resolvedFrogAppearance(),
                            equippedAccessories = profile.parsedEquippedAccessories(),
                            size = 94.dp,
                            animateIdle = true
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.summary_title),
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onBackground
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
                        val starCount = when {
                            accuracyPct >= 85 -> 3
                            accuracyPct >= 60 -> 2
                            else -> 1
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            for (i in 1..3) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = null,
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

                // Maths Age Card with delta
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val isEnglish = summary.subject == Subject.ENGLISH
                            Column {
                                Text(
                                    text = if (isEnglish) "Current English Age" else "Current Maths Age",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isEnglish) BerryPlum else MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = AdaptiveEngine.formatMathsAge(summary.endMathsAgeMonths),
                                    style = MaterialTheme.typography.headlineLarge
                                )
                            }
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
                    }
                }

                // Frog achievements unlocked in this session
                if (summary.achievementsEarned.isNotEmpty()) {
                    item {
                        Text(
                            text = "New Frog Trophies Earned",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(summary.achievementsEarned, key = { it.id }) { ach ->
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.tertiaryContainer,
                                    border = BorderStroke(1.2.dp, SunnyAmber.copy(alpha = 0.65f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        FrogTrophyBadgeThumbnail(size = 30.dp)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = ach.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onTertiaryContainer
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Category Progress Diffs (can go up or down!)
                item {
                    Text(
                        text = "Lily Pad Progress This Session",
                        style = MaterialTheme.typography.titleLarge
                    )
                }

                items(summary.categoryDiffs, key = { it.categoryId }) { diff ->
                    CategoryDiffCard(diff = diff)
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
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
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
            LinearProgressIndicator(
                progress = { (diff.endScore / 100.0).toFloat().coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(50)),
                color = if (isNegative) GentleCoral else SproutEmerald,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }
    }
}
