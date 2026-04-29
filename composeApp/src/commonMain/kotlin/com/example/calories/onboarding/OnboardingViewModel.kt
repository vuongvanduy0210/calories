package com.example.calories.onboarding

import androidx.lifecycle.ViewModel
import calories.composeapp.generated.resources.Res
import calories.composeapp.generated.resources.app_store_search
import calories.composeapp.generated.resources.friends_family
import calories.composeapp.generated.resources.from_influencer
import calories.composeapp.generated.resources.ic_app_store
import calories.composeapp.generated.resources.ic_friends_family
import calories.composeapp.generated.resources.ic_influencer
import calories.composeapp.generated.resources.ic_instagram
import calories.composeapp.generated.resources.ic_tiktok
import calories.composeapp.generated.resources.ic_youtube
import calories.composeapp.generated.resources.instagram
import calories.composeapp.generated.resources.tiktok
import calories.composeapp.generated.resources.youtube
import com.example.calories.model.OnboardingCommonModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update

class OnboardingViewModel : ViewModel() {

    private val _uiState: MutableStateFlow<OnboardingUiState> = MutableStateFlow(OnboardingUiState())
    val uiState = _uiState.asStateFlow()
    val uiStateValue
        get() = uiState.value

    private val _effect: Channel<OnboardingEffect> = Channel(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        fakeListOnboardingItem()
    }

    fun handleAction(action: OnboardingUserAction) {
        when (action) {
            OnboardingUserAction.NextPage -> {
                if (uiStateValue.currentProcess < uiStateValue.totalProcessPage) {
                    updateUiState { copy(currentProcess = currentProcess + 1) }
                }
                if (uiStateValue.currentPageOnboardingFirst < uiStateValue.totalPage - 1) {
                    updateUiState { copy(currentPageOnboardingFirst = currentPageOnboardingFirst + 1) }
                }
            }
            OnboardingUserAction.PreviousPage -> {
                if (uiStateValue.currentProcess > 0) {
                    updateUiState { copy(currentProcess = currentProcess - 1) }
                }
                if (uiStateValue.currentPageOnboardingFirst > 0) {
                    updateUiState { copy(currentPageOnboardingFirst = currentPageOnboardingFirst - 1) }
                }
            }
            is OnboardingUserAction.ToggleSourceSelection -> {
                val updatedList = uiStateValue.listSourceFound.map { item ->
                    if (item.id == action.id) {
                        item.copy(isSelected = !item.isSelected)
                    } else item
                }
                updateUiState { copy(listSourceFound = updatedList) }
            }
        }
    }

    fun fakeListOnboardingItem() {
        val fakeData = listOf(
            OnboardingCommonModel(
                id = 1,
                imageResIcon = Res.drawable.ic_influencer,
                titleRes = Res.string.from_influencer,
                isSelected = true
            ),
            OnboardingCommonModel(
                id = 2,
                imageResIcon = Res.drawable.ic_instagram,
                titleRes = Res.string.instagram
            ),
            OnboardingCommonModel(
                id = 3,
                imageResIcon = Res.drawable.ic_tiktok,
                titleRes = Res.string.tiktok
            ),
            OnboardingCommonModel(
                id = 4,
                imageResIcon = Res.drawable.ic_youtube,
                titleRes = Res.string.youtube
            ),
            OnboardingCommonModel(
                id = 5,
                imageResIcon = Res.drawable.ic_app_store,
                titleRes = Res.string.app_store_search
            ),
            OnboardingCommonModel(
                id = 6,
                imageResIcon = Res.drawable.ic_friends_family,
                titleRes = Res.string.friends_family
            )
        )
        updateUiState { copy(listSourceFound = fakeData) }
    }

    fun updateUiState(reduce: OnboardingUiState.() -> OnboardingUiState) {
        _uiState.update { it.reduce() }
    }

    fun sendEffect(builder: () -> OnboardingEffect) {
        _effect.trySend(builder())
    }
}
