package com.example.a209895_tanzubin_drnazatul_lab05.network

import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

/**
 * RETROFIT SERVICE INTERFACE
 * Defines the HTTP call to Gemini's generateContent endpoint.
 *
 * Retrofit generates the actual HTTP implementation at runtime based on
 * these annotations — this is the "Web API" pillar of Project 2.
 */
interface GeminiApiService {

    /**
     * POST https://generativelanguage.googleapis.com/v1beta/models/{model}:generateContent
     *
     * @param model     the Gemini model name, e.g. "gemini-2.5-flash"
     * @param apiKey    sent via the x-goog-api-key header (required by Gemini's REST API)
     * @param request   the prompt + optional image, wrapped in GeminiRequest
     */
    @POST("v1beta/models/{model}:generateContent")
    suspend fun generateContent(
        @Path("model") model: String,
        @Header("x-goog-api-key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}
