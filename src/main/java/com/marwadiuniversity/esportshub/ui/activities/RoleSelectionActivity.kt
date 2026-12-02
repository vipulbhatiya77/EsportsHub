package com.marwadiuniversity.esportshub.ui.activities

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.marwadiuniversity.esportshub.databinding.ActivityRoleSelectionBinding

class RoleSelectionActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRoleSelectionBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRoleSelectionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Player option
        binding.btnRolePlayer.setOnClickListener {
            openAuthScreen("player")
        }

        // Organizer option
        binding.btnRoleOrganizer.setOnClickListener {
            openAuthScreen("organizer")
        }

        // Admin option
        binding.btnRoleAdmin.setOnClickListener {
            openAuthScreen("admin")
        }
    }

    private fun openAuthScreen(selectedRole: String) {
        val intent = Intent(this, AuthActivity::class.java)
        intent.putExtra("ROLE", selectedRole)
        startActivity(intent)
    }
}