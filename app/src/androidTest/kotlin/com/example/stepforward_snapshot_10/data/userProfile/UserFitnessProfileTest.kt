package com.example.stepforward_snapshot_10.data.userProfile

import org.junit.Test
import org.junit.Assert.*

class UserFitnessProfileTest {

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
        val userFitnessProfile = UserFitnessProfile(
            id = id,
            firstName = firstName,
            lastName = lastName,
            age = age,
            weight = weight,
            height = height,
            bloodType = bloodType
        )

        // Assert
        assertEquals(id, userFitnessProfile.id)
        assertEquals(firstName, userFitnessProfile.firstName)
        assertEquals(lastName, userFitnessProfile.lastName)
        assertEquals(age, userFitnessProfile.age)
        assertEquals(weight, userFitnessProfile.weight, 0.0)
        assertEquals(height, userFitnessProfile.height, 0.0)
        assertEquals(bloodType, userFitnessProfile.bloodType)
    }

    @Test
    fun testHealthDetailsDefaultIdValue() {
        // Act
        val userFitnessProfile = UserFitnessProfile(
            firstName = "Anna",
            lastName = "Schmidt",
            age = 25,
            weight = 60.0,
            height = 165.0,
            bloodType = "B-"
        )

        // Assert
        assertEquals(1, userFitnessProfile.id) // Standard-ID sollte 1 sein
    }

    @Test
    fun testHealthDetailsWithMinimumValues() {
        // Act
        val userFitnessProfile = UserFitnessProfile(
            firstName = "A",
            lastName = "B",
            age = 0,
            weight = 0.0,
            height = 0.0,
            bloodType = "O"
        )

        // Assert
        assertEquals("A", userFitnessProfile.firstName)
        assertEquals("B", userFitnessProfile.lastName)
        assertEquals(0, userFitnessProfile.age)
        assertEquals(0.0, userFitnessProfile.weight, 0.0)
        assertEquals(0.0, userFitnessProfile.height, 0.0)
        assertEquals("O", userFitnessProfile.bloodType)
    }

    @Test
    fun testHealthDetailsWithMaximumRealisticValues() {
        // Act
        val userFitnessProfile = UserFitnessProfile(
            firstName = "Sehr-Langer-Vorname-Test",
            lastName = "Sehr-Langer-Nachname-Test",
            age = 120,
            weight = 500.0,
            height = 250.0,
            bloodType = "AB+"
        )

        // Assert
        assertEquals("Sehr-Langer-Vorname-Test", userFitnessProfile.firstName)
        assertEquals("Sehr-Langer-Nachname-Test", userFitnessProfile.lastName)
        assertEquals(120, userFitnessProfile.age)
        assertEquals(500.0, userFitnessProfile.weight, 0.0)
        assertEquals(250.0, userFitnessProfile.height, 0.0)
        assertEquals("AB+", userFitnessProfile.bloodType)
    }

    @Test
    fun testHealthDetailsEquality() {
        // Arrange
        val userFitnessProfile1 = UserFitnessProfile(
            id = 1,
            firstName = "John",
            lastName = "Doe",
            age = 30,
            weight = 70.0,
            height = 175.0,
            bloodType = "A+"
        )

        val userFitnessProfile2 = UserFitnessProfile(
            id = 1,
            firstName = "John",
            lastName = "Doe",
            age = 30,
            weight = 70.0,
            height = 175.0,
            bloodType = "A+"
        )

        // Assert
        assertEquals(userFitnessProfile1, userFitnessProfile2)
        assertEquals(userFitnessProfile1.hashCode(), userFitnessProfile2.hashCode())
    }

    @Test
    fun testHealthDetailsInequality() {
        // Arrange
        val userFitnessProfile1 = UserFitnessProfile(
            firstName = "John",
            lastName = "Doe",
            age = 30,
            weight = 70.0,
            height = 175.0,
            bloodType = "A+"
        )

        val userFitnessProfile2 = UserFitnessProfile(
            firstName = "Jane",
            lastName = "Doe",
            age = 30,
            weight = 70.0,
            height = 175.0,
            bloodType = "A+"
        )

        // Assert
        assertNotEquals(userFitnessProfile1, userFitnessProfile2)
    }

    @Test
    fun testHealthDetailsToStringContainsAllFields() {
        // Arrange
        val userFitnessProfile = UserFitnessProfile(
            firstName = "Test",
            lastName = "User",
            age = 25,
            weight = 65.5,
            height = 170.0,
            bloodType = "O+"
        )

        // Act
        val toString = userFitnessProfile.toString()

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
        val original = UserFitnessProfile(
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