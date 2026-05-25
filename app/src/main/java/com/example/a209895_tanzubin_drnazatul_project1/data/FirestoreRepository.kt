package com.example.a209895_tanzubin_drnazatul_lab05.data

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * FIRESTORE REPOSITORY
 * Handles all Cloud operations.
 * Mirror of PlantRepository but for Firestore instead of Room.
 */
class FirestoreRepository {

    // Gets the Firestore instance — like PlantDatabase.getInstance()
    private val db: FirebaseFirestore = Firebase.firestore

    // The collection name in Firestore — like a table name in Room
    private val collection = db.collection("community_plants")

    /**
     * SHARE a plant to the community (Firestore CREATE)
     * Equivalent to dao.insert() in Room
     */
    suspend fun sharePlant(plant: CommunityPlant) {
        collection.add(plant).await()  // .await() makes the coroutine wait for Firestore
    }

    /**
     * GET all community plants as a live Flow (Firestore READ)
     * Equivalent to dao.getAll() in Room
     * Uses callbackFlow to convert Firestore's listener into a Flow
     */
    fun getCommunityPlants(): Flow<List<CommunityPlant>> = callbackFlow {
        val listener = collection
            .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)   // closes the Flow if there's an error
                    return@addSnapshotListener
                }
                val plants = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(CommunityPlant::class.java)?.copy(id = doc.id)
                } ?: emptyList()
                trySend(plants)    // emits the list to the Flow
            }
        awaitClose { listener.remove() }  // cleans up listener when Flow is cancelled
    }

    /**
     * DELETE a community plant (Firestore DELETE)
     * Equivalent to dao.delete() in Room
     */
    suspend fun deleteCommunityPlant(plantId: String) {
        collection.document(plantId).delete().await()
    }
}