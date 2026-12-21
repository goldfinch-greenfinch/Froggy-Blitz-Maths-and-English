package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        ChildProfileEntity::class,
        CategoryProgressEntity::class,
        SessionRecordEntity::class,
        SessionCategoryDiffEntity::class,
        AttemptLogEntity::class,
        UnlockedAchievementEntity::class,
        AnsweredQuestionEntity::class,
        CollectedStampEntity::class,
        UnlockedPondCollectibleEntity::class,
        ClaimedStampSetBonusEntity::class,
        PetCareEntity::class,
        UnlockedPetFoodEntity::class,
        MiniGameStatEntity::class
    ],
    version = 12,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun progressDao(): ProgressDao
    abstract fun sessionDao(): SessionDao
    abstract fun stampDao(): StampDao
    abstract fun pondCollectibleDao(): PondCollectibleDao
    abstract fun petCareDao(): PetCareDao
    abstract fun petFoodDao(): PetFoodDao
    abstract fun miniGameStatDao(): MiniGameStatDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE child_profiles ADD COLUMN stars INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE child_profiles ADD COLUMN levelsCompleted INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE child_profiles ADD COLUMN ownedAccessoryIds TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE child_profiles ADD COLUMN equippedAccessories TEXT NOT NULL DEFAULT ''")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE child_profiles ADD COLUMN englishCompositeScore REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE child_profiles ADD COLUMN englishAgeMonths INTEGER NOT NULL DEFAULT 54")
                db.execSQL("ALTER TABLE session_records ADD COLUMN subject TEXT NOT NULL DEFAULT 'MATHS'")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `answered_questions` (
                        `profileId` INTEGER NOT NULL,
                        `signature` TEXT NOT NULL,
                        `categoryId` TEXT NOT NULL,
                        `level` INTEGER NOT NULL,
                        `lastWasCorrect` INTEGER NOT NULL,
                        `wrongCount` INTEGER NOT NULL,
                        `lastAnsweredAt` INTEGER NOT NULL,
                        PRIMARY KEY(`profileId`, `signature`),
                        FOREIGN KEY(`profileId`) REFERENCES `child_profiles`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_answered_questions_profileId` ON `answered_questions` (`profileId`)"
                )
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE child_profiles ADD COLUMN keys INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE child_profiles ADD COLUMN slotPityCount INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE child_profiles ADD COLUMN stashedChests TEXT NOT NULL DEFAULT ''")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `collected_stamps` (
                        `profileId` INTEGER NOT NULL,
                        `stampId` TEXT NOT NULL,
                        `count` INTEGER NOT NULL,
                        `firstCollectedAt` INTEGER NOT NULL,
                        `lastCollectedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`profileId`, `stampId`),
                        FOREIGN KEY(`profileId`) REFERENCES `child_profiles`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_collected_stamps_profileId` ON `collected_stamps` (`profileId`)"
                )
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE child_profiles ADD COLUMN equippedCritterIds TEXT NOT NULL DEFAULT ''"
                )
                db.execSQL(
                    "ALTER TABLE child_profiles ADD COLUMN equippedBiomeId TEXT NOT NULL DEFAULT 'biome_sunny_pond'"
                )
                db.execSQL(
                    "ALTER TABLE child_profiles ADD COLUMN equippedSkinId TEXT NOT NULL DEFAULT ''"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `unlocked_pond_collectibles` (
                        `profileId` INTEGER NOT NULL,
                        `collectibleId` TEXT NOT NULL,
                        `collectibleType` TEXT NOT NULL,
                        `unlockedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`profileId`, `collectibleId`),
                        FOREIGN KEY(`profileId`) REFERENCES `child_profiles`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_unlocked_pond_collectibles_profileId` ON `unlocked_pond_collectibles` (`profileId`)"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `claimed_stamp_set_bonuses` (
                        `profileId` INTEGER NOT NULL,
                        `rarityId` TEXT NOT NULL,
                        `claimedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`profileId`, `rarityId`),
                        FOREIGN KEY(`profileId`) REFERENCES `child_profiles`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_claimed_stamp_set_bonuses_profileId` ON `claimed_stamp_set_bonuses` (`profileId`)"
                )
            }
        }

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `pet_care_states` (
                        `profileId` INTEGER NOT NULL,
                        `critterId` TEXT NOT NULL,
                        `customName` TEXT NOT NULL,
                        `fullness` INTEGER NOT NULL,
                        `happiness` INTEGER NOT NULL,
                        `cleanliness` INTEGER NOT NULL,
                        `bondXp` INTEGER NOT NULL,
                        `timesFed` INTEGER NOT NULL,
                        `timesPetted` INTEGER NOT NULL,
                        `timesCleaned` INTEGER NOT NULL,
                        `lastUpdatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`profileId`, `critterId`),
                        FOREIGN KEY(`profileId`) REFERENCES `child_profiles`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_pet_care_states_profileId` ON `pet_care_states` (`profileId`)"
                )
            }
        }

        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE pet_care_states ADD COLUMN selectedFoodId TEXT NOT NULL DEFAULT ''"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `unlocked_pet_foods` (
                        `profileId` INTEGER NOT NULL,
                        `foodId` TEXT NOT NULL,
                        `sourceLabel` TEXT NOT NULL,
                        `unlockedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`profileId`, `foodId`),
                        FOREIGN KEY(`profileId`) REFERENCES `child_profiles`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_unlocked_pet_foods_profileId` ON `unlocked_pet_foods` (`profileId`)"
                )
            }
        }

        val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE child_profiles ADD COLUMN dailyBonusStreak INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE child_profiles ADD COLUMN lastDailyBonusDate TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE child_profiles ADD COLUMN totalDailyBonusesClaimed INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE child_profiles ADD COLUMN highestBirthdayAgeCelebrated INTEGER NOT NULL DEFAULT 4"
                )
                db.execSQL(
                    "UPDATE child_profiles SET highestBirthdayAgeCelebrated = MAX(4, ((mathsAgeMonths + englishAgeMonths) / 2) / 12)"
                )
            }
        }

        val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `mini_game_stats` (
                        `profileId` INTEGER NOT NULL,
                        `gameId` TEXT NOT NULL,
                        `highScore` INTEGER NOT NULL,
                        `lastScore` INTEGER NOT NULL,
                        `totalPlays` INTEGER NOT NULL,
                        `totalStarsEarned` INTEGER NOT NULL,
                        `bestDetailValue` INTEGER NOT NULL,
                        `lastPlayedAt` INTEGER NOT NULL,
                        `highScoreAchievedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`profileId`, `gameId`),
                        FOREIGN KEY(`profileId`) REFERENCES `child_profiles`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_mini_game_stats_profileId` ON `mini_game_stats` (`profileId`)"
                )
            }
        }

        val MIGRATION_11_12 = object : Migration(11, 12) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE child_profiles ADD COLUMN ttsEnabled INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE child_profiles ADD COLUMN dailyGoalDate TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE child_profiles ADD COLUMN dailyGoalCount INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE child_profiles ADD COLUMN dailyGoalClaimedDate TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "froggyblitz.db"
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5,
                        MIGRATION_5_6,
                        MIGRATION_6_7,
                        MIGRATION_7_8,
                        MIGRATION_8_9,
                        MIGRATION_9_10,
                        MIGRATION_10_11,
                        MIGRATION_11_12
                    )
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
