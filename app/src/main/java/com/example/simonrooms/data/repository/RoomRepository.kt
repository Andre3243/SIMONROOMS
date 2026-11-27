package com.example.simonrooms.data.repository

import com.example.simonrooms.data.model.Announcement
import com.example.simonrooms.data.model.NotificationItem
import com.example.simonrooms.data.model.Reservation
import com.example.simonrooms.data.model.Room
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class RoomRepository {
    private val firestore = FirebaseFirestore.getInstance()

    suspend fun getRooms(): List<Room> {
        return try {
            val snapshot = firestore.collection("rooms").get().await()
            val firestoreRooms = snapshot.documents.mapNotNull { it.toObject(Room::class.java)?.copy(id = it.id) }
            val mockRooms = getMockRooms()
            
            // Combine Firestore rooms and mock rooms so all spaces appear together
            (firestoreRooms + mockRooms).distinctBy { it.id }
        } catch (e: Exception) {
            getMockRooms()
        }
    }

    suspend fun getAnnouncements(): List<Announcement> {
        return try {
            val snapshot = firestore.collection("announcements").get().await()
            val firestoreAnnouncements = snapshot.documents.mapNotNull { it.toObject(Announcement::class.java)?.copy(id = it.id) }
            val mockAnnouncements = getMockAnnouncements()
            (firestoreAnnouncements + mockAnnouncements).distinctBy { it.id }
        } catch (e: Exception) {
            getMockAnnouncements()
        }
    }

    suspend fun createAnnouncement(announcement: Announcement): Result<String> {
        return try {
            val docRef = firestore.collection("announcements").document()
            val newAnn = announcement.copy(id = docRef.id)
            docRef.set(newAnn).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateAnnouncement(announcement: Announcement): Result<Unit> {
        return try {
            firestore.collection("announcements").document(announcement.id)
                .set(announcement)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteAnnouncement(announcementId: String): Result<Unit> {
        return try {
            firestore.collection("announcements").document(announcementId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getReservations(userId: String): List<Reservation> {
        return try {
            val snapshot = firestore.collection("reservations")
                .whereEqualTo("userId", userId)
                .get()
                .await()
            snapshot.documents.mapNotNull { it.toObject(Reservation::class.java)?.copy(id = it.id) }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun createReservation(reservation: Reservation): Result<String> {
        return try {
            val docRef = firestore.collection("reservations").document()
            val newReservation = reservation.copy(id = docRef.id)
            docRef.set(newReservation).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createRoom(room: Room): Result<String> {
        return try {
            val docRef = firestore.collection("rooms").document()
            val newRoom = room.copy(id = docRef.id)
            docRef.set(newRoom).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateRoom(room: Room): Result<Unit> {
        return try {
            firestore.collection("rooms").document(room.id)
                .set(room)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteRoom(roomId: String): Result<Unit> {
        return try {
            firestore.collection("rooms").document(roomId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createNotification(notification: NotificationItem): Result<String> {
        return try {
            val docRef = firestore.collection("notifications").document()
            val newNotif = notification.copy(id = docRef.id)
            docRef.set(newNotif).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateReservationStatus(reservationId: String, status: String): Result<Unit> {
        return try {
            firestore.collection("reservations").document(reservationId)
                .update("status", status)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateReservationTime(reservationId: String, newTime: String, newDate: String): Result<Unit> {
        return try {
            firestore.collection("reservations").document(reservationId)
                .update(mapOf("time" to newTime, "date" to newDate))
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getMockRooms(): List<Room> {
        return listOf(
            Room(
                id = "1",
                name = "Salón 2017B",
                sede = "Sede 2",
                floor = "Piso 2",
                capacity = 30,
                availableCupos = 1,
                status = "DISPONIBLE",
                availableTime = "2:00PM - 3:00PM",
                hasProjector = true,
                hasAc = true,
                hasComputers = true,
                imageUrl = "https://images.unsplash.com/photo-1580582932707-520aed937b7b?auto=format&fit=crop&w=800&q=80"
            ),
            Room(
                id = "2",
                name = "Salón 304C",
                sede = "Sede 3",
                floor = "Piso 2",
                capacity = 25,
                availableCupos = 2,
                status = "DISPONIBLE",
                availableTime = "3:00PM - 4:00PM",
                hasProjector = true,
                hasAc = true,
                hasComputers = false,
                imageUrl = "https://images.unsplash.com/photo-1523050854058-8df90110c9f1?auto=format&fit=crop&w=800&q=80"
            ),
            Room(
                id = "3",
                name = "Lab. QM12A",
                sede = "Sede 1",
                floor = "Piso 1",
                capacity = 20,
                availableCupos = 5,
                status = "DISPONIBLE",
                availableTime = "8:30AM - 10:00AM",
                hasProjector = true,
                hasAc = true,
                hasComputers = true,
                imageUrl = "https://images.unsplash.com/photo-1562774053-701939374585?auto=format&fit=crop&w=800&q=80"
            ),
            Room(
                id = "4",
                name = "Salón 316B",
                sede = "Sede 4",
                floor = "Piso 3",
                capacity = 40,
                availableCupos = 0,
                status = "OCUPADO",
                availableTime = "4:00PM - 6:00PM",
                hasProjector = true,
                hasAc = false,
                hasComputers = true,
                imageUrl = "https://images.unsplash.com/photo-1497633762265-9d179a990aa6?auto=format&fit=crop&w=800&q=80"
            ),
            Room(
                id = "5",
                name = "Auditorio Principal",
                sede = "Sede 1",
                floor = "Piso 1",
                capacity = 80,
                availableCupos = 10,
                status = "DISPONIBLE",
                availableTime = "10:00AM - 12:00PM",
                hasProjector = true,
                hasAc = true,
                hasComputers = false,
                imageUrl = "https://images.unsplash.com/photo-1519452635265-7b1fbfd1e4e0?auto=format&fit=crop&w=800&q=80"
            )
        )
    }

    fun getMockAnnouncements(): List<Announcement> {
        return listOf(
            Announcement(
                id = "1",
                title = "MANTENIMIENTO PROGRAMADO",
                message = "El 20 de mayo estaremos haciendo un mantenimiento para traer más funciones, de 6:00 AM hasta las 4:00 PM.",
                date = "14 de mayo del 2026",
                author = "Administración SiMONROOMS"
            )
        )
    }

    fun getMockReservations(): List<Reservation> {
        return emptyList()
    }

    fun getMockNotifications(): List<NotificationItem> {
        return emptyList()
    }
}
