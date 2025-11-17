package com.tracking.stepforward.domain.model

/**
 * Domain-Modell für das Benutzerprofil.
 * Wird in der Presentation-Schicht verwendet.
 *
 * @param id Eindeutige ID (immer 1)
 * @param firstName Vorname
 * @param lastName Nachname
 * @param age Alter in Jahren
 * @param weight Gewicht in Kilogramm
 * @param height Größe in Zentimetern
 * @param bloodType Blutgruppe
 */
data class UserProfile(
    val id: Int = 1,
    val firstName: String,
    val lastName: String,
    val age: Int,
    val weight: Double,
    val height: Double,
    val bloodType: String
) {
    /**
     * Berechnet den Body Mass Index (BMI).
     *
     * @return BMI-Wert
     */
    fun calculateBMI(): Double {
        val heightInMeters = height / 100.0
        return weight / (heightInMeters * heightInMeters)
    }

    /**
     * Ermittelt die BMI-Kategorie.
     *
     * @return Kategorie als String
     */
    fun getBMICategory(): String {
        val bmi = calculateBMI()
        return when {
            bmi < 18.5 -> "Untergewicht"
            bmi < 25.0 -> "Normalgewicht"
            bmi < 30.0 -> "Übergewicht"
            else -> "Adipositas"
        }
    }
}
