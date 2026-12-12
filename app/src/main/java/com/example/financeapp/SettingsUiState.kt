package com.example.financeapp

import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.Saver

internal data class SettingsUiState(
    val showBalance: Boolean = true,
)

internal val SettingsUiStateSaver: Saver<SettingsUiState, Any> = listSaver(
    save = { state -> listOf(state.showBalance) },
    restore = { values -> SettingsUiState(showBalance = values[0]) },
)

internal fun SettingsUiState.withShowBalance(show: Boolean): SettingsUiState = copy(showBalance = show)
