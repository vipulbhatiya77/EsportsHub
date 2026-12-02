package com.marwadiuniversity.esportshub.ui.activities

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.marwadiuniversity.esportshub.data.repository.AuthRepository
import com.marwadiuniversity.esportshub.databinding.ActivitySplashBinding

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding
    private val authRepo = AuthRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Delay 1.5 seconds, then check login session
        Handler(Looper.getMainLooper()).postDelayed({
            if (authRepo.isUserLoggedIn()) {
                // User already logged in -> Go directly to Dashboard
                startActivity(Intent(this, MainActivity::class.java))
            } else {
                // Not logged in -> Go to Role Selection Screen
                startActivity(Intent(this, RoleSelectionActivity::class.java))
            }
            finish()
        }, 1500)
    }
}