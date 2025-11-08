package com.example.moviecatalog.movieScreen.data

import kotlinx.serialization.Serializable

@Serializable
data class GenreRequest(
    val id: String,
    val name: String?
)

