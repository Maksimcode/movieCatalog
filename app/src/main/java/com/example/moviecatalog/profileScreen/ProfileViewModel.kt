package com.example.moviecatalog.profileScreen

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moviecatalog.network.ApiService
import com.example.moviecatalog.network.TokenRepository
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val apiService: ApiService,
    private val tokenRepository: TokenRepository
) : ViewModel() {

    private val _profileData = MutableLiveData<ProfileRequest?>()
    val profileData: LiveData<ProfileRequest?> = _profileData

    private val _logoutTrigger = MutableLiveData<Boolean?>()
    val logoutTrigger: LiveData<Boolean?> = _logoutTrigger

    init {
        loadProfile()
    }

    fun loadProfile() = viewModelScope.launch {
        val rawToken = tokenRepository.getToken()
        val authHeader = if (rawToken != null) "Bearer $rawToken" else null

        if (authHeader != null) {
            try {
                val response = apiService.getProfile(authHeader)
                _profileData.value = response
            } catch (e: Exception) {
                _profileData.value = null
            }
        }
    }

    fun logout() = viewModelScope.launch {
        val rawToken = tokenRepository.getToken()
        val authHeaderValue = if (rawToken != null) "Bearer $rawToken" else null

        if (authHeaderValue != null) {
            try {
                apiService.logout(authHeaderValue)
            } catch (e: Exception) {
            } finally {
                tokenRepository.clearToken()

                _logoutTrigger.value = false
                _logoutTrigger.value = null
            }
        }
    }

    fun resetLogoutTrigger() {
        _logoutTrigger.value = null
    }
}