package com.example.simonrooms.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.simonrooms.ui.viewmodel.RoomViewModel
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun MyReservationDetailScreen(
    reservationId: String,
    viewModel: RoomViewModel,
    onBack: () -> Unit,
    onCancelled: () -> Unit
) {
    val reservation = viewModel.reservations.find { it.id == reservationId } ?: viewModel.reservations.firstOrNull()
    val room = viewModel.rooms.find { it.id == reservation?.roomId }
    val scrollState = rememberScrollState()

    var notifyBefore by remember { mutableStateOf(true) }
    var notifyIncidents by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }

    // Dynamic dates based on room availableDays
    val dynamicDates = remember(room) {
        val availableDays = room?.availableDays ?: listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes")
        val list = mutableListOf<String>()
        val today = LocalDate.now()
        val spanishLocale = Locale("es", "ES")
        
        for (i in 0..30) {
            val targetDate = today.plusDays(i.toLong())
            val dayName = targetDate.dayOfWeek.getDisplayName(TextStyle.FULL, spanishLocale).replaceFirstChar { it.uppercase() }
            
            if (availableDays.isEmpty() || availableDays.any { it.equals(dayName, ignoreCase = true) }) {
                list.add("${targetDate.dayOfMonth} de ${targetDate.month.getDisplayName(TextStyle.FULL, spanishLocale)} del ${targetDate.year}")
            }
        }
        if (list.isEmpty()) list.add(reservation?.date ?: "14 de mayo del 2026")
        list
    }

    var newDate by remember(dynamicDates) { mutableStateOf(reservation?.date ?: dynamicDates.first()) }

    // Dynamic time slots matching RoomDetailScreen exactly (with Libre / Ocupado status per date)
    val timeSlots = remember(room?.availableTime, newDate, viewModel.reservations) {
        val baseTimes = if (room != null && room.availableTime.isNotBlank() && room.availableTime.contains(",")) {
            room.availableTime.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        } else if (room != null && room.availableTime.isNotBlank()) {
            listOf(room.availableTime)
        } else {
            listOf("8:00 AM", "9:00 AM", "10:00 AM", "11:00 AM", "12:00 PM", "2:00 PM", "3:00 PM", "4:00 PM")
        }

        baseTimes.map { time ->
            val isBookedByReservation = viewModel.reservations.any { res ->
                res.roomId == room?.id && res.status == "ACTIVA" && res.date.contains(newDate, ignoreCase = true) && res.time.contains(time, ignoreCase = true)
            }
            
            val dateHash = Math.abs((newDate + time + (room?.id ?: "")).hashCode())
            val isPseudoRandomBusy = (dateHash % 3 == 0)

            val status = if (isBookedByReservation || isPseudoRandomBusy) "Ocupado" else "Libre"
            Pair(time, status)
        }
    }

    var newTime by remember(timeSlots) { mutableStateOf(reservation?.time ?: timeSlots.firstOrNull()?.first ?: "9:00 AM") }

    val darkGreen = Color(0xFF00561B)
    val lightGreenBg = Color(0xFFE8F5E9)
    val redColor = Color(0xFFD32F2F)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFFF9F9F9)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(16.dp)
        ) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Mi reserva",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Room Image with Reserved Badge matching Figma
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(Color.LightGray, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.BottomEnd
            ) {
                Surface(
                    modifier = Modifier.padding(12.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = darkGreen
                ) {
                    Text(
                        text = "RESERVADO",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Details Card matching Figma Frame 70
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column {
                            Text(text = "Salón reservado", fontSize = 12.sp, color = Color.Gray)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(text = reservation?.roomName ?: "307B", fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Color.Black)
                        }
                        Text(text = "ID: ${reservation?.id?.take(10) ?: "2fjauw12d3"}", fontSize = 11.sp, color = Color.Gray)
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = Color(0xFFF0F0F0))
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Fecha", fontSize = 12.sp, color = Color.Gray)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(text = reservation?.date ?: "14 de mayo del 2026", fontWeight = FontWeight.Medium, fontSize = 14.sp)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Hora", fontSize = 12.sp, color = Color.Gray)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(text = reservation?.time ?: "9:00 AM", fontWeight = FontWeight.Medium, fontSize = 14.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Solicitante", fontSize = 12.sp, color = Color.Gray)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(text = reservation?.applicantName ?: viewModel.userName, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Capacidad", fontSize = 12.sp, color = Color.Gray)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(text = "${reservation?.capacity ?: 20} personas", fontWeight = FontWeight.Medium, fontSize = 14.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Preferences Card matching Figma
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Avisos 15 minutos antes", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(text = "Recibirás un recordatorio en tu barra de estado.", fontSize = 11.sp, color = Color.Gray)
                        }
                        Switch(
                            checked = notifyBefore,
                            onCheckedChange = { notifyBefore = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = darkGreen)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = Color(0xFFF0F0F0))
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Aviso de incidentes", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(text = "Notificaciones sobre cambios en el salón.", fontSize = 11.sp, color = Color.Gray)
                        }
                        Switch(
                            checked = notifyIncidents,
                            onCheckedChange = { notifyIncidents = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = darkGreen)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Edit Reservation Button (CRUD Update)
            Button(
                onClick = { showEditDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = darkGreen)
            ) {
                Text(text = "Editar reserva", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Cancel Button matching Figma
            OutlinedButton(
                onClick = {
                    if (reservation != null) {
                        viewModel.cancelReservation(reservation.id) {
                            onCancelled()
                        }
                    } else {
                        onCancelled()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = redColor)
            ) {
                Text(text = "Cancelar reserva", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
            Spacer(modifier = Modifier.height(20.dp))
        }

        if (showEditDialog) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .width(340.dp)
                        .padding(16.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(text = "Modificar Reserva", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = darkGreen)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(text = "Selecciona nueva fecha:", fontSize = 12.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(6.dp))
                        dynamicDates.take(4).forEach { dateStr ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { newDate = dateStr }
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = dateStr, fontSize = 13.sp, color = if (newDate == dateStr) darkGreen else Color.DarkGray, fontWeight = if (newDate == dateStr) FontWeight.Bold else FontWeight.Normal)
                                if (newDate == dateStr) Text(text = "✔", color = darkGreen, fontSize = 13.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(text = "Selecciona nuevo horario (Mismo formato de reserva):", fontSize = 12.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(6.dp))
                        
                        // Time slot grid matching RoomDetailScreen exactly
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            timeSlots.chunked(4).forEach { rowSlots ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    rowSlots.forEach { (time, status) ->
                                        val isSelected = newTime == time
                                        val isFree = status == "Libre"
                                        Card(
                                            modifier = Modifier
                                                .width(68.dp)
                                                .height(50.dp)
                                                .clickable {
                                                    if (isFree) {
                                                        newTime = time
                                                    }
                                                },
                                            shape = RoundedCornerShape(8.dp),
                                            colors = CardDefaults.cardColors(containerColor = if (isSelected) lightGreenBg else Color.White),
                                            border = if (isSelected) BorderStroke(1.5.dp, darkGreen) else BorderStroke(1.dp, Color.LightGray)
                                        ) {
                                            Column(
                                                modifier = Modifier.fillMaxSize(),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                Text(text = time, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = if (isFree) Color.Black else Color.Gray)
                                                Text(text = status, fontSize = 9.sp, color = if (isFree) darkGreen else Color.Red)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = { showEditDialog = false },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Cancelar")
                            }
                            Button(
                                onClick = {
                                    if (reservation != null) {
                                        viewModel.updateReservationTime(reservation.id, newTime, newDate) {
                                            showEditDialog = false
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = darkGreen),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Guardar")
                            }
                        }
                    }
                }
            }
        }
    }
}
