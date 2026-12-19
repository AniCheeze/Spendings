package com.example.spendings

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ExpenseUiState(
    val expenses: List<Expense> = emptyList()
) {
    val total: Int
        get() = expenses.sumOf { it.amount }
}

class ExpenseViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(
        ExpenseUiState(
            expenses = listOf(
                Expense(1L, "Кофе", 150),
                Expense(2L, "Обед", 350),
                Expense(3L, "Такси", 500)
            )
        )
    )

    val uiState: StateFlow<ExpenseUiState> = _uiState.asStateFlow()

    private var nextId = 4L

    fun addExpense(title: String, amount: Int) {
        val trimmedTitle = title.trim()
        if (trimmedTitle.isEmpty() || amount <= 0) return

        _uiState.update { state ->
            state.copy(
                expenses = state.expenses + Expense(
                    id = nextId,
                    title = trimmedTitle,
                    amount = amount
                )
            )
        }
        nextId += 1
    }

    fun deleteExpense(id: Long) {
        _uiState.update { state ->
            state.copy(
                expenses = state.expenses.filterNot { it.id == id }
            )
        }
    }
}