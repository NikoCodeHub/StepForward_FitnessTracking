package com.tracking.stepforward.data.fitnessMilestones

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
class FitnessMilestoneDaoTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var fitnessMilestoneDao: FitnessMilestoneDao
    private lateinit var database: FitnessMilestoneDatabase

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
            FitnessMilestone(1, "Beginner", "Complete 100 steps", 100, 1, 1, false, null),
            FitnessMilestone(2, "Walker", "Complete 1000 steps", 1000, 2, 2, false, null),
            FitnessMilestone(3, "Runner", "Complete 5000 steps", 5000, 3, 3, false, null)
        )

        // When
        fitnessMilestoneDao.insertAll(fitnessMilestones)
        val allAchievements = fitnessMilestoneDao.getAllAchievementsSync()

        // Then
        assertEquals(3, allAchievements.size)
        // Should be ordered by level ASC, requiredSteps ASC
        assertEquals("Beginner", allAchievements[0].title)
        assertEquals("Walker", allAchievements[1].title)
        assertEquals("Runner", allAchievements[2].title)
    }

    @Test
    fun unlockAchievementById() = runTest {
        // Given
        val fitnessMilestone = FitnessMilestone(1, "Test Achievement", "Test", 100, 1, 1, false, null)
        fitnessMilestoneDao.insert(fitnessMilestone)
        val timestamp = System.currentTimeMillis()

        // When
        fitnessMilestoneDao.unlockAchievement(1, timestamp)
        val retrievedAchievement = fitnessMilestoneDao.getAchievementByTitle("Test Achievement")

        // Then
        assertNotNull(retrievedAchievement)
        assertTrue(retrievedAchievement?.isUnlocked == true)
        assertEquals(timestamp, retrievedAchievement?.unlockedDate)
    }

    @Test
    fun unlockAchievementByTitle() = runTest {
        // Given
        val fitnessMilestone = FitnessMilestone(1, "Milestone", "Reach milestone", 500, 1, 2, false, null)
        fitnessMilestoneDao.insert(fitnessMilestone)
        val timestamp = System.currentTimeMillis()

        // When
        val rowsAffected = fitnessMilestoneDao.unlockAchievementByTitle("Milestone", timestamp)
        val retrievedAchievement = fitnessMilestoneDao.getAchievementByTitle("Milestone")

        // Then
        assertEquals(1, rowsAffected) // Should update 1 row
        assertTrue(retrievedAchievement?.isUnlocked == true)
        assertEquals(timestamp, retrievedAchievement?.unlockedDate)
    }

    @Test
    fun unlockAchievementByTitleAlreadyUnlocked() = runTest {
        // Given
        val timestamp1 = System.currentTimeMillis()
        val fitnessMilestone = FitnessMilestone(1, "Already Unlocked", "Already done", 100, 1, 1, true, timestamp1)
        fitnessMilestoneDao.insert(fitnessMilestone)
        val timestamp2 = timestamp1 + 1000

        // When
        val rowsAffected = fitnessMilestoneDao.unlockAchievementByTitle("Already Unlocked", timestamp2)
        val retrievedAchievement = fitnessMilestoneDao.getAchievementByTitle("Already Unlocked")

        // Then
        assertEquals(0, rowsAffected) // Should update 0 rows (already unlocked)
        assertTrue(retrievedAchievement?.isUnlocked == true)
        assertEquals(timestamp1, retrievedAchievement?.unlockedDate) // Original timestamp preserved
    }

    @Test
    fun getNewlyUnlockedAchievements() = runTest {
        // Given
        val achievements = listOf(
            FitnessMilestone(1, "Easy", "100 steps", 100, 1, 2, false, null),
            FitnessMilestone(2, "Medium", "500 steps", 500, 2, 4, false, null),
            FitnessMilestone(3, "Hard", "1000 steps", 1000, 3, 6, false, null),
            FitnessMilestone(4, "Already Unlocked", "50 steps", 50, 1, 1, true, System.currentTimeMillis())
        )
        fitnessMilestoneDao.insertAll(achievements)

        // When - User has reached 600 steps
        val newlyUnlocked = fitnessMilestoneDao.getNewlyUnlockedAchievements(600)

        // Then
        assertEquals(2, newlyUnlocked.size)
        assertTrue(newlyUnlocked.any { it.title == "Easy" && it.requiredSteps == 100 })
        assertTrue(newlyUnlocked.any { it.title == "Medium" && it.requiredSteps == 500 })
        assertFalse(newlyUnlocked.any { it.title == "Hard" }) // Not reached yet
        assertFalse(newlyUnlocked.any { it.title == "Already Unlocked" }) // Already unlocked
    }

    @Test
    fun getUnlockedAndLockedAchievements() = runTest {
        // Given
        val currentTime = System.currentTimeMillis()
        val achievements = listOf(
            FitnessMilestone(1, "Unlocked1", "Test", 100, 1, 2, true, currentTime),
            FitnessMilestone(2, "Unlocked2", "Test", 200, 1, 4, true, currentTime + 1000),
            FitnessMilestone(3, "Locked1", "Test", 300, 2, 6, false, null),
            FitnessMilestone(4, "Locked2", "Test", 400, 2, 8, false, null)
        )
        fitnessMilestoneDao.insertAll(achievements)

        // When & Then - LiveData Tests
        val unlockedLatch = CountDownLatch(1)
        val lockedLatch = CountDownLatch(1)
        var unlockedList: List<FitnessMilestone>? = null
        var lockedList: List<FitnessMilestone>? = null

        val unlockedObserver = Observer<List<FitnessMilestone>> {
            unlockedList = it
            unlockedLatch.countDown()
        }
        val lockedObserver = Observer<List<FitnessMilestone>> {
            lockedList = it
            lockedLatch.countDown()
        }

        fitnessMilestoneDao.getUnlockedAchievements().observeForever(unlockedObserver)
        fitnessMilestoneDao.getLockedAchievements().observeForever(lockedObserver)

        unlockedLatch.await(2, TimeUnit.SECONDS)
        lockedLatch.await(2, TimeUnit.SECONDS)

        assertEquals(2, unlockedList?.size)
        assertEquals(2, lockedList?.size)
        assertTrue(unlockedList?.all { it.isUnlocked } == true)
        assertTrue(lockedList?.all { !it.isUnlocked } == true)

        // Check ordering: unlocked should be ordered by unlockedDate DESC
        assertEquals("Unlocked2", unlockedList?.get(0)?.title) // More recent
        assertEquals("Unlocked1", unlockedList?.get(1)?.title) // Older

        // Check ordering: locked should be ordered by level ASC, requiredSteps ASC
        assertEquals("Locked1", lockedList?.get(0)?.title) // Level 2, 300 steps
        assertEquals("Locked2", lockedList?.get(1)?.title) // Level 2, 400 steps

        fitnessMilestoneDao.getUnlockedAchievements().removeObserver(unlockedObserver)
        fitnessMilestoneDao.getLockedAchievements().removeObserver(lockedObserver)
    }

    @Test
    fun getUnlockedAchievementCount() = runTest {
        // Given
        val achievements = listOf(
            FitnessMilestone(1, "Achievement1", "Test", 100, 1, 2, true, System.currentTimeMillis()),
            FitnessMilestone(2, "Achievement2", "Test", 200, 1, 4, false, null),
            FitnessMilestone(3, "Achievement3", "Test", 300, 2, 6, true, System.currentTimeMillis())
        )
        fitnessMilestoneDao.insertAll(achievements)

        // When & Then - Test both LiveData and sync versions
        val latch = CountDownLatch(1)
        var countLiveData: Int? = null

        val observer = Observer<Int> {
            countLiveData = it
            latch.countDown()
        }

        fitnessMilestoneDao.getUnlockedAchievementCount().observeForever(observer)
        latch.await(2, TimeUnit.SECONDS)

        val countSync = fitnessMilestoneDao.getUnlockedAchievementCountSync()

        assertEquals(2, countLiveData)
        assertEquals(2, countSync)

        fitnessMilestoneDao.getUnlockedAchievementCount().removeObserver(observer)
    }

    @Test
    fun updateAchievement() = runTest {
        // Given
        val fitnessMilestone = FitnessMilestone(1, "Original", "Original desc", 100, 1, 1, false, null)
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
        assertEquals(100, retrieved?.requiredSteps) // Should remain unchanged
        assertEquals(1, retrieved?.id) // ID should remain the same
    }

    @Test
    fun testAchievementDataIntegrity() = runTest {
        // Given - Achievement with all fields
        val achievement = FitnessMilestone(
            id = 1,
            title = "Data Integrity Test",
            description = "Testing all fields",
            requiredSteps = 1500,
            level = 3,
            iconResId = 12345,
            isUnlocked = true,
            unlockedDate = 1640995200000L // Specific timestamp
        )

        // When
        fitnessMilestoneDao.insert(achievement)
        val retrieved = fitnessMilestoneDao.getAchievementByTitle("Data Integrity Test")

        // Then - All fields must match exactly
        assertNotNull(retrieved)
        assertEquals(1, retrieved?.id)
        assertEquals("Data Integrity Test", retrieved?.title)
        assertEquals("Testing all fields", retrieved?.description)
        assertEquals(1500, retrieved?.requiredSteps)
        assertEquals(3, retrieved?.level)
        assertEquals(12345, retrieved?.iconResId)
        assertTrue(retrieved?.isUnlocked == true)
        assertEquals(1640995200000L, retrieved?.unlockedDate)
    }


    @Test
    fun replaceAchievementOnConflict() = runTest {
        // Given
        val original = FitnessMilestone(1, "Original Title", "Original desc", 100, 1, 1, false, null)
        val replacement = FitnessMilestone(1, "Replaced Title", "Replaced desc", 200, 2, 2, true, System.currentTimeMillis())

        // When
        fitnessMilestoneDao.insert(original)
        fitnessMilestoneDao.insert(replacement) // Should replace due to OnConflictStrategy.REPLACE

        val retrieved = fitnessMilestoneDao.getAchievementByTitle("Replaced Title")
        val originalRetrieved = fitnessMilestoneDao.getAchievementByTitle("Original Title")

        // Then
        assertNotNull(retrieved)
        assertNull(originalRetrieved) // Original should be replaced
        assertEquals("Replaced Title", retrieved?.title)
        assertEquals("Replaced desc", retrieved?.description)
        assertEquals(200, retrieved?.requiredSteps)
        assertTrue(retrieved?.isUnlocked == true)
    }

    @Test
    fun getAchievementByNonExistentTitle() = runTest {
        // When
        val retrieved = fitnessMilestoneDao.getAchievementByTitle("Does Not Exist")

        // Then
        assertNull(retrieved)
    }

    @Test
    fun testEmptyDatabase() = runTest {
        // When & Then - All queries should handle empty database gracefully
        val allSync = fitnessMilestoneDao.getAllAchievementsSync()
        val countSync = fitnessMilestoneDao.getUnlockedAchievementCountSync()
        val newlyUnlocked = fitnessMilestoneDao.getNewlyUnlockedAchievements(1000)

        assertEquals(0, allSync.size)
        assertEquals(0, countSync)
        assertEquals(0, newlyUnlocked.size)

        // LiveData tests
        val allLatch = CountDownLatch(1)
        val unlockedLatch = CountDownLatch(1)
        val lockedLatch = CountDownLatch(1)
        val countLatch = CountDownLatch(1)

        var allList: List<FitnessMilestone>? = null
        var unlockedList: List<FitnessMilestone>? = null
        var lockedList: List<FitnessMilestone>? = null
        var count: Int? = null

        fitnessMilestoneDao.getAllAchievements().observeForever { allList = it; allLatch.countDown() }
        fitnessMilestoneDao.getUnlockedAchievements().observeForever { unlockedList = it; unlockedLatch.countDown() }
        fitnessMilestoneDao.getLockedAchievements().observeForever { lockedList = it; lockedLatch.countDown() }
        fitnessMilestoneDao.getUnlockedAchievementCount().observeForever { count = it; countLatch.countDown() }

        allLatch.await(2, TimeUnit.SECONDS)
        unlockedLatch.await(2, TimeUnit.SECONDS)
        lockedLatch.await(2, TimeUnit.SECONDS)
        countLatch.await(2, TimeUnit.SECONDS)

        assertEquals(0, allList?.size)
        assertEquals(0, unlockedList?.size)
        assertEquals(0, lockedList?.size)
        assertEquals(0, count)
    }
}