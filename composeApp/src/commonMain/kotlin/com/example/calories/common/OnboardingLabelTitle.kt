package com.example.calories.common

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calories.theme.AppTheme

/**
 * An onboarding title label that pops up from the bottom-left corner.
 *
 * @param title The text content.
 */
@Composable
fun OnboardingTitleLabel(
    modifier: Modifier = Modifier,
    title: String
) {
    val animationProgress = remember { Animatable(0f) }

    // Re-run animation when title changes
    LaunchedEffect(title) {
        animationProgress.snapTo(0f)
        animationProgress.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = 80f
            )
        )
    }

    val labelShape = remember {
        RoundedCornerShape(
            topStart = 30.dp,
            topEnd = 30.dp,
            bottomStart = 6.dp,
            bottomEnd = 30.dp
        )
    }

    Text(
        text = title,
        style = AppTheme.typography.body14Semibold.copy(
            color = Color(0xFF3A3A3C),
            fontSize = 20.sp
        ),
        modifier = modifier
            .graphicsLayer {
                transformOrigin = TransformOrigin(0f, 1f)
                scaleX = animationProgress.value
                scaleY = animationProgress.value
                alpha = (animationProgress.value * 2f).coerceIn(0f, 1f)
            }
            .shadow(
                elevation = 5.dp,
                shape = labelShape,
                clip = false
            )
            .background(
                color = Color.White,
                shape = labelShape
            )
            .padding(horizontal = 26.dp, vertical = 14.dp)
    )
}