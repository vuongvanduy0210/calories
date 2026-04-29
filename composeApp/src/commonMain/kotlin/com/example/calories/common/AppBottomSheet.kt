package com.example.calories.common

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import calories.composeapp.generated.resources.Res
import calories.composeapp.generated.resources.ic_close_bottom_sheet
import com.example.calories.theme.AppTheme
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource


/**
 * A generic bottom sheet component for the application.
 *
 * @param modifier The modifier to be applied to the bottom sheet.
 * @param title The title displayed in the header of the bottom sheet.
 * @param onDismiss The callback to be invoked when the bottom sheet is dismissed.
 * @param sheetState The state of the bottom sheet.
 * @param content The content to be displayed inside the bottom sheet. It provides a `hideSheet` lambda that can be called to dismiss the sheet with an animation.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppBottomSheet(
    modifier: Modifier = Modifier,
    title: String = "",
    onDismiss: () -> Unit = {},
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    content: @Composable ColumnScope.(hideSheet: () -> Unit) -> Unit
) {
    val coroutineScope = rememberCoroutineScope()

    val hideBottomSheet: () -> Unit = {
        coroutineScope.launch {
            sheetState.hide()
            onDismiss()
        }
    }

    ModalBottomSheet(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 40.dp),
        onDismissRequest = hideBottomSheet,
        sheetState = sheetState,
        containerColor = Color.White,
        dragHandle = null,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) }
    ) {
        SetupDialogImmersiveMode()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (title.isNotEmpty()) {
                BottomSheetHeader(
                    modifier = Modifier.fillMaxWidth(),
                    onDismiss = hideBottomSheet,
                    title = title
                )
                Spacer(modifier = Modifier.height(4.dp))
            }
            content(hideBottomSheet)
        }
    }
}

/**
 * The header component for the bottom sheet, containing a title and a close button.
 *
 * @param modifier The modifier to be applied to the header.
 * @param title The text to be displayed as the title.
 * @param onDismiss The callback to be invoked when the close button is clicked.
 */
@Composable
fun BottomSheetHeader(
    modifier: Modifier = Modifier,
    title: String = "",
    onDismiss: () -> Unit = {}
) {
    Box(modifier = modifier.padding(vertical = 10.dp)) {
        Image(
            modifier = Modifier.bounceClick(onClick = onDismiss),
            painter = painterResource(Res.drawable.ic_close_bottom_sheet),
            contentDescription = "img_close"
        )
        Text(
            text = title,
            modifier = Modifier.align(Alignment.Center).padding(horizontal = 50.dp),
            style = AppTheme.typography.body14Semibold.copy(
                fontSize = 18.sp,
                color = AppTheme.colorScheme.buttonBackground
            ),
            textAlign = TextAlign.Center
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(name = "App Bottom Sheet", showBackground = true, backgroundColor = 0xFFF0F0F0)
@Composable
private fun AppBottomSheetPreview() {
    var isSheetVisible by remember { mutableStateOf(true) }

    AppTheme {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Button(onClick = { isSheetVisible = true }) {
                Text("Mở Bottom Sheet")
            }
        }

        if (isSheetVisible) {
            AppBottomSheet(
                title = "Cập nhật thông tin",
                onDismiss = { isSheetVisible = false }
            ) { hideSheet ->
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Lựa chọn 1: Giảm cân",
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Lựa chọn 2: Tăng cơ",
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { hideSheet() },
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("Lưu thay đổi")
                }
            }
        }
    }
}

@Preview(name = "Bottom Sheet Header", showBackground = true)
@Composable
private fun BottomSheetHeaderPreview() {
    AppTheme {
        Surface(color = Color.White) {
            BottomSheetHeader(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                title = "Tiêu đề mẫu"
            )
        }
    }
}