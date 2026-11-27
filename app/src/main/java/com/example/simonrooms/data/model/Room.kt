package com.example.simonrooms.data.model

data class Room(
    val id: String = "",
    val name: String = "",
    val sede: String = "",
    val floor: String = "",
    val capacity: Int = 0,
    val availableCupos: Int = 0,
    val status: String = "DISPONIBLE",
    val availableTime: String = "",
    val availableDays: List<String> = listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes"),
    val timeLimit: String = "2 horas",
    val hasProjector: Boolean = true,
    val hasAc: Boolean = true,
    val hasComputers: Boolean = true,
    val imageUrl: String = "",
    val isFavorite: Boolean = false
)
