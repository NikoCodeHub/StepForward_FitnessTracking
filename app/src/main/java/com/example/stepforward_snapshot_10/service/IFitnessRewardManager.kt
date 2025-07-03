package com.example.stepforward_snapshot_10.service

import androidx.lifecycle.LiveData
import com.example.stepforward_snapshot_10.data.fitnessMilestones.FitnessMilestone

interface IFitnessRewardManager {

    fun getAllAchievements(): LiveData<List<FitnessMilestone>>

    fun getUnlockedAchievements(): LiveData<List<FitnessMilestone>>

    fun getLockedAchievements(): LiveData<List<FitnessMilestone>>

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
    abstract fun getMonthlyStepGoal(): Int
    abstract fun getWeeklyStepGoal(): Int
    abstract fun getDailyStepGoal(): Int
}