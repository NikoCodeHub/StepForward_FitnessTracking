package com.example.stepforward_snapshot_10.service

import androidx.lifecycle.LiveData
import com.example.stepforward_snapshot_10.data.achievement.Achievement

interface IAchievementManager {
    /**
     * Ruft alle Achievements ab
     */
    fun getAllAchievements(): LiveData<List<Achievement>>

    /**
     * Ruft freigeschaltete Achievements ab
     */
    fun getUnlockedAchievements(): LiveData<List<Achievement>>

    /**
     * Ruft gesperrte Achievements ab
     */
    fun getLockedAchievements(): LiveData<List<Achievement>>

    /**
     * Ruft Anzahl freigeschalteter Achievements ab
     */
    fun getUnlockedAchievementCount(): LiveData<Int>

    /**
     * Prüft auf neue Achievements basierend auf Schrittzahl
     */
    fun checkForNewAchievements(totalSteps: Int)

    /**
     * Prüft auf Streak-basierte Achievements
     */
    fun checkStreakAchievements(currentStreak: Int)
}