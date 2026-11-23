package hu.ait.genaidemo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import hu.ait.genaidemo.ui.screen.GenAIScreen
import hu.ait.genaidemo.ui.screen.GenAIViewModel
import hu.ait.genaidemo.ui.screen.GenerativeAIVisionScreen
import hu.ait.genaidemo.ui.theme.GenAIDemoTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import com.google.firebase.Firebase
import com.google.firebase.appcheck.appCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.initialize

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Firebase.initialize(context = this)
        Firebase.appCheck.installAppCheckProviderFactory(
            DebugAppCheckProviderFactory.getInstance(),
        )

        enableEdgeToEdge()
        setContent {
            GenAIDemoTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MainScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

enum class SubScreen { Vision, GenAI }

@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    // If your screens need params, add them here and pass through below.
) {
    var selected by rememberSaveable { mutableStateOf(SubScreen.GenAI) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                modifier = Modifier.weight(1f),
                onClick = { selected = SubScreen.GenAI },
                enabled = selected != SubScreen.GenAI
            ) {
                Text("Gen AI")
            }
            Button(
                modifier = Modifier.weight(1f),
                onClick = { selected = SubScreen.Vision },
                enabled = selected != SubScreen.Vision
            ) {
                Text("Generative AI Vision")
            }
        }

        // Content area below buttons, fills the rest of the screen
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            when (selected) {
                SubScreen.Vision -> {
                    // Replace with your real composable & parameters if needed
                    GenerativeAIVisionScreen()
                }
                SubScreen.GenAI -> {
                    // Replace with your real composable & parameters if needed
                    GenAIScreen()
                }
            }
        }
    }
}