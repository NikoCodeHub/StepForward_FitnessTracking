package com.example.stepforward_snapshot_10.repository

import androidx.lifecycle.LiveData
import com.example.stepforward_snapshot_10.data.achievement.Achievement

interface IAchievementRepository {

    // LiveData für Observer Pattern
    fun getAllAchievements(): LiveData<List<Achievement>>
    fun getUnlockedAchievements(): LiveData<List<Achievement>>
    fun getLockedAchievements(): LiveData<List<Achievement>>
    fun getUnlockedAchievementCount(): LiveData<Int>

    // Suspend functions für synchrone Operationen
    suspend fun getAllAchievementsSync(): List<Achievement>
    suspend fun getUnlockedAchievementCountSync(): Int
    suspend fun getAchievementByTitle(title: String): Achievement?
    suspend fun getNewlyUnlockedAchievements(steps: Int): List<Achievement>

    // Achievement Manipulation
    suspend fun unlockAchievement(achievementId: Int, timestamp: Long)
    suspend fun unlockAchievementByTitle(title: String, timestamp: Long): Int
    suspend fun insertAchievement(achievement: Achievement)
    suspend fun insertAllAchievements(achievements: List<Achievement>)
    suspend fun updateAchievement(achievement: Achievement)
}