package dev.samuel.systemmonitor

import android.Manifest
import android.app.Activity
import android.app.ActivityManager
import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.wifi.WifiManager
import android.os.Build
import android.os.BatteryManager
import android.os.Bundle
import android.os.PowerManager
import android.os.StatFs
import android.net.TrafficStats
import android.content.IntentFilter
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.android.installreferrer.api.InstallReferrerClient
import com.android.installreferrer.api.InstallReferrerStateListener
import rikka.shizuku.Shizuku
import java.util.Locale

class MainActivity : Activity() {
    private lateinit var metrics: TextView
    private lateinit var permissions: TextView
    private lateinit var integrations: TextView
    private var wakeLock: PowerManager.WakeLock? = null
    private var installReferrerText = "Consultando…"
    private var shizukuPermissionGranted = false
    private val shizukuPermissionListener = Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
        if (requestCode == SHIZUKU_REQUEST_CODE) {
            shizukuPermissionGranted = grantResult == PackageManager.PERMISSION_GRANTED
            refreshDashboard()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Shizuku.addRequestPermissionResultListener(shizukuPermissionListener)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 26, 22, 28)
            setBackgroundColor(Color.rgb(10, 15, 27))
        }
        root.addView(TextView(this).apply {
            text = "SYSTEM MONITOR"
            textSize = 26f
            setTextColor(Color.rgb(110, 190, 255))
            setPadding(0, 4, 0, 2)
        })
        root.addView(TextView(this).apply {
            text = "v1.26.11.1  •  Android dashboard"
            textSize = 13f
            setTextColor(Color.rgb(150, 165, 190))
            setPadding(0, 0, 0, 20)
        })

        addSection(root, "VISÃO GERAL")
        metrics = addPanel(root, "Carregando métricas…")
        addSection(root, "PERMISSÕES E ACESSOS")
        permissions = addPanel(root, "Verificando permissões…")
        addButton(root, "Autorizar reconhecimento de atividade") { requestActivityRecognition() }
        addButton(root, "Abrir acesso às estatísticas de uso") { openUsageAccessSettings() }
        addButton(root, "Solicitar exceção de otimização de bateria") { openBatterySettings() }
        addButton(root, "Testar vibração") { vibrate() }
        addButton(root, "Selecionar arquivo com acesso seguro") { openDocumentPicker() }

        addSection(root, "REDE E DISPOSITIVO")
        addButton(root, "Abrir controles de Wi-Fi") { openWifiControls() }
        addButton(root, "Atualizar painel") { refreshDashboard() }
        addButton(root, "Iniciar monitoramento em primeiro plano") { startMonitor() }
        addButton(root, "Parar monitoramento") {
            stopService(Intent(this, MonitorForegroundService::class.java))
            refreshDashboard()
        }
        addButton(root, "Manter CPU ativa por até 10 minutos") { toggleWakeLock() }
        addButton(root, "Abrir Game Booster") { startActivity(Intent(this, GameBoosterActivity::class.java)) }

        addSection(root, "INTEGRAÇÕES PRIVILEGIADAS")
        integrations = addPanel(root, "Verificando Shizuku, Sui e gerenciadores…")
        addButton(root, "Solicitar autorização Shizuku/Sui") { requestShizukuPermission() }
        addButton(root, "Abrir informações do Shizuku") {
            openAppDetails(SHIZUKU_PACKAGE)
        }
        addButton(root, "Atualizar estado das integrações") { refreshDashboard() }
        addSection(root, "PRIVACIDADE")
        root.addView(TextView(this).apply {
            text = "O monitoramento é local. Acesso a estatísticas, bateria e recursos especiais depende de autorização explícita. O aplicativo não executa comandos root, não altera o kernel e não coleta localização ou conteúdo de arquivos."
            textSize = 12f
            setTextColor(Color.rgb(145, 160, 185))
            setPadding(2, 8, 2, 18)
        })
        setContentView(ScrollView(this).apply { isFillViewport = true; addView(root) })

        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), NOTIFICATION_REQUEST_CODE)
        }
        readInstallReferrer()
        refreshDashboard()
    }

    private fun addSection(root: LinearLayout, title: String) {
        root.addView(TextView(this).apply {
            text = title
            textSize = 14f
            setTextColor(Color.rgb(95, 175, 255))
            setPadding(0, 20, 0, 8)
        })
    }

    private fun addPanel(root: LinearLayout, value: String): TextView {
        val panel = TextView(this).apply {
            text = value
            textSize = 13f
            setTextColor(Color.rgb(220, 230, 245))
            setPadding(16, 15, 16, 15)
            setBackgroundColor(Color.rgb(24, 33, 50))
        }
        root.addView(panel)
        return panel
    }

    private fun addButton(root: LinearLayout, label: String, action: () -> Unit) {
        root.addView(Button(this).apply {
            text = label
            isAllCaps = false
            setOnClickListener { action() }
        })
    }

    private fun hasUsageAccess(): Boolean {
        val ops = getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        @Suppress("DEPRECATION")
        return ops.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, android.os.Process.myUid(), packageName) == AppOpsManager.MODE_ALLOWED
    }

    private fun refreshDashboard() {
        if (!::metrics.isInitialized) return
        val activityManager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memory = ActivityManager.MemoryInfo().also { activityManager.getMemoryInfo(it) }
        val totalMb = memory.totalMem / 1048576L
        val usedMb = (memory.totalMem - memory.availMem) / 1048576L
        val ramPercent = if (totalMb > 0) usedMb * 100 / totalMb else 0
        val battery = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = battery?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = battery?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val batteryPercent = if (level >= 0 && scale > 0) level * 100 / scale else -1
        val batteryStatus = battery?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = batteryStatus == BatteryManager.BATTERY_STATUS_CHARGING || batteryStatus == BatteryManager.BATTERY_STATUS_FULL
        val storage = try {
            val fs = StatFs(filesDir.absolutePath)
            val total = fs.totalBytes
            val used = (total - fs.availableBytes).coerceAtLeast(0)
            String.format(Locale.getDefault(), "%.2f / %.2f GB", used / 1.0e9, total / 1.0e9)
        } catch (_: Exception) { "Indisponível" }
        val rx = TrafficStats.getTotalRxBytes()
        val tx = TrafficStats.getTotalTxBytes()
        val network = if (rx >= 0 && tx >= 0) "↓ ${rx / 1048576} MB  ↑ ${tx / 1048576} MB" else "Indisponível"
        val wifi = try {
            @Suppress("DEPRECATION")
            if ((getSystemService(Context.WIFI_SERVICE) as WifiManager).isWifiEnabled) "Ligado" else "Desligado"
        } catch (_: SecurityException) { "Indisponível" }
        val native = try { NativeBridge.getNativeSystemInfo() } catch (_: LinkageError) { "Indisponível" }
        metrics.text = """
            Dispositivo: ${Build.MANUFACTURER} ${Build.MODEL}
            Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})
            ABI: ${Build.SUPPORTED_ABIS.firstOrNull() ?: "Indisponível"}
            CPU: ${Runtime.getRuntime().availableProcessors()} núcleos lógicos
            RAM: $usedMb / $totalMb MB ($ramPercent%)
            Armazenamento privado do app: $storage
            Bateria: ${if (batteryPercent >= 0) "$batteryPercent%" else "Indisponível"} · ${if (charging) "Carregando" else "Desconectada"}
            Rede acumulada do dispositivo: $network
            Wi-Fi: $wifi
            Uptime: ${android.os.SystemClock.elapsedRealtime() / 60000L} min
            Biblioteca nativa: $native
            Install Referrer: $installReferrerText
        """.trimIndent()

        val activityPermission = Build.VERSION.SDK_INT < 29 ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED
        val batteryExempt = Build.VERSION.SDK_INT < 23 ||
            (getSystemService(Context.POWER_SERVICE) as PowerManager).isIgnoringBatteryOptimizations(packageName)
        val notification = Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        permissions.text = """
            Internet: concedida pela instalação
            Estado da rede/Wi-Fi: leitura disponível
            Estatísticas de uso: ${if (hasUsageAccess()) "Autorizado" else "Aguardando autorização nas Configurações"}
            Reconhecimento de atividade: ${if (activityPermission) "Autorizado/não exigido" else "Não autorizado"}
            Notificações: ${if (notification) "Autorizadas/não exigidas" else "Não autorizadas"}
            Otimização de bateria: ${if (batteryExempt) "Ignorada" else "Ativa"}
            WakeLock: ${wakeLock?.isHeld == true}
            Armazenamento: seletor SAF, somente itens escolhidos
        """.trimIndent()
        integrations.text = integrationStatus()
    }

    private fun integrationStatus(): String {
        val shizukuInstalled = packageInstalled(SHIZUKU_PACKAGE)
        val kernelSu = packageInstalled("me.weishu.kernelsu")
        val apatch = packageInstalled("me.bmax.apatch")
        val superSu = packageInstalled("eu.chainfire.supersu")
        val binder = try { Shizuku.pingBinder() } catch (_: Exception) { false }
        val permission = binder && try { Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED } catch (_: Exception) { false }
        shizukuPermissionGranted = permission || shizukuPermissionGranted
        return """
            Shizuku instalado: ${if (shizukuInstalled) "Sim" else "Não detectado"}
            Binder Shizuku/Sui: ${if (binder) "Conectado" else "Desconectado"}
            Autorização Shizuku: ${if (permission || shizukuPermissionGranted) "Concedida" else "Pendente"}
            KernelSU: ${if (kernelSu) "Gerenciador detectado" else "Não detectado"}
            APatch: ${if (apatch) "Gerenciador detectado" else "Não detectado"}
            SU/SuperSU: ${if (superSu) "Gerenciador detectado" else "Não detectado"}
            Nota: detectar um gerenciador não significa que o System Monitor recebeu acesso root.
        """.trimIndent()
    }

    @Suppress("DEPRECATION")
    private fun packageInstalled(name: String): Boolean = try {
        if (Build.VERSION.SDK_INT >= 33) packageManager.getPackageInfo(name, PackageManager.PackageInfoFlags.of(0))
        else packageManager.getPackageInfo(name, 0)
        true
    } catch (_: Exception) { false }

    private fun requestShizukuPermission() {
        try {
            if (!Shizuku.pingBinder()) {
                Toast.makeText(this, "Inicie Shizuku ou Sui e autorize o aplicativo por lá.", Toast.LENGTH_LONG).show()
                return
            }
            if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "A autorização Shizuku já está concedida.", Toast.LENGTH_SHORT).show()
            } else {
                Shizuku.requestPermission(SHIZUKU_REQUEST_CODE)
            }
        } catch (_: Exception) {
            Toast.makeText(this, "Shizuku/Sui ainda não está disponível.", Toast.LENGTH_LONG).show()
        }
        refreshDashboard()
    }

    private fun requestActivityRecognition() {
        if (Build.VERSION.SDK_INT >= 29 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.ACTIVITY_RECOGNITION), ACTIVITY_REQUEST_CODE)
        } else {
            Toast.makeText(this, "Permissão já concedida ou não exigida nesta versão.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openUsageAccessSettings() {
        try { startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) }
        catch (_: Exception) { Toast.makeText(this, "Acesso de uso indisponível neste Android.", Toast.LENGTH_LONG).show() }
    }

    private fun openBatterySettings() {
        if (Build.VERSION.SDK_INT < 23) return
        try {
            startActivity(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                data = android.net.Uri.parse("package:$packageName")
            })
        } catch (_: Exception) {
            startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
        }
    }

    private fun openWifiControls() {
        if (Build.VERSION.SDK_INT >= 29) {
            try { startActivity(Intent(Settings.Panel.ACTION_WIFI)) }
            catch (_: Exception) { startActivity(Intent(Settings.ACTION_WIFI_SETTINGS)) }
        } else {
            @Suppress("DEPRECATION")
            val wifi = getSystemService(Context.WIFI_SERVICE) as WifiManager
            @Suppress("DEPRECATION")
            val changed = wifi.setWifiEnabled(!wifi.isWifiEnabled)
            Toast.makeText(this, if (changed) "Solicitação de alteração do Wi-Fi enviada." else "O Android não permitiu alterar o Wi-Fi.", Toast.LENGTH_LONG).show()
        }
        refreshDashboard()
    }

    private fun openAppDetails(packageName: String) {
        try { startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, android.net.Uri.parse("package:$packageName"))) }
        catch (_: Exception) { Toast.makeText(this, "Informações do aplicativo indisponíveis.", Toast.LENGTH_SHORT).show() }
    }

    private fun vibrate() {
        if (Build.VERSION.SDK_INT >= 31) {
            (getSystemService(VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
                .vibrate(android.os.VibrationEffect.createOneShot(160, android.os.VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            val vibrator = getSystemService(VIBRATOR_SERVICE) as Vibrator
            if (Build.VERSION.SDK_INT >= 26) vibrator.vibrate(android.os.VibrationEffect.createOneShot(160, android.os.VibrationEffect.DEFAULT_AMPLITUDE))
            else { @Suppress("DEPRECATION") vibrator.vibrate(160) }
        }
    }

    private fun openDocumentPicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply { addCategory(Intent.CATEGORY_OPENABLE); type = "*/*" }
        startActivityForResult(intent, FILE_REQUEST_CODE)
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
        refreshDashboard()
    }

    private fun startMonitor() {
        try { ContextCompat.startForegroundService(this, Intent(this, MonitorForegroundService::class.java)) }
        catch (error: Exception) { Toast.makeText(this, "Não foi possível iniciar: ${error.javaClass.simpleName}", Toast.LENGTH_LONG).show() }
    }

    private fun readInstallReferrer() {
        try {
            val client = InstallReferrerClient.newBuilder(this).build()
            client.startConnection(object : InstallReferrerStateListener {
                override fun onInstallReferrerSetupFinished(responseCode: Int) {
                    installReferrerText = if (responseCode == InstallReferrerClient.InstallReferrerResponse.OK) {
                        try { client.installReferrer.installReferrer.take(100).ifBlank { "Sem dados" } }
                        catch (_: Exception) { "Indisponível" }
                    } else "Não fornecido pela loja"
                    client.endConnection()
                    runOnUiThread { refreshDashboard() }
                }
                override fun onInstallReferrerServiceDisconnected() { installReferrerText = "Conexão encerrada" }
            })
        } catch (_: Exception) { installReferrerText = "Indisponível" }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        refreshDashboard()
    }

    @Deprecated("Activity result callback retained for Android 6 compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == FILE_REQUEST_CODE && resultCode == RESULT_OK) {
            Toast.makeText(this, "Acesso concedido somente ao arquivo escolhido.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onResume() {
        super.onResume()
        if (::metrics.isInitialized) refreshDashboard()
    }

    override fun onDestroy() {
        Shizuku.removeRequestPermissionResultListener(shizukuPermissionListener)
        wakeLock?.let { if (it.isHeld) it.release() }
        wakeLock = null
        super.onDestroy()
    }

    companion object {
        private const val SHIZUKU_PACKAGE = "moe.shizuku.privileged.api"
        private const val SHIZUKU_REQUEST_CODE = 2101
        private const val ACTIVITY_REQUEST_CODE = 2102
        private const val NOTIFICATION_REQUEST_CODE = 2103
        private const val FILE_REQUEST_CODE = 2104
    }
}
