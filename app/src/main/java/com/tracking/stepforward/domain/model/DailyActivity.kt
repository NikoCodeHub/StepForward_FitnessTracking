package com.tracking.stepforward.domain.model

/**
 * Domain-Modell für tägliche Aktivitätsdaten.
 * Wird in der Presentation-Schicht verwendet und ist unabhängig von der Datenbankimplementierung.
 *
 * @param id Eindeutige ID
 * @param timestamp Unix-Zeitstempel der Messung in Millisekunden
 * @param steps Anzahl der Schritte
 * @param calories Verbrannte Kalorien
 * @param distance Zurückgelegte Distanz in Kilometern
 */
data class DailyActivity(
    val id: Long = 0,
    val timestamp: Long,
    val steps: Int,
    val calories: Float,
    val distance: Float
)
