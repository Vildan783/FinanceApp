package com.example.financeapp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.financeapp.domain.TransactionRepository
import com.example.financeapp.ui.editor.EditorScreen
import com.example.financeapp.ui.editor.EditorStatus
import com.example.financeapp.ui.editor.EditorViewModel
import com.example.financeapp.ui.history.HistoryActions
import com.example.financeapp.ui.history.HistoryIntent
import com.example.financeapp.ui.history.HistoryScreen
import com.example.financeapp.ui.history.HistoryViewModel
import com.example.financeapp.ui.settings.SettingsScreen

private const val HISTORY_ROUTE = "history"
private const val EDITOR_ROUTE = "editor"
private const val SETTINGS_ROUTE = "settings"

@Composable
@Suppress("FunctionNaming")
internal fun FinanceApp(repository: TransactionRepository) {
    val navController = rememberNavController()
    var settings by rememberSaveable(stateSaver = SettingsUiStateSaver) {
        mutableStateOf(SettingsUiState())
    }
    NavHost(navController = navController, startDestination = HISTORY_ROUTE) {
        composable(HISTORY_ROUTE) {
            HistoryRoute(repository, settings.showBalance, navController)
        }
        composable(EDITOR_ROUTE) {
            EditorRoute(repository, navController)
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

@Composable
@Suppress("FunctionNaming")
private fun HistoryRoute(repository: TransactionRepository, showBalance: Boolean, navController: NavHostController) {
    val viewModel: HistoryViewModel = viewModel(factory = HistoryViewModel.factory(repository))
    val state by viewModel.state.collectAsStateWithLifecycle()
    HistoryScreen(
        state = state,
        showBalance = showBalance,
        actions = HistoryActions(
            onRetry = { viewModel.onIntent(HistoryIntent.Retry) },
            onAdd = { navController.navigate(EDITOR_ROUTE) { launchSingleTop = true } },
            onOpenSettings = { navController.navigate(SETTINGS_ROUTE) { launchSingleTop = true } },
        ),
    )
}

@Composable
@Suppress("FunctionNaming")
private fun EditorRoute(repository: TransactionRepository, navController: NavHostController) {
    val viewModel: EditorViewModel = viewModel(factory = EditorViewModel.factory(repository))
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.status) {
        if (state.status == EditorStatus.SAVED) {
            navController.popBackStack()
        }
    }
    EditorScreen(state = state, onIntent = viewModel::onIntent, onBack = { navController.navigateUp() })
}
