package com.example.mihrab.ui.screens.athkar

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.provider.Settings
import android.view.Window
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mihrab.ui.components.LiveSensorStatusCard
import com.example.mihrab.ui.screens.settings.MihrabSettings
import com.example.mihrab.ui.sensors.SensorReadings
import kotlinx.coroutines.flow.StateFlow

@Composable
internal fun AthkarRoute(
    mode: AthkarMode,
    viewModel: AthkarViewModel,
    readings: StateFlow<SensorReadings>,
    settings: StateFlow<MihrabSettings?>,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val brightness = remember(context) { context.findWindow()?.let(::AthkarWindowBrightness) }
    LifecycleResumeEffect(readings, viewModel, brightness) {
        viewModel.activate(mode, brightness?.begin(), readings, settings)
        onPauseOrDispose {
            viewModel.deactivate()
            brightness?.restore()
        }
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    AthkarScreen(
        uiState = uiState ?: AthkarUiState(mode),
        sensorStatus = { LiveSensorStatusCard(readings, Modifier.fillMaxWidth()) },
        onBack = onBack,
        onPlayPause = viewModel::togglePlayback,
        onSeek = viewModel::seekTo,
        onSkip = viewModel::skipBy,
        onBrightnessChange = { value ->
            brightness?.apply(value)?.let(viewModel::updateBrightness)
        }
    )
}

private tailrec fun Context.findWindow(): Window? = when (this) {
    is Activity -> window
    is ContextWrapper -> baseContext.findWindow()
    else -> null
}

private class AthkarWindowBrightness(private val window: Window) {
    private var original: Float? = null
    private var selected: Float? = null

    fun begin(): Float? {
        val previous = window.attributes.screenBrightness
        original = previous
        selected?.let { return apply(it) }
        if (previous >= 0f) return previous.coerceIn(0f, 1f)
        val systemLevel = try {
            Settings.System.getInt(window.context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, -1)
        } catch (_: SecurityException) {
            -1
        }
        return systemLevel.takeIf { it in 0..255 }?.div(255f)
    }

    fun apply(value: Float): Float? {
        if (original == null) return null
        val brightness = value.coerceIn(MinimumAthkarBrightness, 1f)
        selected = brightness
        setWindowBrightness(brightness)
        return brightness
    }

    fun restore() {
        original?.let(::setWindowBrightness)
        original = null
    }

    private fun setWindowBrightness(value: Float) {
        val attributes = window.attributes
        attributes.screenBrightness = value
        window.attributes = attributes
    }
}
