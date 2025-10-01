package com.example.ringsiderevolution.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.IgnoreExtraProperties

@Entity(
    tableName = "comments",
    foreignKeys = [
        ForeignKey(entity = User::class, parentColumns = ["id"], childColumns = ["userId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = Event::class, parentColumns = ["id"], childColumns = ["eventId"], onDelete = ForeignKey.CASCADE)
    ]
)
@IgnoreExtraProperties
data class Comment(
    @PrimaryKey val id: String = "",
    val userId: String = "", val eventId: String = "", val content: String = "",
    val userDisplayName: String = "", val userProfileImageUrl: String? = null,
    val isEdited: Boolean = false, val isReported: Boolean = false, val isModerated: Boolean = false,
    val parentCommentId: String? = null, val likesCount: Int = 0, val repliesCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(), val updatedAt: Long = System.currentTimeMillis()
) {
    constructor() : this("", "", "", "", "", null, false, false, false, null, 0, 0, System.currentTimeMillis(), System.currentTimeMillis())

    @Exclude fun isReply(): Boolean = !parentCommentId.isNullOrBlank()
    @Exclude fun isMainComment(): Boolean = parentCommentId.isNullOrBlank()
    @Exclude fun canBeEdited(): Boolean = (System.currentTimeMillis() - createdAt) < 30 * 60 * 1000L
    @Exclude fun getContentPreview(maxLength: Int = 100): String = if (content.length <= maxLength) content else "${content.take(maxLength)}..."

    fun toMap(): Map<String, Any?> = mapOf(
        "id" to id, "userId" to userId, "eventId" to eventId, "content" to content,
        "userDisplayName" to userDisplayName, "userProfileImageUrl" to userProfileImageUrl,
        "isEdited" to isEdited, "isReported" to isReported, "isModerated" to isModerated,
        "parentCommentId" to parentCommentId, "likesCount" to likesCount, "repliesCount" to repliesCount,
        "createdAt" to createdAt, "updatedAt" to updatedAt
    )

    companion object {
        fun fromDocument(document: DocumentSnapshot): Comment? {
            return try {
                Comment(
                    id = document.id, userId = document.getString("userId") ?: "",
                    eventId = document.getString("eventId") ?: "", content = document.getString("content") ?: "",
                    userDisplayName = document.getString("userDisplayName") ?: "",
                    userProfileImageUrl = document.getString("userProfileImageUrl"),
                    isEdited = document.getBoolean("isEdited") ?: false,
                    isReported = document.getBoolean("isReported") ?: false,
                    isModerated = document.getBoolean("isModerated") ?: false,
                    parentCommentId = document.getString("parentCommentId"),
                    likesCount = document.getLong("likesCount")?.toInt() ?: 0,
                    repliesCount = document.getLong("repliesCount")?.toInt() ?: 0,
                    createdAt = document.getLong("createdAt") ?: System.currentTimeMillis(),
                    updatedAt = document.getLong("updatedAt") ?: System.currentTimeMillis()
                )
            } catch (e: Exception) { null }
        }
    }
}