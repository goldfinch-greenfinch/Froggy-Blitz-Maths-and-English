package com.example

import android.content.ContentValues
import android.database.Cursor
import android.database.sqlite.SQLiteTransactionListener
import android.os.CancellationSignal
import android.util.Pair
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteQuery
import androidx.sqlite.db.SupportSQLiteStatement
import com.example.audio.SoundEffectsPlayer
import com.example.data.local.AppDatabase
import com.example.domain.frog.AccessoryCatalog
import com.example.domain.gamification.DailyBonusEngine
import com.example.domain.gamification.DailyBonusSlotState
import com.example.domain.gamification.PondCollectibleCatalog
import com.example.domain.gamification.SeasonalCalendar
import com.example.domain.gamification.SeasonalEncounterEngine
import com.example.domain.gamification.SeasonalEncounterPrize
import com.example.domain.gamification.SeasonalEvent
import com.example.domain.gamification.StartupRouteDecision
import com.example.domain.gamification.WorldEncounter
import com.example.domain.gamification.WorldEncounterEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale
import kotlin.random.Random

class SeasonalAndDailyBonusTest {

    @Test
    fun ukSeasonalCalendarResolvesAllHolidaysIncludingHeartAversary() {
        // New Year's Eve & New Year (27 Dec – 6 Jan)
        assertEquals(SeasonalEvent.NEW_YEAR, SeasonalCalendar.seasonFor(12, 27))
        assertEquals(SeasonalEvent.NEW_YEAR, SeasonalCalendar.seasonFor(12, 31))
        assertEquals(SeasonalEvent.NEW_YEAR, SeasonalCalendar.seasonFor(1, 1))
        assertEquals(SeasonalEvent.NEW_YEAR, SeasonalCalendar.seasonFor(1, 6))
        assertEquals(SeasonalEvent.NONE, SeasonalCalendar.seasonFor(1, 7))

        // Chinese New Year (19 Jan – 5 Feb)
        assertEquals(SeasonalEvent.NONE, SeasonalCalendar.seasonFor(1, 18))
        assertEquals(SeasonalEvent.CHINESE_NEW_YEAR, SeasonalCalendar.seasonFor(1, 19))
        assertEquals(SeasonalEvent.CHINESE_NEW_YEAR, SeasonalCalendar.seasonFor(2, 1))
        assertEquals(SeasonalEvent.CHINESE_NEW_YEAR, SeasonalCalendar.seasonFor(2, 5))

        // Valentine's Day (6–18 Feb)
        assertEquals(SeasonalEvent.VALENTINES, SeasonalCalendar.seasonFor(2, 6))
        assertEquals(SeasonalEvent.VALENTINES, SeasonalCalendar.seasonFor(2, 14))
        assertEquals(SeasonalEvent.VALENTINES, SeasonalCalendar.seasonFor(2, 18))

        // Ramadan (19 Feb – 10 Mar)
        assertEquals(SeasonalEvent.RAMADAN, SeasonalCalendar.seasonFor(2, 19))
        assertEquals(SeasonalEvent.RAMADAN, SeasonalCalendar.seasonFor(3, 1))
        assertEquals(SeasonalEvent.RAMADAN, SeasonalCalendar.seasonFor(3, 10))

        // St. Patrick's Day (11–19 Mar)
        assertEquals(SeasonalEvent.ST_PATRICKS, SeasonalCalendar.seasonFor(3, 11))
        assertEquals(SeasonalEvent.ST_PATRICKS, SeasonalCalendar.seasonFor(3, 17))
        assertEquals(SeasonalEvent.ST_PATRICKS, SeasonalCalendar.seasonFor(3, 19))

        // Holi & Spring Equinox (20–26 Mar)
        assertEquals(SeasonalEvent.HOLI, SeasonalCalendar.seasonFor(3, 20))
        assertEquals(SeasonalEvent.HOLI, SeasonalCalendar.seasonFor(3, 26))

        // UK Easter Spring (27 Mar – 25 Apr)
        assertEquals(SeasonalEvent.EASTER, SeasonalCalendar.seasonFor(3, 27))
        assertEquals(SeasonalEvent.EASTER, SeasonalCalendar.seasonFor(4, 10))
        assertEquals(SeasonalEvent.EASTER, SeasonalCalendar.seasonFor(4, 25))
        assertEquals(SeasonalEvent.NONE, SeasonalCalendar.seasonFor(4, 26))

        // Summer Solstice (10–19 Jun)
        assertEquals(SeasonalEvent.NONE, SeasonalCalendar.seasonFor(6, 9))
        assertEquals(SeasonalEvent.SUMMER_SOLSTICE, SeasonalCalendar.seasonFor(6, 10))
        assertEquals(SeasonalEvent.SUMMER_SOLSTICE, SeasonalCalendar.seasonFor(6, 19))

        // Heart-aversary (End of June: 20–30 June)
        assertEquals(SeasonalEvent.HEART_AVERSARY, SeasonalCalendar.seasonFor(6, 20))
        assertEquals(SeasonalEvent.HEART_AVERSARY, SeasonalCalendar.seasonFor(6, 27))
        assertEquals(SeasonalEvent.HEART_AVERSARY, SeasonalCalendar.seasonFor(6, 30))
        assertEquals(SeasonalEvent.NONE, SeasonalCalendar.seasonFor(7, 1))

        // Summer Carnival (20 Jul – 10 Aug)
        assertEquals(SeasonalEvent.SUMMER_CARNIVAL, SeasonalCalendar.seasonFor(7, 20))
        assertEquals(SeasonalEvent.SUMMER_CARNIVAL, SeasonalCalendar.seasonFor(8, 10))
        assertEquals(SeasonalEvent.NONE, SeasonalCalendar.seasonFor(8, 11))

        // Mid-Autumn Moon Festival (18–30 Sep)
        assertEquals(SeasonalEvent.MID_AUTUMN, SeasonalCalendar.seasonFor(9, 18))
        assertEquals(SeasonalEvent.MID_AUTUMN, SeasonalCalendar.seasonFor(9, 25))
        assertEquals(SeasonalEvent.MID_AUTUMN, SeasonalCalendar.seasonFor(9, 30))
        assertEquals(SeasonalEvent.NONE, SeasonalCalendar.seasonFor(10, 1))

        // Halloween (15 Oct – 2 Nov)
        assertEquals(SeasonalEvent.NONE, SeasonalCalendar.seasonFor(10, 14))
        assertEquals(SeasonalEvent.HALLOWEEN, SeasonalCalendar.seasonFor(10, 15))
        assertEquals(SeasonalEvent.HALLOWEEN, SeasonalCalendar.seasonFor(10, 31))
        assertEquals(SeasonalEvent.HALLOWEEN, SeasonalCalendar.seasonFor(11, 2))

        // Bonfire Night (3–6 Nov)
        assertEquals(SeasonalEvent.BONFIRE_NIGHT, SeasonalCalendar.seasonFor(11, 3))
        assertEquals(SeasonalEvent.BONFIRE_NIGHT, SeasonalCalendar.seasonFor(11, 5))
        assertEquals(SeasonalEvent.BONFIRE_NIGHT, SeasonalCalendar.seasonFor(11, 6))

        // Diwali (7–16 Nov)
        assertEquals(SeasonalEvent.DIWALI, SeasonalCalendar.seasonFor(11, 7))
        assertEquals(SeasonalEvent.DIWALI, SeasonalCalendar.seasonFor(11, 12))
        assertEquals(SeasonalEvent.DIWALI, SeasonalCalendar.seasonFor(11, 16))

        // Thanksgiving (17–30 Nov)
        assertEquals(SeasonalEvent.THANKSGIVING, SeasonalCalendar.seasonFor(11, 17))
        assertEquals(SeasonalEvent.THANKSGIVING, SeasonalCalendar.seasonFor(11, 26))
        assertEquals(SeasonalEvent.THANKSGIVING, SeasonalCalendar.seasonFor(11, 30))

        // Christmas (1–19 Dec & 23–26 Dec) & Winter Solstice (20–22 Dec)
        assertEquals(SeasonalEvent.CHRISTMAS, SeasonalCalendar.seasonFor(12, 1))
        assertEquals(SeasonalEvent.CHRISTMAS, SeasonalCalendar.seasonFor(12, 19))
        assertEquals(SeasonalEvent.WINTER_SOLSTICE, SeasonalCalendar.seasonFor(12, 20))
        assertEquals(SeasonalEvent.WINTER_SOLSTICE, SeasonalCalendar.seasonFor(12, 21))
        assertEquals(SeasonalEvent.WINTER_SOLSTICE, SeasonalCalendar.seasonFor(12, 22))
        assertEquals(SeasonalEvent.CHRISTMAS, SeasonalCalendar.seasonFor(12, 23))
        assertEquals(SeasonalEvent.CHRISTMAS, SeasonalCalendar.seasonFor(12, 25))
        assertEquals(SeasonalEvent.CHRISTMAS, SeasonalCalendar.seasonFor(12, 26))
    }

    @Test
    fun everyUkHolidayHasSeasonalBiomeAndThreeAccessoriesAndAutoUnlocksInSeason() {
        assertEquals(17, SeasonalCalendar.holidaySeasons.size)
        assertTrue(SeasonalEvent.HEART_AVERSARY in SeasonalCalendar.holidaySeasons)
        assertTrue(SeasonalEvent.ST_PATRICKS in SeasonalCalendar.holidaySeasons)
        assertTrue(SeasonalEvent.CHINESE_NEW_YEAR in SeasonalCalendar.holidaySeasons)
        assertTrue(SeasonalEvent.NEW_YEAR in SeasonalCalendar.holidaySeasons)
        assertTrue(SeasonalEvent.WINTER_SOLSTICE in SeasonalCalendar.holidaySeasons)
        assertTrue(SeasonalEvent.SUMMER_SOLSTICE in SeasonalCalendar.holidaySeasons)
        assertTrue(SeasonalEvent.THANKSGIVING in SeasonalCalendar.holidaySeasons)
        assertTrue(SeasonalEvent.DIWALI in SeasonalCalendar.holidaySeasons)
        assertTrue(SeasonalEvent.RAMADAN in SeasonalCalendar.holidaySeasons)

        for (season in SeasonalCalendar.holidaySeasons) {
            val biome = PondCollectibleCatalog.seasonalBiomeFor(season)
            assertNotNull("Expected seasonal biome for $season", biome)
            assertEquals(season.biomeId, biome!!.id)

            // Active seasonal biome is automatically available even when unlockedIds is empty
            assertTrue(
                PondCollectibleCatalog.isBiomeAvailable(
                    biome = biome,
                    unlockedIds = emptySet(),
                    activeSeason = season
                )
            )
            // Out of season it requires permanent unlock
            assertFalse(
                PondCollectibleCatalog.isBiomeAvailable(
                    biome = biome,
                    unlockedIds = emptySet(),
                    activeSeason = SeasonalEvent.NONE
                )
            )
            // Default sunny pond automatically showcases active seasonal pond
            assertEquals(
                biome.id,
                PondCollectibleCatalog.effectiveBiome(
                    equippedBiomeId = PondCollectibleCatalog.DEFAULT_BIOME_ID,
                    activeSeason = season
                ).id
            )
            // Explicitly choosing Sunny Lily Pond during a holiday season switches back to Sunny Lily Pond
            assertEquals(
                PondCollectibleCatalog.DEFAULT_BIOME_ID,
                PondCollectibleCatalog.effectiveBiome(
                    equippedBiomeId = PondCollectibleCatalog.EXPLICIT_DEFAULT_BIOME_ID,
                    activeSeason = season
                ).id
            )
            assertEquals(
                PondCollectibleCatalog.DEFAULT_BIOME_ID,
                PondCollectibleCatalog.biomeById(PondCollectibleCatalog.EXPLICIT_DEFAULT_BIOME_ID).id
            )

            // Every season has 3 festive accessories across 3 distinct slots so a frog can wear all 3 at once
            val seasonalGear = AccessoryCatalog.seasonalAccessoriesFor(season)
            assertEquals("Expected 3 seasonal accessories for $season", 3, seasonalGear.size)
            assertEquals(
                "Expected 3 distinct slots for $season seasonal accessories",
                3,
                seasonalGear.map { it.category }.toSet().size
            )

            // Shop rolls during an active season guarantee at least 1 in-season item and never include other seasons
            val shopRoll = AccessoryCatalog.rollShopItems(
                ownedIds = emptySet(),
                count = 4,
                levelsCompleted = 10,
                rng = Random(42),
                activeSeason = season
            )
            assertEquals(4, shopRoll.size)
            assertTrue(
                "Expected at least 1 $season accessory in shop roll",
                shopRoll.any { it.seasonalEvent == season }
            )
            assertTrue(
                "Shop roll should not contain off-season accessories",
                shopRoll.none { it.seasonalEvent != null && it.seasonalEvent != season }
            )
        }
    }

    @Test
    fun dailyBonusEngineTracksConsecutiveStreaksIdempotencyWraparoundAndReset() {
        // 1. Brand new player -> Day 1 claimable
        val firstDay = DailyBonusEngine.evaluateStatus(
            dailyBonusStreak = 0,
            lastDailyBonusDate = "",
            totalDailyBonusesClaimed = 0,
            todayKey = "2026-06-25",
            yesterdayKey = "2026-06-24"
        )
        assertTrue(firstDay.canClaimToday)
        assertEquals(0, firstDay.currentStreak)
        assertEquals(1, firstDay.nextStreakOnClaim)
        assertEquals(1, firstDay.todayCycleDay)
        assertFalse(firstDay.streakWasReset)
        assertEquals(DailyBonusSlotState.CLAIMABLE_TODAY, firstDay.slots[0].state)
        assertEquals(DailyBonusSlotState.UPCOMING, firstDay.slots[1].state)

        // 2. Same day after claiming -> cannot claim again, Day 1 marked CLAIMED
        val sameDay = DailyBonusEngine.evaluateStatus(
            dailyBonusStreak = 1,
            lastDailyBonusDate = "2026-06-25",
            totalDailyBonusesClaimed = 1,
            todayKey = "2026-06-25",
            yesterdayKey = "2026-06-24"
        )
        assertFalse(sameDay.canClaimToday)
        assertEquals(1, sameDay.currentStreak)
        assertEquals(DailyBonusSlotState.CLAIMED, sameDay.slots[0].state)
        assertEquals(DailyBonusSlotState.UPCOMING, sameDay.slots[1].state)

        // 3. Consecutive day (claimed yesterday -> streak increments to 4)
        val dayFour = DailyBonusEngine.evaluateStatus(
            dailyBonusStreak = 3,
            lastDailyBonusDate = "2026-06-24",
            totalDailyBonusesClaimed = 3,
            todayKey = "2026-06-25",
            yesterdayKey = "2026-06-24"
        )
        assertTrue(dayFour.canClaimToday)
        assertEquals(3, dayFour.currentStreak)
        assertEquals(4, dayFour.nextStreakOnClaim)
        assertEquals(4, dayFour.todayCycleDay)
        assertFalse(dayFour.streakWasReset)
        assertEquals(DailyBonusSlotState.CLAIMED, dayFour.slots[2].state)
        assertEquals(DailyBonusSlotState.CLAIMABLE_TODAY, dayFour.slots[3].state)
        assertEquals(DailyBonusSlotState.UPCOMING, dayFour.slots[4].state)

        // 4. Day 7 -> Day 8 cycle wraparound keeps streak climbing to 8 while resetting board to Day 1
        val dayEight = DailyBonusEngine.evaluateStatus(
            dailyBonusStreak = 7,
            lastDailyBonusDate = "2026-06-24",
            totalDailyBonusesClaimed = 7,
            todayKey = "2026-06-25",
            yesterdayKey = "2026-06-24"
        )
        assertTrue(dayEight.canClaimToday)
        assertEquals(7, dayEight.currentStreak)
        assertEquals(8, dayEight.nextStreakOnClaim)
        assertEquals(1, dayEight.todayCycleDay)
        assertFalse(dayEight.streakWasReset)
        assertEquals(DailyBonusSlotState.CLAIMABLE_TODAY, dayEight.slots[0].state)

        // 5. Missed a day -> streak resets cleanly to Day 1 with streakWasReset = true
        val missed = DailyBonusEngine.evaluateStatus(
            dailyBonusStreak = 5,
            lastDailyBonusDate = "2026-06-20",
            totalDailyBonusesClaimed = 5,
            todayKey = "2026-06-25",
            yesterdayKey = "2026-06-24"
        )
        assertTrue(missed.canClaimToday)
        assertEquals(0, missed.currentStreak)
        assertEquals(1, missed.nextStreakOnClaim)
        assertEquals(1, missed.todayCycleDay)
        assertTrue(missed.streakWasReset)
    }

    @Test
    fun startupRouteGoesStraightToDailyRewardForSingleProfileAndProfilesOtherwise() {
        assertEquals(
            StartupRouteDecision.OpenProfiles,
            DailyBonusEngine.resolveStartupRoute(emptyList())
        )
        assertEquals(
            StartupRouteDecision.OpenDailyReward(42L),
            DailyBonusEngine.resolveStartupRoute(listOf(42L))
        )
        assertEquals(
            StartupRouteDecision.OpenProfiles,
            DailyBonusEngine.resolveStartupRoute(listOf(1L, 2L))
        )
    }

    @Test
    fun migration8To9AddsDailyBonusColumnsToChildProfiles() {
        assertEquals(8, AppDatabase.MIGRATION_8_9.startVersion)
        assertEquals(9, AppDatabase.MIGRATION_8_9.endVersion)

        val executedSql = mutableListOf<String>()
        val db = RecordingSqliteDb(executedSql)
        AppDatabase.MIGRATION_8_9.migrate(db)

        assertEquals(3, executedSql.size)
        assertTrue(executedSql.any { it.contains("ADD COLUMN dailyBonusStreak INTEGER NOT NULL DEFAULT 0") })
        assertTrue(executedSql.any { it.contains("ADD COLUMN lastDailyBonusDate TEXT NOT NULL DEFAULT ''") })
        assertTrue(executedSql.any { it.contains("ADD COLUMN totalDailyBonusesClaimed INTEGER NOT NULL DEFAULT 0") })
    }

    @Test
    fun seasonalEncountersSpawnOnlyInActiveHolidayAndNeverExceedRegularEncounterFrequency() {
        val trials = 25_000
        val distinctTitles = mutableSetOf<String>()

        for (season in SeasonalCalendar.holidaySeasons) {
            val spec = SeasonalEncounterEngine.specFor(season)
            assertEquals(season, spec.season)
            assertTrue("Blank title for $season", spec.gameTitle.isNotBlank())
            assertTrue("Expected festive notes for $season", spec.festiveNotes.isNotEmpty())
            distinctTitles.add(spec.gameTitle)

            val rng = Random(7000 + season.ordinal)
            var seasonalCount = 0
            val regularCounts = mutableMapOf<String, Int>()

            repeat(trials) {
                val enc = WorldEncounterEngine.rollWorldEncounter(
                    currentKeys = 1,
                    ownedStampIds = emptySet(),
                    activeSeason = season,
                    rng = rng
                )
                when (enc) {
                    is WorldEncounter.SeasonalSurprise -> {
                        assertEquals(season, enc.season)
                        assertFalse(enc.isOpened)
                        seasonalCount++
                    }
                    is WorldEncounter.TadpoleWheel ->
                        throw AssertionError("TadpoleWheel must not roll from random encounter pool")
                    else -> {
                        val key = enc::class.simpleName ?: "Unknown"
                        regularCounts[key] = (regularCounts[key] ?: 0) + 1
                    }
                }
            }

            val seasonalRate = seasonalCount.toDouble() / trials
            assertTrue(
                "Expected ~7% seasonal encounter rate for $season, got $seasonalRate",
                seasonalRate in 0.055..0.085
            )
            assertEquals("Expected all 12 regular encounters alongside $season", 12, regularCounts.size)
            val pondShopCount = regularCounts["PondShop"] ?: 0
            assertTrue("PondShop must appear alongside $season", pondShopCount > 0)
            val samplingMargin = (trials * 0.015).toInt()
            for ((regularName, count) in regularCounts) {
                assertTrue(
                    "$season encounter ($seasonalCount) must not meaningfully exceed $regularName ($count)",
                    seasonalCount <= count + samplingMargin
                )
                if (regularName != "PondShop") {
                    assertTrue(
                        "PondShop ($pondShopCount) should be the commonest encounter vs $regularName ($count) during $season",
                        pondShopCount > count
                    )
                }
            }
        }
        assertEquals("Every holiday season should have a unique encounter game title", 17, distinctTitles.size)
    }

    @Test
    fun seasonalEncounterPrizePoolAwardsInSeasonAccessoriesAndAllPrizeTypes() {
        for (season in SeasonalCalendar.holidaySeasons) {
            val rng = Random(9100 + season.ordinal)
            var sawStars = false
            var sawKey = false
            var sawAccessory = false
            var sawFood = false
            var sawStamp = false

            repeat(400) {
                when (val prize = SeasonalEncounterEngine.rollSeasonalPrize(season = season, rng = rng)) {
                    is SeasonalEncounterPrize.GoldStars -> {
                        assertTrue(prize.amount >= 16)
                        sawStars = true
                    }
                    is SeasonalEncounterPrize.Key -> {
                        assertTrue(prize.count in 1..2)
                        sawKey = true
                    }
                    is SeasonalEncounterPrize.Accessory -> {
                        assertEquals(
                            "Seasonal encounter should only award $season accessories",
                            season,
                            prize.accessory.seasonalEvent
                        )
                        sawAccessory = true
                    }
                    is SeasonalEncounterPrize.PetFood -> sawFood = true
                    is SeasonalEncounterPrize.Stamp -> sawStamp = true
                }
            }
            assertTrue("$season should roll GoldStars", sawStars)
            assertTrue("$season should roll Key", sawKey)
            assertTrue("$season should roll in-season Accessory", sawAccessory)
            assertTrue("$season should roll PetFood", sawFood)
            assertTrue("$season should roll Stamp", sawStamp)

            // When all 3 seasonal accessories are already owned, roll never returns a duplicate accessory
            val allSeasonGearIds = AccessoryCatalog.seasonalAccessoriesFor(season).map { it.id }.toSet()
            repeat(100) {
                val prize = SeasonalEncounterEngine.rollSeasonalPrize(
                    season = season,
                    ownedAccessoryIds = allSeasonGearIds,
                    rng = rng
                )
                assertFalse(
                    "Should not roll duplicate seasonal accessory once all are owned",
                    prize is SeasonalEncounterPrize.Accessory
                )
            }
        }
    }

    @Test
    fun soundEffectsPlayerNewMethodsAreSafeWhenMuted() {
        val player = SoundEffectsPlayer()
        player.isEnabled = false
        player.playPondSplash()
        player.playFrogHop()
        player.playTabSwitch()
        player.playBackNav()
        player.playLockedBump()
        player.playDailyBonusClaim(1)
        player.playDailyBonusClaim(7)
        player.playSeasonalSurpriseOpen()
    }

    private class RecordingSqliteDb(
        private val executedSql: MutableList<String>
    ) : SupportSQLiteDatabase {
        override fun execSQL(sql: String) {
            executedSql.add(sql)
        }

        override fun execSQL(sql: String, bindArgs: Array<out Any?>) {
            executedSql.add(sql)
        }

        override fun compileStatement(sql: String): SupportSQLiteStatement = throw UnsupportedOperationException()
        override fun beginTransaction() = Unit
        override fun beginTransactionNonExclusive() = Unit
        override fun beginTransactionWithListener(transactionListener: SQLiteTransactionListener) = Unit
        override fun beginTransactionWithListenerNonExclusive(transactionListener: SQLiteTransactionListener) = Unit
        override fun endTransaction() = Unit
        override fun setTransactionSuccessful() = Unit
        override fun inTransaction(): Boolean = false
        override val isDbLockedByCurrentThread: Boolean = false
        override fun yieldIfContendedSafely(): Boolean = false
        override fun yieldIfContendedSafely(sleepAfterYieldDelayMillis: Long): Boolean = false
        override var version: Int = 8
        override val maximumSize: Long = 0L
        override fun setMaximumSize(numBytes: Long): Long = numBytes
        override var pageSize: Long = 4096L
        override fun query(query: String): Cursor = throw UnsupportedOperationException()
        override fun query(query: String, bindArgs: Array<out Any?>): Cursor = throw UnsupportedOperationException()
        override fun query(query: SupportSQLiteQuery): Cursor = throw UnsupportedOperationException()
        override fun query(query: SupportSQLiteQuery, cancellationSignal: CancellationSignal?): Cursor = throw UnsupportedOperationException()
        override fun insert(table: String, conflictAlgorithm: Int, values: ContentValues): Long = 0L
        override fun delete(table: String, whereClause: String?, whereArgs: Array<out Any?>?): Int = 0
        override fun update(table: String, conflictAlgorithm: Int, values: ContentValues, whereClause: String?, whereArgs: Array<out Any?>?): Int = 0
        override val isReadOnly: Boolean = false
        override val isOpen: Boolean = true
        override fun needUpgrade(newVersion: Int): Boolean = false
        override val path: String? = null
        override fun setLocale(locale: Locale) = Unit
        override fun setMaxSqlCacheSize(cacheSize: Int) = Unit
        override fun setForeignKeyConstraintsEnabled(enabled: Boolean) = Unit
        override fun enableWriteAheadLogging(): Boolean = false
        override fun disableWriteAheadLogging() = Unit
        override val isWriteAheadLoggingEnabled: Boolean = false
        override val attachedDbs: List<Pair<String, String>>? = null
        override val isDatabaseIntegrityOk: Boolean = true
        override fun close() = Unit
    }
}
