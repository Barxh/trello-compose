package com.example.trello_compose.data.repository

import android.content.Context
import android.net.Uri
import com.example.quizapp.domain.util.DataError
import com.example.quizapp.domain.util.Result
import com.example.trello_compose.data.remote.TrelloApi
import com.example.trello_compose.data.remote.requests.board.AddUserToBoardRequest
import com.example.trello_compose.data.remote.requests.card.CreateCardRequest
import com.example.trello_compose.data.remote.requests.task.CreateTaskRequest
import com.example.trello_compose.data.remote.requests.task.ReorderTaskRequest
import com.example.trello_compose.data.remote.requests.task.UpdateTaskRequest
import com.example.trello_compose.data.remote.requests.user.LoginRequest
import com.example.trello_compose.data.remote.requests.user.RegisterRequest
import com.example.trello_compose.data.remote.safeCall
import com.example.trello_compose.data.util.toMultipart
import com.example.trello_compose.domain.model.Board
import com.example.trello_compose.domain.model.Card
import com.example.trello_compose.domain.model.Token
import com.example.trello_compose.domain.model.User
import com.example.trello_compose.domain.repository.TrelloApiRepository
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody

class TrelloApiRepositoryImpl(
    private val api: TrelloApi,
    private val context: Context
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
        return safeCall {
            api.register(
                RegisterRequest(
                    name = name,
                    email = email,
                    password = password,
                    phone = phone
                )
            )
        }
    }

    override suspend fun getUser(): Result<User, DataError> {
        return safeCall { api.getUser() }
    }

    override suspend fun updateUser(
        id: String,
        name: String,
        phone: String,
        imageFile: Uri?,
        oldImage: String
    ): Result<User, DataError> {
        val nameBody = name.toRequestBody("text/plain".toMediaType())
        val phoneBody = phone.toRequestBody("text/plain".toMediaType())
        val oldImageBody = oldImage.toRequestBody("text/plain".toMediaType())
        val imagePart = imageFile?.toMultipart(context, "image")
        return safeCall {
            api.updateUser(
                id = id,
                name = nameBody,
                phone = phoneBody,
                image = imagePart,
                oldImage = oldImageBody
            )
        }
    }

    override suspend fun getBoards(): Result<List<Board>, DataError> {
        return safeCall { api.getUsersBoards() }
    }

    override suspend fun addBoard(
        name: String,
        description: String,
        image: Uri?
    ): Result<Board, DataError> {
        val namePart = name.toRequestBody("text/plain".toMediaTypeOrNull())
        val descriptionPart = description.toRequestBody("text/plain".toMediaTypeOrNull())
        val imagePart = image?.toMultipart(context, "image")
        return safeCall { api.createBoard(namePart, descriptionPart, imagePart) }
    }

    override suspend fun deleteTask(
        boardId: String,
        taskId: String
    ): Result<Board, DataError> {
        return safeCall { api.deleteTask(boardId, taskId) }
    }

    override suspend fun getBoardById(boardId: String): Result<Board, DataError> {
        return safeCall { api.getBoardById(boardId)}
    }

    override suspend fun createCard(
        boardId: String,
        taskId: String,
        cardName: String,
        position: Int
    ): Result<Board, DataError> {
        return safeCall { api.createCard(boardId, taskId, CreateCardRequest(name = cardName, position = position)) }
    }

    override suspend fun createTask(
        boardId: String,
        taskName: String,
        position: Int
    ): Result<Board, DataError> {
        return safeCall { api.createTask(boardId, CreateTaskRequest(title = taskName, position = position)) }
    }

    override suspend fun updateTask(
        boardId: String,
        taskId: String,
        title: String
    ): Result<Unit, DataError> {
        return safeCall { api.updateTask(boardId, taskId, UpdateTaskRequest(title = title)) }
    }

    override suspend fun reorderTasks(
        boardId: String,
        taskId: String,
        position: Int
    ): Result<Board, DataError> {
        return safeCall { api.reorderTask(boardId, taskId, ReorderTaskRequest(position = position)) }
    }

    override suspend fun reorderCards(
        boardId: String,
        card: Card
    ): Result<Board, DataError> {
        return safeCall { api.reorderCards(boardId, card) }
    }

    override suspend fun removeMemberFromBoard(
        boardId: String,
        email: String
    ): Result<Unit, DataError> {
        return safeCall { api.removeUserFromBoard(boardId, email) }
    }

    override suspend fun addMemberToBoard(
        boardId: String,
        email: String
    ): Result<Board, DataError> {
        return safeCall { api.addUserToBoard(boardId, AddUserToBoardRequest(email)) }
    }

    override suspend fun deleteBoard(boardId: String): Result<Unit, DataError> {
        return safeCall { api.deleteBoard(boardId) }
    }

    override suspend fun editBoard(
        boardId: String,
        name: String,
        description: String,
        image: Uri?,
        imageURL: String
    ): Result<Board, DataError> {
        val namePart = name.toRequestBody("text/plain".toMediaTypeOrNull())
        val descriptionPart = description.toRequestBody("text/plain".toMediaTypeOrNull())
        val imageUrlPart = imageURL.toRequestBody("text/plain".toMediaTypeOrNull())
        val imagePart = image?.toMultipart(context, "image")
        return safeCall { api.updateBoard(boardId = boardId, name = namePart, description = descriptionPart, image = imagePart, imageURL = imageUrlPart) }
    }

    override suspend fun getCardById(cardId: String): Result<Card, DataError> {
        return safeCall { api.getCardById(cardId) }
    }

    override suspend fun deleteCard(cardId: String): Result<Unit, DataError> {
        return safeCall { api.deleteCard(cardId) }
    }

    override suspend fun updateCard(
        boardId: String,
        card: Card
    ): Result<Unit, DataError> {
        return safeCall { api.updateCard(boardId, card) }
    }


}