package com.example.calories.common

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.PointerInputModifierNode
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.calories.theme.AppTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch


/**
 * Adds a bounce (scale-down) animation effect when the component is pressed,
 * followed by a subtle pulse (breathing) animation while held.
 *
 * Implemented with [Modifier.Node] for optimal performance:
 * - Zero allocation per recomposition
 * - Animation runs on draw phase, decoupled from composition
 *
 * @param scaleDown The target scale ratio when pressed. Default is 0.9f (90% of original size).
 * @param pulseAmplitude How much the scale oscillates while held. Default is 0.04f.
 * @param pulseDurationMs Half-cycle duration of the pulse animation in ms. Default is 600ms.
 * @param onClick The callback to be invoked when the component is clicked.
 */
fun Modifier.bounceClick(
    scaleDown: Float = 0.9f,
    pulseAmplitude: Float = 0.04f,
    pulseDurationMs: Int = 600,
    onClick: () -> Unit,
): Modifier = this then BounceClickElement(scaleDown, pulseAmplitude, pulseDurationMs, onClick)

private data class BounceClickElement(
    val scaleDown: Float,
    val pulseAmplitude: Float,
    val pulseDurationMs: Int,
    val onClick: () -> Unit,
) : ModifierNodeElement<BounceClickNode>() {

    override fun create(): BounceClickNode =
        BounceClickNode(scaleDown, pulseAmplitude, pulseDurationMs, onClick)

    override fun update(node: BounceClickNode) {
        node.scaleDown = scaleDown
        node.pulseAmplitude = pulseAmplitude
        node.pulseDurationMs = pulseDurationMs
        node.onClick = onClick
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "bounceClick"
        properties["scaleDown"] = scaleDown
        properties["pulseAmplitude"] = pulseAmplitude
        properties["pulseDurationMs"] = pulseDurationMs
    }
}

private class BounceClickNode(
    var scaleDown: Float,
    var pulseAmplitude: Float,
    var pulseDurationMs: Int,
    var onClick: () -> Unit,
) : Modifier.Node(), PointerInputModifierNode, DrawModifierNode {

    private val scale = Animatable(1f)
    private val pressAnimSpec = tween<Float>(durationMillis = 100, easing = FastOutSlowInEasing)

    /** Whether a finger is currently touching the screen (between Press and Release). */
    private var isTouching = false

    /** Whether the pointer is currently inside the component bounds. */
    private var isInsideBounds = false

    private var pulseJob: Job? = null
    private var pressJob: Job? = null

    override fun ContentDrawScope.draw() {
        withTransform(
            transformBlock = {
                scale(
                    scaleX = scale.value,
                    scaleY = scale.value,
                    pivot = Offset(size.width / 2f, size.height / 2f),
                )
            },
            drawBlock = { this@draw.drawContent() },
        )
    }

    override fun onPointerEvent(
        pointerEvent: PointerEvent,
        pass: PointerEventPass,
        bounds: IntSize,
    ) {
        if (pass != PointerEventPass.Main) return
        when (pointerEvent.type) {
            PointerEventType.Press -> onPress()
            PointerEventType.Move -> onMove(pointerEvent, bounds)
            PointerEventType.Release -> onRelease(consumed = false)
            PointerEventType.Exit -> onRelease(consumed = true)
        }
    }

    override fun onCancelPointerInput() {
        onRelease(consumed = true)
    }

    private fun onPress() {
        if (isTouching) return
        isTouching = true
        isInsideBounds = true
        animateDown()
    }

    private fun onMove(pointerEvent: PointerEvent, bounds: IntSize) {
        if (!isTouching) return
        val position = pointerEvent.changes.firstOrNull()?.position ?: return
        val inside = position.x in 0f..bounds.width.toFloat() &&
                position.y in 0f..bounds.height.toFloat()

        if (inside && !isInsideBounds) {
            // Re-entered bounds → scale down again + resume pulse
            isInsideBounds = true
            animateDown()
        } else if (!inside && isInsideBounds) {
            // Left bounds → scale back to normal
            isInsideBounds = false
            animateUp()
        }
    }

    private fun onRelease(consumed: Boolean) {
        if (!isTouching) return
        val wasInside = isInsideBounds
        isTouching = false
        isInsideBounds = false
        stopPulse()
        pressJob?.cancel()
        pressJob = null
        coroutineScope.launch {
            scale.animateTo(1f, pressAnimSpec)
            if (!consumed && wasInside) onClick()
        }
    }

    /** Animate to pressed state and start pulse breathing. */
    private fun animateDown() {
        stopPulse()
        pressJob?.cancel()
        pressJob = coroutineScope.launch {
            // 1. Bounce down
            scale.animateTo(scaleDown, pressAnimSpec)
            // 2. Start pulse (breathing) while held inside bounds
            if (isTouching && isInsideBounds) {
                pulseJob = coroutineScope.launch {
                    scale.animateTo(
                        targetValue = scaleDown + pulseAmplitude,
                        animationSpec = infiniteRepeatable(
                            animation = tween(
                                durationMillis = pulseDurationMs,
                                easing = FastOutSlowInEasing,
                            ),
                            repeatMode = RepeatMode.Reverse,
                        ),
                    )
                }
            }
        }
    }

    /** Animate back to idle state and stop pulse. */
    private fun animateUp() {
        stopPulse()
        pressJob?.cancel()
        pressJob = coroutineScope.launch {
            scale.animateTo(1f, pressAnimSpec)
        }
    }

    private fun stopPulse() {
        pulseJob?.cancel()
        pulseJob = null
    }
}


/**
 * Parses a string containing square brackets [] and returns an [AnnotatedString].
 * Text outside brackets is styled with [normalStyle].
 * Text inside brackets is styled with [highlightStyle].
 *
 * Paragraph-level properties (e.g. [lineHeight][TextStyle.lineHeight],
 * [textAlign][TextStyle.textAlign]) are taken from [normalStyle] and applied
 * to the entire string so that line breaks (`\n`) are rendered correctly.
 *
 * Example:
 * ```kotlin
 * Text(
 *     text = getHighlightedText(
 *         fullText = "Track\n[Your Calories]",
 *         highlightStyle = TextStyle(color = Color.Blue, fontWeight = FontWeight.Bold),
 *         normalStyle = TextStyle(color = Color.Gray, lineHeight = 44.sp),
 *     )
 * )
 * ```
 *
 * @param fullText       The raw string containing brackets (e.g., "Track [Your Calories]").
 * @param highlightStyle The [TextStyle] applied to text inside the brackets.
 * @param normalStyle    The [TextStyle] applied to text outside the brackets.
 *                       Its paragraph properties (lineHeight, textAlign, …) apply to the whole text.
 * @return An [AnnotatedString] with the applied styles.
 */
@Composable
fun getHighlightedText(
    fullText: String,
    highlightStyle: TextStyle = AppTheme.typography.body14Semibold,
    normalStyle: TextStyle = AppTheme.typography.body14Semibold,
): AnnotatedString {
    val highlightSpan = highlightStyle.toSpanStyle()
    val normalSpan = normalStyle.toSpanStyle()
    val paragraphStyle = normalStyle.toParagraphStyle()

    return buildAnnotatedString {
        val startIndex = fullText.indexOf('[')
        val endIndex = fullText.indexOf(']')

        val plainText = if (startIndex != -1 && endIndex != -1 && startIndex < endIndex) {
            // 1. Append the text BEFORE the '['
            withStyle(style = normalSpan) {
                append(fullText.substring(0, startIndex))
            }

            // 2. Append the text INSIDE the '[]' with the highlight style
            withStyle(style = highlightSpan) {
                append(fullText.substring(startIndex + 1, endIndex))
            }

            // 3. Append the text AFTER the ']'
            withStyle(style = normalSpan) {
                append(fullText.substring(endIndex + 1))
            }

            fullText.substring(0, startIndex) +
                    fullText.substring(startIndex + 1, endIndex) +
                    fullText.substring(endIndex + 1)
        } else {
            // Fallback: no valid brackets found
            withStyle(style = normalSpan) {
                append(fullText)
            }
            fullText
        }

        // Apply paragraph style (lineHeight, textAlign, …) to the entire text
        addStyle(paragraphStyle, 0, plainText.length)
    }
}

/**
 * A common container for selectable items using the Slot API pattern.
 *
 * @param isSelected The current selection state of the item.
 * @param modifier The modifier to be applied to the outer container.
 * @param onClick The callback to be invoked when the container is clicked. If null, the container is not clickable.
 * @param selectedBackgroundColor The background color applied when [isSelected] is true.
 * @param unselectedBackgroundColor The background color applied when [isSelected] is false.
 * @param selectedBorderColor The color of the border when [isSelected] is true.
 * @param unselectedBorderColor The color of the border when [isSelected] is false.
 * @param content The Composable content to be rendered inside this container.
 */
@Composable
fun SelectableItemContainer(
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    selectedBackgroundColor: Color = Color(0xFFEDFFFB),
    unselectedBackgroundColor: Color = Color.White,
    selectedBorderColor: Color = Color(0xFF0BBC98),
    unselectedBorderColor: Color = Color(0xFFDDE5E9),
    content: @Composable BoxScope.() -> Unit
) {
    val backgroundColor = if (isSelected) selectedBackgroundColor else unselectedBackgroundColor
    val borderColor = if (isSelected) selectedBorderColor else unselectedBorderColor
    val borderWidth = 1.2.dp

    val shape = RoundedCornerShape(18.dp)

    Box(
        modifier = modifier
            .then(
                if (onClick != null) Modifier.bounceClick { onClick() } else Modifier
            )
            .clip(shape)
            .background(backgroundColor)
            .border(width = borderWidth, color = borderColor, shape = shape),
        content = content
    )
}