package com.example.booksystem.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Stores live ambient-light readings used by the UI.
 */
data class SensorUiState(
    val ambientLux: Float? = null,
    val isLowLight: Boolean = false
)

/**
 * Tracks and senses changes in the ambient light, and shaking movements
 */
class DeviceSensorMonitor(context: Context) : SensorEventListener {

    private val sensorManager =
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    private val lightSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)
    private val linearAccelerationSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_LINEAR_ACCELERATION)
    private val accelerometer: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private val _sensorState = MutableStateFlow(SensorUiState())
    val sensorState: StateFlow<SensorUiState> = _sensorState.asStateFlow()

    private val _shakeCount = MutableStateFlow(0)
    val shakeCount: StateFlow<Int> = _shakeCount.asStateFlow()

    private var lastShakeTimestampMs = 0L

    // Activates sensor listeners when the app is active
    fun startListening() {
        lightSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
        linearAccelerationSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        } ?: accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    fun stopListening() {
        sensorManager.unregisterListener(this)
    }

    // Called when sensor readings change, changing the state if required
    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_LIGHT -> {
                val lux = event.values[0]
                _sensorState.update {
                    it.copy(
                        ambientLux = lux,
                        isLowLight = lux < LOW_LIGHT_LUX_THRESHOLD
                    )
                }
            }

            Sensor.TYPE_LINEAR_ACCELERATION -> {
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]
                val magnitude = sqrt(x * x + y * y + z * z)

                val now = System.currentTimeMillis()
                if (magnitude > SHAKE_THRESHOLD && now - lastShakeTimestampMs > SHAKE_COOLDOWN_MS) {
                    lastShakeTimestampMs = now
                    _shakeCount.value++
                }
            }

            Sensor.TYPE_ACCELEROMETER -> {
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]
                // Subtract gravity (9.8 m/s²) to measure actual motion acceleration
                val magnitude = abs(sqrt(x * x + y * y + z * z) - 9.8f)

                val now = System.currentTimeMillis()
                if (magnitude > SHAKE_THRESHOLD && now - lastShakeTimestampMs > SHAKE_COOLDOWN_MS) {
                    lastShakeTimestampMs = now
                    _shakeCount.value++
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {

    }

    // Constants for triggers
    companion object {
        const val LOW_LIGHT_LUX_THRESHOLD = 15f
        private const val SHAKE_THRESHOLD = 4.0f
        private const val SHAKE_COOLDOWN_MS = 1500L
    }
}
