package com.example.simonrooms.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navDeepLink
import com.example.simonrooms.ui.localization.getStrings
import com.example.simonrooms.ui.screens.profile.*
import com.example.simonrooms.ui.viewmodel.RoomViewModel
import com.google.firebase.auth.FirebaseAuth

sealed class BottomNavItem(val route: String, val title: String, val icon: ImageVector) {
    object Inicio : BottomNavItem("inicio", "Inicio", Icons.Default.Home)
    object Salones : BottomNavItem("salones", "Salones", Icons.Default.List)
    object Reservas : BottomNavItem("reservas", "Reservas", Icons.Default.DateRange)
    object Perfil : BottomNavItem("perfil", "Perfil", Icons.Default.Person)
}

@Composable
fun MainContainerScreen(
    onLogout: () -> Unit
) {
    val navController = rememberNavController()
    val viewModel: RoomViewModel = viewModel()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val currentUid = FirebaseAuth.getInstance().currentUser?.uid
    LaunchedEffect(currentUid) {
        viewModel.loadData()
    }

    val strings = getStrings(viewModel.currentLanguage)
    val items = listOf(
        BottomNavItem.Inicio,
        BottomNavItem.Salones,
        BottomNavItem.Reservas,
        BottomNavItem.Perfil
    )

    val darkNavbarColor = Color(0xFF1E2421)
    val activeGreen = Color(0xFF007E1F)

    // Show bottom bar only on main tab routes
    val showBottomBar = currentRoute == BottomNavItem.Inicio.route ||
            currentRoute == BottomNavItem.Salones.route ||
            currentRoute == BottomNavItem.Reservas.route ||
            currentRoute == "mis_reservas" ||
            currentRoute == "historial" ||
            currentRoute == BottomNavItem.Perfil.route

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            bottomBar = {
                if (showBottomBar) {
                    NavigationBar(
                        containerColor = darkNavbarColor,
                        contentColor = Color.White
                    ) {
                        items.forEach { item ->
                            val selected = currentRoute == item.route || 
                                (item.route == BottomNavItem.Reservas.route && (currentRoute == "mis_reservas" || currentRoute == "historial"))
                            
                            val labelText = when (item.route) {
                                BottomNavItem.Inicio.route -> strings.inicio
                                BottomNavItem.Salones.route -> strings.salones
                                BottomNavItem.Reservas.route -> strings.reservas
                                BottomNavItem.Perfil.route -> strings.perfil
                                else -> item.title
                            }
                            
                            NavigationBarItem(
                                icon = { Icon(item.icon, contentDescription = labelText, tint = if (selected) activeGreen else Color.Gray) },
                                label = { Text(labelText, color = if (selected) activeGreen else Color.Gray) },
                                selected = selected,
                                onClick = {
                                    if (currentRoute != item.route) {
                                        navController.navigate(item.route) {
                                            popUpTo(BottomNavItem.Inicio.route) {
                                                inclusive = false
                                            }
                                            launchSingleTop = true
                                        }
                                    }
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    indicatorColor = Color.Transparent
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = BottomNavItem.Inicio.route,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(BottomNavItem.Inicio.route) {
                    HomeScreen(
                        viewModel = viewModel,
                        onNavigateToSalones = { navController.navigate(BottomNavItem.Salones.route) },
                        onNavigateToMisReservas = { navController.navigate("mis_reservas") },
                        onNavigateToHistorial = { navController.navigate("historial") },
                        onNavigateToFavorites = { navController.navigate("favorites") },
                        onOpenNotifications = { navController.navigate("notifications") },
                        onOpenRoomDetail = { roomId -> navController.navigate("room_detail/$roomId") },
                        onOpenAllAnnouncements = { navController.navigate("announcements_all") },
                        onOpenAnnouncementDetail = { annId -> navController.navigate("announcement_detail/$annId") }
                    )
                }
                composable(BottomNavItem.Salones.route) {
                    SalonesScreen(
                        viewModel = viewModel,
                        onOpenRoomDetail = { roomId -> navController.navigate("room_detail/$roomId") },
                        onOpenNotifications = { navController.navigate("notifications") }
                    )
                }
                composable(BottomNavItem.Reservas.route) {
                    ReservasScreen(
                        viewModel = viewModel,
                        initialTab = 0,
                        onBack = { navController.popBackStack() },
                        onOpenActiveReservation = { resId -> navController.navigate("my_reservation/$resId") },
                        onOpenHistoryReservation = { resId -> navController.navigate("history_reservation/$resId") }
                    )
                }
                composable("mis_reservas") {
                    ReservasScreen(
                        viewModel = viewModel,
                        initialTab = 0,
                        onBack = { navController.popBackStack() },
                        onOpenActiveReservation = { resId -> navController.navigate("my_reservation/$resId") },
                        onOpenHistoryReservation = { resId -> navController.navigate("history_reservation/$resId") }
                    )
                }
                composable("historial") {
                    ReservasScreen(
                        viewModel = viewModel,
                        initialTab = 1,
                        onBack = { navController.popBackStack() },
                        onOpenActiveReservation = { resId -> navController.navigate("my_reservation/$resId") },
                        onOpenHistoryReservation = { resId -> navController.navigate("history_reservation/$resId") }
                    )
                }
                composable("favorites") {
                    FavoritesScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onOpenRoomDetail = { roomId -> navController.navigate("room_detail/$roomId") }
                    )
                }
                composable("my_reservation/{reservationId}") { backStackEntry ->
                    val resId = backStackEntry.arguments?.getString("reservationId") ?: ""
                    MyReservationDetailScreen(
                        reservationId = resId,
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onCancelled = { navController.popBackStack() }
                    )
                }
                composable("history_reservation/{reservationId}") { backStackEntry ->
                    val resId = backStackEntry.arguments?.getString("reservationId") ?: ""
                    HistoryReservationDetailScreen(
                        reservationId = resId,
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onRebooked = { navController.navigate("mis_reservas") }
                    )
                }
                composable("admin_add_room") {
                    AdminAddRoomScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onRoomCreated = { navController.navigate(BottomNavItem.Salones.route) }
                    )
                }
                composable("admin_edit_room/{roomId}") { backStackEntry ->
                    val roomId = backStackEntry.arguments?.getString("roomId") ?: ""
                    AdminEditRoomScreen(
                        roomId = roomId,
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onRoomUpdated = { 
                            navController.navigate(BottomNavItem.Salones.route) {
                                popUpTo(BottomNavItem.Salones.route) { inclusive = true }
                            }
                        }
                    )
                }
                composable("admin_add_announcement") {
                    AdminAddAnnouncementScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onAnnouncementCreated = { navController.navigate(BottomNavItem.Inicio.route) }
                    )
                }
                composable("admin_edit_announcement/{announcementId}") { backStackEntry ->
                    val annId = backStackEntry.arguments?.getString("announcementId") ?: ""
                    AdminEditAnnouncementScreen(
                        announcementId = annId,
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onAnnouncementUpdated = { 
                            navController.popBackStack("announcements_all", inclusive = false)
                        }
                    )
                }
                composable("announcements_all") {
                    AnnouncementsScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onOpenAnnouncementDetail = { annId -> navController.navigate("announcement_detail/$annId") }
                    )
                }
                composable("announcement_detail/{announcementId}") { backStackEntry ->
                    val annId = backStackEntry.arguments?.getString("announcementId") ?: ""
                    AnnouncementDetailScreen(
                        announcementId = annId,
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onEditAnnouncement = { id -> navController.navigate("admin_edit_announcement/$id") },
                        onDeleted = { navController.popBackStack("announcements_all", inclusive = false) }
                    )
                }
                composable(BottomNavItem.Perfil.route) {
                    ProfileMainScreen(
                        viewModel = viewModel,
                        onNavigateToPreferences = { navController.navigate("profile_preferences") },
                        onNavigateToPin = { navController.navigate("profile_pin") },
                        onNavigateToLanguage = { navController.navigate("profile_language") },
                        onNavigateToEmail = { navController.navigate("profile_email") },
                        onNavigateToPassword = { navController.navigate("profile_password") },
                        onNavigateToAdminAddRoom = { navController.navigate("admin_add_room") },
                        onNavigateToAdminAddAnnouncement = { navController.navigate("admin_add_announcement") },
                        onLogout = onLogout
                    )
                }
                composable("profile_preferences") {
                    PreferencesScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
                }
                composable("profile_pin") {
                    PinScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
                }
                composable("profile_language") {
                    LanguageScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
                }
                composable("profile_email") {
                    EmailScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
                }
                composable("profile_password") {
                    PasswordScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
                }
                composable("notifications") {
                    NotificationsScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }
                composable(
                    route = "room_detail/{roomId}",
                    deepLinks = listOf(navDeepLink { uriPattern = "simonrooms://room/{roomId}" })
                ) { backStackEntry ->
                    val roomId = backStackEntry.arguments?.getString("roomId") ?: "1"
                    RoomDetailScreen(
                        roomId = roomId,
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onNavigateToMisReservas = { navController.navigate("mis_reservas") },
                        onNavigateToMyReservation = { resId -> navController.navigate("my_reservation/$resId") },
                        onEditRoom = { rId -> navController.navigate("admin_edit_room/$rId") }
                    )
                }
            }
        }

        // Unread Announcement Popup Overlay
        val unreadAnn = viewModel.unreadAnnouncement
        if (unreadAnn != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.6f)),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .width(320.dp)
                        .padding(16.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .background(Color(0xFFE8F5E9), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "📢", fontSize = 28.sp)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = unreadAnn.title, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF00561B), textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = unreadAnn.date, fontSize = 11.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = unreadAnn.message, fontSize = 13.sp, color = Color.DarkGray, textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = { viewModel.markAnnouncementAsRead() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00561B)),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Entendido / Marcar como leído", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
