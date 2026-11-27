package com.example.simonrooms

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.example.simonrooms.ui.auth.LoginScreen
import com.example.simonrooms.ui.auth.RegisterScreen
import com.example.simonrooms.ui.screens.MainContainerScreen
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val permissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { _ -> }

            LaunchedEffect(Unit) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
            }

            val auth = FirebaseAuth.getInstance()
            var currentScreen by remember { mutableStateOf(if (auth.currentUser != null) "main" else "login") }

            DisposableEffect(auth) {
                val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
                    if (firebaseAuth.currentUser == null) {
                        currentScreen = "login"
                    }
                }
                auth.addAuthStateListener(listener)
                onDispose {
                    auth.removeAuthStateListener(listener)
                }
            }

            when (currentScreen) {
                "login" -> {
                    LoginScreen(
                        onLoginSuccess = {
                            currentScreen = "main"
                        },
                        onNavigateToRegister = {
                            currentScreen = "register"
                        }
                    )
                }
                "register" -> {
                    RegisterScreen(
                        onRegisterSuccess = {
                            currentScreen = "main"
                        },
                        onBackToLogin = {
                            currentScreen = "login"
                        }
                    )
                }
                "main" -> {
                    MainContainerScreen(
                        onLogout = {
                            auth.signOut()
                            currentScreen = "login"
                        }
                    )
                }
            }
        }
    }
}
