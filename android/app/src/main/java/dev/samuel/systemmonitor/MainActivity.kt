package dev.samuel.systemmonitor

import android.app.Activity
import android.os.Bundle
import android.os.Build
import android.app.ActivityManager
import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.util.Locale

class MainActivity : Activity() {
    private lateinit var details: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 32, 24, 24)
            setBackgroundColor(Color.rgb(16, 20, 30))
        }
        val title = TextView(this).apply {
            text = "SYSTEM MONITOR"
            textSize = 24f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER_VERTICAL
        }
        details = TextView(this).apply {
            textSize = 16f
            setTextColor(Color.rgb(210, 220, 235))
            setPadding(0, 24, 0, 24)
        }
        val refresh = TextView(this).apply {
            text = "ATUALIZAR DADOS"
            textSize = 14f
            setTextColor(Color.WHITE)
            setPadding(18, 16, 18, 16)
            setBackgroundColor(Color.rgb(36, 99, 180))
            setOnClickListener { refreshInfo() }
        }
        root.addView(title); root.addView(details); root.addView(refresh)
        setContentView(ScrollView(this).apply { addView(root) })
        refreshInfo()
    }

    private fun refreshInfo() {
        val manager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memory = ActivityManager.MemoryInfo()
        manager.getMemoryInfo(memory)
        val total = memory.totalMem / (1024.0 * 1024.0 * 1024.0)
        val available = memory.availMem / (1024.0 * 1024.0 * 1024.0)
        val used = (total - available).coerceAtLeast(0.0)
        details.text = """
            Dispositivo: ${Build.MANUFACTURER} ${Build.MODEL}
            Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})
            Arquitetura: ${Build.SUPPORTED_ABIS.firstOrNull() ?: "Indisponível"}
            Núcleos lógicos: ${Runtime.getRuntime().availableProcessors()}
            RAM total: ${String.format(Locale.getDefault(), "%.2f GB", total)}
            RAM em uso: ${String.format(Locale.getDefault(), "%.2f GB", used)}
            RAM disponível: ${String.format(Locale.getDefault(), "%.2f GB", available)}
        """.trimIndent()
    }
}
