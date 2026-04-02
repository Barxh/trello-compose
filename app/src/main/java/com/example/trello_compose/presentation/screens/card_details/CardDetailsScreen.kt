package com.example.trello_compose.presentation.screens.card_details

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.trello_compose.R
import com.example.trello_compose.domain.model.Card
import com.example.trello_compose.domain.model.User
import com.example.trello_compose.presentation.common_components.ConfirmationDialog
import com.example.trello_compose.presentation.common_components.ConfirmationToolbar
import com.example.trello_compose.presentation.common_components.ErrorScreen
import com.example.trello_compose.presentation.common_components.LoadingScreen
import com.example.trello_compose.presentation.common_components.SimpleToolbar
import com.example.trello_compose.presentation.common_components.TransparentBackgroundTextField
import com.example.trello_compose.presentation.screens.card_details.components.PickLabelDialog
import com.example.trello_compose.presentation.screens.card_details.components.PickMembersDialog
import com.example.trello_compose.presentation.util.AllDevicePreviews
import com.example.trello_compose.presentation.util.DeviceConfiguration
import com.example.trello_compose.presentation.util.hexToColorOrNull
import com.example.trello_compose.presentation.util.toHexString
import com.example.trello_compose.presentation.util.toUiDate
import kotlinx.coroutines.flow.Flow
import java.util.Date

@Composable
fun CardDetailsScreen(
    state: CardDetailsState,
    eventFlow: Flow<CardDetailsEvent>,
    onAction: (CardDetailsAction) -> Unit,
    navigateBack: () -> Unit
) {
    val deviceConfiguration = DeviceConfiguration.defineDeviceConfiguration(
        currentWindowAdaptiveInfo().windowSizeClass
    )
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        eventFlow.collect { event ->
            when (event) {
                CardDetailsEvent.NavigateBack -> {
                    navigateBack()
                }

                is CardDetailsEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    when {
        state.errorMessage.isNotBlank() -> {
            ErrorScreen(
                errorMessage = state.errorMessage,
                isPhone = deviceConfiguration.isPhone
            )
        }

        else -> {
            CardDetailsContent(
                isPhone = deviceConfiguration.isPhone,
                card = state.card,
                onCardTitleChange = { onAction(CardDetailsAction.CardTitleChange(it)) },
                onCardDescriptionChange = { onAction(CardDetailsAction.CardDescriptionChange(it)) },
                onLabelsSectionClick = { onAction(CardDetailsAction.LabelSectionClick) },
                onMembersSectionClick = { onAction(CardDetailsAction.MembersSectionClick) },
                onDueDateSectionClick = { onAction(CardDetailsAction.DueDateSectionCLick) },
                onConfirmEditClick = { onAction(CardDetailsAction.ConfirmEditClick) },
                onCancelEditClick = { onAction(CardDetailsAction.CancelEditClick) },
                isEdited = state.isEdited,
                onDeleteButtonClick = { onAction(CardDetailsAction.DeleteButtonClick) },
                onBackButtonClick = { onAction(CardDetailsAction.BackButtonClick) },
                isChoosingLabel = state.isChoosingLabel,
                onColorClick = { onAction(CardDetailsAction.ColorClick(it))},
                onDismissLabelDialogClick = { onAction(CardDetailsAction.DismissLabelDialogClick)},
                onDismissMembersDialogClick = { onAction(CardDetailsAction.DismissMembersDialogClick)},
                boardUsers = state.boardUsers,
                isChoosingMembers = state.isChoosingMembers,
                isChoosingDueDate = state.isChoosingDueDate,
                onDismissDatePickerClick = { onAction(CardDetailsAction.DismissDatePickerClick)},
                onConfirmDatePickClick = { onAction(CardDetailsAction.ConfirmDatePickClick(it))},
                isConfirmingDeletion = state.isConfirmingDeletion,
                onConfirmDeleteClick = { onAction(CardDetailsAction.ConfirmDeleteClick)},
                onDismissDeletionDialog = { onAction(CardDetailsAction.DismissDeletionDialog)},
                onMemberPickClick = { onAction(CardDetailsAction.MemberPickClick(it))}
            )
        }
    }
    if (state.isLoading) {
        LoadingScreen()
    }

}

@Composable
fun CardDetailsContent(
    modifier: Modifier = Modifier,
    isPhone: Boolean,
    card: Card,
    onCardTitleChange: (String) -> Unit,
    onCardDescriptionChange: (String) -> Unit,
    onLabelsSectionClick: () -> Unit,
    onMembersSectionClick: () -> Unit,
    onDueDateSectionClick: () -> Unit,
    onConfirmEditClick: () -> Unit,
    onCancelEditClick: () -> Unit,
    isEdited: Boolean,
    onDeleteButtonClick: () -> Unit,
    onBackButtonClick: () -> Unit,
    isChoosingLabel: Boolean,
    onColorClick: (Color) -> Unit,
    onDismissLabelDialogClick: () -> Unit,
    onDismissMembersDialogClick: () -> Unit,
    boardUsers: List<User>,
    isChoosingMembers: Boolean,
    isChoosingDueDate: Boolean,
    onDismissDatePickerClick: () -> Unit,
    onConfirmDatePickClick: (Long?) -> Unit,
    isConfirmingDeletion: Boolean,
    onConfirmDeleteClick: () -> Unit,
    onDismissDeletionDialog: () -> Unit,
    onMemberPickClick: (User) -> Unit
) {
    Scaffold(topBar = {
        CardDetailsToolbars(
            isPhone = isPhone,
            onBackButtonClick = onBackButtonClick,
            onDeleteButtonClick = onDeleteButtonClick,
            isEdited = isEdited,
            onCancelEditClick = onCancelEditClick,
            onConfirmEditClick = onConfirmEditClick
        )
    }) { innerPadding ->
        LazyColumn(
            modifier = modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            item {
                Spacer(Modifier.height(20.dp))
                CardDetailsTitleSection(
                    isPhone = isPhone,
                    cardTitle = card.name,
                    onCardTitleChange = onCardTitleChange
                )
                Spacer(Modifier.height(25.dp))
                CardDetailsDescriptionSection(
                    isPhone = isPhone,
                    cardDescription = card.description,
                    onCardDescriptionChange = onCardDescriptionChange
                )
                Spacer(Modifier.height(20.dp))
                CardDetailsLabelsSection(
                    modifier = Modifier.clickable(onClick = onLabelsSectionClick),
                    isPhone = isPhone,
                    cardLabel = card.labelColor
                )
                Spacer(Modifier.height(20.dp))
                CardDetailsMembersSection(
                    modifier = Modifier.clickable(onClick = onMembersSectionClick),
                    isPhone = isPhone,
                    cardMembersList = card.assignedTo
                )
                Spacer(Modifier.height(20.dp))
                CardDetailsDueDateSection(
                    modifier = Modifier.clickable(onClick = onDueDateSectionClick),
                    cardDueDate = card.dueDate,
                    isPhone = isPhone
                )
                Spacer(Modifier.height(20.dp))

            }
        }
        if (isChoosingLabel) {
            PickLabelDialog(
                onDismissLabelDialogClick = onDismissLabelDialogClick,
                isPhone = isPhone,
                cardColor = card.labelColor,
                onColorClick = onColorClick
            )
        }
        if (isChoosingMembers) {
            PickMembersDialog(
                onDismissMembersDialogClick = onDismissMembersDialogClick,
                isPhone = isPhone,
                boardUsers = boardUsers,
                cardMembers = card.assignedTo,
                onMemberPickClick = onMemberPickClick

            )
        }
        if (isChoosingDueDate) {
            val datePickerState =
                rememberDatePickerState(
                    if (card.dueDate == 0L) null else card.dueDate,
                    selectableDates = object : SelectableDates {
                        override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                            return utcTimeMillis >= System.currentTimeMillis()
                        }
                    })
            DatePickerDialog(
                modifier = Modifier.background(MaterialTheme.colorScheme.surfaceContainerLowest),
                onDismissRequest = onDismissDatePickerClick,
                confirmButton = {
                    TextButton(
                        onClick = {
                            onConfirmDatePickClick(datePickerState.selectedDateMillis)
                        }
                    ) {
                        Text(
                            text = stringResource(R.string.done),
                            color = MaterialTheme.colorScheme.primary,
                            style = if (isPhone) MaterialTheme.typography.titleMedium else MaterialTheme.typography.headlineSmall
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = onDismissDatePickerClick
                    ) {
                        Text(
                            text = stringResource(R.string.cancel),
                            color = MaterialTheme.colorScheme.error,
                            style = if (isPhone) MaterialTheme.typography.titleMedium else MaterialTheme.typography.headlineSmall
                        )
                    }
                }
            ) {
                DatePicker(datePickerState)
            }
        }
        if (isConfirmingDeletion) {
            ConfirmationDialog(
                dismissDialog = onDismissDeletionDialog,
                dialogText = "Are you sure you want to delete ${card.name} card?",
                isPhone = isPhone,
                onConfirmButtonClick = onConfirmDeleteClick
            )
        }
    }


}

@Composable
fun CardDetailsToolbars(
    isPhone: Boolean,
    onBackButtonClick: () -> Unit,
    onDeleteButtonClick: () -> Unit,
    isEdited: Boolean,
    onCancelEditClick: () -> Unit,
    onConfirmEditClick: () -> Unit
) {
    if (isEdited) {
        ConfirmationToolbar(
            isPhone = isPhone,
            title = stringResource(R.string.edit_card),
            onCancellationClicked = onCancelEditClick,
            onConfirmationClicked = onConfirmEditClick
        )
    } else {
        SimpleToolbar(
            title = stringResource(R.string.card_details),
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
                IconButton(onClick = onDeleteButtonClick) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = stringResource(R.string.delete),
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        )
    }

}


@Composable
fun CardDetailsTitleSection(
    modifier: Modifier = Modifier,
    isPhone: Boolean,
    cardTitle: String,
    onCardTitleChange: (String) -> Unit
) {
    Column(modifier = modifier.background(MaterialTheme.colorScheme.surfaceContainerLowest)) {
        HorizontalDivider()
        TransparentBackgroundTextField(
            modifier = Modifier
                .padding(vertical = 15.dp, horizontal = 20.dp)
                .fillMaxWidth(),
            value = cardTitle,
            onValueChange = onCardTitleChange,
            placeholder = stringResource(R.string.card_name),
            textStyle = if (isPhone) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.headlineLarge,
            singleLine = false
        )
        HorizontalDivider(modifier = Modifier.fillMaxWidth())
    }
}

@Composable
fun CardDetailsDescriptionSection(
    modifier: Modifier = Modifier,
    isPhone: Boolean,
    cardDescription: String,
    onCardDescriptionChange: (String) -> Unit
) {
    Column(modifier = modifier.background(MaterialTheme.colorScheme.surfaceContainerLowest)) {
        HorizontalDivider()

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(vertical = 20.dp, horizontal = 15.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Description,
                contentDescription = stringResource(R.string.description),
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier
                    .size(size = if (isPhone) 24.dp else 36.dp)
            )
            Spacer(Modifier.width(15.dp))
            TransparentBackgroundTextField(
                value = cardDescription,
                onValueChange = onCardDescriptionChange,
                placeholder = stringResource(R.string.add_card_description),
                minLines = 2,
                singleLine = false,
                textStyle = if (isPhone) MaterialTheme.typography.titleMedium else MaterialTheme.typography.headlineSmall,
                modifier = Modifier.fillMaxWidth()
            )

        }

        HorizontalDivider()
    }
}

@Composable
fun CardDetailsLabelsSection(modifier: Modifier = Modifier, isPhone: Boolean, cardLabel: String) {
    Column(modifier = modifier.background(MaterialTheme.colorScheme.surfaceContainerLowest)) {
        HorizontalDivider()

        Row(
            modifier = Modifier.padding(vertical = 20.dp, horizontal = 15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_sell),
                contentDescription = stringResource(R.string.labels),
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(size = if (isPhone) 24.dp else 36.dp)
            )
            Spacer(modifier = Modifier.width(15.dp))
            if (cardLabel.isNotBlank()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(height = if (isPhone) 36.dp else 48.dp),
                    shape = RoundedCornerShape(5.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = cardLabel.hexToColorOrNull() ?: Color.Transparent
                    )
                ) {}
            } else {
                Text(
                    text = stringResource(R.string.labels),
                    color = MaterialTheme.colorScheme.outline,
                    style = if (isPhone) MaterialTheme.typography.titleMedium else MaterialTheme.typography.headlineSmall
                )
            }
        }

        HorizontalDivider()
    }
}

@Composable
fun CardDetailsMembersSection(
    modifier: Modifier = Modifier,
    isPhone: Boolean,
    cardMembersList: List<User>
) {
    Column(modifier = modifier.background(MaterialTheme.colorScheme.surfaceContainerLowest)) {
        HorizontalDivider()

        Row(
            modifier = Modifier.padding(vertical = 20.dp, horizontal = 15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.PersonOutline,
                contentDescription = stringResource(R.string.members),
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(if (isPhone) 24.dp else 36.dp)
            )
            Spacer(Modifier.width(15.dp))
            if (cardMembersList.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    items(items = cardMembersList, key = { user -> user.id }) { user ->
                        AsyncImage(
                            model = user.image,
                            contentDescription = stringResource(R.string.user_image),
                            placeholder = painterResource(R.drawable.img_user_place_holder),
                            error = painterResource(R.drawable.img_user_place_holder),
                            modifier = Modifier
                                .clip(CircleShape)
                                .size(if (isPhone) 48.dp else 60.dp),
                            contentScale = ContentScale.Fit
                        )
                    }
                }
            } else {
                Text(
                    text = stringResource(R.string.members),
                    color = MaterialTheme.colorScheme.outline,
                    style = if (isPhone) MaterialTheme.typography.titleMedium else MaterialTheme.typography.headlineSmall
                )
            }


        }

        HorizontalDivider()
    }
}

@Composable
fun CardDetailsDueDateSection(modifier: Modifier = Modifier, cardDueDate: Long, isPhone: Boolean) {
    Column(modifier = modifier.background(MaterialTheme.colorScheme.surfaceContainerLowest)) {
        HorizontalDivider()

        Row(
            modifier = Modifier.padding(vertical = 20.dp, horizontal = 15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.AccessTime,
                contentDescription = stringResource(R.string.due_date),
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(if (isPhone) 24.dp else 36.dp)
            )
            Spacer(Modifier.width(15.dp))
            Text(
                text = if (cardDueDate != 0L) cardDueDate.toUiDate() else stringResource(R.string.due_date),
                color = if (cardDueDate != 0L) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline,
                style = if (isPhone) MaterialTheme.typography.titleMedium else MaterialTheme.typography.headlineSmall
            )

        }

        HorizontalDivider()
    }
}

@AllDevicePreviews
@Composable
fun CardDetailsPreview() {
    val deviceConfiguration = DeviceConfiguration.defineDeviceConfiguration(
        currentWindowAdaptiveInfo().windowSizeClass
    )
    CardDetailsContent(
        modifier = Modifier.fillMaxSize(),
        isPhone = deviceConfiguration.isPhone,
        card = Card(
            name = "Card",
            description = "Description about card",
            labelColor = Color.Red.toHexString(),
            assignedTo = listOf(User(id = "1"), User(id = "2")),
            dueDate = Date().time
        ),
        onCardTitleChange = {},
        onCardDescriptionChange = {},
        onLabelsSectionClick = {},
        onMembersSectionClick = {},
        onDueDateSectionClick = {},
        onConfirmEditClick = {},
        onCancelEditClick = {},
        isEdited = false,
        onDeleteButtonClick = {},
        onBackButtonClick = {},
        isChoosingLabel = false,
        onColorClick = {},
        onDismissLabelDialogClick = {},
        onDismissMembersDialogClick = {},
        boardUsers = emptyList(),
        isChoosingMembers = false,
        isChoosingDueDate = false,
        onDismissDatePickerClick = {},
        onConfirmDatePickClick = {},
        isConfirmingDeletion = false,
        onConfirmDeleteClick = {},
        onDismissDeletionDialog = {},
        onMemberPickClick = {}
    )
}