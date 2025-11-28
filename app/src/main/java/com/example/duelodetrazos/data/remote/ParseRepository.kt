package com.example.duelodetrazos.data.remote

import com.example.duelodetrazos.data.model.*
import com.parse.ParseCloud
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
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

    suspend fun getRoomState(roomId: String): Pair<Map<String, Int>, SpawnPayload?> =
        withContext(Dispatchers.IO) {
            val params = hashMapOf<String, Any>("roomId" to roomId)
            val result = ParseCloud.callFunction<Map<String, Any>>("getRoomState", params)

            val score = result["score"] as? Map<String, Int> ?: emptyMap()
            val lastSpawn = result["lastSpawn"] as? Map<*, *>

            val spawn = lastSpawn?.let {
                SpawnPayload(
                    spawnId = it["spawnId"] as String,
                    cx = (it["cx"] as Number).toFloat(),
                    cy = (it["cy"] as Number).toFloat(),
                    r = (it["r"] as Number).toFloat(),
                    ttlMs = (it["ttlMs"] as Number).toLong()
                )
            }

            Pair(score, spawn)
        }

    fun subscribeToEvents(roomId: String): Flow<GameEvent> = callbackFlow {

        val url = "wss://duelodetrazos.b4a.io/"
        val request = okhttp3.Request.Builder()
            .url(url)
            .build()

        val client = okhttp3.OkHttpClient()

        val listener = object : okhttp3.WebSocketListener() {

            override fun onMessage(webSocket: okhttp3.WebSocket, text: String) {

                try {
                    val json = org.json.JSONObject(text)

                    if (!json.has("op")) return

                    when (json.getString("op")) {

                        "create" -> {
                            val obj = json.getJSONObject("object")
                            val typeStr = obj.getString("type")
                            val payload = obj.getJSONObject("payload")

                            val evt = when (typeStr) {

                                "START" -> GameEvent(EventType.START)

                                "SPAWN" -> GameEvent(
                                    EventType.SPAWN,
                                    spawn = SpawnPayload(
                                        spawnId = payload.getString("spawnId"),
                                        cx = payload.getDouble("cx").toFloat(),
                                        cy = payload.getDouble("cy").toFloat(),
                                        r = payload.getDouble("r").toFloat(),
                                        ttlMs = payload.getLong("ttlMs")
                                    )
                                )

                                "SCORE" -> GameEvent(
                                    EventType.SCORE,
                                    score = ScorePayload(
                                        score = payload.getJSONObject("score")
                                            .toMapInt(),
                                        winner = payload.getString("winner"),
                                        round = payload.getInt("round"),
                                        maxRounds = payload.getInt("maxRounds"),
                                        spawnId = payload.getString("spawnId")
                                    )
                                )

                                "END" -> GameEvent(
                                    EventType.END,
                                    end = EndPayload(
                                        champion = payload.getString("champion"),
                                        score = payload.getJSONObject("score").toMapInt(),
                                        roundsPlayed = payload.getInt("roundsPlayed"),
                                        maxRounds = payload.getInt("maxRounds")
                                    )
                                )

                                else -> null
                            }

                            evt?.let { trySend(it) }
                        }
                    }
                } catch (_: Exception) { }
            }
        }

        val ws = client.newWebSocket(request, listener)

        awaitClose {
            ws.close(1000, "Closed")
        }
    }
    suspend fun spawnTarget(roomId: String): String = withContext(Dispatchers.IO) {
        val params = mapOf("roomId" to roomId)
        ParseCloud.callFunction("spawnTarget", params)
    }


}
