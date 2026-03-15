package cr.ac.una.lab03.domain.usecase.expense

import cr.ac.una.lab03.domain.repository.IExpenseRepository

class AddExpenseUseCase (private val repository: IExpenseRepository) {
    suspend operator fun invoke(title: String, amount: Double, category: String, date: String): Long=
        repository.addExpense(title, amount, category, date)
}