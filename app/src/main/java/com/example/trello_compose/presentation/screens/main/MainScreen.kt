package com.example.trello_compose.presentation.screens.main

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.trello_compose.R
import com.example.trello_compose.presentation.screens.main.components.MainScreenSearchToolbar
import com.example.trello_compose.presentation.screens.main.components.MainScreenToolbar
import com.example.trello_compose.presentation.util.AllDevicePreviews
import com.example.trello_compose.presentation.util.DeviceConfiguration
import domain.model.Board
import kotlinx.coroutines.launch

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun MainScreen() {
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
                                .size(imageSize),
                            model = R.drawable.img_user_place_holder,
                            contentDescription = stringResource(R.string.user_image),
                            placeholder = painterResource(R.drawable.img_user_place_holder)
                        )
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
                        onClick = {},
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
                        onClick = {},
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
            topBar = {
                if (deviceConfiguration.isLandscape)
                    MainScreenToolbar(
                        onMenuButtonClick = {
                            scope.launch {
                                if (drawerState.isOpen){
                                    drawerState.close()
                                }else{
                                    drawerState.open()
                                }
                            }
                        },
                        onSearchIconButtonClick = {}
                    )
                else
                    MainScreenSearchToolbar(
                        search = "",
                        onSearchValueChange = {},
                        onMenuButtonClick = {
                            scope.launch {
                                if (drawerState.isOpen){
                                    drawerState.close()
                                }else{
                                    drawerState.open()
                                }
                            }
                        },
                        onDisposeClick = {}
                    )
            },
            floatingActionButton = {
                FloatingActionButton(
                    containerColor = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(5.dp),
                    onClick = {}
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

            MainScreenContent(
                modifier = Modifier
                    .padding(
                        top = paddingValues.calculateTopPadding(),
                        bottom = paddingValues.calculateBottomPadding(),
                        start = 10.dp,
                        end = 10.dp
                    )
                    .background(MaterialTheme.colorScheme.surface),
                boards = listOf(
                    Board(name = "Board 1"),
                    Board(name = "Board 2"),
                    Board(name = "Board 3"),
                    Board(name = "Board 4"),
                    Board(name = "Board 5"),
                ),
                onCardClicked = {},
            )

        }
    }

}

@Composable
fun MainScreenContent(
    boards: List<Board>,
    modifier: Modifier = Modifier,
    onCardClicked: (id: String) -> Unit
) {


    Column(modifier = modifier) {
        LazyColumn(modifier = Modifier.fillMaxWidth()) {
            items(boards) { board ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp)
                        .clickable(onClick = {onCardClicked(board.id)})
                        .background(
                            MaterialTheme.colorScheme.background
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    AsyncImage(
                        model = R.drawable.img_team_placeholder,
                        contentDescription = stringResource(R.string.board_image),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .size(width = 60.dp, height = 40.dp),
                        placeholder = painterResource(R.drawable.img_team_placeholder)
                    )


                    Text(
                        text = board.name,
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(start = 16.dp)
                    )


                }
            }
        }
    }
}

@AllDevicePreviews
@Composable
fun MainScreenPreview() {
    MainScreen()
}

