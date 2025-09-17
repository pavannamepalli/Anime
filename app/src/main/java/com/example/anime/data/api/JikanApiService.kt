package com.example.anime.data.api

import com.example.anime.data.model.AnimeDetailResponse
import com.example.anime.data.model.TopAnimeResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface JikanApiService {
    
    @GET("v4/top/anime")
    suspend fun getTopAnime(
        @Query("page") page: Int = 1
    ): TopAnimeResponse
    
    @GET("v4/anime/{id}")
    suspend fun getAnimeDetail(
        @Path("id") id: Int
    ): AnimeDetailResponse
}
