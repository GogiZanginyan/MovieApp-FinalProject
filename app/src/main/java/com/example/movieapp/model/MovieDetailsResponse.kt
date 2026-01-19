package com.example.movieapp.model

data class MovieDetailsResponse(
    val title: String,
    val poster_path: String,
    val vote_average: Double,
    val runtime: Int,
    val overview: String,
    val genres: List<Genre>
)

data class Genre(val name: String)
