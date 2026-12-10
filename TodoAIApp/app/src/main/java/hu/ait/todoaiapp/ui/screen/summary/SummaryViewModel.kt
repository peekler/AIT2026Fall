package hu.ait.todoaiapp.ui.screen.summary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import hu.ait.todoaiapp.data.Category
import hu.ait.todoaiapp.data.Priority
import hu.ait.todoaiapp.data.TodoRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class SummaryUiState(
    val totalTasks: Int = 0,
    val completedTasks: Int = 0,
    val pendingTasks: Int = 0,
    val completionPercentage: Int = 0,
    val priorityBreakdown: Map<Priority, Int> = emptyMap(),
    val categoryBreakdown: Map<Category, Int> = emptyMap()
)

class SummaryViewModel : ViewModel() {

    val uiState: StateFlow<SummaryUiState> = TodoRepository.todos.map { todos ->
        val total = todos.size
        val completed = todos.count { it.isCompleted }
        val pending = total - completed
        val percentage = if (total > 0) ((completed.toFloat() / total) * 100).toInt() else 0

        val priorityMap = Priority.entries.associateWith { p ->
            todos.count { it.priority == p }
        }

        val categoryMap = Category.entries.associateWith { c ->
            todos.count { it.category == c }
        }

        SummaryUiState(
            totalTasks = total,
            completedTasks = completed,
            pendingTasks = pending,
            completionPercentage = percentage,
            priorityBreakdown = priorityMap,
            categoryBreakdown = categoryMap
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SummaryUiState()
    )
}
