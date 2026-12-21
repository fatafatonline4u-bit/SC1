package com.example.stepcounter

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

class MainActivity : Activity(), SensorEventListener {
    private lateinit var sensorManager: SensorManager
    private var stepSensor: Sensor? = null
    private lateinit var stepsText: TextView
    private lateinit var distanceText: TextView
    private lateinit var caloriesText: TextView
    private lateinit var goalText: TextView
    private lateinit var progress: ProgressBar
    private lateinit var statusText: TextView
    private var goal = 6000
    private val prefs by lazy { getSharedPreferences("step_counter", Context.MODE_PRIVATE) }
    private val today: String get() = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        stepSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        goal = prefs.getInt("goal", 6000)
        buildScreen()
        refresh(0)
        if (stepSensor == null) {
            statusText.text = "This phone does not have a step-counter sensor."
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
            checkSelfPermission(Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.ACTIVITY_RECOGNITION), 42)
        } else {
            startListening()
        }
    }

    private fun buildScreen() {
        val bg = 0xFFF4F7F5.toInt()
        val green = 0xFF16865B.toInt()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(28, 36, 28, 24)
            setBackgroundColor(bg)
        }
        fun label(text: String, size: Float, color: Int, bold: Boolean = false): TextView =
            TextView(this).apply {
                this.text = text; textSize = size; setTextColor(color)
                if (bold) setTypeface(null, android.graphics.Typeface.BOLD)
                gravity = Gravity.CENTER
            }
        root.addView(label("STEP COUNTER", 17f, green, true))
        root.addView(label("Your daily walking activity", 14f, 0xFF66736D.toInt()))
        stepsText = label("0", 58f, 0xFF17251E.toInt(), true)
        root.addView(stepsText)
        root.addView(label("STEPS TODAY", 13f, 0xFF66736D.toInt(), true))
        progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100; progress = 0
        }
        root.addView(progress, LinearLayout.LayoutParams(-1, 14).apply { topMargin = 24; bottomMargin = 12 })
        goalText = label("0% of 6,000 steps", 14f, green, true)
        root.addView(goalText)
        val stats = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER; setPadding(0, 32, 0, 24) }
        distanceText = label("0.00 km\nDISTANCE", 16f, 0xFF17251E.toInt(), true)
        caloriesText = label("0 kcal\nEST. CALORIES", 16f, 0xFF17251E.toInt(), true)
        stats.addView(distanceText, LinearLayout.LayoutParams(0, -2, 1f))
        stats.addView(caloriesText, LinearLayout.LayoutParams(0, -2, 1f))
        root.addView(stats)
        root.addView(label("Daily step goal", 14f, 0xFF66736D.toInt(), true))
        val controls = LinearLayout(this).apply { gravity = Gravity.CENTER; orientation = LinearLayout.HORIZONTAL }
        val minus = Button(this).apply { text = "−"; setOnClickListener { setGoal((goal - 500).coerceAtLeast(500)) } }
        val plus = Button(this).apply { text = "+"; setOnClickListener { setGoal((goal + 500).coerceAtMost(30000)) } }
        controls.addView(minus); controls.addView(plus)
        root.addView(controls)
        statusText = label("Waiting for step sensor…", 13f, 0xFF66736D.toInt())
        root.addView(statusText)
        root.addView(label("Keep your phone with you while walking.", 12f, 0xFF7B8781.toInt()))
        setContentView(root)
    }

    private fun setGoal(value: Int) {
        goal = value
        prefs.edit().putInt("goal", goal).apply()
        refresh(prefs.getInt("steps_today", 0))
    }

    private fun startListening() {
        stepSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
            statusText.text = "Step sensor active"
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type != Sensor.TYPE_STEP_COUNTER) return
        val totalSinceBoot = event.values[0].toInt()
        val savedDate = prefs.getString("date", "")
        var baseline = prefs.getInt("baseline", -1)
        if (savedDate != today || baseline < 0 || totalSinceBoot < baseline) {
            baseline = totalSinceBoot
            prefs.edit().putString("date", today).putInt("baseline", baseline).putInt("steps_today", 0).apply()
        }
        val count = (totalSinceBoot - baseline).coerceAtLeast(0)
        prefs.edit().putInt("steps_today", count).apply()
        refresh(count)
    }

    private fun refresh(count: Int) {
        stepsText.text = String.format(Locale.US, "%,d", count)
        val km = count * 0.75 / 1000.0
        val kcal = count * 0.04
        distanceText.text = String.format(Locale.US, "%.2f km\nDISTANCE", km)
        caloriesText.text = String.format(Locale.US, "%.0f kcal\nEST. CALORIES", kcal)
        val percent = (count * 100.0 / goal).roundToInt()
        progress.progress = percent.coerceAtMost(100)
        goalText.text = "$percent% of ${String.format(Locale.US, "%,d", goal)} steps"
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    override fun onResume() {
        super.onResume()
        if (stepSensor != null && (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q ||
            checkSelfPermission(Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED)) startListening()
    }
    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 42 && grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) startListening()
        else statusText.text = "Allow physical activity permission to count steps."
    }
}
