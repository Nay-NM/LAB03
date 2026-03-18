package cr.ac.una.lab03.presentation.expense.detail

import cr.ac.una.lab03.domain.model.Expense
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cr.ac.una.lab03.domain.usecase.expense.GetExpenseByIdUseCase

data class ExpenseDetailUiState(
    val isLoading: Boolean = true,
    val expense: Expense? = null,
    val error: String? = null
)

@HiltViewModel
class ExpenseDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getExpenseById: GetExpenseByIdUseCase
) : ViewModel() {

    private val id: Long = checkNotNull(savedStateHandle["id"])

    private val _uiState = MutableStateFlow(ExpenseDetailUiState())
    val uiState: StateFlow<ExpenseDetailUiState> = _uiState.asStateFlow()

    init {
        loadExpense()
    }

    private fun loadExpense() {
        viewModelScope.launch {
            _uiState.value = ExpenseDetailUiState(isLoading = true)

            try {
                val expense = getExpenseById(id)

                _uiState.value = ExpenseDetailUiState(
                    isLoading = false,
                    expense = expense,
                    error = null
                )

            } catch (e: Exception) {
                _uiState.value = ExpenseDetailUiState(
                    isLoading = false,
                    expense = null,
                    error = e.message ?: "Error al cargar el gasto"
                )
            }
        }
    }
}