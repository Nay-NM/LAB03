package cr.ac.una.lab03.domain.repository

import cr.ac.una.lab03.domain.model.Expense
import kotlinx.coroutines.flow.Flow

interface IExpenseRepository {
    fun observeAllExpenses(): Flow<List<Expense>>

    fun observeExpenseById(id: Long): Flow<Expense?>

    suspend fun addExpense(title: String, amount: Double, category: String, date: String): Long

    suspend fun updateExpense(id: Long, title: String, amount: Double, category: String, date: String): Boolean

    suspend fun deleteExpense(id: Long):Boolean
}