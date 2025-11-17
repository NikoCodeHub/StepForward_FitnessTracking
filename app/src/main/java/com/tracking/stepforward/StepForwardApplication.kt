package com.tracking.stepforward

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application-Klasse für StepForward.
 * Mit @HiltAndroidApp annotiert für Hilt Dependency Injection.
 */
@HiltAndroidApp
class StepForwardApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        // Initialisierung falls notwendig
    }
}
