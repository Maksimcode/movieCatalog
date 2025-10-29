package com.example.moviecatalog.profileScreen

import kotlinx.serialization.Serializable

@Serializable
data class ProfileRequest(
    val id: String,
    val nickName: String? = null,
    val email: String,
    val avatarLink: String? = null,
    val name: String,
    val birthDate: String,
    val gender: Int
)