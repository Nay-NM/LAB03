package cr.ac.una.lab03.domain.model

data class Expense(
    val id: Long,
    val title: String,
    val amount: Double,
    val category: String,
    val date: String
)
