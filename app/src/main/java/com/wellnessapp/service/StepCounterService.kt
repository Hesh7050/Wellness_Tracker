package com.wellnessapp.service

import android.app.Service
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.IBinder
import android.util.Log
import com.wellnessapp.data.DataManager
import java.text.SimpleDateFormat
import java.util.*

class StepCounterService : Service(), SensorEventListener {
    
    private lateinit var sensorManager: SensorManager
    private lateinit var dataManager: DataManager
    private var stepCount = 0
    private var lastStepCount = 0
    private var lastUpdateTime = 0L
    
    companion object {
        private const val TAG = "StepCounterService"
        private const val SHAKE_THRESHOLD = 15f
        private const val SHAKE_SLOP_TIME_MS = 500
        private const val SHAKE_COUNT_RESET_TIME_MS = 3000
    }
    
    private var lastShakeTime = 0L
    private var shakeCount = 0
    private var lastShakeEventTime = 0L

    override fun onCreate() {
        super.onCreate()
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        dataManager = DataManager(this)
        
        // Register step counter sensor
        val stepCounterSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        if (stepCounterSensor != null) {
            sensorManager.registerListener(this, stepCounterSensor, SensorManager.SENSOR_DELAY_UI)
            Log.d(TAG, "Step counter sensor registered")
        } else {
            Log.w(TAG, "Step counter sensor not available")
        }
        
        // Register accelerometer for shake detection
        val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        if (accelerometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI)
            Log.d(TAG, "Accelerometer sensor registered")
        } else {
            Log.w(TAG, "Accelerometer sensor not available")
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onSensorChanged(event: SensorEvent?) {
        event?.let { sensorEvent ->
            when (sensorEvent.sensor.type) {
                Sensor.TYPE_STEP_COUNTER -> {
                    handleStepCounter(sensorEvent)
                }
                Sensor.TYPE_ACCELEROMETER -> {
                    handleAccelerometer(sensorEvent)
                }
            }
        }
    }

    private fun handleStepCounter(event: SensorEvent) {
        val currentTime = System.currentTimeMillis()
        
        // Get the step count from the sensor
        val sensorStepCount = event.values[0].toInt()
        
        // Calculate steps taken since last update
        if (lastUpdateTime == 0L) {
            lastStepCount = sensorStepCount
            lastUpdateTime = currentTime
            return
        }
        
        val stepsSinceLastUpdate = sensorStepCount - lastStepCount
        if (stepsSinceLastUpdate > 0) {
            stepCount += stepsSinceLastUpdate
            lastStepCount = sensorStepCount
            lastUpdateTime = currentTime
            
            // Save to SharedPreferences
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            dataManager.saveStepCount(today, stepCount)
            
            Log.d(TAG, "Steps updated: $stepCount")
        }
    }

    private fun handleAccelerometer(event: SensorEvent) {
        val settings = dataManager.getUserSettings()
        if (!settings.shakeDetectionEnabled) return
        
        val currentTime = System.currentTimeMillis()
        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]
        
        val acceleration = Math.sqrt((x * x + y * y + z * z).toDouble()).toFloat()
        
        if (acceleration > SHAKE_THRESHOLD) {
            if (currentTime - lastShakeTime > SHAKE_SLOP_TIME_MS) {
                shakeCount++
                lastShakeTime = currentTime
                lastShakeEventTime = currentTime
                
                Log.d(TAG, "Shake detected: $shakeCount")
                
                // Trigger quick mood addition after 2 shakes within 3 seconds
                if (shakeCount >= 2 && currentTime - lastShakeEventTime < SHAKE_COUNT_RESET_TIME_MS) {
                    triggerQuickMoodAddition()
                    shakeCount = 0
                }
            }
        }
        
        // Reset shake count if too much time has passed
        if (currentTime - lastShakeEventTime > SHAKE_COUNT_RESET_TIME_MS) {
            shakeCount = 0
        }
    }

    private fun triggerQuickMoodAddition() {
        // This would typically send a broadcast or use a callback to the UI
        // For now, we'll just log it
        Log.d(TAG, "Quick mood addition triggered")
        
        // You could send a broadcast here to notify the UI
        val intent = Intent("com.wellnessapp.QUICK_MOOD_ADD")
        sendBroadcast(intent)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Not needed for this implementation
    }

    override fun onDestroy() {
        super.onDestroy()
        sensorManager.unregisterListener(this)
        Log.d(TAG, "Step counter service destroyed")
    }
}
