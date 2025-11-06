package com.example.moviecatalog.mainScreen

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moviecatalog.network.ApiService
import com.example.moviecatalog.network.TokenRepository
import kotlinx.coroutines.launch

class MainViewModel(
    private val apiService: ApiService,
    private val tokenRepository: TokenRepository
) : ViewModel() {

    private val _galleryMovies = MutableLiveData<List<MovieElementModel>>(emptyList())
    val galleryMovies: LiveData<List<MovieElementModel>> = _galleryMovies

    private val _promotedMovie = MutableLiveData<MovieElementModel?>(null)
    val promotedMovie: LiveData<MovieElementModel?> = _promotedMovie

    private val _favoriteMovies = MutableLiveData<List<MovieElementModel>>(emptyList())
    val favoriteMovies: LiveData<List<MovieElementModel>> = _favoriteMovies

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private var currentPage = 1
    var isLastPage = false

    init {
        loadMovies(currentPage)
    }

    private fun loadMovies(page: Int) {
        if (_loading.value == true || isLastPage) return

        _loading.postValue(true)
        viewModelScope.launch {
            try {

                val response: MoviesPagedListModel = apiService.getMovies(page)

                val currentList = _galleryMovies.value.orEmpty().toMutableList()

                response.movies?.let { newMovies ->
                    val moviesForGallery = newMovies.drop(1)
                    currentList.addAll(moviesForGallery)
                    _galleryMovies.postValue(currentList)

                    if (page == 1 && _promotedMovie.value == null && newMovies.isNotEmpty()) {
                        _promotedMovie.postValue(newMovies.first())
                    }
                }

                val pageInfo = response.pageInfo
                currentPage = pageInfo.currentPage
                isLastPage = pageInfo.currentPage >= pageInfo.pageCount

            } catch (e: Exception) {
                println("Error loading movies: ${e.message}")
            } finally {
                _loading.postValue(false)
            }
        }
    }

    fun loadNextPage() {
        if (!isLastPage && _loading.value != true) {
            val nextPage = currentPage + 1
            loadMovies(nextPage)
        }
    }


    fun toggleFavorite(movieId: String) {
    }
}