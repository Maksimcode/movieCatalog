package com.example.moviecatalog.movieScreen.data

import kotlinx.serialization.Serializable

@Serializable
data class UserShortRequest(
    val userId: String,
    val nickName: String?,
    val avatar: String?
)