package cr.ac.una.lab03.core.di

import cr.ac.una.lab03.domain.repository.IExpenseRepository
import cr.ac.una.lab03.domain.repository.IBudgetRepository
import cr.ac.una.lab03.domain.usecase.expense.ObserveAllExpensesUseCase
import cr.ac.una.lab03.domain.usecase.expense.ObserveExpenseByIdUseCase
import cr.ac.una.lab03.domain.usecase.expense.AddExpenseUseCase
import cr.ac.una.lab03.domain.usecase.expense.UpdateExpenseUseCase
import cr.ac.una.lab03.domain.usecase.expense.DeleteExpenseUseCase
import cr.ac.una.lab03.domain.usecase.budget.ObserveBudgetUseCase
import cr.ac.una.lab03.domain.usecase.budget.SaveBudgetUseCase
import cr.ac.una.lab03.data.repository.FakeBudgetRepository
import cr.ac.una.lab03.data.repository.FakeExpenseRepository

class AppContainer {
    // Repositories
    val expenseRepository: IExpenseRepository = FakeExpenseRepository()
    val budgetRepository: IBudgetRepository = FakeBudgetRepository()

    // Expense UseCases
    val observeAllExpenses = ObserveAllExpensesUseCase(expenseRepository)

    val observeExpenseById = ObserveExpenseByIdUseCase(expenseRepository)

    val addExpense = AddExpenseUseCase(expenseRepository)

    val updateExpense = UpdateExpenseUseCase(expenseRepository)

    val deleteExpense = DeleteExpenseUseCase(expenseRepository)

    // Budget UseCases
    val observeBudget = ObserveBudgetUseCase(budgetRepository)

    val saveBudget = SaveBudgetUseCase(budgetRepository)
}