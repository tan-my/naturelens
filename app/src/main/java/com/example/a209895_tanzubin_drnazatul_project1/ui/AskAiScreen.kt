package com.example.a209895_tanzubin_drnazatul_lab05.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.a209895_tanzubin_drnazatul_lab05.data.GeminiRepository
import com.example.a209895_tanzubin_drnazatul_lab05.utils.ImageFileHelper
import kotlinx.coroutines.launch

/**
 * ASK AI SCREEN — WEB API INTEGRATION (Gemini)
 *
 * Screen #8. Reached only via a button on DetailsScreen ("Ask AI to Identify").
 *
 * Single Q&A flow:
 *   - If the current scanned plant has a photo (imagePath), the photo is sent
 *     to Gemini's vision endpoint along with a prompt asking it to identify the
 *     plant and describe it.
 *   - The user can also type their own follow-up question.
 *   - The AI's text response is shown in a card. The user can tap "Save to
 *     Collection" to write the AI's identification back into Room via the
 *     ViewModel.
 */
@Composable
fun AskAiScreen(
    viewModel: NatureLensViewModel,
    onNavigateBack: () -> Unit
) {
    val scannedPlant by viewModel.scannedPlant.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    val geminiRepository = remember { GeminiRepository() }

    var userQuestion by remember { mutableStateOf("") }
    var aiResponse by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var hasIdentified by remember { mutableStateOf(false) }

    val hasPhoto = !scannedPlant.imagePath.isNullOrBlank()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Ask AI",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Powered by Gemini — ask about your scanned plant",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Show the captured photo, if any
        if (hasPhoto) {
            val bitmap = remember(scannedPlant.imagePath) {
                BitmapFactory.decodeFile(scannedPlant.imagePath)
            }
            bitmap?.let {
                Image(
                    bitmap = it.asImageBitmap(),
                    contentDescription = "Scanned plant photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(16.dp))
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Primary action: identify the plant from the photo
        Button(
            enabled = !isLoading,
            onClick = {
                isLoading = true
                aiResponse = null
                coroutineScope.launch {
                    val prompt = buildString {
                        append("You are a plant identification expert for a mobile app called NatureLens. ")
                        append("Look at this photo and identify the plant species. ")
                        append("Respond in this exact format with 5 lines:\n")
                        append("Name: <common name and scientific name>\n")
                        append("Description: <one short sentence>\n")
                        append("History: <1-2 sentences about origin/cultural significance>\n")
                        append("Appearance: <1-2 sentences about how it looks>\n")
                        append("Biology: <1-2 sentences about plant family/growing conditions>")
                    }

                    val result = if (hasPhoto) {
                        val base64Image = ImageFileHelper.fileToBase64(scannedPlant.imagePath!!)
                        geminiRepository.askWithImage(prompt, base64Image)
                    } else {
                        geminiRepository.askText(
                            "Describe a commonly known plant suitable for a Malaysian garden, " +
                                "using the same 5-line format: Name, Description, History, Appearance, Biology."
                        )
                    }

                    aiResponse = result
                    hasIdentified = !result.startsWith("Error:")
                    isLoading = false
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (hasPhoto) "Identify This Plant" else "Ask AI About a Plant")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Optional free-text follow-up question
        OutlinedTextField(
            value = userQuestion,
            onValueChange = { userQuestion = it },
            label = { Text("Or ask your own question") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            enabled = !isLoading && userQuestion.isNotBlank(),
            onClick = {
                isLoading = true
                aiResponse = null
                hasIdentified = false
                coroutineScope.launch {
                    val result = if (hasPhoto) {
                        val base64Image = ImageFileHelper.fileToBase64(scannedPlant.imagePath!!)
                        geminiRepository.askWithImage(userQuestion, base64Image)
                    } else {
                        geminiRepository.askText(userQuestion)
                    }
                    aiResponse = result
                    isLoading = false
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Ask This Question")
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Loading / result area
        if (isLoading) {
            CircularProgressIndicator(modifier = Modifier.padding(16.dp))
            Text(
                "Asking Gemini...",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        aiResponse?.let { response ->
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "AI Response",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        response,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // If the AI identified the plant (5-line format), allow saving to collection
            if (hasIdentified && hasPhoto) {
                Button(
                    onClick = {
                        val parsed = parseIdentification(response)
                        val updatedPlant = scannedPlant.copy(
                            name = parsed.name.ifBlank { scannedPlant.name },
                            description = parsed.description,
                            history = parsed.history,
                            appearance = parsed.appearance,
                            biology = parsed.biology
                        )
                        viewModel.setScannedPlant(updatedPlant)
                        onNavigateBack()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Save Identification to Collection")
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = onNavigateBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Back to Details")
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

/**
 * Simple parser for the 5-line "Name: / Description: / History: / Appearance: / Biology:"
 * format requested in the identification prompt. Falls back to empty strings if a
 * line is missing — the AI response is still shown to the user regardless.
 */
private data class ParsedIdentification(
    val name: String = "",
    val description: String = "",
    val history: String = "",
    val appearance: String = "",
    val biology: String = ""
)

private fun parseIdentification(text: String): ParsedIdentification {
    fun extract(label: String): String {
        val regex = Regex("$label:\\s*(.+)", RegexOption.IGNORE_CASE)
        return regex.find(text)?.groupValues?.get(1)?.trim().orEmpty()
    }
    return ParsedIdentification(
        name = extract("Name"),
        description = extract("Description"),
        history = extract("History"),
        appearance = extract("Appearance"),
        biology = extract("Biology")
    )
}
