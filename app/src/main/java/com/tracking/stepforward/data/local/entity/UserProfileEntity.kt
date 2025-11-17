package com.tracking.stepforward.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room Entity für das Benutzerprofil und Gesundheitsdaten.
 * Speichert alle relevanten Informationen für Fitness-Berechnungen und
 * personalisierte Features. Designed als Singleton-Entity mit fester ID.
 *
 * @param id Eindeutige ID (immer 1, da nur ein Profil pro App)
 * @param firstName Vorname des Benutzers
 * @param lastName Nachname des Benutzers
 * @param age Alter in Jahren
 * @param weight Körpergewicht in Kilogramm
 * @param height Körpergröße in Zentimetern
 * @param bloodType Blutgruppe für Notfall-Informationen
 */
@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey
    val id: Int = 1,
    val firstName: String,
    val lastName: String,
    val age: Int,
    val weight: Double,
    val height: Double,
    val bloodType: String
)
