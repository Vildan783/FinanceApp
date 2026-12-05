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

    @Suppress("ReturnCount")
    fun addTransaction() {
        val current = uiState
        if (current.isSaving) return

        val description = current.description.trim()
        if (current.amount.isEmpty() || description.isEmpty()) {
            onEvent(MainUiEvent.InvalidTransaction)
            return
        }
        val amount = current.amount.toIntOrNull()
        if (amount == null) {
            onEvent(MainUiEvent.AmountTooLarge)
            return
        }
        if (amount <= 0) {
            onEvent(MainUiEvent.InvalidTransaction)
            return
        }

        onEvent(MainUiEvent.SavingStarted)
        viewModelScope.launch {
            try {
                repository.add(
                    Transaction(
                        amount = amount,
                        type = current.type,
                        description = description,
                    ),
                )
                onEvent(MainUiEvent.SaveSucceeded)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: TransactionRepositoryException) {
                onEvent(MainUiEvent.SaveFailed)
            }
        }
    }

    fun retry() {
        observe()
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
