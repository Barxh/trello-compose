package com.example.trello_compose.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.trello_compose.presentation.screens.add_board.AddBoardScreen
import com.example.trello_compose.presentation.screens.add_board.AddBoardViewModel
import com.example.trello_compose.presentation.screens.intro.IntroScreen
import com.example.trello_compose.presentation.screens.login.LoginScreen
import com.example.trello_compose.presentation.screens.login.LoginViewModel
import com.example.trello_compose.presentation.screens.main.MainScreen
import com.example.trello_compose.presentation.screens.main.MainScreenViewModel
import com.example.trello_compose.presentation.screens.my_profile.MyProfileScreen
import com.example.trello_compose.presentation.screens.my_profile.MyProfileState
import com.example.trello_compose.presentation.screens.my_profile.MyProfileViewModel
import com.example.trello_compose.presentation.screens.register.RegisterScreen
import com.example.trello_compose.presentation.screens.register.RegisterViewModel
import kotlinx.coroutines.flow.emptyFlow
import org.koin.androidx.compose.koinViewModel


@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: Route
) {

    NavHost(
        navController = navController,
        startDestination = startDestination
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
                        popUpTo<Route.IntroScreen> {
                            inclusive = true
                        }
                    }
                },
                navigateToMainScreen = {
                    navController.navigate(Route.MainScreen)
                },
                navigateToRegisterScreen = {
                    navController.navigate(Route.RegisterScreen) {
                        popUpTo<Route.LoginScreen> {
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
                    navController.navigate(Route.IntroScreen) {
                        popUpTo<Route.IntroScreen> {
                            inclusive = true
                        }
                    }
                },
                navigateToMainScreen = {
                    navController.navigate(Route.MainScreen)
                },
                navigateToLoginScreen = {
                    navController.navigate(Route.LoginScreen) {
                        popUpTo<Route.RegisterScreen> {
                            inclusive = true
                        }
                    }
                }
            )
        }
        composable<Route.MainScreen> {
            val viewModel = koinViewModel<MainScreenViewModel>()
            val state = viewModel.state.collectAsStateWithLifecycle()

            MainScreen(
                state = state.value,
                onAction = viewModel::onAction,
                event = viewModel.event,
                navigateToMyProfileScreen = {
                    navController.navigate(Route.MyProfileScreen)
                },
                navigateToBoardDetailsScreen = {
                    navController.navigate(Route.BoardsDetailsScreen(it))
                },
                navigateToAddBoardScreen = {
                    navController.navigate(Route.AddBoardScreen)
                },
                navigateToLoginScreen = {
                    navController.navigate(Route.LoginScreen) {
                        popUpTo<Route.MainScreen> {
                            inclusive = true
                        }
                    }
                },
                navigateToIntroScreen = {
                    navController.navigate(Route.IntroScreen) {
                        popUpTo<Route.MainScreen> {
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable<Route.AddBoardScreen> {
            val viewModel = koinViewModel<AddBoardViewModel>()
            val state = viewModel.state.collectAsStateWithLifecycle()

            AddBoardScreen(
                state = state.value,
                event = viewModel.event,
                onAction = viewModel::onAction,
                navigateBack = {
                    navController.navigate(Route.MainScreen) {
                        popUpTo<Route.MainScreen> {
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable<Route.MyProfileScreen> {
            val viewModel = koinViewModel<MyProfileViewModel>()
            val state = viewModel.state.collectAsStateWithLifecycle()

            MyProfileScreen(
                state = state.value,
                onAction = viewModel::onAction,
                navigateBack = {
                    navController.navigate(Route.MainScreen) {
                        popUpTo<Route.MainScreen> {
                            inclusive = true
                        }
                    }
                },
                navigateToLoginScreen = {
                    navController.navigate(Route.LoginScreen) {
                        popUpTo<Route.MainScreen> {
                            inclusive = true
                        }
                    }
                },
                event = viewModel.event,
            )
        }
        composable<Route.BoardsDetailsScreen> {
//            val args = it.toRoute<Route.BoardsDetailsScreen>()
//            val boardId = args.boardId
        }
    }

}