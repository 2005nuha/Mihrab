package com.example.mihrab.ui.screens.athkar

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mihrab.ui.screens.settings.MihrabSettings
import com.example.mihrab.ui.sensors.ProximityState
import com.example.mihrab.ui.sensors.SensorReading
import com.example.mihrab.ui.sensors.SensorReadings
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal const val MinimumAthkarBrightness = 0.10f

internal data class AthkarUiState(
    val mode: AthkarMode,
    val reading: AthkarReading = AthkarReading(),
    val playback: AthkarPlayback = AthkarPlayback(),
    val brightness: Float? = null,
    val proximity: SensorReading<ProximityState> = SensorReading(),
    val proximityPause: Boolean? = true
) {
    val canPlay: Boolean
        get() = proximityPause == false ||
            (proximityPause == true && (proximity.value == ProximityState.Far || proximity.available == false))
}

internal class AthkarViewModel(application: Application) : AndroidViewModel(application) {
    private val mutableUiState = MutableStateFlow<AthkarUiState?>(null)
    val uiState = mutableUiState.asStateFlow()
    private val audio = AthkarAudioPlayer(application) { playback ->
        mutableUiState.update { it?.copy(playback = playback) }
    }
    private var proximityJob: Job? = null
    private var active = false
    private var autoplayPending = true

    fun activate(
        mode: AthkarMode,
        brightness: Float?,
        readings: StateFlow<SensorReadings>,
        settings: StateFlow<MihrabSettings?>
    ) {
        if (active) return
        active = true
        if (mutableUiState.value == null) {
            mutableUiState.value = AthkarUiState(mode)
            viewModelScope.launch {
                val reading = withContext(Dispatchers.IO) {
                    loadAthkar(getApplication<Application>().assets, mode)
                }
                mutableUiState.update { it?.copy(reading = reading) }
            }
        }
        updateBrightness(brightness)
        audio.prepare(mode)
        proximityJob = viewModelScope.launch(start = CoroutineStart.UNDISPATCHED) {
            combine(
                readings.map { it.proximity }.distinctUntilChanged(),
                settings.map { it?.proximityPause }.distinctUntilChanged()
            ) { proximity, enabled -> proximity to enabled }
                .collect { (proximity, enabled) -> onProximityChanged(proximity, enabled) }
        }
    }

    fun deactivate() {
        active = false
        proximityJob?.cancel()
        proximityJob = null
        audio.release()
    }

    fun togglePlayback() {
        val state = mutableUiState.value ?: return
        if (!active) return
        if (state.playback.status == PlaybackStatus.Playing) {
            audio.pause()
        } else if (state.canPlay && !state.playback.isPreparing &&
            state.playback.issue != AthkarAudioIssue.Missing
        ) {
            audio.prepare(state.mode)
            audio.play()
        }
    }

    fun seekTo(positionMs: Int) {
        if (active) audio.seekTo(positionMs)
    }

    fun skipBy(offsetMs: Int) {
        val position = mutableUiState.value?.playback?.positionMs ?: return
        seekTo(position + offsetMs)
    }

    fun updateBrightness(brightness: Float?) {
        mutableUiState.update { it?.copy(brightness = brightness) }
    }

    private fun onProximityChanged(state: SensorReading<ProximityState>, enabled: Boolean?) {
        if (!active) return
        val updated = mutableUiState.updateAndGet { it?.copy(proximity = state, proximityPause = enabled) }
        if (enabled == true && state.value == ProximityState.Near) {
            autoplayPending = false
            audio.pauseForProximity()
        } else if (autoplayPending && updated?.canPlay == true) {
            autoplayPending = false
            audio.play()
        }
    }

    override fun onCleared() {
        deactivate()
        super.onCleared()
    }
}
