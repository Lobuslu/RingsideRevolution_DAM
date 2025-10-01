package com.example.ringsiderevolution.data.converters

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun fromStringList(value: List<String>?): String? {
        return value?.joinToString(",")
    }

    @TypeConverter
    fun toStringList(value: String?): List<String>? {
        return if (value.isNullOrBlank()) null else value.split(",").map { it.trim() }
    }

    @TypeConverter
    fun fromStringMap(value: Map<String, String>?): String? {
        return value?.map { "${it.key}::${it.value}" }?.joinToString(",,")
    }

    @TypeConverter
    fun toStringMap(value: String?): Map<String, String>? {
        return if (value.isNullOrBlank()) {
            null
        } else {
            value.split(",,").mapNotNull { pair ->
                val keyValue = pair.split("::", limit = 2)
                if (keyValue.size == 2) {
                    keyValue[0].trim() to keyValue[1].trim()
                } else null
            }.toMap()
        }
    }
}