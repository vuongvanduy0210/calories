package com.example.calories.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import calories.composeapp.generated.resources.Res
import calories.composeapp.generated.resources.ic_back_header_left
import calories.composeapp.generated.resources.img_onboarding_pro1
import calories.composeapp.generated.resources.next
import calories.composeapp.generated.resources.onboarding1_description
import calories.composeapp.generated.resources.onboarding2_description
import calories.composeapp.generated.resources.onboarding3_description
import calories.composeapp.generated.resources.stay_properly_hydrated
import calories.composeapp.generated.resources.track_calories
import calories.composeapp.generated.resources.visualize_your_success
import com.example.calories.common.DotIndicator
import com.example.calories.common.PrimaryButton
import com.example.calories.common.bounceClick
import com.example.calories.common.getHighlightedText
import com.example.calories.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun OnboardingIndicatorScreen(
    modifier: Modifier = Modifier,
    state: OnboardingUiState,
    onUserAction: (OnboardingUserAction) -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(color = AppTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 20.dp)
    ) {
        Image(
            modifier = Modifier.bounceClick {
                onUserAction(OnboardingUserAction.PreviousPage)
            },
            painter = painterResource(Res.drawable.ic_back_header_left),
            contentDescription = "back_left"
        )

        AnimatedContent(
            modifier = Modifier.weight(1f),
            targetState = state.currentPageOnboardingFirst,
            transitionSpec = {
                if (targetState > initialState) {
                    slideInHorizontally { width -> width } + fadeIn() togetherWith
                            slideOutHorizontally { width -> -width } + fadeOut()
                } else {
                    slideInHorizontally { width -> -width } + fadeIn() togetherWith
                            slideOutHorizontally { width -> width } + fadeOut()
                }
            },
            label = "OnboardingPageTransition"
        ) { pagePosition ->
            Column(modifier = Modifier.fillMaxSize()) {
                Spacer(Modifier.height(28.dp))
                Image(
                    modifier = Modifier.aspectRatio(375f / 328f),
                    painter = painterResource(
                        when (pagePosition) {
                            0 -> Res.drawable.img_onboarding_pro1
                            1 -> Res.drawable.img_onboarding_pro1
                            2 -> Res.drawable.img_onboarding_pro1
                            else -> Res.drawable.img_onboarding_pro1
                        }
                    ),
                    contentDescription = "img"
                )
                Spacer(Modifier.weight(1f))
                Text(
                    modifier = Modifier,
                    text = getHighlightedText(
                        fullText = stringResource(
                            when (pagePosition) {
                                0 -> Res.string.track_calories
                                1 -> Res.string.stay_properly_hydrated
                                2 -> Res.string.visualize_your_success
                                else -> Res.string.track_calories
                            }
                        ),
                        highlightStyle = AppTheme.typography.body14Bold.copy(
                            color = Color(0xFF0BBC98),
                            fontSize = 36.sp
                        ),
                        normalStyle = AppTheme.typography.body14Bold.copy(
                            color = AppTheme.colorScheme.buttonBackground,
                            fontSize = 36.sp,
                            lineHeight = 44.sp
                        )
                    )
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(
                        when (pagePosition) {
                            0 -> Res.string.onboarding1_description
                            1 -> Res.string.onboarding2_description
                            2 -> Res.string.onboarding3_description
                            else -> Res.string.onboarding1_description
                        }
                    ),
                    style = AppTheme.typography.body14Regular.copy(
                        fontSize = 16.sp,
                        color = Color(0xFF6B7588)
                    )
                )
            }
        }

        Spacer(Modifier.height(40.dp))
        DotIndicator(
            modifier = Modifier.align(Alignment.CenterHorizontally),
            totalDots = state.totalPage,
            selectedIndex = state.currentPageOnboardingFirst,
        )
        Spacer(Modifier.height(24.dp))
        PrimaryButton(
            modifier = Modifier.fillMaxWidth(),
            contentText = stringResource(Res.string.next),
            onClick = {
                onUserAction(OnboardingUserAction.NextPage)
            }
        )
    }
}

@Composable
@Preview
fun TrackCaloriesHeader() {
    val viewModel: OnboardingViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    AppTheme {
        OnboardingIndicatorScreen(
            state = uiState,
            onUserAction = viewModel::handleAction
        )
    }
}