package com.example.ringsiderevolution.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.IgnoreExtraProperties

@Entity(tableName = "companies")
@IgnoreExtraProperties
data class Company(
    @PrimaryKey val id: String = "",
    val name: String = "",
    val logoUrl: String? = null,
    val description: String? = null,
    val isActive: Boolean = true,
    val websiteUrl: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    constructor() : this("", "", null, null, true, null, System.currentTimeMillis(), System.currentTimeMillis())

    @Exclude fun isActiveCompany(): Boolean = isActive
    @Exclude fun getDisplayName(): String = name.ifBlank { id }
    @Exclude fun hasLogo(): Boolean = !logoUrl.isNullOrBlank()

    fun toMap(): Map<String, Any?> = mapOf(
        "id" to id, "name" to name, "logoUrl" to logoUrl,
        "description" to description, "isActive" to isActive,
        "websiteUrl" to websiteUrl, "createdAt" to createdAt, "updatedAt" to updatedAt
    )

    companion object {
        fun fromDocument(document: DocumentSnapshot): Company? {
            return try {
                Company(
                    id = document.id,
                    name = document.getString("name") ?: "",
                    logoUrl = document.getString("logoUrl"),
                    description = document.getString("description"),
                    isActive = document.getBoolean("isActive") ?: true,
                    websiteUrl = document.getString("websiteUrl"),
                    createdAt = document.getLong("createdAt") ?: System.currentTimeMillis(),
                    updatedAt = document.getLong("updatedAt") ?: System.currentTimeMillis()
                )
            } catch (e: Exception) { null }
        }

        fun getDefaultCompanies(): List<Company> = listOf(
            Company("WWE", "World Wrestling Entertainment", null, "La empresa de entretenimiento deportivo más grande del mundo", true),
            Company("AEW", "All Elite Wrestling", null, "Promoción de lucha libre profesional estadounidense", true),
            Company("CMLL", "Consejo Mundial de Lucha Libre", null, "La empresa de lucha libre más antigua del mundo", true),
            Company("AAA", "Lucha Libre AAA Worldwide", null, "Promoción de lucha libre mexicana", true)
        )
    }
}