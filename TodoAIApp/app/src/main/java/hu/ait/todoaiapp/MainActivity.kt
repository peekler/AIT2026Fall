package hu.ait.todoaiapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import hu.ait.todoaiapp.navigation.TodoNavGraph
import hu.ait.todoaiapp.ui.theme.TodoAIAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TodoAIAppTheme {
                TodoNavGraph()
            }
        }
    }
}
