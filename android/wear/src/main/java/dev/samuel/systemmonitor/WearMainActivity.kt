package dev.samuel.systemmonitor

import android.app.Activity
import android.app.ActivityManager
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.os.BatteryManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import dev.samuel.systemmonitor.wear.BuildConfig

class WearMainActivity : Activity() {
    private lateinit var metrics: TextView
    private val handler = Handler(Looper.getMainLooper())
    private val refreshTask = object : Runnable {
        override fun run() {
            refreshMetrics()
            handler.postDelayed(this, REFRESH_INTERVAL_MS)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(24), dp(28), dp(24), dp(28))
            setBackgroundColor(Color.rgb(10, 15, 27))
        }
        content.addView(TextView(this).apply {
            text = "SYSTEM MONITOR"
            textSize = 19f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(110, 190, 255))
        }, matchWidth())
        content.addView(TextView(this).apply {
            text = "WEAR OS  •  " + BuildConfig.VERSION_NAME
            textSize = 10f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(145, 160, 185))
            setPadding(0, dp(4), 0, dp(14))
        }, matchWidth())
        metrics = TextView(this).apply {
            text = "Loading device metrics…"
            textSize = 12f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(225, 234, 247))
            setPadding(dp(8), dp(10), dp(8), dp(12))
        }
        content.addView(metrics, matchWidth())
        content.addView(Button(this).apply {
            text = "Refresh"
            isAllCaps = false
            setOnClickListener { refreshMetrics() }
        }, matchWidth())
        content.addView(TextView(this).apply {
            text = "Local read-only diagnostics. No location or privileged access."
            textSize = 9f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(135, 150, 175))
            setPadding(dp(4), dp(12), dp(4), 0)
        }, matchWidth())
        setContentView(ScrollView(this).apply {
            isFillViewport = true
            addView(content, ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ))
        })
        refreshMetrics()
    }

    override fun onResume() {
        super.onResume()
        handler.removeCallbacks(refreshTask)
        handler.postDelayed(refreshTask, REFRESH_INTERVAL_MS)
    }

    override fun onPause() {
        handler.removeCallbacks(refreshTask)
        super.onPause()
    }

    private fun refreshMetrics() {
        if (!::metrics.isInitialized) return
        val manager = getSystemService(ACTIVITY_SERVICE) as ActivityManager
        val memory = ActivityManager.MemoryInfo().also(manager::getMemoryInfo)
        val totalMb = memory.totalMem / MIB
        val usedMb = (memory.totalMem - memory.availMem).coerceAtLeast(0L) / MIB
        val battery = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = battery?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = battery?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val batteryText = if (level >= 0 && scale > 0) {
            ((level * 100 / scale).coerceIn(0, 100)).toString() + "%"
        } else {
            "Unavailable"
        }
        val native = runCatching { NativeBridge.getNativeSystemInfo() }
            .getOrElse { "Native metrics unavailable: " + it.javaClass.simpleName }
        val uptimeMinutes = SystemClock.elapsedRealtime() / 60_000L
        metrics.text = buildString {
            appendLine("BATTERY")
            appendLine(batteryText)
            appendLine()
            appendLine("MEMORY")
            appendLine(MetricFormatter.formatMemory(usedMb, totalMb))
            appendLine()
            appendLine("UPTIME")
            appendLine(uptimeMinutes.toString() + " min")
            appendLine()
            appendLine("NATIVE CPU / SYSTEM")
            append(native)
        }
    }

    private fun matchWidth() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
    )

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    companion object {
        private const val MIB = 1_048_576L
        private const val REFRESH_INTERVAL_MS = 30_000L
    }
}
