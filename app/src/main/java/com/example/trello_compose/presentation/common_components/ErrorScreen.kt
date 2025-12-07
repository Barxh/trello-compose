package com.example.trello_compose.presentation.common_components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.trello_compose.R

@Composable
fun ErrorScreen(
    modifier: Modifier = Modifier,
    errorMessage: String,
    isPhone: Boolean,
    button: @Composable () -> Unit = {}
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = errorMessage,
            style = if (isPhone) MaterialTheme.typography.bodyLarge
            else MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp)
        )

        button()
    }
}

@Composable
fun RefreshErrorScreen(
    modifier: Modifier = Modifier,
    errorMessage: String,
    isPhone: Boolean,
    onRefreshErrorButtonClick: () -> Unit
){
    ErrorScreen(
        modifier = modifier,
        errorMessage = errorMessage,
        isPhone = isPhone,
        button = {
            RefreshErrorButton(
                onRefreshErrorButtonClick = onRefreshErrorButtonClick
            )
        }
    )
}

@Composable
fun ReLoginErrorScreen(
    modifier: Modifier = Modifier,
    errorMessage: String,
    isPhone: Boolean,
    onReLoginErrorButtonClick: () -> Unit
){
    ErrorScreen(
        modifier = modifier,
        errorMessage = errorMessage,
        isPhone = isPhone,
        button = {
            ReLoginErrorButton(
                onReLoginErrorButtonClick = onReLoginErrorButtonClick
            )
        }
    )
}

@Composable
fun RefreshErrorButton(onRefreshErrorButtonClick: () -> Unit) {
    OutlinedButton(
        border = BorderStroke(width = 2.dp, color = MaterialTheme.colorScheme.error),
        onClick = onRefreshErrorButtonClick
    ) {
        Row(verticalAlignment = Alignment.CenterVertically){
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = stringResource(R.string.refresh_button),
                tint = MaterialTheme.colorScheme.error
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = stringResource(R.string.refresh),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.titleLarge
            )
        }

    }
}

@Composable
fun ReLoginErrorButton(onReLoginErrorButtonClick: () -> Unit) {

    OutlinedButton(
        border = BorderStroke(width = 2.dp, color = Color.White),
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
        onClick = onReLoginErrorButtonClick
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.AutoMirrored.Default.Login,
                contentDescription = stringResource(R.string.relogin_button),
                tint = MaterialTheme.colorScheme.onError
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = stringResource(R.string.relogin),
                color = MaterialTheme.colorScheme.onError,
                style = MaterialTheme.typography.titleLarge
            )
        }

    }
}