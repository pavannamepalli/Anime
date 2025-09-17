package com.example.anime.ui.anime_list

import com.example.anime.data.model.Anime

data class AnimeListUiState(
    val animeList: List<Anime> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val hasNextPage: Boolean = true,
    val isOffline: Boolean = false
)
