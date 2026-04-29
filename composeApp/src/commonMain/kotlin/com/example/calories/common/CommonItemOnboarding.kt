package com.example.calories.common

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calories.model.OnboardingCommonModel
import com.example.calories.theme.AppTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun CommonItemOnboarding(
    index: Int,
    modifier: Modifier = Modifier,
    model: OnboardingCommonModel,
    onClick: () -> Unit
) {
    val translateX = remember { Animatable(500f) }
    val alpha = remember { Animatable(0f) }
    LaunchedEffect(model) {
        delay(index * 100L)
        launch {
            translateX.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = 100f
                )
            )
        }
        launch {
            alpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 300)
            )
        }
    }
    SelectableItemContainer(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                this.translationX = translateX.value
                this.alpha = alpha.value
            },
        isSelected = model.isSelected,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(vertical = 16.dp, horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(model.imageResIcon),
                contentDescription = null,
                modifier = Modifier
            )

            Spacer(Modifier.width(16.dp))

            Text(
                text = stringResource(model.titleRes),
                style = AppTheme.typography.body14Regular.copy(
                    color = Color(0xFF1E1E1E),
                    fontSize = 18.sp
                )
            )
        }
    }
}