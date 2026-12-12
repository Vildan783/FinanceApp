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
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

private const val INCOME_AMOUNT = 500
private const val EXPENSE_AMOUNT = 250
private val ScreenPadding = 24.dp
private val ItemSpacing = 12.dp

private val MainUiStateSaver = listSaver<MainUiState, Int>(
    save = { state -> listOf(state.balance, state.count) },
    restore = { values -> MainUiState(balance = values[0], count = values[1]) },
)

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
    var state by rememberSaveable(stateSaver = MainUiStateSaver) {
        mutableStateOf(MainUiState())
    }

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
                text = stringResource(R.string.balance_summary, state.balance, state.count),
                style = MaterialTheme.typography.headlineSmall,
            )
            TransactionButton(
                label = stringResource(R.string.add_income_button, INCOME_AMOUNT),
                onClick = {
                    state = reduce(
                        state,
                        MainUiEvent.AddTransaction(
                            Transaction(INCOME_AMOUNT, TransactionType.INCOME),
                        ),
                    )
                },
            )
            TransactionButton(
                label = stringResource(R.string.add_expense_button, EXPENSE_AMOUNT),
                onClick = {
                    state = reduce(
                        state,
                        MainUiEvent.AddTransaction(
                            Transaction(EXPENSE_AMOUNT, TransactionType.EXPENSE),
                        ),
                    )
                },
            )
        }
    }
}

@Composable
@Suppress("FunctionNaming")
private fun TransactionButton(label: String, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Text(text = label)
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
