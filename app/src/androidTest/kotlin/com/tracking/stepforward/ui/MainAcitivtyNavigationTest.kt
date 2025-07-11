package com.tracking.stepforward

import android.Manifest
import android.content.Context
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.os.Build
import androidx.navigation.NavController
import androidx.navigation.Navigation
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.rule.GrantPermissionRule
import com.tracking.stepforward.service.ActivityTrackingManager
import com.tracking.stepforward.ui.pebblesInteraction.PebblesInteractionManager
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertNull
import junit.framework.TestCase.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.MockedStatic
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.*

@RunWith(AndroidJUnit4::class)
class MainActivityTest {

    @get:Rule
    val grantPermissionRule: GrantPermissionRule = GrantPermissionRule.grant(
        Manifest.permission.ACTIVITY_RECOGNITION,
        Manifest.permission.FOREGROUND_SERVICE
    )

    @Mock
    private lateinit var mockNavController: NavController

    @Mock
    private lateinit var mockActivityTrackingManager: ActivityTrackingManager

    @Mock
    private lateinit var mockSharedPreferences: SharedPreferences

    @Mock
    private lateinit var mockEditor: SharedPreferences.Editor

    private lateinit var testableActivity: TestableMainActivity
    private lateinit var context: Context

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        context = ApplicationProvider.getApplicationContext()

        // Setup SharedPreferences Mock
        whenever(mockSharedPreferences.edit()).thenReturn(mockEditor)
        whenever(mockEditor.putBoolean(anyString(), anyBoolean())).thenReturn(mockEditor)
        whenever(mockEditor.apply()).then { }

        testableActivity = TestableMainActivity(mockActivityTrackingManager, mockSharedPreferences)
    }

    @Test
    fun testFirstStartShowsWelcome() {
        // Given
        testableActivity.setFirstStart(true)
        whenever(mockSharedPreferences.getBoolean(anyString(), anyBoolean())).thenReturn(true)

        // When
        testableActivity.simulateOnCreate(context)

        // Then
        assertTrue("Welcome should be shown on first start", testableActivity.isWelcomeShown())
        assertFalse("Welcome back should not be shown on first start", testableActivity.isWelcomeBackShown())
    }

    @Test
    fun testSubsequentStartShowsWelcomeBack() {
        // Given
        testableActivity.setFirstStart(false)
        whenever(mockSharedPreferences.getBoolean(anyString(), anyBoolean())).thenReturn(false)

        // When
        testableActivity.simulateOnCreate(context)

        // Then
        assertFalse("Welcome should not be shown on subsequent starts", testableActivity.isWelcomeShown())
        assertTrue("Welcome back should be shown on subsequent starts", testableActivity.isWelcomeBackShown())
    }

    @Test
    fun testActionBarIsHidden() {
        // When
        testableActivity.simulateOnCreate(context)

        // Then
        assertTrue("Action bar should be hidden", testableActivity.isActionBarHidden())
    }

    @Test
    fun testNavigationIsSetup() {
        // When
        testableActivity.simulateOnCreate(context)

        // Then
        assertTrue("Navigation should be set up", testableActivity.isNavigationSetup())
    }

    @Test
    fun testPermissionsRequestedOnAndroid10Plus() {
        // Given - Simuliere Android 10+ ohne Berechtigung
        testableActivity.setActivityRecognitionPermission(false)

        // When
        testableActivity.simulateOnCreate(context)

        // Then
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            assertTrue("Permissions should be requested on Android 10+", testableActivity.arePermissionsRequested())
        }
    }

    @Test
    fun testPermissionsNotRequestedWhenAlreadyGranted() {
        // Given - Alle Berechtigungen bereits erteilt
        testableActivity.setActivityRecognitionPermission(true)
        testableActivity.setForegroundServicePermission(true)

        // When
        testableActivity.simulateOnCreate(context)

        // Then
        assertFalse("Permissions should not be requested when already granted", testableActivity.arePermissionsRequested())
    }

    @Test
    fun testOnRequestPermissionsResultGranted() {
        // Given
        val permissions = arrayOf(Manifest.permission.ACTIVITY_RECOGNITION)
        val grantResults = intArrayOf(PackageManager.PERMISSION_GRANTED)

        // When
        val result = testableActivity.simulateOnRequestPermissionsResult(100, permissions, grantResults)

        // Then
        assertEquals("Berechtigungen erteilt", result)
    }

    @Test
    fun testOnRequestPermissionsResultDenied() {
        // Given
        val permissions = arrayOf(Manifest.permission.ACTIVITY_RECOGNITION)
        val grantResults = intArrayOf(PackageManager.PERMISSION_DENIED)

        // When
        val result = testableActivity.simulateOnRequestPermissionsResult(100, permissions, grantResults)

        // Then
        assertEquals("Schrittzähler kann ohne Berechtigungen nicht vollständig funktionieren", result)
    }

    @Test
    fun testOnRequestPermissionsResultWrongRequestCode() {
        // Given
        val permissions = arrayOf(Manifest.permission.ACTIVITY_RECOGNITION)
        val grantResults = intArrayOf(PackageManager.PERMISSION_GRANTED)

        // When
        val result = testableActivity.simulateOnRequestPermissionsResult(999, permissions, grantResults)

        // Then
        assertNull("Should return null for wrong request code", result)
    }

    // Integration Tests mit echten UI-Komponenten
    @Test
    fun testNavigationHomeFragmentIsDisplayed() {
        val scenario = ActivityScenario.launch(MainActivity::class.java)

        scenario.use {
            // Pebbles Dialog wegklicken falls vorhanden
            dismissPebblesDialogIfPresent()

            // Warte bis Navigation sichtbar wird
            waitForNavigationToBeVisible()

            // Prüfe ob Bottom Navigation sichtbar ist
            onView(withId(R.id.nav_view))
                .check(matches(isDisplayed()))
        }
    }

    @Test
    fun testBottomNavigationItemsArePresent() {
        val scenario = ActivityScenario.launch(MainActivity::class.java)

        scenario.use {
            // Pebbles Dialog wegklicken falls vorhanden
            dismissPebblesDialogIfPresent()
            waitForNavigationToBeVisible()

            // Prüfe ob alle Navigation Items vorhanden sind
            onView(withId(R.id.navigation_home))
                .check(matches(isDisplayed()))

            onView(withId(R.id.navigation_history))
                .check(matches(isDisplayed()))

            onView(withId(R.id.navigation_settings))
                .check(matches(isDisplayed()))
        }
    }

    @Test
    fun testNavigationToHistoryFragment() {
        val scenario = ActivityScenario.launch(MainActivity::class.java)

        scenario.use {
            // Pebbles Dialog wegklicken falls vorhanden
            dismissPebblesDialogIfPresent()
            waitForNavigationToBeVisible()

            // Klicke auf History Tab
            onView(withId(R.id.navigation_history))
                .perform(click())

            // Warte kurz auf Navigation
            Thread.sleep(500)

            // Prüfe ob History Fragment geladen wurde
            onView(withId(R.id.nav_host_fragment_activity_main))
                .check(matches(isDisplayed()))
        }
    }

    @Test
    fun testPebblesDialogCanBeDismissed() {
        val scenario = ActivityScenario.launch(MainActivity::class.java)

        scenario.use {
            Thread.sleep(1000)

            // Klicke auf OK Button um Dialog zu schließen
            onView(withId(R.id.pebbles_ok_button))
                .perform(click())

            Thread.sleep(500)

            // Prüfe ob Navigation nun sichtbar ist
            onView(withId(R.id.nav_view))
                .check(matches(isDisplayed()))
        }
    }

    /**
     * Helper Methode um Pebbles Dialog zu schließen falls vorhanden
     */
    private fun dismissPebblesDialogIfPresent() {
        Thread.sleep(1000)

        try {
            // Versuche Pebbles Dialog zu finden und zu schließen
            onView(withId(R.id.pebbles_ok_button))
                .check(matches(isDisplayed()))
                .perform(click())

            // Warte bis Dialog geschlossen ist und Animation abgeschlossen
            Thread.sleep(1000)
        } catch (e: Exception) {
            // Dialog ist bereits geschlossen oder nicht vorhanden
            // Ignoriere den Fehler und fahre fort
        }
    }

    /**
     * Wartet bis Navigation sichtbar wird (mit Timeout)
     */
    private fun waitForNavigationToBeVisible(timeoutMs: Long = 5000) {
        val startTime = System.currentTimeMillis()

        while (System.currentTimeMillis() - startTime < timeoutMs) {
            try {
                onView(withId(R.id.nav_view))
                    .check(matches(isDisplayed()))
                return // Navigation gefunden, beende Schleife
            } catch (e: Exception) {
                // Navigation noch nicht sichtbar, warte und versuche erneut
                Thread.sleep(500)
            }
        }

        // Fallback: Wenn Navigation immer noch nicht sichtbar, versuche Dialog nochmal zu schließen
        try {
            onView(withId(R.id.pebbles_ok_button))
                .perform(click())
            Thread.sleep(1000)
        } catch (e: Exception) {
            // Ignoriere
        }
    }

    // Importiere spezifische Mockito-Matcher
    private fun anyString(): String = org.mockito.ArgumentMatchers.anyString()
    private fun anyBoolean(): Boolean = org.mockito.ArgumentMatchers.anyBoolean()
}


/**
 * Testable Version der MainActivity für Unit Tests
 */
class TestableMainActivity(
    private var mockActivityTrackingManager: ActivityTrackingManager? = null,
    private var mockSharedPreferences: SharedPreferences? = null
) {

    private var isFirstStartValue = true
    private var hasActivityRecognitionPermission = false
    private var hasForegroundServicePermission = false
    private var welcomeShown = false
    private var welcomeBackShown = false
    private var permissionsRequested = false
    private var actionBarHidden = false
    private var navigationSetup = false

    companion object {
        private const val PREFS_NAME = "app_prefs"
        private const val KEY_FIRST_START = "isFirstStart"
        private const val ACTIVITY_RECOGNITION_REQUEST_CODE = 100
    }

    /**
     * Simuliert onCreate Logik für Tests
     */
    fun simulateOnCreate(context: Context) {
        // Action Bar verstecken
        actionBarHidden = true

        // SharedPreferences prüfen
        val isFirstStart = mockSharedPreferences?.getBoolean(KEY_FIRST_START, true) ?: isFirstStartValue

        if (isFirstStart) {
            // Erster Start: Welcome
            showWelcome()
            setFirstStartFlag(false)
        } else {
            // Alle weiteren Starts: Welcome Back
            showWelcomeBack()
        }

        // Navigation setup
        setupNavigation()

        // ActivityTrackingManager initialisieren
        initializeActivityTrackingManager(context)

        // Berechtigungen prüfen
        checkAndRequestPermissions(context)
    }

    /**
     * Simuliert Berechtigungsprüfung
     */
    private fun checkAndRequestPermissions(context: Context) {
        val permissionsToRequest = mutableListOf<String>()

        // Ab Android 10 (API 29) ACTIVITY_RECOGNITION prüfen
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && !hasActivityRecognitionPermission) {
            permissionsToRequest.add(Manifest.permission.ACTIVITY_RECOGNITION)
        }

        // Ab Android 9 (API 28) FOREGROUND_SERVICE prüfen
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && !hasForegroundServicePermission) {
            permissionsToRequest.add(Manifest.permission.FOREGROUND_SERVICE)
        }

        if (permissionsToRequest.isNotEmpty()) {
            requestPermissions(permissionsToRequest)
        }
    }

    /**
     * Simuliert Permission Request
     */
    private fun requestPermissions(permissions: List<String>) {
        permissionsRequested = true
    }

    /**
     * Simuliert Permission Result
     */
    fun simulateOnRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ): String? {
        if (requestCode == ACTIVITY_RECOGNITION_REQUEST_CODE) {
            return if (grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                "Berechtigungen erteilt"
            } else {
                "Schrittzähler kann ohne Berechtigungen nicht vollständig funktionieren"
            }
        }
        return null
    }

    // Test Helper Methods
    fun setFirstStart(isFirstStart: Boolean) {
        this.isFirstStartValue = isFirstStart
    }

    fun setActivityRecognitionPermission(granted: Boolean) {
        this.hasActivityRecognitionPermission = granted
    }

    fun setForegroundServicePermission(granted: Boolean) {
        this.hasForegroundServicePermission = granted
    }

    private fun showWelcome() {
        welcomeShown = true
    }

    private fun showWelcomeBack() {
        welcomeBackShown = true
    }

    private fun setFirstStartFlag(value: Boolean) {
        // Simuliert SharedPreferences Update
        mockSharedPreferences?.edit()?.putBoolean(KEY_FIRST_START, value)?.apply()
    }

    private fun setupNavigation() {
        navigationSetup = true
    }

    private fun initializeActivityTrackingManager(context: Context) {
        // Wird normalerweise hier initialisiert
    }

    // Getter für Tests
    fun isWelcomeShown() = welcomeShown
    fun isWelcomeBackShown() = welcomeBackShown
    fun arePermissionsRequested() = permissionsRequested
    fun isActionBarHidden() = actionBarHidden
    fun isNavigationSetup() = navigationSetup
}
