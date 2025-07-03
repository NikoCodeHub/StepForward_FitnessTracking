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

@RunWith(AndroidJUnit4::class)
@LargeTest
class FitnessMilestonesActivitySimpleTest {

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
    fun testAchievementsActivityLaunches() {
        // Test: AchievementsActivity startet
        val intent = Intent(context, com.example.stepforward_snapshot_10.ui.settings.activities.FitnessMilestonesActivity::class.java)
        ActivityScenario.launch<com.example.stepforward_snapshot_10.ui.settings.activities.FitnessMilestonesActivity>(intent).use { scenario ->
            scenario.onActivity { activity ->
                assertNotNull("AchievementsActivity should launch", activity)
                assertFalse("Activity should not be finishing", activity.isFinishing)
            }
        }
    }

    @Test
    fun testLevelTextIsVisible() {
        // Test: Level Text ist sichtbar
        val intent = Intent(context, com.example.stepforward_snapshot_10.ui.settings.activities.FitnessMilestonesActivity::class.java)
        ActivityScenario.launch<com.example.stepforward_snapshot_10.ui.settings.activities.FitnessMilestonesActivity>(intent).use {

            onView(withId(R.id.tv_level))
                .check(matches(isDisplayed()))
        }
    }

    @Test
    fun testStreakTextIsVisible() {
        // Test: Streak Text ist sichtbar
        val intent = Intent(context, com.example.stepforward_snapshot_10.ui.settings.activities.FitnessMilestonesActivity::class.java)
        ActivityScenario.launch<com.example.stepforward_snapshot_10.ui.settings.activities.FitnessMilestonesActivity>(intent).use {

            onView(withId(R.id.tv_streak))
                .check(matches(isDisplayed()))
        }
    }

    @Test
    fun testRecyclerViewIsVisible() {
        // Test: RecyclerView ist sichtbar
        val intent = Intent(context, com.example.stepforward_snapshot_10.ui.settings.activities.FitnessMilestonesActivity::class.java)
        ActivityScenario.launch<com.example.stepforward_snapshot_10.ui.settings.activities.FitnessMilestonesActivity>(intent).use {

            onView(withId(R.id.recycler_achievements))
                .check(matches(isDisplayed()))
        }
    }

    @Test
    fun testBackButtonInAchievements() {
        // Test: Back Button in AchievementsActivity
        val intent = Intent(context, com.example.stepforward_snapshot_10.ui.settings.activities.FitnessMilestonesActivity::class.java)
        ActivityScenario.launch<com.example.stepforward_snapshot_10.ui.settings.activities.FitnessMilestonesActivity>(intent).use { scenario ->

            onView(withId(R.id.back_button))
                .perform(click())

            scenario.onActivity { activity ->
                assertTrue("Activity should finish after back button",
                    activity.isFinishing || activity.isDestroyed)
            }
        }
    }
}