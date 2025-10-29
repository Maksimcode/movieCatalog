package com.example.moviecatalog.signUpScreen

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moviecatalog.network.ApiService
import com.example.moviecatalog.network.TokenRepository
import kotlinx.coroutines.launch

class SignupViewModel(
    private val apiService: ApiService,
    private val tokenRepository: TokenRepository
) : ViewModel() {
    private val _registrationStatus = MutableLiveData<Boolean>()
    val registrationStatus: LiveData<Boolean> = _registrationStatus

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    fun register(request: SignupRequest) = viewModelScope.launch {
        try {
            val response = apiService.register(request)

            tokenRepository.saveToken(response.token)

            _registrationStatus.value = true

        } catch (e: Exception) {
            _errorMessage.value = "Ошибка регистрации: " + (e.message ?: "Неизвестная ошибка")
            _registrationStatus.value = false
        }
    }
}