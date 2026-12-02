package com.marwadiuniversity.esportshub.ui.activities

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import com.marwadiuniversity.esportshub.data.model.Tournament
import com.marwadiuniversity.esportshub.data.repository.AuthRepository
import com.marwadiuniversity.esportshub.databinding.ActivityCreateTournamentBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class CreateTournamentActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCreateTournamentBinding
    private val authRepo = AuthRepository()
    private val firestore = FirebaseFirestore.getInstance()

    private val gamesList = arrayOf("BGMI", "Valorant", "Free Fire Max")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateTournamentBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupGameSpinner()

        binding.tvCreateBack.setOnClickListener { finish() }

        binding.btnPublishTournament.setOnClickListener {
            publishTournament()
        }
    }

    private fun setupGameSpinner() {
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            gamesList
        )
        binding.spinnerGame.adapter = adapter
    }

    private fun publishTournament() {
        val title = binding.etCreateTitle.text.toString().trim()
        val selectedGame = binding.spinnerGame.selectedItem.toString()
        val prize = binding.etCreatePrize.text.toString().trim()
        val entryFee = binding.etCreateEntryFee.text.toString().trim()
        val slotsStr = binding.etCreateSlots.text.toString().trim()
        val matchDate = binding.etCreateDate.text.toString().trim()
        val matchTime = binding.etCreateTime.text.toString().trim()
        val rules = binding.etCreateRules.text.toString().trim()

        if (title.isEmpty() || prize.isEmpty() || entryFee.isEmpty() ||
            slotsStr.isEmpty() || matchDate.isEmpty() || matchTime.isEmpty()
        ) {
            Toast.makeText(this, "Please fill in all required fields", Toast.LENGTH_SHORT).show()
            return
        }

        val maxSlots = slotsStr.toIntOrNull() ?: 25
        val uid = authRepo.getCurrentUserId() ?: return

        binding.progressCreate.visibility = View.VISIBLE
        binding.btnPublishTournament.isEnabled = false

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val currentUser = authRepo.getCurrentUserData()
                val orgName = currentUser?.orgName?.ifEmpty {
                    currentUser.name.ifEmpty { "Organizer" }
                } ?: "Organizer"

                val docRef = firestore.collection("tournaments").document()
                val tournament = Tournament(
                    id = docRef.id,
                    title = title,
                    game = selectedGame,
                    organizerId = uid,
                    organizerName = orgName,
                    prizePool = if (prize.startsWith("₹")) prize else "₹$prize",
                    entryFee = entryFee.uppercase(),
                    maxSlots = maxSlots,
                    joinedSlots = 0,
                    matchDate = matchDate,
                    matchTime = matchTime,
                    rules = if (rules.isNotEmpty()) rules else "Standard tournament rules apply.",
                    roomId = "",
                    roomPassword = "",
                    status = "open",
                    createdAt = System.currentTimeMillis()
                )

                docRef.set(tournament).await()

                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@CreateTournamentActivity,
                        "🎉 Tournament Published Successfully!",
                        Toast.LENGTH_LONG
                    ).show()
                    finish()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    binding.progressCreate.visibility = View.GONE
                    binding.btnPublishTournament.isEnabled = true
                    Toast.makeText(
                        this@CreateTournamentActivity,
                        "Failed: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
}