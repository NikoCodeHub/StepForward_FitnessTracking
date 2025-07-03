package com.example.stepforward_snapshot_10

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
import com.example.stepforward_snapshot_10.databinding.ActivityMainBinding
import com.example.stepforward_snapshot_10.service.ActivityTrackingManager
import com.example.stepforward_snapshot_10.ui.pebblesInteraction.PebblesInteractionManager
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val ACTIVITY_RECOGNITION_REQUEST_CODE = 100
    private val FOREGROUND_SERVICE_REQUEST_CODE = 101
    private lateinit var activityTrackingManager: ActivityTrackingManager

    // Name und Schlüssel für SharedPreferences
    private val PREFS_NAME = "app_prefs"
    private val KEY_FIRST_START = "isFirstStart"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (supportActionBar != null) {
            supportActionBar?.hide()
        }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // SharedPreferences laden
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val isFirstStart = prefs.getBoolean(KEY_FIRST_START, true)

        if (isFirstStart) {
            // Erster Start: Welcome
            PebblesInteractionManager.showWelcome(this)
            // Flag setzen, damit es beim nächsten Mal welcome_back heißt
            prefs.edit()
                .putBoolean(KEY_FIRST_START, false)
                .apply()
        } else {
            // Alle weiteren Starts: Welcome Back
            PebblesInteractionManager.showWelcomeBack(this)
        }

        // Navigation setup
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

        // StepManager initialisieren
        activityTrackingManager = ActivityTrackingManager(this)

        // Berechtigungen prüfen und anfordern
        checkAndRequestPermissions()
    }

    private fun checkAndRequestPermissions() {
        val permissionsToRequest = mutableListOf<String>()

        // Ab Android 10 (API 29) benötigen wir ACTIVITY_RECOGNITION
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACTIVITY_RECOGNITION
            ) != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.ACTIVITY_RECOGNITION)
        }

        // Ab Android 9 (API 28) benötigen wir FOREGROUND_SERVICE
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P &&
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.FOREGROUND_SERVICE
            ) != PackageManager.PERMISSION_GRANTED) {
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

    override fun onDestroy() {
        super.onDestroy()
        // StepManager nicht stoppen, da er als Foreground-Service läuft
    }
}
