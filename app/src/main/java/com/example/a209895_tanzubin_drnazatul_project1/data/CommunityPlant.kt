package com.example.a209895_tanzubin_drnazatul_lab05.data

/**
 * FIRESTORE DATA MODEL
 * Represents a plant shared to the community cloud.
 * Different from PlantEntity (Room) — this is for Firestore only.
 * No @Entity annotation needed — Firestore is NoSQL, not SQLite.
 */
data class CommunityPlant(
    val id: String = "",              // Firestore auto-generates this
    val name: String = "",
    val description: String = "",
    val sharedBy: String = "",        // who shared it
    val timestamp: Long = 0L          // when it was shared
)