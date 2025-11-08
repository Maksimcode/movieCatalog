package com.example.moviecatalog.network

import com.example.moviecatalog.loginScreen.LoginRequest
import com.example.moviecatalog.mainScreen.MoviesPagedListModel
import com.example.moviecatalog.movieScreen.data.MovieDetailsRequest
import com.example.moviecatalog.profileScreen.ProfileRequest
import com.example.moviecatalog.signUpScreen.SignupRequest
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    // Auth
    @POST("account/register")
    suspend fun register(@Body request: SignupRequest): TokenResponse

    @POST("account/login")
    suspend fun login(@Body loginRequest: LoginRequest): TokenResponse

    @POST("account/logout")
    suspend fun logout(@Header("Authorization") authHeader: String)

    // FavoritesMovies

    @GET("favorites")
    suspend fun getFavorites(@Header("Authorization") authHeader: String): List<MoviesPagedListModel>

    @POST("account/favorites/{id}/add")
    suspend fun addFavorite(@Path("id") id: String, @Header("Authorization") token: String)

    @DELETE("account/favorites/{id}/delete")
    suspend fun deleteFavorite(@Path("id") id: String, @Header("Authorization") token: String)

    // Movie

    @GET("movies/{page}")
    suspend fun getMovies(@Path("page") page: Int): MoviesPagedListModel

    @GET("movies/details/{id}")
    suspend fun getDetails(@Path("id") id: String): MovieDetailsRequest

    // Review

    @POST("movie/{movieId}/review/add")
    suspend fun addReview(@Path("movieId") id: String)

    @PUT("movie/{movieId}/review/{id}/edit")
    suspend fun editReview(@Path("id") id: String)

    @DELETE("movie/{movieId}/review/{id}/delete")
    suspend fun deleteReview(@Path("id") id: String)

    // User

    @GET("account/profile")
    suspend fun getProfile(@Header("Authorization") authHeader: String): ProfileRequest


}