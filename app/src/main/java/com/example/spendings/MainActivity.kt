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
    state: ExpenseUiState,
    onAdd: (String, Int) -> Unit,
    onDelete: (Long) -> Unit,
    onDetails: (Long) -> Unit,
    onStatistics: () -> Unit,
    onLoad: () -> Unit,
    onFail: () -> Unit,
    onCancel: () -> Unit,
    onClearMessage: () -> Unit
) {
    var titleInput by remember { mutableStateOf("") }
    var amountInput by remember { mutableStateOf("") }
    var query by remember { mutableStateOf("") }
    var ascending by remember { mutableStateOf(true) }
    var displayMode by remember { mutableStateOf(DisplayMode.LIST) }

    val visible: List<Expense> = state.expenses
        .filter { it.title.contains(query, ignoreCase = true) }
        .let {
            if (ascending) it.sortedBy { e -> e.amount }
            else it.sortedByDescending { e -> e.amount }
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Всего: ${state.total} руб.",
            style = MaterialTheme.typography.titleLarge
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
                    onAdd(title, amount)
                    titleInput = ""
                    amountInput = ""
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Добавить")
        }

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Поиск по названию") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(Modifier.height(8.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(onClick = { ascending = !ascending }) {
                Text(if (ascending) "По сумме ↑" else "По сумме ↓")
            }
        }

        Spacer(Modifier.height(8.dp))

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

        // === Блок загрузки ===
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onLoad,
                enabled = !state.isLoading,
                modifier = Modifier.weight(1f)
            ) {
                Text("Загрузить")
            }
            Button(
                onClick = onFail,
                enabled = !state.isLoading,
                modifier = Modifier.weight(1f)
            ) {
                Text("Проверить ошибку")
            }
        }

        if (state.isLoading) {
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = onCancel,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Отмена")
            }
        }

        state.loadMessage?.let { message ->
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = message,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onClearMessage) {
                    Text("Очистить")
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        Button(
            onClick = onStatistics,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Статистика")
        }

        Spacer(Modifier.height(8.dp))

        // === Список ===
        Box(modifier = Modifier.weight(1f)) {
            when (displayMode) {
                DisplayMode.LIST -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(visible, key = { it.id }) { e ->
                        ExpenseCard(
                            expense = e,
                            onDetails = { onDetails(e.id) },
                            onDelete = { onDelete(e.id) }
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
                            onDelete = { onDelete(e.id) }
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
                            onDelete = { onDelete(e.id) }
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
                            onDelete = { onDelete(e.id) }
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