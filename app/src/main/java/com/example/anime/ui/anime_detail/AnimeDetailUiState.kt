package com.example.anime.ui.anime_detail

import com.example.anime.data.model.Anime

data class AnimeDetailUiState(
    val anime: Anime? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isOffline: Boolean = false
)
