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
import kotlinx.coroutines.CancellationException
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

internal class EditorViewModel(private val repository: TransactionRepository) : ViewModel() {
    private val mutableState = MutableStateFlow(EditorState())
    val state: StateFlow<EditorState> = mutableState.asStateFlow()

    fun onIntent(intent: EditorIntent) {
        when (intent) {
            is EditorIntent.AmountChanged -> updateText(amount = intent.value)
            is EditorIntent.DescriptionChanged -> updateText(description = intent.value)
            is EditorIntent.TypeChanged -> updateText(type = intent.type)
            EditorIntent.Save -> save()
        }
    }

    private fun updateText(amount: String? = null, description: String? = null, type: TransactionType? = null) {
        mutableState.update { current ->
            current.copy(
                amount = amount ?: current.amount,
                description = description ?: current.description,
                type = type ?: current.type,
                amountError = if (amount == null) current.amountError else false,
                descriptionError = if (description == null) current.descriptionError else false,
                status = current.status.afterEdit(),
            )
        }
    }

    private fun save() {
        val current = mutableState.value
        if (current.status == EditorStatus.SAVING) return
        val transaction = validatedTransaction(current) ?: return
        mutableState.value = current.copy(
            amountError = false,
            descriptionError = false,
            status = EditorStatus.SAVING,
        )
        viewModelScope.launch {
            try {
                repository.add(transaction)
                mutableState.value = mutableState.value.copy(status = EditorStatus.SAVED)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: TransactionRepositoryException) {
                mutableState.value = mutableState.value.copy(status = EditorStatus.SAVE_FAILED)
            }
        }
    }

    private fun validatedTransaction(current: EditorState): Transaction? {
        val description = current.description.trim()
        val amount = current.amount.trim().toIntOrNull()?.takeIf { value -> value > 0 }
        val descriptionError = description.isEmpty()
        if (amount == null || descriptionError) {
            mutableState.value = current.copy(
                amountError = amount == null,
                descriptionError = descriptionError,
                status = EditorStatus.EDITING,
            )
            return null
        }
        return Transaction(amount = amount, type = current.type, description = description)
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
