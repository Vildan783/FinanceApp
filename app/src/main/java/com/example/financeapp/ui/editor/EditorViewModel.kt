package com.example.financeapp.ui.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.financeapp.domain.Transaction
import com.example.financeapp.domain.TransactionRepository
import com.example.financeapp.domain.TransactionRepositoryException
import com.example.financeapp.domain.TransactionType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal enum class EditorStatus {
    EDITING,
    SAVING,
    SAVED,
    SAVE_FAILED,
}

internal data class EditorState(
    val amount: String = "",
    val description: String = "",
    val type: TransactionType = TransactionType.EXPENSE,
    val status: EditorStatus = EditorStatus.EDITING,
    val amountError: Boolean = false,
    val descriptionError: Boolean = false,
)

internal sealed interface EditorIntent {
    data class AmountChanged(val value: String) : EditorIntent
    data class DescriptionChanged(val value: String) : EditorIntent
    data class TypeChanged(val type: TransactionType) : EditorIntent
    data object Save : EditorIntent
}

internal class EditorViewModel(
    private val repository: TransactionRepository,
) : ViewModel() {

    private val mutableState = MutableStateFlow(EditorState())
    val state: StateFlow<EditorState> = mutableState.asStateFlow()

    fun onIntent(intent: EditorIntent) {
        when (intent) {
            is EditorIntent.AmountChanged -> mutableState.update {
                it.copy(
                    amount = intent.value,
                    amountError = false,
                    status = it.status.afterEdit(),
                )
            }

            is EditorIntent.DescriptionChanged -> mutableState.update {
                it.copy(
                    description = intent.value,
                    descriptionError = false,
                    status = it.status.afterEdit(),
                )
            }

            is EditorIntent.TypeChanged -> mutableState.update {
                it.copy(
                    type = intent.type,
                    status = it.status.afterEdit(),
                )
            }

            EditorIntent.Save -> save()
        }
    }

    @Suppress("ReturnCount")
    private fun save() {
        val current = mutableState.value
        if (current.status == EditorStatus.SAVING) return

        val amount = current.amount.trim().toIntOrNull()
        val description = current.description.trim()
        val amountError = amount == null || amount <= 0
        val descriptionError = description.isEmpty()

        if (amountError || descriptionError) {
            mutableState.value = current.copy(
                amountError = amountError,
                descriptionError = descriptionError,
                status = EditorStatus.EDITING,
            )
            return
        }

        mutableState.value = current.copy(
            amountError = false,
            descriptionError = false,
            status = EditorStatus.SAVING,
        )
        viewModelScope.launch {
            try {
                repository.add(
                    Transaction(
                        amount = amount,
                        type = current.type,
                        description = description,
                    ),
                )
                mutableState.value = mutableState.value.copy(status = EditorStatus.SAVED)
            } catch (_: TransactionRepositoryException) {
                mutableState.value = mutableState.value.copy(status = EditorStatus.SAVE_FAILED)
            }
        }
    }

    private fun EditorStatus.afterEdit(): EditorStatus = when (this) {
        EditorStatus.SAVE_FAILED -> EditorStatus.EDITING
        else -> this
    }

    companion object {
        fun factory(repository: TransactionRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { EditorViewModel(repository) }
        }
    }
}
