package com.example.duelodetrazos.data.remote

import com.example.duelodetrazos.data.model.EndPayload
import com.example.duelodetrazos.data.model.RoomStatePayload
import com.example.duelodetrazos.data.model.ScorePayload
import com.example.duelodetrazos.data.model.SpawnPayload
import com.parse.ParseCloud
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext


class ParseRepository {

    suspend fun joinRoom(code: String): String = withContext(Dispatchers.IO) {
        val params = hashMapOf<String, Any>("code" to code)
        val result = ParseCloud.callFunction<Map<String, Any>>("joinRoom", params)
        result["roomId"] as String
    }

    suspend fun startGame(roomId: String) = withContext(Dispatchers.IO) {
        val params = hashMapOf<String, Any>("roomId" to roomId)
        ParseCloud.callFunction<String>("startGame", params)
    }

    suspend fun hitTarget(roomId: String, spawnId: String, player: String): ScorePayload =
        withContext(Dispatchers.IO) {
            val params = hashMapOf<String, Any>(
                "roomId" to roomId,
                "spawnId" to spawnId,
                "player" to player
            )
            val result = ParseCloud.callFunction<Map<String, Any>>("hitTarget", params)

            val scoreMap = result["score"] as Map<String, Int>
            val winner = result["winner"] as String
            val round = (result["round"] as Number).toInt()
            val maxRounds = (result["maxRounds"] as Number).toInt()
            val sId = result["spawnId"] as String

            ScorePayload(scoreMap, winner, round, maxRounds, sId)
        }

    suspend fun getRoomState(roomId: String): RoomStatePayload =
        withContext(Dispatchers.IO) {
            val params = hashMapOf<String, Any>("roomId" to roomId)
            val result = ParseCloud.callFunction<Map<String, Any>>("getRoomState", params)

            val score = result["score"] as? Map<String, Int> ?: emptyMap()
            val lastSpawn = result["lastSpawn"] as? Map<*, *>
            val round = (result["round"] as? Number)?.toInt() ?: 0
            val maxRounds = (result["maxRounds"] as? Number)?.toInt() ?: 0
            val endPayload = result["end"] as? Map<*, *>

            val spawn = lastSpawn?.let {
                SpawnPayload(
                    spawnId = it["spawnId"] as String,
                    cx = (it["cx"] as Number).toFloat(),
                    cy = (it["cy"] as Number).toFloat(),
                    r = (it["r"] as Number).toFloat(),
                    ttlMs = (it["ttlMs"] as Number).toLong()
                )
            }

            val end = endPayload?.let {
                EndPayload(
                    champion = it["champion"] as? String ?: "",
                    score = (it["score"] as? Map<String, Int>) ?: emptyMap(),
                    roundsPlayed = (it["roundsPlayed"] as? Number)?.toInt() ?: 0,
                    maxRounds = (it["maxRounds"] as? Number)?.toInt() ?: 0
                )
            }

            RoomStatePayload(
                score = score,
                spawn = spawn,
                round = round,
                maxRounds = maxRounds,
                end = end
            )
        }

    suspend fun spawnTarget(roomId: String): String = withContext(Dispatchers.IO) {
        val params = mapOf("roomId" to roomId)
        ParseCloud.callFunction("spawnTarget", params)
    }
}
