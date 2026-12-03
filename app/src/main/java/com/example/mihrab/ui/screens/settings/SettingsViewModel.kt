package com.example.mihrab.ui.screens.settings

import android.app.Application
import android.content.Context
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private val Context.mihrabPreferences by preferencesDataStore(name = "mihrab_settings")

internal enum class MihrabSetting(preferenceName: String) {
    LightNavigation("light_navigation"),
    GyroscopeNavigation("gyroscope_navigation"),
    ProximityPause("proximity_pause"),
    MorningReminder("morning_reminder"),
    EveningReminder("evening_reminder");

    val key = booleanPreferencesKey(preferenceName)
    val isReminder: Boolean get() = this == MorningReminder || this == EveningReminder
}

internal data class MihrabSettings(
    val lightNavigation: Boolean = true,
    val gyroscopeNavigation: Boolean = true,
    val proximityPause: Boolean = true,
    val morningReminder: Boolean = true,
    val eveningReminder: Boolean = true
) {
    operator fun get(setting: MihrabSetting): Boolean = when (setting) {
        MihrabSetting.LightNavigation -> lightNavigation
        MihrabSetting.GyroscopeNavigation -> gyroscopeNavigation
        MihrabSetting.ProximityPause -> proximityPause
        MihrabSetting.MorningReminder -> morningReminder
        MihrabSetting.EveningReminder -> eveningReminder
    }
}

internal class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val store = application.mihrabPreferences
    private val mutableSaveError = MutableStateFlow(false)
    val saveError = mutableSaveError.asStateFlow()

    val settings: StateFlow<MihrabSettings?> = store.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { preferences ->
            val defaults = MihrabSettings()
            fun enabled(setting: MihrabSetting) = preferences[setting.key] ?: defaults[setting]
            MihrabSettings(
                lightNavigation = enabled(MihrabSetting.LightNavigation),
                gyroscopeNavigation = enabled(MihrabSetting.GyroscopeNavigation),
                proximityPause = enabled(MihrabSetting.ProximityPause),
                morningReminder = enabled(MihrabSetting.MorningReminder),
                eveningReminder = enabled(MihrabSetting.EveningReminder)
            )
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, initialValue = null)

    @Suppress("DEPRECATION")
    val versionName = application.packageManager.getPackageInfo(application.packageName, 0).versionName.orEmpty()

    fun setEnabled(setting: MihrabSetting, enabled: Boolean) {
        save { it[setting.key] = enabled }
    }

    fun restoreDefaults() {
        save { preferences ->
            MihrabSetting.entries.forEach { preferences.remove(it.key) }
        }
    }

    private fun save(change: (MutablePreferences) -> Unit) {
        viewModelScope.launch {
            mutableSaveError.value = try {
                store.edit { change(it) }
                false
            } catch (_: IOException) {
                true
            }
        }
    }
}
