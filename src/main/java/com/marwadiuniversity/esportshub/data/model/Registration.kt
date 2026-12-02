package com.marwadiuniversity.esportshub.data.model

data class Registration(
    val id: String = "",
    val tournamentId: String = "",
    val tournamentTitle: String = "",
    val game: String = "",
    val playerId: String = "",
    val playerName: String = "",
    val teamName: String = "",
    val gameIdUsed: String = "", // BGMI ID / Riot ID / FF UID used for this join
    val paymentStatus: String = "paid", // mock payment for MVP
    val status: String = "pending", // pending, approved, rejected
    val roomId: String = "",
    val roomPassword: String = "",
    val matchDate: String = "",
    val matchTime: String = "",
    val registeredAt: Long = System.currentTimeMillis()
)