package com.example.trello_compose.presentation.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.trello_compose.presentation.screens.intro.IntroScreen
import com.example.trello_compose.presentation.screens.login.LoginScreen
import com.example.trello_compose.presentation.screens.login.LoginViewModel
import com.example.trello_compose.presentation.screens.main.MainScreen
import com.example.trello_compose.presentation.screens.register.RegisterScreen
import com.example.trello_compose.presentation.screens.register.RegisterViewModel
import org.koin.androidx.compose.koinViewModel


@Composable
fun NavGraph(
    navController: NavHostController,
    innerPadding: PaddingValues,
    startDestination: Route
) {

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = Modifier.padding(paddingValues = innerPadding)
    ) {

        composable<Route.IntroScreen> {
            IntroScreen(
                onSignUpClicked = { navController.navigate(Route.RegisterScreen) },
                onSingInClicked = { navController.navigate(Route.LoginScreen) }
            )
        }
        composable<Route.LoginScreen> {
            val viewModel = koinViewModel<LoginViewModel>()
            val state = viewModel.state.collectAsStateWithLifecycle()
            LoginScreen(
                state = state.value,
                event = viewModel.event,
                onAction = viewModel::onAction,
                navigateToIntroScreen = {
                    navController.navigate(Route.IntroScreen) {
                        popUpTo<Route.IntroScreen>{
                            inclusive = true
                        }
                    }
                },
                navigateToMainScreen = { token ->
                    navController.navigate(Route.MainScreen(token = token))
                },
                navigateToRegisterScreen = {
                    navController.navigate(Route.RegisterScreen) {
                        popUpTo<Route.LoginScreen>{
                            inclusive = true
                        }
                    }
                }
            )
        }
        composable<Route.RegisterScreen> {
            val viewModel = koinViewModel<RegisterViewModel>()
            val state = viewModel.state.collectAsStateWithLifecycle()
            RegisterScreen(
                state = state.value,
                event = viewModel.event,
                onAction = viewModel::onAction,
                navigateToIntroScreen = {
                    navController.navigate(Route.IntroScreen){
                        popUpTo<Route.IntroScreen>{
                            inclusive = true
                        }
                    }
                },
                navigateToMainScreen = { token ->
                    navController.navigate(Route.MainScreen(token = token))
                },
                navigateToLoginScreen = {
                    navController.navigate(Route.LoginScreen){
                        popUpTo<Route.RegisterScreen>{
                            inclusive = true
                        }
                    }
                }
            )
        }
        composable <Route.MainScreen>{

            MainScreen()
        }
    }

}