package com.example.stepforward_snapshot_10.service

import android.content.Context
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.test.resetMain
import org.junit.Before
import org.junit.Rule
import org.junit.runner.RunWith
import io.mockk.*
import org.junit.*
import com.example.stepforward_snapshot_10.data.healthData.HealthDetailsDao
import com.example.stepforward_snapshot_10.data.healthData.HealthDetailsDatabase

@ExperimentalCoroutinesApi
@RunWith(AndroidJUnit4::class)
class PreferencesManagerTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var context: Context
    private lateinit var preferencesManager: PreferencesManager
    private lateinit var sharedPreferences: MockSharedPreferences
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        context = ApplicationProvider.getApplicationContext()

        // Mock SharedPreferences
        sharedPreferences = MockSharedPreferences()

        // Mock Room database with proper generic typing
        val mockDao = mockk<HealthDetailsDao>(relaxed = true)
        val mockDatabase = mockk<HealthDetailsDatabase>(relaxed = true) {
            every { healthDetailsDao() } returns mockDao
        }

        val mockBuilder = mockk<RoomDatabase.Builder<HealthDetailsDatabase>>(relaxed = true) {
            every { build() } returns mockDatabase
        }

        mockkObject(Room)
        every {
            Room.databaseBuilder(
                any<Context>(),
                HealthDetailsDatabase::class.java,
                any<String>()
            )
        } returns mockBuilder

        preferencesManager = PreferencesManager(context)

        // Replace with mock SharedPreferences using reflection
        val field = PreferencesManager::class.java.getDeclaredField("sharedPreferences")
        field.isAccessible = true
        field.set(preferencesManager, sharedPreferences)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkAll()
    }

    @Test
    fun testSetUserNameSavesFirstAndLastNameCorrectly() {
        // When
        preferencesManager.setUserName("John", "Doe")

        // Then
        Assert.assertEquals("John", sharedPreferences.getString("first_name", ""))
        Assert.assertEquals("Doe", sharedPreferences.getString("last_name", ""))
    }

    @Test
    fun testGetUserNameReturnsCorrectValues() {
        // Given
        sharedPreferences.edit().putString("first_name", "Jane").putString("last_name", "Smith").apply()

        // When & Then
        Assert.assertEquals("Jane", preferencesManager.getFirstName())
        Assert.assertEquals("Smith", preferencesManager.getLastName())
    }

    @Test
    fun testSetStepGoalsSavesAllGoalsCorrectly() {
        // When
        preferencesManager.setStepGoals(12000, 80000, 350000)

        // Then
        Assert.assertEquals(12000, preferencesManager.getDailyStepGoal())
        Assert.assertEquals(80000, preferencesManager.getWeeklyStepGoal())
        Assert.assertEquals(350000, preferencesManager.getMonthlyStepGoal())
    }

    @Test
    fun testGetStepGoalsReturnsDefaultValuesWhenNotSet() {
        // When & Then
        Assert.assertEquals(10000, preferencesManager.getDailyStepGoal())
        Assert.assertEquals(70000, preferencesManager.getWeeklyStepGoal())
        Assert.assertEquals(300000, preferencesManager.getMonthlyStepGoal())
    }

    @Test
    fun testUpdateUserLevelSavesLevelCorrectly() {
        // When
        preferencesManager.updateUserLevel(5)

        // Then
        Assert.assertEquals(5, preferencesManager.getUserLevel())
    }

    @Test
    fun testUpdateStreakSavesStreakCorrectly() {
        // When
        preferencesManager.updateStreak(7)

        // Then
        Assert.assertEquals(7, preferencesManager.getCurrentStreak())
    }

    @Test
    fun testSetLongestStreakOnlyUpdatesWhenNewStreakIsLonger() {
        // Given
        preferencesManager.setLongestStreak(10)

        // When - Try to set a shorter streak
        preferencesManager.setLongestStreak(5)

        // Then - Should still be 10
        Assert.assertEquals(10, preferencesManager.getLongestStreak())

        // When - Set a longer streak
        preferencesManager.setLongestStreak(15)

        // Then - Should update to 15
        Assert.assertEquals(15, preferencesManager.getLongestStreak())
    }

    @Test
    fun testRecordDailyStepsUpdatesTotalAndDailyStepsCorrectlyForSameDay() {
        // Given
        val today = java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_YEAR)
        sharedPreferences.edit()
            .putInt("last_step_date", today)
            .putInt("daily_steps", 2000)
            .putInt("total_steps", 5000)
            .apply()

        // When
        preferencesManager.recordDailySteps(1000)

        // Then
        Assert.assertEquals(3000, preferencesManager.getDailySteps())
        Assert.assertEquals(6000, preferencesManager.getTotalSteps())
    }

    @Test
    fun testIsDailyGoalAchievedReturnsTrueWhenGoalIsMet() {
        // Given
        val today = java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_YEAR)
        preferencesManager.setStepGoals(5000, 70000, 300000)
        sharedPreferences.edit()
            .putInt("last_step_date", today)
            .putInt("daily_steps", 6000)
            .apply()

        // When & Then
        Assert.assertTrue(preferencesManager.isDailyGoalAchieved())
    }

    @Test
    fun testIsDailyGoalAchievedReturnsFalseWhenGoalIsNotMet() {
        // Given
        val today = java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_YEAR)
        preferencesManager.setStepGoals(10000, 70000, 300000)
        sharedPreferences.edit()
            .putInt("last_step_date", today)
            .putInt("daily_steps", 5000)
            .apply()

        // When & Then
        Assert.assertFalse(preferencesManager.isDailyGoalAchieved())
    }

    @Test
    fun testWarningsSettingsWorkCorrectly() {
        // Default should be true
        Assert.assertTrue(preferencesManager.getWarningsEnabled())

        // When disabled
        preferencesManager.setWarningsEnabled(false)

        // Then
        Assert.assertFalse(preferencesManager.getWarningsEnabled())
    }
}