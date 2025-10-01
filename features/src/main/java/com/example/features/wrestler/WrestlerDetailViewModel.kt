package com.example.features.wrestler

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ringsiderevolution.data.entities.Wrestler
import com.example.ringsiderevolution.data.repository.WrestlerRepository
import com.example.ringsiderevolution.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WrestlerDetailViewModel @Inject constructor(
    private val wrestlerRepository: WrestlerRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WrestlerDetailUiState())
    val uiState: StateFlow<WrestlerDetailUiState> = _uiState.asStateFlow()

    fun loadWrestler(wrestlerId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            try {
                // Obtener el luchador desde Firebase/Room
                wrestlerRepository.getWrestlerByIdFlow(wrestlerId).collect { wrestler ->
                    if (wrestler != null) {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            wrestler = wrestler,
                            error = null
                        )
                    } else {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = "Luchador no encontrado",
                            wrestler = null
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Error al cargar luchador: ${e.message}",
                    wrestler = null
                )
            }
        }
    }

    fun toggleFollow() {
        val wrestler = _uiState.value.wrestler ?: return

        viewModelScope.launch {
            try {
                val currentUser = userRepository.getCurrentUser()
                if (currentUser == null) {
                    _uiState.value = _uiState.value.copy(
                        error = "Debes estar autenticado para seguir luchadores"
                    )
                    return@launch
                }

                // Por ahora, simplemente cambiar el estado local
                // TODO: Implementar lógica real de seguimiento cuando esté disponible
                val newFollowingState = !_uiState.value.isFollowing
                _uiState.value = _uiState.value.copy(isFollowing = newFollowingState)

                // Mostrar mensaje temporal
                val message = if (newFollowingState) "Siguiendo a ${wrestler.name}" else "Dejaste de seguir a ${wrestler.name}"
                _uiState.value = _uiState.value.copy(message = message)

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Error al actualizar seguimiento: ${e.message}"
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }
}

data class WrestlerDetailUiState(
    val isLoading: Boolean = false,
    val wrestler: Wrestler? = null,
    val isFollowing: Boolean = false,
    val error: String? = null,
    val message: String? = null
)