package com.personaliferpg.app.ui.navigation

import android.net.Uri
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
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.personaliferpg.app.di.AppContainer
import com.personaliferpg.app.ui.feature.home.HomeScreen
import com.personaliferpg.app.ui.feature.home.HomeViewModel
import com.personaliferpg.app.ui.feature.mementos.MementosScreen
import com.personaliferpg.app.ui.feature.palace.PalaceScreen
import com.personaliferpg.app.ui.feature.palace.PalaceViewModel
import com.personaliferpg.app.ui.feature.onboarding.OnboardingScreen
import com.personaliferpg.app.ui.feature.onboarding.OnboardingViewModel
import com.personaliferpg.app.ui.feature.timeslot.TimeSlotScreen
import com.personaliferpg.app.ui.feature.timeslot.TimeSlotViewModel
import com.personaliferpg.app.ui.theme.P5Colors

private object Routes {
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val TIMESLOT = "timeslot?dailyMode={dailyMode}"
    const val TIMESLOT_FOR_MEMENTO = "timeslot/{activityId}?dailyMode={dailyMode}"
    const val MEMENTOS = "mementos?dailyMode={dailyMode}"
    const val PALACE = "palace"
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
                onOpenTimeSlots = { dailyMode ->
                    navController.navigate("timeslot?dailyMode=${dailyMode.name}")
                },
                onOpenMementos = { dailyMode ->
                    navController.navigate("mementos?dailyMode=${dailyMode.name}")
                },
                onScheduleMemento = { activityId, dailyMode ->
                    navController.navigate("timeslot/${Uri.encode(activityId)}?dailyMode=${dailyMode.name}")
                },
                onOpenPalaces = {
                    navController.navigate(Routes.PALACE)
                },
                onRestartOnboarding = {
                    navController.navigate(Routes.ONBOARDING) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Routes.TIMESLOT,
            arguments = listOf(navArgument("dailyMode") {
                type = NavType.StringType
                defaultValue = "NORMAL"
            })
        ) { backStackEntry ->
            val timeSlotVm: TimeSlotViewModel = viewModel(
                factory = TimeSlotViewModel.Factory(
                    repository = appContainer.playerRepository,
                    soundManager = appContainer.soundManager
                )
            )
            TimeSlotScreen(
                viewModel = timeSlotVm,
                soundManager = appContainer.soundManager,
                onBack = { navController.popBackStack() },
                dailyMode = backStackEntry.arguments?.getString("dailyMode")
            )
        }

        composable(
            route = Routes.TIMESLOT_FOR_MEMENTO,
            arguments = listOf(
                navArgument("activityId") { type = NavType.StringType },
                navArgument("dailyMode") {
                    type = NavType.StringType
                    defaultValue = "NORMAL"
                }
            )
        ) { backStackEntry ->
            val timeSlotVm: TimeSlotViewModel = viewModel(
                factory = TimeSlotViewModel.Factory(
                    repository = appContainer.playerRepository,
                    soundManager = appContainer.soundManager
                )
            )
            TimeSlotScreen(
                viewModel = timeSlotVm,
                soundManager = appContainer.soundManager,
                onBack = { navController.popBackStack() },
                mementoId = backStackEntry.arguments?.getString("activityId"),
                dailyMode = backStackEntry.arguments?.getString("dailyMode")
            )
        }

        composable(
            route = Routes.MEMENTOS,
            arguments = listOf(navArgument("dailyMode") {
                type = NavType.StringType
                defaultValue = "NORMAL"
            })
        ) { backStackEntry ->
            val dailyMode = backStackEntry.arguments?.getString("dailyMode") ?: "NORMAL"
            MementosScreen(
                onSchedule = { activityId ->
                    navController.navigate("timeslot/${Uri.encode(activityId)}?dailyMode=$dailyMode")
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.PALACE) {
            val palaceVm: PalaceViewModel = viewModel(
                factory = PalaceViewModel.Factory(
                    repository = appContainer.playerRepository,
                    soundManager = appContainer.soundManager
                )
            )
            PalaceScreen(
                viewModel = palaceVm,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
