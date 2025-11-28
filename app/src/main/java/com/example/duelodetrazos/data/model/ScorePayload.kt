package com.example.duelodetrazos.data.model

data class ScorePayload(
    val score: Map<String, Int>,
    val winner: String,
    val round: Int,
    val maxRounds: Int,
    val spawnId: String
)
