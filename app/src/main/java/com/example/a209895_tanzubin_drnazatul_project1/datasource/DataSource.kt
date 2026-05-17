package com.example.a209895_tanzubin_drnazatul_lab05.datasource

import com.example.a209895_tanzubin_drnazatul_lab05.R
import com.example.a209895_tanzubin_drnazatul_lab05.model.PlantData

object DataSource {
    // This is your static "data that stays".
    // It acts as a local database for your UI to read from.
    val featuredPlants = listOf(
        PlantData(
            name = "Hibiscus",
            description = "The national flower of Malaysia",
            imageResId = R.drawable.hibiscus
        ),
        PlantData(
            name = "Ixora",
            description = "Represents cheerfulness",
            imageResId = R.drawable.ixora
        ),
        PlantData(
            name = "Kesidang",
            description = "A fragrant white flower",
            imageResId = R.drawable.kesidang
        )
    )
}