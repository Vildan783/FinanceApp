package com.example.financeapp

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

internal class TransactionViewModel(
    private val repository: TransactionRepository,
) : ViewModel() {

    var uiState by mutableStateOf(MainUiState())
        private set

    private var observeJob: Job? = null

    init {
        observe()
    }

    fun onEvent(event: MainUiEvent) {
        uiState = reduce(uiState, event)
    }

    fun addTransaction() {
        val current = uiState
        if (current.isSaving) return
        when (val event = createTransactionEvent(current)) {
            is MainUiEvent.AddTransaction -> persist(event.transaction)
            else -> onEvent(event)
        }
    }

    fun retry() {
        observe()
    }

    private fun persist(transaction: Transaction) {
        onEvent(MainUiEvent.SavingStarted)
        viewModelScope.launch {
            try {
                repository.add(transaction)
                onEvent(MainUiEvent.SaveSucceeded)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: TransactionRepositoryException) {
                onEvent(MainUiEvent.SaveFailed)
            }
        }
    }

    private fun observe() {
        observeJob?.cancel()
        onEvent(MainUiEvent.LoadStarted)
        observeJob = viewModelScope.launch {
            try {
                repository.observeAll().collect { transactions ->
                    onEvent(MainUiEvent.HistoryLoaded(transactions))
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: TransactionRepositoryException) {
                onEvent(MainUiEvent.LoadFailed)
            }
        }
    }

    companion object {
        fun factory(repository: TransactionRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { TransactionViewModel(repository) }
        }
    }
}

private fun createTransactionEvent(state: MainUiState): MainUiEvent {
    val description = state.description.trim()
    val amount = state.amount.toIntOrNull()
    val nonPositive = amount != null && amount <= 0
    val invalidInput = state.amount.isEmpty() || description.isEmpty() || nonPositive
    return when {
        invalidInput -> MainUiEvent.InvalidTransaction

        amount == null -> MainUiEvent.AmountTooLarge

        else -> MainUiEvent.AddTransaction(
            Transaction(
                amount = amount,
                type = state.type,
                description = description,
            ),
        )
    }
}
