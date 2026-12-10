package hu.ait.todoaiapp.ui.screen.tododetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import hu.ait.todoaiapp.data.TodoItem
import hu.ait.todoaiapp.data.TodoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted

class TodoDetailViewModel : ViewModel() {

    private val _todoId = MutableStateFlow<String?>(null)

    val todo: StateFlow<TodoItem?> = _todoId.map { id ->
        id?.let { TodoRepository.getTodoById(it) }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    fun loadTodo(id: String) {
        _todoId.value = id
    }

    fun toggleCompletion() {
        _todoId.value?.let { id ->
            TodoRepository.toggleCompletion(id)
        }
    }

    fun deleteTodo() {
        _todoId.value?.let { id ->
            TodoRepository.deleteTodo(id)
        }
    }
}
