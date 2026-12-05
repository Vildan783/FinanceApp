package com.example.financeapp.ui.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.financeapp.R
import com.example.financeapp.domain.Transaction
import com.example.financeapp.domain.TransactionType

private val ScreenPadding = 24.dp
private val ItemSpacing = 8.dp
private val CardPadding = 16.dp

@Suppress("FunctionSignature", "FunctionNaming")
@Composable
internal fun HistoryScreen(
    state: HistoryState,
    showBalance: Boolean,
    onRetry: () -> Unit,
    onAdd: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAsync: () -> Unit,
    onOpenPractice04: () -> Unit,
    onOpenPractice07: () -> Unit,
) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = ScreenPadding, vertical = CardPadding),
            verticalArrangement = Arrangement.spacedBy(ItemSpacing),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.history_title),
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onOpenSettings) {
                    Text(stringResource(R.string.settings_title))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(ItemSpacing)) {
                TextButton(onClick = onOpenPractice04) {
                    Text(stringResource(R.string.practice04_short))
                }
                TextButton(onClick = onOpenPractice07) {
                    Text(stringResource(R.string.practice07_short))
                }
            }
            TextButton(onClick = onOpenAsync) {
                Text(stringResource(R.string.async_open))
            }
            when (state) {
                HistoryState.Loading -> LoadingContent()
                HistoryState.LoadFailed -> FailedContent(onRetry)
                is HistoryState.Ready -> ReadyContent(state, showBalance, onAdd)
            }
        }
    }
}

@Composable
@Suppress("FunctionNaming")
private fun LoadingContent() {
    CircularProgressIndicator()
    Text(stringResource(R.string.history_loading))
}

@Composable
@Suppress("FunctionNaming")
private fun FailedContent(onRetry: () -> Unit) {
    Text(
        text = stringResource(R.string.history_error),
        color = MaterialTheme.colorScheme.error,
    )
    Button(onClick = onRetry) {
        Text(stringResource(R.string.history_retry))
    }
}

@Composable
@Suppress("FunctionNaming")
private fun ColumnScope.ReadyContent(state: HistoryState.Ready, showBalance: Boolean, onAdd: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(CardPadding)) {
            Text(
                text = if (showBalance) {
                    stringResource(R.string.history_balance, state.balance)
                } else {
                    stringResource(R.string.transaction_count, state.transactions.size)
                },
                style = MaterialTheme.typography.headlineSmall,
            )
        }
    }
    Button(onClick = onAdd, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.history_add))
    }
    if (state.transactions.isEmpty()) {
        Text(stringResource(R.string.history_empty))
    } else {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(vertical = ItemSpacing),
            verticalArrangement = Arrangement.spacedBy(ItemSpacing),
        ) {
            items(items = state.transactions, key = Transaction::id) { transaction ->
                TransactionRow(transaction)
            }
        }
    }
}

@Composable
@Suppress("FunctionNaming")
private fun TransactionRow(transaction: Transaction) {
    val label = when (transaction.type) {
        TransactionType.INCOME -> R.string.transaction_history_income
        TransactionType.EXPENSE -> R.string.transaction_history_expense
    }
    Text(
        text = stringResource(label, transaction.description, transaction.amount),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ItemSpacing),
    )
}
