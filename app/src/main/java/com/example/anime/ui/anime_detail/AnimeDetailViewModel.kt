package com.example.anime.ui.anime_detail

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.anime.data.model.Anime
import com.example.anime.data.repository.AnimeRepository
import com.example.anime.utils.NetworkUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AnimeDetailViewModel @Inject constructor(
    private val repository: AnimeRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(AnimeDetailUiState())
    val uiState: StateFlow<AnimeDetailUiState> = _uiState.asStateFlow()
    
    fun loadAnimeDetail(animeId: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            val isNetworkAvailable = NetworkUtils.isNetworkAvailable(context)
            
            if (isNetworkAvailable) {
                // Network available - try to fetch from API
                repository.getAnimeDetail(animeId).fold(
                    onSuccess = { anime ->
                        _uiState.value = _uiState.value.copy(
                            anime = anime,
                            isLoading = false,
                            isOffline = false
                        )
                    },
                    onFailure = { error ->
                        // API failed, try to load cached data
                        loadCachedAnimeDetail(animeId)
                    }
                )
            } else {
                // No network - load cached data
                loadCachedAnimeDetail(animeId)
            }
        }
    }
    
    private fun loadCachedAnimeDetail(animeId: Int) {
        viewModelScope.launch {
            try {
                repository.getAnimeDetail(animeId).fold(
                    onSuccess = { anime ->
                        _uiState.value = _uiState.value.copy(
                            anime = anime,
                            isLoading = false,
                            isOffline = true,
                            error = null
                        )
                    },
                    onFailure = { error ->
                        // No cached data and no network
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = "No internet connection and no cached data available",
                            isOffline = true
                        )
                    }
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "No internet connection and no cached data available",
                    isOffline = true
                )
            }
        }
    }
}

data class AnimeDetailUiState(
    val anime: Anime? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isOffline: Boolean = false
)
