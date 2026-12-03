package com.example.mihrab.ui.sensors

import android.app.Application
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.abs

private const val RotationDeadZone = 0.12f
private const val GestureThreshold = 1.0f
private const val GestureHoldNs = 120_000_000L
private const val GestureResetNs = 180_000_000L
private const val GyroscopeUiIntervalNs = 120_000_000L
private const val LightStabilityMs = 650L

internal data class SensorReading<T>(val available: Boolean? = null, val value: T? = null) {
    val hasReading: Boolean get() = value != null
}

internal enum class LightCondition { Low, Medium, High }
internal enum class RotationDirection { PositiveY, NegativeY, Stable }
internal enum class ProximityState { Near, Far }

private val LightCondition?.canOpenAthkar: Boolean
    get() = this == LightCondition.Low || this == LightCondition.High

internal fun lightCondition(lux: Float): LightCondition = when {
    lux > 20f -> LightCondition.High
    lux < 15f -> LightCondition.Low
    else -> LightCondition.Medium
}

internal data class SensorReadings(
    val light: SensorReading<Float> = SensorReading(),
    val gyroscopeY: SensorReading<Float> = SensorReading(),
    val proximity: SensorReading<ProximityState> = SensorReading()
) {
    val rotationDirection: RotationDirection?
        get() = gyroscopeY.value?.let { speed ->
            when {
                speed > RotationDeadZone -> RotationDirection.PositiveY
                speed < -RotationDeadZone -> RotationDirection.NegativeY
                else -> RotationDirection.Stable
            }
        }
}

internal sealed interface SmartSensorEvent {
    data class LightChanged(
        val condition: LightCondition,
        val previous: LightCondition?,
        val generation: Long
    ) : SmartSensorEvent
    data class Gesture(val direction: RotationDirection, val session: Long) : SmartSensorEvent
}

internal class SmartSensorsViewModel(application: Application) :
    AndroidViewModel(application), SensorEventListener {
    private val manager = application.getSystemService(SensorManager::class.java)
    private val handler = Handler(Looper.getMainLooper())
    private val mutableReadings = MutableStateFlow(SensorReadings())
    val readings = mutableReadings.asStateFlow()
    private val mutableEvents = MutableSharedFlow<SmartSensorEvent>(extraBufferCapacity = 8)
    val events = mutableEvents.asSharedFlow()

    private var active = false
    private var session = 0L
    private var lightSensor: Sensor? = null
    private var gyroscope: Sensor? = null
    private var proximitySensor: Sensor? = null
    private var stableLight: LightCondition? = null
    private var lightCandidate: LightCondition? = null
    private var lightGeneration = 0L
    private var proximityBlockedLightGeneration: Long? = null
    private var minimumLightTimestamp = 0L
    private var lastGyroscopeUiTimestamp = 0L
    private var neutralSince: Long? = null
    private var gestureArmed = false
    private var gestureCandidate: RotationDirection? = null
    private var gestureSince = 0L

    private val confirmLight = Runnable {
        val condition = lightCandidate ?: return@Runnable
        lightCandidate = null
        if (active && lightAllowed() && condition != stableLight) {
            val previous = stableLight
            stableLight = condition
            lightGeneration++
            if (condition != LightCondition.Medium) {
                mutableEvents.tryEmit(SmartSensorEvent.LightChanged(condition, previous, lightGeneration))
            }
        }
    }

    fun setActive(enabled: Boolean) {
        if (active == enabled) return
        active = enabled
        if (enabled) {
            session++
            lightSensor = register(Sensor.TYPE_LIGHT, SensorManager.SENSOR_DELAY_NORMAL)
            gyroscope = register(Sensor.TYPE_GYROSCOPE, SensorManager.SENSOR_DELAY_GAME)
            proximitySensor = register(Sensor.TYPE_PROXIMITY, SensorManager.SENSOR_DELAY_NORMAL)
            mutableReadings.value = SensorReadings(
                light = SensorReading(available = lightSensor != null),
                gyroscopeY = SensorReading(available = gyroscope != null),
                proximity = SensorReading(available = proximitySensor != null)
            )
        } else {
            manager?.unregisterListener(this)
            lightSensor = null
            gyroscope = null
            proximitySensor = null
            clearLightCandidate()
            lightGeneration++
            minimumLightTimestamp = 0L
            lastGyroscopeUiTimestamp = 0L
            gestureArmed = false
            gestureCandidate = null
            neutralSince = null
            mutableReadings.value = SensorReadings()
        }
    }

    fun isCurrent(event: SmartSensorEvent.LightChanged): Boolean =
        active && event.generation == lightGeneration &&
            (!event.previous.canOpenAthkar ||
                (proximityAllowsLight() && event.generation != proximityBlockedLightGeneration))

    fun isCurrent(event: SmartSensorEvent.Gesture): Boolean = active && event.session == session

    fun hasGyroscopeCandidate(): Boolean = gestureCandidate != null

    fun hasDeviceSensor(type: Int): Boolean = manager?.getDefaultSensor(type) != null

    override fun onSensorChanged(event: SensorEvent) {
        if (!active) return
        when (event.sensor) {
            lightSensor -> {
                val lux = event.values.firstOrNull() ?: return
                if (lux.isFinite() && lux >= 0f && event.timestamp >= minimumLightTimestamp) {
                    mutableReadings.value = readings.value.copy(light = SensorReading(true, lux))
                    considerLight(lux)
                }
            }
            gyroscope -> {
                val speed = event.values.getOrNull(1) ?: return
                if (speed.isFinite()) onGyroscope(speed, event.timestamp)
            }
            proximitySensor -> {
                val distance = event.values.firstOrNull() ?: return
                if (distance.isFinite() && distance >= 0f) onProximity(distance, event.sensor)
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) = Unit

    private fun register(type: Int, rate: Int): Sensor? {
        val service = manager ?: return null
        val sensor = service.getDefaultSensor(type) ?: return null
        if (type == Sensor.TYPE_PROXIMITY &&
            (!sensor.maximumRange.isFinite() || sensor.maximumRange <= 0f)
        ) return null
        return sensor.takeIf { service.registerListener(this, it, rate, handler) }
    }

    private fun onProximity(distance: Float, sensor: Sensor) {
        val nearLimit = minOf(5f, sensor.maximumRange)
        val value = if (distance < nearLimit) ProximityState.Near else ProximityState.Far
        val previous = readings.value.proximity.value
        if (value == previous) return
        mutableReadings.value = readings.value.copy(proximity = SensorReading(true, value))
        // Let the first stable low or high reading use the light sensor alone for navigation.
        if (!stableLight.canOpenAthkar) return
        if (value == ProximityState.Near) {
            clearLightCandidate()
            proximityBlockedLightGeneration = lightGeneration
        } else if (previous == ProximityState.Near) {
            // Light sensors report on change. Resubscribe for a sample taken after uncovering.
            val sensorToRefresh = lightSensor ?: return
            minimumLightTimestamp = SystemClock.elapsedRealtimeNanos()
            manager?.unregisterListener(this, sensorToRefresh)
            lightSensor = register(Sensor.TYPE_LIGHT, SensorManager.SENSOR_DELAY_NORMAL)
            mutableReadings.value = readings.value.copy(light = SensorReading(available = lightSensor != null))
        } else {
            readings.value.light.value?.let(::considerLight)
        }
    }

    private fun lightAllowed(): Boolean = !stableLight.canOpenAthkar || proximityAllowsLight()

    private fun proximityAllowsLight(): Boolean {
        val proximity = readings.value.proximity
        return proximity.available == false || proximity.value == ProximityState.Far
    }

    private fun considerLight(lux: Float) {
        if (!lightAllowed()) return
        val condition = lightCondition(lux)
        if (condition == stableLight || (condition == LightCondition.Medium && stableLight != null)) {
            clearLightCandidate()
        } else if (condition != lightCandidate) {
            clearLightCandidate()
            lightCandidate = condition
            handler.postDelayed(confirmLight, LightStabilityMs)
        }
    }

    private fun clearLightCandidate() {
        if (lightCandidate != null) handler.removeCallbacks(confirmLight)
        lightCandidate = null
    }

    private fun onGyroscope(speed: Float, timestamp: Long) {
        if (!readings.value.gyroscopeY.hasReading ||
            timestamp - lastGyroscopeUiTimestamp >= GyroscopeUiIntervalNs
        ) {
            lastGyroscopeUiTimestamp = timestamp
            mutableReadings.value = readings.value.copy(gyroscopeY = SensorReading(true, speed))
        }

        if (abs(speed) <= RotationDeadZone) {
            val stableSince = neutralSince ?: timestamp
            neutralSince = stableSince
            if (timestamp - stableSince >= GestureResetNs) gestureArmed = true
        } else {
            neutralSince = null
        }
        val direction = when {
            !gestureArmed -> null
            speed >= GestureThreshold -> RotationDirection.PositiveY
            speed <= -GestureThreshold -> RotationDirection.NegativeY
            else -> null
        }
        if (direction != gestureCandidate) {
            gestureCandidate = direction
            gestureSince = timestamp
        } else if (direction != null && timestamp - gestureSince >= GestureHoldNs) {
            gestureArmed = false
            gestureCandidate = null
            mutableEvents.tryEmit(SmartSensorEvent.Gesture(direction, session))
        }
    }

    override fun onCleared() {
        setActive(false)
        super.onCleared()
    }
}
