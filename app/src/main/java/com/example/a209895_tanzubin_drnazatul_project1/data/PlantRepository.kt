package com.example.a209895_tanzubin_drnazatul_lab05.data

import com.example.a209895_tanzubin_drnazatul_lab05.model.PlantData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * REPOSITORY
 * The single source of truth between the ViewModel and the DAO.
 * It hides where data comes from (Room, network, cache) from the ViewModel.
 *
 * Also owns the mapping logic between:
 *   PlantData  (UI / domain model used by screens)
 *   PlantEntity (Room / database model)
 */
class PlantRepository(private val dao: PlantDao) {

    // --- Public API exposed to ViewModel ---

    /**
     * A live stream of all saved plants, mapped to the UI model.
     * Collecting this Flow in the ViewModel means the UI always stays in sync.
     */
    val allPlants: Flow<List<PlantData>> = dao.getAll().map { entities ->
        entities.map { it.toPlantData() }
    }

    /**
     * Persist a newly scanned plant.
     * Must be called from a coroutine (suspend fun).
     */
    suspend fun addPlant(plant: PlantData) {
        dao.insert(plant.toPlantEntity())
    }

    /**
     * Remove a plant from the collection.
     */
    suspend fun deletePlant(plant: PlantData) {
        // We need the id to delete — fetch by name as a best-effort lookup.
        // In a real app you would pass the id down from the UI.
        val entity = plant.toPlantEntity()
        dao.delete(entity)
    }

    /**
     * Wipe the entire collection (useful for a "reset" feature or tests).
     */
    suspend fun clearAll() {
        dao.deleteAll()
    }

    // --- Mapping helpers (kept private; only the repository cares about DB models) ---

    private fun PlantEntity.toPlantData() = PlantData(
        id          = id,
        name        = name,
        description = description,
        history     = history,
        appearance  = appearance,
        biology     = biology,
        imageResId  = imageResId
    )

    private fun PlantData.toPlantEntity() = PlantEntity(
        id          = id,
        name        = name,
        description = description,
        history     = history,
        appearance  = appearance,
        biology     = biology,
        imageResId  = imageResId
        // id is left as 0 so Room auto-generates it
    )

    suspend fun updatePlant(original: PlantData, updated: PlantData) {
        dao.updateById(
            id          = original.id,      // ← uses id now, not name
            name        = updated.name,
            description = updated.description,
            history     = updated.history
        )
    }
}