package com.example.trello_compose.data.repository

import com.example.quizapp.domain.util.DataError
import com.example.quizapp.domain.util.Result
import com.example.trello_compose.data.remote.TrelloApi
import com.example.trello_compose.data.remote.safeCall
import com.example.trello_compose.domain.repository.TrelloApiRepository
import domain.model.Token
import com.example.trello_compose.data.remote.requests.user.LoginRequest
import com.example.trello_compose.data.remote.requests.user.RegisterRequest

class TrelloApiRepositoryImpl(
    private val api: TrelloApi
) : TrelloApiRepository {
    override suspend fun login(
        email: String,
        password: String
    ): Result<Token, DataError> {
        return safeCall { api.login(LoginRequest(email, password)) }
    }

    override suspend fun register(
        name: String,
        phone: String,
        email: String,
        password: String
    ): Result<Token, DataError> {
        return safeCall { api.register(RegisterRequest(
            name = name,
            email = email,
            password = password,
            phone = phone
        )) }
    }
}