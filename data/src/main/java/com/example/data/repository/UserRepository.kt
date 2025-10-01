package com.example.ringsiderevolution.data.repository

import com.example.ringsiderevolution.data.dao.UserDAO
import com.example.ringsiderevolution.data.entities.User
import com.example.ringsiderevolution.data.firebase.FirebaseAuthService
import com.example.ringsiderevolution.data.firebase.FirebaseFirestoreService
import com.example.ringsiderevolution.utils.Constants
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository para operaciones de usuarios
 * Coordina datos entre Room (local) y Firebase (remoto)
 */
@Singleton
class UserRepository @Inject constructor(
    private val userDAO: UserDAO,
    private val authService: FirebaseAuthService,
    private val firestoreService: FirebaseFirestoreService
) {

    // ===== OPERACIONES DE AUTENTICACIÓN =====

    /**
     * Obtiene el usuario actual
     */
    suspend fun getCurrentUser(): User? {
        val firebaseUser = authService.getCurrentUser() ?: return null

        // Primero buscar en local
        val localUser = userDAO.getUserById(firebaseUser.uid)
        if (localUser != null) {
            return localUser
        }

        // Si no está local, buscar en Firebase y guardar local
        return firestoreService.getUserById(firebaseUser.uid).fold(
            onSuccess = { remoteUser ->
                remoteUser?.let {
                    userDAO.insertUser(it)
                    it
                }
            },
            onFailure = { null }
        )
    }

    /**
     * Login con email y password
     */
    suspend fun signInWithEmail(email: String, password: String): Result<User> {
        return authService.signInWithEmail(email, password).fold(
            onSuccess = { firebaseUser ->
                val existingUser = firestoreService.getUserById(firebaseUser.uid).getOrNull()

                val user = if (existingUser != null) {
                    // Si existe, preservar TODOS sus datos y solo actualizar login
                    existingUser.copy(
                        lastLoginAt = System.currentTimeMillis(),
                        profileImageUrl = firebaseUser.photoUrl?.toString() ?: existingUser.profileImageUrl
                    )
                } else {
                    // Si no existe, crear nuevo con rol por defecto
                    User(
                        id = firebaseUser.uid,
                        email = firebaseUser.email ?: email,
                        displayName = firebaseUser.displayName,
                        profileImageUrl = firebaseUser.photoUrl?.toString(),
                        role = Constants.ROLE_USER, // Solo para usuarios nuevos
                        lastLoginAt = System.currentTimeMillis()
                    )
                }

                // Guardar en Firebase y local
                firestoreService.saveUser(user)
                userDAO.insertUser(user)
                userDAO.updateLastLogin(user.id, System.currentTimeMillis())

                Result.success(user)
            },
            onFailure = { exception ->
                Result.failure(exception)
            }
        )
    }

    /**
     * Registro con email y password
     */
    suspend fun registerWithEmail(email: String, password: String, displayName: String): Result<User> {
        return authService.registerWithEmail(email, password).fold(
            onSuccess = { firebaseUser ->
                val user = User(
                    id = firebaseUser.uid,
                    email = email,
                    displayName = displayName,
                    role = Constants.ROLE_USER,
                    isActive = true,
                    createdAt = System.currentTimeMillis(),
                    lastLoginAt = System.currentTimeMillis()
                )

                // Guardar en Firebase y local
                firestoreService.saveUser(user)
                userDAO.insertUser(user)

                Result.success(user)
            },
            onFailure = { exception ->
                Result.failure(exception)
            }
        )
    }

    /**
     * Login con Google - CORREGIDO PARA PRESERVAR ROLES
     */
    suspend fun signInWithGoogle(context: android.content.Context): Result<User> {
        return authService.signInWithGoogle(context, Constants.GOOGLE_WEB_CLIENT_ID).fold(
            onSuccess = { firebaseUser ->
                val existingUser = firestoreService.getUserById(firebaseUser.uid).getOrNull()

                val finalUser = if (existingUser != null) {
                    // Si existe, preservar TODOS sus datos
                    existingUser.copy(
                        lastLoginAt = System.currentTimeMillis(),
                        profileImageUrl = firebaseUser.photoUrl?.toString() ?: existingUser.profileImageUrl,
                        displayName = firebaseUser.displayName ?: existingUser.displayName
                    )
                } else {
                    // Solo crear nuevo si no existe
                    User(
                        id = firebaseUser.uid,
                        email = firebaseUser.email ?: "",
                        displayName = firebaseUser.displayName,
                        profileImageUrl = firebaseUser.photoUrl?.toString(),
                        role = Constants.ROLE_USER, // Solo para usuarios nuevos
                        lastLoginAt = System.currentTimeMillis()
                    )
                }

                // Guardar/actualizar
                firestoreService.saveUser(finalUser)
                userDAO.insertUser(finalUser)

                Result.success(finalUser)
            },
            onFailure = { exception ->
                Result.failure(exception)
            }
        )
    }

    /**
     * Login anónimo
     */
    suspend fun signInAnonymously(): Result<User> {
        return authService.signInAnonymously().fold(
            onSuccess = { firebaseUser ->
                val user = User(
                    id = firebaseUser.uid,
                    email = "",
                    displayName = "Usuario Anónimo",
                    role = Constants.ROLE_ANONYMOUS,
                    isActive = true,
                    lastLoginAt = System.currentTimeMillis()
                )

                // Solo guardar local (no en Firebase para anónimos)
                userDAO.insertUser(user)

                Result.success(user)
            },
            onFailure = { exception ->
                Result.failure(exception)
            }
        )
    }

    /**
     * Cerrar sesión
     */
    suspend fun signOut() {
        authService.signOut()
        // Opcional: limpiar datos locales sensibles
        userDAO.deleteInactiveUsers()
    }

    // ===== OPERACIONES DE PERFIL =====

    /**
     * Actualizar perfil de usuario
     */
    suspend fun updateProfile(
        userId: String,
        displayName: String? = null,
        profileImageUrl: String? = null,
        favoriteCompany: String? = null
    ): Result<Unit> {
        val updates = mutableMapOf<String, Any>()
        displayName?.let { updates["displayName"] = it }
        profileImageUrl?.let { updates["profileImageUrl"] = it }
        favoriteCompany?.let { updates["favoriteCompany"] = it }
        updates["updatedAt"] = System.currentTimeMillis()

        return try {
            // Actualizar en Firebase
            firestoreService.updateUser(userId, updates).getOrThrow()

            // Actualizar en local
            displayName?.let { userDAO.updateDisplayName(userId, it, System.currentTimeMillis()) }
            profileImageUrl?.let { userDAO.updateProfileImage(userId, it, System.currentTimeMillis()) }
            favoriteCompany?.let { userDAO.updateFavoriteCompany(userId, it, System.currentTimeMillis()) }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Eliminar cuenta de usuario
     */
    suspend fun deleteAccount(userId: String): Result<Unit> {
        return try {
            // Eliminar de Firebase Auth
            authService.deleteCurrentUser().getOrThrow()

            // Eliminar de Firestore
            firestoreService.deleteUser(userId).getOrThrow()

            // Eliminar de local
            userDAO.deleteUserById(userId)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ===== CONSULTAS =====

    /**
     * Obtener usuario por ID (Flow reactivo)
     */
    fun getUserByIdFlow(userId: String): Flow<User?> {
        return userDAO.getUserByIdFlow(userId)
    }

    /**
     * Obtener todos los usuarios (solo para admin)
     */
    fun getAllUsers(): Flow<List<User>> {
        return userDAO.getAllUsers()
    }

    /**
     * Obtener usuarios activos
     */
    fun getActiveUsers(): Flow<List<User>> {
        return userDAO.getActiveUsers()
    }

    /**
     * Buscar usuarios por nombre
     */
    fun searchUsers(query: String): Flow<List<User>> {
        return userDAO.searchUsersByName(query)
    }

    // ===== OPERACIONES DE ADMINISTRACIÓN =====

    /**
     * Desactivar usuario (solo admin)
     */
    suspend fun deactivateUser(userId: String, adminId: String): Result<Unit> {
        // Verificar que el admin tenga permisos
        val admin = userDAO.getUserById(adminId)
        if (admin?.isAdmin() != true) {
            return Result.failure(Exception("Sin permisos de administrador"))
        }

        return try {
            val timestamp = System.currentTimeMillis()

            // Actualizar en Firebase
            firestoreService.updateUser(userId, mapOf(
                "isActive" to false,
                "updatedAt" to timestamp
            )).getOrThrow()

            // Actualizar en local
            userDAO.deactivateUser(userId, timestamp)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Activar usuario (solo admin)
     */
    suspend fun activateUser(userId: String, adminId: String): Result<Unit> {
        // Verificar que el admin tenga permisos
        val admin = userDAO.getUserById(adminId)
        if (admin?.isAdmin() != true) {
            return Result.failure(Exception("Sin permisos de administrador"))
        }

        return try {
            val timestamp = System.currentTimeMillis()

            // Actualizar en Firebase
            firestoreService.updateUser(userId, mapOf(
                "isActive" to true,
                "updatedAt" to timestamp
            )).getOrThrow()

            // Actualizar en local
            userDAO.activateUser(userId, timestamp)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Cambiar rol de usuario (solo admin)
     */
    suspend fun updateUserRole(userId: String, newRole: String, adminId: String): Result<Unit> {
        // Verificar que el admin tenga permisos
        val admin = userDAO.getUserById(adminId)
        if (admin?.isAdmin() != true) {
            return Result.failure(Exception("Sin permisos de administrador"))
        }

        // Validar rol
        val validRoles = listOf(Constants.ROLE_USER, Constants.ROLE_ADMIN, Constants.ROLE_ANONYMOUS)
        if (newRole !in validRoles) {
            return Result.failure(Exception("Rol inválido: $newRole"))
        }

        return try {
            val timestamp = System.currentTimeMillis()

            // Actualizar en Firebase
            firestoreService.updateUser(userId, mapOf(
                "role" to newRole,
                "updatedAt" to timestamp
            )).getOrThrow()

            // Actualizar en local
            userDAO.updateUserRole(userId, newRole, timestamp)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Sincronizar usuarios con Firebase
     */
    suspend fun syncUsers(): Result<Unit> {
        return try {
            // Obtener usuarios de Firebase
            val remoteUsers = firestoreService.getAllUsers().getOrThrow()

            // Guardar en local
            remoteUsers.forEach { user ->
                userDAO.insertUser(user)
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ===== ESTADÍSTICAS =====

    /**
     * Obtener conteo de usuarios
     */
    suspend fun getUserStats(): UserStats {
        return UserStats(
            totalUsers = userDAO.getTotalUsersCount(),
            activeUsers = userDAO.getActiveUsersCount(),
            adminUsers = userDAO.getUsersCountByRole(Constants.ROLE_ADMIN),
            anonymousUsers = userDAO.getUsersCountByRole(Constants.ROLE_ANONYMOUS)
        )
    }

    // ===== UTILIDADES DE ADMINISTRACIÓN =====

    /**
     * Obtener usuario por ID de forma síncrona (para operaciones de admin)
     */
    suspend fun getUserByIdSync(userId: String): User? {
        return userDAO.getUserById(userId)
    }

    /**
     * Verificar si un usuario existe y es admin
     */
    suspend fun isUserAdmin(userId: String): Boolean {
        val user = userDAO.getUserById(userId)
        return user?.isAdmin() ?: false
    }

    /**
     * Obtener usuarios por rol específico
     */
    fun getUsersByRole(role: String): Flow<List<User>> {
        return userDAO.getUsersByRole(role)
    }
}

/**
 * Data class para estadísticas de usuarios
 */
data class UserStats(
    val totalUsers: Int,
    val activeUsers: Int,
    val adminUsers: Int,
    val anonymousUsers: Int
)