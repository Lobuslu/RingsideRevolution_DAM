package com.example.ringsiderevolution.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.IgnoreExtraProperties

@Entity(
    tableName = "events"
)
@IgnoreExtraProperties
data class Event(
    @PrimaryKey val id: String = "",
    val name: String = "",
    val companyId: String = "",
    val brand: String? = null,
    val date: Long = 0L,
    val location: String? = null,
    val venue: String? = null,
    val status: String = "UPCOMING",
    val description: String? = null,
    val posterUrl: String? = null,
    val duration: Int? = null,
    val ticketUrl: String? = null,
    val streamingUrl: String? = null,
    val cardMatches: String? = null,
    val commentsCount: Int = 0,
    val isMainEvent: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    constructor() : this("", "", "", null, 0L, null, null, "UPCOMING", null, null, null, null, null, null, 0, false, System.currentTimeMillis(), System.currentTimeMillis())

    @Exclude fun isUpcoming(): Boolean = status == "UPCOMING"
    @Exclude fun isLive(): Boolean = status == "LIVE"
    @Exclude fun isFinished(): Boolean = status == "FINISHED"
    @Exclude fun isWWEEvent(): Boolean = companyId == "WWE"
    @Exclude fun canComment(): Boolean = isLive() || isFinished()
    @Exclude fun getStatusText(): String = when (status) {
        "UPCOMING" -> "Próximo"
        "LIVE" -> "En Vivo"
        "FINISHED" -> "Terminado"
        else -> "Desconocido"
    }

    fun toMap(): Map<String, Any?> = mapOf(
        "id" to id, "name" to name, "companyId" to companyId, "brand" to brand, "date" to date,
        "location" to location, "venue" to venue, "status" to status, "description" to description,
        "posterUrl" to posterUrl, "duration" to duration, "ticketUrl" to ticketUrl,
        "streamingUrl" to streamingUrl, "cardMatches" to cardMatches, "commentsCount" to commentsCount,
        "isMainEvent" to isMainEvent, "createdAt" to createdAt, "updatedAt" to updatedAt
    )

    companion object {
        fun fromDocument(document: DocumentSnapshot): Event? {
            return try {
                Event(
                    id = document.id, name = document.getString("name") ?: "",
                    companyId = document.getString("companyId") ?: "", brand = document.getString("brand"),
                    date = document.getLong("date") ?: 0L, location = document.getString("location"),
                    venue = document.getString("venue"), status = document.getString("status") ?: "UPCOMING",
                    description = document.getString("description"), posterUrl = document.getString("posterUrl"),
                    duration = document.getLong("duration")?.toInt(), ticketUrl = document.getString("ticketUrl"),
                    streamingUrl = document.getString("streamingUrl"), cardMatches = document.getString("cardMatches"),
                    commentsCount = document.getLong("commentsCount")?.toInt() ?: 0,
                    isMainEvent = document.getBoolean("isMainEvent") ?: false,
                    createdAt = document.getLong("createdAt") ?: System.currentTimeMillis(),
                    updatedAt = document.getLong("updatedAt") ?: System.currentTimeMillis()
                )
            } catch (e: Exception) { null }
        }
    }
}