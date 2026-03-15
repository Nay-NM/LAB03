package cr.ac.una.lab03.presentation.expense.edit

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cr.ac.una.lab03.domain.usecase.expense.AddExpenseUseCase
import cr.ac.una.lab03.domain.usecase.expense.ObserveExpenseByIdUseCase
import cr.ac.una.lab03.domain.usecase.expense.UpdateExpenseUseCase
import cr.ac.una.lab03.domain.model.Expense
import cr.ac.una.lab03.domain.usecase.expense.ObserveAllExpensesUseCase
import cr.ac.una.lab03.domain.usecase.budget.ObserveBudgetUseCase
import cr.ac.una.lab03.domain.usecase.expense.DeleteExpenseUseCase

data class ExpenseEditUiState(
    val isEdit: Boolean = false,
    val title: String = "",
    val amount: String = "",
    val category: String = "",
    val date: String = "",
    val canSave: Boolean = false
)

class ExpenseEditViewModel(
    private val id: Long?,
    private val observeById: ObserveExpenseByIdUseCase,
    private val add: AddExpenseUseCase,
    private val update: UpdateExpenseUseCase
) : ViewModel() {

    private val title = MutableStateFlow("")
    private val amount = MutableStateFlow("")
    private val category = MutableStateFlow("")
    private val date = MutableStateFlow("")
    private val loaded = MutableStateFlow(false)

    val uiState: StateFlow<ExpenseEditUiState> =
        combine(title, amount, category, date, loaded) { t, a, c, d, isLoaded ->

            val isEdit = id != null
            val canSave =
                t.isNotBlank() &&
                        a.isNotBlank() &&
                        c.isNotBlank() &&
                        d.isNotBlank()

            ExpenseEditUiState(
                isEdit = isEdit,
                title = t,
                amount = a,
                category = c,
                date = d,
                canSave = canSave && (isEdit.not() || isLoaded)
            )

        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            ExpenseEditUiState()
        )

    init {

        if (id != null) {

            viewModelScope.launch {

                observeById(id).collect { expense ->

                    if (expense != null && !loaded.value) {

                        title.value = expense.title
                        amount.value = expense.amount.toString()
                        category.value = expense.category
                        date.value = expense.date
                        loaded.value = true
                    }
                }
            }

        } else {

            loaded.value = true
        }
    }

    fun onTitleChange(v: String) { title.value = v }
    fun onAmountChange(v: String) { amount.value = v }
    fun onCategoryChange(v: String) { category.value = v }
    fun onDateChange(v: String) { date.value = v }

    fun save(onDone: () -> Unit) {

        viewModelScope.launch {

            val t = title.value
            val a = amount.value.toDoubleOrNull() ?: 0.0
            val c = category.value
            val d = date.value

            if (id == null)
                add(t, a, c, d)
            else
                update(id, t, a, c, d)

            onDone()
        }
    }
}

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