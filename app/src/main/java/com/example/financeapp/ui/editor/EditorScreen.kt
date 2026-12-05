package com.example.financeapp.ui.editor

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
import com.example.financeapp.domain.TransactionType

private val ScreenPadding = 24.dp
private val FieldSpacing = 12.dp

@Composable
@Suppress("FunctionNaming")
internal fun EditorScreen(state: EditorState, onIntent: (EditorIntent) -> Unit, onBack: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = ScreenPadding, vertical = FieldSpacing),
            verticalArrangement = Arrangement.spacedBy(FieldSpacing),
        ) {
            Text(
                text = stringResource(R.string.editor_title),
                style = MaterialTheme.typography.headlineMedium,
            )
            TextButton(onClick = onBack) {
                Text(stringResource(R.string.editor_back))
            }
            TypeSelector(selectedType = state.type, onIntent = onIntent)
            EditorFields(state = state, onIntent = onIntent)
            SaveControls(state = state, onIntent = onIntent)
        }
    }
}

@Composable
@Suppress("FunctionNaming")
private fun TypeSelector(selectedType: TransactionType, onIntent: (EditorIntent) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(FieldSpacing)) {
        FilterChip(
            selected = selectedType == TransactionType.INCOME,
            onClick = { onIntent(EditorIntent.TypeChanged(TransactionType.INCOME)) },
            label = { Text(stringResource(R.string.editor_income)) },
        )
        FilterChip(
            selected = selectedType == TransactionType.EXPENSE,
            onClick = { onIntent(EditorIntent.TypeChanged(TransactionType.EXPENSE)) },
            label = { Text(stringResource(R.string.editor_expense)) },
        )
    }
}

@Composable
@Suppress("FunctionNaming")
private fun EditorFields(state: EditorState, onIntent: (EditorIntent) -> Unit) {
    OutlinedTextField(
        value = state.amount,
        onValueChange = { onIntent(EditorIntent.AmountChanged(it)) },
        modifier = Modifier.fillMaxWidth(),
        label = { Text(stringResource(R.string.editor_amount)) },
        isError = state.amountError,
        supportingText = {
            if (state.amountError) {
                Text(stringResource(R.string.editor_amount_error))
            }
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
    )
    OutlinedTextField(
        value = state.description,
        onValueChange = { onIntent(EditorIntent.DescriptionChanged(it)) },
        modifier = Modifier.fillMaxWidth(),
        label = { Text(stringResource(R.string.editor_description)) },
        isError = state.descriptionError,
        supportingText = {
            if (state.descriptionError) {
                Text(stringResource(R.string.editor_description_error))
            }
        },
        singleLine = true,
    )
}

@Composable
@Suppress("FunctionNaming")
private fun SaveControls(state: EditorState, onIntent: (EditorIntent) -> Unit) {
    if (state.status == EditorStatus.SAVE_FAILED) {
        Text(
            text = stringResource(R.string.editor_save_error),
            color = MaterialTheme.colorScheme.error,
        )
    }
    Button(
        onClick = { onIntent(EditorIntent.Save) },
        enabled = state.status != EditorStatus.SAVING,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = if (state.status == EditorStatus.SAVING) {
                stringResource(R.string.editor_saving)
            } else {
                stringResource(R.string.editor_save)
            },
        )
    }
}
