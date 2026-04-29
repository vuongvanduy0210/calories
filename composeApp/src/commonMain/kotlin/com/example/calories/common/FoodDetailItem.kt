package com.example.calories.common

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import calories.composeapp.generated.resources.Res
import calories.composeapp.generated.resources.calories_per_100g
import calories.composeapp.generated.resources.ic_add_food
import calories.composeapp.generated.resources.ic_food_selected
import calories.composeapp.generated.resources.ic_macro_carb
import calories.composeapp.generated.resources.ic_macro_fat
import calories.composeapp.generated.resources.ic_macro_protein
import calories.composeapp.generated.resources.ic_remove_food
import com.example.calories.theme.AppTheme
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * A detailed item component displaying food information, including an image, name, calories,
 * macronutrients, and an action button (e.g., ic_food_selected, Remove, or Checked).
 *
 * @param modifier The modifier to be applied to the row layout.
 * @param imageRes The drawable resource for the food image.
 * @param name The name of the food item.
 * @param calories The calorie count per 100g.
 * @param actionType The current state/type of the action button.
 * @param onClickAction The callback invoked when the action button is clicked, passing the action type.
 */
@Composable
fun FoodDetailItem(
    modifier: Modifier = Modifier,
    imageRes: DrawableResource,
    name: String,
    calories: Long,
    actionType: FoodDetailAction,
    onClickAction: (FoodDetailAction) -> Unit
) {
    Row(
        modifier = modifier
            .background(color = Color(0xFFFFFFFF), shape = RoundedCornerShape(20.dp))
            .border(width = 1.dp, color =  Color(0xFFF2F2F5), shape = RoundedCornerShape(20.dp))
            .padding(vertical = 12.dp, horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            modifier = Modifier.size(44.dp),
            painter = painterResource(imageRes),
            contentDescription = "detail_food_image"
        )
        Spacer(Modifier.width(12.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = name,
                style = AppTheme.typography.body14Semibold.copy(
                    color = Color(0xFF3A3A3C),
                    fontSize = 16.sp
                ),
                overflow = TextOverflow.Ellipsis,
                maxLines = 1
            )
            Text(
                text = stringResource(Res.string.calories_per_100g, "$calories kcal"),
                style = AppTheme.typography.caption12Regular.copy(
                    color = Color(0xFF8F90A6)
                ),
                overflow = TextOverflow.Ellipsis,
                maxLines = 1
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                DetailMarcoFood(
                    modifier = Modifier.weight(1f),
                    iconRes = Res.drawable.ic_macro_protein,
                    detailDescription = "P: 35g"
                )
                DetailMarcoFood(
                    modifier = Modifier.weight(1f),
                    iconRes = Res.drawable.ic_macro_carb,
                    detailDescription = "C: 35g"
                )
                DetailMarcoFood(
                    modifier = Modifier.weight(1f),
                    iconRes = Res.drawable.ic_macro_fat,
                    detailDescription = "F: 35g"
                )
            }
        }
        Spacer(Modifier.width(14.dp))
        Image(
            modifier = Modifier.size(28.dp).bounceClick(
                onClick = {
                    onClickAction(actionType)
                }
            ),
            painter = painterResource(
                when (actionType) {
                    FoodDetailAction.ADD -> Res.drawable.ic_add_food
                    FoodDetailAction.CHECKED -> Res.drawable.ic_food_selected
                    FoodDetailAction.REMOVE -> Res.drawable.ic_remove_food
                }
            ),
            contentDescription = null
        )
    }
}

/**
 * A tiny row component that shows a macronutrient icon and its description (e.g., "P: 35g").
 *
 * @param modifier The modifier to be applied to the layout.
 * @param iconRes The drawable resource for the macronutrient icon.
 * @param detailDescription The text description of the macronutrient amount.
 */
@Composable
fun DetailMarcoFood(
    modifier: Modifier = Modifier,
    iconRes: DrawableResource,
    detailDescription: String
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Image(
            modifier = Modifier.size(16.dp),
            painter = painterResource(iconRes),
            contentDescription = "detail_macro_food_image"
        )
        Text(
            modifier = Modifier,
            text = detailDescription,
            style = AppTheme.typography.caption12Regular.copy(color = Color(0xFF8F90A6)),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Represents the possible action states for a food item.
 */
enum class FoodDetailAction {
    ADD, CHECKED, REMOVE
}

@Preview(showBackground = true, backgroundColor = 0xFFEEF0F4)
@Composable
private fun FoodDetailItemPreview() {
    AppTheme {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FoodDetailItem(
                modifier = Modifier.fillMaxWidth(),
                imageRes = Res.drawable.ic_macro_protein,
                name = "Grilled Chicken Breast",
                calories = 165,
                actionType = FoodDetailAction.ADD,
                onClickAction = {}
            )
            FoodDetailItem(
                modifier = Modifier.fillMaxWidth(),
                imageRes = Res.drawable.ic_macro_protein,
                name = "Avocado Toast",
                calories = 250,
                actionType = FoodDetailAction.CHECKED,
                onClickAction = {}
            )
            FoodDetailItem(
                modifier = Modifier.fillMaxWidth(),
                imageRes = Res.drawable.ic_macro_protein,
                name = "Boiled Egg",
                calories = 155,
                actionType = FoodDetailAction.REMOVE,
                onClickAction = {}
            )
        }
    }
}