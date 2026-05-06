package com.example.casodeuso.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.net.toUri
import com.example.casodeuso.MainActivity
import com.example.casodeuso.R

class NotificationHelper(private val context: Context) {
    private val CHANNEL_ID = "chef_connect_alerts"

    init {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Alertas de Cocina",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notificaciones sobre recetas y errores de sincronización"
                enableLights(true)
                lightColor = Color.GREEN
                enableVibration(true)
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun triggerNotification(
        title: String,
        message: String,
        mealId: String? = null,
        isError: Boolean = false
    ) {
        val intent = Intent(
            Intent.ACTION_VIEW,
            "chefconnect://details/$mealId".toUri(),
            context,
            MainActivity::class.java
        )

        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(if (isError) android.R.drawable.stat_notify_error else android.R.drawable.ic_menu_gallery) // Placeholder icon
            .setContentTitle(title)
            .setContentText(message)
            .setAutoCancel(true)
            .setColor(if (isError) Color.RED else Color.GREEN)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)

        try {
            NotificationManagerCompat.from(context).notify(System.currentTimeMillis().toInt(), builder.build())
        } catch (e: SecurityException) {
            // Handle lack of permission if necessary
        }
    }
}
