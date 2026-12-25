package com.photobeat.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.photobeat.app.ui.PhotoBeatRoot

private const val KEY_ASKED_NOTIFICATIONS = "asked_notifications"

class MainActivity : ComponentActivity() {

    private val notificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        askForNotificationPermission()
        // The direction follows the language in force, which the root decides; Arabic reads
        // right to left and the other five languages left to right.
        setContent { PhotoBeatRoot() }
    }

    /**
     * The export shows its progress in a notification. Without this permission the export
     * still runs, but the user would see nothing outside the app, so ask once at start.
     */
    private fun askForNotificationPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val preferences = getSharedPreferences("photobeat_prefs", MODE_PRIVATE)
        if (preferences.getBoolean(KEY_ASKED_NOTIFICATIONS, false)) return
        preferences.edit().putBoolean(KEY_ASKED_NOTIFICATIONS, true).apply()
        val granted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
