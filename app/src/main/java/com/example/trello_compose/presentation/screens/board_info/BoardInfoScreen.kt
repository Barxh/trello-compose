package com.example.trello_compose.presentation.screens.board_info

import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageOnly
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.trello_compose.R
import com.example.trello_compose.domain.model.Board
import com.example.trello_compose.domain.model.User
import com.example.trello_compose.presentation.common_components.ConfirmationDialog
import com.example.trello_compose.presentation.common_components.ConfirmationToolbar
import com.example.trello_compose.presentation.common_components.ErrorScreen
import com.example.trello_compose.presentation.common_components.LoadingScreen
import com.example.trello_compose.presentation.common_components.SimpleToolbar
import com.example.trello_compose.presentation.screens.add_board.BoardForm
import com.example.trello_compose.presentation.util.AllDevicePreviews
import com.example.trello_compose.presentation.util.DeviceConfiguration
import kotlinx.coroutines.flow.Flow

@Composable
fun BoardInfoScreen(
    state: BoardInfoState,
    onAction: (BoardInfoAction) -> Unit,
    eventFlow: Flow<BoardInfoEvent>,
    navigateBack: () -> Unit,
    navigateToMainScreen: () -> Unit
) {

    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            onAction(BoardInfoAction.ImagePickClick(uri))
        }
    val deviceConfiguration = DeviceConfiguration.defineDeviceConfiguration(
        currentWindowAdaptiveInfo().windowSizeClass
    )
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        eventFlow.collect { event ->
            when (event) {
                BoardInfoEvent.NavigateBack -> {
                    navigateBack()
                }

                BoardInfoEvent.NavigateToMainScreen -> {
                    navigateToMainScreen()
                }

                is BoardInfoEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    when {
        state.errorMessage.isNotEmpty() -> {
            ErrorScreen(
                errorMessage = state.errorMessage,
                isPhone = deviceConfiguration.isPhone
            )
        }
        else -> {
            BoardContent(
                isEditing = state.isEditing,
                onConfirmBoardEditClick = { onAction(BoardInfoAction.ConfirmBoardEditClick)},
                onCancelBoardEditClick = { onAction(BoardInfoAction.CancelBoardEditClick)},
                isPhone = deviceConfiguration.isPhone,
                onBackButtonClick = { onAction(BoardInfoAction.BackButtonClick)},
                isOwner = state.isOwner,
                onEditButtonClick = { onAction(BoardInfoAction.EditButtonClick)},
                onDeleteBoardClick = { onAction(BoardInfoAction.DeleteBoardClick)},
                onBoardNameChange = { onAction(BoardInfoAction.BoardNameChange(it)) },
                onBoardDescriptionChange = {onAction(BoardInfoAction.BoardDescriptionChange(it))},
                onPickImageClick = { launcher.launch(PickVisualMediaRequest(ImageOnly)) },
                onRemoveImageClick = {onAction(BoardInfoAction.RemoveImageClick)},
                isLandscape = deviceConfiguration.isLandscape,
                board = state.board
            )
        }
    }
    if (state.isLoading) {
        LoadingScreen()
    }
    if (state.isConfirmingDeletion) {
        ConfirmationDialog(
            dismissDialog = {onAction(BoardInfoAction.DismissDeletionDialog)},
            dialogText = "Are you sure you want to delete ${state.board.name} board",
            isPhone = deviceConfiguration.isPhone,
            onConfirmButtonClick = {onAction(BoardInfoAction.ConfirmBoardDeletionClick)}
        )
    }

}

@Composable
fun BoardContent(
    isEditing: Boolean,
    onConfirmBoardEditClick: () -> Unit,
    onCancelBoardEditClick: () -> Unit,
    isPhone: Boolean,
    onBackButtonClick: () -> Unit,
    isOwner: Boolean,
    onEditButtonClick: () -> Unit,
    onDeleteBoardClick: () -> Unit,
    onBoardNameChange: (String) -> Unit,
    onBoardDescriptionChange: (String) -> Unit,
    onPickImageClick: () -> Unit,
    onRemoveImageClick: () -> Unit,
    isLandscape: Boolean,
    board: Board
) {
    Scaffold(
        topBar = {
            if (isEditing) {
                ConfirmationToolbar(
                    isPhone = isPhone,
                    title = stringResource(R.string.edit_board),
                    onCancellationClicked = onCancelBoardEditClick,
                    onConfirmationClicked = onConfirmBoardEditClick
                )
            } else {
                BoardInfoToolbar(
                    isPhone = isPhone,
                    onBackButtonClick = onBackButtonClick,
                    isOwner = isOwner,
                    onEditButtonClick = onEditButtonClick,
                    onDeleteBoardClick = onDeleteBoardClick
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
                .padding(top = 15.dp)
                .padding(horizontal = 20.dp)
        ) {
            item {
                if (isEditing) {
                    BoardForm(
                        name = board.name,
                        onNameChange = onBoardNameChange,
                        isPhone = isPhone,
                        description = board.description,
                        onDescriptionChange = onBoardDescriptionChange,
                        image = board.image,
                        onPickImageClicked = onPickImageClick,
                        onRemoveImageClicked = onRemoveImageClick
                    )
                } else {
                    BoardInfoViewContent(
                        isPhone = isPhone,
                        isLandscape = isLandscape,
                        board = board
                    )
                }
            }

        }

    }
}

@Composable
fun BoardInfoToolbar(
    isPhone: Boolean,
    onBackButtonClick: () -> Unit,
    isOwner: Boolean,
    onEditButtonClick: () -> Unit,
    onDeleteBoardClick: () -> Unit
) {
    SimpleToolbar(
        title = stringResource(R.string.board_info),
        isPhone = isPhone,
        navigationIcon = {
            IconButton(onClick = onBackButtonClick) {
                Icon(
                    imageVector = Icons.Default.ArrowBackIosNew,
                    contentDescription = stringResource(R.string.back_button),
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        },
        actions = {
            if (isOwner) {
                IconButton(onClick = onEditButtonClick) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = stringResource(R.string.edit_board_info),
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
                IconButton(onClick = onDeleteBoardClick) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = stringResource(R.string.delete_board),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    )
}

@Composable
fun BoardInfoViewContent(
    modifier: Modifier = Modifier,
    isPhone: Boolean,
    isLandscape: Boolean,
    board: Board
) {
    Column(
        modifier = modifier.fillMaxSize()
    ) {
        if (isLandscape) {
            Row {
                BoardImage(
                    boardImage = board.image,
                    modifier = Modifier
                        .size(
                            size = if (isPhone) 180.dp else 210.dp
                        )
                        .clip(CircleShape)
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant,
                            shape = CircleShape
                        ),

                    )
                Column(modifier = Modifier.padding(start = 40.dp)) {
                    BoardTitle(
                        modifier = Modifier.padding(top = if (isPhone) 10.dp else 0.dp),
                        isPhone = isPhone,
                        boardName = board.name
                    )

                    CreatedBySection(
                        modifier = Modifier.padding(top = 20.dp),
                        isPhone = isPhone,
                        createdByName = board.createdBy.name,
                        createdByImage = board.createdBy.image
                    )

                }
            }
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 5.dp),
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outline
            )
            DescriptionCard(
                isPhone = isPhone,
                boardDescription = board.description
            )
        } else {
            BoardImage(
                modifier = Modifier
                    .padding(horizontal = if (isPhone) 50.dp else 125.dp)
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(CircleShape)
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                        shape = CircleShape
                    ),
                boardImage = board.image
            )
            BoardTitle(
                modifier = Modifier
                    .padding(top = 15.dp)
                    .fillMaxWidth(),
                isPhone = isPhone,
                boardName = board.name
            )

            HorizontalDivider(modifier = Modifier.padding(top = 10.dp))

            CreatedBySection(
                modifier = Modifier.padding(top = 30.dp),
                isPhone = isPhone,
                createdByName = board.createdBy.name,
                createdByImage = board.createdBy.image
            )

            DescriptionCard(
                modifier = Modifier.padding(top = 20.dp),
                isPhone = isPhone,
                boardDescription = board.description
            )

        }


    }
}


@Composable
fun BoardImage(modifier: Modifier = Modifier, boardImage: String) {
    AsyncImage(
        model = boardImage,
        contentDescription = stringResource(R.string.board_image),
        modifier = modifier,
        contentScale = ContentScale.Fit,
        placeholder = painterResource(R.drawable.img_team_placeholder),
        error = painterResource(R.drawable.img_team_placeholder),
        onError = {
            Log.e("Image", "${it.result.throwable.message}|| $boardImage")
        }
    )
}

@Composable
fun BoardTitle(modifier: Modifier = Modifier, isPhone: Boolean, boardName: String) {
    Text(
        modifier = modifier,
        text = boardName,
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.onSurface,
        autoSize = TextAutoSize.StepBased(
            minFontSize = if (isPhone) MaterialTheme.typography.headlineSmall.fontSize else MaterialTheme.typography.displaySmall.fontSize,
            maxFontSize = if (isPhone) MaterialTheme.typography.headlineMedium.fontSize else MaterialTheme.typography.displayMedium.fontSize
        )
    )
}

@Composable
fun CreatedBySection(
    modifier: Modifier = Modifier,
    isPhone: Boolean,
    createdByName: String,
    createdByImage: String
) {
    Column(modifier = modifier) {
        Text(
            modifier = Modifier.padding(top = 25.dp),
            text = stringResource(R.string.created_by),
            autoSize = TextAutoSize.StepBased(
                minFontSize = if (isPhone) MaterialTheme.typography.titleSmall.fontSize else MaterialTheme.typography.headlineSmall.fontSize,
                maxFontSize = if (isPhone) MaterialTheme.typography.titleMedium.fontSize else MaterialTheme.typography.headlineMedium.fontSize
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
        Row(
            modifier = Modifier.padding(top = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                modifier = Modifier
                    .size(size = if (isPhone) 60.dp else 80.dp)
                    .clip(CircleShape)
                    .padding(end = 10.dp),
                model = createdByImage,
                contentDescription = stringResource(R.string.user_image),
                placeholder = painterResource(R.drawable.img_user_place_holder),
                error = painterResource(R.drawable.img_user_place_holder)
            )
            Text(
                text = createdByName,
                autoSize = TextAutoSize.StepBased(
                    minFontSize = if (isPhone) MaterialTheme.typography.titleMedium.fontSize else MaterialTheme.typography.headlineMedium.fontSize,
                    maxFontSize = if (isPhone) MaterialTheme.typography.titleLarge.fontSize else MaterialTheme.typography.headlineLarge.fontSize
                ),
                color = MaterialTheme.colorScheme.onSurface
            )

        }
    }

}

@Composable
fun DescriptionCard(modifier: Modifier = Modifier, isPhone: Boolean, boardDescription: String) {
    Card(
        modifier = modifier
            .padding(top = 10.dp)
            .fillMaxWidth(),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 5.dp)
    ) {
        Column(modifier = Modifier.padding(15.dp)) {
            Text(
                text = stringResource(R.string.description),
                autoSize = TextAutoSize.StepBased(
                    minFontSize = if (isPhone) MaterialTheme.typography.titleMedium.fontSize else MaterialTheme.typography.headlineMedium.fontSize,
                    maxFontSize = if (isPhone) MaterialTheme.typography.titleLarge.fontSize else MaterialTheme.typography.headlineLarge.fontSize
                ),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.outline
            )
            Text(
                modifier = Modifier.padding(top = 10.dp),
                text = if (boardDescription.isNotEmpty()) boardDescription else stringResource(R.string.no_description),
                autoSize = TextAutoSize.StepBased(
                    minFontSize = if (isPhone) MaterialTheme.typography.bodyMedium.fontSize else MaterialTheme.typography.titleMedium.fontSize,
                    maxFontSize = if (isPhone) MaterialTheme.typography.bodyLarge.fontSize else MaterialTheme.typography.titleLarge.fontSize
                ),
                color = MaterialTheme.colorScheme.outline
            )
        }

    }
}

@AllDevicePreviews
@Composable
fun Preview() {
    val deviceConfiguration = DeviceConfiguration.defineDeviceConfiguration(
        currentWindowAdaptiveInfo().windowSizeClass
    )
    BoardContent(
        isEditing = false,
        onConfirmBoardEditClick = {},
        onCancelBoardEditClick = {},
        isPhone = deviceConfiguration.isPhone,
        onBackButtonClick = {},
        isOwner = true,
        onEditButtonClick = {},
        onDeleteBoardClick = {},
        onBoardNameChange = {},
        onBoardDescriptionChange = {},
        onPickImageClick = {},
        onRemoveImageClick = {},
        isLandscape = deviceConfiguration.isLandscape,
        board = Board(name = "Board", createdBy = User(name = "Nikola"))
    )

}