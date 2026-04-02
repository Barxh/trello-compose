package com.example.trello_compose.di

import android.content.Context.MODE_PRIVATE
import com.example.trello_compose.data.remote.AuthInterceptor
import com.example.trello_compose.data.remote.TrelloApi
import com.example.trello_compose.data.repository.TokenRepositoryImpl
import com.example.trello_compose.data.repository.TrelloApiRepositoryImpl
import com.example.trello_compose.data.util.Constants.BASE_URL
import com.example.trello_compose.data.util.Constants.SHARED_PREFERENCES_NAME
import com.example.trello_compose.domain.repository.TokenRepository
import com.example.trello_compose.domain.repository.TrelloApiRepository
import com.example.trello_compose.presentation.screens.add_board.AddBoardViewModel
import com.example.trello_compose.presentation.screens.board_details.BoardDetailsViewModel
import com.example.trello_compose.presentation.screens.board_info.BoardInfoViewModel
import com.example.trello_compose.presentation.screens.board_members.BoardMembersViewModel
import com.example.trello_compose.presentation.screens.card_details.CardDetailsViewModel
import com.example.trello_compose.presentation.screens.login.LoginViewModel
import com.example.trello_compose.presentation.screens.main.MainScreenViewModel
import com.example.trello_compose.presentation.screens.my_profile.MyProfileViewModel
import com.example.trello_compose.presentation.screens.register.RegisterViewModel
import okhttp3.OkHttpClient
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

val koinModule = module{
    single{
        androidContext().getSharedPreferences(SHARED_PREFERENCES_NAME, MODE_PRIVATE)
    }
    singleOf(::TokenRepositoryImpl).bind<TokenRepository>()
    single {
        OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(get()))
            .build()
    }
    single{
        Retrofit
            .Builder()
            .baseUrl(BASE_URL)
            .client(get())
            .addConverterFactory(GsonConverterFactory.create())
            .build().create(TrelloApi::class.java)
    }


    singleOf(::TrelloApiRepositoryImpl).bind<TrelloApiRepository>()



    viewModelOf(::LoginViewModel)
    viewModelOf(::RegisterViewModel)
    viewModelOf(::MainScreenViewModel)
    viewModelOf(::AddBoardViewModel)
    viewModelOf(::MyProfileViewModel)
    viewModel { params ->
        BoardDetailsViewModel(
            boardId = params.get(),
            apiRepository = get()
        )
    }
    viewModel{ params ->
        BoardMembersViewModel(
            boardId = params.get(),
            apiRepository = get()
        )
    }
    viewModel { params->
        BoardInfoViewModel(
            boardId = params.get(),
            apiRepository = get(),
        )
    }
    viewModel { params->
        CardDetailsViewModel(
            cardId = params.get(),
            boardId = params.get(),
            apiRepository = get(),
        )
    }
}