package com.example.stepforward_snapshot_10.controller

/**
 * Interface für die Settings-Controller-Funktionalität.
 * Definiert die Methoden zur Verwaltung von Einstellungen und Gesundheitsdaten.
 */
interface IUserPreferenceController {

    /**
     * Interface für Callbacks bei Settings-Änderungen
     */
    interface OnSettingsChangeListener {
        fun onBMICalculated(bmi: Double)
        fun onGoalsUpdated(dailyGoal: Int, weeklyGoal: Int, monthlyGoal: Int)
        fun onUserProfileUpdated(firstName: String, lastName: String)
        fun onHealthDetailsUpdated()
        fun onWarningsSettingChanged(enabled: Boolean)
    }

    // User Profile Management
    /**
     * Setzt den Namen des Benutzers
     */
    fun setUserName(firstName: String, lastName: String)

    /**
     * Gibt den Vornamen des Benutzers zurück
     */
    fun getFirstName(): String

    /**
     * Gibt den Nachnamen des Benutzers zurück
     */
    fun getLastName(): String

    // Health Details Management
    /**
     * Setzt die Gesundheitsdaten des Benutzers
     */
    fun setHealthDetails(height: Int, weight: Float, age: Int, gender: String, bloodType: String)

    /**
     * Gibt die Größe des Benutzers zurück
     */
    fun getHeight(): Int

    /**
     * Gibt das Gewicht des Benutzers zurück
     */
    fun getWeight(): Float

    /**
     * Gibt das Alter des Benutzers zurück
     */
    fun getAge(): Int

    /**
     * Gibt das Geschlecht des Benutzers zurück
     */
    fun getGender(): String

    /**
     * Gibt die Blutgruppe des Benutzers zurück
     */
    fun getBloodType(): String

    /**
     * Berechnet den BMI basierend auf den gespeicherten Gesundheitsdaten
     */
    fun calculateBMI(): Double

    // Goals Management
    /**
     * Setzt die Schrittziele (täglich, wöchentlich, monatlich)
     */
    fun setStepGoals(dailyGoal: Int, weeklyGoal: Int, monthlyGoal: Int)

    /**
     * Gibt das tägliche Schrittziel zurück
     */
    fun getDailyStepGoal(): Int

    /**
     * Gibt das wöchentliche Schrittziel zurück
     */
    fun getWeeklyStepGoal(): Int

    /**
     * Gibt das monatliche Schrittziel zurück
     */
    fun getMonthlyStepGoal(): Int

    // Achievements Management
    /**
     * Gibt das aktuelle Level des Benutzers zurück
     */
    fun getUserLevel(): Int

    /**
     * Gibt die aktuelle Streak zurück
     */
    fun getCurrentStreak(): Int

    /**
     * Gibt die längste Streak zurück
     */
    fun getLongestStreak(): Int

    /**
     * Gibt einen formatierten String mit Achievements zurück
     */
    fun getAchievementsText(): String

    // Settings Management
    /**
     * Setzt die Warnungen als aktiviert/deaktiviert
     */
    fun setWarningsEnabled(enabled: Boolean)

    /**
     * Gibt zurück, ob Warnungen aktiviert sind
     */
    fun getWarningsEnabled(): Boolean

    // Validation
    /**
     * Validiert die Gesundheitsdaten auf Vollständigkeit und Korrektheit
     */
    fun validateHealthDetails(
        firstName: String,
        lastName: String,
        age: Int,
        weight: Float,
        height: Int,
        bloodType: String
    ): Boolean

    /**
     * Validiert die Schrittziele auf Korrektheit
     */
    fun validateStepGoals(dailyGoal: Int, weeklyGoal: Int, monthlyGoal: Int): Boolean

    // Listener Management
    /**
     * Registriert einen Listener für Settings-Änderungen
     */
    fun setOnSettingsChangeListener(listener: OnSettingsChangeListener?)

    /**
     * Lädt alle Settings-Daten und benachrichtigt den Listener
     */
    fun loadAllSettings()
}