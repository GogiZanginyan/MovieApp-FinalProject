package com.example.movieapp.model

data class CreditsResponse(
    val cast: List<Cast>
)

data class Cast(
    val name: String,
    val profile_path: String?
)