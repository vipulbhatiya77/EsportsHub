package com.marwadiuniversity.esportshub.ui.fragments

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.firestore.FirebaseFirestore
import com.marwadiuniversity.esportshub.R
import com.marwadiuniversity.esportshub.data.model.PlayerProfile
import com.marwadiuniversity.esportshub.data.model.Tournament
import com.marwadiuniversity.esportshub.data.repository.AuthRepository
import com.marwadiuniversity.esportshub.data.repository.TournamentRepository
import com.marwadiuniversity.esportshub.databinding.DialogJoinTournamentBinding
import com.marwadiuniversity.esportshub.databinding.FragmentTournamentsBinding
import com.marwadiuniversity.esportshub.ui.adapters.TournamentAdapter
import com.marwadiuniversity.esportshub.utils.Constants
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class TournamentsFragment : Fragment() {

    private var _binding: FragmentTournamentsBinding? = null
    private val binding get() = _binding!!

    private val tourneyRepo = TournamentRepository()
    private val authRepo = AuthRepository()
    private val firestore = FirebaseFirestore.getInstance()

    private lateinit var adapter: TournamentAdapter
    private var selectedGameFilter = "All"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTournamentsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupGameChips()

        binding.swipeRefresh.setColorSchemeResources(R.color.orange)
        binding.swipeRefresh.setOnRefreshListener {
            loadTournaments()
        }

        // Seed sample data if database is empty on first run
        CoroutineScope(Dispatchers.IO).launch {
            tourneyRepo.seedSampleTournamentsIfEmpty()
            withContext(Dispatchers.Main) {
                loadTournaments()
            }
        }
    }

    private fun setupRecyclerView() {
        adapter = TournamentAdapter(emptyList()) { tournament ->
            onJoinClicked(tournament)
        }
        binding.rvTournaments.layoutManager = LinearLayoutManager(requireContext())
        binding.rvTournaments.adapter = adapter
    }

    private fun setupGameChips() {
        binding.chipContainer.removeAllViews()
        Constants.GAMES.forEachIndexed { index, game ->
            val chip = TextView(requireContext()).apply {
                text = when (game) {
                    "All" -> "🎮 All"
                    "Valorant" -> "🎯 Valorant"
                    "BGMI" -> "🔫 BGMI"
                    "Free Fire Max" -> "🔥 Free Fire"
                    else -> game
                }
                textSize = 13f
                setPadding(36, 20, 36, 20)
                setTextColor(
                    resources.getColor(
                        if (index == 0) R.color.orange else R.color.text_grey,
                        null
                    )
                )
                setBackgroundResource(
                    if (index == 0) R.drawable.bg_chip_selected else R.drawable.bg_chip
                )

                val params = ViewGroup.MarginLayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
                params.marginEnd = 12
                layoutParams = params

                setOnClickListener {
                    selectedGameFilter = game
                    updateChipSelection(this)
                    loadTournaments()
                }
            }
            binding.chipContainer.addView(chip)
        }
    }

    private fun updateChipSelection(selected: TextView) {
        for (i in 0 until binding.chipContainer.childCount) {
            val child = binding.chipContainer.getChildAt(i) as TextView
            if (child == selected) {
                child.setBackgroundResource(R.drawable.bg_chip_selected)
                child.setTextColor(resources.getColor(R.color.orange, null))
            } else {
                child.setBackgroundResource(R.drawable.bg_chip)
                child.setTextColor(resources.getColor(R.color.text_grey, null))
            }
        }
    }

    private fun loadTournaments() {
        binding.progressBar.visibility = View.VISIBLE
        binding.tvEmptyState.visibility = View.GONE

        CoroutineScope(Dispatchers.IO).launch {
            val result = tourneyRepo.getOpenTournaments(selectedGameFilter)
            withContext(Dispatchers.Main) {
                if (_binding != null) {
                    binding.progressBar.visibility = View.GONE
                    binding.swipeRefresh.isRefreshing = false

                    if (result.isSuccess) {
                        val list = result.getOrNull() ?: emptyList()
                        adapter.updateList(list)

                        if (list.isEmpty()) {
                            binding.tvEmptyState.visibility = View.VISIBLE
                        }
                    } else {
                        Toast.makeText(
                            requireContext(),
                            result.exceptionOrNull()?.message ?: "Failed to load",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    }

    private fun onJoinClicked(tournament: Tournament) {
        val uid = authRepo.getCurrentUserId() ?: return

        // Fetch user's saved Game ID first
        CoroutineScope(Dispatchers.IO).launch {
            var savedGameId = ""
            try {
                val doc = firestore.collection("player_profiles").document(uid).get().await()
                if (doc.exists()) {
                    val profile = doc.toObject(PlayerProfile::class.java)
                    savedGameId = when (tournament.game) {
                        "Valorant" -> profile?.valorantId ?: ""
                        "Free Fire Max" -> profile?.freeFireUid ?: ""
                        else -> profile?.bgmiId ?: ""
                    }
                }
            } catch (_: Exception) {}

            withContext(Dispatchers.Main) {
                if (_binding != null) {
                    showJoinDialog(tournament, savedGameId)
                }
            }
        }
    }

    private fun showJoinDialog(tournament: Tournament, prefilledGameId: String) {
        val dialogBinding = DialogJoinTournamentBinding.inflate(layoutInflater)
        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogBinding.root)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialogBinding.tvDialogTitle.text = "Join ${tournament.title}"
        dialogBinding.tvDialogSubtitle.text = "Game: ${tournament.game} | Entry: ${tournament.entryFee}"

        dialogBinding.tvDialogGameIdLabel.text = when (tournament.game) {
            "Valorant" -> "🎯 Valorant Riot ID *"
            "Free Fire Max" -> "🔥 Free Fire UID *"
            else -> "🔫 BGMI Character ID *"
        }

        if (prefilledGameId.isNotEmpty()) {
            dialogBinding.etDialogGameId.setText(prefilledGameId)
        }

        dialogBinding.btnDialogCancel.setOnClickListener {
            dialog.dismiss()
        }

        dialogBinding.btnDialogConfirm.setOnClickListener {
            val teamName = dialogBinding.etDialogTeamName.text.toString().trim()
            val gameId = dialogBinding.etDialogGameId.text.toString().trim()

            if (teamName.isEmpty()) {
                dialogBinding.etDialogTeamName.error = "Enter team/in-game name"
                return@setOnClickListener
            }

            if (gameId.isEmpty()) {
                dialogBinding.etDialogGameId.error = "Enter your Game ID"
                return@setOnClickListener
            }

            dialog.dismiss()
            processRegistration(tournament, teamName, gameId)
        }

        dialog.show()
    }

    private fun processRegistration(tournament: Tournament, teamName: String, gameId: String) {
        val uid = authRepo.getCurrentUserId() ?: return
        binding.progressBar.visibility = View.VISIBLE

        CoroutineScope(Dispatchers.IO).launch {
            val currentUser = authRepo.getCurrentUserData()
            val playerName = currentUser?.name?.ifEmpty { currentUser.email } ?: "Player"

            val result = tourneyRepo.joinTournament(
                tournament = tournament,
                playerId = uid,
                playerName = playerName,
                teamName = teamName,
                gameIdUsed = gameId
            )

            withContext(Dispatchers.Main) {
                if (_binding != null) {
                    binding.progressBar.visibility = View.GONE
                    if (result.isSuccess) {
                        Toast.makeText(
                            requireContext(),
                            "🎉 Joined successfully! Check 'My Matches' tab.",
                            Toast.LENGTH_LONG
                        ).show()
                        loadTournaments() // Refresh list (updates slot count)
                    } else {
                        Toast.makeText(
                            requireContext(),
                            result.exceptionOrNull()?.message ?: "Join failed",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}