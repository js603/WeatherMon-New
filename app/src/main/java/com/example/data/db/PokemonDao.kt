package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PokemonDao {
    @Query("SELECT * FROM captured_pokemons ORDER BY capturedAt DESC")
    fun getAllCapturedFlow(): Flow<List<CapturedPokemonEntity>>

    @Query("SELECT * FROM captured_pokemons ORDER BY capturedAt DESC")
    suspend fun getAllCaptured(): List<CapturedPokemonEntity>

    @Query("SELECT * FROM captured_pokemons WHERE partyPosition > 0 ORDER BY partyPosition ASC")
    fun getPartyFlow(): Flow<List<CapturedPokemonEntity>>

    @Query("SELECT * FROM captured_pokemons WHERE partyPosition > 0 ORDER BY partyPosition ASC")
    suspend fun getParty(): List<CapturedPokemonEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCaptured(pokemon: CapturedPokemonEntity): Long

    @Update
    suspend fun updateCaptured(pokemon: CapturedPokemonEntity)

    @Query("DELETE FROM captured_pokemons")
    suspend fun clearAll()
}
