package com.example.trello_compose.presentation.screens.my_profile

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.trello_compose.R
import com.example.trello_compose.presentation.common_components.LoadingScreen
import com.example.trello_compose.presentation.common_components.ReLoginErrorScreen
import com.example.trello_compose.presentation.common_components.RefreshErrorScreen
import com.example.trello_compose.presentation.common_components.SimpleButton
import com.example.trello_compose.presentation.common_components.SimpleOutlineTextField
import com.example.trello_compose.presentation.common_components.SimpleToolbar
import com.example.trello_compose.presentation.util.AllDevicePreviews
import com.example.trello_compose.presentation.util.DeviceConfiguration
import com.example.trello_compose.presentation.util.ErrorScreenType
import com.example.trello_compose.presentation.util.ErrorScreenType.ReloadErrorScreen
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

@Composable
fun MyProfileScreen(
    state: MyProfileState,
    onAction: (MyProfileAction) -> Unit,
    navigateBack: () -> Unit,
    navigateToLoginScreen: () -> Unit,
    event: Flow<MyProfileEvent>
) {
    val deviceConfiguration = DeviceConfiguration.defineDeviceConfiguration(
        currentWindowAdaptiveInfo().windowSizeClass
    )
    val context = LocalContext.current
    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            onAction(MyProfileAction.ImagePicked(uri))
        }
    LaunchedEffect(Unit) {
        event.collect { collectedEvent ->
            when(collectedEvent){
                MyProfileEvent.NavigateToLoginScreen -> {navigateToLoginScreen()}
                MyProfileEvent.NavigateToMainScreen -> {navigateBack()}
                is MyProfileEvent.ShowToast -> {
                    Toast.makeText(context, collectedEvent.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    when (state.errorType) {
        is ErrorScreenType.ReLoginErrorScreen -> {
            ReLoginErrorScreen(
                modifier = Modifier.fillMaxSize(),
                errorMessage = state.errorType.message,
                isPhone = deviceConfiguration.isPhone,
                onReLoginErrorButtonClick = {
                    onAction(MyProfileAction.ReLoginButtonClick)
                }
            )
        }

        is ReloadErrorScreen -> {
            RefreshErrorScreen(
                modifier = Modifier.fillMaxSize(),
                errorMessage = state.errorType.message,
                isPhone = deviceConfiguration.isPhone,
                onRefreshErrorButtonClick = { onAction(MyProfileAction.ReloadButtonClick) }
            )
        }

        else -> {
            MyProfileScreenContent(
                isLandscape = deviceConfiguration.isLandscape,
                isPhone = deviceConfiguration.isPhone,
                image =  state.imageUri ?: state.user.image,
                onEditImageClick = { launcher.launch(PickVisualMediaRequest(mediaType = ActivityResultContracts.PickVisualMedia.ImageOnly))},
                onRemoveImageClicked = { onAction(MyProfileAction.RemoveImageClick) },
                onNameChange = {onAction(MyProfileAction.NameTextFieldChanged(it))},
                name = state.user.name,
                onPhoneChange = { onAction(MyProfileAction.PhoneTextFieldChanged(it))},
                phone = state.user.phone,
                email = state.user.email,
                onEmailChange = {},
                onBackButtonClick = { onAction(MyProfileAction.BackButtonClick)},
                updateButtonEnabled = state.updateButtonEnabled,
                onUpdateButtonClick = {onAction(MyProfileAction.UpdateButtonClick)}
            )
        }
    }
    if(state.isLoading){
        LoadingScreen()
    }
}

@Composable
fun MyProfileScreenContent(
    isLandscape: Boolean,
    isPhone: Boolean,
    image: Any?,
    onEditImageClick: () -> Unit,
    onRemoveImageClicked: () -> Unit,
    onNameChange: (String) -> Unit,
    name: String,
    onPhoneChange: (String) -> Unit,
    phone: String,
    email: String,
    onEmailChange: (String) -> Unit,
    onBackButtonClick: () -> Unit,
    updateButtonEnabled: Boolean,
    onUpdateButtonClick: () -> Unit
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            MyProfileToolbar(
                isPhone = isPhone,
                onBackButtonClick = onBackButtonClick
            )
        },
        bottomBar = {
            MyProfileBottomBar(
                isPhone = isPhone,
                onUpdateButtonClick = onUpdateButtonClick,
                enabled = updateButtonEnabled
            )
        }
    ) { innerPadding ->
        if (isLandscape) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                ImageSection(
                    modifier = Modifier
                        .weight(0.3f)
                        .fillMaxHeight(),
                    image = image,
                    onEditImageClick = onEditImageClick,
                    isPhone = isPhone,
                    onRemoveImageClicked = onRemoveImageClicked
                )
                VerticalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.padding(vertical = 5.dp)
                )
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(0.7f)
                        .fillMaxHeight()
                        .padding(vertical = 10.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    FormSection(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = maxWidth * 0.15f),
                        isPhone = isPhone,
                        onNameChange = onNameChange,
                        name = name,
                        onPhoneChange = onPhoneChange,
                        phone = phone,
                        email = email,
                        onEmailChange = onEmailChange
                    )
                }

            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                ImageSection(
                    modifier = Modifier.weight(0.3f),
                    image = image,
                    onEditImageClick = onEditImageClick,
                    isPhone = isPhone,
                    onRemoveImageClicked = onRemoveImageClicked
                )
                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.padding(horizontal = 5.dp)
                )
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(0.7f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                ) {
                    FormSection(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = if (isPhone) 15.dp else maxWidth * 0.1f),
                        isPhone = isPhone,
                        onNameChange = onNameChange,
                        name = name,
                        onPhoneChange = onPhoneChange,
                        phone = phone,
                        email = email,
                        onEmailChange = onEmailChange
                    )
                }


            }

        }

    }
}

@Composable
fun MyProfileToolbar(
    isPhone: Boolean,
    onBackButtonClick: () -> Unit
) {
    SimpleToolbar(
        title = stringResource(R.string.user_profile),
        isPhone = isPhone,
        navigationIcon = {
            IconButton(
                onClick = onBackButtonClick
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBackIosNew,
                    contentDescription = stringResource(R.string.back_button),
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    )
}

@Composable
fun MyProfileBottomBar(isPhone: Boolean, onUpdateButtonClick: () -> Unit, enabled: Boolean) {
    SimpleButton(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        onClick = onUpdateButtonClick,
        text = stringResource(R.string.update),
        isPhone = isPhone,
        enabled = enabled
    )
}

@Composable
fun ImageSection(
    modifier: Modifier = Modifier,
    image: Any?,
    onEditImageClick: () -> Unit,
    isPhone: Boolean,
    onRemoveImageClicked: () -> Unit
) {
    BoxWithConstraints(modifier = modifier) {
        val imageSize = if (maxWidth < maxHeight) maxWidth * 0.7f else maxHeight * 0.7f
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .clickable(onClick = onEditImageClick)
            ) {
                AsyncImage(
                    model = image,
                    contentDescription = stringResource(R.string.user_image),
                    placeholder = painterResource(R.drawable.img_user_place_holder),
                    error = painterResource(R.drawable.img_user_place_holder),
                    modifier = Modifier
                        .size(imageSize)
                        .clip(CircleShape)
                        .align(Alignment.Center),
                    contentScale = ContentScale.Crop
                )
                IconButton(
                    onClick = onEditImageClick,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(size = if (isPhone) 36.dp else 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = stringResource(R.string.edit_user_image),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            Spacer(Modifier.size(5.dp))
            if (image is Uri || (image is String && image.isNotBlank())) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    SimpleButton(
                        onClick = onRemoveImageClicked,
                        text = stringResource(R.string.remove),
                        isPhone = isPhone
                    )
                }
            }

        }
    }
}

@Composable
fun FormSection(
    modifier: Modifier = Modifier,
    isPhone: Boolean,
    onNameChange: (String) -> Unit,
    name: String,
    onPhoneChange: (String) -> Unit,
    phone: String,
    email: String,
    onEmailChange: (String) -> Unit
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(15.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 5.dp)
    ) {
        Column(modifier = Modifier.padding(15.dp)) {
            Text(
                text = stringResource(R.string.user_data),
                style = if (isPhone) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(10.dp))

            SimpleOutlineTextField(
                modifier = Modifier.fillMaxWidth(),
                onTextChange = onNameChange,
                text = name,
                isPhone = isPhone,
                label = stringResource(R.string.name_label),
                keyboardType = KeyboardType.Text
            )
            Spacer(Modifier.height(10.dp))
            SimpleOutlineTextField(
                modifier = Modifier.fillMaxWidth(),
                onTextChange = onPhoneChange,
                text = phone,
                isPhone = isPhone,
                label = stringResource(R.string.phone_label),
                keyboardType = KeyboardType.Phone,
            )
            Spacer(Modifier.height(10.dp))
            SimpleOutlineTextField(
                modifier = Modifier.fillMaxWidth(),
                onTextChange = onEmailChange,
                text = email,
                isPhone = isPhone,
                label = stringResource(R.string.email_label),
                keyboardType = KeyboardType.Text,
                enabled = false
            )

        }

    }
}

@AllDevicePreviews
@Composable
fun MyProfilePreview() {
    MyProfileScreen(
        state = MyProfileState(isLoading = true),
        onAction = {},
        navigateBack = {},
        navigateToLoginScreen = {},
        event = emptyFlow(),
    )

}