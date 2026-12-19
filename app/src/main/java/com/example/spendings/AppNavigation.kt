package com.example.spendings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

@Composable
fun AppNavigation() {
    val vm: ExpenseViewModel = viewModel()
    val state by vm.uiState.collectAsState()
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            ExpenseScreen(
                state = state,
                onAdd = vm::addExpense,
                onDelete = vm::deleteExpense,
                onDetails = { id ->
                    navController.navigate("details/$id")
                },
                onStatistics = {
                    navController.navigate("statistics")
                }
            )
        }

        composable("statistics") {
            StatisticsScreen(
                state = state,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "details/{id}",
            arguments = listOf(
                navArgument("id") {
                    type = NavType.LongType
                }
            )
        ) { entry ->
            val id = entry.arguments?.getLong("id")
            val expense = state.expenses.find { it.id == id }

            DetailsScreen(
                expense = expense,
                onBack = { navController.popBackStack() },
                onDelete = {
                    expense?.let {
                        vm.deleteExpense(it.id)
                        navController.popBackStack()
                    }
                }
            )
        }
    }
}