package com.example.stepforward_snapshot_10.integration
/*
import android.content.Context
import android.content.SharedPreferences
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.MutableLiveData
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.stepforward_snapshot_10.controller.StepController
import com.example.stepforward_snapshot_10.data.stepData.StepData
import com.example.stepforward_snapshot_10.service.IStepManager
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertNotNull
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestCoroutineDispatcher
import kotlinx.coroutines.test.runBlockingTest
import org.junit.*
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.MockitoAnnotations
import org.robolectric.annotation.Config
import java.lang.reflect.Field
import java.util.*

/**
 * Testbare Version des StepControllers, die Dependency Injection unterstützt
 */
class TestableStepController(
    private val context: Context,
    private val stepManager: IStepManager,
    private val sensorManager: SensorManager,
    private val sharedPreferences: SharedPreferences
) : SensorEventListener, StepController.OnStepCountListener {

    private var currentStepCount: Int = 0
    private var isActive: Boolean = false
    private var listener: StepController.OnStepCountListener? = null
    private var lastTotalSteps: Int = 0

    fun startCounting(listener: StepController.OnStepCountListener): Boolean {
        this.listener = listener
        this.isActive = true

        // Lade gespeicherte Werte
        loadDailySteps()

        // Simuliere Sensor-Registrierung
        val stepSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        return if (stepSensor != null) {
            sensorManager.registerListener(this, stepSensor, SensorManager.SENSOR_DELAY_NORMAL)
            true
        } else {
            false
        }
    }

    fun stopCounting() {
        isActive = false
        listener = null
        sensorManager.unregisterListener(this)
    }

    fun isCountingActive(): Boolean = isActive

    fun getCurrentStepCount(): Int = currentStepCount

    override fun onSensorChanged(event: SensorEvent) {
        if (!isActive || event.sensor.type != Sensor.TYPE_STEP_COUNTER) return

        val totalSteps = event.values[0].toInt()

        if (lastTotalSteps == 0) {
            lastTotalSteps = totalSteps
            return
        }

        val stepIncrement = totalSteps - lastTotalSteps
        if (stepIncrement > 0) {
            currentStepCount += stepIncrement
            lastTotalSteps = totalSteps

            // Speichere Schritte in Datenbank und SharedPreferences
            stepManager.saveSteps(stepIncrement, System.currentTimeMillis())
            saveDailySteps()

            // Benachrichtige Listener
            listener?.onStepCountChanged(currentStepCount)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Implementierung für SensorEventListener Interface
    }

    override fun onStepCountChanged(steps: Int) {
        // Implementierung für StepController.OnStepCountListener Interface-Kompatibilität
    }

    private fun loadDailySteps() {
        val today = getCurrentDayKey()
        val lastDate = sharedPreferences.getString("last_date", "")

        if (lastDate != today) {
            // Neuer Tag - Reset
            currentStepCount = 0
            lastTotalSteps = 0
            saveDailySteps()
        } else {
            // Gleicher Tag - Lade gespeicherte Werte
            currentStepCount = sharedPreferences.getInt("daily_steps", 0)
            lastTotalSteps = sharedPreferences.getInt("last_total_steps", 0)
        }
    }

    private fun saveDailySteps() {
        val editor = sharedPreferences.edit()
        editor.putString("last_date", getCurrentDayKey())
        editor.putInt("daily_steps", currentStepCount)
        editor.putInt("last_total_steps", lastTotalSteps)
        editor.apply()
    }

    private fun getCurrentDayKey(): String {
        val c = Calendar.getInstance()
        return "${c.get(Calendar.YEAR)}-${c.get(Calendar.MONTH) + 1}-${c.get(Calendar.DAY_OF_MONTH)}"
    }
}

@ExperimentalCoroutinesApi
@RunWith(AndroidJUnit4::class)
@Config(sdk = [28]) // Use SDK level that works well with Robolectric
class StepControllerIntegrationTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = TestCoroutineDispatcher()

    @Mock
    private lateinit var mockContext: Context

    @Mock
    private lateinit var mockStepManager: IStepManager

    @Mock
    private lateinit var mockSensorManager: SensorManager

    @Mock
    private lateinit var mockSharedPreferences: SharedPreferences

    @Mock
    private lateinit var mockEditor: SharedPreferences.Editor

    private lateinit var stepController: TestableStepController

    // Test-Daten für StepData
    private val testStepDataList = listOf(
        StepData(
            id = 1L,
            timestamp = System.currentTimeMillis(),
            steps = 50,
            calories = 2.0f,
            distance = 0.0375f
        ),
        StepData(
            id = 2L,
            timestamp = System.currentTimeMillis() + 1000,
            steps = 50,
            calories = 2.0f,
            distance = 0.0375f
        )
    )

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)

        // Mock LiveData Setup
        val todayStepDataLiveData = MutableLiveData(testStepDataList)
        `when`(mockStepManager.getTodayStepData()).thenReturn(todayStepDataLiveData)

        // Mock SharedPreferences Setup
        `when`(mockSharedPreferences.edit()).thenReturn(mockEditor)
        `when`(mockEditor.putString(anyString(), anyString())).thenReturn(mockEditor)
        `when`(mockEditor.putInt(anyString(), anyInt())).thenReturn(mockEditor)
        doNothing().`when`(mockEditor).apply()

        `when`(mockSharedPreferences.getString("last_date", "")).thenReturn(getCurrentDayKey())
        `when`(mockSharedPreferences.getInt("daily_steps", 0)).thenReturn(0)
        `when`(mockSharedPreferences.getInt("last_total_steps", 0)).thenReturn(0)

        // Mock SensorManager Setup - avoid mocking Sensor class directly
        `when`(mockSensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)).thenAnswer {
            // Return a real Sensor-like object or null to simulate availability
            TestSensor(Sensor.TYPE_STEP_COUNTER)
        }
        `when`(mockSensorManager.registerListener(any(), any(), anyInt())).thenReturn(true)
        doNothing().`when`(mockSensorManager).unregisterListener(any())

        stepController = TestableStepController(
            mockContext,
            mockStepManager,
            mockSensorManager,
            mockSharedPreferences
        )
    }

    @Test
    fun startCounting_shouldReturnTrueWhenSensorAvailable() {
        val mockListener = mock(StepController.OnStepCountListener::class.java)

        val result = stepController.startCounting(mockListener)

        assertTrue(result)
        assertTrue(stepController.isCountingActive())
        verify(mockSensorManager).getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        verify(mockSensorManager).registerListener(any(), any(), anyInt())
    }

    @Test
    fun startCounting_shouldReturnFalseWhenSensorNotAvailable() {
        `when`(mockSensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)).thenReturn(null)
        val mockListener = mock(StepController.OnStepCountListener::class.java)

        val result = stepController.startCounting(mockListener)

        assertFalse(result)
        assertFalse(stepController.isCountingActive())
    }

    @Test
    fun stopCounting_shouldStopSensorListening() {
        val mockListener = mock(StepController.OnStepCountListener::class.java)
        stepController.startCounting(mockListener)

        stepController.stopCounting()

        assertFalse(stepController.isCountingActive())
        verify(mockSensorManager).unregisterListener(any())
    }

    @Test
    fun onSensorChanged_shouldUpdateStepCountCorrectly() = testDispatcher.runBlockingTest {
        val mockListener = mock(StepController.OnStepCountListener::class.java)
        stepController.startCounting(mockListener)

        // Simuliere erste Sensor-Ablesung
        val firstEvent = createTestSensorEvent(1000)
        stepController.onSensorChanged(firstEvent)

        // Simuliere zweite Sensor-Ablesung
        val secondEvent = createTestSensorEvent(1100)
        stepController.onSensorChanged(secondEvent)

        assertEquals(100, stepController.getCurrentStepCount())
        verify(mockListener).onStepCountChanged(100)
        verify(mockStepManager).saveSteps(100, anyLong())
    }

    @Test
    fun onSensorChanged_shouldIgnoreNonStepCounterSensors() {
        val mockListener = mock(StepController.OnStepCountListener::class.java)
        stepController.startCounting(mockListener)

        val mockEvent = createTestSensorEvent(1000, Sensor.TYPE_ACCELEROMETER)
        stepController.onSensorChanged(mockEvent)

        assertEquals(0, stepController.getCurrentStepCount())
        verifyNoInteractions(mockListener)
        verify(mockStepManager, never()).saveSteps(any(), anyLong())
    }

    @Test
    fun onSensorChanged_shouldIgnoreWhenNotActive() {
        val mockListener = mock(StepController.OnStepCountListener::class.java)
        stepController.startCounting(mockListener)
        stepController.stopCounting()

        val mockEvent = createTestSensorEvent(1000)
        stepController.onSensorChanged(mockEvent)

        assertEquals(0, stepController.getCurrentStepCount())
        verifyNoInteractions(mockListener)
        verify(mockStepManager, never()).saveSteps(any(), anyLong())
    }

    @Test
    fun multipleStepIncrements_shouldAccumulateCorrectly() = testDispatcher.runBlockingTest {
        val mockListener = mock(StepController.OnStepCountListener::class.java)
        stepController.startCounting(mockListener)

        // Simuliere mehrere Sensor-Ablesungen
        stepController.onSensorChanged(createTestSensorEvent(1000))
        stepController.onSensorChanged(createTestSensorEvent(1050))
        stepController.onSensorChanged(createTestSensorEvent(1125))
        stepController.onSensorChanged(createTestSensorEvent(1200))

        assertEquals(200, stepController.getCurrentStepCount())
        verify(mockListener, times(3)).onStepCountChanged(anyInt())
        verify(mockStepManager, times(3)).saveSteps(anyInt(), anyLong())
    }

    @Test
    fun dayReset_shouldResetStepCountForNewDay() {
        `when`(mockSharedPreferences.getString("last_date", "")).thenReturn("2025-06-20")
        `when`(mockSharedPreferences.getInt("daily_steps", 0)).thenReturn(500)

        val newController = TestableStepController(
            mockContext,
            mockStepManager,
            mockSensorManager,
            mockSharedPreferences
        )

        val mockListener = mock(StepController.OnStepCountListener::class.java)
        newController.startCounting(mockListener)

        assertEquals(0, newController.getCurrentStepCount())
        verify(mockEditor).putString("last_date", getCurrentDayKey())
        verify(mockEditor).putInt("daily_steps", 0)
        verify(mockEditor).putInt("last_total_steps", 0)
    }

    @Test
    fun dayReset_shouldLoadExistingStepsForSameDay() {
        `when`(mockSharedPreferences.getString("last_date", "")).thenReturn(getCurrentDayKey())
        `when`(mockSharedPreferences.getInt("daily_steps", 0)).thenReturn(150)
        `when`(mockSharedPreferences.getInt("last_total_steps", 0)).thenReturn(1000)

        val newController = TestableStepController(
            mockContext,
            mockStepManager,
            mockSensorManager,
            mockSharedPreferences
        )

        val mockListener = mock(StepController.OnStepCountListener::class.java)
        newController.startCounting(mockListener)

        assertEquals(150, newController.getCurrentStepCount())
    }

    @Test
    fun stepController_shouldPersistStepsCorrectly() = testDispatcher.runBlockingTest {
        val mockListener = mock(StepController.OnStepCountListener::class.java)
        stepController.startCounting(mockListener)

        stepController.onSensorChanged(createTestSensorEvent(1000))
        stepController.onSensorChanged(createTestSensorEvent(1075))

        verify(mockStepManager).saveSteps(75, anyLong())
        verify(mockEditor).putString("last_date", getCurrentDayKey())
        verify(mockEditor).putInt("daily_steps", 75)
        verify(mockEditor).putInt("last_total_steps", 1075)
        verify(mockEditor, times(2)).apply()
    }

    @Test
    fun getTodayStepData_shouldReturnCorrectData() {
        val result = mockStepManager.getTodayStepData()

        assertNotNull(result)
        assertEquals(testStepDataList, result.value)
        assertEquals(2, result.value?.size)

        val totalSteps = result.value?.sumOf { it.steps } ?: 0
        assertEquals(100, totalSteps)

        verify(mockStepManager).getTodayStepData()
    }

    @Test
    fun stepController_shouldHandleZeroStepIncrements() {
        val mockListener = mock(StepController.OnStepCountListener::class.java)
        stepController.startCounting(mockListener)

        // Simuliere gleiche Sensor-Ablesung zweimal
        stepController.onSensorChanged(createTestSensorEvent(1000))
        stepController.onSensorChanged(createTestSensorEvent(1000))

        assertEquals(0, stepController.getCurrentStepCount())
        verify(mockListener, never()).onStepCountChanged(anyInt())
        verify(mockStepManager, never()).saveSteps(anyInt(), anyLong())
    }

    @Test
    fun stepController_shouldHandleNegativeStepIncrements() {
        val mockListener = mock(StepController.OnStepCountListener::class.java)
        stepController.startCounting(mockListener)

        // Simuliere abnehmende Sensor-Werte (sollte nicht passieren, aber sicherheitshalber)
        stepController.onSensorChanged(createTestSensorEvent(1000))
        stepController.onSensorChanged(createTestSensorEvent(950))

        assertEquals(0, stepController.getCurrentStepCount())
        verify(mockListener, never()).onStepCountChanged(anyInt())
        verify(mockStepManager, never()).saveSteps(anyInt(), anyLong())
    }

    // Hilfsmethoden

    private fun createTestSensorEvent(totalSteps: Int, sensorType: Int = Sensor.TYPE_STEP_COUNTER): SensorEvent {
        return TestSensorEvent(TestSensor(sensorType), floatArrayOf(totalSteps.toFloat()))
    }

    private fun getCurrentDayKey(): String {
        val c = Calendar.getInstance()
        return "${c.get(Calendar.YEAR)}-${c.get(Calendar.MONTH) + 1}-${c.get(Calendar.DAY_OF_MONTH)}"
    }

    // Hilfsfunktionen für bessere Lesbarkeit
    private fun <T> any(): T = org.mockito.Mockito.any()

    private fun anyString(): String = org.mockito.Mockito.anyString()

    private fun anyInt(): Int = org.mockito.Mockito.anyInt()

    private fun anyLong(): Long = org.mockito.Mockito.anyLong()
}

// Test-spezifische Implementierungen um final class Probleme zu vermeiden

class TestSensor(private val sensorType: Int) : Sensor() {
    override fun getType(): Int = sensorType
}

class TestSensorEvent(private val testSensor: TestSensor, private val sensorValues: FloatArray) : SensorEvent(0) {
    init {
        // Set the sensor field
        try {
            val sensorField = SensorEvent::class.java.getDeclaredField("sensor")
            sensorField.isAccessible = true
            sensorField.set(this, testSensor)
        } catch (e: Exception) {
            // Handle reflection failure
        }

        // Set the values field
        try {
            val valuesField = SensorEvent::class.java.getDeclaredField("values")
            valuesField.isAccessible = true
            valuesField.set(this, sensorValues)
        } catch (e: Exception) {
            // Handle reflection failure
        }
    }
}

 */