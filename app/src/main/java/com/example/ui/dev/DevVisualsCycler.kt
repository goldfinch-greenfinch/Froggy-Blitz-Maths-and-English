package com.example.ui.dev

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.SoundEffectsPlayer
import com.example.data.local.CategoryProgressEntity
import com.example.data.local.ChildProfileEntity
import com.example.data.local.CollectedStampEntity
import com.example.data.local.MiniGameStatEntity
import com.example.domain.curriculum.CurriculumRegistry
import com.example.domain.frog.AccessoryCatalog
import com.example.domain.frog.AccessoryRarity
import com.example.domain.frog.EquippedAccessories
import com.example.domain.frog.FrogAppearance
import com.example.domain.gamification.FrogStampCatalog
import com.example.domain.gamification.PetCareAction
import com.example.domain.gamification.PetCareEngine
import com.example.domain.gamification.PetCareSnapshot
import com.example.domain.gamification.PetFoodCatalog
import com.example.domain.gamification.PondCollectibleCatalog
import com.example.domain.gamification.StampRarity
import com.example.domain.gamification.StampSetBonusEngine
import com.example.domain.gamification.StampSource
import com.example.domain.gamification.WorldEncounter
import com.example.ui.components.AccessoryIconPreview
import com.example.ui.components.FrogStampArtwork
import com.example.ui.components.ModularFrogCanvas
import com.example.ui.components.MultiRewardCelebrationOverlay
import com.example.ui.components.PendingPetReveal
import com.example.ui.components.PendingStampReveal
import com.example.ui.components.PetUnlockedAnimationOverlay
import com.example.ui.components.PondAllCrittersCanvas
import com.example.ui.components.PondBiomeBackdrop
import com.example.ui.components.PondCollectionDrawer
import com.example.ui.components.PondCritterCompanionsCanvas
import com.example.ui.components.PondCritterPreviewIcon
import com.example.ui.components.StampBookAddAnimationOverlay
import com.example.ui.components.StampSetBonusCelebrationOverlay
import com.example.ui.screens.PetDetailScreen
import com.example.ui.screens.ShopOfferMilestoneOverlay
import com.example.ui.screens.StampBookScreen
import com.example.ui.theme.BerryPlum
import com.example.ui.theme.BerryPlumOnSoft
import com.example.ui.theme.BerryPlumSoft
import com.example.ui.theme.FrogGold
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.InkMuted
import com.example.ui.theme.SkyCerulean
import com.example.ui.theme.SkyCeruleanOnSoft
import com.example.ui.theme.SkyCeruleanSoft
import com.example.ui.theme.SproutEmerald
import com.example.ui.theme.SproutEmeraldOnSoft
import com.example.ui.theme.SproutEmeraldSoft
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.SunnyAmberOnSoft
import com.example.ui.theme.SunnyAmberSoft
import com.example.ui.viewmodel.BatchedRewardItem

enum class DevVisualPreset(
    val title: String,
    val subtitle: String,
    val badgeTag: String
) {
    // --- Unlock Achievement Pop-Ups ---
    UNLOCK_PET_FOOD_OVERLAY(
        title = "Unlock: Pet Food Achievement",
        subtitle = "Cycle all 18 unlockable treats + confetti & compatible pets",
        badgeTag = "UNLOCK"
    ),
    UNLOCK_FROG_ACCESSORY_OVERLAY(
        title = "Unlock: Frog Accessory",
        subtitle = "Cycle all 6 rarities wearing gear live + medallion badge",
        badgeTag = "UNLOCK"
    ),
    UNLOCK_FROG_SKIN_OVERLAY(
        title = "Unlock: Rare Frog Skin",
        subtitle = "Cycle all 4 shimmering rare frog skins with Wear Now CTA",
        badgeTag = "UNLOCK"
    ),
    UNLOCK_POND_BIOME_OVERLAY(
        title = "Unlock: Pond Biome",
        subtitle = "Cycle all 21 unlockable & seasonal biomes in live mini-pond stage",
        badgeTag = "UNLOCK"
    ),
    UNLOCK_FROG_LOOK_TRAIT_OVERLAY(
        title = "Unlock: Frog Look Trait",
        subtitle = "Cycle Head, Eyes, Mouth, Body, Legs, Colour, Texture & Pattern",
        badgeTag = "UNLOCK"
    ),
    UNLOCK_PET_HATCH_OVERLAY(
        title = "Unlock: Pet Hatch Animation",
        subtitle = "Cycle all 16 pond pets hatching & splashing onto lily pad",
        badgeTag = "UNLOCK"
    ),
    ACHIEVEMENT_STAMP_REVEAL(
        title = "Achievement Stamp Unlock",
        subtitle = "Cycle all 20 Achievement Stamps + golden ribbon & +5 ★",
        badgeTag = "ACHIEVE"
    ),
    SHOP_MILESTONE_OVERLAY(
        title = "Mystery Pond Shop Encounter",
        subtitle = "Most common random encounter with star balance & rarity preview",
        badgeTag = "SHOP"
    ),
    MULTI_REWARD_CAROUSEL(
        title = "Multi-Reward Carousel",
        subtitle = "Batched same-turn celebration combining Stamp, Pet Food & Set Bonus",
        badgeTag = "REWARD"
    ),
    STAMP_REVEAL_COMMON(
        title = "Stamp Press (Common)",
        subtitle = "Add-to-Stamp-Book swoop + wooden postmark slam",
        badgeTag = "REVEAL"
    ),
    STAMP_REVEAL_RARE(
        title = "Stamp Press (Rare)",
        subtitle = "Rare sapphire border + sparkle burst press reveal",
        badgeTag = "REVEAL"
    ),
    STAMP_REVEAL_EPIC_FOIL(
        title = "Stamp Press (Epic Shiny Foil)",
        subtitle = "Duplicate Foil upgrade ×3 with bonus stars badge",
        badgeTag = "FOIL"
    ),
    STAMP_REVEAL_MYTHIC(
        title = "Stamp Press (Mythic Holographic)",
        subtitle = "16-ray golden holographic Mythic press celebration",
        badgeTag = "MYTHIC"
    ),
    SET_BONUS_COMMON(
        title = "Set Bonus (Common Set)",
        subtitle = "Rarity row completion reward & trophy burst",
        badgeTag = "BONUS"
    ),
    SET_BONUS_MYTHIC(
        title = "Set Bonus (Mythic Set)",
        subtitle = "Grand Mythic set completion + exclusive Frog Gear",
        badgeTag = "BONUS"
    ),
    // --- Full Visual Galleries & Collectibles ---
    PET_FOODS_AND_TREATS_GALLERY(
        title = "All 34 Pet Foods & Treats",
        subtitle = "All 18 specialty foods + 16 starter treats (tap for pop-up)",
        badgeTag = "FOOD"
    ),
    FROG_SPECIES_AND_TRAITS_GALLERY(
        title = "All 20 Species & 88 Frog Traits",
        subtitle = "Inspect every Head, Eye, Mouth, Body, Leg, Colour, Texture & Pattern",
        badgeTag = "FROG"
    ),
    POND_BIOMES_AND_CRITTERS(
        title = "Pond: All 16 Pets & 22 Biomes",
        subtitle = "Live pond with all 16 pets unlocked, 22 biomes & Pets drawer",
        badgeTag = "PETS"
    ),
    ACCESSORIES_AND_SKINS(
        title = "Rare Frog Skins & All Gear",
        subtitle = "Inspect all 4 rare skins & tap any gear to dress the frog",
        badgeTag = "GEAR"
    ),
    ALL_STAMPS_GALLERY(
        title = "All 40 Frog Stamps Gallery",
        subtitle = "20 Encounter + 20 Achievement (4 new!) • Normal / Foil / Locked",
        badgeTag = "STAMPS"
    ),
    STAMP_BOOK_FULL(
        title = "Stamp Book (Complete 40/40)",
        subtitle = "All 40 stamps, Achievements tab, Foils, Set Bonuses & Croaks",
        badgeTag = "ALBUM"
    ),
    STAMP_BOOK_PARTIAL(
        title = "Stamp Book (Partial 10/40)",
        subtitle = "Mixed Encounter & Achievement stamps with live progress bars",
        badgeTag = "ALBUM"
    ),
    DAILY_BONUS_MODAL(
        title = "Daily Pond Bonus Calendar",
        subtitle = "Test 7-day tick-off streaks, seasonal themes & Day 7 grand prize",
        badgeTag = "DAILY"
    ),
    SEASONAL_EVENTS_SHOWCASE(
        title = "Global & UK Seasonal Events (18)",
        subtitle = "Preview Classic + all 17 holiday backdrops, 51 festive gear & minigames",
        badgeTag = "SEASONS"
    ),
    EMBLEMS_HUD_AND_ART_GALLERY(
        title = "Prize Emblems, Star HUD & Art",
        subtitle = "Vector emblems, set medallions, live Star Burst HUD & all banners",
        badgeTag = "ART"
    ),
    QUESTION_DIAGRAMS_GALLERY(
        title = "Maths & English Question Diagrams",
        subtitle = "9 new Maths visuals, Non-Fiction & Intensity cards, alien words & poems",
        badgeTag = "DIAGRAMS"
    ),
    // --- Core App Screens ---
    SCREEN_LOADING(
        title = "Screen: Animated Splash",
        subtitle = "Loading screen with hopping frog emblem & water ripples",
        badgeTag = "SCREEN"
    ),
    SCREEN_PROFILES(
        title = "Screen: Profiles & Empty State",
        subtitle = "Toggle populated frog cards & first-launch empty state",
        badgeTag = "SCREEN"
    ),
    SCREEN_DAILY_REWARD(
        title = "Screen: Daily Reward Launch",
        subtitle = "Full-screen Daily Pond Bonus shown straight on game load (Days 1–7)",
        badgeTag = "SCREEN"
    ),
    SCREEN_HOME(
        title = "Screen: Home Pond Dashboard",
        subtitle = "Full Home screen with pets, biome, badges & Maths/English CTAs",
        badgeTag = "SCREEN"
    ),
    SCREEN_FROG_CREATOR(
        title = "Screen: Frog Customiser (Lvl 5000)",
        subtitle = "Interactive Frog Creator with every single trait unlocked",
        badgeTag = "SCREEN"
    ),
    SCREEN_MYSTERY_SHOP(
        title = "Screen: Mystery Pond Shop",
        subtitle = "Live shop with 999 ★ — buy any item to test unlock pop-up!",
        badgeTag = "SCREEN"
    ),
    SCREEN_WARDROBE(
        title = "Screen: Frog Wardrobe",
        subtitle = "Live Wardrobe with all accessories owned across all 5 slots",
        badgeTag = "SCREEN"
    ),
    SCREEN_PET_DETAIL(
        title = "Screen: Pet Care & Food Pantry",
        subtitle = "Feed, cuddle & clean all 16 pets with all 18 specialty foods",
        badgeTag = "SCREEN"
    ),
    SCREEN_SESSION_SUMMARY(
        title = "Screen: Session Summary",
        subtitle = "Toggle Maths & English summaries with age growth & stamps",
        badgeTag = "SCREEN"
    ),
    SCREEN_STATS(
        title = "Screen: My Frog Pond Stats",
        subtitle = "Full stats screen with Mini-Game High Scores, Stamp card & sessions",
        badgeTag = "SCREEN"
    )
}

data class DevVisualUiState(
    val currentIndex: Int = 0,
    val instanceId: Int = 0
) {
    val presets: List<DevVisualPreset>
        get() = DevVisualPreset.entries

    val currentPreset: DevVisualPreset
        get() = presets[currentIndex.coerceIn(0, presets.lastIndex)]

    val totalCount: Int
        get() = presets.size
}

@Composable
fun DevVisualsCyclerHost(
    state: DevVisualUiState,
    qaMiniGameStats: List<MiniGameStatEntity> = emptyList(),
    onPlayStampCroak: (String) -> Unit,
    onStampSlamSound: (Int) -> Unit,
    onFoodUnlockedSound: (Int) -> Unit = {},
    onPetUnlockedSound: (Int) -> Unit = {},
    onFrogRewardUnlockedSound: (Int) -> Unit = {},
    onAdvanceNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    val preset = state.currentPreset

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Compact header identifying current visual preset
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.2.dp, BerryPlum.copy(alpha = 0.6f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("dev_visual_header")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = BerryPlumSoft,
                    border = BorderStroke(1.dp, BerryPlum.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = preset.badgeTag,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = BerryPlumOnSoft,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = preset.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = preset.subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Clipped sandbox viewport rendering the exact production screen/overlay/artwork
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .testTag("dev_visual_viewport")
        ) {
            key("${preset.name}_${state.instanceId}") {
                when (preset) {
                    DevVisualPreset.STAMP_BOOK_FULL -> {
                        val mockProfile = remember {
                            ChildProfileEntity(
                                id = 1L,
                                name = "QA Frog",
                                avatarKey = "default",
                                startingYearGroup = 2,
                                stars = 240,
                                keys = 5,
                                levelsCompleted = 5000,
                                totalQuestionsAnswered = 5500,
                                totalCorrect = 5200,
                                bestStreak = 35
                            )
                        }
                        val allCollected = remember {
                            FrogStampCatalog.all.mapIndexed { idx, stamp ->
                                CollectedStampEntity(
                                    profileId = 1L,
                                    stampId = stamp.id,
                                    count = if (idx % 3 == 0) 3 else 1
                                )
                            }
                        }
                        val allBonuses = remember {
                            StampRarity.entries.map { it.name }.toSet()
                        }
                        val allAchievementIds = remember {
                            CurriculumRegistry.achievements.map { it.id }.toSet()
                        }
                        val fullProgress = remember {
                            CurriculumRegistry.allCategories.take(18).map { cat ->
                                CategoryProgressEntity(
                                    profileId = 1L,
                                    categoryId = cat.id,
                                    masteryScore = 92.0,
                                    currentLevel = 5,
                                    isUnlocked = true,
                                    questionsAnswered = 15,
                                    correctCount = 14
                                )
                            }
                        }
                        StampBookScreen(
                            profile = mockProfile,
                            collectedStamps = allCollected,
                            claimedSetBonusRarities = allBonuses,
                            progressList = fullProgress,
                            unlockedAchievementIds = allAchievementIds,
                            onPlayStampCroak = onPlayStampCroak,
                            onBack = onAdvanceNext
                        )
                    }

                    DevVisualPreset.STAMP_BOOK_PARTIAL -> {
                        val mockProfile = remember {
                            ChildProfileEntity(
                                id = 1L,
                                name = "QA Frog",
                                avatarKey = "default",
                                startingYearGroup = 2,
                                stars = 42,
                                keys = 2,
                                levelsCompleted = 220,
                                totalQuestionsAnswered = 260,
                                totalCorrect = 235,
                                bestStreak = 14
                            )
                        }
                        val partialCollected = remember {
                            listOf(
                                FrogStampCatalog.byRarity(StampRarity.COMMON)[0],
                                FrogStampCatalog.byRarity(StampRarity.COMMON)[1],
                                FrogStampCatalog.byRarity(StampRarity.COMMON)[2],
                                FrogStampCatalog.byRarity(StampRarity.COMMON)[4],
                                FrogStampCatalog.byRarity(StampRarity.COMMON)[9], // #10 Natterjack Toad (New)
                                FrogStampCatalog.byRarity(StampRarity.RARE)[0],
                                FrogStampCatalog.byRarity(StampRarity.RARE)[2],
                                FrogStampCatalog.byRarity(StampRarity.EPIC)[0],
                                FrogStampCatalog.byRarity(StampRarity.MYTHIC)[6], // #37 Moonstone Tree Frog (New)
                                FrogStampCatalog.byRarity(StampRarity.MYTHIC)[8]  // #39 Solar Eclipse Toad (New)
                            ).mapIndexed { idx, stamp ->
                                CollectedStampEntity(
                                    profileId = 1L,
                                    stampId = stamp.id,
                                    count = if (idx == 1 || idx == 7) 2 else 1
                                )
                            }
                        }
                        val partialAchievements = remember {
                            setOf("first_correct", "streak_5", "dual_explorer", "level_50", "level_150", "streak_10")
                        }
                        val partialProgress = remember {
                            CurriculumRegistry.allCategories.take(10).mapIndexed { idx, cat ->
                                CategoryProgressEntity(
                                    profileId = 1L,
                                    categoryId = cat.id,
                                    masteryScore = if (idx < 3) 84.0 else 45.0,
                                    currentLevel = if (idx < 3) 4 else 2,
                                    isUnlocked = true,
                                    questionsAnswered = 10,
                                    correctCount = if (idx < 3) 9 else 6
                                )
                            }
                        }
                        StampBookScreen(
                            profile = mockProfile,
                            collectedStamps = partialCollected,
                            claimedSetBonusRarities = emptySet(),
                            progressList = partialProgress,
                            unlockedAchievementIds = partialAchievements,
                            onPlayStampCroak = onPlayStampCroak,
                            onBack = onAdvanceNext
                        )
                    }

                    DevVisualPreset.ALL_STAMPS_GALLERY -> {
                        DevAllStampsGallery(onPlayStampCroak = onPlayStampCroak)
                    }

                    DevVisualPreset.STAMP_REVEAL_COMMON -> {
                        val stamp = remember { FrogStampCatalog.byRarity(StampRarity.COMMON).first() }
                        StampBookAddAnimationOverlay(
                            reveal = PendingStampReveal(stamp = stamp, isDuplicate = false, newCount = 1, duplicateBonusStars = 0),
                            onStampSlamSound = { onStampSlamSound(stamp.rarity.ordinal) },
                            onContinue = onAdvanceNext
                        )
                    }

                    DevVisualPreset.STAMP_REVEAL_RARE -> {
                        val stamp = remember { FrogStampCatalog.byRarity(StampRarity.RARE).first() }
                        StampBookAddAnimationOverlay(
                            reveal = PendingStampReveal(stamp = stamp, isDuplicate = false, newCount = 1, duplicateBonusStars = 0),
                            onStampSlamSound = { onStampSlamSound(stamp.rarity.ordinal) },
                            onContinue = onAdvanceNext
                        )
                    }

                    DevVisualPreset.STAMP_REVEAL_EPIC_FOIL -> {
                        val stamp = remember { FrogStampCatalog.byRarity(StampRarity.EPIC).first() }
                        StampBookAddAnimationOverlay(
                            reveal = PendingStampReveal(
                                stamp = stamp,
                                isDuplicate = true,
                                newCount = 3,
                                duplicateBonusStars = stamp.rarity.duplicateBonusStars
                            ),
                            onStampSlamSound = { onStampSlamSound(stamp.rarity.ordinal) },
                            onContinue = onAdvanceNext
                        )
                    }

                    DevVisualPreset.STAMP_REVEAL_MYTHIC -> {
                        val stamp = remember { FrogStampCatalog.byRarity(StampRarity.MYTHIC).first() }
                        StampBookAddAnimationOverlay(
                            reveal = PendingStampReveal(stamp = stamp, isDuplicate = false, newCount = 1, duplicateBonusStars = 0),
                            onStampSlamSound = { onStampSlamSound(stamp.rarity.ordinal) },
                            onContinue = onAdvanceNext
                        )
                    }

                    DevVisualPreset.SET_BONUS_COMMON -> {
                        val bonus = remember { StampSetBonusEngine.definitionFor(StampRarity.COMMON) }
                        StampSetBonusCelebrationOverlay(
                            bonus = bonus,
                            onContinue = onAdvanceNext
                        )
                    }

                    DevVisualPreset.SET_BONUS_MYTHIC -> {
                        val bonus = remember { StampSetBonusEngine.definitionFor(StampRarity.MYTHIC) }
                        StampSetBonusCelebrationOverlay(
                            bonus = bonus,
                            onContinue = onAdvanceNext
                        )
                    }

                    DevVisualPreset.ACHIEVEMENT_STAMP_REVEAL -> {
                        val achievements = remember { CurriculumRegistry.achievements }
                        // Default to one of the brand-new Achievement Stamps (#38 Opaline Comet Newt)
                        val defaultIdx = remember {
                            achievements.indexOfFirst { it.stampId == "stamp_comet_newt" }.coerceAtLeast(0)
                        }
                        var selectedAchIdx by remember { mutableIntStateOf(defaultIdx) }
                        var replayKey by remember { mutableIntStateOf(0) }
                        val ach = achievements[selectedAchIdx.coerceIn(0, achievements.lastIndex)]
                        val stamp = FrogStampCatalog.byId(ach.stampId) ?: FrogStampCatalog.achievementStamps.first()

                        Column(modifier = Modifier.fillMaxSize()) {
                            DevInlineSwitcherBar(
                                items = achievements.mapIndexed { i, item -> "${i + 1}. ${item.title}" },
                                selectedIndex = selectedAchIdx,
                                onSelect = {
                                    selectedAchIdx = it
                                    replayKey += 1
                                }
                            )
                            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                key("${ach.id}_$replayKey") {
                                    StampBookAddAnimationOverlay(
                                        reveal = PendingStampReveal(
                                            stamp = stamp,
                                            isDuplicate = false,
                                            newCount = 1,
                                            duplicateBonusStars = 0,
                                            achievementTitle = ach.title,
                                            achievementSubtitle = ach.subtitle,
                                            achievementBonusStars = 5
                                        ),
                                        onStampSlamSound = { onStampSlamSound(stamp.rarity.ordinal) },
                                        onContinue = {
                                            selectedAchIdx = (selectedAchIdx + 1) % achievements.size
                                            replayKey += 1
                                        }
                                    )
                                }
                            }
                        }
                    }

                    DevVisualPreset.SHOP_MILESTONE_OVERLAY -> {
                        ShopOfferMilestoneOverlay(
                            encounter = WorldEncounter.PondShop(
                                previewRarities = listOf(AccessoryRarity.EPIC, AccessoryRarity.RARE, AccessoryRarity.COMMON),
                                maxAffordable = true
                            ),
                            starBalance = 140,
                            onVisitShop = onAdvanceNext,
                            onSkipShop = onAdvanceNext
                        )
                    }

                    DevVisualPreset.MULTI_REWARD_CAROUSEL -> {
                        val sampleStamp = FrogStampCatalog.all.first { it.source == StampSource.ACHIEVEMENT }
                        val sampleFood = PetFoodCatalog.unlockableFoods.first()
                        val sampleSet = StampSetBonusEngine.definitionFor(StampRarity.COMMON)
                        MultiRewardCelebrationOverlay(
                            items = listOf(
                                BatchedRewardItem.AchievementStamp(
                                    PendingStampReveal(
                                        stamp = sampleStamp,
                                        isDuplicate = false,
                                        newCount = 1,
                                        duplicateBonusStars = 0,
                                        achievementTitle = "First Splash!",
                                        achievementSubtitle = "Reach Level 50",
                                        achievementBonusStars = 5
                                    )
                                ),
                                BatchedRewardItem.Food(
                                    com.example.ui.components.PendingFoodUnlockReveal(
                                        food = sampleFood,
                                        sourceLabel = "Treasure Chest"
                                    )
                                ),
                                BatchedRewardItem.SetBonus(sampleSet)
                            ),
                            frogAppearance = FrogAppearance.starterPresets.first().second,
                            equippedAccessories = EquippedAccessories.EMPTY,
                            onRewardSound = { onFrogRewardUnlockedSound(it) },
                            onClaimAll = onAdvanceNext
                        )
                    }

                    DevVisualPreset.POND_BIOMES_AND_CRITTERS -> {
                        DevBiomesAndCrittersShowcase()
                    }

                    DevVisualPreset.ACCESSORIES_AND_SKINS -> {
                        DevAccessoriesAndSkinsShowcase()
                    }

                    DevVisualPreset.UNLOCK_PET_FOOD_OVERLAY -> {
                        DevPetFoodUnlockOverlayPreview(
                            onFoodUnlockedSound = onFoodUnlockedSound,
                            onAdvanceNext = onAdvanceNext
                        )
                    }

                    DevVisualPreset.UNLOCK_FROG_ACCESSORY_OVERLAY -> {
                        DevFrogAccessoryUnlockPreview(onFrogRewardSound = onFrogRewardUnlockedSound)
                    }

                    DevVisualPreset.UNLOCK_FROG_SKIN_OVERLAY -> {
                        DevFrogSkinUnlockPreview(onFrogRewardSound = onFrogRewardUnlockedSound)
                    }

                    DevVisualPreset.UNLOCK_POND_BIOME_OVERLAY -> {
                        DevPondBiomeUnlockPreview(onFrogRewardSound = onFrogRewardUnlockedSound)
                    }

                    DevVisualPreset.UNLOCK_FROG_LOOK_TRAIT_OVERLAY -> {
                        DevFrogLookTraitUnlockPreview(onFrogRewardSound = onFrogRewardUnlockedSound)
                    }

                    DevVisualPreset.UNLOCK_PET_HATCH_OVERLAY -> {
                        DevPetHatchOverlayPreview(onPetUnlockedSound = onPetUnlockedSound)
                    }

                    DevVisualPreset.PET_FOODS_AND_TREATS_GALLERY -> {
                        DevAllPetFoodsGallery(onFoodUnlockedSound = onFoodUnlockedSound)
                    }

                    DevVisualPreset.FROG_SPECIES_AND_TRAITS_GALLERY -> {
                        DevAllFrogSpeciesAndTraitsGallery()
                    }

                    DevVisualPreset.DAILY_BONUS_MODAL -> {
                        DevDailyBonusPreview()
                    }

                    DevVisualPreset.SEASONAL_EVENTS_SHOWCASE -> {
                        DevSeasonalEventsShowcase()
                    }

                    DevVisualPreset.EMBLEMS_HUD_AND_ART_GALLERY -> {
                        DevEmblemsHudAndArtGallery()
                    }

                    DevVisualPreset.QUESTION_DIAGRAMS_GALLERY -> {
                        DevQuestionDiagramsGallery()
                    }

                    DevVisualPreset.SCREEN_LOADING -> {
                        DevLoadingScreenPreview()
                    }

                    DevVisualPreset.SCREEN_PROFILES -> {
                        DevProfilesScreenPreview()
                    }

                    DevVisualPreset.SCREEN_DAILY_REWARD -> {
                        DevDailyRewardScreenPreview()
                    }

                    DevVisualPreset.SCREEN_HOME -> {
                        DevHomeScreenPreview()
                    }

                    DevVisualPreset.SCREEN_FROG_CREATOR -> {
                        DevFrogCreatorScreenPreview()
                    }

                    DevVisualPreset.SCREEN_MYSTERY_SHOP -> {
                        DevShopScreenPreview(onFrogRewardSound = onFrogRewardUnlockedSound)
                    }

                    DevVisualPreset.SCREEN_WARDROBE -> {
                        DevWardrobeScreenPreview()
                    }

                    DevVisualPreset.SCREEN_PET_DETAIL -> {
                        DevPetDetailScreenPreview()
                    }

                    DevVisualPreset.SCREEN_SESSION_SUMMARY -> {
                        DevSessionSummaryScreenPreview()
                    }

                    DevVisualPreset.SCREEN_STATS -> {
                        DevStatsScreenPreview(miniGameStats = qaMiniGameStats)
                    }
                }
            }
        }
    }
}

@Composable
private fun DevAllStampsGallery(
    onPlayStampCroak: (String) -> Unit
) {
    // 0 = Normal, 1 = Shiny Foil x3, 2 = Locked silhouettes
    var displayMode by remember { mutableIntStateOf(0) }
    // 0 = All 40, 1 = 20 Achievements, 2 = 20 Encounters, 3 = 4 New Species
    var sourceMode by remember { mutableIntStateOf(0) }
    val newSpeciesIds = remember {
        setOf("stamp_natterjack_toad", "stamp_moonstone_tree", "stamp_comet_newt", "stamp_eclipse_toad")
    }
    val modeLabels = listOf("Normal (${FrogStampCatalog.all.size})", "Shiny Foil ×3", "Locked")
    val sourceLabels = listOf(
        "All (${FrogStampCatalog.all.size})",
        "Achieve (${FrogStampCatalog.achievementStamps.size})",
        "Encounter (${FrogStampCatalog.encounterStamps.size})",
        "New (4)"
    )
    val visibleStamps = remember(sourceMode) {
        when (sourceMode) {
            1 -> FrogStampCatalog.achievementStamps
            2 -> FrogStampCatalog.encounterStamps
            3 -> FrogStampCatalog.all.filter { it.id in newSpeciesIds }
            else -> FrogStampCatalog.all
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            modeLabels.forEachIndexed { idx, label ->
                val selected = displayMode == idx
                Surface(
                    onClick = { displayMode = idx },
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) SproutEmerald else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.2.dp, if (selected) SproutEmerald else MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 42.dp)
                        .testTag("dev_stamp_gallery_mode_$idx")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            sourceLabels.forEachIndexed { idx, label ->
                val selected = sourceMode == idx
                Surface(
                    onClick = { sourceMode = idx },
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) BerryPlum else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.2.dp, if (selected) BerryPlum else MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 38.dp)
                        .testTag("dev_stamp_gallery_source_$idx")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(visibleStamps, key = { it.id }) { stamp ->
                val collected = displayMode != 2
                val dupCount = if (displayMode == 1) 3 else 1
                val isNew = stamp.id in newSpeciesIds
                val isAchieve = stamp.source == StampSource.ACHIEVEMENT
                Surface(
                    onClick = { onPlayStampCroak(stamp.id) },
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFFFFFDF7),
                    border = BorderStroke(
                        width = if (isNew) 2.dp else 1.4.dp,
                        color = if (isNew) FrogGold else Color(stamp.rarity.borderHex)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        FrogStampArtwork(
                            stamp = stamp,
                            collected = collected,
                            duplicateCount = dupCount,
                            size = 80.dp,
                            animateEffects = collected
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "#${stamp.number} ${stamp.name}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = InkCharcoal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "${stamp.rarity.label} • ${if (isAchieve) "ACH" else "ENC"}${if (isNew) " ★NEW" else ""}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isAchieve) SunnyAmberOnSoft else Color(stamp.rarity.badgeTextHex),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DevBiomesAndCrittersShowcase() {
    val biomes = PondCollectibleCatalog.biomes
    val allCritters = PondCollectibleCatalog.critters
    val allCollectibleIds = remember { PondCollectibleCatalog.all.map { it.id }.toSet() }
    val baseFrog = remember { FrogAppearance.starterPresets.first().second }

    var selectedBiomeId by remember { mutableStateOf(biomes.first().id) }
    var selectedSkinId by remember { mutableStateOf<String?>(null) }
    var isPracticeMode by remember { mutableStateOf(false) }
    var showAllPetsLive by remember { mutableStateOf(true) }
    var showPetsDrawer by remember { mutableStateOf(false) }
    var equippedCritterIds by remember {
        mutableStateOf(
            listOf(
                "critter_celestial_lotus_phoenix",
                "critter_emerald_water_dragon",
                "critter_starlight_jelly"
            )
        )
    }

    val activeBiome = PondCollectibleCatalog.biomeById(selectedBiomeId)
    val equippedCritters = remember(equippedCritterIds) {
        equippedCritterIds.mapNotNull { PondCollectibleCatalog.critterById(it) }
    }
    val frogAppearance = remember(baseFrog, selectedSkinId) {
        baseFrog.withRareSkin(selectedSkinId)
    }

    var devPetCareById by remember {
        mutableStateOf(
            allCritters.associate { critter ->
                critter.id to PetCareEngine.defaultSnapshot(critter.id)
            }
        )
    }
    var inspectedPetId by remember { mutableStateOf<String?>(null) }
    var testHatchReveal by remember { mutableStateOf<PendingPetReveal?>(null) }
    var hatchIndex by remember { mutableIntStateOf(0) }

    fun toggleEquipPet(critterId: String) {
        equippedCritterIds = if (critterId in equippedCritterIds) {
            equippedCritterIds - critterId
        } else {
            val trimmed = if (equippedCritterIds.size >= PondCollectibleCatalog.MAX_EQUIPPED_CRITTERS) {
                equippedCritterIds.drop(1)
            } else {
                equippedCritterIds
            }
            trimmed + critterId
        }
    }

    val devSoundPlayer = remember { SoundEffectsPlayer() }
    DisposableEffect(devSoundPlayer) {
        onDispose { devSoundPlayer.shutdown() }
    }

    val devUnlockedFoodIds = remember {
        PetFoodCatalog.unlockableFoods.map { it.id }.toSet()
    }
    val inspectedCritter = inspectedPetId?.let { PondCollectibleCatalog.critterById(it) }
    if (inspectedCritter != null) {
        PetDetailScreen(
            critter = inspectedCritter,
            careSnapshot = devPetCareById[inspectedCritter.id]
                ?: PetCareEngine.defaultSnapshot(inspectedCritter.id),
            biome = activeBiome,
            isEquippedInPond = inspectedCritter.id in equippedCritterIds,
            unlockedCritters = allCritters,
            petCareById = devPetCareById,
            unlockedFoodIds = devUnlockedFoodIds,
            onSelectOtherPet = { inspectedPetId = it },
            onRenamePet = { newName ->
                val current = devPetCareById[inspectedCritter.id]
                    ?: PetCareEngine.defaultSnapshot(inspectedCritter.id)
                devPetCareById = devPetCareById + (
                    inspectedCritter.id to current.copy(customName = PetCareEngine.sanitizePetName(newName))
                )
            },
            onSelectFood = { foodId ->
                devSoundPlayer.playTap()
                val current = devPetCareById[inspectedCritter.id]
                    ?: PetCareEngine.defaultSnapshot(inspectedCritter.id)
                devPetCareById = devPetCareById + (
                    inspectedCritter.id to current.copy(selectedFoodId = foodId)
                )
            },
            onFeedPet = { foodId ->
                devSoundPlayer.playPetFeed()
                val current = devPetCareById[inspectedCritter.id]
                    ?: PetCareEngine.defaultSnapshot(inspectedCritter.id)
                val food = PetFoodCatalog.resolveSelectedFood(
                    critterId = inspectedCritter.id,
                    selectedFoodId = foodId,
                    unlockedFoodIds = devUnlockedFoodIds
                )
                devPetCareById = devPetCareById + (
                    inspectedCritter.id to PetCareEngine.applyAction(current, PetCareAction.FEED, food = food)
                )
            },
            onPetCuddle = {
                devSoundPlayer.playPetCuddle()
                val current = devPetCareById[inspectedCritter.id]
                    ?: PetCareEngine.defaultSnapshot(inspectedCritter.id)
                devPetCareById = devPetCareById + (
                    inspectedCritter.id to PetCareEngine.applyAction(current, PetCareAction.PET)
                )
            },
            onCleanPet = {
                devSoundPlayer.playPetClean()
                val current = devPetCareById[inspectedCritter.id]
                    ?: PetCareEngine.defaultSnapshot(inspectedCritter.id)
                devPetCareById = devPetCareById + (
                    inspectedCritter.id to PetCareEngine.applyAction(current, PetCareAction.CLEAN)
                )
            },
            onToggleEquipInPond = { toggleEquipPet(inspectedCritter.id) },
            onScrubSound = { devSoundPlayer.playPetScrub() },
            onShowerSpraySound = { devSoundPlayer.playPetShowerSpray() },
            onHeartPopSound = { devSoundPlayer.playPetHeartPop() },
            onBack = { inspectedPetId = null }
        )
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
    PondBiomeBackdrop(
        biome = activeBiome,
        isPracticeMode = isPracticeMode
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Biome selector chips + All-Pets / Drawer controls
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    biomes.forEach { biome ->
                        val selected = biome.id == selectedBiomeId
                        Surface(
                            onClick = { selectedBiomeId = biome.id },
                            shape = RoundedCornerShape(50),
                            color = if (selected) FrogGold else MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                            border = BorderStroke(1.2.dp, if (selected) InkCharcoal else MaterialTheme.colorScheme.outline)
                        ) {
                            Text(
                                text = biome.name,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) InkCharcoal else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = { showAllPetsLive = !showAllPetsLive },
                        shape = RoundedCornerShape(50),
                        color = if (showAllPetsLive) SproutEmerald else SproutEmeraldSoft,
                        border = BorderStroke(1.2.dp, SproutEmerald),
                        modifier = Modifier.testTag("dev_pond_toggle_all_pets")
                    ) {
                        Text(
                            text = if (showAllPetsLive) {
                                "Pond: All ${allCritters.size} Pets Live"
                            } else {
                                "Pond: ${equippedCritters.size} Equipped"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (showAllPetsLive) Color.White else SproutEmeraldOnSoft,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                    Surface(
                        onClick = { showPetsDrawer = true },
                        shape = RoundedCornerShape(50),
                        color = BerryPlumSoft,
                        border = BorderStroke(1.2.dp, BerryPlum),
                        modifier = Modifier.testTag("dev_pond_open_drawer_button")
                    ) {
                        Text(
                            text = "Pets Drawer (${allCritters.size}/${allCritters.size})",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = BerryPlumOnSoft,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                    Surface(
                        onClick = {
                            val nextCritter = allCritters[hatchIndex % allCritters.size]
                            hatchIndex++
                            testHatchReveal = PendingPetReveal(
                                critter = nextCritter,
                                sourceLabel = "Milestone Pond Reward"
                            )
                        },
                        shape = RoundedCornerShape(50),
                        color = SunnyAmberSoft,
                        border = BorderStroke(1.2.dp, SunnyAmber),
                        modifier = Modifier.testTag("dev_pond_test_hatch_button")
                    ) {
                        Text(
                            text = "Test Pet Earned",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = SunnyAmberOnSoft,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                    Surface(
                        onClick = { isPracticeMode = !isPracticeMode },
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Text(
                            text = if (isPracticeMode) "Practice Soft" else "Home Full",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            // Center Frog + Live Pond Pets Stage (All 16 Unlocked or 3 Equipped)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .heightIn(min = 210.dp)
                    .testTag("dev_pond_all_pets_stage"),
                contentAlignment = Alignment.Center
            ) {
                if (showAllPetsLive) {
                    PondAllCrittersCanvas(
                        critters = allCritters,
                        onPetClick = { inspectedPetId = it.id },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    PondCritterCompanionsCanvas(
                        equippedCritters = equippedCritters,
                        petCareById = devPetCareById,
                        onPetClick = { inspectedPetId = it.id },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                ModularFrogCanvas(
                    appearance = frogAppearance,
                    equipped = EquippedAccessories.EMPTY,
                    modifier = Modifier.size(124.dp),
                    animateIdle = true
                )
            }

            // Bottom All 16 Unlocked Pets Strip (tap any pet to equip & test!)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (showAllPetsLive) {
                            "All ${allCritters.size}/${allCritters.size} Pets Unlocked • Max Lvl ${PondCollectibleCatalog.MAX_PET_UNLOCK_LEVEL} • Tap any pet to equip"
                        } else {
                            "Equipped (${equippedCritters.size}/${PondCollectibleCatalog.MAX_EQUIPPED_CRITTERS}): ${equippedCritters.joinToString { it.name }}"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        allCritters.forEach { critter ->
                            val isEquipped = critter.id in equippedCritterIds
                            Surface(
                                onClick = {
                                    toggleEquipPet(critter.id)
                                    showAllPetsLive = false
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = if (isEquipped) SproutEmeraldSoft else Color(critter.rarity.badgeBgHex).copy(alpha = 0.35f),
                                border = BorderStroke(
                                    width = if (isEquipped) 2.dp else 1.dp,
                                    color = if (isEquipped) SproutEmerald else Color(critter.rarity.borderHex)
                                ),
                                modifier = Modifier.testTag("dev_pond_pet_chip_${critter.id}")
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                ) {
                                    PondCritterPreviewIcon(critter = critter, size = 38.dp)
                                    Text(
                                        text = critter.name.substringBefore(" "),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color(critter.rarity.badgeBgHex)
                                    ) {
                                        Text(
                                            text = "L${critter.milestoneLevelsRequired ?: 0}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(critter.rarity.badgeTextHex),
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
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

    if (showPetsDrawer) {
            PondCollectionDrawer(
                unlockedCollectibleIds = allCollectibleIds,
                equippedCritterIds = equippedCritterIds,
                equippedBiomeId = selectedBiomeId,
                equippedSkinId = selectedSkinId,
                baseFrogAppearance = baseFrog,
                equippedAccessories = EquippedAccessories.EMPTY,
                levelsCompleted = PondCollectibleCatalog.MAX_PET_UNLOCK_LEVEL,
                petCareById = devPetCareById,
                onOpenPetDetail = { critterId ->
                    showPetsDrawer = false
                    inspectedPetId = critterId
                },
                onToggleCritter = { critterId ->
                    toggleEquipPet(critterId)
                    showAllPetsLive = false
                },
                onSelectBiome = { biomeId -> selectedBiomeId = biomeId },
                onSelectSkin = { skinId -> selectedSkinId = skinId },
                onDismiss = { showPetsDrawer = false }
            )
        }
        val activeHatch = testHatchReveal
        if (activeHatch != null) {
            PetUnlockedAnimationOverlay(
                reveal = activeHatch,
                onHatchSound = { devSoundPlayer.playPetUnlocked(activeHatch.critter.rarity.ordinal) },
                onContinue = { equipInPond ->
                    if (equipInPond && activeHatch.critter.id !in equippedCritterIds) {
                        toggleEquipPet(activeHatch.critter.id)
                    }
                    testHatchReveal = null
                }
            )
        }
    }
}

@Composable
private fun DevAccessoriesAndSkinsShowcase() {
    var selectedSkinIndex by remember { mutableIntStateOf(-1) }
    var equipped by remember { mutableStateOf(EquippedAccessories.EMPTY) }

    val baseAppearance = FrogAppearance.starterPresets.first().second
    val activeSkin = PondCollectibleCatalog.skins.getOrNull(selectedSkinIndex)
    val previewAppearance = baseAppearance.withRareSkin(activeSkin?.id)

    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Live Frog Preview + Skin Selector
        item(span = { GridItemSpan(3) }) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, SproutEmerald),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ModularFrogCanvas(
                        appearance = previewAppearance,
                        equipped = equipped,
                        modifier = Modifier.size(116.dp),
                        animateIdle = true
                    )
                    Text(
                        text = activeSkin?.name ?: "Starter Emerald Frog (tap skins or gear below)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            onClick = {
                                selectedSkinIndex = -1
                                equipped = EquippedAccessories.EMPTY
                            },
                            shape = RoundedCornerShape(50),
                            color = if (selectedSkinIndex == -1) SproutEmerald else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = "Reset",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedSkinIndex == -1) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                        PondCollectibleCatalog.skins.forEachIndexed { idx, skin ->
                            val selected = idx == selectedSkinIndex
                            Surface(
                                onClick = { selectedSkinIndex = idx },
                                shape = RoundedCornerShape(50),
                                color = if (selected) BerryPlum else MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = skin.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // All Accessories Grid (tap to equip/unequip live)
        items(AccessoryCatalog.all, key = { it.id }) { acc ->
            val isEquipped = equipped.accessoryIdFor(acc.category) == acc.id
            Surface(
                onClick = {
                    equipped = if (isEquipped) {
                        equipped.withoutCategory(acc.category)
                    } else {
                        equipped.withEquipped(acc)
                    }
                },
                shape = RoundedCornerShape(16.dp),
                color = Color(acc.rarity.badgeColorHex).copy(alpha = 0.90f),
                border = BorderStroke(
                    width = if (isEquipped) 2.5.dp else 1.2.dp,
                    color = if (isEquipped) SproutEmerald else Color(acc.rarity.textColorHex).copy(alpha = 0.45f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AccessoryIconPreview(accessory = acc, size = 48.dp, animate = true)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = acc.name,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = InkCharcoal,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = acc.rarity.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = InkMuted,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun DevVisualJumpDialog(
    presets: List<DevVisualPreset>,
    currentIndex: Int,
    onSelectIndex: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Palette,
                    contentDescription = null,
                    tint = BerryPlum,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = stringResource(R.string.dev_visual_all_screens_title, presets.size),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                itemsIndexed(presets, key = { _, p -> p.name }) { idx, preset ->
                    val isCurrent = idx == currentIndex
                    val (chipBg, chipFg) = when (preset.badgeTag) {
                        "UNLOCK", "BONUS", "TROPHY", "SHOP" -> SunnyAmberSoft to SunnyAmberOnSoft
                        "ALBUM", "STAMPS", "FOOD", "FROG" -> SproutEmeraldSoft to SproutEmeraldOnSoft
                        "REVEAL", "FOIL", "MYTHIC", "ART" -> BerryPlumSoft to BerryPlumOnSoft
                        else -> SkyCeruleanSoft to SkyCeruleanOnSoft
                    }

                    Surface(
                        onClick = {
                            onSelectIndex(idx)
                            onDismiss()
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isCurrent) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        },
                        border = if (isCurrent) {
                            BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                        } else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dev_jump_visual_${preset.name}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = chipBg
                            ) {
                                Text(
                                    text = "${idx + 1}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = chipFg,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = preset.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = preset.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("dev_visual_jump_close")
            ) {
                Text(stringResource(R.string.stats_drilldown_close))
            }
        }
    )
}
