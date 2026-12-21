package com.example.ui.dev

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.SoundEffectsPlayer
import com.example.data.local.CategoryProgressEntity
import com.example.data.local.ChildProfileEntity
import com.example.data.local.MiniGameStatEntity
import com.example.data.local.SessionRecordEntity
import com.example.data.local.UnlockedAchievementEntity
import com.example.data.local.parsedEquippedAccessories
import com.example.data.local.parsedOwnedAccessories
import com.example.domain.curriculum.CurriculumRegistry
import com.example.domain.curriculum.Subject
import com.example.domain.frog.AccessoryCatalog
import com.example.domain.frog.AccessoryRarity
import com.example.domain.frog.EquippedAccessories
import com.example.domain.frog.FrogAppearance
import com.example.domain.frog.FrogBodyStyle
import com.example.domain.frog.FrogColorPalette
import com.example.domain.frog.FrogCustomizationTab
import com.example.domain.frog.FrogEyeStyle
import com.example.domain.frog.FrogHeadStyle
import com.example.domain.frog.FrogLegStyle
import com.example.domain.frog.FrogMouthStyle
import com.example.domain.frog.FrogPattern
import com.example.domain.frog.FrogTexture
import com.example.domain.frog.FrogTraitUnlockEvent
import com.example.domain.gamification.DailyBonusClaimOutcome
import com.example.domain.gamification.DailyBonusEngine
import com.example.domain.gamification.FrogStampCatalog
import com.example.domain.gamification.PetCareAction
import com.example.domain.gamification.PetCareEngine
import com.example.domain.gamification.PetCareSnapshot
import com.example.domain.gamification.PetFoodCatalog
import com.example.domain.gamification.PetFoodItem
import com.example.domain.gamification.PondCollectibleCatalog
import com.example.domain.gamification.SeasonalEncounterEngine
import com.example.domain.gamification.SeasonalEvent
import com.example.domain.gamification.StampRarity
import com.example.domain.model.EnglishVisual
import com.example.domain.model.QuestionVisual
import com.example.ui.components.DailyBonusModal
import com.example.ui.components.EnglishVisualContent
import com.example.ui.components.FrogRewardUnlockedOverlay
import com.example.ui.components.FrogStampArtwork
import com.example.ui.components.FrogStampSealEmblem
import com.example.ui.components.GoldStarTreasureEmblem
import com.example.ui.components.LilyPadEmblemIcon
import com.example.ui.components.ModularFrogCanvas
import com.example.ui.components.MysteryPondShopBadge
import com.example.ui.components.OrnatePondKeyEmblem
import com.example.ui.components.PendingFoodUnlockReveal
import com.example.ui.components.PendingFrogRewardReveal
import com.example.ui.components.PondBiomeBackdrop
import com.example.ui.components.PendingPetReveal
import com.example.ui.components.PersistentStarHudOverlay
import com.example.ui.components.QuestionVisualCanvas
import com.example.ui.components.PetFoodUnlockedOverlay
import com.example.ui.components.SeasonalSurpriseArtwork
import com.example.ui.components.PetTreatIcon
import com.example.ui.components.PetUnlockedAnimationOverlay
import com.example.ui.components.PondCollectiblePreviewBadge
import com.example.ui.components.StampSetMedallionArtwork
import com.example.ui.components.WaterSplashEmblem
import com.example.ui.screens.DailyRewardScreen
import com.example.ui.screens.FrogCreatorScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LoadingScreen
import com.example.ui.screens.PetDetailScreen
import com.example.ui.screens.ProfilesScreen
import com.example.ui.screens.SessionSummaryScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.WardrobeScreen
import com.example.ui.theme.BerryPlum
import com.example.ui.theme.FrogGold
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.InkMuted
import com.example.ui.theme.SkyCerulean
import com.example.ui.theme.SproutEmerald
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.SunnyAmberOnSoft
import com.example.ui.theme.SunnyAmberSoft
import com.example.ui.viewmodel.CategoryDiffUi
import com.example.ui.viewmodel.SessionSummaryUiState
import com.example.ui.viewmodel.ShopUiState
import com.example.ui.viewmodel.StarBurstEvent

@Composable
internal fun DevPetFoodUnlockOverlayPreview(
    onFoodUnlockedSound: (Int) -> Unit,
    onAdvanceNext: () -> Unit
) {
    val foods = remember { PetFoodCatalog.unlockableFoods }
    var selectedIdx by remember { mutableIntStateOf(0) }
    var replayKey by remember { mutableIntStateOf(0) }
    val currentFood = foods[selectedIdx.coerceIn(0, foods.lastIndex)]

    Column(modifier = Modifier.fillMaxSize()) {
        DevInlineSwitcherBar(
            items = foods.mapIndexed { i, f -> "${i + 1}. ${f.shortLabel} (${f.rarity.label})" },
            selectedIndex = selectedIdx,
            onSelect = {
                selectedIdx = it
                replayKey += 1
            }
        )
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            key("${currentFood.id}_$replayKey") {
                PetFoodUnlockedOverlay(
                    reveal = PendingFoodUnlockReveal(
                        food = currentFood,
                        sourceLabel = "Royal Sunken Chest"
                    ),
                    onUnlockSound = { onFoodUnlockedSound(currentFood.rarity.ordinal) },
                    onDismiss = {
                        selectedIdx = (selectedIdx + 1) % foods.size
                        replayKey += 1
                    }
                )
            }
        }
    }
}

@Composable
internal fun DevFrogAccessoryUnlockPreview(
    onFrogRewardSound: (Int) -> Unit
) {
    val sampleAccessories = remember {
        AccessoryRarity.entries.mapNotNull { rarity ->
            AccessoryCatalog.all.firstOrNull { it.rarity == rarity }
        }
    }
    var selectedIdx by remember { mutableIntStateOf(0) }
    var replayKey by remember { mutableIntStateOf(0) }
    val current = sampleAccessories[selectedIdx.coerceIn(0, sampleAccessories.lastIndex)]
    val frogAppearance = remember { FrogAppearance.starterPresets.first().second }

    Column(modifier = Modifier.fillMaxSize()) {
        DevInlineSwitcherBar(
            items = sampleAccessories.map { "${it.rarity.label}: ${it.name}" },
            selectedIndex = selectedIdx,
            onSelect = {
                selectedIdx = it
                replayKey += 1
            }
        )
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            key("${current.id}_$replayKey") {
                FrogRewardUnlockedOverlay(
                    reveal = PendingFrogRewardReveal.Accessory(
                        accessory = current,
                        sourceLabel = "Sunken Royal Chest"
                    ),
                    frogAppearance = frogAppearance,
                    equippedAccessories = EquippedAccessories.EMPTY,
                    onUnlockSound = onFrogRewardSound,
                    onDismiss = {
                        selectedIdx = (selectedIdx + 1) % sampleAccessories.size
                        replayKey += 1
                    }
                )
            }
        }
    }
}

@Composable
internal fun DevFrogSkinUnlockPreview(
    onFrogRewardSound: (Int) -> Unit
) {
    val skins = remember { PondCollectibleCatalog.skins }
    var selectedIdx by remember { mutableIntStateOf(0) }
    var replayKey by remember { mutableIntStateOf(0) }
    val current = skins[selectedIdx.coerceIn(0, skins.lastIndex)]
    val frogAppearance = remember { FrogAppearance.starterPresets.first().second }

    Column(modifier = Modifier.fillMaxSize()) {
        DevInlineSwitcherBar(
            items = skins.map { "${it.rarity.label}: ${it.name}" },
            selectedIndex = selectedIdx,
            onSelect = {
                selectedIdx = it
                replayKey += 1
            }
        )
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            key("${current.id}_$replayKey") {
                FrogRewardUnlockedOverlay(
                    reveal = PendingFrogRewardReveal.Skin(
                        skin = current,
                        sourceLabel = "Tadpole Wheel"
                    ),
                    frogAppearance = frogAppearance,
                    equippedAccessories = EquippedAccessories.EMPTY,
                    onUnlockSound = onFrogRewardSound,
                    onDismiss = {
                        selectedIdx = (selectedIdx + 1) % skins.size
                        replayKey += 1
                    }
                )
            }
        }
    }
}

@Composable
internal fun DevPondBiomeUnlockPreview(
    onFrogRewardSound: (Int) -> Unit
) {
    val biomes = remember { PondCollectibleCatalog.biomes.filter { !it.isDefaultUnlocked } }
    var selectedIdx by remember { mutableIntStateOf(0) }
    var replayKey by remember { mutableIntStateOf(0) }
    val current = biomes[selectedIdx.coerceIn(0, biomes.lastIndex)]
    val frogAppearance = remember { FrogAppearance.starterPresets.first().second }

    Column(modifier = Modifier.fillMaxSize()) {
        DevInlineSwitcherBar(
            items = biomes.map { "${it.rarity.label}: ${it.name}" },
            selectedIndex = selectedIdx,
            onSelect = {
                selectedIdx = it
                replayKey += 1
            }
        )
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            key("${current.id}_$replayKey") {
                FrogRewardUnlockedOverlay(
                    reveal = PendingFrogRewardReveal.Biome(
                        biome = current,
                        sourceLabel = "Level ${current.milestoneLevelsRequired ?: 1200} Milestone"
                    ),
                    frogAppearance = frogAppearance,
                    equippedAccessories = EquippedAccessories.EMPTY,
                    onUnlockSound = onFrogRewardSound,
                    onDismiss = {
                        selectedIdx = (selectedIdx + 1) % biomes.size
                        replayKey += 1
                    }
                )
            }
        }
    }
}

@Composable
internal fun DevFrogLookTraitUnlockPreview(
    onFrogRewardSound: (Int) -> Unit
) {
    val sampleTraits = remember {
        listOf(
            FrogTraitUnlockEvent(
                tab = FrogCustomizationTab.HEAD,
                tabLabel = "Head",
                traitName = FrogHeadStyle.DRAGON_CREST.label,
                subtitle = FrogHeadStyle.DRAGON_CREST.subtitle,
                requiredLevels = FrogHeadStyle.DRAGON_CREST.unlockLevels,
                tier = FrogHeadStyle.DRAGON_CREST.tier,
                applyTo = { it.copy(head = FrogHeadStyle.DRAGON_CREST) }
            ),
            FrogTraitUnlockEvent(
                tab = FrogCustomizationTab.EYES,
                tabLabel = "Eyes",
                traitName = FrogEyeStyle.GALAXY_VORTEX.label,
                subtitle = FrogEyeStyle.GALAXY_VORTEX.subtitle,
                requiredLevels = FrogEyeStyle.GALAXY_VORTEX.unlockLevels,
                tier = FrogEyeStyle.GALAXY_VORTEX.tier,
                applyTo = { it.copy(eyes = FrogEyeStyle.GALAXY_VORTEX) }
            ),
            FrogTraitUnlockEvent(
                tab = FrogCustomizationTab.MOUTH,
                tabLabel = "Mouth",
                traitName = FrogMouthStyle.DRAGON_PUFF.label,
                subtitle = FrogMouthStyle.DRAGON_PUFF.subtitle,
                requiredLevels = FrogMouthStyle.DRAGON_PUFF.unlockLevels,
                tier = FrogMouthStyle.DRAGON_PUFF.tier,
                applyTo = { it.copy(mouth = FrogMouthStyle.DRAGON_PUFF) }
            ),
            FrogTraitUnlockEvent(
                tab = FrogCustomizationTab.BODY,
                tabLabel = "Body",
                traitName = FrogBodyStyle.ASTRAL_CLOAK.label,
                subtitle = FrogBodyStyle.ASTRAL_CLOAK.subtitle,
                requiredLevels = FrogBodyStyle.ASTRAL_CLOAK.unlockLevels,
                tier = FrogBodyStyle.ASTRAL_CLOAK.tier,
                applyTo = { it.copy(body = FrogBodyStyle.ASTRAL_CLOAK) }
            ),
            FrogTraitUnlockEvent(
                tab = FrogCustomizationTab.LEGS,
                tabLabel = "Legs",
                traitName = FrogLegStyle.GLIDING_PARACHUTE.label,
                subtitle = FrogLegStyle.GLIDING_PARACHUTE.subtitle,
                requiredLevels = FrogLegStyle.GLIDING_PARACHUTE.unlockLevels,
                tier = FrogLegStyle.GLIDING_PARACHUTE.tier,
                applyTo = { it.copy(legs = FrogLegStyle.GLIDING_PARACHUTE) }
            ),
            FrogTraitUnlockEvent(
                tab = FrogCustomizationTab.COLOR,
                tabLabel = "Colour",
                traitName = FrogColorPalette.AURORA_NEON.label,
                subtitle = "Vibrant new frog colour palette!",
                requiredLevels = FrogColorPalette.AURORA_NEON.unlockLevels,
                tier = FrogColorPalette.AURORA_NEON.tier,
                applyTo = { it.copy(color = FrogColorPalette.AURORA_NEON) }
            ),
            FrogTraitUnlockEvent(
                tab = FrogCustomizationTab.TEXTURE,
                tabLabel = "Texture",
                traitName = FrogTexture.NEBULA_AURA.label,
                subtitle = FrogTexture.NEBULA_AURA.subtitle,
                requiredLevels = FrogTexture.NEBULA_AURA.unlockLevels,
                tier = FrogTexture.NEBULA_AURA.tier,
                applyTo = { it.copy(texture = FrogTexture.NEBULA_AURA) }
            ),
            FrogTraitUnlockEvent(
                tab = FrogCustomizationTab.PATTERN,
                tabLabel = "Pattern",
                traitName = FrogPattern.SACRED_RUNES.label,
                subtitle = FrogPattern.SACRED_RUNES.subtitle,
                requiredLevels = FrogPattern.SACRED_RUNES.unlockLevels,
                tier = FrogPattern.SACRED_RUNES.tier,
                applyTo = { it.copy(pattern = FrogPattern.SACRED_RUNES) }
            )
        )
    }
    var selectedIdx by remember { mutableIntStateOf(0) }
    var replayKey by remember { mutableIntStateOf(0) }
    val current = sampleTraits[selectedIdx.coerceIn(0, sampleTraits.lastIndex)]
    val baseFrog = remember { FrogAppearance.initialStarterPresets.first().second }

    Column(modifier = Modifier.fillMaxSize()) {
        DevInlineSwitcherBar(
            items = sampleTraits.map { "${it.tabLabel}: ${it.traitName}" },
            selectedIndex = selectedIdx,
            onSelect = {
                selectedIdx = it
                replayKey += 1
            }
        )
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            key("${current.tab.name}_${current.traitName}_$replayKey") {
                FrogRewardUnlockedOverlay(
                    reveal = PendingFrogRewardReveal.FrogLookTrait(
                        trait = current,
                        sourceLabel = "Level ${current.requiredLevels} Milestone"
                    ),
                    frogAppearance = baseFrog,
                    equippedAccessories = EquippedAccessories.EMPTY,
                    onUnlockSound = onFrogRewardSound,
                    onDismiss = {
                        selectedIdx = (selectedIdx + 1) % sampleTraits.size
                        replayKey += 1
                    }
                )
            }
        }
    }
}

@Composable
internal fun DevPetHatchOverlayPreview(
    onPetUnlockedSound: (Int) -> Unit
) {
    val critters = remember { PondCollectibleCatalog.critters }
    var selectedIdx by remember { mutableIntStateOf(0) }
    var replayKey by remember { mutableIntStateOf(0) }
    val current = critters[selectedIdx.coerceIn(0, critters.lastIndex)]

    Column(modifier = Modifier.fillMaxSize()) {
        DevInlineSwitcherBar(
            items = critters.mapIndexed { i, c -> "${i + 1}. ${c.name} (${c.rarity.label})" },
            selectedIndex = selectedIdx,
            onSelect = {
                selectedIdx = it
                replayKey += 1
            }
        )
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            key("${current.id}_$replayKey") {
                PetUnlockedAnimationOverlay(
                    reveal = PendingPetReveal(
                        critter = current,
                        sourceLabel = "Dev QA Hatch Preview!"
                    ),
                    onHatchSound = { onPetUnlockedSound(current.rarity.ordinal) },
                    onContinue = {
                        selectedIdx = (selectedIdx + 1) % critters.size
                        replayKey += 1
                    }
                )
            }
        }
    }
}

@Composable
internal fun DevAllPetFoodsGallery(
    onFoodUnlockedSound: (Int) -> Unit
) {
    val unlockables = remember { PetFoodCatalog.unlockableFoods }
    val starters = remember {
        PondCollectibleCatalog.critters.map { PetFoodCatalog.starterFoodFor(it.id) }
    }
    var previewFood by remember { mutableStateOf<PetFoodItem?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            contentPadding = PaddingValues(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    text = "18 Unlockable Specialty Foods (tap any to preview Achievement Pop-Up)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
            items(unlockables, key = { it.id }) { food ->
                DevPetFoodGridCard(
                    food = food,
                    onClick = { previewFood = food }
                )
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    text = "16 Species Starter Treats (tap any to preview)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 10.dp, bottom = 4.dp)
                )
            }
            items(starters, key = { it.id }) { food ->
                DevPetFoodGridCard(
                    food = food,
                    onClick = { previewFood = food }
                )
            }
        }

        previewFood?.let { selected ->
            PetFoodUnlockedOverlay(
                reveal = PendingFoodUnlockReveal(selected, "Dev QA Gallery"),
                onUnlockSound = { onFoodUnlockedSound(selected.rarity.ordinal) },
                onDismiss = { previewFood = null }
            )
        }
    }
}

@Composable
private fun DevPetFoodGridCard(
    food: PetFoodItem,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = Color(food.rarity.badgeBgHex),
        border = BorderStroke(1.5.dp, Color(food.rarity.borderHex))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PetTreatIcon(treat = food.toTreatInfo(), size = 44.dp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = food.name,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = InkCharcoal,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Text(
                text = "${food.rarity.label} • +${food.fullnessGain}F",
                style = MaterialTheme.typography.labelSmall,
                color = InkMuted,
                maxLines = 1
            )
        }
    }
}

@Composable
internal fun DevAllFrogSpeciesAndTraitsGallery() {
    var selectedTab by remember { mutableStateOf<FrogCustomizationTab?>(null) }
    val baseFrog = remember { FrogAppearance.initialStarterPresets.first().second }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Tab switcher: 20 Species Presets + all 8 anatomical trait tabs
        val tabLabels = remember {
            listOf("20 Species") + FrogCustomizationTab.entries.map { it.label }
        }
        val selectedIdx = if (selectedTab == null) 0 else selectedTab!!.ordinal + 1
        DevInlineSwitcherBar(
            items = tabLabels,
            selectedIndex = selectedIdx,
            onSelect = { idx ->
                selectedTab = if (idx == 0) null else FrogCustomizationTab.entries[idx - 1]
            }
        )

        val entries: List<Triple<String, String, FrogAppearance>> = remember(selectedTab) {
            when (selectedTab) {
                null -> FrogAppearance.allPresetsByProgression.map { (name, app) ->
                    Triple(name, app.highestTraitTier().label, app)
                }
                FrogCustomizationTab.HEAD -> FrogHeadStyle.entries.map {
                    Triple(it.label, "${it.tier.label} (L${it.unlockLevels})", baseFrog.copy(head = it))
                }
                FrogCustomizationTab.EYES -> FrogEyeStyle.entries.map {
                    Triple(it.label, "${it.tier.label} (L${it.unlockLevels})", baseFrog.copy(eyes = it))
                }
                FrogCustomizationTab.MOUTH -> FrogMouthStyle.entries.map {
                    Triple(it.label, "${it.tier.label} (L${it.unlockLevels})", baseFrog.copy(mouth = it))
                }
                FrogCustomizationTab.BODY -> FrogBodyStyle.entries.map {
                    Triple(it.label, "${it.tier.label} (L${it.unlockLevels})", baseFrog.copy(body = it))
                }
                FrogCustomizationTab.LEGS -> FrogLegStyle.entries.map {
                    Triple(it.label, "${it.tier.label} (L${it.unlockLevels})", baseFrog.copy(legs = it))
                }
                FrogCustomizationTab.COLOR -> FrogColorPalette.entries.map {
                    Triple(it.label, "${it.tier.label} (L${it.unlockLevels})", baseFrog.copy(color = it))
                }
                FrogCustomizationTab.TEXTURE -> FrogTexture.entries.map {
                    Triple(it.label, "${it.tier.label} (L${it.unlockLevels})", baseFrog.copy(texture = it))
                }
                FrogCustomizationTab.PATTERN -> FrogPattern.entries.map {
                    Triple(it.label, "${it.tier.label} (L${it.unlockLevels})", baseFrog.copy(pattern = it))
                }
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            contentPadding = PaddingValues(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f).fillMaxWidth()
        ) {
            items(entries, key = { "${selectedTab?.name}_${it.first}" }) { (title, meta, app) ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        ModularFrogCanvas(
                            appearance = app,
                            equipped = EquippedAccessories.EMPTY,
                            showLilyPad = true,
                            animateIdle = false,
                            modifier = Modifier.size(76.dp)
                        )
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = meta,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun DevEmblemsHudAndArtGallery() {
    var starCount by remember { mutableIntStateOf(420) }
    var burstId by remember { mutableLongStateOf(0L) }
    var activeBurst by remember { mutableStateOf<StarBurstEvent?>(null) }

    val drawableGallery = remember {
        listOf(
            "App Logo" to R.drawable.img_froggy_logo,
            "Pond Hero Banner" to R.drawable.img_pond_hero_banner_1797429539721,
            "Pond Shop Banner" to R.drawable.img_pond_shop_banner_1797429547702,
            "Maths Lily Art" to R.drawable.img_maths_lily_art_1797429543426,
            "English Lotus Art" to R.drawable.img_english_lotus_art_1797429543688,
            "Frog Trophy Art" to R.drawable.img_frog_trophy,
            "Tree Frog Art" to R.drawable.img_frog_tree,
            "Blue Dart Art" to R.drawable.img_frog_dart,
            "Frog Prince Art" to R.drawable.img_frog_prince
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            contentPadding = PaddingValues(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = SunnyAmberSoft,
                    border = BorderStroke(1.5.dp, FrogGold)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Live Star HUD & Burst FX",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = SunnyAmberOnSoft
                            )
                            Text(
                                text = "Tap Test Burst to fire flying stars into top-right HUD",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkMuted
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                burstId += 1L
                                starCount += 15
                                activeBurst = StarBurstEvent(burstId, 15, "+15 ★ QA!")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SproutEmerald),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("dev_test_star_burst_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Burst!", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    text = "Vector Emblems & Set Medallions",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            item { DevEmblemTile("Gold Stars") { GoldStarTreasureEmblem(size = 54.dp) } }
            item { DevEmblemTile("Pond Key") { OrnatePondKeyEmblem(size = 54.dp) } }
            item { DevEmblemTile("Stamp Seal") { FrogStampSealEmblem(size = 54.dp) } }
            item { DevEmblemTile("Water Splash") { WaterSplashEmblem(size = 54.dp) } }
            item { DevEmblemTile("Shop Badge") { MysteryPondShopBadge(size = 54.dp) } }
            item { DevEmblemTile("Lily Pad Icon") { LilyPadEmblemIcon(size = 54.dp) } }
            item {
                DevEmblemTile("Comet Newt") {
                    val cometStamp = FrogStampCatalog.byId("stamp_comet_newt") ?: FrogStampCatalog.all.last()
                    FrogStampArtwork(stamp = cometStamp, collected = true, size = 54.dp, animateEffects = false)
                }
            }
            item {
                DevEmblemTile("Skin Badge") {
                    PondCollectiblePreviewBadge(item = PondCollectibleCatalog.skins.last(), size = 54.dp)
                }
            }
            item {
                DevEmblemTile("Biome Badge") {
                    PondCollectiblePreviewBadge(item = PondCollectibleCatalog.biomes.last(), size = 54.dp)
                }
            }
            items(StampRarity.entries, key = { "med_${it.name}" }) { rarity ->
                DevEmblemTile("${rarity.label} Medal") {
                    StampSetMedallionArtwork(rarity = rarity, size = 58.dp)
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    text = "Bundled Artwork & Banners (${drawableGallery.size})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            items(drawableGallery, key = { it.first }) { (label, resId) ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(id = resId),
                            contentDescription = label,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(68.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        PersistentStarHudOverlay(
            starCount = starCount,
            visible = true,
            starBurstEvent = activeBurst,
            onBurstConsumed = { activeBurst = null },
            currentLevel = 42,
            keyCount = 3,
            frogAppearance = FrogAppearance.starterPresets.first().second,
            equippedAccessories = EquippedAccessories.EMPTY
        )
    }
}

@Composable
private fun DevEmblemTile(
    label: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            content()
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
internal fun DevLoadingScreenPreview() {
    var replayKey by remember { mutableIntStateOf(0) }
    Box(modifier = Modifier.fillMaxSize()) {
        key(replayKey) {
            LoadingScreen(onFinished = {})
        }
        Button(
            onClick = { replayKey += 1 },
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = SproutEmerald),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp)
        ) {
            Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(4.dp))
            Text("Replay Splash", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
internal fun DevProfilesScreenPreview() {
    var showEmpty by remember { mutableStateOf(false) }
    val sampleProfiles = remember {
        listOf(
            ChildProfileEntity(
                id = 1L,
                name = "Lily",
                avatarKey = FrogAppearance.starterPresets[0].second.toKey(),
                startingYearGroup = 2,
                mathsAgeMonths = 92,
                englishAgeMonths = 88,
                stars = 320,
                keys = 3,
                levelsCompleted = 45,
                totalQuestionsAnswered = 140,
                totalCorrect = 128,
                bestStreak = 18
            ),
            ChildProfileEntity(
                id = 2L,
                name = "Oliver",
                avatarKey = FrogAppearance.starterPresets[4].second.toKey(),
                startingYearGroup = 4,
                mathsAgeMonths = 114,
                englishAgeMonths = 109,
                stars = 840,
                keys = 5,
                levelsCompleted = 210,
                totalQuestionsAnswered = 520,
                totalCorrect = 490,
                bestStreak = 27
            )
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        DevInlineSwitcherBar(
            items = listOf("Populated (2 Frogs)", "Empty First-Launch State"),
            selectedIndex = if (showEmpty) 1 else 0,
            onSelect = { showEmpty = (it == 1) }
        )
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            ProfilesScreen(
                profiles = if (showEmpty) emptyList() else sampleProfiles,
                onSelectProfile = {},
                onOpenCreateProfile = {},
                onOpenEditProfile = {},
                onDeleteProfile = {},
                onOpenDevSampler = null
            )
        }
    }
}

@Composable
internal fun DevHomeScreenPreview() {
    val allOwnedAcc = remember { AccessoryCatalog.serializeOwnedIds(AccessoryCatalog.all.map { it.id }.toSet()) }
    val equippedAcc = remember {
        EquippedAccessories.EMPTY
            .withEquipped(AccessoryCatalog.all.first())
            .serialize()
    }
    var biomeId by remember { mutableStateOf(PondCollectibleCatalog.biomes[3].id) }
    var skinId by remember { mutableStateOf("") }
    var equippedCritters by remember {
        mutableStateOf(
            listOf(
                PondCollectibleCatalog.critters[0].id,
                PondCollectibleCatalog.critters[6].id,
                PondCollectibleCatalog.critters[10].id
            )
        )
    }
    val mockProfile = remember(biomeId, skinId, equippedCritters) {
        ChildProfileEntity(
            id = 1L,
            name = "QA Hopper",
            avatarKey = FrogAppearance.starterPresets[1].second.toKey(),
            startingYearGroup = 3,
            mathsAgeMonths = 104,
            englishAgeMonths = 101,
            stars = 540,
            keys = 4,
            levelsCompleted = 185,
            totalQuestionsAnswered = 320,
            totalCorrect = 298,
            bestStreak = 22,
            ownedAccessoryIds = allOwnedAcc,
            equippedAccessories = equippedAcc,
            equippedBiomeId = biomeId,
            equippedSkinId = skinId,
            equippedCritterIds = PondCollectibleCatalog.serializeEquippedCritterIds(equippedCritters)
        )
    }
    val unlockedIds = remember { PondCollectibleCatalog.all.map { it.id }.toSet() }
    val petCareMap = remember {
        PondCollectibleCatalog.critters.associate { it.id to PetCareEngine.defaultSnapshot(it.id) }
    }

    HomeScreen(
        profile = mockProfile,
        progressList = emptyList(),
        achievementCount = 12,
        stampCount = 14,
        unlockedCollectibleIds = unlockedIds,
        petCareById = petCareMap,
        onStartMaths = {},
        onStartEnglish = {},
        onOpenStampBook = {},
        onOpenStats = {},
        onOpenWardrobe = {},
        onEditFrog = {},
        onOpenPetDetail = {},
        onSwitchProfile = {},
        onToggleSound = {},
        onToggleCritter = { id ->
            equippedCritters = if (id in equippedCritters) {
                equippedCritters - id
            } else {
                (equippedCritters + id).takeLast(PondCollectibleCatalog.MAX_EQUIPPED_CRITTERS)
            }
        },
        onSelectBiome = { biomeId = it },
        onSelectSkin = { skinId = it.orEmpty() },
        onOpenDevSampler = null
    )
}

@Composable
internal fun DevFrogCreatorScreenPreview() {
    FrogCreatorScreen(
        title = "QA Frog Creator (Lvl 5,000)",
        confirmLabel = "Save QA Frog",
        initialName = "Cosmic Hopper",
        initialAppearance = FrogAppearance.starterPresets.last().second,
        equippedAccessories = EquippedAccessories.EMPTY,
        canOpenWardrobe = true,
        isInitialCreation = false,
        levelsCompleted = 5000,
        preservedAppearance = null,
        onOpenWardrobe = { _, _ -> },
        onBack = {},
        onConfirm = { _, _ -> }
    )
}

@Composable
internal fun DevShopScreenPreview(
    onFrogRewardSound: (Int) -> Unit
) {
    val offered = remember {
        listOf(
            AccessoryCatalog.all.first { it.rarity == AccessoryRarity.COMMON },
            AccessoryCatalog.all.first { it.rarity == AccessoryRarity.RARE },
            AccessoryCatalog.all.first { it.rarity == AccessoryRarity.EPIC },
            AccessoryCatalog.all.first { it.rarity == AccessoryRarity.LEGENDARY }
        )
    }
    var stars by remember { mutableIntStateOf(999) }
    var ownedIds by remember { mutableStateOf(emptySet<String>()) }
    var equipped by remember { mutableStateOf(EquippedAccessories.EMPTY) }
    var shopState by remember {
        mutableStateOf(
            ShopUiState(
                isActive = true,
                milestoneLevel = 30,
                offeredItems = offered,
                previewAccessoryId = offered.first().id
            )
        )
    }
    val mockProfile = remember(stars, ownedIds, equipped) {
        ChildProfileEntity(
            id = 1L,
            name = "QA Shopper",
            avatarKey = FrogAppearance.starterPresets[0].second.toKey(),
            startingYearGroup = 2,
            stars = stars,
            levelsCompleted = 2500,
            ownedAccessoryIds = AccessoryCatalog.serializeOwnedIds(ownedIds),
            equippedAccessories = equipped.serialize()
        )
    }

    ShopScreen(
        profile = mockProfile,
        shopState = shopState,
        onPreviewItem = { id -> shopState = shopState.copy(previewAccessoryId = id) },
        onBuyItem = { acc ->
            if (acc.id !in ownedIds && stars >= acc.price) {
                stars -= acc.price
                ownedIds = ownedIds + acc.id
                shopState = shopState.copy(
                    purchasedIds = shopState.purchasedIds + acc.id,
                    pendingRewardReveal = PendingFrogRewardReveal.Accessory(
                        accessory = acc,
                        sourceLabel = "Mystery Pond Shop",
                        alreadyEquipped = false
                    )
                )
            }
        },
        onBuyAndEquipItem = { acc ->
            if (acc.id !in ownedIds && stars >= acc.price) {
                stars -= acc.price
                ownedIds = ownedIds + acc.id
                equipped = equipped.withEquipped(acc)
                shopState = shopState.copy(
                    purchasedIds = shopState.purchasedIds + acc.id,
                    pendingRewardReveal = PendingFrogRewardReveal.Accessory(
                        accessory = acc,
                        sourceLabel = "Mystery Pond Shop",
                        alreadyEquipped = true
                    )
                )
            }
        },
        onToggleEquipItem = { acc ->
            if (acc.id in ownedIds) equipped = equipped.toggle(acc)
        },
        onOpenWardrobe = {},
        onContinueNextLevel = {},
        onFrogRewardSound = onFrogRewardSound,
        onDismissRewardReveal = { equipNow ->
            val current = shopState.pendingRewardReveal
            if (equipNow && current is PendingFrogRewardReveal.Accessory && !current.alreadyEquipped) {
                equipped = equipped.withEquipped(current.accessory)
            }
            shopState = shopState.copy(pendingRewardReveal = null)
        }
    )
}

@Composable
internal fun DevWardrobeScreenPreview() {
    val allOwned = remember { AccessoryCatalog.serializeOwnedIds(AccessoryCatalog.all.map { it.id }.toSet()) }
    var equipped by remember { mutableStateOf(EquippedAccessories.EMPTY) }
    val mockProfile = remember(equipped) {
        ChildProfileEntity(
            id = 1L,
            name = "QA Stylist",
            avatarKey = FrogAppearance.starterPresets[2].second.toKey(),
            startingYearGroup = 3,
            stars = 500,
            levelsCompleted = 500,
            ownedAccessoryIds = allOwned,
            equippedAccessories = equipped.serialize()
        )
    }
    WardrobeScreen(
        profile = mockProfile,
        onToggleEquip = { acc -> equipped = equipped.toggle(acc) },
        onUnequipCategory = { cat -> equipped = equipped.withoutCategory(cat) },
        onBack = {}
    )
}

@Composable
internal fun DevPetDetailScreenPreview() {
    val allCritters = remember { PondCollectibleCatalog.critters }
    val allFoodIds = remember { PetFoodCatalog.unlockableFoods.map { it.id }.toSet() }
    var selectedPetId by remember { mutableStateOf(allCritters.first().id) }
    var equippedIds by remember { mutableStateOf(setOf(allCritters.first().id)) }
    var careMap by remember {
        mutableStateOf(
            allCritters.associate { it.id to PetCareEngine.defaultSnapshot(it.id) }
        )
    }
    val sfx = remember { SoundEffectsPlayer() }
    DisposableEffect(Unit) { onDispose { sfx.shutdown() } }

    val activeCritter = remember(selectedPetId) {
        PondCollectibleCatalog.critterById(selectedPetId) ?: allCritters.first()
    }
    val currentCare = careMap[activeCritter.id] ?: PetCareEngine.defaultSnapshot(activeCritter.id)

    PetDetailScreen(
        critter = activeCritter,
        careSnapshot = currentCare,
        biome = PondCollectibleCatalog.biomes[3],
        isEquippedInPond = activeCritter.id in equippedIds,
        unlockedCritters = allCritters,
        petCareById = careMap,
        unlockedFoodIds = allFoodIds,
        onSelectOtherPet = { selectedPetId = it },
        onRenamePet = { newName ->
            val updated = currentCare.copy(customName = PetCareEngine.sanitizePetName(newName))
            careMap = careMap + (activeCritter.id to updated)
        },
        onSelectFood = { foodId ->
            val updated = currentCare.copy(selectedFoodId = foodId)
            careMap = careMap + (activeCritter.id to updated)
        },
        onFeedPet = { foodId ->
            sfx.playPetFeed()
            val resolved = PetFoodCatalog.resolveSelectedFood(activeCritter.id, foodId, allFoodIds)
            val updated = PetCareEngine.applyAction(currentCare, PetCareAction.FEED, food = resolved)
                .copy(selectedFoodId = resolved.id)
            careMap = careMap + (activeCritter.id to updated)
        },
        onPetCuddle = {
            sfx.playPetCuddle()
            careMap = careMap + (activeCritter.id to PetCareEngine.applyAction(currentCare, PetCareAction.PET))
        },
        onCleanPet = {
            sfx.playPetClean()
            careMap = careMap + (activeCritter.id to PetCareEngine.applyAction(currentCare, PetCareAction.CLEAN))
        },
        onToggleEquipInPond = {
            equippedIds = if (activeCritter.id in equippedIds) equippedIds - activeCritter.id else equippedIds + activeCritter.id
        },
        onScrubSound = { sfx.playPetScrub() },
        onShowerSpraySound = { sfx.playPetShowerSpray() },
        onHeartPopSound = { sfx.playPetHeartPop() },
        onBack = {}
    )
}

@Composable
internal fun DevSessionSummaryScreenPreview() {
    var subject by remember { mutableStateOf(Subject.MATHS) }
    val mockProfile = remember {
        ChildProfileEntity(
            id = 1L,
            name = "Lily",
            avatarKey = FrogAppearance.starterPresets[3].second.toKey(),
            startingYearGroup = 2,
            mathsAgeMonths = 96,
            englishAgeMonths = 94,
            stars = 180
        )
    }
    val summary = remember(subject) {
        val cats = CurriculumRegistry.categoriesFor(subject).take(3)
        SessionSummaryUiState(
            subject = subject,
            questionsCount = 15,
            correctCount = 14,
            bestStreak = 11,
            startMathsAgeMonths = 91,
            endMathsAgeMonths = 96,
            categoryDiffs = cats.mapIndexed { idx, cat ->
                CategoryDiffUi(
                    categoryId = cat.id,
                    title = cat.title,
                    startScore = 42.0 + idx * 8,
                    endScore = 58.0 + idx * 8,
                    startLevel = 2,
                    endLevel = 3,
                    questionsAnswered = 5,
                    correctCount = if (idx == 0) 5 else 4
                )
            },
            achievementsEarned = CurriculumRegistry.achievements.take(2),
            starsEarnedInSession = 32
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        DevInlineSwitcherBar(
            items = listOf("Maths Summary", "English Summary"),
            selectedIndex = if (subject == Subject.MATHS) 0 else 1,
            onSelect = { subject = if (it == 0) Subject.MATHS else Subject.ENGLISH }
        )
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            SessionSummaryScreen(
                profile = mockProfile,
                summary = summary,
                onPlayAgain = {},
                onBackHome = {}
            )
        }
    }
}

@Composable
internal fun DevStatsScreenPreview(
    miniGameStats: List<MiniGameStatEntity> = emptyList()
) {
    val mockProfile = remember {
        ChildProfileEntity(
            id = 1L,
            name = "QA Scholar",
            avatarKey = FrogAppearance.starterPresets[5].second.toKey(),
            startingYearGroup = 3,
            mathsAgeMonths = 108,
            englishAgeMonths = 104,
            stars = 640,
            levelsCompleted = 240,
            totalQuestionsAnswered = 410,
            totalCorrect = 376,
            bestStreak = 24
        )
    }
    val progressList = remember {
        CurriculumRegistry.allCategories.mapIndexed { idx, cat ->
            CategoryProgressEntity(
                profileId = 1L,
                categoryId = cat.id,
                masteryScore = ((idx * 17) % 95 + 10).toDouble().coerceAtMost(100.0),
                currentLevel = ((idx % 5) + 1),
                isUnlocked = idx < 45,
                questionsAnswered = if (idx < 20) 12 + idx else 0,
                correctCount = if (idx < 20) 10 + idx else 0
            )
        }
    }
    val achievements = remember {
        CurriculumRegistry.achievements.take(8).map {
            UnlockedAchievementEntity(profileId = 1L, achievementId = it.id, sessionId = 1L)
        }
    }
    val now = remember { System.currentTimeMillis() }
    val sessions = remember {
        listOf(
            SessionRecordEntity(
                id = 1L,
                profileId = 1L,
                subject = Subject.MATHS.id,
                startedAt = now - 600_000L,
                endedAt = now - 120_000L,
                questionsCount = 14,
                correctCount = 13,
                bestStreak = 9,
                startMathsAgeMonths = 104,
                endMathsAgeMonths = 108
            ),
            SessionRecordEntity(
                id = 2L,
                profileId = 1L,
                subject = Subject.ENGLISH.id,
                startedAt = now - 3_600_000L,
                endedAt = now - 3_100_000L,
                questionsCount = 12,
                correctCount = 11,
                bestStreak = 7,
                startMathsAgeMonths = 100,
                endMathsAgeMonths = 104
            )
        )
    }

    StatsScreen(
        profile = mockProfile,
        progressList = progressList,
        achievements = achievements,
        collectedStampsCount = 16,
        recentSessions = sessions,
        drillDownAttempts = emptyList(),
        miniGameStats = miniGameStats,
        onSelectCategoryForDrillDown = {},
        onOpenStampBook = {},
        onBack = {}
    )
}

@Composable
internal fun DevDailyBonusPreview() {
    var simulatedDay by remember { mutableIntStateOf(3) }
    var selectedSeasonIdx by remember { mutableIntStateOf(0) }
    var showModal by remember { mutableStateOf(true) }
    var claimedOutcome by remember { mutableStateOf<DailyBonusClaimOutcome?>(null) }

    val activeSeason = SeasonalEvent.entries[selectedSeasonIdx]
    val status = remember(simulatedDay, claimedOutcome) {
        val streakBefore = (simulatedDay - 1).coerceAtLeast(0)
        val todayKey = "2026-06-25"
        val yesterdayKey = "2026-06-24"
        if (claimedOutcome != null) {
            DailyBonusEngine.evaluateStatus(
                dailyBonusStreak = simulatedDay,
                lastDailyBonusDate = todayKey,
                totalDailyBonusesClaimed = simulatedDay,
                todayKey = todayKey,
                yesterdayKey = yesterdayKey
            )
        } else {
            DailyBonusEngine.evaluateStatus(
                dailyBonusStreak = streakBefore,
                lastDailyBonusDate = if (streakBefore > 0) yesterdayKey else "",
                totalDailyBonusesClaimed = streakBefore,
                todayKey = todayKey,
                yesterdayKey = yesterdayKey
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        DevInlineSwitcherBar(
            items = (1..7).map { "Day $it" },
            selectedIndex = simulatedDay - 1,
            onSelect = { idx ->
                simulatedDay = idx + 1
                claimedOutcome = null
                showModal = true
            }
        )
        DevInlineSwitcherBar(
            items = SeasonalEvent.entries.map { it.shortBadge },
            selectedIndex = selectedSeasonIdx,
            onSelect = { idx ->
                selectedSeasonIdx = idx
                showModal = true
            }
        )
        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = {
                claimedOutcome = null
                showModal = true
            },
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = SproutEmerald),
            modifier = Modifier.testTag("dev_open_daily_bonus_button")
        ) {
            Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Open Day $simulatedDay (${activeSeason.shortBadge})",
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
        }
        Text(
            text = "Close the modal to switch simulated day (1–7) or UK seasonal event.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }

    if (showModal) {
        DailyBonusModal(
            status = status,
            activeSeason = activeSeason,
            claimOutcome = claimedOutcome,
            onClaimToday = {
                val def = DailyBonusEngine.definitionForDay(simulatedDay)
                claimedOutcome = DailyBonusClaimOutcome(
                    dayNumber = simulatedDay,
                    newStreak = simulatedDay,
                    starsAwarded = def.stars,
                    keysAwarded = def.keys,
                    unlockedStamp = if (simulatedDay >= 6) FrogStampCatalog.encounterStamps.first() else null,
                    unlockedFood = if (simulatedDay == 5) PetFoodCatalog.unlockableFoods.firstOrNull() else null,
                    headline = "Day $simulatedDay Claimed! +${def.stars} ★"
                )
            },
            onDismiss = { showModal = false }
        )
    }
}

@Composable
internal fun DevDailyRewardScreenPreview() {
    var simulatedDay by remember { mutableIntStateOf(4) }
    var selectedSeasonIdx by remember { mutableIntStateOf(0) }
    var claimedOutcome by remember { mutableStateOf<DailyBonusClaimOutcome?>(null) }

    val activeSeason = SeasonalEvent.entries[selectedSeasonIdx]
    val mockProfile = remember(simulatedDay, claimedOutcome) {
        ChildProfileEntity(
            id = 1L,
            name = "Lily",
            avatarKey = FrogAppearance.starterPresets.first().second.toKey(),
            startingYearGroup = 2,
            stars = 145 + (claimedOutcome?.starsAwarded ?: 0),
            keys = 3 + (claimedOutcome?.keysAwarded ?: 0),
            levelsCompleted = 18
        )
    }
    val status = remember(simulatedDay, claimedOutcome) {
        val streakBefore = (simulatedDay - 1).coerceAtLeast(0)
        val todayKey = "2026-06-25"
        val yesterdayKey = "2026-06-24"
        if (claimedOutcome != null) {
            DailyBonusEngine.evaluateStatus(
                dailyBonusStreak = simulatedDay,
                lastDailyBonusDate = todayKey,
                totalDailyBonusesClaimed = simulatedDay,
                todayKey = todayKey,
                yesterdayKey = yesterdayKey
            )
        } else {
            DailyBonusEngine.evaluateStatus(
                dailyBonusStreak = streakBefore,
                lastDailyBonusDate = if (streakBefore > 0) yesterdayKey else "",
                totalDailyBonusesClaimed = streakBefore,
                todayKey = todayKey,
                yesterdayKey = yesterdayKey
            )
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        DevInlineSwitcherBar(
            items = (1..7).map { "Day $it" },
            selectedIndex = simulatedDay - 1,
            onSelect = { idx ->
                simulatedDay = idx + 1
                claimedOutcome = null
            }
        )
        DevInlineSwitcherBar(
            items = SeasonalEvent.entries.map { it.shortBadge },
            selectedIndex = selectedSeasonIdx,
            onSelect = { idx ->
                selectedSeasonIdx = idx
            }
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("dev_daily_reward_screen_stage")
        ) {
            DailyRewardScreen(
                profile = mockProfile,
                status = status,
                activeSeason = activeSeason,
                claimOutcome = claimedOutcome,
                onClaimToday = {
                    val def = DailyBonusEngine.definitionForDay(simulatedDay)
                    claimedOutcome = DailyBonusClaimOutcome(
                        dayNumber = simulatedDay,
                        newStreak = simulatedDay,
                        starsAwarded = def.stars,
                        keysAwarded = def.keys,
                        unlockedStamp = if (simulatedDay >= 6) FrogStampCatalog.encounterStamps.first() else null,
                        unlockedFood = if (simulatedDay == 5) PetFoodCatalog.unlockableFoods.firstOrNull() else null,
                        headline = "Day $simulatedDay Claimed! +${def.stars} ★"
                    )
                },
                onContinueToPond = { claimedOutcome = null },
                onSwitchProfile = {}
            )
        }
    }
}

@Composable
internal fun DevSeasonalEventsShowcase() {
    var selectedIdx by remember { mutableIntStateOf(1) }
    val season = SeasonalEvent.entries[selectedIdx]
    val biome = remember(season) {
        season.biomeId?.let { PondCollectibleCatalog.biomeById(it) }
            ?: PondCollectibleCatalog.biomes.first()
    }
    val seasonalGear = remember(season) { AccessoryCatalog.seasonalAccessoriesFor(season) }
    val fullSeasonalEquipped = remember(seasonalGear) {
        seasonalGear.fold(EquippedAccessories.EMPTY) { acc, item -> acc.withEquipped(item) }
    }
    var equipped by remember(season) { mutableStateOf(fullSeasonalEquipped) }
    val frogAppearance = remember { FrogAppearance.starterPresets.first().second }

    Column(modifier = Modifier.fillMaxSize()) {
        DevInlineSwitcherBar(
            items = SeasonalEvent.entries.map { it.shortBadge },
            selectedIndex = selectedIdx,
            onSelect = { selectedIdx = it }
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("dev_seasonal_showcase_stage")
        ) {
            PondBiomeBackdrop(
                biome = biome,
                isPracticeMode = false
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(season.badgeBgHex),
                        border = BorderStroke(2.dp, Color(season.accentHex))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = season.greeting,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(season.badgeTextHex)
                            )
                            Text(
                                text = "${season.displayName}  •  ${season.dateRangeHint}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(season.badgeTextHex).copy(alpha = 0.85f)
                            )
                        }
                    }

                    var previewOpened by remember(season) { mutableStateOf(false) }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ModularFrogCanvas(
                            appearance = frogAppearance,
                            equipped = equipped,
                            modifier = Modifier.size(144.dp),
                            showLilyPad = true,
                            animateIdle = true
                        )
                        if (season.isActiveHoliday) {
                            Surface(
                                onClick = { previewOpened = !previewOpened },
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                                border = BorderStroke(1.5.dp, Color(season.accentHex))
                            ) {
                                Column(
                                    modifier = Modifier.padding(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    SeasonalSurpriseArtwork(
                                        season = season,
                                        openProgress = if (previewOpened) 1f else 0f,
                                        size = 96.dp
                                    )
                                    Text(
                                        text = if (previewOpened) "Tap to reset" else "Tap to open",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(season.badgeTextHex)
                                    )
                                }
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (seasonalGear.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
                            ) {
                                seasonalGear.forEach { acc ->
                                    val isWorn = equipped.isEquipped(acc.id)
                                    Surface(
                                        onClick = { equipped = equipped.toggle(acc) },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (isWorn) Color(season.badgeBgHex) else MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                                        border = BorderStroke(
                                            1.4.dp,
                                            if (isWorn) Color(season.accentHex) else MaterialTheme.colorScheme.outlineVariant
                                        )
                                    ) {
                                        Text(
                                            text = "${if (isWorn) "✓ " else ""}${acc.name}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isWorn) Color(season.badgeTextHex) else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                            border = BorderStroke(1.2.dp, Color(season.accentHex))
                        ) {
                            val encounterLabel = if (season.isActiveHoliday) {
                                "  •  Minigame: ${SeasonalEncounterEngine.specFor(season).gameTitle}"
                            } else {
                                ""
                            }
                            Text(
                                text = "Biome: ${biome.name}$encounterLabel",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun DevInlineSwitcherBar(
    items: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEachIndexed { idx, label ->
            val selected = idx == selectedIndex
            Surface(
                onClick = { onSelect(idx) },
                shape = RoundedCornerShape(50),
                color = if (selected) BerryPlum else MaterialTheme.colorScheme.surfaceVariant,
                border = if (selected) BorderStroke(1.2.dp, FrogGold) else null
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (selected) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
internal fun DevQuestionDiagramsGallery() {
    val mathsItems = remember {
        listOf(
            "Highlighted Number" to QuestionVisual.HighlightedNumberDiagram("4,382,715", highlightIndex = 2, subtitle = "Find digit value"),
            "Place Value Shift" to QuestionVisual.PlaceValueShiftDiagram("3.45", shiftLeft = true, places = 2, factorLabel = "× 100"),
            "Rounding Number Line" to QuestionVisual.RoundingNumberLineDiagram("4,000", "4,500", "5,000", "4,680", 0.68f),
            "Dual Clock Duration" to QuestionVisual.DualClockDiagram(2, 40, 3, 25),
            "Quad Angles" to QuestionVisual.QuadAnglesDiagram(listOf(90, 90, 115)),
            "Bar Model Ratio" to QuestionVisual.BarModelDiagram("45", 2, 3, "Blue (?)", "Green"),
            "Function Machine" to QuestionVisual.FunctionMachineDiagram("7", listOf("× 3", "+ 4"), "?"),
            "Equal Sharing" to QuestionVisual.EqualSharingDiagram(totalItems = 12, groups = 4),
            "Mean Blocks" to QuestionVisual.MeanBlocksDiagram(listOf(4, 6, 8, 10)),
            "Reflex Angle" to QuestionVisual.AngleDiagram(degrees = 240, isReflex = true),
            "Crossing Lines" to QuestionVisual.AngleDiagram(degrees = 65, showCrossingLines = true),
            "Beaker Pour Delta" to QuestionVisual.BeakerDiagram(maxMl = 1000, stepMl = 200, filledMl = 450, minorStepMl = 50, deltaMl = 250)
        )
    }
    val englishItems = remember {
        listOf(
            "Non-Fiction Feature" to EnglishVisual.NonFictionFeatureCard(
                clueText = "Which page at the FRONT of a book lists chapters in order with page numbers?"
            ),
            "Intensity Scale" to EnglishVisual.IntensityScaleCard(
                stepOne = "cool",
                stepTwo = "cold",
                label = "Pick STRONGEST word"
            ),
            "Alien Word Sound Buttons" to EnglishVisual.PhonicsSoundButtons(
                segments = listOf("sh", "o", "t", "e"),
                isSplitDigraph = true,
                barIndices = setOf(0, 1, 3),
                clueText = "Say each sound to decode!",
                isAlienWord = true
            ),
            "Line-Numbered Poem" to EnglishVisual.ReadingPassageCard(
                title = "Harbour Night",
                genreTag = "Poem",
                passage = "The silver moon climbs high above the bay,\nWhile sleepy fishing boats rock gently down;\nSoft ripples carry golden stars away,\nAnd quiet lanterns glimmer in the town.",
                showLineNumbers = true
            )
        )
    }
    var showEnglish by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        DevInlineSwitcherBar(
            items = listOf("Maths Diagrams (${mathsItems.size})", "English Cards (${englishItems.size})"),
            selectedIndex = if (showEnglish) 1 else 0,
            onSelect = { showEnglish = (it == 1) }
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(1),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (!showEnglish) {
                items(mathsItems, key = { it.first }) { (title, visual) ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            QuestionVisualCanvas(
                                visual = visual,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(170.dp)
                            )
                        }
                    }
                }
            } else {
                items(englishItems, key = { it.first }) { (title, visual) ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            EnglishVisualContent(
                                visual = visual,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}
