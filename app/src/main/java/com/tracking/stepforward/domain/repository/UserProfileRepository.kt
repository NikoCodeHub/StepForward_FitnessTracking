package com.tracking.stepforward.domain.repository

import com.tracking.stepforward.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

/**
 * Repository-Interface für das Benutzerprofil.
 * Definiert den Vertrag für Profil-Verwaltung.
 */
interface UserProfileRepository {

    /**
     * Speichert oder aktualisiert das Benutzerprofil.
     *
     * @param profile Das zu speichernde Profil
     */
    suspend fun saveUserProfile(profile: UserProfile)

    /**
     * Ruft das Benutzerprofil ab (reaktiv).
     *
     * @return Flow mit dem Benutzerprofil oder null
     */
    fun getUserProfile(): Flow<UserProfile?>

    /**
     * Ruft das Benutzerprofil einmalig ab.
     *
     * @return Das Benutzerprofil oder null
     */
    suspend fun getUserProfileOnce(): UserProfile?

    /**
     * Prüft, ob ein Benutzerprofil existiert.
     *
     * @return true wenn Profil vorhanden
     */
    suspend fun hasUserProfile(): Boolean

    /**
     * Löscht das Benutzerprofil.
     */
    suspend fun deleteUserProfile()
}
