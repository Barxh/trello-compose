package com.example.trello_compose.presentation.screens.main

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.trello_compose.R
import com.example.trello_compose.presentation.common_components.LoadingScreen
import com.example.trello_compose.presentation.common_components.ReLoginErrorScreen
import com.example.trello_compose.presentation.common_components.RefreshErrorScreen
import com.example.trello_compose.presentation.screens.main.components.MainScreenSearchToolbar
import com.example.trello_compose.presentation.screens.main.components.MainScreenToolbar
import com.example.trello_compose.presentation.util.AllDevicePreviews
import com.example.trello_compose.presentation.util.DeviceConfiguration
import com.example.trello_compose.domain.model.Board
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.launch


@Composable
fun MainScreen(
    state: MainScreenState,
    onAction: (MainScreenAction) -> Unit,
    event: Flow<MainScreenEvent>,
    navigateToMyProfileScreen: () -> Unit,
    navigateToBoardDetailsScreen: (String) -> Unit,
    navigateToAddBoardScreen: () -> Unit,
    navigateToLoginScreen: () -> Unit,
    navigateToIntroScreen: () -> Unit
) {
    val drawerState = rememberSaveable(saver = DrawerState.Saver { true }) {
        DrawerState(DrawerValue.Closed)
    }
    val scope = rememberCoroutineScope()
    val deviceConfiguration = DeviceConfiguration.defineDeviceConfiguration(
        currentWindowAdaptiveInfo().windowSizeClass
    )
    val screenMediumTextStyle =
        if (deviceConfiguration.isPhone) MaterialTheme.typography.titleLarge
        else MaterialTheme.typography.headlineLarge

    LaunchedEffect(Unit) {
        event.collect {
            when (it) {
                MainScreenEvent.NavigateToAddBoardScreen -> {
                    navigateToAddBoardScreen()
                }

                is MainScreenEvent.NavigateToBoardDetailsScreen -> {
                    navigateToBoardDetailsScreen(it.id)
                }

                MainScreenEvent.NavigateToIntroScreen -> {
                    navigateToIntroScreen()
                }

                MainScreenEvent.NavigateToLoginScreen -> {
                    navigateToLoginScreen()
                }

                MainScreenEvent.NavigateToMyProfileScreen -> {
                    navigateToMyProfileScreen()
                }
            }
        }
    }

    ModalNavigationDrawer(
        drawerContent = {
            val drawerWidth = if (deviceConfiguration.isPhone) 232.dp else 332.dp
            val iconsSize = if (deviceConfiguration.isPhone) 24.dp else 36.dp
            ModalDrawerSheet(Modifier.width(drawerWidth)) {
                Column {

                    Box(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth()
                    ) {
                        val imageSize = if (deviceConfiguration.isPhone) 200.dp else 268.dp
                        AsyncImage(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(imageSize)
                                .clip(CircleShape),
                            model = state.user.image,
                            contentScale = ContentScale.Crop,
                            contentDescription = stringResource(R.string.user_image),
                            placeholder = painterResource(R.drawable.img_user_place_holder),
                            error = painterResource(R.drawable.img_user_place_holder),
                            onError = {
                                Log.e(
                                    "Image",
                                    it.result.throwable.cause?.message ?: "No error"
                                )
                            }
                        )
                        Log.e("Image", state.user.image)
                    }
                    Spacer(Modifier.height(10.dp))
                    NavigationDrawerItem(
                        label = {
                            Text(
                                text = stringResource(R.string.user_profile),
                                style = screenMediumTextStyle
                            )
                        },
                        selected = false,
                        onClick = {
                            onAction(MainScreenAction.MyProfileButtonClick)
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = stringResource(R.string.user_profile),
                                modifier = Modifier.size(iconsSize)
                            )
                        }
                    )
                    Spacer(Modifier.height(5.dp))
                    NavigationDrawerItem(
                        label = {
                            Text(
                                text = stringResource(R.string.logout),
                                style = screenMediumTextStyle
                            )
                        },
                        selected = false,
                        onClick = {
                            onAction(MainScreenAction.LogoutButtonClick)
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Default.Logout,
                                contentDescription = stringResource(R.string.logout),
                                modifier = Modifier.size(iconsSize)
                            )
                        }
                    )
                }
            }
        },
        drawerState = drawerState
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                when (state.toolbarType) {
                    ToolbarType.REGULAR_TOOLBAR -> {
                        MainScreenToolbar(
                            onMenuButtonClick = {
                                scope.launch {
                                    if (drawerState.isOpen) {
                                        drawerState.close()
                                    } else {
                                        drawerState.open()
                                    }
                                }
                            },
                            onSearchIconButtonClick = {
                                onAction(MainScreenAction.SearchButtonClick)
                            }
                        )
                    }

                    ToolbarType.SEARCH_TOOLBAR -> {
                        MainScreenSearchToolbar(
                            search = state.search,
                            onSearchValueChange = {
                                onAction(MainScreenAction.SearchTextFieldTextChange(it))
                            },
                            onMenuButtonClick = {
                                scope.launch {
                                    if (drawerState.isOpen) {
                                        drawerState.close()
                                    } else {
                                        drawerState.open()
                                    }
                                }
                            },
                            onDisposeClick = {
                                onAction(MainScreenAction.ClearButtonClick)
                            }
                        )
                    }
                }

            },
            floatingActionButton = {
                FloatingActionButton(
                    containerColor = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(5.dp),
                    onClick = {
                        onAction(MainScreenAction.CreateBoardButtonClick)
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = stringResource(R.string.plus_icon),
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            text = stringResource(R.string.add_board),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        ) { paddingValues ->

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {

                when {
                    state.isLoading -> LoadingScreen()
                    state.errorMessage != null -> {
                        if (state.unauthorizedError) {
                            ReLoginErrorScreen(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(paddingValues),
                                errorMessage = state.errorMessage,
                                isPhone = deviceConfiguration.isPhone,
                                onReLoginErrorButtonClick = {
                                    onAction(MainScreenAction.ReLoginButtonClicked)
                                }
                            )
                        } else {
                            RefreshErrorScreen(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(paddingValues),
                                errorMessage = state.errorMessage,
                                isPhone = deviceConfiguration.isPhone,
                                onRefreshErrorButtonClick = {
                                    onAction(MainScreenAction.RefreshTriggered)
                                }
                            )
                        }
                    }

                    else -> {
                        MainScreenContent(
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.surface)
                                .fillMaxSize(),
                            boards = state.boards,
                            onCardClicked = { onAction(MainScreenAction.BoardClick(it)) },
                            onRefresh = {
                                onAction(MainScreenAction.RefreshTriggered)
                            },
                            isPhone = deviceConfiguration.isPhone,
                        )
                    }

                }

            }


        }
    }


}

@Composable
fun MainScreenContent(
    modifier: Modifier = Modifier,
    boards: List<Board>,
    onCardClicked: (id: String) -> Unit,
    onRefresh: () -> Unit,
    isPhone: Boolean
) {


    val pullToRefreshState = rememberPullToRefreshState()
    PullToRefreshBox(
        modifier = modifier,
        isRefreshing = false,
        state = pullToRefreshState,
        onRefresh = {
            onRefresh()
        }
    ) {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            if (boards.isNotEmpty())
                items(boards) { board ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp)
                            .clickable(onClick = { onCardClicked(board.id) })
                            .background(
                                MaterialTheme.colorScheme.background
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        AsyncImage(
                            model = board.image,
                            contentDescription = stringResource(R.string.board_image),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .size(width = 60.dp, height = 40.dp),
                            placeholder = painterResource(R.drawable.img_team_placeholder),
                            error = painterResource(R.drawable.img_team_placeholder),
                        )


                        Text(
                            text = board.name,
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.padding(start = 16.dp)
                        )


                    }
                }
            else {
                item {
                    Box(modifier = Modifier.fillParentMaxSize()) {
                        Text(
                            stringResource(R.string.no_boards),
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .padding(horizontal = 20.dp)
                                .align(Alignment.Center),
                            style = if (isPhone) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }

                }
            }
        }
    }


}


@AllDevicePreviews
@Composable
fun MainScreenPreview() {
    MainScreen(
        MainScreenState(),
        onAction = {},
        event = emptyFlow(),
        navigateToMyProfileScreen = {},
        navigateToBoardDetailsScreen = {},
        navigateToAddBoardScreen = {},
        navigateToLoginScreen = {},
        navigateToIntroScreen = {}
    )
}

