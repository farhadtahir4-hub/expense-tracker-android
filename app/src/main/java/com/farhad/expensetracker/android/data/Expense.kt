package com.farhad.expensetracker.android.data

import java.math.BigDecimal
import java.time.LocalDate

enum class Category(val label: String, val emoji: String) {
    FOOD("Food", "🍔"),
    TRANSPORT("Transport", "🚗"),
    BILLS("Bills", "💡"),
    SHOPPING("Shopping", "🛍️"),
    HEALTH("Health", "💊"),
    ENTERTAINMENT("Fun", "🎬"),
    OTHER("Other", "📦")
}

data class Expense(
    val id: Long,
    val amount: BigDecimal,
    val description: String,
    val category: Category,
    val date: LocalDate
)
