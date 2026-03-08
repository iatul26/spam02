package com.artex.droidaudit.receiver

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.artex.droidaudit.data.ThreatLevel

class NotificationHelper(private val context: Context) {
    private val CHANNEL_ID = "spam_alerts"

    init {
        createChannel()
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Threat Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alerts for detected spam or phishing SMS"
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun showThreatAlert(sender: String, threatLevel: ThreatLevel) {
        val title = if (threatLevel == ThreatLevel.PHISHING) "🚨 Phishing Blocked!" else "⚠️ Spam Detected"
        val content = "Suspicious message intercepted from $sender."

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            // FIX: Swapped to an alpha-only system icon to prevent the RemoteServiceException
            .setSmallIcon(android.R.drawable.stat_sys_warning)
            .setContentTitle(title)
            .setContentText(content)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                manager.notify(System.currentTimeMillis().toInt(), notification)
            }
        } else {
            manager.notify(System.currentTimeMillis().toInt(), notification)
        }
    }
}