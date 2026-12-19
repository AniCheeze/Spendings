package com.example.spendings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun StatisticsScreen(
    state: ExpenseUiState,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Статистика",
            style = MaterialTheme.typography.headlineSmall
        )

        if (state.expenses.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Text(
                    text = "Нет расходов",
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            val maxAmount = state.expenses.maxOfOrNull { it.amount }
            val minAmount = state.expenses.minOfOrNull { it.amount }
            val average = state.expenses.map { it.amount }.average()

            Card(
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Количество расходов: ${state.expenses.size}")
                    Text("Общая сумма: ${state.total} руб.")
                    Text(
                        "Максимальный расход: ${
                            maxAmount?.let { "$it руб." } ?: "Нет расходов"
                        }"
                    )
                    Text(
                        "Минимальный расход: ${
                            minAmount?.let { "$it руб." } ?: "Нет расходов"
                        }"
                    )
                    Text(
                        "Средняя сумма: ${
                            if (average.isNaN()) "Нет расходов"
                            else "%.2f руб.".format(average)
                        }"
                    )
                }
            }
        }

        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Назад")
        }
    }
}