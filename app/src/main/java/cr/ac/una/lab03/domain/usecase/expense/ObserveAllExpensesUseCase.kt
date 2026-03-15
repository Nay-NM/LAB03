package cr.ac.una.lab03.domain.usecase.expense

import cr.ac.una.lab03.domain.repository.IExpenseRepository
import kotlinx.coroutines.flow.Flow
import cr.ac.una.lab03.domain.model.Expense

class ObserveAllExpensesUseCase (private val repository: IExpenseRepository){
    operator fun invoke(): Flow<List<Expense>> = repository.observeAllExpenses()
}