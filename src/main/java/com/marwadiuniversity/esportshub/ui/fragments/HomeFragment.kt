package com.marwadiuniversity.esportshub.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.marwadiuniversity.esportshub.R
import com.marwadiuniversity.esportshub.data.repository.AuthRepository
import com.marwadiuniversity.esportshub.databinding.FragmentHomeBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val authRepo = AuthRepository()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        loadUserGreeting()

        binding.swipeRefreshHome.setColorSchemeResources(R.color.acid_lime)
        binding.swipeRefreshHome.setOnRefreshListener {
            loadUserGreeting()
            binding.swipeRefreshHome.isRefreshing = false
            Toast.makeText(requireContext(), "Home Refreshed!", Toast.LENGTH_SHORT).show()
        }

        // Feature Banner Explore Click -> Switches to Tournaments Tab
        binding.btnFeaturedExplore.setOnClickListener {
            navigateToTab(R.id.nav_tournaments)
        }

        // Quick Category Clicks -> Switch to Tournaments Tab
        binding.cardCategoryBgmi.setOnClickListener {
            navigateToTab(R.id.nav_tournaments)
        }
        binding.cardCategoryValo.setOnClickListener {
            navigateToTab(R.id.nav_tournaments)
        }
        binding.cardCategoryFf.setOnClickListener {
            navigateToTab(R.id.nav_tournaments)
        }
    }

    private fun loadUserGreeting() {
        CoroutineScope(Dispatchers.IO).launch {
            val user = authRepo.getCurrentUserData()
            withContext(Dispatchers.Main) {
                if (_binding != null) {
                    val name = if (user?.name?.isNotEmpty() == true) {
                        user.name
                    } else if (user?.email?.isNotEmpty() == true) {
                        user.email.substringBefore("@")
                    } else {
                        "OPERATOR"
                    }
                    binding.tvHomeGreeting.text = "WELCOME, ${name.uppercase()}"
                }
            }
        }
    }

    private fun navigateToTab(tabMenuId: Int) {
        val bottomNav = requireActivity().findViewById<BottomNavigationView>(R.id.bottomNavigation)
        bottomNav?.selectedItemId = tabMenuId
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}