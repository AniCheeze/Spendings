package com.example.spendings

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.spendings.ui.theme.SpendingsTheme

data class Expense(
    val id: Long,
    val title: String,
    val amount: Int
)

enum class DisplayMode { LIST, ROW, GRID_FIXED, GRID_ADAPTIVE }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SpendingsTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExpenseScreen(
    vm: ExpenseViewModel,
    onDetails: (Long) -> Unit,
    onStatistics: () -> Unit
) {
    val state by vm.uiState.collectAsStateWithLifecycle()

    var titleInput by remember { mutableStateOf("") }
    var amountInput by remember { mutableStateOf("") }
    var displayMode by remember { mutableStateOf(DisplayMode.LIST) }

    // filter + sort НЕ меняют state.expenses — исходный список остаётся нетронутым
    val visible: List<Expense> = remember(
        state.expenses, state.searchQuery, state.sortOrder
    ) {
        state.expenses
            .filter { e ->
                state.searchQuery.isBlank() ||
                        e.title.contains(state.searchQuery, ignoreCase = true)
            }
            .let { list ->
                when (state.sortOrder) {
                    SortOrder.AMOUNT_ASC  -> list.sortedBy { it.amount }
                    SortOrder.AMOUNT_DESC -> list.sortedByDescending { it.amount }
                    SortOrder.TITLE_ASC   -> list.sortedBy { it.title }
                    SortOrder.DATE_ADDED  -> list.sortedBy { it.id }
                }
            }
    }

    val foundCount = visible.size
    val foundSum = visible.sumOf { it.amount }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Счётчики: пересчитываются при любом изменении searchQuery/expenses
        Text(
            text = "Найдено: $foundCount из ${state.expenses.size}, " +
                    "сумма: $foundSum руб.",
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = "Всего по всем расходам: ${state.total} руб.",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = titleInput,
                onValueChange = { titleInput = it },
                label = { Text("Название") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            OutlinedTextField(
                value = amountInput,
                onValueChange = { amountInput = it },
                label = { Text("Сумма") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                singleLine = true
            )
        }

        Spacer(Modifier.height(8.dp))

        Button(
            onClick = {
                val title = titleInput.trim()
                val amount = amountInput.trim().toIntOrNull()
                if (title.isNotEmpty() && amount != null && amount > 0) {
                    vm.addExpense(title, amount)
                    titleInput = ""
                    amountInput = ""
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Добавить") }

        Spacer(Modifier.height(8.dp))

        // Поле поиска: значение живёт в state.searchQuery (переживает поворот)
        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = vm::updateSearchQuery,
            label = { Text("Поиск по названию") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(Modifier.height(8.dp))

        // Управление сортировкой
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            SortOrder.values().forEach { order ->
                FilterChip(
                    selected = state.sortOrder == order,
                    onClick = { vm.updateSortOrder(order) },
                    label = { Text(order.label()) }
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        TextButton(onClick = vm::resetSearchAndSort) {
            Text("Сбросить поиск и сортировку")
        }

        Spacer(Modifier.height(4.dp))

        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            DisplayMode.values().forEach { mode ->
                FilterChip(
                    selected = displayMode == mode,
                    onClick = { displayMode = mode },
                    label = { Text(mode.label()) }
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // Загрузка
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { vm.loadExpenses(false) },
                enabled = !state.isLoading,
                modifier = Modifier.weight(1f)
            ) { Text("Загрузить") }

            Button(
                onClick = { vm.loadExpenses(true) },
                enabled = !state.isLoading,
                modifier = Modifier.weight(1f)
            ) { Text("Проверить ошибку") }
        }

        if (state.isLoading) {
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = vm::cancelLoad,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Отмена") }
        }

        state.loadMessage?.let { message ->
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(message, modifier = Modifier.weight(1f))
                TextButton(onClick = vm::clearLoadMessage) { Text("Очистить") }
            }
        }

        Spacer(Modifier.height(8.dp))

        Button(
            onClick = onStatistics,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Статистика") }

        Spacer(Modifier.height(8.dp))

        // Список / пустое состояние
        Box(modifier = Modifier.weight(1f)) {
            if (visible.isEmpty()) {
                Text(
                    text = "Расходы не найдены",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(16.dp)
                )
            } else when (displayMode) {
                DisplayMode.LIST -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(visible, key = { it.id }) { e ->
                        ExpenseCard(
                            expense = e,
                            onDetails = { onDetails(e.id) },
                            onDelete = { vm.deleteExpense(e.id) }
                        )
                    }
                }

                DisplayMode.ROW -> LazyRow(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(visible, key = { it.id }) { e ->
                        ExpenseCard(
                            expense = e,
                            modifier = Modifier.width(180.dp),
                            onDetails = { onDetails(e.id) },
                            onDelete = { vm.deleteExpense(e.id) }
                        )
                    }
                }

                DisplayMode.GRID_FIXED -> LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    gridItems(visible, key = { it.id }) { e ->
                        ExpenseCard(
                            expense = e,
                            onDetails = { onDetails(e.id) },
                            onDelete = { vm.deleteExpense(e.id) }
                        )
                    }
                }

                DisplayMode.GRID_ADAPTIVE -> LazyVerticalGrid(
                    columns = GridCells.Adaptive(140.dp),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    gridItems(visible, key = { it.id }) { e ->
                        ExpenseCard(
                            expense = e,
                            onDetails = { onDetails(e.id) },
                            onDelete = { vm.deleteExpense(e.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ExpenseCard(
    expense: Expense,
    modifier: Modifier = Modifier,
    onDetails: () -> Unit,
    onDelete: () -> Unit
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(expense.title, style = MaterialTheme.typography.titleMedium)
            Text("${expense.amount} руб.")

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                TextButton(
                    onClick = onDetails,
                    modifier = Modifier.weight(1f)
                ) { Text("Подробнее") }

                TextButton(
                    onClick = onDelete,
                    modifier = Modifier.weight(1f)
                ) { Text("Удалить") }
            }
        }
    }
}

private fun DisplayMode.label(): String = when (this) {
    DisplayMode.LIST -> "Список"
    DisplayMode.ROW -> "Ряд"
    DisplayMode.GRID_FIXED -> "Сетка 2"
    DisplayMode.GRID_ADAPTIVE -> "Сетка ~140dp"
}