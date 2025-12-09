package com.example.trello_compose.presentation.screens.login

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.trello_compose.R
import com.example.trello_compose.presentation.common_components.SimpleButton
import com.example.trello_compose.presentation.common_components.SimpleOutlineTextField
import com.example.trello_compose.presentation.util.AllDevicePreviews
import com.example.trello_compose.presentation.util.DeviceConfiguration
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

@Composable
fun LoginScreen(
    state: LoginScreenState,
    event: Flow<LoginScreenEvents>,
    onAction: (LoginScreenActions) -> Unit,
    navigateToIntroScreen: () -> Unit,
    navigateToMainScreen: () -> Unit,
    navigateToRegisterScreen: () -> Unit
) {
    val windowSizeClass = currentWindowAdaptiveInfo().windowSizeClass
    val deviceConfiguration = DeviceConfiguration.defineDeviceConfiguration(windowSizeClass)
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        event.collect { event ->
            when (event) {
                LoginScreenEvents.NavigateToIntroScreen -> navigateToIntroScreen()
                is LoginScreenEvents.NavigateToMainScreen -> navigateToMainScreen()
                LoginScreenEvents.NavigateToRegisterScreen -> navigateToRegisterScreen()
                is LoginScreenEvents.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    val isPhone = when (deviceConfiguration) {
        DeviceConfiguration.PHONE_PORTRAIT,
        DeviceConfiguration.PHONE_LANDSCAPE -> true

        DeviceConfiguration.TABLET_PORTRAIT,
        DeviceConfiguration.TABLET_LANDSCAPE -> false
    }
    Scaffold { innerPadding ->
        when (deviceConfiguration) {
            DeviceConfiguration.PHONE_PORTRAIT,
            DeviceConfiguration.TABLET_PORTRAIT -> {


                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .windowInsetsPadding(WindowInsets(0)),
                ) {
                    HeaderSection(
                        onBackButtonClick = {
                            onAction(LoginScreenActions.BackButtonClicked)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .background(MaterialTheme.colorScheme.primary)
                            .padding(10.dp),
                        isPhone = isPhone
                    )
                    Box(
                        modifier = Modifier
                            .weight(2f)
                            .background(Color.Transparent)
                            .padding(horizontal = 10.dp)
                    ) {
                        LoginFormSection(
                            emailText = state.email,
                            onEmailTextChange = {
                                onAction(
                                    LoginScreenActions.EmailTextFieldValueChange(
                                        it
                                    )
                                )
                            },
                            emailSupportText = state.emailSupportText,
                            passwordText = state.password,
                            onPasswordTextChange = {
                                onAction(
                                    LoginScreenActions.PasswordTextFieldValueChange(
                                        it
                                    )
                                )
                            },
                            passwordSupportText = state.passwordSupportText,
                            isPhone = isPhone,
                            modifier = Modifier
                                .fillMaxWidth()
                                .offset(y = (-50).dp),
                            onLoginClick = { onAction(LoginScreenActions.LogInButtonPressed) },
                            onEmailUnFocused = {
                                onAction(LoginScreenActions.EmailFieldUnFocused)
                            },
                            onPasswordUnFocus = {
                                onAction(LoginScreenActions.PasswordFieldUnFocused)
                            }
                        )
                    }


                }
            }

            DeviceConfiguration.PHONE_LANDSCAPE,
            DeviceConfiguration.TABLET_LANDSCAPE -> {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .windowInsetsPadding(WindowInsets(0)),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    HeaderSection(
                        onBackButtonClick = { },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(MaterialTheme.colorScheme.primary),
                        isPhone = isPhone
                    )
                    Box(
                        Modifier
                            .weight(1f)
                            .padding(horizontal = 15.dp)
                    ) {
                        LoginFormSection(
                            emailText = state.email,
                            onEmailTextChange = {
                                onAction(LoginScreenActions.EmailTextFieldValueChange(it))
                            },
                            emailSupportText = state.emailSupportText,
                            passwordText = state.password,
                            onPasswordTextChange = {
                                onAction(LoginScreenActions.PasswordTextFieldValueChange(it))
                            },
                            passwordSupportText = state.passwordSupportText,
                            modifier = Modifier.align(Alignment.Center),
                            onLoginClick = {
                                onAction(LoginScreenActions.LogInButtonPressed)
                            },
                            isPhone = isPhone,
                            onEmailUnFocused = {
                                onAction(LoginScreenActions.EmailFieldUnFocused)
                            },
                            onPasswordUnFocus = {
                                onAction(LoginScreenActions.PasswordFieldUnFocused)
                            }
                        )
                    }


                }
            }
        }
    }


}

@Composable
fun HeaderSection(
    onBackButtonClick: () -> Unit,
    modifier: Modifier = Modifier,
    isPhone: Boolean
) {

    Column(
        modifier = modifier
    ) {
        IconButton(onClick = onBackButtonClick) {
            Icon(
                imageVector = Icons.Default.ArrowBackIosNew,
                contentDescription = stringResource(R.string.back_button),
                tint = MaterialTheme.colorScheme.onPrimary
            )
        }
        Box(Modifier.fillMaxSize()) {
            Column(
                Modifier
                    .align(Alignment.Center)
                    .offset(y = (-30).dp)
            ) {
                Text(
                    text = stringResource(R.string.login),
                    style = if (isPhone) MaterialTheme.typography.headlineLarge else MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(20.dp))
                Text(
                    text = stringResource(R.string.login_header_text),
                    style = if (isPhone) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }

        }


    }
}

@Composable
fun LoginFormSection(
    emailText: String,
    onEmailTextChange: (String) -> Unit,
    onEmailUnFocused: () -> Unit,
    emailSupportText: String,
    passwordText: String,
    onPasswordTextChange: (String) -> Unit,
    onPasswordUnFocus: () -> Unit,
    passwordSupportText: String,
    modifier: Modifier = Modifier,
    onLoginClick: () -> Unit,
    isPhone: Boolean
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(contentColor = MaterialTheme.colorScheme.background),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp)
        ) {
            SimpleOutlineTextField(
                text = emailText,
                onTextChange = onEmailTextChange,
                label = stringResource(R.string.email_label),
                hint = stringResource(R.string.email_hint),
                isPasswordField = false,
                supportingText = emailSupportText,
                keyboardType = KeyboardType.Email,
                modifier = Modifier.fillMaxWidth(),
                isPhone = isPhone,
                onUnFocus = onEmailUnFocused
            )
            Spacer(Modifier.height(10.dp))
            SimpleOutlineTextField(
                text = passwordText,
                onTextChange = onPasswordTextChange,
                label = stringResource(R.string.password_label),
                isPasswordField = true,
                supportingText = passwordSupportText,
                keyboardType = KeyboardType.Password,
                modifier = Modifier.fillMaxWidth(),
                isPhone = isPhone,
                onUnFocus = onPasswordUnFocus
            )



            Spacer(Modifier.height(15.dp))

            Text(
                text = stringResource(R.string.login_no_account_text),
                style = if (isPhone) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                textDecoration = TextDecoration.Underline
            )
            Spacer(Modifier.height(30.dp))
            SimpleButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = onLoginClick,
                text = stringResource(R.string.login),
                isPhone = isPhone
            )

        }


    }
}

@AllDevicePreviews
@Composable
fun PreviewFunction() {
    LoginScreen(
        state = LoginScreenState(),
        event = emptyFlow(),
        onAction = {},
        navigateToIntroScreen = { },
        navigateToMainScreen = {},
        navigateToRegisterScreen = {}
    )
}