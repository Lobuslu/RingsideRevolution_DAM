package com.example.features.admin.users

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ringsiderevolution.data.repository.UserRepository
import com.example.ringsiderevolution.utils.Constants
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel para la gestión de usuarios en el panel de administrador
 */
@HiltViewModel
class UsersManagementViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(UsersManagementUiState())
    val uiState: StateFlow<UsersManagementUiState> = _uiState.asStateFlow()

    // ===== CARGA DE DATOS =====

    /**
     * Carga todos los usuarios del sistema
     */
    fun loadUsers() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            try {
                // Verificar permisos de admin
                val currentUser = userRepository.getCurrentUser()
                if (currentUser?.isAdmin() != true) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "No tienes permisos de administrador"
                    )
                    return@launch
                }

                // Cargar usuarios
                userRepository.getAllUsers().collect { users ->
                    val userManagementList = users.map { user ->
                        UserManagementItem(
                            id = user.id,
                            email = user.email,
                            displayName = user.displayName ?: "Usuario sin nombre",
                            role = user.role,
                            isActive = user.isActive,
                            profileImageUrl = user.profileImageUrl,
                            favoriteCompany = user.favoriteCompany,
                            createdAt = user.createdAt,
                            lastLoginAt = user.lastLoginAt,
                            commentsCount = 0, // Se cargará después
                            eventsFollowed = 0  // Se cargará después
                        )
                    }

                    _uiState.value = _uiState.value.copy(
                        users = userManagementList,
                        filteredUsers = userManagementList,
                        isLoading = false,
                        error = null
                    )

                    // Cargar estadísticas adicionales
                    loadUserStats(userManagementList)
                }

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Error al cargar usuarios: ${e.message}"
                )
            }
        }
    }

    /**
     * Carga estadísticas adicionales para cada usuario
     */
    private fun loadUserStats(users: List<UserManagementItem>) {
        viewModelScope.launch {
            // TODO: Implementar carga de estadísticas reales
            // Por ahora usar valores mock
            val updatedUsers = users.map { user ->
                user.copy(
                    commentsCount = (0..50).random(), // Mock
                    eventsFollowed = (0..20).random()  // Mock
                )
            }

            _uiState.value = _uiState.value.copy(
                users = updatedUsers,
                filteredUsers = applyFilters(updatedUsers, _uiState.value.currentFilters)
            )
        }
    }

    // ===== FILTROS Y BÚSQUEDA =====

    /**
     * Aplica filtros a la lista de usuarios
     */
    fun applyFilters(filters: UserFilters) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                currentFilters = filters,
                filteredUsers = applyFilters(_uiState.value.users, filters)
            )
        }
    }

    private fun applyFilters(users: List<UserManagementItem>, filters: UserFilters): List<UserManagementItem> {
        return users.filter { user ->
            // Filtro por estado activo/inactivo
            val statusFilter = when (filters.status) {
                UserStatusFilter.ALL -> true
                UserStatusFilter.ACTIVE -> user.isActive
                UserStatusFilter.INACTIVE -> !user.isActive
            }

            // Filtro por rol
            val roleFilter = when (filters.role) {
                UserRoleFilter.ALL -> true
                UserRoleFilter.USER -> user.role == Constants.ROLE_USER
                UserRoleFilter.ADMIN -> user.role == Constants.ROLE_ADMIN
                UserRoleFilter.ANONYMOUS -> user.role == Constants.ROLE_ANONYMOUS
            }

            // Filtro por búsqueda de texto
            val searchFilter = filters.searchQuery.isEmpty() ||
                    user.email.contains(filters.searchQuery, ignoreCase = true) ||
                    user.displayName.contains(filters.searchQuery, ignoreCase = true)

            statusFilter && roleFilter && searchFilter
        }.sortedWith(compareByDescending<UserManagementItem> { it.lastLoginAt }.thenBy { it.displayName })
    }

    /**
     * Actualiza la consulta de búsqueda
     */
    fun updateSearchQuery(query: String) {
        val newFilters = _uiState.value.currentFilters.copy(searchQuery = query)
        applyFilters(newFilters)
    }

    // ===== ACCIONES DE ADMINISTRACIÓN =====

    /**
     * Cambia el rol de un usuario
     */
    fun changeUserRole(userId: String, newRole: String) {
        viewModelScope.launch {
            try {
                val currentUser = userRepository.getCurrentUser()
                if (currentUser?.isAdmin() != true) {
                    _uiState.value = _uiState.value.copy(
                        error = "No tienes permisos de administrador"
                    )
                    return@launch
                }

                // Prevenir que el admin actual se quite sus propios permisos
                if (userId == currentUser.id && newRole != Constants.ROLE_ADMIN) {
                    _uiState.value = _uiState.value.copy(
                        error = "No puedes quitarte tus propios permisos de administrador"
                    )
                    return@launch
                }

                // Actualizar rol en la base de datos
                userRepository.updateUserRole(userId, newRole, currentUser.id).fold(
                    onSuccess = {
                        // Actualizar lista local
                        updateUserInList(userId) { user ->
                            user.copy(role = newRole)
                        }
                        _uiState.value = _uiState.value.copy(
                            message = "Rol actualizado correctamente"
                        )
                    },
                    onFailure = { error ->
                        _uiState.value = _uiState.value.copy(
                            error = "Error al cambiar rol: ${error.message}"
                        )
                    }
                )

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Error inesperado: ${e.message}"
                )
            }
        }
    }

    /**
     * Activa/desactiva un usuario
     */
    fun toggleUserActiveStatus(userId: String) {
        viewModelScope.launch {
            try {
                val currentUser = userRepository.getCurrentUser()
                if (currentUser?.isAdmin() != true) {
                    _uiState.value = _uiState.value.copy(
                        error = "No tienes permisos de administrador"
                    )
                    return@launch
                }

                // Prevenir que el admin actual se desactive a sí mismo
                if (userId == currentUser.id) {
                    _uiState.value = _uiState.value.copy(
                        error = "No puedes desactivar tu propia cuenta"
                    )
                    return@launch
                }

                val user = _uiState.value.users.find { it.id == userId }
                val newActiveStatus = !(user?.isActive ?: true)

                if (newActiveStatus) {
                    // Activar usuario
                    userRepository.activateUser(userId, currentUser.id).fold(
                        onSuccess = {
                            updateUserInList(userId) { user ->
                                user.copy(isActive = true)
                            }
                            _uiState.value = _uiState.value.copy(
                                message = "Usuario activado correctamente"
                            )
                        },
                        onFailure = { error ->
                            _uiState.value = _uiState.value.copy(
                                error = "Error al activar usuario: ${error.message}"
                            )
                        }
                    )
                } else {
                    // Desactivar usuario
                    userRepository.deactivateUser(userId, currentUser.id).fold(
                        onSuccess = {
                            updateUserInList(userId) { user ->
                                user.copy(isActive = false)
                            }
                            _uiState.value = _uiState.value.copy(
                                message = "Usuario desactivado correctamente"
                            )
                        },
                        onFailure = { error ->
                            _uiState.value = _uiState.value.copy(
                                error = "Error al desactivar usuario: ${error.message}"
                            )
                        }
                    )
                }

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Error inesperado: ${e.message}"
                )
            }
        }
    }

    /**
     * Desactiva un usuario permanentemente (en lugar de eliminar)
     */
    fun deactivateUserPermanently(userId: String) {
        viewModelScope.launch {
            try {
                val currentUser = userRepository.getCurrentUser()
                if (currentUser?.isAdmin() != true) {
                    _uiState.value = _uiState.value.copy(
                        error = "No tienes permisos de administrador"
                    )
                    return@launch
                }

                // Prevenir que el admin actual se desactive a sí mismo
                if (userId == currentUser.id) {
                    _uiState.value = _uiState.value.copy(
                        error = "No puedes desactivar tu propia cuenta"
                    )
                    return@launch
                }

                // Desactivar usuario permanentemente
                userRepository.deactivateUser(userId, currentUser.id).fold(
                    onSuccess = {
                        updateUserInList(userId) { user ->
                            user.copy(isActive = false)
                        }
                        _uiState.value = _uiState.value.copy(
                            message = "Usuario desactivado permanentemente"
                        )
                    },
                    onFailure = { error ->
                        _uiState.value = _uiState.value.copy(
                            error = "Error al desactivar usuario: ${error.message}"
                        )
                    }
                )

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Error inesperado: ${e.message}"
                )
            }
        }
    }

    // ===== UTILIDADES =====

    /**
     * Actualiza un usuario en la lista local
     */
    private fun updateUserInList(userId: String, update: (UserManagementItem) -> UserManagementItem) {
        val updatedUsers = _uiState.value.users.map { user ->
            if (user.id == userId) update(user) else user
        }
        _uiState.value = _uiState.value.copy(
            users = updatedUsers,
            filteredUsers = applyFilters(updatedUsers, _uiState.value.currentFilters)
        )
    }

    /**
     * Limpia mensajes de error
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    /**
     * Limpia mensajes de éxito
     */
    fun clearMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }

    /**
     * Refresca los datos
     */
    fun refresh() {
        loadUsers()
    }
}

// ===== DATA CLASSES =====

/**
 * Estado de UI para la gestión de usuarios
 */
data class UsersManagementUiState(
    val users: List<UserManagementItem> = emptyList(),
    val filteredUsers: List<UserManagementItem> = emptyList(),
    val currentFilters: UserFilters = UserFilters(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val message: String? = null
)

/**
 * Item de usuario para la vista de administración
 */
data class UserManagementItem(
    val id: String,
    val email: String,
    val displayName: String,
    val role: String,
    val isActive: Boolean,
    val profileImageUrl: String?,
    val favoriteCompany: String?,
    val createdAt: Long,
    val lastLoginAt: Long,
    val commentsCount: Int,
    val eventsFollowed: Int
)

/**
 * Filtros para la lista de usuarios
 */
data class UserFilters(
    val searchQuery: String = "",
    val status: UserStatusFilter = UserStatusFilter.ALL,
    val role: UserRoleFilter = UserRoleFilter.ALL
)

/**
 * Filtros de estado de usuario
 */
enum class UserStatusFilter {
    ALL, ACTIVE, INACTIVE
}

/**
 * Filtros de rol de usuario
 */
enum class UserRoleFilter {
    ALL, USER, ADMIN, ANONYMOUS
}