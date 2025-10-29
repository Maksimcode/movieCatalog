package com.example.moviecatalog.network

import kotlinx.serialization.Serializable

@Serializable
data class TokenResponse(
    val token: String
)