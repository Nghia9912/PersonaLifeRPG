package com.personaliferpg.app.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.personaliferpg.app.di.AppContainer
import com.personaliferpg.app.ui.feature.home.HomeScreen
import com.personaliferpg.app.ui.feature.home.HomeViewModel
import com.personaliferpg.app.ui.feature.onboarding.OnboardingScreen
import com.personaliferpg.app.ui.feature.onboarding.OnboardingViewModel
import com.personaliferpg.app.ui.feature.timeslot.TimeSlotScreen
import com.personaliferpg.app.ui.feature.timeslot.TimeSlotViewModel
import com.personaliferpg.app.ui.theme.P5Colors

private object Routes {
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val TIMESLOT = "timeslot"
}

@Composable
fun PersonaNavGraph(appContainer: AppContainer) {
    var startRoute by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        val done = appContainer.playerRepository.isOnboardingCompleted()
        startRoute = if (done) Routes.HOME else Routes.ONBOARDING
    }

    val resolvedStart = startRoute
    if (resolvedStart == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(P5Colors.Black),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = P5Colors.Red)
        }
        return
    }

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = resolvedStart
    ) {
        composable(Routes.ONBOARDING) {
            val onboardingVm: OnboardingViewModel = viewModel(
                factory = OnboardingViewModel.Factory(
                    playerRepository = appContainer.playerRepository,
                    soundManager = appContainer.soundManager,
                    googleAuthHelper = appContainer.googleAuthHelper
                )
            )
            OnboardingScreen(
                viewModel = onboardingVm,
                soundManager = appContainer.soundManager,
                onCompleted = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.ONBOARDING) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.HOME) {
            val homeVm: HomeViewModel = viewModel(
                factory = HomeViewModel.Factory(
                    playerRepository = appContainer.playerRepository,
                    soundManager = appContainer.soundManager
                )
            )
            HomeScreen(
                viewModel = homeVm,
                soundManager = appContainer.soundManager,
                onOpenTimeSlots = {
                    navController.navigate(Routes.TIMESLOT)
                },
                onRestartOnboarding = {
                    navController.navigate(Routes.ONBOARDING) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.TIMESLOT) {
            val timeSlotVm: TimeSlotViewModel = viewModel(
                factory = TimeSlotViewModel.Factory(
                    repository = appContainer.playerRepository,
                    soundManager = appContainer.soundManager
                )
            )
            TimeSlotScreen(
                viewModel = timeSlotVm,
                soundManager = appContainer.soundManager,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
