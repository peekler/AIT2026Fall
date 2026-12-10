package hu.ait.todoaiapp.data

import androidx.compose.ui.graphics.Color

enum class Priority(val label: String, val colorValue: Long) {
    LOW("Low", 0xFF4CAF50),       // Green
    MEDIUM("Medium", 0xFFFF9800),  // Orange
    HIGH("High", 0xFFE53935);      // Red

    val color: Color
        get() = Color(colorValue)
}
