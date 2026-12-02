package com.marwadiuniversity.esportshub.data.model

data class Tournament(
    val id: String = "",
    val title: String = "",
    val game: String = "BGMI", // "BGMI", "Valorant", "Free Fire Max"
    val organizerId: String = "",
    val organizerName: String = "",
    val prizePool: String = "₹0",
    val entryFee: String = "FREE",
    val maxSlots: Int = 25,
    val joinedSlots: Int = 0,
    val matchDate: String = "",
    val matchTime: String = "",
    val rules: String = "No hackers. Screenshot required at match end.",
    val roomId: String = "",
    val roomPassword: String = "",
    val status: String = "open", // "open", "full", "live", "completed"
    val createdAt: Long = System.currentTimeMillis()
)