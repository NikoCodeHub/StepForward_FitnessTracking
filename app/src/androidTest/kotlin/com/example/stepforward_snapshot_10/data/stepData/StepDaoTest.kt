package com.example.stepforward_snapshot_10.data.stepData

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.Observer
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

@ExperimentalCoroutinesApi
@RunWith(AndroidJUnit4::class)
class StepDaoTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var stepDao: StepDao
    private lateinit var database: StepDatabase

    @Before
    fun createDb() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            StepDatabase::class.java
        ).allowMainThreadQueries().build()
        stepDao = database.stepDao()
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        database.close()
    }

    @Test
    fun insertStepDataAndGetAll() = runTest {
        // Given
        val currentTime = System.currentTimeMillis()
        val stepData1 = StepData(
            id = 0,
            steps = 1000,
            distance = 0.8f,
            calories = 45.5f,
            timestamp = currentTime
        )
        val stepData2 = StepData(
            id = 0,
            steps = 2000,
            distance = 1.6f,
            calories = 91.0f,
            timestamp = currentTime + 3600000 // 1 hour later
        )

        // When
        val id1 = stepDao.insertStepData(stepData1)
        val id2 = stepDao.insertStepData(stepData2)

        // Then
        assertTrue(id1 > 0)
        assertTrue(id2 > 0)
        assertNotEquals(id1, id2)

        val latch = CountDownLatch(1)
        var allStepData: List<StepData>? = null

        val observer = Observer<List<StepData>> { data ->
            allStepData = data
            latch.countDown()
        }

        stepDao.getAllStepData().observeForever(observer)
        latch.await(2, TimeUnit.SECONDS)

        assertNotNull(allStepData)
        assertEquals(2, allStepData?.size)
        // Should be ordered by timestamp DESC, so newer entry first
        assertEquals(2000, allStepData?.get(0)?.steps)
        assertEquals(1000, allStepData?.get(1)?.steps)

        stepDao.getAllStepData().removeObserver(observer)
    }

    @Test
    fun getStepDataForSpecificDay() = runTest {
        // Given
        val baseTime = System.currentTimeMillis()
        val startOfDay = baseTime - (baseTime % 86400000) // Start of current day
        val endOfDay = startOfDay + 86400000 // End of current day

        val todayData = StepData(1, startOfDay + 3600000, 2000, 68.0f, 1500f)
        val yesterdayData = StepData(2, startOfDay - 3600000, 4000, 90.0f, 2000f)
        val tomorrowData = StepData(3, endOfDay + 3600000, 3000, 45.0f, 1000f)

        stepDao.insertStepData(todayData)
        stepDao.insertStepData(yesterdayData)
        stepDao.insertStepData(tomorrowData)

        // When & Then
        val latch = CountDownLatch(1)
        var dayStepData: List<StepData>? = null

        val observer = Observer<List<StepData>> { data ->
            dayStepData = data
            latch.countDown()
        }

        stepDao.getStepDataForDay(startOfDay, endOfDay).observeForever(observer)
        latch.await(2, TimeUnit.SECONDS)

        assertNotNull(dayStepData)
        assertEquals(1, dayStepData?.size)
        assertEquals(2000, dayStepData?.get(0)?.steps)

        stepDao.getStepDataForDay(startOfDay, endOfDay).removeObserver(observer)
    }

    @Test
    fun getTotalStepsForPeriod() = runTest {
        // Given
        val startTime = System.currentTimeMillis()
        val endTime = startTime + 3600000

        val stepData1 = StepData(1, startTime + 1000, 4000, 22.5f, 500f)
        val stepData2 = StepData(2, startTime + 2000, 6000, 33.75f,750f )
        val stepData3 = StepData(3, endTime + 1000, 8000, 45.0f, 1000f )

        stepDao.insertStepData(stepData1)
        stepDao.insertStepData(stepData2)
        stepDao.insertStepData(stepData3)

        // When
        val totalSteps = stepDao.getTotalStepsForPeriod(startTime, endTime)

        // Then
        assertEquals(10000, totalSteps) // 4000 + 6000, excluding the third entry
    }

    @Test
    fun getTotalDistanceForPeriod() = runTest {
        // Given
        val startTime = System.currentTimeMillis()
        val endTime = startTime + 3600000

        val stepData1 = StepData(1, startTime + 1000, 8000, 45.0f, 750f)
        val stepData2 = StepData(2, startTime + 2000, 12000, 67.5f, 1000f)

        stepDao.insertStepData(stepData1)
        stepDao.insertStepData(stepData2)

        // When
        val totalDistance = stepDao.getTotalDistanceForPeriod(startTime, endTime)

        // Then
        assertEquals(1750f, totalDistance ?: 0f, 0.1f) // 0.8 + 1.2
    }

    @Test
    fun getTotalCaloriesForPeriod() = runTest {
        // Given
        val startTime = System.currentTimeMillis()
        val endTime = startTime + 3600000

        val stepData1 = StepData(1, startTime + 1000, 8000, 45.0f, 1000f )
        val stepData2 = StepData(2, startTime + 2000, 12000, 67.5f, 1500f)

        stepDao.insertStepData(stepData1)
        stepDao.insertStepData(stepData2)

        // When
        val totalCalories = stepDao.getTotalCaloriesForPeriod(startTime, endTime)

        // Then
        assertEquals(112.5f, totalCalories ?: 0f, 0.1f) // 45.0 + 67.5
    }

    @Test
    fun getTotalsForEmptyPeriod() = runTest {
        // Given - no data inserted
        val startTime = System.currentTimeMillis()
        val endTime = startTime + 3600000

        // When
        val totalSteps = stepDao.getTotalStepsForPeriod(startTime, endTime)
        val totalDistance = stepDao.getTotalDistanceForPeriod(startTime, endTime)
        val totalCalories = stepDao.getTotalCaloriesForPeriod(startTime, endTime)

        // Then
        assertNull(totalSteps)
        assertNull(totalDistance)
        assertNull(totalCalories)
    }

    @Test
    fun insertMultipleStepDataAndVerifyOrdering() = runTest {
        // Given
        val baseTime = System.currentTimeMillis()
        val stepDataList = listOf(
            StepData(1, baseTime, 8000, 45.0f,  1000f),
            StepData(2, baseTime + 1000, 12000, 67.5f, 1500f),
            StepData(3, baseTime + 2000, 16000, 90.0f,2000f )
        )

        // When
        stepDataList.forEach { stepDao.insertStepData(it) }

        // Then
        val latch = CountDownLatch(1)
        var allStepData: List<StepData>? = null

        val observer = Observer<List<StepData>> { data ->
            allStepData = data
            latch.countDown()
        }

        stepDao.getAllStepData().observeForever(observer)
        latch.await(2, TimeUnit.SECONDS)

        assertNotNull(allStepData)
        assertEquals(3, allStepData?.size)

        // Should be ordered by timestamp DESC (newest first)
        assertEquals(16000, allStepData?.get(0)?.steps)
        assertEquals(12000, allStepData?.get(1)?.steps)
        assertEquals(8000, allStepData?.get(2)?.steps)

        stepDao.getAllStepData().removeObserver(observer)
    }
}