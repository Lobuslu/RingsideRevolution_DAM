package com.example.features.admin.comments

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ringsiderevolution.data.repository.CommentRepository
import com.example.ringsiderevolution.data.repository.EventRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CommentsManagementViewModel @Inject constructor(
    private val commentRepository: CommentRepository,
    private val eventRepository: EventRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CommentsManagementUiState())
    val uiState: StateFlow<CommentsManagementUiState> = _uiState.asStateFlow()

    fun loadComments() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            try {
                // Cargar TODOS los comentarios (no solo reportados)
                commentRepository.getAllComments().collect { comments ->
                    val commentManagementList = comments.map { comment ->
                        CommentManagementItem(
                            id = comment.id,
                            content = comment.content,
                            userDisplayName = comment.userDisplayName,
                            eventId = comment.eventId,
                            eventName = "Evento ${comment.eventId.take(8)}", // Mock por ahora
                            isReported = comment.isReported,
                            isModerated = comment.isModerated,
                            isEdited = comment.isEdited,
                            likesCount = comment.likesCount,
                            repliesCount = comment.repliesCount,
                            createdAt = comment.createdAt
                        )
                    }

                    _uiState.value = _uiState.value.copy(
                        comments = commentManagementList,
                        filteredComments = commentManagementList,
                        isLoading = false
                    )
                }

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Error al cargar comentarios: ${e.message}"
                )
            }
        }
    }

    fun approveComment(commentId: String) {
        viewModelScope.launch {
            try {
                // TODO: Implementar aprobación de comentarios
                val updatedComments = _uiState.value.comments.map { comment ->
                    if (comment.id == commentId) {
                        comment.copy(isModerated = true, isReported = false)
                    } else {
                        comment
                    }
                }

                _uiState.value = _uiState.value.copy(
                    comments = updatedComments,
                    filteredComments = applyCurrentFilters(updatedComments),
                    message = "Comentario aprobado correctamente"
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Error al aprobar comentario: ${e.message}"
                )
            }
        }
    }

    fun deleteComment(commentId: String) {
        viewModelScope.launch {
            try {
                // Eliminar comentario de la lista local
                val updatedComments = _uiState.value.comments.filter { it.id != commentId }

                _uiState.value = _uiState.value.copy(
                    comments = updatedComments,
                    filteredComments = applyCurrentFilters(updatedComments),
                    message = "Comentario eliminado correctamente"
                )

                // TODO: Implementar eliminación real en el repository
                // commentRepository.deleteComment(commentId)

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Error al eliminar comentario: ${e.message}"
                )
            }
        }
    }

    fun applyFilters(filters: CommentFilters) {
        val filtered = applyCurrentFilters(_uiState.value.comments, filters)

        _uiState.value = _uiState.value.copy(
            currentFilters = filters,
            filteredComments = filtered
        )
    }

    private fun applyCurrentFilters(
        comments: List<CommentManagementItem>,
        filters: CommentFilters = _uiState.value.currentFilters
    ): List<CommentManagementItem> {
        return comments.filter { comment ->
            var matches = true

            // Si showReported está activo, solo mostrar reportados
            if (filters.showReported) {
                matches = matches && comment.isReported
            }

            // Si showModerated está activo, solo mostrar moderados
            if (filters.showModerated) {
                matches = matches && comment.isModerated
            }

            // Filtro de búsqueda
            if (filters.searchQuery.isNotEmpty()) {
                matches = matches && (
                        comment.content.contains(filters.searchQuery, ignoreCase = true) ||
                                comment.userDisplayName.contains(filters.searchQuery, ignoreCase = true)
                        )
            }

            matches
        }
    }

    fun updateSearchQuery(query: String) {
        val newFilters = _uiState.value.currentFilters.copy(searchQuery = query)
        applyFilters(newFilters)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }

    fun refresh() {
        loadComments()
    }
}

// Data classes para el ViewModel
data class CommentsManagementUiState(
    val comments: List<CommentManagementItem> = emptyList(),
    val filteredComments: List<CommentManagementItem> = emptyList(),
    val currentFilters: CommentFilters = CommentFilters(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val message: String? = null
)

data class CommentManagementItem(
    val id: String,
    val content: String,
    val userDisplayName: String,
    val eventId: String,
    val eventName: String,
    val isReported: Boolean,
    val isModerated: Boolean,
    val isEdited: Boolean,
    val likesCount: Int,
    val repliesCount: Int,
    val createdAt: Long
)

data class CommentFilters(
    val searchQuery: String = "",
    val showReported: Boolean = false,  // Cambiado a false por defecto
    val showModerated: Boolean = false,
    val showDeleted: Boolean = false
)