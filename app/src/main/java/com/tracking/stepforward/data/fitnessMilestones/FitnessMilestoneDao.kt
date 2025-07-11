package com.tracking.stepforward.data.fitnessMilestones

import androidx.lifecycle.LiveData
import androidx.room.*

/**
 * Data Access Object für Fitness-Meilensteine und Achievement-Verwaltung.
 * Bietet CRUD-Operationen und spezialisierte Abfragen für Achievement-Logik
 * mit verschiedenen Sortierungen und Filtermöglichkeiten.
 */
@Dao
interface FitnessMilestoneDao {

    /**
     * Fügt ein Achievement ein oder ersetzt es bei Konflikten.
     *
     * @param fitnessMilestone Das einzufügende Achievement
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(fitnessMilestone: FitnessMilestone)

    /**
     * Batch-Insert für mehrere Achievements mit REPLACE-Strategie.
     * Effizient für die Initialisierung oder Updates großer Achievement-Listen.
     *
     * @param fitnessMilestones Die Liste der einzufügenden Achievements
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(fitnessMilestones: List<FitnessMilestone>)

    /**
     * Aktualisiert ein bestehendes Achievement.
     *
     * @param fitnessMilestone Das zu aktualisierende Achievement
     */
    @Update
    suspend fun update(fitnessMilestone: FitnessMilestone)

    /**
     * Ruft alle Achievements sortiert nach Level und erforderlichen Schritten ab.
     * Sortierung: Einfachste Achievements (niedrigste Level und Schrittzahl) zuerst.
     *
     * @return LiveData mit der sortierten Liste aller Achievements
     */
    @Query("SELECT * FROM achievements ORDER BY level ASC, requiredSteps ASC")
    fun getAllAchievements(): LiveData<List<FitnessMilestone>>

    /**
     * Ruft nur freigeschaltete Achievements ab, sortiert nach Freischaltdatum.
     * Sortierung: Zuletzt freigeschaltete Achievements zuerst.
     *
     * @return LiveData mit der Liste der freigeschalteten Achievements
     */
    @Query("SELECT * FROM achievements WHERE isUnlocked = 1 ORDER BY unlockedDate DESC")
    fun getUnlockedAchievements(): LiveData<List<FitnessMilestone>>

    /**
     * Ruft nur noch gesperrte Achievements ab, sortiert nach Schwierigkeit.
     * Sortierung: Einfachste noch nicht erreichte Achievements zuerst.
     *
     * @return LiveData mit der Liste der noch nicht freigeschalteten Achievements
     */
    @Query("SELECT * FROM achievements WHERE isUnlocked = 0 ORDER BY level ASC, requiredSteps ASC")
    fun getLockedAchievements(): LiveData<List<FitnessMilestone>>

    /**
     * Zählt die Anzahl der freigeschalteten Achievements.
     *
     * @return LiveData mit der aktuellen Anzahl freigeschalteter Achievements
     */
    @Query("SELECT COUNT(*) FROM achievements WHERE isUnlocked = 1")
    fun getUnlockedAchievementCount(): LiveData<Int>

    /**
     * Schaltet ein Achievement anhand der ID frei und setzt den Zeitstempel.
     *
     * @param achievementId Die ID des freizuschaltenden Achievements
     * @param timestamp Unix-Zeitstempel in Millisekunden für das Freischaltdatum
     */
    @Query("UPDATE achievements SET isUnlocked = 1, unlockedDate = :timestamp WHERE id = :achievementId")
    suspend fun unlockAchievement(achievementId: Int, timestamp: Long)

    /**
     * Findet alle Achievements die basierend auf der Schrittzahl freigeschaltet werden können.
     * Berücksichtigt nur noch nicht freigeschaltete Achievements.
     *
     * @param steps Die aktuelle Gesamtschrittzahl des Benutzers
     * @return Liste der Achievements die jetzt freigeschaltet werden können
     */
    @Query("SELECT * FROM achievements WHERE requiredSteps <= :steps AND isUnlocked = 0")
    suspend fun getNewlyUnlockedAchievements(steps: Int): List<FitnessMilestone>

    /**
     * Sucht ein Achievement anhand des Titels.
     *
     * @param title Der exakte Titel des gesuchten Achievements
     * @return Das gefundene Achievement oder null falls nicht vorhanden
     */
    @Query("SELECT * FROM achievements WHERE title = :title LIMIT 1")
    suspend fun getAchievementByTitle(title: String): FitnessMilestone?

    /**
     * Synchrone Abfrage aller Achievements ohne LiveData-Wrapper.
     * Für interne Verwendung in Coroutinen oder Tests.
     *
     * @return Liste aller Achievements sortiert nach Level und erforderlichen Schritten
     */
    @Query("SELECT * FROM achievements ORDER BY level ASC, requiredSteps ASC")
    suspend fun getAllAchievementsSync(): List<FitnessMilestone>

    /**
     * Synchrone Abfrage der Anzahl freigeschalteter Achievements.
     * Für interne Verwendung ohne LiveData-Overhead.
     *
     * @return Die aktuelle Anzahl freigeschalteter Achievements
     */
    @Query("SELECT COUNT(*) FROM achievements WHERE isUnlocked = 1")
    suspend fun getUnlockedAchievementCountSync(): Int

    /**
     * Schaltet ein Achievement anhand des Titels frei.
     * Berücksichtigt nur noch nicht freigeschaltete Achievements.
     *
     * @param title Der Titel des freizuschaltenden Achievements
     * @param timestamp Unix-Zeitstempel in Millisekunden für das Freischaltdatum
     * @return Die Anzahl der aktualisierten Datensätze (0 wenn Achievement nicht gefunden oder bereits freigeschaltet)
     */
    @Query("UPDATE achievements SET isUnlocked = 1, unlockedDate = :timestamp WHERE title = :title AND isUnlocked = 0")
    suspend fun unlockAchievementByTitle(title: String, timestamp: Long): Int
}