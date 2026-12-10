package hu.ait.todoaiapp.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

object TodoRepository {
    private val _todos = MutableStateFlow<List<TodoItem>>(
        listOf(
            TodoItem(
                title = "Design Todo UI Mockups",
                description = "Create clean, responsive Material 3 layout for Android app",
                isCompleted = true,
                priority = Priority.HIGH,
                category = Category.WORK,
                dueDate = "Today"
            ),
            TodoItem(
                title = "Buy groceries for dinner",
                description = "Milk, Eggs, Fresh Vegetables, Bread",
                isCompleted = false,
                priority = Priority.MEDIUM,
                category = Category.SHOPPING,
                dueDate = "Today"
            ),
            TodoItem(
                title = "Morning 5k Run",
                description = "Stamina training at the local park",
                isCompleted = false,
                priority = Priority.HIGH,
                category = Category.HEALTH,
                dueDate = "Tomorrow"
            ),
            TodoItem(
                title = "Read Android Jetpack Navigation docs",
                description = "Review type-safe navigation and viewmodel scoping",
                isCompleted = false,
                priority = Priority.LOW,
                category = Category.STUDY,
                dueDate = "Oct 28"
            ),
            TodoItem(
                title = "Call Mom",
                description = "Catch up and plan weekend visit",
                isCompleted = true,
                priority = Priority.MEDIUM,
                category = Category.PERSONAL,
                dueDate = "Yesterday"
            )
        )
    )

    val todos: StateFlow<List<TodoItem>> = _todos.asStateFlow()

    fun addTodo(item: TodoItem) {
        _todos.update { current -> listOf(item) + current }
    }

    fun toggleCompletion(id: String) {
        _todos.update { list ->
            list.map { item ->
                if (item.id == id) item.copy(isCompleted = !item.isCompleted) else item
            }
        }
    }

    fun deleteTodo(id: String) {
        _todos.update { list ->
            list.filterNot { it.id == id }
        }
    }

    fun getTodoById(id: String): TodoItem? {
        return _todos.value.find { it.id == id }
    }

    fun updateTodo(updated: TodoItem) {
        _todos.update { list ->
            list.map { item ->
                if (item.id == updated.id) updated else item
            }
        }
    }
}
