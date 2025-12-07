package com.example.trello_compose.domain.repository

interface TokenRepository {
    fun getToken(): String?
    fun storeToken(token : String)
}