package dev.samuel.systemmonitor

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build

object TermuxBridge {
    private const val TERMUX_PACKAGE = "com.termux"
    private const val TERMUX_API_PACKAGE = "com.termux.api"
    private const val RUN_PERMISSION = "com.termux.permission.RUN_COMMAND"
    private const val ACTION_RUN = "com.termux.RUN_COMMAND"
    private const val SERVICE = "com.termux.app.RunCommandService"
    private const val RESULT_ACTION = "dev.samuel.systemmonitor.TERMUX_RESULT"
    private const val PREFS = "termux_bridge"
    private const val KEY_STATUS = "status"
    private const val KEY_OUTPUT = "output"
    private const val KEY_TIME = "time"
    private const val KEY_TASK = "task"

    data class Task(val id: String, val title: String, val path: String, val args: Array<String>, val needsApi: Boolean)

    fun availableTasks(): List<Task> = listOf(
        Task("kernel", "Ambiente e kernel", "/data/data/com.termux/files/usr/bin/uname", arrayOf("-a"), false),
        Task("storage", "Armazenamento do Termux", "/data/data/com.termux/files/usr/bin/df", arrayOf("-h", "/data/data/com.termux/files/home"), false),
        Task("battery", "Bateria (Termux:API)", "/data/data/com.termux/files/usr/bin/termux-battery-status", emptyArray(), true),
        Task("wifi", "Wi-Fi (Termux:API)", "/data/data/com.termux/files/usr/bin/termux-wifi-connectioninfo", emptyArray(), true)
    )

    fun termuxInstalled(context: Context): Boolean = packageInstalled(context, TERMUX_PACKAGE)
    fun termuxApiInstalled(context: Context): Boolean = packageInstalled(context, TERMUX_API_PACKAGE)

    private fun packageInstalled(context: Context, name: String): Boolean = try {
        if (Build.VERSION.SDK_INT >= 33) context.packageManager.getPackageInfo(name, PackageManager.PackageInfoFlags.of(0))
        else context.packageManager.getPackageInfo(name, 0)
        true
    } catch (_: Exception) { false }

    private fun ready(context: Context): String? {
        if (!termuxInstalled(context)) return "Termux não está instalado."
        if (Build.VERSION.SDK_INT >= 23 && context.checkSelfPermission(RUN_PERMISSION) != PackageManager.PERMISSION_GRANTED)
            return "Permissão RUN_COMMAND necessária nas configurações do Android."
        return null
    }

    fun connect(context: Context): String = run(context, Task("connect", "Teste de conexão", "/data/data/com.termux/files/usr/bin/printf", arrayOf("SYSTEM_MONITOR_TERMUX_OK"), false))

    fun runTask(context: Context, taskId: String): String {
        val task = availableTasks().firstOrNull { it.id == taskId } ?: return "Tarefa não permitida."
        if (task.needsApi && !termuxApiInstalled(context)) return "Instale o aplicativo complementar Termux:API e o pacote termux-api no Termux."
        return run(context, task)
    }

    private fun run(context: Context, task: Task): String {
        val app = context.applicationContext
        val prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val issue = ready(app)
        if (issue != null) {
            prefs.edit().putString(KEY_STATUS, "UNAVAILABLE").putString(KEY_OUTPUT, issue).apply()
            return issue
        }
        val callback = Intent(app, TermuxResultReceiver::class.java).setAction(RESULT_ACTION).putExtra(KEY_TASK, task.id)
        val flags = PendingIntent.FLAG_ONE_SHOT or if (Build.VERSION.SDK_INT >= 31) PendingIntent.FLAG_MUTABLE else 0
        val resultIntent = PendingIntent.getBroadcast(app, (System.currentTimeMillis() and 0x7fffffff).toInt(), callback, flags)
        val command = Intent(ACTION_RUN).apply {
            setClassName(TERMUX_PACKAGE, SERVICE)
            putExtra("com.termux.RUN_COMMAND_PATH", task.path)
            putExtra("com.termux.RUN_COMMAND_ARGUMENTS", task.args)
            putExtra("com.termux.RUN_COMMAND_WORKDIR", "/data/data/com.termux/files/home")
            putExtra("com.termux.RUN_COMMAND_BACKGROUND", true)
            putExtra("com.termux.RUN_COMMAND_COMMAND_LABEL", "System Monitor: " + task.title)
            putExtra("com.termux.RUN_COMMAND_COMMAND_DESCRIPTION", "Tarefa local iniciada pelo usuário no System Monitor.")
            putExtra("com.termux.RUN_COMMAND_PENDING_INTENT", resultIntent)
        }
        return try {
            prefs.edit().putString(KEY_STATUS, "RUNNING").putString(KEY_TASK, task.id).putString(KEY_OUTPUT, "").apply()
            app.startService(command)
            "Tarefa enviada ao Termux: " + task.title
        } catch (e: Exception) {
            prefs.edit().putString(KEY_STATUS, "ERROR").putString(KEY_OUTPUT, e.javaClass.simpleName).apply()
            "Falha ao iniciar tarefa: " + e.javaClass.simpleName
        }
    }

    fun statusSummary(context: Context): String {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val status = p.getString(KEY_STATUS, "NOT_TESTED") ?: "NOT_TESTED"
        val output = p.getString(KEY_OUTPUT, "") ?: ""
        val task = p.getString(KEY_TASK, "") ?: ""
        return "Termux: " + status + (if (task.isNotBlank()) " (" + task + ")" else "") + (if (output.isNotBlank()) "\n" + output else "")
    }

    internal fun saveResult(context: Context, task: String, status: String, output: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_TASK, task).putString(KEY_STATUS, status)
            .putString(KEY_OUTPUT, output.take(1200))
            .putLong(KEY_TIME, System.currentTimeMillis()).apply()
    }
}
