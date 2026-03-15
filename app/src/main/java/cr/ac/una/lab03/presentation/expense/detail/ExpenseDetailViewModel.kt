package cr.ac.una.lab03.presentation.expense.detail

import cr.ac.una.lab03.domain.model.Expense
import cr.ac.una.lab03.domain.usecase.expense.ObserveExpenseByIdUseCase
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted

data class ExpenseDetailUiState(val expense: Expense? = null)

class ExpenseDetailViewModel(
    id: Long, observeById: ObserveExpenseByIdUseCase
) : ViewModel() {

    val uiState: StateFlow<ExpenseDetailUiState> =
        observeById(id)
            .map { ExpenseDetailUiState(it) }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                ExpenseDetailUiState()
            )
}