package com.example.calories.common

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calories.theme.AppTheme
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Style for WheelPicker — kept separate for easier customization.
 *
 * @param horizontalAlignment Where to place content horizontally — applies both to the
 *                            whole column (when the picker is wider than its content) and
 *                            to each text row inside its slot. Use [Alignment.CenterStart],
 *                            [Alignment.Center], or [Alignment.CenterEnd].
 */
@Immutable
data class WheelPickerStyle(
    val textStyle: TextStyle,
    val selectedTextStyle: TextStyle,
    val itemHeight: Dp = 48.dp,
    val visibleItemCount: Int = 5,
    val scaleOnSelect: Boolean = true,
    val minScale: Float = 0.75f,
    val maxScale: Float = 1f,
    val fadeEdges: Boolean = true,
    val horizontalAlignment: Alignment = Alignment.Center,
) {
    init {
        require(visibleItemCount >= 1) { "visibleItemCount must be >= 1" }
        require(minScale in 0f..maxScale) { "minScale must be in [0, maxScale]" }
    }
}

/**
 * Vertical WheelPicker driven by an item count + getter.
 * This is the memory-friendly primary API — it never materializes a List<T>,
 * so it's safe for very large ranges (e.g. 0..1000).
 *
 * For most cases, prefer the `items: List<T>` overload below for ergonomics.
 *
 * @param itemCount Total number of items.
 * @param itemAt Returns the displayed text for a given index. Called only for
 *               visible items, so it can be a cheap computation.
 * @param widthSampleText Text used to measure column width. If null, the function
 *                        probes a few items to find the longest displayed string,
 *                        then measures `"8" * length` (a wide tabular digit).
 *                        Override only if your items contain wide non-digit
 *                        characters (e.g. "M", "W").
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WheelPicker(
    itemCount: Int,
    itemAt: (Int) -> String,
    modifier: Modifier = Modifier,
    initialIndex: Int = 0,
    style: WheelPickerStyle = defaultWheelPickerStyle(),
    widthSampleText: String? = null,
    overlayContent: (@Composable (itemHeight: Dp) -> Unit)? = null,
    enableHaptic: Boolean = true,
    onValueChange: (index: Int) -> Unit,
) {
    if (itemCount <= 0) return

    // Computed once — listState only consumes its initial value on first composition.
    val safeInitialIndex = remember {
        initialIndex.coerceIn(0, itemCount - 1)
    }

    val listState = rememberLazyListState(initialFirstVisibleItemIndex = safeInitialIndex)
    val haptic = LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()

    val slotHeight = style.itemHeight
    val pickerHeight = slotHeight * style.visibleItemCount
    val halfVisible = (style.visibleItemCount - 1) / 2

    // ─── Width measurement ───
    // We only re-measure when the data or text style changes. scaleOnSelect/maxScale
    // affect the multiplier but not the underlying measurement, so they're folded in
    // outside `remember`.
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current

    val measuringStyle = remember(style.textStyle, style.selectedTextStyle) {
        val normalSize = style.textStyle.fontSize
        val selectedSize = style.selectedTextStyle.fontSize
        if (selectedSize.isSp && normalSize.isSp && selectedSize.value >= normalSize.value) {
            style.selectedTextStyle
        } else {
            style.textStyle
        }
    }

    // Probe a few items to find the longest displayed string. Three samples cover
    // the common cases (monotonic numeric ranges, alphabetic lists). If your data
    // can have an arbitrary widest item somewhere in the middle, pass widthSampleText.
    val rawWidthPx: Int = remember(itemCount, itemAt, measuringStyle, widthSampleText) {
        val sample = widthSampleText ?: run {
            val probeIndices = intArrayOf(0, itemCount - 1, itemCount / 2)
            var maxLen = 0
            for (idx in probeIndices) {
                if (idx in 0 until itemCount) {
                    val len = itemAt(idx).length
                    if (len > maxLen) maxLen = len
                }
            }
            "8".repeat(maxLen.coerceAtLeast(1))
        }
        textMeasurer.measure(text = sample, style = measuringStyle).size.width
    }

    val maxItemWidth: Dp = run {
        val multiplier = if (style.scaleOnSelect) style.maxScale else 1f
        with(density) { (rawWidthPx * multiplier).toDp() + 4.dp }
    }

    // ─── Centered index ───
    // The contentPadding(top = halfVisible * itemHeight) below shifts content so the
    // FIRST visible item (when scrollOffset == 0) sits at the picker's center slot.
    // Once the user has scrolled past half an item-height, the next item snaps into
    // the center.
    val itemHeightPx = remember(slotHeight, density) {
        with(density) { slotHeight.toPx() }
    }

    val centeredIndex by remember(listState, itemHeightPx, itemCount) {
        derivedStateOf {
            val first = listState.firstVisibleItemIndex
            val scrollOffset = listState.firstVisibleItemScrollOffset.toFloat()
            val extra = if (itemHeightPx > 0f) {
                (scrollOffset / itemHeightPx + 0.5f).toInt()
            } else 0
            (first + extra).coerceIn(0, itemCount - 1)
        }
    }

    // Emit changes via snapshotFlow. distinctUntilChanged is essentially free here
    // because derivedStateOf already throttles to actual value changes.
    var isFirstEmission by remember { mutableStateOf(true) }
    LaunchedEffect(listState, itemCount) {
        snapshotFlow { centeredIndex }
            .distinctUntilChanged()
            .collect { index ->
                if (isFirstEmission) {
                    isFirstEmission = false
                    return@collect
                }
                if (enableHaptic) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                onValueChange(index)
            }
    }

    val snapBehavior = rememberSnapFlingBehavior(listState)

    Box(
        modifier = modifier.height(pickerHeight),
        contentAlignment = Alignment.Center,
    ) {
        val verticalPadding = slotHeight * halfVisible
        val contentPadding = PaddingValues(vertical = verticalPadding)

        LazyColumn(
            state = listState,
            flingBehavior = snapBehavior,
            contentPadding = contentPadding,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxHeight()
                .width(maxItemWidth)
                .align(style.horizontalAlignment),
        ) {
            items(
                count = itemCount,
                key = { it },
            ) { index ->
                WheelPickerItem(
                    text = itemAt(index),
                    index = index,
                    listState = listState,
                    isSelected = index == centeredIndex,
                    style = style,
                    itemWidth = maxItemWidth,
                    contentAlignment = style.horizontalAlignment,
                    onItemClick = {
                        coroutineScope.launch {
                            listState.animateScrollToItem(index)
                        }
                    },
                )
            }
        }

        if (overlayContent != null) {
            Box(
                modifier = Modifier
                    .width(maxItemWidth)
                    .align(style.horizontalAlignment),
            ) {
                overlayContent(style.itemHeight)
            }
        }
    }
}

/**
 * Convenience overload that takes a List<T>.
 *
 * Pre-computes display strings once per (items, displayText) pair so each item
 * recomposition doesn't re-run the formatter.
 *
 * For very large ranges, prefer the `itemCount + itemAt` overload to avoid
 * materializing the list.
 */
@Composable
fun <T> WheelPicker(
    items: List<T>,
    modifier: Modifier = Modifier,
    initialIndex: Int = 0,
    style: WheelPickerStyle = defaultWheelPickerStyle(),
    displayText: (T) -> String = { it.toString() },
    overlayContent: (@Composable (itemHeight: Dp) -> Unit)? = null,
    enableHaptic: Boolean = true,
    onValueChange: (index: Int, item: T) -> Unit,
) {
    if (items.isEmpty()) return
    val displayed = remember(items, displayText) {
        Array(items.size) { displayText(items[it]) }
    }

    WheelPicker(
        itemCount = items.size,
        itemAt = { displayed[it] },
        modifier = modifier,
        initialIndex = initialIndex,
        style = style,
        overlayContent = overlayContent,
        enableHaptic = enableHaptic,
        onValueChange = { index -> onValueChange(index, items[index]) },
    )
}

/**
 * Convenience overload for IntRange. Uses the count-based API internally,
 * so no list is ever allocated even for large ranges (e.g. 0..1000).
 */
@Composable
fun NumberWheelPicker(
    range: IntRange,
    modifier: Modifier = Modifier,
    initialValue: Int = range.first,
    style: WheelPickerStyle = defaultWheelPickerStyle(),
    valueFormatter: ((Int) -> String)? = null,
    enableHaptic: Boolean = true,
    onValueChange: (Int) -> Unit,
) {
    val first = range.first
    val count = (range.last - first + 1).coerceAtLeast(0)
    if (count <= 0) return

    val itemAt = remember(first, valueFormatter) {
        { index: Int ->
            val value = first + index
            valueFormatter?.invoke(value) ?: value.toString()
        }
    }

    WheelPicker(
        itemCount = count,
        itemAt = itemAt,
        modifier = modifier,
        initialIndex = (initialValue - first).coerceIn(0, count - 1),
        style = style,
        enableHaptic = enableHaptic,
        onValueChange = { index -> onValueChange(first + index) },
    )
}

/**
 * Default style. Remembered so callers don't pay the cost of rebuilding TextStyle
 * objects on every recomposition.
 */
@Composable
fun defaultWheelPickerStyle(): WheelPickerStyle {
    val theme = AppTheme.typography
    val accent = AppTheme.colorScheme.buttonBackground
    return remember(theme, accent) {
        WheelPickerStyle(
            textStyle = theme.body14Regular.copy(
                fontSize = 26.sp,
                color = Color(0xFF6B7588),
            ),
            selectedTextStyle = theme.body14Medium.copy(
                fontSize = 28.sp,
                color = accent,
            ),
        )
    }
}

@Composable
private fun WheelPickerItem(
    text: String,
    index: Int,
    listState: LazyListState,
    isSelected: Boolean,
    style: WheelPickerStyle,
    itemWidth: Dp,
    contentAlignment: Alignment,
    onItemClick: () -> Unit,
) {
    val effectiveStyle = if (isSelected) style.selectedTextStyle else style.textStyle

    // Pivot the scale transform toward the same edge as the content alignment, so
    // smaller (non-selected) items stay flush with the chosen edge instead of
    // collapsing toward the center of the maxItemWidth slot.
    val pivotX = when (contentAlignment) {
        Alignment.CenterStart, Alignment.TopStart, Alignment.BottomStart -> 0f
        Alignment.CenterEnd, Alignment.TopEnd, Alignment.BottomEnd -> 1f
        else -> 0.5f
    }

    Box(
        modifier = Modifier
            .height(style.itemHeight)
            .width(itemWidth)
            .clickable(
                interactionSource = null,
                indication = null,
                onClick = onItemClick,
            )
            .graphicsLayer {
                transformOrigin = TransformOrigin(pivotX, 0.5f)
                val layoutInfo = listState.layoutInfo
                val visible = layoutInfo.visibleItemsInfo
                var itemOffset = Int.MIN_VALUE
                var itemSize = 0
                for (i in visible.indices) {
                    val info = visible[i]
                    if (info.index == index) {
                        itemOffset = info.offset
                        itemSize = info.size
                        break
                    }
                }

                if (itemOffset != Int.MIN_VALUE) {
                    val center =
                        (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2f
                    val itemCenter = itemOffset + itemSize / 2f
                    val distance = abs(itemCenter - center)

                    val viewportHalfHeight =
                        (layoutInfo.viewportEndOffset - layoutInfo.viewportStartOffset) / 2f
                    val normalized = if (viewportHalfHeight > 0) {
                        (distance / viewportHalfHeight).coerceIn(0f, 1f)
                    } else 0f

                    val progress = 1f - normalized

                    if (style.scaleOnSelect) {
                        val scale = style.minScale + (style.maxScale - style.minScale) * progress
                        scaleX = scale
                        scaleY = scale
                    }

                    if (style.fadeEdges) {
                        alpha = 0.35f + 0.65f * progress
                    }
                } else {
                    if (style.scaleOnSelect) {
                        scaleX = style.minScale
                        scaleY = style.minScale
                    }
                    if (style.fadeEdges) {
                        alpha = 0.2f
                    }
                }
            },
        contentAlignment = contentAlignment,
    ) {
        Text(
            text = text,
            style = effectiveStyle,
        )
    }
}

// ==================== PREVIEWS ====================

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
fun WheelPickerWeightPreview() {
    var currentWeightKg by remember { mutableFloatStateOf(70.5f) }
    var currentUnit by remember { mutableStateOf("kg") }

    AppTheme {
        // Style remembered so frequent recompositions (driven by currentWeightKg)
        // don't re-create TextStyle / Style instances.
        val weightStyle = remember {
            WheelPickerStyle(
                textStyle = TextStyle(
                    fontSize = 26.sp,
                    color = Color(0xFF6B7588),
                ),
                selectedTextStyle = TextStyle(
                    fontSize = 28.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF222222),
                ),
                itemHeight = 50.dp,
                visibleItemCount = 5,
                fadeEdges = true,
            )
        }
        val endAlignedStyle = remember(weightStyle) {
            weightStyle.copy(horizontalAlignment = Alignment.CenterEnd)
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .background(
                        color = Color(0xFFF0F1F5),
                        shape = RoundedCornerShape(16.dp),
                    ),
            )

            Row(
                modifier = Modifier.fillMaxWidth(0.8f),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (currentUnit == "lbs") {
                    val totalLbs = (currentWeightKg * 2.20462f).roundToInt().coerceIn(0, 661)
                    NumberWheelPicker(
                        range = 0..661,
                        initialValue = totalLbs,
                        style = weightStyle,
                        onValueChange = { newLbsInt ->
                            currentWeightKg = newLbsInt / 2.20462f
                        },
                    )
                } else {
                    val initialKgInt = currentWeightKg.toInt().coerceIn(0, 300)
                    val initialKgDec =
                        ((currentWeightKg - initialKgInt) * 10f).roundToInt().coerceIn(0, 9)
                    NumberWheelPicker(
                        range = 0..300,
                        initialValue = initialKgInt,
                        style = weightStyle,
                        onValueChange = { newInt ->
                            val currentDec =
                                ((currentWeightKg - currentWeightKg.toInt()) * 10f).roundToInt()
                            currentWeightKg = newInt.toFloat() + (currentDec / 10f)
                        },
                    )

                    Text(
                        text = ".",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF222222),
                        modifier = Modifier.padding(horizontal = 8.dp),
                    )

                    NumberWheelPicker(
                        range = 0..9,
                        initialValue = initialKgDec,
                        style = weightStyle,
                        onValueChange = { newDec ->
                            val currentInt = currentWeightKg.toInt()
                            currentWeightKg = currentInt.toFloat() + (newDec / 10f)
                        },
                    )
                }
            }

            WheelPicker(
                items = listOf("kg", "lbs"),
                initialIndex = 0,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 20.dp),
                style = endAlignedStyle,
                onValueChange = { _, item -> currentUnit = item },
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
fun WheelPickerHeightPreview() {
    var currentHeightCm by remember { mutableFloatStateOf(170.5f) }
    var currentUnit by remember { mutableStateOf("cm") }

    AppTheme {
        val heightStyle = remember {
            WheelPickerStyle(
                textStyle = TextStyle(
                    fontSize = 26.sp,
                    color = Color(0xFF6B7588),
                ),
                selectedTextStyle = TextStyle(
                    fontSize = 28.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF222222),
                ),
                itemHeight = 50.dp,
                visibleItemCount = 5,
                fadeEdges = true,
            )
        }
        val endAlignedStyle = remember(heightStyle) {
            heightStyle.copy(horizontalAlignment = Alignment.CenterEnd)
        }

        // valueFormatter for ft is remembered separately so it's stable across recomps.
        val ftFormatter = remember<(Int) -> String> {
            { totalInches ->
                val feet = totalInches / 12
                val inches = totalInches % 12
                "$feet'${inches.toString().padStart(2, '0')}\""
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .background(
                        color = Color(0xFFF0F1F5),
                        shape = RoundedCornerShape(16.dp),
                    ),
            )

            Row(
                modifier = Modifier.fillMaxWidth(0.8f),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (currentUnit == "ft") {
                    val initialInches = (currentHeightCm / 2.54f).roundToInt().coerceIn(48, 96)
                    NumberWheelPicker(
                        range = 48..96,
                        initialValue = initialInches,
                        style = heightStyle,
                        valueFormatter = ftFormatter,
                        onValueChange = { newInches ->
                            currentHeightCm = newInches * 2.54f
                        },
                    )
                } else {
                    val initialCmInt = currentHeightCm.toInt().coerceIn(0, 300)
                    val initialCmDec =
                        ((currentHeightCm - initialCmInt) * 10f).roundToInt().coerceIn(0, 9)
                    NumberWheelPicker(
                        range = 0..300,
                        initialValue = initialCmInt,
                        style = heightStyle,
                        onValueChange = { newInt ->
                            val currentDec =
                                ((currentHeightCm - currentHeightCm.toInt()) * 10f).roundToInt()
                            currentHeightCm = newInt.toFloat() + (currentDec / 10f)
                        },
                    )

                    Text(
                        text = ".",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF222222),
                        modifier = Modifier.padding(horizontal = 8.dp),
                    )

                    NumberWheelPicker(
                        range = 0..9,
                        initialValue = initialCmDec,
                        style = heightStyle,
                        onValueChange = { newDec ->
                            val currentInt = currentHeightCm.toInt()
                            currentHeightCm = currentInt.toFloat() + (newDec / 10f)
                        },
                    )
                }
            }

            WheelPicker(
                items = listOf("cm", "ft"),
                initialIndex = 0,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 20.dp),
                style = endAlignedStyle,
                onValueChange = { _, item -> currentUnit = item },
            )
        }
    }
}