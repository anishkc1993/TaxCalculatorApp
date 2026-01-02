package com.taxcalculator.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.taxcalculator.ui.screens.IncomeScenariosScreen
import com.taxcalculator.ui.screens.TaxBreakdownDetailScreen
import com.taxcalculator.ui.screens.TaxCalculatorScreen
import com.taxcalculator.ui.screens.TaxComparisonScreen
import com.taxcalculator.viewmodel.TaxViewModel

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Breakdown : Screen("breakdown")
    object Comparison : Screen("comparison")
    object Scenarios : Screen("scenarios")
}

@Composable
fun TaxCalculatorNavigation(
    navController: NavHostController,
    viewModel: TaxViewModel = viewModel()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            TaxCalculatorScreen(
                viewModel = viewModel,
                onNavigateToBreakdown = {
                    navController.navigate(Screen.Breakdown.route)
                },
                onNavigateToComparison = {
                    navController.navigate(Screen.Comparison.route)
                },
                onNavigateToScenarios = {
                    navController.navigate(Screen.Scenarios.route)
                }
            )
        }

        composable(Screen.Breakdown.route) {
            TaxBreakdownDetailScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Comparison.route) {
            TaxComparisonScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Scenarios.route) {
            IncomeScenariosScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
