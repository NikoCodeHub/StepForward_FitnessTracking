package com.example.stepforward_snapshot_10.service

interface IUserSettingsManager {
    // User Profile
    fun setUserName(firstName: String, lastName: String)
    fun getFirstName(): String
    fun getLastName(): String

    // Health Details
    fun setHealthDetails(height: Int, weight: Float, age: Int, gender: String, bloodType: String)
    fun getHeight(): Int
    fun getWeight(): Float
    fun getAge(): Int
    fun getGender(): String
    fun getBloodType(): String

    // Goals
    fun setStepGoals(dailyGoal: Int, weeklyGoal: Int, monthlyGoal: Int)
    fun getDailyStepGoal(): Int
    fun getWeeklyStepGoal(): Int
    fun getMonthlyStepGoal(): Int

    // Achievements
    fun updateUserLevel(level: Int)
    fun getUserLevel(): Int
    fun updateStreak(streak: Int)
    fun getCurrentStreak(): Int
    fun setLongestStreak(streak: Int)
    fun getLongestStreak(): Int

    // Settings
    fun setWarningsEnabled(enabled: Boolean)
    fun getWarningsEnabled(): Boolean

    // Step Recording
    fun recordDailySteps(steps: Int)
    fun getTotalSteps(): Int
    fun getDailySteps(): Int
    fun isDailyGoalAchieved(): Boolean
    fun isWeeklyGoalAchieved(): Boolean
    fun isMonthlyGoalAchieved(): Boolean

    fun setTotalSteps(steps: Int)
    fun setDailySteps(steps: Int)
    fun getWeeklySteps(): Int
    fun setWeeklySteps(steps: Int)
    fun getMonthlySteps(): Int
    fun setMonthlySteps(steps: Int)
}