package com.example.calories.common

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * A highly performant, fully rounded progress bar built with Canvas.
 * Automatically animates smooth transitions when the progress value changes.
 *
 * @param progress The current progress value, ranging from 0.0 to 1.0.
 * @param modifier The modifier to be applied to the Canvas.
 * @param progressColor The color of the active progress indicator.
 * @param trackColor The color of the background track.
 * @param height The thickness (height) of the progress bar.
 * @param animationDuration The duration of the progress animation in milliseconds.
 */
@Composable
fun CustomProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    progressColor: Color = Color(0xFF0BBC98),
    trackColor: Color = Color(0xFFE7E7E7),
    height: Dp = 8.dp,
    animationDuration: Int = 1000
) {
    val safeProgress = progress.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = safeProgress,
        animationSpec = tween(
            durationMillis = animationDuration,
            easing = FastOutSlowInEasing
        ),
        label = "ProgressBarAnimation"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        val cornerRadius = CornerRadius(size.height / 2f)

        drawRoundRect(
            color = trackColor,
            size = size,
            cornerRadius = cornerRadius
        )

        drawRoundRect(
            color = progressColor,
            size = Size(width = size.width * animatedProgress, height = size.height),
            cornerRadius = cornerRadius
        )
    }
}