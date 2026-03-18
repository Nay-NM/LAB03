package cr.ac.una.lab03.presentation.expense.edit

import androidx.lifecycle.SavedStateHandle
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cr.ac.una.lab03.domain.usecase.expense.GetExpenseByIdUseCase
import cr.ac.una.lab03.domain.usecase.expense.AddExpenseUseCase
import cr.ac.una.lab03.domain.usecase.expense.UpdateExpenseUseCase

data class ExpenseEditUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isEdit: Boolean = false,
    val title: String = "",
    val amount: String = "",
    val category: String = "",
    val date: String = "",
    val canSave: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ExpenseEditViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val getById: GetExpenseByIdUseCase,
    private val add: AddExpenseUseCase,
    private val update: UpdateExpenseUseCase
) : ViewModel() {
    private val id: Long? = savedStateHandle.get<Long>("id")?.takeIf { it > 0 }
    private val title = MutableStateFlow("")
    private val amount = MutableStateFlow("")
    private val category = MutableStateFlow("")
    private val date = MutableStateFlow("")
    private val isLoading = MutableStateFlow(id != null)
    private val isSaving = MutableStateFlow(false)
    private val error = MutableStateFlow<String?>(null)
    data class ExpenseForm(
        val title: String,
        val amount: String,
        val category: String,
        val date: String
    )

    private val formData =
        combine(title, amount, category, date) { t, a, c, d ->
            ExpenseForm(t, a, c, d)
        }

    val uiState: StateFlow<ExpenseEditUiState> =
        combine(formData, isLoading, isSaving, error) { form, loading, saving, err ->

            val (t, a, c, d) = form

            val isEdit = id != null
            val validAmount = a.toDoubleOrNull() != null

            val canSave =
                t.isNotBlank() &&
                        a.isNotBlank() &&
                        validAmount &&
                        c.isNotBlank() &&
                        d.isNotBlank() &&
                        !loading &&
                        !saving

            ExpenseEditUiState(
                isLoading = loading,
                isSaving = saving,
                isEdit = isEdit,
                title = t,
                amount = a,
                category = c,
                date = d,
                canSave = canSave,
                error = err
            )
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            ExpenseEditUiState(isLoading = id != null, isEdit = id != null)
        )

    init {
        if (id != null) loadExpense()
    }

    private fun loadExpense() {
        viewModelScope.launch {
            isLoading.value = true
            error.value = null

            try {
                val expense = getById(id!!)

                if (expense != null) {
                    title.value = expense.title
                    amount.value = expense.amount.toString()
                    category.value = expense.category
                    date.value = expense.date
                } else {
                    error.value = "Gasto no encontrado"
                }

            } catch (e: Exception) {
                error.value = e.message
            } finally {
                isLoading.value = false
            }
        }
    }

    fun onTitleChange(v: String) { title.value = v }
    fun onAmountChange(v: String) { amount.value = v }
    fun onCategoryChange(v: String) { category.value = v }
    fun onDateChange(v: String) { date.value = v }

    fun save(onDone: () -> Unit) {
        viewModelScope.launch {

            val current = uiState.value
            if (!current.canSave) return@launch

            isSaving.value = true
            error.value = null

            try {
                val a = amount.value.toDouble()

                if (id == null)
                    add(title.value, a, category.value, date.value)
                else
                    update(id, title.value, a, category.value, date.value)

                onDone()

            } catch (e: Exception) {
                error.value = e.message
            } finally {
                isSaving.value = false
            }
        }
    }
}