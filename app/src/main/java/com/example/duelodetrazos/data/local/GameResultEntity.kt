package com.example.duelodetrazos.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_results")
data class GameResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateMillis: Long,
    val roomCode: String,
    val playerLocal: String,
    val playerRemote: String,
    val scoreLocal: Int,
    val scoreRemote: Int,
    val winner: String
)
