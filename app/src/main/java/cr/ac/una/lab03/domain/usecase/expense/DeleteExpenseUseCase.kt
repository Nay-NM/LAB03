package cr.ac.una.lab03.domain.usecase.expense

import cr.ac.una.lab03.domain.repository.IExpenseRepository
import javax.inject.Inject

class DeleteExpenseUseCase @Inject constructor(private val repository: IExpenseRepository){
    suspend operator fun invoke(id: Long): Boolean =
        repository.deleteExpense(id)
}