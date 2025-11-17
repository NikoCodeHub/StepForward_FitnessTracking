package com.tracking.stepforward.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.tracking.stepforward.data.local.entity.AchievementEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object für die Verwaltung von Achievements/Meilensteinen.
 * Nutzt Kotlin Flow für reaktive Datenströme.
 */
@Dao
interface AchievementDao {

    /**
     * Fügt ein neues Achievement ein.
     *
     * @param achievement Das einzufügende Achievement
     * @return Die ID des eingefügten Achievements
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAchievement(achievement: AchievementEntity): Long

    /**
     * Fügt mehrere Achievements ein.
     *
     * @param achievements Liste der einzufügenden Achievements
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAchievements(achievements: List<AchievementEntity>)

    /**
     * Aktualisiert ein bestehendes Achievement.
     *
     * @param achievement Das zu aktualisierende Achievement
     */
    @Update
    suspend fun updateAchievement(achievement: AchievementEntity)

    /**
     * Ruft alle Achievements sortiert nach Level ab.
     *
     * @return Flow mit der Liste aller Achievements
     */
    @Query("SELECT * FROM achievements ORDER BY level ASC, requiredSteps ASC")
    fun getAllAchievements(): Flow<List<AchievementEntity>>

    /**
     * Ruft alle freigeschalteten Achievements ab.
     *
     * @return Flow mit der Liste aller freigeschalteten Achievements
     */
    @Query("SELECT * FROM achievements WHERE isUnlocked = 1 ORDER BY unlockedDate DESC")
    fun getUnlockedAchievements(): Flow<List<AchievementEntity>>

    /**
     * Ruft alle gesperrten Achievements ab.
     *
     * @return Flow mit der Liste aller gesperrten Achievements
     */
    @Query("SELECT * FROM achievements WHERE isUnlocked = 0 ORDER BY level ASC, requiredSteps ASC")
    fun getLockedAchievements(): Flow<List<AchievementEntity>>

    /**
     * Ruft ein Achievement anhand seines Titels ab.
     *
     * @param title Der Titel des Achievements
     * @return Das Achievement oder null
     */
    @Query("SELECT * FROM achievements WHERE title = :title LIMIT 1")
    suspend fun getAchievementByTitle(title: String): AchievementEntity?

    /**
     * Schaltet ein Achievement frei.
     *
     * @param id Die ID des freizuschaltenden Achievements
     * @param unlockedDate Der Zeitstempel der Freischaltung
     */
    @Query("UPDATE achievements SET isUnlocked = 1, unlockedDate = :unlockedDate WHERE id = :id")
    suspend fun unlockAchievement(id: Int, unlockedDate: Long)

    /**
     * Zählt alle freigeschalteten Achievements.
     *
     * @return Anzahl der freigeschalteten Achievements
     */
    @Query("SELECT COUNT(*) FROM achievements WHERE isUnlocked = 1")
    suspend fun getUnlockedAchievementCount(): Int

    /**
     * Löscht alle Achievements.
     */
    @Query("DELETE FROM achievements")
    suspend fun deleteAllAchievements()
}
