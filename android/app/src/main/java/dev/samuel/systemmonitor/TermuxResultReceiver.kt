package dev.samuel.systemmonitor

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Bundle

class TermuxResultReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val task = intent.getStringExtra("task") ?: "unknown"
        val result: Bundle? = intent.getBundleExtra("result")
        if (result == null) {
            TermuxBridge.saveResult(context, task, "ERROR", "Resposta do Termux vazia.")
            return
        }
        val stdout = result.getString("stdout", "") ?: ""
        val stderr = result.getString("stderr", "") ?: ""
        val exitCode = result.getInt("exitCode", -1)
        val errorCode = result.getInt("err", -1)
        val errorMessage = result.getString("errmsg", "") ?: ""
        val success = exitCode == 0 && errorCode == -1
        val detail = listOf(stdout, stderr, errorMessage, if (exitCode >= 0) "exitCode=" + exitCode else "")
            .filter { it.isNotBlank() }.joinToString("\n")
        TermuxBridge.saveResult(context, task, if (success) "SUCCESS" else "ERROR", detail)
    }
}
