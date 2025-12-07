package com.example.trello_compose.data.repository

import android.content.SharedPreferences
import androidx.core.content.edit
import com.example.trello_compose.domain.repository.TokenRepository

class TokenRepositoryImpl(private val prefs: SharedPreferences): TokenRepository {
    override fun getToken(): String? {
        return prefs.getString("token", null)
    }

    override fun storeToken(token: String) {
        prefs.edit {
            putString("token", token)
        }
    }

}