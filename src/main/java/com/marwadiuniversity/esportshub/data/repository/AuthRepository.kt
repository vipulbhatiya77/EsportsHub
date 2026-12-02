package com.marwadiuniversity.esportshub.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.marwadiuniversity.esportshub.data.model.User
import kotlinx.coroutines.tasks.await

class AuthRepository {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
        private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()

            // 👑 HARDCODED SUPER ADMIN EMAIL
            private val SUPER_ADMIN_EMAIL = "vipulbhatiya72@gmail.com"

            // Get current logged-in user's UID (null if not logged in)
            fun getCurrentUserId(): String? = auth.currentUser?.uid

            // Check if user is currently logged in
            fun isUserLoggedIn(): Boolean = auth.currentUser != null

            // Log Out
            fun logout() {
                auth.signOut()
            }

            // ==================== LOGIN ====================
            suspend fun login(email: String, pass: String): Result<User> {
                return try {
                    val authResult = auth.signInWithEmailAndPassword(email, pass).await()
                    val uid = authResult.user?.uid ?: throw Exception("Authentication failed")

                    // Fetch user profile document from Firestore
                    val snapshot = firestore.collection("users").document(uid).get().await()

                    if (snapshot.exists()) {
                        val user = snapshot.toObject(User::class.java)!!
                        Result.success(user)
                    } else {
                        // If user authenticated in Auth but document missing in Firestore
                        val fallbackUser = User(
                            uid = uid,
                            email = email,
                            role = if (email.equals(SUPER_ADMIN_EMAIL, ignoreCase = true)) "super_admin" else "player",
                                                isVerified = true
                        )
                        firestore.collection("users").document(uid).set(fallbackUser).await()
                        Result.success(fallbackUser)
                    }
                } catch (e: Exception) {
                    Result.failure(e)
                }
            }

            // ==================== SIGN UP ====================
            suspend fun signup(
                email: String,
                pass: String,
                name: String,
                requestedRole: String,
                phone: String = "",
                orgName: String = ""
            ): Result<User> {
                return try {
                    val authResult = auth.createUserWithEmailAndPassword(email, pass).await()
                    val uid = authResult.user?.uid ?: throw Exception("Registration failed")

                    // Determine final role:
                    // 1. If email matches Super Admin email -> Assign "super_admin"
                    // 2. Otherwise use requested role ("player" or "organizer")
                    val finalRole = if (email.equals(SUPER_ADMIN_EMAIL, ignoreCase = true)) {
                        "super_admin"
                    } else {
                        requestedRole
                    }

                    // Players and Super Admins are verified immediately.
                    // Organizers require Admin approval later.
                    val isVerified = finalRole == "player" || finalRole == "super_admin"

                    val newUser = User(
                        uid = uid,
                        name = name,
                        email = email,
                        phone = phone,
                        role = finalRole,
                        orgName = orgName,
                        isVerified = isVerified,
                        createdAt = System.currentTimeMillis()
                    )

                    // Save User object to Firestore "users" collection
                    firestore.collection("users").document(uid).set(newUser).await()

                    // Send email verification link
                    auth.currentUser?.sendEmailVerification()

                    Result.success(newUser)
                } catch (e: Exception) {
                    Result.failure(e)
                }
            }

            // Fetch user details for current session
            suspend fun getCurrentUserData(): User? {
                val uid = getCurrentUserId() ?: return null
                return try {
                    val snapshot = firestore.collection("users").document(uid).get().await()
                    snapshot.toObject(User::class.java)
                } catch (e: Exception) {
                    null
                }
            }
}
