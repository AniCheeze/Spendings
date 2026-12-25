package com.example.spendings

import java.io.IOException
import kotlinx.coroutines.delay

suspend fun loadDemo(fail: Boolean): List<Pair<String, Int>> {
    delay(1500)
    if (fail) throw IOException("Ошибка загрузки")
    return listOf(
        "Кофе" to 150,
        "Такси" to 500,
        "Книга" to 800,
        "Продукты" to 1200
    )
}