package com.example.trello_compose.presentation.screens.add_board

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.trello_compose.R
import com.example.trello_compose.presentation.common_components.SimpleButton
import com.example.trello_compose.presentation.common_components.SimpleTextField
import com.example.trello_compose.presentation.common_components.SimpleToolbar
import com.example.trello_compose.presentation.screens.add_board.components.AddBoardImagePickerSection
import com.example.trello_compose.presentation.util.AllDevicePreviews
import com.example.trello_compose.presentation.util.DeviceConfiguration
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import java.io.File

@Composable
fun AddBoardScreen(
    state: AddBoardState,
    event: Flow<AddBoardEvent>,
    onAction: (AddBoardAction) -> Unit,
    navigateBack: () -> Unit,
) {
    val deviceConfiguration = DeviceConfiguration.defineDeviceConfiguration(
        currentWindowAdaptiveInfo().windowSizeClass
    )
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        onAction(AddBoardAction.PickImage(context, uri))
    }

    LaunchedEffect(Unit) {
        event.collect { pickedEvent ->
            when (pickedEvent) {
                AddBoardEvent.NavigateBack -> navigateBack()
                is AddBoardEvent.ShowToast -> {
                    Toast.makeText(context, pickedEvent.message, Toast.LENGTH_SHORT)
                }
            }
        }
    }

    Scaffold(
        topBar = {
            AddBoardToolbar(
                isPhone = deviceConfiguration.isPhone,
                onBackButtonClicked = { onAction(AddBoardAction.BackButtonClick) }
            )
        },
        bottomBar = {
            SimpleButton(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                onClick = { onAction(AddBoardAction.AddBoardClick) },
                text = stringResource(R.string.add_board),
                isPhone = deviceConfiguration.isPhone
            )
        }
    ) { paddingValues ->

        when (deviceConfiguration) {
            DeviceConfiguration.PHONE_PORTRAIT -> {
                AddBoardForm(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            top = paddingValues.calculateTopPadding() + 15.dp,
                            bottom = paddingValues.calculateBottomPadding(),
                            start = 10.dp,
                            end = 10.dp
                        )
                        .verticalScroll(state = rememberScrollState()),
                    name = state.name,
                    onNameChange = { onAction(AddBoardAction.NameChange(it)) },
                    isPhone = deviceConfiguration.isPhone,
                    description = state.description,
                    onDescriptionChange = { onAction(AddBoardAction.DescriptionChange(it)) },
                    image = state.image,
                    onPickImageClicked = { launcher.launch(PickVisualMediaRequest(mediaType = PickVisualMedia.ImageOnly)) },
                    onRemoveImageClicked = { onAction(AddBoardAction.RemoveImage) }
                )
            }

            DeviceConfiguration.PHONE_LANDSCAPE,
            DeviceConfiguration.TABLET_PORTRAIT,
            DeviceConfiguration.TABLET_LANDSCAPE -> {

                Column( modifier = Modifier.fillMaxSize().padding(paddingValues).verticalScroll(rememberScrollState())) {
                    LandscapeAddBoardContent(
                        name = state.name,
                        onNameChange = { onAction(AddBoardAction.NameChange(it)) },
                        isPhone = deviceConfiguration.isPhone,
                        description = state.description,
                        onDescriptionChange = { onAction(AddBoardAction.DescriptionChange(it)) },
                        image = state.image,
                        onPickImageClicked = { launcher.launch(PickVisualMediaRequest(mediaType = PickVisualMedia.ImageOnly)) },
                        onRemoveImageClicked = { onAction(AddBoardAction.RemoveImage) },
                        isLandscape = deviceConfiguration.isLandscape
                    )
                }

            }
        }

    }
}

@Composable
fun LandscapeAddBoardContent(
    modifier: Modifier = Modifier,
    name: String,
    onNameChange: (String) -> Unit,
    isPhone: Boolean,
    isLandscape: Boolean,
    description: String,
    onDescriptionChange: (String) -> Unit,
    image: File?,
    onPickImageClicked: () -> Unit,
    onRemoveImageClicked: () -> Unit
) {
    BoxWithConstraints(modifier = modifier) {
        val formPadding = if (isLandscape) maxWidth * 2 / 10 else maxWidth / 10
        Card(
            modifier = Modifier.padding(horizontal = formPadding).align(Alignment.Center).padding(vertical = 15.dp),
            shape = RoundedCornerShape(15.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 10.dp)
        ) {
            AddBoardForm(
                modifier = Modifier
                    .padding(all = if(isPhone) 15.dp else 30.dp),
                name = name,
                onNameChange = onNameChange,
                isPhone = isPhone,
                description = description,
                onDescriptionChange = onDescriptionChange,
                image = image,
                onPickImageClicked = onPickImageClicked,
                onRemoveImageClicked = onRemoveImageClicked
            )

        }
    }
}

@Composable
fun AddBoardToolbar(isPhone: Boolean, onBackButtonClicked: () -> Unit) {
    SimpleToolbar(
        stringResource(R.string.add_board),
        isPhone = isPhone,
        navigationIcon = {
            IconButton(onClick = onBackButtonClicked) {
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
fun AddBoardForm(
    modifier: Modifier = Modifier,
    name: String,
    onNameChange: (String) -> Unit,
    isPhone: Boolean,
    description: String,
    onDescriptionChange: (String) -> Unit,
    image: File?,
    onPickImageClicked: () -> Unit,
    onRemoveImageClicked: () -> Unit
) {
    Column(modifier = modifier) {
        SimpleTextField(
            modifier = Modifier.fillMaxWidth(),
            value = name,
            onValueChange = onNameChange,
            isPhone = isPhone,
            label = stringResource(R.string.name_label),
            keyboardType = KeyboardType.Text
        )
        Spacer(modifier = Modifier.height(15.dp))

        SimpleTextField(
            modifier = Modifier.fillMaxWidth(),
            value = description,
            onValueChange = onDescriptionChange,
            isPhone = isPhone,
            label = stringResource(R.string.description),
            keyboardType = KeyboardType.Text
        )

        Spacer(modifier = Modifier.height(15.dp))
        AddBoardImagePickerSection(
            image = image,
            onPickImageClicked = onPickImageClicked,
            onRemoveImageClicked = onRemoveImageClicked,
            isPhone = isPhone

        )
    }
}

@AllDevicePreviews
@Composable
fun AddBoardScreenPreview() {
    AddBoardScreen(
        state = AddBoardState(), //image = File("/storage/emulated/0/Download/test.txt")
        event = emptyFlow(),
        onAction = {},
        navigateBack = {}
    )
}