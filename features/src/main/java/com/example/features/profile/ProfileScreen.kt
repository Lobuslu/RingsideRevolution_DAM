package com.example.features.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import components.LoadingState
import components.ErrorState
import components.RingsideButton
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.material.icons.filled.AdminPanelSettings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onNavigateToAuth: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
    onNavigateToComments: () -> Unit = {}, // ✅ Agregado para MainActivity
    onNavigateToAdmin: () -> Unit = {},     // ✅ Agregado para MainActivity
    viewModel: ProfileViewModel = hiltViewModel() // ✅ Usa hiltViewModel() para evitar crashes
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()

    // Estados para diálogos
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }
    var showEditNameDialog by remember { mutableStateOf(false) }

    // Navegar a auth si no está logueado y no es anónimo
    LaunchedEffect(isLoggedIn, uiState.isAnonymous) {
        if (!isLoggedIn && !uiState.isAnonymous) {
            onNavigateToAuth()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {

        // Mostrar loading
        if (uiState.isLoading) {
            LoadingState(
                message = "Cargando perfil...",
                modifier = Modifier.fillMaxWidth()
            )
            return@Column
        }

        // Mostrar error
        uiState.error?.let { error ->
            ErrorState(
                message = error,
                onRetry = { viewModel.refresh() },
                modifier = Modifier.fillMaxWidth()
            )

            LaunchedEffect(error) {
                kotlinx.coroutines.delay(5000)
                viewModel.clearError()
            }
            return@Column
        }

        if (uiState.isAnonymous) {
            // Vista para usuario anónimo
            AnonymousUserView(onNavigateToAuth = onNavigateToAuth)
        } else {
            // Vista para usuario autenticado
            AuthenticatedUserView(
                uiState = uiState,
                onEditName = { showEditNameDialog = true },
                onNavigateToSettings = onNavigateToSettings,
                onNavigateToAdmin = onNavigateToAdmin, // ← AGREGADO
                onLogout = { showLogoutDialog = true },
                onDeleteAccount = { showDeleteAccountDialog = true }
            )
        }
    }

    // Diálogos
    if (showLogoutDialog) {
        LogoutDialog(
            onConfirm = {
                viewModel.logout()
                showLogoutDialog = false
            },
            onDismiss = { showLogoutDialog = false }
        )
    }

    if (showDeleteAccountDialog) {
        DeleteAccountDialog(
            onConfirm = {
                viewModel.deleteAccount()
                showDeleteAccountDialog = false
            },
            onDismiss = { showDeleteAccountDialog = false }
        )
    }

    if (showEditNameDialog) {
        EditNameDialog(
            currentName = uiState.user?.displayName ?: "",
            onConfirm = { newName ->
                viewModel.updateDisplayName(newName)
                showEditNameDialog = false
            },
            onDismiss = { showEditNameDialog = false }
        )
    }
}

@Composable
private fun AnonymousUserView(
    onNavigateToAuth: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "Usuario Anónimo",
                modifier = Modifier.size(80.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Usuario Anónimo",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Crea una cuenta para guardar tus comentarios y preferencias",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(24.dp))

            RingsideButton(
                text = "Crear Cuenta",
                onClick = onNavigateToAuth,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun AuthenticatedUserView(
    uiState: ProfileUiState,
    onEditName: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToAdmin: () -> Unit, // ← AGREGADO
    onLogout: () -> Unit,
    onDeleteAccount: () -> Unit
) {
    val user = uiState.user ?: return

    // Header del perfil
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Avatar simple con iniciales (sin funcionalidad de imagen)
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = user.displayName?.firstOrNull()?.uppercase() ?: "U",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Nombre
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = user.displayName ?: "Usuario",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onEditName) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Editar nombre",
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Email
            Text(
                text = user.email,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )

            // Rol
            if (uiState.isAdmin) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.tertiary
                ) {
                    Text(
                        text = "ADMIN",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onTertiary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    // Estadísticas
    uiState.userStats?.let { stats ->
        StatsCard(stats = stats)
        Spacer(modifier = Modifier.height(16.dp))
    }

    // Empresa Favorita
    user.favoriteCompany?.let { company ->
        FavoriteCompanyCard(company = company)
        Spacer(modifier = Modifier.height(16.dp))
    }

    // Comentarios Recientes
    if (uiState.recentComments.isNotEmpty()) {
        RecentCommentsCard(comments = uiState.recentComments)
        Spacer(modifier = Modifier.height(16.dp))
    }

    // Acciones
    ActionsCard(
        isAdmin = uiState.isAdmin, // ← AGREGADO
        onNavigateToAdmin = onNavigateToAdmin, // ← AGREGADO
        onNavigateToSettings = onNavigateToSettings,
        onLogout = onLogout,
        onDeleteAccount = onDeleteAccount
    )

    Spacer(modifier = Modifier.height(16.dp))

    // Info de creación
    Text(
        text = "Miembro desde ${formatDate(user.createdAt)}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center
    )
}

@Composable
private fun StatsCard(stats: ProfileUserStats) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StatItem(
                number = stats.commentsCount.toString(),
                label = "Comentarios",
                icon = Icons.Default.Comment
            )

            StatItem(
                number = "2024",
                label = "Miembro desde",
                icon = Icons.Default.CalendarToday
            )
        }
    }
}

@Composable
private fun StatItem(
    number: String,
    label: String,
    icon: ImageVector
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = number,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )
    }
}

@Composable
private fun FavoriteCompanyCard(company: String) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        ListItem(
            headlineContent = { Text("Empresa Favorita") },
            supportingContent = { Text(company) },
            leadingContent = {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = "Empresa favorita",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        )
    }
}

@Composable
private fun RecentCommentsCard(comments: List<ProfileComment>) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Comentarios Recientes",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            comments.take(3).forEach { comment ->
                CommentItem(comment = comment)
                if (comment != comments.last()) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                }
            }
        }
    }
}

@Composable
private fun CommentItem(comment: ProfileComment) {
    Column {
        Text(
            text = comment.content,
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "${comment.eventName} • ${formatDate(comment.createdAt)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
    }
}

@Composable
private fun ActionsCard(
    isAdmin: Boolean = false, // ← NUEVO PARÁMETRO
    onNavigateToAdmin: () -> Unit = {}, // ← NUEVO PARÁMETRO
    onNavigateToSettings: () -> Unit,
    onLogout: () -> Unit,
    onDeleteAccount: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            // Panel de Administrador (SOLO para admins)
            if (isAdmin) {
                ListItem(
                    headlineContent = {
                        Text(
                            "Panel de Administrador",
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    supportingContent = {
                        Text("Gestionar eventos, luchadores y contenido")
                    },
                    leadingContent = {
                        Icon(
                            Icons.Default.AdminPanelSettings,
                            contentDescription = "Panel de administrador",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    trailingContent = {
                        Icon(Icons.Default.ChevronRight, contentDescription = null)
                    },
                    modifier = Modifier.clickable { onNavigateToAdmin() }
                )

                HorizontalDivider()
            }

            ListItem(
                headlineContent = { Text("Configuración") },
                leadingContent = {
                    Icon(Icons.Default.Settings, contentDescription = "Configuración")
                },
                trailingContent = {
                    Icon(Icons.Default.ChevronRight, contentDescription = null)
                },
                modifier = Modifier.clickable { onNavigateToSettings() }
            )

            HorizontalDivider()

            ListItem(
                headlineContent = { Text("Cerrar Sesión") },
                leadingContent = {
                    Icon(Icons.Default.Logout, contentDescription = "Cerrar sesión")
                },
                modifier = Modifier.clickable { onLogout() }
            )

            HorizontalDivider()

            ListItem(
                headlineContent = {
                    Text(
                        text = "Eliminar Cuenta",
                        color = MaterialTheme.colorScheme.error
                    )
                },
                leadingContent = {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Eliminar cuenta",
                        tint = MaterialTheme.colorScheme.error
                    )
                },
                modifier = Modifier.clickable { onDeleteAccount() }
            )
        }
    }
}


// Diálogos
@Composable
private fun LogoutDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Cerrar Sesión") },
        text = { Text("¿Estás seguro que quieres cerrar sesión?") },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Cerrar Sesión")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
private fun DeleteAccountDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Eliminar Cuenta") },
        text = { Text("¿Estás seguro? Esta acción no se puede deshacer.") },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Eliminar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
private fun EditNameDialog(
    currentName: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var newName by remember { mutableStateOf(currentName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar Nombre") },
        text = {
            OutlinedTextField(
                value = newName,
                onValueChange = { newName = it },
                label = { Text("Nombre") },
                singleLine = true
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(newName) },
                enabled = newName.isNotBlank() && newName != currentName
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

// Utilidad para formatear fechas
private fun formatDate(timestamp: Long): String {
    val date = Date(timestamp)
    val formatter = SimpleDateFormat("MMM yyyy", Locale.getDefault())
    return formatter.format(date)
}