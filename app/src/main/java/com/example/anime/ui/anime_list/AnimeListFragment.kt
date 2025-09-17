package com.example.anime.ui.anime_list

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.anime.databinding.FragmentAnimeListBinding

import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class AnimeListFragment : Fragment() {
    
    private var _binding: FragmentAnimeListBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: AnimeListViewModel by viewModels()
    private lateinit var animeAdapter: AnimeAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAnimeListBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupRecyclerView()
        setupClickListeners()
        observeViewModel()
    }
    
    private fun setupRecyclerView() {
        animeAdapter = AnimeAdapter { anime ->
            val action = AnimeListFragmentDirections.actionAnimeListToAnimeDetail(anime.malId)
            findNavController().navigate(action)
        }
        
        binding.animeRecyclerView.apply {
            adapter = animeAdapter
            layoutManager = LinearLayoutManager(context)
        }
        
        binding.animeRecyclerView.addOnScrollListener(object : androidx.recyclerview.widget.RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: androidx.recyclerview.widget.RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                
                val layoutManager = recyclerView.layoutManager as LinearLayoutManager
                val totalItemCount = layoutManager.itemCount
                val lastVisibleItem = layoutManager.findLastVisibleItemPosition()
                
                if (lastVisibleItem >= totalItemCount - 5 && viewModel.uiState.value.hasNextPage) {
                    viewModel.loadAnime()
                }
            }
        })
    }
    
    private fun setupClickListeners() {
        _binding?.refreshFab?.setOnClickListener {
            viewModel.refresh()
        }
    }
    
    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.uiState.collect { uiState ->
                _binding?.let { binding ->
                    binding.loadingProgressBar.visibility = if (uiState.isLoading) View.VISIBLE else View.GONE
                    
                    if (uiState.error != null) {
                        binding.errorText.visibility = View.VISIBLE
                        binding.errorText.text = uiState.error
                    } else {
                        binding.errorText.visibility = View.GONE
                    }
                    
                    animeAdapter.submitList(uiState.animeList)
                    
                    // Show offline indicator if in offline mode
                    if (uiState.isOffline && uiState.animeList.isNotEmpty()) {
                        binding.errorText.visibility = View.VISIBLE
                        binding.errorText.text = "Showing cached data (Offline mode)"
                        binding.errorText.setTextColor(requireContext().getColor(android.R.color.holo_blue_dark))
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
