package dev.samuel.systemmonitor

import android.Manifest
import android.app.Activity
import android.app.ActivityManager
import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorManager
import android.net.wifi.WifiManager
import android.os.Build
import android.os.BatteryManager
import android.os.StatFs
import android.net.TrafficStats
import android.content.IntentFilter
import android.os.Bundle
import android.os.PowerManager
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import android.graphics.Color
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.android.installreferrer.api.InstallReferrerClient
import com.android.installreferrer.api.InstallReferrerStateListener
import java.io.File
import java.util.Locale

class MainActivity : Activity() {
    private lateinit var details: TextView
    private lateinit var actions: LinearLayout
    private lateinit var gameActions: LinearLayout
    private var wakeLock: PowerManager.WakeLock? = null
    private var installReferrerText = "Consultando…"
    private var thermalStatusText = "Não disponível neste Android"
    private var thermalListener: PowerManager.OnThermalStatusChangedListener? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(22), dp(18), dp(28))
            setBackgroundColor(Color.rgb(11, 16, 28))
        }
        page.addView(TextView(this).apply {
            text = "SYSTEM MONITOR"
            textSize = 25f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setTextColor(Color.WHITE)
        })
        page.addView(TextView(this).apply {
            text = "Painel de desempenho e diagnóstico · 1.26.11.1"
            textSize = 13f
            setTextColor(Color.rgb(151, 166, 190))
            setPadding(0, dp(4), 0, dp(18))
        })
        val statusCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
            background = rounded(Color.rgb(25, 37, 57), 18)
        }
        statusCard.addView(TextView(this).apply {
            text = "STATUS DO DISPOSITIVO"
            textSize = 11f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setTextColor(Color.rgb(91, 205, 165))
        })
        details = TextView(this).apply {
            textSize = 13f
            setTextColor(Color.rgb(225, 233, 245))
            setLineSpacing(dp(3).toFloat(), 1f)
            setPadding(0, dp(9), 0, 0)
        }
        statusCard.addView(details)
        page.addView(statusCard, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(20) })
        actions = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        page.addView(actions)
        page.addView(TextView(this).apply {
            text = "GAME BOOSTER"
            textSize = 19f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setTextColor(Color.rgb(105, 170, 255))
            setPadding(0, dp(24), 0, dp(5))
        })
        page.addView(TextView(this).apply {
            text = "Atalhos para jogos instalados e monitoramento básico. O Android controla CPU/GPU e temperatura; este módulo não promete aumento artificial de FPS."
            textSize = 13f
            setTextColor(Color.rgb(151, 166, 190))
            setPadding(0, 0, 0, dp(8))
        })
        gameActions = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        page.addView(gameActions)
        setContentView(ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
            addView(page)
        })

        if (Build.VERSION.SDK_INT >= 33) requestPermissionsCompat(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 104)
        addSection("PAINEL", "Informações gerais e estatísticas")
        addAction("↻  Atualizar painel") { refreshInfo() }
        addAction("▦  Estatísticas de uso · últimas 24 horas") { showUsageStats() }
        addAction("⚙  Autorizar estatísticas de uso") { openUsageAccessSettings() }
        addSection("JOGOS", "Biblioteca e ferramentas de desempenho")
        addAction("🎮  Abrir Game Booster · 15 ferramentas") { startActivity(Intent(this, GameBoosterActivity::class.java)) }
        addAction("↻  Atualizar lista de jogos") { loadGames() }
        addSection("INTEGRAÇÃO TERMUX", "Comandos locais iniciados manualmente")
        addAction("⌘  Conectar ao Termux") {
            Toast.makeText(this, TermuxBridge.connect(this), Toast.LENGTH_LONG).show()
            refreshInfo()
        }
        addAction("↻  Atualizar status Termux") { refreshInfo() }
        TermuxBridge.availableTasks().forEach { task ->
            addAction("›  Termux: " + task.title) {
                Toast.makeText(this, TermuxBridge.runTask(this, task.id), Toast.LENGTH_LONG).show()
                refreshInfo()
            }
        }
        addSection("FERRAMENTAS DO DISPOSITIVO", "Ações e diagnósticos adicionais")
        addAction("▣  Testar vibração") { vibrate() }
        addAction("▤  Abrir seletor seguro de arquivos") { openDocumentPicker() }
        addAction("◉  Abrir otimização de bateria") { openBatterySettings() }
        addAction("◌  Manter CPU ativa · máximo 10 min") { toggleWakeLock() }
        addAction("▶  Iniciar monitoramento em primeiro plano") { startMonitor() }
        addAction("■  Parar monitoramento") {
            stopService(Intent(this, MonitorForegroundService::class.java))
            refreshInfo()
        }
        loadGames()
        registerThermalListener()
        refreshInfo()
        readInstallReferrer()
    }

    private fun registerThermalListener() {
        if (Build.VERSION.SDK_INT >= 29) {
            val manager = getSystemService(Context.POWER_SERVICE) as PowerManager
            thermalListener = PowerManager.OnThermalStatusChangedListener { status ->
                thermalStatusText = thermalStatusLabel(status)
                runOnUiThread { refreshInfo() }
            }
            manager.addThermalStatusListener(mainExecutor, thermalListener!!)
        }
    }

    private fun thermalStatusLabel(status: Int): String = when (status) {
        PowerManager.THERMAL_STATUS_NONE -> "Normal"
        PowerManager.THERMAL_STATUS_LIGHT -> "Leve"
        PowerManager.THERMAL_STATUS_MODERATE -> "Moderado"
        PowerManager.THERMAL_STATUS_SEVERE -> "Elevado"
        PowerManager.THERMAL_STATUS_CRITICAL -> "Crítico"
        PowerManager.THERMAL_STATUS_EMERGENCY -> "Emergência"
        PowerManager.THERMAL_STATUS_SHUTDOWN -> "Desligamento térmico"
        else -> "Desconhecido"
    }

    private fun hasUsageAccess(): Boolean {
        val ops = getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        @Suppress("DEPRECATION")
        return ops.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, android.os.Process.myUid(), packageName) == AppOpsManager.MODE_ALLOWED
    }

    private fun openUsageAccessSettings() {
        try { startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) }
        catch (_: Exception) { Toast.makeText(this, "Configuração de acesso de uso indisponível.", Toast.LENGTH_LONG).show() }
    }

    private fun showUsageStats() {
        if (!hasUsageAccess()) {
            Toast.makeText(this, "Autorize Estatísticas de uso nas configurações do Android.", Toast.LENGTH_LONG).show()
            openUsageAccessSettings()
            return
        }
        val usage = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val end = System.currentTimeMillis()
        val start = end - 24L * 60L * 60L * 1000L
        val rows = usage.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, start, end)
            .filter { it.totalTimeInForeground > 0L }.sortedByDescending { it.totalTimeInForeground }.take(8)
        val report = if (rows.isEmpty()) "Nenhuma estatística disponível para as últimas 24 horas." else rows.joinToString("\n") {
            val minutes = it.totalTimeInForeground / 60000L
            "${it.packageName}: ${minutes / 60} h ${minutes % 60} min"
        }
        details.append("\n\nUSO DE APLICATIVOS — ÚLTIMAS 24 HORAS\n$report")
    }

    private fun loadGames() {
        gameActions.removeAllViews()
        val header = TextView(this).apply {
            text = "Jogos reconhecidos pelo Android"
            textSize = 15f
            setTextColor(Color.WHITE)
            setPadding(0, 12, 0, 8)
        }
        gameActions.addView(header)
        if (Build.VERSION.SDK_INT < 26) {
            gameActions.addView(TextView(this).apply {
                text = "A classificação automática de jogos exige Android 8 ou superior."
                setTextColor(Color.LTGRAY)
            })
            return
        }
        val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val games = packageManager.queryIntentActivities(launcher, 0)
            .filter { it.activityInfo.packageName != packageName }
            .filter { it.activityInfo.applicationInfo.category == android.content.pm.ApplicationInfo.CATEGORY_GAME }
            .distinctBy { it.activityInfo.packageName }
            .sortedBy { it.loadLabel(packageManager).toString().lowercase(Locale.getDefault()) }
        if (games.isEmpty()) {
            gameActions.addView(TextView(this).apply {
                text = "Nenhum jogo foi identificado automaticamente. A lista depende da categoria informada por cada aplicativo."
                setTextColor(Color.LTGRAY)
                textSize = 13f
            })
            return
        }
        games.forEach { item ->
            val label = item.loadLabel(packageManager).toString()
            gameActions.addView(Button(this).apply {
                text = "▶  $label"
                setOnClickListener {
                    val launch = Intent(Intent.ACTION_MAIN).apply {
                        component = android.content.ComponentName(item.activityInfo.packageName, item.activityInfo.name)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    try { startActivity(launch) }
                    catch (_: Exception) {
                        Toast.makeText(this@MainActivity, "Não foi possível abrir $label", Toast.LENGTH_SHORT).show()
                    }
                }
            })
        }
        gameActions.addView(TextView(this).apply {
            text = "${games.size} jogo(s) encontrado(s). O botão abre o jogo escolhido; não encerra processos nem altera configurações protegidas do sistema."
            textSize = 12f
            setTextColor(Color.rgb(170, 185, 205))
            setPadding(0, 8, 0, 12)
        })
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun rounded(color: Int, radiusDp: Int): android.graphics.drawable.GradientDrawable =
        android.graphics.drawable.GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radiusDp).toFloat()
        }

    private fun addSection(title: String, subtitle: String) {
        val block = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(9), 0, dp(7))
        }
        block.addView(TextView(this).apply {
            text = title
            textSize = 12f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setTextColor(Color.rgb(117, 161, 220))
            letterSpacing = 0.08f
        })
        block.addView(TextView(this).apply {
            text = subtitle
            textSize = 12f
            setTextColor(Color.rgb(133, 148, 173))
            setPadding(0, dp(3), 0, 0)
        })
        actions.addView(block)
    }

    private fun addAction(label: String, action: () -> Unit) {
        val row = TextView(this).apply {
            text = label
            textSize = 14f
            setTextColor(Color.rgb(235, 241, 250))
            gravity = android.view.Gravity.CENTER_VERTICAL
            setPadding(dp(15), dp(15), dp(15), dp(15))
            minHeight = dp(54)
            background = rounded(Color.rgb(27, 39, 59), 14)
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
        }
        actions.addView(row, LinearLayout.LayoutParams(-1, -2).apply {
            bottomMargin = dp(8)
        })
    }

    private fun requestPermissionsCompat(perms: Array<String>, code: Int) {
        val needed = perms.filter { ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED }
        if (needed.isNotEmpty()) requestPermissions(needed.toTypedArray(), code) else refreshInfo()
    }

    private fun vibrate() {
        if (Build.VERSION.SDK_INT >= 31) {
            val manager = getSystemService(VIBRATOR_MANAGER_SERVICE) as VibratorManager
            manager.defaultVibrator.vibrate(android.os.VibrationEffect.createOneShot(180, android.os.VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            val vibrator = getSystemService(VIBRATOR_SERVICE) as Vibrator
            if (Build.VERSION.SDK_INT >= 26) vibrator.vibrate(android.os.VibrationEffect.createOneShot(180, android.os.VibrationEffect.DEFAULT_AMPLITUDE))
            else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(180)
            }
        }
    }

    private fun openDocumentPicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
        }
        startActivityForResult(intent, 103)
    }

    private fun openBatterySettings() {
        if (Build.VERSION.SDK_INT >= 23) {
            val request = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                data = android.net.Uri.parse("package:$packageName")
            }
            try { startActivity(request) }
            catch (_: Exception) { startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) }
        }
    }

    private fun toggleWakeLock() {
        val manager = getSystemService(Context.POWER_SERVICE) as PowerManager
        if (wakeLock?.isHeld == true) {
            wakeLock?.release()
            wakeLock = null
        } else {
            wakeLock = manager.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "$packageName:Monitor").apply {
                setReferenceCounted(false)
                acquire(10 * 60 * 1000L)
            }
        }
        refreshInfo()
    }

    private fun startMonitor() {
        ContextCompat.startForegroundService(this, Intent(this, MonitorForegroundService::class.java))
    }

    private fun refreshInfo() {
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        val wifi = applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        val activityManager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memory = ActivityManager.MemoryInfo().also { activityManager.getMemoryInfo(it) }
        val wifiState = try {
            @Suppress("DEPRECATION")
            if (wifi.isWifiEnabled) "Ligado" else "Desligado"
        } catch (_: SecurityException) {
            "Indisponível"
        }
        val sensors = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val bodySensor = sensors.getDefaultSensor(Sensor.TYPE_HEART_RATE) != null
        val ir = packageManager.hasSystemFeature(PackageManager.FEATURE_CONSUMER_IR)
        val batteryExempt = Build.VERSION.SDK_INT < 23 || pm.isIgnoringBatteryOptimizations(packageName)
        val nativeInfo = try { NativeBridge.getNativeSystemInfo() } catch (error: LinkageError) { "Indisponível (${error.javaClass.simpleName})" }
        val totalMb = memory.totalMem / (1024 * 1024)
        val availableMb = memory.availMem / (1024 * 1024)
        val usedMb = totalMb - availableMb
        val ramPercent = if (totalMb > 0) usedMb * 100 / totalMb else 0
        val storageSummary = try {
            val stats = StatFs(filesDir.absolutePath)
            val total = stats.totalBytes
            val used = (total - stats.availableBytes).coerceAtLeast(0)
            val percent = if (total > 0) used * 100 / total else 0
            String.format(Locale.getDefault(), "%.1f / %.1f GB (%d%%)", used / 1073741824.0, total / 1073741824.0, percent)
        } catch (_: Exception) { "Indisponível" }
        val battery = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val batteryLevel = battery?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val batteryScale = battery?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val batteryStatus = battery?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val batteryPercent = if (batteryLevel >= 0 && batteryScale > 0) batteryLevel * 100 / batteryScale else -1
        val charging = batteryStatus == BatteryManager.BATTERY_STATUS_CHARGING || batteryStatus == BatteryManager.BATTERY_STATUS_FULL
        val rx = TrafficStats.getTotalRxBytes()
        val tx = TrafficStats.getTotalTxBytes()
        val traffic = if (rx >= 0 && tx >= 0) "Recebido: ${rx / 1048576} MB · Enviado: ${tx / 1048576} MB" else "Indisponível"
        val sensorCount = sensors.getSensorList(Sensor.TYPE_ALL).size
        val uptime = android.os.SystemClock.elapsedRealtime() / 60000L
        details.text = """
            Dispositivo: ${Build.MANUFACTURER} ${Build.MODEL}
            Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})
            Arquitetura: ${Build.SUPPORTED_ABIS.firstOrNull() ?: "Indisponível"}
            Biblioteca nativa C++: $nativeInfo
            Núcleos lógicos: ${Runtime.getRuntime().availableProcessors()}
            RAM: ${usedMb} MB usados / ${totalMb} MB ($ramPercent%)
            Armazenamento interno: $storageSummary
            Bateria: ${if (batteryPercent >= 0) "$batteryPercent%" else "Indisponível"} · ${if (charging) "Carregando" else "Não carregando"}
            Temperatura da bateria: ${battery?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1)?.let { if (it >= 0) String.format(Locale.getDefault(), "%.1f °C", it / 10.0) else "Indisponível" } ?: "Indisponível"}
            Estado térmico do sistema: $thermalStatusText
            Acesso às estatísticas de uso: ${if (hasUsageAccess()) "Autorizado" else "Não autorizado"}
            Tempo ligado: ${uptime / 60} h ${uptime % 60} min
            Sensores detectados: $sensorCount
            Tráfego acumulado: $traffic
            Wi-Fi: $wifiState
            Sensor cardíaco: ${if (bodySensor) "Hardware presente" else "Não detectado"}
            Infravermelho: ${if (ir) "Hardware presente" else "Não detectado"}
            Otimização de bateria ignorada: $batteryExempt
            WakeLock: ${wakeLock?.isHeld == true}
            Install Referrer: $installReferrerText
            Termux: ${TermuxBridge.statusSummary(this)}
            Shizuku/root: integração não ativada nesta versão
        """.trimIndent()
    }

    private fun readInstallReferrer() {
        val client = InstallReferrerClient.newBuilder(this).build()
        client.startConnection(object : InstallReferrerStateListener {
            override fun onInstallReferrerSetupFinished(responseCode: Int) {
                installReferrerText = if (responseCode == InstallReferrerClient.InstallReferrerResponse.OK) {
                    try { client.installReferrer.installReferrer.take(120).ifBlank { "Sem dados" } }
                    catch (_: Exception) { "Indisponível" }
                } else "Não fornecido pela loja"
                client.endConnection()
                runOnUiThread { refreshInfo() }
            }
            override fun onInstallReferrerServiceDisconnected() { installReferrerText = "Conexão encerrada" }
        })
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        refreshInfo()
    }

    @Deprecated("Activity result callback retained for Android 6 compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 103 && resultCode == RESULT_OK) {
            details.append("\nArquivo selecionado: acesso concedido somente ao item escolhido.")
        }
    }

    override fun onResume() {
        super.onResume()
        if (::details.isInitialized) refreshInfo()
    }

    override fun onDestroy() {
        if (Build.VERSION.SDK_INT >= 29) {
            val manager = getSystemService(Context.POWER_SERVICE) as PowerManager
            thermalListener?.let { manager.removeThermalStatusListener(it) }
        }
        thermalListener = null
        wakeLock?.let { if (it.isHeld) it.release() }
        wakeLock = null
        super.onDestroy()
    }
}
