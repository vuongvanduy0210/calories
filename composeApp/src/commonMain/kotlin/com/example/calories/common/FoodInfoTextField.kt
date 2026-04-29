package com.example.calories.common

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calories.theme.AppTheme

/**
 * A custom text field tailored for food information input, supporting labels, placeholders, and optional units.
 *
 * @param value The current text value of the input field.
 * @param onValueChange The callback triggered when the input text changes.
 * @param modifier The modifier to be applied to the text field container.
 * @param label The text displayed above the input field.
 * @param placeholder The hint text shown when the input field is empty.
 * @param focusable Whether the text field can receive focus and be interacted with.
 * @param isRequireInput Whether a required indicator (e.g., an asterisk) should be appended to the placeholder.
 * @param focusedBorderColor The border color when the text field is focused.
 * @param unfocusedBorderColor The border color when the text field is not focused.
 * @param inputType The type of keyboard to use for input.
 * @param valueUnit An optional unit string (e.g., "g", "kcal") that visually appends to the entered text.
 */
@Composable
fun FoodInfoTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "",
    placeholder: String = "",
    focusable: Boolean = true,
    isRequireInput: Boolean = false,
    focusedBorderColor: Color = AppTheme.colorScheme.primary,
    unfocusedBorderColor: Color = Color(0xFFE6E6E6),
    inputType: KeyboardType = KeyboardType.Unspecified,
    valueUnit: String? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val unitVisualTransformation = remember(valueUnit) {
        if (valueUnit != null) {
            VisualTransformation { text ->
                val suffix = " $valueUnit"
                val transformedText = AnnotatedString(text.text + suffix)
                val mapping = object : OffsetMapping {
                    override fun originalToTransformed(offset: Int): Int = offset
                    override fun transformedToOriginal(offset: Int): Int {
                        return if (offset > text.length) text.length else offset
                    }
                }
                TransformedText(transformedText, mapping)
            }
        } else {
            VisualTransformation.None
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(color = Color.White, shape = RoundedCornerShape(18.dp))
            .border(
                width = 1.dp,
                color = if (isFocused) focusedBorderColor else unfocusedBorderColor,
                shape = RoundedCornerShape(18.dp)
            )
            .padding(horizontal = 15.dp, vertical = 12.dp)
    ) {
        Text(
            text = label,
            style = AppTheme.typography.body14Regular.copy(color = Color(0xFF8F90A6)),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(8.dp))

        BasicTextField(
            modifier = Modifier.fillMaxWidth(),
            value = value,
            onValueChange = onValueChange,
            enabled = focusable,
            textStyle = AppTheme.typography.body14Regular.copy(
                fontSize = 16.sp,
                color = Color(0xFF3A3A3C)
            ),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = inputType
            ),
            interactionSource = interactionSource,
            visualTransformation = if (value.isNotEmpty()) unitVisualTransformation else VisualTransformation.None,
            decorationBox = { innerTextField ->
                Box(modifier = Modifier.fillMaxWidth()) {
                    if (value.isEmpty()) {
                        Text(
                            text = "$placeholder${if (isRequireInput) "*" else ""}",
                            style = AppTheme.typography.body14Regular.copy(
                                fontSize = 16.sp,
                                color = Color(0xFFC7C9D9)
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    innerTextField()
                }
            },
            cursorBrush = Brush.horizontalGradient(
                colors = listOf(
                    AppTheme.colorScheme.primary,
                    AppTheme.colorScheme.primary
                )
            )
        )
    }
}

@Preview
@Composable
private fun FoodInfoTextFieldPreview() {
    var text by remember { mutableStateOf("30") }
    AppTheme {
        Column(modifier = Modifier.padding(16.dp).padding(top = 100.dp)) {
            FoodInfoTextField(
                value = text,
                onValueChange = { text = it },
                label = "Brand name",
                placeholder = "ex.Campbell's",
                inputType = KeyboardType.Number,
                valueUnit = "g"
            )
            Spacer(Modifier.height(20.dp))
            FoodInfoTextField(
                value = text,
                isRequireInput = false,
                focusable = false,
                onValueChange = { text = it },
                label = "Brand name",
                placeholder = "ex.Campbell's"
            )
        }
    }
}