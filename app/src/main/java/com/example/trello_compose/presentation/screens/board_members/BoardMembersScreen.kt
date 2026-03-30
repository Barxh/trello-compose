package com.example.trello_compose.presentation.screens.board_members

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.HorizontalRule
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
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.trello_compose.R
import com.example.trello_compose.domain.model.User
import com.example.trello_compose.presentation.common_components.ConfirmationDialog
import com.example.trello_compose.presentation.common_components.ErrorScreen
import com.example.trello_compose.presentation.common_components.LoadingScreen
import com.example.trello_compose.presentation.common_components.SimpleToolbar
import com.example.trello_compose.presentation.screens.board_members.components.MemberAdditionDialog
import com.example.trello_compose.presentation.util.AllDevicePreviews
import com.example.trello_compose.presentation.util.DeviceConfiguration
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

@Composable
fun BoardMembersScreen(
    state: BoardMembersState,
    onAction: (BoardMembersAction) -> Unit,
    eventFlow: Flow<BoardMembersEvent>,
    navigateBack: () -> Unit
) {
    val deviceConfiguration = DeviceConfiguration.defineDeviceConfiguration(
        currentWindowAdaptiveInfo().windowSizeClass
    )
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        eventFlow.collect { event ->
            when (event) {
                BoardMembersEvent.NavigateBack -> {
                    navigateBack()
                }

                is BoardMembersEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    BackHandler(onBack = {onAction(BoardMembersAction.BackButtonClick)})
    when {
        state.errorMessage.isNotEmpty() -> ErrorScreen(
            errorMessage = state.errorMessage,
            isPhone = deviceConfiguration.isPhone
        )

        else -> {
            BoardMembersContent(
                membersList = state.membersList,
                isPhone = deviceConfiguration.isPhone,
                onBackButtonClicked = { onAction(BoardMembersAction.BackButtonClick) },
                isOwner = state.isOwner,
                onAddButtonClicked = { onAction(BoardMembersAction.AddButtonClick) },
                onDeleteMemberClick = { onAction(BoardMembersAction.DeleteMemberClick(it)) }
            )
        }
    }
    if (state.isAddingMember) {
        MemberAdditionDialog(
            cancelDialog = { onAction(BoardMembersAction.CancelMemberAddition) },
            isPhone = deviceConfiguration.isPhone,
            onAddButtonClick = { onAction(BoardMembersAction.AddMemberConfirmClick(it)) }
        )
    }
    if (state.isDeletingMember) {
        ConfirmationDialog(
            dismissDialog = { onAction(BoardMembersAction.CancelMemberRemovingClick) },
            dialogText = "Are you sure you want to remove user ${state.userForDeletion} from ${state.boardName}?",
            isPhone = deviceConfiguration.isPhone,
            onConfirmButtonClick = { onAction(BoardMembersAction.MemberRemovingConfirmClick) }
        )
    }
    if (state.isLoading) {
        LoadingScreen()
    }

}

@Composable
fun BoardMembersContent(
    membersList: List<User>,
    isPhone: Boolean,
    onBackButtonClicked: () -> Unit,
    isOwner: Boolean,
    onAddButtonClicked: () -> Unit,
    onDeleteMemberClick: (String) -> Unit
) {
    Scaffold(
        topBar = {
            BoardMembersToolbar(
                isPhone = isPhone,
                onBackButtonClicked = onBackButtonClicked,
                isOwner = isOwner,
                onAddButtonClicked = onAddButtonClicked
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.surface)
        ) {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                itemsIndexed(items = membersList, key = { _, member -> member.id }) { index, user ->
                    MemberItem(
                        modifier = Modifier.heightIn(max = if (isPhone) 90.dp else 120.dp),
                        user = user,
                        isOwner = isOwner,
                        isAdmin = index == 0,
                        onDeleteMemberClick = onDeleteMemberClick,
                        isPhone = isPhone
                    )

                }
            }
        }
    }

}

@Composable
fun BoardMembersToolbar(
    isPhone: Boolean,
    onBackButtonClicked: () -> Unit,
    isOwner: Boolean,
    onAddButtonClicked: () -> Unit
) {
    SimpleToolbar(
        title = stringResource(R.string.board_members),
        isPhone = isPhone,
        navigationIcon = {
            IconButton(
                onClick = onBackButtonClicked
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBackIosNew,
                    contentDescription = stringResource(R.string.back_button),
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        },
        actions = {
            if (isOwner) {
                IconButton(
                    onClick = onAddButtonClicked
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = stringResource(R.string.add_member),
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }

        }
    )
}

@Composable
fun MemberItem(
    modifier: Modifier = Modifier,
    user: User,
    isOwner: Boolean,
    isAdmin: Boolean,
    onDeleteMemberClick: (String) -> Unit,
    isPhone: Boolean
) {
    Column(modifier = modifier) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Row(modifier = Modifier) {
                AsyncImage(
                    model = user.image,
                    contentDescription = stringResource(R.string.user_image),
                    placeholder = painterResource(R.drawable.img_user_place_holder),
                    error = painterResource(R.drawable.img_user_place_holder),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .padding(15.dp)
                        .size(size = if (isPhone) 60.dp else 90.dp)
                        .clip(CircleShape)
                )
                Column(
                    modifier = Modifier
                        .padding(vertical = 15.dp),
                ) {
                    Text(
                        text = user.name,
                        color = MaterialTheme.colorScheme.onSurface,
                        autoSize = TextAutoSize.StepBased(
                            minFontSize = if (isPhone) MaterialTheme.typography.titleMedium.fontSize else MaterialTheme.typography.headlineMedium.fontSize,
                            maxFontSize = if (isPhone) MaterialTheme.typography.titleLarge.fontSize else MaterialTheme.typography.headlineLarge.fontSize
                        ),
                    )
                    Text(
                        modifier = Modifier.padding(top = 10.dp),
                        text = user.email,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        autoSize = TextAutoSize.StepBased(
                            minFontSize = if (isPhone) MaterialTheme.typography.bodyMedium.fontSize else MaterialTheme.typography.titleMedium.fontSize,
                            maxFontSize = if (isPhone) MaterialTheme.typography.bodyLarge.fontSize else MaterialTheme.typography.titleLarge.fontSize
                        ),
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxHeight(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    modifier = Modifier.padding(end = 15.dp),
                    text = if (isAdmin) stringResource(R.string.admin) else stringResource(R.string.member),
                    color = if (isAdmin) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                    autoSize = TextAutoSize.StepBased(
                        minFontSize = if (isPhone) MaterialTheme.typography.bodyMedium.fontSize else MaterialTheme.typography.titleMedium.fontSize,
                        maxFontSize = if (isPhone) MaterialTheme.typography.bodyLarge.fontSize else MaterialTheme.typography.titleLarge.fontSize
                    ),
                )
                if (isOwner && !isAdmin) {
                    IconButton(
                        onClick = { onDeleteMemberClick(user.email) }) {
                        Icon(
                            imageVector = Icons.Default.HorizontalRule,
                            contentDescription = stringResource(R.string.delete),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }

            }
        }

        HorizontalDivider(
            modifier = Modifier
                .padding(horizontal = 5.dp)
                .fillMaxWidth(),
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        )
    }
}

@AllDevicePreviews
@Composable
fun BoardMembersScreenPreview() {
    BoardMembersScreen(
        state = BoardMembersState(
            membersList = listOf(
                User(id = "1", name = "Nikola", email = "nikola@gmail.com"),
                User(id = "2", name = "Marija", email = "marija@gmail.com"),
                User(id = "3", name = "Milica", email = "milica@gmail.com")
            ), isOwner = true
        ),
        onAction = {},
        eventFlow = emptyFlow(),
        navigateBack = {}
    )


}