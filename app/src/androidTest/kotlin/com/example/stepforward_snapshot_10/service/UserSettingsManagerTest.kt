package com.example.stepforward_snapshot_10.service

import android.content.Context
import android.content.SharedPreferences
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.stepforward_snapshot_10.data.userProfile.UserFitnessProfile
import com.example.stepforward_snapshot_10.data.userProfile.UserFitnessProfileDao
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestCoroutineDispatcher
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.MockitoAnnotations
import org.mockito.junit.MockitoJUnitRunner
import org.junit.Assert.*
import java.util.*

/**
 * Testable Version des UserSettingsManagers, die Dependency Injection unterstützt
 */
class TestableUserSettingsManager(
    private val context: Context,
    private val sharedPreferences: SharedPreferences,
    private val userFitnessProfileDao: UserFitnessProfileDao
) : IUserSettingsManager {

    companion object {
        private const val KEY_TOTAL_STEPS = "total_steps"
        private const val KEY_DAILY_STEPS = "daily_steps"
        private const val KEY_LAST_STEP_DATE = "last_step_date"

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

        // Step tracking keys (Duplikate entfernt)
        private const val KEY_WEEKLY_STEPS = "weekly_steps"
        private const val KEY_MONTHLY_STEPS = "monthly_steps"
    }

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

        // Simuliere Datenbank-Insert (in echtem Test würde hier mock verwendet)
        val healthData = UserFitnessProfile(
            firstName = getFirstName(),
            lastName = getLastName(),
            age = age,
            weight = weight.toDouble(),
            height = height.toDouble(),
            bloodType = bloodType
        )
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

    override fun recordDailySteps(steps: Int) {
        val today = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val lastRecordedDay = sharedPreferences.getInt(KEY_LAST_STEP_DATE, -1)

        // Update total steps
        val totalSteps = sharedPreferences.getInt(KEY_TOTAL_STEPS, 0) + steps
        sharedPreferences.edit().putInt(KEY_TOTAL_STEPS, totalSteps).apply()

        if (today != lastRecordedDay) {
            // New day - set daily steps and update date
            sharedPreferences.edit()
                .putInt(KEY_DAILY_STEPS, steps)
                .putInt(KEY_LAST_STEP_DATE, today)
                .apply()

            // Check previous day's achievement for streak calculation
            val previousDaySteps = sharedPreferences.getInt(KEY_DAILY_STEPS, 0)
            val dailyGoal = getDailyStepGoal()

            if (previousDaySteps >= dailyGoal) {
                val currentStreak = getCurrentStreak()
                updateStreak(currentStreak + 1)

                if (currentStreak + 1 > getLongestStreak()) {
                    setLongestStreak(currentStreak + 1)
                }
            } else if (lastRecordedDay != -1 && today - lastRecordedDay > 1) {
                updateStreak(0)
            }
        } else {
            // Same day - add to daily steps
            val currentDailySteps = sharedPreferences.getInt(KEY_DAILY_STEPS, 0) + steps
            sharedPreferences.edit().putInt(KEY_DAILY_STEPS, currentDailySteps).apply()
        }
    }

    override fun getTotalSteps(): Int {
        return sharedPreferences.getInt(KEY_TOTAL_STEPS, 0)
    }

    override fun getDailySteps(): Int {
        val today = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val lastRecordedDay = sharedPreferences.getInt(KEY_LAST_STEP_DATE, -1)

        return if (today == lastRecordedDay) {
            sharedPreferences.getInt(KEY_DAILY_STEPS, 0)
        } else {
            0
        }
    }

    override fun isDailyGoalAchieved(): Boolean {
        return getDailySteps() >= getDailyStepGoal()
    }

    override fun isWeeklyGoalAchieved(): Boolean {
        val dayOfWeek = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
        val weeklyGoal = getWeeklyStepGoal()
        val totalStepsThisWeek = getTotalSteps()

        return totalStepsThisWeek >= (weeklyGoal * dayOfWeek / 7)
    }

    override fun isMonthlyGoalAchieved(): Boolean {
        val dayOfMonth = Calendar.getInstance().get(Calendar.DAY_OF_MONTH)
        val totalDaysInMonth = Calendar.getInstance().getActualMaximum(Calendar.DAY_OF_MONTH)
        val monthlyGoal = getMonthlyStepGoal()
        val totalStepsThisMonth = getTotalSteps()

        return totalStepsThisMonth >= (monthlyGoal * dayOfMonth / totalDaysInMonth)
    }

    override fun setTotalSteps(steps: Int) {
        sharedPreferences.edit()
            .putInt(KEY_TOTAL_STEPS, steps)
            .apply()
    }

    override fun setDailySteps(steps: Int) {
        val today = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        sharedPreferences.edit()
            .putInt(KEY_DAILY_STEPS, steps)
            .putInt(KEY_LAST_STEP_DATE, today)
            .apply()
    }

    override fun getWeeklySteps(): Int {
        return sharedPreferences.getInt(KEY_WEEKLY_STEPS, 0)
    }

    override fun setWeeklySteps(steps: Int) {
        sharedPreferences.edit()
            .putInt(KEY_WEEKLY_STEPS, steps)
            .apply()
    }

    override fun getMonthlySteps(): Int {
        return sharedPreferences.getInt(KEY_MONTHLY_STEPS, 0)
    }

    override fun setMonthlySteps(steps: Int) {
        sharedPreferences.edit()
            .putInt(KEY_MONTHLY_STEPS, steps)
            .apply()
    }
}

@ExperimentalCoroutinesApi
@RunWith(MockitoJUnitRunner::class)
class UserSettingsManagerTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = TestCoroutineDispatcher()

    @Mock
    private lateinit var mockContext: Context

    @Mock
    private lateinit var mockSharedPreferences: SharedPreferences

    @Mock
    private lateinit var mockUserFitnessProfileDao: UserFitnessProfileDao

    @Mock
    private lateinit var mockEditor: SharedPreferences.Editor

    private lateinit var userSettingsManager: TestableUserSettingsManager

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        `when`(mockSharedPreferences.edit()).thenReturn(mockEditor)
        `when`(mockEditor.putString(anyString(), anyString())).thenReturn(mockEditor)
        `when`(mockEditor.putInt(anyString(), anyInt())).thenReturn(mockEditor)
        `when`(mockEditor.putFloat(anyString(), anyFloat())).thenReturn(mockEditor)
        `when`(mockEditor.putBoolean(anyString(), anyBoolean())).thenReturn(mockEditor)

        userSettingsManager = TestableUserSettingsManager(mockContext, mockSharedPreferences, mockUserFitnessProfileDao)
    }

    // === USER PROFILE TESTS ===
    @Test
    fun setUserName_shouldStoreFirstAndLastName() {
        val firstName = "Max"
        val lastName = "Mustermann"

        userSettingsManager.setUserName(firstName, lastName)

        verify(mockSharedPreferences).edit()
        verify(mockEditor).putString("first_name", firstName)
        verify(mockEditor).putString("last_name", lastName)
        verify(mockEditor).apply()
    }

    @Test
    fun getFirstName_shouldReturnStoredFirstName() {
        val expectedFirstName = "Max"
        `when`(mockSharedPreferences.getString("first_name", "")).thenReturn(expectedFirstName)

        val result = userSettingsManager.getFirstName()

        assertEquals(expectedFirstName, result)
        verify(mockSharedPreferences).getString("first_name", "")
    }

    @Test
    fun getFirstName_shouldReturnEmptyStringWhenNotSet() {
        `when`(mockSharedPreferences.getString("first_name", "")).thenReturn("")

        val result = userSettingsManager.getFirstName()

        assertEquals("", result)
    }

    @Test
    fun getLastName_shouldReturnStoredLastName() {
        val expectedLastName = "Mustermann"
        `when`(mockSharedPreferences.getString("last_name", "")).thenReturn(expectedLastName)

        val result = userSettingsManager.getLastName()

        assertEquals(expectedLastName, result)
        verify(mockSharedPreferences).getString("last_name", "")
    }

    // === HEALTH DETAILS TESTS ===
    @Test
    fun setHealthDetails_shouldStoreAllHealthData() {
        val height = 180
        val weight = 75.5f
        val age = 25
        val gender = "male"
        val bloodType = "A+"

        userSettingsManager.setHealthDetails(height, weight, age, gender, bloodType)

        verify(mockSharedPreferences).edit()
        verify(mockEditor).putInt("height", height)
        verify(mockEditor).putFloat("weight", weight)
        verify(mockEditor).putInt("age", age)
        verify(mockEditor).putString("gender", gender)
        verify(mockEditor).putString("blood_type", bloodType)
        verify(mockEditor).apply()
    }

    @Test
    fun getHeight_shouldReturnStoredHeight() {
        val expectedHeight = 180
        `when`(mockSharedPreferences.getInt("height", 0)).thenReturn(expectedHeight)

        val result = userSettingsManager.getHeight()

        assertEquals(expectedHeight, result)
        verify(mockSharedPreferences).getInt("height", 0)
    }

    @Test
    fun getWeight_shouldReturnStoredWeight() {
        val expectedWeight = 75.5f
        `when`(mockSharedPreferences.getFloat("weight", 0f)).thenReturn(expectedWeight)

        val result = userSettingsManager.getWeight()

        assertEquals(expectedWeight, result, 0.01f)
        verify(mockSharedPreferences).getFloat("weight", 0f)
    }

    @Test
    fun getAge_shouldReturnZeroWhenNotSet() {
        `when`(mockSharedPreferences.getInt("age", 0)).thenReturn(0)

        val result = userSettingsManager.getAge()

        assertEquals(0, result)
    }

    // === GOALS TESTS ===
    @Test
    fun setStepGoals_shouldStoreAllGoals() {
        val dailyGoal = 12000
        val weeklyGoal = 80000
        val monthlyGoal = 350000

        userSettingsManager.setStepGoals(dailyGoal, weeklyGoal, monthlyGoal)

        verify(mockSharedPreferences).edit()
        verify(mockEditor).putInt("daily_goal", dailyGoal)
        verify(mockEditor).putInt("weekly_goal", weeklyGoal)
        verify(mockEditor).putInt("monthly_goal", monthlyGoal)
        verify(mockEditor).apply()
    }

    @Test
    fun getDailyStepGoal_shouldReturnDefaultWhenNotSet() {
        `when`(mockSharedPreferences.getInt("daily_goal", 10000)).thenReturn(10000)

        val result = userSettingsManager.getDailyStepGoal()

        assertEquals(10000, result)
        verify(mockSharedPreferences).getInt("daily_goal", 10000)
    }

    @Test
    fun getDailyStepGoal_shouldReturnStoredGoal() {
        val expectedGoal = 15000
        `when`(mockSharedPreferences.getInt("daily_goal", 10000)).thenReturn(expectedGoal)

        val result = userSettingsManager.getDailyStepGoal()

        assertEquals(expectedGoal, result)
    }

    // === ACHIEVEMENTS TESTS ===
    @Test
    fun updateUserLevel_shouldStoreNewLevel() {
        val newLevel = 5

        userSettingsManager.updateUserLevel(newLevel)

        verify(mockSharedPreferences).edit()
        verify(mockEditor).putInt("user_level", newLevel)
        verify(mockEditor).apply()
    }

    @Test
    fun getUserLevel_shouldReturnDefaultLevelOneWhenNotSet() {
        `when`(mockSharedPreferences.getInt("user_level", 1)).thenReturn(1)

        val result = userSettingsManager.getUserLevel()

        assertEquals(1, result)
        verify(mockSharedPreferences).getInt("user_level", 1)
    }

    @Test
    fun updateStreak_shouldStoreNewStreak() {
        val newStreak = 7

        userSettingsManager.updateStreak(newStreak)

        verify(mockSharedPreferences).edit()
        verify(mockEditor).putInt("current_streak", newStreak)
        verify(mockEditor).apply()
    }

    @Test
    fun getCurrentStreak_shouldReturnZeroWhenNotSet() {
        `when`(mockSharedPreferences.getInt("current_streak", 0)).thenReturn(0)

        val result = userSettingsManager.getCurrentStreak()

        assertEquals(0, result)
        verify(mockSharedPreferences).getInt("current_streak", 0)
    }

    @Test
    fun setLongestStreak_shouldUpdateOnlyWhenNewStreakIsLonger() {
        val currentLongest = 5
        val newStreak = 7

        `when`(mockSharedPreferences.getInt("longest_streak", 0)).thenReturn(currentLongest)

        userSettingsManager.setLongestStreak(newStreak)

        verify(mockSharedPreferences).edit()
        verify(mockEditor).putInt("longest_streak", newStreak)
        verify(mockEditor).apply()
    }

    @Test
    fun setLongestStreak_shouldNotUpdateWhenNewStreakIsShorter() {
        val currentLongest = 10
        val newStreak = 7

        `when`(mockSharedPreferences.getInt("longest_streak", 0)).thenReturn(currentLongest)

        userSettingsManager.setLongestStreak(newStreak)

        verify(mockSharedPreferences, never()).edit()
    }

    // === STEP TRACKING TESTS ===
    @Test
    fun getTotalSteps_shouldReturnZeroWhenNotSet() {
        `when`(mockSharedPreferences.getInt("total_steps", 0)).thenReturn(0)

        val result = userSettingsManager.getTotalSteps()

        assertEquals(0, result)
        verify(mockSharedPreferences).getInt("total_steps", 0)
    }

    @Test
    fun getTotalSteps_shouldReturnStoredTotalSteps() {
        val expectedSteps = 50000
        `when`(mockSharedPreferences.getInt("total_steps", 0)).thenReturn(expectedSteps)

        val result = userSettingsManager.getTotalSteps()

        assertEquals(expectedSteps, result)
    }

    @Test
    fun setTotalSteps_shouldStoreTotalSteps() {
        val totalSteps = 25000

        userSettingsManager.setTotalSteps(totalSteps)

        verify(mockSharedPreferences).edit()
        verify(mockEditor).putInt("total_steps", totalSteps)
        verify(mockEditor).apply()
    }

    @Test
    fun setDailySteps_shouldStoreDailyStepsWithCurrentDate() {
        val dailySteps = 8500
        val today = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)

        userSettingsManager.setDailySteps(dailySteps)

        verify(mockSharedPreferences).edit()
        verify(mockEditor).putInt("daily_steps", dailySteps)
        verify(mockEditor).putInt("last_step_date", today)
        verify(mockEditor).apply()
    }

    @Test
    fun getDailySteps_shouldReturnZeroForNewDay() {
        val today = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val yesterday = today - 1

        `when`(mockSharedPreferences.getInt("last_step_date", -1)).thenReturn(yesterday)

        val result = userSettingsManager.getDailySteps()

        assertEquals(0, result)
    }

    @Test
    fun getDailySteps_shouldReturnStoredStepsForToday() {
        val today = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val expectedSteps = 8500

        `when`(mockSharedPreferences.getInt("last_step_date", -1)).thenReturn(today)
        `when`(mockSharedPreferences.getInt("daily_steps", 0)).thenReturn(expectedSteps)

        val result = userSettingsManager.getDailySteps()

        assertEquals(expectedSteps, result)
    }

    @Test
    fun getWeeklySteps_shouldReturnStoredWeeklySteps() {
        val expectedWeeklySteps = 45000
        `when`(mockSharedPreferences.getInt("weekly_steps", 0)).thenReturn(expectedWeeklySteps)

        val result = userSettingsManager.getWeeklySteps()

        assertEquals(expectedWeeklySteps, result)
        verify(mockSharedPreferences).getInt("weekly_steps", 0)
    }

    @Test
    fun setWeeklySteps_shouldStoreWeeklySteps() {
        val weeklySteps = 52000

        userSettingsManager.setWeeklySteps(weeklySteps)

        verify(mockSharedPreferences).edit()
        verify(mockEditor).putInt("weekly_steps", weeklySteps)
        verify(mockEditor).apply()
    }

    @Test
    fun getMonthlySteps_shouldReturnStoredMonthlySteps() {
        val expectedMonthlySteps = 180000
        `when`(mockSharedPreferences.getInt("monthly_steps", 0)).thenReturn(expectedMonthlySteps)

        val result = userSettingsManager.getMonthlySteps()

        assertEquals(expectedMonthlySteps, result)
        verify(mockSharedPreferences).getInt("monthly_steps", 0)
    }

    @Test
    fun setMonthlySteps_shouldStoreMonthlySteps() {
        val monthlySteps = 220000

        userSettingsManager.setMonthlySteps(monthlySteps)

        verify(mockSharedPreferences).edit()
        verify(mockEditor).putInt("monthly_steps", monthlySteps)
        verify(mockEditor).apply()
    }

    // === GOAL ACHIEVEMENT TESTS ===
    @Test
    fun isDailyGoalAchieved_shouldReturnTrueWhenGoalIsMet() {
        val dailySteps = 12000
        val dailyGoal = 10000
        val today = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)

        `when`(mockSharedPreferences.getInt("last_step_date", -1)).thenReturn(today)
        `when`(mockSharedPreferences.getInt("daily_steps", 0)).thenReturn(dailySteps)
        `when`(mockSharedPreferences.getInt("daily_goal", 10000)).thenReturn(dailyGoal)

        val result = userSettingsManager.isDailyGoalAchieved()

        assertTrue(result)
    }

    @Test
    fun isDailyGoalAchieved_shouldReturnFalseWhenGoalIsNotMet() {
        val dailySteps = 8000
        val dailyGoal = 10000
        val today = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)

        `when`(mockSharedPreferences.getInt("last_step_date", -1)).thenReturn(today)
        `when`(mockSharedPreferences.getInt("daily_steps", 0)).thenReturn(dailySteps)
        `when`(mockSharedPreferences.getInt("daily_goal", 10000)).thenReturn(dailyGoal)

        val result = userSettingsManager.isDailyGoalAchieved()

        assertFalse(result)
    }

    // === WARNING TESTS ===
    @Test
    fun setWarningsEnabled_shouldStoreWarningPreference() {
        val enabled = false

        userSettingsManager.setWarningsEnabled(enabled)

        verify(mockSharedPreferences).edit()
        verify(mockEditor).putBoolean("warnings_enabled", enabled)
        verify(mockEditor).apply()
    }

    @Test
    fun getWarningsEnabled_shouldReturnTrueByDefault() {
        `when`(mockSharedPreferences.getBoolean("warnings_enabled", true)).thenReturn(true)

        val result = userSettingsManager.getWarningsEnabled()

        assertTrue(result)
        verify(mockSharedPreferences).getBoolean("warnings_enabled", true)
    }

    // Hilfsfunktionen für bessere Lesbarkeit
    private fun anyString(): String = org.mockito.ArgumentMatchers.anyString()
    private fun anyInt(): Int = org.mockito.ArgumentMatchers.anyInt()
    private fun anyFloat(): Float = org.mockito.ArgumentMatchers.anyFloat()
    private fun anyBoolean(): Boolean = org.mockito.ArgumentMatchers.anyBoolean()
}