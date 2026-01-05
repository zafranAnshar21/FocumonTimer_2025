package com.example.focumontimer.presentation.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.focumontimer.presentation.auth.login.LoginScreen
import com.example.focumontimer.presentation.auth.register.RegisterScreen
import com.example.focumontimer.presentation.home.FocusMode
import com.example.focumontimer.presentation.home.HomeScreen
import com.example.focumontimer.presentation.home.HomeViewModel
import com.example.focumontimer.presentation.permission.PermissionScreen
import com.example.focumontimer.presentation.progress.ProgressScreen
import com.example.focumontimer.presentation.settings.SettingsScreen
import com.example.focumontimer.presentation.timer.active.ActiveTimerScreen
import com.example.focumontimer.presentation.timer.active.ActiveTimerViewModel
import com.example.focumontimer.presentation.timer.customize.CustomizeTimerScreen
import com.example.focumontimer.presentation.timer.customize.CustomizeTimerViewModel
import com.example.focumontimer.presentation.timer.failed.FailedScreen
import com.example.focumontimer.presentation.timer.focus.FocusTimerScreen
import com.example.focumontimer.presentation.timer.focus.FocusTimerViewModel
import com.example.focumontimer.presentation.timer.success.SuccessScreen
import com.example.focumontimer.utils.PermissionHelper



@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String = Screen.Login.route
) {
    val homeViewModel: HomeViewModel = viewModel()
    val focusTimerViewModel: FocusTimerViewModel = viewModel()
    val customizeTimerViewModel: CustomizeTimerViewModel = viewModel()
    val activeTimerViewModel: ActiveTimerViewModel = viewModel()

    NavHost(navController = navController, startDestination = startDestination) {

        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onRegisterClick = { navController.navigate(Screen.Register.route) }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onLoginClick = { navController.popBackStack() }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                viewModel = homeViewModel,
                onGetStarted = {
                    val selectedMode = homeViewModel.state.value.selectedMode
                    navController.navigate(Screen.FocusTimer.createRoute(selectedMode))
                },
                onNavigateToProgress = { navController.navigate(Screen.Progress.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) }
            )
        }

        composable(
            route = Screen.FocusTimer.route,
            arguments = listOf(navArgument("focusMode") { type = NavType.StringType; defaultValue = FocusMode.STRICT.name })
        ) { backStackEntry ->
            val context = LocalContext.current
            val focusModeString = backStackEntry.arguments?.getString("focusMode") ?: FocusMode.STRICT.name
            val focusMode = try { FocusMode.valueOf(focusModeString) } catch (e: Exception) { FocusMode.STRICT }

            FocusTimerScreen(
                focusMode = focusMode,
                viewModel = focusTimerViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToHome = { navController.navigate(Screen.Home.route) },
                onCustomizeTimer = { navController.navigate(Screen.CustomizeTimer.route) },
                onStartTimer = {
                    val blockedPackages = focusTimerViewModel.getBlockedPackages()
                    val durationSeconds = focusTimerViewModel.getFocusDurationSeconds()
                    val tag = focusTimerViewModel.getSelectedTag()

                    // Clear previous result state sebelum start timer baru
                    activeTimerViewModel.clearResultState()
                    activeTimerViewModel.setSessionTag(tag)

                    if (PermissionHelper.hasAllRequiredPermissions(context)) {
                        navController.navigate(Screen.ActiveTimer.createRoute(blockedPackages, durationSeconds, tag))
                    } else {
                        navController.navigate(Screen.Permission.createRoute(blockedPackages))
                    }
                },
                onNavigateToProgress = { navController.navigate(Screen.Progress.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) }
            )
        }

        composable(Screen.CustomizeTimer.route) {
            CustomizeTimerScreen(
                viewModel = customizeTimerViewModel,
                onNavigateBack = { navController.popBackStack() },
                onSavePreset = { durationSeconds ->
                    focusTimerViewModel.setFocusDurationSeconds(durationSeconds)
                    focusTimerViewModel.setSelectedTag(customizeTimerViewModel.getSelectedTagName())
                    navController.popBackStack()
                },
                onNavigateToProgress = { navController.navigate(Screen.Progress.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                onNavigateToFocusTimer = {
                    val selectedMode = homeViewModel.state.value.selectedMode
                    navController.navigate(Screen.FocusTimer.createRoute(selectedMode))
                },
                onNavigateToHome = { navController.navigate(Screen.Home.route) }
            )
        }

        composable(
            route = Screen.Permission.route,
            arguments = listOf(navArgument("blockedPackages") { type = NavType.StringType; defaultValue = "" })
        ) { backStackEntry ->
            val blockedPackagesString = backStackEntry.arguments?.getString("blockedPackages") ?: ""
            val blockedPackages = if (blockedPackagesString.isNotEmpty()) Uri.decode(blockedPackagesString).split(",") else emptyList()
            val durationSeconds = focusTimerViewModel.getFocusDurationSeconds()
            val tag = focusTimerViewModel.getSelectedTag()

            PermissionScreen(
                onNavigateBack = { navController.popBackStack() },
                onAllPermissionsGranted = {
                    // Clear previous result state sebelum start timer baru
                    activeTimerViewModel.clearResultState()
                    activeTimerViewModel.setSessionTag(tag)

                    navController.navigate(Screen.ActiveTimer.createRoute(blockedPackages, durationSeconds, tag)) {
                        popUpTo(Screen.Permission.route) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Screen.ActiveTimer.route,
            arguments = listOf(
                navArgument("blockedPackages") { type = NavType.StringType; defaultValue = "" },
                navArgument("durationSeconds") { type = NavType.IntType; defaultValue = 25 * 60 },
                navArgument("tag") { type = NavType.StringType; defaultValue = "Work" }
            )
        ) { backStackEntry ->
            val blockedPackagesString = backStackEntry.arguments?.getString("blockedPackages") ?: ""
            val blockedPackages = if (blockedPackagesString.isNotEmpty()) Uri.decode(blockedPackagesString).split(",") else emptyList()
            val durationSeconds = backStackEntry.arguments?.getInt("durationSeconds") ?: (25 * 60)
            val tag = Uri.decode(backStackEntry.arguments?.getString("tag") ?: "Work")

            // Clear result state saat masuk ke ActiveTimer
            LaunchedEffect(Unit) {
                activeTimerViewModel.clearResultState()
            }

            ActiveTimerScreen(
                blockedPackages = blockedPackages,
                initialDurationSeconds = durationSeconds,
                sessionTag = tag,
                viewModel = activeTimerViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToHome = { navController.navigate(Screen.Home.route) },
                onNavigateToProgress = { navController.navigate(Screen.Progress.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                onNavigateToFocusTimer = {
                    val selectedMode = homeViewModel.state.value.selectedMode
                    navController.navigate(Screen.FocusTimer.createRoute(selectedMode)) {
                        popUpTo(Screen.FocusTimer.route) { inclusive = true }
                    }
                },
                onTimerComplete = { pointsEarned, didLevelUp ->
                    navController.navigate(Screen.Success.createRoute(pointsEarned, didLevelUp)) {
                        popUpTo(Screen.ActiveTimer.route) { inclusive = true }
                    }
                },
                onCancelSession = { pointsLost ->
                    navController.navigate(Screen.Failed.createRoute(pointsLost)) {
                        popUpTo(Screen.ActiveTimer.route) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Screen.Failed.route,
            arguments = listOf(navArgument("pointsLost") { type = NavType.IntType; defaultValue = 3 })
        ) { backStackEntry ->
            val pointsLost = backStackEntry.arguments?.getInt("pointsLost") ?: 3
            FailedScreen(
                pointsLost = pointsLost,
                onBackToHome = {
                    // Clear state dan navigate ke Home
                    activeTimerViewModel.clearResultState()
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                },
                onRestartSession = {
                    val blockedPackages = focusTimerViewModel.getBlockedPackages()
                    val durationSeconds = focusTimerViewModel.getFocusDurationSeconds()
                    val tag = focusTimerViewModel.getSelectedTag()

                    // Clear state sebelum restart
                    activeTimerViewModel.clearResultState()
                    activeTimerViewModel.setSessionTag(tag)

                    navController.navigate(Screen.ActiveTimer.createRoute(blockedPackages, durationSeconds, tag)) {
                        popUpTo(Screen.Failed.route) { inclusive = true }
                    }
                },
                onNavigateToHome = {
                    activeTimerViewModel.clearResultState()
                    navController.navigate(Screen.Home.route)
                },
                onNavigateToProgress = { navController.navigate(Screen.Progress.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                onNavigateToFocusTimer = {
                    activeTimerViewModel.clearResultState()
                    val selectedMode = homeViewModel.state.value.selectedMode
                    navController.navigate(Screen.FocusTimer.createRoute(selectedMode))
                }
            )
        }

        composable(
            route = Screen.Success.route,
            arguments = listOf(
                navArgument("pointsEarned") { type = NavType.IntType; defaultValue = 0 },
                navArgument("didLevelUp") { type = NavType.BoolType; defaultValue = false }
            )
        ) { backStackEntry ->
            val pointsEarned = backStackEntry.arguments?.getInt("pointsEarned") ?: 0
            val didLevelUp = backStackEntry.arguments?.getBoolean("didLevelUp") ?: false
            SuccessScreen(
                pointsEarned = pointsEarned,
                didLevelUp = didLevelUp,
                onContinue = {
                    // Clear state dan navigate ke FocusTimer
                    activeTimerViewModel.clearResultState()
                    val selectedMode = homeViewModel.state.value.selectedMode
                    navController.navigate(Screen.FocusTimer.createRoute(selectedMode)) {
                        popUpTo(Screen.Home.route)
                    }
                },
                onStartAnotherSession = {
                    val blockedPackages = focusTimerViewModel.getBlockedPackages()
                    val durationSeconds = focusTimerViewModel.getFocusDurationSeconds()
                    val tag = focusTimerViewModel.getSelectedTag()

                    // Clear state sebelum start lagi
                    activeTimerViewModel.clearResultState()
                    activeTimerViewModel.setSessionTag(tag)

                    navController.navigate(Screen.ActiveTimer.createRoute(blockedPackages, durationSeconds, tag)) {
                        popUpTo(Screen.Success.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Progress.route) {
            ProgressScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToHome = { navController.navigate(Screen.Home.route) },
                onNavigateToFocusTimer = {
                    val selectedMode = homeViewModel.state.value.selectedMode
                    navController.navigate(Screen.FocusTimer.createRoute(selectedMode))
                },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToHome = { navController.navigate(Screen.Home.route) },
                onNavigateToFocusTimer = {
                    val selectedMode = homeViewModel.state.value.selectedMode
                    navController.navigate(Screen.FocusTimer.createRoute(selectedMode))
                },
                onNavigateToProgress = { navController.navigate(Screen.Progress.route) },
                onLogout = {
                    navController.navigate(Screen.Login.route) { popUpTo(0) { inclusive = true } }
                }
            )
        }
    }
}