package com.example.simonrooms.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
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
fun SalonesScreen(
    viewModel: RoomViewModel,
    onOpenRoomDetail: (String) -> Unit,
    onOpenNotifications: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("Todos") }
    var isGridView by remember { mutableStateOf(false) } // false = list mode, true = grid/mosaic mode
    var showFilterDialog by remember { mutableStateOf(false) }

    // Advanced Filter states
    var filterSede by remember { mutableStateOf("Todas") }
    var filterFloor by remember { mutableStateOf("Todos") }
    var filterType by remember { mutableStateOf("Todos") }
    var filterMinCapacity by remember { mutableStateOf(0) }
    var filterHasAc by remember { mutableStateOf(false) }
    var filterHasComputers by remember { mutableStateOf(false) }
    var filterHasProjector by remember { mutableStateOf(false) }
    var filterOnlyAvailable by remember { mutableStateOf(false) }

    val rooms = viewModel.rooms

    val filteredRooms = rooms.filter { room ->
        val matchesSearch = room.name.contains(searchQuery, ignoreCase = true) || room.sede.contains(searchQuery, ignoreCase = true)
        
        val matchesFilterChip = when (selectedFilter) {
            "Sede 1" -> room.sede == "Sede 1"
            "Sede 2" -> room.sede == "Sede 2"
            "Sede 3" -> room.sede == "Sede 3"
            "Sede 4" -> room.sede == "Sede 4"
            "Laboratorios" -> room.name.contains("Lab", ignoreCase = true)
            "Disponibles" -> room.status == "DISPONIBLE"
            else -> true
        }

        val matchesSede = filterSede == "Todas" || room.sede.equals(filterSede, ignoreCase = true)
        val matchesFloor = filterFloor == "Todos" || room.floor.equals(filterFloor, ignoreCase = true)
        val matchesType = when (filterType) {
            "Salón" -> !room.name.contains("Lab", ignoreCase = true) && !room.name.contains("Auditorio", ignoreCase = true)
            "Laboratorio" -> room.name.contains("Lab", ignoreCase = true)
            "Auditorio" -> room.name.contains("Auditorio", ignoreCase = true)
            else -> true
        }
        val matchesCapacity = room.capacity >= filterMinCapacity
        val matchesAc = !filterHasAc || room.hasAc
        val matchesComputers = !filterHasComputers || room.hasComputers
        val matchesProjector = !filterHasProjector || room.hasProjector
        val matchesAvailable = !filterOnlyAvailable || room.status == "DISPONIBLE"

        matchesSearch && matchesFilterChip && matchesSede && matchesFloor && matchesType && matchesCapacity && matchesAc && matchesComputers && matchesProjector && matchesAvailable
    }

    val accentGreen = Color(0xFF007E1F)
    val darkGreen = Color(0xFF00561B)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9F9F9))
            .padding(16.dp)
    ) {
        // Date Header matching Figma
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
                    text = "Encuentra tu espacio",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }
            IconButton(
                onClick = onOpenNotifications,
                modifier = Modifier
                    .background(Color.White, CircleShape)
                    .size(46.dp)
            ) {
                Box(contentAlignment = Alignment.TopEnd) {
                    Icon(imageVector = Icons.Default.Notifications, contentDescription = "Notificaciones", tint = Color.Black)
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

        Spacer(modifier = Modifier.height(16.dp))

        // Search Bar with Advanced Filter Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Buscar salón o laboratorio", fontSize = 14.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Buscar", tint = Color.Gray) },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accentGreen,
                    unfocusedBorderColor = Color.LightGray,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                ),
                singleLine = true
            )
            IconButton(
                onClick = { showFilterDialog = true },
                modifier = Modifier
                    .background(accentGreen, RoundedCornerShape(16.dp))
                    .size(54.dp)
            ) {
                Icon(imageVector = Icons.Default.Menu, contentDescription = "Filtros", tint = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Filter Chips Row matching Figma
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Todos", "Sede 1", "Sede 2", "Sede 3", "Sede 4").forEach { filter ->
                FilterChip(
                    selected = selectedFilter == filter,
                    onClick = { selectedFilter = filter },
                    label = { Text(filter, fontSize = 12.sp) },
                    shape = RoundedCornerShape(20.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = Color.White,
                        selectedContainerColor = accentGreen,
                        selectedLabelColor = Color.White,
                        labelColor = Color.DarkGray
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Salones disponibles Header & View Mode Toggle Buttons matching Figma
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Salones disponibles",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = "${filteredRooms.size} resultados para hoy",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }

            // List vs Grid toggle buttons matching Figma screenshot
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFEEEEEE)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier.padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(
                        onClick = { isGridView = false },
                        modifier = Modifier
                            .size(36.dp)
                            .background(if (!isGridView) Color.White else Color.Transparent, RoundedCornerShape(10.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Default.List,
                            contentDescription = "Modo lista",
                            tint = if (!isGridView) Color.DarkGray else Color.Gray,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = { isGridView = true },
                        modifier = Modifier
                            .size(36.dp)
                            .background(if (isGridView) Color.White else Color.Transparent, RoundedCornerShape(10.dp))
                    ) {
                        Box(modifier = Modifier.size(18.dp), contentAlignment = Alignment.Center) {
                            GridIcon(tint = if (isGridView) Color.DarkGray else Color.Gray)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Render List Mode vs Grid Mode based on user toggle
        if (!isGridView) {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredRooms) { room ->
                    SalonListItemCard(
                        room = room,
                        isFavorite = viewModel.isFavorite(room.id),
                        onToggleFavorite = { viewModel.toggleFavorite(room.id) }
                    ) {
                        onOpenRoomDetail(room.id)
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredRooms) { room ->
                    SalonRequestCard(
                        room = room,
                        isFavorite = viewModel.isFavorite(room.id),
                        onToggleFavorite = { viewModel.toggleFavorite(room.id) }
                    ) {
                        onOpenRoomDetail(room.id)
                    }
                }
            }
        }
    }

    // Advanced Filter Bottom Sheet Dialog (Dynamic & Rich)
    if (showFilterDialog) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f)),
            contentAlignment = Alignment.BottomCenter
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.9f),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    // Header with Close Button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "PERSONALIZA TU BÚSQUEDA", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = accentGreen)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(text = "Filtrar salones", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                        }
                        IconButton(
                            onClick = { showFilterDialog = false },
                            modifier = Modifier
                                .background(Color(0xFFF0F0F0), CircleShape)
                                .size(36.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Cerrar", tint = Color.DarkGray, modifier = Modifier.size(18.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // 1. Sede Filter (Todas, Sede 1, 2, 3, 4)
                    Text(text = "Sede (1, 2, 3, 4)", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.Black)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Todas", "Sede 1", "Sede 2", "Sede 3", "Sede 4").forEach { sede ->
                            val isSelected = filterSede == sede
                            FilterChip(
                                selected = isSelected,
                                onClick = { filterSede = sede },
                                label = { Text(sede, fontSize = 11.sp) },
                                shape = RoundedCornerShape(12.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = Color(0xFFF5F5F5),
                                    selectedContainerColor = Color(0xFFE8F5E9),
                                    selectedLabelColor = darkGreen,
                                    labelColor = Color.DarkGray
                                ),
                                border = if (isSelected) FilterChipDefaults.filterChipBorder(enabled = true, selected = true, selectedBorderColor = darkGreen) else null
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 2. Piso Filter
                    Text(text = "Piso", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.Black)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Todos", "Piso 1", "Piso 2", "Piso 3", "Piso 4").forEach { floor ->
                            val isSelected = filterFloor == floor
                            FilterChip(
                                selected = isSelected,
                                onClick = { filterFloor = floor },
                                label = { Text(floor, fontSize = 12.sp) },
                                shape = RoundedCornerShape(12.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = Color(0xFFF5F5F5),
                                    selectedContainerColor = Color(0xFFE8F5E9),
                                    selectedLabelColor = darkGreen,
                                    labelColor = Color.DarkGray
                                ),
                                border = if (isSelected) FilterChipDefaults.filterChipBorder(enabled = true, selected = true, selectedBorderColor = darkGreen) else null
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 3. Tipo de espacio
                    Text(text = "Tipo de espacio", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.Black)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Todos", "Salón", "Laboratorio", "Auditorio").forEach { type ->
                            val isSelected = filterType == type
                            FilterChip(
                                selected = isSelected,
                                onClick = { filterType = type },
                                label = { Text(type, fontSize = 12.sp) },
                                shape = RoundedCornerShape(12.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = Color(0xFFF5F5F5),
                                    selectedContainerColor = Color(0xFFE8F5E9),
                                    selectedLabelColor = darkGreen,
                                    labelColor = Color.DarkGray
                                ),
                                border = if (isSelected) FilterChipDefaults.filterChipBorder(enabled = true, selected = true, selectedBorderColor = darkGreen) else null
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 4. Capacidad mínima (Estudiantes)
                    Text(text = "Capacidad mínima de estudiantes", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.Black)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            Triple("Cualquiera", 0, "Sin límite"),
                            Triple("15+", 15, "15+ personas"),
                            Triple("25+", 25, "25+ personas"),
                            Triple("40+", 40, "40+ personas")
                        ).forEach { (label, minCap, subtitle) ->
                            val isSelected = filterMinCapacity == minCap
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(70.dp)
                                    .clickable { filterMinCapacity = minCap },
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = if (isSelected) Color(0xFFE8F5E9) else Color(0xFFF5F5F5)),
                                border = if (isSelected) BorderStroke(1.5.dp, darkGreen) else null
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(text = label, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = if (isSelected) darkGreen else Color.Black)
                                    Text(text = subtitle, fontSize = 8.sp, color = Color.Gray, textAlign = TextAlign.Center)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 5. Equipamiento necesario (Aire, Computadores, Proyector)
                    Text(text = "Equipamiento y tecnología", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.Black)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = filterHasAc,
                            onClick = { filterHasAc = !filterHasAc },
                            label = { Text("Aire A.C.", fontSize = 11.sp) },
                            shape = RoundedCornerShape(12.dp)
                        )
                        FilterChip(
                            selected = filterHasComputers,
                            onClick = { filterHasComputers = !filterHasComputers },
                            label = { Text("Computadores", fontSize = 11.sp) },
                            shape = RoundedCornerShape(12.dp)
                        )
                        FilterChip(
                            selected = filterHasProjector,
                            onClick = { filterHasProjector = !filterHasProjector },
                            label = { Text("Proyector", fontSize = 11.sp) },
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 6. Switch: Solo disponibles ahora
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = "Solo disponibles ahora", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = darkGreen)
                                Text(text = "Oculta los espacios ocupados", fontSize = 11.sp, color = Color.DarkGray)
                            }
                            Switch(
                                checked = filterOnlyAvailable,
                                onCheckedChange = { filterOnlyAvailable = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = darkGreen)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Bottom Action Buttons (Limpiar vs Aplicar filtros)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                filterSede = "Todas"
                                filterFloor = "Todos"
                                filterType = "Todos"
                                filterMinCapacity = 0
                                filterHasAc = false
                                filterHasComputers = false
                                filterHasProjector = false
                                filterOnlyAvailable = false
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(text = "Limpiar", color = Color.DarkGray, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { showFilterDialog = false },
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = darkGreen)
                        ) {
                            Text(text = "Aplicar filtros", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
fun GridIcon(tint: Color) {
    Column(
        modifier = Modifier.size(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Box(modifier = Modifier.size(6.dp).background(tint, RoundedCornerShape(1.dp)))
            Box(modifier = Modifier.size(6.dp).background(tint, RoundedCornerShape(1.dp)))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Box(modifier = Modifier.size(6.dp).background(tint, RoundedCornerShape(1.dp)))
            Box(modifier = Modifier.size(6.dp).background(tint, RoundedCornerShape(1.dp)))
        }
    }
}

@Composable
fun SalonListItemCard(
    room: Room,
    isFavorite: Boolean,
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
                    .size(85.dp)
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
                    Text(text = room.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black)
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
                Text(text = "📍 ${room.sede} · ${room.floor}", fontSize = 12.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "🕒", fontSize = 12.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = room.availableTime.ifEmpty { "2:00 PM – 3:00 PM" },
                            fontSize = 11.sp,
                            color = Color(0xFF007E1F),
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "👥", fontSize = 12.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "${room.capacity}", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }
        }
    }
}

@Composable
fun SalonRequestCard(
    room: Room,
    isFavorite: Boolean,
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
        Column(modifier = Modifier.padding(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.LightGray),
                contentAlignment = Alignment.TopEnd
            ) {
                AsyncImage(
                    model = room.imageUrl.ifEmpty { "https://images.unsplash.com/photo-1580582932707-520aed937b7b?auto=format&fit=crop&w=600&q=80" },
                    contentDescription = room.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .padding(4.dp)
                        .size(30.dp)
                        .background(Color.White.copy(alpha = 0.8f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Fav",
                        tint = if (isFavorite) Color(0xFFFFD700) else Color.Gray,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = room.name,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = Color.Black,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = "${room.sede} · ${room.floor}",
                fontSize = 11.sp,
                color = Color.Gray,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "🕒", fontSize = 11.sp)
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = room.availableTime.ifEmpty { "2:00 PM – 3:00 PM" },
                    fontSize = 10.sp,
                    color = Color(0xFF007E1F),
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "👥", fontSize = 11.sp)
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${room.capacity}",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }
        }
    }
}
