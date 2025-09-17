package com.example.anime.ui.anime_list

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
class AnimeListViewModel @Inject constructor(
    private val repository: AnimeRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(AnimeListUiState())
    val uiState: StateFlow<AnimeListUiState> = _uiState.asStateFlow()
    
    private var currentPage = 1
    private var hasNextPage = true
    
    init {
        loadAnime()
    }
    
    fun loadAnime() {
        if (!hasNextPage) return
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            val isNetworkAvailable = NetworkUtils.isNetworkAvailable(context)
            
            if (isNetworkAvailable) {
                // Network available - try to fetch from API
                repository.getTopAnime(currentPage).collect { result ->
                    result.fold(
                        onSuccess = { animeList ->
                            val currentAnime = _uiState.value.animeList.toMutableList()
                            currentAnime.addAll(animeList)
                            
                            _uiState.value = _uiState.value.copy(
                                animeList = currentAnime,
                                isLoading = false,
                                hasNextPage = animeList.size == 25,
                                isOffline = false
                            )
                            
                            hasNextPage = animeList.size == 25
                            currentPage++
                        },
                        onFailure = { error ->
                            // API failed, try to load cached data
                            loadCachedData()
                        }
                    )
                }
            } else {
                // No network - load cached data
                loadCachedData()
            }
        }
    }
    
    private fun loadCachedData() {
        viewModelScope.launch {
            try {
                repository.getAllCachedAnime().collect { cachedAnimeList ->
                    if (cachedAnimeList.isNotEmpty()) {
                        _uiState.value = _uiState.value.copy(
                            animeList = cachedAnimeList,
                            isLoading = false,
                            hasNextPage = false,
                            isOffline = true,
                            error = null
                        )
                    } else {
                        // No cached data and no network
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = "No internet connection and no cached data available",
                            isOffline = true
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "No internet connection and no cached data available",
                    isOffline = true
                )
            }
        }
    }
    
    fun refresh() {
        currentPage = 1
        hasNextPage = true
        _uiState.value = AnimeListUiState()
        loadAnime()
    }
}

data class AnimeListUiState(
    val animeList: List<Anime> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val hasNextPage: Boolean = true,
    val isOffline: Boolean = false
)
