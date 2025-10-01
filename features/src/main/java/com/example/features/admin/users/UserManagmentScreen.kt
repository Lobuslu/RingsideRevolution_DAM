package com.example.features.admin.users

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ringsiderevolution.utils.DateUtils
import com.example.ui.components.RingsideCard
import components.ErrorState
import components.LoadingState

/**
 * Pantalla de gestión de usuarios para administradores
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsersManagementScreen(
    onNavigateBack: () -> Unit,
    viewModel: UsersManagementViewModel = hiltViewModel()
) {
    // Cargar usuarios al iniciar
    LaunchedEffect(Unit) {
        viewModel.loadUsers()
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Gestión de Usuarios") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Regresar")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.refresh() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Actualizar")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                uiState.isLoading -> LoadingState(message = "Cargando usuarios...")
                uiState.error != null -> ErrorState(
                    message = uiState.error!!,
                    onRetry = { viewModel.loadUsers() }
                )
                else -> UsersManagementContent(uiState, viewModel)
            }

            // Snackbar para mensajes
            uiState.message?.let { message ->
                Snackbar(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp)
                ) {
                    Text(message)
                }

                // Auto-limpiar mensaje después de 3 segundos
                LaunchedEffect(message) {
                    kotlinx.coroutines.delay(3000)
                    viewModel.clearMessage()
                }
            }

            // Snackbar para errores
            uiState.error?.let { error ->
                Snackbar(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp),
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(error)
                        IconButton(
                            onClick = { viewModel.clearError() },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Cerrar")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UsersManagementContent(
    uiState: UsersManagementUiState,
    viewModel: UsersManagementViewModel
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Filtros y búsqueda
        FiltersSection(
            currentFilters = uiState.currentFilters,
            onFiltersChange = { viewModel.applyFilters(it) },
            onSearchChange = { viewModel.updateSearchQuery(it) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Estadísticas rápidas
        UserStatsSection(users = uiState.filteredUsers)

        Spacer(modifier = Modifier.height(16.dp))

        // Lista de usuarios
        Text(
            text = "Usuarios (${uiState.filteredUsers.size})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        if (uiState.filteredUsers.isEmpty()) {
            EmptyUsersState()
        } else {
            UsersListSection(
                users = uiState.filteredUsers,
                onToggleActive = { userId -> viewModel.toggleUserActiveStatus(userId) },
                onChangeRole = { userId, newRole -> viewModel.changeUserRole(userId, newRole) },
                onDeactivatePermanently = { userId -> viewModel.deactivateUserPermanently(userId) }
            )
        }
    }
}

@Composable
private fun FiltersSection(
    currentFilters: UserFilters,
    onFiltersChange: (UserFilters) -> Unit,
    onSearchChange: (String) -> Unit
) {
    RingsideCard {
        Column {
            // Barra de búsqueda
            OutlinedTextField(
                value = currentFilters.searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Buscar por nombre o email...") },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = "Buscar")
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Filtros de estado y rol
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Filtro de estado
                FilterChip(
                    selected = currentFilters.status != UserStatusFilter.ALL,
                    onClick = {
                        val newStatus = when (currentFilters.status) {
                            UserStatusFilter.ALL -> UserStatusFilter.ACTIVE
                            UserStatusFilter.ACTIVE -> UserStatusFilter.INACTIVE
                            UserStatusFilter.INACTIVE -> UserStatusFilter.ALL
                        }
                        onFiltersChange(currentFilters.copy(status = newStatus))
                    },
                    label = {
                        Text(
                            when (currentFilters.status) {
                                UserStatusFilter.ALL -> "Todos"
                                UserStatusFilter.ACTIVE -> "Activos"
                                UserStatusFilter.INACTIVE -> "Inactivos"
                            }
                        )
                    },
                    leadingIcon = {
                        Icon(
                            when (currentFilters.status) {
                                UserStatusFilter.ALL -> Icons.Default.People
                                UserStatusFilter.ACTIVE -> Icons.Default.CheckCircle
                                UserStatusFilter.INACTIVE -> Icons.Default.Block
                            },
                            contentDescription = null
                        )
                    }
                )

                // Filtro de rol
                FilterChip(
                    selected = currentFilters.role != UserRoleFilter.ALL,
                    onClick = {
                        val newRole = when (currentFilters.role) {
                            UserRoleFilter.ALL -> UserRoleFilter.USER
                            UserRoleFilter.USER -> UserRoleFilter.ADMIN
                            UserRoleFilter.ADMIN -> UserRoleFilter.ANONYMOUS
                            UserRoleFilter.ANONYMOUS -> UserRoleFilter.ALL
                        }
                        onFiltersChange(currentFilters.copy(role = newRole))
                    },
                    label = {
                        Text(
                            when (currentFilters.role) {
                                UserRoleFilter.ALL -> "Todos"
                                UserRoleFilter.USER -> "Usuarios"
                                UserRoleFilter.ADMIN -> "Admins"
                                UserRoleFilter.ANONYMOUS -> "Anónimos"
                            }
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun UserStatsSection(users: List<UserManagementItem>) {
    val activeUsers = users.count { it.isActive }
    val adminUsers = users.count { it.role == "ADMIN" }
    val totalComments = users.sumOf { it.commentsCount }

    RingsideCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            StatItem(value = users.size.toString(), label = "Total", color = MaterialTheme.colorScheme.primary)
            StatItem(value = activeUsers.toString(), label = "Activos", color = Color(0xFF4CAF50))
            StatItem(value = adminUsers.toString(), label = "Admins", color = Color(0xFF2196F3))
            StatItem(value = totalComments.toString(), label = "Comentarios", color = Color(0xFF9C27B0))
        }
    }
}

@Composable
private fun StatItem(value: String, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun EmptyUsersState() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.PeopleOutline,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "No se encontraron usuarios",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun UsersListSection(
    users: List<UserManagementItem>,
    onToggleActive: (String) -> Unit,
    onChangeRole: (String, String) -> Unit,
    onDeactivatePermanently: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(users, key = { it.id }) { user ->
            UserListItem(
                user = user,
                onToggleActive = onToggleActive,
                onChangeRole = onChangeRole,
                onDeactivatePermanently = onDeactivatePermanently
            )
        }
    }
}

@Composable
private fun UserListItem(
    user: UserManagementItem,
    onToggleActive: (String) -> Unit,
    onChangeRole: (String, String) -> Unit,
    onDeactivatePermanently: (String) -> Unit
) {
    var showActionMenu by remember { mutableStateOf(false) }

    RingsideCard(
        onClick = { showActionMenu = true },
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            // Header del usuario
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Avatar
                Surface(
                    color = when (user.role) {
                        "ADMIN" -> MaterialTheme.colorScheme.primary
                        "ANONYMOUS" -> MaterialTheme.colorScheme.secondary
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    },
                    shape = CircleShape,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = user.displayName.take(2).uppercase(),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = when (user.role) {
                                "ADMIN" -> MaterialTheme.colorScheme.onPrimary
                                "ANONYMOUS" -> MaterialTheme.colorScheme.onSecondary
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Información principal
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = user.displayName,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        // Badge de rol
                        Surface(
                            color = when (user.role) {
                                "ADMIN" -> MaterialTheme.colorScheme.primary
                                "ANONYMOUS" -> MaterialTheme.colorScheme.secondary
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            },
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = user.role,
                                style = MaterialTheme.typography.labelSmall,
                                color = when (user.role) {
                                    "ADMIN" -> MaterialTheme.colorScheme.onPrimary
                                    "ANONYMOUS" -> MaterialTheme.colorScheme.onSecondary
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Text(
                        text = user.email,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = "Último login: ${DateUtils.formatTimestampDateTime(user.lastLoginAt)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Estado activo/inactivo
                IconButton(
                    onClick = { onToggleActive(user.id) },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = if (user.isActive) Icons.Default.CheckCircle else Icons.Default.Block,
                        contentDescription = if (user.isActive) "Activo" else "Inactivo",
                        tint = if (user.isActive) Color(0xFF4CAF50) else MaterialTheme.colorScheme.error
                    )
                }
            }

            // Estadísticas y acciones
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Estadísticas
                Row {
                    StatChip(icon = Icons.Default.Chat, value = user.commentsCount.toString())
                    Spacer(modifier = Modifier.width(8.dp))
                    StatChip(icon = Icons.Default.Event, value = user.eventsFollowed.toString())
                }

                // Menú de acciones
                Box {
                    IconButton(onClick = { showActionMenu = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Acciones")
                    }

                    DropdownMenu(
                        expanded = showActionMenu,
                        onDismissRequest = { showActionMenu = false }
                    ) {
                        // Cambiar rol
                        DropdownMenuItem(
                            text = { Text("Cambiar rol") },
                            onClick = {
                                showActionMenu = false
                                // Aquí podrías mostrar un diálogo para seleccionar rol
                                val newRole = when (user.role) {
                                    "USER" -> "ADMIN"
                                    "ADMIN" -> "USER"
                                    else -> "USER"
                                }
                                onChangeRole(user.id, newRole)
                            }
                        )

                        // Activar/Desactivar
                        DropdownMenuItem(
                            text = { Text(if (user.isActive) "Desactivar" else "Activar") },
                            onClick = {
                                showActionMenu = false
                                onToggleActive(user.id)
                            }
                        )

                        // Desactivar permanentemente
                        if (user.isActive) {
                            DropdownMenuItem(
                                text = { Text("Desactivar permanentemente", color = MaterialTheme.colorScheme.error) },
                                onClick = {
                                    showActionMenu = false
                                    onDeactivatePermanently(user.id)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatChip(icon: ImageVector, value: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(12.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}