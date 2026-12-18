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
import com.example.domain.gamification.ChestLootItem
import com.example.domain.gamification.ChestTier
import com.example.domain.gamification.CollectibleRarity
import com.example.domain.gamification.LilyPadPrize
import com.example.domain.gamification.PetCareAction
import com.example.domain.gamification.PetCareEngine
import com.example.domain.gamification.PetCareSnapshot
import com.example.domain.gamification.PetFoodCatalog
import com.example.domain.gamification.PondCollectibleCatalog
import com.example.domain.gamification.WorldEncounterEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale
import kotlin.random.Random

class PetFoodUnlockTest {

    @Test
    fun migration7To8AddsSelectedFoodColumnAndUnlockedFoodsTable() {
        assertEquals(7, AppDatabase.MIGRATION_7_8.startVersion)
        assertEquals(8, AppDatabase.MIGRATION_7_8.endVersion)

        val executedSql = mutableListOf<String>()
        val db = RecordingSqliteDb(executedSql)
        AppDatabase.MIGRATION_7_8.migrate(db)

        assertEquals(3, executedSql.size)
        assertTrue(
            executedSql.any {
                it.contains("ALTER TABLE pet_care_states ADD COLUMN selectedFoodId")
            }
        )
        assertTrue(
            executedSql.any {
                it.contains("CREATE TABLE IF NOT EXISTS `unlocked_pet_foods`") &&
                    it.contains("PRIMARY KEY(`profileId`, `foodId`)") &&
                    it.contains("REFERENCES `child_profiles`(`id`)")
            }
        )
        assertTrue(
            executedSql.any {
                it.contains("CREATE INDEX IF NOT EXISTS `index_unlocked_pet_foods_profileId`")
            }
        )
    }

    @Test
    fun everyCritterHasDistinctMenuAndSpeciesHaveDifferentFoods() {
        val critters = PondCollectibleCatalog.critters
        assertEquals(16, critters.size)

        critters.forEach { critter ->
            val menu = PetFoodCatalog.menuForCritter(critter.id)
            assertEquals("Expected 6 foods for ${critter.id}", 6, menu.size)
            assertTrue("First food must be starter for ${critter.id}", menu.first().isStarter)
            assertEquals(5, menu.count { !it.isStarter })
            assertEquals("Unique food IDs for ${critter.id}", 6, menu.map { it.id }.toSet().size)
        }

        // Different diet groups have genuinely different unlockable foods
        val flyerMenu = PetFoodCatalog.menuForCritter("critter_glowing_firefly").filter { !it.isStarter }.map { it.id }.toSet()
        val muncherMenu = PetFoodCatalog.menuForCritter("critter_pond_snail").filter { !it.isStarter }.map { it.id }.toSet()
        val swimmerMenu = PetFoodCatalog.menuForCritter("critter_koi_minnow").filter { !it.isStarter }.map { it.id }.toSet()
        val starlightMenu = PetFoodCatalog.menuForCritter("critter_axolotl").filter { !it.isStarter }.map { it.id }.toSet()

        assertNotEquals(flyerMenu, muncherMenu)
        assertNotEquals(flyerMenu, swimmerMenu)
        assertNotEquals(muncherMenu, swimmerMenu)
        assertTrue((flyerMenu intersect swimmerMenu).isEmpty())
        assertTrue(starlightMenu.isNotEmpty())
    }

    @Test
    fun selectingAndFeedingSpecialtyFoodAppliesHigherGainsAndPersistsSelection() {
        val critterId = "critter_glowing_firefly"
        val starter = PetFoodCatalog.starterFoodFor(critterId)
        val epicFood = PetFoodCatalog.byId("food_sunburst_tart")
        assertNotNull(epicFood)

        // Unowned specialty food resolves safely back to starter
        val lockedResolved = PetFoodCatalog.resolveSelectedFood(
            critterId = critterId,
            selectedFoodId = epicFood!!.id,
            unlockedFoodIds = emptySet()
        )
        assertEquals(starter.id, lockedResolved.id)

        // Once unlocked, resolving returns the selected specialty food
        val unlockedResolved = PetFoodCatalog.resolveSelectedFood(
            critterId = critterId,
            selectedFoodId = epicFood.id,
            unlockedFoodIds = setOf(epicFood.id)
        )
        assertEquals(epicFood.id, unlockedResolved.id)

        // Feeding specialty food gives larger stat and bond XP gains than starter food
        val base = PetCareSnapshot(
            critterId = critterId,
            customName = "Spark",
            fullness = 30,
            happiness = 40,
            cleanliness = 80,
            bondXp = 0,
            timesFed = 0,
            timesPetted = 0,
            timesCleaned = 0,
            lastUpdatedAt = 10_000L,
            selectedFoodId = epicFood.id
        )
        val afterStarter = PetCareEngine.applyAction(base, PetCareAction.FEED, nowMs = 15_000L, food = starter)
        val afterEpic = PetCareEngine.applyAction(base, PetCareAction.FEED, nowMs = 15_000L, food = epicFood)

        assertTrue(afterEpic.fullness > afterStarter.fullness)
        assertTrue(afterEpic.happiness > afterStarter.happiness)
        assertTrue(afterEpic.bondXp > afterStarter.bondXp)
        assertEquals(epicFood.id, afterEpic.toEntity(profileId = 3L).toSnapshot().selectedFoodId)
    }

    @Test
    fun rollUnownedFoodRespectsOwnershipAndRarityAndReturnsNullWhenAllOwned() {
        val rng = Random(42)
        val allIds = PetFoodCatalog.unlockableFoods.map { it.id }.toSet()
        assertNull(PetFoodCatalog.rollUnownedFood(ownedFoodIds = allIds, rng = rng))

        val owned = setOf("food_pollen_puffs", "food_mint_rolls")
        repeat(60) {
            val rolled = PetFoodCatalog.rollUnownedFood(
                ownedFoodIds = owned,
                ownedCritterIds = setOf("critter_glowing_firefly"),
                maxRarity = CollectibleRarity.RARE,
                rng = rng
            )
            assertNotNull(rolled)
            assertFalse(rolled!!.id in owned)
            assertTrue(rolled.rarity.ordinal <= CollectibleRarity.RARE.ordinal)
        }
    }

    @Test
    fun treasureChestsAndLuckyLilyPadsCanDropUnlockablePetFoods() {
        val rng = Random(12345)
        var chestFoodDrops = 0
        repeat(200) {
            val loot = WorldEncounterEngine.rollChestLoot(
                tier = ChestTier.EMERALD,
                ownedAccessoryIds = emptySet(),
                ownedStampIds = emptySet(),
                ownedCollectibleIds = emptySet(),
                levelsCompleted = 20,
                ownedFoodIds = emptySet(),
                ownedCritterIds = setOf("critter_pond_snail"),
                rng = rng
            )
            val foodDrops = loot.filterIsInstance<ChestLootItem.PetFood>()
            assertEquals("No duplicate foods in one chest", foodDrops.size, foodDrops.map { it.food.id }.toSet().size)
            chestFoodDrops += foodDrops.size
        }
        assertTrue("Expected treasure chests to drop pet foods", chestFoodDrops > 0)

        var padFoodDrops = 0
        repeat(200) {
            val pads = WorldEncounterEngine.generateLuckyLilyPads(
                ownedStampIds = emptySet(),
                ownedFoodIds = emptySet(),
                ownedCritterIds = setOf("critter_koi_minnow"),
                rng = rng
            )
            assertEquals(3, pads.size)
            padFoodDrops += pads.count { it is LilyPadPrize.PetFood }
        }
        assertTrue("Expected lucky lily pads to occasionally hold pet foods", padFoodDrops > 0)
    }

    private class RecordingSqliteDb(
        private val executedSql: MutableList<String>
    ) : SupportSQLiteDatabase {
        override fun execSQL(sql: String) { executedSql.add(sql) }
        override fun execSQL(sql: String, bindArgs: Array<out Any?>) { executedSql.add(sql) }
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
        override var version: Int = 7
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
