package com.example.duelodetrazos.data.model

import org.json.JSONObject

fun JSONObject.toMapInt(): Map<String, Int> {
    val map = mutableMapOf<String, Int>()
    keys().forEach { key ->
        map[key] = getInt(key)
    }
    return map
}
