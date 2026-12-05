package com.example.financeapp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.financeapp.coroutines.AsyncTransactionsScreen
import com.example.financeapp.coroutines.AsyncTransactionsViewModel
import com.example.financeapp.domain.TransactionRepository
import com.example.financeapp.ui.editor.EditorScreen
import com.example.financeapp.ui.editor.EditorStatus
import com.example.financeapp.ui.editor.EditorViewModel
import com.example.financeapp.ui.history.HistoryIntent
import com.example.financeapp.ui.history.HistoryScreen
import com.example.financeapp.ui.history.HistoryViewModel
import com.example.financeapp.ui.settings.SettingsScreen

private const val HISTORY_ROUTE = "history"
private const val EDITOR_ROUTE = "editor"
private const val SETTINGS_ROUTE = "settings"
private const val ASYNC_ROUTE = "async"

@Composable
@Suppress("FunctionNaming")
internal fun FinanceAppContent(repository: TransactionRepository) {
    val navController = rememberNavController()
    var showBalance by rememberSaveable { mutableStateOf(true) }
    NavHost(navController = navController, startDestination = HISTORY_ROUTE) {
        composable(HISTORY_ROUTE) {
            val viewModel: HistoryViewModel = viewModel(
                factory = HistoryViewModel.factory(repository),
            )
            val state by viewModel.state.collectAsStateWithLifecycle()
            HistoryScreen(
                state = state,
                showBalance = showBalance,
                onRetry = { viewModel.onIntent(HistoryIntent.Retry) },
                onAdd = { navController.navigate(EDITOR_ROUTE) { launchSingleTop = true } },
                onOpenSettings = { navController.navigate(SETTINGS_ROUTE) { launchSingleTop = true } },
                onOpenAsync = { navController.navigate(ASYNC_ROUTE) { launchSingleTop = true } },
                onOpenPractice04 = { navController.navigate(PRACTICE04_ROUTE) { launchSingleTop = true } },
                onOpenPractice07 = { navController.navigate(PRACTICE07_ROUTE) { launchSingleTop = true } },
            )
        }

        composable(EDITOR_ROUTE) {
            val viewModel: EditorViewModel = viewModel(
                factory = EditorViewModel.factory(repository),
            )
            val state by viewModel.state.collectAsStateWithLifecycle()
            LaunchedEffect(state.status) {
                if (state.status == EditorStatus.SAVED) {
                    navController.popBackStack()
                }
            }
            EditorScreen(
                state = state,
                onIntent = viewModel::onIntent,
                onBack = { navController.navigateUp() },
            )
        }
        composable(SETTINGS_ROUTE) {
            SettingsScreen(
                showBalance = showBalance,
                onShowBalanceChange = { showBalance = it },
                onBack = { navController.navigateUp() },
            )
        }
        composable(ASYNC_ROUTE) {
            AsyncTransactionsScreen(
                viewModel = viewModel<AsyncTransactionsViewModel>(),
                onBack = { navController.navigateUp() },
            )
        }
        practiceRoutes(navController)
    }
}
