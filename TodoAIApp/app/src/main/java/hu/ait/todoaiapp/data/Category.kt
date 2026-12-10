package hu.ait.todoaiapp.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Work
import androidx.compose.ui.graphics.vector.ImageVector

enum class Category(val label: String, val icon: ImageVector) {
    WORK("Work", Icons.Default.Work),
    PERSONAL("Personal", Icons.Default.Person),
    SHOPPING("Shopping", Icons.Default.ShoppingCart),
    HEALTH("Health", Icons.Default.FitnessCenter),
    STUDY("Study", Icons.Default.Book),
    OTHER("Other", Icons.Default.Folder)
}
