package com.example.a209895_tanzubin_drnazatul_lab05.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * ROOM DATABASE
 * The single entry point to the persisted data layer.
 * Uses the Singleton pattern to prevent multiple DB instances opening at once.
 *
 * version = 2  →  bumped from 1 because PlantEntity gained the `imagePath` column
 *                 (added for CameraX photo capture support).
 *                 fallbackToDestructiveMigration() wipes and recreates the table,
 *                 which is fine during development.
 */
@Database(
    entities = [PlantEntity::class],
    version = 2,
    exportSchema = false          // Set to true in production for schema history
)
abstract class PlantDatabase : RoomDatabase() {

    // Room generates the concrete implementation of PlantDao at compile time.
    abstract fun plantDao(): PlantDao

    companion object {
        // @Volatile ensures all threads always see the latest value of INSTANCE.
        @Volatile
        private var INSTANCE: PlantDatabase? = null

        /**
         * Returns the singleton database instance.
         * Creates it on first call (thread-safe via synchronized block).
         */
        fun getInstance(context: Context): PlantDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,   // Use applicationContext to avoid memory leaks
                    PlantDatabase::class.java,
                    "plant_database"              // The .db file name on disk
                )
                    // During development: recreates the DB if the schema changes.
                    // REMOVE this line before shipping to production.
                    .fallbackToDestructiveMigration()
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}
