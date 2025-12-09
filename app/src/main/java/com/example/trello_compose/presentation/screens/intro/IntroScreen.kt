package com.example.trello_compose.presentation.screens.intro


import android.annotation.SuppressLint
import android.content.pm.ActivityInfo
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.trello_compose.R
import com.example.trello_compose.presentation.common_components.SimpleButton
import com.example.trello_compose.presentation.common_components.SimpleToolbar
import com.example.trello_compose.presentation.theme.AppTypography
import com.example.trello_compose.presentation.util.DeviceConfiguration


@SuppressLint("SourceLockedOrientationActivity")
@Composable
fun IntroScreen(
    onSignUpClicked: () -> Unit, onSingInClicked: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? ComponentActivity
    val deviceConfiguration = DeviceConfiguration.defineDeviceConfiguration(
        currentWindowAdaptiveInfo().windowSizeClass
    )
    DisposableEffect(Unit) {
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        onDispose {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED

        }
    }

    Scaffold(
        topBar = {
            SimpleToolbar(
                title = stringResource(R.string.intro_screen_title),
                isPhone = deviceConfiguration.isPhone
            )
        }
    ){innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .background(color = MaterialTheme.colorScheme.background)
        ) {

            AsyncImage(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.6f)
                    .padding(horizontal = 10.dp),
                model = R.drawable.ic_task_image,
                contentDescription = stringResource(R.string.task_image_description),
                contentScale = ContentScale.Fit
            )
            Text(
                text = stringResource(R.string.intro_screen_text),
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                textAlign = TextAlign.Center,
                style = AppTypography.bodyMedium
            )
            Box(modifier = Modifier
                .fillMaxSize()
                .weight(0.2f)
                .padding(vertical = 10.dp)) {
                Column(Modifier.align(Alignment.BottomCenter)) {
                    SimpleButton(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp),
                        onClick = onSignUpClicked,
                        text = stringResource(R.string.sign_up),
                        isPhone = deviceConfiguration.isPhone
                    )
                    SimpleButton(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp, horizontal = 10.dp),
                        onClick = onSingInClicked,
                        text = stringResource(R.string.sign_in),
                        deviceConfiguration.isPhone
                    )
                }

            }


        }
    }

}