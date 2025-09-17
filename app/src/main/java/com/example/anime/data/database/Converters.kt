package com.example.anime.data.database

import androidx.room.TypeConverter
import com.example.anime.data.model.*
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class Converters {
    
    private val gson = Gson()
    
    @TypeConverter
    fun fromAnimeImages(images: AnimeImages?): String? {
        return images?.let { gson.toJson(it) }
    }
    
    @TypeConverter
    fun toAnimeImages(imagesString: String?): AnimeImages? {
        return imagesString?.let { gson.fromJson(it, AnimeImages::class.java) }
    }
    
    @TypeConverter
    fun fromAnimeTrailer(trailer: AnimeTrailer?): String? {
        return trailer?.let { gson.toJson(it) }
    }
    
    @TypeConverter
    fun toAnimeTrailer(trailerString: String?): AnimeTrailer? {
        return trailerString?.let { gson.fromJson(it, AnimeTrailer::class.java) }
    }
    
    @TypeConverter
    fun fromGenreList(genres: List<Genre>?): String? {
        return genres?.let { gson.toJson(it) }
    }
    
    @TypeConverter
    fun toGenreList(genresString: String?): List<Genre>? {
        return genresString?.let {
            val listType = object : TypeToken<List<Genre>>() {}.type
            gson.fromJson(it, listType)
        }
    }
    
    @TypeConverter
    fun fromStudioList(studios: List<Studio>?): String? {
        return studios?.let { gson.toJson(it) }
    }
    
    @TypeConverter
    fun toStudioList(studiosString: String?): List<Studio>? {
        return studiosString?.let {
            val listType = object : TypeToken<List<Studio>>() {}.type
            gson.fromJson(it, listType)
        }
    }
    
    @TypeConverter
    fun fromProducerList(producers: List<Producer>?): String? {
        return producers?.let { gson.toJson(it) }
    }
    
    @TypeConverter
    fun toProducerList(producersString: String?): List<Producer>? {
        return producersString?.let {
            val listType = object : TypeToken<List<Producer>>() {}.type
            gson.fromJson(it, listType)
        }
    }
    
    @TypeConverter
    fun fromAiredInfo(aired: AiredInfo?): String? {
        return aired?.let { gson.toJson(it) }
    }
    
    @TypeConverter
    fun toAiredInfo(airedString: String?): AiredInfo? {
        return airedString?.let { gson.fromJson(it, AiredInfo::class.java) }
    }
    
    @TypeConverter
    fun fromBroadcastInfo(broadcast: BroadcastInfo?): String? {
        return broadcast?.let { gson.toJson(it) }
    }
    
    @TypeConverter
    fun toBroadcastInfo(broadcastString: String?): BroadcastInfo? {
        return broadcastString?.let { gson.fromJson(it, BroadcastInfo::class.java) }
    }
}
