package com.example.stepforward_snapshot_10.data.achievement

import org.junit.Test
import org.junit.Assert.*

class AchievementTest {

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
        val achievement = Achievement(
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
        assertEquals(1, achievement.id)
        assertEquals(title, achievement.title)
        assertEquals(description, achievement.description)
        assertEquals(requiredSteps, achievement.requiredSteps)
        assertEquals(iconResId, achievement.iconResId)
        assertEquals(level, achievement.level)
        assertEquals(isUnlocked, achievement.isUnlocked)
        assertEquals(unlockedDate, achievement.unlockedDate)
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
        val achievement = Achievement(
            title = title,
            description = description,
            requiredSteps = requiredSteps,
            iconResId = iconResId,
            level = level
        )

        // Then
        assertEquals(0, achievement.id) // default value
        assertEquals(title, achievement.title)
        assertEquals(description, achievement.description)
        assertEquals(requiredSteps, achievement.requiredSteps)
        assertEquals(iconResId, achievement.iconResId)
        assertEquals(level, achievement.level)
        assertFalse(achievement.isUnlocked) // default value
        assertNull(achievement.unlockedDate) // default value
    }

    @Test
    fun testAchievementWithUnlockedState() {
        // Given
        val unlockedDate = System.currentTimeMillis()

        // When
        val achievement = Achievement(
            title = "Speed Walker",
            description = "Walk 10000 steps in under 2 hours",
            requiredSteps = 10000,
            iconResId = 11111,
            level = 3,
            isUnlocked = true,
            unlockedDate = unlockedDate
        )

        // Then
        assertTrue(achievement.isUnlocked)
        assertEquals(unlockedDate, achievement.unlockedDate)
    }

    @Test
    fun testAchievementWithLockedState() {
        // When
        val achievement = Achievement(
            title = "Ultra Walker",
            description = "Walk 50000 steps in one day",
            requiredSteps = 50000,
            iconResId = 22222,
            level = 10,
            isUnlocked = false,
            unlockedDate = null
        )

        // Then
        assertFalse(achievement.isUnlocked)
        assertNull(achievement.unlockedDate)
    }

    @Test
    fun testTwoAchievementsWithSameDataAreEqual() {
        // Given
        val achievement1 = Achievement(
            id = 1,
            title = "Daily Walker",
            description = "Walk 5000 steps daily",
            requiredSteps = 5000,
            iconResId = 33333,
            level = 2,
            isUnlocked = true,
            unlockedDate = 1234567890L
        )

        val achievement2 = Achievement(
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
        assertEquals(achievement1, achievement2)
        assertEquals(achievement1.hashCode(), achievement2.hashCode())
    }

    @Test
    fun testAchievementCopyFunctionality() {
        // Given
        val original = Achievement(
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
        val achievement = Achievement(
            title = "Early Bird",
            description = "Walk 2000 steps before 7 AM",
            requiredSteps = 2000,
            iconResId = 55555,
            level = 1
        )

        // When
        val toString = achievement.toString()

        // Then
        assertTrue(toString.contains("Early Bird"))
        assertTrue(toString.contains("Walk 2000 steps before 7 AM"))
        assertTrue(toString.contains("2000"))
        assertTrue(toString.contains("55555"))
        assertTrue(toString.contains("1"))
    }
}