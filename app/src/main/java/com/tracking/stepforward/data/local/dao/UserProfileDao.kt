package com.tracking.stepforward.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.tracking.stepforward.data.local.entity.UserProfileEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object für die Verwaltung des Benutzerprofils.
 * Nutzt Kotlin Flow für reaktive Datenströme.
 * Da nur ein Profil existiert (Singleton), sind die Operationen vereinfacht.
 */
@Dao
interface UserProfileDao {

    /**
     * Fügt ein Benutzerprofil ein oder ersetzt das bestehende.
     * Da die ID immer 1 ist, wird das bestehende Profil überschrieben.
     *
     * @param profile Das einzufügende/zu aktualisierende Profil
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProfile(profile: UserProfileEntity)

    /**
     * Aktualisiert ein bestehendes Profil.
     *
     * @param profile Das zu aktualisierende Profil
     */
    @Update
    suspend fun updateProfile(profile: UserProfileEntity)

    /**
     * Ruft das Benutzerprofil ab.
     * Da nur ein Profil existiert (ID = 1), wird dieses zurückgegeben.
     *
     * @return Flow mit dem Benutzerprofil oder null falls nicht vorhanden
     */
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun getUserProfile(): Flow<UserProfileEntity?>

    /**
     * Ruft das Benutzerprofil einmalig ab (nicht-reaktiv).
     *
     * @return Das Benutzerprofil oder null falls nicht vorhanden
     */
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun getUserProfileOnce(): UserProfileEntity?

    /**
     * Prüft, ob ein Benutzerprofil existiert.
     *
     * @return true wenn ein Profil vorhanden ist
     */
    @Query("SELECT EXISTS(SELECT 1 FROM user_profile WHERE id = 1)")
    suspend fun hasUserProfile(): Boolean

    /**
     * Löscht das Benutzerprofil.
     */
    @Query("DELETE FROM user_profile WHERE id = 1")
    suspend fun deleteUserProfile()
}
