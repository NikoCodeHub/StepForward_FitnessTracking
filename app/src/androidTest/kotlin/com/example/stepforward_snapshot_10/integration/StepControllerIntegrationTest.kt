package com.example.stepforward_snapshot_10.integration

import android.content.Context
import android.content.SharedPreferences
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorManager
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.Observer
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.stepforward_snapshot_10.controller.StepController
import com.example.stepforward_snapshot_10.data.stepData.StepData
import com.example.stepforward_snapshot_10.data.stepData.StepDatabase
import com.example.stepforward_snapshot_10.service.StepManager
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertNotNull
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import org.junit.*
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.MockitoAnnotations
import java.util.*
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

@ExperimentalCoroutinesApi
@RunWith(AndroidJUnit4::class)
class StepControllerIntegrationTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var context: Context
    private lateinit var database: StepDatabase
    private lateinit var stepManager: StepManager
    private lateinit var stepController: StepController

    @Mock private lateinit var sensorManager: SensorManager
    @Mock private lateinit var stepSensor: Sensor
    @Mock private lateinit var sharedPreferences: SharedPreferences
    @Mock private lateinit var editor: SharedPreferences.Editor

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        context = ApplicationProvider.getApplicationContext()

        database = Room.inMemoryDatabaseBuilder(context, StepDatabase::class.java)
            .allowMainThreadQueries().build()

        stepManager = StepManager(context)
        injectTestDatabase(stepManager, database)

        mockSharedPreferences()
        mockSensorManager()

        stepController = StepController(context, stepManager)
        injectSensorManager(stepController, sensorManager)
        injectSharedPreferences(stepController, sharedPreferences)
    }

    @After
    fun tearDown() {
        if (::database.isInitialized) {
            database.close()
        }
    }


    @Test
    fun testStepCountingFlow_integrationWithDatabase() = runBlocking {
        var receivedSteps = 0
        val latch = CountDownLatch(1)

        val listener = object : StepController.OnStepCountListener {
            override fun onStepCountChanged(steps: Int) {
                receivedSteps = steps
                latch.countDown()
            }
        }

        val startResult = stepController.startCounting(listener)
        assertTrue(startResult)
        assertTrue(stepController.isCountingActive())

        simulateSensorEvent(stepController, 1000)
        simulateSensorEvent(stepController, 1100)

        assertTrue(latch.await(2, TimeUnit.SECONDS))

        assertEquals(100, receivedSteps)
        assertEquals(100, stepController.getCurrentStepCount())

        Thread.sleep(500)

        val todayData = stepManager.getTodayStepData()
        val observer = Observer<List<StepData>> { dataList ->
            assertNotNull(dataList)
            assertTrue(dataList.isNotEmpty())
            val total = dataList.sumOf { it.steps }
            assertEquals(100, total)
        }

        todayData.observeForever(observer)
        Thread.sleep(500)
        todayData.removeObserver(observer)
    }

    @Test
    fun testMultipleStepIncrements_databaseConsistency() = runBlocking {
        val stepUpdates = mutableListOf<Int>()
        val latch = CountDownLatch(3)

        val listener = object : StepController.OnStepCountListener {
            override fun onStepCountChanged(steps: Int) {
                stepUpdates.add(steps)
                latch.countDown()
            }
        }

        stepController.startCounting(listener)
        simulateSensorEvent(stepController, 1000)
        simulateSensorEvent(stepController, 1050)
        simulateSensorEvent(stepController, 1125)
        simulateSensorEvent(stepController, 1200)

        assertTrue(latch.await(3, TimeUnit.SECONDS))
        assertTrue(stepUpdates.size >= 3)
        assertEquals(200, stepController.getCurrentStepCount())

        Thread.sleep(500)

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startOfDay = calendar.timeInMillis

        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        val endOfDay = calendar.timeInMillis

        val stepsInDb = stepManager.getTotalStepsForPeriod(startOfDay, endOfDay)
        assertEquals(200, stepsInDb)
    }

    @Test
    fun testDayReset_functionality() {
        runBlocking {
            `when`(sharedPreferences.getString("last_date", "")).thenReturn("2025-06-20")
            `when`(sharedPreferences.getInt("daily_steps", 0)).thenReturn(500)

            val newController = StepController(context, stepManager)
            injectSensorManager(newController, sensorManager)
            injectSharedPreferences(newController, sharedPreferences)

            assertEquals(0, newController.getCurrentStepCount())

            verify(editor).putString("last_date", getCurrentDayKey())
            verify(editor).putInt("daily_steps", 0)
        }
    }

    @Test
    fun testStepController_stopAndRestart() {
        val listener = object : StepController.OnStepCountListener {
            override fun onStepCountChanged(steps: Int) {}
        }

        stepController.startCounting(listener)
        assertTrue(stepController.isCountingActive())

        stepController.stopCounting()
        assertFalse(stepController.isCountingActive())

        val restarted = stepController.startCounting(listener)
        assertTrue(restarted)
        assertTrue(stepController.isCountingActive())
    }

    // Hilfsmethoden

    private fun simulateSensorEvent(controller: StepController, totalSteps: Int) {
        val event = mock(SensorEvent::class.java)

        SensorEvent::class.java.getDeclaredField("sensor").apply {
            isAccessible = true
            set(event, stepSensor)
        }

        SensorEvent::class.java.getDeclaredField("values").apply {
            isAccessible = true
            set(event, floatArrayOf(totalSteps.toFloat()))
        }

        `when`(stepSensor.type).thenReturn(Sensor.TYPE_STEP_COUNTER)
        controller.onSensorChanged(event)
    }

    private fun injectTestDatabase(manager: StepManager, db: StepDatabase) {
        try {
            StepManager::class.java.getDeclaredField("database").apply {
                isAccessible = true
                set(manager, db)
            }
            StepManager::class.java.getDeclaredField("stepDao").apply {
                isAccessible = true
                set(manager, db.stepDao())
            }
        } catch (e: Exception) {
            Assert.fail("Fehler beim Injizieren der Testdatenbank: ${e.message}")
        }
    }

    private fun injectSensorManager(controller: StepController, sensorManager: SensorManager) {
        try {
            StepController::class.java.getDeclaredField("sensorManager").apply {
                isAccessible = true
                set(controller, sensorManager)
            }
        } catch (e: Exception) {
            Assert.fail("Fehler beim Injizieren des SensorManagers: ${e.message}")
        }
    }

    private fun injectSharedPreferences(controller: StepController, prefs: SharedPreferences) {
        try {
            StepController::class.java.getDeclaredField("preferences").apply {
                isAccessible = true
                set(controller, prefs)
            }
        } catch (e: Exception) {
            Assert.fail("Fehler beim Injizieren der SharedPreferences: ${e.message}")
        }
    }

    private fun mockSharedPreferences() {
        `when`(editor.putString(anyString(), anyString())).thenReturn(editor)
        `when`(editor.putInt(anyString(), anyInt())).thenReturn(editor)
        doNothing().`when`(editor).apply()
        `when`(sharedPreferences.edit()).thenReturn(editor)
        `when`(sharedPreferences.getString("last_date", "")).thenReturn(getCurrentDayKey())
        `when`(sharedPreferences.getInt("daily_steps", 0)).thenReturn(0)
        `when`(sharedPreferences.getInt("last_total_steps", 0)).thenReturn(0)
    }

    private fun mockSensorManager() {
        `when`(sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)).thenReturn(stepSensor)
        `when`(sensorManager.registerListener(any(), eq(stepSensor), anyInt())).thenReturn(true)
    }

    private fun getCurrentDayKey(): String {
        val c = Calendar.getInstance()
        return "${c.get(Calendar.YEAR)}-${c.get(Calendar.MONTH) + 1}-${c.get(Calendar.DAY_OF_MONTH)}"
    }
}
