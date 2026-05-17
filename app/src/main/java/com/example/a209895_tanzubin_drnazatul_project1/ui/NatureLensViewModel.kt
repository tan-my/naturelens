package com.example.a209895_tanzubin_drnazatul_lab05.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.a209895_tanzubin_drnazatul_lab05.data.PlantDatabase
import com.example.a209895_tanzubin_drnazatul_lab05.data.PlantRepository
import com.example.a209895_tanzubin_drnazatul_lab05.model.PlantData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * VIEWMODEL (upgraded with Room + Repository)
 *
 * Switched from ViewModel → AndroidViewModel so we can access
 * the Application context needed to build the Room database.
 *
 * Two data streams:
 *  1. scannedPlant  — short-term: the plant just scanned (for DetailsScreen)
 *  2. plantCollection — long-term: all saved plants from Room (for CollectionScreen)
 */
class NatureLensViewModel(application: Application) : AndroidViewModel(application) {

    // --- Dependency wiring (ViewModel creates its own repo for simplicity) ---
    private val repository: PlantRepository by lazy {
        val dao = PlantDatabase.getInstance(application).plantDao()
        PlantRepository(dao)
    }

    // --- 1. Short-term memory: the last scanned plant (in-memory only) ---
    private val _scannedPlant = MutableStateFlow(PlantData())
    val scannedPlant: StateFlow<PlantData> = _scannedPlant.asStateFlow()

    // --- 2. Long-term memory: full collection streamed from Room ---
    //
    // stateIn() converts the cold Flow from the repository into a hot StateFlow
    // that the Compose UI can collect safely.
    //
    // SharingStarted.WhileSubscribed(5_000) keeps the DB query alive for 5 s
    // after the last collector disappears (survives screen rotations without
    // re-querying).
    val plantCollection: StateFlow<List<PlantData>> = repository.allPlants
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    /**
     * Called by ScannerScreen when a scan completes.
     * Updates the short-term state AND persists to Room via the repository.
     */
    fun setScannedPlant(plant: PlantData) {
        _scannedPlant.value = plant

        // Launch a coroutine to do the (suspend) DB insert off the main thread.
        viewModelScope.launch {
            repository.addPlant(plant)
        }
    }

    /**
     * Remove a specific plant from the persistent collection.
     */
    fun deletePlant(plant: PlantData) {
        viewModelScope.launch {
            repository.deletePlant(plant)
        }
    }

    /**
     * Wipe all saved plants (e.g. for a "Reset Progress" button on ProfileScreen).
     */
    fun clearCollection() {
        viewModelScope.launch {
            repository.clearAll()
        }
    }
}