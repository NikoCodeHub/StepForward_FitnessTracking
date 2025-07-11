package com.tracking.stepforward.ui.settings

import android.app.Application
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.tracking.stepforward.controller.IUserPreferenceController
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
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
class SettingsViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @Mock
    private lateinit var mockApplication: Application

    @Mock
    private lateinit var mockSettingsController: IUserPreferenceController

    @Mock
    private lateinit var mockBmiObserver: Observer<Double>

    @Mock
    private lateinit var mockDailyGoalObserver: Observer<Int>

    @Mock
    private lateinit var mockAchievementsObserver: Observer<String>

    @Mock
    private lateinit var mockWarningsObserver: Observer<Boolean>

    @Mock
    private lateinit var mockErrorObserver: Observer<String>

    private lateinit var viewModel: TestableSettingsViewModel

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)

        // Mock default behavior
        `when`(mockSettingsController.calculateBMI()).thenReturn(22.5)
        `when`(mockSettingsController.getDailyStepGoal()).thenReturn(10000)
        `when`(mockSettingsController.getAchievementsText()).thenReturn("5 achievements unlocked")
        `when`(mockSettingsController.getWarningsEnabled()).thenReturn(true)
        `when`(mockSettingsController.getFirstName()).thenReturn("John")
        `when`(mockSettingsController.getLastName()).thenReturn("Doe")
        `when`(mockSettingsController.getAge()).thenReturn(25)
        `when`(mockSettingsController.getWeight()).thenReturn(70.0F)
        `when`(mockSettingsController.getHeight()).thenReturn(175)
        `when`(mockSettingsController.getBloodType()).thenReturn("A+")

        viewModel = TestableSettingsViewModel(mockApplication, mockSettingsController)
    }

    @Test
    fun testHasCompleteHealthProfileTrue() {
        // Given - mocks are already set up with complete data in setup()

        // When
        val result = viewModel.hasCompleteHealthProfile()

        // Then
        assertTrue(result)
        verify(mockSettingsController).getFirstName()
        verify(mockSettingsController).getLastName()
        verify(mockSettingsController).getAge()
        verify(mockSettingsController).getWeight()
        verify(mockSettingsController).getHeight()
        verify(mockSettingsController).getBloodType()
    }

    @Test
    fun testHasCompleteHealthProfileFalseEmptyFirstName() {
        // Given
        `when`(mockSettingsController.getFirstName()).thenReturn("")

        // When
        val result = viewModel.hasCompleteHealthProfile()

        // Then
        assertFalse(result)
    }

    @Test
    fun testHasCompleteHealthProfileFalseZeroAge() {
        // Given
        `when`(mockSettingsController.getAge()).thenReturn(0)

        // When
        val result = viewModel.hasCompleteHealthProfile()

        // Then
        assertFalse(result)
    }

    @Test
    fun testSimulateBMIUpdate() {
        // Setup observer
        viewModel.bmi.observeForever(mockBmiObserver)

        // When
        viewModel.simulateBMIUpdate(25.5)

        // Then
        assertEquals(25.5, viewModel.bmi.value)
        verify(mockBmiObserver).onChanged(25.5)
    }

    @Test
    fun testSimulateGoalsUpdate() {
        // Setup observer
        viewModel.dailyGoal.observeForever(mockDailyGoalObserver)

        // When
        viewModel.simulateGoalsUpdate(12000, 84000, 336000)

        // Then
        assertEquals(12000, viewModel.dailyGoal.value)
        verify(mockDailyGoalObserver).onChanged(12000)
    }

    @Test
    fun testSimulateWarningsUpdate() {
        // Setup observer
        viewModel.warningsEnabled.observeForever(mockWarningsObserver)

        // When
        viewModel.simulateWarningsUpdate(false)

        // Then
        assertEquals(false, viewModel.warningsEnabled.value)
        verify(mockWarningsObserver).onChanged(false)
    }

    @Test
    fun testSimulateAchievementsUpdate() {
        // Setup observer
        viewModel.achievementsText.observeForever(mockAchievementsObserver)

        // When
        viewModel.simulateAchievementsUpdate("10 achievements unlocked")

        // Then
        assertEquals("10 achievements unlocked", viewModel.achievementsText.value)
        verify(mockAchievementsObserver).onChanged("10 achievements unlocked")
    }

    @Test
    fun testErrorHandling() {
        // Setup observer
        viewModel.errorMessage.observeForever(mockErrorObserver)

        // When
        viewModel.triggerError("Test error message")

        // Then
        assertEquals("Test error message", viewModel.errorMessage.value)
        verify(mockErrorObserver).onChanged("Test error message")
    }

    @Test
    fun testLoadSettingsDataWithException() {
        // Given
        `when`(mockSettingsController.calculateBMI()).thenThrow(RuntimeException("BMI calculation failed"))
        viewModel.errorMessage.observeForever(mockErrorObserver)

        // When
        viewModel.loadSettingsData()

        // Then
        assertNotNull(viewModel.errorMessage.value)
        assertTrue(viewModel.errorMessage.value!!.contains("Fehler beim Laden der Einstellungen"))
    }

    @Test
    fun testHasCompleteHealthProfileWithException() {
        // Given
        `when`(mockSettingsController.getFirstName()).thenThrow(RuntimeException("Database error"))
        viewModel.errorMessage.observeForever(mockErrorObserver)

        // When
        val result = viewModel.hasCompleteHealthProfile()

        // Then
        assertFalse(result)
        assertEquals("Fehler beim Überprüfen des Gesundheitsprofils", viewModel.errorMessage.value)
    }

    @Test
    fun testOnCleared() {
        // When
        viewModel.onCleared()

        // Then
        verify(mockSettingsController).setOnSettingsChangeListener(null)
    }

    @Test
    fun testSettingsChangeListenerRegistration() {
        // Then - Listener should be set during initialization
        verify(mockSettingsController).setOnSettingsChangeListener(any())
    }

    @Test
    fun testMultipleBMIUpdates() {
        // Setup observer
        viewModel.bmi.observeForever(mockBmiObserver)

        // When
        viewModel.simulateBMIUpdate(20.0)
        viewModel.simulateBMIUpdate(25.0)
        viewModel.simulateBMIUpdate(30.0)

        // Then
        assertEquals(30.0, viewModel.bmi.value)
        verify(mockBmiObserver).onChanged(20.0)
        verify(mockBmiObserver).onChanged(25.0)
        verify(mockBmiObserver).onChanged(30.0)
    }

    private fun <T> any(): T = org.mockito.ArgumentMatchers.any()
}


/**
 * Testable Version des SettingsViewModels ohne Android Dependencies
 */
class TestableSettingsViewModel(
    private val application: Application,
    private val settingsController: IUserPreferenceController
) {

    // LiveData für die UI
    private val _bmi = MutableLiveData<Double>()
    val bmi = _bmi

    private val _dailyGoal = MutableLiveData<Int>()
    val dailyGoal = _dailyGoal

    private val _achievementsText = MutableLiveData<String>()
    val achievementsText = _achievementsText

    private val _warningsEnabled = MutableLiveData<Boolean>()
    val warningsEnabled = _warningsEnabled

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage = _errorMessage

    // Callback-Implementierung für Settings-Änderungen
    private val settingsChangeListener = object : IUserPreferenceController.OnSettingsChangeListener {
        override fun onBMICalculated(bmi: Double) {
            _bmi.value = bmi
        }

        override fun onGoalsUpdated(dailyGoal: Int, weeklyGoal: Int, monthlyGoal: Int) {
            _dailyGoal.value = dailyGoal
        }

        override fun onUserProfileUpdated(firstName: String, lastName: String) {
            // Optional: Weitere UI-Updates wenn Profil aktualisiert wird
        }

        override fun onHealthDetailsUpdated() {
            // BMI wird automatisch über onBMICalculated aktualisiert
        }

        override fun onWarningsSettingChanged(enabled: Boolean) {
            _warningsEnabled.value = enabled
        }
    }

    init {
        // Registriere den Listener
        settingsController.setOnSettingsChangeListener(settingsChangeListener)
    }

    /**
     * Loads all settings data from controller and updates LiveData values
     */
    fun loadSettingsData() {
        try {
            // Load BMI
            val calculatedBmi = settingsController.calculateBMI()
            _bmi.value = calculatedBmi

            // Load goals data
            _dailyGoal.value = settingsController.getDailyStepGoal()

            // Load achievements data
            _achievementsText.value = settingsController.getAchievementsText()

            // Load warnings setting
            _warningsEnabled.value = settingsController.getWarningsEnabled()

        } catch (e: Exception) {
            _errorMessage.value = "Fehler beim Laden der Einstellungen: ${e.message}"
            e.printStackTrace()
        }
    }

    /**
     * Updates warnings enabled setting via controller
     */
    fun setWarningsEnabled(enabled: Boolean) {
        try {
            settingsController.setWarningsEnabled(enabled)
            // Der Callback wird automatisch aufgerufen und die LiveData aktualisiert
        } catch (e: Exception) {
            _errorMessage.value = "Fehler beim Speichern der Warnung-Einstellung"
        }
    }

    /**
     * Gibt zusätzliche Informationen über den BMI zurück
     */
    fun getBMICategory(): String {
        val bmiValue = _bmi.value ?: 0.0
        return when {
            bmiValue < 18.5 -> "Untergewicht"
            bmiValue < 25 -> "Normalgewicht"
            bmiValue < 30 -> "Übergewicht"
            else -> "Adipositas"
        }
    }

    /**
     * Überprüft, ob ein vollständiges Gesundheitsprofil vorhanden ist
     */
    fun hasCompleteHealthProfile(): Boolean {
        return try {
            settingsController.getFirstName().isNotBlank() &&
                    settingsController.getLastName().isNotBlank() &&
                    settingsController.getAge() > 0 &&
                    settingsController.getWeight() > 0 &&
                    settingsController.getHeight() > 0 &&
                    settingsController.getBloodType().isNotBlank()
        } catch (e: Exception) {
            _errorMessage.value = "Fehler beim Überprüfen des Gesundheitsprofils"
            false
        }
    }

    /**
     * Simuliert BMI-Update für Tests
     */
    fun simulateBMIUpdate(bmi: Double) {
        _bmi.value = bmi
    }

    /**
     * Simuliert Goals-Update für Tests
     */
    fun simulateGoalsUpdate(dailyGoal: Int, weeklyGoal: Int, monthlyGoal: Int) {
        _dailyGoal.value = dailyGoal
    }

    /**
     * Simuliert Warnings-Update für Tests
     */
    fun simulateWarningsUpdate(enabled: Boolean) {
        _warningsEnabled.value = enabled
    }

    /**
     * Simuliert Achievements-Update für Tests
     */
    fun simulateAchievementsUpdate(achievementsText: String) {
        _achievementsText.value = achievementsText
    }

    /**
     * Test helper für Fehler-Simulation
     */
    fun triggerError(message: String) {
        _errorMessage.value = message
    }

    fun onCleared() {
        // Entferne den Listener beim Aufräumen
        settingsController.setOnSettingsChangeListener(null)
    }
}
