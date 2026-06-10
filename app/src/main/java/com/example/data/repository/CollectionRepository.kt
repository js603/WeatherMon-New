package com.example.data.repository

import com.example.data.db.CapturedPokemonEntity
import com.example.data.db.PokemonDao
import com.example.domain.model.Pokemon
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class CollectionRepository(
    private val pokemonDao: PokemonDao
) {
    // Expose local database flow as domain Models reactively
    val allCapturedFlow: Flow<List<Pokemon>> = pokemonDao.getAllCapturedFlow().map { entities ->
        entities.map { it.toDomain() }
    }

    val partyFlow: Flow<List<Pokemon>> = pokemonDao.getPartyFlow().map { entities ->
        entities.map { it.toDomain() }
    }

    suspend fun getAllCaptured(): List<Pokemon> = withContext(Dispatchers.IO) {
        pokemonDao.getAllCaptured().map { it.toDomain() }
    }

    suspend fun getParty(): List<Pokemon> = withContext(Dispatchers.IO) {
        pokemonDao.getParty().map { it.toDomain() }
    }

    suspend fun saveCapturedPokemon(
        pokemon: Pokemon,
        weather: String,
        timeOfDay: String,
        location: String,
        worldName: String,
        spawnReason: String,
        level: Int = 1
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            // Determine random nature
            val natures = listOf("대담함", "신중함", "난폭함", "영리함", "게으름")
            val assignedNature = natures.random()

            // Automatically resolve party placement (if party size < 6)
            val currentParty = pokemonDao.getParty()
            val partyPos = if (currentParty.size < 6) {
                val takenSlots = currentParty.map { it.partyPosition }.toSet()
                val freeSlot = (1..6).firstOrNull { it !in takenSlots } ?: 0
                freeSlot
            } else {
                0
            }

            val entity = CapturedPokemonEntity(
                pokemonId = pokemon.id,
                name = pokemon.name,
                koreanName = pokemon.koreanName ?: "",
                imageUrl = pokemon.imageUrl,
                types = pokemon.types.joinToString(","),
                hp = pokemon.hp,
                attack = pokemon.attack,
                defense = pokemon.defense,
                speed = pokemon.speed,
                capturedAt = System.currentTimeMillis(),
                capturedWeather = weather,
                capturedTimeOfDay = timeOfDay,
                capturedLocation = location,
                capturedWorldName = worldName,
                spawnReason = spawnReason,
                level = level,
                experience = 0,
                nature = assignedNature,
                equipment = "",
                partyPosition = partyPos
            )
            pokemonDao.insertCaptured(entity) > 0
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun updateCaptured(pokemon: Pokemon) = withContext(Dispatchers.IO) {
        try {
            val dbId = pokemon.dbId ?: return@withContext
            val entity = CapturedPokemonEntity(
                id = dbId,
                pokemonId = pokemon.id,
                name = pokemon.name,
                koreanName = pokemon.koreanName ?: "",
                imageUrl = pokemon.imageUrl,
                types = pokemon.types.joinToString(","),
                hp = pokemon.hp,
                attack = pokemon.attack,
                defense = pokemon.defense,
                speed = pokemon.speed,
                capturedAt = pokemon.capturedAt ?: System.currentTimeMillis(),
                capturedWeather = pokemon.capturedWeather ?: "맑음",
                capturedTimeOfDay = pokemon.capturedTimeOfDay ?: "낮",
                capturedLocation = pokemon.capturedLocation ?: "현재 위치",
                capturedWorldName = pokemon.capturedWorldName ?: "월드",
                spawnReason = pokemon.spawnReason ?: "",
                level = pokemon.level,
                experience = pokemon.experience,
                nature = pokemon.nature,
                equipment = pokemon.equipment,
                partyPosition = pokemon.partyPosition
            )
            pokemonDao.updateCaptured(entity)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun checkIfCapturedBefore(name: String): Boolean = withContext(Dispatchers.IO) {
        val all = pokemonDao.getAllCaptured()
        all.any { it.name.lowercase() == name.lowercase() }
    }

    suspend fun clearCollection() = withContext(Dispatchers.IO) {
        pokemonDao.clearAll()
    }

    // Map Room Entity to Domain Model
    private fun CapturedPokemonEntity.toDomain(): Pokemon {
        return Pokemon(
            id = pokemonId,
            name = name,
            koreanName = if (koreanName.isEmpty()) null else koreanName,
            imageUrl = imageUrl,
            types = if (types.isEmpty()) emptyList() else types.split(","),
            hp = hp,
            attack = attack,
            defense = defense,
            speed = speed,
            dbId = id,
            capturedAt = capturedAt,
            capturedWeather = capturedWeather,
            capturedTimeOfDay = capturedTimeOfDay,
            capturedLocation = capturedLocation,
            capturedWorldName = capturedWorldName,
            spawnReason = spawnReason,
            level = level,
            experience = experience,
            nature = nature,
            equipment = equipment,
            partyPosition = partyPosition
        )
    }
}
