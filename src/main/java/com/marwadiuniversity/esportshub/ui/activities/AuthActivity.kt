package com.marwadiuniversity.esportshub.ui.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.marwadiuniversity.esportshub.data.repository.AuthRepository
import com.marwadiuniversity.esportshub.databinding.ActivityAuthBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AuthActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAuthBinding
    private val authRepo = AuthRepository()

    private var isLoginMode = true
    private var selectedRole = "player" // Default role passed from RoleSelectionActivity

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Receive the selected role from Intent
        selectedRole = intent.getStringExtra("ROLE") ?: "player"
        setupUIForRole()

        // Toggle between Login mode and Signup mode
        binding.tvToggleAuth.setOnClickListener {
            isLoginMode = !isLoginMode
            setupUIForRole()
        }

        // Action button click (Login or Signup)
        binding.btnAuthAction.setOnClickListener {
            if (isLoginMode) {
                loginUser()
            } else {
                signupUser()
            }
        }
    }

    private fun setupUIForRole() {
        // Admins cannot sign up from the app interface
        if (selectedRole == "admin") {
            isLoginMode = true
            binding.tvToggleAuth.visibility = View.GONE
        }

        val roleTitle = selectedRole.replaceFirstChar { it.uppercase() }
        binding.tvRoleHeader.text = if (isLoginMode) "$roleTitle Login" else "$roleTitle Signup"
        binding.btnAuthAction.text = if (isLoginMode) "LOGIN" else "SIGN UP"
        binding.tvToggleAuth.text = if (isLoginMode) "New here? Create Account" else "Already have an account? Login"

        // Visibility of form fields
        if (!isLoginMode) {
            binding.etName.visibility = View.VISIBLE
            if (selectedRole == "organizer") {
                binding.etOrgName.visibility = View.VISIBLE
                binding.etPhone.visibility = View.VISIBLE
            } else {
                binding.etOrgName.visibility = View.GONE
                binding.etPhone.visibility = View.GONE
            }
        } else {
            binding.etName.visibility = View.GONE
            binding.etOrgName.visibility = View.GONE
            binding.etPhone.visibility = View.GONE
        }
    }

    private fun loginUser() {
        val email = binding.etEmail.text.toString().trim()
        val pass = binding.etPassword.text.toString().trim()

        if (email.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
            return
        }

        showLoading(true)

        CoroutineScope(Dispatchers.IO).launch {
            val result = authRepo.login(email, pass)
            withContext(Dispatchers.Main) {
                showLoading(false)
                if (result.isSuccess) {
                    val user = result.getOrNull()
                    val welcomeName = if (!user?.name.isNullOrEmpty()) user?.name else user?.email ?: "User"
                    Toast.makeText(this@AuthActivity, "Welcome, $welcomeName!", Toast.LENGTH_SHORT).show()
                    navigateToMain()
                } else {
                    Toast.makeText(this@AuthActivity, result.exceptionOrNull()?.message ?: "Login failed", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun signupUser() {
        val email = binding.etEmail.text.toString().trim()
        val pass = binding.etPassword.text.toString().trim()
        val name = binding.etName.text.toString().trim()
        val orgName = binding.etOrgName.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()

        if (email.isEmpty() || pass.isEmpty() || name.isEmpty()) {
            Toast.makeText(this, "Please fill in all required fields", Toast.LENGTH_SHORT).show()
            return
        }

        if (pass.length < 6) {
            Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
            return
        }

        showLoading(true)

        CoroutineScope(Dispatchers.IO).launch {
            val result = authRepo.signup(email, pass, name, selectedRole, phone, orgName)
            withContext(Dispatchers.Main) {
                showLoading(false)
                if (result.isSuccess) {
                    Toast.makeText(this@AuthActivity, "Account created successfully!", Toast.LENGTH_SHORT).show()
                    navigateToMain()
                } else {
                    Toast.makeText(this@AuthActivity, result.exceptionOrNull()?.message ?: "Signup failed", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.btnAuthAction.isEnabled = !isLoading
    }

    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}