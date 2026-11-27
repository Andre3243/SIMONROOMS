package com.example.simonrooms.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.simonrooms.data.model.Room
import com.example.simonrooms.ui.viewmodel.RoomViewModel

@Composable
fun AdminAddRoomScreen(
    viewModel: RoomViewModel,
    onBack: () -> Unit,
    onRoomCreated: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var sede by remember { mutableStateOf("Sede 1") }
    var floor by remember { mutableStateOf("Piso 1") }
    var capacityText by remember { mutableStateOf("30") }
    var availableSchedules by remember { mutableStateOf("8:00 AM, 11:00 AM, 2:00 PM, 4:00 PM") }
    var timeLimit by remember { mutableStateOf("2 horas") }
    var imageUrl by remember { mutableStateOf("") }
    
    // Days configuration
    val allDays = listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado")
    val selectedDays = remember { mutableStateListOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes") }

    var hasProjector by remember { mutableStateOf(true) }
    var hasAc by remember { mutableStateOf(true) }
    var hasComputers by remember { mutableStateOf(false) }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var showSuccessDialog by remember { mutableStateOf(false) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { imageUri = it }
    }

    val darkGreen = Color(0xFF00561B)
    val scrollState = rememberScrollState()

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
                    text = "Panel Admin - Crear Salón",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(text = "Información del Espacio", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = darkGreen)
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nombre del salón / laboratorio") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Sede Selector (1, 2, 3, 4)
                    Text(text = "Sede", fontSize = 13.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Sede 1", "Sede 2", "Sede 3", "Sede 4").forEach { s ->
                            val isSelected = sede == s
                            FilterChip(
                                selected = isSelected,
                                onClick = { sede = s },
                                label = { Text(s, fontSize = 12.sp) },
                                shape = RoundedCornerShape(10.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = Color(0xFFF5F5F5),
                                    selectedContainerColor = Color(0xFFE8F5E9),
                                    selectedLabelColor = darkGreen
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = floor,
                        onValueChange = { floor = it },
                        label = { Text("Piso (ej. Piso 2)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = capacityText,
                        onValueChange = { capacityText = it },
                        label = { Text("Capacidad de estudiantes") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = timeLimit,
                        onValueChange = { timeLimit = it },
                        label = { Text("Límite de tiempo / Duración máxima") },
                        placeholder = { Text("ej. 2 horas") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Days availability configuration (Lunes a Sábado)
                    Text(text = "Días de uso habilitados", fontSize = 13.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Column(modifier = Modifier.fillMaxWidth()) {
                        allDays.chunked(3).forEach { rowDays ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowDays.forEach { day ->
                                    val isChecked = selectedDays.contains(day)
                                    FilterChip(
                                        selected = isChecked,
                                        onClick = {
                                            if (isChecked) selectedDays.remove(day)
                                            else selectedDays.add(day)
                                        },
                                        label = { Text(day, fontSize = 11.sp) },
                                        shape = RoundedCornerShape(8.dp),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = Color(0xFFE8F5E9),
                                            selectedLabelColor = darkGreen
                                        )
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = availableSchedules,
                        onValueChange = { availableSchedules = it },
                        label = { Text("Horarios (6:00 AM - 6:00 PM, separados por coma)") },
                        placeholder = { Text("8:00 AM, 11:00 AM, 2:00 PM, 4:00 PM") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = "Equipamiento y Características", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = darkGreen)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(
                            selected = hasProjector,
                            onClick = { hasProjector = !hasProjector },
                            label = { Text("Proyector") },
                            shape = RoundedCornerShape(10.dp)
                        )
                        FilterChip(
                            selected = hasAc,
                            onClick = { hasAc = !hasAc },
                            label = { Text("Aire A.C.") },
                            shape = RoundedCornerShape(10.dp)
                        )
                        FilterChip(
                            selected = hasComputers,
                            onClick = { hasComputers = !hasComputers },
                            label = { Text("Computadores") },
                            shape = RoundedCornerShape(10.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Gallery Image Picker & URL Link input
                    Text(text = "Fotografía del salón", fontSize = 13.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = { galleryLauncher.launch("image/*") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (imageUri != null) "✔ Imagen de galería seleccionada" else "📁 Seleccionar imagen de la galería")
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = imageUrl,
                        onValueChange = { imageUrl = it },
                        label = { Text("O pegar URL de imagen web (opcional)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    if (imageUri != null || imageUrl.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                                .clip(RoundedCornerShape(8.dp))
                        ) {
                            AsyncImage(
                                model = imageUri ?: imageUrl,
                                contentDescription = "Preview",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    val capacity = capacityText.toIntOrNull() ?: 30
                    val finalImageUrl = imageUri?.toString() ?: imageUrl.ifEmpty { "https://images.unsplash.com/photo-1580582932707-520aed937b7b?auto=format&fit=crop&w=800&q=80" }
                    val newRoom = Room(
                        name = name.ifEmpty { "Nuevo Salón" },
                        sede = sede,
                        floor = floor,
                        capacity = capacity,
                        availableCupos = capacity / 3,
                        status = "DISPONIBLE",
                        availableTime = availableSchedules,
                        availableDays = selectedDays.toList(),
                        timeLimit = timeLimit.ifEmpty { "2 horas" },
                        hasProjector = hasProjector,
                        hasAc = hasAc,
                        hasComputers = hasComputers,
                        imageUrl = finalImageUrl
                    )
                    viewModel.createRoom(newRoom) {
                        showSuccessDialog = true
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = darkGreen)
            ) {
                Text(text = "Guardar y publicar salón", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            Spacer(modifier = Modifier.height(20.dp))
        }

        if (showSuccessDialog) {
            Box(
                modifier = Modifier.fillMaxSize(),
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
                        Text(text = "¡Salón Creado!", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "El nuevo espacio se ha publicado con los horarios y días personalizados y ya es visible para los estudiantes.", fontSize = 13.sp, color = Color.Gray, textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                showSuccessDialog = false
                                onRoomCreated()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = darkGreen),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Ver en Salones")
                        }
                    }
                }
            }
        }
    }
}
