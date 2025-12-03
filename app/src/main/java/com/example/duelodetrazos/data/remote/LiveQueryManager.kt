package com.example.duelodetrazos.data.remote

import com.parse.ParseObject
import com.parse.ParseQuery
import com.parse.livequery.ParseLiveQueryClient
import com.parse.livequery.SubscriptionHandling
import java.net.URI

object LiveQueryManager {

    private var client: ParseLiveQueryClient? = null

    private var subscription: SubscriptionHandling<ParseObject>? = null
    private var activeQuery: ParseQuery<ParseObject>? = null

    fun init() {
        if (client != null) return
        client = ParseLiveQueryClient.Factory.getClient(
            URI("wss://duelodetrazos2321.b4a.io/")
        )
    }

    fun subscribeToRoomEvents(
        roomId: String,
        onSpawn: (Map<String, Any>) -> Unit,
        onScore: (Map<String, Any>) -> Unit,
        onEnd: (Map<String, Any>) -> Unit
    ) {
        init()

        // Cancelar suscripción previa
        unsubscribeFromRoomEvents()

        // Crear query
        val query = ParseQuery.getQuery<ParseObject>("Event")
        query.whereEqualTo("room", ParseObject.createWithoutData("Room", roomId))

        // Guardarlo para luego cancelar
        activeQuery = query

        // Suscribirse
        subscription = client!!.subscribe(query)

        subscription?.handleEvent(
            SubscriptionHandling.Event.CREATE
        ) { _, eventObj ->
            if (eventObj == null) return@handleEvent

            val type = eventObj.getString("type") ?: return@handleEvent

            @Suppress("UNCHECKED_CAST")
            val payload = eventObj.get("payload") as? Map<String, Any> ?: emptyMap()

            when (type) {
                "SPAWN" -> onSpawn(payload)
                "SCORE" -> onScore(payload)
                "END" -> onEnd(payload)
            }
        }
    }

    fun unsubscribeFromRoomEvents() {
        // Si no hay query previa, no hay nada que cancelar
        activeQuery?.let { q ->
            client?.unsubscribe(q)
        }

        activeQuery = null
        subscription = null
    }
}
