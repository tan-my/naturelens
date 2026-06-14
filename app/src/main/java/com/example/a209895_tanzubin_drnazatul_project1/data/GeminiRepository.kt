package com.example.a209895_tanzubin_drnazatul_lab05.data

import com.example.a209895_tanzubin_drnazatul_lab05.BuildConfig
import com.example.a209895_tanzubin_drnazatul_lab05.network.GeminiContent
import com.example.a209895_tanzubin_drnazatul_lab05.network.GeminiInlineData
import com.example.a209895_tanzubin_drnazatul_lab05.network.GeminiPart
import com.example.a209895_tanzubin_drnazatul_lab05.network.GeminiRequest
import com.example.a209895_tanzubin_drnazatul_lab05.network.NetworkModule
import com.example.a209895_tanzubin_drnazatul_lab05.network.firstText

/**
 * GEMINI REPOSITORY
 * The single source of truth for AI calls — mirrors the role of PlantRepository
 * and FirestoreRepository, but for the Web API (Gemini) pillar.
 *
 * Hides Retrofit/Gemini request-building details from the ViewModel.
 */
class GeminiRepository {

    private val api = NetworkModule.geminiApi
    private val model = "gemini-2.5-flash"

    /**
     * Ask Gemini a text-only question (no image).
     * Returns the AI's text answer, or an error message starting with "Error:".
     */
    suspend fun askText(prompt: String): String {
        return try {
            val request = GeminiRequest(
                contents = listOf(
                    GeminiContent(parts = listOf(GeminiPart(text = prompt)))
                )
            )
            val response = api.generateContent(
                model = model,
                apiKey = BuildConfig.GEMINI_API_KEY,
                request = request
            )
            response.firstText()
        } catch (e: Exception) {
            "Error: ${e.localizedMessage ?: "Unable to reach Gemini API."}"
        }
    }

    /**
     * Ask Gemini a question ABOUT AN IMAGE (multimodal/vision request).
     * Used by AskAiScreen to identify a plant from a CameraX-captured photo.
     *
     * @param prompt        the text instructions/question
     * @param imageBase64   base64-encoded JPEG bytes of the captured photo (no "data:" prefix)
     */
    suspend fun askWithImage(prompt: String, imageBase64: String): String {
        return try {
            val request = GeminiRequest(
                contents = listOf(
                    GeminiContent(
                        parts = listOf(
                            GeminiPart(text = prompt),
                            GeminiPart(
                                inlineData = GeminiInlineData(
                                    mimeType = "image/jpeg",
                                    data = imageBase64
                                )
                            )
                        )
                    )
                )
            )
            val response = api.generateContent(
                model = model,
                apiKey = BuildConfig.GEMINI_API_KEY,
                request = request
            )
            response.firstText()
        } catch (e: Exception) {
            "Error: ${e.localizedMessage ?: "Unable to reach Gemini API."}"
        }
    }
}
