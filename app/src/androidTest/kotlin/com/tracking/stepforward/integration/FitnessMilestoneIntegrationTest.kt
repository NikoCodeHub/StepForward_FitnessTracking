package com.tracking.stepforward.integration

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.tracking.stepforward.data.fitnessMilestones.FitnessMilestone
import com.tracking.stepforward.repository.IFitnessMilestoneRepository
import com.tracking.stepforward.service.IFitnessRewardManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.*
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.MockitoAnnotations

@ExperimentalCoroutinesApi
@RunWith(AndroidJUnit4::class)
class FitnessMilestoneControllerTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @Mock
    private lateinit var mockRepository: IFitnessMilestoneRepository

    @Mock
    private lateinit var mockAchievementManager: IFitnessRewardManager

    private lateinit var controller: TestableFitnessMilestoneController

    // Test data
    private val testAchievements = listOf(
        FitnessMilestone(1, "First Steps", "Walk 100 steps", 100, 1, 1, false, null),
        FitnessMilestone(2, "Walker", "Walk 1000 steps", 1000, 2, 2, false, null),
        FitnessMilestone(3, "Runner", "Walk 5000 steps", 5000, 3, 3, true, System.currentTimeMillis())
    )

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        controller = TestableFitnessMilestoneController(mockRepository, mockAchievementManager)
    }

    @Test
    fun testGetUnlockedAchievements() {
        // Given
        val liveData = MutableLiveData<List<FitnessMilestone>>()
        `when`(mockRepository.getUnlockedAchievements()).thenReturn(liveData)

        // When
        val result = controller.getUnlockedAchievements()

        // Then
        assertEquals(liveData, result)
        verify(mockRepository).getUnlockedAchievements()
    }

    @Test
    fun testGetLockedAchievements() {
        // Given
        val liveData = MutableLiveData<List<FitnessMilestone>>()
        `when`(mockRepository.getLockedAchievements()).thenReturn(liveData)

        // When
        val result = controller.getLockedAchievements()

        // Then
        assertEquals(liveData, result)
        verify(mockRepository).getLockedAchievements()
    }

    @Test
    fun testGetUnlockedAchievementCount() {
        // Given
        val liveData = MutableLiveData<Int>()
        `when`(mockRepository.getUnlockedAchievementCount()).thenReturn(liveData)

        // When
        val result = controller.getUnlockedAchievementCount()

        // Then
        assertEquals(liveData, result)
        verify(mockRepository).getUnlockedAchievementCount()
    }

    @Test
    fun testCheckAndUnlockStepAchievements() {
        // Given
        val totalSteps = 1500

        // When
        controller.checkAndUnlockStepAchievements(totalSteps)

        // Then
        verify(mockAchievementManager).checkForNewAchievements(1500)
    }

    @Test
    fun testCheckAndUnlockStreakAchievements() {
        // Given
        val currentStreak = 7

        // When
        controller.checkAndUnlockStreakAchievements(currentStreak)

        // Then
        verify(mockAchievementManager).checkStreakAchievements(7)
    }

    @Test
    fun testAddNewAchievement() = runTest {
        // Given
        val newAchievement = FitnessMilestone(4, "New Achievement", "Test", 2000, 2, 4, false, null)

        // When
        controller.addNewAchievement(newAchievement)

        // Then
        verify(mockRepository).insertAchievement(newAchievement)
    }

    @Test
    fun testGetAllAchievementsSync() = runTest {
        // Given
        `when`(mockRepository.getAllAchievementsSync()).thenReturn(testAchievements)

        // When
        val result = controller.getAllAchievementsSync()

        // Then
        assertEquals(testAchievements, result)
        verify(mockRepository).getAllAchievementsSync()
    }



    @Test
    fun testRepositoryExceptionHandling() = runTest {
        // Given
        `when`(mockRepository.getAllAchievementsSync()).thenThrow(RuntimeException("Database error"))

        // When & Then - Should not throw exception
        try {
            controller.checkAndUnlockStepAchievementsSync(1000)
            // If we reach here, the exception was handled gracefully
        } catch (e: Exception) {
            fail("Controller should handle repository exceptions gracefully")
        }
    }

    private fun <T> any(): T = org.mockito.ArgumentMatchers.any()
}


/**
 * Testable Version des FitnessMilestoneControllers ohne Android Dependencies
 */
class TestableFitnessMilestoneController(
    private val achievementRepository: IFitnessMilestoneRepository,
    private val achievementManager: IFitnessRewardManager
) {

    /**
     * Ruft alle Achievements ab
     */
    fun getAllAchievements(): LiveData<List<FitnessMilestone>> {
        return achievementRepository.getAllAchievements()
    }

    /**
     * Ruft nur freigeschaltete Achievements ab
     */
    fun getUnlockedAchievements(): LiveData<List<FitnessMilestone>> {
        return achievementRepository.getUnlockedAchievements()
    }

    /**
     * Ruft nur gesperrte Achievements ab
     */
    fun getLockedAchievements(): LiveData<List<FitnessMilestone>> {
        return achievementRepository.getLockedAchievements()
    }

    /**
     * Ruft die Anzahl der freigeschalteten Achievements ab
     */
    fun getUnlockedAchievementCount(): LiveData<Int> {
        return achievementRepository.getUnlockedAchievementCount()
    }

    /**
     * Prüft und schaltet neue Achievements basierend auf Schrittzahl frei
     */
    fun checkAndUnlockStepAchievements(totalSteps: Int) {
        achievementManager.checkForNewAchievements(totalSteps)
    }

    /**
     * Prüft und schaltet Streak-basierte Achievements frei
     */
    fun checkAndUnlockStreakAchievements(currentStreak: Int) {
        achievementManager.checkStreakAchievements(currentStreak)
    }

    /**
     * Prüft Goal-basierte Achievements mit aktuellen Schrittzahlen
     */
    fun checkAndUnlockGoalAchievements(dailySteps: Int, weeklySteps: Int, monthlySteps: Int) {
        if (achievementManager is com.tracking.stepforward.service.FitnessRewardManager) {
            achievementManager.checkGoalBasedAchievements(dailySteps, weeklySteps, monthlySteps)
        }
    }

    /**
     * Umfassende Achievement-Prüfung
     */
    fun checkAllAchievements(
        totalSteps: Int,
        currentStreak: Int,
        dailySteps: Int,
        weeklySteps: Int,
        monthlySteps: Int
    ) {
        checkAndUnlockStepAchievements(totalSteps)
        checkAndUnlockStreakAchievements(currentStreak)
        checkAndUnlockGoalAchievements(dailySteps, weeklySteps, monthlySteps)
    }

    /**
     * Manuelles Freischalten eines Achievements
     */
    suspend fun unlockAchievementManually(achievementId: Int) {
        try {
            val currentTime = System.currentTimeMillis()
            achievementRepository.unlockAchievement(achievementId, currentTime)
        } catch (e: Exception) {
            // Handle exception gracefully
        }
    }

    /**
     * Manuelles Freischalten eines Achievements nach Titel
     */
    suspend fun unlockAchievementByTitle(title: String) {
        try {
            val currentTime = System.currentTimeMillis()
            achievementRepository.unlockAchievementByTitle(title, currentTime)
        } catch (e: Exception) {
            // Handle exception gracefully
        }
    }

    /**
     * Hinzufügen eines neuen Achievements zur Datenbank
     */
    suspend fun addNewAchievement(fitnessMilestone: FitnessMilestone) {
        try {
            achievementRepository.insertAchievement(fitnessMilestone)
        } catch (e: Exception) {
            // Handle exception gracefully
        }
    }

    /**
     * Hinzufügen mehrerer Achievements zur Datenbank
     */
    suspend fun addMultipleAchievements(fitnessMilestones: List<FitnessMilestone>) {
        try {
            achievementRepository.insertAllAchievements(fitnessMilestones)
        } catch (e: Exception) {
            // Handle exception gracefully
        }
    }

    /**
     * Update eines bestehenden Achievements
     */
    suspend fun updateAchievement(fitnessMilestone: FitnessMilestone) {
        try {
            achievementRepository.updateAchievement(fitnessMilestone)
        } catch (e: Exception) {
            // Handle exception gracefully
        }
    }

    /**
     * Synchrone Abfrage eines Achievements nach Titel
     */
    suspend fun getAchievementByTitle(title: String): FitnessMilestone? {
        return try {
            achievementRepository.getAchievementByTitle(title)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Synchrone Abfrage aller Achievements
     */
    suspend fun getAllAchievementsSync(): List<FitnessMilestone> {
        return try {
            achievementRepository.getAllAchievementsSync()
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * Synchrone Version für Step-Achievements
     */
    suspend fun checkAndUnlockStepAchievementsSync(totalSteps: Int) {
        try {
            val allAchievements = achievementRepository.getAllAchievementsSync()
            val currentTime = System.currentTimeMillis()

            allAchievements.forEach { achievement ->
                if (!achievement.isUnlocked && totalSteps >= achievement.requiredSteps) {
                    achievementRepository.unlockAchievement(achievement.id.toInt(), currentTime)
                }
            }
        } catch (e: Exception) {
            // Handle exception gracefully
        }
    }

    /**
     * Synchrone Version für Goal-Achievements
     */
    suspend fun checkAndUnlockGoalAchievementsSync(
        dailySteps: Int,
        weeklySteps: Int,
        monthlySteps: Int
    ) {
        try {
            val allAchievements = achievementRepository.getAllAchievementsSync()
            val currentTime = System.currentTimeMillis()

            val dailyGoal = if (achievementManager is com.tracking.stepforward.service.FitnessRewardManager) {
                achievementManager.getDailyStepGoal()
            } else {
                10000
            }

            val weeklyGoal = if (achievementManager is com.tracking.stepforward.service.FitnessRewardManager) {
                achievementManager.getWeeklyStepGoal()
            } else {
                70000
            }

            val monthlyGoal = if (achievementManager is com.tracking.stepforward.service.FitnessRewardManager) {
                achievementManager.getMonthlyStepGoal()
            } else {
                300000
            }

            allAchievements.forEach { achievement ->
                if (!achievement.isUnlocked) {
                    val shouldUnlock = when (achievement.title) {
                        "Daily Goal Achieved" -> dailySteps >= dailyGoal
                        "Weekly Goal Achieved" -> weeklySteps >= weeklyGoal
                        "Monthly Goal Achieved" -> monthlySteps >= monthlyGoal
                        else -> false
                    }

                    if (shouldUnlock) {
                        achievementRepository.unlockAchievement(achievement.id.toInt(), currentTime)
                    }
                }
            }
        } catch (e: Exception) {
            // Handle exception gracefully
        }
    }

    /**
     * Synchrone Version für Streak-Achievements
     */
    suspend fun checkAndUnlockStreakAchievementsSync(currentStreak: Int) {
        try {
            val allAchievements = achievementRepository.getAllAchievementsSync()
            val currentTime = System.currentTimeMillis()

            allAchievements.forEach { achievement ->
                if (!achievement.isUnlocked) {
                    val shouldUnlock = when (achievement.title) {
                        "Consistent Stepper" -> currentStreak >= 3
                        "Week Warrior" -> currentStreak >= 7
                        "Monthly Master" -> currentStreak >= 30
                        else -> false
                    }

                    if (shouldUnlock) {
                        achievementRepository.unlockAchievement(achievement.id.toInt(), currentTime)
                    }
                }
            }
        } catch (e: Exception) {
            // Handle exception gracefully
        }
    }

    /**
     * Umfassende synchrone Achievement-Prüfung
     */
    suspend fun checkAllAchievementsSync(
        totalSteps: Int,
        currentStreak: Int,
        dailySteps: Int,
        weeklySteps: Int,
        monthlySteps: Int
    ) {
        checkAndUnlockStepAchievementsSync(totalSteps)
        checkAndUnlockStreakAchievementsSync(currentStreak)
        checkAndUnlockGoalAchievementsSync(dailySteps, weeklySteps, monthlySteps)
    }
}
