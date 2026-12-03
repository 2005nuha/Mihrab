package com.example.mihrab

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.ViewModelProvider
import com.example.mihrab.notifications.reminderMode
import com.example.mihrab.ui.navigation.MihrabNavHost
import com.example.mihrab.ui.screens.athkar.AthkarMode
import com.example.mihrab.ui.screens.settings.SettingsViewModel
import com.example.mihrab.ui.sensors.SmartSensorsViewModel
import com.example.mihrab.ui.theme.Ivory
import com.example.mihrab.ui.theme.MihrabTheme
import com.example.mihrab.ui.theme.Midnight

private const val PendingReminderKey = "pending_athkar_reminder"

class MainActivity : ComponentActivity() {
    private var pendingReminder by mutableStateOf<AthkarMode?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pendingReminder = if (savedInstanceState == null) {
            reminderMode(intent)
        } else {
            AthkarMode.entries.firstOrNull { it.name == savedInstanceState.getString(PendingReminderKey) }
        }
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(0, Midnight.toArgb()),
            navigationBarStyle = SystemBarStyle.light(Ivory.toArgb(), Midnight.toArgb())
        )
        val sensors = ViewModelProvider(this)[SmartSensorsViewModel::class.java]
        val settings = ViewModelProvider(this)[SettingsViewModel::class.java]
        setContent {
            MihrabTheme {
                MihrabNavHost(
                    sensors = sensors,
                    settings = settings,
                    reminder = pendingReminder,
                    onReminderHandled = { handled ->
                        if (pendingReminder == handled) pendingReminder = null
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        reminderMode(intent)?.let { pendingReminder = it }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(PendingReminderKey, pendingReminder?.name)
    }
}


