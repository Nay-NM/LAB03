package cr.ac.una.lab03.presentation.expense.detail

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import cr.ac.una.lab03.core.di.AppContainer
import androidx.compose.runtime.remember
import androidx.compose.runtime.collectAsState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.getValue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseDetailScreen(
    container: AppContainer,
    id: Long,
    onBack: () -> Unit,
    onEdit: () -> Unit
) {

    val viewModel = remember(id) {
        ExpenseDetailViewModel(id, container.observeExpenseById)
    }

    val state by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle gasto") },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("Atrás") }
                },
                actions = {
                    TextButton(onClick = onEdit) { Text("Editar") }
                }
            )
        }
    ) { pad ->

        val expense = state.expense
        //val expense: Expense? = state.expense

        Column(
            Modifier
                .padding(pad)
                .fillMaxSize()
                .padding(16.dp)
        ) {

            if (expense == null) {

                Text("El gasto no existe.")

            } else {
                Text(expense.title, style = MaterialTheme.typography.headlineSmall)

                Spacer(Modifier.height(10.dp))

                Text("Monto: $${expense.amount}")

                Text("Categoría: ${expense.category}")

                Text("Fecha: ${expense.date}")
            }
        }
    }
}