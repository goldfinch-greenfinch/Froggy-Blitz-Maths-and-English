package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PeopleOutline
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.VoiceOverOff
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.CategoryProgressEntity
import com.example.data.local.ChildProfileEntity
import com.example.data.local.frogLearningAgeMonths
import com.example.data.local.parsedEquippedAccessories
import com.example.data.local.parsedEquippedCritterIds
import com.example.data.local.parsedOwnedAccessories
import com.example.data.local.resolvedActiveBiome
import com.example.data.local.resolvedFrogAppearance
import com.example.domain.curriculum.CurriculumRegistry
import com.example.domain.curriculum.Subject
import com.example.domain.gamification.FrogBirthdayEngine
import com.example.domain.engine.AdaptiveEngine
import com.example.domain.frog.AccessoryCatalog
import com.example.domain.frog.FrogAppearance
import com.example.domain.frog.FrogAppearanceUnlocks
import com.example.domain.gamification.DailyBonusClaimOutcome
import com.example.domain.gamification.DailyBonusEngine
import com.example.domain.gamification.DailyBonusStatus
import com.example.domain.gamification.DailyMiniGoalEngine
import com.example.domain.gamification.FrogStampCatalog
import com.example.domain.gamification.PetCareEngine
import com.example.domain.gamification.PetCareSnapshot
import com.example.domain.gamification.PondCollectibleCatalog
import com.example.domain.gamification.SeasonalCalendar
import com.example.domain.gamification.SeasonalEvent
import com.example.ui.components.DailyBonusModal
import com.example.ui.components.LilyPadStagePodium
import com.example.ui.components.LocalTopRightHudWidth
import com.example.ui.components.PondBiomeBackdrop
import com.example.ui.components.PondCollectionDrawer
import com.example.ui.components.PondCritterCompanionsCanvas
import com.example.ui.components.ProfileAvatar
import com.example.ui.components.WaterRippleProgressBar
import com.example.ui.theme.BerryPlum
import com.example.ui.theme.BerryPlumSoft
import com.example.ui.theme.FrogGold
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.InkMuted
import com.example.ui.theme.PondLilyBright
import com.example.ui.theme.SkyCerulean
import com.example.ui.theme.SkyCeruleanOnSoft
import com.example.ui.theme.SkyCeruleanSoft
import com.example.ui.theme.SproutEmerald
import com.example.ui.theme.SproutEmeraldSoft
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.SunnyAmberOnSoft
import com.example.ui.theme.SunnyAmberSoft

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    profile: ChildProfileEntity,
    progressList: List<CategoryProgressEntity>,
    achievementCount: Int,
    stampCount: Int = 0,
    unlockedCollectibleIds: Set<String> = emptySet(),
    petCareById: Map<String, PetCareSnapshot> = emptyMap(),
    activeSeason: SeasonalEvent = SeasonalCalendar.currentSeason(),
    dailyBonusStatus: DailyBonusStatus = DailyBonusEngine.evaluateStatus(
        dailyBonusStreak = profile.dailyBonusStreak,
        lastDailyBonusDate = profile.lastDailyBonusDate,
        totalDailyBonusesClaimed = profile.totalDailyBonusesClaimed
    ),
    dailyBonusClaimOutcome: DailyBonusClaimOutcome? = null,
    onClaimDailyBonus: () -> Unit = {},
    onDismissDailyBonusOutcome: () -> Unit = {},
    onOpenDailyReward: (() -> Unit)? = null,
    onStartMaths: () -> Unit,
    onStartEnglish: () -> Unit,
    onOpenStampBook: () -> Unit = {},
    onOpenStats: () -> Unit,
    onOpenWardrobe: () -> Unit,
    onEditFrog: () -> Unit,
    onOpenPetDetail: (String) -> Unit = {},
    onSwitchProfile: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleTts: () -> Unit = {},
    onToggleCritter: (String) -> Unit = {},
    onSelectBiome: (String) -> Unit = {},
    onSelectSkin: (String?) -> Unit = {},
    onPondSplashSound: () -> Unit = {},
    onTapSound: () -> Unit = {},
    onTabSwitchSound: () -> Unit = {},
    onLockedBumpSound: () -> Unit = {},
    onBackSound: () -> Unit = {},
    onOpenDevSampler: (() -> Unit)? = null
) {
    BackHandler(onBack = onSwitchProfile)

    var showPondCollectionDrawer by remember { mutableStateOf(false) }
    var showDailyBonusModal by remember { mutableStateOf(false) }

    val openPondDirectly: () -> Unit = {
        onPondSplashSound()
        showPondCollectionDrawer = true
    }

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
    val equippedBiome = remember(profile.equippedBiomeId, activeSeason) {
        profile.resolvedActiveBiome(activeSeason)
    }
    val equippedCritterIds = remember(profile.equippedCritterIds) { profile.parsedEquippedCritterIds() }
    val equippedCritters = remember(equippedCritterIds) {
        equippedCritterIds.mapNotNull { PondCollectibleCatalog.critterById(it) }
    }
    val unlockedPondCount = remember(unlockedCollectibleIds) {
        (unlockedCollectibleIds + PondCollectibleCatalog.DEFAULT_BIOME_ID).size
    }
    val unlockedLooksCount = remember(profile.levelsCompleted) {
        FrogAppearanceUnlocks.unlockedTraitCount(profile.levelsCompleted)
    }

    val isDarkSurface = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val headerTextColor = if (equippedBiome.isDarkBackdrop) Color(0xFFF0FDF9) else InkCharcoal
    val headerSubtextColor = if (equippedBiome.isDarkBackdrop) Color(0xFFB7E4DC) else InkMuted
    val wardrobeUnlocked = ownedCount > 0
    val anyPetNeedsCare = remember(unlockedCollectibleIds, equippedCritterIds, petCareById) {
        val idsToCheck = (equippedCritterIds + unlockedCollectibleIds).filter { PondCollectibleCatalog.critterById(it) != null }.distinct()
        idsToCheck.any { id ->
            val snap = petCareById[id] ?: return@any false
            PetCareEngine.withTimeDrift(snap).needsCare
        }
    }
    val dailyMiniGoal = remember(profile.dailyGoalDate, profile.dailyGoalCount, profile.dailyGoalClaimedDate) {
        DailyMiniGoalEngine.evaluateStatus(
            dailyGoalDate = profile.dailyGoalDate,
            dailyGoalCount = profile.dailyGoalCount,
            dailyGoalClaimedDate = profile.dailyGoalClaimedDate
        )
    }
    val topRightHudClearance = LocalTopRightHudWidth.current.takeIf { it > 0.dp } ?: 168.dp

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
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Zone 1: Minimal Top Utility Bar (Top-Right kept clear for Level, Star & Key HUD)
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = topRightHudClearance),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            onClick = onSwitchProfile,
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .align(Alignment.CenterVertically)
                                .minimumInteractiveComponentSize()
                                .testTag("switch_profile_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PeopleOutline,
                                    contentDescription = stringResource(R.string.home_switch_profile),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(19.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Frogs",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                            shadowElevation = 2.dp,
                            modifier = Modifier.align(Alignment.CenterVertically)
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

                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                            shadowElevation = 2.dp,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        ) {
                            IconButton(
                                onClick = onToggleTts,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("home_tts_toggle_button")
                            ) {
                                Icon(
                                    imageVector = if (profile.ttsEnabled) Icons.Filled.RecordVoiceOver else Icons.Filled.VoiceOverOff,
                                    contentDescription = if (profile.ttsEnabled) "Mute read-aloud voice" else "Enable read-aloud voice",
                                    tint = if (profile.ttsEnabled) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (onOpenDevSampler != null) {
                            Surface(
                                onClick = onOpenDevSampler,
                                shape = RoundedCornerShape(50),
                                color = SunnyAmberSoft,
                                border = BorderStroke(1.2.dp, SunnyAmber),
                                shadowElevation = 2.dp,
                                modifier = Modifier
                                    .align(Alignment.CenterVertically)
                                    .minimumInteractiveComponentSize()
                                    .testTag("home_dev_qa_entry_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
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
                                        color = SunnyAmberOnSoft,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    // Zone 2: Calm Hero Frog Stage with free-roaming interactive Pond Pets & clickable Lily Pad -> Pond shortcut!
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(148.dp)
                            .testTag("home_pond_stage"),
                        contentAlignment = Alignment.Center
                    ) {
                        PondCritterCompanionsCanvas(
                            equippedCritters = equippedCritters,
                            petCareById = petCareById,
                            onPetClick = { critter -> onOpenPetDetail(critter.id) },
                            modifier = Modifier.fillMaxSize()
                        )
                        // Clicking the lily pad goes straight to the Pond!
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .minimumInteractiveComponentSize()
                                .width(196.dp)
                                .height(56.dp)
                                .clip(RoundedCornerShape(50))
                                .testTag("home_lily_pad_pond_button")
                                .clickable(onClick = openPondDirectly),
                            contentAlignment = Alignment.Center
                        ) {
                            LilyPadStagePodium(
                                modifier = Modifier
                                    .width(184.dp)
                                    .height(48.dp),
                                padColor = PondLilyBright,
                                rippleColor = Color(equippedBiome.accentHex),
                                animate = true
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                                border = BorderStroke(1.dp, SproutEmerald.copy(alpha = 0.6f)),
                                shadowElevation = 1.dp,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 2.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Pets,
                                        contentDescription = stringResource(R.string.home_lily_pad_pond_cd),
                                        tint = SproutEmerald,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.home_lily_pad_pond_hint),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                        ProfileAvatar(
                            appearance = appearance,
                            equippedAccessories = equipped,
                            size = 102.dp,
                            borderColor = if (equippedBiome.isDarkBackdrop) Color(0xFF72EFDD) else Color.White,
                            borderWidth = 4.dp,
                            animateIdle = true,
                            modifier = Modifier
                                .padding(bottom = 18.dp)
                                .clip(CircleShape)
                                .testTag("home_frog_avatar")
                                .clickable(onClick = onEditFrog)
                        )
                    }

                    if (activeSeason.isActiveHoliday) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(
                            onClick = openPondDirectly,
                            shape = RoundedCornerShape(50),
                            color = Color(activeSeason.badgeBgHex),
                            border = BorderStroke(1.2.dp, Color(activeSeason.badgeBorderHex)),
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("home_seasonal_badge")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color(activeSeason.badgeTextHex),
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = activeSeason.greeting,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(activeSeason.badgeTextHex)
                                )
                            }
                        }
                    }

                    if (equippedCritters.isNotEmpty()) {
                        Text(
                            text = "Tap a roaming pet to care for it, or tap the lily pad for the Pond!",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = headerSubtextColor,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .testTag("home_pond_pet_tap_hint")
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Hi, ${profile.name}!",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = headerTextColor,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "Level ${profile.levelsCompleted + 1} / ${PondCollectibleCatalog.MAX_PET_UNLOCK_LEVEL}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = headerSubtextColor,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("home_level_subtitle")
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Frog Learning Age & Next Birthday Countdown Pill
                    val frogAgeMonths = profile.frogLearningAgeMonths()
                    val nextBirthday = AdaptiveEngine.nextBirthdayYear(frogAgeMonths)
                    val monthsToBirthday = AdaptiveEngine.monthsUntilNextBirthday(frogAgeMonths)
                    val birthdayProgress = AdaptiveEngine.birthdayProgressFraction(frogAgeMonths)
                    Surface(
                        onClick = onOpenStats,
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                        border = BorderStroke(1.3.dp, SunnyAmber.copy(alpha = 0.72f)),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_frog_learning_age_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Cake,
                                        contentDescription = stringResource(R.string.home_frog_learning_age),
                                        tint = Color(0xFFE03E78),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Frog Learning Age: ${AdaptiveEngine.formatMathsAgeShort(frogAgeMonths)}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.testTag("home_frog_learning_age_text")
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = SunnyAmberSoft
                                ) {
                                    Text(
                                        text = if (nextBirthday != null) {
                                            stringResource(
                                                R.string.home_next_birthday_countdown,
                                                monthsToBirthday,
                                                FrogBirthdayEngine.ordinalAge(nextBirthday)
                                            )
                                        } else {
                                            stringResource(R.string.home_max_birthday_reached)
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = SunnyAmberOnSoft,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            WaterRippleProgressBar(
                                progress = birthdayProgress,
                                fillColor = Color(0xFFE03E78),
                                secondaryFillColor = SunnyAmber,
                                height = 8.dp,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Compact Action Pills Row: Daily Mini-Goal, Customise Frog, Daily Bonus Streak
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (dailyMiniGoal.isComplete) SproutEmeraldSoft else MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                            border = BorderStroke(
                                width = if (dailyMiniGoal.isComplete) 1.5.dp else 1.2.dp,
                                color = if (dailyMiniGoal.isComplete) SproutEmerald else SkyCerulean.copy(alpha = 0.65f)
                            ),
                            shadowElevation = 1.dp,
                            modifier = Modifier.testTag("home_daily_mini_goal_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = if (dailyMiniGoal.isComplete) Icons.Filled.CheckCircle else Icons.Filled.Flag,
                                    contentDescription = "Daily mini goal",
                                    tint = if (dailyMiniGoal.isComplete) SproutEmerald else SkyCerulean,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = if (dailyMiniGoal.isComplete) {
                                        "Goal Done! ✓"
                                    } else {
                                        "${dailyMiniGoal.answeredToday}/${dailyMiniGoal.targetQuestions} today • +${DailyMiniGoalEngine.REWARD_STARS}★ & 1 Key"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (dailyMiniGoal.isComplete) Color(0xFF0A5C34) else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Surface(
                            onClick = onEditFrog,
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                            border = BorderStroke(1.2.dp, SproutEmerald.copy(alpha = 0.55f)),
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("home_edit_frog_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = "Customise frog",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "Customise • $unlockedLooksCount/${FrogAppearanceUnlocks.totalTraitCount}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Surface(
                            onClick = {
                                onTapSound()
                                if (onOpenDailyReward != null) {
                                    onOpenDailyReward()
                                } else {
                                    showDailyBonusModal = true
                                }
                            },
                            shape = RoundedCornerShape(50),
                            color = if (dailyBonusStatus.canClaimToday) {
                                Color(0xFFFFF3CC)
                            } else {
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
                            },
                            border = BorderStroke(
                                width = if (dailyBonusStatus.canClaimToday) 1.8.dp else 1.2.dp,
                                color = if (dailyBonusStatus.canClaimToday) FrogGold else SproutEmerald.copy(alpha = 0.55f)
                            ),
                            shadowElevation = if (dailyBonusStatus.canClaimToday) 4.dp else 2.dp,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("home_daily_bonus_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = if (dailyBonusStatus.canClaimToday) {
                                        Icons.Filled.CardGiftcard
                                    } else {
                                        Icons.Filled.CheckCircle
                                    },
                                    contentDescription = stringResource(R.string.daily_bonus_title),
                                    tint = if (dailyBonusStatus.canClaimToday) Color(0xFFB45309) else SproutEmerald,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = if (dailyBonusStatus.canClaimToday) {
                                        "Daily Bonus • Day ${dailyBonusStatus.nextDayInCycle}!"
                                    } else {
                                        "Day ${dailyBonusStatus.currentStreak} Ticked ✓"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (dailyBonusStatus.canClaimToday) Color(0xFF78350F) else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Zone 3: Primary Play Cards (Maths Blitz & English Blitz)
                    SubjectPlayCard(
                        title = "Maths Blitz",
                        ageValue = AdaptiveEngine.formatMathsAge(profile.mathsAgeMonths),
                        masteredCount = mathsMasteredCount,
                        totalCategories = CurriculumRegistry.categories.size,
                        accentColor = SproutEmerald,
                        secondaryAccent = PondLilyBright,
                        artResId = R.drawable.img_maths_lily_art_1797429543426,
                        icon = Icons.Filled.Calculate,
                        ageTestTag = "home_maths_age_text",
                        cardTestTag = "start_maths_button",
                        onPlay = onStartMaths
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    SubjectPlayCard(
                        title = "English Blitz",
                        ageValue = AdaptiveEngine.formatMathsAge(profile.englishAgeMonths),
                        masteredCount = englishMasteredCount,
                        totalCategories = CurriculumRegistry.englishCategories.size,
                        accentColor = BerryPlum,
                        secondaryAccent = Color(0xFF9C84FF),
                        artResId = R.drawable.img_english_lotus_art_1797429543688,
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        ageTestTag = "home_english_age_text",
                        cardTestTag = "start_english_button",
                        onPlay = onStartEnglish
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Zone 4: Clean 2x2 Pond Hub Grid (Pets & Pond, Stamp Book, Wardrobe, Pond Stats)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PondHubTile(
                            title = "Pets & Pond",
                            subtitle = if (anyPetNeedsCare) "$unlockedPondCount/${PondCollectibleCatalog.all.size} • Care!" else "$unlockedPondCount/${PondCollectibleCatalog.all.size} unlocked",
                            icon = Icons.Filled.Pets,
                            iconBg = if (isDarkSurface) SkyCerulean.copy(alpha = 0.22f) else SkyCeruleanSoft,
                            iconTint = if (isDarkSurface) SkyCerulean else SkyCeruleanOnSoft,
                            accentBorder = SkyCerulean.copy(alpha = 0.35f),
                            showAlertDot = anyPetNeedsCare,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("home_pond_pets_button"),
                            onClick = openPondDirectly
                        )

                        PondHubTile(
                            title = "Stamp Book",
                            subtitle = "$stampCount/${FrogStampCatalog.all.size} stamps",
                            icon = Icons.Filled.Book,
                            iconBg = if (isDarkSurface) SunnyAmber.copy(alpha = 0.22f) else SunnyAmberSoft,
                            iconTint = if (isDarkSurface) FrogGold else SunnyAmberOnSoft,
                            accentBorder = SunnyAmber.copy(alpha = 0.42f),
                            progress = if (FrogStampCatalog.all.isNotEmpty()) {
                                stampCount.toFloat() / FrogStampCatalog.all.size
                            } else 0f,
                            progressColor = SunnyAmber,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("open_stamp_book_button"),
                            onClick = onOpenStampBook
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (wardrobeUnlocked) {
                            PondHubTile(
                                title = "Wardrobe",
                                subtitle = "$ownedCount gear owned",
                                icon = Icons.Filled.Checkroom,
                                iconBg = MaterialTheme.colorScheme.tertiaryContainer,
                                iconTint = MaterialTheme.colorScheme.onTertiaryContainer,
                                accentBorder = FrogGold.copy(alpha = 0.55f),
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag("open_wardrobe_button"),
                                onClick = onOpenWardrobe
                            )
                        } else {
                            PondHubTile(
                                title = "Wardrobe",
                                subtitle = "Find the Shop!",
                                icon = Icons.Filled.Lock,
                                iconBg = MaterialTheme.colorScheme.surfaceVariant,
                                iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                                accentBorder = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                                enabled = false,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag("wardrobe_locked_hint"),
                                onClick = null
                            )
                        }

                        PondHubTile(
                            title = "Pond Stats",
                            subtitle = "${profile.bestStreak} streak • ${profile.levelsCompleted} levels",
                            icon = Icons.Filled.BarChart,
                            iconBg = if (isDarkSurface) SproutEmerald.copy(alpha = 0.22f) else SproutEmeraldSoft,
                            iconTint = MaterialTheme.colorScheme.primary,
                            accentBorder = SproutEmerald.copy(alpha = 0.35f),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("open_stats_button"),
                            onClick = onOpenStats
                        )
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
                petCareById = petCareById,
                activeSeason = activeSeason,
                onOpenPetDetail = { critterId ->
                    showPondCollectionDrawer = false
                    onOpenPetDetail(critterId)
                },
                onToggleCritter = onToggleCritter,
                onSelectBiome = onSelectBiome,
                onSelectSkin = onSelectSkin,
                onTabSwitchSound = onTabSwitchSound,
                onLockedBumpSound = onLockedBumpSound,
                onBackSound = onBackSound,
                onDismiss = { showPondCollectionDrawer = false }
            )
        }

        if (showDailyBonusModal) {
            DailyBonusModal(
                status = dailyBonusStatus,
                activeSeason = activeSeason,
                claimOutcome = dailyBonusClaimOutcome,
                onClaimToday = onClaimDailyBonus,
                onDismiss = {
                    onBackSound()
                    onDismissDailyBonusOutcome()
                    showDailyBonusModal = false
                }
            )
        }
    }
}

@Composable
private fun SubjectPlayCard(
    title: String,
    ageValue: String,
    masteredCount: Int,
    totalCategories: Int,
    accentColor: Color,
    secondaryAccent: Color,
    @DrawableRes artResId: Int,
    icon: ImageVector,
    ageTestTag: String,
    cardTestTag: String,
    onPlay: () -> Unit
) {
    val surfaceColor = MaterialTheme.colorScheme.surface
    val isDark = surfaceColor.luminance() < 0.5f
    val masteryFraction = if (totalCategories > 0) masteredCount.toFloat() / totalCategories else 0f

    Card(
        onClick = onPlay,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(cardTestTag),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = surfaceColor),
        border = BorderStroke(1.6.dp, accentColor.copy(alpha = 0.52f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = artResId),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = if (isDark) 0.20f else 0.58f,
                modifier = Modifier
                    .matchParentSize()
                    .clip(RoundedCornerShape(24.dp))
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            0.0f to surfaceColor.copy(alpha = if (isDark) 0.96f else 0.96f),
                            0.60f to surfaceColor.copy(alpha = if (isDark) 0.88f else 0.86f),
                            1.0f to surfaceColor.copy(alpha = if (isDark) 0.50f else 0.20f)
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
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
                            shape = RoundedCornerShape(15.dp),
                            color = accentColor,
                            shadowElevation = 2.dp,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Frog Age $ageValue",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = accentColor,
                                    modifier = Modifier.testTag(ageTestTag)
                                )
                                Text(
                                    text = "• $masteredCount/$totalCategories pads",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Surface(
                        shape = CircleShape,
                        color = accentColor,
                        border = BorderStroke(1.8.dp, Color.White.copy(alpha = 0.85f)),
                        shadowElevation = 3.dp,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = "Start $title",
                                tint = Color.White,
                                modifier = Modifier.size(25.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                WaterRippleProgressBar(
                    progress = masteryFraction,
                    fillColor = accentColor,
                    secondaryFillColor = secondaryAccent,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    height = 5.dp
                )
            }
        }
    }
}

@Composable
private fun PondHubTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    accentBorder: Color,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    progress: Float? = null,
    progressColor: Color = SproutEmerald,
    showAlertDot: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val containerColor = if (enabled) {
        MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
    } else {
        MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
    }

    Card(
        onClick = { if (enabled) onClick?.invoke() },
        enabled = enabled && onClick != null,
        modifier = modifier.minimumInteractiveComponentSize(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            disabledContainerColor = containerColor
        ),
        border = BorderStroke(1.2.dp, accentBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = if (enabled) 2.dp else 0.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            if (showAlertDot) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFFF6B9D),
                    border = BorderStroke(1.5.dp, Color.White),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .size(12.dp)
                        .testTag("home_pets_care_alert_dot")
                ) {}
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp)
                    .alpha(if (enabled) 1f else 0.72f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(13.dp),
                    color = iconBg,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (progress != null) {
                    WaterRippleProgressBar(
                        progress = progress,
                        fillColor = progressColor,
                        secondaryFillColor = FrogGold,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                        height = 4.dp
                    )
                }
            }
        }
    }
}
