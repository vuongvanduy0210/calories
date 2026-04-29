package com.example.calories.onboarding.onboardingprogress

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import calories.composeapp.generated.resources.Res
import calories.composeapp.generated.resources.ic_back_header_left
import com.example.calories.common.CommonItemOnboarding
import com.example.calories.common.CustomProgressBar
import com.example.calories.common.OnboardingTitleLabel
import com.example.calories.common.PrimaryButton
import com.example.calories.common.bounceClick
import com.example.calories.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun OnboardingProcessScreen(
    modifier: Modifier = Modifier,
    state: ProcessOnboardingUiState,
    onUserAction: (ProcessOnboardingUserAction) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 50.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                modifier = Modifier.bounceClick { onUserAction(ProcessOnboardingUserAction.PreviousPage) },
                painter = painterResource(Res.drawable.ic_back_header_left),
                contentDescription = null
            )
            Spacer(Modifier.width(12.dp))
            CustomProgressBar(
                progress = state.progress,
                modifier = Modifier.weight(1f).height(8.dp),
                progressColor = Color(0xFF0BBC98),
                trackColor = Color(0xFFE9EEF5),
            )
        }

        AnimatedContent(
            targetState = state.currentStepIndex,
            modifier = Modifier.weight(1f),
            transitionSpec = {
                if (targetState > initialState) {
                    slideInHorizontally { it } + fadeIn() togetherWith slideOutHorizontally { -it } + fadeOut()
                } else {
                    slideInHorizontally { -it } + fadeIn() togetherWith slideOutHorizontally { it } + fadeOut()
                }
            }
        ) { index ->
            val step = state.steps[index]
            Column(
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                OnboardingTitleLabel(
                    modifier = Modifier.padding(top = 24.dp),
                    title = stringResource(step.titleRes)
                )

                LazyColumn(
                    modifier = Modifier.padding(top = 30.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    itemsIndexed(step.options, key = { _, item -> item.id }) { idx, item ->
                        CommonItemOnboarding(
                            index = idx,
                            model = item,
                            onClick = {
                                onUserAction(
                                    ProcessOnboardingUserAction.SelectOption(
                                        item.id
                                    )
                                )
                            }
                        )
                    }
                }
            }
        }

        PrimaryButton(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 30.dp),
            contentText = "Next",
            isEnable = state.isNextEnabled,
            onClick = { onUserAction(ProcessOnboardingUserAction.NextPage) }
        )
    }
}

@Preview(name = "Onboarding Process Interactive", showBackground = true)
@Composable
fun OnboardingProcessScreenPreview() {
    AppTheme {
        val viewModel = remember { ProcessOnboardingViewModel() }
        val state by viewModel.uiState.collectAsState()
        Column(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.weight(1f)) {
                OnboardingProcessScreen(
                    state = state,
                    onUserAction = viewModel::handleAction
                )
            }
        }
    }
}
