package com.example.anime.ui.anime_detail

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.anime.databinding.FragmentAnimeDetailBinding
import com.example.anime.utils.NetworkUtils
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class AnimeDetailFragment : Fragment() {
    
    private var _binding: FragmentAnimeDetailBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: AnimeDetailViewModel by viewModels()
    private var currentTrailerUrl: String? = null
    private var cachedSnackbar = false
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAnimeDetailBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val animeId = arguments?.getInt("animeId") ?: return
        
        _binding?.let { binding ->
            binding.videoWebView.visibility = View.GONE
            binding.videoThumbnail.visibility = View.GONE
            binding.playButton.visibility = View.GONE
            binding.videoPosterImage.visibility = View.GONE
        }
        
        setupWebView()
        setupPlayButton()
        observeViewModel()
        viewModel.loadAnimeDetail(animeId)
    }
    
    private fun setupWebView() {
        _binding?.videoWebView?.let { webView ->
            webView.settings.javaScriptEnabled = true
            webView.settings.mediaPlaybackRequiresUserGesture = false
            webView.settings.domStorageEnabled = true
            webView.settings.allowFileAccess = true
            webView.settings.allowContentAccess = true
            
            webView.webChromeClient = WebChromeClient()
            webView.webViewClient = object : WebViewClient() {
                override fun onReceivedError(view: WebView?, errorCode: Int, description: String?, failingUrl: String?) {
                    _binding?.let { binding ->
                        binding.videoWebView.visibility = View.GONE
                        binding.videoThumbnail.visibility = View.VISIBLE
                        binding.playButton.visibility = View.VISIBLE
                    }
                }
            }
        }
    }
    
    private fun setupPlayButton() {
        _binding?.playButton?.setOnClickListener {
            currentTrailerUrl?.let { url ->
                _binding?.let { binding ->
                    if (NetworkUtils.isNetworkAvailable(requireContext())) {
                        binding.videoThumbnail.visibility = View.GONE
                        binding.playButton.visibility = View.GONE
                        binding.videoWebView.visibility = View.VISIBLE
                        binding.videoWebView.loadUrl(url)
                    } else {
                        Snackbar.make(binding.root, "No internet connection - can't play video", Snackbar.LENGTH_LONG).show()
                    }
                }
            }
        }
    }
    
    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.uiState.collect { uiState ->
                _binding?.let { binding ->
                    binding.loadingContainer.visibility = if (uiState.isLoading) View.VISIBLE else View.GONE
                    
                    if (uiState.isLoading) {
                        binding.titleText.visibility = View.GONE
                        binding.ratingText.visibility = View.GONE
                        binding.episodesText.visibility = View.GONE
                        binding.genresText.visibility = View.GONE
                        binding.studiosText.visibility = View.GONE
                        binding.synopsisText.visibility = View.GONE
                        binding.videoThumbnail.visibility = View.GONE
                        binding.playButton.visibility = View.GONE
                        binding.videoWebView.visibility = View.GONE
                        binding.videoPosterImage.visibility = View.GONE
                        binding.synposisTextLabel.visibility= View.GONE
                    } else {
                        binding.titleText.visibility = View.VISIBLE
                        binding.ratingText.visibility = View.VISIBLE
                        binding.episodesText.visibility = View.VISIBLE
                        binding.genresText.visibility = View.VISIBLE
                        binding.studiosText.visibility = View.VISIBLE
                        binding.synopsisText.visibility = View.VISIBLE
                        binding.synposisTextLabel.visibility = View.VISIBLE
                    }
                }
                
                uiState.anime?.let { anime ->
                    displayAnimeDetails(anime)
                }
                
                if (uiState.error != null && uiState.error.contains("No internet connection and no cached data available")) {
                    _binding?.let { binding ->
                        binding.noNetworkImage.visibility = View.VISIBLE
                        Snackbar.make(binding.root, "No network connection", Snackbar.LENGTH_LONG).show()
                    }
                } else {
                    _binding?.noNetworkImage?.visibility = View.GONE
                }
                
                if (uiState.isOffline && uiState.anime != null) {
                    _binding?.let { binding ->
                        if (!cachedSnackbar) {
                            Snackbar.make(binding.root, "Showing cached data", Snackbar.LENGTH_SHORT).show()
                            cachedSnackbar = true
                        }
                    }
                } else if (!uiState.isOffline) {
                    cachedSnackbar = false
                }
            }
        }
    }
    
    private fun displayAnimeDetails(anime: com.example.anime.data.model.Anime) {
        _binding?.let { binding ->
            binding.titleText.text = anime.titleEnglish ?: anime.title
            binding.ratingText.text = "Rating: ${anime.score ?: "N/A"}"
            binding.episodesText.text = "${anime.episodes ?: 0} episodes"
            
            anime.genres?.let { genres ->
                val genreNames = genres.joinToString(", ") { it.name }
                binding.genresText.text = "Genres: $genreNames"
            }
            
            anime.studios?.let { studios ->
                val studioNames = studios.joinToString(", ") { it.name }
                binding.studiosText.text = "Studio: $studioNames"
            }
            
            binding.synopsisText.text = anime.synopsis ?: "No synopsis available"
            
            if (anime.trailer?.embedUrl != null) {
                currentTrailerUrl = anime.trailer.embedUrl
                binding.videoWebView.visibility = View.GONE
                binding.videoPosterImage.visibility = View.GONE
                binding.videoThumbnail.visibility = View.VISIBLE
                binding.playButton.visibility = View.VISIBLE
                
                anime.trailer.images?.mediumImageUrl?.let { thumbnailUrl ->
                    Glide.with(binding.videoThumbnail.context)
                        .load(thumbnailUrl)
                        .into(binding.videoThumbnail)
                } ?: run {
                    anime.images?.jpg?.imageUrl?.let { imageUrl ->
                        Glide.with(binding.videoThumbnail.context)
                            .load(imageUrl)
                            .into(binding.videoThumbnail)
                    }
                }
            } else {
                currentTrailerUrl = null
                binding.videoWebView.visibility = View.GONE
                binding.videoPosterImage.visibility = View.GONE
                binding.videoThumbnail.visibility = View.VISIBLE
                binding.playButton.visibility = View.GONE
                
                anime.images?.jpg?.imageUrl?.let { imageUrl ->
                    Glide.with(binding.videoThumbnail.context)
                        .load(imageUrl)
                        .into(binding.videoThumbnail)
                }
            }
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding?.videoWebView?.destroy()
        _binding = null
    }
}
