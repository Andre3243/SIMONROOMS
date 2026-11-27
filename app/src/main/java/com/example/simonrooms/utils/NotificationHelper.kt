package com.example.simonrooms.utils

import android.R
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

@Suppress("MissingPermission")
fun sendReservationReminderNotification(context: Context, roomName: String, time: String) {
    val channelId = "simonrooms_reminders"
    val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    
    val channel = NotificationChannel(channelId, "Recordatorios de Reservas", NotificationManager.IMPORTANCE_HIGH).apply {
        description = "Notificaciones de reservas y recordatorios de espacios"
        enableVibration(true)
        enableLights(true)
    }
    notificationManager.createNotificationChannel(channel)

    val builder = NotificationCompat.Builder(context, channelId)
        .setSmallIcon(R.drawable.ic_popup_reminder)
        .setContentTitle("⏰ ¡Reserva Confirmada!")
        .setContentText("Tu reserva en $roomName para las $time está lista.")
        .setStyle(NotificationCompat.BigTextStyle().bigText("Tu reserva para el salón $roomName a las $time ha sido registrada exitosamente. Recuerda llegar puntual y presentar tu código QR."))
        .setPriority(NotificationCompat.PRIORITY_MAX)
        .setCategory(NotificationCompat.CATEGORY_REMINDER)
        .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
        .setAutoCancel(true)

    try {
        NotificationManagerCompat.from(context).notify(System.currentTimeMillis().toInt(), builder.build())
    } catch (_: Exception) {}
}

@Suppress("MissingPermission")
fun sendAnnouncementNotification(context: Context, title: String, message: String) {
    val channelId = "simonrooms_announcements"
    val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    
    val channel = NotificationChannel(channelId, "Avisos y Anuncios", NotificationManager.IMPORTANCE_HIGH).apply {
        description = "Notificaciones de la administración institucional"
        enableVibration(true)
        enableLights(true)
    }
    notificationManager.createNotificationChannel(channel)

    val builder = NotificationCompat.Builder(context, channelId)
        .setSmallIcon(R.drawable.ic_dialog_info)
        .setContentTitle("📢 $title")
        .setContentText(message)
        .setStyle(NotificationCompat.BigTextStyle().bigText(message))
        .setPriority(NotificationCompat.PRIORITY_MAX)
        .setCategory(NotificationCompat.CATEGORY_MESSAGE)
        .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
        .setAutoCancel(true)

    try {
        NotificationManagerCompat.from(context).notify(System.currentTimeMillis().toInt(), builder.build())
    } catch (_: Exception) {}
}
