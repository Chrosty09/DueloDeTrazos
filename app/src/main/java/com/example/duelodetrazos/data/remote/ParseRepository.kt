package com.example.duelodetrazos.data.remote

import com.example.duelodetrazos.data.model.EndPayload
import com.example.duelodetrazos.data.model.RoomStatePayload
import com.example.duelodetrazos.data.model.SpawnPayload
import com.example.duelodetrazos.data.model.toMapInt
import com.parse.ParseCloud
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

class ParseRepository {

    // ---------------------------------------------------------
    // JOIN ROOM
    // ---------------------------------------------------------
    suspend fun joinRoom(code: String, playerName: String): String = withContext(Dispatchers.IO) {

        val params = hashMapOf<String, Any>(
            "code" to code,
            "playerName" to playerName
        )

        val result = ParseCloud.callFunction<Map<String, Any>>("joinRoom", params)

        result["roomId"] as String
    }

    // ---------------------------------------------------------
    // HIT TARGET (no devuelve datos; solo dispara eventos)
    // ---------------------------------------------------------
    suspend fun hitTarget(
        roomId: String,
        spawnId: String,
        playerName: String
    ) = withContext(Dispatchers.IO) {

        val params = hashMapOf<String, Any>(
            "roomId" to roomId,
            "spawnId" to spawnId,
            "playerName" to playerName
        )

        try {
            // El servidor NO retorna score ni round → NO lo leemos
            ParseCloud.callFunction<Any>("hitTarget", params)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // ---------------------------------------------------------
    // GET ROOM STATE (para jugadores que entran tarde)
    // ---------------------------------------------------------
    suspend fun getRoomState(roomId: String): RoomStatePayload =
        withContext(Dispatchers.IO) {

            val params = hashMapOf<String, Any>("roomId" to roomId)

            val result = ParseCloud.callFunction<Map<String, Any>>("getRoomState", params)

            val score = (result["score"] as? Map<*, *>)?.let {
                JSONObject(it).toMapInt()
            } ?: emptyMap()

            val spawnMap = result["spawn"] as? Map<*, *>

            val round = (result["round"] as? Number)?.toInt() ?: 0
            val maxRounds = (result["maxRounds"] as? Number)?.toInt() ?: 0
            val endPayload = result["end"] as? Map<*, *>

            val spawn = spawnMap?.let {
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
                    champion = it["champion"] as String,
                    score = JSONObject(it["score"] as Map<*, *>).toMapInt(),
                    roundsPlayed = (it["roundsPlayed"] as Number).toInt(),
                    maxRounds = (it["maxRounds"] as Number).toInt()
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


    // ---------------------------------------------------------
    // SPAWN MANUAL (opcional para debug)
    // ---------------------------------------------------------
    suspend fun spawnTarget(roomId: String): String =
        withContext(Dispatchers.IO) {
            val params = mapOf("roomId" to roomId)
            ParseCloud.callFunction("spawnTarget", params)
        }
}
