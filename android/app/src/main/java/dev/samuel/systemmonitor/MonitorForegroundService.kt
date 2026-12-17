package dev.samuel.systemmonitor

import android.app.ActivityManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper

class MonitorForegroundService : Service() {
    private val handler = Handler(Looper.getMainLooper())
    private val updateTask = object : Runnable {
        override fun run() {
            updateNotification()
            handler.postDelayed(this, UPDATE_INTERVAL_MS)
        }
    }

    override fun onCreate() {
        super.onCreate()
        if (Build.VERSION.SDK_INT >= 26) {
            getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Monitoramento do sistema", NotificationManager.IMPORTANCE_LOW)
            )
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(NOTIFICATION_ID, buildNotification("Coletando uso de memória"))
        handler.removeCallbacks(updateTask)
        handler.post(updateTask)
        return START_NOT_STICKY
    }

    private fun updateNotification() {
        val manager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memory = ActivityManager.MemoryInfo().also { manager.getMemoryInfo(it) }
        val total = memory.totalMem / (1024 * 1024)
        val used = (memory.totalMem - memory.availMem) / (1024 * 1024)
        val percent = if (total > 0) used * 100 / total else 0
        getSystemService(NotificationManager::class.java).notify(
            NOTIFICATION_ID, buildNotification("RAM: $used / $total MB ($percent%)")
        )
    }

    private fun buildNotification(status: String): Notification {
        val builder = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(this, CHANNEL_ID) else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }
        return builder.setSmallIcon(android.R.drawable.stat_notify_sync)
            .setContentTitle("System Monitor ativo")
            .setContentText(status)
            .setOngoing(true)
            .build()
    }

    override fun onDestroy() {
        handler.removeCallbacks(updateTask)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val CHANNEL_ID = "system_monitor"
        private const val NOTIFICATION_ID = 4101
        private const val UPDATE_INTERVAL_MS = 15_000L
    }
}
