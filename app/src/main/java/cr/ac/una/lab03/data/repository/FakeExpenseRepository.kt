package cr.ac.una.lab03.data.repository

import cr.ac.una.lab03.domain.repository.IExpenseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import cr.ac.una.lab03.domain.model.Expense
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeExpenseRepository : IExpenseRepository {

    private val expenses = MutableStateFlow(
        listOf(
            Expense(1, "Supermercado", 45.0, "Comida", "10/03/2026"),
            Expense(2, "Uber", 8.0, "Transporte", "11/03/2026"),
            Expense(3, "Café", 3.5, "Comida", "12/03/2026")
        )
    )

    private var nextId: Long = 4L

    override fun observeAllExpenses(): Flow<List<Expense>> = expenses

    override fun observeExpenseById(id: Long): Flow<Expense?> =
        expenses.map { list -> list.firstOrNull { it.id == id } }

    override suspend fun addExpense(
        title: String,
        amount: Double,
        category: String,
        date: String
    ): Long {

        val id = nextId++

        val newExpense = Expense(
            id = id,
            title = title.trim(),
            amount = amount,
            category = category.trim(),
            date = date.trim()
        )

        expenses.update { it + newExpense }

        return id
    }

    override suspend fun updateExpense(
        id: Long,
        title: String,
        amount: Double,
        category: String,
        date: String
    ): Boolean {

        var updated = false

        expenses.update { list ->
            list.map { expense ->
                if (expense.id == id) {
                    updated = true
                    expense.copy(
                        title = title.trim(),
                        amount = amount,
                        category = category.trim(),
                        date = date.trim()
                    )
                } else {
                    expense
                }
            }
        }

        return updated
    }

    override suspend fun deleteExpense(id: Long): Boolean {

        val before = expenses.value.size

        expenses.update { list ->
            list.filterNot { it.id == id }
        }

        return expenses.value.size != before
    }
}