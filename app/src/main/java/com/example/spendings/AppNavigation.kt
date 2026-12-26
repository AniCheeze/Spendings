package com.example.spendings

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

@Composable
fun AppNavigation() {
    val vm: ExpenseViewModel = viewModel()
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            ExpenseScreen(
                vm = vm,
                onDetails = { id -> navController.navigate("details/$id") },
                onStatistics = { navController.navigate("statistics") }
            )
        }

        composable("statistics") {
            StatisticsScreen(
                vm = vm,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "details/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            val id = entry.arguments?.getLong("id")
            DetailsScreen(
                vm = vm,
                expenseId = id,
                onBack = { navController.popBackStack() }
            )
        }
    }
}