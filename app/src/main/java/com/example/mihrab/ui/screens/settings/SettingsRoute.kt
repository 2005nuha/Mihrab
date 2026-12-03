package com.example.mihrab.ui.screens.settings

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mihrab.R
import com.example.mihrab.notifications.AthkarReminders
import com.example.mihrab.ui.sensors.SmartSensorsViewModel

internal enum class DeviceSensor(val type: Int, @get:StringRes val label: Int) {
    Light(Sensor.TYPE_LIGHT, R.string.settings_light),
    Gyroscope(Sensor.TYPE_GYROSCOPE, R.string.settings_gyroscope),
    Proximity(Sensor.TYPE_PROXIMITY, R.string.settings_proximity),
    Accelerometer(Sensor.TYPE_ACCELEROMETER, R.string.settings_accelerometer),
    MagneticField(Sensor.TYPE_MAGNETIC_FIELD, R.string.settings_magnetic_field)
}

@Composable
internal fun SettingsRoute(viewModel: SettingsViewModel, sensors: SmartSensorsViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val activity = LocalActivity.current
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val saveError by viewModel.saveError.collectAsStateWithLifecycle()
    val availability = remember(sensors) {
        DeviceSensor.entries.associateWith { sensors.hasDeviceSensor(it.type) }
    }
    var notificationsAllowed by remember { mutableStateOf(AthkarReminders.canPost(context)) }
    var askedForPermission by rememberSaveable { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        notificationsAllowed = AthkarReminders.canPost(context)
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        notificationsAllowed = AthkarReminders.canPost(context)
    }

    fun allowNotifications() {
        if (AthkarReminders.canPost(context)) {
            notificationsAllowed = true
            return
        }
        val permission = Manifest.permission.POST_NOTIFICATIONS
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            context.checkSelfPermission(permission) != PackageManager.PERMISSION_GRANTED &&
            (!askedForPermission || activity?.shouldShowRequestPermissionRationale(permission) == true)
        ) {
            askedForPermission = true
            permissionLauncher.launch(permission)
        } else {
            val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            } else {
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
            }
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }

    SettingsScreen(
        settings = settings,
        saveError = saveError,
        notificationsAllowed = notificationsAllowed,
        sensorAvailability = availability,
        versionName = viewModel.versionName,
        onBack = onBack,
        onSettingChanged = { setting, enabled ->
            viewModel.setEnabled(setting, enabled)
            if (setting.isReminder && enabled) allowNotifications()
        },
        onAllowNotifications = ::allowNotifications,
        onRestoreDefaults = viewModel::restoreDefaults
    )
}
