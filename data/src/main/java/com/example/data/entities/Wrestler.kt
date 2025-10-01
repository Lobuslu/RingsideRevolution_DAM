    package com.example.ringsiderevolution.data.entities

    import androidx.room.Entity
    import androidx.room.PrimaryKey
    import com.google.firebase.firestore.DocumentSnapshot
    import com.google.firebase.firestore.Exclude
    import com.google.firebase.firestore.IgnoreExtraProperties

    @Entity(
        tableName = "wrestlers"
    )
    @IgnoreExtraProperties
    data class Wrestler(
        @PrimaryKey val id: String = "",
        val name: String = "",
        val realName: String? = null,
        val companyId: String = "",
        val brand: String? = null,
        val imageUrl: String? = null,
        val height: String? = null,
        val weight: String? = null,
        val birthPlace: String? = null,
        val specialMove: String? = null,
        val biography: String? = null,
        val isActive: Boolean = true,
        val debutDate: String? = null,
        val championships: String? = null,
        val followersCount: Int = 0,
        val createdAt: Long = System.currentTimeMillis(),
        val updatedAt: Long = System.currentTimeMillis()
    ) {
        constructor() : this("", "", null, "", null, null, null, null, null, null, null, true, null, null, 0, System.currentTimeMillis(), System.currentTimeMillis())

        @Exclude fun isWWEWrestler(): Boolean = companyId == "WWE"
        @Exclude fun getDisplayName(): String = realName?.let { "$name ($it)" } ?: name
        @Exclude fun hasCompleteProfile(): Boolean = !height.isNullOrBlank() && !weight.isNullOrBlank() && !birthPlace.isNullOrBlank() && !biography.isNullOrBlank()
        @Exclude fun hasImage(): Boolean = !imageUrl.isNullOrBlank()

        fun toMap(): Map<String, Any?> = mapOf(
            "id" to id, "name" to name, "realName" to realName, "companyId" to companyId,
            "brand" to brand, "imageUrl" to imageUrl, "height" to height, "weight" to weight,
            "birthPlace" to birthPlace, "specialMove" to specialMove, "biography" to biography,
            "isActive" to isActive, "debutDate" to debutDate, "championships" to championships,
            "followersCount" to followersCount, "createdAt" to createdAt, "updatedAt" to updatedAt
        )

        companion object {
            fun fromDocument(document: DocumentSnapshot): Wrestler? {
                return try {
                    Wrestler(
                        id = document.id, name = document.getString("name") ?: "",
                        realName = document.getString("realName"), companyId = document.getString("companyId") ?: "",
                        brand = document.getString("brand"), imageUrl = document.getString("imageUrl"),
                        height = document.getString("height"), weight = document.getString("weight"),
                        birthPlace = document.getString("birthPlace"), specialMove = document.getString("specialMove"),
                        biography = document.getString("biography"), isActive = document.getBoolean("isActive") ?: true,
                        debutDate = document.getString("debutDate"), championships = document.getString("championships"),
                        followersCount = document.getLong("followersCount")?.toInt() ?: 0,
                        createdAt = document.getLong("createdAt") ?: System.currentTimeMillis(),
                        updatedAt = document.getLong("updatedAt") ?: System.currentTimeMillis()
                    )
                } catch (e: Exception) { null }
            }
        }
    }