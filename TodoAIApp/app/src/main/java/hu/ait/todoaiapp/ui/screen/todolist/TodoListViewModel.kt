package hu.ait.todoaiapp.ui.screen.todolist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import hu.ait.todoaiapp.data.Category
import hu.ait.todoaiapp.data.Priority
import hu.ait.todoaiapp.data.TodoItem
import hu.ait.todoaiapp.data.TodoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted

data class TodoListUiState(
    val todos: List<TodoItem> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: Category? = null,
    val selectedPriority: Priority? = null,
    val completedCount: Int = 0,
    val totalCount: Int = 0,
    val progress: Float = 0f
)

class TodoListViewModel : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<Category?>(null)
    val selectedCategory: StateFlow<Category?> = _selectedCategory.asStateFlow()

    private val _selectedPriority = MutableStateFlow<Priority?>(null)
    val selectedPriority: StateFlow<Priority?> = _selectedPriority.asStateFlow()

    val uiState: StateFlow<TodoListUiState> = combine(
        TodoRepository.todos,
        _searchQuery,
        _selectedCategory,
        _selectedPriority
    ) { allTodos, query, category, priority ->
        val filtered = allTodos.filter { item ->
            val matchesQuery = query.isBlank() ||
                    item.title.contains(query, ignoreCase = true) ||
                    item.description.contains(query, ignoreCase = true)
            val matchesCategory = category == null || item.category == category
            val matchesPriority = priority == null || item.priority == priority
            matchesQuery && matchesCategory && matchesPriority
        }

        val total = allTodos.size
        val completed = allTodos.count { it.isCompleted }
        val progress = if (total > 0) completed.toFloat() / total else 0f

        TodoListUiState(
            todos = filtered,
            searchQuery = query,
            selectedCategory = category,
            selectedPriority = priority,
            completedCount = completed,
            totalCount = total,
            progress = progress
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TodoListUiState()
    )

    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
    }

    fun onCategorySelect(category: Category?) {
        _selectedCategory.value = if (_selectedCategory.value == category) null else category
    }

    fun onPrioritySelect(priority: Priority?) {
        _selectedPriority.value = if (_selectedPriority.value == priority) null else priority
    }

    fun toggleCompletion(id: String) {
        TodoRepository.toggleCompletion(id)
    }

    fun deleteTodo(id: String) {
        TodoRepository.deleteTodo(id)
    }
}
