package com.example.moviecatalog.movieScreen.data

import kotlinx.serialization.Serializable

@Serializable
data class MovieDetailsRequest(
    val id: String,
    val name: String?,
    val poster: String?,
    val year: Int,
    val country: String?,
    val genres: List<GenreRequest>? = emptyList(),
    val reviews: List<ReviewModel>? = emptyList(),
    val time: Int,
    val tagline: String?,
    val description: String?,
    val director: String?,
    val budget: Int?,
    val fees: Int?,
    val ageLimit: Int,
)