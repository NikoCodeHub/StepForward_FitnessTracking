package com.example.stepforward_snapshot_10.data.userProfile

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
class UserFitnessProfileDaoTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var userFitnessProfileDao: UserFitnessProfileDao
    private lateinit var database: UserFitnessProfileDatabase

    @Before
    fun createDb() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            UserFitnessProfileDatabase::class.java
        ).allowMainThreadQueries().build()
        userFitnessProfileDao = database.healthDetailsDao()
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        database.close()
    }

    @Test
    fun insertAndGetHealthDetails() = runTest {
        // Given
        val userFitnessProfile = UserFitnessProfile(
            id = 1,
            age = 25,
            weight = 70.5,
            height = 175.0,
            firstName = "Niko",
            lastName = "Häger",
            bloodType = "A-"
        )

        // When
        userFitnessProfileDao.insert(userFitnessProfile)

        // Then
        val latch = CountDownLatch(1)
        var retrievedDetails: UserFitnessProfile? = null

        val observer = Observer<UserFitnessProfile?> { details ->
            retrievedDetails = details
            latch.countDown()
        }

        userFitnessProfileDao.getDetails().observeForever(observer)
        latch.await(2, TimeUnit.SECONDS)

        assertNotNull(retrievedDetails)
        assertEquals(25, retrievedDetails?.age)
        assertEquals(70.5, retrievedDetails?.weight)
        assertEquals(175.0, retrievedDetails?.height)
        assertEquals("Niko", retrievedDetails?.firstName)
        assertEquals("Häger", retrievedDetails?.lastName)
        assertEquals("A-", retrievedDetails?.bloodType)

        userFitnessProfileDao.getDetails().removeObserver(observer)
    }

    @Test
    fun insertReplaceExistingHealthDetails() = runTest {
        // Given
        val initialDetails = UserFitnessProfile(
            id = 1,
            age = 25,
            weight = 70.5,
            height = 175.0,
            firstName = "Niko",
            lastName = "Häger",
            bloodType = "A-"
        )

        val updatedDetails = UserFitnessProfile(
            id = 1,
            age = 26,
            weight = 72.0,
            height = 175.5,
            firstName = "Samuel",
            lastName = "Naßner",
            bloodType = "O"

        )

        // When
        userFitnessProfileDao.insert(initialDetails)
        userFitnessProfileDao.insert(updatedDetails)

        // Then
        val latch = CountDownLatch(1)
        var retrievedDetails: UserFitnessProfile? = null

        val observer = Observer<UserFitnessProfile?> { details ->
            retrievedDetails = details
            latch.countDown()
        }

        userFitnessProfileDao.getDetails().observeForever(observer)
        latch.await(2, TimeUnit.SECONDS)

        assertNotNull(retrievedDetails)
        assertEquals(26, retrievedDetails?.age)
        assertEquals(72.0, retrievedDetails?.weight)

        userFitnessProfileDao.getDetails().removeObserver(observer)
    }

    @Test
    fun deleteAllHealthDetails() = runTest {
        // Given
        val userFitnessProfile = UserFitnessProfile(
            id = 1,
            age = 30,
            weight = 80.0,
            height = 180.5,
            firstName = "Marek",
            lastName = "Harbort",
            bloodType = "A+"
        )
        userFitnessProfileDao.insert(userFitnessProfile)

        // When
        userFitnessProfileDao.deleteAll()

        // Then
        val latch = CountDownLatch(1)
        var retrievedDetails: UserFitnessProfile? = null

        val observer = Observer<UserFitnessProfile?> { details ->
            retrievedDetails = details
            latch.countDown()
        }

        userFitnessProfileDao.getDetails().observeForever(observer)
        latch.await(2, TimeUnit.SECONDS)

        assertNull(retrievedDetails)

        userFitnessProfileDao.getDetails().removeObserver(observer)
    }

    @Test
    fun getDetailsWhenEmpty() = runTest {
        // Given - database is empty

        // When & Then
        val latch = CountDownLatch(1)
        var retrievedDetails: UserFitnessProfile? = null

        val observer = Observer<UserFitnessProfile?> { details ->
            retrievedDetails = details
            latch.countDown()
        }

        userFitnessProfileDao.getDetails().observeForever(observer)
        latch.await(2, TimeUnit.SECONDS)

        assertNull(retrievedDetails)

        userFitnessProfileDao.getDetails().removeObserver(observer)
    }

    @Test
    fun insertMultipleDetailsOnlyKeepsLastOne() = runTest {
        // Given
        val details1 = UserFitnessProfile(1, "Max", "Mustermann", 25, 70.5, 175.8, "A+")
        val details2 = UserFitnessProfile(2, "Erika", "Musterfrau", 30, 75.5, 180.8, "O-")


        // When
        userFitnessProfileDao.insert(details1)
        userFitnessProfileDao.insert(details2)

        // Then
        val latch = CountDownLatch(1)
        var retrievedDetails: UserFitnessProfile? = null

        val observer = Observer<UserFitnessProfile?> { details ->
            retrievedDetails = details
            latch.countDown()
        }

        userFitnessProfileDao.getDetails().observeForever(observer)
        latch.await(2, TimeUnit.SECONDS)

        assertNotNull(retrievedDetails)
        assertEquals(25, retrievedDetails?.age) // Should be the last inserted
        assertEquals("Max", retrievedDetails?.firstName)
        assertEquals("A+", retrievedDetails?.bloodType)

        userFitnessProfileDao.getDetails().removeObserver(observer)
    }
}