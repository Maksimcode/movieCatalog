package com.example.moviecatalog.movieScreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moviecatalog.movieScreen.data.MovieDetailsRequest
import com.example.moviecatalog.network.ApiService
import com.example.moviecatalog.network.TokenRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MovieViewModel(
    private val movieId: String,
    private val apiService: ApiService,
    private val tokenRepository: TokenRepository
) : ViewModel() {

    private val _movieDetails = MutableStateFlow<MovieDetailsRequest?>(null)
    val movieDetails: StateFlow<MovieDetailsRequest?> = _movieDetails.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _isFavorite = MutableStateFlow(false)
    val isFavorite: StateFlow<Boolean> = _isFavorite.asStateFlow()

    private val _isUserAuthorized = MutableStateFlow(tokenRepository.getToken() != null)
    val isUserAuthorized: StateFlow<Boolean> = _isUserAuthorized.asStateFlow()

    fun isUserAuthenticated(): Boolean {
        return tokenRepository.getToken() != null
    }

    init {
        loadMovieDetails()
        checkInitialFavoriteStatus()
    }

    private fun loadMovieDetails() {
        if (_loading.value) return

        _loading.value = true
        viewModelScope.launch {
            try {
                val details = apiService.getDetails(movieId)
                _movieDetails.value = details

            } catch (e: Exception) {
                println("Ошибка загрузки экрана деталей: ${e.message}")
            } finally {
                _loading.value = false
            }
        }
    }

    private fun checkInitialFavoriteStatus() {
        viewModelScope.launch {
            val token = tokenRepository.getToken()
            if (token == null) return@launch

            try {
                val favoriteLists = apiService.getFavorites("Bearer $token")
                val allFavoriteMovies = favoriteLists.flatMap { it.movies.orEmpty() }
                val isCurrentlyFavorite = allFavoriteMovies.any { it.id == movieId }
                _isFavorite.value = isCurrentlyFavorite

            } catch (e: Exception) {
                println("Ошибка проверки статуса избранного: ${e.message}")
            }
        }
    }

    fun toggleFavoriteStatus() {
        viewModelScope.launch {
            val token = tokenRepository.getToken()
            if (token == null) {
                return@launch
            }

            val currentStatus = _isFavorite.value

            try {
                if (currentStatus) {
                    apiService.deleteFavorite(movieId, "Bearer $token")
                } else {
                    apiService.addFavorite(movieId, "Bearer $token")
                }

                _isFavorite.value = !currentStatus

            } catch (e: Exception) {
                println("Ощибка изменения статуса избранного: ${e.message}")
            }
        }
    }
}