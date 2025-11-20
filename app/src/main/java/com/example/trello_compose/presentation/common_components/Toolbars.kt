package com.example.trello_compose.presentation.common_components

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import com.example.trello_compose.presentation.theme.AppTypography

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimpleToolbar(title: String) {
    TopAppBar(
        windowInsets = WindowInsets(0),
        title = {
            Text(text = title, style = AppTypography.titleLarge)
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.onPrimary
        )
    )
}