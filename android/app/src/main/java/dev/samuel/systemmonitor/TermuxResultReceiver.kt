package dev.samuel.systemmonitor

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Bundle

class TermuxResultReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val result: Bundle? = intent.getBundleExtra("result")
        if (result == null) {
            TermuxBridge.saveResult(context, "ERROR", "Resposta do Termux vazia.")
            return
        }

        val output = result.getString("stdout", "") ?: ""
        val exitCode = result.getInt("exitCode", -1)
        val errorCode = result.getInt("err", 0)
        val errorMessage = result.getString("errmsg", "") ?: ""
        val success = exitCode == 0 && errorCode == -1 && output.contains("SYSTEM_MONITOR_TERMUX_OK")

        val detail = if (success) output else
            listOf("exit=$exitCode", "error=$errorCode", errorMessage, output)
                .filter { it.isNotBlank() }
                .joinToString(" | ")

        TermuxBridge.saveResult(
            context,
            if (success) "CONNECTED" else "ERROR",
            detail
        )
    }
}
