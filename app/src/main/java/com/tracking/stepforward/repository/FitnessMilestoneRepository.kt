package com.tracking.stepforward.repository

import androidx.lifecycle.LiveData
import com.tracking.stepforward.data.fitnessMilestones.FitnessMilestone
import com.tracking.stepforward.data.fitnessMilestones.FitnessMilestoneDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Repository für Fitness-Meilensteine und Achievement-Verwaltung.
 * Kapselt Datenbankoperationen und stellt sowohl reaktive als auch synchrone API bereit.
 *
 * @param fitnessMilestoneDao DAO für Datenbankzugriff auf FitnessMilestone-Entitäten
 */
class FitnessMilestoneRepository(private val fitnessMilestoneDao: FitnessMilestoneDao) : IFitnessMilestoneRepository {

    /**
     * Lädt alle Achievements als LiveData.
     *
     * @return LiveData mit Liste aller FitnessMilestone-Objekte
     */
    override fun getAllAchievements(): LiveData<List<FitnessMilestone>> {
        return fitnessMilestoneDao.getAllAchievements()
    }

    /**
     * Lädt alle freigeschalteten Achievements als LiveData.
     *
     * @return LiveData mit Liste der freigeschalteten FitnessMilestone-Objekte
     */
    override fun getUnlockedAchievements(): LiveData<List<FitnessMilestone>> {
        return fitnessMilestoneDao.getUnlockedAchievements()
    }

    /**
     * Lädt alle gesperrten Achievements als LiveData.
     *
     * @return LiveData mit Liste der gesperrten FitnessMilestone-Objekte
     */
    override fun getLockedAchievements(): LiveData<List<FitnessMilestone>> {
        return fitnessMilestoneDao.getLockedAchievements()
    }

    /**
     * Lädt die Anzahl freigeschalteter Achievements als LiveData.
     *
     * @return LiveData mit Anzahl der freigeschalteten Achievements
     */
    override fun getUnlockedAchievementCount(): LiveData<Int> {
        return fitnessMilestoneDao.getUnlockedAchievementCount()
    }

    /**
     * Lädt alle Achievements synchron.
     *
     * @return Liste aller FitnessMilestone-Objekte
     */
    override suspend fun getAllAchievementsSync(): List<FitnessMilestone> {
        return withContext(Dispatchers.IO) {
            fitnessMilestoneDao.getAllAchievementsSync()
        }
    }

    /**
     * Lädt die Anzahl freigeschalteter Achievements synchron.
     *
     * @return Anzahl der freigeschalteten Achievements
     */
    override suspend fun getUnlockedAchievementCountSync(): Int {
        return withContext(Dispatchers.IO) {
            fitnessMilestoneDao.getUnlockedAchievementCountSync()
        }
    }

    /**
     * Sucht ein Achievement anhand des Titels.
     *
     * @param title Titel des gesuchten Achievements
     * @return FitnessMilestone-Objekt oder null falls nicht gefunden
     */
    override suspend fun getAchievementByTitle(title: String): FitnessMilestone? {
        return withContext(Dispatchers.IO) {
            fitnessMilestoneDao.getAchievementByTitle(title)
        }
    }

    /**
     * Ermittelt neu freigeschaltete Achievements basierend auf aktueller Schrittanzahl.
     *
     * @param steps Aktuelle Schrittanzahl für Achievement-Prüfung
     * @return Liste der neu freigeschalteten FitnessMilestone-Objekte
     */
    override suspend fun getNewlyUnlockedAchievements(steps: Int): List<FitnessMilestone> {
        return withContext(Dispatchers.IO) {
            fitnessMilestoneDao.getNewlyUnlockedAchievements(steps)
        }
    }

    /**
     * Schaltet ein Achievement anhand der ID frei.
     *
     * @param achievementId ID des freizuschaltenden Achievements
     * @param timestamp Zeitstempel der Freischaltung
     */
    override suspend fun unlockAchievement(achievementId: Int, timestamp: Long) {
        withContext(Dispatchers.IO) {
            fitnessMilestoneDao.unlockAchievement(achievementId, timestamp)
        }
    }

    /**
     * Schaltet ein Achievement anhand des Titels frei.
     *
     * @param title Titel des freizuschaltenden Achievements
     * @param timestamp Zeitstempel der Freischaltung
     * @return Anzahl der betroffenen Datensätze
     */
    override suspend fun unlockAchievementByTitle(title: String, timestamp: Long): Int {
        return withContext(Dispatchers.IO) {
            fitnessMilestoneDao.unlockAchievementByTitle(title, timestamp)
        }
    }

    /**
     * Fügt ein neues Achievement in die Datenbank ein.
     *
     * @param fitnessMilestone Das einzufügende FitnessMilestone-Objekt
     */
    override suspend fun insertAchievement(fitnessMilestone: FitnessMilestone) {
        withContext(Dispatchers.IO) {
            fitnessMilestoneDao.insert(fitnessMilestone)
        }
    }

    /**
     * Fügt mehrere Achievements in die Datenbank ein.
     *
     * @param fitnessMilestones Liste der einzufügenden FitnessMilestone-Objekte
     */
    override suspend fun insertAllAchievements(fitnessMilestones: List<FitnessMilestone>) {
        withContext(Dispatchers.IO) {
            fitnessMilestoneDao.insertAll(fitnessMilestones)
        }
    }

    /**
     * Aktualisiert ein bestehendes Achievement in der Datenbank.
     *
     * @param fitnessMilestone Das zu aktualisierende FitnessMilestone-Objekt
     */
    override suspend fun updateAchievement(fitnessMilestone: FitnessMilestone) {
        withContext(Dispatchers.IO) {
            fitnessMilestoneDao.update(fitnessMilestone)
        }
    }
}