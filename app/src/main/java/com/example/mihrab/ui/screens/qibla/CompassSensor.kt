package com.example.mihrab.ui.screens.qibla

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.view.Surface

internal class CompassSensor(
    private val sensorManager: SensorManager,
    private val displayRotation: () -> Int,
    private val onReading: (magneticHeading: Float?, accuracy: Int?) -> Unit
) : SensorEventListener {
    private val acceleration = FloatArray(3)
    private val magneticField = FloatArray(3)
    private val rotationMatrix = FloatArray(9)
    private val screenMatrix = FloatArray(9)
    private val orientation = FloatArray(3)
    private var hasAcceleration = false
    private var hasMagneticField = false
    private var listening = false
    private var magneticAccuracy: Int? = null
    private var lastDisplayRotation: Int? = null
    private var smoothedHeading: Float? = null

    fun start(): Boolean {
        val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
            ?: return false
        val magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
            ?: return false
        listening = sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_GAME) &&
            sensorManager.registerListener(this, magnetometer, SensorManager.SENSOR_DELAY_GAME)
        if (!listening) sensorManager.unregisterListener(this)
        return listening
    }

    fun stop() {
        listening = false
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (!listening) return
        when (event.sensor.type) {
            Sensor.TYPE_ACCELEROMETER -> {
                event.values.copyInto(acceleration, endIndex = 3)
                hasAcceleration = true
            }
            Sensor.TYPE_MAGNETIC_FIELD -> {
                event.values.copyInto(magneticField, endIndex = 3)
                hasMagneticField = true
                if (event.accuracy >= 0) magneticAccuracy = event.accuracy
            }
            else -> return
        }
        publishReading()
    }

    override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {
        if (listening && sensor.type == Sensor.TYPE_MAGNETIC_FIELD && accuracy >= 0 &&
            magneticAccuracy != accuracy
        ) {
            magneticAccuracy = accuracy
            onReading(smoothedHeading, magneticAccuracy)
        }
    }

    private fun publishReading() {
        val rotation = displayRotation()
        val heading = if (hasAcceleration && hasMagneticField) magneticAzimuth(rotation) else null
        val previous = smoothedHeading
        smoothedHeading = if (heading != null && previous != null && rotation == lastDisplayRotation) {
            normalizeDegrees(previous + signedDegrees(heading - previous) * 0.22f)
        } else {
            heading
        }
        lastDisplayRotation = rotation
        onReading(smoothedHeading, magneticAccuracy)
    }

    private fun magneticAzimuth(rotation: Int): Float? {
        if (!SensorManager.getRotationMatrix(rotationMatrix, null, acceleration, magneticField)) {
            return null
        }

        val matrix = if (rotation == Surface.ROTATION_0) {
            rotationMatrix
        } else {
            val (x, y) = when (rotation) {
                Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
                Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
                Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
                else -> return null
            }
            if (!SensorManager.remapCoordinateSystem(rotationMatrix, x, y, screenMatrix)) return null
            screenMatrix
        }

        // Azimuth becomes unstable when the top of the screen points almost straight up or down.
        val east = matrix[1]
        val north = matrix[4]
        if (east * east + north * north < 0.04f) return null

        SensorManager.getOrientation(matrix, orientation)
        val azimuth = Math.toDegrees(orientation[0].toDouble()).toFloat()
        return if (azimuth.isFinite()) normalizeDegrees(azimuth) else null
    }
}
