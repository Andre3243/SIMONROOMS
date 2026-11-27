package com.example.simonrooms.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.simonrooms.data.model.Announcement
import com.example.simonrooms.data.model.NotificationItem
import com.example.simonrooms.data.model.Reservation
import com.example.simonrooms.data.model.Room
import com.example.simonrooms.data.repository.RoomRepository
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class RoomViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = RoomRepository()
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    private val prefs = application.getSharedPreferences("simon_rooms_prefs", Context.MODE_PRIVATE)

    var rooms by mutableStateOf<List<Room>>(emptyList())
        private set

    var reservations by mutableStateOf<List<Reservation>>(emptyList())
        private set

    var notifications by mutableStateOf<List<NotificationItem>>(emptyList())
        private set

    var announcements by mutableStateOf<List<Announcement>>(emptyList())
        private set

    var unreadAnnouncement by mutableStateOf<Announcement?>(null)
        private set

    var userName by mutableStateOf(auth.currentUser?.email?.substringBefore("@") ?: "Usuario")
        private set

    var userPhone by mutableStateOf("3001234567")
        private set

    var userRole by mutableStateOf("estudiante")
        private set

    var userPhotoUrl by mutableStateOf("")
        private set

    var userPin by mutableStateOf("")
        private set

    var remindersEnabled by mutableStateOf(true)
        private set

    var promosEnabled by mutableStateOf(false)
        private set

    var currentLanguage by mutableStateOf("Español")
        private set

    var favoriteRoomIds by mutableStateOf<Set<String>>(emptySet())
        private set

    init {
        loadData()
    }

    fun clearUserData() {
        userName = "Usuario"
        userPhone = "3001234567"
        userRole = "estudiante"
        userPhotoUrl = ""
        userPin = ""
        remindersEnabled = true
        promosEnabled = false
        currentLanguage = "Español"
        favoriteRoomIds = emptySet()
        reservations = emptyList()
        notifications = emptyList()
        unreadAnnouncement = null
    }

    fun loadData() {
        val currentUser = auth.currentUser
        val userId = currentUser?.uid ?: "test-user"

        // Immediately reset state to current user email / defaults before async fetch
        userName = currentUser?.email?.substringBefore("@") ?: "Usuario"
        userPhone = "3001234567"
        userRole = "estudiante"
        userPhotoUrl = ""
        userPin = ""
        remindersEnabled = true
        promosEnabled = false
        currentLanguage = "Español"
        favoriteRoomIds = emptySet()

        viewModelScope.launch {
            rooms = repository.getRooms()
            reservations = repository.getReservations(userId)
            announcements = repository.getAnnouncements()
            
            // Load correct role, user profile, and favorites from Firestore
            if (currentUser != null) {
                try {
                    val doc = firestore.collection("users").document(userId).get().await()
                    if (doc.exists()) {
                        val firestoreName = doc.getString("name")
                        if (!firestoreName.isNullOrBlank()) {
                            userName = firestoreName
                        }
                        userPhone = doc.getString("phone") ?: "3001234567"
                        userRole = doc.getString("role") ?: "estudiante"
                        userPhotoUrl = doc.getString("photoUrl") ?: ""
                        userPin = doc.getString("pin") ?: ""
                        remindersEnabled = doc.getBoolean("remindersEnabled") ?: true
                        promosEnabled = doc.getBoolean("promosEnabled") ?: false
                        currentLanguage = doc.getString("language") ?: "Español"

                        @Suppress("UNCHECKED_CAST")
                        val favList = doc.get("favoriteRoomIds") as? List<String>
                        favoriteRoomIds = favList?.toSet() ?: emptySet()
                    }
                } catch (_: Exception) {
                    // Keep reset values
                }
            }

            // Only show unread announcements popup if user is a student and 2-hour timer has expired or new announcement
            val firstUnread = announcements.firstOrNull()
            if (userRole == "estudiante" && firstUnread != null) {
                val lastDismissTime = prefs.getLong("last_announcement_dismiss_time", 0L)
                val lastDismissedId = prefs.getString("last_dismissed_announcement_id", "")
                val currentTime = System.currentTimeMillis()
                val twoHoursMillis = 2 * 60 * 60 * 1000L // 2 hours

                val isNewAnnouncement = firstUnread.id != lastDismissedId
                val timeElapsed = currentTime - lastDismissTime
                val timerExpired = timeElapsed >= twoHoursMillis

                if (isNewAnnouncement || timerExpired) {
                    unreadAnnouncement = firstUnread
                } else {
                    unreadAnnouncement = null
                }
            } else {
                unreadAnnouncement = null
            }
            
            notifications = emptyList()
        }
    }

    fun loadUserProfile() {
        val currentUser = auth.currentUser
        val uid = currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                val doc = firestore.collection("users").document(uid).get().await()
                if (doc.exists()) {
                    val firestoreName = doc.getString("name")
                    userName = if (!firestoreName.isNullOrBlank()) firestoreName else (currentUser.email?.substringBefore("@") ?: "Usuario")
                    userPhone = doc.getString("phone") ?: "3001234567"
                    userRole = doc.getString("role") ?: "estudiante"
                    userPhotoUrl = doc.getString("photoUrl") ?: ""
                    userPin = doc.getString("pin") ?: ""
                    remindersEnabled = doc.getBoolean("remindersEnabled") ?: true
                    promosEnabled = doc.getBoolean("promosEnabled") ?: false
                    currentLanguage = doc.getString("language") ?: "Español"

                    @Suppress("UNCHECKED_CAST")
                    val favList = doc.get("favoriteRoomIds") as? List<String>
                    favoriteRoomIds = favList?.toSet() ?: emptySet()
                } else {
                    favoriteRoomIds = emptySet()
                }
            } catch (e: Exception) {
                // fallback
            }
        }
    }

    fun updateUserProfile(newName: String, newPhone: String, newPhotoUrl: String, onComplete: () -> Unit) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                val updates = mapOf(
                    "name" to newName,
                    "phone" to newPhone,
                    "photoUrl" to newPhotoUrl
                )
                firestore.collection("users").document(uid).update(updates).await()
                userName = newName
                userPhone = newPhone
                userPhotoUrl = newPhotoUrl
                onComplete()
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun savePin(pin: String, onComplete: () -> Unit) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                firestore.collection("users").document(uid).update("pin", pin).await()
                userPin = pin
                onComplete()
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun updateUserPhotoUrl(url: String, onComplete: () -> Unit = {}) {
        userPhotoUrl = url
        val uid = auth.currentUser?.uid ?: run {
            onComplete()
            return
        }
        viewModelScope.launch {
            try {
                firestore.collection("users").document(uid)
                    .set(mapOf("photoUrl" to url), com.google.firebase.firestore.SetOptions.merge())
                    .await()
                onComplete()
            } catch (_: Exception) {
                onComplete()
            }
        }
    }

    fun deletePin(onComplete: (Boolean) -> Unit) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                firestore.collection("users").document(uid).update("pin", "").await()
                userPin = ""
                onComplete(true)
            } catch (e: Exception) {
                onComplete(false)
            }
        }
    }

    fun updateEmail(newEmail: String, currentPass: String, onResult: (Boolean, String?) -> Unit) {
        val user = auth.currentUser
        if (user == null || user.email == null) {
            onResult(false, "Usuario no autenticado")
            return
        }
        viewModelScope.launch {
            try {
                val credential = EmailAuthProvider.getCredential(user.email!!, currentPass)
                user.reauthenticate(credential).await()
                user.updateEmail(newEmail).await()
                
                val uid = user.uid
                firestore.collection("users").document(uid).update("email", newEmail).await()
                onResult(true, null)
            } catch (e: Exception) {
                onResult(false, e.localizedMessage ?: "Error al actualizar correo")
            }
        }
    }

    fun updatePassword(currentPass: String, newPass: String, onResult: (Boolean, String?) -> Unit) {
        val user = auth.currentUser
        if (user == null || user.email == null) {
            onResult(false, "Usuario no autenticado")
            return
        }
        viewModelScope.launch {
            try {
                val credential = EmailAuthProvider.getCredential(user.email!!, currentPass)
                user.reauthenticate(credential).await()
                user.updatePassword(newPass).await()
                onResult(true, null)
            } catch (e: Exception) {
                onResult(false, e.localizedMessage ?: "Error al actualizar contraseña")
            }
        }
    }

    fun saveLanguage(lang: String, onComplete: () -> Unit) {
        currentLanguage = lang
        onComplete()
    }

    fun sendPasswordReset(email: String, onComplete: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            try {
                auth.sendPasswordResetEmail(email).await()
                onComplete(true, null)
            } catch (e: Exception) {
                onComplete(false, e.localizedMessage)
            }
        }
    }

    fun savePreferences(reminders: Boolean, promos: Boolean, onComplete: () -> Unit) {
        remindersEnabled = reminders
        promosEnabled = promos
        onComplete()
    }

    fun toggleFavorite(roomId: String) {
        val current = favoriteRoomIds.toMutableSet()
        if (current.contains(roomId)) {
            current.remove(roomId)
        } else {
            current.add(roomId)
        }
        favoriteRoomIds = current

        val uid = auth.currentUser?.uid
        if (uid != null) {
            viewModelScope.launch {
                try {
                    firestore.collection("users").document(uid)
                        .set(mapOf("favoriteRoomIds" to current.toList()), com.google.firebase.firestore.SetOptions.merge())
                        .await()
                } catch (_: Exception) {
                    // ignore error
                }
            }
        }
    }

    fun isFavorite(roomId: String): Boolean {
        return favoriteRoomIds.contains(roomId)
    }

    fun createReservation(room: Room, onComplete: () -> Unit) {
        viewModelScope.launch {
            val userId = auth.currentUser?.uid ?: "test-user"
            val reservationDate = room.availableDays.firstOrNull() ?: "14 de mayo del 2026"
            val reservationTime = room.availableTime

            val newReservation = Reservation(
                roomId = room.id,
                roomName = room.name,
                sede = room.sede,
                floor = room.floor,
                date = reservationDate,
                time = reservationTime,
                status = "ACTIVA",
                userId = userId,
                applicantName = userName,
                capacity = room.capacity
            )
            repository.createReservation(newReservation)
            
            val newNotif = NotificationItem(
                title = "Cupo obtenido",
                message = "Tú solicitud por un cupo al ${room.name} fue aceptada, preséntate en el salón el $reservationDate a las $reservationTime",
                timeCategory = "Recientes"
            )
            repository.createNotification(newNotif)

            reservations = repository.getReservations(userId)
            notifications = listOf(newNotif) + notifications
            onComplete()
        }
    }

    fun cancelReservation(reservationId: String, onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.updateReservationStatus(reservationId, "CANCELADA")
            val userId = auth.currentUser?.uid ?: "test-user"
            reservations = repository.getReservations(userId)
            onComplete()
        }
    }

    fun createRoom(room: Room, onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.createRoom(room)
            rooms = repository.getRooms()
            onComplete()
        }
    }

    fun updateRoom(room: Room, onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.updateRoom(room)
            rooms = repository.getRooms()
            onComplete()
        }
    }

    fun deleteRoom(roomId: String, onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.deleteRoom(roomId)
            rooms = repository.getRooms()
            onComplete()
        }
    }

    fun markAnnouncementAsRead() {
        unreadAnnouncement?.let { ann ->
            prefs.edit()
                .putLong("last_announcement_dismiss_time", System.currentTimeMillis())
                .putString("last_dismissed_announcement_id", ann.id)
                .apply()
        }
        unreadAnnouncement = null
    }

    fun createAnnouncement(announcement: Announcement, onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.createAnnouncement(announcement)
            announcements = repository.getAnnouncements()
            onComplete()
        }
    }

    fun updateAnnouncement(announcement: Announcement, onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.updateAnnouncement(announcement)
            announcements = repository.getAnnouncements()
            onComplete()
        }
    }

    fun deleteAnnouncement(announcementId: String, onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.deleteAnnouncement(announcementId)
            announcements = repository.getAnnouncements()
            onComplete()
        }
    }

    fun updateReservationTime(reservationId: String, newTime: String, newDate: String, onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.updateReservationTime(reservationId, newTime, newDate)
            val userId = auth.currentUser?.uid ?: "test-user"
            reservations = repository.getReservations(userId)
            onComplete()
        }
    }

    fun deleteNotification(notificationId: String) {
        notifications = notifications.filter { it.id != notificationId }
    }

    fun createNotification(notification: NotificationItem, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repository.createNotification(notification)
            notifications = listOf(notification) + notifications
            onComplete()
        }
    }
}
