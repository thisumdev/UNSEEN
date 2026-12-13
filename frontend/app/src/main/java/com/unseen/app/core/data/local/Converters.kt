package com.unseen.app.core.data.local

import androidx.room.TypeConverter
import kotlinx.serialization.json.Json

// Room stores single values only, so the photo URL list is kept as a JSON string.
class Converters {

    @TypeConverter
    fun fromStringList(value: List<String>): String = try {
        Json.encodeToString(value)
    } catch (error: Exception) {
        println("[room] could not encode list: $error")
        "[]"
    }

    @TypeConverter
    fun toStringList(value: String): List<String> = try {
        Json.decodeFromString<List<String>>(value)
    } catch (error: Exception) {
        // A row written by an older version must not crash the feed.
        println("[room] could not decode list: $error")
        emptyList()
    }
}
