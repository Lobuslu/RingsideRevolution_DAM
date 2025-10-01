    package com.example.ringsiderevolution.data.dao

    import androidx.room.*
    import com.example.ringsiderevolution.data.entities.Wrestler
    import kotlinx.coroutines.flow.Flow

    /**
     * DAO para operaciones de base de datos de luchadores
     */
    @Dao
    interface WrestlerDAO {
        // ===== OPERACIONES BÁSICAS =====
        /**
         * Inserta un nuevo luchador
         */
        @Insert(onConflict = OnConflictStrategy.REPLACE)
        suspend fun insertWrestler(wrestler: Wrestler)

        /**
         * Inserta múltiples luchadores
         */
        @Insert(onConflict = OnConflictStrategy.REPLACE)
        suspend fun insertWrestlers(wrestlers: List<Wrestler>)

        /**
         * Actualiza un luchador existente
         */
        @Update
        suspend fun updateWrestler(wrestler: Wrestler)

        /**
         * Elimina un luchador
         */
        @Delete
        suspend fun deleteWrestler(wrestler: Wrestler)

        // ===== CONSULTAS INDIVIDUALES =====
        /**
         * Obtiene un luchador por ID
         */
        @Query("SELECT * FROM wrestlers WHERE id = :wrestlerId")
        suspend fun getWrestlerById(wrestlerId: String): Wrestler?

        /**
         * Obtiene un luchador como Flow (reactivo)
         */
        @Query("SELECT * FROM wrestlers WHERE id = :wrestlerId")
        fun getWrestlerByIdFlow(wrestlerId: String): Flow<Wrestler?>

        // ===== CONSULTAS POR EMPRESA =====
        /**
         * Obtiene todos los luchadores de una empresa
         */
        @Query("SELECT * FROM wrestlers WHERE companyId = :companyId AND isActive = 1 ORDER BY name ASC")
        fun getWrestlersByCompany(companyId: String): Flow<List<Wrestler>>

        /**
         * Obtiene luchadores de WWE por marca
         */
        @Query("SELECT * FROM wrestlers WHERE companyId = 'WWE' AND brand = :brand AND isActive = 1 ORDER BY name ASC")
        fun getWWEWrestlersByBrand(brand: String): Flow<List<Wrestler>>

        /**
         * Obtiene todos los luchadores activos
         */
        @Query("SELECT * FROM wrestlers WHERE isActive = 1 ORDER BY name ASC")
        fun getAllActiveWrestlers(): Flow<List<Wrestler>>

        /**
         * Obtiene todos los luchadores (incluidos inactivos)
         */
        @Query("SELECT * FROM wrestlers ORDER BY name ASC")
        fun getAllWrestlers(): Flow<List<Wrestler>>

        // ===== BÚSQUEDAS =====
        /**
         * Busca luchadores por nombre
         */
        @Query("SELECT * FROM wrestlers WHERE name LIKE '%' || :query || '%' AND isActive = 1 ORDER BY name ASC")
        fun searchWrestlersByName(query: String): Flow<List<Wrestler>>

        /**
         * Busca luchadores por nombre real
         */
        @Query("SELECT * FROM wrestlers WHERE realName LIKE '%' || :query || '%' AND isActive = 1 ORDER BY name ASC")
        fun searchWrestlersByRealName(query: String): Flow<List<Wrestler>>

        /**
         * Búsqueda general (nombre o nombre real)
         */
        @Query("""
            SELECT * FROM wrestlers 
            WHERE (name LIKE '%' || :query || '%' OR realName LIKE '%' || :query || '%') 
            AND isActive = 1 
            ORDER BY name ASC
        """)
        fun searchWrestlers(query: String): Flow<List<Wrestler>>

        // ===== OPERACIONES ESPECÍFICAS =====
        /**
         * Actualiza la imagen de un luchador
         */
        @Query("UPDATE wrestlers SET imageUrl = :imageUrl, updatedAt = :timestamp WHERE id = :wrestlerId")
        suspend fun updateWrestlerImage(wrestlerId: String, imageUrl: String?, timestamp: Long)

        /**
         * Actualiza el conteo de seguidores
         */
        @Query("UPDATE wrestlers SET followersCount = :count, updatedAt = :timestamp WHERE id = :wrestlerId")
        suspend fun updateFollowersCount(wrestlerId: String, count: Int, timestamp: Long)

        /**
         * Incrementa el conteo de seguidores
         */
        @Query("UPDATE wrestlers SET followersCount = followersCount + 1, updatedAt = :timestamp WHERE id = :wrestlerId")
        suspend fun incrementFollowersCount(wrestlerId: String, timestamp: Long)

        /**
         * Decrementa el conteo de seguidores
         */
        @Query("UPDATE wrestlers SET followersCount = followersCount - 1, updatedAt = :timestamp WHERE id = :wrestlerId")
        suspend fun decrementFollowersCount(wrestlerId: String, timestamp: Long)

        /**
         * Actualiza la biografía de un luchador
         */
        @Query("UPDATE wrestlers SET biography = :biography, updatedAt = :timestamp WHERE id = :wrestlerId")
        suspend fun updateWrestlerBiography(wrestlerId: String, biography: String?, timestamp: Long)

        /**
         * Actualiza el estado activo de un luchador
         */
        @Query("UPDATE wrestlers SET isActive = :isActive, updatedAt = :timestamp WHERE id = :wrestlerId")
        suspend fun updateWrestlerActiveStatus(wrestlerId: String, isActive: Boolean, timestamp: Long)

        /**
         * Actualiza la marca de un luchador de WWE
         */
        @Query("UPDATE wrestlers SET brand = :brand, updatedAt = :timestamp WHERE id = :wrestlerId")
        suspend fun updateWrestlerBrand(wrestlerId: String, brand: String?, timestamp: Long)

        // ===== CONSULTAS ESTADÍSTICAS =====

        /**
         * Cuenta luchadores por empresa
         */
        @Query("SELECT COUNT(*) FROM wrestlers WHERE companyId = :companyId AND isActive = 1")
        suspend fun getWrestlersCountByCompany(companyId: String): Int

        /**
         * Cuenta luchadores de WWE por marca
         */
        @Query("SELECT COUNT(*) FROM wrestlers WHERE companyId = 'WWE' AND brand = :brand AND isActive = 1")
        suspend fun getWWEWrestlersCountByBrand(brand: String): Int

        /**
         * Obtiene el total de luchadores activos
         */
        @Query("SELECT COUNT(*) FROM wrestlers WHERE isActive = 1")
        suspend fun getTotalActiveWrestlersCount(): Int

        /**
         * Obtiene luchadores más seguidos
         */
        @Query("SELECT * FROM wrestlers WHERE isActive = 1 ORDER BY followersCount DESC LIMIT :limit")
        fun getMostFollowedWrestlers(limit: Int = 10): Flow<List<Wrestler>>

        /**
         * Obtiene luchadores más recientes
         */
        @Query("SELECT * FROM wrestlers WHERE isActive = 1 ORDER BY createdAt DESC LIMIT :limit")
        fun getNewestWrestlers(limit: Int = 10): Flow<List<Wrestler>>

        // ===== OPERACIONES DE LIMPIEZA =====
        /**
         * Elimina luchadores inactivos
         */
        @Query("DELETE FROM wrestlers WHERE isActive = 0")
        suspend fun deleteInactiveWrestlers()

        /**
         * Elimina luchadores de una empresa
         */
        @Query("DELETE FROM wrestlers WHERE companyId = :companyId")
        suspend fun deleteWrestlersByCompany(companyId: String)

        /**
         * Elimina luchador por ID
         */
        @Query("DELETE FROM wrestlers WHERE id = :wrestlerId")
        suspend fun deleteWrestlerById(wrestlerId: String)
    }