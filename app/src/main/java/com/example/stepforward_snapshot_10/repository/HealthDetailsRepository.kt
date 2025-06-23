package com.example.stepforward_snapshot_10.repository

import android.content.Context
import androidx.lifecycle.LiveData
import com.example.stepforward_snapshot_10.data.healthData.HealthDetails
import com.example.stepforward_snapshot_10.data.healthData.HealthDetailsDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Repository-Implementierung für die Verwaltung von Gesundheitsdaten.
 * Fungiert als Abstraktionsschicht zwischen der UI und der Datenbank.
 */
class HealthDetailsRepository(context: Context) : IHealthDetailsRepository {

    private val database: HealthDetailsDatabase = HealthDetailsDatabase.getDatabase(context)
    private val healthDetailsDao = database.healthDetailsDao()
    private val ioScope = CoroutineScope(Dispatchers.IO)

    /**
     * Speichert oder aktualisiert Gesundheitsdaten in der Datenbank
     */
    override suspend fun saveHealthDetails(healthDetails: HealthDetails) {
        healthDetailsDao.insert(healthDetails)
    }

    /**
     * Ruft die aktuellen Gesundheitsdaten ab
     */
    override fun getHealthDetails(): LiveData<HealthDetails?> {
        return healthDetailsDao.getDetails()
    }

    /**
     * Löscht alle Gesundheitsdaten aus der Datenbank
     */
    override suspend fun deleteAllHealthDetails() {
        healthDetailsDao.deleteAll()
    }

    /**
     * Erstellt neue Gesundheitsdaten basierend auf den übergebenen Parametern
     */
    override fun createHealthDetails(
        firstName: String,
        lastName: String,
        age: Int,
        weight: Double,
        height: Double,
        bloodType: String
    ): HealthDetails {
        return HealthDetails(
            firstName = firstName,
            lastName = lastName,
            age = age,
            weight = weight,
            height = height,
            bloodType = bloodType
        )
    }

    /**
     * Berechnet den BMI basierend auf Gewicht und Größe
     */
    override fun calculateBMI(weight: Double, height: Double): Double {
        if (height <= 0) return 0.0
        val heightInMeters = height / 100.0
        return weight / (heightInMeters * heightInMeters)
    }

    /**
     * Hilfsmethode: Speichert Gesundheitsdaten asynchron
     */
    fun saveHealthDetailsAsync(healthDetails: HealthDetails) {
        ioScope.launch {
            saveHealthDetails(healthDetails)
        }
    }

    /**
     * Hilfsmethode: Erstellt und speichert Gesundheitsdaten in einem Schritt
     */
    fun createAndSaveHealthDetails(
        firstName: String,
        lastName: String,
        age: Int,
        weight: Double,
        height: Double,
        bloodType: String
    ) {
        val healthDetails = createHealthDetails(
            firstName, lastName, age, weight, height, bloodType
        )
        saveHealthDetailsAsync(healthDetails)
    }
}