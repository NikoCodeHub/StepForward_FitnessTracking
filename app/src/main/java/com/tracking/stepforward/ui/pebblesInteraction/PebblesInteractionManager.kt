package com.tracking.stepforward.ui.pebblesInteraction

import android.content.Context
import androidx.fragment.app.FragmentActivity

/**
 * Singleton-Manager für Pebbles-Maskottchen-Interaktionen und motivationale Popup-Dialoge.
 * Koordiniert die Anzeige verschiedener Pebbles-Nachrichten für Begrüßungen, Achievements,
 * Level-Ups und andere motivationale Momente in der App.
 *
 * Alle Methoden prüfen automatisch auf FragmentActivity-Kontext und verwenden
 * typisierte PebblesMessageType-Enums für konsistente UI-Darstellung.
 */
object PebblesInteractionManager {

    /**
     * Zeigt Willkommens-Dialog beim ersten App-Start an.
     * Präsentiert Pebbles als persönlichen Fitness-Begleiter mit motivationaler Begrüßung.
     *
     * @param context Android-Kontext, muss FragmentActivity sein für Dialog-Anzeige
     */
    fun showWelcome(context: Context) {
        if (context is FragmentActivity) {
            val fragment = PebblesMotivationFragment.newInstance(
                title = "Welcome to StepForward! 🎉",
                message = "Hi! I'm Pebbles, your personal step companion. Let's reach your fitness goals together!",
                type = PebblesMessageType.WELCOME
            )
            fragment.show(context.supportFragmentManager, "pebbles_welcome")
        }
    }

    /**
     * Zeigt personalisierten Willkommen-zurück-Dialog bei App-Rückkehr an.
     * Passt Titel und Nachricht dynamisch an verfügbaren Benutzernamen an.
     *
     * @param context Android-Kontext, muss FragmentActivity sein für Dialog-Anzeige
     * @param userName Optionaler Benutzername für Personalisierung oder null für generische Begrüßung
     */
    fun showWelcomeBack(context: Context, userName: String? = null) {
        if (context is FragmentActivity) {
            // Dynamische Titel- und Nachrichten-Erstellung basierend auf Benutzername
            val title = userName
                ?.let { "Welcome back, $it! 👋" }
                ?: "Welcome back! 👋"

            val message = userName
                ?.let { "Great to see you again, $it! Let's pick up where you left off." }
                ?: "Great to see you again! Let's pick up where you left off."

            val fragment = PebblesMotivationFragment.newInstance(
                title = title,
                message = message,
                type = PebblesMessageType.WELCOME_BACK
            )
            fragment.show(context.supportFragmentManager, "pebbles_welcome_back")
        }
    }

    /**
     * Zeigt Glückwunsch-Dialog für freigeschaltete Achievements an.
     * Präsentiert spezifischen Achievement-Namen mit motivationaler Gratulation.
     *
     * @param context Android-Kontext, muss FragmentActivity sein für Dialog-Anzeige
     * @param achievementName Name des freigeschalteten Achievements für personalisierte Nachricht
     */
    fun showAchievementCongrats(context: Context, achievementName: String) {
        if (context is FragmentActivity) {
            val fragment = PebblesMotivationFragment.newInstance(
                title = "Congratulations! 🏆",
                message = "You've unlocked the achievement '$achievementName'! I'm so proud of you!",
                type = PebblesMessageType.ACHIEVEMENT
            )
            fragment.show(context.supportFragmentManager, "pebbles_achievement")
        }
    }

    /**
     * Zeigt Level-Up-Gratulations-Dialog mit neuem Level an.
     * Motiviert Benutzer zur Fortsetzung ihrer Fitness-Journey.
     *
     * @param context Android-Kontext, muss FragmentActivity sein für Dialog-Anzeige
     * @param newLevel Neu erreichtes Level für spezifische Gratulation
     */
    fun showLevelUp(context: Context, newLevel: Int) {
        if (context is FragmentActivity) {
            val fragment = PebblesMotivationFragment.newInstance(
                title = "Level Up! ⭐",
                message = "Fantastic! You've reached level $newLevel! Keep it up!",
                type = PebblesMessageType.LEVEL_UP
            )
            fragment.show(context.supportFragmentManager, "pebbles_levelup")
        }
    }
}