package com.example.trello_compose.presentation.common_components

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.trello_compose.R

@Composable
fun SimpleOutlineTextField(
    text: String,
    onTextChange: (text: String) -> Unit,
    isPhone: Boolean,
    modifier: Modifier = Modifier,
    label: String = "",
    hint: String = "",
    isPasswordField: Boolean = false,
    supportingText: String = "",
    keyboardType: KeyboardType = KeyboardType.Unspecified,
    onUnFocus: () -> Unit = {},
    minLines: Int = 1,
    enabled: Boolean = true
) {
    var isPasswordVisible by remember {
        mutableStateOf(false)
    }
    var isFocused by remember {
        mutableStateOf(false)
    }

    OutlinedTextField(
        modifier = modifier.onFocusChanged { focusState ->
            if (isFocused && !focusState.isFocused) {
                onUnFocus()
            }
            isFocused = focusState.isFocused
        },
        value = text,
        onValueChange = { onTextChange(it) },
        textStyle = MaterialTheme.typography.bodyLarge,
        label = {
            if (label.isNotEmpty()) Text(
                text = label,
                modifier = Modifier.background(Color.Transparent),
                style = if (isPhone) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.titleLarge
            )
        },
        placeholder = {
            if (hint.isNotEmpty()) Text(
                text = hint,
                style = if (isPhone) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.titleLarge
            )
        },
        trailingIcon = {
            if (isPasswordField) {
                IconButton(
                    onClick = { isPasswordVisible = !isPasswordVisible }) {
                    if (isPasswordVisible) Icon(
                        imageVector = Icons.Default.Visibility,
                        contentDescription = stringResource(R.string.visibitily_on_button)
                    )
                    else Icon(
                        imageVector = Icons.Default.VisibilityOff,
                        contentDescription = stringResource(R.string.visibitily_off_button)
                    )
                }
            }
        },
        supportingText = {
            if (supportingText.isNotEmpty())
                Text(
                    text = supportingText,
                    style = if (isPhone) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.titleLarge
                )
        },
        isError = supportingText.isNotEmpty(),
        visualTransformation = if (isPasswordField && !isPasswordVisible) PasswordVisualTransformation(
            '*'
        )
        else VisualTransformation.None,
        minLines = minLines,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, showKeyboardOnFocus = true),
        shape = RoundedCornerShape(10.dp),
        enabled = enabled,
        colors = OutlinedTextFieldDefaults.colors(
            // TEXT
            focusedTextColor = MaterialTheme.colorScheme.onSurface,
            disabledTextColor = MaterialTheme.colorScheme.outline,
            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
            errorTextColor = MaterialTheme.colorScheme.onSurface,

            // LABEL
            focusedLabelColor = MaterialTheme.colorScheme.primary,
            disabledLabelColor = MaterialTheme.colorScheme.outline,
            unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            errorLabelColor = MaterialTheme.colorScheme.error,

            // PLACEHOLDER
            focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            // ICON

            focusedTrailingIconColor = MaterialTheme.colorScheme.primary,
            unfocusedTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            errorTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,

            // OUTLINE / BORDER
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = Color.Transparent,
            disabledBorderColor = MaterialTheme.colorScheme.outline,
            errorBorderColor = MaterialTheme.colorScheme.error,

            // CURSOR
            cursorColor = MaterialTheme.colorScheme.primary,

            //CONTAINER
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            errorContainerColor = Color.Transparent,

            // SELECTION COLORS
            selectionColors = TextSelectionColors(
                handleColor = MaterialTheme.colorScheme.primary,
                backgroundColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
            )
        )
    )
}


@Composable
fun SimpleTextField(
    onValueChange: (String) -> Unit,
    value: String,
    isPhone: Boolean,
    modifier: Modifier = Modifier,
    hint: String = "",
    label: String = "",
    keyboardType: KeyboardType = KeyboardType.Unspecified,
    enabled: Boolean = true,

    ) {
    TextField(
        modifier = modifier,
        value = value,
        onValueChange = onValueChange,
        label = {
            if (label.isNotEmpty()) {
                Text(
                    modifier = Modifier.background(Color.Transparent),
                    text = label,
                    style = if (isPhone) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.titleMedium
                )
            }
        },
        placeholder = {
            if (hint.isNotEmpty()) Text(
                text = hint,
                style = if (isPhone) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.titleLarge
            )
        },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        enabled = enabled,
        colors = TextFieldDefaults.colors(
            // TEXT
            focusedTextColor = MaterialTheme.colorScheme.onSurface,
            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
            errorTextColor = MaterialTheme.colorScheme.onSurface,

            // LABEL
            focusedLabelColor = MaterialTheme.colorScheme.primary,
            unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            errorLabelColor = MaterialTheme.colorScheme.error,

            // PLACEHOLDER
            focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),

            // ICON
            focusedTrailingIconColor = MaterialTheme.colorScheme.primary,
            unfocusedTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            errorTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,

            //INDICATOR
            focusedIndicatorColor = MaterialTheme.colorScheme.primary,
            unfocusedIndicatorColor = MaterialTheme.colorScheme.outline,
            errorIndicatorColor = MaterialTheme.colorScheme.error,

            // CURSOR
            cursorColor = MaterialTheme.colorScheme.primary,

            //CONTAINER
            focusedContainerColor = MaterialTheme.colorScheme.outlineVariant,
            unfocusedContainerColor = MaterialTheme.colorScheme.outlineVariant,
            errorContainerColor = MaterialTheme.colorScheme.outlineVariant,
        )
    )
}

@Composable
fun TransparentBackgroundTextField(
    modifier: Modifier = Modifier,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    textStyle: TextStyle = LocalTextStyle.current,
    singleLine: Boolean = true,
    minLines: Int = 1
) {
    TextField(
        modifier = modifier,
        value = value,
        onValueChange = onValueChange,
        textStyle = textStyle,
        placeholder = {
            if (placeholder.isNotBlank())
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.outline
            )
        },
        singleLine = singleLine,
        minLines = minLines,
        colors = TextFieldDefaults.colors(
            focusedIndicatorColor = MaterialTheme.colorScheme.primary,
            unfocusedIndicatorColor = MaterialTheme.colorScheme.outline,
            focusedPlaceholderColor = MaterialTheme.colorScheme.outline,
            unfocusedPlaceholderColor = MaterialTheme.colorScheme.outline,
            cursorColor = MaterialTheme.colorScheme.primary,
            focusedTextColor = MaterialTheme.colorScheme.onBackground,
            unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent
        )
    )
}
