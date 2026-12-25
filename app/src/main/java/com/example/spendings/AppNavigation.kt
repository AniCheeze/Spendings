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
                state = vm.uiState,
                onAdd = vm::addExpense,
                onDelete = vm::deleteExpense,
                onDetails = { id -> navController.navigate("details/$id") },
                onStatistics = { navController.navigate("statistics") },
                onLoad = { vm.loadExpenses(false) },
                onFail = { vm.loadExpenses(true) },
                onCancel = vm::cancelLoad,
                onClearMessage = vm::clearLoadMessage
            )
        }

        composable("statistics") {
            StatisticsScreen(
                state = vm.uiState,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "details/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            val id = entry.arguments?.getLong("id")
            val expense = vm.uiState.expenses.find { it.id == id }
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