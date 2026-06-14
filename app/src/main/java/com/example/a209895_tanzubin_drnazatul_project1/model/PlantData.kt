package com.example.a209895_tanzubin_drnazatul_lab05.model

// model/PlantData.kt
data class PlantData(
    val id: Int = 0,
    val name: String = "",
    val description: String = "",
    val history: String = "",
    val appearance: String = "",
    val biology: String = "",
    val imageResId: Int = 0,
    // NEW: path to a photo captured via CameraX (file:// path on internal storage).
    // If null/blank, the UI falls back to imageResId (drawable resource).
    val imagePath: String? = null
)
