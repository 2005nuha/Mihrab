package com.example.mihrab.ui.screens.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mihrab.R
import com.example.mihrab.ui.components.DecorativeDivider
import com.example.mihrab.ui.components.IslamicCornerOrnament
import com.example.mihrab.ui.components.MihrabBackground
import com.example.mihrab.ui.components.MihrabGlyph
import com.example.mihrab.ui.components.MihrabIcon
import com.example.mihrab.ui.components.MihrabIconButton
import com.example.mihrab.ui.components.MihrabWordmark
import com.example.mihrab.ui.theme.AntiqueGold
import com.example.mihrab.ui.theme.CardCream
import com.example.mihrab.ui.theme.DeepEmerald
import com.example.mihrab.ui.theme.Midnight
import com.example.mihrab.ui.theme.MihrabTheme
import com.example.mihrab.ui.theme.WarmSand

private enum class SettingsDialog(@get:StringRes val title: Int) {
    Sensors(R.string.settings_sensor_status),
    Guide(R.string.settings_guide),
    About(R.string.settings_about),
    Restore(R.string.settings_restore)
}

private val SettingsShape = RoundedCornerShape(18.dp)
private val SettingsBorder = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.48f))

@Composable
internal fun SettingsScreen(
    settings: MihrabSettings?,
    saveError: Boolean,
    notificationsAllowed: Boolean,
    sensorAvailability: Map<DeviceSensor, Boolean>,
    versionName: String,
    onBack: () -> Unit,
    onSettingChanged: (MihrabSetting, Boolean) -> Unit,
    onAllowNotifications: () -> Unit,
    onRestoreDefaults: () -> Unit
) {
    var dialog by rememberSaveable { mutableStateOf<SettingsDialog?>(null) }
    MihrabBackground(Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier.fillMaxSize().safeDrawingPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()
                    .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SettingsHeader(onBack)
                SettingsSection(R.string.settings_smart_experience) {
                    SettingSwitch(settings, MihrabSetting.LightNavigation, R.string.settings_light,
                        R.string.settings_light_description, onSettingChanged)
                    SettingsDivider()
                    SettingSwitch(settings, MihrabSetting.GyroscopeNavigation, R.string.sensor_motion,
                        R.string.settings_motion_description, onSettingChanged)
                    SettingsDivider()
                    SettingSwitch(settings, MihrabSetting.ProximityPause, R.string.settings_proximity,
                        R.string.settings_proximity_description, onSettingChanged)
                }
                SettingsSection(R.string.settings_reminders) {
                    SettingSwitch(settings, MihrabSetting.MorningReminder, R.string.settings_morning_reminder,
                        R.string.settings_morning_reminder_description, onSettingChanged)
                    SettingsDivider()
                    SettingSwitch(settings, MihrabSetting.EveningReminder, R.string.settings_evening_reminder,
                        R.string.settings_evening_reminder_description, onSettingChanged)
                    SettingsDivider()
                    Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                        SettingsBody(R.string.settings_reminders_explanation)
                        if (settings != null && !notificationsAllowed &&
                            (settings.morningReminder || settings.eveningReminder)
                        ) {
                            SettingsBody(R.string.settings_notifications_blocked)
                            TextButton(onClick = onAllowNotifications) {
                                Text(stringResource(R.string.settings_allow_notifications))
                            }
                        }
                    }
                }
                SettingsDialog.entries.forEach { item ->
                    Surface(
                        onClick = { dialog = item },
                        modifier = Modifier.fillMaxWidth(),
                        shape = SettingsShape,
                        color = CardCream,
                        border = SettingsBorder,
                        shadowElevation = 2.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(stringResource(item.title), Modifier.weight(1f), color = DeepEmerald,
                                style = MaterialTheme.typography.labelLarge)
                            MihrabIcon(MihrabGlyph.Chevron, Modifier.size(20.dp))
                        }
                    }
                }
                if (saveError) SettingsBody(R.string.settings_save_error)
            }
        }
    }

    dialog?.let { item ->
        val dismiss = { dialog = null }
        AlertDialog(
            onDismissRequest = dismiss,
            title = { Text(stringResource(item.title), style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when (item) {
                        SettingsDialog.Sensors -> SensorAvailabilityContent(sensorAvailability)
                        SettingsDialog.Guide -> GuideContent()
                        SettingsDialog.About -> AboutContent(versionName)
                        SettingsDialog.Restore -> SettingsBody(R.string.settings_restore_confirmation)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (item == SettingsDialog.Restore) onRestoreDefaults()
                    dismiss()
                }) {
                    Text(stringResource(if (item == SettingsDialog.Restore) R.string.settings_restore_confirm
                    else R.string.settings_close))
                }
            },
            dismissButton = if (item == SettingsDialog.Restore) {
                { TextButton(onClick = dismiss) { Text(stringResource(R.string.settings_cancel)) } }
            } else null,
            containerColor = CardCream,
            titleContentColor = DeepEmerald,
            textContentColor = Midnight,
            shape = SettingsShape
        )
    }
}

@Composable
private fun SettingsHeader(onBack: () -> Unit) {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        IslamicCornerOrnament(Modifier.align(AbsoluteAlignment.TopRight).size(74.dp), alpha = 0.58f)
        MihrabIconButton(MihrabGlyph.Back, stringResource(R.string.navigate_back), onBack,
            Modifier.align(AbsoluteAlignment.TopLeft))
        Column(
            modifier = Modifier.padding(horizontal = 52.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(stringResource(R.string.settings_title), Modifier.semantics { heading() },
                color = DeepEmerald, textAlign = TextAlign.Center, style = MaterialTheme.typography.headlineMedium)
            Text(stringResource(R.string.settings_subtitle), color = Midnight,
                textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyMedium)
            DecorativeDivider(Modifier.width(110.dp))
        }
    }
}

@Composable
private fun SettingsSection(@StringRes title: Int, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(stringResource(title), Modifier.semantics { heading() }, color = DeepEmerald,
            style = MaterialTheme.typography.titleLarge)
        Surface(Modifier.fillMaxWidth(), shape = SettingsShape, color = CardCream,
            border = SettingsBorder, shadowElevation = 2.dp) {
            Column { content() }
        }
    }
}

@Composable
private fun SettingSwitch(
    settings: MihrabSettings?,
    setting: MihrabSetting,
    @StringRes title: Int,
    @StringRes description: Int,
    onSettingChanged: (MihrabSetting, Boolean) -> Unit
) {
    val label = stringResource(title)
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(label, color = DeepEmerald, style = MaterialTheme.typography.labelLarge)
            SettingsBody(description)
        }
        Switch(
            checked = settings?.get(setting) ?: false,
            onCheckedChange = { onSettingChanged(setting, it) },
            enabled = settings != null,
            modifier = Modifier.semantics { contentDescription = label }
        )
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = WarmSand)
}

@Composable
private fun SettingsBody(@StringRes text: Int) {
    Text(stringResource(text), color = Midnight, style = MaterialTheme.typography.bodyMedium)
}

@Composable
private fun SensorAvailabilityContent(availability: Map<DeviceSensor, Boolean>) {
    DeviceSensor.entries.forEach { sensor ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(sensor.label), Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            Text(
                stringResource(if (availability[sensor] == true) R.string.settings_sensor_available
                else R.string.sensor_not_available),
                color = DeepEmerald,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
private fun GuideContent() {
    SettingsBody(R.string.settings_guide_light)
    SettingsBody(R.string.settings_guide_rotation)
    SettingsBody(R.string.settings_guide_audio)
    SettingsBody(R.string.settings_guide_brightness)
    SettingsBody(R.string.settings_guide_qibla)
}

@Composable
private fun AboutContent(versionName: String) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Image(painterResource(R.drawable.mihrab_logo), contentDescription = null, modifier = Modifier.size(76.dp))
        MihrabWordmark(MaterialTheme.typography.headlineMedium)
        Text(stringResource(R.string.settings_version, versionName), color = DeepEmerald,
            style = MaterialTheme.typography.labelMedium)
        Text(stringResource(R.string.settings_about_description), textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium)
        Text(stringResource(R.string.settings_technologies), textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium)
        Text(stringResource(R.string.settings_course), textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium)
    }
}

@Preview(name = "Settings (Arabic)", locale = "ar", widthDp = 390, heightDp = 940)
@Composable
private fun SettingsScreenPreview() {
    MihrabTheme {
        SettingsScreen(
            settings = MihrabSettings(eveningReminder = false),
            saveError = false,
            notificationsAllowed = true,
            sensorAvailability = DeviceSensor.entries.associateWith { it != DeviceSensor.Gyroscope },
            versionName = "1.0",
            onBack = {},
            onSettingChanged = { _, _ -> },
            onAllowNotifications = {},
            onRestoreDefaults = {}
        )
    }
}
