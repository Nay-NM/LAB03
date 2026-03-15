package cr.ac.una.lab03.presentation.budget.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import cr.ac.una.lab03.domain.usecase.budget.ObserveBudgetUseCase
import cr.ac.una.lab03.domain.usecase.budget.SaveBudgetUseCase
import cr.ac.una.lab03.domain.model.Budget

data class BudgetEditUiState(
    val amount: String = "",
    val canSave: Boolean = false
)

class BudgetEditViewModel(
    private val observeBudget: ObserveBudgetUseCase,
    private val saveBudget: SaveBudgetUseCase
) : ViewModel() {

    private val amount = MutableStateFlow("")

    val uiState: StateFlow<BudgetEditUiState> =
        combine(amount, observeBudget()) { a, budget ->

            val value = if (a.isBlank() && budget != null) {
                budget.monthlyBudget.toString()
            } else {
                a
            }

            BudgetEditUiState(
                amount = value,
                canSave = value.isNotBlank()
            )

        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            BudgetEditUiState()
        )

    fun onAmountChange(v: String) {
        amount.value = v
    }

    fun save(onDone: () -> Unit) {

        viewModelScope.launch {

            val value = amount.value.toDoubleOrNull() ?: return@launch

            saveBudget(Budget(value))

            onDone()
        }
    }
}