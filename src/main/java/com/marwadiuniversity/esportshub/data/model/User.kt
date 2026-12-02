package com.marwadiuniversity.esportshub.data.model

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val role: String = "player", // Roles: "player", "organizer", "admin", "super_admin"
    val orgName: String = "",    // Used for organizers (e.g., Clan or Org name)
    val isVerified: Boolean = false, // Admin approval status for organizers
    val createdAt: Long = System.currentTimeMillis()
)