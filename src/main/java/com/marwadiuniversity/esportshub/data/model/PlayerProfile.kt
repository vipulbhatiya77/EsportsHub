package com.marwadiuniversity.esportshub.data.model

data class PlayerProfile(
    val uid: String = "",
    // Which games the player plays
    val playsBgmi: Boolean = false,
    val playsValorant: Boolean = false,
    val playsFreeFire: Boolean = false,
    // Game IDs (only filled if they play that game)
    val bgmiId: String = "",
    val valorantId: String = "",
    val freeFireUid: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)