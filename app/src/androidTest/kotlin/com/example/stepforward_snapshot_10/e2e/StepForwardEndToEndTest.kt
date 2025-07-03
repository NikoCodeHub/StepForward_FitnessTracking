package com.example.stepforward_snapshot_10.e2e

import android.content.Context
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.Observer
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.stepforward_snapshot_10.controller.FitnessMilestoneController
import com.example.stepforward_snapshot_10.controller.UserPreferenceController
import com.example.stepforward_snapshot_10.controller.DailyActivityController
import com.example.stepforward_snapshot_10.data.fitnessMilestones.FitnessMilestone
import com.example.stepforward_snapshot_10.data.fitnessMilestones.FitnessMilestoneDatabase
import com.example.stepforward_snapshot_10.data.userProfile.UserFitnessProfileDatabase
import com.example.stepforward_snapshot_10.data.dailyActivity.DailyActivityRecord
import com.example.stepforward_snapshot_10.data.dailyActivity.DailyActivityDatabase
import com.example.stepforward_snapshot_10.repository.FitnessMilestoneRepository
import com.example.stepforward_snapshot_10.repository.UserFitnessProfileRepository
import com.example.stepforward_snapshot_10.service.FitnessRewardManager
import com.example.stepforward_snapshot_10.service.UserSettingsManager
import com.example.stepforward_snapshot_10.service.ActivityTrackingManager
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
class StepForwardEndToEndTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    // Alle benötigten Komponenten
    private lateinit var context: Context

    // Databases
    private lateinit var dailyActivityDatabase: DailyActivityDatabase
    private lateinit var fitnessMilestoneDatabase: FitnessMilestoneDatabase
    private lateinit var healthDatabase: UserFitnessProfileDatabase

    // Repositories
    private lateinit var fitnessMilestoneRepository: FitnessMilestoneRepository
    private lateinit var healthRepository: UserFitnessProfileRepository

    // Services/Managers
    private lateinit var activityTrackingManager: ActivityTrackingManager
    private lateinit var fitnessRewardManager: FitnessRewardManager
    private lateinit var preferencesManager: UserSettingsManager

    // Controllers
    private lateinit var dailyActivityController: DailyActivityController
    private lateinit var fitnessMilestoneController: FitnessMilestoneController
    private lateinit var settingsController: UserPreferenceController

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()

        // Initialize databases (echte Databases für E2E)
        dailyActivityDatabase = DailyActivityDatabase.getDatabase(context)
        fitnessMilestoneDatabase = FitnessMilestoneDatabase.getDatabase(context)
        healthDatabase = UserFitnessProfileDatabase.getDatabase(context)

        // Initialize repositories
        fitnessMilestoneRepository = FitnessMilestoneRepository(fitnessMilestoneDatabase.achievementDao())
        healthRepository = UserFitnessProfileRepository(context)

        // Initialize services/managers
        activityTrackingManager = ActivityTrackingManager(context)
        fitnessRewardManager = FitnessRewardManager(context, fitnessMilestoneRepository)
        preferencesManager = UserSettingsManager(context)

        // Initialize controllers
        dailyActivityController = DailyActivityController(context, activityTrackingManager)
        fitnessMilestoneController = FitnessMilestoneController(fitnessMilestoneRepository, fitnessRewardManager)
        settingsController = UserPreferenceController(context)

        // Clean up test data
        cleanupTestData()
    }

    @After
    fun tearDown() {
        cleanupTestData()
    }

    private fun cleanupTestData() = runTest {
        // Clear SharedPreferences
        context.getSharedPreferences("step_forward_preferences", Context.MODE_PRIVATE)
            .edit().clear().apply()

        // Clear databases (optional - könnte Produktionsdaten beeinflussen)
        // In echten E2E-Tests würde man Test-spezifische Daten verwenden
    }

    @Test
    fun testCompleteUserOnboardingAndFirstDay() = runTest {
        // ==== SCHRITT 1: Neuer Benutzer - Onboarding ====

        // 1.1: Benutzer registriert sich mit Gesundheitsdaten
        val firstName = "TestUser"
        val lastName = "E2E"
        val age = 25
        val weight = 70.0f
        val height = 175
        val bloodType = "A+"

        // Validierung der Eingaben (wie in der UI)
        assertTrue(
            "User data should be valid",
            settingsController.validateHealthDetails(firstName, lastName, age, weight, height, bloodType)
        )

        // Speichere Benutzerdaten
        settingsController.setUserName(firstName, lastName)
        settingsController.setHealthDetails(height, weight, age, "male", bloodType)

        // Verify: Daten sollten gespeichert sein
        assertEquals("First name should be stored", firstName, settingsController.getFirstName())
        assertEquals("Last name should be stored", lastName, settingsController.getLastName())
        assertEquals("Age should be stored", age, settingsController.getAge())

        // 1.2: Benutzer setzt seine Ziele
        val dailyGoal = 10000
        val weeklyGoal = 70000
        val monthlyGoal = 300000

        assertTrue(
            "Goals should be valid",
            settingsController.validateStepGoals(dailyGoal, weeklyGoal, monthlyGoal)
        )

        settingsController.setStepGoals(dailyGoal, weeklyGoal, monthlyGoal)

        // Verify: Ziele sollten gespeichert sein
        assertEquals("Daily goal should be set", dailyGoal, settingsController.getDailyStepGoal())

        // 1.3: System erstellt Standard-Achievements
        val defaultAchievements = createDefaultAchievements()
        defaultAchievements.forEach { achievement ->
            fitnessMilestoneController.addNewAchievementSync(achievement)
        }

        // Verify: Achievements sollten erstellt sein
        val latch1 = CountDownLatch(1)
        var allFitnessMilestones: List<FitnessMilestone>? = null

        val fitnessMilestoneObserver = Observer<List<FitnessMilestone>> { achievements ->
            allFitnessMilestones = achievements
            latch1.countDown()
        }

        fitnessMilestoneRepository.getAllAchievements().observeForever(fitnessMilestoneObserver)
        assertTrue("Should receive achievements", latch1.await(3, TimeUnit.SECONDS))
        fitnessMilestoneRepository.getAllAchievements().removeObserver(fitnessMilestoneObserver)

        assertNotNull("Achievements should be loaded", allFitnessMilestones)
        assertTrue("Should have default achievements", allFitnessMilestones!!.isNotEmpty())

        println("✅ Onboarding completed - User: $firstName $lastName, Goals: $dailyGoal daily steps")
    }

    @Test
    fun testFullDayStepTrackingWithAchievements() = runTest {
        // Setup: Benutzer ist bereits onboarded
        setupCompleteUser()

        // ==== SCHRITT 2: Benutzer startet seinen ersten Tag ====

        // 2.1: Benutzer startet Step Tracking
        val trackingStarted = dailyActivityController.isCountingActive()
        assertNotNull("Step controller should be available", trackingStarted)

        // 2.2: Simuliere Schritt-Aufzeichnung über den Tag
        val morningSteps = 2500 // Morgendlicher Spaziergang
        val noonSteps = 3000    // Mittagspause
        val eveningSteps = 5000 // Abends joggen

        val morningTime = System.currentTimeMillis() - (8 * 60 * 60 * 1000) // 8h ago
        val noonTime = System.currentTimeMillis() - (4 * 60 * 60 * 1000)    // 4h ago
        val eveningTime = System.currentTimeMillis()                         // now

        // Speichere Schritte über StepManager (wie Sensor-Daten)
        activityTrackingManager.saveSteps(morningSteps, morningTime)
        Thread.sleep(200) // Warte auf async operation

        activityTrackingManager.saveSteps(noonSteps, noonTime)
        Thread.sleep(200)

        activityTrackingManager.saveSteps(eveningSteps, eveningTime)
        Thread.sleep(200)

        // 2.3: Prüfe tägliche Schritt-Summe
        val latch2 = CountDownLatch(1)
        var todaySteps: List<DailyActivityRecord>? = null

        val stepObserver = Observer<List<DailyActivityRecord>> { steps ->
            todaySteps = steps
            latch2.countDown()
        }

        activityTrackingManager.getTodayStepData().observeForever(stepObserver)
        assertTrue("Should receive today's steps", latch2.await(3, TimeUnit.SECONDS))
        activityTrackingManager.getTodayStepData().removeObserver(stepObserver)

        assertNotNull("Today steps should be available", todaySteps)
        val totalTodaySteps = todaySteps!!.sumOf { it.steps }

        println("✅ Step tracking - Total steps today: $totalTodaySteps")

        // 2.4: Prüfe Achievement-Freischaltungen
        // Erste Schritte Achievement (sollte mit 2500 Schritten freigeschaltet werden)
        fitnessMilestoneController.checkAndUnlockStepAchievementsSync(morningSteps)

        // Daily Goal Achievement (sollte mit 10500 Schritten freigeschaltet werden)
        fitnessMilestoneController.checkAndUnlockStepAchievementsSync(totalTodaySteps)

        // Goal-basierte Achievements prüfen
        fitnessMilestoneController.checkAndUnlockGoalAchievementsSync(
            dailySteps = totalTodaySteps,
            weeklySteps = totalTodaySteps, // Erster Tag = Weekly Steps
            monthlySteps = totalTodaySteps  // Erster Tag = Monthly Steps
        )

        // 2.5: Verify Achievements wurden freigeschaltet
        val latch3 = CountDownLatch(1)
        var unlockedFitnessMilestones: List<FitnessMilestone>? = null

        val unlockedObserver = Observer<List<FitnessMilestone>> { achievements ->
            unlockedFitnessMilestones = achievements?.filter { it.isUnlocked }
            latch3.countDown()
        }

        fitnessMilestoneRepository.getAllAchievements().observeForever(unlockedObserver)
        assertTrue("Should receive unlocked achievements", latch3.await(3, TimeUnit.SECONDS))
        fitnessMilestoneRepository.getAllAchievements().removeObserver(unlockedObserver)

        assertNotNull("Unlocked achievements should be available", unlockedFitnessMilestones)
        assertTrue("Should have unlocked achievements", unlockedFitnessMilestones!!.isNotEmpty())

        println("✅ Achievements unlocked: ${unlockedFitnessMilestones!!.size} achievements")

        // 2.6: Prüfe BMI-Berechnung und Gesundheits-Features
        val bmi = settingsController.calculateBMI()
        assertTrue("BMI should be calculated", bmi > 0)

        val bmiCategory = settingsController.getBMICategory(bmi)
        assertNotNull("BMI category should be determined", bmiCategory)

        println("✅ Health tracking - BMI: ${"%.1f".format(bmi)} ($bmiCategory)")
    }

    @Test
    fun testMultiDayProgressionWithStreaks() = runTest {
        // Setup: Benutzer mit vorherigen Daten
        setupCompleteUser()

        // ==== SCHRITT 3: Mehrere Tage Progression ====

        val dailyGoal = settingsController.getDailyStepGoal()

        // Simuliere 7 Tage mit unterschiedlicher Performance
        val weeklyPerformance = listOf(
            12000, // Tag 1: Ziel übertroffen
            8000,  // Tag 2: Ziel verfehlt
            11000, // Tag 3: Ziel übertroffen
            13000, // Tag 4: Ziel übertroffen
            9000,  // Tag 5: Ziel verfehlt
            15000, // Tag 6: Ziel übertroffen
            12000  // Tag 7: Ziel übertroffen
        )

        val baseTime = System.currentTimeMillis() - (7 * 24 * 60 * 60 * 1000) // 7 Tage zurück

        weeklyPerformance.forEachIndexed { index, steps ->
            val dayTime = baseTime + (index * 24 * 60 * 60 * 1000)

            // Speichere Schritte für den Tag
            activityTrackingManager.saveSteps(steps, dayTime)
            Thread.sleep(100)

            // Prüfe Achievement-Freischaltungen für den Tag
            fitnessMilestoneController.checkAndUnlockStepAchievementsSync(steps)

            // Simuliere Streak-Berechnung
            if (steps >= dailyGoal) {
                val currentStreak = preferencesManager.getCurrentStreak() + 1
                preferencesManager.updateStreak(currentStreak)
                preferencesManager.setLongestStreak(currentStreak)

                // Prüfe Streak-Achievements
                fitnessMilestoneController.checkAndUnlockStreakAchievementsSync(currentStreak)
            } else {
                preferencesManager.updateStreak(0) // Streak unterbrochen
            }

            println("Day ${index + 1}: $steps steps, Goal: $dailyGoal, Achieved: ${steps >= dailyGoal}")
        }

        // 3.1: Prüfe finale Streak-Werte
        val finalStreak = preferencesManager.getCurrentStreak()
        val longestStreak = preferencesManager.getLongestStreak()

        assertTrue("Should have final streak", finalStreak >= 0)
        assertTrue("Should have longest streak", longestStreak > 0)

        println("✅ Weekly progression - Current streak: $finalStreak, Best streak: $longestStreak")

        // 3.2: Prüfe wöchentliche Statistiken
        val weeklyTotal = weeklyPerformance.sum()
        val weeklyGoal = settingsController.getWeeklyStepGoal()
        val weeklyGoalAchieved = weeklyTotal >= weeklyGoal

        println("✅ Weekly stats - Total: $weeklyTotal, Goal: $weeklyGoal, Achieved: $weeklyGoalAchieved")

        // 3.3: Prüfe Level-System
        val userLevel = settingsController.getUserLevel()
        assertTrue("User should have a level", userLevel > 0)

        // 3.4: Prüfe Achievement-System Status
        val achievementText = settingsController.getAchievementsText()
        assertNotNull("Achievement text should be available", achievementText)
        assertTrue("Achievement text should contain level", achievementText.contains("Level"))

        println("✅ Achievement system - $achievementText")
    }

    @Test
    fun testSettingsManagementAndDataPersistence() = runTest {
        // Setup: Benutzer ist bereits aktiv
        setupCompleteUser()

        // ==== SCHRITT 4: Einstellungen-Management ====

        // 4.1: Benutzer ändert seine Ziele
        val newDailyGoal = 12000
        val newWeeklyGoal = 84000
        val newMonthlyGoal = 360000

        settingsController.setStepGoals(newDailyGoal, newWeeklyGoal, newMonthlyGoal)

        // Verify: Neue Ziele sollten gespeichert sein
        assertEquals("New daily goal should be set", newDailyGoal, settingsController.getDailyStepGoal())
        assertEquals("New weekly goal should be set", newWeeklyGoal, settingsController.getWeeklyStepGoal())
        assertEquals("New monthly goal should be set", newMonthlyGoal, settingsController.getMonthlyStepGoal())

        // 4.2: Benutzer aktualisiert Gesundheitsdaten
        val newWeight = 72.5f
        val newAge = 26

        settingsController.setHealthDetails(
            height = settingsController.getHeight(),
            weight = newWeight,
            age = newAge,
            gender = settingsController.getGender(),
            bloodType = settingsController.getBloodType()
        )

        // Verify: Neue Gesundheitsdaten sollten gespeichert sein
        assertEquals("New weight should be stored", newWeight, settingsController.getWeight(), 0.01f)
        assertEquals("New age should be stored", newAge, settingsController.getAge())

        // BMI sollte neu berechnet werden
        val updatedBMI = settingsController.calculateBMI()
        assertTrue("Updated BMI should be calculated", updatedBMI > 0)

        // 4.3: Benutzer ändert Benachrichtigungs-Einstellungen
        val initialWarnings = settingsController.getWarningsEnabled()
        settingsController.setWarningsEnabled(!initialWarnings)

        // Verify: Einstellung sollte geändert sein
        assertEquals("Warning setting should be toggled", !initialWarnings, settingsController.getWarningsEnabled())

        // 4.4: Prüfe Profil-Vollständigkeit
        assertTrue("Profile should be complete", settingsController.hasCompleteHealthProfile())

        println("✅ Settings management - Goals updated, health data updated, profile complete")
    }

    @Test
    fun testEndToEndWorkflowSimulation() = runTest {
        // ==== VOLLSTÄNDIGER E2E WORKFLOW ====

        println("🚀 Starting complete End-to-End workflow simulation...")

        // Phase 1: Onboarding
        println("\n📝 Phase 1: User Onboarding")
        val user = UserProfile(
            firstName = "Emma",
            lastName = "TestUser",
            age = 28,
            weight = 65.0f,
            height = 168,
            bloodType = "B+",
            dailyGoal = 8000
        )

        // Registrierung
        assertTrue("User data validation",
            settingsController.validateHealthDetails(user.firstName, user.lastName, user.age, user.weight, user.height, user.bloodType))

        settingsController.setUserName(user.firstName, user.lastName)
        settingsController.setHealthDetails(user.height, user.weight, user.age, "female", user.bloodType)
        settingsController.setStepGoals(user.dailyGoal, user.dailyGoal * 7, user.dailyGoal * 30)

        // Setup Achievements
        createDefaultAchievements().forEach { achievement ->
            fitnessMilestoneController.addNewAchievementSync(achievement)
        }

        println("✅ User ${user.firstName} ${user.lastName} registered with goal of ${user.dailyGoal} daily steps")

        // Phase 2: Aktive Nutzung über mehrere Tage
        println("\n🏃 Phase 2: Active Usage Simulation")
        val dailyActivities = listOf(
            DayActivity(1, 9500, "Great start!"),
            DayActivity(2, 6000, "Low activity day"),
            DayActivity(3, 10500, "Exceeded goal!"),
            DayActivity(4, 8200, "Met goal"),
            DayActivity(5, 7500, "Almost there"),
            DayActivity(6, 12000, "Excellent day!"),
            DayActivity(7, 8800, "Consistent effort")
        )

        var totalWeeklySteps = 0
        var daysGoalMet = 0
        var currentStreak = 0
        var maxStreak = 0

        dailyActivities.forEach { day ->
            // Simuliere tägliche Aktivität
            val dayTime = System.currentTimeMillis() - ((7 - day.dayNumber) * 24 * 60 * 60 * 1000)
            activityTrackingManager.saveSteps(day.steps, dayTime)

            totalWeeklySteps += day.steps

            // Achievement-Checks
            fitnessMilestoneController.checkAndUnlockStepAchievementsSync(day.steps)
            fitnessMilestoneController.checkAndUnlockGoalAchievementsSync(day.steps, totalWeeklySteps, totalWeeklySteps)

            // Streak-Management
            if (day.steps >= user.dailyGoal) {
                currentStreak++
                daysGoalMet++
                maxStreak = maxOf(maxStreak, currentStreak)
                preferencesManager.updateStreak(currentStreak)
                preferencesManager.setLongestStreak(maxStreak)

                // Streak Achievements
                fitnessMilestoneController.checkAndUnlockStreakAchievementsSync(currentStreak)
            } else {
                currentStreak = 0
                preferencesManager.updateStreak(0)
            }

            println("Day ${day.dayNumber}: ${day.steps} steps - ${day.note}")
            Thread.sleep(50) // Kurze Pause zwischen Tagen
        }

        // Phase 3: Wöchentliche Auswertung
        println("\n📊 Phase 3: Weekly Analytics")
        val weeklyGoal = settingsController.getWeeklyStepGoal()
        val weeklyGoalAchieved = totalWeeklySteps >= weeklyGoal
        val averageDailySteps = totalWeeklySteps / 7

        println("Weekly Summary:")
        println("- Total steps: $totalWeeklySteps")
        println("- Weekly goal: $weeklyGoal (${if (weeklyGoalAchieved) "✅ ACHIEVED" else "❌ MISSED"})")
        println("- Average daily: $averageDailySteps")
        println("- Days goal met: $daysGoalMet/7")
        println("- Best streak: $maxStreak days")

        // Phase 4: Achievement Status
        println("\n🏆 Phase 4: Achievement Status")
        val latch = CountDownLatch(1)
        var finalFitnessMilestones: List<FitnessMilestone>? = null

        val observer = Observer<List<FitnessMilestone>> { achievements ->
            finalFitnessMilestones = achievements
            latch.countDown()
        }

        fitnessMilestoneRepository.getAllAchievements().observeForever(observer)
        assertTrue("Should receive final achievements", latch.await(3, TimeUnit.SECONDS))
        fitnessMilestoneRepository.getAllAchievements().removeObserver(observer)

        val unlockedCount = finalFitnessMilestones?.count { it.isUnlocked } ?: 0
        val totalCount = finalFitnessMilestones?.size ?: 0

        println("Achievements unlocked: $unlockedCount/$totalCount")
        finalFitnessMilestones?.filter { it.isUnlocked }?.forEach { achievement ->
            println("🏆 ${achievement.title}: ${achievement.description}")
        }

        // Phase 5: Health Metrics
        println("\n💊 Phase 5: Health Metrics")
        val bmi = settingsController.calculateBMI()
        val bmiCategory = settingsController.getBMICategory(bmi)
        val profileComplete = settingsController.hasCompleteHealthProfile()

        println("Health Status:")
        println("- BMI: ${"%.1f".format(bmi)} ($bmiCategory)")
        println("- Profile complete: ${if (profileComplete) "✅ Yes" else "❌ No"}")
        println("- Current level: ${settingsController.getUserLevel()}")

        // Phase 6: Final Assertions
        println("\n✅ Phase 6: Final Verification")

        // Verify core functionality works
        assertTrue("User should have complete profile", profileComplete)
        assertTrue("Should have recorded weekly activity", totalWeeklySteps > 0)
        assertTrue("Should have unlocked some achievements", unlockedCount > 0)
        assertTrue("BMI should be calculated", bmi > 0)
        assertTrue("Should have user level", settingsController.getUserLevel() > 0)

        // Verify data persistence
        assertEquals("User name should persist", user.firstName, settingsController.getFirstName())
        assertEquals("Daily goal should persist", user.dailyGoal, settingsController.getDailyStepGoal())
        assertEquals("Weight should persist", user.weight, settingsController.getWeight(), 0.01f)

        println("\n🎉 End-to-End workflow completed successfully!")
        println("User ${user.firstName} ${user.lastName} has completed a full week of step tracking with achievements and health monitoring.")
    }

    // Helper Methods

    private fun setupCompleteUser() = runTest {
        settingsController.setUserName("TestUser", "E2E")
        settingsController.setHealthDetails(175, 70.0f, 25, "male", "A+")
        settingsController.setStepGoals(10000, 70000, 300000)

        createDefaultAchievements().forEach { achievement ->
            fitnessMilestoneController.addNewAchievementSync(achievement)
        }
    }

    private fun createDefaultAchievements(): List<FitnessMilestone> {
        return listOf(
            FitnessMilestone(
                title = "First Steps",
                description = "Take your first 1,000 steps",
                requiredSteps = 1000,
                iconResId = android.R.drawable.ic_menu_directions,
                level = 1
            ),
            FitnessMilestone(
                title = "Getting Started",
                description = "Complete 5,000 steps in a day",
                requiredSteps = 5000,
                iconResId = android.R.drawable.ic_menu_directions,
                level = 1
            ),
            FitnessMilestone(
                title = "Daily Goal Achieved",
                description = "Reach your daily step goal",
                requiredSteps = 10000,
                iconResId = android.R.drawable.ic_menu_directions,
                level = 2
            ),
            FitnessMilestone(
                title = "Consistent Stepper",
                description = "Maintain a 3-day streak",
                requiredSteps = 30000,
                iconResId = android.R.drawable.ic_menu_directions,
                level = 3
            ),
            FitnessMilestone(
                title = "Week Warrior",
                description = "Complete your weekly goal",
                requiredSteps = 70000,
                iconResId = android.R.drawable.ic_menu_directions,
                level = 4
            )
        )
    }

    // Data Classes für Test-Struktur
    private data class UserProfile(
        val firstName: String,
        val lastName: String,
        val age: Int,
        val weight: Float,
        val height: Int,
        val bloodType: String,
        val dailyGoal: Int
    )

    private data class DayActivity(
        val dayNumber: Int,
        val steps: Int,
        val note: String
    )
}