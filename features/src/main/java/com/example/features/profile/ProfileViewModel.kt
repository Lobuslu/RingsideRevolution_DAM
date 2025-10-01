package com.example.features.profile

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ringsiderevolution.data.repository.UserRepository
import com.example.ringsiderevolution.data.entities.User
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel REAL para la pantalla de perfil
 * Versión CON Hilt y Firebase real
 */
@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    // Estados adicionales para tracking
    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    init {
        loadUserProfile()
    }

    // ===== CARGA DE DATOS =====

    /**
     * Carga el perfil del usuario REAL desde Firebase
     */
    fun loadUserProfile() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            try {
                val currentUser = userRepository.getCurrentUser()

                if (currentUser != null) {
                    _isLoggedIn.value = true

                    // Convertir User de Firebase a ProfileUser para UI
                    val profileUser = ProfileUser(
                        id = currentUser.id,
                        email = currentUser.email ?: "",
                        displayName = currentUser.displayName ?: "Usuario",
                        profileImageUrl = currentUser.profileImageUrl,
                        role = currentUser.role ?: "USER",
                        favoriteCompany = currentUser.favoriteCompany,
                        createdAt = currentUser.createdAt ?: System.currentTimeMillis()
                    )

                    // Obtener estadísticas (simplificadas por ahora)
                    val userStats = getUserStats(currentUser)

                    // Obtener comentarios recientes (simulados por ahora, implementar después)
                    val recentComments = getRecentComments(currentUser.id)

                    _uiState.value = ProfileUiState(
                        user = profileUser,
                        isAnonymous = currentUser.role == "ANONYMOUS",
                        isAdmin = currentUser.role == "ADMIN",
                        userStats = userStats,
                        recentComments = recentComments,
                        isLoading = false,
                        error = null
                    )
                } else {
                    // Usuario no autenticado
                    _isLoggedIn.value = false
                    _uiState.value = ProfileUiState(
                        isAnonymous = true,
                        isLoading = false,
                        error = null
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Error cargando perfil: ${e.message}"
                )
            }
        }
    }

    // ===== ACCIONES DEL PERFIL =====

    /**
     * Actualización REAL de imagen de perfil
     */
    fun updateProfileImage(context: Context, imageUri: Uri) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            try {
                val currentUser = _uiState.value.user
                if (currentUser != null) {
                    // Actualizar en Firebase
                    val result = userRepository.updateProfile(
                        userId = currentUser.id,
                        profileImageUrl = imageUri.toString()
                    )

                    if (result.isSuccess) {
                        // Actualizar UI local
                        val updatedUser = currentUser.copy(
                            profileImageUrl = imageUri.toString()
                        )
                        _uiState.value = _uiState.value.copy(
                            user = updatedUser,
                            isLoading = false
                        )
                    } else {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = "Error actualizando imagen: ${result.exceptionOrNull()?.message}"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Error actualizando imagen: ${e.message}"
                )
            }
        }
    }

    /**
     * Actualizar displayName
     */
    fun updateDisplayName(newDisplayName: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            try {
                val currentUser = _uiState.value.user
                if (currentUser != null) {
                    val result = userRepository.updateProfile(
                        userId = currentUser.id,
                        displayName = newDisplayName
                    )

                    if (result.isSuccess) {
                        val updatedUser = currentUser.copy(displayName = newDisplayName)
                        _uiState.value = _uiState.value.copy(
                            user = updatedUser,
                            isLoading = false
                        )
                    } else {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = "Error actualizando nombre: ${result.exceptionOrNull()?.message}"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Error actualizando nombre: ${e.message}"
                )
            }
        }
    }

    /**
     * Actualizar empresa favorita
     */
    fun updateFavoriteCompany(companyId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            try {
                val currentUser = _uiState.value.user
                if (currentUser != null) {
                    val result = userRepository.updateProfile(
                        userId = currentUser.id,
                        favoriteCompany = companyId
                    )

                    if (result.isSuccess) {
                        val updatedUser = currentUser.copy(favoriteCompany = companyId)
                        _uiState.value = _uiState.value.copy(
                            user = updatedUser,
                            isLoading = false
                        )
                    } else {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = "Error actualizando empresa favorita: ${result.exceptionOrNull()?.message}"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Error actualizando empresa favorita: ${e.message}"
                )
            }
        }
    }

    /**
     * Logout REAL con Firebase
     */
    fun logout() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            try {
                userRepository.signOut()
                _isLoggedIn.value = false

                // Resetear a usuario anónimo
                _uiState.value = ProfileUiState(
                    isAnonymous = true,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Error cerrando sesión: ${e.message}"
                )
            }
        }
    }

    /**
     * Eliminación REAL de cuenta
     */
    fun deleteAccount() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            try {
                val currentUser = _uiState.value.user
                if (currentUser != null) {
                    val result = userRepository.deleteAccount(currentUser.id)

                    if (result.isSuccess) {
                        _isLoggedIn.value = false
                        _uiState.value = ProfileUiState(
                            isAnonymous = true,
                            isLoading = false
                        )
                    } else {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = "Error eliminando cuenta: ${result.exceptionOrNull()?.message}"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Error eliminando cuenta: ${e.message}"
                )
            }
        }
    }

    // ===== UTILIDADES =====

    /**
     * Limpia errores
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    /**
     * Refrescar datos del perfil
     */
    fun refresh() {
        loadUserProfile()
    }

    // ===== MÉTODOS PRIVADOS =====

    private suspend fun getUserStats(user: User): ProfileUserStats {
        try {
            val userStats = userRepository.getUserStats()
            return ProfileUserStats(
                commentsCount = userStats.totalUsers // Por ahora usar total como placeholder
            )
        } catch (e: Exception) {
            return ProfileUserStats(commentsCount = 0)
        }
    }

    private suspend fun getRecentComments(userId: String): List<ProfileComment> {
        // TODO: Implementar cuando tengas CommentRepository
        // Por ahora retornar lista vacía o datos de ejemplo
        return listOf(
            ProfileComment(
                id = "1",
                content = "¡Excelente combate!",
                eventName = "Raw",
                createdAt = System.currentTimeMillis() - 86400000
            ),
            ProfileComment(
                id = "2",
                content = "Buen evento",
                eventName = "SmackDown",
                createdAt = System.currentTimeMillis() - 172800000
            )
        )
    }

    override fun onCleared() {
        super.onCleared()
        // Limpiar recursos si es necesario
    }
}

// ===== DATA CLASSES (mantenemos las mismas) =====

/**
 * Estado de UI para la pantalla de perfil
 */
data class ProfileUiState(
    val user: ProfileUser? = null,
    val isAnonymous: Boolean = true,
    val isAdmin: Boolean = false,
    val userStats: ProfileUserStats? = null,
    val recentComments: List<ProfileComment> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

/**
 * Usuario simplificado para el perfil
 */
data class ProfileUser(
    val id: String,
    val email: String,
    val displayName: String?,
    val profileImageUrl: String?,
    val role: String,
    val favoriteCompany: String?,
    val createdAt: Long
)

/**
 * Estadísticas del usuario
 */
data class ProfileUserStats(
    val commentsCount: Int
)

/**
 * Comentario para vista previa en perfil
 */
data class ProfileComment(
    val id: String,
    val content: String,
    val eventName: String,
    val createdAt: Long
)