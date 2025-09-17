package com.example.anime.ui.anime_list

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.anime.data.model.Anime
import com.example.anime.databinding.ItemAnimeBinding

class AnimeAdapter(
    private val onItemClick: (Anime) -> Unit
) : ListAdapter<Anime, AnimeAdapter.AnimeViewHolder>(AnimeDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AnimeViewHolder {
        val binding = ItemAnimeBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return AnimeViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: AnimeViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    inner class AnimeViewHolder(
        private val binding: ItemAnimeBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(anime: Anime) {
            binding.apply {
                titleText.text =anime.titleEnglish ?: anime.title
                episodesText.text = "${anime.episodes ?: 0} Episodes"
                ratingText.text = "Rating: "+anime.score?.toString() ?: "N/A"
                
                anime.images?.jpg?.imageUrl?.let { imageUrl ->
                    Glide.with(posterImage.context)
                        .load(imageUrl)
                        .into(posterImage)
                }
                
                root.setOnClickListener {
                    onItemClick(anime)
                }
            }
        }
    }
    
    class AnimeDiffCallback : DiffUtil.ItemCallback<Anime>() {
        override fun areItemsTheSame(oldItem: Anime, newItem: Anime): Boolean {
            return oldItem.malId == newItem.malId
        }
        
        override fun areContentsTheSame(oldItem: Anime, newItem: Anime): Boolean {
            return oldItem == newItem
        }
    }
}
