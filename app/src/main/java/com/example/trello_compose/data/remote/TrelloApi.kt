package com.example.trello_compose.data.remote

import com.example.trello_compose.domain.model.Token
import com.example.trello_compose.domain.model.User
import okhttp3.MultipartBody
import okhttp3.RequestBody
import com.example.trello_compose.data.remote.requests.user.LoginRequest
import com.example.trello_compose.data.remote.requests.user.RegisterRequest
import com.example.trello_compose.domain.model.Board
import com.example.trello_compose.data.remote.requests.board.AddUserToBoardRequest
import com.example.trello_compose.data.remote.requests.card.CreateCardRequest
import com.example.trello_compose.data.remote.requests.task.CreateTaskRequest
import com.example.trello_compose.data.remote.requests.task.ReorderTaskRequest
import com.example.trello_compose.data.remote.requests.task.UpdateTaskRequest
import com.example.trello_compose.domain.model.Card
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path


interface TrelloApi {
    //          USER ROUTES CALLS
    //=======================================
    @POST("/login")
    suspend fun login(@Body request: LoginRequest): Response<Token>

    @POST("/register")
    suspend fun register(@Body request: RegisterRequest): Response<Token>

    @Multipart
    @PUT("/user/{id}")
    suspend fun updateUser(
        @Path("id") id: String,
        @Part image: MultipartBody.Part?,
        @Part("name") name: RequestBody,
        @Part("phone") phone: RequestBody,
        @Part("oldImage") oldImage: RequestBody
    ): Response<User>

    @GET("/user")
    suspend fun getUser(): Response<User>

    //              BOARD ROUTES CALLS
    //==================================================
    @POST("board/{boardId}/member")
    suspend fun addUserToBoard(@Path("boardId") boardId: String,@Body request: AddUserToBoardRequest): Response<Board>

    @Multipart
    @POST("board")
    suspend fun createBoard(
        @Part("name") name: RequestBody,
        @Part("description") description: RequestBody,
        @Part image: MultipartBody.Part?
    ): Response<Board>

    @DELETE("board/{id}")
    suspend fun deleteBoard(@Path("id") id: String): Response<Unit>

    @GET("board/{id}")
    suspend fun getBoardById(@Path("id") id:String): Response<Board>

    @GET("board")
    suspend fun getUsersBoards(): Response<List<Board>>

    @DELETE("board/{boardId}/member/{email}")
    suspend fun removeUserFromBoard(@Path("boardId") boardId: String, @Path("email") email: String): Response<Unit>

    @Multipart
    @PATCH("board/{boardId}")
    suspend fun updateBoard(
        @Path("boardId") boardId: String,
        @Part("name") name: RequestBody,
        @Part("description") description: RequestBody,
        @Part("imageURL") imageURL: RequestBody,
        @Part image: MultipartBody.Part?
    ): Response<Board>


    //              TASK ROUTES CALLS
    //==================================================
    @DELETE("board/{boardId}/task/{taskId}")
    suspend fun deleteTask(@Path("boardId") boardId: String, @Path("taskId") taskId: String): Response<Board>

    @POST("board/{boardId}/task")
    suspend fun createTask(@Path("boardId") boardId: String, @Body request: CreateTaskRequest): Response<Board>

    @PATCH("board/{boardId}/task/{taskId}")
    suspend fun updateTask(@Path("boardId") boardId: String, @Path("taskId") taskId: String, @Body request: UpdateTaskRequest): Response<Unit>

    @PATCH("board/{boardId}/task/{taskId}/reorder")
    suspend fun reorderTask(@Path("boardId") boardId: String, @Path("taskId") taskId: String, @Body request: ReorderTaskRequest): Response<Board>



    //              CARD ROUTES CALLS
    //==================================================
    @POST("board/{boardId}/task/{taskId}/card")
    suspend fun createCard(@Path("boardId") boardId: String, @Path("taskId") taskId: String, @Body request: CreateCardRequest): Response<Board>

    @PUT("board/{boardId}/card/reorder")
    suspend fun reorderCards(@Path("boardId") boardId: String, @Body request: Card): Response<Board>

    @GET("card/{id}")
    suspend fun getCardById(@Path("id") id: String): Response<Card>

    @DELETE("card/{id}")
    suspend fun deleteCard(@Path("id") id: String): Response<Unit>

    @PUT("board/{boardId}/card")
    suspend fun updateCard(@Path("boardId") boardId: String, @Body request: Card): Response<Unit>


}