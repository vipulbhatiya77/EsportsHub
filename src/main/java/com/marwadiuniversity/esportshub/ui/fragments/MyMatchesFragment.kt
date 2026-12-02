package com.marwadiuniversity.esportshub.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.marwadiuniversity.esportshub.R
import com.marwadiuniversity.esportshub.data.repository.AuthRepository
import com.marwadiuniversity.esportshub.data.repository.TournamentRepository
import com.marwadiuniversity.esportshub.databinding.FragmentMyMatchesBinding
import com.marwadiuniversity.esportshub.ui.adapters.MyMatchesAdapter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MyMatchesFragment : Fragment() {

    private var _binding: FragmentMyMatchesBinding? = null
    private val binding get() = _binding!!

    private val tourneyRepo = TournamentRepository()
    private val authRepo = AuthRepository()
    private lateinit var adapter: MyMatchesAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMyMatchesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()

        binding.swipeRefreshMyMatches.setColorSchemeResources(R.color.orange)
        binding.swipeRefreshMyMatches.setOnRefreshListener {
            loadMyMatches()
        }

        loadMyMatches()
    }

    private fun setupRecyclerView() {
        adapter = MyMatchesAdapter(emptyList())
        binding.rvMyMatches.layoutManager = LinearLayoutManager(requireContext())
        binding.rvMyMatches.adapter = adapter
    }

    private fun loadMyMatches() {
        val uid = authRepo.getCurrentUserId() ?: return

        binding.progressMyMatches.visibility = View.VISIBLE
        binding.layoutEmptyMatches.visibility = View.GONE

        CoroutineScope(Dispatchers.IO).launch {
            val result = tourneyRepo.getMyRegistrations(uid)
            withContext(Dispatchers.Main) {
                if (_binding != null) {
                    binding.progressMyMatches.visibility = View.GONE
                    binding.swipeRefreshMyMatches.isRefreshing = false

                    if (result.isSuccess) {
                        val list = result.getOrNull() ?: emptyList()
                        adapter.updateList(list)

                        if (list.isEmpty()) {
                            binding.layoutEmptyMatches.visibility = View.VISIBLE
                        }
                    } else {
                        Toast.makeText(
                            requireContext(),
                            result.exceptionOrNull()?.message ?: "Failed to load matches",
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