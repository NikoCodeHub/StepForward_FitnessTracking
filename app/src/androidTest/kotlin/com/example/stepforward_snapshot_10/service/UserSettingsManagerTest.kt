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
 * Testable Version des PreferencesManagers, die Dependency Injection unterstützt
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
    }

    // User profile
    override fun setUserName(firstName: String, lastName: String) {
        val editor = mock(SharedPreferences.Editor::class.java)
        `when`(sharedPreferences.edit()).thenReturn(editor)
        `when`(editor.putString(KEY_FIRST_NAME, firstName)).thenReturn(editor)
        `when`(editor.putString(KEY_LAST_NAME, lastName)).thenReturn(editor)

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
        val editor = mock(SharedPreferences.Editor::class.java)
        `when`(sharedPreferences.edit()).thenReturn(editor)
        `when`(editor.putInt(KEY_HEIGHT, height)).thenReturn(editor)
        `when`(editor.putFloat(KEY_WEIGHT, weight)).thenReturn(editor)
        `when`(editor.putInt(KEY_AGE, age)).thenReturn(editor)
        `when`(editor.putString(KEY_GENDER, gender)).thenReturn(editor)
        `when`(editor.putString(KEY_BLOOD_TYPE, bloodType)).thenReturn(editor)

        sharedPreferences.edit()
            .putInt(KEY_HEIGHT, height)
            .putFloat(KEY_WEIGHT, weight)
            .putInt(KEY_AGE, age)
            .putString(KEY_GENDER, gender)
            .putString(KEY_BLOOD_TYPE, bloodType)
            .apply()

        // Simuliere Datenbank-Insert ohne coroutine
        val healthData = UserFitnessProfile(
            firstName = getFirstName(),
            lastName = getLastName(),
            age = age,
            weight = weight.toDouble(),
            height = height.toDouble(),
            bloodType = bloodType
        )
        // In echtem Test würde hier healthDetailsDao.insert aufgerufen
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
        val editor = mock(SharedPreferences.Editor::class.java)
        `when`(sharedPreferences.edit()).thenReturn(editor)
        `when`(editor.putInt(KEY_DAILY_GOAL, dailyGoal)).thenReturn(editor)
        `when`(editor.putInt(KEY_WEEKLY_GOAL, weeklyGoal)).thenReturn(editor)
        `when`(editor.putInt(KEY_MONTHLY_GOAL, monthlyGoal)).thenReturn(editor)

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
        val editor = mock(SharedPreferences.Editor::class.java)
        `when`(sharedPreferences.edit()).thenReturn(editor)
        `when`(editor.putInt(KEY_USER_LEVEL, level)).thenReturn(editor)

        sharedPreferences.edit()
            .putInt(KEY_USER_LEVEL, level)
            .apply()
    }

    override fun getUserLevel(): Int {
        return sharedPreferences.getInt(KEY_USER_LEVEL, 1)
    }

    override fun updateStreak(streak: Int) {
        val editor = mock(SharedPreferences.Editor::class.java)
        `when`(sharedPreferences.edit()).thenReturn(editor)
        `when`(editor.putInt(KEY_CURRENT_STREAK, streak)).thenReturn(editor)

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
            val editor = mock(SharedPreferences.Editor::class.java)
            `when`(sharedPreferences.edit()).thenReturn(editor)
            `when`(editor.putInt(KEY_LONGEST_STREAK, streak)).thenReturn(editor)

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
        val editor = mock(SharedPreferences.Editor::class.java)
        `when`(sharedPreferences.edit()).thenReturn(editor)
        `when`(editor.putBoolean(KEY_WARNINGS_ENABLED, enabled)).thenReturn(editor)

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

        val totalSteps = sharedPreferences.getInt(KEY_TOTAL_STEPS, 0) + steps
        val editor = mock(SharedPreferences.Editor::class.java)
        `when`(sharedPreferences.edit()).thenReturn(editor)
        `when`(editor.putInt(KEY_TOTAL_STEPS, totalSteps)).thenReturn(editor)

        sharedPreferences.edit().putInt(KEY_TOTAL_STEPS, totalSteps).apply()

        if (today != lastRecordedDay) {
            `when`(editor.putInt(KEY_DAILY_STEPS, steps)).thenReturn(editor)
            `when`(editor.putInt(KEY_LAST_STEP_DATE, today)).thenReturn(editor)

            sharedPreferences.edit()
                .putInt(KEY_DAILY_STEPS, steps)
                .putInt(KEY_LAST_STEP_DATE, today)
                .apply()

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
            val currentDailySteps = sharedPreferences.getInt(KEY_DAILY_STEPS, 0) + steps
            `when`(editor.putInt(KEY_DAILY_STEPS, currentDailySteps)).thenReturn(editor)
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
        TODO("Not yet implemented")
    }

    override fun setDailySteps(steps: Int) {
        TODO("Not yet implemented")
    }

    override fun getWeeklySteps(): Int {
        TODO("Not yet implemented")
    }

    override fun setWeeklySteps(steps: Int) {
        TODO("Not yet implemented")
    }

    override fun getMonthlySteps(): Int {
        TODO("Not yet implemented")
    }

    override fun setMonthlySteps(steps: Int) {
        TODO("Not yet implemented")
    }
}

@ExperimentalCoroutinesApi
@RunWith(MockitoJUnitRunner::class)
class PreferencesManagerTest {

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

    private lateinit var preferencesManager: TestableUserSettingsManager

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        `when`(mockSharedPreferences.edit()).thenReturn(mockEditor)
        `when`(mockEditor.putString(anyString(), anyString())).thenReturn(mockEditor)
        `when`(mockEditor.putInt(anyString(), anyInt())).thenReturn(mockEditor)
        `when`(mockEditor.putFloat(anyString(), anyFloat())).thenReturn(mockEditor)
        `when`(mockEditor.putBoolean(anyString(), anyBoolean())).thenReturn(mockEditor)

        preferencesManager = TestableUserSettingsManager(mockContext, mockSharedPreferences, mockUserFitnessProfileDao)
    }

    @Test
    fun getFirstName_shouldReturnStoredFirstName() {
        val expectedFirstName = "Max"
        `when`(mockSharedPreferences.getString("first_name", "")).thenReturn(expectedFirstName)

        val result = preferencesManager.getFirstName()

        assertEquals(expectedFirstName, result)
        verify(mockSharedPreferences).getString("first_name", "")
    }

    @Test
    fun getFirstName_shouldReturnEmptyStringWhenNotSet() {
        `when`(mockSharedPreferences.getString("first_name", "")).thenReturn("")

        val result = preferencesManager.getFirstName()

        assertEquals("", result)
    }

    @Test
    fun getLastName_shouldReturnStoredLastName() {
        val expectedLastName = "Mustermann"
        `when`(mockSharedPreferences.getString("last_name", "")).thenReturn(expectedLastName)

        val result = preferencesManager.getLastName()

        assertEquals(expectedLastName, result)
        verify(mockSharedPreferences).getString("last_name", "")
    }


    @Test
    fun getHeight_shouldReturnStoredHeight() {
        val expectedHeight = 180
        `when`(mockSharedPreferences.getInt("height", 0)).thenReturn(expectedHeight)

        val result = preferencesManager.getHeight()

        assertEquals(expectedHeight, result)
        verify(mockSharedPreferences).getInt("height", 0)
    }

    @Test
    fun getWeight_shouldReturnStoredWeight() {
        val expectedWeight = 75.5f
        `when`(mockSharedPreferences.getFloat("weight", 0f)).thenReturn(expectedWeight)

        val result = preferencesManager.getWeight()

        assertEquals(expectedWeight, result, 0.01f)
        verify(mockSharedPreferences).getFloat("weight", 0f)
    }

    @Test
    fun getAge_shouldReturnZeroWhenNotSet() {
        `when`(mockSharedPreferences.getInt("age", 0)).thenReturn(0)

        val result = preferencesManager.getAge()

        assertEquals(0, result)
    }


    @Test
    fun getDailyStepGoal_shouldReturnDefaultWhenNotSet() {
        `when`(mockSharedPreferences.getInt("daily_goal", 10000)).thenReturn(10000)

        val result = preferencesManager.getDailyStepGoal()

        assertEquals(10000, result)
        verify(mockSharedPreferences).getInt("daily_goal", 10000)
    }

    @Test
    fun getDailyStepGoal_shouldReturnStoredGoal() {
        val expectedGoal = 15000
        `when`(mockSharedPreferences.getInt("daily_goal", 10000)).thenReturn(expectedGoal)

        val result = preferencesManager.getDailyStepGoal()

        assertEquals(expectedGoal, result)
    }


    @Test
    fun getUserLevel_shouldReturnDefaultLevelOneWhenNotSet() {
        `when`(mockSharedPreferences.getInt("user_level", 1)).thenReturn(1)

        val result = preferencesManager.getUserLevel()

        assertEquals(1, result)
        verify(mockSharedPreferences).getInt("user_level", 1)
    }


    @Test
    fun getCurrentStreak_shouldReturnZeroWhenNotSet() {
        `when`(mockSharedPreferences.getInt("current_streak", 0)).thenReturn(0)

        val result = preferencesManager.getCurrentStreak()

        assertEquals(0, result)
        verify(mockSharedPreferences).getInt("current_streak", 0)
    }

    // Step Tracking Tests
    @Test
    fun getTotalSteps_shouldReturnZeroWhenNotSet() {
        `when`(mockSharedPreferences.getInt("total_steps", 0)).thenReturn(0)

        val result = preferencesManager.getTotalSteps()

        assertEquals(0, result)
        verify(mockSharedPreferences).getInt("total_steps", 0)
    }

    @Test
    fun getTotalSteps_shouldReturnStoredTotalSteps() {
        val expectedSteps = 50000
        `when`(mockSharedPreferences.getInt("total_steps", 0)).thenReturn(expectedSteps)

        val result = preferencesManager.getTotalSteps()

        assertEquals(expectedSteps, result)
    }

    @Test
    fun isDailyGoalAchieved_shouldReturnTrueWhenGoalIsMet() {
        val dailySteps = 12000
        val dailyGoal = 10000
        val today = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)

        `when`(mockSharedPreferences.getInt("last_step_date", -1)).thenReturn(today)
        `when`(mockSharedPreferences.getInt("daily_steps", 0)).thenReturn(dailySteps)
        `when`(mockSharedPreferences.getInt("daily_goal", 10000)).thenReturn(dailyGoal)

        val result = preferencesManager.isDailyGoalAchieved()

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

        val result = preferencesManager.isDailyGoalAchieved()

        assertFalse(result)
    }

    @Test
    fun getDailySteps_shouldReturnZeroForNewDay() {
        val today = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val yesterday = today - 1

        `when`(mockSharedPreferences.getInt("last_step_date", -1)).thenReturn(yesterday)

        val result = preferencesManager.getDailySteps()

        assertEquals(0, result)
    }

    @Test
    fun getDailySteps_shouldReturnStoredStepsForToday() {
        val today = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val expectedSteps = 8500

        `when`(mockSharedPreferences.getInt("last_step_date", -1)).thenReturn(today)
        `when`(mockSharedPreferences.getInt("daily_steps", 0)).thenReturn(expectedSteps)

        val result = preferencesManager.getDailySteps()

        assertEquals(expectedSteps, result)
    }

    // Hilfsfunktionen für bessere Lesbarkeit
    private inline fun <reified T : Any> argumentCaptor(): org.mockito.ArgumentCaptor<T> =
        org.mockito.ArgumentCaptor.forClass(T::class.java)

    private fun <T> any(): T = org.mockito.Mockito.any()

    private fun anyString(): String = org.mockito.Mockito.anyString()

    private fun anyInt(): Int = org.mockito.Mockito.anyInt()

    private fun anyFloat(): Float = org.mockito.Mockito.anyFloat()

    private fun anyBoolean(): Boolean = org.mockito.Mockito.anyBoolean()
}