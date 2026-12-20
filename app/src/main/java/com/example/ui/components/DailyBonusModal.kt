package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.domain.gamification.DailyBonusClaimOutcome
import com.example.domain.gamification.DailyBonusDaySlot
import com.example.domain.gamification.DailyBonusSlotState
import com.example.domain.gamification.DailyBonusStatus
import com.example.domain.gamification.SeasonalEvent
import com.example.ui.theme.BerryPlum
import com.example.ui.theme.FrogGold
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.InkMuted
import com.example.ui.theme.SkyCerulean
import com.example.ui.theme.SproutEmerald
import com.example.ui.theme.SunnyAmber

/**
 * Interactive 7-day Daily Pond Bonus tick-off calendar dialog.
 * Players tap today's glowing day card (or the Collect button) to tick it off and earn
 * escalating stars, keys, pet treats, stamps, and UK seasonal accessories/biomes.
 */
@Composable
fun DailyBonusModal(
    status: DailyBonusStatus,
    activeSeason: SeasonalEvent,
    claimOutcome: DailyBonusClaimOutcome?,
    onClaimToday: () -> Unit,
    onDismiss: () -> Unit
) {
    val pulseTransition = rememberInfiniteTransition(label = "daily_bonus_pulse")
    val claimPulse by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(820, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "daily_bonus_card_pulse"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(2.dp, FrogGold.copy(alpha = 0.85f)),
            shadowElevation = 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 24.dp)
                .widthIn(max = 520.dp)
                .testTag("daily_bonus_modal")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Row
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
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.CalendarMonth,
                                    contentDescription = null,
                                    tint = Color(0xFF9A5B00),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.daily_bonus_title),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (status.canClaimToday) {
                                    stringResource(R.string.daily_bonus_subtitle_ready)
                                } else {
                                    stringResource(R.string.daily_bonus_subtitle_done)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("daily_bonus_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close Daily Bonus",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Streak & Seasonal Info Strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFFFFF0D9),
                        border = BorderStroke(1.2.dp, SunnyAmber),
                        modifier = Modifier.testTag("daily_bonus_streak_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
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
                                    "Day ${status.currentStreak} Streak"
                                } else {
                                    "Start Streak!"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF7A3A00)
                            )
                        }
                    }

                    if (activeSeason.isActiveHoliday) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(activeSeason.badgeBgHex),
                            border = BorderStroke(1.2.dp, Color(activeSeason.badgeBorderHex)),
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color(activeSeason.badgeTextHex),
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "${activeSeason.displayName} Gifts!",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(activeSeason.badgeTextHex),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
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

                // Days 1-3 Row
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

                // Days 4-6 Row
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

                // Primary Action Button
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
                } else {
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("daily_bonus_done_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (claimOutcome != null) "Awesome! Back to Pond" else "Come Back Tomorrow!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun DailyBonusClaimedCelebrationCard(
    outcome: DailyBonusClaimOutcome,
    activeSeason: SeasonalEvent
) {
    val bgBrush = Brush.horizontalGradient(
        colors = listOf(
            Color(0xFFE6FAEE),
            Color(0xFFFFF7D6)
        )
    )
    Surface(
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.8.dp, SproutEmerald),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("daily_bonus_claimed_banner")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(bgBrush)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = Color(0xFFD97706),
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Day ${outcome.dayInCycle} Ticked Off! (Streak: ${outcome.newStreak})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = InkCharcoal
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (outcome.starsAwarded > 0) {
                    Text(
                        text = "+${outcome.starsAwarded} ★ Stars",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF9A5B00)
                    )
                }
                if (outcome.keysAwarded > 0) {
                    Text(
                        text = "+${outcome.keysAwarded} Pond Key${if (outcome.keysAwarded > 1) "s" else ""}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF0369A1)
                    )
                }
            }

            outcome.bonusItemSummary?.let { bonusText ->
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (activeSeason.isActiveHoliday) Color(activeSeason.badgeBgHex) else Color.White,
                    border = BorderStroke(
                        1.dp,
                        if (activeSeason.isActiveHoliday) Color(activeSeason.badgeBorderHex) else BerryPlum.copy(alpha = 0.5f)
                    )
                ) {
                    Text(
                        text = bonusText,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (activeSeason.isActiveHoliday) Color(activeSeason.badgeTextHex) else BerryPlum,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
internal fun DailyBonusDayCard(
    slot: DailyBonusDaySlot,
    pulseScale: Float,
    onTapClaim: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isClaimed = slot.state == DailyBonusSlotState.CLAIMED
    val isToday = slot.state == DailyBonusSlotState.CLAIMABLE_TODAY
    val def = slot.definition

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = when {
            isClaimed -> Color(0xFFE7F9EE)
            isToday -> Color(0xFFFFF6D1)
            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        },
        border = BorderStroke(
            width = if (isToday) 2.2.dp else 1.2.dp,
            color = when {
                isClaimed -> SproutEmerald
                isToday -> FrogGold
                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
            }
        ),
        shadowElevation = if (isToday) 4.dp else 0.dp,
        modifier = modifier
            .scale(pulseScale)
            .minimumInteractiveComponentSize()
            .heightIn(min = 104.dp)
            .testTag("daily_bonus_day_${def.dayNumber}")
            .then(if (isToday) Modifier.clickable(onClick = onTapClaim) else Modifier)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Day label pill
            Surface(
                shape = RoundedCornerShape(50),
                color = when {
                    isClaimed -> SproutEmerald
                    isToday -> Color(0xFFE09F00)
                    else -> MaterialTheme.colorScheme.surface
                }
            ) {
                Text(
                    text = "Day ${def.dayNumber}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isClaimed || isToday) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                )
            }

            // Status / Gift icon
            Box(
                modifier = Modifier.size(30.dp),
                contentAlignment = Alignment.Center
            ) {
                when {
                    isClaimed -> Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Ticked off",
                        tint = SproutEmerald,
                        modifier = Modifier.size(28.dp)
                    )
                    def.bonusPrizeLabel != null -> Icon(
                        imageVector = Icons.Filled.CardGiftcard,
                        contentDescription = null,
                        tint = if (isToday) BerryPlum else MaterialTheme.colorScheme.primary.copy(alpha = 0.72f),
                        modifier = Modifier.size(26.dp)
                    )
                    def.keys > 0 -> Icon(
                        imageVector = Icons.Filled.Key,
                        contentDescription = null,
                        tint = if (isToday) SkyCerulean else SkyCerulean.copy(alpha = 0.72f),
                        modifier = Modifier.size(24.dp)
                    )
                    else -> Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = if (isToday) SunnyAmber else SunnyAmber.copy(alpha = 0.72f),
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            Text(
                text = "+${def.stars} ★" + if (def.keys > 0) " • ${def.keys}K" else "",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                color = if (isClaimed || isToday) InkCharcoal else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                textAlign = TextAlign.Center
            )

            val footer = when {
                isClaimed -> "Ticked!"
                isToday -> "Tap!"
                def.bonusPrizeLabel != null -> def.bonusPrizeLabel!!
                else -> "Stars"
            }
            Text(
                text = footer,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (isClaimed || isToday) FontWeight.Bold else FontWeight.Medium,
                color = when {
                    isClaimed -> SproutEmerald
                    isToday -> Color(0xFF9A5B00)
                    else -> InkMuted
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
internal fun DailyBonusGrandDayCard(
    slot: DailyBonusDaySlot,
    activeSeason: SeasonalEvent,
    pulseScale: Float,
    onTapClaim: () -> Unit
) {
    val isClaimed = slot.state == DailyBonusSlotState.CLAIMED
    val isToday = slot.state == DailyBonusSlotState.CLAIMABLE_TODAY
    val def = slot.definition

    val unreachedCardBg = lerp(
        MaterialTheme.colorScheme.surface,
        MaterialTheme.colorScheme.tertiaryContainer,
        0.52f
    )
    val grandTitleColor = if (isClaimed || isToday) InkCharcoal else MaterialTheme.colorScheme.onSurface

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = when {
            isClaimed -> Color(0xFFE7F9EE)
            isToday -> Color(0xFFFFF2C2)
            else -> unreachedCardBg
        },
        border = BorderStroke(
            width = if (isToday) 2.4.dp else 1.4.dp,
            color = when {
                isClaimed -> SproutEmerald
                isToday -> FrogGold
                else -> FrogGold.copy(alpha = 0.55f)
            }
        ),
        shadowElevation = if (isToday) 5.dp else 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .scale(pulseScale)
            .minimumInteractiveComponentSize()
            .testTag("daily_bonus_day_7")
            .then(if (isToday) Modifier.clickable(onClick = onTapClaim) else Modifier)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = if (isClaimed) SproutEmerald else FrogGold,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isClaimed) Icons.Filled.CheckCircle else Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = if (isClaimed) Color.White else Color(0xFF5C3400),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Day 7 Grand Pond Prize!",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = grandTitleColor
                )
                val grandSub = if (activeSeason.isActiveHoliday) {
                    "+${def.stars} ★ • ${def.keys} Keys • ${activeSeason.displayName} Surprise!"
                } else {
                    "+${def.stars} ★ • ${def.keys} Keys • Pond Collectible or Gear!"
                }
                Text(
                    text = grandSub,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF6B3E00),
                    maxLines = 2
                )
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = when {
                    isClaimed -> SproutEmerald
                    isToday -> Color(0xFFE09F00)
                    else -> Color.White.copy(alpha = 0.8f)
                }
            ) {
                Text(
                    text = when {
                        isClaimed -> "Ticked!"
                        isToday -> "Collect!"
                        else -> "Day 7"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isClaimed || isToday) Color.White else Color(0xFF6B3E00),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}
