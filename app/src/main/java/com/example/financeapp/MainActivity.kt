package com.example.financeapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

private const val INCOME_AMOUNT = 500
private const val EXPENSE_AMOUNT = 250
private val ScreenPadding = 24.dp
private val ItemSpacing = 12.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FinanceAppTheme {
                FinanceAppScreen()
            }
        }
    }
}

@Composable
@Suppress("FunctionNaming")
private fun FinanceAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(content = content)
}

@Composable
@Suppress("FunctionNaming")
private fun FinanceAppScreen() {
    var state by remember { mutableStateOf(MainUiState()) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(ItemSpacing),
        ) {
            Text(
                text = stringResource(
                    R.string.balance_summary,
                    state.balance,
                    state.count,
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
                Text(text = stringResource(R.string.add_income_button))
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
                Text(text = stringResource(R.string.add_expense_button))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
@Suppress("FunctionNaming", "UnusedPrivateFunction")
private fun FinanceAppScreenPreview() {
    FinanceAppTheme {
        FinanceAppScreen()
    }
}
