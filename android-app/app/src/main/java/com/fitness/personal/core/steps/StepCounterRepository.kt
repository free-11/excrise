package com.fitness.personal.core.steps

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class StepStatus {
    UNKNOWN,
    NEEDS_PERMISSION,
    SENSOR_UNAVAILABLE,
    READY
}

/** Converts the device's boot-relative counter into a persisted daily total. */
internal class StepCounterRepository(
    context: Context,
    private val onStepsChanged: (Int) -> Unit
) : SensorEventListener {

    private val sensorManager = context.applicationContext
        .getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val stepSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
    private val detectorSensor = if (stepSensor == null) {
        sensorManager.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR)
    } else {
        null
    }
    private val preferences = context.applicationContext.getSharedPreferences(
        "step_counter",
        Context.MODE_PRIVATE
    )
    private var accumulator = DailyStepAccumulator(
        date = preferences.getString(KEY_DATE, null),
        lastSensorSteps = preferences.getLong(KEY_LAST_SENSOR, -1L).takeIf { it >= 0 },
        todaySteps = preferences.getLong(KEY_TOTAL, 0L).coerceAtLeast(0)
    )
    private var registered = false

    val isAvailable: Boolean
        get() = stepSensor != null || detectorSensor != null

    fun cachedTodaySteps(): Int? {
        val storedDate = preferences.getString(KEY_DATE, null) ?: return null
        if (storedDate != todayKey()) return 0
        return preferences.getLong(KEY_TOTAL, 0L).toIntSafely()
    }

    fun start(): Boolean {
        if (registered) return true
        val sensor = stepSensor ?: detectorSensor ?: return false
        registered = try {
            sensorManager.registerListener(
                this,
                sensor,
                SensorManager.SENSOR_DELAY_NORMAL
            )
        } catch (_: SecurityException) {
            false
        }
        cachedTodaySteps()?.let(onStepsChanged)
        return registered
    }

    fun stop() {
        if (!registered) return
        sensorManager.unregisterListener(this)
        registered = false
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.values.isEmpty()) return

        if (event.sensor.type == Sensor.TYPE_STEP_DETECTOR) {
            val date = todayKey()
            val previousDate = preferences.getString(KEY_DATE, null)
            val previous = if (previousDate == date) {
                preferences.getLong(KEY_TOTAL, 0L)
            } else {
                0L
            }
            val total = (previous + 1L).coerceAtLeast(0L)
            preferences.edit()
                .putString(KEY_DATE, date)
                .putLong(KEY_TOTAL, total)
                .apply()
            onStepsChanged(total.toIntSafely())
            return
        }

        if (event.sensor.type != Sensor.TYPE_STEP_COUNTER) return

        val reading = accumulator.record(todayKey(), event.values[0].toLong())
        accumulator = reading.state

        preferences.edit()
            .putString(KEY_DATE, accumulator.date)
            .putLong(KEY_LAST_SENSOR, accumulator.lastSensorSteps ?: -1L)
            .putLong(KEY_TOTAL, accumulator.todaySteps)
            .apply()

        onStepsChanged(reading.todaySteps.toIntSafely())
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun Long.toIntSafely(): Int =
        coerceIn(0L, Int.MAX_VALUE.toLong()).toInt()

    private companion object {
        const val KEY_DATE = "date"
        const val KEY_LAST_SENSOR = "last_sensor_steps"
        const val KEY_TOTAL = "today_steps"
    }
}
