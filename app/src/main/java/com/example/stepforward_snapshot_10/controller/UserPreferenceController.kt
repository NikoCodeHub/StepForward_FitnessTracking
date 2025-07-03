package com.example.stepforward_snapshot_10.controller

import android.content.Context
import android.util.Log
import com.example.stepforward_snapshot_10.repository.UserFitnessProfileRepository
import com.example.stepforward_snapshot_10.repository.IUserFitnessProfileRepository
import com.example.stepforward_snapshot_10.service.IUserSettingsManager
import com.example.stepforward_snapshot_10.service.UserSettingsManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Controller-Implementierung für die Verwaltung von Einstellungen und Gesundheitsdaten.
 * Koordiniert zwischen PreferencesManager und HealthDetailsRepository.
 */
class UserPreferenceController(context: Context) : IUserPreferenceController {

    private val preferencesManager: IUserSettingsManager = UserSettingsManager(context)
    private val healthRepository: IUserFitnessProfileRepository = UserFitnessProfileRepository(context)
    private val ioScope = CoroutineScope(Dispatchers.IO)

    private var settingsChangeListener: IUserPreferenceController.OnSettingsChangeListener? = null

    private companion object {
        private const val TAG = "SettingsController"
        private const val MIN_AGE = 1
        private const val MAX_AGE = 150
        private const val MIN_WEIGHT = 1f
        private const val MAX_WEIGHT = 500f
        private const val MIN_HEIGHT = 50
        private const val MAX_HEIGHT = 250
        private const val MIN_DAILY_GOAL = 1000
        private const val MAX_DAILY_GOAL = 50000
    }

    // User Profile Management
    override fun setUserName(firstName: String, lastName: String) {
        try {
            preferencesManager.setUserName(firstName, lastName)
            settingsChangeListener?.onUserProfileUpdated(firstName, lastName)
            Log.d(TAG, "User name updated: $firstName $lastName")
        } catch (e: Exception) {
            Log.e(TAG, "Error setting user name", e)
        }
    }

    override fun getFirstName(): String {
        return preferencesManager.getFirstName()
    }

    override fun getLastName(): String {
        return preferencesManager.getLastName()
    }

    // Health Details Management
    override fun setHealthDetails(height: Int, weight: Float, age: Int, gender: String, bloodType: String) {
        try {
            // Speichere in SharedPreferences
            preferencesManager.setHealthDetails(height, weight, age, gender, bloodType)

            // Speichere auch in der Datenbank
            ioScope.launch {
                val healthDetails = healthRepository.createHealthDetails(
                    firstName = getFirstName(),
                    lastName = getLastName(),
                    age = age,
                    weight = weight.toDouble(),
                    height = height.toDouble(),
                    bloodType = bloodType
                )
                healthRepository.saveHealthDetails(healthDetails)
            }

            // Benachrichtige Listener
            settingsChangeListener?.onHealthDetailsUpdated()
            val bmi = calculateBMI()
            if (bmi > 0) {
                settingsChangeListener?.onBMICalculated(bmi)
            }

            Log.d(TAG, "Health details updated successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Error setting health details", e)
        }
    }

    override fun getHeight(): Int {
        return preferencesManager.getHeight()
    }

    override fun getWeight(): Float {
        return preferencesManager.getWeight()
    }

    override fun getAge(): Int {
        return preferencesManager.getAge()
    }

    override fun getGender(): String {
        return preferencesManager.getGender()
    }

    override fun getBloodType(): String {
        return preferencesManager.getBloodType()
    }

    override fun calculateBMI(): Double {
        val height = getHeight().toDouble()
        val weight = getWeight().toDouble()
        return healthRepository.calculateBMI(weight, height)
    }

    // Goals Management
    override fun setStepGoals(dailyGoal: Int, weeklyGoal: Int, monthlyGoal: Int) {
        try {
            preferencesManager.setStepGoals(dailyGoal, weeklyGoal, monthlyGoal)
            settingsChangeListener?.onGoalsUpdated(dailyGoal, weeklyGoal, monthlyGoal)
            Log.d(TAG, "Step goals updated: Daily=$dailyGoal, Weekly=$weeklyGoal, Monthly=$monthlyGoal")
        } catch (e: Exception) {
            Log.e(TAG, "Error setting step goals", e)
        }
    }

    override fun getDailyStepGoal(): Int {
        return preferencesManager.getDailyStepGoal()
    }

    override fun getWeeklyStepGoal(): Int {
        return preferencesManager.getWeeklyStepGoal()
    }

    override fun getMonthlyStepGoal(): Int {
        return preferencesManager.getMonthlyStepGoal()
    }

    // Achievements Management
    override fun getUserLevel(): Int {
        return preferencesManager.getUserLevel()
    }

    override fun getCurrentStreak(): Int {
        return preferencesManager.getCurrentStreak()
    }

    override fun getLongestStreak(): Int {
        return preferencesManager.getLongestStreak()
    }

    override fun getAchievementsText(): String {
        val level = getUserLevel()
        val currentStreak = getCurrentStreak()
        val longestStreak = getLongestStreak()
        return "Level: $level | Current Streak: $currentStreak days | Best Streak: $longestStreak days"
    }

    // Settings Management
    override fun setWarningsEnabled(enabled: Boolean) {
        try {
            preferencesManager.setWarningsEnabled(enabled)
            settingsChangeListener?.onWarningsSettingChanged(enabled)
            Log.d(TAG, "Warnings setting updated: $enabled")
        } catch (e: Exception) {
            Log.e(TAG, "Error setting warnings", e)
        }
    }

    override fun getWarningsEnabled(): Boolean {
        return preferencesManager.getWarningsEnabled()
    }

    // Validation
    override fun validateHealthDetails(
        firstName: String,
        lastName: String,
        age: Int,
        weight: Float,
        height: Int,
        bloodType: String
    ): Boolean {
        return firstName.isNotBlank() &&
                lastName.isNotBlank() &&
                age in MIN_AGE..MAX_AGE &&
                weight in MIN_WEIGHT..MAX_WEIGHT &&
                height in MIN_HEIGHT..MAX_HEIGHT &&
                bloodType.isNotBlank()
    }

    override fun validateStepGoals(dailyGoal: Int, weeklyGoal: Int, monthlyGoal: Int): Boolean {
        return dailyGoal in MIN_DAILY_GOAL..MAX_DAILY_GOAL &&
                weeklyGoal >= dailyGoal * 7 &&
                monthlyGoal >= dailyGoal * 30
    }

    // Listener Management
    override fun setOnSettingsChangeListener(listener: IUserPreferenceController.OnSettingsChangeListener?) {
        this.settingsChangeListener = listener
    }

    override fun loadAllSettings() {
        try {
            // Lade und benachrichtige über BMI
            val bmi = calculateBMI()
            if (bmi > 0) {
                settingsChangeListener?.onBMICalculated(bmi)
            }

            // Lade und benachrichtige über Ziele
            settingsChangeListener?.onGoalsUpdated(
                getDailyStepGoal(),
                getWeeklyStepGoal(),
                getMonthlyStepGoal()
            )

            // Lade und benachrichtige über Benutzerprofil
            settingsChangeListener?.onUserProfileUpdated(
                getFirstName(),
                getLastName()
            )

            // Lade und benachrichtige über Warnungen
            settingsChangeListener?.onWarningsSettingChanged(getWarningsEnabled())

            Log.d(TAG, "All settings loaded successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Error loading settings", e)
        }
    }

    /**
     * Hilfsmethode: Überprüft, ob alle erforderlichen Gesundheitsdaten vorhanden sind
     */
    fun hasCompleteHealthProfile(): Boolean {
        return getFirstName().isNotBlank() &&
                getLastName().isNotBlank() &&
                getAge() > 0 &&
                getWeight() > 0 &&
                getHeight() > 0 &&
                getBloodType().isNotBlank()
    }

    /**
     * Hilfsmethode: Gibt eine BMI-Bewertung als String zurück
     */
    fun getBMICategory(bmi: Double): String {
        return when {
            bmi < 18.5 -> "Untergewicht"
            bmi < 25 -> "Normalgewicht"
            bmi < 30 -> "Übergewicht"
            else -> "Adipositas"
        }
    }
}