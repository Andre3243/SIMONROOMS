package com.example.simonrooms.ui.screens.profile

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.simonrooms.ui.localization.getStrings
import com.example.simonrooms.ui.viewmodel.RoomViewModel
import com.google.firebase.auth.FirebaseAuth

@Composable
fun ProfileMainScreen(
    viewModel: RoomViewModel,
    onNavigateToPreferences: () -> Unit,
    onNavigateToPin: () -> Unit,
    onNavigateToLanguage: () -> Unit,
    onNavigateToEmail: () -> Unit,
    onNavigateToPassword: () -> Unit,
    onNavigateToAdminAddRoom: () -> Unit,
    onNavigateToAdminAddAnnouncement: () -> Unit,
    onLogout: () -> Unit
) {
    val auth = FirebaseAuth.getInstance()
    val userEmail = auth.currentUser?.email ?: "correo@unisinon.edu.co"
    val darkGreen = Color(0xFF00561B)
    val lightGreenBg = Color(0xFFE8F5E9)
    val scrollState = rememberScrollState()
    val strings = getStrings(viewModel.currentLanguage)

    var showEditPhotoDialog by remember { mutableStateOf(false) }
    var newPhotoUrlInput by remember(viewModel.userPhotoUrl) { mutableStateOf(viewModel.userPhotoUrl) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val uriString = uri.toString()
            newPhotoUrlInput = uriString
            viewModel.updateUserPhotoUrl(uriString) {
                showEditPhotoDialog = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9F9F9))
            .verticalScroll(scrollState)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        // Top Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(24.dp))
            Text(text = strings.perfil, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            IconButton(onClick = { /* Notifications */ }) {
                Icon(imageVector = Icons.Default.Notifications, contentDescription = strings.notificationsTitle, tint = Color.Black)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Profile Avatar with Edit Badge matching Figma
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(Color.LightGray)
                .clickable { showEditPhotoDialog = true },
            contentAlignment = Alignment.Center
        ) {
            if (viewModel.userPhotoUrl.isNotBlank()) {
                AsyncImage(
                    model = viewModel.userPhotoUrl,
                    contentDescription = "Foto de perfil",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                val initials = viewModel.userName.split(" ").mapNotNull { it.firstOrNull()?.toString() }.take(2).joinToString("").uppercase()
                Text(
                    text = if (initials.isNotEmpty()) initials else "U",
                    color = Color.DarkGray,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            // Edit badge
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(30.dp)
                    .background(darkGreen, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "✎", color = Color.White, fontSize = 14.sp)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = viewModel.userName,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = userEmail,
            fontSize = 13.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(8.dp))

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = lightGreenBg
        ) {
            val roleText = when (viewModel.userRole.lowercase()) {
                "estudiante" -> strings.studentRole
                "profesor" -> strings.professorRole
                "moderador", "admin", "administrador" -> strings.moderatorRole
                else -> viewModel.userRole
            }
            Text(
                text = roleText,
                color = darkGreen,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
        }

        Spacer(modifier = Modifier.height(30.dp))

        // Admin Panel Section (Only visible for Moderador / Admin)
        val isAdminOrModerator = viewModel.userRole.lowercase() in listOf("moderador", "admin", "administrador")
        if (isAdminOrModerator) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(text = strings.moderatorRole, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = darkGreen)
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column {
                        ProfileMenuRow(title = "Panel Admin - Crear Nuevo Salón", onClick = onNavigateToAdminAddRoom)
                        HorizontalDivider(color = Color(0xFFF0F0F0))
                        ProfileMenuRow(title = "Panel Admin - Crear Anuncio", onClick = onNavigateToAdminAddAnnouncement)
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        // Cuenta Section
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(text = "Cuenta", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column {
                    ProfileMenuRow(title = strings.preferences, onClick = onNavigateToPreferences)
                    HorizontalDivider(color = Color(0xFFF0F0F0))
                    ProfileMenuRow(title = strings.securityPin, onClick = onNavigateToPin)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Preferencias Section
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(text = strings.preferences, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column {
                    ProfileMenuRow(title = strings.language, onClick = onNavigateToLanguage)
                    HorizontalDivider(color = Color(0xFFF0F0F0))
                    ProfileMenuRow(title = strings.notificationsTitle, onClick = onNavigateToPreferences)
                    HorizontalDivider(color = Color(0xFFF0F0F0))
                    ProfileMenuRow(title = strings.changeEmail, onClick = onNavigateToEmail)
                    HorizontalDivider(color = Color(0xFFF0F0F0))
                    ProfileMenuRow(title = strings.changePassword, onClick = onNavigateToPassword)
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        // Logout Button matching Figma
        Button(
            onClick = {
                auth.signOut()
                viewModel.clearUserData()
                onLogout()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFEBEE))
        ) {
            Text(text = strings.logout, color = Color(0xFFD32F2F), fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
        Spacer(modifier = Modifier.height(20.dp))
    }

    if (showEditPhotoDialog) {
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
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "Cambiar foto de perfil", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = darkGreen)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { galleryLauncher.launch("image/*") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = darkGreen)
                    ) {
                        Text("📁 Seleccionar de galería")
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { showEditPhotoDialog = false },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(strings.cancel)
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileMenuRow(title: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = Color.DarkGray)
        Text(text = "›", fontSize = 20.sp, color = Color.Gray)
    }
}
