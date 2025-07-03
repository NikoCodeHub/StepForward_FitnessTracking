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
import com.example.stepforward_snapshot_10.ui.settings.activities.UserProfileActivity
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Überarbeitete Tests für HealthDetailsActivity mit verbesserter Stabilität
 */
@RunWith(AndroidJUnit4::class)
@LargeTest
class UserFitnessProfileActivityInstrumentationTest {

    @get:Rule
    val permissionRule: GrantPermissionRule = GrantPermissionRule.grant(
        android.Manifest.permission.ACTIVITY_RECOGNITION
    )

    private lateinit var context: Context

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        // Clear preferences
        context.getSharedPreferences("step_forward_preferences", Context.MODE_PRIVATE)
            .edit().clear().apply()
    }

    @After
    fun tearDown() {
        context.getSharedPreferences("step_forward_preferences", Context.MODE_PRIVATE)
            .edit().clear().apply()
    }

    @Test
    fun testActivityLaunches() {
        // Test: Activity startet erfolgreich
        val intent = Intent(context, UserProfileActivity::class.java)
        ActivityScenario.launch<UserProfileActivity>(intent).use { scenario ->
            scenario.onActivity { activity ->
                assertNotNull("Activity should not be null", activity)
                assertFalse("Activity should not be finishing", activity.isFinishing)
            }
        }
    }

    @Test
    fun testAllInputFieldsAreVisible() {
        // Test: Alle Eingabefelder sind sichtbar
        val intent = Intent(context, UserProfileActivity::class.java)
        ActivityScenario.launch<UserProfileActivity>(intent).use {

            onView(withId(R.id.edit_first_name))
                .check(matches(isDisplayed()))

            onView(withId(R.id.edit_last_name))
                .check(matches(isDisplayed()))

            onView(withId(R.id.edit_age))
                .check(matches(isDisplayed()))

            onView(withId(R.id.edit_weight))
                .check(matches(isDisplayed()))

            onView(withId(R.id.edit_height))
                .check(matches(isDisplayed()))

            onView(withId(R.id.edit_blood_type))
                .check(matches(isDisplayed()))
        }
    }

    @Test
    fun testSaveButtonIsVisible() {
        // Test: Save Button ist sichtbar und klickbar
        val intent = Intent(context, UserProfileActivity::class.java)
        ActivityScenario.launch<UserProfileActivity>(intent).use {

            onView(withId(R.id.btn_save_health))
                .check(matches(isDisplayed()))
                .check(matches(isEnabled()))
                .check(matches(isClickable()))
        }
    }

    @Test
    fun testBackButtonWorks() {
        // Test: Back Button funktioniert
        val intent = Intent(context, UserProfileActivity::class.java)
        ActivityScenario.launch<UserProfileActivity>(intent).use { scenario ->

            onView(withId(R.id.back_button))
                .check(matches(isDisplayed()))
                .perform(click())

            scenario.onActivity { activity ->
                assertTrue("Activity should finish after back button",
                    activity.isFinishing || activity.isDestroyed)
            }
        }
    }

    @Test
    fun testCanTypeInFirstNameField() {
        // Test: Kann in Vorname-Feld schreiben
        val intent = Intent(context, UserProfileActivity::class.java)
        ActivityScenario.launch<UserProfileActivity>(intent).use {

            onView(withId(R.id.edit_first_name))
                .perform(click()) // Stelle sicher, dass das Feld fokussiert ist
                .perform(typeText("Max"))
                .perform(closeSoftKeyboard()) // Schließe Tastatur
                .check(matches(withText("Max")))
        }
    }

    @Test
    fun testCanTypeInLastNameField() {
        // Test: Kann in Nachname-Feld schreiben
        val intent = Intent(context, UserProfileActivity::class.java)
        ActivityScenario.launch<UserProfileActivity>(intent).use {

            onView(withId(R.id.edit_last_name))
                .perform(click()) // Stelle sicher, dass das Feld fokussiert ist
                .perform(typeText("Mustermann"))
                .perform(closeSoftKeyboard()) // Schließe Tastatur
                .check(matches(withText("Mustermann")))
        }
    }

    @Test
    fun testCanTypeInAgeField() {
        // Test: Kann Alter eingeben
        val intent = Intent(context, UserProfileActivity::class.java)
        ActivityScenario.launch<UserProfileActivity>(intent).use {

            onView(withId(R.id.edit_age))
                .perform(click()) // Stelle sicher, dass das Feld fokussiert ist
                .perform(typeText("25"))
                .perform(closeSoftKeyboard()) // Schließe Tastatur
                .check(matches(withText("25")))
        }
    }

    @Test
    fun testCanTypeInWeightField() {
        // Test: Kann Gewicht eingeben
        val intent = Intent(context, UserProfileActivity::class.java)
        ActivityScenario.launch<UserProfileActivity>(intent).use {

            onView(withId(R.id.edit_weight))
                .perform(click()) // Stelle sicher, dass das Feld fokussiert ist
                .perform(typeText("70.5"))
                .perform(closeSoftKeyboard()) // Schließe Tastatur
                .check(matches(withText("70.5")))
        }
    }

    @Test
    fun testCanTypeInHeightField() {
        // Test: Kann Größe eingeben
        val intent = Intent(context, UserProfileActivity::class.java)
        ActivityScenario.launch<UserProfileActivity>(intent).use {

            onView(withId(R.id.edit_height))
                .perform(click()) // Stelle sicher, dass das Feld fokussiert ist
                .perform(typeText("180"))
                .perform(closeSoftKeyboard()) // Schließe Tastatur
                .check(matches(withText("180")))
        }
    }

    @Test
    fun testCanTypeInBloodTypeField() {
        // Test: Kann Blutgruppe eingeben
        val intent = Intent(context, UserProfileActivity::class.java)
        ActivityScenario.launch<UserProfileActivity>(intent).use {

            onView(withId(R.id.edit_blood_type))
                .perform(click()) // Stelle sicher, dass das Feld fokussiert ist
                .perform(typeText("A+"))
                .perform(closeSoftKeyboard()) // Schließe Tastatur
                .check(matches(withText("A+")))
        }
    }

    @Test
    fun testCanClearFields() {
        // Test: Felder können geleert werden
        val intent = Intent(context, UserProfileActivity::class.java)
        ActivityScenario.launch<UserProfileActivity>(intent).use {

            // Gib zuerst Text ein
            onView(withId(R.id.edit_first_name))
                .perform(click()) // Stelle Focus sicher
                .perform(typeText("Test"))
                .perform(closeSoftKeyboard()) // Schließe Tastatur

            // Überprüfe, dass Text eingegeben wurde
            onView(withId(R.id.edit_first_name))
                .check(matches(withText("Test")))

            // Lösche den Text
            onView(withId(R.id.edit_first_name))
                .perform(click()) // Stelle Focus wieder sicher
                .perform(clearText())
                .check(matches(withText("")))
        }
    }

    @Test
    fun testCanReplaceText() {
        // Test: Text kann ersetzt werden (Alternative zu clearText)
        val intent = Intent(context, UserProfileActivity::class.java)
        ActivityScenario.launch<UserProfileActivity>(intent).use {

            onView(withId(R.id.edit_first_name))
                .perform(click())
                .perform(typeText("Alt"))
                .perform(closeSoftKeyboard())
                .check(matches(withText("Alt")))

            // Ersetze Text
            onView(withId(R.id.edit_first_name))
                .perform(click())
                .perform(replaceText("Neu"))
                .perform(closeSoftKeyboard())
                .check(matches(withText("Neu")))
        }
    }

    @Test
    fun testEmptyFormSubmission() {
        // Test: Leeres Formular absenden
        val intent = Intent(context, UserProfileActivity::class.java)
        ActivityScenario.launch<UserProfileActivity>(intent).use {

            // Schließe eventuelle Tastatur
            onView(withId(R.id.btn_save_health))
                .perform(closeSoftKeyboard())

            // Klicke Save ohne Daten einzugeben
            onView(withId(R.id.btn_save_health))
                .perform(click())

            // Activity sollte nicht schließen (Validation Error)
            onView(withId(R.id.edit_first_name))
                .check(matches(isDisplayed()))
        }
    }

    @Test
    fun testCompleteFormFillAndSave() {
        // Test: Vollständiges Ausfüllen und Speichern des Formulars
        val intent = Intent(context, UserProfileActivity::class.java)
        ActivityScenario.launch<UserProfileActivity>(intent).use { scenario ->

            // Fülle alle Felder aus
            onView(withId(R.id.edit_first_name))
                .perform(click(), typeText("Max"), closeSoftKeyboard())

            onView(withId(R.id.edit_last_name))
                .perform(click(), typeText("Mustermann"), closeSoftKeyboard())

            onView(withId(R.id.edit_age))
                .perform(click(), typeText("25"), closeSoftKeyboard())

            onView(withId(R.id.edit_weight))
                .perform(click(), typeText("75.0"), closeSoftKeyboard())

            onView(withId(R.id.edit_height))
                .perform(click(), typeText("180"), closeSoftKeyboard())

            onView(withId(R.id.edit_blood_type))
                .perform(click(), typeText("A+"), closeSoftKeyboard())

            // Überprüfe, dass alle Felder korrekt ausgefüllt sind
            onView(withId(R.id.edit_first_name)).check(matches(withText("Max")))
            onView(withId(R.id.edit_last_name)).check(matches(withText("Mustermann")))
            onView(withId(R.id.edit_age)).check(matches(withText("25")))
            onView(withId(R.id.edit_weight)).check(matches(withText("75.0")))
            onView(withId(R.id.edit_height)).check(matches(withText("180")))
            onView(withId(R.id.edit_blood_type)).check(matches(withText("A+")))

            // Speichere das Formular
            onView(withId(R.id.btn_save_health))
                .perform(click())

            // Optional: Überprüfe ob Activity beendet wird oder Success-Message angezeigt wird
            // Das hängt von der Implementierung der Activity ab
        }
    }

    @Test
    fun testScrollability() {
        // Test: UI ist scrollbar falls nötig
        val intent = Intent(context, UserProfileActivity::class.java)
        ActivityScenario.launch<UserProfileActivity>(intent).use {

            // Scrolle nach unten um sicherzustellen, dass alle Elemente erreichbar sind
            onView(withId(R.id.btn_save_health))
                .perform(scrollTo())
                .check(matches(isDisplayed()))

            // Scrolle nach oben
            onView(withId(R.id.edit_first_name))
                .perform(scrollTo())
                .check(matches(isDisplayed()))
        }
    }
}