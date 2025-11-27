package com.example.trello_compose.domain.repository

import com.example.quizapp.domain.util.DataError
import com.example.quizapp.domain.util.Result
import domain.model.Token

interface TrelloApiRepository {
    suspend fun login(email: String, password: String): Result<Token, DataError>
    suspend fun register(name: String, phone: String, email: String, password: String): Result<Token, DataError>
}