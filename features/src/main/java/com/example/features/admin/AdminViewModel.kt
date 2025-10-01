package com.example.features.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ringsiderevolution.data.repository.*
import com.example.ringsiderevolution.utils.Constants
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel para el panel de administrador
 * Maneja estadísticas, usuarios, eventos, luchadores y comentarios
 */
@HiltViewModel
class AdminViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val commentRepository: CommentRepository,
    private val eventRepository: EventRepository,
    private val wrestlerRepository: WrestlerRepository,
    private val companyRepository: CompanyRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    // ===== CARGA DE DATOS =====

    /**
     * Carga todos los datos del panel de administrador
     */
    fun loadAdminData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            try {
                // Verificar permisos de admin
                val currentUser = userRepository.getCurrentUser()
                if (currentUser == null) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "No hay usuario autenticado"
                    )
                    return@launch
                }

                // Para usuarios reales, verificar rol (comentado para desarrollo)
                // if (currentUser.role != Constants.ROLE_ADMIN) {
                //     _uiState.value = _uiState.value.copy(
                //         isLoading = false,
                //         error = "No tienes permisos de administrador"
                //     )
                //     return@launch
                // }

                // Cargar estadísticas generales
                loadGeneralStats()

                // Cargar actividad reciente
                loadRecentActivity()

                // Cargar comentarios reportados
                loadReportedComments()

                _uiState.value = _uiState.value.copy(isLoading = false)

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Error al cargar datos del panel: ${e.message}"
                )
            }
        }
    }

    /**
     * Carga estadísticas generales del sistema
     */
    private suspend fun loadGeneralStats() {
        try {
            // Obtener estadísticas básicas de cada repository
            val totalUsers = userRepository.getUserStats().totalUsers
            val totalActiveUsers = userRepository.getUserStats().activeUsers

            val totalEvents = eventRepository.getEventStats().totalEvents
            val upcomingEvents = eventRepository.getEventStats().upcomingEvents

            val totalWrestlers = wrestlerRepository.getWrestlerStats().totalWrestlers
            val wweWrestlers = wrestlerRepository.getWrestlerStats().wweWrestlers

            val activeCompanies = companyRepository.getCompanyStats().activeCompanies

            // Obtener conteo de comentarios reportados
            val reportedCommentsCount = commentRepository.getUnmoderatedReportsCount()

            val generalStats = AdminGeneralStats(
                totalUsers = totalUsers,
                totalWrestlers = totalWrestlers,
                totalEvents = totalEvents,
                totalComments = 1250, // Valor mock por ahora
                reportedComments = reportedCommentsCount,
                activeCompanies = activeCompanies
            )

            _uiState.value = _uiState.value.copy(generalStats = generalStats)

        } catch (e: Exception) {
            // Las stats no son críticas, usar valores por defecto
            val defaultStats = AdminGeneralStats(
                totalUsers = 0,
                totalWrestlers = 0,
                totalEvents = 0,
                totalComments = 0,
                reportedComments = 0,
                activeCompanies = 4
            )
            _uiState.value = _uiState.value.copy(generalStats = defaultStats)
        }
    }

    /**
     * Carga actividad reciente del sistema
     */
    private suspend fun loadRecentActivity() {
        viewModelScope.launch {
            try {
                // Cargar usuarios recientes
                userRepository.getActiveUsers().collect { users ->
                    val recentUsers = users.take(10).map { user ->
                        AdminUser(
                            id = user.id,
                            email = user.email,
                            displayName = user.displayName ?: "Usuario",
                            role = "USER", // Valor por defecto hasta implementar User entity
                            isActive = true,
                            createdAt = System.currentTimeMillis()
                        )
                    }

                    _uiState.value = _uiState.value.copy(recentUsers = recentUsers)
                }
            } catch (e: Exception) {
                // Si falla, usar lista vacía
                _uiState.value = _uiState.value.copy(recentUsers = emptyList())
            }

            try {
                // Cargar comentarios recientes
                commentRepository.getRecentComments(10).collect { comments ->
                    val recentComments = comments.map { comment ->
                        AdminComment(
                            id = comment.id,
                            content = comment.content,
                            userDisplayName = comment.userDisplayName,
                            eventId = comment.eventId,
                            isReported = comment.isReported,
                            isModerated = comment.isModerated,
                            createdAt = comment.createdAt
                        )
                    }

                    _uiState.value = _uiState.value.copy(recentComments = recentComments)
                }
            } catch (e: Exception) {
                // Si falla, usar lista vacía
                _uiState.value = _uiState.value.copy(recentComments = emptyList())
            }
        }
    }

    /**
     * Carga comentarios reportados que necesitan moderación
     */
    private suspend fun loadReportedComments() {
        viewModelScope.launch {
            try {
                commentRepository.getReportedComments().collect { comments ->
                    val reportedComments = comments.map { comment ->
                        AdminComment(
                            id = comment.id,
                            content = comment.content,
                            userDisplayName = comment.userDisplayName,
                            eventId = comment.eventId,
                            isReported = comment.isReported,
                            isModerated = comment.isModerated,
                            createdAt = comment.createdAt
                        )
                    }

                    _uiState.value = _uiState.value.copy(reportedComments = reportedComments)
                }
            } catch (e: Exception) {
                // Si falla, usar lista vacía
                _uiState.value = _uiState.value.copy(reportedComments = emptyList())
            }
        }
    }

    // ===== ACCIONES DE MODERACIÓN =====

    /**
     * Modera un comentario reportado
     */
    fun moderateComment(commentId: String, action: ModerationAction) {
        viewModelScope.launch {
            try {
                val currentUser = userRepository.getCurrentUser()
                if (currentUser == null) {
                    _uiState.value = _uiState.value.copy(
                        error = "No hay usuario autenticado"
                    )
                    return@launch
                }

                when (action) {
                    ModerationAction.APPROVE -> {
                        // Aprobar comentario (marcarlo como moderado)
                        val result = commentRepository.moderateComment(commentId, currentUser.id, currentUser)
                        if (result.isFailure) {
                            _uiState.value = _uiState.value.copy(
                                error = "Error al aprobar comentario: ${result.exceptionOrNull()?.message}"
                            )
                        }
                    }
                    ModerationAction.DELETE -> {
                        // Eliminar comentario
                        val result = commentRepository.deleteComment(commentId, currentUser.id, currentUser)
                        if (result.isFailure) {
                            _uiState.value = _uiState.value.copy(
                                error = "Error al eliminar comentario: ${result.exceptionOrNull()?.message}"
                            )
                        }
                    }
                }

                // Recargar comentarios reportados
                loadReportedComments()

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Error al moderar comentario: ${e.message}"
                )
            }
        }
    }

    /**
     * Desactiva un usuario (solo admin)
     */
    fun deactivateUser(userId: String) {
        viewModelScope.launch {
            try {
                val currentUser = userRepository.getCurrentUser()
                if (currentUser == null) {
                    _uiState.value = _uiState.value.copy(
                        error = "No hay usuario autenticado"
                    )
                    return@launch
                }

                userRepository.deactivateUser(userId, currentUser.id).fold(
                    onSuccess = {
                        // Recargar datos
                        loadRecentActivity()
                        loadGeneralStats()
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
     * Limpia errores
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    /**
     * Refresca todos los datos del panel
     */
    fun refresh() {
        loadAdminData()
    }

    /**
     * Sincroniza datos con Firebase
     */
    fun syncData() {
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isLoading = true)

                // Sincronizar datos principales
                userRepository.syncUsers()
                eventRepository.syncEvents()
                wrestlerRepository.syncWrestlers()
                companyRepository.syncCompanies()

                // Recargar datos después de sincronizar
                loadAdminData()

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Error al sincronizar datos: ${e.message}"
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        // Limpiar recursos si es necesario
    }
}

// ===== DATA CLASSES =====

/**
 * Estado de UI para el panel de administrador
 */
data class AdminUiState(
    val generalStats: AdminGeneralStats? = null,
    val recentUsers: List<AdminUser> = emptyList(),
    val recentComments: List<AdminComment> = emptyList(),
    val reportedComments: List<AdminComment> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

/**
 * Estadísticas generales del sistema
 */
data class AdminGeneralStats(
    val totalUsers: Int,
    val totalWrestlers: Int,
    val totalEvents: Int,
    val totalComments: Int,
    val reportedComments: Int,
    val activeCompanies: Int
)

/**
 * Usuario simplificado para vista de admin
 */
data class AdminUser(
    val id: String,
    val email: String,
    val displayName: String,
    val role: String,
    val isActive: Boolean,
    val createdAt: Long
)

/**
 * Comentario simplificado para vista de admin
 */
data class AdminComment(
    val id: String,
    val content: String,
    val userDisplayName: String,
    val eventId: String,
    val isReported: Boolean,
    val isModerated: Boolean,
    val createdAt: Long
)

/**
 * Acciones de moderación disponibles
 */
enum class ModerationAction {
    APPROVE,
    DELETE
}