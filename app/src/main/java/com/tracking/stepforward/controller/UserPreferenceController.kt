package com.tracking.stepforward.controller

import android.content.Context
import android.util.Log
import com.tracking.stepforward.repository.UserFitnessProfileRepository
import com.tracking.stepforward.repository.IUserFitnessProfileRepository
import com.tracking.stepforward.service.IUserSettingsManager
import com.tracking.stepforward.service.UserSettingsManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Controller-Implementierung für die Verwaltung von Benutzereinstellungen und Gesundheitsdaten.
 * Koordiniert zwischen SharedPreferences-Manager und Datenbank-Repository für eine
 * konsistente Datenhaltung und automatische Listener-Benachrichtigungen.
 *
 * @param context Der Android-Kontext für Zugriff auf Systemdienste und Datenbanken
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

    // Benutzerprofil-Verwaltung

    /**
     * Setzt den Namen des Benutzers und benachrichtigt Listener.
     *
     * @param firstName Der Vorname des Benutzers
     * @param lastName Der Nachname des Benutzers
     */
    override fun setUserName(firstName: String, lastName: String) {
        try {
            preferencesManager.setUserName(firstName, lastName)
            settingsChangeListener?.onUserProfileUpdated(firstName, lastName)
            Log.d(TAG, "User name updated: $firstName $lastName")
        } catch (e: Exception) {
            Log.e(TAG, "Error setting user name", e)
        }
    }

    /**
     * Gibt den gespeicherten Vornamen zurück.
     *
     * @return Der Vorname oder Standardwert falls nicht gesetzt
     */
    override fun getFirstName(): String {
        return preferencesManager.getFirstName()
    }

    /**
     * Gibt den gespeicherten Nachnamen zurück.
     *
     * @return Der Nachname oder Standardwert falls nicht gesetzt
     */
    override fun getLastName(): String {
        return preferencesManager.getLastName()
    }

    // Gesundheitsdaten-Verwaltung

    /**
     * Setzt die Gesundheitsdaten sowohl in SharedPreferences als auch in der Datenbank.
     * Berechnet automatisch den BMI und benachrichtigt Listener.
     *
     * @param height Die Körpergröße in Zentimetern
     * @param weight Das Körpergewicht in Kilogramm
     * @param age Das Alter in Jahren
     * @param gender Das Geschlecht
     * @param bloodType Die Blutgruppe
     */
    override fun setHealthDetails(height: Int, weight: Float, age: Int, gender: String, bloodType: String) {
        try {
            preferencesManager.setHealthDetails(height, weight, age, gender, bloodType)

            // Asynchrone Speicherung in der Datenbank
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

    /**
     * Gibt die gespeicherte Körpergröße zurück.
     *
     * @return Die Körpergröße in Zentimetern
     */
    override fun getHeight(): Int {
        return preferencesManager.getHeight()
    }

    /**
     * Gibt das gespeicherte Körpergewicht zurück.
     *
     * @return Das Körpergewicht in Kilogramm
     */
    override fun getWeight(): Float {
        return preferencesManager.getWeight()
    }

    /**
     * Gibt das gespeicherte Alter zurück.
     *
     * @return Das Alter in Jahren
     */
    override fun getAge(): Int {
        return preferencesManager.getAge()
    }

    /**
     * Gibt das gespeicherte Geschlecht zurück.
     *
     * @return Das Geschlecht als String
     */
    override fun getGender(): String {
        return preferencesManager.getGender()
    }

    /**
     * Gibt die gespeicherte Blutgruppe zurück.
     *
     * @return Die Blutgruppe als String
     */
    override fun getBloodType(): String {
        return preferencesManager.getBloodType()
    }

    /**
     * Berechnet den BMI basierend auf den gespeicherten Gesundheitsdaten.
     *
     * @return Der berechnete BMI-Wert
     */
    override fun calculateBMI(): Double {
        val height = getHeight().toDouble()
        val weight = getWeight().toDouble()
        return healthRepository.calculateBMI(weight, height)
    }

    // Ziel-Verwaltung

    /**
     * Setzt die Schrittziele und benachrichtigt Listener.
     *
     * @param dailyGoal Das tägliche Schrittziel
     * @param weeklyGoal Das wöchentliche Schrittziel
     * @param monthlyGoal Das monatliche Schrittziel
     */
    override fun setStepGoals(dailyGoal: Int, weeklyGoal: Int, monthlyGoal: Int) {
        try {
            preferencesManager.setStepGoals(dailyGoal, weeklyGoal, monthlyGoal)
            settingsChangeListener?.onGoalsUpdated(dailyGoal, weeklyGoal, monthlyGoal)
            Log.d(TAG, "Step goals updated: Daily=$dailyGoal, Weekly=$weeklyGoal, Monthly=$monthlyGoal")
        } catch (e: Exception) {
            Log.e(TAG, "Error setting step goals", e)
        }
    }

    /**
     * Gibt das aktuelle tägliche Schrittziel zurück.
     *
     * @return Das tägliche Schrittziel
     */
    override fun getDailyStepGoal(): Int {
        return preferencesManager.getDailyStepGoal()
    }

    /**
     * Gibt das aktuelle wöchentliche Schrittziel zurück.
     *
     * @return Das wöchentliche Schrittziel
     */
    override fun getWeeklyStepGoal(): Int {
        return preferencesManager.getWeeklyStepGoal()
    }

    /**
     * Gibt das aktuelle monatliche Schrittziel zurück.
     *
     * @return Das monatliche Schrittziel
     */
    override fun getMonthlyStepGoal(): Int {
        return preferencesManager.getMonthlyStepGoal()
    }

    // Achievement-Verwaltung

    /**
     * Gibt das aktuelle Benutzerlevel zurück.
     *
     * @return Das aktuelle Level
     */
    override fun getUserLevel(): Int {
        return preferencesManager.getUserLevel()
    }

    /**
     * Gibt die aktuelle Streak zurück.
     *
     * @return Die Anzahl aufeinanderfolgender erfolgreicher Tage
     */
    override fun getCurrentStreak(): Int {
        return preferencesManager.getCurrentStreak()
    }

    /**
     * Gibt die längste erreichte Streak zurück.
     *
     * @return Die längste Streak in Tagen
     */
    override fun getLongestStreak(): Int {
        return preferencesManager.getLongestStreak()
    }

    /**
     * Erstellt einen formatierten String mit Achievement-Informationen.
     *
     * @return Formatierter Text mit Level- und Streak-Daten
     */
    override fun getAchievementsText(): String {
        val level = getUserLevel()
        val currentStreak = getCurrentStreak()
        val longestStreak = getLongestStreak()
        return "Level: $level | Current Streak: $currentStreak days | Best Streak: $longestStreak days"
    }

    // Einstellungs-Verwaltung

    /**
     * Aktiviert oder deaktiviert Warnmeldungen und benachrichtigt Listener.
     *
     * @param enabled true um Warnungen zu aktivieren, false um sie zu deaktivieren
     */
    override fun setWarningsEnabled(enabled: Boolean) {
        try {
            preferencesManager.setWarningsEnabled(enabled)
            settingsChangeListener?.onWarningsSettingChanged(enabled)
            Log.d(TAG, "Warnings setting updated: $enabled")
        } catch (e: Exception) {
            Log.e(TAG, "Error setting warnings", e)
        }
    }

    /**
     * Gibt zurück, ob Warnmeldungen aktiviert sind.
     *
     * @return true wenn Warnungen aktiviert sind, sonst false
     */
    override fun getWarningsEnabled(): Boolean {
        return preferencesManager.getWarningsEnabled()
    }

    // Validierung

    /**
     * Validiert die Gesundheitsdaten auf Vollständigkeit und gültige Wertebereiche.
     *
     * @param firstName Der zu validierende Vorname
     * @param lastName Der zu validierende Nachname
     * @param age Das zu validierende Alter (1-150 Jahre)
     * @param weight Das zu validierende Gewicht (1-500 kg)
     * @param height Die zu validierende Größe (50-250 cm)
     * @param bloodType Die zu validierende Blutgruppe
     * @return true wenn alle Daten gültig sind, sonst false
     */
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

    /**
     * Validiert die Schrittziele auf Korrektheit und logische Konsistenz.
     * Überprüft, ob wöchentliche und monatliche Ziele zu den täglichen passen.
     *
     * @param dailyGoal Das tägliche Ziel (1.000-50.000 Schritte)
     * @param weeklyGoal Das wöchentliche Ziel (mindestens 7x täglich)
     * @param monthlyGoal Das monatliche Ziel (mindestens 30x täglich)
     * @return true wenn alle Ziele gültig und konsistent sind, sonst false
     */
    override fun validateStepGoals(dailyGoal: Int, weeklyGoal: Int, monthlyGoal: Int): Boolean {
        return dailyGoal in MIN_DAILY_GOAL..MAX_DAILY_GOAL &&
                weeklyGoal >= dailyGoal * 7 &&
                monthlyGoal >= dailyGoal * 30
    }

    // Listener-Verwaltung

    /**
     * Registriert einen Listener für Einstellungsänderungen.
     *
     * @param listener Der zu registrierende Listener oder null zum Entfernen
     */
    override fun setOnSettingsChangeListener(listener: IUserPreferenceController.OnSettingsChangeListener?) {
        this.settingsChangeListener = listener
    }

    /**
     * Lädt alle gespeicherten Einstellungen und benachrichtigt den Listener.
     * Nützlich für die Initialisierung der UI mit aktuellen Werten.
     */
    override fun loadAllSettings() {
        try {
            val bmi = calculateBMI()
            if (bmi > 0) {
                settingsChangeListener?.onBMICalculated(bmi)
            }

            settingsChangeListener?.onGoalsUpdated(
                getDailyStepGoal(),
                getWeeklyStepGoal(),
                getMonthlyStepGoal()
            )

            settingsChangeListener?.onUserProfileUpdated(
                getFirstName(),
                getLastName()
            )

            settingsChangeListener?.onWarningsSettingChanged(getWarningsEnabled())

            Log.d(TAG, "All settings loaded successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Error loading settings", e)
        }
    }

    /**
     * Überprüft, ob alle erforderlichen Gesundheitsdaten vollständig vorhanden sind.
     *
     * @return true wenn das Gesundheitsprofil vollständig ausgefüllt ist, sonst false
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
     * Gibt eine BMI-Bewertung als deutschen String zurück.
     *
     * @param bmi Der BMI-Wert zur Kategorisierung
     * @return Die BMI-Kategorie als deutscher Text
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