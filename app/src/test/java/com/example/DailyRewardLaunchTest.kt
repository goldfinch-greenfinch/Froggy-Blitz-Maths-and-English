package com.example

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.data.local.ChildProfileEntity
import com.example.domain.gamification.DailyBonusClaimOutcome
import com.example.domain.gamification.DailyBonusEngine
import com.example.domain.gamification.SeasonalEvent
import com.example.ui.screens.DailyRewardScreen
import com.example.ui.screens.LoadingScreen
import com.example.ui.theme.NumberSproutTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DailyRewardLaunchTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun loadingScreenWaitsForProfilesReadyBeforeFinishingOnce() {
        var ready by mutableStateOf(false)
        var finishedCount = 0

        composeTestRule.setContent {
            NumberSproutTheme {
                LoadingScreen(
                    isReady = ready,
                    onFinished = { finishedCount++ }
                )
            }
        }

        // Tapping splash before data is ready queues finish without firing prematurely
        composeTestRule.onNodeWithTag("loading_screen_root").performClick()
        composeTestRule.waitForIdle()
        assertEquals(0, finishedCount)

        // Once profiles finish loading, navigation fires exactly once
        ready = true
        composeTestRule.waitForIdle()
        assertEquals(1, finishedCount)

        // Extra taps do not fire duplicate navigations
        composeTestRule.onNodeWithTag("loading_screen_root").performClick()
        composeTestRule.waitForIdle()
        assertEquals(1, finishedCount)
    }

    @Test
    fun dailyRewardScreenClaimsRewardAndContinuesToPond() {
        val profile = ChildProfileEntity(
            id = 7L,
            name = "Lily",
            avatarKey = "default",
            startingYearGroup = 2,
            stars = 50,
            keys = 1
        )
        val todayKey = "2026-06-25"
        val yesterdayKey = "2026-06-24"
        var claimed by mutableStateOf(false)
        var outcome by mutableStateOf<DailyBonusClaimOutcome?>(null)
        var continuedToPond = false
        var switchedProfile = false

        composeTestRule.setContent {
            NumberSproutTheme {
                val status = if (claimed) {
                    DailyBonusEngine.evaluateStatus(
                        dailyBonusStreak = 1,
                        lastDailyBonusDate = todayKey,
                        totalDailyBonusesClaimed = 1,
                        todayKey = todayKey,
                        yesterdayKey = yesterdayKey
                    )
                } else {
                    DailyBonusEngine.evaluateStatus(
                        dailyBonusStreak = 0,
                        lastDailyBonusDate = "",
                        totalDailyBonusesClaimed = 0,
                        todayKey = todayKey,
                        yesterdayKey = yesterdayKey
                    )
                }
                DailyRewardScreen(
                    profile = profile,
                    status = status,
                    activeSeason = SeasonalEvent.NONE,
                    claimOutcome = outcome,
                    onClaimToday = {
                        claimed = true
                        outcome = DailyBonusClaimOutcome(
                            dayNumber = 1,
                            newStreak = 1,
                            starsAwarded = 15,
                            keysAwarded = 0,
                            headline = "Day 1 Claimed! +15 ★"
                        )
                    },
                    onContinueToPond = { continuedToPond = true },
                    onSwitchProfile = { switchedProfile = true }
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("daily_reward_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("daily_reward_greeting").assertIsDisplayed()
        composeTestRule.onNodeWithTag("daily_bonus_claim_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        assertTrue(claimed)
        composeTestRule.onNodeWithTag("daily_bonus_claimed_banner").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("daily_bonus_done_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertTrue(continuedToPond)

        composeTestRule.onNodeWithTag("daily_reward_switch_profile_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertTrue(switchedProfile)
    }

    @Test
    fun startupRouteSkipsDailyRewardWhenAlreadyClaimedToday() {
        val claimedRoute = DailyBonusEngine.resolveStartupRoute(
            profileIds = listOf(42L),
            canClaimDailyByProfileId = mapOf(42L to false)
        )
        assertEquals(
            com.example.domain.gamification.StartupRouteDecision.OpenHome(42L),
            claimedRoute
        )

        val unclaimedRoute = DailyBonusEngine.resolveStartupRoute(
            profileIds = listOf(42L),
            canClaimDailyByProfileId = mapOf(42L to true)
        )
        assertEquals(
            com.example.domain.gamification.StartupRouteDecision.OpenDailyReward(42L),
            unclaimedRoute
        )
    }
}
