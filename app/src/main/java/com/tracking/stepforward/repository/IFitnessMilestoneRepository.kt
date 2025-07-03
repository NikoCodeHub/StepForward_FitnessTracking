package com.tracking.stepforward.repository

import androidx.lifecycle.LiveData
import com.tracking.stepforward.data.fitnessMilestones.FitnessMilestone

interface IFitnessMilestoneRepository {

    // LiveData für Observer Pattern
    fun getAllAchievements(): LiveData<List<FitnessMilestone>>
    fun getUnlockedAchievements(): LiveData<List<FitnessMilestone>>
    fun getLockedAchievements(): LiveData<List<FitnessMilestone>>
    fun getUnlockedAchievementCount(): LiveData<Int>

    // Suspend functions für synchrone Operationen
    suspend fun getAllAchievementsSync(): List<FitnessMilestone>
    suspend fun getUnlockedAchievementCountSync(): Int
    suspend fun getAchievementByTitle(title: String): FitnessMilestone?
    suspend fun getNewlyUnlockedAchievements(steps: Int): List<FitnessMilestone>

    // Achievement Manipulation
    suspend fun unlockAchievement(achievementId: Int, timestamp: Long)
    suspend fun unlockAchievementByTitle(title: String, timestamp: Long): Int
    suspend fun insertAchievement(fitnessMilestone: FitnessMilestone)
    suspend fun insertAllAchievements(fitnessMilestones: List<FitnessMilestone>)
    suspend fun updateAchievement(fitnessMilestone: FitnessMilestone)
}