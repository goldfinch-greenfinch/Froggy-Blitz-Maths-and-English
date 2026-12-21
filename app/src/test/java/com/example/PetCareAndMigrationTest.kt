package com.example

import android.content.ContentValues
import android.database.Cursor
import android.database.sqlite.SQLiteTransactionListener
import android.os.CancellationSignal
import android.util.Pair
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteQuery
import androidx.sqlite.db.SupportSQLiteStatement
import com.example.data.local.AppDatabase
import com.example.data.local.toEntity
import com.example.data.local.toSnapshot
import com.example.domain.gamification.PetCareAction
import com.example.domain.gamification.PetCareEngine
import com.example.domain.gamification.PetCareInteraction
import com.example.domain.gamification.PetCareSnapshot
import com.example.domain.gamification.PetMood
import com.example.domain.gamification.PetWashProgress
import com.example.domain.gamification.PondCollectibleCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class PetCareAndMigrationTest {

    @Test
    fun migration6To7CreatesPetCareTableAndIndex() {
        assertEquals(6, AppDatabase.MIGRATION_6_7.startVersion)
        assertEquals(7, AppDatabase.MIGRATION_6_7.endVersion)

        val executedSql = mutableListOf<String>()
        val db = RecordingSqliteDb(executedSql)
        AppDatabase.MIGRATION_6_7.migrate(db)

        assertEquals(2, executedSql.size)
        assertTrue(
            executedSql.any {
                it.contains("CREATE TABLE IF NOT EXISTS `pet_care_states`") &&
                    it.contains("PRIMARY KEY(`profileId`, `critterId`)") &&
                    it.contains("REFERENCES `child_profiles`(`id`)")
            }
        )
        assertTrue(
            executedSql.any {
                it.contains("CREATE INDEX IF NOT EXISTS `index_pet_care_states_profileId`")
            }
        )
    }

    @Test
    fun migration10To11CreatesMiniGameStatsTableAndIndex() {
        assertEquals(10, AppDatabase.MIGRATION_10_11.startVersion)
        assertEquals(11, AppDatabase.MIGRATION_10_11.endVersion)

        val executedSql = mutableListOf<String>()
        val db = RecordingSqliteDb(executedSql)
        AppDatabase.MIGRATION_10_11.migrate(db)

        assertEquals(2, executedSql.size)
        assertTrue(
            executedSql.any {
                it.contains("CREATE TABLE IF NOT EXISTS `mini_game_stats`") &&
                    it.contains("PRIMARY KEY(`profileId`, `gameId`)") &&
                    it.contains("`highScore` INTEGER NOT NULL") &&
                    it.contains("REFERENCES `child_profiles`(`id`)")
            }
        )
        assertTrue(
            executedSql.any {
                it.contains("CREATE INDEX IF NOT EXISTS `index_mini_game_stats_profileId`")
            }
        )
    }

    @Test
    fun migration11To12AddsTtsAndDailyMiniGoalColumns() {
        assertEquals(11, AppDatabase.MIGRATION_11_12.startVersion)
        assertEquals(12, AppDatabase.MIGRATION_11_12.endVersion)

        val executedSql = mutableListOf<String>()
        val db = RecordingSqliteDb(executedSql)
        AppDatabase.MIGRATION_11_12.migrate(db)

        assertTrue(executedSql.any { it.contains("ADD COLUMN ttsEnabled") })
        assertTrue(executedSql.any { it.contains("ADD COLUMN dailyGoalDate") })
        assertTrue(executedSql.any { it.contains("ADD COLUMN dailyGoalCount") })
        assertTrue(executedSql.any { it.contains("ADD COLUMN dailyGoalClaimedDate") })
    }

    @Test
    fun petBondLevelUpAwardsBonusStarsOnlyWhenCrossingThreshold() {
        val before = PetCareEngine.defaultSnapshot("critter_pond_snail").copy(bondXp = 35)
        val sameLevel = before.copy(bondXp = 39)
        assertEquals(null, PetCareEngine.detectBondLevelUp(before, sameLevel))

        val crossed = before.copy(bondXp = 45)
        val event = PetCareEngine.detectBondLevelUp(before, crossed)
        assertEquals(1, event?.previousLevel)
        assertEquals(2, event?.newLevel)
        assertEquals(PetCareEngine.BOND_LEVEL_UP_BONUS_STARS, event?.bonusStars)
    }

    @Test
    fun dailyMiniGoalCompletesAtTenQuestionsOncePerDay() {
        val today = "2026-12-21"
        val step9 = com.example.domain.gamification.DailyMiniGoalEngine.recordAnsweredQuestion(
            dailyGoalDate = today,
            dailyGoalCount = 8,
            dailyGoalClaimedDate = "",
            todayKey = today
        )
        assertFalse(step9.justCompleted)
        assertEquals(9, step9.newCount)

        val step10 = com.example.domain.gamification.DailyMiniGoalEngine.recordAnsweredQuestion(
            dailyGoalDate = step9.newDateKey,
            dailyGoalCount = step9.newCount,
            dailyGoalClaimedDate = step9.newClaimedDate,
            todayKey = today
        )
        assertTrue(step10.justCompleted)
        assertEquals(10, step10.starsAwarded)
        assertEquals(1, step10.keysAwarded)

        val step11 = com.example.domain.gamification.DailyMiniGoalEngine.recordAnsweredQuestion(
            dailyGoalDate = step10.newDateKey,
            dailyGoalCount = step10.newCount,
            dailyGoalClaimedDate = step10.newClaimedDate,
            todayKey = today
        )
        assertFalse(step11.justCompleted)
        assertEquals(0, step11.starsAwarded)
    }

    @Test
    fun petCareActionsRaiseStatsAndBondAndClampSafely() {
        val baseTime = 1_000_000L
        val start = PetCareSnapshot(
            critterId = "critter_dragonfly",
            customName = "",
            fullness = 60,
            happiness = 55,
            cleanliness = 50,
            bondXp = 0,
            timesFed = 0,
            timesPetted = 0,
            timesCleaned = 0,
            lastUpdatedAt = baseTime
        )

        val fed = PetCareEngine.applyAction(start, PetCareAction.FEED, nowMs = baseTime + 5_000L)
        assertTrue(fed.fullness > start.fullness)
        assertTrue(fed.happiness > start.happiness)
        assertEquals(1, fed.timesFed)
        assertTrue(fed.bondXp > start.bondXp)

        val petted = PetCareEngine.applyAction(fed, PetCareAction.PET, nowMs = baseTime + 10_000L)
        assertTrue(petted.happiness > fed.happiness)
        assertEquals(1, petted.timesPetted)

        val cleaned = PetCareEngine.applyAction(petted, PetCareAction.CLEAN, nowMs = baseTime + 15_000L)
        assertTrue(cleaned.cleanliness > petted.cleanliness)
        assertEquals(1, cleaned.timesCleaned)

        // Repeated actions clamp cleanly at 100
        var maxed = cleaned
        repeat(6) {
            maxed = PetCareEngine.applyAction(maxed, PetCareAction.FEED, nowMs = baseTime + 20_000L)
            maxed = PetCareEngine.applyAction(maxed, PetCareAction.PET, nowMs = baseTime + 20_000L)
            maxed = PetCareEngine.applyAction(maxed, PetCareAction.CLEAN, nowMs = baseTime + 20_000L)
        }
        assertEquals(100, maxed.fullness)
        assertEquals(100, maxed.happiness)
        assertEquals(100, maxed.cleanliness)
        assertEquals(PetMood.ECSTATIC, maxed.overallMood)
        assertFalse(maxed.needsCare)
    }

    @Test
    fun gentleTimeDriftNeverDropsBelowFriendlyFloor() {
        val start = PetCareEngine.defaultSnapshot("critter_koi", nowMs = 0L)
        val weekLaterMillis = 7L * 24L * 60L * 60L * 1000L
        val drifted = PetCareEngine.withTimeDrift(start, nowMs = weekLaterMillis)

        assertEquals(PetCareEngine.MIN_DRIFT_STAT, drifted.fullness)
        assertEquals(PetCareEngine.MIN_DRIFT_STAT, drifted.happiness)
        assertEquals(PetCareEngine.MIN_DRIFT_STAT, drifted.cleanliness)
        assertTrue(drifted.needsCare)
    }

    @Test
    fun sanitizePetNameAndBondLevelsAndSpeciesTreatsCoverAllCritters() {
        assertEquals("Bubbles", PetCareEngine.sanitizePetName("  Bubbles  "))
        assertEquals("Ziggy the Great", PetCareEngine.sanitizePetName("Ziggy   the\nGreat"))
        assertTrue(PetCareEngine.sanitizePetName("A".repeat(40)).length <= PetCareEngine.MAX_NAME_LENGTH)

        assertEquals(1, PetCareEngine.bondLevelForXp(0))
        assertTrue(PetCareEngine.bondLevelForXp(500) >= 5)
        assertEquals(PetCareEngine.MAX_BOND_LEVEL, PetCareEngine.bondLevelForXp(100_000))
        assertTrue(PetCareEngine.suggestedNames.size >= 10)

        val treats = PondCollectibleCatalog.critters.map { critter ->
            val treat = PetCareEngine.treatFor(critter.id)
            assertTrue("Missing treat name for ${critter.id}", treat.treatName.isNotBlank())
            assertTrue("Missing short label for ${critter.id}", treat.shortLabel.isNotBlank())
            assertTrue("Missing yum message for ${critter.id}", treat.yumMessage.isNotBlank())
            treat
        }
        assertEquals(PondCollectibleCatalog.critters.size, treats.map { it.visual }.toSet().size)
        assertEquals(PondCollectibleCatalog.critters.size, treats.map { it.treatName }.toSet().size)

        // Entity <-> Snapshot round-trip
        val snap = PetCareSnapshot(
            critterId = "critter_axolotl",
            customName = "Mochi",
            fullness = 88,
            happiness = 94,
            cleanliness = 91,
            bondXp = 145,
            timesFed = 4,
            timesPetted = 7,
            timesCleaned = 3,
            lastUpdatedAt = 123456L
        )
        assertEquals(snap, snap.toEntity(profileId = 9L).toSnapshot())
    }

    @Test
    fun interactivePetRubAccumulatesProgressAndTriggersCuddle() {
        val (midProgress, midTriggered) = PetCareInteraction.advancePetRub(
            currentProgress = 0f,
            deltaDp = PetCareInteraction.PET_RUB_TARGET_DP * 0.5f
        )
        assertFalse(midTriggered)
        assertEquals(0.5f, midProgress, 0.01f)

        val (resetProgress, completed) = PetCareInteraction.advancePetRub(
            currentProgress = midProgress,
            deltaDp = PetCareInteraction.PET_RUB_TARGET_DP * 0.6f
        )
        assertTrue("Expected rubbing past target travel to trigger cuddle reward", completed)
        assertEquals(0f, resetProgress, 0.001f)
    }

    @Test
    fun interactiveFeedEagernessRisesAndTriggersEatNearPet() {
        val farEagerness = PetCareInteraction.foodEagerness(
            foodX = 0f, foodY = 0f,
            petCenterX = 300f, petCenterY = 0f,
            eatRadiusPx = 50f, awarenessRadiusPx = 150f
        )
        assertEquals(0f, farEagerness, 0.001f)
        assertFalse(PetCareInteraction.shouldEatFood(0f, 0f, 300f, 0f, 50f))

        val midEagerness = PetCareInteraction.foodEagerness(
            foodX = 200f, foodY = 0f,
            petCenterX = 300f, petCenterY = 0f,
            eatRadiusPx = 50f, awarenessRadiusPx = 150f
        )
        assertEquals(0.5f, midEagerness, 0.01f)
        assertFalse(PetCareInteraction.shouldEatFood(200f, 0f, 300f, 0f, 50f))

        assertTrue(PetCareInteraction.shouldEatFood(270f, 10f, 300f, 0f, 50f))
    }

    @Test
    fun interactiveWashSpongeScrubsSudsAndShowerHoseRinsesToCompletion() {
        // 1. Scrubbing with sponge builds clinging suds and fades mud
        var wash = PetWashProgress()
        val dirtyMudBefore = PetCareInteraction.effectiveMudAlpha(cleanliness = 35, washProgress = wash)
        assertTrue(dirtyMudBefore > 0.5f)

        repeat(4) {
            wash = PetCareInteraction.applySpongeScrub(wash, deltaDp = 50f)
        }
        assertTrue("Expected sponge scrubbing to fill soap suds", wash.readyToRinse)
        assertTrue("Expected suds to be visible on pet", wash.sudsAmount >= 0.8f)
        assertFalse("Bath should not finish before rinsing soap off", wash.isBathComplete)

        val mudMidBath = PetCareInteraction.effectiveMudAlpha(cleanliness = 35, washProgress = wash)
        assertTrue("Expected mud to fade as pet is scrubbed", mudMidBath < dirtyMudBefore)

        // 2. Shower spray cone hits pet below nozzle and misses pet far away
        assertTrue(
            PetCareInteraction.isShowerSprayHittingPet(
                nozzleX = 200f, nozzleY = 80f,
                sprayDirX = 0f, sprayDirY = 1f,
                sprayLengthPx = 140f,
                petCenterX = 205f, petCenterY = 180f,
                petRadiusPx = 45f
            )
        )
        assertFalse(
            PetCareInteraction.isShowerSprayHittingPet(
                nozzleX = 40f, nozzleY = 80f,
                sprayDirX = 0f, sprayDirY = 1f,
                sprayLengthPx = 140f,
                petCenterX = 320f, petCenterY = 180f,
                petRadiusPx = 45f
            )
        )

        // 3. Rinsing with the shower hose washes away suds and completes the bath
        repeat(20) {
            wash = PetCareInteraction.applyShowerRinse(wash, deltaSec = 0.1f)
        }
        assertTrue("Expected shower rinsing to wash away suds", wash.sudsAmount <= 0.12f)
        assertTrue("Expected bath to complete after rinsing", wash.isBathComplete)
        assertEquals(1f, wash.overallProgress, 0.01f)

        // 4. Shower-only rinse (skipping sponge) also cleanly completes a bath
        var showerOnly = PetWashProgress()
        repeat(22) {
            showerOnly = PetCareInteraction.applyShowerRinse(showerOnly, deltaSec = 0.1f)
        }
        assertTrue("Expected direct shower rinse to also complete bath", showerOnly.isBathComplete)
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
        override var version: Int = 6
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
