package com.tracking.stepforward.domain.repository

import com.tracking.stepforward.domain.model.Achievement
import kotlinx.coroutines.flow.Flow

/**
 * Repository-Interface für Achievements/Meilensteine.
 * Definiert den Vertrag für Achievement-Verwaltung.
 */
interface AchievementRepository {

    /**
     * Speichert ein neues Achievement.
     *
     * @param achievement Das zu speichernde Achievement
     * @return Die ID des gespeicherten Achievements
     */
    suspend fun saveAchievement(achievement: Achievement): Long

    /**
     * Speichert mehrere Achievements.
     *
     * @param achievements Liste der zu speichernden Achievements
     */
    suspend fun saveAchievements(achievements: List<Achievement>)

    /**
     * Aktualisiert ein bestehendes Achievement.
     *
     * @param achievement Das zu aktualisierende Achievement
     */
    suspend fun updateAchievement(achievement: Achievement)

    /**
     * Ruft alle Achievements ab.
     *
     * @return Flow mit allen Achievements
     */
    fun getAllAchievements(): Flow<List<Achievement>>

    /**
     * Ruft alle freigeschalteten Achievements ab.
     *
     * @return Flow mit freigeschalteten Achievements
     */
    fun getUnlockedAchievements(): Flow<List<Achievement>>

    /**
     * Ruft alle gesperrten Achievements ab.
     *
     * @return Flow mit gesperrten Achievements
     */
    fun getLockedAchievements(): Flow<List<Achievement>>

    /**
     * Schaltet ein Achievement frei.
     *
     * @param achievementId Die ID des freizuschaltenden Achievements
     * @param unlockedDate Zeitstempel der Freischaltung
     */
    suspend fun unlockAchievement(achievementId: Int, unlockedDate: Long)

    /**
     * Gibt die Anzahl freigeschalteter Achievements zurück.
     *
     * @return Anzahl freigeschalteter Achievements
     */
    suspend fun getUnlockedAchievementCount(): Int
}
