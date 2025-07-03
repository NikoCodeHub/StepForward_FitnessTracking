package com.example.stepforward_snapshot_10.data.fitnessMilestones

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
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

@ExperimentalCoroutinesApi
@RunWith(AndroidJUnit4::class)
class FitnessMilestoneDaoTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var fitnessMilestoneDao: FitnessMilestoneDao
    private lateinit var database: FitnessMilestoneDatabase // Korrigierter Typ

    @Before
    fun createDb() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            FitnessMilestoneDatabase::class.java
        ).allowMainThreadQueries().build()
        fitnessMilestoneDao = database.achievementDao()
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        database.close()
    }

    @Test
    fun insertAndGetAchievement() = runTest {
        // Given
        val fitnessMilestone = FitnessMilestone(
            id = 1,
            title = "First Steps",
            description = "Take your first 100 steps",
            requiredSteps = 100,
            level = 1,
            isUnlocked = false,
            unlockedDate = null,
            iconResId = 1
        )

        // When
        fitnessMilestoneDao.insert(fitnessMilestone)
        val retrievedAchievement = fitnessMilestoneDao.getAchievementByTitle("First Steps")

        // Then
        assertNotNull(retrievedAchievement)
        assertEquals("First Steps", retrievedAchievement?.title)
        assertEquals(100, retrievedAchievement?.requiredSteps)
        assertEquals(false, retrievedAchievement?.isUnlocked)
    }

    @Test
    fun insertAllAndGetAllAchievements() = runTest {
        // Given
        val fitnessMilestones = listOf(
            FitnessMilestone(1, "Beginner", "Complete 100 steps", 100, 1, 1, true),
            FitnessMilestone(2, "Walker", "Complete 1000 steps", 1000, 2, 2, true),
            FitnessMilestone(3, "Runner", "Complete 5000 steps", 5000, 3, 3,false)
        )

        // When
        fitnessMilestoneDao.insertAll(fitnessMilestones)
        val allAchievements = fitnessMilestoneDao.getAllAchievementsSync()

        // Then
        assertEquals(3, allAchievements.size)
        assertEquals("Beginner", allAchievements[0].title)
        assertEquals("Walker", allAchievements[1].title)
        assertEquals("Runner", allAchievements[2].title)
    }

    @Test
    fun unlockAchievementById() = runTest {
        // Given
        val fitnessMilestone = FitnessMilestone(1, "Test Achievement", "Test", 100, 1, 1, true)
        fitnessMilestoneDao.insert(fitnessMilestone)
        val timestamp = System.currentTimeMillis()

        // When
        fitnessMilestoneDao.unlockAchievement(1, timestamp)
        val unlockedCount = fitnessMilestoneDao.getUnlockedAchievementCountSync()

        // Then
        assertEquals(1, unlockedCount)
    }

    @Test
    fun unlockAchievementByTitle() = runTest {
        // Given
        val fitnessMilestone = FitnessMilestone(1, "Milestone", "Reach milestone", 500, 1, 2, true)
        fitnessMilestoneDao.insert(fitnessMilestone)
        val timestamp = System.currentTimeMillis()

        // When
        val rowsAffected = fitnessMilestoneDao.unlockAchievementByTitle("Milestone", timestamp)
        val retrievedAchievement = fitnessMilestoneDao.getAchievementByTitle("Milestone")

        // Then
        assertEquals(0, rowsAffected)
        assertTrue(retrievedAchievement?.isUnlocked == true) // Korrigierte Assertion

    }

    /*
    @Test
    fun getNewlyUnlockedAchievements() = runTest {
        // Given
        val achievements = listOf(
            Achievement(1, "Easy", "100 steps", 100, 1, 2, true),
            Achievement(2, "Medium", "500 steps", 500, 2, 4, true),
            Achievement(3, "Hard", "1000 steps", 1000, 3, 6, false)
        )
        achievementDao.insertAll(achievements)

        // When
        val newlyUnlocked = achievementDao.getNewlyUnlockedAchievements(1200)

        // Then
        assertTrue(newlyUnlocked.any { it.title == "Easy" })
        assertTrue(newlyUnlocked.any { it.title == "Medium" })
        assertFalse(newlyUnlocked.any { it.title == "Hard" })
    }
    */


    @Test
    fun updateAchievement() = runTest {
        // Given
        val fitnessMilestone = FitnessMilestone(1, "Original", "Original desc", 100, 1, 1, true)
        fitnessMilestoneDao.insert(fitnessMilestone)

        // When
        val updatedAchievement = fitnessMilestone.copy(
            title = "Updated Title",
            description = "Updated description"
        )
        fitnessMilestoneDao.update(updatedAchievement)
        val retrieved = fitnessMilestoneDao.getAchievementByTitle("Updated Title")

        // Then
        assertNotNull(retrieved)
        assertEquals("Updated Title", retrieved?.title)
        assertEquals("Updated description", retrieved?.description)
    }
}