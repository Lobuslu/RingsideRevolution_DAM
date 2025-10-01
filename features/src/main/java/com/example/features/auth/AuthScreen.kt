package com.example.features.auth

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import components.RingsideButton
import components.LoadingState
import components.ErrorState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    onNavigateToHome: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel() // ✅ CORREGIDO: hiltViewModel() en lugar de viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Navegar cuando el usuario esté logueado exitosamente
    LaunchedEffect(isLoggedIn, uiState.isSuccess) {
        if (isLoggedIn && uiState.isSuccess) {
            onNavigateToHome()
        }
    }

    // Mostrar errores en SnackBar o Card
    uiState.error?.let { error ->
        LaunchedEffect(error) {
            // Auto-limpiar error después de mostrarlo
            kotlinx.coroutines.delay(5000)
            viewModel.clearError()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        // Header
        Text(
            text = "Ringside Revolution",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = when (uiState.authMode) {
                AuthMode.LOGIN -> "Inicia sesión en tu cuenta"
                AuthMode.REGISTER -> "Crea tu cuenta nueva"
                AuthMode.GOOGLE -> "Conecta con Google"
                AuthMode.ANONYMOUS -> "Acceso como invitado"
            },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Mostrar loading
        if (uiState.isLoading) {
            LoadingState(
                message = when (uiState.authMode) {
                    AuthMode.LOGIN -> "Iniciando sesión..."
                    AuthMode.REGISTER -> "Creando cuenta..."
                    AuthMode.GOOGLE -> "Conectando con Google..."
                    AuthMode.ANONYMOUS -> "Accediendo como invitado..."
                }
            )
            return@Column
        }

        // Formulario
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                // Modo selector (Login/Register)
                if (uiState.authMode in listOf(AuthMode.LOGIN, AuthMode.REGISTER)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            onClick = { viewModel.setAuthMode(AuthMode.LOGIN) },
                            label = { Text("Iniciar Sesión") },
                            selected = uiState.authMode == AuthMode.LOGIN,
                            modifier = Modifier.weight(1f)
                        )

                        FilterChip(
                            onClick = { viewModel.setAuthMode(AuthMode.REGISTER) },
                            label = { Text("Registrarse") },
                            selected = uiState.authMode == AuthMode.REGISTER,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Campo displayName (solo para registro)
                if (uiState.authMode == AuthMode.REGISTER) {
                    OutlinedTextField(
                        value = uiState.displayName,
                        onValueChange = viewModel::updateDisplayName,
                        label = { Text("Nombre de usuario") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        isError = uiState.displayNameError != null
                    )

                    uiState.displayNameError?.let { error ->
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                // Campo email
                OutlinedTextField(
                    value = uiState.email,
                    onValueChange = viewModel::updateEmail,
                    label = { Text("Email") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    isError = uiState.emailError != null
                )

                uiState.emailError?.let { error ->
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                // Campo password
                OutlinedTextField(
                    value = uiState.password,
                    onValueChange = viewModel::updatePassword,
                    label = { Text("Contraseña") },
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = if (uiState.isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    isError = uiState.passwordError != null,
                    trailingIcon = {
                        IconButton(onClick = viewModel::togglePasswordVisibility) {
                            Icon(
                                imageVector = if (uiState.isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = if (uiState.isPasswordVisible) "Ocultar contraseña" else "Mostrar contraseña"
                            )
                        }
                    }
                )

                uiState.passwordError?.let { error ->
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                // Mostrar error general si existe
                uiState.error?.let { error ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                // Botón principal (Login/Register)
                RingsideButton(
                    text = when (uiState.authMode) {
                        AuthMode.LOGIN -> "Iniciar Sesión"
                        AuthMode.REGISTER -> "Registrarse"
                        else -> "Continuar"
                    },
                    onClick = {
                        when (uiState.authMode) {
                            AuthMode.LOGIN -> viewModel.signInWithEmail()
                            AuthMode.REGISTER -> viewModel.registerWithEmail()
                            else -> {}
                        }
                    },
                    enabled = uiState.isFormValid && !uiState.isLoading,
                    modifier = Modifier.fillMaxWidth()
                )

                // Divisor
                HorizontalDivider()

                // Botón Google Sign-In
                OutlinedButton(
                    onClick = { viewModel.signInWithGoogle(context) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !uiState.isLoading
                ) {
                    Text("Continuar con Google")
                }

                // Botón acceso anónimo
                TextButton(
                    onClick = { viewModel.signInAnonymously() },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !uiState.isLoading
                ) {
                    Text("Continuar como invitado")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Footer informativo
        Text(
            text = "Al continuar, aceptas nuestros términos y condiciones",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            textAlign = TextAlign.Center
        )
    }
}