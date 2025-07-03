package com.example.stepforward_snapshot_10.service

import android.content.Context
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.stepforward_snapshot_10.data.dailyActivity.DailyActivityRecord
import com.example.stepforward_snapshot_10.data.dailyActivity.DailyActivityDao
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

/**
 * Testable Version des StepManagers, die Dependency Injection unterstützt
 */
class TestableStepManager(
    private val context: Context,
    private val dailyActivityDao: DailyActivityDao
) {

    private val TAG = "StepManager"

    suspend fun saveSteps(steps: Int, timestamp: Long = System.currentTimeMillis()) {
        if (steps <= 0) return

        val calories = steps * 0.04f
        val distance = steps * 0.75f / 1000f

        val dailyActivityRecord = DailyActivityRecord(
            id = 0,
            timestamp = System.currentTimeMillis(),
            steps = steps,
            calories = calories,
            distance = distance
        )

        try {
            dailyActivityDao.insertStepData(dailyActivityRecord)
            println("Schritte in DB gespeichert: $steps")
        } catch (e: Exception) {
            println("Fehler beim Speichern der Schritte: ${e.message}")
        }
    }

    fun getTodayStepData(): LiveData<List<DailyActivityRecord>> {
        val calendar = Calendar.getInstance()

        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfDay = calendar.timeInMillis

        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        val endOfDay = calendar.timeInMillis

        return dailyActivityDao.getStepDataForDay(startOfDay, endOfDay)
    }

    suspend fun getTotalStepsForPeriod(startTime: Long, endTime: Long): Int {
        return dailyActivityDao.getTotalStepsForPeriod(startTime, endTime) ?: 0
    }

    suspend fun getTotalDistanceForPeriod(startTime: Long, endTime: Long): Float {
        return dailyActivityDao.getTotalDistanceForPeriod(startTime, endTime) ?: 0f
    }

    suspend fun getTotalCaloriesForPeriod(startTime: Long, endTime: Long): Float {
        return dailyActivityDao.getTotalCaloriesForPeriod(startTime, endTime) ?: 0f
    }
}

@ExperimentalCoroutinesApi
@RunWith(MockitoJUnitRunner::class)
class ActivityTrackingManagerTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = TestCoroutineDispatcher()

    @Mock
    private lateinit var mockContext: Context

    @Mock
    private lateinit var mockDailyActivityDao: DailyActivityDao

    private lateinit var stepManager: TestableStepManager

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        stepManager = TestableStepManager(mockContext, mockDailyActivityDao)
    }

    @Test
    fun saveSteps_shouldNotSave_whenStepsAreZeroOrNegative() = runBlockingTest {
        // Test mit 0 Schritten
        stepManager.saveSteps(0, System.currentTimeMillis())

        // Test mit negativen Schritten
        stepManager.saveSteps(-5, System.currentTimeMillis())

        // Verifizieren, dass insertStepData nie aufgerufen wurde
        verify(mockDailyActivityDao, never()).insertStepData(any())
    }

    @Test
    fun saveSteps_shouldHandleDatabaseExceptionGracefully() = runBlockingTest {
        val steps = 1000
        val timestamp = System.currentTimeMillis()

        `when`(mockDailyActivityDao.insertStepData(any())).thenThrow(RuntimeException("Database error"))

        // Sollte keine Exception werfen
        stepManager.saveSteps(steps, timestamp)

        verify(mockDailyActivityDao).insertStepData(any())
    }

    @Test
    fun getTodayStepData_shouldReturnLiveDataFromDAOWithCorrectTimeRange() {
        val mockLiveData = MutableLiveData<List<DailyActivityRecord>>()
        val testData = listOf(
            DailyActivityRecord(
                id = 1,
                timestamp = System.currentTimeMillis(),
                steps = 1000,
                calories = 40f,
                distance = 0.75f
            )
        )
        mockLiveData.value = testData

        `when`(mockDailyActivityDao.getStepDataForDay(anyLong(), anyLong())).thenReturn(mockLiveData)

        val result = stepManager.getTodayStepData()

        assertNotNull(result)
        assertEquals(testData, result.value)

        // Verifizieren, dass DAO mit korrekten Zeitstempeln aufgerufen wurde
        val captor = argumentCaptor<Long>()
        verify(mockDailyActivityDao).getStepDataForDay(captor.capture(), captor.capture())

        val startTime = captor.allValues[0]
        val endTime = captor.allValues[1]

        // Überprüfen, dass die Zeiten für den heutigen Tag korrekt sind
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = startTime
        assertEquals(0, calendar.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, calendar.get(Calendar.MINUTE))
        assertEquals(0, calendar.get(Calendar.SECOND))

        calendar.timeInMillis = endTime
        assertEquals(23, calendar.get(Calendar.HOUR_OF_DAY))
        assertEquals(59, calendar.get(Calendar.MINUTE))
        assertEquals(59, calendar.get(Calendar.SECOND))
    }

    @Test
    fun getTotalStepsForPeriod_shouldReturnTotalStepsFromDAO() = runBlockingTest {
        val startTime = System.currentTimeMillis() - 86400000L // 24 Stunden zurück
        val endTime = System.currentTimeMillis()
        val expectedSteps = 5000

        `when`(mockDailyActivityDao.getTotalStepsForPeriod(startTime, endTime)).thenReturn(expectedSteps)

        val result = stepManager.getTotalStepsForPeriod(startTime, endTime)

        assertEquals(expectedSteps, result)
        verify(mockDailyActivityDao).getTotalStepsForPeriod(startTime, endTime)
    }

    @Test
    fun getTotalStepsForPeriod_shouldReturnZero_whenDAOReturnsNull() = runBlockingTest {
        val startTime = System.currentTimeMillis() - 86400000L
        val endTime = System.currentTimeMillis()

        `when`(mockDailyActivityDao.getTotalStepsForPeriod(startTime, endTime)).thenReturn(null)

        val result = stepManager.getTotalStepsForPeriod(startTime, endTime)

        assertEquals(0, result)
    }

    @Test
    fun getTotalDistanceForPeriod_shouldReturnTotalDistanceFromDAO() = runBlockingTest {
        val startTime = System.currentTimeMillis() - 86400000L
        val endTime = System.currentTimeMillis()
        val expectedDistance = 3.75f

        `when`(mockDailyActivityDao.getTotalDistanceForPeriod(startTime, endTime)).thenReturn(expectedDistance)

        val result = stepManager.getTotalDistanceForPeriod(startTime, endTime)

        assertEquals(expectedDistance, result, 0.01f)
        verify(mockDailyActivityDao).getTotalDistanceForPeriod(startTime, endTime)
    }

    @Test
    fun getTotalDistanceForPeriod_shouldReturnZero_whenDAOReturnsNull() = runBlockingTest {
        val startTime = System.currentTimeMillis() - 86400000L
        val endTime = System.currentTimeMillis()

        `when`(mockDailyActivityDao.getTotalDistanceForPeriod(startTime, endTime)).thenReturn(null)

        val result = stepManager.getTotalDistanceForPeriod(startTime, endTime)

        assertEquals(0f, result, 0.01f)
    }


    @Test
    fun getTotalCaloriesForPeriod_shouldReturnZero_whenDAOReturnsNull() = runBlockingTest {
        val startTime = System.currentTimeMillis() - 86400000L
        val endTime = System.currentTimeMillis()

        `when`(mockDailyActivityDao.getTotalCaloriesForPeriod(startTime, endTime)).thenReturn(null)

        val result = stepManager.getTotalCaloriesForPeriod(startTime, endTime)

        assertEquals(0f, result, 0.01f)
    }

    // Hilfsfunktionen für bessere Lesbarkeit
    private inline fun <reified T : Any> argumentCaptor(): org.mockito.ArgumentCaptor<T> =
        org.mockito.ArgumentCaptor.forClass(T::class.java)

    private fun <T> any(): T = org.mockito.Mockito.any()
}