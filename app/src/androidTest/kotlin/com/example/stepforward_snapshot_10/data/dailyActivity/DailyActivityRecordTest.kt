package com.example.stepforward_snapshot_10.data.dailyActivity

import org.junit.Test
import org.junit.Assert.*

class DailyActivityRecordTest {

    @Test
    fun testStepDataCreationWithAllParameters() {
        // Arrange
        val id = 1L
        val timestamp = System.currentTimeMillis()
        val steps = 1500
        val calories = 75.5f
        val distance = 1.2f

        // Act
        val dailyActivityRecord = DailyActivityRecord(
            id = id,
            timestamp = timestamp,
            steps = steps,
            calories = calories,
            distance = distance
        )

        // Assert
        assertEquals(id, dailyActivityRecord.id)
        assertEquals(timestamp, dailyActivityRecord.timestamp)
        assertEquals(steps, dailyActivityRecord.steps)
        assertEquals(calories, dailyActivityRecord.calories, 0.0f)
        assertEquals(distance, dailyActivityRecord.distance, 0.0f)
    }

    @Test
    fun testStepDataDefaultIdValue() {
        // Arrange
        val timestamp = 1640995200000L // 01.01.2022 00:00:00
        val steps = 1000

        // Act
        val dailyActivityRecord = DailyActivityRecord(
            timestamp = timestamp,
            steps = steps,
            calories = 50.0f,
            distance = 0.8f
        )

        // Assert
        assertEquals(0L, dailyActivityRecord.id) // Standard-ID sollte 0 sein (autoGenerate)
    }

    @Test
    fun testStepDataWithZeroValues() {
        // Act
        val dailyActivityRecord = DailyActivityRecord(
            timestamp = 0L,
            steps = 0,
            calories = 0.0f,
            distance = 0.0f
        )

        // Assert
        assertEquals(0L, dailyActivityRecord.timestamp)
        assertEquals(0, dailyActivityRecord.steps)
        assertEquals(0.0f, dailyActivityRecord.calories, 0.0f)
        assertEquals(0.0f, dailyActivityRecord.distance, 0.0f)
    }

    @Test
    fun testStepDataWithMaximumRealisticValues() {
        // Arrange
        val timestamp = Long.MAX_VALUE
        val steps = 100000 // Sehr viele Schritte
        val calories = 5000.0f // Viele Kalorien
        val distance = 80.0f // 80 km

        // Act
        val dailyActivityRecord = DailyActivityRecord(
            id = Long.MAX_VALUE,
            timestamp = timestamp,
            steps = steps,
            calories = calories,
            distance = distance
        )

        // Assert
        assertEquals(Long.MAX_VALUE, dailyActivityRecord.id)
        assertEquals(timestamp, dailyActivityRecord.timestamp)
        assertEquals(steps, dailyActivityRecord.steps)
        assertEquals(calories, dailyActivityRecord.calories, 0.0f)
        assertEquals(distance, dailyActivityRecord.distance, 0.0f)
    }

    @Test
    fun testStepDataEquality() {
        // Arrange
        val timestamp = 1640995200000L
        val dailyActivityRecord1 = DailyActivityRecord(
            id = 1L,
            timestamp = timestamp,
            steps = 5000,
            calories = 250.0f,
            distance = 4.0f
        )

        val dailyActivityRecord2 = DailyActivityRecord(
            id = 1L,
            timestamp = timestamp,
            steps = 5000,
            calories = 250.0f,
            distance = 4.0f
        )

        // Assert
        assertEquals(dailyActivityRecord1, dailyActivityRecord2)
        assertEquals(dailyActivityRecord1.hashCode(), dailyActivityRecord2.hashCode())
    }

    @Test
    fun testStepDataInequality() {
        // Arrange
        val timestamp = 1640995200000L
        val dailyActivityRecord1 = DailyActivityRecord(
            timestamp = timestamp,
            steps = 5000,
            calories = 250.0f,
            distance = 4.0f
        )

        val dailyActivityRecord2 = DailyActivityRecord(
            timestamp = timestamp,
            steps = 6000, // Unterschiedliche Schrittzahl
            calories = 250.0f,
            distance = 4.0f
        )

        // Assert
        assertNotEquals(dailyActivityRecord1, dailyActivityRecord2)
    }

    @Test
    fun testStepDataToStringContainsAllFields() {
        // Arrange
        val dailyActivityRecord = DailyActivityRecord(
            id = 123L,
            timestamp = 1640995200000L,
            steps = 2500,
            calories = 125.5f,
            distance = 2.0f
        )

        // Act
        val toString = dailyActivityRecord.toString()

        // Assert
        assertTrue("toString should contain id", toString.contains("123"))
        assertTrue("toString should contain timestamp", toString.contains("1640995200000"))
        assertTrue("toString should contain steps", toString.contains("2500"))
        assertTrue("toString should contain calories", toString.contains("125.5"))
        assertTrue("toString should contain distance", toString.contains("2.0"))
    }

    @Test
    fun testStepDataCopyFunction() {
        // Arrange
        val original = DailyActivityRecord(
            id = 1L,
            timestamp = 1640995200000L,
            steps = 3000,
            calories = 150.0f,
            distance = 2.4f
        )

        // Act
        val copied = original.copy(steps = 4000, calories = 200.0f)

        // Assert
        assertEquals(original.id, copied.id)
        assertEquals(original.timestamp, copied.timestamp)
        assertEquals(4000, copied.steps) // Geändert
        assertEquals(200.0f, copied.calories, 0.0f) // Geändert
        assertEquals(original.distance, copied.distance) // Unverändert
    }

    @Test
    fun testStepDataWithCurrentTimestamp() {
        // Arrange
        val currentTime = System.currentTimeMillis()
        val steps = 1234

        // Act
        val dailyActivityRecord = DailyActivityRecord(
            timestamp = currentTime,
            steps = steps,
            calories = 62.0f,
            distance = 0.987f
        )

        // Assert
        assertEquals(currentTime, dailyActivityRecord.timestamp)
        assertEquals(steps, dailyActivityRecord.steps)
    }

    @Test
    fun testStepDataFloatPrecision() {
        // Arrange
        val calories = 123.456789f
        val distance = 9.876543f

        // Act
        val dailyActivityRecord = DailyActivityRecord(
            timestamp = System.currentTimeMillis(),
            steps = 1000,
            calories = calories,
            distance = distance
        )

        // Assert
        assertEquals(calories, dailyActivityRecord.calories, 0.000001f)
        assertEquals(distance, dailyActivityRecord.distance, 0.000001f)
    }

    @Test
    fun testStepDataNegativeValues() {
        // Act - Negative Werte sind technisch möglich, auch wenn sie unrealistisch sind
        val dailyActivityRecord = DailyActivityRecord(
            timestamp = -1L,
            steps = -100,
            calories = -50.0f,
            distance = -1.0f
        )

        // Assert
        assertEquals(-1L, dailyActivityRecord.timestamp)
        assertEquals(-100, dailyActivityRecord.steps)
        assertEquals(-50.0f, dailyActivityRecord.calories, 0.0f)
        assertEquals(-1.0f, dailyActivityRecord.distance, 0.0f)
    }
}