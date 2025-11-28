package com.example.duelodetrazos.data.model

data class SpawnPayload(
    val spawnId: String,
    val cx: Float,
    val cy: Float,
    val r: Float,
    val ttlMs: Long
)
