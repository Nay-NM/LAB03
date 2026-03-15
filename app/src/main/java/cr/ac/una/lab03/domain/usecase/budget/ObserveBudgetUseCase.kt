package cr.ac.una.lab03.domain.usecase.budget

import cr.ac.una.lab03.domain.repository.IBudgetRepository
import cr.ac.una.lab03.domain.model.Budget
import kotlinx.coroutines.flow.Flow

class ObserveBudgetUseCase (private val repository: IBudgetRepository){
    operator fun invoke(): Flow<Budget?> = repository.observeBudget()
}