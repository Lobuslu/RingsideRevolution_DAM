package com.example.ringsiderevolution.data.dao

import androidx.room.*
import com.example.ringsiderevolution.data.entities.User
import kotlinx.coroutines.flow.Flow

/**
 * DAO para operaciones de base de datos de usuarios
 */
@Dao
interface UserDAO {
    // ===== OPERACIONES BÁSICAS =====

    /**
     * Inserta un nuevo usuario
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    /**
     * Actualiza un usuario existente
     */
    @Update
    suspend fun updateUser(user: User)

    /**
     * Elimina un usuario
     */
    @Delete
    suspend fun deleteUser(user: User)

    // ===== CONSULTAS INDIVIDUALES =====

    /**
     * Obtiene un usuario por ID
     */
    @Query("SELECT * FROM users WHERE id = :userId")
    suspend fun getUserById(userId: String): User?

    /**
     * Obtiene un usuario por email
     */
    @Query("SELECT * FROM users WHERE email = :email")
    suspend fun getUserByEmail(email: String): User?

    /**
     * Obtiene un usuario como Flow (reactivo)
     */
    @Query("SELECT * FROM users WHERE id = :userId")
    fun getUserByIdFlow(userId: String): Flow<User?>

    // ===== CONSULTAS DE LISTA =====

    /**
     * Obtiene todos los usuarios
     */
    @Query("SELECT * FROM users ORDER BY createdAt DESC")
    fun getAllUsers(): Flow<List<User>>

    /**
     * Obtiene usuarios por rol
     */
    @Query("SELECT * FROM users WHERE role = :role ORDER BY createdAt DESC")
    fun getUsersByRole(role: String): Flow<List<User>>

    /**
     * Obtiene solo usuarios activos
     */
    @Query("SELECT * FROM users WHERE isActive = 1 ORDER BY createdAt DESC")
    fun getActiveUsers(): Flow<List<User>>

    /**
     * Obtiene usuarios administradores
     */
    @Query("SELECT * FROM users WHERE role = 'ADMIN' ORDER BY createdAt DESC")
    fun getAdminUsers(): Flow<List<User>>

    // ===== OPERACIONES ESPECÍFICAS =====

    /**
     * Actualiza el último login de un usuario
     */
    @Query("UPDATE users SET lastLoginAt = :timestamp WHERE id = :userId")
    suspend fun updateLastLogin(userId: String, timestamp: Long)

    /**
     * Actualiza la foto de perfil de un usuario
     */
    @Query("UPDATE users SET profileImageUrl = :imageUrl, updatedAt = :timestamp WHERE id = :userId")
    suspend fun updateProfileImage(userId: String, imageUrl: String?, timestamp: Long)

    /**
     * Actualiza el nombre de un usuario
     */
    @Query("UPDATE users SET displayName = :name, updatedAt = :timestamp WHERE id = :userId")
    suspend fun updateDisplayName(userId: String, name: String, timestamp: Long)

    /**
     * Actualiza la empresa favorita de un usuario
     */
    @Query("UPDATE users SET favoriteCompany = :company, updatedAt = :timestamp WHERE id = :userId")
    suspend fun updateFavoriteCompany(userId: String, company: String?, timestamp: Long)

    /**
     * Desactiva un usuario (soft delete)
     */
    @Query("UPDATE users SET isActive = 0, updatedAt = :timestamp WHERE id = :userId")
    suspend fun deactivateUser(userId: String, timestamp: Long)

    /**
     * Activa un usuario
     */
    @Query("UPDATE users SET isActive = 1, updatedAt = :timestamp WHERE id = :userId")
    suspend fun activateUser(userId: String, timestamp: Long)

    /**
     * Actualiza el rol de un usuario (solo admin)
     */
    @Query("UPDATE users SET role = :newRole, updatedAt = :timestamp WHERE id = :userId")
    suspend fun updateUserRole(userId: String, newRole: String, timestamp: Long)

    // ===== CONSULTAS DE BÚSQUEDA =====

    /**
     * Busca usuarios por nombre
     */
    @Query("SELECT * FROM users WHERE displayName LIKE '%' || :query || '%' AND isActive = 1")
    fun searchUsersByName(query: String): Flow<List<User>>

    // ===== CONSULTAS ESTADÍSTICAS =====

    /**
     * Cuenta el total de usuarios
     */
    @Query("SELECT COUNT(*) FROM users")
    suspend fun getTotalUsersCount(): Int

    /**
     * Cuenta usuarios activos
     */
    @Query("SELECT COUNT(*) FROM users WHERE isActive = 1")
    suspend fun getActiveUsersCount(): Int

    /**
     * Cuenta usuarios por rol
     */
    @Query("SELECT COUNT(*) FROM users WHERE role = :role")
    suspend fun getUsersCountByRole(role: String): Int

    // ===== OPERACIONES DE LIMPIEZA =====

    /**
     * Elimina todos los usuarios inactivos
     */
    @Query("DELETE FROM users WHERE isActive = 0")
    suspend fun deleteInactiveUsers()

    /**
     * Elimina usuario por ID
     */
    @Query("DELETE FROM users WHERE id = :userId")
    suspend fun deleteUserById(userId: String)
}