package cr.ac.una.lab03.presentation.expense.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import cr.ac.una.lab03.domain.model.Expense
import cr.ac.una.lab03.domain.usecase.expense.ObserveAllExpensesUseCase
import cr.ac.una.lab03.domain.usecase.budget.ObserveBudgetUseCase
import cr.ac.una.lab03.domain.usecase.expense.DeleteExpenseUseCase

data class ExpenseListUiState(
    val items: List<Expense> = emptyList(),
    val budget: Double = 0.0,
    val spent: Double = 0.0,
    val remaining: Double = 0.0
)

class ExpenseListViewModel(
    observeExpenses: ObserveAllExpensesUseCase,
    observeBudget: ObserveBudgetUseCase,
    private val deleteExpense: DeleteExpenseUseCase
) : ViewModel() {

    private val expenses = observeExpenses()
    private val budget = observeBudget()

    val uiState: StateFlow<ExpenseListUiState> =
        combine(expenses, budget) { list, bud ->

            val totalSpent = list.sumOf { it.amount }
            val monthly = bud?.monthlyBudget ?: 0.0
            val remaining = monthly - totalSpent

            ExpenseListUiState(
                items = list,
                budget = monthly,
                spent = totalSpent,
                remaining = remaining
            )

        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            ExpenseListUiState()
        )

    fun delete(id: Long) {
        viewModelScope.launch { deleteExpense(id) }
    }
}