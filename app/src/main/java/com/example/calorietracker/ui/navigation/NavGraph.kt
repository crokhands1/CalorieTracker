package com.example.calorietracker.ui.navigation

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.calorietracker.CalorieTrackerApp
import com.example.calorietracker.ui.MainScreen
import com.example.calorietracker.ui.onboarding.ProfileSetupScreen
import com.example.calorietracker.viewmodel.OnboardingViewModel
import kotlinx.coroutines.launch

@Composable
fun NavGraph(navController: NavHostController) {
    val context = LocalContext.current
    val app = context.applicationContext as CalorieTrackerApp
    val scope = rememberCoroutineScope()

    var startDestination by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        val hasProfile = app.repository.getProfile() != null
        startDestination = if (hasProfile) "main" else "onboarding"
    }

    if (startDestination == null) return

    NavHost(navController = navController, startDestination = startDestination!!) {
        composable("onboarding") {
            val vm = remember { OnboardingViewModel(app) }
            ProfileSetupScreen(
                viewModel = vm,
                onFinish = {
                    scope.launch {
                        navController.navigate("main") {
                            popUpTo("onboarding") { inclusive = true }
                        }
                    }
                }
            )
        }
        composable("main") {
            MainScreen()
        }
    }
}