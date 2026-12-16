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
import com.example.data.local.ChildProfileEntity
import com.example.data.local.parsedEquippedCritterIds
import com.example.data.local.resolvedEquippedBiome
import com.example.data.local.resolvedFrogAppearance
import com.example.domain.gamification.PondCollectibleCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class DatabaseMigration5To6Test {

    @Test
    fun migration5To6ExecutesAllRequiredSchemaUpdatesCleanly() {
        assertEquals(5, AppDatabase.MIGRATION_5_6.startVersion)
        assertEquals(6, AppDatabase.MIGRATION_5_6.endVersion)

        val executedSql = mutableListOf<String>()
        val recordingDb = RecordingSupportSQLiteDatabase(executedSql)
        AppDatabase.MIGRATION_5_6.migrate(recordingDb)

        assertEquals(7, executedSql.size)
        assertTrue(
            executedSql.any {
                it.contains("ALTER TABLE child_profiles ADD COLUMN equippedCritterIds TEXT NOT NULL DEFAULT ''")
            }
        )
        assertTrue(
            executedSql.any {
                it.contains("ALTER TABLE child_profiles ADD COLUMN equippedBiomeId TEXT NOT NULL DEFAULT 'biome_sunny_pond'")
            }
        )
        assertTrue(
            executedSql.any {
                it.contains("ALTER TABLE child_profiles ADD COLUMN equippedSkinId TEXT NOT NULL DEFAULT ''")
            }
        )
        assertTrue(
            executedSql.any {
                it.contains("CREATE TABLE IF NOT EXISTS `unlocked_pond_collectibles`") &&
                    it.contains("PRIMARY KEY(`profileId`, `collectibleId`)") &&
                    it.contains("REFERENCES `child_profiles`(`id`)")
            }
        )
        assertTrue(
            executedSql.any {
                it.contains("CREATE INDEX IF NOT EXISTS `index_unlocked_pond_collectibles_profileId`")
            }
        )
        assertTrue(
            executedSql.any {
                it.contains("CREATE TABLE IF NOT EXISTS `claimed_stamp_set_bonuses`") &&
                    it.contains("PRIMARY KEY(`profileId`, `rarityId`)") &&
                    it.contains("REFERENCES `child_profiles`(`id`)")
            }
        )
        assertTrue(
            executedSql.any {
                it.contains("CREATE INDEX IF NOT EXISTS `index_claimed_stamp_set_bonuses_profileId`")
            }
        )
    }

    @Test
    fun migratedProfileDefaultsResolveSafelyForExistingUsers() {
        val baseKey = com.example.domain.frog.FrogAppearance.starterPresets.first().second.toKey()
        val migratedProfile = ChildProfileEntity(
            id = 1L,
            name = "Lily",
            avatarKey = baseKey,
            startingYearGroup = 2,
            stars = 100,
            keys = 2
        )

        assertEquals(PondCollectibleCatalog.DEFAULT_BIOME_ID, migratedProfile.equippedBiomeId)
        assertEquals(PondCollectibleCatalog.DEFAULT_BIOME_ID, migratedProfile.resolvedEquippedBiome().id)
        assertTrue(migratedProfile.parsedEquippedCritterIds().isEmpty())
        assertEquals(baseKey, migratedProfile.resolvedFrogAppearance().toKey())
    }

    private class RecordingSupportSQLiteDatabase(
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
        override var version: Int = 5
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
