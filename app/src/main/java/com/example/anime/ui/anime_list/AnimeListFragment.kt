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
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class AnimeListFragment : Fragment() {
    
    private var _binding: FragmentAnimeListBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: AnimeListViewModel by viewModels()
    private lateinit var animeAdapter: AnimeAdapter
    private var hasShownCachedDataSnackbar = false
    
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
                    
                    // Handle no network and no cached data case
                    if (uiState.error != null && uiState.error.contains("No internet connection and no cached data available")) {
                        binding.noNetworkImage.visibility = View.VISIBLE
                        binding.animeRecyclerView.visibility = View.GONE
                        
                        // Show snackbar
                        Snackbar.make(binding.root, "No network connection", Snackbar.LENGTH_LONG).show()
                    } else if (uiState.error != null) {
                        // Other errors - show snackbar
                        binding.noNetworkImage.visibility = View.GONE
                        binding.animeRecyclerView.visibility = View.VISIBLE
                        Snackbar.make(binding.root, uiState.error, Snackbar.LENGTH_LONG).show()
                    } else {
                        // No error
                        binding.noNetworkImage.visibility = View.GONE
                        binding.animeRecyclerView.visibility = View.VISIBLE
                    }
                    
                    animeAdapter.submitList(uiState.animeList)
                    
                    // Show offline indicator if in offline mode with cached data
                    if (uiState.isOffline && uiState.animeList.isNotEmpty()) {
                        binding.noNetworkImage.visibility = View.GONE
                        binding.animeRecyclerView.visibility = View.VISIBLE
                        
                        // Show snackbar for cached data only once when transitioning to offline mode
                        if (!hasShownCachedDataSnackbar) {
                            Snackbar.make(binding.root, "Showing cached data", Snackbar.LENGTH_SHORT).show()
                            hasShownCachedDataSnackbar = true
                        }
                    } else if (!uiState.isOffline) {
                        // Reset flag when back online
                        hasShownCachedDataSnackbar = false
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
