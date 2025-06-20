package com.example.stepforward_snapshot_10.service

import android.content.Context
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.MutableLiveData
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.stepforward_snapshot_10.data.achievement.Achievement
import com.example.stepforward_snapshot_10.data.achievement.AchievementDao
import com.example.stepforward_snapshot_10.data.achievement.AchievementDatabase
import io.mockk.*
import io.mockk.impl.annotations.MockK
import io.mockk.impl.annotations.RelaxedMockK
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.*
import org.junit.runner.RunWith

@ExperimentalCoroutinesApi
@RunWith(AndroidJUnit4::class)
class AchievementManagerTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @MockK
    private lateinit var context: Context

    @MockK
    private lateinit var achievementDatabase: AchievementDatabase

    @MockK
    private lateinit var achievementDao: AchievementDao

    @RelaxedMockK
    private lateinit var preferencesManager: PreferencesManager

    private lateinit var achievementManager: AchievementManager
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        MockKAnnotations.init(this)
        Dispatchers.setMain(testDispatcher)

        // Mock database und DAO
        every { AchievementDatabase.getDatabase(context) } returns achievementDatabase
        every { achievementDatabase.achievementDao() } returns achievementDao

        // Mock PreferencesManager constructor
        mockkConstructor(PreferencesManager::class)
        every { anyConstructed<PreferencesManager>().getWarningsEnabled() } returns true
        every { anyConstructed<PreferencesManager>().getUserLevel() } returns 1
        every { anyConstructed<PreferencesManager>().updateUserLevel(any()) } just Runs

        achievementManager = AchievementManager(context)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkAll()
    }

    @Test
    fun getAllAchievementsReturnsLiveDataFromDAO() {
        // Given
        val expectedLiveData = MutableLiveData<List<Achievement>>()
        every { achievementDao.getAllAchievements() } returns expectedLiveData

        // When
        val result = achievementManager.getAllAchievements()

        // Then
        Assert.assertEquals(expectedLiveData, result)
        verify { achievementDao.getAllAchievements() }
    }

    @Test
    fun getUnlockedAchievementsReturnsLiveDataFromDAO() {
        // Given
        val expectedLiveData = MutableLiveData<List<Achievement>>()
        every { achievementDao.getUnlockedAchievements() } returns expectedLiveData

        // When
        val result = achievementManager.getUnlockedAchievements()

        // Then
        Assert.assertEquals(expectedLiveData, result)
        verify { achievementDao.getUnlockedAchievements() }
    }

    @Test
    fun getLockedAchievementsReturnsLiveDataFromDAO() {
        // Given
        val expectedLiveData = MutableLiveData<List<Achievement>>()
        every { achievementDao.getLockedAchievements() } returns expectedLiveData

        // When
        val result = achievementManager.getLockedAchievements()

        // Then
        Assert.assertEquals(expectedLiveData, result)
        verify { achievementDao.getLockedAchievements() }
    }

    @Test
    fun getUnlockedAchievementCountReturnsLiveDataFromDAO() {
        // Given
        val expectedLiveData = MutableLiveData<Int>()
        every { achievementDao.getUnlockedAchievementCount() } returns expectedLiveData

        // When
        val result = achievementManager.getUnlockedAchievementCount()

        // Then
        Assert.assertEquals(expectedLiveData, result)
        verify { achievementDao.getUnlockedAchievementCount() }
    }

    @Test
    fun checkForNewAchievementsUnlocksAchievementsWhenCriteriaMet() = runTest {
        // Given
        val totalSteps = 5000
        val newAchievements = listOf(
            Achievement(1, "First Steps", "Walk 1000 steps", 1000, 0, 1, false, 0L),
            Achievement(2, "Good Start", "Walk 5000 steps", 5000, 0, 1, false, 0L)
        )

        coEvery { achievementDao.getNewlyUnlockedAchievements(totalSteps) } returns newAchievements
        coEvery { achievementDao.unlockAchievement(any(), any()) } just Runs
        coEvery { achievementDao.getUnlockedAchievementCountSync() } returns 2

        // When
        achievementManager.checkForNewAchievements(totalSteps)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        coVerify { achievementDao.getNewlyUnlockedAchievements(totalSteps) }
        coVerify { achievementDao.unlockAchievement(1, any()) }
        coVerify { achievementDao.unlockAchievement(2, any()) }
        verify { anyConstructed<PreferencesManager>().updateUserLevel(2) }
    }

    @Test
    fun checkForNewAchievementsDoesNotUnlockWhenNoNewAchievements() = runTest {
        // Given
        val totalSteps = 500
        coEvery { achievementDao.getNewlyUnlockedAchievements(totalSteps) } returns emptyList()

        // When
        achievementManager.checkForNewAchievements(totalSteps)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        coVerify { achievementDao.getNewlyUnlockedAchievements(totalSteps) }
        coVerify(exactly = 0) { achievementDao.unlockAchievement(any(), any()) }
    }

    @Test
    fun checkStreakAchievementsUnlocksCorrectAchievementsBasedOnStreak() = runTest {
        // Given
        val achievement = Achievement(3, "Consistent Stepper", "3 day streak", 0, 0, 1, false, 0L)
        coEvery { achievementDao.getAchievementByTitle("Consistent Stepper") } returns achievement
        coEvery { achievementDao.unlockAchievementByTitle(any(), any()) } returns 1
        coEvery { achievementDao.getUnlockedAchievementCountSync() } returns 1

        // When - Test 3 day streak
        achievementManager.checkStreakAchievements(3)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        coVerify { achievementDao.getAchievementByTitle("Consistent Stepper") }
        coVerify { achievementDao.unlockAchievementByTitle("Consistent Stepper", any()) }
    }

    @Test
    fun checkStreakAchievementsUnlocksWeekWarriorForSevenDayStreak() = runTest {
        // Given
        val achievement = Achievement(4, "Week-Long Warrior", "7 day streak", 0, 0, 1, false, 0L)
        coEvery { achievementDao.getAchievementByTitle("Week-Long Warrior") } returns achievement
        coEvery { achievementDao.unlockAchievementByTitle(any(), any()) } returns 1
        coEvery { achievementDao.getUnlockedAchievementCountSync() } returns 1

        // When
        achievementManager.checkStreakAchievements(7)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        coVerify { achievementDao.getAchievementByTitle("Week-Long Warrior") }
        coVerify { achievementDao.unlockAchievementByTitle("Week-Long Warrior", any()) }
    }

    @Test
    fun checkStreakAchievementsUnlocksMarathonMonthForThirtyDayStreak() = runTest {
        // Given
        val achievement = Achievement(5, "Marathon Month", "30 day streak", 0, 0, 1, false, 0L)
        coEvery { achievementDao.getAchievementByTitle("Marathon Month") } returns achievement
        coEvery { achievementDao.unlockAchievementByTitle(any(), any()) } returns 1
        coEvery { achievementDao.getUnlockedAchievementCountSync() } returns 1

        // When
        achievementManager.checkStreakAchievements(30)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        coVerify { achievementDao.getAchievementByTitle("Marathon Month") }
        coVerify { achievementDao.unlockAchievementByTitle("Marathon Month", any()) }
    }

    @Test
    fun checkStreakAchievementsDoesNotUnlockAlreadyUnlockedAchievements() = runTest {
        // Given
        val achievement = Achievement(3, "Consistent Stepper", "3 day streak", 0, 0, 1, true, 123456L)
        coEvery { achievementDao.getAchievementByTitle("Consistent Stepper") } returns achievement

        // When
        achievementManager.checkStreakAchievements(3)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        coVerify { achievementDao.getAchievementByTitle("Consistent Stepper") }
        coVerify(exactly = 0) { achievementDao.unlockAchievementByTitle(any(), any()) }
    }

    @Test
    fun checkStreakAchievementsHandlesNullAchievement() = runTest {
        // Given
        coEvery { achievementDao.getAchievementByTitle("Consistent Stepper") } returns null

        // When
        achievementManager.checkStreakAchievements(3)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        coVerify { achievementDao.getAchievementByTitle("Consistent Stepper") }
        coVerify(exactly = 0) { achievementDao.unlockAchievementByTitle(any(), any()) }
    }

    @Test
    fun userLevelCalculationWorksCorrectly() = runTest {
        // Given
        coEvery { achievementDao.getNewlyUnlockedAchievements(any()) } returns listOf(
            Achievement(1, "Test", "Test", 1000, 0, 1, false, 0L)
        )
        coEvery { achievementDao.unlockAchievement(any(), any()) } just Runs
        coEvery { achievementDao.getUnlockedAchievementCountSync() } returns 4
        every { anyConstructed<PreferencesManager>().getUserLevel() } returns 1

        // When
        achievementManager.checkForNewAchievements(5000)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then - Level should be (4/2) + 1 = 3
        verify { anyConstructed<PreferencesManager>().updateUserLevel(3) }
    }

    @Test
    fun userLevelDoesNotDecreaseWhenNewLevelIsLower() = runTest {
        // Given
        coEvery { achievementDao.getNewlyUnlockedAchievements(any()) } returns listOf(
            Achievement(1, "Test", "Test", 1000, 0, 1, false, 0L)
        )
        coEvery { achievementDao.unlockAchievement(any(), any()) } just Runs
        coEvery { achievementDao.getUnlockedAchievementCountSync() } returns 1 // Level would be 1
        every { anyConstructed<PreferencesManager>().getUserLevel() } returns 5 // Current level is higher

        // When
        achievementManager.checkForNewAchievements(2000)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then - Level should not be updated since new level (1) is lower than current (5)
        verify(exactly = 0) { anyConstructed<PreferencesManager>().updateUserLevel(any()) }
    }
}