package com.example.trello_compose.data.repository

import android.content.Context
import android.net.Uri
import com.example.quizapp.domain.util.DataError
import com.example.quizapp.domain.util.Result
import com.example.trello_compose.data.remote.TrelloApi
import com.example.trello_compose.data.remote.requests.user.LoginRequest
import com.example.trello_compose.data.remote.requests.user.RegisterRequest
import com.example.trello_compose.data.remote.safeCall
import com.example.trello_compose.data.util.toMultipart
import com.example.trello_compose.domain.repository.TrelloApiRepository
import domain.model.Board
import com.example.trello_compose.domain.model.Token
import com.example.trello_compose.domain.model.User
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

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
        return safeCall { api.register(RegisterRequest(
            name = name,
            email = email,
            password = password,
            phone = phone
        )) }
    }

    override suspend fun getUser(): Result<User, DataError> {
        return safeCall { api.getUser() }
    }

    override suspend fun updateUser(
        id: String,
        name: String,
        phone: String,
        imageFile: File?
    ): Result<User, DataError>
    {
        return safeCall {

            val nameBody = name.toRequestBody("text/plain".toMediaType())

            val phoneBody = phone.toRequestBody("text/plain".toMediaType())

            val imagePart = imageFile?.let {
                val requestFile = it.asRequestBody("image/*".toMediaType())
                MultipartBody.Part.createFormData("image", it.name, requestFile)
            }

            api.updateUser(
                id = id,
                name = nameBody,
                phone = phoneBody,
                image = imagePart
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


}