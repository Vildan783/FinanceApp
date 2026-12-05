package com.example.financeapp.practice07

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
import com.example.financeapp.R

private val ScreenPadding = 24.dp
private val ItemSpacing = 12.dp

@Composable
@Suppress("FunctionNaming")
internal fun Practice07Screen(viewModel: TransactionViewModel, onBack: () -> Unit) {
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
                text = stringResource(R.string.practice07_title),
                style = MaterialTheme.typography.headlineMedium,
            )
            TextButton(onClick = onBack) {
                Text(stringResource(R.string.practice_back))
            }
            Text(
                text = stringResource(
                    R.string.balance_summary,
                    state.balance,
                    state.transactionCount,
                ),
                style = MaterialTheme.typography.headlineSmall,
            )
            Practice07Form(viewModel = viewModel, state = state)
            if (state.transactions.isNotEmpty()) {
                Practice07History(transactions = state.transactions)
            }
        }
    }
}

@Composable
@Suppress("FunctionNaming")
private fun Practice07Form(viewModel: TransactionViewModel, state: MainUiState) {
    OutlinedTextField(
        value = state.description,
        onValueChange = { viewModel.onEvent(MainUiEvent.DescriptionChanged(it)) },
        modifier = Modifier.fillMaxWidth(),
        label = { Text(stringResource(R.string.transaction_description)) },
        singleLine = true,
    )
    OutlinedTextField(
        value = state.amount,
        onValueChange = { viewModel.onEvent(MainUiEvent.AmountChanged(it)) },
        modifier = Modifier.fillMaxWidth(),
        label = { Text(stringResource(R.string.transaction_amount)) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(ItemSpacing)) {
        FilterChip(
            selected = state.type == TransactionType.EXPENSE,
            onClick = { viewModel.onEvent(MainUiEvent.TypeChanged(TransactionType.EXPENSE)) },
            label = { Text(stringResource(R.string.transaction_expense)) },
        )
        FilterChip(
            selected = state.type == TransactionType.INCOME,
            onClick = { viewModel.onEvent(MainUiEvent.TypeChanged(TransactionType.INCOME)) },
            label = { Text(stringResource(R.string.transaction_income)) },
        )
    }
    val errorMessage = when (state.error) {
        TransactionError.INVALID_INPUT -> R.string.transaction_invalid_input
        TransactionError.AMOUNT_TOO_LARGE -> R.string.transaction_amount_too_large
        null -> null
    }
    if (errorMessage != null) {
        Text(
            text = stringResource(errorMessage),
            color = MaterialTheme.colorScheme.error,
        )
    }
    Button(
        onClick = viewModel::addTransaction,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(stringResource(R.string.transaction_add))
    }
}

@Composable
@Suppress("FunctionNaming")
private fun Practice07History(transactions: List<Transaction>) {
    Text(
        text = stringResource(R.string.transaction_history),
        style = MaterialTheme.typography.titleMedium,
    )
    transactions.asReversed().forEach { transaction ->
        val row = if (transaction.type == TransactionType.INCOME) {
            R.string.transaction_history_income
        } else {
            R.string.transaction_history_expense
        }
        Text(
            text = stringResource(row, transaction.description, transaction.amount),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
