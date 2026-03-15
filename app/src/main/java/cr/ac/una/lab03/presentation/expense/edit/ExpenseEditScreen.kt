package cr.ac.una.lab03.presentation.expense.edit

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import cr.ac.una.lab03.core.di.AppContainer
import androidx.compose.runtime.remember
import androidx.compose.runtime.collectAsState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.unit.dp
import androidx.compose.material3.OutlinedTextField
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.Arrangement
import cr.ac.una.lab03.presentation.expense.list.ExpenseRow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseEditScreen(
    container: AppContainer,
    id: Long?,
    onDone: () -> Unit
) {

    val viewModel = remember(id) {

        ExpenseEditViewModel(
            id = id,
            observeById = container.observeExpenseById,
            add = container.addExpense,
            update = container.updateExpense
        )
    }

    val state by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (state.isEdit) "Editar gasto" else "Nuevo gasto")
                }
            )
        }
    ) { pad ->

        Column(
            Modifier
                .padding(pad)
                .fillMaxSize()
                .padding(16.dp)
        ) {

            OutlinedTextField(
                value = state.title,
                onValueChange = viewModel::onTitleChange,
                label = { Text("Nombre") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = state.amount,
                onValueChange = viewModel::onAmountChange,
                label = { Text("Monto") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = state.category,
                onValueChange = viewModel::onCategoryChange,
                label = { Text("Categoría") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = state.date,
                onValueChange = viewModel::onDateChange,
                label = { Text("Fecha") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = { viewModel.save(onDone) },
                enabled = state.canSave,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar gasto")
            }
        }
    }
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun ExpenseListScreen(
        container: AppContainer,
        onAdd: () -> Unit,
        onOpen: (Long) -> Unit,
        onEdit: (Long) -> Unit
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
            topBar = { TopAppBar(title = { Text("Presupuesto") }) },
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
}