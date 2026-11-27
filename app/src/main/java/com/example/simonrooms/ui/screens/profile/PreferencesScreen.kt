package com.example.simonrooms.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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

@Composable
fun PreferencesScreen(
    viewModel: RoomViewModel,
    onBack: () -> Unit
) {
    var reminders by remember { mutableStateOf(viewModel.remindersEnabled) }
    var promos by remember { mutableStateOf(viewModel.promosEnabled) }
    var showPopupMessage by remember { mutableStateOf<String?>(null) }
    var popupTitle by remember { mutableStateOf("") }

    val darkGreen = Color(0xFF00561B)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFFF9F9F9)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Preferencias",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Personaliza cómo quieres usar la aplicación.",
                fontSize = 14.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(20.dp))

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
                            Text(text = "Recordatorios de reservas", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(text = "Recibe un aviso antes de cada reserva.", fontSize = 12.sp, color = Color.Gray)
                        }
                        Switch(
                            checked = reminders,
                            onCheckedChange = {
                                reminders = it
                                popupTitle = "Recordatorios"
                                showPopupMessage = if (it) "Recordatorios de reservas activados" else "Recordatorios de reservas desactivados"
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = darkGreen)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = Color(0xFFF0F0F0))
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Novedades y promociones", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(text = "Información ocasional sobre nuevos beneficios.", fontSize = 12.sp, color = Color.Gray)
                        }
                        Switch(
                            checked = promos,
                            onCheckedChange = {
                                promos = it
                                popupTitle = "Novedades y promociones"
                                showPopupMessage = if (it) "Novedades y promociones activadas" else "Novedades y promociones desactivadas"
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = darkGreen)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    viewModel.savePreferences(reminders, promos) {
                        onBack()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = darkGreen)
            ) {
                Text(text = "Guardar cambios", color = Color.White, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(20.dp))
        }

        if (showPopupMessage != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.4f)),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .width(280.dp)
                        .padding(16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = popupTitle, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = darkGreen)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = showPopupMessage!!, fontSize = 13.sp, color = Color.DarkGray)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { showPopupMessage = null },
                            colors = ButtonDefaults.buttonColors(containerColor = darkGreen),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Aceptar")
                        }
                    }
                }
            }
        }
    }
}
