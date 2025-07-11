package com.tracking.stepforward.data.userProfile

import androidx.lifecycle.LiveData
import androidx.room.*

/**
 * Data Access Object für Benutzerfitness-Profildaten.
 * Verwaltet CRUD-Operationen für UserFitnessProfile-Entitäten in der Room-Datenbank.
 */
@Dao
interface UserFitnessProfileDao {

    /**
     * Fügt ein Benutzerfitness-Profil in die Datenbank ein oder aktualisiert es bei Konflikt.
     *
     * @param details Das zu speichernde UserFitnessProfile-Objekt
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(details: UserFitnessProfile)

    /**
     * Lädt das Benutzerfitness-Profil mit der ID 1 aus der Datenbank.
     *
     * @return LiveData-Objekt mit dem UserFitnessProfile oder null falls nicht vorhanden
     */
    @Query("SELECT * FROM health_details WHERE id = 1")
    fun getDetails(): LiveData<UserFitnessProfile?>

    /**
     * Löscht alle Einträge aus der health_details-Tabelle.
     */
    @Query("DELETE FROM health_details")
    suspend fun deleteAll()
}