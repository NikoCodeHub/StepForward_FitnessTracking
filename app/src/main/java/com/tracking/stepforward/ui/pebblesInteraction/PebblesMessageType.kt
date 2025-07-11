package com.tracking.stepforward.ui.pebblesInteraction

/**
 * Enum für verschiedene Pebbles-Maskottchen-Nachrichtentypen zur UI-Kategorisierung.
 * Definiert die verfügbaren Interaktionsarten für konsistente Dialog-Darstellung
 * und ermöglicht typ-spezifische Styling- und Animationsanpassungen.
 */
enum class PebblesMessageType {
    /** Erste Begrüßung beim App-Start mit Pebbles-Vorstellung */
    WELCOME,

    /** Glückwunsch-Nachricht bei Achievement-Freischaltung */
    ACHIEVEMENT,

    /** Gratulation bei Level-Aufstieg mit motivationaler Ermutigung */
    LEVEL_UP,

    /** Rückkehr-Begrüßung bei erneutem App-Besuch */
    WELCOME_BACK
}