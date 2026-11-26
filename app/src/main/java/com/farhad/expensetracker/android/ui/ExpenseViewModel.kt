package com.farhad.expensetracker.android.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.farhad.expensetracker.android.data.Category
import com.farhad.expensetracker.android.data.Expense
import com.farhad.expensetracker.android.data.ExpenseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth

data class CategoryTotal(val category: Category, val total: BigDecimal, val share: Float)

data class HomeUiState(
    val month: YearMonth = YearMonth.now(),
    val expenses: List<Expense> = emptyList(),
    val total: BigDecimal = BigDecimal.ZERO,
    val byCategory: List<CategoryTotal> = emptyList()
)

class ExpenseViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = ExpenseRepository(app)
    private val selectedMonth = MutableStateFlow(YearMonth.now())

    val homeState: StateFlow<HomeUiState> =
        combine(repository.expenses, selectedMonth) { all, month ->
            val inMonth = all.filter { YearMonth.from(it.date) == month }
            val total = inMonth.fold(BigDecimal.ZERO) { sum, e -> sum + e.amount }
            val byCategory = inMonth.groupBy { it.category }
                .map { (category, items) ->
                    val catTotal = items.fold(BigDecimal.ZERO) { sum, e -> sum + e.amount }
                    val share = if (total.signum() == 0) 0f else catTotal.toFloat() / total.toFloat()
                    CategoryTotal(category, catTotal, share)
                }
                .sortedByDescending { it.total }
            HomeUiState(month, inMonth, total, byCategory)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    fun previousMonth() { selectedMonth.value = selectedMonth.value.minusMonths(1) }
    fun nextMonth() { selectedMonth.value = selectedMonth.value.plusMonths(1) }

    fun findExpense(id: Long): Expense? = repository.expenses.value.firstOrNull { it.id == id }

    /** Validates the form and saves it. Returns an error message, or null when saved. */
    fun save(id: Long?, amountText: String, description: String, category: Category, date: LocalDate): String? {
        val amount = amountText.trim().replace(",", "").toBigDecimalOrNull()
            ?: return "Enter a valid amount"
        if (amount.signum() <= 0) return "Amount must be greater than 0"
        if (amount.scale() > 2) return "Use at most 2 decimal places"
        if (description.isBlank()) return "Enter a description"
        if (date.isAfter(LocalDate.now())) return "Date can't be in the future"

        viewModelScope.launch {
            if (id == null) {
                repository.add(amount, description.trim(), category, date)
            } else {
                repository.update(Expense(id, amount, description.trim(), category, date))
            }
        }
        return null
    }

    fun delete(id: Long) {
        viewModelScope.launch { repository.delete(id) }
    }
}
