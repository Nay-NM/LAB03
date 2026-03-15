package cr.ac.una.lab03.presentation.expense.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cr.ac.una.lab03.core.di.AppContainer
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.Color

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseListScreen(
    container: AppContainer,
    onAdd: () -> Unit,
    onOpen: (Long) -> Unit,
    onEdit: (Long) -> Unit,
    onBudgetEdit: () -> Unit
) {

    val viewModel = remember {

        ExpenseListViewModel(
            container.observeAllExpenses,
            container.observeBudget,
            container.deleteExpense
        )
    }

    val state by viewModel.uiState.collectAsState()

    val remainingColor =
        when {
            state.remaining < 0 -> Color.Red
            state.remaining < state.budget * 0.2 -> Color(0xFFFFA000)
            else -> Color(0xFF2E7D32)
        }

    Scaffold(
        topBar = { TopAppBar(
            title = { Text("Presupuesto") },
            actions = {
                IconButton(onClick = onBudgetEdit) {
                    Icon(Icons.Default.Settings, contentDescription = "Configurar presupuesto")
                }
            }
        ) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) {
                Icon(Icons.Default.Add, contentDescription = "Agregar")
            }
        }
    ) { pad ->

        Column(
            Modifier
                .padding(pad)
                .fillMaxSize()
                .padding(16.dp)
        ) {

            Text("Presupuesto: $${state.budget}")
            Text("Gastado: $${state.spent}")

            Text(
                "Disponible: $${state.remaining}",
                color = remainingColor
            )

            Spacer(Modifier.height(16.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                items(state.items, key = { it.id }) { expense ->

                    ExpenseRow(
                        expense = expense,
                        onOpen = { onOpen(expense.id) },
                        onEdit = { onEdit(expense.id) },
                        onDelete = { viewModel.delete(expense.id) }
                    )
                }
            }
        }
    }
}