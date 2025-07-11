package com.tracking.stepforward

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.navigation.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.tracking.stepforward.service.ActivityTrackingManager
import com.tracking.stepforward.ui.pebblesInteraction.PebblesInteractionManager
import com.tracking.stepforward.R
import com.tracking.stepforward.databinding.ActivityMainBinding
import com.google.android.material.bottomnavigation.BottomNavigationView

/**
 * Main-Activity der App. Kümmert sich um:
 * - Erst-Start-Dialog (Welcome / Welcome Back)
 * - Einrichtung der Bottom-Navigation
 * - Initialisierung des ActivityTrackingManager
 * - Prüfung und Anforderung notwendiger Berechtigungen
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val ACTIVITY_RECOGNITION_REQUEST_CODE = 100
    private val FOREGROUND_SERVICE_REQUEST_CODE = 101
    private lateinit var activityTrackingManager: ActivityTrackingManager

    // SharedPreferences-Schlüssel für den Erststart
    private val PREFS_NAME = "app_prefs"
    private val KEY_FIRST_START = "isFirstStart"

    /**
     * Wird beim Start der Activity aufgerufen.
     * Versteckt die ActionBar, zeigt Begrüßung, richtet Navigation ein,
     * initialisiert den Tracking-Manager und prüft Berechtigungen.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        supportActionBar?.hide()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val isFirstStart = prefs.getBoolean(KEY_FIRST_START, true)

        if (isFirstStart) {
            PebblesInteractionManager.showWelcome(this)
            prefs.edit()
                .putBoolean(KEY_FIRST_START, false)
                .apply()
        } else {
            PebblesInteractionManager.showWelcomeBack(this)
        }

        setupNavigation()
        activityTrackingManager = ActivityTrackingManager(this)
        checkAndRequestPermissions()
    }

    /**
     * Richtet BottomNavigationView und ActionBar mit NavController ein.
     */
    private fun setupNavigation() {
        val navView: BottomNavigationView = binding.navView
        val navController = findNavController(R.id.nav_host_fragment_activity_main)
        val appBarConfiguration = AppBarConfiguration(
            setOf(
                R.id.navigation_home,
                R.id.navigation_history,
                R.id.navigation_settings
            )
        )
        setupActionBarWithNavController(navController, appBarConfiguration)
        navView.setupWithNavController(navController)
    }

    /**
     * Prüft erforderliche Berechtigungen (Activity Recognition, Foreground Service)
     * und fordert sie bei Bedarf an.
     */
    private fun checkAndRequestPermissions() {
        val permissionsToRequest = mutableListOf<String>()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACTIVITY_RECOGNITION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            permissionsToRequest.add(Manifest.permission.ACTIVITY_RECOGNITION)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P &&
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.FOREGROUND_SERVICE
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            permissionsToRequest.add(Manifest.permission.FOREGROUND_SERVICE)
        }

        if (permissionsToRequest.isNotEmpty()) {
            ActivityCompat.requestPermissions(
                this,
                permissionsToRequest.toTypedArray(),
                ACTIVITY_RECOGNITION_REQUEST_CODE
            )
        }
    }

    /**
     * Callback für das Ergebnis der Berechtigungsanfrage.
     * Informiert den Nutzer, ob alle Berechtigungen erteilt wurden.
     */
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == ACTIVITY_RECOGNITION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                Toast.makeText(
                    this,
                    "Berechtigungen erteilt",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                Toast.makeText(
                    this,
                    "Schrittzähler kann ohne Berechtigungen nicht vollständig funktionieren",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    /**
     * Wird beim Zerstören der Activity aufgerufen.
     * Foreground-Service bleibt aktiv, daher keine Stopp-Logik hier.
     */
    override fun onDestroy() {
        super.onDestroy()
        // Intentionally left empty: ActivityTrackingManager läuft als Foreground-Service weiter
    }
}
