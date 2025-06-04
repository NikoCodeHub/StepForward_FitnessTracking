package com.example.stepforward_snapshot_10.data.healthData

import org.junit.Test
import org.junit.Assert.*

class HealthDetailsTest {

    @Test
    fun testHealthDetailsCreationWithAllParameters() {
        // Arrange
        val id = 1
        val firstName = "Max"
        val lastName = "Mustermann"
        val age = 30
        val weight = 75.5
        val height = 180.0
        val bloodType = "A+"

        // Act
        val healthDetails = HealthDetails(
            id = id,
            firstName = firstName,
            lastName = lastName,
            age = age,
            weight = weight,
            height = height,
            bloodType = bloodType
        )

        // Assert
        assertEquals(id, healthDetails.id)
        assertEquals(firstName, healthDetails.firstName)
        assertEquals(lastName, healthDetails.lastName)
        assertEquals(age, healthDetails.age)
        assertEquals(weight, healthDetails.weight, 0.0)
        assertEquals(height, healthDetails.height, 0.0)
        assertEquals(bloodType, healthDetails.bloodType)
    }

    @Test
    fun testHealthDetailsDefaultIdValue() {
        // Act
        val healthDetails = HealthDetails(
            firstName = "Anna",
            lastName = "Schmidt",
            age = 25,
            weight = 60.0,
            height = 165.0,
            bloodType = "B-"
        )

        // Assert
        assertEquals(1, healthDetails.id) // Standard-ID sollte 1 sein
    }

    @Test
    fun testHealthDetailsWithMinimumValues() {
        // Act
        val healthDetails = HealthDetails(
            firstName = "A",
            lastName = "B",
            age = 0,
            weight = 0.0,
            height = 0.0,
            bloodType = "O"
        )

        // Assert
        assertEquals("A", healthDetails.firstName)
        assertEquals("B", healthDetails.lastName)
        assertEquals(0, healthDetails.age)
        assertEquals(0.0, healthDetails.weight, 0.0)
        assertEquals(0.0, healthDetails.height, 0.0)
        assertEquals("O", healthDetails.bloodType)
    }

    @Test
    fun testHealthDetailsWithMaximumRealisticValues() {
        // Act
        val healthDetails = HealthDetails(
            firstName = "Sehr-Langer-Vorname-Test",
            lastName = "Sehr-Langer-Nachname-Test",
            age = 120,
            weight = 500.0,
            height = 250.0,
            bloodType = "AB+"
        )

        // Assert
        assertEquals("Sehr-Langer-Vorname-Test", healthDetails.firstName)
        assertEquals("Sehr-Langer-Nachname-Test", healthDetails.lastName)
        assertEquals(120, healthDetails.age)
        assertEquals(500.0, healthDetails.weight, 0.0)
        assertEquals(250.0, healthDetails.height, 0.0)
        assertEquals("AB+", healthDetails.bloodType)
    }

    @Test
    fun testHealthDetailsEquality() {
        // Arrange
        val healthDetails1 = HealthDetails(
            id = 1,
            firstName = "John",
            lastName = "Doe",
            age = 30,
            weight = 70.0,
            height = 175.0,
            bloodType = "A+"
        )

        val healthDetails2 = HealthDetails(
            id = 1,
            firstName = "John",
            lastName = "Doe",
            age = 30,
            weight = 70.0,
            height = 175.0,
            bloodType = "A+"
        )

        // Assert
        assertEquals(healthDetails1, healthDetails2)
        assertEquals(healthDetails1.hashCode(), healthDetails2.hashCode())
    }

    @Test
    fun testHealthDetailsInequality() {
        // Arrange
        val healthDetails1 = HealthDetails(
            firstName = "John",
            lastName = "Doe",
            age = 30,
            weight = 70.0,
            height = 175.0,
            bloodType = "A+"
        )

        val healthDetails2 = HealthDetails(
            firstName = "Jane",
            lastName = "Doe",
            age = 30,
            weight = 70.0,
            height = 175.0,
            bloodType = "A+"
        )

        // Assert
        assertNotEquals(healthDetails1, healthDetails2)
    }

    @Test
    fun testHealthDetailsToStringContainsAllFields() {
        // Arrange
        val healthDetails = HealthDetails(
            firstName = "Test",
            lastName = "User",
            age = 25,
            weight = 65.5,
            height = 170.0,
            bloodType = "O+"
        )

        // Act
        val toString = healthDetails.toString()

        // Assert
        assertTrue("toString should contain firstName", toString.contains("Test"))
        assertTrue("toString should contain lastName", toString.contains("User"))
        assertTrue("toString should contain age", toString.contains("25"))
        assertTrue("toString should contain weight", toString.contains("65.5"))
        assertTrue("toString should contain height", toString.contains("170.0"))
        assertTrue("toString should contain bloodType", toString.contains("O+"))
    }

    @Test
    fun testHealthDetailsCopyFunction() {
        // Arrange
        val original = HealthDetails(
            firstName = "Original",
            lastName = "User",
            age = 30,
            weight = 70.0,
            height = 175.0,
            bloodType = "A+"
        )

        // Act
        val copied = original.copy(firstName = "Modified")

        // Assert
        assertEquals("Modified", copied.firstName)
        assertEquals(original.lastName, copied.lastName)
        assertEquals(original.age, copied.age)
        assertEquals(original.weight, copied.weight, 0.0)
        assertEquals(original.height, copied.height, 0.0)
        assertEquals(original.bloodType, copied.bloodType)
    }
}