package com.farhad.expensetracker.android.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.math.BigDecimal
import java.time.LocalDate

/**
 * Stores expenses on the device as a small JSON file, so the app works fully offline.
 * The rest of the app only talks to this class, so it can later be swapped for the
 * Spring Boot REST API (expense-tracker-api) without changing the UI.
 */
class ExpenseRepository(context: Context) {

    private val file = File(context.filesDir, "expenses.json")
    private val mutex = Mutex()
    private val _expenses = MutableStateFlow(load())

    val expenses: StateFlow<List<Expense>> = _expenses.asStateFlow()

    suspend fun add(amount: BigDecimal, description: String, category: Category, date: LocalDate) =
        mutex.withLock {
            val nextId = (_expenses.value.maxOfOrNull { it.id } ?: 0L) + 1
            persist(_expenses.value + Expense(nextId, amount, description, category, date))
        }

    suspend fun update(expense: Expense) = mutex.withLock {
        persist(_expenses.value.map { if (it.id == expense.id) expense else it })
    }

    suspend fun delete(id: Long) = mutex.withLock {
        persist(_expenses.value.filterNot { it.id == id })
    }

    private suspend fun persist(list: List<Expense>) {
        val sorted = list.sortedWith(compareByDescending<Expense> { it.date }.thenByDescending { it.id })
        _expenses.value = sorted
        withContext(Dispatchers.IO) {
            val array = JSONArray()
            sorted.forEach { e ->
                array.put(
                    JSONObject()
                        .put("id", e.id)
                        .put("amount", e.amount.toPlainString())
                        .put("description", e.description)
                        .put("category", e.category.name)
                        .put("date", e.date.toString())
                )
            }
            file.writeText(array.toString())
        }
    }

    private fun load(): List<Expense> = runCatching {
        if (!file.exists()) return emptyList()
        val array = JSONArray(file.readText())
        (0 until array.length()).map { i ->
            val o = array.getJSONObject(i)
            Expense(
                id = o.getLong("id"),
                amount = BigDecimal(o.getString("amount")),
                description = o.getString("description"),
                category = Category.valueOf(o.getString("category")),
                date = LocalDate.parse(o.getString("date"))
            )
        }
    }.getOrDefault(emptyList())
}
