package com.example.trello_compose.presentation.screens.add_board.components

import android.net.Uri
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.trello_compose.data.util.getFileName
import com.example.trello_compose.presentation.common_components.SimpleButton

@Composable
fun BoardImagePickerSection(
    modifier: Modifier = Modifier,
    image: Any?,
    onPickImageClicked: () -> Unit,
    onRemoveImageClicked: () -> Unit,
    isPhone: Boolean
) {
    Column(modifier = modifier) {
        if (image == null || (image is String && image.isEmpty())) {
            EmptyImagePicker(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outline,
                        shape = RoundedCornerShape(10.dp)
                    ),
                pickImageClicked = onPickImageClicked,
                isPhone = isPhone
            )
        } else {
            PickedImagePicker(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 15.dp),
                image = image,
                onRemoveButtonClick = onRemoveImageClicked,
                onPickImageClicked = onPickImageClicked,
                isPhone = isPhone
            )
        }
    }
}

@Composable
fun EmptyImagePicker(
    modifier: Modifier = Modifier,
    pickImageClicked: () -> Unit,
    isPhone: Boolean
) {
    Row(
        modifier = modifier
            .clickable(onClick = pickImageClicked),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            Text(
                modifier = Modifier.padding(start = 25.dp),
                text = stringResource(R.string.pick_image),
                color = MaterialTheme.colorScheme.primary,
                style = if (isPhone) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.width(5.dp))
            Icon(
                modifier = Modifier.size(size = if (isPhone) 24.dp else 36.dp),
                imageVector = Icons.Default.TouchApp,
                contentDescription = stringResource(R.string.pick_image_description),
                tint = MaterialTheme.colorScheme.primary
            )
        }

        AsyncImage(
            model = R.drawable.img_team_placeholder,
            contentDescription = stringResource(R.string.team_image),
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(width = 48.dp, height = 36.dp)
                .padding(end = 10.dp)
        )

    }
}

@Composable
fun PickedImagePicker(
    modifier: Modifier = Modifier,
    image: Any,
    onRemoveButtonClick: () -> Unit,
    onPickImageClicked: () -> Unit,
    isPhone: Boolean
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = when (image) {
                    is Uri -> image.getFileName(LocalContext.current) ?: ""
                    is String -> image.substringAfterLast("/")
                    else -> ""
                },
                color = MaterialTheme.colorScheme.primary,
                style = if (isPhone) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.titleLarge
            )
            AsyncImage(
                modifier = Modifier
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outline,
                        shape = RoundedCornerShape(5.dp)
                    )
                    .clip(RoundedCornerShape(5.dp)),
                model = image,
                contentDescription = stringResource(R.string.team_image),
                contentScale = ContentScale.Fit,
                placeholder = painterResource(R.drawable.img_team_placeholder),
                error = painterResource(R.drawable.img_team_placeholder)
            )
        }
    }
    Spacer(modifier = Modifier.height(5.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Button(
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
            shape = RoundedCornerShape(5.dp),
            onClick = onRemoveButtonClick
        ) {
            Text(
                text = stringResource(R.string.remove),
                color = MaterialTheme.colorScheme.onError,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                style = if (isPhone) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.titleLarge
            )
        }
        Spacer(modifier = Modifier.width(5.dp))
        SimpleButton(
            onClick = onPickImageClicked,
            text = stringResource(R.string.choose_another_image),
            isPhone = isPhone
        )
    }
}



