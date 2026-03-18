package cr.ac.una.lab03.presentation.expense.list

import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cr.ac.una.lab03.domain.model.Expense
import cr.ac.una.lab03.domain.usecase.expense.GetAllExpensesUseCase
import cr.ac.una.lab03.domain.usecase.expense.DeleteExpenseUseCase
import cr.ac.una.lab03.domain.usecase.budget.GetBudgetUseCase
data class ExpenseListUiState(
    val isLoading: Boolean = false,
    val query: String = "",
    val items: List<Expense> = emptyList(),
    val budget: Double = 0.0,
    val spent: Double = 0.0,
    val remaining: Double = 0.0,
    val error: String? = null
)

@HiltViewModel
class ExpenseListViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val getAllExpenses: GetAllExpensesUseCase,
    private val deleteExpense: DeleteExpenseUseCase,
    private val getBudget: GetBudgetUseCase
) : ViewModel() {

    companion object {
        private const val KEY_QUERY = "query"
    }

    private val query = savedStateHandle.getStateFlow(KEY_QUERY, "")
    private val expenses = MutableStateFlow<List<Expense>>(emptyList())
    private val budget = MutableStateFlow(0.0)
    private val isLoading = MutableStateFlow(true)
    private val error = MutableStateFlow<String?>(null)

    val uiState: StateFlow<ExpenseListUiState> =
        combine(query, expenses, budget, isLoading, error) { q, list, bud, loading, err ->

            val filtered = if (q.isBlank()) {
                list
            } else {
                val qq = q.lowercase().trim()
                list.filter {
                    it.title.lowercase().contains(qq) ||
                            it.category.lowercase().contains(qq)
                }
            }

            val spent = filtered.sumOf { it.amount }
            val remaining = bud - spent

            ExpenseListUiState(
                isLoading = loading,
                query = q,
                items = filtered,
                budget = bud,
                spent = spent,
                remaining = remaining,
                error = err
            )
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            ExpenseListUiState(isLoading = true)
        )

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            isLoading.value = true
            error.value = null

            try {
                expenses.value = getAllExpenses()
                budget.value = getBudget()?.monthlyBudget ?: 0.0
            } catch (e: Exception) {
                error.value = e.message
            } finally {
                isLoading.value = false
            }
        }
    }

    fun onQueryChange(value: String) {
        savedStateHandle[KEY_QUERY] = value
    }

    fun delete(id: Long) {
        viewModelScope.launch {
            try {
                deleteExpense(id)
                loadData()
            } catch (e: Exception) {
                error.value = e.message
            }
        }
    }
}