package com.example.financeapp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

private const val TRANSACTIONS_ROUTE = "transactions"
private const val SETTINGS_ROUTE = "settings"

@Composable
@Suppress("FunctionNaming")
internal fun FinanceNavigation(repository: TransactionRepository) {
    val navController = rememberNavController()
    val transactionViewModel: TransactionViewModel = viewModel(
        factory = TransactionViewModel.factory(repository),
    )
    var settings by rememberSaveable(stateSaver = SettingsUiStateSaver) {
        mutableStateOf(SettingsUiState())
    }

    NavHost(navController = navController, startDestination = TRANSACTIONS_ROUTE) {
        composable(TRANSACTIONS_ROUTE) {
            TransactionScreen(
                viewModel = transactionViewModel,
                showBalance = settings.showBalance,
                onOpenSettings = {
                    navController.navigate(SETTINGS_ROUTE) {
                        launchSingleTop = true
                    }
                },
            )
        }
        composable(SETTINGS_ROUTE) {
            SettingsScreen(
                showBalance = settings.showBalance,
                onShowBalanceChange = { show -> settings = settings.withShowBalance(show) },
                onBack = { navController.navigateUp() },
            )
        }
    }
}
