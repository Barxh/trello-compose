package com.example.trello_compose.presentation.screens.card_details.components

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil3.compose.AsyncImage
import com.example.trello_compose.R
import com.example.trello_compose.domain.model.User
import com.example.trello_compose.presentation.theme.cardColors
import com.example.trello_compose.presentation.util.toHexString

@Composable
fun PickLabelDialog(
    onDismissLabelDialogClick: () -> Unit,
    isPhone: Boolean,
    cardColor: String,
    onColorClick: (Color) -> Unit
) {
    Dialog(
        onDismissRequest = onDismissLabelDialogClick
    ) {
        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.surfaceContainerLowest),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(modifier = Modifier.padding(vertical = 20.dp, horizontal = 15.dp)) {
                Text(
                    text = stringResource(R.string.choose_color),
                    color = MaterialTheme.colorScheme.onSurface,
                    style = if (isPhone) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.headlineLarge
                )
                Spacer(Modifier.height(20.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(cardColors) { color ->
                        Card(
                            modifier = Modifier
                                .height(if (isPhone) 36.dp else 48.dp)
                                .fillMaxWidth()
                                .clickable(
                                    onClick = { onColorClick(color) }
                                ),
                            shape = RoundedCornerShape(5.dp),
                            colors = CardDefaults.cardColors(containerColor = color)
                        ) {
                            if (color.toHexString() == cardColor) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 20.dp),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = stringResource(R.string.check),
                                        tint = Color.White,
                                        modifier = Modifier.size(if (isPhone) 24.dp else 36.dp)
                                    )
                                }
                            }

                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onDismissLabelDialogClick,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
                    ) {
                        Text(
                            text = stringResource(R.string.done),
                            color = MaterialTheme.colorScheme.primary,
                            style = if (isPhone) MaterialTheme.typography.titleMedium else MaterialTheme.typography.headlineSmall
                        )
                    }
                }
            }


        }
    }
}

@Composable
fun PickMembersDialog(
    onDismissMembersDialogClick: () -> Unit,
    isPhone: Boolean,
    boardUsers: List<User>,
    cardMembers: List<User>,
    onMemberPickClick: (User) -> Unit
) {
    Dialog(
        onDismissRequest = onDismissMembersDialogClick
    ) {
        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.surfaceContainerLowest),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(modifier = Modifier.padding(vertical = 20.dp, horizontal = 15.dp)) {
                Text(
                    text = stringResource(R.string.card_members),
                    color = MaterialTheme.colorScheme.onSurface,
                    style = if (isPhone) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.headlineLarge
                )
                Spacer(Modifier.height(20.dp))
                LazyColumn {
                    items(boardUsers) { boardUser ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp)
                                .clickable(onClick = { onMemberPickClick(boardUser) }),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row {
                                AsyncImage(
                                    model = boardUser.image,
                                    contentDescription = stringResource(R.string.user_image),
                                    placeholder = painterResource(R.drawable.img_user_place_holder),
                                    error = painterResource(R.drawable.img_user_place_holder),
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .size(if (isPhone) 48.dp else 60.dp),
                                    contentScale = ContentScale.Fit
                                )
                                Spacer(Modifier.width(15.dp))
                                Column(
                                    verticalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.height(if (isPhone) 48.dp else 60.dp)
                                ) {
                                    Text(
                                        text = boardUser.name,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        style = if (isPhone) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge
                                    )
                                    Text(
                                        text = boardUser.email,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        style = if (isPhone) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleMedium
                                    )

                                }
                            }
                            if (cardMembers.contains(boardUser)) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = stringResource(R.string.check),
                                    tint = Color.Green,
                                    modifier = Modifier.size(if (isPhone) 24.dp else 36.dp)
                                )
                            }
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(
                        onClick = onDismissMembersDialogClick,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
                    ) {
                        Text(
                            text = stringResource(R.string.done),
                            color = MaterialTheme.colorScheme.primary,
                            style = if (isPhone) MaterialTheme.typography.titleMedium else MaterialTheme.typography.headlineSmall
                        )
                    }
                }
            }


        }
    }

}