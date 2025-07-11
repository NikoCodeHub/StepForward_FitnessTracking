package com.tracking.stepforward.controller

import androidx.lifecycle.LiveData
import com.tracking.stepforward.data.fitnessMilestones.FitnessMilestone

/**
 * Interface für die Verwaltung von Fitness-Meilensteinen und Erfolgen.
 * Definiert Methoden zum Abrufen, Freischalten und Verwalten von Achievements
 * basierend auf verschiedenen Fitness-Aktivitäten und Zielerreichungen.
 */
interface IFitnessMilestoneController {

    // Daten-Abfrage Methoden

    /**
     * Ruft alle verfügbaren Achievements ab.
     *
     * @return LiveData mit der Liste aller Achievements (freigeschaltet und gesperrt)
     */
    fun getAllAchievements(): LiveData<List<FitnessMilestone>>

    /**
     * Ruft nur die bereits freigeschalteten Achievements ab.
     *
     * @return LiveData mit der Liste der freigeschalteten Achievements
     */
    fun getUnlockedAchievements(): LiveData<List<FitnessMilestone>>

    /**
     * Ruft nur die noch gesperrten Achievements ab.
     *
     * @return LiveData mit der Liste der noch nicht erreichten Achievements
     */
    fun getLockedAchievements(): LiveData<List<FitnessMilestone>>

    /**
     * Ruft die Anzahl der freigeschalteten Achievements ab.
     *
     * @return LiveData mit der Gesamtzahl der erreichten Achievements
     */
    fun getUnlockedAchievementCount(): LiveData<Int>

    // Achievement-Freischaltung basierend auf Aktionen

    /**
     * Prüft und schaltet Achievements basierend auf der Gesamtschrittzahl frei.
     * Überprüft alle schritt-basierten Meilensteine gegen die aktuelle Gesamtzahl.
     *
     * @param totalSteps Die Gesamtanzahl der bisher gelaufenen Schritte
     */
    fun checkAndUnlockStepAchievements(totalSteps: Int)

    /**
     * Prüft und schaltet Achievements basierend auf Aktivitäts-Streaks frei.
     * Überprüft Meilensteine für aufeinanderfolgende Tage mit erreichtem Tagesziel.
     *
     * @param currentStreak Die aktuelle Anzahl aufeinanderfolgender erfolgreicher Tage
     */
    fun checkAndUnlockStreakAchievements(currentStreak: Int)

    // Manuelle Achievement-Verwaltung

    /**
     * Schaltet ein Achievement manuell anhand der ID frei.
     * Nützlich für spezielle Events oder administrative Zwecke.
     *
     * @param achievementId Die eindeutige ID des freizuschaltenden Achievements
     */
    fun unlockAchievementManually(achievementId: Int)

    /**
     * Schaltet ein Achievement manuell anhand des Titels frei.
     * Alternative zur ID-basierten Freischaltung für lesbareren Code.
     *
     * @param title Der exakte Titel des freizuschaltenden Achievements
     */
    fun unlockAchievementByTitle(title: String)

    // Achievement-Erstellung und -Bearbeitung

    /**
     * Fügt ein neues Achievement zur Datenbank hinzu.
     *
     * @param fitnessMilestone Das neue Achievement-Objekt mit allen notwendigen Daten
     */
    fun addNewAchievement(fitnessMilestone: FitnessMilestone)

    /**
     * Fügt mehrere Achievements gleichzeitig zur Datenbank hinzu.
     * Effiziente Batch-Operation für die Initialisierung oder größere Updates.
     *
     * @param fitnessMilestones Die Liste der hinzuzufügenden Achievements
     */
    fun addMultipleAchievements(fitnessMilestones: List<FitnessMilestone>)

    /**
     * Aktualisiert ein bestehendes Achievement in der Datenbank.
     *
     * @param fitnessMilestone Das Achievement mit den aktualisierten Daten
     */
    fun updateAchievement(fitnessMilestone: FitnessMilestone)

    // Synchrone Methoden für interne Verwendung

    /**
     * Synchrone Abfrage eines Achievements anhand des Titels.
     * Für interne Verwendung in Coroutinen oder Tests.
     *
     * @param title Der Titel des gesuchten Achievements
     * @return Das gefundene Achievement oder null falls nicht vorhanden
     */
    suspend fun getAchievementByTitle(title: String): FitnessMilestone?

    /**
     * Synchrone Abfrage aller Achievements.
     * Für interne Verwendung in Coroutinen oder Tests ohne LiveData-Overhead.
     *
     * @return Liste aller Achievements zum Zeitpunkt des Aufrufs
     */
    suspend fun getAllAchievementsSync(): List<FitnessMilestone>
}