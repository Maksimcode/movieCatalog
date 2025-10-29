package com.example.moviecatalog.network

import android.content.Context
import androidx.core.content.edit

class TokenRepository(private val context: Context) {

    private val prefs = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)
    private val TOKEN_KEY = "auth_token"

    fun saveToken(token: String) {
        prefs.edit{ putString(TOKEN_KEY, token) }
    }

    fun clearToken() {
        prefs.edit { remove(TOKEN_KEY) }
    }

    fun getToken(): String? {
        return prefs.getString(TOKEN_KEY, null)
    }
}