package com.example.anime.data.repository

import com.example.anime.data.api.JikanApiService
import com.example.anime.data.database.AnimeDao
import com.example.anime.data.model.Anime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AnimeRepository @Inject constructor(
    private val apiService: JikanApiService,
    private val animeDao: AnimeDao
) {
    
    fun getTopAnime(page: Int = 1): Flow<Result<List<Anime>>> = flow {
        try {
            val response = apiService.getTopAnime(page)
            animeDao.insertAnimeList(response.data)
            emit(Result.success(response.data))
        } catch (e: Exception) {
            val cachedAnime = animeDao.getAllAnime()
            cachedAnime.collect { animeList ->
                if (animeList.isNotEmpty()) {
                    emit(Result.success(animeList))
                } else {
                    emit(Result.failure(e))
                }
            }
        }
    }
    
    suspend fun getAnimeDetail(id: Int): Result<Anime> {
        return try {
            val response = apiService.getAnimeDetail(id)
            animeDao.insertAnime(response.data)
            Result.success(response.data)
        } catch (e: Exception) {
            val cachedAnime = animeDao.getAnimeById(id)
            if (cachedAnime != null) {
                Result.success(cachedAnime)
            } else {
                Result.failure(e)
            }
        }
    }
    
    fun getAllCachedAnime(): Flow<List<Anime>> {
        return animeDao.getAllAnime()
    }
}
