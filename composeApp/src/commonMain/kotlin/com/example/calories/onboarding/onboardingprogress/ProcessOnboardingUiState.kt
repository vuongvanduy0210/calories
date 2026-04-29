package com.example.calories.onboarding.onboardingprogress

import androidx.compose.runtime.Stable
import com.example.calories.model.OnboardingCommonModel
import org.jetbrains.compose.resources.StringResource

data class ProcessStep(
    val id: String,
    val titleRes: StringResource,
    val options: List<OnboardingCommonModel>
)

@Stable
data class ProcessOnboardingUiState(
    val steps: List<ProcessStep> = emptyList(),
    val currentStepIndex: Int = 0,
    val isNextEnabled: Boolean = false
) {
    val currentStep: ProcessStep? get() = steps.getOrNull(currentStepIndex)
    val totalSteps: Int get() = steps.size
    val progress: Float get() = if (totalSteps > 0) (currentStepIndex + 1).toFloat() / totalSteps else 0f
}