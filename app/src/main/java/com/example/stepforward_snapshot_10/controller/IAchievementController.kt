package com.example.stepforward_snapshot_10.controller

import androidx.lifecycle.LiveData
import com.example.stepforward_snapshot_10.data.achievement.Achievement

interface IAchievementController {

    /**
     * Daten-Abfrage Methoden
     */
    fun getAllAchievements(): LiveData<List<Achievement>>
    fun getUnlockedAchievements(): LiveData<List<Achievement>>
    fun getLockedAchievements(): LiveData<List<Achievement>>
    fun getUnlockedAchievementCount(): LiveData<Int>

    /**
     * Achievement-Freischaltung basierend auf Aktionen
     */
    fun checkAndUnlockStepAchievements(totalSteps: Int)
    fun checkAndUnlockStreakAchievements(currentStreak: Int)

    /**
     * Manuelle Achievement-Verwaltung
     */
    fun unlockAchievementManually(achievementId: Int)
    fun unlockAchievementByTitle(title: String)

    /**
     * Achievement-Erstellung und -Bearbeitung
     */
    fun addNewAchievement(achievement: Achievement)
    fun addMultipleAchievements(achievements: List<Achievement>)
    fun updateAchievement(achievement: Achievement)

    /**
     * Synchrone Methoden für interne Verwendung
     */
    suspend fun getAchievementByTitle(title: String): Achievement?
    suspend fun getAllAchievementsSync(): List<Achievement>
}