package com.example.stepforward_snapshot_10.instrumentation

import android.content.Context
import android.content.Intent
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.*
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import androidx.test.rule.GrantPermissionRule
import com.example.stepforward_snapshot_10.R
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
* Einfache Tests für GoalsActivity
*/
/**
 * Einfache Tests für GoalsActivity
 */
@RunWith(AndroidJUnit4::class)
@LargeTest
class FitnessGoalsActivitySimpleTest {

    @get:Rule
    val permissionRule: GrantPermissionRule = GrantPermissionRule.grant(
        android.Manifest.permission.ACTIVITY_RECOGNITION
    )

    private lateinit var context: Context

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
    }

    @Test
    fun testGoalsActivityLaunches() {
        // Test: GoalsActivity startet
        val intent = Intent(context, com.example.stepforward_snapshot_10.ui.settings.activities.FitnessGoalsActivity::class.java)
        ActivityScenario.launch<com.example.stepforward_snapshot_10.ui.settings.activities.FitnessGoalsActivity>(intent).use { scenario ->
            scenario.onActivity { activity ->
                assertNotNull("GoalsActivity should launch", activity)
                assertFalse("Activity should not be finishing", activity.isFinishing)
            }
        }
    }

    @Test
    fun testSeekBarsAreVisible() {
        // Test: Alle SeekBars sind sichtbar
        val intent = Intent(context, com.example.stepforward_snapshot_10.ui.settings.activities.FitnessGoalsActivity::class.java)
        ActivityScenario.launch<com.example.stepforward_snapshot_10.ui.settings.activities.FitnessGoalsActivity>(intent).use {

            onView(withId(R.id.seekbar_daily_goal))
                .check(matches(isDisplayed()))

            onView(withId(R.id.seekbar_weekly_goal))
                .check(matches(isDisplayed()))

            onView(withId(R.id.seekbar_monthly_goal))
                .check(matches(isDisplayed()))
        }
    }

    @Test
    fun testGoalValuesAreVisible() {
        // Test: Alle Ziel-Werte sind sichtbar
        val intent = Intent(context, com.example.stepforward_snapshot_10.ui.settings.activities.FitnessGoalsActivity::class.java)
        ActivityScenario.launch<com.example.stepforward_snapshot_10.ui.settings.activities.FitnessGoalsActivity>(intent).use {

            onView(withId(R.id.tv_daily_goal_value))
                .check(matches(isDisplayed()))

            onView(withId(R.id.tv_weekly_goal_value))
                .check(matches(isDisplayed()))

            onView(withId(R.id.tv_monthly_goal_value))
                .check(matches(isDisplayed()))
        }
    }

    @Test
    fun testSaveButtonWorks() {
        // Test: Save Button funktioniert
        val intent = Intent(context, com.example.stepforward_snapshot_10.ui.settings.activities.FitnessGoalsActivity::class.java)
        ActivityScenario.launch<com.example.stepforward_snapshot_10.ui.settings.activities.FitnessGoalsActivity>(intent).use { scenario ->

            onView(withId(R.id.btn_save_goals))
                .check(matches(isDisplayed()))
                .perform(click())

            // Activity sollte sich schließen
            scenario.onActivity { activity ->
                assertTrue("Activity should finish after save",
                    activity.isFinishing || activity.isDestroyed)
            }
        }
    }

    @Test
    fun testBackButtonInGoals() {
        // Test: Back Button in GoalsActivity
        val intent = Intent(context, com.example.stepforward_snapshot_10.ui.settings.activities.FitnessGoalsActivity::class.java)
        ActivityScenario.launch<com.example.stepforward_snapshot_10.ui.settings.activities.FitnessGoalsActivity>(intent).use { scenario ->

            onView(withId(R.id.back_button))
                .perform(click())

            scenario.onActivity { activity ->
                assertTrue("Activity should finish after back button",
                    activity.isFinishing || activity.isDestroyed)
            }
        }
    }
}