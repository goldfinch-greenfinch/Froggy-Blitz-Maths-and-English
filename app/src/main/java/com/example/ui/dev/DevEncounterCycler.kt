package com.example.ui.dev

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.frog.EquippedAccessories
import com.example.domain.frog.FrogAppearance
import com.example.domain.gamification.ChestTier
import com.example.domain.gamification.CroakChorusResult
import com.example.domain.gamification.FlyFrenzyResult
import com.example.domain.gamification.FrogBirthdayEngine
import com.example.domain.gamification.FrogspawnDefenceResult
import com.example.domain.gamification.MiniGameId
import com.example.domain.gamification.PendingFrogBirthday
import com.example.domain.gamification.SeasonalEvent
import com.example.domain.gamification.SlotOutcome
import com.example.domain.gamification.TadpoleDashResult
import com.example.domain.gamification.TadpoleWheelOutcome
import com.example.domain.gamification.WorldEncounter
import com.example.domain.gamification.WorldEncounterEngine
import com.example.ui.components.CroakChorusEncounterOverlay
import com.example.ui.components.FlyFrenzyEncounterOverlay
import com.example.ui.components.FrogBirthdayOverlay
import com.example.ui.components.FrogRewardUnlockedOverlay
import com.example.ui.components.FrogspawnDefenceEncounterOverlay
import com.example.ui.components.LuckyLilyPadEncounterOverlay
import com.example.ui.components.PendingFoodUnlockReveal
import com.example.ui.components.PendingFrogRewardReveal
import com.example.ui.components.PendingPetReveal
import com.example.ui.components.PendingStampReveal
import com.example.ui.components.PetFoodUnlockedOverlay
import com.example.ui.components.PetUnlockedAnimationOverlay
import com.example.ui.components.RiskOrKeepHopEncounterOverlay
import com.example.ui.components.SeasonalSurpriseEncounterOverlay
import com.example.ui.components.SlotMachineEncounterOverlay
import com.example.ui.components.StampBookAddAnimationOverlay
import com.example.ui.components.TadpoleDashEncounterOverlay
import com.example.ui.components.TadpoleWheelEncounterOverlay
import com.example.ui.components.TreasureChestEncounterOverlay
import com.example.ui.theme.BerryPlum
import com.example.ui.theme.BerryPlumOnSoft
import com.example.ui.theme.BerryPlumSoft
import com.example.ui.theme.SkyCerulean
import com.example.ui.theme.SkyCeruleanOnSoft
import com.example.ui.theme.SkyCeruleanSoft
import com.example.ui.theme.SproutEmerald
import com.example.ui.theme.SproutEmeraldOnSoft
import com.example.ui.theme.SproutEmeraldSoft
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.SunnyAmberOnSoft
import com.example.ui.theme.SunnyAmberSoft

enum class DevQaMode {
    CATEGORIES,
    ENCOUNTERS,
    VISUALS
}

enum class DevEncounterPreset(
    val title: String,
    val subtitle: String,
    val badgeTag: String
) {
    SLOT_MACHINE(
        title = "Pond Slot Machine",
        subtitle = "3-reel lever pull for stars, keys, or stamps",
        badgeTag = "SLOT"
    ),
    CHEST_WOODEN(
        title = "Sunken Wooden Chest",
        subtitle = "Requires 1 Pond Key (toggle Keys above to test)",
        badgeTag = "CHEST 1K"
    ),
    CHEST_EMERALD(
        title = "Sunken Emerald Chest",
        subtitle = "Requires 2 Pond Keys (toggle Keys above to test)",
        badgeTag = "CHEST 2K"
    ),
    CHEST_ROYAL(
        title = "Sunken Royal Chest",
        subtitle = "Requires 3 Pond Keys (toggle Keys above to test)",
        badgeTag = "CHEST 3K"
    ),
    LUCKY_LILY_PADS(
        title = "Lucky Lily Pads",
        subtitle = "Tap 1 of 3 bobbing lily pads to flip prizes",
        badgeTag = "LILY PAD"
    ),
    RISK_OR_KEEP_HOP(
        title = "Risk-or-Keep Frog Hop",
        subtitle = "Press your luck across 3 wobbly lily pads",
        badgeTag = "FROG HOP"
    ),
    FLY_FRENZY(
        title = "Fly Frenzy",
        subtitle = "Tap speedy black flies for 2★, 3★, or 6★ before time runs out",
        badgeTag = "FLIES"
    ),
    FROGSPAWN_DEFENCE(
        title = "Pond Frogspawn Defence",
        subtitle = "Tap pond predators away to save frogspawn for Gold",
        badgeTag = "DEFENCE"
    ),
    TADPOLE_DASH(
        title = "Tadpole Dash",
        subtitle = "3-lane rushing stream runner — grab pearls & dodge logs",
        badgeTag = "DASH"
    ),
    CROAK_CHORUS(
        title = "Croak Chorus",
        subtitle = "Repeat the glowing amphibian pond melody to grow Stars",
        badgeTag = "CHORUS"
    ),
    TADPOLE_WHEEL(
        title = "Tadpole Wheel of Fortune",
        subtitle = "15-streak celebratory prize wheel",
        badgeTag = "WHEEL"
    ),
    BIRTHDAY_BALLOON_POP(
        title = "Frog Birthday Balloon Pop",
        subtitle = "New-year Frog Birthday party + random free gift game",
        badgeTag = "BIRTHDAY"
    ),
    SEASONAL_CHRISTMAS(
        title = "Christmas Cracker",
        subtitle = "Pull the festive British cracker for a BANG, frog joke & prize",
        badgeTag = "XMAS"
    ),
    SEASONAL_EASTER(
        title = "Easter Surprise Egg",
        subtitle = "Crack open the painted spring egg for a meadow surprise",
        badgeTag = "EASTER"
    ),
    SEASONAL_VALENTINES(
        title = "Valentine's Love Letter",
        subtitle = "Unseal the ruby wax heart for a rosy pond note & prize",
        badgeTag = "LOVE"
    ),
    SEASONAL_HEART_AVERSARY(
        title = "Heart-aversary Keepsake Box",
        subtitle = "Untie the golden ribbon & lift the twin-heart keepsake lid",
        badgeTag = "HEART"
    ),
    SEASONAL_HALLOWEEN(
        title = "Trick-or-Treat Pumpkin",
        subtitle = "Lift the glowing jack-o'-lantern lid for a spooky pond treat",
        badgeTag = "SPOOKY"
    );

    fun createFreshEncounter(bestScore: Int = 0): WorldEncounter = when (this) {
        SLOT_MACHINE -> WorldEncounter.SlotMachine()
        CHEST_WOODEN -> WorldEncounter.TreasureChest(tier = ChestTier.WOODEN)
        CHEST_EMERALD -> WorldEncounter.TreasureChest(tier = ChestTier.EMERALD)
        CHEST_ROYAL -> WorldEncounter.TreasureChest(tier = ChestTier.ROYAL)
        LUCKY_LILY_PADS -> WorldEncounter.LuckyLilyPads(
            pads = WorldEncounterEngine.generateLuckyLilyPads(ownedStampIds = emptySet())
        )
        RISK_OR_KEEP_HOP -> WorldEncounter.RiskOrKeepHop()
        FLY_FRENZY -> WorldEncounter.FlyFrenzy(bestScore = bestScore)
        FROGSPAWN_DEFENCE -> WorldEncounter.FrogspawnDefence(bestScore = bestScore)
        TADPOLE_DASH -> WorldEncounter.TadpoleDash(bestScore = bestScore)
        CROAK_CHORUS -> WorldEncounter.CroakChorus(bestScore = bestScore)
        TADPOLE_WHEEL -> WorldEncounter.TadpoleWheel(streakMilestone = 15)
        BIRTHDAY_BALLOON_POP -> WorldEncounter.SlotMachine()
        SEASONAL_CHRISTMAS -> WorldEncounter.SeasonalSurprise(season = SeasonalEvent.CHRISTMAS)
        SEASONAL_EASTER -> WorldEncounter.SeasonalSurprise(season = SeasonalEvent.EASTER)
        SEASONAL_VALENTINES -> WorldEncounter.SeasonalSurprise(season = SeasonalEvent.VALENTINES)
        SEASONAL_HEART_AVERSARY -> WorldEncounter.SeasonalSurprise(season = SeasonalEvent.HEART_AVERSARY)
        SEASONAL_HALLOWEEN -> WorldEncounter.SeasonalSurprise(season = SeasonalEvent.HALLOWEEN)
    }

    fun miniGameIdOrNull(): MiniGameId? = when (this) {
        FLY_FRENZY -> MiniGameId.FLY_FRENZY
        FROGSPAWN_DEFENCE -> MiniGameId.FROGSPAWN_DEFENCE
        TADPOLE_DASH -> MiniGameId.TADPOLE_DASH
        CROAK_CHORUS -> MiniGameId.CROAK_CHORUS
        else -> null
    }

    fun createFreshBirthday(): PendingFrogBirthday? = if (this == BIRTHDAY_BALLOON_POP) {
        FrogBirthdayEngine.createPendingBirthday(
            ageYears = 6,
            ownedAccessoryIds = emptySet(),
            ownedStampIds = emptySet(),
            ownedCollectibleIds = emptySet(),
            ownedFoodIds = emptySet()
        )
    } else null
}

data class DevEncounterUiState(
    val currentIndex: Int = 0,
    val instanceId: Int = 0,
    val encounter: WorldEncounter = DevEncounterPreset.entries.first().createFreshEncounter(),
    val simulatedKeys: Int = 0,
    val pendingBirthday: PendingFrogBirthday? = null,
    val pendingStampReveal: PendingStampReveal? = null,
    val pendingPetReveal: PendingPetReveal? = null,
    val pendingFoodUnlock: PendingFoodUnlockReveal? = null,
    val pendingFrogReward: PendingFrogRewardReveal? = null
) {
    val presets: List<DevEncounterPreset>
        get() = DevEncounterPreset.entries

    val currentPreset: DevEncounterPreset
        get() = presets[currentIndex.coerceIn(0, presets.lastIndex)]

    val totalCount: Int
        get() = presets.size
}

@Composable
fun DevEncounterCyclerHost(
    state: DevEncounterUiState,
    onAdjustSimulatedKeys: (Int) -> Unit,
    onPullSlotLever: () -> Unit,
    onSlotReelTick: () -> Unit,
    onSlotRevealComplete: (SlotOutcome) -> Unit,
    onUnlockChest: () -> Unit,
    onPickLilyPad: (Int) -> Unit,
    onHopNextFrogPad: () -> Unit,
    onBankFrogHopPot: () -> Unit,
    onSpinTadpoleWheel: () -> Unit,
    onWheelTick: (Double) -> Unit,
    onTadpoleWheelRevealComplete: (TadpoleWheelOutcome) -> Unit,
    onFlyCaughtSound: (Int) -> Unit = {},
    onFinishFlyFrenzy: (FlyFrenzyResult) -> Unit = {},
    onPredatorRepelSound: () -> Unit = {},
    onSpawnEatenSound: () -> Unit = {},
    onFinishFrogspawnDefence: (FrogspawnDefenceResult) -> Unit = {},
    onGemCollectedSound: (Int) -> Unit = {},
    onLogBonkSound: () -> Unit = {},
    onFinishTadpoleDash: (TadpoleDashResult) -> Unit = {},
    onChorusPadSound: (Int) -> Unit = {},
    onChorusRoundClearSound: (Int) -> Unit = {},
    onChorusWrongSound: () -> Unit = {},
    onFinishCroakChorus: (CroakChorusResult) -> Unit = {},
    onOpenSeasonalSurprise: () -> Unit = {},
    onEncounterContinue: () -> Unit,
    onStampSlamSound: (Int) -> Unit,
    onPetUnlockedSound: (Int) -> Unit = {},
    onFoodUnlockedSound: (Int) -> Unit = {},
    onFrogRewardUnlockedSound: (Int) -> Unit = {},
    onDismissStampReveal: () -> Unit,
    onDismissRewardReveal: () -> Unit = onDismissStampReveal,
    onPickBirthdayGift: (Int) -> Unit = {},
    onClaimBirthdayGift: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val preset = state.currentPreset
    val isChest = preset != DevEncounterPreset.BIRTHDAY_BALLOON_POP && state.encounter is WorldEncounter.TreasureChest

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Compact telemetry + simulated keys bar for Sunken Chest testing
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.2.dp, SunnyAmber.copy(alpha = 0.65f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("dev_encounter_header")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = SunnyAmberSoft,
                        border = BorderStroke(1.dp, SunnyAmber.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = preset.badgeTag,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = SunnyAmberOnSoft,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = preset.title,
                            style = MaterialTheme.typography.titleSmall,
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

                if (isChest) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Key,
                                contentDescription = null,
                                tint = SkyCerulean,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Simulated Keys: ${state.simulatedKeys}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.testTag("dev_encounter_keys_count")
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = { onAdjustSimulatedKeys(-1) },
                                enabled = state.simulatedKeys > 0,
                                shape = CircleShape,
                                color = SkyCeruleanSoft,
                                border = BorderStroke(1.dp, SkyCerulean.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("dev_encounter_keys_minus")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Remove,
                                        contentDescription = "Remove simulated key",
                                        tint = SkyCeruleanOnSoft,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Surface(
                                onClick = { onAdjustSimulatedKeys(1) },
                                enabled = state.simulatedKeys < 5,
                                shape = CircleShape,
                                color = SkyCeruleanSoft,
                                border = BorderStroke(1.dp, SkyCerulean.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("dev_encounter_keys_plus")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Add,
                                        contentDescription = "Add simulated key",
                                        tint = SkyCeruleanOnSoft,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Exact production encounter overlay hosted inside a clipped sandbox viewport
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .testTag("dev_encounter_viewport")
        ) {
            val stampReveal = state.pendingStampReveal
            val petReveal = state.pendingPetReveal
            val foodReveal = state.pendingFoodUnlock
            val frogRewardReveal = state.pendingFrogReward
            val birthdayReveal = state.pendingBirthday
            when {
                birthdayReveal != null -> {
                    key("bday_${state.instanceId}_${birthdayReveal.ageYears}") {
                        FrogBirthdayOverlay(
                            birthday = birthdayReveal,
                            frogName = "Sprout",
                            frogAppearance = FrogAppearance.starterPresets.first().second,
                            equippedAccessories = EquippedAccessories.EMPTY,
                            onPickGift = onPickBirthdayGift,
                            onClaimGift = onClaimBirthdayGift
                        )
                    }
                }
                stampReveal != null -> {
                    key("stamp_${state.instanceId}_${stampReveal.stamp.id}") {
                        StampBookAddAnimationOverlay(
                            reveal = stampReveal,
                            onStampSlamSound = { onStampSlamSound(stampReveal.stamp.rarity.ordinal) },
                            onContinue = onDismissStampReveal
                        )
                    }
                }
                petReveal != null -> {
                    key("pet_${state.instanceId}_${petReveal.critter.id}") {
                        PetUnlockedAnimationOverlay(
                            reveal = petReveal,
                            onHatchSound = { onPetUnlockedSound(petReveal.critter.rarity.ordinal) },
                            onContinue = { onDismissRewardReveal() }
                        )
                    }
                }
                foodReveal != null -> {
                    key("food_${state.instanceId}_${foodReveal.food.id}") {
                        PetFoodUnlockedOverlay(
                            reveal = foodReveal,
                            onUnlockSound = { onFoodUnlockedSound(foodReveal.food.rarity.ordinal) },
                            onDismiss = onDismissRewardReveal
                        )
                    }
                }
                frogRewardReveal != null -> {
                    key("reward_${state.instanceId}_${frogRewardReveal.hashCode()}") {
                        FrogRewardUnlockedOverlay(
                            reveal = frogRewardReveal,
                            frogAppearance = FrogAppearance.starterPresets.first().second,
                            equippedAccessories = EquippedAccessories.EMPTY,
                            onUnlockSound = onFrogRewardUnlockedSound,
                            onDismiss = { onDismissRewardReveal() }
                        )
                    }
                }
                else -> {
                key(state.instanceId) {
                    when (val enc = state.encounter) {
                        is WorldEncounter.SlotMachine -> {
                            SlotMachineEncounterOverlay(
                                encounter = enc,
                                onPullLever = onPullSlotLever,
                                onReelTick = onSlotReelTick,
                                onRevealComplete = onSlotRevealComplete,
                                onContinue = onEncounterContinue
                            )
                        }
                        is WorldEncounter.TreasureChest -> {
                            TreasureChestEncounterOverlay(
                                encounter = enc,
                                playerKeys = state.simulatedKeys,
                                onUnlockChest = onUnlockChest,
                                onContinue = onEncounterContinue
                            )
                        }
                        is WorldEncounter.LuckyLilyPads -> {
                            LuckyLilyPadEncounterOverlay(
                                encounter = enc,
                                onPickPad = onPickLilyPad,
                                onContinue = onEncounterContinue
                            )
                        }
                        is WorldEncounter.RiskOrKeepHop -> {
                            RiskOrKeepHopEncounterOverlay(
                                encounter = enc,
                                frogAppearance = FrogAppearance.starterPresets.first().second,
                                equippedAccessories = EquippedAccessories.EMPTY,
                                onHopNextPad = onHopNextFrogPad,
                                onBankPot = onBankFrogHopPot,
                                onContinue = onEncounterContinue
                            )
                        }
                        is WorldEncounter.TadpoleWheel -> {
                            TadpoleWheelEncounterOverlay(
                                encounter = enc,
                                onSpinWheel = onSpinTadpoleWheel,
                                onWheelTick = onWheelTick,
                                onRevealComplete = onTadpoleWheelRevealComplete,
                                onContinue = onEncounterContinue
                            )
                        }
                        is WorldEncounter.FlyFrenzy -> {
                            FlyFrenzyEncounterOverlay(
                                encounter = enc,
                                frogAppearance = FrogAppearance.starterPresets.first().second,
                                equippedAccessories = EquippedAccessories.EMPTY,
                                onFlyCaughtSound = onFlyCaughtSound,
                                onFinish = onFinishFlyFrenzy,
                                onContinue = onEncounterContinue
                            )
                        }
                        is WorldEncounter.FrogspawnDefence -> {
                            FrogspawnDefenceEncounterOverlay(
                                encounter = enc,
                                onPredatorRepelSound = onPredatorRepelSound,
                                onSpawnEatenSound = onSpawnEatenSound,
                                onFinish = onFinishFrogspawnDefence,
                                onContinue = onEncounterContinue
                            )
                        }
                        is WorldEncounter.TadpoleDash -> {
                            TadpoleDashEncounterOverlay(
                                encounter = enc,
                                onGemCollectedSound = onGemCollectedSound,
                                onLogBonkSound = onLogBonkSound,
                                onFinish = onFinishTadpoleDash,
                                onContinue = onEncounterContinue
                            )
                        }
                        is WorldEncounter.CroakChorus -> {
                            CroakChorusEncounterOverlay(
                                encounter = enc,
                                onChorusPadSound = onChorusPadSound,
                                onRoundClearSound = onChorusRoundClearSound,
                                onWrongSound = onChorusWrongSound,
                                onFinish = onFinishCroakChorus,
                                onContinue = onEncounterContinue
                            )
                        }
                        is WorldEncounter.SeasonalSurprise -> {
                            SeasonalSurpriseEncounterOverlay(
                                encounter = enc,
                                onOpenSurprise = onOpenSeasonalSurprise,
                                onContinue = onEncounterContinue
                            )
                        }
                    }
                }
            }
            }
        }
    }
}

@Composable
fun DevEncounterJumpDialog(
    presets: List<DevEncounterPreset>,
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
                    imageVector = Icons.Filled.Casino,
                    contentDescription = null,
                    tint = SunnyAmber,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = stringResource(R.string.dev_encounter_jump_title, presets.size),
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
                    val chipBg = when (preset) {
                        DevEncounterPreset.CHEST_WOODEN,
                        DevEncounterPreset.CHEST_EMERALD,
                        DevEncounterPreset.CHEST_ROYAL -> SunnyAmberSoft
                        DevEncounterPreset.SLOT_MACHINE,
                        DevEncounterPreset.TADPOLE_WHEEL -> BerryPlumSoft
                        DevEncounterPreset.SEASONAL_CHRISTMAS -> Color(SeasonalEvent.CHRISTMAS.badgeBgHex)
                        DevEncounterPreset.SEASONAL_EASTER -> Color(SeasonalEvent.EASTER.badgeBgHex)
                        DevEncounterPreset.SEASONAL_VALENTINES -> Color(SeasonalEvent.VALENTINES.badgeBgHex)
                        DevEncounterPreset.SEASONAL_HEART_AVERSARY -> Color(SeasonalEvent.HEART_AVERSARY.badgeBgHex)
                        DevEncounterPreset.SEASONAL_HALLOWEEN -> Color(SeasonalEvent.HALLOWEEN.badgeBgHex)
                        else -> SproutEmeraldSoft
                    }
                    val chipFg = when (preset) {
                        DevEncounterPreset.CHEST_WOODEN,
                        DevEncounterPreset.CHEST_EMERALD,
                        DevEncounterPreset.CHEST_ROYAL -> SunnyAmberOnSoft
                        DevEncounterPreset.SLOT_MACHINE,
                        DevEncounterPreset.TADPOLE_WHEEL -> BerryPlumOnSoft
                        DevEncounterPreset.SEASONAL_CHRISTMAS -> Color(SeasonalEvent.CHRISTMAS.badgeTextHex)
                        DevEncounterPreset.SEASONAL_EASTER -> Color(SeasonalEvent.EASTER.badgeTextHex)
                        DevEncounterPreset.SEASONAL_VALENTINES -> Color(SeasonalEvent.VALENTINES.badgeTextHex)
                        DevEncounterPreset.SEASONAL_HEART_AVERSARY -> Color(SeasonalEvent.HEART_AVERSARY.badgeTextHex)
                        DevEncounterPreset.SEASONAL_HALLOWEEN -> Color(SeasonalEvent.HALLOWEEN.badgeTextHex)
                        else -> SproutEmeraldOnSoft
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
                            .testTag("dev_jump_encounter_${preset.name}")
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
                modifier = Modifier.testTag("dev_encounter_jump_close")
            ) {
                Text(stringResource(R.string.stats_drilldown_close))
            }
        }
    )
}
