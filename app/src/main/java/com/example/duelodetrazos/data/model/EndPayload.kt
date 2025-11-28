package com.example.duelodetrazos.data.model

data class EndPayload(
    val champion: String,
    val score: Map<String, Int>,
    val roundsPlayed: Int,
    val maxRounds: Int
)
