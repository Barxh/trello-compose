package com.example.trello_compose.presentation.screens.register

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.rememberScrollableState
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.trello_compose.R
import com.example.trello_compose.presentation.common_components.SimpleButton
import com.example.trello_compose.presentation.common_components.SimpleOutlineTextField
import com.example.trello_compose.presentation.common_components.SimpleRadioButton
import com.example.trello_compose.presentation.util.AllDevicePreviews
import com.example.trello_compose.presentation.util.DeviceConfiguration

@Composable
fun RegisterScreen() {

    val windowSizeClass = currentWindowAdaptiveInfo().windowSizeClass
    val deviceConfiguration = DeviceConfiguration.defineDeviceConfiguration(windowSizeClass)
    if (deviceConfiguration.isLandscape) {

        Row(modifier = Modifier.fillMaxSize()) {
            RegisterHeaderSection(
                onBackButtonClicked = {},
                isPhone = deviceConfiguration.isPhone,
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(1f)
                    .background(MaterialTheme.colorScheme.primary)
            )
            Box(modifier = Modifier
                .fillMaxHeight()
                .weight(1f)
                .padding(horizontal = 10.dp)) {
                RegisterForm(
                    nameText = "",
                    onNameTextChange = {},
                    onNameUnFocused = {},
                    nameSupportText = "",
                    phoneText = "",
                    onPhoneTextChange = {},
                    onPhoneUnFocused = {},
                    phoneSupportText = "",
                    emailText = "",
                    onEmailTextChange = {},
                    onEmailUnFocused = {},
                    emailSupportText = "",
                    passwordText = "",
                    onPasswordTextChange = {},
                    onPasswordUnFocus = {},
                    passwordSupportText = "",
                    onRegisterClick = {},
                    isPhone = deviceConfiguration.isPhone,
                    stayLoggedIn = true,
                    onStayLoggedInChange = {},
                    modifier = Modifier
                        .padding(10.dp)
                        .align(Alignment.Center)
                        .verticalScroll(rememberScrollState())
                )
            }
        }

    } else {
        val formPadding = if(deviceConfiguration.isPhone) PaddingValues(horizontal = 10.dp) else PaddingValues(horizontal = 50.dp)
        val formOffset = if(deviceConfiguration.isPhone) (-70).dp else (-140).dp
        Column(
            modifier = Modifier
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            RegisterHeaderSection(
                onBackButtonClicked = {},
                isPhone = deviceConfiguration.isPhone,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(MaterialTheme.colorScheme.primary)
            )

            Box(modifier = Modifier.padding(formPadding)){
                RegisterForm(
                    nameText = "",
                    onNameTextChange = {},
                    onNameUnFocused = {},
                    nameSupportText = "",
                    phoneText = "",
                    onPhoneTextChange = {},
                    onPhoneUnFocused = {},
                    phoneSupportText = "",
                    emailText = "",
                    onEmailTextChange = {},
                    onEmailUnFocused = {},
                    emailSupportText = "",
                    passwordText = "",
                    onPasswordTextChange = {},
                    onPasswordUnFocus = {},
                    passwordSupportText = "",
                    onRegisterClick = {},
                    isPhone = deviceConfiguration.isPhone,
                    stayLoggedIn = true,
                    onStayLoggedInChange = {},
                    modifier = Modifier.padding(10.dp)
                        .offset(y = formOffset),
                )
            }



        }

    }

}

@Composable
fun RegisterHeaderSection(
    onBackButtonClicked: () -> Unit, isPhone: Boolean,
    modifier: Modifier = Modifier
) {


    Column(
        modifier = modifier
    ) {
        IconButton(onClick = onBackButtonClicked) {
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
                    text = stringResource(R.string.register),
                    style = if (isPhone) MaterialTheme.typography.headlineLarge else MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(20.dp))
                Text(
                    text = stringResource(R.string.register_header_text),
                    style = if (isPhone) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    textAlign = TextAlign.Center
                )
            }

        }


    }
}


@Composable
fun RegisterForm(
    nameText: String,
    onNameTextChange: (String) -> Unit,
    onNameUnFocused: () -> Unit,
    nameSupportText: String,
    phoneText: String,
    onPhoneTextChange: (String) -> Unit,
    onPhoneUnFocused: () -> Unit,
    phoneSupportText: String,
    emailText: String,
    onEmailTextChange: (String) -> Unit,
    onEmailUnFocused: () -> Unit,
    emailSupportText: String,
    passwordText: String,
    onPasswordTextChange: (String) -> Unit,
    onPasswordUnFocus: () -> Unit,
    passwordSupportText: String,
    modifier: Modifier = Modifier,
    onRegisterClick: () -> Unit,
    isPhone: Boolean,
    stayLoggedIn: Boolean,
    onStayLoggedInChange: () -> Unit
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
                text = nameText,
                onTextChange = onNameTextChange,
                label = stringResource(R.string.name_label),
                isPasswordField = false,
                supportingText = nameSupportText,
                keyboardType = KeyboardType.Text,
                modifier = Modifier.fillMaxWidth(),
                isPhone = isPhone,
                onUnFocus = onNameUnFocused
            )
            Spacer(Modifier.height(10.dp))
            SimpleOutlineTextField(
                text = phoneText,
                onTextChange = onPhoneTextChange,
                label = stringResource(R.string.phone_label),
                hint = stringResource(R.string.phone_hint),
                isPasswordField = false,
                supportingText = phoneSupportText,
                keyboardType = KeyboardType.Text,
                modifier = Modifier.fillMaxWidth(),
                isPhone = isPhone,
                onUnFocus = onPhoneUnFocused
            )
            Spacer(Modifier.height(10.dp))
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

            SimpleRadioButton(
                selected = stayLoggedIn,
                onClick = onStayLoggedInChange,
                label = stringResource(R.string.stay_logged_in),
                isPhone = isPhone
            )

            Spacer(Modifier.height(15.dp))

            Text(
                text = stringResource(R.string.register_has_account_text),
                style = if (isPhone) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                textDecoration = TextDecoration.Underline
            )
            Spacer(Modifier.height(30.dp))
            SimpleButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = onRegisterClick,
                text = stringResource(R.string.register)
            )

        }


    }
}

@AllDevicePreviews
@Composable
fun RegisterScreenPreview() {
    RegisterScreen()
}