package com.example.trello_compose.di

import android.content.Context.MODE_PRIVATE
import com.example.trello_compose.data.remote.TrelloApi
import com.example.trello_compose.data.repository.TrelloApiRepositoryImpl
import com.example.trello_compose.data.util.Constants.BASE_URL
import com.example.trello_compose.data.util.Constants.SHARED_PREFERENCES_NAME
import com.example.trello_compose.domain.repository.TrelloApiRepository
import com.example.trello_compose.presentation.screens.login.LoginViewModel
import com.example.trello_compose.presentation.screens.register.RegisterViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

val koinModule = module{

    single{
        Retrofit
            .Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build().create(TrelloApi::class.java)
    }

    single{
        androidContext().getSharedPreferences(SHARED_PREFERENCES_NAME, MODE_PRIVATE)
    }
    singleOf(::TrelloApiRepositoryImpl).bind<TrelloApiRepository>()


    viewModelOf(::LoginViewModel)
    viewModelOf(::RegisterViewModel)
}