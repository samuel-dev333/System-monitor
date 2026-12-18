package dev.samuel.systemmonitor

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build

/**
 * Minimal, user-started Termux RUN_COMMAND handshake.
 * This verifies command dispatch; it does not claim a permanent stream.
 */
object TermuxBridge {
    private const val TERMUX_PACKAGE = "com.termux"
    private const val RUN_PERMISSION = "com.termux.permission.RUN_COMMAND"
    private const val ACTION_RUN = "com.termux.RUN_COMMAND"
    private const val SERVICE = "com.termux.app.RunCommandService"
    private const val RESULT_ACTION = "dev.samuel.systemmonitor.TERMUX_RESULT"
    private const val PREFS = "termux_bridge"
    private const val KEY_STATUS = "status"
    private const val KEY_OUTPUT = "output"
    private const val KEY_TIME = "time"

    fun connect(context: Context): String {
        val app = context.applicationContext
        val prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

        val installed = try {
            app.packageManager.getPackageInfo(TERMUX_PACKAGE, 0)
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        }

        if (!installed) {
            prefs.edit().putString(KEY_STATUS, "NOT_INSTALLED").apply()
            return "Termux não está instalado."
        }

        if (Build.VERSION.SDK_INT >= 23 &&
            app.checkSelfPermission(RUN_PERMISSION) != PackageManager.PERMISSION_GRANTED
        ) {
            prefs.edit().putString(KEY_STATUS, "PERMISSION_REQUIRED").apply()
            return "Permissão RUN_COMMAND necessária nas configurações do System Monitor."
        }

        val callback = Intent(app, TermuxResultReceiver::class.java).setAction(RESULT_ACTION)
        val flags = PendingIntent.FLAG_ONE_SHOT or
            if (Build.VERSION.SDK_INT >= 31) PendingIntent.FLAG_MUTABLE else 0
        val resultIntent = PendingIntent.getBroadcast(
            app, (System.currentTimeMillis() and 0x7fffffff).toInt(), callback, flags
        )

        val command = Intent(ACTION_RUN).apply {
            setClassName(TERMUX_PACKAGE, SERVICE)
            putExtra("com.termux.RUN_COMMAND_PATH", "/data/data/com.termux/files/usr/bin/printf")
            putExtra("com.termux.RUN_COMMAND_ARGUMENTS", arrayOf("SYSTEM_MONITOR_TERMUX_OK"))
            putExtra("com.termux.RUN_COMMAND_WORKDIR", "/data/data/com.termux/files/home")
            putExtra("com.termux.RUN_COMMAND_BACKGROUND", true)
            putExtra("com.termux.RUN_COMMAND_COMMAND_LABEL", "System Monitor connection test")
            putExtra("com.termux.RUN_COMMAND_COMMAND_DESCRIPTION", "Tests the local System Monitor to Termux bridge.")
            putExtra("com.termux.RUN_COMMAND_PENDING_INTENT", resultIntent)
        }

        return try {
            prefs.edit().putString(KEY_STATUS, "TESTING").apply()
            app.startService(command)
            "Teste de comunicação enviado ao Termux."
        } catch (e: SecurityException) {
            prefs.edit().putString(KEY_STATUS, "ACCESS_DENIED").apply()
            "Acesso negado. Confira RUN_COMMAND e allow-external-apps no Termux."
        } catch (e: Exception) {
            prefs.edit().putString(KEY_STATUS, "ERROR").apply()
            "Não foi possível iniciar o teste: ${e.javaClass.simpleName}."
        }
    }

    fun statusSummary(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val status = prefs.getString(KEY_STATUS, "NOT_TESTED") ?: "NOT_TESTED"
        val output = prefs.getString(KEY_OUTPUT, "") ?: ""
        return when (status) {
            "CONNECTED" -> "Termux: comunicação confirmada\nResposta: $output"
            "TESTING" -> "Termux: teste enviado; aguardando resposta"
            "NOT_INSTALLED" -> "Termux: não instalado"
            "PERMISSION_REQUIRED" -> "Termux: permissão RUN_COMMAND necessária"
            "ACCESS_DENIED" -> "Termux: acesso negado; confira as autorizações"
            "ERROR" -> "Termux: erro ao iniciar comunicação"
            else -> "Termux: ainda não testado"
        }
    }

    internal fun saveResult(context: Context, status: String, output: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_STATUS, status)
            .putString(KEY_OUTPUT, output.take(500))
            .putLong(KEY_TIME, System.currentTimeMillis())
            .apply()
    }
}
