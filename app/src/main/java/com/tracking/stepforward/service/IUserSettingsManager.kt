package com.tracking.stepforward.service

/**
 * Interface für Benutzerdaten-Manager zur Verwaltung von Profil-, Gesundheits- und Einstellungsdaten.
 * Definiert Operationen für persistente Speicherung von Benutzerprofilen, Zielen, Achievements und Schrittdaten.
 * Ermöglicht lose Kopplung und Testbarkeit durch Abstraktion der Settings-Verwaltung.
 */
interface IUserSettingsManager {

    // === Benutzerprofil ===

    /**
     * Speichert Vor- und Nachname des Benutzers.
     *
     * @param firstName Vorname des Benutzers
     * @param lastName Nachname des Benutzers
     */
    fun setUserName(firstName: String, lastName: String)

    /**
     * Lädt den Vornamen des Benutzers.
     *
     * @return Vorname oder Leerstring falls nicht gesetzt
     */
    fun getFirstName(): String

    /**
     * Lädt den Nachnamen des Benutzers.
     *
     * @return Nachname oder Leerstring falls nicht gesetzt
     */
    fun getLastName(): String

    // === Gesundheitsdaten ===

    /**
     * Speichert Gesundheitsdaten des Benutzers.
     *
     * @param height Körpergröße in Zentimetern
     * @param weight Gewicht in Kilogramm
     * @param age Alter in Jahren
     * @param gender Geschlecht als String
     * @param bloodType Blutgruppe (z.B. "A+", "O-")
     */
    fun setHealthDetails(height: Int, weight: Float, age: Int, gender: String, bloodType: String)

    /**
     * Lädt die Körpergröße des Benutzers.
     *
     * @return Körpergröße in Zentimetern, 0 falls nicht gesetzt
     */
    fun getHeight(): Int

    /**
     * Lädt das Gewicht des Benutzers.
     *
     * @return Gewicht in Kilogramm, 0.0 falls nicht gesetzt
     */
    fun getWeight(): Float

    /**
     * Lädt das Alter des Benutzers.
     *
     * @return Alter in Jahren, 0 falls nicht gesetzt
     */
    fun getAge(): Int

    /**
     * Lädt das Geschlecht des Benutzers.
     *
     * @return Geschlecht als String oder Leerstring falls nicht gesetzt
     */
    fun getGender(): String

    /**
     * Lädt die Blutgruppe des Benutzers.
     *
     * @return Blutgruppe oder Leerstring falls nicht gesetzt
     */
    fun getBloodType(): String

    // === Schrittziele ===

    /**
     * Speichert benutzerdefinierte Schrittziele für verschiedene Zeiträume.
     *
     * @param dailyGoal Tägliches Schrittziel
     * @param weeklyGoal Wöchentliches Schrittziel
     * @param monthlyGoal Monatliches Schrittziel
     */
    fun setStepGoals(dailyGoal: Int, weeklyGoal: Int, monthlyGoal: Int)

    /**
     * Lädt das tägliche Schrittziel.
     *
     * @return Tägliches Schrittziel, Standard-Fallback falls nicht gesetzt
     */
    fun getDailyStepGoal(): Int

    /**
     * Lädt das wöchentliche Schrittziel.
     *
     * @return Wöchentliches Schrittziel, Standard-Fallback falls nicht gesetzt
     */
    fun getWeeklyStepGoal(): Int

    /**
     * Lädt das monatliche Schrittziel.
     *
     * @return Monatliches Schrittziel, Standard-Fallback falls nicht gesetzt
     */
    fun getMonthlyStepGoal(): Int

    // === Achievement-System ===

    /**
     * Aktualisiert das Benutzerlevel.
     *
     * @param level Neues Benutzerlevel
     */
    fun updateUserLevel(level: Int)

    /**
     * Lädt das aktuelle Benutzerlevel.
     *
     * @return Aktuelles Level, 1 falls nicht gesetzt
     */
    fun getUserLevel(): Int

    /**
     * Aktualisiert die aktuelle Streak-Länge.
     *
     * @param streak Aktuelle Streak in Tagen
     */
    fun updateStreak(streak: Int)

    /**
     * Lädt die aktuelle Streak-Länge.
     *
     * @return Aktuelle Streak in Tagen, 0 falls nicht gesetzt
     */
    fun getCurrentStreak(): Int

    /**
     * Speichert die längste erreichte Streak.
     *
     * @param streak Längste Streak in Tagen
     */
    fun setLongestStreak(streak: Int)

    /**
     * Lädt die längste erreichte Streak.
     *
     * @return Längste Streak in Tagen, 0 falls nicht gesetzt
     */
    fun getLongestStreak(): Int

    // === App-Einstellungen ===

    /**
     * Aktiviert oder deaktiviert Benachrichtigungen.
     *
     * @param enabled true für aktivierte Benachrichtigungen
     */
    fun setWarningsEnabled(enabled: Boolean)

    /**
     * Prüft ob Benachrichtigungen aktiviert sind.
     *
     * @return true falls Benachrichtigungen aktiviert sind
     */
    fun getWarningsEnabled(): Boolean

    // === Schrittdaten-Verwaltung ===

    /**
     * Erfasst tägliche Schritte und aktualisiert Gesamtstatistiken.
     *
     * @param steps Anzahl der Schritte für den aktuellen Tag
     */
    fun recordDailySteps(steps: Int)

    /**
     * Lädt die Gesamtschrittzahl über alle Tage.
     *
     * @return Gesamtanzahl aller erfassten Schritte
     */
    fun getTotalSteps(): Int

    /**
     * Lädt die Schritte des aktuellen Tages.
     *
     * @return Schritte des aktuellen Tages
     */
    fun getDailySteps(): Int

    /**
     * Prüft ob das tägliche Schrittziel erreicht wurde.
     *
     * @return true falls tägliches Ziel erreicht
     */
    fun isDailyGoalAchieved(): Boolean

    /**
     * Prüft ob das wöchentliche Schrittziel erreicht wurde.
     *
     * @return true falls wöchentliches Ziel erreicht
     */
    fun isWeeklyGoalAchieved(): Boolean

    /**
     * Prüft ob das monatliche Schrittziel erreicht wurde.
     *
     * @return true falls monatliches Ziel erreicht
     */
    fun isMonthlyGoalAchieved(): Boolean

    /**
     * Setzt die Gesamtschrittzahl direkt.
     *
     * @param steps Neue Gesamtschrittzahl
     */
    fun setTotalSteps(steps: Int)

    /**
     * Setzt die Schritte des aktuellen Tages direkt.
     *
     * @param steps Schritte für den aktuellen Tag
     */
    fun setDailySteps(steps: Int)

    /**
     * Lädt die Schritte der aktuellen Woche.
     *
     * @return Schritte der aktuellen Woche
     */
    fun getWeeklySteps(): Int

    /**
     * Setzt die Schritte der aktuellen Woche direkt.
     *
     * @param steps Schritte für die aktuelle Woche
     */
    fun setWeeklySteps(steps: Int)

    /**
     * Lädt die Schritte des aktuellen Monats.
     *
     * @return Schritte des aktuellen Monats
     */
    fun getMonthlySteps(): Int

    /**
     * Setzt die Schritte des aktuellen Monats direkt.
     *
     * @param steps Schritte für den aktuellen Monat
     */
    fun setMonthlySteps(steps: Int)
}