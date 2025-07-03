package com.example.stepforward_snapshot_10.ui.pebblesInteraction

import android.content.Context
import androidx.fragment.app.FragmentActivity

object PebblesInteractionManager {

    /** Begrüßt den Nutzer beim App-Start */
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

    /** Greets the user when they return to the app */
    fun showWelcomeBack(context: Context, userName: String? = null) {
        if (context is FragmentActivity) {
            // Dynamically build title and message
            val title = userName
                ?.let { "Welcome back, $it! 👋" }
                ?: "Welcome back! 👋"

            val message = userName
                ?.let { "Great to see you again, $it! Let’s pick up where you left off." }
                ?: "Great to see you again! Let’s pick up where you left off."

            val fragment = PebblesMotivationFragment.newInstance(
                title = title,
                message = message,
                type = PebblesMessageType.WELCOME_BACK
            )
            fragment.show(context.supportFragmentManager, "pebbles_welcome_back")
        }
    }


    /** Gratuliert zum freigeschalteten Achievement */
    fun showAchievementCongrats(context: Context, achievementName: String) {
        if (context is FragmentActivity) {
            val fragment = PebblesMotivationFragment.newInstance(
                title = "Congratulations! 🏆",
                message = "You’ve unlocked the achievement '$achievementName'! I’m so proud of you!",
                type = PebblesMessageType.ACHIEVEMENT
            )
            fragment.show(context.supportFragmentManager, "pebbles_achievement")
        }
    }

    /** Zeigt Level-Up Gratulation */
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
