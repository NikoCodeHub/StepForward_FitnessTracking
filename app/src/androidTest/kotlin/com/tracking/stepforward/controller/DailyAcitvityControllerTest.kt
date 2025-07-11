package com.tracking.stepforward.controller

import android.content.Context
import android.content.SharedPreferences
import android.hardware.SensorManager
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.tracking.stepforward.service.IActivityTrackingManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestCoroutineDispatcher
import kotlinx.coroutines.test.runBlockingTest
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

@ExperimentalCoroutinesApi
@RunWith(MockitoJUnitRunner::class)
class DailyActivityControllerTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = TestCoroutineDispatcher()

    @Mock
    private lateinit var mockContext: Context

    @Mock
    private lateinit var mockStepManager: IActivityTrackingManager

    @Mock
    private lateinit var mockSensorManager: SensorManager

    @Mock
    private lateinit var mockSharedPreferences: SharedPreferences

    @Mock
    private lateinit var mockEditor: SharedPreferences.Editor

    @Mock
    private lateinit var stepCountListener: TestableDailyActivityController.OnStepCountListener

    private lateinit var controller: TestableDailyActivityController

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)

        // Konfiguriere SharedPreferences-Editor-Mock für Kettenaufrufe
        `when`(mockSharedPreferences.edit()).thenReturn(mockEditor)
        `when`(mockEditor.putString(anyString(), anyString())).thenReturn(mockEditor)
        `when`(mockEditor.putInt(anyString(), anyInt())).thenReturn(mockEditor)

        controller = TestableDailyActivityController(
            mockContext,
            mockStepManager,
            mockSensorManager,
            mockSharedPreferences
        )
    }

    @Test
    fun hasStepSensor_shouldReturnTrue_whenSensorExists() {
        // Arrange: Sensor verfügbar
        controller.setSensorAvailable(true)

        // Act
        val result = controller.hasStepSensor()

        // Assert
        assertTrue(result)
    }

    @Test
    fun hasStepSensor_shouldReturnFalse_whenSensorDoesNotExist() {
        // Arrange: Sensor nicht verfügbar
        controller.setSensorAvailable(false)

        // Act
        val result = controller.hasStepSensor()

        // Assert
        assertFalse(result)
    }

    @Test
    fun startCounting_shouldReturnTrue_whenSensorExists() {
        // Arrange: Sensor verfügbar und bereits gezählte Schritte gesetzt
        controller.setSensorAvailable(true)
        controller.setDailySteps(100)

        // Act
        val result = controller.startCounting(stepCountListener)

        // Assert: Zählung startet, Listener erhält aktuellen Stand
        assertTrue(result)
        assertTrue(controller.isCountingActive())
        verify(stepCountListener).onStepCountChanged(100)
    }

    @Test
    fun startCounting_shouldReturnFalse_whenSensorDoesNotExist() {
        // Arrange: Sensor nicht verfügbar
        controller.setSensorAvailable(false)

        // Act
        val result = controller.startCounting(stepCountListener)

        // Assert: Keine Aktivierung ohne Sensor
        assertFalse(result)
        assertFalse(controller.isCountingActive())
    }

    @Test
    fun stopCounting_shouldSetInactive_whenActive() {
        // Arrange: Zählung aktiv
        controller.setSensorAvailable(true)
        controller.startCounting(stepCountListener)

        // Act
        controller.stopCounting()

        // Assert: Aktivstatus zurückgesetzt
        assertFalse(controller.isCountingActive())
    }

    @Test
    fun stopCounting_shouldDoNothing_whenNotActive() {
        // Act
        controller.stopCounting()

        // Assert: Weiter inaktiv
        assertFalse(controller.isCountingActive())
    }

    @Test
    fun getCurrentDayKey_shouldReturnCorrectFormat() {
        // Act
        val result = controller.getCurrentDayKey()

        // Assert: Format "YYYY-M-D" für heutigen Tag
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val expected = "$year-$month-$day"

        assertEquals(expected, result)
    }

    // Hilfsmethoden für Mockito
    private fun <T> any(): T = org.mockito.Mockito.any()
}

/**
 * Testable-Version des DailyActivityController ohne Android- und Sensor-Abhängigkeiten.
 *
 * Erlaubt kontrolliertes Simulieren von Sensordaten und Persistenz via SharedPreferences.
 */
class TestableDailyActivityController(
    private val context: Context,
    private val stepManager: IActivityTrackingManager,
    private val sensorManager: SensorManager,
    private val preferences: SharedPreferences
) {

    private var stepCountListener: OnStepCountListener? = null
    private var dailySteps = 0
    private var lastTotalSteps = 0
    private var isActive = false
    private var sensorAvailable = true

    interface OnStepCountListener {
        fun onStepCountChanged(steps: Int)
    }

    init {
        loadSavedSteps()
    }

    /**
     * Lädt gespeicherte Schritte und Datum aus SharedPreferences.
     * Setzt den Zähler zurück, wenn das gespeicherte Datum nicht dem heutigen entspricht.
     */
    fun loadSavedSteps() {
        val today = getCurrentDayKey()
        val savedDate = preferences.getString("last_date", "") ?: ""

        if (savedDate != today) {
            preferences.edit()
                .putString("last_date", today)
                .putInt("daily_steps", 0)
                .apply()
            dailySteps = 0
        } else {
            dailySteps = preferences.getInt("daily_steps", 0)
        }

        lastTotalSteps = preferences.getInt("last_total_steps", 0)
    }

    /**
     * Speichert die aktuellen Tages- und Gesamtzähler in SharedPreferences.
     */
    private fun saveCurrentSteps(totalSteps: Int) {
        preferences.edit()
            .putInt("daily_steps", dailySteps)
            .putInt("last_total_steps", totalSteps)
            .apply()
    }

    /**
     * Ermittelt den heutigen Tag im Format "YYYY-M-D".
     */
    fun getCurrentDayKey(): String {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        return "$year-$month-$day"
    }

    /**
     * Prüft, ob ein Schrittsensor vorhanden ist (steuerbar für Tests).
     */
    fun hasStepSensor(): Boolean = sensorAvailable

    /**
     * Startet die Schrittzählung, benachrichtigt Listener mit aktuellem Wert.
     *
     * @return true, wenn Sensor vorhanden und Zählung aktiviert, sonst false
     */
    fun startCounting(listener: OnStepCountListener): Boolean {
        if (!hasStepSensor()) return false

        stepCountListener = listener
        isActive = true
        stepCountListener?.onStepCountChanged(dailySteps)
        return true
    }

    /**
     * Stoppt die Schrittzählung, sofern aktiv.
     */
    fun stopCounting() {
        if (isActive) isActive = false
    }

    /**
     * Gibt die aktuell gezählten Schritte des Tages zurück.
     */
    fun getCurrentStepCount(): Int = dailySteps

    /**
     * Setzt die täglichen Schritte auf 0 und notifiziert den Listener.
     */
    fun resetSteps() {
        dailySteps = 0
        saveCurrentSteps(lastTotalSteps)
        stepCountListener?.onStepCountChanged(dailySteps)
    }

    /**
     * Gibt zurück, ob die Zählung momentan aktiv ist.
     */
    fun isCountingActive(): Boolean = isActive

    /**
     * Verarbeitet neue Sensordaten (totaler Schrittzähler) ohne echte SensorEvents.
     * Berechnet Differenz zur letzten Gesamtzahl, passt dailySteps an,
     * speichert und benachrichtigt Listener.
     */
    fun processSensorData(currentTotalSteps: Int) {
        if (lastTotalSteps == 0) {
            lastTotalSteps = currentTotalSteps
            saveCurrentSteps(currentTotalSteps)
            stepCountListener?.onStepCountChanged(dailySteps)
            return
        }

        if (currentTotalSteps >= lastTotalSteps) {
            val newSteps = currentTotalSteps - lastTotalSteps
            if (newSteps > 0) {
                dailySteps += newSteps
                lastTotalSteps = currentTotalSteps

                saveCurrentSteps(currentTotalSteps)
                stepManager.saveSteps(newSteps)
                stepCountListener?.onStepCountChanged(dailySteps)
            }
        } else {
            // Zähler zurückgesetzt (z.B. Gerät neustart), tägliche Schritte bleiben
            lastTotalSteps = currentTotalSteps
            saveCurrentSteps(currentTotalSteps)
            stepCountListener?.onStepCountChanged(dailySteps)
        }
    }

    // Test-Hilfsmethoden zum Setzen interner Zustände
    fun setDailySteps(steps: Int) { dailySteps = steps }
    fun setLastTotalSteps(steps: Int) { lastTotalSteps = steps }
    fun getLastTotalSteps(): Int = lastTotalSteps
    fun setSensorAvailable(available: Boolean) { sensorAvailable = available }
}
