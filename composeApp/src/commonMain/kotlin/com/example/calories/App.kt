package com.example.calories

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import calories.composeapp.generated.resources.Res
import calories.composeapp.generated.resources.enter_name
import com.example.calories.common.AppActionDialog
import com.example.calories.common.AppOutlinedTextField
import com.example.calories.common.PrimaryButton
import com.example.calories.common.WheelPickerHeightPreview
import com.example.calories.common.WheelPickerWeightPreview
import com.example.calories.onboarding.onboardingprogress.OnboardingProcessScreen
import com.example.calories.onboarding.onboardingprogress.ProcessOnboardingViewModel
import com.example.calories.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

@Composable
@OptIn(ExperimentalMaterial3Api::class)
@Preview
fun App() {
    var isSheetVisible by remember { mutableStateOf(true) }

    AppTheme {
        /*Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Button(onClick = { isSheetVisible = true }) {
                Text("Mở Bottom Sheet")
            }
        }

        if (isSheetVisible) {
            AppBottomSheet(
                title = "Cập nhật thông tin",
                onDismiss = { isSheetVisible = false }
            ) { hideSheet ->
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Lựa chọn 1: Giảm cân",
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Lựa chọn 2: Tăng cơ",
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                PrimaryButton(
                    onClick = {  },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    contentText = "Lưu thay đổi"
                )
            }
        }*/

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