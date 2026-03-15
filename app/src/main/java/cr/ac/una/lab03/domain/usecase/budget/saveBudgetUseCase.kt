package cr.ac.una.lab03.domain.usecase.budget

import cr.ac.una.lab03.domain.repository.IBudgetRepository
import cr.ac.una.lab03.domain.model.Budget

class SaveBudgetUseCase(private val repository: IBudgetRepository) {
    suspend operator fun invoke(budget: Budget) {
        repository.saveBudget(budget)
    }
}