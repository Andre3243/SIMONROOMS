package com.example.simonrooms.data.model

data class NotificationItem(
    val id: String = "",
    val title: String = "",
    val message: String = "",
    val timeCategory: String = "Recientes", // Recientes, Hace tiempo
    val timestamp: Long = System.currentTimeMillis()
)
