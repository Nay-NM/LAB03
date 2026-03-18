package cr.ac.una.lab03.domain.usecase.expense

import cr.ac.una.lab03.domain.repository.IExpenseRepository
import cr.ac.una.lab03.domain.model.Expense
import javax.inject.Inject
class UpdateExpenseUseCase @Inject constructor(private val repository: IExpenseRepository){
    suspend operator fun invoke(
        id: Long,
        title: String,
        amount: Double,
        category: String,
        date: String
    ) = repository.updateExpense(id, title, amount, category, date)
}