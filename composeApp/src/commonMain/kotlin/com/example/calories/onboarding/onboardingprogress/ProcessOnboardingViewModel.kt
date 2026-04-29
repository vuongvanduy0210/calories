package com.example.calories.onboarding.onboardingprogress

import androidx.lifecycle.ViewModel
import calories.composeapp.generated.resources.Res
import calories.composeapp.generated.resources.app_store_search
import calories.composeapp.generated.resources.friends_family
import calories.composeapp.generated.resources.from_influencer
import calories.composeapp.generated.resources.goal_build_muscle
import calories.composeapp.generated.resources.goal_eat_healthier
import calories.composeapp.generated.resources.goal_gain_weight
import calories.composeapp.generated.resources.goal_lose_weight
import calories.composeapp.generated.resources.goal_something_else
import calories.composeapp.generated.resources.ic_app_store
import calories.composeapp.generated.resources.ic_friends_family
import calories.composeapp.generated.resources.ic_goal_build_muscle
import calories.composeapp.generated.resources.ic_goal_eat_healthier
import calories.composeapp.generated.resources.ic_goal_gain_weight
import calories.composeapp.generated.resources.ic_goal_lose_weight
import calories.composeapp.generated.resources.ic_goal_something_else
import calories.composeapp.generated.resources.ic_influencer
import calories.composeapp.generated.resources.ic_instagram
import calories.composeapp.generated.resources.ic_tiktok
import calories.composeapp.generated.resources.ic_youtube
import calories.composeapp.generated.resources.instagram
import calories.composeapp.generated.resources.step_goal_title
import calories.composeapp.generated.resources.step_source_title
import calories.composeapp.generated.resources.tiktok
import calories.composeapp.generated.resources.youtube
import com.example.calories.model.OnboardingCommonModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class ProcessOnboardingViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ProcessOnboardingUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadSteps()
    }

    fun handleAction(action: ProcessOnboardingUserAction) {
        when (action) {
            is ProcessOnboardingUserAction.NextPage -> {
                if (_uiState.value.currentStepIndex < _uiState.value.totalSteps - 1) {
                    _uiState.update { it.copy(currentStepIndex = it.currentStepIndex + 1) }
                }
            }

            is ProcessOnboardingUserAction.PreviousPage -> {
                if (_uiState.value.currentStepIndex > 0) {
                    _uiState.update { it.copy(currentStepIndex = it.currentStepIndex - 1) }
                }
            }

            is ProcessOnboardingUserAction.SelectOption -> {
                updateOptionSelection(action.optionId)
            }
        }
    }

    private fun updateOptionSelection(optionId: Int) {
        _uiState.update { state ->
            val updatedSteps = state.steps.mapIndexed { index, step ->
                if (index == state.currentStepIndex) {
                    val newOptions = step.options.map { it.copy(isSelected = it.id == optionId) }
                    step.copy(options = newOptions)
                } else step
            }
            state.copy(steps = updatedSteps, isNextEnabled = true)
        }
    }

    private fun loadSteps() {
        val allSteps = listOf(
            ProcessStep(
                id = "source",
                titleRes = Res.string.step_source_title,
                options = listOf(
                    OnboardingCommonModel(
                        1,
                        Res.drawable.ic_influencer,
                        Res.string.from_influencer
                    ),
                    OnboardingCommonModel(
                        2,
                        Res.drawable.ic_instagram,
                        Res.string.instagram
                    ),
                    OnboardingCommonModel(
                        3,
                        Res.drawable.ic_tiktok,
                        Res.string.tiktok
                    ),
                    OnboardingCommonModel(
                        4,
                        Res.drawable.ic_youtube,
                        Res.string.youtube
                    ),
                    OnboardingCommonModel(
                        5,
                        Res.drawable.ic_app_store,
                        Res.string.app_store_search
                    ),
                    OnboardingCommonModel(
                        6,
                        Res.drawable.ic_friends_family,
                        Res.string.friends_family
                    )
                )
            ),
            ProcessStep(
                id = "goal",
                titleRes = Res.string.step_goal_title,
                options = listOf(
                    OnboardingCommonModel(
                        10,
                        Res.drawable.ic_goal_lose_weight,
                        Res.string.goal_lose_weight
                    ),
                    OnboardingCommonModel(
                        11,
                        Res.drawable.ic_goal_eat_healthier,
                        Res.string.goal_eat_healthier
                    ),
                    OnboardingCommonModel(
                        12,
                        Res.drawable.ic_goal_gain_weight,
                        Res.string.goal_gain_weight
                    ),
                    OnboardingCommonModel(
                        13,
                        Res.drawable.ic_goal_build_muscle,
                        Res.string.goal_build_muscle
                    ),
                    OnboardingCommonModel(
                        14,
                        Res.drawable.ic_goal_something_else,
                        Res.string.goal_something_else
                    )
                )
            ),
        )
        _uiState.update { it.copy(steps = allSteps) }
    }
}