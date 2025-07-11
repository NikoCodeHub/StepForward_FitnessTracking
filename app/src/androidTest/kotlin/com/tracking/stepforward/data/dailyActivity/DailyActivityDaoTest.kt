package com.tracking.stepforward.data.dailyActivity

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

/**
 * Unit-Tests für DailyActivityDao, prüfen CRUD-Operationen und Berechnungen anhand einer In-Memory-Datenbank.
 */
@ExperimentalCoroutinesApi
@RunWith(AndroidJUnit4::class)
class DailyActivityDaoTest {

    /**
     * Gewährleistet sofortige Ausführung von LiveData-Operationen im Test.
     */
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

    /**
     * Schließt die Datenbank nach jedem Test, um Ressourcen freizugeben.
     * @throws IOException wenn das Schließen fehlschlägt
     */
    @After
    @Throws(IOException::class)
    fun closeDb() {
        database.close()
    }


    @Test
    fun insertStepDataAndGetAll() = runTest {
        val currentTime = System.currentTimeMillis()
        val record1 = DailyActivityRecord(0, currentTime, 1000, 0.8f, 45.5f)
        val record2 = DailyActivityRecord(0, currentTime + 3600000, 2000, 1.6f, 91.0f)

        val id1 = dailyActivityDao.insertStepData(record1)
        val id2 = dailyActivityDao.insertStepData(record2)

        assertTrue(id1 > 0)
        assertTrue(id2 > 0)
        assertNotEquals(id1, id2)

        val latch = CountDownLatch(1)
        var allData: List<DailyActivityRecord>? = null
        val observer = Observer<List<DailyActivityRecord>> { data ->
            allData = data
            latch.countDown()
        }

        dailyActivityDao.getAllStepData().observeForever(observer)
        latch.await(2, TimeUnit.SECONDS)

        assertNotNull(allData)
        assertEquals(2, allData?.size)
        // Neuester Eintrag zuerst
        assertEquals(2000, allData?.get(0)?.steps)
        assertEquals(1000, allData?.get(1)?.steps)

        dailyActivityDao.getAllStepData().removeObserver(observer)
    }



    @Test
    fun getStepDataForSpecificDay() = runTest {
        val baseTime = System.currentTimeMillis()
        val startOfDay = baseTime - (baseTime % 86400000)
        val endOfDay = startOfDay + 86400000

        val today = DailyActivityRecord(1, startOfDay + 3600000, 2000, 68.0f, 1500f)
        val yesterday = DailyActivityRecord(2, startOfDay - 3600000, 4000, 90.0f, 2000f)
        val tomorrow = DailyActivityRecord(3, endOfDay + 3600000, 3000, 45.0f, 1000f)

        dailyActivityDao.insertStepData(today)
        dailyActivityDao.insertStepData(yesterday)
        dailyActivityDao.insertStepData(tomorrow)

        val latch = CountDownLatch(1)
        var dayData: List<DailyActivityRecord>? = null
        val observer = Observer<List<DailyActivityRecord>> { data ->
            dayData = data
            latch.countDown()
        }

        dailyActivityDao.getStepDataForDay(startOfDay, endOfDay).observeForever(observer)
        latch.await(2, TimeUnit.SECONDS)

        assertNotNull(dayData)
        assertEquals(1, dayData?.size)
        assertEquals(2000, dayData?.get(0)?.steps)

        dailyActivityDao.getStepDataForDay(startOfDay, endOfDay).removeObserver(observer)
    }

    @Test
    fun getTotalStepsForPeriod() = runTest {
        val startTime = System.currentTimeMillis()
        val endTime = startTime + 3600000

        val r1 = DailyActivityRecord(1, startTime + 1000, 4000, 22.5f, 500f)
        val r2 = DailyActivityRecord(2, startTime + 2000, 6000, 33.75f, 750f)
        val r3 = DailyActivityRecord(3, endTime + 1000, 8000, 45.0f, 1000f)

        dailyActivityDao.insertStepData(r1)
        dailyActivityDao.insertStepData(r2)
        dailyActivityDao.insertStepData(r3)

        val totalSteps = dailyActivityDao.getTotalStepsForPeriod(startTime, endTime)
        assertEquals(10000, totalSteps)
    }

    @Test
    fun getTotalDistanceForPeriod() = runTest {
        val startTime = System.currentTimeMillis()
        val endTime = startTime + 3600000

        val r1 = DailyActivityRecord(1, startTime + 1000, 8000, 45.0f, 750f)
        val r2 = DailyActivityRecord(2, startTime + 2000, 12000, 67.5f, 1000f)

        dailyActivityDao.insertStepData(r1)
        dailyActivityDao.insertStepData(r2)

        val totalDistance = dailyActivityDao.getTotalDistanceForPeriod(startTime, endTime)
        assertEquals(1750f, totalDistance ?: 0f, 0.1f)
    }

    @Test
    fun getTotalCaloriesForPeriod() = runTest {
        val startTime = System.currentTimeMillis()
        val endTime = startTime + 3600000

        val r1 = DailyActivityRecord(1, startTime + 1000, 8000, 45.0f, 1000f)
        val r2 = DailyActivityRecord(2, startTime + 2000, 12000, 67.5f, 1500f)

        dailyActivityDao.insertStepData(r1)
        dailyActivityDao.insertStepData(r2)

        val totalCalories = dailyActivityDao.getTotalCaloriesForPeriod(startTime, endTime)
        assertEquals(112.5f, totalCalories ?: 0f, 0.1f)
    }

    @Test
    fun getTotalsForEmptyPeriod() = runTest {
        val startTime = System.currentTimeMillis()
        val endTime = startTime + 3600000

        assertNull(dailyActivityDao.getTotalStepsForPeriod(startTime, endTime))
        assertNull(dailyActivityDao.getTotalDistanceForPeriod(startTime, endTime))
        assertNull(dailyActivityDao.getTotalCaloriesForPeriod(startTime, endTime))
    }

    @Test
    fun insertMultipleStepDataAndVerifyOrdering() = runTest {
        val baseTime = System.currentTimeMillis()
        val records = listOf(
            DailyActivityRecord(1, baseTime, 8000, 45.0f, 1000f),
            DailyActivityRecord(2, baseTime + 1000, 12000, 67.5f, 1500f),
            DailyActivityRecord(3, baseTime + 2000, 16000, 90.0f, 2000f)
        )

        records.forEach { dailyActivityDao.insertStepData(it) }

        val latch = CountDownLatch(1)
        var allData: List<DailyActivityRecord>? = null
        val observer = Observer<List<DailyActivityRecord>> { data ->
            allData = data
            latch.countDown()
        }

        dailyActivityDao.getAllStepData().observeForever(observer)
        latch.await(2, TimeUnit.SECONDS)

        assertNotNull(allData)
        assertEquals(3, allData?.size)
        assertEquals(16000, allData?.get(0)?.steps)
        assertEquals(12000, allData?.get(1)?.steps)
        assertEquals(8000, allData?.get(2)?.steps)

        dailyActivityDao.getAllStepData().removeObserver(observer)
    }
}
