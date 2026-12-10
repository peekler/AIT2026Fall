package hu.ait.todoaiapp.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import hu.ait.todoaiapp.ui.screen.addtodo.AddTodoScreen
import hu.ait.todoaiapp.ui.screen.summary.SummaryScreen
import hu.ait.todoaiapp.ui.screen.tododetail.TodoDetailScreen
import hu.ait.todoaiapp.ui.screen.todolist.TodoListScreen

@Composable
fun TodoNavGraph(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.TodoList.route
    ) {
        composable(Screen.TodoList.route) {
            TodoListScreen(
                onNavigateToAdd = {
                    navController.navigate(Screen.AddTodo.route)
                },
                onNavigateToDetail = { todoId ->
                    navController.navigate(Screen.TodoDetail.createRoute(todoId))
                },
                onNavigateToSummary = {
                    navController.navigate(Screen.Summary.route)
                }
            )
        }

        composable(Screen.AddTodo.route) {
            AddTodoScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Screen.TodoDetail.route,
            arguments = listOf(
                navArgument("todoId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val todoId = backStackEntry.arguments?.getString("todoId") ?: ""
            TodoDetailScreen(
                todoId = todoId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Summary.route) {
            SummaryScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
