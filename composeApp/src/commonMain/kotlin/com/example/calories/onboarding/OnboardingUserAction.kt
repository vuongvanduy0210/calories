package com.example.calories.onboarding

sealed interface OnboardingUserAction {
    data object NextPage : OnboardingUserAction
    data object PreviousPage : OnboardingUserAction
    data class ToggleSourceSelection(val id: Int) : OnboardingUserAction
}