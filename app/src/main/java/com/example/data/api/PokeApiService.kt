package com.example.data.api

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Path

@JsonClass(generateAdapter = true)
data class NamedResource(
    val name: String,
    val url: String
)

@JsonClass(generateAdapter = true)
data class TypePokemonSlot(
    val pokemon: NamedResource,
    val slot: Int
)

@JsonClass(generateAdapter = true)
data class TypeResponse(
    val id: Int,
    val name: String,
    val pokemon: List<TypePokemonSlot>
)

@JsonClass(generateAdapter = true)
data class PokemonType(
    val name: String,
    val url: String
)

@JsonClass(generateAdapter = true)
data class PokemonTypeSlot(
    val slot: Int,
    val type: PokemonType
)

@JsonClass(generateAdapter = true)
data class PokemonStat(
    val name: String,
    val url: String
)

@JsonClass(generateAdapter = true)
data class PokemonStatSlot(
    @Json(name = "base_stat") val baseStat: Int,
    val effort: Int,
    val stat: PokemonStat
)

@JsonClass(generateAdapter = true)
data class OfficialArtwork(
    @Json(name = "front_default") val frontDefault: String?
)

@JsonClass(generateAdapter = true)
data class OtherSprites(
    @Json(name = "official-artwork") val officialArtwork: OfficialArtwork?
)

@JsonClass(generateAdapter = true)
data class PokemonSprites(
    @Json(name = "front_default") val frontDefault: String?,
    val other: OtherSprites?
)

@JsonClass(generateAdapter = true)
data class PokemonDetailResponse(
    val id: Int,
    val name: String,
    val sprites: PokemonSprites,
    val stats: List<PokemonStatSlot>,
    val types: List<PokemonTypeSlot>
)

@JsonClass(generateAdapter = true)
data class SpeciesLanguage(
    val name: String,
    val url: String
)

@JsonClass(generateAdapter = true)
data class SpeciesName(
    val name: String,
    val language: SpeciesLanguage
)

@JsonClass(generateAdapter = true)
data class SpeciesResponse(
    val id: Int,
    val names: List<SpeciesName>
)

interface PokeApiService {
    @GET("type/{typeName}")
    suspend fun getPokemonByType(@Path("typeName") typeName: String): TypeResponse

    @GET("pokemon/{name}")
    suspend fun getPokemonDetails(@Path("name") name: String): PokemonDetailResponse

    @GET("pokemon-species/{id}")
    suspend fun getPokemonSpecies(@Path("id") id: Int): SpeciesResponse
}
