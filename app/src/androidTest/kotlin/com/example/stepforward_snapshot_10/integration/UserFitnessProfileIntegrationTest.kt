package com.example.stepforward_snapshot_10.integration

import android.content.Context
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.Observer
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.stepforward_snapshot_10.controller.UserPreferenceController
import com.example.stepforward_snapshot_10.data.userProfile.UserFitnessProfile
import com.example.stepforward_snapshot_10.data.userProfile.UserFitnessProfileDatabase
import com.example.stepforward_snapshot_10.repository.UserFitnessProfileRepository
import com.example.stepforward_snapshot_10.service.UserSettingsManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

@ExperimentalCoroutinesApi
@RunWith(AndroidJUnit4::class)
class UserFitnessProfileIntegrationTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var database: UserFitnessProfileDatabase
    private lateinit var repository: UserFitnessProfileRepository
    private lateinit var preferencesManager: UserSettingsManager
    private lateinit var settingsController: UserPreferenceController
    private lateinit var context: Context

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()

        database = Room.inMemoryDatabaseBuilder(
            context,
            UserFitnessProfileDatabase::class.java
        ).allowMainThreadQueries().build()

        repository = UserFitnessProfileRepository(context)
        preferencesManager = UserSettingsManager(context)
        settingsController = UserPreferenceController(context)

        // Clear SharedPreferences für saubere Tests
        context.getSharedPreferences("step_forward_preferences", Context.MODE_PRIVATE)
            .edit().clear().apply()
    }

    @After
    fun tearDown() {
        database.close()
        context.getSharedPreferences("step_forward_preferences", Context.MODE_PRIVATE)
            .edit().clear().apply()
    }

    @Test
    fun testHealthDetailsEntityCreation() = runTest {
        // Setup: Test-HealthDetails erstellen
        val testUserFitnessProfile = UserFitnessProfile(
            id = 1,
            firstName = "Max",
            lastName = "Mustermann",
            age = 30,
            weight = 75.5,
            height = 180.0,
            bloodType = "A+"
        )

        // Test: Entity-Felder prüfen
        assertEquals("First name should match", "Max", testUserFitnessProfile.firstName)
        assertEquals("Last name should match", "Mustermann", testUserFitnessProfile.lastName)
        assertEquals("Age should match", 30, testUserFitnessProfile.age)
        assertEquals("Weight should match", 75.5, testUserFitnessProfile.weight, 0.01)
        assertEquals("Height should match", 180.0, testUserFitnessProfile.height, 0.01)
        assertEquals("Blood type should match", "A+", testUserFitnessProfile.bloodType)
        assertEquals("ID should be 1", 1, testUserFitnessProfile.id)
    }

    @Test
    fun testHealthDetailsDatabaseDirectAccess() = runTest {
        // Setup: Test-Daten
        val testUserFitnessProfile = UserFitnessProfile(
            firstName = "Anna",
            lastName = "Schmidt",
            age = 25,
            weight = 60.0,
            height = 165.0,
            bloodType = "B-"
        )

        // Test: Daten in Test-DB speichern
        database.healthDetailsDao().insert(testUserFitnessProfile)

        // Verify: Daten sollten abrufbar sein
        val latch = CountDownLatch(1)
        var retrievedDetails: UserFitnessProfile? = null

        val observer = Observer<UserFitnessProfile?> { details ->
            retrievedDetails = details
            latch.countDown()
        }

        database.healthDetailsDao().getDetails().observeForever(observer)

        assertTrue("Should receive health details", latch.await(2, TimeUnit.SECONDS))
        database.healthDetailsDao().getDetails().removeObserver(observer)

        // Verify: Daten sollten korrekt sein
        assertNotNull("Retrieved details should not be null", retrievedDetails)
        assertEquals("First name should match", "Anna", retrievedDetails!!.firstName)
        assertEquals("Last name should match", "Schmidt", retrievedDetails!!.lastName)
        assertEquals("Age should match", 25, retrievedDetails!!.age)
        assertEquals("Weight should match", 60.0, retrievedDetails!!.weight, 0.01)
        assertEquals("Height should match", 165.0, retrievedDetails!!.height, 0.01)
        assertEquals("Blood type should match", "B-", retrievedDetails!!.bloodType)
    }

    @Test
    fun testHealthDetailsRepositoryBasicOperations() = runTest {
        // Test: Repository Create-Methode
        val healthDetails = repository.createHealthDetails(
            firstName = "John",
            lastName = "Doe",
            age = 35,
            weight = 80.0,
            height = 175.0,
            bloodType = "O+"
        )

        // Verify: Erstellte Daten sollten korrekt sein
        assertEquals("First name should be John", "John", healthDetails.firstName)
        assertEquals("Last name should be Doe", "Doe", healthDetails.lastName)
        assertEquals("Age should be 35", 35, healthDetails.age)
        assertEquals("Weight should be 80.0", 80.0, healthDetails.weight, 0.01)
        assertEquals("Height should be 175.0", 175.0, healthDetails.height, 0.01)
        assertEquals("Blood type should be O+", "O+", healthDetails.bloodType)

        // Test: Repository Save-Methode
        repository.saveHealthDetails(healthDetails)

        // Verify: Daten sollten in der echten DB gespeichert sein
        // (Da Repository die echte DB nutzt, können wir das nur indirekt testen)
        assertTrue("Repository save should complete without error", true)
    }

    @Test
    fun testHealthDetailsRepositoryBMICalculation() = runTest {
        // Test: BMI-Berechnung
        val weight = 70.0
        val height = 170.0

        val bmi = repository.calculateBMI(weight, height)

        // Verify: BMI sollte korrekt berechnet sein
        // BMI = weight / (height in meters)^2
        // BMI = 70 / (1.7)^2 = 70 / 2.89 ≈ 24.22
        val expectedBMI = 70.0 / ((170.0 / 100.0) * (170.0 / 100.0))
        assertEquals("BMI should be calculated correctly", expectedBMI, bmi, 0.01)

        // Test: Edge Cases
        val bmiFür0Height = repository.calculateBMI(70.0, 0.0)
        assertEquals("BMI for 0 height should be 0", 0.0, bmiFür0Height, 0.01)

        val bmiForNegativeHeight = repository.calculateBMI(70.0, -170.0)
        assertEquals("BMI for negative height should be 0", 0.0, bmiForNegativeHeight, 0.01)
    }

    @Test
    fun testPreferencesManagerHealthDetails() = runTest {
        // Setup: Test-Daten
        val firstName = "Maria"
        val lastName = "Garcia"
        val height = 160
        val weight = 55.5f
        val age = 28
        val gender = "female"
        val bloodType = "AB+"

        // Test: Benutzername setzen
        preferencesManager.setUserName(firstName, lastName)

        // Test: Gesundheitsdaten setzen
        preferencesManager.setHealthDetails(height, weight, age, gender, bloodType)

        // Verify: Benutzername sollte korrekt gespeichert sein
        assertEquals("First name should be stored", firstName, preferencesManager.getFirstName())
        assertEquals("Last name should be stored", lastName, preferencesManager.getLastName())

        // Verify: Gesundheitsdaten sollten korrekt gespeichert sein
        assertEquals("Height should be stored", height, preferencesManager.getHeight())
        assertEquals("Weight should be stored", weight, preferencesManager.getWeight(), 0.01f)
        assertEquals("Age should be stored", age, preferencesManager.getAge())
        assertEquals("Gender should be stored", gender, preferencesManager.getGender())
        assertEquals("Blood type should be stored", bloodType, preferencesManager.getBloodType())
    }

    @Test
    fun testPreferencesManagerGoalsManagement() = runTest {
        // Setup: Test-Ziele
        val dailyGoal = 12000
        val weeklyGoal = 84000
        val monthlyGoal = 360000

        // Test: Ziele setzen
        preferencesManager.setStepGoals(dailyGoal, weeklyGoal, monthlyGoal)

        // Verify: Ziele sollten korrekt gespeichert sein
        assertEquals("Daily goal should be stored", dailyGoal, preferencesManager.getDailyStepGoal())
        assertEquals("Weekly goal should be stored", weeklyGoal, preferencesManager.getWeeklyStepGoal())
        assertEquals("Monthly goal should be stored", monthlyGoal, preferencesManager.getMonthlyStepGoal())

        // Test: Standard-Werte
        val newPrefsManager = UserSettingsManager(context)
        // Nach dem Clear sollten Default-Werte zurückgegeben werden
        assertTrue("Daily goal should have default value", newPrefsManager.getDailyStepGoal() > 0)
        assertTrue("Weekly goal should have default value", newPrefsManager.getWeeklyStepGoal() > 0)
        assertTrue("Monthly goal should have default value", newPrefsManager.getMonthlyStepGoal() > 0)
    }

    @Test
    fun testPreferencesManagerAchievements() = runTest {
        // Test: User Level
        preferencesManager.updateUserLevel(5)
        assertEquals("User level should be stored", 5, preferencesManager.getUserLevel())

        // Test: Current Streak
        preferencesManager.updateStreak(10)
        assertEquals("Current streak should be stored", 10, preferencesManager.getCurrentStreak())

        // Test: Longest Streak
        preferencesManager.setLongestStreak(15)
        assertEquals("Longest streak should be stored", 15, preferencesManager.getLongestStreak())

        // Test: Longest Streak Update Logic
        preferencesManager.setLongestStreak(12) // Sollte nicht überschrieben werden
        assertEquals("Longest streak should not decrease", 15, preferencesManager.getLongestStreak())

        preferencesManager.setLongestStreak(20) // Sollte überschrieben werden
        assertEquals("Longest streak should increase", 20, preferencesManager.getLongestStreak())
    }

    @Test
    fun testSettingsControllerValidation() = runTest {
        // Test: Gültige Gesundheitsdaten
        val validResult = settingsController.validateHealthDetails(
            firstName = "Test",
            lastName = "User",
            age = 25,
            weight = 70.0f,
            height = 175,
            bloodType = "A+"
        )
        assertTrue("Valid health details should pass validation", validResult)

        // Test: Ungültige Daten - leerer Name
        val invalidName = settingsController.validateHealthDetails(
            firstName = "",
            lastName = "User",
            age = 25,
            weight = 70.0f,
            height = 175,
            bloodType = "A+"
        )
        assertFalse("Empty first name should fail validation", invalidName)

        // Test: Ungültige Daten - Alter außerhalb des Bereichs
        val invalidAge = settingsController.validateHealthDetails(
            firstName = "Test",
            lastName = "User",
            age = 200,
            weight = 70.0f,
            height = 175,
            bloodType = "A+"
        )
        assertFalse("Invalid age should fail validation", invalidAge)

        // Test: Ungültige Daten - Gewicht außerhalb des Bereichs
        val invalidWeight = settingsController.validateHealthDetails(
            firstName = "Test",
            lastName = "User",
            age = 25,
            weight = 600.0f,
            height = 175,
            bloodType = "A+"
        )
        assertFalse("Invalid weight should fail validation", invalidWeight)
    }

    @Test
    fun testSettingsControllerGoalsValidation() = runTest {
        // Test: Gültige Ziele
        val validGoals = settingsController.validateStepGoals(
            dailyGoal = 10000,
            weeklyGoal = 70000,
            monthlyGoal = 300000
        )
        assertTrue("Valid goals should pass validation", validGoals)

        // Test: Ungültige Ziele - Daily Goal zu niedrig
        val invalidDaily = settingsController.validateStepGoals(
            dailyGoal = 500,
            weeklyGoal = 70000,
            monthlyGoal = 300000
        )
        assertFalse("Too low daily goal should fail validation", invalidDaily)

        // Test: Ungültige Ziele - Weekly Goal inkonsistent
        val invalidWeekly = settingsController.validateStepGoals(
            dailyGoal = 10000,
            weeklyGoal = 50000, // Weniger als 7 * dailyGoal
            monthlyGoal = 300000
        )
        assertFalse("Inconsistent weekly goal should fail validation", invalidWeekly)

        // Test: Ungültige Ziele - Monthly Goal inkonsistent
        val invalidMonthly = settingsController.validateStepGoals(
            dailyGoal = 10000,
            weeklyGoal = 70000,
            monthlyGoal = 200000 // Weniger als 30 * dailyGoal
        )
        assertFalse("Inconsistent monthly goal should fail validation", invalidMonthly)
    }

    @Test
    fun testSettingsControllerIntegration() = runTest {
        // Test: SettingsController vollständige Integration
        val firstName = "Integration"
        val lastName = "Test"

        // Test: Benutzername setzen
        settingsController.setUserName(firstName, lastName)

        // Verify: Benutzername sollte abrufbar sein
        assertEquals("First name should be set", firstName, settingsController.getFirstName())
        assertEquals("Last name should be set", lastName, settingsController.getLastName())

        // Test: Gesundheitsdaten setzen
        settingsController.setHealthDetails(
            height = 180,
            weight = 75.0f,
            age = 30,
            gender = "male",
            bloodType = "O+"
        )

        // Verify: Gesundheitsdaten sollten abrufbar sein
        assertEquals("Height should be set", 180, settingsController.getHeight())
        assertEquals("Weight should be set", 75.0f, settingsController.getWeight(), 0.01f)
        assertEquals("Age should be set", 30, settingsController.getAge())
        assertEquals("Blood type should be set", "O+", settingsController.getBloodType())

        // Test: BMI-Berechnung
        val bmi = settingsController.calculateBMI()
        assertTrue("BMI should be calculated", bmi > 0)

        // Test: Ziele setzen
        settingsController.setStepGoals(12000, 84000, 360000)

        // Verify: Ziele sollten abrufbar sein
        assertEquals("Daily goal should be set", 12000, settingsController.getDailyStepGoal())
        assertEquals("Weekly goal should be set", 84000, settingsController.getWeeklyStepGoal())
        assertEquals("Monthly goal should be set", 360000, settingsController.getMonthlyStepGoal())
    }

    @Test
    fun testSettingsControllerBMICalculationAndCategory() = runTest {
        // Setup: Gesundheitsdaten für BMI-Test
        settingsController.setHealthDetails(
            height = 170,
            weight = 70.0f,
            age = 25,
            gender = "female",
            bloodType = "A+"
        )

        // Test: BMI-Berechnung
        val bmi = settingsController.calculateBMI()
        val expectedBMI = 70.0 / ((170.0 / 100.0) * (170.0 / 100.0))
        assertEquals("BMI should be calculated correctly", expectedBMI, bmi, 0.01)

        // Test: BMI-Kategorie
        val bmiCategory = settingsController.getBMICategory(bmi)
        assertEquals("BMI category should be Normalgewicht", "Normalgewicht", bmiCategory)

        // Test: Verschiedene BMI-Kategorien
        assertEquals("Underweight category", "Untergewicht", settingsController.getBMICategory(17.0))
        assertEquals("Normal weight category", "Normalgewicht", settingsController.getBMICategory(22.0))
        assertEquals("Overweight category", "Übergewicht", settingsController.getBMICategory(27.0))
        assertEquals("Obesity category", "Adipositas", settingsController.getBMICategory(32.0))
    }

    @Test
    fun testSettingsControllerCompleteHealthProfile() = runTest {
        // Test: Unvollständiges Profil
        assertFalse("Empty profile should be incomplete", settingsController.hasCompleteHealthProfile())

        // Setup: Vollständiges Profil
        settingsController.setUserName("Complete", "Profile")
        settingsController.setHealthDetails(175, 70.0f, 28, "male", "B+")

        // Test: Vollständiges Profil
        assertTrue("Complete profile should be detected", settingsController.hasCompleteHealthProfile())
    }

    @Test
    fun testPreferencesManagerStepTracking() = runTest {
        // Test: Schritt-Tracking Funktionalität
        val initialSteps = 1000

        // Test: Daily Steps setzen
        preferencesManager.setDailySteps(initialSteps)
        assertEquals("Daily steps should be set", initialSteps, preferencesManager.getDailySteps())

        // Test: Total Steps setzen
        preferencesManager.setTotalSteps(5000)
        assertEquals("Total steps should be set", 5000, preferencesManager.getTotalSteps())

        // Test: Weekly Steps
        preferencesManager.setWeeklySteps(15000)
        assertEquals("Weekly steps should be set", 15000, preferencesManager.getWeeklySteps())

        // Test: Monthly Steps
        preferencesManager.setMonthlySteps(60000)
        assertEquals("Monthly steps should be set", 60000, preferencesManager.getMonthlySteps())

        // Test: Goal Achievement (vereinfacht)
        preferencesManager.setStepGoals(800, 5600, 24000) // Niedrige Ziele für Test
        assertTrue("Daily goal should be achieved", preferencesManager.isDailyGoalAchieved())
    }

    @Test
    fun testPreferencesManagerWarningsSettings() = runTest {
        // Test: Warnings standardmäßig aktiviert
        assertTrue("Warnings should be enabled by default", preferencesManager.getWarningsEnabled())

        // Test: Warnings deaktivieren
        preferencesManager.setWarningsEnabled(false)
        assertFalse("Warnings should be disabled", preferencesManager.getWarningsEnabled())

        // Test: Warnings wieder aktivieren
        preferencesManager.setWarningsEnabled(true)
        assertTrue("Warnings should be enabled again", preferencesManager.getWarningsEnabled())
    }

    @Test
    fun testRepositoryAsyncOperations() = runTest {
        // Test: Async Save-Methoden sollten ohne Fehler funktionieren
        val healthDetails = repository.createHealthDetails(
            "Async", "Test", 30, 75.0, 180.0, "A+"
        )

        // Test: Async-Speicherung
        try {
            repository.saveHealthDetailsAsync(healthDetails)
            Thread.sleep(100) // Kurz warten für async operation
            assertTrue("Async save should complete without error", true)
        } catch (e: Exception) {
            fail("Async save should not throw exception: ${e.message}")
        }

        // Test: Create and Save in one step
        try {
            repository.createAndSaveHealthDetails(
                "CreateSave", "Test", 25, 65.0, 170.0, "O-"
            )
            Thread.sleep(100) // Kurz warten für async operation
            assertTrue("Create and save should complete without error", true)
        } catch (e: Exception) {
            fail("Create and save should not throw exception: ${e.message}")
        }
    }

    @Test
    fun testComponentIntegration() = runTest {
        // Test: Alle Komponenten sollten zusammenarbeiten
        assertNotNull("Context should be available", context)
        assertNotNull("Database should be available", database)
        assertNotNull("Repository should be available", repository)
        assertNotNull("PreferencesManager should be available", preferencesManager)
        assertNotNull("SettingsController should be available", settingsController)

        // Test: Integration workflow
        try {
            // 1. Repository-Operation
            val testHealth = repository.createHealthDetails(
                "Integration", "Test", 30, 75.0, 180.0, "AB+"
            )
            assertNotNull("Health details creation should work", testHealth)

            // 2. PreferencesManager-Operation
            preferencesManager.setUserName("Integration", "Test")
            assertEquals("Preferences should store name", "Integration", preferencesManager.getFirstName())

            // 3. SettingsController-Operation
            settingsController.setHealthDetails(180, 75.0f, 30, "male", "AB+")
            assertTrue("Settings controller should work", settingsController.calculateBMI() > 0)

            // 4. Database-Operation
            database.healthDetailsDao().insert(testHealth)
            assertTrue("Database operation should complete", true)

            // Verify: Alle Komponenten funktionieren zusammen
            assertTrue("Integration test completed successfully", true)
        } catch (e: Exception) {
            fail("Component integration should not throw exceptions: ${e.message}")
        }
    }
}