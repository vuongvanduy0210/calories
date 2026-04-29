package com.example.calories.onboarding.onboardingprogress

sealed interface ProcessOnboardingUserAction {
    data object NextPage : ProcessOnboardingUserAction
    data object PreviousPage : ProcessOnboardingUserAction
    data class SelectOption(val optionId: Int) : ProcessOnboardingUserAction
}