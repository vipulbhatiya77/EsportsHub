package com.marwadiuniversity.esportshub.ui.fragments

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.firestore.FirebaseFirestore
import com.marwadiuniversity.esportshub.R
import com.marwadiuniversity.esportshub.data.model.Tournament
import com.marwadiuniversity.esportshub.data.repository.AuthRepository
import com.marwadiuniversity.esportshub.databinding.DialogUpdateRoomBinding
import com.marwadiuniversity.esportshub.databinding.FragmentOrganizerEventsBinding
import com.marwadiuniversity.esportshub.ui.activities.CreateTournamentActivity
import com.marwadiuniversity.esportshub.ui.adapters.OrganizerEventAdapter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class OrganizerEventsFragment : Fragment() {

    private var _binding: FragmentOrganizerEventsBinding? = null
    private val binding get() = _binding!!

    private val authRepo = AuthRepository()
    private val firestore = FirebaseFirestore.getInstance()
    private lateinit var adapter: OrganizerEventAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOrganizerEventsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        checkVerificationBanner()

        binding.swipeRefreshOrg.setColorSchemeResources(R.color.orange)
        binding.swipeRefreshOrg.setOnRefreshListener {
            loadHostedEvents()
        }

        binding.btnHostNewEvent.setOnClickListener {
            startActivity(Intent(requireContext(), CreateTournamentActivity::class.java))
        }

        loadHostedEvents()
    }

    override fun onResume() {
        super.onResume()
        loadHostedEvents()
    }

    private fun setupRecyclerView() {
        adapter = OrganizerEventAdapter(emptyList()) { tournament ->
            showUpdateRoomDialog(tournament)
        }
        binding.rvOrgEvents.layoutManager = LinearLayoutManager(requireContext())
        binding.rvOrgEvents.adapter = adapter
    }

    private fun checkVerificationBanner() {
        CoroutineScope(Dispatchers.IO).launch {
            val user = authRepo.getCurrentUserData()
            withContext(Dispatchers.Main) {
                if (_binding != null && user != null) {
                    if (user.role == "organizer" && !user.isVerified) {
                        binding.layoutUnverifiedBanner.visibility = View.VISIBLE
                    } else {
                        binding.layoutUnverifiedBanner.visibility = View.GONE
                    }
                }
            }
        }
    }

    private fun loadHostedEvents() {
        val uid = authRepo.getCurrentUserId() ?: return

        binding.progressOrgEvents.visibility = View.VISIBLE
        binding.layoutEmptyOrgEvents.visibility = View.GONE

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val currentUser = authRepo.getCurrentUserData()
                val isAdmin = currentUser?.role == "admin" || currentUser?.role == "super_admin"

                // Admins see ALL tournaments; Organizers see only THEIR tournaments
                val query = if (isAdmin) {
                    firestore.collection("tournaments")
                } else {
                    firestore.collection("tournaments").whereEqualTo("organizerId", uid)
                }

                val snapshot = query.get().await()
                val list = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(Tournament::class.java)?.copy(id = doc.id)
                }.sortedByDescending { it.createdAt }

                withContext(Dispatchers.Main) {
                    if (_binding != null) {
                        binding.progressOrgEvents.visibility = View.GONE
                        binding.swipeRefreshOrg.isRefreshing = false
                        adapter.updateList(list)

                        if (list.isEmpty()) {
                            binding.layoutEmptyOrgEvents.visibility = View.VISIBLE
                        }
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    if (_binding != null) {
                        binding.progressOrgEvents.visibility = View.GONE
                        binding.swipeRefreshOrg.isRefreshing = false
                        Toast.makeText(
                            requireContext(),
                            "Failed to load events: ${e.message}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    }

    private fun showUpdateRoomDialog(tournament: Tournament) {
        val dialogBinding = DialogUpdateRoomBinding.inflate(layoutInflater)
        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogBinding.root)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialogBinding.tvDialogRoomTitle.text = "🔑 ${tournament.title}"
        dialogBinding.etDialogRoomId.setText(tournament.roomId)
        dialogBinding.etDialogRoomPass.setText(tournament.roomPassword)

        dialogBinding.btnDialogRoomCancel.setOnClickListener {
            dialog.dismiss()
        }

        dialogBinding.btnDialogRoomPublish.setOnClickListener {
            val roomId = dialogBinding.etDialogRoomId.text.toString().trim()
            val roomPass = dialogBinding.etDialogRoomPass.text.toString().trim()

            if (roomId.isEmpty() || roomPass.isEmpty()) {
                Toast.makeText(requireContext(), "Enter Room ID & Password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            dialog.dismiss()
            updateRoomDetailsInFirestore(tournament.id, roomId, roomPass)
        }

        dialog.show()
    }

    private fun updateRoomDetailsInFirestore(tournamentId: String, roomId: String, roomPass: String) {
        binding.progressOrgEvents.visibility = View.VISIBLE

        CoroutineScope(Dispatchers.IO).launch {
            try {
                // 1. Update Tournament document
                firestore.collection("tournaments").document(tournamentId)
                    .update(
                        mapOf(
                            "roomId" to roomId,
                            "roomPassword" to roomPass
                        )
                    ).await()

                // 2. Update all registrations for this tournament
                val regSnapshot = firestore.collection("registrations")
                    .whereEqualTo("tournamentId", tournamentId)
                    .get()
                    .await()

                for (doc in regSnapshot.documents) {
                    firestore.collection("registrations").document(doc.id)
                        .update(
                            mapOf(
                                "roomId" to roomId,
                                "roomPassword" to roomPass
                            )
                        ).await()
                }

                withContext(Dispatchers.Main) {
                    if (_binding != null) {
                        binding.progressOrgEvents.visibility = View.GONE
                        Toast.makeText(
                            requireContext(),
                            "🎉 Room ID & Password Published to Players!",
                            Toast.LENGTH_LONG
                        ).show()
                        loadHostedEvents()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    if (_binding != null) {
                        binding.progressOrgEvents.visibility = View.GONE
                        Toast.makeText(
                            requireContext(),
                            "Failed to update room: ${e.message}",
                            Toast.LENGTH_SHORT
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