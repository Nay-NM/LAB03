package cr.ac.una.lab03.domain.repository

import cr.ac.una.lab03.domain.model.Budget
import kotlinx.coroutines.flow.Flow

interface IBudgetRepository {
    fun observeBudget(): Flow<Budget?>
    suspend fun saveBudget(budget: Budget)
}