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
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ExpenseUiState(
    val expenses: List<Expense> = emptyList(),
    val isLoading: Boolean = false,
    val loadMessage: String? = null,
    val searchQuery: String = "",
    val sortOrder: SortOrder = SortOrder.DATE_ADDED
) {
    val total: Int
        get() = expenses.sumOf { it.amount }
}

enum class SortOrder {
    AMOUNT_ASC,     // по возрастанию суммы
    AMOUNT_DESC,    // по убыванию суммы
    TITLE_ASC,      // по названию А → Я
    DATE_ADDED;     // по порядку добавления (по id)

    fun label(): String = when (this) {
        AMOUNT_ASC  -> "Сумма ↑"
        AMOUNT_DESC -> "Сумма ↓"
        TITLE_ASC   -> "А–Я"
        DATE_ADDED  -> "По порядку"
    }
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
    private var loadJob: Job? = null

    fun addExpense(title: String, amount: Int) {
        val trimmedTitle = title.trim()
        if (trimmedTitle.isEmpty() || amount <= 0) return
        _uiState.update { state ->
            state.copy(
                expenses = state.expenses + Expense(nextId++, trimmedTitle, amount)
            )
        }
    }

    fun deleteExpense(id: Long) {
        _uiState.update { state ->
            state.copy(expenses = state.expenses.filterNot { it.id == id })
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun updateSortOrder(order: SortOrder) {
        _uiState.update { it.copy(sortOrder = order) }
    }

    // Сброс сразу двух свойств одним update()
    fun resetSearchAndSort() {
        _uiState.update {
            it.copy(searchQuery = "", sortOrder = SortOrder.DATE_ADDED)
        }
    }

    fun loadExpenses(fail: Boolean = false) {
        if (loadJob?.isCompleted == false) return
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, loadMessage = null) }
            try {
                val rows = loadDemo(fail)
                val added = rows.map { (title, amount) ->
                    Expense(nextId++, title, amount)
                }
                _uiState.update { state ->
                    state.copy(
                        expenses = state.expenses + added,
                        loadMessage = "Загружено ${added.size} записей"
                    )
                }
            } catch (e: CancellationException) {
                _uiState.update { it.copy(loadMessage = "Отменено") }
                throw e
            } catch (e: IOException) {
                _uiState.update { it.copy(loadMessage = "Ошибка загрузки") }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun cancelLoad() {
        loadJob?.cancel()
    }

    fun clearLoadMessage() {
        _uiState.update { it.copy(loadMessage = null) }
    }
}