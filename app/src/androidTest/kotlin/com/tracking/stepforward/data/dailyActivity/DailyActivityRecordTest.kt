package com.tracking.stepforward.data.dailyActivity

import org.junit.Test
import org.junit.Assert.*

/**
 * Unit-Tests für DailyActivityRecord-Datenklasse, prüfen Konstruktion,
 * Standardwerte, Kopierfunktion, Gleichheit und toString-Ausgabe.
 */
class DailyActivityRecordTest {


    @Test
    fun testStepDataCreationWithAllParameters() {
        val id = 1L
        val timestamp = System.currentTimeMillis()
        val steps = 1500
        val calories = 75.5f
        val distance = 1.2f

        val record = DailyActivityRecord(
            id = id,
            timestamp = timestamp,
            steps = steps,
            calories = calories,
            distance = distance
        )

        assertEquals(id, record.id)
        assertEquals(timestamp, record.timestamp)
        assertEquals(steps, record.steps)
        assertEquals(calories, record.calories, 0.0f)
        assertEquals(distance, record.distance, 0.0f)
    }


    @Test
    fun testStepDataDefaultIdValue() {
        val timestamp = 1640995200000L // 01.01.2022
        val steps = 1000

        val record = DailyActivityRecord(
            timestamp = timestamp,
            steps = steps,
            calories = 50.0f,
            distance = 0.8f
        )

        assertEquals(0L, record.id)
    }


    @Test
    fun testStepDataWithZeroValues() {
        val record = DailyActivityRecord(
            timestamp = 0L,
            steps = 0,
            calories = 0.0f,
            distance = 0.0f
        )

        assertEquals(0L, record.timestamp)
        assertEquals(0, record.steps)
        assertEquals(0.0f, record.calories, 0.0f)
        assertEquals(0.0f, record.distance, 0.0f)
    }


    @Test
    fun testStepDataWithMaximumRealisticValues() {
        val timestamp = Long.MAX_VALUE
        val steps = 100000
        val calories = 5000.0f
        val distance = 80.0f

        val record = DailyActivityRecord(
            id = Long.MAX_VALUE,
            timestamp = timestamp,
            steps = steps,
            calories = calories,
            distance = distance
        )

        assertEquals(Long.MAX_VALUE, record.id)
        assertEquals(timestamp, record.timestamp)
        assertEquals(steps, record.steps)
        assertEquals(calories, record.calories, 0.0f)
        assertEquals(distance, record.distance, 0.0f)
    }


    @Test
    fun testStepDataEquality() {
        val timestamp = 1640995200000L
        val a = DailyActivityRecord(1L, timestamp, 5000, 250.0f, 4.0f)
        val b = DailyActivityRecord(1L, timestamp, 5000, 250.0f, 4.0f)

        assertEquals(a, b)
        assertEquals(a.hashCode(), b.hashCode())
    }


    @Test
    fun testStepDataInequality() {
        val timestamp = 1640995200000L
        val a = DailyActivityRecord(timestamp = timestamp, steps = 5000, calories = 250.0f, distance = 4.0f)
        val b = DailyActivityRecord(timestamp = timestamp, steps = 6000, calories = 250.0f, distance = 4.0f)

        assertNotEquals(a, b)
    }


    @Test
    fun testStepDataToStringContainsAllFields() {
        val record = DailyActivityRecord(123L, 1640995200000L, 2500, 125.5f, 2.0f)
        val str = record.toString()

        assertTrue(str.contains("123"))
        assertTrue(str.contains("1640995200000"))
        assertTrue(str.contains("2500"))
        assertTrue(str.contains("125.5"))
        assertTrue(str.contains("2.0"))
    }


    @Test
    fun testStepDataCopyFunction() {
        val original = DailyActivityRecord(1L, 1640995200000L, 3000, 150.0f, 2.4f)
        val copy = original.copy(steps = 4000, calories = 200.0f)

        assertEquals(original.id, copy.id)
        assertEquals(original.timestamp, copy.timestamp)
        assertEquals(4000, copy.steps)
        assertEquals(200.0f, copy.calories, 0.0f)
        assertEquals(original.distance, copy.distance)
    }


    @Test
    fun testStepDataWithCurrentTimestamp() {
        val now = System.currentTimeMillis()
        val steps = 1234
        val record = DailyActivityRecord(timestamp = now, steps = steps, calories = 62.0f, distance = 0.987f)

        assertEquals(now, record.timestamp)
        assertEquals(steps, record.steps)
    }


    @Test
    fun testStepDataFloatPrecision() {
        val calories = 123.456789f
        val distance = 9.876543f
        val record = DailyActivityRecord(timestamp = System.currentTimeMillis(), steps = 1000, calories = calories, distance = distance)

        assertEquals(calories, record.calories, 0.000001f)
        assertEquals(distance, record.distance, 0.000001f)
    }


    @Test
    fun testStepDataNegativeValues() {
        val record = DailyActivityRecord(timestamp = -1L, steps = -100, calories = -50.0f, distance = -1.0f)

        assertEquals(-1L, record.timestamp)
        assertEquals(-100, record.steps)
        assertEquals(-50.0f, record.calories, 0.0f)
        assertEquals(-1.0f, record.distance, 0.0f)
    }
}
