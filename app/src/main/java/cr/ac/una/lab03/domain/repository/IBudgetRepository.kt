package cr.ac.una.lab03.domain.repository

import cr.ac.una.lab03.domain.model.Budget
import kotlinx.coroutines.flow.Flow

interface IBudgetRepository {

    suspend fun getBudget(): Budget?

    suspend fun updateBudget(monthlyBudget: Double): Budget
}