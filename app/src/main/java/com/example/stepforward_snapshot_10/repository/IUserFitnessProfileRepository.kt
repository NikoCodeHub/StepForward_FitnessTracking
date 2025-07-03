package com.example.stepforward_snapshot_10.repository

import androidx.lifecycle.LiveData
import com.example.stepforward_snapshot_10.data.userProfile.UserFitnessProfile

/**
 * Interface für die Gesundheitsdaten-Repository-Funktionalität.
 * Definiert die Methoden zur Verwaltung der Gesundheitsdaten in der Datenbank.
 */
interface IUserFitnessProfileRepository {

    /**
     * Speichert oder aktualisiert Gesundheitsdaten in der Datenbank
     * @param userFitnessProfile Die zu speichernden Gesundheitsdaten
     */
    suspend fun saveHealthDetails(userFitnessProfile: UserFitnessProfile)

    /**
     * Ruft die aktuellen Gesundheitsdaten ab
     * @return LiveData der Gesundheitsdaten oder null wenn keine vorhanden sind
     */
    fun getHealthDetails(): LiveData<UserFitnessProfile?>

    /**
     * Löscht alle Gesundheitsdaten aus der Datenbank
     */
    suspend fun deleteAllHealthDetails()

    /**
     * Erstellt neue Gesundheitsdaten basierend auf den übergebenen Parametern
     * @param firstName Vorname
     * @param lastName Nachname
     * @param age Alter
     * @param weight Gewicht in kg
     * @param height Größe in cm
     * @param bloodType Blutgruppe
     * @return HealthDetails Objekt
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
     * Berechnet den BMI basierend auf Gewicht und Größe
     * @param weight Gewicht in kg
     * @param height Größe in cm
     * @return BMI Wert
     */
    fun calculateBMI(weight: Double, height: Double): Double
}