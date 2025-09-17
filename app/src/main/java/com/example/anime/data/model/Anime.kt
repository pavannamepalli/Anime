package com.example.anime.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "anime")
data class Anime(
    @PrimaryKey
    @SerializedName("mal_id")
    val malId: Int,
    
    @SerializedName("title")
    val title: String,
    
    @SerializedName("title_english")
    val titleEnglish: String?,
    
    @SerializedName("title_japanese")
    val titleJapanese: String?,
    
    @SerializedName("episodes")
    val episodes: Int?,
    
    @SerializedName("score")
    val score: Double?,
    
    @SerializedName("synopsis")
    val synopsis: String?,
    
    @SerializedName("type")
    val type: String?,
    
    @SerializedName("status")
    val status: String?,
    
    @SerializedName("duration")
    val duration: String?,
    
    @SerializedName("rating")
    val rating: String?,
    
    @SerializedName("rank")
    val rank: Int?,
    
    @SerializedName("popularity")
    val popularity: Int?,
    
    @SerializedName("members")
    val members: Int?,
    
    @SerializedName("favorites")
    val favorites: Int?,
    
    @SerializedName("year")
    val year: Int?,
    
    @SerializedName("season")
    val season: String?,
    
    @SerializedName("images")
    val images: AnimeImages?,
    
    @SerializedName("trailer")
    val trailer: AnimeTrailer?,
    
    @SerializedName("genres")
    val genres: List<Genre>?,
    
    @SerializedName("studios")
    val studios: List<Studio>?,
    
    @SerializedName("producers")
    val producers: List<Producer>?,
    
    @SerializedName("aired")
    val aired: AiredInfo?,
    
    @SerializedName("broadcast")
    val broadcast: BroadcastInfo?
)

data class AnimeImages(
    @SerializedName("jpg")
    val jpg: ImageUrls?,
    
    @SerializedName("webp")
    val webp: ImageUrls?
)

data class ImageUrls(
    @SerializedName("image_url")
    val imageUrl: String?,
    
    @SerializedName("small_image_url")
    val smallImageUrl: String?,
    
    @SerializedName("large_image_url")
    val largeImageUrl: String?
)

data class AnimeTrailer(
    @SerializedName("youtube_id")
    val youtubeId: String?,
    
    @SerializedName("url")
    val url: String?,
    
    @SerializedName("embed_url")
    val embedUrl: String?,
    
    @SerializedName("images")
    val images: TrailerImages?
)

data class TrailerImages(
    @SerializedName("image_url")
    val imageUrl: String?,
    
    @SerializedName("small_image_url")
    val smallImageUrl: String?,
    
    @SerializedName("medium_image_url")
    val mediumImageUrl: String?,
    
    @SerializedName("large_image_url")
    val largeImageUrl: String?,
    
    @SerializedName("maximum_image_url")
    val maximumImageUrl: String?
)

data class Genre(
    @SerializedName("mal_id")
    val malId: Int,
    
    @SerializedName("name")
    val name: String,
    
    @SerializedName("url")
    val url: String?
)

data class Studio(
    @SerializedName("mal_id")
    val malId: Int,
    
    @SerializedName("name")
    val name: String,
    
    @SerializedName("url")
    val url: String?
)

data class Producer(
    @SerializedName("mal_id")
    val malId: Int,
    
    @SerializedName("name")
    val name: String,
    
    @SerializedName("url")
    val url: String?
)

data class AiredInfo(
    @SerializedName("from")
    val from: String?,
    
    @SerializedName("to")
    val to: String?,
    
    @SerializedName("string")
    val string: String?
)

data class BroadcastInfo(
    @SerializedName("day")
    val day: String?,
    
    @SerializedName("time")
    val time: String?,
    
    @SerializedName("timezone")
    val timezone: String?,
    
    @SerializedName("string")
    val string: String?
)

data class TopAnimeResponse(
    @SerializedName("pagination")
    val pagination: Pagination,
    
    @SerializedName("data")
    val data: List<Anime>
)

data class AnimeDetailResponse(
    @SerializedName("data")
    val data: Anime
)

data class Pagination(
    @SerializedName("last_visible_page")
    val lastVisiblePage: Int,
    
    @SerializedName("has_next_page")
    val hasNextPage: Boolean,
    
    @SerializedName("current_page")
    val currentPage: Int,
    
    @SerializedName("items")
    val items: PaginationItems
)

data class PaginationItems(
    @SerializedName("count")
    val count: Int,
    
    @SerializedName("total")
    val total: Int,
    
    @SerializedName("per_page")
    val perPage: Int
)
