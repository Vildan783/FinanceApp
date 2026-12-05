package com.example.financeapp.practice04

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.financeapp.R

private const val INCOME_AMOUNT = 500
private const val EXPENSE_AMOUNT = 250
private val ScreenPadding = 24.dp
private val ItemSpacing = 12.dp

@Composable
@Suppress("FunctionNaming")
internal fun Practice04Screen(onBack: () -> Unit) {
    var state by remember { mutableStateOf(MainUiState()) }
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(ItemSpacing),
        ) {
            Text(
                text = stringResource(R.string.practice04_title),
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
            Button(
                onClick = {
                    state = reduce(
                        state,
                        MainUiEvent.AddTransaction(
                            Transaction(INCOME_AMOUNT, TransactionType.INCOME),
                        ),
                    )
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.add_income_button))
            }
            Button(
                onClick = {
                    state = reduce(
                        state,
                        MainUiEvent.AddTransaction(
                            Transaction(EXPENSE_AMOUNT, TransactionType.EXPENSE),
                        ),
                    )
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.add_expense_button))
            }
        }
    }
}
