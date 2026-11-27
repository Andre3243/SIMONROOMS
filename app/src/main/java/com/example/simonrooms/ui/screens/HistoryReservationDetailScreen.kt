package com.example.simonrooms.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.simonrooms.data.model.Reservation
import com.example.simonrooms.ui.viewmodel.RoomViewModel
import kotlinx.coroutines.launch

@Composable
fun HistoryReservationDetailScreen(
    reservationId: String,
    viewModel: RoomViewModel,
    onBack: () -> Unit,
    onRebooked: () -> Unit
) {
    val reservation = viewModel.reservations.find { it.id == reservationId } ?: viewModel.reservations.firstOrNull()
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    var showReceiptDialog by remember { mutableStateOf(false) }

    val darkGreen = Color(0xFF00561B)
    val redColor = Color(0xFFD32F2F)
    val lightRedBg = Color(0xFFFFEBEE)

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
                    text = "Detalle de la reserva",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Room Image Placeholder
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(Color.LightGray, RoundedCornerShape(16.dp))
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Status Card (CANCELADA / USADO) matching Figma
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = lightRedBg),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(redColor, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Cancelada", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(text = reservation?.status ?: "CANCELADA", fontWeight = FontWeight.Bold, color = redColor, fontSize = 14.sp)
                            Text(text = "ID: ${reservation?.id?.take(10) ?: "2fjauw12d3"}", fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                    Icon(imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Detalle", tint = redColor)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Details List Card matching Figma
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    DetailRow(label = "Salón", value = reservation?.roomName ?: "307B")
                    Spacer(modifier = Modifier.height(14.dp))
                    DetailRow(label = "Fecha", value = reservation?.date ?: "14 de mayo del 2026")
                    Spacer(modifier = Modifier.height(14.dp))
                    DetailRow(label = "Hora", value = reservation?.time ?: "9:00 AM")
                    Spacer(modifier = Modifier.height(14.dp))
                    DetailRow(label = "Solicitante", value = reservation?.applicantName ?: viewModel.userName)
                    Spacer(modifier = Modifier.height(14.dp))
                    DetailRow(label = "Capacidad", value = "${reservation?.capacity ?: 20} personas")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // "Ocupar nuevamente" Button matching Figma
            Button(
                onClick = {
                    if (reservation != null) {
                        scope.launch {
                            val room = viewModel.rooms.find { it.id == reservation.roomId } ?: viewModel.rooms.first()
                            viewModel.createReservation(room) {
                                onRebooked()
                            }
                        }
                    } else {
                        onRebooked()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = darkGreen)
            ) {
                Text(text = "Ocupar nuevamente", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // "Ver comprobante de reserva" link
            Text(
                text = "Ver comprobante de reserva",
                color = darkGreen,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showReceiptDialog = true }
                    .padding(8.dp)
            )
            Spacer(modifier = Modifier.height(20.dp))
        }

        if (showReceiptDialog) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .width(300.dp)
                        .padding(16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "Comprobante", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = darkGreen)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "Salón: ${reservation?.roomName}\nFecha: ${reservation?.date}\nHora: ${reservation?.time}\nEstado: ${reservation?.status}", fontSize = 13.sp, color = Color.DarkGray, textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { showReceiptDialog = false },
                            colors = ButtonDefaults.buttonColors(containerColor = darkGreen),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Cerrar")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 14.sp, color = Color.Gray)
        Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color.Black)
    }
}
