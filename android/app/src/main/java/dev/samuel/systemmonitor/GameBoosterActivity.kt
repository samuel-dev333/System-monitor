package dev.samuel.systemmonitor

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.TrafficStats
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import android.widget.*
import android.hardware.SensorManager
import java.io.File
import java.io.FileOutputStream
import java.net.InetAddress
import java.util.Locale
import kotlin.concurrent.thread

class GameBoosterActivity : Activity() {
    private lateinit var report: TextView
    private val prefs by lazy { getSharedPreferences("booster", Context.MODE_PRIVATE) }
    private var floating: TextView? = null
    private var wm: WindowManager? = null
    private val thermalHistory = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply { orientation = 1; setPadding(20, 24, 20, 24); setBackgroundColor(Color.rgb(15, 21, 33)) }
        root.addView(TextView(this).apply { text = "GAME BOOSTER · 15 FERRAMENTAS"; textSize = 20f; setTextColor(Color.WHITE) })
        root.addView(TextView(this).apply { text = "Diagnóstico e monitoramento. Sem root, encerramento forçado de apps ou promessas artificiais de FPS."; setTextColor(Color.LTGRAY); textSize = 13f })
        report = TextView(this).apply { setTextColor(Color.WHITE); textSize = 13f; setPadding(0, 16, 0, 16) }
        root.addView(report)
        button(root, "1 · Painel térmico e histórico") { thermal() }
        button(root, "2 · Ativar / remover Game Overlay") { overlay() }
        button(root, "3 · Diagnóstico FPS") { show("FPS", "FPS de jogos de terceiros não é exposto por API pública comum. Resultado: indisponível, sem estimativa inventada.") }
        button(root, "4 · Monitor CPU") { cpu() }
        button(root, "5 · Diagnóstico GPU") { gpu() }
        button(root, "6 · Diagnóstico da bateria") { battery() }
        button(root, "7 · Histórico RAM") { ram() }
        button(root, "8 · Monitor de rede e latência") { network() }
        button(root, "9 · Diagnóstico de sensores") { sensors() }
        button(root, "10 · Exportar relatório") { export() }
        button(root, "11 · Modo desenvolvedor") { developer() }
        button(root, "12 · Benchmark CPU / armazenamento") { benchmark() }
        button(root, "13 · Detector de limitação térmica") { thermalLimit() }
        button(root, "14 · Comparar sessões") { compare() }
        button(root, "15 · Personalizar dashboard") { customize() }
        button(root, "Salvar sessão atual") { saveSession() }
        button(root, "Atualizar dashboard") { dashboard() }
        setContentView(ScrollView(this).apply { addView(root) })
        dashboard()
    }

    private fun button(root: LinearLayout, label: String, action: () -> Unit) {
        root.addView(Button(this).apply { text = label; setOnClickListener { action() } })
    }
    private fun show(title: String, body: String) { report.text = "$title\n$body\n\n" + report.text.toString().take(7000) }
    private fun ramValues(): Pair<Long, Long> {
        val info = ActivityManager.MemoryInfo()
        (getSystemService(ACTIVITY_SERVICE) as ActivityManager).getMemoryInfo(info)
        return Pair((info.totalMem - info.availMem).coerceAtLeast(0) / 1048576, info.totalMem / 1048576)
    }
    private fun thermalState(): String {
        if (Build.VERSION.SDK_INT < 29) return "API térmica indisponível"
        val p = getSystemService(POWER_SERVICE) as PowerManager
        return when (p.currentThermalStatus) {
            PowerManager.THERMAL_STATUS_NONE -> "Normal"
            PowerManager.THERMAL_STATUS_LIGHT -> "Leve"
            PowerManager.THERMAL_STATUS_MODERATE -> "Moderado"
            PowerManager.THERMAL_STATUS_SEVERE -> "Elevado"
            PowerManager.THERMAL_STATUS_CRITICAL -> "Crítico"
            PowerManager.THERMAL_STATUS_EMERGENCY -> "Emergência"
            PowerManager.THERMAL_STATUS_SHUTDOWN -> "Desligamento térmico"
            else -> "Desconhecido"
        }
    }
    private fun batteryIntent() = registerReceiver(null, android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    private fun thermal() {
        val t = batteryIntent()?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1) ?: -1
        val temp = if (t >= 0) String.format(Locale.getDefault(), "%.1f °C", t / 10.0) else "não fornecida"
        val line = "${System.currentTimeMillis()} · ${thermalState()} · bateria $temp"
        thermalHistory.add(line); while (thermalHistory.size > 30) thermalHistory.removeAt(0)
        show("PAINEL TÉRMICO", "Estado: ${thermalState()}\nTemperatura bateria: $temp\n" + thermalHistory.takeLast(10).joinToString("\n"))
    }
    @Suppress("DEPRECATION")
    private fun overlay() {
        if (floating != null) {
            try { wm?.removeView(floating) } catch (_: Exception) {}
            floating = null; show("OVERLAY", "Painel flutuante removido."); return
        }
        if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(this)) {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            Toast.makeText(this, "Autorize a sobreposição e toque novamente.", Toast.LENGTH_LONG).show(); return
        }
        try {
            val manager = getSystemService(WINDOW_SERVICE) as WindowManager
            val view = TextView(this).apply {
                text = "SYSTEM MONITOR\nGame Booster · toque para fechar\nRAM: ${ramValues().first} MB\nTérmico: ${thermalState()}"
                setTextColor(Color.WHITE); setBackgroundColor(Color.rgb(30, 65, 100)); setPadding(16, 14, 16, 14)
                setOnClickListener { overlay() }
            }
            val type = if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE
            val lp = WindowManager.LayoutParams(WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT, type, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, android.graphics.PixelFormat.TRANSLUCENT).apply { gravity = Gravity.TOP or Gravity.END; x = 10; y = 100 }
            manager.addView(view, lp); wm = manager; floating = view
            show("OVERLAY", "Painel ativado. Toque no painel para removê-lo.")
        } catch (e: Exception) { show("OVERLAY", "Falha ao abrir: ${e.message}") }
    }
    private fun cpu() {
        val model = try { File("/proc/cpuinfo").readLines().firstOrNull { it.startsWith("model name") || it.startsWith("Hardware") || it.startsWith("Processor") }?.substringAfter(":")?.trim() ?: Build.HARDWARE } catch (_: Exception) { Build.HARDWARE }
        val mhz = (0 until Runtime.getRuntime().availableProcessors()).mapNotNull { i -> try { File("/sys/devices/system/cpu/cpu$i/cpufreq/scaling_cur_freq").readText().trim().toLong() / 1000 } catch (_: Exception) { null } }
        show("CPU", "Modelo: $model\nNúcleos lógicos: ${Runtime.getRuntime().availableProcessors()}\nFrequências expostas: ${if (mhz.isEmpty()) "indisponíveis" else mhz.joinToString()} MHz")
    }
    private fun gpu() {
        val features = packageManager.systemAvailableFeatures.filter { it.name?.contains("opengles", true) == true }.joinToString { it.name ?: "" }
        show("GPU", "Hardware: ${Build.HARDWARE}\nRecursos OpenGL declarados: ${features.ifBlank { "não informados" }}\nContadores de GPU e FPS de outros apps: não expostos por API pública comum.")
    }
    private fun battery() {
        val b = batteryIntent(); val level = b?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = b?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val temp = b?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1) ?: -1
        show("BATERIA", "Carga: ${if (level >= 0 && scale > 0) level * 100 / scale else "indisponível"}%\nTemperatura: ${if (temp >= 0) String.format(Locale.getDefault(), "%.1f °C", temp / 10.0) else "indisponível"}\nSaúde reportada pelo Android: ${b?.getIntExtra(BatteryManager.EXTRA_HEALTH, -1) ?: -1}. Não é medição direta da capacidade.")
    }
    private fun ram() {
        val (used, total) = ramValues()
        val list = prefs.getString("ram", "").orEmpty().split("|").filter { it.isNotBlank() }.toMutableList()
        list.add("${System.currentTimeMillis()},$used/$total MB"); prefs.edit().putString("ram", list.takeLast(40).joinToString("|")).apply()
        show("RAM", "Em uso: $used / $total MB\nHistórico recente:\n" + list.takeLast(12).joinToString("\n"))
    }
    private fun network() {
        show("REDE", "Recebido: ${TrafficStats.getTotalRxBytes() / 1048576} MB · enviado: ${TrafficStats.getTotalTxBytes() / 1048576} MB\nTestando alcance de 1.1.1.1…")
        thread {
            val start = System.nanoTime()
            val result = try { InetAddress.getByName("1.1.1.1").isReachable(1500); "${(System.nanoTime() - start) / 1_000_000} ms (tempo de verificação, não ping garantido)" } catch (_: Exception) { "sem resposta ou bloqueado" }
            runOnUiThread { show("LATÊNCIA", result) }
        }
    }
    private fun sensors() {
        val all = (getSystemService(SENSOR_SERVICE) as SensorManager).getSensorList(android.hardware.Sensor.TYPE_ALL)
        show("SENSORES", "Total: ${all.size}\n" + all.joinToString("\n") { "• ${it.name} — ${it.vendor}" })
    }
    @Suppress("DEPRECATION")
    private fun export() {
        val i = Intent(Intent.ACTION_CREATE_DOCUMENT).apply { addCategory(Intent.CATEGORY_OPENABLE); type = "text/plain"; putExtra(Intent.EXTRA_TITLE, "system-monitor-report.txt") }
        startActivityForResult(i, 501)
    }
    private fun developer() {
        show("MODO DESENVOLVEDOR", "Dispositivo: ${Build.MANUFACTURER} ${Build.MODEL}\nBuild: ${Build.DISPLAY}\nSDK: ${Build.VERSION.SDK_INT}\nABI: ${Build.SUPPORTED_ABIS.joinToString()}\nKernel: ${System.getProperty("os.version")}")
    }
    private fun benchmark() {
        show("BENCHMARK", "Executando teste curto…")
        thread {
            val start = System.nanoTime(); var n = 1L
            repeat(500_000) { n = (n * 31 + it) % 1_000_003 }
            val cpuMs = (System.nanoTime() - start) / 1_000_000
            val file = File(cacheDir, "booster-bench.tmp"); val data = ByteArray(128 * 1024)
            val ioStart = System.nanoTime()
            try { FileOutputStream(file).use { it.write(data); it.fd.sync() } } catch (_: Exception) {}
            val ioMs = (System.nanoTime() - ioStart) / 1_000_000; file.delete()
            runOnUiThread { show("BENCHMARK", "CPU: $cpuMs ms · gravação 128 KiB: $ioMs ms · checksum: $n. Teste indicativo, não científico.") }
        }
    }
    private fun thermalLimit() {
        val severe = if (Build.VERSION.SDK_INT >= 29) (getSystemService(POWER_SERVICE) as PowerManager).currentThermalStatus >= PowerManager.THERMAL_STATUS_SEVERE else null
        show("LIMITAÇÃO TÉRMICA", "Estado: ${thermalState()}\nSinal de estado severo: ${severe ?: "API indisponível"}\nPercentual de throttling não é exposto a apps comuns.")
    }
    private fun saveSession() {
        val (u, t) = ramValues()
        val snap = "${System.currentTimeMillis()} · RAM $u/$t MB · térmico ${thermalState()} · RX ${TrafficStats.getTotalRxBytes()} · TX ${TrafficStats.getTotalTxBytes()}"
        prefs.edit().putString("previous", prefs.getString("current", "")).putString("current", snap).apply()
        show("SESSÃO", "Snapshot salvo: $snap")
    }
    private fun compare() = show("COMPARAÇÃO", "Anterior: ${prefs.getString("previous", "sem sessão")}\nAtual: ${prefs.getString("current", "sem sessão")}\nSalve uma sessão nova para comparar.")
    private fun customize() {
        val labels = arrayOf("CPU", "RAM", "Rede", "Térmico", "Bateria")
        val checks = labels.map { prefs.getBoolean("show_$it", true) }.toBooleanArray()
        android.app.AlertDialog.Builder(this).setTitle("Painéis visíveis").setMultiChoiceItems(labels, checks) { _, i, v -> prefs.edit().putBoolean("show_${labels[i]}", v).apply() }.setPositiveButton("Salvar") { _, _ -> dashboard() }.setNegativeButton("Cancelar", null).show()
    }
    private fun dashboard() {
        val (u, t) = ramValues(); val lines = mutableListOf<String>()
        if (prefs.getBoolean("show_CPU", true)) lines.add("CPU: ${Runtime.getRuntime().availableProcessors()} núcleos")
        if (prefs.getBoolean("show_RAM", true)) lines.add("RAM: $u/$t MB")
        if (prefs.getBoolean("show_Rede", true)) lines.add("Rede: RX ${TrafficStats.getTotalRxBytes() / 1048576} MB · TX ${TrafficStats.getTotalTxBytes() / 1048576} MB")
        if (prefs.getBoolean("show_Térmico", true)) lines.add("Térmico: ${thermalState()}")
        if (prefs.getBoolean("show_Bateria", true)) lines.add("Bateria: ${batteryIntent()?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1}%")
        show("DASHBOARD", lines.joinToString("\n"))
    }
    @Deprecated("Document picker callback")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 501 && resultCode == RESULT_OK && data?.data != null) {
            try { contentResolver.openOutputStream(data.data!!)?.bufferedWriter()?.use { it.write(report.text.toString()) }; Toast.makeText(this, "Relatório exportado.", Toast.LENGTH_LONG).show() }
            catch (e: Exception) { Toast.makeText(this, "Erro ao exportar: ${e.message}", Toast.LENGTH_LONG).show() }
        }
    }
    override fun onDestroy() {
        if (floating != null) try { wm?.removeView(floating) } catch (_: Exception) {}
        floating = null; super.onDestroy()
    }
}
