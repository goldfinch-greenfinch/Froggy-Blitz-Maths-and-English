package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.gamification.SeasonalEncounterEngine
import com.example.domain.gamification.SeasonalEncounterPrize
import com.example.domain.gamification.SeasonalEvent
import com.example.domain.gamification.WorldEncounter
import com.example.ui.theme.BerryPlum
import com.example.ui.theme.FrogGold
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.InkMuted
import com.example.ui.theme.SkyCerulean
import com.example.ui.theme.SkyCeruleanOnSoft
import com.example.ui.theme.SkyCeruleanSoft
import com.example.ui.theme.SproutEmerald
import com.example.ui.theme.SunnyAmberOnSoft
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI

/**
 * Interactive seasonal encounter overlay shown during UK holiday seasons:
 * pull a Christmas Cracker, crack open an Easter Egg, unseal a Valentine's Love Letter,
 * open a Heart-aversary Keepsake Box, or lift a Halloween Trick-or-Treat Pumpkin!
 */
@Composable
fun SeasonalSurpriseEncounterOverlay(
    encounter: WorldEncounter.SeasonalSurprise,
    onOpenSurprise: () -> Unit,
    onContinue: () -> Unit
) {
    val season = encounter.season
    val spec = remember(season) { SeasonalEncounterEngine.specFor(season) }
    val accentColor = Color(season.accentHex)
    val badgeBgColor = Color(season.badgeBgHex)
    val badgeTextColor = Color(season.badgeTextHex)

    val haptics = rememberFroggyHaptics()
    val sounds = LocalMiniGameSounds.current
    val biome = LocalActivePondBiome.current
    val reducedMotion = LocalReducedMotion.current
    val scope = rememberCoroutineScope()

    // Holiday-matched multi-tap micro-interaction before opening (#27)
    val requiredTaps = remember(season) {
        when (season) {
            SeasonalEvent.EASTER,
            SeasonalEvent.CHRISTMAS,
            SeasonalEvent.WINTER_SOLSTICE,
            SeasonalEvent.DIWALI,
            SeasonalEvent.VALENTINES,
            SeasonalEvent.HALLOWEEN,
            SeasonalEvent.BONFIRE_NIGHT,
            SeasonalEvent.NEW_YEAR,
            SeasonalEvent.CHINESE_NEW_YEAR -> 3
            else -> 2
        }
    }
    var tapCount by remember(season, encounter.isOpened) { mutableIntStateOf(0) }
    var skipReveal by remember(season, encounter.isOpened) { mutableStateOf(false) }

    val shakeX = remember(season) { Animatable(0f) }
    val wobbleDeg = remember(season) { Animatable(0f) }
    val scaleX = remember(season) { Animatable(1f) }
    val scaleY = remember(season) { Animatable(1f) }
    val openProgress = remember(season) { Animatable(if (encounter.isOpened) 1f else 0f) }
    val prizeReveal = remember(season) { Animatable(if (encounter.isOpened) 1f else 0f) }

    fun handleInteractiveTap() {
        if (encounter.isOpened) return
        val next = tapCount + 1
        if (next >= requiredTaps) {
            tapCount = requiredTaps
            haptics.rewardSlam()
            sounds.onSeasonalOpen()
            onOpenSurprise()
        } else {
            tapCount = next
            haptics.tap()
            sounds.onSeasonalTap()
            // Tactile crack / tug / wipe feedback pulse
            scope.launch {
                launch {
                    scaleX.animateTo(1.08f, tween(60))
                    scaleX.animateTo(1f, spring(dampingRatio = 0.55f))
                }
                launch {
                    scaleY.animateTo(0.92f, tween(60))
                    scaleY.animateTo(1f, spring(dampingRatio = 0.55f))
                }
                val dir = if (next % 2 == 1) 1f else -1f
                wobbleDeg.animateTo(dir * 7f, tween(55))
                wobbleDeg.animateTo(0f, spring(dampingRatio = 0.55f))
            }
        }
    }

    val ambient = rememberInfiniteTransition(label = "seasonal_ambient")
    val shimmerPhaseState = ambient.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(if (reducedMotion) 5200 else 2400, easing = LinearEasing), RepeatMode.Restart),
        label = "seasonal_shimmer"
    )
    val idleBobState = ambient.animateFloat(
        initialValue = -3.5f,
        targetValue = 3.5f,
        animationSpec = infiniteRepeatable(tween(1150, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "seasonal_bob"
    )

    LaunchedEffect(encounter.isOpened, skipReveal) {
        if (encounter.isOpened) {
            if (skipReveal || reducedMotion) {
                shakeX.snapTo(0f)
                wobbleDeg.snapTo(0f)
                scaleX.snapTo(1f)
                scaleY.snapTo(1f)
                openProgress.snapTo(1f)
                prizeReveal.snapTo(1f)
                return@LaunchedEffect
            }
            // Anticipation tug/squash -> joyful spring pop open!
            launch { scaleX.animateTo(1.10f, tween(80)) }
            launch { scaleY.animateTo(0.90f, tween(80)) }
            repeat(2) {
                launch { wobbleDeg.animateTo(6f, tween(45)) }
                shakeX.animateTo(10f, tween(45))
                launch { wobbleDeg.animateTo(-6f, tween(45)) }
                shakeX.animateTo(-10f, tween(45))
            }
            launch { wobbleDeg.animateTo(0f, tween(45)) }
            shakeX.animateTo(0f, tween(40))

            launch {
                scaleX.animateTo(0.94f, tween(80))
                scaleX.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
            }
            launch {
                scaleY.animateTo(1.12f, tween(80))
                scaleY.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
            }
            launch {
                openProgress.animateTo(
                    1f,
                    spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
                )
            }
            delay(180L)
            prizeReveal.animateTo(
                1f,
                spring(dampingRatio = 0.70f, stiffness = Spring.StiffnessMediumLow)
            )
        } else {
            openProgress.snapTo(0f)
            prizeReveal.snapTo(0f)
            shakeX.snapTo(0f)
            wobbleDeg.snapTo(0f)
            scaleX.snapTo(1f)
            scaleY.snapTo(1f)
        }
    }

    val badgeIcon = when (season) {
        SeasonalEvent.VALENTINES, SeasonalEvent.HEART_AVERSARY -> Icons.Filled.Favorite
        SeasonalEvent.NEW_YEAR, SeasonalEvent.CHINESE_NEW_YEAR, SeasonalEvent.BONFIRE_NIGHT, SeasonalEvent.CHRISTMAS -> Icons.Filled.Celebration
        SeasonalEvent.RAMADAN, SeasonalEvent.MID_AUTUMN, SeasonalEvent.WINTER_SOLSTICE -> Icons.Filled.NightsStay
        SeasonalEvent.SUMMER_SOLSTICE, SeasonalEvent.SUMMER_CARNIVAL -> Icons.Filled.WbSunny
        SeasonalEvent.HOLI, SeasonalEvent.DIWALI, SeasonalEvent.EASTER -> Icons.Filled.AutoAwesome
        SeasonalEvent.ST_PATRICKS, SeasonalEvent.THANKSGIVING -> Icons.Filled.Park
        else -> Icons.Filled.CardGiftcard
    }

    val scrimColor = Color(biome.bottomBgHex).copy(alpha = 0.45f)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(spec.backdropScrimHex).copy(alpha = 0.76f))
            .background(scrimColor)
            .clickable(enabled = encounter.isOpened && !skipReveal && prizeReveal.value < 0.99f) {
                haptics.tap()
                skipReveal = true
            }
            .safeDrawingPadding()
            .testTag("seasonal_surprise_overlay_${season.id}"),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .padding(horizontal = 18.dp, vertical = 14.dp),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(3.dp, accentColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 14.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(spec.cardGlowHex).copy(alpha = 0.34f),
                                MaterialTheme.colorScheme.surface
                            )
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = badgeBgColor,
                    border = BorderStroke(1.5.dp, accentColor)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = badgeIcon,
                            contentDescription = null,
                            tint = badgeTextColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = spec.badgeLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = badgeTextColor,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = if (encounter.isOpened) spec.openedTitle else spec.closedTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                if (!encounter.isOpened) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = spec.closedSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Interactive seasonal artwork (tap artwork or button below to open!)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .then(
                            if (!encounter.isOpened) {
                                Modifier
                                    .clickable(
                                        role = Role.Button,
                                        onClick = ::handleInteractiveTap
                                    )
                                    .semantics {
                                        contentDescription = spec.openButtonLabel
                                    }
                            } else {
                                Modifier
                            }
                        )
                        .testTag("seasonal_surprise_artwork"),
                    contentAlignment = Alignment.Center
                ) {
                    SeasonalSurpriseArtwork(
                        season = season,
                        openProgressProvider = {
                            if (encounter.isOpened) openProgress.value
                            else (tapCount.toFloat() / requiredTaps.toFloat()) * 0.24f
                        },
                        shimmerPhaseProvider = { shimmerPhaseState.value },
                        size = 162.dp,
                        modifier = Modifier.graphicsLayer {
                            translationX = shakeX.value
                            translationY = if (!encounter.isOpened) idleBobState.value else 0f
                            rotationZ = wobbleDeg.value
                            this.scaleX = scaleX.value
                            this.scaleY = scaleY.value
                        }
                    )
                }

                // Multi-tap progress indicator dots (#27)
                if (!encounter.isOpened) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(requiredTaps) { dotIdx ->
                            val filled = dotIdx < tapCount
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (filled) accentColor else accentColor.copy(alpha = 0.22f),
                                modifier = Modifier.size(width = if (filled) 22.dp else 10.dp, height = 8.dp)
                            ) {}
                        }
                    }
                    if (tapCount > 0) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.seasonal_tap_more, (requiredTaps - tapCount).coerceAtLeast(1)),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = accentColor
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (!encounter.isOpened) {
                    Button(
                        onClick = ::handleInteractiveTap,
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .miniGameActionSemantics(spec.openButtonLabel)
                            .testTag("seasonal_open_button")
                    ) {
                        Icon(badgeIcon, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (tapCount == 0) spec.openButtonLabel else "${spec.openButtonLabel} (${tapCount}/$requiredTaps)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    if (encounter.festiveNote.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = badgeBgColor.copy(alpha = 0.90f),
                            border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer {
                                    alpha = prizeReveal.value.coerceIn(0f, 1f)
                                    translationY = (1f - prizeReveal.value) * 18f
                                }
                        ) {
                            Text(
                                text = "“${encounter.festiveNote}”",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                fontStyle = FontStyle.Italic,
                                color = badgeTextColor,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    encounter.prize?.let { prize ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer {
                                    alpha = prizeReveal.value.coerceIn(0f, 1f)
                                    translationY = (1f - prizeReveal.value) * 26f
                                    val sc = 0.90f + 0.10f * prizeReveal.value
                                    this.scaleX = sc
                                    this.scaleY = sc
                                }
                        ) {
                            SeasonalPrizeCard(prize = prize, season = season)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    val prize = encounter.prize
                    val continueLabel = when (prize) {
                        is SeasonalEncounterPrize.Stamp -> "Press Stamp Into Book!"
                        is SeasonalEncounterPrize.Accessory -> "Check Out New Gear!"
                        else -> "Collect & Continue"
                    }
                    val continueColor = when (prize) {
                        is SeasonalEncounterPrize.Stamp -> BerryPlum
                        is SeasonalEncounterPrize.Accessory -> accentColor
                        else -> SproutEmerald
                    }
                    Button(
                        onClick = onContinue,
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = continueColor),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .testTag("seasonal_continue_button")
                    ) {
                        when (prize) {
                            is SeasonalEncounterPrize.Stamp -> {
                                Icon(Icons.Filled.Book, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            is SeasonalEncounterPrize.Accessory -> {
                                Icon(Icons.Filled.Checkroom, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            else -> Unit
                        }
                        Text(
                            text = continueLabel,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SeasonalPrizeCard(
    prize: SeasonalEncounterPrize,
    season: SeasonalEvent
) {
    when (prize) {
        is SeasonalEncounterPrize.GoldStars -> {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFFFFF5D6),
                border = BorderStroke(1.8.dp, FrogGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GoldStarTreasureEmblem(size = 48.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "+${prize.amount} Gold Stars",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = SunnyAmberOnSoft
                        )
                        Text(
                            text = "Festive pond bonus for the Mystery Shop!",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted
                        )
                    }
                }
            }
        }
        is SeasonalEncounterPrize.Key -> {
            val keyWord = if (prize.count == 1) "Pond Key" else "Pond Keys"
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = SkyCeruleanSoft,
                border = BorderStroke(1.8.dp, SkyCerulean),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OrnatePondKeyEmblem(size = 48.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "+${prize.count} $keyWord",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = SkyCeruleanOnSoft
                        )
                        Text(
                            text = "Unlock sunken treasure chests!",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted
                        )
                    }
                }
            }
        }
        is SeasonalEncounterPrize.Accessory -> {
            val isMythicTier = prize.accessory.rarity.tier >= 6
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(prize.accessory.rarity.badgeColorHex).copy(alpha = 0.96f),
                border = BorderStroke(2.dp, Color(season.accentHex)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AccessoryIconPreview(
                        accessory = prize.accessory,
                        size = 50.dp,
                        animate = prize.accessory.rarity.tier >= 4
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = prize.accessory.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isMythicTier) Color(prize.accessory.rarity.textColorHex) else InkCharcoal,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${season.shortBadge} Seasonal Gear • Unlocked in Wardrobe!",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isMythicTier) Color(prize.accessory.rarity.glowHex) else InkMuted
                        )
                    }
                }
            }
        }
        is SeasonalEncounterPrize.PetFood -> {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(prize.food.rarity.badgeBgHex),
                border = BorderStroke(1.8.dp, Color(prize.food.rarity.borderHex)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PetTreatIcon(treat = prize.food.toTreatInfo(), size = 48.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = prize.food.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(prize.food.rarity.badgeTextHex),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${prize.food.rarity.label} Pet Food • ${prize.food.dietGroupLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted
                        )
                    }
                }
            }
        }
        is SeasonalEncounterPrize.Stamp -> {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(prize.stamp.rarity.badgeBgHex),
                border = BorderStroke(2.dp, Color(prize.stamp.rarity.borderHex)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FrogStampArtwork(
                        stamp = prize.stamp,
                        collected = true,
                        size = 48.dp,
                        animateEffects = false
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${prize.stamp.name} Stamp!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = InkCharcoal
                        )
                        Text(
                            text = if (prize.isDuplicate) {
                                "${prize.stamp.rarity.label} Foil Upgrade +${prize.duplicateBonusStars} ★"
                            } else {
                                "NEW ${prize.stamp.rarity.label} Frog Stamp!"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(prize.stamp.rarity.badgeTextHex),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
