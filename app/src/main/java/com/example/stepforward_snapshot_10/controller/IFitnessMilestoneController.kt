package com.example.stepforward_snapshot_10.controller

import androidx.lifecycle.LiveData
import com.example.stepforward_snapshot_10.data.fitnessMilestones.FitnessMilestone

interface IFitnessMilestoneController {

    /**
     * Daten-Abfrage Methoden
     */
    fun getAllAchievements(): LiveData<List<FitnessMilestone>>
    fun getUnlockedAchievements(): LiveData<List<FitnessMilestone>>
    fun getLockedAchievements(): LiveData<List<FitnessMilestone>>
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
    fun addNewAchievement(fitnessMilestone: FitnessMilestone)
    fun addMultipleAchievements(fitnessMilestones: List<FitnessMilestone>)
    fun updateAchievement(fitnessMilestone: FitnessMilestone)

    /**
     * Synchrone Methoden für interne Verwendung
     */
    suspend fun getAchievementByTitle(title: String): FitnessMilestone?
    suspend fun getAllAchievementsSync(): List<FitnessMilestone>
}