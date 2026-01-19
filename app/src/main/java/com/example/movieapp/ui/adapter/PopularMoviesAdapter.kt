package com.example.movieapp.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.movieapp.databinding.ItemMoviePopularBinding
import com.example.movieapp.model.Movie

class PopularMoviesAdapter(private val movies: List<Movie>, private val onClick: (Movie) -> Unit) : RecyclerView.Adapter<PopularMoviesAdapter.PopularViewHolder>(){
    inner class PopularViewHolder(val binding: ItemMoviePopularBinding): RecyclerView.ViewHolder(binding.root){
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PopularViewHolder {
        val binding = ItemMoviePopularBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return PopularViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PopularViewHolder, position: Int) {
        val movie = movies[position]

        holder.binding.tvTitle.text = movie.title
        Glide.with(holder.itemView)
            .load("https://image.tmdb.org/t/p/w500${movie.imageUrl}")
            .into(holder.binding.imgPoster)

        holder.itemView.setOnClickListener {
            onClick(movie)
        }

    }

    override fun getItemCount(): Int {
       return movies.size
    }
}