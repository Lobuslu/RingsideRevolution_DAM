package com.example.features.admin.events

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ringsiderevolution.data.entities.Event
import com.example.ringsiderevolution.data.repository.EventRepository
import com.example.ringsiderevolution.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

@HiltViewModel
class AddEventViewModel @Inject constructor(
    private val eventRepository: EventRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddEventUiState())
    val uiState: StateFlow<AddEventUiState> = _uiState.asStateFlow()

    // Estados individuales
    private val _eventName = MutableStateFlow("")
    private val _company = MutableStateFlow("")
    private val _brand = MutableStateFlow<String?>(null)
    private val _date = MutableStateFlow(0L)
    private val _location = MutableStateFlow("")
    private val _venue = MutableStateFlow("")
    private val _description = MutableStateFlow("")
    private val _status = MutableStateFlow("UPCOMING")
    private val _isLoading = MutableStateFlow(false)
    private val _error = MutableStateFlow<String?>(null)
    private val _isSuccess = MutableStateFlow(false)

    init {
        // Combinar todos los estados en un solo UI State
        viewModelScope.launch {
            combine(
                listOf(
                    _eventName,
                    _company,
                    _brand,
                    _date,
                    _location,
                    _venue,
                    _description,
                    _status,
                    _isLoading,
                    _error,
                    _isSuccess
                )
            ) { values ->
                val eventName = values[0] as String
                val company = values[1] as String
                val brand = values[2] as String?
                val date = values[3] as Long
                val location = values[4] as String
                val venue = values[5] as String
                val description = values[6] as String
                val status = values[7] as String
                val isLoading = values[8] as Boolean
                val error = values[9] as String?
                val isSuccess = values[10] as Boolean

                AddEventUiState(
                    eventName = eventName,
                    company = company,
                    brand = brand,
                    date = date,
                    location = location,
                    venue = venue,
                    description = description,
                    status = status,
                    isLoading = isLoading,
                    error = error,
                    isSuccess = isSuccess,
                    eventNameError = validateEventName(eventName),
                    companyError = validateCompany(company),
                    dateError = validateDate(date),
                    isFormValid = isFormValid(eventName, company, date)
                )
            }.collect { newState ->
                _uiState.value = newState
            }
        }

        // Verificar permisos de admin al inicializar
        checkAdminPermissions()
    }

    // ===== ACTIONS =====

    fun updateEventName(eventName: String) {
        _eventName.value = eventName
        clearError()
    }

    fun updateCompany(company: String) {
        _company.value = company
        // Limpiar brand si no es WWE
        if (company != "WWE") {
            _brand.value = null
        }
        clearError()
    }

    fun updateBrand(brand: String) {
        _brand.value = brand
        clearError()
    }

    fun updateDate(date: Long) {
        _date.value = date
        clearError()
    }

    fun updateLocation(location: String) {
        _location.value = location
        clearError()
    }

    fun updateVenue(venue: String) {
        _venue.value = venue
        clearError()
    }

    fun updateDescription(description: String) {
        _description.value = description
        clearError()
    }

    fun updateStatus(status: String) {
        _status.value = status
        clearError()
    }

    fun clearError() {
        _error.value = null
    }

    // ===== CREAR EVENTO =====

    fun createEvent() {
        if (!isFormValid(_eventName.value, _company.value, _date.value)) {
            _error.value = "Por favor completa todos los campos obligatorios"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                // Verificar permisos de admin
                val currentUser = userRepository.getCurrentUser()
                if (currentUser == null) {
                    _error.value = "No hay usuario autenticado"
                    _isLoading.value = false
                    return@launch
                }

                // Comentado para desarrollo - descomentar en producción
                // if (currentUser.role != "ADMIN") {
                //     _error.value = "No tienes permisos de administrador"
                //     _isLoading.value = false
                //     return@launch
                // }

                // Crear evento
                val event = Event(
                    id = generateEventId(),
                    name = _eventName.value,
                    companyId = _company.value,
                    brand = _brand.value,
                    date = _date.value,
                    location = _location.value.takeIf { it.isNotBlank() },
                    venue = _venue.value.takeIf { it.isNotBlank() },
                    status = _status.value,
                    description = _description.value.takeIf { it.isNotBlank() },
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )

                // Guardar evento en repository
                val result = eventRepository.createEvent(event)

                if (result.isSuccess) {
                    _isSuccess.value = true
                    _isLoading.value = false

                    // Resetear formulario
                    resetForm()
                } else {
                    _error.value = result.exceptionOrNull()?.message ?: "Error desconocido al crear evento"
                    _isLoading.value = false
                }

            } catch (e: Exception) {
                _error.value = "Error al crear evento: ${e.message}"
                _isLoading.value = false
            }
        }
    }

    // ===== VALIDACIONES =====

    private fun validateEventName(eventName: String): String? {
        return when {
            eventName.isBlank() -> "El nombre del evento es obligatorio"
            eventName.length < 3 -> "El nombre debe tener al menos 3 caracteres"
            eventName.length > 100 -> "El nombre no puede exceder 100 caracteres"
            else -> null
        }
    }

    private fun validateCompany(company: String): String? {
        return when {
            company.isBlank() -> "La empresa es obligatoria"
            company !in listOf("WWE", "AEW", "CMLL", "AAA") -> "Empresa no válida"
            else -> null
        }
    }

    private fun validateDate(date: Long): String? {
        return when {
            date <= 0 -> "La fecha es obligatoria"
            date < System.currentTimeMillis() - 86400000 -> "La fecha no puede ser anterior a ayer"
            else -> null
        }
    }

    private fun isFormValid(eventName: String, company: String, date: Long): Boolean {
        return validateEventName(eventName) == null &&
                validateCompany(company) == null &&
                validateDate(date) == null
    }

    // ===== UTILIDADES =====

    private fun generateEventId(): String {
        return "event_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(8)}"
    }

    private fun resetForm() {
        _eventName.value = ""
        _company.value = ""
        _brand.value = null
        _date.value = 0L
        _location.value = ""
        _venue.value = ""
        _description.value = ""
        _status.value = "UPCOMING"
        _error.value = null
        _isSuccess.value = false
    }

    private fun checkAdminPermissions() {
        viewModelScope.launch {
            try {
                val currentUser = userRepository.getCurrentUser()
                if (currentUser == null) {
                    _error.value = "No hay usuario autenticado"
                    return@launch
                }

                // Para desarrollo, permitir a todos los usuarios autenticados
                // En producción, descomentar esta validación:
                // if (currentUser.role != "ADMIN") {
                //     _error.value = "No tienes permisos de administrador"
                //     return@launch
                // }

            } catch (e: Exception) {
                _error.value = "Error verificando permisos: ${e.message}"
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        resetForm()
    }
}

// ===== DATA CLASS =====

data class AddEventUiState(
    val eventName: String = "",
    val company: String = "",
    val brand: String? = null,
    val date: Long = 0L,
    val location: String = "",
    val venue: String = "",
    val description: String = "",
    val status: String = "UPCOMING",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false,
    val eventNameError: String? = null,
    val companyError: String? = null,
    val dateError: String? = null,
    val isFormValid: Boolean = false
)