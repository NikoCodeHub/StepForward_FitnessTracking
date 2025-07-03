package com.example.stepforward_snapshot_10.service

import android.content.Context
import android.content.SharedPreferences
import androidx.room.Room
import com.example.stepforward_snapshot_10.data.userProfile.UserFitnessProfile
import com.example.stepforward_snapshot_10.data.userProfile.UserFitnessProfileDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class UserSettingsManager(context: Context) : IUserSettingsManager {


    private val KEY_TOTAL_STEPS = "total_steps"
    private val KEY_DAILY_STEPS = "daily_steps"
    private val KEY_LAST_STEP_DATE = "last_step_date"

    private val sharedPreferences: SharedPreferences = context.getSharedPreferences(
        PREFS_NAME, Context.MODE_PRIVATE
    )

    private val db: UserFitnessProfileDatabase = Room.databaseBuilder(
        context.applicationContext,
        UserFitnessProfileDatabase::class.java,
        "step_forward_database"
    ).build()

    private val ioScope = CoroutineScope(Dispatchers.IO)

    // User profile
    override fun setUserName(firstName: String, lastName: String) {
        sharedPreferences.edit()
            .putString(KEY_FIRST_NAME, firstName)
            .putString(KEY_LAST_NAME, lastName)
            .apply()
    }

    override fun getFirstName(): String {
        return sharedPreferences.getString(KEY_FIRST_NAME, "") ?: ""
    }

    override fun getLastName(): String {
        return sharedPreferences.getString(KEY_LAST_NAME, "") ?: ""
    }

    // Health details
    override fun setHealthDetails(height: Int, weight: Float, age: Int, gender: String, bloodType: String) {
        sharedPreferences.edit()
            .putInt(KEY_HEIGHT, height)
            .putFloat(KEY_WEIGHT, weight)
            .putInt(KEY_AGE, age)
            .putString(KEY_GENDER, gender)
            .putString(KEY_BLOOD_TYPE, bloodType)
            .apply()

        // Speichern in Datenbank
        val healthData = UserFitnessProfile(
            firstName = getFirstName(),
            lastName = getLastName(),
            age = age,
            weight = weight.toDouble(),
            height = height.toDouble(),
            bloodType = bloodType
        )

        ioScope.launch {
            db.healthDetailsDao().insert(healthData)
        }
    }

    override fun getHeight(): Int {
        return sharedPreferences.getInt(KEY_HEIGHT, 0)
    }

    override fun getWeight(): Float {
        return sharedPreferences.getFloat(KEY_WEIGHT, 0f)
    }

    override fun getAge(): Int {
        return sharedPreferences.getInt(KEY_AGE, 0)
    }

    override fun getGender(): String {
        return sharedPreferences.getString(KEY_GENDER, "") ?: ""
    }

    override fun getBloodType(): String {
        return sharedPreferences.getString(KEY_BLOOD_TYPE, "") ?: ""
    }

    // Goals
    override fun setStepGoals(dailyGoal: Int, weeklyGoal: Int, monthlyGoal: Int) {
        sharedPreferences.edit()
            .putInt(KEY_DAILY_GOAL, dailyGoal)
            .putInt(KEY_WEEKLY_GOAL, weeklyGoal)
            .putInt(KEY_MONTHLY_GOAL, monthlyGoal)
            .apply()
    }

    override fun getDailyStepGoal(): Int {
        return sharedPreferences.getInt(KEY_DAILY_GOAL, DEFAULT_DAILY_GOAL)
    }

    override fun getWeeklyStepGoal(): Int {
        return sharedPreferences.getInt(KEY_WEEKLY_GOAL, DEFAULT_WEEKLY_GOAL)
    }

    override fun getMonthlyStepGoal(): Int {
        return sharedPreferences.getInt(KEY_MONTHLY_GOAL, DEFAULT_MONTHLY_GOAL)
    }

    // Achievements
    override fun updateUserLevel(level: Int) {
        sharedPreferences.edit()
            .putInt(KEY_USER_LEVEL, level)
            .apply()
    }

    override fun getUserLevel(): Int {
        return sharedPreferences.getInt(KEY_USER_LEVEL, 1)
    }

    override fun updateStreak(streak: Int) {
        sharedPreferences.edit()
            .putInt(KEY_CURRENT_STREAK, streak)
            .apply()
    }

    override fun getCurrentStreak(): Int {
        return sharedPreferences.getInt(KEY_CURRENT_STREAK, 0)
    }

    override fun setLongestStreak(streak: Int) {
        val currentLongest = getLongestStreak()
        if (streak > currentLongest) {
            sharedPreferences.edit()
                .putInt(KEY_LONGEST_STREAK, streak)
                .apply()
        }
    }

    override fun getLongestStreak(): Int {
        return sharedPreferences.getInt(KEY_LONGEST_STREAK, 0)
    }

    // Warnings
    override fun setWarningsEnabled(enabled: Boolean) {
        sharedPreferences.edit()
            .putBoolean(KEY_WARNINGS_ENABLED, enabled)
            .apply()
    }

    override fun getWarningsEnabled(): Boolean {
        return sharedPreferences.getBoolean(KEY_WARNINGS_ENABLED, true)
    }

    /**
     * Records steps for the current day and updates streak if goal is met
     */
    override fun recordDailySteps(steps: Int) {
        val today = java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_YEAR)
        val lastRecordedDay = sharedPreferences.getInt(KEY_LAST_STEP_DATE, -1)

        // Update total steps
        val totalSteps = sharedPreferences.getInt(KEY_TOTAL_STEPS, 0) + steps
        sharedPreferences.edit().putInt(KEY_TOTAL_STEPS, totalSteps).apply()

        // Check if this is a new day
        if (today != lastRecordedDay) {
            // Reset daily steps for a new day
            sharedPreferences.edit()
                .putInt(KEY_DAILY_STEPS, steps)
                .putInt(KEY_LAST_STEP_DATE, today)
                .apply()

            // If yesterday's steps met the goal, increment streak
            val previousDaySteps = sharedPreferences.getInt(KEY_DAILY_STEPS, 0)
            val dailyGoal = getDailyStepGoal()

            if (previousDaySteps >= dailyGoal) {
                // Goal achieved, increment streak
                val currentStreak = getCurrentStreak()
                updateStreak(currentStreak + 1)

                // Update longest streak if needed
                if (currentStreak + 1 > getLongestStreak()) {
                    setLongestStreak(currentStreak + 1)
                }
            } else if (lastRecordedDay != -1 && today - lastRecordedDay > 1) {
                // If more than one day has passed, reset streak
                updateStreak(0)
            }
        } else {
            // Same day, update daily steps
            val currentDailySteps = sharedPreferences.getInt(KEY_DAILY_STEPS, 0) + steps
            sharedPreferences.edit().putInt(KEY_DAILY_STEPS, currentDailySteps).apply()
        }
    }

    /**
     * Get total accumulated steps
     */
    override fun getTotalSteps(): Int {
        return sharedPreferences.getInt(KEY_TOTAL_STEPS, 0)
    }

    /**
     * Get steps for the current day
     */
    override fun getDailySteps(): Int {
        val today = java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_YEAR)
        val lastRecordedDay = sharedPreferences.getInt(KEY_LAST_STEP_DATE, -1)

        return if (today == lastRecordedDay) {
            sharedPreferences.getInt(KEY_DAILY_STEPS, 0)
        } else {
            0
        }
    }

    /**
     * Check if the daily goal was achieved today
     */
    override fun isDailyGoalAchieved(): Boolean {
        return getDailySteps() >= getDailyStepGoal()
    }

    /**
     * Check if the weekly goal is achieved for the current week
     * Note: A full implementation would track steps per day for a week
     * This is a simplified version
     */
    override fun isWeeklyGoalAchieved(): Boolean {
        // In a complete implementation, you would track steps for each day of the week
        // For simplicity, we're just returning if the weekly goal dividing by days passed is met
        val dayOfWeek = java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_WEEK)
        val weeklyGoal = getWeeklyStepGoal()
        val totalStepsThisWeek = getTotalSteps() // Simplified - would be steps from last 7 days

        return totalStepsThisWeek >= (weeklyGoal * dayOfWeek / 7)
    }

    /**
     * Check if the monthly goal is achieved for the current month
     * Note: A full implementation would track steps per day for a month
     * This is a simplified version
     */
    override fun isMonthlyGoalAchieved(): Boolean {
        // In a complete implementation, you would track steps for each day of the month
        // For simplicity, we're just returning if the monthly goal dividing by days passed is met
        val dayOfMonth = java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_MONTH)
        val totalDaysInMonth = java.util.Calendar.getInstance().getActualMaximum(java.util.Calendar.DAY_OF_MONTH)
        val monthlyGoal = getMonthlyStepGoal()
        val totalStepsThisMonth = getTotalSteps() // Simplified - would be steps from this month

        return totalStepsThisMonth >= (monthlyGoal * dayOfMonth / totalDaysInMonth)
    }

    /**
     * Setzt die Gesamtanzahl der Schritte
     */
    override fun setTotalSteps(steps: Int) {
        sharedPreferences.edit().putInt(KEY_TOTAL_STEPS, steps).apply()
    }

    /**
     * Setzt die heutigen Schritte
     */
    override fun setDailySteps(steps: Int) {
        val today = java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_YEAR)
        sharedPreferences.edit()
            .putInt(KEY_DAILY_STEPS, steps)
            .putInt(KEY_LAST_STEP_DATE, today)
            .apply()
    }

    /**
     * Gibt die wöchentlichen Schritte zurück
     */
    override fun getWeeklySteps(): Int {
        return sharedPreferences.getInt(KEY_WEEKLY_STEPS, 0)
    }

    /**
     * Setzt die wöchentlichen Schritte
     */
    override fun setWeeklySteps(steps: Int) {
        sharedPreferences.edit().putInt(KEY_WEEKLY_STEPS, steps).apply()
    }

    /**
     * Gibt die monatlichen Schritte zurück
     */
    override fun getMonthlySteps(): Int {
        return sharedPreferences.getInt(KEY_MONTHLY_STEPS, 0)
    }

    /**
     * Setzt die monatlichen Schritte
     */
    override fun setMonthlySteps(steps: Int) {
        sharedPreferences.edit().putInt(KEY_MONTHLY_STEPS, steps).apply()
    }

    companion object {
        private const val PREFS_NAME = "step_forward_preferences"

        // User profile keys
        private const val KEY_FIRST_NAME = "first_name"
        private const val KEY_LAST_NAME = "last_name"

        // Health details keys
        private const val KEY_HEIGHT = "height"
        private const val KEY_WEIGHT = "weight"
        private const val KEY_AGE = "age"
        private const val KEY_GENDER = "gender"
        private const val KEY_BLOOD_TYPE = "blood_type"

        // Goals keys
        private const val KEY_DAILY_GOAL = "daily_goal"
        private const val KEY_WEEKLY_GOAL = "weekly_goal"
        private const val KEY_MONTHLY_GOAL = "monthly_goal"

        // Default goals
        private const val DEFAULT_DAILY_GOAL = 10000
        private const val DEFAULT_WEEKLY_GOAL = 70000
        private const val DEFAULT_MONTHLY_GOAL = 300000

        // Achievements keys
        private const val KEY_USER_LEVEL = "user_level"
        private const val KEY_CURRENT_STREAK = "current_streak"
        private const val KEY_LONGEST_STREAK = "longest_streak"

        // Warnings keys
        private const val KEY_WARNINGS_ENABLED = "warnings_enabled"

        private const val KEY_WEEKLY_STEPS = "weekly_steps"
        private const val KEY_MONTHLY_STEPS = "monthly_steps"
    }
}
