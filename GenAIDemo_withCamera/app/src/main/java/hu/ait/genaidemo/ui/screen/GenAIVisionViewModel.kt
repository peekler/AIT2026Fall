package hu.ait.genaidemo.ui.screen

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content


class GenAIVisionViewModel : ViewModel() {
    private val _uiState: MutableStateFlow<VisionUIState> =
        MutableStateFlow(VisionUIState.Initial)
    val uiState: StateFlow<VisionUIState> =
        _uiState.asStateFlow()

    private val generativeModel = Firebase.ai(backend = GenerativeBackend.googleAI())
        .generativeModel("gemini-3.5-flash-lite")

    fun sendPrompt(
        bitmap: Bitmap,
        prompt: String
    ) {
        _uiState.value = VisionUIState.Loading

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = generativeModel.generateContent(
                    content {
                        image(bitmap)
                        text(prompt)
                    }
                )
                response.text?.let { outputContent ->
                    _uiState.value = VisionUIState.Success(outputContent)
                }
            } catch (e: Exception) {
                _uiState.value = VisionUIState.Error(e.localizedMessage ?: "")
            }
        }
    }
}


sealed interface VisionUIState {
    object Initial : VisionUIState
    object Loading : VisionUIState
    data class Success(val outputText: String) : VisionUIState
    data class Error(val errorMessage: String) : VisionUIState
}