package com.example.stepforward_snapshot_10.repository

import android.content.Context
import androidx.lifecycle.LiveData
import com.example.stepforward_snapshot_10.data.userProfile.UserFitnessProfile
import com.example.stepforward_snapshot_10.data.userProfile.UserFitnessProfileDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Repository-Implementierung für die Verwaltung von Gesundheitsdaten.
 * Fungiert als Abstraktionsschicht zwischen der UI und der Datenbank.
 */
class UserFitnessProfileRepository(context: Context) : IUserFitnessProfileRepository {

    private val database: UserFitnessProfileDatabase = UserFitnessProfileDatabase.getDatabase(context)
    private val healthDetailsDao = database.healthDetailsDao()
    private val ioScope = CoroutineScope(Dispatchers.IO)

    /**
     * Speichert oder aktualisiert Gesundheitsdaten in der Datenbank
     */
    override suspend fun saveHealthDetails(userFitnessProfile: UserFitnessProfile) {
        healthDetailsDao.insert(userFitnessProfile)
    }

    /**
     * Ruft die aktuellen Gesundheitsdaten ab
     */
    override fun getHealthDetails(): LiveData<UserFitnessProfile?> {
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
    ): UserFitnessProfile {
        return UserFitnessProfile(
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
    fun saveHealthDetailsAsync(userFitnessProfile: UserFitnessProfile) {
        ioScope.launch {
            saveHealthDetails(userFitnessProfile)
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