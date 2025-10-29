package com.example.moviecatalog.loginScreen

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moviecatalog.network.ApiService
import com.example.moviecatalog.network.TokenRepository
import kotlinx.coroutines.launch

class LoginViewModel(
    private val apiService: ApiService,
    private val tokenRepository: TokenRepository
) : ViewModel() {

    private val _loginStatus = MutableLiveData<Boolean?>()
    val loginStatus: LiveData<Boolean?> = _loginStatus

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    fun checkAuthStatus() = viewModelScope.launch {
        val token = tokenRepository.getToken()

        if (token != null) {
            _loginStatus.value = true
        }
    }

    fun login(username: String, password: String) = viewModelScope.launch {
        val request = LoginRequest(username = username, password = password)

        try {
            val response = apiService.login(request)
            tokenRepository.saveToken(response.token)
            _loginStatus.value = true

        } catch (e: Exception) {
            _errorMessage.value = "Ошибка входа: " + (e.message ?: "Неизвестная ошибка")
            _loginStatus.value = false
        }
    }

    fun logout() = viewModelScope.launch {
        val rawToken = tokenRepository.getToken()

        val authHeaderValue = if (rawToken != null) "Bearer $rawToken" else null

        if (authHeaderValue != null) {
            try {
                apiService.logout(authHeaderValue)
            } catch (e: Exception) {
                _errorMessage.value = "Ошибка при выходе: " + (e.message ?: "Неизвестная ошибка")
            } finally {
                tokenRepository.clearToken()

                _loginStatus.value = false
                _loginStatus.value = null
            }
        }
    }

    fun resetLoginStatus() {
        _loginStatus.value = null
    }

}