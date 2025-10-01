package com.example.features.events

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ringsiderevolution.data.entities.Comment  // ✅ IMPORT CORREGIDO
import com.example.ringsiderevolution.data.repository.CommentRepository
import com.example.ringsiderevolution.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CommentViewModel @Inject constructor(
    private val commentRepository: CommentRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    // ✅ CORREGIDO - Usar import en lugar del path completo
    private val _mainComments = MutableStateFlow<List<Comment>>(emptyList())
    val mainComments: StateFlow<List<Comment>> = _mainComments.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun loadCommentsForEvent(eventId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null  // ✅ Limpiar error al recargar
            try {
                commentRepository.getMainCommentsByEvent(eventId).collect { comments ->
                    _mainComments.value = comments
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error al cargar comentarios: ${e.message}"
                _isLoading.value = false
            }
        }
    }

    fun addComment(eventId: String, content: String) {
        if (content.isBlank()) {
            _errorMessage.value = "El comentario no puede estar vacío"
            return
        }

        viewModelScope.launch {
            _errorMessage.value = null  // ✅ Limpiar error antes de la operación
            try {
                // Obtener usuario actual
                val currentUser = userRepository.getCurrentUser()
                if (currentUser == null) {
                    _errorMessage.value = "Debes iniciar sesión para comentar"
                    return@launch
                }

                if (!currentUser.canComment()) {
                    _errorMessage.value = "No tienes permisos para comentar"
                    return@launch
                }

                val result = commentRepository.createComment(
                    userId = currentUser.id,
                    eventId = eventId,
                    content = content,
                    userDisplayName = currentUser.displayName ?: currentUser.email.split("@")[0],
                    userProfileImageUrl = currentUser.profileImageUrl
                )

                if (result.isSuccess) {
                    // Recargar comentarios después de agregar uno nuevo
                    loadCommentsForEvent(eventId)
                } else {
                    _errorMessage.value = result.exceptionOrNull()?.message ?: "Error al agregar comentario"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error al agregar comentario: ${e.message}"
            }
        }
    }

    fun likeComment(commentId: String) {
        viewModelScope.launch {
            _errorMessage.value = null  // ✅ Limpiar error antes de la operación
            try {
                val currentUser = userRepository.getCurrentUser()
                if (currentUser == null) {
                    _errorMessage.value = "Debes iniciar sesión para dar like"
                    return@launch
                }

                val result = commentRepository.likeComment(commentId, currentUser.id)
                if (result.isSuccess) {
                    // Recargar comentarios para actualizar los likes
                    // Buscar el eventId del primer comentario o mantener track del eventId actual
                    _mainComments.value.firstOrNull()?.eventId?.let { eventId ->
                        loadCommentsForEvent(eventId)
                    }
                } else {
                    _errorMessage.value = result.exceptionOrNull()?.message ?: "Error al dar like"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error al dar like: ${e.message}"
            }
        }
    }

    fun clearErrorMessage() {
        _errorMessage.value = null
    }
}