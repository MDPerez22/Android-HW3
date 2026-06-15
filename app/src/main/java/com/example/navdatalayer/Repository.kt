package com.example.navdatalayer

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

data class Category(val id: Int, val name: String, val description: String)

data class Item(
    val id: Int,
    val categoryId: Int,
    val title: String,
    val blurb: String,
    val fact: String,
)

internal val sampleCategories = listOf(
    Category(1, "Rocky Planets", "Small, dense worlds with solid surfaces."),
    Category(2, "Gas Giants", "Massive planets made mostly of gas."),
)

internal val samplePlanets = listOf(
    Item(1, 1, "Mercury", "The smallest planet and the closest to the Sun.",
        "A year on Mercury is just 88 Earth days, but a single day lasts 176."),
    Item(2, 1, "Venus", "The hottest planet, wrapped in thick clouds of acid.",
        "Venus spins backwards, so the Sun rises in the west and sets in the east."),
    Item(3, 1, "Earth", "The only planet known to support life — so far.",
        "Earth is the only planet not named after a Greek or Roman god."),
    Item(4, 1, "Mars", "The red planet, a frequent target for rovers.",
        "Mars hosts Olympus Mons, the tallest volcano in the solar system."),
    Item(5, 2, "Jupiter", "The largest planet, a gas giant with a great red spot.",
        "Jupiter's Great Red Spot is a storm wider than the entire Earth."),
    Item(6, 2, "Saturn", "The ringed gas giant, second largest in the system.",
        "Saturn is so light it would float in water — if you found a big enough tub."),
)

internal fun categoryById(id: Int): Category = sampleCategories.first { it.id == id }

interface PlanetRepository {
    fun planets(): Flow<List<Item>>
    suspend fun planet(id: Int): Item?
}

class InMemoryPlanetRepository : PlanetRepository {
    private val fakeLatencyMillis = 1_200L

    override fun planets(): Flow<List<Item>> = flow {
        delay(fakeLatencyMillis)
        emit(samplePlanets)
    }

    override suspend fun planet(id: Int): Item? {
        delay(fakeLatencyMillis / 2)
        return samplePlanets.firstOrNull { it.id == id }
    }
}