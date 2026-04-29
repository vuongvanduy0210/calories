package com.example.calories.di

import com.example.calories.onboarding.OnboardingViewModel
import com.example.calories.onboarding.onboardingprogress.ProcessOnboardingViewModel
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module
import org.koin.mp.KoinPlatformTools

/**
 * Shared Koin module containing all ViewModel definitions.
 *
 * Usage:
 * ```kotlin
 * val myModule = module {
 *     viewModelOf(::MyViewModel)
 * }
 * ```
 *
 * Add new ViewModels here as the app grows.
 */
val appModule = module {
     viewModelOf(::OnboardingViewModel)
     viewModelOf(::ProcessOnboardingViewModel)
}

/**
 * Aggregates all shared modules for Koin initialization.
 * Platform-specific modules can be appended via [initKoin].
 */
val sharedModules: List<Module> = listOf(
    appModule,
)

/**
 * Initializes Koin for all platforms.
 * @param config Optional platform-specific configuration.
 */
fun initKoin(config: KoinAppDeclaration? = null) {
    if (KoinPlatformTools.defaultContext().getOrNull() == null) {
        startKoin {
            config?.invoke(this)
            modules(sharedModules)
        }
    }
}
