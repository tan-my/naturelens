package com.example.a209895_tanzubin_drnazatul_lab05.network

/**
 * GEMINI API DATA MODELS
 * Mirrors the JSON structure required by the Gemini "generateContent" REST endpoint:
 * https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent
 *
 * These are plain data classes used by Gson (via Retrofit's GsonConverterFactory)
 * to serialize requests and deserialize responses.
 */

// ---------- REQUEST ----------

data class GeminiRequest(
    val contents: List<GeminiContent>
)

data class GeminiContent(
    val role: String = "user",
    val parts: List<GeminiPart>
)

/**
 * A "part" of a message. Either:
 *  - text: a plain text prompt, OR
 *  - inlineData: a base64-encoded image (for vision/multimodal requests)
 *
 * Only one of [text] or [inlineData] should be set per part.
 */
data class GeminiPart(
    val text: String? = null,
    val inlineData: GeminiInlineData? = null
)

data class GeminiInlineData(
    val mimeType: String,   // e.g. "image/jpeg"
    val data: String        // base64-encoded image bytes (no data: prefix)
)

// ---------- RESPONSE ----------

data class GeminiResponse(
    val candidates: List<GeminiCandidate>? = null
)

data class GeminiCandidate(
    val content: GeminiContent? = null
)

/**
 * Convenience extension to pull the first text answer out of a Gemini response,
 * since the JSON nesting (candidates -> content -> parts -> text) is verbose.
 */
fun GeminiResponse.firstText(): String {
    return candidates
        ?.firstOrNull()
        ?.content
        ?.parts
        ?.firstOrNull { it.text != null }
        ?.text
        ?: "No response from AI."
}
