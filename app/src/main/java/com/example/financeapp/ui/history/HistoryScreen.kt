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

internal data class HistoryActions(val onRetry: () -> Unit, val onAdd: () -> Unit, val onOpenSettings: () -> Unit)

@Composable
@Suppress("FunctionNaming")
internal fun HistoryScreen(state: HistoryState, showBalance: Boolean, actions: HistoryActions) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = ScreenPadding, vertical = CardPadding),
            verticalArrangement = Arrangement.spacedBy(ItemSpacing),
        ) {
            HistoryTitle(onOpenSettings = actions.onOpenSettings)
            when (state) {
                HistoryState.Loading -> LoadingContent()
                HistoryState.LoadFailed -> FailedContent(onRetry = actions.onRetry)
                is HistoryState.Ready -> ReadyContent(state, showBalance, actions.onAdd)
            }
        }
    }
}

@Composable
@Suppress("FunctionNaming")
private fun HistoryTitle(onOpenSettings: () -> Unit) {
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
    Text(text = stringResource(R.string.history_error), color = MaterialTheme.colorScheme.error)
    Button(onClick = onRetry) {
        Text(stringResource(R.string.history_retry))
    }
}

@Composable
@Suppress("FunctionNaming")
private fun ColumnScope.ReadyContent(state: HistoryState.Ready, showBalance: Boolean, onAdd: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = balanceText(state, showBalance),
            modifier = Modifier.padding(CardPadding),
            style = MaterialTheme.typography.headlineSmall,
        )
    }
    Button(onClick = onAdd, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.history_add))
    }
    if (state.transactions.isEmpty()) {
        Text(stringResource(R.string.history_empty))
    } else {
        TransactionList(transactions = state.transactions)
    }
}

@Composable
private fun balanceText(state: HistoryState.Ready, showBalance: Boolean): String = if (showBalance) {
    stringResource(R.string.history_balance, state.balance)
} else {
    stringResource(R.string.transaction_count, state.transactions.size)
}

@Composable
@Suppress("FunctionNaming")
private fun ColumnScope.TransactionList(transactions: List<Transaction>) {
    LazyColumn(
        modifier = Modifier.weight(1f),
        contentPadding = PaddingValues(vertical = ItemSpacing),
        verticalArrangement = Arrangement.spacedBy(ItemSpacing),
    ) {
        items(items = transactions, key = Transaction::id) { transaction ->
            TransactionRow(transaction)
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
        modifier = Modifier.fillMaxWidth().padding(horizontal = ItemSpacing),
    )
}
