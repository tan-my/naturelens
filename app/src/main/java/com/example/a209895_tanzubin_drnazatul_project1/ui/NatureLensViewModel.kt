package com.example.a209895_tanzubin_drnazatul_lab05.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.a209895_tanzubin_drnazatul_lab05.data.CommunityPlant
import com.example.a209895_tanzubin_drnazatul_lab05.data.FirestoreRepository
import com.example.a209895_tanzubin_drnazatul_lab05.data.PlantDatabase
import com.example.a209895_tanzubin_drnazatul_lab05.data.PlantRepository
import com.example.a209895_tanzubin_drnazatul_lab05.model.PlantData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NatureLensViewModel(application: Application) : AndroidViewModel(application) {

    // --- Room Repository ---
    private val repository: PlantRepository by lazy {
        val dao = PlantDatabase.getInstance(application).plantDao()
        PlantRepository(dao)
    }

    // --- Firestore Repository ---
    private val firestoreRepository = FirestoreRepository()

    // --- Short term memory ---
    private val _scannedPlant = MutableStateFlow(PlantData())
    val scannedPlant: StateFlow<PlantData> = _scannedPlant.asStateFlow()

    // --- Room collection stream ---
    val plantCollection: StateFlow<List<PlantData>> = repository.allPlants
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    // --- Firestore community stream ---
    val communityPlants: StateFlow<List<CommunityPlant>> = firestoreRepository
        .getCommunityPlants()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    // --- Room functions ---

    fun setScannedPlant(plant: PlantData) {
        _scannedPlant.value = plant
        viewModelScope.launch {
            repository.addPlant(plant)
        }
    }

    fun deletePlant(plant: PlantData) {
        viewModelScope.launch {
            repository.deletePlant(plant)
        }
    }

    fun clearCollection() {
        viewModelScope.launch {
            repository.clearAll()
        }
    }

    // THIS is the missing function
    fun updatePlant(original: PlantData, updated: PlantData) {
        viewModelScope.launch {
            repository.updatePlant(original, updated)
        }
    }

    // --- Firestore functions ---

    fun sharePlantToCommunity(plant: PlantData, sharedBy: String) {
        viewModelScope.launch {
            val communityPlant = CommunityPlant(
                name = plant.name,
                description = plant.description,
                sharedBy = sharedBy,
                timestamp = System.currentTimeMillis()
            )
            firestoreRepository.sharePlant(communityPlant)
        }
    }

    fun deleteCommunityPlant(plantId: String) {
        viewModelScope.launch {
            firestoreRepository.deleteCommunityPlant(plantId)
        }
    }
}