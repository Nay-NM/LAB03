package cr.ac.una.lab03.presentation.budget.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import cr.ac.una.lab03.domain.model.Budget
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import cr.ac.una.lab03.domain.usecase.budget.GetBudgetUseCase
import cr.ac.una.lab03.domain.usecase.budget.UpdateBudgetUseCase

data class BudgetEditUiState(
    val amount: String = "",
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val canSave: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class BudgetEditViewModel @Inject constructor(
    private val getBudget: GetBudgetUseCase,
    private val updateBudget: UpdateBudgetUseCase
) : ViewModel() {

    private val amount = MutableStateFlow("")
    private val isLoading = MutableStateFlow(true)
    private val isSaving = MutableStateFlow(false)
    private val error = MutableStateFlow<String?>(null)

    val uiState: StateFlow<BudgetEditUiState> =
        combine(amount, isLoading, isSaving, error) { a, loading, saving, err ->

            val canSave =
                a.isNotBlank() &&
                        a.toDoubleOrNull() != null &&
                        !loading &&
                        !saving

            BudgetEditUiState(
                amount = a,
                isLoading = loading,
                isSaving = saving,
                canSave = canSave,
                error = err
            )

        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            BudgetEditUiState(isLoading = true)
        )

    init {
        loadBudget()
    }

    private fun loadBudget() {
        viewModelScope.launch {
            isLoading.value = true
            error.value = null

            try {
                val budget = getBudget()
                amount.value = budget?.monthlyBudget?.toString() ?: ""
            } catch (e: Exception) {
                error.value = e.message
            } finally {
                isLoading.value = false
            }
        }
    }

    fun onAmountChange(v: String) {
        amount.value = v
    }

    fun save(onDone: () -> Unit) {
        viewModelScope.launch {
            isSaving.value = true
            error.value = null

            try {
                val value = amount.value.toDoubleOrNull() ?: return@launch
                updateBudget(value)
                onDone()
            } catch (e: Exception) {
                error.value = e.message
            } finally {
                isSaving.value = false
            }
        }
    }
}