package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PeopleOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ChildProfileEntity
import com.example.data.local.parsedEquippedAccessories
import com.example.data.local.resolvedActiveBiome
import com.example.data.local.resolvedFrogAppearance
import com.example.domain.gamification.DailyBonusClaimOutcome
import com.example.domain.gamification.DailyBonusSlotState
import com.example.domain.gamification.DailyBonusStatus
import com.example.domain.gamification.SeasonalCalendar
import com.example.domain.gamification.SeasonalEvent
import com.example.ui.components.DailyBonusClaimedCelebrationCard
import com.example.ui.components.DailyBonusDayCard
import com.example.ui.components.DailyBonusGrandDayCard
import com.example.ui.components.LilyPadStagePodium
import com.example.ui.components.PondBiomeBackdrop
import com.example.ui.components.ProfileAvatar
import com.example.ui.theme.FrogGold
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.InkMuted
import com.example.ui.theme.PondLilyBright
import com.example.ui.theme.SproutEmerald
import com.example.ui.theme.SunnyAmber

/**
 * Full-screen Daily Pond Bonus destination shown straight after the game loads.
 * Displays the player's frog on their active pond biome alongside the 7-day tick-off reward
 * calendar so they can collect today's reward and hop straight into the Pond.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DailyRewardScreen(
    profile: ChildProfileEntity,
    status: DailyBonusStatus,
    activeSeason: SeasonalEvent = SeasonalCalendar.currentSeason(),
    claimOutcome: DailyBonusClaimOutcome? = null,
    onClaimToday: () -> Unit,
    onContinueToPond: () -> Unit,
    onSwitchProfile: (() -> Unit)? = null
) {
    BackHandler(onBack = onContinueToPond)

    val appearance = remember(profile.avatarKey, profile.equippedSkinId) {
        profile.resolvedFrogAppearance()
    }
    val equipped = remember(profile.equippedAccessories) {
        profile.parsedEquippedAccessories()
    }
    val equippedBiome = remember(profile.equippedBiomeId, activeSeason) {
        profile.resolvedActiveBiome(activeSeason)
    }

    val headerTextColor = if (equippedBiome.isDarkBackdrop) Color(0xFFF0FDF9) else InkCharcoal
    val headerSubtextColor = if (equippedBiome.isDarkBackdrop) Color(0xFFB7E4DC) else InkMuted

    val pulseTransition = rememberInfiniteTransition(label = "daily_reward_screen_pulse")
    val claimPulse by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(820, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "daily_reward_card_pulse"
    )

    Scaffold(
        containerColor = Color.Transparent,
        modifier = Modifier.testTag("daily_reward_screen")
    ) { innerPadding ->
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
                        .widthIn(max = 580.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val topRightHudClearance = com.example.ui.components.LocalTopRightHudWidth.current.takeIf { it > 0.dp } ?: 168.dp
                    // Top Utility Bar — leave top-right clear for PersistentStarHudOverlay
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = topRightHudClearance),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (onSwitchProfile != null) {
                            Surface(
                                onClick = onSwitchProfile,
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                                shadowElevation = 2.dp,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("daily_reward_switch_profile_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.PeopleOutline,
                                        contentDescription = stringResource(R.string.home_switch_profile),
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Frogs",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }

                        Surface(
                            onClick = onContinueToPond,
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                            border = BorderStroke(1.2.dp, SproutEmerald.copy(alpha = 0.6f)),
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("daily_reward_pond_shortcut_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.daily_reward_go_to_pond_short),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = stringResource(R.string.daily_reward_continue_to_pond),
                                    tint = SproutEmerald,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Compact Frog Greeting Stage
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(106.dp),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        LilyPadStagePodium(
                            modifier = Modifier
                                .width(156.dp)
                                .height(38.dp),
                            padColor = PondLilyBright,
                            rippleColor = Color(equippedBiome.accentHex),
                            animate = true
                        )
                        ProfileAvatar(
                            appearance = appearance,
                            equippedAccessories = equipped,
                            size = 86.dp,
                            borderColor = if (equippedBiome.isDarkBackdrop) Color(0xFF72EFDD) else Color.White,
                            borderWidth = 3.5.dp,
                            animateIdle = true,
                            modifier = Modifier
                                .padding(bottom = 14.dp)
                                .testTag("daily_reward_frog_avatar")
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = stringResource(R.string.daily_reward_welcome_back, profile.name),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = headerTextColor,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("daily_reward_greeting")
                    )

                    Text(
                        text = if (status.canClaimToday) {
                            stringResource(R.string.daily_bonus_subtitle_ready)
                        } else {
                            stringResource(R.string.daily_bonus_subtitle_done)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = headerSubtextColor,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
                    )

                    // Elevated 7-Day Daily Reward Calendar Card
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
                        border = BorderStroke(2.dp, FrogGold.copy(alpha = 0.85f)),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("daily_reward_calendar_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Calendar Title & Streak Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = Color(0xFFFFF3CC),
                                        border = BorderStroke(1.4.dp, FrogGold),
                                        modifier = Modifier.size(42.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Filled.CalendarMonth,
                                                contentDescription = null,
                                                tint = Color(0xFF9A5B00),
                                                modifier = Modifier.size(23.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = stringResource(R.string.daily_bonus_title),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color(0xFFFFF0D9),
                                    border = BorderStroke(1.2.dp, SunnyAmber),
                                    modifier = Modifier.testTag("daily_bonus_streak_pill")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.LocalFireDepartment,
                                            contentDescription = null,
                                            tint = Color(0xFFE85D04),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = if (status.currentStreak > 0) {
                                                "Day ${status.currentStreak}"
                                            } else {
                                                "Day 1!"
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFF7A3A00)
                                        )
                                    }
                                }
                            }

                            if (activeSeason.isActiveHoliday) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color(activeSeason.badgeBgHex),
                                    border = BorderStroke(1.2.dp, Color(activeSeason.badgeBorderHex)),
                                    modifier = Modifier.align(Alignment.Start)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.AutoAwesome,
                                            contentDescription = null,
                                            tint = Color(activeSeason.badgeTextHex),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "${activeSeason.displayName} Bonus Gifts!",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(activeSeason.badgeTextHex),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            // Celebration Summary Banner right after ticking off today!
                            if (claimOutcome != null) {
                                Spacer(modifier = Modifier.height(12.dp))
                                DailyBonusClaimedCelebrationCard(
                                    outcome = claimOutcome,
                                    activeSeason = activeSeason
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Days 1–3 Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                status.slots.take(3).forEach { slot ->
                                    DailyBonusDayCard(
                                        slot = slot,
                                        pulseScale = if (slot.state == DailyBonusSlotState.CLAIMABLE_TODAY) claimPulse else 1f,
                                        onTapClaim = onClaimToday,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Days 4–6 Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                status.slots.drop(3).take(3).forEach { slot ->
                                    DailyBonusDayCard(
                                        slot = slot,
                                        pulseScale = if (slot.state == DailyBonusSlotState.CLAIMABLE_TODAY) claimPulse else 1f,
                                        onTapClaim = onClaimToday,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Day 7 Grand Prize Wide Card
                            status.slots.getOrNull(6)?.let { day7 ->
                                DailyBonusGrandDayCard(
                                    slot = day7,
                                    activeSeason = activeSeason,
                                    pulseScale = if (day7.state == DailyBonusSlotState.CLAIMABLE_TODAY) claimPulse else 1f,
                                    onTapClaim = onClaimToday
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Primary Action CTA
                            if (status.canClaimToday) {
                                Button(
                                    onClick = onClaimToday,
                                    shape = RoundedCornerShape(18.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = SproutEmerald,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(54.dp)
                                        .testTag("daily_bonus_claim_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CardGiftcard,
                                        contentDescription = null,
                                        modifier = Modifier.size(21.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Tick Off Day ${status.nextDayInCycle} & Collect!",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                TextButton(
                                    onClick = onContinueToPond,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("daily_reward_skip_button")
                                ) {
                                    Text(
                                        text = stringResource(R.string.daily_reward_skip_for_now),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            } else {
                                Button(
                                    onClick = onContinueToPond,
                                    shape = RoundedCornerShape(18.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(54.dp)
                                        .testTag("daily_bonus_done_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (claimOutcome != null) {
                                            stringResource(R.string.daily_reward_continue_after_claim)
                                        } else {
                                            stringResource(R.string.daily_reward_continue_to_pond)
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}
