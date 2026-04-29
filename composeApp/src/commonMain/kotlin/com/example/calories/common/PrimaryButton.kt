package com.example.calories.common

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import calories.composeapp.generated.resources.Res
import calories.composeapp.generated.resources.ic_arrow_forward_long
import com.example.calories.theme.AppTheme
import com.example.calories.theme.EnableStatePreviewParameterProvider
import org.jetbrains.compose.resources.painterResource

/**
 * The primary button component for the application, conforming to the app's design system.
 *
 * @param modifier The modifier to be applied to the button.
 * @param contentText The text displayed inside the button.
 * @param isEnable Whether the button is enabled and clickable.
 * @param backgroundColor The background color of the button when enabled.
 * @param disableBackgroundColor The background color of the button when disabled.
 * @param contentColor The color of the text when the button is enabled.
 * @param disableContentColor The color of the text when the button is disabled.
 * @param onClick The callback to be invoked when the button is clicked.
 */
@Composable
fun PrimaryButton(
    modifier: Modifier = Modifier,
    contentText: String,
    isEnable: Boolean = true,
    backgroundColor: Color = AppTheme.colorScheme.buttonBackground,
    disableBackgroundColor: Color = AppTheme.colorScheme.disableButtonBackground,
    contentColor: Color = AppTheme.colorScheme.surface,
    disableContentColor: Color = AppTheme.colorScheme.surface,
    onClick: () -> Unit = {}
) {
    Text(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .then(
                if (isEnable) {
                    Modifier.bounceClick(onClick = onClick)
                } else {
                    Modifier
                }
            )
            .background(
                color = if (isEnable) backgroundColor else disableBackgroundColor,
                shape = RoundedCornerShape(18.dp)
            )
            .padding(vertical = 17.dp, horizontal = 10.dp),
        text = contentText,
        style = AppTheme.typography.body14Bold.copy(
            fontSize = 18.sp,
            color = if (isEnable) contentColor else disableContentColor,
            textAlign = TextAlign.Center
        ),
        overflow = TextOverflow.Ellipsis,
        maxLines = 1
    )
}

@Composable
fun PrimaryButton(
    modifier: Modifier = Modifier,
    contentText: String,
    isEnable: Boolean = true,
    backgroundColor: Color = AppTheme.colorScheme.buttonBackground,
    disableBackgroundColor: Color = AppTheme.colorScheme.disableButtonBackground,
    contentColor: Color = AppTheme.colorScheme.surface,
    disableContentColor: Color = AppTheme.colorScheme.surface,
    onClick: () -> Unit = {},
    trailingIcon: @Composable BoxScope.() -> Unit = {},
) {
    Box(
        modifier = modifier.clip(RoundedCornerShape(18.dp))
            .then(
                if (isEnable) {
                    Modifier.bounceClick(onClick = onClick)
                } else {
                    Modifier
                }
            )
            .background(
                color = if (isEnable) backgroundColor else disableBackgroundColor,
                shape = RoundedCornerShape(18.dp)
            )
            .padding(vertical = 16.dp, horizontal = 10.dp)
    ) {
        Text(
            modifier = Modifier.align(Alignment.Center).padding(horizontal = 50.dp),
            text = contentText,
            style = AppTheme.typography.body14Bold.copy(
                fontSize = 18.sp,
                color = if (isEnable) contentColor else disableContentColor,
                textAlign = TextAlign.Center
            ),
            overflow = TextOverflow.Ellipsis,
            maxLines = 1
        )
        trailingIcon()
    }
}

@Preview(showBackground = true)
@Composable
private fun Preview(
    @PreviewParameter(EnableStatePreviewParameterProvider::class) isEnable: Boolean,
) {
    AppTheme {
        PrimaryButton(
            modifier = Modifier.fillMaxWidth().padding(top = 50.dp),
            contentText = "asdhhhdhdhdhdhdhdhdhddhdhdhdhdhdhdhdddddddeqweqweqweqwe",
            isEnable = isEnable,
            trailingIcon = {
                Image(
                    modifier = Modifier.align(Alignment.CenterEnd).padding(end = 16.dp).size(24.dp),
                    painter = painterResource(Res.drawable.ic_arrow_forward_long),
                    contentDescription = null
                )
            }
        )
    }
}