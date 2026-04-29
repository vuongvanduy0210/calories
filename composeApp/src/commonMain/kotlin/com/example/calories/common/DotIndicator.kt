package com.example.calories.common

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calories.theme.AppTheme
import kotlinx.coroutines.launch

/**
 * Style configuration for [DotIndicator].
 *
 * @param dotSize          Diameter of each inactive dot.
 * @param selectedDotSize  Diameter of the active dot (circle).
 * @param spacing          Gap between consecutive dots.
 * @param activeColor      Fill colour of the selected dot.
 * @param inactiveColor    Fill colour of unselected dots.
 * @param animDurationMs   Duration (ms) of the size / colour transition.
 */
@Immutable
data class DotIndicatorStyle(
    val dotSize: Dp = 8.dp,
    val selectedDotSize: Dp = 8.dp,
    val spacing: Dp = 8.dp,
    val activeColor: Color = Color(0xFF2D3142),
    val inactiveColor: Color = Color(0xFFBCBEC3),
    val animDurationMs: Int = 300,
)

/**
 * A horizontal dot indicator where all dots are circles.
 * The selected dot smoothly scales up and changes colour.
 *
 * Typical usage with a `HorizontalPager`:
 * ```kotlin
 * val pagerState = rememberPagerState { pages.size }
 *
 * HorizontalPager(state = pagerState) { page -> … }
 *
 * DotIndicator(
 *     totalDots = pages.size,
 *     selectedIndex = pagerState.currentPage,
 * )
 * ```
 *
 * @param totalDots     Number of pages / dots to render.
 * @param selectedIndex Zero-based index of the currently active page.
 * @param modifier      Optional [Modifier] for the indicator row.
 * @param style         Visual style — see [DotIndicatorStyle].
 */
@Composable
fun DotIndicator(
    modifier: Modifier = Modifier,
    totalDots: Int,
    selectedIndex: Int,
    style: DotIndicatorStyle = DotIndicatorStyle(),
) {
    if (totalDots <= 0) return

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(style.spacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(totalDots) { index ->
            AnimatedDot(
                isSelected = index == selectedIndex,
                style = style,
            )
        }
    }
}

/**
 * A single circular dot with spring-based animations:
 * - **Size**: bounces from [DotIndicatorStyle.dotSize] to [DotIndicatorStyle.selectedDotSize]
 *   with a slight overshoot for a juicy feel.
 * - **Colour**: smoothly interpolates between inactive and active colours.
 * - **Vertical pop**: the dot translates upward slightly when selected, adding life.
 */
@Composable
private fun AnimatedDot(
    isSelected: Boolean,
    style: DotIndicatorStyle,
) {
    // 0 → inactive, 1 → active
    val fraction = remember { Animatable(if (isSelected) 1f else 0f) }

    // Vertical bounce offset (px)
    val offsetY = remember { Animatable(0f) }

    LaunchedEffect(isSelected) {
        if (isSelected) {
            // Selecting: spring with overshoot
            launch {
                fraction.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow,
                    ),
                )
            }
            // Subtle upward pop then settle
            launch {
                offsetY.animateTo(
                    targetValue = -8f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium,
                    ),
                )
                offsetY.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium,
                    ),
                )
            }
        } else {
            // Deselecting: ease back down
            launch {
                fraction.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(
                        durationMillis = style.animDurationMs,
                        easing = FastOutSlowInEasing,
                    ),
                )
            }
            launch {
                offsetY.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(
                        durationMillis = style.animDurationMs,
                        easing = FastOutSlowInEasing,
                    ),
                )
            }
        }
    }

    // Interpolated color
    val colorFraction = fraction.value.coerceIn(0f, 1f)
    val color = lerp(style.inactiveColor, style.activeColor, colorFraction)

    // Use selectedDotSize as the fixed container size to avoid layout shifts.
    // We scale the content within this fixed space using graphicsLayer.
    Box(
        modifier = Modifier
            .size(style.selectedDotSize)
            .graphicsLayer {
                // Initial scale is dotSize / selectedDotSize
                val baseScale = style.dotSize / style.selectedDotSize
                val scale = baseScale + (1f - baseScale) * fraction.value.coerceAtLeast(0f)
                scaleX = scale
                scaleY = scale
                translationY = offsetY.value
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(style.selectedDotSize)) {
            drawCircle(
                color = color,
                radius = size.minDimension / 2f,
            )
        }
    }
}

/** Linear colour interpolation between [start] and [end] by [fraction] ∈ [0, 1]. */
private fun lerp(start: Color, end: Color, fraction: Float): Color {
    val f = fraction.coerceIn(0f, 1f)
    return Color(
        red = start.red + (end.red - start.red) * f,
        green = start.green + (end.green - start.green) * f,
        blue = start.blue + (end.blue - start.blue) * f,
        alpha = start.alpha + (end.alpha - start.alpha) * f,
    )
}

// ──────────────────────── Previews ────────────────────────

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun DotIndicatorInteractivePreview() {
    val totalDots = 4
    var selectedIndex by remember { mutableIntStateOf(0) }

    AppTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            DotIndicator(
                totalDots = totalDots,
                selectedIndex = selectedIndex,
            )

            Text(
                text = "Page ${selectedIndex + 1} / $totalDots",
                fontSize = 14.sp,
                color = Color(0xFF6B7588),
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Previous button
                Box(
                    modifier = Modifier
                        .background(
                            color = if (selectedIndex > 0) Color(0xFF222222) else Color(0xFFD9D9D9),
                            shape = RoundedCornerShape(12.dp),
                        )
                        .clickable(enabled = selectedIndex > 0) {
                            selectedIndex--
                        }
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "← Previous",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                    )
                }

                // Next button
                Box(
                    modifier = Modifier
                        .background(
                            color = if (selectedIndex < totalDots - 1) Color(0xFF222222) else Color(0xFFD9D9D9),
                            shape = RoundedCornerShape(12.dp),
                        )
                        .clickable(enabled = selectedIndex < totalDots - 1) {
                            selectedIndex++
                        }
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Next →",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                    )
                }
            }
        }
    }
}

