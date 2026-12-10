package hu.ait.todoaiapp.ui.screen.addtodo

import androidx.lifecycle.ViewModel
import hu.ait.todoaiapp.data.Category
import hu.ait.todoaiapp.data.Priority
import hu.ait.todoaiapp.data.TodoItem
import hu.ait.todoaiapp.data.TodoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class AddTodoUiState(
    val title: String = "",
    val description: String = "",
    val priority: Priority = Priority.MEDIUM,
    val category: Category = Category.PERSONAL,
    val dueDate: String = "Today",
    val titleError: String? = null
)

class AddTodoViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(AddTodoUiState())
    val uiState: StateFlow<AddTodoUiState> = _uiState.asStateFlow()

    fun onTitleChange(newTitle: String) {
        _uiState.update { it.copy(title = newTitle, titleError = null) }
    }

    fun onDescriptionChange(newDescription: String) {
        _uiState.update { it.copy(description = newDescription) }
    }

    fun onPriorityChange(newPriority: Priority) {
        _uiState.update { it.copy(priority = newPriority) }
    }

    fun onCategoryChange(newCategory: Category) {
        _uiState.update { it.copy(category = newCategory) }
    }

    fun onDueDateChange(newDueDate: String) {
        _uiState.update { it.copy(dueDate = newDueDate) }
    }

    fun saveTodo(): Boolean {
        val currentState = _uiState.value
        if (currentState.title.isBlank()) {
            _uiState.update { it.copy(titleError = "Title cannot be empty") }
            return false
        }

        val newItem = TodoItem(
            title = currentState.title.trim(),
            description = currentState.description.trim(),
            priority = currentState.priority,
            category = currentState.category,
            dueDate = currentState.dueDate
        )
        TodoRepository.addTodo(newItem)
        return true
    }
}
