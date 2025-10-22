package com.example.moviecatalog.loginScreen

import kotlinx.serialization.Serializable

@Serializable
data class LoginResponse(
    val token: String
)