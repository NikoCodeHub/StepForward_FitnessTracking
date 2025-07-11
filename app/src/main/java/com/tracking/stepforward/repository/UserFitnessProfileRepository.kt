package com.tracking.stepforward.repository

import android.content.Context
import androidx.lifecycle.LiveData
import com.tracking.stepforward.data.userProfile.UserFitnessProfile
import com.tracking.stepforward.data.userProfile.UserFitnessProfileDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Repository-Implementierung für die Verwaltung von Benutzerfitness-Profilen.
 * Fungiert als Abstraktionsschicht zwischen UI und Datenschicht mit zusätzlichen Convenience-Methoden.
 *
 * @param context Android-Kontext für Datenbankinitialisierung
 */
class UserFitnessProfileRepository(context: Context) : IUserFitnessProfileRepository {

    private val database: UserFitnessProfileDatabase = UserFitnessProfileDatabase.getDatabase(context)
    private val healthDetailsDao = database.healthDetailsDao()
    private val ioScope = CoroutineScope(Dispatchers.IO)

    /**
     * Speichert oder aktualisiert ein Benutzerfitness-Profil in der Datenbank.
     *
     * @param userFitnessProfile Das zu speichernde UserFitnessProfile-Objekt
     */
    override suspend fun saveHealthDetails(userFitnessProfile: UserFitnessProfile) {
        healthDetailsDao.insert(userFitnessProfile)
    }

    /**
     * Lädt das aktuelle Benutzerfitness-Profil als LiveData.
     *
     * @return LiveData mit UserFitnessProfile-Objekt oder null falls nicht vorhanden
     */
    override fun getHealthDetails(): LiveData<UserFitnessProfile?> {
        return healthDetailsDao.getDetails()
    }

    /**
     * Löscht alle Benutzerfitness-Profile aus der Datenbank.
     */
    override suspend fun deleteAllHealthDetails() {
        healthDetailsDao.deleteAll()
    }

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
     * Berechnet den Body-Mass-Index basierend auf Gewicht und Körpergröße.
     * Behandelt ungültige Eingaben durch Rückgabe von 0.0 bei Größe <= 0.
     *
     * @param weight Gewicht in Kilogramm
     * @param height Körpergröße in Zentimetern
     * @return BMI-Wert als Double, 0.0 bei ungültiger Größe
     */
    override fun calculateBMI(weight: Double, height: Double): Double {
        if (height <= 0) return 0.0
        val heightInMeters = height / 100.0
        return weight / (heightInMeters * heightInMeters)
    }

    /**
     * Speichert ein Benutzerfitness-Profil asynchron ohne Suspend-Kontext.
     * Convenience-Methode für Fire-and-Forget-Operationen.
     *
     * @param userFitnessProfile Das zu speichernde UserFitnessProfile-Objekt
     */
    fun saveHealthDetailsAsync(userFitnessProfile: UserFitnessProfile) {
        ioScope.launch {
            saveHealthDetails(userFitnessProfile)
        }
    }

    /**
     * Erstellt und speichert ein Benutzerfitness-Profil in einem Schritt.
     * Kombiniert createHealthDetails() und saveHealthDetailsAsync() für vereinfachte Nutzung.
     *
     * @param firstName Vorname des Benutzers
     * @param lastName Nachname des Benutzers
     * @param age Alter in Jahren
     * @param weight Gewicht in Kilogramm
     * @param height Körpergröße in Zentimetern
     * @param bloodType Blutgruppe (z.B. "A+", "O-")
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