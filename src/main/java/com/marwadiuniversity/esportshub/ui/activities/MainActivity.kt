package com.marwadiuniversity.esportshub.ui.activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.marwadiuniversity.esportshub.R
import com.marwadiuniversity.esportshub.data.repository.AuthRepository
import com.marwadiuniversity.esportshub.databinding.ActivityMainBinding
import com.marwadiuniversity.esportshub.ui.fragments.AdminDashboardFragment
import com.marwadiuniversity.esportshub.ui.fragments.HomeFragment
import com.marwadiuniversity.esportshub.ui.fragments.MyMatchesFragment
import com.marwadiuniversity.esportshub.ui.fragments.OrganizerEventsFragment
import com.marwadiuniversity.esportshub.ui.fragments.ProfileFragment
import com.marwadiuniversity.esportshub.ui.fragments.TournamentsFragment
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val authRepo = AuthRepository()
    private var userRole = "player"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        fetchRoleAndSetupNav(savedInstanceState)
    }

    private fun fetchRoleAndSetupNav(savedInstanceState: Bundle?) {
        CoroutineScope(Dispatchers.IO).launch {
            val user = authRepo.getCurrentUserData()
            userRole = user?.role ?: "player"

            withContext(Dispatchers.Main) {
                // Update bottom menu tab 2 title based on role
                val competeMenu = binding.bottomNavigation.menu.findItem(R.id.nav_tournaments)
                when (userRole) {
                    "admin", "super_admin" -> competeMenu?.title = "Admin Panel"
                    "organizer" -> competeMenu?.title = "My Events"
                    else -> competeMenu?.title = "Compete"
                }

                // Load Home Fragment initially
                if (savedInstanceState == null) {
                    loadFragment(HomeFragment())
                }

                setupNavigation()
            }
        }
    }

    private fun setupNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_home -> {
                    loadFragment(HomeFragment())
                    true
                }
                R.id.nav_tournaments -> {
                    when (userRole) {
                        "admin", "super_admin" -> loadFragment(AdminDashboardFragment())
                        "organizer" -> loadFragment(OrganizerEventsFragment())
                        else -> loadFragment(TournamentsFragment())
                    }
                    true
                }
                R.id.nav_my_matches -> {
                    loadFragment(MyMatchesFragment())
                    true
                }
                R.id.nav_profile -> {
                    loadFragment(ProfileFragment())
                    true
                }
                else -> false
            }
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
}