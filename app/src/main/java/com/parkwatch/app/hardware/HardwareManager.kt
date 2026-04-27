package com.parkwatch.app.hardware

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.sqrt

/**
 * HardwareManager — centraliza el acceso al hardware del dispositivo.
 *
 * Hardware implementado:
 *   1. GPS          → FusedLocationProviderClient (en MapFragment)
 *   2. Cámara       → CameraX (en CameraFragment)
 *   3. Acelerómetro → SensorManager aquí (detección de "shake")
 *
 * @Singleton: una sola instancia en toda la app, provista por Hilt.
 * Inyectada en MapFragment vía @Inject lateinit var hardwareManager.
 */
@Singleton
class HardwareManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private const val TAG             = "HardwareManager"
        private const val SHAKE_THRESHOLD = 12.0f
        private const val SHAKE_SLOP_MS   = 500L
    }

    private val sensorManager =
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelerometer =
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    /**
     * Flow de eventos "shake".
     * callbackFlow convierte el listener de sensor en un Flow cancelable.
     * Cuando el Fragment se destruye (onDestroyView), el Flow se cancela
     * automáticamente y el sensor queda desregistrado (awaitClose).
     */
    val shakeEvents: Flow<ShakeEvent> = callbackFlow {
        var lastShakeTime = 0L

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                if (event.sensor.type != Sensor.TYPE_ACCELEROMETER) return
                val (x, y, z) = event.values
                val gForce = sqrt((x * x + y * y + z * z).toDouble()).toFloat() /
                        SensorManager.GRAVITY_EARTH
                if (gForce > SHAKE_THRESHOLD) {
                    val now = System.currentTimeMillis()
                    if (now - lastShakeTime > SHAKE_SLOP_MS) {
                        lastShakeTime = now
                        Log.d(TAG, "Shake detectado (gForce=$gForce)")
                        trySend(ShakeEvent(gForce))
                    }
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        if (accelerometer != null) {
            sensorManager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_UI)
        } else {
            Log.w(TAG, "Acelerómetro no disponible")
        }

        awaitClose { sensorManager.unregisterListener(listener) }
    }

    fun hasAccelerometer() = accelerometer != null

    fun hasCamera() = context.packageManager
        .hasSystemFeature(android.content.pm.PackageManager.FEATURE_CAMERA_ANY)
}

data class ShakeEvent(val gForce: Float)
