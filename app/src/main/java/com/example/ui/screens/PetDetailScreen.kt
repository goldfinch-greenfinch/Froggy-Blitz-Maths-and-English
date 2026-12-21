package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.gamification.PetCareAction
import com.example.domain.gamification.PetCareEngine
import com.example.domain.gamification.PetCareMode
import com.example.domain.gamification.PetCareSnapshot
import com.example.domain.gamification.PetFoodCatalog
import com.example.domain.gamification.PetFoodItem
import com.example.domain.gamification.PondBiome
import com.example.domain.gamification.PondCritter
import com.example.ui.components.LocalTopRightHudWidth
import com.example.ui.components.PetSanctuaryStage
import com.example.ui.components.PetStageEffectEvent
import com.example.ui.components.PetTreatIcon
import com.example.ui.components.PondBiomeBackdrop
import com.example.ui.components.PondCritterPreviewIcon
import com.example.ui.components.WaterRippleProgressBar
import com.example.ui.components.rememberFroggyHaptics
import com.example.ui.theme.BerryPlum
import com.example.ui.theme.FrogGold
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.InkMuted
import com.example.ui.theme.SkyCerulean
import com.example.ui.theme.SproutEmerald
import com.example.ui.theme.SunnyAmber
import kotlinx.coroutines.delay

/**
 * Dedicated Pet Sanctuary screen where kids can inspect any unlocked pet up close,
 * give it a custom name, feed it its favourite treat, pet/cuddle it, clean it with
 * a bubble bath, track its bond level, and toggle it in their pond.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PetDetailScreen(
    critter: PondCritter,
    careSnapshot: PetCareSnapshot,
    biome: PondBiome,
    isEquippedInPond: Boolean,
    unlockedCritters: List<PondCritter>,
    petCareById: Map<String, PetCareSnapshot>,
    unlockedFoodIds: Set<String> = emptySet(),
    bondLevelUp: PetCareEngine.BondLevelUpEvent? = null,
    onDismissBondLevelUp: () -> Unit = {},
    onSelectOtherPet: (String) -> Unit,
    onRenamePet: (String) -> Unit,
    onSelectFood: (String) -> Unit = {},
    onFeedPet: (String) -> Unit,
    onPetCuddle: () -> Unit,
    onCleanPet: () -> Unit,
    onToggleEquipInPond: () -> Unit,
    onScrubSound: () -> Unit = {},
    onShowerSpraySound: () -> Unit = {},
    onHeartPopSound: () -> Unit = {},
    onTapSound: () -> Unit = {},
    onTabSwitchSound: () -> Unit = {},
    onLockedBumpSound: () -> Unit = {},
    onBackSound: () -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val effectiveCare = remember(careSnapshot) {
        PetCareEngine.withTimeDrift(careSnapshot)
    }
    val displayName = effectiveCare.displayName(critter)
    val foodMenu = remember(critter.id) { PetFoodCatalog.menuForCritter(critter.id) }
    val selectedFood = remember(critter.id, effectiveCare.selectedFoodId, unlockedFoodIds) {
        PetFoodCatalog.resolveSelectedFood(critter.id, effectiveCare.selectedFoodId, unlockedFoodIds)
    }
    val selectedTreat = remember(selectedFood.id) { selectedFood.toTreatInfo() }
    val rarityColor = Color(critter.rarity.borderHex)
    val rarityBg = Color(critter.rarity.badgeBgHex)
    val rarityText = Color(critter.rarity.badgeTextHex)

    val headerTextColor = if (biome.isDarkBackdrop) Color(0xFFF0FDF9) else InkCharcoal
    val headerSubColor = if (biome.isDarkBackdrop) Color(0xFFB7E4DC) else InkMuted

    var showRenameDialog by remember { mutableStateOf(false) }
    var lockedFoodHint by remember(critter.id) { mutableStateOf<String?>(null) }
    var activeCareMode by remember(critter.id) { mutableStateOf(PetCareMode.PET) }
    var isStageInteracting by remember { mutableStateOf(false) }
    var effectCounter by remember { mutableLongStateOf(0L) }
    var activeEffect by remember(critter.id) { mutableStateOf<PetStageEffectEvent?>(null) }

    val haptics = rememberFroggyHaptics()
    val topRightHudClearance = LocalTopRightHudWidth.current.takeIf { it > 0.dp } ?: 196.dp

    LaunchedEffect(activeEffect?.id) {
        val currentId = activeEffect?.id ?: return@LaunchedEffect
        delay(1750L)
        if (activeEffect?.id == currentId) {
            activeEffect = null
        }
    }

    LaunchedEffect(bondLevelUp?.newLevel, bondLevelUp?.critterId) {
        if (bondLevelUp != null) {
            haptics.rewardSlam()
            delay(3600L)
            onDismissBondLevelUp()
        }
    }

    fun triggerAction(action: PetCareAction) {
        haptics.tap()
        effectCounter += 1L
        val reaction = when (action) {
            PetCareAction.FEED -> {
                onFeedPet(selectedFood.id)
                selectedFood.yumMessage
            }
            PetCareAction.PET -> {
                onPetCuddle()
                "Aww! $displayName loves cuddles!"
            }
            PetCareAction.CLEAN -> {
                onCleanPet()
                "Splash! Sparkling clean & shiny!"
            }
        }
        activeEffect = PetStageEffectEvent(
            id = effectCounter,
            action = action,
            reactionText = reaction,
            treat = if (action == PetCareAction.FEED) selectedTreat else null
        )
    }

    Scaffold(containerColor = Color.Transparent) { innerPadding ->
        PondBiomeBackdrop(
            biome = biome,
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
                        .verticalScroll(rememberScrollState(), enabled = !isStageInteracting)
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Top Bar: Back + In Pond Toggle on the left so Top-Right Level & Star HUD stays clear
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = topRightHudClearance),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                            shadowElevation = 2.dp,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.testTag("pet_detail_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back to Pond",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Surface(
                            onClick = onToggleEquipInPond,
                            shape = RoundedCornerShape(50),
                            color = if (isEquippedInPond) SproutEmerald else MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                            border = BorderStroke(
                                1.5.dp,
                                if (isEquippedInPond) SproutEmerald else SproutEmerald.copy(alpha = 0.65f)
                            ),
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .align(Alignment.CenterVertically)
                                .minimumInteractiveComponentSize()
                                .testTag("pet_detail_equip_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = if (isEquippedInPond) Icons.Filled.CheckCircle else Icons.Filled.Pets,
                                    contentDescription = null,
                                    tint = if (isEquippedInPond) Color.White else SproutEmerald,
                                    modifier = Modifier.size(17.dp)
                                )
                                Text(
                                    text = if (isEquippedInPond) "In Pond" else "Add to Pond",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                    color = if (isEquippedInPond) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Pet Name Header + Edit Name Pill
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = displayName,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = headerTextColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .testTag("pet_detail_name_text")
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                            border = BorderStroke(1.2.dp, rarityColor.copy(alpha = 0.7f)),
                            shadowElevation = 2.dp
                        ) {
                            IconButton(
                                onClick = {
                                    onTapSound()
                                    showRenameDialog = true
                                },
                                modifier = Modifier.testTag("pet_detail_rename_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = "Name your pet",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = rarityBg,
                            border = BorderStroke(1.dp, rarityColor)
                        ) {
                            Text(
                                text = critter.rarity.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = rarityText,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                        Text(
                            text = if (effectiveCare.customName.isNotBlank()) {
                                "${critter.name} • ${effectiveCare.overallMood.label}"
                            } else {
                                effectiveCare.overallMood.label
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = headerSubColor
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (bondLevelUp != null) {
                        Surface(
                            onClick = onDismissBondLevelUp,
                            shape = RoundedCornerShape(18.dp),
                            color = Color(0xFFFFF3CC),
                            border = BorderStroke(1.8.dp, FrogGold),
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp)
                                .testTag("pet_bond_level_up_banner")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = FrogGold,
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.AutoAwesome,
                                            contentDescription = "Bond level up",
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Bond Level ${bondLevelUp.newLevel}! ${bondLevelUp.newTitle}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = InkCharcoal
                                    )
                                    Text(
                                        text = "+${bondLevelUp.bonusStars} ★ bonus for caring for $displayName!",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF8A5400)
                                    )
                                }
                            }
                        }
                    }

                    // Interactive Pet Sanctuary Stage (rub to pet, drag food to feed, sponge & shower hose to wash!)
                    PetSanctuaryStage(
                        critter = critter,
                        biome = biome,
                        cleanliness = effectiveCare.cleanliness,
                        careMode = activeCareMode,
                        selectedTreat = selectedTreat,
                        effectEvent = activeEffect,
                        onFeedCompleted = { triggerAction(PetCareAction.FEED) },
                        onPetRubCompleted = { triggerAction(PetCareAction.PET) },
                        onWashCompleted = { triggerAction(PetCareAction.CLEAN) },
                        onScrubSound = onScrubSound,
                        onShowerSpraySound = onShowerSpraySound,
                        onHeartPopSound = onHeartPopSound,
                        onStageInteractionChanged = { interacting -> isStageInteracting = interacting }
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // 3 Interactive Care Mode Selector Tiles: Feed | Pet | Wash
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PetActionTile(
                            label = "Feed",
                            sublabel = if (activeCareMode == PetCareMode.FEED) "Drag food!" else selectedFood.shortLabel,
                            icon = Icons.Filled.Restaurant,
                            accent = Color(selectedFood.primaryHex),
                            containerBg = Color(0xFFFFF7E0),
                            isSelected = activeCareMode == PetCareMode.FEED,
                            onClick = {
                                if (activeCareMode != PetCareMode.FEED) {
                                    onTabSwitchSound()
                                    activeCareMode = PetCareMode.FEED
                                } else {
                                    onTapSound()
                                }
                            },
                            customBadgeContent = {
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White,
                                    border = BorderStroke(1.5.dp, Color(selectedFood.primaryHex).copy(alpha = 0.65f)),
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        PetTreatIcon(treat = selectedTreat, size = 30.dp)
                                    }
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pet_action_feed_button")
                        )
                        PetActionTile(
                            label = "Pet",
                            sublabel = if (activeCareMode == PetCareMode.PET) "Rub pet!" else "Love Hearts",
                            icon = Icons.Filled.Favorite,
                            accent = Color(0xFFE0578A),
                            containerBg = Color(0xFFFFEBF2),
                            isSelected = activeCareMode == PetCareMode.PET,
                            onClick = {
                                if (activeCareMode != PetCareMode.PET) {
                                    onTabSwitchSound()
                                    activeCareMode = PetCareMode.PET
                                } else {
                                    onTapSound()
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pet_action_pet_button")
                        )
                        PetActionTile(
                            label = "Wash",
                            sublabel = if (activeCareMode == PetCareMode.WASH) "Sponge & Hose" else "Bath Time",
                            icon = Icons.Filled.CleaningServices,
                            accent = SkyCerulean,
                            containerBg = Color(0xFFE6F8FD),
                            isSelected = activeCareMode == PetCareMode.WASH,
                            onClick = {
                                if (activeCareMode != PetCareMode.WASH) {
                                    onTabSwitchSound()
                                    activeCareMode = PetCareMode.WASH
                                } else {
                                    onTapSound()
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pet_action_clean_button")
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Pet Food Menu / Pantry Selector Card
                    PetFoodMenuCard(
                        critterId = critter.id,
                        foodMenu = foodMenu,
                        selectedFood = selectedFood,
                        unlockedFoodIds = unlockedFoodIds,
                        lockedFoodHint = lockedFoodHint,
                        onSelectFood = { food ->
                            lockedFoodHint = null
                            activeCareMode = PetCareMode.FEED
                            onSelectFood(food.id)
                        },
                        onTapLockedFood = { food ->
                            onLockedBumpSound()
                            lockedFoodHint = "${food.rarity.label} treat! Play Treasure Chests, Lily Pads & Pond Encounters to unlock ${food.name}."
                        }
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Care Status Meters + Bond Level Card
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
                        ),
                        border = BorderStroke(1.3.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(11.dp)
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
                                        imageVector = Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        tint = FrogGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Bond Lvl ${effectiveCare.bondLevel} • ${effectiveCare.bondTitle}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.testTag("pet_bond_level_text")
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${(effectiveCare.bondLevelProgress * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            WaterRippleProgressBar(
                                progress = effectiveCare.bondLevelProgress,
                                fillColor = BerryPlum,
                                secondaryFillColor = FrogGold,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                height = 6.dp
                            )

                            PetStatMeterRow(
                                label = "Fullness",
                                value = effectiveCare.fullness,
                                icon = Icons.Filled.Restaurant,
                                barColor = SunnyAmber,
                                secondaryColor = FrogGold,
                                testTag = "pet_stat_fullness"
                            )
                            PetStatMeterRow(
                                label = "Happiness",
                                value = effectiveCare.happiness,
                                icon = Icons.Filled.Favorite,
                                barColor = Color(0xFFE0578A),
                                secondaryColor = Color(0xFFFF85A2),
                                testTag = "pet_stat_happiness"
                            )
                            PetStatMeterRow(
                                label = "Cleanliness",
                                value = effectiveCare.cleanliness,
                                icon = Icons.Filled.WaterDrop,
                                barColor = SkyCerulean,
                                secondaryColor = Color(0xFF72EFDD),
                                testTag = "pet_stat_cleanliness"
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PetTreatIcon(treat = selectedTreat, size = 24.dp)
                                Text(
                                    text = "Serving: ${selectedFood.name} (+${selectedFood.fullnessGain}% Tummy, +${selectedFood.happinessGain}% Happy, +${selectedFood.bondXpGain} Bond) • ${critter.description}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Quick Switcher Strip for other unlocked pets
                    if (unlockedCritters.size > 1) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Your Unlocked Pets (${unlockedCritters.size})",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = headerTextColor
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                unlockedCritters.forEach { other ->
                                    val selected = other.id == critter.id
                                    val otherSnap = petCareById[other.id]
                                    val otherNeedsCare = otherSnap != null && PetCareEngine.withTimeDrift(otherSnap).needsCare
                                    val otherName = otherSnap?.displayName(other)
                                        ?: other.name.substringBefore(" ")
                                    Surface(
                                        onClick = {
                                            if (!selected) {
                                                onTabSwitchSound()
                                                onSelectOtherPet(other.id)
                                            }
                                        },
                                        shape = RoundedCornerShape(18.dp),
                                        color = if (selected) {
                                            SproutEmerald.copy(alpha = 0.20f)
                                        } else {
                                            MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
                                        },
                                        border = BorderStroke(
                                            width = if (selected) 2.2.dp else 1.dp,
                                            color = if (selected) SproutEmerald else Color(other.rarity.borderHex).copy(alpha = 0.55f)
                                        ),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("pet_switcher_${other.id}")
                                    ) {
                                        Box {
                                            if (otherNeedsCare) {
                                                Surface(
                                                    shape = CircleShape,
                                                    color = Color(0xFFFF6B9D),
                                                    border = BorderStroke(1.2.dp, Color.White),
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .padding(5.dp)
                                                        .size(9.dp)
                                                        .testTag("pet_switcher_care_dot_${other.id}")
                                                ) {}
                                            }
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                            ) {
                                                PondCritterPreviewIcon(critter = other, size = 38.dp)
                                                Text(
                                                    text = otherName,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.widthIn(max = 76.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                }
            }
        }
    }

    if (showRenameDialog) {
        RenamePetDialog(
            speciesName = critter.name,
            currentCustomName = effectiveCare.customName,
            onDismiss = {
                onBackSound()
                showRenameDialog = false
            },
            onSave = { newName ->
                onRenamePet(newName)
                showRenameDialog = false
            }
        )
    }
}

@Composable
private fun PetFoodMenuCard(
    critterId: String,
    foodMenu: List<PetFoodItem>,
    selectedFood: PetFoodItem,
    unlockedFoodIds: Set<String>,
    lockedFoodHint: String?,
    onSelectFood: (PetFoodItem) -> Unit,
    onTapLockedFood: (PetFoodItem) -> Unit
) {
    val unlockedCount = remember(foodMenu, critterId, unlockedFoodIds) {
        foodMenu.count { PetFoodCatalog.isFoodUnlockedForCritter(it, critterId, unlockedFoodIds) }
    }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
        ),
        border = BorderStroke(1.3.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pet_food_pantry_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Restaurant,
                        contentDescription = null,
                        tint = SunnyAmber,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.pet_food_pantry_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = stringResource(R.string.pet_food_pantry_unlocked_count, unlockedCount, foodMenu.size),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = stringResource(R.string.pet_food_pantry_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val columns = if (maxWidth >= 420.dp) 3 else 2
                val rows = remember(foodMenu, columns) { foodMenu.chunked(columns) }
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rows.forEach { rowFoods ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowFoods.forEach { food ->
                                val isUnlocked = PetFoodCatalog.isFoodUnlockedForCritter(food, critterId, unlockedFoodIds)
                                val isSelected = isUnlocked && selectedFood.id == food.id
                                PetFoodOptionCard(
                                    food = food,
                                    isUnlocked = isUnlocked,
                                    isSelected = isSelected,
                                    onClick = {
                                        if (isUnlocked) onSelectFood(food) else onTapLockedFood(food)
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                )
                            }
                            repeat(columns - rowFoods.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            if (lockedFoodHint != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFFFF8E1),
                    border = BorderStroke(1.dp, FrogGold.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pet_food_locked_hint_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            tint = SunnyAmber,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = lockedFoodHint,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = InkCharcoal,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PetFoodOptionCard(
    food: PetFoodItem,
    isUnlocked: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val treatInfo = remember(food.id) { food.toTreatInfo() }
    val primaryColor = Color(food.primaryHex)
    val accentColor = Color(food.accentHex)
    val rarityColor = Color(food.rarity.borderHex)
    val rarityBg = Color(food.rarity.badgeBgHex)
    val rarityText = Color(food.rarity.badgeTextHex)
    val surfaceColor = MaterialTheme.colorScheme.surface
    val surfaceVariantColor = MaterialTheme.colorScheme.surfaceVariant
    val isDark = surfaceColor.luminance() < 0.5f

    // Always use 100% opaque blended surfaces so elevation & borders render crisply without muddy alpha artifacts
    val cardBg = when {
        isSelected -> if (isDark) lerp(surfaceColor, SproutEmerald, 0.24f) else Color(0xFFECFDF3)
        isUnlocked -> lerp(surfaceColor, accentColor, if (isDark) 0.16f else 0.34f)
        else -> lerp(surfaceColor, surfaceVariantColor, 0.72f)
    }
    val titleColor = when {
        isUnlocked -> MaterialTheme.colorScheme.onSurface
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val metaColor = when {
        isUnlocked -> MaterialTheme.colorScheme.onSurfaceVariant
        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = cardBg,
        border = BorderStroke(
            width = if (isSelected) 2.2.dp else 1.2.dp,
            color = when {
                isSelected -> SproutEmerald
                isUnlocked -> primaryColor.copy(alpha = 0.55f)
                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
            }
        ),
        shadowElevation = if (isSelected) 3.dp else 0.dp,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(if (isUnlocked) "pet_food_option_${food.id}" else "pet_food_locked_${food.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterVertically)
        ) {
            // Top badge: Selected check, Classic, or Rarity pill
            Surface(
                shape = RoundedCornerShape(50),
                color = when {
                    isSelected -> SproutEmerald
                    food.isStarter -> Color(0xFFE0F2FE)
                    else -> rarityBg
                },
                border = if (isSelected) null else BorderStroke(0.8.dp, if (food.isStarter) SkyCerulean else rarityColor)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(11.dp)
                        )
                    }
                    Text(
                        text = when {
                            isSelected -> stringResource(R.string.pet_food_selected_badge)
                            food.isStarter -> stringResource(R.string.pet_food_starter_badge)
                            else -> food.rarity.label
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = when {
                            isSelected -> Color.White
                            food.isStarter -> Color(0xFF0369A1)
                            else -> rarityText
                        },
                        maxLines = 1
                    )
                }
            }

            // Treat icon medallion (dimmed + lock badge if locked)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(46.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isUnlocked) Color.White else lerp(cardBg, Color.White, 0.55f),
                    border = BorderStroke(
                        1.4.dp,
                        if (isUnlocked) primaryColor.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                    ),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        PetTreatIcon(
                            treat = treatInfo,
                            size = 32.dp,
                            modifier = Modifier.alpha(if (isUnlocked) 1f else 0.30f)
                        )
                    }
                }
                if (!isUnlocked) {
                    Surface(
                        shape = CircleShape,
                        color = InkCharcoal.copy(alpha = 0.80f),
                        modifier = Modifier.size(22.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = stringResource(R.string.pet_food_locked_label),
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }

            Text(
                text = if (isUnlocked) food.shortLabel else stringResource(R.string.pet_food_locked_label),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )

            Text(
                text = if (isUnlocked) {
                    "+${food.fullnessGain}% • +${food.bondXpGain} XP"
                } else {
                    "Pond Encounter"
                },
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = metaColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun PetActionTile(
    label: String,
    sublabel: String,
    icon: ImageVector,
    accent: Color,
    containerBg: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    customBadgeContent: (@Composable () -> Unit)? = null
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = if (isSelected) lerp(containerBg, accent, 0.14f) else containerBg,
        border = BorderStroke(
            width = if (isSelected) 2.8.dp else 1.5.dp,
            color = if (isSelected) accent else accent.copy(alpha = 0.50f)
        ),
        shadowElevation = if (isSelected) 6.dp else 2.dp,
        modifier = modifier.minimumInteractiveComponentSize()
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            if (isSelected) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Active mode",
                    tint = accent,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 7.dp, end = 7.dp)
                        .size(16.dp)
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (customBadgeContent != null) {
                    customBadgeContent()
                } else {
                    Surface(
                        shape = CircleShape,
                        color = accent,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = Color.White,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = InkCharcoal,
                    maxLines = 1
                )
                Text(
                    text = sublabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                    color = if (isSelected) InkCharcoal else InkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun PetStatMeterRow(
    label: String,
    value: Int,
    icon: ImageVector,
    barColor: Color,
    secondaryColor: Color,
    testTag: String
) {
    val animatedProgress by animateFloatAsState(
        targetValue = (value / 100f).coerceIn(0f, 1f),
        animationSpec = tween(360),
        label = "stat_$label"
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = barColor,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = "$value%",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                color = barColor
            )
        }
        WaterRippleProgressBar(
            progress = animatedProgress,
            fillColor = barColor,
            secondaryFillColor = secondaryColor,
            trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f),
            height = 7.dp
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RenamePetDialog(
    speciesName: String,
    currentCustomName: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var draft by remember(currentCustomName) { mutableStateOf(currentCustomName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        title = {
            Text(
                text = "Name Your Pet",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Give your $speciesName a fun nickname!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = draft,
                    onValueChange = { next ->
                        if (next.length <= PetCareEngine.MAX_NAME_LENGTH) draft = next
                    },
                    singleLine = true,
                    label = { Text("Pet nickname") },
                    placeholder = { Text(speciesName) },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pet_rename_input")
                )
                Text(
                    text = "Quick ideas:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PetCareEngine.suggestedNames.take(8).forEach { idea ->
                        Surface(
                            onClick = { draft = idea },
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text(
                                text = idea,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(draft) },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SproutEmerald),
                modifier = Modifier.testTag("pet_rename_save_button")
            ) {
                Text("Save Name", fontWeight = FontWeight.Bold, color = Color.White)
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (currentCustomName.isNotBlank()) {
                    TextButton(onClick = { onSave("") }) {
                        Text("Reset")
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        }
    )
}
