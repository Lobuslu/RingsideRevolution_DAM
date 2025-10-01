package com.example.ringsiderevolution.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.IgnoreExtraProperties

@Entity(tableName = "users")
@IgnoreExtraProperties
data class User(
    @PrimaryKey
    val id: String = "",
    val email: String = "",
    val displayName: String? = null,
    val profileImageUrl: String? = null,
    val role: String = "USER",
    val isActive: Boolean = true,
    val favoriteCompany: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val lastLoginAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    // Constructor vacío para Firebase
    constructor() : this("", "", null, null, "USER", true, null, System.currentTimeMillis(), System.currentTimeMillis(), System.currentTimeMillis())

    @Exclude fun isAdmin(): Boolean = role == "ADMIN"
    @Exclude fun isAnonymous(): Boolean = role == "ANONYMOUS"
    @Exclude fun canModerate(): Boolean = isAdmin()
    @Exclude fun canComment(): Boolean = !isAnonymous()

    fun toMap(): Map<String, Any?> = mapOf(
        "id" to id, "email" to email, "displayName" to displayName,
        "profileImageUrl" to profileImageUrl, "role" to role, "isActive" to isActive,
        "favoriteCompany" to favoriteCompany, "createdAt" to createdAt,
        "lastLoginAt" to lastLoginAt, "updatedAt" to updatedAt
    )

    companion object {
        fun fromDocument(document: DocumentSnapshot): User? {
            return try {
                User(
                    id = document.id,
                    email = document.getString("email") ?: "",
                    displayName = document.getString("displayName"),
                    profileImageUrl = document.getString("profileImageUrl"),
                    role = document.getString("role") ?: "USER",
                    isActive = document.getBoolean("isActive") ?: true,
                    favoriteCompany = document.getString("favoriteCompany"),
                    createdAt = document.getLong("createdAt") ?: System.currentTimeMillis(),
                    lastLoginAt = document.getLong("lastLoginAt") ?: System.currentTimeMillis(),
                    updatedAt = document.getLong("updatedAt") ?: System.currentTimeMillis()
                )
            } catch (e: Exception) { null }
        }
    }
}