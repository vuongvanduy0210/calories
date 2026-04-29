package com.example.calories

import androidx.compose.ui.window.ComposeUIViewController
import com.example.calories.di.initKoin

fun MainViewController() = ComposeUIViewController(
    configure = {
        initKoin()
    }
) { App() }
