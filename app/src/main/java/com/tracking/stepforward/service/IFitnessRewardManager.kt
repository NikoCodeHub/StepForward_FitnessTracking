package com.tracking.stepforward.service

import androidx.lifecycle.LiveData
import com.tracking.stepforward.data.fitnessMilestones.FitnessMilestone

/**
 * Interface für Fitness-Belohnungs-Manager zur Verwaltung des Achievement-Systems.
 * Definiert Operationen für Achievement-Abfragen, automatische Freischaltung und Ziel-Verwaltung.
 * Ermöglicht lose Kopplung und Testbarkeit durch Abstraktion der Belohnungslogik.
 */
interface IFitnessRewardManager {

    /**
     * Lädt alle Achievements als LiveData.
     *
     * @return LiveData mit Liste aller FitnessMilestone-Objekte
     */
    fun getAllAchievements(): LiveData<List<FitnessMilestone>>

    /**
     * Lädt alle freigeschalteten Achievements als LiveData.
     *
     * @return LiveData mit Liste der freigeschalteten FitnessMilestone-Objekte
     */
    fun getUnlockedAchievements(): LiveData<List<FitnessMilestone>>

    /**
     * Lädt alle gesperrten Achievements als LiveData.
     *
     * @return LiveData mit Liste der gesperrten FitnessMilestone-Objekte
     */
    fun getLockedAchievements(): LiveData<List<FitnessMilestone>>

    /**
     * Lädt die Anzahl freigeschalteter Achievements als LiveData.
     *
     * @return LiveData mit Anzahl der freigeschalteten Achievements
     */
    fun getUnlockedAchievementCount(): LiveData<Int>

    /**
     * Prüft automatisch neue Achievements basierend auf Gesamtschrittzahl.
     * Schaltet gefundene Achievements frei und zeigt Benachrichtigungen an.
     *
     * @param totalSteps Aktuelle Gesamtschrittzahl für Achievement-Prüfung
     */
    fun checkForNewAchievements(totalSteps: Int)

    /**
     * Prüft Streak-basierte Achievements mit dynamischen Benutzerzielen.
     * Berücksichtigt benutzerdefinierte Tages-, Wochen- und Monatsziele.
     *
     * @param currentStreak Aktuelle Streak-Länge in Tagen
     */
    fun checkStreakAchievements(currentStreak: Int)

    /**
     * Prüft zielbasierte Achievements gegen benutzerdefinierte Ziele.
     * Vergleicht aktuelle Schritte mit den entsprechenden Zeitraum-Zielen.
     *
     * @param dailySteps Schritte des aktuellen Tages
     * @param weeklySteps Schritte der aktuellen Woche
     * @param monthlySteps Schritte des aktuellen Monats
     */
    fun checkGoalBasedAchievements(dailySteps: Int, weeklySteps: Int, monthlySteps: Int)

    /**
     * Lädt das benutzerdefinierte tägliche Schrittziel.
     *
     * @return Tägliches Schrittziel in Schritten
     */
    fun getDailyStepGoal(): Int

    /**
     * Lädt das benutzerdefinierte wöchentliche Schrittziel.
     *
     * @return Wöchentliches Schrittziel in Schritten
     */
    fun getWeeklyStepGoal(): Int

    /**
     * Lädt das benutzerdefinierte monatliche Schrittziel.
     *
     * @return Monatliches Schrittziel in Schritten
     */
    fun getMonthlyStepGoal(): Int
}