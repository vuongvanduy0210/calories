package com.example.calories.onboarding

import com.example.calories.model.OnboardingCommonModel

data class OnboardingUiState(
    val currentPageOnboardingFirst: Int = 0,
    val totalPage: Int = 3,
    val totalProcessPage: Int = 25,
    val currentProcess: Int = 0,
    val listSourceFound: List<OnboardingCommonModel> = emptyList(),
    val isEnableActionButton: Boolean = false
)