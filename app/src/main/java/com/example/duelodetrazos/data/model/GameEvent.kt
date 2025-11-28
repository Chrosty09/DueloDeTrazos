package com.example.duelodetrazos.data.model

data class GameEvent(
    val type: EventType,
    val spawn: SpawnPayload? = null,
    val score: ScorePayload? = null,
    val end: EndPayload? = null
)
