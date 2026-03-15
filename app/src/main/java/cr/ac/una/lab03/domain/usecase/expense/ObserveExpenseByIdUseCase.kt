package cr.ac.una.lab03.domain.usecase.expense

import cr.ac.una.lab03.domain.repository.IExpenseRepository
import cr.ac.una.lab03.domain.model.Expense
import kotlinx.coroutines.flow.Flow

class ObserveExpenseByIdUseCase(private val repository: IExpenseRepository) {
    operator fun invoke(id: Long): Flow<Expense?> = repository.observeExpenseById(id)
}