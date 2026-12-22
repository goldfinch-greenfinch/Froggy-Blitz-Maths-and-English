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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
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
import com.example.domain.gamification.FireflyConnectResult
import com.example.domain.gamification.FlyFrenzyResult
import com.example.domain.gamification.FrogBirthdayEngine
import com.example.domain.gamification.FrogspawnDefenceResult
import com.example.domain.gamification.LilyPadLeapResult
import com.example.domain.gamification.MiniGameId
import com.example.domain.gamification.PebbleSkimResult
import com.example.domain.gamification.PendingFrogBirthday
import com.example.domain.gamification.SeasonalEvent
import com.example.domain.gamification.SlotOutcome
import com.example.domain.gamification.TadpoleDashResult
import com.example.domain.gamification.TadpoleWheelOutcome
import com.example.domain.gamification.WorldEncounter
import com.example.domain.gamification.WorldEncounterEngine
import com.example.domain.gamification.PondCollectibleCatalog
import com.example.ui.components.CroakChorusEncounterOverlay
import com.example.ui.components.FireflyConnectEncounterOverlay
import com.example.ui.components.FlyFrenzyEncounterOverlay
import com.example.ui.components.FrogBirthdayOverlay
import com.example.ui.components.FrogRewardUnlockedOverlay
import com.example.ui.components.FrogspawnDefenceEncounterOverlay
import com.example.ui.components.LilyPadLeapEncounterOverlay
import com.example.ui.components.PebbleSkimEncounterOverlay
import com.example.ui.components.LocalActivePondBiome
import com.example.ui.components.LocalMiniGameFrog
import com.example.ui.components.LocalMiniGameSounds
import com.example.ui.components.LocalReducedMotion
import com.example.ui.components.LuckyLilyPadEncounterOverlay
import com.example.ui.components.MiniGameFrogContext
import com.example.ui.components.MiniGameSoundHooks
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
import com.example.ui.components.rememberSystemReducedMotion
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
    LILY_PAD_LEAP(
        title = "Lily Pad Leap",
        subtitle = "1-fall river jumper — lily pads, fast currents & bouncy shrooms",
        badgeTag = "LEAP"
    ),
    PEBBLE_SKIM(
        title = "Pebble Skim",
        subtitle = "Dock slingshot stone skimmer with wind, moving logs & bank boulders",
        badgeTag = "SKIM"
    ),
    FIREFLY_CONNECT(
        title = "Firefly Swarm",
        subtitle = "Sweep glowing matching firefly chains & dodge purple Storm Gnats",
        badgeTag = "FIREFLY"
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
    SEASONAL_NEW_YEAR(
        title = "New Year's Party Popper",
        subtitle = "Pull the golden string for midnight confetti & a New Year prize",
        badgeTag = "NEW YR"
    ),
    SEASONAL_CHINESE_NEW_YEAR(
        title = "Lucky Red Envelope",
        subtitle = "Unseal the crimson & gold hongbao for Lunar New Year fortune",
        badgeTag = "CNY"
    ),
    SEASONAL_VALENTINES(
        title = "Valentine's Love Letter",
        subtitle = "Unseal the ruby wax heart for a rosy pond note & prize",
        badgeTag = "LOVE"
    ),
    SEASONAL_RAMADAN(
        title = "Glowing Ramadan Lantern",
        subtitle = "Light the brass fanoos lantern for moonlit starlight & prize",
        badgeTag = "RAMADAN"
    ),
    SEASONAL_ST_PATRICKS(
        title = "Lucky Pot of Gold",
        subtitle = "Peek in the shamrock cauldron at rainbow's end for golden luck",
        badgeTag = "CLOVER"
    ),
    SEASONAL_HOLI(
        title = "Holi Colour Powder Pot",
        subtitle = "Burst the spring festival pot in vibrant rainbow gulal clouds",
        badgeTag = "HOLI"
    ),
    SEASONAL_EASTER(
        title = "Easter Surprise Egg",
        subtitle = "Crack open the painted spring egg for a meadow surprise",
        badgeTag = "EASTER"
    ),
    SEASONAL_SUMMER_SOLSTICE(
        title = "Midsummer Sunburst Dial",
        subtitle = "Spin the golden sundial to awaken longest-day solstice magic",
        badgeTag = "SOLSTICE"
    ),
    SEASONAL_HEART_AVERSARY(
        title = "Heart-aversary Keepsake Box",
        subtitle = "Untie the golden ribbon & lift the twin-heart keepsake lid",
        badgeTag = "HEART"
    ),
    SEASONAL_SUMMER_CARNIVAL(
        title = "Beach Treasure Shell",
        subtitle = "Open the coral scallop shell for a shining seaside pearl & prize",
        badgeTag = "SUMMER"
    ),
    SEASONAL_MID_AUTUMN(
        title = "Golden Mooncake Tin",
        subtitle = "Lift the jade mooncake tin lid beneath the full harvest moon",
        badgeTag = "MOON"
    ),
    SEASONAL_HALLOWEEN(
        title = "Trick-or-Treat Pumpkin",
        subtitle = "Lift the glowing jack-o'-lantern lid for a spooky pond treat",
        badgeTag = "SPOOKY"
    ),
    SEASONAL_BONFIRE_NIGHT(
        title = "Bonfire Crackle Rocket",
        subtitle = "Launch the striped firework rocket for a 5 Nov sky burst",
        badgeTag = "BONFIRE"
    ),
    SEASONAL_DIWALI(
        title = "Glowing Diwali Diya",
        subtitle = "Kindle the painted clay diya lamp for Festival of Lights joy",
        badgeTag = "DIWALI"
    ),
    SEASONAL_THANKSGIVING(
        title = "Harvest Cornucopia Basket",
        subtitle = "Spill autumn harvest treats & maple leaves from the basket",
        badgeTag = "HARVEST"
    ),
    SEASONAL_WINTER_SOLSTICE(
        title = "Aurora Crystal Snow Globe",
        subtitle = "Shake the frosted crystal globe to summon northern lights",
        badgeTag = "AURORA"
    ),
    SEASONAL_CHRISTMAS(
        title = "Christmas Cracker",
        subtitle = "Pull the festive British cracker for a BANG, frog joke & prize",
        badgeTag = "XMAS"
    );

    fun seasonalEventOrNull(): SeasonalEvent? = when (this) {
        SEASONAL_NEW_YEAR -> SeasonalEvent.NEW_YEAR
        SEASONAL_CHINESE_NEW_YEAR -> SeasonalEvent.CHINESE_NEW_YEAR
        SEASONAL_VALENTINES -> SeasonalEvent.VALENTINES
        SEASONAL_RAMADAN -> SeasonalEvent.RAMADAN
        SEASONAL_ST_PATRICKS -> SeasonalEvent.ST_PATRICKS
        SEASONAL_HOLI -> SeasonalEvent.HOLI
        SEASONAL_EASTER -> SeasonalEvent.EASTER
        SEASONAL_SUMMER_SOLSTICE -> SeasonalEvent.SUMMER_SOLSTICE
        SEASONAL_HEART_AVERSARY -> SeasonalEvent.HEART_AVERSARY
        SEASONAL_SUMMER_CARNIVAL -> SeasonalEvent.SUMMER_CARNIVAL
        SEASONAL_MID_AUTUMN -> SeasonalEvent.MID_AUTUMN
        SEASONAL_HALLOWEEN -> SeasonalEvent.HALLOWEEN
        SEASONAL_BONFIRE_NIGHT -> SeasonalEvent.BONFIRE_NIGHT
        SEASONAL_DIWALI -> SeasonalEvent.DIWALI
        SEASONAL_THANKSGIVING -> SeasonalEvent.THANKSGIVING
        SEASONAL_WINTER_SOLSTICE -> SeasonalEvent.WINTER_SOLSTICE
        SEASONAL_CHRISTMAS -> SeasonalEvent.CHRISTMAS
        else -> null
    }

    fun createFreshEncounter(bestScore: Int = 0): WorldEncounter {
        seasonalEventOrNull()?.let { season ->
            return WorldEncounter.SeasonalSurprise(season = season)
        }
        return when (this) {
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
            LILY_PAD_LEAP -> WorldEncounter.LilyPadLeap(bestScore = bestScore)
            PEBBLE_SKIM -> WorldEncounter.PebbleSkim(bestScore = bestScore)
            FIREFLY_CONNECT -> WorldEncounter.FireflyConnect(bestScore = bestScore)
            TADPOLE_WHEEL -> WorldEncounter.TadpoleWheel(streakMilestone = 15)
            BIRTHDAY_BALLOON_POP -> WorldEncounter.SlotMachine()
            else -> WorldEncounter.SlotMachine()
        }
    }

    fun miniGameIdOrNull(): MiniGameId? = when (this) {
        FLY_FRENZY -> MiniGameId.FLY_FRENZY
        FROGSPAWN_DEFENCE -> MiniGameId.FROGSPAWN_DEFENCE
        TADPOLE_DASH -> MiniGameId.TADPOLE_DASH
        CROAK_CHORUS -> MiniGameId.CROAK_CHORUS
        LILY_PAD_LEAP -> MiniGameId.LILY_PAD_LEAP
        PEBBLE_SKIM -> MiniGameId.PEBBLE_SKIM
        FIREFLY_CONNECT -> MiniGameId.FIREFLY_CONNECT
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
    onLeapJumpSound: (Boolean) -> Unit = {},
    onLeapLandSound: (Boolean) -> Unit = {},
    onLeapSplashSound: () -> Unit = {},
    onFinishLilyPadLeap: (LilyPadLeapResult) -> Unit = {},
    onPebbleSkipSound: (Int) -> Unit = {},
    onPebbleTargetHitSound: (Int) -> Unit = {},
    onPebbleReedBumpSound: () -> Unit = {},
    onFinishPebbleSkim: (PebbleSkimResult) -> Unit = {},
    onFireflyChimeSound: (Int) -> Unit = {},
    onFireflyRoundClearSound: (Int) -> Unit = {},
    onFireflyWrongSound: () -> Unit = {},
    onFinishFireflyConnect: (FireflyConnectResult) -> Unit = {},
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
        val qaBiome = remember(state.encounter) {
            val seasonalEvent = (state.encounter as? WorldEncounter.SeasonalSurprise)?.season
            if (seasonalEvent != null) {
                PondCollectibleCatalog.biomes.firstOrNull { it.seasonalEvent == seasonalEvent }
                    ?: PondCollectibleCatalog.biomes.first()
            } else {
                PondCollectibleCatalog.biomes.first()
            }
        }
        val qaFrogCtx = remember {
            MiniGameFrogContext(
                appearance = FrogAppearance.starterPresets.first().second,
                equippedAccessories = EquippedAccessories.EMPTY
            )
        }
        val qaSounds = remember(onSlotReelTick, onChorusRoundClearSound, onLogBonkSound) {
            MiniGameSoundHooks(
                onUiTap = { onSlotReelTick() },
                onHopSafe = { onChorusRoundClearSound(it) },
                onHopSplash = { onLogBonkSound() },
                onLilyFlip = { onSlotReelTick() },
                onLilyWin = { onChorusRoundClearSound(1) },
                onChestUnlock = { onChorusRoundClearSound(2) },
                onChestLocked = { onLogBonkSound() },
                onSeasonalOpen = { onChorusRoundClearSound(2) },
                onSeasonalTap = { onSlotReelTick() },
                onBalloonPop = { onChorusRoundClearSound(1) },
                onCountdownTick = { isGo -> if (isGo) onChorusRoundClearSound(1) else onSlotReelTick() }
            )
        }
        val reducedMotion = rememberSystemReducedMotion()
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .testTag("dev_encounter_viewport")
        ) {
            CompositionLocalProvider(
                LocalActivePondBiome provides qaBiome,
                LocalMiniGameFrog provides qaFrogCtx,
                LocalMiniGameSounds provides qaSounds,
                LocalReducedMotion provides reducedMotion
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
                        is WorldEncounter.LilyPadLeap -> {
                            LilyPadLeapEncounterOverlay(
                                encounter = enc,
                                onJumpSound = onLeapJumpSound,
                                onLandSound = onLeapLandSound,
                                onSplashSound = onLeapSplashSound,
                                onFinish = onFinishLilyPadLeap,
                                onContinue = onEncounterContinue
                            )
                        }
                        is WorldEncounter.PebbleSkim -> {
                            PebbleSkimEncounterOverlay(
                                encounter = enc,
                                onSkipSound = onPebbleSkipSound,
                                onTargetHitSound = onPebbleTargetHitSound,
                                onReedBumpSound = onPebbleReedBumpSound,
                                onFinish = onFinishPebbleSkim,
                                onContinue = onEncounterContinue
                            )
                        }
                        is WorldEncounter.FireflyConnect -> {
                            FireflyConnectEncounterOverlay(
                                encounter = enc,
                                onChimeSound = onFireflyChimeSound,
                                onRoundClearSound = onFireflyRoundClearSound,
                                onWrongSound = onFireflyWrongSound,
                                onFinish = onFinishFireflyConnect,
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
                        is WorldEncounter.PondShop -> {
                            com.example.ui.screens.ShopOfferMilestoneOverlay(
                                encounter = enc,
                                starBalance = 140,
                                onVisitShop = onEncounterContinue,
                                onSkipShop = onEncounterContinue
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
                    val seasonalEvent = preset.seasonalEventOrNull()
                    val chipBg = when {
                        seasonalEvent != null -> Color(seasonalEvent.badgeBgHex)
                        preset == DevEncounterPreset.CHEST_WOODEN ||
                            preset == DevEncounterPreset.CHEST_EMERALD ||
                            preset == DevEncounterPreset.CHEST_ROYAL -> SunnyAmberSoft
                        preset == DevEncounterPreset.SLOT_MACHINE ||
                            preset == DevEncounterPreset.TADPOLE_WHEEL -> BerryPlumSoft
                        else -> SproutEmeraldSoft
                    }
                    val chipFg = when {
                        seasonalEvent != null -> Color(seasonalEvent.badgeTextHex)
                        preset == DevEncounterPreset.CHEST_WOODEN ||
                            preset == DevEncounterPreset.CHEST_EMERALD ||
                            preset == DevEncounterPreset.CHEST_ROYAL -> SunnyAmberOnSoft
                        preset == DevEncounterPreset.SLOT_MACHINE ||
                            preset == DevEncounterPreset.TADPOLE_WHEEL -> BerryPlumOnSoft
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
