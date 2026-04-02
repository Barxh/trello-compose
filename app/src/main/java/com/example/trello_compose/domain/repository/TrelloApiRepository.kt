package com.example.trello_compose.domain.repository

import android.net.Uri
import com.example.quizapp.domain.util.DataError
import com.example.quizapp.domain.util.Result
import com.example.trello_compose.domain.model.Card
import com.example.trello_compose.domain.model.Token
import com.example.trello_compose.domain.model.User
import com.example.trello_compose.domain.model.Board

interface TrelloApiRepository {
    suspend fun login(email: String, password: String): Result<Token, DataError>
    suspend fun register(name: String, phone: String, email: String, password: String): Result<Token, DataError>
    suspend fun getUser(): Result<User, DataError>
    suspend fun updateUser(id: String, name: String, phone: String, imageFile: Uri?, oldImage: String): Result<User, DataError>
    suspend fun getBoards(): Result<List<Board>, DataError>
    suspend fun addBoard(name: String, description: String, image: Uri?): Result<Board, DataError>
    suspend fun deleteTask(boardId: String, taskId: String): Result<Board, DataError>
    suspend fun getBoardById(boardId: String): Result<Board, DataError>
    suspend fun createCard(boardId: String, taskId: String, cardName: String, position: Int): Result<Board, DataError>
    suspend fun createTask(boardId: String, taskName: String, position: Int): Result<Board, DataError>
    suspend fun updateTask(boardId: String, taskId: String, title: String): Result<Unit, DataError>
    suspend fun reorderTasks(boardId: String, taskId: String, position: Int): Result<Board, DataError>
    suspend fun reorderCards(boardId: String, card: Card): Result<Board, DataError>
    suspend fun removeMemberFromBoard(boardId: String, email: String): Result<Unit, DataError>
    suspend fun addMemberToBoard(boardId: String, email: String): Result<Board, DataError>
    suspend fun deleteBoard(boardId: String): Result<Unit, DataError>
    suspend fun editBoard(boardId: String, name: String, description: String, image: Uri?, imageURL: String): Result<Board, DataError>
    suspend fun getCardById(cardId: String): Result<Card, DataError>
    suspend fun deleteCard(cardId: String): Result<Unit, DataError>
    suspend fun updateCard(boardId: String, card: Card): Result<Unit, DataError>
}