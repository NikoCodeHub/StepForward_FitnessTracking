package com.example.stepforward_snapshot_10.data.achievement

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface AchievementDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(achievement: Achievement)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(achievements: List<Achievement>)

    @Update
    suspend fun update(achievement: Achievement)

    @Query("SELECT * FROM achievements ORDER BY level ASC, requiredSteps ASC")
    fun getAllAchievements(): LiveData<List<Achievement>>

    @Query("SELECT * FROM achievements WHERE isUnlocked = 1 ORDER BY unlockedDate DESC")
    fun getUnlockedAchievements(): LiveData<List<Achievement>>

    @Query("SELECT * FROM achievements WHERE isUnlocked = 0 ORDER BY level ASC, requiredSteps ASC")
    fun getLockedAchievements(): LiveData<List<Achievement>>

    @Query("SELECT COUNT(*) FROM achievements WHERE isUnlocked = 1")
    fun getUnlockedAchievementCount(): LiveData<Int>

    @Query("UPDATE achievements SET isUnlocked = 1, unlockedDate = :timestamp WHERE id = :achievementId")
    suspend fun unlockAchievement(achievementId: Int, timestamp: Long)

    @Query("SELECT * FROM achievements WHERE requiredSteps <= :steps AND isUnlocked = 0")
    suspend fun getNewlyUnlockedAchievements(steps: Int): List<Achievement>
}