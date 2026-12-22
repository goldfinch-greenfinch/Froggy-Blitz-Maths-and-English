package com.example

import android.media.AudioManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.hasUnlockedWardrobe
import com.example.data.local.parsedEquippedAccessories
import com.example.data.local.parsedEquippedCritterIds
import com.example.data.local.resolvedActiveBiome
import com.example.data.local.resolvedFrogAppearance
import com.example.data.local.toSnapshot
import com.example.domain.curriculum.Subject
import com.example.domain.frog.EquippedAccessories
import com.example.domain.frog.FrogAppearance
import com.example.domain.gamification.DailyBonusEngine
import com.example.domain.gamification.PetCareEngine
import com.example.domain.gamification.PetCareSnapshot
import com.example.domain.gamification.PondCollectibleCatalog
import com.example.domain.gamification.SeasonalCalendar
import com.example.domain.gamification.StartupRouteDecision
import com.example.ui.components.LocalTopRightHudWidth
import com.example.ui.components.PersistentStarHudOverlay
import com.example.ui.dev.DevEnvironment
import com.example.ui.dev.DevSamplerScreen
import com.example.ui.screens.DailyRewardScreen
import com.example.ui.screens.FrogCreatorScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LoadingScreen
import com.example.ui.screens.PetDetailScreen
import com.example.ui.screens.PracticeScreen
import com.example.ui.screens.ProfilesScreen
import com.example.ui.screens.SessionSummaryScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.screens.StampBookScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.WardrobeScreen
import com.example.ui.theme.NumberSproutTheme
import com.example.ui.viewmodel.NumberSproutViewModel

const val ROUTE_LOADING = "loading"
const val ROUTE_PROFILES = "profiles"
const val ROUTE_CREATE_FROG = "create_frog"
const val ROUTE_DAILY_REWARD = "daily_reward"
const val ROUTE_HOME = "home"
const val ROUTE_PRACTICE = "practice"
const val ROUTE_SUMMARY = "summary"
const val ROUTE_STATS = "stats"
const val ROUTE_SHOP = "shop"
const val ROUTE_WARDROBE = "wardrobe"
const val ROUTE_STAMP_BOOK = "stamp_book"
const val ROUTE_EDIT_FROG = "edit_frog"
const val ROUTE_PET_DETAIL = "pet_detail/{critterId}"
const val ROUTE_DEV_SAMPLER = "dev_sampler"

fun petDetailRoute(critterId: String): String = "pet_detail/$critterId"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        volumeControlStream = AudioManager.STREAM_MUSIC
        enableEdgeToEdge()
        setContent {
            val lifecycleOwner = LocalLifecycleOwner.current
            var activeSeason by remember { mutableStateOf(SeasonalCalendar.currentSeason()) }
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        activeSeason = SeasonalCalendar.currentSeason()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
                }
            }
            NumberSproutTheme(activeSeason = activeSeason) {
                NumberSproutApp(activeSeason = activeSeason)
            }
        }
    }
}

@Composable
fun NumberSproutApp(
    viewModel: NumberSproutViewModel = viewModel(),
    activeSeason: com.example.domain.gamification.SeasonalEvent = SeasonalCalendar.currentSeason()
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                viewModel.flushActiveSessionTimestamp()
                viewModel.pauseAudioOnBackground()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val profiles by viewModel.profiles.collectAsStateWithLifecycle()
    val profilesLoaded by viewModel.profilesLoaded.collectAsStateWithLifecycle()
    val liveActiveProfile by viewModel.activeProfile.collectAsStateWithLifecycle()
    val activeProfileSnapshot by viewModel.activeProfileSnapshot.collectAsStateWithLifecycle()
    val activeProfile = liveActiveProfile ?: activeProfileSnapshot
    val starBurstEvent by viewModel.starBurstEvent.collectAsStateWithLifecycle()
    val lastDailyBonusOutcome by viewModel.lastDailyBonusOutcome.collectAsStateWithLifecycle()
    val petBondLevelUp by viewModel.petBondLevelUp.collectAsStateWithLifecycle()
    val shopEquipSparkleToken by viewModel.shopEquipSparkleToken.collectAsStateWithLifecycle()
    var hudWidthDp by remember { mutableStateOf(0.dp) }

    val hudFrogAppearance = remember(activeProfile?.avatarKey, activeProfile?.equippedSkinId) {
        activeProfile?.resolvedFrogAppearance()
    }
    val hudEquippedAccessories = remember(activeProfile?.equippedAccessories) {
        activeProfile?.parsedEquippedAccessories() ?: EquippedAccessories.EMPTY
    }

    val context = LocalContext.current
    val devToolsEnabled = remember(context) {
        DevEnvironment.isEmulatorDevToolsEnabled(context)
    }

    val showStarHud = currentRoute != null &&
        currentRoute != ROUTE_LOADING &&
        currentRoute != ROUTE_CREATE_FROG &&
        currentRoute != ROUTE_DEV_SAMPLER
    val displayedStars = when {
        currentRoute == ROUTE_CREATE_FROG -> 0
        activeProfile != null -> activeProfile.stars
        else -> profiles.sumOf { it.stars }
    }
    val displayedLevel = when {
        currentRoute == ROUTE_CREATE_FROG -> 1
        activeProfile != null -> activeProfile.levelsCompleted + 1
        profiles.isNotEmpty() -> profiles.maxOf { it.levelsCompleted } + 1
        else -> 1
    }
    val showCornerFrog = currentRoute == ROUTE_PRACTICE ||
        currentRoute == ROUTE_STAMP_BOOK ||
        currentRoute?.startsWith("pet_detail") == true

    // Ensure returning to Profiles (including via system Back) resets activeProfile so the Pond HUD reflects all frogs
    androidx.compose.runtime.LaunchedEffect(currentRoute) {
        if (currentRoute == ROUTE_PROFILES && activeProfile != null) {
            viewModel.clearActiveProfile()
        }
    }

    // Recover gracefully to Profiles if process death restores a child route with no active profile
    val requiresActiveProfile = currentRoute != null &&
        currentRoute != ROUTE_LOADING &&
        currentRoute != ROUTE_PROFILES &&
        currentRoute != ROUTE_CREATE_FROG &&
        currentRoute != ROUTE_DEV_SAMPLER
    androidx.compose.runtime.LaunchedEffect(requiresActiveProfile, activeProfile) {
        if (requiresActiveProfile && activeProfile == null) {
            navController.navigate(ROUTE_PROFILES) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    CompositionLocalProvider(LocalTopRightHudWidth provides hudWidthDp) {
    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = ROUTE_LOADING
        ) {
            composable(ROUTE_LOADING) {
                LoadingScreen(
                    isReady = profilesLoaded,
                    onFinished = {
                        val canClaimMap = profiles.associate { p ->
                            p.id to DailyBonusEngine.evaluateStatus(
                                dailyBonusStreak = p.dailyBonusStreak,
                                lastDailyBonusDate = p.lastDailyBonusDate,
                                totalDailyBonusesClaimed = p.totalDailyBonusesClaimed
                            ).canClaimToday
                        }
                        when (val decision = DailyBonusEngine.resolveStartupRoute(profiles.map { it.id }, canClaimMap)) {
                            is StartupRouteDecision.OpenDailyReward -> {
                                viewModel.selectProfile(decision.profileId, playSound = false)
                                navController.navigate(ROUTE_PROFILES) {
                                    popUpTo(ROUTE_LOADING) { inclusive = true }
                                    launchSingleTop = true
                                }
                                navController.navigate(ROUTE_HOME) {
                                    launchSingleTop = true
                                }
                                navController.navigate(ROUTE_DAILY_REWARD) {
                                    launchSingleTop = true
                                }
                            }
                            is StartupRouteDecision.OpenHome -> {
                                viewModel.selectProfile(decision.profileId, playSound = false)
                                navController.navigate(ROUTE_PROFILES) {
                                    popUpTo(ROUTE_LOADING) { inclusive = true }
                                    launchSingleTop = true
                                }
                                navController.navigate(ROUTE_HOME) {
                                    launchSingleTop = true
                                }
                            }
                            StartupRouteDecision.OpenProfiles -> {
                                navController.navigate(ROUTE_PROFILES) {
                                    popUpTo(ROUTE_LOADING) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        }
                    }
                )
            }

            composable(ROUTE_PROFILES) {
                ProfilesScreen(
                    profiles = profiles,
                    onSelectProfile = { profileId ->
                        viewModel.selectProfile(profileId)
                        val selected = profiles.find { it.id == profileId }
                        val canClaimToday = selected?.let { p ->
                            DailyBonusEngine.evaluateStatus(
                                dailyBonusStreak = p.dailyBonusStreak,
                                lastDailyBonusDate = p.lastDailyBonusDate,
                                totalDailyBonusesClaimed = p.totalDailyBonusesClaimed
                            ).canClaimToday
                        } ?: false
                        navController.navigate(ROUTE_HOME) {
                            launchSingleTop = true
                        }
                        if (canClaimToday) {
                            navController.navigate(ROUTE_DAILY_REWARD) {
                                launchSingleTop = true
                            }
                        }
                    },
                    onOpenCreateProfile = {
                        viewModel.playTapSound()
                        navController.navigate(ROUTE_CREATE_FROG) {
                            launchSingleTop = true
                        }
                    },
                    onOpenEditProfile = { profileId ->
                        viewModel.selectProfile(profileId)
                        navController.navigate(ROUTE_EDIT_FROG) {
                            launchSingleTop = true
                        }
                    },
                    onDeleteProfile = { profileId ->
                        viewModel.deleteProfile(profileId)
                    },
                    onTapSound = { viewModel.playTapSound() },
                    onBackSound = { viewModel.playBackNavSound() },
                    onOpenDevSampler = if (devToolsEnabled) {
                        {
                            viewModel.playTapSound()
                            navController.navigate(ROUTE_DEV_SAMPLER) { launchSingleTop = true }
                        }
                    } else null
                )
            }

            composable(ROUTE_CREATE_FROG) {
                var isCreating by remember { mutableStateOf(false) }
                FrogCreatorScreen(
                    title = stringResource(R.string.create_profile_title),
                    confirmLabel = stringResource(R.string.create_profile_save),
                    initialName = "",
                    initialAppearance = FrogAppearance.initialStarterPresets.first().second,
                    equippedAccessories = EquippedAccessories.EMPTY,
                    isInitialCreation = true,
                    levelsCompleted = 0,
                    onTapSound = { viewModel.playTapSound() },
                    onTabSwitchSound = { viewModel.playTabSwitchSound() },
                    onEquipSound = { viewModel.playEquipSound() },
                    onFrogHopSound = { viewModel.playFrogHopSound() },
                    onLockedBumpSound = { viewModel.playLockedBumpSound() },
                    onBack = {
                        if (!isCreating) {
                            viewModel.playBackNavSound()
                            navController.popBackStack()
                        }
                    },
                    onConfirm = { name, appearance ->
                        val cleanName = name.trim()
                        if (isCreating || cleanName.isEmpty()) return@FrogCreatorScreen
                        isCreating = true
                        viewModel.createProfile(cleanName, appearance.toKey()) {
                            navController.navigate(ROUTE_HOME) {
                                popUpTo(ROUTE_PROFILES) { inclusive = false }
                                launchSingleTop = true
                            }
                            navController.navigate(ROUTE_DAILY_REWARD) {
                                launchSingleTop = true
                            }
                        }
                    }
                )
            }

            composable(ROUTE_DAILY_REWARD) {
                val profile = activeProfile
                if (profile != null) {
                    val dailyBonusStatus = remember(
                        profile.dailyBonusStreak,
                        profile.lastDailyBonusDate,
                        profile.totalDailyBonusesClaimed
                    ) {
                        DailyBonusEngine.evaluateStatus(
                            dailyBonusStreak = profile.dailyBonusStreak,
                            lastDailyBonusDate = profile.lastDailyBonusDate,
                            totalDailyBonusesClaimed = profile.totalDailyBonusesClaimed
                        )
                    }
                    DailyRewardScreen(
                        profile = profile,
                        status = dailyBonusStatus,
                        activeSeason = activeSeason,
                        claimOutcome = lastDailyBonusOutcome,
                        onClaimToday = { viewModel.claimDailyBonus() },
                        onContinueToPond = {
                            viewModel.playTapSound()
                            viewModel.dismissDailyBonusOutcome()
                            val popped = navController.popBackStack(ROUTE_HOME, inclusive = false)
                            if (!popped) {
                                navController.navigate(ROUTE_HOME) { launchSingleTop = true }
                            }
                        },
                        onSwitchProfile = {
                            viewModel.playBackNavSound()
                            viewModel.dismissDailyBonusOutcome()
                            viewModel.clearActiveProfile()
                            val popped = navController.popBackStack(ROUTE_PROFILES, inclusive = false)
                            if (!popped) {
                                navController.navigate(ROUTE_PROFILES) {
                                    popUpTo(0) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        }
                    )
                }
            }

            composable(ROUTE_HOME) {
                val profile = activeProfile
                val activeProgress by viewModel.activeProgress.collectAsStateWithLifecycle()
                val activeAchievements by viewModel.activeAchievements.collectAsStateWithLifecycle()
                val activeCollectedStamps by viewModel.activeCollectedStamps.collectAsStateWithLifecycle()
                val activeUnlockedCollectibles by viewModel.activeUnlockedCollectibles.collectAsStateWithLifecycle()
                val activePetCareStates by viewModel.activePetCareStates.collectAsStateWithLifecycle()
                val unlockedCollectibleIds = remember(activeUnlockedCollectibles) {
                    activeUnlockedCollectibles.map { it.collectibleId }.toSet()
                }
                val petCareById = remember(activePetCareStates) {
                    activePetCareStates.associate { it.critterId to it.toSnapshot() }
                }
                if (profile != null) {
                    val dailyBonusStatus = remember(
                        profile.dailyBonusStreak,
                        profile.lastDailyBonusDate,
                        profile.totalDailyBonusesClaimed
                    ) {
                        DailyBonusEngine.evaluateStatus(
                            dailyBonusStreak = profile.dailyBonusStreak,
                            lastDailyBonusDate = profile.lastDailyBonusDate,
                            totalDailyBonusesClaimed = profile.totalDailyBonusesClaimed
                        )
                    }
                    HomeScreen(
                        profile = profile,
                        progressList = activeProgress,
                        achievementCount = activeAchievements.size,
                        stampCount = activeCollectedStamps.size,
                        unlockedCollectibleIds = unlockedCollectibleIds,
                        petCareById = petCareById,
                        activeSeason = activeSeason,
                        dailyBonusStatus = dailyBonusStatus,
                        dailyBonusClaimOutcome = lastDailyBonusOutcome,
                        onClaimDailyBonus = { viewModel.claimDailyBonus() },
                        onDismissDailyBonusOutcome = { viewModel.dismissDailyBonusOutcome() },
                        onOpenDailyReward = {
                            navController.navigate(ROUTE_DAILY_REWARD) { launchSingleTop = true }
                        },
                        onStartMaths = {
                            viewModel.startPracticeSession(Subject.MATHS) {
                                navController.navigate(ROUTE_PRACTICE) { launchSingleTop = true }
                            }
                        },
                        onStartEnglish = {
                            viewModel.startPracticeSession(Subject.ENGLISH) {
                                navController.navigate(ROUTE_PRACTICE) { launchSingleTop = true }
                            }
                        },
                        onOpenStampBook = {
                            viewModel.playTapSound()
                            navController.navigate(ROUTE_STAMP_BOOK) { launchSingleTop = true }
                        },
                        onOpenStats = {
                            viewModel.playTapSound()
                            navController.navigate(ROUTE_STATS) { launchSingleTop = true }
                        },
                        onOpenWardrobe = {
                            viewModel.playTapSound()
                            navController.navigate(ROUTE_WARDROBE) { launchSingleTop = true }
                        },
                        onEditFrog = {
                            viewModel.playFrogHopSound()
                            navController.navigate(ROUTE_EDIT_FROG) { launchSingleTop = true }
                        },
                        onOpenPetDetail = { critterId ->
                            viewModel.playTapSound()
                            navController.navigate(petDetailRoute(critterId)) { launchSingleTop = true }
                        },
                        onSwitchProfile = {
                            viewModel.playBackNavSound()
                            viewModel.clearActiveProfile()
                            navController.popBackStack(ROUTE_PROFILES, inclusive = false)
                        },
                        onToggleSound = {
                            viewModel.toggleSound()
                        },
                        onToggleTts = {
                            viewModel.toggleTts()
                        },
                        onToggleCritter = { critterId ->
                            viewModel.toggleEquipCritter(critterId)
                        },
                        onSelectBiome = { biomeId ->
                            viewModel.selectPondBiome(biomeId)
                        },
                        onSelectSkin = { skinId ->
                            viewModel.selectRareSkin(skinId)
                        },
                        onPondSplashSound = { viewModel.playPondSplashSound() },
                        onTapSound = { viewModel.playTapSound() },
                        onTabSwitchSound = { viewModel.playTabSwitchSound() },
                        onLockedBumpSound = { viewModel.playLockedBumpSound() },
                        onBackSound = { viewModel.playBackNavSound() },
                        onOpenDevSampler = if (devToolsEnabled) {
                            {
                                viewModel.playTapSound()
                                navController.navigate(ROUTE_DEV_SAMPLER) { launchSingleTop = true }
                            }
                        } else null
                    )
                }
            }

            composable(
                route = ROUTE_PET_DETAIL,
                arguments = listOf(navArgument("critterId") { type = NavType.StringType })
            ) { entry ->
                val profile = activeProfile
                val initialCritterId = entry.arguments?.getString("critterId").orEmpty()
                val activeUnlockedCollectibles by viewModel.activeUnlockedCollectibles.collectAsStateWithLifecycle()
                val activePetCareStates by viewModel.activePetCareStates.collectAsStateWithLifecycle()
                val activeUnlockedPetFoods by viewModel.activeUnlockedPetFoods.collectAsStateWithLifecycle()
                val unlockedIds = remember(activeUnlockedCollectibles) {
                    activeUnlockedCollectibles.map { it.collectibleId }.toSet()
                }
                val unlockedFoodIds = remember(activeUnlockedPetFoods) {
                    activeUnlockedPetFoods.map { it.foodId }.toSet()
                }
                val unlockedCritters = remember(unlockedIds) {
                    PondCollectibleCatalog.critters.filter { it.id in unlockedIds }
                }
                val petCareById = remember(activePetCareStates) {
                    activePetCareStates.associate { it.critterId to it.toSnapshot() }
                }
                var selectedCritterId by remember(initialCritterId) { mutableStateOf(initialCritterId) }
                val activeCritter = remember(selectedCritterId, unlockedCritters) {
                    PondCollectibleCatalog.critterById(selectedCritterId)
                        ?: unlockedCritters.firstOrNull()
                        ?: PondCollectibleCatalog.critters.first()
                }
                val equippedIds = remember(profile?.equippedCritterIds) {
                    profile?.parsedEquippedCritterIds().orEmpty()
                }
                val activeBiome = remember(profile?.equippedBiomeId, activeSeason) {
                    profile?.resolvedActiveBiome(activeSeason) ?: PondCollectibleCatalog.biomes.first()
                }
                if (profile != null) {
                    PetDetailScreen(
                        critter = activeCritter,
                        careSnapshot = petCareById[activeCritter.id]
                            ?: PetCareEngine.defaultSnapshot(activeCritter.id),
                        biome = activeBiome,
                        isEquippedInPond = activeCritter.id in equippedIds,
                        unlockedCritters = unlockedCritters,
                        petCareById = petCareById,
                        unlockedFoodIds = unlockedFoodIds,
                        bondLevelUp = petBondLevelUp?.takeIf { it.critterId == activeCritter.id },
                        onDismissBondLevelUp = { viewModel.dismissPetBondLevelUp() },
                        onSelectOtherPet = { otherId -> selectedCritterId = otherId },
                        onRenamePet = { newName -> viewModel.renamePet(activeCritter.id, newName) },
                        onSelectFood = { foodId -> viewModel.selectPetFood(activeCritter.id, foodId) },
                        onFeedPet = { foodId -> viewModel.feedPet(activeCritter.id, foodId) },
                        onPetCuddle = { viewModel.cuddlePet(activeCritter.id) },
                        onCleanPet = { viewModel.cleanPet(activeCritter.id) },
                        onToggleEquipInPond = { viewModel.toggleEquipCritter(activeCritter.id) },
                        onScrubSound = { viewModel.playPetScrubSound() },
                        onShowerSpraySound = { viewModel.playPetShowerSpraySound() },
                        onHeartPopSound = { viewModel.playPetHeartPopSound() },
                        onTapSound = { viewModel.playTapSound() },
                        onTabSwitchSound = { viewModel.playTabSwitchSound() },
                        onLockedBumpSound = { viewModel.playLockedBumpSound() },
                        onBackSound = { viewModel.playBackNavSound() },
                        onBack = {
                            viewModel.playBackNavSound()
                            navController.popBackStack()
                        }
                    )
                }
            }

            composable(ROUTE_EDIT_FROG) {
                val profile = activeProfile
                if (profile != null) {
                    val initialAppearance = remember(profile.avatarKey) { FrogAppearance.fromKey(profile.avatarKey) }
                    val equipped = remember(profile.equippedAccessories) { profile.parsedEquippedAccessories() }
                    FrogCreatorScreen(
                        title = "Edit ${profile.name}'s Frog",
                        confirmLabel = "Save Frog!",
                        initialName = profile.name,
                        initialAppearance = initialAppearance,
                        equippedAccessories = equipped,
                        canOpenWardrobe = profile.hasUnlockedWardrobe(),
                        isInitialCreation = false,
                        levelsCompleted = profile.levelsCompleted,
                        preservedAppearance = initialAppearance,
                        onTapSound = { viewModel.playTapSound() },
                        onTabSwitchSound = { viewModel.playTabSwitchSound() },
                        onEquipSound = { viewModel.playEquipSound() },
                        onFrogHopSound = { viewModel.playFrogHopSound() },
                        onLockedBumpSound = { viewModel.playLockedBumpSound() },
                        onOpenWardrobe = { draftName, draftAppearance ->
                            viewModel.playTapSound()
                            val safeName = draftName.trim().ifEmpty { profile.name }
                            viewModel.updateProfileDetails(profile.id, safeName, draftAppearance.toKey())
                            navController.navigate(ROUTE_WARDROBE) { launchSingleTop = true }
                        },
                        onBack = {
                            viewModel.playBackNavSound()
                            navController.popBackStack()
                        },
                        onConfirm = { newName, appearance ->
                            viewModel.updateProfileDetails(profile.id, newName, appearance.toKey())
                            navController.popBackStack()
                        }
                    )
                }
            }

            composable(ROUTE_PRACTICE) {
                val practiceState by viewModel.practiceState.collectAsStateWithLifecycle()
                val isSpeaking by viewModel.isSpeaking.collectAsStateWithLifecycle()
                val activeBiome = remember(activeProfile?.equippedBiomeId, activeSeason) {
                    activeProfile?.resolvedActiveBiome(activeSeason) ?: PondCollectibleCatalog.biomes.first()
                }
                PracticeScreen(
                    state = practiceState,
                    soundEnabled = activeProfile?.soundEnabled ?: true,
                    ttsEnabled = activeProfile?.ttsEnabled ?: true,
                    isSpeaking = isSpeaking,
                    playerKeys = activeProfile?.keys ?: 0,
                    starBalance = activeProfile?.stars ?: 0,
                    frogName = activeProfile?.name ?: "Your Frog",
                    activeBiome = activeBiome,
                    frogAppearance = hudFrogAppearance ?: FrogAppearance.starterPresets.first().second,
                    equippedAccessories = hudEquippedAccessories,
                    onAppendDigit = { viewModel.appendKeypadInput(it) },
                    onBackspace = { viewModel.backspaceKeypad() },
                    onSubmitKeypad = { viewModel.submitKeypadAnswer() },
                    onSubmitChoice = { viewModel.submitChoice(it) },
                    onTapBankTile = { viewModel.toggleScrambleTile(it) },
                    onRemovePlacedSlot = { viewModel.removePlacedSlot(it) },
                    onBackspaceTile = { viewModel.backspaceTile() },
                    onClearTiles = { viewModel.clearSelectedTiles() },
                    onSubmitAssembledTiles = { viewModel.submitAssembledTiles() },
                    onTapWord = { viewModel.submitTappedWord(it) },
                    onTapPunctuationGap = { viewModel.submitPunctuationGap(it) },
                    onSpeakPrompt = { slow -> viewModel.speakCurrentPrompt(slow) },
                    onSpeakSentence = { viewModel.speakCurrentSentence() },
                    onSpeakQuestion = { viewModel.speakCurrentQuestion() },
                    onUseHint = { viewModel.useHintForCurrentQuestion() },
                    onSkipCorrectAutoAdvance = { viewModel.skipCorrectAutoAdvance() },
                    onDismissTopicNotice = { viewModel.dismissTopicNotice() },
                    onDismissBatchedRewards = { viewModel.dismissBatchedRewardsAndContinue() },
                    onContinueAfterFeedback = { viewModel.continueAfterFeedback() },
                    onVisitShop = {
                        viewModel.openShopFromMilestone {
                            navController.navigate(ROUTE_SHOP) { launchSingleTop = true }
                        }
                    },
                    onSkipShop = {
                        viewModel.skipShopAndContinuePractice()
                    },
                    onPullSlotLever = { viewModel.pullSlotMachineLever() },
                    onSlotReelTick = { viewModel.onSlotReelTick() },
                    onSlotRevealComplete = { viewModel.onSlotRevealComplete(it) },
                    onContinueFromSlot = { viewModel.continueFromSlotMachine() },
                    onUnlockChest = { viewModel.unlockPracticeChest() },
                    onContinueFromChest = { viewModel.continueFromPracticeChest() },
                    onPickLilyPad = { viewModel.pickLuckyLilyPad(it) },
                    onContinueFromLilyPad = { viewModel.continueFromLilyPad() },
                    onHopNextFrogPad = { viewModel.hopNextFrogPad() },
                    onBankFrogHopPot = { viewModel.bankFrogHopPot() },
                    onContinueFromFrogHop = { viewModel.continueFromFrogHop() },
                    onSpinTadpoleWheel = { viewModel.spinTadpoleWheel() },
                    onWheelTick = { viewModel.onWheelTick(it) },
                    onTadpoleWheelRevealComplete = { viewModel.onTadpoleWheelRevealComplete(it) },
                    onContinueFromTadpoleWheel = { viewModel.continueFromTadpoleWheel() },
                    onFlyCaughtSound = { viewModel.playFlyCatchSound(it) },
                    onFinishFlyFrenzy = { viewModel.completeFlyFrenzy(it) },
                    onContinueFromFlyFrenzy = { viewModel.continueFromFlyFrenzy() },
                    onPredatorRepelSound = { viewModel.playPredatorRepelSound() },
                    onSpawnEatenSound = { viewModel.playSpawnEatenSound() },
                    onFinishFrogspawnDefence = { viewModel.completeFrogspawnDefence(it) },
                    onContinueFromFrogspawnDefence = { viewModel.continueFromFrogspawnDefence() },
                    onGemCollectedSound = { viewModel.playGemCollectSound(it) },
                    onLogBonkSound = { viewModel.playLogBonkSound() },
                    onFinishTadpoleDash = { viewModel.completeTadpoleDash(it) },
                    onContinueFromTadpoleDash = { viewModel.continueFromTadpoleDash() },
                    onChorusPadSound = { viewModel.playChorusPadSound(it) },
                    onChorusRoundClearSound = { viewModel.playChorusRoundClearSound(it) },
                    onChorusWrongSound = { viewModel.playWrongSound() },
                    onFinishCroakChorus = { viewModel.completeCroakChorus(it) },
                    onContinueFromCroakChorus = { viewModel.continueFromCroakChorus() },
                    onLeapJumpSound = { viewModel.playLeapJumpSound(it) },
                    onLeapLandSound = { viewModel.playLeapLandSound(it) },
                    onLeapSplashSound = { viewModel.playFrogHopSplashSound() },
                    onFinishLilyPadLeap = { viewModel.completeLilyPadLeap(it) },
                    onContinueFromLilyPadLeap = { viewModel.continueFromLilyPadLeap() },
                    onPebbleSkipSound = { viewModel.playPebbleSkipSound(it) },
                    onPebbleTargetHitSound = { viewModel.playGemCollectSound(it) },
                    onPebbleReedBumpSound = { viewModel.playLogBonkSound() },
                    onFinishPebbleSkim = { viewModel.completePebbleSkim(it) },
                    onContinueFromPebbleSkim = { viewModel.continueFromPebbleSkim() },
                    onFireflyChimeSound = { viewModel.playFireflyChimeSound(it) },
                    onFireflyRoundClearSound = { viewModel.playChorusRoundClearSound(it) },
                    onFireflyWrongSound = { viewModel.playWrongSound() },
                    onFinishFireflyConnect = { viewModel.completeFireflyConnect(it) },
                    onContinueFromFireflyConnect = { viewModel.continueFromFireflyConnect() },
                    onOpenSeasonalSurprise = { viewModel.openSeasonalSurprise() },
                    onContinueFromSeasonalSurprise = { viewModel.continueFromSeasonalSurprise() },
                    onStampSlamSound = { viewModel.playStampSlamSound(it) },
                    onDismissStampReveal = { viewModel.dismissPracticeStampReveal() },
                    onPetUnlockedSound = { viewModel.playPetUnlockedSound(it) },
                    onDismissPetReveal = { equipInPond -> viewModel.dismissPetReveal(equipInPond) },
                    onFoodUnlockedSound = { viewModel.playFoodUnlockedSound(it) },
                    onDismissFoodUnlock = { viewModel.dismissFoodUnlockReveal() },
                    onFrogRewardUnlockedSound = { viewModel.playFrogRewardUnlockedSound(it) },
                    onDismissFrogReward = { equipNow -> viewModel.dismissFrogRewardReveal(equipNow) },
                    onDismissSetBonus = { viewModel.dismissSetBonusCelebration() },
                    onPickBirthdayGift = { index -> viewModel.pickBirthdayGift(index) },
                    onClaimBirthdayGift = { equipIfPossible -> viewModel.claimBirthdayGiftAndContinue(equipIfPossible) },
                    onToggleSound = { viewModel.toggleSound() },
                    onToggleTts = { viewModel.toggleTts() },
                    miniGameSounds = com.example.ui.components.MiniGameSoundHooks(
                        onUiTap = { viewModel.playTapSound() },
                        onHopSafe = { step -> viewModel.playFrogHopSafeSound(step) },
                        onHopSplash = { viewModel.playFrogHopSplashSound() },
                        onLilyFlip = { viewModel.playPondSplashSound() },
                        onLilyWin = { viewModel.playStarWinSound(2) },
                        onChestUnlock = { viewModel.playChestUnlockSound() },
                        onChestLocked = { viewModel.playLockedBumpSound() },
                        onSeasonalOpen = { viewModel.playSeasonalSurpriseOpenSound() },
                        onSeasonalTap = { viewModel.playTapSound() },
                        onBalloonPop = { viewModel.playBirthdayBalloonPopSound() },
                        onCountdownTick = { isGo -> viewModel.playCountdownTickSound(isGo) }
                    ),
                    onFinishSession = {
                        viewModel.finishPracticeSession { hasSummary ->
                            if (hasSummary) {
                                navController.navigate(ROUTE_SUMMARY) {
                                    popUpTo(ROUTE_HOME) { inclusive = false }
                                    launchSingleTop = true
                                }
                            } else {
                                navController.popBackStack(ROUTE_HOME, inclusive = false)
                            }
                        }
                    }
                )
            }

            composable(ROUTE_SHOP) {
                val profile = activeProfile
                val shopState by viewModel.shopState.collectAsStateWithLifecycle()
                if (profile != null) {
                    ShopScreen(
                        profile = profile,
                        shopState = shopState,
                        equipSparkleToken = shopEquipSparkleToken,
                        onPreviewItem = { viewModel.selectShopPreview(it) },
                        onBuyItem = { viewModel.buyShopAccessory(it, equipImmediately = false) },
                        onBuyAndEquipItem = { viewModel.buyShopAccessory(it, equipImmediately = true) },
                        onToggleEquipItem = { viewModel.toggleEquipAccessory(it) },
                        onOpenWardrobe = {
                            viewModel.playTapSound()
                            navController.navigate(ROUTE_WARDROBE) { launchSingleTop = true }
                        },
                        onContinueNextLevel = {
                            viewModel.leaveShopAndContinuePractice {
                                navController.popBackStack(ROUTE_PRACTICE, inclusive = false)
                            }
                        },
                        onFrogRewardSound = { viewModel.playFrogRewardUnlockedSound(it) },
                        onFrogHopSound = { viewModel.playFrogHopSound() },
                        onDismissRewardReveal = { equipNow -> viewModel.dismissShopRewardReveal(equipNow) }
                    )
                }
            }

            composable(ROUTE_WARDROBE) {
                val profile = activeProfile
                if (profile != null) {
                    WardrobeScreen(
                        profile = profile,
                        onToggleEquip = { viewModel.toggleEquipAccessory(it) },
                        onUnequipCategory = { viewModel.unequipCategory(it) },
                        onTabSwitchSound = { viewModel.playTabSwitchSound() },
                        onFrogHopSound = { viewModel.playFrogHopSound() },
                        onLockedBumpSound = { viewModel.playLockedBumpSound() },
                        onBack = {
                            viewModel.playBackNavSound()
                            navController.popBackStack()
                        }
                    )
                }
            }

            composable(ROUTE_STAMP_BOOK) {
                val profile = activeProfile
                val activeProgress by viewModel.activeProgress.collectAsStateWithLifecycle()
                val activeAchievements by viewModel.activeAchievements.collectAsStateWithLifecycle()
                val activeCollectedStamps by viewModel.activeCollectedStamps.collectAsStateWithLifecycle()
                val activeClaimedSetBonuses by viewModel.activeClaimedSetBonuses.collectAsStateWithLifecycle()
                val claimedSetBonusRarities = remember(activeClaimedSetBonuses) {
                    activeClaimedSetBonuses.map { it.rarityId }.toSet()
                }
                val unlockedAchievementIds = remember(activeAchievements) {
                    activeAchievements.map { it.achievementId }.toSet()
                }
                if (profile != null) {
                    StampBookScreen(
                        profile = profile,
                        collectedStamps = activeCollectedStamps,
                        progressList = activeProgress,
                        unlockedAchievementIds = unlockedAchievementIds,
                        claimedSetBonusRarities = claimedSetBonusRarities,
                        onPlayStampCroak = { viewModel.playStampCroak(it) },
                        onTapSound = { viewModel.playTapSound() },
                        onTabSwitchSound = { viewModel.playTabSwitchSound() },
                        onLockedBumpSound = { viewModel.playLockedBumpSound() },
                        onBackSound = { viewModel.playBackNavSound() },
                        onBack = {
                            viewModel.playBackNavSound()
                            navController.popBackStack()
                        }
                    )
                }
            }

            composable(ROUTE_SUMMARY) {
                val profile = activeProfile
                val summary by viewModel.lastSummary.collectAsStateWithLifecycle()
                androidx.compose.runtime.LaunchedEffect(profile, summary) {
                    if (profile != null && summary == null) {
                        navController.popBackStack(ROUTE_HOME, inclusive = false)
                    }
                }
                if (profile != null && summary != null) {
                    SessionSummaryScreen(
                        profile = profile,
                        summary = summary!!,
                        onFrogHopSound = { viewModel.playFrogHopSound() },
                        onPlayAgain = {
                            viewModel.startPracticeSession(summary!!.subject) {
                                navController.navigate(ROUTE_PRACTICE) {
                                    popUpTo(ROUTE_HOME) { inclusive = false }
                                    launchSingleTop = true
                                }
                            }
                        },
                        onBackHome = {
                            viewModel.playBackNavSound()
                            navController.popBackStack(ROUTE_HOME, inclusive = false)
                        }
                    )
                }
            }

            composable(ROUTE_STATS) {
                val profile = activeProfile
                val activeProgress by viewModel.activeProgress.collectAsStateWithLifecycle()
                val activeAchievements by viewModel.activeAchievements.collectAsStateWithLifecycle()
                val activeCollectedStamps by viewModel.activeCollectedStamps.collectAsStateWithLifecycle()
                val recentSessions by viewModel.recentSessions.collectAsStateWithLifecycle()
                val drillDownAttempts by viewModel.drillDownAttempts.collectAsStateWithLifecycle()
                val miniGameStats by viewModel.activeMiniGameStats.collectAsStateWithLifecycle()
                if (profile != null) {
                    StatsScreen(
                        profile = profile,
                        progressList = activeProgress,
                        achievements = activeAchievements,
                        recentSessions = recentSessions,
                        drillDownAttempts = drillDownAttempts,
                        miniGameStats = miniGameStats,
                        collectedStampsCount = activeCollectedStamps.size,
                        onOpenStampBook = {
                            viewModel.playTapSound()
                            navController.navigate(ROUTE_STAMP_BOOK) { launchSingleTop = true }
                        },
                        onSelectCategoryForDrillDown = { catId ->
                            viewModel.setDrillDownCategory(catId)
                        },
                        onStartFocusedTopic = { subject, catId ->
                            viewModel.startPracticeSession(subject, catId) {
                                navController.navigate(ROUTE_PRACTICE) { launchSingleTop = true }
                            }
                        },
                        onTapSound = { viewModel.playTapSound() },
                        onTabSwitchSound = { viewModel.playTabSwitchSound() },
                        onBackSound = { viewModel.playBackNavSound() },
                        onBack = {
                            viewModel.playBackNavSound()
                            navController.popBackStack()
                        }
                    )
                }
            }

            if (devToolsEnabled) {
                composable(ROUTE_DEV_SAMPLER) {
                    DevSamplerScreen(
                        onClose = { navController.popBackStack() }
                    )
                }
            }
        }

        // Always-visible Top-Right Current Level, Star Counter, Key Counter & Flying Star Animations
        PersistentStarHudOverlay(
            starCount = displayedStars,
            currentLevel = displayedLevel,
            keyCount = if (currentRoute == ROUTE_CREATE_FROG) 0 else activeProfile?.keys ?: 0,
            visible = showStarHud,
            starBurstEvent = starBurstEvent,
            onBurstConsumed = { viewModel.consumeStarBurst(it) },
            frogAppearance = if (showCornerFrog) hudFrogAppearance else null,
            equippedAccessories = hudEquippedAccessories,
            labelPrefix = if (currentRoute == ROUTE_PROFILES) "Pond Total" else null,
            onHudWidthMeasured = { hudWidthDp = it }
        )
    }
    }
}
