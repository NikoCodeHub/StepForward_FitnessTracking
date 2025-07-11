package com.tracking.stepforward.repository

import androidx.lifecycle.LiveData
import com.tracking.stepforward.data.userProfile.UserFitnessProfile

/**
 * Interface für das Benutzerfitness-Profil Repository zur Verwaltung von Benutzerdaten.
 * Definiert Methoden für CRUD-Operationen und Berechnungslogik für Fitness-Profile.
 * Ermöglicht lose Kopplung und Testbarkeit durch Abstraktion der Datenschicht.
 */
interface IUserFitnessProfileRepository {

    /**
     * Speichert oder aktualisiert ein Benutzerfitness-Profil in der Datenbank.
     *
     * @param userFitnessProfile Das zu speichernde UserFitnessProfile-Objekt
     */
    suspend fun saveHealthDetails(userFitnessProfile: UserFitnessProfile)

    /**
     * Lädt das aktuelle Benutzerfitness-Profil als LiveData.
     *
     * @return LiveData mit UserFitnessProfile-Objekt oder null falls nicht vorhanden
     */
    fun getHealthDetails(): LiveData<UserFitnessProfile?>

    /**
     * Löscht alle Benutzerfitness-Profile aus der Datenbank.
     */
    suspend fun deleteAllHealthDetails()

    /**
     * Erstellt ein neues UserFitnessProfile-Objekt basierend auf den übergebenen Parametern.
     *
     * @param firstName Vorname des Benutzers
     * @param lastName Nachname des Benutzers
     * @param age Alter in Jahren
     * @param weight Gewicht in Kilogramm
     * @param height Körpergröße in Zentimetern
     * @param bloodType Blutgruppe (z.B. "A+", "O-")
     * @return Neues UserFitnessProfile-Objekt mit den angegebenen Daten
     */
    fun createHealthDetails(
        firstName: String,
        lastName: String,
        age: Int,
        weight: Double,
        height: Double,
        bloodType: String
    ): UserFitnessProfile

    /**
     * Berechnet den Body-Mass-Index basierend auf Gewicht und Körpergröße.
     *
     * @param weight Gewicht in Kilogramm
     * @param height Körpergröße in Zentimetern
     * @return BMI-Wert als Double
     */
    fun calculateBMI(weight: Double, height: Double): Double
}