package com.example.trello_compose.presentation.common_components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SimpleButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    text: String,
    isPhone: Boolean,
    enabled: Boolean = true
) {
    Button(
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ),
        modifier = modifier,
        onClick = onClick,
        shape = RoundedCornerShape(10),
        enabled = enabled
    ) {
        Box(
            modifier = Modifier
                .padding(3.dp)
        ) {
            Text(
                text = text,
                modifier = Modifier.align(
                    Alignment.Center
                ),
                style = if (isPhone) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.titleLarge
            )
        }
    }
}

@Composable
fun SimpleRadioButton(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    isPhone: Boolean,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        RadioButton(
            selected = selected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(
                selectedColor = MaterialTheme.colorScheme.primary,
                unselectedColor = MaterialTheme.colorScheme.primary
            )
        )

        Spacer(modifier.width(10.dp))

        Text(
            text = label,
            style = if (isPhone) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground

        )
    }

}