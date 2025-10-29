package com.example.moviecatalog.signUpScreen

import kotlinx.serialization.Serializable

@Serializable
data class SignupRequest(
    val userName: String,
    val name: String,
    val password: String,
    val email: String,
    val birthDate: String,
    val gender: Int
)