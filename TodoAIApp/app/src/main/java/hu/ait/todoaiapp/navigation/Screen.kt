package hu.ait.todoaiapp.navigation

sealed class Screen(val route: String) {
    object TodoList : Screen("todo_list")
    object AddTodo : Screen("add_todo")
    object TodoDetail : Screen("todo_detail/{todoId}") {
        fun createRoute(todoId: String) = "todo_detail/$todoId"
    }
    object Summary : Screen("summary")
}
