package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {
    @Query("SELECT * FROM child_profiles ORDER BY createdAt ASC")
    fun observeAllProfiles(): Flow<List<ChildProfileEntity>>

    @Query("SELECT * FROM child_profiles WHERE id = :profileId")
    fun observeProfile(profileId: Long): Flow<ChildProfileEntity?>

    @Query("SELECT * FROM child_profiles WHERE id = :profileId")
    suspend fun getProfileById(profileId: Long): ChildProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: ChildProfileEntity): Long

    @Update
    suspend fun updateProfile(profile: ChildProfileEntity)

    @Query("DELETE FROM child_profiles WHERE id = :profileId")
    suspend fun deleteProfileById(profileId: Long)

    @Query("UPDATE child_profiles SET soundEnabled = :enabled WHERE id = :profileId")
    suspend fun updateSoundEnabled(profileId: Long, enabled: Boolean)

    @Query("UPDATE child_profiles SET ttsEnabled = :enabled WHERE id = :profileId")
    suspend fun updateTtsEnabled(profileId: Long, enabled: Boolean)
}

@Dao
interface ProgressDao {
    @Query("SELECT * FROM category_progress WHERE profileId = :profileId")
    fun observeProgressForProfile(profileId: Long): Flow<List<CategoryProgressEntity>>

    @Query("SELECT * FROM category_progress WHERE profileId = :profileId")
    suspend fun getProgressForProfile(profileId: Long): List<CategoryProgressEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: CategoryProgressEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAllProgress(items: List<CategoryProgressEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMissingProgress(items: List<CategoryProgressEntity>)
}

@Dao
interface SessionDao {
    @Query("SELECT * FROM session_records WHERE profileId = :profileId AND questionsCount > 0 ORDER BY endedAt DESC LIMIT 20")
    fun observeRecentSessions(profileId: Long): Flow<List<SessionRecordEntity>>

    @Query("SELECT * FROM session_records WHERE id = :sessionId")
    suspend fun getSessionById(sessionId: Long): SessionRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: SessionRecordEntity): Long

    @Update
    suspend fun updateSession(session: SessionRecordEntity)

    @Query("UPDATE session_records SET endedAt = :endedAt WHERE id = :sessionId")
    suspend fun updateSessionEndedAt(sessionId: Long, endedAt: Long)

    @Query("DELETE FROM session_category_diffs WHERE sessionId = :sessionId")
    suspend fun deleteCategoryDiffsForSession(sessionId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategoryDiffs(diffs: List<SessionCategoryDiffEntity>)

    @Query("SELECT * FROM session_category_diffs WHERE sessionId = :sessionId")
    suspend fun getCategoryDiffs(sessionId: Long): List<SessionCategoryDiffEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttempt(attempt: AttemptLogEntity): Long

    @Query(
        "SELECT * FROM attempt_logs WHERE profileId = :profileId AND categoryId = :categoryId " +
            "ORDER BY timestamp DESC LIMIT 25"
    )
    fun observeRecentAttemptsForCategory(
        profileId: Long,
        categoryId: String
    ): Flow<List<AttemptLogEntity>>

    @Query("SELECT * FROM unlocked_achievements WHERE profileId = :profileId ORDER BY unlockedAt DESC")
    fun observeAchievements(profileId: Long): Flow<List<UnlockedAchievementEntity>>

    @Query("SELECT * FROM unlocked_achievements WHERE profileId = :profileId")
    suspend fun getAchievements(profileId: Long): List<UnlockedAchievementEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAchievement(achievement: UnlockedAchievementEntity)

    @Query("SELECT * FROM answered_questions WHERE profileId = :profileId")
    suspend fun getAnsweredQuestionsForProfile(profileId: Long): List<AnsweredQuestionEntity>

    @Query("SELECT * FROM answered_questions WHERE profileId = :profileId AND signature = :signature LIMIT 1")
    suspend fun getAnsweredQuestion(profileId: Long, signature: String): AnsweredQuestionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAnsweredQuestion(entity: AnsweredQuestionEntity)
}

@Dao
interface StampDao {
    @Query("SELECT * FROM collected_stamps WHERE profileId = :profileId ORDER BY firstCollectedAt DESC")
    fun observeStampsForProfile(profileId: Long): Flow<List<CollectedStampEntity>>

    @Query("SELECT * FROM collected_stamps WHERE profileId = :profileId")
    suspend fun getStampsForProfile(profileId: Long): List<CollectedStampEntity>

    @Query("SELECT * FROM collected_stamps WHERE profileId = :profileId AND stampId = :stampId LIMIT 1")
    suspend fun getStamp(profileId: Long, stampId: String): CollectedStampEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStamp(stamp: CollectedStampEntity)
}

@Dao
interface PondCollectibleDao {
    @Query("SELECT * FROM unlocked_pond_collectibles WHERE profileId = :profileId ORDER BY unlockedAt DESC")
    fun observeUnlockedCollectibles(profileId: Long): Flow<List<UnlockedPondCollectibleEntity>>

    @Query("SELECT * FROM unlocked_pond_collectibles WHERE profileId = :profileId")
    suspend fun getUnlockedCollectibles(profileId: Long): List<UnlockedPondCollectibleEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCollectible(entity: UnlockedPondCollectibleEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCollectibles(items: List<UnlockedPondCollectibleEntity>)

    @Query("SELECT * FROM claimed_stamp_set_bonuses WHERE profileId = :profileId ORDER BY claimedAt DESC")
    fun observeClaimedSetBonuses(profileId: Long): Flow<List<ClaimedStampSetBonusEntity>>

    @Query("SELECT * FROM claimed_stamp_set_bonuses WHERE profileId = :profileId")
    suspend fun getClaimedSetBonuses(profileId: Long): List<ClaimedStampSetBonusEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertClaimedSetBonus(entity: ClaimedStampSetBonusEntity)
}

@Dao
interface PetCareDao {
    @Query("SELECT * FROM pet_care_states WHERE profileId = :profileId")
    fun observePetCareForProfile(profileId: Long): Flow<List<PetCareEntity>>

    @Query("SELECT * FROM pet_care_states WHERE profileId = :profileId AND critterId = :critterId LIMIT 1")
    suspend fun getPetCare(profileId: Long, critterId: String): PetCareEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPetCare(entity: PetCareEntity)
}

@Dao
interface PetFoodDao {
    @Query("SELECT * FROM unlocked_pet_foods WHERE profileId = :profileId ORDER BY unlockedAt DESC")
    fun observeUnlockedFoods(profileId: Long): Flow<List<UnlockedPetFoodEntity>>

    @Query("SELECT * FROM unlocked_pet_foods WHERE profileId = :profileId")
    suspend fun getUnlockedFoods(profileId: Long): List<UnlockedPetFoodEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUnlockedFood(entity: UnlockedPetFoodEntity): Long
}

@Dao
interface MiniGameStatDao {
    @Query("SELECT * FROM mini_game_stats WHERE profileId = :profileId")
    fun observeStatsForProfile(profileId: Long): Flow<List<MiniGameStatEntity>>

    @Query("SELECT * FROM mini_game_stats WHERE profileId = :profileId")
    suspend fun getStatsForProfile(profileId: Long): List<MiniGameStatEntity>

    @Query("SELECT * FROM mini_game_stats WHERE profileId = :profileId AND gameId = :gameId LIMIT 1")
    suspend fun getStat(profileId: Long, gameId: String): MiniGameStatEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStat(entity: MiniGameStatEntity)
}
