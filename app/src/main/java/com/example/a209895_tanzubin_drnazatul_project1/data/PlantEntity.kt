package com.example.a209895_tanzubin_drnazatul_lab05.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * ROOM ENTITY
 * Represents a single row in the "plant_collection" table.
 * Maps directly to PlantData but is owned by the data layer.
 */
@Entity(tableName = "plant_collection")
data class PlantEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val description: String,
    val history: String,
    val appearance: String,
    val biology: String,
    val imageResId: Int,
    // NEW: file path to a camera-captured photo. Null for drawable-based plants.
    val imagePath: String? = null
)
