package com.example.simonrooms.data.model

data class Reservation(
    val id: String = "",
    val roomId: String = "",
    val roomName: String = "",
    val sede: String = "",
    val floor: String = "",
    val date: String = "",
    val time: String = "",
    val status: String = "ACTIVA", // ACTIVA, CANCELADA, USADO
    val userId: String = "",
    val applicantName: String = "",
    val capacity: Int = 0
)
