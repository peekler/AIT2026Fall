package hu.ait.genaidemo.ui.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.FunctionDeclaration
import com.google.firebase.ai.type.FunctionResponsePart
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.HarmBlockThreshold
import com.google.firebase.ai.type.HarmCategory
import com.google.firebase.ai.type.SafetySetting
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.mlkit.genai.agent.Agent
import com.google.mlkit.genai.agent.AgentRunner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class GenAIViewModel: ViewModel() {

    // Configure the agent with system instructions
    val agent = Agent.builder()
        .setInstructions("You are a helpful on-device assistant.")
        .build()

    // Create the runner to execute prompts
    val runner = AgentRunner(agent)

    // Define the tool declaration so the model knows what it does and what arguments it needs
    private val getWeatherTool = FunctionDeclaration(
        name = "getWeather",
        description = "Get the current weather conditions for a specified city.",
        parameters = mapOf(
            "cityName" to Schema.string("The name of the city (e.g. Budapest, Boston).")
        )
    )

    private val generativeModel = Firebase.ai(backend = GenerativeBackend.googleAI())
        .generativeModel(
            modelName = "gemini-3.5-flash-lite",
            systemInstruction = content {
                text("You are a helpful assistant who ends with the response always with a question.")
            },
            generationConfig = generationConfig {
                temperature = 0.7f
                topK = 32
                topP = 0.9f
                maxOutputTokens = 4096
            },
            safetySettings = listOf(
                SafetySetting(HarmCategory.HARASSMENT, HarmBlockThreshold.ONLY_HIGH),
                SafetySetting(HarmCategory.HATE_SPEECH, HarmBlockThreshold.MEDIUM_AND_ABOVE),
                SafetySetting(HarmCategory.DANGEROUS_CONTENT, HarmBlockThreshold.MEDIUM_AND_ABOVE),
                SafetySetting(HarmCategory.SEXUALLY_EXPLICIT, HarmBlockThreshold.MEDIUM_AND_ABOVE),
            ),
            // Provide the tool declaration to the model here
            tools = listOf(
                Tool.functionDeclarations(listOf(getWeatherTool)))
        )

    private val _textGenerationResult = MutableStateFlow<String?>(null)
    val textGenerationResult = _textGenerationResult.asStateFlow()

    // Your local app function that actually performs the work (fetches data, queries a DB, etc.)
    private fun getWeather(cityName: String): String {
        return when (cityName.lowercase()) {
            "budapest" -> "21°C, Sunny and pleasant"
            "boston" -> "15°C, Partly Cloudy"
            else -> "22°C, Clear skies"
        }
    }

    fun generateStory(prompt: String = "List the the key topics of the Mobile course at Aquincum Institute of Technology") {
        _textGenerationResult.value = "Generating..."
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val result = generativeModel.generateContent(prompt)
                _textGenerationResult.value = result.text
            } catch (e: Exception) {
                _textGenerationResult.value = "Error: ${e.message}"
            }
        }
    }

    fun askWithTool(prompt: String = "What is the weather in Budapest?") {
        _textGenerationResult.value = "Thinking..."
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Function calling requires multi-turn chat
                val chat = generativeModel.startChat()
                val response = chat.sendMessage(prompt)

                // Check if the model requested our 'getWeather' function
                val weatherCall = response.functionCalls.find {
                    it.name == "getWeather" }

                if (weatherCall != null) {
                    _textGenerationResult.value = "Using tool: ${weatherCall.name}"

                    // Extract arguments provided by the model
                    val cityName = weatherCall.args["cityName"]?.jsonPrimitive?.content ?: "Unknown"

                    // Execute your local function
                    val weatherResult = getWeather(cityName)

                    // Send the function result back to the model
                    val finalResponse = chat.sendMessage(content("user") {
                        part(FunctionResponsePart("getWeather", buildJsonObject {
                            put("result", weatherResult)
                        }))
                    })

                    _textGenerationResult.value = finalResponse.text
                } else {
                    // If no tool was needed, just show the direct text response
                    _textGenerationResult.value = response.text
                }
            } catch (e: Exception) {
                _textGenerationResult.value = "Error: ${e.message}"
            }
        }
    }
}

