package com.farhad.expensetracker.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import com.farhad.expensetracker.android.ui.ExpenseViewModel
import com.farhad.expensetracker.android.ui.edit.EditExpenseScreen
import com.farhad.expensetracker.android.ui.home.HomeScreen
import com.farhad.expensetracker.android.ui.theme.ExpenseTrackerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ExpenseTrackerTheme {
                ExpenseTrackerApp()
            }
        }
    }
}

/** Simple two-screen navigation: the list, or the add/edit form. */
private const val NO_SCREEN = -2L
private const val NEW_EXPENSE = -1L

@Composable
fun ExpenseTrackerApp(viewModel: ExpenseViewModel = viewModel()) {
    val homeState by viewModel.homeState.collectAsState()
    // NO_SCREEN = list, NEW_EXPENSE = add form, any other value = edit that expense id
    var editingId by rememberSaveable { mutableStateOf(NO_SCREEN) }

    if (editingId == NO_SCREEN) {
        HomeScreen(
            state = homeState,
            onPreviousMonth = viewModel::previousMonth,
            onNextMonth = viewModel::nextMonth,
            onAddExpense = { editingId = NEW_EXPENSE },
            onExpenseClick = { id -> editingId = id }
        )
    } else {
        val existing = if (editingId == NEW_EXPENSE) null else viewModel.findExpense(editingId)
        BackHandler { editingId = NO_SCREEN }
        EditExpenseScreen(
            existing = existing,
            onBack = { editingId = NO_SCREEN },
            onSave = { amount, description, category, date ->
                viewModel.save(existing?.id, amount, description, category, date)
            },
            onDelete = {
                existing?.let { viewModel.delete(it.id) }
                editingId = NO_SCREEN
            }
        )
    }
}
