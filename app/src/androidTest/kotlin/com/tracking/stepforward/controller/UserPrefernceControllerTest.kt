package com.tracking.stepforward.controller

import android.content.Context
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.tracking.stepforward.repository.IUserFitnessProfileRepository
import com.tracking.stepforward.service.IUserSettingsManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.MockitoAnnotations
import org.junit.Assert.*

@ExperimentalCoroutinesApi
@RunWith(AndroidJUnit4::class)
class UserPreferenceControllerTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @Mock
    private lateinit var mockContext: Context

    @Mock
    private lateinit var mockPreferencesManager: IUserSettingsManager

    @Mock
    private lateinit var mockHealthRepository: IUserFitnessProfileRepository

    @Mock
    private lateinit var mockListener: TestableUserPreferenceController.OnSettingsChangeListener

    private lateinit var controller: TestableUserPreferenceController

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        controller = TestableUserPreferenceController(
            mockContext,
            mockPreferencesManager,
            mockHealthRepository
        )
    }

    @Test
    fun testSetUserName() {
        // Given
        val firstName = "Leonardo"
        val lastName = "DiCaprio"
        controller.setOnSettingsChangeListener(mockListener)

        // When
        controller.setUserName(firstName, lastName)

        // Then
        verify(mockPreferencesManager).setUserName(firstName, lastName)
        verify(mockListener).onUserProfileUpdated(firstName, lastName)
    }

    @Test
    fun testCalculateBMI() {
        // Given
        `when`(mockPreferencesManager.getHeight()).thenReturn(170)
        `when`(mockPreferencesManager.getWeight()).thenReturn(65.0f)
        `when`(mockHealthRepository.calculateBMI(65.0, 170.0)).thenReturn(22.5)

        // When
        val result = controller.calculateBMI()

        // Then
        assertEquals(22.5, result, 0.01)
        verify(mockHealthRepository).calculateBMI(65.0, 170.0)
    }

    @Test
    fun testSetStepGoals() {
        // Given
        val dailyGoal = 12000
        val weeklyGoal = 84000
        val monthlyGoal = 360000
        controller.setOnSettingsChangeListener(mockListener)

        // When
        controller.setStepGoals(dailyGoal, weeklyGoal, monthlyGoal)

        // Then
        verify(mockPreferencesManager).setStepGoals(dailyGoal, weeklyGoal, monthlyGoal)
        verify(mockListener).onGoalsUpdated(dailyGoal, weeklyGoal, monthlyGoal)
    }

    @Test
    fun testGetAchievementsText() {
        // Given
        `when`(mockPreferencesManager.getUserLevel()).thenReturn(3)
        `when`(mockPreferencesManager.getCurrentStreak()).thenReturn(7)
        `when`(mockPreferencesManager.getLongestStreak()).thenReturn(12)

        // When
        val result = controller.getAchievementsText()

        // Then
        assertEquals("Level: 3 | Current Streak: 7 days | Best Streak: 12 days", result)
    }

    @Test
    fun testValidateHealthDetailsValid() {
        assertTrue(controller.validateHealthDetails("Emma", "Watson", 25, 70.5f, 175, "A+"))
    }

    @Test
    fun testValidateHealthDetailsInvalid() {
        assertFalse(controller.validateHealthDetails("Emma", "Watson", 25, 0.5f, 175, "A+"))
        assertFalse(controller.validateHealthDetails("Emma", "Watson", 25, 70.5f, 30, "A+"))
        assertFalse(controller.validateHealthDetails("", "Watson", 25, 70.5f, 175, "A+"))
    }

    @Test
    fun testValidateStepGoalsValid() {
        assertTrue(controller.validateStepGoals(10000, 70000, 300000))
    }

    @Test
    fun testValidateStepGoalsInvalid() {
        assertFalse(controller.validateStepGoals(500, 3500, 15000))
        assertFalse(controller.validateStepGoals(10000, 60000, 300000))
        assertFalse(controller.validateStepGoals(10000, 70000, 250000))
    }

    @Test
    fun testLoadAllSettings() {
        // Given
        `when`(mockPreferencesManager.getHeight()).thenReturn(180)
        `when`(mockPreferencesManager.getWeight()).thenReturn(80.0f)
        `when`(mockPreferencesManager.getDailyStepGoal()).thenReturn(12000)
        `when`(mockPreferencesManager.getWeeklyStepGoal()).thenReturn(84000)
        `when`(mockPreferencesManager.getMonthlyStepGoal()).thenReturn(360000)
        `when`(mockPreferencesManager.getFirstName()).thenReturn("Adele")
        `when`(mockPreferencesManager.getLastName()).thenReturn("Adkins")
        `when`(mockPreferencesManager.getWarningsEnabled()).thenReturn(true)
        `when`(mockHealthRepository.calculateBMI(80.0, 180.0)).thenReturn(24.7)

        controller.setOnSettingsChangeListener(mockListener)

        // When
        controller.loadAllSettings()

        // Then
        verify(mockListener).onBMICalculated(24.7)
        verify(mockListener).onGoalsUpdated(12000, 84000, 360000)
        verify(mockListener).onUserProfileUpdated("Adele", "Adkins")
        verify(mockListener).onWarningsSettingChanged(true)
    }

    @Test
    fun testHasCompleteHealthProfile() {
        // Given - Complete profile
        `when`(mockPreferencesManager.getFirstName()).thenReturn("Leonardo")
        `when`(mockPreferencesManager.getLastName()).thenReturn("DiCaprio")
        `when`(mockPreferencesManager.getAge()).thenReturn(25)
        `when`(mockPreferencesManager.getWeight()).thenReturn(70.5f)
        `when`(mockPreferencesManager.getHeight()).thenReturn(175)
        `when`(mockPreferencesManager.getBloodType()).thenReturn("A+")

        // When
        val result = controller.hasCompleteHealthProfile()

        // Then
        assertTrue(result)
    }

    @Test
    fun testHasCompleteHealthProfileIncomplete() {
        // Given - Incomplete profile
        `when`(mockPreferencesManager.getFirstName()).thenReturn("")
        `when`(mockPreferencesManager.getLastName()).thenReturn("DiCaprio")
        `when`(mockPreferencesManager.getAge()).thenReturn(25)
        `when`(mockPreferencesManager.getWeight()).thenReturn(70.5f)
        `when`(mockPreferencesManager.getHeight()).thenReturn(175)
        `when`(mockPreferencesManager.getBloodType()).thenReturn("A+")

        // When
        val result = controller.hasCompleteHealthProfile()

        // Then
        assertFalse(result)
    }

    @Test
    fun testGetBMICategory() {
        assertEquals("Untergewicht", controller.getBMICategory(17.5))
        assertEquals("Normalgewicht", controller.getBMICategory(22.0))
        assertEquals("Übergewicht", controller.getBMICategory(27.5))
        assertEquals("Adipositas", controller.getBMICategory(32.0))

        // Test boundary values
        assertEquals("Untergewicht", controller.getBMICategory(18.4))
        assertEquals("Normalgewicht", controller.getBMICategory(18.5))
        assertEquals("Übergewicht", controller.getBMICategory(25.0))
        assertEquals("Adipositas", controller.getBMICategory(30.0))
    }

    @Test
    fun testExceptionHandlingSetUserName() {
        // Given
        doThrow(RuntimeException("Test exception")).`when`(mockPreferencesManager).setUserName(anyString(), anyString())
        controller.setOnSettingsChangeListener(mockListener)

        // When
        controller.setUserName("Taylor", "Swift")

        // Then - Should not crash, and listener should not be called
        verify(mockListener, never()).onUserProfileUpdated(any(), any())
    }

    @Test
    fun testValidationEdgeCases() {
        // Health details edge cases
        assertTrue(controller.validateHealthDetails("A", "B", 150, 500f, 250, "AB+"))
        assertTrue(controller.validateHealthDetails("A", "B", 1, 1f, 50, "O"))
        assertFalse(controller.validateHealthDetails("A", "B", 151, 501f, 251, "AB+"))
        assertFalse(controller.validateHealthDetails("A", "B", 0, 0.5f, 49, "O"))

        // Step goals edge cases
        assertTrue(controller.validateStepGoals(1000, 7000, 30000))
        assertTrue(controller.validateStepGoals(50000, 350000, 1500000))
        assertFalse(controller.validateStepGoals(999, 6993, 29970))
        assertFalse(controller.validateStepGoals(50001, 350007, 1500030))
    }

    private fun <T> any(): T = org.mockito.Mockito.any()
}

/**
 * Testable Version des UserPreferenceControllers ohne Android Dependencies
 */
class TestableUserPreferenceController(
    private val context: Context,
    private val preferencesManager: IUserSettingsManager,
    private val healthRepository: IUserFitnessProfileRepository
) {

    private var settingsChangeListener: OnSettingsChangeListener? = null

    companion object {
        private const val MIN_AGE = 1
        private const val MAX_AGE = 150
        private const val MIN_WEIGHT = 1f
        private const val MAX_WEIGHT = 500f
        private const val MIN_HEIGHT = 50
        private const val MAX_HEIGHT = 250
        private const val MIN_DAILY_GOAL = 1000
        private const val MAX_DAILY_GOAL = 50000
    }

    /**
     * Listener für Einstellungsänderungen
     */
    interface OnSettingsChangeListener {
        /**
         * Wird aufgerufen, wenn der Benutzername aktualisiert wurde
         * @param firstName Neuer Vorname
         * @param lastName Neuer Nachname
         */
        fun onUserProfileUpdated(firstName: String, lastName: String)

        /**
         * Wird aufgerufen, nachdem Gesundheitsdaten gespeichert wurden
         */
        fun onHealthDetailsUpdated()

        /**
         * Wird aufgerufen, wenn der BMI berechnet wurde
         * @param bmi Berechneter Body-Mass-Index
         */
        fun onBMICalculated(bmi: Double)

        /**
         * Wird aufgerufen, wenn Schrittziele gesetzt wurden
         * @param dailyGoal Tagesziel
         * @param weeklyGoal Wochenziel
         * @param monthlyGoal Monatsziel
         */
        fun onGoalsUpdated(dailyGoal: Int, weeklyGoal: Int, monthlyGoal: Int)

        /**
         * Wird aufgerufen, wenn die Warnungeinstellungen geändert wurden
         * @param enabled Ob Warnungen aktiviert sind
         */
        fun onWarningsSettingChanged(enabled: Boolean)
    }

    /**
     * Speichert den Benutzernamen und informiert den Listener
     * @param firstName Vorname
     * @param lastName Nachname
     */
    fun setUserName(firstName: String, lastName: String) {
        try {
            preferencesManager.setUserName(firstName, lastName)
            settingsChangeListener?.onUserProfileUpdated(firstName, lastName)
        } catch (e: Exception) {
            // Ausnahme abfangen, damit die App nicht abstürzt
        }
    }

    /**
     * Liefert den gespeicherten Vornamen
     */
    fun getFirstName(): String = preferencesManager.getFirstName()

    /**
     * Liefert den gespeicherten Nachnamen
     */
    fun getLastName(): String = preferencesManager.getLastName()

    /**
     * Speichert sämtliche Gesundheitsdetails und berechnet den BMI
     * @param height Körpergröße in cm
     * @param weight Gewicht in kg als Float
     * @param age Alter in Jahren
     * @param gender Geschlecht als String
     * @param bloodType Blutgruppe als String
     */
    suspend fun setHealthDetails(height: Int, weight: Float, age: Int, gender: String, bloodType: String) {
        try {
            preferencesManager.setHealthDetails(height, weight, age, gender, bloodType)

            val healthDetails = healthRepository.createHealthDetails(
                firstName = getFirstName(),
                lastName = getLastName(),
                age = age,
                weight = weight.toDouble(),
                height = height.toDouble(),
                bloodType = bloodType
            )
            healthRepository.saveHealthDetails(healthDetails)

            settingsChangeListener?.onHealthDetailsUpdated()
            val bmi = calculateBMI()
            if (bmi > 0) {
                settingsChangeListener?.onBMICalculated(bmi)
            }
        } catch (e: Exception) {
            // Ausnahme abfangen, damit Fehler beim Speichern nicht zum Absturz führen
        }
    }

    /**
     * Liefert gespeicherte Körpergröße in cm
     */
    fun getHeight(): Int = preferencesManager.getHeight()

    /**
     * Liefert gespeichertes Gewicht in kg
     */
    fun getWeight(): Float = preferencesManager.getWeight()

    /**
     * Liefert gespeichertes Alter
     */
    fun getAge(): Int = preferencesManager.getAge()

    /**
     * Liefert gespeichertes Geschlecht
     */
    fun getGender(): String = preferencesManager.getGender()

    /**
     * Liefert gespeicherte Blutgruppe
     */
    fun getBloodType(): String = preferencesManager.getBloodType()

    /**
     * Berechnet den BMI anhand gespeicherter Werte
     * @return BMI-Wert als Double
     */
    fun calculateBMI(): Double {
        val height = getHeight().toDouble()
        val weight = getWeight().toDouble()
        return healthRepository.calculateBMI(weight, height)
    }

    /**
     * Speichert Schrittziele und informiert den Listener
     * @param dailyGoal Tagesziel
     * @param weeklyGoal Wochenziel
     * @param monthlyGoal Monatsziel
     */
    fun setStepGoals(dailyGoal: Int, weeklyGoal: Int, monthlyGoal: Int) {
        try {
            preferencesManager.setStepGoals(dailyGoal, weeklyGoal, monthlyGoal)
            settingsChangeListener?.onGoalsUpdated(dailyGoal, weeklyGoal, monthlyGoal)
        } catch (e: Exception) {
            // Fehler abfangen, keine Auswirkung auf UI
        }
    }

    /**
     * Liefert das gespeicherte Tagesziel
     */
    fun getDailyStepGoal(): Int = preferencesManager.getDailyStepGoal()

    /**
     * Liefert das gespeicherte Wochenziel
     */
    fun getWeeklyStepGoal(): Int = preferencesManager.getWeeklyStepGoal()

    /**
     * Liefert das gespeicherte Monatsziel
     */
    fun getMonthlyStepGoal(): Int = preferencesManager.getMonthlyStepGoal()

    /**
     * Liefert erreichten Benutzerlevel
     */
    fun getUserLevel(): Int = preferencesManager.getUserLevel()

    /**
     * Liefert aktuelle Erfolgsserie in Tagen
     */
    fun getCurrentStreak(): Int = preferencesManager.getCurrentStreak()

    /**
     * Liefert längste Erfolgsserie in Tagen
     */
    fun getLongestStreak(): Int = preferencesManager.getLongestStreak()

    /**
     * Formatiert eine Zusammenfassung der Erfolge
     * @return String mit Level und Serien
     */
    fun getAchievementsText(): String {
        val level = getUserLevel()
        val currentStreak = getCurrentStreak()
        val longestStreak = getLongestStreak()
        return "Level: $level | Current Streak: $currentStreak days | Best Streak: $longestStreak days"
    }

    /**
     * Aktiviert oder deaktiviert Warnungen und informiert den Listener
     * @param enabled Ob Warnungen aktiviert werden sollen
     */
    fun setWarningsEnabled(enabled: Boolean) {
        try {
            preferencesManager.setWarningsEnabled(enabled)
            settingsChangeListener?.onWarningsSettingChanged(enabled)
        } catch (e: Exception) {
            // Fehler ignorieren
        }
    }

    /**
     * Liefert aktuelle Warnungseinstellung
     */
    fun getWarningsEnabled(): Boolean = preferencesManager.getWarningsEnabled()

    /**
     * Validiert grundlegende Gesundheitsdaten
     * @return true, wenn alle Werte im zulässigen Bereich liegen
     */
    fun validateHealthDetails(
        firstName: String,
        lastName: String,
        age: Int,
        weight: Float,
        height: Int,
        bloodType: String
    ): Boolean =
        firstName.isNotBlank() &&
                lastName.isNotBlank() &&
                age in MIN_AGE..MAX_AGE &&
                weight in MIN_WEIGHT..MAX_WEIGHT &&
                height in MIN_HEIGHT..MAX_HEIGHT &&
                bloodType.isNotBlank()

    /**
     * Validiert Schrittziele unter Einhaltung minimaler Vorgaben
     * @return true, wenn Ziele sinnvoll zueinander stehen
     */
    fun validateStepGoals(dailyGoal: Int, weeklyGoal: Int, monthlyGoal: Int): Boolean =
        dailyGoal in MIN_DAILY_GOAL..MAX_DAILY_GOAL &&
                weeklyGoal >= dailyGoal * 7 &&
                monthlyGoal >= dailyGoal * 30

    /**
     * Setzt einen Listener für Einstellungsänderungen
     */
    fun setOnSettingsChangeListener(listener: OnSettingsChangeListener?) {
        this.settingsChangeListener = listener
    }

    /**
     * Lädt alle Einstellungen und informiert den Listener über aktuelle Werte
     */
    fun loadAllSettings() {
        try {
            val bmi = calculateBMI()
            if (bmi > 0) {
                settingsChangeListener?.onBMICalculated(bmi)
            }

            settingsChangeListener?.onGoalsUpdated(
                getDailyStepGoal(),
                getWeeklyStepGoal(),
                getMonthlyStepGoal()
            )

            settingsChangeListener?.onUserProfileUpdated(
                getFirstName(),
                getLastName()
            )

            settingsChangeListener?.onWarningsSettingChanged(getWarningsEnabled())
        } catch (e: Exception) {
            // Ausnahme ignorieren, keine Absturz
        }
    }

    /**
     * Prüft, ob alle Gesundheitsdaten vollständig sind
     * @return true, wenn kein Feld leer oder null ist
     */
    fun hasCompleteHealthProfile(): Boolean =
        getFirstName().isNotBlank() &&
                getLastName().isNotBlank() &&
                getAge() > 0 &&
                getWeight() > 0 &&
                getHeight() > 0 &&
                getBloodType().isNotBlank()

    /**
     * Bestimmt die BMI-Kategorie anhand des BMI-Werts
     * @param bmi Body-Mass-Index
     * @return "Untergewicht", "Normalgewicht", "Übergewicht" oder "Adipositas"
     */
    fun getBMICategory(bmi: Double): String = when {
        bmi < 18.5 -> "Untergewicht"
        bmi < 25 -> "Normalgewicht"
        bmi < 30 -> "Übergewicht"
        else -> "Adipositas"
    }
}
