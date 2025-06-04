package com.example.stepforward_snapshot_10.data.healthData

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
class HealthDetailsDaoTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var healthDetailsDao: HealthDetailsDao
    private lateinit var database: HealthDetailsDatabase

    @Before
    fun createDb() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            HealthDetailsDatabase::class.java
        ).allowMainThreadQueries().build()
        healthDetailsDao = database.healthDetailsDao()
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        database.close()
    }

    @Test
    fun insertAndGetHealthDetails() = runTest {
        // Given
        val healthDetails = HealthDetails(
            id = 1,
            age = 25,
            weight = 70.5,
            height = 175.0,
            firstName = "Niko",
            lastName = "Häger",
            bloodType = "A-"
        )

        // When
        healthDetailsDao.insert(healthDetails)

        // Then
        val latch = CountDownLatch(1)
        var retrievedDetails: HealthDetails? = null

        val observer = Observer<HealthDetails?> { details ->
            retrievedDetails = details
            latch.countDown()
        }

        healthDetailsDao.getDetails().observeForever(observer)
        latch.await(2, TimeUnit.SECONDS)

        assertNotNull(retrievedDetails)
        assertEquals(25, retrievedDetails?.age)
        assertEquals(70.5, retrievedDetails?.weight)
        assertEquals(175.0, retrievedDetails?.height)
        assertEquals("Niko", retrievedDetails?.firstName)
        assertEquals("Häger", retrievedDetails?.lastName)
        assertEquals("A-", retrievedDetails?.bloodType)

        healthDetailsDao.getDetails().removeObserver(observer)
    }

    @Test
    fun insertReplaceExistingHealthDetails() = runTest {
        // Given
        val initialDetails = HealthDetails(
            id = 1,
            age = 25,
            weight = 70.5,
            height = 175.0,
            firstName = "Niko",
            lastName = "Häger",
            bloodType = "A-"
        )

        val updatedDetails = HealthDetails(
            id = 1,
            age = 26,
            weight = 72.0,
            height = 175.5,
            firstName = "Samuel",
            lastName = "Naßner",
            bloodType = "O"

        )

        // When
        healthDetailsDao.insert(initialDetails)
        healthDetailsDao.insert(updatedDetails)

        // Then
        val latch = CountDownLatch(1)
        var retrievedDetails: HealthDetails? = null

        val observer = Observer<HealthDetails?> { details ->
            retrievedDetails = details
            latch.countDown()
        }

        healthDetailsDao.getDetails().observeForever(observer)
        latch.await(2, TimeUnit.SECONDS)

        assertNotNull(retrievedDetails)
        assertEquals(26, retrievedDetails?.age)
        assertEquals(72.0, retrievedDetails?.weight)

        healthDetailsDao.getDetails().removeObserver(observer)
    }

    @Test
    fun deleteAllHealthDetails() = runTest {
        // Given
        val healthDetails = HealthDetails(
            id = 1,
            age = 30,
            weight = 80.0,
            height = 180.5,
            firstName = "Marek",
            lastName = "Harbort",
            bloodType = "A+"
        )
        healthDetailsDao.insert(healthDetails)

        // When
        healthDetailsDao.deleteAll()

        // Then
        val latch = CountDownLatch(1)
        var retrievedDetails: HealthDetails? = null

        val observer = Observer<HealthDetails?> { details ->
            retrievedDetails = details
            latch.countDown()
        }

        healthDetailsDao.getDetails().observeForever(observer)
        latch.await(2, TimeUnit.SECONDS)

        assertNull(retrievedDetails)

        healthDetailsDao.getDetails().removeObserver(observer)
    }

    @Test
    fun getDetailsWhenEmpty() = runTest {
        // Given - database is empty

        // When & Then
        val latch = CountDownLatch(1)
        var retrievedDetails: HealthDetails? = null

        val observer = Observer<HealthDetails?> { details ->
            retrievedDetails = details
            latch.countDown()
        }

        healthDetailsDao.getDetails().observeForever(observer)
        latch.await(2, TimeUnit.SECONDS)

        assertNull(retrievedDetails)

        healthDetailsDao.getDetails().removeObserver(observer)
    }

    @Test
    fun insertMultipleDetailsOnlyKeepsLastOne() = runTest {
        // Given
        val details1 = HealthDetails(1, "Max", "Mustermann", 25, 70.5, 175.8, "A+")
        val details2 = HealthDetails(2, "Erika", "Musterfrau", 30, 75.5, 180.8, "O-")


        // When
        healthDetailsDao.insert(details1)
        healthDetailsDao.insert(details2)

        // Then
        val latch = CountDownLatch(1)
        var retrievedDetails: HealthDetails? = null

        val observer = Observer<HealthDetails?> { details ->
            retrievedDetails = details
            latch.countDown()
        }

        healthDetailsDao.getDetails().observeForever(observer)
        latch.await(2, TimeUnit.SECONDS)

        assertNotNull(retrievedDetails)
        assertEquals(25, retrievedDetails?.age) // Should be the last inserted
        assertEquals("Max", retrievedDetails?.firstName)
        assertEquals("A+", retrievedDetails?.bloodType)

        healthDetailsDao.getDetails().removeObserver(observer)
    }
}