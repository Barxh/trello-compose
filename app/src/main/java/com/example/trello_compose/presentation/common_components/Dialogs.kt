package com.example.trello_compose.presentation.common_components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.trello_compose.R

@Composable
fun ConfirmationDialog(
    dismissDialog: () -> Unit,
    dialogText: String,
    isPhone: Boolean,
    onConfirmButtonClick: () -> Unit
) {
    Dialog(onDismissRequest = dismissDialog) {
        Column(
            modifier = Modifier
                .width(300.dp)
                .background(Color.White)
        ) {
            Box(
                Modifier.padding(horizontal = 10.dp)
                    .fillMaxWidth()
                    .height(150.dp)

            ) {
                Text(
                    modifier = Modifier.align(Alignment.Center),
                    text = dialogText,
                    autoSize = TextAutoSize.StepBased(
                        minFontSize = if (isPhone) MaterialTheme.typography.titleSmall.fontSize else MaterialTheme.typography.headlineSmall.fontSize,
                        maxFontSize = if (isPhone) MaterialTheme.typography.titleMedium.fontSize else MaterialTheme.typography.headlineMedium.fontSize
                    ),
                    overflow = TextOverflow.Visible,
                    textAlign = TextAlign.Center
                )
            }
            HorizontalDivider(
                modifier = Modifier.fillMaxWidth(),
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outline
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(onClick = dismissDialog)
                ) {
                    Text(
                        modifier = Modifier.align(Alignment.Center),
                        text = stringResource(R.string.cancel),
                        autoSize = TextAutoSize.StepBased(
                            minFontSize = if (isPhone) MaterialTheme.typography.bodySmall.fontSize else MaterialTheme.typography.titleSmall.fontSize,
                            maxFontSize = if (isPhone) MaterialTheme.typography.bodyMedium.fontSize else MaterialTheme.typography.titleMedium.fontSize
                        )
                    )
                }

                VerticalDivider(
                    modifier = Modifier.fillMaxHeight(),
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outline
                )

                Box(modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable(onClick = onConfirmButtonClick)) {
                    Text(
                        modifier = Modifier.align(Alignment.Center),
                        text = stringResource(R.string.confirm),
                        autoSize = TextAutoSize.StepBased(
                            minFontSize = if (isPhone) MaterialTheme.typography.bodySmall.fontSize else MaterialTheme.typography.titleSmall.fontSize,
                            maxFontSize = if (isPhone) MaterialTheme.typography.bodyMedium.fontSize else MaterialTheme.typography.titleMedium.fontSize
                        )
                    )
                }

            }
        }
    }
}