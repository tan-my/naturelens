package com.example.a209895_tanzubin_drnazatul_lab05.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * ROOM DAO (Data Access Object)
 * Defines all database operations for plant_collection table.
 * Room auto-generates the SQL implementation at compile time.
 */
@Dao
interface PlantDao {

    // INSERT: Add a new plant. REPLACE strategy handles accidental duplicates.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(plant: PlantEntity): Long

    // GET ALL: Returns a Flow so the UI auto-updates whenever the DB changes.
    @Query("SELECT * FROM plant_collection ORDER BY id DESC")
    fun getAll(): Flow<List<PlantEntity>>

    // GET ONE: Fetch a single plant by its primary key.
    @Query("SELECT * FROM plant_collection WHERE id = :id")
    suspend fun getById(id: Int): PlantEntity?

    @Query("UPDATE plant_collection SET name = :name, description = :description, history = :history WHERE id = :id")
    suspend fun updateById(id: Int, name: String, description: String, history: String)

    // NEW: Update a plant's identification details after an AI lookup (name, description, history, appearance, biology)
    @Query(
        """
        UPDATE plant_collection
        SET name = :name,
            description = :description,
            history = :history,
            appearance = :appearance,
            biology = :biology
        WHERE id = :id
        """
    )
    suspend fun updateIdentification(
        id: Int,
        name: String,
        description: String,
        history: String,
        appearance: String,
        biology: String
    )

    // DELETE: Remove a specific plant from the collection.
    @Delete
    suspend fun delete(plant: PlantEntity)

    // UPDATE: Overwrite an existing plant row (matched by primary key).
    @Update
    suspend fun update(plant: PlantEntity)

    // CLEAR ALL: Wipe the entire collection (useful for testing/reset).
    @Query("DELETE FROM plant_collection")
    suspend fun deleteAll()
}
