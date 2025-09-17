package com.example.anime.data.database

import androidx.room.*
import com.example.anime.data.model.Anime
import kotlinx.coroutines.flow.Flow

@Dao
interface AnimeDao {
    
    @Query("SELECT * FROM anime ORDER BY rank ASC")
    fun getAllAnime(): Flow<List<Anime>>
    
    @Query("SELECT * FROM anime WHERE malId = :id")
    suspend fun getAnimeById(id: Int): Anime?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnime(anime: Anime)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnimeList(animeList: List<Anime>)
    
    @Query("DELETE FROM anime")
    suspend fun deleteAllAnime()
    
    @Query("SELECT COUNT(*) FROM anime")
    suspend fun getAnimeCount(): Int
}
