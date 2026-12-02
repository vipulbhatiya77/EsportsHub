package com.marwadiuniversity.esportshub.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.marwadiuniversity.esportshub.data.model.Registration
import com.marwadiuniversity.esportshub.data.model.Tournament
import kotlinx.coroutines.tasks.await
import java.util.UUID

class TournamentRepository {

    private val db = FirebaseFirestore.getInstance()
    private val tournamentsRef = db.collection("tournaments")
    private val registrationsRef = db.collection("registrations")

    // ==================== FETCH OPEN TOURNAMENTS ====================
    suspend fun getOpenTournaments(gameFilter: String = "All"): Result<List<Tournament>> {
        return try {
            val snapshot = tournamentsRef
                .whereEqualTo("status", "open")
                .get()
                .await()

            var list = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Tournament::class.java)?.copy(id = doc.id)
            }

            if (gameFilter != "All") {
                list = list.filter { it.game.equals(gameFilter, ignoreCase = true) }
            }

            // Newest first
            list = list.sortedByDescending { it.createdAt }
            Result.success(list)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ==================== JOIN TOURNAMENT ====================
    suspend fun joinTournament(
        tournament: Tournament,
        playerId: String,
        playerName: String,
        teamName: String,
        gameIdUsed: String
    ): Result<String> {
        return try {
            // Already joined check
            val existing = registrationsRef
                .whereEqualTo("tournamentId", tournament.id)
                .whereEqualTo("playerId", playerId)
                .get()
                .await()

            if (!existing.isEmpty) {
                return Result.failure(Exception("You already joined this tournament!"))
            }

            // Slots full check
            if (tournament.joinedSlots >= tournament.maxSlots) {
                return Result.failure(Exception("Tournament is full!"))
            }

            val regId = UUID.randomUUID().toString()
            val registration = Registration(
                id = regId,
                tournamentId = tournament.id,
                tournamentTitle = tournament.title,
                game = tournament.game,
                playerId = playerId,
                playerName = playerName,
                teamName = teamName,
                gameIdUsed = gameIdUsed,
                paymentStatus = "paid", // MOCK PAYMENT for MVP
                status = "approved",    // Auto-approve for MVP
                roomId = tournament.roomId,
                roomPassword = tournament.roomPassword,
                matchDate = tournament.matchDate,
                matchTime = tournament.matchTime
            )

            // Save registration
            registrationsRef.document(regId).set(registration).await()

            // Increase joinedSlots
            tournamentsRef.document(tournament.id)
                .update("joinedSlots", tournament.joinedSlots + 1)
                .await()

            Result.success(regId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ==================== MY MATCHES ====================
    suspend fun getMyRegistrations(playerId: String): Result<List<Registration>> {
        return try {
            val snapshot = registrationsRef
                .whereEqualTo("playerId", playerId)
                .get()
                .await()

            val list = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Registration::class.java)?.copy(id = doc.id)
            }.sortedByDescending { it.registeredAt }

            Result.success(list)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ==================== SEED SAMPLE TOURNAMENTS (MVP) ====================
    // Call once if tournaments collection is empty
    suspend fun seedSampleTournamentsIfEmpty() {
        try {
            val existing = tournamentsRef.limit(1).get().await()
            if (!existing.isEmpty) return // Already has data

            val samples = listOf(
                Tournament(
                    title = "BGMI Weekend Showdown",
                    game = "BGMI",
                    organizerName = "EsportsHub Official",
                    prizePool = "₹5,000",
                    entryFee = "FREE",
                    maxSlots = 25,
                    joinedSlots = 8,
                    matchDate = "Sunday",
                    matchTime = "8:00 PM",
                    rules = "Squad only. No emulators. No teaming. Screenshot required.",
                    status = "open"
                ),
                Tournament(
                    title = "Valorant Rookie Cup",
                    game = "Valorant",
                    organizerName = "EsportsHub Official",
                    prizePool = "₹3,000",
                    entryFee = "FREE",
                    maxSlots = 16,
                    joinedSlots = 5,
                    matchDate = "Saturday",
                    matchTime = "7:00 PM",
                    rules = "5v5. No smurfs. Bind/Haven/Ascent pool.",
                    status = "open"
                ),
                Tournament(
                    title = "Free Fire Max Clash",
                    game = "Free Fire Max",
                    organizerName = "EsportsHub Official",
                    prizePool = "₹2,000",
                    entryFee = "FREE",
                    maxSlots = 48,
                    joinedSlots = 20,
                    matchDate = "Friday",
                    matchTime = "9:00 PM",
                    rules = "CS Ranked. No hacks. Room ID shared 15 min before match.",
                    status = "open"
                ),
                Tournament(
                    title = "BGMI Daily Scrims",
                    game = "BGMI",
                    organizerName = "ProEvents India",
                    prizePool = "₹1,000",
                    entryFee = "₹50",
                    maxSlots = 20,
                    joinedSlots = 12,
                    matchDate = "Today",
                    matchTime = "10:00 PM",
                    rules = "TPP Squad. Erangel. No iPad.",
                    status = "open"
                )
            )

            for (t in samples) {
                val docRef = tournamentsRef.document()
                docRef.set(t.copy(id = docRef.id)).await()
            }
        } catch (_: Exception) {
            // Ignore seed errors
        }
    }
}