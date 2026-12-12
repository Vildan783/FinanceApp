package com.example.financeapp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

private val ScreenPadding = 24.dp
private val ItemSpacing = 12.dp

internal data class TransactionLinks(val onOpenSettings: () -> Unit, val onOpenAsync: () -> Unit)

@Composable
@Suppress("FunctionNaming")
internal fun TransactionScreen(viewModel: TransactionViewModel, showBalance: Boolean, links: TransactionLinks) {
    val state = viewModel.uiState
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(ItemSpacing),
        ) {
            Text(
                text = stringResource(R.string.transaction_title),
                style = MaterialTheme.typography.headlineMedium,
            )
            TextButton(onClick = links.onOpenSettings) {
                Text(stringResource(R.string.settings_title))
            }
            TextButton(onClick = links.onOpenAsync) {
                Text(stringResource(R.string.async_open))
            }
            BalanceSummary(state = state, showBalance = showBalance)
            if (state.isLoading) {
                Text(stringResource(R.string.transaction_loading))
            }
            TransactionForm(viewModel = viewModel, state = state)
            if (state.transactions.isNotEmpty()) {
                TransactionHistory(transactions = state.transactions)
            }
        }
    }
}

@Composable
@Suppress("FunctionNaming")
private fun BalanceSummary(state: MainUiState, showBalance: Boolean) {
    val text = if (showBalance) {
        stringResource(R.string.balance_summary, state.balance, state.transactionCount)
    } else {
        stringResource(R.string.transaction_count, state.transactionCount)
    }
    Text(text = text, style = MaterialTheme.typography.headlineSmall)
}

@Composable
@Suppress("FunctionNaming")
private fun TransactionForm(viewModel: TransactionViewModel, state: MainUiState) {
    OutlinedTextField(
        value = state.description,
        onValueChange = { value -> viewModel.onEvent(MainUiEvent.DescriptionChanged(value)) },
        modifier = Modifier.fillMaxWidth(),
        label = { Text(stringResource(R.string.transaction_description)) },
        singleLine = true,
    )
    OutlinedTextField(
        value = state.amount,
        onValueChange = { value -> viewModel.onEvent(MainUiEvent.AmountChanged(value)) },
        modifier = Modifier.fillMaxWidth(),
        label = { Text(stringResource(R.string.transaction_amount)) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
    )
    TypeSelector(type = state.type, onType = { type -> viewModel.onEvent(MainUiEvent.TypeChanged(type)) })
    TransactionErrorText(error = state.error)
    TransactionDatabaseError(viewModel = viewModel, state = state)
    if (state.isSaving) {
        Text(stringResource(R.string.transaction_saving))
    }
    Button(
        onClick = viewModel::addTransaction,
        enabled = !state.isSaving,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(stringResource(R.string.transaction_add))
    }
}

@Composable
@Suppress("FunctionNaming")
private fun TypeSelector(type: TransactionType, onType: (TransactionType) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(ItemSpacing)) {
        FilterChip(
            selected = type == TransactionType.EXPENSE,
            onClick = { onType(TransactionType.EXPENSE) },
            label = { Text(stringResource(R.string.transaction_expense)) },
        )
        FilterChip(
            selected = type == TransactionType.INCOME,
            onClick = { onType(TransactionType.INCOME) },
            label = { Text(stringResource(R.string.transaction_income)) },
        )
    }
}

@Composable
@Suppress("FunctionNaming")
private fun TransactionErrorText(error: TransactionError?) {
    val errorMessage = when (error) {
        TransactionError.INVALID_INPUT -> R.string.transaction_invalid_input
        TransactionError.AMOUNT_TOO_LARGE -> R.string.transaction_amount_too_large
        TransactionError.DATABASE_ERROR -> null
        null -> null
    }
    if (errorMessage != null) {
        Text(
            text = stringResource(errorMessage),
            color = MaterialTheme.colorScheme.error,
        )
    }
}

@Composable
@Suppress("FunctionNaming")
private fun TransactionDatabaseError(viewModel: TransactionViewModel, state: MainUiState) {
    if (state.error != TransactionError.DATABASE_ERROR) return
    Text(
        text = stringResource(
            if (state.saveFailed) {
                R.string.transaction_save_error
            } else {
                R.string.transaction_database_error
            },
        ),
        color = MaterialTheme.colorScheme.error,
    )
    if (!state.saveFailed) {
        TextButton(onClick = viewModel::retry) {
            Text(stringResource(R.string.transaction_retry))
        }
    }
}

@Composable
@Suppress("FunctionNaming")
private fun TransactionHistory(transactions: List<Transaction>) {
    Text(
        text = stringResource(R.string.transaction_history),
        style = MaterialTheme.typography.titleMedium,
    )
    transactions.forEach { transaction ->
        Text(
            text = historyLabel(transaction),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun historyLabel(transaction: Transaction): String {
    val row = if (transaction.type == TransactionType.INCOME) {
        R.string.transaction_history_income
    } else {
        R.string.transaction_history_expense
    }
    return stringResource(row, transaction.description, transaction.amount)
}
