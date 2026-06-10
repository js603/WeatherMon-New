package com.example.domain.model

data class EncounterResult(
    val pokemon: Pokemon,
    val catchChance: Int, // percentage from 5 to 95
    val triggers: List<String> // description of why it spawned
)
