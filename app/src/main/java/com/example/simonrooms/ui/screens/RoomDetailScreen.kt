package com.example.simonrooms.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.simonrooms.data.model.NotificationItem
import com.example.simonrooms.ui.viewmodel.RoomViewModel
import com.example.simonrooms.utils.sendReservationReminderNotification
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale

data class RoomDateItem(val dayNum: Int, val dayAbbr: String, val weekdayName: String, val label: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomDetailScreen(
    roomId: String,
    viewModel: RoomViewModel,
    onBack: () -> Unit,
    onNavigateToMisReservas: () -> Unit,
    onNavigateToMyReservation: (String) -> Unit,
    onEditRoom: (String) -> Unit
) {
    val room = viewModel.rooms.find { it.id == roomId } ?: viewModel.rooms.firstOrNull() ?: return
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var showShareDialog by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var showWaitlistDialog by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }
    var showCalendarDialog by remember { mutableStateOf(false) }
    var dateValidationError by remember { mutableStateOf<String?>(null) }
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }
    val isFavorite = viewModel.isFavorite(room.id)

    val darkGreen = Color(0xFF00561B)
    val lightGreenBg = Color(0xFFE8F5E9)
    val orangeColor = Color(0xFFE65100)
    val redColor = Color(0xFFD32F2F)

    // Real-time dynamic dates starting from today onwards, filtered by room.availableDays
    val filteredDates = remember(room.availableDays) {
        val list = mutableListOf<RoomDateItem>()
        val today = LocalDate.now()
        val spanishLocale = Locale("es", "ES")
        
        for (i in 0..45) {
            val targetDate = today.plusDays(i.toLong())
            val dayName = targetDate.dayOfWeek.getDisplayName(TextStyle.FULL, spanishLocale).replaceFirstChar { it.uppercase() }
            val dayAbbr = targetDate.dayOfWeek.getDisplayName(TextStyle.SHORT, spanishLocale).replaceFirstChar { it.uppercase() }
            
            if (room.availableDays.isEmpty() || room.availableDays.any { it.equals(dayName, ignoreCase = true) }) {
                val label = "${targetDate.dayOfMonth} (${dayAbbr})"
                list.add(RoomDateItem(targetDate.dayOfMonth, dayAbbr, dayName, label))
            }
        }
        if (list.isEmpty()) {
            val targetDate = today
            val dayName = targetDate.dayOfWeek.getDisplayName(TextStyle.FULL, spanishLocale).replaceFirstChar { it.uppercase() }
            val dayAbbr = targetDate.dayOfWeek.getDisplayName(TextStyle.SHORT, spanishLocale).replaceFirstChar { it.uppercase() }
            list.add(RoomDateItem(targetDate.dayOfMonth, dayAbbr, dayName, "${targetDate.dayOfMonth} (${dayAbbr})"))
        }
        list
    }

    var selectedDate by remember(filteredDates) { mutableStateOf(filteredDates.firstOrNull()?.label ?: "") }

    // Dynamic date-aware occupancy time slots (so different dates have different free/busy slots)
    val timeSlots = remember(room.availableTime, selectedDate, viewModel.reservations) {
        val baseTimes = if (room.availableTime.isNotBlank() && room.availableTime.contains(",")) {
            room.availableTime.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        } else if (room.availableTime.isNotBlank()) {
            listOf(room.availableTime)
        } else {
            listOf("8:00 AM", "9:00 AM", "10:00 AM", "11:00 AM", "12:00 PM", "2:00 PM", "3:00 PM", "4:00 PM")
        }

        baseTimes.map { time ->
            val isBookedByReservation = viewModel.reservations.any { res ->
                res.roomId == room.id && res.status == "ACTIVA" && res.date.contains(selectedDate, ignoreCase = true) && res.time.contains(time, ignoreCase = true)
            }
            
            // Unique deterministic occupancy per date so different days have different busy/free slots
            val dateHash = Math.abs((selectedDate + time + room.id).hashCode())
            val isPseudoRandomBusy = (dateHash % 3 == 0)

            val status = if (isBookedByReservation || isPseudoRandomBusy) "Ocupado" else "Libre"
            Pair(time, status)
        }
    }
    
    var selectedTimeSlot by remember(timeSlots) { mutableStateOf(timeSlots.firstOrNull()?.first ?: "2:00 PM") }
    var selectedSlotStatus by remember(timeSlots) { mutableStateOf(timeSlots.firstOrNull()?.second ?: "Libre") }

    // Check if THIS specific date and time slot is already reserved by the user
    val activeReservation = remember(viewModel.reservations, selectedDate, selectedTimeSlot) {
        viewModel.reservations.find { 
            it.roomId == room.id && 
            it.status == "ACTIVA" && 
            it.date.contains(selectedDate, ignoreCase = true) && 
            it.time.contains(selectedTimeSlot, ignoreCase = true)
        }
    }
    val isReserved = activeReservation != null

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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
                Text(text = "Detalle del salón", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Box(modifier = Modifier.size(40.dp))
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Room Image with floating favorite and share buttons matching Figma
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.LightGray),
                contentAlignment = Alignment.TopEnd
            ) {
                AsyncImage(
                    model = room.imageUrl.ifEmpty { "https://images.unsplash.com/photo-1580582932707-520aed937b7b?auto=format&fit=crop&w=800&q=80" },
                    contentDescription = room.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = { viewModel.toggleFavorite(room.id) },
                        modifier = Modifier
                            .background(Color.White, CircleShape)
                            .size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Favorito",
                            tint = if (isFavorite) Color(0xFFFFD700) else Color.Gray,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    val clipboardManager = LocalClipboardManager.current
                    IconButton(
                        onClick = {
                            val shareText = "¡Reserva o explora este salón en SiMONROOMS!\nSalón: ${room.name} (${room.sede} - ${room.floor})\nEnlace directo: simonrooms://room/${room.id}"
                            clipboardManager.setText(AnnotatedString(shareText))
                            val sendIntent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(Intent.EXTRA_TEXT, shareText)
                                type = "text/plain"
                            }
                            val shareIntent = Intent.createChooser(sendIntent, "Compartir Salón - SiMONROOMS")
                            context.startActivity(shareIntent)
                            showShareDialog = true
                        },
                        modifier = Modifier
                            .background(Color.White, CircleShape)
                            .size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Compartir",
                            tint = Color.Gray,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(text = "${room.sede} · ${room.floor}", fontSize = 13.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = room.name, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.Black)

            Spacer(modifier = Modifier.height(10.dp))

            // Capability & Amenities Chips matching Figma
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFEFEFEF)) {
                    Text(text = "Capacidad: ${room.capacity} personas", fontSize = 12.sp, color = Color.DarkGray, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                }
                if (room.timeLimit.isNotBlank()) {
                    Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFEFEFEF)) {
                        Text(text = "Límite: ${room.timeLimit}", fontSize = 12.sp, color = Color.DarkGray, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                    }
                }
                if (room.hasProjector) {
                    Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFEFEFEF)) {
                        Text(text = "Proyector incluido", fontSize = 12.sp, color = Color.DarkGray, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                    }
                }
                if (room.hasAc) {
                    Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFEFEFEF)) {
                        Text(text = "Aire A.C.", fontSize = 12.sp, color = Color.DarkGray, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Choose Date Section (Real-time dynamic dates from today onwards, filtered by room.availableDays)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.DateRange, contentDescription = "Fecha", tint = darkGreen, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Elige una fecha", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.Black)
                }
                OutlinedButton(
                    onClick = { showCalendarDialog = true },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(text = "📅 Abrir Calendario", fontSize = 12.sp, color = darkGreen)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(text = "Días habilitados: ${room.availableDays.joinToString(", ")}", fontSize = 11.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filteredDates.take(5).forEach { dateItem ->
                    val isSelected = selectedDate == dateItem.label
                    Card(
                        modifier = Modifier
                            .width(65.dp)
                            .height(70.dp)
                            .clickable { selectedDate = dateItem.label },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = if (isSelected) lightGreenBg else Color.White),
                        border = if (isSelected) BorderStroke(1.5.dp, darkGreen) else BorderStroke(1.dp, Color.LightGray)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(text = dateItem.dayNum.toString(), fontWeight = FontWeight.Bold, fontSize = 16.sp, color = if (isSelected) darkGreen else Color.Black)
                            Text(text = "(${dateItem.dayAbbr})", fontSize = 10.sp, color = Color.Gray)
                        }
                    }
                }
            }

            if (dateValidationError != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = dateValidationError!!, color = Color.Red, fontSize = 12.sp)
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Select Time Slot Section
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.DateRange, contentDescription = "Hora", tint = darkGreen, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Selecciona un horario", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black)
            }
            Spacer(modifier = Modifier.height(12.dp))

            // Grid of time slots
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                timeSlots.chunked(4).forEach { rowSlots ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        rowSlots.forEach { (time, status) ->
                            val isSelected = selectedTimeSlot == time
                            val isFree = status == "Libre"
                            Card(
                                modifier = Modifier
                                    .width(75.dp)
                                    .height(55.dp)
                                    .clickable {
                                        selectedTimeSlot = time
                                        selectedSlotStatus = status
                                    },
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(containerColor = if (isSelected) lightGreenBg else Color.White),
                                border = if (isSelected) BorderStroke(1.5.dp, darkGreen) else BorderStroke(1.dp, Color.LightGray)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(text = time, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = if (isFree) Color.Black else Color.Gray)
                                    Text(text = status, fontSize = 10.sp, color = if (isFree) darkGreen else Color.Red)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Selected slot banner matching Figma
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = if (selectedSlotStatus == "Libre") lightGreenBg else Color(0xFFFFEBEE)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = if (selectedSlotStatus == "Libre") "✔" else "⏳", color = if (selectedSlotStatus == "Libre") darkGreen else redColor, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (selectedSlotStatus == "Libre") "Horario disponible" else "Horario ocupado (Lista de espera)",
                            fontWeight = FontWeight.Bold,
                            color = if (selectedSlotStatus == "Libre") darkGreen else redColor,
                            fontSize = 13.sp
                        )
                        Text(text = "$selectedTimeSlot - $selectedDate", fontSize = 12.sp, color = Color.DarkGray)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            val isOccupied = selectedSlotStatus == "Ocupado"

            val isAdminOrModerator = viewModel.userRole.lowercase() in listOf("moderador", "admin", "administrador")
            if (isAdminOrModerator) {
                OutlinedButton(
                    onClick = { onEditRoom(room.id) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(text = "⚙ Editar este salón (Admin)", fontWeight = FontWeight.Bold, color = darkGreen)
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            Button(
                onClick = {
                    if (isReserved) {
                        activeReservation?.let { onNavigateToMyReservation(it.id) }
                    } else if (isOccupied) {
                        showWaitlistDialog = true
                    } else {
                        if (viewModel.userPin.isNotEmpty()) {
                            showPinDialog = true
                        } else {
                            viewModel.createReservation(
                                room.copy(
                                    availableTime = selectedTimeSlot,
                                    availableDays = listOf(selectedDate)
                                )
                            ) {
                                sendReservationReminderNotification(context, room.name, selectedTimeSlot)
                                showSuccessDialog = true
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = if (isReserved) Color(0xFF2E7D32) else if (isOccupied) orangeColor else darkGreen)
            ) {
                Text(
                    text = if (isReserved) "Ver la reserva" else if (isOccupied) "Esperar un cupo" else "Reservar este horario",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
        }

        // Calendar Picker Dialog
        if (showCalendarDialog) {
            RoomCalendarDialog(
                enabledDays = room.availableDays,
                onDateSelected = { pickedDate ->
                    val spanishLocale = Locale("es", "ES")
                    val dayName = pickedDate.dayOfWeek.getDisplayName(TextStyle.FULL, spanishLocale).replaceFirstChar { it.uppercase() }
                    val dayAbbr = pickedDate.dayOfWeek.getDisplayName(TextStyle.SHORT, spanishLocale).replaceFirstChar { it.uppercase() }
                    
                    if (room.availableDays.isEmpty() || room.availableDays.any { it.equals(dayName, ignoreCase = true) }) {
                        selectedDate = "${pickedDate.dayOfMonth} (${dayAbbr})"
                        dateValidationError = null
                        showCalendarDialog = false
                    } else {
                        dateValidationError = "Este salón no está habilitado los días $dayName"
                        showCalendarDialog = false
                    }
                },
                onDismiss = { showCalendarDialog = false }
            )
        }

        // Waitlist Dialog
        if (showWaitlistDialog) {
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
                        Text(text = "⏳", fontSize = 36.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "Lista de Espera", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = orangeColor)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "Te hemos añadido a la lista de espera para el ${room.name} a las $selectedTimeSlot. Te notificaremos si se libera un cupo.", fontSize = 13.sp, color = Color.Gray, textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                showWaitlistDialog = false
                                scope.launch {
                                    viewModel.createNotification(
                                        NotificationItem(
                                            title = "Lista de espera confirmada",
                                            message = "Estás en lista de espera para el ${room.name} a las $selectedTimeSlot ($selectedDate).",
                                            timeCategory = "Recientes"
                                        )
                                    )
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = orangeColor),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Entendido")
                        }
                    }
                }
            }
        }

        // PIN Dialog
        if (showPinDialog) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .width(320.dp)
                        .padding(16.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Autorizar Reserva",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = darkGreen
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Ingresa tu PIN de 4 dígitos para confirmar el horario seleccionado:",
                            fontSize = 13.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedTextField(
                            value = pinInput,
                            onValueChange = { if (it.length <= 4) pinInput = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("••••", textAlign = TextAlign.Center) },
                            visualTransformation = PasswordVisualTransformation(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                            textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center, fontSize = 20.sp, letterSpacing = 4.sp)
                        )
                        if (pinError != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(text = pinError!!, color = Color.Red, fontSize = 12.sp)
                        }
                        Spacer(modifier = Modifier.height(24.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showPinDialog = false; pinInput = ""; pinError = null },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Cancelar", color = Color.DarkGray)
                            }
                            Button(
                                onClick = {
                                    if (pinInput == viewModel.userPin) {
                                        showPinDialog = false
                                        pinInput = ""
                                        pinError = null
                                        viewModel.createReservation(
                                            room.copy(
                                                availableTime = selectedTimeSlot,
                                                availableDays = listOf(selectedDate)
                                            )
                                        ) {
                                            sendReservationReminderNotification(context, room.name, selectedTimeSlot)
                                            showSuccessDialog = true
                                        }
                                    } else {
                                        pinError = "PIN incorrecto"
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = darkGreen),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Confirmar", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        if (showSuccessDialog) {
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
                        Text(text = "✔", fontSize = 40.sp, color = darkGreen)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "¡Reserva Exitosa!", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "Tu horario ha sido reservado correctamente.", fontSize = 13.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                showSuccessDialog = false
                                onNavigateToMisReservas()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = darkGreen),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Ver Mis Reservas")
                        }
                    }
                }
            }
        }

        if (showShareDialog) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .width(320.dp)
                        .padding(16.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(text = "Compartir Salón", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = darkGreen)
                        Spacer(modifier = Modifier.height(10.dp))
                        
                        val qrBitmap = remember(room.id) {
                            generateQRCode("simonrooms://room/${room.id}")
                        }
                        Image(
                            bitmap = qrBitmap.asImageBitmap(),
                            contentDescription = "Código QR de Salón",
                            modifier = Modifier
                                .size(160.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(text = "✔ Enlace copiado al portapapeles", fontSize = 12.sp, color = Color.Gray, textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { showShareDialog = false },
                            colors = ButtonDefaults.buttonColors(containerColor = darkGreen),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Aceptar", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomCalendarDialog(
    enabledDays: List<String>,
    onDateSelected: (LocalDate) -> Unit,
    onDismiss: () -> Unit
) {
    val datePickerState = rememberDatePickerState()
    val confirmEnabled = remember(datePickerState.selectedDateMillis) {
        datePickerState.selectedDateMillis != null
    }

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val selected = Instant.ofEpochMilli(millis)
                            .atZone(ZoneId.systemDefault())
                            .toLocalDate()
                        onDateSelected(selected)
                    }
                },
                enabled = confirmEnabled
            ) {
                Text("Aceptar", color = Color(0xFF00561B))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = Color.Gray)
            }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}

fun generateQRCode(text: String, width: Int = 400, height: Int = 400): Bitmap {
    val writer = QRCodeWriter()
    val bitMatrix = writer.encode(text, BarcodeFormat.QR_CODE, width, height)
    val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)
    for (x in 0 until width) {
        for (y in 0 until height) {
            bmp.setPixel(x, y, if (bitMatrix[x, y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE)
        }
    }
    return bmp
}
