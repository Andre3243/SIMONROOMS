package com.example.simonrooms.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.simonrooms.data.model.Room
import com.example.simonrooms.ui.viewmodel.RoomViewModel

@Composable
fun HomeScreen(
    viewModel: RoomViewModel,
    onNavigateToSalones: () -> Unit,
    onNavigateToMisReservas: () -> Unit,
    onNavigateToHistorial: () -> Unit,
    onNavigateToFavorites: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenRoomDetail: (String) -> Unit,
    onOpenAllAnnouncements: () -> Unit,
    onOpenAnnouncementDetail: (String) -> Unit
) {
    val rooms = viewModel.rooms
    val announcements = viewModel.announcements
    val latestAnnouncement = announcements.firstOrNull()
    val accentGreen = Color(0xFF007E1F)
    val darkGreen = Color(0xFF00561B)

    // Dynamic counts based on user actions and data
    val activeReservationsCount = viewModel.reservations.count { it.status == "ACTIVA" }
    val historyCount = viewModel.reservations.count { it.status != "ACTIVA" }
    val favoritesCount = viewModel.rooms.count { viewModel.isFavorite(it.id) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9F9F9))
            .padding(16.dp)
    ) {
        // Header matching Figma
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "MIÉRCOLES, 14 DE MAYO",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentGreen
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Hola,\n${viewModel.userName}",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "¿Qué espacio necesitas hoy?",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                }
                IconButton(
                    onClick = onOpenNotifications,
                    modifier = Modifier
                        .background(Color.White, CircleShape)
                        .size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.TopEnd) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notificaciones",
                            tint = Color.Black
                        )
                        if (viewModel.notifications.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(Color.Red, CircleShape)
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }

        // Organiza tu día -> Accesos rápidos (Dynamic counts)
        item {
            Text(
                text = "ORGANIZA TU DÍA",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = accentGreen
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Accesos rápidos",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                QuickAccessCard("Mis reservas", "$activeReservationsCount activas", Icons.Default.DateRange, darkGreen) { onNavigateToMisReservas() }
                QuickAccessCard("Historial", "$historyCount visitas", Icons.Default.List, Color.DarkGray) { onNavigateToHistorial() }
                QuickAccessCard("Favoritos", "$favoritesCount salones", Icons.Default.Star, Color(0xFFFFB300)) { onNavigateToFavorites() }
                QuickAccessCardCustom("Escanear QR", "Acceso rápido", Color.DarkGray) { onNavigateToSalones() }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        // Tu agenda -> Próximos espacios
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "TU AGENDA",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentGreen
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Próximos espacios",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
                Text(
                    text = "Ver todos >",
                    fontSize = 13.sp,
                    color = accentGreen,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onNavigateToSalones() }
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        items(rooms.take(2)) { room ->
            AgendaRoomCard(
                room = room,
                isFavorite = viewModel.isFavorite(room.id),
                badgeText = "PRÓXIMA RESERVA",
                onToggleFavorite = { viewModel.toggleFavorite(room.id) }
            ) {
                onOpenRoomDetail(room.id)
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Información importante -> Avisos
        item {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "INFORMACIÓN IMPORTANTE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentGreen
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Avisos",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
                Text(
                    text = "Ver todos >",
                    fontSize = 13.sp,
                    color = accentGreen,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onOpenAllAnnouncements() }
                )
            }
            Spacer(modifier = Modifier.height(10.dp))

            if (latestAnnouncement == null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "📢", fontSize = 28.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No hay avisos o anuncios por el momento",
                            fontSize = 13.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            } else {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenAnnouncementDetail(latestAnnouncement.id) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = latestAnnouncement.title, fontWeight = FontWeight.Bold, color = darkGreen, fontSize = 14.sp)
                            Text(text = latestAnnouncement.date, fontSize = 11.sp, color = Color.Gray)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = latestAnnouncement.message, fontSize = 13.sp, color = Color.DarkGray, maxLines = 2)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "Por: ${latestAnnouncement.author}", fontSize = 10.sp, color = Color.Gray)
                    }
                }
            }
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

@Composable
fun QuickAccessCard(title: String, subtitle: String, icon: ImageVector, tint: Color, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .width(82.dp)
            .height(95.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(Color(0xFFE8F5E9), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = tint, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = title, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black, maxLines = 1)
            Text(text = subtitle, fontSize = 9.sp, color = Color.Gray, maxLines = 1)
        }
    }
}

@Composable
fun QuickAccessCardCustom(title: String, subtitle: String, tint: Color, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .width(82.dp)
            .height(95.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(Color(0xFFE8F5E9), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                QrCodeIcon(modifier = Modifier.size(18.dp), tint = tint)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = title, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black, maxLines = 1)
            Text(text = subtitle, fontSize = 9.sp, color = Color.Gray, maxLines = 1)
        }
    }
}

@Composable
fun QrCodeIcon(modifier: Modifier = Modifier, tint: Color = Color.Black) {
    val path = remember {
        PathParser().parsePathString("M3 4.5v5c0 .83.67 1.5 1.5 1.5h5c.83 0 1.5-.67 1.5-1.5v-5c0-.83-.67-1.5-1.5-1.5h-5C3.67 3 3 3.67 3 4.5M5 5h4v4H5zM3 19.5c0 .83.67 1.5 1.5 1.5h5c.83 0 1.5-.67 1.5-1.5v-5c0-.83-.67-1.5-1.5-1.5h-5c-.83 0-1.5.67-1.5 1.5zM5 15h4v4H5zM19.5 3h-5c-.83 0-1.5.67-1.5 1.5v5c0 .83 1.5-.67 1.5-1.5v-5c0-.83-.67-1.5-1.5-1.5M19 9h-4V5h4zm-6 4h2v2h-2zm2 2h2v2h-2zm-2 2h2v2h-2zm4 0h2v2h-2zm2 2h2v2h-2zm-4 0h2v2h-2zm2-6h2v2h-2zm2 2h2v2h-2z").toPath()
    }
    Canvas(modifier = modifier) {
        val bounds = path.getBounds()
        val scaleX = size.width / bounds.width
        val scaleY = size.height / bounds.height
        val scale = minOf(scaleX, scaleY)
        val dx = (size.width - bounds.width * scale) / 2f - bounds.left * scale
        val dy = (size.height - bounds.height * scale) / 2f - bounds.top * scale
        translate(dx, dy) {
            scale(scale, scale) {
                drawPath(path = path, color = tint)
            }
        }
    }
}

@Composable
fun AgendaRoomCard(
    room: Room,
    isFavorite: Boolean,
    badgeText: String,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.LightGray)
            ) {
                AsyncImage(
                    model = room.imageUrl.ifEmpty { "https://images.unsplash.com/photo-1580582932707-520aed937b7b?auto=format&fit=crop&w=600&q=80" },
                    contentDescription = room.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(6.dp).background(Color(0xFF007E1F), CircleShape))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = badgeText, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF007E1F))
                    }
                    IconButton(onClick = onToggleFavorite, modifier = Modifier.size(28.dp)) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Fav",
                            tint = if (isFavorite) Color(0xFFFFD700) else Color.Gray,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = room.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black)
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = "${room.sede} · ${room.floor}", fontSize = 12.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "🕒", fontSize = 11.sp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = room.availableTime.ifEmpty { "2:00 PM – 3:00 PM" },
                        fontSize = 11.sp,
                        color = Color(0xFF007E1F),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun RoomCardItem(
    room: Room,
    isFavorite: Boolean,
    badgeText: String,
    badgeColor: Color,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(70.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.LightGray)
            ) {
                AsyncImage(
                    model = room.imageUrl.ifEmpty { "https://images.unsplash.com/photo-1580582932707-520aed937b7b?auto=format&fit=crop&w=800&q=80" },
                    contentDescription = room.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = room.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black)
                    IconButton(onClick = onToggleFavorite, modifier = Modifier.size(24.dp)) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Fav",
                            tint = if (isFavorite) Color(0xFFFFD700) else Color.Gray
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = "${room.sede} - ${room.floor}", fontSize = 13.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = badgeColor
                ) {
                    Text(
                        text = badgeText,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}
