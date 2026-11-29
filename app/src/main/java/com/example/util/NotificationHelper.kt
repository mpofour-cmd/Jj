package com.example.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.R

object NotificationHelper {
    private const val CHANNEL_ORDERS = "apna_kirana_orders"
    private const val CHANNEL_ADMIN = "apna_kirana_admin"
    private const val CHANNEL_DELIVERY = "apna_kirana_delivery"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL_ORDERS, "Order Updates", NotificationManager.IMPORTANCE_HIGH)
            )
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL_ADMIN, "Admin & Stock Alerts", NotificationManager.IMPORTANCE_HIGH)
            )
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL_DELIVERY, "Delivery Assignments", NotificationManager.IMPORTANCE_HIGH)
            )
        }
    }

    fun sendLocalNotification(
        context: Context,
        channelType: String,
        title: String,
        message: String
    ) {
        ensureChannels(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }
        val channelId = when (channelType) {
            "ADMIN" -> CHANNEL_ADMIN
            "DELIVERY" -> CHANNEL_DELIVERY
            else -> CHANNEL_ORDERS
        }
        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        try {
            NotificationManagerCompat.from(context).notify((System.currentTimeMillis() % 100000).toInt(), builder.build())
        } catch (_: SecurityException) {}
    }
}
