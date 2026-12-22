package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.AttemptLogEntity
import com.example.data.local.CategoryProgressEntity
import com.example.data.local.ChildProfileEntity
import com.example.data.local.MiniGameStatEntity
import com.example.data.local.SessionRecordEntity
import com.example.data.local.UnlockedAchievementEntity
import com.example.data.local.frogLearningAgeMonths
import com.example.data.local.parsedEquippedAccessories
import com.example.data.local.resolvedFrogAppearance
import com.example.domain.gamification.FrogBirthdayEngine
import com.example.domain.gamification.FrogStampCatalog
import com.example.domain.gamification.MiniGameId
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.domain.curriculum.CurriculumRegistry
import com.example.domain.curriculum.MathCategory
import com.example.domain.curriculum.Subject
import com.example.domain.engine.AdaptiveEngine
import com.example.ui.components.AmphibianPondBackdrop
import com.example.ui.components.AmphibianSectionHeader
import com.example.ui.components.LilyPadDivider
import com.example.ui.components.ProfileAvatar
import com.example.ui.components.WaterRippleProgressBar
import com.example.ui.components.lilyPadCornerWatermark
import com.example.ui.theme.BerryPlum
import com.example.ui.theme.BerryPlumSoft
import com.example.ui.theme.FrogGold
import com.example.ui.theme.GentleCoral
import com.example.ui.theme.PondLilyBright
import com.example.ui.theme.SkyCerulean
import com.example.ui.theme.SproutEmerald
import com.example.ui.theme.SproutEmeraldSoft
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.SunnyAmberOnSoft
import com.example.ui.theme.SunnyAmberSoft
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    profile: ChildProfileEntity,
    progressList: List<CategoryProgressEntity>,
    achievements: List<UnlockedAchievementEntity>,
    recentSessions: List<SessionRecordEntity>,
    drillDownAttempts: List<AttemptLogEntity>,
    miniGameStats: List<MiniGameStatEntity> = emptyList(),
    collectedStampsCount: Int = 0,
    onOpenStampBook: (() -> Unit)? = null,
    onSelectCategoryForDrillDown: (String?) -> Unit,
    onStartFocusedTopic: ((Subject, String) -> Unit)? = null,
    onTapSound: () -> Unit = {},
    onTabSwitchSound: () -> Unit = {},
    onBackSound: () -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedSubject by remember { mutableStateOf(Subject.MATHS) }
    var selectedCategory by remember { mutableStateOf<MathCategory?>(null) }
    val progressById = remember(progressList) { progressList.associateBy { it.categoryId } }
    val unlockedAchievementIds = remember(achievements) {
        val validIds = CurriculumRegistry.achievements.map { it.id }.toSet()
        achievements.map { it.achievementId }.filter { it in validIds }.toSet()
    }

    val subjectCategories = remember(selectedSubject) {
        CurriculumRegistry.categoriesFor(selectedSubject).sortedBy { it.curriculumOrder }
    }
    val subjectProgress = remember(progressList, selectedSubject) {
        progressList.filter { CurriculumRegistry.subjectOfCategory(it.categoryId) == selectedSubject }
    }
    val subjectAnswered = remember(subjectProgress) { subjectProgress.sumOf { it.questionsAnswered } }
    val subjectCorrect = remember(subjectProgress) { subjectProgress.sumOf { it.correctCount } }
    val subjectAccuracy = if (subjectAnswered > 0) {
        ((subjectCorrect.toDouble() / subjectAnswered) * 100.0).roundToInt()
    } else 0
    val masteredCount = remember(subjectProgress) { subjectProgress.count { it.isMastered } }
    val frogAppearance = remember(profile.avatarKey, profile.equippedSkinId) { profile.resolvedFrogAppearance() }
    val equippedAccessories = remember(profile.equippedAccessories) { profile.parsedEquippedAccessories() }
    val completedSessions = remember(recentSessions, selectedSubject) {
        recentSessions.filter { it.questionsCount > 0 && it.resolvedSubject() == selectedSubject }
    }

    AmphibianPondBackdrop(
        accentTint = if (selectedSubject == Subject.ENGLISH) BerryPlum else SproutEmerald
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ProfileAvatar(
                                appearance = frogAppearance,
                                equippedAccessories = equippedAccessories,
                                size = 38.dp,
                                borderWidth = 2.dp
                            )
                            Text(
                                text = stringResource(R.string.stats_title),
                                style = MaterialTheme.typography.titleLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("stats_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    },
                    actions = {
                        Spacer(modifier = Modifier.width(152.dp))
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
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
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Overall Frog Learning Age & Birthday Milestones Card
                item {
                    FrogLearningAgeBirthdayCard(profile = profile)
                }

                // Subject Switcher: Maths | English
                item {
                    SubjectStatsSegmentedBar(
                        selected = selectedSubject,
                        onSelect = {
                            if (selectedSubject != it) onTabSwitchSound()
                            selectedSubject = it
                        }
                    )
                }

                // Hero Subject Age & Composite Score Card
                item {
                    SubjectAgeHeroCard(
                        profile = profile,
                        subject = selectedSubject,
                        subjectAnswered = subjectAnswered,
                        subjectAccuracy = subjectAccuracy,
                        masteredCount = masteredCount,
                        totalCategories = subjectCategories.size
                    )
                }

                // Unified Stamp Book & Achievements Summary Card (replaces old separate Frog Trophies shelf!)
                item {
                    val totalStamps = FrogStampCatalog.all.size
                    val totalAch = CurriculumRegistry.achievements.size
                    val effectiveStamps = maxOf(collectedStampsCount, unlockedAchievementIds.size)
                    Card(
                        onClick = { onOpenStampBook?.invoke() },
                        enabled = onOpenStampBook != null,
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.6.dp, FrogGold.copy(alpha = 0.65f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("stats_stamp_achievements_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .lilyPadCornerWatermark(tint = SunnyAmber, alpha = 0.08f, topRight = true, scaleFraction = 0.42f)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = SunnyAmberSoft,
                                    border = BorderStroke(1.4.dp, FrogGold),
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.Book,
                                            contentDescription = "Stamp Book & Achievements",
                                            tint = SunnyAmberOnSoft,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Stamp Book & Achievements",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "$effectiveStamps/$totalStamps stamps • ${unlockedAchievementIds.size}/$totalAch achievements earned",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (onOpenStampBook != null) {
                                    Surface(
                                        shape = CircleShape,
                                        color = SunnyAmberSoft,
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                                contentDescription = "Open Stamp Book",
                                                tint = SunnyAmberOnSoft,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            WaterRippleProgressBar(
                                progress = if (totalStamps > 0) effectiveStamps.toFloat() / totalStamps else 0f,
                                fillColor = SunnyAmber,
                                secondaryFillColor = FrogGold,
                                height = 9.dp,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // Pond Mini-Game High Scores Grid (all 4 interactive amphibian mini-games)
                item {
                    MiniGameHighScoresSection(miniGameStats = miniGameStats)
                }

                // Recent Sessions History for selected subject
                if (completedSessions.isNotEmpty()) {
                    item {
                        AmphibianSectionHeader(
                            title = "Recent ${selectedSubject.displayName} Sessions",
                            accent = if (selectedSubject == Subject.ENGLISH) BerryPlum else SproutEmerald
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        val dateFmt = remember { SimpleDateFormat("d MMM, HH:mm", Locale.UK) }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(completedSessions.take(10), key = { it.id }) { session ->
                                val acc = if (session.questionsCount > 0) {
                                    ((session.correctCount.toDouble() / session.questionsCount) * 100.0).roundToInt()
                                } else 0
                                val ageDelta = session.endMathsAgeMonths - session.startMathsAgeMonths
                                Card(
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier.width(164.dp)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = dateFmt.format(Date(session.endedAt)),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "${session.correctCount}/${session.questionsCount} right ($acc%)",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Streak ${session.bestStreak}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            if (ageDelta != 0) {
                                                Text(
                                                    text = "${if (ageDelta > 0) "+" else ""}${ageDelta}m",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = if (ageDelta > 0) SproutEmerald else GentleCoral
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // All UK Curriculum Categories Map for selected subject
                item {
                    AmphibianSectionHeader(
                        title = "${selectedSubject.displayName} Lily Pads (${subjectCategories.size})",
                        subtitle = "Tap any lily pad to see your levels and speed!",
                        accent = if (selectedSubject == Subject.ENGLISH) BerryPlum else SproutEmerald
                    )
                }

                items(
                    items = subjectCategories,
                    key = { it.id }
                ) { category ->
                    val progress = progressById[category.id]
                    CategoryOverviewCard(
                        category = category,
                        progress = progress,
                        onClick = {
                            onTapSound()
                            selectedCategory = category
                            onSelectCategoryForDrillDown(category.id)
                        }
                    )
                }

            }
        }
    }
    }

    selectedCategory?.let { cat ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = {
                onBackSound()
                selectedCategory = null
                onSelectCategoryForDrillDown(null)
            },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            CategoryDrillDownSheet(
                category = cat,
                progress = progressById[cat.id],
                progressById = progressById,
                attempts = drillDownAttempts,
                onPractiseThisPad = onStartFocusedTopic?.let { starter ->
                    {
                        onTapSound()
                        selectedCategory = null
                        onSelectCategoryForDrillDown(null)
                        starter(cat.subject, cat.id)
                    }
                }
            )
        }
    }
}

@Composable
private fun SubjectStatsSegmentedBar(
    selected: Subject,
    onSelect: (Subject) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                Triple(Subject.MATHS, Icons.Filled.Calculate, SproutEmerald),
                Triple(Subject.ENGLISH, Icons.Filled.MenuBook, BerryPlum)
            ).forEach { (subject, icon, accent) ->
                val isSelected = selected == subject
                Surface(
                    onClick = { onSelect(subject) },
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) accent else Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("stats_tab_${subject.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = subject.displayName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SubjectAgeHeroCard(
    profile: ChildProfileEntity,
    subject: Subject,
    subjectAnswered: Int,
    subjectAccuracy: Int,
    masteredCount: Int,
    totalCategories: Int
) {
    val isEnglish = subject == Subject.ENGLISH
    val accent = if (isEnglish) BerryPlum else SproutEmerald
    val badgeBg = if (isEnglish) BerryPlumSoft else SproutEmeraldSoft
    val compositeScore = if (isEnglish) profile.englishCompositeScore else profile.compositeScore
    val ageMonths = if (isEnglish) profile.englishAgeMonths else profile.mathsAgeMonths
    val compositePct = compositeScore.roundToInt().coerceIn(0, 100)
    val growthTitle = if (isEnglish) {
        when {
            compositePct >= 80 -> "Golden Quill Word Master"
            compositePct >= 60 -> "Storybook Champion Frog"
            compositePct >= 38 -> "Leaping Word Wizard"
            compositePct >= 18 -> "Phonics Pondlet"
            else -> "Curious Little Reader"
        }
    } else {
        when {
            compositePct >= 80 -> "Golden Crown Frog Master"
            compositePct >= 60 -> "Pond Champion Frog"
            compositePct >= 38 -> "Leaping Tree Frog"
            compositePct >= 18 -> "Hopping Pondlet"
            else -> "Curious Little Tadpole"
        }
    }

    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.6.dp, accent.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(
                    id = if (isEnglish) R.drawable.img_english_lotus_art_1797429543688 else R.drawable.img_maths_lily_art_1797429543426
                ),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .alpha(if (isDark) 0.14f else 0.16f)
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.84f),
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
                            )
                        )
                    )
            )

            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = badgeBg
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isEnglish) Icons.Filled.MenuBook else Icons.Filled.Spa,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = growthTitle,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = accent
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (isEnglish) "Frog English Age" else "Frog Maths Age",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = AdaptiveEngine.formatMathsAge(ageMonths),
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.testTag(if (isEnglish) "stats_english_age_text" else "stats_maths_age_text")
                        )
                    }

                    // Composite Mastery Ring with subtle luminous halo
                    Box(
                        modifier = Modifier.size(88.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val trackColor = MaterialTheme.colorScheme.surfaceVariant
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawCircle(
                                color = accent.copy(alpha = 0.10f),
                                radius = size.minDimension * 0.46f
                            )
                            drawArc(
                                color = trackColor,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(11.dp.toPx(), cap = StrokeCap.Round)
                            )
                            drawArc(
                                brush = Brush.sweepGradient(
                                    colors = listOf(accent, if (isEnglish) SkyCerulean else PondLilyBright, accent)
                                ),
                                startAngle = -90f,
                                sweepAngle = (compositePct / 100f) * 360f,
                                useCenter = false,
                                style = Stroke(11.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$compositePct%",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(text = "Score", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    QuickKpi("Solved", "$subjectAnswered")
                    QuickKpi("Accuracy", "$subjectAccuracy%")
                    QuickKpi("Best Streak", "${profile.bestStreak}")
                    QuickKpi("Mastered", "$masteredCount/$totalCategories")
                }
            }
        }
    }
}

@Composable
private fun FrogLearningAgeBirthdayCard(profile: ChildProfileEntity) {
    val frogAgeMonths = profile.frogLearningAgeMonths()
    val nextBirthday = AdaptiveEngine.nextBirthdayYear(frogAgeMonths)
    val monthsLeft = AdaptiveEngine.monthsUntilNextBirthday(frogAgeMonths)
    val progress = AdaptiveEngine.birthdayProgressFraction(frogAgeMonths)
    val frogAgeYears = AdaptiveEngine.frogAgeYears(frogAgeMonths)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("stats_frog_learning_age_card"),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.8.dp, Color(0xFFFF5E8E).copy(alpha = 0.50f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Cake,
                            contentDescription = "Frog Learning Age",
                            tint = Color(0xFFE03E78),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${profile.name}'s Learning Age",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFD81B60)
                        )
                    }
                    Text(
                        text = AdaptiveEngine.formatMathsAge(frogAgeMonths),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.testTag("stats_frog_learning_age_text")
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = SunnyAmberSoft,
                    border = BorderStroke(1.dp, SunnyAmber.copy(alpha = 0.7f))
                ) {
                    Text(
                        text = if (nextBirthday != null) {
                            "$monthsLeft mo to ${FrogBirthdayEngine.ordinalAge(nextBirthday)} B-Day!"
                        } else {
                            "Age 11+ Legend!"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = SunnyAmberOnSoft,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            WaterRippleProgressBar(
                progress = progress,
                fillColor = Color(0xFFE03E78),
                secondaryFillColor = SunnyAmber,
                height = 10.dp,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "Every new year awards +${FrogBirthdayEngine.BIRTHDAY_BONUS_STARS} ★ + a Birthday Balloon Pop free gift!",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Birthday Year Milestone Badges (Age 5..11)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FrogBirthdayEngine.BIRTHDAY_YEARS.forEach { year ->
                    val reached = year <= maxOf(profile.highestBirthdayAgeCelebrated, frogAgeYears)
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = if (reached) SunnyAmberSoft else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        border = BorderStroke(
                            width = 1.2.dp,
                            color = if (reached) SunnyAmber else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (reached) "🎂" else "🔒",
                                style = MaterialTheme.typography.labelSmall
                            )
                            Text(
                                text = "${year}y",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (reached) SunnyAmberOnSoft else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickKpi(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun CategoryOverviewCard(
    category: MathCategory,
    progress: CategoryProgressEntity?,
    onClick: () -> Unit
) {
    val score = progress?.masteryScore ?: 0.0
    val level = progress?.currentLevel ?: 1
    val unlocked = progress?.isUnlocked == true
    val mastered = progress?.isMastered == true

    val (stageLabel, accent) = when {
        !unlocked -> "Up Next" to MaterialTheme.colorScheme.onSurfaceVariant
        mastered -> "Mastered!" to SunnyAmber
        score >= 60.0 -> "Confident" to SproutEmerald
        score >= 25.0 -> "Growing" to SkyCerulean
        else -> "Exploring" to BerryPlum
    }

    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("stats_category_${category.id}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (unlocked) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        border = BorderStroke(1.2.dp, if (mastered) SunnyAmber.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .lilyPadCornerWatermark(
                    tint = accent,
                    alpha = if (unlocked) 0.06f else 0.025f,
                    topRight = true,
                    scaleFraction = 0.42f
                )
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${category.curriculumOrder}. ${category.title}",
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "${category.keyStageLabel} • Level $level: ${category.levelTitles.getOrElse(level - 1) { "" }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(50),
                    color = accent.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = stageLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WaterRippleProgressBar(
                    progress = (score / 100.0).toFloat().coerceIn(0f, 1f),
                    fillColor = accent,
                    secondaryFillColor = accent.copy(alpha = 0.70f),
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    height = 10.dp,
                    modifier = Modifier.weight(1f)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    for (s in 1..5) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = if (unlocked && s <= level && score >= (s - 1) * 20.0 + 4.0) SunnyAmber else MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryDrillDownSheet(
    category: MathCategory,
    progress: CategoryProgressEntity?,
    progressById: Map<String, CategoryProgressEntity>,
    attempts: List<AttemptLogEntity>,
    onPractiseThisPad: (() -> Unit)? = null
) {
    val score = (progress?.masteryScore ?: 0.0).roundToInt()
    val level = progress?.currentLevel ?: 1
    val unlocked = progress?.isUnlocked == true
    val answered = progress?.questionsAnswered ?: 0
    val correct = progress?.correctCount ?: 0
    val accuracy = if (answered > 0) ((correct.toDouble() / answered) * 100.0).roundToInt() else 0
    val avgSec = if (progress != null && progress.avgFluencyMs > 0.0) {
        String.format(Locale.UK, "%.1fs", progress.avgFluencyMs / 1000.0)
    } else "—"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(bottom = 32.dp)
    ) {
        Text(text = category.title, style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = category.description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (!unlocked && category.prerequisites.isNotEmpty()) {
            Spacer(modifier = Modifier.height(14.dp))
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Builds on these skills first:",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    category.prerequisites.forEach { prereq ->
                        val prereqCat = CurriculumRegistry.getCategory(prereq.categoryId)
                        val prereqProgress = progressById[prereq.categoryId]
                        val met = prereqProgress != null &&
                            prereqProgress.isUnlocked &&
                            (prereqProgress.currentLevel >= prereq.minLevel ||
                                prereqProgress.masteryScore >= (prereq.minLevel - 1) * 20.0)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (met) Icons.Filled.CheckCircle else Icons.Filled.Lock,
                                contentDescription = null,
                                tint = if (met) SproutEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${prereqCat.title} — Level ${prereq.minLevel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (met) SproutEmerald else MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            QuickKpi("Mastery", "$score%")
            QuickKpi("Accuracy", "$accuracy%")
            QuickKpi("Avg Speed", avgSec)
            QuickKpi("Practised", "$answered")
        }

        Spacer(modifier = Modifier.height(14.dp))
        LilyPadDivider()
        Spacer(modifier = Modifier.height(14.dp))

        // 5-Level Ladder
        Text(text = "Skill Levels", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        category.levelTitles.forEachIndexed { idx, lvlTitle ->
            val lvlNum = idx + 1
            val reached = level > lvlNum || (progress?.isMastered == true)
            val isCurrent = level == lvlNum && progress?.isUnlocked == true
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = when {
                        reached -> SproutEmerald
                        isCurrent -> SkyCerulean
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    },
                    modifier = Modifier.size(28.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (reached) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        } else {
                            Text(
                                text = "$lvlNum",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isCurrent) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = lvlTitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
                if (isCurrent) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = "Current",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }

        // Recent Attempt Trend Visual
        if (attempts.isNotEmpty()) {
            Spacer(modifier = Modifier.height(18.dp))
            Text(text = "Recent Answers", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            val chronological = attempts.reversed()
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    val count = chronological.size
                    val stepX = if (count > 1) size.width / (count - 1) else 0f
                    val midY = size.height / 2f
                    drawLine(
                        color = Color.Gray.copy(alpha = 0.25f),
                        start = Offset(0f, midY),
                        end = Offset(size.width, midY),
                        strokeWidth = 2f
                    )
                    val pts = chronological.mapIndexed { i, att ->
                        val x = if (count == 1) size.width / 2f else i * stepX
                        val normDelta = (att.masteryDelta / 12.0).coerceIn(-1.0, 1.0).toFloat()
                        val y = midY - normDelta * (size.height * 0.38f)
                        Offset(x, y) to att.isCorrect
                    }
                    for (i in 0 until pts.size - 1) {
                        drawLine(
                            color = SkyCerulean.copy(alpha = 0.5f),
                            start = pts[i].first,
                            end = pts[i + 1].first,
                            strokeWidth = 4f,
                            cap = StrokeCap.Round
                        )
                    }
                    pts.forEach { (pt, ok) ->
                        drawCircle(
                            color = if (ok) SproutEmerald else GentleCoral,
                            radius = 8f,
                            center = pt
                        )
                    }
                }
            }
        }

        if (unlocked && onPractiseThisPad != null) {
            Spacer(modifier = Modifier.height(18.dp))
            androidx.compose.material3.Button(
                onClick = onPractiseThisPad,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("stats_practise_focused_topic_button")
            ) {
                Text(
                    text = "Practise This Pad",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun MiniGameHighScoresSection(
    miniGameStats: List<MiniGameStatEntity>
) {
    val statsById = remember(miniGameStats) {
        miniGameStats.associateBy { it.gameId }
    }
    val games = MiniGameId.entries

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("stats_mini_game_high_scores_section")
    ) {
        AmphibianSectionHeader(
            title = stringResource(R.string.stats_mini_games_title),
            subtitle = stringResource(R.string.stats_mini_games_subtitle),
            accent = SkyCerulean
        )
        Spacer(modifier = Modifier.height(10.dp))

        games.chunked(2).forEachIndexed { rowIndex, rowGames ->
            if (rowIndex > 0) {
                Spacer(modifier = Modifier.height(10.dp))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowGames.forEach { game ->
                    MiniGameHighScoreCard(
                        game = game,
                        stat = statsById[game.id],
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniGameHighScoreCard(
    game: MiniGameId,
    stat: MiniGameStatEntity?,
    modifier: Modifier = Modifier
) {
    val accent = Color(game.accentHex)
    val softBg = Color(game.softBgHex)
    val onSoft = Color(game.onSoftTextHex)
    val played = (stat?.totalPlays ?: 0) > 0
    val icon = when (game) {
        MiniGameId.FLY_FRENZY -> Icons.Filled.BugReport
        MiniGameId.FROGSPAWN_DEFENCE -> Icons.Filled.Shield
        MiniGameId.TADPOLE_DASH -> Icons.Filled.Waves
        MiniGameId.CROAK_CHORUS -> Icons.Filled.MusicNote
        MiniGameId.LILY_PAD_LEAP -> Icons.AutoMirrored.Filled.TrendingUp
        MiniGameId.PEBBLE_SKIM -> Icons.Filled.RadioButtonChecked
        MiniGameId.FIREFLY_CONNECT -> Icons.Filled.AutoAwesome
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, if (played) accent.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        elevation = CardDefaults.cardElevation(defaultElevation = if (played) 2.dp else 0.dp),
        modifier = modifier.testTag("stats_mini_game_card_${game.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = softBg,
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = game.displayName,
                            tint = onSoft,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Text(
                    text = game.shortTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (played && stat != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = softBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = null,
                                tint = onSoft,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Best",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = onSoft
                            )
                        }
                        Text(
                            text = game.formatScore(stat.highScore),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = onSoft,
                            modifier = Modifier.testTag("stats_mini_game_best_${game.id}")
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Top: ${game.formatDetail(stat.bestDetailValue)}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Last: ${game.formatScore(stat.lastScore)} • ${stat.totalPlays} ${if (stat.totalPlays == 1) "play" else "plays"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.stats_mini_games_unplayed),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Find in pond encounters!",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

