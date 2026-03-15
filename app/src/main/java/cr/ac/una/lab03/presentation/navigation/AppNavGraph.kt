package cr.ac.una.lab03.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import cr.ac.una.lab03.presentation.expense.list.ExpenseListScreen
import cr.ac.una.lab03.presentation.expense.detail.ExpenseDetailScreen
import cr.ac.una.lab03.presentation.expense.edit.ExpenseEditScreen
import cr.ac.una.lab03.core.di.AppContainer
import cr.ac.una.lab03.presentation.budget.edit.BudgetEditScreen

@Composable
fun AppNavGraph(container: AppContainer) {
    val nav = rememberNavController()

    NavHost(navController = nav, startDestination = Routes.LIST) {
        composable(Routes.LIST) {
            ExpenseListScreen(
                container = container,
                onAdd = { nav.navigate(Routes.edit(null)) },
                onOpen = { id -> nav.navigate(Routes.detail(id)) },
                onEdit = { id -> nav.navigate(Routes.edit(id)) },
                onBudgetEdit = { nav.navigate(Routes.BUDGET_EDIT) }
            )
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) {
            val id = it.arguments?.getLong("id") ?: return@composable

            ExpenseDetailScreen(
                container = container,
                id = id,
                onBack = { nav.popBackStack() },
                onEdit = { nav.navigate(Routes.edit(id)) }
            )
        }

        composable(
            route = Routes.EDIT,
            arguments = listOf(navArgument("id") {
                type = NavType.LongType
                defaultValue = -1L
            })
        ) {

            val raw = it.arguments?.getLong("id") ?: -1L
            val id: Long? = raw.takeIf { it > 0 }

            ExpenseEditScreen(
                container = container,
                id = id,
                onDone = { nav.popBackStack() }
            )
        }
        composable(Routes.BUDGET_EDIT) {

            BudgetEditScreen(
                container = container,
                onDone = { nav.popBackStack() }
            )
        }
    }
}
