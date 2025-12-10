package com.example.trello_compose.domain.repository

import android.net.Uri
import com.example.quizapp.domain.util.DataError
import com.example.quizapp.domain.util.Result
import domain.model.Board
import com.example.trello_compose.domain.model.Token
import com.example.trello_compose.domain.model.User
import java.io.File

interface TrelloApiRepository {
    suspend fun login(email: String, password: String): Result<Token, DataError>
    suspend fun register(name: String, phone: String, email: String, password: String): Result<Token, DataError>
    suspend fun getUser(): Result<User, DataError>
    suspend fun updateUser(id: String, name: String, phone: String, imageFile: File? = null): Result<User, DataError>
    suspend fun getBoards(): Result<List<Board>, DataError>
    suspend fun addBoard(name: String, description: String, image: Uri?): Result<Board, DataError>
}