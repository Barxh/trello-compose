package com.example.trello_compose.data.remote

import domain.model.Token
import domain.model.User
import okhttp3.MultipartBody
import okhttp3.RequestBody
import com.example.trello_compose.data.remote.requests.user.LoginRequest
import com.example.trello_compose.data.remote.requests.user.RegisterRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part


interface TrelloApi {
    @POST("/login")
    suspend fun login(@Body request: LoginRequest): Response<Token>

    @POST("/register")
    suspend fun register(@Body request: RegisterRequest): Response<Token>

    @Multipart
    @PUT("/user/:id")
    suspend fun updateUser(
        @Header("Authorization") token: String,
        @Part image: MultipartBody.Part,
        @Part name: RequestBody,
        @Part phone: RequestBody,
        id: String
    )

    @GET("/user")
    suspend fun getUser(@Header("Authorization") token: String): User

}