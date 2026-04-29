package com.example.calories.common

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calories.theme.AppTheme

/**
 * A custom OutlinedTextField with specific border radius and focus colors.
 *
 * @param value The current text value.
 * @param onValueChange Callback triggered when the text changes.
 * @param modifier The modifier to be applied to the text field.
 */
@Composable
fun AppOutlinedTextField(
    modifier: Modifier = Modifier,
    value: String,
    hint: String,
    maxLength: Int? = null,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        modifier = modifier,
        value = value,
        onValueChange = { newText ->
            if (maxLength == null || newText.length <= maxLength) {
                onValueChange(newText)
            }
        },
        shape = RoundedCornerShape(18.dp),
        textStyle = AppTheme.typography.body14Regular.copy(
            color = AppTheme.colorScheme.buttonBackground,
            fontSize = 18.sp
        ),
        keyboardOptions = KeyboardOptions(
            imeAction = ImeAction.Done
        ),
        placeholder = {
            Text(
                text = hint,
                style = AppTheme.typography.body14Regular.copy(
                    color = Color(0xFFC7C9D9),
                    fontSize = 18.sp
                )
            )
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFF0BBC98),    // Primary Green when focused
            unfocusedBorderColor = Color(0xFFDDE5E9),  // Light Gray when unfocused
            cursorColor = Color(0xFF0BBC98),           // Primary Green for the blinking cursor
            focusedContainerColor = Color.Transparent, // Ensure background is clean
            unfocusedContainerColor = Color.Transparent
        ),
        singleLine = true
    )
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun AppOutlinedTextFieldPreview() {
    // Hoist the state for the preview
    var textValue by remember { mutableStateOf("") }

    AppTheme {
        AppOutlinedTextField(
            value = textValue,
            onValueChange = { textValue = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            hint = "Enter name"
        )
    }
}