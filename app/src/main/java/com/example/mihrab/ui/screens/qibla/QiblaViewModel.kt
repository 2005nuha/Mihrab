package com.example.mihrab.ui.screens.qibla

import android.app.Application
import android.hardware.GeomagneticField
import android.hardware.SensorManager
import androidx.annotation.StringRes
import androidx.lifecycle.AndroidViewModel
import com.example.mihrab.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

private const val KaabaLatitude = 21.4225
private const val KaabaLongitude = 39.8262
private const val AlignmentTolerance = 5f

internal data class QiblaLocation(
    val latitude: Double,
    val longitude: Double,
    @StringRes val label: Int,
    val altitudeMeters: Float = 0f
)

internal val GazaCity = QiblaLocation(31.5000, 34.4667, R.string.qibla_location_gaza)

internal data class QiblaUiState(
    val trueHeading: Float? = null,
    val qiblaBearing: Float? = null,
    val relativeQiblaAngle: Float? = null,
    val sensorsAvailable: Boolean? = null,
    val sensorAccuracy: Int? = null
) {
    val needsCalibration: Boolean
        get() = sensorAccuracy == SensorManager.SENSOR_STATUS_ACCURACY_LOW ||
            sensorAccuracy == SensorManager.SENSOR_STATUS_UNRELIABLE

    val hasReliableReading: Boolean
        get() = sensorsAvailable == true && trueHeading != null &&
            (sensorAccuracy == SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM ||
                sensorAccuracy == SensorManager.SENSOR_STATUS_ACCURACY_HIGH)

    val isAligned: Boolean
        get() = hasReliableReading && relativeQiblaAngle?.let {
            abs(signedDegrees(it)) <= AlignmentTolerance
        } == true
}

internal class QiblaViewModel(application: Application) : AndroidViewModel(application) {
    private val sensorManager = application.getSystemService(SensorManager::class.java)
    private var compassSensor: CompassSensor? = null
    private val mutableUiState = MutableStateFlow(QiblaUiState())
    val uiState = mutableUiState.asStateFlow()

    fun startCompass(location: QiblaLocation, displayRotation: () -> Int) {
        stopCompass()
        val bearing = qiblaBearingFrom(location)
        val declination = GeomagneticField(
            location.latitude.toFloat(),
            location.longitude.toFloat(),
            location.altitudeMeters,
            System.currentTimeMillis()
        ).declination

        val sensor = sensorManager?.let { manager ->
            CompassSensor(manager, displayRotation) { magneticHeading, accuracy ->
                val trueHeading = magneticHeading?.let { normalizeDegrees(it + declination) }
                mutableUiState.value = QiblaUiState(
                    trueHeading = trueHeading,
                    qiblaBearing = bearing,
                    relativeQiblaAngle = trueHeading?.let { normalizeDegrees(bearing - it) },
                    sensorsAvailable = true,
                    sensorAccuracy = accuracy
                )
            }
        }
        val started = sensor?.start() == true
        compassSensor = sensor?.takeIf { started }
        mutableUiState.value = QiblaUiState(qiblaBearing = bearing, sensorsAvailable = started)
    }

    fun stopCompass() {
        compassSensor?.stop()
        compassSensor = null
        mutableUiState.value = mutableUiState.value.copy(
            trueHeading = null,
            relativeQiblaAngle = null,
            sensorAccuracy = null
        )
    }

    override fun onCleared() {
        stopCompass()
        super.onCleared()
    }
}

private fun qiblaBearingFrom(location: QiblaLocation): Float {
    val latitude = Math.toRadians(location.latitude)
    val kaabaLatitude = Math.toRadians(KaabaLatitude)
    val longitudeDifference = Math.toRadians(KaabaLongitude - location.longitude)
    val east = sin(longitudeDifference) * cos(kaabaLatitude)
    val north = cos(latitude) * sin(kaabaLatitude) -
        sin(latitude) * cos(kaabaLatitude) * cos(longitudeDifference)
    return normalizeDegrees(Math.toDegrees(atan2(east, north)).toFloat())
}

internal fun normalizeDegrees(degrees: Float): Float = (degrees % 360f + 360f) % 360f

internal fun signedDegrees(degrees: Float): Float = normalizeDegrees(degrees + 180f) - 180f
