package cr.ac.una.lab03.data.repository

import cr.ac.una.lab03.domain.repository.IBudgetRepository
import kotlinx.coroutines.flow.MutableStateFlow
import cr.ac.una.lab03.domain.model.Budget
import kotlinx.coroutines.flow.Flow
class FakeBudgetRepository : IBudgetRepository {

    private val budget = MutableStateFlow<Budget?>(Budget(500.0))

    override fun observeBudget(): Flow<Budget?> = budget

    override suspend fun saveBudget(budget: Budget) {
        this.budget.value = budget
    }
}