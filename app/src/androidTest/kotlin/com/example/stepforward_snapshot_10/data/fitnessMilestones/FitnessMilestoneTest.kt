package com.example.stepforward_snapshot_10.data.fitnessMilestones

import org.junit.Test
import org.junit.Assert.*

class FitnessMilestoneTest {

    @Test
    fun testAchievementCreationWithAllParameters() {
        // Given
        val title = "First Steps"
        val description = "Take your first 100 steps"
        val requiredSteps = 100
        val iconResId = 12345
        val level = 1
        val isUnlocked = true
        val unlockedDate = System.currentTimeMillis()

        // When
        val fitnessMilestone = FitnessMilestone(
            id = 1,
            title = title,
            description = description,
            requiredSteps = requiredSteps,
            iconResId = iconResId,
            level = level,
            isUnlocked = isUnlocked,
            unlockedDate = unlockedDate
        )

        // Then
        assertEquals(1, fitnessMilestone.id)
        assertEquals(title, fitnessMilestone.title)
        assertEquals(description, fitnessMilestone.description)
        assertEquals(requiredSteps, fitnessMilestone.requiredSteps)
        assertEquals(iconResId, fitnessMilestone.iconResId)
        assertEquals(level, fitnessMilestone.level)
        assertEquals(isUnlocked, fitnessMilestone.isUnlocked)
        assertEquals(unlockedDate, fitnessMilestone.unlockedDate)
    }

    @Test
    fun testAchievementCreationWithDefaultValues() {
        // Given
        val title = "Marathon Runner"
        val description = "Complete 42195 steps in one day"
        val requiredSteps = 42195
        val iconResId = 67890
        val level = 5

        // When
        val fitnessMilestone = FitnessMilestone(
            title = title,
            description = description,
            requiredSteps = requiredSteps,
            iconResId = iconResId,
            level = level
        )

        // Then
        assertEquals(0, fitnessMilestone.id) // default value
        assertEquals(title, fitnessMilestone.title)
        assertEquals(description, fitnessMilestone.description)
        assertEquals(requiredSteps, fitnessMilestone.requiredSteps)
        assertEquals(iconResId, fitnessMilestone.iconResId)
        assertEquals(level, fitnessMilestone.level)
        assertFalse(fitnessMilestone.isUnlocked) // default value
        assertNull(fitnessMilestone.unlockedDate) // default value
    }

    @Test
    fun testAchievementWithUnlockedState() {
        // Given
        val unlockedDate = System.currentTimeMillis()

        // When
        val fitnessMilestone = FitnessMilestone(
            title = "Speed Walker",
            description = "Walk 10000 steps in under 2 hours",
            requiredSteps = 10000,
            iconResId = 11111,
            level = 3,
            isUnlocked = true,
            unlockedDate = unlockedDate
        )

        // Then
        assertTrue(fitnessMilestone.isUnlocked)
        assertEquals(unlockedDate, fitnessMilestone.unlockedDate)
    }

    @Test
    fun testAchievementWithLockedState() {
        // When
        val fitnessMilestone = FitnessMilestone(
            title = "Ultra Walker",
            description = "Walk 50000 steps in one day",
            requiredSteps = 50000,
            iconResId = 22222,
            level = 10,
            isUnlocked = false,
            unlockedDate = null
        )

        // Then
        assertFalse(fitnessMilestone.isUnlocked)
        assertNull(fitnessMilestone.unlockedDate)
    }

    @Test
    fun testTwoAchievementsWithSameDataAreEqual() {
        // Given
        val fitnessMilestone1 = FitnessMilestone(
            id = 1,
            title = "Daily Walker",
            description = "Walk 5000 steps daily",
            requiredSteps = 5000,
            iconResId = 33333,
            level = 2,
            isUnlocked = true,
            unlockedDate = 1234567890L
        )

        val fitnessMilestone2 = FitnessMilestone(
            id = 1,
            title = "Daily Walker",
            description = "Walk 5000 steps daily",
            requiredSteps = 5000,
            iconResId = 33333,
            level = 2,
            isUnlocked = true,
            unlockedDate = 1234567890L
        )

        // Then
        assertEquals(fitnessMilestone1, fitnessMilestone2)
        assertEquals(fitnessMilestone1.hashCode(), fitnessMilestone2.hashCode())
    }

    @Test
    fun testAchievementCopyFunctionality() {
        // Given
        val original = FitnessMilestone(
            title = "Night Walker",
            description = "Walk 3000 steps after 8 PM",
            requiredSteps = 3000,
            iconResId = 44444,
            level = 1
        )

        // When
        val copy = original.copy(isUnlocked = true, unlockedDate = System.currentTimeMillis())

        // Then
        assertEquals(original.title, copy.title)
        assertEquals(original.description, copy.description)
        assertEquals(original.requiredSteps, copy.requiredSteps)
        assertEquals(original.iconResId, copy.iconResId)
        assertEquals(original.level, copy.level)
        assertTrue(copy.isUnlocked) // changed value
        assertNotNull(copy.unlockedDate) // changed value
        assertFalse(original.isUnlocked) // original unchanged
        assertNull(original.unlockedDate) // original unchanged
    }

    @Test
    fun testAchievementToStringContainsRelevantInformation() {
        // Given
        val fitnessMilestone = FitnessMilestone(
            title = "Early Bird",
            description = "Walk 2000 steps before 7 AM",
            requiredSteps = 2000,
            iconResId = 55555,
            level = 1
        )

        // When
        val toString = fitnessMilestone.toString()

        // Then
        assertTrue(toString.contains("Early Bird"))
        assertTrue(toString.contains("Walk 2000 steps before 7 AM"))
        assertTrue(toString.contains("2000"))
        assertTrue(toString.contains("55555"))
        assertTrue(toString.contains("1"))
    }
}