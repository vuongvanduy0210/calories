package com.example.calories.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.calories.theme.AppTheme

/**
 * Sets up the immersive mode for dialogs based on the platform.
 */
@Composable
expect fun SetupDialogImmersiveMode()

/**
 * A customizable dialog component with a rounded white background.
 *
 * @param modifier The modifier to be applied to the dialog container.
 * @param onDismiss The callback to be invoked when the dialog is dismissed.
 * @param cancelable Whether the dialog can be dismissed by clicking outside or pressing the back button.
 * @param content The content to be displayed inside the dialog.
 */
@Composable
fun AppDialog(
    modifier: Modifier = Modifier,
    onDismiss: () -> Unit = {},
    cancelable: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    SetupDialogImmersiveMode()
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = cancelable,
            dismissOnClickOutside = cancelable,
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = modifier
                .fillMaxWidth(0.85f)
                .background(
                    color = Color.White,
                    shape = RoundedCornerShape(20.dp)
                )
                .padding(20.dp)
        ) {
            content()
        }
    }
}

/**
 * A standard alert dialog component with a title, description, and optional action buttons.
 *
 * @param modifier The modifier to be applied to the dialog container.
 * @param onDismiss The callback to be invoked when the dialog is dismissed.
 * @param title The title text of the alert dialog.
 * @param description The detailed message of the alert dialog.
 * @param cancelable Whether the dialog can be dismissed by clicking outside or pressing the back button.
 * @param leftButton The optional composable for the left action button.
 * @param rightButton The optional composable for the right action button.
 * @param bottomContent The optional composable for additional content below the buttons.
 */
@Composable
fun AppAlertDialog(
    modifier: Modifier = Modifier,
    onDismiss: () -> Unit = {},
    title: String,
    description: String,
    cancelable: Boolean = true,
    leftButton: @Composable (RowScope.() -> Unit)? = null,
    rightButton: @Composable (RowScope.() -> Unit)? = null,
    bottomContent: @Composable (ColumnScope.() -> Unit)? = null
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = cancelable,
            dismissOnClickOutside = cancelable,
            usePlatformDefaultWidth = false
        )
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth(0.85f)
                .background(
                    color = Color.White,
                    shape = RoundedCornerShape(20.dp)
                )
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                modifier = Modifier.padding(vertical = 3.dp),
                text = title,
                textAlign = TextAlign.Center,
                style = AppTheme.typography.body14Semibold.copy(
                    fontSize = 18.sp,
                    color = AppTheme.colorScheme.buttonBackground
                )
            )

            Text(
                modifier = Modifier.padding(vertical = 3.dp),
                text = description,
                textAlign = TextAlign.Center,
                lineHeight = 24.sp,
                style = AppTheme.typography.body14Semibold.copy(
                    fontSize = 14.sp,
                    color = Color(0xFF6B7588)
                )
            )

            if (leftButton != null || rightButton != null) {
                Spacer(modifier = Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (leftButton != null) {
                        leftButton()
                    }

                    if (rightButton != null) {
                        rightButton()
                    }
                }
            }

            if (bottomContent != null) {
                Spacer(modifier = Modifier.height(20.dp))
                bottomContent()
            }
        }
    }
}

/**
 * A highly customizable action dialog that supports Slot API for content and buttons.
 * It reuses [AppDialog] for consistent background and platform-level behavior.
 *
 * @param modifier The modifier to be applied to the internal column container.
 * @param onDismiss The callback to be invoked when the dialog is dismissed.
 * @param cancelable Whether the dialog can be dismissed by clicking outside.
 * @param leftButton Slot for the left action button (usually "Cancel" or "Back").
 * @param rightButton Slot for the right action button (usually "Confirm" or "Next").
 * @param content Slot API: The main custom UI to be displayed in the center of the dialog.
 */
@Composable
fun AppActionDialog(
    modifier: Modifier = Modifier,
    onDismiss: () -> Unit = {},
    cancelable: Boolean = true,
    leftButton: @Composable (RowScope.() -> Unit)? = null,
    rightButton: @Composable (RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    AppDialog(
        onDismiss = onDismiss,
        cancelable = cancelable
    ) {
        Column(
            modifier = modifier,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            content()
            if (leftButton != null || rightButton != null) {
                Spacer(modifier = Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    leftButton?.invoke(this)
                    rightButton?.invoke(this)
                }
            }
        }
    }
}

@Preview(name = "Dialog - 2 Buttons")
@Composable
private fun AppDialogTwoButtonsPreview() {
    AppTheme {
        AppAlertDialog(
            title = "Delete Account",
            description = "Your health data will be deleted. Are you sure you want to delete your account?",
            leftButton = {
                PrimaryButton(
                    modifier = Modifier.weight(1f),
                    contentText = "Cancel",
                    backgroundColor = Color(0xFF6B7588),
                    onClick = {}
                )
            },
            rightButton = {
                PrimaryButton(
                    modifier = Modifier.weight(1f),
                    contentText = "Yes",
                    onClick = {}
                )
            }
        )
    }
}

@Preview(name = "Dialog - 2 Buttons")
@Composable
private fun AppDialogPreview() {
    AppTheme {
        var isShow by remember { mutableStateOf(true) }
        if (isShow) {
            AppDialog(
                onDismiss = {
                    isShow = false
                }
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Lỗi kết nối",
                        style = AppTheme.typography.title20Bold
                    )
                }
            }
        }
    }
}

@Preview(name = "Custom Content Dialog")
@Composable
private fun AppActionDialogPreview() {
    AppTheme {
        var textValue by remember { mutableStateOf("") }
        AppActionDialog(
            onDismiss = {},
            leftButton = {
                PrimaryButton(
                    modifier = Modifier.weight(1f),
                    contentText = "Cancel",
                    backgroundColor = Color(0xFFDDE5E9),
                    onClick = {}
                )
            },
            rightButton = {
                PrimaryButton(
                    modifier = Modifier.weight(1f),
                    contentText = "Save",
                    onClick = {}
                )
            }
        ) {
            Text(
                text = "Select Your Height",
                style = AppTheme.typography.body14Semibold.copy(
                    fontSize = 18.sp,
                    color = AppTheme.colorScheme.buttonBackground
                )
            )
            Spacer(modifier = Modifier.height(12.dp))
            AppOutlinedTextField(
                value = textValue,
                onValueChange = { textValue = it },
                modifier = Modifier.fillMaxWidth(),
                hint = "Enter name"
            )
        }
    }
}