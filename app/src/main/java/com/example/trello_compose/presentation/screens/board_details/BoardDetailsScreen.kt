package com.example.trello_compose.presentation.screens.board_details


import android.annotation.SuppressLint
import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PlusOne
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import coil3.compose.AsyncImage
import com.example.trello_compose.R
import com.example.trello_compose.data.util.Constants.BASE_URL
import com.example.trello_compose.domain.model.Card
import com.example.trello_compose.domain.model.Task
import com.example.trello_compose.presentation.common_components.ConfirmationToolbar
import com.example.trello_compose.presentation.common_components.ErrorScreen
import com.example.trello_compose.presentation.common_components.LoadingScreen
import com.example.trello_compose.presentation.common_components.SimpleToolbar
import com.example.trello_compose.presentation.common_components.TransparentBackgroundTextField
import com.example.trello_compose.presentation.util.AllDevicePreviews
import com.example.trello_compose.presentation.util.DeviceConfiguration
import com.example.trello_compose.presentation.util.hexToColorOrNull
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt


@Composable
fun BoardDetailsScreen(
    state: BoardDetailsState,
    event: Flow<BoardDetailsEvent>,
    onAction: (BoardDetailsAction) -> Unit,
    navigateBack: () -> Unit,
    navigateToBoardInfo: (String) -> Unit,
    navigateToMembersList: (String) -> Unit,
    navigateToCardScreen: (cardId: String) -> Unit
) {
    val context = LocalContext.current
    val deviceConfiguration = DeviceConfiguration.defineDeviceConfiguration(
        currentWindowAdaptiveInfo().windowSizeClass
    )
    LaunchedEffect(Unit) {
        event.collect { collectedEvent ->
            when (collectedEvent) {
                is BoardDetailsEvent.ShowToast -> {
                    Toast.makeText(context, collectedEvent.message, Toast.LENGTH_SHORT).show()
                }

                BoardDetailsEvent.NavigateBack -> {
                    navigateBack()
                }

                is BoardDetailsEvent.NavigateToBoardInfo -> {
                    navigateToBoardInfo(collectedEvent.boardId)
                }

                is BoardDetailsEvent.NavigateToMembersList -> {
                    navigateToMembersList(collectedEvent.boardId)
                }

                is BoardDetailsEvent.NavigateToCardScreen -> {
                    navigateToCardScreen(collectedEvent.cardId)
                }
            }
        }
    }

    when {
        state.errorMessage.isNotEmpty() -> {
            ErrorScreen(
                modifier = Modifier.fillMaxSize(),
                errorMessage = state.errorMessage,
                isPhone = deviceConfiguration.isPhone,
                button = {}
            )
        }

        else -> {
            BoardDetailsScreenContent(
                tasks = state.board.tasks,
                toggleTaskMenu = { onAction(BoardDetailsAction.ToggleTaskMenu(it)) },
                isTaskMenuOpen = { taskPosition -> taskPosition == state.taskMenuOpen },
                dismissTaskDropdownMenu = { onAction(BoardDetailsAction.DismissTaskDropdownMenu) },
                deleteTaskClick = { onAction(BoardDetailsAction.DeleteTask) },
                isUserAssignedToCard = { card ->
                    !card.assignedTo.none { it.id == state.user.id }
                },
                isAddingTask = state.isAddingTask,
                onNewCardNameChange = { onAction(BoardDetailsAction.NewCardNameChange(it)) },
                newCardNameValue = state.newCardName,
                addCardClicked = { taskPosition ->
                    onAction(BoardDetailsAction.AddCardClicked(taskPosition))
                },
                toolbarType = state.toolbarType,
                boardName = state.board.name,
                isPhone = deviceConfiguration.isPhone,
                navigateBack = navigateBack,
                syncClick = { onAction(BoardDetailsAction.AsyncClicked) },
                menuClick = { onAction(BoardDetailsAction.MenuClicked) },
                dismissMenu = { onAction(BoardDetailsAction.DismissMenuClicked) },
                isMenuExpanded = state.isMenuExpanded,
                boardInfoCLicked = { onAction(BoardDetailsAction.BoardInfoClicked) },
                membersClicked = { onAction(BoardDetailsAction.MembersClicked) },
                confirmCardAddition = { onAction(BoardDetailsAction.ConfirmCardAddition) },
                cancelCardAddition = { onAction(BoardDetailsAction.CancelCardAddition) },
                confirmListAddition = { onAction(BoardDetailsAction.ConfirmListAddition) },
                cancelListAddition = { onAction(BoardDetailsAction.CancelListAddition) },
                confirmListRenaming = { onAction(BoardDetailsAction.ConfirmListRenaming) },
                cancelListRenaming = { onAction(BoardDetailsAction.CancelListRenaming) },
                positionOfTaskCardAddition = state.positionOfTaskCardAddition,
                positionOfRenamingTask = state.positionOfRenamingTask,
                newTaskName = state.newTaskName,
                onNewTaskNameChange = { onAction(BoardDetailsAction.NewTaskNameChange(it)) },
                renameListClicked = { onAction(BoardDetailsAction.RenameListClicked(it)) },
                onAddListClicked = { onAction(BoardDetailsAction.AddListClicked) },
                reorderTask = { task, position ->
                    onAction(
                        BoardDetailsAction.ReorderTask(task, position)
                    )
                },
                reorderCards = { draggedCard, hoveredCard ->
                    onAction(BoardDetailsAction.ReorderCards(draggedCard, hoveredCard))
                },
                cardClicked = { onAction(BoardDetailsAction.CardClicked(it)) },
            )
        }
    }
    if (state.isLoading) {
        LoadingScreen()
    }
}

@Composable
fun BoardDetailsToolbars(
    toolbarType: BoardDetailsToolbarType,
    boardName: String,
    isPhone: Boolean,
    navigateBack: () -> Unit,
    syncClick: () -> Unit,
    menuClick: () -> Unit,
    dismissMenu: () -> Unit,
    isMenuExpanded: Boolean,
    boardInfoClicked: () -> Unit,
    membersClicked: () -> Unit,
    confirmCardAddition: () -> Unit,
    cancelCardAddition: () -> Unit,
    confirmListAddition: () -> Unit,
    cancelListAddition: () -> Unit,
    confirmListRenaming: () -> Unit,
    cancelListRenaming: () -> Unit
) {
    when (toolbarType) {
        BoardDetailsToolbarType.REGULAR_TOOLBAR -> {
            SimpleToolbar(title = boardName, isPhone = isPhone, navigationIcon = {
                IconButton(
                    onClick = navigateBack
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBackIosNew,
                        contentDescription = stringResource(R.string.back_button),
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }, actions = {
                IconButton(
                    onClick = syncClick
                ) {
                    Icon(
                        imageVector = Icons.Default.Sync,
                        contentDescription = stringResource(R.string.sync_button),
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
                IconButton(
                    onClick = menuClick
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = stringResource(R.string.more_button),
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
                DropdownMenu(
                    expanded = isMenuExpanded, onDismissRequest = dismissMenu
                ) {
                    DropdownMenuItem(
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = stringResource(R.string.info_icon),
                                    tint = MaterialTheme.colorScheme.onBackground
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = stringResource(R.string.board_info),
                                    color = MaterialTheme.colorScheme.onBackground,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        }, onClick = boardInfoClicked
                    )
                    DropdownMenuItem(
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.People,
                                    contentDescription = stringResource(R.string.people_icon),
                                    tint = MaterialTheme.colorScheme.onBackground
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = stringResource(R.string.members),
                                    color = MaterialTheme.colorScheme.onBackground,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        }, onClick = membersClicked
                    )
                }
            })
        }

        BoardDetailsToolbarType.ADD_CARD_TOOLBAR -> {
            ConfirmationToolbar(
                isPhone = isPhone,
                title = stringResource(R.string.add_card),
                onCancellationClicked = cancelCardAddition,
                onConfirmationClicked = confirmCardAddition
            )
        }

        BoardDetailsToolbarType.ADD_TASK_TOOLBAR -> {
            ConfirmationToolbar(
                isPhone = isPhone,
                title = stringResource(R.string.add_list),
                onCancellationClicked = cancelListAddition,
                onConfirmationClicked = confirmListAddition
            )

        }

        BoardDetailsToolbarType.RENAME_TASK_TOOLBAR -> {
            ConfirmationToolbar(
                isPhone = isPhone,
                title = stringResource(R.string.rename_list),
                onCancellationClicked = cancelListRenaming,
                onConfirmationClicked = confirmListRenaming
            )
        }
    }
}

@Composable
fun BoardDetailsScreenContent(
    tasks: List<Task>,
    toggleTaskMenu: (Int) -> Unit,
    isTaskMenuOpen: (Int) -> Boolean,
    dismissTaskDropdownMenu: () -> Unit,
    deleteTaskClick: () -> Unit,
    isUserAssignedToCard: (Card) -> Boolean,
    isAddingTask: Boolean,
    onNewCardNameChange: (String) -> Unit,
    newCardNameValue: String,
    addCardClicked: (Int) -> Unit,
    toolbarType: BoardDetailsToolbarType,
    boardName: String,
    isPhone: Boolean,
    navigateBack: () -> Unit,
    syncClick: () -> Unit,
    menuClick: () -> Unit,
    dismissMenu: () -> Unit,
    isMenuExpanded: Boolean,
    boardInfoCLicked: () -> Unit,
    membersClicked: () -> Unit,
    confirmCardAddition: () -> Unit,
    cancelCardAddition: () -> Unit,
    confirmListAddition: () -> Unit,
    cancelListAddition: () -> Unit,
    confirmListRenaming: () -> Unit,
    cancelListRenaming: () -> Unit,
    positionOfTaskCardAddition: Int,
    positionOfRenamingTask: Int,
    newTaskName: String,
    onNewTaskNameChange: (String) -> Unit,
    renameListClicked: (Int) -> Unit,
    onAddListClicked: () -> Unit,
    reorderTask: (Task, Int) -> Unit,
    reorderCards: (Card, Card) -> Unit,
    cardClicked: (String) -> Unit
) {

    var pointerXInDp by remember {
        mutableFloatStateOf(0f)
    }
    var startPositionGhost by remember {
        mutableStateOf<Offset?>(null)
    }
    var draggedTask by remember {
        mutableStateOf<Task?>(null)
    }
    var draggedCard by remember {
        mutableStateOf<DraggedCardState?>(null)
    }
    val measuredCards = remember { mutableStateMapOf<String, MeasuredCard>() }

    var isDragging by remember { mutableStateOf(false) }
    var dragDeltaX by remember { mutableFloatStateOf(0f) }
    var dragDeltaY by remember { mutableFloatStateOf(0f) }
    var hoveredCard by remember { mutableStateOf<Card?>(null) }
    var autoScrollOffsetX by remember { mutableFloatStateOf(0f) }
    var itemWidthPx by remember { mutableFloatStateOf(0f) }

    val taskList = remember(tasks) {
        tasks.toMutableStateList()
    }
    val density = LocalDensity.current
    val screenWidthDp = LocalWindowInfo.current.containerSize.width / density.density

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(isDragging) {
                if (!isDragging) return@pointerInput
                // oldPosition varijabla sluzi za pracenje stare pozicije korisnikovog prsta na ekranu u poredjenju sa
                // onom koju cemo dobiti u sledecoj iteraciji
                var oldPosition = Offset.Zero
                awaitPointerEventScope {
                    while (true) {

                        //Prihvatamo korisnicku akciju sa ekrana. U slucaju da akcije ne postoji, petlja se preskace
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull() ?: continue

                        //U koliko je korisnicka akcija prevlacenja gotova, a u pitanju je akcija prevlacenja taska,
                        // racunamo potencijalni index na kom se drag zavrsio i restartujemo sve varijeble vezane za drag elementa
                        if (!change.pressed) {
                            if (draggedTask != null) {
                                val draggedTaskIndex = taskList.indexOf(draggedTask)
                                val potentialIndex =
                                    (draggedTaskIndex + (autoScrollOffsetX + dragDeltaX) / itemWidthPx).roundToInt()
                                        .coerceIn(0, tasks.lastIndex)
                                if (potentialIndex != draggedTaskIndex) {
//                                    taskList.remove(draggedTask)
//                                    taskList.add(potentialIndex, draggedTask!!)
                                    reorderTask(draggedTask!!, potentialIndex)
                                }
                            }
                            if (draggedCard != null && hoveredCard != null) {
                                reorderCards(draggedCard!!.card, hoveredCard!!)
                            }

                            isDragging = false
                            startPositionGhost = null
                            draggedTask = null
                            dragDeltaX = 0f
                            dragDeltaY = 0f
                            autoScrollOffsetX = 0f
                            draggedCard = null

                            break
                        }
                        // proveravamo da li je u pitanju pocetak dragovanja kako, ako nije belezimo promenu prsta na ekranu
                        if (oldPosition != Offset.Zero) {
                            dragDeltaX += change.position.x - oldPosition.x
                            dragDeltaY += change.position.y - oldPosition.y
                        }
                        if (draggedCard != null) {
                            val draggedCardCenter = startPositionGhost!!.copy(
                                x = startPositionGhost!!.x + dragDeltaX + draggedCard!!.size.width / 2,
                                y = startPositionGhost!!.y + dragDeltaY + draggedCard!!.size.height / 2
                            )

                            hoveredCard =
                                measuredCards.values.filter { it.card.id != draggedCard?.card?.id }
                                    .firstOrNull {
                                        (draggedCardCenter.y < it.positionCenter.y) &&
                                                (it.positionCenter.y - draggedCardCenter.y < (it.cardDimensions.height + draggedCard!!.size.height) / 2) &&
                                                (abs(draggedCardCenter.x - it.positionCenter.x) < (draggedCard!!.size.width + it.cardDimensions.width) / 2 * 0.8)
                                    }?.card


                        }
                        oldPosition = change.position
                        pointerXInDp = change.position.x / density.density
                        change.consume()
                    }
                }
            },
        topBar = {
            BoardDetailsToolbars(
                toolbarType = toolbarType,
                boardName = boardName,
                isPhone = isPhone,
                navigateBack = navigateBack,
                syncClick = syncClick,
                menuClick = menuClick,
                dismissMenu = dismissMenu,
                isMenuExpanded = isMenuExpanded,
                boardInfoClicked = boardInfoCLicked,
                membersClicked = membersClicked,
                confirmCardAddition = confirmCardAddition,
                cancelCardAddition = cancelCardAddition,
                confirmListAddition = confirmListAddition,
                cancelListAddition = cancelListAddition,
                confirmListRenaming = confirmListRenaming,
                cancelListRenaming = cancelListRenaming
            )
        }
    ) { paddingValues ->


        val listState = rememberLazyListState()

        LazyRow(
            modifier = Modifier
                .padding(paddingValues),
            state = listState
        ) {
            itemsIndexed(
                items = taskList,
                key = { _, task -> task.id }
            ) { index, task ->
                var currentDraggedIndex =
                    draggedTask?.let { task -> taskList.indexOfFirst { it.id == task.id } } ?: -1
                val potentialTargetIndex by remember(
                    draggedTask,
                    dragDeltaX,
                    autoScrollOffsetX,
                    itemWidthPx
                ) {
                    derivedStateOf {
                        if (currentDraggedIndex == -1 || itemWidthPx == 0f) {
                            -1
                        } else {
                            (currentDraggedIndex + ((dragDeltaX + autoScrollOffsetX) / itemWidthPx).roundToInt())
                                .coerceIn(0, taskList.lastIndex)
                        }
                    }
                }
                var itemStartInRoot: Offset? = null
                val offsetForItem by animateFloatAsState(
                    targetValue = when {
                        currentDraggedIndex == -1 -> 0f

                        index in (currentDraggedIndex + 1)..potentialTargetIndex ->
                            -itemWidthPx

                        index in potentialTargetIndex until currentDraggedIndex ->
                            itemWidthPx

                        else -> 0f
                    }
                )
                Column(modifier = Modifier.fillMaxHeight()) {
                    TaskItem(
                        modifier = Modifier
                            .width(300.dp)
                            .padding(5.dp)
                            .onGloballyPositioned { cords ->
                                itemStartInRoot = cords.positionInWindow()
                                if (itemWidthPx == 0f) {
                                    itemWidthPx = cords.size.width.toFloat()
                                }

                            }
                            .graphicsLayer {
                                if (task.id != draggedTask?.id) {
                                    translationX = offsetForItem
                                }
                            }
                            .alpha(if (task.id == draggedTask?.id) 0f else 1f)
                            .combinedClickable(onLongClick = {
                                startPositionGhost = itemStartInRoot
                                draggedTask = task
                                isDragging = true
                            }, interactionSource = null, onClick = {}, indication = null)
                            .zIndex(if (task.id == draggedTask?.id) 1f else 0f),
                        task = task,
                        toggleTaskMenu = toggleTaskMenu,
                        isTaskMenuOpen = isTaskMenuOpen,
                        dismissTaskDropdownMenu = dismissTaskDropdownMenu,
                        deleteTaskClick = deleteTaskClick,
                        isUserAssignedToCard = isUserAssignedToCard,
                        positionOfTaskCardAddition = positionOfTaskCardAddition,
                        onNewCardNameChange = onNewCardNameChange,
                        newCardNameValue = newCardNameValue,
                        addCardClicked = addCardClicked,
                        onCardLongClicked = { startOffset, card, cardSize ->
                            startPositionGhost = startOffset
                            draggedCard = DraggedCardState(card, cardSize)
                            isDragging = true
                        },
                        draggedCardId = if (task.id == draggedCard?.card?.taskId) draggedCard!!.card.id else null,
                        positionOfRenamingTask = positionOfRenamingTask,
                        hoveredCardIndex = task.cards.indexOfFirst { it.id == hoveredCard?.id },
                        draggedCardHeight = draggedCard?.size?.height ?: 0,
                        registerCard = { card, cardCenter, cardSize ->
                            measuredCards[card.id] = MeasuredCard(card, cardCenter, cardSize)
                        },
                        newTaskName = newTaskName,
                        onNewTaskNameChange = onNewTaskNameChange,
                        renameListClicked = renameListClicked,
                        cardClicked = cardClicked
                    )
                }
            }
            item {
                Card(
                    modifier = Modifier
                        .width(300.dp)
                        .padding(5.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 10.dp)
                ) {
                    if (isAddingTask) {
                        TransparentBackgroundTextField(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp),
                            value = newTaskName,
                            onValueChange = onNewTaskNameChange,
                            placeholder = stringResource(R.string.list_name)
                        )
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .background(Color.Transparent)
                                .clickable(onClick = onAddListClicked),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )

                            Text(
                                text = stringResource(R.string.add_list),
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                    }
                }

            }
        }
        if (draggedCard != null && startPositionGhost != null) {
            CardItem(
                modifier = Modifier
                    .width(280.dp)
                    .graphicsLayer {
                        scaleX = 1.05f
                        scaleY = 1.05f
                        shadowElevation = 20f
                    }
                    .offset {
                        IntOffset(
                            x = startPositionGhost!!.x.roundToInt() + dragDeltaX.roundToInt(),
                            y = startPositionGhost!!.y.roundToInt() + dragDeltaY.roundToInt()
                        )
                    }
                    .zIndex(100f)
                    .onGloballyPositioned { coordinates ->

                    },
                card = draggedCard!!.card,
                isUserAssignedToCard = { false }
            )
        }
        if (draggedTask != null && startPositionGhost != null) {
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = startPositionGhost!!.x.roundToInt() + dragDeltaX.roundToInt(),
                            y = startPositionGhost!!.y.roundToInt()
                        )
                    }
                    .zIndex(100f)
            ) {
                TaskItem(
                    modifier = Modifier
                        .width(300.dp)
                        .padding(5.dp)
                        .graphicsLayer {
                            scaleX = 1.05f
                            scaleY = 1.05f
                            shadowElevation = 20f
                        },
                    task = draggedTask!!,
                    toggleTaskMenu = toggleTaskMenu,
                    isTaskMenuOpen = isTaskMenuOpen,
                    dismissTaskDropdownMenu = dismissTaskDropdownMenu,
                    deleteTaskClick = deleteTaskClick,
                    isUserAssignedToCard = isUserAssignedToCard,
                    positionOfTaskCardAddition = positionOfTaskCardAddition,
                    onNewCardNameChange = onNewCardNameChange,
                    newCardNameValue = newCardNameValue,
                    addCardClicked = addCardClicked,
                    onCardLongClicked = { _, _, _ -> },
                    draggedCardId = null,
                    positionOfRenamingTask = positionOfRenamingTask,
                    newTaskName = newTaskName,
                    onNewTaskNameChange = onNewTaskNameChange,
                    renameListClicked = renameListClicked,
                    cardClicked = cardClicked
                )
            }
        }
        LaunchedEffect(isDragging) {
            if (!isDragging) return@LaunchedEffect

            val scrollZoneInDp = 80
            while (true) {

                val scrollAmount = when {
                    pointerXInDp < scrollZoneInDp -> (pointerXInDp / 16) * 2 - 15f
                    pointerXInDp > screenWidthDp - scrollZoneInDp -> 15f - (screenWidthDp - pointerXInDp) / 16 * 2
                    else -> 0f
                }

                if (scrollAmount != 0f && ((scrollAmount > 0 && listState.canScrollForward) || (scrollAmount < 0 && listState.canScrollBackward))) {
                    listState.scrollBy(scrollAmount)
                    autoScrollOffsetX += scrollAmount
                }

                delay(16)


            }
        }


    }
}


@Composable
fun TaskItem(
    modifier: Modifier = Modifier,
    task: Task,
    toggleTaskMenu: (Int) -> Unit,
    isTaskMenuOpen: (Int) -> Boolean,
    dismissTaskDropdownMenu: () -> Unit,
    deleteTaskClick: () -> Unit,
    isUserAssignedToCard: (Card) -> Boolean,
    positionOfTaskCardAddition: Int,
    onNewCardNameChange: (String) -> Unit,
    newCardNameValue: String,
    addCardClicked: (Int) -> Unit,
    onCardLongClicked: (Offset?, Card, IntSize) -> Unit,
    draggedCardId: String?,
    positionOfRenamingTask: Int,
    hoveredCardIndex: Int = -1,
    draggedCardHeight: Int = 0,
    registerCard: (card: Card, cardCenter: Offset, cardDimensions: IntSize) -> Unit = { _, _, _ -> },
    newTaskName: String,
    onNewTaskNameChange: (String) -> Unit,
    renameListClicked: (Int) -> Unit,
    cardClicked: (String) -> Unit
) {
    val draggedCardIndex = task.cards.indexOfFirst { it.id == draggedCardId }
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest)
    ) {
        val focusRequester = remember { FocusRequester() }
        val scrollState = rememberLazyListState()
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                if (positionOfRenamingTask != task.position)
                    Text(
                        modifier = Modifier.padding(start = 10.dp),
                        text = task.title,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                else
                    TransparentBackgroundTextField(
                        modifier = Modifier
                            .padding(horizontal = 10.dp)
                            .fillMaxWidth(),
                        value = newTaskName,
                        onValueChange = onNewTaskNameChange,
                        placeholder = stringResource(R.string.list_name)
                    )

                Box {
                    IconButton(
                        onClick = { toggleTaskMenu(task.position) }
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = stringResource(R.string.more_button),
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    DropdownMenu(
                        expanded = isTaskMenuOpen(task.position),
                        onDismissRequest = dismissTaskDropdownMenu,
                        offset = DpOffset(x = (-70).dp, y = 0.dp)
                    ) {
                        DropdownMenuItem(
                            modifier = Modifier.defaultMinSize(),
                            contentPadding = PaddingValues(start = 10.dp),
                            text = {
                                Text(
                                    text = stringResource(R.string.rename_list),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }, onClick = { renameListClicked(task.position) }
                        )
                        DropdownMenuItem(
                            modifier = Modifier.defaultMinSize(),
                            contentPadding = PaddingValues(start = 10.dp),
                            text = {
                                Text(
                                    text = stringResource(R.string.delete),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }, onClick = deleteTaskClick
                        )

                    }
                }

            }
            LazyColumn(Modifier, state = scrollState) {
                itemsIndexed(items = task.cards, key = { _, card -> card.id }) { index, card ->
                    var itemStartInRoot: Offset? = null
                    var itemSize: IntSize? = null
                    val offsetForItem by animateFloatAsState(
                        targetValue = run {
                            val from = draggedCardIndex
                            val to = hoveredCardIndex

                            if (to == -1) return@run 0f

                            // Drag iz drugog taska
                            if (from == -1) {
                                return@run if (index >= to) draggedCardHeight.toFloat() else 0f
                            }

                            // Nema pomeranja
                            if (from == to) return@run 0f

                            // Drag na dole
                            if (from < to) {
                                return@run if (index in (from + 1)..to) {
                                    -draggedCardHeight.toFloat()
                                } else 0f
                            }

                            //  Drag na gore
                            if (from > to) {
                                return@run if (index in to until from) {
                                    draggedCardHeight.toFloat()
                                } else 0f
                            }

                            0f
                        }


                    )
                    CardItem(
                        modifier = Modifier
                            .padding(vertical = 5.dp)
                            .fillMaxWidth()
                            .onGloballyPositioned { coordinates ->
                                itemStartInRoot = coordinates.positionInWindow()
                                itemSize = coordinates.size
                                val cardCenter = Offset(
                                    x = itemStartInRoot.x + itemSize.width / 2,
                                    y = itemStartInRoot.y + itemSize.height / 2
                                )
                                registerCard(card, cardCenter, itemSize)

                            }
                            .combinedClickable(
                                onLongClick = {
                                    onCardLongClicked(
                                        itemStartInRoot,
                                        card,
                                        itemSize ?: IntSize.Zero
                                    )
                                },
                                interactionSource = null,
                                onClick = { cardClicked(card.id) },
                                indication = null
                            )
                            .alpha(alpha = if (draggedCardIndex == index) 0f else 1f)
                            .graphicsLayer {
                                if (offsetForItem != 0f) {
                                    translationY = offsetForItem
                                }
                            },
                        card = card,
                        isUserAssignedToCard = isUserAssignedToCard
                    )
                }
                if (positionOfTaskCardAddition == task.position) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)
                        ) {
                            TransparentBackgroundTextField(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp)
                                    .focusRequester(focusRequester),
                                value = newCardNameValue,
                                onValueChange = onNewCardNameChange,
                                placeholder = stringResource(R.string.card_name)
                            )
                        }
                    }
                }

            }
            Spacer(Modifier.height(5.dp))
            AddCardSection(
                isAddingCard = positionOfTaskCardAddition == task.position,
                addCardClicked = {
                    addCardClicked(task.position)
                    focusRequester.requestFocus()
                }
            )

        }
    }
}

@Composable
fun AddCardSection(
    modifier: Modifier = Modifier,
    isAddingCard: Boolean,
    addCardClicked: () -> Unit
) {
    if (!isAddingCard) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .clickable(onClick = addCardClicked),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = stringResource(R.string.add_card),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.width(3.dp))
            Text(
                text = stringResource(R.string.add_card),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }

    }
}

@Composable
fun CardItem(
    modifier: Modifier = Modifier,
    card: Card,
    isUserAssignedToCard: (Card) -> Boolean
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(10.dp)) {
            if (card.labelColor.isNotBlank()) {
                HorizontalDivider(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(5.dp)),
                    thickness = 20.dp,
                    color = card.labelColor.hexToColorOrNull() ?: Color.Black
                )
                Spacer(Modifier.height(5.dp))
            }

            Text(
                text = card.name,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(5.dp))
            Row {
                if (isUserAssignedToCard(card)) {
                    Icon(
                        imageVector = Icons.Default.Visibility,
                        contentDescription = stringResource(R.string.user_assigned_to_card),
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(Modifier.width(5.dp))
                if (card.description.isNotBlank()) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Default.Notes,
                        contentDescription = stringResource(R.string.card_has_description),
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(16.dp)

                    )
                }
            }
            Spacer(Modifier.height(5.dp))
            Row(Modifier.fillMaxWidth(), Arrangement.End) {
                card.assignedTo.take(5).forEach { user ->
                    AsyncImage(
                        model = if (user.image.isNotBlank()) BASE_URL + user.image else user.image,
                        contentDescription = stringResource(R.string.user_image),
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .size(38.dp)
                            .clip(CircleShape),
                        placeholder = painterResource(R.drawable.img_user_place_holder),
                        error = painterResource(R.drawable.img_user_place_holder),
                        contentScale = ContentScale.Fit
                    )
                }
                if (card.assignedTo.size > 5) {
                    Box(
                        Modifier
                            .padding(start = 2.dp)
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlusOne,
                            contentDescription = stringResource(R.string.one_or_more_left),
                            modifier = Modifier
                                .size(24.dp)
                                .align(Alignment.Center),
                            tint = MaterialTheme.colorScheme.outline
                        )
                    }

                }
            }
        }

    }
}


@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@AllDevicePreviews
@Composable
fun BoardsDetailsScreenPreview() {
    val snackBarHostState = remember {
        SnackbarHostState()
    }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        scope.launch {
            snackBarHostState.showSnackbar(
                "Card can't be deleted!",
                duration = SnackbarDuration.Indefinite
            )
        }
    }
    Scaffold(
        snackbarHost =
            {
                SnackbarHost(snackBarHostState)
            }) {
        Column(modifier = Modifier.fillMaxSize()) {

        }
    }


}
