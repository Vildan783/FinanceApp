package com.example.financeapp.coroutines

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.financeapp.R
import com.example.financeapp.domain.TransactionType

private val ScreenPadding = 24.dp
private val ItemSpacing = 12.dp

@Composable
@Suppress("FunctionNaming")
internal fun AsyncTransactionsScreen(viewModel: AsyncTransactionsViewModel, onBack: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState())
            .padding(ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(ItemSpacing),
    ) {
        Text(
            text = stringResource(R.string.async_title),
            style = MaterialTheme.typography.headlineMedium,
        )
        TextButton(onClick = onBack) {
            Text(stringResource(R.string.async_back))
        }
        AsyncActions(state = state, onLoad = viewModel::load, onFail = { viewModel.load(shouldFail = true) })
        AsyncBody(state = state, onRetry = viewModel::retry)
    }
}

@Composable
@Suppress("FunctionNaming")
private fun AsyncActions(state: AsyncTransactionsState, onLoad: () -> Unit, onFail: () -> Unit) {
    val isLoading = state == AsyncTransactionsState.Loading
    Button(onClick = onLoad, enabled = !isLoading) {
        Text(stringResource(R.string.async_load))
    }
    OutlinedButton(onClick = onFail, enabled = !isLoading) {
        Text(stringResource(R.string.async_simulate_error))
    }
}

@Composable
@Suppress("FunctionNaming")
private fun AsyncBody(state: AsyncTransactionsState, onRetry: () -> Unit) {
    when (state) {
        AsyncTransactionsState.Idle -> Unit
        AsyncTransactionsState.Loading -> Text(stringResource(R.string.transaction_loading))
        is AsyncTransactionsState.Content -> AsyncTransactionList(state)
        AsyncTransactionsState.Error -> AsyncError(onRetry)
    }
}

@Composable
@Suppress("FunctionNaming")
private fun AsyncTransactionList(state: AsyncTransactionsState.Content) {
    state.transactions.forEach { transaction ->
        val label = when (transaction.type) {
            TransactionType.INCOME -> R.string.transaction_history_income
            TransactionType.EXPENSE -> R.string.transaction_history_expense
        }
        Text(stringResource(label, transaction.description, transaction.amount))
    }
}

@Composable
@Suppress("FunctionNaming")
private fun AsyncError(onRetry: () -> Unit) {
    Text(
        text = stringResource(R.string.async_error),
        color = MaterialTheme.colorScheme.error,
    )
    Button(onClick = onRetry) {
        Text(stringResource(R.string.async_retry))
    }
}
