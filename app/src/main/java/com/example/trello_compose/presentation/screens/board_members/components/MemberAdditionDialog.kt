package com.example.trello_compose.presentation.screens.board_members.components

import androidx.compose.foundation.background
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.trello_compose.R
import com.example.trello_compose.presentation.common_components.SimpleOutlineTextField

@Composable
fun MemberAdditionDialog(cancelDialog: () -> Unit, isPhone: Boolean, onAddButtonClick: (String) -> Unit) {
    var email by remember {
        mutableStateOf("")
    }
    Dialog(
        onDismissRequest = cancelDialog
    ) {
        Column(
            modifier = Modifier
                .width(260.dp)
                .background(Color.White)
        ) {
            Text(
                modifier = Modifier.padding(top = 15.dp, start = 20.dp),
                text = stringResource(R.string.add_member),
                autoSize = TextAutoSize.StepBased(
                    minFontSize = if (isPhone) MaterialTheme.typography.titleMedium.fontSize else MaterialTheme.typography.headlineMedium.fontSize,
                    maxFontSize = if (isPhone) MaterialTheme.typography.titleLarge.fontSize else MaterialTheme.typography.headlineLarge.fontSize
                )
            )
            SimpleOutlineTextField(
                modifier = Modifier.padding(vertical = 50.dp, horizontal = 20.dp).fillMaxWidth(),
                text = email,
                onTextChange = {email = it},
                isPhone = isPhone,
                keyboardType = KeyboardType.Email
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Button(modifier = Modifier.weight(1f), onClick = cancelDialog) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Text(
                            modifier = Modifier.align(Alignment.Center),
                            text = stringResource(R.string.cancel),
                            autoSize = TextAutoSize.StepBased(
                                minFontSize = if (isPhone) MaterialTheme.typography.bodyMedium.fontSize else MaterialTheme.typography.titleMedium.fontSize,
                                maxFontSize = if (isPhone) MaterialTheme.typography.bodyLarge.fontSize else MaterialTheme.typography.titleLarge.fontSize
                            ),

                            )
                    }
                }
                VerticalDivider(
                    modifier = Modifier.fillMaxHeight(),
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outline
                )
                Button(modifier = Modifier.weight(1f), onClick = {onAddButtonClick(email)}) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Text(
                            modifier = Modifier.align(Alignment.Center),
                            text = stringResource(R.string.add),
                            autoSize = TextAutoSize.StepBased(
                                minFontSize = if (isPhone) MaterialTheme.typography.bodyMedium.fontSize else MaterialTheme.typography.titleMedium.fontSize,
                                maxFontSize = if (isPhone) MaterialTheme.typography.bodyLarge.fontSize else MaterialTheme.typography.titleLarge.fontSize
                            )
                        )
                    }
                }
            }

        }

    }
}