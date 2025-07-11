package com.tracking.stepforward.data.userProfile

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity-Klasse für das Benutzerprofil und Gesundheitsdaten in der Room-Datenbank.
 * Speichert alle relevanten Informationen für Fitness-Berechnungen und personalisierte
 * Gesundheits-Features. Designed als Singleton-Entity mit fester ID.
 *
 * @param id Eindeutige ID (standardmäßig 1, da nur ein Benutzerprofil pro App existiert)
 * @param firstName Vorname des Benutzers
 * @param lastName Nachname des Benutzers
 * @param age Alter in Jahren (für Kalorienbewertung und Gesundheits-Empfehlungen)
 * @param weight Körpergewicht in Kilogramm (für BMI- und Kalorienberechnung)
 * @param height Körpergröße in Zentimetern (für BMI-Berechnung und Schrittlängen-Schätzung)
 * @param bloodType Blutgruppe des Benutzers (für Notfall-Informationen)
 */
@Entity(tableName = "health_details")
data class UserFitnessProfile(
    @PrimaryKey val id: Int = 1,
    val firstName: String,
    val lastName: String,
    val age: Int,
    val weight: Double,
    val height: Double,
    val bloodType: String
)