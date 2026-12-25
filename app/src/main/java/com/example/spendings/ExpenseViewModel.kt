package com.example.spendings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

data class ExpenseUiState(
    val expenses: List<Expense> = emptyList(),
    val isLoading: Boolean = false,
    val loadMessage: String? = null
) {
    val total: Int
        get() = expenses.sumOf { it.amount }
}

class ExpenseViewModel : ViewModel() {

    var uiState by mutableStateOf(
        ExpenseUiState(
            expenses = listOf(
                Expense(1L, "Кофе", 150),
                Expense(2L, "Обед", 350),
                Expense(3L, "Такси", 500)
            )
        )
    )
        private set

    private var nextId = 4L
    private var loadJob: Job? = null

    fun addExpense(title: String, amount: Int) {
        val trimmedTitle = title.trim()
        if (trimmedTitle.isEmpty() || amount <= 0) return
        uiState = uiState.copy(
            expenses = uiState.expenses + Expense(nextId++, trimmedTitle, amount)
        )
    }

    fun deleteExpense(id: Long) {
        uiState = uiState.copy(
            expenses = uiState.expenses.filterNot { it.id == id }
        )
    }

    fun loadExpenses(fail: Boolean = false) {
        if (loadJob?.isCompleted == false) return
        loadJob = viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, loadMessage = null)
            try {
                val rows = loadDemo(fail)
                val added = rows.map { (title, amount) ->
                    Expense(nextId++, title, amount)
                }
                uiState = uiState.copy(
                    expenses = uiState.expenses + added,
                    loadMessage = "Загружено ${added.size} записей"
                )
            } catch (e: CancellationException) {
                uiState = uiState.copy(loadMessage = "Отменено")
                throw e
            } catch (e: IOException) {
                uiState = uiState.copy(loadMessage = "Ошибка загрузки")
            } finally {
                uiState = uiState.copy(isLoading = false)
            }
        }
    }

    fun cancelLoad() {
        loadJob?.cancel()
    }

    fun clearLoadMessage() {
        uiState = uiState.copy(loadMessage = null)
    }
}