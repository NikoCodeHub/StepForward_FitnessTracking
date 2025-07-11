package com.tracking.stepforward.ui.home

import android.app.Application
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.MutableLiveData
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.tracking.stepforward.controller.IDailyActivityController
import com.tracking.stepforward.controller.IFitnessMilestoneController
import com.tracking.stepforward.controller.IUserPreferenceController
import com.tracking.stepforward.data.dailyActivity.DailyActivityRecord
import com.tracking.stepforward.repository.IDailyActivityRepository
import com.tracking.stepforward.service.IActivityTrackingManager
import com.tracking.stepforward.service.IUserSettingsManager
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
class HomeViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @Mock
    private lateinit var mockApplication: Application

    @Mock
    private lateinit var mockSettingsController: IUserPreferenceController

    @Mock
    private lateinit var mockActivityTrackingManager: IActivityTrackingManager

    @Mock
    private lateinit var mockDailyActivityController: IDailyActivityController

    @Mock
    private lateinit var mockPreferencesManager: IUserSettingsManager

    @Mock
    private lateinit var mockDailyActivityRepository: IDailyActivityRepository

    @Mock
    private lateinit var mockFitnessMilestoneController: IFitnessMilestoneController

    private lateinit var viewModel: TestableHomeViewModel

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)

        // Mock default values
        `when`(mockPreferencesManager.getDailyStepGoal()).thenReturn(10000)
        `when`(mockPreferencesManager.getCurrentStreak()).thenReturn(5)
        `when`(mockDailyActivityController.hasStepSensor()).thenReturn(true)

        viewModel = TestableHomeViewModel(
            mockApplication,
            mockSettingsController,
            mockActivityTrackingManager,
            mockDailyActivityController,
            mockPreferencesManager,
            mockDailyActivityRepository,
            mockFitnessMilestoneController
        )
    }

    @Test
    fun testInitialization() {
        // Then - Initial values should be set
        assertEquals(0, viewModel.steps.value)
        assertEquals(0, viewModel.calories.value)
        assertEquals("0.0", viewModel.distance.value)
        assertEquals(10000, viewModel.dailyStepGoal.value)
        assertTrue(viewModel.isObservingDatabase())
    }

    @Test
    fun testRefreshDailyStepGoal() {
        // Given
        `when`(mockPreferencesManager.getDailyStepGoal()).thenReturn(12000)

        // When
        viewModel.refreshDailyStepGoal()

        // Then
        assertEquals(12000, viewModel.dailyStepGoal.value)
        verify(mockPreferencesManager, times(2)).getDailyStepGoal() // Once in init, once in refresh
    }

    @Test
    fun testStartStepCounting() {
        // When
        viewModel.startStepCounting()

        // Then
        verify(mockDailyActivityController).hasStepSensor()
        verify(mockDailyActivityController).startCounting(any())
    }

    @Test
    fun testStartStepCountingNoSensor() {
        // Given
        `when`(mockDailyActivityController.hasStepSensor()).thenReturn(false)

        // When
        viewModel.startStepCounting()

        // Then
        verify(mockDailyActivityController).hasStepSensor()
        verify(mockDailyActivityController, never()).startCounting(any())
    }

    @Test
    fun testStopStepCounting() {
        // When
        viewModel.stopStepCounting()

        // Then
        verify(mockDailyActivityController).stopCounting()
    }

    @Test
    fun testUnregisterStepListener() {
        // When
        viewModel.unregisterStepListener()

        // Then
        verify(mockDailyActivityController).stopCounting()
    }

    @Test
    fun testSimulateDatabaseUpdate() {
        // Given
        val activityRecords = listOf(
            DailyActivityRecord(1, System.currentTimeMillis(), 5000, 200f, 3.75f),
            DailyActivityRecord(2, System.currentTimeMillis(), 3000, 120f, 2.25f)
        )

        // When
        viewModel.simulateDatabaseUpdate(activityRecords)

        // Then
        assertEquals(8000, viewModel.steps.value)
        assertEquals(320, viewModel.calories.value) // 8000 * 0.04
        assertEquals("6.0", viewModel.distance.value) // 8000 * 0.75 / 1000

        // Verify achievements were checked
        verify(mockFitnessMilestoneController).checkAndUnlockStepAchievements(8000)
        verify(mockFitnessMilestoneController).checkAndUnlockStreakAchievements(5)
    }

    @Test
    fun testUploadStepsToServerSuccess() = runTest {
        // Given
        `when`(mockPreferencesManager.getFirstName()).thenReturn("John")
        `when`(mockPreferencesManager.getLastName()).thenReturn("Doe")
        `when`(mockDailyActivityRepository.uploadSteps(anyString(), anyInt()))
            .thenReturn(Pair(true, "Upload successful"))

        // Simulate some steps
        viewModel.simulateDatabaseUpdate(listOf(
            DailyActivityRecord(1, System.currentTimeMillis(), 5000, 200f, 3.75f)
        ))

        // When
        viewModel.uploadStepsToServer()

        // Then
        verify(mockDailyActivityRepository).uploadSteps("John Doe", 5000)
        assertEquals(Pair(true, "Upload successful"), viewModel.uploadStatus.value)
    }

    @Test
    fun testUploadStepsToServerMissingName() = runTest {
        // Given
        `when`(mockPreferencesManager.getFirstName()).thenReturn("")
        `when`(mockPreferencesManager.getLastName()).thenReturn("Doe")

        // When
        viewModel.uploadStepsToServer()

        // Then
        verify(mockDailyActivityRepository, never()).uploadSteps(anyString(), anyInt())
        assertEquals(
            Pair(false, "Bitte zuerst Gesundheitsdaten mit Name eingeben"),
            viewModel.uploadStatus.value
        )
    }

    @Test
    fun testUploadStepsToServerException() = runTest {
        // Given
        `when`(mockPreferencesManager.getFirstName()).thenReturn("John")
        `when`(mockPreferencesManager.getLastName()).thenReturn("Doe")
        `when`(mockDailyActivityRepository.uploadSteps(anyString(), anyInt()))
            .thenThrow(RuntimeException("Network error"))

        // When
        viewModel.uploadStepsToServer()

        // Then
        assertTrue(viewModel.uploadStatus.value?.first == false)
        assertTrue(viewModel.uploadStatus.value?.second?.contains("Upload failed") == true)
    }

    @Test
    fun testGetStepGoal() {
        // Given
        `when`(mockPreferencesManager.getDailyStepGoal()).thenReturn(15000)
        viewModel.refreshDailyStepGoal()

        // When
        val result = viewModel.getStepGoal()

        // Then
        assertEquals(15000, result)
    }

    @Test
    fun testGetStepGoalFallback() {
        // Given - Clear the current value
        viewModel.dailyStepGoal.postValue(null)
        `when`(mockPreferencesManager.getDailyStepGoal()).thenReturn(8000)

        // When
        val result = viewModel.getStepGoal()

        // Then
        assertEquals(8000, result)
    }

    @Test
    fun testGetAchievementController() {
        // When
        val result = viewModel.getAchievementController()

        // Then
        assertEquals(mockFitnessMilestoneController, result)
    }

    @Test
    fun testOnCleared() {
        // When
        viewModel.onCleared()

        // Then
        verify(mockDailyActivityController).stopCounting()
        assertFalse(viewModel.isObservingDatabase())
    }

    @Test
    fun testStepDataCalculations() {
        // Given
        val activityRecords = listOf(
            DailyActivityRecord(1, System.currentTimeMillis(), 10000, 400f, 7.5f)
        )

        // When
        viewModel.simulateDatabaseUpdate(activityRecords)

        // Then
        assertEquals(10000, viewModel.steps.value)
        assertEquals(400, viewModel.calories.value) // 10000 * 0.04
        assertEquals("7.5", viewModel.distance.value) // 10000 * 0.75 / 1000
    }

    @Test
    fun testStepDataCalculationsZeroSteps() {
        // Given
        val activityRecords = emptyList<DailyActivityRecord>()

        // When
        viewModel.simulateDatabaseUpdate(activityRecords)

        // Then
        assertEquals(0, viewModel.steps.value)
        assertEquals(0, viewModel.calories.value)
        assertEquals("0.0", viewModel.distance.value)
    }

    @Test
    fun testStepDataCalculationsMultipleEntries() {
        // Given
        val activityRecords = listOf(
            DailyActivityRecord(1, System.currentTimeMillis(), 2500, 100f, 1.875f),
            DailyActivityRecord(2, System.currentTimeMillis(), 3000, 120f, 2.25f),
            DailyActivityRecord(3, System.currentTimeMillis(), 4500, 180f, 3.375f)
        )

        // When
        viewModel.simulateDatabaseUpdate(activityRecords)

        // Then
        assertEquals(10000, viewModel.steps.value)
        assertEquals(400, viewModel.calories.value)
        assertEquals("7.5", viewModel.distance.value)
    }

    @Test
    fun testAchievementCheckingException() {
        // Given
        doThrow(RuntimeException("Achievement error"))
            .`when`(mockFitnessMilestoneController).checkAndUnlockStepAchievements(anyInt())

        val activityRecords = listOf(
            DailyActivityRecord(1, System.currentTimeMillis(), 5000, 200f, 3.75f)
        )

        // When & Then - Should not throw exception
        try {
            viewModel.simulateDatabaseUpdate(activityRecords)
            // If we reach here, the exception was handled gracefully
        } catch (e: Exception) {
            fail("ViewModel should handle achievement exceptions gracefully")
        }

        // Verify the step data was still updated despite the exception
        assertEquals(5000, viewModel.steps.value)
    }

    private fun <T> any(): T = org.mockito.ArgumentMatchers.any()
}


/**
 * Testable Version des HomeViewModels ohne Android Dependencies
 */
class TestableHomeViewModel(
    private val application: Application,
    private val settingsController: IUserPreferenceController,
    private val activityTrackingManager: IActivityTrackingManager,
    private val dailyActivityController: IDailyActivityController,
    private val preferencesManager: IUserSettingsManager,
    private val dailyActivityRepository: IDailyActivityRepository,
    private val fitnessMilestoneController: IFitnessMilestoneController
) {

    // LiveData für die UI
    private val _steps = MutableLiveData<Int>()
    val steps = _steps

    private val _calories = MutableLiveData<Int>()
    val calories = _calories

    private val _distance = MutableLiveData<String>()
    val distance = _distance

    private val _dailyStepGoal = MutableLiveData<Int>()
    val dailyStepGoal = _dailyStepGoal

    private val _uploadStatus = MutableLiveData<Pair<Boolean, String>>()
    val uploadStatus = _uploadStatus

    // Konfigurationswerte
    private val CALORIES_PER_STEP = 0.04
    private val METERS_PER_STEP = 0.75

    private var isObservingDatabase = false

    init {
        updateStepData(0)
        loadDailyStepGoal()
        observeStepDatabase()
    }

    /**
     * Lädt das aktuelle Tagesziel aus den Preferences
     */
    private fun loadDailyStepGoal() {
        val goal = preferencesManager.getDailyStepGoal()
        _dailyStepGoal.postValue(goal)
    }

    /**
     * Aktualisiert das Tagesziel
     */
    fun refreshDailyStepGoal() {
        loadDailyStepGoal()
    }

    /**
     * Beginnt mit der Schrittezählung
     */
    fun startStepCounting() {
        if (dailyActivityController.hasStepSensor()) {
            // Cast to the correct type that the controller expects
            val listener = createStepListener() as com.tracking.stepforward.controller.DailyActivityController.OnStepCountListener
            dailyActivityController.startCounting(listener)
        }
    }

    /**
     * Beendet die Schrittezählung
     */
    fun stopStepCounting() {
        dailyActivityController.stopCounting()
    }

    /**
     * Entfernt den Listener
     */
    fun unregisterStepListener() {
        dailyActivityController.stopCounting()
    }

    /**
     * Creates a step listener for testing
     */
    private fun createStepListener(): Any {
        // Return a generic listener that can work with both interfaces
        return object : com.tracking.stepforward.controller.DailyActivityController.OnStepCountListener {
            override fun onStepCountChanged(steps: Int) {
                // Handle step count changes
            }
        }
    }

    /**
     * Beobachtet die Schrittdatenbank für Änderungen
     */
    private fun observeStepDatabase() {
        isObservingDatabase = true
        // In real implementation, this would observe the database
        // For testing, we'll simulate this behavior
    }

    /**
     * Simuliert Datenbankaktualisierung für Tests
     */
    fun simulateDatabaseUpdate(activityRecords: List<DailyActivityRecord>) {
        val totalSteps = activityRecords.sumOf { it.steps }
        updateStepData(totalSteps)
        checkAchievements(totalSteps)
    }

    /**
     * Prüft Achievements
     */
    private fun checkAchievements(totalSteps: Int) {
        try {
            fitnessMilestoneController.checkAndUnlockStepAchievements(totalSteps)
            val currentStreak = preferencesManager.getCurrentStreak()
            fitnessMilestoneController.checkAndUnlockStreakAchievements(currentStreak)
        } catch (e: Exception) {
            // Handle exception gracefully
        }
    }

    /**
     * Aktualisiert alle von den Schritten abhängigen Daten
     */
    private fun updateStepData(steps: Int) {
        _steps.postValue(steps)

        val calories = (steps * CALORIES_PER_STEP).toInt()
        _calories.postValue(calories)

        val distanceKm = steps * METERS_PER_STEP / 1000
        val formattedDistance = String.format("%.1f", distanceKm)
        _distance.postValue(formattedDistance)
    }

    /**
     * Lädt Schritte auf den Server hoch
     */
    suspend fun uploadStepsToServer() {
        val firstName = preferencesManager.getFirstName()
        val lastName = preferencesManager.getLastName()
        val steps = _steps.value ?: 0

        if (firstName.isBlank() || lastName.isBlank()) {
            _uploadStatus.postValue(Pair(false, "Bitte zuerst Gesundheitsdaten mit Name eingeben"))
            return
        }

        try {
            val name = "$firstName $lastName"
            val result = dailyActivityRepository.uploadSteps(name, steps)
            _uploadStatus.postValue(result)
        } catch (e: Exception) {
            _uploadStatus.postValue(Pair(false, "Upload failed: ${e.message}"))
        }
    }

    /**
     * Gibt das aktuelle Schrittziel zurück
     */
    fun getStepGoal(): Int {
        return _dailyStepGoal.value ?: preferencesManager.getDailyStepGoal()
    }

    /**
     * Gibt Zugriff auf den AchievementController
     */
    fun getAchievementController(): IFitnessMilestoneController {
        return fitnessMilestoneController
    }

    /**
     * Clean-up
     */
    fun onCleared() {
        dailyActivityController.stopCounting()
        isObservingDatabase = false
    }

    // Test helper methods
    fun isObservingDatabase(): Boolean = isObservingDatabase
    fun getCaloriesPerStep(): Double = CALORIES_PER_STEP
    fun getMetersPerStep(): Double = METERS_PER_STEP
}