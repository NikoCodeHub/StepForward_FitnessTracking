package com.tracking.stepforward.repository

import androidx.lifecycle.LiveData
import com.tracking.stepforward.data.fitnessMilestones.FitnessMilestone

/**
 * Interface für das Fitness-Meilenstein Repository zur Verwaltung von Achievements.
 * Bietet sowohl reaktive LiveData-Operationen als auch synchrone Suspend-Funktionen.
 * Ermöglicht lose Kopplung und Testbarkeit durch Abstraktion der Datenschicht.
 */
interface IFitnessMilestoneRepository {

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
     * Lädt alle Achievements synchron.
     *
     * @return Liste aller FitnessMilestone-Objekte
     */
    suspend fun getAllAchievementsSync(): List<FitnessMilestone>

    /**
     * Lädt die Anzahl freigeschalteter Achievements synchron.
     *
     * @return Anzahl der freigeschalteten Achievements
     */
    suspend fun getUnlockedAchievementCountSync(): Int

    /**
     * Sucht ein Achievement anhand des Titels.
     *
     * @param title Titel des gesuchten Achievements
     * @return FitnessMilestone-Objekt oder null falls nicht gefunden
     */
    suspend fun getAchievementByTitle(title: String): FitnessMilestone?

    /**
     * Ermittelt neu freigeschaltete Achievements basierend auf aktueller Schrittanzahl.
     *
     * @param steps Aktuelle Schrittanzahl für Achievement-Prüfung
     * @return Liste der neu freigeschalteten FitnessMilestone-Objekte
     */
    suspend fun getNewlyUnlockedAchievements(steps: Int): List<FitnessMilestone>

    /**
     * Schaltet ein Achievement anhand der ID frei.
     *
     * @param achievementId ID des freizuschaltenden Achievements
     * @param timestamp Zeitstempel der Freischaltung
     */
    suspend fun unlockAchievement(achievementId: Int, timestamp: Long)

    /**
     * Schaltet ein Achievement anhand des Titels frei.
     *
     * @param title Titel des freizuschaltenden Achievements
     * @param timestamp Zeitstempel der Freischaltung
     * @return Anzahl der betroffenen Datensätze
     */
    suspend fun unlockAchievementByTitle(title: String, timestamp: Long): Int

    /**
     * Fügt ein neues Achievement in die Datenbank ein.
     *
     * @param fitnessMilestone Das einzufügende FitnessMilestone-Objekt
     */
    suspend fun insertAchievement(fitnessMilestone: FitnessMilestone)

    /**
     * Fügt mehrere Achievements in die Datenbank ein.
     *
     * @param fitnessMilestones Liste der einzufügenden FitnessMilestone-Objekte
     */
    suspend fun insertAllAchievements(fitnessMilestones: List<FitnessMilestone>)

    /**
     * Aktualisiert ein bestehendes Achievement in der Datenbank.
     *
     * @param fitnessMilestone Das zu aktualisierende FitnessMilestone-Objekt
     */
    suspend fun updateAchievement(fitnessMilestone: FitnessMilestone)
}