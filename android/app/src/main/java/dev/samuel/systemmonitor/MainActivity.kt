package dev.samuel.systemmonitor

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.graphics.Color
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.android.installreferrer.api.InstallReferrerClient
import com.android.installreferrer.api.InstallReferrerStateListener

class MainActivity : Activity() {
    private lateinit var details: TextView
    private lateinit var actions: LinearLayout
    private var wakeLock: PowerManager.WakeLock? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 24)
            setBackgroundColor(Color.rgb(16, 20, 30))
        }
        root.addView(TextView(this).apply {
            text = "SYSTEM MONITOR"
            textSize = 24f
            setTextColor(Color.WHITE)
        })
        details = TextView(this).apply {
            textSize = 14f
            setTextColor(Color.rgb(210, 220, 235))
            setPadding(0, 18, 0, 18)
        }
        root.addView(details)
        actions = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(actions)
        setContentView(ScrollView(this).apply { addView(root) })
        addAction("Atualizar informações") { refreshInfo() }
        addAction("Solicitar localização") { requestLocation() }
        addAction("Abrir otimização de bateria") { openBatterySettings() }
        addAction("Manter CPU ativa: alternar") { toggleWakeLock() }
        addAction("Iniciar monitoramento em primeiro plano") { startMonitor() }
        addAction("Parar monitoramento") {
            stopService(Intent(this, MonitorForegroundService::class.java))
            refreshInfo()
        }
        refreshInfo()
        readInstallReferrer()
    }

    private fun addAction(label: String, action: () -> Unit) {
        actions.addView(Button(this).apply {
            text = label
            setOnClickListener { action() }
        })
    }

    private fun refreshInfo() {
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        val wifi = applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        val locationGranted =
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val nearbyGranted = Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.NEARBY_WIFI_DEVICES) == PackageManager.PERMISSION_GRANTED
        val wifiState = if (locationGranted || nearbyGranted) {
            if (wifi.isWifiEnabled) "Ligado" else "Desligado"
        } else "Permissão necessária para detalhes"
        val batteryExempt = Build.VERSION.SDK_INT < 23 || pm.isIgnoringBatteryOptimizations(packageName)
        details.text = """
            Dispositivo: ${Build.MANUFACTURER} ${Build.MODEL}
            Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})
            Arquitetura: ${Build.SUPPORTED_ABIS.firstOrNull() ?: "Indisponível"}
            Núcleos lógicos: ${Runtime.getRuntime().availableProcessors()}
            Wi-Fi: $wifiState
            Exceção de otimização de bateria: $batteryExempt
            CPU ativa por solicitação: ${wakeLock?.isHeld == true}
            Localização: ${if (locationGranted) "Autorizada" else "Não autorizada"}
        """.trimIndent()
    }

    private fun requestLocation() {
        requestPermissions(
            arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION),
            100
        )
    }

    private fun openBatterySettings() {
        if (Build.VERSION.SDK_INT >= 23) {
            val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                data = android.net.Uri.parse("package:$packageName")
            }
            try {
                startActivity(intent)
            } catch (_: Exception) {
                startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
            }
        }
    }

    private fun toggleWakeLock() {
        val manager = getSystemService(Context.POWER_SERVICE) as PowerManager
        if (wakeLock?.isHeld == true) {
            wakeLock?.release()
            wakeLock = null
        } else {
            wakeLock = manager.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "$packageName:Monitor")
            wakeLock?.setReferenceCounted(false)
            wakeLock?.acquire(10 * 60 * 1000L)
        }
        refreshInfo()
    }

    private fun startMonitor() {
        ContextCompat.startForegroundService(this, Intent(this, MonitorForegroundService::class.java))
        refreshInfo()
    }

    private fun readInstallReferrer() {
        val client = InstallReferrerClient.newBuilder(this).build()
        client.startConnection(object : InstallReferrerStateListener {
            override fun onInstallReferrerSetupFinished(responseCode: Int) {
                if (responseCode == InstallReferrerClient.InstallReferrerResponse.OK) {
                    try {
                        val referrer = client.installReferrer.installReferrer
                        runOnUiThread { details.append("\nGoogle Play Install Referrer: ${referrer.take(160)}") }
                    } catch (_: Exception) {
                        runOnUiThread { details.append("\nInstall Referrer: indisponível") }
                    } finally {
                        client.endConnection()
                    }
                } else {
                    runOnUiThread { details.append("\nInstall Referrer: não fornecido pela loja") }
                    client.endConnection()
                }
            }
            override fun onInstallReferrerServiceDisconnected() {}
        })
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 100) refreshInfo()
    }

    override fun onDestroy() {
        wakeLock?.let { if (it.isHeld) it.release() }
        wakeLock = null
        super.onDestroy()
    }
}