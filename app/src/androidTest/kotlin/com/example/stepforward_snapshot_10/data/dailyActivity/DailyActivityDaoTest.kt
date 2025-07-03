package com.example.stepforward_snapshot_10.data.dailyActivity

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
class DailyActivityDaoTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var dailyActivityDao: DailyActivityDao
    private lateinit var database: DailyActivityDatabase

    @Before
    fun createDb() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            DailyActivityDatabase::class.java
        ).allowMainThreadQueries().build()
        dailyActivityDao = database.stepDao()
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
        val dailyActivityRecord1 = DailyActivityRecord(
            id = 0,
            steps = 1000,
            distance = 0.8f,
            calories = 45.5f,
            timestamp = currentTime
        )
        val dailyActivityRecord2 = DailyActivityRecord(
            id = 0,
            steps = 2000,
            distance = 1.6f,
            calories = 91.0f,
            timestamp = currentTime + 3600000 // 1 hour later
        )

        // When
        val id1 = dailyActivityDao.insertStepData(dailyActivityRecord1)
        val id2 = dailyActivityDao.insertStepData(dailyActivityRecord2)

        // Then
        assertTrue(id1 > 0)
        assertTrue(id2 > 0)
        assertNotEquals(id1, id2)

        val latch = CountDownLatch(1)
        var allStepData: List<DailyActivityRecord>? = null

        val observer = Observer<List<DailyActivityRecord>> { data ->
            allStepData = data
            latch.countDown()
        }

        dailyActivityDao.getAllStepData().observeForever(observer)
        latch.await(2, TimeUnit.SECONDS)

        assertNotNull(allStepData)
        assertEquals(2, allStepData?.size)
        // Should be ordered by timestamp DESC, so newer entry first
        assertEquals(2000, allStepData?.get(0)?.steps)
        assertEquals(1000, allStepData?.get(1)?.steps)

        dailyActivityDao.getAllStepData().removeObserver(observer)
    }

    @Test
    fun getStepDataForSpecificDay() = runTest {
        // Given
        val baseTime = System.currentTimeMillis()
        val startOfDay = baseTime - (baseTime % 86400000) // Start of current day
        val endOfDay = startOfDay + 86400000 // End of current day

        val todayData = DailyActivityRecord(1, startOfDay + 3600000, 2000, 68.0f, 1500f)
        val yesterdayData = DailyActivityRecord(2, startOfDay - 3600000, 4000, 90.0f, 2000f)
        val tomorrowData = DailyActivityRecord(3, endOfDay + 3600000, 3000, 45.0f, 1000f)

        dailyActivityDao.insertStepData(todayData)
        dailyActivityDao.insertStepData(yesterdayData)
        dailyActivityDao.insertStepData(tomorrowData)

        // When & Then
        val latch = CountDownLatch(1)
        var dayStepData: List<DailyActivityRecord>? = null

        val observer = Observer<List<DailyActivityRecord>> { data ->
            dayStepData = data
            latch.countDown()
        }

        dailyActivityDao.getStepDataForDay(startOfDay, endOfDay).observeForever(observer)
        latch.await(2, TimeUnit.SECONDS)

        assertNotNull(dayStepData)
        assertEquals(1, dayStepData?.size)
        assertEquals(2000, dayStepData?.get(0)?.steps)

        dailyActivityDao.getStepDataForDay(startOfDay, endOfDay).removeObserver(observer)
    }

    @Test
    fun getTotalStepsForPeriod() = runTest {
        // Given
        val startTime = System.currentTimeMillis()
        val endTime = startTime + 3600000

        val dailyActivityRecord1 = DailyActivityRecord(1, startTime + 1000, 4000, 22.5f, 500f)
        val dailyActivityRecord2 = DailyActivityRecord(2, startTime + 2000, 6000, 33.75f,750f )
        val dailyActivityRecord3 = DailyActivityRecord(3, endTime + 1000, 8000, 45.0f, 1000f )

        dailyActivityDao.insertStepData(dailyActivityRecord1)
        dailyActivityDao.insertStepData(dailyActivityRecord2)
        dailyActivityDao.insertStepData(dailyActivityRecord3)

        // When
        val totalSteps = dailyActivityDao.getTotalStepsForPeriod(startTime, endTime)

        // Then
        assertEquals(10000, totalSteps) // 4000 + 6000, excluding the third entry
    }

    @Test
    fun getTotalDistanceForPeriod() = runTest {
        // Given
        val startTime = System.currentTimeMillis()
        val endTime = startTime + 3600000

        val dailyActivityRecord1 = DailyActivityRecord(1, startTime + 1000, 8000, 45.0f, 750f)
        val dailyActivityRecord2 = DailyActivityRecord(2, startTime + 2000, 12000, 67.5f, 1000f)

        dailyActivityDao.insertStepData(dailyActivityRecord1)
        dailyActivityDao.insertStepData(dailyActivityRecord2)

        // When
        val totalDistance = dailyActivityDao.getTotalDistanceForPeriod(startTime, endTime)

        // Then
        assertEquals(1750f, totalDistance ?: 0f, 0.1f) // 0.8 + 1.2
    }

    @Test
    fun getTotalCaloriesForPeriod() = runTest {
        // Given
        val startTime = System.currentTimeMillis()
        val endTime = startTime + 3600000

        val dailyActivityRecord1 = DailyActivityRecord(1, startTime + 1000, 8000, 45.0f, 1000f )
        val dailyActivityRecord2 = DailyActivityRecord(2, startTime + 2000, 12000, 67.5f, 1500f)

        dailyActivityDao.insertStepData(dailyActivityRecord1)
        dailyActivityDao.insertStepData(dailyActivityRecord2)

        // When
        val totalCalories = dailyActivityDao.getTotalCaloriesForPeriod(startTime, endTime)

        // Then
        assertEquals(112.5f, totalCalories ?: 0f, 0.1f) // 45.0 + 67.5
    }

    @Test
    fun getTotalsForEmptyPeriod() = runTest {
        // Given - no data inserted
        val startTime = System.currentTimeMillis()
        val endTime = startTime + 3600000

        // When
        val totalSteps = dailyActivityDao.getTotalStepsForPeriod(startTime, endTime)
        val totalDistance = dailyActivityDao.getTotalDistanceForPeriod(startTime, endTime)
        val totalCalories = dailyActivityDao.getTotalCaloriesForPeriod(startTime, endTime)

        // Then
        assertNull(totalSteps)
        assertNull(totalDistance)
        assertNull(totalCalories)
    }

    @Test
    fun insertMultipleStepDataAndVerifyOrdering() = runTest {
        // Given
        val baseTime = System.currentTimeMillis()
        val dailyActivityRecordLists = listOf(
            DailyActivityRecord(1, baseTime, 8000, 45.0f,  1000f),
            DailyActivityRecord(2, baseTime + 1000, 12000, 67.5f, 1500f),
            DailyActivityRecord(3, baseTime + 2000, 16000, 90.0f,2000f )
        )

        // When
        dailyActivityRecordLists.forEach { dailyActivityDao.insertStepData(it) }

        // Then
        val latch = CountDownLatch(1)
        var allStepData: List<DailyActivityRecord>? = null

        val observer = Observer<List<DailyActivityRecord>> { data ->
            allStepData = data
            latch.countDown()
        }

        dailyActivityDao.getAllStepData().observeForever(observer)
        latch.await(2, TimeUnit.SECONDS)

        assertNotNull(allStepData)
        assertEquals(3, allStepData?.size)

        // Should be ordered by timestamp DESC (newest first)
        assertEquals(16000, allStepData?.get(0)?.steps)
        assertEquals(12000, allStepData?.get(1)?.steps)
        assertEquals(8000, allStepData?.get(2)?.steps)

        dailyActivityDao.getAllStepData().removeObserver(observer)
    }
}