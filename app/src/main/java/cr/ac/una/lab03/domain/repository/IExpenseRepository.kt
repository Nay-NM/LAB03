package cr.ac.una.lab03.domain.repository

import cr.ac.una.lab03.domain.model.Expense
import kotlinx.coroutines.flow.Flow

interface IExpenseRepository {

    suspend fun getAll(): List<Expense>

    suspend fun getById(id: Long): Expense?

    suspend fun addExpense(
        title: String,
        amount: Double,
        category: String,
        date: String
    ): Expense

    suspend fun updateExpense(
        id: Long,
        title: String,
        amount: Double,
        category: String,
        date: String
    ): Expense

    suspend fun deleteExpense(id: Long): Boolean
}