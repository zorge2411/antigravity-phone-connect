package com.antigravity.phoneconnect

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application class for Antigravity Phone Connect.
 * Required for Hilt dependency injection.
 */
@HiltAndroidApp
class AntigravityApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Application initialization
    }
}
