package com.example.anime.ui.anime_detail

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
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class AnimeDetailFragment : Fragment() {
    
    private var _binding: FragmentAnimeDetailBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: AnimeDetailViewModel by viewModels()
    private var currentTrailerUrl: String? = null
    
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
        
        // Initialize with poster image visible by default
        _binding?.let { binding ->
            binding.videoWebView.visibility = View.GONE
            binding.videoThumbnail.visibility = View.GONE
            binding.playButton.visibility = View.GONE
            binding.videoPosterImage.visibility = View.VISIBLE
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
                    // Handle error - go back to thumbnail view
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
                    binding.videoThumbnail.visibility = View.GONE
                    binding.playButton.visibility = View.GONE
                    binding.videoWebView.visibility = View.VISIBLE
                    binding.videoWebView.loadUrl(url)
                }
            }
        }
    }
    
    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.uiState.collect { uiState ->
                uiState.anime?.let { anime ->
                    displayAnimeDetails(anime)
                }
                
                // Handle error states
                if (uiState.error != null) {
                    // Show error message
                    _binding?.let { binding ->
                        // You can add error handling UI here if needed
                    }
                }
                
                // Show offline indicator if in offline mode
                if (uiState.isOffline && uiState.anime != null) {
                    // You can add offline indicator UI here if needed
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
            
            // Show video thumbnail with play button if trailer exists
            if (anime.trailer?.embedUrl != null) {
                currentTrailerUrl = anime.trailer.embedUrl
                binding.videoWebView.visibility = View.GONE
                binding.videoPosterImage.visibility = View.GONE
                binding.videoThumbnail.visibility = View.VISIBLE
                binding.playButton.visibility = View.VISIBLE
                
                // Load video thumbnail
                anime.trailer.images?.mediumImageUrl?.let { thumbnailUrl ->
                    Glide.with(binding.videoThumbnail.context)
                        .load(thumbnailUrl)
                        .into(binding.videoThumbnail)
                } ?: run {
                    // Fallback to poster image if no thumbnail
                    anime.images?.jpg?.imageUrl?.let { imageUrl ->
                        Glide.with(binding.videoThumbnail.context)
                            .load(imageUrl)
                            .into(binding.videoThumbnail)
                    }
                }
            } else {
                // No trailer - show poster image
                currentTrailerUrl = null
                binding.videoWebView.visibility = View.GONE
                binding.videoThumbnail.visibility = View.GONE
                binding.playButton.visibility = View.GONE
                binding.videoPosterImage.visibility = View.VISIBLE
            }
            
            // Always load poster image as fallback
            anime.images?.jpg?.imageUrl?.let { imageUrl ->
                Glide.with(binding.videoPosterImage.context)
                    .load(imageUrl)
                    .into(binding.videoPosterImage)
            }
            
            // Remove click listener - no redirect to browser
            binding.videoPosterImage.setOnClickListener(null)
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding?.videoWebView?.destroy()
        _binding = null
    }
}
