package com.example.financeapp.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.financeapp.domain.Transaction
import com.example.financeapp.domain.TransactionRepository
import com.example.financeapp.domain.TransactionRepositoryException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal sealed interface HistoryState {
    data object Loading : HistoryState
    data class Ready(val transactions: List<Transaction>, val balance: Long) : HistoryState
    data object LoadFailed : HistoryState
}

internal sealed interface HistoryIntent {
    data object Retry : HistoryIntent
}

internal class HistoryViewModel(private val repository: TransactionRepository) : ViewModel() {
    private val mutableState = MutableStateFlow<HistoryState>(HistoryState.Loading)
    val state: StateFlow<HistoryState> = mutableState.asStateFlow()
    private var observeJob: Job? = null

    init {
        observe()
    }

    fun onIntent(intent: HistoryIntent) {
        when (intent) {
            HistoryIntent.Retry -> observe()
        }
    }

    private fun observe() {
        observeJob?.cancel()
        mutableState.value = HistoryState.Loading
        observeJob = viewModelScope.launch {
            try {
                repository.observeTransactions().collect { transactions ->
                    mutableState.value = HistoryState.Ready(
                        transactions = transactions,
                        balance = transactions.sumOf { transaction -> transaction.signedAmount },
                    )
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: TransactionRepositoryException) {
                mutableState.value = HistoryState.LoadFailed
            }
        }
    }

    companion object {
        fun factory(repository: TransactionRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { HistoryViewModel(repository) }
        }
    }
}
