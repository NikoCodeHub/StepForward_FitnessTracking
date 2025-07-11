package com.tracking.stepforward.controller

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.MutableLiveData
import com.tracking.stepforward.data.fitnessMilestones.FitnessMilestone
import com.tracking.stepforward.repository.IFitnessMilestoneRepository
import com.tracking.stepforward.service.IFitnessRewardManager
import com.tracking.stepforward.service.FitnessRewardManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runBlockingTest
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.MockitoAnnotations
import org.mockito.junit.MockitoJUnitRunner
import org.junit.Assert.*

@ExperimentalCoroutinesApi
@RunWith(MockitoJUnitRunner::class)
class FitnessMilestoneControllerTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()

    @Mock
    private lateinit var mockAchievementRepository: IFitnessMilestoneRepository

    @Mock
    private lateinit var mockAchievementManager: IFitnessRewardManager

    @Mock
    private lateinit var mockFitnessRewardManager: FitnessRewardManager

    private lateinit var controller: FitnessMilestoneController

    private val sampleAchievements = listOf(
        FitnessMilestone(
            1,
            "First Steps",
            "Take your first 100 steps",
            100,
            android.R.drawable.ic_dialog_info,
            1,
            false,
            null
        ),
        FitnessMilestone(
            2,
            "Daily Goal Achieved",
            "Reach your daily step goal",
            10000,
            android.R.drawable.ic_dialog_info,
            1,
            true,
            System.currentTimeMillis() - 86400000 // 1 day ago
        ),
        FitnessMilestone(
            3,
            "Consistent Stepper",
            "Maintain a 3-day streak",
            30000,
            android.R.drawable.ic_dialog_info,
            3,
            false,
            null
        )
    )

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)

        controller = FitnessMilestoneController(
            mockAchievementRepository,
            mockAchievementManager
        )
    }

    @Test
    fun getAllAchievements_shouldReturnAllAchievements() {
        // Arrange
        val expectedData = MutableLiveData<List<FitnessMilestone>>()
        expectedData.value = sampleAchievements
        `when`(mockAchievementRepository.getAllAchievements()).thenReturn(expectedData)

        // Act
        val result = controller.getAllAchievements()

        // Assert
        assertEquals(expectedData, result)
        verify(mockAchievementRepository).getAllAchievements()
    }

    @Test
    fun getUnlockedAchievements_shouldReturnOnlyUnlockedAchievements() {
        // Arrange
        val unlockedAchievements = sampleAchievements.filter { it.isUnlocked }
        val expectedData = MutableLiveData<List<FitnessMilestone>>()
        expectedData.value = unlockedAchievements
        `when`(mockAchievementRepository.getUnlockedAchievements()).thenReturn(expectedData)

        // Act
        val result = controller.getUnlockedAchievements()

        // Assert
        assertEquals(expectedData, result)
        verify(mockAchievementRepository).getUnlockedAchievements()
    }

    @Test
    fun getLockedAchievements_shouldReturnOnlyLockedAchievements() {
        // Arrange
        val lockedAchievements = sampleAchievements.filter { !it.isUnlocked }
        val expectedData = MutableLiveData<List<FitnessMilestone>>()
        expectedData.value = lockedAchievements
        `when`(mockAchievementRepository.getLockedAchievements()).thenReturn(expectedData)

        // Act
        val result = controller.getLockedAchievements()

        // Assert
        assertEquals(expectedData, result)
        verify(mockAchievementRepository).getLockedAchievements()
    }

    @Test
    fun getUnlockedAchievementCount_shouldReturnCorrectCount() {
        // Arrange
        val expectedCount = MutableLiveData<Int>()
        expectedCount.value = 1
        `when`(mockAchievementRepository.getUnlockedAchievementCount()).thenReturn(expectedCount)

        // Act
        val result = controller.getUnlockedAchievementCount()

        // Assert
        assertEquals(expectedCount, result)
        verify(mockAchievementRepository).getUnlockedAchievementCount()
    }

    @Test
    fun checkAndUnlockStepAchievements_shouldCallAchievementManager() {
        // Arrange
        val totalSteps = 5000

        // Act
        controller.checkAndUnlockStepAchievements(totalSteps)

        // Assert
        verify(mockAchievementManager).checkForNewAchievements(totalSteps)
    }

    @Test
    fun checkAndUnlockStreakAchievements_shouldCallAchievementManager() {
        // Arrange
        val currentStreak = 7

        // Act
        controller.checkAndUnlockStreakAchievements(currentStreak)

        // Assert
        verify(mockAchievementManager).checkStreakAchievements(currentStreak)
    }

    @Test
    fun checkAndUnlockGoalAchievements_shouldCallFitnessRewardManager_whenCorrectType() {
        // Arrange
        val dailySteps = 12000
        val weeklySteps = 75000
        val monthlySteps = 320000
        val fitnessRewardManager = mock(FitnessRewardManager::class.java)
        val controllerWithFitnessRewardManager = FitnessMilestoneController(
            mockAchievementRepository,
            fitnessRewardManager
        )

        // Act
        controllerWithFitnessRewardManager.checkAndUnlockGoalAchievements(
            dailySteps,
            weeklySteps,
            monthlySteps
        )

        // Assert
        verify(fitnessRewardManager).checkGoalBasedAchievements(
            dailySteps,
            weeklySteps,
            monthlySteps
        )
    }

    @Test
    fun checkAndUnlockGoalAchievements_shouldDoNothing_whenWrongType() {
        // Arrange
        val dailySteps = 12000
        val weeklySteps = 75000
        val monthlySteps = 320000

        // Act
        controller.checkAndUnlockGoalAchievements(dailySteps, weeklySteps, monthlySteps)

        // Assert
        verifyNoInteractions(mockAchievementManager)
    }

    @Test
    fun checkAllAchievements_shouldCallAllCheckMethods() {
        // Arrange
        val totalSteps = 15000
        val currentStreak = 5
        val dailySteps = 12000
        val weeklySteps = 75000
        val monthlySteps = 320000

        // Act
        controller.checkAllAchievements(
            totalSteps,
            currentStreak,
            dailySteps,
            weeklySteps,
            monthlySteps
        )

        // Assert
        verify(mockAchievementManager).checkForNewAchievements(totalSteps)
        verify(mockAchievementManager).checkStreakAchievements(currentStreak)
        // Goal achievements won't be called since mockAchievementManager is not FitnessRewardManager
    }



    @Test
    fun addMultipleAchievements_shouldCallRepositoryInsertAll() = runTest {
        // Arrange
        val achievements = sampleAchievements

        // Act
        controller.addMultipleAchievements(achievements)
        testScheduler.advanceUntilIdle()

        // Assert
        verify(mockAchievementRepository).insertAllAchievements(achievements)
    }


    @Test
    fun getAchievementByTitle_shouldReturnNull_whenNotFound() = runTest {
        // Arrange
        val title = "Non-existent Achievement"
        `when`(mockAchievementRepository.getAchievementByTitle(title)).thenReturn(null)

        // Act
        val result = controller.getAchievementByTitle(title)

        // Assert
        assertNull(result)
        verify(mockAchievementRepository).getAchievementByTitle(title)
    }

    @Test
    fun getAllAchievementsSync_shouldReturnAllAchievements() = runTest {
        // Arrange
        `when`(mockAchievementRepository.getAllAchievementsSync()).thenReturn(sampleAchievements)

        // Act
        val result = controller.getAllAchievementsSync()

        // Assert
        assertEquals(sampleAchievements, result)
        verify(mockAchievementRepository).getAllAchievementsSync()
    }


    @Test
    fun addNewAchievementSync_shouldCallRepositoryInsert() = runTest {
        // Arrange
        val newAchievement = sampleAchievements[0]

        // Act
        controller.addNewAchievementSync(newAchievement)

        // Assert
        verify(mockAchievementRepository).insertAchievement(newAchievement)
    }

    @Test
    fun addMultipleAchievementsSync_shouldCallRepositoryInsertAll() = runTest {
        // Arrange
        val achievements = sampleAchievements

        // Act
        controller.addMultipleAchievementsSync(achievements)

        // Assert
        verify(mockAchievementRepository).insertAllAchievements(achievements)
    }

// Hilfsmethoden für Mockito
private fun <T> any(): T = org.mockito.Mockito.any()
}