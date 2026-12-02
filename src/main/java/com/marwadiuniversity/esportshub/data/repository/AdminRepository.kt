package com.marwadiuniversity.esportshub.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.marwadiuniversity.esportshub.data.model.User
import kotlinx.coroutines.tasks.await

class AdminRepository {

    private val db = FirebaseFirestore.getInstance()
    private val usersRef = db.collection("users")

    // ==================== FETCH PENDING ORGANIZERS ====================
    suspend fun getPendingOrganizers(): Result<List<User>> {
        return try {
            val snapshot = usersRef
                .whereEqualTo("role", "organizer")
                .whereEqualTo("verified", false)
                .get()
                .await()

            val list = snapshot.documents.mapNotNull { doc ->
                doc.toObject(User::class.java)?.copy(uid = doc.id)
            }
            Result.success(list)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ==================== APPROVE ORGANIZER ====================
    suspend fun approveOrganizer(uid: String): Result<Boolean> {
        return try {
            usersRef.document(uid).update("verified", true).await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ==================== FETCH ALL USERS (FOR USER MANAGEMENT) ====================
    suspend fun getAllUsers(): Result<List<User>> {
        return try {
            val snapshot = usersRef.get().await()
            val list = snapshot.documents.mapNotNull { doc ->
                doc.toObject(User::class.java)?.copy(uid = doc.id)
            }.sortedByDescending { it.createdAt }

            Result.success(list)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ==================== TOGGLE BAN / UNBAN USER ====================
    suspend fun toggleBanUser(uid: String, currentBanStatus: Boolean): Result<Boolean> {
        return try {
            val newBanStatus = !currentBanStatus
            usersRef.document(uid).update("isBanned", newBanStatus).await()
            Result.success(newBanStatus)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ==================== PLATFORM STATS ====================
    suspend fun getPlatformStats(): Map<String, Int> {
        return try {
            val usersSnapshot = usersRef.get().await()
            val tournamentsSnapshot = db.collection("tournaments").get().await()
            val registrationsSnapshot = db.collection("registrations").get().await()

            val allUsers = usersSnapshot.documents.mapNotNull { it.toObject(User::class.java) }
            val totalPlayers = allUsers.count { it.role == "player" }
            val totalOrganizers = allUsers.count { it.role == "organizer" }

            mapOf(
                "totalUsers" to allUsers.size,
                "totalPlayers" to totalPlayers,
                "totalOrganizers" to totalOrganizers,
                "totalTournaments" to tournamentsSnapshot.size(),
                "totalRegistrations" to registrationsSnapshot.size()
            )
        } catch (e: Exception) {
            mapOf(
                "totalUsers" to 0,
                "totalPlayers" to 0,
                "totalOrganizers" to 0,
                "totalTournaments" to 0,
                "totalRegistrations" to 0
            )
        }
    }
}