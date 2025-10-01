package com.example.features.admin.wrestlers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ringsiderevolution.data.entities.Wrestler
import com.example.ringsiderevolution.data.repository.WrestlerRepository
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
class AddWrestlerViewModel @Inject constructor(
    private val wrestlerRepository: WrestlerRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddWrestlerUiState())
    val uiState: StateFlow<AddWrestlerUiState> = _uiState.asStateFlow()

    // Estados individuales
    private val _name = MutableStateFlow("")
    private val _realName = MutableStateFlow("")
    private val _company = MutableStateFlow("")
    private val _brand = MutableStateFlow<String?>(null)
    private val _height = MutableStateFlow("")
    private val _weight = MutableStateFlow("")
    private val _birthPlace = MutableStateFlow("")
    private val _specialMove = MutableStateFlow("")
    private val _biography = MutableStateFlow("")
    private val _debutDate = MutableStateFlow("")
    private val _championships = MutableStateFlow("")
    private val _isActive = MutableStateFlow(true)
    private val _isLoading = MutableStateFlow(false)
    private val _error = MutableStateFlow<String?>(null)
    private val _isSuccess = MutableStateFlow(false)

    init {
        // Combinar todos los estados en un solo UI State
        viewModelScope.launch {
            combine(
                listOf(
                    _name,
                    _realName,
                    _company,
                    _brand,
                    _height,
                    _weight,
                    _birthPlace,
                    _specialMove,
                    _biography,
                    _debutDate,
                    _championships,
                    _isActive,
                    _isLoading,
                    _error,
                    _isSuccess
                )
            ) { values ->
                val name = values[0] as String
                val realName = values[1] as String
                val company = values[2] as String
                val brand = values[3] as String?
                val height = values[4] as String
                val weight = values[5] as String
                val birthPlace = values[6] as String
                val specialMove = values[7] as String
                val biography = values[8] as String
                val debutDate = values[9] as String
                val championships = values[10] as String
                val isActive = values[11] as Boolean
                val isLoading = values[12] as Boolean
                val error = values[13] as String?
                val isSuccess = values[14] as Boolean

                AddWrestlerUiState(
                    name = name,
                    realName = realName,
                    company = company,
                    brand = brand,
                    height = height,
                    weight = weight,
                    birthPlace = birthPlace,
                    specialMove = specialMove,
                    biography = biography,
                    debutDate = debutDate,
                    championships = championships,
                    isActive = isActive,
                    isLoading = isLoading,
                    error = error,
                    isSuccess = isSuccess,
                    nameError = validateName(name),
                    companyError = validateCompany(company),
                    isFormValid = isFormValid(name, company)
                )
            }.collect { newState ->
                _uiState.value = newState
            }
        }

        // Verificar permisos de admin al inicializar
        checkAdminPermissions()
    }

    // ===== ACTIONS =====

    fun updateName(name: String) {
        _name.value = name
        clearError()
    }

    fun updateRealName(realName: String) {
        _realName.value = realName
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

    fun updateHeight(height: String) {
        _height.value = height
        clearError()
    }

    fun updateWeight(weight: String) {
        _weight.value = weight
        clearError()
    }

    fun updateBirthPlace(birthPlace: String) {
        _birthPlace.value = birthPlace
        clearError()
    }

    fun updateSpecialMove(specialMove: String) {
        _specialMove.value = specialMove
        clearError()
    }

    fun updateBiography(biography: String) {
        _biography.value = biography
        clearError()
    }

    fun updateDebutDate(debutDate: String) {
        _debutDate.value = debutDate
        clearError()
    }

    fun updateChampionships(championships: String) {
        _championships.value = championships
        clearError()
    }

    fun updateIsActive(isActive: Boolean) {
        _isActive.value = isActive
        clearError()
    }

    fun clearError() {
        _error.value = null
    }

    // ===== CREAR LUCHADOR =====

    fun createWrestler() {
        if (!isFormValid(_name.value, _company.value)) {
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

                // Crear luchador
                val wrestler = Wrestler(
                    id = generateWrestlerId(),
                    name = _name.value,
                    realName = _realName.value.takeIf { it.isNotBlank() },
                    companyId = _company.value,
                    brand = _brand.value,
                    height = _height.value.takeIf { it.isNotBlank() },
                    weight = _weight.value.takeIf { it.isNotBlank() },
                    birthPlace = _birthPlace.value.takeIf { it.isNotBlank() },
                    specialMove = _specialMove.value.takeIf { it.isNotBlank() },
                    biography = _biography.value.takeIf { it.isNotBlank() },
                    debutDate = _debutDate.value.takeIf { it.isNotBlank() },
                    championships = _championships.value.takeIf { it.isNotBlank() },
                    isActive = _isActive.value,
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )

                // Guardar luchador en repository
                val result = wrestlerRepository.createWrestler(wrestler)

                if (result.isSuccess) {
                    _isSuccess.value = true
                    _isLoading.value = false

                    // Resetear formulario
                    resetForm()
                } else {
                    _error.value = result.exceptionOrNull()?.message ?: "Error desconocido al crear luchador"
                    _isLoading.value = false
                }

            } catch (e: Exception) {
                _error.value = "Error al crear luchador: ${e.message}"
                _isLoading.value = false
            }
        }
    }

    // ===== VALIDACIONES =====

    private fun validateName(name: String): String? {
        return when {
            name.isBlank() -> "El nombre del luchador es obligatorio"
            name.length < 2 -> "El nombre debe tener al menos 2 caracteres"
            name.length > 100 -> "El nombre no puede exceder 100 caracteres"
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

    private fun isFormValid(name: String, company: String): Boolean {
        return validateName(name) == null && validateCompany(company) == null
    }

    // ===== UTILIDADES =====

    private fun generateWrestlerId(): String {
        return "wrestler_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(8)}"
    }

    private fun resetForm() {
        _name.value = ""
        _realName.value = ""
        _company.value = ""
        _brand.value = null
        _height.value = ""
        _weight.value = ""
        _birthPlace.value = ""
        _specialMove.value = ""
        _biography.value = ""
        _debutDate.value = ""
        _championships.value = ""
        _isActive.value = true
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

data class AddWrestlerUiState(
    val name: String = "",
    val realName: String = "",
    val company: String = "",
    val brand: String? = null,
    val height: String = "",
    val weight: String = "",
    val birthPlace: String = "",
    val specialMove: String = "",
    val biography: String = "",
    val debutDate: String = "",
    val championships: String = "",
    val isActive: Boolean = true,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false,
    val nameError: String? = null,
    val companyError: String? = null,
    val isFormValid: Boolean = false
)