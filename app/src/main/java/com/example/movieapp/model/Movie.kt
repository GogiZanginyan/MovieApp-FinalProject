package com.example.movieapp.model

import com.google.gson.annotations.SerializedName

data class Movie(
    @SerializedName("id")
    val id: Int,
    val title: String,
    @SerializedName("overview")
    val overview: String,
    @SerializedName("vote_average")
    val rating: Double,
    @SerializedName("poster_path")
    val imageUrl: String
)