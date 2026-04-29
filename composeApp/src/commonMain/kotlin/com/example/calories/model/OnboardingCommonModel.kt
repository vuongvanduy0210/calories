package com.example.calories.model

import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

data class OnboardingCommonModel(
    val id: Int,
    val imageResIcon: DrawableResource,
    val titleRes: StringResource,
    val isSelected: Boolean = false
)
