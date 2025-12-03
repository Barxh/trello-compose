package com.example.trello_compose.presentation.screens.main.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.trello_compose.R
import com.example.trello_compose.presentation.common_components.SimpleToolbar

@Composable
fun MainScreenToolbar(
    onMenuButtonClick: () -> Unit,
    onSearchIconButtonClick: () -> Unit
) {
    SimpleToolbar(
        title = stringResource(R.string.boards),
        isPhone = true,
        navigationIcon = {
            IconButton(
                onClick = onMenuButtonClick
            ) {
                Icon(Icons.Default.Menu, stringResource(R.string.menu_description), tint = MaterialTheme.colorScheme.onPrimary)
            }
        },
        actions = {
            IconButton(
                onClick = onSearchIconButtonClick
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = stringResource(R.string.search_button_description),
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    )
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreenSearchToolbar(
    search: String,
    onSearchValueChange: (String) -> Unit,
    onMenuButtonClick: () -> Unit,
    onDisposeClick: () -> Unit
) {
    TopAppBar(
        title = {
            Box (modifier = Modifier.padding(bottom = 5.dp)){
                TextField(
                    value = search,
                    onValueChange = onSearchValueChange,
                    textStyle = MaterialTheme.typography.titleLarge,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Search
                    ),
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onPrimary,
                        unfocusedTextColor = MaterialTheme.colorScheme.onPrimary,

                        // PLACEHOLDER
                        focusedPlaceholderColor = MaterialTheme.colorScheme.outlineVariant,
                        unfocusedPlaceholderColor = MaterialTheme.colorScheme.outlineVariant,

                        //CONTAINER
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        errorContainerColor = Color.Transparent,

                        focusedIndicatorColor = MaterialTheme.colorScheme.outlineVariant,
                        unfocusedIndicatorColor = MaterialTheme.colorScheme.outlineVariant


                    ),
                    placeholder = {
                        Text(
                            text = stringResource(R.string.search),
                            style = MaterialTheme.typography.titleLarge
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }

        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.onPrimary
        ),
        navigationIcon = {
            IconButton(
                onClick = onMenuButtonClick
            ) {
                Icon(Icons.Default.Menu, stringResource(R.string.menu_description), tint = MaterialTheme.colorScheme.onPrimary)
            }
        },
        actions = {
            IconButton(
                onClick = onDisposeClick
            ) {
                Icon(
                    imageVector = Icons.Default.Clear,
                    contentDescription = stringResource(R.string.clear_search),
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    )
}