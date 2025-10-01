package com.example.features.auth

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ringsiderevolution.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel REAL para la pantalla de autenticación
 * Versión CON Hilt y Firebase real
 */
@HiltViewModel
class AuthViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    // Estados individuales (mantenemos la misma estructura)
    private val _authMode = MutableStateFlow(AuthMode.LOGIN)
    private val _email = MutableStateFlow("")
    private val _password = MutableStateFlow("")
    private val _displayName = MutableStateFlow("")
    private val _isPasswordVisible = MutableStateFlow(false)
    private val _isLoading = MutableStateFlow(false)
    private val _error = MutableStateFlow<String?>(null)
    private val _isSuccess = MutableStateFlow(false)

    // Estado adicional para tracking de autenticación
    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    init {
        // Verificar estado de autenticación al inicializar
        checkAuthStatus()

        // Combinar todos los estados en un solo UI State (misma lógica)
        viewModelScope.launch {
            combine(
                listOf(
                    _authMode,
                    _email,
                    _password,
                    _displayName,
                    _isPasswordVisible,
                    _isLoading,
                    _error,
                    _isSuccess
                )
            ) { values ->
                val authMode = values[0] as AuthMode
                val email = values[1] as String
                val password = values[2] as String
                val displayName = values[3] as String
                val isPasswordVisible = values[4] as Boolean
                val isLoading = values[5] as Boolean
                val error = values[6] as String?
                val isSuccess = values[7] as Boolean

                AuthUiState(
                    authMode = authMode,
                    email = email,
                    password = password,
                    displayName = displayName,
                    isPasswordVisible = isPasswordVisible,
                    isLoading = isLoading,
                    error = error,
                    isSuccess = isSuccess,
                    emailError = validateEmail(email),
                    passwordError = validatePassword(password),
                    displayNameError = validateDisplayName(displayName, authMode),
                    isFormValid = isFormValid(authMode, email, password, displayName)
                )
            }.collect { newState ->
                _uiState.value = newState
            }
        }
    }

    /**
     * Verificar estado de autenticación actual
     */
    private fun checkAuthStatus() {
        viewModelScope.launch {
            try {
                val currentUser = userRepository.getCurrentUser()
                _isLoggedIn.value = currentUser != null
            } catch (e: Exception) {
                _error.value = "Error verificando autenticación: ${e.message}"
            }
        }
    }

    // ===== ACTIONS (mantenemos la misma interfaz) =====

    fun setAuthMode(mode: AuthMode) {
        _authMode.value = mode
        clearError()
    }

    fun updateEmail(email: String) {
        _email.value = email
        clearError()
    }

    fun updatePassword(password: String) {
        _password.value = password
        clearError()
    }

    fun updateDisplayName(displayName: String) {
        _displayName.value = displayName
        clearError()
    }

    fun togglePasswordVisibility() {
        _isPasswordVisible.value = !_isPasswordVisible.value
    }

    fun clearError() {
        _error.value = null
    }

    // ===== AUTENTICACIÓN REAL CON FIREBASE =====

    /**
     * Login con email - FIREBASE REAL
     */
    fun signInWithEmail() {
        if (!isFormValid(_authMode.value, _email.value, _password.value, _displayName.value)) {
            _error.value = "Por favor completa todos los campos correctamente"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                val result = userRepository.signInWithEmail(_email.value, _password.value)
                if (result.isSuccess) {
                    _isLoggedIn.value = true
                    _isSuccess.value = true
                } else {
                    _error.value = result.exceptionOrNull()?.message ?: "Error desconocido en login"
                }
            } catch (e: Exception) {
                _error.value = "Error en login: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Registro con email - FIREBASE REAL
     */
    fun registerWithEmail() {
        if (!isFormValid(_authMode.value, _email.value, _password.value, _displayName.value)) {
            _error.value = "Por favor completa todos los campos correctamente"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                val result = userRepository.registerWithEmail(_email.value, _password.value, _displayName.value)
                if (result.isSuccess) {
                    _isLoggedIn.value = true
                    _isSuccess.value = true
                } else {
                    _error.value = result.exceptionOrNull()?.message ?: "Error desconocido en registro"
                }
            } catch (e: Exception) {
                _error.value = "Error en registro: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Google Sign-In - FIREBASE REAL
     */
    fun signInWithGoogle(context: Context) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _authMode.value = AuthMode.GOOGLE

            try {
                val result = userRepository.signInWithGoogle(context)
                if (result.isSuccess) {
                    _isLoggedIn.value = true
                    _isSuccess.value = true
                } else {
                    _error.value = result.exceptionOrNull()?.message ?: "Error con Google Sign-In"
                }
            } catch (e: Exception) {
                _error.value = "Error con Google Sign-In: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Login anónimo - FIREBASE REAL
     */
    fun signInAnonymously() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _authMode.value = AuthMode.ANONYMOUS

            try {
                val result = userRepository.signInAnonymously()
                if (result.isSuccess) {
                    _isLoggedIn.value = true
                    _isSuccess.value = true
                } else {
                    _error.value = result.exceptionOrNull()?.message ?: "Error en acceso anónimo"
                }
            } catch (e: Exception) {
                _error.value = "Error en acceso anónimo: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Logout
     */
    fun logout() {
        viewModelScope.launch {
            try {
                userRepository.signOut()
                _isLoggedIn.value = false
                reset()
            } catch (e: Exception) {
                _error.value = "Error al cerrar sesión: ${e.message}"
            }
        }
    }

    // ===== VALIDACIONES (mantenemos las mismas) =====

    private fun validateEmail(email: String): String? {
        return when {
            email.isBlank() -> null
            !email.contains("@") || !email.contains(".") -> "Ingresa un email válido"
            else -> null
        }
    }

    private fun validatePassword(password: String): String? {
        return when {
            password.isBlank() -> null
            password.length < 6 -> "La contraseña debe tener al menos 6 caracteres"
            else -> null
        }
    }

    private fun validateDisplayName(displayName: String, authMode: AuthMode): String? {
        if (authMode != AuthMode.REGISTER) return null

        return when {
            displayName.isBlank() -> "El nombre es requerido"
            displayName.length < 2 -> "El nombre debe tener al menos 2 caracteres"
            displayName.length > 50 -> "El nombre no puede exceder 50 caracteres"
            else -> null
        }
    }

    private fun isFormValid(authMode: AuthMode, email: String, password: String, displayName: String): Boolean {
        val isEmailValid = email.contains("@") && email.contains(".")
        val isPasswordValid = password.length >= 6
        val isDisplayNameValid = if (authMode == AuthMode.REGISTER) {
            displayName.isNotBlank() && displayName.length >= 2 && displayName.length <= 50
        } else {
            true
        }

        return isEmailValid && isPasswordValid && isDisplayNameValid
    }

    /**
     * Resetea el estado del ViewModel (misma funcionalidad)
     */
    fun reset() {
        _authMode.value = AuthMode.LOGIN
        _email.value = ""
        _password.value = ""
        _displayName.value = ""
        _isPasswordVisible.value = false
        _isLoading.value = false
        _error.value = null
        _isSuccess.value = false
    }

    override fun onCleared() {
        super.onCleared()
        reset()
    }
}

/**
 * Estado de UI para la pantalla de autenticación (sin cambios)
 */
data class AuthUiState(
    val authMode: AuthMode = AuthMode.LOGIN,
    val email: String = "",
    val password: String = "",
    val displayName: String = "",
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false,
    val emailError: String? = null,
    val passwordError: String? = null,
    val displayNameError: String? = null,
    val isFormValid: Boolean = false
)

/**
 * Modos de autenticación disponibles (sin cambios)
 */
enum class AuthMode {
    LOGIN,
    REGISTER,
    GOOGLE,
    ANONYMOUS
}