package com.example.stepforward_snapshot_10.service

import androidx.lifecycle.LiveData
import com.example.stepforward_snapshot_10.data.achievement.Achievement

interface IAchievementManager {

    fun getAllAchievements(): LiveData<List<Achievement>>

    fun getUnlockedAchievements(): LiveData<List<Achievement>>

    fun getLockedAchievements(): LiveData<List<Achievement>>

    fun getUnlockedAchievementCount(): LiveData<Int>

    /**
     * Prüft, ob neue Achievements basierend auf der Gesamtschrittzahl freigeschaltet werden sollen
     */
    fun checkForNewAchievements(totalSteps: Int)

    /**
     * Prüft, ob Streak-basierte Achievements freigeschaltet werden sollen
     */
    fun checkStreakAchievements(currentStreak: Int)

    /**
     * Prüft Goal-basierte Achievements mit dynamischen Zielen
     */
    fun checkGoalBasedAchievements(dailySteps: Int, weeklySteps: Int, monthlySteps: Int)
}