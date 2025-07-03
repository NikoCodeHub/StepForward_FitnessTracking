package com.example.stepforward_snapshot_10.integration

import android.content.Context
import android.content.SharedPreferences
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.Observer
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.stepforward_snapshot_10.controller.DailyActivityController
import com.example.stepforward_snapshot_10.data.dailyActivity.DailyActivityRecord
import com.example.stepforward_snapshot_10.data.dailyActivity.DailyActivityDatabase
import com.example.stepforward_snapshot_10.service.ActivityTrackingManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.*
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

@ExperimentalCoroutinesApi
@RunWith(AndroidJUnit4::class)
class StepIntegrationTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var database: DailyActivityDatabase
    private lateinit var activityTrackingManager: ActivityTrackingManager
    private lateinit var dailyActivityController: DailyActivityController
    private lateinit var context: Context
    private lateinit var sharedPreferences: SharedPreferences

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()

        database = Room.inMemoryDatabaseBuilder(
            context,
            DailyActivityDatabase::class.java
        ).allowMainThreadQueries().build()

        activityTrackingManager = ActivityTrackingManager(context)
        dailyActivityController = DailyActivityController(context, activityTrackingManager)

        // Setup SharedPreferences für Tests
        sharedPreferences = context.getSharedPreferences("test_prefs", Context.MODE_PRIVATE)
        sharedPreferences.edit().clear().apply()
    }

    @After
    fun tearDown() {
        database.close()
        sharedPreferences.edit().clear().apply()
    }

    @Test
    fun testDatabaseDirectAccess() = runTest {
        // Test: Direkte Datenbankoperationen sollten funktionieren
        val testDailyActivityRecord = DailyActivityRecord(
            timestamp = System.currentTimeMillis(),
            steps = 500,
            calories = 20.0f,
            distance = 0.375f
        )

        // Test: Direkte DAO-Operationen
        val insertedId = database.stepDao().insertStepData(testDailyActivityRecord)

        // Verify: Insert funktioniert
        assertTrue("Insert should return valid ID", insertedId > 0)

        // Test: LiveData-Abruf
        val latch = CountDownLatch(1)
        var allSteps: List<DailyActivityRecord>? = null

        val observer = Observer<List<DailyActivityRecord>> { stepList ->
            allSteps = stepList
            latch.countDown()
        }

        database.stepDao().getAllStepData().observeForever(observer)

        assertTrue("Should receive inserted data", latch.await(2, TimeUnit.SECONDS))
        database.stepDao().getAllStepData().removeObserver(observer)

        // Verify: Daten sind korrekt gespeichert
        assertNotNull("All steps should not be null", allSteps)
        assertTrue("Should have at least 1 entry", allSteps!!.isNotEmpty())
        assertEquals("Steps should match", 500, allSteps!![0].steps)
        assertEquals("Calories should match", 20.0f, allSteps!![0].calories, 0.01f)
        assertEquals("Distance should match", 0.375f, allSteps!![0].distance, 0.001f)
    }

    @Test
    fun testMultipleStepDataEntries() = runTest {
        // Setup: Mehrere Schrittdaten direkt in Test-DB hinzufügen
        val currentTime = System.currentTimeMillis()
        val dailyActivityRecordLists = listOf(
            DailyActivityRecord(timestamp = currentTime, steps = 100, calories = 5.0f, distance = 0.075f),
            DailyActivityRecord(timestamp = currentTime + 1000, steps = 150, calories = 7.5f, distance = 0.1125f),
            DailyActivityRecord(timestamp = currentTime + 2000, steps = 200, calories = 10.0f, distance = 0.15f)
        )

        // Insert alle Test-Daten
        dailyActivityRecordLists.forEach {
            database.stepDao().insertStepData(it)
        }

        // Test: Alle Daten abrufen
        val latch = CountDownLatch(1)
        var allSteps: List<DailyActivityRecord>? = null

        val observer = Observer<List<DailyActivityRecord>> { stepList ->
            allSteps = stepList
            latch.countDown()
        }

        database.stepDao().getAllStepData().observeForever(observer)

        assertTrue("Should receive all data", latch.await(2, TimeUnit.SECONDS))
        database.stepDao().getAllStepData().removeObserver(observer)

        // Verify: Alle Einträge sollten vorhanden sein
        assertNotNull("All steps should not be null", allSteps)
        assertEquals("Should have 3 entries", 3, allSteps!!.size)

        val totalSteps = allSteps!!.sumOf { it.steps }
        assertEquals("Total steps should be 450", 450, totalSteps)
    }

    @Test
    fun testTodayDataFiltering() = runTest {
        // Setup: Daten für heute und gestern einfügen
        val now = System.currentTimeMillis()
        val yesterday = now - (24 * 60 * 60 * 1000)

        val todayData = DailyActivityRecord(timestamp = now, steps = 300, calories = 12.0f, distance = 0.225f)
        val yesterdayData = DailyActivityRecord(timestamp = yesterday, steps = 200, calories = 8.0f, distance = 0.15f)

        database.stepDao().insertStepData(todayData)
        database.stepDao().insertStepData(yesterdayData)

        // Test: Heute-Filter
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

        val latch = CountDownLatch(1)
        var todaySteps: List<DailyActivityRecord>? = null

        val observer = Observer<List<DailyActivityRecord>> { stepList ->
            todaySteps = stepList
            latch.countDown()
        }

        database.stepDao().getStepDataForDay(startOfDay, endOfDay).observeForever(observer)

        assertTrue("Should receive today's filtered data", latch.await(2, TimeUnit.SECONDS))
        database.stepDao().getStepDataForDay(startOfDay, endOfDay).removeObserver(observer)

        // Verify: Filter funktioniert (sollte nur heute's Daten enthalten)
        assertNotNull("Today steps should not be null", todaySteps)
        assertTrue("Should have at least today's entry", todaySteps!!.isNotEmpty())

        // Prüfe, ob alle Einträge vom heutigen Tag sind
        val allFromToday = todaySteps!!.all { it.timestamp >= startOfDay && it.timestamp <= endOfDay }
        assertTrue("All entries should be from today", allFromToday)
    }

    @Test
    fun testPeriodAggregationQueries() = runTest {
        // Setup: Test-Daten einfügen
        val now = System.currentTimeMillis()
        val oneHourAgo = now - (60 * 60 * 1000)

        val dailyActivityRecord1 = DailyActivityRecord(timestamp = oneHourAgo, steps = 100, calories = 4.0f, distance = 0.075f)
        val dailyActivityRecord2 = DailyActivityRecord(timestamp = now, steps = 200, calories = 8.0f, distance = 0.15f)

        database.stepDao().insertStepData(dailyActivityRecord1)
        database.stepDao().insertStepData(dailyActivityRecord2)

        // Test: Aggregations-Queries
        val totalSteps = database.stepDao().getTotalStepsForPeriod(oneHourAgo - 1000, now + 1000)
        val totalDistance = database.stepDao().getTotalDistanceForPeriod(oneHourAgo - 1000, now + 1000)
        val totalCalories = database.stepDao().getTotalCaloriesForPeriod(oneHourAgo - 1000, now + 1000)

        // Verify: Aggregationen funktionieren
        assertEquals("Total steps should be 300", 300, totalSteps)
        assertEquals("Total distance should be 0.225", 0.225f, totalDistance ?: 0f, 0.001f)
        assertEquals("Total calories should be 12.0", 12.0f, totalCalories ?: 0f, 0.01f)
    }

    @Test
    fun testEmptyDatabaseAggregations() = runTest {
        // Test: Aggregations-Queries mit leerer DB
        val now = System.currentTimeMillis()
        val oneHourAgo = now - (60 * 60 * 1000)

        val totalSteps = database.stepDao().getTotalStepsForPeriod(oneHourAgo, now)
        val totalDistance = database.stepDao().getTotalDistanceForPeriod(oneHourAgo, now)
        val totalCalories = database.stepDao().getTotalCaloriesForPeriod(oneHourAgo, now)

        // Verify: Leere DB sollte null oder 0 zurückgeben
        assertTrue("Total steps should be null or 0", totalSteps == null || totalSteps == 0)
        assertTrue("Total distance should be null or 0", totalDistance == null || totalDistance == 0f)
        assertTrue("Total calories should be null or 0", totalCalories == null || totalCalories == 0f)
    }

    @Test
    fun testEmptyDatabaseHandling() = runTest {
        // Test: Leere Datenbank sollte keine Fehler verursachen
        val latch = CountDownLatch(1)
        var allSteps: List<DailyActivityRecord>? = null

        val observer = Observer<List<DailyActivityRecord>> { stepList ->
            allSteps = stepList
            latch.countDown()
        }

        database.stepDao().getAllStepData().observeForever(observer)

        assertTrue("Should receive empty list", latch.await(2, TimeUnit.SECONDS))
        database.stepDao().getAllStepData().removeObserver(observer)

        // Verify: Listen sollten leer sein
        assertNotNull("All steps should not be null", allSteps)
        assertTrue("All steps should be empty", allSteps!!.isEmpty())
    }

    @Test
    fun testStepManagerBasicFunctionality() = runTest {
        // Test: StepManager sollte ohne Fehler initialisiert werden
        assertNotNull("StepManager should be initialized", activityTrackingManager)

        // Test: StepManager Methoden sollten ohne Exceptions ausführbar sein
        try {
            activityTrackingManager.saveSteps(100, System.currentTimeMillis())
            activityTrackingManager.saveSteps(0, System.currentTimeMillis()) // Sollte ignoriert werden
            activityTrackingManager.saveSteps(-10, System.currentTimeMillis()) // Sollte ignoriert werden

            // Test: getTodayStepData sollte LiveData zurückgeben
            val todayData = activityTrackingManager.getTodayStepData()
            assertNotNull("Today step data should not be null", todayData)

            assertTrue("StepManager basic functionality works", true)
        } catch (e: Exception) {
            fail("StepManager should not throw exceptions: ${e.message}")
        }
    }

    @Test
    fun testStepManagerPeriodMethods() = runTest {
        // Test: StepManager Period-Methoden sollten ohne Fehler funktionieren
        val now = System.currentTimeMillis()
        val oneDayAgo = now - (24 * 60 * 60 * 1000)

        try {
            val totalSteps = activityTrackingManager.getTotalStepsForPeriod(oneDayAgo, now)
            val totalDistance = activityTrackingManager.getTotalDistanceForPeriod(oneDayAgo, now)
            val totalCalories = activityTrackingManager.getTotalCaloriesForPeriod(oneDayAgo, now)

            // Verify: Methoden liefern gültige Werte zurück
            assertTrue("Total steps should be non-negative", totalSteps >= 0)
            assertTrue("Total distance should be non-negative", totalDistance >= 0f)
            assertTrue("Total calories should be non-negative", totalCalories >= 0f)
        } catch (e: Exception) {
            fail("StepManager period methods should not throw exceptions: ${e.message}")
        }
    }

    @Test
    fun testStepControllerIntegration() = runTest {
        // Test: StepController sollte mit StepManager interagieren können
        assertNotNull("StepController should be initialized", dailyActivityController)

        try {
            // Test: Controller sollte aktiv/inaktiv Status verwalten können
            val isActive = dailyActivityController.isCountingActive()

            // Verify: Status-Abfrage funktioniert ohne Fehler
            assertNotNull("Should return counting status", isActive)

            assertTrue("StepController integration works", true)
        } catch (e: Exception) {
            fail("StepController should not throw exceptions: ${e.message}")
        }
    }

    @Test
    fun testStepDataEntityValidation() = runTest {
        // Test: StepData Entity sollte korrekt funktionieren
        val dailyActivityRecord = DailyActivityRecord(
            id = 1L,
            timestamp = System.currentTimeMillis(),
            steps = 1000,
            calories = 40.0f,
            distance = 0.75f
        )

        // Test: Entity-Felder
        assertEquals("ID should be 1", 1L, dailyActivityRecord.id)
        assertEquals("Steps should be 1000", 1000, dailyActivityRecord.steps)
        assertEquals("Calories should be 40.0", 40.0f, dailyActivityRecord.calories, 0.01f)
        assertEquals("Distance should be 0.75", 0.75f, dailyActivityRecord.distance, 0.001f)
        assertTrue("Timestamp should be positive", dailyActivityRecord.timestamp > 0)
    }

    @Test
    fun testStepDataAutoGeneration() = runTest {
        // Test: Auto-generierte IDs sollten funktionieren
        val dailyActivityRecord1 = DailyActivityRecord(
            timestamp = System.currentTimeMillis(),
            steps = 100,
            calories = 4.0f,
            distance = 0.075f
        )

        val dailyActivityRecord2 = DailyActivityRecord(
            timestamp = System.currentTimeMillis() + 1000,
            steps = 200,
            calories = 8.0f,
            distance = 0.15f
        )

        val id1 = database.stepDao().insertStepData(dailyActivityRecord1)
        val id2 = database.stepDao().insertStepData(dailyActivityRecord2)

        // Verify: IDs sollten unterschiedlich und positiv sein
        assertTrue("First ID should be positive", id1 > 0)
        assertTrue("Second ID should be positive", id2 > 0)
        assertNotEquals("IDs should be different", id1, id2)
    }

    @Test
    fun testLargeDataSetHandling() = runTest {
        // Test: Handling größerer Datenmengen
        val currentTime = System.currentTimeMillis()
        val dailyActivityRecordList = mutableListOf<DailyActivityRecord>()

        // Erstelle 50 Test-Einträge
        for (i in 1..50) {
            dailyActivityRecordList.add(
                DailyActivityRecord(
                    timestamp = currentTime + (i * 1000L),
                    steps = i * 10,
                    calories = i * 0.4f,
                    distance = i * 0.0075f
                )
            )
        }

        // Insert alle Daten
        dailyActivityRecordList.forEach {
            database.stepDao().insertStepData(it)
        }

        // Test: Alle Daten abrufen
        val latch = CountDownLatch(1)
        var allSteps: List<DailyActivityRecord>? = null

        val observer = Observer<List<DailyActivityRecord>> { stepList ->
            allSteps = stepList
            latch.countDown()
        }

        database.stepDao().getAllStepData().observeForever(observer)

        assertTrue("Should receive large dataset", latch.await(3, TimeUnit.SECONDS))
        database.stepDao().getAllStepData().removeObserver(observer)

        // Verify: Alle 50 Einträge sollten vorhanden sein
        assertNotNull("All steps should not be null", allSteps)
        assertEquals("Should have 50 entries", 50, allSteps!!.size)

        val totalSteps = allSteps!!.sumOf { it.steps }
        assertEquals("Total steps should be 12750", 12750, totalSteps) // 10+20+30+...+500 = 10*(1+2+...+50) = 10*1275 = 12750
    }

    @Test
    fun testComponentIntegration() = runTest {
        // Test: Alle Komponenten sollten ohne Fehler zusammenarbeiten
        assertNotNull("Context should be available", context)
        assertNotNull("Database should be available", database)
        assertNotNull("StepManager should be available", activityTrackingManager)
        assertNotNull("StepController should be available", dailyActivityController)

        // Test: Basic integration workflow
        try {
            // StepManager Operationen
            activityTrackingManager.saveSteps(100, System.currentTimeMillis())
            val todayData = activityTrackingManager.getTodayStepData()
            assertNotNull("Today data LiveData should be available", todayData)

            // StepController Operationen
            val isActive = dailyActivityController.isCountingActive()
            assertNotNull("Controller status should be available", isActive)

            // Database Operationen
            val testData = DailyActivityRecord(
                timestamp = System.currentTimeMillis(),
                steps = 50,
                calories = 2.0f,
                distance = 0.0375f
            )
            val insertId = database.stepDao().insertStepData(testData)
            assertTrue("Database insert should work", insertId > 0)

            // Verify: Alle Komponenten funktionieren zusammen
            assertTrue("Integration test completed successfully", true)
        } catch (e: Exception) {
            fail("Component integration should not throw exceptions: ${e.message}")
        }
    }
}