package com.example.duelodetrazos.data.model


data class RoomStatePayload(
    val score: Map<String, Int>,
    val spawn: SpawnPayload?,
    val round: Int,
    val maxRounds: Int,
    val end: EndPayload?
)

