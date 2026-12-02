package com.marwadiuniversity.esportshub.ui.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.firebase.firestore.FirebaseFirestore
import com.marwadiuniversity.esportshub.data.model.PlayerProfile
import com.marwadiuniversity.esportshub.data.repository.AuthRepository
import com.marwadiuniversity.esportshub.databinding.FragmentProfileBinding
import com.marwadiuniversity.esportshub.ui.activities.RoleSelectionActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val authRepo = AuthRepository()
    private val firestore = FirebaseFirestore.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        loadUserData()
        loadGameProfile()
        setupGameCheckboxes()

        binding.btnSaveGameIds.setOnClickListener { saveProfile() }

        binding.btnProfileLogout.setOnClickListener {
            authRepo.logout()
            val intent = Intent(requireContext(), RoleSelectionActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }

    private fun setupGameCheckboxes() {
        binding.cbBgmi.setOnCheckedChangeListener { _, isChecked ->
            binding.layoutBgmiId.visibility = if (isChecked) View.VISIBLE else View.GONE
            updateIdsHeader()
        }
        binding.cbValorant.setOnCheckedChangeListener { _, isChecked ->
            binding.layoutValoId.visibility = if (isChecked) View.VISIBLE else View.GONE
            updateIdsHeader()
        }
        binding.cbFreeFire.setOnCheckedChangeListener { _, isChecked ->
            binding.layoutFfId.visibility = if (isChecked) View.VISIBLE else View.GONE
            updateIdsHeader()
        }
    }

    private fun updateIdsHeader() {
        val anySelected = binding.cbBgmi.isChecked ||
                binding.cbValorant.isChecked ||
                binding.cbFreeFire.isChecked
        binding.tvIdsHeader.visibility = if (anySelected) View.VISIBLE else View.GONE
    }

    private fun loadUserData() {
        CoroutineScope(Dispatchers.IO).launch {
            val user = authRepo.getCurrentUserData()
            withContext(Dispatchers.Main) {
                if (_binding != null && user != null) {
                    binding.tvProfileName.text = if (user.name.isNotEmpty()) user.name else "Gamer"
                    binding.tvProfileEmail.text = user.email
                    binding.tvRoleBadge.text = user.role.uppercase()
                }
            }
        }
    }

    private fun loadGameProfile() {
        val uid = authRepo.getCurrentUserId() ?: return

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val doc = firestore.collection("player_profiles").document(uid).get().await()
                if (doc.exists()) {
                    val profile = doc.toObject(PlayerProfile::class.java)
                    withContext(Dispatchers.Main) {
                        if (_binding != null && profile != null) {
                            binding.cbBgmi.isChecked = profile.playsBgmi
                            binding.cbValorant.isChecked = profile.playsValorant
                            binding.cbFreeFire.isChecked = profile.playsFreeFire

                            binding.etBgmiId.setText(profile.bgmiId)
                            binding.etValoId.setText(profile.valorantId)
                            binding.etFfUid.setText(profile.freeFireUid)

                            binding.layoutBgmiId.visibility = if (profile.playsBgmi) View.VISIBLE else View.GONE
                            binding.layoutValoId.visibility = if (profile.playsValorant) View.VISIBLE else View.GONE
                            binding.layoutFfId.visibility = if (profile.playsFreeFire) View.VISIBLE else View.GONE
                            updateIdsHeader()
                        }
                    }
                }
            } catch (_: Exception) {
                // First time user
            }
        }
    }

    private fun saveProfile() {
        val uid = authRepo.getCurrentUserId() ?: return

        val playsBgmi = binding.cbBgmi.isChecked
        val playsValo = binding.cbValorant.isChecked
        val playsFf = binding.cbFreeFire.isChecked

        if (!playsBgmi && !playsValo && !playsFf) {
            Toast.makeText(requireContext(), "Select at least one game!", Toast.LENGTH_SHORT).show()
            return
        }

        val bgmiId = binding.etBgmiId.text.toString().trim()
        val valoId = binding.etValoId.text.toString().trim()
        val ffUid = binding.etFfUid.text.toString().trim()

        if (playsBgmi && bgmiId.isEmpty()) {
            Toast.makeText(requireContext(), "Enter your BGMI Character ID", Toast.LENGTH_SHORT).show()
            return
        }
        if (playsValo && valoId.isEmpty()) {
            Toast.makeText(requireContext(), "Enter your Valorant Riot ID", Toast.LENGTH_SHORT).show()
            return
        }
        if (playsFf && ffUid.isEmpty()) {
            Toast.makeText(requireContext(), "Enter your Free Fire UID", Toast.LENGTH_SHORT).show()
            return
        }

        binding.profileProgressBar.visibility = View.VISIBLE
        binding.btnSaveGameIds.isEnabled = false

        val profile = PlayerProfile(
            uid = uid,
            playsBgmi = playsBgmi,
            playsValorant = playsValo,
            playsFreeFire = playsFf,
            bgmiId = if (playsBgmi) bgmiId else "",
            valorantId = if (playsValo) valoId else "",
            freeFireUid = if (playsFf) ffUid else "",
            updatedAt = System.currentTimeMillis()
        )

        CoroutineScope(Dispatchers.IO).launch {
            try {
                firestore.collection("player_profiles").document(uid).set(profile).await()
                withContext(Dispatchers.Main) {
                    if (_binding != null) {
                        binding.profileProgressBar.visibility = View.GONE
                        binding.btnSaveGameIds.isEnabled = true
                        Toast.makeText(requireContext(), "Profile Saved! 🎮", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    if (_binding != null) {
                        binding.profileProgressBar.visibility = View.GONE
                        binding.btnSaveGameIds.isEnabled = true
                        Toast.makeText(requireContext(), "Failed: ${e.message}", Toast.LENGTH_LONG).show()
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