package com.example.stepforward_snapshot_10.data.fitnessMilestones

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface FitnessMilestoneDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(fitnessMilestone: FitnessMilestone)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(fitnessMilestones: List<FitnessMilestone>)

    @Update
    suspend fun update(fitnessMilestone: FitnessMilestone)

    @Query("SELECT * FROM achievements ORDER BY level ASC, requiredSteps ASC")
    fun getAllAchievements(): LiveData<List<FitnessMilestone>>

    @Query("SELECT * FROM achievements WHERE isUnlocked = 1 ORDER BY unlockedDate DESC")
    fun getUnlockedAchievements(): LiveData<List<FitnessMilestone>>

    @Query("SELECT * FROM achievements WHERE isUnlocked = 0 ORDER BY level ASC, requiredSteps ASC")
    fun getLockedAchievements(): LiveData<List<FitnessMilestone>>

    @Query("SELECT COUNT(*) FROM achievements WHERE isUnlocked = 1")
    fun getUnlockedAchievementCount(): LiveData<Int>

    @Query("UPDATE achievements SET isUnlocked = 1, unlockedDate = :timestamp WHERE id = :achievementId")
    suspend fun unlockAchievement(achievementId: Int, timestamp: Long)

    @Query("SELECT * FROM achievements WHERE requiredSteps <= :steps AND isUnlocked = 0")
    suspend fun getNewlyUnlockedAchievements(steps: Int): List<FitnessMilestone>

    // Neue Methode: Achievement nach Titel finden
    @Query("SELECT * FROM achievements WHERE title = :title LIMIT 1")
    suspend fun getAchievementByTitle(title: String): FitnessMilestone?

    // Neue Methode: Synchrone Abfrage aller Achievements
    @Query("SELECT * FROM achievements ORDER BY level ASC, requiredSteps ASC")
    suspend fun getAllAchievementsSync(): List<FitnessMilestone>

    // Neue Methode: Synchrone Abfrage der unlocked Achievement Anzahl
    @Query("SELECT COUNT(*) FROM achievements WHERE isUnlocked = 1")
    suspend fun getUnlockedAchievementCountSync(): Int

    // Methode um Achievement nach Titel freizuschalten
    @Query("UPDATE achievements SET isUnlocked = 1, unlockedDate = :timestamp WHERE title = :title AND isUnlocked = 0")
    suspend fun unlockAchievementByTitle(title: String, timestamp: Long): Int
}