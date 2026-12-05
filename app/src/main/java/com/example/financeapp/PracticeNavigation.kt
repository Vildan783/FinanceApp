package com.example.financeapp

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.example.financeapp.practice04.Practice04Screen
import com.example.financeapp.practice07.Practice07Screen
import com.example.financeapp.practice07.TransactionViewModel

internal const val PRACTICE04_ROUTE = "practice04"
internal const val PRACTICE07_ROUTE = "practice07"

internal fun NavGraphBuilder.practiceRoutes(navController: NavHostController) {
    composable(PRACTICE04_ROUTE) {
        Practice04Screen(onBack = { navController.navigateUp() })
    }
    composable(PRACTICE07_ROUTE) {
        val viewModel: TransactionViewModel = viewModel()
        Practice07Screen(viewModel = viewModel, onBack = { navController.navigateUp() })
    }
}
