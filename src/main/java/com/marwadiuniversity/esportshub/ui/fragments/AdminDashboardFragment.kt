package com.marwadiuniversity.esportshub.ui.fragments

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.marwadiuniversity.esportshub.R
import com.marwadiuniversity.esportshub.data.model.User
import com.marwadiuniversity.esportshub.data.repository.AdminRepository
import com.marwadiuniversity.esportshub.data.repository.AuthRepository
import com.marwadiuniversity.esportshub.databinding.DialogCreateAdminBinding
import com.marwadiuniversity.esportshub.databinding.FragmentAdminDashboardBinding
import com.marwadiuniversity.esportshub.ui.adapters.PendingOrganizerAdapter
import com.marwadiuniversity.esportshub.ui.adapters.UserAdapter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AdminDashboardFragment : Fragment() {

    private var _binding: FragmentAdminDashboardBinding? = null
    private val binding get() = _binding!!

    private val adminRepo = AdminRepository()
    private val authRepo = AuthRepository()

    private lateinit var pendingAdapter: PendingOrganizerAdapter
    private lateinit var userAdapter: UserAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerViews()
        checkSuperAdminAccess()

        binding.swipeRefreshAdmin.setColorSchemeResources(R.color.orange)
        binding.swipeRefreshAdmin.setOnRefreshListener {
            loadDashboardData()
        }

        binding.btnCreateAdminAccount.setOnClickListener {
            showCreateAdminDialog()
        }

        loadDashboardData()
    }

    private fun setupRecyclerViews() {
        // Pending Organizers
        pendingAdapter = PendingOrganizerAdapter(emptyList()) { organizer ->
            approveOrganizer(organizer.uid)
        }
        binding.rvPendingOrganizers.layoutManager = LinearLayoutManager(requireContext())
        binding.rvPendingOrganizers.adapter = pendingAdapter

        // Users Management
        userAdapter = UserAdapter(emptyList()) { user ->
            toggleBanUser(user)
        }
        binding.rvAllUsers.layoutManager = LinearLayoutManager(requireContext())
        binding.rvAllUsers.adapter = userAdapter
    }

    private fun checkSuperAdminAccess() {
        CoroutineScope(Dispatchers.IO).launch {
            val user = authRepo.getCurrentUserData()
            withContext(Dispatchers.Main) {
                if (_binding != null && user != null) {
                    if (user.role == "super_admin") {
                        binding.tvAdminHeaderTitle.text = "👑 Super Admin Control Panel"
                        binding.btnCreateAdminAccount.visibility = View.VISIBLE
                    } else {
                        binding.tvAdminHeaderTitle.text = "🛡️ Admin Control Panel"
                        binding.btnCreateAdminAccount.visibility = View.GONE
                    }
                }
            }
        }
    }

    private fun loadDashboardData() {
        binding.progressAdminDashboard.visibility = View.VISIBLE

        CoroutineScope(Dispatchers.IO).launch {
            val stats = adminRepo.getPlatformStats()
            val pendingResult = adminRepo.getPendingOrganizers()
            val usersResult = adminRepo.getAllUsers()

            withContext(Dispatchers.Main) {
                if (_binding != null) {
                    binding.progressAdminDashboard.visibility = View.GONE
                    binding.swipeRefreshAdmin.isRefreshing = false

                    // Update Analytics Stats
                    binding.tvStatTotalPlayers.text = (stats["totalPlayers"] ?: 0).toString()
                    binding.tvStatTotalOrganizers.text = (stats["totalOrganizers"] ?: 0).toString()
                    binding.tvStatTotalTournaments.text = (stats["totalTournaments"] ?: 0).toString()
                    binding.tvStatTotalRegistrations.text = (stats["totalRegistrations"] ?: 0).toString()

                    // Update Pending Organizers
                    if (pendingResult.isSuccess) {
                        val pendingList = pendingResult.getOrNull() ?: emptyList()
                        pendingAdapter.updateList(pendingList)
                        binding.tvNoPendingOrganizers.visibility =
                            if (pendingList.isEmpty()) View.VISIBLE else View.GONE
                    }

                    // Update Users List
                    if (usersResult.isSuccess) {
                        val usersList = usersResult.getOrNull() ?: emptyList()
                        userAdapter.updateList(usersList)
                    }
                }
            }
        }
    }

    private fun approveOrganizer(uid: String) {
        binding.progressAdminDashboard.visibility = View.VISIBLE

        CoroutineScope(Dispatchers.IO).launch {
            val result = adminRepo.approveOrganizer(uid)
            withContext(Dispatchers.Main) {
                if (_binding != null) {
                    binding.progressAdminDashboard.visibility = View.GONE
                    if (result.isSuccess) {
                        Toast.makeText(requireContext(), "✓ Organizer Approved!", Toast.LENGTH_SHORT).show()
                        loadDashboardData()
                    } else {
                        Toast.makeText(
                            requireContext(),
                            "Approval failed: ${result.exceptionOrNull()?.message}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    }

    private fun toggleBanUser(user: User) {
        binding.progressAdminDashboard.visibility = View.VISIBLE

        CoroutineScope(Dispatchers.IO).launch {
            val result = adminRepo.toggleBanUser(user.uid, user.isVerified)
            withContext(Dispatchers.Main) {
                if (_binding != null) {
                    binding.progressAdminDashboard.visibility = View.GONE
                    if (result.isSuccess) {
                        val newStatus = result.getOrNull() ?: false
                        val statusText = if (newStatus) "Banned" else "Unbanned"
                        Toast.makeText(requireContext(), "User $statusText!", Toast.LENGTH_SHORT).show()
                        loadDashboardData()
                    }
                }
            }
        }
    }

    private fun showCreateAdminDialog() {
        val dialogBinding = DialogCreateAdminBinding.inflate(layoutInflater)
        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogBinding.root)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialogBinding.btnDialogAdminCancel.setOnClickListener {
            dialog.dismiss()
        }

        dialogBinding.btnDialogAdminCreate.setOnClickListener {
            val name = dialogBinding.etDialogAdminName.text.toString().trim()
            val email = dialogBinding.etDialogAdminEmail.text.toString().trim()
            val pass = dialogBinding.etDialogAdminPass.text.toString().trim()

            if (name.isEmpty() || email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(requireContext(), "Fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (pass.length < 6) {
                Toast.makeText(requireContext(), "Password min 6 characters", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            dialog.dismiss()
            createSecondaryAdmin(name, email, pass)
        }

        dialog.show()
    }

    private fun createSecondaryAdmin(name: String, email: String, pass: String) {
        binding.progressAdminDashboard.visibility = View.VISIBLE

        CoroutineScope(Dispatchers.IO).launch {
            val result = authRepo.signup(email, pass, name, "admin")
            withContext(Dispatchers.Main) {
                if (_binding != null) {
                    binding.progressAdminDashboard.visibility = View.GONE
                    if (result.isSuccess) {
                        Toast.makeText(
                            requireContext(),
                            "👑 Secondary Admin Account Created Successfully!",
                            Toast.LENGTH_LONG
                        ).show()
                        loadDashboardData()
                    } else {
                        Toast.makeText(
                            requireContext(),
                            "Failed: ${result.exceptionOrNull()?.message}",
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